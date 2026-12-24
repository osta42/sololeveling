package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.loot.LootContext;

/**
 * Who waits for which recipe. Quark hands a hunter every recipe of the pack when they join, and for each one Minecraft
 * asks every advancement that waits for any recipe whether it was this one: thousands times thousands. It is one part of the
 * long wait on joining (the owner's log of 2026-12-23, the watchdog's dump, is in this very loop). Here
 * the same waiting advancements are kept by recipe, so only those that wait for this one are asked. What is granted is
 * the same.
 */
public final class RecipeListeners {
   private static final Map<PlayerAdvancements, Map<ResourceLocation, Set<CriterionTrigger.Listener<RecipeUnlockedTrigger.TriggerInstance>>>> WAITING = new WeakHashMap<>();

   private RecipeListeners() {
   }

   @SuppressWarnings("unchecked")
   private static CriterionTrigger.Listener<RecipeUnlockedTrigger.TriggerInstance> of(CriterionTrigger.Listener<?> listener) {
      return (CriterionTrigger.Listener<RecipeUnlockedTrigger.TriggerInstance>)listener;
   }

   public static void add(PlayerAdvancements who, CriterionTrigger.Listener<?> listener) {
      WAITING.computeIfAbsent(who, w -> new HashMap<>()).computeIfAbsent(of(listener).trigger().recipe(), r -> new LinkedHashSet<>(2)).add(of(listener));
   }

   public static void remove(PlayerAdvancements who, CriterionTrigger.Listener<?> listener) {
      Map<ResourceLocation, Set<CriterionTrigger.Listener<RecipeUnlockedTrigger.TriggerInstance>>> all = WAITING.get(who);
      if (all != null) {
         all.computeIfPresent(of(listener).trigger().recipe(), (r, set) -> {
            set.remove(of(listener));
            return set.isEmpty() ? null : set;
         });
      }
   }

   public static void clear(PlayerAdvancements who) {
      WAITING.remove(who);
   }

   /** How many advancements wait for a recipe: for the self-test. */
   public static int waiting(PlayerAdvancements who, ResourceLocation recipe) {
      return WAITING.getOrDefault(who, Map.of()).getOrDefault(recipe, Set.of()).size();
   }

   /** As SimpleCriterionTrigger does it: first find all that are met, then grant them, since granting changes the list. */
   public static void trigger(ServerPlayer player, ResourceLocation recipe) {
      trigger(player.getAdvancements(), player, recipe);
   }

   static void trigger(PlayerAdvancements who, ServerPlayer player, ResourceLocation recipe) {
      Set<CriterionTrigger.Listener<RecipeUnlockedTrigger.TriggerInstance>> set = WAITING.getOrDefault(who, Map.of()).get(recipe);
      if (set == null) {
         return;
      }
      LootContext context = EntityPredicate.createContext(player, player);
      List<CriterionTrigger.Listener<RecipeUnlockedTrigger.TriggerInstance>> met = new ArrayList<>();
      for (CriterionTrigger.Listener<RecipeUnlockedTrigger.TriggerInstance> listener : set) {
         Optional<ContextAwarePredicate> wants = listener.trigger().player();
         if (wants.isEmpty() || wants.get().matches(context)) {
            met.add(listener);
         }
      }
      for (CriterionTrigger.Listener<RecipeUnlockedTrigger.TriggerInstance> listener : met) {
         listener.run(who);
      }
   }
}
