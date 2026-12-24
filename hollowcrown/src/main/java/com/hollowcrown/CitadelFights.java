package com.hollowcrown;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The Citadel's six fights (owner 2026-12-22: "boss to boss", each falls once per hunter, "Cleared stays cleared").
 * A boss appears when a hunter who has not beaten it comes near its place. When it dies every hunter near it has
 * cleared it, and a chest of its loot is left where it stood. A boss nobody is near any more is taken away again.
 * The bosses are the pack's own monsters, by the owner's choice; a boss whose mod is missing simply does not appear.
 */
final class CitadelFights {
   /** A fight: its place (x, blocks above the ground floor or SURFACE, z), how near a hunter must come, and who stands there. */
   record Spot(int id, String name, double x, int up, double z, double near, String... types) {
   }

   static final int SURFACE = -1000;
   static final Spot[] SPOTS = {
         // the causeway: the warden of the route the hunter came by (pass, frost, ember, verdant)
         new Spot(0, "The Gate Warden", 0.5, SURFACE, 168.5, 18, "mowziesmobs:ferrous_wroughtnaut", "mowziesmobs:frostmaw", "cataclysm:ignis", "bosses_of_mass_destruction:void_blossom"),
         new Spot(1, "The Possessed Paladin", 0.5, 0, 58.5, 14, "legendary_monsters:posessed_paladin"),
         new Spot(2, "The Aptrgangr", 0.5, 0, -4.5, 14, "cataclysm:aptrgangr"),
         new Spot(3, "The Fractured Apostle", 2.5, 24, 2.5, 13, "legendary_monsters:fractured_apostle"),
         new Spot(4, "The Withered Abomination", 0.5, 64, -16.5, 14, "legendary_monsters:withered_abomination"),
         new Spot(5, "Maledictus", 0.5, 96, 10.5, 12, "cataclysm:maledictus")};
   private static final String CLEARED = "hc_citadel_cleared", ROUTE = "hc_citadel_route", TAG = "hc_citadel_boss_";
   private static final Map<Integer, UUID> LIVE = new HashMap<>();

   private CitadelFights() {
   }

   private static CompoundTag saved(Player player) {
      CompoundTag root = player.getPersistentData();
      if (!root.contains(Player.PERSISTED_NBT_TAG)) {
         root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
      }
      return root.getCompound(Player.PERSISTED_NBT_TAG);
   }

   static boolean cleared(Player player, int id) {
      return (saved(player).getInt(CLEARED) >> id & 1) != 0;
   }

   private static int y(ServerLevel level, Spot spot) {
      return spot.up == SURFACE ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(spot.x), (int) Math.floor(spot.z)) : Citadel.F + spot.up + 1;
   }

   static void onPlayerTick(PlayerTickEvent.Post event) {
      if (!Citadel.ENABLED || !(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0 || player.level().dimension() != Level.OVERWORLD || player.isSpectator()) {
         return;
      }
      double far = Math.hypot(player.getX(), player.getZ());
      if (far > 400) {
         // which of the four routes the hunter is coming by: frost from the north, ember from the east, verdant from the south, the pass from the west
         double a = Math.atan2(player.getZ(), player.getX());
         saved(player).putInt(ROUTE, Math.abs(a) > Math.PI * 0.75 ? Terrain.PASS : Math.abs(a) < Math.PI * 0.25 ? Terrain.EMBER_TRAIL : a < 0 ? Terrain.FROST_TRAIL : Terrain.VERDANT_TRAIL);
         return;
      }
      if (far > 330) {
         return;
      }
      ServerLevel level = player.serverLevel();
      for (Spot spot : SPOTS) {
         int y = y(level, spot);
         if (!cleared(player, spot.id) && Math.hypot(player.getX() - spot.x, player.getZ() - spot.z) <= spot.near && Math.abs(player.getY() - y) <= 7) {
            rouse(level, spot, y, player);
         }
      }
   }

   private static Entity living(ServerLevel level, Spot spot, int y) {
      UUID known = LIVE.get(spot.id);
      Entity entity = known == null ? null : level.getEntity(known);
      if (entity != null && entity.isAlive()) {
         return entity;
      }
      // one left from before the server last stopped
      List<Entity> found = level.getEntities((Entity) null, new AABB(spot.x - 80, y - 40, spot.z - 80, spot.x + 80, y + 40, spot.z + 80), e -> e.isAlive() && e.getTags().contains(TAG + spot.id));
      if (found.isEmpty()) {
         LIVE.remove(spot.id);
         return null;
      }
      LIVE.put(spot.id, found.get(0).getUUID());
      return found.get(0);
   }

   private static void rouse(ServerLevel level, Spot spot, int y, ServerPlayer player) {
      if (living(level, spot, y) != null) {
         return;
      }
      String name = spot.types[spot.types.length == 1 ? 0 : Math.floorMod(saved(player).getInt(ROUTE), spot.types.length)];
      EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(name)).orElse(null);
      Entity boss = type == null ? null : type.create(level);
      if (boss == null) {
         return;
      }
      boss.moveTo(spot.x, y, spot.z, player.getYRot() + 180, 0);
      if (boss instanceof Mob mob) {
         mob.finalizeSpawn(level, level.getCurrentDifficultyAt(boss.blockPosition()), MobSpawnType.EVENT, null);
         mob.setPersistenceRequired();
      }
      boss.addTag(TAG + spot.id);
      level.addFreshEntity(boss);
      LIVE.put(spot.id, boss.getUUID());
      for (ServerPlayer near : level.getPlayers(p -> p.distanceToSqr(spot.x, y, spot.z) < 48 * 48)) {
         near.displayClientMessage(Component.literal(spot.name + " bars the way."), true);
      }
   }

   static void onLevelTick(LevelTickEvent.Post event) {
      if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || level.getGameTime() % 100 != 0 || LIVE.isEmpty()) {
         return;
      }
      for (Spot spot : SPOTS) {
         UUID known = LIVE.get(spot.id);
         Entity boss = known == null ? null : level.getEntity(known);
         if (boss == null || !boss.isAlive()) {
            continue;
         }
         // nobody left to fight: the boss goes, and comes back whole when a hunter returns
         if (level.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(boss) < 96 * 96).isEmpty()) {
            boss.discard();
            LIVE.remove(spot.id);
         }
      }
   }

   static void onDeath(LivingDeathEvent event) {
      Entity dead = event.getEntity();
      if (!(dead.level() instanceof ServerLevel level)) {
         return;
      }
      for (Spot spot : SPOTS) {
         if (!dead.getTags().contains(TAG + spot.id)) {
            continue;
         }
         LIVE.remove(spot.id);
         List<ServerPlayer> hunters = level.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(dead) < 64 * 64);
         if (hunters.isEmpty()) {
            return;
         }
         for (ServerPlayer near : hunters) {
            CompoundTag saved = saved(near);
            saved.putInt(CLEARED, saved.getInt(CLEARED) | 1 << spot.id);
            near.displayClientMessage(Component.literal("Cleared: " + spot.name), false);
         }
         // its chest, where it first stood; one already there and emptied is filled again for the next hunter
         BlockPos pos = BlockPos.containing(spot.x, y(level, spot), spot.z);
         if (!level.getBlockState(pos).is(Blocks.CHEST) && !level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)) {
            // a rug or a plant gives way to it
            level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
         }
         if (level.getBlockEntity(pos) instanceof ChestBlockEntity chest && chest.isEmpty()) {
            chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "citadel/chests/boss")), level.random.nextLong());
         }
      }
   }
}
