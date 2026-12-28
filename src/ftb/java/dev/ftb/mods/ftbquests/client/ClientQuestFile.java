package dev.ftb.mods.ftbquests.client;

import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;

public class ClientQuestFile extends BaseQuestFile {
   public TeamData selfTeamData;

   public static ClientQuestFile getInstance() {
      throw new AssertionError();
   }

   public boolean canEdit() {
      throw new AssertionError();
   }
}
