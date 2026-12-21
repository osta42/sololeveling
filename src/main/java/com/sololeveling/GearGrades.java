package com.sololeveling;

import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Graded Silent Gear (owner's quiz, 2026-12-21; docs/GEAR.md). Silent Gear Expansion puts System bonuses on graded
 * materials, and gear made from them carries their sum. This reads them from the gear a hunter holds and wears
 * (through {@code com.sgexpansion.api.GearGrade}, by reflection, so neither mod needs the other) and applies them:
 * <ul>
 *   <li>strength, vitality, agility, intelligence, perception: extra stat ranks, through the stat's own bonuses;</li>
 *   <li>crit_chance: that chance in percent for a hit to deal 1.5x;</li>
 *   <li>posture_damage, mana_regen: percent more posture built and mana regained;</li>
 *   <li>lifesteal: percent of damage dealt healed back;</li>
 *   <li>bane:&lt;family&gt;: percent more damage against that monster family.</li>
 * </ul>
 * There is no rank gate (owner: high-tier gear works the same at every level).
 */
public final class GearGrades {
   private GearGrades() {
   }

   public static final float CRIT_MULTIPLIER = 1.5F;
   private static final EquipmentSlot[] SLOTS = {EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST,
      EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private static final Map<UUID, Map<String, Double>> TOTALS = new HashMap<>();

   private static boolean looked;
   private static Method bonuses;
   private static Method isMaterial;

   private static boolean api() {
      if (!looked) {
         looked = true;
         try {
            Class<?> api = Class.forName("com.sgexpansion.api.GearGrade");
            bonuses = api.getMethod("bonuses", ItemStack.class);
            isMaterial = api.getMethod("isMaterial", ItemStack.class);
         } catch (ReflectiveOperationException | LinkageError e) {
            bonuses = null;
         }
      }
      return bonuses != null;
   }

   /** The System bonuses of one gear item (materials in hand don't count); empty without the expansion. */
   @SuppressWarnings("unchecked")
   public static Map<String, Double> of(ItemStack stack) {
      if (stack.isEmpty() || !api()) {
         return Map.of();
      }
      try {
         if ((Boolean)isMaterial.invoke(null, stack)) {
            return Map.of();
         }
         return (Map<String, Double>)bonuses.invoke(null, stack);
      } catch (ReflectiveOperationException | RuntimeException e) {
         return Map.of();
      }
   }

   /** The sum over the hunter's hands and armour, as it was at the last refresh. */
   public static Map<String, Double> totals(Player player) {
      return TOTALS.getOrDefault(player.getUUID(), Map.of());
   }

   public static double value(Player player, String key) {
      return totals(player).getOrDefault(key, 0.0);
   }

   /** Reads the hunter's gear again and rewrites the stat modifiers if the sum changed. */
   public static void refresh(Player player) {
      Map<String, Double> sum = new HashMap<>();
      for (EquipmentSlot slot : SLOTS) {
         of(player.getItemBySlot(slot)).forEach((k, v) -> sum.merge(k, v, Double::sum));
      }
      Map<String, Double> was = TOTALS.put(player.getUUID(), sum);
      if (!sum.equals(was == null ? Map.of() : was)) {
         applyStats(player, sum);
      }
   }

   /** For the self-test (no Silent Gear in the dev run): sets a hunter's gear bonuses directly. */
   static void setForTest(Player player, Map<String, Double> sum) {
      TOTALS.put(player.getUUID(), sum);
      applyStats(player, sum);
   }

   /** Extra stat ranks from gear go through each stat's own attribute bonuses, under their own modifier ids. */
   static void applyStats(Player player, Map<String, Double> sum) {
      for (Stat stat : Stat.values()) {
         double ranks = sum.getOrDefault(stat.name().toLowerCase(java.util.Locale.ROOT), 0.0);
         for (Stat.Bonus bonus : stat.bonuses) {
            ResourceLocation attributeId = ResourceLocation.parse(bonus.attribute());
            AttributeInstance instance = BuiltInRegistries.ATTRIBUTE.getHolder(attributeId).map(player::getAttribute).orElse(null);
            if (instance == null) {
               continue;
            }
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gear_grade/" + attributeId.getNamespace() + "/" + attributeId.getPath());
            if (ranks > 0.0) {
               instance.addOrReplacePermanentModifier(new AttributeModifier(id, ranks * bonus.perRank(), bonus.operation()));
            } else {
               instance.removeModifier(id);
            }
         }
      }
      if (player.getHealth() > player.getMaxHealth()) {
         player.setHealth(player.getMaxHealth());
      }
   }

   /** Posture a hunter's hits build: 1 + posture_damage%. */
   public static float postureFactor(Player player) {
      return 1.0F + (float)value(player, "posture_damage") / 100.0F;
   }

   /** Mana regained: 1 + mana_regen%. */
   public static float manaFactor(Player player) {
      return 1.0F + (float)value(player, "mana_regen") / 100.0F;
   }

   /** Damage a hunter's hit does to this creature from Bane alone: 1 + bane% for its family. */
   public static float baneFactor(Player player, LivingEntity target) {
      Families.Family family = Families.of(target);
      return family == null ? 1.0F : 1.0F + (float)value(player, "bane:" + family.id()) / 100.0F;
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 5) {
         refresh(player);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      TOTALS.remove(event.getEntity().getUUID());
   }

   /** Bane and the gear's crit chance, on a hunter's hit. */
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onHit(LivingIncomingDamageEvent event) {
      if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getEntity() == player || totals(player).isEmpty()) {
         return;
      }
      float amount = event.getAmount() * baneFactor(player, event.getEntity());
      double crit = value(player, "crit_chance");
      if (crit > 0.0 && player.getRandom().nextDouble() * 100.0 < crit) {
         amount *= CRIT_MULTIPLIER;
         LivingEntity target = event.getEntity();
         ((ServerLevel)player.level()).sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(0.6), target.getZ(), 12, 0.3, 0.3, 0.3, 0.3);
      }
      event.setAmount(amount);
   }

   /** Lifesteal: part of the damage dealt comes back as health. */
   @SubscribeEvent
   public static void onDealt(LivingDamageEvent.Post event) {
      if (event.getSource().getEntity() instanceof ServerPlayer player && event.getEntity() != player && event.getNewDamage() > 0.0F) {
         double steal = value(player, "lifesteal");
         if (steal > 0.0 && player.isAlive()) {
            player.heal(event.getNewDamage() * (float)steal / 100.0F);
         }
      }
   }
}
