package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Which loot table a chest in the Citadel gets, by where it stands. The builders only place the chest. The tables are
 * `loot_table/citadel/`: stash, common, medical, research, military, rare, hoard, and vault for the one sealed chest. A chest asks for
 * `citadel/chests/...`, which only passes on to the table of that name: Solo Leveling adds its own finds to any table
 * with "chest" in its id. The list of chests is in docs/overhaul/enemies.md.
 *
 * Also the seal on the vault's best chest (owner 2026-12-23: "the vault's best loot locked behind Maledictus").
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class CitadelLoot {
   /** The vault's east chest: only a hunter who has beaten Maledictus may open it. The west one is open to all. */
   static final BlockPos SEALED = new BlockPos(8, Lift.VAULT_FLOOR + 1, 0);
   /** Maledictus' place in {@link CitadelFights#SPOTS}. */
   static final int MALEDICTUS = 5;

   /** The chests added on 2026-12-23 (owner: far too few), each with the kind its place deserves, as the room pages list them. */
   static final String[] PLACED = {"rare 1 124 -43", "rare 5 217 -7", "rare 2 177 -43", "military 8 177 2", "military 4 177 10", "medical -4 169 -8", "medical 8 169 13",
         "medical 0 169 -38", "research 21 169 -7", "research -21 153 7", "rare -1 185 24", "common -59 121 41", "medical -58 131 26", "rare -59 143 23",
         "medical -48 151 22", "common -37 151 31", "common -34 151 14", "medical -47 121 58", "medical -53 121 69", "military -52 131 56", "common -49 132 67",
         "rare -49 143 59", "military -69 141 60", "rare -63 141 77", "common -62 121 95", "medical -47 131 94", "military -21 121 108", "military 24 131 100",
         "military -40 141 -14", "medical 39 151 -14", "common -17 131 108", "military -6 141 115", "rare -35 151 -37", "research 32 141 -15", "common 31 177 9",
         "rare -37 185 0", "medical 18 120 39", "common -27 121 81", "common 52 121 15", "medical 51 121 83", "medical 58 121 94", "research 60 131 29",
         "research 67 132 47", "research 53 131 82", "research 64 131 86", "common 49 141 16", "military 50 142 47", "rare 64 141 48", "medical 49 141 69",
         "common 48 151 24", "rare 60 151 38", "medical 63 121 47", "research 47 131 47", "military 53 141 41"};
   /**
    * The chests added on 2026-12-24 (owner: "add more chests, some with weaker loot some with stronger loot. exploring it
    * isnt very rewrading"): kind, place, and the way it faces. A stash is the small find of a quiet room; a hoard, the best
    * there is short of a boss, stands where nobody sees it from the way through. Found by walking the real castle
    * (tools/find-chests.sh). Unlike the older ones no room builder sets them: {@link #column} does, and {@link #onPlayerTick}
    * in a castle made before them. AN INDEX IS FOR EVER once installed: only add at the end.
    */
   static final String[] ADDED = {"hoard -30 121 -38 south", "hoard -40 145 -7 east", "hoard 40 153 -7 west", "hoard -61 131 95 east", "hoard 31 151 -19 south",
         "hoard 36 141 32 north", "hoard 12 217 3 west", "hoard -5 153 -23 south", "hoard 10 169 25 north", "hoard 53 121 34 south",
         "hoard -36 131 15 south", "hoard 53 131 69 south", "hoard 31 178 -9 east", "hoard 10 185 22 west", "rare -12 121 -22 north",
         "rare 22 121 12 east", "rare 57 141 67 north", "rare -53 141 69 south", "rare 53 131 58 south", "rare 40 185 8 west",
         "rare -40 121 8 east", "military -5 121 122 east", "military 40 121 8 west", "military -37 131 -38 south", "medical 48 121 -33 west",
         "medical -21 169 8 north", "medical -36 121 48 west", "medical -63 121 67 east", "medical 36 169 -8 south", "medical -36 121 15 south",
         "research 30 131 -33 east", "research -65 131 58 south", "research 59 131 15 south", "research 69 131 67 north", "research 69 131 76 east",
         "research 23 161 -5 west", "common 55 121 58 south", "common -20 177 -7 west", "common -40 169 8 east", "stash 20 169 7 east",
         "stash -20 169 -7 west", "stash 21 177 -7 south", "stash 19 177 1 south", "stash 12 177 22 west", "stash -6 177 -10 north",
         "stash -40 177 8 east", "stash -48 121 24 west", "stash -56 121 78 east", "stash -55 131 48 west", "stash -37 141 56 east",
         "stash 60 121 28 west", "stash 36 121 55 east", "stash 36 121 67 east", "stash 72 121 76 west", "stash 10 121 100 west",
         "stash 25 121 104 north", "stash -8 131 107 south", "stash 23 145 5 west", "stash -36 121 92 north", "stash -57 141 42 west",
         "stash -43 131 42 west", "stash 40 141 14 west", "stash 36 131 91 south", "stash 49 121 22 north", "stash -22 121 -12 west"};
   private static final List<BlockPos> ADDED_AT = new ArrayList<>(), HOARDS = new ArrayList<>();
   private static final java.util.Map<BlockPos, String> KINDS = new java.util.HashMap<>();
   static {
      for (String chest : ADDED) {
         String[] s = chest.split(" ");
         BlockPos pos = new BlockPos(Integer.parseInt(s[1]), Integer.parseInt(s[2]), Integer.parseInt(s[3]));
         KINDS.put(pos, s[0]);
         ADDED_AT.add(pos);
         if (s[0].equals("hoard")) {
            HOARDS.add(pos);
         }
      }
      for (String chest : PLACED) {
         String[] s = chest.split(" ");
         KINDS.put(new BlockPos(Integer.parseInt(s[1]), Integer.parseInt(s[2]), Integer.parseInt(s[3])), s[0]);
      }
   }

   private CitadelLoot() {
   }

   private static BlockState added(int i) {
      return Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.byName(ADDED[i].split(" ")[4]));
   }

   /** The added chests of one column, set last over what the rooms left free. */
   static void column(ChunkAccess chunk, int x, int z) {
      for (int i = 0; i < ADDED.length; i++) {
         BlockPos pos = ADDED_AT.get(i);
         if (pos.getX() == x && pos.getZ() == z) {
            Citadel.set(chunk, x, pos.getY(), z, added(i));
         }
      }
   }

   /** A castle made before the added chests gets each of them once, when a hunter first comes near. */
   static void onPlayerTick(PlayerTickEvent.Post event) {
      if (!Citadel.ENABLED || !(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 11 || player.level().dimension() != Level.OVERWORLD
            || Math.abs(player.getX()) > 160 || Math.abs(player.getZ()) > 190 || !HollowCrown.owns(player.serverLevel().getChunkSource().getGenerator())) {
         return;
      }
      ServerLevel level = player.serverLevel();
      Clears clears = Clears.of(level);
      for (int i = 0; i < ADDED.length; i++) {
         BlockPos pos = ADDED_AT.get(i);
         if (clears.chests.get(i) || pos.distSqr(player.blockPosition()) > 64 * 64 || !level.isLoaded(pos)) {
            continue;
         }
         // in a newer castle it stands there already; where a hunter has put something, theirs stays
         if (level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
            level.setBlock(pos, added(i), Block.UPDATE_CLIENTS);
            if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest) {
               chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.parse(table(pos.getX(), pos.getY(), pos.getZ()))), level.random.nextLong());
            }
         }
         clears.chests.set(i);
         clears.setDirty();
      }
   }

   /** Finding a hoard is told once, with how many of them this hunter has found. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onHoard(PlayerInteractEvent.RightClickBlock event) {
      int hoard = event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD ? HOARDS.indexOf(event.getPos()) : -1;
      if (hoard < 0 || !(event.getLevel().getBlockState(event.getPos()).getBlock() instanceof ChestBlock) || event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) {
         return;
      }
      net.minecraft.nbt.CompoundTag saved = CitadelHostiles.saved(event.getEntity());
      int found = saved.getInt(FOUND), now = found | 1 << hoard;
      if (now != found) {
         saved.putInt(FOUND, now);
         event.getEntity().displayClientMessage(Component.literal("Hidden hoard found: " + Integer.bitCount(now) + " of " + HOARDS.size()).withColor(0xFFD65A), true);
      }
   }

   static final String FOUND = "hc_citadel_hoards";

   static String table(int x, int y, int z) {
      return HollowCrown.MODID + ":citadel/chests/" + (SEALED.getX() == x && SEALED.getY() == y && SEALED.getZ() == z ? "vault" : kind(x, y - Citadel.F, z));
   }

   /** The kind of room at a spot, `up` blocks above the ground floor. */
   static String kind(int x, int up, int z) {
      String placed = KINDS.get(new BlockPos(x, up + Citadel.F, z));
      if (placed != null) {
         return placed;
      }
      if (Math.abs(x) <= 25 && z >= -50 && z <= 25) {
         return keep(x, up, z);
      }
      if (Math.hypot(x - 70, z - 104) <= 14) {
         return "medical"; // the glass garden
      }
      if (up > 55) {
         // the tops of the outer winding stairs: observatory, rookery, herb loft
         return z < 0 ? x < 0 ? "research" : "common" : "medical";
      }
      if (z > 97 && Math.abs(x) <= 27) {
         return "military"; // the gatehouse, its two towers and the south range
      }
      for (Citadel.Block b : Citadel.BLOCKS) {
         if (b.holds(x, z)) {
            return switch (b.id()) {
               case Citadel.A -> up < 30 ? "medical" : "common"; // the long ward's storey holds only belongings
               case Citadel.B -> up < 10 ? "medical" : "common"; // above the consulting rooms people lived
               case Citadel.D -> up < 10 ? "common" : "research";
               case Citadel.E -> x >= 55 && up >= 20 && z >= 69 ? "rare" : "research"; // the artifact vault
               case Citadel.FF -> "research";
               case Citadel.NW -> up >= 40 ? "rare" : "common"; // the sealed council
               default -> "common";
            };
         }
      }
      return "common";
   }

   private static String keep(int x, int up, int z) {
      if (up < 0) {
         return "rare"; // the vault
      }
      if (up >= 90 && Math.abs(x) > 12) {
         // the tops of the four stair turrets: relic shrine, still room, armoury, map room
         return z < 0 ? x < 0 ? "rare" : "medical" : x < 0 ? "military" : "research";
      }
      if (up >= 64) {
         return "rare"; // chapel, throne room, bells, observation room
      }
      if (up >= 56) {
         return x < -8 && z > 0 ? "research" : "common"; // the collector
      }
      if (up >= 48) {
         return z < -8 ? "medical" : "common"; // the chief physician's study
      }
      if (up >= 24) {
         return up >= 40 && z > -30 && z < -20 ? "rare" : "research"; // the bay closed off behind the library's shelves
      }
      return "common";
   }

   /** The sealed chest and the blocks touching it: a second chest beside it would open both, a hopper under it would empty it. */
   private static boolean sealed(Level level, BlockPos pos, Player player) {
      return Citadel.ENABLED && level instanceof ServerLevel && level.dimension() == Level.OVERWORLD && pos.distManhattan(SEALED) <= 1 && !player.isCreative()
            && !CitadelFights.cleared(player, MALEDICTUS);
   }

   // by place, not by block: Lootr puts its own chest there
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onUse(PlayerInteractEvent.RightClickBlock event) {
      if (sealed(event.getLevel(), event.getPos(), event.getEntity())) {
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.FAIL);
         tell(event.getEntity());
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onBreak(BlockEvent.BreakEvent event) {
      if (event.getLevel() instanceof Level level && sealed(level, event.getPos(), event.getPlayer())) {
         event.setCanceled(true);
         tell(event.getPlayer());
      }
   }

   /** Building is free everywhere else, but nothing goes against the sealed chest: a hopper would empty it. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onPlace(BlockEvent.EntityPlaceEvent event) {
      if (event.getEntity() instanceof Player player && event.getLevel() instanceof Level level && sealed(level, event.getPos(), player)) {
         event.setCanceled(true);
         tell(player);
      }
   }

   private static void tell(Player player) {
      player.displayClientMessage(Component.literal("Sealed while Maledictus holds the throne."), true);
   }
}
