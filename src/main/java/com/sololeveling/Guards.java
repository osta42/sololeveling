package com.sololeveling;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * Golems that stand guard grow with the land's level like its monsters (owner, 2026-12-26: "make iron golems scale with the system
 * and same with other guard types"). They pay no XP and count for no quest; what they have no attacker for, and what mends them,
 * takes and gives the same share of their health as ever, so iron farms run as before.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class Guards {
   public static final TagKey<EntityType<?>> TAG = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "guards"));
   /** What a thrown thing without any harm of its own (a snowball) does at level 1. */
   private static final float SNOWBALL = 1.0F;

   private Guards() {
   }

   public static boolean is(Entity entity) {
      return entity.getType().is(TAG);
   }

   private static boolean levelled(Entity entity) {
      return entity instanceof Mob mob && Mobs.level(mob) > 0 && is(mob);
   }

   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onHurt(LivingIncomingDamageEvent event) {
      LivingEntity victim = event.getEntity();
      Entity by = event.getSource().getEntity();
      if (by == null && levelled(victim) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         event.setAmount((float)(event.getAmount() * Mobs.healthFactor(Mobs.level(victim), false)));
      } else if (by instanceof Mob guard && levelled(guard) && by != victim && !(victim instanceof Player)) {
         event.setAmount(blow(guard, event.getSource().getDirectEntity() == guard, event.getAmount()));
      }
   }

   /** A guard's blow on a creature: its attack has grown with its level already; snowballs, ice and fixed numbers grow here. */
   private static float blow(Mob guard, boolean itself, float amount) {
      var attack = guard.getAttribute(Attributes.ATTACK_DAMAGE);
      if (itself && attack != null) {
         return CitadelSpoils.raised(amount, attack.getValue(), attack.getBaseValue(), false);
      }
      return (float)(Math.max(amount, SNOWBALL) * (1.0 + Mobs.monsterDamage(Mobs.level(guard))));
   }

   /** An ingot mends the same share of an iron golem at any level. */
   @SubscribeEvent
   public static void onHeal(LivingHealEvent event) {
      if (levelled(event.getEntity())) {
         event.setAmount((float)(event.getAmount() * Mobs.healthFactor(Mobs.level(event.getEntity()), false)));
      }
   }
}
