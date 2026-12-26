package com.sololeveling.client;

import com.sololeveling.Actions;
import com.sololeveling.Families;
import com.sololeveling.Floors;
import com.sololeveling.Net;
import com.sololeveling.Party;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The descent's floor menu, opened at the lift's dial. All twenty floors on one page: two rows of ten, floor 1 at the
 * top left and the way down row by row to floor 20 at the bottom right, each ten ending in its boss. Under the
 * floors, the hunter's party and who stands in the hall. On the right, the chosen floor: the family holding it and its
 * twist, the monsters, whether the hunter's own first-clear reward still waits, and the button that goes there.
 * Progress is the world's; rewards are the hunter's own (the server sends which they have had). Drawn with fills and
 * text only, in the System's look, with gold for what is won.
 */
public class SpireScreen extends Screen {
   static final int W = 420;
   static final int H = 238;
   private static final int PAD = 12;
   private static final long OPEN_MS = 180L;
   private static final int VIOLET = 0xFFB98CFF;
   private static final int RED = 0xFFFF6B6B;
   private static final int ELITE = 0xFFFFAA33;
   private static final int GREEN = 0xFF6BE59A;
   private static final String[] ROMAN = {"I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
   private static final String[] CHECK = {"....#", "...##", "#.##.", "###..", ".#..."};
   private static final String[] LOCK = {".###.", "#...#", "#...#", "#####", "##.##", "#####"};
   private static final String[] GEM = {"..#..", ".###.", "#####", ".###.", "..#.."};
   private static final String[] DOWN = {"#####", ".###.", "..#.."};
   private static final String[] CROWN = {"#.#.#", "#####", "#####"};
   /** The grid: ten cells a row, two rows. */
   private static final int COLS = 10;
   private static final int CELL_W = 22;
   private static final int CELL_H = 32;
   private static final int GAP = 2;
   private static final int ROW_GAP = 7;
   private static final int LABEL = 16;
   private static final int GRID_W = LABEL + COLS * CELL_W + (COLS - 1) * GAP;
   /** How long after asking the party the button waits before trusting the party's own state. */
   private static final long ASK_MS = 1500L;

   private record Hit(int x0, int y0, int x1, int y1, Runnable action) {
      boolean contains(double x, double y) {
         return x >= this.x0 && x < this.x1 && y >= this.y0 && y < this.y1;
      }
   }

   private final long openedAt = System.currentTimeMillis();
   private final List<Hit> hits = new ArrayList<>();
   /** What the server said when it opened the menu. */
   private final Net.SpireMenu menu;
   /** Floors the world has cleared. */
   private final int cleared;
   private final int rows = (Floors.FLOORS + COLS - 1) / COLS;
   int selected;
   private int mouseX;
   private int mouseY;
   /** When the hunter asked their party to go, or 0. */
   private long askedAt;

   public SpireScreen(Net.SpireMenu menu) {
      super(Component.translatable("gui.solo_leveling.spire.title"));
      this.menu = menu;
      this.cleared = Math.clamp(menu.cleared(), 0, Floors.FLOORS);
      this.selected = menu.look() > 0 ? Math.clamp(menu.look(), 1, Floors.FLOORS) : this.next();
   }

   /** True when another member of the party chooses and this hunter only looks on. */
   private boolean watching() {
      return !this.menu.chooser().isEmpty();
   }

   /** The chooser has picked out another floor. */
   void follow(int floor) {
      if (this.watching()) {
         this.selected = Math.clamp(floor, 1, Floors.FLOORS);
      }
   }

   @Override
   public void onClose() {
      if (this.party()) {
         PacketDistributor.sendToServer(new Net.Action(Actions.SPIRE_CLOSE, 0, 0));
      }
      super.onClose();
   }

   /** The highest floor the hunter may enter. */
   private int next() {
      return Math.min(this.cleared + 1, Floors.FLOORS);
   }

   private boolean open(int floor) {
      return floor <= this.next();
   }

   /** Whether the hunter has had their own first-clear reward for a floor. */
   private boolean taken(int floor) {
      return this.menu.taken(floor);
   }

   private int firstClears() {
      return Long.bitCount(this.menu.mine() & (Floors.FLOORS >= 64 ? -1L : (1L << Floors.FLOORS) - 1L));
   }

   /** True with a party of more than the hunter. */
   private boolean party() {
      return this.menu.mates().size() > 1;
   }

   /** While the party is being asked whether it is ready. */
   private boolean asking() {
      if (this.askedAt == 0L) {
         return false;
      }
      if (System.currentTimeMillis() - this.askedAt < ASK_MS || (PartyClient.state.flags() & Net.PartyState.CHECKING) != 0) {
         return true;
      }
      this.askedAt = 0L;
      return false;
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
      if (to != this.selected && !this.watching()) {
         this.selected = to;
         this.click(1.4F);
         if (this.party()) {
            PacketDistributor.sendToServer(new Net.Action(Actions.SPIRE_LOOK, to, 0));
         }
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

   private static int accent(int floor) {
      return floor >= Floors.FLOORS ? RED : Floors.guardian(floor) ? VIOLET : Ui.CYAN;
   }

   /** A translated line, or null when the key is not in the language (another part of the mod may not be there yet). */
   private static Component optional(String key) {
      return Language.getInstance().has(key) ? Component.translatable(key) : null;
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
      // the heading: the name in gold, the world's climb as a bar under it
      Ui.textScaled(g, this.font, this.title, x + W / 2.0F, y + 8, 1.5F, Ui.GOLD);
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.sub"), x + PAD, y + 11, Ui.DIM);
      Component climbed = Component.translatable("gui.solo_leveling.spire.cleared", this.cleared, Floors.FLOORS);
      Ui.textRight(g, this.font, climbed, x + W - PAD, y + 11, this.cleared >= Floors.FLOORS ? Ui.GOLD : Ui.TEXT);
      Ui.bar(g, x + PAD, y + 25, W - 2 * PAD, 4, this.cleared / (float)Floors.FLOORS, 0xFFFFE9A0, 0xFFC9962B);
      // a tick under the bar at every guardian
      for (int f = 10; f < Floors.FLOORS; f += 10) {
         int tx = x + PAD + 1 + Math.round((W - 2 * PAD - 2) * f / (float)Floors.FLOORS);
         g.fill(tx, y + 24, tx + 1, y + 30, Ui.alpha(VIOLET, f <= this.cleared ? 0xFF : 0x90));
      }
      Ui.divider(g, x + PAD, x + W - PAD, y + 34);

      int top = y + 42;
      int bottom = y + H - 18;
      int gridH = this.grid(g, x + PAD, top);
      this.legend(g, x + PAD, top + gridH + 5, GRID_W);
      this.party(g, player, x + PAD, top + gridH + 21, GRID_W, bottom - (top + gridH + 21));
      int dx = x + PAD + GRID_W + 14;
      this.detail(g, player, dx, top, x + W - PAD - dx, bottom - top);
      Ui.textCentered(g, this.font, Component.translatable(this.watching() ? "gui.solo_leveling.spire.hint.watch" : "gui.solo_leveling.spire.hint"), x + W / 2, y + H - 13, Ui.FAINT);
      if (unfolding) {
         g.disableScissor();
      }
   }

   // ---------------------------------------------------------------- the twenty floors

   /** Draws the grid and returns its height. Floor 1 is top left; each row is a ten, its boss at the right end. */
   private int grid(GuiGraphics g, int x, int y) {
      int h = this.rows * CELL_H + (this.rows - 1) * ROW_GAP;
      for (int r = 0; r < this.rows; r++) {
         int stage = r;
         int cy = y + r * (CELL_H + ROW_GAP);
         int first = stage * COLS + 1;
         int last = Math.min(first + COLS - 1, Floors.FLOORS);
         boolean won = this.cleared >= last;
         boolean reach = this.open(first);
         boolean here = this.selected >= first && this.selected <= last;
         // the ten's numeral, and a rail behind its cells
         Component name = Component.literal(ROMAN[Math.min(stage, ROMAN.length - 1)]);
         Ui.textCentered(g, this.font, name, x + LABEL / 2 - 1, cy + (CELL_H - 8) / 2 + 1, won ? Ui.GOLD : here ? Ui.BRIGHT : reach ? Ui.DIM : Ui.FAINT);
         if (here) {
            g.fill(x, cy + 2, x + 1, cy + CELL_H - 2, Ui.BRIGHT);
         }
         int railY = cy + CELL_H / 2;
         g.fill(x + LABEL - 2, railY, x + GRID_W, railY + 1, Ui.alpha(won ? Ui.GOLD : Ui.CYAN, won ? 0x50 : 0x24));
         for (int f = first; f <= last; f++) {
            int col = f - first;
            this.cell(g, f, x + LABEL + col * (CELL_W + GAP), cy, CELL_W, CELL_H);
         }
      }
      return h;
   }

   private void cell(GuiGraphics g, int floor, int x, int y, int w, int h) {
      boolean guardian = Floors.guardian(floor);
      boolean elite = Floors.elite(floor);
      boolean won = floor <= this.cleared;
      boolean next = floor == this.cleared + 1;
      boolean reach = this.open(floor);
      boolean chosen = floor == this.selected;
      boolean hovered = this.over(x, y, x + w, y + h);
      int accent = accent(floor);
      int topFill;
      int bottomFill;
      if (guardian) {
         topFill = won ? 0xE0453314 : reach ? 0xE02A1650 : 0xC0120A22;
         bottomFill = won ? 0xE01C1406 : reach ? 0xE0120828 : 0xC006040E;
      } else {
         topFill = won ? 0xD0352A0C : reach ? 0xD00C2A48 : 0xC0060E1A;
         bottomFill = won ? 0xD0181204 : reach ? 0xD0061426 : 0xC003070E;
      }
      if (hovered) {
         topFill = won ? 0xE04A3A12 : reach ? 0xE0143C64 : 0xD00C1828;
      }
      g.fillGradient(x, y, x + w, y + h, topFill, bottomFill);
      if (next) {
         int glow = Ui.alpha(accent, 0x30 + Math.round(0x60 * pulse()));
         g.renderOutline(x - 1, y - 1, w + 2, h + 2, glow);
      }
      int edge = won ? Ui.alpha(Ui.GOLD, 0xC0) : next ? accent : guardian ? Ui.alpha(accent, reach ? 0xC0 : 0x60) : reach ? Ui.FRAME : 0xFF1B3148;
      g.renderOutline(x, y, w, h, edge);
      // the family holding the floor, as a line along its foot
      Families.Family family = Floors.family(floor);
      if (family != null) {
         g.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, Ui.alpha(family.color, reach ? 0xD0 : 0x50));
      } else {
         g.fill(x + 1, y + 1, x + w - 1, y + 2, Ui.alpha(accent, reach ? 0xFF : 0x70));
      }
      int ink = won ? Ui.GOLD : reach ? Ui.TEXT : Ui.FAINT;
      Ui.textCentered(g, this.font, Component.literal(Integer.toString(floor)), x + w / 2 + 1, y + 7, ink);
      // what the floor is, bottom left; where it stands, bottom right
      int iy = y + h - 9;
      boolean marked = guardian || elite;
      if (guardian) {
         pixels(g, CROWN, x + 3, iy + 1, reach ? accent : Ui.alpha(accent, 0x70));
      } else if (elite) {
         pixels(g, GEM, x + 3, iy, reach ? ELITE : Ui.alpha(ELITE, 0x70));
      }
      int sx = marked ? x + w - 8 : x + (w - 5) / 2;
      if (won) {
         pixels(g, CHECK, sx, iy, this.taken(floor) ? Ui.GOLD : Ui.alpha(Ui.GOLD, 0x80));
      } else if (next) {
         pixels(g, DOWN, sx, iy + 1 + (pulse() > 0.5F ? 0 : 1), accent);
      } else if (!reach) {
         pixels(g, LOCK, sx, iy - 1, Ui.alpha(Ui.FAINT, 0xC0));
      }
      // a small gold point while the hunter's own first-clear reward still waits on a floor they may enter
      if (reach && !this.taken(floor)) {
         g.fill(x + w - 3, y + 2, x + w - 2, y + 3, Ui.alpha(Ui.GOLD, 0xA0 + Math.round(0x5F * pulse())));
      }
      if (chosen) {
         g.renderOutline(x - 2, y - 2, w + 4, h + 4, Ui.BRIGHT);
      } else if (hovered) {
         g.renderOutline(x - 1, y - 1, w + 2, h + 2, Ui.alpha(Ui.BRIGHT, 0x90));
      }
      this.hits.add(new Hit(x, y, x + w, y + h, () -> this.select(floor)));
   }

   /** A reward's XP: whole up to 9,999, from there in thousands (31.7k), or the row's two halves meet on the last floors. */
   private static String worth(long xp) {
      return xp < 10_000L ? String.format("%,d", xp) : String.format("%.1fk", xp / 1000.0);
   }

   /** One line under the floors: what the marks mean, and how many first-clear rewards the hunter has had. */
   private void legend(GuiGraphics g, int x, int y, int w) {
      int lx = x + LABEL;
      lx = this.key(g, lx, y, CROWN, 1, VIOLET, "gui.solo_leveling.spire.key.guardian");
      lx = this.key(g, lx, y, GEM, 0, ELITE, "gui.solo_leveling.spire.key.elite");
      Component mine = Component.translatable("gui.solo_leveling.spire.mine", this.firstClears(), Floors.FLOORS);
      Component waiting = Component.translatable("gui.solo_leveling.spire.key.waiting");
      // the gold point's key, only where it does not run into the count at the right
      if (lx + 6 + this.font.width(waiting) + 8 <= x + w - this.font.width(mine)) {
         g.fill(lx + 2, y + 3, lx + 3, y + 4, Ui.GOLD);
         Ui.text(g, this.font, waiting, lx + 6, y, Ui.DIM);
      }
      Ui.textRight(g, this.font, mine, x + w, y, Ui.DIM);
   }

   private int key(GuiGraphics g, int x, int y, String[] glyph, int dy, int color, String key) {
      pixels(g, glyph, x, y + 1 + dy, color);
      Component label = Component.translatable(key);
      Ui.text(g, this.font, label, x + 8, y, Ui.DIM);
      return x + 8 + this.font.width(label) + 9;
   }

   // ---------------------------------------------------------------- the party

   /** Whether a party member stands in the hall now: seen live when near enough to be seen, else as the server said. */
   private boolean inHall(LocalPlayer player, Net.SpireMenu.Mate mate) {
      if (mate.is(Net.SpireMenu.SELF)) {
         return true;
      }
      Player seen = player.level().getPlayerByUUID(mate.id());
      if (seen == null) {
         return mate.is(Net.SpireMenu.HALL);
      }
      return Math.abs(seen.getY() - player.getY()) <= 2.5 && seen.getX() * seen.getX() + seen.getZ() * seen.getZ() <= 12.0 * 12.0;
   }

   /** The answer a member has given in the running ready check, 0 when none is running. */
   private static int answer(Net.SpireMenu.Mate mate) {
      if ((PartyClient.state.flags() & Net.PartyState.CHECKING) == 0) {
         return 0;
      }
      for (Net.PartyState.Member member : PartyClient.state.members()) {
         if (member.id().equals(mate.id())) {
            return member.ready();
         }
      }
      return 0;
   }

   private void party(GuiGraphics g, LocalPlayer player, int x, int y, int w, int h) {
      g.fillGradient(x, y, x + w, y + h, 0x40102A48, 0x18040A14);
      g.renderOutline(x, y, w, h, 0x601F5578);
      List<Net.SpireMenu.Mate> mates = this.menu.mates();
      if (!this.party()) {
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.party.solo"), x + 6, y + 5, Ui.BRIGHT);
         List<FormattedCharSequence> lines = this.font.split(Component.translatable("gui.solo_leveling.spire.party.solo.hint"), w - 12);
         // three lines where the box has the room for them
         for (int i = 0; i < Math.min(Math.max(2, (h - 18) / 9), lines.size()); i++) {
            g.drawString(this.font, lines.get(i), x + 6, y + 16 + i * 9, Ui.DIM, false);
         }
         return;
      }
      boolean checking = (PartyClient.state.flags() & Net.PartyState.CHECKING) != 0;
      int going = 0;
      for (Net.SpireMenu.Mate mate : mates) {
         if (mate.is(Net.SpireMenu.ONLINE) && this.inHall(player, mate)) {
            going++;
         }
      }
      Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.party", mates.size(), Party.MAX_SIZE), x + 6, y + 5, Ui.BRIGHT);
      Component status = checking ? Component.translatable("gui.solo_leveling.spire.party.checking")
         : Component.translatable("gui.solo_leveling.spire.party.going", going, mates.size());
      Ui.textRight(g, this.font, status, x + w - 6, y + 5, checking ? Ui.alpha(Ui.CYAN, 0xA0 + Math.round(0x5F * pulse())) : Ui.DIM);
      int colW = (w - 12 - 6) / 2;
      for (int i = 0; i < mates.size(); i++) {
         Net.SpireMenu.Mate mate = mates.get(i);
         int mx = x + 6 + i % 2 * (colW + 6);
         int my = y + 18 + i / 2 * 13;
         boolean online = mate.is(Net.SpireMenu.ONLINE);
         boolean hall = online && this.inHall(player, mate);
         g.fill(mx, my - 1, mx + colW, my + 10, hall ? 0x30163C5C : 0x18081420);
         int nx = mx + 3;
         if (mate.is(Net.SpireMenu.LEADER)) {
            PartyClient.leaderMark(g, mx + 2, my + 1);
            nx = mx + 10;
         }
         int ready = answer(mate);
         Component state = !online ? Component.translatable("gui.solo_leveling.spire.party.offline")
            : hall ? Component.translatable("gui.solo_leveling.spire.party.hall") : Component.translatable("gui.solo_leveling.spire.party.away");
         int stateW = ready > 0 ? 9 : this.font.width(state);
         String name = this.font.plainSubstrByWidth(mate.name(), colW - (nx - mx) - stateW - 6);
         Ui.text(g, this.font, Component.literal(name), nx, my + 1, mate.is(Net.SpireMenu.SELF) ? Ui.BRIGHT : online ? Ui.TEXT : Ui.FAINT);
         if (ready > 0) {
            PartyClient.mark(g, mx + colW - 10, my, ready);
         } else {
            Ui.textRight(g, this.font, state, mx + colW - 2, my + 1, !online ? Ui.FAINT : hall ? GREEN : ELITE);
         }
      }
   }

   // ---------------------------------------------------------------- the chosen floor

   private void row(GuiGraphics g, int x, int y, int w, Component label, Component value, int color) {
      Ui.text(g, this.font, label, x, y, Ui.DIM);
      Ui.textRight(g, this.font, value, x + w, y, color);
   }

   private void detail(GuiGraphics g, LocalPlayer player, int x, int y, int w, int h) {
      int floor = this.selected;
      boolean guardian = Floors.guardian(floor);
      boolean won = floor <= this.cleared;
      boolean reach = this.open(floor);
      boolean first = !this.taken(floor);
      int accent = accent(floor);
      Families.Family family = Floors.family(floor);
      int tint = family != null ? family.color : accent;
      g.fillGradient(x - 4, y - 3, x + w + 4, y + h, 0x50102A48, 0x20040A14);
      g.fill(x - 4, y - 3, x - 3, y + h, Ui.alpha(tint, 0x90));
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
      int ry = y + 35;
      // who holds it: the boss, or the family (and the elite at its head)
      if (guardian) {
         pixels(g, CROWN, x, ry + 2, accent);
         Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.boss.line", Floors.bossName(floor)), x + 8, ry, accent);
         ry += 11;
      } else if (family != null) {
         g.fill(x, ry + 1, x + 5, ry + 6, family.color);
         g.renderOutline(x - 1, ry, 7, 7, Ui.alpha(family.color, 0x60));
         Component held = Component.translatable("gui.solo_leveling.spire.family", Component.translatable("family.solo_leveling." + family.id()));
         Ui.text(g, this.font, held, x + 9, ry, family.color);
         ry += 11;
         if (Floors.elite(floor)) {
            pixels(g, GEM, x, ry + 1, ELITE);
            Ui.text(g, this.font, Component.translatable("gui.solo_leveling.spire.elite.line"), x + 9, ry, ELITE);
            ry += 11;
         }
      }
      // the family's twist, when this mod knows one (its words come from the language; none means nothing is shown)
      if (family != null) {
         com.sololeveling.FloorPlan plan = com.sololeveling.FloorPlan.of(floor);
         String words = plan != null && plan.ownTwist() ? "floor" + com.sololeveling.FloorPlan.two(floor) + ".twist" : "spire.solo_leveling.twist." + family.id();
         Component twist = optional(words);
         if (twist != null) {
            ry += 2;
            Component label = Component.translatable("gui.solo_leveling.spire.twist");
            Ui.text(g, this.font, label, x, ry, Ui.FAINT);
            String name = this.font.plainSubstrByWidth(twist.getString(), w - this.font.width(label) - 4);
            Ui.text(g, this.font, Component.literal(name), x + this.font.width(label) + 4, ry, Ui.alpha(tint, 0xFF));
            ry += 10;
            Component desc = optional(words + ".desc");
            if (desc != null) {
               List<FormattedCharSequence> lines = this.font.split(desc, w);
               for (int i = 0; i < Math.min(3, lines.size()); i++) {
                  g.drawString(this.font, lines.get(i), x, ry, Ui.DIM, false);
                  ry += 9;
               }
            }
         }
      }
      ry += 2;
      Ui.divider(g, x, x + w, ry);
      ry += 5;
      int hunter = Sys.data(player).level;
      this.row(g, x, ry, w, Component.translatable("gui.solo_leveling.spire.level"),
         Component.translatable("gui.solo_leveling.spire.level.value", Floors.enemies(floor), Floors.mobLevel(floor, hunter)), Ui.TEXT);
      ry += 11;
      // the reward is the hunter's own: in full on their first clear, a quarter on a replay
      this.row(g, x, ry, w, Component.translatable("gui.solo_leveling.spire.first"),
         Component.translatable(first ? "gui.solo_leveling.spire.first.waiting" : "gui.solo_leveling.spire.first.taken"), first ? Ui.GOLD : Ui.FAINT);
      ry += 11;
      this.row(g, x, ry, w, Component.translatable(first ? "gui.solo_leveling.spire.reward" : "gui.solo_leveling.spire.reward.again"),
         Component.translatable("gui.solo_leveling.spire.reward.value", worth(Floors.reward(hunter, floor, first))), first ? Ui.GOLD : Ui.DIM);
      ry += 11;
      int runes = first ? Floors.runes(floor) : 0;
      if (runes > 0) {
         this.row(g, x, ry, w, Component.translatable("gui.solo_leveling.spire.runes"), Component.literal("+" + runes), VIOLET);
      }
      this.button(g, x, y, w, h, won, reach);
   }

   private void button(GuiGraphics g, int x, int y, int w, int h, boolean won, boolean reach) {
      int bh = 20;
      int by = y + h - bh - 11;
      boolean asking = this.asking();
      if (this.watching()) {
         // no button: who chooses, with the gold mark of a leader
         g.fillGradient(x, by, x + w, by + bh, 0xFF2A2410, 0xFF14100A);
         g.renderOutline(x, by, w, bh, Ui.alpha(Ui.GOLD, 0x70 + Math.round(0x50 * pulse())));
         Component line = Component.translatable("gui.solo_leveling.spire.choosing",
            this.font.plainSubstrByWidth(this.menu.chooser(), w - 28 - this.font.width(Component.translatable("gui.solo_leveling.spire.choosing", ""))));
         int lineW = this.font.width(line) + 9;
         PartyClient.leaderMark(g, x + (w - lineW) / 2, by + 6);
         Ui.text(g, this.font, line, x + (w - lineW) / 2 + 9, by + 6, Ui.GOLD);
         Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.spire.choosing.hint"), x + w / 2, by + bh + 3, Ui.FAINT);
         return;
      }
      if (asking) {
         float p = pulse();
         g.fillGradient(x, by, x + w, by + bh, 0xFF0F3A58, 0xFF08243A);
         g.renderOutline(x, by, w, bh, Ui.alpha(Ui.CYAN, 0x80 + Math.round(0x7F * p)));
         Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.spire.asking"), x + w / 2, by + 6, Ui.BRIGHT);
         Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.spire.asking.hint"), x + w / 2, by + bh + 3, Ui.FAINT);
         return;
      }
      boolean hovered = reach && this.over(x, by, x + w, by + bh);
      if (reach) {
         int glow = Ui.alpha(Ui.CYAN, hovered ? 0x90 : 0x30 + Math.round(0x40 * pulse()));
         g.renderOutline(x - 1, by - 1, w + 2, bh + 2, glow);
         g.fillGradient(x, by, x + w, by + bh, hovered ? 0xFF2FA8E0 : 0xFF1C6E9E, hovered ? 0xFF155C86 : 0xFF0C3A58);
         g.fill(x + 1, by + 1, x + w - 1, by + 2, 0x60FFFFFF);
         g.renderOutline(x, by, w, bh, Ui.BRIGHT);
         Component label = Component.translatable(won ? "gui.solo_leveling.spire.again" : "gui.solo_leveling.spire.ascend");
         Ui.textCentered(g, this.font, label, x + w / 2, by + 6, 0xFFFFFFFF);
         this.hits.add(new Hit(x, by, x + w, by + bh, this::ascend));
      } else {
         g.fill(x, by, x + w, by + bh, 0xA0060E1A);
         g.renderOutline(x, by, w, bh, 0xFF1B3148);
         pixels(g, LOCK, x + 8, by + 7, Ui.FAINT);
         Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.spire.locked"), x + w / 2 + 4, by + 6, Ui.FAINT);
      }
      Component under = !reach ? Component.translatable("gui.solo_leveling.spire.locked.hint", this.next())
         : this.party() ? Component.translatable("gui.solo_leveling.spire.enter.party") : Component.translatable("gui.solo_leveling.spire.enter");
      Ui.textCentered(g, this.font, under, x + w / 2, by + bh + 3, Ui.FAINT);
   }

   /**
    * Asks the server to take the hunter to the chosen floor; the server checks it again. Alone, the menu closes. With a
    * party it stays open to show the ready check, and closes when the floor takes them (or Esc).
    */
   private void ascend() {
      if (this.watching() || !this.open(this.selected) || this.asking()) {
         return;
      }
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BEACON_ACTIVATE, 1.3F));
      PacketDistributor.sendToServer(new Net.Action(Actions.SPIRE_ENTER, this.selected, 0));
      if (this.party()) {
         this.askedAt = System.currentTimeMillis();
      } else {
         this.onClose();
      }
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
      this.select(this.selected + (scrollY > 0 ? -1 : 1));
      return true;
   }

   @Override
   public boolean keyPressed(int key, int scan, int mods) {
      switch (key) {
         case org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER, org.lwjgl.glfw.GLFW.GLFW_KEY_KP_ENTER, org.lwjgl.glfw.GLFW.GLFW_KEY_SPACE -> this.ascend();
         case org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT -> this.select(this.selected + 1);
         case org.lwjgl.glfw.GLFW.GLFW_KEY_LEFT -> this.select(this.selected - 1);
         case org.lwjgl.glfw.GLFW.GLFW_KEY_UP -> this.select(this.selected - COLS);
         case org.lwjgl.glfw.GLFW.GLFW_KEY_DOWN -> this.select(this.selected + COLS);
         default -> {
            return super.keyPressed(key, scan, mods);
         }
      }
      return true;
   }
}
