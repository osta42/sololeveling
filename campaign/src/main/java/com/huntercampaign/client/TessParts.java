package com.huntercampaign.client;

import java.util.List;

/**
 * Tess's body as plain numbers, in the game's model units (16 to a block, down is +y): what the model is built from and what
 * tools/TessSkin.java paints. Nothing of the game in here, so the painter can use it.
 */
public final class TessParts {
   /** The sheet in units; the picture has {@link #DENSE} dots to each. */
   public static final int W = 128, H = 64, DENSE = 4;

   /** A box: where its faces lie on the sheet, its corner from the pivot, its size, and how far it is blown up. */
   public record Box(int u, int v, float x, float y, float z, int w, int h, int d, float grow) {
   }

   public record Part(String name, String parent, float x, float y, float z, Box box) {
   }

   public static final List<Part> ALL = List.of(
      new Part("head", "", 0, 0, 0, new Box(0, 0, -4, -8, -4, 8, 8, 8, 0)),
      new Part("hat", "", 0, 0, 0, new Box(32, 0, -4, -8, -4, 8, 8, 8, 0.35F)),
      new Part("braid", "head", 0, -2.5F, 4.0F, new Box(64, 0, -1.5F, 0, -1, 3, 9, 3, 0)),
      new Part("body", "", 0, 0, 0, new Box(0, 16, -4, 0, -2, 8, 12, 4, 0)),
      new Part("coat", "body", 0, 0, 0, new Box(24, 16, -4, 0, -2, 8, 12, 4, 0.3F)),
      new Part("scarf", "body", 0, 0, 0, new Box(76, 0, -4.5F, -1.2F, -3, 9, 3, 6, 0.1F)),
      new Part("scarf_tail", "body", 2.2F, 1.2F, -3.0F, new Box(106, 0, -1.5F, 0, -0.6F, 3, 7, 1, 0)),
      new Part("right_arm", "", -5, 2, 0, new Box(48, 16, -2, -2, -2, 3, 12, 4, 0)),
      new Part("left_arm", "", 5, 2, 0, new Box(62, 16, -1, -2, -2, 3, 12, 4, 0)),
      new Part("right_cuff", "right_arm", 0, 0, 0, new Box(76, 16, -2, 4, -2, 3, 5, 4, 0.3F)),
      new Part("left_cuff", "left_arm", 0, 0, 0, new Box(90, 16, -1, 4, -2, 3, 5, 4, 0.3F)),
      new Part("shoulder", "left_arm", 0, 0, 0, new Box(104, 16, -1.5F, -2.7F, -2.5F, 4, 3, 5, 0.1F)),
      new Part("right_leg", "", -1.9F, 12, 0, new Box(0, 32, -2, 0, -2, 4, 12, 4, 0)),
      new Part("left_leg", "", 1.9F, 12, 0, new Box(16, 32, -2, 0, -2, 4, 12, 4, 0)),
      new Part("right_boot", "right_leg", 0, 0, 0, new Box(32, 32, -2, 6, -2, 4, 6, 4, 0.3F)),
      new Part("left_boot", "left_leg", 0, 0, 0, new Box(48, 32, -2, 6, -2, 4, 6, 4, 0.28F)),
      new Part("skirt_right", "body", -2.1F, 11.6F, -2.2F, new Box(64, 32, -2, 0, -0.5F, 4, 8, 1, 0)),
      new Part("skirt_left", "body", 2.1F, 11.6F, -2.2F, new Box(74, 32, -2, 0, -0.5F, 4, 8, 1, 0)),
      new Part("skirt_back", "body", 0, 11.6F, 2.2F, new Box(84, 32, -4, 0, -0.5F, 8, 9, 1, 0.1F)),
      new Part("side_right", "body", -4.3F, 11.6F, 0, new Box(102, 32, -0.5F, 0, -2, 1, 8, 4, 0.05F)),
      new Part("side_left", "body", 4.3F, 11.6F, 0, new Box(112, 32, -0.5F, 0, -2, 1, 8, 4, 0.05F)),
      new Part("belt", "body", 0, 0, 0, new Box(16, 48, -4, 9.6F, -2, 8, 2, 4, 0.5F)),
      new Part("pouch", "body", -2.6F, 10.2F, -2.6F, new Box(40, 48, -1.5F, 0, -1.6F, 3, 3, 2, 0)),
      new Part("quiver", "body", 2.5F, 1.0F, 2.6F, new Box(0, 48, -1.5F, 0, 0, 3, 9, 3, 0)),
      new Part("bolts", "quiver", 0, -2.0F, 0.5F, new Box(50, 48, -1, 0, 0, 2, 2, 2, 0)));

   private TessParts() {
   }
}
