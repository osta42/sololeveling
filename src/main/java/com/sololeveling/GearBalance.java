package com.sololeveling;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * The balance run for the pack's real gear (QC D4, 2026-12-21): {@code /system balance gear}, run in the whole pack.
 *
 * <p>BalanceSim fights in diamond and netherite because Silent Gear is not in this mod's own test run. This command
 * makes Silent Gear swords and armour the way a hunter does, through the pack's crafting recipes, from plain and graded
 * materials, puts them on a fake hunter of each level and measures the same things as BalanceSim: one full swing at a
 * same-level zombie, hits to kill it, and blows it needs to kill the hunter. The report goes to
 * {@code balance-gear.md} in the game folder.
 */
public final class GearBalance {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   static final int[] LEVELS = {10, 50, 100, 200, 300};
   /** One material from each rank's drop list (GearGrades.MATERIALS), lowest first. */
   static final String[] MATERIALS = {"minecraft:iron_ingot", "minecraft:diamond", "silentgear:azure_silver_ingot", "silentgear:crimson_steel_ingot",
      "minecraft:netherite_ingot", "silentgear:tyrian_steel_ingot", "sgexpansion:skyforged_alloy_ingot"};
   static final Rank[] GRADES = {null, Rank.C, Rank.B, Rank.A, Rank.S};
   /** Rolls of the bonuses a grade carries, and swings per roll (a crit bonus makes swings differ). */
   static final int ROLLS = 12, SWINGS = 25;
   private static final EquipmentSlot[] WORN = {EquipmentSlot.MAINHAND, EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private static final String[] BLUEPRINTS = {"sword", "helmet", "chestplate", "leggings", "boots"};
   private static final int[] COUNTS = {2, 5, 8, 7, 4};

   private static Zombie target;
   private static double dealt;
   private static final List<String> NOTES = new ArrayList<>();

   private GearBalance() {
   }

   @SubscribeEvent
   public static void onDamage(LivingDamageEvent.Post event) {
      if (target != null && event.getEntity() == target) {
         dealt += event.getNewDamage();
         target.setHealth(target.getMaxHealth());
      }
   }

   /** One measured hunter: averages over the rolls. */
   private record Row(double weapon, double hit, double hits, double armour, double toughness, double health, double blows, double surgeBlows, String bonuses) {
   }

   public static int run(ServerLevel level, double x, double y, double z) {
      NOTES.clear();
      StringBuilder s = new StringBuilder();
      s.append("# Balance measurements with the pack's real gear\n\nWritten by `/system balance gear` in the whole pack (GearBalance). The hunter is BalanceSim's: half the ")
         .append("stat points in Strength, a quarter each in Vitality and Intelligence, sword mastery a tenth of the level, Sharpness V counted as +3. Each row is a Silent ")
         .append("Gear sword (two of the material, a wooden rod) and four armour pieces of one material, crafted through the pack's recipes. A graded row averages ")
         .append(ROLLS).append(" rolls of the grade's bonuses and ").append(SWINGS).append(" swings each. Targets (docs/balance/README.md): a same-level monster takes 3 to 5 hits.\n\n");
      FakePlayer player = FakePlayerFactory.getMinecraft(level);
      player.setData(SoloLeveling.DATA, new PlayerData());
      for (int lv : LEVELS) {
         double zombieHealth = 20.0 * Mobs.healthFactor(lv, false);
         s.append("## Level ").append(lv).append(" (same-level zombie: ").append(Math.round(zombieHealth)).append(" health)\n\n")
            .append("| Gear | Sword damage | One hit | Hits to kill | Armour / toughness | Hunter health | Blows to die | Blows, surge monster | Bonuses (average roll) |\n|---|---|---|---|---|---|---|---|---|\n");
         ItemStack[] vanilla = lv >= 50
            ? new ItemStack[]{new ItemStack(Items.NETHERITE_SWORD), new ItemStack(Items.NETHERITE_HELMET), new ItemStack(Items.NETHERITE_CHESTPLATE),
               new ItemStack(Items.NETHERITE_LEGGINGS), new ItemStack(Items.NETHERITE_BOOTS)}
            : new ItemStack[]{new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE),
               new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS)};
         line(s, lv >= 50 ? "vanilla netherite (the old baseline)" : "vanilla diamond (the old baseline)", measure(level, player, lv, x, y, z, List.<ItemStack[]>of(vanilla)));
         for (String id : MATERIALS) {
            Item material = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
            if (material == Items.AIR) {
               note("no item " + id);
               continue;
            }
            for (Rank grade : GRADES) {
               List<ItemStack[]> sets = new ArrayList<>();
               for (int roll = 0; roll < (grade == null ? 1 : ROLLS); roll++) {
                  ItemStack[] set = craftSet(level, material, grade, RandomSource.create(1000L * lv + roll));
                  if (set != null) {
                     sets.add(set);
                  }
               }
               if (sets.isEmpty()) {
                  continue;
               }
               String name = new ItemStack(material).getHoverName().getString() + (grade == null ? ", plain" : ", grade " + grade.name());
               line(s, name, measure(level, player, lv, x, y, z, sets));
            }
         }
         s.append('\n');
      }
      strip(player);
      if (!NOTES.isEmpty()) {
         s.append("## Notes from the run\n\n");
         NOTES.forEach(n -> s.append("- ").append(n).append('\n'));
      }
      Path out = level.getServer().getServerDirectory().resolve("balance-gear.md");
      try {
         Files.writeString(out, s.toString());
         LOG.info("[solo_leveling] gear balance written to {} ({} notes)", out.toAbsolutePath(), NOTES.size());
      } catch (IOException e) {
         LOG.error("[solo_leveling] gear balance: could not write {}", out, e);
      }
      return 1;
   }

   private static void note(String text) {
      if (!NOTES.contains(text)) {
         NOTES.add(text);
         LOG.info("[solo_leveling] gear balance: {}", text);
      }
   }

   private static void line(StringBuilder s, String name, Row r) {
      s.append(String.format(Locale.ROOT, "| %s | %.1f | %.1f | %.1f | %.0f / %.0f | %.0f | %.1f | %.1f | %s |\n", name, r.weapon, r.hit, r.hits, r.armour, r.toughness, r.health,
         r.blows, r.surgeBlows, r.bonuses));
   }

   // ---- crafting, as a hunter does it

   static ItemStack item(String id) {
      return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)));
   }

   static ItemStack craft(ServerLevel level, String what, ItemStack... in) {
      List<ItemStack> grid = new ArrayList<>();
      for (ItemStack stack : in) {
         grid.add(stack.copyWithCount(1));
      }
      while (grid.size() < 9) {
         grid.add(ItemStack.EMPTY);
      }
      CraftingInput input = CraftingInput.of(3, 3, grid);
      ItemStack out = level.getServer().getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).map(r -> r.value().assemble(input, level.registryAccess()))
         .orElse(ItemStack.EMPTY);
      if (out.isEmpty()) {
         note("no recipe for " + what + " from " + BuiltInRegistries.ITEM.getKey(in[in.length - 1].getItem()));
      }
      return out;
   }

   /** A sword and four armour pieces of this material at this grade (null: plain); null if the pack cannot craft them. */
   private static ItemStack[] craftSet(ServerLevel level, Item material, Rank grade, RandomSource random) {
      // a wooden rod: Silent Gear's wood is planks, not sticks
      ItemStack rod = craft(level, "a rod", item("silentgear:rod_blueprint"), new ItemStack(Items.OAK_PLANKS), new ItemStack(Items.OAK_PLANKS));
      if (rod.isEmpty()) {
         rod = craft(level, "an iron rod", item("silentgear:rod_blueprint"), new ItemStack(Items.IRON_INGOT), new ItemStack(Items.IRON_INGOT));
      }
      if (rod.isEmpty()) {
         return null;
      }
      ItemStack[] set = new ItemStack[BLUEPRINTS.length];
      for (int i = 0; i < BLUEPRINTS.length; i++) {
         ItemStack[] in = new ItemStack[COUNTS[i] + 1];
         in[0] = item("silentgear:" + BLUEPRINTS[i] + "_blueprint");
         for (int k = 1; k < in.length; k++) {
            // every stack of a graded material is its own roll, as drops are
            in[k] = grade == null ? new ItemStack(material) : GearGrades.roll(new ItemStack(material), grade, random);
         }
         ItemStack part = craft(level, "the main part of a " + BLUEPRINTS[i], in);
         if (part.isEmpty()) {
            return null;
         }
         ItemStack gear = i == 0 ? craft(level, "a sword", part, rod) : part;
         if (i > 0 && gear.getAttributeModifiers().modifiers().isEmpty()) {
            // the blueprint gave a part (plates): the piece itself is the next craft
            gear = craft(level, "a " + BLUEPRINTS[i] + " from its plates", part);
         }
         if (gear.isEmpty()) {
            return null;
         }
         set[i] = gear;
      }
      return set;
   }

   /**
    * What an ordinary hunter of this rank wears: a common material of the rank, graded two below it (none for E and D).
    * Vanilla pieces where Silent Gear is missing.
    */
   static ItemStack[] ordinary(ServerLevel level, Rank rank) {
      Item material = BuiltInRegistries.ITEM.get(ResourceLocation.parse(rank == Rank.D ? "minecraft:diamond" : GearGrades.MATERIALS[rank.ordinal()][0]));
      ItemStack[] set = material == Items.AIR ? null : craftSet(level, material, rank.ordinal() < 2 ? null : Rank.values()[rank.ordinal() - 2], RandomSource.create(7L));
      if (set != null) {
         return set;
      }
      return rank.ordinal() >= Rank.B.ordinal()
         ? new ItemStack[]{new ItemStack(Items.NETHERITE_SWORD), new ItemStack(Items.NETHERITE_HELMET), new ItemStack(Items.NETHERITE_CHESTPLATE),
            new ItemStack(Items.NETHERITE_LEGGINGS), new ItemStack(Items.NETHERITE_BOOTS)}
         : new ItemStack[]{new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE),
            new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS)};
   }

   // ---- measuring

   private static void strip(FakePlayer player) {
      for (EquipmentSlot slot : WORN) {
         ItemStack old = player.getItemBySlot(slot);
         old.forEachModifier(slot, (attribute, modifier) -> {
            var instance = player.getAttribute(attribute);
            if (instance != null) {
               instance.removeModifier(modifier.id());
            }
         });
         player.setItemSlot(slot, ItemStack.EMPTY);
      }
      GearGrades.refresh(player);
   }

   private static Row measure(ServerLevel level, FakePlayer player, int lv, double x, double y, double z, List<ItemStack[]> sets) {
      double weapon = 0, hit = 0, armour = 0, toughness = 0, health = 0, blows = 0, surge = 0;
      Map<String, Double> bonuses = new TreeMap<>();
      for (ItemStack[] set : sets) {
         strip(player);
         PlayerData data = Sys.data(player);
         data.extra = new net.minecraft.nbt.CompoundTag();
         Sys.setLevel(player, lv);
         int points = Sys.pointsAt(lv);
         java.util.Arrays.fill(data.stats, 0);
         data.stats[Stat.STRENGTH.ordinal()] = BalanceSim.ranksFor(points / 2);
         data.stats[Stat.VITALITY.ordinal()] = BalanceSim.ranksFor(points / 4);
         data.stats[Stat.INTELLIGENCE.ordinal()] = BalanceSim.ranksFor(points / 4);
         data.points = 0;
         int mastery = Math.min(Mastery.MAX_LEVEL, lv / 10);
         data.num(Mastery.Weapon.SWORD.dataKey(), 100 * mastery * mastery);
         for (int i = 0; i < WORN.length; i++) {
            player.setItemSlot(WORN[i], set[i].copy());
            EquipmentSlot slot = WORN[i];
            player.getItemBySlot(slot).forEachModifier(slot, (attribute, modifier) -> {
               var instance = player.getAttribute(attribute);
               if (instance != null) {
                  instance.addOrUpdateTransientModifier(modifier);
               }
            });
         }
         Sys.applyAttributes(player);
         GearGrades.refresh(player);
         GearGrades.totals(player).forEach((k, v) -> bonuses.merge(k, v / sets.size(), Double::sum));
         player.setHealth(player.getMaxHealth());
         player.moveTo(x, y, z, 0.0F, 0.0F);
         Zombie dummy = EntityType.HUSK.create(level);
         dummy.setPos(x, y, z + 2.0);
         dummy.setNoAi(true);
         level.addFreshEntity(dummy);
         Mobs.setLevel(dummy, lv);
         dummy.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "balance_tank"), 1000.0,
            AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
         dummy.setHealth(dummy.getMaxHealth());
         dummy.setData(Mobs.POSTURE, 0);
         double sword = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
         target = dummy;
         dealt = 0.0;
         int swings = sets.size() == 1 && GearGrades.totals(player).isEmpty() ? 1 : SWINGS;
         for (int i = 0; i < swings; i++) {
            dummy.invulnerableTime = 0;
            dummy.setData(Mobs.POSTURE, 0);
            dummy.hurt(player.damageSources().playerAttack(player), (float)(sword + 3.0));
         }
         target = null;
         double blow = dummy.getAttributeValue(Attributes.ATTACK_DAMAGE);
         dummy.discard();
         double taken = CombatRules.getDamageAfterAbsorb(player, (float)blow, player.damageSources().mobAttack(dummy), player.getArmorValue(),
            (float)player.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
         int surgeLevel = Math.min(Mobs.MAX_LEVEL, Math.round(lv * 1.5F + 5.0F));
         double surgeBlow = 3.0 * (1.0 + Mobs.monsterDamage(surgeLevel));
         double surgeTaken = CombatRules.getDamageAfterAbsorb(player, (float)surgeBlow, level.damageSources().generic(), player.getArmorValue(),
            (float)player.getAttributeValue(Attributes.ARMOR_TOUGHNESS)) * (float)Mobs.HARDER * Mobs.gapDamage(surgeLevel, lv);
         int n = sets.size();
         weapon += sword / n;
         hit += dealt / swings / n;
         armour += player.getArmorValue() / (double)n;
         toughness += player.getAttributeValue(Attributes.ARMOR_TOUGHNESS) / n;
         health += player.getMaxHealth() / (double)n;
         blows += player.getMaxHealth() / Math.max(0.01, taken) / n;
         surge += player.getMaxHealth() / Math.max(0.01, surgeTaken) / n;
      }
      double zombieHealth = 20.0 * Mobs.healthFactor(lv, false);
      StringBuilder b = new StringBuilder();
      bonuses.forEach((k, v) -> b.append(b.length() == 0 ? "" : ", ").append(k).append(' ').append(String.format(Locale.ROOT, "%.1f", v)));
      return new Row(weapon, hit, zombieHealth / Math.max(0.01, hit), armour, toughness, health, blows, surge, b.length() == 0 ? "none" : b.toString());
   }
}
