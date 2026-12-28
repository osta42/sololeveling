package com.hollowcrown;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The Citadel's six fights (owner 2026-12-22: "boss to boss", each falls once, and since 2026-12-23 for the whole server, "Cleared stays cleared").
 * A boss appears when a hunter who has not beaten it comes near its place. When it dies every hunter near it has
 * cleared it, and once its body is gone a chest of its loot is left where it stood. A boss nobody is near any more is taken away again.
 * Where a boss has fallen hangs a bell: rung, it calls that boss back for whoever missed the fight or wants it again. The
 * Citadel stays cleared whatever comes of it, the chest is filled again only if someone there had never beaten that boss,
 * and a boss beaten again does not answer for a day.
 * The bosses are the pack's own monsters, by the owner's choice; a boss whose mod is missing simply does not appear.
 */
final class CitadelFights {
   /** A fight: its place (x, blocks above the ground floor or SURFACE, z), how near a hunter must come, and who stands there. */
   record Spot(int id, String name, double x, int up, double z, double near, String... types) {
   }

   static final int SURFACE = -1000;
   static final Spot[] SPOTS = {
         // the causeway: the warden of the route the hunter came by, in Terrain's order: pass, frost, ember, verdant. Since 2026-12-27 the
         // Void Blossom bars three of them and the Frostmaw keeps the north (owner: "remove him and ignis from the cirtadel jsut do the
         // plant for the river"). Four entries all the same: the route picks by its number
         new Spot(0, "The Gate Warden", 0.5, SURFACE, 168.5, 18, "bosses_of_mass_destruction:void_blossom", "mowziesmobs:frostmaw", "bosses_of_mass_destruction:void_blossom", "bosses_of_mass_destruction:void_blossom"),
         new Spot(1, "The Possessed Paladin", 0.5, 0, 58.5, 14, "legendary_monsters:posessed_paladin"),
         new Spot(2, "The Aptrgangr", 0.5, 0, -4.5, 14, "cataclysm:aptrgangr"),
         new Spot(3, "The Fractured Apostle", 2.5, 24, 2.5, 13, "legendary_monsters:fractured_apostle"),
         new Spot(4, "The Withered Abomination", 0.5, 64, -16.5, 14, "legendary_monsters:withered_abomination"),
         new Spot(5, "Maledictus", 0.5, 96, 10.5, 12, "cataclysm:maledictus")};
   static final String AGAIN = "hc_citadel_again", BEATEN = "hc_citadel_beaten";
   /** Ticks until a boss answers its bell after being beaten again, and from the stroke until it comes. */
   static final long REST = 24000L;
   static final int ANSWER = 60;

   private record Rung(Spot spot, long when, java.util.UUID by) {
   }

   private static final List<Rung> RUNG = new java.util.ArrayList<>();
   private static final String CLEARED = "hc_citadel_cleared", ROUTE = "hc_citadel_route", TAG = "hc_citadel_boss_";
   /** The bosses standing now. The creature itself, not its id: one the world has just let go of must still be found and taken away. */
   private static final Map<Integer, Entity> LIVE = new HashMap<>();
   /** The beaten, whose chest waits until the body is gone: a Void Blossom fading away empties the block it stands in. */
   private static final Map<Entity, Spot> FALLEN = new HashMap<>();

   private CitadelFights() {
   }

   private static CompoundTag saved(Player player) {
      CompoundTag root = player.getPersistentData();
      if (!root.contains(Player.PERSISTED_NBT_TAG)) {
         root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
      }
      return root.getCompound(Player.PERSISTED_NBT_TAG);
   }

   /** Whether this boss has fallen in this world. What a hunter cleared for themselves before clears were shared is added to the world's. */
   static boolean cleared(Player player, int id) {
      if (!(player.level() instanceof ServerLevel level)) {
         return false;
      }
      Clears clears = Clears.of(level);
      int own = saved(player).getInt(CLEARED);
      if (own != 0) {
         saved(player).remove(CLEARED);
         clear(level, own);
      }
      return (clears.bits >> id & 1) != 0;
   }

   /** Adds these bosses to the fallen; the last of the six opens the way under the vault. */
   static void clear(ServerLevel level, int bits) {
      Clears clears = Clears.of(level);
      int before = clears.bits;
      clears.bits |= bits & Clears.ALL;
      if (clears.bits == before) {
         return;
      }
      clears.setDirty();
      ServerLevel overworld = level.getServer().overworld();
      KeepVault.show(overworld, clears.bits);
      if (clears.left() == 0 && clears.basement > 0) {
         for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            player.sendSystemMessage(Component.literal("[System] Under the Citadel an old lift has started to move. The bell is louder now.").withColor(0xAA55FF));
            player.playNotifySound(net.minecraft.sounds.SoundEvents.WARDEN_HEARTBEAT, net.minecraft.sounds.SoundSource.AMBIENT, 1.0F, 0.5F);
         }
      }
   }

   /** Every boss stands again, and the way down is shut (operators and tests). */
   static void reset(ServerLevel level) {
      Clears clears = Clears.of(level);
      clears.bits = 0;
      java.util.Arrays.fill(clears.again, 0L);
      clears.setDirty();
      for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
         saved(player).remove(CLEARED);
      }
      KeepVault.show(level.getServer().overworld(), 0);
   }

   private static int y(ServerLevel level, Spot spot) {
      if (spot.up != SURFACE) {
         return Citadel.F + spot.up + 1;
      }
      int x = (int) Math.floor(spot.x), z = (int) Math.floor(spot.z), y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
      // the chest of an earlier fight is not the ground
      return level.getBlockState(new BlockPos(x, y - 1, z)).getBlock() instanceof ChestBlock ? y - 1 : y;
   }

   static void onPlayerTick(PlayerTickEvent.Post event) {
      if (!Citadel.ENABLED || !(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 0 || player.level().dimension() != Level.OVERWORLD || player.isSpectator()
            || player.level().getDifficulty() == Difficulty.PEACEFUL) {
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
            rouse(level, spot, y, player, false);
         } else if (cleared(player, spot.id) && at(player.position(), spot, y, spot.near) && living(level, spot, y) == null && FALLEN.isEmpty()) {
            bell(level, spot, y);
         }
      }
   }

   private static boolean at(net.minecraft.world.phys.Vec3 pos, Spot spot, int y, double near) {
      return Math.hypot(pos.x - spot.x, pos.z - spot.z) <= near && Math.abs(pos.y - y) <= 7;
   }

   /** Sees to it that a bell stands by the place of a fallen boss. */
   private static void bell(ServerLevel level, Spot spot, int y) {
      BlockPos middle = BlockPos.containing(spot.x, y, spot.z);
      for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-4, -2, -4), middle.offset(4, 2, 4))) {
         if (level.getBlockState(pos).is(Blocks.BELL)) {
            return;
         }
      }
      int[][] beside = {{3, 0}, {-3, 0}, {3, 2}, {-3, 2}, {2, 3}, {-2, 3}, {2, -3}, {-2, -3}, {4, 1}, {-4, 1}, {2, 0}, {-2, 0}, {0, 3}, {0, -3}};
      for (int[] by : beside) {
         for (int up = 1; up >= -2; up--) {
            BlockPos pos = middle.offset(by[0], up, by[1]);
            BlockState here = level.getBlockState(pos);
            if ((here.isAir() || here.is(net.minecraft.tags.BlockTags.WOOL_CARPETS)) && level.getBlockState(pos.above()).isAir()
                  && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
               level.setBlockAndUpdate(pos, Blocks.BELL.defaultBlockState());
               return;
            }
         }
      }
   }

   /** A hunter rings the bell of a fallen boss. */
   static void onBell(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
      if (!Citadel.ENABLED || event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()
            || player.level().dimension() != Level.OVERWORLD || !player.level().getBlockState(event.getPos()).is(Blocks.BELL)) {
         return;
      }
      ServerLevel level = player.serverLevel();
      for (Spot spot : SPOTS) {
         int y = y(level, spot);
         if (!at(event.getPos().getCenter(), spot, y, 6) || !cleared(player, spot.id) || living(level, spot, y) != null || RUNG.stream().anyMatch(r -> r.spot == spot)) {
            continue;
         }
         long wait = Clears.of(level).again[spot.id] - level.getGameTime();
         if (level.getDifficulty() == Difficulty.PEACEFUL) {
            player.displayClientMessage(Component.literal("Nothing answers in a peaceful world."), true);
         } else if (wait > 0) {
            player.displayClientMessage(Component.literal(spot.name + " will not answer for another " + (wait + 1199) / 1200 + " min."), true);
         } else {
            RUNG.add(new Rung(spot, level.getGameTime() + ANSWER, player.getUUID()));
            player.displayClientMessage(Component.literal("Something is coming."), true);
         }
         return;
      }
   }

   private static Entity living(ServerLevel level, Spot spot, int y) {
      Entity known = LIVE.get(spot.id);
      if (known != null && known.isAlive() && known.level() == level) {
         return known;
      }
      List<Entity> found = level.getEntities((Entity) null, new AABB(spot.x - 80, y - 40, spot.z - 80, spot.x + 80, y + 40, spot.z + 80), e -> e.isAlive() && e.getTags().contains(TAG + spot.id));
      if (found.isEmpty()) {
         LIVE.remove(spot.id);
         return null;
      }
      LIVE.put(spot.id, found.get(0));
      return found.get(0);
   }

   /** Puts a boss in its place: three blocks behind the chest of an earlier fight, if there is one. */
   private static void stand(ServerLevel level, Spot spot, Entity boss, float turn) {
      BlockPos pos = BlockPos.containing(spot.x, y(level, spot), spot.z);
      if (level.getBlockState(pos).getBlock() instanceof ChestBlock) {
         pos = pos.north(3);
         if (spot.up == SURFACE) {
            pos = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, pos);
         }
      }
      var cover = level.getBlockState(pos).getCollisionShape(level, pos); // a carpet
      boss.moveTo(pos.getX() + 0.5, pos.getY() + (cover.isEmpty() ? 0 : cover.max(Direction.Axis.Y)), pos.getZ() + 0.5, turn, 0);
   }

   private static void rouse(ServerLevel level, Spot spot, int y, ServerPlayer player, boolean again) {
      if (living(level, spot, y) != null) {
         return;
      }
      String name = spot.types[spot.types.length == 1 ? 0 : Math.floorMod(saved(player).getInt(ROUTE), spot.types.length)];
      EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(name)).orElse(null);
      Entity boss = type == null ? null : type.create(level);
      if (boss == null) {
         return;
      }
      stand(level, spot, boss, player.getYRot() + 180);
      if (boss instanceof Mob mob) {
         mob.finalizeSpawn(level, level.getCurrentDifficultyAt(boss.blockPosition()), MobSpawnType.EVENT, null);
         mob.setPersistenceRequired();
      }
      boss.addTag(TAG + spot.id);
      if (again) {
         boss.addTag(AGAIN);
      }
      level.addFreshEntity(boss);
      LIVE.put(spot.id, boss);
      for (ServerPlayer near : level.getPlayers(p -> p.distanceToSqr(spot.x, y, spot.z) < 48 * 48)) {
         near.displayClientMessage(Component.literal(spot.name + (again ? " answers the bell." : " bars the way.")), true);
      }
   }

   static void onLevelTick(LevelTickEvent.Post event) {
      if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || level.getGameTime() % 20 != 0) {
         return;
      }
      RUNG.removeIf(rung -> {
         if (level.getGameTime() < rung.when) {
            return false;
         }
         ServerPlayer by = level.getServer().getPlayerList().getPlayer(rung.by);
         int y = y(level, rung.spot);
         if (by != null && by.level() == level && by.isAlive() && at(by.position(), rung.spot, y, 40)) {
            rouse(level, rung.spot, y, by, true);
         }
         return true;
      });
      FALLEN.entrySet().removeIf(e -> {
         if (e.getKey().level() == level && !e.getKey().isRemoved()) {
            return false;
         }
         if (e.getKey().level() == level) {
            reward(level, e.getValue());
         }
         return true;
      });
      for (Spot spot : SPOTS) {
         Entity boss = LIVE.get(spot.id);
         if (boss == null) {
            continue;
         }
         if (!boss.isAlive() || boss.level() != level) {
            LIVE.remove(spot.id);
            continue;
         }
         // knocked or flown off its ground (the causeway has sides): back to its place
         if (boss.getY() < y(level, spot) - 7 || Math.hypot(boss.getX() - spot.x, boss.getZ() - spot.z) > 40) {
            stand(level, spot, boss, boss.getYRot());
            boss.setDeltaMovement(0, 0, 0);
            boss.fallDistance = 0;
         }
         // nobody left to fight: the boss goes, and comes back whole when a hunter returns
         if (level.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(boss) < 96 * 96).isEmpty()) {
            boss.discard();
            LIVE.remove(spot.id);
         }
      }
   }

   /** A boss saved with its chunk (the hunter died, travelled away or left the game) does not come back wounded: a whole one appears instead. */
   static void onJoin(EntityJoinLevelEvent event) {
      if (event.loadedFromDisk() && !event.getLevel().isClientSide() && event.getEntity().getTags().stream().anyMatch(t -> t.startsWith(TAG))) {
         event.setCanceled(true);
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
            near.displayClientMessage(Component.literal("Cleared: " + spot.name), false);
         }
         boolean again = dead.getTags().contains(AGAIN), someoneNew = false;
         for (ServerPlayer near : hunters) {
            int beaten = saved(near).getInt(BEATEN);
            someoneNew |= (beaten >> spot.id & 1) == 0;
            saved(near).putInt(BEATEN, beaten | 1 << spot.id);
         }
         clear(level, 1 << spot.id);
         if (again) {
            Clears clears = Clears.of(level);
            clears.again[spot.id] = level.getGameTime() + REST;
            clears.setDirty();
         }
         if (!again || someoneNew) {
            FALLEN.put(dead, spot);
         }
      }
   }

   /** The game closes while a body still lies there: its chest is left now. */
   static void onStopping(ServerStoppingEvent event) {
      FALLEN.values().forEach(spot -> reward(event.getServer().overworld(), spot));
      FALLEN.clear();
      LIVE.clear();
      RUNG.clear();
   }

   /** A boss's chest, where it first stood; one already there and emptied is filled again for the next hunter. */
   private static void reward(ServerLevel level, Spot spot) {
      BlockPos pos = BlockPos.containing(spot.x, y(level, spot), spot.z);
      if (!(level.getBlockState(pos).getBlock() instanceof ChestBlock) && !level.getBlockState(pos).isCollisionShapeFullBlock(level, pos)) {
         // a rug or a plant gives way to it
         level.setBlockAndUpdate(pos, Blocks.CHEST.defaultBlockState());
      }
      // Lootr's chests, which take the place of ours, already hold a share for every hunter
      if (level.getBlockState(pos).is(Blocks.CHEST) && level.getBlockEntity(pos) instanceof ChestBlockEntity chest && chest.isEmpty()) {
         chest.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "citadel/chests/boss" + (spot.id == CitadelLoot.MALEDICTUS ? "_last" : ""))), level.random.nextLong());
      }
   }
}
