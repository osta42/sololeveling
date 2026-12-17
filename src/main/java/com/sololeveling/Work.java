package com.sololeveling;

import java.util.Locale;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.ItemFishedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * Work: the everyday tasks of the world pay the hunter too. Each task feeds a trade and a little System XP; a trade's
 * level brings a perk. Trades level by doing, never by spending anything.
 */
public final class Work {
   public enum Trade {
      /** Ores mined. Perk: blocks break faster. */
      MINING(4),
      /** Logs felled. Perk: blocks break faster. */
      LOGGING(1),
      /** Ripe crops harvested. Perk: a chance the harvest drops again. */
      FARMING(2),
      /** Catches reeled in. Perk: luck. */
      FISHING(6),
      /** Things smelted or cooked. Perk: food heals a little on top. */
      COOKING(1);

      /** Trade points, and base System XP, for one unit of the task. */
      public final int value;

      Trade(int value) {
         this.value = value;
      }

      public String id() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String key() {
         return "work.solo_leveling." + this.id();
      }
   }

   public static final int MAX_LEVEL = 10;
   /** Each trade level of Mining or Logging adds this much block breaking speed. */
   public static final double BREAK_SPEED_PER_LEVEL = 0.02;
   /** Each Farming level adds this chance of a second harvest. */
   public static final float SECOND_HARVEST_PER_LEVEL = 0.04F;
   public static final double LUCK_PER_LEVEL = 0.2;
   /** Each Cooking level adds this much healing to anything eaten. */
   public static final float MEAL_HEAL_PER_LEVEL = 0.4F;
   private static final ResourceLocation BREAK_SPEED = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "work/break_speed");
   private static final ResourceLocation LUCK = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "work/luck");

   private Work() {
   }

   public static int points(PlayerData data, Trade trade) {
      return data.num("work." + trade.id());
   }

   /** Points a trade level takes: 60, 240, 540 ... 6000 for level 10. */
   public static int pointsFor(int level) {
      return 60 * level * level;
   }

   public static int level(PlayerData data, Trade trade) {
      return Math.min(MAX_LEVEL, (int)Math.sqrt(points(data, trade) / 60.0));
   }

   /**
    * System XP for a unit of work. It grows with the hunter's level so a day's work still matters later on, but stops
    * growing at the soft cap like every other reward.
    */
   public static long xp(Trade trade, int units, int hunterLevel) {
      return Math.round(trade.value * units * (1.0 + Math.min(hunterLevel, Sys.SOFT_CAP) * 0.1));
   }

   /** Counts work done: trade points, System XP, and a line when the trade levels. */
   public static void did(ServerPlayer player, Trade trade, int units) {
      if (units <= 0 || player.isSpectator()) {
         return;
      }
      PlayerData data = Sys.data(player);
      int before = level(data, trade);
      if (before < MAX_LEVEL) {
         data.add("work." + trade.id(), trade.value * units);
      }
      long xp = xp(trade, units, data.level);
      Sys.addXp(player, xp);
      int after = level(data, trade);
      if (after > before) {
         apply(player);
         player.sendSystemMessage(Component.translatable("work.solo_leveling.level_up", Component.translatable(trade.key()), after,
            Component.translatable(trade.key() + ".perk")));
      } else {
         Sys.overlay(player, Component.translatable("work.solo_leveling.gain", xp, Component.translatable(trade.key())));
      }
      player.syncData(SoloLeveling.DATA);
   }

   /** The perks that are attributes: block breaking speed from Mining and Logging, luck from Fishing. */
   public static void apply(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      set(player.getAttribute(Attributes.BLOCK_BREAK_SPEED), BREAK_SPEED,
         BREAK_SPEED_PER_LEVEL * (level(data, Trade.MINING) + level(data, Trade.LOGGING)), AttributeModifier.Operation.ADD_MULTIPLIED_BASE);
      set(player.getAttribute(Attributes.LUCK), LUCK, LUCK_PER_LEVEL * level(data, Trade.FISHING), AttributeModifier.Operation.ADD_VALUE);
   }

   private static void set(AttributeInstance instance, ResourceLocation id, double amount, AttributeModifier.Operation operation) {
      if (instance == null) {
         return;
      }
      if (amount > 0.0) {
         instance.addOrReplacePermanentModifier(new AttributeModifier(id, amount, operation));
      } else {
         instance.removeModifier(id);
      }
   }

   /** Which trade breaking this block is work for, or null. An ore that drops itself (Silk Touch) is not mined yet. */
   static Trade tradeOf(BlockState state, Iterable<ItemStack> drops) {
      if (state.is(Tags.Blocks.ORES)) {
         for (ItemStack drop : drops) {
            if (drop.is(state.getBlock().asItem())) {
               return null;
            }
         }
         return Trade.MINING;
      } else if (state.is(BlockTags.LOGS)) {
         return Trade.LOGGING;
      } else if (state.getBlock() instanceof CropBlock crop && crop.isMaxAge(state)) {
         return Trade.FARMING;
      }
      return null;
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onDrops(BlockDropsEvent event) {
      if (event.isCanceled() || !(event.getBreaker() instanceof ServerPlayer player)) {
         return;
      }
      Trade trade = tradeOf(event.getState(), event.getDrops().stream().map(ItemEntity::getItem).toList());
      if (trade == null) {
         return;
      }
      if (trade == Trade.FARMING && player.getRandom().nextFloat() < SECOND_HARVEST_PER_LEVEL * level(Sys.data(player), Trade.FARMING)) {
         // the harvest drops again
         for (ItemEntity drop : java.util.List.copyOf(event.getDrops())) {
            event.getDrops().add(new ItemEntity(event.getLevel(), drop.getX(), drop.getY(), drop.getZ(), drop.getItem().copy()));
         }
      }
      did(player, trade, 1);
   }

   @SubscribeEvent
   public static void onFished(ItemFishedEvent event) {
      if (!event.isCanceled() && event.getEntity() instanceof ServerPlayer player) {
         did(player, Trade.FISHING, Math.max(1, event.getDrops().size()));
      }
   }

   @SubscribeEvent
   public static void onSmelted(PlayerEvent.ItemSmeltedEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         did(player, Trade.COOKING, Math.max(1, event.getSmelting().getCount()));
      }
   }

   /** Cooking's perk: anything eaten heals a little on top. */
   @SubscribeEvent
   public static void onEaten(LivingEntityUseItemEvent.Finish event) {
      if (event.getEntity() instanceof ServerPlayer player && event.getItem().has(DataComponents.FOOD)) {
         int level = level(Sys.data(player), Trade.COOKING);
         if (level > 0) {
            player.heal(MEAL_HEAL_PER_LEVEL * level);
         }
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         apply(player);
      }
   }

   @SubscribeEvent
   public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         apply(player);
      }
   }
}
