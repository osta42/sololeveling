package com.hollowcrown;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Inside the west, healing wing: 34 rooms, their corridors and inner walls. Each storey of each block is drawn once on a
 * {@link HealingCanvas}; the rooms themselves are in {@link HealingWards} (block A), {@link HealingSuites} (B) and
 * {@link HealingTable} (C), the corridors in {@link HealingCorridors}. Room by room: docs/overhaul/int-west.md.
 */
final class HealingRooms {
   private static final Map<Integer, HealingCanvas> DRAWN = new ConcurrentHashMap<>();

   private HealingRooms() {
   }

   static HealingCanvas canvas(Citadel.Block b, int k) {
      return DRAWN.computeIfAbsent(b.id() * 8 + k, key -> {
         HealingCanvas c = new HealingCanvas(b, k);
         switch (b.id()) {
            case Citadel.A -> HealingWards.draw(c, k);
            case Citadel.B -> HealingSuites.draw(c, k);
            default -> HealingTable.draw(c, k);
         }
         HealingCorridors.draw(c, b, k);
         c.join();
         return c;
      });
   }

   /** The walls between a wing's rooms, and between the rooms and the corridor. */
   static BlockState partition(Citadel.Block b, int x, int ax, int z, int k, int hh, int tall) {
      return canvas(b, k).get(ax, hh, z);
   }

   static BlockState wing(Citadel.Block b, int x, int z, int ax, int k, int hh, int tall) {
      return canvas(b, k).get(ax, hh, z);
   }

   /** The floor of storey `k`; one storey too many is the ceiling of the top one. Null leaves the shell's own floor. */
   static BlockState floor(Citadel.Block b, int x, int z, int ax, int k) {
      return k >= b.levels().length ? canvas(b, k - 1).get(ax, HealingCanvas.TOP, z) : canvas(b, k).get(ax, 0, z);
   }

   /** Paints every inner wall of a storey: a base course, a dado, panels between posts, a head beam. The rooms paint over it where they want. */
   static void walls(HealingCanvas c, String base, String dado, String post, String head, String... panel) {
      HealingCanvas.Room all = c.room(0, 0, 1, 1);
      int id = c.ax2 == 60 ? Citadel.A : c.ax2 == 72 ? Citadel.B : Citadel.C;
      for (int ax = 35; ax <= c.ax2; ax++) {
         for (int z = c.z1; z <= c.z2; z++) {
            boolean along = ax == 35 || ax == 54 && id == Citadel.B, across = CitadelWings.crossWall(id, z);
            if (!along && !across) {
               continue;
            }
            boolean upright = along && across || Math.floorMod(along ? z - c.z1 : ax - 36, 4) == 3;
            all.s(ax, 1, z, base);
            all.s(ax, 2, z, upright ? post : dado);
            all.f(ax, 3, z, ax, 8, z, upright ? new String[] {post} : panel);
            all.s(ax, 9, z, head);
         }
      }
      for (int z : CitadelWings.doors(id)) {
         doorway(all, 35, z, post, head);
         if (id == Citadel.B) {
            doorway(all, 54, z, post, head);
         }
      }
   }

   /** The frame round a double door: jambs, a lintel, a light of clear glass over it. The shell hangs the doors. */
   private static void doorway(HealingCanvas.Room all, int ax, int z, String post, String head) {
      all.col(ax, z - 1, 1, 5, post);
      all.col(ax, z + 2, 1, 5, post);
      all.f(ax, 3, z, ax, 3, z + 1, head);
      all.f(ax, 4, z, ax, 4, z + 1, "white_stained_glass_pane");
      all.f(ax, 5, z, ax, 5, z + 1, head);
   }
}
