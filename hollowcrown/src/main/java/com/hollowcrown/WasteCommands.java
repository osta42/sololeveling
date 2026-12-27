package com.hollowcrown;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Comparator;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * For operators: {@code /hollowcrown waste list}, {@code waste go <place>} and {@code waste return <place>}, which brings a
 * fallen Lord back at once. Places by their names; the list can be asked for one region: {@code waste list valley}.
 */
final class WasteCommands {
   private WasteCommands() {
   }

   static LiteralArgumentBuilder<CommandSourceStack> waste() {
      return Commands.literal("waste")
            .then(Commands.literal("list").executes(c -> list(c, Places.Area.values()))
                  .then(Commands.literal("ash").executes(c -> list(c, Places.Area.ASH))).then(Commands.literal("valley").executes(c -> list(c, Places.Area.VALLEY))))
            .then(Commands.literal("go").then(Commands.argument("place", StringArgumentType.word())
                  .suggests((c, b) -> SharedSuggestionProvider.suggest(all(Places.Area.values()).stream().map(Waste.Site::name), b)).executes(WasteCommands::go)))
            .then(Commands.literal("return").then(Commands.argument("place", StringArgumentType.word())
                  .suggests((c, b) -> SharedSuggestionProvider.suggest(Places.ALL.stream().filter(s -> s.lord() != null).map(s -> s.name), b)).executes(WasteCommands::back)));
   }

   private static MutableComponent name(String place) {
      return Component.translatable("place.hollow_crown." + place);
   }

   private static List<Waste.Site> all(Places.Area... areas) {
      return java.util.Arrays.stream(areas).flatMap(a -> Places.sites(a).stream()).toList();
   }

   private static int list(CommandContext<CommandSourceStack> c, Places.Area... areas) {
      ServerLevel level = c.getSource().getServer().overworld();
      List<Waste.Site> all = all(areas).stream().sorted(Comparator.comparing(Waste.Site::name)).toList();
      c.getSource().sendSuccess(() -> Component.translatable("command.hollow_crown.waste.list", all.size()).withStyle(ChatFormatting.GOLD), false);
      for (Waste.Site s : all) {
         MutableComponent line = name(s.name()).withStyle(style -> style.withColor(ChatFormatting.AQUA)
               .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/hollowcrown waste go " + s.name()))
               .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("command.hollow_crown.waste.click", s.name()))));
         line.append(Component.literal("  " + s.name() + "  " + s.x() + ", " + s.z()).withStyle(ChatFormatting.GRAY));
         WasteSite own = Places.of(s.name());
         if (own != null && own.lord() != null) {
            long away = LordGround.away(level, own);
            line.append(Component.literal("  ")).append((away > 0 ? Component.translatable("command.hollow_crown.waste.away", away / 1200 + 1)
                  : Component.translatable(LordGround.may(level, own) ? "command.hollow_crown.waste.there" : "command.hollow_crown.waste.waits")).withStyle(ChatFormatting.RED));
         }
         c.getSource().sendSuccess(() -> line, false);
      }
      c.getSource().sendSuccess(() -> Component.translatable("command.hollow_crown.waste.planned", (int) java.util.Arrays.stream(Places.PLAN).filter(r -> List.of(areas).contains(r.area()) && Places.of(r.name()) == null).count())
            .withStyle(ChatFormatting.DARK_GRAY), false);
      return all.size();
   }

   private static int go(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = c.getSource().getPlayerOrException();
      ServerLevel level = c.getSource().getServer().overworld();
      String place = StringArgumentType.getString(c, "place");
      Waste.Site site = Places.site(place);
      if (site == null || !WasteHostiles.ours(level)) {
         c.getSource().sendFailure(Component.translatable("command.hollow_crown.waste.none", place));
         return 0;
      }
      double[] at = before(site);
      int x = (int) Math.floor(at[0]), z = (int) Math.floor(at[1]);
      level.getChunk(x >> 4, z >> 4); // made now if it is new, so that the height is the real one
      double y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 0.1;
      player.teleportTo(level, x + 0.5, y, z + 0.5, (float) Math.toDegrees(Math.atan2(site.z() - z, site.x() - x)) - 90, -4);
      c.getSource().sendSuccess(() -> Component.translatable("command.hollow_crown.waste.go", name(place), site.x(), site.z()), false);
      return 1;
   }

   /** Where a visitor is set down: a little outside, on the side of the castle, from where the wasteland is walked. */
   static double[] before(Waste.Site site) {
      double r = Math.hypot(site.x(), site.z()), out = site.reach() + 14;
      return new double[] {site.x() - site.x() / r * out, site.z() - site.z() / r * out};
   }

   private static int back(CommandContext<CommandSourceStack> c) {
      String place = StringArgumentType.getString(c, "place");
      WasteSite site = Places.of(place);
      if (site == null || site.lord() == null) {
         c.getSource().sendFailure(Component.translatable("command.hollow_crown.waste.none", place));
         return 0;
      }
      LordGround.State.of(c.getSource().getServer().overworld(), site.area).back(place, 0);
      c.getSource().sendSuccess(() -> Component.translatable("command.hollow_crown.waste.back", name(place)), true);
      return 1;
   }
}
