package com.sololeveling.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.sololeveling.Actions;
import com.sololeveling.Lore;
import com.sololeveling.LoreEnd;
import com.sololeveling.Net;
import com.sololeveling.SoloLeveling;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * One piece of the story on its own paper (docs/story/BUILDING.md, "Reading"): a sheet for what was written, a slab for what was cut or
 * chalked, a card for a thing. Three sizes of text, each a whole number of screen pixels, so letters stay sharp; the sheet grows with them as far
 * as the window lets it. Turned with the mouse, the wheel and the arrow keys, and read aloud by the game's narrator.
 */
public final class LoreScreen extends Screen {
   static final int W = 208, H = 216;
   private static final int SIDE = 23, HEAD = 22, FOOT = 27, ROW = 10;
   private static final int INK = 0x2B2118, OTHER = 0x6B2F20, FADED = 0x7A6242;

   private record Button(int x0, int y0, int x1, int y1, Runnable action) {
      boolean over(double x, double y) {
         return x >= this.x0 && x < this.x1 && y >= this.y0 && y < this.y1;
      }
   }

   final Lore.Piece piece;
   /** A text to show instead of the piece's own, for pictures: the story is not to be seen in them. */
   private final String[] stand;
   private final Screen back;
   private final List<Button> buttons = new ArrayList<>();
   private List<List<LoreText.Line>> pages = List.of();
   private List<FormattedCharSequence> title = List.of();
   int page;
   private float sheet = 1.0F, text = 1.0F;
   private int left, top, mouseX, mouseY;

   public LoreScreen(Lore.Piece piece, Screen back) {
      this(piece, back, null);
   }

   LoreScreen(Lore.Piece piece, Screen back, String[] stand) {
      super(stand != null ? Component.literal(stand[0]) : piece.title());
      this.piece = piece;
      this.back = back;
      this.stand = stand;
   }

   private String words(int part) {
      String words = this.stand != null ? this.stand[part] : LoreText.words(this.piece.key() + (part == 0 ? ".title" : part == 1 ? ".by" : ".text"));
      var hunter = net.minecraft.client.Minecraft.getInstance().player;
      // the last pages say something else to each hunter
      return this.stand != null || part != 2 || hunter == null ? words : LoreEnd.words(this.piece, words, com.sololeveling.Sys.data(hunter), hunter.getGameProfile().getName(), LoreHud.LETTERS.get(100));
   }

   private boolean sign() {
      return this.piece.form().equals("sign");
   }

   private boolean carved() {
      return this.sign() && !Reading.plain();
   }

   private int ink() {
      return Reading.plain() ? 0x101010 : this.carved() ? 0x1E2126 : INK;
   }

   int pages() {
      return this.pages.size();
   }

   /** Every page's lines lie on the paper. */
   boolean whole() {
      int tall = (int)((H - HEAD - FOOT) * this.sheet / this.text), wide = this.wide();
      for (int i = 0; i < this.pages.size(); i++) {
         if (LoreText.height(this.pages.get(i), ROW) > tall - (i == 0 ? this.head() : 0) + ROW / 2 || this.pages.get(i).stream().anyMatch(l -> this.font.width(l.text()) > wide)) {
            return false;
         }
      }
      return true;
   }

   @Override
   protected void init() {
      this.layout();
   }

   /** Fits the sheet and the letters to the window and breaks the text into pages. */
   void layout() {
      int s = Math.max(1, (int)Math.round(this.minecraft.getWindow().getGuiScale()));
      int size = Reading.size();
      this.text = Math.min(2.0F, (s + size) / (float)s);
      this.sheet = 1.0F;
      for (int k = 1; k <= size; k++) {
         float f = Math.min(2.0F, (s + k) / (float)s);
         if (W * f <= this.width - 8 && H * f + 24 <= this.height) {
            this.sheet = f;
         }
      }
      this.left = Math.round((this.width - W * this.sheet) / 2.0F);
      this.top = Math.max(1, Math.round((this.height - H * this.sheet - 20) / 2.0F));
      boolean plain = Reading.plain();
      int wide = this.wide();
      int other = plain ? 0x101010 : this.carved() ? 0x1E2126 : OTHER;
      this.title = this.font.split(Component.literal(this.words(0)).withStyle(st -> st.withBold(true)), wide);
      int tall = (int)((H - HEAD - FOOT) * this.sheet / this.text);
      this.pages = LoreText.pages(this.font, this.words(2), wide, tall - this.head(), tall, ROW, this.ink(), other, plain);
      this.page = Math.clamp(this.page, 0, Math.max(0, this.pages.size() - 1));
   }

   /** The width of a line, in letters' own pixels. */
   private int wide() {
      return (int)((W - 2 * SIDE) * this.sheet / this.text);
   }

   /** What the title, the writer and the rule take of the first page. */
   private int head() {
      return this.title.size() * ROW + (this.words(1).isBlank() ? 0 : ROW) + (this.thing() ? 24 : 0) + 9;
   }

   private boolean thing() {
      return this.piece.form().equals("thing");
   }

   private void turn(int by) {
      int to = Math.clamp(this.page + by, 0, Math.max(0, this.pages.size() - 1));
      if (to != this.page) {
         this.page = to;
         this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1.0F));
         this.triggerImmediateNarration(true);
      }
   }

   @Override
   public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float a) {
      g.fill(0, 0, this.width, this.height, 0x90020610);
   }

   private static ResourceLocation art(String name) {
      return ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "textures/gui/lore/" + name + ".png");
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float a) {
      this.renderBackground(g, mouseX, mouseY, a);
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      this.buttons.clear();
      int w = Math.round(W * this.sheet), h = Math.round(H * this.sheet);
      // a soft shadow under the sheet
      for (int i = 1; i <= 5; i++) {
         g.fill(this.left + 6 - i, this.top + 8 - i, this.left + w - 2 + i, this.top + h + i, 0x10000000);
      }
      g.pose().pushPose();
      g.pose().translate(this.left, this.top, 0.0F);
      g.pose().scale(this.sheet, this.sheet, 1.0F);
      RenderSystem.enableBlend();
      g.blit(art(Reading.plain() ? "plain" : this.sign() ? "stone" : this.thing() ? "card" : "paper"), 0, 0, 0.0F, 0.0F, W, H, W, H);
      g.pose().popPose();
      if (!this.pages.isEmpty()) {
         this.writing(g);
      }
      this.turner(g, w, h);
      this.chips(g, h);
   }

   private void writing(GuiGraphics g) {
      List<LoreText.Line> lines = this.pages.get(this.page);
      int wide = this.wide();
      int tall = (int)((H - HEAD - FOOT) * this.sheet / this.text);
      g.pose().pushPose();
      g.pose().translate(this.left + SIDE * this.sheet, this.top + HEAD * this.sheet, 0.0F);
      g.pose().scale(this.text, this.text, 1.0F);
      int y = 0;
      if (this.page == 0) {
         if (this.thing()) {
            net.minecraft.world.item.ItemStack stack = Lore.stack(this.piece);
            g.renderItem(stack, wide / 2 - 8, y);
            y += 24;
         }
         int quiet = Reading.plain() ? 0x404040 : this.carved() ? 0x33383F : FADED;
         for (FormattedCharSequence line : this.title) {
            this.line(g, line, (wide - this.font.width(line)) / 2, y, this.ink());
            y += ROW;
         }
         if (!this.words(1).isBlank()) {
            Component by = Component.literal(this.words(1)).withStyle(st -> st.withItalic(!Reading.plain()));
            // a long writer's line is drawn smaller rather than cut
            float fit = Math.min(1.0F, wide / (float)this.font.width(by));
            g.pose().pushPose();
            g.pose().translate((wide - this.font.width(by) * fit) / 2.0F, y + (1.0F - fit) * 4.0F, 0.0F);
            g.pose().scale(fit, fit, 1.0F);
            this.line(g, by.getVisualOrderText(), 0, 0, quiet);
            g.pose().popPose();
            y += ROW;
         }
         rule(g, wide, y + 2, quiet);
         y += 9;
      }
      boolean middle = this.sign();
      if (middle) {
         y += Math.max(0, (tall - y - LoreText.height(lines, ROW)) / 2 - 6);
      }
      for (LoreText.Line line : lines) {
         if (line.gap()) {
            y += ROW / 2;
            continue;
         }
         this.line(g, line.text(), middle ? (wide - this.font.width(line.text())) / 2 : 0, y, this.ink());
         y += ROW;
      }
      g.pose().popPose();
   }

   /** One line of ink; what is cut in stone gets a light lower edge. */
   private void line(GuiGraphics g, FormattedCharSequence text, int x, int y, int color) {
      if (this.carved()) {
         FormattedCharSequence lit = sink -> text.accept((at, style, code) -> sink.accept(at, style.withColor(0xB4B9C0), code));
         g.drawString(this.font, lit, x + 1, y + 1, 0xFFB4B9C0, false);
      }
      g.drawString(this.font, text, x, y, 0xFF000000 | color, false);
   }

   /** A thin rule with a small diamond in its middle, as a printer sets it. */
   private static void rule(GuiGraphics g, int wide, int y, int color) {
      int half = Math.min(46, wide / 2 - 6), mid = wide / 2, c = 0x90000000 | color;
      g.fill(mid - half, y, mid - 5, y + 1, c);
      g.fill(mid + 5, y, mid + half, y + 1, c);
      g.fill(mid - 2, y, mid + 2, y + 1, c);
      g.fill(mid - 1, y - 1, mid + 1, y + 2, c);
   }

   /** The page's number at the foot of the sheet, with an arrow on each side where there is a page to go to. */
   private void turner(GuiGraphics g, int w, int h) {
      if (this.pages.size() < 2) {
         return;
      }
      int y = this.top + Math.round((H - 19) * this.sheet), mid = this.left + w / 2;
      int quiet = 0xFF000000 | (Reading.plain() ? 0x404040 : this.carved() ? 0x33383F : FADED);
      Component number = Component.translatable("lore.solo_leveling.page", this.page + 1, this.pages.size());
      g.drawString(this.font, number, mid - this.font.width(number) / 2, y, quiet, false);
      for (int side = -1; side <= 1; side += 2) {
         int to = this.page + side;
         if (to < 0 || to >= this.pages.size()) {
            continue;
         }
         int ax = mid + side * 34, x0 = ax - 10, by = side;
         boolean hovered = this.mouseX >= x0 && this.mouseX < ax + 10 && this.mouseY >= y - 5 && this.mouseY < y + 13;
         int c = hovered ? 0xFF000000 | this.ink() : quiet;
         for (int i = 0; i < 5; i++) {
            g.fill(ax + side * (2 - i), y + 3 - i, ax + side * (2 - i) + 1, y + 4 + i, c);
         }
         g.fill(Math.min(ax - side * 7, ax - side * 2), y + 3, Math.max(ax - side * 7, ax - side * 2), y + 4, c);
         this.buttons.add(new Button(x0, y - 5, ax + 10, y + 13, () -> this.turn(by)));
      }
   }

   /** Under the sheet: the three sizes, the plain sheet, and holding the page up to the party. */
   private void chips(GuiGraphics g, int h) {
      int y = Math.min(this.top + h + 5, this.height - 14);
      Component plain = Component.translatable("lore.solo_leveling.plain"), show = Component.translatable("lore.solo_leveling.show");
      boolean party = PartyClient.state.members().size() > 1 && this.piece.shareable();
      int sizes = 3 * 15, total = sizes + 6 + this.font.width(plain) + 10 + (party ? 6 + this.font.width(show) + 10 : 0);
      int x = (this.width - total) / 2;
      for (int i = 0; i < Reading.SIZES; i++) {
         int size = i;
         this.chip(g, x, y, 14, Component.literal("A"), Reading.size() == i, 0.75F + 0.25F * i, () -> {
            Reading.set(Reading.SIZE, size);
            this.layout();
         });
         x += 15;
      }
      x += 6;
      this.chip(g, x, y, this.font.width(plain) + 10, plain, Reading.plain(), 1.0F, () -> {
         Reading.set(Reading.PLAIN, !Reading.plain());
         this.layout();
      });
      x += this.font.width(plain) + 16;
      if (party) {
         this.chip(g, x, y, this.font.width(show) + 10, show, false, 1.0F, () -> PacketDistributor.sendToServer(new Net.Action(Actions.LORE_SHOW, this.piece.number(), 0)));
      }
   }

   private void chip(GuiGraphics g, int x, int y, int w, Component label, boolean lit, float scale, Runnable action) {
      boolean hovered = this.mouseX >= x && this.mouseX < x + w && this.mouseY >= y && this.mouseY < y + 13;
      g.fill(x, y, x + w, y + 13, lit ? 0xD0205A78 : hovered ? 0xD0143A58 : 0xD0081626);
      g.renderOutline(x, y, w, 13, lit || hovered ? Ui.CYAN : Ui.alpha(Ui.FRAME, 0x90));
      Ui.textScaled(g, this.font, label, x + w / 2.0F + 0.5F, y + 3 + (1.0F - scale) * 4.0F, scale, lit || hovered ? Ui.TEXT : Ui.DIM);
      this.buttons.add(new Button(x, y, x + w, y + 13, () -> {
         this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.2F));
         action.run();
      }));
   }

   @Override
   public boolean mouseClicked(double x, double y, int button) {
      if (button == 0) {
         for (Button b : List.copyOf(this.buttons)) {
            if (b.over(x, y)) {
               b.action().run();
               return true;
            }
         }
      }
      return super.mouseClicked(x, y, button);
   }

   @Override
   public boolean mouseScrolled(double x, double y, double dx, double dy) {
      if (dy != 0.0) {
         this.turn(dy < 0.0 ? 1 : -1);
         return true;
      }
      return super.mouseScrolled(x, y, dx, dy);
   }

   @Override
   public boolean keyPressed(int key, int scan, int mods) {
      if (key == GLFW.GLFW_KEY_RIGHT || key == GLFW.GLFW_KEY_PAGE_DOWN || key == GLFW.GLFW_KEY_SPACE) {
         this.turn(1);
         return true;
      }
      if (key == GLFW.GLFW_KEY_LEFT || key == GLFW.GLFW_KEY_PAGE_UP) {
         this.turn(-1);
         return true;
      }
      if (this.minecraft.options.keyInventory.matches(key, scan) || SoloLevelingClient.STATUS.matches(key, scan)) {
         this.onClose();
         return true;
      }
      return super.keyPressed(key, scan, mods);
   }

   @Override
   public Component getNarrationMessage() {
      StringBuilder said = new StringBuilder();
      if (!this.pages.isEmpty()) {
         for (LoreText.Line line : this.pages.get(this.page)) {
            line.text().accept((at, style, code) -> {
               said.appendCodePoint(code);
               return true;
            });
            said.append(line.gap() ? ". " : " ");
         }
      }
      return CommonComponents.joinForNarration(this.page == 0 ? super.getNarrationMessage() : Component.empty(), Component.translatable("lore.solo_leveling.page", this.page + 1, this.pages.size()),
         Component.literal(said.toString()));
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.back);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }
}
