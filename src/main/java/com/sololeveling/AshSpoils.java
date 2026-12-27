package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * What a Lord of the ash leaves each hunter (docs/overhaul/WASTELAND.md, section 8): less than a boss of the Citadel in
 * every line, from the tables of the gates. No graded metal, no finished gear, no Guardbreaker, no catalyst.
 */
final class AshSpoils {
   /** {@code stacks} from the gates' table of rank {@code tier}, at most {@code dear} of them of {@link GateSpoils#DEAR}. */
   record Line(int boxes, int vials, int runes, float scroll, int stacks, Rank tier, int dear, boolean keepsake) {
   }

   static final Line FIRST = new Line(2, 2, 1, 0.30F, 6, Rank.A, 1, true);
   static final Line AGAIN = new Line(0, 1, 0, 0.05F, 3, Rank.A, 0, false);
   /** The last of them, who has three phases. */
   static final Line LAST = new Line(2, 3, 2, 0.45F, 8, Rank.S, 2, true);

   private AshSpoils() {
   }

   static Line line(AshPlan plan, boolean first) {
      return !first ? AGAIN : plan.row.phases() > 2 ? LAST : FIRST;
   }

   static List<ItemStack> roll(AshPlan plan, boolean first, RandomSource random, Player player) {
      Line line = line(plan, first);
      List<ItemStack> loot = new ArrayList<>();
      add(loot, ModItems.REWARD_BOX.get(), line.boxes);
      add(loot, ModItems.MANA_VIAL_SUPREME.get(), line.vials);
      add(loot, ModItems.SKILL_RUNE.get(), line.runes);
      if (random.nextFloat() < line.scroll) {
         Skills.Skill skill = SystemLoot.scroll(random, player);
         if (skill != null) {
            loot.add(ModItems.SkillScroll.of(skill));
         }
      }
      List<GateSpoils.Entry> table = new ArrayList<>(GateSpoils.TIERS.get(line.tier.ordinal()));
      Collections.shuffle(table, new java.util.Random(random.nextLong()));
      int stacks = 0, dear = 0;
      for (GateSpoils.Entry entry : table) {
         Item item = GateSpoils.item(entry.id());
         boolean costly = GateSpoils.DEAR.contains(entry.id());
         if (stacks >= line.stacks || item == null || costly && dear >= line.dear) {
            continue;
         }
         loot.add(new ItemStack(item, entry.min() + random.nextInt(entry.max() - entry.min() + 1)));
         stacks++;
         dear += costly ? 1 : 0;
      }
      if (line.keepsake) {
         loot.add(plan.keepsake());
      }
      return loot;
   }

   private static void add(List<ItemStack> loot, Item item, int count) {
      if (count > 0) {
         loot.add(new ItemStack(item, count));
      }
   }
}
