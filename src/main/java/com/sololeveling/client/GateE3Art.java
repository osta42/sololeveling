package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateE3Bridge;
import com.sololeveling.GateE3Gutterling;
import com.sololeveling.GateE3Sett;
import com.sololeveling.GateE3Toll;
import com.sololeveling.GateLord;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector3f;

/** How The Tollbridge moves and is lit (docs/gates/e3-tollbridge.md): the Toll in his paving, his beasts, the arches as they go, a green morning after rain. {@link GateE3Glow} draws the mist and the gorge. */
final class GateE3Art extends FloorArt {
   private static final int COLLAR = 14, BIRDS = 7;
   private final GateE3Glow glow = new GateE3Glow();

   GateE3Art() {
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
      switch (shape) {
         case "sett" -> {
            if (told && act == GateE3Sett.BOWL && t < GateE3Sett.SPINS) {
               this.glow.lane(x, y, z, yaw, 0.5, GateE3Sett.LONG, GateE3Sett.HALF, t / GateE3Sett.SPINS);
            } else if (told && act == GateE3Sett.SNAP && t < GateE3Sett.BITES) {
               this.glow.sector(x, y, z, -yaw, 55, GateE3Sett.REACH, t / GateE3Sett.BITES);
            }
            this.sett(mob, p, age, act, t, walk, step, dying);
         }
         case "gutterling" -> {
            if (told && act == GateE3Gutterling.BUFFET && t < GateE3Gutterling.BEATS) {
               // it sits two blocks up; what it reaches is the road
               this.glow.sector(x, y > Math.floor(y) + 0.4 ? y : y - 2.0, z, -yaw, GateE3Gutterling.HALF, GateE3Gutterling.CONE, t / GateE3Gutterling.BEATS);
            }
            this.gutterling(mob, p, age, act, t, dying);
         }
         default -> {
            if (told) {
               switch (act) {
                  case GateE3Toll.SHOVE -> {
                     float hits = mob.flag(GateE3Toll.LEFT) ? GateE3Toll.AGAIN : GateE3Toll.PUSHES;
                     if (t < hits) {
                        this.glow.lane(x, y, z, yaw, 0.4, GateE3Toll.LONG, GateE3Toll.HALF, t / hits);
                     }
                  }
                  case GateE3Toll.RISE -> {
                     if (t < GateE3Toll.COMES) {
                        this.glow.circle(x, y, z, GateE3Toll.HOLE, t / GateE3Toll.COMES);
                     }
                  }
                  default -> {
                  }
               }
            }
            this.toll(p, age, act, t, walk, step, dying, mob.flag(GateE3Toll.LEFT));
         }
      }
   }

   private void sett(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float id = mob.getId() * 1.9F, breath = sin(age * 0.11F + id);
      float heap = act == FloorMob.SLEEP ? 1 : act == FloorMob.WAKE ? 1 - ramp(t, 3, 14) : 0, ball = 0;
      if (dying > 0.0F) {
         // it comes apart into the road it was made of
         float f = ramp(dying, 0.1F, 0.6F);
         p.size("body", 1 - f * 0.9F, 1 - f * 0.97F, 1 - f * 0.9F).turn("body", 0, 0, 40 * f);
         p.size("heap", 0.2F + 0.95F * f, 0.05F + 0.8F * f * (1 - 0.6F * ramp(dying, 0.7F, 1)), 0.2F + 0.95F * f).hide("ball");
         return;
      }
      if (act == GateE3Sett.BOWL) {
         ball = ramp(t, 1, 7);
      } else if (act == GateE3Sett.GIDDY || act == GateE3Sett.DAZED) {
         ball = 1 - ramp(t, 0, 6);
      }
      if (heap > 0.01F) {
         p.size("heap", 0.6F + 0.4F * heap, heap, 0.6F + 0.4F * heap).move("heap", 0, act == FloorMob.SLEEP ? 0.012F * breath : 0, 0);
      } else {
         p.hide("heap");
      }
      if (ball > 0.02F) {
         float turned = t < GateE3Sett.SPINS ? t * t * 2.4F : 1161.6F + (t - GateE3Sett.SPINS) * 96;
         p.size("ball", ball, ball, ball).turn("ball", act == GateE3Sett.BOWL ? turned % 360 : 0, 0, 0).move("ball", 0, act == GateE3Sett.BOWL && t < GateE3Sett.SPINS ? 0.05F * Math.abs(sin(t * 1.4F)) : 0, 0);
      } else {
         p.hide("ball");
      }
      float up = (1 - heap) * (1 - ball);
      if (up < 0.03F) {
         p.hide("body");
         return;
      }
      float trot = step * 6.2832F, bob = Math.abs(sin(trot)) * walk;
      p.size("body", 0.35F + 0.65F * up, up, 0.35F + 0.65F * up).move("body", 0, 0.06F * bob - 0.3F * (1 - up), 0).turn("body", 3 * sin(trot * 2) * walk, 0, 3 * sin(trot) * walk);
      for (int i = 0; i < 4; i++) {
         p.turn("leg" + i, 38 * sin(trot + (i == 0 || i == 3 ? 0 : 3.1416F)) * walk, 0, 0);
      }
      p.turn("tail", 0, 14 * sin(age * 0.2F + id), 0).turn("head", 4 * breath + 5 * bob, 8 * sin(age * 0.07F + id), 0).turn("jaw", 4 + 3 * breath, 0, 0);
      switch (act) {
         case GateE3Sett.SNAP -> {
            float back = hold(t, 0, 8, 10, 12), hit = hold(t, 11, 13, 16, 24);
            p.move("body", 0, 0, -0.28F * back + 0.35F * hit).turn("body", -10 * back + 8 * hit, 0, 0).turn("head", -26 * back + 12 * hit, 0, 0).turn("jaw", 44 * back + 4 * hit, 0, 0);
         }
         case GateE3Sett.GIDDY, GateE3Sett.DAZED -> {
            float f = hold(t, 4, 9, act == GateE3Sett.GIDDY ? 22 : 40, act == GateE3Sett.GIDDY ? 30 : 50);
            p.turn("body", 0, 16 * f * sin(t * 0.35F), 13 * f * sin(t * 0.5F)).turn("head", 14 * f * sin(t * 0.4F), 26 * f * sin(t * 0.45F + 1), 18 * f * sin(t * 0.37F)).turn("jaw", 22 * f, 0, 0);
         }
         case GateE3Sett.OVER -> {
            // on its back, and its legs go on
            float f = ramp(t, 0, 5) * (1 - ramp(t, 42, 50));
            p.turn("body", 0, 0, 180 * f + 9 * f * sin(t * 0.5F)).move("body", 0, 0.12F * f, 0).turn("head", -20 * f, 24 * f * sin(t * 0.5F), 0);
            for (int i = 0; i < 4; i++) {
               p.turn("leg" + i, 50 * f * sin(t * 0.9F + i * 1.7F), 0, 0);
            }
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 14);
            p.move("body", 0, 0.05F * f, -0.25F * f).turn("body", -16 * f, 0, 12 * f).turn("head", -30 * f, 0, 0);
         }
         default -> {
         }
      }
   }

   private void gutterling(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float dying) {
      float id = mob.getId() * 2.7F, breath = sin(age * 0.09F + id), folds = 1, up = 0, lean = 0, beat = 0;
      p.turn("neck", 5 * breath, 0, 0).turn("head", 6 * sin(age * 0.06F + id), 12 * sin(age * 0.045F + id * 2), 0).turn("tail", 0, 16 * sin(age * 0.08F + id), 0);
      float drop = (age * 0.036F + id) % 1.0F;
      p.size("drip", 1, 0.3F + drop, 1);
      if (dying > 0.0F) {
         float f = ramp(dying, 0, 0.5F), in = ramp(dying, 0.45F, 1);
         p.turn("body", 60 * f, 0, 30 * f).move("body", 0, -0.35F * f, 0).turn("neck", 40 * f, 0, 0).turn("wingL", 0, 0, -70 * f).turn("wingR", 0, 0, 70 * f).size("root", 1 - 0.6F * in, 1 - 0.95F * in, 1 - 0.6F * in);
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            p.turn("neck", 24, 0, 0).turn("head", 14, 0, 0);
            folds = 1.15F;
         }
         case FloorMob.WAKE -> {
            float f = ramp(t, 0, 10), stretch = hold(t, 6, 13, 16, 24);
            p.turn("neck", 24 * (1 - f) - 24 * stretch, 0, 0).turn("head", 14 * (1 - f) + 10 * stretch, 18 * sin(t * 1.6F) * hold(t, 2, 5, 9, 13), 0);
            folds = 1.15F - 0.9F * stretch;
         }
         case GateE3Gutterling.BUFFET -> {
            float spread = hold(t, 0, 9, 16, 19), hit = hold(t, 17, 20, 24, 36);
            folds = 1 - spread - 0.8F * hit;
            beat = -46 * spread + 74 * hit;
            lean = -16 * spread + 18 * hit;
            up = 0.12F * spread;
            p.turn("neck", -26 * spread + 30 * hit, 0, 0);
         }
         case GateE3Gutterling.POUNCE -> {
            float down = hold(t, 0, 7, 17, 20), fly = hold(t, 19, 21, 28, 31), stuck = t < GateE3Gutterling.LEAPS + GateE3Gutterling.FLIES - 1 ? 0 : 1 - ramp(t, 71, 77);
            folds = 1 + 0.1F * down - 0.75F * fly - 0.45F * stuck;
            lean = 22 * down;
            up = -0.16F * down;
            float falls = ramp(t, 23, 31);
            beat = -30 * fly;
            if (fly > 0 || stuck > 0) {
               // nose first; then its feet kick in the air
               float turned = 128 * Math.max(falls * (t < 31 ? 1 : 0), stuck);
               float struggles = stuck * ramp(t, 34, 40);
               p.turn("root", turned + 5 * struggles * sin(t * 0.7F), 0, 7 * struggles * sin(t * 0.43F)).move("root", 0, 1.2F * turned / 128, -0.55F * turned / 128);
               p.turn("legL", -70 * fly + 34 * struggles * sin(t * 0.8F), 0, 0).turn("legR", -70 * fly + 34 * struggles * sin(t * 0.8F + 2), 0, 0).turn("neck", -34 * Math.max(falls * (t < 31 ? 1 : 0), stuck), 0, 0);
               p.turn("armL", -40 * struggles, 0, 20 * struggles * sin(t * 0.6F)).turn("armR", -40 * struggles, 0, -20 * struggles * sin(t * 0.6F + 1));
               beat += 22 * struggles * sin(t * 0.9F);
            }
         }
         case GateE3Gutterling.HOP -> {
            float f = hold(t, 0, 3, 12, 16);
            folds = 1 - 0.95F * f;
            beat = 44 * f * sin(t * 1.25F);
            lean = 28 * f;
            p.turn("neck", -26 * f, 0, 0).turn("legL", 40 * f, 0, 0).turn("legR", 40 * f, 0, 0).turn("armL", 34 * f, 0, 0).turn("armR", 34 * f, 0, 0);
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 14);
            lean = -22 * f;
            folds = 1 - 0.7F * f;
            p.turn("neck", -30 * f, 0, 20 * f);
         }
         default -> {
         }
      }
      p.turn("body", lean, 0, 0).move("body", 0, up, 0);
      // folded: the wings lie back against its flanks
      p.turn("wingL", 0, 62 * folds + beat * 0.5F, -34 * folds - beat * 0.35F).turn("wingR", 0, -62 * folds - beat * 0.5F, 34 * folds + beat * 0.35F).turn("tipL", 0, 16 * folds + beat * 0.3F, -44 * folds).turn("tipR", 0, -16 * folds - beat * 0.3F, 44 * folds);
   }

   // ---------------------------------------------------------------- the Toll

   private void toll(DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying, boolean left) {
      float slow = sin(age * 0.045F), sway = sin(step * 6.2832F * 0.7F) * walk, bow = 6 + 1.5F * slow + 5 * walk, turn = 0, rise = 0.02F * slow, jaw = 3 + 2 * slow, nod = 0, look = 7 * sin(age * 0.021F);
      float armL = 6 + 14 * sway, armR = 6 - 14 * sway, outL = 4 + 5 * walk, outR = 4 + 5 * walk, foreL = 2 * slow, foreR = 2 * slow, handL = 0, handR = 0;
      float sunk = (float)GateE3Toll.sunk(act, t), stirs = walk * 0.8F;
      switch (act) {
         case FloorMob.SLEEP -> bow = 14;
         case FloorMob.WAKE -> {
            float shake = hold(t, 30, 36, 46, 58);
            stirs = 1 - ramp(t, 34, 54);
            bow = 6 - 16 * shake;
            jaw = 34 * shake;
            armL = armR = 6 - 40 * shake;
            outL = outR = 4 + 44 * shake;
            look = 16 * shake * sin(t * 0.6F);
         }
         case GateE3Toll.SHOVE -> {
            float hits = left ? GateE3Toll.AGAIN : GateE3Toll.PUSHES, back = hold(t, 0, hits * 0.6F, hits - 5, hits - 1), hit = hold(t, hits - 3, hits + 1, hits + 9, hits + 20);
            float a = 58 * back - 52 * hit, out = 32 * back + 4 * hit, f = 26 * back - 14 * hit, h = -64 * Math.min(1, back + hit);
            turn = (left ? -1 : 1) * (-34 * back + 34 * hit);
            bow = 4 + 8 * back + 26 * hit;
            if (left) {
               armL = a; outL = out; foreL = f; handL = h; armR = 14 * back;
            } else {
               armR = a; outR = out; foreR = f; handR = h; armL = 14 * back;
            }
            jaw = 12 * back + 26 * hit;
            stirs = 0.3F * hit;
         }
         case GateE3Toll.OWED -> {
            float up = hold(t, 0, 16, 23, 27), hit = ramp(t, 25, 28) * (1 - ramp(t, 74, 84)), tug = hit * ramp(t, 36, 42) * sin((t - 36) * 0.42F);
            armL = armR = 6 * (1 - up - hit) - 146 * up - 58 * hit + 7 * tug;
            outL = outR = 4 - 12 * up - 14 * hit;
            foreL = foreR = -30 * up + 16 * hit - 6 * tug;
            handL = handR = 50 * Math.min(1, up + hit);
            bow = 6 - 16 * up + 36 * hit - 7 * tug;
            jaw = 30 * up + 8 * hit + 8 * Math.abs(tug);
            nod = -18 * hit;
            rise = 0.12F * up;
         }
         case GateE3Toll.UNDER -> {
            armL = armR = 6 - 66 * hold(t, 0, 7, 12, 18);
            bow = 6 + 20 * ramp(t, 2, 14);
            stirs = 1;
         }
         case GateE3Toll.RISE -> {
            float c = t - GateE3Toll.COMES, burst = hold(c, 0, 2, 5, 12), stuck = c < 0 ? 0 : ramp(c, 6, 14) * (1 - ramp(c, 50, 60)), tug = stuck * sin(c * 0.4F);
            rise = 0.55F * burst - 0.75F * stuck + 0.09F * tug;
            armL = armR = 6 - 150 * burst - 34 * stuck + 9 * tug;
            outL = outR = 4 + 20 * burst + 30 * stuck;
            foreL = foreR = 20 * stuck - 8 * tug;
            bow = 6 - 14 * burst + 14 * stuck + 5 * tug;
            turn = 9 * tug;
            jaw = 38 * burst + 12 * stuck;
            nod = -12 * stuck;
            stirs = c < 0 ? 1 : 0.25F * stuck;
         }
         case GateE3Toll.REELS -> {
            float f = ramp(t, 0, 4) * (1 - ramp(t, 32, 40));
            bow = 6 - 24 * f + 4 * f * sin(t * 0.3F);
            turn = 18 * f * sin(t * 0.22F + 1);
            armL = 6 - 20 * f; armR = 6 + 24 * f;
            outL = 4 + 50 * f; outR = 4 + 40 * f;
            jaw = 28 * f;
            nod = -20 * f;
         }
         case GateE3Toll.KNOCKS, GateLord.TURN -> {
            float up = hold(t, 2, 9, 11, 14) + hold(t, 18, 25, 27, 30), hit = hold(t, 12, 14, 17, 22) + hold(t, 28, 30, 34, 42);
            armR = 6 - 104 * up - 32 * hit;
            foreR = -44 * up + 14 * hit;
            handR = 70 * Math.min(1, up + hit);
            bow = 4 + 14 * hit;
            nod = 8 * hit;
            jaw = 16 * hit;
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 14);
            bow = 6 - 14 * f;
            turn = 10 * f;
         }
         default -> {
         }
      }
      this.stand(p, age, sunk, stirs, bow, turn, rise, jaw, nod, look, armL, armR, outL, outR, foreL, foreR, handL, handR);
      if (dying > 0.0F) {
         this.comesApart(p, dying);
      }
   }

   /** All of him, from a few angles. */
   private void stand(DeepArt.Pose p, float age, float sunk, float stirs, float bow, float turn, float rise, float jaw, float nod, float look, float armL, float armR, float outL, float outR, float foreL, float foreR, float handL, float handR) {
      for (int i = 0; i < COLLAR; i++) {
         float b = Math.abs(sin(age * 0.62F + i * 2.3F)) * stirs, in = 1 - 0.36F * sunk;
         double a = Math.PI * 2 * i / COLLAR, r = 1.4 * (in - 1);
         p.move("sett" + i, (float)(Math.sin(a) * r), 0.17F * b + 0.10F * sunk, (float)(Math.cos(a) * r)).turn("sett" + i, 14 * b * (i % 2 == 0 ? 1 : -1), 0, 12 * b);
      }
      if (sunk > 0.985F) {
         p.hide("trunk");
         return;
      }
      p.move("trunk", 0, rise - 4.6F * sunk, 0).turn("trunk", bow, turn, 0).turn("head", nod - bow * 0.55F, look - turn * 0.35F, 0).turn("jaw", jaw, 0, 0);
      p.turn("armL", armL - bow * 0.6F, 0, outL).turn("armR", armR - bow * 0.6F, 0, -outR).turn("foreL", foreL, 0, 0).turn("foreR", foreR, 0, 0).turn("handL", handL, 0, 0).turn("handR", handR, 0, 0);
      p.turn("lamp", 5 * sin(age * 0.08F) - bow * 0.5F, 0, 7 * sin(age * 0.065F + 1)).turn("pine", 2 * sin(age * 0.07F), 0, 3 * sin(age * 0.055F)).turn("box", 3 * sin(age * 0.06F) - bow * 0.7F, 0, 2 * sin(age * 0.05F));
   }

   /** He looks at his hands. Then he goes, from the lamp down, quite gently. */
   private void comesApart(DeepArt.Pose p, float dying) {
      float looks = ramp(dying, 0, 0.16F) * (1 - ramp(dying, 0.5F, 0.62F)), a = ramp(dying, 0.28F, 0.5F), b = ramp(dying, 0.42F, 0.66F), c = ramp(dying, 0.55F, 0.98F);
      p.turn("armL", -58 * looks, -20 * looks, 0).turn("armR", -58 * looks, 20 * looks, 0).turn("foreL", -36 * looks, 0, 0).turn("foreR", -36 * looks, 0, 0).turn("handL", -20 * looks, 0, 60 * looks).turn("handR", -20 * looks, 0, -60 * looks)
         .turn("head", 26 * looks, 0, 0);
      p.move("back", 0, -1.7F * a * a, -0.5F * a).turn("back", -34 * a, 0, 9 * a).size("back", 1 - 0.75F * a, 1 - 0.85F * a, 1 - 0.75F * a);
      p.move("armL", 0.2F * b, -1.9F * b * b, 0).size("armL", 1 - 0.8F * b, 1 - 0.8F * b, 1 - 0.8F * b).move("armR", -0.2F * b, -1.9F * b * b, 0).size("armR", 1 - 0.8F * b, 1 - 0.8F * b, 1 - 0.8F * b);
      p.move("head", 0, -1.0F * c, 0.1F * c).size("head", 1 - 0.6F * c, 1 - 0.6F * c, 1 - 0.6F * c);
      p.size("trunk", 1 + 0.12F * c, 1 - 0.96F * c, 1 + 0.12F * c);
      for (int i = 0; i < COLLAR; i++) {
         p.turn("sett" + i, 24 * c, 0, 10 * c).move("sett" + i, 0, -0.12F * c, 0);
      }
   }

   /** Before he fights: chin on his arms, arms on the bar. In state 1 he takes them away, straightens, and goes down. */
   private void leans(DeepArt.Pose p, float age, int state, float since) {
      float on = state == 0 ? 1 : 1 - ramp(since, 4, 22), gone = state == 0 ? 0 : ramp(since, 62, 84), slow = sin(age * 0.04F), up = state == 0 ? 0 : hold(since, 14, 26, 44, 58);
      float struck = state == 0 ? 0 : 0;
      this.stand(p, age, gone, 0.6F * hold(gone, 0.02F, 0.2F, 0.8F, 1.01F), 25 * on + 6 * (1 - on) + 0.8F * slow, struck, 0.02F * slow * on, 2 + 1.5F * slow, 13 * on + 1.5F * slow * on - 6 * up, (1 - on) * 10 * sin(since * 0.12F) * up,
         -64 * on - 30 * up, -64 * on - 30 * up, -5 * on + 34 * up, -5 * on + 34 * up, -8 * on, -8 * on, 34 * on, 34 * on);
      if (on > 0) {
         p.turn("foreL", -8 * on, -52 * on, 0).turn("foreR", -8 * on, 52 * on, 0);
      }
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      boolean told = !DeepBake.shadowPass();
      switch (shape) {
         case "hall" -> {
            float ends = mood() == GateE3Bridge.OPENS ? moodSince() : -1;
            this.hall(p, age, state & 1, ends);
            if (told) {
               this.glow.place(prop.getX(), prop.getY(), prop.getZ(), prop.level().getGameTime() % 1000000L + partial, ends);
               this.glow.look(prop.level(), BlockPos.containing(prop.getX(), prop.getY() + 0.1, prop.getZ()), prop.getId());
            }
         }
         case "toll" -> this.leans(p, age, state, since);
         case "bar" -> {
            float f = state == 0 ? 0 : ramp(since, 0, 22), settles = state == 0 ? 0 : (float)(Math.exp(-Math.max(0, since - 20) * 0.09F) * sin((since - 20) * 0.45F)) * ramp(since, 18, 21);
            p.turn("pole", 0, 0, -84 * f + 5 * settles + (state == 0 ? 0.25F * sin(age * 0.04F) : 0));
         }
         case "spot" -> {
            double ring = state == 0 ? GateE3Gutterling.RING : GateE3Toll.RING;
            float all = state == 0 ? GateE3Gutterling.LEAPS + GateE3Gutterling.FLIES - 5 : GateE3Toll.FALLS - 6, f = Math.min(1, since / all);
            p.turn("root", 0, since * 30, 0).size("root", 1.4F - 0.5F * f, 1, 1.4F - 0.5F * f);
            if (told) {
               this.glow.circle(prop.getX(), prop.getY(), prop.getZ(), ring, f);
            }
         }
         case "wall" -> {
            for (int i = 0; i < 4; i++) {
               if (i >= state) {
                  p.hide("s" + i);
                  continue;
               }
               float late = Math.max(0, since - 7 - 1.5F * ((i * 2 + 1) % 4)), tips = Math.min(1, since / (9 + i)), turned = 82 * tips * tips + late * (7 + 2 * i);
               p.turn("s" + i, turned, late * (i - 1.5F) * 1.6F, 0).move("s" + i, (4 - state) * 0.5F + (i - 1.5F) * 0.02F * late, -0.032F * late * late, 0.05F * late);
            }
         }
         case "arch" -> {
            p.size("root", 1, 1, state / 15.0F);
            for (int k = 0; k < 5; k++) {
               for (int i = 0; i < 3; i++) {
                  int n = k * 3 + i;
                  float late = Math.max(0, since - (4 - k) * 3.2F - (i == 1 ? 0 : 2.2F) - 1), q = (float)GateE3Bridge.grain(n, 3, 5) * 2 - 1, r = (float)GateE3Bridge.grain(n, 7, 5) * 2 - 1;
                  if (late > 46) {
                     p.hide("lump" + n);
                     continue;
                  }
                  p.move("lump" + n, (i - 1) * 0.045F * late, -0.024F * late * late, 0.03F * q * late).turn("lump" + n, 1.7F * q * late + 0.4F * late, 0.8F * r * late, (i - 1) * -1.4F * late + 0.7F * r * late);
               }
            }
         }
         case "coins" -> {
            this.coin(p, "one", since, 1.5F, 0.0F);
            this.coin(p, "two", since - 5, 1.05F, 2.4F);
         }
         case "horse" -> {
            float f = state == 0 ? 0 : (float)Math.exp(-since * 0.018F);
            p.turn("rock", 15 * f * sin(since * 0.33F), 0, 0);
         }
         default -> {
         }
      }
   }

   /** A coin rolls round once and a half, leans, and lies down. */
   private void coin(DeepArt.Pose p, String bone, float t, float r, float from) {
      if (t < 0) {
         p.hide(bone);
         return;
      }
      float way = 1 - (float)Math.exp(-t * 0.045F), a = from + way * 9.4F, lies = ramp(t, 52, 66), ring = r * (0.35F + 0.65F * way);
      p.move(bone, Mth.sin(a) * ring, 0.02F - 0.02F * lies, Mth.cos(a) * ring).turn(bone, (14 + 62 * way * lies) + 6 * sin(t * 1.3F) * hold(t, 46, 56, 62, 74) + 14 * lies, a * Mth.RAD_TO_DEG + 90, 0);
   }

   private void hall(DeepArt.Pose p, float age, int arrangement, float ends) {
      p.hide("cart" + (1 - arrangement)).hide("shelf" + (1 - arrangement));
      p.turn("wheel" + arrangement, age * 0.5F + 12 * sin(age * 0.021F), 0, 0);
      // the cart goes down with its arch, and the shelf with the pier's head
      float drops = ends - GateE3Bridge.LETS_GO[arrangement == 0 ? 0 : 2] - 5;
      if (drops > 60) {
         p.hide("cart" + arrangement);
      } else if (ends >= 0 && drops > 0) {
         p.move("cart" + arrangement, 0, -0.024F * drops * drops, 0).turn("cart" + arrangement, 1.9F * drops, 0, 1.2F * drops);
      }
      if (ends > GateE3Bridge.LETS_GO[1]) {
         p.hide("shelf" + arrangement);
      }
      for (int i = 0; i < 4; i++) {
         float wind = 1 + 0.6F * sin(age * 0.013F + i);
         p.turn("rag" + i, wind * (3 + 3 * sin(age * 0.06F + i * 1.7F)), 0, 0);
         for (int k = 1; k < (i < 2 ? 6 : 3); k++) {
            p.turn("rag" + i + k, wind * 4.5F * sin(age * 0.075F + i * 1.7F - k * 0.8F), 0, 0);
         }
      }
      for (int i = 0; i < BIRDS; i++) {
         float t = ends - 196 - i * 7;
         if (ends < 0 || t < 0) {
            p.hide("bird" + i);
            continue;
         }
         // out of the valley, in a long screw
         float way = i % 3 == 0 ? -1 : 1, a = way * t * (0.016F + 0.0016F * i) + i * 2.1F, r = 10 + 2.6F * i, x = Mth.sin(a) * r, z = Mth.cos(a) * r - 6, y = 20 + 4 * i + 26 * (1 - (float)Math.exp(-t * 0.012F)) - 22 * (1 - ramp(t, 0, 70)), beat = 30 * sin(age * 0.5F + i) * (0.4F + 0.6F * Math.max(0, sin(age * 0.05F + i)));
         p.move("bird" + i, x, y, z).turn("bird" + i, -8, a * Mth.RAD_TO_DEG + 90 * way, -16 * way).turn("bird" + i + "L", 0, 0, beat).turn("bird" + i + "R", 0, 0, -beat);
      }
   }

   // ---------------------------------------------------------------- the air

   private static final int MISTY = 0xFFC3D3C8, CLEAR = 0xFFD9EAF0;

   /** How far it has cleared, so many ticks into the ending (-1 before). */
   static double clears(float ends) {
      return ends < 0 ? 0.0 : GateE3Bridge.smooth((ends - GateE3Bridge.SINKS) / 85.0);
   }

   static int air(double clear) {
      return GateSky.mix(MISTY, CLEAR, clear);
   }

   static double near(double clear) {
      return 26.0 + 74.0 * clear;
   }

   static double far(double clear) {
      return 190.0 + 170.0 * clear;
   }

   private static double clear() {
      return clears(mood() == GateE3Bridge.OPENS ? moodSince() : -1);
   }

   @Override
   void sky(GateSky sky) {
      double clear = clear();
      int air = air(clear);
      sky.dome(air, air, air, GateSky.mix(0xFFB2C6BC, 0xFFB4D8EC, clear), GateSky.mix(0xFF9DB4AC, 0xFF86C0E4, clear), GateSky.mix(0xFF8CA49E, 0xFF5CA6D8, clear), GateSky.mix(0xFF809891, 0xFF4890C8, clear));
      // where the sun would be, a pale place; then the sun
      sky.disc(206, 34, 2.4 + 1.2 * clear, (int)(70 + 185 * clear) << 24 | 0xFFF8DC, 20, (int)(80 + 60 * clear) << 24 | 0xFFF2CC);
      soft(sky, -6, 10, 4.0, GateSky.mix(0x1ECFDCD2, 0x0AFFFFFF, clear), 0.05, 4);
      soft(sky, 13, 20, 5.0, GateSky.mix(0x12E2EBE2, 0x10FFFFFF, clear), 0.08, 9);
      soft(sky, 27, 35, 6.0, GateSky.mix(0x0E748B84, 0x07FFFFFF, clear), 0.06, 14);
   }

   /** A bank without an edge: the same one eight times, each a little further out. */
   private static void soft(GateSky sky, double foot, double top, double ragged, int colour, double drift, int seed) {
      for (int i = 0; i < 8; i++) {
         sky.bank(foot + (foot < 0 ? 0 : i * 0.9), top + (7 - i) * 1.5, ragged, colour, drift, seed);
      }
   }

   @Override
   int fog() {
      return air(clear()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return (float)near(clear());
   }

   @Override
   float fogFar() {
      return (float)far(clear());
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float clear = (float)clear();
      colours.set(Mth.lerp(clear, 0.80F, 1.02F) + 0.24F * lit, Mth.lerp(clear, 0.86F, 1.0F) + 0.13F * lit, Mth.lerp(clear, 0.80F, 0.90F) + 0.02F * lit);
   }
}
