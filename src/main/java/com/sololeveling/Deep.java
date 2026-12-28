package com.sololeveling;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The descent's own creatures and props: this mod's first (docs/HOLLOW_CROWN.md, "The two bosses"). */
public final class Deep {
   static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, SoloLeveling.MODID);
   public static final DeferredHolder<EntityType<?>, EntityType<HallProp>> PROP = TYPES.register("hall_prop",
      () -> EntityType.Builder.<HallProp>of(HallProp::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(32).updateInterval(20).fireImmune().noSummon().build("hall_prop"));
   public static final DeferredHolder<EntityType<?>, EntityType<HeadSurgeon>> SURGEON = TYPES.register("head_surgeon",
      () -> EntityType.Builder.of(HeadSurgeon::new, MobCategory.MONSTER).sized(1.7F, 5.2F).eyeHeight(4.6F).clientTrackingRange(16).updateInterval(1).fireImmune().build("head_surgeon"));
   public static final DeferredHolder<EntityType<?>, EntityType<FirstPatient>> PATIENT = TYPES.register("first_patient",
      () -> EntityType.Builder.of(FirstPatient::new, MobCategory.MONSTER).sized(2.0F, 5.0F).eyeHeight(4.2F).clientTrackingRange(20).updateInterval(1).fireImmune().build("first_patient"));

   /** What stands on the other floors, whatever its shape. */
   public static final DeferredHolder<EntityType<?>, EntityType<FloorProp>> THING = TYPES.register("floor_prop",
      () -> EntityType.Builder.<FloorProp>of(FloorProp::new, MobCategory.MISC).sized(0.5F, 0.5F).clientTrackingRange(32).updateInterval(20).fireImmune().noSummon().build("floor_prop"));
   /** A block a creature threw. */
   public static final DeferredHolder<EntityType<?>, EntityType<Hurled>> HURLED = TYPES.register("hurled",
      () -> EntityType.Builder.<Hurled>of(Hurled::new, MobCategory.MISC).sized(0.8F, 0.8F).clientTrackingRange(8).updateInterval(2).fireImmune().noSummon().build("hurled"));
   /** What a Lord of the ash leaves behind. */
   public static final DeferredHolder<EntityType<?>, EntityType<AshChest>> ASH_CHEST = TYPES.register("ash_chest",
      () -> EntityType.Builder.<AshChest>of(AshChest::new, MobCategory.MISC).sized(0.9F, 0.9F).clientTrackingRange(8).updateInterval(20).fireImmune().noSummon().build("ash_chest"));
   /** The creatures of the floors, each registered by its own floor. */
   public static final java.util.List<DeferredHolder<EntityType<?>, ? extends EntityType<? extends FloorMob>>> CREATURES = new java.util.ArrayList<>();

   private Deep() {
   }

   static void init(IEventBus modBus) {
      for (FloorPlan plan : FloorPlan.all()) {
         plan.register();
      }
      for (GatePlan plan : GatePlan.gates()) {
         plan.register();
      }
      for (AshPlan plan : AshPlan.lords()) {
         plan.register();
      }
      TYPES.register(modBus);
      modBus.addListener(EntityAttributeCreationEvent.class, event -> {
         // at their floors' levels: about 144,000 and 200,000 health (doubled on the owner's word, 2026-12-26), heaviest blows about 112 and 131 before armour,
         // and since 2026-12-27 twice the health and 15% harder again, the last one three times and 50% (CitadelSpoils.deadly);
         // twice that on a hunter who comes straight from the Citadel (Mobs.gapDamage). The Citadel's last boss has 25,000
         // and 180: docs/GEAR.md, "The descent follows the hunter"
         // their floors went from 148 and 200 to 200 and 250 on 2026-12-27; what they have there stayed the same, so their own numbers are smaller
         event.put(SURGEON.get(), boss(881.2 * Mobs.healthFactor(148, true) / Mobs.healthFactor(200, true), 14.22 * (1.0 + Mobs.monsterDamage(148)) / (1.0 + Mobs.monsterDamage(200)), 0.27));
         event.put(PATIENT.get(), boss(550.6 * Mobs.healthFactor(200, true) / Mobs.healthFactor(250, true), 11.34 * (1.0 + Mobs.monsterDamage(200)) / (1.0 + Mobs.monsterDamage(250)), 0.25));
         for (FloorPlan plan : FloorPlan.all()) {
            plan.attributes(event);
         }
         for (GatePlan plan : GatePlan.gates()) {
            plan.attributes(event);
         }
         for (AshPlan plan : AshPlan.lords()) {
            plan.attributes(event);
         }
      });
   }

   private static AttributeSupplier boss(double health, double damage, double speed) {
      return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, health).add(Attributes.ATTACK_DAMAGE, damage).add(Attributes.MOVEMENT_SPEED, speed)
         .add(Attributes.FOLLOW_RANGE, 90.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.STEP_HEIGHT, 1.6).add(Attributes.ARMOR, 6.0).build();
   }
}
