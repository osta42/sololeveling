package com.huntercampaign.client;

import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import com.huntercampaign.people.Look;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Builds a person's body out of their {@link Look}: what the model is made of and what tools/FolkSkin.java paints. Nothing of the
 * game in here. Arms bend at the elbow and legs at the knee; everything above the hips hangs on "hip", so a body can bend, sit and kneel.
 * Where a box lies on the sheet is worked out here, the same for the painter and for the game.
 */
public final class FolkParts {
   public static final int W = 128;

   /** A body and how high its sheet is, in units. */
   public record Sheet(List<Part> parts, int h) {
   }

   private final List<Part> parts = new ArrayList<>();

   private FolkParts() {
   }

   private void none(String name, String parent, double x, double y, double z) {
      this.parts.add(new Part(name, parent, (float)x, (float)y, (float)z, null));
   }

   private void box(String name, String parent, double x, double y, double z, double bx, double by, double bz, int w, int h, int d, double grow) {
      this.parts.add(new Part(name, parent, (float)x, (float)y, (float)z, new Box(0, 0, (float)bx, (float)by, (float)bz, w, h, d, (float)grow)));
   }

   public static Sheet of(Look l) {
      FolkParts f = new FolkParts();
      f.body(l);
      f.head(l);
      f.things(l);
      return f.pack();
   }

   private void body(Look l) {
      int w = l.width, d = l.deep, a = l.arms;
      double hw = w / 2.0, hd = d / 2.0;
      this.none("hip", "", 0, 12, 0);
      this.box("torso", "hip", 0, 0, 0, -hw, -12, -hd, w, 12, d, 0);
      if (l.belly > 0) {
         this.box("belly", "torso", 0, 0, 0, -(w - 1) / 2.0, -7.6, -hd - l.belly + 0.45, w - 1, 7, l.belly, 0.05);
      }
      switch (l.worn) {
         case VEST -> this.box("coat", "torso", 0, 0, 0, -hw, -12, -hd, w, 11, d, 0.35);
         case JACKET -> this.box("coat", "torso", 0, 0, 0, -hw, -12, -hd, w, 12, d, 0.35);
         case FUR -> this.box("coat", "torso", 0, 0, 0, -hw, -12, -hd, w, 11, d, 0.8);
         default -> {
         }
      }
      if (l.worn == Look.Over.JACKET) {
         this.box("collar", "torso", 0, 0, 0, -4.5, -14.1, -2.7, 9, 3, 6, 0.05);
      }
      if (l.stock) {
         this.box("stock", "torso", 0, 0, 0, -3, -13, -2.9, 6, 3, 5, 0.05);
      }
      if (l.scarf != 0) {
         this.box("scarf", "torso", 0, 0, 0, -4.5, -13.2, -3, 9, 3, 6, 0.1);
         this.box("scarf_tail", "torso", 2.2, -10.8, -hd - 1.0, -1.5, 0, -0.6, 3, 7, 1, 0);
      }
      if (l.shawl != 0) {
         int sw = w + 2 * a;
         this.box("shawl", "torso", 0, 0, 0, -sw / 2.0, -12.3, -hd - 1, sw, 5, d + 2, 0.3);
         this.box("shawl_back", "torso", 0, -8, hd + 1.1, -4, 0, -0.5, 8, 6, 1, 0);
         this.box("shawl_knot", "torso", 0, -8.4, -hd - 1.3, -1.5, 0, -0.7, 3, 5, 1, 0);
      }
      if (l.cape) {
         int sw = w + 2 * a;
         this.box("cape", "torso", 0, 0, 0, -sw / 2.0, -12.3, -hd - 1, sw, 6, d + 2, 0.25);
         this.box("cape_back", "torso", 0, -7.2, hd + 1.0, -5, 0, -0.5, 10, 6, 1, 0.1);
      }
      if (l.belt) {
         this.box("belt", "torso", 0, 0, 0, -hw, -2.3, -hd, w, 2, d, 0.5);
         if (l.apron == 0) {
            this.box("pouch", "torso", -hw + 1.6, -1.8, -hd - 0.6, -1.5, 0, -1.6, 3, 3, 2, 0);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         String s = side < 0 ? "right" : "left";
         double in = side < 0 ? -(a - 1) : -1, middle = in + a / 2.0;
         this.box(s + "_arm", "torso", side * (hw + 1), -10, 0, in, -2, -2, a, 6, 4, 0);
         if (side > 0 && l.oneArm) {
            this.none("left_fore", "left_arm", middle, 4, 0);
            continue;
         }
         this.box(s + "_fore", s + "_arm", middle, 4, 0, -a / 2.0, -2, -2, a, 8, 4, 0.02);
         if (l.bareArms) {
            this.box(s + "_roll", s + "_arm", 0, 0, 0, in, 1.4, -2, a, 2, 4, 0.35);
         }
         if (l.worn == Look.Over.JACKET) {
            this.box(s + "_cuff", s + "_fore", 0, 0, 0, -a / 2.0, 0.6, -2, a, 3, 4, 0.3);
         }
         if (l.gloves) {
            this.box(s + "_glove", s + "_fore", 0, 0, 0, -a / 2.0, 2.9, -2, a, 3, 4, 0.2);
         }
      }
      int lw = w == 7 ? 3 : 4;
      double lx = w == 7 ? 1.8 : w / 4.0 - 0.05;
      for (int side = -1; side <= 1; side += 2) {
         String s = side < 0 ? "right" : "left";
         this.box(s + "_leg", "hip", side * lx, 0, 0, -lw / 2.0, 0, -lw / 2.0, lw, 6, lw, 0);
         this.box(s + "_shin", s + "_leg", 0, 6, 0, -lw / 2.0, -2, -lw / 2.0, lw, 8, lw, 0.02);
         if (l.boots) {
            this.box(s + "_boot", s + "_shin", 0, 0, 0, -lw / 2.0, 0.6, -lw / 2.0, lw, 5, lw, side < 0 ? 0.35 : 0.33);
            this.box(s + "_toe", s + "_shin", 0, 0, 0, -lw / 2.0, 3.8, -lw / 2.0 - 1.7, lw, 2, 2, side < 0 ? 0.2 : 0.18);
         } else {
            this.box(s + "_shoe", s + "_shin", 0, 0, 0, -lw / 2.0, 3.75, -lw / 2.0 - 1, lw, 2, lw + 1, side < 0 ? 0.2 : 0.18);
         }
      }
      if (l.skirt != 0) {
         this.box("skirt_top", "hip", 0, 0, 0, -hw, -1, -(d + 1) / 2.0, w, 7, d + 1, 0.4);
         this.box("skirt_low", "skirt_top", 0, 6, 0, -(w + 2) / 2.0, -1.5, -(d + 3) / 2.0, w + 2, l.skirtTo - 4, d + 3, 0.15);
      }
      if (l.tails > 0) {
         int half = (w + 1) / 2;
         this.box("tail_right", "hip", -hw / 2 - 0.05, -0.4, -hd - 0.25, -half / 2.0, 0, -0.5, half, l.tails, 1, 0);
         this.box("tail_left", "hip", hw / 2 + 0.05, -0.4, -hd - 0.25, -half / 2.0, 0, -0.5, half, l.tails, 1, 0);
         this.box("tail_back", "hip", 0, -0.4, hd + 0.25, -hw, 0, -0.5, w, l.tails + 1, 1, 0.1);
         this.box("side_right", "hip", -hw - 0.35, -0.4, 0, -0.5, 0, -hd, 1, l.tails, d, 0.05);
         this.box("side_left", "hip", hw + 0.35, -0.4, 0, -0.5, 0, -hd, 1, l.tails, d, 0.05);
      }
      if (l.apron != 0) {
         double front = l.skirt != 0 ? -(d + 1) / 2.0 - 0.7 : -hd - 0.5;
         int wide = w - 1;
         this.box("apron", l.skirt != 0 ? "skirt_top" : "hip", 0, -0.6, front - Math.max(0, l.belly - 1) * 0.9, -wide / 2.0, 0, -0.5, wide, l.longApron ? 10 : 8, 1, 0);
         if (l.longApron) {
            this.box("bib", "torso", 0, 0, 0, -(w - 2) / 2.0, -9.4, -hd - 0.75, w - 2, l.belly > 1 ? 3 : 9, 1, 0);
         }
         this.box("apron_string", "torso", 0, 0, 0, -hw, -1.2, -hd, w, 1, d, 0.45);
      }
   }

   private void head(Look l) {
      this.box("head", "torso", 0, -12, 0, -4, -8, -4, 8, 8, 8, 0);
      if (l.cut != Look.Hair.BALD) {
         this.box("hair", "head", 0, 0, 0, -4, -8, -4, 8, 8, 8, 0.35);
      }
      boolean covered = l.on == Look.Hat.COIF || l.on == Look.Hat.HEADSCARF || l.on == Look.Hat.WRAP;
      switch (l.cut) {
         case BUN -> {
            if (!covered) {
               this.box("bun", "head", 0, 0, 0, -2, -7.2, 3.9, 4, 4, 3, 0);
            }
         }
         case KNOT -> this.box("bun", "head", 0, 0, 0, -2, -3.8, 4, 4, 3, 3, 0);
         case TAIL -> this.box("tail", "head", 0, -3.2, 4.3, -1.5, 0, -1, 3, 9, 2, 0);
         case BRAID -> this.box("tail", "head", 0, -2.8, 4.2, -1.5, 0, -1, 3, 9, 3, 0);
         case BRAIDS -> {
            this.box("braid_right", "head", -4.3, -3.6, 0.8, -1.6, 0, -1, 2, 6, 2, 0.1);
            this.box("braid_left", "head", 4.3, -3.6, 0.8, -0.4, 0, -1, 2, 6, 2, 0.1);
         }
         case LONG -> this.box("tail", "head", 0, -3.5, 3.2, -4, 0, -0.5, 8, 9, 2, 0.3);
         case BOB -> this.box("bob", "head", 0, 0, 0, -4.5, -6.2, -2.4, 9, 6, 7, 0.2);
         case CURLS -> this.box("curls", "head", 0, 0, 0, -4.5, -9.1, -3.9, 9, 6, 9, 0.25);
         case MESSY -> {
            if (l.on == Look.Hat.NONE) {
               this.box("curls", "head", 0, 0, 0, -3.5, -9.9, -3.5, 7, 2, 7, 0);
            }
         }
         case TUFTS -> {
            this.box("tuft_right", "head", 0, 0, 0, -5.6, -5.9, -0.6, 2, 3, 4, 0);
            this.box("tuft_left", "head", 0, 0, 0, 3.6, -5.9, -0.6, 2, 3, 4, 0);
            this.box("tuft_back", "head", 0, 0, 0, -4, -5.6, 3.5, 8, 3, 2, 0);
         }
         default -> {
         }
      }
      switch (l.on) {
         case FLATCAP -> {
            this.box("hat", "head", 0, 0, 0, -4.5, -9.3, -4.5, 9, 2, 9, 0.25);
            this.box("peak", "head", 0, 0, 0, -3.5, -7.9, -7.2, 7, 1, 3, 0);
         }
         case BRIM -> {
            this.box("brim", "head", 0, 0, 0, -7, -7.5, -7, 14, 1, 14, -0.15);
            this.box("hat", "head", 0, 0, 0, -4, -11.3, -4, 8, 4, 8, 0.4);
         }
         case STRAW -> {
            this.box("brim", "head", 0, 0, 0, -7.5, -7.4, -7.5, 15, 1, 15, -0.2);
            this.box("hat", "head", 0, 0, 0, -4, -10.3, -4, 8, 3, 8, 0.45);
         }
         case RIDING -> {
            this.box("brim", "head", 0, 0, 0, -6.5, -7.3, -6.5, 13, 1, 13, -0.2);
            this.box("hat", "head", 0, 0, 0, -4, -11.0, -4, 8, 4, 8, 0.35);
            this.box("feather", "head", 4.3, -8.2, 0.5, -0.5, -1, 0, 1, 3, 9, -0.2);
         }
         case KERCHIEF -> {
            this.box("hat", "head", 0, 0, 0, -4, -8, -4, 8, 4, 8, 0.55);
            this.box("knot", "head", 0, -4.6, 4.5, -1.5, -1, -0.3, 3, 2, 2, 0);
            this.box("knot_tail", "head", 0, -4.0, 5.2, -2, 0, -0.5, 4, 4, 1, 0);
         }
         case HEADSCARF -> {
            this.box("hat", "head", 0, 0, 0, -4, -8, -4, 8, 9, 8, 0.6);
            this.box("knot", "head", 0, 0, 0, -1.5, 0.2, -4.9, 3, 2, 1, 0.1);
         }
         case COIF -> {
            this.box("hat", "head", 0, 0, 0, -4, -8, -4, 8, 6, 8, 0.55);
            this.box("poof", "head", 0, 0, 0, -4.5, -9.8, -2.6, 9, 6, 8, 0.1);
         }
         case KNIT -> {
            this.box("hat", "head", 0, 0, 0, -4, -9.9, -4, 8, 4, 8, 0.5);
            this.box("hat_cuff", "head", 0, 0, 0, -4, -7.5, -4, 8, 2, 8, 0.8);
            this.box("knot", "head", 0, 0, 0, -1, -12.1, -1, 2, 2, 2, 0.25);
         }
         case COOK -> {
            this.box("hat_cuff", "head", 0, 0, 0, -4, -8.4, -4, 8, 2, 8, 0.5);
            this.box("hat", "head", 0, 0, 0, -4.5, -12.4, -4.5, 9, 4, 9, 0.45);
         }
         case WRAP -> {
            this.box("hat_cuff", "head", 0, 0, 0, -4, -8.1, -4, 8, 3, 8, 0.55);
            this.box("hat", "head", 0, 0, 0, -4.5, -11.4, -3.4, 9, 5, 9, 0.2);
            this.box("knot", "head", 0, 0, 0, -1.5, -9.8, -5.6, 3, 3, 2, 0);
         }
         default -> {
         }
      }
      if (l.beard == Look.Beard.FULL || l.beard == Look.Beard.LONG) {
         this.box("beard", "head", 0, 0, 0, -3.5, -1.9, -4.9, 7, 4, 3, 0.1);
      }
      if (l.beard == Look.Beard.LONG) {
         this.box("beard_low", "head", 0, 2.0, -3.6, -2.5, 0, -0.9, 5, 5, 2, 0);
      }
      if (l.beard == Look.Beard.MOUSTACHE) {
         this.box("moustache", "head", 0, 0, 0, l.belly > 1 ? -3.5 : -2.5, -2.45, -4.85, l.belly > 1 ? 7 : 5, l.belly > 1 ? 2 : 1, 1, 0.05);
      }
      if (l.beard == Look.Beard.WHISKERS) {
         this.box("whisker_right", "head", 0, 0, 0, -4.9, -4.1, -3.3, 1, 4, 3, 0.1);
         this.box("whisker_left", "head", 0, 0, 0, 3.9, -4.1, -3.3, 1, 4, 3, 0.1);
      }
      if (l.nose == 1) {
         this.box("nose", "head", 0, 0, 0, -1, -4.4, -4.6, 2, 3, 1, -0.3);
      } else if (l.nose == 2) {
         this.box("nose", "head", 0, 0, 0, -1, -4.5, -5.35, 2, 3, 2, -0.25);
      } else if (l.nose == 3) {
         this.box("nose", "head", 0, 0, 0, -1, -4.8, -5.7, 2, 3, 2, -0.05);
      }
      if (l.ears) {
         double g = l.who.equals("osbert") ? 0.2 : -0.1;
         this.box("ear_right", "head", 0, 0, 0, -4.9, -5.1, -0.9, 1, 3, 2, g);
         this.box("ear_left", "head", 0, 0, 0, 3.9, -5.1, -0.9, 1, 3, 2, g);
      }
      if (l.glasses) {
         this.box("glasses", "head", 0, 0, 0, -4, -4.9, -4.75, 8, 2, 1, 0.1);
      }
   }

   private void things(Look l) {
      double hw = l.width / 2.0, hd = l.deep / 2.0;
      // in the right hand; the long ones stand upright whatever the arm does (client/FolkPose)
      if (l.thing != Look.Thing.NONE) {
         this.none("thing", "right_fore", 0, 4.8, 0);
      }
      switch (l.thing) {
         case HAMMER -> {
            this.box("thing_shaft", "thing", 0, 0, 0, -0.5, -0.5, -8, 1, 1, 11, 0);
            this.box("thing_iron", "thing", 0, 0, 0, -1.5, -2.5, -10, 3, 5, 3, 0);
         }
         case RAG -> this.box("thing_rag", "thing", 0, 0.5, -1.6, -2, 0, -0.5, 4, 4, 1, 0);
         case LADLE -> {
            this.box("thing_shaft", "thing", 0, 0, 0, -0.5, -0.5, -10, 1, 1, 12, -0.15);
            this.box("thing_iron", "thing", 0, 0, 0, -1.5, -0.6, -12.5, 3, 2, 3, 0);
         }
         case CROOK -> {
            this.box("thing_shaft", "thing", 0, 0, 0, -0.5, -11, -0.5, 1, 27, 1, 0);
            this.box("thing_hook", "thing", 0, 0, 0, -0.5, -12, -3.5, 1, 1, 4, 0);
            this.box("thing_hook2", "thing", 0, 0, 0, -0.5, -12, -4.5, 1, 4, 1, 0);
         }
         case STICK -> {
            this.box("thing_shaft", "thing", 0, 0, 0, -0.5, -1, -0.5, 1, 15, 1, 0);
            this.box("thing_hook", "thing", 0, 0, 0, -0.5, -1.4, -2.5, 1, 1, 4, 0.1);
         }
         case BROOM -> {
            this.box("thing_shaft", "thing", 0, 0, 0, -0.5, -7, -0.5, 1, 19, 1, 0);
            this.box("thing_straw", "thing", 0, 0, 0, -2.5, 11, -1, 5, 5, 2, 0);
         }
         case SPADE -> {
            this.box("thing_shaft", "thing", 0, 0, 0, -0.5, -5, -0.5, 1, 16, 1, 0);
            this.box("thing_hook", "thing", 0, 0, 0, -1.5, -5.6, -0.5, 3, 1, 1, 0.05);
            this.box("thing_iron", "thing", 0, 0, 0, -2, 10.5, -0.5, 4, 6, 1, 0);
         }
         case ROD -> {
            this.box("thing_shaft", "thing", 0, 0, 0, -0.5, -21, -0.5, 1, 30, 1, -0.15);
            this.box("thing_reel", "thing", 0, 0, 0, -1, 0.5, -1.6, 2, 2, 1, 0);
         }
         case PENCIL -> this.box("thing_coal", "thing", 0, 0.4, -1.4, -0.5, -0.5, -3, 1, 1, 4, -0.2);
         case BOOK -> this.box("thing_book", "thing", 0, 0.4, -1.2, -2.5, -0.5, -3.5, 5, 1, 5, 0);
         case SICKLE -> {
            this.box("thing_shaft", "thing", 0, 0, 0, -0.5, -0.5, -3, 1, 1, 5, 0);
            this.box("thing_iron", "thing", 0, 0, 0, -0.5, -4.5, -4, 1, 5, 1, -0.15);
            this.box("thing_iron2", "thing", 0, 0, 0, -0.5, -5.5, -3.2, 1, 1, 4, -0.15);
         }
         case SABRE -> {
            this.box("thing_grip", "thing", 0, 0, 0, -0.5, -0.5, -2, 1, 1, 5, 0.05);
            this.box("thing_guard", "thing", 0, 0, 0, -1.5, -1.5, -2.9, 3, 4, 1, -0.05);
            this.box("thing_blade", "thing", 0, 0, 0, -0.5, -1, -18, 1, 2, 16, -0.2);
            this.box("scabbard", "hip", hw + 1.2, -1.2, -0.6, -0.5, -0.4, -1, 1, 14, 2, 0);
            this.box("scabbard_hilt", "scabbard", 0, 0, 0, -0.5, -4.2, -0.5, 1, 4, 1, 0.1);
            this.box("scabbard_guard", "scabbard", 0, 0, 0, -0.5, -1.2, -1.9, 1, 1, 4, 0.15);
         }
         default -> {
         }
      }
      if (l.basket) {
         this.none("basket", "left_fore", 0, 2.2, 0);
         this.box("basket_arch", "basket", 0, 0, 0, -3.5, -0.9, -0.5, 7, 5, 1, 0);
         this.box("basket_body", "basket", 0, 0, 0, -3.5, 3.6, -3, 7, 4, 6, 0);
         this.box("basket_top", "basket", 0, 0, 0, -3, 2.6, -2.5, 6, 2, 5, 0);
      }
      if (l.doll) {
         this.box("doll", "left_fore", 0, 5.2, -0.6, -1, 0.9, -0.5, 2, 4, 1, 0.1);
         this.box("doll_head", "doll", 0, 0, 0, -1, -1, -1, 2, 2, 2, 0.1);
      }
      if (l.roll) {
         this.box("roll", "torso", hw + 1.0, -5.2, -0.5, -1, -1, -6.5, 2, 2, 13, 0.1);
      }
      if (l.baby) {
         this.box("baby", "torso", 0, 0, 0, -3, -8.2, -hd - 3.2, 6, 5, 3, 0.15);
         this.box("baby_head", "torso", -1.2, -9.0, -hd - 1.9, -1.5, -2, -1.5, 3, 3, 3, 0.1);
      }
      if (l.keys) {
         this.box("keys", "hip", -hw - 1.0, -0.6, -1.2, -0.5, 0, -1.5, 1, 4, 3, 0);
      }
   }

   /** Puts the boxes on the sheet, the high ones first, row under row. */
   private Sheet pack() {
      List<Integer> order = new ArrayList<>();
      for (int i = 0; i < this.parts.size(); i++) {
         if (this.parts.get(i).box() != null) {
            order.add(i);
         }
      }
      order.sort(Comparator.comparingInt((Integer i) -> -(this.parts.get(i).box().h() + this.parts.get(i).box().d())).thenComparingInt(i -> i));
      int u = 0, v = 0, row = 0;
      for (int i : order) {
         Part p = this.parts.get(i);
         Box b = p.box();
         int w = 2 * (b.w() + b.d()), h = b.h() + b.d();
         if (u + w > W) {
            u = 0;
            v += row;
            row = 0;
         }
         row = Math.max(row, h);
         this.parts.set(i, new Part(p.name(), p.parent(), p.x(), p.y(), p.z(), new Box(u, v, b.x(), b.y(), b.z(), b.w(), b.h(), b.d(), b.grow())));
         u += w;
      }
      return new Sheet(List.copyOf(this.parts), (v + row + 15) / 16 * 16);
   }
}
