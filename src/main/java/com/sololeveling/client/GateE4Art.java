package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.FloorProp;
import com.sololeveling.GateE4Dipper;
import com.sololeveling.GateE4Gulp;
import com.sololeveling.GateE4Tuppence;
import com.sololeveling.GateE4Well;
import com.sololeveling.GateE4Wellwisher;
import com.sololeveling.GateLord;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Vector3f;

/** How The Wishing Well moves and is lit (docs/gates/e4-wishing-well.md): a purse that swims, coins on legs, a bucket with eyes, a wish; dusk below and daylight above. {@link GateE4Glow} draws light, rain and water. */
final class GateE4Art extends FloorArt {
   private final GateE4Glow glow = new GateE4Glow();

   GateE4Art() {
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
         case "tuppence" -> {
            if (told && act == GateE4Tuppence.ROLL && t < GateE4Tuppence.SPINS) {
               this.glow.lane(x, y, z, yaw, 0.4, GateE4Tuppence.LONG, GateE4Tuppence.HALF, t / GateE4Tuppence.SPINS);
            } else if (told && act == GateE4Tuppence.SLAP && t < GateE4Tuppence.SLAPS) {
               this.glow.circle(x, y, z, GateE4Tuppence.FLAT, t / GateE4Tuppence.SLAPS);
            }
            this.tuppence(mob, p, age, act, t, walk, step, dying);
         }
         case "dipper" -> {
            if (told && act == GateE4Dipper.SWING && t < GateE4Dipper.HAULS) {
               this.glow.lane(x, this.glow.lies(x, z), z, yaw, 0.4, GateE4Dipper.LONG, GateE4Dipper.HALF, t / GateE4Dipper.HAULS);
            }
            this.dipper(mob, p, age, act, t, dying);
         }
         case "wellwisher" -> this.wellwisher(mob, p, age, act, t, walk, dying);
         default -> {
            if (told) {
               switch (act) {
                  case GateE4Gulp.SNAP -> {
                     if (t < GateE4Gulp.BITES) {
                        this.glow.sector(x, y, z, -yaw, 42, GateE4Gulp.SNAPS, t / GateE4Gulp.BITES);
                     }
                  }
                  case GateE4Gulp.CHANGE -> {
                     if (t < GateE4Gulp.COUGHS + 22) {
                        this.glow.sector(x, y, z, -yaw, 20, GateE4Gulp.FAR, Math.min(1, t / GateE4Gulp.COUGHS));
                     }
                  }
                  case GateE4Gulp.BREATHES -> {
                     if (t < GateE4Gulp.SHUTS) {
                        this.glow.sector(x, y, z, -yaw, 34, GateE4Gulp.PULLS, 0.25F * Math.min(1, t / GateE4Gulp.DRAWS));
                        this.glow.sector(x, y, z, -yaw, 60, GateE4Gulp.SHUT, t / GateE4Gulp.SHUTS);
                     }
                  }
                  default -> {
                  }
               }
            } else if (dying > 0.0F && !DeepBake.shadowPass()) {
               this.glow.fell(x, z);
            }
            this.gulp(mob, p, age, act, t, walk, step, dying);
         }
      }
   }

   private void tuppence(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float id = mob.getId() * 1.7F, on = 0, lies = act == FloorMob.SLEEP ? 1 : act == FloorMob.WAKE ? 1 - ramp(t, 4, 12) : 0;
      if (dying > 0.0F) {
         float f = ramp(dying, 0, 0.35F), sinks = ramp(dying, 0.6F, 1);
         p.hide("wheel").hide("body").turn("flat", 180 * f, 0, 12 * (1 - f) * sin(dying * 40)).move("flat", 0, 0.5F * hold(dying, 0, 0.15F, 0.2F, 0.35F) - 0.14F * sinks, 0);
         return;
      }
      if (act == GateE4Tuppence.ROLL) {
         on = ramp(t, 2, 8);
      }
      if (act == GateE4Tuppence.RATTLES) {
         // round and round on its rim, lower and faster
         float lean = 62 * (1 - ramp(t, 0, 30)), a = t * (0.35F + t * 0.028F);
         float up = ramp(t, 32, 40);
         p.hide("wheel").turn("flat", lean * sin(a), 0, lean * Mth.cos(a)).move("flat", 0, 0.42F * lean / 62, 0);
         if (up > 0) {
            this.stands(p, age, id, up, 0, 0);
            p.size("flat", 1 - up, 1 - up, 1 - up);
         } else {
            p.hide("body");
         }
         return;
      }
      if (on > 0.02F) {
         float turned = t < GateE4Tuppence.SPINS ? t * t * 2.2F : 563 + (t - GateE4Tuppence.SPINS) * 60;
         p.size("wheel", on, on, on).turn("wheel", turned % 360, 0, 5 * sin(t * 0.5F));
      } else {
         p.hide("wheel");
      }
      if (lies > 0.02F) {
         p.size("flat", 1, 1, 1).move("flat", 0, 0.05F + 0.35F * (1 - lies), 0).turn("flat", 3 * sin(age * 0.05F + id) * lies, 0, 0);
         if (lies < 0.5F) {
            p.hide("flat");
         }
      } else {
         p.hide("flat");
      }
      float up = (1 - on) * (lies < 0.5F ? 1 - lies : 0);
      if (up < 0.03F) {
         p.hide("body");
         return;
      }
      this.stands(p, age, id, up, walk, step);
      switch (act) {
         case GateE4Tuppence.SLAP -> {
            float crouch = hold(t, 0, 5, 7, 9), jump = hold(t, 8, 10, 13, 14), flat = hold(t, 13, 15, 20, 28);
            p.move("body", 0, -0.18F * crouch + 0.15F * jump - 0.32F * flat, 0).turn("body", -18 * jump, 0, 0);
            for (int k = 0; k < 3; k++) {
               p.turn("legL" + k, 0, 0, 30 * crouch - 40 * jump + 46 * flat).turn("legR" + k, 0, 0, -30 * crouch + 40 * jump - 46 * flat);
            }
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 14);
            p.turn("body", -28 * f, 0, 10 * f).move("body", 0, 0, -0.15F * f);
         }
         default -> {
         }
      }
   }

   private void stands(DeepArt.Pose p, float age, float id, float up, float walk, float step) {
      float trot = step * 6.2832F * 1.6F;
      p.size("body", up, up, up).move("body", 0, 0.04F * walk * Math.abs(sin(trot)) - 0.35F * (1 - up), 0).turn("body", 2 * sin(age * 0.1F + id), 0, 4 * walk * sin(trot));
      for (int k = 0; k < 3; k++) {
         float a = trot + k * 2.1F;
         p.turn("legL" + k, 0, 22 * walk * sin(a), 14 * walk * Math.max(0, Mth.cos(a))).turn("legR" + k, 0, 22 * walk * sin(a + 3.1F), -14 * walk * Math.max(0, Mth.cos(a + 3.1F)));
      }
      float snip = Math.max(0, sin(age * 0.23F + id * 2));
      p.turn("clawL", 0, -14 * snip, 0).turn("clawR", 0, 14 * snip, 0).turn("stalkL", 8 * sin(age * 0.11F + id), 0, 7 * sin(age * 0.07F)).turn("stalkR", 8 * sin(age * 0.09F + id + 2), 0, 7 * sin(age * 0.08F + 1));
   }

   private void dipper(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float dying) {
      float id = mob.getId() * 2.3F, sway = sin(age * 0.07F + id), swing = 4 * sway, roll = 4 * sin(age * 0.055F + id * 2), claw = 6 * sin(age * 0.1F + id), over = 0, lies = 0;
      if (dying > 0.0F) {
         // the rope lets go, and the hoops
         float f = ramp(dying, 0, 0.25F), g = ramp(dying, 0.2F, 0.75F), gone = ramp(dying, 0.75F, 1);
         p.move("line", 0, 12 * f * f, 0).move("body", 0, -1.6F * f * f * 0.3F, 0);
         if (f > 0.98F) {
            p.hide("line");
         }
         for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12;
            p.turn("stave" + i, 84 * g * (float)Math.cos(a), 0, -84 * g * (float)Math.sin(a)).move("stave" + i, 0.3F * g * (float)Math.sin(a), -0.1F * g - 0.25F * gone, 0.3F * g * (float)Math.cos(a));
         }
         p.size("tub", 1 + 0.1F * g, 1 - 0.95F * g, 1 + 0.1F * g).move("tub", 0, -0.7F * g - 0.2F * gone, 0);
         for (int i = 0; i < 3; i++) {
            p.size("hook" + i, 1 - gone, 1 - gone, 1 - gone);
         }
         return;
      }
      switch (act) {
         case FloorMob.SLEEP -> {
            swing = 1.5F * sway;
            claw = -18;
         }
         case FloorMob.WAKE -> {
            float f = hold(t, 2, 6, 12, 20);
            roll = 16 * f * sin(t * 1.3F);
            claw = -18 + 40 * ramp(t, 6, 14);
         }
         case GateE4Dipper.SWING -> {
            float back = hold(t, 0, 14, 17, 22), s = Mth.clamp((t - GateE4Dipper.HAULS) / GateE4Dipper.SWEEPS, 0, 1);
            swing = 38 * back + (s > 0 && s < 1 ? 46 * Mth.cos(s * 3.1416F) * ramp(t, 17, 21) : 0) - 30 * hold(t, 32, 34, 36, 48);
            claw = 44 * hold(t, 4, 14, 32, 40);
         }
         case GateE4Dipper.PLUNGE -> {
            over = ramp(t, 18, GateE4Dipper.OVER + 4);
            claw = 30 * over;
            roll = 7 * over * sin(t * 0.9F) * (1 - ramp(t, 36, 40));
         }
         case GateE4Dipper.LIES -> {
            float up = ramp(t, 34, 43);
            over = 1 - up;
            lies = hold(t, 0, 5, 33, 40);
            claw = 26 * lies * sin(t * 0.6F);
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 14);
            swing = 34 * f;
            roll = 20 * f * sin(t);
         }
         default -> {
         }
      }
      // it turns over about its own middle; the rope stays on the bail
      p.turn("body", swing + 180 * over - 66 * lies, 0, roll).move("body", 0, -1.45F * over + 0.05F * lies, -0.5F * lies).turn("line", swing * 0.12F, 0, roll * 0.12F).move("line", 0, -(0.2F + 1.25F * lies) * over + 0.05F * lies, -0.5F * lies);
      for (int i = 0; i < 3; i++) {
         double a = Math.PI * 2 * i / 3;
         p.turn("hook" + i, -claw * (float)Math.cos(a), 0, claw * (float)Math.sin(a));
      }
   }

   private void wellwisher(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float dying) {
      float id = mob.getId() * 1.3F, breath = sin(age * 0.06F + id), down = 0, nod = 5 + 2 * breath, turn = 4 * sin(age * 0.03F + id), armL = 0, armR = 0, foreL = 0, foreR = 0, lean = 3 * walk;
      boolean coin = true;
      switch (act) {
         case FloorMob.SLEEP -> nod = 26;
         case FloorMob.WAKE -> nod = 26 - 24 * ramp(t, 4, 18);
         case GateE4Wellwisher.TOSS -> {
            float dips = hold(t, 0, 9, 13, 15), up = hold(t, 13, 17, 22, 32);
            armR = 22 * dips - 72 * up;
            foreR = 14 * dips - 34 * up;
            armL = -14 * up;
            nod = 5 + 12 * dips - 36 * up;
            lean = 8 * dips - 7 * up;
            coin = t < GateE4Wellwisher.FLIPS || t > 30;
         }
         case GateE4Wellwisher.SEEP -> {
            down = ramp(t, 1, GateE4Wellwisher.DRAINS) * (1 - ramp(t, GateE4Wellwisher.STANDS, 46));
            nod = 5 + 40 * down;
            armL = armR = 40 * down;
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 14);
            lean = -20 * f;
            nod = -18 * f;
            armL = armR = -34 * f;
         }
         default -> {
         }
      }
      if (dying > 0.0F) {
         // the cloak falls empty and the coin rolls off
         float f = ramp(dying, 0, 0.6F), away = ramp(dying, 0.35F, 1);
         p.turn("head", 34 * f, 0, 0).turn("armR", 30 * f, 0, 0).size("body", 1 + 0.35F * f, 1 - 0.93F * f, 1 + 0.35F * f).size("puddle", 1 + 0.6F * f, 1, 1 + 0.6F * f);
p.hide("coin").turn("drop", 720 * away, 25 * away, 84 * ramp(dying, 0.86F, 1)).move("drop", 0.3F * away, 0.75F * (1 - ramp(dying, 0.1F, 0.4F)) - 0.17F * ramp(dying, 0.86F, 1), 1.5F * away);
         return;
      }
      p.hide("drop");
      if (!coin) {
         p.hide("coin");
      }
      p.size("body", 1 + 0.25F * down, 1 - 0.97F * down, 1 + 0.25F * down).turn("body", lean, 0, 1.5F * breath).size("puddle", 1 + 0.5F * down + 0.04F * breath, 1, 1 + 0.5F * down + 0.04F * breath);
      p.turn("head", nod, turn, 0).turn("armL", armL, 0, 0).turn("armR", armR, 0, 0).turn("foreL", foreL, 0, 0).turn("foreR", foreR, 0, 0);
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9;
         float f = 5 + 5 * sin(age * 0.09F + i * 1.9F + id) + 10 * walk;
         p.turn("hem" + i, -f * (float)Math.cos(a), 0, f * (float)Math.sin(a));
      }
      for (int i = 0; i < 6; i++) {
         p.turn("strand" + i, 6 * sin(age * 0.08F + i * 2.1F), 0, 4 * sin(age * 0.06F + i));
      }
   }

   // ---------------------------------------------------------------- Gulp

   private void gulp(FloorMob mob, DeepArt.Pose p, float age, int act, float t, float walk, float step, float dying) {
      float slow = sin(age * 0.05F), trot = sin(step * 6.2832F * 0.6F), jaw = 2 + 2 * slow, pitch = 0, roll = 2.5F * trot * walk, yaw = 0, up = 0.05F * Math.abs(trot) * walk, back = 0, wide = 1 + 0.012F * slow, high = 1 - 0.012F * slow;
      float armL = 24 * trot * walk, armR = -24 * trot * walk, outL = 0, outR = 0, handL = 0, handR = 0, lid = blink(age), lookX = 10 * sin(age * 0.023F), lookY = 6 * sin(age * 0.031F), cross = 0, tail = 0;
      float sunk = (float)GateE4Gulp.sunk(act, t);
      if (act == GateE4Gulp.COMES || act == GateE4Gulp.ERUPTS) {
         sunk = mob.flag(GateE4Gulp.DOWN) || act == GateE4Gulp.ERUPTS && t < GateE4Gulp.UP ? 1 : 0;
      }
      switch (act) {
         case FloorMob.SLEEP -> lid = 1;
         case FloorMob.WAKE -> {
            float c = t - 22, burst = hold(c, 0, 2, 5, 12);
            up = 0.9F * burst;
            pitch = -34 * burst + 8 * hold(c, 10, 14, 18, 26);
            jaw = 2 + 78 * hold(c, 0, 3, 20, 28);
            armL = armR = -60 * burst;
            outL = outR = 40 * burst;
            cross = 20 * hold(c, 2, 6, 18, 26) * sin(c * 0.9F);
         }
         case GateE4Gulp.SNAP -> {
            float open = hold(t, 0, 13, 15, 18.5F), hit = hold(t, 15, 18, 23, 36);
            jaw = 2 + 66 * open;
            pitch = -20 * open + 13 * hit;
            back = -0.45F * open + 0.75F * hit;
            armL = armR = 20 * open - 26 * hit;
            high = 1 + 0.04F * open - 0.05F * hit;
         }
         case GateE4Gulp.FLOP -> {
            float c = t - GateE4Gulp.HOPS, crouch = hold(t, 0, 10, 14, 17), fly = hold(c, 0, 3, 8, 11), flat = c < 10 ? 0 : hold(c, 10, 12, 27, 38);
            high = 1 - 0.2F * crouch + 0.1F * fly - 0.3F * flat;
            wide = 1 + 0.1F * crouch - 0.06F * fly + 0.2F * flat;
            pitch = 6 * crouch - 26 * hold(c, 0, 3, 5, 8) + 18 * hold(c, 6, 9, 10, 12);
            outL = outR = 62 * fly + 56 * flat;
            armL = armR = -30 * fly;
            jaw = 2 + 26 * fly + 12 * flat;
            lid = Math.max(lid, 0.9F * crouch);
         }
         case GateE4Gulp.DIVE, GateE4Gulp.CHURN -> {
            float hop = hold(t, 1, 6, 8, 13), in = ramp(t, 7, 15);
            up = 0.9F * hop;
            pitch = -22 * hold(t, 0, 4, 5, 8) + 62 * in * (1 - ramp(t, 16, 21));
            armL = armR = -70 * hop;
            back = 0.8F * hop;
            tail = -30 * in;
            jaw = 0;
         }
         case GateE4Gulp.COMES, GateE4Gulp.ERUPTS -> {
            float c = t - (act == GateE4Gulp.ERUPTS || mob.form() < 2 && !this.lower(mob) ? GateE4Gulp.UP : GateE4Gulp.UP_AGAIN), big = act == GateE4Gulp.ERUPTS ? 1.5F : 1;
            if (c < 0 || sunk > 0) {
               lookX = 0;
               lookY = 18;
               lid = 0;
            } else {
               float burst = hold(c, -1, 1, 5, 11), stuck = ramp(c, 7, 13) * (1 - ramp(c, 40 * big, 47 * big)), tug = stuck * sin(c * 0.45F);
               up = 1.5F * big * burst - 1.05F * stuck + 0.12F * tug;
               pitch = -58 * burst - 16 * stuck + 5 * tug;
               jaw = 80 * hold(c, -1, 0, 4, 6) + 14 * stuck;
               armL = armR = -80 * burst - 20 * stuck + 14 * tug;
               outL = 40 * burst + 34 * stuck;
               outR = 40 * burst + 34 * stuck;
               yaw = 9 * tug;
               roll = 6 * stuck * sin(c * 0.31F);
            }
         }
         case GateE4Gulp.CHANGE -> {
            float rear = hold(t, 0, 16, 20, 23), spit = hold(t, 20, 23, 46, 56);
            pitch = -30 * rear + 7 * spit + 2.4F * spit * sin(t * 1.6F);
            jaw = 2 + 16 * rear + 60 * spit + 5 * spit * sin(t * 1.6F);
            wide = 1 + 0.13F * rear - 0.05F * spit;
            high = 1 + 0.10F * rear - 0.03F * spit;
            back = -0.35F * rear + 0.2F * spit;
            armL = armR = 14 * rear - 24 * spit;
            outL = outR = 16 * spit;
         }
         case GateE4Gulp.BREATHES -> {
            float open = hold(t, 2, 18, 68, 71), shut = hold(t, 69, 71, 80, 100), full = hold(t, 60, 71, 88, 101);
            jaw = 2 + 84 * open + 3 * open * sin(t * 0.8F);
            pitch = -10 * open + 12 * shut + 2 * full * sin(t * 0.7F);
            wide = 1 + 0.05F * open * sin(t * 0.8F) + 0.17F * full;
            high = 1 + 0.12F * full;
            armL = armR = -26 * open;
            outL = outR = 26 * open;
            lid = Math.max(lid, 0.7F * shut);
         }
         case GateE4Gulp.DAZED -> {
            int all = mob.flag(GateE4Gulp.BELL) ? GateE4Gulp.BUMPED : GateE4Gulp.JAW;
            float f = ramp(t, 0, 5) * (1 - ramp(t, all - 10, all)), first = hold(t, 0, 2, 5, 12);
            pitch = -14 * f + 9 * f * sin(t * 0.17F) - 14 * first;
            roll = 11 * f * sin(t * 0.13F + 1);
            yaw = 9 * f * sin(t * 0.1F);
            up = -0.35F * f + 0.3F * first;
            jaw = 2 + 30 * f + 6 * f * sin(t * 0.21F);
            outL = outR = 40 * f;
            armL = 16 * f * sin(t * 0.17F);
            armR = 16 * f * sin(t * 0.17F + 2);
            cross = 30 * f;
            lid = 0.35F * f;
         }
         case GateE4Gulp.MOUTHFUL -> {
            float in = 1 - ramp(t, 31, 34), spit = hold(t, 31, 34, 38, 48);
            jaw = 20 * in + 10 * in * sin(t * 0.55F) + 60 * spit;
            wide = 1 + 0.10F * in + 0.04F * in * sin(t * 0.55F);
            high = 1 + 0.05F * in;
            pitch = -16 * in + 12 * spit;
            lid = 0.6F * in;
         }
         case GateE4Gulp.CHOKES, GateLord.TURN -> {
            float sits = hold(t, 0, 8, 46, 66), cough = hold(t, 13, 16, 18, 25) + hold(t, 25, 28, 30, 37) + hold(t, 37, 40, 44, 54);
            pitch = -34 * sits + 24 * cough;
            jaw = 2 + 26 * sits + 44 * cough;
            wide = 1 + 0.16F * sits - 0.12F * cough;
            high = 1 + 0.12F * sits - 0.06F * cough;
            armL = armR = -40 * sits + 20 * cough;
            up = 0.12F * cough;
            cross = 24 * cough;
         }
         case FloorMob.REEL -> {
            float f = hold(t, 0, 3, 8, 14);
            pitch = -16 * f;
            jaw = 2 + 20 * f;
            back = -0.2F * f;
         }
         default -> {
         }
      }
      if (dying > 0.0F) {
         // it hiccups, swells, the clasp springs open; what is left is an empty purse
         float hic = hold(dying, 0, 0.05F, 0.08F, 0.13F) + hold(dying, 0.13F, 0.18F, 0.2F, 0.25F), swell = hold(dying, 0.08F, 0.32F, 0.36F, 0.42F), open = ramp(dying, 0.33F, 0.4F), empty = ramp(dying, 0.42F, 0.95F);
         jaw = 2 + 14 * hic + 88 * open;
         pitch = -10 * hic - 20 * open * (1 - empty);
         wide = 1 + 0.08F * hic + 0.24F * swell + 0.16F * empty;
         high = 1 + 0.05F * hic + 0.26F * swell - 0.82F * empty;
         up = 0.25F * swell;
         armL = armR = -30 * swell;
         outL = outR = 40 * swell + 60 * empty;
         lid = 0.2F * open + 0.8F * empty;
         cross = 30 * swell;
         sunk = 0;
      }
      if (sunk > 0.02F) {
         float s = Math.min(1, sunk * 1.4F), run = act == GateE4Gulp.CHURN ? 1 : act == GateE4Gulp.DIVE ? ramp(t, 18, 26) : 0;
         p.size("wave", s, s * (1 + 0.1F * sin(age * 0.5F)), s * (1 + 0.12F * run)).turn("wave", 0, 0, 2 * sin(age * 0.4F));
         for (int i = 0; i < 14; i++) {
            p.move("w" + i, 0, 0.13F * Math.abs(sin(age * 0.55F + i * 2.1F)), 0).turn("w" + i, 16 * sin(age * 0.5F + i), 0, 14 * sin(age * 0.43F + i * 2));
         }
      } else {
         p.hide("wave");
      }
      p.move("trunk", 0, up - 2.32F * sunk, back).turn("trunk", pitch * (1 - 0.9F * (sunk > 0.98F ? 1 : 0)), yaw, roll).size("trunk", wide, high, wide);
      p.turn("jaw", jaw, 0, 0).turn("armL", armL, 0, outL).turn("armR", armR, 0, -outR).turn("handL", handL - armL * 0.5F, 0, -outL * 0.6F).turn("handR", handR - armR * 0.5F, 0, outR * 0.6F);
      p.turn("legL", -20 * trot * walk, 0, 0).turn("legR", 20 * trot * walk, 0, 0).turn("tail", tail + 6 * slow, 12 * sin(age * 0.07F), 0).turn("tassel", 8 * sin(age * 0.09F), 0, 10 * sin(age * 0.075F));
      this.eyes(p, lookX, lookY, lid, cross);
   }

   private boolean lower(FloorMob mob) {
      return mob.getHealth() < mob.getMaxHealth() * 0.5F;
   }

   /** Twice in a while, quickly. */
   private static float blink(float age) {
      float t = age % 97;
      return hold(t, 0, 2, 3, 6) + hold(t, 11, 13, 14, 17);
   }

   private void eyes(DeepArt.Pose p, float x, float y, float lid, float cross) {
      p.turn("lookL", y, x - cross, 0).turn("lookR", y * 0.6F, x * 0.8F + cross, 0);
      // open: turned up and back over the ball
      p.turn("lidL", -118 * (1 - lid), 0, 0).turn("lidR", -118 * (1 - lid), 0, 0);
   }

   // ---------------------------------------------------------------- things

   @Override
   void pose(FloorProp prop, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int state, float since) {
      boolean told = !DeepBake.shadowPass();
      switch (shape) {
         case "hall" -> {
            float ends = ends();
            p.hide("all" + (1 - (state & 1)));
            if (mood() != 0) {
               float f = mood() == GateE4Well.LORD ? ramp(moodSince(), 2, 18) : 1;
               if (f > 0.97F) {
                  p.hide("heap");
               } else {
                  p.size("heap", 1 + 0.12F * f, 1 - f, 1).move("heap", 0, -0.1F * f, 0);
               }
            }
            float a = 1.1F * sin(age * 0.021F), b = 0.9F * sin(age * 0.017F + 1);
            float lifts = ends < 0 ? 0 : Math.max(0, (float)GateE4Well.water(ends) - 9.6F);
            p.turn("bucket", a * 3, 0, b * 3).move("bucket", 0, lifts, 0);
            if (lifts > 0) {
               float all = GateE4Well.TOP + 6 - 11.6F;
               p.size("rope", 1, Math.max(0.02F, 1 - lifts / all), 1).move("rope", 0, lifts + 11.6F * (lifts / all), 0);
            }
            if (told) {
               this.glow.place(prop.getX(), prop.getY(), prop.getZ(), prop.level().getGameTime() % 1000000L + partial, ends);
               this.glow.look(prop.level(), BlockPos.containing(prop.getX(), prop.getY() + 0.1, prop.getZ()), prop.getId() * 64 + mood());
            }
         }
         case "knobs" -> {
            float open = state == 0 ? 0 : ramp(since, 8, 14), shuts = state == 1 ? hold(since, 40, 42, 43, 46) : 0;
            p.move("up", 0, (state == 0 ? 0 : 0.12F * ramp(since, 0, 10)) - (state == 2 ? 0.05F * since : 0), 0);
            this.eyes(p, state == 0 ? 0 : 40 * sin(since * 0.05F) * ramp(since, 14, 24), 4, 1 - open + shuts, 0);
         }
         case "great" -> {
            if (state == 0) {
               p.hide("crack");
            }
            float f = 0;
            if (state == 1) {
               f = (float)Math.exp(-since * 0.09F);
               p.turn("coin", 5 * f * sin(since * 0.9F), 0, 4 * f * sin(since * 0.7F + 1)).move("coin", 0, 0.22F * f * Math.abs(sin(since * 0.6F)), 0);
            } else if (state == 2) {
               f = ramp(since, 2, 26);
               p.turn("coin", 24 * f, 0, 8 * f).move("coin", 0, 0.5F * hold(since, 0, 4, 6, 14) - 2.4F * f * f, 0);
               if (since > 27) {
                  p.hide("coin");
               }
            } else if (state == 3) {
               f = 1 - ramp(since, 0, 26);
               p.hide("crack").turn("coin", -16 * f, 0, 10 * f).move("coin", 0, -1.8F * f, 0);
            }
         }
         case "falls" -> {
            float left = state - since;
            if (left > 0) {
               p.move("coin", 0, Math.min(46, 0.05F + left * 1.25F + left * left * 0.01F), 0).turn("coin", since * 34, 0, since * 11);
            } else {
               float b = -left, f = 1 - ramp(b, 0, 16);
               p.turn("coin", 34 * f * sin(b * 1.1F), 0, 34 * f * Mth.cos(b * 1.1F)).move("coin", 0, 0.22F * f - 0.14F * ramp(b, 18, 24), 0);
            }
         }
         case "ring" -> {
            p.hide("bit");
            if (told) {
               float ticks = Math.max(1, state / 1000);
               this.glow.circle(prop.getX(), prop.getY(), prop.getZ(), state % 1000 / 10.0, Math.min(1, since / ticks));
            }
         }
         case "whirl" -> {
            float f = ramp(since, 0, 16);
            for (int k = 0; k < 4; k++) {
               p.turn("r" + k, 0, -since * (9 - 1.8F * k) * (0.4F + 0.6F * f), 0).size("r" + k, 1 - 0.12F * f, f, 1 - 0.12F * f);
            }
         }
         case "silver" -> {
            float f = state == 0 ? 0 : ramp(since, 10, 34);
            p.turn("coin", state == 0 ? 0 : 84 * f, state == 0 ? 6 * sin(age * 0.03F) : 900 * (1 - (float)Math.exp(-since * 0.06F)), 0);
         }
         default -> {
         }
      }
   }

   // ---------------------------------------------------------------- the air

   /** Ticks of the ending, or -1. */
   private static float ends() {
      return mood() == GateE4Well.FILLS ? moodSince() : -1;
   }

   /** From 0 down in the well to 1 up in the grass. */
   private static double out() {
      float ends = ends();
      return ends < 0 ? 0.0 : GateE4Well.smooth((GateE4Well.water(ends) - GateE4Well.TOP + 20.0) / 19.0);
   }

   /** How grey the sky is: it rains between two fair weathers. */
   private static double grey() {
      float ends = ends();
      return ends < 0 ? 0.0 : GateE4Well.smooth((ends - GateE4Well.GREY + 10) / 34.0) * (1.0 - GateE4Well.smooth((ends - 372.0) / 62.0));
   }

   @Override
   void sky(GateSky sky) {
      double grey = grey();
      sky.dome(GateSky.mix(0xFF5C7C50, 0xFF4C5C50, grey), GateSky.mix(0xFF86A878, 0xFF6C7C74, grey), GateSky.mix(0xFFE4F2EE, 0xFFA8B4B6, grey), GateSky.mix(0xFF9CD2EC, 0xFF8E9CA2, grey), GateSky.mix(0xFF8CCBEE, 0xFF87959C, grey));
      sky.disc(140, 38, 2.6, (int)(255 * (1 - grey)) << 24 | 0xFFFCE8, 24, (int)(120 * (1 - grey)) << 24 | 0xFFF0C0);
      soft(sky, 40, 62, 8.0, GateSky.mix(0x12FFFFFF, 0x1E5E6C74, grey), 0.12, 5);
      soft(sky, 14, 24, 6.0, GateSky.mix(0x1AFFFFFF, 0x1C788890, grey), 0.09, 9);
      sky.bank(-14, 5.5, 3.0, GateSky.mix(0xFF9CC4B8, 0xFF8C9C9C, grey), 0, 21);
      sky.bank(-14, 3.0, 2.2, GateSky.mix(0xFF7EAE8C, 0xFF748680, grey), 0, 33);
   }

   private static void soft(GateSky sky, double foot, double top, double ragged, int colour, double drift, int seed) {
      for (int i = 0; i < 8; i++) {
         sky.bank(foot + i * 0.9, top + (7 - i) * 1.5, ragged, colour, drift, seed);
      }
   }

   @Override
   int fog() {
      return GateSky.mix(0xFF1B3236, GateSky.mix(0xFFDCEEEA, 0xFFA8B4B6, grey()), out()) & 0xFFFFFF;
   }

   @Override
   float fogNear() {
      return (float)Mth.lerp(out(), 24.0, 60.0);
   }

   @Override
   float fogFar() {
      return (float)Mth.lerp(out(), 150.0, 300.0);
   }

   @Override
   void light(float lit, float sky, Vector3f colours) {
      float out = (float)out(), grey = (float)grey(), day = 1.0F - 0.22F * grey;
      colours.set(Mth.lerp(out, 0.34F + 0.78F * lit, 1.02F * day), Mth.lerp(out, 0.41F + 0.68F * lit, 1.02F * day), Mth.lerp(out, 0.46F + 0.52F * lit, 0.94F * day + 0.02F));
   }
}
