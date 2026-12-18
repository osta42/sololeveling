package com.sololeveling;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * The hunter's base: the bed they keep coming back to. The first full night in a bed makes it the base; every full
 * night there after that leaves the hunter Rested (more System XP for a while), and near the base, out of a fight,
 * they heal a little on their own. Once there is a base, another bed takes over only after {@link #MOVE_NIGHTS} full
 * nights in it, so a bed carried along is not a base.
 */
public final class Home {
   /** Extra System XP while Rested, and how long it lasts (ticks: 10 minutes). */
   public static final float RESTED_BONUS = 0.10F;
   public static final long RESTED_TICKS = 12000L;
   /** Within this many blocks of the base bed (same dimension) the hunter is at home. */
   public static final double HOME_RADIUS = 24.0;
   /** At home and not hurt for {@link #CALM_TICKS}, the hunter heals this much every {@link #HEAL_EVERY} ticks. */
   public static final float HOME_HEAL = 1.0F;
   public static final int HEAL_EVERY = 100;
   public static final int CALM_TICKS = 200;
   /** Full nights in another bed before it takes over as the base (the very first base takes one). */
   public static final int MOVE_NIGHTS = 3;

   private Home() {
   }

   /** XP with the Rested bonus on top. Called from {@link Sys#addXp} after the meal bonus. */
   public static long boosted(PlayerData data, long now, long amount) {
      return rested(data, now) ? amount + Math.round(amount * (double)RESTED_BONUS) : amount;
   }

   public static boolean rested(PlayerData data, long now) {
      long left = data.time("rested.until") - now;
      return left > 0L && left <= RESTED_TICKS;
   }

   static boolean isBase(PlayerData data, String dimension, BlockPos pos) {
      return data.num("home.set") == 1 && data.extra.getString("home.dim").equals(dimension) && data.time("home.pos") == pos.asLong();
   }

   /**
    * A night slept through in this bed. Returns 2 if the hunter is now Rested, 1 if the bed has just become the base,
    * 3 if the night counts towards moving the base here, 0 if nothing happened (already rested today).
    */
   static int slept(ServerPlayer player, BlockPos bed) {
      PlayerData data = Sys.data(player);
      long now = player.level().getGameTime();
      String dimension = player.level().dimension().location().toString();
      if (!isBase(data, dimension, bed)) {
         if (data.num("home.set") == 1) {
            // moving the base takes several nights in the new bed, so a bed carried along is no base
            boolean same = data.extra.getString("home.cand.dim").equals(dimension) && data.time("home.cand.pos") == bed.asLong();
            int nights = same ? data.num("home.cand.n") + 1 : 1;
            if (nights < MOVE_NIGHTS) {
               data.extra.putString("home.cand.dim", dimension);
               data.time("home.cand.pos", bed.asLong());
               data.num("home.cand.n", nights);
               player.sendSystemMessage(Component.translatable("home.solo_leveling.moving", nights, MOVE_NIGHTS).withColor(0x7FE8FF));
               player.syncData(SoloLeveling.DATA);
               return 3;
            }
         }
         data.num("home.cand.n", 0);
         data.num("home.set", 1);
         data.extra.putString("home.dim", dimension);
         data.time("home.pos", bed.asLong());
         player.sendSystemMessage(Component.translatable("home.solo_leveling.new_base").withColor(0x7FE8FF));
         player.syncData(SoloLeveling.DATA);
         return 1;
      }
      int day = (int)(now / Work.DAY) + 1;
      if (data.num("rested.day") == day) {
         return 0;
      }
      data.num("rested.day", day);
      data.time("rested.until", now + RESTED_TICKS);
      player.sendSystemMessage(Component.translatable("home.solo_leveling.rested", Math.round(RESTED_BONUS * 100.0F), RESTED_TICKS / 1200L)
         .withColor(0x7FE8FF));
      player.syncData(SoloLeveling.DATA);
      return 2;
   }

   /** True when the hunter stands near their base and the bed is still there. */
   static boolean atHome(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (data.num("home.set") != 1 || !data.extra.getString("home.dim").equals(player.level().dimension().location().toString())) {
         return false;
      }
      BlockPos bed = BlockPos.of(data.time("home.pos"));
      return player.distanceToSqr(bed.getX() + 0.5, bed.getY() + 0.5, bed.getZ() + 0.5) <= HOME_RADIUS * HOME_RADIUS
         && player.level().isLoaded(bed) && player.level().getBlockState(bed).is(BlockTags.BEDS);
   }

   /** Woken by the morning (not by leaving the bed): the night counts. */
   @SubscribeEvent
   public static void onWake(PlayerWakeUpEvent event) {
      if (!event.wakeImmediately() && event.getEntity() instanceof ServerPlayer player && !player.isSpectator()) {
         player.getSleepingPos().ifPresent(bed -> slept(player, bed));
      }
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % HEAL_EVERY != 0 || player.isSpectator()) {
         return;
      }
      boolean calm = player.tickCount - player.getLastHurtByMobTimestamp() > CALM_TICKS && player.hurtTime == 0;
      if (calm && player.getHealth() < player.getMaxHealth() && atHome(player)) {
         player.heal(HOME_HEAL);
      }
   }
}
