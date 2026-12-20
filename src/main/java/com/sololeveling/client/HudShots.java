package com.sololeveling.client;

import com.sololeveling.Mobs;
import com.sololeveling.Net;
import com.sololeveling.SoloLeveling;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.locale.Language;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * The client test's last part: the System bars, the enemy nameplates and the sealed-realm box, photographed in survival
 * at GUI scale 2 and 3 (run/client/screenshots/sl-vitals-*.png).
 */
final class HudShots {
   private static final String[] KEYS = {"system.solo_leveling.realm.heading", "system.solo_leveling.realm.nether", "system.solo_leveling.realm.end",
      "system.solo_leveling.realm.detail", "command.solo_leveling.realm.show", "command.solo_leveling.realm.nether", "command.solo_leveling.realm.end",
      "hud.solo_leveling.bar.health", "hud.solo_leveling.bar.armor", "hud.solo_leveling.bar.food", "hud.solo_leveling.bar.mount"};
   private static final List<Integer> MOBS = new ArrayList<>();
   private static boolean rideChecked;

   private HudShots() {
   }

   private static ServerPlayer player(MinecraftServer server) {
      return server.getPlayerList().getPlayers().getFirst();
   }

   static void setUp(Minecraft mc, MinecraftServer server, BiConsumer<String, Boolean> check) {
      for (String key : KEYS) {
         check.accept("lang has " + key, Language.getInstance().has(key));
      }
      check.accept("a plate is drawn near, faded at 21 blocks, gone at 25", Nameplates.alpha(43, true, false, 10.0) == 1.0F
         && Math.abs(Nameplates.alpha(43, true, false, 21.0) - 0.5F) < 0.01F && Nameplates.alpha(43, true, false, 25.0) == 0.0F);
      check.accept("no plate for the invisible, the dying or the unlevelled", Nameplates.alpha(43, true, true, 5.0) == 0.0F
         && Nameplates.alpha(43, false, false, 5.0) == 0.0F && Nameplates.alpha(0, true, false, 5.0) == 0.0F);
      CombatHud.clear();
      rideChecked = false;
      PartyClient.clear();
      SystemHud.clear();
      mc.options.guiScale().set(2);
      mc.resizeDisplay();
      server.execute(() -> {
         ServerPlayer player = player(server);
         ServerLevel level = player.serverLevel();
         server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "time set noon");
         int x = player.getBlockX() - 200;
         int z = player.getBlockZ() + 300;
         int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
         player.setGameMode(GameType.SURVIVAL);
         player.teleportTo(level, x + 0.5, y, z + 0.5, java.util.Set.of(), 180.0F, 8.0F);
         player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
         player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
         player.removeAllEffects();
         player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 2400, 1));
         player.setHealth(player.getMaxHealth() * 0.65F);
         player.getFoodData().setFoodLevel(14);
         player.getFoodData().setSaturation(3.0F);
         Sys.data(player).level = 12;
         player.syncData(SoloLeveling.DATA);
         MOBS.clear();
         // three enemies at three distances and ranks; the far one carries a visible name, so its plate sits above it
         spawn(level, EntityType.HUSK, x + 2.0, y, z - 5.0, 6, null);
         spawn(level, EntityType.SPIDER, x - 2.5, y, z - 8.5, 43, null);
         spawn(level, EntityType.CREEPER, x + 9.5, y, z - 15.5, 85, "Ashen Warden");
      });
   }

   private static void spawn(ServerLevel level, EntityType<? extends Mob> type, double x, double y, double z, int mobLevel, String name) {
      Mob mob = type.create(level);
      mob.setNoAi(true);
      mob.setPersistenceRequired();
      mob.moveTo(x, y, z, 0.0F, 0.0F);
      Mobs.setLevel(mob, mobLevel);
      if (name != null) {
         mob.setCustomName(net.minecraft.network.chat.Component.literal(name));
         mob.setCustomNameVisible(true);
      }
      level.addFreshEntity(mob);
      MOBS.add(mob.getId());
   }

   /** One tick of the run, counted from the setup. True when it is over. */
   static boolean step(Minecraft mc, MinecraftServer server, int t, BiConsumer<String, Boolean> check) {
      switch (t) {
         case 40 -> {
            check.accept("the vitals test player is in survival", mc.gameMode.canHurtPlayer());
            int levelled = 0;
            for (int id : MOBS) {
               if (mc.level.getEntity(id) instanceof Mob mob && Mobs.level(mob) > 0) {
                  levelled++;
               }
            }
            check.accept("the three enemies and their levels reached the client", levelled == 3);
            SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.REALM_SEALED, 0, 30));
         }
         case 60 -> shoot(mc, "sl-vitals-scale2.png");
         case 65 -> {
            mc.options.guiScale().set(3);
            mc.resizeDisplay();
            SystemHud.clear();
            SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.REALM_SEALED, 1, 60));
         }
         case 90 -> shoot(mc, "sl-vitals-scale3.png");
         case 95 -> server.execute(() -> {
            // on a horse: its bar takes the food bar's place
            ServerPlayer player = player(server);
            var horse = EntityType.HORSE.create(player.serverLevel());
            horse.moveTo(player.getX(), player.getY(), player.getZ(), 180.0F, 0.0F);
            horse.setTamed(true);
            horse.setNoAi(true);
            player.serverLevel().addFreshEntity(horse);
            horse.setHealth(horse.getMaxHealth() * 0.4F);
            player.startRiding(horse, true);
            player.removeEffect(MobEffects.ABSORPTION);
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 2400, 0));
         });
         case 125, 126, 127, 128, 129 -> {
            // the ride can reach the client a few ticks late (this check failed twice when made once at 125): wait for it
            if (!rideChecked && (mc.player.getVehicle() != null || t == 129)) {
               rideChecked = true;
               check.accept("the hunter rides", mc.player.getVehicle() != null);
               shoot(mc, "sl-vitals-mount-scale3.png");
            }
         }
         case 130 -> {
            mc.options.guiScale().set(2);
            mc.resizeDisplay();
            SystemHud.clear();
            server.execute(() -> {
               // wither, Hunger and low health, off the horse
               ServerPlayer player = player(server);
               player.stopRiding();
               player.removeAllEffects();
               player.addEffect(new MobEffectInstance(MobEffects.WITHER, 2400, 0));
               player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 2400, 0));
               player.setHealth(player.getMaxHealth() * 0.2F);
               player.getFoodData().setFoodLevel(5);
               player.getFoodData().setSaturation(0.0F);
            });
         }
         case 150 -> shoot(mc, "sl-vitals-effects-scale2.png");
         case 155 -> {
            server.execute(() -> {
               ServerPlayer player = player(server);
               player.removeAllEffects();
               player.setGameMode(GameType.CREATIVE);
            });
            return true;
         }
         default -> {
         }
      }
      return false;
   }

   private static void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> {
      });
   }
}
