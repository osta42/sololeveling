package com.sololeveling;

import com.mojang.logging.LogUtils;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import org.slf4j.Logger;

/**
 * Two questions about Silent Gear beside the class mods (docs/MAGIC.md, "Gear questions"): does a piece with a red card still break for
 * good, and does Sharpness V make its weapons hit harder. Run gearCheckServer. Silent Gear is reached by name, since this mod is built without it.
 */
final class GearCheck {
   private static final Logger LOG = LogUtils.getLogger();
   private static final int PICKAXES = 5000, HITS = 15;
   private int passed;
   private int failed;

   private void check(String name, boolean ok) {
      if (ok) {
         this.passed++;
      } else {
         this.failed++;
      }
      LOG.info("[gear] {}: {}", ok ? "PASS" : "FAIL", name);
   }

   static void run(ServerLevel level) {
      GearCheck check = new GearCheck();
      try {
         check.redCard(level);
         check.sharpness(level);
      } catch (ReflectiveOperationException | RuntimeException e) {
         check.failed++;
         LOG.error("[gear] crashed", e);
      }
      LOG.info("[gear] RESULT {}: {} passed, {} failed", check.failed == 0 ? "PASSED" : "FAILED", check.passed, check.failed);
   }

   /** An iron piece with wooden parts, made the way Silent Gear's own tests make theirs. */
   private static ItemStack gear(String type) throws ReflectiveOperationException {
      Method make = Arrays.stream(Class.forName("net.silentchaos512.gear.gametest.SgGameTests").getDeclaredMethods())
         .filter(m -> m.getName().equals("createGear") && m.getParameterCount() == 1).findFirst().orElseThrow();
      make.setAccessible(true);
      return (ItemStack)make.invoke(null, BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("silentgear", type)));
   }

   /**
    * Iron (Malleable 3) saves a point of wear 30% of the time and a wooden rod (Flexible 2) 15%, so a hit counts 0.7 * 0.85 = 59.5% of the
    * time. Silent Gear's own test allows ten hits for three points, which goes wrong by luck once in 75 runs (1.34%).
    */
   private void redCard(ServerLevel level) {
      try {
         ItemStack pickaxe = gear("pickaxe");
         CraftingInput grid = CraftingInput.of(2, 1, List.of(pickaxe, new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("silentgear:red_card_upgrade")))));
         ItemStack carded = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, grid, level).orElseThrow().value().assemble(grid, level.registryAccess());
         int unlucky = 0, left = 0;
         long hits = 0, worn = 0;
         for (int i = 0; i < PICKAXES; i++) {
            ItemStack stack = carded.copy();
            int max = stack.getMaxDamage();
            stack.setDamageValue(max - 3);
            for (int hit = 1; hit <= 200 && !stack.isEmpty(); hit++) {
               int before = stack.getDamageValue();
               stack.hurtAndBreak(1, level, (LivingEntity)null, item -> {
               });
               hits++;
               worn += stack.isEmpty() ? 1 : stack.getDamageValue() - before;
               if (hit == 10 && !stack.isEmpty()) {
                  unlucky++;
               }
            }
            left += stack.isEmpty() ? 0 : 1;
         }
         double counts = (double)worn / hits, late = (double)unlucky / PICKAXES;
         this.check("a pickaxe with a red card always breaks for good in the end (" + left + " of " + PICKAXES + " did not)", left == 0);
         this.check(String.format(Locale.ROOT, "a hit counts %.1f%% of the time, as Silent Gear's traits say (59.5%%)", counts * 100), Math.abs(counts - 0.595) < 0.02);
         this.check(String.format(Locale.ROOT, "still whole after ten hits: %.2f%%, luck alone gives 1.34%%", late * 100), late > 0.005 && late < 0.025);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private void sharpness(ServerLevel level) throws ReflectiveOperationException {
      Holder<Enchantment> sharp = level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.SHARPNESS);
      boolean share = sharp.value().effects().has(net.minecraft.world.item.enchantment.EnchantmentEffectComponents.ATTRIBUTES);
      LOG.info("[gear] Sharpness here is {}", share ? "a share of the attack damage (Rogues & Warriors)" : "the game's own flat bonus");
      FakePlayer hunter = FakePlayerFactory.getMinecraft(level);
      for (String type : List.of("iron_sword", "sword", "dagger", "knife", "katana", "axe")) {
         ItemStack plain = type.equals("iron_sword") ? new ItemStack(Items.IRON_SWORD) : gear(type);
         ItemStack keen = plain.copy();
         keen.enchant(sharp, 5);
         double[] without = hit(level, hunter, plain), with = hit(level, hunter, keen);
         double more = with[1] / without[1] - 1;
         String text = String.format(Locale.ROOT, "%s: attack damage %.2f, with Sharpness V %.2f; a full hit takes %.2f, then %.2f (%+.0f%%)",
            type, without[0], with[0], without[1], with[1], more * 100);
         this.check(text, share ? more > 0.35 && more < 0.45 : more > 0.1);
      }
   }

   /** The attack damage the hunter has with this in hand, and what a full hit takes from a pig: the middle of several, so that a critical hit does not count. */
   private static double[] hit(ServerLevel level, FakePlayer hunter, ItemStack weapon) throws ReflectiveOperationException {
      Method equip = LivingEntity.class.getDeclaredMethod("detectEquipmentUpdates");
      equip.setAccessible(true);
      var charge = LivingEntity.class.getDeclaredField("attackStrengthTicker");
      charge.setAccessible(true);
      BlockPos at = level.getSharedSpawnPos();
      hunter.moveTo(at.getX() + 0.5, at.getY() + 1, at.getZ() + 0.5, 0, 0);
      hunter.setItemInHand(InteractionHand.MAIN_HAND, weapon.copy());
      equip.invoke(hunter);
      double[] taken = new double[HITS];
      for (int i = 0; i < HITS; i++) {
         Pig pig = EntityType.PIG.create(level);
         pig.moveTo(at.getX() + 0.5, at.getY() + 1, at.getZ() + 2.5, 0, 0);
         pig.setNoAi(true);
         level.addFreshEntity(pig);
         pig.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000);
         pig.setHealth(1000);
         float before = pig.getHealth();
         charge.setInt(hunter, 1000);
         hunter.attack(pig);
         taken[i] = before - pig.getHealth();
         pig.discard();
      }
      double damage = hunter.getAttributeValue(Attributes.ATTACK_DAMAGE);
      hunter.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      equip.invoke(hunter);
      Arrays.sort(taken);
      return new double[] {damage, taken[HITS / 2]};
   }
}
