package com.sololeveling;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Brings up the game's blocks and creatures, and this mod's, with no game round them. */
public final class Headless {
   public static final sun.misc.Unsafe UNSAFE;

   static {
      try {
         Field f = sun.misc.Unsafe.class.getDeclaredField("theUnsafe");
         f.setAccessible(true);
         UNSAFE = (sun.misc.Unsafe)f.get(null);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private Headless() {
   }

   /** Sets a field, wherever it is declared and even if it is final. */
   public static void set(Class<?> owner, Object on, String name, Object value) {
      try {
         Field f = owner.getDeclaredField(name);
         Object base = on == null ? UNSAFE.staticFieldBase(f) : on;
         long at = on == null ? UNSAFE.staticFieldOffset(f) : UNSAFE.objectFieldOffset(f);
         if (value instanceof Boolean b && f.getType() == boolean.class) {
            UNSAFE.putBoolean(base, at, b);
         } else if (value instanceof Integer i && f.getType() == int.class) {
            UNSAFE.putInt(base, at, i);
         } else if (value instanceof Float x && f.getType() == float.class) {
            UNSAFE.putFloat(base, at, x);
         } else {
            UNSAFE.putObject(base, at, value);
         }
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("No field " + name + " in " + owner, e);
      }
   }

   @SuppressWarnings("unchecked")
   public static <T> T get(Class<?> owner, Object on, String name) {
      try {
         Field f = owner.getDeclaredField(name);
         f.setAccessible(true);
         return (T)f.get(on);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("No field " + name + " in " + owner, e);
      }
   }

   /** An object of this class whose constructor has not run. */
   @SuppressWarnings("unchecked")
   public static <T> T bare(Class<T> type) {
      try {
         return (T)UNSAFE.allocateInstance(type);
      } catch (InstantiationException e) {
         throw new IllegalStateException(e);
      }
   }

   public static void start() {
      set(net.neoforged.fml.loading.FMLLoader.class, null, "dist", net.neoforged.api.distmarker.Dist.CLIENT);
      set(net.neoforged.fml.loading.FMLLoader.class, null, "loadingModList", net.neoforged.fml.loading.LoadingModList.of(List.of(), List.of(), List.of(), List.of(), Map.of()));
      net.neoforged.fml.ModList.of(List.of(), List.of());
      net.minecraft.SharedConstants.tryDetectVersion();
      net.minecraft.server.Bootstrap.bootStrap();
      neoforge();
      FloorBlocks.load();
      for (FloorPlan plan : FloorPlan.all()) {
         plan.register();
      }
      for (GatePlan plan : GatePlan.gates()) {
         plan.register();
      }
      for (AshPlan plan : AshPlan.lords()) {
         plan.register();
      }
      put(BuiltInRegistries.BLOCK, Refinery.BLOCKS);
      put(BuiltInRegistries.ENTITY_TYPE, Deep.TYPES);
      put(BuiltInRegistries.PARTICLE_TYPE, Fx.PARTICLES);
      put(net.neoforged.neoforge.registries.NeoForgeRegistries.ATTACHMENT_TYPES, SoloLeveling.ATTACHMENTS);
      Map<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>, net.minecraft.world.entity.ai.attributes.AttributeSupplier> numbers =
         get(net.neoforged.neoforge.common.CommonHooks.class, null, "FORGE_ATTRIBUTES");
      var event = new net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent(numbers);
      for (GatePlan plan : GatePlan.gates()) {
         plan.attributes(event);
      }
      for (AshPlan plan : AshPlan.lords()) {
         plan.attributes(event);
      }
   }

   private static net.minecraft.core.RegistryAccess registries;

   /** What a world would know besides the game's fixed lists: kinds of damage, of dimension, enchantments. */
   static net.minecraft.core.RegistryAccess registries() {
      if (registries == null) {
         var all = new java.util.ArrayList<Registry<?>>();
         net.minecraft.core.RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY).registries().forEach(e -> all.add(e.value()));
         var made = net.minecraft.data.registries.VanillaRegistries.createLookup();
         all.add(copy(made, net.minecraft.core.registries.Registries.DAMAGE_TYPE));
         all.add(copy(made, net.minecraft.core.registries.Registries.DIMENSION_TYPE));
         all.add(copy(made, net.minecraft.core.registries.Registries.ENCHANTMENT));
         registries = new net.minecraft.core.RegistryAccess.ImmutableRegistryAccess(all).freeze();
      }
      return registries;
   }

   private static <T> Registry<T> copy(net.minecraft.core.HolderLookup.Provider from, net.minecraft.resources.ResourceKey<Registry<T>> key) {
      MappedRegistry<T> to = new MappedRegistry<>(key, com.mojang.serialization.Lifecycle.stable());
      from.lookupOrThrow(key).listElements().forEach(e -> to.register(e.key(), e.value(), net.minecraft.core.RegistrationInfo.BUILT_IN));
      to.freeze();
      return to;
   }

   /** NeoForge's own registries and what it puts into them and into the game's: kinds of fluid, of numbers. */
   private static void neoforge() {
      try {
         set(MappedRegistry.class, BuiltInRegistries.REGISTRY, "frozen", false);
         for (Field f : net.neoforged.neoforge.registries.NeoForgeRegistries.class.getFields()) {
            if (Registry.class.isAssignableFrom(f.getType())) {
               Registry<?> registry = (Registry<?>)f.get(null);
               one(BuiltInRegistries.REGISTRY, registry.key().location(), registry);
            }
         }
         for (Field f : net.neoforged.neoforge.common.NeoForgeMod.class.getDeclaredFields()) {
            if (DeferredRegister.class.isAssignableFrom(f.getType())) {
               f.setAccessible(true);
               DeferredRegister<?> what = (DeferredRegister<?>)f.get(null);
               Registry<?> registry = BuiltInRegistries.REGISTRY.get(what.getRegistryName());
               if (registry != null) {
                  put(registry, what);
               }
            }
         }
      } catch (IllegalAccessException e) {
         throw new IllegalStateException(e);
      }
   }

   private static void put(Registry<?> registry, DeferredRegister<?> what) {
      set(MappedRegistry.class, registry, "frozen", false);
      Map<?, ?> entries = get(DeferredRegister.class, what, "entries");
      entries.forEach((holder, make) -> {
         ResourceLocation id = ((net.neoforged.neoforge.registries.DeferredHolder<?, ?>)holder).getId();
         try {
            one(registry, id, ((Supplier<?>)make).get());
         } catch (RuntimeException | LinkageError e) {
            System.out.println("not registered: " + id + " (" + e + ")");
         }
      });
   }

   @SuppressWarnings("unchecked")
   private static <T> void one(Registry<?> registry, ResourceLocation id, Object value) {
      Registry.register((Registry<T>)registry, id, (T)value);
   }
}
