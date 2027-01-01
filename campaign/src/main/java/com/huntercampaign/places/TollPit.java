package com.huntercampaign.places;

import com.huntercampaign.Campaign;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;

/**
 * The Toll Pit: a round slate quarry in the rise north-west of Threescore. docs/campaign/PIT.md has the plan. The hole is
 * {@link TollPitShape}, what stands in it {@link TollPitWorks}, the way in below {@link TollPitDrain}.
 */
public final class TollPit {
   /** The middle of the floor, on the land of seed 3220, and the height of the floor's own block. */
   static final BlockPos LAND = new BlockPos(-30250, 50, -3496);
   private static final int R = TollPitKit.R;

   /** What to lay down first where there is no land to dig into: nothing, a flat field, or a copy of the real rise. */
   enum Field {
      NONE, FLAT, HILL
   }

   /** The real rise, every eighth block, as heights over the floor: west to east, north to south. For tests. */
   private static final int[][] HILL = {
      {17, 12, 5, 2, 13, 18, 19, 29, 45, 48, 49, 52, 57, 71, 75, 76, 74, 68, 64, 61, 65},
      {12, 7, 7, 4, 16, 21, 22, 28, 40, 45, 49, 57, 61, 71, 74, 75, 73, 68, 65, 59, 61},
      {9, 7, 6, 12, 21, 32, 36, 41, 41, 45, 45, 53, 64, 73, 68, 71, 67, 67, 63, 59, 61},
      {5, 5, 4, 13, 20, 29, 38, 40, 40, 43, 44, 51, 69, 75, 71, 63, 63, 64, 59, 58, 60},
      {5, 5, 8, 13, 16, 16, 27, 33, 39, 41, 45, 57, 63, 73, 73, 61, 59, 63, 57, 57, 69},
      {6, 11, -6, 16, 19, 25, 29, 33, 39, 45, 59, 57, 60, 69, 69, 58, 59, 62, 57, 59, 84},
      {13, 17, 20, 25, 30, 34, 35, 33, 37, 48, 64, 63, 61, 70, 60, 53, 54, 56, 56, 61, 84},
      {18, 23, 28, 33, 34, 36, 38, 39, 46, 57, 60, 60, 57, 60, 53, 51, 53, 54, 54, 74, 87},
      {20, 21, 24, 35, 37, 39, 48, 44, 49, 57, 57, 54, 53, 54, 53, 49, 51, 59, 72, 77, 85},
      {20, 21, 23, 37, 38, 45, 45, 41, 50, 58, 54, 52, 51, 49, 45, 43, 45, 51, 51, 55, 67},
      {18, 22, 23, 34, 47, 41, 32, 35, 41, 49, 54, 52, 51, 48, 41, 36, 33, 37, 41, 38, 54},
      {19, 23, 24, 30, 35, 34, 35, 33, 32, 42, 51, 50, 51, 48, 36, 34, 30, 29, 36, 42, 50},
      {21, 24, 25, 29, 34, 34, 32, 33, 32, 51, 51, 50, 49, 48, 45, 34, 26, 26, 32, 37, 45},
      {18, 21, 23, 24, 23, 29, 30, 41, 49, 51, 50, 47, 47, 47, 37, 35, 35, 32, 31, 33, 33},
      {20, 19, 20, 21, 22, 25, 31, 46, 47, 47, 38, 40, 50, 28, 27, 32, 36, 33, 35, 33, 29},
      {18, 18, 19, 20, 21, 22, 24, 44, 40, 38, 35, 38, 37, 21, 20, 22, 29, 32, 26, 22, 21},
      {18, 18, 19, 21, 19, 19, 24, 41, 40, 34, 34, 34, 23, 18, 17, 17, 24, 24, 19, 17, 16},
      {18, 19, 19, 21, 20, 19, 21, 27, 35, 36, 33, 26, 20, 17, 18, 17, 16, 14, 14, 14, 14},
      {19, 19, 20, 19, 19, 18, 18, 21, 31, 41, 29, 25, 20, 18, 18, 17, 16, 15, 14, 14, 13},
      {19, 19, 19, 19, 18, 18, 17, 19, 25, 32, 30, 24, 20, 18, 17, 16, 15, 15, 14, 14, 13},
      {18, 17, 18, 19, 19, 19, 18, 19, 23, 27, 28, 26, 19, 17, 17, 16, 15, 14, 14, 13, 13},
   };

   private TollPit() {
   }

   static void init() {
      Places.ALL.put("pit", level -> build(level, LAND, Field.NONE));
   }

   /** Builds it; on land too low to hold it (a flat world) a field is laid first. Gives the count of blocks that changed. */
   static int build(ServerLevel level, BlockPos middle, Field field) {
      long start = System.nanoTime();
      Ground kept = level.getServer().overworld().getDataStorage().computeIfAbsent(Ground.FACTORY, "hunter_campaign_pit");
      if (kept.heights.length == 0 || !kept.middle.equals(middle)) {
         int floor = middle.getY();
         if (field == Field.NONE && ground(level, middle.getX() - 4, middle.getZ() + 54) < floor + 20) {
            field = Field.FLAT;
            floor = Math.max(level.getMinBuildHeight() - TollPitKit.DOWN + 2, ground(level, middle.getX(), middle.getZ()) - 35);
         }
         if (field != Field.NONE) {
            lay(level, middle, floor, field);
         }
         int[] heights = new int[TollPitKit.W * TollPitKit.W];
         for (int u = -R; u <= R; u++) {
            for (int v = -R; v <= R; v++) {
               heights[(u + R) * TollPitKit.W + v + R] = ground(level, middle.getX() + u, middle.getZ() + v);
            }
         }
         kept.middle = middle;
         kept.floor = floor;
         kept.heights = heights;
         kept.setDirty();
      }
      TollPitShape s = new TollPitShape(middle.getX(), middle.getZ(), kept.floor, kept.heights);
      s.plan();
      TollPitDrain drain = new TollPitDrain(s);
      drain.plan();
      s.dig();
      fell(level, s);
      new TollPitWorks(s).all();
      drain.build();
      s.hold(drain.side - 2, 12);
      s.hold(drain.side - 2, 13);
      for (int[][] them : new int[][][] {GUARDS, HANDS}) {
         for (int[] g : them) {
            s.hold(g[0], g[2]);
         }
      }
      for (int[] g : TollPitWorks.HIDES) {
         s.hold(g[0], g[1]);
      }
      s.dress();
      int changed = s.write(level);
      spots(level, s, drain);
      Campaign.LOG.info("[pit] built at {} {} {}: {} blocks changed, {} ms {}", s.ox, s.floor, s.oz, changed, (System.nanoTime() - start) / 1000000, changed < 21 ? s.last : "");
      if (changed > 0) {
         TollPitWater.darken(level, s);
         TollPitLight.again(level, s.ox - R, s.oz - R, s.ox + R, s.oz + R);
         stock(level, s);
      }
      return changed;
   }

   /** Trees on and close round the pit were felled long ago: stumps stay, nothing hangs in the air. */
   private static void fell(ServerLevel level, TollPitShape s) {
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (int u = -R; u <= R; u++) {
         for (int v = -R; v <= R; v++) {
            if (Math.hypot(u, v) > R - 1) {
               continue;
            }
            int top = s.top(u, v), high = level.getHeight(Heightmap.Types.WORLD_SURFACE, s.ox + u, s.oz + v) - s.floor;
            for (int h = top + 1; h <= Math.min(high, TollPitKit.UP); h++) {
               if (s.get(u, h, v) == null) {
                  BlockState there = level.getBlockState(p.set(s.ox + u, s.floor + h, s.oz + v));
                  if (there.is(BlockTags.LEAVES) || there.is(BlockTags.LOGS) || there.is(Blocks.VINE) || there.is(Blocks.BEE_NEST) || there.is(Blocks.SNOW) && h > top + 1) {
                     s.set(u, h, v, TollPitKit.AIR);
                  }
               }
            }
         }
      }
   }

   /** What the two chests hold. */
   private static void stock(ServerLevel level, TollPitShape s) {
      fill(level, s, 45, 19, 4, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD, 4), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ARROW, 16),
         new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 3), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TORCH, 8));
      fill(level, s, -29, 2, -15, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLDEN_APPLE), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD, 6),
         new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND));
      fill(level, s, 9, 5, -15, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_NUGGET, 23), new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.EMERALD, 4),
         new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.PAPER, 9));
   }

   private static void fill(ServerLevel level, TollPitShape s, int u, int h, int v, net.minecraft.world.item.ItemStack... what) {
      if (level.getBlockEntity(new BlockPos(s.ox + u, s.floor + h, s.oz + v)) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest && chest.isEmpty()) {
         for (int i = 0; i < what.length; i++) {
            chest.setItem(4 + i * 5, what[i]);
         }
      }
   }

   private static void spot(ServerLevel level, TollPitShape s, String name, double u, int h, double v, float yaw) {
      Spots.set(level, "pit." + name, new Vec3(s.ox + u + 0.5, s.floor + h + 1, s.oz + v + 0.5), yaw);
   }

   private static void spots(ServerLevel level, TollPitShape s, TollPitDrain drain) {
      spot(level, s, "road", 26, s.top(26, 77), 77, 110);
      spot(level, s, "gate", -4, 35, 57, 180);
      spot(level, s, "rim", 13, 35, 52, 145);
      spot(level, s, "drain", drain.mouth + 2, drain.high, 13, 90);
      spot(level, s, "crane", s.foot, s.top(s.foot, TollPitWorks.MAST), TollPitWorks.MAST, -90);
      spot(level, s, "crane.top", TollPitWorks.MAST - 2, TollPitWorks.DECK, TollPitWorks.MAST, -60);
      int[][] terraces = {{-29, 28, 40, 150}, {-35, 21, 0, 160}, {20, 14, -25, -130}, {19, 7, 21, 60}, {-20, 0, -3, -90}};
      for (int i = 0; i < terraces.length; i++) {
         spot(level, s, "terrace." + (i + 1), terraces[i][0], terraces[i][1], terraces[i][2], terraces[i][3]);
      }
      for (int i = 0; i < GUARDS.length; i++) {
         int[] g = GUARDS[i];
         spot(level, s, "guard." + (i + 1), g[0], g[1], g[2], g[3]);
      }
      for (int i = 0; i < TollPitWorks.HIDES.length; i++) {
         int[] g = TollPitWorks.HIDES[i];
         spot(level, s, "hide." + (i + 1), g[0], s.top(g[0], g[1]), g[1], g[2]);
      }
      for (int i = 0; i < HANDS.length; i++) {
         int[] g = HANDS[i];
         spot(level, s, "hand." + (i + 1), g[0], g[1], g[2], g[3]);
      }
      spot(level, s, "shed", 32, 14, -3, 90);
      spot(level, s, "cage", 30, 7, 12, 90);
      spot(level, s, "cage.door", 26, 7, 12, -90);
      spot(level, s, "weigher", -3, 7, 24, -90);
      spot(level, s, "counting", 6, 4, -11, 180);
      spot(level, s, "ledger", 6, 4, -16, 180);
      spot(level, s, "overseer", 36, 24, 13, 90);
      spot(level, s, "ruddock", 0, 0, 2, 0);
      spot(level, s, "wake", 15, 0, 5, 90);
      for (int i = 0; i < TollPitWorks.LOADS.length; i++) {
         spot(level, s, "slate." + (i + 1), TollPitWorks.LOADS[i][0], 0, TollPitWorks.LOADS[i][1], 0);
      }
   }

   /**
    * u, height, v, yaw. An odd one and the even one after it are a pair. Every second pair stands empty and at the whistle
    * all move on by one pair (foes/Watch), so: an even number of pairs, in a round, down by the road and up by the steps.
    */
   static final int[][] GUARDS = {
      {-6, 35, 56, 0}, {-9, 35, 47, 90}, {-34, 21, -4, 180}, {-28, 21, -22, -135}, {23, 7, 4, 30}, {29, 14, -3, 90}, {-19, 0, 1, -90}, {-26, 0, -5, -90},
      {-26, 7, 13, -60}, {-15, 7, 21, 60}, {19, 21, 37, 90}, {8, 21, 37, -90}, {42, 28, -7, 0}, {43, 28, 2, 180}, {30, 28, 40, 40}, {20, 28, 43, 90}};
   /** Where the twenty-two people of Threescore stand at their work: u, height, v, yaw. */
   static final int[][] HANDS = {
      {31, 14, -12, -90}, {31, 14, -10, -90}, {31, 14, -6, -90}, {33, 14, -12, 90}, {33, 14, -10, 90}, {33, 14, -6, 90}, {33, 14, -5, 90}, {31, 14, -4, 0}, {34, 14, -3, 90}, {31, 14, -7, -90},
      {3, 21, -35, 0}, {8, 21, -35, 0}, {12, 21, -35, 0}, {16, 14, -30, 180}, {4, 14, -28, 0}, {-13, 21, -36, 180}, {-16, 0, 8, 90}, {15, 0, -2, 180}, {17, 0, 8, 0}, {38, 21, 18, -90}, {30, 14, 21, -90}, {24, 28, 46, 0}};

   /** Takes the bars out of Marrit's cage where she has sawn at them. Building the Pit again puts them back. */
   public static void openCage(ServerLevel level) {
      Spots.Spot in = Spots.get(level, "pit.cage");
      if (in == null) {
         return;
      }
      BlockPos p = BlockPos.containing(in.at()).offset(-2, 0, 0);
      for (int v = 0; v <= 1; v++) {
         for (int h = 0; h <= 2; h++) {
            if (level.getBlockState(p.offset(0, h, v)).is(Blocks.IRON_BARS)) {
               level.destroyBlock(p.offset(0, h, v), false);
            }
         }
      }
   }

   static int floor(ServerLevel level) {
      Ground kept = level.getServer().overworld().getDataStorage().get(Ground.FACTORY, "hunter_campaign_pit");
      return kept == null ? LAND.getY() : kept.floor;
   }

   private static void lay(ServerLevel level, BlockPos middle, int floor, Field field) {
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (int u = -R - 2; u <= R + 2; u++) {
         for (int v = -R - 2; v <= R + 2; v++) {
            int h = field == Field.FLAT ? 35 : hill(u, v);
            for (int y = TollPitKit.DOWN - 1; y <= h; y++) {
               BlockState state = y == h ? Blocks.GRASS_BLOCK.defaultBlockState() : y > h - 4 ? Blocks.DIRT.defaultBlockState() : Blocks.STONE.defaultBlockState();
               level.setBlock(p.set(middle.getX() + u, floor + y, middle.getZ() + v), state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
         }
      }
   }

   private static int hill(int u, int v) {
      double x = Math.clamp((u + 80) / 8.0, 0, 19.999), y = Math.clamp((v + 80) / 8.0, 0, 19.999);
      int a = (int)x, b = (int)y;
      double f = x - a, g = y - b;
      return (int)Math.round((HILL[b][a] * (1 - f) + HILL[b][a + 1] * f) * (1 - g) + (HILL[b + 1][a] * (1 - f) + HILL[b + 1][a + 1] * f) * g);
   }

   /** The height of the topmost block of real ground: under trees, plants, snow and water. */
   static int ground(ServerLevel level, int x, int z) {
      level.getChunk(x >> 4, z >> 4);
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(x, level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1, z);
      while (p.getY() > level.getMinBuildHeight()) {
         BlockState state = level.getBlockState(p);
         if (!state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS) && !state.is(BlockTags.SNOW) && state.isSolidRender(level, p) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.DIRT_PATH)) {
            break;
         }
         p.move(0, -1, 0);
      }
      return p.getY();
   }

   /** The land as it was before the first build, so that a second one digs the same hole. */
   private static final class Ground extends SavedData {
      static final Factory<Ground> FACTORY = new Factory<>(Ground::new, Ground::load);
      BlockPos middle = BlockPos.ZERO;
      int floor;
      int[] heights = {};

      static Ground load(CompoundTag tag, HolderLookup.Provider lookup) {
         Ground ground = new Ground();
         ground.middle = BlockPos.of(tag.getLong("middle"));
         ground.floor = tag.getInt("floor");
         ground.heights = tag.getIntArray("heights");
         return ground;
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
         tag.putLong("middle", this.middle.asLong());
         tag.putInt("floor", this.floor);
         tag.putIntArray("heights", this.heights);
         return tag;
      }
   }
}
