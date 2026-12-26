package com.sololeveling.mixin;

import com.sololeveling.Retired;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.common.CommonHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Loot loses {@link Retired} enchantments and retired class gear ({@link com.sololeveling.OldGear}) after every mod's loot modifier has run: their order is not fixed, so ours could come too early. */
@Mixin(CommonHooks.class)
public abstract class CommonHooksMixin {
   @Inject(method = "modifyLoot(Lnet/minecraft/resources/ResourceLocation;Lit/unimi/dsi/fastutil/objects/ObjectArrayList;Lnet/minecraft/world/level/storage/loot/LootContext;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;",
      at = @At("RETURN"))
   private static void sololeveling$retired(ResourceLocation table, ObjectArrayList<ItemStack> loot, LootContext context,
      CallbackInfoReturnable<ObjectArrayList<ItemStack>> info) {
      Retired.loot(table, info.getReturnValue(), context.getLevel().registryAccess(), context.getRandom());
      com.sololeveling.OldGear.loot(table, info.getReturnValue(), context.getRandom());
   }
}
