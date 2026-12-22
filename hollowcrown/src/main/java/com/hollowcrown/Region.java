package com.hollowcrown;

import net.minecraft.world.level.ChunkPos;

/** The region's rings, in blocks from 0,0 (docs/HOLLOW_CROWN.md, "The region, from outside in"). */
public final class Region {
   public static final int FOG_WALL = 3000;
   public static final int RANGE_OUTER = 1500;
   public static final int RANGE_INNER = 950;
   public static final int PALACE = 300;
   /** Outside the fog wall, the seed's terrain is bent towards ours over this many blocks. */
   public static final int BLEND = 256;
   /** Other mods' structures may not start closer than this: their pieces reach well past their start. */
   public static final int NO_STRUCTURES = FOG_WALL + BLEND + 160;

   public static final int OUTSIDE = 0;
   /** The chunk touches the blend band or straddles the fog wall: the seed's terrain is reshaped. */
   public static final int BAND = 1;
   /** Every column of the chunk is inside the fog wall: the chunk is ours alone. */
   public static final int INSIDE = 2;

   private Region() {
   }

   public static int kind(ChunkPos pos) {
      int x0 = pos.getMinBlockX(), x1 = pos.getMaxBlockX(), z0 = pos.getMinBlockZ(), z1 = pos.getMaxBlockZ();
      long farX = Math.max(Math.abs(x0), Math.abs(x1)), farZ = Math.max(Math.abs(z0), Math.abs(z1));
      if (farX * farX + farZ * farZ < (long) FOG_WALL * FOG_WALL) {
         return INSIDE;
      }
      long nearX = x0 <= 0 && x1 >= 0 ? 0 : Math.min(Math.abs(x0), Math.abs(x1));
      long nearZ = z0 <= 0 && z1 >= 0 ? 0 : Math.min(Math.abs(z0), Math.abs(z1));
      long edge = FOG_WALL + BLEND;
      return nearX * nearX + nearZ * nearZ < edge * edge ? BAND : OUTSIDE;
   }

   /** True for a column inside the fog wall. */
   public static boolean inside(int x, int z) {
      return (long) x * x + (long) z * z < (long) FOG_WALL * FOG_WALL;
   }

   public static boolean noStructures(ChunkPos pos) {
      long x = pos.getMiddleBlockX(), z = pos.getMiddleBlockZ();
      return x * x + z * z < (long) NO_STRUCTURES * NO_STRUCTURES;
   }
}
