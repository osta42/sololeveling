package com.huntercampaign;

import java.util.List;
import net.minecraft.core.BlockPos;

/**
 * Many tests in one game: :campaign:runFieldServer -Pfield=all runs every builder's test at once, each on ground of its own;
 * -Pfield=people only that one. A test asks {@link #on} whether it is wanted and keeps within 400 blocks of {@link #origin}.
 * No field test may stop or speed up the world's time, or change its rules in a way that another one would feel.
 */
public final class Fields {
   private static final String WANTED = System.getProperty("huntercampaign.field", "");
   private static final List<String> NAMES = List.of("town", "pit", "people", "foes", "scenes", "chapter2", "chapter3", "chapter4", "chapter5", "ending", "townlater", "fights");

   private Fields() {
   }

   public static boolean on(String name) {
      return WANTED.equals(name) || WANTED.equals("all");
   }

   /** 250 high: above anything that stands on a flat test world. */
   public static BlockPos origin(String name) {
      int i = NAMES.indexOf(name);
      if (i < 0) {
         throw new IllegalArgumentException("no field for " + name);
      }
      return new BlockPos(4000 + i * 1000, 250, 4000);
   }
}
