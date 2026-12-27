package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** What a fight in The Wishing Well keeps in mind (docs/gates/e4-wishing-well.md, sections 2 and 7): the great coins, and the water that carries everyone up. */
final class GateE4Fight {
   private static final StageMap<GateStage, GateE4Fight> ALL = new StageMap<>();
   /** A great coin: whole, cracked, going under, coming up again. */
   static final int WHOLE = 0, CRACKED = 1, GONE = 2, BACK = 3;
   /** Ticks until a lost one is turned up again. */
   static final int LOST = 900;
   private final int[] coins = new int[4], since = new int[4], ids = {-1, -1, -1, -1};
   private boolean once;

   static GateE4Fight of(GateStage stage) {
      return ALL.computeIfAbsent(stage, s -> new GateE4Fight());
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static void spray(ServerLevel level, double x, double y, double z, int count, double wide, double speed) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RAW_GOLD_BLOCK.defaultBlockState()), x, y + 0.2, z, count, wide, 0.15, wide, speed);
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CUT_COPPER.defaultBlockState()), x, y + 0.2, z, count / 3 + 1, wide, 0.15, wide, speed);
   }

   // ---------------------------------------------------------------- the great coins

   void lay(GateStage stage) {
      for (int i = 0; i < 4; i++) {
         double[] at = GateE4Well.GREATS[stage.arrangement][i];
         this.ids[i] = stage.prop("great", at[0], 0, at[1], i * 77, WHOLE).getId();
      }
   }

   /** The great coin that lies here and would hold, or -1. */
   int under(GateStage stage, double x, double z) {
      for (int i = 0; i < 4; i++) {
         double[] at = GateE4Well.GREATS[stage.arrangement][i];
         if (this.coins[i] < GONE && Math.hypot(x - at[0], z - at[1]) < GateE4Well.GREAT + 0.4) {
            return i;
         }
      }
      return -1;
   }

   private void turn(GateStage stage, int i, int state) {
      this.coins[i] = state;
      this.since[i] = stage.age;
      if (stage.level.getEntity(this.ids[i]) instanceof FloorProp prop) {
         prop.state(state);
      }
   }

   /** Something has hit it from below. */
   void bump(GateStage stage, int i) {
      double[] at = GateE4Well.GREATS[stage.arrangement][i];
      boolean goes = this.coins[i] == CRACKED;
      this.turn(stage, i, goes ? GONE : CRACKED);
      stage.sound(SoundEvents.BELL_BLOCK, at[0], 0.5, at[1], 3.0F, 0.5F);
      stage.sound(SoundEvents.ANVIL_LAND, at[0], 0.5, at[1], 1.2F, 0.5F);
      if (goes) {
         stage.sound(SoundEvents.COPPER_BREAK, at[0], 0.5, at[1], 2.4F, 0.5F);
      }
      Vec3 w = stage.world(at[0], 0, at[1]);
      spray(stage.level, w.x, w.y, w.z, 60, 1.6, 0.2);
      if (!this.once) {
         this.once = true;
         stage.say("once");
      }
   }

   /** Everything it has eaten comes up again. */
   void whole(GateStage stage) {
      for (int i = 0; i < 4; i++) {
         if (this.coins[i] == GONE) {
            this.turn(stage, i, BACK);
         } else if (this.coins[i] == CRACKED) {
            this.turn(stage, i, WHOLE);
         }
      }
   }

   void tick(GateStage stage) {
      for (int i = 0; i < 4; i++) {
         if (this.coins[i] == GONE && stage.age - this.since[i] > LOST) {
            double[] at = GateE4Well.GREATS[stage.arrangement][i];
            this.turn(stage, i, BACK);
            stage.sound(SoundEvents.COPPER_PLACE, at[0], 0.5, at[1], 2.0F, 0.6F);
         } else if (this.coins[i] == BACK && stage.age - this.since[i] > 30) {
            this.turn(stage, i, WHOLE);
         }
      }
   }

   /** Moves a hunter along by so much a tick, on top of their own steps: a plain push from here would stop them walking. */
   static void drift(ServerPlayer hunter, double x, double z) {
      Vec3 known = hunter.getKnownMovement();
      double keeps = hunter.onGround() ? 0.546 : 0.91, much = hunter.onGround() ? 0.454 : 0.09;
      hunter.setDeltaMovement(Math.clamp(known.x, -0.6, 0.6) * keeps + x * much, Math.min(known.y, 0.0), Math.clamp(known.z, -0.6, 0.6) * keeps + z * much);
      hunter.hurtMarked = true;
   }

   // ---------------------------------------------------------------- the ending

   /** The water lifts everyone, softly, and keeps them off the wall. */
   static void carry(GateStage stage, double water) {
      for (ServerPlayer hunter : stage.everyone()) {
         if (hunter.isSpectator() || hunter.isCreative()) {
            continue;
         }
         double x = stage.x(hunter.getX()), y = stage.y(hunter.getY()), z = stage.z(hunter.getZ()), to = water - 1.05, r = Math.hypot(x, z);
         if (y > to + 0.15) {
            continue;
         }
         double free = GateE4Well.wide(to + 2.6) - (to > GateE4Well.NECK - 4 ? 2.6 : 3.2);
         hunter.stopRiding();
         hunter.fallDistance = 0.0F;
         if (to - y > 3.5) {
            // caught under something
            double f = r > free ? free / r : 1.0;
            Vec3 at = stage.world(x * f, to, z * f);
            hunter.teleportTo(at.x, at.y, at.z);
            stage.level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 1.0, at.z, 30, 0.5, 0.1, 0.5, 0.1);
            continue;
         }
         // it goes on as it was going, a little slower, and up
         Vec3 known = hunter.getKnownMovement();
         double vx = Math.clamp(known.x, -0.2, 0.2) * 0.88, vz = Math.clamp(known.z, -0.2, 0.2) * 0.88;
         if (r > free) {
            double in = Math.min(0.45, 0.06 + (r - free) * 0.22);
            vx = -x / r * in;
            vz = -z / r * in;
         }
         hunter.setDeltaMovement(vx, Math.clamp((to - y) * 0.45 + 0.08, 0.08, 0.7), vz);
         hunter.hurtMarked = true;
      }
   }

   /** The candles go out as the water comes to them. */
   static void douse(GateStage stage, double from, double to) {
      for (int[] at : GateE4Place.candles(stage.arrangement)) {
         if (at[1] >= from && at[1] < to) {
            BlockPos place = stage.middle.offset(at[0], at[1], at[2]);
            BlockState state = stage.level.getBlockState(place);
            if (state.getBlock() instanceof CandleBlock && state.getValue(CandleBlock.LIT)) {
               stage.level.setBlock(place, state.setValue(CandleBlock.LIT, false), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
               stage.sound(SoundEvents.CANDLE_EXTINGUISH, at[0], at[1], at[2], 1.2F, 0.9F);
               Vec3 w = stage.world(at[0], at[1] + 0.6, at[2]);
               stage.level.sendParticles(ParticleTypes.SMOKE, w.x, w.y, w.z, 8, 0.15, 0.1, 0.15, 0.01);
            }
         }
      }
   }

   /** The well is full: real water between the kerbs, and something under it that holds. */
   static void fill(GateStage stage) {
      int wide = (int)GateE4Well.MOUTH + 1;
      for (int x = -wide; x <= wide; x++) {
         for (int z = -wide; z <= wide; z++) {
            if (Math.hypot(x, z) >= GateE4Well.MOUTH) {
               continue;
            }
            for (int y = GateE4Well.TOP - 2; y < GateE4Well.TOP; y++) {
               BlockPos at = stage.middle.offset(x, y, z);
               BlockState old = stage.level.getBlockState(at);
               if (y == GateE4Well.TOP - 1 || old.canBeReplaced()) {
                  stage.level.setBlock(at, (y < GateE4Well.TOP - 1 ? Blocks.BARRIER : Blocks.WATER).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
               }
            }
         }
      }
   }

   /** Whoever is still, or again, down in the well is set on top of the water. */
   static void top(GateStage stage) {
      for (ServerPlayer hunter : stage.everyone()) {
         double x = stage.x(hunter.getX()), y = stage.y(hunter.getY()), z = stage.z(hunter.getZ()), r = Math.hypot(x, z);
         if (y > GateE4Well.TOP - 2.5 || hunter.isCreative() || hunter.isSpectator()) {
            continue;
         }
         double f = r > 6.0 ? 6.0 / r : 1.0;
         Vec3 at = stage.world(x * f, GateE4Well.TOP - 0.9, z * f);
         hunter.setDeltaMovement(Vec3.ZERO);
         hunter.fallDistance = 0.0F;
         hunter.teleportTo(at.x, at.y, at.z);
      }
   }

   /** Where the heap was the coins run flat. */
   static void flat(GateStage stage, double above) {
      List<int[]> all = new ArrayList<>(GateE4Place.heap(stage.arrangement));
      for (int[] at : all) {
         if (at[1] >= above) {
            stage.level.setBlock(stage.middle.offset(at[0], at[1], at[2]), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
         }
      }
   }
}
