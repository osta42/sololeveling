package com.sololeveling.client;

import com.sololeveling.Actions;
import com.sololeveling.Floors;
import com.sololeveling.Net;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Spire's floor menu, shown at the dais in the hall. Left: the tower drawn in stages of ten floors, filled as far
 * as the world has climbed. Middle: the ten floors of the chosen stage, laid out bottom to top with the boss's
 * floor across the top. Right: what waits on the chosen floor, and the button that takes the hunter there.
 * A hunter may go to any floor the world has cleared, and the next one. Drawn with fills and text only, in the System's
 * look, with gold for what is won.
 */
public class SpireScreen extends Screen {
   static final int W = 344;
   static final int H = 212;
   private static final int PAD = 12;
   private static final long OPEN_MS = 180L;
   private static final int VIOLET = 0xFFB98CFF;
   private static final int RED = 0xFFFF6B6B;
   private static final int ELITE = 0xFFFFAA33;
   private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
   private static final String[] CHECK = {"....#", "...##", "#.##.", "###..", ".#..."};
   private static final String[] LOCK = {".###.", "#...#", "#...#", "#####", "##.##", "#####"};
   private static final String[] GEM = {"..#..", ".###.", "#####", ".###.", "..#.."};
   private static final String[] UP = {"..#..", ".###.", "#####"};

   private record Hit(int x0, int y0, int x1, int y1, Runnable action) {
      boolean contains(double x, double y) {
         return x >= this.x0 && x < this.x1 && y >= this.y0 && y < this.y1;
      }
   }

   private final long openedAt = System.currentTimeMillis();
   private final List<Hit> hits = new ArrayList<>();
   /** Floors the world has cleared, as the server said when it opened the menu. */
   private final int cleared;
   private final int stages = (Floors.FLOORS + 9) / 10;
   int selected;
   private int mouseX;
   private int mouseY;

   public SpireScreen(int cleared) {
      super(Component.translatable("gui.solo_leveling.spire.title"));
      this.cleared = Math.clamp(cleared, 0, Floors.FLOORS);
      this.selected = this.next();
   }

   /** The highest floor the hunter may enter. */
   private int next() {
      return Math.min(this.cleared + 1, Floors.FLOORS);
   }

   private boolean open(int floor) {
      return floor <= this.next();
   }

   private int stageOf(int floor) {
      return (floor - 1) / 10;
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float a) {
      g.fill(0, 0, this.width, this.height, 0x70020812);
   }

   private boolean over(int x0, int y0, int x1, int y1) {
      return this.mouseX >= x0 && this.mouseX < x1 && this.mouseY >= y0 && this.mouseY < y1;
   }

   private void click(float pitch) {
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, pitch));
   }

   private void select(int floor) {
      int to = Math.clamp(floor, 1, Floors.FLOORS);
      if (to != this.selected) {
         this.selected = to;
         this.click(1.4F);
      }
   }

   /** A value that swings between 0 and 1, for what should draw the eye. */
   private static float pulse() {
      return 0.5F + 0.5F * (float)Math.sin(System.currentTimeMillis() / 260.0);
   }

   private static void pixels(GuiGraphics g, String[] rows, int x, int y, int color) {
      for (int r = 0; r < rows.length; r++) {
         for (int c = 0; c < rows[r].length(); c++) {
            if (rows[r].charAt(c) == '#') {
               g.fill(x + c, y + r, x + c + 1, y + r + 1, color);
            }
         }
      }
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float a) {
      this.renderBackground(g, mouseX, mouseY, a);
      LocalPlayer player = this.minecraft.player;
      if (player == null) {
         return;
      }
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      this.hits.clear();
      int x = (this.width - W) / 2;
      int y = Math.max(4, (this.height - H) / 2);
      float open = Math.clamp((System.currentTimeMillis() - this.openedAt) / (float)OPEN_MS, 0.0F, 1.0F);
      open = 1.0F - (1.0F - open) * (1.0F - open);
      boolean unfolding = open < 1.0F;
      if (unfolding) {
         int half = Math.round((H / 2 + 3) * open);
         g.enableScissor(x - 3, y + H / 2 - half, x + W + 3, y + H / 2 + half);
      }
      Ui.panel(g, x, y, W, H);
      // the heading: the name in gold, the climb so far as a bar under it
      Ui.textScaled(g, this.font, this.title, x + W / 2.0F, y + 8, 1.5F, Ui.GOLD);
      Component climbed = Component.translatable("gui.solo_leveling.spire.cleared", this.cleared, Floors.FLOORS);
      Ui.textRight(g, this.font, climbed, x + W - PAD, y + 11, this.cleared >= Floors.FLOORS ? Ui.GOLD : Ui.DIM);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.sub"), x + PAD, y + 11, Ui.DIM);
      Ui.bar(g, x + PAD, y + 25, W - 2 * PAD, 4, this.cleared / (float)Floors.FLOORS, 0xFFFFE9A0, 0xFFC9962B);
      Ui.divider(g, x + PAD, x + W - PAD, y + 33);

      int top = y + 40;
      int bottom = y + H - 18;
      this.tower(g, x + PAD, top, 78, bottom - top);
      this.floors(g, x + PAD + 78 + 12, top, 112, bottom - top);
      this.detail(g, player, x + PAD + 78 + 12 + 112 + 12, top, W - 2 * PAD - 78 - 112 - 24, bottom - top);
      Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.spire.hint"), x + W / 2, y + H - 13, Ui.FAINT);
      if (unfolding) {
         g.disableScissor();
      }
   }

   // ---------------------------------------------------------------- the tower

   /** The tower in stages, widest at the foot: gold where it is won, bright where the next floor is, dark above. */
   private void tower(GuiGraphics g, int x, int y, int w, int h) {
      int crown = 22;
      int foot = 5;
      int gap = 2;
      int each = (h - crown - foot - gap * (this.stages - 1)) / this.stages;
      int cx = x + w / 2 - 6;
      int shown = this.stageOf(this.selected);
      int base = y + h - foot;
      // the plaza it stands on
      g.fill(x, base + 1, x + w - 12, base + 2, Ui.alpha(Ui.GOLD, 0x70));
      g.fill(x + 6, base + 3, x + w - 18, base + 4, Ui.alpha(Ui.GOLD, 0x30));
      for (int s = 0; s < this.stages; s++) {
         int wide = 54 - Math.round(30.0F * s / Math.max(1, this.stages - 1));
         // three stages of the real tower: a step in at each third
         wide -= s >= this.stages * 2 / 3 ? 4 : s >= this.stages / 3 ? 2 : 0;
         int y1 = base - s * (each + gap);
         int y0 = y1 - each;
         int x0 = cx - wide / 2;
         int x1 = x0 + wide;
         int first = s * 10 + 1;
         int last = Math.min(first + 9, Floors.FLOORS);
         int done = Math.clamp(this.cleared - first + 1, 0, last - first + 1);
         boolean won = done == last - first + 1;
         boolean reach = this.open(first);
         boolean hovered = this.over(x, y0 - 1, x + w, y1 + 1);
         g.fill(x0, y0, x1, y1, reach ? 0xC0081A30 : 0xA0040A14);
         if (done > 0) {
            int fill = Math.max(1, Math.round((each - 2) * done / (float)(last - first + 1)));
            g.fillGradient(x0 + 1, y1 - 1 - fill, x1 - 1, y1 - 1, won ? 0xC0FFE08A : 0x90FFE08A, won ? 0xC0B8842A : 0x90B8842A);
         }
         int edge = won ? Ui.GOLD : reach ? Ui.alpha(Ui.CYAN, 0xA0 + Math.round(0x5F * pulse())) : Ui.FAINT;
         g.renderOutline(x0, y0, wide, each, edge);
         // buttress marks either side of a stage's foot
         g.fill(x0 - 2, y1 - Math.min(5, each / 2), x0 - 1, y1, Ui.alpha(edge, 0x80));
         g.fill(x1 + 1, y1 - Math.min(5, each / 2), x1 + 2, y1, Ui.alpha(edge, 0x80));
         if (each >= 9) {
            Component name = Component.literal(ROMAN[Math.min(s, ROMAN.length - 1)]);
            Ui.textCentered(g, this.font, name, cx, y0 + (each - 8) / 2 + 1, won ? 0xFF2A1C00 : reach ? Ui.TEXT : Ui.FAINT);
         }
         if (s == shown) {
            g.renderOutline(x0 - 2, y0 - 2, wide + 4, each + 4, Ui.BRIGHT);
            pixels(g, new String[] {"#..", "##.", "###", "##.", "#.."}, x1 + 6, y0 + each / 2 - 2, Ui.BRIGHT);
         } else if (hovered) {
            g.renderOutline(x0 - 1, y0 - 1, wide + 2, each + 2, Ui.alpha(Ui.BRIGHT, 0x90));
         }
         int go = this.open(first) ? Math.clamp(this.next(), first, last) : first;
         this.hits.add(new Hit(x, y0 - 1, x + w, y1 + 1, () -> this.select(go)));
      }
      // the crown: ribs closing round a light, under a needle
      int roof = base - this.stages * (each + gap) + gap;
      boolean all = this.cleared >= Floors.FLOORS;
      int gold = all ? Ui.GOLD : Ui.alpha(Ui.GOLD, 0x70);
      g.fill(cx - 9, roof - 2, cx + 10, roof - 1, gold);
      for (int i = 0; i < 9; i++) {
         int out = i < 4 ? 9 + i / 2 : 11 - (i - 4) * 2;
         g.fill(cx - out, roof - 4 - i, cx - out + 1, roof - 2 - i, gold);
         g.fill(cx + out, roof - 4 - i, cx + out + 1, roof - 2 - i, gold);
      }
      g.fill(cx, roof - 21, cx + 1, roof - 11, gold);
      int light = all ? 0xFFC8F4FF : Ui.alpha(Ui.CYAN, 0x60 + Math.round(0x50 * pulse()));
      g.fill(cx - 1, roof - 8, cx + 2, roof - 5, light);
   }

   // ---------------------------------------------------------------- the floors of a stage

   private void floors(GuiGraphics g, int x, int y, int w, int h) {
      int stage = this.stageOf(this.selected);
      int first = stage * 10 + 1;
      int last = Math.min(first + 9, Floors.FLOORS);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.stage", ROMAN[Math.min(stage, ROMAN.length - 1)]), x, y, Ui.BRIGHT);
      Ui.textRight(g, this.font, Component.translatable("gui.solo_leveling.spire.range", first, last), x + w, y, Ui.DIM);
      int gap = 3;
      int rows = 4;
      int cellH = (h - 14 - gap * (rows - 1)) / rows;
      int cellW = (w - 2 * gap) / 3;
      int top = y + 14;
      // the guardian's floor lies across the top; the nine under it rise from the bottom left
      this.cell(g, last, x, top, w, cellH);
      for (int i = 0; i < last - first; i++) {
         int row = i / 3;
         int col = i % 3;
         int cy = top + (rows - 1 - row) * (cellH + gap);
         this.cell(g, first + i, x + col * (cellW + gap), cy, col == 2 ? w - 2 * (cellW + gap) : cellW, cellH);
      }
   }

   private void cell(GuiGraphics g, int floor, int x, int y, int w, int h) {
      boolean guardian = Floors.guardian(floor);
      boolean sovereign = floor >= Floors.FLOORS;
      boolean won = floor <= this.cleared;
      boolean next = floor == this.cleared + 1;
      boolean reach = this.open(floor);
      boolean chosen = floor == this.selected;
      boolean hovered = this.over(x, y, x + w, y + h);
      int accent = sovereign ? RED : guardian ? VIOLET : Ui.CYAN;
      int topFill = won ? 0xD0352A0C : reach ? 0xD00C2A48 : 0xC0060E1A;
      int bottomFill = won ? 0xD0181204 : reach ? 0xD0061426 : 0xC003070E;
      if (hovered && reach) {
         topFill = won ? 0xE04A3A12 : 0xE0143C64;
      }
      g.fillGradient(x, y, x + w, y + h, topFill, bottomFill);
      if (next) {
         int glow = Ui.alpha(accent, 0x30 + Math.round(0x50 * pulse()));
         g.renderOutline(x - 1, y - 1, w + 2, h + 2, glow);
      }
      int edge = won ? Ui.alpha(Ui.GOLD, 0xC0) : next ? accent : reach ? Ui.FRAME : guardian ? Ui.alpha(accent, 0x60) : 0xFF1B3148;
      g.renderOutline(x, y, w, h, edge);
      if (guardian) {
         // a band of the guardian's colour down the left edge
         g.fill(x + 1, y + 1, x + 3, y + h - 1, Ui.alpha(accent, reach ? 0xFF : 0x70));
      }
      int ink = won ? Ui.GOLD : reach ? Ui.TEXT : Ui.FAINT;
      Component number = Component.literal(Integer.toString(floor));
      if (guardian) {
         Ui.textScaled(g, this.font, number, x + 20, y + (h - 12) / 2.0F, 1.5F, ink);
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.guardian"), x + 36, y + (h - 8) / 2, reach ? accent : Ui.alpha(accent, 0x90));
         pixels(g, GEM, x + w - 22, y + (h - 5) / 2, reach ? accent : Ui.alpha(accent, 0x70));
      } else {
         Ui.textScaled(g, this.font, number, x + w / 2.0F, y + (h - 12) / 2.0F, 1.5F, ink);
         if (Floors.elite(floor)) {
            // an elite's floor: a gem in the corner
            pixels(g, GEM, x + 3, y + h - 8, reach ? ELITE : Ui.alpha(ELITE, 0x70));
         }
      }
      if (won) {
         pixels(g, CHECK, x + w - 8, y + 3, Ui.GOLD);
      } else if (next) {
         pixels(g, UP, x + w - 8, y + 3 + (pulse() > 0.5F ? 0 : 1), accent);
      } else if (!reach) {
         pixels(g, LOCK, x + w - 8, y + 3, Ui.FAINT);
      }
      if (chosen) {
         g.renderOutline(x - 2, y - 2, w + 4, h + 4, Ui.BRIGHT);
      }
      this.hits.add(new Hit(x, y, x + w, y + h, () -> this.select(floor)));
   }

   // ---------------------------------------------------------------- the chosen floor

   private void row(GuiGraphics g, int x, int y, int w, String key, Component value, int color) {
      Ui.text(g, this.font, Component.translatable(key), x, y, Ui.DIM);
      Ui.textRight(g, this.font, value, x + w, y, color);
   }

   private void detail(GuiGraphics g, LocalPlayer player, int x, int y, int w, int h) {
      int floor = this.selected;
      boolean guardian = Floors.guardian(floor);
      boolean sovereign = floor >= Floors.FLOORS;
      boolean won = floor <= this.cleared;
      boolean reach = this.open(floor);
      int accent = sovereign ? RED : guardian ? VIOLET : Ui.CYAN;
      g.fillGradient(x - 4, y - 3, x + w + 4, y + h, 0x50102A48, 0x20040A14);
      g.fill(x - 4, y - 3, x - 3, y + h, Ui.alpha(accent, 0x90));
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.floor"), x, y, Ui.DIM);
      g.pose().pushPose();
      g.pose().translate(x, y + 10, 0.0F);
      g.pose().scale(2.5F, 2.5F, 1.0F);
      g.drawString(this.font, Integer.toString(floor), 0, 0, won ? Ui.GOLD : reach ? Ui.BRIGHT : Ui.FAINT, false);
      g.pose().popPose();
      // the floor's state as a chip beside its number
      String state = won ? "cleared" : reach ? "next" : "locked";
      Component chip = Component.translatable("gui.solo_leveling.spire.state." + state);
      int chipColor = won ? Ui.GOLD : reach ? Ui.CYAN : Ui.FAINT;
      int chipW = this.font.width(chip) + 8;
      g.fill(x + w - chipW, y + 14, x + w, y + 26, Ui.alpha(chipColor, 0x28));
      g.renderOutline(x + w - chipW, y + 14, chipW, 12, Ui.alpha(chipColor, 0xC0));
      Ui.text(g, this.font, chip, x + w - chipW + 4, y + 16, chipColor);
      int ry = y + 36;
      if (guardian) {
         pixels(g, GEM, x, ry + 1, accent);
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.boss.line", Floors.bossName(floor)), x + 8, ry, accent);
         ry += 12;
      } else if (Floors.elite(floor)) {
         pixels(g, GEM, x, ry + 1, ELITE);
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.elite.line"), x + 8, ry, ELITE);
         ry += 12;
      }
      Ui.divider(g, x, x + w, ry);
      ry += 5;
      int hunter = Sys.data(player).level;
      // the reward is the hunter's own: in full for their first clear, less for a replay
      boolean first = !Floors.claimed(Sys.data(player), floor);
      this.row(g, x, ry, w, "gui.solo_leveling.spire.level", Component.literal("Lv. " + Floors.mobLevel(floor)), Ui.TEXT);
      this.row(g, x, ry + 12, w, "gui.solo_leveling.spire.enemies", Component.literal(Integer.toString(Floors.enemies(floor))), Ui.TEXT);
      this.row(g, x, ry + 24, w, first ? "gui.solo_leveling.spire.reward" : "gui.solo_leveling.spire.reward.again",
         Component.literal("+" + String.format("%,d", Floors.reward(hunter, floor, first)) + " XP"), first ? Ui.GOLD : Ui.DIM);
      int runes = first ? Floors.runes(floor) : 0;
      if (runes > 0) {
         this.row(g, x, ry + 36, w, "gui.solo_leveling.spire.runes", Component.literal("+" + runes), VIOLET);
      }
      // the button
      int bh = 22;
      int by = y + h - bh - 12;
      boolean hovered = reach && this.over(x, by, x + w, by + bh);
      if (reach) {
         int glow = Ui.alpha(Ui.CYAN, hovered ? 0x90 : 0x30 + Math.round(0x40 * pulse()));
         g.renderOutline(x - 1, by - 1, w + 2, bh + 2, glow);
         g.fillGradient(x, by, x + w, by + bh, hovered ? 0xFF2FA8E0 : 0xFF1C6E9E, hovered ? 0xFF155C86 : 0xFF0C3A58);
         g.fill(x + 1, by + 1, x + w - 1, by + 2, 0x60FFFFFF);
         g.renderOutline(x, by, w, bh, Ui.BRIGHT);
         Component label = Component.translatable(won ? "gui.solo_leveling.spire.again" : "gui.solo_leveling.spire.ascend");
         Ui.textCentered(g, this.font, label, x + w / 2, by + 7, 0xFFFFFFFF);
         this.hits.add(new Hit(x, by, x + w, by + bh, this::ascend));
      } else {
         g.fill(x, by, x + w, by + bh, 0xA0060E1A);
         g.renderOutline(x, by, w, bh, 0xFF1B3148);
         pixels(g, LOCK, x + 8, by + 8, Ui.FAINT);
         Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.spire.locked"), x + w / 2 + 4, by + 7, Ui.FAINT);
      }
      Component under = reach ? Component.translatable("gui.solo_leveling.spire.enter") : Component.translatable("gui.solo_leveling.spire.locked.hint", this.next());
      Ui.textCentered(g, this.font, under, x + w / 2, by + bh + 3, Ui.FAINT);
   }

   /** Asks the server to take the hunter to the chosen floor. The server checks it again. */
   private void ascend() {
      if (!this.open(this.selected)) {
         return;
      }
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BEACON_ACTIVATE, 1.3F));
      PacketDistributor.sendToServer(new Net.Action(Actions.SPIRE_ENTER, this.selected, 0));
      this.onClose();
   }

   @Override
   public boolean mouseClicked(double mx, double my, int button) {
      if (button == 0) {
         for (Hit hit : List.copyOf(this.hits)) {
            if (hit.contains(mx, my)) {
               hit.action().run();
               return true;
            }
         }
      }
      return super.mouseClicked(mx, my, button);
   }

   @Override
   public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
      int stage = Math.clamp(this.stageOf(this.selected) + (scrollY > 0 ? 1 : -1), 0, this.stages - 1);
      int first = stage * 10 + 1;
      this.select(this.open(first) ? Math.clamp(this.next(), first, Math.min(first + 9, Floors.FLOORS)) : first);
      return true;
   }

   @Override
   public boolean keyPressed(int key, int scan, int mods) {
      switch (key) {
         case org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER, org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER, org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE -> this.ascend();
         case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT -> this.select(this.selected + 1);
         case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT -> this.select(this.selected - 1);
         case org.lwjgl.glfw.GLFW.GLFW_KEY_UP -> this.select(this.selected + 3);
         case org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN -> this.select(this.selected - 3);
         default -> {
            return super.keyPressed(key, scan, mods);
         }
      }
      return true;
   }
}
