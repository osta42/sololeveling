package dev.ftb.mods.ftbquests.client.gui.quests;

import dev.ftb.mods.ftblibrary.ui.BaseScreen;
import dev.ftb.mods.ftbquests.quest.Chapter;
import dev.ftb.mods.ftbquests.quest.Quest;
import java.util.Optional;

public class QuestScreen extends BaseScreen {
   public QuestPanel questPanel;

   public boolean isViewingQuest() {
      throw new AssertionError();
   }

   public Quest getViewedQuest() {
      throw new AssertionError();
   }

   public double getQuestButtonSize() {
      throw new AssertionError();
   }

   public double getQuestButtonSpacing() {
      throw new AssertionError();
   }

   public boolean isChapterSelected(Chapter chapter) {
      throw new AssertionError();
   }

   public Optional<Chapter> getSelectedChapter() {
      throw new AssertionError();
   }
}
