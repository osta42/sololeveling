package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The lift under the Hollow Crown's Citadel (owner, 2026-12-23: "yes i love the ride idea"). The car stands where the dais
 * would: its dial opens the floor menu, and whoever is in it when the gate shuts rides down together. The car itself does
 * not move, so nobody is pushed about; each rider's screen draws the shaft going by ({@code client.LiftView}).
 */
public final class Ride {
   private static final ResourceLocation DIAL = ResourceLocation.fromNamespaceAndPath("hollow_crown", "floor_dial");
   /** Ticks to step out before the gate shuts; the ride to a floor never cleared; and to one that has been. */
   public static final int BOARDING = 60, FIRST = 240, AGAIN = 120;
   private static final int IDLE = 0, GATE = 1, MOVING = 2;
   private static int state = IDLE, floor, left, whole;
   private static List<ServerPlayer> riders = new ArrayList<>();

   private Ride() {
   }

   private static double y(ServerLevel overworld) {
      return Spire.state(overworld).base() + 1.0;
   }

   /** Standing in the car. */
   static boolean aboard(ServerPlayer player) {
      double x = player.getX() - 0.5, z = player.getZ() - 0.5;
      return player.level().dimension() == Level.OVERWORLD && x * x + z * z <= 4.4 * 4.4 && Math.abs(player.getY() - y(player.serverLevel())) < 3.5
         && player.isAlive() && !player.isSpectator() && !player.hasDisconnected();
   }

   private static List<ServerPlayer> inside(ServerLevel overworld) {
      return new ArrayList<>(overworld.getPlayers(Ride::aboard));
   }

   /** Rings the bell for a floor. False if the car is already on its way. */
   static boolean call(MinecraftServer server, ServerPlayer asker, int to) {
      if (state != IDLE) {
         asker.displayClientMessage(Component.translatable("ride.solo_leveling.busy"), true);
         return false;
      }
      state = GATE;
      floor = to;
      left = BOARDING;
      ServerLevel overworld = server.overworld();
      sound(overworld, SoundEvents.BELL_BLOCK, 2.0F, 0.6F);
      for (ServerPlayer player : inside(overworld)) {
         player.displayClientMessage(Component.translatable("ride.solo_leveling.closing", to), true);
      }
      return true;
   }

   private static void sound(ServerLevel overworld, SoundEvent sound, float volume, float pitch) {
      overworld.playSound(null, 0.5, y(overworld) + 2.0, 0.5, sound, SoundSource.BLOCKS, volume, pitch);
   }

   private static void gate(ServerLevel overworld, boolean shut) {
      int base = Spire.state(overworld).base();
      BlockState bars = Blocks.IRON_BARS.defaultBlockState().setValue(BlockStateProperties.EAST, true).setValue(BlockStateProperties.WEST, true);
      for (int x = -1; x <= 1; x++) {
         for (int h = 1; h <= 3; h++) {
            overworld.setBlock(new BlockPos(x, base + h, 4), shut ? bars : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
         }
      }
   }

   private static void stop(ServerLevel overworld) {
      for (ServerPlayer player : riders) {
         if (!player.hasDisconnected()) {
            PacketDistributor.sendToPlayer(player, new Net.LiftRide(0, 0, 0));
         }
      }
      riders = new ArrayList<>();
      state = IDLE;
      gate(overworld, false);
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      if (state == IDLE) {
         return;
      }
      ServerLevel overworld = event.getServer().overworld();
      left--;
      if (state == GATE) {
         if (left > 0) {
            return;
         }
         riders = inside(overworld);
         if (riders.isEmpty()) {
            state = IDLE;
            return;
         }
         gate(overworld, true);
         sound(overworld, SoundEvents.IRON_DOOR_CLOSE, 1.5F, 0.6F);
         state = MOVING;
         whole = left = floor <= Floors.cleared(event.getServer()) ? AGAIN : FIRST;
         for (ServerPlayer player : riders) {
            PacketDistributor.sendToPlayer(player, new Net.LiftRide(floor, whole, Spire.state(overworld).base()));
         }
         return;
      }
      if (left % 16 == 0 && left > 10) {
         sound(overworld, SoundEvents.CHAIN_STEP, 1.2F, 0.5F);
      }
      if (left % 60 == 30) {
         sound(overworld, SoundEvents.MINECART_RIDING, 0.5F, 0.5F);
      }
      if (left == 12) {
         sound(overworld, SoundEvents.PISTON_CONTRACT, 1.2F, 0.5F);
      }
      if (left > 0) {
         return;
      }
      sound(overworld, SoundEvents.BELL_BLOCK, 1.5F, 0.8F);
      List<ServerPlayer> arrived = riders.stream().filter(Ride::aboard).toList();
      int to = floor;
      stop(overworld);
      for (ServerPlayer player : arrived) {
         Floors.start(player, to);
      }
   }

   /** The game was closed in the middle of a ride: the gate is found open. */
   @SubscribeEvent
   public static void onStarted(ServerStartedEvent event) {
      state = IDLE;
      riders = new ArrayList<>();
      if (Spire.car(event.getServer().overworld())) {
         gate(event.getServer().overworld(), false);
      }
   }

   /** The dial in the car opens the floor menu. */
   @SubscribeEvent
   public static void onUse(PlayerInteractEvent.RightClickBlock event) {
      if (!BuiltInRegistries.BLOCK.getKey(event.getLevel().getBlockState(event.getPos()).getBlock()).equals(DIAL)) {
         return;
      }
      event.setCanceled(true);
      event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
      if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND && event.getEntity() instanceof ServerPlayer player && !player.isSpectator()
         && Spire.car(player.getServer().overworld()) && aboard(player)) {
         if (state != IDLE) {
            player.displayClientMessage(Component.translatable("ride.solo_leveling.busy"), true);
         } else {
            Floors.showMenu(player);
         }
      }
   }
}
