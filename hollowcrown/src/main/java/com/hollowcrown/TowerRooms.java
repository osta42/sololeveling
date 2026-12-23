package com.hollowcrown;

import static com.hollowcrown.GroundsKit.*;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * The nine rooms at the top of the winding stairs, each under its own spire: relic shrine, still room, armoury and
 * map room on the keep's turrets; observatory and rookery behind it; the herb loft in the south-west tower; a signal
 * post and an engine loft over the gate.
 *
 * Such a room is a fan of three fifths of a circle round the stair's newel. It is drawn from the point its loot chest
 * stands at (the shell puts it there): the stair comes up at -108 degrees, the open stairwell lies past +108.
 */
final class TowerRooms {
   private static final BlockState OAK = Citadel.DARK_PLANKS, SPRUCE = Citadel.PLANKS, TIMBER = of(Blocks.STRIPPED_DARK_OAK_LOG), SLATE = Citadel.POLISHED, CAP = Citadel.CARVED, RAIL = of(Blocks.DARK_OAK_FENCE);
   private static final BlockState HUNG = Citadel.HANGING, CHAIN = Citadel.CHAIN, LAMP = Citadel.LANTERN, LIGHT = candle(Blocks.CANDLE, 3), CRATE = barrel(Direction.UP), BOOKS = of(Blocks.BOOKSHELF), COPPER = of(Blocks.WAXED_CUT_COPPER);
   private static final BlockState SPEAR = of(Blocks.LIGHTNING_ROD), TABLE = slabTop(Blocks.DARK_OAK_SLAB);

   /** A room: what stands round its wall, one letter a block from the stair head to the stairwell (the middle letter is the chest's), and what the letters mean. */
   private record Loft(String round, Plan key) {
   }

   private static Loft loft(String round, Object... pairs) {
      Plan key = new Plan(round);
      for (int i = 0; i < pairs.length; i += 2) {
         key.put((Character) pairs[i], (BlockState[]) pairs[i + 1]);
      }
      return new Loft(round, key);
   }

   private static BlockState[] s(BlockState... stack) {
      return stack;
   }

   private static final Loft[] LOFTS = new Loft[Citadel.TOWERS.length];

   static {
      BlockState niche = of(Blocks.CHISELED_TUFF), tuff = of(Blocks.POLISHED_TUFF);
      LOFTS[0] = loft("..PnPsPCc_cCPsPnP.", 'P', pile(6, tuff), 'n', s(SLATE, skull(0), null, tuff, tuff, tuff), 's', s(SLATE, of(Blocks.DECORATED_POT), null, tuff, tuff, tuff),
            'C', s(niche, stub(Blocks.WHITE_CANDLE, 4)), 'c', s(slab(Blocks.POLISHED_TUFF_SLAB), null));
      LOFTS[1] = loft("..tbtq.h_h.qtBtk.", 't', s(TABLE), 'b', s(TABLE, of(Blocks.BREWING_STAND)), 'B', s(OAK, of(Blocks.POTTED_RED_MUSHROOM)), 'q', s(of(Blocks.CAULDRON)),
            'h', s(CRATE), 'k', s(BOOKS, BOOKS, OAK));
      LOFTS[2] = loft("..RSRF.a_a.WSWRR.", 'R', s(SPEAR, SPEAR, SPEAR), 'S', s(of(Blocks.SMITHING_TABLE)), 'F', s(of(Blocks.BLAST_FURNACE), of(Blocks.BRICKS), of(Blocks.BRICK_WALL), of(Blocks.BRICK_WALL), of(Blocks.BRICK_WALL)),
            'a', s(CRATE), 'W', s(OAK, OAK, of(Blocks.TARGET)));
      LOFTS[3] = loft("..BBtC.p_p.MMMBB.", 'B', s(BOOKS, barrel(S), BOOKS, OAK), 't', s(TABLE, LIGHT), 'C', s(of(Blocks.CARTOGRAPHY_TABLE)), 'p', s(of(Blocks.DECORATED_POT)),
            'M', s(OAK, of(Blocks.LIGHT_BLUE_TERRACOTTA), of(Blocks.GREEN_TERRACOTTA), OAK));
      LOFTS[8] = loft("..BBBTC..t.k_k.t..CTBBBB..", 'B', s(BOOKS, BOOKS, BOOKS, OAK), 'T', s(TIMBER, TIMBER, TIMBER, TIMBER), 'C', s(of(Blocks.CARTOGRAPHY_TABLE), LIGHT), 't', s(TABLE), 'k', s(CRATE));
      LOFTS[9] = loft("..hN.hh.kN_Nh.Nhh.w.", 'h', s(of(Blocks.HAY_BLOCK)), 'N', s(of(Blocks.HAY_BLOCK), slab(Blocks.SPRUCE_SLAB), null, SPRUCE), 'k', s(CRATE), 'w', s(of(Blocks.WATER_CAULDRON).setValue(BlockStateProperties.LEVEL_CAULDRON, 2)));
      BlockState bed = of(Blocks.ROOTED_DIRT), moss = Citadel.MOSS;
      LOFTS[10] = loft("..fafgf.tbt.ccs._.scc.tbt.fgfaf..", 'f', s(moss, of(Blocks.FERN)), 'a', s(moss, leaves(Blocks.FLOWERING_AZALEA_LEAVES)), 'g', s(bed, of(Blocks.HANGING_ROOTS)), 't', s(OAK, of(Blocks.POTTED_ALLIUM)),
            'b', s(OAK, of(Blocks.POTTED_CORNFLOWER)), 'c', s(of(Blocks.COMPOSTER)), 's', s(CRATE, LAMP));
      LOFTS[10].key.put('g', moss, of(Blocks.ALLIUM));
      LOFTS[17] = loft("..wwLC.bb.s_s.bb.CRR..", 'w', s(of(Blocks.OAK_LOG)), 'L', s(of(Blocks.OAK_LOG), of(Blocks.OAK_LOG)), 'C', s(of(Blocks.COAL_BLOCK)), 'b', s(slab(Blocks.SPRUCE_SLAB)), 's', s(CRATE), 'R', s(SPEAR, SPEAR));
      LOFTS[18] = loft("..RR.TFT.k_k.TT.kBRR..", 'R', s(SPEAR, SPEAR, SPEAR), 'T', s(of(Blocks.TARGET)), 'F', s(of(Blocks.FLETCHING_TABLE), LIGHT), 'k', s(CRATE), 'B', s(CRATE, CRATE));
   }

   /** One block of the room at the top of a winding stair: `hh` above its floor, `d` from the newel, `wall` where its wall begins. */
   static BlockState loft(int tower, int dx, int dz, double d, double wall, int hh, int pick) {
      Citadel.Tower t = Citadel.TOWERS[tower];
      double head = Math.atan2(t.tz() - t.z(), t.tx() - t.x()) + Math.PI * 2 * ((t.top() - 12) / (double) t.pitch()), chest = head + Math.PI * 0.6;
      Raw room = (px, pz, h) -> {
         double r = t.dist(t.x() + px, t.z() + pz);
         return r > wall ? SOLID : at(tower, px, pz, r, wall, h, chest);
      };
      return hh > 12 ? null : join(room, dx, dz, hh);
   }

   private static BlockState at(int tower, int dx, int dz, double d, double wall, int hh, double chest) {
      double turn = Math.atan2(dz, dx) - chest;
      double deg = Math.toDegrees(Math.atan2(Math.sin(turn), Math.cos(turn)));
      double p = Math.cos(chest) * dx + Math.sin(chest) * dz, q = -Math.sin(chest) * dx + Math.cos(chest) * dz; // p toward the chest, q round from the stair head
      Direction in = Math.abs(dx) > Math.abs(dz) ? (dx > 0 ? W : E) : dz > 0 ? N : S;
      if (hh == 12 && d <= wall - 1.3 && tower != 3) {
         // a tie beam from wall to wall over whatever hangs on a chain
         for (int i = (int) -wall; i <= wall; i++) {
            double far = Math.hypot(i, dz);
            BlockState under = far >= 1.3 && far < wall - 1.3 ? at(tower, i, dz, far, wall, 11, chest) : null;
            if (under != null && under.is(Blocks.CHAIN)) {
               return log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X);
            }
         }
      }
      if (hh > 12) {
         return null;
      }
      BlockState frame = frame(tower, dx, dz, d, wall, hh, deg, chest, in);
      if (frame != null) {
         return frame.isAir() ? null : frame;
      }
      if (hh >= 5) {
         return roof(tower, dx, dz, d, wall, hh, in, p, q);
      }
      if (d < 1.3) {
         return crown(tower, dx, dz, hh);
      }
      if (Math.abs(deg) > 108) {
         return null;
      }
      if (deg > 0 && Math.toRadians(108 - deg) * d < 1.05) {
         return hh == 1 ? RAIL : null; // along the open stairwell
      }
      boolean ring = d > wall - 1.3;
      if (ring) {
         String round = LOFTS[tower].round;
         int slot = (int) Math.floor((deg + 108) / 216 * round.length());
         BlockState state = LOFTS[tower].key.at(Math.min(slot, round.length() - 1), 0, hh);
         return state == null || state.isAir() ? null : turned(state, in);
      }
      return floor(tower, dx, dz, d, wall, hh, p, q, in);
   }

   /** True at the one column nearest a point `r` from the newel, `deg` round from the chest. */
   private static boolean near(int dx, int dz, double r, double deg, double chest) {
      double at = chest + Math.toRadians(deg);
      return dx == (int) Math.round(Math.cos(at) * r) && dz == (int) Math.round(Math.sin(at) * r);
   }

   /**
    * What holds the room up: four posts against its wall, each with a bracket and a lamp, a plate all the way round
    * five blocks up, and on the plate whatever the room stores out of reach. Air: kept empty.
    */
   private static BlockState frame(int tower, int dx, int dz, double d, double wall, int hh, double deg, double chest, Direction in) {
      BlockState beam = tower == 0 ? of(Blocks.POLISHED_TUFF) : tower == 17 ? of(Blocks.DEEPSLATE_TILES) : tower == 9 || tower == 18 || tower == 2 ? of(Blocks.STRIPPED_SPRUCE_LOG) : TIMBER;
      if (hh <= 5) {
         for (int post = -84; post <= 84; post += 56) {
            if (hh != 5 && near(dx, dz, wall - 0.7, post, chest)) {
               return tower == 0 && (hh == 1 || hh == 4) ? of(Blocks.CHISELED_TUFF) : beam;
            }
            if (hh >= 4 && near(dx, dz, wall - 1.8, post, chest)) {
               return hh == 5 ? beam : HUNG;
            }
         }
      }
      if (d <= wall - 1.3 || hh < 5 || hh > 8) {
         return null;
      }
      if (hh == 5) {
         return in.getAxis() == Direction.Axis.X ? along(beam, Direction.Axis.Z) : along(beam, Direction.Axis.X);
      }
      int slot = (int) Math.floor((deg + 180) / 360 * Math.PI * 2 * (wall - 0.7)), pick = hash(dx, 80 + hh, dz);
      return switch (tower) {
         case 0 -> hh == 6 ? (slot % 3 == 0 ? candle(Blocks.CANDLE, 3) : null) : null;
         case 1 -> hh == 6 ? (pick < 30 ? of(Blocks.GLASS) : pick < 45 ? barrel(in) : pick < 60 ? of(Blocks.GREEN_STAINED_GLASS) : pick < 75 ? of(Blocks.DECORATED_POT) : null) : null;
         case 2 -> hh <= 7 && slot % 4 < 2 ? of(slot % 8 < 4 ? Blocks.RED_WOOL : Blocks.BLACK_WOOL) : null;
         case 3 -> hh == 6 ? (pick < 70 ? BOOKS : barrel(in)) : null;
         case 8 -> hh <= 7 ? (slot % 5 == 0 ? TIMBER : pick < 85 ? BOOKS : VOID) : slot % 5 == 0 ? TIMBER : slabTop(Blocks.DARK_OAK_SLAB);
         case 9 -> hh <= 7 ? (slot % 3 == 0 ? SPRUCE : hh == 6 || pick < 60 ? face(Blocks.BEEHIVE, in) : of(Blocks.HAY_BLOCK)) : slabTop(Blocks.SPRUCE_SLAB);
         case 10 -> hh == 6 ? (pick < 25 ? of(Blocks.POTTED_FERN) : pick < 45 ? of(Blocks.POTTED_AZALEA) : pick < 60 ? leaves(Blocks.AZALEA_LEAVES) : pick < 72 ? CRATE : null) : null;
         case 17 -> hh <= 7 && slot % 3 != 2 ? of(new Block[] {Blocks.RED_WOOL, Blocks.WHITE_WOOL, Blocks.YELLOW_WOOL, Blocks.BLACK_WOOL}[(slot / 3 + hh) % 4]) : null;
         default -> hh == 6 ? (pick < 35 ? barrel(in) : pick < 55 ? of(Blocks.HAY_BLOCK) : null) : null;
      };
   }

   private static BlockState along(BlockState beam, Direction.Axis axis) {
      return beam.hasProperty(BlockStateProperties.AXIS) ? beam.setValue(BlockStateProperties.AXIS, axis) : beam;
   }

   /** Turns a piece that has a front toward the room; a chair's back goes to the wall. */
   private static BlockState turned(BlockState state, Direction in) {
      if (state.getBlock() instanceof StairBlock) {
         return state.setValue(StairBlock.FACING, in.getOpposite());
      }
      if (state.getBlock() instanceof BarrelBlock) {
         return state.getValue(BarrelBlock.FACING) == Direction.UP ? state : state.setValue(BarrelBlock.FACING, in);
      }
      return state.hasProperty(BlockStateProperties.HORIZONTAL_FACING) ? state.setValue(BlockStateProperties.HORIZONTAL_FACING, in) : state;
   }

   private static BlockState telescope(double along) {
      return along > 6 ? of(Blocks.LIGHT_BLUE_STAINED_GLASS) : along > 5.1 || along > 0.5 && along < 1.4 ? of(Blocks.WAXED_OXIDIZED_CUT_COPPER) : along < -0.6 ? of(Blocks.WAXED_EXPOSED_CUT_COPPER) : COPPER;
   }

   /** The head of the stair's newel, in the middle of the room. */
   private static BlockState crown(int tower, int dx, int dz, int hh) {
      boolean mid = dx == 0 && dz == 0;
      return switch (tower) {
         case 0 -> mid ? (hh <= 2 ? CAP : hh == 3 ? of(Blocks.AMETHYST_CLUSTER) : null) : hh == 1 ? of(Blocks.POLISHED_TUFF) : hh == 2 ? candle(Blocks.CANDLE, 3) : null;
         case 1 -> mid ? (hh <= 4 ? COPPER : null) : hh == 1 ? of(Blocks.CAULDRON) : null;
         case 2 -> mid ? TIMBER : hh == 1 ? (dx == 0 ? of(Blocks.ANVIL) : of(Blocks.GRINDSTONE).setValue(net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock.FACE, net.minecraft.world.level.block.state.properties.AttachFace.FLOOR)) : null;
         case 3 -> mid ? (hh == 1 ? OAK : hh == 2 ? LAMP : null) : hh == 1 ? TABLE : null;
         case 8 -> mid ? Citadel.PILLAR : hh == 1 ? SLATE : null;
         case 10 -> mid ? (hh <= 1 ? Citadel.MOSS : of(Blocks.OAK_LOG)) : hh == 1 ? Citadel.MOSS : null;
         case 17 -> mid ? (hh == 1 ? of(Blocks.BRICKS) : hh == 2 ? of(Blocks.CAMPFIRE) : null) : hh == 1 ? of(Blocks.BRICKS) : hh == 2 ? of(Blocks.IRON_BARS) : null;
         default -> mid ? TIMBER : hh == 1 ? SPRUCE : null;
      };
   }

   /** What stands out on the floor, between the newel and the wall. */
   private static BlockState floor(int tower, int dx, int dz, double d, double wall, int hh, double p, double q, Direction in) {
      switch (tower) {
         case 0 -> {
            return hh == 1 && Math.abs(q) < 0.8 ? of(Blocks.RED_CARPET) : null;
         }
         case 1, 2, 9, 17 -> {
            return hh == 1 && tower != 2 && hash(dx, tower, dz) < 16 ? (tower == 1 ? of(Blocks.GREEN_CARPET) : tower == 9 ? of(Blocks.LIGHT_GRAY_CARPET) : null) : null;
         }
         case 3 -> {
            return hh == 1 && d > 2 && d <= 3.2 ? of(Blocks.BLUE_CARPET) : null;
         }
         case 8 -> {
            // a circle of the sky's signs on the floor
            return hh == 1 && d > 5 && d <= 6 && (dx + dz & 1) == 0 ? of(Blocks.BLUE_CARPET) : hh == 1 && d > 5 && d <= 6 ? of(Blocks.BLACK_CARPET) : null;
         }
         case 10 -> {
            // two long planting tables, and earth where the old tree has shed
            if (Math.abs(Math.abs(q) - 4.5) < 0.75 && p > 0.5 && p < 5.5) {
               return hh == 1 ? OAK : hh == 2 ? (hash(dx, 3, dz) < 70 ? of(new Block[] {Blocks.POTTED_FERN, Blocks.POTTED_AZALEA, Blocks.POTTED_LILY_OF_THE_VALLEY, Blocks.POTTED_BROWN_MUSHROOM, Blocks.POTTED_BLUE_ORCHID}[hash(dx, 4, dz) % 5]) : null) : null;
            }
            return hh == 1 && d < 3.6 && hash(dx, 5, dz) < 60 ? of(Blocks.MOSS_CARPET) : null;
         }
         default -> {
            return engine(dx, dz, wall, hh, Math.atan2(q, p) == 0 ? 0 : Math.atan2(dz, dx) - Math.atan2(q, p));
         }
      }
   }

   /** The engine: a bolt thrower on its carriage by the stairwell, square to the walls, its quarrel laid and its string drawn back. */
   private static BlockState engine(int dx, int dz, double wall, int hh, double chest) {
      double at = chest + Math.toRadians(56);
      double ex = Math.cos(at), ez = Math.sin(at);
      Direction out = Math.abs(ex) > Math.abs(ez) ? ex > 0 ? E : W : ez > 0 ? S : N;
      int x = dx - (int) Math.round(ex * 3.6), z = dz - (int) Math.round(ez * 3.6);
      int a = x * out.getStepX() + z * out.getStepZ(), b = Math.abs(x * out.getStepZ()) + Math.abs(z * out.getStepX());
      if (Math.abs(a) > 2 || b > 2) {
         return null;
      }
      Direction side = out.getAxis() == Direction.Axis.X ? (z > 0 ? N : S) : x > 0 ? W : E; // from an arm back to the stock
      return switch (hh) {
         case 1 -> b == 0 && a >= -1 && a <= 1 ? of(Blocks.STRIPPED_SPRUCE_LOG) : b == 1 && Math.abs(a) == 1 ? stair(Blocks.SPRUCE_STAIRS, side) : null;
         case 2 -> b == 0 ? log(Blocks.STRIPPED_DARK_OAK_LOG, out.getAxis()) : b == 1 && a == 1 ? corbel(Blocks.DARK_OAK_STAIRS, side) : b == 2 && a == 0 ? RAIL : b == 1 && a == -1 ? chain(out.getClockWise().getAxis()) : null;
         case 3 -> b == 0 && a >= 0 ? SPEAR.setValue(BlockStateProperties.FACING, out) : b == 0 && a == -1 ? slab(Blocks.WAXED_CUT_COPPER_SLAB) : null;
         default -> null;
      };
   }

   /** From five up: the spire's own hollow, drawn differently in each room. */
   private static BlockState roof(int tower, int dx, int dz, double d, double wall, int hh, Direction in, double p, double q) {
      boolean hip = CitadelTowers.hip(dx, dz, d), cross = dx == 0 || dz == 0;
      int in0 = (int) Math.floor(wall - d); // blocks in from the wall
      switch (tower) {
         case 0 -> {
            // stone ribs meeting over the relic, a lamp on a long chain
            if (hip && d >= 1 && hh == 7 + Math.min(4, in0) || d < 1.3 && hh == 11) {
               return of(Blocks.POLISHED_TUFF);
            }
            return hip && hh == 6 && in0 == 0 ? of(Blocks.CHISELED_TUFF) : d < 1 && hh >= 7 && hh <= 10 ? (hh == 7 ? HUNG : CHAIN) : null;
         }
         case 1 -> {
            // the still's copper neck, coiled up into the roof; bundles hung to dry
            if (d < 0.8 && hh <= 8 || hh == 8 && dz == 0 && dx >= 0 && dx <= 3) {
               return COPPER;
            }
            if (dz == 0 && dx == 3 && hh >= 5 && hh <= 7) {
               return hh == 5 ? of(Blocks.PURPLE_STAINED_GLASS) : of(Blocks.WAXED_EXPOSED_CUT_COPPER);
            }
            if (hh == 9 && (dz == -3 || dz == 3 || dx == -3)) {
               return dx == -3 ? log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z) : log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X);
            }
            return hh >= 7 && hh <= 8 && (Math.abs(dz) == 3 && Math.abs(dx) == 2 || dx == -3 && dz == 1) ? (hh == 8 ? CHAIN : leaves(Blocks.AZALEA_LEAVES)) : hh >= 7 && hh <= 8 && dx == -3 && dz == -1 ? (hh == 7 ? HUNG : CHAIN) : null;
         }
         case 2 -> {
            // a heavy crossed frame with mail and chain hung from it
            if (hh == 7 && (Math.abs(dx) == 2 || Math.abs(dz) == 2)) {
               return Math.abs(dz) == 2 ? log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X) : log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z);
            }
            if (d < 1 && hh <= 7) {
               return TIMBER;
            }
            return Math.abs(dx) == 2 && Math.abs(dz) == 2 && hh == 6 ? HUNG : hh >= 5 && hh <= 6 && (Math.abs(dx) == 4 && Math.abs(dz) == 2) ? CHAIN : null;
         }
         case 3 -> {
            // a flat boarded chart ceiling, a star of inlay in it
            if (hh == 7) {
               return hip ? COPPER : cross ? TIMBER : d < 2.4 ? of(Blocks.BLUE_TERRACOTTA) : OAK;
            }
            return hh == 6 && cross && Math.abs(dx) + Math.abs(dz) == 3 ? HUNG : null;
         }
         case 8 -> {
            // the great telescope, balanced on the newel: its mouth over the room (nothing can hang over the open stairwell)
            double far = p, along = far * 0.82 + (hh - 4.6) * 0.57, off = Math.hypot(q, (hh - 4.6) * 0.82 - far * 0.57);
            if (off < (along > 0.5 ? 1.45 : 0.75) && along > -1.4 && along < 6.6) {
               return telescope(along);
            }
            if (hip && hh == 10 + Math.min(3, in0 / 2)) {
               return TIMBER;
            }
            int a = (int) Math.round(p), b = (int) Math.round(q);
            boolean big = a == 1 && b == 5, small = a == 4 && Math.abs(b) == 4 || a == 0 && b == -5;
            if (big || small) {
               return hh == (big ? 7 : 8) ? (big ? of(Blocks.GOLD_BLOCK) : b > 0 ? of(Blocks.BLUE_TERRACOTTA) : of(Blocks.RED_TERRACOTTA)) : hh > (big ? 7 : 8) && hh <= 12 ? CHAIN : null;
            }
            return a == 5 && Math.abs(b) == 2 && hh >= 6 && hh <= 9 ? (hh == 6 ? HUNG : CHAIN) : null;
         }
         case 9 -> {
            // perches at three heights, white below them
            if (hh == 6 && dz == 2 || hh == 8 && dx == -2 || hh == 9 && dz == -3) {
               return dz == 2 && hh == 6 || hh == 9 ? log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.X) : log(Blocks.STRIPPED_SPRUCE_LOG, Direction.Axis.Z);
            }
            if (hh == 7 && dz == 2 && Math.abs(dx) == 3) {
               return slab(Blocks.SPRUCE_SLAB);
            }
            if (hh == 5 && dz == 2 && dx == 0) {
               return HUNG;
            }
            return hh == 10 && hash(dx, 9, dz) < 14 && d > 3 ? of(Blocks.COBWEB) : null;
         }
         case 10 -> {
            // the tree that was a cutting once, up into the spire; racks of drying herbs
            if (d < 0.8 && hh <= 9) {
               return of(Blocks.OAK_LOG);
            }
            double blob = Math.hypot(d / 4.6, (hh - 9.5) / 2.9);
            if (blob < 1 && hash(dx, hh, dz) < 82) {
               return hash(dx, hh + 40, dz) < 18 ? leaves(Blocks.FLOWERING_AZALEA_LEAVES) : leaves(Blocks.AZALEA_LEAVES);
            }
            int a = (int) Math.round(p), b = (int) Math.round(Math.abs(q));
            if (hh == 7 && b == 7 && Math.abs(a) <= 5) {
               return RAIL;
            }
            if (hh == 6 && b == 7 && Math.abs(a) <= 5 && a % 2 != 0) {
               return of(Blocks.HANGING_ROOTS);
            }
            return b == 5 && (a == 5 || a == -2) && hh >= 6 && hh <= 12 ? (hh == 6 ? HUNG : CHAIN) : null;
         }
         case 17 -> {
            // the signal fire's iron hood and flue
            if (hh >= 6 && hh <= 12) {
               return hh == 6 && d > 1.3 && d <= 2.5 ? corbel(Blocks.DEEPSLATE_TILE_STAIRS, in) : hh == 7 && d <= 1.5 || hh > 7 && d < 1 ? of(Blocks.DEEPSLATE_TILES) : hip && hh == 9 && d > 1.5 ? TIMBER : null;
            }
            return null;
         }
         default -> {
            // the engine loft: a hoist beam and spare strings
            if (hh == 8 && Math.abs(dx) == 1 || hh == 9 && Math.abs(dz) == 3) {
               return hh == 8 ? log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z) : log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X);
            }
            if (d < 0.8 && hh <= 8) {
               return TIMBER;
            }
            return Math.abs(dx) == 1 && Math.abs(dz) == 3 && hh >= 6 && hh <= 7 ? (hh == 6 ? HUNG : CHAIN) : dx == 1 && dz == 0 && hh >= 6 && hh <= 7 ? CHAIN : null;
         }
      }
   }
}
