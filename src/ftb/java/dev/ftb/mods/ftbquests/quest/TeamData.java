package dev.ftb.mods.ftbquests.quest;

import dev.ftb.mods.ftbquests.quest.reward.Reward;
import dev.ftb.mods.ftbquests.quest.reward.RewardClaimType;
import java.util.UUID;
import net.minecraft.world.entity.player.Player;

public class TeamData {
   public boolean hasUnclaimedRewards(UUID player, QuestObject object) {
      throw new AssertionError();
   }

   public final int getRelativeProgress(QuestObject object) {
      throw new AssertionError();
   }

   public boolean isStarted(QuestObject object) {
      throw new AssertionError();
   }

   public boolean isCompleted(QuestObject object) {
      throw new AssertionError();
   }

   public boolean areDependenciesComplete(Quest quest) {
      throw new AssertionError();
   }

   public final boolean canStartTasks(Quest quest) {
      throw new AssertionError();
   }

   public RewardClaimType getClaimType(UUID player, Reward reward) {
      throw new AssertionError();
   }

   public boolean isQuestPinned(Player player, long id) {
      throw new AssertionError();
   }

   public long getMilliSecondsUntilRepeatable(Quest quest) {
      throw new AssertionError();
   }
}
