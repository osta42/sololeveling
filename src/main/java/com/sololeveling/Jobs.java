package com.sololeveling;

import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Jobs (phase 4). At level 40 the hunter picks one of five jobs and takes its trial: 25 kills, two of them elites or
 * bosses. The job stays until a Job Change Rune opens another's trial (operators can change it with /system job).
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
      /** A glass cannon: more mana, faster, cheaper skills and by far the strongest magic; less health, and blows up close hurt more. */
      MAGE(0xFFB48CFF, Stat.schools(0.10, List.of(
         new Stat.Bonus("minecraft:generic.max_health", -0.20, Operation.ADD_MULTIPLIED_TOTAL)))),
      /** Arrows and bolts hit harder; light on the feet. */
      RANGER(0xFF8CE06A, List.of(
         new Stat.Bonus("ranged_weapon:haste", 0.30, Operation.ADD_MULTIPLIED_BASE),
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
   /** A Job Change Rune is absorbed and the new job not won yet. The old one stays until its successor's trial is passed. */
   public static boolean changing(PlayerData data) {
      return of(data) != Job.NONE && data.num("job.change") == 1;
   }

   /** Absorbs a Job Change Rune (owner, 2026-12-24: "We can make a job change rune"). False if there is no job to change or one is absorbed already. */
   public static boolean absorbChange(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (of(data) == Job.NONE || changing(data)) {
         return false;
      }
      data.num("job.change", 1);
      player.syncData(SoloLeveling.DATA);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.JOB_OPEN, 0, 0));
      return true;
   }

   public static boolean beginTrial(ServerPlayer player, Job pick) {
      PlayerData data = Sys.data(player);
      if (pick == Job.NONE || data.level < JOB_LEVEL || of(data) != Job.NONE && (!changing(data) || pick == of(data))) {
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
      data.num("job.change", 0);
      data.num("job.trial", 0);
      apply(player);
      ClassKit.jobChanged(player);
      data.mana = Math.min(data.mana, Sys.maxMana(data));
      player.syncData(SoloLeveling.DATA);
      if (job != Job.NONE) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.JOB, job.ordinal(), 0));
         Fx.ascend(player, job.color & 0xFFFFFF, Fx.Rise.JOB);
         if (job == Job.MAGE) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("path.solo_leveling.open").withStyle(net.minecraft.ChatFormatting.AQUA));
         }
      }
      // the job's own skills open with it (and another job's close)
      // a hunter who comes back to a job finds its skills in the free slots again
      for (Skills.Skill skill : Skills.Skill.values()) {
         if (skill.source == Skills.Source.JOB && skill.job == job) {
            data.num("auto." + skill.id(), 0);
         }
      }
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

   // ---------------------------------------------------------------- fighting styles

   /**
    * Blades, bows and magic. A job fights in one of them and is poor at the others (owner, 2026-12-24: "I don't want you
    * to be able to ... be like a mage that can also just pull out an OP sword and start swinging"). Without a job every
    * style is open.
    */
   public enum Style {
      MELEE, BOW, MAGIC
   }

   /** What is left of a hunter's damage outside their job's style. */
   public static final float OFF_STYLE = 0.4F;
   /** The spell mods' damage for anyone: a cast takes time and a rune stone, a swing neither. */
   public static final float SPELL = 2.0F;
   /** On top of that for a Mage, at least: how much more is each spell's own, see {@link Spells.Spell#factor}. */
   public static final float MAGE_SPELL = 1.75F;
   /** A Skyforged bow with Power X and 100 Perception does 1,000 to 2,000 a full draw on a creature of the hunter's level (owner, 2026-12-26). */
   public static final float RANGER_BOW = 3.0F;
   /** What a creature's blow at arm's length does to a Mage. */
   public static final float MAGE_CLOSE = 1.25F;

   private static final TagKey<DamageType> SPELLS = TagKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("spell_power", "all"));
   private static final ResourceKey<DamageType> HEALING = ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("spell_power", "healing"));

   public static Style styleOf(Job job) {
      return switch (job) {
         case MAGE -> Style.MAGIC;
         case RANGER -> Style.BOW;
         case NONE -> null;
         default -> Style.MELEE;
      };
   }

   /** What the job makes of damage in this style. Holy spells belong to the Guardian as well: that is the paladin's way. */
   public static float styleFactor(Job job, Style style, boolean holy) {
      Style own = styleOf(job);
      if (own == null) {
         return 1.0F;
      }
      if (own != style) {
         return holy && job == Job.GUARDIAN ? 1.0F : OFF_STYLE;
      }
      return job == Job.RANGER ? RANGER_BOW : 1.0F;
   }

   /** The style of a blow a hunter landed. */
   private static Style style(ServerPlayer player, DamageSource source) {
      if (source.is(SPELLS) || source.is(DamageTypes.INDIRECT_MAGIC) && StaffPower.staff(player) > 0.0F) {
         return Style.MAGIC;
      }
      Mastery.Weapon main = Mastery.of(player.getMainHandItem());
      if (main == Mastery.Weapon.STAFF) {
         main = null;
      }
      if (bow(main) || source.is(DamageTypeTags.IS_PROJECTILE) && (main == null || bow(Mastery.of(player.getOffhandItem())))) {
         return Style.BOW;
      }
      return Style.MELEE;
   }

   /** Whether a Mage's magic did this: a spell, their staff or one of their skills, on either path. A sword in a Mage's hand is not. */
   static boolean mageDamage(DamageSource source) {
      return source.getEntity() instanceof ServerPlayer player && of(Sys.data(player)) == Job.MAGE && (Mastery.skillDamage || style(player, source) == Style.MAGIC);
   }

   private static boolean bow(Mastery.Weapon weapon) {
      return weapon == Mastery.Weapon.BOW || weapon == Mastery.Weapon.CROSSBOW;
   }

   /** The damage of a full draw of the bow or crossbow in hand, with Perception in it; 0 without one. */
   static float bowPower(ServerPlayer player) {
      if (!bow(Mastery.of(player.getMainHandItem())) && !bow(Mastery.of(player.getOffhandItem()))) {
         return 0.0F;
      }
      AttributeInstance ranged = BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse("ranged_weapon:damage")).map(player::getAttribute).orElse(null);
      // without the ranged weapon mod: a plain bow's 6, grown as the attribute would be
      return ranged != null ? (float)ranged.getValue() : 6.0F * (1.0F + (float)(Stat.MIGHT * Stat.counted(Sys.data(player).rank(Stat.PERCEPTION))));
   }

   /**
    * What the skills of blows (Rending Leap, Sundering Line, Cinderfall...) grow with: a blade for the melee jobs, the staff
    * for a Mage, the bow for a Ranger, so a general skill is worth the same to each. Without a job, the best in hand.
    */
   static float power(ServerPlayer player) {
      float blade = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      Style own = styleOf(of(Sys.data(player)));
      if (own == null) {
         return Math.max(blade, Math.max(StaffPower.of(player), bowPower(player)));
      }
      return switch (own) {
         case MAGIC -> StaffPower.of(player);
         case BOW -> bowPower(player);
         case MELEE -> blade;
      };
   }

   /** The fighting styles, the berserker's rage, and the Mage's frailty. */
   @SubscribeEvent
   public static void onHit(LivingIncomingDamageEvent event) {
      DamageSource source = event.getSource();
      if (event.getEntity() instanceof ServerPlayer victim && of(Sys.data(victim)) == Job.MAGE && source.getEntity() instanceof Mob mob
         && source.getDirectEntity() == mob && !source.is(DamageTypeTags.IS_PROJECTILE)) {
         event.setAmount(event.getAmount() * MAGE_CLOSE);
      }
      if (!(source.getEntity() instanceof ServerPlayer player) || event.getEntity() == player) {
         return;
      }
      PlayerData data = Sys.data(player);
      Job job = of(data);
      // skills carry their own strength, and are the job's already
      if (!Mastery.skillDamage) {
         Style style = style(player, source);
         boolean spell = source.is(SPELLS);
         float factor = styleFactor(job, style, spell && source.is(HEALING));
         if (spell) {
            factor *= SPELL * (job == Job.MAGE ? Spells.mageFactor() * (Mage.overchannelled(data) ? MageNumbers.OVERCHANNEL_DAMAGE : 1.0F) : 1.0F);
         } else if (style == Style.MAGIC) {
            // a Silent Gear staff knows nothing of Intelligence
            factor *= StaffPower.factor(job, data.rank(Stat.INTELLIGENCE)) * (job == Job.MAGE ? MageNumbers.STAFF_BOLT : 1.0F);
         }
         event.setAmount(event.getAmount() * factor);
      } else if (Mage.overchannels(Skills.striking) && Mage.overchannelled(data)) {
         event.setAmount(event.getAmount() * MageNumbers.OVERCHANNEL_DAMAGE);
      }
      if (job == Job.MAGE) {
         if (Mastery.skillDamage) {
            event.setAmount(event.getAmount() * MageNumbers.skill(Skills.striking));
         }
         // element marks are a share of a blow that is lowered already, and keep their own amount (MoreSkills.settle)
         event.setAmount(event.getAmount() * MageNumbers.DAMAGE);
      }
      if (Support.is(data)) {
         event.setAmount(event.getAmount() * MageNumbers.SUPPORT_DAMAGE);
      }
      if (job == Job.BERSERKER && source.getDirectEntity() == player) {
         float missing = 1.0F - Math.clamp(player.getHealth() / player.getMaxHealth(), 0.0F, 1.0F);
         event.setAmount(event.getAmount() * (1.0F + 0.25F * missing));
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
