package com.sololeveling;

import java.lang.reflect.Method;
import java.util.Locale;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

/**
 * Better Combat, read by reflection so the System runs without it (owner, 2026-12-19: keep both and make them mesh).
 * Better Combat swings; the System keeps posture, dodge and parry. Two things are read from it: the weapon category
 * it gives an item (so a weapon the System can't name by its id still gets a mastery and a posture factor), and which
 * hit of a combo is landing (the last one is the finisher, which is harder on posture).
 */
public final class BetterCombatLink {
   private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static boolean tried;
   private static Method getAttributes;
   private static Method category;
   private static Method getComboCount;
   private static Method getCurrentAttack;
   private static Method combo;
   private static Method comboCurrent;
   private static Method comboTotal;

   private BetterCombatLink() {
   }

   private static synchronized boolean ready() {
      if (!tried) {
         tried = true;
         try {
            ClassLoader loader = BetterCombatLink.class.getClassLoader();
            Class<?> registry = Class.forName("net.bettercombat.logic.WeaponRegistry", false, loader);
            Class<?> attributes = Class.forName("net.bettercombat.api.WeaponAttributes", false, loader);
            Class<?> properties = Class.forName("net.bettercombat.logic.PlayerAttackProperties", false, loader);
            Class<?> helper = Class.forName("net.bettercombat.logic.PlayerAttackHelper", false, loader);
            Class<?> hand = Class.forName("net.bettercombat.api.AttackHand", false, loader);
            Class<?> state = Class.forName("net.bettercombat.api.ComboState", false, loader);
            getAttributes = registry.getMethod("getAttributes", ItemStack.class);
            category = attributes.getMethod("category");
            getComboCount = properties.getMethod("getComboCount");
            getCurrentAttack = helper.getMethod("getCurrentAttack", Player.class, int.class);
            combo = hand.getMethod("combo");
            comboCurrent = state.getMethod("current");
            comboTotal = state.getMethod("total");
            LOG.info("[solo_leveling] Better Combat found: weapon categories and combo finishers are read from it");
         } catch (ClassNotFoundException e) {
            getAttributes = null;
         } catch (ReflectiveOperationException | LinkageError e) {
            getAttributes = null;
            LOG.warn("[solo_leveling] Better Combat is present but its API changed; the link is off", e);
         }
      }
      return getAttributes != null;
   }

   /** Better Combat's category for this item, or null. */
   static String category(ItemStack stack) {
      if (stack.isEmpty() || !ready()) {
         return null;
      }
      try {
         Object attributes = getAttributes.invoke(null, stack);
         return attributes == null ? null : (String) category.invoke(attributes);
      } catch (ReflectiveOperationException | RuntimeException e) {
         return null;
      }
   }

   /** The System's weapon type for this item by its Better Combat category, or null. */
   static Mastery.Weapon weapon(ItemStack stack) {
      return weaponOf(category(stack));
   }

   /** Maps a Better Combat category to a weapon type. Staves, wands, whips and tools are left unnamed. */
   static Mastery.Weapon weaponOf(String category) {
      if (category == null || category.isEmpty()) {
         return null;
      }
      return switch (category.toLowerCase(Locale.ROOT)) {
         case "sword", "claymore", "katana", "rapier", "cutlass", "coral_blade", "soul_knife", "longsword", "greatsword", "saber" -> Mastery.Weapon.SWORD;
         case "dagger", "sickle", "fist", "claw", "knife", "gauntlet" -> Mastery.Weapon.DAGGER;
         case "axe", "heavy_axe", "double_axe", "battleaxe" -> Mastery.Weapon.AXE;
         case "mace", "hammer", "club", "anchor", "flail" -> Mastery.Weapon.BLUNT;
         case "spear", "glaive", "halberd", "lance", "trident", "scythe", "battlestaff", "pike" -> Mastery.Weapon.POLEARM;
         case "twin_blade", "twinblade", "dual_blade" -> Mastery.Weapon.DUAL;
         default -> null;
      };
   }

   /**
    * Whether the hit landing now is the last of a Better Combat combo of two or more. Only true while Better Combat is
    * handling the player's attack on the server (it clears the combo count to -1 afterwards).
    */
   static boolean finisher(Player player) {
      if (!ready()) {
         return false;
      }
      try {
         int count = (Integer) getComboCount.invoke(player);
         if (count < 0) {
            return false;
         }
         Object hand = getCurrentAttack.invoke(null, player, count);
         if (hand == null) {
            return false;
         }
         Object state = combo.invoke(hand);
         int current = (Integer) comboCurrent.invoke(state);
         int total = (Integer) comboTotal.invoke(state);
         return total >= 2 && current == total;
      } catch (ReflectiveOperationException | RuntimeException e) {
         return false;
      }
   }
}
