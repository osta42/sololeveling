package com.hollowcrown;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The Cistern Deep (docs/overhaul/WASTELAND.md, section 6): a round well-house and four chimneys in a sunken yard, and under them a vaulted
 * hall that still holds water. A walk leads round it to six rooms. Three levers there let the water out, a block of its height each, and with
 * the last the gate on the hall's floor opens, to the sluice.
 *
 * <p>The levers in the world are all that is remembered: how high the water stands and whether the gate is shut follows from them
 * ({@link #seen}), also after a restart in the middle of it.
 */
final class WasteSiteCisternDeep extends WasteSite {
   private static final Direction N = Direction.NORTH, E = Direction.EAST, S = Direction.SOUTH, W = Direction.WEST;
   /** Under the ground: the walk's floor, the hall's floor. Over the hall's floor: where the vault springs. */
   private static final int WALK = 18, FLOOR = 22, SPRING = 8, WATER = 3;
   /** The well's middle, west of the hall; its stair turns twice, nine blocks a turn, and begins just past the north door. */
   private static final int WELL = -35, TURN = 9;
   private static final double START = -0.18, LANDING = 0.86;
   /** The rooms along both sides: their middles. x of the gate. */
   private static final int[] ROOMS = {-19, 0, 19};
   private static final int GATE = 25;
   /** The three levers: x, z. All two blocks over the walk. */
   private static final int[][] LEVERS = {{-19, -20}, {19, -20}, {0, 20}};
   private static final String STROKES = "hc_cistern_strokes";

   WasteSiteCisternDeep() {
      super("cistern-deep");
   }

   @Override
   Waste.Rank rank() {
      return Waste.Rank.MAJOR;
   }

   /** A shallow yard, sunk so that the rain of a whole land once ran into it. */
   @Override
   double ground(double dx, double dz, double land) {
      double s = Terrain.smooth(41, 72, Math.hypot(dx, dz));
      return (Math.floor(this.middle()) - 1.9) * (1 - s) + land * s;
   }

   @Override
   List<Guards> companies() {
      return List.of(new Guards(true, WasteHostiles.BLIND, WasteHostiles.BLIND, WasteHostiles.BLIND),
            new Guards(true, WasteHostiles.GHOUL, WasteHostiles.GHOUL, WasteHostiles.DECREPIT),
            new Guards(true, WasteHostiles.THRASHER, WasteHostiles.DECREPIT, WasteHostiles.DECREPIT),
            new Guards(true, WasteHostiles.ELITES[Waste.CHANNELS], WasteHostiles.REVENANT));
   }

   // ---- the water

   /** Every column of the hall that holds water, those by the gate last. */
   private static final List<int[]> BASIN = new ArrayList<>();

   static {
      for (int x = -24; x <= 24; x++) {
         for (int z = -8; z <= 8; z++) {
            if (!pillar(x, z)) {
               BASIN.add(new int[] {x, z});
            }
         }
      }
      BASIN.sort(Comparator.comparingInt(c -> c[0]));
   }

   private static boolean pillar(int x, int z) {
      int px = Math.abs(x - Math.round(x / 8F) * 8), pz = Math.abs(Math.abs(z) - 4);
      return px + pz <= 1;
   }

   /** The hall's floor in the world. */
   int floor() {
      return Terrain.height(this.x, this.z) - FLOOR;
   }

   BlockPos lever(int i) {
      return new BlockPos(this.x + LEVERS[i][0], this.floor() + FLOOR - WALK + 2, this.z + LEVERS[i][1]);
   }

   /** How many levers are down, or -1 while not all of the hall is loaded. */
   int down(ServerLevel level) {
      for (int cx = this.x - 24 >> 4; cx <= this.x + GATE >> 4; cx++) {
         for (int cz = this.z - 20 >> 4; cz <= this.z + 20 >> 4; cz++) {
            if (level.getChunkSource().getChunkNow(cx, cz) == null) {
               return -1;
            }
         }
      }
      int n = 0;
      for (int i = 0; i < 3; i++) {
         BlockState s = level.getBlockState(this.lever(i));
         n += s.is(Blocks.LEVER) && s.getValue(LeverBlock.POWERED) ? 1 : 0;
      }
      return n;
   }

   /** The layer being let out, counted from the hall's floor, and how far it has got; 0 for none. */
   int layer, at;

   /** The highest layer over what the levers allow that still has water at its end, or 0. */
   private int next(ServerLevel level, int down) {
      for (int y = WATER; y > WATER - down; y--) {
         for (int i = BASIN.size() - 5; i < BASIN.size(); i++) {
            if (!level.getFluidState(this.cell(i, y)).isEmpty()) {
               return y;
            }
         }
      }
      return 0;
   }

   /** How many blocks of water a layer still has. */
   int wet(ServerLevel level, int y) {
      int n = 0;
      for (int i = 0; i < BASIN.size(); i++) {
         n += level.getFluidState(this.cell(i, y)).isEmpty() ? 0 : 1;
      }
      return n;
   }

   private BlockPos cell(int i, int y) {
      return new BlockPos(this.x + BASIN.get(i)[0], this.floor() + y, this.z + BASIN.get(i)[1]);
   }

   /** One tick of the water going out: a layer takes about five seconds. No neighbour is woken, so nothing flows back. */
   private void sink(ServerLevel level) {
      if (this.down(level) < 0) {
         this.layer = 0;
         return;
      }
      int quiet = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
      for (int n = 0; n < 8 && this.at < BASIN.size(); n++, this.at++) {
         BlockPos pos = this.cell(this.at, this.layer);
         BlockState s = level.getBlockState(pos);
         if (s.hasProperty(BlockStateProperties.WATERLOGGED)) {
            level.setBlock(pos, s.setValue(BlockStateProperties.WATERLOGGED, false), quiet);
         } else if (s.is(Blocks.WATER)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), quiet);
         }
      }
      if (level.getGameTime() % 12 == 0) {
         BlockPos by = this.cell(Math.min(this.at, BASIN.size() - 1), this.layer);
         level.playSound(null, by, SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, SoundSource.BLOCKS, 2, 0.7F);
         level.sendParticles(ParticleTypes.SPLASH, by.getX() + 0.5, by.getY() + 0.6, this.z + 0.5, 30, 0.5, 0.1, 5, 0);
      }
      if (this.at >= BASIN.size()) {
         this.layer = 0;
      }
   }

   boolean shut(ServerLevel level) {
      return level.getBlockState(new BlockPos(this.x + GATE, this.floor() + 1, this.z)).is(Blocks.WAXED_OXIDIZED_CUT_COPPER);
   }

   @Override
   void seen(ServerLevel level) {
      int down = this.down(level);
      if (down < 0) {
         return;
      }
      this.strokes(level);
      if (this.layer > 0) {
         return;
      }
      int next = this.next(level, down);
      if (next > 0) {
         this.layer = next;
         this.at = 0;
      } else if (down == 3 && this.shut(level)) {
         for (int y = 1; y <= 3; y++) {
            for (int z = -1; z <= 1; z++) {
               BlockPos pos = new BlockPos(this.x + GATE, this.floor() + y, this.z + z);
               if (level.getBlockState(pos).is(Blocks.WAXED_OXIDIZED_CUT_COPPER)) {
                  level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
               }
            }
         }
         BlockPos mid = new BlockPos(this.x + GATE, this.floor() + 2, this.z);
         level.playSound(null, mid, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 3, 0.5F);
         level.sendParticles(ParticleTypes.CLOUD, mid.getX() + 0.5, mid.getY(), mid.getZ() + 0.5, 30, 0.3, 1, 1, 0.02);
      }
   }

   /** Each lever goes down once and stays: the water does not come back. */
   @Override
   boolean used(ServerLevel level, ServerPlayer player, BlockPos at, BlockState state) {
      for (int i = 0; i < 3; i++) {
         if (state.is(Blocks.LEVER) && at.equals(this.lever(i))) {
            if (state.getValue(LeverBlock.POWERED)) {
               player.displayClientMessage(Component.translatable("waste_cistern_deep.wheel.down"), true);
               return true;
            }
            level.setBlock(at, state.setValue(LeverBlock.POWERED, true), Block.UPDATE_ALL);
            level.playSound(null, at, SoundEvents.LEVER_CLICK, SoundSource.BLOCKS, 1, 0.5F);
            level.playSound(null, at, SoundEvents.IRON_TRAPDOOR_OPEN, SoundSource.BLOCKS, 1.5F, 0.6F);
            int down = Math.max(1, this.down(level));
            for (ServerPlayer p : level.players()) {
               if (Math.hypot(p.getX() - this.x, p.getZ() - this.z) < this.reach && p.getY() < this.floor() + FLOOR) {
                  p.displayClientMessage(Component.translatable("waste_cistern_deep.wheel." + down), true);
               }
            }
            return true;
         }
      }
      return false;
   }

   /** Whether this block belongs to the gate that the levers open: the check on paper takes it as open. */
   @Override
   boolean gate(int dx, int y, int dz) {
      int up = y - this.floor();
      return dx == GATE && Math.abs(dz) <= 1 && up >= 1 && up <= 3;
   }

   /** The strokes on the sluice's wall: writing, since no block is thin enough. Set again if they are gone. */
   private void strokes(ServerLevel level) {
      BlockPos at = new BlockPos(this.x + 36, this.floor() + 3, this.z - 7);
      if (!level.isPositionEntityTicking(at) || level.getPlayers(p -> p.blockPosition().closerThan(at, 60)).isEmpty()
            || !level.getEntitiesOfClass(Display.TextDisplay.class, new AABB(at).inflate(3), e -> e.getTags().contains(STROKES)).isEmpty()) {
         return;
      }
      MutableComponent text = Component.empty();
      for (int five = 0; five < 12; five++) {
         text.append(Component.literal("||||").withStyle(s -> s.withStrikethrough(true))).append(Component.literal(five % 5 == 4 ? "\n" : "  "));
      }
      text.append(Component.literal("|"));
      CompoundTag tag = new CompoundTag();
      tag.putString("text", Component.Serializer.toJson(text, level.registryAccess()));
      tag.putInt("background", 0);
      tag.putInt("line_width", 400);
      tag.putString("alignment", "left");
      Display.TextDisplay shown = EntityType.TEXT_DISPLAY.create(level);
      CompoundTag all = shown.saveWithoutId(new CompoundTag());
      all.merge(tag);
      CompoundTag form = all.getCompound("transformation");
      net.minecraft.nbt.ListTag scale = new net.minecraft.nbt.ListTag();
      for (int i = 0; i < 3; i++) {
         scale.add(net.minecraft.nbt.FloatTag.valueOf(4));
      }
      form.put("scale", scale);
      all.put("transformation", form);
      shown.load(all);
      shown.moveTo(at.getX() + 0.5, at.getY() - 0.4, at.getZ() + 0.03, 0, 0);
      shown.addTag(STROKES);
      level.addFreshEntity(shown);
   }

   @EventBusSubscriber(modid = HollowCrown.MODID)
   static final class Water {
      private Water() {
      }

      @SubscribeEvent
      static void onLevelTick(LevelTickEvent.Post event) {
         if (event.getLevel() instanceof ServerLevel level && WasteHostiles.ours(level) && Places.of("cistern-deep") instanceof WasteSiteCisternDeep c && c.layer > 0) {
            c.sink(level);
         }
      }
   }

   // ---- building

   private static BlockState hang(Block lantern) {
      return lantern.defaultBlockState().setValue(LanternBlock.HANGING, true);
   }

   @Override
   void build(WasteKit k) {
      int g = k.y0, f = g - FLOOR, w = g - WALK;
      WasteKit.Stuff dry = k.worn(Blocks.STONE_BRICKS, Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS);
      WasteKit.Stuff damp = k.worn(Blocks.PRISMARINE_BRICKS, Blocks.DARK_PRISMARINE, Blocks.MOSSY_STONE_BRICKS, Blocks.MOSSY_COBBLESTONE, Blocks.PRISMARINE);
      WasteKit.Stuff ribs = k.worn(Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.CRACKED_DEEPSLATE_BRICKS);
      // old damp climbs a little way up every wall, higher here and lower there
      WasteKit.Stuff wall = (x, y, z) -> (y <= w + 1.2 + 3 * k.noise(x, z, 5, 61) + 0.8 * k.chance(x, y, z) ? damp : dry).at(x, y, z);
      this.yard(k, g, dry, damp);
      this.hall(k, f, w, wall, dry, damp, ribs);
      for (int side = -1; side <= 1; side += 2) {
         for (int i = 0; i < 3; i++) {
            this.shell(k, ROOMS[i], side, w, wall);
         }
      }
      this.furnish(k, w);
      this.sluice(k, f, wall, damp);
      this.well(k, g, w, wall, dry);
      for (int x = -12; x <= 12; x += 24) {
         for (int z = -8; z <= 8; z += 16) {
            this.chimney(k, g, x, z, dry);
         }
      }
      k.guard(0, -10, w + 1, -10);
      k.guard(0, 8, w + 1, 10);
      k.guard(0, 26, w + 1, -4);
      k.guard(1, -3, w + 1, -15);
      k.guard(1, 4, w + 1, -15);
      k.guard(1, 5, w + 1, -19);
      k.guard(2, 16, w + 1, 16);
      k.guard(2, 21, w + 1, 15);
      k.guard(2, 22, w + 1, 18);
      k.guard(3, 38, f + 1, 1);
      k.guard(3, 34, f + 1, 4);
      k.drifts(0.8);
   }

   /** The yard: paving in patches, four dry runnels to the chimneys' feet, a crane and what was left beside it. */
   private void yard(WasteKit k, int g, WasteKit.Stuff dry, WasteKit.Stuff damp) {
      WasteKit.Stuff paving = k.worn(Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.CRACKED_STONE_BRICKS, Blocks.GRAVEL);
      for (int x = -45; x <= 45; x++) {
         for (int z = -45; z <= 45; z++) {
            double r = Math.hypot(x, z);
            if (r > 45) {
               continue;
            }
            int y = k.g(x, z);
            boolean kerb = Math.abs(r - 40) < 0.7;
            if (kerb && k.noise(x, z, 7, 62) < 0.35) {
               k.set(x, y, z, dry);
               k.set(x, y + 1, z, WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
            } else if (r < 40 && k.noise(x, z, 9, 63) + 0.3 * k.chance(x, 3, z) > -0.4 + 0.75 * r / 40) {
               k.set(x, y, z, paving);
               k.set(x, y + 1, z, WasteKit.AIR);
               k.keep(x, z);
            }
            // the runnels go straight out between the chimneys
            boolean run = r > 5 && r < 39 && (Math.abs(x) <= 1 || Math.abs(z) <= 1 && x > 0);
            if (run && y == g) {
               boolean bed = Math.min(Math.abs(x), Math.abs(z)) == 0;
               k.set(x, y, z, bed ? WasteKit.AIR : dry.at(x, y, z));
               k.set(x, y - 1, z, damp);
               k.set(x, y + 1, z, WasteKit.AIR);
               k.keep(x, z);
               if (bed && k.chance(x, 5, z) < 0.6) {
                  k.set(x, y, z, WasteKit.layers(false, 2 + (int) (4 * k.chance(x, 6, z))));
               }
            }
         }
      }
      // the grating in the middle where they meet
      for (int x = -4; x <= 4; x++) {
         for (int z = -4; z <= 4; z++) {
            double r = Math.hypot(x, z);
            if (r < 4.5) {
               k.keep(x, z);
               k.set(x, g, z, r > 3.3 ? dry.at(x, g, z) : Blocks.WAXED_OXIDIZED_COPPER_GRATE.defaultBlockState());
               k.set(x, g - 1, z, r > 3.3 ? dry : WasteKit.of(Blocks.DARK_PRISMARINE));
               if (r > 3.3) {
                  k.set(x, g + 1, z, WasteKit.slab(Blocks.PRISMARINE_BRICK_SLAB, false));
               }
            }
         }
      }
      // a crane that lifted the gratings: two legs, a long arm, its hook still down
      k.foot(18, 20, g + 1, dry);
      k.foot(24, 20, g + 1, dry);
      k.beam(18, g + 2, 20, 21, g + 10, 20, Blocks.STRIPPED_SPRUCE_LOG);
      k.beam(24, g + 2, 20, 21, g + 10, 20, Blocks.STRIPPED_SPRUCE_LOG);
      k.beam(21, g + 1, 28, 21, g + 12, 13, Blocks.SPRUCE_LOG);
      k.box(20, g, 27, 22, g + 1, 29, dry);
      for (int y = g + 7; y <= g + 11; y++) {
         k.set(21, y, 13, Blocks.CHAIN);
      }
      k.set(21, g + 6, 13, Blocks.WAXED_WEATHERED_COPPER_GRATE);
      // two water carts, one on its side, and the barrels off it
      for (int c = 0; c < 2; c++) {
         int cx = -14 + 9 * c, cz = 25 + 3 * c, cy = k.g(cx, cz);
         for (int x = 0; x <= 4; x++) {
            for (int z = 0; z <= 2; z++) {
               k.set(cx + x, cy + (c == 0 ? 2 : 1), cz + z, x == 4 && z != 1 ? WasteKit.AIR : WasteKit.slab(Blocks.SPRUCE_SLAB, false));
            }
         }
         if (c == 0) {
            for (int x = 1; x <= 3; x += 2) {
               for (int z = -1; z <= 3; z += 4) {
                  k.set(cx + x, cy + 1, cz + z, Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, z < 0 ? N : S));
                  k.set(cx + x, cy + 1, cz + (z < 0 ? 0 : 2), Blocks.SPRUCE_LOG);
               }
            }
            k.set(cx + 1, cy + 3, cz + 1, Blocks.BARREL);
            k.set(cx + 2, cy + 3, cz + 1, Blocks.BARREL);
         } else {
            k.foot(cx + 6, cz, k.g(cx + 6, cz) + 1, WasteKit.of(Blocks.BARREL));
            k.foot(cx + 6, cz + 2, k.g(cx + 6, cz + 2) + 1, WasteKit.of(Blocks.BARREL));
         }
      }
   }

   private static double arc(double t) {
      return Math.sqrt(Math.max(0, 1 - (1 - t) * (1 - t)));
   }

   /** How high over the hall's floor the vault is open here. */
   private static int vault(int x, int z) {
      double u = Math.abs(x - Math.round(x / 8F) * 8) / 4.0, az = Math.abs(z), v = az <= 8 ? Math.abs(az - 4) / 4.0 : Math.max(0, 12 - az) / 4.0;
      return SPRING + (int) Math.round(4 * Math.max(arc(u), arc(v)));
   }

   private void hall(WasteKit k, int f, int w, WasteKit.Stuff wall, WasteKit.Stuff dry, WasteKit.Stuff damp, WasteKit.Stuff ribs) {
      WasteKit.Stuff bed = k.worn(Blocks.PRISMARINE_BRICKS, Blocks.DARK_PRISMARINE, Blocks.PRISMARINE, Blocks.CLAY, Blocks.GRAVEL);
      for (int x = -29; x <= 29; x++) {
         for (int z = -13; z <= 13; z++) {
            boolean inside = Math.abs(x) <= 27 && Math.abs(z) <= 11, basin = Math.abs(x) <= 24 && Math.abs(z) <= 8, post = basin && pillar(x, z);
            int top = inside ? vault(x, z) : 0;
            boolean rib = x % 8 == 0 || Math.abs(z) == 4;
            for (int up = -1; up <= SPRING + 6; up++) {
               int y = f + up;
               if (!inside || up > top) {
                  k.set(x, y, z, inside && up == top + 1 && rib ? ribs : inside && up > top ? dry : wall);
               } else if (post) {
                  boolean band = up == WATER + 1 || up == SPRING;
                  k.set(x, y, z, band ? WasteKit.of(Blocks.CHISELED_STONE_BRICKS) : wall);
               } else if (basin) {
                  k.set(x, y, z, up <= 0 ? bed.at(x, y, z) : up <= WATER ? Blocks.WATER.defaultBlockState() : WasteKit.AIR);
               } else if (y <= w) {
                  // the walk: a kerb of dark stone to the water
                  boolean kerb = Math.abs(x) == 25 && Math.abs(z) <= 9 || Math.abs(z) == 9 && Math.abs(x) <= 25;
                  k.set(x, y, z, y < w ? damp.at(x, y, z) : kerb ? Blocks.POLISHED_DEEPSLATE.defaultBlockState() : dry.at(x, y, z));
               } else {
                  k.set(x, y, z, WasteKit.AIR);
               }
            }
         }
      }
      // lights set in the floor, so that the water glows from below
      for (int x = -20; x <= 20; x += 8) {
         for (int z = -8; z <= 8; z += 8) {
            if ((x + 20) / 8 % 2 == (z == 0 ? 0 : 1)) {
               k.set(x, f, z, Blocks.SEA_LANTERN);
            }
         }
      }
      // steps from the western walk down into the water
      for (int z = -1; z <= 1; z++) {
         for (int i = 0; i < 3; i++) {
            k.set(-24 + i, f + 3 - i, z, WasteKit.stair(Blocks.PRISMARINE_BRICK_STAIRS, W).setValue(BlockStateProperties.WATERLOGGED, true));
            for (int y = f + 1; y < f + 3 - i; y++) {
               k.set(-24 + i, y, z, damp);
            }
         }
      }
      // the gate under the eastern walk, with a frame that shows over the water
      for (int z = -2; z <= 2; z++) {
         for (int y = f + 1; y <= w; y++) {
            boolean open = Math.abs(z) <= 1 && y <= f + 3;
            k.set(GATE, y, z, open ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.POLISHED_DEEPSLATE);
            for (int x = GATE + 1; open && x <= 30; x++) {
               k.set(x, y, z, WasteKit.AIR);
            }
         }
      }
      for (int z = -2; z <= 2; z += 4) {
         k.set(GATE, w + 1, z, Blocks.POLISHED_DEEPSLATE);
         k.set(GATE, w + 2, z, Blocks.SOUL_LANTERN);
      }
      // the way in from the well
      for (int z = -2; z <= 2; z++) {
         for (int x = -31; x <= -28; x++) {
            for (int up = 1; up <= 4; up++) {
               boolean open = Math.abs(z) <= 1 && up <= 3 || z == 0;
               if (open) {
                  k.set(x, w + up, z, WasteKit.AIR);
               } else if (Math.abs(z) == 1) {
                  k.set(x, w + up, z, WasteKit.under(Blocks.STONE_BRICK_STAIRS, z < 0 ? N : S));
               }
            }
         }
      }
      // light: lanterns on long chains down the middle, and along the walk
      for (int x = -20; x <= 20; x += 8) {
         int top = f + vault(x, 0);
         for (int y = w + 4; y <= top; y++) {
            k.set(x, y, 0, Blocks.CHAIN);
         }
         k.set(x, w + 3, 0, hang(Blocks.SOUL_LANTERN));
      }
      for (int x = -24; x <= 24; x += 8) {
         for (int z = -11; z <= 11; z += 22) {
            k.set(x, w + 3, z, WasteKit.under(Blocks.PRISMARINE_BRICK_STAIRS, z < 0 ? N : S));
            k.set(x, w + 2, z, hang(Blocks.SOUL_LANTERN));
         }
      }
      // copper pipes along the walls over the walk, from room to room
      for (int x = -27; x <= 27; x++) {
         for (int z = -11; z <= 11; z += 22) {
            if (k.noise(x, z, 5, 64) < 0.45) {
               k.set(x, w + 5, z, (x + 28) % 9 == 0 ? Blocks.WAXED_WEATHERED_COPPER : Blocks.WAXED_WEATHERED_CUT_COPPER);
            }
         }
      }
      // what the water left on the walk
      for (int x = -26; x <= 26; x++) {
         for (int z = -11; z <= 11; z++) {
            if (Math.abs(z) >= 10 && k.chance(x, 8, z) < 0.12 && k.p.get(x, w + 1, z).isAir() && Math.abs(Math.abs(x) - 19) > 2 && Math.abs(x) > 2) {
               k.set(x, w + 1, z, Blocks.MOSS_CARPET);
            }
         }
      }
   }

   /** One room: walls, floor, a flat roof on beams, its door to the walk. Inside, x goes 7 to each side and d 0 to 6 away from the door. */
   private void shell(WasteKit k, int cx, int side, int w, WasteKit.Stuff wall) {
      WasteKit.Stuff floor = k.worn(Blocks.POLISHED_ANDESITE, Blocks.STONE_BRICKS, Blocks.ANDESITE, Blocks.MOSSY_STONE_BRICKS);
      for (int x = -8; x <= 8; x++) {
         for (int d = -1; d <= 7; d++) {
            boolean edge = Math.abs(x) == 8 || d == -1 || d == 7;
            for (int y = w - 1; y <= w + 7; y++) {
               k.set(cx + x, y, side * (14 + d), edge || y > w + 5 || y < w ? wall.at(cx + x, y, side * (14 + d)) : y == w ? floor.at(cx + x, y, side * (14 + d)) : WasteKit.AIR);
            }
            if (!edge && Math.abs(x) % 4 == 0) {
               k.set(cx + x, w + 5, side * (14 + d), WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.Z));
            }
         }
      }
      for (int z = 12; z <= 13; z++) {
         for (int x = -1; x <= 1; x++) {
            for (int up = 1; up <= 3; up++) {
               k.set(cx + x, w + up, side * z, up == 3 && x != 0 ? WasteKit.under(Blocks.STONE_BRICK_STAIRS, x < 0 ? W : E) : WasteKit.AIR);
            }
         }
      }
   }

   /** A pump: a copper drum on a foot, its pipe up to the roof. */
   private void pump(WasteKit k, int x, int y, int z) {
      k.box(x, y, z, x + 1, y, z + 1, WasteKit.of(Blocks.POLISHED_DEEPSLATE));
      k.box(x, y + 1, z, x + 1, y + 2, z + 1, WasteKit.of(Blocks.WAXED_WEATHERED_COPPER));
      k.set(x, y + 2, z, Blocks.WAXED_WEATHERED_COPPER_BULB);
      k.set(x, y + 3, z, Blocks.WAXED_WEATHERED_CUT_COPPER);
      k.set(x, y + 4, z, Blocks.WAXED_WEATHERED_CUT_COPPER);
      k.set(x + 1, y + 3, z + 1, Blocks.LIGHTNING_ROD);
   }

   /** A lever in the middle of a round copper plate on the room's far wall. */
   private void lever(WasteKit k, int i, int w) {
      int x = LEVERS[i][0], z = LEVERS[i][1], back = z + Integer.signum(z);
      for (int a = -2; a <= 2; a++) {
         for (int b = 0; b <= 4; b++) {
            double r = Math.hypot(a, b - 2);
            if (r < 2.5) {
               k.set(x + a, w + b, back, r < 0.5 ? Blocks.CHISELED_DEEPSLATE : r < 1.5 ? Blocks.WAXED_CUT_COPPER : Blocks.WAXED_WEATHERED_COPPER);
            }
         }
      }
      k.set(x, w + 2, z, Blocks.LEVER.defaultBlockState().setValue(LeverBlock.FACE, AttachFace.WALL).setValue(LeverBlock.FACING, z < 0 ? S : N));
      for (int a = -2; a <= 2; a += 4) {
         k.set(x + a, w + 1, z, Blocks.POLISHED_DEEPSLATE);
         k.set(x + a, w + 2, z, Blocks.LANTERN);
      }
   }

   private void furnish(WasteKit k, int w) {
      int a = w + 1;
      for (int i = 0; i < 3; i++) {
         this.lever(k, i, w);
      }
      // north-west, the first lever: two pumps and the pipes between them
      this.pump(k, -25, a, -18);
      this.pump(k, -14, a, -18);
      for (int x = -25; x <= -13; x++) {
         k.set(x, w + 5, -18, Blocks.WAXED_WEATHERED_CUT_COPPER);
      }
      k.set(-26, a, -14, Blocks.CAULDRON);
      k.set(-12, a, -14, Blocks.BARREL);
      k.set(-12, a, -15, Blocks.BARREL);
      k.set(-12, a + 1, -15, Blocks.BARREL);
      // north, the settling room: two sunk tanks with a way between and round them
      for (int side = -1; side <= 1; side += 2) {
         for (int x = 2; x <= 5; x++) {
            for (int z = -18; z <= -16; z++) {
               boolean rim = x == 2 || x == 5 || z == -18 || z == -16;
               k.set(side * x, w, z, rim ? Blocks.DARK_PRISMARINE : Blocks.WATER);
               k.set(side * x, w - 1, z, Blocks.PRISMARINE_BRICKS);
               k.set(side * x, w - 2, z, Blocks.PRISMARINE_BRICKS);
               if (rim && (x + z) % 2 == 0) {
                  k.set(side * x, a, z, Blocks.MOSS_CARPET);
               }
            }
         }
      }
      k.chest(0, a, -20, S, "ruin");
      k.set(-7, a, -20, Blocks.COMPOSTER);
      k.set(-6, a, -20, Blocks.SAND);
      k.set(-7, a, -19, Blocks.GRAVEL);
      k.set(7, a, -20, Blocks.SAND);
      k.set(7, a + 1, -20, Blocks.SAND);
      k.set(-4, w + 4, -17, hang(Blocks.LANTERN));
      k.set(4, w + 4, -17, hang(Blocks.LANTERN));
      // north-east, the second lever: one great boiler
      for (int x = 21; x <= 25; x++) {
         for (int y = 0; y <= 4; y++) {
            for (int z = -19; z <= -16; z++) {
               if (Math.hypot(x - 23, y - 2) < 2.4) {
                  boolean end = z == -16, hoop = z == -18;
                  k.set(x, a + y - 1 + (y == 0 ? 1 : 0), z, end ? Blocks.WAXED_COPPER_BLOCK : hoop ? Blocks.WAXED_OXIDIZED_CUT_COPPER : Blocks.WAXED_WEATHERED_COPPER);
               }
            }
         }
      }
      k.set(23, a + 1, -16, Blocks.BLAST_FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, S));
      k.set(23, w + 5, -18, Blocks.WAXED_WEATHERED_CUT_COPPER);
      for (int[] c : new int[][] {{12, -20}, {13, -20}, {12, -19}, {12, -18}}) {
         k.set(c[0], a, c[1], Blocks.COAL_BLOCK);
      }
      k.set(12, a + 1, -20, Blocks.COAL_BLOCK);
      // south-west, the keeper's own room
      BlockState bed = Blocks.CYAN_BED.defaultBlockState().setValue(BedBlock.FACING, W);
      k.set(-25, a, 19, bed.setValue(BedBlock.PART, BedPart.FOOT));
      k.set(-26, a, 19, bed.setValue(BedBlock.PART, BedPart.HEAD));
      k.set(-26, a, 20, Blocks.BARREL);
      k.set(-26, a + 1, 20, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
      for (int x = -22; x <= -17; x++) {
         for (int z = 16; z <= 18; z++) {
            k.set(x, a, z, x == -22 || x == -17 || z != 17 ? Blocks.CYAN_CARPET : Blocks.LIGHT_GRAY_CARPET);
         }
      }
      for (int x = -21; x <= -18; x++) {
         k.set(x, a, 20, x == -21 || x == -18 ? Blocks.BOOKSHELF.defaultBlockState() : WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
      }
      k.set(-20, a + 1, 20, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true));
      k.set(-19, a, 19, WasteKit.stair(Blocks.DARK_OAK_STAIRS, N));
      k.set(-12, a, 20, Blocks.FURNACE.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, W));
      k.set(-12, a + 1, 20, Blocks.WAXED_WEATHERED_CUT_COPPER);
      k.set(-12, a + 2, 20, Blocks.WAXED_WEATHERED_CUT_COPPER);
      k.set(-12, a + 3, 20, Blocks.WAXED_WEATHERED_CUT_COPPER);
      k.set(-12, a, 19, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
      k.set(-15, w + 4, 17, hang(Blocks.LANTERN));
      // south, the third lever: row on row of valves
      for (int side = -1; side <= 1; side += 2) {
         for (int z = 15; z <= 19; z += 2) {
            for (int y = a; y <= a + 3; y++) {
               k.set(side * 7, y, z, y == a + 1 ? Blocks.WAXED_COPPER_BLOCK : Blocks.WAXED_WEATHERED_CUT_COPPER);
            }
            k.set(side * 6, a + 1, z, Blocks.IRON_TRAPDOOR.defaultBlockState().setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.HALF, Half.TOP).setValue(TrapDoorBlock.FACING, side < 0 ? E : W));
            k.set(side * 7, a + 3, z - 1, Blocks.WAXED_WEATHERED_CUT_COPPER);
         }
      }
      k.set(0, w + 4, 16, hang(Blocks.LANTERN));
      // south-east, the store: shelves, sacks, a corner that has come down
      for (int x = 12; x <= 15; x++) {
         k.set(x, a, 20, Blocks.BARREL);
         k.set(x, a + 1, 20, WasteKit.slab(Blocks.DARK_OAK_SLAB, true));
         if (x != 14) {
            k.set(x, a + 2, 20, x == 12 ? Blocks.DECORATED_POT : Blocks.BARREL);
         }
      }
      k.set(12, a, 14, Blocks.HAY_BLOCK);
      k.set(12, a, 15, Blocks.WHITE_WOOL);
      k.set(13, a, 14, Blocks.WHITE_WOOL);
      k.set(12, a + 1, 14, Blocks.WHITE_WOOL);
      WasteKit.Stuff rubble = k.worn(Blocks.COBBLESTONE, Blocks.STONE_BRICKS, Blocks.MOSSY_COBBLESTONE, Blocks.TUFF);
      for (int x = 22; x <= 26; x++) {
         for (int z = 16; z <= 20; z++) {
            int h = (int) Math.round(4.6 - 1.15 * Math.hypot(x - 26, z - 20) + 0.8 * k.noise(x, z, 3, 65));
            for (int y = 0; y < h; y++) {
               k.set(x, a + Math.min(y, 4), z, rubble);
            }
         }
      }
      k.chest(18, a, 20, N, "ruin");
      k.set(19, w + 4, 17, hang(Blocks.LANTERN));
      k.set(15, w + 4, 18, hang(Blocks.LANTERN));
   }

   /** Beyond the gate: a high bare chamber where the great drain comes out, far over anybody's head. */
   private void sluice(WasteKit k, int f, WasteKit.Stuff wall, WasteKit.Stuff damp) {
      WasteKit.Stuff pale = k.worn(Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_BRICKS, Blocks.DEEPSLATE_TILES, Blocks.CRACKED_DEEPSLATE_BRICKS);
      WasteKit.Stuff floor = k.worn(Blocks.DARK_PRISMARINE, Blocks.STONE_BRICKS, Blocks.GRAVEL, Blocks.MOSSY_STONE_BRICKS);
      for (int x = 30; x <= 42; x++) {
         for (int z = -8; z <= 8; z++) {
            boolean edge = x == 30 || x == 42 || Math.abs(z) == 8;
            for (int up = -1; up <= 11; up++) {
               if (x == 30 && Math.abs(z) <= 1 && up >= 1 && up <= 3) {
                  continue; // the way in
               }
               k.set(x, f + up, z, edge || up > 10 ? z == -8 ? pale : wall : up <= 0 ? floor : up == 10 && x % 4 == 0 ? WasteKit.of(Blocks.POLISHED_DEEPSLATE) : WasteKit.of(Blocks.AIR));
            }
         }
      }
      // the drain's mouth: a copper ring, a grating, black behind; below it what it has brought down
      for (int z = -3; z <= 3; z++) {
         for (int y = 4; y <= 10; y++) {
            double r = Math.hypot(z, y - 7);
            if (r < 3.4) {
               k.set(43, f + y, z, Blocks.BLACK_CONCRETE);
               k.set(42, f + y, z, r > 2.3 ? Blocks.WAXED_WEATHERED_CUT_COPPER : Blocks.WAXED_OXIDIZED_COPPER_GRATE);
            }
         }
      }
      for (int y = 1; y <= 4; y++) {
         for (int z = -1; z <= 1; z++) {
            k.set(42, f + y, z, damp);
         }
      }
      for (int x = 38; x <= 41; x++) {
         for (int z = -3; z <= 3; z++) {
            double r = Math.hypot(x - 42, z);
            if (r < 3.4) {
               k.set(x, f, z, r < 2.6 ? Blocks.WATER : Blocks.PRISMARINE_BRICKS);
               k.set(x, f - 1, z, x == 41 && z == 0 ? WasteKit.of(Blocks.SEA_LANTERN) : damp);
            } else if (r < 4.6) {
               k.set(x, f, z, Blocks.GRAVEL);
            }
         }
      }
      // under the strokes, small things somebody set down
      k.set(36, f + 1, -5, Blocks.LECTERN.defaultBlockState().setValue(LecternBlock.FACING, S));
      k.set(32, f + 1, -7, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3).setValue(CandleBlock.LIT, true));
      k.set(40, f + 1, -7, Blocks.CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2).setValue(CandleBlock.LIT, true));
      k.set(41, f + 1, -7, Blocks.WATER_CAULDRON.defaultBlockState().setValue(BlockStateProperties.LEVEL_CAULDRON, 3));
      k.set(33, f + 1, -7, Blocks.WHITE_CARPET);
      k.set(34, f + 1, -7, Blocks.LIGHT_BLUE_CARPET);
      k.set(38, f + 1, -7, Blocks.FLOWER_POT);
      k.set(39, f + 1, -7, Blocks.WHITE_CARPET);
      k.set(31, f + 1, -7, Blocks.DECORATED_POT);
      // the sluice itself on the south wall: a wheel as high as a house
      for (int a = -4; a <= 4; a++) {
         for (int b = -4; b <= 4; b++) {
            double r = Math.hypot(a, b);
            if (r < 4.4 && (r > 3.3 || a == 0 || b == 0 || Math.abs(a) == Math.abs(b))) {
               k.set(36 + a, f + 5 + b, 7, r > 3.3 ? Blocks.WAXED_OXIDIZED_CUT_COPPER : r < 1 ? Blocks.WAXED_COPPER_BLOCK : Blocks.WAXED_WEATHERED_COPPER);
            }
         }
      }
      // four old lamps in the wheel's rim, one on each side of the drain and of the way in
      for (int[] lamp : new int[][] {{33, 3, 7}, {39, 3, 7}, {33, 8, 7}, {39, 8, 7}, {42, 4, -4}, {42, 4, 4}, {30, 4, -3}, {30, 4, 3}}) {
         k.set(lamp[0], f + lamp[1], lamp[2], Blocks.WAXED_COPPER_BULB.defaultBlockState().setValue(BlockStateProperties.LIT, true));
      }
      k.chest(33, f + 1, 6, N, "vault");
      k.chest(39, f + 1, 6, N, "rift");
      for (int x = 33; x <= 39; x += 6) {
         k.set(x, f + 9, -3, Blocks.CHAIN);
         k.set(x, f + 10, -3, Blocks.POLISHED_DEEPSLATE);
         k.set(x, f + 8, -3, Blocks.CHAIN);
         k.set(x, f + 7, -3, hang(Blocks.SOUL_LANTERN));
      }
   }

   /** The well-house and its stair, twice round an open shaft, in half steps. */
   private void well(WasteKit k, int g, int w, WasteKit.Stuff wall, WasteKit.Stuff dry) {
      for (int dx = -8; dx <= 8; dx++) {
         for (int z = -8; z <= 8; z++) {
            int x = WELL + dx;
            double r = Math.hypot(dx, z), a = Math.atan2(z, dx) / (2 * Math.PI) - START;
            a -= Math.floor(a);
            if (r <= 8.3) {
               k.keep(x, z);
            }
            if (r > 6.5) {
               continue;
            }
            boolean ring = r > 5.1;
            for (int y = w - 1; y <= g; y++) {
               if (dx >= 4 && Math.abs(z) <= 1 && y > w && y <= w + 3 || z == 0 && dx >= 4 && y == w + 4) {
                  k.set(x, y, z, WasteKit.AIR); // the way to the hall
               } else {
                  k.set(x, y, z, ring || y <= w ? wall : WasteKit.of(Blocks.AIR));
               }
            }
            if (ring) {
               this.house(k, x, dx, z, g, dry);
               continue;
            }
            for (int y = g + 1; y <= g + 6; y++) {
               k.set(x, y, z, WasteKit.AIR);
            }
            if (r <= 1.8) {
               k.set(x, w, z, r <= 1.5 ? Blocks.WATER : Blocks.PRISMARINE_BRICKS);
               continue;
            }
            for (int turn = 0; turn < 2; turn++) {
               int half = (int) Math.round(2 * TURN * (turn + a)), y = g - half / 2;
               if (y - (half % 2) <= w) {
                  continue;
               }
               if (half % 2 == 0) {
                  k.set(x, y, z, dry);
               } else {
                  k.set(x, y, z, WasteKit.slab(Blocks.STONE_BRICK_SLAB, false));
               }
               k.set(x, y - 1, z, dry);
            }
            if (a >= LANDING) {
               k.set(x, g, z, Blocks.POLISHED_ANDESITE);
               k.set(x, g - 1, z, dry);
               if (a < LANDING + 0.035 || r < 2.7 && a < 0.96) {
                  k.set(x, g + 1, z, Blocks.IRON_BARS);
               }
            }
         }
      }
      // a beam over the shaft, the bucket's chain down to the water
      for (int dx = -5; dx <= 5; dx++) {
         k.set(WELL + dx, g + 6, 0, WasteKit.log(Blocks.STRIPPED_DARK_OAK_LOG, Direction.Axis.X));
      }
      for (int y = w + 5; y <= g + 5; y++) {
         k.set(WELL, y, 0, Blocks.CHAIN);
      }
      k.set(WELL, w + 4, 0, Blocks.CAULDRON);
      for (int[] at : new int[][] {{-5, 0}, {0, 5}, {4, -3}}) {
         k.set(WELL + at[0], w + 6, at[1], hang(Blocks.SOUL_LANTERN));
         k.set(WELL + at[0], w + 7, at[1], WasteKit.slab(Blocks.STONE_BRICK_SLAB, true));
      }
      k.set(WELL - 2, g + 5, 0, hang(Blocks.SOUL_LANTERN));
      // the roof: a cone of old copper, holed on the weather side
      for (int up = 0; up <= 8; up++) {
         double out = 7.9 - up * 0.95;
         for (int dx = -8; dx <= 8; dx++) {
            for (int z = -8; z <= 8; z++) {
               double r = Math.hypot(dx, z);
               if (r <= out && r > out - 1.9 && !(dx < -1 && up > 1 && up < 7 && k.noise(dx, z + 2 * up, 4, 66) > 0.32)) {
                  k.set(WELL + dx, g + 7 + up, z, k.worn(Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.WAXED_WEATHERED_CUT_COPPER).at(dx, up, z));
               }
            }
         }
      }
      k.set(WELL, g + 16, 0, Blocks.WAXED_OXIDIZED_COPPER);
      k.set(WELL, g + 17, 0, Blocks.LIGHTNING_ROD);
   }

   /** The round wall over the ground: a door to the north, three tall barred windows, a band of prismarine. */
   private void house(WasteKit k, int x, int dx, int z, int g, WasteKit.Stuff dry) {
      boolean door = z < 0 && Math.abs(dx) <= 1, window = !door && (dx == 0 || z == 0);
      for (int y = g + 1; y <= g + 7; y++) {
         int up = y - g;
         if (door && up <= 3) {
            k.set(x, y, z, up == 3 && dx != 0 ? WasteKit.under(Blocks.PRISMARINE_BRICK_STAIRS, dx < 0 ? W : E) : WasteKit.AIR);
         } else if (window && up >= 2 && up <= 4) {
            k.set(x, y, z, Blocks.IRON_BARS);
         } else {
            k.set(x, y, z, up == 5 ? WasteKit.of(Blocks.PRISMARINE_BRICKS) : dry);
         }
      }
      if (door) {
         k.set(x, g, z, Blocks.POLISHED_ANDESITE);
      }
   }

   /** Air for the hall: a stack of brick over the yard, open under its grating down to the vault. */
   private void chimney(WasteKit k, int g, int cx, int cz, WasteKit.Stuff dry) {
      int from = g - FLOOR + vault(cx, cz) + 1, top = g + 9 - (cx > 0 && cz > 0 ? 3 : 0);
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            int m = Math.max(Math.abs(dx), Math.abs(dz)), x = cx + dx, z = cz + dz;
            k.keep(x, z);
            if (m == 2) {
               if (Math.abs(dx) + Math.abs(dz) < 4) {
                  k.set(x, g, z, dry);
                  k.set(x, g + 1, z, WasteKit.stair(Blocks.STONE_BRICK_STAIRS, dx == -2 ? E : dx == 2 ? W : dz == -2 ? S : N));
                  k.set(x, top, z, WasteKit.under(Blocks.PRISMARINE_BRICK_STAIRS, dx == -2 ? E : dx == 2 ? W : dz == -2 ? S : N));
               }
               continue;
            }
            for (int y = from; y <= top; y++) {
               k.set(x, y, z, m == 0 ? WasteKit.of(Blocks.AIR) : y == top ? WasteKit.of(Blocks.PRISMARINE_BRICKS) : dry);
            }
            k.set(x, top + 1, z, m == 0 ? Blocks.WAXED_OXIDIZED_COPPER_GRATE.defaultBlockState() : WasteKit.slab(Blocks.PRISMARINE_BRICK_SLAB, false));
         }
      }
   }
}
