package com.sololeveling;

import java.util.List;
import java.util.Map;
import java.util.HashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

/**
 * The Held Blossom (docs/gates/a2-held-blossom.md): isles in a pink sky where no petal may land, and the gardener who
 * keeps one tree in flower by cutting away everything else. What stands where is {@link GateA2Garden}; what happens in one
 * party's time here is {@link GateA2Run}.
 */
public final class GateA2 extends GatePlan {
   static final int ORANGE = 0xFF7A1E, PETAL = 0xF4B0CA;
   /** How it looks ({@link GateStage#mood}): held, held while the sun is sinking under a time limit, and the ending. */
   public static final int HELD = 0, SINKING = 1, ENDING = 2;
   private static final BlockState[] STATES = new BlockState[31];
   private final Map<GateStage, GateA2Run> runs = new StageMap<>();

   public GateA2() {
      super("a2", 0xF4A8C4);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:cherry_log", 48, 64), GateSpoils.e("minecraft:pink_petals", 32, 64), GateSpoils.e("silentgems:alexandrite", 5, 8));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(GateA2Garden.X0, GateA2Garden.Y0, GateA2Garden.Z0, GateA2Garden.X1, GateA2Garden.Y1, GateA2Garden.Z1);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 68);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 12, -30);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(arrangement == 0 ? -9 : 9, 12, -28);
   }

   @Override
   public double lordReach() {
      return 20.0;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.QUARTZ_BRICKS, Blocks.CALCITE, Blocks.CHERRY_WOOD);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.CHERRY_LEAVES;
   }

   /** Two boughs in flower lean on the ring, from either side. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      BlockState wood = Blocks.CHERRY_WOOD.defaultBlockState(), leaf = leaves(Blocks.CHERRY_LEAVES);
      int r = (int)Math.ceil(ring);
      for (int side = -1; side <= 1; side += 2) {
         for (int y = 0; y <= r + 1; y++) {
            BlockPos at = foot.offset(0, y, side * (r + 2 - (y > r - 1 ? 1 : 0)));
            hang(level, at, wood);
            if (y >= r - 1) {
               for (int dx = -1; dx <= 1; dx++) {
                  for (int dy = 0; dy <= 1; dy++) {
                     for (int dz = -1; dz <= 1; dz++) {
                        if (Math.abs(dx) + dy + Math.abs(dz) < 3) {
                           hang(level, at.offset(dx, dy, dz), leaf);
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static void hang(ServerLevel level, BlockPos at, BlockState state) {
      if (level.getBlockState(at).isAir()) {
         level.setBlock(at, state, 2);
      }
   }

   private static BlockState leaves(Block block) {
      return block.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true).setValue(LeavesBlock.DISTANCE, 1);
   }

   /** The game's block for one of the garden's kinds. */
   static BlockState state(int kind) {
      if (STATES[1] == null) {
         BlockState air = Blocks.AIR.defaultBlockState();
         BlockState[] s = STATES;
         s[GateA2Garden.AIR] = air;
         s[GateA2Garden.MOSS] = Blocks.MOSS_BLOCK.defaultBlockState();
         s[GateA2Garden.DIRT] = Blocks.DIRT.defaultBlockState();
         s[GateA2Garden.ROOTED] = Blocks.ROOTED_DIRT.defaultBlockState();
         s[GateA2Garden.STONE] = Blocks.STONE.defaultBlockState();
         s[GateA2Garden.TUFF] = Blocks.TUFF.defaultBlockState();
         s[GateA2Garden.WALL] = Blocks.BARRIER.defaultBlockState();
         s[GateA2Garden.PAVE] = Blocks.POLISHED_DIORITE.defaultBlockState();
         s[GateA2Garden.CLAY] = Blocks.LIGHT_GRAY_TERRACOTTA.defaultBlockState();
         s[GateA2Garden.QUARTZ] = Blocks.QUARTZ_BRICKS.defaultBlockState();
         s[GateA2Garden.CALCITE] = Blocks.CALCITE.defaultBlockState();
         s[GateA2Garden.SLAB] = Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState();
         s[GateA2Garden.TOPSLAB] = Blocks.SMOOTH_QUARTZ_SLAB.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.TOP);
         s[GateA2Garden.POST] = Blocks.DIORITE_WALL.defaultBlockState();
         s[GateA2Garden.TRUNK] = Blocks.DARK_OAK_WOOD.defaultBlockState();
         s[GateA2Garden.BOUGH] = Blocks.CHERRY_WOOD.defaultBlockState();
         s[GateA2Garden.LEAF] = leaves(Blocks.CHERRY_LEAVES);
         s[GateA2Garden.PINK] = Blocks.PINK_WOOL.defaultBlockState();
         s[GateA2Garden.WHITE] = Blocks.WHITE_WOOL.defaultBlockState();
         s[GateA2Garden.HEDGE] = leaves(Blocks.AZALEA_LEAVES);
         s[GateA2Garden.HEDGEWOOD] = Blocks.OAK_WOOD.defaultBlockState();
         s[GateA2Garden.COARSE] = Blocks.COARSE_DIRT.defaultBlockState();
         s[GateA2Garden.GRAVEL] = Blocks.GRAVEL.defaultBlockState();
         s[GateA2Garden.POOL] = FloorBlocks.CLEAR_ICE.get().defaultBlockState();
         s[GateA2Garden.LIGHT] = Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 12);
         s[GateA2Garden.PLANK] = Blocks.SPRUCE_PLANKS.defaultBlockState();
         s[GateA2Garden.TULIP] = Blocks.PINK_TULIP.defaultBlockState();
         s[GateA2Garden.LILY] = Blocks.WHITE_TULIP.defaultBlockState();
         s[GateA2Garden.ALLIUM] = Blocks.ALLIUM.defaultBlockState();
         s[GateA2Garden.CHISELED] = Blocks.CHISELED_QUARTZ_BLOCK.defaultBlockState();
         // last: it says that the rest is there
         s[GateA2Garden.GRASS] = Blocks.GRASS_BLOCK.defaultBlockState();
      }
      return STATES[kind];
   }

   @Override
   protected void build(FloorCanvas c, int arrangement) {
      state(1);
      GateA2Garden garden = GateA2Garden.get(arrangement);
      for (int y = GateA2Garden.Y0; y <= GateA2Garden.Y1; y++) {
         for (int z = GateA2Garden.Z0; z <= GateA2Garden.Z1; z++) {
            for (int x = GateA2Garden.X0; x <= GateA2Garden.X1; x++) {
               int kind = garden.kind(x, y, z);
               if (kind != GateA2Garden.AIR) {
                  c.set(x, y, z, state(kind));
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- falling and digging

   @Override
   public int fallBelow() {
      return -14;
   }

   @Override
   public float fallCost() {
      return 0.10F;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      GateA2Garden garden = GateA2Garden.get(0), other = GateA2Garden.get(1);
      int bx = (int)Math.round(x), by = (int)Math.round(y), bz = (int)Math.round(z);
      return garden.floor(bx, by, bz) || other.floor(bx, by, bz);
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return this.run(stage).safe(x, y, z);
   }

   @Override
   protected BlockPos back(GateStage stage) {
      return this.run(stage).cuts != 0 ? new BlockPos(0, 12, -24) : this.entry();
   }

   /** The roads carry everyone: nobody digs them away. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return !this.run(stage).road(at.getX(), at.getY(), at.getZ());
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return List.of("hall", "petals", "petalsred", "roads0", "roads1", "west", "east", "south", "drift", "driftred", "driftglow", "pad", "row", "bough", "sapling", "landed", "youngtree", "stake", "shears",
         "orrin", "grafter", "shoot", "koi", "ewer", "topiary", "espalier");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateA2Shapes.make(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "petals", "petalsred", "roads0", "roads1" -> 120.0;
         case "west", "east", "south" -> 60.0;
         case "row", "shears" -> 40.0;
         case "orrin" -> 26.0;
         case "bough" -> 30.0;
         default -> 12.0;
      };
   }

   @Override
   public int sight() {
      return 12;
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 1, 68, 180, -8), new View("lawn", 0, 13, -12, 180, -14), new View("orchard", -28, 3, 48, 110, -4), new View("falls", -46, 10, 2, 125, -4), new View("walk", 48, 10, -2, 240, -4),
         new View("orrin", 2, 13, -36, 200, -14, 20, "orrin", FloorMob.REST), new View("snip", 2, 13, -36, 200, -14, 15, "orrin", GateA2Orrin.SNIP), new View("prune", 0, 13, -30, 180, -6, 50, "orrin", GateA2Orrin.PRUNE),
         new View("grafter", -34, 3, 46, 90, 0, 12, "grafter", GateA2Mobs.Grafter.HOOK), new View("topiary", -54, 10, -6, 120, 0, 20, "topiary", GateA2Mobs.Topiary.CHARGE), new View("espalier", 60, 10, -12, 250, -8, 18, "espalier",
            GateA2Mobs.Espalier.RAILS));
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void register() {
      GateA2Mobs.register();
      GateA2Orrin.register();
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      GateA2Mobs.attributes(event);
      GateA2Orrin.attributes(event);
   }

   @Override
   public int areas() {
      return 3;
   }

   @Override
   public int enemies() {
      return 25;
   }

   @Override
   public int endingTicks() {
      return 320;
   }

   /** He has a way of his own: over the sky. */
   @Override
   public boolean ambushes() {
      return false;
   }

   GateA2Run run(GateStage stage) {
      return this.runs.computeIfAbsent(stage, GateA2Run::new);
   }

   /** The party's time here a creature belongs to, or null if it stands nowhere (a picture, a test). */
   static GateA2Run of(FloorStage stage) {
      return stage instanceof GateStage gate && gate.gate instanceof GateA2 plan ? plan.run(gate) : null;
   }

   @Override
   protected void begin(GateStage stage) {
      // those that are over: each holds a whole stage
      long now = stage.level.getGameTime();
      this.runs.values().removeIf(run -> run.stage != stage && (run.stage.level != stage.level || Math.abs(now - run.ticked) > 1200));
      this.run(stage).begin();
   }

   @Override
   protected void lord(GateStage stage) {
      this.run(stage).lord();
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      this.run(stage).wave(wave);
   }

   @Override
   protected void opened(GateStage stage) {
      this.run(stage).open();
   }

   @Override
   protected void tick(GateStage stage) {
      this.run(stage).tick();
   }

   @Override
   protected void ending(GateStage stage, int t) {
      this.run(stage).ending(t);
   }

   @Override
   protected void fell(FloorStage stage, ServerPlayer player) {
      if (stage instanceof GateStage gate) {
         gate.sound(net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME, stage.x(player.getX()), stage.y(player.getY()), stage.z(player.getZ()), 1.0F, 1.2F);
         Fx.motes(stage.level, player.getX(), player.getY() + 0.4, player.getZ(), 20, 0.7, 0.05, PETAL);
      }
   }
}
