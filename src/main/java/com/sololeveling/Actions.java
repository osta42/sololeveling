package com.sololeveling;

import net.minecraft.server.level.ServerPlayer;

/** What the client can ask for through {@link Net.Action}. Every request is checked again here. */
public final class Actions {
   /** a = slot, 0 to 7 (set 2 is 4 to 7). */
   public static final int CAST = 0;
   /** a = slot (0 to 7), b = skill ordinal, or -1 to empty the slot. */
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
   /** A ping for the party. a and b = the way the hunter looks (yaw and pitch) as float bits; the server finds what that meets. */
   public static final int PING = 22;
   /** a = the camp to travel to, chosen on the camp map. (40 and up: kept clear of numbers other branches may take.) */
   public static final int CAMP_TRAVEL = 40;
   /** a = the camp to rise at, chosen on the respawn screen, or -1 for the hunter's own spawn point. */
   public static final int CAMP_RESPAWN = 41;
   /** Swap the skill keys to the other set of four. (60: kept clear of numbers other branches may take.) */
   public static final int SKILL_SET = 60;
   /** a = the floor the chooser of a party's floor menu has picked out: the others see it. */
   public static final int SPIRE_LOOK = 61;
   /** The hunter closed the party's floor menu. */
   public static final int SPIRE_CLOSE = 62;
   /** The party's floor menu did not open: the hunter has another screen open. */
   public static final int SPIRE_BUSY = 63;

   /** a = a Mage's path: 0 attack, 1 support. (70: kept clear of numbers other branches may take.) */
   public static final int MAGE_PATH = 70;

   /** What a hunter reads (Lore): a = the piece's number, or the question's. */
   public static final int LORE_READ = 80, LORE_NUDGE = 81, LORE_ENVELOPE = 82, LORE_SHOW = 83, LORE_LOOK = 84;

   private Actions() {
   }

   static void handle(ServerPlayer player, int op, int a, int b) {
      switch (op) {
         case CAST -> Skills.cast(player, a);
         case ASSIGN -> Skills.assign(player, a, b);
         case SKILL_SET -> Skills.swapSet(player);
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
         case MAGE_PATH -> Support.choose(player, a);
         case DODGE -> Combat.dodge(player, Math.floorMod(a, 360));
         case PARRY -> Combat.parry(player);
         case RANK_TRIAL -> Trials.begin(player);
         case AIR_STEP -> Combat.airStep(player, a);
         case PLUNGE -> Combat.plunge(player);
         case SPIRE_ENTER -> Floors.enter(player, a);
         case SPIRE_LOOK -> FloorMenu.looking(player, a);
         case SPIRE_CLOSE -> FloorMenu.closed(player);
         case SPIRE_BUSY -> FloorMenu.busy(player);
         case PARTY_LOOK -> Party.send(player);
         case PARTY_CREATE -> party(player, Party.create(player));
         case PARTY_JOIN -> party(player, Party.request(player, Party.byId(a)));
         case PARTY_LEAVE -> party(player, Party.leave(player));
         case PARTY_KICK -> {
            Party.Group group = Party.of(player);
            party(player, group == null || a < 0 || a >= group.members.size() ? Party.Result.NOT_MEMBER : Party.kick(player, group.members.get(a)));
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
         case PING -> PartyMarks.press(player, Float.intBitsToFloat(a), Float.intBitsToFloat(b));
         case CAMP_TRAVEL -> Camps.travel(player, a);
         case CAMP_RESPAWN -> Camps.choose(player, a);
         case LORE_READ -> Lore.again(player, a);
         case LORE_NUDGE -> Lore.nudge(player, a);
         case LORE_ENVELOPE -> Lore.envelope(player, a);
         case LORE_SHOW -> Lore.show(player, a);
         case LORE_LOOK -> Lore.look(player);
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
