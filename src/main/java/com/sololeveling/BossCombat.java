package com.sololeveling;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;

/**
 * How posture and staggers treat each boss, read from {@code data/solo_leveling/boss_combat.json} (a datapack can
 * replace it). Owner, 2026-12-19: bosses keep levels and posture as built, then each boss mod is play-tested and tuned
 * where a stagger breaks a scripted attack or makes the fight trivial. This file is where that tuning goes.
 */
public final class BossCombat {
   private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
   public static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "boss_combat.json");

   /** How one creature takes posture: its pool times {@code posture}, staggered for {@code staggerTicks}, or never. */
   public record Tuning(float posture, int staggerTicks, boolean staggerable) {
   }

   /** What a boss with no line of its own gets: the numbers built before the file existed. */
   public static final Tuning BUILT_DEFAULT = new Tuning(1.5F, Combat.BOSS_STAGGER_TICKS, true);
   private static Tuning bossDefault = BUILT_DEFAULT;
   private static Map<ResourceLocation, Tuning> byType = Map.of();

   private BossCombat() {
   }

   /** The tuning for this creature: its own line, else the boss default for bosses, else null (an ordinary creature). */
   static Tuning of(LivingEntity entity) {
      Tuning own = byType.get(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()));
      if (own != null) {
         return own;
      }
      return Events.category(entity) == Events.Category.BOSS ? bossDefault : null;
   }

   static int listed() {
      return byType.size();
   }

   static Tuning line(ResourceLocation id) {
      return byType.get(id);
   }

   static void load(JsonObject file) {
      Tuning base = BUILT_DEFAULT;
      if (file.has("default") && file.get("default").isJsonObject()) {
         base = read(file.getAsJsonObject("default"), BUILT_DEFAULT);
      }
      Map<ResourceLocation, Tuning> next = new HashMap<>();
      if (file.has("bosses") && file.get("bosses").isJsonObject()) {
         for (Map.Entry<String, JsonElement> entry : file.getAsJsonObject("bosses").entrySet()) {
            ResourceLocation id = ResourceLocation.tryParse(entry.getKey());
            if (id == null || !entry.getValue().isJsonObject()) {
               LOG.warn("[solo_leveling] {}: skipped the line for '{}'", FILE, entry.getKey());
               continue;
            }
            next.put(id, read(entry.getValue().getAsJsonObject(), base));
         }
      }
      bossDefault = base;
      byType = Map.copyOf(next);
   }

   private static Tuning read(JsonObject json, Tuning fallback) {
      float posture = GsonHelper.getAsFloat(json, "posture", fallback.posture());
      float seconds = GsonHelper.getAsFloat(json, "stagger_seconds", fallback.staggerTicks() / 20.0F);
      boolean staggerable = GsonHelper.getAsBoolean(json, "staggerable", fallback.staggerable());
      return new Tuning(Math.clamp(posture, 0.1F, 20.0F), Math.clamp(Math.round(seconds * 20.0F), 1, 400), staggerable);
   }

   static void onReload(AddReloadListenerEvent event) {
      event.addListener(new SimplePreparableReloadListener<JsonObject>() {
         @Override
         protected JsonObject prepare(ResourceManager manager, ProfilerFiller profiler) {
            try (Reader reader = manager.openAsReader(FILE)) {
               return GsonHelper.parse(reader);
            } catch (Exception e) {
               LOG.error("Could not read {}: bosses use the built posture numbers", FILE, e);
               return new JsonObject();
            }
         }

         @Override
         protected void apply(JsonObject file, ResourceManager manager, ProfilerFiller profiler) {
            load(file);
            LOG.info("Boss combat tuning: {} bosses with their own line", listed());
         }
      });
   }
}
