package com.huntercampaign.client;

import com.huntercampaign.Steps;
import com.sololeveling.client.Ui;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** The journal: what to do now on top, and under it all that has happened, newest first, a few plain sentences for each step. */
public final class JournalScreen extends Screen {
   private static final int ROW = 11, GAP = 8;
   private final List<FormattedCharSequence> rows = new ArrayList<>();
   private int wide, tall, left, top, listTop, listTall;
   private double scroll;

   public JournalScreen() {
      super(Component.translatable("campaign.journal"));
   }

   @Override
   protected void init() {
      this.wide = Math.min(330, this.width - 24);
      this.tall = Math.min(236, this.height - 24);
      this.left = (this.width - this.wide) / 2;
      this.top = (this.height - this.tall) / 2;
      this.listTop = this.top + (GoalHud.goal.lasting().isEmpty() ? 64 : 76);
      this.listTall = this.top + this.tall - 12 - this.listTop;
      this.rows.clear();
      List<String> journal = GoalHud.goal.journal();
      for (int i = journal.size() - 1; i >= 0; i--) {
         this.rows.addAll(this.font.split(Component.literal(journal.get(i)), this.wide - 36));
         this.rows.add(null);
      }
   }

   private int height() {
      return this.rows.stream().mapToInt(row -> row == null ? GAP : ROW).sum() - GAP;
   }

   @Override
   public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
      g.fill(0, 0, this.width, this.height, 0x70020610);
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
      this.renderBackground(g, mouseX, mouseY, partial);
      Steps.Goal goal = GoalHud.goal;
      Ui.panel(g, this.left, this.top, this.wide, this.tall);
      int middle = this.left + this.wide / 2, x = this.left + 16;
      Ui.textCentered(g, this.font, goal.chapter().isEmpty() ? this.title : Component.literal(goal.chapter()), middle, this.top + 12, Ui.BRIGHT);
      Ui.divider(g, this.left + 12, this.left + this.wide - 12, this.top + 25);
      g.fill(x - 4, this.top + 33, x - 3, this.listTop - 14, Ui.GOLD);
      g.drawString(this.font, goal.goal().isEmpty() ? Component.translatable("campaign.journal.none") : Component.literal(goal.goal()), x + 2, this.top + 36, goal.goal().isEmpty() ? Ui.DIM : Ui.GOLD, false);
      if (!goal.lasting().isEmpty()) {
         g.drawString(this.font, goal.lasting(), x + 2, this.top + 48, Ui.DIM, false);
      }
      Ui.divider(g, this.left + 12, this.left + this.wide - 12, this.listTop - 8);
      this.scroll = Mth.clamp(this.scroll, 0.0, Math.max(0, this.height() - this.listTall));
      g.enableScissor(this.left + 4, this.listTop, this.left + this.wide - 4, this.listTop + this.listTall);
      int y = this.listTop + 1 - (int)this.scroll;
      boolean newest = true;
      for (FormattedCharSequence row : this.rows) {
         if (row == null) {
            y += GAP;
            newest = false;
            continue;
         }
         if (y > this.listTop - ROW && y < this.listTop + this.listTall) {
            g.drawString(this.font, row, x + 2, y, newest ? Ui.TEXT : Ui.DIM, false);
         }
         y += ROW;
      }
      g.disableScissor();
      if (this.height() > this.listTall) {
         int bar = Math.max(12, this.listTall * this.listTall / this.height()), at = (int)((this.listTall - bar) * this.scroll / (this.height() - this.listTall));
         g.fill(this.left + this.wide - 8, this.listTop, this.left + this.wide - 6, this.listTop + this.listTall, 0x30FFFFFF);
         g.fill(this.left + this.wide - 8, this.listTop + at, this.left + this.wide - 6, this.listTop + at + bar, Ui.CYAN);
      }
   }

   @Override
   public boolean mouseScrolled(double x, double y, double across, double down) {
      this.scroll -= down * 22.0;
      return true;
   }

   @Override
   public boolean keyPressed(int key, int scan, int mods) {
      if (CampaignClient.JOURNAL.matches(key, scan) || this.minecraft.options.keyInventory.matches(key, scan)) {
         this.onClose();
         return true;
      }
      return super.keyPressed(key, scan, mods);
   }

   @Override
   public boolean isPauseScreen() {
      return true;
   }
}
