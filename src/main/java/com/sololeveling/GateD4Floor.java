package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** The glass floor in a fight in The Glass Dunes (docs/gates/d4-glass-dunes.md, section 2): what has broken, what lightning has mended, what the dark panes have taken, and the sand that comes back over it. */
final class GateD4Floor {
   private static final StageMap<GateStage, GateD4Floor> ALL = new StageMap<>();
   private final Set<Long> sand = new HashSet<>();
   private final int[] knocks = new int[4];
   private boolean dark, dry;

   static GateD4Floor of(GateStage stage) {
      return ALL.computeIfAbsent(stage, s -> new GateD4Floor());
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   private static long key(int x, int z) {
      return (long)x << 32 | z & 0xFFFFFFFFL;
   }

   private static void set(GateStage stage, int x, int y, int z, Block block) {
      BlockPos at = stage.middle.offset(x, y, z);
      BlockState state = block.defaultBlockState();
      if (stage.level.getBlockState(at) != state) {
         stage.level.setBlock(at, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
      }
   }

   /** How many plates are gone. */
   int open() {
      return this.sand.size();
   }

   /** Sand underfoot, which carries no lightning: a broken plate, or the edge of the dunes. */
   boolean sandy(GateStage stage, double x, double z) {
      return this.sand.contains(key((int)Math.round(x), (int)Math.round(z))) || GateD4Pan.out(stage.arrangement, x, z) > -1.2;
   }

   /** The dark pane here that still holds, or -1. */
   int pane(GateStage stage, double x, double z) {
      int pane = GateD4Pan.pane(stage.arrangement, x, z);
      return pane >= 0 && this.knocks[pane] < 2 ? pane : -1;
   }

   /** Something comes up, or goes down, through the glass. */
   void burst(GateStage stage, double x, double z, double wide) {
      int broke = 0;
      for (int bx = (int)Math.floor(x - wide); bx <= x + wide + 1; bx++) {
         for (int bz = (int)Math.floor(z - wide); bz <= z + wide + 1; bz++) {
            double d = Math.hypot(bx - x, bz - z);
            if (d < wide - 0.5 * Sculpt.hash(bx, 7, bz) && this.breaks(stage, bx, bz)) {
               broke++;
            }
         }
      }
      Vec3 at = stage.world(x, 0.1, z);
      stage.sound(SoundEvents.GLASS_BREAK, x, 0, z, 1.0F + (float)wide * 0.5F, 0.5F);
      stage.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, x, 0, z, 0.8F + (float)wide * 0.4F, 0.5F);
      stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.LIME_STAINED_GLASS.defaultBlockState()), at.x, at.y, at.z, (int)(20 * wide), wide * 0.5, 0.2, wide * 0.5, 0.2);
      stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState()), at.x, at.y, at.z, (int)(16 * wide), wide * 0.4, 0.2, wide * 0.4, 0.2);
      if (broke > 0 && wide > 1.5) {
         stage.prop("shards", x, 0, z, stage.level.random.nextInt(360), 0).passing(34);
      }
   }

   private boolean breaks(GateStage stage, int x, int z) {
      if (GateD4Pan.out(stage.arrangement, x, z) > -1.0 || this.pane(stage, x, z) >= 0 || !this.sand.add(key(x, z))) {
         return false;
      }
      // first what is under it, so that nobody ever stands over the hollow
      set(stage, x, -2, z, FloorBlocks.STILL_SAND.get());
      set(stage, x, -1, z, Blocks.AIR);
      return true;
   }

   /** Lightning in sand makes glass: whatever plates are open here close again. */
   void mend(GateStage stage, double x, double z, double wide) {
      boolean any = false;
      for (long one : List.copyOf(this.sand)) {
         int bx = (int)(one >> 32), bz = (int)one;
         if (Math.hypot(bx - x, bz - z) < wide) {
            set(stage, bx, -1, bz, FloorBlocks.CLEAR_ICE.get());
            this.sand.remove(one);
            any = true;
            // whoever stands in it is lifted, not buried
            stage.everyone().stream().filter(p -> Math.abs(stage.x(p.getX()) - bx) < 0.8 && Math.abs(stage.z(p.getZ()) - bz) < 0.8 && stage.y(p.getY()) < 0 && stage.y(p.getY()) > -1.6).forEach(p -> p.teleportTo(p.getX(), stage.world(0, 0.02, 0).y, p.getZ()));
         }
      }
      if (any) {
         stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, x, 0, z, 1.6F, 0.6F);
      }
   }

   /** It has run its head against a dark pane. The second time the pane goes. */
   void knock(GateStage stage, int pane) {
      double[] at = GateD4Pan.PANES[stage.arrangement][pane];
      this.knocks[pane]++;
      stage.sound(SoundEvents.ANVIL_LAND, at[0], 0, at[1], 2.0F, 0.5F);
      stage.sound(SoundEvents.GLASS_BREAK, at[0], 0, at[1], 2.0F, 0.4F);
      Vec3 w = stage.world(at[0], 0.1, at[1]);
      stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.GREEN_STAINED_GLASS.defaultBlockState()), w.x, w.y, w.z, 60, 1.4, 0.1, 1.4, 0.2);
      if (!this.dark) {
         this.dark = true;
         stage.say("dark");
      }
   }

   /** After it has got loose: a pane that has been struck twice is gone. */
   void loose(GateStage stage, double x, double z) {
      int pane = GateD4Pan.pane(stage.arrangement, x, z);
      if (pane >= 0 && this.knocks[pane] >= 2) {
         double[] at = GateD4Pan.PANES[stage.arrangement][pane];
         this.burst(stage, at[0], at[1], GateD4Pan.PANE + 0.4);
      }
   }

   void told(GateStage stage) {
      if (!this.dry) {
         this.dry = true;
         stage.say("sand");
      }
   }

   /** The sand comes home: everything as near to the dunes as this is covered. {@code from} and {@code to} are how far in, in blocks. */
   static void covers(GateStage stage, double from, double to) {
      for (int x = -30; x <= 30; x++) {
         for (int z = -40; z <= 41; z++) {
            double in = 10 - GateD4Pan.out(stage.arrangement, x, z) + 1.6 * Sculpt.hash(x / 2, 9, z / 2);
            if (in >= from && in < to && in > 10) {
               set(stage, x, -2, z, FloorBlocks.STILL_SAND.get());
               set(stage, x, -1, z, FloorBlocks.STILL_SAND.get());
            }
         }
      }
      // and the crust on the dunes, from their feet up
      for (int x = -44; x <= 44; x++) {
         for (int z = -54; z <= 46; z++) {
            double out = GateD4Pan.out(stage.arrangement, x, z);
            if (out > 0 && 18 - out >= from && 18 - out < to) {
               int y = GateD4Place.top(stage.arrangement, x, z);
               if (!stage.level.getBlockState(stage.middle.offset(x, y, z)).isAir()) {
                  set(stage, x, y, z, FloorBlocks.STILL_SAND.get());
               }
            }
         }
      }
   }
}
