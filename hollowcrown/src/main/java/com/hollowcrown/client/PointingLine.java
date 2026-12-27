package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import com.hollowcrown.Pointing;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.ClientChatReceivedEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The hunter's own side of {@link Pointing}: a setting that leaves the hints out (Mods, Hollow Crown, Config), and behind
 * each line the click that marks the place on Xaero's map, the same as Solo Leveling's raid lines have (RaidMarks there says
 * how Xaero reads it). Without Xaero there is no click, so it never becomes an unknown command.
 */
@EventBusSubscriber(modid = HollowCrown.MODID, value = Dist.CLIENT)
public final class PointingLine {
   private static final String[] XAERO = {"xaerominimap", "xaerominimapfair", "xaerobetterpvp"};
   private static final ModConfigSpec SPEC;
   private static final ModConfigSpec.BooleanValue HINTS;

   static {
      ModConfigSpec.Builder b = new ModConfigSpec.Builder();
      HINTS = b.comment("The System now and then names the nearest place you have not seen.").translation("config.hollow_crown.hints").define("hints", true);
      SPEC = b.build();
   }

   private PointingLine() {
   }

   public static void init(ModContainer mod) {
      mod.registerConfig(ModConfig.Type.CLIENT, SPEC);
      mod.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
   }

   /** The line as this hunter sees it: null if it is a hint and hints are off. */
   public static Component shown(Component message, boolean hints, boolean xaero) {
      if (!(message.getContents() instanceof TranslatableContents line) || !line.getKey().equals(Pointing.HINT) && !line.getKey().equals(Pointing.ROW) || line.getArgs().length < 4) {
         return message;
      }
      if (!hints && line.getKey().equals(Pointing.HINT)) {
         return null;
      }
      MutableComponent out = line.getKey().equals(Pointing.HINT) ? Component.translatable("waste.hollow_crown.system").withColor(0x4FD8FF).append(" ").append(message) : message.copy();
      if (xaero) {
         String name = ((Component) line.getArgs()[0]).getString().replace(":", "^col^").trim(), at = ((Component) line.getArgs()[3]).getString().replace(", ", ":");
         String initial = name.startsWith("The ") || name.startsWith("A ") ? name.substring(name.indexOf(' ') + 1, name.indexOf(' ') + 2) : name.substring(0, 1);
         out.append("  ").append(Component.translatable("waste.hollow_crown.point.mark").withStyle(Style.EMPTY.withColor(0xFFD27A).withBold(true)
               .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/xaero_waypoint_add:" + name + ":" + initial.toUpperCase(java.util.Locale.ROOT) + ":" + at + ":11:false:0:Internal-overworld-waypoints"))
               .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("waste.hollow_crown.point.mark.hover")))));
      }
      return out;
   }

   @SubscribeEvent
   static void onMessage(ClientChatReceivedEvent.System event) {
      boolean xaero = false;
      for (String id : XAERO) {
         xaero |= ModList.get().isLoaded(id);
      }
      Component shown = shown(event.getMessage(), HINTS.get(), xaero);
      if (shown == null) {
         event.setCanceled(true);
      } else if (shown != event.getMessage()) {
         event.setMessage(shown);
      }
   }
}
