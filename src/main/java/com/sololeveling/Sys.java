package com.sololeveling;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.neoforged.neoforge.network.PacketDistributor;

/** The System's rules: levels, points, stats and mana. Server side unless noted. */
public final class Sys {
   /** A line above the hotbar. */
   public static void overlay(Player player, net.minecraft.network.chat.Component text) {
      player.displayClientMessage(text, true);
   }

   public static final int MAX_LEVEL = 999;
   /** Up to here a level is reachable by steady play; past it every level costs {@link #STEEP_GROWTH} times the last. */
   public static final int SOFT_CAP = 100;
   public static final double STEEP_GROWTH = 1.03;
   /** Stat points a level gives at first; every fourth level the gift grows by one: 5 at level 1, 11 at 24, 30 at 100. */
   public static final int POINTS_PER_LEVEL = 5, POINTS_GROW_EVERY = 4;

   private Sys() {
   }

   /** The stat points reaching this level gives. */
   public static int pointsFor(int level) {
      return POINTS_PER_LEVEL + level / POINTS_GROW_EVERY;
   }

   /** All the stat points a hunter of this level has had from levels: 53 at 9, 1,725 at 100, and at 117 the 2,250 that fill every stat. */
   public static int pointsAt(int level) {
      int points = 0;
      for (int i = 1; i <= level; i++) {
         points += pointsFor(i);
      }
      return points;
   }

   public static PlayerData data(Player player) {
      return player.getData(SoloLeveling.DATA);
   }

   /**
    * XP needed to finish {@code level}. Grows as level^1.5 up to 50, then by a flat 60 a level to 100. Past 100 each level
    * costs 3% more than the one before, which is the natural limit: level 200 costs 19 times level 100, level 300 about
    * 370 times, and the last levels more than anyone will ever earn.
    */
   public static long xpForLevel(int level) {
      int steady = Math.min(level, SOFT_CAP);
      double base = 100.0 + 20.0 * Math.pow(Math.min(steady, 50), 1.5) + 60.0 * Math.max(steady - 50, 0);
      return Math.round(base * Math.pow(STEEP_GROWTH, Math.max(0, level - SOFT_CAP)));
   }

   /**
    * The level's XP need as rewards measure it (a boss's share, the daily quest, a gate, a Spire floor). It grows with the
    * level past the soft cap too (owner's balance quiz, 2026-12-20: "rewards keep growing"), so quests and bosses stay
    * worth about the same share of a level at any level; only monster kills, capped at 100 XP, fall behind.
    */
   public static long rewardBasis(int level) {
      return xpForLevel(level);
   }

   /** The hunter's rank. */
   public static Rank rank(PlayerData data) {
      // held ranks are stored once trials exist; before the first login they follow the level
      if (data.num("rank.set") == 1) {
         return Rank.values()[Math.clamp(data.num("rank"), 0, Rank.values().length - 1)];
      }
      return Rank.of(data.level);
   }

   public static float maxMana(PlayerData data) {
      return (100.0F + 2.0F * data.level + Stat.MANA_PER_INT * (float)Stat.counted(data.rank(Stat.INTELLIGENCE))) * Jobs.maxManaFactor(data);
   }

   /** Gives XP, levelling up as often as it takes. Returns the XP actually added. */
   public static long addXp(ServerPlayer player, long amount) {
      return addXp(player, amount, true);
   }

   /**
    * Gives XP. Not boosted, it gives exactly the amount: the quest book's rewards (/system xp) are flat by the owner's
    * pick of 2026-12-21, so a meal or a night at home does not change what a quest pays.
    */
   public static long addXp(ServerPlayer player, long amount, boolean boosted) {
      PlayerData data = data(player);
      if (amount <= 0L || data.level >= MAX_LEVEL) {
         return 0L;
      }
      if (boosted) {
         amount = Meals.boosted(data, player.level().getGameTime(), amount);
         amount = Home.boosted(data, player.level().getGameTime(), amount);
      }
      data.xp += amount;
      int before = data.level;
      while (data.level < MAX_LEVEL && data.xp >= xpForLevel(data.level)) {
         data.xp -= xpForLevel(data.level);
         data.level++;
         data.points += pointsFor(data.level);
      }
      if (data.level >= MAX_LEVEL) {
         data.xp = 0L;
      }
      if (data.level > before) {
         onLevelsGained(player, data, before);
      }
      player.syncData(SoloLeveling.DATA);
      return amount;
   }

   private static void onLevelsGained(ServerPlayer player, PlayerData data, int before) {
      data.mana = maxMana(data);
      player.setHealth(player.getMaxHealth());
      // the level-up box first, then what the new levels opened (skills, the job)
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.LEVEL_UP, data.level, pointsAt(data.level) - pointsAt(before)));
      Fx.ascend(player, 0x4FD8FF, Fx.Rise.LEVEL);
      Skills.fillSlots(player, before);
      PuffishLink.sync(player);
      if (before < Jobs.JOB_LEVEL && data.level >= Jobs.JOB_LEVEL && Jobs.of(data) == Jobs.Job.NONE) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.JOB_OPEN, 0, 0));
      }
      Rank next = Trials.next(data);
      if (next != null && before < next.level) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.TRIAL_OPEN, next.ordinal(), 0));
      }
   }

   /** Sets the level outright (command and migration). Stats are kept; points are recomputed from the level. */
   public static void setLevel(ServerPlayer player, int level) {
      PlayerData data = data(player);
      data.level = Math.clamp(level, 1, MAX_LEVEL);
      data.xp = 0L;
      data.points = Math.max(0, pointsAt(data.level) - spent(data));
      // set by command or migration, the rank comes with the level: no trial
      data.num("rank", Rank.of(data.level).ordinal());
      data.num("rank.set", 1);
      data.mana = Math.min(data.mana, maxMana(data));
      player.syncData(SoloLeveling.DATA);
   }

   /** Points already spent on stats. */
   public static int spent(PlayerData data) {
      int spent = 0;
      for (int rank : data.stats) {
         for (int r = 0; r < rank; r++) {
            spent += Stat.cost(r);
         }
      }
      return spent;
   }

   /** Spends points on up to {@code ranks} ranks of a stat. Returns how many ranks were bought. */
   public static int allocate(ServerPlayer player, Stat stat, int ranks) {
      PlayerData data = data(player);
      int bought = 0;
      while (bought < ranks && data.rank(stat) < stat.limit() && data.points >= Stat.cost(data.rank(stat))) {
         data.points -= Stat.cost(data.rank(stat));
         data.stats[stat.ordinal()]++;
         bought++;
      }
      if (bought > 0) {
         applyAttributes(player);
         player.syncData(SoloLeveling.DATA);
      }
      return bought;
   }

   /** Which stat prices a hunter's ranks were bought at: 3 is 100 ranks at 3-4-5-6 (2.52.0), 2 the same for 60 ranks, anything less the old 1-2-3-4. */
   public static final int STAT_PRICES = 3;

   /**
    * Once per hunter after the 2.34.0 repricing: ranks bought at the old prices are refunded in full, so every hunter
    * spends at the new ones. From the prices of 2.34.0 a hunter also gets what their levels would have given since 2.52.0, and
    * keeps the points that quests and trials paid. A hunter with nothing bought is only marked. Returns whether points were refunded.
    */
   public static boolean repriceStats(ServerPlayer player) {
      PlayerData data = data(player);
      if (data.num("stats.prices") >= STAT_PRICES) {
         return false;
      }
      boolean recent = data.num("stats.prices") == 2;
      data.num("stats.prices", STAT_PRICES);
      if (recent) {
         int back = data.points + pointsAt(data.level) - data.level * POINTS_PER_LEVEL;
         for (int rank : data.stats) {
            for (int r = 0; r < rank; r++) {
               back += r / 15 + 3;
            }
         }
         respec(player);
         data.points = Math.max(data.points, back);
         player.syncData(SoloLeveling.DATA);
         player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("system.solo_leveling.stats_repriced", data.points)
            .withStyle(net.minecraft.ChatFormatting.AQUA));
         return true;
      }
      if (java.util.Arrays.stream(data.stats).allMatch(rank -> rank == 0)) {
         data.points = Math.max(data.points, pointsAt(data.level));
         player.syncData(SoloLeveling.DATA);
         return false;
      }
      respec(player);
      player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("system.solo_leveling.stats_repriced", data.points)
         .withStyle(net.minecraft.ChatFormatting.AQUA));
      return true;
   }

   /** Refunds every stat rank at today's prices, points from quests and trials included. */
   public static void refund(ServerPlayer player) {
      PlayerData data = data(player);
      int all = data.points + spent(data);
      respec(player);
      data.points = Math.max(data.points, all);
      player.syncData(SoloLeveling.DATA);
   }

   /** Takes every stat rank back and leaves the points the level gives. */
   public static void respec(ServerPlayer player) {
      PlayerData data = data(player);
      java.util.Arrays.fill(data.stats, 0);
      data.points = pointsAt(data.level);
      applyAttributes(player);
      player.syncData(SoloLeveling.DATA);
   }

   /** Rewrites the player's stat modifiers from their ranks. Safe to call any time. */
   public static void applyAttributes(Player player) {
      PlayerData data = data(player);
      for (Stat stat : Stat.values()) {
         int rank = data.rank(stat);
         for (Stat.Bonus bonus : stat.bonuses) {
            ResourceLocation attributeId = ResourceLocation.parse(bonus.attribute());
            AttributeInstance instance = BuiltInRegistries.ATTRIBUTE.getHolder(attributeId).map(player::getAttribute).orElse(null);
            if (instance == null) {
               continue;
            }
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "stat/" + attributeId.getNamespace() + "/" + attributeId.getPath());
            if (rank > 0) {
               instance.addOrReplacePermanentModifier(new AttributeModifier(id, stat.given(bonus, rank), bonus.operation()));
            } else {
               instance.removeModifier(id);
            }
         }
      }
      slow(player, "stat/minecraft/generic.movement_speed");
      slow(player, "gear_grade/minecraft/generic.movement_speed");
      if (player.getHealth() > player.getMaxHealth()) {
         player.setHealth(player.getMaxHealth());
      }
      data.mana = Math.min(data.mana, maxMana(data));
   }

   /** Agility gave walking speed until 2.50.0, and the game keeps such a bonus with the hunter: taken off again. */
   static void slow(Player player, String id) {
      AttributeInstance speed = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
      if (speed != null) {
         speed.removeModifier(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, id));
      }
   }

   /**
    * First login under 2.0: 1.0.2 mirrored each player's level into the scoreboard objective {@code sl.level}.
    * Take the level from there and hand back every point to spend in the new window.
    */
   public static void migrate(ServerPlayer player) {
      PlayerData data = data(player);
      if (data.migrated) {
         return;
      }
      data.migrated = true;
      Objective objective = player.level().getScoreboard().getObjective("sl.level");
      if (objective != null) {
         ReadOnlyScoreInfo score = player.level().getScoreboard().getPlayerScoreInfo(player, objective);
         if (score != null && score.value() > data.level) {
            setLevel(player, score.value());
            PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.MIGRATED, data.level, data.points));
         }
      }
   }
}
