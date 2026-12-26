package com.sololeveling;

import com.sololeveling.GateS6Rig.Key;
import java.util.ArrayList;
import java.util.List;

/**
 * Every sword form of gate s6 (docs/gates/s6-thousand-swords.md, sections 6 and 10): when each blow lands, how far, how wide,
 * how hard, and the stances between. The server strikes by this table and the drawing moves by it, so a blow lands when it is
 * seen to land. A change of a number here changes both.
 */
public final class GateS6Forms {
   /** One blow. {@code step}: blocks he goes with it. */
   public record Hit(int at, Cut cut, boolean left, double reach, double arc, double power, double step) {
   }

   /** One attack: its blows, the tick it is over, from when it is an opening (or the tick it is over). */
   public static final class Form {
      public final String name;
      public final Hit[] hits;
      public final int end;
      /** The first tick of the pause after the last blow. */
      public final int open;
      final int[] ticks;
      final Key[] keys;
      /** How a stance is come to: 0 gently, 1 gathering speed, 2 losing it. */
      final byte[] ease;

      private Form(String name, int end, List<Object[]> made, Hit... hits) {
         this.name = name;
         this.hits = hits;
         this.end = end;
         this.open = hits.length == 0 ? end : hits[hits.length - 1].at + 3;
         this.ticks = new int[made.size()];
         this.keys = new Key[made.size()];
         this.ease = new byte[made.size()];
         for (int i = 0; i < made.size(); i++) {
            this.ticks[i] = (Integer)made.get(i)[0];
            this.keys[i] = (Key)made.get(i)[1];
            this.ease[i] = ((Integer)made.get(i)[2]).byteValue();
         }
      }

      /** The stance at a moment. */
      public Key at(float t) {
         t *= 10;
         if (t <= this.ticks[0]) {
            return this.keys[0];
         }
         for (int i = 1; i < this.ticks.length; i++) {
            if (t < this.ticks[i]) {
               float x = (t - this.ticks[i - 1]) / Math.max(1, this.ticks[i] - this.ticks[i - 1]);
               x = switch (this.ease[i]) {
                  case 1 -> x * x;
                  case 2 -> 1 - (1 - x) * (1 - x);
                  default -> x * x * (3 - 2 * x);
               };
               return this.keys[i - 1].to(this.keys[i], x);
            }
         }
         return this.keys[this.keys.length - 1];
      }

      /** Whether a blade is moving to strike at this moment: for its trail. */
      public boolean striking(float t) {
         for (Hit hit : this.hits) {
            if (t > hit.at - 2.5F && t < hit.at + 2) {
               return true;
            }
         }
         return false;
      }

      public Hit last() {
         return this.hits[this.hits.length - 1];
      }
   }

   /** A way to cut: drawn back, passing the middle, done. */
   enum Cut {
      RIGHT, LEFT, OVER, BURY, RISE, RISE_BACK, THRUST, LUNGE, PRICK, WIDE, WIDE_BACK, CROSS, SPIN, POMMEL, BASH, DRAW, DRAW_BACK, PULL, THROW, SHEATH, SHEATH_BACK
   }

   private static Key k() {
      return new Key();
   }

   // ---------------------------------------------------------------- stances

   /** How they stand when nothing is happening, by what is in their hands. */
   static final Key
      LONG = k().body(34, 6, 3, 0, 1.6, 0).feet(5, -6, 2.6).right(-8, 19.5, 9, -.12, -.42, .9).left(5.4, 20.5, -5.4, .2, -.9, -.2).head(2, 0),
      TWIN = k().body(8, 2, 9, 0, 3.4, 0).feet(3.6, -4, 3.6).right(-10.4, 21.5, 8, .35, .28, .9).left(10.4, 21.5, 8, -.35, .28, .9).flat(.4),
      GREAT = k().body(30, 10, 6, 0, 2.6, 0).feet(6, -6, 3.4).right(-9.4, 22, 2.4, -.4, .62, -.62).both(),
      NEEDLE = k().body(46, 8, 0, 0, 2.6, 0).feet(8, -7, 1.6).right(-6, 25.6, 12, .05, .1, 1).left(9, 33, -8, .3, .9, -.2),
      SCABBARD = k().body(20, 4, 6, 0, 2, 0).feet(4, -5, 2.8).right(-8, 24, 8, .25, .5, .8).left(7, 21, 3, .1, -.8, .3),
      OWN = k().body(28, 6, 5, 0, 3, 0).feet(7, -7, 2.6).right(-5.6, 23, 9, -.1, .3, .95).both(),
      EMPTY = k().body(24, 4, 2, 0, .8, 0).feet(3, -4, 2.4).right(-7.6, 18.4, 3, .1, -.9, .3).left(5.4, 20.5, -5.4, .2, -.9, -.2),
      SHIELD = k().body(-26, -8, 8, 0, 3, 0).feet(-5, 5, 3).right(-9.4, 23, -1, -.2, .7, .6).left(3.4, 26, 12, 0, 1, .15),
      BROW = k().body(28, 8, 4, 0, 2.6, 0).feet(5, -6, 2.8).right(-9, 34, 9.4, .96, -.1, .2).left(5.6, 33, 11, .3, .8, -.3).flat(.2),
      HAT = k().body(-16, -4, 12, 0, 4, 0).feet(5, -6, 3).right(4.4, 21, 8.4, .62, -.16, -.77).left(6.6, 20.4, 5.6, .62, -.16, -.77);
   /** What is not a fight. */
   static final Key
      SALUTE = k().body(10, 0, 0, 0, 0, 0).feet(1, -1, 1.8).right(-3.4, 29, 8.4, .05, 1, .06).left(5.6, 18, 0, .1, -1, 0),
      BOWED = k().body(0, 0, 62, 0, .8, 0).feet(0, 0, 1.4).right(-7, 15.6, 5, .1, -1, .1).left(2.4, 24.6, 9.4, -.8, .3, .4).head(24, 0),
      UPRIGHT = k().body(0, 0, 0, 0, 0, 0).feet(0, 0, 1.4).right(-7, 17.6, .8, .02, -1, .1).left(7, 17.6, .8, -.02, -1, .1),
      KNEEL = k().body(0, 0, 10, 0, 9.4, 0).feet(8.6, -9.6, 3).right(-3.4, 14.4, 10.6, 0, -1, .06).left(5, 14.6, 8.6, 0, -1, 0).head(20, 0),
      LISTEN = k().body(0, 0, -7, 0, 0, 0).feet(2, -3, 2.6).right(-4, 44.6, 2, .02, 1, -.04).left(8.6, 21, 1, .3, -1, .1).head(-20, 0),
      REEL = k().body(-14, -10, -15, 7, 4.6, -2).feet(6, -7, 3.4).right(-13, 20, -2, -.6, -.55, .3).left(12, 24, 2, .7, -.3, .3).head(-12, 14),
      SHED = k().body(-10, -14, -4, 0, .6, 0).feet(3, -4, 2.4).right(1.8, 31, 6.4, .6, .4, .5).left(9, 22, 3, .4, -.8, .2),
      LOW = k().body(40, 14, 34, 0, 9, 0).feet(8, -10, 3.6).right(2.8, 15.6, 7, .68, -.14, -.72).left(6.6, 14.8, 3, .68, -.14, -.72).head(-8, 0),
      SHEATHING = k().body(150, 4, 4, 0, 1.6, 0).feet(-3, 3, 2.2).right(-2, 24, -9, .4, -.5, .5).left(8, 21, -2, .5, -.2, -.8).head(8, 150);

   private static Key[] of(Key... keys) {
      return keys;
   }

   /** Drawn back, halfway, done: for the right hand. */
   private static Key[] cut(Cut cut) {
      return switch (cut) {
         case RIGHT -> of(k().body(-24, -30, -3, 0, 1.4, -1).feet(-2, 2, 3).right(-14, 33, -4, -.45, .78, -.42).left(8, 24, 6, .2, .7, .5), k().body(14, 6, 8, 0, 2.6, 1).feet(5, -5, 3).right(-4.4, 27.5, 14, -.38, .22, .95).left(9, 22, 0, .4, -.5, .3),
            k().body(34, 32, 14, 0, 3.4, 2).feet(8, -7, 3).right(9, 19, 9.6, .82, -.4, .34).left(9, 21, -4, .4, -.7, -.2));
         case LEFT -> of(k().body(34, 34, 2, 0, 1.8, 0).feet(5, -5, 3).right(8.6, 30, 6, .8, .55, -.24).left(8, 21, -3, .4, -.6, 0), k().body(12, 0, 8, 0, 2.8, 1.4).feet(6, -6, 3).right(-3.6, 27, 14, .3, .14, .95).left(8, 22, -3, .4, -.6, 0),
            k().body(-16, -30, 9, 0, 3.4, 2.2).feet(8, -7, 3).right(-14.6, 21.6, 5, -.9, -.25, .28).left(8, 23, 4, .3, -.3, .5));
         case OVER -> of(k().body(8, -8, -11, 0, 0, -1).feet(3, -4, 2.8).right(-3.4, 45, -1.6, .03, .93, -.36).both().flat(0), k().body(10, 4, 10, 0, 2.4, 1.6).feet(7, -6, 3).right(-3, 36, 12, 0, .55, .84).both().flat(0),
            k().body(14, 6, 32, 0, 5.4, 3).feet(10, -8, 3.2).right(-2, 18.6, 14, 0, -.36, .93).both().flat(0));
         case BURY -> of(k().body(4, -14, -15, 0, .4, -2).feet(2, -4, 3.4).right(-4.6, 45, -4, -.1, .28, -.96).both().flat(0), k().body(10, 4, 12, 0, 3, 2).feet(8, -7, 3.6).right(-3, 37, 11, 0, .62, .78).both().flat(0),
            k().body(12, 4, 44, 0, 8, 4).feet(12, -9, 3.8).right(-1.6, 11, 15, 0, -.52, .85).both().flat(0));
         case RISE -> of(k().body(-22, -26, 16, 0, 6, -1).feet(-2, 5, 3.4).right(-12, 13.4, -2.6, -.42, -.62, -.66), k().body(10, 0, 8, 0, 4, 1).feet(5, -4, 3.2).right(-5, 21, 13, -.12, -.42, .9), k().body(26, 26, -7, 0, .8, 2).feet(8, -7, 3).right(1.6, 40, 9, .32, .9, .3));
         case RISE_BACK -> of(k().body(38, 28, 18, 0, 6.4, 0).feet(6, -6, 3.4).right(9, 14, 3, .6, -.6, -.53), k().body(14, 4, 9, 0, 4, 1.4).feet(7, -6, 3.2).right(-2, 21, 14, .2, -.4, .9), k().body(-12, -24, -5, 0, 1, 2).feet(9, -7, 3).right(-12, 38, 6, -.5, .84, .2));
         case THRUST -> of(k().body(-16, -26, 5, 0, 3.4, -2).feet(0, -3, 2.8).right(-9.4, 23, -5, .1, .03, 1).left(4, 27, 11, -.2, .5, .8), k().body(20, 0, 9, 0, 4, 2).feet(7, -7, 2.8).right(-6, 27, 8, .03, 0, 1).left(8, 26, 0, .3, .4, 0), k().body(46, 16, 14, 0, 5, 4).feet(12, -9, 2.8).right(-2.6, 28.6, 18, 0, -.02, 1).left(9, 28, -9, .3, .6, -.6));
         case LUNGE -> of(k().body(22, 8, 15, 0, 7.6, -3).feet(4, -9, 2.4).right(-7.6, 21.4, 2.4, .04, .12, 1).left(8, 36, -8, .2, .95, -.1), k().body(40, 8, 10, 0, 6, 3).feet(10, -10, 2.2).right(-5, 25, 12, 0, .02, 1).left(8, 32, -9, .3, .7, -.4), k().body(56, 14, 13, 0, 8.4, 6).feet(17, -12, 2).right(-1, 27.4, 20, 0, 0, 1).left(7, 26, -14, .2, .1, -1));
         case PRICK -> of(k().body(44, 4, -2, 0, 2.4, -.6).feet(7, -7, 1.6).right(-7, 27, 7.4, .06, .02, 1).left(9, 33, -8, .3, .9, -.2), k().body(48, 8, 3, 0, 2.8, .6).feet(9, -7, 1.6).right(-4.4, 28, 13, .03, 0, 1).left(9, 32, -8, .3, .9, -.2), k().body(50, 12, 6, 0, 3.2, 1.4).feet(10, -7, 1.6).right(-2.6, 28.4, 18, 0, 0, 1).left(9, 31, -9, .3, .8, -.3));
         case WIDE -> of(k().body(-42, -38, 2, 0, 3.6, -1).feet(-4, 5, 4.4).right(-12.6, 24.4, -6.4, -.55, .16, -.82).both().flat(1), k().body(8, 4, 8, 0, 4.4, 1).feet(5, -5, 4.4).right(-4, 24, 13.4, -.3, .02, .95).both().flat(1), k().body(44, 40, 7, 0, 4, 2).feet(9, -6, 4.4).right(11.6, 24, 4, .86, .1, -.5).both().flat(1));
         case WIDE_BACK -> of(k().body(44, 42, 3, 0, 3.6, 0).feet(8, -6, 4.4).right(10.6, 25, .6, .62, .18, -.76).both().flat(1), k().body(6, 0, 8, 0, 4.4, 1).feet(6, -5, 4.4).right(-2.6, 24, 13.6, .3, .02, .95).both().flat(1), k().body(-34, -38, 6, 0, 4, 2).feet(7, -6, 4.4).right(-13.4, 25, 1.6, -.84, .12, -.52).both().flat(1));
         case CROSS -> of(k().body(2, 0, -8, 0, 1.6, -1).feet(3, -4, 3.4).right(-14.6, 32, 1.4, -.74, .62, -.26).left(14.6, 32, 1.4, .74, .62, -.26).flat(.6), k().body(4, 0, 9, 0, 3.4, 1.6).feet(7, -6, 3.4).right(-7, 28, 13, .1, .2, .97).left(7, 28, 13, -.1, .2, .97).flat(.8), k().body(6, 0, 24, 0, 4.6, 3).feet(10, -8, 3.4).right(5.4, 20.6, 10.6, .86, -.3, .4).left(-5.4, 22, 11.6, -.86, -.3, .4).flat(.8));
         case SPIN -> of(k().body(-26, -34, 6, 0, 4.4, 0).feet(-3, 4, 3.6).right(-12, 25, -6, -.66, .1, -.74).left(4, 26, 10, -.9, .1, .3).flat(1), k().body(0, 0, 6, 0, 5, 0).feet(3, -3, 4).right(-14.4, 25, 2, -1, .02, .1).left(14.4, 26, 1, 1, .02, -.1).flat(1).turn(190), k().body(26, 20, 7, 0, 4, 0).feet(5, -5, 4).right(-12, 24, 7, -.8, -.05, .6).left(13, 25, -4, .9, .05, -.45).flat(1).turn(360));
         case POMMEL -> of(k().body(20, 14, 2, 0, 3, -1).feet(4, -5, 3.4).right(-3, 27, 4.4, .16, .92, -.36).both(), k().body(24, 10, 8, 0, 3.4, 1.4).feet(8, -6, 3.4).right(-2.4, 28, 10, .16, .84, -.52).both(), k().body(30, 12, 13, 0, 4, 3).feet(10, -7, 3.4).right(-2, 28.6, 15.6, .14, .72, -.68).both());
         case BASH -> of(k().body(-6, -8, 2, 0, 4, -1).feet(-4, 5, 3).right(-10, 22, -2, -.2, .7, .5).left(6, 26, 5, 0, 1, .1), k().body(-24, -10, 9, 0, 4, 2).feet(-6, 8, 3).right(-10, 22, -4, -.2, .7, .5).left(4.6, 27.4, 12, 0, 1, 0), k().body(-38, -16, 14, 0, 4, 4).feet(-7, 11, 3).right(-10, 22, -6, -.2, .7, .5).left(2.6, 28.6, 18, 0, 1, -.1));
         case DRAW -> of(k().body(30, 16, 24, 0, 7.4, -1).feet(7, -9, 3.6).right(3.4, 17.4, 7, .66, -.1, -.74).left(6.8, 16.4, 3.4, .64, -.1, -.76).flat(1), k().body(6, 0, 16, 0, 6.4, 2).feet(10, -9, 3.6).right(-4.4, 23, 14, .3, .05, .95).left(7.6, 18, 0, .6, -.2, -.76).flat(1),
            k().body(-22, -32, 9, 0, 5.6, 3).feet(12, -10, 3.6).right(-14.4, 27, 3.4, -.92, .2, .3).left(7.8, 19, -2, .5, -.3, -.8).flat(1));
         case DRAW_BACK -> of(k().body(-24, -34, 10, 0, 6, 0).feet(8, -8, 3.6).right(-14, 26, -3, -.8, .2, -.56).left(7.8, 19, -2, .5, -.3, -.8).flat(1), k().body(8, 2, 13, 0, 6, 2).feet(10, -9, 3.6).right(-4, 24.6, 14, -.3, .05, .95).left(7.6, 18, 0, .6, -.2, -.76).flat(1),
            k().body(36, 36, 12, 0, 5.6, 3).feet(12, -10, 3.6).right(10.4, 22.6, 8, .9, -.1, .3).left(8, 19, -4, .5, -.3, -.8).flat(1));
         case PULL -> of(k().body(12, -4, 28, 0, 7.4, 0).feet(7, -6, 3.4).right(-4, 17, 12.6, -.05, -1, .12).left(6.6, 21, 6, .1, -.6, .5).flat(0), k().body(12, 2, 14, 0, 4.4, 1).feet(7, -6, 3.2).right(-5, 25, 13, -.1, -.35, .92).flat(0), k().body(24, 22, -6, 0, 1, 1).feet(7, -7, 3).right(0, 40, 8, .26, .92, .28).flat(0));
         case THROW -> of(k().body(-28, -30, -6, 0, 2, -2).feet(-3, 5, 3.2).right(-11.4, 36, -7, .12, .1, 1).left(3, 30, 13, 0, .3, 1), k().body(8, 4, 8, 0, 3, 1).feet(4, -4, 3.2).right(-6, 37, 9, .03, .04, 1).left(8, 25, 3, .2, 0, .8), k().body(38, 28, 20, 0, 4, 3).feet(9, -7, 3.2).right(2.6, 25, 15, .2, -.4, .9).left(9, 22, -5, .3, -.6, -.4));
         case SHEATH -> cut(Cut.RIGHT);
         case SHEATH_BACK -> cut(Cut.LEFT);
      };
   }

   /** Which hand rests how while the other cuts. */
   private static Key[] made(Hit hit, boolean twin) {
      Key[] c = cut(hit.cut);
      if (!hit.left) {
         return c;
      }
      return new Key[] {c[0].other(), c[1].other(), c[2].other()};
   }

   // ---------------------------------------------------------------- putting blows together

   /** {@code stance}: how it begins and ends. {@code end}: the tick it is over. */
   static Form form(String name, Key stance, int end, Hit... hits) {
      return form(name, stance, stance, end, hits);
   }

   private static Form form(String name, Key stance, Key after, int end, Hit... hits) {
      List<Object[]> out = new ArrayList<>();
      boolean twin = false;
      for (Hit hit : hits) {
         twin |= hit.left;
      }
      out.add(new Object[] {0, stance, 0});
      int past = 0;
      double turned = 0;
      for (int i = 0; i < hits.length; i++) {
         Hit hit = hits[i];
         int at = hit.at * 10, span = at - past;
         Key[] c = made(hit, twin);
         if (twin && hit.cut != Cut.CROSS && hit.cut != Cut.SPIN) {
            // the idle blade is already where its own blow begins, or where it rests
            Key off = i + 1 < hits.length && hits[i + 1].left != hit.left && hits[i + 1].cut != Cut.CROSS && hits[i + 1].cut != Cut.SPIN ? made(hits[i + 1], true)[0] : stance;
            for (Key key : c) {
               if (hit.left) {
                  key.rightOf(off);
               } else {
                  key.leftOf(off);
               }
            }
         }
         for (Key key : c) {
            key.k[Key.TURN] += (float)turned;
         }
         int back = past + Math.max(10, Math.min(span - 32, (int)(span * .46)));
         if (span > 36) {
            out.add(new Object[] {back, c[0], 0});
            // held, and a little tighter just before it comes
            Key tight = c[0].copy();
            tight.k[Key.CROUCH] += 1;
            tight.k[Key.LEAN] += 2;
            tight.k[Key.RP + 2] -= .8F;
            out.add(new Object[] {at - 26, tight, 0});
         } else {
            out.add(new Object[] {past + Math.max(6, span - 24), c[0], 0});
         }
         out.add(new Object[] {at - 6, c[1], 1});
         out.add(new Object[] {at + 12, c[2], 2});
         past = at + 14;
         turned = c[2].k[Key.TURN];
      }
      if (hits.length > 0) {
         Key rest = ((Key)out.get(out.size() - 1)[1]).copy();
         out.add(new Object[] {Math.max(past + 10, end * 10 - 100), rest, 0});
         Key done = after.copy();
         done.k[Key.TURN] += (float)turned;
         out.add(new Object[] {end * 10, done, 0});
      }
      return new Form(name, end, out, hits);
   }

   private static Hit hit(int at, Cut cut, double reach, double arc, double power) {
      return new Hit(at, cut, false, reach, arc, power, .5);
   }

   private static Hit hit(int at, Cut cut, double reach, double arc, double power, double step) {
      return new Hit(at, cut, false, reach, arc, power, step);
   }

   private static Hit left(int at, Cut cut, double reach, double arc, double power) {
      return new Hit(at, cut, true, reach, arc, power, .4);
   }

   // ---------------------------------------------------------------- the Beaten

   public static final Form
      LESSON_ONE = form("lesson one", LONG, 34, hit(16, Cut.OVER, 3.0, 60, 1.0, 1)),
      LESSON_TWO = form("lesson two", LONG, 58, hit(14, Cut.RIGHT, 3.0, 90, .7), hit(30, Cut.LUNGE, 4.2, 40, 1.1, 1.8)),
      FLURRY = form("flurry", TWIN, 58, hit(12, Cut.RIGHT, 2.8, 90, .5, .8), left(17, Cut.RIGHT, 2.8, 90, .5), hit(32, Cut.CROSS, 3.2, 120, 1.0, 1)),
      VAULT = form("vault", TWIN, 40, hit(22, Cut.CROSS, 3.0, 110, 1.0, 0)),
      LOAN = form("loan", EMPTY, 46, hit(20, Cut.THROW, 20, 0, 1.0, 0)),
      LOANS = form("three loans", EMPTY, 60, hit(26, Cut.THROW, 16, 0, .7, 0)),
      PULL_CUT = form("pull-cut", EMPTY, 28, hit(13, Cut.PULL, 2.8, 80, .9)),
      RIPOSTE = form("answer", SHIELD, 33, hit(9, Cut.LEFT, 3.2, 100, .8), hit(18, Cut.RIGHT, 3.2, 100, .8)),
      STEP_CUT = form("step cut", SHIELD, 42, hit(14, Cut.RISE, 4.4, 70, 1.1, 2)),
      SHIELD_BASH = form("bash", SHIELD, 24, hit(11, Cut.BASH, 2.4, 70, .4, .8)),
      HEW = form("hew", GREAT, 62, hit(28, Cut.BURY, 5.0, 34, 1.7, 1.2)),
      BOTH_WAYS = form("both ways", GREAT, 66, hit(22, Cut.WIDE, 4.6, 200, 1.0, 1), hit(44, Cut.WIDE_BACK, 4.6, 200, 1.0, 1)),
      DRAG = form("drag", GREAT, 54, hit(34, Cut.RISE, 4.6, 90, 1.3, 0)),
      DRAW = form("draw", HAT, 42, hit(26, Cut.DRAW, 7, 0, 1.4, 7)),
      DRAW_TWICE = form("draw twice", HAT, 74, hit(26, Cut.DRAW, 7, 0, 1.1, 7), hit(46, Cut.DRAW_BACK, 7, 0, 1.3, 7)),
      RAIN = form("rain", HAT, 52, hit(14, Cut.PRICK, 3.6, 34, .4), hit(18, Cut.PRICK, 3.6, 34, .4), hit(22, Cut.PRICK, 3.6, 34, .4), hit(26, Cut.PRICK, 3.6, 34, .4), hit(35, Cut.THRUST, 3.9, 34, .9, .8));

   // ---------------------------------------------------------------- Thole, with what he borrows

   public static final Form
      TAKE = form("take", EMPTY, LONG, 30, hit(16, Cut.PULL, 4.0, 100, .6)),
      LONG_A = form("long A", LONG, 80, hit(14, Cut.RIGHT, 3.8, 120, .8, 1), hit(26, Cut.LEFT, 3.8, 120, .8, 1), hit(48, Cut.OVER, 4.4, 50, 1.4, 1.4)),
      LONG_B = form("long B", LONG, 60, hit(14, Cut.RIGHT, 3.8, 120, .8, 1), hit(26, Cut.LEFT, 3.8, 120, .8, 1), hit(35, Cut.THRUST, 6.0, 30, 1.0, 3)),
      TWIN_A = form("twin A", TWIN, 76, hit(12, Cut.RIGHT, 3.2, 100, .45, .8), left(17, Cut.RIGHT, 3.2, 100, .45), hit(28, Cut.LEFT, 3.2, 100, .45, .8), left(33, Cut.LEFT, 3.2, 100, .45), hit(47, Cut.CROSS, 3.6, 140, 1.2, 1.4)),
      TWIN_B = form("twin B", TWIN, 80, hit(12, Cut.RIGHT, 3.2, 100, .45, .8), left(17, Cut.RIGHT, 3.2, 100, .45), hit(28, Cut.LEFT, 3.2, 100, .45, .8), left(33, Cut.LEFT, 3.2, 100, .45), hit(45, Cut.SPIN, 3.6, 360, .7, 1.2), hit(53, Cut.SPIN, 3.6, 360, .7, 1.2)),
      GREAT_A = form("great A", GREAT, 124, hit(22, Cut.WIDE, 5.0, 200, 1.1, 1), hit(44, Cut.WIDE_BACK, 5.0, 200, 1.1, 1), hit(72, Cut.BURY, 5.6, 40, 2.0, 1.4)),
      GREAT_B = form("great B", GREAT, 94, hit(22, Cut.WIDE, 5.0, 200, 1.1, 1), hit(44, Cut.WIDE_BACK, 5.0, 200, 1.1, 1), hit(55, Cut.POMMEL, 2.6, 70, .4, 1.2), hit(65, Cut.RISE, 3.6, 110, 1.2)),
      NEEDLE_A = form("needle A", NEEDLE, 84, hit(13, Cut.PRICK, 4.6, 24, .5, .9), hit(20, Cut.PRICK, 4.6, 24, .5, .6), hit(27, Cut.PRICK, 4.6, 24, .5, .6), hit(48, Cut.LUNGE, 8.0, 24, 1.5, 5)),
      NEEDLE_B = form("needle B", NEEDLE, 70, hit(13, Cut.PRICK, 4.6, 24, .5, .9), hit(20, Cut.PRICK, 4.6, 24, .5, .6), hit(27, Cut.PRICK, 4.6, 24, .5, .6), hit(34, Cut.PRICK, 4.6, 24, .5, .6), hit(45, Cut.RISE, 3.6, 90, 1.0, .8)),
      LEND = form("lend", LONG, EMPTY, 36, hit(18, Cut.THROW, 30, 0, 1.1, 0)),
      ANSWER = form("answer", BROW, 38, hit(8, Cut.LEFT, 3.6, 110, .8, .8), hit(19, Cut.RIGHT, 3.6, 110, .9, .8)),
      ANSWER_THRUST = form("answer, unasked", BROW, 40, hit(14, Cut.THRUST, 6.0, 30, 1.0, 3)),
      WHEEL = form("wheel", LONG, 40, hit(16, Cut.SPIN, 4.2, 360, .9, 0)),
      BARE = form("scabbard", SCABBARD, 66, hit(13, Cut.SHEATH, 3.0, 100, .4, .8), hit(22, Cut.SHEATH_BACK, 3.0, 100, .4, .8), hit(34, Cut.OVER, 3.0, 70, .6, 1));

   // ---------------------------------------------------------------- Thole, with his own

   public static final Form
      OWN_A = form("own A", OWN, 90, hit(12, Cut.RIGHT, 4.0, 120, .8, 1), hit(21, Cut.LEFT, 4.0, 120, .8, 1), hit(30, Cut.RISE, 4.0, 120, .8, 1), hit(54, Cut.OVER, 4.8, 50, 1.7, 1.8)),
      OWN_B = form("own B", OWN, 71, hit(12, Cut.LEFT, 4.0, 120, .8, 1), hit(21, Cut.RIGHT, 4.0, 120, .8, 1), hit(37, Cut.RISE_BACK, 4.0, 120, .9, 1), hit(43, Cut.RISE, 4.0, 120, 1.1, 1)),
      OWN_C = form("own C", OWN, 70, hit(15, Cut.THRUST, 5.6, 30, .9, 3), hit(29, Cut.SPIN, 3.8, 360, .8, .6), hit(40, Cut.LEFT, 4.0, 140, 1.2, 1.4)),
      LAST_LESSON = form("the last lesson", OWN, 206, hit(16, Cut.OVER, 4.0, 60, .6, 1), hit(28, Cut.RIGHT, 4.0, 120, .6, 1), hit(38, Cut.LEFT, 4.0, 100, .6, .8), hit(43, Cut.RIGHT, 4.0, 100, .6, .6), hit(62, Cut.WIDE, 4.6, 200, .6, 1),
         hit(74, Cut.PRICK, 4.8, 26, .6, .8), hit(81, Cut.PRICK, 4.8, 26, .6, .8), hit(95, Cut.WIDE_BACK, 4.2, 160, .6, 1), hit(124, Cut.OVER, 5.0, 50, 2.0, 2));
   /** The quiet cut: when the line is seen, when he crosses, and what one more takes. */
   public static final int QUIET = 44, QUIET_LINE = 14, QUIET_MORE = 26, QUIET_AFTER = 40;
   public static final double QUIET_FAR = 13;
   /** The thousand: when the first rises, how long each hangs, the time between them at first and at last. */
   public static final int HILL_FROM = 40, HILL_HANG = 20, HILL_SLOW = 24, HILL_FAST = 9;

   /** The numbers of what they do, from {@link FloorMob#FIRST}: the server's and the drawing's. */
   public static final int GUARD_UP = 10;
   private static final java.util.Map<String, Form[]> BY = java.util.Map.of("novice", new Form[] {LESSON_ONE, LESSON_TWO}, "magpie", new Form[] {FLURRY, VAULT}, "lender", new Form[] {LOAN, LOANS, PULL_CUT},
      "answerer", new Form[] {null, RIPOSTE, STEP_CUT, SHIELD_BASH}, "sunderer", new Form[] {HEW, BOTH_WAYS, DRAG}, "quick", new Form[] {DRAW, DRAW_TWICE, RAIN},
      "thole", new Form[] {TAKE, LONG_A, LONG_B, TWIN_A, TWIN_B, GREAT_A, GREAT_B, NEEDLE_A, NEEDLE_B, LEND, null, ANSWER, ANSWER_THRUST, WHEEL, BARE, OWN_A, OWN_B, OWN_C, LAST_LESSON});

   private GateS6Forms() {
   }

   /** What this creature's attack looks like, or null where it is no form of blows. */
   public static Form of(String shape, int act) {
      Form[] all = BY.get(shape);
      return all == null || act < 10 || act - 10 >= all.length ? null : all[act - 10];
   }

   /** When the {@code i}th sword of the thousand comes, counted from the start of the attack. */
   public static int hill(int i, int all) {
      double t = HILL_FROM + HILL_HANG;
      for (int k = 0; k < i; k++) {
         t += HILL_SLOW + (HILL_FAST - HILL_SLOW) * (double)k / Math.max(1, all - 2);
      }
      return (int)Math.round(t);
   }

   /** For the art and the checks. */
   public static Key stance(String name) {
      return switch (name) {
         case "twin" -> TWIN;
         case "great" -> GREAT;
         case "needle" -> NEEDLE;
         case "scabbard" -> SCABBARD;
         case "own" -> OWN;
         case "empty" -> EMPTY;
         case "shield" -> SHIELD;
         case "brow" -> BROW;
         case "hat" -> HAT;
         case "salute" -> SALUTE;
         case "bow" -> BOWED;
         case "upright" -> UPRIGHT;
         case "kneel" -> KNEEL;
         case "lift" -> LISTEN;
         case "reel" -> REEL;
         case "shed" -> SHED;
         case "low" -> LOW;
         case "sheathing" -> SHEATHING;
         default -> LONG;
      };
   }

   /** Two legs under a stance that walks: {@code step} in turns of a leg, {@code walk} 0 to 1. */
   public static Key walk(Key stance, float step, float walk) {
      Key k = stance.copy();
      double a = step * Math.PI * 2, far = 8.6 * walk;
      k.k[Key.FOOT_R] += (float)(Math.sin(a) * far - k.k[Key.FOOT_R] * .6 * walk);
      k.k[Key.FOOT_L] += (float)(-Math.sin(a) * far - k.k[Key.FOOT_L] * .6 * walk);
      k.k[Key.LIFT_R] += (float)(Math.max(0, Math.cos(a)) * 3.4 * walk);
      k.k[Key.LIFT_L] += (float)(Math.max(0, -Math.cos(a)) * 3.4 * walk);
      k.k[Key.YAW] *= 1 - .45F * walk;
      k.k[Key.CROUCH] += (float)(Math.abs(Math.sin(a)) * .9 * walk);
      k.k[Key.LEAN] += 4 * walk;
      return k;
   }
}
