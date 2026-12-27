package com.sololeveling;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** What a fight in The Chained Falls keeps in mind (docs/gates/d2-chained-falls.md, section 2): which chain still holds, what the bollards have taken, and where the water is. */
final class GateD2Fight {
   private static final StageMap<GateStage, GateD2Fight> ALL = new StageMap<>();
   /** A bollard: made fast to, let go, dented, torn out. */
   static final int HOLDS = 0, LOOSE = 1, DENTED = 2, TORN = 3;
   private final int[][] ids = {{-1, -1}, {-1, -1}, {-1, -1}}, bumps = new int[3][2];
   /** The lowest tier that is still dry, and when the one below it was given up. */
   int tier;
   private int broke = -10000;
   private boolean told;

   static GateD2Fight of(GateStage stage) {
      return ALL.computeIfAbsent(stage, s -> new GateD2Fight());
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static void splash(ServerLevel level, double x, double y, double z, int count, double wide, double speed) {
      level.sendParticles(ParticleTypes.SPLASH, x, y + 0.2, z, count, wide, 0.1, wide, speed);
      level.sendParticles(ParticleTypes.CLOUD, x, y + 0.2, z, count / 8 + 1, wide * 0.7, 0.1, wide * 0.7, 0.02);
   }

   static void rust(ServerLevel level, double x, double y, double z, int count, double wide) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState()), x, y, z, count, wide, wide, wide, 0.1);
      level.sendParticles(ParticleTypes.CRIT, x, y, z, count / 3 + 1, wide, wide, wide, 0.3);
   }

   void lay(GateStage stage) {
      for (int t = 0; t < 3; t++) {
         for (int i = 0; i < 2; i++) {
            double[] at = GateD2Falls.POSTS[stage.arrangement][t][i];
            this.ids[t][i] = stage.prop("bollard", at[0], GateD2Falls.TIER[t], at[1], at[0] > 0 ? 90 : -90, HOLDS).getId();
         }
      }
   }

   /** The bollard within {@code by} of this place that still stands, as tier * 2 + which, or -1. */
   int post(GateStage stage, double x, double y, double z, double by) {
      int t = GateD2Falls.tierOf(y);
      for (int i = 0; i < 2; i++) {
         double[] at = GateD2Falls.POSTS[stage.arrangement][t][i];
         if (this.bumps[t][i] < 2 && Math.hypot(x - at[0], z - at[1]) < by) {
            return t * 2 + i;
         }
      }
      return -1;
   }

   private void show(GateStage stage, int t, int i, int state) {
      if (stage.level.getEntity(this.ids[t][i]) instanceof FloorProp prop) {
         prop.state(state);
      }
   }

   /** The water of the last chain has come up, so the next may go. */
   boolean ready(GateStage stage) {
      return stage.age - this.broke > GateD2Falls.LANDS + GateD2Falls.RISES * 0.8;
   }

   /** Something pulls at this bollard with all its might. True if the river's chain breaks for it. */
   boolean pull(GateStage stage, int post) {
      int t = post / 2, i = post % 2;
      double[] at = GateD2Falls.POSTS[stage.arrangement][t][i];
      Vec3 w = stage.world(at[0], GateD2Falls.TIER[t] + 1.4, at[1]);
      rust(stage.level, w.x, w.y, w.z, 50, 0.4);
      stage.sound(SoundEvents.ANVIL_LAND, at[0], GateD2Falls.TIER[t] + 1, at[1], 1.6F, 0.5F);
      if (t == this.tier && t < 2 && this.ready(stage)) {
         this.snap(stage);
         if (!this.told) {
            this.told = true;
            stage.say("held");
         }
         return true;
      }
      this.bumps[t][i]++;
      this.show(stage, t, i, this.bumps[t][i] >= 2 ? TORN : DENTED);
      stage.sound(SoundEvents.BELL_BLOCK, at[0], GateD2Falls.TIER[t] + 1, at[1], 2.0F, 0.5F);
      return false;
   }

   /** The chain over this tier parts, and the river that hung on it comes down. */
   void snap(GateStage stage) {
      if (this.tier >= 2) {
         return;
      }
      int t = this.tier++;
      this.broke = stage.age;
      stage.mood(GateD2Falls.ONE + t);
      double y = GateD2Falls.TIER[t], z = GateD2Falls.CHAINS[t][0] - (t == 0 ? 5 : 3);
      for (int i = 0; i < 2; i++) {
         this.show(stage, t, i, LOOSE);
      }
      stage.sound(SoundEvents.CHAIN_BREAK, 0, y + 12, z, 5.0F, 0.4F);
      stage.sound(SoundEvents.ANVIL_DESTROY, 0, y + 12, z, 3.0F, 0.5F);
      stage.after(GateD2Falls.DROPS, () -> stage.sound(SoundEvents.CHAIN_FALL, 0, y + 2, z, 5.0F, 0.4F));
      stage.after(GateD2Falls.LANDS - 6, () -> stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0, y + 1, z, 5.0F, 0.4F));
      stage.after(GateD2Falls.LANDS, () -> {
         stage.sound(SoundEvents.GENERIC_EXPLODE.value(), 0, y + 1, z, 2.0F, 0.5F);
         stage.sound(SoundEvents.PLAYER_SPLASH, 0, y + 1, z, 5.0F, 0.4F);
         for (int i = 0; i < 24; i++) {
            Vec3 at = stage.world(-22 + 44 * stage.level.random.nextDouble(), y, z - 7 + 14 * stage.level.random.nextDouble());
            splash(stage.level, at.x, at.y, at.z, 30, 1.6, 0.4);
         }
         for (ServerPlayer one : stage.hunters()) {
            if (GateD2Falls.tierOf(stage.y(one.getY())) == t) {
               // it knocks, it does not hurt
               Fight.throwBack(one, one.getX(), one.getZ() - 1.0, 2.5, 0.3);
            }
         }
      });
      stage.after(GateD2Falls.LANDS + 30, () -> stage.say("climb"));
   }

   double water(GateStage stage) {
      return this.tier == 0 ? -1.0 : GateD2Falls.water(GateD2Falls.ONE + this.tier - 1, stage.age - this.broke);
   }

   /** A place on this tier to stand on, as near to here as may be: x, z. */
   static double[] spot(int arrangement, int tier, double x, double z) {
      double z0 = tier == 0 ? 15.0 : tier == 1 ? -4.0 : -28.0, z1 = tier == 0 ? 30.0 : tier == 1 ? 1.5 : -15.5;
      z = Math.clamp(z, z0, z1);
      double most = GateD2Falls.wide(z) - 4.0;
      x = Math.clamp(x, -most, most);
      for (double[] post : GateD2Falls.POSTS[arrangement][tier]) {
         double dx = x - post[0], dz = z - post[1], d = Math.hypot(dx, dz);
         if (d < 3.4) {
            // beside it, on the side of the middle
            x = post[0] - Math.signum(post[0]) * 3.4;
         }
      }
      if (tier == 0 && arrangement == 0 && x > 14.5) {
         x = 14.5;
      }
      return new double[]{x, z};
   }

   void tick(GateStage stage) {
      if (this.tier == 0 || stage.age % 5 != 0) {
         return;
      }
      double water = this.water(stage);
      if (stage.age % 20 == 0 && !this.ready(stage)) {
         stage.sound(SoundEvents.WATER_AMBIENT, 0, water + 1, GateD2Falls.CHAINS[this.tier - 1][0], 3.0F, 0.6F);
      }
      // whoever of the creatures is still down there comes up with the water
      for (Mob mob : stage.level.getEntitiesOfClass(FloorMob.class, new net.minecraft.world.phys.AABB(stage.middle).inflate(60.0), m -> m.isAlive() && m.stage == stage && m != stage.lord())) {
         if (stage.y(mob.getY()) < water - 0.9 && GateD2Falls.tierOf(stage.y(mob.getY())) < this.tier) {
            double[] to = spot(stage.arrangement, this.tier, stage.x(mob.getX()), stage.z(mob.getZ()) - 18.0);
            stage.move(mob, to[0], GateD2Falls.TIER[this.tier], to[1]);
            splash(stage.level, mob.getX(), mob.getY(), mob.getZ(), 30, 0.5, 0.2);
         }
      }
   }

   /** Moves a hunter along by so much a tick, on top of their own steps. */
   static void drift(ServerPlayer hunter, double x, double z) {
      Vec3 known = hunter.getKnownMovement();
      double keeps = hunter.onGround() ? 0.546 : 0.91, much = hunter.onGround() ? 0.454 : 0.09;
      hunter.setDeltaMovement(Math.clamp(known.x, -0.6, 0.6) * keeps + x * much, Math.min(known.y, 0.0), Math.clamp(known.z, -0.6, 0.6) * keeps + z * much);
      hunter.hurtMarked = true;
   }
}
