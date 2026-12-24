package com.sololeveling.client;
final class Floor13Art extends FloorArt {
   @Override void light(float lit, float sky, org.joml.Vector3f c) { c.set(0.22F + 1.0F * lit, 0.215F + 0.95F * lit, 0.22F + 0.78F * lit); }
}
