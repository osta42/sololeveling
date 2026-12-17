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

   /** The daily quest's prize. Using it opens it. */
   public static final DeferredItem<Item> REWARD_BOX = ITEMS.registerItem("reward_box", RewardBox::new, new Item.Properties().rarity(Rarity.RARE));

   private ModItems() {
   }

   static void creativeTab(BuildCreativeModeTabContentsEvent event) {
      if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
         ITEMS.getEntries().forEach(item -> event.accept(item.get()));
      }
   }

   @SubscribeEvent
   public static void onDrops(LivingDropsEvent event) {
      if (event.getSource().getEntity() instanceof ServerPlayer && Events.category(event.getEntity()) == Events.Category.BOSS && !Shades.isShade(event.getEntity())) {
         var dead = event.getEntity();
         event.getDrops().add(new ItemEntity(dead.level(), dead.getX(), dead.getY() + 0.5, dead.getZ(), new ItemStack(SKILL_RUNE.get())));
      }
   }

   public static class RewardBox extends Item {
      public RewardBox(Properties properties) {
         super(properties);
      }

      /** What a box holds: always something useful, sometimes a Skill Rune. Better boxes at higher levels. */
      static java.util.List<ItemStack> roll(net.minecraft.util.RandomSource random, int level) {
         java.util.List<ItemStack> loot = new java.util.ArrayList<>();
         switch (random.nextInt(5)) {
            case 0 -> loot.add(new ItemStack(net.minecraft.world.item.Items.IRON_INGOT, 8 + random.nextInt(9)));
            case 1 -> loot.add(new ItemStack(net.minecraft.world.item.Items.GOLD_INGOT, 6 + random.nextInt(7)));
            case 2 -> loot.add(new ItemStack(net.minecraft.world.item.Items.EMERALD, 4 + random.nextInt(5)));
            case 3 -> loot.add(new ItemStack(net.minecraft.world.item.Items.DIAMOND, 1 + random.nextInt(3)));
            default -> loot.add(new ItemStack(net.minecraft.world.item.Items.EXPERIENCE_BOTTLE, 6 + random.nextInt(7)));
         }
         loot.add(new ItemStack(net.minecraft.world.item.Items.GOLDEN_CARROT, 4 + random.nextInt(5)));
         if (level >= 40 && random.nextFloat() < 0.15F) {
            loot.add(new ItemStack(net.minecraft.world.item.Items.NETHERITE_SCRAP));
         }
         if (random.nextFloat() < 0.08F) {
            loot.add(new ItemStack(SKILL_RUNE.get()));
         }
         return loot;
      }

      @Override
      public net.minecraft.world.InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
         ItemStack held = player.getItemInHand(hand);
         if (player instanceof ServerPlayer server) {
            player.getItemInHand(hand).consume(1, player);
            for (ItemStack stack : roll(player.getRandom(), Sys.data(server).level)) {
               player.getInventory().placeItemBackInInventory(stack);
            }
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.6F, 1.4F);
         }
         return net.minecraft.world.InteractionResultHolder.sidedSuccess(held, level.isClientSide());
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
}
