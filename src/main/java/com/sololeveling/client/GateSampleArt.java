package com.sololeveling.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sololeveling.FloorMob;
import com.sololeveling.GateLord;

/** How {@link com.sololeveling.GateSample} moves, and an evening sky: what a gate's art is made of. */
final class GateSampleArt extends FloorArt {
   @Override
   void pose(FloorMob mob, String shape, DeepArt.Pose p, PoseStack stack, float partial, float age, int act, float t, float walk, float step, float dying) {
      float swing = sin(step * 6.2832F) * 30.0F * walk;
      p.turn("legL", swing, 0, 0).turn("legR", -swing, 0, 0);
      float up = act >= FloorMob.FIRST && act != GateLord.TURN ? hold(t, 0, 10, 13, 20) : 0.0F;
      p.turn("armR", -swing * 0.6F - 140.0F * up, 0, 0).turn("armL", swing * 0.6F, 0, 0).turn("body", 80.0F * dying, 0, 0);
   }

   @Override
   void sky(GateSky sky) {
      sky.dome(0x2A2030, 0x4A3040, 0xF0B070, 0x6A6AA0, 0x20284A);
      sky.disc(180, 7, 5, 0xFFFFF0C0, 9, 0x90FFC060);
      sky.bank(-6, 3, 4, 0xC0403048, 0.05, 3);
   }

   @Override
   int fog() {
      return 0xB08868;
   }

   @Override
   void light(float lit, float sky, org.joml.Vector3f colours) {
      colours.set(0.62F + 0.5F * lit, 0.52F + 0.45F * lit, 0.46F + 0.35F * lit);
   }
}
