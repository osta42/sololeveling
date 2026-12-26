package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.Floor15Mobs;
import com.sololeveling.Floor15Mother;
import com.sololeveling.Floor15Rig;
import com.sololeveling.Floor15Rig.Fk;
import com.sololeveling.Floor15Rig.Stance;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Floor 15 alive (docs/floors/15-bleeding-pens.md): the drakes by {@link Floor15Rig}, the chains and lines that hold them, the sky coming down. */
final class Floor15Art extends FloorArt {
   private static final float DEGREES = (float)(180 / Math.PI);
   /** Where the hall stands in the world, and when the sky broke (a moment of the game's clock), if it has. */
   private static double hallX, hallY, hallZ;
   private static long broke = Long.MIN_VALUE;

   /** The rig turns the drawn bones through this. */
   private record Bones(DeepArt.Pose p) implements Floor15Rig.Out {
      @Override
      public void turn(String bone, float x, float y, float z) {
         this.p.turn(bone, x, y, z);
      }

      @Override
      public void move(String bone, float x, float y, float z) {
         this.p.move(bone, x, y, z);
      }

      @Override
      public void size(String bone, float x, float y, float z) {
         this.p.size(bone, x, y, z);
      }

      @Override
      public void mode(String bone, int mode) {
         this.p.mode(bone, mode);
      }
   }

   private static float hash(int i, int k) {
      return Mth.frac(Mth.sin(i * 12.9898F + k * 78.233F) * 43758.547F);
   }

   private static void show(DeepArt.Pose p, String bone, boolean on) {
      p.mode(bone, on ? 0 : 3);
   }

   private static int told(FloorMob mob) {
      int flags = 0;
      for (int i = 0; i < 8; i++) {
         flags |= mob.flag(i) ? 1 << i : 0;
      }
      return flags;
   }

   // ---------------------------------------------------------------- the drakes

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      switch (shape) {
         case "mother" -> this.mother(mob, p, partial, age, act, t, walk, step);
         case "tapped" -> {
            Stance s = Floor15Rig.tapped(act, t, age, walk, step, told(mob));
            Floor15Rig.emit(Floor15Rig.TAPPED, s, new Bones(p));
            inside(p, s, 4);
            sign(p, "wlane", act == Floor15Mobs.SKIM && t < 24, t);
            dust(p, act == Floor15Mobs.FALL ? t - 18 : -1, 16, 1.2F);
         }
         case "beater" -> {
            Stance s = Floor15Rig.beater(act, t, age, walk, step, told(mob));
            Floor15Rig.emit(Floor15Rig.BEATER, s, new Bones(p));
            inside(p, s, 3);
            float swing = 7 * sin(age * 0.11F) + 16 * walk * sin(step) - s.bodyZ;
            p.turn("cl", 9 * walk, 0, swing).turn("cr", 9 * walk, 0, swing * 0.9F).turn("rl", 6 * sin(age * 0.09F), 0, swing * 1.3F).turn("rr", 6 * sin(age * 0.08F), 0, swing * 1.2F);
            boolean left = mob.flag(Floor15Mobs.SIDE);
            sign(p, "whalfl", act == Floor15Mobs.DOWNBEAT && left && t < 25, t);
            sign(p, "whalfr", act == Floor15Mobs.DOWNBEAT && !left && t < 25, t);
            sign(p, "wdrop", act == Floor15Mobs.DROP && t < 31, t);
            sign(p, "wclaw", act == Floor15Mobs.SNATCH && t < 23, t);
            sign(p, "wgale", act == Floor15Mobs.GALE && t < 68, t);
            if (act == Floor15Mobs.DROP) {
               // it leaves the ground, its warning does not
               p.move("wdrop", 0, -lift(mob, partial), 0);
            }
            dust(p, act == Floor15Mobs.FALL ? t - 24 : -1, 16, 2.0F);
         }
         case "eyas" -> {
            Floor15Rig.emit(Floor15Rig.EYAS, Floor15Rig.eyas(act, t, age, walk, step, 0, told(mob)), new Bones(p));
            tag(p, mob.form());
            sign(p, "whop", act == Floor15Mobs.HOP && t < 27, t);
            p.move("whop", 0, -lift(mob, partial), 3.6F * (1 - Math.clamp((t - 18) / 8, 0.0F, 1.0F)));
            young(p);
         }
         default -> {
         }
      }
   }

   /** How far a creature is above the floor it left. */
   private static float lift(FloorMob mob, float partial) {
      double up = Mth.lerp(partial, mob.yo, mob.getY()) - hallY;
      return up > 0 && up < 60 ? (float)up : 0;
   }

   private static void young(DeepArt.Pose p) {
      for (int i = 0; i < 2; i++) {
         show(p, "th" + i, false);
      }
      show(p, "maw", false);
   }

   private static void tag(DeepArt.Pose p, int number) {
      for (int i = 7; i <= 10; i++) {
         show(p, "tag" + i, i == number);
      }
   }

   /** The violet in them: down the throat, behind the teeth, out into the wings vein by vein. */
   private static void inside(DeepArt.Pose p, Stance s, int joints) {
      for (int i = 0; i < joints; i++) {
         show(p, "th" + i, s.throat > 0.12F + 0.7F * i / joints);
      }
      show(p, "maw", s.throat > 0.35F && s.jaw > 5);
      for (String w : new String[] {"vwl", "vwr"}) {
         show(p, w + "a", s.veins > 0.08F);
         show(p, w + "b", s.veins > 0.25F);
         for (int i = 0; i < 4; i++) {
            show(p, w + i, s.veins > 0.4F + 0.14F * i);
         }
      }
   }

   /** A warning on the ground: it opens quickly and beats once a while before the blow. */
   private static void sign(DeepArt.Pose p, String bone, boolean on, float t) {
      show(p, bone, on);
      if (on) {
         float open = 0.25F + 0.75F * ramp(t, 0, 6);
         p.size(bone, open, 1, open);
      }
   }

   private static void dust(DeepArt.Pose p, float t, float over, float wide) {
      for (int i = 0; i < 10; i++) {
         float own = t - i * 0.5F;
         show(p, "dust" + i, own > 0);
         if (own > 0) {
            float a = i * 2.4F + own * 0.05F, r = wide * (0.3F + 0.7F * hash(i, 1)), k = 1 - ramp(own, over * 0.5F, over);
            p.move("dust" + i, r * Mth.cos(a), 0.3F + own * (0.05F + 0.06F * hash(i, 2)), r * 1.6F * sin(a)).turn("dust" + i, own * 9, own * 13, 0).size("dust" + i, k, k, k);
         }
      }
      if (t > 0) {
         float gone = ramp(t, 0, over);
         p.size("whole", 1 - 0.25F * gone, 1 - 0.85F * gone, 1 - 0.25F * gone).move("whole", 0, -0.6F * gone, 0);
      }
   }

   // ---------------------------------------------------------------- the Broodmother

   private static float turning(FloorMob mob) {
      return -Mth.wrapDegrees(mob.yBodyRot - mob.yBodyRotO);
   }

   private void mother(FloorMob mob, DeepArt.Pose p, float partial, float age, int act, float t, float walk, float step) {
      int told = told(mob);
      Stance s = Floor15Rig.mother(act, t, mob.form(), age, walk, step, turning(mob), told);
      Bones bones = new Bones(p);
      Floor15Rig.emit(Floor15Rig.MOTHER, s, bones);
      inside(p, s, 4);
      sign(p, "wrake", act == Floor15Mother.RAKE && t < 33, t);
      sign(p, "wbite", act == Floor15Mother.BITE && t < 24, t);
      sign(p, "wtail", act == Floor15Mother.TAIL && t < 22, t);
      sign(p, "wlash", act == Floor15Mother.LASH && t < 44, t);
      boolean last = mob.flag(Floor15Mother.LAST), fire = act == Floor15Mother.FIRE;
      sign(p, "wfire", fire && !last && t > 4 && t < 80, t - 4);
      sign(p, "wfire2", fire && last && t > 4 && t < 80, t - 4);
      sign(p, "wgale", act == Floor15Mother.GALE && t < 70, t);
      int strips = act == Floor15Mother.CHAINS && t < 27 ? Floor15Mother.strips(mob.form(), mob.flag(Floor15Mother.MANY)) : 0;
      for (int i = 0; i < 5; i++) {
         sign(p, "wc" + i, i < strips, t);
         if (i < strips) {
            p.turn("wc" + i, 0, Floor15Mother.strip(i, strips), 0);
         }
      }
      this.breath(p, s, act, t, last, partial, mob, age, walk, step, told);
      // her shadow, and the ring she will come down in
      boolean stoop = act == Floor15Mother.STOOP && t > 18 && t < 90, leap = act == Floor15Mother.MOMENT && t > 86 && t < 141;
      show(p, "sdark", stoop || leap);
      show(p, "sround", stoop && t > 60 && t < 89);
      if (stoop || leap) {
         float up = lift(mob, partial), wide = 4.6F * (1 - 0.35F * Math.min(1, up / 40)) * ramp(t, stoop ? 18 : 86, stoop ? 30 : 96);
         p.move("sdark", 0, -up, 0).size("sdark", wide, 1, wide).move("sround", 0, -up, 0);
         float beat = 1 + 0.03F * sin(t * 0.9F);
         p.size("sround", beat, 1, beat);
      }
   }

   private void breath(DeepArt.Pose p, Stance s, int act, float t, boolean last, float partial, FloorMob mob, float age, float walk, float step, int told) {
      boolean fire = act == Floor15Mother.FIRE && t > 38 && t < 88, smoke = act == Floor15Mother.GUTTER && t > 40 && t < 96;
      Vector3f mouth = null;
      if (fire || smoke) {
         Fk fk = new Fk(Floor15Rig.MOTHER);
         Floor15Rig.emit(Floor15Rig.MOTHER, s, fk);
         mouth = fk.at("head", 0, 12.3, 17.4);
      }
      for (int i = 0; i < 24; i++) {
         String b = "blaze" + i;
         float u = Mth.frac(t * 0.075F + i / 24.0F), born = t - u / 0.075F;
         boolean on = fire && born > 38 && born < 79;
         show(p, b, on);
         if (on) {
            float reach = last ? 14 : 26, r = u * reach, a = (hash(i, 3) - 0.5F) * 0.74F, k = (0.55F + 2.4F * u) * (1 - 0.8F * ramp(u, 0.8F, 1.0F)), down = ramp(u, 0, 0.3F);
            float x = Mth.lerp(ramp(u, 0, 0.2F), mouth.x, 0) + sin(a) * r, z = Mth.lerp(ramp(u, 0, 0.3F), mouth.z, 14) + Mth.cos(a) * r;
            p.move(b, x, Mth.lerp(down, mouth.y, 0.7F) + 0.4F * sin(age * 0.6F + i), z).turn(b, 10 - 22 * u + 14 * sin(age * 0.5F + i * 2), a * DEGREES, age * 16 + i * 40).size(b, k, k, k);
         }
      }
      for (int i = 0; i < 8; i++) {
         String b = "smoke" + i;
         float u = Mth.frac(t * 0.045F + i / 8.0F);
         boolean on = smoke && t - u / 0.045F > 38;
         show(p, b, on);
         if (on) {
            float k = 0.5F + 2.2F * u * (1 - ramp(u, 0.6F, 1));
            p.move(b, mouth.x + (hash(i, 1) - 0.5F) * 3 * u, mouth.y + 5 * u * u + u, mouth.z + 2.5F * u).turn(b, age * 3 + i * 50, age * 4, 0).size(b, k, k, k);
         }
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> {
            hallX = prop.getX();
            hallY = prop.getY();
            hallZ = prop.getZ();
         }
         case "mother" -> {
            Stance s = Floor15Rig.mother(Floor15Mother.FALL, Floor15Rig.END + since, 5, 0, 0, 0, 0, 0);
            Floor15Rig.emit(Floor15Rig.MOTHER, s, new Bones(p));
            inside(p, s, 4);
            for (String sign : new String[] {"wrake", "wbite", "wtail", "wlash", "wfire", "wfire2", "wgale", "wc0", "wc1", "wc2", "wc3", "wc4", "sdark", "sround"}) {
               show(p, sign, false);
            }
            for (int i = 0; i < 24; i++) {
               show(p, "blaze" + i, false);
               show(p, "smoke" + i, false);
            }
         }
         case "eyas" -> {
            float lift = state >= 16 ? ramp(since, 10, 50) : 0;
            Floor15Rig.emit(Floor15Rig.EYAS, Floor15Rig.eyas(Floor15Mobs.FALL, 100, age, 0, 0, lift, 0), new Bones(p));
            tag(p, state & 15);
            show(p, "whop", false);
            young(p);
         }
         case "hung" -> this.hung(prop, p, age, state, since);
         case "bollard0", "bollard1" -> {
            if (shape.endsWith("1")) {
               p.turn("drum", 4, 0, 0);
            }
            boolean hot = state == 2;
            show(p, "hot", hot);
            if (hot) {
               float k = 0.8F + 0.2F * sin(age * 0.3F);
               p.size("hot", 1, k * (1 - 0.7F * ramp(since, 170, 200)), 1);
            }
            if (state == 1) {
               p.move("ring", 0, 0.55F * hold(since, 0, 3, 4, 10) + 0.2F * hold(since, 11, 13, 14, 18), 0).turn("ratchet", 0, 70 * ramp(since, 0, 14), 0).turn("ring", 0, 0, 5 * sin(since * 0.9F) * (1 - ramp(since, 0, 30)));
            }
         }
         case "tap" -> {
            p.turn("wheel", 0, 0, state == 1 ? -420 * ramp(since, 0, 18) : 0);
            show(p, "full", state == 0);
            show(p, "dry", state != 0);
         }
         case "chain" -> this.chain(prop, p, partial, age, state, since);
         case "post" -> this.post(prop, p, partial, age, state, since);
         case "cradles" -> {
            for (int i = 0; i < 6; i++) {
               p.turn("child" + i, 0, 30 * sin(age * 0.011F + i * 2), 0).move("child" + i, 0, 0.05F * sin(age * 0.03F + i), 0);
               p.turn("egg" + i, 0.6F * sin(age * 0.02F + i), 0, 0.6F * sin(age * 0.017F + i * 3));
               if (state == 1) {
                  show(p, "lamp" + i, true);
                  p.mode("lamp" + i, sin(age * 1.7F + i * 5) + sin(age * 0.61F + i) > 0.9F ? 1 : 0);
               }
            }
            if (state == 2) {
               rock(p, "egg4", since, 9);
            } else if (state == 3) {
               rock(p, "egg5", since - 6, 13);
            }
         }
         case "canvas" -> {
            float nod = sin(age * 0.027F);
            p.turn("arm", 3.5F * nod, 7 * sin(age * 0.011F), 0).turn("neck", -3 * nod, 0, 0).turn("head", 8 * sin(age * 0.027F - 0.7F), 4 * sin(age * 0.019F), 0);
         }
         case "slabs" -> this.slabs(prop, p, since);
         case "crack" -> {
            for (int i = 0; i < 6; i++) {
               show(p, "c" + i, since > i * 1.6F);
            }
         }
         case "north" -> p.move("gate", 0, state == 1 ? 11.2F * ramp(since, 6, 60) : 0, 0);
         case "south" -> p.move("gate", 0, state == 1 ? -6.4F * ramp(since, 0, 44) : 0, 0);
         case "shade" -> {
            float wide = 4.4F * ramp(since, 0, 8);
            p.size("dark", wide, 1, wide);
            show(p, "face", false);
         }
         case "ember" -> {
            float left = 1 - ramp(since, 56, 80), come = ramp(since, 0, 5);
            p.size("root", 1, 1, 1);
            for (int i = 0; i < 7; i++) {
               float k = left * come * (0.75F + 0.35F * sin(age * 0.5F + i * 2.1F));
               p.size("f" + i, 0.6F + 0.4F * k, k, 0.6F + 0.4F * k).turn("f" + i, 9 * sin(age * 0.33F + i), age * 5, 9 * sin(age * 0.29F + i * 2));
            }
         }
         default -> {
         }
      }
   }

   private static void rock(DeepArt.Pose p, String egg, float t, float far) {
      if (t > 0 && t < 60) {
         p.turn(egg, 0, 0, far * sin(t * 0.32F) * hold(t, 0, 6, 14, 56));
      }
   }

   private static final float[][] DROOP = {{0.45F, 3.2F, 1.9F}, {0.8F, 2.4F, 2.6F}, {0.9F, 1.5F, 2.9F}, {0.8F, 0.8F, 3.6F}, {0.7F, 0.06F, 4.6F}, {0.7F, 0.06F, 17.4F}};
   private static final Map<FloorProp, float[]> SHY = new WeakHashMap<>();

   private void hung(FloorProp prop, DeepArt.Pose p, float age, int state, float since) {
      float down = state >= 4 ? ramp(since, 0, 80) : 0;
      // it turns its head away from whoever comes near
      Player near = prop.level().getNearestPlayer(prop, 9.0);
      float want = 0;
      if (near != null && down == 0) {
         double a = Math.toRadians(prop.getYRot()), dx = near.getX() - prop.getX(), dz = near.getZ() - prop.getZ();
         want = dx * Math.cos(a) + dz * Math.sin(a) > 0 ? -1 : 1;
      }
      float[] now = SHY.computeIfAbsent(prop, k -> new float[] {0, age});
      now[0] += (want - now[0]) * (1 - (float)Math.exp(-Math.clamp(age - now[1], 0.0F, 5.0F) * 0.07F));
      now[1] = age;
      Floor15Rig.emit(Floor15Rig.HUNG, Floor15Rig.hung(state & 3, age, now[0], down), new Bones(p));
      p.move("sling", 0, -1.6F * down, 0);
      for (int i = 0; i < 3; i++) {
         show(p, "th" + i, false);
      }
      show(p, "maw", false);
      show(p, "line", state < 4);
      show(p, "dryline", state >= 4);
      show(p, "slug", state < 4);
      if (state < 4) {
         float at = Mth.frac(age * 0.3F / 18 + hash(prop.getId(), 1)) * 18;
         for (int i = 0; i + 1 < DROOP.length; i++) {
            Vector3f a = new Vector3f(DROOP[i]), b = new Vector3f(DROOP[i + 1]);
            float l = a.distance(b);
            if (at <= l || i + 2 == DROOP.length) {
               lay(p, "slug", a.lerp(b, Math.min(1, at / l), new Vector3f()), b, 0);
               break;
            }
            at -= l;
         }
      }
   }

   private void slabs(FloorProp prop, DeepArt.Pose p, float t) {
      if (broke == Long.MIN_VALUE || prop.level().getGameTime() - (long)t - broke > 100 || prop.level().getGameTime() < broke) {
         broke = prop.level().getGameTime() - (long)t;
      }
      for (int i = 0; i < Floor15Rig.SLABS; i++) {
         double[] at = Floor15Rig.slab(i);
         float own = t - i * 0.45F, land = 46 + 14 * hash(i, 4), u = Math.clamp(own / land, 0.0F, 1.0F), out = ramp(u, 0, 1);
         boolean stays = i < Floor15Rig.STAY;
         float gone = stays ? 0 : ramp(own, land, land + 7);
         String b = "s" + i;
         show(p, b, own > -4 && gone < 0.98F);
         float still = 1 - u;
         p.move(b, (float)at[0] * out, 60.5F * (1 - u * u) + 0.02F, (float)at[2] * out)
            .turn(b, still * (300 + 420 * hash(i, 5)), 360 * hash(i, 6) + still * 160, still * (200 + 300 * hash(i, 7))).size(b, 1 - gone, 1 - gone, 1 - gone);
      }
   }

   // ---------------------------------------------------------------- chains and lines

   /** Lays a bone made at the origin along +z from one point to another; stretched to reach if {@code made} is its length. */
   private static void lay(DeepArt.Pose p, String bone, Vector3f a, Vector3f b, float made) {
      float dx = b.x - a.x, dy = b.y - a.y, dz = b.z - a.z, flat = Mth.sqrt(dx * dx + dz * dz), l = Mth.sqrt(flat * flat + dy * dy);
      p.move(bone, a.x, a.y, a.z).turn(bone, -(float)Mth.atan2(dy, flat) * DEGREES, (float)Mth.atan2(dx, dz) * DEGREES, 0);
      if (made > 0) {
         p.size(bone, 1, 1, Math.max(0.02F, l / made));
      }
   }

   /** Points of something that hangs between two others and lies on the floor where it reaches it. */
   private static Vector3f[] hang(Vector3f a, Vector3f b, int n, float length, float floor) {
      float d = a.distance(b), sag = length > d ? Mth.sqrt(0.375F * d * (length - d)) : 0;
      Vector3f[] all = new Vector3f[n + 1];
      for (int i = 0; i <= n; i++) {
         float t = i / (float)n;
         all[i] = a.lerp(b, t, new Vector3f());
         all[i].y = Math.max(Math.min(all[i].y, floor), all[i].y - sag * 4 * t * (1 - t));
         if (all[i].y < floor + 0.01F && sag > 0.4F) {
            // what lies does not lie straight
            float side = 0.5F * Math.min(1, sag * 0.3F) * Mth.sin(i * 1.1F), l = Math.max(0.1F, Mth.sqrt((b.x - a.x) * (b.x - a.x) + (b.z - a.z) * (b.z - a.z)));
            all[i].add((b.z - a.z) / l * side, 0, -(b.x - a.x) / l * side);
         }
      }
      return all;
   }

   private static FloorMob her;
   private static FloorProp lying;
   private static long sought = Long.MIN_VALUE;

   /** Looks once a tick for the Broodmother, or for what lies there after her. */
   private static void seek() {
      Minecraft mc = Minecraft.getInstance();
      long now = mc.level.getGameTime();
      if (now == sought) {
         return;
      }
      sought = now;
      her = null;
      lying = null;
      for (Entity e : mc.level.entitiesForRendering()) {
         if (e instanceof Floor15Mother one && (her == null || one.distanceToSqr(mc.player) < her.distanceToSqr(mc.player))) {
            her = one;
         } else if (e instanceof FloorProp prop && prop.shape().equals("f15/mother")) {
            lying = prop;
         }
      }
   }

   /** Where her cuff is, seen from a thing that is not turned; null if she is nowhere. */
   private static Vector3f cuff(FloorProp from, int leg, float partial) {
      seek();
      Fk fk = new Fk(Floor15Rig.MOTHER);
      double x, y, z;
      float yaw;
      if (her != null) {
         float walk = Math.min(1, her.walkAnimation.speed(partial)), step = her.walkAnimation.position(partial) * 0.62F;
         Floor15Rig.emit(Floor15Rig.MOTHER, Floor15Rig.mother(her.act(), her.acting(partial), her.form(), her.tickCount + partial, walk, step, turning(her), told(her)), fk);
         x = Mth.lerp(partial, her.xo, her.getX());
         y = Mth.lerp(partial, her.yo, her.getY());
         z = Mth.lerp(partial, her.zo, her.getZ());
         yaw = Mth.rotLerp(partial, her.yBodyRotO, her.yBodyRot);
      } else if (lying != null) {
         Floor15Rig.emit(Floor15Rig.MOTHER, Floor15Rig.mother(Floor15Mother.FALL, Floor15Rig.END + 100, 5, 0, 0, 0, 0, 0), fk);
         x = lying.getX();
         y = lying.getY();
         z = lying.getZ();
         yaw = lying.getYRot();
      } else {
         return null;
      }
      return world(Floor15Rig.cuff(fk, leg), x - from.getX(), y - from.getY(), z - from.getZ(), yaw);
   }

   /** A point of a creature that stands here, turned so: count from something near, floats are short. */
   private static Vector3f world(Vector3f at, double x, double y, double z, float yaw) {
      float a = yaw / DEGREES, c = Mth.cos(a), s = Mth.sin(a);
      return new Vector3f((float)(x + at.x * c - at.z * s), (float)(y + at.y), (float)(z + at.x * s + at.z * c));
   }

   /** For each broken chain, the links that trail behind her foot. */
   private static final Map<FloorProp, Vector3f[]> TRAILS = new WeakHashMap<>();
   private static final int LIMP = 9;

   private void chain(FloorProp prop, DeepArt.Pose p, float partial, float age, int state, float since) {
      int which = state >> 2, n = Floor15Rig.LINKS;
      boolean dry = (state & 1) != 0, off = (state & 2) != 0;
      Vector3f foot = cuff(prop, Floor15Rig.chainOf(which), partial);
      float mx = (float)(hallX - prop.getX()), mz = (float)(hallZ - 10 - prop.getZ()), l = Math.max(1, Mth.sqrt(mx * mx + mz * mz));
      show(p, "whip", false);
      show(p, "slug", !dry && !off && foot != null);
      for (int i = 0; i < n; i++) {
         show(p, "t" + i, !dry && !off);
         show(p, "d" + i, dry || off);
      }
      if (off || foot == null) {
         this.broken(prop, p, foot, mx / l, mz / l, since);
         return;
      }
      TRAILS.remove(prop);
      Vector3f eye = new Vector3f(foot.x, 0, foot.z).normalize().mul(2.2F).add(0, 1.9F, 0);
      float d = eye.distance(foot), length = Math.max(d * 1.004F, d + (40 - d) * 0.55F), tight = 0;
      int act = her == null ? 0 : her.act();
      float t = her == null ? 0 : her.acting(partial);
      boolean pulls = act == Floor15Mother.HEAVE && her.form() == which + 1;
      if (pulls) {
         tight = Math.max(hold(t, 8, 14, 17, 24), Math.max(hold(t, 28, 34, 37, 44), ramp(t, 48, 54)));
      } else if (act == Floor15Mother.MOMENT && which == 3) {
         tight = hold(t, 2, 10, 30, 36);
      }
      length = Mth.lerp(tight, length, d * 1.0005F);
      Vector3f[] at = hang(eye, foot, n, length, 0.28F);
      for (int i = 0; i < n; i++) {
         if (tight > 0.5F) {
            at[i].y += 0.12F * tight * Mth.sin(i * 0.45F) * Mth.sin(age * 2.6F);
         }
         lay(p, "k" + i, at[i], at[i + 1], 1);
      }
      // the bright slug runs from her to the drum
      float along = (1 - Mth.frac(age * 0.3F / Math.max(6, d))) * (n - 1);
      int k = Math.min(n - 1, (int)along);
      Vector3f go = at[k].lerp(at[k + 1], along - k, new Vector3f());
      lay(p, "slug", go, at[k], 0);
      if (pulls && t > 28 && t < 58) {
         Vector3f a = new Vector3f(eye.x, 0.07F, eye.z), b = new Vector3f(foot.x, 0.07F, foot.z);
         show(p, "whip", true);
         lay(p, "whip", a, b, 1);
      }
   }

   /** The stump hangs from its drum; the rest she drags. */
   private void broken(FloorProp prop, DeepArt.Pose p, Vector3f foot, float dx, float dz, float since) {
      int n = Floor15Rig.LINKS;
      float whip = 1 - ramp(since, 0, 16);
      Vector3f last = new Vector3f(dx * 2.2F, 1.9F, dz * 2.2F);
      for (int i = 0; i < LIMP; i++) {
         float r = 2.2F + 0.35F * Math.min(i, 2) + 1.25F * Math.max(0, i - 1), side = 0.8F * Mth.sin(i * 0.9F);
         float y = Math.max(0.28F, 1.9F - 0.95F * (i + 1)) + whip * 2.4F * Mth.sin((i + since) * 0.7F) * i / LIMP;
         Vector3f next = new Vector3f(dx * r - dz * side, Math.max(0.28F, y), dz * r + dx * side);
         lay(p, "k" + i, last, next, 1);
         last = next;
      }
      int m = n - LIMP;
      Vector3f[] trail = TRAILS.get(prop);
      if (foot == null) {
         for (int i = LIMP; i < n; i++) {
            show(p, "k" + i, false);
         }
         return;
      }
      float link = 1.2F;
      if (trail == null) {
         trail = new Vector3f[m + 1];
         Vector3f back = new Vector3f(dx * 12, 0.28F, dz * 12);
         for (int i = 0; i <= m; i++) {
            trail[i] = foot.lerp(back, i / (float)m, new Vector3f());
         }
         TRAILS.put(prop, trail);
      }
      trail[0].set(foot);
      for (int i = 1; i <= m; i++) {
         Vector3f a = trail[i - 1], b = trail[i];
         b.y = Math.max(0.28F, Math.min(b.y - 0.12F, a.y));
         Vector3f d = new Vector3f(b).sub(a);
         float far = d.length();
         if (far > link) {
            b.set(d.mul(link / far).add(a));
            b.y = Math.max(0.28F, b.y);
         }
      }
      for (int i = 0; i < m; i++) {
         lay(p, "k" + (LIMP + i), trail[i], trail[i + 1], 1);
      }
   }

   private static final Map<FloorProp, Vector3f[]> LINES = new WeakHashMap<>();

   private void post(FloorProp prop, DeepArt.Pose p, float partial, float age, int state, float since) {
      int how = state & 3, n = Floor15Rig.LINE;
      p.turn("wheel", 0, 0, how == 1 ? -420 * ramp(since, 0, 18) : 0);
      show(p, "full", how != 1);
      show(p, "dry", how == 1);
      Entity on = prop.level().getEntity(state >> 2);
      Vector3f[] at = LINES.get(prop);
      Vector3f tap = new Vector3f(0.4F, 1.4F, 0);
      if (how == 0 && on instanceof FloorMob mob) {
         boolean tapped = mob instanceof Floor15Mobs.Tapped;
         float walk = Math.min(1, mob.walkAnimation.speed(partial)), step = mob.walkAnimation.position(partial) * 0.62F, own = mob.tickCount + partial, t = mob.acting(partial);
         Fk fk = new Fk(tapped ? Floor15Rig.TAPPED : Floor15Rig.BEATER);
         Floor15Rig.emit(tapped ? Floor15Rig.TAPPED : Floor15Rig.BEATER,
            tapped ? Floor15Rig.tapped(mob.act(), t, own, walk, step, told(mob)) : Floor15Rig.beater(mob.act(), t, own, walk, step, told(mob)), fk);
         Vector3f w = world(Floor15Rig.collar(fk, tapped), Mth.lerp(partial, mob.xo, mob.getX()) - prop.getX(), Mth.lerp(partial, mob.yo, mob.getY()) - prop.getY(),
            Mth.lerp(partial, mob.zo, mob.getZ()) - prop.getZ(), Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot));
         // the post itself is turned
         float a = prop.getYRot() / DEGREES, c = Mth.cos(a), s = Mth.sin(a);
         Vector3f end = new Vector3f(w.x * c + w.z * s, w.y, -w.x * s + w.z * c);
         float d = tap.distance(end);
         at = hang(tap, end, n, Math.max(d * 1.002F, d + (15 - d) * 0.5F), 0.12F);
         LINES.put(prop, at);
      }
      show(p, "slug", how == 0 && at != null);
      float fall = ramp(since, 0, 12);
      for (int i = 0; i < n; i++) {
         show(p, "m" + i, how == 0);
         show(p, "e" + i, how != 0);
         if (at == null || how == 2 && i > 4) {
            show(p, "l" + i, false);
            continue;
         }
         Vector3f a = at[i], b = at[i + 1];
         if (how != 0) {
            // it falls to the ground where it was
            a = new Vector3f(a.x, i == 0 ? a.y : Mth.lerp(fall, a.y, 0.12F), a.z);
            b = new Vector3f(b.x, Mth.lerp(fall, b.y, 0.12F), b.z);
         }
         lay(p, "l" + i, a, b, 1);
      }
      if (how == 0 && at != null) {
         float along = (1 - Mth.frac(age * 0.3F / 14)) * (n - 1);
         int k = Math.min(n - 1, (int)along);
         lay(p, "slug", at[k].lerp(at[k + 1], along - k, new Vector3f()), at[k], 0);
      }
   }

   // ---------------------------------------------------------------- its air

   private static float warm, dark;
   private static long aired;

   /** Eases between the arena's cool day, the brood room's warmth, and what is left when the sky has broken. */
   private static void air() {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null) {
         return;
      }
      long now = mc.level.getGameTime();
      if (now == aired) {
         return;
      }
      float by = Math.clamp(now - aired, 0L, 40L) * 0.04F;
      aired = now;
      Vec3 eye = mc.gameRenderer.getMainCamera().getPosition();
      boolean brood = eye.z - hallZ < -56.5 && Math.abs(eye.x - hallX) < 57;
      warm = Mth.approach(warm, brood ? 1 : 0, by);
      dark = Mth.approach(dark, broke != Long.MIN_VALUE && now >= broke + 12 && lies() ? 1 : 0, by * 0.5F);
   }

   private static long liesAt;
   private static boolean lies;

   /** The broken pieces are still on this floor: another fight begins under a whole sky. */
   private static boolean lies() {
      Minecraft mc = Minecraft.getInstance();
      long now = mc.level.getGameTime();
      if (now - liesAt > 20 || now < liesAt) {
         liesAt = now;
         lies = false;
         for (Entity e : mc.level.entitiesForRendering()) {
            if (e instanceof FloorProp prop && prop.shape().equals("f15/slabs")) {
               lies = true;
               break;
            }
         }
      }
      return lies;
   }

   @Override
   int fog() {
      air();
      float r = Mth.lerp(warm, Mth.lerp(dark, 0.10F, 0.07F), 0.11F), g = Mth.lerp(warm, Mth.lerp(dark, 0.12F, 0.06F), 0.08F), b = Mth.lerp(warm, Mth.lerp(dark, 0.15F, 0.10F), 0.06F);
      return (int)(r * 255) << 16 | (int)(g * 255) << 8 | (int)(b * 255);
   }

   @Override
   float fogNear() {
      return Mth.lerp(warm, 60.0F, 34.0F);
   }

   @Override
   float fogFar() {
      return Mth.lerp(warm, 200.0F, 150.0F);
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float k = 1 - 0.12F * dark;
      colours.set((0.25F + Mth.lerp(warm, 0.80F, 1.0F) * lit) * k, (0.27F + Mth.lerp(warm, 0.84F, 0.80F) * lit) * k, 0.33F + Mth.lerp(warm, 0.84F, 0.56F) * lit);
   }
}
