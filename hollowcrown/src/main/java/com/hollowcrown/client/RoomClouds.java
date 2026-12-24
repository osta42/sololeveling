package com.hollowcrown.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * The game's clouds hang at y 192 to 196 and drift through walls, so also through the Citadel's rooms at that height
 * (the chapel, the towers). While the camera is in such a room there are none. Everywhere else they stay.
 */
public final class RoomClouds {
   /** How far above or below the clouds a room is near enough for them to be seen in it. */
   private static final int NEAR = 12;
   /** The columns looked at: the camera's own and four around it. */
   private static final int[][] AROUND = {{0, 0}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}};
   private static boolean indoors;
   private static Vec3 last = Vec3.ZERO;

   private RoomClouds() {
   }

   /** Asked once or twice a frame: a few comparisons, and within the castle at cloud height five looks at the height map. */
   public static boolean hidden() {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      if (level == null || level.dimension() != Level.OVERWORLD) {
         return indoors = false;
      }
      Vec3 at = mc.gameRenderer.getMainCamera().getPosition();
      if (Math.abs(at.x) > 100 || at.z < -80 || at.z > 140 || !(Math.abs(at.y - level.effects().getCloudHeight()) <= NEAR)) {
         return indoors = false;
      }
      int x = Mth.floor(at.x), z = Mth.floor(at.z), roofed = 0;
      boolean here = false;
      for (int[] d : AROUND) {
         if (level.getHeight(Heightmap.Types.MOTION_BLOCKING, x + d[0], z + d[1]) > at.y) {
            roofed++;
            here |= d[0] == 0 && d[1] == 0;
         }
      }
      // in a doorway or at a window some columns have a roof and some have none: there it stays as it was, so nothing flickers
      if (roofed == AROUND.length || roofed == 0) {
         indoors = roofed > 0;
      } else if (at.distanceToSqr(last) > 64) {
         indoors = here; // just put here from somewhere else
      }
      last = at;
      return indoors;
   }
}
