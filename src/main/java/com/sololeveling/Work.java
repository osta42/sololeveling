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
      MINING(4, 0.01),
      /** Logs felled. Perk: blocks break faster. */
      LOGGING(1, 0.004),
      /** Ripe crops harvested. Perk: a chance the harvest drops again. */
      FARMING(2, 0.005),
      /** Catches reeled in. Perk: luck. */
      FISHING(6, 0.025),
      /** Things smelted or cooked. Perk: food heals a little on top. */
      COOKING(1, 0.0025),
      /** Gear crafted, repaired or upgraded (anvil, smithing table, Silent Gear parts). Perk: levels back at the anvil. */
      SMITHING(2, 0.0125),
      /** Animals tamed or bred. Perk: the hunter's own animals take less damage. */
      TAMING(3, 0.1 / 3.0);

      /** Trade points for one unit of the task. */
      public final int value;
      /** The share of the hunter's level that unit pays. */
      public final double share;

      Trade(int value, double share) {
         this.value = value;
         this.share = share;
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
   /** Smithing: every this many levels, one experience level back on each anvil job (never below a cost of 1). */
   public static final int ANVIL_LEVELS_PER_REFUND = 2;
   /** Taming: each level takes this share off the damage the hunter's own animals take. */
   public static final float PET_GUARD_PER_LEVEL = 0.03F;
   /** Units of Smithing for a piece of gear: one per this much durability, from 1 to {@link #GEAR_UNITS_MAX}. */
   public static final int DURABILITY_PER_UNIT = 250;
   public static final int GEAR_UNITS_MAX = 8;
   /** Units of Taming for taming an animal, and for breeding two. */
   public static final int TAME_UNITS = 3;
   public static final int BREED_UNITS = 1;
   /**
    * Work pays a share of a level ({@link Trade#share}) at any level, as gates, hunts and floors do (owner, 2026-12-24: "Make the other things progress the same as combat exp and then make a level
    * per 100 ores"): an ore 1%, so 100 ores are a level. In 2.56.0 the slow work was raised (owner: "it seems
    * difficult for smithing"): the best gear 10% a piece, a tamed animal 10%, a catch 2.5%, a log 0.4%.
    * A trade with a villager pays this for each point of XP the villager gets from a trade, and one more.
    */
   public static final double SHARE_PER_TRADE_XP = 0.001;
   /**
    * Smelting and cooking pay at most this many levels a Minecraft day (20 minutes), and all other work but Mining as many again, about what the gates and
    * hunts of the same time pay: a wall of furnaces or a farm would otherwise be free levels. An ore can be mined only once
    * (see {@link Ores#placed}), so Mining has no limit. Trade points keep coming either way.
    */
   public static final double SIDE_DAILY_SHARE = 1.0;
   /** Farming's own limit, in levels a Minecraft day (owner, 2026-12-24: "Farming needs a limit of 2 per day cuz that's OP but it's fun"). */
   public static final double FARM_DAILY_SHARE = 2.0;
   public static final long DAY = 24000L;
   private static final java.util.Map<java.util.UUID, ItemStack[]> SMITHING_SEEN = new java.util.HashMap<>();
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
    * System XP for a unit of work: a share of what the hunter's level needs, see {@link Trade#share}.
    */
   public static long xp(Trade trade, int units, int hunterLevel) {
      return Math.max(1L, Math.round(units * trade.share * Sys.xpForLevel(hunterLevel)));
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
      if (trade == Trade.MINING) {
         Sys.addXp(player, xp);
      } else {
         xp = sideXp(player, xp, trade == Trade.COOKING ? "smelt" : trade == Trade.FARMING ? "farm" : "side");
      }
      int after = level(data, trade);
      if (after > before) {
         apply(player);
         player.sendSystemMessage(Component.translatable("work.solo_leveling.level_up", Component.translatable(trade.key()), after,
            Component.translatable(trade.key() + ".perk")));
      } else {
         Sys.overlay(player, xp > 0L ? Component.translatable("work.solo_leveling.gain", xp, Component.translatable(trade.key()))
            : Component.translatable("work.solo_leveling.capped", Component.translatable(trade.key())));
      }
      player.syncData(SoloLeveling.DATA);
   }

   /** The most side-path XP a hunter of this level earns in one day. */
   public static long sideAllowance(int hunterLevel) {
      return Math.round(Sys.xpForLevel(hunterLevel) * SIDE_DAILY_SHARE);
   }

   /** Side-path XP already earned today ({@code now} is the game time). */
   public static long sideUsed(PlayerData data, long now) {
      return used(data, now, "side");
   }

   /** The same for smelting and cooking, which have a limit of their own. */
   public static long smeltUsed(PlayerData data, long now) {
      return used(data, now, "smelt");
   }

   /** The same for farming, whose own limit is {@link #FARM_DAILY_SHARE}. */
   public static long farmUsed(PlayerData data, long now) {
      return used(data, now, "farm");
   }

   /** The most farming XP a hunter of this level earns in one day. */
   public static long farmAllowance(int hunterLevel) {
      return Math.round(Sys.xpForLevel(hunterLevel) * FARM_DAILY_SHARE);
   }

   private static long used(PlayerData data, long now, String purse) {
      return data.num(purse + ".day") == (int)(now / DAY) + 1 ? data.time(purse + ".xp") : 0L;
   }

   /** Pays side-path XP up to what is left of today's allowance. Returns what was paid. */
   public static long sideXp(ServerPlayer player, long amount) {
      return sideXp(player, amount, "side");
   }

   private static long sideXp(ServerPlayer player, long amount, String purse) {
      PlayerData data = Sys.data(player);
      long now = player.level().getGameTime();
      long used = used(data, now, purse);
      long paid = Math.max(0L, Math.min(amount, (purse.equals("farm") ? farmAllowance(data.level) : sideAllowance(data.level)) - used));
      data.num(purse + ".day", (int)(now / DAY) + 1);
      data.time(purse + ".xp", used + paid);
      if (paid > 0L) {
         Sys.addXp(player, paid);
      }
      return paid;
   }

   /** System XP for a trade with a villager: the villager's own XP for the trade, plus one, as shares of a level. */
   public static long tradeXp(int villagerXp, int hunterLevel) {
      return Math.max(1L, Math.round((1 + Math.max(0, villagerXp)) * SHARE_PER_TRADE_XP * Sys.xpForLevel(hunterLevel)));
   }

   /** Units of Smithing a piece of gear is worth: by its durability, or 1 for a Silent Gear part; 0 for anything else. */
   public static int gearUnits(ItemStack stack) {
      if (stack.isEmpty()) {
         return 0;
      }
      if (stack.isDamageableItem()) {
         return Math.clamp(1 + stack.getMaxDamage() / DURABILITY_PER_UNIT, 1, GEAR_UNITS_MAX);
      }
      ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
      return isSilentGearPart(id) ? 1 : 0;
   }

   /** A Silent Gear part, known by name so this mod needs no Silent Gear to build or run. */
   static boolean isSilentGearPart(ResourceLocation id) {
      if (!id.getNamespace().equals("silentgear")) {
         return false;
      }
      String path = id.getPath();
      for (String part : new String[]{"blade", "head", "rod", "binding", "grip", "tip", "coating", "fletching", "main", "part", "kit"}) {
         if (path.contains(part)) {
            return true;
         }
      }
      return false;
   }

   /** Levels Smithing gives back on an anvil job that cost {@code cost}. */
   public static int anvilRefund(int smithingLevel, int cost) {
      return Math.max(0, Math.min(cost - 1, smithingLevel / ANVIL_LEVELS_PER_REFUND));
   }

   @SubscribeEvent
   public static void onCrafted(PlayerEvent.ItemCraftedEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         did(player, Trade.SMITHING, gearUnits(event.getCrafting()));
      }
   }

   /** Repairing, combining or enchanting gear at an anvil is Smithing; Smithing gives levels back. */
   @SubscribeEvent
   public static void onAnvil(net.neoforged.neoforge.event.entity.player.AnvilRepairEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      if (!player.getAbilities().instabuild && player.containerMenu instanceof net.minecraft.world.inventory.AnvilMenu anvil) {
         // the cost is taken just before this event
         int refund = anvilRefund(level(Sys.data(player), Trade.SMITHING), anvil.getCost());
         if (refund > 0) {
            player.giveExperienceLevels(refund);
         }
      }
      did(player, Trade.SMITHING, Math.max(1, gearUnits(event.getOutput())));
   }

   /**
    * The smithing table fires no event of its own: an upgrade is seen as the template, the base and the addition all
    * going down in the same tick while a result was waiting.
    */
   @SubscribeEvent
   public static void onSmithingTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      if (!(player.containerMenu instanceof net.minecraft.world.inventory.SmithingMenu menu)) {
         SMITHING_SEEN.remove(player.getUUID());
         return;
      }
      ItemStack[] now = new ItemStack[4];
      for (int i = 0; i < 4; i++) {
         now[i] = menu.getSlot(i).getItem().copy();
      }
      ItemStack[] seen = SMITHING_SEEN.put(player.getUUID(), now);
      if (seen != null && smithed(seen, now)) {
         did(player, Trade.SMITHING, Math.max(1, gearUnits(seen[3])));
      }
   }

   /** True when the table's three inputs all went down at once while a result was there to take. */
   static boolean smithed(ItemStack[] before, ItemStack[] after) {
      if (before[3].isEmpty()) {
         return false;
      }
      for (int i = 0; i < 3; i++) {
         if (before[i].isEmpty() || after[i].getCount() >= before[i].getCount() && ItemStack.isSameItemSameComponents(after[i], before[i])) {
            return false;
         }
      }
      return true;
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onTamed(net.neoforged.neoforge.event.entity.living.AnimalTameEvent event) {
      if (!event.isCanceled() && event.getTamer() instanceof ServerPlayer player) {
         did(player, Trade.TAMING, TAME_UNITS);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onBred(net.neoforged.neoforge.event.entity.living.BabyEntitySpawnEvent event) {
      if (!event.isCanceled() && event.getChild() != null && event.getCausedByPlayer() instanceof ServerPlayer player) {
         did(player, Trade.TAMING, BREED_UNITS);
      }
   }

   /** Damage to one of the hunter's animals after Taming's guard. */
   public static float petGuard(int tamingLevel, float amount) {
      return amount * (1.0F - PET_GUARD_PER_LEVEL * Math.clamp(tamingLevel, 0, MAX_LEVEL));
   }

   /** Taming's perk: the hunter's own animals (pets and horses) take less damage. */
   @SubscribeEvent
   public static void onPetHurt(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof net.minecraft.world.entity.OwnableEntity pet && pet.getOwner() instanceof ServerPlayer owner) {
         int level = level(Sys.data(owner), Trade.TAMING);
         if (level > 0) {
            event.setAmount(petGuard(level, event.getAmount()));
         }
      }
   }

   /** Trading with a villager pays System XP (side-path capped); it is no trade of its own. */
   @SubscribeEvent
   public static void onTrade(net.neoforged.neoforge.event.entity.player.TradeWithVillagerEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.isSpectator()) {
         long paid = sideXp(player, tradeXp(event.getMerchantOffer().getXp(), Sys.data(player).level));
         Sys.overlay(player, paid > 0L ? Component.translatable("work.solo_leveling.gain", paid, Component.translatable("work.solo_leveling.trading"))
            : Component.translatable("work.solo_leveling.capped", Component.translatable("work.solo_leveling.trading")));
         player.syncData(SoloLeveling.DATA);
      }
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

   /** Which trade breaking this block is work for, or null. An ore that drops itself (Silk Touch) is not mined yet; ancient debris always does. */
   static Trade tradeOf(BlockState state, Iterable<ItemStack> drops) {
      if (state.is(Tags.Blocks.ORES_NETHERITE_SCRAP)) {
         return Trade.MINING;
      } else if (state.is(Tags.Blocks.ORES)) {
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
      if (trade == null || (trade == Trade.MINING || trade == Trade.LOGGING) && Ores.placed(event.getLevel(), event.getPos())) {
         // an ore or log someone placed is no work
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

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      SMITHING_SEEN.remove(event.getEntity().getUUID());
   }
}
