package com.hollowcrown;

import static com.hollowcrown.Citadel.*;
import static com.hollowcrown.RoomKit.*;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The basement under the vault: the Citadel's old admissions hall, eight-sided, with the shaft in its middle and the
 * brass car that goes down (owner, 2026-12-23: "a secret basement"; 2026-12-24: "push the lift into playable form because
 * i want to find it"). Design: docs/HOLLOW_CROWN.md, "Step one, the full design".
 *
 * <p>Solo Leveling finds the car by two blocks under its floor, a lodestone and a chiselled copper block below that, and
 * runs the dial, the floor menu and the ride. The whole place is one function of a block, so it can also be built into
 * a world made before it existed.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class Basement {
   /** The y of the basement's floor; how far down the shaft goes; the hall's half width and with its walls. */
   static final int B = F - 40, DEPTH = 60, HALL = 22, SHELL = 24;
   /** The stone that goes back up to the vault. */
   static final int STONE_Z = 19;
   private static final BlockState GRATE = Blocks.WAXED_COPPER_GRATE.defaultBlockState();
   private static final int[][] LAMPS = {{14, 6}, {14, -6}, {-14, 6}, {-14, -6}, {6, 14}, {6, -14}, {-6, 14}, {-6, -14}};

   private Basement() {
   }

   static void column(ChunkAccess chunk, int x, int z) {
      if (rho(x, z) > SHELL) {
         return;
      }
      for (int h = -DEPTH - 1; h <= SHELL; h++) {
         BlockState state = at(x, h, z);
         if (state != null) {
            set(chunk, x, B + h, z, state);
         }
      }
   }

   private static boolean disk(int x, int z) {
      return Math.hypot(x, z) <= 4.5;
   }

   /** The car's outer ring of cells. */
   private static boolean cage(int x, int z) {
      if (!disk(x, z)) {
         return false;
      }
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            if (!disk(x + dx, z + dz)) {
               return true;
            }
         }
      }
      return false;
   }

   private static boolean gate(int x, int z) {
      return Math.abs(x) <= 1 && z == 4;
   }

   private static boolean rail(int x, int z) {
      double d = Math.hypot(x, z);
      return Math.abs(x) == 2 && z >= 5 && z <= 8 || d > 7.4 && d <= 8.7 && !(Math.abs(x) <= 2 && z > 0);
   }

   /** What stands `h` above the basement's floor, or null where the rock is left as it is. */
   static BlockState at(int x, int h, int z) {
      double rho = rho(x, z), d = Math.hypot(x, z);
      if (rho > SHELL) {
         return null;
      }
      if (disk(x, z) && h >= -2 && h <= 7) {
         BlockState car = car(x, h, z, d);
         if (car != null) {
            return car;
         }
      }
      if (Math.abs(x) <= 2 && z >= 5 && z <= 8 && h == 0) {
         return Math.abs(x) == 2 ? BRONZE : z % 2 == 0 ? GRATE : COPPER;
      }
      if (h < 0) {
         return d <= 9.4 ? shaft(x, h, z, d) : h == -1 ? BRICK : null;
      }
      if (h == 0) {
         return d <= 7.4 ? AIR : floor(x, z, rho, d);
      }
      return hall(x, h, z, rho, d);
   }

   // ---- the car

   private static BlockState car(int x, int h, int z, double d) {
      if (h < 0) {
         // the two blocks Solo Leveling knows the car by hang under its floor
         return x == 0 && z == 0 ? h == -1 ? MARKER : COPPER_CARVED : h == -1 && d <= 2.5 ? BRONZE : null;
      }
      boolean ring = cage(x, z);
      if (h == 0) {
         return d < 0.8 ? COPPER_CARVED : ring ? BRONZE : Math.abs(d - 2.4) < 0.6 ? GRATE : COPPER;
      }
      // a low stepped roof: a rim of slabs round a brass crown
      if (h == 5) {
         return ring ? slab(Blocks.WAXED_CUT_COPPER_SLAB, false) : COPPER;
      }
      if (h == 6) {
         return d <= 2.3 ? d <= 1.1 ? COPPER_CARVED : x == 0 || z == 0 ? BRONZE : slab(Blocks.WAXED_CUT_COPPER_SLAB, false) : null;
      }
      if (h == 7) {
         return d < 0.8 ? Blocks.GOLD_BLOCK.defaultBlockState() : null;
      }
      if (ring) {
         if (gate(x, z)) {
            return h == 4 ? x == 0 ? GOLD : COPPER : AIR;
         }
         if (z == -4 && Math.abs(x) <= 1) {
            // the back wall, with a lit panel behind the dial
            return h == 3 && x == 0 ? FROG : h == 4 ? COPPER : x == 0 ? COPPER_CARVED : BRONZE;
         }
         if (Math.abs(x) == 2 && Math.abs(z) == 4) {
            return h == 4 ? COPPER_CARVED : COPPER;
         }
         if (h == 4) {
            return GRATE;
         }
         return h == 1 ? GRATE : join(Blocks.IRON_BARS, x, z, (a, b) -> cage(a, b) && !gate(a, b));
      }
      if (h == 1 && x == 0 && z == -3) {
         return FloorDial.state();
      }
      return h == 4 && x == 0 && z == 0 ? HANGING : AIR;
   }

   // ---- the shaft

   private static BlockState shaft(int x, int h, int z, double d) {
      if (h < -DEPTH) {
         return d <= 7.4 ? CRYING : null;
      }
      // the deeper, the more crystal
      int deep = Math.max(0, -h - 24);
      if (d > 7.4) {
         boolean face = d <= 8.4;
         if (face && Math.floorMod(h, 8) == 4 && spoke(x, z, 16)) {
            return FROG;
         }
         if (face && Math.floorMod(h, 8) == 0) {
            return BRONZE;
         }
         int p = dice(x, h + 500, z);
         return p < deep ? (p & 1) == 0 ? AMETHYST : CRYING : p > 88 ? CRACKED : BRICK;
      }
      if (h == -DEPTH) {
         int p = dice(x, 510, z);
         return p < 30 ? FROG : p < 70 ? AMETHYST : CRYING;
      }
      return h == -DEPTH + 1 && dice(x, 510, z) >= 30 && dice(x, 511, z) < 35 ? CLUSTER : AIR;
   }

   // ---- the hall

   private static BlockState floor(int x, int z, double rho, double d) {
      if (x == 0 && z == STONE_Z) {
         return CARVED;
      }
      if (rho > HALL) {
         return BRICK;
      }
      if (d <= 8.7) {
         return BRONZE;
      }
      if (Math.abs(x) <= 1 && Math.abs(z - STONE_Z) <= 1 || rho > HALL - 1) {
         return TRIM;
      }
      return spoke(x, z, 8) ? ONYX : (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0 ? POLISHED : INNER;
   }

   /** The height of the ceiling over a column: a shallow dome on eight walls. */
   private static int top(double rho) {
      return (int) Math.round(12 + 10 * Math.sqrt(Math.max(0, 1 - rho * rho / 529.0)));
   }

   private static BlockState hall(int x, int h, int z, double rho, double d) {
      int top = top(Math.min(rho, HALL)), lat = CitadelKeep.lateral(x, z), off = lat >= 100 ? lat - 100 : lat;
      boolean rib = spoke(x, z, 8) && d > 3;
      if (rho > HALL) {
         return h > top + 1 ? null : wall(x, h, z, rho, lat, off);
      }
      if (h >= top) {
         return h > top + 1 ? null : rib ? TUFF_CARVED : dice(x, h + 520, z) < 12 ? CRACKED : INNER_DARK;
      }
      if (rib && h == top - 1 && ((int) rho == 9 || (int) rho == 17)) {
         return FROG;
      }
      if (rib && h == top - 1) {
         return TUFF_BRICK;
      }
      // the winding gear over the car, and its four chains
      if (h >= 18 && d <= 4.5) {
         return h == 18 ? d > 3.4 || Math.abs(x) <= 1 || Math.abs(z) <= 1 ? BRONZE : GRATE : h == 19 && d <= 2.5 ? COPPER_CARVED : AIR;
      }
      if (h >= 6 && h < 18 && (Math.abs(x) == 2 && z == 0 || x == 0 && Math.abs(z) == 2)) {
         return CHAIN;
      }
      if (h == 1 && rail(x, z)) {
         return join(Blocks.IRON_BARS, x, z, Basement::rail);
      }
      // eight lamps on long chains, four lanterns to each
      for (int[] lamp : LAMPS) {
         int out = Math.abs(x - lamp[0]) + Math.abs(z - lamp[1]);
         if (out <= 1 && (h == 6 || h == 7 || out == 0 && h > 7)) {
            return out == 0 ? h == 6 ? AMETHYST : h == 7 ? COPPER_CARVED : CHAIN : h == 7 ? GRATE : HANGING;
         }
      }
      return h <= 3 ? furniture(x, h, z, rho, d) : AIR;
   }

   private static BlockState wall(int x, int h, int z, double rho, int lat, int off) {
      boolean face = rho <= HALL + 1;
      if (z < -HALL && Math.abs(x) <= 7 && lat < 100) {
         return dial(x, h, face);
      }
      if (lat < 100 && off <= 2 && h >= 3 && h <= 8 && arch(off, h - 3, 2.5, 3.0, 2.5)) {
         // tall windows onto the crystal behind the walls
         return face ? PURPLE : FROG;
      }
      if (h == 1) {
         return ONYX;
      }
      if (h == 5 && lat < 100 && off == 7) {
         // lamps let into the piers between the windows
         return FROG;
      }
      if (lat < 100 && off >= 8 || h == 11) {
         return TUFF_BRICK;
      }
      if (lat < 100 && off <= 4 && h <= 9 && (off >= 3 || h == 2 || h == 9)) {
         return TRIM;
      }
      int p = dice(x, h + 540, z);
      return p < 10 ? CRACKED : p < 40 ? INNER_DARK : BRICK;
   }

   /** The great dial on the north wall, 13 across: a mark for every two floors. Its hand moves, so Solo Leveling draws it (client.LiftView). */
   private static BlockState dial(int x, int h, boolean face) {
      double q = Math.hypot(x, h - 8);
      if (!face || q > 6.6) {
         return h == 1 ? ONYX : BRICK;
      }
      if (q > 5.6) {
         return BRONZE;
      }
      if (q < 0.8) {
         return AMETHYST;
      }
      double turn = Math.atan2(x, h - 8) / (Math.PI / 5), off = Math.abs(turn - Math.round(turn));
      if (q > 4.4) {
         return off < 0.17 ? GOLD : ONYX;
      }
      return ONYX;
   }

   private static BlockState furniture(int x, int h, int z, double rho, double d) {
      if (rho > HALL - 1.5 || d < 10) {
         return AIR;
      }
      int ax = Math.abs(x), az = Math.abs(z);
      if (h == 1 && ax <= 1 && z >= 10 && z <= 17) {
         return RUNNER;
      }
      // waiting benches, three rows a side, all looking at the shaft
      if (az <= 3 && (ax == 13 || ax == 16 || ax == 19)) {
         return h == 1 ? seat(x > 0 ? Direction.EAST : Direction.WEST) : AIR;
      }
      // the admissions desk with its ledger, and shelves of records behind it
      if (z == 14 && x >= -10 && x <= -5) {
         return h == 1 ? DESK : h == 2 ? x == -7 ? lectern(Direction.NORTH) : x == -10 ? candles(3, false) : x == -5 ? POTTED[2] : AIR : AIR;
      }
      if (z == 17 && x >= -11 && x <= -5) {
         return h <= 3 ? BOOKS : AIR;
      }
      // trolleys left where they were last needed
      if (x >= 6 && x <= 12 && (z == 13 || z == 14 || z == 16 || z == 17) && x % 3 == 0) {
         return h == 1 ? TABLE : h == 2 ? WHITE_RUG : AIR;
      }
      // crystals that have come up from below
      int p = dice(Math.floorDiv(x, 2), 560, Math.floorDiv(z, 2));
      if (p < 5 && z < 9) {
         int q = dice(x, 561, z);
         return h == 1 ? q < 60 ? AMETHYST : q < 85 ? CLUSTER : AIR : h == 2 && q < 45 ? q < 14 ? AMETHYST : CLUSTER : h == 3 && q < 14 ? CLUSTER : AIR;
      }
      return AIR;
   }

   // ---- a world made before the basement

   /** Runs before Solo Leveling looks for the hall with the floor menu in it. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onStarted(ServerStartedEvent event) {
      ServerLevel level = event.getServer().overworld();
      Clears clears = Clears.of(level);
      if (!ENABLED || !HollowCrown.owns(level.getChunkSource().getGenerator())) {
         return;
      }
      if (clears.basement < 1) {
         BlockPos old = new BlockPos(0, Lift.VAULT_FLOOR - 1, 0);
         level.getChunk(0, 0);
         if (!level.getBlockState(new BlockPos(0, B - 1, 0)).is(Blocks.LODESTONE)) {
            if (!level.getBlockState(old).is(Blocks.LODESTONE)) {
               HollowCrown.LOG.warn("No basement: this world's Citadel is older than its vault");
               return;
            }
            build(level, old);
         }
         clears.basement = 1;
         clears.setDirty();
      }
      KeepVault.show(level, clears.bits);
   }

   private static void build(ServerLevel level, BlockPos old) {
      long began = System.nanoTime();
      int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS, laid = 0;
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int x = -SHELL; x <= SHELL; x++) {
         for (int z = -SHELL; z <= SHELL; z++) {
            for (int h = -DEPTH - 1; h <= SHELL; h++) {
               BlockState state = at(x, h, z);
               if (state != null && level.setBlock(pos.set(x, B + h, z), state, flags)) {
                  laid++;
               }
            }
            if (Math.hypot(x, z) <= 7.4) {
               // the dais comes up out of the vault's floor
               level.setBlock(pos.set(x, Lift.VAULT_FLOOR, z), KeepVault.ground(x, z, Math.hypot(x, z)), flags);
            }
         }
      }
      level.setBlock(old, Blocks.SMOOTH_BASALT.defaultBlockState(), flags);
      HollowCrown.LOG.info("The basement was built under this world's Citadel: {} blocks in {} ms", laid, (System.nanoTime() - began) / 1000000L);
   }

   // ---- its rules

   static boolean covers(Level level, BlockPos pos) {
      return ENABLED && level instanceof ServerLevel && level.dimension() == Level.OVERWORLD && pos.getY() >= B - DEPTH - 2 && pos.getY() <= B + SHELL && rho(pos.getX(), pos.getZ()) <= SHELL + 1
            && Clears.of((ServerLevel) level).basement > 0;
   }

   @SubscribeEvent
   public static void onBreak(BlockEvent.BreakEvent event) {
      if (!event.getPlayer().isCreative() && event.getLevel() instanceof Level level && covers(level, event.getPos())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onPlace(BlockEvent.EntityPlaceEvent event) {
      if (!(event.getEntity() instanceof Player player && player.isCreative()) && event.getLevel() instanceof Level level && covers(level, event.getPos())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onBlast(net.neoforged.neoforge.event.level.ExplosionEvent.Detonate event) {
      event.getAffectedBlocks().removeIf(pos -> covers(event.getLevel(), pos));
   }

   @SubscribeEvent
   public static void onSpawn(MobSpawnEvent.PositionCheck event) {
      if (event.getLevel() instanceof ServerLevel level && covers(level, BlockPos.containing(event.getX(), event.getY(), event.getZ()))) {
         event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
      }
   }

   /** Falling down the shaft is no death: the hunter is set back on the floor before the bottom. */
   @SubscribeEvent
   public static void onFall(PlayerTickEvent.Post event) {
      if (ENABLED && event.getEntity() instanceof ServerPlayer player && player.level().dimension() == Level.OVERWORLD && player.getY() < B - 24 && player.getY() > B - DEPTH - 3
            && Math.hypot(player.getX() - 0.5, player.getZ() - 0.5) < 8.5 && !player.isSpectator() && !player.isCreative() && Clears.of(player.serverLevel()).basement > 0) {
         player.teleportTo(player.serverLevel(), 0.5, B + 1, 11.5, 180, 0);
         player.setDeltaMovement(0, 0, 0);
         player.fallDistance = 0;
      }
   }
}
