package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * Bosses of other mods in a sealed gate. Seen in the whole pack on 2026-12-26: some break what they walk into, even the
 * invisible walls that keep hunters in, and most leave their own loot. In a gate they do neither: while one of them (or
 * something it threw) has its turn, no block changes, and what it drops never comes into the world. The spoils are in
 * the Lord's chest.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class GateGuests {
   /** Whose turn it is on the server, if it is a guest in a gate; null nearly always. */
   private static Entity turn;
   /** Falling blocks and lightning sent in a guest's turn: they count as the guest until they are gone. */
   private static final Set<UUID> THROWN = new HashSet<>();
   private static long fellAt = Long.MIN_VALUE;
   private static Vec3 fell = Vec3.ZERO;

   private GateGuests() {
   }

   /** Asked before every change of a block (mixin LevelBlocksMixin). */
   public static boolean holds(Level level) {
      return turn != null && !level.isClientSide && turn.level() == level;
   }

   /** From another mod: neither the game's own nor one of ours. */
   static boolean guest(Entity entity) {
      if (entity instanceof Player) {
         return false;
      }
      if (entity instanceof FallingBlockEntity || entity instanceof LightningBolt) {
         return THROWN.contains(entity.getUUID());
      }
      ResourceLocation key = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
      return !key.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE) && !key.getNamespace().equals(SoloLeveling.MODID);
   }

   static void turn(Entity entity) {
      turn = entity;
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void before(EntityTickEvent.Pre event) {
      Entity entity = event.getEntity();
      if (!entity.level().isClientSide && GateSpace.is(entity.level())) {
         turn = guest(entity) ? entity : null;
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void after(EntityTickEvent.Post event) {
      if (event.getEntity() == turn) {
         turn = null;
      }
   }

   @SubscribeEvent
   public static void afterAll(LevelTickEvent.Post event) {
      if (!event.getLevel().isClientSide && GateSpace.is(event.getLevel())) {
         turn = null;
         if (!THROWN.isEmpty() && event.getLevel().getGameTime() % 1200 == 0) {
            THROWN.removeIf(id -> ((net.minecraft.server.level.ServerLevel)event.getLevel()).getEntity(id) == null);
         }
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide && GateSpace.is(mob.level()) && guest(mob)) {
         fellAt = mob.level().getGameTime();
         fell = mob.position();
      }
   }

   /** Some break what stands round them when they are struck, which is the hunter's turn and not theirs: they ask first. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onBreak(LivingDestroyBlockEvent event) {
      if (!event.getEntity().level().isClientSide && GateSpace.is(event.getEntity().level()) && guest(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      Level level = event.getLevel();
      if (level.isClientSide || !GateSpace.is(level)) {
         return;
      }
      if (event.getEntity() instanceof ItemEntity item) {
         // what a hunter throws away has a thrower and stays
         if (item.getOwner() == null && (holds(level) || level.getGameTime() == fellAt && item.position().distanceToSqr(fell) < 64.0)) {
            event.setCanceled(true);
         }
      } else if ((event.getEntity() instanceof FallingBlockEntity || event.getEntity() instanceof LightningBolt) && holds(level)) {
         THROWN.add(event.getEntity().getUUID());
      }
   }
}
