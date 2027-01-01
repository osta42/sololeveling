package com.huntercampaign.client;

import java.util.ArrayList;
import java.util.List;

/** The bodies of walking slag, in model units (down is +y, the ground at 24): what Chapter4SlagModel builds and tools/Chapter4Skin.java paints. Nothing of the game in here. */
public final class Chapter4Parts {
   /** A sheet: its parts, each box with a place of its own on it. */
   public static final class Sheet {
      public final int w;
      public int h;
      public final List<TessParts.Part> parts = new ArrayList<>();
      private int u, v, row;

      Sheet(int w) {
         this.w = w;
      }

      Sheet box(String name, String parent, double px, double py, double pz, double x, double y, double z, int w, int h, int d) {
         int wide = 2 * (w + d), tall = h + d;
         if (this.u + wide > this.w) {
            this.u = 0;
            this.v += this.row;
            this.row = 0;
         }
         this.parts.add(new TessParts.Part(name, parent, (float)px, (float)py, (float)pz, new TessParts.Box(this.u, this.v, (float)x, (float)y, (float)z, w, h, d, 0.0F)));
         this.u += wide;
         this.row = Math.max(this.row, tall);
         this.h = (this.v + this.row + 15) / 16 * 16;
         return this;
      }
   }

   /** As big as a dog. */
   public static final Sheet CLINKER = new Sheet(128);
   /** As big as a cart. */
   public static final Sheet SLAGBACK = new Sheet(256);

   static {
      CLINKER.box("core", "", 0, 16, 0, -5, -4, -6, 10, 7, 12);
      CLINKER.box("plate_top", "core", 0, -4, 0, -5, -3, -5, 10, 3, 9);
      CLINKER.box("lump_top", "plate_top", 1, -3, -1, -3, -3, -3, 6, 3, 6);
      CLINKER.box("plate_left", "core", 5, -1, 0, 0, -3, -5, 3, 6, 9);
      CLINKER.box("plate_right", "core", -5, -1, 0, -3, -3, -5, 3, 6, 9);
      CLINKER.box("plate_back", "core", 0, -1, 6, -4, -3, 0, 8, 6, 3);
      CLINKER.box("head", "core", 0, 0, -6, -3.5, -3, -5, 7, 6, 5);
      CLINKER.box("brow", "head", 0, -3, -3, -4, -1.5, -3, 8, 2, 4);
      CLINKER.box("jaw", "head", 0, 2.5, -1, -3, 0, -4.5, 6, 2, 5);
      for (int i = 0; i < 4; i++) {
         int side = i % 2 == 0 ? -1 : 1, end = i < 2 ? -1 : 1;
         CLINKER.box("leg" + i, "core", side * 4.5, 2, end * 4, -1.5, 0, -1.5, 3, 5, 3);
         CLINKER.box("foot" + i, "leg" + i, 0, 4, 0, -2, 0, -2.4, 4, 2, 4);
      }

      SLAGBACK.box("core", "", 0, 2, 2, -15, -10, -19, 30, 19, 38);
      SLAGBACK.box("plate_left", "core", 15, -2, 0, 0, -9, -18, 6, 18, 24);
      SLAGBACK.box("plate_right", "core", -15, -2, 0, -6, -9, -18, 6, 18, 24);
      SLAGBACK.box("hip_left", "core", 14, -1, 12, 0, -8, -6, 6, 16, 15);
      SLAGBACK.box("hip_right", "core", -14, -1, 12, -6, -8, -6, 6, 16, 15);
      SLAGBACK.box("back", "core", 0, -10, 9, -14, -5, -4, 28, 6, 15);
      SLAGBACK.box("back_lump", "back", 3, -5, 5, -7, -4, -5, 14, 4, 10);
      SLAGBACK.box("rump", "core", 0, 0, 19, -12, -8, 0, 24, 15, 5);
      // the rim of the vent between its shoulders
      SLAGBACK.box("rim_front", "core", 0, -10, -16, -10, -8, -4, 20, 9, 6);
      SLAGBACK.box("rim_left", "core", 9, -10, -6, 0, -7, -8, 6, 8, 15);
      SLAGBACK.box("rim_right", "core", -9, -10, -6, -6, -7, -8, 6, 8, 15);
      SLAGBACK.box("vent", "core", 0, -10, -6, -9, -3, -8, 18, 4, 15);
      SLAGBACK.box("spike_left", "rim_left", 3, -7, 2, -2, -6, -2, 4, 7, 4);
      SLAGBACK.box("spike_right", "rim_right", -3, -7, -2, -2, -5, -2, 4, 6, 4);
      SLAGBACK.box("neck", "core", 0, 1, -19, -8, -6, -5, 16, 13, 7);
      SLAGBACK.box("head", "neck", 0, 1, -5, -10, -7, -13, 20, 12, 14);
      SLAGBACK.box("brow", "head", 0, -7, -6, -11, -3, -9, 22, 5, 12);
      SLAGBACK.box("jaw", "head", 0, 5, -2, -9, 0, -11, 18, 5, 13);
      SLAGBACK.box("tusk_left", "jaw", 8, 1, -9, -1.5, -6, -2, 3, 7, 3);
      SLAGBACK.box("tusk_right", "jaw", -8, 1, -9, -1.5, -6, -2, 3, 7, 3);
      for (int i = 0; i < 4; i++) {
         int side = i % 2 == 0 ? -1 : 1, end = i < 2 ? -1 : 1;
         SLAGBACK.box("leg" + i, "core", side * 14, 5, end * 13, -5, -3, -5, 10, 15, 10);
         SLAGBACK.box("foot" + i, "leg" + i, 0, 11, 0, -6, 0, -7, 12, 6, 13);
      }
   }

   private Chapter4Parts() {
   }
}
