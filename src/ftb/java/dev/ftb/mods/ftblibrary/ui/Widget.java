package dev.ftb.mods.ftblibrary.ui;

import net.minecraft.network.chat.Component;

public class Widget {
   protected final Panel parent;
   public int posX;
   public int posY;
   public int width;
   public int height;

   public Widget(Panel p) {
      this.parent = p;
   }

   public BaseScreen getGui() {
      throw new AssertionError();
   }

   public int getX() {
      throw new AssertionError();
   }

   public int getY() {
      throw new AssertionError();
   }

   public int getWidth() {
      throw new AssertionError();
   }

   public void setHeight(int v) {
      throw new AssertionError();
   }

   public final Widget setPosAndSize(int x, int y, int w, int h) {
      throw new AssertionError();
   }

   public boolean isEnabled() {
      throw new AssertionError();
   }

   public boolean shouldDraw() {
      throw new AssertionError();
   }

   public Component getTitle() {
      throw new AssertionError();
   }

   public final boolean isMouseOver() {
      throw new AssertionError();
   }

   public int getMouseX() {
      throw new AssertionError();
   }

   public int getMouseY() {
      throw new AssertionError();
   }

   public void playClickSound() {
      throw new AssertionError();
   }

   public void setY(int v) {
   }
}
