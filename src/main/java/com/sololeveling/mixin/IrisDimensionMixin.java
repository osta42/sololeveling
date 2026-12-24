package com.sololeveling.mixin;

import com.mojang.logging.LogUtils;
import com.sololeveling.FloorPlan;
import com.sololeveling.Pocket;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shader packs paint the overworld's sky, sun and clouds in any world they do not know. On the descent's last floor that
 * put a blue noon behind the Void, so there the pack is told it is in the End: a dark sky, no sun. Not Bliss: its End is
 * a thick blue fog that hides the hanging city and the cathedral, and its own midnight (the descent's fixed time) suits them.
 */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.Iris", remap = false)
public class IrisDimensionMixin {
   @Unique
   private static Object sololeveling$end;
   @Unique
   private static java.lang.reflect.Method sololeveling$name;

   @Unique
   private static boolean sololeveling$foggyEnd() {
      try {
         if (sololeveling$name == null) {
            sololeveling$name = Class.forName("net.irisshaders.iris.Iris").getMethod("getCurrentPackName");
         }
         return String.valueOf(sololeveling$name.invoke(null)).toLowerCase(java.util.Locale.ROOT).contains("bliss");
      } catch (ReflectiveOperationException e) {
         return false;
      }
   }

   @Inject(method = "getCurrentDimension", at = @At("RETURN"), cancellable = true, require = 0, remap = false)
   private static void sololeveling$noNoonBelow(CallbackInfoReturnable<Object> info) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || mc.level == null || !Pocket.is(mc.level) || !FloorPlan.voidAt(Pocket.floorAt(mc.level, mc.player.getBlockX())) || info.getReturnValue() == null || sololeveling$foggyEnd()) {
         return;
      }
      if (sololeveling$end == null) {
         try {
            sololeveling$end = info.getReturnValue().getClass().getConstructor(String.class).newInstance("minecraft:the_end");
         } catch (ReflectiveOperationException e) {
            sololeveling$end = info.getReturnValue();
            LogUtils.getLogger().warn("[solo_leveling] This Iris names its worlds another way; the last floor keeps the shader's own sky", e);
         }
      }
      info.setReturnValue(sololeveling$end);
   }
}
