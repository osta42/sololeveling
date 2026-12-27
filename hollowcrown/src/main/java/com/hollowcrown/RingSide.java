package com.hollowcrown;

import java.util.ArrayList;
import java.util.List;

/**
 * What stands beside the Mourners' Ring: signposts at the places and where it crosses the four roads, the resting bench at
 * the Mourners' Way, and between them milestones, lamps (few still lit), benches, shrines, cairns and now and then a wagon
 * or a statue's base. Nobody has placed them by hand: they follow the road, never at an even distance. Built by WasteRoadside.
 */
final class RingSide {
   static final List<Camps.Sign> ALL;
   /** One letter for each thing, as often as it should come: D dead lamp, L lit one, M milestone, B bench, H shrine, C cairn, F fire bowl, P statue's base, W wagon. */
   private static final String OFTEN = "DDDDDDDDDDLLLMMMMMMMBBBBHHHCCCCFPW";

   static {
      List<Camps.Sign> all = new ArrayList<>();
      List<Integer> held = new ArrayList<>();
      int n = RingLine.length();
      // each built place, at the point of the road nearest to it
      List<Integer> gate = new ArrayList<>();
      List<String> name = new ArrayList<>();
      for (Places.Row p : Places.PLAN) {
         if (p.area() == Places.Area.ASH && stands(p)) {
            int best = 0;
            double least = 1e9;
            for (int i = 0; i < n; i++) {
               double[] at = RingLine.point(i);
               double d = Math.hypot(at[0] - p.x(), at[1] - p.z());
               if (d < least) {
                  least = d;
                  best = i;
               }
            }
            gate.add(best);
            name.add(p.name());
         }
      }
      for (int g = 0; g < gate.size(); g++) {
         List<String> boards = new ArrayList<>(List.of(name.get(g)));
         next(boards, gate, name, gate.get(g), 1);
         next(boards, gate, name, gate.get(g), -1);
         post(all, held, gate.get(g), 'S', 0, boards);
      }
      // where it crosses the four roads
      for (int i = 0; i < n; i++) {
         double[] at = RingLine.point(i), last = RingLine.point(i - 1), then = RingLine.point(i + 1);
         double way = Terrain.trail((int) Math.round(at[0]), (int) Math.round(at[1]));
         if (way > 2 || way > Terrain.trail((int) Math.round(last[0]), (int) Math.round(last[1])) || way >= Terrain.trail((int) Math.round(then[0]), (int) Math.round(then[1])) || held.contains(-i / 40 - 1)) {
            continue;
         }
         held.add(-i / 40 - 1); // one crossing, once
         List<String> boards = new ArrayList<>(List.of("citadel"));
         next(boards, gate, name, i, 1);
         next(boards, gate, name, i, -1);
         post(all, held, i + 10, 'S', 0, boards);
         if (at[1] > 1500 && Math.abs(at[0]) < 900) {
            post(all, held, i - 16, 'B', 2, List.of()); // the Mourners' Way: the marshal's bench
         }
      }
      // on the four roads, for every new place not far from one and not already named where the Ring crosses
      for (int g = 0; g < gate.size(); g++) {
         Places.Row p = Places.row(name.get(g));
         double least = 460;
         int[] on = null;
         for (int route = 0; route < 4; route++) {
            for (int r = Region.RANGE_OUTER + 150; r < Region.FOG_WALL - 150; r += 4) {
               int[] at = Waste.beside(route, r, 0);
               double d = Math.hypot(at[0] - p.x(), at[1] - p.z());
               if (d < least) {
                  least = d;
                  on = new int[] {route, r};
               }
            }
         }
         for (int k = 0; on != null && k < 60; k++) {
            int r = on[1] + (k % 2 == 0 ? 3 : -3) * (k / 2 + 1);
            int[] at = Waste.beside(on[0], r, k % 4 < 2 ? 5 : -5);
            if (!Camps.near(at[0], at[1], 14) && !Waste.near(at[0], at[1], 6) && RingLine.way(at[0], at[1]) > 14 && Camps.SIGNS.stream().allMatch(s -> Math.hypot(s.x() - at[0], s.z() - at[1]) > 11)
                  && all.stream().allMatch(s -> Math.hypot(s.x() - at[0], s.z() - at[1]) > 11)) {
               all.add(new Camps.Sign(at[0], at[1], on[0], 'S', 0, List.of(p.name(), "citadel")));
               break;
            }
         }
      }
      double go = 20;
      for (int k = 0; go < n - 20; k++) {
         int i = (int) go;
         go += 24 + 34 * unit(k, 1);
         if (held.stream().anyMatch(h -> h >= 0 && Math.abs(h - i) < 14)) {
            continue;
         }
         char kind = OFTEN.charAt((int) (OFTEN.length() * unit(k, 2)));
         post(all, held, i, kind, (int) (unit(k, 3) * (kind == 'B' || kind == 'H' || kind == 'W' ? 2 : kind == 'L' || kind == 'F' ? 1 : 3)), List.of());
      }
      ALL = List.copyOf(all);
   }

   private RingSide() {
   }

   /** Only built places are named. The check without the game also looks at the road as it will be with all of them. */
   static boolean stands(Places.Row p) {
      return Places.of(p.name()) != null || Boolean.getBoolean("hollowcrown.ringall");
   }

   private static double unit(int k, int salt) {
      return (Terrain.hash(k, salt, 7730) & 0xFFFF) / 65536.0;
   }

   /** The next built place along the road, `way` 1 forward or -1 back. */
   private static void next(List<String> boards, List<Integer> gate, List<String> name, int from, int way) {
      int n = RingLine.length(), best = -1, least = n;
      for (int g = 0; g < gate.size(); g++) {
         int far = Math.floorMod(way * (gate.get(g) - from), n);
         if (far > 20 && far < least) {
            least = far;
            best = g;
         }
      }
      if (best >= 0 && !boards.contains(name.get(best))) {
         boards.add(name.get(best));
      }
   }

   /** Puts a thing beside the road near a point, on the side and at the spot where the ground is most level; nothing if there is none. */
   private static void post(List<Camps.Sign> all, List<Integer> held, int at, char kind, int form, List<String> boards) {
      boolean must = kind == 'S' || form == 2 && kind == 'B';
      double off = kind == 'P' || kind == 'W' ? 8.5 : 5.6, best = must ? 40 : 1.3;
      int first = unit(at, 4) < 0.5 ? 1 : -1;
      Camps.Sign found = null;
      int where = at;
      for (int step = 0; step <= (must ? 12 : 3); step++) {
         for (int turn = 0; turn < 4; turn++) {
            int i = at + (turn < 2 ? step : -step), side = turn % 2 == 0 ? first : -first;
            double[] p = RingLine.point(i), a = RingLine.point(i - 2), b = RingLine.point(i + 2);
            double dx = b[0] - a[0], dz = b[1] - a[1], len = Math.hypot(dx, dz);
            int x = (int) Math.round(p[0] - side * off * dz / len), z = (int) Math.round(p[1] + side * off * dx / len);
            if (MournersRing.bridged(i) || Terrain.trail(x, z) < 7 || Waste.near(x, z, 4) || Camps.near(x, z, 8) || RingLine.way(x, z) < off - 1) {
               continue;
            }
            double rough = 0.15 * step;
            for (int ox = -2; ox <= 2; ox += 2) {
               for (int oz = -2; oz <= 2; oz += 2) {
                  rough = Math.max(rough, 0.15 * step + Math.abs(WasteRoads.ground(x + ox, z + oz) - MournersRing.bed(i)) * 0.6);
               }
            }
            if (rough < best) {
               best = rough;
               found = new Camps.Sign(x, z, -1, kind, form, List.copyOf(boards));
               where = i;
            }
         }
      }
      if (found != null) {
         all.add(found);
         held.add(where);
      }
   }
}
