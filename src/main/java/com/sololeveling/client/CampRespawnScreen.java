package com.sololeveling.client;

import com.sololeveling.Actions;
import com.sololeveling.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The respawn screen in the System's look (docs/HOLLOW_CROWN.md, "Death"): the nearest secured camp first, any other
 * secured camp, or the hunter's own spawn point. It stands in for the game's death screen, and is one, so the game
 * closes it on respawn as it would its own.
 */
public class CampRespawnScreen extends DeathScreen {
   /** A moment before anything can be clicked, as on the game's own screen, so a swing in the fight does not choose. */
   private static final long ARM_MS = 1000L;
   /** The client self-test shows the screen to a living hunter: it is not closed while this is set. */
   static boolean preview;
   final CampMapView view;
   private final Component cause;
   private final long openedAt = System.currentTimeMillis();
   private boolean sent;
   private boolean seenDead;
   private int aliveTicks;

   public CampRespawnScreen(Component cause, Net.CampMap map) {
      super(cause, false);
      this.cause = cause;
      this.view = new CampMapView(map, this::rise);
   }

   private void rise(Net.CampMap.Entry entry) {
      if (this.sent || System.currentTimeMillis() - this.openedAt < ARM_MS || this.minecraft.player == null) {
         return;
      }
      this.sent = true;
      PacketDistributor.sendToServer(new Net.Action(Actions.CAMP_RESPAWN, entry == null ? -1 : entry.index(), 0));
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BEACON_ACTIVATE, 1.4F, 0.6F));
      this.minecraft.player.respawn();
   }

   @Override
   protected void init() {
      this.view.layout(this.width, this.height);
   }

   @Override
   public void tick() {
      if (preview || this.minecraft.player == null) {
         return;
      }
      // The screen opens a moment before the hunter's health reaches this game as zero: closing on "alive" at once
      // threw the camp choice away and left the game's plain death screen (QC 2026-12-21, seen in the whole pack).
      if (!this.minecraft.player.isAlive()) {
         this.seenDead = true;
      } else if (this.seenDead || ++this.aliveTicks > 40) {
         this.minecraft.setScreen(null);
      }
   }

   @Override
   public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float a) {
      g.fillGradient(0, 0, this.width, this.height, 0x80300408, 0xB0080206);
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float a) {
      this.renderBackground(g, mouseX, mouseY, a);
      Component sub = this.cause == null ? Component.translatable("gui.solo_leveling.camp.choose") : this.cause;
      this.view.render(g, this.font, mouseX, mouseY, Component.translatable("gui.solo_leveling.camp.died"), sub, CampMapView.RED);
      if (this.sent) {
         Ui.textCentered(g, this.font, Component.translatable("gui.solo_leveling.camp.rising"), this.width / 2, this.view.y + CampMapView.H + 6, Ui.DIM);
      }
   }

   @Override
   public boolean mouseClicked(double x, double y, int button) {
      if (button == 0 && !this.sent && this.view.click(x, y)) {
         this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.4F));
      }
      return true;
   }

   @Override
   public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
      this.view.scroll(scrollY);
      return true;
   }

   @Override
   public boolean keyPressed(int key, int scan, int modifiers) {
      if (key == GLFW.GLFW_KEY_DOWN || key == GLFW.GLFW_KEY_S) {
         this.view.select(this.view.selected + 1);
      } else if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_W) {
         this.view.select(this.view.selected - 1);
      } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
         this.view.go();
      }
      return true;
   }
}
