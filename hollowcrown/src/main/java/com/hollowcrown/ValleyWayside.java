package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The few things that stand beside the valley's paths (docs/overhaul/valley-paths.md): old milestones, signposts where
 * a trail leaves a road, lantern posts, a seat at each lookout, and ten small chests where trails end. Every one is
 * placed by hand, none at an even distance (owner, 2026-12-23: few roadside details, no clutter, nobody lives here).
 */
final class ValleyWayside {
   private static final BlockState AIR = Blocks.AIR.defaultBlockState(), MOSSY = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
   private static final BlockState POST = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState(), FENCE = Blocks.SPRUCE_FENCE.defaultBlockState();
   private static final BlockState SEAT = Blocks.STRIPPED_OAK_LOG.defaultBlockState();

   private record Spot(int x, int y, int z, BlockState state, CompoundTag tag) {
   }

   private ValleyWayside() {
   }

   /** The blocks of every wayside piece, by chunk. */
   private static final class All {
      static final Map<Long, List<Spot>> BY_CHUNK = new HashMap<>();

      static {
         int w = Terrain.PASS, n = Terrain.FROST_TRAIL, e = Terrain.EMBER_TRAIL, s = Terrain.VERDANT_TRAIL;
         // milestones: route, blocks from the centre, blocks to the side of the path's middle
         stone(beside(w, 466, 4), 0);
         stone(beside(w, 668, -4), 1);
         stone(beside(w, 842, 4), 2);
         stone(beside(n, 556, -4), 1);
         stone(beside(n, 786, 4), 0);
         stone(beside(e, 512, 4), 2);
         stone(beside(e, 744, -4), 0);
         stone(beside(s, 492, -4), 1);
         stone(beside(s, 700, 4), 2);
         stone(beside(s, 862, 4), 0);
         stone(new int[] {-170, 141}, 2);
         stone(new int[] {237, 128}, 1);
         // lanterns: at bends, and closer together on the last stretch to the castle
         lantern(beside(w, 432, -4), Direction.SOUTH);
         lantern(beside(w, 610, 4), Direction.NORTH);
         lantern(beside(n, 444, 4), Direction.WEST);
         lantern(beside(n, 712, -4), Direction.EAST);
         lantern(beside(e, 410, -4), Direction.SOUTH);
         lantern(beside(e, 652, 4), Direction.NORTH);
         lantern(beside(s, 428, 4), Direction.WEST);
         lantern(beside(s, 580, -4), Direction.EAST);
         lantern(new int[] {-41, 341}, Direction.EAST);
         lantern(new int[] {-15, 292}, Direction.WEST);
         lantern(new int[] {7, 247}, Direction.WEST);
         lantern(new int[] {-140, 222}, Direction.SOUTH);
         lantern(new int[] {151, 212}, Direction.EAST);
         lantern(new int[] {-200, -137}, Direction.WEST);
         // signposts where a trail leaves a route, or two routes meet: the post, then name and place by twos
         sign(-420, 55, new Object[] {"The Citadel", 0, 0, "The Downs", -416, 219});
         sign(-483, -19, new Object[] {"Standing Stones", -464, -264, "The Citadel", 0, 0});
         sign(-33, -454, new Object[] {"The Citadel", 0, 0, "The Brow", -302, -386});
         sign(43, -583, new Object[] {"The Citadel", 0, 0, "Standing Stones", 208, -624});
         sign(564, 5, new Object[] {"Standing Stones", 600, 150, "The Citadel", 0, 0});
         sign(603, -39, new Object[] {"The Citadel", 0, 0, "High Clearing", 622, -408});
         sign(22, 723, new Object[] {"The Citadel", 0, 0, "The Knoll", 238, 794});
         sign(-270, 80, new Object[] {"King's Road", -900, 0, "Bearers' Road", -262, -92, "The Citadel", 0, 214});
         sign(-9, 249, new Object[] {"The Citadel", 0, 0, "King's Road", -300, 230, "Mourners' Way", 0, 900});
         sign(6, 263, new Object[] {"The Citadel", 0, 0, "Physic Road", 300, 260});
         // the way to the valley's sixteen places (VALLEY-JOURNEY.md, 6.3): a board for each that is built, and none for the others.
         // First where a trail leaves for one, then beside the roads
         guide(-782, -50, "schoolhouse", "The Schoolhouse");
         guide(546, -170, "fever-house", "The Fever Lodge");
         guide(450, 366, "root-cellar", "The Root Cellars");
         guide(-462, -570, "hunting-lodge", "The Hunting Lodge");
         guide(278, 454, "green-maze", "The Green Maze");
         guide(-442, 194, "night-bridge", "The Night Bridge");
         guide(-455, 4, "stone-yard", "The Stone Yard");
         guide(-688, 49, "westgate", "The Westgate");
         guide(-33, -762, "sledge-yard", "The Sledge Yard");
         guide(8, -575, "lantern-tower", "The Lantern Tower", "kings-barrow", "The Old Kings' Barrow");
         guide(452, -10, "physic-garden", "The Physic Garden");
         guide(-28, 780, "choir-steps", "The Choir Steps", "weavers-hall", "The Weavers' Hall");
         guide(-16, 537, "wreath-house", "The Flower Market");
         // a seat with a view at each lookout, looking at the castle
         for (int i = 0; i < ValleyPaths.LOOKOUTS.length; i++) {
            int[] at = ValleyPaths.LOOKOUTS[i];
            seat(at[0], at[1], i);
         }
         // ten small chests, at about half of the quiet places: x, z, the way they open
         chest(-275, 307, Direction.NORTH); // a clearing in the south-western wood
         chest(-298, -390, Direction.WEST); // under the Brow
         chest(-396, -672, Direction.NORTH); // a clearing in the north-western wood, turned from the sapling beside it
         chest(-580, -488, Direction.EAST); // the hill at the end of the long trail
         chest(210, -628, Direction.SOUTH); // inside the northern stones
         chest(314, -629, Direction.WEST); // the glade beyond them
         chest(597, 153, Direction.NORTH); // inside the eastern stones
         chest(457, 367, Direction.WEST); // the end of the lost trail in the south-east
         chest(145, 688, Direction.NORTH); // half way to the southern knoll, against an old stump
         chest(-472, 612, Direction.EAST); // the south-western height
      }

      /** A place `off` blocks to the side of a route, `r` from the centre. */
      private static int[] beside(int route, double r, double off) {
         double a = Terrain.routeAngle(route, r + 2), b = Terrain.routeAngle(route, r - 2), c = Terrain.routeAngle(route, r);
         double dx = (r + 2) * Math.cos(a) - (r - 2) * Math.cos(b), dz = (r + 2) * Math.sin(a) - (r - 2) * Math.sin(b), len = Math.hypot(dx, dz);
         return new int[] {(int) Math.round(r * Math.cos(c) - off * dz / len), (int) Math.round(r * Math.sin(c) + off * dx / len)};
      }

      private static void put(int x, int up, int z, BlockState state) {
         put(x, up, z, state, null);
      }

      private static void put(int x, int up, int z, BlockState state, CompoundTag tag) {
         if ((long) x * x + (long) z * z >= (long) Region.RANGE_INNER * Region.RANGE_INNER) {
            throw new IllegalStateException("a wayside block outside the valley: " + x + " " + z);
         }
         int y = Terrain.height(x, z) + up;
         BY_CHUNK.computeIfAbsent(key(x >> 4, z >> 4), k -> new ArrayList<>()).add(new Spot(x, y, z, state, tag));
      }

      /** The same height for every part of a piece that lies on more than one column. */
      private static int up(int x, int z, int level) {
         return level - Terrain.height(x, z);
      }

      private static void stone(int[] at, int kind) {
         int x = at[0], z = at[1];
         put(x, 0, z, MOSSY);
         switch (kind) {
            case 0 -> {
               put(x, 1, z, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
               put(x, 2, z, Blocks.STONE_BRICK_SLAB.defaultBlockState());
            }
            case 1 -> {
               put(x, 1, z, Blocks.MOSSY_STONE_BRICKS.defaultBlockState());
               put(x, 2, z, Blocks.MOSSY_STONE_BRICK_WALL.defaultBlockState());
            }
            default -> {
               put(x, 1, z, Blocks.CRACKED_STONE_BRICKS.defaultBlockState()); // broken off short, moss on the break
               put(x, 2, z, Blocks.MOSS_CARPET.defaultBlockState());
            }
         }
      }

      private static void lantern(int[] at, Direction arm) {
         int x = at[0], z = at[1], ax = x + arm.getStepX(), az = z + arm.getStepZ(), y = Terrain.height(x, z);
         put(x, 0, z, MOSSY);
         put(x, 1, z, Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState());
         put(x, 2, z, FENCE);
         put(x, 3, z, FENCE);
         put(x, 4, z, FENCE.setValue(side(arm), true));
         if (Terrain.height(ax, az) <= y + 1) {
            put(ax, up(ax, az, y + 4), az, FENCE.setValue(side(arm.getOpposite()), true));
            put(ax, up(ax, az, y + 3), az, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         }
      }

      /** The newer posts: the places here that are built, by name and what the board says, then the Citadel, each with its distance. None built: no post. */
      private static void guide(int cx, int cz, String... places) {
         List<Object> boards = new ArrayList<>();
         for (int i = 0; i < places.length; i += 2) {
            if (ValleyPaths.leads(places[i])) {
               Places.Row to = Places.row(places[i]);
               boards.addAll(List.of(places[i + 1], to.x(), to.z()));
            }
         }
         if (!boards.isEmpty()) {
            boards.addAll(List.of("The Citadel", 0, 0));
            // to the nearest way of any kind, if the point given lies beside it
            int x = cx, z = cz;
            for (int k = 0; k < 41 * 41; k++) {
               int ox = cx + k % 41 - 20, oz = cz + k / 41 - 20;
               if (ValleyPaths.way(ox, oz) < 1.6 && (ValleyPaths.way(x, z) >= 1.6 || Math.hypot(ox - cx, oz - cz) < Math.hypot(x - cx, z - cz))) {
                  x = ox;
                  z = oz;
               }
            }
            sign(x, z, boards.toArray(), true);
         }
      }

      private static void sign(int cx, int cz, Object[] boards) {
         sign(cx, cz, boards, false);
      }

      /** What a board says: the name, on two lines if it is long, the arrow, and how many blocks it is, in tens, where that is wanted. */
      private static CompoundTag board(String name, String arrow, double far, boolean distance) {
         if (!distance) {
            return text("", name, arrow, "");
         }
         String blocks = Math.max(1, Math.round(far / 10)) * 10 + " blocks";
         int cut = name.lastIndexOf(' ');
         return name.length() > 15 && cut > 0 ? text(name.substring(0, cut), name.substring(cut + 1), arrow, blocks) : text("", name, arrow, blocks);
      }

      /** A post with a board for each name, each on the side the path is read from, its arrow pointing the true way. */
      private static void sign(int cx, int cz, Object[] boards, boolean distance) {
         // close beside the way, never on it: the trails wander
         int x = cx, z = cz;
         double least = 1e9;
         for (int k = 0; k < 81; k++) {
            int ox = cx + k % 9 - 4, oz = cz + k / 9 - 4;
            double cost = 2 * Math.abs(ValleyPaths.way(ox, oz) - 3.2) + 0.5 * Math.hypot(ox - cx, oz - cz);
            if (cost < least) {
               least = cost;
               x = ox;
               z = oz;
            }
         }
         put(x, 0, z, MOSSY);
         put(x, 1, z, POST);
         put(x, 2, z, POST);
         put(x, 3, z, FENCE);
         List<Direction> used = new ArrayList<>();
         for (int i = 0; i < boards.length; i += 3) {
            double dx = (Integer) boards[i + 1] - x, dz = (Integer) boards[i + 2] - z;
            // read from a side the way runs across, so the arrow points left or right along it
            Direction face = null;
            double best = -1e9;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               double across = Math.abs(dx * d.getStepZ() - dz * d.getStepX());
               double to = -ValleyPaths.way(x + 3 * d.getStepX(), z + 3 * d.getStepZ()) * 0.35 * Math.hypot(dx, dz);
               if (!used.contains(d) && across + to > best) {
                  best = across + to;
                  face = d;
               }
            }
            used.add(face);
            // the reader looks along the board's back: their right hand is this way
            Direction right = face.getCounterClockWise();
            double r = dx * right.getStepX() + dz * right.getStepZ(), ahead = -(dx * face.getStepX() + dz * face.getStepZ());
            String arrow = Math.abs(r) >= Math.abs(ahead) ? (r > 0 ? "-->" : "<--") : ahead > 0 ? "^" : "v";
            int bx = x + face.getStepX(), bz = z + face.getStepZ();
            CompoundTag tag = new CompoundTag();
            tag.putString("id", "minecraft:sign");
            tag.put("front_text", board((String) boards[i], arrow, Math.hypot(dx, dz), distance));

            tag.put("back_text", text("", "", "", ""));
            tag.putBoolean("is_waxed", true);
            put(bx, up(bx, bz, Terrain.height(x, z) + 2), bz, Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, face), tag);
         }
      }

      private static CompoundTag text(String... lines) {
         CompoundTag tag = new CompoundTag();
         ListTag list = new ListTag();
         for (String line : lines) {
            list.add(StringTag.valueOf("\"" + line + "\""));
         }
         tag.put("messages", list);
         tag.putString("color", "black");
         tag.putBoolean("has_glowing_text", false);
         return tag;
      }

      /** A log to sit on and a flat stone or two, across the view to the castle. */
      private static void seat(int cx, int cz, int kind) {
         boolean alongX = Math.abs(cz) > Math.abs(cx);
         int bx = alongX ? 0 : Integer.signum(cx), bz = alongX ? Integer.signum(cz) : 0; // one step back from the view
         // the nearest level spot, so the logs lie true
         int x = cx, z = cz, least = 99;
         for (int k = 0; k < 25; k++) {
            int ox = cx + k % 5 - 2, oz = cz + k / 5 - 2, low = 999, high = -999;
            for (int i = -1; i <= 2; i++) {
               int h = Terrain.height(ox + bx + (alongX ? i : 0), oz + bz + (alongX ? 0 : i));
               low = Math.min(low, h);
               high = Math.max(high, h);
            }
            int cost = 10 * (high - low) + Math.abs(ox - cx) + Math.abs(oz - cz);
            if (cost < least) {
               least = cost;
               x = ox;
               z = oz;
            }
         }
         for (int i = -1; i <= (kind % 2 == 0 ? 1 : 0); i++) {
            int lx = x + bx + (alongX ? i : 0), lz = z + bz + (alongX ? 0 : i);
            put(lx, 1, lz, SEAT.setValue(RotatedPillarBlock.AXIS, alongX ? Direction.Axis.X : Direction.Axis.Z));
         }
         int sx = x + bx + (alongX ? 2 : 0), sz = z + bz + (alongX ? 0 : 2);
         put(sx, 1, sz, kind % 3 == 0 ? MOSSY : Blocks.ANDESITE_SLAB.defaultBlockState().setValue(BlockStateProperties.SLAB_TYPE, SlabType.BOTTOM));
         if (kind % 3 == 0) {
            put(sx, 2, sz, Blocks.LANTERN.defaultBlockState());
         }
      }

      private static void chest(int x, int z, Direction open) {
         CompoundTag tag = new CompoundTag();
         tag.putString("id", "minecraft:chest");
         tag.putString("LootTable", HollowCrown.MODID + ":valley/cache");
         put(x, 1, z, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, open), tag);
         // half hidden: a mossy boulder at its back, leaves against its side
         Direction back = open.getOpposite(), beside = open.getClockWise();
         put(x + back.getStepX(), 1, z + back.getStepZ(), MOSSY);
         put(x + back.getStepX(), 2, z + back.getStepZ(), Blocks.MOSS_CARPET.defaultBlockState());
         put(x + beside.getStepX(), 1, z + beside.getStepZ(), Blocks.AZALEA_LEAVES.defaultBlockState().setValue(BlockStateProperties.PERSISTENT, true));
         put(x + back.getStepX() + beside.getStepX(), 1, z + back.getStepZ() + beside.getStepZ(), Blocks.STONE.defaultBlockState());
      }
   }

   private static net.minecraft.world.level.block.state.properties.BooleanProperty side(Direction d) {
      return switch (d) {
         case NORTH -> CrossCollisionBlock.NORTH;
         case SOUTH -> CrossCollisionBlock.SOUTH;
         case WEST -> CrossCollisionBlock.WEST;
         default -> CrossCollisionBlock.EAST;
      };
   }

   private static long key(int cx, int cz) {
      return (long) cx << 32 | cz & 0xFFFFFFFFL;
   }

   static void place(ChunkAccess chunk) {
      List<Spot> spots = All.BY_CHUNK.get(key(chunk.getPos().x, chunk.getPos().z));
      if (spots == null) {
         return;
      }
      // plants and leaves give way first, so no half of a tall flower is left hanging
      for (Spot s : spots) {
         for (int y = Terrain.height(s.x, s.z) + 1; y <= s.y + 1; y++) {
            BlockState old = chunk.getBlockState(new net.minecraft.core.BlockPos(s.x, y, s.z));
            if (old.canBeReplaced() || old.is(net.minecraft.tags.BlockTags.LEAVES) || !old.getFluidState().isEmpty() || old.is(net.minecraft.tags.BlockTags.FLOWERS)) {
               Marks.put(chunk, s.x, y, s.z, AIR);
            }
         }
      }
      for (Spot s : spots) {
         Marks.put(chunk, s.x, s.y, s.z, s.state);
         if (s.tag != null) {
            CompoundTag tag = s.tag.copy();
            tag.putInt("x", s.x);
            tag.putInt("y", s.y);
            tag.putInt("z", s.z);
            chunk.setBlockEntityNbt(tag);
         }
      }
   }
}
