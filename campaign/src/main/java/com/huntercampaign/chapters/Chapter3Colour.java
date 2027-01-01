package com.huntercampaign.chapters;

import com.sololeveling.Fx;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * Colour going out of a place and coming back into it. Nothing is stored: the plan of Madder says what every block is, and two
 * tables say what it is without its colour (the cellar) and with it (the town). The change runs outwards from a point.
 */
final class Chapter3Colour {
   /** Takes the colour: what a block of the cellar becomes. */
   private static final Map<Block, Block> DRAINED = new HashMap<>();
   /** Gives it back: what a white block of the town was. */
   private static final Map<Block, Block> ALIVE = new HashMap<>();
   private static final Block[] DYED = {Blocks.RED_WOOL, Blocks.BLUE_WOOL, Blocks.YELLOW_WOOL, Blocks.RED_WOOL, Blocks.GREEN_WOOL, Blocks.ORANGE_WOOL, Blocks.PURPLE_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.RED_WOOL, Blocks.CYAN_WOOL, Blocks.MAGENTA_WOOL};

   static {
      for (Block wool : List.of(Blocks.RED_WOOL, Blocks.ORANGE_WOOL, Blocks.PINK_WOOL, Blocks.MAGENTA_WOOL, Blocks.BLUE_WOOL, Blocks.LIGHT_BLUE_WOOL, Blocks.CYAN_WOOL, Blocks.PURPLE_WOOL, Blocks.YELLOW_WOOL, Blocks.LIME_WOOL, Blocks.GREEN_WOOL)) {
         DRAINED.put(wool, Blocks.WHITE_WOOL);
      }
      for (Block deep : List.of(Blocks.RED_CONCRETE, Blocks.BLUE_CONCRETE, Blocks.YELLOW_CONCRETE)) {
         DRAINED.put(deep, Blocks.WHITE_CONCRETE);
      }
      for (Block top : List.of(Blocks.RED_STAINED_GLASS, Blocks.BLUE_STAINED_GLASS, Blocks.YELLOW_STAINED_GLASS)) {
         DRAINED.put(top, Blocks.WHITE_STAINED_GLASS);
      }
      DRAINED.put(Blocks.BRICKS, Blocks.DIORITE);
      DRAINED.put(Blocks.TERRACOTTA, Blocks.POLISHED_DIORITE);
      DRAINED.put(Blocks.DARK_OAK_PLANKS, Blocks.POLISHED_ANDESITE);
      DRAINED.put(Blocks.DARK_OAK_LOG, Blocks.QUARTZ_PILLAR);
      DRAINED.put(Blocks.STRIPPED_DARK_OAK_LOG, Blocks.QUARTZ_PILLAR);
      DRAINED.put(Blocks.STRIPPED_SPRUCE_LOG, Blocks.QUARTZ_PILLAR);
      DRAINED.put(Blocks.DARK_OAK_SLAB, Blocks.POLISHED_DIORITE_SLAB);
      DRAINED.put(Blocks.STONE_BRICKS, Blocks.DIORITE);
      DRAINED.put(Blocks.MUD_BRICKS, Blocks.CALCITE);
      DRAINED.put(Blocks.POLISHED_BLACKSTONE, Blocks.LIGHT_GRAY_CONCRETE);
      DRAINED.put(Blocks.WHITE_TERRACOTTA, Blocks.CALCITE);

      ALIVE.put(Blocks.WHITE_CONCRETE_POWDER, Blocks.GRASS_BLOCK);
      ALIVE.put(Blocks.LIGHT_GRAY_CONCRETE_POWDER, Blocks.GRASS_BLOCK);
      ALIVE.put(Blocks.CLAY, Blocks.GRASS_BLOCK);
      ALIVE.put(Blocks.WHITE_TERRACOTTA, Blocks.GRASS_BLOCK);
      ALIVE.put(Blocks.DEAD_TUBE_CORAL, Blocks.POPPY);
      ALIVE.put(Blocks.DEAD_FIRE_CORAL, Blocks.POPPY);
      ALIVE.put(Blocks.POLISHED_DIORITE_STAIRS, Blocks.BRICK_STAIRS);
      ALIVE.put(Blocks.DIORITE_STAIRS, Blocks.GRANITE_STAIRS);
      ALIVE.put(Blocks.POLISHED_DIORITE_SLAB, Blocks.BRICK_SLAB);
      ALIVE.put(Blocks.POLISHED_DIORITE, Blocks.BRICKS);
      ALIVE.put(Blocks.DIORITE, Blocks.PACKED_MUD);
      ALIVE.put(Blocks.ANDESITE, Blocks.COBBLESTONE);
      ALIVE.put(Blocks.POLISHED_ANDESITE, Blocks.MUD_BRICKS);
      ALIVE.put(Blocks.STRIPPED_BIRCH_LOG, Blocks.DARK_OAK_LOG);
      ALIVE.put(Blocks.BIRCH_WOOD, Blocks.STRIPPED_SPRUCE_WOOD);
      ALIVE.put(Blocks.QUARTZ_PILLAR, Blocks.DARK_OAK_LOG);
      ALIVE.put(Blocks.SMOOTH_STONE, Blocks.SPRUCE_PLANKS);
      ALIVE.put(Blocks.QUARTZ_STAIRS, Blocks.SPRUCE_STAIRS);
      ALIVE.put(Blocks.QUARTZ_SLAB, Blocks.SPRUCE_SLAB);
      ALIVE.put(Blocks.IRON_BARS, Blocks.DARK_OAK_FENCE);
      ALIVE.put(Blocks.IRON_TRAPDOOR, Blocks.SPRUCE_TRAPDOOR);
      ALIVE.put(Blocks.COBWEB, Blocks.OAK_LEAVES);
   }

   /** One change under way: the blocks by how far they are from where it began. */
   private static final class Wave {
      final ServerLevel level;
      final List<BlockPos> at = new ArrayList<>();
      final List<BlockState> to = new ArrayList<>();
      final double[] far;
      final Integer[] order;
      final double speed;
      final int hue;
      double gone;
      int next;

      Wave(ServerLevel level, List<BlockPos> at, List<BlockState> to, Vec3 from, double speed, int hue) {
         this.level = level;
         this.far = new double[at.size()];
         this.order = new Integer[at.size()];
         for (int i = 0; i < this.far.length; i++) {
            this.far[i] = Math.sqrt(at.get(i).distToCenterSqr(from)) + 2.0 * Chapter3Kit.chance(at.get(i).getX(), at.get(i).getY(), at.get(i).getZ());
            this.order[i] = i;
         }
         Arrays.sort(this.order, Comparator.comparingDouble(i -> this.far[i]));
         this.at.addAll(at);
         this.to.addAll(to);
         this.speed = speed;
         this.hue = hue;
      }

      boolean tick() {
         this.gone += this.speed;
         int sparks = 0, most = 2600;
         while (this.next < this.order.length && this.far[this.order[this.next]] <= this.gone && most-- > 0) {
            int i = this.order[this.next++];
            BlockPos p = this.at.get(i);
            if (this.level.isLoaded(p)) {
               swap(this.level, p, this.to.get(i));
               if (sparks < 14 && this.level.random.nextInt(9) == 0) {
                  sparks++;
                  this.level.sendParticles(dust(this.hue < 0 ? hue(p) : this.hue, 1.1F), p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 2, 0.4, 0.4, 0.4, 0.0);
               }
            }
         }
         return this.next >= this.order.length;
      }
   }

   private static final List<Wave> WAVES = new ArrayList<>();

   /** The same change as the cloths see it: each of them asks whether it has come as far as them. */
   private record Tide(boolean before, boolean white, Vec3 from, long since, double speed) {
   }

   /** The cellar's three vats and the town; null: as it was built. */
   private static final Tide[] TIDES = new Tide[4];

   static boolean white(ServerLevel level, int zone, Vec3 at) {
      Tide one = TIDES[zone];
      if (one == null) {
         return zone == Chapter3Cloth.TOWN && !Chapter3Ground.of(level).coloured;
      }
      return one.speed <= 0.0 || at.distanceTo(one.from) <= (level.getGameTime() - one.since) * one.speed ? one.white : one.before;
   }

   private static void tide(ServerLevel level, int zone, boolean white, Vec3 from, double speed) {
      boolean before = TIDES[zone] == null ? zone == Chapter3Cloth.TOWN : TIDES[zone].white;
      TIDES[zone] = new Tide(before, white, from, level.getGameTime(), speed);
   }

   static void forget() {
      WAVES.clear();
      Arrays.fill(TIDES, null);
   }


   private Chapter3Colour() {
   }

   static DustParticleOptions dust(int color, float size) {
      return new DustParticleOptions(new Vector3f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F), size);
   }

   private static int hue(BlockPos p) {
      int[] all = {0xC8323C, 0x3C6EC8, 0xE6B428, 0x50A046, 0xC864A0};
      return all[Math.floorMod(p.getX() * 7 + p.getY() * 3 + p.getZ(), all.length)];
   }

   /** What stands there now is changed only if it is the plan's block in one of its two forms: nobody's own building is touched. */
   private static void swap(ServerLevel level, BlockPos p, BlockState to) {
      BlockState now = level.getBlockState(p);
      if (now.getBlock() == to.getBlock() || !(DRAINED.containsKey(now.getBlock()) || DRAINED.containsValue(now.getBlock()) || ALIVE.containsKey(now.getBlock()) || ALIVE.containsValue(now.getBlock()) || Arrays.asList(DYED).contains(now.getBlock()) || now.is(Blocks.WHITE_WOOL))) {
         return;
      }
      // joined as the one that stands there is
      BlockState set = to.getBlock() instanceof LeavesBlock || now.getBlock() instanceof LeavesBlock ? to : to.getBlock().withPropertiesOf(now);
      level.setBlock(p, set, Chapter3Kit.QUIET);
   }

   static void tick() {
      WAVES.removeIf(Wave::tick);
   }

   static boolean busy() {
      return !WAVES.isEmpty();
   }

   private static boolean cellar(BlockPos p) {
      return p.getY() <= -6 && p.getY() >= Chapter3Place.CF - 2 && p.getX() >= Chapter3Place.CX - Chapter3Place.CL - 1 && p.getX() <= Chapter3Place.CX + Chapter3Place.CL + 1;
   }

   private static BlockState alive(BlockState s, BlockPos p) {
      if (s.is(Blocks.WHITE_WOOL) || s.is(Blocks.WHITE_CARPET)) {
         int cloth = Math.floorDiv(p.getX(), 4) * 31 + Math.floorDiv(p.getZ(), 4) * 17 + Math.floorDiv(p.getY(), 6) * 5;
         Block b = DYED[Math.floorMod((int)(Chapter3Kit.chance(cloth, 3, 9) * 997), DYED.length)];
         return s.is(Blocks.WHITE_WOOL) ? b.defaultBlockState() : Blocks.RED_CARPET.defaultBlockState();
      }
      Block to = ALIVE.get(s.getBlock());
      if (to == null) {
         return null;
      }
      if (to == Blocks.POPPY) {
         double c = Chapter3Kit.chance(p.getX(), 5, p.getZ());
         return (c < 0.4 ? Blocks.POPPY : c < 0.6 ? Blocks.CORNFLOWER : c < 0.75 ? Blocks.DANDELION : Blocks.SHORT_GRASS).defaultBlockState();
      }
      return to instanceof LeavesBlock ? to.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true) : to.withPropertiesOf(s);
   }

   /** The cellar, or the part of it that belongs to one vat (-1: all): drained or whole. speed 0: at once. */
   static void cellar(ServerLevel level, int zone, boolean drained, Vec3 from, double speed) {
      for (int i = 0; i < 3; i++) {
         if (zone < 0 || zone == i) {
            tide(level, i, drained, from, speed);
         }
      }
      Chapter3Kit plan = Chapter3Place.draw(level);
      List<BlockPos> at = new ArrayList<>();
      List<BlockState> to = new ArrayList<>();
      plan.plan.forEach((key, s) -> {
         BlockPos p = BlockPos.of(key);
         Block white = DRAINED.get(s.getBlock());
         if (white != null && cellar(p) && (zone < 0 || Chapter3Place.zone(p.getX(), p.getZ()) == zone)) {
            at.add(p.offset(plan.o));
            to.add(drained ? white.withPropertiesOf(s) : s);
         }
      });
      run(level, at, to, from, speed, drained ? 0xE8E4DC : -1);
   }

   /** The whole town gets its colours back, for good. */
   static void town(ServerLevel level, Vec3 from, double speed) {
      tide(level, Chapter3Cloth.TOWN, false, from, speed);
      Chapter3Ground.of(level).coloured = true;
      Chapter3Ground.of(level).setDirty();
      Chapter3Kit plan = Chapter3Place.draw(level);
      List<BlockPos> at = new ArrayList<>();
      List<BlockState> to = new ArrayList<>();
      plan.plan.forEach((key, s) -> {
         BlockPos p = BlockPos.of(key);
         // under the ground nobody sees it
         if (p.getY() > -3 && !cellar(p) && !(p.getY() < 0 && !plan.free(p.getX(), p.getY() + 1, p.getZ()))) {
            BlockState alive = alive(s, p);
            if (alive != null) {
               at.add(p.offset(plan.o));
               to.add(alive);
            }
         }
      });
      run(level, at, to, from, speed, -1);
   }

   private static void run(ServerLevel level, List<BlockPos> at, List<BlockState> to, Vec3 from, double speed, int hue) {
      if (speed <= 0.0) {
         for (int i = 0; i < at.size(); i++) {
            swap(level, at.get(i), to.get(i));
         }
         return;
      }
      WAVES.add(new Wave(level, at, to, from, speed, hue));
   }

   /** After building anew: as far along as the world already was. */
   static void again(ServerLevel level) {
      forget();
      Chapter3Ground land = Chapter3Ground.of(level);
      if (land.coloured) {
         town(level, Vec3.ZERO, 0.0);
      }
      Chapter3Place.drain(level, land.drain);
   }

   static void burst(ServerLevel level, Vec3 at, int color, int many, double wide) {
      level.sendParticles(dust(color, 1.6F), at.x, at.y, at.z, many, wide, wide * 0.7, wide, 0.05);
      Fx.shards(level, at.x, at.y, at.z, many / 4, wide * 0.5, 0.12, color);
   }
}
