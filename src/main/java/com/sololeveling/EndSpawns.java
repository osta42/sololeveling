package com.sololeveling;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/**
 * An enderman farm works in the End as it does in the plain game (owner, 2026-12-24: "make sure no other modded mobs are
 * spawning there", "like smaller mobs", "just need to ensure if an enderman farm is built nothing is affected").
 *
 * <p>Small creatures of other mods no longer spawn in the open there; large ones, such as the dragons, still do. In the
 * game's own End biomes endermen are the only small ones, as they always were (Stellarity adds zombies to the barrens).
 * What a structure spawns, a spawner makes or a command summons is left alone. Stellarity's limit on endermen standing
 * close together is lifted in data/solo_leveling/neoforge/biome_modifier.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class EndSpawns {
   /** At least this wide or this tall counts as large. An enderman is 0.6 by 2.9. */
   static final float LARGE_WIDTH = 1.5F, LARGE_HEIGHT = 3.5F;

   private EndSpawns() {
   }

   /** Whether this creature may spawn in the open in the End; {@code plain} is one of the game's own biomes. */
   static boolean allowed(EntityType<?> type, boolean plain) {
      return allowed(BuiltInRegistries.ENTITY_TYPE.getKey(type), type == EntityType.ENDERMAN, type.getWidth(), type.getHeight(), plain);
   }

   static boolean allowed(ResourceLocation id, boolean enderman, float width, float height, boolean plain) {
      return enderman || width >= LARGE_WIDTH || height >= LARGE_HEIGHT || id.getNamespace().equals("saintsdragons")
         || !plain && id.getNamespace().equals("minecraft");
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
      if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.END || event.getSpawnerDataList().isEmpty()) {
         return;
      }
      var biome = level.getBiome(event.getPos());
      if (!event.getSpawnerDataList().equals(biome.value().getMobSettings().getMobs(event.getMobCategory()).unwrap())) {
         // a structure's own creatures
         return;
      }
      boolean plain = biome.unwrapKey().map(key -> key.location().getNamespace().equals("minecraft")).orElse(false);
      for (MobSpawnSettings.SpawnerData data : List.copyOf(event.getSpawnerDataList())) {
         if (!allowed(data.type, plain)) {
            event.removeSpawnerData(data);
         }
      }
   }

   /** A fall takes the same share of an enderman's health at any level, so the usual drop still leaves one blow's worth. */
   static float fall(float amount, int level) {
      return level <= 1 ? amount : (float)(amount * Mobs.healthFactor(level, false));
   }

   @SubscribeEvent
   public static void onFall(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      if (victim.getType() == EntityType.ENDERMAN && victim.level().dimension() == Level.END && event.getSource().is(DamageTypeTags.IS_FALL)) {
         event.setAmount(fall(event.getAmount(), Mobs.level(victim)));
      }
   }
}
