package com.sololeveling;

import java.util.Locale;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The System's guide line (owner's form, 2026-12-17: "a short guide line"): six quests that point a hunter inward,
 * one at a time and in order, with no story text. Each is checked once a second against what the hunter has done;
 * one that is already true when it opens is finished on the next check, so a hunter who got ahead is not held back.
 * The line replaces the fog wall's old "reach level 85" quest: Mistward is still earned at 85, but the quest that
 * names that level is this line's third step.
 *
 * <p>Saved per player under {@code guide.*}: the open step ({@code guide.step}, {@link #DONE} when the line is
 * over), whether the first step has been announced, and the camps this hunter helped secure. Rewards are small first
 * guesses: a share of a level's XP and one Reward Box a step.
 */
public final class Guide {
   /** guide.step once every step is done. */
   public static final int DONE = 6;
   /** A step pays this share of what the hunter's level needs in XP. First guess. */
   public static final int XP_DIVISOR = 4;
   /** Through the wall: this far inside the fog's middle line. The wall is 40 blocks deep (Hollow Crown's FogWall). */
   public static final double PAST_FOG = Rings.FOG_RADIUS - 24.0;
   /** Off under the self-tests, whose world sits on the centre: they call {@link #check} themselves. */
   static boolean enabled = !Boolean.getBoolean("sololeveling.selftest") && !Boolean.getBoolean("sololeveling.clienttest");
   /**
    * Whether the hunter is inside the Spire: in the floors' own dimension. Not {@link Pocket#is}, which under the
    * self-test counts the overworld too; the self-test swaps this to stand in for the floors.
    */
   static java.util.function.Predicate<ServerPlayer> inSpire = player -> player.level().dimension() == Pocket.DIMENSION;

   public enum Step {
      /** Leave the outer ring: stand where the land's level is above 1. */
      INWARD,
      /** Clear a raid. */
      RAID,
      /** Reach level 85 (the fog wall's level; Mistward). */
      LEVEL,
      /** Pass the fog wall. */
      FOG,
      /** Secure a camp. */
      CAMP,
      /** Enter the Spire. */
      SPIRE;

      public String id() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      public String key() {
         return "guide.solo_leveling." + this.id();
      }

      public static Step at(int index) {
         return index >= 0 && index < values().length ? values()[index] : null;
      }
   }

   private Guide() {
   }

   // ---------------------------------------------------------------- reading (both sides)

   /** The open step, or null once the line is done. */
   public static Step step(PlayerData data) {
      return Step.at(data.num("guide.step"));
   }

   /** Whether the line has reached this step (it is open or done). */
   public static boolean reached(PlayerData data, Step step) {
      return data.num("guide.step") >= step.ordinal() && data.num("guide.given") == 1;
   }

   public static boolean finished(PlayerData data, Step step) {
      return data.num("guide.step") > step.ordinal();
   }

   /** XP a step pays a hunter of this level. */
   public static long rewardXp(int level) {
      return Math.max(50L, Sys.rewardBasis(level) / XP_DIVISOR);
   }

   /** How far along the open step is, 0 to 1, for the bar. Read from what the client has: level, land and counts. */
   public static float progress(PlayerData data, Step step, double distance) {
      return switch (step) {
         case INWARD -> distance >= Rings.START_RADIUS ? 0.0F : (float)Math.clamp((Rings.START_RADIUS - distance) / (Rings.START_RADIUS - Rings.LEVEL_ONE_RADIUS), 0.0, 1.0);
         case RAID -> Math.min(1, data.num("raid.cleared"));
         case LEVEL -> Math.min(1.0F, data.level / (float)Mistward.LEVEL);
         case FOG -> distance <= PAST_FOG ? 1.0F : (float)Math.clamp((Rings.LEVEL_ONE_RADIUS - distance) / (Rings.LEVEL_ONE_RADIUS - PAST_FOG), 0.0, 1.0);
         case CAMP -> Math.min(1, data.num("guide.camps"));
         case SPIRE -> 0.0F;
      };
   }

   // ---------------------------------------------------------------- writing (server)

   /** Whether the hunter has done what this step asks, as things stand now. */
   static boolean met(ServerPlayer player, PlayerData data, Step step) {
      Level level = player.level();
      boolean overworld = level.dimension() == Level.OVERWORLD;
      double distance = Rings.distance(level, player.getX(), player.getZ());
      return switch (step) {
         case INWARD -> overworld && Rings.zoneLevel(distance) > 1;
         case RAID -> data.num("raid.cleared") > 0;
         case LEVEL -> data.level >= Mistward.LEVEL;
         case FOG -> overworld && distance <= PAST_FOG;
         case CAMP -> data.num("guide.camps") > 0;
         case SPIRE -> inSpire.test(player);
      };
   }

   /**
    * Opens the first step if it never was, and finishes the open step if it is met. At most one step moves per call,
    * so each finish gets its own boxes. Returns the step finished now, or null.
    */
   public static Step check(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (data.num("guide.given") != 1) {
         data.num("guide.given", 1);
         data.num("guide.step", 0);
         player.syncData(SoloLeveling.DATA);
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.GUIDE_NEW, 0, 0));
         return null;
      }
      Step step = step(data);
      if (step == null || !met(player, data, step)) {
         return null;
      }
      long xp = rewardXp(data.level);
      data.num("guide.step", step.ordinal() + 1);
      Sys.addXp(player, xp);
      player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.REWARD_BOX.get()));
      player.syncData(SoloLeveling.DATA);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.GUIDE_DONE, step.ordinal(), (int)Math.min(Integer.MAX_VALUE, xp)));
      if (step(data) != null) {
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.GUIDE_NEW, step.ordinal() + 1, 0));
      }
      return step;
   }

   /** Called by {@link Camps} for every hunter who fought when a camp was secured. */
   static void campSecured(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      // the lifetime count the quest book reads: a guide reset clears guide.camps, this one stays
      data.num("camps.secured", Math.max(data.num("camps.secured"), data.num("guide.camps")) + 1);
      data.add("guide.camps", 1);
      if (enabled) {
         check(player);
      }
   }

   /** Starts the line over: the operators' command and the self-tests. */
   static void reset(PlayerData data) {
      data.extra.remove("guide.step");
      data.extra.remove("guide.given");
      data.extra.remove("guide.camps");
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!enabled || !(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 11 || player.tickCount < 100
         || player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         return;
      }
      check(player);
   }
}
