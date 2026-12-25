package com.sololeveling.mixin;

import com.sololeveling.client.BossBars;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Every boss bar is drawn by the System before any mod is asked (owner, 2026-12-25: "disable the mod boss bar and only use the system boss bar").
 * Listening first is not enough: Legendary Monsters and Mowzie's Mobs listen first too, and drew their own. The question still
 * goes out, already answered, for the mods that only want to know where a bar is (Jade, Xaero's map).
 */
@Mixin(value = ClientHooks.class, remap = false)
public class ClientHooksMixin {
   @ModifyArg(method = "onCustomizeBossEventProgress", at = @At(value = "INVOKE",
      target = "Lnet/neoforged/bus/api/IEventBus;post(Lnet/neoforged/bus/api/Event;)Lnet/neoforged/bus/api/Event;"), index = 0)
   private static Event solo_leveling$claimBar(Event event) {
      if (event instanceof CustomizeGuiOverlayEvent.BossEventProgress bar) {
         BossBars.onBar(bar);
      }
      return event;
   }
}
