package com.sololeveling;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Passive skills (phase 3): nobody picks them; the System grants them for what the hunter lives through. Three levels each. */
public final class Passives {
   public enum Passive {
      /** Poison and wither damage taken: each level takes 15% off it. */
      ANTIVENOM(40, 150, 400),
      /** Blocks sprinted: each level adds 2% movement speed. */
      FLEET(3000, 12000, 40000),
      /** Hits survived under a quarter health: each level takes 5% off damage while under half health. */
      TENACITY(10, 40, 120),
      /** Fire damage taken: each level takes 15% off it. */
      EMBERSKIN(60, 250, 700);

      public final int[] thresholds;

      Passive(int... thresholds) {
         this.thresholds = thresholds;
      }

      public String id() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String key() {
         return "passive.solo_leveling." + this.id();
      }
   }

   public static final int MAX_LEVEL = 3;
   private static final ResourceLocation FLEET_SPEED = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "passive/fleet");
   /** Where each player stood last tick, and the fraction of a block not yet counted. */
   private static final Map<UUID, double[]> LAST = new HashMap<>();

   private Passives() {
   }

   public static int progress(PlayerData data, Passive passive) {
      return data.num("passive." + passive.id());
   }

   public static int level(PlayerData data, Passive passive) {
      int progress = progress(data, passive);
      int level = 0;
      while (level < MAX_LEVEL && progress >= passive.thresholds[level]) {
         level++;
      }
      return level;
   }

   /** Counts towards a passive and announces a new level. */
   public static void advance(ServerPlayer player, Passive passive, int amount) {
      PlayerData data = Sys.data(player);
      int before = level(data, passive);
      if (before >= MAX_LEVEL || amount <= 0) {
         return;
      }
      data.add("passive." + passive.id(), amount);
      int after = level(data, passive);
      if (after > before) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.PASSIVE_UP, passive.ordinal(), after));
         apply(player);
         player.syncData(SoloLeveling.DATA);
      }
   }

   /** Fleet's speed bonus. */
   public static void apply(ServerPlayer player) {
      AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
      if (speed == null) {
         return;
      }
      int level = level(Sys.data(player), Passive.FLEET);
      if (level > 0) {
         speed.addOrReplacePermanentModifier(new AttributeModifier(FLEET_SPEED, 0.02 * level, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
      } else {
         speed.removeModifier(FLEET_SPEED);
      }
   }

   private static boolean poison(ServerPlayer player, DamageSource source) {
      return source.is(DamageTypes.WITHER) || source.is(DamageTypes.MAGIC) && player.hasEffect(MobEffects.POISON);
   }

   /** What a passive takes off incoming damage. */
   @SubscribeEvent(priority = EventPriority.LOW)
   public static void onIncoming(LivingIncomingDamageEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      PlayerData data = Sys.data(player);
      float factor = 1.0F;
      if (poison(player, event.getSource())) {
         factor -= 0.15F * level(data, Passive.ANTIVENOM);
      } else if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
         factor -= 0.15F * level(data, Passive.EMBERSKIN);
      }
      if (player.getHealth() < player.getMaxHealth() * 0.5F) {
         factor -= 0.05F * level(data, Passive.TENACITY);
      }
      if (factor < 1.0F) {
         event.setAmount(event.getAmount() * Math.max(0.1F, factor));
      }
   }

   /** What the hunter lived through counts towards the matching passive. */
   @SubscribeEvent
   public static void onDamaged(LivingDamageEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive() || event.getNewDamage() <= 0.0F) {
         return;
      }
      int amount = Math.max(1, Math.round(event.getNewDamage()));
      if (poison(player, event.getSource())) {
         advance(player, Passive.ANTIVENOM, amount);
      } else if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
         advance(player, Passive.EMBERSKIN, amount);
      }
      if (player.getHealth() < player.getMaxHealth() * 0.25F) {
         advance(player, Passive.TENACITY, 1);
      }
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      Vec3 pos = player.position();
      double[] last = LAST.computeIfAbsent(player.getUUID(), id -> new double[]{pos.x, pos.z, 0.0});
      double moved = Math.sqrt((pos.x - last[0]) * (pos.x - last[0]) + (pos.z - last[1]) * (pos.z - last[1]));
      last[0] = pos.x;
      last[1] = pos.z;
      // a teleport is not a run
      if (player.isSprinting() && player.onGround() && moved < 2.0) {
         last[2] += moved;
         if (last[2] >= 1.0) {
            int blocks = (int)last[2];
            last[2] -= blocks;
            advance(player, Passive.FLEET, blocks);
            Quests.onRun(player, blocks);
         }
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         apply(player);
      }
   }

   @SubscribeEvent
   public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         apply(player);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      LAST.remove(event.getEntity().getUUID());
   }
}
