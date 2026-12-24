package com.hollowcrown;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The walk through the Citadel's guarded rooms in a real game, "[citadel walk]" in the log. Two runs:
 * -Dhollowcrown.citadelwalk=true with a screenshot run that visits each room twice (docs/overhaul/enemies.md): the
 * company is checked, let loose on the hunter, killed, and the room must stay empty; in the vault every chest is opened.
 * With -Dhollowcrown.citadelreopen=true as well the same run then closes the world, opens it again and does the next part.
 * -Dhollowcrown.citadelreload=true opens that world again and steps into every room: nothing may appear.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class CitadelWalk {
   private static final boolean WALK = Boolean.getBoolean("hollowcrown.citadelwalk"), RELOAD = Boolean.getBoolean("hollowcrown.citadelreload");
   /** How long a company has to reach the hunter, in ticks, and how near is near enough to strike. */
   private static final int CHASE = 400;
   private static final double REACH = 2.5;
   private static final Map<Integer, Integer> SEEN = new HashMap<>(), GONE = new HashMap<>(), KILL = new HashMap<>();
   private static final Map<Integer, BlockPos> FEET = new HashMap<>();
   private static final Map<UUID, Double> NEAREST = new HashMap<>();
   private static final Map<UUID, String> START = new HashMap<>();
   private static final Set<UUID> HIT = new HashSet<>();
   /** -Dhollowcrown.citadelrepeat=N: each room is forgotten and fought again until it has been fought N times. */
   private static final int REPEAT = Integer.getInteger("hollowcrown.citadelrepeat", 1);
   private static final Map<Integer, Integer> ROUNDS = new HashMap<>();
   private static int vault, step, wrong, throne, felled, shut;
   /** The walk is done and the world is to be closed and opened again (the client does it), then stepped through once more. */
   public static volatile boolean reopen, reopened;
   /** Every chest of the castle: its kind and place. */
   private static final List<String> ALL = java.util.stream.Stream.concat(java.util.Arrays.stream(CitadelCheck.CHESTS), java.util.stream.Stream.of(CitadelLoot.PLACED, CitadelLoot.ADDED).flatMap(java.util.Arrays::stream)).toList();
   private static boolean looked;
   private static int stood;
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
      if (reopen && !reopened) {
         return;
      }
      if (RELOAD || reopened) {
         reload(level, player);
         return;
      }
      if (player.getY() < Citadel.F - 5 && Math.hypot(player.getX(), player.getZ()) < 11) {
         if (CitadelFights.cleared(player, CitadelLoot.MALEDICTUS)) {
            chests(level, player);
         } else if (++shut == 60) {
            player.setGameMode(GameType.SURVIVAL);
            check(open(level, player, CitadelLoot.SEALED).isEmpty(), "the vault's sealed chest, " + BuiltInRegistries.BLOCK.getKey(level.getBlockState(CitadelLoot.SEALED).getBlock()) + ", stays shut before Maledictus falls");
            player.setGameMode(GameType.CREATIVE);
         }
         return;
      }
      if (player.getY() > Citadel.F + 95 && player.getY() < Citadel.F + 112 && Math.hypot(player.getX(), player.getZ()) < 12) {
         throne(level, player);
         return;
      }
      for (CitadelHostiles.Section s : CitadelHostiles.SECTIONS) {
         if (CitadelHostiles.in(s, player, 0)) {
            room(level, player, s);
         }
      }
   }

   /** One room's visit: the company is looked at (tick 45), let loose on the hunter, then killed; then the room must stay empty. */
   private static void room(ServerLevel level, ServerPlayer player, CitadelHostiles.Section s) {
      int t = SEEN.merge(s.id(), 1, Integer::sum), id = s.id();
      List<Entity> company = CitadelHostiles.company(level, s);
      String name = id + " " + s.name();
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
         HIT.clear();
         NEAREST.clear();
         company.forEach(e -> START.put(e.getUUID(), e.blockPosition().toShortString()));
         BlockPos feet = floor(level, s, player);
         if (feet == null) {
            check(false, name + ": nowhere for the hunter to stand");
            KILL.put(id, 60);
         } else {
            player.setGameMode(GameType.SURVIVAL);
            FEET.put(id, feet);
         }
      }
      if (t >= 45 && !KILL.containsKey(id)) {
         BlockPos feet = FEET.get(id); // each new picture lifts the hunter back to the camera's place: down again at once
         if (Math.hypot(player.getX() - feet.getX() - 0.5, player.getZ() - feet.getZ() - 0.5) > 1 || Math.abs(player.getY() - feet.getY()) > 0.6) {
            player.teleportTo(level, feet.getX() + 0.5, feet.getY() + 0.1, feet.getZ() + 0.5, player.getYRot(), player.getXRot());
         }
         for (Entity e : company) {
            AABB a = e.getBoundingBox(), b = player.getBoundingBox();
            double dx = Math.max(0, Math.max(a.minX - b.maxX, b.minX - a.maxX)), dz = Math.max(0, Math.max(a.minZ - b.maxZ, b.minZ - a.maxZ));
            NEAREST.merge(e.getUUID(), Math.hypot(dx, dz), Math::min);
            if (e instanceof Mob m && m.getTarget() != player) {
               m.setTarget(player); // whether it can get there is the question, not whether it has seen the hunter yet
            }
         }
         boolean all = NEAREST.size() >= s.mobs().length && NEAREST.entrySet().stream().allMatch(e -> e.getValue() < REACH || HIT.contains(e.getKey()));
         if (all || t >= 45 + CHASE) {
            StringBuilder who = new StringBuilder();
            for (Entity e : company) {
               who.append(String.format(" %s came within %.1f%s%s;", BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath(), NEAREST.getOrDefault(e.getUUID(), 99.0), HIT.contains(e.getUUID()) ? ", hit" : "",
                     e instanceof Mob m && m.getTarget() == player ? "" : ", not after the hunter now"));
               if (NEAREST.getOrDefault(e.getUUID(), 99.0) >= REACH && !HIT.contains(e.getUUID())) {
                  who.append(why(level, e, player));
               }
            }
            check(all, name + ": " + (all ? "all reached the hunter in " + (t - 45) + " ticks;" : "NOT all reached the hunter;") + who);
            KILL.put(id, t + 5);
            player.setGameMode(GameType.CREATIVE);
         }
      }
      int kill = KILL.getOrDefault(id, Integer.MAX_VALUE);
      if (t >= kill && !company.isEmpty() && t % 5 == 0) {
         company.forEach(e -> {
            e.igniteForSeconds(5); // a Mutant Zombie gets up three times more unless it burns when it falls
            e.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
         });
      }
      boolean cleared = (CitadelHostiles.cleared(player) >> id & 1) != 0;
      if (t > kill && cleared && company.isEmpty()) {
         int quiet = GONE.merge(id, 1, Integer::sum);
         if (quiet == 45) { // two more looks by the rouser have passed
            check(true, name + ": cleared " + (t - 45 - kill) + " ticks after the kill, nothing came back");
            if (ROUNDS.merge(id, 1, Integer::sum) < REPEAT) {
               CompoundTag saved = CitadelHostiles.saved(player);
               saved.putLong(CitadelHostiles.CLEARED, saved.getLong(CitadelHostiles.CLEARED) & ~(1L << id));
               SEEN.put(id, 0);
               GONE.remove(id);
               KILL.remove(id);
               FEET.remove(id);
            }
         }
      } else if (GONE.containsKey(id) && GONE.get(id) < 1000) {
         GONE.put(id, 1000);
         check(false, name + ": something came back");
      }
   }

   /** The floor nearest the hunter, inside the room, where a hunter fits. */
   private static BlockPos floor(ServerLevel level, CitadelHostiles.Section s, ServerPlayer player) {
      BlockPos best = null;
      for (BlockPos p : BlockPos.betweenClosed(s.x1(), Citadel.F + s.up() + 1, s.z1(), s.x2(), Citadel.F + s.up() + 1, s.z2())) {
         AABB body = new AABB(p.getX() + 0.2, p.getY() + 0.1, p.getZ() + 0.2, p.getX() + 0.8, p.getY() + 1.9, p.getZ() + 0.8);
         if (level.getBlockState(p.below()).isCollisionShapeFullBlock(level, p.below()) && level.noCollision(body) && !level.containsAnyLiquid(body)
               && (best == null || p.distToCenterSqr(player.position()) < best.distToCenterSqr(player.position()))) {
            best = p.immutable();
         }
      }
      return best;
   }

   @SubscribeEvent
   public static void onHit(LivingIncomingDamageEvent event) {
      if (WALK && event.getEntity() instanceof ServerPlayer) {
         if (event.getSource().getEntity() != null) {
            HIT.add(event.getSource().getEntity().getUUID());
         }
         event.setCanceled(true); // struck, never hurt: some of them strip a hunter's protection first
      }
   }

   @SubscribeEvent
   public static void onDying(LivingDeathEvent event) {
      if (WALK && event.getEntity() instanceof ServerPlayer player) {
         event.setCanceled(true);
         player.setHealth(player.getMaxHealth());
      }
   }

   /** Why a monster has not come: where it stands, how far it moved, what it can path to, what touches it. */
   private static String why(ServerLevel level, Entity e, ServerPlayer player) {
      if (!(e instanceof Mob m)) {
         return "";
      }
      var path = m.getNavigation().createPath(player, 1);
      StringBuilder touch = new StringBuilder();
      AABB round = m.getBoundingBox().inflate(0.6, 0, 0.6);
      BlockPos.betweenClosedStream(round).filter(p -> !level.getBlockState(p).getCollisionShape(level, p).isEmpty() && p.getY() >= m.getBlockY())
            .limit(8).forEach(p -> touch.append(' ').append(BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath()).append(" at ").append(p.toShortString()).append(','));
      return String.format(" [stands at %.1f %.1f %.1f, started %s, noAi %s, onGround %s, path %s, hunter at %s, beside it:%s]", m.getX(), m.getY(), m.getZ(), START.get(e.getUUID()), m.isNoAi(), m.onGround(),
            path == null ? "none" : (path.canReach() ? "reaches" : "ends") + " at " + (path.getEndNode() == null ? "?" : path.getEndNode().asBlockPos().toShortString()) + " in " + path.getNodeCount(), player.blockPosition().toShortString(), touch);
   }


   /** Maledictus himself: called up, killed, and his chest opened. */
   private static void throne(ServerLevel level, ServerPlayer player) {
      int t = ++throne;
      Entity boss = level.getEntities((Entity) null, new AABB(-40, Citadel.F + 60, -40, 40, Citadel.F + 130, 40), e -> e.getTags().contains("hc_citadel_boss_" + CitadelLoot.MALEDICTUS)).stream().findFirst().orElse(null);
      if (t == 60) {
         check(boss != null, "Maledictus stands in the throne room");
      }
      if (t > 80 && boss != null && boss.isAlive() && t % 5 == 0) {
         if (t < 200) {
            boss.hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
         } else {
            boss.kill();
         }
      }
      if (t == 300 && boss == null && felled == 0 && !CitadelFights.cleared(player, CitadelLoot.MALEDICTUS)) {
         HollowCrown.LOG.info("[citadel walk] no Maledictus in this game: marked as beaten");
         CompoundTag saved = CitadelHostiles.saved(player);
         saved.putInt("hc_citadel_cleared", saved.getInt("hc_citadel_cleared") | 1 << CitadelLoot.MALEDICTUS);
         return;
      }
      if (t > 80 && t < 300 && felled == 0 && CitadelFights.cleared(player, CitadelLoot.MALEDICTUS)) {
         felled = t;
      }
      BlockPos pos = new BlockPos(0, Citadel.F + 97, 10);
      if (felled > 0 && !looked && level.getBlockEntity(pos) != null) {
         stood++;
      }
      if (felled > 0 && !looked && (stood == 40 || t == felled + 500)) { // his chest waits until the body is gone, and Lootr then takes a moment to put its own there
         looked = true;
         HollowCrown.LOG.info("[citadel walk] his chest is looked at {} ticks after he fell", t - felled);
         BlockEntity entity = level.getBlockEntity(pos);
         String table = entity == null ? "" : entity.saveWithoutMetadata(level.registryAccess()).toString();
         List<ItemStack> held = open(level, player, pos);
         check(table.contains("citadel/chests/boss") && !held.isEmpty(), "Maledictus' chest, " + BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()) + ":" + list(held));
         var loot = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "citadel/chests/boss")));
         int with = 0;
         for (int i = 0; i < 200; i++) {
            if (loot.getRandomItems(new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, pos.getCenter()).create(LootContextParamSets.CHEST)).stream()
                  .anyMatch(item -> BuiltInRegistries.ITEM.getKey(item.getItem()).getNamespace().equals("solo_leveling"))) {
               with++;
            }
         }
         check(with > 0, "of 200 boss chests rolled there, " + with + " hold a Solo Leveling find");
      }
   }

   private static String list(List<ItemStack> held) {
      StringBuilder what = new StringBuilder();
      held.forEach(i -> what.append(' ').append(i.getCount()).append(' ').append(BuiltInRegistries.ITEM.getKey(i.getItem()).toString().replace("minecraft:", "")).append(','));
      return what.toString();
   }

   private static BlockPos place(String line) {
      String[] p = line.split(" ");
      return new BlockPos(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]));
   }

   private static void chests(ServerLevel level, ServerPlayer player) {
      int t = ++vault - 20, n = ALL.size();
      if (t >= 0 && t < n) {
         BlockPos pos = place(ALL.get(t));
         level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, true);
      } else if (t >= n + 60 && t < 2 * n + 60) {
         String line = ALL.get(t - n - 60);
         BlockPos pos = place(line);
         BlockEntity entity = level.getBlockEntity(pos);
         String table = entity == null ? "" : entity.saveWithoutMetadata(level.registryAccess()).toString();
         boolean right = table.contains("citadel/chests/" + line.split(" ")[0] + "\"");
         player.setGameMode(GameType.SURVIVAL); // a creative hunter passes every seal
         List<ItemStack> held = open(level, player, pos);
         player.setGameMode(GameType.CREATIVE);
         String what = list(held);
         check(right && !held.isEmpty(), "chest " + line + ", " + BuiltInRegistries.BLOCK.getKey(level.getBlockState(pos).getBlock()) + (right ? "" : " WRONG TABLE " + table) + ":" + what);
      } else if (t == 2 * n + 60) {
         for (String line : ALL) {
            BlockPos pos = place(line);
            level.setChunkForced(pos.getX() >> 4, pos.getZ() >> 4, false);
         }
         check(Long.bitCount(CitadelHostiles.cleared(player)) == SEEN.size(), Long.bitCount(CitadelHostiles.cleared(player)) + " of the " + SEEN.size() + " rooms visited are cleared at the end");
         reopen = Boolean.getBoolean("hollowcrown.citadelreopen");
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
      List<CitadelHostiles.Section> rooms = CitadelHostiles.SECTIONS.stream().filter(s -> !reopened || SEEN.containsKey(s.id())).toList(); // in one go: the rooms walked before
      int t = step++ - 60, n = rooms.size();
      if (t < 0) {
         return;
      }
      if (t == 0) {
         check(Long.bitCount(CitadelHostiles.cleared(player)) == n, "after the reload " + Long.bitCount(CitadelHostiles.cleared(player)) + " of " + n + " rooms are still cleared");
      }
      int i = t / 25;
      CitadelHostiles.Section s = rooms.get(Math.min(i, n - 1));
      if (i < n) {
         if (t % 5 == 0 || !CitadelHostiles.in(s, player, 0)) {
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.teleportTo(level, (s.x1() + s.x2() + 1) / 2.0, Citadel.F + s.up() + 3.0, (s.z1() + s.z2() + 1) / 2.0, 0, 0);
         }
         if (t % 25 == 24 && (!CitadelHostiles.in(s, player, 0) || !CitadelHostiles.company(level, s).isEmpty())) {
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
