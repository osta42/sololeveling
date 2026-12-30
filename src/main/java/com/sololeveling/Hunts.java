package com.sololeveling;

import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Hunts: every so often the System marks a strong creature near the hunter and puts a clock on it. The mark is far
 * above the hunter's level, glows through walls, and pays a large share of a level when it dies. Every fourth hunt is
 * a calamity: a far bigger creature for a far bigger payout. A mark that outlives its clock slips away.
 */
public final class Hunts {
   public static final int MARKED = 1;
   public static final int CALAMITY = 2;
   public static final int MIN_LEVEL = 5;
   public static final int CALAMITY_MIN_LEVEL = 20;
   /** Every this many hunts, the hunt is a calamity. */
   public static final int CALAMITY_EVERY = 4;
   /** Ticks from one hunt opening to the next, and how long a mark stays. */
   public static final long INTERVAL = 20L * 60L * 20L;
   public static final long FIRST_DELAY = 20L * 60L * 5L;
   public static final long RETRY = 20L * 30L;
   public static final long DURATION = 20L * 60L * 10L;
   public static final float MARKED_SHARE = 0.30F;
   public static final float CALAMITY_SHARE = 0.75F;
   public static final TagKey<EntityType<?>> TARGETS = tag("hunt_targets");
   public static final TagKey<EntityType<?>> CALAMITIES = tag("hunt_calamities");

   /** 0 = not a mark. Saved with the creature and sent to clients. */
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> MARK = SoloLeveling.ATTACHMENTS.register("hunt_mark",
      () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).sync(ByteBufCodecs.VAR_INT).build());

   /** An open hunt: the mark, and the game time it slips away. Not saved: a restart ends every hunt. */
   private record Open(UUID mark, long until, int tier) {
   }

   private static final Map<UUID, Open> OPEN = new HashMap<>();

   private Hunts() {
   }

   static void init() {
      // loads the class so the attachment registers
   }

   private static TagKey<EntityType<?>> tag(String name) {
      return TagKey.create(Registries.ENTITY_TYPE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, name));
   }

   public static int tier(Entity entity) {
      return entity.getData(MARK);
   }

   public static boolean open(ServerPlayer player) {
      return OPEN.containsKey(player.getUUID());
   }

   /** The level of a mark for a hunter of this level. */
   public static int levelFor(int hunterLevel, int tier) {
      return Math.clamp(tier == CALAMITY ? Math.round(hunterLevel * 1.3F) + 8 : Math.round(hunterLevel * 1.15F) + 3, 1, Mobs.MAX_LEVEL);
   }

   /** What the kill pays on top of the creature's own XP. */
   public static long reward(int hunterLevel, int tier) {
      return Math.round(Sys.rewardBasis(hunterLevel) * (double)(tier == CALAMITY ? CALAMITY_SHARE : MARKED_SHARE));
   }

   /** Whether the next hunt (the count-th so far, from 0) is a calamity. */
   public static boolean calamityDue(int count, int hunterLevel) {
      return hunterLevel >= CALAMITY_MIN_LEVEL && count % CALAMITY_EVERY == CALAMITY_EVERY - 1;
   }

   /** The compass point from one place to another, 0 = north, clockwise in eighths. */
   public static int compass(double fromX, double fromZ, double toX, double toZ) {
      double angle = Math.toDegrees(Math.atan2(toX - fromX, -(toZ - fromZ)));
      return Math.floorMod(Math.round((float)angle / 45.0F), 8);
   }

   /** A place 24 to 40 blocks from the hunter with a floor and room to stand, or null. */
   static BlockPos findSpot(ServerLevel level, ServerPlayer player) {
      var random = player.getRandom();
      for (int tries = 0; tries < 16; tries++) {
         double angle = random.nextDouble() * Math.PI * 2.0;
         double distance = 24.0 + random.nextDouble() * 16.0;
         int x = (int)Math.floor(player.getX() + Math.cos(angle) * distance);
         int z = (int)Math.floor(player.getZ() + Math.sin(angle) * distance);
         int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
         // under a roof (a cave, the Nether): look for a floor near the hunter's own height instead
         int from = top > player.getBlockY() + 12 || top <= level.getMinBuildHeight() ? player.getBlockY() + 6 : top;
         for (int y = from; y >= Math.max(level.getMinBuildHeight() + 1, from - 14); y--) {
            BlockPos pos = new BlockPos(x, y, z);
            if (level.getBlockState(pos.below()).isSolidRender(level, pos.below()) && level.getFluidState(pos.below()).isEmpty()
               && level.getBlockState(pos).getCollisionShape(level, pos).isEmpty() && level.getFluidState(pos).isEmpty()
               && level.getBlockState(pos.above()).getCollisionShape(level, pos.above()).isEmpty()
               && level.getBlockState(pos.above(2)).getCollisionShape(level, pos.above(2)).isEmpty()) {
               return pos;
            }
         }
      }
      return null;
   }

   private static List<EntityType<?>> pool(ServerLevel level, TagKey<EntityType<?>> tag) {
      List<EntityType<?>> types = new ArrayList<>();
      for (Holder<EntityType<?>> holder : level.registryAccess().registryOrThrow(Registries.ENTITY_TYPE).getTagOrEmpty(tag)) {
         types.add(holder.value());
      }
      return types;
   }

   /** Opens a hunt for the player: finds a place, picks a creature and marks it. Returns the mark, or null if none could be placed. */
   public static Mob start(ServerPlayer player, int tier) {
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      BlockPos spot = findSpot(level, player);
      if (spot == null || CalmRings.at(player) == CalmRings.Calm.HOME) {
         return null;
      }
      CalmRings.Calm calm = CalmRings.at(level, spot.getX(), spot.getZ());
      if (calm == CalmRings.Calm.HOME) {
         return null;
      }
      if (calm == CalmRings.Calm.MILD || CalmRings.at(player) == CalmRings.Calm.MILD) {
         tier = MARKED; // no calamities in the Fallows, nor over their edge
      }
      List<EntityType<?>> types = pool(level, tier == CALAMITY ? CALAMITIES : TARGETS);
      if (types.isEmpty() && tier == CALAMITY) {
         tier = MARKED;
         types = pool(level, TARGETS);
      }
      if (types.isEmpty()) {
         return null;
      }
      return startAt(player, types.get(player.getRandom().nextInt(types.size())), spot, tier);
   }

   /** Marks one creature of this kind at this place for the player. */
   public static Mob startAt(ServerPlayer player, EntityType<?> type, BlockPos spot, int tier) {
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      if (!(type.create(level) instanceof Mob mob)) {
         return null;
      }
      close(player, false);
      mob.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, player.getRandom().nextFloat() * 360.0F, 0.0F);
      mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.EVENT, null);
      mob.setData(MARK, tier);
      mob.setPersistenceRequired();
      mob.setGlowingTag(true);
      Component name = Component.translatable(tier == CALAMITY ? "hunt.solo_leveling.calamity.name" : "hunt.solo_leveling.marked.name", type.getDescription())
         .withStyle(tier == CALAMITY ? ChatFormatting.RED : ChatFormatting.GOLD);
      mob.setCustomName(name);
      mob.setCustomNameVisible(true);
      PlayerData data = Sys.data(player);
      int mobLevel = Math.min(levelFor(data.level, tier), Math.min(CalmRings.cap(level, spot.getX(), spot.getZ()), CalmRings.cap(level, player.getX(), player.getZ())));
      OPEN.put(player.getUUID(), new Open(mob.getUUID(), level.getGameTime() + DURATION, tier));
      if (!level.addFreshEntity(mob)) {
         OPEN.remove(player.getUUID());
         return null;
      }
      Mobs.setLevel(mob, mobLevel);
      Affixes.apply(mob, Affixes.pick(tier == CALAMITY ? 2 : 1, player.getRandom()));
      mob.setTarget(player.isCreative() || player.isSpectator() ? null : player);
      data.add("hunt.count", 1);
      data.num("hunt.tier", tier);
      data.num("hunt.level", mobLevel);
      data.num("hunt.type", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getId(type));
      data.num("hunt.mark", mob.getId());
      data.num("hunt.x", mob.getBlockX());
      data.num("hunt.z", mob.getBlockZ());
      data.time("hunt.until", level.getGameTime() + DURATION);
      player.syncData(SoloLeveling.DATA);
      int blocks = (int)Math.round(Math.sqrt(mob.distanceToSqr(player)));
      player.sendSystemMessage(Component.translatable(tier == CALAMITY ? "hunt.solo_leveling.open.calamity" : "hunt.solo_leveling.open", name, mobLevel, blocks,
         Component.translatable("hunt.solo_leveling.compass." + compass(player.getX(), player.getZ(), mob.getX(), mob.getZ())), DURATION / 1200L));
      level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.BELL_RESONATE, net.minecraft.sounds.SoundSource.PLAYERS, 0.9F, tier == CALAMITY ? 0.6F : 1.0F);
      return mob;
   }

   /** Takes the hunt off the hunter's screen. */
   private static void clear(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (data.num("hunt.tier") != 0) {
         data.num("hunt.tier", 0);
         player.syncData(SoloLeveling.DATA);
      }
   }

   /** Ends the player's hunt; with escaped, the mark slips away and the hunter is told. */
   public static void close(ServerPlayer player, boolean escaped) {
      Open open = OPEN.remove(player.getUUID());
      clear(player);
      if (open == null) {
         return;
      }
      if (player.level().getServer() != null) {
         for (ServerLevel level : player.level().getServer().getAllLevels()) {
            Entity mark = level.getEntity(open.mark());
            if (mark != null && mark.isAlive()) {
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE, mark.getX(), mark.getY() + mark.getBbHeight() / 2.0, mark.getZ(), 24, 0.4, 0.6, 0.4, 0.02);
               mark.discard();
            }
         }
      }
      if (escaped) {
         player.sendSystemMessage(Component.translatable("hunt.solo_leveling.escaped"));
      }
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 100 != 0 || player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         return;
      }
      ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
      long now = level.getGameTime();
      Open open = OPEN.get(player.getUUID());
      if (open != null) {
         int markLevel = Sys.data(player).num("hunt.level");
         if (now >= open.until()) {
            close(player, true);
         } else if (!CalmRings.huntFits(CalmRings.at(player), open.tier(), markLevel)
            || level.getEntity(open.mark()) instanceof Mob stray && !CalmRings.huntFits(CalmRings.at(stray), open.tier(), markLevel)) {
            // nobody brings a hunt home to weaker hunters
            close(player, false);
            player.sendSystemMessage(Component.translatable("hunt.solo_leveling.calm"));
         } else if (level.getEntity(open.mark()) instanceof Mob mark) {
            // where the mark is now, for the tracker when it is out of sight
            PlayerData at = Sys.data(player);
            at.num("hunt.x", mark.getBlockX());
            at.num("hunt.z", mark.getBlockZ());
            player.syncData(SoloLeveling.DATA);
         }
         return;
      }
      clear(player);
      PlayerData data = Sys.data(player);
      if (data.level < MIN_LEVEL || level.getDifficulty() == Difficulty.PEACEFUL || player.isSpectator() || player.isCreative() || !player.isAlive() || Floors.floor(player) != 0 || GateSpace.is(level)) {
         return;
      }
      long next = data.time("hunt.next");
      if (next == 0L || next > now + INTERVAL) {
         data.time("hunt.next", now + FIRST_DELAY);
      } else if (now >= next) {
         int tier = calamityDue(data.num("hunt.count"), data.level) ? CALAMITY : MARKED;
         data.time("hunt.next", now + (start(player, tier) != null ? INTERVAL : RETRY));
         player.syncData(SoloLeveling.DATA);
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      int tier = tier(event.getEntity());
      if (tier <= 0 || !(event.getEntity().level() instanceof ServerLevel level)) {
         return;
      }
      UUID owner = null;
      for (Map.Entry<UUID, Open> entry : OPEN.entrySet()) {
         if (entry.getValue().mark().equals(event.getEntity().getUUID())) {
            owner = entry.getKey();
         }
      }
      if (owner == null) {
         return;
      }
      OPEN.remove(owner);
      Entity killer = event.getSource().getEntity();
      ServerPlayer by = killer instanceof ServerPlayer p ? p : null;
      ServerPlayer hunter = by != null && by.getUUID().equals(owner) ? by : level.getServer().getPlayerList().getPlayer(owner);
      if (hunter == null) {
         return;
      }
      clear(hunter);
      if (by != hunter) {
         hunter.sendSystemMessage(Component.translatable("hunt.solo_leveling.lost"));
         return;
      }
      PlayerData data = Sys.data(hunter);
      // a mark held down to calm land pays by its own level, so weak ones are no quick levels for a strong hunter
      long xp = reward(Math.min(data.level, Math.max(1, data.num("hunt.level"))), tier);
      Sys.addXp(hunter, xp);
      data.add("hunt.kills", 1);
      hunter.sendSystemMessage(Component.translatable(tier == CALAMITY ? "hunt.solo_leveling.done.calamity" : "hunt.solo_leveling.done", xp));
      level.playSound(null, hunter.blockPosition(), net.minecraft.sounds.SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, net.minecraft.sounds.SoundSource.PLAYERS, 0.7F, 1.0F);
      hunter.syncData(SoloLeveling.DATA);
   }

   /** A mark loaded back in with no open hunt behind it (after a restart) is gone. */
   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof Mob mob && tier(mob) > 0) {
         for (Open open : OPEN.values()) {
            if (open.mark().equals(mob.getUUID())) {
               return;
            }
         }
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         close(player, false);
      }
   }
}
