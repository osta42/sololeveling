package com.sololeveling;

import java.util.function.BiConsumer;
import net.bettercombat.api.AttackHand;
import net.bettercombat.logic.PlayerAttackHelper;
import net.bettercombat.logic.Pose;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Any two melee weapons as a pair (DualGrip), against the real Better Combat, Paladins and Wizards: -PwithSpells. */
final class SelfTestPairs {
   private SelfTestPairs() {
   }

   private static ItemStack item(String id) {
      return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
   }

   private static void hold(Player player, ItemStack main, ItemStack off) {
      player.setItemInHand(InteractionHand.MAIN_HAND, main);
      player.getInventory().offhand.set(0, off);
   }

   static void run(Player player, BiConsumer<String, Boolean> check) {
      ItemStack mainWas = player.getMainHandItem(), offWas = player.getInventory().offhand.get(0);
      String[] twoHanders = {"paladins:iron_claymore", "paladins:iron_great_hammer"};
      String[] others = {"paladins:iron_claymore", "paladins:iron_great_hammer", "paladins:iron_mace", "minecraft:iron_sword", "minecraft:iron_axe", "minecraft:trident"};
      for (String a : twoHanders) {
         for (String b : others) {
            pair(player, item(a), item(b), check);
            pair(player, item(b), item(a), check);
         }
      }
      hold(player, item("paladins:iron_claymore"), ItemStack.EMPTY);
      AttackHand alone = PlayerAttackHelper.getCurrentAttack(player, 0);
      check.accept("a claymore alone keeps both hands, its stance and its own moves", PlayerAttackHelper.isTwoHandedWielding(player) && alone.attributes().isTwoHanded()
         && alone.attack().animation().contains("two_handed") && PlayerAttackHelper.poseForPlayer(player).base().contains("two_handed") && !Mastery.dualWielding(player));
      for (String no : new String[]{"minecraft:shield", "minecraft:torch", "minecraft:bow", "wizards:staff_arcane", "wizards:wand_arcane", "minecraft:iron_pickaxe"}) {
         hold(player, item("paladins:iron_claymore"), item(no));
         check.accept("a claymore and " + no + " are no pair: the off hand stays away as before", !player.getInventory().offhand.get(0).isEmpty()
            && player.getOffhandItem().isEmpty() && !PlayerAttackHelper.isDualWielding(player));
      }
      hold(player, new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_AXE));
      check.accept("sword and axe still pair by Better Combat's own rule", PlayerAttackHelper.isDualWielding(player) && !player.getOffhandItem().isEmpty()
         && PlayerAttackHelper.getCurrentAttack(player, 1).isOffHand());
      hold(player, mainWas, offWas);
   }

   private static void pair(Player player, ItemStack main, ItemStack off, BiConsumer<String, Boolean> check) {
      hold(player, main, off);
      boolean moves = true;
      for (int combo = 0; combo < 12; combo++) {
         AttackHand hand = PlayerAttackHelper.getCurrentAttack(player, combo);
         moves &= hand != null && hand.isOffHand() == (combo % 2 == 1) && !hand.attributes().isTwoHanded() && !hand.attack().animation().contains("two_handed")
            && hand.itemStack() == (combo % 2 == 1 ? off : main);
      }
      Pose pose = PlayerAttackHelper.poseForPlayer(player);
      String names = main.getItem() + " + " + off.getItem();
      check.accept(names + " are a pair, both shown and both counted", !main.isEmpty() && !off.isEmpty() && player.getOffhandItem() == off
         && PlayerAttackHelper.isDualWielding(player) && !PlayerAttackHelper.isTwoHandedWielding(player) && Mastery.dualWielding(player));
      check.accept(names + ": the hands take turns, one arm each", moves && !pose.base().contains("two_handed") && !pose.offHand().contains("two_handed"));
   }
}
