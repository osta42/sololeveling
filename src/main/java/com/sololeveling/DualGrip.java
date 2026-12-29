package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.bettercombat.api.AttackHand;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.api.WeaponAttributes.Attack;
import net.bettercombat.api.WeaponAttributes.HitBoxShape;
import net.bettercombat.logic.WeaponRegistry;
import net.minecraft.world.item.ItemStack;

/**
 * Any two melee weapons can be held as a pair, two-handers too (owner, 2026-12-28; docs/CLASSES.md, "Any two weapons").
 * Better Combat hides the off hand beside a two-hander and swings those with both arms; the combatmixin classes ask here
 * instead. A two-hander in a pair is swung by one arm at a time, with the one-handed form of each of its moves: same
 * damage, reach, angle, timing and sound. A two-hander alone is untouched. Only loaded together with Better Combat.
 */
public final class DualGrip {
   private static final Map<WeaponAttributes, WeaponAttributes> ONE_ARM = new WeakHashMap<>();

   private DualGrip() {
   }

   /** Two melee weapons of which at least one is a two-hander: the pairs Better Combat refuses by itself. */
   public static boolean pair(WeaponAttributes main, WeaponAttributes off) {
      return main != null && off != null && (main.isTwoHanded() || off.isTwoHanded()) && melee(main) && melee(off);
   }

   public static boolean pair(ItemStack main, ItemStack off) {
      return !main.isEmpty() && !off.isEmpty() && pair(WeaponRegistry.getAttributes(main), WeaponRegistry.getAttributes(off));
   }

   /** Bows, crossbows, staves, wands and tools have no melee weapon type, so they keep Better Combat's own rule. */
   private static boolean melee(WeaponAttributes weapon) {
      return BetterCombatLink.weaponOf(weapon.category()) != null;
   }

   /** The swing of a two-hander in a pair, done with one arm. */
   public static AttackHand oneArm(AttackHand hand) {
      WeaponAttributes weapon = oneArm(hand.attributes());
      Attack[] before = hand.attributes().attacks();
      for (int i = 0; i < before.length; i++) {
         if (before[i] == hand.attack()) {
            return new AttackHand(weapon.attacks()[i], hand.combo(), hand.isOffHand(), weapon, hand.itemStack());
         }
      }
      return new AttackHand(oneArm(hand.attack()), hand.combo(), hand.isOffHand(), weapon, hand.itemStack());
   }

   private static synchronized WeaponAttributes oneArm(WeaponAttributes weapon) {
      return ONE_ARM.computeIfAbsent(weapon, w -> {
         List<Attack> attacks = new ArrayList<>();
         for (Attack attack : w.attacks()) {
            attacks.add(oneArm(attack));
         }
         return new WeaponAttributes(w.attackRange(), w.rangeBonus(), null, null, false, w.category(), attacks.toArray(new Attack[0]), w.trailAppearance());
      });
   }

   private static Attack oneArm(Attack a) {
      String move = move(a.animation(), a.hitbox());
      // the trail belongs to the move: a changed move takes the trail Better Combat has for it
      return move.equals(a.animation()) ? a : new Attack(a.conditions(), a.hitbox(), a.damageMultiplier(), a.movementSpeedMultiplier(), a.rangeMultiplier(),
         a.angle(), a.upswing(), move, a.swingSound(), a.impactSound(), List.of());
   }

   /** The one-handed form of a two-handed move; a move that is not two-handed stays. */
   static String move(String animation, HitBoxShape shape) {
      if (animation == null || !animation.contains("two_handed")) {
         return animation;
      }
      if (animation.contains("stab")) {
         return "bettercombat:one_handed_stab";
      }
      if (animation.contains("slam") || animation.contains("vertical")) {
         return "bettercombat:one_handed_slam";
      }
      if (animation.contains("horizontal_left")) {
         return "bettercombat:one_handed_slash_horizontal_left";
      }
      if (animation.contains("horizontal") || animation.contains("spin")) {
         return "bettercombat:one_handed_slash_horizontal_right";
      }
      return switch (shape) {
         case FORWARD_BOX -> "bettercombat:one_handed_stab";
         case VERTICAL_PLANE -> "bettercombat:one_handed_slam";
         case HORIZONTAL_PLANE -> "bettercombat:one_handed_slash_horizontal_right";
      };
   }
}
