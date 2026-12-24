package com.hollowcrown;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The walk through the Citadel's guarded rooms in a real game, "[citadel walk]" in the log. Two runs:
 * -Dhollowcrown.citadelwalk=true with a screenshot run that visits each room twice (docs/overhaul/enemies.md): the
 * company is checked, then killed, then the room must stay empty; in the vault every chest is opened.
 * -Dhollowcrown.citadelreload=true opens that world again and steps into every room: nothing may appear.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class CitadelWalk {
   private static final boolean WALK = Boolean.getBoolean("hollowcrown.citadelwalk"), RELOAD = Boolean.getBoolean("hollowcrown.citadelreload");
   private static final int KILL = Integer.getInteger("hollowcrown.shots.wait", 160) + 15;
   private static final Map<Integer, Integer> SEEN = new HashMap<>(), GONE = new HashMap<>();
   private static int vault, step, wrong;
   /** The reload run is over. */
   public static volatile boolean over;

   private CitadelWalk() {
   }

   private static void check(boolean ok, String what) {
      HollowCrown.LOG.info("[citadel walk] {} {}", ok ? "PASS" : "FAIL", what);
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      MinecraftServer server = event.getServer();
      if (!WALK && !RELOAD || over || server.getPlayerList().getPlayers().isEmpty()) {
         return;
      }
      ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
      if (server.getWorldData().getDifficulty() != Difficulty.NORMAL) {
         server.setDifficulty(Difficulty.NORMAL, true);
      }
      ServerLevel level = server.overworld();
      if (RELOAD) {
         reload(level, player);
         return;
      }
      if (player.getY() < Citadel.F - 5 && Math.hypot(player.getX(), player.getZ()) < 11) {
         chests(level, player);
         return;
      }
      for (CitadelHostiles.Section s : CitadelHostiles.SECTIONS) {
         if (CitadelHostiles.in(s, player, 0)) {
            room(level, player, s);
         }
      }
   }

   private static void room(ServerLevel level, ServerPlayer player, CitadelHostiles.Section s) {
      int t = SEEN.merge(s.id(), 1, Integer::sum);
      List<Entity> company = CitadelHostiles.company(level, s);
      String name = s.id() + " " + s.name();
      if (t == 45) {
         StringBuilder who = new StringBuilder();
         boolean clear = company.size() == s.mobs().length;
         for (Entity e : company) {
            boolean inside = CitadelHostiles.in(s, e, 1.5), free = level.noCollision(e, e.getBoundingBox().deflate(0.01, 0.1, 0.01));
            clear &= inside && free;
            who.append(String.format(" %s %.1f wide %.1f high at %s%s%s;", BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()), e.getBbWidth(), e.getBbHeight(), e.blockPosition().toShortString(),
                  inside ? "" : " OUT OF THE ROOM", free ? "" : " IN A BLOCK"));
         }
         check(clear, name + ": " + company.size() + " of " + s.mobs().length + ";" + who);
      }
      if (t >= KILL && !company.isEmpty() && t % 5 == 0) {
         company.forEach(e -> {
            e.igniteForSeconds(5); // a Mutant Zombie gets up three times more unless it burns when it falls
            e.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
         });
      }
      boolean cleared = (CitadelHostiles.cleared(player) >> s.id() & 1) != 0;
      if (t > KILL && cleared && company.isEmpty()) {
         int quiet = GONE.merge(s.id(), 1, Integer::sum);
         if (quiet == 45) { // two more looks by the rouser have passed
            check(true, name + ": cleared " + (t - 45 - KILL) + " ticks after the kill, nothing came back");
         }
      } else if (GONE.containsKey(s.id()) && GONE.get(s.id()) < 1000) {
         GONE.put(s.id(), 1000);
         check(false, name + ": something came back");
      }
   }

   private static BlockPos place(String line) {
      String[] p = line.split(" ");
      return new BlockPos(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
   }

   private static void chests(ServerLevel level, ServerPlayer player) {
      int t = ++vault - 20, n = CitadelCheck.CHESTS.length;
      if (t >= 0 && t < n) {
         BlockPos pos = place(CitadelCheck.CHESTS[t]);
         level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
      } else if (t >= n + 60 && t < 2 * n + 60) {
         String line = CitadelCheck.CHESTS[t - n - 60];
         BlockPos pos = place(line);
         BlockEntity entity = level.getBlockEntity(pos);
         String table = entity == null ? "" : entity.saveWithoutMetadata(level.registryAccess()).toString();
         boolean right = table.contains("citadel/chests/" + line.split(" ")[0] + "\"");
         String more = "";
         if (pos.equals(CitadelLoot.SEALED)) {
            player.setGameMode(GameType.SURVIVAL);
            boolean shut = open(level, player, pos).isEmpty();
            CompoundTag saved = CitadelHostiles.saved(player);
            saved.putInt("hc_citadel_cleared", saved.getInt("hc_citadel_cleared") | 1 << CitadelLoot.MALEDICTUS);
            right &= shut;
            more = shut ? " (shut before Maledictus fell)" : " (OPENED before Maledictus fell)";
         }
         List<ItemStack> held = open(level, player, pos);
         player.setGameMode(GameType.CREATIVE);
         StringBuilder what = new StringBuilder();
         held.forEach(i -> what.append(' ').append(i.getCount()).append(' ').append(BuiltInRegistries.ITEM.getKey(i.getItem()).toString().replace("minecraft:", "")).append(','));
         check(right && !held.isEmpty(), "chest " + line + more + ", " + BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()) + (right ? "" : " WRONG TABLE " + table) + ":" + what);
      } else if (t == 2 * n + 60) {
         for (String line : CitadelCheck.CHESTS) {
            BlockPos pos = place(line);
            level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, false);
         }
         check(Long.bitCount(CitadelHostiles.cleared(player)) == SEEN.size(), Long.bitCount(CitadelHostiles.cleared(player)) + " of the " + SEEN.size() + " rooms visited are cleared at the end");
      }
   }

   /** What a chest shows the player who clicks it; empty when it does not open. */
   private static List<ItemStack> open(ServerLevel level, ServerPlayer player, BlockPos pos) {
      player.gameMode.useItemOn(player, level, ItemStack.EMPTY, InteractionHand.MAIN_HAND, new BlockHitResult(pos.getCenter(), Direction.UP, pos, false));
      if (player.containerMenu == player.inventoryMenu) {
         return List.of();
      }
      List<ItemStack> held = player.containerMenu.slots.stream().filter(s -> s.container != player.getInventory()).map(s -> s.getItem().copy()).filter(i -> !i.isEmpty()).toList();
      player.closeContainer();
      return held;
   }

   private static void reload(ServerLevel level, ServerPlayer player) {
      int t = step++ - 60, n = CitadelHostiles.SECTIONS.size();
      if (t < 0) {
         return;
      }
      if (t == 0) {
         check(Long.bitCount(CitadelHostiles.cleared(player)) == n, "after the reload " + Long.bitCount(CitadelHostiles.cleared(player)) + " of " + n + " rooms are still cleared");
      }
      int i = t / 25;
      CitadelHostiles.Section s = CitadelHostiles.SECTIONS.get(Math.min(i, n - 1));
      if (i < n) {
         if (t % 25 == 0) {
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.teleportTo(level, (s.x1() + s.x2() + 1) / 2.0, Citadel.F + s.up() + 3.0, (s.z1() + s.z2() + 1) / 2.0, 0, 0);
         } else if (t % 25 == 24 && (!CitadelHostiles.in(s, player, 0) || !CitadelHostiles.company(level, s).isEmpty())) {
            wrong++;
            check(false, s.id() + " " + s.name() + (CitadelHostiles.in(s, player, 0) ? ": something came back after the reload" : ": the hunter is not in the room"));
         }
      } else if (t == 25 * n) {
         check(wrong == 0, n + " rooms entered after the reload, " + wrong + " with anything in them");
         // the other way round, so an empty room proves something: forget one room and its company must stand there
         CompoundTag saved = CitadelHostiles.saved(player);
         saved.putLong(CitadelHostiles.CLEARED, saved.getLong(CitadelHostiles.CLEARED) & ~(1L << s.id()));
      } else if (t == 25 * n + 45) {
         check(CitadelHostiles.company(level, s).size() == s.mobs().length, "a room taken off the list fills again");
         over = true;
      }
   }
}
