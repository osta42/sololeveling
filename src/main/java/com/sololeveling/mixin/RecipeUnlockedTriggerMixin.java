package com.sololeveling.mixin;

import com.sololeveling.RecipeListeners;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.crafting.RecipeHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** An unlocked recipe asks only the advancements that wait for it: see {@link RecipeListeners}. */
@Mixin(RecipeUnlockedTrigger.class)
public abstract class RecipeUnlockedTriggerMixin {
   @Inject(method = "trigger(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/item/crafting/RecipeHolder;)V", at = @At("HEAD"), cancellable = true)
   private void sololeveling$onlyThoseWaiting(ServerPlayer player, RecipeHolder<?> recipe, CallbackInfo info) {
      RecipeListeners.trigger(player, recipe.id());
      info.cancel();
   }
}
