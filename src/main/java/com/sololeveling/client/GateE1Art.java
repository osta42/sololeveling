package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateE1;
import com.sololeveling.GateE1Deckhand;
import com.sololeveling.GateE1Light;
import com.sololeveling.GateE1Rower;
import com.sololeveling.GateE1Wick;
import com.sololeveling.GateLord;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector3f;

/** How The Last Lamp moves and is lit (docs/gates/e1-last-lamp.md): the crew, Wick, the lens, the ships; the night, and the morning after. {@link GateE1Glow} draws the light. */
final class GateE1Art extends FloorArt {
   private static final int NIGHT_AIR = 0xFF4A6076, DAY_AIR = 0xFFE8C8A4;
   private final GateE1Glow glow = new GateE1Glow();

   GateE1Art() {
      NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.class, event -> {
         if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            this.glow.draw(event.getCamera().getPosition());
         }
      });
   }

   // ---------------------------------------------------------------- creatures

   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      double x = Mth.lerp(partial, mob.xo, mob.getX()), y = Mth.lerp(partial, mob.yo, mob.getY()), z = Mth.lerp(partial, mob.zo, mob.getZ());
      float yaw = Mth.rotLerp(partial, mob.yBodyRotO, mob.yBodyRot);
      boolean told = dying == 0.0F && !DeepBake.shadowPass();
      if (shape.startsWith("deckhand")) {
         if (told && act == GateE1Deckhand.HAND && t < GateE1Deckhand.SLAPS) {
            this.glow.sector(x, y, z, -yaw, 50, 3.1, t / GateE1Deckhand.SLAPS);
         } else if (told && act == GateE1Deckhand.LINE && t < GateE1Deckhand.THROWN) {
            this.glow.lane(x, y, z, yaw, 0.6, GateE1Deckhand.LONG, GateE1Deckhand.WIDE, t / GateE1Deckhand.THROWN);
         }
         this.deckhand(mob, p, age, act, t, walk, step, dying);
      } else if (shape.startsWith("rower")) {
         if (told && act == GateE1Rower.OAR && t < GateE1Rower.STROKE) {
            this.glow.sector(x, y, z, -yaw, 75, 3.6, t / GateE1Rower.STROKE);
         }
         this.rower(mob, p, age, act, t, dying);
      } else {
         boolean one = (act == GateE1Wick.POLE || act == GateE1Wick.TWICE) && t < GateE1Wick.BLOW, two = act == GateE1Wick.TWICE && t > GateE1Wick.BLOW + 2 && t < GateE1Wick.BACK;
         if (told && (one || two)) {
            this.glow.sector(x, y, z, -yaw, 75, 5.0, one ? t / GateE1Wick.BLOW : (t - GateE1Wick.BLOW) / (GateE1Wick.BACK - GateE1Wick.BLOW));
         }
         this.wick(p, age, act, t, walk, mob.form() >= 2 && (act != GateLord.TURN || t > 26), dying);
      }
   }

   /** The lane of a Rower is told by the great lamp's shape: it knows where the middle is. */
   private void lanes(FloorProp lamp, float partial) {
      for (GateE1Rower rower : lamp.level().getEntitiesOfClass(GateE1Rower.class, lamp.getBoundingBox().inflate(40.0))) {
         float t = rower.acting(partial);
         if (rower.act() == GateE1Rower.RAM && t >= 5 && t < GateE1Rower.WARNS + 1 && rower.isAlive()) {
            double long_ = GateE1Light.lane(rower.getX() - lamp.getX(), rower.getZ() - lamp.getZ(), rower.getYRot());
            this.glow.lane(rower.getX(), lamp.getY() - 10.0, rower.getZ(), rower.getYRot(), 2.0, long_ + 2.6, GateE1Light.LANE, t / GateE1Rower.WARNS);
         }
      }
   }

   private void deckhand(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * 34.0F * walk, breath = sin(age * 0.09F + mob.getId()) * 2.0F;
      boolean flies = act == GateE1Deckhand.LINE && t < GateE1Deckhand.THROWN + 22;
      if (!flies) {
         p.hide("line").hide("hook");
      }
      p.turn("tailF", -swing * 0.3F * walk, 0, 0).turn("tailB", 12.0F * walk + breath, 0, 0);
      if (dying > 0.0F) {
         // comes apart from the feet up; the hat falls last
         float sink = ramp(dying, 0.0F, 0.9F);
         p.size("body", 1 + 0.4F * sink, 1.0F - 0.9F * sink, 1 + 0.4F * sink).move("body", 0, -0.85F * sink, 0).size("legL", 1, 1 - 0.95F * ramp(dying, 0, 0.5F), 1).size("legR", 1, 1 - 0.95F * ramp(dying, 0, 0.5F), 1)
            .turn("armL", -70 * sink, 0, -60 * sink).turn("armR", -70 * sink, 0, 60 * sink).turn("head", 30 * sink, 60 * sink, 0).size("head", 1, 1 + 4 * sink, 1);
         return;
      }
      if (act == FloorMob.SLEEP || act == FloorMob.WAKE) {
         float up = act == FloorMob.SLEEP ? 0.0F : ramp(t, 0, 16), over = act == FloorMob.SLEEP ? 0.0F : ramp(t, 12, 24), slow = sin(age * 0.05F + mob.getId() * 1.7F);
         p.move("root", 0, 0.45F * (1 - up) + 0.05F * slow, 0.85F * (1 - over)).turn("body", 14 * hold(over, 0, 0.4F, 0.6F, 1.0F) * 2.2F, 0, 0);
         for (String side : new String[]{"L", "R"}) {
            float q = side.equals("L") ? -1 : 1, more = 4 * sin(age * 0.05F + q);
            p.turn("arm" + side, -138 + 90 * up + 30 * over, 0, q * -8).turn("fore" + side, -14 - 40 * up + 40 * over, 0, 0).turn("leg" + side, 10 * q * (1 - over) + more - 50 * hold(over, 0, 0.35F, 0.6F, 1) * (q > 0 ? 1.4F : 0.7F), 0, 0);
         }
         p.turn("head", -24 * (1 - up), 10 * slow, 0);
         return;
      }
      p.turn("legL", swing, 0, 0).turn("legR", -swing, 0, 0).turn("body", 9 + breath * 0.5F + 6 * walk, 0, 0).turn("head", -7 - breath, sin(age * 0.04F + mob.getId()) * 9, 0);
      p.turn("armL", -swing * 0.7F - 14, 0, -5 - breath).turn("armR", swing * 0.7F - 14, 0, 5 + breath).turn("foreL", -22, 0, 0).turn("foreR", -22, 0, 0);
      switch (act) {
         case GateE1Deckhand.HAND -> {
            float back = hold(t, 0, 10, 12.5F, 15), hit = hold(t, 12, 15, 19, 28);
            p.turn("body", -8 * back + 16 * hit, -48 * back + 46 * hit, 0).turn("armR", 66 * back - 96 * hit, 0, 34 * back).turn("foreR", -46 * back + 18 * hit, 0, 0).turn("armL", -40 * back + 20 * hit, 0, 0).turn("head", 0, 40 * back - 36 * hit, 0);
         }
         case GateE1Deckhand.LINE -> {
            float up = hold(t, 0, 7, 16, 19), out = hold(t, 17, 20, 34, 42), pull = hold(t, 19, 26, 36, 42);
            p.turn("armR", -172 * up - 72 * out + 50 * pull, 0, 0).turn("foreR", 10 * up + 20 * out - 60 * pull, 0, 0).turn("body", -10 * up + 18 * out - 34 * pull, -14 * up + 10 * out, 0).turn("armL", -52 * pull, 0, 0);
            if (t < GateE1Deckhand.THROWN) {
               // whirled overhead
               p.move("line", 0, 1.35F, -0.3F).turn("line", 6, -t * 44, 0).move("hook", Mth.sin(-t * 44 * Mth.DEG_TO_RAD) * 1.0F, 1.25F, -0.3F + Mth.cos(-t * 44 * Mth.DEG_TO_RAD) * 1.0F).turn("hook", 0, -t * 44, 0);
            } else {
               float far = (float)GateE1Deckhand.LONG * 0.95F * hold(t, 17.5F, 20.5F, 22, 40) + 0.2F;
               p.size("line", 1, 1, far).turn("line", 3, 0, 0).move("hook", 0, -0.05F * far, far).move("line", 0, 0.1F, 0);
            }
         }
         case GateE1Deckhand.FLINCH, FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 14);
            p.turn("body", -24 * f, 16 * f, 0).turn("armL", -96 * f, 0, 26 * f).turn("armR", -112 * f, 0, -30 * f).turn("foreL", -50 * f, 0, 0).turn("foreR", -44 * f, 0, 0).turn("head", 18 * f, 24 * f, 0);
         }
         default -> {
         }
      }
   }

   private void rower(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float dying) {
      float id = mob.getId() * 1.3F, bob = sin(age * 0.07F + id), pull = sin(age * 0.17F + id);
      p.turn("lamp", 0, 0, 6 * bob);
      if (dying > 0.0F) {
         float d = ramp(dying, 0, 1);
         p.turn("boat", 14 * d, 0, 58 * d).move("boat", 0, -0.7F * d, 0).size("boat", 1 - 0.4F * d, 1 - 0.75F * d, 1 - 0.25F * d).size("man", 1, 1 - 0.8F * d, 1).turn("oarL", 0, 30 * d, 40 * d).turn("oarR", 0, 40 * d, -30 * d);
         return;
      }
      boolean aground = act == GateE1Rower.AGROUND || act == GateE1Rower.OAR || act == FloorMob.REEL;
      if (!aground) {
         // rows with his back to the bow, as one does: here he looks ahead, he has no need to see where he was
         float rams = act == GateE1Rower.RAM ? ramp(t, 0, 20) : 0.0F, goes = act == GateE1Rower.RAM ? ramp(t, 25, 29) : 0.0F, asleep = act == FloorMob.SLEEP ? 1.0F : 0.0F;
         p.turn("boat", 3 * bob - 15 * rams * (1 - goes) + 5 * goes, 0, 4 * sin(age * 0.05F + id)).move("boat", 0, 0.07F * bob + 0.1F * rams, -0.7F * rams * (1 - goes));
         float s = 1 - asleep * 0.7F, power = act == GateE1Rower.RAM ? 1.4F : 1.0F;
         p.turn("man", 13 * pull * s * power, 0, 0).turn("head", -10 * pull * s, 0, 0).turn("armL", -16 * pull * s, 0, 0).turn("armR", -16 * pull * s, 0, 0);
         for (int q = -1; q <= 1; q += 2) {
            p.turn(q < 0 ? "oarL" : "oarR", 0, q * 26 * pull * s * power, q * (6 * sin(age * 0.17F + id + 1.6F) * s + 26 * rams * (1 - goes)));
         }
         return;
      }
      float lies = act == GateE1Rower.AGROUND ? ramp(t, 0, 5) : 1.0F, shake = act == GateE1Rower.AGROUND ? hold(t, 0, 1, 6, 14) * sin(t * 2.6F) * 6 : 0.0F;
      p.turn("boat", 2 + shake * 0.4F, 0, 15 * lies + shake).move("boat", 0, 0.16F * lies, 0);
      p.turn("man", 4 * sin(age * 0.21F), 10 * sin(age * 0.11F), -13 * lies).turn("head", 0, 22 * sin(age * 0.09F), 0).turn("oarL", 0, 14, 12).turn("oarR", 0, 8 * sin(age * 0.12F), 6);
      if (act == GateE1Rower.OAR) {
         float back = hold(t, 0, 10, 13, 16), hit = hold(t, 13, 17, 20, 28);
         p.turn("man", 0, -52 * back + 56 * hit, 0).turn("armR", -30 * back - 20 * hit, 0, 10 * back).turn("oarR", 0, 62 * back - 96 * hit, -26 * back - 6 * hit).move("oarR", 0, 0.6F * back + 0.25F * hit, 0).turn("oarL", 0, 10 * back, 0);
      }
   }

   private void wick(DeepArt.Pose p, float age, int act, float t, float walk, boolean white, float dying) {
      float slow = sin(age * 0.055F), flick = 1 + 0.09F * sin(age * 0.9F) + 0.06F * sin(age * 2.3F + 1);
      p.hide(white ? "flame" : "white");
      float flame = act == GateE1Wick.GLASS ? 1 + 0.75F * ramp(t, 0, 20) : act == GateE1Wick.HANG ? 1.75F - 1.1F * ramp(t, 0, 16) + 0.35F * ramp(t, 50, 70) : 1.0F;
      if (act == GateLord.TURN && !white) {
         flame *= 1 - 0.85F * ramp(t, 10, 25);
      }
      if (act == GateLord.TURN && white) {
         flame *= 1 + 0.9F * hold(t, 26, 29, 32, 46);
      }
      p.size("flame", 1, flick * flame, 1).size("white", 1, flick * flame, 1).turn("flame", -14 * walk, 0, 4 * sin(age * 0.31F)).turn("white", -14 * walk, 0, 4 * sin(age * 0.31F));
      p.size("core", 1, 1 + 0.08F * sin(age * 1.3F), 1).turn("bell", 0, 0, 7 * slow).turn("keys", 0, 0, 5 * slow + 8 * sin(age * 0.4F) * walk).turn("shears", 6 * walk, 0, 4 * slow);
      for (int i = 0; i < 4; i++) {
         p.turn("skirt" + i, 10 * walk + 2.2F * sin(age * 0.08F + i * 1.4F), 0, 2.4F * sin(age * 0.07F + i));
      }
      if (dying > 0.0F) {
         // straightens once, then goes down like a candle
         float stands = hold(dying, 0, 0.1F, 0.16F, 0.3F), melts = ramp(dying, 0.16F, 0.9F), falls = ramp(dying, 0.1F, 0.36F);
         p.turn("chest", -10 * stands + 9 * Mth.sin(melts * 3.14F), 0, 0).turn("head", -16 * stands + 12 * Mth.sin(melts * 3.14F), 0, 0).size("body", 1 + 0.45F * melts, 1 - 0.9F * melts, 1 + 0.45F * melts).size("pool", 1 + 1.1F * melts, 1 + melts, 1 + 1.1F * melts);
         p.turn("armL", 0, 0, -20 * stands).turn("armR", -20 * falls, 0, 0).turn("pole", 0, 0, 0).size("head", 1 / (1 + 0.45F * melts), 1 + 2.2F * melts, 1 / (1 + 0.45F * melts));
         p.turn("pole", 84 * falls, 0, 14 * falls).move("pole", 0.4F * falls, -1.2F * falls, 0);
         if (dying > 0.42F) {
            p.hide("pole");
         }
         float small = ramp(dying, 0.82F, 0.94F), high = (1 + 0.75F * melts) * (1 - 0.7F * small), wide = 1 - 0.35F * melts - 0.3F * small;
         p.size("flame", wide, high, wide).size("white", wide, high, wide);
         if (dying > 0.94F) {
            p.hide("flame").hide("white");
         }
         return;
      }
      p.turn("chest", 5 + 1.5F * slow + 7 * walk, 0, 0).turn("head", -3 - slow, 7 * sin(age * 0.031F), 0).turn("armL", -8 + 3 * slow, 0, 4 + 2 * slow).turn("foreL", -8, 0, 0).turn("armR", 2 * slow, 0, 0).move("root", 0, 0.03F * Math.abs(sin(age * 0.24F)) * walk, 0);
      switch (act) {
         case FloorMob.WAKE -> {
            // from his balcony, one long step down
            float look = hold(t, 0, 8, 13, 18), down = Math.clamp((t - 14) / 14.0F, 0.0F, 1.0F), lands = hold(t, 27, 30, 33, 44);
            p.move("root", 0, 6 * (1 - down * down) + 0.7F * hold(t, 12, 16, 17, 24), -3.5F * (1 - down)).turn("chest", 26 * look + 34 * lands - 8 * hold(t, 14, 18, 24, 28), 0, 0).turn("head", 14 * look - 22 * lands, 0, 0)
               .size("body", 1 + 0.12F * lands, 1 - 0.16F * lands, 1 + 0.12F * lands).turn("armL", -60 * hold(t, 14, 18, 26, 31), 0, -50 * hold(t, 14, 18, 26, 34)).size("pool", ramp(t, 27, 36) + 0.01F, 1, ramp(t, 27, 36) + 0.01F);
            for (int i = 0; i < 4; i++) {
               p.turn("skirt" + i, i == 0 || i == 3 ? -34 * hold(t, 15, 20, 26, 32) : 30 * hold(t, 15, 20, 26, 32), 0, 0);
            }
         }
         case GateE1Wick.POLE, GateE1Wick.TWICE -> {
            float back = hold(t, 0, 13, 16, 19), hit = act == GateE1Wick.POLE ? hold(t, 16, 21, 26, 38) : ramp(t, 16, 21) * (1 - ramp(t, 29, 34)), again = act == GateE1Wick.TWICE ? hold(t, 29, 34, 40, 52) : 0.0F, flat = Math.min(1, back + hit + again);
            p.turn("body", 0, 62 * back - 72 * hit + 62 * again, 0).turn("chest", 6 * flat, 24 * back - 30 * hit + 26 * again, 0).turn("head", 0, -60 * back + 60 * hit - 56 * again, 0)
               .turn("armR", -34 * flat, 0, 16 * back).turn("foreR", -10 * flat, 0, 0).turn("pole", 108 * flat, 0, 0).turn("bell", -60 * flat, 0, 26 * back - 40 * hit).turn("armL", -30 * flat, 0, -16 * flat);
         }
         case GateE1Wick.SNUFF -> {
            float up = hold(t, 0, 14, 20, 24), down = hold(t, 20.5F, 24, 58, 68), tug = down * hold(t, 30, 32, 60, 62) * sin(t * 0.8F);
            p.turn("chest", -18 * up + 30 * down - 5 * tug, 0, 0).turn("head", 24 * up - 22 * down, 0, 0).turn("armR", -108 * up - 34 * down - 6 * tug, 0, 0).turn("foreR", 10 * up, 0, 0).turn("pole", 92 * up + 98 * down, 0, 0).move("pole", 0, 0.5F * up - 0.1F * down, 0.3F * down)
               .turn("bell", 14 * up - 96 * down, 0, 8 * tug).turn("armL", -100 * up - 60 * down - 6 * tug, 0, 12 * up).turn("foreL", -20 * up - 20 * down, 0, 0);
         }
         case GateE1Wick.GLASS -> {
            float reach = ramp(t, 0, 14), pulls = ramp(t, 20, 38), sweep = ramp(t, GateE1Wick.HOOKS, GateE1Wick.HOOKS + GateE1Wick.SWEEPS), shake = sin(t * 1.9F) * (1 + pulls);
            p.turn("chest", -10 * reach - 14 * pulls + 0.6F * shake, 34 * hold(sweep, 0, 0.2F, 0.8F, 1) * (sweep - 0.5F) * 2, 0).turn("head", -26 * reach, 0, 0).turn("armR", -92 * reach + 24 * pulls, 0, 0).turn("foreR", -10 * reach, 0, 0)
               .turn("pole", 88 * reach - 20 * pulls + shake, 0, 0).move("pole", 0, 0.6F * reach, 0).turn("armL", -104 * reach + 20 * pulls, 0, 18 * reach).turn("foreL", -16 * reach, 0, 0);
            for (int i = 0; i < 4; i++) {
               p.turn("skirt" + i, 0, 0, shake);
            }
         }
         case GateE1Wick.HANG -> {
            float h = hold(t, 0, 10, 56, 70);
            p.turn("chest", 40 * h + 2 * sin(t * 0.3F) * h, 0, 5 * h).turn("head", 26 * h, 12 * sin(t * 0.12F) * h, 0).turn("armR", -118 * h, 0, 0).turn("pole", 52 * h, 0, 0).turn("armL", 26 * h, 0, 0).size("body", 1 + 0.06F * h, 1 - 0.1F * h, 1 + 0.06F * h);
         }
         case GateE1Wick.STUN, FloorMob.REEL -> {
            float f = hold(t, 0, 3, 13, 24);
            p.turn("chest", -26 * f, 24 * f, -6 * f).turn("head", 14 * f, 20 * f, 0).turn("armR", 30 * f, 0, 44 * f).turn("pole", -30 * f, 0, 20 * f).turn("armL", -40 * f, 0, -46 * f).turn("flame", 30 * f, 0, 0).turn("white", 30 * f, 0, 0);
         }
         case GateE1Wick.OIL -> {
            float back = hold(t, 0, 13, 17, 20), hit = hold(t, 17, 21, 25, 38);
            p.turn("chest", -8 * back + 20 * hit, -36 * back + 40 * hit, 0).turn("armL", 70 * back - 110 * hit, 0, -20 * back).turn("foreL", -70 * back + 10 * hit, 0, 0);
         }
         case GateLord.TURN -> {
            float up = hold(t, 0, 10, 28, 40), wide = hold(t, 27, 31, 38, 50);
            p.turn("chest", 14 * up - 22 * wide, 0, 0).turn("head", 22 * up - 26 * wide, 0, 0).turn("armL", -150 * up, 0, 30 * up - 50 * wide).turn("foreL", -40 * up, 0, 0).turn("armR", -20 * wide, 0, 40 * wide);
         }
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      boolean told = !DeepBake.shadowPass();
      switch (shape) {
         case "beam" -> {
            int mode = GateE1Light.mode(state);
            boolean red = mode == GateE1Light.BURN || mode == GateE1Light.WARN && since > 12;
            p.turn("lens", 0, (float)GateE1Light.angle(state, since), 0).hide(red ? "glass" : "red");
            float fire = mode == GateE1Light.GOING ? 1 - ramp(since, 0, GateE1Light.GOES) : 1.0F;
            p.size("fire", fire, fire * (1 + 0.1F * sin(age * 0.8F)), fire);
            if (mode == GateE1Light.OUT || mode == GateE1Light.GOING && since > GateE1Light.GOES * 0.8F) {
               p.mode("glass", 1).hide("fire");
            }
            if (told) {
               this.glow.lamp(prop.position(), state, since, prop.level().getGameTime() % 1000000L + partial, mood(), moodSince());
               this.glow.look(prop.level(), BlockPos.containing(prop.getX(), prop.getY() - 9.5, prop.getZ()), prop.getId());
               this.lanes(prop, partial);
            }
         }
         case "storm" -> {
            boolean burns = state == 1;
            p.hide(burns ? "dark" : "fire");
            if (state != 2) {
               p.hide("ember");
            }
            float left = 280 - since, power = burns ? ramp(since, 0, 5) * (left < 40 ? 0.55F + 0.45F * Math.abs(sin(since * 1.1F)) : 0.95F + 0.05F * sin(age * 0.7F)) : 0.0F;
            if (burns && told && power > 0.0F) {
               this.glow.ring(prop.getX(), prop.getY(), prop.getZ(), GateE1Light.STORM, power);
            }
         }
         case "oil" -> {
            float on = ramp(since, 0, 6) * (1 - ramp(since, state - 14, state));
            p.size("root", 0.3F + 0.7F * ramp(since, 0, 5), 1, 0.3F + 0.7F * ramp(since, 0, 5));
            for (int i = 0; i < 5; i++) {
               p.size("f" + i, 1, on * (0.85F + 0.3F * sin(age * 0.7F + i * 1.9F)) + 0.01F, 1);
            }
            if (told) {
               this.glow.ring(prop.getX(), prop.getY(), prop.getZ(), GateE1Light.OIL + 1.0, on);
            }
         }
         case "sweep" -> {
            p.hide("root");
            if (told && state == 1) {
               this.glow.circle(prop.getX(), prop.getY(), prop.getZ(), GateE1Light.BELL, since / GateE1Wick.BELL);
            } else if (told) {
               this.glow.sector(prop.getX(), prop.getY() - 1.0, prop.getY() + 5.5, prop.getZ(), -prop.getYRot(), GateE1Light.GLASS, 27.0, 0.6F * Math.min(1.0F, since / GateE1Wick.HOOKS));
            }
         }
         case "night" -> {
            p.size("fire", 1, 1 + 0.14F * sin(age * 0.6F), 1);
            if (state != 0) {
               p.hide("fire");
            }
         }
         case "wick" -> this.keeper(p, stack, age, state, since);
         case "hall" -> this.hall(p, age, state);
         default -> {
         }
      }
   }

   /** Before he comes down: round the balcony, wiping the glass. */
   private void keeper(DeepArt.Pose p, PoseStack stack, float age, int state, float since) {
      float at = (float)(since * GateE1.PACE), walk = 0.35F, wipe = 1.0F;
      if ((state & 15) == GateE1.WAITS) {
         float from = state >> 4, to = 180 + (from > 180 ? 360 : 0), k = ramp(since, 0, 90);
         at = from + (to - from) * k;
         walk = 0.9F * hold(k, 0, 0.1F, 0.9F, 1);
         wipe = 1 - ramp(since, 0, 12);
      }
      // where he stands, looking outward once he waits and along his way while he walks
      stack.mulPose(Axis.YP.rotationDegrees(at));
      stack.translate(0.0F, 0.0F, 5.55F);
      stack.mulPose(Axis.YP.rotationDegrees(90 * (state == GateE1.WALKS ? 1 : 1 - ramp(since, 76, 92))));
      stack.scale(0.92F, 0.92F, 0.92F);
      this.wick(p, age, FloorMob.REST, 0, walk, false, 0);
      float rub = sin(age * 0.16F);
      p.turn("armL", -86 * wipe, 0, -26 * wipe).turn("foreL", (-24 + 22 * rub) * wipe, 14 * rub * wipe, 0).turn("head", 0, -46 * wipe, 0);
   }

   private static final double[][] SHIPS = {{40, 1.0}, {-30, 1.15}, {10, 1.35}, {100, 1.2}, {-80, 1.1}, {150, 1.0}, {210, 1.2}};

   private void hall(DeepArt.Pose p, float age, int arrangement) {
      boolean dawn = mood() == GateE1.DAWN;
      float t = dawn ? moodSince() : 0.0F;
      p.hide("side" + (1 - arrangement));
      for (int i = 0; i < 5; i++) {
         p.hide("flag" + (1 - arrangement) + i).turn("flag" + arrangement + i, 0, 0, 0).turn("flag" + arrangement + i, 24 + 11 * sin(age * 0.11F + i * 0.8F), 0, 3 * sin(age * 0.17F + i));
      }
      p.turn("fogbell" + arrangement, 0, 0, 3.4F * sin(age * 0.05F)).turn("vane", 0, 30 + 14 * sin(age * 0.013F) + 6 * sin(age * 0.05F), 0).turn("boat" + arrangement, 1.5F * sin(age * 0.03F), 0, 2.4F * sin(age * 0.045F));
      if (dawn) {
         p.hide("boat" + arrangement);
         float go = t * 0.028F;
         p.move("home", -go * 0.34F, 0, go * 0.94F).turn("home", 0, 0, 2 * sin(age * 0.04F));
      } else {
         p.hide("home");
      }
      for (int i = 0; i < SHIPS.length; i++) {
         float sets = ramp(t, 95 + i * 9, 150 + i * 9), a = (float)Math.toRadians(SHIPS[i][0]), go = t < 100 ? 0 : (t - 100) * 0.03F * Math.min(1, (t - 100) / 80.0F);
         // slow in the swell, then under way
         p.move("ship" + i, Mth.sin(a) * go, 0.3F * sin(age * 0.021F + i), Mth.cos(a) * go).turn("ship" + i, 0, 0, (1.6F - sets) * sin(age * 0.019F + i * 1.7F));
         for (int y = 1; y < 4; y++) {
            if (sets <= 0.01F) {
               p.hide("sail" + i + y);
            } else {
               p.size("sail" + i + y, 1, Math.min(1.0F, sets * 1.4F), 0.4F + 0.6F * sets);
            }
         }
         if (sets > 0.4F) {
            p.hide("rags" + i);
         }
      }
      for (int i = 0; i < 7; i++) {
         if (!dawn || t < 60) {
            p.hide("gull" + i);
            continue;
         }
         float r = 24 + 5 * i, a = age * (0.011F + 0.0015F * i) * (i % 2 == 0 ? 1 : -1) + i * 2.1F, far = 60 * (1 - ramp(t, 60, 150)), beat = 26 * sin(age * 0.42F + i) * (0.35F + 0.65F * Math.max(0, sin(age * 0.05F + i * 2)));
         p.move("gull" + i, Mth.sin(a) * (r + far), 9 + 2.4F * i + 2 * sin(age * 0.03F + i), Mth.cos(a) * (r + far)).turn("gull" + i, 0, (float)Math.toDegrees(a) + (i % 2 == 0 ? 90 : -90), i % 2 == 0 ? -18 : 18).turn("wing" + i + "L", 0, 0, -beat - 6).turn("wing" + i + "R", 0, 0, beat + 6);
      }
   }

   // ---------------------------------------------------------------- the air

   private static float day() {
      return mood() == GateE1.DAWN ? ramp(moodSince(), 0, 170) : 0.0F;
   }

   /** What far things fade into, from night (0) to morning (1). */
   static int horizon(double day) {
      return day < 0.45 ? GateSky.mix(NIGHT_AIR, 0xFF6C7488, day / 0.45) : GateSky.mix(0xFF6C7488, DAY_AIR, (day - 0.45) / 0.55);
   }

   @Override
   void sky(GateSky sky) {
      float day = day();
      int air = horizon(day);
      sky.dome(air, air, air, GateSky.mix(GateSky.mix(0xFF2C4662, 0xFFB0A0A8, day), air, 0.15), GateSky.mix(0xFF14283F, 0xFF7FA0C4, day), GateSky.mix(0xFF0A1629, 0xFF5E8CBE, day), GateSky.mix(0xFF070F1F, 0xFF4A7CB4, day));
      if (day < 0.95F) {
         sky.stars(900, (int)(235 * (1 - ramp(day, 0.1F, 0.7F))) << 24 | 0xDCE8FF, 0.32);
      }
      if (mood() == GateE1.DAWN) {
         float up = ramp(moodSince(), 30, 170);
         // it comes up exactly where the lamp last pointed: in the east
         double high = -5.5 + 13.5 * up;
         sky.disc(270, 1.5, 6, (int)(150 * up) << 24 | 0xFFB070, 46, (int)(150 * up) << 24 | 0xFFA060);
         sky.disc(270, high, 2.6, 0xFFFFF4D8, 16, (int)(210 * up) << 24 | 0xFFD080);
      } else {
         // the moon, small and hazy, behind the hunters as they come in
         sky.disc(28, 34, 2.1, 0xE0DCE8F4, 9, 0x509CB8D8);
      }
      sky.bank(-14, 2.2, 2.0, (int)(150 - 70 * day) << 24 | GateSky.mix(0xFF61798F, 0xFFF0C8A0, day) & 0xFFFFFF, 0.05, 3);
      sky.bank(-14, 5.0, 3.6, (int)(64 - 24 * day) << 24 | GateSky.mix(0xFF50687E, 0xFFE8B8A0, day) & 0xFFFFFF, -0.03, 8);
      sky.bank(-14, -0.6, 0.0, 0xFF000000 | air, 0.0, 1);
   }

   @Override
   int fog() {
      return horizon(day()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return 60.0F;
   }

   @Override
   float fogFar() {
      return 250.0F;
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float day = day(), red = mood() == GateE1.RED ? 1.0F : 0.0F;
      // moonlight on fog, never black; then the morning, warm
      float r = Mth.lerp(day, 0.27F + 0.07F * red, 1.0F), g = Mth.lerp(day, 0.335F - 0.03F * red, 0.93F), b = Mth.lerp(day, 0.46F - 0.05F * red, 0.86F);
      colours.set(r + (0.78F - 0.6F * day) * lit, g + (0.52F - 0.4F * day) * lit, b + (0.12F - 0.08F * day) * lit);
   }
}
