package com.sololeveling;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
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
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

   // ---------------------------------------------------------------- where grades come from (quiz round 2)

   /**
    * Materials that fit each rank, E to S, lowest first. Ids that are missing or not Silent Gear materials in the pack
    * are skipped when picking. Low ranks give everyday metals, high ranks the expansion's endgame materials.
    */
   static final String[][] MATERIALS = {
      {"minecraft:iron_ingot", "minecraft:copper_ingot", "minecraft:gold_ingot", "minecraft:flint"},
      {"silentgear:crimson_iron_ingot", "minecraft:diamond", "minecraft:emerald", "sgexpansion:fulgurite"},
      {"silentgear:azure_silver_ingot", "silentgear:blaze_gold_ingot", "sgexpansion:stormite_crystal", "sgexpansion:infernite_ingot", "sgexpansion:prismatic_coral"},
      {"silentgear:crimson_steel_ingot", "silentgear:azure_electrum_ingot", "sgexpansion:echo_steel_ingot", "sgexpansion:abyssium_ingot", "sgexpansion:cinderglass", "minecraft:netherite_ingot"},
      {"silentgear:tyrian_steel_ingot", "sgexpansion:tempest_steel_ingot", "sgexpansion:starmetal_ingot", "sgexpansion:frostbound_iron_ingot", "sgexpansion:abyssal_pearl"},
      {"sgexpansion:skyforged_alloy_ingot", "sgexpansion:null_matter_ingot", "sgexpansion:emberheart_alloy_ingot", "sgexpansion:equilibrium_alloy_ingot", "sgexpansion:leviathan_scale"}};

   /** Chance a drop is the boss's own rank (the ceiling); else one below (55% of the rest) or two below. */
   public static final float AT_RANK = 0.20F;

   /** The grade a drop from a boss of this rank gets: the rank is the ceiling (owner, 2026-12-21). */
   public static Rank gradeFor(Rank rank, RandomSource random) {
      float r = random.nextFloat();
      int steps = r < AT_RANK ? 0 : r < AT_RANK + (1.0F - AT_RANK) * 0.55F ? 1 : 2;
      return Rank.values()[Math.max(0, rank.ordinal() - steps)];
   }

   /** How many graded materials a boss of this rank drops: 1, 2 from rank B, 3 at S. */
   public static int countFor(Rank rank) {
      return 1 + (rank.ordinal() >= Rank.B.ordinal() ? 1 : 0) + (rank == Rank.S ? 1 : 0);
   }

   /** A material item that fits the rank and is a Silent Gear material here; null without Silent Gear. */
   static Item materialFor(Rank rank, RandomSource random) {
      if (!api()) {
         return null;
      }
      for (int r = rank.ordinal(); r >= 0; r--) {
         List<Item> fits = new ArrayList<>();
         for (String id : MATERIALS[r]) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
            if (item != Items.AIR && isMaterial(new ItemStack(item))) {
               fits.add(item);
            }
         }
         if (!fits.isEmpty()) {
            return fits.get(random.nextInt(fits.size()));
         }
      }
      return null;
   }

   private static boolean isMaterial(ItemStack stack) {
      try {
         return (Boolean)isMaterial.invoke(null, stack);
      } catch (ReflectiveOperationException | RuntimeException e) {
         return false;
      }
   }

   /** A graded material of the given grade, the material fitting {@code materialRank}; empty without Silent Gear. */
   public static ItemStack graded(Rank materialRank, Rank grade, RandomSource random) {
      Item item = materialFor(materialRank, random);
      if (item == null) {
         return ItemStack.EMPTY;
      }
      try {
         if (roll == null) {
            roll = Class.forName("com.sgexpansion.api.GearGrade").getMethod("roll", ItemStack.class, String.class, RandomSource.class);
         }
         return (ItemStack)roll.invoke(null, new ItemStack(item), grade.name(), random);
      } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
         return ItemStack.EMPTY;
      }
   }

   private static Method roll;

   /** A boss of this rank was beaten: the hunter gets its graded materials, each with a System box. */
   public static void bossDrop(ServerPlayer player, Rank rank) {
      for (int n = countFor(rank); n > 0; n--) {
         ItemStack stack = graded(rank, gradeFor(rank, player.getRandom()), player.getRandom());
         if (stack.isEmpty()) {
            return;
         }
         give(player, stack);
      }
   }

   /** Puts a graded material in the hunter's bag (or at their feet) and tells them in a System box. */
   public static void give(ServerPlayer player, ItemStack stack) {
      Sys.data(player).add("grade.got", 1);
      String letter = letter(stack);
      int grade = letter == null ? 0 : Rank.valueOf(letter).ordinal();
      Sys.data(player).num("grade.best", Math.max(Sys.data(player).num("grade.best"), grade));
      int itemId = BuiltInRegistries.ITEM.getId(stack.getItem());
      if (!player.getInventory().add(stack.copy())) {
         player.drop(stack.copy(), false);
      }
      net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.GRADED_DROP, grade, itemId));
   }

   private static String letter(ItemStack stack) {
      try {
         return (String)Class.forName("com.sgexpansion.api.GearGrade").getMethod("letter", ItemStack.class).invoke(null, stack);
      } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
         return null;
      }
   }

   /** The rank a Spire guardian counts as: floor 10 A, floor 20 S. */
   public static Rank spireRank(int floor) {
      return floor >= 20 ? Rank.S : floor >= 10 ? Rank.A : Rank.B;
   }

   /** Chests: a third of System loot finds hold a graded material, the ceiling rising with land level to C. */
   public static final float CHEST_SHARE = 1.0F / 3.0F;

   public static Rank chestCeiling(int landLevel) {
      return landLevel >= 60 ? Rank.C : landLevel >= 30 ? Rank.D : Rank.E;
   }

   public static ItemStack chestFind(RandomSource random, int landLevel) {
      if (random.nextFloat() >= CHEST_SHARE) {
         return ItemStack.EMPTY;
      }
      Rank ceiling = chestCeiling(landLevel);
      return graded(ceiling, gradeFor(ceiling, random), random);
   }

   /** Whether this stack is a Silent Gear material that can carry a grade (false without the expansion). */
   public static boolean isGradeable(ItemStack stack) {
      return !stack.isEmpty() && api() && isMaterial(stack);
   }

   /** The grade on a material, as a rank letter; null if plain. */
   public static Rank gradeOf(ItemStack stack) {
      String letter = letter(stack);
      return letter == null ? null : Rank.valueOf(letter);
   }

   /** Rolls a grade with fresh bonuses onto a material stack through the expansion; unchanged without it. */
   public static ItemStack roll(ItemStack material, Rank grade, RandomSource random) {
      try {
         if (roll == null) {
            roll = Class.forName("com.sgexpansion.api.GearGrade").getMethod("roll", ItemStack.class, String.class, RandomSource.class);
         }
         return (ItemStack)roll.invoke(null, material, grade.name(), random);
      } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
         return material;
      }
   }
}
