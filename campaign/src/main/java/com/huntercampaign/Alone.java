package com.huntercampaign;

import com.sololeveling.Floors;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/**
 * Chapters 6 to 8 are fought against what the other two mods have made for a group: the Lord in the dunes, the castle's six and the
 * floors below. While the story is there, and the hunter is alone, their blows weigh less and no fight is over in a moment. Nothing of
 * it is written into those creatures: with the story over, for two hunters together, or in any other world they are as they were.
 * Numbers and why: docs/campaign/FIGHTS.md.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Alone {
   /**
    * weighs: this much of every blow reaches the hunter. most: and never more than this share of a whole life. counts: this much of the
    * hunter's own blows. seconds: whoever would be done sooner than in this time is slowed down, the more so the stronger they are; 0: nobody.
    */
   record Rule(float weighs, float most, float counts, float seconds) {
   }

   private static final boolean OFF = "off".equals(System.getenv("FIGHTS_ALONE"));
   private static final Map<String, Rule> RULES = Map.ofEntries(
      Map.entry("vael", new Rule(0.32F, 0.24F, 1.0F, 240.0F)),
      Map.entry("boss.0", new Rule(0.15F, 0.16F, 1.0F, 300.0F)),
      Map.entry("boss.1", new Rule(0.12F, 0.13F, 1.0F, 300.0F)),
      Map.entry("boss.2", new Rule(0.22F, 0.24F, 1.0F, 300.0F)),
      Map.entry("boss.3", new Rule(0.22F, 0.24F, 1.0F, 300.0F)),
      Map.entry("boss.4", new Rule(0.16F, 0.17F, 1.0F, 300.0F)),
      Map.entry("boss.5", new Rule(0.20F, 0.24F, 1.0F, 300.0F)),
      Map.entry("floor.1", new Rule(0.75F, 0.35F, 1.0F, 0.0F)),
      Map.entry("floor.5", new Rule(0.34F, 0.22F, 2.1F, 0.0F)),
      Map.entry("floor.10", new Rule(0.25F, 0.22F, 1.2F, 0.0F)),
      Map.entry("floor.12", new Rule(0.45F, 0.28F, 1.9F, 0.0F)),
      Map.entry("floor.15", new Rule(0.38F, 0.26F, 2.0F, 0.0F)),
      Map.entry("floor.18", new Rule(0.60F, 0.32F, 2.2F, 0.0F)),
      Map.entry("floor.19", new Rule(0.50F, 0.30F, 2.2F, 0.0F)),
      Map.entry("floor.20", new Rule(0.20F, 0.12F, 2.0F, 0.0F)));


   /** Another hunter this near, and it is no fight for one. */
   private static final double COMPANY = 96.0;
   /** What is over the pace counts by this power: one who is twice as strong is still a third quicker. */
   private static final double STRONGER = 0.6;
   /** With each fall after the second the hunter's own blows count for so much more, eight times at most. */
   private static final float SHORTER = 0.7F;



   /** What a foe has lost lately, as shares of its life: it fades within some seconds. */
   private static final class Pace {
      long at;
      double lately;
   }

   private static final Map<Mob, Pace> PACES = new WeakHashMap<>();

   private Alone() {
   }

   /** Which fight of the last chapters this is; empty for any other. */
   public static boolean weighs(ServerPlayer hunter, Mob foe) {
      return rule(hunter, foe) != null;
   }

   static String fight(ServerPlayer hunter, Mob foe) {
      String step = Steps.now(hunter);
      if (!step.startsWith("c6_") && !step.startsWith("c7_") && !step.startsWith("c8_")) {
         return "";
      }
      int floor = Floors.floor(hunter);
      if (floor > 0) {
         return step.startsWith("c8_") && foe.level() == hunter.level() ? "floor." + floor : "";
      }
      if (BuiltInRegistries.ENTITY_TYPE.getKey(foe.getType()).toString().equals("solo_leveling:ava_lord")) {
         return "vael";
      }
      for (String tag : foe.getTags()) {
         if (tag.startsWith("hc_citadel_boss_")) {
            return "boss." + tag.substring("hc_citadel_boss_".length());
         }
      }
      return "";
   }

   private static Rule rule(ServerPlayer hunter, Mob foe) {
      if (OFF || foe.getTags().contains("hc_citadel_again")) {
         return null;
      }
      Rule rule = RULES.get(fight(hunter, foe));
      return rule == null || hunter.serverLevel().players().stream().anyMatch(one -> one != hunter && !one.isSpectator() && one.distanceToSqr(hunter) < COMPANY * COMPANY) ? null : rule;
   }

   /** After armour, shields of the class and all the other mods have had their say. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDamage(LivingDamageEvent.Pre event) {
      weigh(event);
      if (!OFF) {
         last(event);
      }
   }

   /**
    * A creature that came into the world Regenerating mends 1.5% of its life every second: on an elite of the Descent that is more than
    * one hunter can strike off it, and the floor could not be won. Here it mends a tenth of that.
    */
   @SubscribeEvent
   public static void onHeal(net.neoforged.neoforge.event.entity.living.LivingHealEvent event) {
      if (event.getEntity() instanceof Mob foe && !foe.level().isClientSide && com.sololeveling.Affixes.has(foe, com.sololeveling.Affixes.Affix.REGENERATING)
         && foe.level().getNearestPlayer(foe, COMPANY) instanceof ServerPlayer hunter && rule(hunter, foe) != null) {
         event.setAmount(event.getAmount() * 0.1F);
      }
   }

   private static void weigh(LivingDamageEvent.Pre event) {

      if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      if (event.getEntity() instanceof ServerPlayer hunter && event.getSource().getEntity() instanceof Mob foe) {
         Rule rule = rule(hunter, foe);
         if (rule != null) {
            event.setNewDamage(Math.min(event.getNewDamage() * rule.weighs, hunter.getMaxHealth() * rule.most) * (1.0F - 0.85F * lacks(hunter)) * (1.0F - Ease.EACH * Ease.of(hunter)));
         }
      } else if (event.getEntity() instanceof Mob foe && event.getSource().getEntity() instanceof ServerPlayer hunter) {
         Rule rule = rule(hunter, foe);
         if (rule != null) {
            float eased = 1.0F + SHORTER * Math.clamp(Ease.falls(hunter) - Ease.FREE, 0, 8); // these begin again whole after a fall: lighter blows alone would not end them
            event.setNewDamage(lands(foe, event.getNewDamage() * rule.counts * (1.0F + 7.0F * lacks(hunter)) * eased, rule.seconds / eased));
         }
      }
   }

   /** A fall in one of these fights counts for the easing like any other of the story. On the floors afterTick counts: there the Descent is first. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
      if (!OFF && event.getEntity() instanceof ServerPlayer hunter && Floors.floor(hunter) == 0 && event.getSource().getEntity() instanceof Mob foe && !fight(hunter, foe).isEmpty()) {
         Ease.fell(hunter);
      }
   }

   /** Blows that end it on a floor of the Descent, until the end of this tick. */
   private static final Map<ServerPlayer, net.minecraft.world.damagesource.DamageSource> DUE = new java.util.LinkedHashMap<>();
   private static boolean falling;

   /**
    * Down there whoever falls is in another world the same moment, and Solo Leveling's blows that strike everybody round a place
    * (Fight.burst) are still going through the list of players of this one: alone, that stopped the whole game until Solo Leveling 2.93.4. So the last blow
    * leaves a breath of life, and the fall comes when the tick is over.
    */
   private static void last(LivingDamageEvent.Pre event) {

      if (!falling && event.getEntity() instanceof ServerPlayer hunter && Floors.floor(hunter) > 0 && Steps.now(hunter).startsWith("c8_") && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
         && event.getNewDamage() >= hunter.getHealth() && hunter.isAlive()) {
         event.setNewDamage(Math.max(0.0F, hunter.getHealth() - 0.5F));
         DUE.put(hunter, event.getSource());
      }
   }

   @SubscribeEvent
   public static void afterTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
      if (DUE.isEmpty()) {
         return;
      }
      var due = Map.copyOf(DUE);
      DUE.clear();
      due.forEach((hunter, source) -> {
         if (!hunter.isAlive() || hunter.isRemoved() || Floors.floor(hunter) == 0) {
            return;
         }
         falling = true;
         try {
            if (hunter.isHolding(net.minecraft.world.item.Items.TOTEM_OF_UNDYING)) {
               hunter.invulnerableTime = 0;
               hunter.hurt(source, hunter.getMaxHealth() * 20.0F);
            } else {
               if (!OFF) {
                  Ease.fell(hunter);
               }
               hunter.setHealth(0.0F);
               hunter.die(source);

            }
         } finally {
            falling = false;
         }
      });
   }

   /**
    * 0 for a hunter with a class and a set such as the castle's chests hold, 1 for one with neither: the story gives no gear on the way
    * and lets everybody say no to the class trial, and they have to come through as well.
    */
   private static float lacks(ServerPlayer hunter) {
      boolean job = com.sololeveling.Jobs.of(com.sololeveling.Sys.data(hunter)) != com.sololeveling.Jobs.Job.NONE;
      return 1.0F - (job ? 0.5F : 0.0F) - 0.5F * Math.min(1.0F, hunter.getArmorValue() / 30.0F);
   }

   private static float lands(

Mob foe, float blow, float seconds) {
      if (seconds <= 0.0F || blow <= 0.0F) {
         return blow;
      }
      Pace pace = PACES.computeIfAbsent(foe, k -> new Pace());
      long now = foe.level().getGameTime();
      pace.lately *= Math.exp((pace.at - now) / 160.0); // eight seconds
      pace.at = now;
      pace.lately += blow / foe.getMaxHealth();
      double over = pace.lately / 8.0 * seconds;
      return over <= 1.0 ? blow : (float)(blow * Math.pow(over, -STRONGER));
   }
}
