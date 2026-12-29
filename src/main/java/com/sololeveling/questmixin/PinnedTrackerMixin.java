package com.sololeveling.questmixin;

import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.PinnedQuestsTracker;
import dev.ftb.mods.ftbquests.quest.Quest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * The pinned quests at the side of the screen: a finished one goes away (owner, 2026-12-29). FTB lists every quest pinned by hand,
 * done or not, and counts on the pin being taken out in the moment the quest is done; a pin that outlives that stood there for good.
 */
@Pseudo
@Mixin(value = PinnedQuestsTracker.class, remap = false)
public abstract class PinnedTrackerMixin {
   /** FTB passes over a pin whose quest is not in the book; a finished quest is passed over the same way. */
   @Redirect(method = "collectPinnedQuests", at = @At(value = "INVOKE",
      target = "Ldev/ftb/mods/ftbquests/client/ClientQuestFile;getQuest(J)Ldev/ftb/mods/ftbquests/quest/Quest;"))
   private Quest solo_leveling$openOnly(ClientQuestFile file, long id) {
      Quest quest = file.getQuest(id);
      return quest != null && file.selfTeamData.isCompleted(quest) ? null : quest;
   }
}
