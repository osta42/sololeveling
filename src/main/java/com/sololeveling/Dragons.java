package com.sololeveling;

import com.mojang.serialization.Codec;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Tamed Saint's Dragons grow with their owner (owner, 2026-12-29: "how can we stop the dragons from getting outscaled as our
 * pets"): damage, health and what food heals. Wild ones stay as they were. docs/DRAGONS.md has the numbers.
 */
public final class Dragons {
   /** The share of a same-level creature's growth that a dragon's damage keeps up with. */
   public static final double DAMAGE_SHARE = 0.5;
   /** The share of the added damage that lands on a boss. */
   public static final double BOSS_SHARE = 0.5;
   /** How often a dragon looks at its owner's level, in ticks. */
   private static final int EVERY = 40;
   private static final ResourceLocation HEALTH = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "dragon_owner_level");

   /** The owner's level when the dragon last saw them, 0 for none. Saved: it holds while the owner is away. */
   public static final DeferredHolder<AttachmentType<?>, AttachmentType<Integer>> OWNER_LEVEL = SoloLeveling.ATTACHMENTS.register("dragon_owner_level",
      () -> AttachmentType.builder(() -> 0).serialize(Codec.INT).build());

   /** Dragons offered food since their last tick, and their health before it. */
   private static final Map<TamableAnimal, Float> FED = new WeakHashMap<>();
   /** The dragon behind a blow whose damage source names nobody (the Dragon*Mixin classes). Server thread only. */
   private static LivingEntity striking;

   private Dragons() {
   }

   static void init() {
      // loads the class so the attachment registers
   }

   /** What a tamed dragon's damage is multiplied by at its owner's level; never below 1. */
   public static double damage(int level) {
      if (level <= 0) {
         return 1.0;
      }
      return Math.max(1.0, Mobs.healthFactor(level, false) / Mobs.TOUGHER / (1.0 - Mobs.defence(level)) * DAMAGE_SHARE);
   }

   public static double bossDamage(int level) {
      return 1.0 + (damage(level) - 1.0) * BOSS_SHARE;
   }

   /** What a tamed dragon's own health is multiplied by: as much as creatures' damage grows. */
   public static double health(int level) {
      return level <= 0 ? 1.0 : 1.0 + Mobs.monsterDamage(level);
   }

   static TamableAnimal tamed(Entity entity) {
      return entity instanceof TamableAnimal pet && pet.isTame() && Mobs.spared(pet) ? pet : null;
   }

   /** What a creature's own level (dragons get one from the land they appear in) multiplies this attribute by. */
   private static double own(LivingEntity dragon, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute) {
      AttributeInstance instance = dragon.getAttribute(attribute);
      AttributeModifier modifier = instance == null ? null : instance.getModifier(Mobs.MODIFIER);
      return modifier == null ? 1.0 : 1.0 + modifier.amount();
   }

   /** How many times its plain health this dragon has through levels, its own or its owner's: food heals this much more. */
   public static double grown(LivingEntity dragon) {
      TamableAnimal pet = tamed(dragon);
      return pet == null ? 1.0 : Math.max(own(pet, Attributes.MAX_HEALTH), health(pet.getData(OWNER_LEVEL)));
   }

   /** Fits a tamed dragon to its owner's level. A dragon from high-level land keeps the health it came with if that is more. */
   static void fit(TamableAnimal dragon, int level) {
      dragon.setData(OWNER_LEVEL, level);
      AttributeInstance health = dragon.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         double amount = Math.max(0.0, health(level) / own(dragon, Attributes.MAX_HEALTH) - 1.0);
         AttributeModifier now = health.getModifier(HEALTH);
         if (Math.abs((now == null ? 0.0 : now.amount()) - amount) > 1.0E-6) {
            float share = dragon.getHealth() / dragon.getMaxHealth();
            health.removeModifier(HEALTH);
            if (amount > 0.0) {
               health.addPermanentModifier(new AttributeModifier(HEALTH, amount, Operation.ADD_MULTIPLIED_TOTAL));
            }
            if (dragon.isAlive()) {
               dragon.setHealth(Math.max(1.0F, share * dragon.getMaxHealth()));
            }
         }
      }
      // the Varasuchus reads this attribute for some of its attacks: its own level and its owner's would both count
      AttributeInstance attack = dragon.getAttribute(Attributes.ATTACK_DAMAGE);
      if (attack != null && damage(level) >= own(dragon, Attributes.ATTACK_DAMAGE)) {
         attack.removeModifier(Mobs.MODIFIER);
      }
   }

   @SubscribeEvent
   public static void onTick(EntityTickEvent.Pre event) {
      if (!(event.getEntity() instanceof TamableAnimal pet) || pet.level().isClientSide()) {
         return;
      }
      Float before = FED.isEmpty() ? null : FED.remove(pet);
      if (before != null && pet.isAlive() && pet.getHealth() > before) {
         pet.heal((float)((pet.getHealth() - before) * (grown(pet) - 1.0)));
      }
      if ((pet.tickCount + pet.getId()) % EVERY == 0 && tamed(pet) != null && pet.getOwner() instanceof ServerPlayer owner) {
         fit(pet, Sys.data(owner).level);
      }
   }

   private static void offered(Entity target, ItemStack held) {
      TamableAnimal dragon = tamed(target instanceof PartEntity<?> part ? part.getParent() : target);
      if (dragon != null && !dragon.level().isClientSide() && dragon.isFood(held)) {
         FED.putIfAbsent(dragon, dragon.getHealth());
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onInteract(PlayerInteractEvent.EntityInteract event) {
      offered(event.getTarget(), event.getItemStack());
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onInteractAt(PlayerInteractEvent.EntityInteractSpecific event) {
      offered(event.getTarget(), event.getItemStack());
   }

   /** Called by the mixins before a dragon's blows that name no attacker, and {@link #struck} after them. */
   public static void striking(LivingEntity dragon) {
      if (!dragon.level().isClientSide()) {
         striking = dragon;
      }
   }

   /** The dragon whose nameless blow is landing now, or null. */
   static LivingEntity striker(net.minecraft.world.level.Level level) {
      return level.isClientSide() ? null : striking;
   }

   public static void struck(LivingEntity dragon) {
      if (!dragon.level().isClientSide()) {
         striking = null;
      }
   }

   /** Players, tamed animals and the dragon itself (Cindervane's crash) take what they always took. */
   @SubscribeEvent
   public static void onBlow(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      Entity source = event.getSource().getEntity();
      TamableAnimal dragon = tamed(source == null ? striking : source);
      if (dragon == null || victim == dragon || victim instanceof Player || victim instanceof TamableAnimal pet && pet.isTame()) {
         return;
      }
      int level = dragon.getData(OWNER_LEVEL);
      event.setAmount((float)(event.getAmount() * (Events.category(victim) == Events.Category.BOSS ? bossDamage(level) : damage(level))));
   }
}
