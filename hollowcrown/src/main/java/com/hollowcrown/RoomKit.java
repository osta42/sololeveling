package com.hollowcrown;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.SlabType;

/** The palette and small pieces every room of the Citadel is furnished from. */
final class RoomKit {
   static final BlockState BOOKS = Blocks.BOOKSHELF.defaultBlockState(), COBWEB = Blocks.COBWEB.defaultBlockState();
   static final BlockState TABLE = Blocks.DARK_OAK_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
   static final BlockState COUNTER = Blocks.SPRUCE_PLANKS.defaultBlockState(), DESK = Blocks.DARK_OAK_PLANKS.defaultBlockState();
   static final BlockState SEAT = Blocks.DARK_OAK_STAIRS.defaultBlockState(), LOG = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
   static final BlockState CAULDRON = Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3);
   static final BlockState EMPTY_CAULDRON = Blocks.CAULDRON.defaultBlockState(), COMPOSTER = Blocks.COMPOSTER.defaultBlockState();
   static final BlockState FROG = Blocks.PEARLESCENT_FROGLIGHT.defaultBlockState(), PURPLE = Blocks.PURPLE_STAINED_GLASS.defaultBlockState();
   static final BlockState CRYING = Blocks.CRYING_OBSIDIAN.defaultBlockState();
   static final BlockState CLUSTER = Blocks.AMETHYST_CLUSTER.defaultBlockState().setValue(AmethystClusterBlock.FACING, Direction.UP);
   static final BlockState RUNNER = Blocks.PURPLE_CARPET.defaultBlockState(), RED = Blocks.RED_CARPET.defaultBlockState(), GREY = Blocks.GRAY_CARPET.defaultBlockState();
   static final BlockState BLACK_RUG = Blocks.BLACK_CARPET.defaultBlockState(), WHITE_RUG = Blocks.WHITE_CARPET.defaultBlockState();
   static final BlockState POST = Blocks.POLISHED_DEEPSLATE_WALL.defaultBlockState(), BRONZE = Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState();
   static final BlockState ANVIL = Blocks.ANVIL.defaultBlockState(), GRINDSTONE = Blocks.GRINDSTONE.defaultBlockState();
   static final BlockState SMITHING = Blocks.SMITHING_TABLE.defaultBlockState(), CRAFTING = Blocks.CRAFTING_TABLE.defaultBlockState();
   static final BlockState CARTOGRAPHY = Blocks.CARTOGRAPHY_TABLE.defaultBlockState(), FLETCHING = Blocks.FLETCHING_TABLE.defaultBlockState();
   static final BlockState BRICKS = Blocks.BRICKS.defaultBlockState(), FIRE = Blocks.CAMPFIRE.defaultBlockState();
   static final BlockState MANTLE = Blocks.STONE_BRICK_SLAB.defaultBlockState(), BREWING = Blocks.BREWING_STAND.defaultBlockState();
   static final BlockState BARREL = Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, Direction.UP);
   static final BlockState ENCHANTING = Blocks.ENCHANTING_TABLE.defaultBlockState(), SMOKER = Blocks.SMOKER.defaultBlockState();
   static final BlockState ROOTS = Blocks.HANGING_ROOTS.defaultBlockState(), CAKE = Blocks.CAKE.defaultBlockState();
   static final BlockState PIPE = Blocks.LIGHTNING_ROD.defaultBlockState(), HAY = Blocks.HAY_BLOCK.defaultBlockState();
   static final BlockState BEAM_X = Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
   static final BlockState BEAM_Z = Blocks.DARK_OAK_LOG.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);
   static final BlockState TIMBER = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState(), PLASTER = Blocks.CALCITE.defaultBlockState();
   static final BlockState WORN = Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), MOSSY = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
   static final BlockState[] POTTED = {Blocks.POTTED_ALLIUM.defaultBlockState(), Blocks.POTTED_AZURE_BLUET.defaultBlockState(), Blocks.POTTED_FERN.defaultBlockState(),
         Blocks.POTTED_LILY_OF_THE_VALLEY.defaultBlockState(), Blocks.POTTED_BLUE_ORCHID.defaultBlockState(), Blocks.POTTED_RED_MUSHROOM.defaultBlockState(),
         Blocks.POTTED_BROWN_MUSHROOM.defaultBlockState(), Blocks.POTTED_CORNFLOWER.defaultBlockState(), Blocks.POTTED_DEAD_BUSH.defaultBlockState()};
   static final BlockState[] HERBS = {Blocks.ALLIUM.defaultBlockState(), Blocks.LILY_OF_THE_VALLEY.defaultBlockState(), Blocks.CORNFLOWER.defaultBlockState(),
         Blocks.AZURE_BLUET.defaultBlockState(), Blocks.FERN.defaultBlockState(), Blocks.AZALEA.defaultBlockState(), Blocks.FLOWERING_AZALEA.defaultBlockState(),
         Blocks.PINK_TULIP.defaultBlockState(), Blocks.BLUE_ORCHID.defaultBlockState()};

   static BlockState candles(int pick, boolean purple) {
      return (purple ? Blocks.PURPLE_CANDLE : Blocks.CANDLE).defaultBlockState().setValue(CandleBlock.CANDLES, 1 + pick % 4).setValue(CandleBlock.LIT, true);
   }

   static BlockState seat(Direction back) {
      return SEAT.setValue(StairBlock.FACING, back);
   }

   /** One half of a bed whose head lies toward `head`. */
   static BlockState bed(int id, Direction head, boolean isHead) {
      BlockState bed = (id == Citadel.A ? Blocks.LIGHT_BLUE_BED : id == Citadel.B ? Blocks.PURPLE_BED : id == Citadel.C ? Blocks.RED_BED : Blocks.GRAY_BED).defaultBlockState();
      return bed.setValue(BedBlock.FACING, head).setValue(BedBlock.PART, isHead ? BedPart.HEAD : BedPart.FOOT);
   }

   /** A banner hanging on a wall, facing away from it. */
   static BlockState banner(Direction facing, boolean white) {
      return (white ? Blocks.WHITE_WALL_BANNER : Blocks.PURPLE_WALL_BANNER).defaultBlockState().setValue(WallBannerBlock.FACING, facing);
   }

   static BlockState lectern(Direction facing) {
      return Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, facing);
   }

   /** A chandelier hangs on a chain at this column of a tall room: the lantern at `drop` above the floor. */
   static BlockState chandelier(int hh, int tall, int drop) {
      return hh == drop ? Citadel.HANGING : hh > drop && hh < tall ? Citadel.CHAIN : null;
   }

   /** A lantern on a post, standing on the floor. */
   static BlockState lamp(int hh) {
      return hh <= 2 ? POST : hh == 3 ? Citadel.LANTERN : null;
   }

   static Direction dir(int x, int z) {
      return Math.abs(x) > Math.abs(z) ? (x > 0 ? Direction.EAST : Direction.WEST) : (z > 0 ? Direction.SOUTH : Direction.NORTH);
   }

   static BlockState up(net.minecraft.world.level.block.Block block) {
      return block.defaultBlockState();
   }

   // ---- added with the keep overhaul (2026-12-23): shapes and pieces for any room ----

   static final BlockState GOLD = Blocks.GOLD_BLOCK.defaultBlockState(), GILDED = Blocks.GILDED_BLACKSTONE.defaultBlockState();
   static final BlockState ONYX = Blocks.POLISHED_BLACKSTONE.defaultBlockState(), ONYX_BRICK = Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
   static final BlockState TUFF_BRICK = Blocks.TUFF_BRICKS.defaultBlockState(), TUFF_CARVED = Blocks.CHISELED_TUFF_BRICKS.defaultBlockState();
   static final BlockState COPPER = Blocks.WAXED_CUT_COPPER.defaultBlockState(), COPPER_CARVED = Blocks.WAXED_CHISELED_COPPER.defaultBlockState();
   static final BlockState VERDIGRIS = Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState(), RUBBLE = Blocks.COBBLED_DEEPSLATE.defaultBlockState();
   static final BlockState RAIL = Blocks.DARK_OAK_FENCE.defaultBlockState();

   /** A number from 0 to 99 that belongs to a place. */
   static int dice(int x, int y, int z) {
      return Palace.hash(x, y, z) % 100;
   }

   /**
    * True inside a pointed (Gothic) arch: `a` blocks off its middle, `h` up. Its sides stand straight to `spring` and
    * meet `rise` above that; `half` is half its width.
    */
   static boolean arch(double a, double h, double half, double spring, double rise) {
      a = Math.abs(a);
      if (a > half) {
         return false;
      }
      double u = (a / half + 1) / 2;
      return h <= spring + rise * Math.sqrt(1 - u * u) / 0.866;
   }

   /** The moulding round an arch: true on the outside of its edge, one block wide. */
   static boolean archEdge(double a, double h, double half, double spring, double rise) {
      return !arch(a, h, half, spring, rise) && arch(Math.max(0, Math.abs(a) - 1.01), h - 1.01, half, spring, rise);
   }

   /** The underside of a fan vault `d` blocks from the pillar it grows out of: `crown` high where `reach` is passed, `depth` lower at the pillar. */
   static double fan(double d, double reach, double crown, double depth) {
      if (d >= reach) {
         return crown;
      }
      double u = 1 - d / reach;
      return crown - depth * (1 - Math.sqrt(1 - u * u));
   }

   /** True on one of `n` even spokes round a centre, about one block wide whatever the distance. */
   static boolean spoke(double dx, double dz, int n) {
      double step = Math.PI * 2 / n, a = Math.atan2(dz, dx) / step, off = Math.abs(a - Math.round(a)) * step;
      return Math.hypot(dx, dz) * Math.sin(Math.min(off, Math.PI / 2)) < 0.55;
   }

   /** Stairs of any material: `facing` is the side of the high half, `top` hangs them upside down. */
   static BlockState stairs(net.minecraft.world.level.block.Block block, Direction facing, boolean top) {
      return block.defaultBlockState().setValue(StairBlock.FACING, facing)
            .setValue(StairBlock.HALF, top ? net.minecraft.world.level.block.state.properties.Half.TOP : net.minecraft.world.level.block.state.properties.Half.BOTTOM);
   }

   static BlockState slab(net.minecraft.world.level.block.Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   static BlockState log(net.minecraft.world.level.block.Block block, Direction.Axis axis) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, axis);
   }

   /** A pane, bars or fence joined to the sides named. */
   static BlockState joined(net.minecraft.world.level.block.Block block, boolean north, boolean east, boolean south, boolean west) {
      return block.defaultBlockState().setValue(net.minecraft.world.level.block.CrossCollisionBlock.NORTH, north).setValue(net.minecraft.world.level.block.CrossCollisionBlock.EAST, east)
            .setValue(net.minecraft.world.level.block.CrossCollisionBlock.SOUTH, south).setValue(net.minecraft.world.level.block.CrossCollisionBlock.WEST, west);
   }

   /** A low wall (a stone balustrade) joined to the sides named, with a post where asked. */
   static BlockState parapet(net.minecraft.world.level.block.Block block, boolean post, boolean north, boolean east, boolean south, boolean west) {
      var low = net.minecraft.world.level.block.state.properties.WallSide.LOW;
      var none = net.minecraft.world.level.block.state.properties.WallSide.NONE;
      return block.defaultBlockState().setValue(net.minecraft.world.level.block.WallBlock.UP, post).setValue(net.minecraft.world.level.block.WallBlock.NORTH_WALL, north ? low : none)
            .setValue(net.minecraft.world.level.block.WallBlock.EAST_WALL, east ? low : none).setValue(net.minecraft.world.level.block.WallBlock.SOUTH_WALL, south ? low : none)
            .setValue(net.minecraft.world.level.block.WallBlock.WEST_WALL, west ? low : none);
   }

   /** Joins a fence, bars or a low wall to whichever of its four neighbours `there` says belongs to it. */
   static BlockState join(net.minecraft.world.level.block.Block block, int x, int z, java.util.function.BiPredicate<Integer, Integer> there) {
      boolean n = there.test(x, z - 1), e = there.test(x + 1, z), s = there.test(x, z + 1), w = there.test(x - 1, z);
      return block instanceof net.minecraft.world.level.block.WallBlock ? parapet(block, !(n && s && !e && !w || e && w && !n && !s), n, e, s, w) : joined(block, n, e, s, w);
   }

   static BlockState trapdoor(net.minecraft.world.level.block.Block block, Direction facing, boolean top, boolean open) {
      return block.defaultBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, facing).setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, open)
            .setValue(net.minecraft.world.level.block.TrapDoorBlock.HALF, top ? net.minecraft.world.level.block.state.properties.Half.TOP : net.minecraft.world.level.block.state.properties.Half.BOTTOM);
   }

   /** A ladder on the wall behind it, facing away from that wall. */
   static BlockState ladder(Direction facing) {
      return Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, facing);
   }

   /** A loot chest; its table is chosen by where it stands. */
   static BlockState chest(Direction facing) {
      return Blocks.CHEST.defaultBlockState().setValue(net.minecraft.world.level.block.ChestBlock.FACING, facing);
   }

   /** One half of a bed in any colour; its head lies toward `head`. */
   static BlockState bed(net.minecraft.world.level.block.Block bed, Direction head, boolean isHead) {
      return bed.defaultBlockState().setValue(BedBlock.FACING, head).setValue(BedBlock.PART, isHead ? BedPart.HEAD : BedPart.FOOT);
   }

   /** Any wall banner, any chair, any barrel: a block with a horizontal or full facing turned the right way. */
   static BlockState facing(net.minecraft.world.level.block.Block block, Direction facing) {
      BlockState state = block.defaultBlockState();
      return state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
            ? state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING, facing)
            : state.setValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.FACING, facing);
   }

   /** Lit candles of one colour, 1 to 4 on one block. */
   static BlockState candles(net.minecraft.world.level.block.Block candle, int count, boolean lit) {
      return candle.defaultBlockState().setValue(CandleBlock.CANDLES, Math.clamp(count, 1, 4)).setValue(CandleBlock.LIT, lit);
   }

   /** A shelf of books that has been used: mostly full, a gap or a bare board here and there. `full` is out of 100. */
   static BlockState shelf(int x, int y, int z, int full) {
      int p = dice(x, y + 5, z);
      return p < full ? BOOKS : p < 99 ? Citadel.DARK_PLANKS : COBWEB;
   }

   /**
    * A wheel of lamps: a ring `r` out from its middle on four chains, lanterns hung under it and candles standing on it.
    * Its ring is at `at` above the floor, the ceiling block at `tall`. Null where the wheel is not.
    */
   static BlockState wheel(int dx, int dz, int hh, int at, int tall, int r, BlockState ring) {
      double d = Math.hypot(dx, dz);
      if (hh < at - 1 || hh >= tall || d > r + 0.5) {
         return null;
      }
      boolean axis = dx == 0 || dz == 0, rim = d > r - 0.5;
      int m = Math.floorMod(dx * 3 + dz * 5, 4);
      if (hh == at) {
         return rim || axis && d > 0.5 ? ring : d < 0.5 ? GILDED : null;
      }
      if (hh == at - 1) {
         return rim && (r <= 2 ? axis || Math.abs(dx) == Math.abs(dz) : m < 2) || d < 0.5 ? Citadel.HANGING : null;
      }
      if (rim && axis) {
         return Citadel.CHAIN;
      }
      return hh == at + 1 && rim && m == 3 ? candles(Blocks.CANDLE, 3, true) : null;
   }

   /** A standing fire bowl: its middle at 0, 0, five blocks across at most, three high. */
   static BlockState brazier(int dx, int dz, int hh, boolean soul) {
      int d = Math.abs(dx) + Math.abs(dz);
      if (d == 0) {
         return hh == 1 ? Citadel.CARVED : hh == 2 ? ONYX : hh == 3 ? (soul ? Blocks.SOUL_CAMPFIRE : Blocks.CAMPFIRE).defaultBlockState() : null;
      }
      return d == 1 && hh == 2 ? stairs(Blocks.POLISHED_BLACKSTONE_STAIRS, dir(-dx, -dz), true) : d == 1 && hh == 1 ? Citadel.SLAB : null;
   }

   /** Fallen stone round a point: a heap `r` across the foot and `top` high, ragged. */
   static BlockState heap(double dx, double dz, int hh, double r, double top, int pick) {
      double d = Math.hypot(dx, dz), h = top * (1 - d / r) + (pick % 10 - 5) * 0.12;
      if (d > r || hh > Math.ceil(h)) {
         return null;
      }
      return hh > h - 0.4 && pick % 3 == 0 ? Blocks.COBBLED_DEEPSLATE_SLAB.defaultBlockState() : pick < 40 ? RUBBLE : pick < 70 ? Citadel.CRACKED : pick < 85 ? Blocks.COBBLESTONE.defaultBlockState() : Citadel.INNER_DARK;
   }

   /**
    * Heavy cloth hanging against a wall: `a` blocks off its middle, `half` its half width, `h` the blocks above its lowest
    * point, `tall` its length. A gold hem and a crown worked in the field; the foot is cut to a point.
    */
   static BlockState cloth(int a, int half, int h, int tall, BlockState field, BlockState hem) {
      int b = Math.abs(a);
      if (b > half || h < b || h >= tall) {
         return null;
      }
      if (h == tall - 1 || h == b || b == half && half > 1) {
         return hem;
      }
      int c = h - tall / 2; // the crown: a band with points on it, or one gold square on a narrow cloth
      return half >= 2 ? c == 0 && b < half || c == 1 && b % 2 == half % 2 ? hem : field : c == 0 && b == 0 ? hem : field;
   }

   /** Light with no lamp to be seen: for a tall vault or a statue that lanterns below cannot reach. Never in a floor. */
   static BlockState glow(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, level);
   }

   /**
    * A stone guard three blocks across and seven high on a block of its own, leaning on a sword: `u` across, `v` toward
    * the side it faces, `front` that side.
    */
   static BlockState guard(int u, int v, int hh, Direction front, BlockState body, BlockState trim) {
      int au = Math.abs(u), av = Math.abs(v);
      if (au > 1 || av > 1 || hh > 8) {
         return null;
      }
      if (hh <= 2) {
         return hh == 1 ? ONYX_BRICK : au + av == 2 ? null : trim;
      }
      if (v == 1) {
         return u == 0 && hh <= 5 ? Citadel.CHAIN : u == 0 && hh == 6 ? trim : null;
      }
      if (v == -1) {
         return hh <= 6 && u == 0 ? body : null;
      }
      if (hh <= 5) {
         return hh == 3 && au == 1 ? null : body;
      }
      if (hh == 6) {
         boolean ns = front.getAxis() == Direction.Axis.Z;
         return au == 0 ? trim : stairs(Blocks.POLISHED_TUFF_STAIRS, ns ? (u > 0 ? Direction.WEST : Direction.EAST) : u > 0 ? Direction.NORTH : Direction.SOUTH, false);
      }
      return au != 0 ? null : hh == 7 ? TUFF_CARVED : Citadel.SLAB;
   }
}
