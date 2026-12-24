package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * The Spire: the tower at the centre of the world. What it looks like is {@link SpireDesign}; this class raises that
 * design in a world, in blocks, when the world is first opened, so it always stands at 0, 0, and sees that nothing in
 * it can be broken, built on or blown up. What happens inside is the floors' business ({@link Floors}).
 */
public final class Spire {
   public static final int TIERS = SpireDesign.TIERS;
   public static final int FOUNDATION = SpireDesign.FOUNDATION;
   /** The lowest and (under the normal build limit) highest y for the hall floor of the lesser tower. */
   public static final int MIN_BASE = 63;
   public static final int MAX_BASE = 79;
   /** Raised when the tower's look changes: a tower saved by an older version is raised again in the new design. */
   public static final int DESIGN = 5;
   /** The block another mod leaves under its hall floor at 0, 0 to say: no tower here, lay the dais on this. */
   static final Block MARKER = Blocks.LODESTONE;
   private static final int WIDEST = Math.max(SpireDesign.GRAND.plaza(), SpireDesign.LESSER.plaza()) + 1;

   /** Where the Spire stands, in which size, and how much of it is up. Kept with the overworld. */
   public static final class State extends SavedData {
      public static final int UNSET = Integer.MIN_VALUE;
      public static final SavedData.Factory<State> TYPE = new SavedData.Factory<>(State::new,
         (tag, registries) -> new State(tag.getInt("base"), tag.getInt("next"), tag.getInt("form"), tag.getInt("design")));

      @Override
      public net.minecraft.nbt.CompoundTag save(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
         tag.putInt("base", this.base);
         tag.putInt("next", this.next);
         tag.putInt("form", this.form.id());
         tag.putInt("design", this.design);
         return tag;
      }

      /** The y of the hall floor, or UNSET before the Spire is raised. */
      int base;
      /** The next layer to lay, counted from the hall floor; the first is under the plaza. */
      int next;
      SpireDesign.Form form;
      int design;

      public State() {
         this(UNSET, 0, SpireDesign.LESSER.id(), DESIGN);
      }

      State(int base, int next, int form, int design) {
         this.base = base;
         this.next = next;
         this.form = SpireDesign.form(form);
         this.design = design;
      }

      public boolean raised() {
         return this.base != UNSET;
      }

      public boolean complete() {
         return this.raised() && this.design >= DESIGN && this.next >= top(this.form);
      }

      public int base() {
         return this.base;
      }

      public SpireDesign.Form form() {
         return this.form;
      }

      /** Stands the state on a tower of this size here, with nothing laid yet. */
      void begin(SpireDesign.Form form, int base) {
         this.form = form;
         this.base = base;
         this.next = first(form);
         this.design = DESIGN;
      }

      /** Marks the whole tower as laid (tests raise it by hand). */
      void finish() {
         this.next = top(this.form);
      }

      void clear() {
         this.base = UNSET;
         this.next = 0;
      }
   }

   private Spire() {
   }

   public static State state(ServerLevel overworld) {
      return overworld.getDataStorage().computeIfAbsent(State.TYPE, "solo_leveling_spire");
   }

   /** The lowest layer of a tower, counted from its hall floor. */
   static int first(SpireDesign.Form form) {
      return form == SpireDesign.SANCTUM ? 0 : -form.podium() - FOUNDATION;
   }

   /** One past the highest layer. */
   static int top(SpireDesign.Form form) {
      return form == SpireDesign.SANCTUM ? 1 : form.height();
   }

   /** The y of the hall floor a marker at 0, 0 asks the dais to be laid in, or UNSET if there is no marker. */
   static int sanctum(ServerLevel level) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      net.minecraft.world.level.chunk.ChunkAccess chunk = level.getChunk(0, 0);
      for (int y = level.getMaxBuildHeight() - 2; y >= level.getMinBuildHeight(); y--) {
         if (chunk.getBlockState(pos.set(0, y, 0)).is(MARKER)) {
            return y + 1;
         }
      }
      return State.UNSET;
   }

   /** Whether the hall is the lift car of the Hollow Crown's basement: a carved copper block hangs under the marker. No dais is laid there. */
   /** A bare car in a test world without Hollow Crown: enough for hunters to ride down from and come back to. */
   public static void test(ServerLevel overworld) {
      State state = state(overworld);
      state.begin(SpireDesign.SANCTUM, 100);
      state.finish();
      for (BlockPos pos : BlockPos.betweenClosed(-6, 100, -6, 6, 100, 6)) {
         overworld.setBlockAndUpdate(pos, Blocks.DEEPSLATE_TILES.defaultBlockState());
      }
      overworld.setBlockAndUpdate(new BlockPos(0, 99, 0), MARKER.defaultBlockState());
      overworld.setBlockAndUpdate(new BlockPos(0, 98, 0), Blocks.WAXED_CHISELED_COPPER.defaultBlockState());
   }

   static boolean car(ServerLevel overworld) {
      State state = state(overworld);
      return state.raised() && state.form == SpireDesign.SANCTUM && overworld.getBlockState(new BlockPos(0, state.base - 1, 0)).is(MARKER)
         && overworld.getBlockState(new BlockPos(0, state.base - 2, 0)).is(Blocks.WAXED_CHISELED_COPPER);
   }

   /** The size of tower a world has room for above this ground. */
   static SpireDesign.Form formFor(ServerLevel level, int ground) {
      SpireDesign.Form grand = SpireDesign.GRAND;
      // the grand one is the castle keep's tower: only where Hollow Crown has raised the build limit
      return level.getMaxBuildHeight() > 320 && ground + grand.podium() + grand.height() <= level.getMaxBuildHeight() ? grand : SpireDesign.LESSER;
   }

   /** The dark of a wall (the castle's stone, owner 2026-12-22): rough and black at the foot, clean dark stone at the top. */
   private static Block wall(SpireDesign.Form form, int dx, int rel, int dz) {
      double worn = 1.0 - Math.clamp(rel / (double)form.body(), 0.0, 1.0);
      int p = SpireDesign.hash(dx, rel, dz) % 100;
      if (p < 30.0 * worn * worn) {
         return Blocks.COBBLED_DEEPSLATE;
      }
      if (p < 30.0 * worn * worn + 45.0 * worn) {
         return Blocks.TUFF_BRICKS;
      }
      return rel < form.body() / 2 ? Blocks.DEEPSLATE_BRICKS : Blocks.POLISHED_DEEPSLATE;
   }

   static BlockState block(SpireDesign.Form form, SpireDesign.Part part, int dx, int rel, int dz) {
      if (part == SpireDesign.Part.STEP) {
         return Blocks.POLISHED_DEEPSLATE_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.NORTH);
      }
      Block block = switch (part) {
         case NONE, STEP -> null;
         case AIR -> Blocks.AIR;
         case WALL -> wall(form, dx, rel, dz);
         case FILL, PLINTH, PODIUM, PLAZA_A -> Blocks.POLISHED_DEEPSLATE;
         case PLAZA_B, FLOOR_C -> Blocks.DEEPSLATE_TILES;
         case PLAZA_LINE -> Blocks.POLISHED_TUFF;
         case BAND, DAIS, PILLAR_CAP -> Blocks.CHISELED_POLISHED_BLACKSTONE;
         case FRAME, CORNICE, PARAPET, ROOF, FLOOR_A -> Blocks.POLISHED_BLACKSTONE;
         case FIN -> Blocks.DEEPSLATE_TILES;
         case CEILING -> Blocks.DEEPSLATE_BRICKS;
         case MULLION, PINNACLE, PILLAR, NEEDLE -> Blocks.POLISHED_BASALT;
         case GOLD, FLOOR_GOLD -> Blocks.AMETHYST_BLOCK;
         case GOLD_ALT -> Blocks.CRYING_OBSIDIAN;
         case HALO -> (dx + dz & 1) == 0 ? Blocks.AMETHYST_BLOCK : Blocks.PEARLESCENT_FROGLIGHT;
         case GLASS -> Blocks.PURPLE_STAINED_GLASS;
         case ORB_SHELL -> Blocks.MAGENTA_STAINED_GLASS;
         case GLOW, LIGHT, ORB, DAIS_CORE, BEACON -> Blocks.SEA_LANTERN;
         case ROD -> Blocks.END_ROD;
         case LAMP -> Blocks.PEARLESCENT_FROGLIGHT;
         case FLOOR_B -> Blocks.POLISHED_TUFF;
      };
      return block == null ? null : block.defaultBlockState();
   }

   /** Lays one layer of the Spire round (cx, cz). */
   static void layLayer(ServerLevel level, SpireDesign.Form form, int cx, int cz, int base, int rel) {
      int y = base + rel;
      if (y < level.getMinBuildHeight() || y > level.getMaxBuildHeight() - 1) {
         return;
      }
      int reach = form.plaza();
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int dx = -reach; dx <= reach; dx++) {
         for (int dz = -reach; dz <= reach; dz++) {
            SpireDesign.Part part = SpireDesign.part(form, dx, rel, dz);
            if (part == SpireDesign.Part.NONE) {
               continue;
            }
            pos.set(cx + dx, y, cz + dz);
            BlockState now = level.getBlockState(pos);
            if (part == SpireDesign.Part.FILL && now.blocksMotion() && now.getFluidState().isEmpty()) {
               // the foundation only fills what is hollow under the plaza; solid ground stays as it is
               continue;
            }
            BlockState want = block(form, part, dx, rel, dz);
            if (now != want) {
               level.setBlock(pos, want, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            }
         }
      }
   }

   /** The whole Spire at once (tests and the test window). */
   public static void raiseNow(ServerLevel level, SpireDesign.Form form, int cx, int cz, int base) {
      for (int rel = first(form); rel < top(form); rel++) {
         layLayer(level, form, cx, cz, base, rel);
      }
   }

   /**
    * The first free y above the ground at a column. Asks the chunk itself, loading it if need be: the level's own
    * getHeight answers with the bottom of the world for a chunk that is not loaded.
    */
   public static int surface(ServerLevel level, int x, int z) {
      return level.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15) + 1;
   }

   /** The middle height of the ground a Spire here will stand on. */
   static int groundAt(ServerLevel level, int cx, int cz) {
      int[] heights = new int[9];
      heights[0] = surface(level, cx, cz);
      for (int k = 0; k < 8; k++) {
         heights[k + 1] = surface(level, cx + (int)Math.round(20.0 * Math.cos(Math.PI / 4.0 * k)), cz + (int)Math.round(20.0 * Math.sin(Math.PI / 4.0 * k)));
      }
      java.util.Arrays.sort(heights);
      return heights[4];
   }

   /** The hall floor's y for a tower of this size on this ground: on its podium, kept low enough for the tip to fit. */
   static int baseFor(ServerLevel level, SpireDesign.Form form, int ground) {
      int highest = level.getMaxBuildHeight() - 1 - form.height();
      if (form == SpireDesign.LESSER) {
         // 79 under the normal y 320 limit; a taller world lets it stand on higher ground
         return Math.clamp(ground, MIN_BASE, Math.max(MAX_BASE, highest));
      }
      return Math.min(ground + form.podium(), highest);
   }

   /**
    * Raises the Spire at the centre of the world, whole, right now: the land there is generated if it has not been yet.
    * False if it already stands.
    */
   public static boolean raise(ServerLevel overworld) {
      State state = state(overworld);
      int hall = state.complete() && state.form != SpireDesign.SANCTUM ? State.UNSET : sanctum(overworld);
      // a hall that has moved (the floor menu went down to the lift, 2026-12-24) is found again
      if (state.complete() && (hall == State.UNSET || hall == state.base)) {
         return false;
      }
      long began = System.nanoTime();
      if (hall != State.UNSET) {
         // a hall stands here already: the dais goes into its floor, and whatever tower was saved is forgotten
         state.begin(SpireDesign.SANCTUM, hall);
         if (car(overworld)) {
            state.finish();
         }
      } else if (!state.raised()) {
         int ground = groundAt(overworld, 0, 0);
         SpireDesign.Form form = formFor(overworld, ground);
         state.begin(form, baseFor(overworld, form, ground));
         if (state.base < ground) {
            // seen in the pack on 2026-12-17: another mod's overworld height won over Hollow Crown's 800, the grand tower
            // did not fit, and the lesser one went in at y 79, under the palace hill's summit
            com.mojang.logging.LogUtils.getLogger().error("[solo_leveling] The Spire's hall floor (y {}) is under the ground at 0, 0 (y {}): the world is only {} high. "
               + "Another mod's overworld height is overriding Hollow Crown's.", state.base, ground, overworld.getHeight());
         }
      } else if (state.design < DESIGN) {
         // an older tower stands here: the new one is raised over it, on the same ground
         SpireDesign.Form form = formFor(overworld, state.base);
         state.begin(form, baseFor(overworld, form, state.base));
      }
      while (!state.complete()) {
         layLayer(overworld, state.form, 0, 0, state.base, state.next++);
      }
      state.setDirty();
      com.mojang.logging.LogUtils.getLogger().info("[solo_leveling] The Spire stands at 0, 0, {} blocks tall with its hall floor at y {} (raised in {} ms)",
         top(state.form), state.base, (System.nanoTime() - began) / 1000000L);
      return true;
   }

   /** True for a place that is part of a Spire of this size or its plaza, whatever stands there. */
   public static boolean covers(SpireDesign.Form form, int base, int x, int y, int z) {
      return base != State.UNSET && y >= base + first(form) && y < base + top(form) && x * x + z * z <= (form.plaza() + 1) * (form.plaza() + 1);
   }

   private static boolean covers(Level level, BlockPos pos) {
      if (!(level instanceof ServerLevel server) || server.dimension() != Level.OVERWORLD || Math.abs(pos.getX()) > WIDEST || Math.abs(pos.getZ()) > WIDEST) {
         return false;
      }
      State state = state(server);
      return covers(state.form, state.base, pos.getX(), pos.getY(), pos.getZ());
   }

   /** The Spire is part of the world from the start: it is raised when a world is first opened, before anyone is in it. */
   @SubscribeEvent
   public static void onServerStarted(net.neoforged.neoforge.event.server.ServerStartedEvent event) {
      if (Rings.ENABLED) {
         raise(event.getServer().overworld());
      }
   }

   @SubscribeEvent
   public static void onBreak(BlockEvent.BreakEvent event) {
      if (!event.getPlayer().isCreative() && event.getLevel() instanceof Level level && covers(level, event.getPos())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onPlace(BlockEvent.EntityPlaceEvent event) {
      if (event.getEntity() instanceof net.minecraft.world.entity.player.Player player && player.isCreative()) {
         return;
      }
      if (event.getLevel() instanceof Level level && covers(level, event.getPos())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onExplosion(ExplosionEvent.Detonate event) {
      event.getAffectedBlocks().removeIf(pos -> covers(event.getLevel(), pos));
   }

   /** Nothing spawns in the Spire on its own: what is in there is put there. */
   @SubscribeEvent
   public static void onSpawnCheck(MobSpawnEvent.PositionCheck event) {
      if (Math.abs(event.getX()) > WIDEST || Math.abs(event.getZ()) > WIDEST) {
         return;
      }
      MobSpawnType reason = event.getSpawnType();
      if ((reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION || reason == MobSpawnType.REINFORCEMENT
         || reason == MobSpawnType.PATROL) && event.getLevel() instanceof ServerLevel level
         && covers(level, BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
         event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
      }
   }
}
