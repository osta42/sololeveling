package com.sololeveling.mixin;

import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Threateningly Mobs draws two bars of its own, past the game's boss bars. Those bosses have the System's bar (CitadelSpoils.NO_BAR). */
@Pseudo
@Mixin(targets = {"net.mcreator.threateninglymobs.SaintbossBar", "net.mcreator.threateninglymobs.SaintbossBar2"}, remap = false)
public class SaintBarMixin {
   @Inject(method = "onRenderOverlay", at = @At("HEAD"), cancellable = true, require = 0)
   private static void solo_leveling$noOwnBar(RenderGuiLayerEvent.Post event, CallbackInfo info) {
      info.cancel();
   }
}
