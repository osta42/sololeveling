package com.huntercampaign.scenes;

import com.huntercampaign.Company;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Story;
import com.huntercampaign.Tess;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

/**
 * Everybody a scene can tell what to do, whoever made them: Tess, the people, the foes, Ruddock. The same few words for all of
 * them: walk, place, stay, face, hold, free.
 */
final class Cast {
   /** Somebody led by a scene through the game's own goals: before everything else they have a mind for. */
   private static final class Held extends Goal {
      private final Mob one;
      private Vec3 to, was;
      private float yaw;
      private double pace = 1.0;
      private Entity eyes;
      private Vec3 point;
      private int stuck, again;
      private net.minecraft.world.level.pathfinder.Path path;

      /** On a sill or a shelf their way does not lead off: one step down to whichever side is free, and they look again. */
      private void off() {
         net.minecraft.world.level.Level level = this.one.level();
         net.minecraft.core.BlockPos at = this.one.blockPosition();
         net.minecraft.core.Direction best = null;
         double least = Double.MAX_VALUE;
         for (net.minecraft.core.Direction way : net.minecraft.core.Direction.Plane.HORIZONTAL) {
            net.minecraft.core.BlockPos q = at.relative(way);
            if (level.noCollision(this.one, this.one.getBoundingBox().move(way.getStepX(), 0.0, way.getStepZ())) && level.noCollision(this.one, this.one.getBoundingBox().move(way.getStepX(), -1.0, way.getStepZ())) && !level.noCollision(this.one, this.one.getBoundingBox().move(way.getStepX(), -3.5, way.getStepZ()))) {
               double far = this.to.distanceToSqr(Vec3.atCenterOf(q));
               if (far < least) {
                  least = far;
                  best = way;
               }
            }
         }
         if (best != null) {
            this.one.getNavigation().stop();
            this.one.setDeltaMovement(best.getStepX() * 0.32, 0.22, best.getStepZ() * 0.32);
            this.again = 12;
         } else if (this.one.onGround()) { // wedged in between things: a hop towards it
            Vec3 by = this.to.subtract(this.one.position()).multiply(1.0, 0.0, 1.0).normalize();
            this.one.getNavigation().stop();
            this.one.setDeltaMovement(by.x * 0.25, 0.43, by.z * 0.25);
            this.again = 12;
         }
      }

      private void step() {
         if (this.path == null || --this.again <= 0) {
            this.again = 60;
            this.path = this.one.getNavigation().createPath(net.minecraft.core.BlockPos.containing(this.to), 0);
         }
         if (this.path != null && !this.path.isDone()) {
            Vec3 next = this.path.getNextEntityPos(this.one);
            if (Stage.flat(next, this.one.position()) < 0.5) {
               this.path.advance();
            }
            this.one.getMoveControl().setWantedPosition(next.x, next.y, next.z, this.pace);
         }
      }

      Held(Mob one) {
         this.one = one;
         this.yaw = one.getYRot();
         this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
      }

      @Override
      public boolean canUse() {
         return !(this.one instanceof Tess tess && tess.down());
      }

      @Override
      public boolean requiresUpdateEveryTick() {
         return true;
      }

      @Override
      public void tick() {
         if (this.to != null) {
            double flat = Stage.flat(this.to, this.one.position());
            if (flat < 0.7 && Math.abs(this.to.y - this.one.getY()) < 1.6) {
               this.to = null;
               this.one.getNavigation().stop();
               return;
            }
            if (flat < 2.3 && Math.abs(this.to.y - this.one.getY()) < 1.3) {
               this.one.getNavigation().stop(); // the last step is not planned, it is taken
               this.one.getMoveControl().setWantedPosition(this.to.x, this.to.y, this.to.z, this.pace);
            } else if (this.one instanceof Ruddock) {
               this.step(); // he stops his own walking every tick unless he fights: his scenes take him by the hand
            } else if (--this.again <= 0) {
               this.again = 15;
               if (!this.one.getNavigation().moveTo(this.to.x, this.to.y, this.to.z, this.pace) && flat > 24.0) {
                  // farther than one can plan: the next stretch of it
                  Vec3 part = this.one.position().add(this.to.subtract(this.one.position()).normalize().scale(16.0));
                  int y = this.one.level().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(part.x), (int)Math.floor(part.z));
                  this.one.getNavigation().moveTo(part.x, y, part.z, this.pace);
               }
            }
            if (this.one.tickCount % 20 == 0) {
               this.stuck = this.was != null && this.was.distanceToSqr(this.one.position()) < 0.3 ? this.stuck + 1 : 0;
               this.was = this.one.position();
               if (this.stuck >= 2 && flat < 2.4) { // somebody stands there already: beside them will do
                  this.to = null;
                  this.one.getNavigation().stop();
                  return;
               }
               if (this.stuck >= 2 && this.stuck <= 4) {
                  this.off();
               }
               if (this.stuck >= 5) { // no way there: there they are
                  if (SET_DOWN.size() < 50) SET_DOWN.add(who(this.one) + " from " + this.one.blockPosition().toShortString() + ground(this.one) + " to " + net.minecraft.core.BlockPos.containing(this.to).toShortString());
                  this.one.teleportTo(this.to.x, this.to.y, this.to.z);
                  this.stuck = 0;
               }
            }
            return;
         }
         Vec3 at = this.eyes != null && !this.eyes.isRemoved() ? this.eyes.getEyePosition() : this.point;
         float yaw = at == null ? this.yaw : (float)Math.toDegrees(Math.atan2(at.z - this.one.getZ(), at.x - this.one.getX())) - 90.0F;
         if (at != null) {
            this.one.getLookControl().setLookAt(at.x, at.y, at.z, 20.0F, 40.0F);
         }
         float turned = net.minecraft.util.Mth.approachDegrees(this.one.getYRot(), yaw, 14.0F);
         this.one.setYRot(turned);
         this.one.setYBodyRot(turned);
         if (at == null) {
            this.one.setYHeadRot(turned);
         }
      }
   }

   private static final String WHO = "campaign.who", MADE = "campaign.made";
   /** Who was set down where they were to go because they found no way there; for the test. */
   static final java.util.List<String> SET_DOWN = new java.util.ArrayList<>();
   private static final Map<UUID, Held> HELD = new HashMap<>();
   private static final Map<String, String> NAMES = Map.of("tess", "Tess", "osbert", "Osbert", "marrit", "Marrit", "ansel", "The widow Ansel", "posy", "Posy", "cook", "The cook", "ruddock", "Ruddock", "hunter", "You");

   private Cast() {
   }

   static String name(String who) {
      var look = com.huntercampaign.people.Look.ALL.get(who);
      return NAMES.containsKey(who) ? NAMES.get(who) : look != null ? look.title : who;
   }

   /** Who this is to the story; empty: nobody. */
   /** What they stand on, for the test's word about it. */
   private static String ground(Mob one) {
      var path = one.getNavigation().createPath(one.blockPosition().offset(0, 0, -6), 1);
      net.minecraft.core.BlockPos at = one.blockPosition();
      StringBuilder said = new StringBuilder(" (in " + one.level().getBlockState(at).getBlock().getDescriptionId() + " on " + one.level().getBlockState(at.below()).getBlock().getDescriptionId() + ", ground " + one.onGround() + ", beside");
      for (net.minecraft.core.Direction way : net.minecraft.core.Direction.Plane.HORIZONTAL) {
         int down = 0;
         while (down < 9 && one.level().getBlockState(at.relative(way).below(down)).getCollisionShape(one.level(), at.relative(way).below(down)).isEmpty()) {
            down++;
         }
         said.append(" ").append(way).append(" ").append(down).append(" down ").append(one.level().getBlockState(at.relative(way).below(down)).getBlock().getDescriptionId().replace("block.minecraft.", ""));
      }
      return said.append(path == null ? ", no way" : ", way of " + path.getNodeCount()).append(")").toString();
   }

   static String who(Entity one) {
      return one instanceof Tess ? "tess" : one instanceof Ruddock ? "ruddock" : one instanceof Thing thing ? thing.what() : one instanceof Folk folk ? folk.who() : one.getPersistentData().getString(WHO);
   }

   // ---------------------------------------------------------------- the table: who makes whom

   /** Made for this scene. The people of the town are only ever there once; whoever else is asked for is one of the toll's men. */
   static Mob make(ServerLevel level, String who, Spots.Spot spot) {
      if (com.huntercampaign.people.Look.ALL.containsKey(who)) {
         return com.huntercampaign.people.People.make(level, who, spot).quiet(true);
      }
      Mob one = com.huntercampaign.foes.Foes.make(level, who.equals("toll_man2") ? "toll_waiter" : "toll_sword", spot);
      one.getPersistentData().putString(WHO, who);
      one.getPersistentData().putBoolean(MADE, true);
      one.setPersistenceRequired();
      one.setInvulnerable(true);
      return one;
   }

   /** Somebody of this name who is there already. */
   static Mob find(Play p, String who) {
      if (who.equals("tess")) {
         return Company.tess(p.hunter);
      }
      if (com.huntercampaign.people.Look.ALL.containsKey(who)) {
         return com.huntercampaign.people.People.get(p.level(), who);
      }
      Mob known = p.cast.get(who);
      if (known != null && !known.isRemoved()) {
         return known;
      }
      return p.level().getEntitiesOfClass(Mob.class, p.hunter.getBoundingBox().inflate(96.0), one -> who(one).equals(who) && one.isAlive()).stream().findFirst().orElse(null);
   }

   /** Out of the scene for good: made for it, they are no more; else they go about their day. */
   static void gone(Mob one) {
      if (one instanceof Folk folk) {
         folk.free();
         return;
      }
      HELD.remove(one.getUUID());
      if (one.getPersistentData().getBoolean(MADE) || one instanceof Ruddock) {
         one.discard();
      }
   }

   // ---------------------------------------------------------------- what they can be told

   private static Held held(Mob one) {
      return HELD.computeIfAbsent(one.getUUID(), id -> {
         Held held = new Held(one);
         one.goalSelector.addGoal(-1, held);
         reach(one, true);
         if (one instanceof Tess tess) {
            tess.waits(true); // else she runs after her hunter
         }
         one.setTarget(null);
         return held;
      });
   }

   /** In a scene they plan their ways farther than in the field: a town has corners. */
   private static void reach(Mob one, boolean far) {
      var range = one.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE);
      var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(com.huntercampaign.Campaign.MODID, "scene_reach");
      if (range != null) {
         range.removeModifier(id);
         if (far) {
            range.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id, 64.0, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE));
         }
      }
      one.getNavigation().setMaxVisitedNodesMultiplier(far ? 4.0F : 1.0F);
   }

   static void walk(Mob one, Spots.Spot spot, double pace) {
      if (one instanceof Folk folk) {
         folk.walk(spot.at(), spot.yaw(), pace).quiet(true);
         return;
      }
      Held held = held(one);
      held.to = spot.at();
      held.path = null;
      held.yaw = spot.yaw();
      held.pace = pace;
      held.eyes = null;
      held.point = null;
      held.again = 0;
      held.stuck = 0;
   }

   /** Faster or slower on the way they are on. */
   static void pace(Mob one, double pace) {
      if (one instanceof Folk) {
         return; // they keep the pace they set out with
      }
      held(one).pace = pace;
   }

   static void place(Mob one, Spots.Spot spot) {
      if (one instanceof Folk folk) {
         folk.hide(false).place(spot).quiet(true);
         return;
      }
      Held held = held(one);
      held.to = null;
      held.yaw = spot.yaw();
      held.eyes = null;
      held.point = null;
      one.getNavigation().stop();
      one.setDeltaMovement(Vec3.ZERO);
      one.fallDistance = 0.0F;
      one.moveTo(spot.at().x, spot.at().y, spot.at().z, spot.yaw(), 0.0F);
      one.setYBodyRot(spot.yaw());
      one.setYHeadRot(spot.yaw());
   }

   static void stay(Mob one) {
      if (one instanceof Folk folk) {
         folk.stay().quiet(true);
         return;
      }
      held(one).to = null;
      one.getNavigation().stop();
   }

   static void face(Mob one, Entity at) {
      if (one instanceof Folk folk) {
         folk.face(at);
         return;
      }
      held(one).eyes = at;
   }

   static void face(Mob one, Vec3 at) {
      if (one instanceof Folk folk) {
         folk.face(at);
         return;
      }
      Held held = held(one);
      held.eyes = null;
      held.point = at;
   }

   /** How they hold themselves: the names of people/Stance. Whoever has no such body stands. */
   static void hold(Mob one, String stance) {
      if (one instanceof Folk folk) {
         folk.hold(Stance.valueOf(stance)).quiet(true);
      } else {
         held(one);
      }
   }

   /** Somebody says a line: they look at whom they say it to, if they have nothing else to look at. */
   static void talks(Mob one, ServerPlayer hunter) {
      if (one instanceof Folk folk) {
         if (folk.there() && !folk.stance().seated()) {
            folk.face(hunter);
         }
         return;
      }
      Held held = HELD.get(one.getUUID());
      if (held != null && held.to == null && held.eyes == null && held.point == null) {
         held.eyes = hunter;
      }
   }

   /** Where they were told to go, or never told to go anywhere. */
   static boolean there(Mob one) {
      if (one instanceof Folk folk) {
         return folk.there();
      }
      Held held = HELD.get(one.getUUID());
      return held == null || held.to == null;
   }

   static void free(Mob one, ServerPlayer hunter) {
      if (one instanceof Folk folk) {
         folk.free();
         return;
      }
      Held held = HELD.remove(one.getUUID());
      if (held != null) {
         one.goalSelector.removeGoal(held);
         reach(one, false);
         one.getNavigation().stop();
      }
      if (one instanceof Tess tess) {
         tess.waits(Story.of(hunter).get("tess.waits").equals("yes"));
      } else if (one.getPersistentData().getBoolean(MADE)) {
         one.discard();
      }
   }

   static void clear() {
      HELD.clear();
   }
}
