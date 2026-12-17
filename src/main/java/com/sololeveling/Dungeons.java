package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;

/**
 * Dungeons from any mod hold more than their own few creatures: now and then what comes out of a spawner is instead one
 * of the pack's dungeon creatures, vanilla or modded (the tag solo_leveling:dungeon_mobs). Whatever it is gets its
 * level from where it stands, like everything else.
 */
public final class Dungeons {
   public static final TagKey<EntityType<?>> MOBS = TagKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(SoloLeveling.MODID, "dungeon_mobs"));
   /** The share of spawner creatures that are swapped. */
   public static final float SWAP_CHANCE = 0.35F;

   private Dungeons() {
   }

   public static boolean swaps(float roll) {
      return roll < SWAP_CHANCE;
   }

   /** One of the dungeon creatures this pack has, or null if the tag is empty. */
   public static EntityType<?> pick(ServerLevel level, RandomSource random) {
      List<EntityType<?>> types = new ArrayList<>();
      for (Holder<EntityType<?>> holder : level.registryAccess().lookupOrThrow(Registries.ENTITY_TYPE).getTagOrEmpty(MOBS)) {
         types.add(holder.value());
      }
      return types.isEmpty() ? null : types.get(random.nextInt(types.size()));
   }

   @SubscribeEvent
   public static void onSpawn(FinalizeSpawnEvent event) {
      EntitySpawnReason reason = event.getSpawnType();
      if (reason != EntitySpawnReason.SPAWNER && reason != EntitySpawnReason.TRIAL_SPAWNER || event.isSpawnCancelled()) {
         return;
      }
      ServerLevel level = event.getLevel().getLevel();
      Mob old = event.getEntity();
      if (!swaps(level.getRandom().nextFloat())) {
         return;
      }
      EntityType<?> type = pick(level, level.getRandom());
      if (type == null || type == old.getType() || !(type.create(level, EntitySpawnReason.EVENT) instanceof Mob mob)) {
         return;
      }
      mob.snapTo(event.getX(), event.getY(), event.getZ(), old.getYRot(), 0.0F);
      if (!level.noCollision(mob)) {
         // no room for it here: the spawner's own creature comes out after all
         mob.discard();
         return;
      }
      mob.finalizeSpawn(level, event.getDifficulty(), EntitySpawnReason.EVENT, null);
      if (level.addFreshEntity(mob)) {
         event.setSpawnCancelled(true);
         if (SpawnRise.rises(mob)) {
            SpawnRise.begin(mob);
         }
      }
   }
}
