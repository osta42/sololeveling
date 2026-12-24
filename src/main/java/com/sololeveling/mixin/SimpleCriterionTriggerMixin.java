package com.sololeveling.mixin;

import com.sololeveling.RecipeListeners;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.PlayerAdvancements;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps {@link RecipeListeners} in step with Minecraft's own list. */
@Mixin(SimpleCriterionTrigger.class)
public abstract class SimpleCriterionTriggerMixin {
   @Inject(method = "addPlayerListener", at = @At("TAIL"))
   private void sololeveling$add(PlayerAdvancements who, CriterionTrigger.Listener<?> listener, CallbackInfo info) {
      if ((Object)this instanceof RecipeUnlockedTrigger) {
         RecipeListeners.add(who, listener);
      }
   }

   @Inject(method = "removePlayerListener", at = @At("TAIL"))
   private void sololeveling$remove(PlayerAdvancements who, CriterionTrigger.Listener<?> listener, CallbackInfo info) {
      if ((Object)this instanceof RecipeUnlockedTrigger) {
         RecipeListeners.remove(who, listener);
      }
   }

   @Inject(method = "removePlayerListeners", at = @At("TAIL"))
   private void sololeveling$clear(PlayerAdvancements who, CallbackInfo info) {
      if ((Object)this instanceof RecipeUnlockedTrigger) {
         RecipeListeners.clear(who);
      }
   }
}
