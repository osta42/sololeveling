package com.sololeveling;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The Spire: the tower at the centre of the world. Ten tiers, each narrower than the one under it, on a paved plaza; a
 * door in the south face, slit windows that glow a different colour the higher they are, and a crown of horns round a
 * needle. It is raised by code, a layer at a time, the first time a hunter comes within sight of 0, 0, and nothing in
 * it can be broken, built on or blown up. What happens inside is the floors' business (see DESIGN.md, step S4).
 */
public final class Spire {
   public static final int TIERS = 10;
   public static final int TIER_HEIGHT = 20;
   public static final int BODY = TIERS * TIER_HEIGHT;
   public static final int CROWN = 40;
   /** Up to this height above the ground floor the land round the tower is cut away. */
   public static final int CLEARED = 40;
   public static final int FOUNDATION = 12;
   /** The plaza's radius: nothing further out than this is touched. */
   public static final int PLAZA = 34;
   public static final int MIN_BASE = 63;
   public static final int MAX_BASE = 79;
   /** A hunter this close to the centre raises the Spire. */
   public static final double RAISE_RADIUS = 120.0;
   private static final int LAYERS_PER_TICK = 2;
   private static final double[] COS = new double[16];
   private static final double[] SIN = new double[16];

   static {
      for (int i = 0; i < 16; i++) {
         COS[i] = Math.cos(Math.PI / 8.0 * i);
         SIN[i] = Math.sin(Math.PI / 8.0 * i);
      }
   }

   /** What stands at a place in the Spire. NONE is left as the world made it. */
   public enum Part {
      NONE, AIR, FILL, PLAZA_A, PLAZA_B, PLAZA_LINE, WALL, WALL_ALT, BAND, WINDOW, BUTTRESS, FLOOR_A, FLOOR_B, FLOOR_RING, LIGHT, DAIS, CEILING, PILLAR,
      PILLAR_CAP, CORNICE, LAMP, FRAME, PORCH, STEP, ROOF, MERLON, HORN, HORN_TIP, NEEDLE, NEEDLE_VEIN, BEACON
   }

   /** Where the Spire stands and how much of it is up. Kept with the overworld. */
   public static final class State extends SavedData {
      public static final int UNSET = Integer.MIN_VALUE;
      public static final Codec<State> CODEC = RecordCodecBuilder.create(
         i -> i.group(Codec.INT.fieldOf("base").forGetter(s -> s.base), Codec.INT.fieldOf("next").forGetter(s -> s.next)).apply(i, State::new));
      public static final SavedDataType<State> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(SoloLeveling.MODID, "spire"), State::new, CODEC);
      /** The y of the ground floor, or UNSET before the Spire is raised. */
      int base;
      /** The next layer to lay, counted from the ground floor; the first is -FOUNDATION. */
      int next;

      public State() {
         this(UNSET, -FOUNDATION);
      }

      State(int base, int next) {
         this.base = base;
         this.next = next;
      }

      public boolean raised() {
         return this.base != UNSET;
      }

      public boolean complete() {
         return this.raised() && this.next >= BODY + CROWN;
      }

      public int base() {
         return this.base;
      }
   }

   private Spire() {
   }

   public static State state(ServerLevel overworld) {
      return overworld.getDataStorage().computeIfAbsent(State.TYPE);
   }

   /** The outer radius of a tier's wall: 26 at the bottom, 13 at the top. */
   public static int radius(int tier) {
      return 26 - (int)Math.round(Math.clamp(tier, 0, TIERS - 1) * 1.45);
   }

   /** The y, above the ground floor, of a tier's floor. */
   public static int floorOf(int tier) {
      return tier * TIER_HEIGHT;
   }

   /** True on one of eight lines out from the centre: every 45 degrees, from due east or (offset) from 22.5 degrees. */
   private static boolean spoke(int dx, int dz, boolean offset, double halfWidth) {
      for (int k = offset ? 1 : 0; k < 16; k += 2) {
         if (dx * COS[k] + dz * SIN[k] > 0.0 && Math.abs(dx * SIN[k] - dz * COS[k]) <= halfWidth) {
            return true;
         }
      }
      return false;
   }

   /** True at, or with reach 1 around, one of eight posts standing this far out on the offset lines. */
   private static boolean post(int dx, int dz, double distance, int reach) {
      for (int k = 1; k < 16; k += 2) {
         if (Math.abs(dx - (int)Math.round(distance * COS[k])) <= reach && Math.abs(dz - (int)Math.round(distance * SIN[k])) <= reach) {
            return true;
         }
      }
      return false;
   }

   private static int hash(int x, int y, int z) {
      int h = x * 73428767 ^ y * 912931 ^ z * 42317861;
      h ^= h >>> 13;
      h *= 0x5bd1e995;
      return (h ^ h >>> 15) & 0x7FFFFFFF;
   }

   /** What stands at a place: dx and dz from the centre, rel above the ground floor (below it is negative). */
   public static Part part(int dx, int rel, int dz) {
      double d = Math.sqrt(dx * dx + dz * dz);
      if (rel < -FOUNDATION || rel >= BODY + CROWN || d > PLAZA + 0.5) {
         return Part.NONE;
      }
      if (rel < 0) {
         if (rel < -1) {
            return Part.FILL;
         }
         return spoke(dx, dz, false, 0.8) ? Part.PLAZA_LINE : (int)Math.floor(d) / 3 % 2 == 0 ? Part.PLAZA_A : Part.PLAZA_B;
      }
      if (rel >= BODY) {
         return crown(dx, rel - BODY, dz, d);
      }
      int tier = rel / TIER_HEIGHT;
      int h = rel % TIER_HEIGHT;
      int r = radius(tier);
      int ax = Math.abs(dx);
      if (d > r + 0.5) {
         if (h == TIER_HEIGHT - 1 && d <= r + 2.5) {
            return d > r + 1.5 && spoke(dx, dz, false, 0.6) ? Part.LAMP : Part.CORNICE;
         }
         if (h == TIER_HEIGHT - 2 && d <= r + 1.5) {
            return Part.CORNICE;
         }
         // the first tier's buttresses spread at the foot like roots
         double reach = h >= 16 ? r + 1.5 : r + 2.2 + (tier == 0 ? Math.max(0, 13 - h) * 0.45 : 0.0);
         if (d <= reach && spoke(dx, dz, true, 1.0)) {
            return Part.BUTTRESS;
         }
         if (tier == 0 && h == 0 && dz > 0 && ax <= 4) {
            if (dz <= r + 4) {
               return Part.PORCH;
            }
            if (dz == r + 5) {
               return Part.STEP;
            }
         }
         // the ground round the foot of the tower is cleared so the gate and the lower tiers stand open
         return rel < CLEARED ? Part.AIR : Part.NONE;
      }
      if (d > r - 1.5) {
         if (tier == 0 && dz > 0 && ax <= 5 && h <= 11) {
            if (h >= 1 && (ax <= 3 && h <= 7 || ax <= 2 && h == 8 || ax <= 1 && h == 9)) {
               return Part.AIR;
            }
            if (ax == 0 && h == 10) {
               return Part.LIGHT;
            }
            if (ax <= 3 && h == 0) {
               return Part.PORCH;
            }
            if (ax <= 4 && h <= 10) {
               return Part.PILLAR;
            }
         }
         if (h == 0 || h == TIER_HEIGHT - 1) {
            return Part.BAND;
         }
         if (h >= 5 && h <= 14 && spoke(dx, dz, false, 0.6)) {
            return Part.WINDOW;
         }
         if (h >= 4 && h <= 15 && spoke(dx, dz, false, 1.7)) {
            return Part.FRAME;
         }
         return hash(dx, rel, dz) % 7 == 0 ? Part.WALL_ALT : Part.WALL;
      }
      if (h == 0) {
         if (d <= 1.5) {
            return Part.DAIS;
         }
         if (Math.abs(d - 5.0) <= 0.5) {
            return (dx + dz & 1) == 0 ? Part.LIGHT : Part.FLOOR_RING;
         }
         if (Math.abs(d - (r - 5.0)) <= 0.7 && spoke(dx, dz, false, 0.5)) {
            return Part.LIGHT;
         }
         return (int)Math.floor(d) / 2 % 2 == 0 ? Part.FLOOR_A : Part.FLOOR_B;
      }
      if (h == TIER_HEIGHT - 1) {
         return Math.abs(d - 4.0) <= 0.5 || Math.abs(d - r / 2.0) <= 0.7 && spoke(dx, dz, true, 0.5) ? Part.LIGHT : Part.CEILING;
      }
      if (post(dx, dz, r - 5.0, 0)) {
         return h == 9 ? Part.LIGHT : Part.PILLAR;
      }
      if ((h == 1 || h == TIER_HEIGHT - 2) && post(dx, dz, r - 5.0, 1)) {
         return Part.PILLAR_CAP;
      }
      return Part.AIR;
   }

   private static Part crown(int dx, int c, int dz, double d) {
      int top = radius(TIERS - 1);
      int needle = c < 8 ? 4 : c < 16 ? 3 : c < 24 ? 2 : c < 32 ? 1 : 0;
      if (c > 0 && d <= needle + 0.5) {
         return c == CROWN - 1 ? Part.BEACON : hash(dx, c, dz) % 3 == 0 ? Part.NEEDLE_VEIN : Part.NEEDLE;
      }
      if (c == 0) {
         return d <= top + 0.5 ? Part.ROOF : Part.NONE;
      }
      if (c <= 2 && d > top - 0.5 && d <= top + 0.5) {
         double turn = (Math.atan2(dz, dx) + Math.PI) / (Math.PI * 2.0);
         return c == 1 || (int)Math.floor(turn * 32.0) % 2 == 0 ? Part.MERLON : Part.NONE;
      }
      // eight horns lean out from the rim, four taller ones stand inside them, and two rings hang round the needle
      if (c <= 18 && (post(dx, dz, top - 1.0 + c / 5.0, 0) || c < 7 && post(dx, dz, top - 2.0 + c / 5.0, 0))) {
         return c == 18 ? Part.HORN_TIP : Part.HORN;
      }
      if (c <= 24) {
         for (int k = 0; k < 16; k += 4) {
            if (dx == (int)Math.round(8.0 * COS[k]) && dz == (int)Math.round(8.0 * SIN[k])) {
               return c == 24 ? Part.HORN_TIP : Part.HORN;
            }
         }
      }
      if (c == 30 && Math.abs(d - 7.0) <= 0.5 || c == 35 && Math.abs(d - 4.0) <= 0.5) {
         double turn = (Math.atan2(dz, dx) + Math.PI) / (Math.PI * 2.0);
         return (int)Math.floor(turn * 16.0) % 2 == 0 ? Part.BEACON : Part.NEEDLE_VEIN;
      }
      return Part.NONE;
   }

   /** The light a tier burns: cold at the foot, violet in the middle, ember at the top. */
   private static Block light(int tier) {
      return tier < 4 ? Blocks.SEA_LANTERN : tier < 8 ? Blocks.PEARLESCENT_FROGLIGHT : Blocks.SHROOMLIGHT;
   }

   private static Block accent(int tier) {
      return tier < 4 ? Blocks.DARK_PRISMARINE : tier < 8 ? Blocks.AMETHYST_BLOCK : Blocks.GILDED_BLACKSTONE;
   }

   static BlockState block(Part part, int rel) {
      int tier = Math.clamp(rel / TIER_HEIGHT, 0, TIERS - 1);
      boolean low = tier < 4;
      if (part == Part.STEP) {
         return Blocks.POLISHED_BLACKSTONE_STAIRS.defaultBlockState().setValue(net.minecraft.world.level.block.StairBlock.FACING, net.minecraft.core.Direction.NORTH);
      }
      Block block = switch (part) {
         case NONE, STEP -> null;
         case AIR -> Blocks.AIR;
         case FILL, PLAZA_B -> Blocks.DEEPSLATE_BRICKS;
         case PLAZA_A, FLOOR_A -> Blocks.POLISHED_DEEPSLATE;
         case PLAZA_LINE, PILLAR, CORNICE, MERLON, NEEDLE, PORCH -> Blocks.POLISHED_BLACKSTONE;
         case WALL -> low ? Blocks.DEEPSLATE_BRICKS : Blocks.POLISHED_BLACKSTONE_BRICKS;
         case WALL_ALT -> low ? Blocks.DEEPSLATE_TILES : Blocks.POLISHED_BLACKSTONE;
         case BAND, FLOOR_RING, FRAME -> accent(tier);
         case WINDOW, LIGHT, LAMP -> light(tier);
         case BUTTRESS -> low ? Blocks.POLISHED_DEEPSLATE : Blocks.SMOOTH_BASALT;
         case FLOOR_B, CEILING -> Blocks.DEEPSLATE_TILES;
         case DAIS, PILLAR_CAP -> Blocks.CHISELED_DEEPSLATE;
         case ROOF -> Blocks.POLISHED_BLACKSTONE_BRICKS;
         case HORN -> Blocks.SMOOTH_BASALT;
         case HORN_TIP -> Blocks.SHROOMLIGHT;
         case NEEDLE_VEIN -> Blocks.CRYING_OBSIDIAN;
         case BEACON -> Blocks.PEARLESCENT_FROGLIGHT;
      };
      return block == null ? null : block.defaultBlockState();
   }

   /** Lays one layer of the Spire round (cx, cz). */
   static void layLayer(ServerLevel level, int cx, int cz, int base, int rel) {
      int y = base + rel;
      if (y < level.getMinY() || y > level.getMaxY()) {
         return;
      }
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int dx = -PLAZA; dx <= PLAZA; dx++) {
         for (int dz = -PLAZA; dz <= PLAZA; dz++) {
            Part part = part(dx, rel, dz);
            if (part == Part.NONE) {
               continue;
            }
            pos.set(cx + dx, y, cz + dz);
            BlockState now = level.getBlockState(pos);
            if (part == Part.FILL && now.blocksMotion() && now.getFluidState().isEmpty()) {
               // the foundation only fills what is hollow under the plaza; solid ground stays as it is
               continue;
            }
            BlockState want = block(part, rel);
            if (now != want) {
               level.setBlock(pos, want, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            }
         }
      }
   }

   /** The whole Spire at once (tests and the test window). */
   public static void raiseNow(ServerLevel level, int cx, int cz, int base) {
      for (int rel = -FOUNDATION; rel < BODY + CROWN; rel++) {
         layLayer(level, cx, cz, base, rel);
      }
   }

   /**
    * The first free y above the ground at a column. Asks the chunk itself, loading it if need be: the level's own
    * getHeight answers with the bottom of the world for a chunk that is not loaded.
    */
   public static int surface(ServerLevel level, int x, int z) {
      return level.getChunk(x >> 4, z >> 4).getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15) + 1;
   }

   /** The ground floor's y for a Spire here: the middle height of the ground it will stand on, kept low enough to fit. */
   static int baseFor(ServerLevel level, int cx, int cz) {
      int[] heights = new int[9];
      heights[0] = surface(level, cx, cz);
      for (int k = 0; k < 8; k++) {
         heights[k + 1] = surface(level, cx + (int)Math.round(20.0 * COS[k * 2]), cz + (int)Math.round(20.0 * SIN[k * 2]));
      }
      java.util.Arrays.sort(heights);
      return Math.clamp(heights[4], MIN_BASE, MAX_BASE);
   }

   /** Starts raising the Spire at the centre of the world. False if it already stands or is going up. */
   public static boolean raise(ServerLevel overworld) {
      State state = state(overworld);
      if (state.raised()) {
         return false;
      }
      state.base = baseFor(overworld, 0, 0);
      state.next = -FOUNDATION;
      state.setDirty();
      for (ServerPlayer player : overworld.getServer().getPlayerList().getPlayers()) {
         player.sendSystemMessage(Component.translatable("spire.solo_leveling.risen").withColor(0xAA55FF));
      }
      overworld.playSound(null, 0.5, state.base, 0.5, SoundEvents.END_PORTAL_SPAWN, SoundSource.AMBIENT, 8.0F, 0.5F);
      return true;
   }

   /** True for a place that is part of the Spire or its plaza, whatever stands there. */
   public static boolean covers(int base, int x, int y, int z) {
      return base != State.UNSET && y >= base - FOUNDATION && y < base + BODY + CROWN && x * x + z * z <= (PLAZA + 1) * (PLAZA + 1);
   }

   private static boolean covers(Level level, BlockPos pos) {
      if (!(level instanceof ServerLevel server) || server.dimension() != Level.OVERWORLD || Math.abs(pos.getX()) > PLAZA + 1 || Math.abs(pos.getZ()) > PLAZA + 1) {
         return false;
      }
      return covers(state(server).base, pos.getX(), pos.getY(), pos.getZ());
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      ServerLevel overworld = event.getServer().overworld();
      State state = state(overworld);
      if (state.complete()) {
         return;
      }
      if (event.getServer().getTickCount() % 20 != 0 && !state.raised()) {
         return;
      }
      boolean near = false;
      for (ServerPlayer player : overworld.players()) {
         near |= player.getX() * player.getX() + player.getZ() * player.getZ() < RAISE_RADIUS * RAISE_RADIUS;
      }
      if (!near) {
         return;
      }
      if (!state.raised()) {
         if (Rings.ENABLED) {
            raise(overworld);
         }
         return;
      }
      for (int i = 0; i < LAYERS_PER_TICK && !state.complete(); i++) {
         layLayer(overworld, 0, 0, state.base, state.next++);
      }
      state.setDirty();
      if (state.complete()) {
         overworld.playSound(null, 0.5, state.base + 4.0, 0.5, SoundEvents.BEACON_ACTIVATE, SoundSource.AMBIENT, 8.0F, 0.5F);
      }
   }

   @SubscribeEvent
   public static void onBreak(BreakBlockEvent event) {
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
      if (Math.abs(event.getX()) > PLAZA + 1 || Math.abs(event.getZ()) > PLAZA + 1) {
         return;
      }
      EntitySpawnReason reason = event.getSpawnType();
      if ((reason == EntitySpawnReason.NATURAL || reason == EntitySpawnReason.CHUNK_GENERATION || reason == EntitySpawnReason.REINFORCEMENT
         || reason == EntitySpawnReason.PATROL) && event.getLevel() instanceof ServerLevel level
         && covers(level, BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
         event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
      }
   }
}
