package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The region's library of hand-designed trees, rocks and fallen wood. Each kind is an age series (young, grown,
 * old, a rare giant) of several shapes, built once when the game starts and then set down turned and mirrored,
 * the way map builders work from a tree pack. No game classes: the tools draw the same shapes.
 *
 * How the shapes are made follows the builders' rules collected in the research notes: a skeleton first; a trunk
 * that divides into limbs instead of thinning to nothing; roots where the base is wide; leaves as separate domed
 * clusters on the branch ends, with gaps and bare wood showing, never one ball; two kinds of leaf mixed; conifers
 * in tiers with gaps and snow of uneven depth.
 */
public final class Trees {
   /** A finished shape. Voxel y 0 is the first block above the ground at the foot. */
   public static final class Shape {
      public final int[] x, y, z, mat;
      public final int reach, top;
      /** Lies on the ground: every column follows the ground's own height. */
      public final boolean lies;

      Shape(B b, boolean lies) {
         int n = b.vox.size(), i = 0, reach = 0, top = 0;
         this.x = new int[n];
         this.y = new int[n];
         this.z = new int[n];
         this.mat = new int[n];
         for (Map.Entry<Integer, Integer> e : b.vox.entrySet()) {
            int k = e.getKey();
            this.x[i] = (k & 1023) - 512;
            this.z[i] = (k >> 10 & 1023) - 512;
            this.y[i] = (k >> 20 & 1023) - 512;
            this.mat[i] = e.getValue();
            reach = Math.max(reach, Math.max(Math.abs(this.x[i]), Math.abs(this.z[i])));
            top = Math.max(top, this.y[i]);
            i++;
         }
         this.reach = reach;
         this.top = top;
         this.lies = lies;
      }
   }

   // ---- the library ----

   public static final Shape[] AUTUMN_OAK_YOUNG, AUTUMN_OAK, AUTUMN_OAK_OLD, AUTUMN_GIANT, MAPLE, MAPLE_OLD, ASPEN_YOUNG, ASPEN, AUTUMN_BUSH;
   public static final Shape[] FIR_YOUNG, FIR, SPRUCE, SPRUCE_OLD, SNAG, KRUMMHOLZ, LARCH, LARCH_YOUNG;
   public static final Shape[] JUNGLE_YOUNG, JUNGLE, JUNGLE_GIANT, WILLOW, GREEN_BUSH, BAMBOO;
   public static final Shape[] DEAD_SMALL, DEAD, DEAD_BIG, DEAD_BROKEN, CHARRED, CHARRED_BIG;
   public static final Shape[] LOG_SPRUCE, LOG_OAK, LOG_DEAD, LOG_CHARRED, LOG_JUNGLE, STUMP_OAK, STUMP_DEAD;
   public static final Shape[] PEBBLE, BOULDER, BOULDER_BIG, OUTCROP, ICE_SHARDS, BASALT_COLUMNS;
   /** The meadows' landmarks (2026-12-21 redesign): rings of rough standing stones, low slabs of rock on the knolls. */
   public static final Shape[] STONE_RING, SLAB;

   /** Every shape with a name, for the tools' design sheets. */
   public static final Map<String, Shape[]> ALL = new java.util.LinkedHashMap<>();

   static {
      long s = 7001;
      // the valley: oaks (spreading), maples (round and dense), aspens (slender, white trunks), one giant
      AUTUMN_OAK_YOUNG = add("autumn oak, young", many(4, s += 10, (r, i) -> broadleaf(r, 5 + i % 3, 0.5, 0.05, 3, 0.55, 2.6, 0.5, 2.1, 0.75, Mat.OAK_WOOD, Mat.OAK_LEAVES, Mat.DARK_OAK_LEAVES, 0.2, 0, 0.15, false)));
      AUTUMN_OAK = add("autumn oak", many(6, s += 10, (r, i) -> broadleaf(r, 9 + i % 4, 0.9, 0.07, 4 + i % 2, 0.45, 4.6, 0.38, 2.9, 0.72, Mat.OAK_WOOD, Mat.OAK_LEAVES, Mat.DARK_OAK_LEAVES, 0.25, 3, 0.2, false)));
      AUTUMN_OAK_OLD = add("autumn oak, old", many(4, s += 10, (r, i) -> broadleaf(r, 13 + i % 3 * 2, 1.5, 0.06, 5 + i % 2, 0.4, 6.8, 0.3, 3.5, 0.68, Mat.DARK_OAK_WOOD, Mat.OAK_LEAVES, Mat.DARK_OAK_LEAVES, 0.3, 5, 0.25, false)));
      AUTUMN_GIANT = add("autumn giant", many(3, s += 10, (r, i) -> broadleaf(r, 22 + i * 3, 2.4, 0.04, 7, 0.42, 10.5, 0.32, 4.6, 0.62, Mat.DARK_OAK_WOOD, Mat.OAK_LEAVES, Mat.DARK_OAK_LEAVES, 0.3, 7, 0.3, false)));
      MAPLE = add("maple", many(5, s += 10, (r, i) -> broadleaf(r, 7 + i % 3, 0.8, 0.03, 5, 0.42, 3.2, 0.62, 2.7, 0.9, Mat.SPRUCE_WOOD, Mat.OAK_LEAVES, Mat.ACACIA_LEAVES, 0.2, 2, 0.1, false)));
      MAPLE_OLD = add("maple, old", many(3, s += 10, (r, i) -> broadleaf(r, 11 + i * 2, 1.4, 0.03, 6, 0.4, 5.0, 0.6, 3.4, 0.9, Mat.SPRUCE_WOOD, Mat.OAK_LEAVES, Mat.ACACIA_LEAVES, 0.2, 4, 0.15, false)));
      ASPEN_YOUNG = add("aspen, young", many(3, s += 10, (r, i) -> aspen(r, 7 + i, 1.5)));
      ASPEN = add("aspen", many(6, s += 10, (r, i) -> aspen(r, 11 + i, 2.0 + (i % 2) * 0.3)));
      AUTUMN_BUSH = add("autumn bush", many(4, s += 10, (r, i) -> bush(r, 1.3 + i * 0.25, Mat.OAK_WOOD, Mat.OAK_LEAVES, Mat.DARK_OAK_LEAVES)));

      // Frost: narrow firs, tiered spruces, old giants with bare lower trunks, dead snags, wind-bent scrub
      FIR_YOUNG = add("fir, young", many(4, s += 10, (r, i) -> conifer(r, 5 + i, 1, 1.6, 0.9, 2, 0.5, Mat.SPRUCE_WOOD, Mat.SPRUCE_LEAVES, 0.55)));
      FIR = add("fir", many(6, s += 10, (r, i) -> conifer(r, 12 + i * 2, 2, 2.3 + (i % 2) * 0.4, 0.85, 2, 0.5, Mat.SPRUCE_WOOD, Mat.SPRUCE_LEAVES, 0.6)));
      SPRUCE = add("spruce", many(6, s += 10, (r, i) -> conifer(r, 10 + i * 2, 2 + i % 2, 3.6 + (i % 3) * 0.4, 1.0, 3, 0.5, Mat.SPRUCE_WOOD, Mat.SPRUCE_LEAVES, 0.6)));
      SPRUCE_OLD = add("spruce, old", many(4, s += 10, (r, i) -> conifer(r, 24 + i * 3, 7 + i, 5.2, 1.05, 3, 1.3, Mat.SPRUCE_WOOD, Mat.SPRUCE_LEAVES, 0.65)));
      SNAG = add("snag", many(4, s += 10, (r, i) -> dead(r, 6 + i * 2, 0.5 + (i > 1 ? 0.4 : 0), 2 + i % 2, 2.2, Mat.SPRUCE_WOOD, Mat.SPRUCE_FENCE, true, 0.5)));
      KRUMMHOLZ = add("krummholz", many(4, s += 10, (r, i) -> scrub(r, 1.6 + i * 0.3, Mat.SPRUCE_WOOD, Mat.SPRUCE_LEAVES, 0.6)));
      // the west shoulders: golden larches
      LARCH_YOUNG = add("larch, young", many(3, s += 10, (r, i) -> conifer(r, 6 + i, 1, 1.9, 0.9, 2, 0.5, Mat.SPRUCE_WOOD, Mat.OAK_LEAVES, 0)));
      LARCH = add("larch", many(5, s += 10, (r, i) -> conifer(r, 13 + i * 2, 3, 3.3, 0.95, 3, 0.6, Mat.SPRUCE_WOOD, Mat.OAK_LEAVES, 0)));

      // Verdant: buttressed rainforest trees with flat umbrella crowns and hanging vines, willows by the water
      JUNGLE_YOUNG = add("rainforest tree, young", many(4, s += 10, (r, i) -> broadleaf(r, 7 + i, 0.5, 0.06, 3, 0.6, 3.0, 0.45, 2.4, 0.6, Mat.JUNGLE_WOOD, Mat.JUNGLE_LEAVES, Mat.OAK_LEAVES, 0.3, 0, 0.3, true)));
      JUNGLE = add("rainforest tree", many(6, s += 10, (r, i) -> broadleaf(r, 13 + i * 2, 1.2, 0.05, 5, 0.6, 5.6, 0.3, 3.3, 0.55, Mat.JUNGLE_WOOD, Mat.JUNGLE_LEAVES, Mat.OAK_LEAVES, 0.3, 4, 0.35, true)));
      JUNGLE_GIANT = add("rainforest giant", many(4, s += 10, (r, i) -> broadleaf(r, 26 + i * 3, 2.3, 0.03, 7, 0.66, 10.0, 0.24, 4.4, 0.5, Mat.JUNGLE_WOOD, Mat.JUNGLE_LEAVES, Mat.OAK_LEAVES, 0.3, 6, 0.4, true)));
      WILLOW = add("willow", many(4, s += 10, (r, i) -> willow(r, 6 + i, Mat.MANGROVE_WOOD, Mat.OAK_LEAVES, Mat.MANGROVE_LEAVES)));
      GREEN_BUSH = add("green bush", many(5, s += 10, (r, i) -> bush(r, 1.2 + i * 0.25, Mat.JUNGLE_WOOD, i % 2 == 0 ? Mat.AZALEA_LEAVES : Mat.JUNGLE_LEAVES, i == 3 ? Mat.FLOWERING_AZALEA : Mat.OAK_LEAVES)));
      BAMBOO = add("bamboo", many(3, s += 10, (r, i) -> bamboo(r, 5 + i * 2)));

      // the Greywaste and Ember: bleached and charred dead trees
      DEAD_SMALL = add("dead tree, small", many(4, s += 10, (r, i) -> dead(r, 4 + i, 0.5, 2, 1.8, Mat.ACACIA_WOOD, Mat.SPRUCE_FENCE, false, 0)));
      DEAD = add("dead tree", many(6, s += 10, (r, i) -> dead(r, 7 + i, 0.8, 3 + i % 2, 3.4, i % 3 == 0 ? Mat.SPRUCE_WOOD : Mat.ACACIA_WOOD, Mat.SPRUCE_FENCE, false, 0)));
      DEAD_BIG = add("dead tree, old", many(4, s += 10, (r, i) -> dead(r, 12 + i * 2, 1.5, 5, 6.0, Mat.ACACIA_WOOD, Mat.SPRUCE_FENCE, false, 0)));
      DEAD_BROKEN = add("broken trunk", many(4, s += 10, (r, i) -> dead(r, 3 + i, 0.9, i % 2, 1.5, i % 2 == 0 ? Mat.ACACIA_WOOD : Mat.SPRUCE_WOOD, Mat.SPRUCE_FENCE, true, 0)));
      CHARRED = add("charred tree", many(5, s += 10, (r, i) -> dead(r, 5 + i, 0.6, 2 + i % 2, 2.4, Mat.DARK_OAK_WOOD, Mat.DARK_OAK_FENCE, i % 2 == 0, 0)));
      CHARRED_BIG = add("charred tree, old", many(3, s += 10, (r, i) -> dead(r, 11 + i * 2, 1.4, 4, 4.6, Mat.DARK_OAK_WOOD, Mat.DARK_OAK_FENCE, i == 1, 0)));

      // fallen wood
      LOG_SPRUCE = add("fallen spruce", many(4, s += 10, (r, i) -> fallen(r, 5 + i * 2, Mat.SPRUCE_LOG, Mat.SPRUCE_WOOD, false)));
      LOG_OAK = add("fallen oak", many(4, s += 10, (r, i) -> fallen(r, 4 + i * 2, i % 2 == 0 ? Mat.OAK_LOG : Mat.DARK_OAK_LOG, i % 2 == 0 ? Mat.OAK_WOOD : Mat.DARK_OAK_WOOD, true)));
      LOG_DEAD = add("fallen dead trunk", many(4, s += 10, (r, i) -> fallen(r, 4 + i * 2, i % 2 == 0 ? Mat.ACACIA_LOG : Mat.SPRUCE_LOG, i % 2 == 0 ? Mat.ACACIA_WOOD : Mat.SPRUCE_WOOD, false)));
      LOG_CHARRED = add("fallen charred trunk", many(3, s += 10, (r, i) -> fallen(r, 4 + i * 2, Mat.DARK_OAK_LOG, Mat.DARK_OAK_WOOD, false)));
      LOG_JUNGLE = add("fallen rainforest trunk", many(3, s += 10, (r, i) -> fallen(r, 6 + i * 3, Mat.JUNGLE_LOG, Mat.JUNGLE_WOOD, true)));
      STUMP_OAK = add("stump", many(3, s += 10, (r, i) -> stump(r, 1 + i % 2, Mat.OAK_LOG, Mat.OAK_WOOD, true)));
      STUMP_DEAD = add("dead stump", many(3, s += 10, (r, i) -> stump(r, 1 + i % 2, Mat.ACACIA_LOG, Mat.ACACIA_WOOD, false)));

      // rock: lumpy, half-buried, big ones with ledges; Flora gives each region its own stone and cover
      PEBBLE = add("pebbles", many(5, s += 10, (r, i) -> boulder(r, 1.0 + i * 0.15, 0.8, 1.0 + (i % 2) * 0.5)));
      BOULDER = add("boulder", many(6, s += 10, (r, i) -> boulder(r, 2.0 + i * 0.25, 1.5 + (i % 3) * 0.4, 1.8 + (i % 2) * 0.8)));
      BOULDER_BIG = add("boulder, big", many(5, s += 10, (r, i) -> boulder(r, 3.6 + i * 0.5, 2.8 + (i % 3) * 0.7, 3.2 + (i % 2))));
      OUTCROP = add("outcrop", many(4, s += 10, (r, i) -> outcrop(r, 5 + i, 7 + i * 3)));
      ICE_SHARDS = add("ice shards", many(5, s += 10, (r, i) -> shards(r, 3 + i * 2, 3 + i % 3, Mat.PACKED_ICE, Mat.BLUE_ICE)));
      BASALT_COLUMNS = add("basalt columns", many(5, s += 10, (r, i) -> columns(r, 2.5 + i * 0.7, 3 + i * 1.5)));

      STONE_RING = add("standing stones", many(3, s += 10, (r, i) -> stoneRing(r, 7 + i, 9 + i)));
      SLAB = add("rock slab", many(4, s += 10, (r, i) -> boulder(r, 2.8 + i * 0.5, 0.9, 2.0 + (i % 2) * 0.7)));

      // the foliage pass (2026-12-23), added last so every older shape keeps its form: the tall trees of the woods
      // round the castle, the avenue to its bridge, and the meadow's thickets
      SENTINEL = add("sentinel pine", many(6, s += 10, (r, i) -> pine(r, 32 + i * 3, 1.5 + (i % 3) * 0.2)));
      ELDER = add("elder oak", many(5, s += 10, (r, i) -> broadleaf(r, 24 + i * 2, 2.0 + (i % 2) * 0.3, 0.03, 7, 0.52, 8.4, 0.5, 4.1, 0.7, Mat.DARK_OAK_WOOD, Mat.DARK_OAK_LEAVES, Mat.OAK_LEAVES, 0.3, 6, 0.25, false)));
      CYPRESS = add("avenue cypress", many(6, s += 10, (r, i) -> spire(r, 17 + i * 2, 2.1 + (i % 3) * 0.3)));
      DARK_SPRUCE = add("dark spruce", many(6, s += 10, (r, i) -> conifer(r, 16 + i * 2, 3 + i % 2, 3.8 + (i % 3) * 0.4, 1.0, 3, 0.7, Mat.SPRUCE_WOOD, Mat.SPRUCE_LEAVES, 0)));
      DARK_FIR = add("dark fir", many(5, s += 10, (r, i) -> conifer(r, 7 + i * 2, 1 + i % 2, 1.8 + (i % 2) * 0.5, 0.9, 2, 0.5, Mat.SPRUCE_WOOD, Mat.SPRUCE_LEAVES, 0)));
      HAWTHORN = add("hawthorn", many(5, s += 10, (r, i) -> broadleaf(r, 4 + i % 3, 0.5, 0.08, 3, 0.5, 2.3, 0.4, 2.0, 0.8, Mat.OAK_WOOD, i % 2 == 0 ? Mat.FLOWERING_AZALEA : Mat.AZALEA_LEAVES,
            i % 2 == 0 ? Mat.AZALEA_LEAVES : Mat.FLOWERING_AZALEA, 0.35, 0, 0.1, false)));
      MEADOW_BUSH = add("meadow bush", many(6, s += 10, (r, i) -> bush(r, 1.2 + i * 0.22, Mat.OAK_WOOD, i % 3 == 1 ? Mat.AZALEA_LEAVES : Mat.OAK_LEAVES, i % 3 == 2 ? Mat.FLOWERING_AZALEA : Mat.AZALEA_LEAVES)));

      // the green valley (2026-12-23), again last: the woods' tall canopy, pines between the sentinels and the firs, a few
      // blossom trees, undergrowth and saplings
      FOREST_OAK = add("forest oak", many(7, s += 10, (r, i) -> broadleaf(r, 15 + i, 1.0 + (i % 3) * 0.2, 0.035, 5 + i % 2, 0.56, 4.6, 0.55, 3.2, 0.72, i % 3 == 2 ? Mat.DARK_OAK_WOOD : Mat.OAK_WOOD, Mat.OAK_LEAVES, Mat.DARK_OAK_LEAVES, 0.3, 4, 0.2, false)));
      HILL_PINE = add("hill pine", many(6, s += 10, (r, i) -> pine(r, 19 + i * 2, 1.0 + (i % 2) * 0.2)));
      TALL_BIRCH = add("tall birch", many(5, s += 10, (r, i) -> aspen(r, 16 + i, 2.3 + (i % 2) * 0.3)));
      BLOSSOM = add("blossom tree", many(4, s += 10, (r, i) -> broadleaf(r, 6 + i, 0.6, 0.09, 4, 0.45, 3.4, 0.4, 2.4, 0.62, Mat.CHERRY_WOOD, Mat.CHERRY_LEAVES, Mat.CHERRY_LEAVES, 0, 2, 0.3, false)));
      UNDERWOOD = add("underwood", many(8, s += 10, (r, i) -> bush(r, 1.3 + (i % 4) * 0.3, i % 4 == 3 ? Mat.SPRUCE_WOOD : Mat.OAK_WOOD, i % 4 == 3 ? Mat.SPRUCE_LEAVES : i % 4 == 1 ? Mat.DARK_OAK_LEAVES : Mat.OAK_LEAVES, i % 2 == 0 ? Mat.AZALEA_LEAVES : Mat.OAK_LEAVES)));
      OAK_SAPLING = add("oak sapling", many(4, s += 10, (r, i) -> broadleaf(r, 3 + i % 2, 0.5, 0.05, 2, 0.6, 1.2, 0.6, 1.5, 0.8, Mat.OAK_WOOD, Mat.OAK_LEAVES, Mat.DARK_OAK_LEAVES, 0.2, 0, 0, false)));
      FIR_SAPLING = add("fir sapling", many(4, s += 10, (r, i) -> conifer(r, 4 + i, 0, 1.3 + (i % 2) * 0.3, 0.9, 2, 0.5, Mat.SPRUCE_WOOD, Mat.SPRUCE_LEAVES, 0)));
      // hawthorn and bush again in full green: azalea leaves alone look brown from afar
      THORN = add("green thorn", many(6, s += 10, (r, i) -> broadleaf(r, 4 + i % 3, 0.5, 0.1, 4, 0.35, 2.4, 0.3, 2.2, 0.85, Mat.OAK_WOOD, Mat.OAK_LEAVES, i % 3 == 0 ? Mat.FLOWERING_AZALEA : Mat.DARK_OAK_LEAVES, i % 3 == 0 ? 0.14 : 0.3, 0, 0.25, false)));
      GREEN_THICKET = add("green thicket", many(8, s += 10, (r, i) -> bush(r, 1.2 + i * 0.17, Mat.OAK_WOOD, i % 4 == 3 ? Mat.DARK_OAK_LEAVES : Mat.OAK_LEAVES, i % 4 == 1 ? Mat.FLOWERING_AZALEA : i % 4 == 2 ? Mat.AZALEA_LEAVES : Mat.OAK_LEAVES)));

      // the dark forest range (2026-12-23), again last: weeping spruces, gnarled blackwoods, bent pines for the ledges, what
      // has died and fallen among them, and a dark undergrowth
      WEEPING_OLD = add("weeping spruce, old", many(5, s += 10, (r, i) -> weeping(r, 32 + i * 3, 1.5 + (i % 2) * 0.3, 8.0)));
      WEEPING = add("weeping spruce", many(8, s += 10, (r, i) -> weeping(r, 17 + i * 2, 0.9 + (i % 3) * 0.15, 5.0 + (i % 3) * 0.5)));
      BLACKWOOD_OLD = add("blackwood, old", many(5, s += 10, (r, i) -> broadleaf(r, 20 + i * 2, 2.4 + (i % 2) * 0.3, 0.06, 8, 0.46, 9.2, 0.3, 4.2, 0.5, Mat.DARK_OAK_WOOD, Mat.DARK_OAK_LEAVES, Mat.SPRUCE_LEAVES, 0.22, 9, 0.5, true)));
      BLACKWOOD = add("blackwood", many(7, s += 10, (r, i) -> broadleaf(r, 12 + i, 1.2 + (i % 3) * 0.2, 0.08, 5 + i % 2, 0.5, 5.4, 0.35, 3.2, 0.55, Mat.DARK_OAK_WOOD, Mat.DARK_OAK_LEAVES, Mat.SPRUCE_LEAVES, 0.2, 5, 0.4, true)));
      BLACKWOOD_YOUNG = add("blackwood, young", many(5, s += 10, (r, i) -> broadleaf(r, 5 + i, 0.5, 0.1, 3, 0.5, 2.6, 0.4, 2.1, 0.65, Mat.DARK_OAK_WOOD, Mat.DARK_OAK_LEAVES, Mat.SPRUCE_LEAVES, 0.2, 0, 0.3, false)));
      BENT_PINE = add("bent pine", many(7, s += 10, (r, i) -> bent(r, 8 + i, 0.9 + (i % 2) * 0.2)));
      BENT_PINE_SMALL = add("bent pine, small", many(5, s += 10, (r, i) -> bent(r, 4 + i % 3, 0.5)));
      DARK_DEAD = add("dead blackwood", many(6, s += 10, (r, i) -> dead(r, 13 + i * 2, 1.3 + (i % 2) * 0.3, 5, 5.4, i % 2 == 0 ? Mat.DARK_OAK_WOOD : Mat.SPRUCE_WOOD, Mat.DARK_OAK_FENCE, i % 3 == 2, 0)));
      SNAG_TALL = add("tall snag", many(6, s += 10, (r, i) -> dead(r, 7 + i * 2, 0.6 + (i > 2 ? 0.3 : 0), 3, 2.2, Mat.SPRUCE_WOOD, Mat.SPRUCE_FENCE, i % 2 == 0, 0)));
      FALLEN_GIANT = add("fallen giant", many(6, s += 10, (r, i) -> giantLog(r, 9 + i, i % 2 == 0 ? Mat.DARK_OAK_LOG : Mat.SPRUCE_LOG, i % 2 == 0 ? Mat.DARK_OAK_WOOD : Mat.SPRUCE_WOOD)));
      HOLLOW_STUMP = add("hollow stump", many(5, s += 10, (r, i) -> hollow(r, 3 + i, 2.0 + (i % 2) * 0.5, i % 2 == 0 ? Mat.DARK_OAK_WOOD : Mat.SPRUCE_WOOD)));
      DARK_BUSH = add("dark bush", many(8, s += 10, (r, i) -> bush(r, 1.1 + i * 0.16, i % 2 == 0 ? Mat.DARK_OAK_WOOD : Mat.SPRUCE_WOOD, i % 2 == 0 ? Mat.DARK_OAK_LEAVES : Mat.SPRUCE_LEAVES, i % 3 == 0 ? Mat.AZALEA_LEAVES : Mat.SPRUCE_LEAVES)));
   }

   /** The dark forest range's kinds (2026-12-23). */
   public static final Shape[] WEEPING_OLD, WEEPING, BLACKWOOD_OLD, BLACKWOOD, BLACKWOOD_YOUNG, BENT_PINE, BENT_PINE_SMALL, DARK_DEAD, SNAG_TALL, FALLEN_GIANT, HOLLOW_STUMP, DARK_BUSH;

   /** The foliage pass's kinds (2026-12-23). */
   public static final Shape[] SENTINEL, ELDER, CYPRESS, DARK_SPRUCE, DARK_FIR, HAWTHORN, MEADOW_BUSH;
   /** The green valley's kinds (2026-12-23). */
   public static final Shape[] FOREST_OAK, HILL_PINE, TALL_BIRCH, BLOSSOM, UNDERWOOD, OAK_SAPLING, FIR_SAPLING, THORN, GREEN_THICKET;

   private Trees() {
   }

   private interface Maker {
      Shape make(Random rnd, int i);
   }

   private static Shape[] many(int n, long seed, Maker maker) {
      Shape[] out = new Shape[n];
      for (int i = 0; i < n; i++) {
         out[i] = maker.make(new Random(seed * 7919 + i * 104729L), i);
      }
      return out;
   }

   private static Shape[] add(String name, Shape[] shapes) {
      ALL.put(name, shapes);
      return shapes;
   }

   // ---- the block store a shape is built in ----

   static final class B {
      final HashMap<Integer, Integer> vox = new HashMap<>();
      final Random rnd;

      B(Random rnd) {
         this.rnd = rnd;
      }

      static int key(int x, int y, int z) {
         return x + 512 | z + 512 << 10 | y + 512 << 20;
      }

      /** Wood and rock win over leaves. */
      void hard(int x, int y, int z, int mat) {
         this.vox.put(key(x, y, z), mat);
      }

      void soft(int x, int y, int z, int mat) {
         this.vox.putIfAbsent(key(x, y, z), mat);
      }

      int at(int x, int y, int z) {
         return this.vox.getOrDefault(key(x, y, z), Mat.AIR);
      }

      boolean empty(int x, int y, int z) {
         return !this.vox.containsKey(key(x, y, z));
      }

      double r() {
         return this.rnd.nextDouble();
      }

      /** A level disc of wood: radius 0.5 is one block, 1 a plus, 1.5 three by three. */
      void disc(double cx, int y, double cz, double radius, int mat) {
         int ix = (int) Math.round(cx), iz = (int) Math.round(cz);
         if (radius < 0.8) {
            this.hard(ix, y, iz, mat);
            return;
         }
         int n = (int) Math.ceil(radius);
         for (int dx = -n; dx <= n; dx++) {
            for (int dz = -n; dz <= n; dz++) {
               double ex = ix + dx - cx, ez = iz + dz - cz;
               if (ex * ex + ez * ez <= radius * radius + 0.3) {
                  this.hard(ix + dx, y, iz + dz, mat);
               }
            }
         }
      }

      /** A limb from one point to another, its thickness running from r0 to r1. */
      void limb(double x0, double y0, double z0, double x1, double y1, double z1, double r0, double r1, int mat) {
         double len = Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0) + (z1 - z0) * (z1 - z0));
         int n = Math.max(1, (int) Math.ceil(len * 2));
         for (int i = 0; i <= n; i++) {
            double t = i / (double) n, r = r0 + (r1 - r0) * t;
            double x = x0 + (x1 - x0) * t, y = y0 + (y1 - y0) * t, z = z0 + (z1 - z0) * t;
            if (r < 0.8) {
               this.hard((int) Math.round(x), (int) Math.round(y), (int) Math.round(z), mat);
            } else {
               int m = (int) Math.ceil(r);
               for (int dx = -m; dx <= m; dx++) {
                  for (int dy = -m; dy <= m; dy++) {
                     for (int dz = -m; dz <= m; dz++) {
                        if (dx * dx + dy * dy + dz * dz <= r * r + 0.3) {
                           this.hard((int) Math.round(x) + dx, (int) Math.round(y) + dy, (int) Math.round(z) + dz, mat);
                        }
                     }
                  }
               }
            }
         }
      }

      /**
       * A cluster of leaves: domed above its centre, flatter and shorter below, with a ragged rim. `alt` is the
       * second leaf, in patches.
       */
      void cluster(double cx, double cy, double cz, double rx, double ry, int leaf, int alt, double mix) {
         int n = (int) Math.ceil(rx), up = (int) Math.ceil(ry);
         int main = this.r() < mix ? alt : leaf;
         for (int dy = -up; dy <= up; dy++) {
            for (int dx = -n; dx <= n; dx++) {
               for (int dz = -n; dz <= n; dz++) {
                  double ex = Math.round(cx) + dx - cx, ey = Math.round(cy) + dy - cy, ez = Math.round(cz) + dz - cz;
                  double ny = ey < 0 ? ey / (ry * 0.5) : ey / ry;
                  double d = (ex * ex + ez * ez) / (rx * rx) + ny * ny;
                  if (d <= 1 - 0.34 * this.r()) {
                     this.soft((int) Math.round(cx) + dx, (int) Math.round(cy) + dy, (int) Math.round(cz) + dz, this.r() < 0.12 ? (main == leaf ? alt : leaf) : main);
                  }
               }
            }
         }
      }

      private List<int[]> leaves() {
         List<int[]> out = new ArrayList<>();
         for (Map.Entry<Integer, Integer> e : this.vox.entrySet()) {
            if (Mat.kind(e.getValue()) == Mat.LEAVES) {
               int k = e.getKey();
               out.add(new int[] {(k & 1023) - 512, (k >> 20 & 1023) - 512, (k >> 10 & 1023) - 512, e.getValue()});
            }
         }
         // a HashMap's order is fixed for the same keys, but sort anyway so the random numbers are spent the same way
         out.sort((p, q) -> p[1] != q[1] ? Integer.compare(p[1], q[1]) : p[0] != q[0] ? Integer.compare(p[0], q[0]) : Integer.compare(p[2], q[2]));
         return out;
      }

      /** Leaves hanging from the rim of the crown. */
      void droop(double chance, int longest) {
         for (int[] p : this.leaves()) {
            boolean rim = this.empty(p[0] + 1, p[1], p[2]) || this.empty(p[0] - 1, p[1], p[2]) || this.empty(p[0], p[1], p[2] + 1) || this.empty(p[0], p[1], p[2] - 1);
            if (rim && this.empty(p[0], p[1] - 1, p[2]) && this.r() < chance) {
               int n = 1 + this.rnd.nextInt(longest);
               for (int i = 1; i <= n && this.empty(p[0], p[1] - i, p[2]); i++) {
                  this.soft(p[0], p[1] - i, p[2], p[3]);
               }
            }
         }
      }

      /** Snow lying on the leaves, of uneven depth. */
      void snow(double chance) {
         for (int[] p : this.leaves()) {
            if (this.empty(p[0], p[1] + 1, p[2]) && this.r() < chance) {
               this.soft(p[0], p[1] + 1, p[2], Mat.of(Mat.SNOW_LAYERS, 1 + (this.r() < 0.35 ? 1 + this.rnd.nextInt(2) : 0)));
            }
         }
      }

      /** Vines hanging beside the rim of the crown. */
      void vines(double chance, int longest) {
         int[][] sides = {{1, 0, Mat.WEST}, {-1, 0, Mat.EAST}, {0, 1, Mat.NORTH}, {0, -1, Mat.SOUTH}};
         for (int[] p : this.leaves()) {
            int[] side = sides[this.rnd.nextInt(4)];
            int x = p[0] + side[0], z = p[2] + side[1];
            if (this.r() < chance && this.empty(x, p[1], z) && this.empty(x, p[1] - 1, z)) {
               int n = 2 + this.rnd.nextInt(longest);
               for (int i = 0; i < n && this.empty(x, p[1] - i, z); i++) {
                  this.soft(x, p[1] - i, z, Mat.of(Mat.VINES, side[2]));
               }
            }
         }
      }

      /** Joins every fence post to the wood and posts beside it. */
      void joinFences() {
         int[][] sides = {{0, -1, Mat.NORTH}, {1, 0, Mat.EAST}, {0, 1, Mat.SOUTH}, {-1, 0, Mat.WEST}};
         for (Map.Entry<Integer, Integer> e : this.vox.entrySet()) {
            if (Mat.kind(e.getValue()) != Mat.FENCE) {
               continue;
            }
            int k = e.getKey(), x = (k & 1023) - 512, z = (k >> 10 & 1023) - 512, y = (k >> 20 & 1023) - 512, mask = 0;
            for (int[] side : sides) {
               int other = this.at(x + side[0], y, z + side[1]);
               if (other != Mat.AIR && (Mat.kind(other) == Mat.FENCE || Mat.kind(other) == Mat.PILLAR)) {
                  mask |= side[2];
               }
            }
            e.setValue(Mat.of(Mat.id(e.getValue()), mask));
         }
      }
   }

   // ---- broadleaf trees ----

   /**
    * A trunk that leans and wanders a little, flares at the foot and sends out roots; limbs that leave it at
    * different heights, bend upwards at an elbow and may fork; a cluster of leaves on every limb end and one on
    * the trunk's tip.
    *
    * @param h trunk height; r0 its radius at the foot; lean blocks sideways per block of height
    * @param start where up the trunk the first limb leaves it (0 to 1); pitch how steeply limbs rise (radians)
    * @param flat a cluster's height as a share of its width
    */
   private static Shape broadleaf(Random rnd, int h, double r0, double lean, int limbs, double start, double limbLen, double pitch, double clusterR, double flat,
         int wood, int leaf, int leaf2, double mix, int roots, double droop, boolean vines) {
      B b = new B(rnd);
      double la = b.r() * Math.PI * 2, wa = b.r() * Math.PI * 2, wp = b.r() * Math.PI * 2;
      double[] tx = new double[h + 1], tz = new double[h + 1], tr = new double[h + 1];
      for (int y = 0; y <= h; y++) {
         double t = y / (double) h;
         double off = lean * h * t * t, wob = Math.min(1.2, h / 12.0) * 0.8 * Math.sin(t * Math.PI * 1.6 + wp);
         tx[y] = Math.cos(la) * off + Math.cos(wa) * wob;
         tz[y] = Math.sin(la) * off + Math.sin(wa) * wob;
         tr[y] = Math.max(0.5, r0 * (1 - 0.6 * t));
      }
      double x0 = tx[0], z0 = tz[0];
      for (int y = 0; y <= h; y++) {
         tx[y] -= x0;
         tz[y] -= z0;
         b.disc(tx[y], y, tz[y], tr[y] + (r0 >= 0.8 && y < 2 ? 0.7 - 0.35 * y : 0), wood);
      }
      for (int y = -1; y >= -4; y--) {
         b.disc(0, y, 0, Math.max(0.5, r0), wood); // the trunk carries on down where the ground falls away
      }
      // roots: more of them, and longer, away from the lean
      for (int k = 0; k < roots; k++) {
         double a = la + Math.PI + (k - (roots - 1) / 2.0) * (Math.PI * 1.7 / Math.max(1, roots)) + (b.r() - 0.5) * 0.4;
         double len = r0 * 1.6 + 1.5 + b.r() * (1.5 + r0), bend = (b.r() - 0.5) * 0.5;
         int high = r0 >= 2 ? 3 : r0 >= 1.2 ? 2 : 1;
         for (double d = Math.max(0.5, r0 - 0.5); d <= r0 + len; d += 0.5) {
            double aa = a + bend * (d - r0) / len;
            int x = (int) Math.round(Math.cos(aa) * d), z = (int) Math.round(Math.sin(aa) * d);
            int y = (int) Math.floor(high - (d - r0 + 0.5) * (high + 1.5) / len);
            b.hard(x, y, z, wood);
            b.hard(x, y - 1, z, wood);
         }
      }
      // limbs
      List<double[]> tips = new ArrayList<>();
      double a0 = b.r() * Math.PI * 2;
      for (int i = 0; i < limbs; i++) {
         double f = limbs == 1 ? 0.5 : i / (double) (limbs - 1);
         int ys = Math.max(2, Math.min(h - 1, (int) Math.round(h * (start + (0.93 - start) * f + (b.r() - 0.5) * 0.08))));
         double az = a0 + i * 2.39996 + (b.r() - 0.5) * 0.5;
         double len = limbLen * (1.15 - 0.5 * f) * (0.82 + 0.36 * b.r());
         double p1 = pitch * (0.5 + 0.5 * f), p2 = Math.min(1.35, pitch * 1.7 + 0.5 * f);
         double ex = tx[ys] + Math.cos(az) * len * 0.55 * Math.cos(p1), ey = ys + len * 0.55 * Math.sin(p1), ez = tz[ys] + Math.sin(az) * len * 0.55 * Math.cos(p1);
         double az2 = az + (b.r() - 0.5) * 0.8;
         double fx = ex + Math.cos(az2) * len * 0.45 * Math.cos(p2), fy = ey + len * 0.45 * Math.sin(p2), fz = ez + Math.sin(az2) * len * 0.45 * Math.cos(p2);
         double rr = Math.max(0.5, tr[ys] * 0.6);
         b.limb(tx[ys], ys, tz[ys], ex, ey, ez, rr, Math.max(0.5, rr * 0.6), wood);
         b.limb(ex, ey, ez, fx, fy, fz, Math.max(0.5, rr * 0.6), 0.5, wood);
         tips.add(new double[] {fx, fy, fz, 1});
         if (len > 5) {
            double az3 = az + (b.r() < 0.5 ? 0.95 : -0.95), l3 = len * (0.38 + 0.2 * b.r());
            double gx = ex + Math.cos(az3) * l3 * Math.cos(p2 * 0.8), gy = ey + l3 * Math.sin(p2 * 0.8), gz = ez + Math.sin(az3) * l3 * Math.cos(p2 * 0.8);
            b.limb(ex, ey, ez, gx, gy, gz, 0.5, 0.5, wood);
            tips.add(new double[] {gx, gy, gz, 0.85});
         }
         if (len > 8.5) {
            // a long limb carries a cluster part-way too
            tips.add(new double[] {(tx[ys] + ex) / 2, (ys + ey) / 2 + 1, (tz[ys] + ez) / 2, 0.7});
         }
      }
      tips.add(new double[] {tx[h], h, tz[h], 1.1});
      for (double[] tip : tips) {
         double r = clusterR * tip[3] * (0.85 + 0.3 * b.r());
         b.cluster(tip[0], tip[1] + r * flat * 0.3, tip[2], r, Math.max(1.2, r * flat), leaf, leaf2, mix);
      }
      if (droop > 0) {
         b.droop(droop, vines ? 2 : 1);
      }
      if (vines) {
         b.vines(0.1, r0 > 2 ? 9 : 5);
      }
      return new Shape(b, false);
   }

   /** Slender white trunk, short steep limbs, a tall narrow crown of small clusters stepping round the trunk. */
   private static Shape aspen(Random rnd, int h, double clusterR) {
      B b = new B(rnd);
      double la = b.r() * Math.PI * 2, lean = 0.02 + 0.05 * b.r(), wp = b.r() * 6;
      double[] tx = new double[h + 1], tz = new double[h + 1];
      for (int y = 0; y <= h; y++) {
         double t = y / (double) h, off = lean * h * t * t + 0.5 * Math.sin(t * 4 + wp) * Math.min(1, h / 12.0);
         tx[y] = Math.cos(la) * off;
         tz[y] = Math.sin(la) * off;
      }
      double x0 = tx[0], z0 = tz[0];
      for (int y = -3; y <= h; y++) {
         int yy = Math.max(0, y);
         b.hard((int) Math.round(tx[yy] - x0), y, (int) Math.round(tz[yy] - z0), Mat.BIRCH_WOOD);
      }
      int first = (int) Math.round(h * (0.42 + 0.1 * b.r()));
      double az = b.r() * 6;
      for (int y = first; y <= h; y += 2) {
         double f = (y - first) / (double) Math.max(1, h - first);
         double r = clusterR * (0.75 + 0.45 * Math.sin(Math.PI * Math.min(1, f + 0.25)));
         az += 2.2 + b.r() * 0.6;
         double off = 0.9 + 0.5 * b.r();
         double cx = tx[y] - x0 + Math.cos(az) * off, cz = tz[y] - z0 + Math.sin(az) * off;
         b.limb(tx[y] - x0, y - 1, tz[y] - z0, cx, y, cz, 0.5, 0.5, Mat.BIRCH_WOOD);
         b.cluster(cx, y + 0.4, cz, r, r * 0.85, Mat.OAK_LEAVES, Mat.ACACIA_LEAVES, 0.3);
      }
      b.cluster(tx[h] - x0, h + 1, tz[h] - z0, clusterR * 0.75, clusterR * 0.9, Mat.OAK_LEAVES, Mat.ACACIA_LEAVES, 0.3);
      return new Shape(b, false);
   }

   /** Short thick leaning trunk, limbs that arch out and down, long curtains of leaves. */
   private static Shape willow(Random rnd, int h, int wood, int leaf, int leaf2) {
      B b = new B(rnd);
      double la = b.r() * Math.PI * 2;
      for (int y = -3; y <= h; y++) {
         double t = Math.max(0, y) / (double) h;
         b.disc(Math.cos(la) * 2.2 * t * t, y, Math.sin(la) * 2.2 * t * t, Math.max(0.5, 1.3 * (1 - 0.5 * t)) + (y < 2 && y >= 0 ? 0.5 : 0), wood);
      }
      double tx = Math.cos(la) * 2.2, tz = Math.sin(la) * 2.2, a0 = b.r() * 6;
      int limbs = 5 + rnd.nextInt(2);
      for (int i = 0; i < limbs; i++) {
         double az = a0 + i * Math.PI * 2 / limbs + (b.r() - 0.5) * 0.5, len = 4 + b.r() * 2.5;
         int ys = h - 2 + rnd.nextInt(3);
         double mx = tx + Math.cos(az) * len * 0.55, my = ys + 2.2 + b.r(), mz = tz + Math.sin(az) * len * 0.55;
         double ex = tx + Math.cos(az) * len, ey = my - 0.5 - b.r(), ez = tz + Math.sin(az) * len;
         b.limb(tx, ys, tz, mx, my, mz, 0.7, 0.5, wood);
         b.limb(mx, my, mz, ex, ey, ez, 0.5, 0.5, wood);
         b.cluster(mx, my + 0.6, mz, 2.6, 1.5, leaf, leaf2, 0.3);
         b.cluster(ex, ey + 0.5, ez, 2.3, 1.3, leaf, leaf2, 0.3);
      }
      b.cluster(tx, h + 2.2, tz, 3.2, 1.8, leaf, leaf2, 0.3);
      b.droop(0.75, 5);
      return new Shape(b, false);
   }

   private static Shape bush(Random rnd, double r, int wood, int leaf, int leaf2) {
      B b = new B(rnd);
      b.hard(0, 0, 0, wood);
      b.cluster(0, 0.4, 0, r, Math.max(1.0, r * 0.8), leaf, leaf2, 0.3);
      if (r > 1.6) {
         double a = b.r() * 6;
         b.cluster(Math.cos(a) * r * 0.8, 0.2, Math.sin(a) * r * 0.8, r * 0.7, 1.0, leaf, leaf2, 0.3);
      }
      // nothing hangs under a bush: it sits on the ground
      b.vox.keySet().removeIf(k -> (k >> 20 & 1023) - 512 < 0);
      return new Shape(b, false);
   }

   private static Shape bamboo(Random rnd, int h) {
      B b = new B(rnd);
      int stems = 4 + rnd.nextInt(4);
      for (int i = 0; i < stems; i++) {
         int x = rnd.nextInt(5) - 2, z = rnd.nextInt(5) - 2, top = h - 2 + rnd.nextInt(5);
         for (int y = 0; y < top; y++) {
            b.soft(x, y, z, Mat.BAMBOO);
         }
         b.soft(x, top, z, Mat.JUNGLE_LEAVES);
         if (top > 4 && b.r() < 0.6) {
            b.soft(x + (rnd.nextBoolean() ? 1 : -1), top - 1, z, Mat.JUNGLE_LEAVES);
         }
      }
      return new Shape(b, false);
   }

   // ---- conifers ----

   /**
    * A straight trunk and tiers of branches: each tier is widest at its foot, star-shaped so separate boughs
    * show, and the tiers shrink to a single-leaf spire. Gaps between tiers let the trunk show.
    *
    * @param bare blocks of bare trunk at the foot; maxR the lowest tier's radius; power the outline (1 a cone,
    *             less is fuller); step blocks from tier to tier; snow the share of the top leaves carrying snow
    */
   private static Shape conifer(Random rnd, int h, int bare, double maxR, double power, int step, double r0, int wood, int leaf, double snow) {
      B b = new B(rnd);
      double la = b.r() * 6, lean = b.r() * 0.03;
      for (int y = -3; y <= h - 2; y++) {
         double t = Math.max(0, y) / (double) h;
         b.disc(Math.cos(la) * lean * h * t * t, y, Math.sin(la) * lean * h * t * t, y < 0 ? r0 : r0 * (1 - t) + 0.3 + (r0 > 1 && y < 2 ? 0.5 : 0), wood);
      }
      // an old tree keeps dead stubs on its bare trunk
      if (bare >= 5) {
         for (int y = 3; y < bare; y += 2) {
            if (b.r() < 0.6) {
               double a = b.r() * 6;
               b.hard((int) Math.round(Math.cos(a) * (r0 + 0.8)), y, (int) Math.round(Math.sin(a) * (r0 + 0.8)), wood);
            }
         }
      }
      double phase = b.r() * 6;
      int lobes = 4 + rnd.nextInt(3);
      for (int y = bare; y <= h + 1; y++) {
         double t = (y - bare) / (double) (h + 1 - bare);
         double cx = Math.cos(la) * lean * h * t * t, cz = Math.sin(la) * lean * h * t * t;
         double env = maxR * Math.pow(1 - t, power) + 0.35;
         int k = (y - bare) % step;
         if (k == 0) {
            phase += 0.9 + b.r();
         }
         double r = k == 0 ? env : k == 1 ? env * 0.62 : env * 0.28;
         if (y >= h) {
            b.soft((int) Math.round(cx), y, (int) Math.round(cz), leaf);
            continue;
         }
         if (r < 0.75) {
            continue; // bare trunk between tiers
         }
         int n = (int) Math.ceil(r);
         for (int dx = -n; dx <= n; dx++) {
            for (int dz = -n; dz <= n; dz++) {
               double d = Math.sqrt(dx * dx + dz * dz);
               double rim = r * (0.74 + 0.26 * Math.cos(lobes * Math.atan2(dz, dx) + phase));
               if (d <= Math.max(1.0, rim) && (d < rim - 1 || b.r() > 0.14)) {
                  b.soft((int) Math.round(cx) + dx, y, (int) Math.round(cz) + dz, leaf);
                  // the boughs' tips hang
                  if (k == 0 && d > r * 0.75 && d > 1.5 && b.r() < 0.45) {
                     b.soft((int) Math.round(cx) + dx, y - 1, (int) Math.round(cz) + dz, leaf);
                  }
               }
            }
         }
      }
      if (snow == 0 && leaf != Mat.OAK_LEAVES) { // never the larches: they are the mountains', and those are locked
         // without snow to hide it, the upper trunk is sheathed in needles right up to the tip (2026-12-23)
         for (int y = bare + (h - bare) / 3; y < h; y++) {
            double t = (y - bare) / (double) (h + 1 - bare);
            int cx = (int) Math.round(Math.cos(la) * lean * h * t * t), cz = (int) Math.round(Math.sin(la) * lean * h * t * t);
            b.soft(cx, y, cz, leaf);
            if (y < h - 1) {
               b.soft(cx + 1, y, cz, leaf);
               b.soft(cx - 1, y, cz, leaf);
               b.soft(cx, y, cz + 1, leaf);
               b.soft(cx, y, cz - 1, leaf);
            }
         }
      }
      if (snow > 0) {
         b.snow(snow);
      }
      return new Shape(b, false);
   }

   /**
    * A sentinel pine, the tallest tree of the woods round the castle: a straight dark trunk on spreading roots, bare
    * for half its height but for dead stubs, then whorls of long boughs that each carry a flat pad of needles, the
    * pads widest a third of the way up the crown and shrinking to a pointed top. Sky shows between the pads.
    */
   private static Shape pine(Random rnd, int h, double r0) {
      B b = new B(rnd);
      int wood = Mat.SPRUCE_WOOD, leaf = Mat.SPRUCE_LEAVES;
      double la = b.r() * Math.PI * 2, wa = b.r() * Math.PI * 2, wp = b.r() * 6, lean = 0.01 + 0.02 * b.r();
      double[] tx = new double[h + 1], tz = new double[h + 1], tr = new double[h + 1];
      for (int y = 0; y <= h; y++) {
         double t = y / (double) h, off = lean * h * t * t, wob = 0.7 * Math.sin(t * Math.PI * 1.3 + wp);
         tx[y] = Math.cos(la) * off + Math.cos(wa) * wob;
         tz[y] = Math.sin(la) * off + Math.sin(wa) * wob;
         tr[y] = Math.max(0.5, r0 * (1 - 0.72 * t));
      }
      double x0 = tx[0], z0 = tz[0];
      for (int y = 0; y <= h; y++) {
         tx[y] -= x0;
         tz[y] -= z0;
         b.disc(tx[y], y, tz[y], tr[y] + (y < 3 ? 0.9 - 0.3 * y : 0), wood);
      }
      for (int y = -1; y >= -4; y--) {
         b.disc(0, y, 0, r0, wood);
      }
      int roots = 5;
      for (int k = 0; k < roots; k++) {
         double a = k * Math.PI * 2 / roots + (b.r() - 0.5) * 0.6, len = r0 + 2 + b.r() * 2;
         for (double d = r0 - 0.5; d <= r0 + len; d += 0.5) {
            int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d);
            int y = (int) Math.floor(2 - (d - r0 + 0.5) * 3.5 / len);
            b.hard(x, y, z, wood);
            b.hard(x, y - 1, z, wood);
         }
      }
      int first = (int) Math.round(h * (0.46 + 0.1 * b.r()));
      // the bare trunk keeps the stubs of the boughs it has shed, the highest still with a tuft
      for (int y = Math.max(5, h / 5); y < first - 2; y += 3 + rnd.nextInt(3)) {
         double a = b.r() * Math.PI * 2, len = 1.6 + b.r() * 1.8;
         double ex = tx[y] + Math.cos(a) * (tr[y] + len), ez = tz[y] + Math.sin(a) * (tr[y] + len);
         b.limb(tx[y], y, tz[y], ex, y + 0.6, ez, 0.5, 0.5, wood);
         if (y > first - 9 && b.r() < 0.6) {
            b.cluster(ex, y + 1.2, ez, 1.7, 1.0, leaf, leaf, 0);
         }
      }
      double az = b.r() * 6, longest = 3.2 + h * 0.15;
      for (int y = first; y <= h - 2; y += 3) {
         double f = (y - first) / (double) (h - first);
         double len = longest * (0.55 + 0.45 * Math.sin(Math.PI * Math.min(1, f * 1.15 + 0.2))) * (1 - 0.6 * f);
         int n = f < 0.75 ? 3 + rnd.nextInt(2) : 2;
         az += 1.1 + b.r();
         for (int i = 0; i < n; i++) {
            double a = az + i * Math.PI * 2 / n + (b.r() - 0.5) * 0.6, l = len * (0.78 + 0.44 * b.r()), rise = l * (0.08 + 0.3 * f);
            double ex = tx[y] + Math.cos(a) * l, ey = y + rise, ez = tz[y] + Math.sin(a) * l;
            b.limb(tx[y], y, tz[y], ex, ey, ez, Math.max(0.5, tr[y] * 0.5), 0.5, wood);
            double pad = 1.9 + 0.2 * l;
            b.cluster(ex, ey + 0.7, ez, pad, 1.3, leaf, leaf, 0);
            if (l > 4.5) {
               b.cluster((tx[y] + ex) / 2, y + rise / 2 + 0.9, (tz[y] + ez) / 2, pad * 0.8, 1.1, leaf, leaf, 0);
            }
         }
      }
      b.cluster(tx[h], h - 0.5, tz[h], 2.3, 2.2, leaf, leaf, 0);
      b.soft((int) Math.round(tx[h]), h + 2, (int) Math.round(tz[h]), leaf);
      b.soft((int) Math.round(tx[h]), h + 3, (int) Math.round(tz[h]), leaf);
      b.droop(0.2, 1);
      return new Shape(b, false);
   }

   /**
    * A weeping spruce: a tall straight trunk whose boughs bow outwards and down like wet sleeves, each trailing a curtain
    * of needles from its spine. The whorls stand apart, so dark gaps and bare trunk show between them, and the lowest
    * hang nearly to the ground on a young tree, high above it on an old one.
    */
   private static Shape weeping(Random rnd, int h, double r0, double longest) {
      B b = new B(rnd);
      int wood = Mat.SPRUCE_WOOD, leaf = Mat.SPRUCE_LEAVES;
      double la = b.r() * Math.PI * 2, lean = 0.02 * b.r();
      for (int y = -4; y <= h - 2; y++) {
         double t = Math.max(0, y) / (double) h, off = lean * h * t * t;
         b.disc(Math.cos(la) * off, y, Math.sin(la) * off, Math.max(0.5, r0 * (1 - 0.75 * t)) + (y >= 0 && y < 3 && r0 > 0.8 ? 0.6 - 0.2 * y : 0), wood);
      }
      if (r0 > 1.2) {
         for (int k = 0; k < 6; k++) {
            double a = k * Math.PI / 3 + (b.r() - 0.5) * 0.6, len = 2.4 + b.r() * 2.4;
            for (double d = r0 - 0.5; d <= r0 + len; d += 0.5) {
               int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d), y = (int) Math.floor(2.4 - (d - r0 + 0.5) * 3.6 / len);
               b.hard(x, y, z, wood);
               b.hard(x, y - 1, z, wood);
            }
         }
      }
      int first = (int) Math.round(h * (r0 > 1.2 ? 0.3 : 0.2));
      double az = b.r() * 6;
      for (int y = first; y < h - 1; y += y < h * 0.62 ? (r0 > 1.2 ? 4 : 3) : 2) {
         double f = (y - first) / (double) (h - first), t = y / (double) h, off = lean * h * t * t, cx = Math.cos(la) * off, cz = Math.sin(la) * off;
         double len = longest * (1 - 0.8 * Math.pow(f, 0.85)) * (f < 0.12 ? 0.8 : 1);
         int n = len > 3.4 ? 5 : 4;
         az += 0.65 + 0.5 * b.r();
         for (int i = 0; i < n; i++) {
            double a = az + i * Math.PI * 2 / n + (b.r() - 0.5) * 0.5, l = len * (0.75 + 0.4 * b.r()), px = -Math.sin(a), pz = Math.cos(a);
            for (double d = 0.5; d <= l; d += 0.5) {
               // out and a little up, then bowing down
               double k = d / l, yy = y + 1.1 * Math.sin(k * Math.PI * 0.75) - 0.6 * l * k * k;
               int x = (int) Math.round(cx + Math.cos(a) * d), z = (int) Math.round(cz + Math.sin(a) * d), iy = (int) Math.round(yy);
               if (k < 0.55 && l > 2.6) {
                  b.hard(x, iy, z, wood);
                  b.soft(x, iy + 1, z, leaf);
               } else {
                  b.soft(x, iy, z, leaf);
               }
               double wide = (1 - Math.abs(k - 0.55)) * 1.25;
               for (int side = -1; side <= 1; side += 2) {
                  int sx = (int) Math.round(cx + Math.cos(a) * d + px * side * wide), sz = (int) Math.round(cz + Math.sin(a) * d + pz * side * wide);
                  b.soft(sx, iy, sz, leaf);
                  if (b.r() < 0.4) {
                     b.soft(sx, iy - 1, sz, leaf);
                  }
               }
               // the curtain, longest past the middle of the bough
               if (k > 0.5 && b.r() < 0.8) {
                  int hang = 1 + (int) (b.r() * (l > 3 ? 3.2 : 1.8));
                  for (int j = 1; j <= hang; j++) {
                     b.soft(x, iy - j, z, leaf);
                  }
               }
            }
         }
         for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
               if (Math.abs(dx) + Math.abs(dz) == 1 && f > 0.6) {
                  b.soft((int) Math.round(cx) + dx, y + 1, (int) Math.round(cz) + dz, leaf);
               }
            }
         }
      }
      double off = lean * h;
      int tx = (int) Math.round(Math.cos(la) * off), tz = (int) Math.round(Math.sin(la) * off);
      for (int y = h - 4; y <= h + 2; y++) {
         b.soft(tx, y, tz, leaf);
         if (y < h) {
            b.soft(tx + 1, y, tz, leaf);
            b.soft(tx - 1, y, tz, leaf);
            b.soft(tx, y, tz + 1, leaf);
            b.soft(tx, y, tz - 1, leaf);
         }
      }
      return new Shape(b, false);
   }

   /** A pine bent by the wind on its ledge: a trunk that leans out, turns back on itself, and holds a few flat dark pads. */
   private static Shape bent(Random rnd, int h, double r0) {
      B b = new B(rnd);
      int wood = Mat.SPRUCE_WOOD, leaf = Mat.SPRUCE_LEAVES;
      double a = b.r() * Math.PI * 2, out = h * (0.35 + 0.2 * b.r());
      double[] tx = new double[h + 1], tz = new double[h + 1];
      for (int y = 0; y <= h; y++) {
         double t = y / (double) h, d = out * Math.sin(t * Math.PI * 0.62), side = 0.16 * h * Math.sin(t * Math.PI * 1.7);
         tx[y] = Math.cos(a) * d - Math.sin(a) * side;
         tz[y] = Math.sin(a) * d + Math.cos(a) * side;
         if (y > 0) {
            b.limb(tx[y - 1], y - 1, tz[y - 1], tx[y], y, tz[y], Math.max(0.5, r0 * (1 - 0.5 * t)), Math.max(0.5, r0 * (1 - 0.5 * t)), wood);
         }
      }
      for (int y = -1; y >= -4; y--) {
         b.disc(0, y, 0, Math.max(0.5, r0), wood);
      }
      int pads = h > 6 ? 4 : 2;
      for (int i = 0; i < pads; i++) {
         int y = Math.min(h, (int) Math.round(h * (0.5 + 0.42 * i / Math.max(1, pads - 1))));
         double az = a + i * 2.4 + b.r() * 0.6, l = (0.22 * h + 1) * (1.1 - 0.12 * i);
         double ex = tx[y] + Math.cos(az) * l, ez = tz[y] + Math.sin(az) * l;
         b.limb(tx[y], y, tz[y], ex, y + 0.6, ez, 0.5, 0.5, wood);
         b.cluster(ex, y + 1, ez, 1.5 + 0.11 * h, 1.1, leaf, leaf, 0);
      }
      b.cluster(tx[h], h + 0.8, tz[h], 1.7 + 0.12 * h, 1.3, leaf, leaf, 0);
      return new Shape(b, false);
   }

   /**
    * An avenue cypress: one dark flame of foliage on a hidden trunk, narrow at the foot, widest a third of the way
    * up and drawn out to a point, its surface twisting so light and shadow run up it.
    */
   private static Shape spire(Random rnd, int h, double maxR) {
      B b = new B(rnd);
      for (int y = -3; y <= h - 6; y++) {
         b.hard(0, y, 0, Mat.SPRUCE_WOOD);
      }
      double phase = b.r() * 6, twist = 0.5 + 0.4 * b.r();
      int lobes = 3 + rnd.nextInt(2);
      for (int y = 1; y <= h; y++) {
         double t = (y - 1) / (double) (h - 1);
         // never thinner than hides the trunk, until the tip
         double r = Math.max(y >= 2 && y <= h - 5 ? 1.5 : y > h - 5 && y <= h - 3 ? 1.0 : 0.6, maxR * Math.pow(Math.sin(Math.PI * Math.pow(t, 0.6)), 0.75));
         if (y >= h - 1) {
            b.soft(0, y, 0, Mat.SPRUCE_LEAVES);
            continue;
         }
         int n = (int) Math.ceil(r);
         for (int dx = -n; dx <= n; dx++) {
            for (int dz = -n; dz <= n; dz++) {
               double d = Math.sqrt(dx * dx + dz * dz);
               double rim = r * (0.8 + 0.2 * Math.cos(lobes * Math.atan2(dz, dx) + phase + y * twist));
               if (d <= Math.max(1.0, rim) && (d < 1.2 || d < rim - 0.8 || b.r() > 0.12)) {
                  b.soft(dx, y, dz, Mat.SPRUCE_LEAVES);
               }
            }
         }
      }
      return new Shape(b, false);
   }

   /** Wind-bent scrub at the tree line: a low mound trailing to one side. */
   private static Shape scrub(Random rnd, double r, int wood, int leaf, double snow) {
      B b = new B(rnd);
      double a = b.r() * 6;
      b.hard(0, 0, 0, wood);
      b.hard((int) Math.round(Math.cos(a)), 1, (int) Math.round(Math.sin(a)), wood);
      b.cluster(Math.cos(a) * 0.8, 0.8, Math.sin(a) * 0.8, r, 1.1, leaf, leaf, 0);
      b.cluster(Math.cos(a) * (r + 0.6), 0.3, Math.sin(a) * (r + 0.6), r * 0.75, 0.9, leaf, leaf, 0);
      b.vox.keySet().removeIf(k -> (k >> 20 & 1023) - 512 < 0);
      b.snow(snow);
      return new Shape(b, false);
   }

   // ---- dead trees ----

   /**
    * A leafless tree: a crooked trunk, bare limbs that turn upwards and fork, twigs of fence at the ends. `broken`
    * snaps the top off.
    */
   private static Shape dead(Random rnd, int h, double r0, int limbs, double limbLen, int wood, int twig, boolean broken, double snow) {
      B b = new B(rnd);
      double la = b.r() * Math.PI * 2, wa = b.r() * 6, wp = b.r() * 6, lean = 0.04 + 0.1 * b.r();
      double[] tx = new double[h + 1], tz = new double[h + 1], tr = new double[h + 1];
      for (int y = 0; y <= h; y++) {
         double t = y / (double) h;
         double off = lean * h * t * t, wob = Math.min(1.3, h / 9.0) * Math.sin(t * Math.PI * 2 + wp);
         tx[y] = Math.cos(la) * off + Math.cos(wa) * wob;
         tz[y] = Math.sin(la) * off + Math.sin(wa) * wob;
         tr[y] = Math.max(0.5, r0 * (1 - 0.55 * t));
      }
      double x0 = tx[0], z0 = tz[0];
      for (int y = 0; y <= h; y++) {
         tx[y] -= x0;
         tz[y] -= z0;
         b.disc(tx[y], y, tz[y], tr[y] + (r0 >= 0.8 && y < 2 ? 0.6 - 0.3 * y : 0), wood);
      }
      for (int y = -1; y >= -4; y--) {
         b.disc(0, y, 0, Math.max(0.5, r0), wood);
      }
      if (r0 >= 0.8) {
         int roots = r0 > 1.2 ? 4 : 2;
         for (int k = 0; k < roots; k++) {
            double a = b.r() * 6, len = r0 + 1.5 + b.r() * 2;
            for (double d = r0; d <= r0 + len; d += 0.5) {
               int y = (int) Math.floor(1 - (d - r0 + 0.5) * 2.5 / len);
               b.hard((int) Math.round(Math.cos(a) * d), y, (int) Math.round(Math.sin(a) * d), wood);
               b.hard((int) Math.round(Math.cos(a) * d), y - 1, (int) Math.round(Math.sin(a) * d), wood);
            }
         }
      }
      int tx1 = (int) Math.round(tx[h]), tz1 = (int) Math.round(tz[h]);
      if (broken) {
         // a splintered top: the trunk ends unevenly
         if (r0 >= 0.8) {
            b.hard(tx1 + 1, h + 1, tz1, wood);
            b.soft(tx1, h + 1, tz1, twig);
         } else {
            b.soft(tx1, h + 1, tz1, twig);
         }
      } else {
         b.soft(tx1, h + 1, tz1, twig);
         if (h > 6) {
            b.soft(tx1, h + 2, tz1, twig);
         }
      }
      double a0 = b.r() * 6;
      for (int i = 0; i < limbs; i++) {
         double f = limbs == 1 ? 0.6 : i / (double) (limbs - 1);
         int ys = Math.max(2, Math.min(h, (int) Math.round(h * (0.4 + 0.55 * f + (b.r() - 0.5) * 0.1))));
         double az = a0 + i * 2.39996 + (b.r() - 0.5) * 0.7, len = limbLen * (1.1 - 0.4 * f) * (0.75 + 0.5 * b.r());
         double p1 = 0.15 + 0.3 * b.r(), p2 = 0.9 + 0.4 * b.r();
         double ex = tx[ys] + Math.cos(az) * len * 0.6 * Math.cos(p1), ey = ys + len * 0.6 * Math.sin(p1), ez = tz[ys] + Math.sin(az) * len * 0.6 * Math.cos(p1);
         double az2 = az + (b.r() - 0.5) * 1.2;
         double fx = ex + Math.cos(az2) * len * 0.5 * Math.cos(p2), fy = ey + len * 0.5 * Math.sin(p2), fz = ez + Math.sin(az2) * len * 0.5 * Math.cos(p2);
         double rr = Math.max(0.5, tr[ys] * 0.55);
         b.limb(tx[ys], ys, tz[ys], ex, ey, ez, rr, 0.5, wood);
         if (!broken || b.r() < 0.4) {
            b.limb(ex, ey, ez, fx, fy, fz, 0.5, 0.5, wood);
            twigs(b, fx, fy, fz, az2, twig, len > 3 ? 2 : 1);
            if (len > 3.2) {
               double az3 = az - (az2 - az) + (b.r() < 0.5 ? 0.9 : -0.9), l3 = len * 0.4;
               double gx = ex + Math.cos(az3) * l3 * 0.8, gy = ey + l3 * 0.7, gz = ez + Math.sin(az3) * l3 * 0.8;
               b.limb(ex, ey, ez, gx, gy, gz, 0.5, 0.5, wood);
               twigs(b, gx, gy, gz, az3, twig, 1);
            }
         }
      }
      b.joinFences();
      if (snow > 0) {
         for (Map.Entry<Integer, Integer> e : new ArrayList<>(b.vox.entrySet())) {
            int k = e.getKey(), x = (k & 1023) - 512, z = (k >> 10 & 1023) - 512, y = (k >> 20 & 1023) - 512;
            if (y > 1 && Mat.kind(e.getValue()) == Mat.PILLAR && b.empty(x, y + 1, z) && b.r() < snow) {
               b.soft(x, y + 1, z, Mat.of(Mat.SNOW_LAYERS, 1 + rnd.nextInt(2)));
            }
         }
      }
      return new Shape(b, false);
   }

   /** Thin dead twigs at a limb's end: a post or two upwards and one outwards. */
   private static void twigs(B b, double x, double y, double z, double az, int twig, int n) {
      int ix = (int) Math.round(x), iy = (int) Math.round(y), iz = (int) Math.round(z);
      for (int i = 1; i <= n; i++) {
         b.soft(ix, iy + i, iz, twig);
      }
      int ox = Math.abs(Math.cos(az)) > Math.abs(Math.sin(az)) ? (Math.cos(az) > 0 ? 1 : -1) : 0, oz = ox != 0 ? 0 : Math.sin(az) > 0 ? 1 : -1;
      if (b.r() < 0.7) {
         b.soft(ix + ox, iy, iz + oz, twig);
         if (b.r() < 0.5) {
            b.soft(ix + ox, iy + 1, iz + oz, twig);
         }
      }
   }

   // ---- fallen wood ----

   /** A trunk lying along x: ring ends showing, a stub of a branch, moss and mushrooms on old ones. */
   private static Shape fallen(Random rnd, int len, int log, int wood, boolean mossy) {
      B b = new B(rnd);
      int gap = len > 6 && rnd.nextBoolean() ? 2 + rnd.nextInt(len - 4) : -1; // broken in two
      for (int i = 0; i < len; i++) {
         if (i == gap) {
            continue;
         }
         int z = gap >= 0 && i > gap ? 1 : 0;
         b.hard(i - len / 2, 0, z, Mat.of(log, Mat.AXIS_X));
         if (mossy && b.r() < 0.45) {
            b.soft(i - len / 2, 1, z, Mat.MOSS_CARPET);
         } else if (mossy && b.r() < 0.12) {
            b.soft(i - len / 2, 1, z, b.r() < 0.6 ? Mat.BROWN_MUSHROOM : Mat.RED_MUSHROOM);
         }
      }
      // the stub of a bough, and the root plate on a big one
      int at = rnd.nextInt(Math.max(1, len - 2)) + 1 - len / 2;
      if (at + len / 2 != gap) {
         b.hard(at, 1, 0, wood);
         if (len > 6 && b.r() < 0.5) {
            b.hard(at, 0, -1, Mat.of(log, Mat.AXIS_Z));
         }
      }
      if (len >= 8) {
         b.hard(-len / 2 - 1, 0, 0, wood);
         b.hard(-len / 2 - 1, 1, 0, wood);
         b.hard(-len / 2 - 1, 0, 1, wood);
         b.hard(-len / 2 - 1, 0, -1, wood);
      }
      if (mossy && b.r() < 0.7) {
         b.soft(rnd.nextInt(len) - len / 2, 0, -1, Mat.BROWN_MUSHROOM);
      }
      return new Shape(b, true);
   }

   /** A giant that fell long ago: a trunk three thick, moss over its back, fern and mushrooms along it, its root plate standing at one end. */
   private static Shape giantLog(Random rnd, int len, int log, int wood) {
      B b = new B(rnd);
      int from = -len / 2, broken = from + len * 2 / 3;
      for (int i = from; i < from + len; i++) {
         if (i == broken) {
            continue;
         }
         boolean thin = i > broken;
         for (int z = -1; z <= 1; z++) {
            for (int y = 0; y <= (thin ? 1 : 2); y++) {
               if ((thin ? z == 1 || y == 1 && z == -1 : z != 0 && y == 2) || !thin && z == 0 && y == 1 && (i == broken - 1 || i == broken - 2)) {
                  continue;
               }
               b.hard(i, y, z, Mat.of(log, Mat.AXIS_X));
            }
         }
         int top = thin ? 2 : 3;
         double u = b.r();
         b.soft(i, top, 0, u < 0.62 ? Mat.MOSS_CARPET : u < 0.7 ? Mat.BROWN_MUSHROOM : Mat.AIR);
         if (!thin && b.r() < 0.5) {
            b.soft(i, 2, b.r() < 0.5 ? 1 : -1, Mat.MOSS_CARPET);
         }
      }
      b.vox.values().removeIf(m -> m == Mat.AIR);
      for (int k = 0; k < 9; k++) {
         double a = k * Math.PI * 2 / 9 + b.r() * 0.4, l = 1.6 + b.r() * 1.7;
         for (double d = 0; d <= l; d += 0.5) {
            int y = (int) Math.round(1 + Math.sin(a) * d);
            if (y >= 0) {
               b.hard(from - 1, y, (int) Math.round(Math.cos(a) * d), wood);
            }
         }
      }
      return new Shape(b, true);
   }

   /** What is left of an ancient tree: a hollow ring of trunk, splintered to different heights, open on one side, moss inside. */
   private static Shape hollow(Random rnd, int h, double r0, int wood) {
      B b = new B(rnd);
      double open = b.r() * Math.PI * 2, wave = b.r() * 6;
      int n = (int) Math.ceil(r0) + 1;
      for (int x = -n; x <= n; x++) {
         for (int z = -n; z <= n; z++) {
            double d = Math.sqrt(x * x + z * z), a = Math.atan2(z, x), gap = Math.abs(Math.atan2(Math.sin(a - open), Math.cos(a - open)));
            if (d > r0 + 0.35) {
               continue;
            }
            for (int y = -4; y < 0; y++) {
               b.hard(x, y, z, wood);
            }
            if (d < r0 - 0.75) {
               b.soft(x, 0, z, b.r() < 0.5 ? Mat.MOSS_CARPET : b.r() < 0.5 ? Mat.BROWN_MUSHROOM : Mat.FERN);
               continue;
            }
            int top = gap < 0.55 ? 0 : (int) Math.round(h * (0.62 + 0.38 * Math.sin(a * 2 + wave)) + b.r() * 1.4);
            for (int y = 0; y < top; y++) {
               b.hard(x, y, z, wood);
            }
            if (top > 0 && b.r() < 0.4) {
               b.soft(x, top, z, Mat.MOSS_CARPET);
            }
         }
      }
      for (int k = 0; k < 5; k++) {
         double a = open + 0.9 + k * 1.1, l = 1.8 + b.r() * 1.6;
         for (double d = r0; d <= r0 + l; d += 0.5) {
            int x = (int) Math.round(Math.cos(a) * d), z = (int) Math.round(Math.sin(a) * d), y = (int) Math.floor(1.6 - (d - r0) * 2.6 / l);
            b.hard(x, y, z, wood);
            b.hard(x, y - 1, z, wood);
         }
      }
      return new Shape(b, false);
   }

   private static Shape stump(Random rnd, int h, int log, int wood, boolean mossy) {
      B b = new B(rnd);
      for (int y = -2; y < h; y++) {
         b.hard(0, y, 0, y == h - 1 ? log : wood);
      }
      int roots = 2 + rnd.nextInt(2);
      double a = b.r() * 6;
      for (int k = 0; k < roots; k++) {
         a += 1.6 + b.r();
         int x = (int) Math.round(Math.cos(a)), z = (int) Math.round(Math.sin(a));
         b.hard(x, 0, z, wood);
         b.hard(x, -1, z, wood);
      }
      if (mossy && b.r() < 0.6) {
         b.soft(0, h, 0, b.r() < 0.6 ? Mat.MOSS_CARPET : Mat.BROWN_MUSHROOM);
      }
      return new Shape(b, false);
   }

   // ---- rock ----

   private static double lump(double x, double y, double z, int salt) {
      return Terrain.noise(x + salt * 17.3, z - salt * 9.1, salt) * 0.6 + Terrain.noise(y * 1.3 + salt, x + z, salt + 5) * 0.4;
   }

   /**
    * A boulder: a lumpy ellipsoid sunk a third into the ground, its stone in veins, the lighter kind on top.
    * `a` and `c` are the half widths, `up` the half height.
    */
   private static Shape boulder(Random rnd, double a, double up, double c) {
      B b = new B(rnd);
      int salt = rnd.nextInt(1000);
      double turn = b.r() * Math.PI, cos = Math.cos(turn), sin = Math.sin(turn), cy = up * 0.3 - 0.2;
      int n = (int) Math.ceil(Math.max(a, c)) + 1, top = (int) Math.ceil(up * 1.4) + 1;
      for (int x = -n; x <= n; x++) {
         for (int z = -n; z <= n; z++) {
            for (int y = -top; y <= top; y++) {
               double u = x * cos + z * sin, v = -x * sin + z * cos, w = y - cy;
               double d = u * u / (a * a) + v * v / (c * c) + w * w / (up * up);
               if (d <= 1 + 0.38 * lump(x / 2.2, y / 2.2, z / 2.2, salt)) {
                  double vein = lump(x / 3.1, y / 1.7, z / 3.1, salt + 40);
                  b.hard(x, y, z, vein > 0.28 ? Mat.ROCK_B : vein < -0.3 && w > 0 ? Mat.ROCK_C : Mat.ROCK_A);
               }
            }
         }
      }
      cover(b, 0.55);
      return new Shape(b, false);
   }

   /** A crag standing out of the ground: several leaning lumps of rock stacked into ledges. */
   /**
    * A ring of rough standing stones round a low slab: no two alike, the tall ones thick at the foot, one or two
    * broken short and one fallen outward. Every stone follows the ground it stands on.
    */
   private static Shape stoneRing(Random rnd, int radius, int count) {
      B b = new B(rnd);
      double turn = b.r() * Math.PI * 2;
      int fallen = rnd.nextInt(count);
      for (int i = 0; i < count; i++) {
         double a = turn + i * 2 * Math.PI / count + (b.r() - 0.5) * 0.2;
         int x = (int) Math.round(Math.cos(a) * radius), z = (int) Math.round(Math.sin(a) * radius);
         boolean alongX = Math.abs(Math.cos(a)) > Math.abs(Math.sin(a));
         // the broad face looks at the middle
         int sx = alongX ? 0 : 1, sz = alongX ? 1 : 0;
         if (i == fallen) {
            int ox = alongX ? (int) Math.signum(Math.cos(a)) : 0, oz = alongX ? 0 : (int) Math.signum(Math.sin(a));
            for (int k = 0; k < 5; k++) {
               b.hard(x + ox * k, 0, z + oz * k, k == 0 ? Mat.ROCK_B : Mat.ROCK_A);
               if (k < 4) {
                  b.hard(x + ox * k + sx, 0, z + oz * k + sz, k % 2 == 0 ? Mat.ROCK_B : Mat.ROCK_A);
               }
            }
            continue;
         }
         int h = b.r() < 0.2 ? 2 : 4 + rnd.nextInt(4);
         int ix = alongX ? -(int) Math.signum(Math.cos(a)) : 0, iz = alongX ? 0 : -(int) Math.signum(Math.sin(a));
         for (int y = 0; y < h; y++) {
            int mat = y == 0 || y == 1 && b.r() < 0.5 ? Mat.ROCK_B : b.r() < 0.18 ? Mat.ROCK_C : Mat.ROCK_A;
            b.hard(x, y, z, mat);
            if (y < Math.max(1, h * 0.75)) {
               b.hard(x + sx, y, z + sz, mat);
            }
            if (h >= 6 && y < h * 0.4) {
               b.hard(x + ix, y, z + iz, mat);
               b.hard(x + ix + sx, y, z + iz + sz, mat);
            }
         }
      }
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = 0; dz <= 1; dz++) {
            b.hard(dx, 0, dz, dx == 0 ? Mat.ROCK_A : Mat.ROCK_B);
         }
      }
      cover(b, 0.3);
      return new Shape(b, true);
   }

   private static Shape outcrop(Random rnd, int radius, int h) {
      B b = new B(rnd);
      int salt = rnd.nextInt(1000);
      double a = b.r() * 6;
      int lumps = 3 + rnd.nextInt(3);
      for (int i = 0; i < lumps; i++) {
         double f = i / (double) (lumps - 1), ox = Math.cos(a) * radius * 0.5 * (f - 0.4), oz = Math.sin(a) * radius * 0.5 * (f - 0.4);
         double hh = h * (0.35 + 0.65 * Math.sin(Math.PI * (0.25 + 0.6 * f))), rr = radius * (0.45 + 0.25 * b.r());
         for (int y = -3; y <= (int) hh; y++) {
            double t = Math.max(0, y) / hh, r = rr * (1 - 0.55 * t * t) + 0.4;
            // each lump leans the same way, like tilted beds of rock
            double lx = ox + Math.cos(a) * y * 0.22, lz = oz + Math.sin(a) * y * 0.22;
            int m = (int) Math.ceil(r) + 1;
            for (int dx = -m; dx <= m; dx++) {
               for (int dz = -m; dz <= m; dz++) {
                  int x = (int) Math.round(lx) + dx, z = (int) Math.round(lz) + dz;
                  double d = Math.sqrt((x - lx) * (x - lx) + (z - lz) * (z - lz));
                  if (d <= r + 0.9 * lump(x / 2.5, y / 3.0, z / 2.5, salt)) {
                     double vein = lump(x / 4.0, y / 1.5, z / 4.0, salt + 40);
                     b.hard(x, y, z, vein > 0.3 ? Mat.ROCK_B : vein < -0.34 ? Mat.ROCK_C : Mat.ROCK_A);
                  }
               }
            }
         }
      }
      cover(b, 0.6);
      return new Shape(b, false);
   }

   /** Thin cover (moss, snow or ash, as the region decides) on the rock's upward faces. */
   private static void cover(B b, double chance) {
      for (Map.Entry<Integer, Integer> e : new ArrayList<>(b.vox.entrySet())) {
         int k = e.getKey(), x = (k & 1023) - 512, z = (k >> 10 & 1023) - 512, y = (k >> 20 & 1023) - 512;
         if (y >= 0 && b.empty(x, y + 1, z) && Terrain.noise(x / 2.6 + 31, z / 2.6 - 7, 97) < chance * 2 - 1) {
            b.soft(x, y + 1, z, Mat.COVER);
         }
      }
   }

   /** A cluster of leaning spikes, the tallest in the middle. */
   private static Shape shards(Random rnd, int h, int count, int mat, int core) {
      B b = new B(rnd);
      for (int i = 0; i < count; i++) {
         double a = b.r() * 6, off = i == 0 ? 0 : 1.2 + b.r() * 2.2, hh = i == 0 ? h : h * (0.35 + 0.4 * b.r());
         double bx = Math.cos(a) * off, bz = Math.sin(a) * off, lean = 0.1 + 0.25 * b.r(), r0 = 0.6 + hh * 0.13;
         for (int y = -2; y <= (int) hh; y++) {
            double t = Math.max(0, y) / hh, r = r0 * (1 - t) + 0.2;
            double cx = bx + Math.cos(a) * lean * y, cz = bz + Math.sin(a) * lean * y;
            int m = (int) Math.ceil(r);
            for (int dx = -m; dx <= m; dx++) {
               for (int dz = -m; dz <= m; dz++) {
                  int x = (int) Math.round(cx) + dx, z = (int) Math.round(cz) + dz;
                  if ((x - cx) * (x - cx) + (z - cz) * (z - cz) <= r * r + 0.25) {
                     b.hard(x, y, z, (x - cx) * (x - cx) + (z - cz) * (z - cz) < r * r * 0.2 && r > 1 ? core : mat);
                  }
               }
            }
         }
      }
      return new Shape(b, false);
   }

   /** Columnar basalt: a tight cluster of upright columns of stepped heights, tallest in the middle. */
   private static Shape columns(Random rnd, double radius, double h) {
      B b = new B(rnd);
      int n = (int) Math.ceil(radius);
      double ox = b.r() - 0.5, oz = b.r() - 0.5;
      for (int x = -n; x <= n; x++) {
         for (int z = -n; z <= n; z++) {
            double d = Math.sqrt((x - ox) * (x - ox) + (z - oz) * (z - oz)) / radius;
            if (d > 1 + 0.2 * (b.r() - 0.5)) {
               continue;
            }
            int top = (int) Math.round(h * (1 - d * d) * (0.6 + 0.4 * b.r()) + b.r() * 1.5);
            for (int y = -3; y < top; y++) {
               b.hard(x, y, z, b.r() < 0.1 ? Mat.BLACKSTONE : Mat.BASALT);
            }
         }
      }
      return new Shape(b, false);
   }
}
