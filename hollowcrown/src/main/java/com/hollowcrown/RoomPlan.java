package com.hollowcrown;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A furnished room drawn as a floor plan: one letter a column, rows running south, and for each letter the blocks that
 * stand there from the floor up. A space or a dot is bare floor. Rooms drawn this way read like a map in the code.
 */
final class RoomPlan {
   private final int x0, z0;
   private final String[] rows;
   private final Map<Character, BlockState[]> key = new HashMap<>();

   /** `x0`, `z0`: the world column of the plan's first letter. */
   RoomPlan(int x0, int z0, String... rows) {
      this.x0 = x0;
      this.z0 = z0;
      this.rows = rows;
   }

   /** What a letter stands for, from the floor up; null leaves a gap. */
   RoomPlan with(char letter, BlockState... column) {
      this.key.put(letter, column);
      return this;
   }

   /** The letter drawn at a column, or a space outside the plan. */
   char letter(int x, int z) {
      int r = z - this.z0, c = x - this.x0;
      return r < 0 || r >= this.rows.length || c < 0 || c >= this.rows[r].length() ? ' ' : this.rows[r].charAt(c);
   }

   /** The block `hh` above the floor (1 is on it), or null. */
   BlockState at(int x, int z, int hh) {
      BlockState[] column = this.key.get(this.letter(x, z));
      return column == null || hh < 1 || hh > column.length ? null : column[hh - 1];
   }
}
