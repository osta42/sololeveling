package com.sololeveling.client;

import com.sololeveling.Skills;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Small one-colour icons, 12 by 12, kept as pixel rows so they stay sharp at every GUI scale. */
final class Icons {
   static final int SIZE = 12;

   private static final String[] QUICKSTEP = {
      "............",
      ".##...##....",
      "..##...##...",
      "...##...##..",
      "....##...##.",
      ".....##...##",
      ".....##...##",
      "....##...##.",
      "...##...##..",
      "..##...##...",
      ".##...##....",
      "............"};
   private static final String[] GRASP = {
      "..#..#..#...",
      "..#..#..#..#",
      "..#..#..#..#",
      "..#..#..#..#",
      "#.########.#",
      "#.##########",
      "############",
      "############",
      ".##########.",
      "..########..",
      "...######...",
      "...######..."};
   private static final String[] REND = {
      ".....##.....",
      ".....##.....",
      "...#.##.#...",
      "...######...",
      "....####....",
      ".....##.....",
      "............",
      "#....##....#",
      ".#...##...#.",
      "..#......#..",
      "############",
      "############"};
   private static final String[] DREAD = {
      "...######...",
      "..########..",
      ".##########.",
      ".#..####..#.",
      ".#..####..#.",
      ".##########.",
      "..###..###..",
      "...######...",
      "...#.##.#...",
      "...#.##.#...",
      "............",
      "............"};
   private static final String[] VEIL = {
      "............",
      "....####....",
      "..##....##.#",
      ".#........#.",
      "#...###..#.#",
      "#..####.#..#",
      "#..###.#...#",
      "#...#.#....#",
      ".#..#.....#.",
      "..##....##..",
      ".#..####....",
      "#..........."};
   static final String[] RUNE = {
      ".....##.....",
      "....####....",
      "...##..##...",
      "..##.##.##..",
      ".##.#..#.##.",
      "##..#..#..##",
      "##..####..##",
      ".##.#..#.##.",
      "..##.##.##..",
      "...##..##...",
      "....####....",
      ".....##....."};
   static final String[] LOCK = {
      "............",
      "....####....",
      "...#....#...",
      "...#....#...",
      "...#....#...",
      "..########..",
      "..########..",
      "..###..###..",
      "..###..###..",
      "..########..",
      "..########..",
      "............"};

   private static final String[] TEMPEST = {
      "#..........#",
      "##........##",
      ".##......##.",
      "..##....##..",
      "...##..##...",
      "....####....",
      "....####....",
      "...##..##...",
      "#.##....##.#",
      ".###....###.",
      ".###....###.",
      "#..#....#..#"};

   private Icons() {
   }

   static String[] of(Skills.Skill skill) {
      return switch (skill) {
         case QUICKSTEP -> QUICKSTEP;
         case GRASP -> GRASP;
         case REND -> REND;
         case DREAD -> DREAD;
         case VEIL -> VEIL;
         case TEMPEST -> TEMPEST;
      };
   }

   /** Draws the icon with its top-left corner at (x, y), one fill per run of pixels. */
   static void draw(GuiGraphicsExtractor g, String[] icon, int x, int y, int color) {
      for (int row = 0; row < icon.length; row++) {
         String line = icon[row];
         int start = -1;
         for (int col = 0; col <= line.length(); col++) {
            boolean on = col < line.length() && line.charAt(col) == '#';
            if (on && start < 0) {
               start = col;
            } else if (!on && start >= 0) {
               g.fill(x + start, y + row, x + col, y + row + 1, color);
               start = -1;
            }
         }
      }
   }
}
