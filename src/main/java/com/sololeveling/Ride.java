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
   private static final int IDLE = 0, GATE = 1, MOVING = 2, OPENING = 3;
   /** Ticks the gate takes to slide. */
   public static final int SLIDE = 16;
   private static int state = IDLE, floor, left;
   private static List<ServerPlayer> riders = new ArrayList<>();
   /** The party that agreed to this ride: all of them go, wherever they have got to when the gate shuts. */
   private static List<ServerPlayer> agreed = new ArrayList<>();
   private static Party.Group group;
   /** Whether the world has a lift. The self-test, whose tower has none, sets its own. */
   static java.util.function.Predicate<ServerLevel> lift = Spire::car;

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

   /** Whether the car stands still and may be called. */
   static boolean free() {
      return state == IDLE;
   }

   /** Each rider's own place in a car, so that they don't push each other: a square round its middle. */
   static double[] place(int i) {
      return new double[] {(i % 2 == 0 ? -0.6 : 0.6) * (1 + i / 4), (i / 2 % 2 == 0 ? -0.6 : 0.6)};
   }

   /** Puts a hunter into the basement's car, each in their own place. */
   static void seat(ServerLevel overworld, ServerPlayer player, int i) {
      double[] at = place(i);
      player.stopRiding();
      Floors.move(player, overworld, 0.5 + at[0], y(overworld), 1.5 + at[1], 180.0F);
   }

   /** Still able to go down: in the game, alive, not watching, not on a floor or in a gate. */
   private static boolean able(ServerPlayer player) {
      return !player.hasDisconnected() && Floors.floor(player) == 0 && Floors.canCome(player);
   }

   /** Brings back whoever of the party has got out of the car. */
   private static void gather(ServerLevel overworld) {
      for (int i = 0; i < agreed.size(); i++) {
         ServerPlayer player = agreed.get(i);
         if (able(player) && !aboard(player)) {
            seat(overworld, player, i);
         }
      }
   }

   /** As {@link #call(MinecraftServer, ServerPlayer, int)} for a party that is ready: every one of {@code party} goes. */
   static boolean call(MinecraftServer server, ServerPlayer asker, int to, List<ServerPlayer> party) {
      if (!call(server, asker, to)) {
         return false;
      }
      agreed = new ArrayList<>(party);
      group = Party.of(asker);
      return true;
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

   /** Tells everyone near the car what it does. */
   private static void tell(ServerLevel overworld, int phase, int to, int ticks) {
      BlockPos car = new BlockPos(0, Spire.state(overworld).base(), 0);
      Net.LiftRide note = new Net.LiftRide(phase, to, ticks, Floors.cleared(overworld.getServer()), car);
      for (ServerPlayer player : java.util.List.copyOf(overworld.players())) {
         if (!player.hasDisconnected() && !(player instanceof net.neoforged.neoforge.common.util.FakePlayer) && player.distanceToSqr(0.5, car.getY(), 0.5) < 70.0 * 70.0) {
            PacketDistributor.sendToPlayer(player, note);
         }
      }
   }

   private static void stop(ServerLevel overworld) {
      riders = new ArrayList<>();
      agreed = new ArrayList<>();
      group = null;
      state = OPENING;
      left = SLIDE;
      gate(overworld, false);
      tell(overworld, 4, floor, SLIDE);
   }

   /** Whether the car stands in the basement, free for hunters coming back up. */
   static boolean home(ServerLevel overworld) {
      return state == IDLE || state == OPENING;
   }

   /** Somebody has come back up in the car: its gate opens for them. */
   static void back(ServerLevel overworld) {
      if (state == IDLE) {
         sound(overworld, SoundEvents.BELL_BLOCK, 1.5F, 0.8F);
         stop(overworld);
      }
   }

   // ---------------------------------------------------------------- the car on a floor

   /** The car stands where hunters come onto a floor, if the world has a lift. Its gate slides open. */
   static void stand(ServerLevel level, int floor, BlockPos at) {
      if (!lift.test(level.getServer().overworld())) {
         return;
      }
      HallProp car = HallProp.near(level, HallProp.CAR, at, 4.0);
      if (car == null) {
         HallProp.place(level, HallProp.CAR, at.getX() + 0.5, at.getY(), at.getZ() + 2.9, floor);
      } else {
         car.state(floor);
      }
      level.playSound(null, at, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 1.5F, 0.6F);
   }

   /** Ticks before the car sent down is seen, and how long it hangs in the air on its way. */
   static final int SENT = 40;
   public static final int LOWERS = 140;
   /** The car sent down to where the last fight ended, and the ticks until it stands. It goes when its floor closes. */
   private static HallProp sent;
   private static ServerLevel sentTo;
   private static BlockPos sentAt;
   private static int sentFloor, sentLeft;

   /**
    * The fight has ended far from the car that brought the hunters: one comes down to them out of the dark (owner,
    * 2026-12-27: "a way back without commands"). {@code at} is the middle of the car, on firm ground.
    */
   static void lower(ServerLevel level, int floor, BlockPos at) {
      recall();
      if (lift.test(level.getServer().overworld())) {
         sentTo = level;
         sentFloor = floor;
         sentAt = at.immutable();
         sentLeft = SENT + LOWERS;
      }
   }

   /** The floor closes: the car sent down is there no more. */
   static void recall() {
      if (sent != null) {
         sent.discard();
      }
      sent = null;
      sentTo = null;
      sentLeft = 0;
   }

   /** The car that was sent down, once it hangs there or stands; otherwise null. */
   static HallProp sent() {
      return sent;
   }

   private static void lowers() {
      if (sentTo == null || sentLeft <= 0) {
         return;
      }
      sentLeft--;
      double x = sentAt.getX() + 0.5, y = sentAt.getY(), z = sentAt.getZ() + 0.5;
      if (sentLeft == LOWERS - 1) {
         sent = HallProp.place(sentTo, HallProp.CAR, x, y, z + 2.4, HallProp.LOWERING);
         sentTo.playSound(null, x, y + 12.0, z, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 4.0F, 0.6F);
      }
      if (sentLeft < LOWERS && sentLeft > 0) {
         if (sentLeft % 12 == 0) {
            sentTo.playSound(null, x, y + 4.0, z, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 2.5F, 0.5F);
         }
         if (sentLeft % 5 == 0) {
            // where it will stand
            for (int i = 0; i < 24; i++) {
               double a = Math.PI * 2 * i / 24;
               sentTo.sendParticles(net.minecraft.core.particles.ParticleTypes.END_ROD, x + Math.cos(a) * 3.4, y + 0.1, z + Math.sin(a) * 3.4, 1, 0.0, 0.0, 0.0, 0.0);
            }
         }
      }
      if (sentLeft == 0) {
         sent.state(HallProp.LOWERED);
         sentTo.playSound(null, sentAt, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 2.0F, 0.6F);
         sentTo.playSound(null, sentAt, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, 0.8F);
         for (ServerPlayer player : Floors.hunters(sentFloor)) {
            player.sendSystemMessage(Component.translatable("spire.solo_leveling.lowered").withColor(0x9FD8FF));
         }
      }
   }

   static boolean waits(ServerLevel level, int floor) {
      return lift.test(level.getServer().overworld());
   }

   /** One ride in a floor's car, up to the basement (0) or on to a deeper floor. Whoever rides together arrives in the same tick. */
   private static final class Trip {
      final List<ServerPlayer> players;
      final int to;
      final BlockPos car;
      int left;

      Trip(List<ServerPlayer> players, int to, BlockPos car, int left) {
         this.players = new ArrayList<>(players);
         this.to = to;
         this.car = car;
         this.left = left;
      }
   }

   private static final List<Trip> TRIPS = new ArrayList<>();

   static boolean travelling(ServerPlayer player) {
      return TRIPS.stream().anyMatch(trip -> trip.players.contains(player));
   }

   private static void send(List<ServerPlayer> players, HallProp car, int to) {
      int ticks = to == 0 ? 110 : Floors.built(to) || Halls.of(to) == 0 ? AGAIN : 200;
      BlockPos at = car.blockPosition().north(2);
      TRIPS.add(new Trip(players, to, at, ticks));
      for (ServerPlayer player : players) {
         PacketDistributor.sendToPlayer(player, new Net.LiftRide(to == 0 ? 3 : 2, to == 0 ? Floors.floor(player) : to, ticks, Floors.cleared(player), at.below()));
      }
      car.level().playSound(null, at, SoundEvents.BELL_BLOCK, SoundSource.BLOCKS, 2.0F, 0.6F);
      car.level().playSound(null, at, SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 1.5F, 0.6F);
   }

   /** The dial of the car on a floor: everyone standing in it goes back up. */
   static void up(ServerPlayer asker, HallProp car) {
      if (Floors.floor(asker) == 0 || travelling(asker) || car.state() == HallProp.LOWERING) {
         return;
      }
      // the leader takes the party along; any other member goes up alone and moves nobody else of it
      Party.Group party = Party.of(asker);
      boolean leads = party == null || Party.head(party) == asker;
      List<ServerPlayer> going = new ArrayList<>();
      for (ServerPlayer player : Floors.hunters(Floors.floor(asker))) {
         if (player.isAlive() && !player.isSpectator() && !travelling(player)
            && (player == asker || (leads || Party.of(player) != party) && player.distanceToSqr(car.getX(), car.getY(), car.getZ() - 2.4) < 3.4 * 3.4)) {
            going.add(player);
         }
      }
      if (!going.isEmpty()) {
         send(going, car, 0);
      }
   }

   /**
    * On to the next floor in the car this one was reached by: all of {@code players} together. The car is looked for once,
    * at the floor's way in and then near the riders. False where there is none: then all of them are moved at once.
    */
   static boolean deeper(List<ServerPlayer> players, int to, BlockPos entry) {
      if (to > Floors.FLOORS || players.isEmpty() || !lift.test(players.getFirst().getServer().overworld())) {
         return false;
      }
      ServerLevel pocket = Pocket.level(players.getFirst().getServer()), level = pocket == null ? players.getFirst().serverLevel() : pocket;
      HallProp car = entry == null ? null : HallProp.near(level, HallProp.CAR, entry, 8.0);
      for (int i = 0; car == null && i < players.size(); i++) {
         ServerPlayer player = players.get(i);
         for (HallProp prop : level.getEntitiesOfClass(HallProp.class, player.getBoundingBox().inflate(120.0))) {
            if (prop.kind() == HallProp.CAR && (car == null || prop.distanceToSqr(player) < car.distanceToSqr(player))) {
               car = prop;
            }
         }
      }
      if (car == null) {
         return false;
      }
      for (int i = 0; i < players.size(); i++) {
         ServerPlayer player = players.get(i);
         TRIPS.forEach(trip -> trip.players.remove(player)); // somebody already on the way up comes along instead
         player.stopRiding();
         stay(level, player, car.blockPosition().north(2), i, 180.0F);
      }
      send(players, car, to);
      return true;
   }

   private static void stay(ServerLevel level, ServerPlayer player, BlockPos car, int i, float yaw) {
      double[] at = place(i);
      Floors.move(player, level, car.getX() + 0.5 + at[0], car.getY(), car.getZ() + 0.7 + at[1], yaw);
   }

   private static void trips(MinecraftServer server) {
      for (Trip trip : List.copyOf(TRIPS)) {
         // whoever has left the game or the floor is no longer in it; the ride goes on for the rest
         trip.players.removeIf(player -> player.hasDisconnected() || !player.isAlive() || Floors.floor(player) == 0);
         if (trip.players.isEmpty()) {
            TRIPS.remove(trip);
            continue;
         }
         if (trip.to != 0) {
            lay(server, trip.to, trip.left);
         }
         for (int i = 0; i < trip.players.size(); i++) {
            ServerPlayer player = trip.players.get(i);
            if (player.distanceToSqr(trip.car.getX() + 0.5, trip.car.getY(), trip.car.getZ() + 0.5) > 3.0 * 3.0) {
               // the shaft is only drawn: nobody walks out into it
               stay(player.serverLevel(), player, trip.car, i, player.getYRot());
            }
         }
         if (trip.left % 16 == 0) {
            trip.players.getFirst().level().playSound(null, trip.car, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 1.2F, 0.5F);
         }
         if (--trip.left > 0) {
            continue;
         }
         TRIPS.remove(trip);
         for (ServerPlayer player : List.copyOf(trip.players)) {
            if (trip.to == 0) {
               Floors.eject(player, "hall");
            } else {
               Floors.onward(player, trip.to);
            }
         }
      }
   }

   /** Works on a great hall while somebody is on the way to it. */
   private static void lay(MinecraftServer server, int to, int ticks) {
      ServerLevel pocket = Pocket.level(server);
      if (pocket != null && Halls.of(to) != 0 && !Floors.built(to)) {
         Halls.begin(pocket, Halls.of(to));
         Halls.step(Halls.of(to), Math.max(1, ticks - 20));
      }
   }

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      tick(event.getServer());
   }

   static void tick(MinecraftServer server) {
      trips(server);
      lowers();
      ServerLevel overworld = server.overworld();
      if (state == IDLE) {
         // whoever comes near sees the great dial stand at the world's depth
         if (server.getTickCount() % 100 == 0 && overworld.hasChunk(0, 0) && Spire.car(overworld)) {
            tell(overworld, 0, Floors.cleared(server), 0);
         }
         return;
      }
      left--;
      if (state == OPENING) {
         if (left <= 0) {
            state = IDLE;
         }
         return;
      }
      if (state == GATE) {
         if (left == SLIDE) {
            tell(overworld, 1, floor, SLIDE);
            sound(overworld, SoundEvents.CHAIN_PLACE, 1.5F, 0.5F);
         }
         if (left > 0) {
            return;
         }
         // the party that said yes goes, also whoever has stepped out again; anyone else in the car rides along
         gather(overworld);
         riders = inside(overworld);
         for (ServerPlayer player : agreed) {
            if (able(player) && !riders.contains(player)) {
               riders.add(player);
            }
         }
         if (riders.isEmpty()) {
            stop(overworld);
            return;
         }
         gate(overworld, true);
         sound(overworld, SoundEvents.IRON_DOOR_CLOSE, 1.5F, 0.6F);
         state = MOVING;
         left = floor <= Floors.cleared(server) ? AGAIN : FIRST;
         tell(overworld, 2, floor, left);
         return;
      }
      gather(overworld);
      lay(server, floor, left);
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
      List<ServerPlayer> arrived = riders.stream().filter(player -> aboard(player) || agreed.contains(player) && able(player)).toList();
      int to = floor;
      for (ServerPlayer player : arrived) {
         Floors.start(player, to);
      }
      for (ServerPlayer player : agreed) {
         if (group != null && !arrived.contains(player)) {
            Floors.leftBehind(group, player);
         }
      }
      stop(overworld);
   }

   /** The game was closed in the middle of a ride: the gate is found open. */
   @SubscribeEvent
   public static void onStarted(ServerStartedEvent event) {
      state = IDLE;
      riders = new ArrayList<>();
      agreed = new ArrayList<>();
      group = null;
      TRIPS.clear();
      recall();
      if (Spire.car(event.getServer().overworld())) {
         gate(event.getServer().overworld(), false);
      }
   }

   /** Without the dial there is no way down: it alone cannot be broken. */
   @SubscribeEvent
   public static void onBreak(net.neoforged.neoforge.event.level.BlockEvent.BreakEvent event) {
      if (!event.getPlayer().isCreative() && BuiltInRegistries.BLOCK.getKey(event.getState().getBlock()).equals(DIAL)) {
         event.setCanceled(true);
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
