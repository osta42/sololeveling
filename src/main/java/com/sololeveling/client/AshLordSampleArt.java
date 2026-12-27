package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.GateLord;

/** How {@link com.sololeveling.AshLordSample} moves. */
final class AshLordSampleArt extends FloorArt {
   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * 30.0F * walk, up = act >= FloorMob.FIRST && act != GateLord.TURN ? hold(t, 0, 10, 16, 24) : 0.0F;
      float low = act == FloorMob.SLEEP ? 1.0F : act == FloorMob.WAKE ? 1.0F - hold(t, 0, 40, 60, 80) : 0.0F;
      p.turn("legL", swing, 0, 0).turn("legR", -swing, 0, 0);
      p.turn("armR", -swing * 0.6F - 140.0F * up, 0, 0).turn("armL", swing * 0.6F, 0, 0).turn("body", 80.0F * dying + 25.0F * low, 0, 0).turn("head", 30.0F * low, 0, 0);
   }
}
