package com.sololeveling;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

/**
 * The descent's great halls as blocks (owner, 2026-12-24: "also the boss environments"): the Great Theatre on floor 10,
 * the Buried Cathedral on floor 20 and the island in the Void its last fight is on. {@link SculptHalls} says what stands
 * where; this turns its materials into blocks and lays them a slice at a time while the lift rides down. What blocks
 * cannot make (jars, statues, gears, beds, crystal) is drawn by {@link HallProp}.
 */
public final class Halls {
   public static final int THEATRE = 1, CATHEDRAL = 2, VOID = 3;
   /** The other floors that have a plan of their own ({@link FloorPlan}): this and their number. */
   static final int FLOORS = 100;
   /** The y hunters stand at: one above the halls' floors (the shapes count their floor as -1). */
   static final int Y = 64;
   /** The Void lies this far south of the cathedral, out of sight. */
   static final int VOID_Z = 340;
   private static final int SET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;

   private Halls() {
   }

   /** The hall a floor is fought in, or 0. */
   public static int of(int floor) {
      return floor == 10 ? THEATRE : floor == 20 ? CATHEDRAL : FloorPlan.of(floor) != null ? FLOORS + floor : 0;
   }

   // ---------------------------------------------------------------- what stands where

   /** A hall worked out: places relative to its middle, nearest chunks together, and the block for each. */
   record Plan(long[] at, BlockState[] states) {
   }

   private static final Map<Integer, CompletableFuture<Plan>> PLANS = new HashMap<>();

   /** Works the hall out on another thread, once; the plan is kept until the server stops. */
   static CompletableFuture<Plan> plan(int hall) {
      return PLANS.computeIfAbsent(hall, h -> CompletableFuture.supplyAsync(() -> draw(h), net.minecraft.Util.backgroundExecutor()));
   }

   static Plan draw(int hall) {
      SculptHalls shape = hall > FLOORS ? new FloorCanvas() : new SculptHalls();
      shape.blocksOnly = true;
      switch (hall) {
         case THEATRE -> {
            shape.grandTheatre();
            theatre(shape);
         }
         case CATHEDRAL -> {
            shape.cathedral(false);
            cathedral(shape);
         }
         case VOID -> shape.unmoored();
         default -> FloorPlan.of(hall - FLOORS).build((FloorCanvas)shape);
      }
      return turn(shape);
   }

   /** What has been drawn, as blocks in the order they are laid. */
   static Plan turn(SculptHalls shape) {
      long[] keys = new long[shape.blocks.size()];
      int n = 0;
      for (long key : shape.blocks.keySet()) {
         int x = (int)(key >> 40) - 512, y = (int)(key >> 20 & 0xFFFFF) - 512, z = (int)(key & 0xFFFFF) - 512;
         // sorted by chunk, then upwards
         keys[n++] = (long)((x >> 4) + 64) << 48 | (long)((z >> 4) + 64) << 40 | (long)(y + 512) << 16 | (long)(x & 15) << 4 | z & 15;
      }
      Arrays.sort(keys);
      BlockState[] states = new BlockState[n];
      for (int i = 0; i < n; i++) {
         long k = keys[i];
         int x = ((int)(k >> 48) - 64 << 4) + (int)(k >> 4 & 15), z = ((int)(k >> 40 & 255) - 64 << 4) + (int)(k & 15), y = (int)(k >> 16 & 0xFFFF) - 512;
         states[i] = state(shape, x, y, z);
         keys[i] = BlockPos.asLong(x, y, z);
      }
      return new Plan(keys, states);
   }

   private static void put(SculptHalls s, int x, int y, int z, Sculpt.Mat m) {
      if (!s.blocks.containsKey(Sculpt.key(x, y, z))) {
         s.set(x, y, z, m);
      }
   }

   private static void theatre(SculptHalls s) {
      // the way in from the lift: through the south gate, back under the standings
      for (int x = -6; x <= 6; x++) {
         for (int z = 40; z <= 56; z++) {
            for (int y = -1; y <= 8; y++) {
               boolean wall = Math.abs(x) == 6 || z == 56 || y == 8;
               s.set(x, y, z, y < 0 ? Math.abs(x) <= 1 ? Sculpt.PALE : Sculpt.DTILE : wall ? Sculpt.BLACK : z < 43 && Math.abs(x) > 2 ? Sculpt.BLACK : null);
            }
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         s.set(side * 5, 4, 46, Sculpt.CANDLE);
         s.set(side * 5, 4, 53, Sculpt.CANDLE);
      }
      // a second layer under the glass, for the channel's glow, and light over the floor
      for (int x = -27; x <= 27; x++) {
         for (int z = -27; z <= 27; z++) {
            if (s.blocks.get(Sculpt.key(x, -4, z)) == Sculpt.FLUID) {
               s.set(x, -5, z, Sculpt.GREEN);
            }
         }
      }
      for (int i = 0; i < 12; i++) {
         double a = Math.PI * 2 * i / 12;
         put(s, (int)Math.round(Math.cos(a) * 15), 9, (int)Math.round(Math.sin(a) * 15), Sculpt.UNSEEN);
         put(s, (int)Math.round(Math.cos(a) * 36), 24, (int)Math.round(Math.sin(a) * 36), Sculpt.UNSEEN);
         put(s, (int)Math.round(Math.cos(a) * 52), 44, (int)Math.round(Math.sin(a) * 52), Sculpt.UNSEEN);
      }
      for (int i = 0; i < 20; i++) {
         double a = Math.PI * 2 * (i + 0.5) / 20;
         for (int k = 0; k < 4; k++) {
            int r = 26 + k * 8, y = 7 + k * 8;
            // a little over the steps, wherever they are
            while (y < 60 && s.blocks.containsKey(Sculpt.key((int)Math.round(Math.cos(a) * r), y, (int)Math.round(Math.sin(a) * r)))) {
               y++;
            }
            put(s, (int)Math.round(Math.cos(a) * r), y + 2, (int)Math.round(Math.sin(a) * r), Sculpt.UNSEEN);
         }
      }
      for (int z = 44; z <= 54; z += 5) {
         put(s, 0, 6, z, Sculpt.UNSEEN);
      }
      put(s, 0, 9, 0, Sculpt.UNSEEN);
      put(s, 0, 36, 0, Sculpt.UNSEEN);
      // the table can be hidden behind, not walked through
      for (int x = -1; x <= 0; x++) {
         put(s, x, 0, 0, Sculpt.WALL);
      }
      put(s, 0, 0, -1, Sculpt.WALL);
   }

   private static void cathedral(SculptHalls s) {
      // the great doors, and light down the nave
      for (int x = -32; x <= 32; x++) {
         for (int y = 0; y < 66; y++) {
            put(s, x, y, 45, y < 11 && Math.abs(x) <= 3 ? Sculpt.OAK : Math.abs(x) <= 4 && y < 13 ? Sculpt.GOLD : Sculpt.DEEP);
         }
      }
      for (int z = 38; z >= -30; z -= 9) {
         for (int side = -1; side <= 1; side += 2) {
            put(s, side * 9, 8, z, Sculpt.UNSEEN);
            put(s, side * 25, 8, z, Sculpt.UNSEEN);
         }
         put(s, 0, 30, z, Sculpt.UNSEEN);
         put(s, 0, 7, z, Sculpt.UNSEEN);
         for (int side = -1; side <= 1; side += 2) {
            put(s, side * 14, 22, z, Sculpt.UNSEEN);
            put(s, side * 12, 40, z, Sculpt.UNSEEN);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -58; z <= -38; z += 10) {
            put(s, side * 8, 20, z, Sculpt.UNSEEN);
            put(s, side * 14, 34, z, Sculpt.UNSEEN);
         }
      }
      // beds are cover: they stand where they are drawn
      for (int j = 0; j < 9; j++) {
         int z = 40 - j * 7;
         for (int side = -1; side <= 1; side += 2) {
            if (z > -24) {
               put(s, side > 0 ? 11 : -12, 0, z, Sculpt.WALL);
            }
         }
      }
      // the two knights, and the bed itself
      for (int side = -1; side <= 1; side += 2) {
         for (int x = 11; x <= 13; x++) {
            for (int z = -30; z <= -28; z++) {
               for (int y = 0; y < 5; y++) {
                  put(s, side * x, y, z, Sculpt.WALL);
               }
            }
         }
      }
      for (int x = -2; x <= 2; x++) {
         for (int z = -56; z <= -52; z++) {
            put(s, x, 14, z, Sculpt.WALL);
            put(s, x, 15, z, Sculpt.WALL);
         }
      }
   }

   private static BlockState state(SculptHalls s, int x, int y, int z) {
      BlockState exact = s instanceof FloorCanvas canvas ? canvas.exact(x, y, z) : null;
      if (exact != null) {
         return exact;
      }
      Sculpt.Mat m = s.blocks.get(Sculpt.key(x, y, z));
      double p = Sculpt.hash(x, y * 7 + 3, z);
      Block block;
      if (m == Sculpt.DEEP) {
         block = p < 0.1 ? Blocks.CRACKED_DEEPSLATE_BRICKS : p < 0.16 ? Blocks.DEEPSLATE_TILES : Blocks.DEEPSLATE_BRICKS;
      } else if (m == Sculpt.DTILE) {
         block = p < 0.08 ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES;
      } else if (m == Sculpt.BLACK) {
         block = p < 0.06 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS;
      } else if (m == Sculpt.TUFF) {
         block = p < 0.05 ? Blocks.CHISELED_TUFF_BRICKS : p < 0.14 ? Blocks.TUFF : Blocks.TUFF_BRICKS;
      } else if (m == Sculpt.PALE) {
         block = Blocks.POLISHED_TUFF;
      } else if (m == Sculpt.OAK) {
         block = Blocks.DARK_OAK_PLANKS;
      } else if (m == Sculpt.SPRUCE) {
         block = Blocks.SPRUCE_PLANKS;
      } else if (m == Sculpt.ROCKM) {
         block = p < 0.4 ? Blocks.COBBLED_DEEPSLATE : p < 0.55 ? Blocks.BLACKSTONE : Blocks.DEEPSLATE;
      } else if (m == Sculpt.OLDBRASS) {
         block = Blocks.WAXED_EXPOSED_CUT_COPPER;
      } else if (m == Sculpt.BRASS) {
         block = Blocks.WAXED_CUT_COPPER;
      } else if (m == Sculpt.GOLD) {
         block = Blocks.GOLD_BLOCK;
      } else if (m == Sculpt.IRON) {
         block = Blocks.POLISHED_BASALT;
      } else if (m == Sculpt.RED) {
         block = Blocks.RED_WOOL;
      } else if (m == Sculpt.GLASS) {
         block = p < 0.5 ? Blocks.PURPLE_STAINED_GLASS : p < 0.85 ? Blocks.MAGENTA_STAINED_GLASS : Blocks.BLUE_STAINED_GLASS;
      } else if (m == Sculpt.GLASSB) {
         block = p < 0.6 ? Blocks.BLUE_STAINED_GLASS : p < 0.85 ? Blocks.LIGHT_BLUE_STAINED_GLASS : Blocks.CYAN_STAINED_GLASS;
      } else if (m == Sculpt.AMETHYST) {
         block = Blocks.AMETHYST_BLOCK;
      } else if (m == Sculpt.FLUID) {
         block = p < 0.7 ? Blocks.LIME_STAINED_GLASS : Blocks.GREEN_STAINED_GLASS;
      } else if (m == Sculpt.GREEN) {
         block = p < 0.35 ? Blocks.SEA_LANTERN : Blocks.VERDANT_FROGLIGHT;
      } else if (m == Sculpt.OCULUS) {
         block = Blocks.SEA_LANTERN;
      } else if (m == Sculpt.WINDOW) {
         block = Blocks.SHROOMLIGHT;
      } else if (m == Sculpt.CANDLE) {
         block = Blocks.OCHRE_FROGLIGHT;
      } else if (m == Sculpt.WALL) {
         block = Blocks.BARRIER;
      } else if (m == Sculpt.UNSEEN) {
         block = Blocks.LIGHT;
      } else if (m == Sculpt.RAILLAMP) {
         block = Blocks.LANTERN;
      } else if (m == Sculpt.RAIL) {
         return Blocks.SPRUCE_FENCE.defaultBlockState().setValue(BlockStateProperties.EAST, s.blocks.get(Sculpt.key(x + 1, y, z)) == Sculpt.RAIL)
            .setValue(BlockStateProperties.WEST, s.blocks.get(Sculpt.key(x - 1, y, z)) == Sculpt.RAIL)
            .setValue(BlockStateProperties.SOUTH, s.blocks.get(Sculpt.key(x, y, z + 1)) == Sculpt.RAIL)
            .setValue(BlockStateProperties.NORTH, s.blocks.get(Sculpt.key(x, y, z - 1)) == Sculpt.RAIL);
      } else {
         block = Blocks.DEEPSLATE;
      }
      return block.defaultBlockState();
   }

   // ---------------------------------------------------------------- laying them

   private static final class Job {
      final ServerLevel level;
      final BlockPos middle;
      final CompletableFuture<Plan> plan;
      int next;

      Job(ServerLevel level, BlockPos middle, int hall) {
         this.level = level;
         this.middle = middle;
         this.plan = plan(hall);
      }

      /** Lays this many more blocks. True when the hall stands. */
      boolean lay(int count) {
         Plan p = this.plan.join();
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
         int end = (int)Math.min(p.at.length, (long)this.next + count);
         for (; this.next < end; this.next++) {
            long at = p.at[this.next];
            pos.set(this.middle.getX() + BlockPos.getX(at), this.middle.getY() + BlockPos.getY(at), this.middle.getZ() + BlockPos.getZ(at));
            this.level.setBlock(pos, p.states[this.next], SET);
         }
         return this.next >= p.at.length;
      }
   }

   private static final Map<Integer, Job> JOBS = new HashMap<>();
   private static final Map<Integer, Boolean> STANDING = new HashMap<>();
   /** The cathedral or the island has been torn: it is laid again before the next fight. */
   static boolean broken;

   /** The block a hall's shapes are counted from: hunters' feet at the middle of its floor. */
   static BlockPos middle(ServerLevel level, int hall) {
      return new BlockPos(Pocket.centreX(level, hall > FLOORS ? hall - FLOORS : hall == THEATRE ? 10 : 20), Y, hall == VOID ? VOID_Z : 0);
   }

   /** Starts laying a hall, if it does not stand or is not being laid. */
   static void begin(ServerLevel level, int hall) {
      if (!STANDING.containsKey(hall) && !JOBS.containsKey(hall)) {
         JOBS.put(hall, new Job(level, middle(level, hall), hall));
      }
   }

   static boolean stands(int hall) {
      return STANDING.containsKey(hall);
   }

   /** Lays all that is left of a hall now. */
   static void finish(ServerLevel level, int hall) {
      begin(level, hall);
      Job job = JOBS.remove(hall);
      if (job != null) {
         job.lay(Integer.MAX_VALUE);
         STANDING.put(hall, true);
      }
   }

   /** One tick of every hall being laid; {@code ticks} is how long there is, so a ride never waits for its floor. */
   static void step(int hall, int ticks) {
      Job job = JOBS.get(hall);
      if (job == null || !job.plan.isDone()) {
         return;
      }
      int left = job.plan.join().at.length - job.next;
      if (job.lay(Math.max(800, left / Math.max(1, ticks) + 1))) {
         JOBS.remove(hall);
         STANDING.put(hall, true);
      }
   }

   /** The floor's place has been wiped: its halls are gone. */
   static void gone(int floor) {
      if (floor == 10) {
         STANDING.remove(THEATRE);
      } else if (floor == 20) {
         STANDING.remove(CATHEDRAL);
         STANDING.remove(VOID);
         JOBS.remove(VOID);
      } else {
         STANDING.remove(FLOORS + floor);
      }
   }

   /** Before a fight: what the last one broke is laid again, and the props stand where they belong. */
   static void ready(ServerLevel level, int floor) {
      int hall = of(floor);
      if (hall == 0 || hall > FLOORS) {
         return;
      }
      BlockPos m = middle(level, hall);
      for (HallProp prop : level.getEntitiesOfClass(HallProp.class, new net.minecraft.world.phys.AABB(m).inflate(100.0, 100.0, 100.0).expandTowards(0.0, 0.0, VOID_Z))) {
         if (prop.kind() != HallProp.CAR || prop.sent()) {
            prop.discard();
         }
      }
      if (hall == CATHEDRAL) {
         STANDING.remove(VOID);
         if (broken) {
            broken = false;
            STANDING.remove(CATHEDRAL);
            finish(level, CATHEDRAL);
         }
      }
      HallProp.place(level, hall, m.getX(), m.getY(), m.getZ(), 0);
   }

   /** One tick of the island being laid while its boss is still fought elsewhere. */
   static void tick() {
      if (JOBS.containsKey(VOID)) {
         step(VOID, 1200);
      }
   }

   static void reset() {
      JOBS.clear();
      STANDING.clear();
      PLANS.clear();
   }

   /** The floor's place: where hunters come in, where its boss stands, and all the room it may ever need. */
   static Pocket.Slot slot(ServerLevel level, int floor) {
      int hall = of(floor);
      finish(level, hall);
      BlockPos m = middle(level, hall);
      if (hall > FLOORS) {
         FloorPlan plan = FloorPlan.of(floor);
         BoundingBox room = plan.room();
         return new Pocket.Slot(floor, Pocket.Kind.HALL, room.moved(m.getX(), m.getY(), m.getZ()), m.offset(plan.entry()), m.offset(plan.heart()), List.of());
      }
      if (hall == THEATRE) {
         return new Pocket.Slot(floor, Pocket.Kind.HALL, new BoundingBox(m.getX() - 66, m.getY() - 8, m.getZ() - 66, m.getX() + 66, m.getY() + 112, m.getZ() + 66),
            m.offset(0, 0, 49), m.offset(0, 0, -6), List.of());
      }
      return new Pocket.Slot(floor, Pocket.Kind.HALL, new BoundingBox(m.getX() - 100, m.getY() - 62, m.getZ() - 66, m.getX() + 100, m.getY() + 190, m.getZ() + VOID_Z + 100),
         m.offset(0, 0, 38), m.offset(0, 0, -20), List.of());
   }
}
