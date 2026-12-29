package net.bettercombat.logic;

import net.bettercombat.api.AttackHand;
import net.bettercombat.api.WeaponAttributes;
import net.minecraft.world.entity.player.Player;

public class PlayerAttackHelper {
   public static native boolean isDualWielding(Player player);

   public static native boolean isDualWielding(WeaponAttributes main, WeaponAttributes off);

   public static native boolean isTwoHandedWielding(Player player);

   public static native AttackHand getCurrentAttack(Player player, int combo);

   public static native Pose poseForPlayer(Player player);
}
