package com.sololeveling;

/**
 * A hunter's gate record, kept in their data (RAIDS.md, "Gates", locked 2026-12-17). A wipe bans every participant from
 * the gate's tier until two gates of the tier below are cleared. The ban is on that one tier only. A permanent tally of
 * failures sits beside it. Rank E has no tier below, so a wipe there bans nobody (a decision for the owner).
 *
 * <p>Keys: {@code gate.ban} is the banned rank's ordinal plus one (0 for no ban), {@code gate.ban.n} the tier-below
 * clears counted so far, {@code gate.fails} the tally.
 */
public final class GateRecord {
   /** Tier-below clears needed to lift a ban. */
   public static final int CLEARS_TO_LIFT = 2;

   private GateRecord() {
   }

   /** The rank a hunter is banned from, or null. */
   public static Rank banned(PlayerData data) {
      int ban = data.num("gate.ban");
      return ban <= 0 ? null : Rank.values()[ban - 1];
   }

   /** True when the hunter may not enter a gate of this rank. */
   public static boolean banned(PlayerData data, Rank rank) {
      return banned(data) == rank;
   }

   /** A wipe in a gate of this rank bans the hunter from it. Rank E: nothing below, so no ban. */
   public static void ban(PlayerData data, Rank rank) {
      if (rank.ordinal() == 0) {
         return;
      }
      data.num("gate.ban", rank.ordinal() + 1);
      data.num("gate.ban.n", 0);
   }

   /** A gate of this rank was cleared: counts towards lifting a ban on the tier above it. */
   public static void cleared(PlayerData data, Rank rank) {
      Rank banned = banned(data);
      if (banned == null || rank.ordinal() != banned.ordinal() - 1) {
         return;
      }
      int count = data.num("gate.ban.n") + 1;
      if (count >= CLEARS_TO_LIFT) {
         data.num("gate.ban", 0);
         data.num("gate.ban.n", 0);
      } else {
         data.num("gate.ban.n", count);
      }
   }

   /** One more failure on the hunter's record. */
   public static void tally(PlayerData data) {
      data.add("gate.fails", 1);
   }

   public static int fails(PlayerData data) {
      return data.num("gate.fails");
   }
}
