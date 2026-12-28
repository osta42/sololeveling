package dev.ftb.mods.ftbquests.quest;

public abstract class QuestObject extends QuestObjectBase {
   public boolean isVisible(TeamData data) {
      throw new AssertionError();
   }
}
