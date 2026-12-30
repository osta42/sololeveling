package com.sololeveling.client;

import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;

/**
 * Riding one of Saint's Dragons, that mod draws the dragon's own large health bar and its breath gauge where the game's hearts are,
 * and takes the hearts away. The System's bars stand there and stay, so the two lay on each other (owner, 2026-12-29: "move the
 * boss bar as you mount so it doesnt overlap with the healkth bars and stuff"). Here the dragon's group is lifted just over the
 * System's bars, and what the game writes above those (the held item's name, the action bar, chat) goes up with it. docs/PETS.md
 */
public final class DragonHud {
   private static final String MOD = "saintsdragons";
   /** The rows of pixels over the screen's lower edge that the group really covers, by the dragon mod's own numbers and pictures. */
   private static final int GAUGE_FOOT = 22, BAR_FOOT = 36, LOW_BAR_FOOT = 30, BAR_TOP = 57, CHARGE_TOP = 81;
   /** Dragons with a breath gauge under the bar, and those whose bar the mod draws six pixels lower. */
   private static final Set<String> GAUGED = Set.of("raevyx", "ignivorus", "volitans"), LOW = Set.of("cindervane", "varasuchus");
   /** Room between the System's bars and the group. */
   private static final int GAP = 2;
   /** How high the System's bars reach now, as the game counts it (39: there are none). */
   private static int stack = 39;
   private static java.lang.reflect.Method visible;
   private static boolean broken;
   /** For the pictures: how it looked before. */
   static boolean off;

   private DragonHud() {
   }

   /** The dragon this hunter rides whose bar is on screen, by its name in the mod; null for none. */
   static String ridden(Minecraft mc) {
      Entity vehicle = mc.player == null ? null : mc.player.getVehicle();
      if (vehicle == null || off || broken || !ModList.get().isLoaded(MOD)) {
         return null;
      }
      ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(vehicle.getType());
      return id.getNamespace().equals(MOD) && !id.getPath().equals("nulljaw") && shown() ? id.getPath() : null;
   }

   /** The dragon mod has a key that hides its bars. */
   private static boolean shown() {
      try {
         if (visible == null) {
            visible = Class.forName("com.leon.saintsdragons.client.ui.DragonUIRegistry").getMethod("isUIVisible");
         }
         return (boolean)visible.invoke(null);
      } catch (ReflectiveOperationException e) {
         broken = true; // another version of the mod: everything stays where it was
         return false;
      }
   }

   /** How far this dragon's group goes up over bars that reach this high. */
   static int lift(String dragon, int stack) {
      // the topmost bar begins ten pixels under the next free row
      return stack <= 39 ? 0 : Math.max(0, stack - 10 + GAP - (GAUGED.contains(dragon) ? GAUGE_FOOT : LOW.contains(dragon) ? LOW_BAR_FOOT : BAR_FOOT));
   }

   /** The lower edge of the screen as the dragon mod's bars are told it. */
   public static int foot(int height) {
      String dragon = ridden(Minecraft.getInstance());
      return dragon == null ? height : height - lift(dragon, stack);
   }

   /** After the System's bars: takes the room the group stands in, so that whatever follows is written above it. */
   static void room(Minecraft mc) {
      Gui gui = mc.gui;
      stack = Math.max(gui.leftHeight, gui.rightHeight);
      String dragon = ridden(mc);
      if (dragon != null) {
         int up = lift(dragon, stack) + (dragon.equals("ignivorus") ? CHARGE_TOP : BAR_TOP) + 11;
         gui.leftHeight = Math.max(gui.leftHeight, up);
         gui.rightHeight = Math.max(gui.rightHeight, up);
      }
   }
}
