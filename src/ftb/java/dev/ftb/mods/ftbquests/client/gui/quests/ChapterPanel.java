package dev.ftb.mods.ftbquests.client.gui.quests;

import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.ui.Button;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.ChapterGroup;
import net.minecraft.network.chat.Component;

public class ChapterPanel extends Panel {
   public ChapterPanel(Panel panel) {
      super(panel);
   }

   public void setExpanded(boolean b) {
      throw new AssertionError();
   }

   public abstract static class ListButton extends Button {
      public final ChapterPanel chapterPanel = null;

      public ListButton(ChapterPanel panel, Component t, Icon i) {
         super(panel, t, i);
      }
   }

   public static class ChapterButton extends ListButton {
      public ChapterButton(ChapterPanel panel, Chapter c) {
         super(panel, null, null);
      }
   }

   public static class ChapterGroupButton extends ListButton {
      public ChapterGroupButton(ChapterPanel panel, ChapterGroup g) {
         super(panel, null, null);
      }
   }

   public static class ModpackButton extends ListButton {
      public ModpackButton(ChapterPanel panel) {
         super(panel, null, null);
      }
   }
}
