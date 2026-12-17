package com.sololeveling.client;

import com.sololeveling.Hunts;
import com.sololeveling.PlayerData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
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
   static boolean render(GuiGraphics g, Minecraft mc, PlayerData data, long time, int y) {
      int tier = data.num("hunt.tier");
      long left = (data.time("hunt.until") - time) / 20L;
      if (tier <= 0 || left < 0L || mc.gui.getDebugOverlay().showDebugScreen()) {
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
      int w = Math.max(Math.max(font.width(title) + 12 + font.width(clock), font.width(name)), 24 + font.width(distance)) + 14;
      int x = 6;
      g.fillGradient(x, y, x + w, y + H, 0xB00A1C36, 0xB0030A16);
      g.renderOutline(x, y, w, H, Ui.alpha(color, 0xA0));
      g.fill(x, y, x + 2, y + H, color);
      g.drawString(font, title, x + 7, y + 4, color, true);
      g.drawString(font, clock, x + w - 6 - font.width(clock), y + 4, left < 60L ? RED : Ui.TEXT, true);
      g.drawString(font, name, x + 7, y + 15, Ui.TEXT, true);
      pointer(g, x + 13, y + 30, bearing(mc.player.getX(), mc.player.getZ(), mc.player.getYRot(), mx, mz), color);
      g.drawString(font, distance, x + 24, y + 26, Ui.DIM, true);
      return true;
   }

   /** The player's gate, in the same kind of box: its rank, the clock, and either the way to it or the wave under way. */
   static boolean renderGate(GuiGraphics g, Minecraft mc, PlayerData data, long time, int y) {
      int state = data.num("gate.state");
      long left = (data.time("gate.until") - time) / 20L;
      if (state <= 0 || left < 0L || mc.gui.getDebugOverlay().showDebugScreen()) {
         return false;
      }
      Font font = mc.font;
      com.sololeveling.Rank rank = com.sololeveling.Rank.values()[Math.clamp(data.num("gate.rank"), 0, com.sololeveling.Rank.values().length - 1)];
      boolean red = data.num("gate.red") != 0;
      int color = red ? RED : rank.color;
      Component title = Component.translatable(red ? "hud.solo_leveling.gate.red" : "hud.solo_leveling.gate", rank.name());
      Component clock = Component.literal(left / 60L + ":" + String.format(java.util.Locale.ROOT, "%02d", left % 60L));
      double gx = data.num("gate.x") + 0.5;
      double gz = data.num("gate.z") + 0.5;
      int blocks = (int)Math.round(Math.sqrt((gx - mc.player.getX()) * (gx - mc.player.getX()) + (gz - mc.player.getZ()) * (gz - mc.player.getZ())));
      boolean waiting = state == com.sololeveling.Gates.WAITING;
      Component line = waiting ? Component.translatable("hud.solo_leveling.hunt.distance", blocks)
         : Component.translatable("hud.solo_leveling.gate.wave", data.num("gate.wave"), data.num("gate.waves"), data.num("gate.left"));
      int w = Math.max(font.width(title) + 12 + font.width(clock), (waiting ? 24 : 7) + font.width(line)) + 14;
      int h = 27;
      int x = 6;
      g.fillGradient(x, y, x + w, y + h, 0xB00A1C36, 0xB0030A16);
      g.renderOutline(x, y, w, h, Ui.alpha(color, 0xA0));
      g.fill(x, y, x + 2, y + h, color);
      g.drawString(font, title, x + 7, y + 4, color, true);
      g.drawString(font, clock, x + w - 6 - font.width(clock), y + 4, left < 60L ? RED : Ui.TEXT, true);
      if (waiting) {
         pointer(g, x + 13, y + 19, bearing(mc.player.getX(), mc.player.getZ(), mc.player.getYRot(), gx, gz), color);
         g.drawString(font, line, x + 24, y + 15, Ui.DIM, true);
      } else {
         g.drawString(font, line, x + 7, y + 15, Ui.TEXT, true);
      }
      return true;
   }

   /** The floor of the Spire the player is on. */
   static boolean renderSpire(GuiGraphics g, Minecraft mc, PlayerData data, long time, int y) {
      int floor = data.num("spire.now");
      if (floor <= 0 || mc.gui.getDebugOverlay().showDebugScreen()) {
         return false;
      }
      Font font = mc.font;
      boolean guardian = com.sololeveling.Floors.guardian(floor);
      int color = floor >= com.sololeveling.Floors.FLOORS ? RED : guardian ? 0xFFAA55FF : 0xFF9FD8FF;
      Component title = Component.translatable("hud.solo_leveling.spire", floor, com.sololeveling.Floors.FLOORS);
      boolean rest = data.num("spire.rest") != 0;
      long left = Math.max(0L, (data.time("spire.until") - time + 19L) / 20L);
      Component line = rest ? Component.translatable("hud.solo_leveling.spire.rest", left)
         : Component.translatable(guardian ? "hud.solo_leveling.spire.guardian" : "hud.solo_leveling.spire.left", data.num("spire.left"));
      int w = Math.max(font.width(title), font.width(line)) + 14;
      int h = 27;
      int x = 6;
      g.fillGradient(x, y, x + w, y + h, 0xB00A1C36, 0xB0030A16);
      g.renderOutline(x, y, w, h, Ui.alpha(color, 0xA0));
      g.fill(x, y, x + 2, y + h, color);
      g.drawString(font, title, x + 7, y + 4, color, true);
      g.drawString(font, line, x + 7, y + 15, rest ? Ui.DIM : Ui.TEXT, true);
      return true;
   }

   /** A small scope centred on (cx, cy): a pip on its rim shows where the mark is, at the top when it is dead ahead. */
   private static void pointer(GuiGraphics g, int cx, int cy, float degrees, int color) {
      g.fill(cx - 5, cy - 5, cx + 6, cy + 6, 0xFF06101E);
      g.renderOutline(cx - 5, cy - 5, 11, 11, Ui.alpha(color, 0x70));
      g.fill(cx, cy, cx + 1, cy + 1, Ui.alpha(color, 0x90));
      double rad = Math.toRadians(degrees);
      int px = cx + (int)Math.round(Math.sin(rad) * 3.0);
      int py = cy - (int)Math.round(Math.cos(rad) * 3.0);
      g.fill(px - 1, py - 1, px + 2, py + 2, color);
   }
}
