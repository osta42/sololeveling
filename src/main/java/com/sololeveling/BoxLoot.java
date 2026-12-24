package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * What a Reward Box holds (owner, 2026-12-24: "reward boxes are terrible past the first day of playing so make them scale
 * with teh player level"). One step for each hunter rank and one more from level 100, by the level at which it is opened.
 * Boxes also lie in ordinary chests, so even the best stays below a Citadel room's chest in graded metal and gear. The
 * numbers are the builder's: docs/GEAR.md, "Reward Boxes".
 */
public final class BoxLoot {
   /** So many of an item, from {@code least} to {@code most}. */
   record Find(Item item, int least, int most) {
   }

   /**
    * One step: from which level, how many different finds, the odds of a graded material, the most in its stack, its metal,
    * the odds that it is an endgame alloy instead, its usual grade and the odds of one better; the odds of a mana vial and
    * of a Supreme one instead of a Greater; of a Skill Rune, of a finished piece of Silent Gear and of a Skill Scroll.
    */
   record Step(int level, int finds, float graded, int most, Rank metal, float endgame, Rank grade, float better, float vial, float supreme, float rune, float gear, float scroll,
         List<Find> pool) {
   }

   static final List<Step> STEPS = List.of(
      new Step(1, 1, 0.0F, 1, Rank.E, 0.0F, Rank.E, 0.0F, 0.0F, 0.0F, 0.08F, 0.0F, 0.0F, List.of(new Find(Items.IRON_INGOT, 8, 16), new Find(Items.GOLD_INGOT, 6, 12),
         new Find(Items.EMERALD, 4, 8), new Find(Items.DIAMOND, 1, 3), new Find(Items.EXPERIENCE_BOTTLE, 6, 12))),
      new Step(Rank.D.level, 2, 0.50F, 2, Rank.D, 0.0F, Rank.E, 0.40F, 0.30F, 0.0F, 0.10F, 0.0F, 0.0F, List.of(new Find(Items.GOLD_INGOT, 12, 20), new Find(Items.EMERALD, 8, 14),
         new Find(Items.DIAMOND, 2, 4), new Find(Items.GOLDEN_APPLE, 1, 2), new Find(Items.EXPERIENCE_BOTTLE, 12, 20))),
      new Step(Rank.C.level, 2, 0.75F, 2, Rank.C, 0.0F, Rank.D, 0.40F, 0.50F, 0.0F, 0.12F, 0.0F, 0.0F, List.of(new Find(Items.EMERALD, 14, 22), new Find(Items.DIAMOND, 4, 7),
         new Find(Items.GOLDEN_APPLE, 2, 4), new Find(Items.NETHERITE_SCRAP, 1, 2), new Find(Items.EXPERIENCE_BOTTLE, 18, 28))),
      new Step(Rank.B.level, 2, 1.0F, 2, Rank.B, 0.0F, Rank.C, 0.30F, 0.60F, 0.25F, 0.14F, 0.0F, 0.0F, List.of(new Find(Items.DIAMOND, 7, 11), new Find(Items.GOLDEN_APPLE, 4, 6),
         new Find(Items.NETHERITE_SCRAP, 2, 4), new Find(Items.ENDER_PEARL, 8, 12), new Find(Items.EXPERIENCE_BOTTLE, 26, 40))),
      new Step(Rank.A.level, 2, 1.0F, 3, Rank.A, 0.0F, Rank.B, 0.20F, 0.70F, 0.50F, 0.16F, 0.05F, 0.01F, List.of(new Find(Items.DIAMOND, 10, 16), new Find(Items.NETHERITE_INGOT, 1, 2),
         new Find(Items.ENCHANTED_GOLDEN_APPLE, 1, 1), new Find(Items.TOTEM_OF_UNDYING, 1, 1), new Find(Items.EXPERIENCE_BOTTLE, 40, 56))),
      new Step(Rank.S.level, 3, 1.0F, 3, Rank.A, 0.15F, Rank.B, 0.35F, 0.80F, 0.75F, 0.18F, 0.08F, 0.02F, List.of(new Find(Items.DIAMOND_BLOCK, 2, 3), new Find(Items.NETHERITE_INGOT, 2, 3),
         new Find(Items.ENCHANTED_GOLDEN_APPLE, 1, 2), new Find(Items.TOTEM_OF_UNDYING, 1, 1), new Find(Items.EXPERIENCE_BOTTLE, 56, 64))),
      new Step(100, 3, 1.0F, 4, Rank.A, 0.35F, Rank.A, 0.12F, 1.0F, 1.0F, 0.20F, 0.12F, 0.03F, List.of(new Find(Items.DIAMOND_BLOCK, 3, 5), new Find(Items.NETHERITE_INGOT, 3, 5),
         new Find(Items.ENCHANTED_GOLDEN_APPLE, 2, 3), new Find(Items.TOTEM_OF_UNDYING, 1, 1), new Find(Items.EXPERIENCE_BOTTLE, 64, 64))));

   private BoxLoot() {
   }

   /** The step a hunter of this level is on. */
   static Step step(int level) {
      Step now = STEPS.getFirst();
      for (Step step : STEPS) {
         if (level >= step.level) {
            now = step;
         }
      }
      return now;
   }

   /** What a box holds when a hunter of this level opens it; never empty. {@code player} picks a scroll they do not know yet. */
   static List<ItemStack> roll(ServerLevel world, RandomSource random, int level, Player player) {
      Step step = step(level);
      List<ItemStack> loot = new ArrayList<>();
      List<Find> pool = new ArrayList<>(step.pool);
      for (int i = 0; i < step.finds && !pool.isEmpty(); i++) {
         Find find = pool.remove(random.nextInt(pool.size()));
         loot.add(new ItemStack(find.item, find.least + random.nextInt(find.most - find.least + 1)));
      }
      if (level < Rank.C.level) {
         loot.add(new ItemStack(Items.GOLDEN_CARROT, 4 + random.nextInt(5)));
      }
      if (random.nextFloat() < step.graded) {
         ItemStack metal = GearGrades.graded(metal(step, random), grade(step, random), random);
         if (!metal.isEmpty()) {
            metal.setCount(Math.min(metal.getMaxStackSize(), 1 + random.nextInt(step.most)));
            loot.add(metal);
         }
      }
      if (random.nextFloat() < step.gear) {
         ItemStack gear = CitadelSpoils.smith(world, random.nextBoolean() ? CitadelSpoils.WEAPONS : CitadelSpoils.ARMOUR, metal(step, random), grade(step, random), random);
         if (!gear.isEmpty()) {
            loot.add(gear);
         }
      }
      if (random.nextFloat() < step.vial) {
         loot.add(new ItemStack((random.nextFloat() < step.supreme ? ModItems.MANA_VIAL_SUPREME : ModItems.MANA_VIAL_GREATER).get()));
      }
      if (random.nextFloat() < step.rune) {
         loot.add(new ItemStack(ModItems.SKILL_RUNE.get()));
      }
      if (random.nextFloat() < step.scroll) {
         Skills.Skill skill = SystemLoot.scroll(random, player);
         if (skill != null) {
            loot.add(ModItems.SkillScroll.of(skill));
         }
      }
      return loot;
   }

   private static Rank metal(Step step, RandomSource random) {
      return random.nextFloat() < step.endgame ? Rank.S : step.metal;
   }

   static Rank grade(Step step, RandomSource random) {
      return random.nextFloat() < step.better ? Rank.values()[Math.min(Rank.S.ordinal(), step.grade.ordinal() + 1)] : step.grade;
   }
}
