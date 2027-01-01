package com.huntercampaign.client;

import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import java.util.List;

/** The straw people of chapter 2 and the Lodger as plain numbers; tools/Chapter2Skin.java paints them. Nothing of the game in here. */
public final class Chapter2Parts {
   /** A straw person, as tall as one. */
   public static final List<Part> STRAW = List.of(
      new Part("body", "", 0, 12, 0, new Box(0, 16, -4, -12, -2, 8, 12, 4, 0)),
      new Part("coat", "body", 0, 0, 0, new Box(24, 16, -4, -12, -2, 8, 12, 4, 0.35F)),
      new Part("head", "body", 0, -12, 0, new Box(0, 0, -4, -8, -4, 8, 8, 8, -0.3F)),
      new Part("ruff", "body", 0, -12, 0, new Box(32, 0, -5, -1.5F, -3, 10, 3, 6, 0.1F)),
      new Part("brim", "head", 0, -6.6F, 0, new Box(64, 0, -6, 0, -6, 12, 1, 12, 0)),
      new Part("crown", "head", 0, -6.4F, 0, new Box(64, 13, -4, -3.4F, -4, 8, 4, 8, 0.15F)),
      new Part("right_arm", "body", -5.2F, -10.5F, 0, new Box(48, 16, -1.5F, -1, -1.5F, 3, 10, 3, 0.15F)),
      new Part("left_arm", "body", 5.2F, -10.5F, 0, new Box(96, 13, -1.5F, -1, -1.5F, 3, 10, 3, 0.15F)),
      new Part("right_hand", "right_arm", 0, 8.6F, 0, new Box(108, 13, -2, 0, -2, 4, 4, 4, 0)),
      new Part("left_hand", "left_arm", 0, 8.6F, 0, new Box(108, 21, -2, 0, -2, 4, 4, 4, 0)),
      new Part("plate", "right_hand", 0, 3, -2, new Box(102, 32, -3.5F, -3.5F, -0.5F, 7, 7, 1, 0)),
      new Part("right_leg", "", -2, 12, 0, new Box(0, 32, -2, 0, -2, 4, 10, 4, 0)),
      new Part("left_leg", "", 2, 12, 0, new Box(16, 32, -2, 0, -2, 4, 10, 4, 0)),
      new Part("right_foot", "right_leg", 0, 9, 0, new Box(32, 32, -2.5F, 0, -2.5F, 5, 3, 5, 0)),
      new Part("left_foot", "left_leg", 0, 9, 0, new Box(52, 32, -2.5F, 0, -2.5F, 5, 3, 5, 0)),
      new Part("skirt", "body", 0, -1, 0, new Box(72, 32, -4.5F, 0, -3, 9, 10, 6, 0.1F)),
      new Part("scarf", "body", 0, -12, 0, new Box(0, 48, -5, -1.6F, -3.5F, 10, 3, 7, 0.15F)),
      new Part("scarf_tail", "scarf", 2.2F, 1.0F, -3.7F, new Box(36, 48, -1.5F, 0, -0.5F, 3, 8, 1, 0.1F)));

   /** The Lodger: not quite three blocks of harvest straw in other people's clothes. */
   public static final List<Part> LODGER = List.of(
      new Part("body", "", 0, 6, 0, new Box(0, 0, -5, -16, -2.5F, 10, 16, 5, 0)),
      new Part("coat", "body", 0, 0, 0, new Box(30, 0, -5.5F, -16, -3, 11, 13, 6, 0.25F)),
      new Part("skirt", "body", 0, -2.5F, 0, new Box(46, 40, -6, 0, -3.5F, 12, 11, 7, 0)),
      new Part("sleeve", "body", 5.6F, -7, 1, new Box(84, 40, 0, 0, -1, 2, 8, 2, 0)),
      new Part("scarf", "body", 0, -16, 0, new Box(64, 0, -5, -2.4F, -4, 10, 4, 8, 0)),
      new Part("scarf_tail", "scarf", 2.5F, 0.6F, -4.1F, new Box(100, 0, -1.5F, 0, -0.5F, 3, 11, 1, 0)),
      new Part("head", "body", 0, -17, 0, new Box(0, 21, -3.5F, -9, -2.5F, 7, 8, 6, 0)),
      new Part("straw_top", "head", 0, -8.5F, 0.5F, new Box(108, 0, -5, -5, 0, 10, 6, 0, 0)),
      new Part("plate", "head", 0, -5, -3.3F, new Box(26, 21, -5.5F, -5.5F, -0.5F, 11, 11, 1, 0)),
      new Part("right_arm", "body", -6, -14.5F, 0, new Box(50, 21, -2, -1, -1.5F, 3, 14, 3, 0.1F)),
      new Part("right_fore", "right_arm", -0.5F, 12.5F, 0, new Box(62, 21, -1.5F, 0, -1.5F, 3, 13, 3, 0)),
      new Part("right_hand", "right_fore", 0, 12, 0, new Box(74, 21, -2, 0, -2, 4, 4, 4, 0)),
      new Part("dish", "right_hand", 0, 3.6F, -3, new Box(74, 12, -4, 0, -4, 8, 1, 8, 0)),
      new Part("left_arm", "body", 6, -14.5F, 0, new Box(90, 21, -1, -1, -1.5F, 3, 14, 3, 0.1F)),
      new Part("left_fore", "left_arm", 0.5F, 12.5F, 0, new Box(102, 21, -1.5F, 0, -1.5F, 3, 13, 3, 0)),
      new Part("left_hand", "left_fore", 0, 12, 0, new Box(74, 29, -2, 0, -2, 4, 4, 4, 0)),
      new Part("forks", "left_hand", 0, 3, -0.7F, new Box(114, 21, -2.5F, 0, 0, 5, 8, 0, 0)),
      new Part("spoons", "left_hand", 0, 3, 0.9F, new Box(114, 29, -2.5F, 0, 0, 5, 8, 0, 0)),
      new Part("right_leg", "", -2.7F, 6, 0, new Box(0, 35, -1.5F, 0, -1.5F, 3, 9, 3, 0.2F)),
      new Part("right_shin", "right_leg", 0, 9, 0, new Box(12, 35, -1.5F, 0, -1.5F, 3, 7, 3, 0)),
      new Part("right_foot", "right_shin", 0, 6, 0, new Box(24, 35, -2.5F, 0, -3.5F, 5, 3, 6, 0)),
      new Part("left_leg", "", 2.7F, 6, 0, new Box(0, 47, -1.5F, 0, -1.5F, 3, 9, 3, 0.2F)),
      new Part("left_shin", "left_leg", 0, 9, 0, new Box(12, 47, -1.5F, 0, -1.5F, 3, 7, 3, 0)),
      new Part("left_foot", "left_shin", 0, 6, 0, new Box(24, 47, -2.5F, 0, -3.5F, 5, 3, 6, 0)));

   private Chapter2Parts() {
   }
}
