package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * What stands beside the Greywaste's roads (docs/overhaul/outer/ash-roads.md): the pieces listed by hand in Camps.SIGNS
 * and the small stones along the side trails. Blue fire is the old kingdom's; a warm lantern is the hunters', who put
 * up the signposts.
 */
final class WasteRoadside {
   /** The names on the signposts. Plain ones: they only say what is there. */
   private static final Map<String, String> NAMES = Map.ofEntries(Map.entry("citadel", "The Citadel"),
         Map.entry("broken-arch", "Broken Arches"), Map.entry("sunken-tower", "Sunken Tower"), Map.entry("petrified-giants", "Stone Trees"),
         Map.entry("fallen-bastion", "Fallen Bastion"), Map.entry("west-watchtower", "Watchtower"), Map.entry("east-watchtower", "Watchtower"),
         Map.entry("ash-shrine", "Ash Shrine"), Map.entry("old-crossroads", "Old Crossroads"), Map.entry("channel-bridge", "Old Bridge"),
         Map.entry("mining-works", "Old Mines"), Map.entry("crater-hold", "Crater Hold"), Map.entry("singing-stones", "Singing Stones"),
         Map.entry("roofless-hall", "Roofless Hall"), Map.entry("wanderers-ring", "The Ring"), Map.entry("drowned-stair", "Sunken Stair"),
         Map.entry("under-ruin", "Cave Ruin"), Map.entry("stone-lift", "Stone Lift"), Map.entry("buried-arch", "Buried Arch"),
         Map.entry("rock-crack", "Rock Crack"), Map.entry("rift-west", "The Rift"), Map.entry("rift-east", "The Rift"), Map.entry("rift-south", "The Rift"),
         Map.entry("pass-edge", "Herald's Gate"), Map.entry("frost-edge", "Bearers' Wall"), Map.entry("ember-edge", "Lancet Tower"), Map.entry("verdant-edge", "Veil Cloister"),
         Map.entry("pass-frost-edge", "Tollbell Camp"), Map.entry("frost-ember-edge", "Huntsman's Rest"), Map.entry("ember-verdant-edge", "Saltrock Camp"),
         Map.entry("verdant-pass-edge", "The Last Toll"), Map.entry("pass-foot", "Caravan's End"), Map.entry("frost-foot", "Coldmine Camp"),
         Map.entry("ember-foot", "Candle Altar"), Map.entry("verdant-foot", "Gravepit Camp"));

   private record Spot(int x, int y, int z, BlockState state, CompoundTag tag) {
   }

   private WasteRoadside() {
   }

   private static final class All {
      static final Map<Long, List<Spot>> BY_CHUNK = new HashMap<>();
      static BlockPos marshal;

      static {
         List<Camps.Sign> both = new ArrayList<>(Camps.SIGNS);
         both.addAll(RingSide.ALL);
         for (Camps.Sign s : both) {
            if (s.route() >= 0 && s.kind() != 'S' && RingLine.way(s.x(), s.z()) < 6.5) {
               continue; // the Mourners' Ring comes through here
            }
            Piece piece = new Piece(s);
            piece.build();
            if (s.kind() == 'B' && s.form() == 2) {
               marshal = new BlockPos(piece.wx(3, 0), piece.y + 1, piece.wz(3, 0));
            }
            for (Spot b : piece.blocks.values()) {
               put(b);
            }
         }
         for (int[] m : WasteRoads.markers()) {
            int x = m[0], z = m[1], y = WasteRoads.ground(x, z);
            boolean two = m[2] % 3 == 0;
            put(new Spot(x, y, z, Blocks.COBBLED_DEEPSLATE.defaultBlockState(), null));
            put(new Spot(x, y + 1, z, (two ? Blocks.COBBLED_DEEPSLATE : Blocks.COBBLED_DEEPSLATE_WALL).defaultBlockState(), null));
            if (two) {
               put(new Spot(x, y + 2, z, Blocks.COBBLED_DEEPSLATE_SLAB.defaultBlockState(), null));
            }
         }
      }

      private static void put(Spot s) {
         BY_CHUNK.computeIfAbsent(key(s.x >> 4, s.z >> 4), k -> new ArrayList<>()).add(s);
      }
   }

   /** The empty lectern beside the bench where the Ring crosses the Mourners' Way: room for a piece of the story. */
   static BlockPos marshal() {
      return All.marshal;
   }

   private static long key(int cx, int cz) {
      return (long) cx << 32 | cz & 0xFFFFFFFFL;
   }

   static void place(ChunkAccess chunk) {
      List<Spot> spots = All.BY_CHUNK.get(key(chunk.getPos().x, chunk.getPos().z));
      if (spots == null) {
         return;
      }
      // loose ash and dry bushes give way first
      for (Spot s : spots) {
         for (int y = WasteRoads.ground(s.x, s.z) + 1; y <= s.y; y++) {
            BlockState old = chunk.getBlockState(new BlockPos(s.x, y, s.z));
            if (old.canBeReplaced() || old.getBlock() instanceof SnowLayerBlock || old.is(Blocks.DEAD_BUSH)) {
               Marks.put(chunk, s.x, y, s.z, Blocks.AIR.defaultBlockState());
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

   private static BlockState slab(Block block, boolean top) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
   }

   private static BlockState stair(Block block, Direction high, boolean upsideDown) {
      return block.defaultBlockState().setValue(StairBlock.FACING, high).setValue(StairBlock.HALF, upsideDown ? Half.TOP : Half.BOTTOM);
   }

   /** A board on edge along the side of its block that `out` looks to. */
   private static BlockState board(Block block, Direction out) {
      return block.defaultBlockState().setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, out.getOpposite());
   }

   private static BlockState lying(Block block, Direction along) {
      return block.defaultBlockState().setValue(RotatedPillarBlock.AXIS, along.getAxis());
   }

   private static BooleanProperty side(Direction d) {
      return switch (d) {
         case NORTH -> CrossCollisionBlock.NORTH;
         case SOUTH -> CrossCollisionBlock.SOUTH;
         case WEST -> CrossCollisionBlock.WEST;
         default -> CrossCollisionBlock.EAST;
      };
   }

   /** The middle of a place, a camp or the Citadel. */
   private static int[] where(String place) {
      if (place.equals("citadel")) {
         return new int[] {0, 0};
      }
      for (Camps.Camp c : Camps.ALL) {
         if (c.name().equals(place)) {
            return new int[] {c.x(), c.z()};
         }
      }
      for (Places.Row p : Places.PLAN) {
         if (p.name().equals(place)) {
            return new int[] {p.x(), p.z()};
         }
      }
      Waste.Site s = Waste.site(place);
      return new int[] {s.x(), s.z()};
   }

   /** One thing beside the road, drawn with `a` along the road, `b` towards it, `up` from the ground at its middle. */
   private static final class Piece {
      private final Camps.Sign sign;
      private int x, z;
      private final int y;
      private final Direction along, road;
      private final Map<BlockPos, Spot> blocks = new LinkedHashMap<>();

      Piece(Camps.Sign sign) {
         this.sign = sign;
         this.x = sign.x();
         this.z = sign.z();
         Direction to = null;
         double nearest = Double.MAX_VALUE;
         for (Direction d : Direction.Plane.HORIZONTAL) {
            double way = this.way(this.x + 3 * d.getStepX(), this.z + 3 * d.getStepZ());
            if (way < nearest) {
               nearest = way;
               to = d;
            }
         }
         this.road = to;
         this.along = to.getClockWise();
         if (sign.kind() == 'W' || sign.kind() == 'P') {
            this.settle();
         }
         this.y = WasteRoads.ground(this.x, this.z);
      }

      /** The big ones look for the most level footing within two blocks, off the road. */
      private void settle() {
         double least = Double.MAX_VALUE;
         for (int ox = -2; ox <= 2; ox++) {
            for (int oz = -2; oz <= 2; oz++) {
               this.x = this.sign.x() + ox;
               this.z = this.sign.z() + oz;
               int low = 999, high = -999;
               double way = 99;
               for (int a = -2; a <= 2; a++) {
                  for (int b = -1; b <= 2; b++) {
                     low = Math.min(low, this.ground(a, b));
                     high = Math.max(high, this.ground(a, b));
                     way = Math.min(way, this.way(this.wx(a, b), this.wz(a, b)));
                  }
               }
               double cost = 10 * (high - low) + Math.hypot(ox, oz) + 30 * Math.max(0, 4.2 - way);
               if (cost < least) {
                  least = cost;
                  this.best = new int[] {this.x, this.z};
               }
            }
         }
         this.x = this.best[0];
         this.z = this.best[1];
      }

      /** Blocks to the middle of the road it stands by: one of the four, or the Ring. */
      private double way(int x, int z) {
         return this.sign.route() < 0 ? RingLine.way(x, z) : Terrain.trail(x, z);
      }

      private int[] best;

      private int wx(int a, int b) {
         return this.x + a * this.along.getStepX() + b * this.road.getStepX();
      }

      private int wz(int a, int b) {
         return this.z + a * this.along.getStepZ() + b * this.road.getStepZ();
      }

      private int ground(int a, int b) {
         return WasteRoads.ground(this.wx(a, b), this.wz(a, b));
      }

      private void set(int a, int up, int b, BlockState state, CompoundTag tag) {
         BlockPos at = new BlockPos(this.wx(a, b), this.y + up, this.wz(a, b));
         this.blocks.put(at, new Spot(at.getX(), at.getY(), at.getZ(), state, tag));
      }

      private void set(int a, int up, int b, BlockState state) {
         this.set(a, up, b, state, null);
      }

      private void set(int a, int up, int b, Block block) {
         this.set(a, up, b, block.defaultBlockState());
      }

      /** A block that lies on the ground where it fell, whatever the height there. */
      private void drop(int a, int b, BlockState state) {
         this.set(a, this.ground(a, b) + 1 - this.y, b, state);
      }

      /** Stone from this column's ground up to `up`, so nothing stands on air. */
      private void foot(int a, int up, int b, Block block) {
         for (int h = Math.min(up, this.ground(a, b) - this.y); h <= up; h++) {
            this.set(a, h, b, block);
         }
      }

      void build() {
         int form = this.sign.form();
         switch (this.sign.kind()) {
            case 'S' -> this.signpost();
            case 'M' -> this.milestone(form);
            case 'C' -> this.cairn(form);
            case 'D' -> this.lamp(form, false);
            case 'L' -> this.lamp(0, true);
            case 'F' -> this.bowl();
            case 'P' -> this.plinth(form);
            case 'W' -> this.wagon(form == 1);
            case 'B' -> this.bench(form);
            case 'H' -> this.shrine(form);
            default -> throw new IllegalStateException("no such roadside piece: " + this.sign);
         }
      }

      /** Where mourners sat down: a bench to the road. 1 has lost a seat; 2 is the marshal's, with a lamp and a lectern left empty. */
      private void bench(int form) {
         Direction back = this.road.getOpposite();
         for (int a = -2; a <= 2; a++) {
            this.foot(a, 0, 0, a == -2 || a == 2 ? Blocks.DEEPSLATE_BRICKS : Blocks.COBBLED_DEEPSLATE);
            if (a == -2 || a == 2) {
               this.set(a, 1, 0, Blocks.POLISHED_BLACKSTONE);
            } else if (form == 1 && a == 1) {
               this.set(a, 1, 0, slab(Blocks.DARK_OAK_SLAB, false));
            } else {
               this.set(a, 1, 0, stair(Blocks.DARK_OAK_STAIRS, back, false));
            }
         }
         this.set(-2, 2, 0, Blocks.CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, form == 1 ? 1 : 3));
         if (form != 2) {
            this.drop(form == 1 ? 1 : 0, -1, slab(Blocks.COBBLED_DEEPSLATE_SLAB, false));
            return;
         }
         this.set(2, 2, 0, Blocks.SOUL_LANTERN);
         this.foot(3, 0, 0, Blocks.DEEPSLATE_BRICKS);
         this.set(3, 1, 0, Blocks.LECTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LecternBlock.FACING, this.road));
         this.foot(3, 0, 1, Blocks.COBBLED_DEEPSLATE); // room to stand and read
      }

      /** A niche with candles and a flower that has dried. 0 still stands and burns, 1 has come down on one side. */
      private void shrine(int form) {
         Direction back = this.road.getOpposite();
         for (int a = -1; a <= 1; a++) {
            this.foot(a, 0, -1, Blocks.DEEPSLATE_BRICKS);
            this.foot(a, 0, 0, Blocks.DEEPSLATE_BRICKS);
            for (int up = 1; up <= (form == 0 || a < 1 ? 3 : 1); up++) {
               this.set(a, up, -1, a == 0 && up == 2 ? Blocks.CHISELED_DEEPSLATE : (a + up) % 3 == 0 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS);
            }
         }
         this.set(0, 1, 0, Blocks.POLISHED_BLACKSTONE);
         this.set(0, 2, 0, Blocks.WHITE_CANDLE.defaultBlockState().setValue(net.minecraft.world.level.block.CandleBlock.CANDLES, form == 0 ? 4 : 2).setValue(net.minecraft.world.level.block.CandleBlock.LIT, form == 0));
         for (int a = -1; a <= 1; a += 2) {
            for (int up = 1; up <= 3 && (form == 0 || a < 0); up++) {
               this.set(a, up, 0, up == 1 ? Blocks.POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_WALL);
            }
         }
         this.foot(0, 0, 1, Blocks.COBBLED_DEEPSLATE);
         this.set(0, 1, 1, stair(Blocks.DEEPSLATE_BRICK_STAIRS, back, false));
         if (form == 0) {
            for (int a = -1; a <= 1; a++) {
               this.set(a, 4, 0, stair(Blocks.DEEPSLATE_TILE_STAIRS, back, false));
               this.set(a, 4, -1, stair(Blocks.DEEPSLATE_TILE_STAIRS, this.road, false));
            }
         } else {
            this.set(-1, 4, -1, slab(Blocks.DEEPSLATE_TILE_SLAB, false));
            this.set(-1, 4, 0, slab(Blocks.DEEPSLATE_TILE_SLAB, false));
            this.set(1, 1, 0, slab(Blocks.POLISHED_BLACKSTONE_SLAB, false));
            this.drop(2, 0, stair(Blocks.DEEPSLATE_TILE_STAIRS, this.along, false));
            this.drop(2, -1, Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState());
            this.drop(1, 1, slab(Blocks.DEEPSLATE_TILE_SLAB, false));
         }
      }

      private void milestone(int form) {
         this.foot(0, 0, 0, Blocks.STONE_BRICKS);
         if (form == 0) { // whole but for its corner
            this.set(0, 1, 0, Blocks.CHISELED_STONE_BRICKS);
            this.set(0, 2, 0, stair(Blocks.STONE_BRICK_STAIRS, this.along, false));
            this.drop(1, -1, slab(Blocks.STONE_BRICK_SLAB, false));
         } else if (form == 1) { // snapped, its head beside it
            this.set(0, 1, 0, Blocks.CRACKED_STONE_BRICKS);
            this.set(0, 2, 0, slab(Blocks.STONE_BRICK_SLAB, false));
            this.drop(-1, -1, Blocks.CHISELED_STONE_BRICKS.defaultBlockState());
         } else { // worn to a stump on a tilted step
            this.set(0, 1, 0, Blocks.CHISELED_STONE_BRICKS);
            this.set(0, 2, 0, Blocks.STONE_BRICK_WALL);
            this.drop(1, 0, stair(Blocks.COBBLESTONE_STAIRS, this.along.getOpposite(), false));
         }
      }

      private void cairn(int form) {
         Block dark = Blocks.COBBLED_DEEPSLATE;
         BlockState flat = slab(Blocks.COBBLED_DEEPSLATE_SLAB, false), pale = slab(Blocks.TUFF_SLAB, false);
         this.foot(0, 1, 0, dark);
         this.drop(-1, 0, flat);
         if (form == 0) { // low and broad
            this.set(0, 2, 0, Blocks.TUFF);
            this.set(0, 3, 0, flat);
            this.drop(1, 0, flat);
            this.drop(0, -1, Blocks.TUFF.defaultBlockState());
            this.drop(0, 1, pale);
         } else if (form == 1) { // a finger of stones
            this.set(0, 2, 0, dark);
            this.set(0, 3, 0, Blocks.TUFF_WALL);
            this.set(0, 4, 0, flat);
            this.drop(0, -1, dark.defaultBlockState());
            this.drop(1, 0, pale);
         } else { // a double one, slipped on one side
            this.set(0, 2, 0, dark);
            this.set(0, 3, 0, dark);
            this.set(0, 4, 0, Blocks.COBBLED_DEEPSLATE_WALL);
            this.foot(1, 1, 0, Blocks.TUFF);
            this.set(1, 2, 0, pale);
            this.drop(0, -1, pale);
            this.drop(2, 0, flat);
         }
      }

      /** A stone post with a bracket towards the road. Dead ones: an empty chain, a post without a head, a fallen one. */
      private void lamp(int form, boolean lit) {
         BlockState cap = slab(Blocks.DEEPSLATE_TILE_SLAB, false);
         this.foot(0, 0, 0, Blocks.DEEPSLATE_BRICKS);
         this.set(0, 1, 0, form == 0 ? Blocks.CHISELED_DEEPSLATE : Blocks.CRACKED_DEEPSLATE_BRICKS);
         if (form == 0) {
            for (int up = 2; up <= 4; up++) {
               this.set(0, up, 0, Blocks.POLISHED_DEEPSLATE_WALL);
            }
            this.set(0, 5, 0, Blocks.DEEPSLATE_TILES);
            this.set(0, 6, 0, cap);
            this.set(0, 5, 1, cap); // a low slab: its underside carries what hangs from it
            this.set(0, 4, 1, lit ? Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true) : Blocks.CHAIN.defaultBlockState());
         } else if (form == 1) {
            this.set(0, 2, 0, Blocks.POLISHED_DEEPSLATE_WALL);
            this.set(0, 3, 0, Blocks.POLISHED_DEEPSLATE_WALL);
            this.drop(1, -1, Blocks.DEEPSLATE_TILES.defaultBlockState());
            this.drop(2, -1, cap);
         } else {
            this.set(0, 2, 0, slab(Blocks.DEEPSLATE_BRICK_SLAB, false));
            for (int a = 1; a <= 3; a++) {
               this.drop(a, 0, lying(Blocks.POLISHED_BASALT, this.along));
            }
            this.drop(4, 0, stair(Blocks.DEEPSLATE_TILE_STAIRS, this.along.getOpposite(), false));
         }
      }

      /** A bowl of blue fire on a stem, taller than a hunter: the mark to steer for. */
      private void bowl() {
         this.foot(0, 0, 0, Blocks.DEEPSLATE_BRICKS);
         this.set(0, 1, 0, Blocks.CHISELED_DEEPSLATE);
         this.set(0, 2, 0, Blocks.POLISHED_DEEPSLATE);
         this.set(0, 3, 0, Blocks.DEEPSLATE_BRICK_WALL);
         this.set(0, 4, 0, Blocks.SOUL_SOIL);
         this.set(0, 5, 0, Blocks.SOUL_FIRE);
         int[][] round = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
         for (int[] at : round) {
            Direction in = at[0] > 0 ? this.along.getOpposite() : at[0] < 0 ? this.along : at[1] > 0 ? this.road.getOpposite() : this.road;
            this.set(at[0], 4, at[1], stair(Blocks.DEEPSLATE_BRICK_STAIRS, in, true));
            if (at[0] < 1) { // one stone of the step is gone
               this.foot(at[0], 0, at[1], Blocks.DEEPSLATE_BRICKS);
               this.set(at[0], 1, at[1], stair(Blocks.DEEPSLATE_BRICK_STAIRS, in, false));
            }
         }
      }

      /** What is left of a statue: the block it stood on, its legs, and the rest of it face down behind. */
      private void plinth(int form) {
         Direction back = this.road.getOpposite();
         for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
               this.foot(a, 0, b, Blocks.STONE_BRICKS);
               this.set(a, 1, b, a == 1 && b == form - 1 ? Blocks.CRACKED_STONE_BRICKS : a == 0 && b == 1 ? Blocks.CHISELED_STONE_BRICKS : Blocks.STONE_BRICKS);
               if (b == 0) {
                  this.set(a, 2, b, a == 0 ? Blocks.STONE_BRICKS : Blocks.POLISHED_ANDESITE);
               } else if (a != 1 || b != 1 - form) { // the cornice, a stone or two short
                  this.set(a, 2, b, stair(Blocks.STONE_BRICK_STAIRS, b > 0 ? back : this.road, false));
               }
            }
         }
         // one leg to the knee, the other to the ankle; the third statue kept both and its belt
         this.set(-1, 3, 0, Blocks.POLISHED_ANDESITE);
         if (form == 2) {
            this.set(1, 3, 0, Blocks.POLISHED_ANDESITE);
            this.set(-1, 4, 0, Blocks.POLISHED_ANDESITE);
            this.set(0, 4, 0, slab(Blocks.POLISHED_ANDESITE_SLAB, true));
            this.set(1, 4, 0, slab(Blocks.POLISHED_ANDESITE_SLAB, false));
         } else {
            this.set(-1, 4, 0, form == 0 ? slab(Blocks.ANDESITE_SLAB, false) : Blocks.ANDESITE_WALL.defaultBlockState());
            this.set(1, 3, 0, slab(Blocks.ANDESITE_SLAB, false));
         }
         this.drop(-1, -3, stair(Blocks.POLISHED_ANDESITE_STAIRS, this.along, false));
         this.drop(0, -3, Blocks.POLISHED_ANDESITE.defaultBlockState());
         this.drop(1, -3, Blocks.POLISHED_ANDESITE.defaultBlockState());
         this.drop(1, -4, stair(Blocks.POLISHED_ANDESITE_STAIRS, this.road, false));
         this.drop(0, -4, slab(Blocks.POLISHED_ANDESITE_SLAB, false));
         this.drop(3, -4, Blocks.CHISELED_TUFF.defaultBlockState()); // the head has rolled off
      }

      /** A hunters' wagon left by the road, its front on the ground: one with rags of its cover, one burned and broken in two. */
      private void wagon(boolean burnt) {
         Block plank = burnt ? Blocks.DARK_OAK_SLAB : Blocks.SPRUCE_SLAB, side = burnt ? Blocks.DARK_OAK_TRAPDOOR : Blocks.SPRUCE_TRAPDOOR;
         Direction back = this.road.getOpposite();
         for (int a = -2; a <= 2; a++) {
            for (int b = -1; b <= 1; b++) {
               if (a > 0 || burnt && a == 0) {
                  if (!burnt || a + b != 1) {
                     this.drop(a, b, slab(plank, false));
                  }
               } else {
                  this.set(a, 1, b, slab(plank, true));
               }
            }
            if (a < (burnt ? 0 : 1)) {
               this.set(a, 2, 1, board(side, this.road));
               if (!burnt || a == -2) {
                  this.set(a, 2, -1, board(side, back));
               }
            }
         }
         // the axle stands on two wheels; the third lies flat, the fourth is gone
         for (int b = -2; b <= 2; b += 4) {
            this.foot(-1, 0, b, Blocks.COARSE_DIRT);
            this.set(-1, 1, b, board(Blocks.DARK_OAK_TRAPDOOR, b > 0 ? back : this.road));
         }
         this.drop(3, 2, Blocks.DARK_OAK_TRAPDOOR.defaultBlockState());
         this.drop(3, 0, lying(Blocks.STRIPPED_SPRUCE_LOG, this.along));
         this.drop(4, 0, lying(Blocks.STRIPPED_SPRUCE_LOG, this.along));
         if (burnt) {
            this.set(-2, 2, 0, Blocks.COAL_BLOCK);
            this.set(-1, 2, 0, slab(Blocks.DARK_OAK_SLAB, false));
            this.drop(1, -2, lying(Blocks.STRIPPED_DARK_OAK_LOG, this.road));
            this.drop(2, -2, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, this.along));
            return;
         }
         // two hoops, and the cover torn off the front one
         for (int b = -1; b <= 1; b += 2) {
            this.set(-2, 2, b, Blocks.SPRUCE_FENCE);
            this.set(-2, 3, b, Blocks.SPRUCE_FENCE);
            this.set(0, 2, b, Blocks.SPRUCE_FENCE);
         }
         this.set(0, 3, -1, Blocks.SPRUCE_FENCE);
         this.set(-2, 4, -1, Blocks.BROWN_WOOL);
         this.set(-2, 4, 0, Blocks.LIGHT_GRAY_WOOL);
         this.set(-2, 4, 1, Blocks.LIGHT_GRAY_WOOL);
         this.set(-1, 4, -1, Blocks.LIGHT_GRAY_WOOL);
         this.set(-1, 4, 0, Blocks.BROWN_WOOL);
         this.set(0, 4, -1, Blocks.LIGHT_GRAY_WOOL);
         this.set(-1, 3, -1, Blocks.BROWN_WOOL);
         this.set(-2, 2, 0, Blocks.SPRUCE_PLANKS);
         this.set(-1, 2, 0, Blocks.BARREL);
         this.drop(1, 2, lying(Blocks.STRIPPED_SPRUCE_LOG, this.road));
         this.drop(2, -2, Blocks.BARREL.defaultBlockState().setValue(BarrelBlock.FACING, this.along));
         this.drop(0, -2, Blocks.BROWN_CARPET.defaultBlockState());
      }

      /** The hunters' post: a warm lantern, and a board for each name on the side it is read from, its arrow pointing the true way. */
      private void signpost() {
         this.foot(0, 0, 0, Blocks.COBBLESTONE);
         this.drop(1, -1, slab(Blocks.COBBLESTONE_SLAB, false));
         this.set(0, 1, 0, Blocks.COBBLESTONE_WALL);
         this.set(0, 2, 0, Blocks.STRIPPED_SPRUCE_LOG); // carries the boards
         this.set(0, 3, 0, Blocks.SPRUCE_FENCE);
         BlockState rail = Blocks.SPRUCE_FENCE.defaultBlockState();
         this.set(0, 4, 0, rail.setValue(side(this.road), true));
         this.set(0, 4, 1, rail.setValue(side(this.road.getOpposite()), true));
         this.set(0, 3, 1, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
         List<Direction> used = new ArrayList<>();
         for (String place : this.sign.boards()) {
            int[] to = where(place);
            double dx = to[0] - this.x, dz = to[1] - this.z, far = Math.hypot(dx, dz);
            Direction face = null;
            double best = -1e9;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               // read from a side the road runs by, so the arrow points left or right along the board
               double across = Math.abs(dx * d.getStepZ() - dz * d.getStepX()) / far, near = this.way(this.x + 3 * d.getStepX(), this.z + 3 * d.getStepZ());
               if (!used.contains(d) && across - 0.12 * near > best) {
                  best = across - 0.12 * near;
                  face = d;
               }
            }
            used.add(face);
            Direction right = face.getCounterClockWise(); // the reader's right hand
            double r = dx * right.getStepX() + dz * right.getStepZ(), ahead = -(dx * face.getStepX() + dz * face.getStepZ());
            String arrow = Math.abs(r) >= Math.abs(ahead) ? r > 0 ? "-->" : "<--" : ahead > 0 ? "^" : "v";
            CompoundTag tag = new CompoundTag();
            tag.putString("id", "minecraft:sign");
            tag.put("front_text", NAMES.containsKey(place) ? text(NAMES.get(place), arrow, Math.round(far / 10) * 10 + " paces") : ringText(place, arrow, Math.round(far / 10) * 10));
            tag.put("back_text", text("", "", ""));
            tag.putBoolean("is_waxed", true);
            int a = face == this.along ? 1 : face == this.along.getOpposite() ? -1 : 0, b = face == this.road ? 1 : face == this.road.getOpposite() ? -1 : 0;
            this.set(a, 2, b, Blocks.SPRUCE_WALL_SIGN.defaultBlockState().setValue(WallSignBlock.FACING, face), tag);
         }
      }

      /** The new places' names come from the language files. */
      private static CompoundTag ringText(String place, String arrow, long paces) {
         CompoundTag tag = text("", arrow, "");
         ListTag list = tag.getList("messages", 8);
         list.set(1, StringTag.valueOf("{\"translate\":\"sign.hollow_crown." + place + "\"}"));
         list.set(3, StringTag.valueOf("{\"translate\":\"sign.hollow_crown.paces\",\"with\":[\"" + paces + "\"]}"));
         return tag;
      }

      private static CompoundTag text(String... lines) {
         CompoundTag tag = new CompoundTag();
         ListTag list = new ListTag();
         list.add(StringTag.valueOf("\"\""));
         for (String line : lines) {
            list.add(StringTag.valueOf("\"" + line + "\""));
         }
         tag.put("messages", list);
         tag.putString("color", "white");
         tag.putBoolean("has_glowing_text", false);
         return tag;
      }
   }
}
