package com.sololeveling;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Shooters: keep away, change place, a spread of three (docs/MOB-OVERHAUL.md, section 6; docs/jobs/shoot.md). Their own shots are counted in {@link JobShootSpread}. */
final class JobShoot implements MobJobs.Job {
   private static final Set<String> SLOW = Set.of("born_in_chaos_v1:decrepit_skeleton", "born_in_chaos_v1:siamese_skeletons", "cataclysm:drowned_host", "grimoireofgaia:sporeling",
      "minecraft:bogged", "minecraft:drowned", "minecraft:shulker", "species:leaf_hanger", "threateningly_mobs:baby_horsehoe_crab", "threateningly_mobs:flower_of_dragon");
   /** These never leave their place, or (the breeze) leap about by themselves. */
   private static final Set<String> STAYS = Set.of("minecraft:shulker", "minecraft:breeze", "species:leaf_hanger", "threateningly_mobs:flower_of_dragon");
   /** Without a shot of its own for this long it throws. */
   private static final long QUIET = 200L;

   /** What a shooter remembers. */
   static final class Quiver {
      int shots;
      /** The next one is a spread, since when. */
      boolean ready;
      long readyAt, lastShot, back, stepped;
      /** Time for another place. */
      boolean leave;
   }

   private static final Map<Mob, Quiver> QUIVERS = new WeakHashMap<>();

   static Quiver quiver(Mob mob) {
      return QUIVERS.computeIfAbsent(mob, m -> {
         Quiver quiver = new Quiver();
         // time to show whether it has shots of its own
         quiver.lastShot = m.level().getGameTime();
         return quiver;
      });
   }

   private static String id(Mob mob) {
      return mob.getType().builtInRegistryHolder().key().location().toString();
   }

   static boolean slow(Mob mob) {
      return SLOW.contains(id(mob)) || mob.getBbWidth() > 2.0F;
   }

   /** The next shot will be a spread: a click and light at its eyes. */
   static void glint(Mob mob, ServerLevel level, boolean first) {
      int colour = Wounds.of(mob).colour;
      Fx.shards(level, mob.getX(), mob.getEyeY(), mob.getZ(), first ? 10 : 4, mob.getBbWidth() * 0.4, 0.06, colour);
      if (first) {
         Fx.ring(level, mob.getX(), mob.getEyeY(), mob.getZ(), colour);
         level.playSound(null, mob.getX(), mob.getEyeY(), mob.getZ(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.HOSTILE, 1.6F, 0.7F);
      }
   }

   private static boolean strafes(Mob mob) {
      return mob.goalSelector.getAvailableGoals().stream().anyMatch(goal -> goal.isRunning() && goal.getGoal() instanceof RangedBowAttackGoal<?>);
   }

   @Override
   public void roam(Mob mob, ServerPlayer target, ServerLevel level) {
      Quiver quiver = quiver(mob);
      if (quiver.ready) {
         glint(mob, level, false);
      }
      if (mob.isPassenger() || STAYS.contains(id(mob)) || JobFlankSteer.walking(mob) || !mob.getSensing().hasLineOfSight(target)) {
         return;
      }
      boolean slow = slow(mob);
      long now = level.getGameTime();
      double d = JobFlankSteer.flat(mob, target), mine = JobFlankSteer.angle(mob, target), way = mob.getRandom().nextBoolean() ? 1.0 : -1.0;
      if (quiver.leave && d < 24.0) {
         // another place, seen from the hunter a good way round
         quiver.leave = false;
         quiver.stepped = now;
         double turn = way * (slow ? 0.6 : 0.9 + mob.getRandom().nextDouble() * 0.4);
         JobFlankSteer.walk(mob, target, slow ? 1.0 : 1.3, slow ? 35 : 45, false, Math.clamp(d, 8.0, 13.0), mine + turn, mine - turn, mine + turn * 0.5, mine - turn * 0.5);
         return;
      }
      double near = (slow ? 4.0 : 6.0) + mob.getBbWidth() * 0.5;
      if (d < near && now >= quiver.back) {
         // away, but not for ever: whoever follows gets their blows in
         quiver.back = now + (slow ? 120 : 75);
         quiver.stepped = now;
         JobFlankSteer.walk(mob, target, slow ? 1.0 : 1.35, slow ? 20 : 28, false, near + (slow ? 3.0 : 5.0), mine, mine + way * 0.5, mine - way * 0.5, mine + way * 1.1, mine - way * 1.1);
         return;
      }
      // a step aside right after a shot, never while it draws or loads; bowmen of the game do it by themselves, and a blaze would never finish its burst
      boolean own = now - quiver.lastShot < QUIET;
      if (d < 20.0 && d > 2.0 && now - quiver.stepped >= (slow ? 80 : 40) && !mob.isUsingItem() && (!own || now - quiver.lastShot < 15L) && !strafes(mob) && !"minecraft:blaze".equals(id(mob))) {
         quiver.stepped = now;
         double turn = way * (slow ? 1.8 : 3.0) / d;
         JobFlankSteer.walk(mob, target, slow ? 0.9 : 1.25, 14, false, d, mine + turn, mine - turn);
      }
   }

   /** Those without shots of their own just now (the guardian's ray, a drowned without a trident, a shulker's seeking bullets) throw three things at once. */
   @Override
   public MobJobs.Act begin(Mob mob, ServerPlayer target, ServerLevel level) {
      double d = JobFlankSteer.flat(mob, target);
      if (level.getGameTime() - quiver(mob).lastShot < QUIET || d < 3.5 || d > 22.0 || Math.abs(mob.getY() - target.getY()) > 12.0 || !mob.getSensing().hasLineOfSight(target)) {
         return null;
      }
      return new Volley(mob, target, level);
   }

   private static Block thing(Mob mob) {
      return switch (id(mob)) {
         case "minecraft:guardian", "minecraft:drowned", "cataclysm:drowned_host", "cataclysm:deepling_angler" -> Blocks.PRISMARINE;
         case "grimoireofgaia:mermaid", "grimoireofgaia:cecaelia" -> Blocks.TUBE_CORAL_BLOCK;
         case "grimoireofgaia:deathword" -> Blocks.BOOKSHELF;
         case "grimoireofgaia:satyress" -> Blocks.MOSS_BLOCK;
         case "grimoireofgaia:sporeling" -> Blocks.BROWN_MUSHROOM_BLOCK;
         case "minecraft:shulker" -> Blocks.PURPUR_BLOCK;
         case "minecraft:blaze" -> Blocks.MAGMA_BLOCK;
         case "minecraft:breeze" -> Blocks.TUFF;
         case "mowziesmobs:umvuthana_crane" -> Blocks.OCHRE_FROGLIGHT;
         case "species:leaf_hanger" -> Blocks.OAK_LEAVES;
         case "threateningly_mobs:flower_of_dragon" -> Blocks.FLOWERING_AZALEA_LEAVES;
         case "threateningly_mobs:baby_horsehoe_crab" -> Blocks.MUD;
         case "threateningly_mobs:ice_fairy_guardian", "minecraft:stray" -> Blocks.PACKED_ICE;
         case "rottencreatures:glacial_hunter" -> Blocks.BLUE_ICE;
         case "minecraft:pillager", "graveyard:corrupted_pillager" -> Blocks.COBBLESTONE;
         case "minecraft:bogged" -> Blocks.MUDDY_MANGROVE_ROOTS;
         default -> Families.of(mob) == Families.Family.UNDEAD ? Blocks.BONE_BLOCK : Blocks.COBBLESTONE;
      };
   }

   /** Three rings on the ground, side by side; then three things fly to them. Under water, where nothing thrown gets far, three jets instead. */
   private static final class Volley implements MobJobs.Act {
      private static final double RADIUS = 1.5;
      /** A jet's time from mouth to mark. */
      private static final int JET = 6;
      private final Mob mob;
      private final ServerPlayer target;
      private final ServerLevel level;
      private final int warn, colour;
      private final float share;
      private final Vec3[] at = new Vec3[3];
      private boolean wet;

      Volley(Mob mob, ServerPlayer target, ServerLevel level) {
         this.mob = mob;
         this.target = target;
         this.level = level;
         boolean slow = slow(mob);
         this.warn = slow ? 28 : 20;
         this.share = slow ? 0.9F : 0.7F;
         this.colour = Wounds.of(mob).colour;
      }

      private Vec3 mouth() {
         Vec3 way = this.at[0].subtract(this.mob.position());
         double l = Math.max(0.1, way.horizontalDistance()), out = this.mob.getBbWidth() * 0.4;
         return new Vec3(this.mob.getX() + way.x / l * out, this.mob.getEyeY(), this.mob.getZ() + way.z / l * out);
      }

      private void aim() {
         Vec3 from = this.mob.position(), way = this.target.position().subtract(from);
         // side by side with a gap to stand in between, however near or far the hunter is
         double turn = Math.min(0.9, 3.6 / Math.max(1.0, way.horizontalDistance()));
         this.at[0] = this.ground(from.add(way));
         this.at[1] = this.ground(from.add(way.yRot((float)turn)));
         this.at[2] = this.ground(from.add(way.yRot((float)-turn)));
      }

      /** The ground there, if it is near the hunter's own height. */
      private Vec3 ground(Vec3 to) {
         var hit = this.level.clip(new net.minecraft.world.level.ClipContext(to.add(0.0, 1.5, 0.0), to.add(0.0, -2.5, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this.mob));
         return hit.getType() == net.minecraft.world.phys.HitResult.Type.MISS ? to : hit.getLocation();
      }

      @Override
      public boolean tick(int age) {
         if (!Fight.fair(this.target) || this.target.level() != this.level) {
            return false;
         }
         JobFlankSteer.hold(this.mob);
         JobFlankSteer.watch(this.mob, this.target);
         if (age == 0) {
            this.mob.getNavigation().stop();
            this.mob.playAmbientSound();
            this.level.playSound(null, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ(), SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), SoundSource.HOSTILE, 1.6F, 0.6F);
         }
         // the marks follow until twelve ticks before the throw, and then stay
         if (age <= this.warn - 12 && age % 2 == 0) {
            this.aim();
         }
         if (age < this.warn) {
            if (age % 4 == 0) {
               Fx.shards(this.level, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ(), 4, this.mob.getBbWidth() * 0.4, 0.05, this.colour);
               for (Vec3 to : this.at) {
                  for (int i = 0; i < 14; i++) {
                     double a = Math.PI * 2 * i / 14;
                     Fx.motes(this.level, to.x + Math.cos(a) * RADIUS, to.y + 0.12, to.z + Math.sin(a) * RADIUS, 1, 0.02, 0.0, this.colour);
                  }
               }
            }
            if (age == this.warn - 12) {
               this.level.playSound(null, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ(), SoundEvents.CROSSBOW_LOADING_END.value(), SoundSource.HOSTILE, 1.6F, 0.7F);
            }
            return true;
         }
         float amount = MobJobs.power(this.mob, this.share);
         Vec3 from = this.mouth();
         if (age == this.warn) {
            this.wet = this.mob.isInWater() || this.target.isInWater();
            JobFlankSteer.face(this.mob, this.target);
            this.mob.swing(InteractionHand.MAIN_HAND, true);
            this.level.playSound(null, from.x, from.y, from.z, this.wet ? SoundEvents.PLAYER_SPLASH_HIGH_SPEED : SoundEvents.SNOWBALL_THROW, SoundSource.HOSTILE, 1.6F, 0.6F);
            if (!this.wet) {
               float size = (float)Math.clamp(this.mob.getBbWidth() * 0.6, 0.4, 0.9);
               for (Vec3 to : this.at) {
                  Fight.hurl(this.mob, from, to, thing(this.mob).defaultBlockState(), size, amount, RADIUS, to == this.at[0] ? Wounds.of(this.mob) : null);
               }
               return false;
            }
         }
         int t = age - this.warn;
         for (Vec3 to : this.at) {
            Vec3 on = from.lerp(to.add(0.0, 0.8, 0.0), Math.min(1.0, (t + 1.0) / JET));
            this.level.sendParticles(ParticleTypes.BUBBLE, on.x, on.y, on.z, 14, 0.25, 0.25, 0.25, 0.05);
            Fx.motes(this.level, on.x, on.y, on.z, 3, 0.15, 0.01, this.colour);
         }
         if (t < JET) {
            return true;
         }
         for (Vec3 to : this.at) {
            Fx.ring(this.level, to.x, to.y + 0.3, to.z, this.colour);
            Fight.burst(this.mob, to.x, to.y, to.z, RADIUS, amount, Fight.blocks(this.mob));
         }
         this.level.playSound(null, this.at[0].x, this.at[0].y, this.at[0].z, SoundEvents.GENERIC_SPLASH, SoundSource.HOSTILE, 1.4F, 0.7F);
         return false;
      }

      @Override
      public void stop() {
         quiver(this.mob).leave = true;
      }
   }
}
