package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

/**
 * What a captain of the valley leaves each hunter who was there (docs/overhaul/VALLEY-JOURNEY.md, section 8): less than a
 * Lord of the ash in every line. The Hollow Crown asks for it, once for each hunter, and lays it out for them alone;
 * neither mod needs the other to compile.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class ValeCaptains {
   static final float RUNE = 0.25F;

   private ValeCaptains() {
   }

   static List<ItemStack> roll(boolean first, RandomSource random) {
      List<ItemStack> loot = new ArrayList<>();
      if (first) {
         loot.add(new ItemStack(ModItems.REWARD_BOX.get()));
      }
      loot.add(new ItemStack(ModItems.MANA_VIAL_GREATER.get(), first ? 2 : 1));
      if (first && random.nextFloat() < RUNE) {
         loot.add(new ItemStack(ModItems.SKILL_RUNE.get()));
      }
      List<GateSpoils.Entry> table = new ArrayList<>(GateSpoils.TIERS.get(Rank.B.ordinal()));
      Collections.shuffle(table, new java.util.Random(random.nextLong()));
      int left = first ? 3 : 1;
      for (GateSpoils.Entry entry : table) {
         Item item = GateSpoils.item(entry.id());
         if (left > 0 && item != null && !GateSpoils.DEAR.contains(entry.id())) {
            loot.add(new ItemStack(item, entry.min() + random.nextInt(entry.max() - entry.min() + 1)));
            left--;
         }
      }
      return loot;
   }

   @SubscribeEvent
   static void onStart(ServerAboutToStartEvent event) {
      try {
         Class.forName("com.hollowcrown.Explored").getField("captain").set(null, (BiFunction<ServerPlayer, Boolean, List<ItemStack>>)(player, first) -> roll(first, player.getRandom()));
      } catch (ReflectiveOperationException | LinkageError e) {
         // no Hollow Crown, or one without captains: nothing to pay for
      }
   }
}
