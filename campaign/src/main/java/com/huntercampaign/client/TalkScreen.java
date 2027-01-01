package com.huntercampaign.client;

import com.huntercampaign.Talk;
import com.sololeveling.client.Ui;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * A talk: who speaks, what they say, letter by letter, and the answers. Low on the screen, so the speaker stays in sight and
 * the world goes on behind it. A click or the space bar shows the rest at once; 1 to 6, the arrows or the mouse answer.
 */
public final class TalkScreen extends Screen {
   private static final int ROW = 11, ANSWER = 14, PAD = 12, LETTERS = 45;

   private record Row(FormattedCharSequence text, int letters) {
   }

   private Talk.Show show;
   private final List<Row> rows = new ArrayList<>();
   private int letters, chosen = -1, left, top, wide, tall;
   private long since;
   private boolean all, answered;

   private TalkScreen(Talk.Show show) {
      super(Component.literal(show.who()));
      this.take(show);
   }

   static void show(Talk.Show show) {
      Minecraft mc = Minecraft.getInstance();
      if (show.lines().isEmpty()) {
         if (mc.screen instanceof TalkScreen) {
            mc.setScreen(null);
         }
      } else if (mc.screen instanceof TalkScreen talk) {
         talk.take(show);
         talk.layout();
      } else {
         mc.setScreen(new TalkScreen(show));
      }
   }

   private void take(Talk.Show next) {
      this.show = next;
      this.since = Util.getMillis();
      this.all = false;
      this.answered = false;
      this.chosen = -1;
   }

   /** For pictures: everything there, this answer under the hand. */
   void finish(int chosen) {
      this.all = true;
      this.chosen = chosen;
   }

   @Override
   protected void init() {
      this.layout();
   }

   private void layout() {
      this.wide = Math.min(340, this.width - 24);
      this.rows.clear();
      this.letters = 0;
      for (String line : this.show.lines()) {
         for (FormattedCharSequence row : this.font.split(Component.literal(line), this.wide - 2 * PAD)) {
            int[] n = {0};
            row.accept((at, style, code) -> {
               n[0]++;
               return true;
            });
            this.rows.add(new Row(row, n[0]));
            this.letters += n[0];
         }
      }
      this.tall = PAD + 6 + this.rows.size() * ROW + 8 + this.show.answers().size() * ANSWER + PAD - 6;
      this.left = (this.width - this.wide) / 2;
      this.top = Math.max(8, this.height - this.tall - 46);
   }

   private int said() {
      return this.all ? this.letters : (int)Math.min(this.letters, (Util.getMillis() - this.since) * LETTERS / 1000L);
   }

   private int answersTop() {
      return this.top + PAD + 6 + this.rows.size() * ROW + 8;
   }

   private int answerAt(double x, double y) {
      int i = (int)Math.floor((y - this.answersTop()) / ANSWER);
      return x >= this.left + 4 && x < this.left + this.wide - 4 && y >= this.answersTop() && i < this.show.answers().size() ? i : -1;
   }

   @Override
   public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
      // the world stays as it is
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
      Ui.panel(g, this.left, this.top, this.wide, this.tall);
      // the name on a tab of its own, over the frame
      int name = this.font.width(this.show.who());
      if (name > 0) {
         g.fill(this.left + PAD - 5, this.top - 7, this.left + PAD + name + 5, this.top + 6, 0xFF0A1C36);
         g.renderOutline(this.left + PAD - 5, this.top - 7, name + 10, 13, Ui.FRAME);
         g.drawString(this.font, this.show.who(), this.left + PAD, this.top - 4, Ui.GOLD, false);
      }
      int said = this.said(), y = this.top + PAD + 2;
      for (Row row : this.rows) {
         int shown = Math.min(said, row.letters);
         if (shown > 0) {
            int[] n = {0};
            FormattedCharSequence part = sink -> row.text.accept((at, style, code) -> n[0]++ >= shown || sink.accept(at, style, code));
            n[0] = 0;
            g.drawString(this.font, shown == row.letters ? row.text : part, this.left + PAD, y, Ui.TEXT, false);
         }
         said -= row.letters;
         y += ROW;
      }
      if (this.said() < this.letters) {
         return;
      }
      Ui.divider(g, this.left + PAD, this.left + this.wide - PAD, this.answersTop() - 5);
      int over = this.answerAt(mouseX, mouseY);
      if (over >= 0 && (mouseX != this.lastX || mouseY != this.lastY)) {
         this.chosen = over;
      }
      this.lastX = mouseX;
      this.lastY = mouseY;
      for (int i = 0; i < this.show.answers().size(); i++) {
         int ay = this.answersTop() + i * ANSWER;
         boolean on = i == this.chosen;
         if (on) {
            g.fillGradient(this.left + 5, ay, this.left + this.wide - 5, ay + ANSWER - 1, 0x404FD8FF, 0x184FD8FF);
            g.fill(this.left + 5, ay, this.left + 6, ay + ANSWER - 1, Ui.CYAN);
         }
         g.drawString(this.font, String.valueOf(i + 1), this.left + PAD, ay + 3, on ? Ui.CYAN : Ui.FAINT, false);
         g.drawString(this.font, this.show.answers().get(i), this.left + PAD + 12, ay + 3, on ? Ui.BRIGHT : Ui.DIM, false);
      }
   }

   private int lastX = -1, lastY = -1;

   private void answer(int i) {
      if (!this.answered && i >= 0 && i < this.show.answers().size()) {
         this.answered = true;
         this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 1.3F, 0.15F));
         PacketDistributor.sendToServer(new Talk.Pick(this.show.serial(), i));
      }
   }

   @Override
   public boolean mouseClicked(double x, double y, int button) {
      if (this.said() < this.letters) {
         this.all = true;
      } else if (this.show.answers().isEmpty()) {
         this.onClose(); // the last line has been read
      } else {
         this.answer(this.answerAt(x, y));
      }
      return true;
   }

   @Override
   public boolean keyPressed(int key, int scan, int mods) {
      int n = this.show.answers().size();
      if (key == GLFW.GLFW_KEY_ESCAPE) {
         this.onClose();
      } else if (this.said() < this.letters) {
         this.all = key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_ENTER || key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_6;
      } else if (n == 0) {
         if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_E) {
            this.onClose(); // the last line has been read
         }
      } else if (key >= GLFW.GLFW_KEY_1 && key <= GLFW.GLFW_KEY_6) {
         this.answer(key - GLFW.GLFW_KEY_1);
      } else if (n > 0 && (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_S)) {
         this.chosen = (this.chosen + 1) % n;
      } else if (n > 0 && (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_W)) {
         this.chosen = this.chosen <= 0 ? n - 1 : this.chosen - 1;
      } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_SPACE || key == GLFW.GLFW_KEY_E) {
         this.answer(this.chosen >= 0 ? this.chosen : n == 1 ? 0 : -1);
      }
      return true;
   }

   @Override
   public void onClose() {
      PacketDistributor.sendToServer(new Talk.Pick(this.show.serial(), -1));
      super.onClose();
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }
}
