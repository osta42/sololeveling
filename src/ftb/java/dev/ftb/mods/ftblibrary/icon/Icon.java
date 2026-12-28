package dev.ftb.mods.ftblibrary.icon;

import net.minecraft.client.gui.GuiGraphics;

public abstract class Icon {
   public abstract void draw(GuiGraphics graphics, int x, int y, int w, int h);

   public boolean isEmpty() {
      throw new AssertionError();
   }
}
