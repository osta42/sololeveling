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
   public static final DeferredItem<Item> SKILL_RUNE = ITEMS.registerItem("skill_rune", SkillRune::new, p -> p.rarity(Rarity.EPIC).fireResistant());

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

   public static class SkillRune extends Item {
      public SkillRune(Properties properties) {
         super(properties);
      }

      @Override
      public InteractionResult use(Level level, Player player, InteractionHand hand) {
         if (player instanceof ServerPlayer server) {
            PlayerData data = Sys.data(server);
            data.add("runes", 1);
            player.getItemInHand(hand).consume(1, player);
            server.syncData(SoloLeveling.DATA);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.2F);
            PacketDistributor.sendToPlayer(server, new Net.SystemMessage(Net.SystemMessage.RUNE, Skills.runes(data), 0));
         }
         return InteractionResult.SUCCESS;
      }
   }
}
