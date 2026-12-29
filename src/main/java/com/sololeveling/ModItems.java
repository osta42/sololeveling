package com.sololeveling;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The mod's items. */
public final class ModItems {
   public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(SoloLeveling.MODID);
   /** Dropped by every boss a player kills. Using it stores a rune to spend on a skill in the System window. */
   public static final DeferredItem<Item> SKILL_RUNE = ITEMS.registerItem("skill_rune", SkillRune::new, new Item.Properties().rarity(Rarity.EPIC).fireResistant());

   /** Lets a hunter leave a job for another: the new one's trial opens, the old one stays until it is passed ({@link Jobs#changing}). */
   public static final DeferredItem<Item> JOB_CHANGE_RUNE = ITEMS.registerItem("job_change_rune", JobChangeRune::new,
      new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(16));

   /** The daily quest's prize. Using it opens it. */
   public static final DeferredItem<Item> REWARD_BOX = ITEMS.registerItem("reward_box", RewardBox::new, new Item.Properties().rarity(Rarity.RARE));

   /** Dropped now and then by a raid boss or a Spire guardian. Using it teaches the boss skill written in it (docs/SKILLS.md). */
   public static final DeferredItem<Item> SKILL_SCROLL = ITEMS.registerItem("skill_scroll", SkillScroll::new,
      new Item.Properties().rarity(Rarity.EPIC).fireResistant().stacksTo(1));

   /** Found in structure chests ({@link SystemLoot}). Drinking one restores part of the hunter's mana. */
   public static final DeferredItem<Item> MANA_VIAL_MINOR = ITEMS.registerItem("mana_vial_minor", p -> new ManaVial(p, 0.30F),
      new Item.Properties().rarity(Rarity.UNCOMMON).stacksTo(16));
   public static final DeferredItem<Item> MANA_VIAL_GREATER = ITEMS.registerItem("mana_vial_greater", p -> new ManaVial(p, 0.60F),
      new Item.Properties().rarity(Rarity.RARE).stacksTo(16));
   public static final DeferredItem<Item> MANA_VIAL_SUPREME = ITEMS.registerItem("mana_vial_supreme", p -> new ManaVial(p, 1.00F),
      new Item.Properties().rarity(Rarity.EPIC).stacksTo(16));

   private ModItems() {
   }

   static void creativeTab(BuildCreativeModeTabContentsEvent event) {
      if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
         ITEMS.getEntries().forEach(item -> {
            if (item.get() == SKILL_SCROLL.get()) {
               // one scroll for each boss skill; a blank one teaches nothing
               for (Skills.Skill skill : Skills.Skill.values()) {
                  if (skill.source == Skills.Source.BOSS) {
                     event.accept(SkillScroll.of(skill));
                  }
               }
            } else {
               event.accept(item.get());
            }
         });
      }
   }

   @SubscribeEvent
   public static void onDrops(LivingDropsEvent event) {
      // a Lord of the ash leaves a chest, with its rune in it (AshSpoils)
      if (event.getSource().getEntity() instanceof ServerPlayer && !(event.getEntity() instanceof AshLord) && Events.category(event.getEntity()) == Events.Category.BOSS) {
         var dead = event.getEntity();
         event.getDrops().add(new ItemEntity(dead.level(), dead.getX(), dead.getY() + 0.5, dead.getZ(), new ItemStack(SKILL_RUNE.get())));
      }
   }

   public static class RewardBox extends Item {
      public RewardBox(Properties properties) {
         super(properties);
      }

      @Override
      public void appendHoverText(ItemStack stack, Item.TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
         lines.add(net.minecraft.network.chat.Component.translatable("item.solo_leveling.reward_box.desc").withStyle(net.minecraft.ChatFormatting.GRAY));
      }

      /** Opens with a right click. What is in it follows the hunter's level at that moment ({@link BoxLoot}). */
      @Override
      public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
         if (player instanceof ServerPlayer server) {
            player.getItemInHand(hand).consume(1, player);
            java.util.List<ItemStack> loot = BoxLoot.roll(server.serverLevel(), player.getRandom(), Sys.data(server).level, player);
            // said before the stacks go into the bag, which empties them
            Sys.overlay(player, net.minecraft.network.chat.ComponentUtils.formatList(loot, stack ->
               net.minecraft.network.chat.Component.literal(stack.getCount() > 1 ? stack.getCount() + " " : "").append(stack.getHoverName())).copy().withColor(0xFFD866));
            for (ItemStack stack : loot) {
               player.getInventory().placeItemBackInInventory(stack);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.4F);
         }
         // what is in the hand NOW: after the last box a find may already lie there, and the game empties the hand of whoever returns an empty stack
         return net.minecraft.world.InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
      }
   }

   public static class SkillRune extends Item {
      public SkillRune(Properties properties) {
         super(properties);
      }

      @Override
      public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
         ItemStack held = player.getItemInHand(hand);
         if (player instanceof ServerPlayer server) {
            PlayerData data = Sys.data(server);
            data.add("runes", 1);
            player.getItemInHand(hand).consume(1, player);
            server.syncData(SoloLeveling.DATA);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
            PacketDistributor.sendToPlayer(server, new Net.SystemMessage(Net.SystemMessage.RUNE, Skills.runes(data), 0));
         }
         return net.minecraft.world.InteractionResultHolder.sidedSuccess(held, level.isClientSide());
      }
   }

   /** Held for a moment before it is absorbed, so that no stray click spends it. */
   public static class JobChangeRune extends Item {
      public JobChangeRune(Properties properties) {
         super(properties);
      }

      @Override
      public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
         PlayerData data = Sys.data(player);
         boolean none = Jobs.of(data) == Jobs.Job.NONE;
         if (none || Jobs.changing(data)) {
            if (player instanceof ServerPlayer server) {
               Sys.overlay(server, net.minecraft.network.chat.Component.translatable(none ? "item.solo_leveling.job_change_rune.none" : "item.solo_leveling.job_change_rune.already"));
            }
            return net.minecraft.world.InteractionResultHolder.fail(player.getItemInHand(hand));
         }
         return net.minecraft.world.item.ItemUtils.startUsingInstantly(level, player, hand);
      }

      @Override
      public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity) {
         if (entity instanceof ServerPlayer server && Jobs.absorbChange(server)) {
            stack.consume(1, server);
            level.playSound(null, server.getX(), server.getY(), server.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 0.7F);
            level.playSound(null, server.getX(), server.getY(), server.getZ(), SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.PLAYERS, 1.0F, 0.6F);
            Fx.ring(server.serverLevel(), server.getX(), server.getY() + 1.0, server.getZ(), 0xFFFFD866);
            Fx.glyphs(server.serverLevel(), server.getX(), server.getY() + 1.0, server.getZ(), 14, 0.6, 0.05, 0xFFB48CFF);
         }
         return stack;
      }

      @Override
      public net.minecraft.world.item.UseAnim getUseAnimation(ItemStack stack) {
         return net.minecraft.world.item.UseAnim.BOW;
      }

      @Override
      public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
         return 32;
      }

      @Override
      public void appendHoverText(ItemStack stack, Item.TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
         lines.add(net.minecraft.network.chat.Component.translatable("item.solo_leveling.job_change_rune.desc").withStyle(net.minecraft.ChatFormatting.GRAY));
         lines.add(net.minecraft.network.chat.Component.translatable("item.solo_leveling.job_change_rune.desc.keep").withStyle(net.minecraft.ChatFormatting.GRAY));
      }
   }

   /** A boss skill written down. The skill is kept in the stack's custom data as {@code skill: <id>}. */
   public static class SkillScroll extends Item {
      public SkillScroll(Properties properties) {
         super(properties);
      }

      public static ItemStack of(Skills.Skill skill) {
         ItemStack stack = new ItemStack(SKILL_SCROLL.get());
         net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
         tag.putString("skill", skill.id());
         stack.set(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(tag));
         return stack;
      }

      /** The boss skill in the scroll, or null for a blank one. */
      public static Skills.Skill skill(ItemStack stack) {
         net.minecraft.world.item.component.CustomData data = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
         if (data == null) {
            return null;
         }
         String id = data.copyTag().getString("skill");
         for (Skills.Skill skill : Skills.Skill.values()) {
            if (skill.source == Skills.Source.BOSS && skill.id().equals(id)) {
               return skill;
            }
         }
         return null;
      }

      @Override
      public net.minecraft.network.chat.Component getName(ItemStack stack) {
         Skills.Skill skill = skill(stack);
         return skill == null ? super.getName(stack)
            : net.minecraft.network.chat.Component.translatable("item.solo_leveling.skill_scroll.of", net.minecraft.network.chat.Component.translatable(skill.key()));
      }

      @Override
      public void appendHoverText(ItemStack stack, Item.TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
         Skills.Skill skill = skill(stack);
         if (skill != null) {
            lines.add(net.minecraft.network.chat.Component.translatable(skill.key() + ".desc").withColor(skill.color & 0xFFFFFF));
            lines.add(net.minecraft.network.chat.Component.translatable("item.solo_leveling.skill_scroll.use").withStyle(net.minecraft.ChatFormatting.GRAY));
         }
      }

      @Override
      public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
         ItemStack held = player.getItemInHand(hand);
         Skills.Skill skill = skill(held);
         if (skill == null) {
            return net.minecraft.world.InteractionResultHolder.pass(held);
         }
         if (player instanceof ServerPlayer server) {
            if (Skills.learn(server, skill)) {
               held.consume(1, player);
               level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 0.8F);
               level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 0.9F);
            } else {
               Sys.overlay(server, net.minecraft.network.chat.Component.translatable("item.solo_leveling.skill_scroll.known", net.minecraft.network.chat.Component.translatable(skill.key())));
               return net.minecraft.world.InteractionResultHolder.fail(held);
            }
         }
         return net.minecraft.world.InteractionResultHolder.sidedSuccess(held, level.isClientSide());
      }
   }

   /** A Mana Vial: drunk like a potion, it gives back {@code share} of the hunter's greatest mana. Not drunk at full mana. */
   public static class ManaVial extends Item {
      final float share;

      public ManaVial(Properties properties, float share) {
         super(properties);
         this.share = share;
      }

      @Override
      public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
         PlayerData data = Sys.data(player);
         if (data.mana >= Sys.maxMana(data) - 0.5F) {
            if (player instanceof ServerPlayer server) {
               Sys.overlay(server, net.minecraft.network.chat.Component.translatable("item.solo_leveling.mana_vial.full"));
            }
            return net.minecraft.world.InteractionResultHolder.fail(player.getItemInHand(hand));
         }
         return net.minecraft.world.item.ItemUtils.startUsingInstantly(level, player, hand);
      }

      @Override
      public ItemStack finishUsingItem(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity entity) {
         if (entity instanceof ServerPlayer server) {
            PlayerData data = Sys.data(server);
            float max = Sys.maxMana(data);
            data.mana = Math.min(max, data.mana + max * this.share);
            server.syncData(SoloLeveling.DATA);
            level.playSound(null, server.getX(), server.getY(), server.getZ(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.3F);
            stack.consume(1, server);
         }
         return stack;
      }

      @Override
      public net.minecraft.world.item.UseAnim getUseAnimation(ItemStack stack) {
         return net.minecraft.world.item.UseAnim.DRINK;
      }

      @Override
      public int getUseDuration(ItemStack stack, net.minecraft.world.entity.LivingEntity entity) {
         return 24;
      }

      @Override
      public void appendHoverText(ItemStack stack, Item.TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
         lines.add(net.minecraft.network.chat.Component.translatable("item.solo_leveling.mana_vial.desc", Math.round(this.share * 100.0F)).withColor(0x6FD8F5));
      }
   }
}
