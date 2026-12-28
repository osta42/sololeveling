package dev.ftb.mods.ftblibrary.ui;

import dev.ftb.mods.ftblibrary.icon.Icon;
import net.minecraft.network.chat.Component;

public abstract class Button extends Widget {
   protected Component title;
   protected Icon icon;

   public Button(Panel panel, Component t, Icon i) {
      super(panel);
   }
}
