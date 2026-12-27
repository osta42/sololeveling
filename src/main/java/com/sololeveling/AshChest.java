package com.sololeveling;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The chest where a Lord of the ash fell. It looks like the game's own but is no block, so nothing of the land is changed
 * and nobody can break or empty it: each hunter who earned it has a roll of their own, made when they first open it. It is
 * saved with the land, and gone once all have emptied theirs, or when the Lord is back.
 */
public class AshChest extends Entity {
   private static final int SLOTS = 27;
   private String lord = "";
   private long until;
   private final List<UUID> hunters = new ArrayList<>();
   private final Map<UUID, SimpleContainer> rolls = new HashMap<>();

   public AshChest(EntityType<? extends AshChest> type, Level level) {
      super(type, level);
   }

   /** Six days of the game, as long as the Lord stays away. */
   static final long STAYS = 144000L;

   static AshChest leave(ServerLevel level, AshLord lord, Set<UUID> hunters) {
      AshChest chest = Deep.ASH_CHEST.get().create(level);
      chest.lord = lord.plan().code();
      chest.until = level.getGameTime() + STAYS;
      chest.hunters.addAll(hunters);
      // on the ground under it, also if it fell in the air
      double y = lord.getY();
      int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, lord.getBlockX(), lord.getBlockZ());
      chest.moveTo(lord.getX(), Math.abs(y - top) < 12.0 ? top : y, lord.getZ(), Math.round(lord.getYRot() / 90.0F) * 90.0F, 0.0F);
      level.addFreshEntity(chest);
      return chest;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
   }

   /** This hunter's own, or null if they have none here. */
   SimpleContainer own(ServerPlayer player) {
      AshPlan plan = AshPlan.of(this.lord);
      if (plan == null || !this.hunters.contains(player.getUUID())) {
         return null;
      }
      return this.rolls.computeIfAbsent(player.getUUID(), id -> {
         String key = "ash.won." + plan.row.name();
         boolean first = Sys.data(player).num(key) == 0;
         Sys.data(player).add(key, 1);
         player.syncData(SoloLeveling.DATA);
         return fill(AshSpoils.roll(plan, first, this.random, player), new java.util.Random(this.random.nextLong()));
      });
   }

   private static SimpleContainer fill(List<ItemStack> items, java.util.Random random) {
      SimpleContainer chest = new SimpleContainer(SLOTS);
      List<Integer> slots = new ArrayList<>();
      for (int i = 0; i < SLOTS; i++) {
         slots.add(i);
      }
      Collections.shuffle(slots, random);
      for (int i = 0; i < items.size() && i < SLOTS; i++) {
         chest.setItem(slots.get(i), items.get(i));
      }
      return chest;
   }

   @Override
   public InteractionResult interact(Player player, InteractionHand hand) {
      if (player.isSpectator() || hand != InteractionHand.MAIN_HAND) {
         return InteractionResult.PASS;
      }
      if (player instanceof ServerPlayer hunter) {
         SimpleContainer mine = this.own(hunter);
         if (mine == null) {
            Sys.overlay(hunter, Component.translatable("ash.solo_leveling.not_yours").withColor(0xFF5555));
         } else {
            this.level().playSound(null, this.blockPosition(), SoundEvents.CHEST_OPEN, SoundSource.BLOCKS, 0.7F, 0.9F);
            hunter.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.threeRows(id, inventory, mine),
               Component.translatable("ash.solo_leveling.chest", this.shortName())));
         }
      }
      return InteractionResult.sidedSuccess(this.level().isClientSide);
   }

   /** The Lord's name without the byname after the comma: with it the title runs out of the chest's window. */
   private String shortName() {
      return Component.translatable("entity.solo_leveling." + this.lord + "_lord").getString().split(",")[0];
   }

   @Override
   public void tick() {
      super.tick();
      if (!(this.level() instanceof ServerLevel level) || this.tickCount % 10 != 0) {
         return;
      }
      level.sendParticles(ParticleTypes.WAX_ON, this.getX(), this.getY() + 0.9, this.getZ(), 1, 0.3, 0.2, 0.3, 0.0);
      boolean empty = this.rolls.size() == this.hunters.size() && this.rolls.values().stream().allMatch(SimpleContainer::isEmpty);
      if (this.until < level.getGameTime() || empty && level.players().stream().noneMatch(p -> p.containerMenu instanceof ChestMenu menu && this.rolls.containsValue(menu.getContainer()))) {
         level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 0.4, this.getZ(), 14, 0.3, 0.3, 0.3, 0.02);
         this.discard();
      }
   }

   @Override
   public boolean isPickable() {
      return !this.isRemoved();
   }

   @Override
   public boolean canBeCollidedWith() {
      return true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   @Override
   public boolean isPushedByFluid() {
      return false;
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putString("lord", this.lord);
      tag.putLong("until", this.until);
      ListTag all = new ListTag();
      for (UUID id : this.hunters) {
         CompoundTag one = new CompoundTag();
         one.putUUID("id", id);
         SimpleContainer roll = this.rolls.get(id);
         if (roll != null) {
            NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
            for (int i = 0; i < SLOTS; i++) {
               items.set(i, roll.getItem(i));
            }
            CompoundTag held = new CompoundTag();
            ContainerHelper.saveAllItems(held, items, this.registryAccess());
            one.put("roll", held);
         }
         all.add(one);
      }
      tag.put("hunters", all);
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      this.lord = tag.getString("lord");
      this.until = tag.getLong("until");
      this.hunters.clear();
      this.rolls.clear();
      for (Tag each : tag.getList("hunters", Tag.TAG_COMPOUND)) {
         CompoundTag one = (CompoundTag)each;
         UUID id = one.getUUID("id");
         this.hunters.add(id);
         if (one.contains("roll")) {
            NonNullList<ItemStack> items = NonNullList.withSize(SLOTS, ItemStack.EMPTY);
            ContainerHelper.loadAllItems(one.getCompound("roll"), items, this.registryAccess());
            SimpleContainer roll = new SimpleContainer(SLOTS);
            for (int i = 0; i < SLOTS; i++) {
               roll.setItem(i, items.get(i));
            }
            this.rolls.put(id, roll);
         }
      }
   }
}
