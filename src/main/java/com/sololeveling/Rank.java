package com.sololeveling;

/** Hunter ranks, by level. */
public enum Rank {
   E(1, 0xFFAAAAAA), D(10, 0xFF55FF55), C(25, 0xFF55AAFF), B(40, 0xFFAA55FF), A(60, 0xFFFFAA00), S(80, 0xFFFF5555);

   public final int level;
   public final int color;

   Rank(int level, int color) {
      this.level = level;
      this.color = color;
   }

   public static Rank of(int level) {
      Rank rank = E;
      for (Rank r : values()) {
         if (level >= r.level) {
            rank = r;
         }
      }
      return rank;
   }
}
