package com.sololeveling.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.sololeveling.Net;
import com.sololeveling.SoloLeveling;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.network.event.RegisterClientPayloadHandlersEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;

/** Client entry point: the status key (K), the HUD layer and the System message handler. */
@Mod(value = SoloLeveling.MODID, dist = Dist.CLIENT)
public class SoloLevelingClient {
   public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Identifier.fromNamespaceAndPath(SoloLeveling.MODID, "system"));
   public static final KeyMapping STATUS = new KeyMapping(
      "key.solo_leveling.status", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, InputConstants.KEY_K, CATEGORY
   );

   public SoloLevelingClient(IEventBus modBus) {
      modBus.addListener(RegisterKeyMappingsEvent.class, event -> {
         event.registerCategory(CATEGORY);
         event.register(STATUS);
      });
      modBus.addListener(RegisterGuiLayersEvent.class,
         event -> event.registerAboveAll(Identifier.fromNamespaceAndPath(SoloLeveling.MODID, "system"), SystemHud::render));
      modBus.addListener(RegisterClientPayloadHandlersEvent.class,
         event -> event.register(Net.SystemMessage.TYPE, (payload, context) -> SystemHud.onMessage(payload)));
      NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
         Minecraft mc = Minecraft.getInstance();
         while (STATUS.consumeClick()) {
            if (mc.player != null && mc.gui.screen() == null) {
               mc.gui.setScreen(new StatusScreen());
            }
         }
      });
      // messages from one world must not play in the next
      NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> SystemHud.clear());
      if (Boolean.getBoolean("sololeveling.clienttest")) {
         NeoForge.EVENT_BUS.register(new ClientSelfTest());
      }
   }
}
