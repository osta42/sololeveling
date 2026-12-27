package com.sololeveling;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Light as down: what a hunter weighs near the Foundling Moon. The gate says so every tick; once it has not for half a second,
 * wherever the hunter then is, their own weight comes back by itself. Never saved with a hunter.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class GateB5Weight {
   /** What is taken off a hunter's weight when all is well. */
   static final double DOWN = -0.75;
   private static final ResourceLocation PULL = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_b5_pull"), JUMP = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_b5_jump");
   private static final Map<UUID, Long> SAID = new ConcurrentHashMap<>();

   private GateB5Weight() {
   }

   /** This hunter weighs so much less now ({@link #DOWN}, 0 for as usual); a heavy one cannot jump either. */
   static void set(ServerPlayer hunter, double less, boolean heavy) {
      SAID.put(hunter.getUUID(), hunter.level().getGameTime());
      put(hunter.getAttribute(Attributes.GRAVITY), PULL, heavy ? 0.6 : less);
      put(hunter.getAttribute(Attributes.JUMP_STRENGTH), JUMP, heavy ? -0.55 : 0);
      hunter.fallDistance = 0.0F;
   }

   private static void put(AttributeInstance attribute, ResourceLocation id, double amount) {
      if (attribute == null) {
         return;
      }
      AttributeModifier now = attribute.getModifier(id);
      if (now == null ? amount == 0 : now.amount() == amount) {
         return;
      }
      attribute.removeModifier(id);
      if (amount != 0) {
         attribute.addTransientModifier(new AttributeModifier(id, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      }
   }

   private static void back(ServerPlayer hunter) {
      put(hunter.getAttribute(Attributes.GRAVITY), PULL, 0);
      put(hunter.getAttribute(Attributes.JUMP_STRENGTH), JUMP, 0);
      hunter.fallDistance = 0.0F;
      SAID.remove(hunter.getUUID());
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!SAID.isEmpty() && event.getEntity() instanceof ServerPlayer hunter) {
         Long said = SAID.get(hunter.getUUID());
         // another world's clock may be behind this one's
         if (said != null && Math.abs(hunter.level().getGameTime() - said) > 10) {
            back(hunter);
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer hunter && SAID.containsKey(hunter.getUUID())) {
         back(hunter);
      }
   }
}
