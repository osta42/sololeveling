package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Combat feedback (look and feel 2, owner's quiz 2026-12-20): every hit a hunter lands is sent to them as a damage
 * number (white, gold for crits, the skill's colour for skill damage, big cyan on a staggered enemy), and to party
 * members nearby, dimmer. A boss's heavy blow on a hunter shakes their camera a little.
 */
public final class Feedback {
   /** Party members this close see each other's numbers. */
   static final double PARTY_RANGE = 48.0;
   /** A boss blow this share of a hunter's health or more shakes the camera. */
   static final float HEAVY_SHARE = 0.15F;
   private static final Map<UUID, Long> CRITS = new HashMap<>();
   /** The colour of the skill whose damage is being dealt right now (set by {@link Skills#hurt}), 0 outside it. */
   static int skillColour;

   private Feedback() {
   }

   @SubscribeEvent
   public static void onCrit(CriticalHitEvent event) {
      if (event.isCriticalHit() && event.getEntity() instanceof ServerPlayer player) {
         CRITS.put(player.getUUID(), player.level().getGameTime());
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDamaged(LivingDamageEvent.Post event) {
      float amount = event.getNewDamage();
      LivingEntity victim = event.getEntity();
      if (amount <= 0.0F) {
         return;
      }
      if (event.getSource().getEntity() instanceof ServerPlayer player && victim != player) {
         int kind;
         int colour = 0;
         if (Combat.struckNow(victim)) {
            kind = Net.Hit.STAGGERED;
         } else if (Mastery.skillDamage) {
            kind = Net.Hit.SKILL;
            colour = skillColour == 0 ? 0x4FD8FF : skillColour;
         } else if (Spells.now() != null && Spells.now().spell() != null) {
            // a spell's number is in its element's colour
            kind = Net.Hit.SKILL;
            colour = Spells.now().spell().element().color;
         } else if (event.getSource().getDirectEntity() == player && CRITS.getOrDefault(player.getUUID(), -1L) == player.level().getGameTime()) {
            kind = Net.Hit.CRIT;
         } else {
            kind = Net.Hit.NORMAL;
         }
         PacketDistributor.sendToPlayer(player, new Net.Hit(victim.getId(), amount, kind, colour));
         Party.Group group = Party.of(player);
         if (group != null) {
            for (ServerPlayer member : Party.online(group)) {
               if (member != player && member.level() == player.level() && member.distanceToSqr(victim) < PARTY_RANGE * PARTY_RANGE) {
                  PacketDistributor.sendToPlayer(member, new Net.Hit(victim.getId(), amount, kind | Net.Hit.PARTY, colour));
               }
            }
         }
      }
      // a boss's heavy blow shakes the hunter's camera
      if (victim instanceof ServerPlayer hunter && event.getSource().getEntity() instanceof LivingEntity attacker && attacker != hunter
         && (BossCombat.of(attacker) != null || Families.boss(attacker.getType())) && amount >= hunter.getMaxHealth() * HEAVY_SHARE) {
         PacketDistributor.sendToPlayer(hunter, new Net.SystemMessage(Net.SystemMessage.SHAKE, 8, 0));
      }
   }
}
