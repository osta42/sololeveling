package com.sololeveling;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.neoforged.neoforge.network.PacketDistributor;

/** The System's rules: levels, points, stats and mana. Server side unless noted. */
public final class Sys {
   public static final int MAX_LEVEL = 100;
   public static final int POINTS_PER_LEVEL = 5;

   private Sys() {
   }

   public static PlayerData data(Player player) {
      return player.getData(SoloLeveling.DATA);
   }

   /** XP needed to finish {@code level}. Grows as level^1.5 up to 50, then by a flat 60 a level. */
   public static long xpForLevel(int level) {
      return Math.round(100.0 + 20.0 * Math.pow(Math.min(level, 50), 1.5) + 60.0 * Math.max(level - 50, 0));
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
      return (100.0F + 2.0F * data.level + Stat.MANA_PER_INT * data.rank(Stat.INTELLIGENCE)) * Jobs.maxManaFactor(data);
   }

   /** Gives XP, levelling up as often as it takes. Returns the XP actually added. */
   public static long addXp(ServerPlayer player, long amount) {
      PlayerData data = data(player);
      if (amount <= 0L || data.level >= MAX_LEVEL) {
         return 0L;
      }
      data.xp += amount;
      int before = data.level;
      while (data.level < MAX_LEVEL && data.xp >= xpForLevel(data.level)) {
         data.xp -= xpForLevel(data.level);
         data.level++;
         data.points += POINTS_PER_LEVEL;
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
      int gained = data.level - before;
      Skills.fillSlots(player, before);
      if (before < Jobs.JOB_LEVEL && data.level >= Jobs.JOB_LEVEL && Jobs.of(data) == Jobs.Job.NONE) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.JOB_OPEN, 0, 0));
      }
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.LEVEL_UP, data.level, gained * POINTS_PER_LEVEL));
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
      data.points = Math.max(0, data.level * POINTS_PER_LEVEL - spent(data));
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
      while (bought < ranks && data.rank(stat) < Stat.MAX_RANK && data.points >= Stat.cost(data.rank(stat))) {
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

   /** Refunds every stat rank. */
   public static void respec(ServerPlayer player) {
      PlayerData data = data(player);
      java.util.Arrays.fill(data.stats, 0);
      data.points = data.level * POINTS_PER_LEVEL;
      applyAttributes(player);
      player.syncData(SoloLeveling.DATA);
   }

   /** Rewrites the player's stat modifiers from their ranks. Safe to call any time. */
   public static void applyAttributes(Player player) {
      PlayerData data = data(player);
      for (Stat stat : Stat.values()) {
         int rank = data.rank(stat);
         for (Stat.Bonus bonus : stat.bonuses) {
            Identifier attributeId = Identifier.parse(bonus.attribute());
            AttributeInstance instance = BuiltInRegistries.ATTRIBUTE.get(attributeId).map(player::getAttribute).orElse(null);
            if (instance == null) {
               continue;
            }
            Identifier id = Identifier.fromNamespaceAndPath(SoloLeveling.MODID, "stat/" + attributeId.getNamespace() + "/" + attributeId.getPath());
            if (rank > 0) {
               instance.addOrReplacePermanentModifier(new AttributeModifier(id, rank * bonus.perRank(), bonus.operation()));
            } else {
               instance.removeModifier(id);
            }
         }
      }
      if (player.getHealth() > player.getMaxHealth()) {
         player.setHealth(player.getMaxHealth());
      }
      data.mana = Math.min(data.mana, maxMana(data));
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
