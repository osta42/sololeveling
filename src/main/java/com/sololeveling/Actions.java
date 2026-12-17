package com.sololeveling;

import net.minecraft.server.level.ServerPlayer;

/** What the client can ask for through {@link Net.Action}. Every request is checked again here. */
public final class Actions {
   /** a = slot. */
   public static final int CAST = 0;
   /** a = slot, b = skill ordinal, or -1 to empty the slot. */
   public static final int ASSIGN = 1;
   /** a = skill ordinal: spend a Skill Rune on it. */
   public static final int UPGRADE = 2;

   /** Claim the finished daily quest. */
   public static final int QUEST_CLAIM = 3;
   /** a = job ordinal: begin its trial. */
   public static final int JOB_TRIAL = 4;
   // 5, 6 and 7 were the shade actions (cut 2026-12-17); the numbers stay unused.

   /** a = direction in degrees, clockwise from the facing. */
   public static final int DODGE = 8;
   public static final int PARRY = 9;
   /** Begin the trial for the next rank. */
   public static final int RANK_TRIAL = 10;
   /** a = direction in degrees clockwise from the facing, or 360 for straight up. */
   public static final int AIR_STEP = 11;
   public static final int PLUNGE = 12;
   /** a = floor of the Spire to go to, chosen in the menu at the dais. */
   public static final int SPIRE_ENTER = 13;

   /** Ask for the party and the parties near enough to join (the Party page is open). */
   public static final int PARTY_LOOK = 14;
   public static final int PARTY_CREATE = 15;
   /** a = the party's id. */
   public static final int PARTY_JOIN = 16;
   public static final int PARTY_LEAVE = 17;
   /** a = the member's place in the list. Leader only. */
   public static final int PARTY_KICK = 18;
   /** Start a ready check. */
   public static final int PARTY_READY = 19;
   /** a = the prompt's id, b = 1 for yes, 0 for no. */
   public static final int PROMPT_ANSWER = 20;
   /** The Enter button of a raid's entrance panel. */
   public static final int RAID_ENTER = 21;
   /** a = the entity id of the hunter to invite, as the party page was told it. */
   public static final int PARTY_INVITE = 22;
   /** a = the member's place in the list: they lead from now on. Leader only. */
   public static final int PARTY_LEAD = 23;

   private Actions() {
   }

   static void handle(ServerPlayer player, int op, int a, int b) {
      switch (op) {
         case CAST -> Skills.cast(player, a);
         case ASSIGN -> Skills.assign(player, a, b);
         case UPGRADE -> {
            Skills.Skill[] skills = Skills.Skill.values();
            if (a >= 0 && a < skills.length) {
               Skills.upgrade(player, skills[a]);
            }
         }
         case QUEST_CLAIM -> Quests.claim(player);
         case JOB_TRIAL -> {
            Jobs.Job[] jobs = Jobs.Job.values();
            if (a > 0 && a < jobs.length) {
               Jobs.beginTrial(player, jobs[a]);
            }
         }
         case DODGE -> Combat.dodge(player, Math.floorMod(a, 360));
         case PARRY -> Combat.parry(player);
         case RANK_TRIAL -> Trials.begin(player);
         case AIR_STEP -> Combat.airStep(player, a);
         case PLUNGE -> Combat.plunge(player);
         case SPIRE_ENTER -> Floors.enter(player, a);
         case PARTY_LOOK -> Party.send(player);
         case PARTY_CREATE -> party(player, Party.create(player));
         case PARTY_JOIN -> party(player, Party.join(player, Party.byId(a)));
         case PARTY_LEAVE -> party(player, Party.leave(player));
         case PARTY_KICK -> {
            Party.Group group = Party.of(player);
            party(player, group == null || a < 0 || a >= group.members.size() ? Party.Result.NOT_MEMBER : Party.kick(player, group.members.get(a)));
         }
         case PARTY_INVITE -> {
            ServerPlayer target = Party.hunter(a);
            party(player, target == null ? Party.Result.AWAY : Party.invite(player, target));
         }
         case PARTY_LEAD -> {
            Party.Group group = Party.of(player);
            party(player, group == null || a < 0 || a >= group.members.size() ? Party.Result.NOT_MEMBER : Party.promote(player, group.members.get(a)));
         }
         case PARTY_READY -> {
            if (Party.of(player) == null) {
               party(player, Party.Result.NO_PARTY);
            } else {
               Party.readyCheck(player, Party.GENERAL, 0, 0, () -> {
               });
            }
         }
         case PROMPT_ANSWER -> Party.answer(player, a, b != 0);
         case RAID_ENTER -> Raids.request(player);
         default -> {
         }
      }
   }

   /** Says why a party request was refused, and sends the page what is true now. */
   private static void party(ServerPlayer player, Party.Result result) {
      if (result != Party.Result.OK) {
         player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(result.key()));
      }
      Party.send(player);
   }
}
