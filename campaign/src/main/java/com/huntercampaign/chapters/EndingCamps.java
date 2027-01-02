package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The tents of the three camps the story rests in: inside the mist (pass-edge), at the foot of the hills (pass-foot) and in the
 * mouth of the pass (pass-mouth). Hollow Crown builds them of stairs and slabs; when a hunter of this story comes near, those
 * are taken away and thin cloth is hung in their place, as on the ash road ({@link EndingTents}). Only blocks that are still
 * exactly as Hollow Crown built them are touched: what a player has changed stays. Beds, barrels, candles and the poles of the
 * garrison's banners stay too.
 */
final class EndingCamps {
   private enum Kind { RIDGE, TENT, PAVILION, SHEET, SHED }

   /** As in Hollow Crown's plan of the camp: the middle, whether the ridge runs along u, whether the door is at its high end, how long. */
   private record Tent(String camp, Kind kind, int u, int v, boolean along, boolean high, int length, int dye) {
   }

   private static final List<Tent> TENTS = List.of(
      new Tent("pass-edge", Kind.RIDGE, -12, 1, false, true, 7, 13), new Tent("pass-edge", Kind.RIDGE, 13, -5, true, false, 7, 12),
      new Tent("pass-edge", Kind.SHEET, 1, 10, true, true, 3, 12),
      new Tent("pass-foot", Kind.TENT, -10, -7, true, true, 5, 12), new Tent("pass-foot", Kind.TENT, -10, 2, true, true, 5, 13),
      new Tent("pass-foot", Kind.TENT, 12, 8, true, false, 5, 11), new Tent("pass-foot", Kind.SHED, 12, 0, true, true, 5, 12),
      new Tent("pass-mouth", Kind.TENT, -9, 3, true, true, 0, 10), new Tent("pass-mouth", Kind.TENT, 9, 3, true, false, 0, 11),
      new Tent("pass-mouth", Kind.TENT, -8, -6, true, true, 0, 12), new Tent("pass-mouth", Kind.TENT, 8, -6, true, false, 0, 10),
      new Tent("pass-mouth", Kind.PAVILION, 0, -10, true, true, 9, 0));
   /** What a tent of stairs and slabs is made of. */
   private static final Set<Block> CLOTH = Set.of(Blocks.SMOOTH_SANDSTONE, Blocks.SMOOTH_SANDSTONE_STAIRS, Blocks.SMOOTH_SANDSTONE_SLAB, Blocks.SANDSTONE, Blocks.SANDSTONE_STAIRS, Blocks.SANDSTONE_SLAB,
      Blocks.POLISHED_ANDESITE, Blocks.POLISHED_ANDESITE_STAIRS, Blocks.POLISHED_ANDESITE_SLAB, Blocks.MUD_BRICK_STAIRS, Blocks.MUD_BRICK_SLAB, Blocks.DARK_OAK_STAIRS, Blocks.DARK_OAK_SLAB, Blocks.SPRUCE_STAIRS,
      Blocks.SPRUCE_SLAB, Blocks.SPRUCE_PLANKS, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, Blocks.STRIPPED_SPRUCE_LOG, Blocks.STRIPPED_DARK_OAK_LOG, Blocks.DARK_OAK_LOG, Blocks.SPRUCE_LOG,
      Blocks.LIGHT_GRAY_WOOL, Blocks.GRAY_WOOL, Blocks.WHITE_WOOL, Blocks.ANDESITE_STAIRS, Blocks.ANDESITE_SLAB, Blocks.STONE_STAIRS, Blocks.STONE_SLAB, Blocks.CHISELED_RED_SANDSTONE, Blocks.SMOOTH_RED_SANDSTONE,
      Blocks.SMOOTH_RED_SANDSTONE_STAIRS, Blocks.SMOOTH_RED_SANDSTONE_SLAB, Blocks.RED_SANDSTONE_STAIRS, Blocks.RED_SANDSTONE_SLAB, Blocks.COBWEB);
   private static final int QUIET = 2 | 16;

   /** Hollow Crown's plan of one camp, asked for once. */
   private static final class Camp {
      final Object builder;
      final Map<?, ?> blocks;
      final int x, z;

      Camp(Object builder, Map<?, ?> blocks, int x, int z) {
         this.builder = builder;
         this.blocks = blocks;
         this.x = x;
         this.z = z;
      }

      BlockPos at(int u, int dy, int v) {
         return EndingBridge.call("com.hollowcrown.CampBuild$Builder", "at", this.builder, new Class<?>[] {int.class, int.class, int.class}, u, dy, v) instanceof BlockPos p ? p : null;
      }

      BlockState planned(BlockPos p) {
         return this.blocks.get(p.asLong()) instanceof BlockState state ? state : Blocks.AIR.defaultBlockState();
      }
   }

   private static final Map<String, Camp> CAMPS = new HashMap<>();

   private EndingCamps() {
   }

   private static Camp camp(String name) {
      return CAMPS.computeIfAbsent(name, key -> {
         try {
            for (Object one : (List<?>)EndingBridge.field("com.hollowcrown.Camps", "ALL", null)) {
               Class<?> type = one.getClass();
               if (!EndingBridge.call(type.getName(), "name", one, new Class<?>[0]).equals(name)) {
                  continue;
               }
               Object builder = EndingBridge.call("com.hollowcrown.OuterCamp", "of", null, new Class<?>[] {type}, one);
               if (builder == null) {
                  Constructor<?> made = Class.forName("com.hollowcrown.CampBuild$Builder").getDeclaredConstructor(type);
                  made.setAccessible(true);
                  builder = made.newInstance(one);
               }
               Object plan = EndingBridge.call("com.hollowcrown.CampBuild", "plan", null, new Class<?>[] {type}, one);
               Object blocks = EndingBridge.call("com.hollowcrown.CampBuild$Plan", "blocks", plan, new Class<?>[0]);
               return new Camp(builder, (Map<?, ?>)blocks, (int)EndingBridge.call(type.getName(), "x", one, new Class<?>[0]), (int)EndingBridge.call(type.getName(), "z", one, new Class<?>[0]));
            }
         } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            Campaign.LOG.warn("[campaign ending] the plan of {} cannot be read, its tents stay as they are: {}", name, e.toString());
         }
         return new Camp(null, Map.of(), 0, 0);
      });
   }

   /** Once a second: one tent at a time. */
   static void tick(ServerPlayer hunter) {
      if (EndingSpots.field != null || !EndingBridge.crown() || !hunter.level().dimension().equals(Level.OVERWORLD)) {
         return;
      }
      for (int i = 0; i < TENTS.size(); i++) {
         Tent t = TENTS.get(i);
         int[] place = EndingBridge.place(t.camp);
         if (place == null || Math.hypot(hunter.getX() - place[0], hunter.getZ() - place[1]) > 220.0) {
            continue;
         }
         Camp camp = camp(t.camp);
         if (camp.builder != null && !camp.blocks.isEmpty() && pitch(hunter.serverLevel(), camp, t, i)) {
            return;
         }
      }
   }

   /** How far the tent's floor lies over the camp's own, and from there on whether it still stands as Hollow Crown built it. */
   private static boolean pitch(ServerLevel level, Camp camp, Tent t, int number) {
      // a block only this tent has there: the ridge at its door, or the roof's outer edge
      int[] sign = switch (t.kind) {
         case RIDGE -> new int[] {t.along ? t.u + 3 : t.u, 3, t.along ? t.v : t.v + 3};
         case TENT -> new int[] {t.u + 2, 2, t.v};
         case PAVILION -> new int[] {t.u, 5, t.v};
         case SHEET -> new int[] {t.u, 4, t.v};
         case SHED -> new int[] {t.u + 2, 4, t.v};
      };
      int lift = 99;
      for (int up : new int[] {0, 1, -1, 2, -2, 3, -3, 4, -4, 5, -5, 6, -6}) {
         BlockState is = camp.planned(camp.at(sign[0], sign[1] + up, sign[2]));
         boolean good = switch (t.kind) {
            case RIDGE, TENT -> is.hasProperty(RotatedPillarBlock.AXIS) && is.getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y || t.length == 0 && is.is(Blocks.SMOOTH_SANDSTONE) || t.length == 0 && is.is(Blocks.SANDSTONE);
            case PAVILION -> !is.isAir();
            case SHEET, SHED -> is.getBlock() instanceof net.minecraft.world.level.block.SlabBlock;
         };
         if (good) {
            lift = up;
            break;
         }
      }
      BlockPos mark = lift == 99 ? null : camp.at(sign[0], sign[1] + lift, sign[2]);
      if (mark == null || !EndingTents.awake(level, mark) || !level.getBlockState(mark).equals(camp.planned(mark))) {
         return false; // not there, not loaded, or done
      }
      BlockPos zero = camp.at(t.u, lift + 1, t.v);
      Direction u = way(camp.at(t.u + 1, lift + 1, t.v), zero), v = way(camp.at(t.u, lift + 1, t.v + 1), zero);
      int length = t.length != 0 ? t.length : camp.planned(camp.at(t.u + 3, 2 + lift, t.v)).hasProperty(RotatedPillarBlock.AXIS) ? 7 : 5;
      int half = length / 2;
      Chapter4Cloth c = new Chapter4Cloth();
      switch (t.kind) {
         case RIDGE, TENT -> {
            boolean big = t.kind == Kind.RIDGE;
            int wide = big ? 3 : 2, out = big ? 1 : 0;
            for (int l = -half - out; l <= half + out; l++) {
               for (int w = -wide; w <= wide; w++) {
                  clear(level, camp, t.along ? t.u + l : t.u + w, t.along ? t.v + w : t.v + l, lift, big ? 4 : 5);
               }
            }
            for (int l = -half; !big && l <= half; l += 2 * half) { // the stumps its ropes were tied to
               clear(level, camp, t.along ? t.u + l : t.u - 3, t.along ? t.v - 3 : t.v + l, lift, 1);
               clear(level, camp, t.along ? t.u + l : t.u + 3, t.along ? t.v + 3 : t.v + l, lift, 1);
            }
            Direction ridge = t.along ? u : v, door = t.high ? ridge : ridge.getOpposite();
            EndingTents.Frame f = new EndingTents.Frame(level, zero, door, t.along ? v : u).sized(big ? 1.08 : 0.92, big ? 1.08 : 0.94, big ? 1.08 : (half + 0.4) / 3.3);
            EndingTents.standing(c, f, t.dye);
            for (double end : new double[] {-3.3, 3.35}) {
               c.pole(f.out(0.0, -0.15, end), f.at(0.0, EndingTents.TOP + 0.35, end), 0.15, Blocks.STRIPPED_SPRUCE_LOG);
            }
            EndingTents.things(c, f, number, 4.1, false);
         }
         case PAVILION -> {
            for (int l = -4; l <= 4; l++) {
               for (int w = -3; w <= 5; w++) {
                  if (w <= 3 || Math.abs(l) <= 2) {
                     clear(level, camp, t.u + l, t.v + w, lift, 7);
                  }
               }
            }
            pavilion(c, new EndingTents.Frame(level, zero, u, v));
         }
         case SHEET -> {
            for (int a = 0; a < 3; a++) {
               for (int b = 0; b < 3; b++) {
                  clear(level, camp, t.u + a, t.v + b, lift, 4);
               }
            }
            EndingTents.Frame f = new EndingTents.Frame(level, zero, v, u);
            c.cloth(new Vec3[] {f.at(-0.5, 3.95, -0.6), f.at(1.0, 3.55, -0.6), f.at(2.5, 2.95, -0.6), f.at(2.6, 2.5, -0.6)}, f.way(0.0, 0.0, 3.2), 6, 0.14, Blocks.SMOOTH_SANDSTONE, Blocks.BROWN_WOOL, Blocks.SMOOTH_SANDSTONE, Blocks.LIGHT_GRAY_WOOL);
            for (double b : new double[] {-0.45, 2.45}) {
               c.pole(f.out(2.45, -0.1, b), f.at(2.45, 3.05, b), 0.12, Blocks.STRIPPED_SPRUCE_LOG);
            }
         }
         case SHED -> {
            for (int a = -1; a <= 2; a++) {
               for (int b = -2; b <= 2; b++) {
                  clear(level, camp, t.u + a, t.v + b, lift, 5);
               }
            }
            EndingTents.Frame f = new EndingTents.Frame(level, zero, v, u);
            c.cloth(new Vec3[] {f.at(2.45, 3.75, -2.5), f.at(1.2, 3.2, -2.5), f.at(-0.3, 2.45, -2.5), f.at(-0.45, 2.0, -2.5)}, f.way(0.0, 0.0, 5.0), 9, 0.2, Blocks.SMOOTH_SANDSTONE, Blocks.LIGHT_GRAY_WOOL, Blocks.SMOOTH_SANDSTONE, Blocks.RED_TERRACOTTA);
            for (double b : new double[] {-2.35, 2.35}) {
               c.pole(f.out(2.4, -0.1, b), f.at(2.4, 3.9, b), 0.13, Blocks.STRIPPED_SPRUCE_LOG);
               c.pole(f.out(-0.25, -0.1, b), f.at(-0.25, 2.6, b), 0.13, Blocks.STRIPPED_SPRUCE_LOG);
               c.stay(f.at(-0.25, 2.5, b), f.out(-1.5, 0.02, b * 1.2));
            }
         }
      }
      Chapter4Cloth.write(level, zero, c, "camp" + number, new AABB(zero).inflate(10.0, 8.0, 10.0));
      return true;
   }

   private static Direction way(BlockPos to, BlockPos from) {
      BlockPos by = to.subtract(from);
      return Direction.fromDelta(by.getX(), 0, by.getZ());
   }

   /** Takes one column of a tent away, as far as it is still as it was built. */
   private static void clear(ServerLevel level, Camp camp, int u, int v, int lift, int high) {
      for (int dy = high; dy >= 1; dy--) {
         BlockPos p = camp.at(u, dy + lift, v);
         BlockState is = level.getBlockState(p), was = camp.planned(p);
         // a fence's arms follow its neighbours, so only its kind counts
         if (!is.isAir() && (is.equals(was) && CLOTH.contains(is.getBlock()) || is.getBlock() instanceof FenceBlock && is.is(was.getBlock()))) {
            level.setBlock(p, Blocks.AIR.defaultBlockState(), QUIET);
         }
      }
   }

   /** The captain's: nine long and seven wide, walls to stand up in, a striped roof with a scalloped hem, and a sail over the door. */
   private static void pavilion(Chapter4Cloth c, EndingTents.Frame f) {
      Block dark = Blocks.GREEN_TERRACOTTA, pale = Blocks.SMOOTH_SANDSTONE, edge = Blocks.YELLOW_TERRACOTTA;
      double end = 4.35, wall = 3.2, eave = 3.75, top = 6.1, low = 3.05;
      int stripes = 10;
      double one = 2.0 * end / stripes;
      for (int s = -1; s <= 1; s += 2) {
         c.cloth(new Vec3[] {f.at(0.0, top, -end), f.at(s * 1.2, 4.95, -end), f.at(s * 2.5, 3.85, -end), f.at(s * eave, low, -end)}, f.way(0.0, 0.0, 2.0 * end), stripes, 0.1, dark, pale);
         for (int k = 0; k < stripes; k++) { // the hem, in tongues
            double v = -end + one * k;
            c.sheet(f.at(s * eave, low, v), f.way(0.0, 0.0, one), f.way(0.0, -0.3, 0.0), k % 2 == 0 ? pale : dark);
            c.sheet(f.at(s * eave, low - 0.3, v + one * 0.22), f.way(0.0, 0.0, one * 0.56), f.way(0.0, -0.22, 0.0), edge);
            boolean door = s > 0 && k >= 3 && k <= 6;
            if (!door) {
               c.sheet(f.at(s * wall, 3.35, v), f.way(0.0, 0.0, one), f.way(s * 0.12, -3.3 + 0.05 * (k % 3), 0.0), k % 4 == 1 ? Blocks.WHITE_WOOL : pale);
            }
         }
         // the gable
         c.pole(f.at(0.0, 0.0, s * (end - 0.1)), f.at(0.0, top + 0.75, s * (end - 0.1)), 0.16, Blocks.STRIPPED_DARK_OAK_LOG);
         c.sheet(f.at(0.0, top + 0.7, s * (end - 0.1)), f.way(0.0, -0.1, -1.1), f.way(0.0, -0.42, 0.0), edge);
         for (int i = 0; i < 10; i++) {
            double u = -wall + 0.64 * i, mid = Math.abs(u + 0.32), high = mid < 1.2 ? top - mid * 0.958 : mid < 2.5 ? 4.95 - (mid - 1.2) * 0.846 : 3.85 - (mid - 2.5) * 0.64;
            c.sheet(f.at(u, high, s * (end - 0.15)), f.way(0.64, 0.0, 0.0), f.way(0.0, -high + 0.05, s * 0.06), i == 4 || i == 5 ? dark : pale);
         }
         for (double v : new double[] {-end + 0.1, -1.4, 1.4, end - 0.1}) {
            c.pole(f.at(s * (wall - 0.05), -0.1, v), f.at(s * (wall - 0.05), 3.5, v), 0.13, Blocks.STRIPPED_DARK_OAK_LOG);
         }
         // the door's two halves, tied back
         c.sheet(f.at(wall + 0.05, 3.3, s * 1.72), f.way(0.0, 0.0, -s * 0.75), f.way(0.05, -1.9, s * 0.42), dark);
         c.sheet(f.at(wall + 0.07, 1.42, s * 2.1), f.way(0.0, 0.0, -s * 0.42), f.way(0.0, -1.3, 0.0), dark);
         c.pole(f.out(5.9, -0.1, s * 2.3), f.at(5.9, 2.95, s * 2.3), 0.13, Blocks.STRIPPED_DARK_OAK_LOG);
      }
      c.pole(f.at(0.0, top - 0.06, -end - 0.15), f.at(0.0, top - 0.06, end + 0.15), 0.15, Blocks.STRIPPED_DARK_OAK_LOG);
      c.cloth(new Vec3[] {f.at(eave - 0.3, 3.15, -2.4), f.at(5.0, 3.05, -2.4), f.at(6.0, 2.8, -2.4), f.at(6.05, 2.42, -2.4)}, f.way(0.0, 0.0, 4.8), 7, 0.13, pale, dark);
      c.hung(f.at(0.6, top - 0.1, 0.0), 1.9, Blocks.LANTERN.defaultBlockState(), 0.95, 0.4);
   }
}
