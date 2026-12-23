package com.hollowcrown;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.block.state.properties.WallSide;

/**
 * One storey of a west wing block, drawn once and then read block by block. The rooms are drawn on it as a builder would
 * (a bed here, an arch there), not worked out anew for every block, and at the end fences, panes, walls and stairs take
 * the shape their neighbours give them. What is drawn depends on nothing but the plan, so every chunk reads the same.
 *
 * h 0 is the storey's floor, 1 to 9 its room, 10 the boards over the top storey. A place left null keeps the shell's own block.
 */
final class HealingCanvas {
   static final int TOP = 10;
   private static final Map<String, BlockState> NAMES = new ConcurrentHashMap<>();
   private static final Direction[] FLAT = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

   final int ax1, ax2, z1, z2, storey;
   private final BlockState[] cells;

   HealingCanvas(Citadel.Block b, int storey) {
      this.ax1 = 30;
      this.ax2 = -b.x1() - 2;
      this.z1 = b.z1() + 2;
      this.z2 = b.z2() - 2;
      this.storey = storey;
      this.cells = new BlockState[(this.ax2 - this.ax1 + 1) * (this.z2 - this.z1 + 1) * (TOP + 1)];
   }

   private int index(int ax, int h, int z) {
      return ax < this.ax1 || ax > this.ax2 || z < this.z1 || z > this.z2 || h < 0 || h > TOP ? -1 : ((ax - this.ax1) * (this.z2 - this.z1 + 1) + z - this.z1) * (TOP + 1) + h;
   }

   BlockState get(int ax, int h, int z) {
      int i = this.index(ax, h, z);
      return i < 0 ? null : this.cells[i];
   }

   void set(int ax, int h, int z, BlockState state) {
      int i = this.index(ax, h, z);
      if (i >= 0) {
         this.cells[i] = state;
      }
   }

   /** An area of the canvas with its own measure: u runs west from `ax`, v south from `z`; -1 and the far edge are its walls. */
   Room room(int ax, int z, int w, int d) {
      return new Room(this, ax, z, w, d);
   }

   // ---- naming blocks ----

   /**
    * A block by its short name and, after spaces, how it stands: n s e w up down (facing), x y z (axis), top, double, open,
    * lit, hang, a number (candles, level, layers, petals), or any property as name=value. "" is air.
    */
   static BlockState block(String text) {
      return text.isEmpty() ? null : NAMES.computeIfAbsent(text, HealingCanvas::parse);
   }

   private static BlockState parse(String text) {
      String[] parts = text.split(" ");
      Block block = BuiltInRegistries.BLOCK.getOptional(ResourceLocation.withDefaultNamespace(parts[0])).orElseThrow(() -> new IllegalArgumentException("no block " + text));
      BlockState state = block.defaultBlockState();
      for (int i = 1; i < parts.length; i++) {
         String p = parts[i];
         String[] kv = p.contains("=") ? p.split("=") : switch (p) {
            case "n" -> new String[] {"facing", "north"};
            case "s" -> new String[] {"facing", "south"};
            case "e" -> new String[] {"facing", "east"};
            case "w" -> new String[] {"facing", "west"};
            case "up", "down" -> new String[] {"facing", p};
            case "x", "y", "z" -> new String[] {"axis", p};
            case "top" -> new String[] {block.getStateDefinition().getProperty("half") != null ? "half" : "type", "top"};
            case "double" -> new String[] {"type", "double"};
            case "open" -> new String[] {"open", "true"};
            case "lit" -> new String[] {"lit", "true"};
            case "hang" -> new String[] {"hanging", "true"};
            default -> {
               for (String key : new String[] {"candles", "level", "layers", "flower_amount", "pickles", "age"}) {
                  if (block.getStateDefinition().getProperty(key) != null) {
                     yield new String[] {key, p};
                  }
               }
               throw new IllegalArgumentException(text + ": " + p);
            }
         };
         Property<?> property = block.getStateDefinition().getProperty(kv[0]);
         if (property == null) {
            throw new IllegalArgumentException(text + ": no " + kv[0]);
         }
         state = with(state, property, kv[1], text);
      }
      return state;
   }

   private static <T extends Comparable<T>> BlockState with(BlockState state, Property<T> property, String value, String text) {
      return state.setValue(property, property.getValue(value).orElseThrow(() -> new IllegalArgumentException(text + ": no value " + value)));
   }

   // ---- joining up ----

   private static boolean sturdy(BlockState s, Direction side) {
      return s != null && s.isFaceSturdy(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, side);
   }

   /** The neighbour of a place; `null` for air, and the shell's stone beyond the edge. x grows east, so ax falls. */
   private BlockState beside(int ax, int h, int z, Direction d) {
      int nx = ax - d.getStepX(), nz = z + d.getStepZ();
      return this.index(nx, h, nz) < 0 ? Citadel.BRICK : this.get(nx, h, nz);
   }

   /** Gives every fence, pane, bar, wall and stair the shape it would have if it had been placed by hand. */
   void join() {
      BlockState[] out = this.cells.clone();
      for (int ax = this.ax1; ax <= this.ax2; ax++) {
         for (int z = this.z1; z <= this.z2; z++) {
            for (int h = 0; h <= TOP; h++) {
               BlockState s = this.get(ax, h, z);
               if (s == null) {
                  continue;
               }
               Block block = s.getBlock();
               if (block instanceof FenceBlock || block instanceof IronBarsBlock) {
                  for (Direction d : FLAT) {
                     BlockState n = this.beside(ax, h, z, d);
                     boolean tie = n != null && (block instanceof FenceBlock ? n.getBlock() instanceof FenceBlock : n.getBlock() instanceof IronBarsBlock || n.getBlock() instanceof WallBlock);
                     s = s.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), tie || sturdy(n, d.getOpposite()));
                  }
               } else if (block instanceof WallBlock) {
                  BlockState up = h < TOP ? this.get(ax, h + 1, z) : null;
                  boolean tall = up != null && (up.getBlock() instanceof WallBlock || sturdy(up, Direction.DOWN));
                  boolean[] ties = new boolean[4];
                  for (int i = 0; i < 4; i++) {
                     BlockState n = this.beside(ax, h, z, FLAT[i]);
                     ties[i] = n != null && (n.getBlock() instanceof WallBlock || n.getBlock() instanceof IronBarsBlock || sturdy(n, FLAT[i].getOpposite()));
                     WallSide side = !ties[i] ? WallSide.NONE : tall ? WallSide.TALL : WallSide.LOW;
                     s = switch (FLAT[i]) {
                        case NORTH -> s.setValue(WallBlock.NORTH_WALL, side);
                        case SOUTH -> s.setValue(WallBlock.SOUTH_WALL, side);
                        case EAST -> s.setValue(WallBlock.EAST_WALL, side);
                        default -> s.setValue(WallBlock.WEST_WALL, side);
                     };
                  }
                  boolean straight = ties[0] == ties[1] && ties[2] == ties[3] && ties[0] != ties[2];
                  s = s.setValue(WallBlock.UP, !straight || up != null);
               } else if (block instanceof StairBlock) {
                  s = s.setValue(StairBlock.SHAPE, this.shape(s, ax, h, z));
               } else {
                  continue;
               }
               out[this.index(ax, h, z)] = s;
            }
         }
      }
      System.arraycopy(out, 0, this.cells, 0, out.length);
   }

   private boolean free(BlockState s, int ax, int h, int z, Direction d) {
      BlockState n = this.beside(ax, h, z, d);
      return n == null || !(n.getBlock() instanceof StairBlock) || n.getValue(StairBlock.FACING) != s.getValue(StairBlock.FACING) || n.getValue(StairBlock.HALF) != s.getValue(StairBlock.HALF);
   }

   /** The game's own rule for stair corners. */
   private StairsShape shape(BlockState s, int ax, int h, int z) {
      Direction f = s.getValue(StairBlock.FACING);
      BlockState back = this.beside(ax, h, z, f);
      if (back != null && back.getBlock() instanceof StairBlock && back.getValue(StairBlock.HALF) == s.getValue(StairBlock.HALF)) {
         Direction g = back.getValue(StairBlock.FACING);
         if (g.getAxis() != f.getAxis() && this.free(s, ax, h, z, g.getOpposite())) {
            return g == f.getCounterClockWise() ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT;
         }
      }
      BlockState front = this.beside(ax, h, z, f.getOpposite());
      if (front != null && front.getBlock() instanceof StairBlock && front.getValue(StairBlock.HALF) == s.getValue(StairBlock.HALF)) {
         Direction g = front.getValue(StairBlock.FACING);
         if (g.getAxis() != f.getAxis() && this.free(s, ax, h, z, g)) {
            return g == f.getCounterClockWise() ? StairsShape.INNER_LEFT : StairsShape.INNER_RIGHT;
         }
      }
      return StairsShape.STRAIGHT;
   }

   // ---- drawing ----

   /** A room on the canvas and the things a builder does in it. Sides are n, s, e (the corridor side) and w (the outer wall). */
   static final class Room {
      final HealingCanvas on;
      final int ax, z, w, d;

      Room(HealingCanvas on, int ax, int z, int w, int d) {
         this.on = on;
         this.ax = ax;
         this.z = z;
         this.w = w;
         this.d = d;
      }

      /** 0 to 99, always the same at the same place. */
      int p(int u, int h, int v) {
         return Palace.hash(-(this.ax + u), h + this.on.storey * 16, this.z + v) % 100;
      }

      void s(int u, int h, int v, String block) {
         this.on.set(this.ax + u, h, this.z + v, block(block));
      }

      BlockState at(int u, int h, int v) {
         return this.on.get(this.ax + u, h, this.z + v);
      }

      /** Sets only where nothing stands yet. */
      void add(int u, int h, int v, String block) {
         if (this.at(u, h, v) == null) {
            this.s(u, h, v, block);
         }
      }

      /** Fills a box; with more than one block, a steady mix (repeat a name to have more of it). */
      void f(int u1, int h1, int v1, int u2, int h2, int v2, String... mix) {
         for (int u = Math.min(u1, u2); u <= Math.max(u1, u2); u++) {
            for (int v = Math.min(v1, v2); v <= Math.max(v1, v2); v++) {
               for (int h = h1; h <= h2; h++) {
                  this.s(u, h, v, mix[mix.length == 1 ? 0 : this.p(u, h, v) * mix.length / 100]);
               }
            }
         }
      }

      void col(int u, int v, int h1, int h2, String block) {
         this.f(u, h1, v, u, h2, v, block);
      }

      /** The whole floor in one mix. */
      void floor(String... mix) {
         this.f(0, 0, 0, this.w - 1, 0, this.d - 1, mix);
      }

      /** A floor area in squares of `size`. */
      void checker(int u1, int v1, int u2, int v2, int size, String a, String b) {
         for (int u = u1; u <= u2; u++) {
            for (int v = v1; v <= v2; v++) {
               this.s(u, 0, v, (Math.floorDiv(u, size) + Math.floorDiv(v, size) & 1) == 0 ? a : b);
            }
         }
      }

      /** The outline of a box on one level. */
      void ring(int u1, int v1, int u2, int v2, int h, String block) {
         this.f(u1, h, v1, u2, h, v1, block);
         this.f(u1, h, v2, u2, h, v2, block);
         this.f(u1, h, v1, u1, h, v2, block);
         this.f(u2, h, v1, u2, h, v2, block);
      }

      /** A carpet with a border; it goes round what already stands. */
      void rug(int u1, int v1, int u2, int v2, String border, String field) {
         for (int u = u1; u <= u2; u++) {
            for (int v = v1; v <= v2; v++) {
               this.add(u, 1, v, (u == u1 || u == u2 || v == v1 || v == v2 ? border : field) + "_carpet");
            }
         }
      }

      /**
       * An arch across the room: posts at both walls from `from` up (7 or more: corbels only), two steps of upturned stairs
       * and a beam over them. `stone` is the name before _stairs; `body` its full block.
       */
      void arch(int u, int from, String post, String body, String stair) {
         int e = this.d - 1;
         for (int v : new int[] {0, e}) {
            if (from <= 6) {
               this.col(u, v, from, 6, post);
            }
            this.f(u, 7, v, u, 9, v, body);
         }
         this.s(u, 7, 1, stair + "_stairs n top");
         this.s(u, 7, e - 1, stair + "_stairs s top");
         this.f(u, 8, 1, u, 9, 1, body);
         this.f(u, 8, e - 1, u, 9, e - 1, body);
         this.s(u, 8, 2, stair + "_stairs n top");
         this.s(u, 8, e - 2, stair + "_stairs s top");
         this.f(u, 9, 2, u, 9, e - 2, body);
      }

      /** A coved ceiling between two lines: upturned stairs up both long walls; `field` closes the middle ("" leaves the boards above in sight). */
      void cove(int u1, int u2, String body, String stair, String field) {
         int e = this.d - 1;
         this.f(u1, 8, 0, u2, 8, 0, stair + "_stairs n top");
         this.f(u1, 8, e, u2, 8, e, stair + "_stairs s top");
         this.f(u1, 9, 0, u2, 9, 0, body);
         this.f(u1, 9, e, u2, 9, e, body);
         this.f(u1, 9, 1, u2, 9, 1, stair + "_stairs n top");
         this.f(u1, 9, e - 1, u2, 9, e - 1, stair + "_stairs s top");
         if (!field.isEmpty()) {
            this.f(u1, 9, 2, u2, 9, e - 2, field);
         }
      }

      /** Rafters across the room every `step`. */
      void rafters(int from, int step, String log) {
         for (int u = from; u < this.w; u += step) {
            this.f(u, 9, 0, u, 9, this.d - 1, log + " z");
         }
      }

      /** Something hung on a chain: the lamp at `drop`, chain up to the ceiling or the first thing over it. */
      void hang(int u, int v, int drop, String lamp) {
         this.s(u, drop, v, lamp);
         for (int h = drop + 1; h <= 9 && this.at(u, h, v) == null; h++) {
            this.s(u, h, v, "chain");
         }
      }

      /** The hospital's lamp: a white light under a small metal hood, on a chain. */
      void lamp(int u, int v, int drop) {
         this.s(u, drop, v, "end_rod down");
         this.hang(u, v, drop + 1, "iron_trapdoor");
      }

      /** Light with no lamp to be seen: used only to lift a dark corner. */
      void glow(int u, int h, int v, int level) {
         this.add(u, h, v, "light " + level);
      }

      void bed(int u, int v, String head, String colour) {
         int du = head.equals("w") ? -1 : head.equals("e") ? 1 : 0, dv = head.equals("n") ? 1 : head.equals("s") ? -1 : 0;
         this.s(u, 1, v, colour + "_bed " + head + " part=head");
         this.s(u + du, 1, v + dv, colour + "_bed " + head + " part=foot");
      }

      /** A bare iron cot: frame and slats, no mattress. */
      void cot(int u, int v, String head) {
         int du = head.equals("w") ? -1 : head.equals("e") ? 1 : 0, dv = head.equals("n") ? 1 : head.equals("s") ? -1 : 0;
         this.s(u, 1, v, "iron_trapdoor top");
         this.s(u + du, 1, v + dv, "iron_trapdoor top");
      }

      void table(int u1, int v1, int u2, int v2, String wood) {
         this.f(u1, 1, v1, u2, 1, v2, wood + "_slab top");
      }

      void chair(int u, int v, String back, String wood) {
         this.s(u, 1, v, wood + "_stairs " + back);
      }

      /** A shelf board, its top level with the next block up. */
      void shelf(int u1, int h, int v1, int u2, int v2, String wood) {
         this.f(u1, h, v1, u2, h, v2, wood + "_trapdoor top");
      }

      private static final String[] POTS = {"potted_fern", "potted_allium", "potted_azure_bluet", "potted_lily_of_the_valley", "potted_cornflower", "potted_oxeye_daisy", "potted_blue_orchid"};
      private static final String[] DEAD = {"potted_dead_bush", "potted_dead_bush", "flower_pot", "potted_brown_mushroom", "flower_pot"};

      void pot(int u, int h, int v) {
         this.s(u, h, v, POTS[this.p(u, h, v) * POTS.length / 100]);
      }

      void deadPot(int u, int h, int v) {
         this.s(u, h, v, DEAD[this.p(u, h, v) * DEAD.length / 100]);
      }

      void candle(int u, int h, int v, String colour, int n) {
         this.s(u, h, v, (colour.isEmpty() ? "" : colour + "_") + "candle " + n + " lit");
      }

      /** A lining of `mix` one deep along a side, leaving the listed places (counted along the wall) open from `from` to `to`. */
      void lining(String side, int h1, int h2, int from, int to, int[] open, String... mix) {
         boolean long_ = side.equals("n") || side.equals("s");
         int n = long_ ? this.w : this.d;
         for (int i = 0; i < n; i++) {
            int u = long_ ? i : side.equals("e") ? 0 : this.w - 1, v = long_ ? (side.equals("n") ? 0 : this.d - 1) : i;
            boolean gap = false;
            for (int o : open) {
               gap |= o == i;
            }
            for (int h = h1; h <= h2; h++) {
               if (!(gap && h >= from && h <= to)) {
                  this.f(u, h, v, u, h, v, mix);
               }
            }
         }
      }

      /**
       * A hearth in the north or south wall round `u`: jambs, a deep lintel, a mantle shelf and a chimney breast to the ceiling.
       * `fire`: campfire, soul_campfire, or "" for a cold one.
       */
      void hearth(int u, String side, String body, String stair, String mantle, String fire) {
         int v = side.equals("n") ? 0 : this.d - 1, in = side.equals("n") ? 1 : -1;
         String back = side, out = side.equals("n") ? "s" : "n";
         for (int du : new int[] {-2, 2}) {
            this.col(u + du, v, 1, 3, body);
            this.s(u + du, 1, v + in, stair + "_stairs " + back);
         }
         this.s(u - 1, 3, v, stair + "_stairs e top");
         this.s(u + 1, 3, v, stair + "_stairs w top");
         this.f(u - 1, 1, v - in, u + 1, 3, v - in, body); // the fire-back
         this.f(u - 1, 1, v, u + 1, 2, v, "");
         this.s(u, 3, v, "");
         for (int du = -1; du <= 1; du++) {
            this.s(u + du, 0, v + in, "polished_deepslate");
         }
         if (fire.isEmpty()) {
            this.s(u, 1, v, "campfire " + out + " lit=false");
            this.s(u + 1, 1, v, "light_gray_carpet");
         } else {
            this.s(u, 1, v, fire + " " + out + " lit");
         }
         this.f(u - 2, 4, v, u + 2, 4, v, body);
         this.f(u - 2, 4, v + in, u + 2, 4, v + in, mantle + "_slab top");
         this.f(u - 1, 5, v, u + 1, 9, v, body);
         this.s(u - 2, 5, v, stair + "_stairs w");
         this.s(u + 2, 5, v, stair + "_stairs e");
      }

      /** Books on a wall, with gaps where some were taken. */
      void books(int u1, int h1, int v1, int u2, int h2, int v2, int full) {
         for (int u = u1; u <= u2; u++) {
            for (int v = v1; v <= v2; v++) {
               for (int h = h1; h <= h2; h++) {
                  this.s(u, h, v, this.p(u, h, v) < full ? "bookshelf" : "");
               }
            }
         }
      }

      /** Boards between the beams wherever the ceiling is still open, so the floor above does not show its pattern from below. */
      void boards(String slab) {
         for (int u = 0; u < this.w; u++) {
            for (int v = 0; v < this.d; v++) {
               this.add(u, 9, v, slab + " top");
            }
         }
      }

      /** Cobwebs in the upper corners. */
      void webs(int share) {
         for (int u : new int[] {0, this.w - 1}) {
            for (int v : new int[] {0, this.d - 1}) {
               for (int h = 7; h <= 9; h++) {
                  if (this.p(u, h, v) < share) {
                     this.add(u, h, v, "cobweb");
                  }
               }
            }
         }
      }
   }
}
