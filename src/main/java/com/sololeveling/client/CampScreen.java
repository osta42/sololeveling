package com.sololeveling.client;

import com.sololeveling.Actions;
import com.sololeveling.Camps;
import com.sololeveling.Net;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/** The camp map at a secured camp's post: every secured camp, and the held ones this hunter may walk into. */
public class CampScreen extends Screen {
   final CampMapView view;

   public CampScreen(Net.CampMap map) {
      super(Component.translatable("gui.solo_leveling.camp.title"));
      this.view = new CampMapView(map, this::travel);
   }

   private void travel(Net.CampMap.Entry entry) {
      if (entry == null) {
         return;
      }
      PacketDistributor.sendToServer(new Net.Action(Actions.CAMP_TRAVEL, entry.index(), 0));
      this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ENDERMAN_TELEPORT, 1.4F, 0.6F));
      this.onClose();
   }

   @Override
   protected void init() {
      this.view.layout(this.width, this.height);
   }

   @Override
   public boolean isPauseScreen() {
      return false;
   }

   @Override
   public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float a) {
      g.fill(0, 0, this.width, this.height, 0x70020812);
   }

   @Override
   public void render(GuiGraphics g, int mouseX, int mouseY, float a) {
      this.renderBackground(g, mouseX, mouseY, a);
      Component from = Component.empty();
      for (Net.CampMap.Entry entry : this.view.map.entries()) {
         if (entry.is(Camps.F_HERE)) {
            from = CampMapView.name(entry);
         }
      }
      this.view.render(g, this.font, mouseX, mouseY, Component.translatable("gui.solo_leveling.camp.heading"),
         Component.translatable("gui.solo_leveling.camp.from", from), Ui.CYAN);
   }

   @Override
   public boolean mouseClicked(double x, double y, int button) {
      if (button == 0 && this.view.click(x, y)) {
         this.minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.4F));
         return true;
      }
      return super.mouseClicked(x, y, button);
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
         return true;
      }
      if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_W) {
         this.view.select(this.view.selected - 1);
         return true;
      }
      if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
         this.view.go();
         return true;
      }
      return super.keyPressed(key, scan, modifiers);
   }
}
