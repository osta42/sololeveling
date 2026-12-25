package com.sololeveling;

import java.time.LocalDate;
import java.util.Locale;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The daily quest (phase 4). Every real day the System sets three tasks: slay, run, endure. Finishing all three lets
 * the hunter claim stat points, a full recovery, XP and a Reward Box. Days claimed in a row are counted as a streak.
 */
public final class Quests {
   /** The least stat points a daily quest gives. */
   public static final int LEAST_POINTS = 3;

   /** A third of what the hunter's level gives (owner, 2026-12-24: "Yes, scale daily quests and trials like that"): 3 up to level 23, 10 at 100. */
   public static int rewardPoints(int level) {
      return Math.max(LEAST_POINTS, Math.round(Sys.pointsFor(level) / 3.0F));
   }

   public enum Task {
      /** Hostile creatures killed. */
      SLAY,
      /** Blocks sprinted. */
      RUN,
      /** Damage taken without dying; death starts it over. */
      ENDURE;

      public String id() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String key() {
         return "quest.solo_leveling." + this.id();
      }
   }

   private Quests() {
   }

   static long today() {
      return LocalDate.now().toEpochDay();
   }

   private static int goalFor(Task task, int level) {
      return switch (task) {
         case SLAY -> Math.min(30, 10 + level / 5);
         case RUN -> Math.min(1800, 800 + level * 10);
         case ENDURE -> Math.min(70, 20 + level / 2);
      };
   }

   public static int goal(PlayerData data, Task task) {
      return Math.max(1, data.num("quest.goal." + task.id()));
   }

   public static int progress(PlayerData data, Task task) {
      return Math.min(goal(data, task), data.num("quest." + task.id()));
   }

   public static boolean done(PlayerData data, Task task) {
      return progress(data, task) >= goal(data, task);
   }

   public static boolean allDone(PlayerData data) {
      for (Task task : Task.values()) {
         if (!done(data, task)) {
            return false;
         }
      }
      return true;
   }

   public static boolean claimed(PlayerData data) {
      return data.num("quest.claimed") == 1;
   }

   public static int streak(PlayerData data) {
      return data.num("quest.streak");
   }

   /** XP the claim pays: a fifth of what the hunter's level needs. */
   public static long rewardXp(PlayerData data) {
      return Math.max(50L, Sys.rewardBasis(data.level) / 5L);
   }

   /** Sets today's tasks if the stored ones are from another day. */
   public static void refresh(ServerPlayer player, long day) {
      PlayerData data = Sys.data(player);
      if (data.num("quest.set") == 1 && data.time("quest.day") == day) {
         return;
      }
      // a day missed, or claimed too long ago, ends the streak
      if (data.time("quest.claimed_day") < day - 1L) {
         data.num("quest.streak", 0);
      }
      data.num("quest.set", 1);
      data.time("quest.day", day);
      data.num("quest.claimed", 0);
      for (Task task : Task.values()) {
         data.num("quest." + task.id(), 0);
         data.num("quest.goal." + task.id(), goalFor(task, data.level));
      }
      player.syncData(SoloLeveling.DATA);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.QUEST_NEW, 0, 0));
   }

   public static void advance(ServerPlayer player, Task task, int amount) {
      PlayerData data = Sys.data(player);
      if (amount <= 0 || data.num("quest.set") != 1 || claimed(data) || done(data, task)) {
         return;
      }
      data.add("quest." + task.id(), amount);
      if (done(data, task)) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(allDone(data) ? Net.SystemMessage.QUEST_DONE : Net.SystemMessage.QUEST_TASK, task.ordinal(), 0));
         player.syncData(SoloLeveling.DATA);
      } else if (task != Task.RUN || data.num("quest.run") % 20 == 0) {
         player.syncData(SoloLeveling.DATA);
      }
   }

   /** Pays out a finished quest, once. */
   public static boolean claim(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (claimed(data) || !allDone(data)) {
         return false;
      }
      long day = data.time("quest.day");
      data.num("quest.claimed", 1);
      data.num("quest.streak", data.time("quest.claimed_day") == day - 1L ? streak(data) + 1 : 1);
      data.time("quest.claimed_day", day);
      int points = rewardPoints(data.level);
      data.points += points;
      long xp = rewardXp(data);
      Sys.addXp(player, xp);
      player.setHealth(player.getMaxHealth());
      data.mana = Sys.maxMana(data);
      player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.REWARD_BOX.get()));
      player.syncData(SoloLeveling.DATA);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.QUEST_CLAIMED, points, (int)xp));
      return true;
   }

   static void onKill(ServerPlayer player) {
      advance(player, Task.SLAY, 1);
   }

   static void onRun(ServerPlayer player, int blocks) {
      advance(player, Task.RUN, blocks);
   }

   @SubscribeEvent
   public static void onDamaged(LivingDamageEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.isAlive() && event.getNewDamage() > 0.0F) {
         advance(player, Task.ENDURE, Math.max(1, Math.round(event.getNewDamage())));
      }
   }

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         PlayerData data = Sys.data(player);
         if (!claimed(data) && !done(data, Task.ENDURE)) {
            data.num("quest.endure", 0);
         }
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         refresh(player, today());
      }
   }

   /** Midnight passes while playing too. */
   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 600 == 0) {
         refresh(player, today());
      }
   }
}
