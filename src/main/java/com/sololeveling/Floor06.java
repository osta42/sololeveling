package com.sololeveling;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 6, the Pump House (docs/floors/06-pump-house.md): two glass pistons beat like a heart over two lakes of violet
 * fluid, and everything on the floor keeps their time ({@link Floor06Pump}). Four kinds of machine hold it.
 */
public final class Floor06 extends FloorPlan {
   static DeferredHolder<EntityType<?>, EntityType<Floor06Machines.Spigot>> spigot;
   static DeferredHolder<EntityType<?>, EntityType<Floor06Machines.Turncock>> turncock;
   static DeferredHolder<EntityType<?>, EntityType<Floor06Machines.Bellows>> bellows;
   static DeferredHolder<EntityType<?>, EntityType<Floor06Machines.Governor>> governor;
   /** Ticks a hunter who fell into a tank stays thinned, and what is left of their damage meanwhile. */
   static final int THIN = 160;
   static final float THINNED = 0.8F;
   private static final int MACHINES = 16;

   /** The beat of the fight going on. */
   Floor06Pump pump;
   /** Where each hunter was last seen going down. */
   private final Map<UUID, Vec3> down = new HashMap<>();
   final Map<UUID, Long> thinned = new HashMap<>();

   public Floor06() {
      super(6);
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-66, -14, -50, 66, 50, 45);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 38);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 3, -30);
   }

   /** "Valves": the hide takes its fifth only while they are shut ({@link Floor06Machines.Machine#hurt}). */
   @Override
   public boolean ownTwist() {
      return true;
   }

   /** The fluid's surface is at -6; whoever comes down to it has fallen. */
   @Override
   public int fallBelow() {
      return -5;
   }

   @Override
   public float fallCost() {
      return 0.12F;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      if (y < -0.6) {
         return false;
      }
      for (int i = 0; i < 8; i++) {
         double a = Math.PI / 4 * i;
         if (Double.isNaN(ground((int)Math.round(x + Math.cos(a) * 1.6), (int)Math.round(z + Math.sin(a) * 1.6))) && inTank(x + Math.cos(a) * 1.6, z + Math.sin(a) * 1.6)) {
            return false;
         }
      }
      return true;
   }

   private static double fromPiston(double x, double z) {
      return Math.hypot(Math.abs(x) - 32, z + 6);
   }

   private static boolean inTank(double x, double z) {
      double d = fromPiston(x, z);
      return d >= 7.5 && d < 24;
   }

   private static boolean hall(int x, int z) {
      return Math.abs(x) <= 62 && z >= -42 && z <= 27;
   }

   private static boolean gate(int x, int z) {
      return Math.abs(x) <= 13 && z >= 28 && z <= 43;
   }

   private static boolean apse(int x, int z) {
      return z < -42 && Math.hypot(x, z + 42) <= 6.3;
   }

   private static boolean niche(int x, int z) {
      return Math.abs(x) >= 63 && Math.abs(x) <= 64 && z >= 8 && z <= 12;
   }

   private static boolean open(int x, int z) {
      return hall(x, z) || gate(x, z) || apse(x, z) || niche(x, z);
   }

   /** Where feet are at this place, in half blocks, or NaN over a tank and in the walls. */
   static double ground(int x, int z) {
      if (!open(x, z)) {
         return Double.NaN;
      }
      if (gate(x, z) || niche(x, z)) {
         return 0;
      }
      int out = Math.abs(x) - 32;
      double d = fromPiston(x, z), h = 0;
      if (d < 24) {
         boolean west = x < 0;
         if (d < 7.5) {
            return Double.NaN;
         }
         if (d < 14.4) {
            return west ? 0 : 5;
         }
         if (Math.abs(z + 6) <= 2) {
            h = west ? 0 : 5.0 * (24 - Math.abs(out)) / 10;
         } else if (Math.abs(out) <= 2 && z < -6) {
            double r = -6 - z - 14;
            h = west ? 3 * r / 10 : 5 - 2 * r / 10;
         } else {
            return Double.NaN;
         }
      } else if (z <= -30 || Math.abs(x) <= 14 && z <= -22) {
         h = 3;
      } else if (Math.abs(x) <= 10 && z <= -16) {
         h = 3.0 * (-15 - z) / 7;
      } else if (Math.abs(x) >= 56 && z <= -25) {
         h = 3.0 * (-24 - z) / 6;
      }
      return Math.round(h * 2) / 2.0;
   }

   private static int vault(int z) {
      double t = (Math.clamp(z, -42, 27) + 7.5) / 35.5;
      return (int)Math.round(32 + 11 * Math.sqrt(Math.max(0, 1 - t * t)));
   }

   private static BlockState slab(Block block) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
   }

   private static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   /** The great glass and the skin of the lakes: no frames, so each is one pane. */
   private static Block clear() {
      return FloorBlocks.CLEAR_ICE.get();
   }

   private static BlockState bulb() {
      return Blocks.WAXED_COPPER_BULB.defaultBlockState().setValue(BlockStateProperties.LIT, true);
   }

   @Override
   protected void build(FloorCanvas c) {
      for (int x = -66; x <= 66; x++) {
         for (int z = -50; z <= 45; z++) {
            if (open(x, z)) {
               this.floor(c, x, z);
               this.ceiling(c, x, z);
            } else {
               this.wall(c, x, z);
            }
         }
      }
      this.pistons(c);
      this.tower(c);
      this.header(c);
      this.sides(c);
      this.lights(c);
   }

   private void floor(FloorCanvas c, int x, int z) {
      double d = fromPiston(x, z), h = ground(x, z);
      boolean tank = hall(x, z) && d < 24;
      if (tank) {
         // the lake: glass over light and crystal
         c.set(x, -7, z, clear());
         double q = Sculpt.blob(x + 70, z + 60, 9) + 0.25 * Sculpt.hash(x, 6, z);
         c.set(x, -8, z, q > 0.72 ? Blocks.PEARLESCENT_FROGLIGHT : q > 0.5 ? Blocks.AMETHYST_BLOCK : q > 0.3 ? Blocks.PURPLE_CONCRETE : Blocks.CRYING_OBSIDIAN);
         if (d >= 22.9) {
            for (int y = -6; y <= -2; y++) {
               c.set(x, y, z, y == -3 ? Sculpt.OLDBRASS : Sculpt.BLACK);
            }
            for (int y = -1; y < (Double.isNaN(h) ? 0 : Math.floor(h) - 1); y++) {
               c.set(x, y, z, y == -1 ? Sculpt.BRASS : Sculpt.BLACK);
            }
         }
      }
      if (Double.isNaN(h)) {
         if (tank && d >= 7.5) {
            this.edge(c, x, z, d);
         }
         return;
      }
      int top = (int)Math.floor(h) - 1;
      boolean half = h != Math.floor(h);
      if (tank) {
         boolean ring = d < 14.4, seam = ring ? d > 13.4 || d < 8.5 : Math.abs(z + 6) == 2 || Math.abs(Math.abs(x) - 32) == 2 && z < -20;
         Block grate = Blocks.WAXED_OXIDIZED_COPPER_GRATE, solid = Blocks.WAXED_OXIDIZED_CUT_COPPER;
         if (half) {
            c.set(x, top + 1, z, slab(Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB));
            c.set(x, top, z, solid);
         } else {
            c.set(x, top, z, seam || top > -1 && !ring ? solid : grate);
         }
         // beams under the rings, spokes to the piston
         double a = Math.toDegrees(Math.atan2(z + 6, Math.abs(x) - 32));
         if (ring && Math.abs(Math.IEEEremainder(a, 45)) < 3.2) {
            c.set(x, top - 1, z, solid);
         }
         if (ring && d > 13.2 && Math.abs(Math.IEEEremainder(a + 22.5, 45)) < 2.6) {
            for (int y = -6; y < top; y++) {
               c.set(x, y, z, Blocks.POLISHED_BASALT);
            }
         }
         return;
      }
      BlockState state;
      if (apse(x, z)) {
         c.set(x, 2, z, Sculpt.BLACK);
         return;
      }
      boolean deck = h >= 3;
      if (gate(x, z) && Math.abs(x) <= 2) {
         state = Sculpt.hash(x, 1, z) < 0.2 ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : Blocks.RED_WOOL.defaultBlockState();
      } else if (gate(x, z) && Math.abs(x) == 3) {
         state = Blocks.WAXED_CUT_COPPER.defaultBlockState();
      } else if (d < 25.6) {
         state = Blocks.WAXED_CUT_COPPER.defaultBlockState();
      } else if (Math.floorMod(x, 6) == 0 || Math.floorMod(z, 6) == 0) {
         state = Math.floorMod(x, 6) == 0 && Math.floorMod(z, 6) == 0 ? Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState() : Blocks.POLISHED_DEEPSLATE.defaultBlockState();
      } else {
         state = Sculpt.hash(x, 2, z) < 0.12 ? Blocks.TUFF_BRICKS.defaultBlockState() : deck && Sculpt.hash(x, 3, z) < 0.1 ? Blocks.CHISELED_TUFF_BRICKS.defaultBlockState() : Blocks.POLISHED_TUFF.defaultBlockState();
      }
      if (half) {
         c.set(x, top + 1, z, slab(Blocks.POLISHED_TUFF_SLAB));
         state = Blocks.POLISHED_TUFF.defaultBlockState();
      }
      c.set(x, top, z, state);
      // down to the lowest ground beside it, so nothing hangs in the air
      int low = top;
      for (int i = 0; i < 4; i++) {
         int nx = x + (i == 0 ? 1 : i == 1 ? -1 : 0), nz = z + (i == 2 ? 1 : i == 3 ? -1 : 0);
         double n = ground(nx, nz);
         if (!Double.isNaN(n)) {
            low = Math.min(low, (int)Math.floor(n) - 1);
         } else if (hall(nx, nz) && fromPiston(nx, nz) < 24) {
            low = Math.min(low, -2);
         }
      }
      for (int y = low; y < top; y++) {
         c.set(x, y, z, y == top - 1 && deck ? Sculpt.OLDBRASS : Sculpt.BLACK);
      }
      // rails along the tanks, but where a bridge comes in or the deck is open
      if (d < 25.05) {
         int out = Math.abs(Math.abs(x) - 32);
         boolean mouth = Math.abs(z + 6) <= 2 || out <= 2 && z < -6, gap = z < -26 && out >= 5 && out <= 11;
         if (!mouth && !gap) {
            c.set(x, top + 1, z, out == 4 && z < -26 || out == 12 && z < -26 || Math.abs(Math.abs(z + 6) - 3) == 0 ? bulb() : Blocks.IRON_BARS.defaultBlockState());
         }
      }
      // the front of the deck, beside the steps
      if (z == -22 && Math.abs(x) >= 11 && Math.abs(x) <= 14) {
         c.set(x, 3, z, Blocks.IRON_BARS);
      }
   }

   /** Beside a catwalk, over the fluid: a beam, and a rail that has gaps marked by lamps. */
   private void edge(FloorCanvas c, int x, int z, double d) {
      double beside = Double.NaN;
      for (int i = 0; i < 4; i++) {
         int nx = x + (i == 0 ? 1 : i == 1 ? -1 : 0), nz = z + (i == 2 ? 1 : i == 3 ? -1 : 0);
         double n = ground(nx, nz);
         if (!Double.isNaN(n) && fromPiston(nx, nz) < 24) {
            beside = Double.isNaN(beside) ? n : Math.max(beside, n);
         }
      }
      if (Double.isNaN(beside)) {
         return;
      }
      int top = (int)Math.ceil(beside) - 1;
      boolean bridge = d > 15.6;
      double a = Math.toDegrees(Math.atan2(z + 6, Math.abs(x) - 32)), off = Math.abs(Math.IEEEremainder(a - 22.5, 45));
      c.set(x, top, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
      if (bridge || off > 9.5) {
         c.set(x, top + 1, z, Blocks.IRON_BARS);
      } else if (off > 6.2) {
         c.set(x, top + 1, z, bulb());
      }
   }

   private void ceiling(FloorCanvas c, int x, int z) {
      if (gate(x, z)) {
         boolean rib = Math.floorMod(z, 5) == 0;
         c.set(x, Math.abs(x) >= 12 ? 13 : 14, z, rib ? Sculpt.OLDBRASS : Sculpt.DEEP);
         if (Math.abs(x) >= 12) {
            c.set(x, 14, z, Sculpt.DEEP);
         }
         return;
      }
      if (niche(x, z)) {
         c.set(x, 5, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
         for (int y = 6; y <= vault(z); y++) {
            c.set(x, y, z, facing(z, y));
         }
         return;
      }
      if (apse(x, z)) {
         c.set(x, 25, z, Sculpt.DEEP);
         return;
      }
      int hi = vault(z), lo = Math.min(hi, Math.min(z == -42 ? 31 : vault(z - 1), z == 27 ? 31 : vault(z + 1)) + 1);
      int from = Math.abs(Math.floorMod(x + 5, 10) - 5);
      double eye = Math.hypot(x, z + 6);
      if (eye < 5.3) {
         // the dark lantern over the tower
         if (eye > 4.2) {
            for (int y = hi; y <= hi + 5; y++) {
               c.set(x, y, z, y == hi || y == hi + 5 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Math.floorMod(x + z, 3) == 0 ? Blocks.WAXED_OXIDIZED_COPPER : Blocks.TINTED_GLASS);
            }
         } else {
            c.set(x, hi + 5, z, clear());
            c.set(x, hi + 6, z, Sculpt.hash(x, 8, z) < 0.3 ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.CRYING_OBSIDIAN);
         }
         return;
      }
      for (int y = lo; y <= hi; y++) {
         c.set(x, y, z, from == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : from == 1 ? Blocks.WAXED_OXIDIZED_COPPER : Sculpt.hash(x / 2, 9, z / 3) < 0.35 ? Blocks.DEEPSLATE_TILES : Blocks.TUFF_BRICKS);
      }
      if (from <= 1) {
         c.set(x, lo - 1, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
         if (from == 0) {
            c.set(x, lo - 2, z, Math.floorMod(z, 9) == 0 ? Blocks.WAXED_EXPOSED_CUT_COPPER : Blocks.WAXED_OXIDIZED_COPPER);
         }
      }
      // purlins along the hall
      if (z == -30 || z == -18 || z == 6 || z == 16) {
         c.set(x, lo - 1, z, Blocks.WAXED_OXIDIZED_COPPER);
      }
   }

   private void wall(FloorCanvas c, int x, int z) {
      boolean seen = false;
      int top = 0;
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            if (open(x + dx, z + dz)) {
               seen = true;
               top = Math.max(top, hall(x + dx, z + dz) ? Math.abs(x) > 62 ? vault(z) : 34 : gate(x + dx, z + dz) ? 14 : niche(x + dx, z + dz) ? 6 : 25);
            }
         }
      }
      if (!seen) {
         return;
      }
      int along = Math.abs(x) > 62 ? z : x;
      for (int y = -1; y <= top; y++) {
         c.set(x, y, z, facing(along, y));
      }
   }

   /** What the walls are made of, along them and up. */
   private static Block facing(int along, int y) {
      int from = Math.abs(Math.floorMod(along + 5, 10) - 5);
      if (y < 1) {
         return Blocks.POLISHED_BLACKSTONE_BRICKS;
      }
      if (y < 7) {
         return y == 1 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Sculpt.hash(along, y, 40) < 0.1 ? Blocks.POLISHED_DIORITE : Blocks.CALCITE;
      }
      if (y == 7 || y == 20) {
         return Blocks.WAXED_OXIDIZED_CUT_COPPER;
      }
      if (from <= 1) {
         return Blocks.DEEPSLATE_BRICKS;
      }
      return from == 2 ? Blocks.POLISHED_DEEPSLATE : Sculpt.hash(along, y, 41) < 0.14 ? Blocks.TUFF : Sculpt.hash(along, y, 42) < 0.05 ? Blocks.CHISELED_TUFF_BRICKS : Blocks.TUFF_BRICKS;
   }

   private void pistons(FloorCanvas c) {
      for (int k = -1; k <= 1; k += 2) {
         for (int dx = -9; dx <= 9; dx++) {
            for (int dz = -9; dz <= 9; dz++) {
               double d = Math.hypot(dx, dz);
               int x = k * 32 + dx, z = -6 + dz, foot = k < 0 ? -1 : 4;
               if (d < 7.5 && d >= 6.5) {
                  for (int y = -7; y <= 19; y++) {
                     c.set(x, y, z, y == foot || y == 19 ? Blocks.WAXED_CUT_COPPER : clear());
                  }
               }
               if (d < 8.5) {
                  c.set(x, 20, z, d < 1.4 ? Blocks.BARRIER : Blocks.WAXED_OXIDIZED_CUT_COPPER);
               }
            }
         }
         // light inside the glass
         for (int y = -4; y <= 16; y += 4) {
            c.set(k * 32 + 6, y, -6, light(12));
            c.set(k * 32 - 6, y, -6, light(12));
            c.set(k * 32, y, 0, light(12));
            c.set(k * 32, y, -12, light(12));
         }
      }
      // the Main: glass all round, down through the floor
      for (int dx = -5; dx <= 5; dx++) {
         for (int dz = -5; dz <= 5; dz++) {
            double d = Math.hypot(dx, dz);
            int x = dx, z = -42 + dz;
            if (d < 4.5) {
               c.set(x, -9, z, Blocks.CRYING_OBSIDIAN);
            }
            if (d < 3.5) {
               for (int y = -8; y <= (z < -42 ? 24 : 25); y++) {
                  c.air(x, y, z);
               }
            } else if (d < 4.5) {
               for (int y = -8; y <= 23; y++) {
                  c.set(x, y, z, y == 2 || y == 3 || y == 23 ? Blocks.WAXED_CUT_COPPER : clear());
               }
            }
         }
      }
      for (int y = 4; y <= 22; y += 3) {
         c.set(0, y, -36, light(13));
         c.set(-5, y, -40, light(11));
         c.set(5, y, -40, light(11));
      }
   }

   private void tower(FloorCanvas c) {
      for (int kx = -1; kx <= 1; kx += 2) {
         for (int kz = -1; kz <= 1; kz += 2) {
            for (int y = 0; y <= 13; y++) {
               for (int dx = 5; dx <= 7; dx++) {
                  for (int dz = 5; dz <= 7; dz++) {
                     boolean corner = dx != 6 && dz != 6;
                     if (y > 1 && y < 12 && corner) {
                        continue;
                     }
                     c.set(kx * dx, y, -6 + kz * dz, y == 0 ? Blocks.POLISHED_BLACKSTONE_BRICKS : y == 5 && !corner && (dx == 5 || dz == 5) ? bulb().getBlock() : y == 1 || y >= 12 ? Blocks.WAXED_OXIDIZED_CUT_COPPER
                        : Blocks.WAXED_OXIDIZED_COPPER);
                  }
               }
            }
            c.set(kx * 5, 5, -6 + kz * 6, bulb());
            c.set(kx * 6, 5, -6 + kz * 5, bulb());
            // four legs that lean together under the beam's axle
            for (int y = 15; y <= 29; y++) {
               double t = (y - 15) / 14.0;
               int x = (int)Math.round(kx * (6 - 3.6 * t)), z = (int)Math.round(-6 + kz * (6 - 2.8 * t));
               c.set(x, y, z, Blocks.WAXED_OXIDIZED_COPPER);
               c.set(x - kx, y, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
            }
         }
      }
      for (int x = -7; x <= 7; x++) {
         for (int z = -13; z <= 1; z++) {
            if (Math.abs(x) >= 6 || Math.abs(z + 6) >= 6) {
               c.set(x, 14, z, Math.floorMod(x + z, 2) == 0 && Math.abs(x) != 7 && Math.abs(z + 6) != 7 ? Blocks.WAXED_OXIDIZED_COPPER_GRATE : Blocks.WAXED_OXIDIZED_CUT_COPPER);
            }
            if (Math.abs(x) == 7 || Math.abs(z + 6) == 7) {
               c.set(x, 15, z, Blocks.IRON_BARS);
            }
         }
      }
      for (int kz = -1; kz <= 1; kz += 2) {
         for (int x = -3; x <= 3; x++) {
            c.set(x, 22, -6 + kz * 5, Blocks.WAXED_OXIDIZED_CUT_COPPER);
            c.set(x, 28, -6 + kz * 3, Blocks.WAXED_OXIDIZED_CUT_COPPER);
         }
         for (int x = -1; x <= 1; x++) {
            c.set(x, 29, -6 + kz * 3, Blocks.WAXED_CUT_COPPER);
            c.set(x, 30, -6 + kz * 4, x == 0 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_OXIDIZED_CUT_COPPER);
         }
      }
   }

   private void header(FloorCanvas c) {
      for (int x = -36; x <= 36; x++) {
         for (int z = -42; z <= -38; z++) {
            boolean end = Math.abs(x) == 36;
            c.set(x, 24, z, end || z == -38 || Math.floorMod(x, 9) == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : clear());
            for (int y = 25; y <= 29; y++) {
               if (end) {
                  c.set(x, y, z, Blocks.WAXED_CUT_COPPER);
               } else if (z == -38) {
                  c.set(x, y, z, y == 29 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : clear());
               } else if (z == -42 && Math.floorMod(x, 6) == 3 && y == 28) {
                  c.set(x, y, z, light(12));
               }
            }
         }
      }
   }

   private void sides(FloorCanvas c) {
      for (int k = -1; k <= 1; k += 2) {
         // the gallery nobody can reach any more
         for (int z = -42; z <= 27; z++) {
            for (int dx = 59; dx <= 62; dx++) {
               c.set(k * dx, 13, z, dx == 59 || Math.floorMod(z, 10) == 0 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.WAXED_OXIDIZED_COPPER_GRATE);
            }
            if (z < -6 || z > -2) {
               c.set(k * 59, 14, z, Blocks.IRON_BARS);
            }
            if (Math.floorMod(z, 10) == 0) {
               c.set(k * 62, 12, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
               c.set(k * 61, 12, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
               c.set(k * 62, 11, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
               c.set(k * 62, 18, z, bulb());
            }
         }
         // the pipes that go down along the wall pass through it
         for (int z : new int[] {-15, 15}) {
            for (int dx = 61; dx <= 62; dx++) {
               c.air(k * dx, 13, z);
            }
            for (int y = 0; y <= 2; y++) {
               c.set(k * 61, y, z, Sculpt.WALL);
            }
         }
         // a mast at each corner of the quays
         for (int z : new int[] {24, -21}) {
            for (int y = 0; y <= 12; y++) {
               c.set(k * 58, y, z, y == 0 || y == 12 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : y == 5 ? Blocks.WAXED_COPPER_BULB : Blocks.POLISHED_BASALT);
            }
            c.set(k * 58, 5, z, bulb());
         }
         // the flywheels and the wheel pedestals are drawn: this keeps hunters out of them
         for (int z = 31; z <= 39; z++) {
            for (int y = 0; y <= 8; y++) {
               c.set(k * 12, y, z, Sculpt.WALL);
               c.set(k * 13, y, z, Sculpt.WALL);
            }
         }
         for (int y = 0; y <= 1; y++) {
            c.set(k * 62, y, 10, Sculpt.WALL);
         }
      }
      // piers against the long walls
      for (int x = -60; x <= 60; x += 10) {
         for (int y = 0; y <= 32; y++) {
            if (Math.abs(x) > 14) {
               c.set(x, y, 27, y == 0 || y == 7 || y == 20 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : y < 7 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.DEEPSLATE_BRICKS);
            }
            if (Math.abs(x) > 36 && y >= 3) {
               c.set(x, y, -42, y == 3 || y == 7 || y == 20 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : y < 7 ? Blocks.POLISHED_BLACKSTONE_BRICKS : Blocks.DEEPSLATE_BRICKS);
            }
         }
         if (Math.abs(x) > 14) {
            c.set(x, 5, 27, bulb());
            c.set(x, 8, 26, Blocks.WAXED_OXIDIZED_CUT_COPPER);
         }
         if (Math.abs(x) > 36) {
            c.set(x, 6, -42, bulb());
         }
      }
      // over the gate: the hall's south wall, closed
      for (int x = -14; x <= 14; x++) {
         for (int y = 15; y <= 34; y++) {
            c.set(x, y, 28, y == 20 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Math.abs(Math.floorMod(x + 5, 10) - 5) <= 1 ? Blocks.DEEPSLATE_BRICKS : Sculpt.hash(x, y, 43) < 0.12 ? Blocks.TUFF : Blocks.TUFF_BRICKS);
         }
      }
      for (int x = -7; x <= 7; x++) {
         for (int y = 25; y <= 34; y++) {
            c.set(x, y, -43, Blocks.DEEPSLATE_BRICKS);
         }
      }
      c.set(12, 3, -40, Sculpt.WALL);
      c.set(14, 3, -41, Sculpt.WALL);
   }

   private void lights(FloorCanvas c) {
      // each hanging lamp's own light, and what it throws on the ground
      for (double[] lamp : Floor06Shapes.LAMPS) {
         int x = (int)lamp[0], y = (int)lamp[1], z = (int)lamp[2];
         c.set(x, y, z, light(15));
         c.set(x, y - 4, z, light(13));
      }
      for (int z = -41; z <= 26; z += 4) {
         for (int x = -60 + (Math.floorMod(z, 8) == 3 ? 3 : 0); x <= 61; x += 6) {
            double h = ground(x, z);
            if (!Double.isNaN(h) && fromPiston(x, z) >= 25) {
               this.glow(c, x, (int)Math.ceil(h) + 2, z, 14);
            }
         }
      }
      for (int z = 29; z <= 43; z += 4) {
         for (int x = -9; x <= 9; x += 6) {
            this.glow(c, x, 3, z, 14);
         }
         this.glow(c, 0, 10, z, 12);
      }
      // under the catwalks, as if from the fluid
      for (int k = -1; k <= 1; k += 2) {
         for (int i = 0; i < 16; i++) {
            double a = Math.PI / 8 * i;
            this.glow(c, k * 32 + (int)Math.round(Math.cos(a) * 11), k < 0 ? -2 : 3, -6 + (int)Math.round(Math.sin(a) * 11), 14);
            this.glow(c, k * 32 + (int)Math.round(Math.cos(a) * 19), -4, -6 + (int)Math.round(Math.sin(a) * 19), 13);
         }
         // and over the bridges
         for (int r = 16; r <= 24; r += 4) {
            for (int[] way : new int[][] {{r, 0}, {-r, 0}, {0, -r}}) {
               double h = ground(k * 32 + way[0], -6 + way[1]);
               this.glow(c, k * 32 + way[0], Double.isNaN(h) ? 3 : (int)Math.ceil(h) + 2, -6 + way[1], 13);
            }
         }
         this.glow(c, k * 63, 3, 10, 12);
      }
      // high up, so the vault and the beam are seen
      for (int x = -56; x <= 56; x += 14) {
         for (int z = -32; z <= 22; z += 9) {
            this.glow(c, x, 33, z, 14);
            this.glow(c, x, 22, z, 13);
         }
      }
      // the drawn machinery takes its light from the air at its own middle
      this.glow(c, 0, 30, -6, 15);
      this.glow(c, 0, 21, -6, 14);
      this.glow(c, 0, 13, -42, 15);
      this.glow(c, 0, 27, -36, 14);
      for (int k = -1; k <= 1; k += 2) {
         for (int y = 8; y <= 18; y += 5) {
            this.glow(c, k * 32, y, -6, 15);
         }
         this.glow(c, k * 32, 22, -6, 15);
         this.glow(c, k * 36, 27, -20, 14);
         this.glow(c, k * 9, 11, 26, 14);
      }
   }

   private void glow(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, light(level));
      }
   }

   // ---------------------------------------------------------------- shapes, creatures, views

   @Override
   public List<String> shapes() {
      return List.of("hall", "spigot", "turncock", "bellows", "governor", "wheel", "disc");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      switch (name) {
         case "hall" -> Floor06Shapes.hall(s);
         case "spigot" -> Floor06Shapes.spigot(s);
         case "turncock" -> Floor06Shapes.turncock(s);
         case "bellows" -> Floor06Shapes.bellows(s);
         case "governor" -> Floor06Shapes.governor(s);
         case "wheel" -> Floor06Shapes.wheel(s);
         case "disc" -> Floor06Shapes.disc(s);
         default -> {
         }
      }
   }

   @Override
   protected void register() {
      spigot = FloorMob.type(6, "spigot", Floor06Machines.Spigot::new, 0.95F, 1.45F);
      turncock = FloorMob.type(6, "turncock", Floor06Machines.Turncock::new, 0.95F, 2.75F);
      bellows = FloorMob.type(6, "bellows", Floor06Machines.Bellows::new, 2.4F, 3.5F);
      governor = FloorMob.type(6, "governor", Floor06Machines.Governor::new, 1.5F, 4.5F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      var knock = net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE;
      event.put(spigot.get(), FloorMob.stats(0.5, 1.0, 0.25).build());
      event.put(turncock.get(), FloorMob.stats(1.0, 1.0, 0.24).add(knock, 0.3).build());
      event.put(bellows.get(), FloorMob.stats(2.5, 1.0, 0.17).add(knock, 0.9).build());
      event.put(governor.get(), FloorMob.stats(3.0, 1.0, 0.2).add(knock, 1.0).build());
   }

   @Override
   public int enemies() {
      return MACHINES;
   }

   @Override
   public List<View> views() {
      int a = FloorMob.FIRST;
      return List.of(new View("lift", 0, 0.5, 38, 180, -6), new View("causeway", 0, 0.5, 24, 180, -12), new View("main", 0, 3.5, -20, 180, -18),
         new View("west-ring", -21, 0.5, 4, 120, -6), new View("east-ring", 42, 5.5, 3, 150, 14), new View("beam", 0, 0.5, 10, 180, -38),
         new View("north-deck", 38, 3.5, -38, 80, -4), new View("back", 0, 4.5, -33, 0, -8), new View("tank-edge", -14, 0.5, -20, 60, 18), new View("quay", 60, 0.5, 20, 175, 0),
         new View("chair", 11, 3.5, -35, 200, 10), new View("high", 50, 27, 22, 125, 28), new View("above", 0, 29, 23, 180, 42),
         new View("spigot-spurt", 0, 0.5, 14, 180, 8, 22, "spigot", a), new View("spigot-burst", 0, 0.5, 14, 180, 8, 20, "spigot", a + 1),
         new View("turncock-back", 0, 0.5, 14, 180, 4, 16, "turncock", a), new View("turncock-blow", 0, 0.5, 14, 180, 4, 27, "turncock", a),
         new View("turncock-prod", 0, 0.5, 14, 180, 4, 20, "turncock", a + 1), new View("turncock-vent", 0, 0.5, 14, 180, 4, 18, "turncock", a + 2),
         new View("bellows-draw", 0, 0.5, 14, 180, 0, 21, "bellows", a), new View("bellows-blast", 0, 0.5, 14, 180, 0, 27, "bellows", a),
         new View("bellows-clap", 0, 0.5, 14, 180, 0, 20, "bellows", a + 1), new View("governor-round", 0, 3.5, -22, 180, -4, 19, "governor", a),
         new View("governor-round-blow", 0, 3.5, -22, 180, -4, 27, "governor", a), new View("governor-drop", 0, 3.5, -22, 180, -4, 20, "governor", a + 1),
         new View("governor-open", 0, 3.5, -22, 180, -4, 26, "governor", a + 2),
         new View("spigot-jet", 0, 0.5, 14, 180, 8, 32, "spigot", a + 2), new View("spigot-scuttle", 0, 0.5, 14, 180, 8, 10, "spigot", a + 3),
         new View("turncock-tear", 0, 0.5, 14, 180, 4, 10, "turncock", a + 3), new View("turncock-throw", 0, 0.5, 14, 180, 4, 25, "turncock", a + 3),
         new View("bellows-gulp", 0, 0.5, 14, 180, 0, 21, "bellows", a + 3), new View("bellows-leap", 0, 0.5, 14, 180, 0, 20, "bellows", a + 4),
         new View("governor-fly", 0, 3.5, -20, 180, -4, 36, "governor", a + 3));
   }

   // ---------------------------------------------------------------- the fight

   private void put(FloorStage stage, int group, EntityType<? extends Floor06Machines.Machine> type, double x, double y, double z, float yaw) {
      Floor06Machines.Machine one = stage.add(group, type, x, y, z, yaw);
      if (one != null) {
         one.post = one.position();
      }
   }

   @Override
   protected void begin(FloorStage stage) {
      this.down.clear();
      this.thinned.clear();
      this.pump = new Floor06Pump(stage, stage.prop("hall", 0, 0, 0, 0, 0), MACHINES);
      for (int side = 0; side < 2; side++) {
         int which = side;
         stage.prop("wheel", side == 0 ? -61 : 61, 0, 10, side == 0 ? -90 : 90, 0, 1.9F, 2.1F, (wheel, hunter) -> this.pump.shut(which, wheel, hunter));
      }
      this.put(stage, 1, spigot.get(), 0, 0, 18, 0);
      this.put(stage, 1, spigot.get(), -4, 0, 21, -20);
      this.put(stage, 1, spigot.get(), 4, 0, 22, 25);
      this.put(stage, 2, turncock.get(), -43, 0, -6, -90);
      this.put(stage, 2, turncock.get(), -31, 0, 5, -60);
      this.put(stage, 2, spigot.get(), -40, 0, -14, -40);
      this.put(stage, 3, bellows.get(), -45, 3, -33, -80);
      this.put(stage, 3, turncock.get(), -39, 3, -32, -40);
      this.put(stage, 4, turncock.get(), -3, 0, -11, 0);
      this.put(stage, 4, spigot.get(), 3, 0, -12, 0);
      this.put(stage, 4, spigot.get(), 3, 0, 0, 0);
      this.put(stage, 5, bellows.get(), 43, 5, -6, 90);
      this.put(stage, 5, turncock.get(), 33, 5, 5, 60);
      this.put(stage, 5, spigot.get(), 40, 5, -14, 30);
      this.put(stage, 6, governor.get(), 0, 3, -30, 0);
      this.put(stage, 6, turncock.get(), 6, 3, -33, 20);
   }

   private static boolean any(FloorStage stage, Predicate<double[]> where) {
      for (ServerPlayer player : stage.everyone()) {
         if (where.test(new double[] {stage.x(player.getX()), stage.z(player.getZ())})) {
            return true;
         }
      }
      return false;
   }

   private int awake(FloorStage stage) {
      int n = 0;
      for (int group = 1; group <= 6; group++) {
         n += (int)stage.group(group).stream().filter(m -> !m.asleep()).count();
      }
      return n;
   }

   private void wake(FloorStage stage, int group, boolean when) {
      List<FloorMob> all = stage.group(group);
      if (when && !all.isEmpty() && all.get(0).asleep() && this.awake(stage) + all.size() <= 5 + Math.clamp(stage.hunters().size(), 1, 4)) {
         stage.wake(group);
      }
   }

   @Override
   protected void tick(FloorStage stage) {
      this.pump.tick();
      if (!stage.won && stage.age % 5 == 0) {
         this.wake(stage, 1, stage.past(28));
         this.wake(stage, 2, any(stage, p -> Math.hypot(p[0] + 32, p[1] + 6) < 21));
         this.wake(stage, 3, any(stage, p -> p[0] < -19 && p[1] < -20));
         this.wake(stage, 4, stage.down(3) && stage.near(0, -6, 14));
         this.wake(stage, 5, any(stage, p -> Math.hypot(p[0] - 32, p[1] + 6) < 23));
         this.wake(stage, 6, this.pump.down() >= MACHINES - 2 && any(stage, p -> p[1] < -14));
         if (!this.pump.vents && (stage.group(2).stream().anyMatch(m -> !m.asleep()) || stage.down(2))) {
            this.pump.vents = true;
         }
      }
      this.falls(stage);
   }

   /** Who fell into a tank, hunter or machine. */
   private void falls(FloorStage stage) {
      for (ServerPlayer player : stage.everyone()) {
         if (stage.y(player.getY()) < -1.0) {
            this.down.put(player.getUUID(), player.position());
         }
         long until = this.thinned.getOrDefault(player.getUUID(), 0L);
         if (until > stage.level.getGameTime() && stage.age % 6 == 0) {
            Fx.motes(stage.level, player.getX(), player.getY() + 1.0, player.getZ(), 3, 0.3, 0.01, 0x8A48E0);
         }
      }
      for (int group = 0; group <= 6; group++) {
         for (FloorMob mob : stage.group(group)) {
            if (mob instanceof Floor06Machines.Machine one && stage.y(mob.getY()) < -5.4) {
               this.splash(stage, mob.position());
               Vec3 to = one.post == null ? stage.world(0, 0, 10) : one.post;
               one.teleportTo(to.x, to.y, to.z);
               one.setDeltaMovement(Vec3.ZERO);
               one.fallDistance = 0.0F;
               stage.hurt(one, 0.25F);
            }
         }
      }
   }

   private void splash(FloorStage stage, Vec3 at) {
      Fx.shards(stage.level, at.x, stage.middle.getY() - 5.5, at.z, 60, 0.9, 0.5, 0xA060FF);
      stage.level.sendParticles(ParticleTypes.WITCH, at.x, stage.middle.getY() - 5.0, at.z, 40, 0.8, 0.6, 0.8, 0.1);
      stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_SPLASH_HIGH_SPEED, SoundSource.HOSTILE, 1.6F, 0.6F);
   }

   /** The king's medicine is not for hunters: a fifth of their strength goes for a while. */
   @Override
   protected void fell(FloorStage stage, ServerPlayer player) {
      if (stage.won || player.isCreative() || player.isSpectator()) {
         return;
      }
      this.thinned.put(player.getUUID(), stage.level.getGameTime() + THIN);
      this.splash(stage, this.down.getOrDefault(player.getUUID(), player.position()));
      // a moment's grace on the edge
      player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 4, false, false, false));
      player.playNotifySound(SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 2.0F, 0.5F);
      player.displayClientMessage(Component.translatable("floor06.thinned"), true);
   }

   @Override
   protected void won(FloorStage stage) {
      this.pump.runaway();
   }
}
