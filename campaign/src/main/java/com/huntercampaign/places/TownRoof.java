package com.huntercampaign.places;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Roofs laid over each other as heights, the highest wins: so wings, dormers and lean-tos meet in proper valleys, and the stairs'
 * own corners do the rest. Slate with a board along every gable, a raised ridge, and holes where the house is given up.
 */
final class TownRoof {
   /** Slate in two cuts for the stairs and one for the ridge. */
   record Slate(Block[] stairs, Block[] slabs, Block[] full, Block board, Block boardSlab, Block planks) {
   }

   static final Slate DARK = new Slate(new Block[]{Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.COBBLED_DEEPSLATE_STAIRS},
      new Block[]{Blocks.DEEPSLATE_TILE_SLAB, Blocks.DEEPSLATE_TILE_SLAB, Blocks.DEEPSLATE_BRICK_SLAB, Blocks.COBBLED_DEEPSLATE_SLAB},
      new Block[]{Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_TILES, Blocks.DEEPSLATE_BRICKS, Blocks.COBBLED_DEEPSLATE}, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.SPRUCE_PLANKS);
   static final Slate GREY = new Slate(new Block[]{Blocks.COBBLED_DEEPSLATE_STAIRS, Blocks.DEEPSLATE_BRICK_STAIRS, Blocks.TUFF_BRICK_STAIRS, Blocks.COBBLED_DEEPSLATE_STAIRS},
      new Block[]{Blocks.COBBLED_DEEPSLATE_SLAB, Blocks.DEEPSLATE_BRICK_SLAB, Blocks.TUFF_BRICK_SLAB, Blocks.COBBLED_DEEPSLATE_SLAB},
      new Block[]{Blocks.COBBLED_DEEPSLATE, Blocks.DEEPSLATE_BRICKS, Blocks.TUFF_BRICKS, Blocks.COBBLED_DEEPSLATE}, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_PLANKS);
   static final Slate PALE = new Slate(new Block[]{Blocks.TUFF_BRICK_STAIRS, Blocks.POLISHED_TUFF_STAIRS, Blocks.TUFF_BRICK_STAIRS, Blocks.DEEPSLATE_BRICK_STAIRS},
      new Block[]{Blocks.TUFF_BRICK_SLAB, Blocks.POLISHED_TUFF_SLAB, Blocks.TUFF_BRICK_SLAB, Blocks.DEEPSLATE_BRICK_SLAB},
      new Block[]{Blocks.TUFF_BRICKS, Blocks.POLISHED_TUFF, Blocks.TUFF_BRICKS, Blocks.DEEPSLATE_BRICKS}, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_PLANKS);
   static final Slate SHAKES = new Slate(new Block[]{Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_STAIRS, Blocks.DARK_OAK_STAIRS, Blocks.SPRUCE_STAIRS},
      new Block[]{Blocks.SPRUCE_SLAB, Blocks.SPRUCE_SLAB, Blocks.DARK_OAK_SLAB, Blocks.SPRUCE_SLAB},
      new Block[]{Blocks.SPRUCE_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.SPRUCE_PLANKS}, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.DARK_OAK_PLANKS);

   /** Half blocks of height; how the block lies there; whether it is a gable's edge. */
   private record Tile(int halves, int du, int dv, boolean ridge, boolean verge, boolean steep, boolean slab, int row, boolean eave) {
   }

   private final Map<Long, Tile> tiles = new HashMap<>();
   private final TownTurn t;
   private final Slate slate;

   TownRoof(TownTurn t, Slate slate) {
      this.t = t;
      this.slate = slate;
   }

   private static long key(int u, int v) {
      return (long) u << 32 | v & 0xFFFFFFFFL;
   }

   /** The underside's height over this column (the first block that is roof), or null outside it. */
   Integer under(int u, int v) {
      Tile tile = this.tiles.get(key(u, v));
      return tile == null ? null : tile.slab ? Math.floorDiv(tile.halves, 2) : tile.ridge || tile.steep ? Math.floorDiv(tile.halves, 2) - 1 : Math.floorDiv(tile.halves, 2);
   }

   Integer top(int u, int v) {
      Tile tile = this.tiles.get(key(u, v));
      return tile == null ? null : Math.floorDiv(tile.halves, 2);
   }

   private void lay(int u, int v, Tile tile) {
      Tile old = this.tiles.get(key(u, v));
      if (old == null || old.halves < tile.halves) {
         this.tiles.put(key(u, v), tile);
      }
   }

   /** A gable over this rectangle, overhang included; the ridge runs along the street or towards it. eaves: height of the lowest row. rise: 1 or 2 a block. */
   void gable(int u0, int u1, int v0, int v1, boolean along, int eaves, int rise) {
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            int a = along ? v - v0 : u - u0, b = along ? v1 - v : u1 - u, s = Math.min(a, b);
            boolean ridge = a == b, verge = along ? u == u0 || u == u1 : v == v0 || v == v1;
            int up = a < b ? 1 : -1;
            int y = eaves + s * rise + (rise == 2 && !ridge ? 1 : 0);
            this.lay(u, v, new Tile(y * 2, along ? 0 : up, along ? up : 0, ridge, verge, rise == 2, false, along ? u : v, s == 0));
         }
      }
   }

   /** A hipped roof: falls to all four sides. */
   void hip(int u0, int u1, int v0, int v1, int eaves) {
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            int a = u - u0, b = u1 - u, c = v - v0, d = v1 - v, s = Math.min(Math.min(a, b), Math.min(c, d)), most = Math.min(u1 - u0, v1 - v0) / 2;
            boolean ridge = s == most && (u1 - u0) % 2 == 0 && (v1 - v0) % 2 == 0;
            int du = s == a ? 1 : s == b ? -1 : 0, dv = du != 0 ? 0 : s == c ? 1 : -1;
            this.lay(u, v, new Tile((eaves + s) * 2, du, dv, ridge, false, false, false, u + v, s == 0));
         }
      }
   }

   /** One slope, half a block a step, rising in the way given from its low edge. */
   void lean(int u0, int u1, int v0, int v1, int du, int dv, int eaves) {
      for (int u = u0; u <= u1; u++) {
         for (int v = v0; v <= v1; v++) {
            int s = du > 0 ? u - u0 : du < 0 ? u1 - u : dv > 0 ? v - v0 : v1 - v;
            boolean verge = du != 0 ? v == v0 || v == v1 : u == u0 || u == u1;
            this.lay(u, v, new Tile(eaves * 2 + s, du, dv, false, verge, false, true, du != 0 ? v : u, s == 0));
         }
      }
   }

   /** lost: 0 whole, 1 nearly all gone. inside: where the underside is boarded. */
   void build(double lost, double patched) {
      for (Map.Entry<Long, Tile> e : this.tiles.entrySet()) {
         int u = (int) (e.getKey() >> 32), v = (int) (long) e.getKey();
         Tile tile = e.getValue();
         int y = Math.floorDiv(tile.halves, 2);
         double worn = this.t.noise(u * 2, y, v * 2, 5.0) * 0.8 + this.t.chance(u, y, v) * 0.2;
         boolean gone = worn < lost;
         boolean batten = gone && worn > lost - 0.16 - lost * 0.1;
         if (gone && !batten && !(Math.floorMod(tile.row, 3) == 0 && worn > lost * 0.35)) {
            continue;
         }
         int pick = (int) (Math.min(0.999, this.t.noise(u, y, v, 2.6) * 0.5 + this.t.chance(u, y + 9, v) * 0.5) * 4);
         boolean patch = this.t.noise(u, y + 40, v, 2.2) < patched && !tile.ridge;
         boolean wood = tile.verge || patch || gone;
         Block stairs = wood ? this.slate.board : this.slate.stairs[pick], slab = wood ? this.slate.boardSlab : this.slate.slabs[pick], full = wood ? this.slate.planks : this.slate.full[pick];
         if (tile.slab) {
            this.t.set(u, y, v, TownKit.slab(slab, Math.floorMod(tile.halves, 2) == 1));
            continue;
         }
         Direction up = this.t.to(tile.du, tile.dv);
         if (tile.ridge) {
            this.t.set(u, y, v, TownKit.slab(slab, false));
            this.t.set(u, y - 1, v, this.slate.planks);
         } else {
            this.t.set(u, y, v, TownKit.stair(stairs, up));
            if (tile.steep) {
               this.t.set(u, y - 1, v, full);
               if (tile.verge) {
                  this.t.soft(u, y - 2, v, TownKit.under(this.slate.board, up.getOpposite()));
               }
            } else if (!tile.eave) {
               // boarded beneath, which also makes the eaves and the gable's edge as thick as they should be
               this.t.soft(u, y - 1, v, TownKit.under(this.slate.board, up.getOpposite()));
            }
         }
      }
   }
}
