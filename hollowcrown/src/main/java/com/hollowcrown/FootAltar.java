package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * The black altar at the eastern foot (OUTER_LANDS_SPEC.md section 4, camp C). Behind the waygate a black stone stands
 * split from top to bottom, its halves leaning apart and chained together, with a broad black table before it on three
 * broken steps. The ground round it is scoured pale, and pale stones, most of them broken, stand about it. The
 * expedition's torn tents and breastworks keep their distance. Looks only.
 */
final class FootAltar extends OuterCamp {
   /** The middle of the split stone, and the line of the table before it. */
   private static final int STONE_V = -18, TABLE_V = -13;
   /** How many blocks a half leans out per block of height. */
   private static final double LEAN = 0.24;
   /** The pale stones: u, v, height, half width, lean along u per block of height. */
   private static final double[][] PALE = {
         {-15, -17, 11, 1.6, 0.06}, {15, -17, 9, 1.7, -0.05}, {-20, -8, 7, 1.4, -0.12}, {20, -6, 9, 1.4, 0.08}, {-20, 1, 4, 1.6, 0}, {19, 7, 5, 1.5, -0.15}};

   private static final BlockState BLACK = b(Blocks.BLACKSTONE), BRICK = b(Blocks.POLISHED_BLACKSTONE_BRICKS), CRACKED = b(Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS);
   private static final BlockState SMOOTH = b(Blocks.POLISHED_BLACKSTONE), CARVED = b(Blocks.CHISELED_POLISHED_BLACKSTONE), GLASSY = b(Blocks.OBSIDIAN), GILDED = b(Blocks.GILDED_BLACKSTONE);
   private static final BlockState BRICK_STAIRS = b(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS), BRICK_SLAB = b(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
   private static final BlockState SMOOTH_STAIRS = b(Blocks.POLISHED_BLACKSTONE_STAIRS), SMOOTH_SLAB = b(Blocks.POLISHED_BLACKSTONE_SLAB);
   private static final BlockState CALCITE = b(Blocks.CALCITE), DIORITE = b(Blocks.DIORITE), ANDESITE = b(Blocks.ANDESITE), TUFF = b(Blocks.TUFF), DIORITE_SLAB = b(Blocks.DIORITE_SLAB);
   private static final BlockState ASH = b(Blocks.LIGHT_GRAY_CONCRETE_POWDER), CINDER = b(Blocks.GRAY_CONCRETE_POWDER), GRAVEL = b(Blocks.GRAVEL), COARSE = b(Blocks.COARSE_DIRT);
   private static final BlockState BARK = b(Blocks.DARK_OAK_LOG), SPRUCE = b(Blocks.SPRUCE_LOG), PEELED = b(Blocks.STRIPPED_SPRUCE_LOG), FENCE = b(Blocks.DARK_OAK_FENCE);
   private static final BlockState PLANKS = b(Blocks.SPRUCE_PLANKS), DARK_STAIRS = b(Blocks.DARK_OAK_STAIRS), COBBLED = b(Blocks.COBBLED_DEEPSLATE);
   private static final BlockState CHAIN = b(Blocks.CHAIN), HUNG = b(Blocks.LANTERN).setValue(LanternBlock.HANGING, true);

   FootAltar(Camps.Camp camp) {
      super(camp);
   }

   private static BlockState b(Block block) {
      return block.defaultBlockState();
   }

   @Override
   void draw() {
      this.scour();
      for (double[] p : PALE) {
         this.pale((int) p[0], (int) p[1], p[2], p[3], p[4]);
      }
      this.fallenStone();
      this.steps();
      this.split();
      this.table();
      this.chains();
      this.camp();
      this.entrance();
      FootMine.snag(this, -9, -21, 7, 1);
      FootMine.snag(this, 20, -11, 5, 2);
      this.waygate();
      this.hearth(6);
      FootMine.post(this, 0, -5);
      // at the ends of the steps, behind the pale stones, by the tents
      FootMine.post(this, -8, -5);
      FootMine.post(this, 8, -5);
      FootMine.post(this, -11, 1);
      FootMine.post(this, 11, 1);
      FootMine.post(this, -10, 5);
      FootMine.post(this, 10, 5);
      FootMine.post(this, -8, 8);
      FootMine.post(this, 8, 8);
      FootMine.post(this, 0, 11);
      FootMine.post(this, 4, 11);
      FootMine.post(this, -6, 2);
      FootMine.post(this, 6, 2);
      this.canvas();
      FootMine.settle(this);
      FootMine.join(this);
   }

   // -- the ground: scoured pale round the stone in long tongues, with black cracks running out from it

   private void scour() {
      for (int u = -23; u <= 23; u++) {
         for (int v = -23; v <= 23; v++) {
            if (dist(u, v) > 22.8) {
               continue;
            }
            double du = u, dv = v - TABLE_V, d = Math.hypot(du, dv), a = Math.atan2(dv, du);
            double tongue = 13 + 4.5 * Terrain.noise(Math.cos(a) * 2.3 + 40, Math.sin(a) * 2.3 + 9, 631) + 2.5 * this.patch(u, v, 3, 632);
            double worn = this.patch(u, v, 4.5, 301);
            double way = Math.min(FootMine.seg(u, v, 0, 23, 0, 2), Math.min(FootMine.seg(u, v, 0, 5, -23, 0), FootMine.seg(u, v, 0, 5, 23, 2)));
            if (d < tongue) {
               double fine = this.patch(u, v, 3.4, 633);
               this.floor(u, v, d < tongue * 0.72 ? d > 9.5 && fine < 0.1 ? ASH : fine > 0.45 ? CALCITE : fine < -0.35 ? ANDESITE : DIORITE : fine > 0.1 ? ASH : fine < -0.4 ? DIORITE : ASH);
               // the cracks: seven, wandering, thinner with distance
               for (int k = 0; k < 7; k++) {
                  double line = -0.35 + k * 0.62 + 0.28 * Terrain.noise(d / 4.0, k * 7.3, 634);
                  double off = Math.abs(Math.IEEEremainder(a - line, 2 * Math.PI)) * d;
                  if (d < tongue - 1 && off < (d < 9 ? 0.75 : 0.5)) {
                     this.floor(u, v, d < 10 ? GLASSY : BLACK);
                  }
               }
            } else if (way < 1.2 + worn) {
               this.floor(u, v, this.hash(u, 3, v) % 4 == 0 ? CINDER : GRAVEL);
            } else if (dist(u, v - 5) < 9 + 2 * worn) {
               this.floor(u, v, worn > 0.2 ? CINDER : worn < -0.2 ? GRAVEL : ASH);
            } else if (d < tongue + 3) {
               this.floor(u, v, worn > -0.3 ? ASH : CINDER);
            }
         }
      }
   }

   // -- the pale stones

   /** A tall stone set in the ground, leaning a little, its top broken off on a slant. */
   private void pale(int cu, int cv, double tall, double half, double lean) {
      this.on(cu, cv, () -> {
         for (int dy = -1; dy <= tall + 2; dy++) {
            double mid = cu + lean * Math.max(0, dy), wide = half * (1 - 0.035 * dy) + (dy <= 0 ? 0.6 : 0);
            for (int u = cu - 4; u <= cu + 4; u++) {
               for (int dv = 0; dv <= 1; dv++) {
                  if (Math.abs(u - mid) > wide || dy > tall + (u - mid) * (lean >= 0 ? 0.9 : -0.9) - dv * 0.8) {
                     continue;
                  }
                  double bed = dy * 0.55 + 0.7 * this.patch(u, cv + dy, 2.5, 636);
                  this.set(u, dy, cv + dv, dy <= 0 ? TUFF : dy == 1 ? ANDESITE : Math.floorMod((int) Math.floor(bed), 4) == 1 ? CALCITE : Math.floorMod((int) Math.floor(bed), 4) == 3 ? ANDESITE : DIORITE);
               }
            }
         }
      });
      // what broke off it lies at its foot, where there is room
      int side = lean >= 0 ? 1 : -1;
      for (int k = 2; k <= 3; k++) {
         int u = cu + side * k, v = cv + 2 + (k & 1), high = k == 2 ? 1 : 0;
         if (dist(u, v) < 23 && dist(u, v) > 11) {
            this.on(u, v, () -> this.set(u, 1, v, high == 1 ? DIORITE : DIORITE_SLAB));
         }
      }
   }

   /** One that fell whole and broke in two on the ground. */
   private void fallenStone() {
      for (int v = 1; v <= 7; v++) {
         if (v == 5) {
            continue;
         }
         for (int u = 14; u <= 15; u++) {
            int su = u + (v > 5 ? 1 : 0), sv = v;
            boolean edge = v == 1 || v == 7;
            this.on(su, sv, () -> {
               this.set(su, 0, sv, TUFF);
               this.set(su, 1, sv, (su + sv) % 3 == 0 ? CALCITE : DIORITE);
               if (!edge && su == (sv > 5 ? 16 : 15)) {
                  this.set(su, 2, sv, DIORITE_SLAB);
               }
            });
         }
      }
   }

   // -- three broad steps, level over the land: more of them show on the low side

   private void steps() {
      this.on(0, -9, () -> {
         int own = this.lie(0, -9);
         for (int tier = 1; tier <= 3; tier++) {
            int hu = 12 - 2 * tier, front = -7 - tier, back = -22 + tier / 2;
            for (int u = -hu; u <= hu; u++) {
               for (int v = back; v <= front; v++) {
                  if (dist(u, v) > 23 || Math.abs(u) + (front - v) < 1) {
                     continue;
                  }
                  // two corners have gone, and the edges are bitten
                  double bite = this.patch(u, v, 2.4, 637);
                  double rim = Math.min(Math.min(hu - Math.abs(u), front - v), v - back);
                  boolean lost = u > hu - 3 && v > front - 3 && tier > 1 - (u & 1) || rim < 1 && bite > 0.42 && Math.abs(u) > 3;
                  if (lost) {
                     if (this.hash(u, tier, v) % 3 == 0 && tier == 1) {
                        this.set(u, 1, v, BRICK_SLAB);
                     }
                     continue;
                  }
                  int foot = Math.min(0, this.lie(u, v) - own);
                  for (int dy = tier == 1 ? foot : tier; dy < tier; dy++) {
                     this.set(u, dy, v, BLACK);
                  }
                  BlockState at;
                  if (rim < 1 && v == front && Math.abs(u) < hu) {
                     at = BRICK_STAIRS.setValue(StairBlock.FACING, facingTowards(0, -1));
                  } else if (rim < 1 && Math.abs(u) == hu && v < front) {
                     at = BRICK_STAIRS.setValue(StairBlock.FACING, facingTowards(-u, 0));
                  } else {
                     at = bite > 0.3 ? CRACKED : bite < -0.35 ? SMOOTH : BRICK;
                  }
                  this.set(u, tier, v, at);
                  // the land behind is higher: cut it away over the steps
                  for (int dy = tier + 1; dy <= 3; dy++) {
                     this.set(u, dy, v, CampBuild.AIR);
                  }
               }
            }
         }
      });
   }

   // -- the split stone

   /** The inner and outer edge of a half (side -1 or 1) at a height over the top step: both follow the same crack. */
   private double inner(int side, int dy, int v) {
      double crack = 1.3 * Terrain.noise(dy / 3.1, v / 5.0, 641) - 0.4;
      return 0.55 + LEAN * dy + side * crack;
   }

   private double outer(int side, int dy) {
      return 6.4 + LEAN * dy * 0.8 - (dy > 9 ? (dy - 9) * 0.12 : 0);
   }

   private static double tall(int side) {
      return side < 0 ? 17 : 14;
   }

   private void split() {
      this.on(0, -9, () -> {
         for (int side = -1; side <= 1; side += 2) {
            for (int dy = 0; dy <= 19; dy++) {
               for (int k = 0; k <= 11; k++) {
                  for (int v = STONE_V - 2; v <= STONE_V + 1; v++) {
                     double in = this.inner(side, dy, v), out = this.outer(side, dy);
                     // the top is broken on a slant that falls away from the split
                     double top = tall(side) - (k - in) * (side < 0 ? 0.55 : 0.8) - (v == STONE_V + 1 ? 0.9 : 0) + 0.8 * Terrain.noise(k / 1.7, v / 2.0, 642 + side);
                     if (k < in || k > out || dy > top || dist(side * k, v) > 23) {
                        continue;
                     }
                     boolean raw = k - in < 1.1;
                     boolean border = out - k < 1 || top - dy < 1;
                     double n = this.patch(side * k + 3 * dy, v, 3.0, 643);
                     BlockState at = raw ? n > 0.45 ? GILDED : GLASSY : v == STONE_V + 1 && (dy == 5 || dy == 10) && !border ? CARVED : border ? BLACK : n > 0.4 ? BLACK : n < -0.5 ? CRACKED : SMOOTH;
                     this.set(side * k, 3 + dy + 1, v, at);
                  }
               }
            }
         }
      });
   }

   // -- the table: a slab nine long on a solid foot, its edge jutting all round

   private void table() {
      this.on(0, -9, () -> {
         for (int u = -4; u <= 4; u++) {
            for (int dv = -2; dv <= 1; dv++) {
               int v = TABLE_V + dv, au = Math.abs(u);
               boolean rim = au == 4 || dv == -2 || dv == 1;
               if (!rim) {
                  this.set(u, 4, v, BLACK);
                  this.set(u, 5, v, au == 3 ? BRICK : au % 2 == 0 ? CARVED : BRICK);
                  this.set(u, 6, v, SMOOTH);
               } else {
                  this.set(u, 6, v, SMOOTH_STAIRS.setValue(StairBlock.HALF, Half.TOP).setValue(StairBlock.FACING, dv == -2 ? facingTowards(0, 1) : dv == 1 ? facingTowards(0, -1) : facingTowards(-u, 0)));
               }
               // one end has cracked off
               boolean broken = u == 4 || u == 3 && dv == 1;
               if (broken) {
                  if (u == 4) {
                     this.set(u, 6, v, CampBuild.AIR);
                  }
               } else {
                  this.set(u, 7, v, dv == 0 && au <= 1 || dv == -1 && u == 0 ? GLASSY : (u + dv) % 4 == 0 ? BRICK : SMOOTH);
               }
            }
         }
         this.set(5, 4, TABLE_V, SMOOTH_SLAB);
         BlockState candle = b(Blocks.BLACK_CANDLE);
         this.set(-4, 8, TABLE_V - 2, candle.setValue(CandleBlock.CANDLES, 3));
         this.set(-3, 8, TABLE_V - 2, candle.setValue(CandleBlock.CANDLES, 1));
         this.set(-4, 8, TABLE_V + 1, candle.setValue(CandleBlock.CANDLES, 2));
         this.set(2, 8, TABLE_V - 2, candle.setValue(CandleBlock.CANDLES, 4));
         // the holders' colours hang high on both halves
         for (int side = -1; side <= 1; side += 2) {
            for (int k = 3; k <= 9; k++) {
               if (!this.free(side * k, 12, STONE_V + 1) && !this.free(side * (k + 1), 12, STONE_V + 1)) {
                  this.wallBanners.add(this.at(side * k, 12, STONE_V + 2));
                  break;
               }
            }
         }
         // two squat pillars at the front of the steps
         for (int side = -1; side <= 1; side += 2) {
            int u = 6 * side;
            this.set(u, 3, TABLE_V + 1, BRICK);
            this.set(u, 4, TABLE_V + 1, CARVED);
            if (side < 0) {
               this.set(u, 5, TABLE_V + 1, SMOOTH);
               this.set(u, 6, TABLE_V + 1, SMOOTH_SLAB);
            } else {
               this.set(u, 5, TABLE_V + 1, BRICK_SLAB);
            }
         }
      });
   }

   // -- the chains

   private void chains() {
      this.on(0, -9, () -> {
         // across the split, tight
         for (int dy : new int[] {9, 12, 15}) {
            for (int side = -1; side <= 1; side += 2) {
               for (int k = 0; k <= 12 && this.free(side * k, dy, STONE_V); k++) {
                  this.set(side * k, dy, STONE_V, FootMine.chain(Direction.Axis.X));
               }
            }
         }
         this.set(0, 14, STONE_V, CHAIN);
         this.set(0, 13, STONE_V, HUNG);
         // out to the two tallest pale stones, each from a ring in the black
         this.taut(-1, 11);
         this.taut(-1, 8);
         this.taut(1, 9);
         // and one that parted: it hangs down the face
         int ring = 8;
         while (ring > 3 && this.free(ring, 13, STONE_V + 1)) {
            ring--;
         }
         for (int dy = 13; dy >= 9; dy--) {
            this.set(ring, dy, STONE_V + 2, dy == 13 ? b(Blocks.POLISHED_BLACKSTONE_WALL) : CHAIN);
         }
      });
      // lengths that lie where they fell
      for (int[] c : new int[][] {{-12, -8}, {-13, -8}, {-14, -8}, {12, -9}, {13, -9}, {4, -7}, {5, -7}}) {
         this.on(c[0], c[1], () -> this.set(c[0], 1, c[1], FootMine.chain(Direction.Axis.X)));
      }
   }

   /** A chain from a half's outer face straight to the pale stone beside it. */
   private void taut(int side, int dy) {
      int v = STONE_V + 1, from = 0;
      for (int k = 4; k <= 12; k++) {
         if (!this.free(side * k, dy, v)) {
            from = k + 1;
         }
      }
      for (int k = from; k <= 20 && this.free(side * k, dy, v); k++) {
         this.set(side * k, dy, v, FootMine.chain(Direction.Axis.X));
      }
   }

   // -- the expedition: tents that open away from the stone, breastworks that face it, a low lookout

   private void camp() {
      FootMine.pitch(this, -14, 14, true, true, true, 1);
      FootMine.pitch(this, -8, 17, false, false, false, 2);
      this.flattened(14, 14);
      this.lookout(-17, 7);
      // breastworks: on the flanks, towards the stone
      this.breastwork(-15, -10, -1);
      this.breastwork(11, 16, -1);
      this.on(-14, 4, () -> this.crates(new int[][] {{-15, 3, 2}, {-14, 3, 1}, {-15, 2, 1}}));
      this.on(17, 11, () -> this.crates(new int[][] {{17, 10, 1}, {18, 11, 2}, {17, 11, 1}}));
   }

   /** Logs laid between posts, sharpened stakes leaning out over them towards the altar. */
   private void breastwork(int u0, int u1, int v) {
      for (int u = u0; u <= u1; u++) {
         int at = u;
         boolean post = u == u0 || u == u1;
         this.on(u, v, () -> {
            this.set(at, 0, v, COBBLED);
            this.set(at, 1, v, post ? BARK : axis(SPRUCE, Direction.Axis.X));
            this.set(at, 2, v, post ? BARK : (at & 1) == 0 ? axis(PEELED, Direction.Axis.X) : b(Blocks.SPRUCE_SLAB));
            if (post) {
               this.set(at, 3, v, FENCE);
            }
         });
         if ((u - u0) % 2 == 1) {
            this.on(u, v - 1, () -> {
               this.set(at, 1, v - 1, DARK_STAIRS.setValue(StairBlock.FACING, facingTowards(0, 1)));
               this.set(at, 2, v - 1, FENCE);
            });
         }
      }
   }

   /** A tent that came down: canvas flat over what was in it, one pole standing. */
   private void flattened(int cu, int cv) {
      for (int du = -2; du <= 2; du++) {
         for (int dv = -2; dv <= 2; dv++) {
            int u = cu + du, v = cv + dv;
            if (Math.abs(du) == 2 && Math.abs(dv) == 2 || du == 2 && dv == -1) {
               continue;
            }
            this.on(u, v, () -> {
               boolean worn = this.patch(u, v, 2.5, 645) > 0;
               boolean lump = Math.abs(u - cu) <= 1 && v == cv;
               this.set(u, 1, v, lump ? worn ? this.s.clothWorn : this.s.cloth : (worn ? this.s.clothWornSlab : this.s.clothSlab).setValue(SlabBlock.TYPE, SlabType.BOTTOM));
               if (u == cu + 1 && v == cv) {
                  this.set(u, 2, v, FENCE);
                  this.set(u, 3, v, FENCE);
               }
            });
         }
      }
      this.on(cu - 3, cv + 1, () -> this.set(cu - 3, 1, cv + 1, axis(PEELED, Direction.Axis.Z)));
   }

   /** A lookout: a deck on four posts with crossed braces, half its rail, a rag of canvas for a roof, a ladder. */
   private void lookout(int cu, int cv) {
      this.on(cu, cv, () -> {
         int own = this.lie(cu, cv);
         for (int du = -2; du <= 2; du += 4) {
            for (int dv = -2; dv <= 2; dv += 4) {
               int land = Math.min(0, this.lie(cu + du, cv + dv) - own);
               for (int dy = land; dy <= (du > 0 && dv > 0 ? 6 : 8); dy++) {
                  this.set(cu + du, dy, cv + dv, dy <= 1 ? COBBLED : dy <= 5 ? BARK : FENCE);
               }
            }
         }
         for (int du = -2; du <= 2; du++) {
            for (int dv = -2; dv <= 2; dv++) {
               int ring = Math.max(Math.abs(du), Math.abs(dv));
               boolean corner = Math.abs(du) == 2 && Math.abs(dv) == 2;
               if (!corner && !(du == 1 && dv == 1)) {
                  this.set(cu + du, 5, cv + dv, ring == 2 ? axis(BARK, Math.abs(du) == 2 ? Direction.Axis.Z : Direction.Axis.X) : PLANKS);
               }
               if (ring == 2 && !corner && (du == -2 || dv == -2)) {
                  this.set(cu + du, 6, cv + dv, FENCE);
               }
               if (du < 1 && !(du == 0 && dv > 0)) {
                  this.set(cu + du, 9, cv + dv, du == -2 ? this.s.clothWornSlab : this.s.clothSlab);
               }
            }
         }
         for (int dv = -2; dv <= 2; dv += 4) {
            this.set(cu - 1, 4, cv + dv, DARK_STAIRS.setValue(StairBlock.HALF, Half.TOP).setValue(StairBlock.FACING, facingTowards(-1, 0)));
            this.set(cu + 1, 4, cv + dv, DARK_STAIRS.setValue(StairBlock.HALF, Half.TOP).setValue(StairBlock.FACING, facingTowards(1, 0)));
         }
         // the ladder's own post, on the camp's side
         for (int dy = 0; dy <= 5; dy++) {
            this.set(cu + 2, dy, cv, dy == 0 ? COBBLED : BARK);
            if (dy > 0) {
               this.set(cu + 3, dy, cv, b(Blocks.LADDER).setValue(LadderBlock.FACING, facingTowards(1, 0)));
            }
         }
      });
   }

   /** The same grey canvas as the other camps outside the range, whatever the forest's own style says. */
   private void canvas() {
      Block[][] swap = {{Blocks.SMOOTH_SANDSTONE, Blocks.POLISHED_ANDESITE}, {Blocks.SANDSTONE, Blocks.ANDESITE}, {Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.POLISHED_ANDESITE_STAIRS},
            {Blocks.SANDSTONE_STAIRS, Blocks.ANDESITE_STAIRS}, {Blocks.SMOOTH_SANDSTONE_SLAB, Blocks.POLISHED_ANDESITE_SLAB}, {Blocks.SANDSTONE_SLAB, Blocks.ANDESITE_SLAB}};
      this.blocks.replaceAll((key, state) -> {
         for (Block[] pair : swap) {
            if (state.is(pair[0])) {
               return pair[1].withPropertiesOf(state);
            }
         }
         return state;
      });
   }

   // -- the way in: two tall posts with the holders' colours, stakes, and a low broken wall on one side

   private void entrance() {
      for (int side = -1; side <= 1; side += 2) {
         int s = side;
         this.on(3 * s, 17, () -> {
            for (int dy = 0; dy <= 5; dy++) {
               this.set(3 * s, dy, 17, dy <= 1 ? COBBLED : dy <= 3 ? BARK : FENCE);
            }
            this.set(4 * s, 1, 17, DARK_STAIRS.setValue(StairBlock.FACING, facingTowards(-s, 0)));
            this.poleBanners.add(this.at(3 * s, 6, 17));
         });
         this.on(4 * s, 20, () -> {
            this.set(4 * s, 1, 20, FENCE);
            this.set(4 * s, 2, 20, FENCE);
            this.stakes.add(this.at(4 * s, 3, 20));
         });
      }
      for (int u = 5; u <= 9; u++) {
         int at = u;
         this.on(u, 19, () -> {
            this.set(at, 0, 19, COBBLED);
            this.set(at, 1, 19, at % 3 == 0 ? COBBLED : axis(SPRUCE, Direction.Axis.X));
            this.set(at, 2, 19, at % 2 == 0 ? FENCE : null);
         });
      }
   }
}
