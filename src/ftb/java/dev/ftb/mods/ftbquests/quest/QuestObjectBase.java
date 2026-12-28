package dev.ftb.mods.ftbquests.quest;

import dev.ftb.mods.ftblibrary.icon.Icon;
import net.minecraft.network.chat.Component;

public abstract class QuestObjectBase {
   public long id;

   public final Component getTitle() {
      throw new AssertionError();
   }

   public final Icon getIcon() {
      throw new AssertionError();
   }
}
