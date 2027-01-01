package com.huntercampaign.client;

import com.huntercampaign.client.TessParts.Box;
import com.huntercampaign.client.TessParts.Part;
import com.huntercampaign.people.Look;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * The two bodies of chapter 5 as plain numbers: Ivo, who is the people's body with more on it, and what answers in the fog.
 * Nothing of the game in here: tools/Chapter5Skin.java paints from it, tools/Chapter5View.java looks at it.
 */
public final class Chapter5Parts {
   /** A body, and its sheet in units. */
   public record Sheet(List<Part> parts, int w, int h) {
   }

   private static Sheet ivo, bird;

   private Chapter5Parts() {
   }

   private static Part part(String name, String parent, double x, double y, double z, double bx, double by, double bz, int w, int h, int d, double grow) {
      return new Part(name, parent, (float)x, (float)y, (float)z, new Box(0, 0, (float)bx, (float)by, (float)bz, w, h, d, (float)grow));
   }

   private static Part joint(String name, String parent, double x, double y, double z) {
      return new Part(name, parent, (float)x, (float)y, (float)z, null);
   }

   // ---------------------------------------------------------------- Ivo

   /** The people's sheet stays as it is, so that its painter can do the cloth; what is his alone lies below it. */
   public static Sheet ivo() {
      if (ivo == null) {
         FolkParts.Sheet base = FolkParts.of(Look.of("ivo"));
         List<Part> own = new ArrayList<>();
         own.add(part("fringe", "head", 0, 0, 0, -3.4, -8.7, -4.9, 5, 2, 2, 0));
         own.add(part("tuft", "head", 0, 0, 0, -2.5, -8.95, -2.5, 6, 2, 5, 0));
         own.add(part("nose", "head", 0, 0, 0, -1, -4.35, -4.55, 2, 3, 1, -0.3));
         own.add(part("spoon", "head", -4.45, -4.4, -0.6, -0.5, -0.5, -4.5, 1, 1, 9, -0.22));
         own.add(part("spoon_bowl", "spoon", 0, 0, 0, -0.5, -1, -6.6, 1, 2, 3, -0.1));
         own.add(part("lapel_right", "torso", -1.9, -11.9, -2.5, -1.1, 0, -0.5, 2, 6, 1, -0.1));
         own.add(part("lapel_left", "torso", 1.9, -11.9, -2.5, -0.9, 0, -0.5, 2, 6, 1, -0.1));
         own.add(part("badge", "torso", 2.9, -8.2, -2.75, -1, -1, -0.5, 2, 2, 1, -0.12));
         own.add(part("strap", "torso", 0, 0, 0, -4, -12, -2, 8, 11, 4, 0.5));
         own.add(part("bag", "torso", -5.4, -1.2, 0.8, -1, 0, -2.5, 2, 5, 5, 0.1));
         own.add(part("flap", "bag", -1.0, 0, 0, -0.5, -0.2, -2.5, 1, 3, 5, 0.18));
         own.add(part("towel", "hip", 3.3, -0.6, -3.0, -1.5, 0, -0.5, 3, 6, 1, 0));
         List<Part> laid = new ArrayList<>();
         int down = pack(own, FolkParts.W, base.h(), laid);
         List<Part> all = new ArrayList<>(base.parts().stream().filter(p -> !p.name().endsWith("_cuff") && !p.name().equals("pouch")).toList());
         all.addAll(laid);
         ivo = new Sheet(List.copyOf(all), FolkParts.W, down);
      }
      return ivo;
   }

   // ---------------------------------------------------------------- what answers

   /** How long the three bones of a leg are. */
   static final float THIGH = 15, SHANK = 27, FOOT = 30;

   public static Sheet bird() {
      if (bird == null) {
         List<Part> p = new ArrayList<>();
         p.add(joint("hip", "", 0, -46, 0));
         p.add(part("body", "hip", 0, 0, 0, -9, -13, -15, 18, 17, 27, 0));
         p.add(part("belly", "body", 0, 0, 0, -7, 2, -13, 14, 6, 22, 0));
         p.add(part("hump", "body", 0, -11, -5, -7, -5, -8, 14, 6, 17, 0));
         p.add(part("breast", "body", 0, -3, -14, -7, -9, -6, 14, 16, 8, 0));
         p.add(part("breast_rag", "breast", 0, 4, -6.3, -8, 0, -0.5, 16, 15, 1, 0));
         p.add(part("breast_rag2", "breast", 0, -4, -6.9, -6, 0, -0.5, 12, 13, 1, 0));
         p.add(part("rump", "body", 0, -3, 11, -6, -7, 0, 12, 13, 9, 0));
         p.add(part("tail_mid", "rump", 0, -5, 7, -4, -0.5, 0, 8, 1, 24, 0));
         p.add(part("tail_right", "rump", -3, -4.5, 6, -4, -0.5, 0, 6, 1, 20, 0));
         p.add(part("tail_left", "rump", 3, -4.5, 6, -2, -0.5, 0, 6, 1, 20, 0));
         for (int i = 0; i < 4; i++) {
            p.add(part("reed" + i, "hump", 0, -3, -7 + i * 5, -8 + i, -13 + i, -0.5, 16 - 2 * i, 14 - i, 1, 0));
         }
         for (int side = -1; side <= 1; side += 2) {
            String s = side < 0 ? "right_" : "left_";
            p.add(part(s + "wing", "body", side * 9.4, -9, -9, side < 0 ? -2 : 0, -3, -4, 2, 17, 26, 0));
            p.add(part(s + "wing_rag", s + "wing", side * 1.0, 11, 4, -0.5, 0, -7, 1, 13, 24, 0));
            p.add(part(s + "wing_tip", s + "wing", side * 0.6, 2, 21, side < 0 ? -1 : 0, -4, 0, 1, 10, 17, 0));
            p.add(part(s + "thigh", "hip", side * 5.2, 2, 1, -3.5, -4, -4.5, 7, 15, 9, 0));
            p.add(part(s + "thigh_rag", s + "thigh", 0, 9, 0, -4, 0, -5, 8, 9, 10, 0));
            p.add(part(s + "shank", s + "thigh", 0, THIGH, 0, -1.5, -2, -1.5, 3, 28, 3, 0));
            p.add(part(s + "knee", s + "shank", 0, SHANK, 0, -2.5, -2.5, -2.5, 5, 5, 5, 0));
            p.add(part(s + "foot", s + "shank", 0, SHANK, 0, -1, 0, -1, 2, 30, 2, 0.25));
            p.add(joint(s + "toes", s + "foot", 0, FOOT, 0));
            p.add(part(s + "toe_a", s + "toes", 0, 0, 0, -1, -1, -13, 2, 1, 14, 0));
            p.add(part(s + "toe_b", s + "toes", 0, 0, 0, -1, -1, -11, 2, 1, 12, 0));
            p.add(part(s + "toe_c", s + "toes", 0, 0, 0, -1, -1, -11, 2, 1, 12, 0));
            p.add(part(s + "toe_d", s + "toes", 0, 0, 0, -1, -1, 0, 2, 1, 7, 0));
         }
         // the neck, four bones in an S
         p.add(part("neck1", "breast", 0, -5, -2, -4, -15, -4, 8, 17, 8, 0));
         p.add(part("neck_rag", "neck1", 0, -9, -4.4, -5, 0, -0.5, 10, 13, 1, 0));
         p.add(part("neck2", "neck1", 0, -14, 0, -3, -14, -3, 6, 15, 6, 0.3));
         p.add(part("neck3", "neck2", 0, -13, 0, -2.5, -13, -2.5, 5, 14, 5, 0.2));
         p.add(part("neck4", "neck3", 0, -12, 0, -2.5, -10, -2.5, 5, 11, 5, 0));
         p.add(part("head", "neck4", 0, -9, 0, -3.5, -5, -6, 7, 7, 10, 0));
         p.add(part("crest_right", "head", -2, -4, 3, -0.5, -2, 0, 1, 5, 16, 0));
         p.add(part("crest_left", "head", 2, -4, 3, -0.5, -2, 0, 1, 5, 16, 0));
         p.add(part("crest", "head", 0, -5, 0, -0.5, -7, -1, 1, 8, 13, 0));
         p.add(part("beak", "head", 0, -1.2, -5.5, -2, -2, -19, 4, 3, 20, 0));
         p.add(part("beak_tip", "beak", 0, 0, -18, -1, -1.6, -17, 2, 2, 18, 0));
         p.add(part("jaw", "head", 0, 0.6, -5, -1.5, 0, -18, 3, 1, 19, 0));
         p.add(part("jaw_tip", "jaw", 0, 0, -17, -0.5, 0, -15, 1, 1, 16, 0));
         p.add(part("pouch", "neck4", 0, -6, -2.5, -3, 0, -5, 6, 9, 7, 0));
         // what it has gathered
         p.add(part("rope", "neck1", 0, -3, 0, -4.5, 0, -4.5, 9, 2, 9, 0.2));
         p.add(joint("bell_a", "rope", -3, 2, -4.8));
         p.add(joint("bell_b", "rope", 0.4, 2, -5.2));
         p.add(joint("bell_c", "rope", 3.6, 2, -4.6));
         for (String b : List.of("a", "b", "c")) {
            p.add(part("bell_" + b + "1", "bell_" + b, 0, 0, 0, -1.5, 0, -1.5, 3, 4, 3, b.equals("b") ? 0.35 : 0));
            p.add(part("bell_" + b + "2", "bell_" + b, 0, 0, 0, -2, 3.4, -2, 4, 2, 4, b.equals("b") ? 0.35 : 0));
         }
         p.add(part("horn_cord", "left_wing", 2.3, -2, 0, -0.5, 0, -0.5, 1, 9, 1, -0.2));
         p.add(part("horn", "horn_cord", 0.3, 9, 0, -0.5, -1, -5, 1, 9, 10, 0.2));
         p.add(part("horn_bell", "horn", 0, 5.5, 5, -2, -2, 0, 4, 4, 5, 0));
         p.add(part("lace", "right_wing", -2.3, 4, 8, -0.5, 0, -0.5, 1, 10, 1, -0.25));
         p.add(part("boot1", "lace", -0.6, 9, -1.2, -1.5, 0, -1.5, 3, 6, 3, 0));
         p.add(part("boot1_toe", "boot1", 0, 0, 0, -1.5, 4, -3.5, 3, 2, 2, 0));
         p.add(part("boot2", "lace", -0.4, 11, 1.8, -1.5, 0, -1.5, 3, 6, 3, 0));
         p.add(part("boot2_toe", "boot2", 0, 0, 0, -1.5, 4, -3.5, 3, 2, 2, 0));
         p.add(part("lamp_cord", "body", -5, 3, -13, -0.5, 0, -0.5, 1, 9, 1, -0.25));
         p.add(part("lamp", "lamp_cord", 0, 9, 0, -2, 0, -2, 4, 5, 4, 0));
         p.add(part("lamp_lid", "lamp_cord", 0, 8, 0, -1.5, -0.6, -1.5, 3, 2, 3, 0));
         p.add(part("ribbon", "neck2", 2.4, -4, 2.6, -1.5, 0, -0.5, 3, 17, 1, 0));
         List<Part> laid = new ArrayList<>();
         int down = pack(p, 256, 0, laid);
         bird = new Sheet(List.copyOf(laid), 256, down);
      }
      return bird;
   }

   /** Lays the boxes on a sheet, from this row down, the high ones first; the order of the parts stays. Returns the sheet's height. */
   private static int pack(List<Part> parts, int wide, int from, List<Part> out) {
      List<Integer> order = new ArrayList<>();
      for (int i = 0; i < parts.size(); i++) {
         out.add(parts.get(i));
         if (parts.get(i).box() != null) {
            order.add(i);
         }
      }
      order.sort(Comparator.comparingInt((Integer i) -> -(parts.get(i).box().h() + parts.get(i).box().d())).thenComparingInt(i -> i));
      int u = 0, v = from, row = 0;
      for (int i : order) {
         Part p = parts.get(i);
         Box b = p.box();
         int w = 2 * (b.w() + b.d()), h = b.h() + b.d();
         if (u + w > wide) {
            u = 0;
            v += row;
            row = 0;
         }
         row = Math.max(row, h);
         out.set(i, new Part(p.name(), p.parent(), p.x(), p.y(), p.z(), new Box(u, v, b.x(), b.y(), b.z(), b.w(), b.h(), b.d(), b.grow())));
         u += w;
      }
      return (v + row + 15) / 16 * 16;
   }
}
