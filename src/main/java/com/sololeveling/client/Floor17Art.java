package com.sololeveling.client;
import org.joml.Vector3f;
final class Floor17Art extends FloorArt {
   int fog() { return 0x241a20; }
   float fogNear() { return 70; }
   float fogFar() { return 260; }
   void light(float lit, float sky, Vector3f colours) { colours.set(0.37F + 0.92F * lit, 0.335F + 0.80F * lit, 0.385F + 0.78F * lit); }
}
