// Only names and signatures, written by hand for the compiler: none of it is Xaero's code, and none of it goes into our jar (build.gradle).
package xaero.common;

public abstract class HudMod {
   public static HudMod INSTANCE;

   public xaero.hud.minimap.Minimap getMinimap() {
      throw new AssertionError();
   }
}
