package com.sololeveling.mixin;

import com.sololeveling.OldGear;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Whatever list a villager's offers were drawn from, retired class gear is not among them ({@link OldGear}). */
@Mixin(AbstractVillager.class)
public abstract class AbstractVillagerMixin {
   @Inject(method = "addOffersFromItemListings", at = @At("RETURN"))
   private void sololeveling$oldGear(MerchantOffers offers, VillagerTrades.ItemListing[] from, int count, CallbackInfo info) {
      OldGear.offers(offers);
   }
}
