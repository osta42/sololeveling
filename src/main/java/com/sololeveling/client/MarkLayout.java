package com.sololeveling.client;

import java.util.List;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

/** Where the party's marks go on the screen (docs/PARTY-PING.md): numbers only, so the self-test can check them. */
final class MarkLayout {
   /** How far from the screen's sides, its top and its bottom (the hotbar) a mark must be to count as on the screen. */
   static final int SIDE = 16, TOP = 16, BOTTOM = 48;
   /** An arrow at the bottom edge stands this far up, so that its words are over the bars of health, food, armour and air. */
   static final int LIFT = 78;
   /** Around the crosshair: from {@link #CLEAR} pixels in, a mark is at its faintest; from {@link #FULL} out it is whole. */
   static final float CLEAR = 5.0F, FULL = 26.0F, FAINTEST = 0.18F;

   private MarkLayout() {
   }

   /** A place on the screen in GUI pixels. {@code edge}: it is out of view, this is the point at the edge, and {@code angle} (degrees, 0 = right, 90 = down) the way to it. */
   record Spot(float x, float y, boolean edge, float angle) {
   }

   static Spot project(Matrix4f projection, Matrix4f view, Vec3 camera, Vec3 at, int width, int height) {
      Vector4f v = new Vector4f((float)(at.x - camera.x), (float)(at.y - camera.y), (float)(at.z - camera.z), 1.0F);
      view.transform(v);
      float sideways = v.x, up = v.y, back = v.z;
      projection.transform(v);
      if (v.w > 0.05F) {
         float x = (v.x / v.w * 0.5F + 0.5F) * width, y = (0.5F - v.y / v.w * 0.5F) * height;
         if (x >= SIDE && x <= width - SIDE && y >= TOP && y <= height - BOTTOM) {
            return new Spot(x, y, false, 0.0F);
         }
      }
      // out of view or behind: the way to turn, from the middle of the screen to its edge
      float dx = sideways * Math.abs(projection.m00()) * width;
      // behind counts as down, however high it is: "up" would send the eyes to the sky
      float dy = (back > 0.0F ? back : -up) * Math.abs(projection.m11()) * height;
      if (Math.abs(dx) < 1.0E-3F && Math.abs(dy) < 1.0E-3F) {
         dy = 1.0F;
      }
      float midX = width / 2.0F, midY = height / 2.0F;
      float toX = midX - SIDE, toY = dy < 0.0F ? midY - TOP : midY - LIFT;
      float t = Math.min(dx == 0.0F ? Float.MAX_VALUE : toX / Math.abs(dx), dy == 0.0F ? Float.MAX_VALUE : toY / Math.abs(dy));
      return new Spot(midX + dx * t, midY + dy * t, true, (float)Math.toDegrees(Math.atan2(dy, dx)));
   }

   /** How opaque a mark is that fills this rectangle: it steps back before the crosshair, so it never hides what one aims at. */
   static float fade(float x, float y, float w, float h, int width, int height) {
      float dx = Math.max(0.0F, Math.max(x - width / 2.0F, width / 2.0F - (x + w)));
      float dy = Math.max(0.0F, Math.max(y - height / 2.0F, height / 2.0F - (y + h)));
      float d = (float)Math.sqrt(dx * dx + dy * dy);
      return Math.clamp((d - CLEAR) / (FULL - CLEAR), 0.0F, 1.0F) * (1.0F - FAINTEST) + FAINTEST;
   }

   /** A mark's rectangle on the screen; {@code y} is where it wants to be until {@link #separate} has moved it. */
   static final class Box {
      final float x, w, h;
      float y;

      Box(float x, float y, float w, float h) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
      }

      boolean overlaps(Box other, float at) {
         return this.x < other.x + other.w && other.x < this.x + this.w && at < other.y + other.h && other.y < at + this.h;
      }
   }

   /** Moves the boxes up or down, the first in the list least, until none lies on another; each goes the shortest way that stays on the screen. */
   static void separate(List<Box> boxes, int height) {
      for (int i = 0; i < boxes.size(); i++) {
         place(boxes, i, height);
      }
   }

   /** Moves one box, up or down, off all those before it in the list. */
   static void place(List<Box> boxes, int i, int height) {
      Box box = boxes.get(i);
      float want = Math.clamp(box.y, 1.0F, Math.max(1.0F, height - box.h - 1.0F)), best = Float.NaN;
      for (int c = -1; c < i * 2; c++) {
         float at = c < 0 ? want : c % 2 == 0 ? boxes.get(c / 2).y - box.h - 1.0F : boxes.get(c / 2).y + boxes.get(c / 2).h + 1.0F;
         if (at < 0.0F || at + box.h > height || !Float.isNaN(best) && Math.abs(at - want) >= Math.abs(best - want)) {
            continue;
         }
         boolean free = true;
         for (int j = 0; j < i && free; j++) {
            free = !box.overlaps(boxes.get(j), at);
         }
         if (free) {
            best = at;
         }
      }
      box.y = Float.isNaN(best) ? want : best;
   }

   /** The scale at which one drawn pixel is a whole number of the screen's, so the letters stay sharp: 0 small, 1 normal, 2 large. */
   static float scale(double guiScale, int size) {
      return (float)(Math.max(1L, Math.round(guiScale * 0.8) + size - 1) / guiScale);
   }
}
