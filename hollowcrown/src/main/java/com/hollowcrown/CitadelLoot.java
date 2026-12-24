package com.hollowcrown;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Which loot table a chest in the Citadel gets, by where it stands. The builders only place the chest. The tables are
 * `loot_table/citadel/`: common, medical, research, military, rare, and vault for the one sealed chest. A chest asks for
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
   private static final java.util.Map<BlockPos, String> KINDS = new java.util.HashMap<>();
   static {
      for (String chest : PLACED) {
         String[] s = chest.split(" ");
         KINDS.put(new BlockPos(Integer.parseInt(s[1]), Integer.parseInt(s[2]), Integer.parseInt(s[3])), s[0]);
      }
   }

   private CitadelLoot() {
   }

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

   private static void tell(Player player) {
      player.displayClientMessage(Component.literal("Sealed while Maledictus holds the throne."), true);
   }
}
