package com.huntercampaign.places;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** What stands in the houses people live in: a table by the hearth, the tools of a trade along the walls, beds upstairs. */
final class TownRooms {
   private interface Piece {
      /** Puts itself on this cell by the wall; (du, dv) leads into the room. */
      void at(int u, int y, int v, int du, int dv);
   }

   private final TownTurn t;
   private final TownHouse.Plan p;
   private final int f, w, d, doorAt;
   private final Set<Long> full = new HashSet<>();

   TownRooms(TownTurn t, TownHouse.Plan p, int f, int w, int d, int doorAt) {
      this.t = t;
      this.p = p;
      this.f = f;
      this.w = w;
      this.d = d;
      this.doorAt = doorAt;
   }

   private static long cell(int u, int v) {
      return (long) u << 32 | v & 0xFFFFFFFFL;
   }

   private void block(int u, int v) {
      this.full.add(cell(u, v));
   }

   private boolean open(int u, int v) {
      return !this.full.contains(cell(u, v)) && Math.abs(u) < this.w && Math.abs(v) < this.d;
   }

   void furnish() {
      boolean along = this.p.has(TownHouse.Extra.ALONG);
      for (int s = 0; s < this.p.floors(); s++) {
         int base = this.f + TownHouse.STOREY * s;
         this.full.clear();
         if (this.p.floors() > 1) {
            this.steps(s, base);
         }
         if (s == 0) {
            for (int v = this.d - 1; v >= this.d - 3; v--) {
               this.block(this.doorAt, v);
            }
            this.block(this.doorAt - 1, this.d - 1);
            this.block(this.doorAt + 1, this.d - 1);
            if (this.p.has(TownHouse.Extra.WING)) {
               int v1 = this.d - 2, v0 = -this.d;
               int mid = (v0 + ((v1 - v0) % 2 != 0 ? v1 - 1 : v1)) / 2;
               this.block(this.w - 1, mid);
               this.block(this.w - 2, mid);
               this.wing(base, mid);
            }
            if (this.p.has(TownHouse.Extra.BACKLEAN)) {
               this.block(0, -this.d + 1);
               this.block(0, -this.d + 2);
            }
            // room before the hearth
            int side = this.p.has(TownHouse.Extra.WING) ? -1 : this.p.has(TownHouse.Extra.LEAN) ? 1 : this.p.n() % 2 == 0 ? 1 : -1;
            int hu = along ? side * (this.w - 1) : 0, hv = along ? 0 : -this.d + 1;
            for (int a = -1; a <= 1; a++) {
               this.block(hu + (along ? 0 : a), hv + (along ? a : 0));
            }
            this.block(hu - (along ? side : 0), hv + (along ? 0 : 1));
            if (this.p.trade().equals("inn")) {
               this.taproom(base);
               continue;
            }
            if (this.p.trade().equals("school")) {
               this.slates(base);
            } else {
               this.table(base, along ? -side : 0, 0);
            }
            this.walls(base, this.trade(), 0.8);
         } else {
            this.beds(base, s);
            this.walls(base, new String[]{"chest", "books", "pot", "wardrobe", "candle", "loom", "stool"}, 0.5);
         }
         if (this.p.floors() == 1) {
            this.beds(base, 0);
         }
         double eye = s == 0 ? this.doorAt : 0, back = s == 0 ? this.d - 1.0 : this.d - 1.4;
         int aim = s == 0 && along ? (this.p.has(TownHouse.Extra.WING) ? -1 : this.p.has(TownHouse.Extra.LEAN) ? 1 : this.p.n() % 2 == 0 ? 1 : -1) * (this.w - 2) : this.p.n() % 2 == 0 ? -this.w + 2 : this.w - 2;
         int ex = this.t.side().getStepX(), ez = this.t.side().getStepZ(), fx = this.t.front().getStepX(), fz = this.t.front().getStepZ();
         this.t.k().rooms.add(new double[]{this.t.cx() + 0.5 + ex * eye + fx * back, base + 2.7, this.t.cz() + 0.5 + ez * eye + fz * back,
            this.t.cx() + 0.5 + ex * aim - fx * (this.d - 2), base + 1.7, this.t.cz() + 0.5 + ez * aim - fz * (this.d - 2)});
         // light from the beam
         this.lamp(0, base + TownHouse.STOREY - 1, 0);
      }
   }

   private void lamp(int u, int y, int v) {
      BlockState s = Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
      if (!this.t.free(u, y + 1, v)) {
         this.t.soft(u, y, v, s);
      } else {
         // where the roof is open the lamp hangs from the nearest beam
         for (int a = 1; a < 4; a++) {
            for (int[] q : new int[][]{{a, 0}, {-a, 0}, {0, a}, {0, -a}}) {
               if (Math.abs(u + q[0]) < this.w && Math.abs(v + q[1]) < this.d && !this.t.free(u + q[0], y + 1, v + q[1])) {
                  this.t.soft(u + q[0], y, v + q[1], s);
                  return;
               }
            }
         }
      }
   }

   /** Along the back wall; where the ridge runs to the street the hearth is there, so they climb the side. */
   private void steps(int s, int base) {
      boolean along = this.p.has(TownHouse.Extra.ALONG);
      for (int pass = s == 0 ? 1 : 0; pass < 2; pass++) {
         int b = pass == 1 ? base : base - TownHouse.STOREY;
         if (pass == 1 && s == this.p.floors() - 1) {
            continue;
         }
         for (int i = 0; i < 4; i++) {
            int u = along ? this.w - 1 - i : this.w - 1, v = along ? -this.d + 1 : -this.d + 1 + i;
            this.block(u, v);
            if (pass == 1) {
               this.t.set(u, b + 1 + i, v, TownKit.stair(Blocks.SPRUCE_STAIRS, along ? this.t.to(-1, 0) : this.t.to(0, 1)));
               if (i > 0) {
                  this.t.set(u, b + i, v, TownKit.under(Blocks.SPRUCE_STAIRS, along ? this.t.to(1, 0) : this.t.to(0, -1)));
               }
               for (int y = b + 2 + i; y <= b + TownHouse.STOREY; y++) {
                  this.t.set(u, y, v, TownKit.AIR);
               }
            }
         }
         // the landing above and the foot below stay free
         int lu = along ? this.w - 5 : this.w - 1, lv = along ? -this.d + 1 : -this.d + 5;
         this.block(lu, lv);
         this.block(along ? lu : lu - 1, along ? lv + 1 : lv);
         this.block(along ? this.w - 1 : this.w - 2, along ? -this.d + 2 : -this.d + 1);
         if (pass == 0) {
            // a rail round the hole
            for (int i = 1; i < 4; i++) {
               int u = along ? this.w - 1 - i : this.w - 2, v = along ? -this.d + 2 : -this.d + 1 + i;
               this.t.soft(u, base + 1, v, Blocks.SPRUCE_FENCE.defaultBlockState());
               this.block(u, v);
            }
         }
      }
   }

   /** The inn's ground floor: a bar before the kitchen door, three tables, a settle by the fire. */
   private void taproom(int base) {
      int y = base + 1;
      for (int u = 3; u <= 5; u++) {
         this.t.set(u, y, 2, TownKit.under(Blocks.DARK_OAK_STAIRS, this.t.to(0, -1)));
         this.block(u, 2);
      }
      this.t.set(3, y + 1, 2, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
      this.t.set(5, y + 1, 2, Blocks.FLOWER_POT);
      for (int v = 0; v <= 1; v++) {
         this.t.set(5, y, v, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, this.t.to(-1, 0)));
         this.t.set(5, y + 1, v, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, this.t.to(-1, 0)));
      }
      int[][] tables = {{-3, -3}, {-3, 0}, {0, -1}};
      for (int[] at : tables) {
         for (int a = 0; a < 2; a++) {
            int u = at[0] + a, v = at[1];
            this.t.set(u, y, v, TownKit.slab(Blocks.SPRUCE_SLAB, true));
            for (int side = -1; side <= 1; side += 2) {
               if (this.t.chance(u, 71, v + side) < 0.85) {
                  this.t.set(u, y, v + side, TownKit.stair(a == 0 ? Blocks.OAK_STAIRS : Blocks.DARK_OAK_STAIRS, this.t.to(0, side)));
               }
            }
         }
         this.t.set(at[0], y + 1, at[1], Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 1 + Math.floorMod(at[0] + at[1], 3)).setValue(CandleBlock.LIT, true));
      }
      this.t.set(-5, y, 3, TownKit.stair(Blocks.SPRUCE_STAIRS, this.t.to(-1, 0)));
      this.t.set(-5, y, 2, TownKit.stair(Blocks.SPRUCE_STAIRS, this.t.to(-1, 0)));
      this.t.set(-5, y, -4, Blocks.BARREL);
      this.t.set(-5, y + 1, -4, Blocks.POTTED_FERN);
      this.t.set(1, y, 4, this.facing(Blocks.LECTERN, 0, -1));
      for (int u = -4; u <= 4; u += 4) {
         this.lamp(u, base + TownHouse.STOREY - 1, 1);
      }
      // the kitchen in the wing: oven, block, and a bare hook over the fire where the good pot hung
      this.t.set(8, y, -4, this.facing(Blocks.SMOKER, 0, 1));
      this.t.set(9, y, -4, Blocks.CAMPFIRE);
      this.t.set(9, y + 2, -4, Blocks.CHAIN);
      this.t.set(10, y, -4, TownKit.under(Blocks.SPRUCE_STAIRS, this.t.to(0, -1)));
      this.t.set(10, y + 1, -4, Blocks.CAKE);
      this.t.set(7, y, -4, Blocks.BARREL);
   }

   /** A schoolroom: three slates on the back wall, and benches that look at them. */
   private void slates(int base) {
      int y = base + 1, back = -this.d + 1;
      String[][] says = {{"", "A B C D", "E F G H", ""}, {"", "1 2 3 4 5", "and one", ""}, {"", "W is for", "Wat", ""}};
      BlockState slate = Blocks.DARK_OAK_WALL_SIGN.defaultBlockState().setValue(net.minecraft.world.level.block.WallSignBlock.FACING, this.t.to(0, 1));
      int hung = 0;
      for (int u = -this.w + 1; u < this.w && hung < 3; u++) {
         if (this.open(u, back) && !this.t.free(u, y + 1, back - 1) && !this.t.get(u, y + 1, back - 1).is(Blocks.GLASS_PANE)) {
            this.t.k().sign(this.t.x(u, back), y + 1, this.t.z(u, back), slate, says[hung++]);
            this.block(u, back);
         }
      }
      for (int v = back + 2; v < this.d - 1; v += 2) {
         for (int u = -this.w + 2; u <= this.w - 2; u++) {
            if (this.open(u, v) && this.t.free(u, y, v) && u != this.doorAt) {
               this.t.set(u, y, v, TownKit.stair(u % 2 == 0 ? Blocks.SPRUCE_STAIRS : Blocks.OAK_STAIRS, this.t.to(0, 1)));
               this.block(u, v);
            }
         }
      }
   }

   private void table(int base, int u, int v) {
      int y = base + 1;
      boolean longer = this.w >= 4 && this.d >= 3;
      int from = u, to = longer ? u + 1 : u;
      for (int a = from; a <= to; a++) {
         if (!this.open(a, v)) {
            return;
         }
      }
      for (int a = from; a <= to; a++) {
         this.t.set(a, y, v, TownKit.slab(Blocks.SPRUCE_SLAB, true));
         this.block(a, v);
         for (int side = -1; side <= 1; side += 2) {
            if (this.open(a, v + side) && this.t.chance(a, 21, v + side) < 0.8) {
               this.t.set(a, y, v + side, TownKit.stair(this.p.look() % 2 == 0 ? Blocks.DARK_OAK_STAIRS : Blocks.OAK_STAIRS, this.t.to(0, side)));
               this.block(a, v + side);
            }
         }
      }
      this.t.set(from, y + 1, v, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
      if (longer) {
         this.t.set(to, y + 1, v, Blocks.POTTED_DANDELION);
      }
   }

   private void beds(int base, int s) {
      Block[] quilts = {Blocks.RED_BED, Blocks.BLUE_BED, Blocks.GREEN_BED, Blocks.BROWN_BED, Blocks.LIGHT_GRAY_BED, Blocks.YELLOW_BED, Blocks.CYAN_BED};
      int wanted = this.p.trade().equals("inn") ? 5 : s == 0 ? 1 : 2, y = base + 1;
      for (int v : new int[]{-this.d + 1, this.d - 1, 0}) {
         for (int side = -1; side <= 1; side += 2) {
            int head = side * (this.w - 1), foot = head - side;
            if (wanted > 0 && this.open(head, v) && this.open(foot, v) && this.t.free(head, y, v)) {
               this.t.bed(quilts[Math.floorMod(this.p.n() * 3 + wanted + s, quilts.length)], foot, y, v, side, 0);
               this.block(head, v);
               this.block(foot, v);
               this.block(foot - side, v);
               // a small table with a light, or a chest at the side
               int by = v > 0 ? v - 1 : v + 1;
               if (this.open(head, by)) {
                  this.t.set(head, y, by, Blocks.BARREL);
                  this.t.set(head, y + 1, by, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true));
                  this.block(head, by);
               }
               wanted--;
            }
         }
      }
      // a rug
      for (int u = -1; u <= 1; u++) {
         for (int v = -1; v <= 0; v++) {
            if (this.open(u, v) && s > 0) {
               this.t.soft(u, y, v, (this.p.n() % 2 == 0 ? Blocks.RED_CARPET : Blocks.GREEN_CARPET).defaultBlockState());
            }
         }
      }
   }

   private String[] trade() {
      return switch (this.p.trade()) {
         case "weaver" -> new String[]{"loom", "wool", "chest", "loom", "counter", "pot", "wool"};
         case "widow" -> new String[]{"flowers", "books", "counter", "chest", "flowers", "pot", "brewing"};
         case "baker" -> new String[]{"oven", "counter", "flour", "oven", "barrels", "counter", "pot"};
         case "carpenter" -> new String[]{"bench", "planks", "stonecutter", "barrels", "bench", "chest", "planks"};
         case "maps" -> new String[]{"maps", "books", "lectern", "chest", "maps", "counter", "pot"};
         case "ringer" -> new String[]{"books", "counter", "lectern", "chest", "pot", "barrels", "books"};
         case "fisher" -> new String[]{"barrels", "counter", "chest", "water", "barrels", "bench", "pot"};
         case "school" -> new String[]{"books", "maps", "books", "lectern", "books", "chest", "stool"};
         case "farmer" -> new String[]{"hay", "barrels", "counter", "water", "hay", "composter", "chest"};
         default -> new String[]{"counter", "barrels", "chest", "water", "books", "pot", "bench"};
      };
   }

   /** Round the walls, one piece a cell with gaps between, none before a door, a stair or a low window. */
   private void walls(int base, String[] pieces, double much) {
      int i = this.p.n() * 3, y = base + 1;
      for (int u = -this.w + 1; u < this.w; u++) {
         i = this.piece(u, y, -this.d + 1, 0, 1, pieces, much, i);
      }
      for (int v = -this.d + 2; v < this.d - 1; v++) {
         i = this.piece(this.w - 1, y, v, -1, 0, pieces, much, i);
      }
      for (int u = this.w - 1; u > -this.w; u--) {
         i = this.piece(u, y, this.d - 1, 0, -1, pieces, much, i);
      }
      for (int v = this.d - 2; v > -this.d + 1; v--) {
         i = this.piece(-this.w + 1, y, v, 1, 0, pieces, much, i);
      }
   }

   private int piece(int u, int y, int v, int du, int dv, String[] pieces, double much, int i) {
      if (!this.open(u, v) || !this.t.free(u, y, v) || this.t.chance(u, y + 31, v) > much) {
         return i;
      }
      this.make(pieces[Math.floorMod(i, pieces.length)], u, y, v, du, dv);
      this.block(u, v);
      return i + 1;
   }

   private BlockState facing(Block b, int du, int dv) {
      return b.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, this.t.to(du, dv));
   }

   private void make(String what, int u, int y, int v, int du, int dv) {
      Direction wall = this.t.to(-du, -dv);
      switch (what) {
         case "chest" -> this.t.set(u, y, v, this.facing(Blocks.CHEST, du, dv));
         case "barrels" -> {
            this.t.set(u, y, v, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.UP));
            if (this.t.chance(u, 3, v) < 0.5) {
               this.t.set(u, y + 1, v, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, this.t.to(du, dv)));
            }
         }
         case "books" -> {
            this.t.set(u, y, v, Blocks.BOOKSHELF);
            this.t.set(u, y + 1, v, this.t.chance(u, 4, v) < 0.5 ? Blocks.BOOKSHELF.defaultBlockState() : Blocks.POTTED_FERN.defaultBlockState());
         }
         case "counter" -> {
            this.t.set(u, y, v, TownKit.under(Blocks.SPRUCE_STAIRS, wall));
            double c = this.t.chance(u, 5, v);
            if (c < 0.3) {
               this.t.set(u, y + 1, v, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 1 + (int) (c * 9)).setValue(CandleBlock.LIT, true));
            } else if (c < 0.5) {
               this.t.set(u, y + 1, v, Blocks.FLOWER_POT);
            } else if (c < 0.62) {
               this.t.set(u, y + 1, v, Blocks.CAKE);
            }
         }
         case "pot" -> this.t.set(u, y, v, this.facing(Blocks.DECORATED_POT, du, dv));
         case "wardrobe" -> {
            this.t.set(u, y, v, this.facing(Blocks.CHISELED_BOOKSHELF, du, dv));
            this.t.set(u, y + 1, v, Blocks.SPRUCE_PLANKS);
         }
         case "candle" -> {
            this.t.set(u, y, v, Blocks.BARREL);
            this.t.set(u, y + 1, v, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
         }
         case "stool" -> this.t.set(u, y, v, TownKit.stair(Blocks.SPRUCE_STAIRS, wall));
         case "loom" -> this.t.set(u, y, v, this.facing(Blocks.LOOM, du, dv));
         case "wool" -> {
            this.t.set(u, y, v, this.t.chance(u, 6, v) < 0.5 ? Blocks.WHITE_WOOL : Blocks.LIGHT_GRAY_WOOL);
            this.t.set(u, y + 1, v, this.t.chance(u, 7, v) < 0.5 ? Blocks.BROWN_CARPET : Blocks.WHITE_CARPET);
         }
         case "flowers" -> {
            this.t.set(u, y, v, TownKit.under(Blocks.DARK_OAK_STAIRS, wall));
            Block[] pots = {Blocks.POTTED_WHITE_TULIP, Blocks.POTTED_LILY_OF_THE_VALLEY, Blocks.POTTED_AZURE_BLUET, Blocks.POTTED_BLUE_ORCHID};
            this.t.set(u, y + 1, v, pots[(int) (this.t.chance(u, 8, v) * pots.length)]);
         }
         case "brewing" -> {
            this.t.set(u, y, v, TownKit.slab(Blocks.SPRUCE_SLAB, true));
            this.t.set(u, y + 1, v, Blocks.BREWING_STAND);
         }
         case "oven" -> {
            this.t.set(u, y, v, this.facing(Blocks.SMOKER, du, dv));
            this.t.set(u, y + 1, v, TownKit.slab(Blocks.BRICK_SLAB, false));
         }
         case "flour" -> {
            this.t.set(u, y, v, Blocks.WHITE_WOOL);
            this.t.set(u, y + 1, v, Blocks.WHITE_CARPET);
         }
         case "bench" -> this.t.set(u, y, v, Blocks.CRAFTING_TABLE);
         case "planks" -> {
            this.t.set(u, y, v, Blocks.SPRUCE_PLANKS);
            this.t.set(u, y + 1, v, TownKit.slab(Blocks.SPRUCE_SLAB, false));
         }
         case "stonecutter" -> this.t.set(u, y, v, this.facing(Blocks.STONECUTTER, du, dv));
         case "maps" -> this.t.set(u, y, v, Blocks.CARTOGRAPHY_TABLE);
         case "lectern" -> this.t.set(u, y, v, this.facing(Blocks.LECTERN, du, dv));
         case "water" -> this.t.set(u, y, v, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3));
         case "hay" -> {
            this.t.set(u, y, v, Blocks.HAY_BLOCK);
            if (this.t.chance(u, 9, v) < 0.4) {
               this.t.set(u, y + 1, v, Blocks.HAY_BLOCK);
            }
         }
         case "composter" -> this.t.set(u, y, v, Blocks.COMPOSTER);
         default -> throw new IllegalArgumentException(what);
      }
   }

   /** The wing of a house with one: the workroom. */
   private void wing(int base, int mid) {
      int u0 = this.w + 1, u1 = this.w + 4, v0 = -this.d + 1, y = base + 1;
      String[] pieces = this.trade();
      int i = this.p.n();
      if (this.p.trade().equals("inn")) {
         return;
      }
      for (int u = u0; u <= u1; u++) {
         if (this.t.chance(u, 41, v0) < 0.85 && this.t.free(u, y, v0)) {
            this.make(pieces[Math.floorMod(i++, pieces.length)], u, y, v0, 0, 1);
         }
      }
      for (int v = v0 + 1; v < mid; v++) {
         if (this.t.chance(u1, 42, v) < 0.6 && this.t.free(u1, y, v)) {
            this.make(pieces[Math.floorMod(i++, pieces.length)], u1, y, v, -1, 0);
         }
      }
   }
}
