package com.sololeveling;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.equine.AbstractHorse;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The shape of the world: the Spire stands at 0, 0 and everything is measured from it. Hunters begin on the outer ring,
 * 30,000 blocks out, where the land is gentle; every block towards the centre the creatures are stronger. The last
 * thousand blocks are a no-fly zone: the approach to the Spire is made on foot or on horseback.
 */
public final class Rings {
   public enum Ring {
      /** From the centre outwards. Each is 5,000 blocks deep except the Spire's own grounds. */
      SPIRE_GROUNDS(1000, 0xFFFF5555),
      CROWNLANDS(5000, 0xFFFFAA00),
      DREADMERE(10000, 0xFFAA55FF),
      STORMBELT(15000, 0xFF55AAFF),
      HOLLOW_REACH(20000, 0xFF55FFAA),
      ASHFIELDS(25000, 0xFFD0C080),
      GREENMARCH(Integer.MAX_VALUE, 0xFF55FF55);

      /** The ring ends this far from the centre. */
      public final int outer;
      public final int color;

      Ring(int outer, int color) {
         this.outer = outer;
         this.color = color;
      }

      public String key() {
         return "ring.solo_leveling." + this.name().toLowerCase(Locale.ROOT);
      }
   }

   /** Where hunters begin, and where creatures are level 1. */
   public static final double START_RADIUS = 30000.0;
   /** The level of the land at the Spire's foot. The Spire's floors go on from here. */
   public static final int CENTRE_LEVEL = 100;
   public static final double NO_FLY_RADIUS = 1000.0;
   public static final double RIDER_SPEED = 0.30;
   public static final float RIDER_GUARD = 0.5F;
   private static final Identifier RIDER = Identifier.fromNamespaceAndPath(SoloLeveling.MODID, "rider");
   /** Off under the self-tests: their world sits on the centre. */
   static final boolean ENABLED = !Boolean.getBoolean("sololeveling.selftest") && !Boolean.getBoolean("sololeveling.clienttest");
   /** Ticks each player's mount has spent off the ground inside the no-fly zone. */
   private static final Map<UUID, Integer> AIRBORNE = new HashMap<>();

   private Rings() {
   }

   /** Distance from the centre in overworld blocks. The Nether counts eightfold. */
   public static double distance(Level level, double x, double z) {
      double scale = level.dimension() == Level.NETHER ? 8.0 : 1.0;
      return Math.sqrt(x * x + z * z) * scale;
   }

   /** The level of the land this far from the centre: 1 on the outer ring, 100 at the Spire. */
   public static int zoneLevel(double distance) {
      return Math.clamp((int)Math.round(CENTRE_LEVEL * (1.0 - distance / START_RADIUS)), 1, CENTRE_LEVEL);
   }

   public static Ring ringAt(double distance) {
      for (Ring ring : Ring.values()) {
         if (distance < ring.outer) {
            return ring;
         }
      }
      return Ring.GREENMARCH;
   }

   public static boolean noFly(Level level, double x, double z) {
      return level.dimension() == Level.OVERWORLD && Math.sqrt(x * x + z * z) < NO_FLY_RADIUS;
   }

   /** A place on the outer ring at this angle: block x and z. */
   public static int[] startPoint(double angle) {
      return new int[]{(int)Math.round(Math.cos(angle) * START_RADIUS), (int)Math.round(Math.sin(angle) * START_RADIUS)};
   }

   /** Sends a new hunter to their own point on the outer ring and makes it their home. */
   static void placeOnRing(ServerPlayer player) {
      ServerLevel level = player.level().getServer().overworld();
      int[] point = startPoint(player.getRandom().nextDouble() * Math.PI * 2.0);
      level.getChunk(point[0] >> 4, point[1] >> 4);
      int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, point[0], point[1]);
      if (!level.getFluidState(new BlockPos(point[0], y - 1, point[1])).isEmpty()) {
         // open water: look outwards along the same line for land, a chunk at a time
         for (int step = 1; step <= 40; step++) {
            int x = point[0] + (int)Math.signum(point[0]) * step * 16;
            int z = point[1] + (int)Math.signum(point[1]) * step * 16;
            level.getChunk(x >> 4, z >> 4);
            int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
            if (level.getFluidState(new BlockPos(x, top - 1, z)).isEmpty()) {
               point = new int[]{x, z};
               y = top;
               break;
            }
         }
      }
      player.teleportTo(level, point[0] + 0.5, y + 0.2, point[1] + 0.5, java.util.Set.of(), player.getYRot(), 0.0F, true);
      player.setRespawnPosition(new ServerPlayer.RespawnConfig(
         net.minecraft.world.level.storage.LevelData.RespawnData.of(level.dimension(), new BlockPos(point[0], y, point[1]), 0.0F, 0.0F), true), false);
      player.addEffect(new MobEffectInstance(MobEffects.RESISTANCE, 200, 4, false, false));
      player.sendSystemMessage(Component.translatable("ring.solo_leveling.start", (int)START_RADIUS));
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (!ENABLED || !(event.getEntity() instanceof ServerPlayer player) || player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         return;
      }
      PlayerData data = Sys.data(player);
      if (data.num("ring.placed") == 0) {
         data.num("ring.placed", 1);
         // only a hunter new to this world is moved; one who has already played here stays where they are
         if (player.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) < 200 && data.level <= 1) {
            placeOnRing(player);
         }
         player.syncData(SoloLeveling.DATA);
      }
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!ENABLED || !(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 10 != 0) {
         return;
      }
      PlayerData data = Sys.data(player);
      Level level = player.level();
      if (player.tickCount % 40 == 0 && level.dimension() != Level.END) {
         Ring ring = ringAt(distance(level, player.getX(), player.getZ()));
         if (data.num("ring.at") != ring.ordinal() + 1) {
            boolean first = data.num("ring.at") == 0;
            data.num("ring.at", ring.ordinal() + 1);
            if (!first) {
               int inner = ring.ordinal() == 0 ? 0 : Ring.values()[ring.ordinal() - 1].outer;
               player.sendSystemMessage(Component.translatable("ring.solo_leveling.entered", Component.translatable(ring.key()),
                  zoneLevel(Math.min(ring.outer, START_RADIUS)), zoneLevel(inner)).withColor(ring.color & 0xFFFFFF));
            }
            player.syncData(SoloLeveling.DATA);
         }
      }
      Entity mount = player.getVehicle();
      if (mount instanceof AbstractHorse horse) {
         AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
         if (speed != null && !speed.hasModifier(RIDER)) {
            speed.addTransientModifier(new AttributeModifier(RIDER, RIDER_SPEED, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
         }
      }
      if (player.isCreative() || player.isSpectator() || !noFly(level, player.getX(), player.getZ())) {
         AIRBORNE.remove(player.getUUID());
         return;
      }
      if (player.isFallFlying()) {
         player.stopFallFlying();
         grounded(player);
      }
      if (mount != null && !(mount instanceof AbstractHorse) && !mount.onGround() && !mount.isInWater()) {
         int ticks = AIRBORNE.merge(player.getUUID(), 10, Integer::sum);
         if (ticks >= 40) {
            player.stopRiding();
            AIRBORNE.remove(player.getUUID());
            grounded(player);
         }
      } else {
         AIRBORNE.remove(player.getUUID());
      }
   }

   private static void grounded(ServerPlayer player) {
      player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, false, false));
      player.sendOverlayMessage(Component.translatable("ring.solo_leveling.no_fly").withColor(0xFF5555));
   }

   /** A horse under a hunter is harder to kill: it takes half. */
   @SubscribeEvent
   public static void onIncoming(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof AbstractHorse horse && horse.getControllingPassenger() instanceof ServerPlayer) {
         event.setAmount(event.getAmount() * RIDER_GUARD);
      }
   }

   /** The rider's speed leaves the horse with the rider. */
   @SubscribeEvent
   public static void onMount(net.neoforged.neoforge.event.entity.EntityMountEvent event) {
      if (event.isDismounting() && event.getEntityBeingMounted() instanceof AbstractHorse horse) {
         AttributeInstance speed = horse.getAttribute(Attributes.MOVEMENT_SPEED);
         if (speed != null) {
            speed.removeModifier(RIDER);
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      AIRBORNE.remove(event.getEntity().getUUID());
   }
}
