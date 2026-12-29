package dev.ftb.mods.ftbquests.quest;

public abstract class BaseQuestFile extends QuestObject {
   public Quest getQuest(long id) {
      throw new AssertionError();
   }
}
