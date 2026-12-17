package com.sololeveling.client;

import com.sololeveling.Hunts;
import com.sololeveling.PlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

/** The open hunt, under the level label: what the mark is, how long is left, and a pointer that turns towards it. */
final class HuntHud {
   static final int H = 38;
   private static final int GOLD = 0xFFFFC94D;
   private static final int RED = 0xFFFF5A5A;

   private HuntHud() {
   }

   /** Where the pointer aims: degrees clockwise from where the player faces. */
   static float bearing(double fromX, double fromZ, float yaw, double toX, double toZ) {
      float to = (float)Math.toDegrees(Math.atan2(-(toX - fromX), toZ - fromZ));
      return net.minecraft.util.Mth.wrapDegrees(to - yaw);
   }

   /** Draws the box at y and returns true if a hunt is open. */
   static boolean render(GuiGraphicsExtractor g, Minecraft mc, PlayerData data, long time, int y) {
      int tier = data.num("hunt.tier");
      long left = (data.time("hunt.until") - time) / 20L;
      if (tier <= 0 || left < 0L || mc.gui.hud.getDebugOverlay().showDebugScreen()) {
         return false;
      }
      Font font = mc.font;
      int color = tier == Hunts.CALAMITY ? RED : GOLD;
      Entity mark = mc.level.getEntity(data.num("hunt.mark"));
      double mx = mark != null ? mark.getX() : data.num("hunt.x") + 0.5;
      double mz = mark != null ? mark.getZ() : data.num("hunt.z") + 0.5;
      int blocks = (int)Math.round(Math.sqrt((mx - mc.player.getX()) * (mx - mc.player.getX()) + (mz - mc.player.getZ()) * (mz - mc.player.getZ())));
      Component title = Component.translatable(tier == Hunts.CALAMITY ? "hud.solo_leveling.hunt.calamity" : "hud.solo_leveling.hunt");
      Component clock = Component.literal(left / 60L + ":" + String.format(java.util.Locale.ROOT, "%02d", left % 60L));
      Component name = Component.translatable("hud.solo_leveling.hunt.target",
         BuiltInRegistries.ENTITY_TYPE.byId(data.num("hunt.type")).getDescription(), data.num("hunt.level"));
      Component distance = Component.translatable("hud.solo_leveling.hunt.distance", blocks);
      int w = Math.max(Math.max(font.width(title) + 12 + font.width(clock), font.width(name)), 20 + font.width(distance)) + 14;
      int x = 6;
      g.fillGradient(x, y, x + w, y + H, 0xB00A1C36, 0xB0030A16);
      g.outline(x, y, w, H, Ui.alpha(color, 0xA0));
      g.fill(x, y, x + 2, y + H, color);
      g.text(font, title, x + 7, y + 4, color, true);
      g.text(font, clock, x + w - 6 - font.width(clock), y + 4, left < 60L ? RED : Ui.TEXT, true);
      g.text(font, name, x + 7, y + 15, Ui.TEXT, true);
      pointer(g, x + 12, y + 30, bearing(mc.player.getX(), mc.player.getZ(), mc.player.getYRot(), mx, mz), color);
      g.text(font, distance, x + 22, y + 26, Ui.DIM, true);
      return true;
   }

   /** A small arrowhead centred on (cx, cy), pointing up when the mark is dead ahead. */
   private static void pointer(GuiGraphicsExtractor g, float cx, float cy, float degrees, int color) {
      g.pose().pushMatrix();
      g.pose().translate(cx, cy);
      g.pose().rotate((float)Math.toRadians(degrees));
      // a filled arrowhead, one row at a time, with a notch cut from its base
      for (int row = 0; row < 8; row++) {
         int half = (row + 1) / 2;
         int notch = row >= 6 ? row - 5 : 0;
         if (notch > 0) {
            g.fill(-half, row - 4, -notch + 1, row - 3, color);
            g.fill(notch, row - 4, half + 1, row - 3, color);
         } else {
            g.fill(-half, row - 4, half + 1, row - 3, color);
         }
      }
      g.pose().popMatrix();
   }
}
