package com.sololeveling.client;

import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.TeamData;
import net.minecraft.client.Minecraft;

/** What a page is to this hunter, asked of FTB Quests. Only loaded with it. */
public final class QuestStates {
   private QuestStates() {
   }

   public static QuestSkin.State of(TeamData team, Quest quest) {
      if (!team.canStartTasks(quest)) {
         return QuestSkin.State.LOCKED;
      }
      if (team.isCompleted(quest)) {
         return team.hasUnclaimedRewards(Minecraft.getInstance().player.getUUID(), quest) ? QuestSkin.State.CLAIM : QuestSkin.State.DONE;
      }
      if (!team.areDependenciesComplete(quest)) {
         return QuestSkin.State.LOCKED;
      }
      return team.isStarted(quest) ? QuestSkin.State.STARTED : QuestSkin.State.OPEN;
   }
}
