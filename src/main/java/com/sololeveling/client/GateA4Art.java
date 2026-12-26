package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateA4Air;
import com.sololeveling.GateA4Pieces;
import com.sololeveling.GateRoll;
import com.sololeveling.HallMath;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * How gate a4 looks alive. Nothing one stands on ever moves; everything else goes up: cloud, wreckage, paper, the air
 * itself. How fast it all goes is one number that is added up here, frame by frame, so that at the end it can slow down
 * and stand.
 */
final class GateA4Art extends FloorArt {
   private static final int CLOUDS = 16, SMALL = 110, AIR = 46, STOREYS = 9, DROPS = 12, WRECKS = 10;
   private static final double[][] LEAN = {{7, 57}, {9, 195}, {12, 309}, {10, 115}, {14, 34}, {24, 229}, {20, 126}, {12, 57}, {9, 286}};
   /** Where the storeys lie in the end: x, z, how deep, how they lean, which way. The last is the roof. */
   private static final float[][] RUIN = {{-96, -58, -3, 12, 40}, {30, -112, -4, 16, 200}, {104, 6, -3, 21, 300}, {-118, 44, -4, 14, 80}, {74, 96, -4, 26, 10}, {-70, -124, -5, 30, 150}, {128, -78, -4, 18, 250}, {-46, 118, -5, 24, 330}, {40, 134, -4, 12, 120}, {92, -72, -5, 74, 60}};
   private static final float[][] HOME = {{6, 44, -60}, {-4, 74, -66}, {8, 101, -72}, {-108, 18, -58}, {112, 34, -44}, {-84, 66, -118}, {86, 84, -124}, {-44, -72, -34}, {58, -64, -76}, {2, 124, -78}};

   /** How far everything has risen past, in ticks of the usual speed. */
   private float rise = 400;
   private float before = -1, left = 1;

   private static float hash(int a, int b) {
      return (float)HallMath.hash(a, b, 77);
   }

   private static float wrap(float x, float size) {
      return x - size * Mth.floor(x / size);
   }

   private static boolean red() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.red();
   }

   private static boolean dark() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.DARKNESS;
   }

   private static boolean timed() {
      GateRoll.Roll roll = roll();
      return roll != null && roll.twist() == GateRoll.Twist.TIME_LIMIT;
   }

   private static float time() {
      Minecraft mc = Minecraft.getInstance();
      return mc.level == null ? 0 : mc.level.getGameTime() % 1000000L + mc.getTimer().getGameTimeDeltaPartialTick(false);
   }

   private static float gameTime() {
      Minecraft mc = Minecraft.getInstance();
      // the server reckons the banks of cloud with the same clock
      return mc.level == null ? 0 : (float)(mc.level.getGameTime() % 1100L) + mc.getTimer().getGameTimeDeltaPartialTick(false);
   }

   private static float veil() {
      return shown != null ? 0 : GateA4Air.veil(mood(), moodSince(), gameTime());
   }

   private static int weather() {
      return GateA4Air.weather(mood(), moodSince());
   }

   /** Lightning in the storm: two flashes, some while apart. */
   private static float flash() {
      if (weather() != GateA4Air.STORM) {
         return 0;
      }
      float t = time();
      int slot = Mth.floor(t / 190);
      float at = t - slot * 190 - 150 * hash(slot, 12);
      return at < 0 ? 0 : at < 3 ? 1 - at / 4 : at > 6 && at < 14 ? .8F * (1 - (at - 6) / 8) : 0;
   }

   // ---------------------------------------------------------------- the fall

   private void hall(FloorProp prop, DeepArt.Pose p, PoseStack stack, float age, int state) {
      int mood = mood();
      float since = moodSince(), rush = GateA4Air.rush(mood, since), dt = this.before < 0 ? 0 : Math.clamp(age - this.before, 0, 5);
      if (age < this.before) {
         this.left = 1;
      }
      this.before = age;
      this.rise += rush * dt;
      this.left += (state / 255F - this.left) * Math.min(1, dt * .03F);
      Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
      float ex = (float)(eye.x - prop.getX()), ey = (float)(eye.y - prop.getY()), ez = (float)(eye.z - prop.getZ());
      Level level = prop.level();
      GateRoll.Roll roll = roll();
      this.fall(p, (x, z) -> open(prop, level, x, z), age, mood, since, rush, ex, ey, ez, roll != null && roll.arrangement() == 1, timed());
      if (GateA4Air.weather(mood, since) != GateA4Air.DOWN && !DeepBake.shadowPass()) {
         this.wrecks(stack);
      }
   }

   /** Where nothing at all is built: only there may anything rise. */
   interface Open {
      boolean at(float x, float z);
   }

   /** For pictures drawn without a game: so far has it fallen, so much land is left (1 all, 0 none). */
   GateA4Art at(float rise, float left) {
      this.rise = rise;
      this.left = left;
      return this;
   }

   void fall(DeepArt.Pose p, Open open, float age, int mood, float since, float rush, float ex, float ey, float ez, boolean second, boolean timed) {
      int weather = GateA4Air.weather(mood, since);
      boolean down = weather == GateA4Air.DOWN;
      this.storeys(p, age, down);
      this.clouds(p, down, weather);
      this.small(p, open, ex, ey, ez, down, age);
      this.air(p, open, ex, ey, ez, rush, down);
      this.cloth(p, age, rush, down, second, mood, since);
      // the land under the clouds, and the land one stands on
      if ((weather == GateA4Air.LAND || timed) && !down) {
         p.move("land", 0, -GateA4Air.depth(this.left), 0).turn("land", 0, 24, 0);
      } else {
         p.hide("land");
      }
      if (!down) {
         p.hide("hills");
      }
      for (int i = 0; i < 14; i++) {
         float t = since - 70 - i * 13;
         if (mood != GateA4Air.DOWN || t < 0 || t > 190) {
            p.hide("down" + i);
            continue;
         }
         float a = i * 2.4F, r = 3 + i % 5 * 1.7F, y = 9 - t * .075F, x = Mth.cos(a) * r + 1.2F * sin(t * .07F + i), z = Mth.sin(a) * r + .8F * sin(t * .05F + i * 2);
         p.move("down" + i, x, Math.max(.04F, y), z);
         if (y > .05F) {
            p.turn("down" + i, 26 * sin(t * .09F + i), t * 1.4F, 24 * sin(t * .07F + i));
         }
      }
   }

   private void storeys(DeepArt.Pose p, float age, boolean down) {
      for (int i = 0; i <= STOREYS; i++) {
         String bone = i == STOREYS ? "roof" : "st" + i;
         if (down) {
            float[] r = RUIN[i];
            p.move(bone, r[0] - HOME[i][0], ground(r[0], r[1]) + r[2] - HOME[i][1], r[1] - HOME[i][2]).turn(bone, r[3], r[4], 0);
         } else {
            float slow = age * .0045F + i * 1.7F, lean = i == STOREYS ? 9 : (float)LEAN[i][0], to = i == STOREYS ? 240 : (float)LEAN[i][1];
            p.turn(bone, lean + 1.4F * sin(slow * 1.3F), to + (i < 3 || i == STOREYS ? 3 * sin(slow) : age * (i % 2 == 0 ? .012F : -.016F)), 0).move(bone, 0, 1.6F * sin(slow * .8F), 0);
         }
      }
   }

   /** As GateA4Shapes.hill. */
   private static float ground(float x, float z) {
      double r = Math.hypot(x, z), a = Math.atan2(z, x), out = Math.clamp((r - 74) / 190, 0, 1);
      return (float)(1.2 + out * (9 + 11 * Math.sin(a * 3 + 1) + 8 * Math.sin(a * 5 + r * .02)) + 26 * out * out);
   }

   private void clouds(DeepArt.Pose p, boolean down, int weather) {
      for (int i = 0; i < CLOUDS; i++) {
         String bone = "cl" + i;
         float a = (i + .7F * hash(i, 1)) * Mth.TWO_PI / CLOUDS, r = 138 + 92 * hash(i, 2), speed = 1.9F - .8F * (r - 138) / 92, s = wrap(hash(i, 3) + this.rise * speed / 420, 1), size = ramp(s, 0, .1F) * (1 - ramp(s, .88F, 1));
         if (down || size < .01F || weather == GateA4Air.LAND && i % 3 != 0) {
            p.hide(bone);
            continue;
         }
         p.move(bone, Mth.cos(a) * r, -190 + 420 * s, Mth.sin(a) * r).turn(bone, 0, i * 70, 0).size(bone, size, size, size);
      }
   }

   /** Whether nothing at all is built in this column: only there may anything rise. */
   private static boolean open(FloorProp prop, Level level, float x, float z) {
      int bx = Mth.floor(prop.getX() + x), bz = Mth.floor(prop.getZ() + z);
      return level.getHeight(Heightmap.Types.WORLD_SURFACE, bx, bz) <= level.getMinBuildHeight() + 1;
   }

   private void small(DeepArt.Pose p, Open open, float ex, float ey, float ez, boolean down, float age) {
      float box = 58, high = 58;
      for (int i = 0; i < SMALL; i++) {
         String bone = "sm" + i;
         if (down) {
            p.hide(bone);
            continue;
         }
         // a box of air that goes with whoever looks; each thing keeps its column
         float speed = .4F + .7F * hash(i, 4), x = ex + wrap(hash(i, 5) * box - ex, box) - box / 2, z = ez + wrap(hash(i, 6) * box - ez, box) - box / 2, y = ey + wrap(hash(i, 7) * high + this.rise * speed - ey, high) - high / 2;
         x += 1.3F * sin(this.rise * .013F + i);
         z += 1.3F * sin(this.rise * .011F + i * 2);
         float dx = Math.abs(x - ex), dz = Math.abs(z - ez), size = (1 - ramp(Math.max(dx, dz), box / 2 - 9, box / 2)) * (1 - ramp(Math.abs(y - ey), high / 2 - 8, high / 2));
         if (size < .02F || dx * dx + dz * dz < 4 || !open.at(x, z)) {
            p.hide(bone);
            continue;
         }
         float spin = this.rise * (.8F + 2.2F * hash(i, 8));
         p.move(bone, x, y, z).turn(bone, 34 * sin(spin * .03F + i), spin * (i % 2 == 0 ? 1 : -1), 40 * sin(spin * .021F + i * 2)).size(bone, size, size, size);
      }
   }

   private void air(DeepArt.Pose p, Open open, float ex, float ey, float ez, float rush, boolean down) {
      float box = 46, high = 44;
      for (int i = 0; i < AIR; i++) {
         String bone = "air" + i;
         float x = ex + wrap(hash(i, 15) * box - ex, box) - box / 2, z = ez + wrap(hash(i, 16) * box - ez, box) - box / 2, y = ey + wrap(hash(i, 17) * high + this.rise * (2.1F + .6F * hash(i, 18)) - ey, high) - high / 2;
         float dx = x - ex, dz = z - ez, d = Mth.sqrt(dx * dx + dz * dz);
         if (down || rush < .08F || d < 3.5F || !open.at(x, z)) {
            p.hide(bone);
            continue;
         }
         float thin = Math.clamp(d / 14, .5F, 1.4F) * (1 - ramp(Math.abs(y - ey), 14, 22)) * (1 - ramp(d, 19, 25));
         p.move(bone, x, y, z).size(bone, thin, Math.min(1.4F, rush), thin);
      }
   }

   /** Where a wreck is when so much has fallen past: x, y, z, how large. */
   static float[] wreck(int i, float rise) {
      float a = (i + .6F * hash(i, 21)) * Mth.TWO_PI / WRECKS, r = 90 + 40 * hash(i, 22), s = wrap(hash(i, 23) + rise * (.35F + .35F * hash(i, 24)) / 230, 1);
      return new float[]{Mth.cos(a) * r, -95 + 230 * s, Mth.sin(a) * r, ramp(s, 0, .07F) * (1 - ramp(s, .92F, 1))};
   }

   private void wrecks(PoseStack stack) {
      int sky = LightTexture.pack(0, 15);
      for (int i = 0; i < WRECKS; i++) {
         float[] w = wreck(i, this.rise);
         if (w[3] < .02F) {
            continue;
         }
         stack.pushPose();
         stack.translate(w[0], w[1], w[2]);
         stack.mulPose(Axis.YP.rotationDegrees(this.rise * (i % 2 == 0 ? .23F : -.19F) + i * 50));
         stack.mulPose(Axis.XP.rotationDegrees(18 + 14 * sin(this.rise * .006F + i)));
         float big = w[3] * (1 + .5F * hash(i, 25));
         stack.scale(big, big, big);
         GateA4Blocks.draw(GateA4Pieces.WRECK + i, stack, sky);
         stack.popPose();
      }
   }

   private void cloth(DeepArt.Pose p, float age, float rush, boolean down, boolean second, int mood, float since) {
      String on = second ? "b" : "a", off = second ? "a" : "b";
      for (String bone : new String[]{"bell", "rope", "jet", "falls", "tip"}) {
         p.hide(off + bone);
      }
      // held up by the wind; without it, it hangs as cloth does
      float up = Math.min(1, rush), hang = 180 * (1 - up);
      for (int n = 0; n < 18; n++) {
         p.hide(off + "cu" + n);
         float w = age * .3F + n * 1.7F;
         if (down) {
            // the curtain is tied at its sill, so it lies over it
            p.size(on + "cu" + n, 1, .34F, 1).hide(on + "cv" + n);
         } else {
            p.turn(on + "cu" + n, 5 * up * sin(w), 0, 5 * up * sin(w * .7F + 1)).turn(on + "cv" + n, 13 * up * sin(w - 1.3F), 7 * sin(w * .6F), 9 * up * sin(w * .8F));
         }
      }
      for (int k = 0; k < 5; k++) {
         for (int j = 0; j < 3; j++) {
            String bone = "fl" + k + "" + j;
            p.hide(off + bone);
            float w = age * .33F + k * 2.1F - j * 1.1F;
            p.turn(on + bone, (j == 0 ? hang : 0) + (5 + j * 8) * up * sin(w), 0, (3 + j * 5) * up * sin(w * .8F));
         }
      }
      p.turn(on + "bell", 2.4F * sin(age * .021F) + (mood == GateA4Air.DOWN && since > GateA4Air.BUMP ? 22 * sin((since - GateA4Air.BUMP) * .2F) * (float)Math.exp(-(since - GateA4Air.BUMP) * .02F) : 0), 0, 1.7F * sin(age * .017F));
      p.turn(on + "rope", hang + 3 * up * sin(age * .2F), 0, 4 * up * sin(age * .17F));
      p.turn(on + "vane", 0, age * 9 * up, 0);
      for (int i = 0; i < DROPS; i++) {
         p.hide(off + "dr" + i);
         float s = wrap(hash(i, 31) + this.rise * .011F, 1), y = 34 * s * s + 3 * s;
         if (down) {
            p.hide(on + "dr" + i);
         } else {
            p.move(on + "dr" + i, (.2F + 1.3F * s) * sin(i * 2.4F), y, (.2F + 1.3F * s) * Mth.cos(i * 2.4F));
         }
      }
      if (down) {
         p.hide(on + "jet").size(on + "falls", 1, 1 + .06F * sin(age * .7F), 1);
      } else {
         p.hide(on + "falls").size(on + "jet", 1 + .14F * sin(age * .8F), .25F + .75F * up, 1 + .14F * sin(age * .8F + 1)).turn(on + "jet", 0, age * 7, 0);
      }
   }

   // ---------------------------------------------------------------- things

   private static int light(FloorProp prop) {
      int over = LevelRenderer.getLightColor(prop.level(), BlockPos.containing(prop.getX(), prop.getY() + 1.2, prop.getZ()));
      return LightTexture.pack(LightTexture.block(over), 15);
   }

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      switch (shape) {
         case "hall" -> this.hall(prop, p, stack, age, state);
         case "piece" -> {
            p.hide("dot");
            piece(prop, stack, age, state / 100, state % 100, since);
         }
         case "lines" -> lines(p, state / 100, state % 100, age, since);
         case "bob" -> {
            float t = Math.min(1, since / 22);
            p.move("bob", 0, .8F + 44 * (1 - t * t) + (since > 30 ? (since - 30) * (since - 30) * .16F : 0), 0);
         }
         case "safe" -> p.size("posts", 1, ramp(since, 0, 10) * (.82F + .18F * sin(age * .35F)), 1).turn("posts", 0, age * 1.2F, 0);
         case "anchor" -> {
            p.turn("under", 0, age * 1.5F, 0);
            for (int k = 0; k < 6; k++) {
               if (state < 12 + k * 15) {
                  p.hide("crack" + k);
               }
            }
         }
         case "drawing" -> {
            if (state == 1) {
               float roll = ramp(since, 0, 10), t = Math.max(0, since - 8);
               p.move("stone", .62F * roll, -.02F * roll, .2F * roll).turn("stone", 0, 0, -200 * roll);
               p.move("sheet", .9F * sin(t * .05F), .012F * t * t, .9F * sin(t * .04F + 1) - .75F).turn("sheet", 34 * sin(t * .06F), t * 3, 28 * sin(t * .05F));
            } else {
               // its corners want to go
               p.turn("sheet", 1.6F * sin(age * .7F), 0, 1.2F * sin(age * .9F));
            }
         }
         case "model" -> p.size("model", ramp(since, 0, 12), ramp(since, 0, 20), ramp(since, 0, 12));
         default -> {
         }
      }
   }

   /** The real blocks of a piece under way: see GateA4Works for what each number means. */
   private static void piece(FloorProp prop, PoseStack stack, float age, int does, int piece, float t) {
      float ox = 0, oz = 0;
      if (piece < GateA4Pieces.FLIGHT) {
         double[] mid = GateA4Pieces.middle(piece % 6, 20);
         ox = (float)mid[0];
         oz = (float)mid[1];
      } else if (piece < GateA4Pieces.COLUMN) {
         oz = -45 + 7 * (piece - GateA4Pieces.FLIGHT);
      }
      float l = Math.max(1, Mth.sqrt(ox * ox + oz * oz)), way = piece % 2 == 0 ? 1 : -1, out = 0, high = 0, tilt = 0, size = 1, turn = 0;
      switch (does) {
         case 1 -> {
            float s = Math.max(0, t - 6);
            out = .016F * s * s;
            high = -.5F * ramp(t, 0, 7) + way * .021F * s * s;
            tilt = 4 * ramp(t, 0, 8) + s * .5F;
            turn = s * .22F * way;
            size = 1 - ramp(t, 52, 68);
            if (piece == GateA4Pieces.COLUMN) {
               out = 0;
               high = .03F * s * s;
               tilt = s * .3F;
            }
         }
         case 2 -> {
            float s = Math.max(0, 1 - t / 46);
            // a small rebound as it locks
            float back = t > 46 ? .22F * sin((t - 46) * .9F) * (float)Math.exp(-(t - 46) * .3F) : 0;
            out = 64 * s * s;
            high = way * 30 * s * s - back;
            tilt = 24 * s;
            turn = 16 * s * way;
            size = ramp(t, 0, 8);
         }
         case 3 -> {
            float s = Math.min(1, t / 28);
            high = 74 * (1 - s * s);
            turn = 40 * (1 - s);
         }
         case 4 -> {
            float s = Math.max(0, 1 - t / GateA4Air.WALL_COMES);
            stack.translate(0, 9 * s * s + (t > GateA4Air.WALL_GOES ? .03F * (t - GateA4Air.WALL_GOES) * (t - GateA4Air.WALL_GOES) : 0), GateA4Air.wall(t));
            size = Math.min(ramp(t, 0, 10), 1 - ramp(t, GateA4Air.WALL_GOES + 30, GateA4Air.WALL_GOES + 48));
         }
         default -> {
         }
      }
      if (size < .01F) {
         return;
      }
      float ux = ox / l, uz = oz / l;
      stack.translate(ox + ux * out, high, oz + uz * out);
      stack.mulPose(Axis.YP.rotationDegrees(turn));
      if (tilt != 0) {
         stack.mulPose(Axis.of(new Vector3f(l > 1 ? uz : 1, 0, l > 1 ? -ux : 0)).rotationDegrees(tilt * way));
      }
      stack.scale(size, size, size);
      stack.translate(-ox, 0, -oz);
      GateA4Blocks.draw(piece, stack, light(prop));
   }

   private static void lines(DeepArt.Pose p, int does, int piece, float age, float t) {
      String keep = "";
      if (does == 2) {
         keep = "lanes";
         p.move("lanes", 0, .02F * sin(age * .3F), 0);
      } else if (piece >= GateA4Pieces.FLIGHT) {
         keep = "run";
         p.move("run", 0, .1F, -45 + 7 * (piece - GateA4Pieces.FLIGHT));
      }
      if (!keep.equals("lanes")) {
         p.hide("lanes");
      }
      if (!keep.equals("run")) {
         p.hide("run");
      }
      int kind = keep.isEmpty() ? piece / 6 : -1, turn = -60 * (piece % 6);
      for (int k = 0; k < 3; k++) {
         if (k != kind) {
            p.hide("out" + k);
         } else {
            p.turn("out" + k, 0, turn, 0);
         }
         for (int i = 0; i < 10; i++) {
            // line after line, as chalk goes
            if (k != kind || does == 1 || t < 3 + i * 5) {
               p.hide("hat" + k + "" + i);
            } else {
               p.turn("hat" + k + "" + i, 0, turn, 0);
            }
         }
      }
   }

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      GateA4Poses.pose(mob::flag, phase(), mob.getId(), shape, p, age, act, t, walk, step, dying);
   }

   // ---------------------------------------------------------------- its air

   private static final int[] CLEAR = {0xDCE8F4, 0xE6EEF6, 0xF4F2F0, 0x9CC8EA, 0x2C6CB6}, RED = {0xE8D2C4, 0xF0CDBA, 0xF6B08E, 0xC9695E, 0x6E2C48}, NIGHT = {0x26304A, 0x2C3856, 0x3A4A70, 0x1A2444, 0x0C1230},
      STORMY = {0x20283A, 0x2E3850, 0x46526A, 0x36415A, 0x1E2638}, UNDER = {0xC8BFA8, 0xDCCBA6, 0xF2D9A4, 0x9A96A0, 0x7E7C88}, RISEN = {0x7FA06A, 0xA8C08E, 0xFFE9CE, 0xBFDCEC, 0x7FB4E0};

   private static int[] dome() {
      return switch (weather()) {
         case GateA4Air.STORM -> STORMY;
         case GateA4Air.LAND -> UNDER;
         case GateA4Air.DOWN -> RISEN;
         default -> dark() ? NIGHT : red() ? RED : CLEAR;
      };
   }

   private static int white() {
      return switch (weather()) {
         case GateA4Air.STORM -> 0x6E7A92;
         case GateA4Air.LAND -> mood() == GateA4Air.DOWN ? 0xF1EFEA : 0xD9D2C8;
         case GateA4Air.DOWN -> 0xF4F0E8;
         default -> dark() ? 0x46546F : red() ? 0xF3D9CC : 0xEEF3F8;
      };
   }

   @Override
   void sky(GateSky sky) {
      float veil = Math.min(1, veil() * 1.05F), flash = flash();
      int weather = weather(), white = white();
      int[] colours = dome().clone();
      for (int i = 0; i < colours.length; i++) {
         colours[i] = GateSky.mix(GateSky.mix(colours[i], 0xE8EEFF, flash * .55F), white, veil);
      }
      sky.dome(colours);
      if (veil > .97F) {
         return;
      }
      int see = (int)(255 * (1 - veil));
      if (weather == GateA4Air.DOWN) {
         sky.disc(104, 9, 2.2, see << 24 | 0xFFF6DC, 15, see * 2 / 3 << 24 | 0xFFE2AE);
         sky.bank(-1, 4.5, 2.4, see / 2 << 24 | 0xFFF4E4, .1, 5);
         return;
      }
      if (weather == GateA4Air.LAND) {
         // a lid of cloud, and under its rim a strip of gold
         sky.disc(125, 3, 1.8, see << 24 | 0xFFF0C4, 22, see * 3 / 4 << 24 | 0xFFD68A);
         sky.bank(7, 15, 4, see * 2 / 3 << 24 | 0x928E98, .3, 3);
         sky.bank(13, 34, 7, see * 2 / 3 << 24 | 0x86838E, -.2, 9);
         return;
      }
      if (weather != GateA4Air.STORM && !dark()) {
         sky.disc(125, 34, 2.4, see << 24 | (red() ? 0xFFE0C4 : 0xFFFDF4), 16, see / 2 << 24 | (red() ? 0xFFB48A : 0xFFF8E4));
      }
      // far cloud that climbs out of the depth and is gone overhead
      for (int i = 0; i < 5; i++) {
         float s = wrap(i / 5F + this.rise * .00055F, 1), h = -62 + 130 * s, a = Mth.sin(s * Mth.PI);
         int colour = weather == GateA4Air.STORM ? i % 2 == 0 ? 0x556078 : 0x2A3246 : dark() ? 0x3E4C70 : red() ? 0xFFD8C6 : 0xFFFFFF;
         sky.bank(h, h + 3 + 4 * hash(i, 41), 5, (int)(see * .42F * a) << 24 | colour, .25 * (i % 2 == 0 ? 1 : -1), i * 7);
      }
      if (dark()) {
         sky.roll(this.rise * .12F);
         sky.stars(420, see << 24 | 0xDCE6FF, .34);
      }
   }

   @Override
   int fog() {
      int horizon = GateSky.mix(dome()[2], dome()[1], .4);
      return GateSky.mix(GateSky.mix(horizon, 0xE8EEFF, flash() * .4F), white(), veil()) & 0xFFFFFF;
   }

   private static float far() {
      return switch (weather()) {
         case GateA4Air.STORM -> 230;
         case GateA4Air.LAND -> 720;
         case GateA4Air.DOWN -> 460;
         default -> 380;
      };
   }

   @Override
   float fogNear() {
      float veil = veil();
      return (weather() == GateA4Air.STORM ? 24 : 80) * (1 - veil) * (1 - veil);
   }

   @Override
   float fogFar() {
      float veil = veil(), shut = GateA4Air.sight(mood(), moodSince());
      return (float)(Math.pow(far(), 1 - veil) * Math.pow(shut, veil));
   }

   @Override
   void light(float lit, float sky, Vector3f c) {
      switch (weather()) {
         case GateA4Air.STORM -> c.set(.55F + .42F * lit, .60F + .30F * lit, .70F + .12F * lit).add(flash() * .4F, flash() * .4F, flash() * .36F);
         case GateA4Air.LAND -> c.set(.82F + .18F * lit, .75F + .18F * lit, .70F + .10F * lit);
         case GateA4Air.DOWN -> c.set(.98F, .92F + .06F * lit, .84F + .06F * lit);
         default -> {
            if (red()) {
               c.set(.94F + .06F * lit, .80F + .12F * lit, .76F + .10F * lit);
            } else {
               c.set(.90F + .10F * lit, .92F + .05F * lit, .96F - .06F * lit);
            }
         }
      }
      if (dark()) {
         float dim = weather() == GateA4Air.DOWN ? 1 : .55F + .45F * lit;
         c.mul(dim);
      }
   }
}
