package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The maze of gate a6 as a drawing of cells and hedges, 13 cells by 12, each ten blocks: seven to walk in, three of hedge.
 * It knows which hedges stand and the way from any cell to any other, and it lets a hedge close only if every cell can
 * still be reached from every other. Nothing here asks the game anything. Section 4 of docs/gates/a6-red-thread.md.
 */
public final class GateA6Maze {
   public static final int WIDE = 13, LONG = 12, PITCH = 10, CELLS = WIDE * LONG;
   /** What a cell belongs to: the maze itself, a clearing, the heart. */
   public static final int PLAIN = 0, FIRST = 1, SECOND = 2, THIRD = 3, SIDE = 4, HEART = 5;
   /** Clearings of both arrangements: from and to in cells (i, j). First, second, third, the side way. */
   static final int[][][] ROOMS = {{{1, 9, 3, 10}, {1, 3, 2, 5}, {5, 1, 7, 2}, {10, 4, 11, 6}}, {{9, 9, 11, 10}, {10, 2, 11, 4}, {1, 2, 2, 4}, {1, 7, 2, 9}}};
   static final int[] HEARTS = {4, 4, 8, 8};
   /** The way in from the terrace. */
   public static final int DOOR = cell(6, 11);
   private static final int[][] STEP = {{1, 0}, {0, 1}, {-1, 0}, {0, -1}};

   public final int arrangement;
   private final int[] part = new int[CELLS];
   /** Whether one can walk through here now, for each hedge ({@link #edge}). */
   private final boolean[] open = new boolean[CELLS * 2];

   public GateA6Maze(int arrangement) {
      this.arrangement = arrangement;
      for (int r = 0; r < 5; r++) {
         int[] room = r == 4 ? HEARTS : ROOMS[arrangement][r];
         for (int i = room[0]; i <= room[2]; i++) {
            for (int j = room[1]; j <= room[3]; j++) {
               this.part[cell(i, j)] = r + 1;
            }
         }
      }
      this.grow(new Random(arrangement == 0 ? 41L : 97L));
   }

   // ---------------------------------------------------------------- places

   public static int cell(int i, int j) {
      return j * WIDE + i;
   }

   /** The middle of a cell, in the gate's own places. */
   public static int x(int cell) {
      return (cell % WIDE - 6) * PITCH;
   }

   public static int z(int cell) {
      return (cell / WIDE - 6) * PITCH;
   }

   /** The cell a place lies in; the nearest if it lies outside. */
   public static int at(double x, double z) {
      int i = (int)Math.floor(x / PITCH + 6.5), j = (int)Math.floor(z / PITCH + 6.5);
      return cell(Math.max(0, Math.min(WIDE - 1, i)), Math.max(0, Math.min(LONG - 1, j)));
   }

   public int part(int cell) {
      return this.part[cell];
   }

   /** The cell beside this one, 0 east, 1 south, 2 west, 3 north; -1 at the rim. */
   public static int beside(int cell, int way) {
      int i = cell % WIDE + STEP[way][0], j = cell / WIDE + STEP[way][1];
      return i < 0 || j < 0 || i >= WIDE || j >= LONG ? -1 : cell(i, j);
   }

   /** The number of the hedge on this side of a cell; -1 at the rim. */
   public static int edge(int cell, int way) {
      int other = beside(cell, way);
      return other < 0 ? -1 : way < 2 ? cell * 2 + way : other * 2 + way - 2;
   }

   public static int first(int edge) {
      return edge / 2;
   }

   public static int other(int edge) {
      return beside(edge / 2, edge % 2);
   }

   /** The blocks a hedge between two cells stands on: x0, z0, x1, z1. */
   public static int[] ground(int edge) {
      int x = x(edge / 2), z = z(edge / 2);
      return edge % 2 == 0 ? new int[]{x + 4, z - 3, x + 6, z + 3} : new int[]{x - 3, z + 4, x + 3, z + 6};
   }

   /** Inside one clearing no hedge ever stands. */
   public boolean within(int edge) {
      int a = this.part[first(edge)];
      return a != PLAIN && a == this.part[other(edge)];
   }

   /** Hedges that may move: those with the plain maze on both sides. */
   public boolean moves(int edge) {
      int other = other(edge);
      return other >= 0 && this.part[first(edge)] == PLAIN && this.part[other] == PLAIN;
   }

   /** The way into the heart, shut in a purge until every group is down. */
   public int gate() {
      return this.arrangement == 0 ? edge(cell(6, 3), 1) : edge(cell(3, 6), 0);
   }

   /** The straight way of a hold, from the terrace to the heart. */
   public static List<Integer> straight() {
      return List.of(edge(cell(6, 11), 3), edge(cell(6, 10), 3), edge(cell(6, 9), 3));
   }

   public boolean open(int edge) {
      return edge >= 0 && this.open[edge];
   }

   public void open(int edge, boolean open) {
      this.open[edge] = open;
   }

   // ---------------------------------------------------------------- how it is grown

   private void grow(Random random) {
      int[] group = new int[CELLS];
      for (int c = 0; c < CELLS; c++) {
         group[c] = this.part[c] == PLAIN ? c : 1000 + this.part[c];
      }
      List<Integer> edges = new ArrayList<>();
      for (int e = 0; e < CELLS * 2; e++) {
         if (other(e) < 0) {
            continue;
         }
         if (this.within(e)) {
            this.open[e] = true;
         } else if (this.part[first(e)] != HEART && this.part[other(e)] != HEART) {
            edges.add(e);
         }
      }
      Collections.shuffle(edges, random);
      // a tree over everything first
      for (int e : edges) {
         int a = group[first(e)], b = group[other(e)];
         if (a != b) {
            this.open[e] = true;
            for (int c = 0; c < CELLS; c++) {
               if (group[c] == b) {
                  group[c] = a;
               }
            }
         }
      }
      this.open[this.gate()] = true;
      // then ways round: most blind alleys get a second way out, so that nobody is run down in one
      int left = 12;
      for (int c = 0; c < CELLS; c++) {
         if (this.part[c] == PLAIN && c != DOOR && this.ways(c) == 1) {
            if (left > 0 && random.nextInt(3) > 0) {
               left--;
               continue;
            }
            List<Integer> ways = new ArrayList<>(List.of(0, 1, 2, 3));
            Collections.shuffle(ways, random);
            for (int w : ways) {
               int e = edge(c, w);
               if (e >= 0 && !this.open[e] && this.moves(e)) {
                  this.open[e] = true;
                  break;
               }
            }
         }
      }
      // from the terrace one sees down a real lane first
      this.open[edge(DOOR, 3)] = true;
   }

   public int ways(int cell) {
      int n = 0;
      for (int w = 0; w < 4; w++) {
         if (this.open(edge(cell, w))) {
            n++;
         }
      }
      return n;
   }

   /** Plain cells with only one way out, the terrace's not counted. */
   public List<Integer> blind() {
      List<Integer> all = new ArrayList<>();
      for (int c = 0; c < CELLS; c++) {
         if (this.part[c] == PLAIN && c != DOOR && this.ways(c) == 1) {
            all.add(c);
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- ways

   /** The corners of the eight-sided heart are half hedge: one can stand there, but no way leads through. */
   public static boolean corner(int cell) {
      return Math.abs(x(cell)) == 20 && Math.abs(z(cell)) == 20;
   }

   /** For every cell its next one towards this goal, -1 where there is no way, itself at the goal. */
   private int[] towards(int goal, int without) {
      int[] next = new int[CELLS];
      Arrays.fill(next, -1);
      next[goal] = goal;
      ArrayDeque<Integer> todo = new ArrayDeque<>();
      todo.add(goal);
      while (!todo.isEmpty()) {
         int c = todo.poll();
         if (c != goal && corner(c)) {
            continue;
         }
         for (int w = 0; w < 4; w++) {
            int e = edge(c, w);
            if (e < 0 || e == without || !this.open[e]) {
               continue;
            }
            int n = beside(c, w);
            if (next[n] < 0) {
               next[n] = c;
               todo.add(n);
            }
         }
      }
      return next;
   }

   /** The shortest way from one cell to another, both included; empty if there is none. */
   public List<Integer> way(int from, int to) {
      int[] next = this.towards(to, -1);
      List<Integer> way = new ArrayList<>();
      if (next[from] < 0) {
         return way;
      }
      for (int c = from; ; c = next[c]) {
         way.add(c);
         if (c == to) {
            return way;
         }
      }
   }

   /** The next cell on that way; the cell itself if one is there, or if there is none. */
   public int next(int from, int to) {
      int n = this.towards(to, -1)[from];
      return n < 0 ? from : n;
   }

   /** Whether every cell could still be reached with this hedge shut as well (the heart only if its gate stands open). */
   public boolean spare(int edge) {
      int[] next = this.towards(DOOR, edge);
      boolean heart = this.open[this.gate()] || straight().stream().allMatch(this::open);
      for (int c = 0; c < CELLS; c++) {
         if (next[c] < 0 && (heart || this.part[c] != HEART)) {
            return false;
         }
      }
      return true;
   }

   /** The middle cell of a clearing, 1 to 5. */
   public int middle(int part) {
      int[] r = part == HEART ? HEARTS : ROOMS[this.arrangement][part - 1];
      return cell((r[0] + r[2]) / 2, (r[1] + r[3]) / 2);
   }

   /** The middle of a clearing in blocks, and half of what is free of it: x, z, half as wide, half as long. */
   public double[] room(int part) {
      int[] r = part == HEART ? HEARTS : ROOMS[this.arrangement][part - 1];
      return new double[]{(r[0] + r[2] - 12) * 5.0, (r[1] + r[3] - 12) * 5.0, (r[2] - r[0]) * 5.0 + 3.5, (r[3] - r[1]) * 5.0 + 3.5};
   }

   /** The way the thread shows: from the terrace through the three clearings to the needle. Shut hedges are not on it. */
   public List<Integer> thread(int from, int nextRoom) {
      List<Integer> all = new ArrayList<>();
      int c = from;
      for (int part = nextRoom; part <= 4; part++) {
         int goal = part == 4 ? this.open[this.gate()] ? this.middle(HEART) : first(this.gate()) : this.middle(part);
         if (part == 4 && !this.open[this.gate()] && this.part[goal] == HEART) {
            goal = other(this.gate());
         }
         List<Integer> way = this.way(c, goal);
         for (int k = all.isEmpty() ? 0 : 1; k < way.size(); k++) {
            all.add(way.get(k));
         }
         c = goal;
      }
      return all;
   }
}
