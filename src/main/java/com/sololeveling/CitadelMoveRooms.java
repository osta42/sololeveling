package com.sololeveling;

import net.minecraft.world.entity.Mob;

/**
 * Where each of the Citadel's creatures belongs, so that no move carries it out: the guarded rooms' corners, copied from the
 * Hollow Crown's {@code CitadelHostiles} (its ids are for ever), and the six bosses' places from its {@code CitadelFights}.
 * A room this list does not know is held by walls, floor and sight alone.
 */
final class CitadelMoveRooms {
   private static final int[][] ROOMS = new int[64][];
   /** Middle x, middle z, how far from it a boss's own moves may take it. */
   private static final double[][] BOSSES = {{0.5, 168.5, 14.0}, {0.5, 58.5, 16.0}, {0.5, -4.5, 16.0}, {2.5, 2.5, 12.0}, {0.5, -16.5, 14.0}, {0.5, 10.5, 14.0}};

   static {
      room(0, -60, 14, -36, 22); // the infirmary ward
      room(1, -60, 24, -36, 32); // the baths
      room(2, -60, 14, -36, 32); // the operating theatre
      room(3, -60, 14, -36, 22); // the long ward
      room(4, -53, 47, -36, 56); // the examination room
      room(5, -72, 58, -55, 67); // the consulting room
      room(6, -53, 47, -36, 56); // the soldier's room
      room(7, -72, 58, -55, 67); // the scholar's room
      room(8, -53, 58, -36, 67); // the fallen suite
      room(9, -72, 58, -55, 67); // the general's suite
      room(10, -62, 83, -36, 92); // the kitchen
      room(11, -62, 94, -36, 104); // the dining hall
      room(12, -62, 83, -36, 92); // the ambassador's rooms
      room(13, -53, 58, -36, 67); // the bone-setter's room
      room(14, -53, 69, -36, 78); // the leech room
      room(15, -62, 94, -36, 104); // the visiting physician's rooms
      room(16, 36, 14, 60, 22); // the reception
      room(17, 36, 24, 60, 32); // the great laboratory
      room(18, 36, 24, 60, 32); // the broken cell
      room(19, 36, 34, 60, 42); // the collection
      room(20, 55, 58, 72, 67); // the loading hall
      room(21, 55, 58, 72, 67); // the enchantment room
      room(22, 55, 47, 72, 56); // the creature containment
      room(23, 55, 58, 72, 67); // the circle
      room(24, 36, 91, 58, 100); // the herb room
      room(25, 36, 81, 58, 89); // the archives
      room(26, 55, 47, 72, 56); // the cold store
      room(27, 36, 47, 53, 56); // the hall of the charged stone
      room(28, 36, 47, 53, 56); // the threshold
      room(29, 36, 34, 60, 42); // the proving room
      room(32, -8, 106, 8, 122); // the gate passage
      room(33, -8, 106, 8, 122); // the guard hall
      room(34, -25, 100, -11, 108); // the arms store
      room(35, 11, 100, 25, 108); // the quartermaster's workshop
      room(36, -48, -38, -30, -14); // the hall of petitions
      room(37, -48, -38, -30, -14); // the war room
      room(38, -48, -38, -30, -14); // the sealed council
      room(39, 30, -36, 48, -14); // the medical registry
      room(40, 30, -36, 48, -14); // the inquest
      room(41, 28, -9, 40, 9); // the hall of the great balance
      room(42, 30, -36, 48, -14); // the restricted records
      room(43, -48, -38, -30, -14); // the cabinet of relics
      room(44, 28, -9, 40, 9); // the music room
      room(48, -8, -8, 8, 8); // the physicians' common room
      room(49, -8, -8, 8, 8); // the royal antechamber
      room(50, -10, -10, 10, 10); // the bell chamber
      room(51, -12, -43, 12, -20); // the winter garden
      room(52, -12, -42, 12, -20); // the royal guest chamber
      room(53, -11, -45, 11, -26); // the archive behind the grille
      room(54, -11, -32, 11, -24); // the stone king's apse
   }

   private CitadelMoveRooms() {
   }

   private static void room(int id, int x1, int z1, int x2, int z2) {
      ROOMS[id] = new int[] {x1, z1, x2 + 1, z2 + 1};
   }

   private static int id(Mob mob, String start) {
      for (String tag : mob.getTags()) {
         if (tag.startsWith(start)) {
            try {
               return Integer.parseInt(tag.substring(start.length()));
            } catch (NumberFormatException e) {
               return -1;
            }
         }
      }
      return -1;
   }

   /** Whether a move may take it there: inside its room, or nearer to it than it is now if it was lured out. */
   static boolean allows(Mob mob, double x, double z) {
      double there = outside(mob, x, z);
      return there <= 0.0 || there < outside(mob, mob.getX(), mob.getZ()) - 0.05;
   }

   /** How far outside its room a place is; 0 inside. */
   private static double outside(Mob mob, double x, double z) {
      int id = id(mob, CitadelSpoils.ROOM_TAG);
      if (id >= 0 && id < ROOMS.length && ROOMS[id] != null) {
         int[] r = ROOMS[id];
         return Math.hypot(Math.max(0.0, Math.max(r[0] - x, x - r[2])), Math.max(0.0, Math.max(r[1] - z, z - r[3])));
      }
      id = id(mob, CitadelSpoils.BOSS_TAG);
      if (id >= 0 && id < BOSSES.length) {
         double[] b = BOSSES[id];
         return Math.max(0.0, Math.hypot(x - b[0], z - b[1]) - b[2]);
      }
      return 0.0;
   }
}
