package com.sololeveling;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

/** What AshPreview needs of a Lord of the ash, from inside its package. */
public final class AshStage {
   private AshStage() {
   }

   /** Registers one Lord beside what Headless has registered already. */
   public static void start(AshPlan plan) {
      plan.register();
      var registry = (net.minecraft.core.MappedRegistry<EntityType<?>>)BuiltInRegistries.ENTITY_TYPE;
      Headless.set(net.minecraft.core.MappedRegistry.class, registry, "frozen", false);
      java.util.Map<?, ?> entries = Headless.get(net.neoforged.neoforge.registries.DeferredRegister.class, Deep.TYPES, "entries");
      entries.forEach((holder, make) -> {
         ResourceLocation id = ((net.neoforged.neoforge.registries.DeferredHolder<?, ?>)holder).getId();
         if (id.getPath().startsWith(plan.row.code() + "_")) {
            net.minecraft.core.Registry.register(registry, id, (EntityType<?>)((java.util.function.Supplier<?>)make).get());
         }
      });
      java.util.Map<EntityType<? extends net.minecraft.world.entity.LivingEntity>, net.minecraft.world.entity.ai.attributes.AttributeSupplier> numbers =
         Headless.get(net.neoforged.neoforge.common.CommonHooks.class, null, "FORGE_ATTRIBUTES");
      plan.attributes(new net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent(numbers));
   }

   public static FloorMob lord(Stage s, AshPlan plan) {
      EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, plan.row.code() + "_lord"));
      return (FloorMob)type.create(s.level);
   }

   public static FloorProp thing(Stage s, AshPlan plan, String shape, int state, float size) {
      return FloorProp.place(s.level, plan.code() + "/" + shape, 0, 0, 0, 0.0F, size, state);
   }

   /** The number of an act by its name, in the Lord's own class or those above it. */
   public static int act(FloorMob mob, String name) {
      for (Class<?> c = mob.getClass(); c != null; c = c.getSuperclass()) {
         try {
            var field = c.getDeclaredField(name);
            field.setAccessible(true);
            return field.getInt(null);
         } catch (ReflectiveOperationException next) {
            // further up
         }
      }
      throw new IllegalArgumentException("no act " + name);
   }
}
