package net.bettercombat.logic;

import net.bettercombat.api.WeaponAttributes;
import net.minecraft.world.item.ItemStack;

public class WeaponRegistry {
   public static native WeaponAttributes getAttributes(ItemStack stack);
}
