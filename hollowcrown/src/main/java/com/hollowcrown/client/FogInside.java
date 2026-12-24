package com.hollowcrown.client;

import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

/** What a hunter sees while inside the fog wall. FogRender calls it; looks only, the rules are FogWall's. */
final class FogInside {
   private FogInside() {
   }

   /** How far one sees at full depth in the fog, in blocks. */
   static float sight(float partial) {
      return 11.0F;
   }

   /** After the wall's own sheets: `within` is how deep the camera is, 0 to 1; `strength` falls to 0 as the fog lifts. */
   static void draw(RenderLevelStageEvent event, float partial, float within, float strength) {
   }
}
