package com.sololeveling;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Jobs (phase 4). At level 40 the hunter picks one of five jobs and takes its trial: 25 kills, two of them elites or
 * bosses. The job then stays for good (operators can change it with /system job).
 */
public final class Jobs {
   public static final int JOB_LEVEL = 40;
   public static final int TRIAL_KILLS = 25;
   public static final int TRIAL_ELITES = 2;

   public enum Job {
      NONE(0xFF7FA6C4, List.of()),
      /** Fast hands: longer combos. */
      BLADE_DANCER(0xFF7FE8FF, List.of(
         new Stat.Bonus("minecraft:generic.attack_speed", 0.10, Operation.ADD_MULTIPLIED_BASE),
         new Stat.Bonus("minecraft:generic.movement_speed", 0.05, Operation.ADD_MULTIPLIED_BASE))),
      /** Hits harder the closer to death. */
      BERSERKER(0xFFFF5C5C, List.of(
         new Stat.Bonus("minecraft:generic.attack_damage", 0.10, Operation.ADD_MULTIPLIED_BASE))),
      /** More mana, faster, and cheaper skills. */
      MAGE(0xFFB48CFF, List.of(
         new Stat.Bonus("spell_power:arcane", 0.10, Operation.ADD_MULTIPLIED_BASE),
         new Stat.Bonus("spell_power:fire", 0.10, Operation.ADD_MULTIPLIED_BASE),
         new Stat.Bonus("spell_power:frost", 0.10, Operation.ADD_MULTIPLIED_BASE),
         new Stat.Bonus("spell_power:healing", 0.10, Operation.ADD_MULTIPLIED_BASE),
         new Stat.Bonus("spell_power:lightning", 0.10, Operation.ADD_MULTIPLIED_BASE),
         new Stat.Bonus("spell_power:soul", 0.10, Operation.ADD_MULTIPLIED_BASE))),
      /** Arrows and bolts hit harder; light on the feet. */
      RANGER(0xFF8CE06A, List.of(
         new Stat.Bonus("minecraft:generic.movement_speed", 0.10, Operation.ADD_MULTIPLIED_BASE))),
      /** Armour and health. */
      GUARDIAN(0xFFFFD866, List.of(
         new Stat.Bonus("minecraft:generic.armor", 6.0, Operation.ADD_VALUE),
         new Stat.Bonus("minecraft:generic.max_health", 8.0, Operation.ADD_VALUE),
         new Stat.Bonus("minecraft:generic.knockback_resistance", 0.2, Operation.ADD_VALUE)));

      public final int color;
      public final List<Stat.Bonus> bonuses;

      Job(int color, List<Stat.Bonus> bonuses) {
         this.color = color;
         this.bonuses = bonuses;
      }

      public String id() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String key() {
         return "job.solo_leveling." + this.id();
      }
   }

   private Jobs() {
   }

   private static Job at(int ordinal) {
      Job[] jobs = Job.values();
      // a number past the list is the Summoner job, cut on 2026-12-17
      return ordinal < 0 || ordinal >= jobs.length ? Job.NONE : jobs[ordinal];
   }

   public static Job of(PlayerData data) {
      return at(data.num("job"));
   }

   /** The job whose trial is running, or NONE. */
   public static Job trial(PlayerData data) {
      return data.num("job.trial") == 1 ? at(data.num("job.pick")) : Job.NONE;
   }

   public static int trialKills(PlayerData data) {
      return Math.min(TRIAL_KILLS, data.num("job.kills"));
   }

   public static int trialElites(PlayerData data) {
      return Math.min(TRIAL_ELITES, data.num("job.elites"));
   }

   /** Extra combo hits the job allows. */
   public static int comboBonus(PlayerData data) {
      return of(data) == Job.BLADE_DANCER ? 2 : 0;
   }

   /** What the job does to a skill's mana cost. */
   public static float manaCostFactor(PlayerData data) {
      return of(data) == Job.MAGE ? 0.8F : 1.0F;
   }

   public static float maxManaFactor(PlayerData data) {
      return switch (of(data)) {
         case MAGE -> 1.25F;
         default -> 1.0F;
      };
   }

   public static float manaRegenFactor(PlayerData data) {
      return of(data) == Job.MAGE ? 1.5F : 1.0F;
   }

   /**
    * The Summoner job and its shades were cut on 2026-12-17. A hunter who held it, or was in its trial, is without a job
    * again and chooses anew; the roster is dropped. Returns true if anything was changed.
    */
   public static boolean retireSummoner(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      int jobs = Job.values().length;
      boolean held = data.num("job") >= jobs;
      boolean trying = data.num("job.pick") >= jobs;
      if (!held && !trying && !data.extra.contains("shades") && !data.extra.contains("shades.out")) {
         return false;
      }
      if (held) {
         data.num("job", 0);
      }
      if (trying) {
         data.num("job.pick", 0);
         data.num("job.trial", 0);
      }
      data.extra.remove("shades");
      data.extra.remove("shades.out");
      data.mana = Math.min(data.mana, Sys.maxMana(data));
      player.syncData(SoloLeveling.DATA);
      if ((held || trying) && data.level >= JOB_LEVEL) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.JOB_OPEN, 0, 0));
      }
      return true;
   }

   /** Starts the trial for a job. Only at level 40 or above, and only while the hunter has no job. */
   public static boolean beginTrial(ServerPlayer player, Job pick) {
      PlayerData data = Sys.data(player);
      if (pick == Job.NONE || data.level < JOB_LEVEL || of(data) != Job.NONE) {
         return false;
      }
      data.num("job.trial", 1);
      data.num("job.pick", pick.ordinal());
      data.num("job.kills", 0);
      data.num("job.elites", 0);
      player.syncData(SoloLeveling.DATA);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.JOB_TRIAL, pick.ordinal(), 0));
      return true;
   }

   static void onKill(ServerPlayer player, Events.Category category) {
      PlayerData data = Sys.data(player);
      Job pick = trial(data);
      if (pick == Job.NONE) {
         return;
      }
      data.add("job.kills", 1);
      if (category == Events.Category.ELITE || category == Events.Category.BOSS) {
         data.add("job.elites", 1);
      }
      if (trialKills(data) >= TRIAL_KILLS && trialElites(data) >= TRIAL_ELITES) {
         grant(player, pick);
      } else {
         player.syncData(SoloLeveling.DATA);
      }
   }

   /** Gives the job outright (trial passed, or the operator command). */
   public static void grant(ServerPlayer player, Job job) {
      PlayerData data = Sys.data(player);
      data.num("job", job.ordinal());
      data.num("job.trial", 0);
      apply(player);
      data.mana = Math.min(data.mana, Sys.maxMana(data));
      player.syncData(SoloLeveling.DATA);
      if (job != Job.NONE) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.JOB, job.ordinal(), 0));
      }
      // the job's own skills open with it (and another job's close)
      Skills.fillSlots(player, data.level, true);
      player.syncData(SoloLeveling.DATA);
   }

   private static ResourceLocation modifierId(ResourceLocation attribute) {
      return ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "job/" + attribute.getNamespace() + "/" + attribute.getPath());
   }

   /** Rewrites the job's attribute bonuses. Safe to call any time. */
   public static void apply(ServerPlayer player) {
      Job current = of(Sys.data(player));
      for (Job job : Job.values()) {
         for (Stat.Bonus bonus : job.bonuses) {
            ResourceLocation attributeId = ResourceLocation.parse(bonus.attribute());
            AttributeInstance instance = BuiltInRegistries.ATTRIBUTE.getHolder(attributeId).map(player::getAttribute).orElse(null);
            if (instance != null && job != current) {
               instance.removeModifier(modifierId(attributeId));
            }
         }
      }
      for (Stat.Bonus bonus : current.bonuses) {
         ResourceLocation attributeId = ResourceLocation.parse(bonus.attribute());
         AttributeInstance instance = BuiltInRegistries.ATTRIBUTE.getHolder(attributeId).map(player::getAttribute).orElse(null);
         if (instance != null) {
            instance.addOrReplacePermanentModifier(new AttributeModifier(modifierId(attributeId), bonus.perRank(), bonus.operation()));
         }
      }
      if (player.getHealth() > player.getMaxHealth()) {
         player.setHealth(player.getMaxHealth());
      }
   }

   /** The berserker's rage and the ranger's aim. */
   @SubscribeEvent
   public static void onHit(LivingIncomingDamageEvent event) {
      if (!(event.getSource().getEntity() instanceof ServerPlayer player) || event.getEntity() == player) {
         return;
      }
      Job job = of(Sys.data(player));
      if (job == Job.BERSERKER && event.getSource().getDirectEntity() == player) {
         float missing = 1.0F - Math.clamp(player.getHealth() / player.getMaxHealth(), 0.0F, 1.0F);
         event.setAmount(event.getAmount() * (1.0F + 0.25F * missing));
      } else if (job == Job.RANGER && event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
         event.setAmount(event.getAmount() * 1.15F);
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         retireSummoner(player);
         apply(player);
      }
   }

   @SubscribeEvent
   public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         apply(player);
      }
   }
}
