package com.sololeveling.mixin;

import com.sololeveling.Retired;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A smithing recipe no longer adds a {@link Retired} enchantment. One the player's own item already had stays. */
@Mixin(SmithingTransformRecipe.class)
public abstract class SmithingTransformRecipeMixin {
   @Shadow
   @Final
   ItemStack result;

   @Inject(method = "assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
   private void sololeveling$assembled(SmithingRecipeInput input, HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> info) {
      if (Retired.on(this.result)) {
         Retired.strip(info.getReturnValue());
      }
   }

   @Inject(method = "getResultItem", at = @At("RETURN"), cancellable = true)
   private void sololeveling$shown(HolderLookup.Provider registries, CallbackInfoReturnable<ItemStack> info) {
      if (Retired.on(this.result)) {
         ItemStack shown = info.getReturnValue().copy();
         Retired.strip(shown);
         info.setReturnValue(shown);
      }
   }
}
