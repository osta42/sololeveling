package com.sololeveling;

import com.sololeveling.CitadelMoveKit.Move;
import com.sololeveling.CitadelMoveShared.Style;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** The creatures of the Citadel's rooms: what each does besides its own mod's attacks (docs/MOB-OVERHAUL.md, section 5; docs/jobs/citadel.md). */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class CitadelRoomMoves {
   static final Style ZOMBIE = new Style(0x8AA040, null, SoundEvents.RAVAGER_ROAR, SoundEvents.IRON_GOLEM_ATTACK, ParticleTypes.POOF, null);
   static final Style SKELETON = new Style(0xE8E0C8, Wounds.Kind.BLEED, SoundEvents.SKELETON_AMBIENT, SoundEvents.SKELETON_HURT, ParticleTypes.CRIT, null);
   static final Style ENDERMAN = new Style(0xB040FF, Wounds.Kind.UNMOORED, SoundEvents.ENDERMAN_STARE, SoundEvents.ENDERMAN_SCREAM, ParticleTypes.PORTAL, null);
   static final Style CREEPER = new Style(0x60E040, null, SoundEvents.CREEPER_PRIMED, SoundEvents.GENERIC_EXPLODE.value(), ParticleTypes.SMOKE, null);
   static final Style SHIELD = new Style(0x70C8D8, null, SoundEvents.SHIELD_BLOCK, SoundEvents.ANVIL_LAND, ParticleTypes.SOUL, null);
   static final Style BEHEADED = new Style(0xC03040, Wounds.Kind.BLEED, SoundEvents.VEX_CHARGE, SoundEvents.TRIDENT_HIT, ParticleTypes.SOUL_FIRE_FLAME, null);
   static final Style HAUNTED = new Style(0x60B0D0, Wounds.Kind.ROT, SoundEvents.VEX_AMBIENT, SoundEvents.TRIDENT_HIT, ParticleTypes.SOUL, null);
   static final Style RISEN = new Style(0x7A8A30, Wounds.Kind.ROT, SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundEvents.MACE_SMASH_GROUND_HEAVY, ParticleTypes.SCULK_SOUL, null);
   static final Style LINE = new Style(0xC8CCD4, Wounds.Kind.DENT, SoundEvents.ARMOR_EQUIP_NETHERITE.value(), SoundEvents.ANVIL_LAND, ParticleTypes.CRIT, null);
   static final Style EYE = new Style(0xE050E0, Wounds.Kind.UNMOORED, SoundEvents.GUARDIAN_ATTACK, SoundEvents.WARDEN_SONIC_BOOM, ParticleTypes.WITCH, null);
   static final Style FRACTURED = new Style(0xB060E8, Wounds.Kind.BLEED, SoundEvents.AMETHYST_BLOCK_RESONATE, SoundEvents.AMETHYST_CLUSTER_BREAK, ParticleTypes.WITCH, null);
   static final Style DRAUGR = new Style(0x50A0B0, Wounds.Kind.ROT, SoundEvents.DROWNED_AMBIENT, SoundEvents.TRIDENT_HIT, ParticleTypes.SOUL, null);
   static final Style ELITE = new Style(0x50A0B0, Wounds.Kind.BLEED, SoundEvents.VINDICATOR_CELEBRATE, SoundEvents.AXE_STRIP, ParticleTypes.SOUL, null);
   static final Style CRAB = new Style(0xA060F0, null, SoundEvents.AMETHYST_BLOCK_CHIME, SoundEvents.AMETHYST_CLUSTER_BREAK, ParticleTypes.END_ROD, Blocks.AMETHYST_CLUSTER.defaultBlockState());

   private CitadelRoomMoves() {
   }

   /** What every one of them shares: the call of a Royal Draugr, patience with its own mod's attacks, an answer to whoever sits on a broad back. */
   abstract static class Own implements MobJobs.Job {
      abstract MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away);

      void walk(Mob mob, ServerPlayer target, ServerLevel level, double away) {
      }

      @Override
      public final MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
         return CitadelMoveKit.occupied(mob) || !mob.hasLineOfSight(target) ? null : this.choose(mob, target, level, CitadelMoveKit.flat(mob, target));
      }

      @Override
      public final void roam(Mob mob, ServerPlayer target, ServerLevel level) {
         if (mob.getBbWidth() >= 1.6F) {
            CitadelMoveKit.watchBack(mob, level);
         }
         obey(mob, level);
         if (!CitadelMoveKit.occupied(mob) && mob.getTarget() == target) {
            this.walk(mob, target, level, CitadelMoveKit.flat(mob, target));
         }
      }

      @Override
      public int rest(Mob mob) {
         return 90 + mob.getRandom().nextInt(70);
      }
   }

   private static ServerPlayer pest(Mob mob, ServerLevel level) {
      return CitadelMoveKit.pestered(mob) ? CitadelMoveKit.behind(mob, level) : null;
   }

   /** The rest of its company that it can see. */
   private static List<Mob> company(Mob mob, double reach) {
      return mob.level().getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(reach, 4.0, reach), other -> other != mob && other.isAlive() && CitadelSpoils.ours(other)
         && !(other instanceof DeepBoss) && mob.hasLineOfSight(other));
   }

   private static Mob nearest(Mob mob, List<Mob> all) {
      Mob best = null;
      for (Mob other : all) {
         if (best == null || other.distanceToSqr(mob) < best.distanceToSqr(mob)) {
            best = other;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- the four mutants

   /** Grabs and throws hunters; rubble for whoever climbs out of reach or stands back. */
   static final MobJobs.Job MUTANT_ZOMBIE = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         ServerPlayer pest = pest(mob, level);
         if (pest != null) {
            return new CitadelMoveShared.Back(mob, pest, ZOMBIE);
         }
         ServerPlayer up = null;
         for (ServerPlayer player : CitadelMoveKit.hunters(mob, 24.0)) {
            if (player.getY() > mob.getY() + 2.2) {
               up = player;
            }
         }
         ServerPlayer back = up != null ? up : CitadelMoveKit.far(mob, 7.0);
         if (up != null) {
            return rubble(mob, up);
         }
         return CitadelMoveKit.pick(mob, () -> away < 6.0 && Holds.can(target) ? new CitadelMoveShared.Grab(mob, target, ZOMBIE, 8.0) : null, () -> back == null ? null : rubble(mob, back));
      }

      private MobJobs.Act rubble(Mob mob, ServerPlayer prey) {
         var ground = mob.getBlockStateOn();
         return new CitadelMoveShared.Boulder(mob, prey, ZOMBIE, ground.isSolidRender(mob.level(), mob.blockPosition()) ? ground : Blocks.COBBLED_DEEPSLATE.defaultBlockState(), 1.2F, 1.0F, 2.0, 1);
      }
   };

   /** Springs back and lets a fan of bones go, then another at somebody else. */
   static final MobJobs.Job MUTANT_SKELETON = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         ServerPlayer back = CitadelMoveKit.far(mob, 7.0);
         return new CitadelMoveShared.Volley(mob, back == null ? target : back, SKELETON, new ItemStack(Items.BONE), 0.9F, 5, 13.0, 0.95, 0.02, 38.0F, 18, 2);
      }

      @Override
      void walk(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         if (away < 7.0) {
            CitadelMoveKit.backOff(mob, target, 11.0, 1.1);
         }
      }
   };

   /** Throws blocks and hunters; stands behind whoever thought they were far enough away. */
   static final MobJobs.Job MUTANT_ENDERMAN = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         ServerPlayer pest = pest(mob, level);
         if (pest != null) {
            return new CitadelMoveShared.Back(mob, pest, ENDERMAN);
         }
         ServerPlayer back = CitadelMoveKit.far(mob, 7.0);
         return CitadelMoveKit.pick(mob, () -> {
            Vec3 there = back == null ? null : CitadelMoveShared.Blink.place(mob, back);
            return there == null ? null : new CitadelMoveShared.Blink(mob, back, ENDERMAN, there);
         }, () -> back == null ? null : new CitadelMoveShared.Boulder(mob, back, ENDERMAN, Blocks.END_STONE.defaultBlockState(), 1.0F, 0.85F, 1.7, 3),
            () -> away < 6.0 && Holds.can(target) ? new CitadelMoveShared.Grab(mob, target, ENDERMAN, 8.0) : null);
      }
   };

   /** Leaps in; its blast throws seven blocks and breaks nothing. */
   static final MobJobs.Job MUTANT_CREEPER = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         ServerPlayer back = CitadelMoveKit.far(mob, 5.0), prey = back != null && mob.getRandom().nextInt(3) > 0 ? back : target;
         return !mob.onGround() || CitadelMoveKit.flat(mob, prey) > 15.0 ? null : new CitadelMoveShared.Leap(mob, prey, CREEPER, 24, 3.4, 1.2F, 7.0, at -> {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, at.x, at.y + 0.8, at.z, 1, 0.0, 0.0, 0.0, 0.0);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y + 0.6, at.z, 14, 1.4, 0.3, 1.4, 0.02);
         });
      }
   };

   // ---------------------------------------------------------------- the healing wing's dead

   /** Runs its shield through whoever is before it, and stands between the others and the hunters. */
   static final MobJobs.Job HAUNTED_GUARD = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         return away > 11.0 ? null : new CitadelMoveShared.Lunge(mob, target, SHIELD, 20, 9.0, 0.62, 1.0F, 5.0);
      }

      @Override
      void walk(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         List<Mob> others = company(mob, 14.0);
         others.removeIf(other -> other.getType() == mob.getType());
         Mob ward = nearest(mob, others);
         if (ward != null && away > 3.0) {
            Vec3 at = ward.position().add(target.position().subtract(ward.position()).multiply(1.0, 0.0, 1.0).normalize().scale(2.4));
            if (at.distanceToSqr(mob.position()) > 1.5 * 1.5) {
               CitadelMoveKit.walk(mob, at.x, at.z, 1.1);
            }
         }
      }
   };

   /** Whoever stands behind a Haunted Guard's shield takes half of what comes from the other side. */
   @SubscribeEvent
   public static void onShielded(LivingIncomingDamageEvent event) {
      if (!(event.getEntity() instanceof Mob ward) || !(event.getSource().getEntity() instanceof ServerPlayer hunter) || !(ward.level() instanceof ServerLevel level) || !MobRules.citadel()
         || ward.getTags().stream().noneMatch(tag -> tag.startsWith(CitadelSpoils.ROOM_TAG))) {
         return;
      }
      Vec3 way = hunter.position().subtract(ward.position()).multiply(1.0, 0.0, 1.0);
      if (way.lengthSqr() < 1.0) {
         return;
      }
      Vec3 line = way.normalize();
      for (Mob guard : level.getEntitiesOfClass(Mob.class, ward.getBoundingBox().inflate(4.0, 1.5, 4.0), g -> g != ward && g.isAlive() && CitadelMoves.guard(g) && !Combat.staggered(g))) {
         if (guard.getType() == ward.getType()) {
            continue;
         }
         Vec3 to = guard.position().subtract(ward.position()).multiply(1.0, 0.0, 1.0);
         double along = to.dot(line);
         if (along > 0.4 && along < way.length() && to.subtract(line.scale(along)).length() < guard.getBbWidth() * 0.5 + 0.7 && Vec3.directionFromRotation(0.0F, guard.yBodyRot).dot(line) > 0.2) {
            event.setAmount(event.getAmount() * 0.5F);
            Vec3 at = guard.position().add(line.scale(guard.getBbWidth() * 0.5 + 0.3)).add(0.0, 1.2, 0.0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 8, 0.2, 0.3, 0.2, 0.15);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.0F, 0.8F);
            return;
         }
      }
   }

   /** Circles, lunges the length of a room, and throws its head: it comes back. */
   static final MobJobs.Job BEHEADED_KNIGHT = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         ServerPlayer back = CitadelMoveKit.far(mob, 6.0);
         return CitadelMoveKit.pick(mob, () -> away < 12.0 ? new CitadelMoveShared.Lunge(mob, target, BEHEADED, 15, 12.0, 0.9, 1.0F, 3.0) : null, () -> back == null ? null : new Head(mob, back));
      }

      @Override
      void walk(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         if (away > 2.5 && away < 10.0) {
            CitadelMoveKit.circle(mob, target, 5.0, 1.0);
         }
      }
   };

   private static final class Head extends Move {
      private Display head;

      Head(Mob mob, ServerPlayer prey) {
         super(mob, prey);
      }

      @Override
      boolean step(int age) {
         this.halt();
         ItemStack skull = new ItemStack(Items.SKELETON_SKULL);
         if (age < 20) {
            this.face(this.prey.position(), age < 16 ? 20.0F : 0.0F);
            Vec3 hand = this.hands(0.3);
            if (age == 0) {
               this.head = this.show(skull, 1.1F, hand);
               this.sound(BEHEADED.warn(), 1.5F, 0.6F);
            }
            this.head.setPos(hand);
            this.puff(ParticleTypes.SOUL_FIRE_FLAME, hand, 2, 0.15, 0.01);
            if (age % 3 == 0) {
               this.lane(this.mob.position(), this.ahead(), 14.0, 0.5, BEHEADED.colour());
            }
            return true;
         }
         if (age == 20) {
            this.hide(this.head);
            Vec3 from = this.mob.position().add(0.0, Math.min(this.mob.getEyeHeight(), 2.0), 0.0), aim = this.prey.position().add(0.0, 1.0, 0.0).subtract(from);
            Vec3 flat = this.ahead().scale(0.8);
            this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            this.sound(SoundEvents.WITHER_SKELETON_AMBIENT, 1.5F, 1.3F);
            this.loose(skull, 1.1F, from, new Vec3(flat.x, aim.y / Math.max(3.0, aim.horizontalDistance() / 0.8), flat.z), 0.0, 20, 1.0F, 3.0, 33.0F, true, Wounds.Kind.BLEED, new java.util.HashSet<>());
         }
         // it waits for it
         return age < 40;
      }
   }

   /** In pairs: one before a hunter, one behind them. */
   static final MobJobs.Job HAUNTED_KNIGHT = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         Mob mate = mate(mob);
         if (away > 10.0) {
            return null;
         }
         return mate != null && behind(mob, mate) && away < 7.0 ? new CitadelMoveShared.Flank(mob, target, HAUNTED, false) : new CitadelMoveShared.Lunge(mob, target, HAUNTED, 14, 6.5, 0.7, 1.0F, 3.0);
      }

      private Mob mate(Mob mob) {
         List<Mob> others = company(mob, 16.0);
         others.removeIf(other -> other.getType() != mob.getType());
         return nearest(mob, others);
      }

      private boolean behind(Mob mob, Mob mate) {
         return mob.getId() > mate.getId();
      }

      @Override
      void walk(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         Mob mate = mate(mob);
         if (mate != null && behind(mob, mate) && away < 12.0) {
            // the side of the hunter its mate is not on
            Vec3 way = target.position().subtract(mate.position()).multiply(1.0, 0.0, 1.0);
            if (way.lengthSqr() > 0.5) {
               Vec3 at = target.position().add(way.normalize().scale(2.6));
               CitadelMoveKit.walk(mob, at.x, at.z, 1.15);
            }
         }
      }
   };

   /** Leaps and comes down like a grave slab. */
   static final MobJobs.Job RESURRECTED_KNIGHT = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         ServerPlayer pest = pest(mob, level);
         if (pest != null) {
            return new CitadelMoveShared.Back(mob, pest, RISEN);
         }
         ServerPlayer back = CitadelMoveKit.far(mob, 6.0), prey = back != null && mob.getRandom().nextBoolean() ? back : target;
         return !mob.onGround() || CitadelMoveKit.flat(mob, prey) > 14.0 ? null : new CitadelMoveShared.Leap(mob, prey, RISEN, 20, 3.0, 1.15F, Fight.blocks(mob) + 1.0, at ->
            level.sendParticles(ParticleTypes.SCULK_SOUL, at.x, at.y + 0.4, at.z, 24, 1.6, 0.2, 1.6, 0.05));
      }
   };

   /** Guard and Knight's Armour: shoulder to shoulder; two sweeps, then back into the line. */
   static final MobJobs.Job GUARD_LINE = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         return away > mob.getBbWidth() * 0.5 + 3.5 ? null : new CitadelMoveShared.Combination(mob, target, LINE);
      }

      @Override
      void walk(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         List<Mob> others = company(mob, 16.0);
         others.removeIf(other -> !CitadelMoves.line(other));
         Mob mate = nearest(mob, others);
         // the one with the lower number leads, the other keeps beside it
         if (mate == null || mate.getId() > mob.getId() || away < 3.0) {
            return;
         }
         Vec3 way = target.position().subtract(mate.position()).multiply(1.0, 0.0, 1.0);
         if (way.lengthSqr() < 1.0) {
            return;
         }
         Vec3 side = new Vec3(-way.z, 0.0, way.x).normalize().scale(mob.getBbWidth() * 0.5 + mate.getBbWidth() * 0.5 + 1.0);
         if (mob.position().subtract(mate.position()).dot(side) < 0.0) {
            side = side.scale(-1.0);
         }
         Vec3 at = mate.position().add(side);
         if (at.distanceToSqr(mob.position()) > 1.2 * 1.2) {
            CitadelMoveKit.walk(mob, at.x, at.z, 1.1);
         }
      }
   };

   // ---------------------------------------------------------------- the research wing

   /** Keeps far away and looks for whoever stands still. */
   static final MobJobs.Job WANDERING_EYE = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         return away > 24.0 ? null : new Gaze(mob, target);
      }

      @Override
      void walk(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         if (away < 10.0) {
            CitadelMoveKit.backOff(mob, target, 13.0, 1.2);
         }
      }
   };

   /** Thin lines to every hunter it sees; the one who moved least gets the beam. */
   private static final class Gaze extends Move {
      private static final int LOOK = 26, FIRE = 38, DONE = 48;
      private final Map<ServerPlayer, Vec3> before = new WeakHashMap<>();
      private final Map<ServerPlayer, Double> moved = new WeakHashMap<>();
      private Vec3 aim;

      Gaze(Mob mob, ServerPlayer prey) {
         super(mob, prey);
      }

      private void ray(Vec3 from, Vec3 to, double gap, int colour, float size) {
         Vec3 way = to.subtract(from);
         double length = way.length();
         var dot = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size);
         for (double d = 0.6; d < length; d += gap) {
            Vec3 at = from.add(way.scale(d / length));
            this.level.sendParticles(dot, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }

      @Override
      boolean step(int age) {
         Vec3 eye = this.mob.getEyePosition();
         if (age < LOOK) {
            if (age < 10 && CitadelMoveKit.flat(this.mob, this.prey) < 9.0) {
               this.push(this.to(this.prey.position()).scale(-1.0), 0.36);
            } else {
               this.halt();
            }
            if (age == 0) {
               this.sound(EYE.warn(), 1.6F, 0.8F);
            }
            for (ServerPlayer player : CitadelMoveKit.hunters(this.mob, 24.0)) {
               Vec3 last = this.before.put(player, player.position());
               this.moved.merge(player, last == null ? 0.0 : last.distanceTo(player.position()), Double::sum);
               if (age % 3 == 0) {
                  this.ray(eye, player.position().add(0.0, 1.0, 0.0), 1.1, EYE.colour(), 0.7F);
               }
            }
            this.face(this.prey.position(), 15.0F);
            return true;
         }
         this.halt();
         if (age == LOOK) {
            double least = Double.MAX_VALUE;
            for (ServerPlayer player : CitadelMoveKit.hunters(this.mob, 24.0)) {
               double far = this.moved.getOrDefault(player, 1000.0);
               if (far < least) {
                  least = far;
                  this.prey = player;
               }
            }
            if (least == Double.MAX_VALUE) {
               return false;
            }
            this.sound(SoundEvents.WARDEN_SONIC_CHARGE, 1.2F, 1.6F);
            this.sound(this.prey.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 1.6F);
         }
         if (age <= FIRE - 7) {
            // it follows a little longer, then holds: seven ticks to step out of it
            this.face(this.prey.position(), 40.0F);
            Vec3 way = this.prey.position().add(0.0, 1.0, 0.0).subtract(eye).normalize();
            this.aim = this.level.clip(new ClipContext(eye, eye.add(way.scale(26.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this.mob)).getLocation();
         }
         if (age < FIRE) {
            if (age % 2 == 0) {
               this.ray(eye, this.aim, 0.5, 0xFFFFFF, 0.9F);
            }
            this.puff(ParticleTypes.WITCH, eye, 4, 0.5, 0.0);
            return true;
         }
         if (age == FIRE) {
            this.sound(EYE.hit(), 1.6F, 1.3F);
         }
         if (age < DONE) {
            this.ray(eye, this.aim, 0.35, EYE.colour(), 2.2F);
            for (ServerPlayer player : List.copyOf(this.level.players())) {
               if (Fight.fair(player) && !this.struck.contains(player.getUUID()) && player.getBoundingBox().inflate(0.45).clip(eye, this.aim).isPresent()) {
                  this.struck.add(player.getUUID());
                  if (Fight.hurt(player, Fight.area(this.mob), this.power(1.1F))) {
                     Fight.throwBack(player, this.mob.getX(), this.mob.getZ(), Fight.blocks(this.mob), 0.35);
                     Wounds.add(player, Wounds.Kind.UNMOORED, this.mob, 1);
                  }
               }
            }
         }
         return age < DONE + 10;
      }
   }

   /** Never where the last blow was aimed: round the side, or from step to step. */
   static final MobJobs.Job FRACTURED_JOB = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> away < 7.0 ? new CitadelMoveShared.Flank(mob, target, FRACTURED, true) : null, () -> away < 10.0 ? new Dodge(mob, target) : null);
      }

      @Override
      void walk(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         if (away > 2.0 && away < 9.0) {
            CitadelMoveKit.circle(mob, target, 4.0, 1.15);
         }
      }

      @Override
      public int rest(Mob mob) {
         return 70 + mob.getRandom().nextInt(50);
      }
   };

   /** Two quick steps from side to side, then through. */
   private static final class Dodge extends Move {
      private final double side;
      private Vec3 way;

      Dodge(Mob mob, ServerPlayer prey) {
         super(mob, prey);
         this.side = mob.getRandom().nextBoolean() ? 1.0 : -1.0;
      }

      @Override
      boolean step(int age) {
         double reach = this.half() + 1.5;
         if (age < 14) {
            this.face(this.prey.position(), 40.0F);
            if (age == 0 || age == 7) {
               this.sound(FRACTURED.warn(), 1.3F, age == 0 ? 0.9F : 1.2F);
               this.puff(ParticleTypes.WITCH, this.mob.position().add(0.0, 1.0, 0.0), 14, 0.3, 0.1);
            }
            Vec3 to = this.to(this.prey.position());
            if (age % 7 < 5) {
               this.push(new Vec3(-to.z, 0.0, to.x).scale(age < 7 ? this.side : -this.side), 0.46);
            } else {
               this.halt();
            }
            return true;
         }
         if (age < 26) {
            this.halt();
            this.face(this.prey.position(), age < 23 ? 20.0F : 0.0F);
            if (age % 3 == 0) {
               this.lane(this.mob.position(), this.ahead(), 6.0, this.half() + 0.4, FRACTURED.colour());
            }
            return true;
         }
         if (age < 34) {
            if (this.way == null) {
               this.way = this.ahead();
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 1.3F);
            }
            this.push(this.way, 0.72);
            this.puff(ParticleTypes.WITCH, this.mob.position().add(0.0, 1.0, 0.0), 3, 0.2, 0.0);
            if (this.swing(reach, 150.0, 1.0F, 2.0, Wounds.Kind.BLEED) > 0) {
               this.sweep(reach, 110.0, FRACTURED.colour());
               this.sound(FRACTURED.hit(), 1.2F, 1.0F);
            }
            return true;
         }
         this.halt();
         return age < 44;
      }
   }

   /** Pincers that close and throw; crystals that break out of the floor in a line. */
   static final MobJobs.Job AMETHYST_CRAB = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         ServerPlayer pest = pest(mob, level);
         if (pest != null) {
            return new CitadelMoveShared.Back(mob, pest, CRAB);
         }
         ServerPlayer back = CitadelMoveKit.far(mob, 6.0);
         return CitadelMoveKit.pick(mob, () -> away < mob.getBbWidth() * 0.5 + 4.0 && Holds.can(target) ? new CitadelMoveShared.Grab(mob, target, CRAB, 7.0) : null,
            () -> new CitadelMoveShared.Wave(mob, back == null ? target : back, CRAB, 0.9F, 7, true));
      }
   };

   // ---------------------------------------------------------------- the council's dead

   /** Come from the sides. */
   static final MobJobs.Job DRAUGR_JOB = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         return away > 7.0 ? null : new CitadelMoveShared.Flank(mob, target, DRAUGR, true);
      }

      @Override
      void walk(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         if (away > 3.5 && away < 14.0) {
            Vec3 at = CitadelMoveKit.round(mob, target, Math.max(2.5, away * 0.6), mob.getId() % 2 == 0 ? 0.8 : -0.8);
            CitadelMoveKit.walk(mob, at.x, at.z, 1.1);
         }
      }
   };

   /** Throws one axe, then another at somebody else. */
   static final MobJobs.Job ELITE_DRAUGR = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         ServerPlayer back = CitadelMoveKit.far(mob, 6.0);
         return new CitadelMoveShared.Volley(mob, back == null ? target : back, ELITE, new ItemStack(Items.IRON_AXE), 1.3F, 1, 0.0, 0.9, 0.03, 42.0F, 17, 2);
      }
   };

   private static final class Order {
      ServerPlayer who;
      long until;
   }

   private static final Map<Mob, Order> ORDERS = new WeakHashMap<>();

   /** While a Royal Draugr's call lasts, its company goes for the hunter it named. */
   private static void obey(Mob mob, ServerLevel level) {
      Order order = ORDERS.get(mob);
      if (order == null) {
         return;
      }
      if (level.getGameTime() > order.until || !Fight.fair(order.who) || order.who.level() != level || order.who.distanceToSqr(mob) > 30.0 * 30.0) {
         ORDERS.remove(mob);
      } else if (mob.getTarget() != order.who && mob.canAttack(order.who)) {
         mob.setTarget(order.who);
      }
   }

   /** Calls the others onto one hunter for five seconds; alone it fights with a long combination. */
   static final MobJobs.Job ROYAL_DRAUGR = new Own() {
      @Override
      MobJobs.Act choose(Mob mob, ServerPlayer target, ServerLevel level, double away) {
         return CitadelMoveKit.pick(mob, () -> company(mob, 20.0).isEmpty() ? null : new Call(mob, target),
            () -> away > mob.getBbWidth() * 0.5 + 4.0 ? null : new CitadelMoveShared.Combination(mob, target, DRAUGR));
      }
   };

   private static final class Call extends Move {
      Call(Mob mob, ServerPlayer prey) {
         super(mob, prey);
      }

      @Override
      boolean step(int age) {
         this.halt();
         this.face(this.prey.position(), 15.0F);
         if (age == 0) {
            this.sound(DRAUGR.warn(), 1.6F, 0.5F);
         }
         if (age < 20) {
            this.puff(ParticleTypes.SOUL, this.hands(0.2), 3, 0.3, 0.03);
            if (age % 4 == 0) {
               DeepBoss.circle(this.level, this.prey.getX(), this.prey.getY() + 0.15, this.prey.getZ(), 1.6 - age * 0.05, 0xFF3040, 14);
            }
            return true;
         }
         if (age == 20) {
            this.mob.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            this.sound(SoundEvents.RAID_HORN.value(), 6.0F, 0.8F);
            Fx.ring(this.level, this.mob.getX(), this.mob.getY() + 1.0, this.mob.getZ(), DRAUGR.colour());
            List<Mob> all = company(this.mob, 20.0);
            all.add(this.mob);
            for (Mob other : all) {
               Order order = new Order();
               order.who = this.prey;
               order.until = this.level.getGameTime() + 100L;
               ORDERS.put(other, order);
               if (other != this.mob) {
                  other.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0));
               }
               this.puff(ParticleTypes.ANGRY_VILLAGER, other.position().add(0.0, other.getBbHeight() + 0.3, 0.0), 2, 0.2, 0.0);
            }
         }
         // the mark hangs over the hunter for as long as the call lasts; the caller itself is free again sooner
         if (age % 5 == 0) {
            Fx.glyphs(this.level, this.prey.getX(), this.prey.getY() + 2.4, this.prey.getZ(), 3, 0.15, 0.01, 0xFF3040);
         }
         return age < 32;
      }
   }
}
