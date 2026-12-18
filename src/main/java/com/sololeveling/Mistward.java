package com.sololeveling;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.function.BiPredicate;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Mistward: the free skill that makes a hunter immune to the fog wall round the centre region (the Hollow Crown
 * mod; design in docs/HOLLOW_CROWN.md, "The fog wall"). Reaching level 85 gives the skill and the fog lifts for that
 * hunter alone. The quest that names that level is the guide line's third step ({@link Guide.Step#LEVEL}); the fog's
 * warning points at it instead of setting a quest of its own (owner's form, 2026-12-18: one line, not two).
 * Hollow Crown owns the wall and is reached by reflection, so nothing here needs it to compile or load: without it
 * the skill is still earned and simply has no fog to lift. The name is a placeholder like every other.
 */
public final class Mistward {
   public static final String MODID = "hollow_crown";
   public static final int LEVEL = 85;
   private static final String EARNED = "mistward";
   private static boolean linked, broken;
   private static Method lift, lifted;

   private Mistward() {
   }

   public static boolean earned(PlayerData data) {
      return data.num(EARNED) == 1;
   }

   /** True once the System has told this hunter to reach level 85: the guide line has come to that step. */
   public static boolean questGiven(PlayerData data) {
      return Guide.reached(data, Guide.Step.LEVEL);
   }

   /** Gives the skill if the hunter has the level for it. Returns true when it was given now. */
   public static boolean check(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (earned(data) || data.level < LEVEL) {
         return false;
      }
      data.num(EARNED, 1);
      player.syncData(SoloLeveling.DATA);
      PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.MISTWARD, LEVEL, 0));
      return true;
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 7 || player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         return;
      }
      check(player);
      // the wall is told every second, not only on the day the skill is earned: a save from before either mod, a
      // level set by command and a fresh login all end up right
      if (link() && earned(Sys.data(player))) {
         try {
            if (!(boolean) lifted.invoke(null, player)) {
               lift.invoke(null, player, true);
            }
         } catch (ReflectiveOperationException | RuntimeException e) {
            fail(e);
         }
      }
   }

   /** Finds Hollow Crown's fog wall and gives it the System's voice. False when that mod is not there. */
   private static boolean link() {
      if (linked || broken) {
         return linked;
      }
      if (!ModList.get().isLoaded(MODID)) {
         broken = true;
         return false;
      }
      try {
         Class<?> wall = Class.forName("com.hollowcrown.FogWall");
         lift = wall.getMethod("lift", ServerPlayer.class, boolean.class);
         lifted = wall.getMethod("lifted", Player.class);
         Field voice = wall.getField("voice");
         BiPredicate<ServerPlayer, String> speak = Mistward::speak;
         voice.set(null, speak);
         linked = true;
      } catch (ReflectiveOperationException | RuntimeException e) {
         fail(e);
      }
      return linked;
   }

   private static void fail(Exception e) {
      linked = false;
      broken = true;
      com.mojang.logging.LogUtils.getLogger().warn("Hollow Crown fog wall link turned off: {}", e.toString());
   }

   /** The fog's warnings, said by the System. The kinds are Hollow Crown's: warn, throw, pearl, lift. */
   static boolean speak(ServerPlayer player, String kind) {
      PlayerData data = Sys.data(player);
      switch (kind) {
         case "warn" -> {
            // the level is the guide line's to ask for; the fog only says what it needs
            PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.FOG_WARN, LEVEL, data.level));
         }
         case "throw" -> PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.FOG_THROWN, LEVEL, data.level));
         case "pearl" -> PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.FOG_PEARL, 0, 0));
         case "lift" -> {
            // said already by the skill's own message
            return earned(data);
         }
         default -> {
            return false;
         }
      }
      return true;
   }
}
