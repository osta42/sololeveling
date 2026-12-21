package com.sololeveling;

import com.mojang.logging.LogUtils;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.slf4j.Logger;

/**
 * Finds the "levitation on spawn" (owner's loose ends list, 2026-12-20): purple particles and floating with no landing
 * after joining, never reproduced outside the full pack. For 30 seconds after a hunter joins or respawns, and whenever
 * Levitation lands on a hunter at any time, it writes to the game log, under "[spawn-watch]": every effect given and the
 * mod code that gave it, the hunter's position and whether their chunk has loaded, and how far behind the server runs.
 * A hunter hanging in the air for five seconds is logged too. Search latest.log for spawn-watch after it happens.
 */
public final class SpawnWatch {
   private static final Logger LOG = LogUtils.getLogger();
   static final int WATCH_TICKS = 600;
   private static final Map<UUID, Integer> WATCHED = new HashMap<>();
   private static final Map<UUID, Integer> HANGING = new HashMap<>();

   private SpawnWatch() {
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         start(player, "joined");
      }
   }

   @SubscribeEvent
   public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         start(player, "respawned");
      }
   }

   static void start(ServerPlayer player, String how) {
      WATCHED.put(player.getUUID(), WATCH_TICKS);
      HANGING.remove(player.getUUID());
      LOG.info("[spawn-watch] {} {} at {} in {}; chunk loaded: {}; server {} ms a tick; effects: {}", player.getGameProfile().getName(), how,
         where(player), player.level().dimension().location(), loaded(player), mspt(player), player.getActiveEffects().stream()
            .map(e -> BuiltInRegistries.MOB_EFFECT.getKey(e.getEffect().value()) + "x" + (e.getAmplifier() + 1) + " " + e.getDuration() + "t").toList());
   }

   @SubscribeEvent
   public static void onEffect(MobEffectEvent.Added event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      MobEffectInstance effect = event.getEffectInstance();
      boolean levitation = effect.getEffect().is(MobEffects.LEVITATION.unwrapKey().orElseThrow());
      if (!levitation && !WATCHED.containsKey(player.getUUID())) {
         return;
      }
      LOG.info("[spawn-watch] {} was given {} x{} for {} ticks (from {}) at {}; chunk loaded: {}; given by: {}", player.getGameProfile().getName(),
         BuiltInRegistries.MOB_EFFECT.getKey(effect.getEffect().value()), effect.getAmplifier() + 1, effect.getDuration(),
         event.getEffectSource() == null ? "no creature" : event.getEffectSource().getType().toShortString(), where(player), loaded(player), caller());
      if (levitation) {
         // the short trace hid the giver twice (2026-12-21: it named Quark's login hook, which gives no effect); a mixin's
         // handler sits inside a Minecraft class and carries its mod id in the method name, so log the whole stack once
         LOG.info("[spawn-watch] full stack for the levitation above: {}", fullStack());
      }
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      UUID id = player.getUUID();
      Integer left = WATCHED.get(id);
      if (left == null) {
         return;
      }
      if (left <= 1) {
         WATCHED.remove(id);
         HANGING.remove(id);
         LOG.info("[spawn-watch] {}: 30 s after joining, at {}, on the ground: {}, server {} ms a tick", player.getGameProfile().getName(), where(player),
            player.onGround(), mspt(player));
         return;
      }
      WATCHED.put(id, left - 1);
      // in the air, neither rising nor falling: hanging
      boolean hanging = !player.onGround() && !player.getAbilities().flying && !player.isPassenger() && !player.isInWater()
         && Math.abs(player.getY() - player.yo) < 0.01;
      int ticks = hanging ? HANGING.merge(id, 1, Integer::sum) : 0;
      if (!hanging) {
         HANGING.remove(id);
      }
      if (ticks == 100) {
         LOG.info("[spawn-watch] {} has hung in the air for 5 s at {}; chunk loaded: {}; server {} ms a tick; effects: {}", player.getGameProfile().getName(),
            where(player), loaded(player), mspt(player), player.getActiveEffects().stream()
               .map(e -> BuiltInRegistries.MOB_EFFECT.getKey(e.getEffect().value()) + "").toList());
      }
   }

   private static String where(ServerPlayer player) {
      return String.format(java.util.Locale.ROOT, "%.1f %.1f %.1f", player.getX(), player.getY(), player.getZ());
   }

   private static boolean loaded(ServerPlayer player) {
      BlockPos pos = player.blockPosition();
      return player.serverLevel().getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4);
   }

   private static String mspt(ServerPlayer player) {
      return String.format(java.util.Locale.ROOT, "%.0f", player.server.getCurrentSmoothedTickTime());
   }

   /** The first few frames of mod code (not Minecraft, NeoForge, Java or this class) that led here. */
   static String caller() {
      StringBuilder out = new StringBuilder();
      int found = 0;
      for (StackTraceElement frame : new Throwable().getStackTrace()) {
         String c = frame.getClassName();
         if (c.startsWith("java.") || c.startsWith("jdk.") || c.startsWith("net.minecraft.") || c.startsWith("net.neoforged.") || c.startsWith("com.mojang.")
            || c.startsWith("com.sololeveling.SpawnWatch") || c.startsWith("sun.") || c.contains("$$Lambda")) {
            continue;
         }
         out.append(found == 0 ? "" : " < ").append(c).append('.').append(frame.getMethodName());
         if (++found >= 4) {
            break;
         }
      }
      return found == 0 ? "Minecraft itself (a potion, beacon or command)" : out.toString();
   }

   /** Every frame between the effect and the tick loop, Minecraft's own included, without this class and the event bus. */
   static String fullStack() {
      StringBuilder out = new StringBuilder();
      int found = 0;
      for (StackTraceElement frame : new Throwable().getStackTrace()) {
         String c = frame.getClassName();
         if (c.startsWith("com.sololeveling.SpawnWatch") || c.startsWith("net.neoforged.bus.") || c.startsWith("java.lang.invoke.") || c.contains("$$Lambda")) {
            continue;
         }
         out.append(found == 0 ? "" : " < ").append(c).append('.').append(frame.getMethodName()).append(':').append(frame.getLineNumber());
         if (++found >= 40) {
            break;
         }
      }
      return out.toString();
   }
}
