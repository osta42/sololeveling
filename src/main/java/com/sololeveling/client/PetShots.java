package com.sololeveling.client;

import com.sololeveling.Net;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.neoforged.fml.ModList;

/**
 * The client test's look at pets in the party list and at the HUD of a hunter who rides (docs/PETS.md). Every dragon with a bar
 * is ridden once as it was ("before") and once as it is. Pictures: run/client/screenshots/sl-pets-*.png. Alone, in about two
 * minutes: runSelftestClient -Ponly=pets, with -PwithDragons for the dragons.
 */
final class PetShots {
   private static final double X = -300.5, Y = -60.0, Z = 300.5;
   private static final List<String> DRAGONS = List.of("raevyx", "ignivorus", "volitans", "cindervane", "varasuchus", "atroxiia", "stegonaut");
   /** Ticks for each dragon. */
   private static final int EACH = 50, FIRST = 100, REST = FIRST + EACH * 7;

   private PetShots() {
   }

   private static ServerPlayer player(Minecraft mc) {
      return mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
   }

   private static void server(Minecraft mc, Runnable what) {
      mc.getSingleplayerServer().execute(what);
   }

   private static void scale(Minecraft mc, int scale) {
      mc.options.guiScale().set(scale);
      mc.resizeDisplay();
   }

   private static void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, "sl-pets-" + name + ".png", mc.getMainRenderTarget(), msg -> {
      });
   }

   private static <T extends Mob> T put(ServerLevel level, T mob, double right, double ahead, String name) {
      mob.setNoAi(true);
      mob.setPersistenceRequired();
      mob.moveTo(X - right, Y, Z + ahead, 180.0F, 0.0F);
      if (name != null) {
         mob.setCustomName(Component.literal(name));
      }
      level.addFreshEntity(mob);
      return mob;
   }

   private static void clear(ServerPlayer player) {
      player.stopRiding();
      player.serverLevel().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(60.0)).forEach(Entity::discard);
      player.teleportTo(player.serverLevel(), X, Y, Z, Set.of(), 0.0F, 0.0F);
   }

   /** On the back of a new one of these, tame. */
   private static void ride(Minecraft mc, String dragon) {
      server(mc, () -> {
         ServerPlayer player = player(mc);
         clear(player);
         TamableAnimal pet = put(player.serverLevel(), (TamableAnimal)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("saintsdragons", dragon)).create(player.serverLevel()),
            0.0, 0.0, null);
         pet.setTame(true, true);
         pet.setOwnerUUID(player.getUUID());
         pet.setYRot(0.0F);
         pet.setHealth(pet.getMaxHealth() * 0.7F);
         player.startRiding(pet, true);
      });
   }

   private static void math(BiConsumer<String, Boolean> check) {
      check.accept("pets: the dragon's group stands free over the System's bars, whatever its kind", DRAGONS.stream().allMatch(d -> {
         int foot = List.of("raevyx", "ignivorus", "volitans").contains(d) ? 22 : List.of("cindervane", "varasuchus").contains(d) ? 30 : 36;
         return DragonHud.lift(d, 39) == 0 && java.util.stream.IntStream.of(49, 59, 69).allMatch(s -> DragonHud.lift(d, s) + foot >= s - 10 + 2);
      }));
      check.accept("pets: a low screen leaves pets out, never members", PartyClient.petRoom(540, 20, 3) > 12 && PartyClient.petRoom(225, 20, 3) == 3 && PartyClient.petRoom(100, 60, 3) == 0);
   }

   private static void dragon(Minecraft mc, String name, int t, BiConsumer<String, Boolean> check) {
      switch (t) {
         case 0 -> {
            scale(mc, 2);
            DragonHud.off = true;
            ride(mc, name);
         }
         case 25 -> {
            check.accept("pets: the hunter rides the " + name, mc.player.getVehicle() instanceof LivingEntity);
            shoot(mc, "ride-" + name + "-before-scale2");
            DragonHud.off = false;
         }
         case 30 -> {
            check.accept("pets: the " + name + "'s bar is seen and lifted", name.equals(DragonHud.ridden(mc)) && DragonHud.foot(500) < 500);
            check.accept("pets: a hunter alone sees the " + name + " they ride in the list (" + PartyClient.pets + ")",
               PartyClient.state.id() == 0 && PartyClient.pets.size() == 1 && PartyClient.pets.getFirst().is(Net.PetList.RIDDEN) && Math.abs(PartyClient.pets.getFirst().health() - 0.7F) < 0.05F);
            shoot(mc, "ride-" + name + "-scale2");
            scale(mc, 3);
         }
         case 36 -> {
            shoot(mc, "ride-" + name + "-scale3");
            scale(mc, 4);
         }
         case 42 -> shoot(mc, "ride-" + name + "-scale4");
         default -> {
         }
      }
   }

   /** One tick of the run, counted from its start. True when it is over. */
   static boolean step(Minecraft mc, int t, BiConsumer<String, Boolean> check) {
      SystemHud.clear();
      mc.gui.getChat().clearMessages(true);
      mc.getToasts().clear();
      if (t >= FIRST && t < REST) {
         if (ModList.get().isLoaded("saintsdragons")) {
            dragon(mc, DRAGONS.get((t - FIRST) / EACH), (t - FIRST) % EACH, check);
         }
         return false;
      }
      switch (t) {
         case 1 -> {
            math(check);
            mc.setScreen(null);
            mc.options.hideGui = false;
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            scale(mc, 2);
            server(mc, () -> {
               ServerPlayer player = player(mc);
               ServerLevel level = player.serverLevel();
               level.setDayTime(6000L);
               level.getGameRules().getRule(GameRules.RULE_DAYLIGHT).set(false, level.getServer());
               level.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING).set(false, level.getServer());
               level.getServer().setDifficulty(Difficulty.NORMAL, true);
               player.setGameMode(GameType.SURVIVAL);
               player.removeAllEffects();
               player.teleportTo(level, X, Y, Z, Set.of(), 0.0F, 0.0F);
               player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.DIAMOND_HELMET));
               player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.DIAMOND_CHESTPLATE));
               player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.DIAMOND_LEGGINGS));
               player.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.DIAMOND_BOOTS));
               player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.DIAMOND_SWORD));
            });
         }
         case 80 -> server(mc, () -> clear(player(mc)));
         case REST -> {
            scale(mc, 2);
            server(mc, () -> clear(player(mc)));
         }
         case REST + 20 -> {
            check.accept("pets: on foot nothing is lifted, and the list is empty", DragonHud.ridden(mc) == null && DragonHud.foot(500) == 500 && PartyClient.pets.isEmpty());
            shoot(mc, "on-foot-scale2");
            server(mc, () -> {
               ServerPlayer player = player(mc);
               AbstractHorse horse = put(player.serverLevel(), EntityType.HORSE.create(player.serverLevel()), 0.0, 0.0, "Bay");
               horse.setTamed(true);
               horse.setOwnerUUID(player.getUUID());
               horse.setYRot(0.0F);
               horse.equipSaddle(new ItemStack(Items.SADDLE), SoundSource.NEUTRAL);
               player.startRiding(horse, true);
               Wolf wolf = put(player.serverLevel(), EntityType.WOLF.create(player.serverLevel()), 1.5, 5.0, null);
               wolf.setTame(true, true);
               wolf.setOwnerUUID(player.getUUID());
               wolf.setHealth(wolf.getMaxHealth() * 0.4F);
            });
         }
         case REST + 50 -> {
            check.accept("pets: horse first, then the wolf (" + PartyClient.pets + ")", PartyClient.pets.size() == 2 && PartyClient.pets.getFirst().name().getString().equals("Bay"));
            shoot(mc, "horse-scale2");
            server(mc, () -> player(mc).stopRiding());
         }
         case REST + 70 -> {
            check.accept("pets: off the horse it stays in the list, ridden by nobody", PartyClient.pets.size() == 2 && PartyClient.pets.stream().noneMatch(p -> p.is(Net.PetList.RIDDEN)));
            party(mc);
         }
         case REST + 78 -> {
            shoot(mc, "party-scale2");
            scale(mc, 3);
         }
         case REST + 86 -> {
            shoot(mc, "party-scale3");
            scale(mc, 4);
         }
         case REST + 94 -> {
            shoot(mc, "party-scale4");
            scale(mc, 2);
            mc.setScreen(new StatusScreen(StatusScreen.Page.PARTY));
         }
         case REST + 110 -> shoot(mc, "party-page-scale2");
         case REST + 114 -> {
            mc.setScreen(null);
            PartyClient.hold = false;
            PartyClient.clear();
            server(mc, () -> clear(player(mc)));
         }
         case REST + 125 -> {
            return true;
         }
         default -> {
         }
      }
      return false;
   }

   /** Three others and what they brought: a dragon ridden, one fallen, a long name. */
   private static void party(Minecraft mc) {
      PartyClient.hold = true;
      UUID self = mc.player.getUUID(), b = new UUID(1, 1), c = new UUID(1, 2), d = new UUID(1, 3);
      int on = Net.PartyState.ONLINE | Net.PartyState.SAME_WORLD;
      List<Net.PartyState.Member> members = new ArrayList<>();
      members.add(new Net.PartyState.Member(self, mc.player.getGameProfile().getName(), 61, 3, 1.0F, on | Net.PartyState.LEADER, 0, 0));
      members.add(new Net.PartyState.Member(b, "Mirelle", 58, 3, 0.8F, on, 10, 10));
      members.add(new Net.PartyState.Member(c, "Torvald", 44, 2, 0.35F, on, 20, 10));
      members.add(new Net.PartyState.Member(d, "Ysolde", 72, 4, 1.0F, on, 30, 10));
      PartyClient.state = new Net.PartyState(7, members, List.of(), 0);
      PartyClient.pets = List.of(new Net.PetList.Pet(self, Component.literal("Ember"), 61, 0.9F, Net.PetList.RIDDEN), new Net.PetList.Pet(self, Component.literal("Wolf"), 12, 0.4F, 0),
         new Net.PetList.Pet(b, Component.literal("Raevyx"), 58, 0.7F, Net.PetList.RIDDEN), new Net.PetList.Pet(b, Component.literal("Old Grey Whiskers"), 9, 1.0F, 0),
         new Net.PetList.Pet(c, Component.literal("Bay"), 0, 0.0F, Net.PetList.DOWN));
   }
}
