package com.sololeveling.client;

import com.sololeveling.Net;
import com.sololeveling.Raids;
import com.sololeveling.Rank;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.neoforged.fml.ModList;

/**
 * Raid markers (owner's form, 2026-12-18: "clickable chat waypoint for Xaero's"). When the System tells a hunter about
 * a raid, a System line goes into chat with the raid, its rank and its coordinates (click to copy). With Xaero's
 * Minimap installed the line ends in a [MARK ON MAP] click that runs Xaero's own add-waypoint text, the same one its
 * "[Add]" link on a shared waypoint runs; Xaero catches it on the client before it is sent, so the server never sees
 * it. Nothing of Xaero's is compiled against or changed (its licence forbids changes). Without Xaero the click is left
 * out, so it can never become an unknown command.
 *
 * <p>Format, read from Xaero's Minimap 26.6.0 for 1.21.1 ({@code WaypointSharingHandler}): {@code
 * /xaero_waypoint_add:name:initials:x:y:z:colour:false:0:Internal-<dimension>-waypoints}, where a ':' inside a name is
 * written {@code ^col^}, the colour is a chat colour index 0 to 15 and the dimension is Xaero's folder name for it.
 */
public final class RaidMarks {
   /** Xaero's Minimap and its fair-play builds. */
   static final String[] XAERO = {"xaerominimap", "xaerominimapfair", "xaerobetterpvp"};
   /** A Xaero colour (chat colour index) per rank, E to S: grey, green, aqua, blue, light purple, gold. */
   static final int[] COLOUR = {7, 10, 11, 9, 13, 6};
   private static Boolean xaero;

   private RaidMarks() {
   }

   public static boolean xaero() {
      if (xaero == null) {
         boolean found = false;
         for (String id : XAERO) {
            found |= ModList.get() != null && ModList.get().isLoaded(id);
         }
         xaero = found;
      }
      return xaero;
   }

   /** Xaero's folder name for a dimension: overworld, the_nether, the_end, else dim%namespace$path. */
   public static String xaeroDimension(String dimension) {
      ResourceLocation id = ResourceLocation.tryParse(dimension);
      if (id == null || id.equals(ResourceLocation.withDefaultNamespace("overworld"))) {
         return "overworld";
      }
      if (id.equals(ResourceLocation.withDefaultNamespace("the_nether"))) {
         return "the_nether";
      }
      if (id.equals(ResourceLocation.withDefaultNamespace("the_end"))) {
         return "the_end";
      }
      return "dim%" + id.getNamespace() + "$" + id.getPath().replace('/', '%');
   }

   /** The text Xaero's [Add] link runs, for this place. */
   public static String xaeroCommand(String name, Rank rank, String dimension, int x, int y, int z) {
      return xaeroCommand(name, rank.name(), COLOUR[Math.clamp(rank.ordinal(), 0, COLOUR.length - 1)], dimension, x, y, z);
   }

   static String xaeroCommand(String name, String initials, int colour, String dimension, int x, int y, int z) {
      String safe = name.replace(":", "^col^").trim();
      if (safe.isEmpty()) {
         safe = "Raid";
      }
      return "/xaero_waypoint_add:" + safe + ":" + initials + ":" + x + ":" + y + ":" + z + ":" + colour + ":false:0:Internal-" + xaeroDimension(dimension) + "-waypoints";
   }

   /** The System's chat line for a party member's ping: who, what, the coordinates (click to copy) and, with Xaero, the map click. */
   static MutableComponent ping(Net.Marks.Ping ping, String dimension, boolean withXaero) {
      int x = Mth.floor(ping.x()), y = Mth.floor(ping.y()), z = Mth.floor(ping.z()), kind = Math.clamp(ping.kind(), 0, 2);
      MutableComponent line = Component.translatable("mark.solo_leveling.system").withColor(0x4FD8FF).append(Component.literal(" "))
         .append(Component.translatable("mark.solo_leveling.ping." + kind, Component.literal(ping.name()).withColor(0xFFFFFF), coords(x, y, z))
            .withColor(MarkHud.color(kind) & 0xFFFFFF));
      return withXaero ? line.append(Component.literal("  ")).append(add(xaeroCommand(ping.name(), "!", new int[] {11, 12, 6}[kind], dimension, x, y, z))) : line;
   }

   private static MutableComponent coords(int x, int y, int z) {
      return Component.literal(x + ", " + y + ", " + z).withStyle(Style.EMPTY.withColor(0xBFEFFF).withUnderlined(true)
         .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, x + " " + y + " " + z))
         .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("mark.solo_leveling.copy"))));
   }

   private static MutableComponent add(String command) {
      return Component.translatable("mark.solo_leveling.add").withStyle(Style.EMPTY.withColor(0xFFD27A).withBold(true)
         .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command))
         .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("mark.solo_leveling.add.hover"))));
   }

   /** The System's chat line for a raid at this place; withXaero adds the map click. */
   public static MutableComponent line(String id, String dimension, int x, int y, int z, int rankIndex, boolean withXaero) {
      Rank rank = PartyClient.rank(rankIndex);
      String name = Raids.title(id).getString();
      MutableComponent coords = coords(x, y, z);
      MutableComponent line = Component.translatable("mark.solo_leveling.system").withColor(0x4FD8FF)
         .append(Component.literal(" "))
         .append(Component.translatable("mark.solo_leveling.raid", Component.literal(rank.name()).withColor(rank.color & 0xFFFFFF),
            Component.literal(name).withColor(0xFFFFFF), coords).withColor(0xA8C8DC));
      if (!"minecraft:overworld".equals(dimension)) {
         line.append(Component.literal(" ")).append(Component.literal("(" + dimensionName(dimension) + ")").withStyle(ChatFormatting.DARK_GRAY));
      }
      if (withXaero) {
         line.append(Component.literal("  ")).append(add(xaeroCommand(name, rank, dimension, x, y, z)));
      }
      return line;
   }

   /** The server found a raid for this hunter: into chat it goes. */
   public static void onMark(Net.Mark mark) {
      post(mark.id(), mark.dimension(), mark.x(), mark.y(), mark.z(), mark.rank());
   }

   /** Writes the line into this client's chat. Also used by the entrance panel's map button. */
   public static void post(String id, String dimension, int x, int y, int z, int rank) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.gui != null) {
         mc.gui.getChat().addMessage(line(id, dimension.isEmpty() ? "minecraft:overworld" : dimension.toLowerCase(Locale.ROOT), x, y, z, rank, xaero()));
      }
   }

   /** "minecraft:the_nether" as "The Nether": a readable name for chat, since dimensions have no translation of their own. */
   static String dimensionName(String dimension) {
      String path = dimension.substring(dimension.indexOf(':') + 1);
      StringBuilder out = new StringBuilder();
      for (String word : path.split("[_/]")) {
         if (!word.isEmpty()) {
            out.append(out.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
         }
      }
      return out.toString();
   }
}
