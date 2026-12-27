package com.sololeveling.partymaptrial;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** In each of the two games: writes down whom this player's own maps show, and does what the director asks. */
public final class Eyes {
   private static final String WHO = System.getProperty("partymap.trial", "");
   private static final Path BUS = Path.of(System.getProperty("partymap.bus", "."));
   private static final boolean XAERO = ModList.get().isLoaded("xaerominimap") && ModList.get().isLoaded("xaeroworldmap");
   /** Everyone either map has shown since the last "forget". */
   private static final TreeSet<String> EVER = new TreeSet<>();
   private static int title, next = 1;
   private static boolean started;
   private static String trouble = "";

   @SubscribeEvent
   public static void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (!started) {
         if (mc.getOverlay() == null && mc.level == null && ++title > 60 && (!WHO.equals("guest") || Files.exists(BUS.resolve("open")))) {
            started = true;
            mc.options.pauseOnLostFocus = false;
            mc.options.renderDistance().set(8);
            mc.options.framerateLimit().set(30);
            mc.options.guiScale().set(2);
            mc.getWindow().setWindowed(1280, 720);
            mc.resizeDisplay();
            if (WHO.equals("guest")) {
               String at = "localhost:" + Director.PORT;
               ConnectScreen.startConnecting(new TitleScreen(), mc, ServerAddress.parseString(at), new ServerData("trial", at, ServerData.Type.OTHER), false, null);
            } else {
               LevelSettings settings = new LevelSettings("map", GameType.SURVIVAL, false, Difficulty.NORMAL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
               mc.createWorldOpenFlows().createFreshLevel("map-" + System.currentTimeMillis(), settings, new WorldOptions(1L, false, false),
                  r -> r.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
            }
         }
         return;
      }
      Path cmd = BUS.resolve(WHO + ".cmd." + next);
      if (Files.exists(cmd)) {
         try {
            next++;
            act(mc, Files.readString(cmd).trim().split(" "));
         } catch (Throwable e) {
            trouble = e.toString();
            Trial.LOG.error("[party map trial] " + WHO + " cannot do it", e);
         }
      }
      tell(mc);
   }

   private static void act(Minecraft mc, String[] a) throws Exception {
      switch (a[0]) {
         case "shot" -> Screenshot.grab(mc.gameDirectory, "map-" + a[1] + "-" + WHO + ".png", mc.getMainRenderTarget(), msg -> {
         });
         case "map" -> XaeroEyes.open(mc);
         case "wheel" -> mc.screen.mouseScrolled(mc.getWindow().getGuiScaledWidth() / 2.0, mc.getWindow().getGuiScaledHeight() / 2.0, 0, Integer.parseInt(a[1]));
         case "close" -> mc.setScreen(null);
         case "forget" -> EVER.clear();
         case "mark" -> XaeroEyes.mark(true, Integer.parseInt(a[1]), Integer.parseInt(a[2]), Integer.parseInt(a[3]));
         case "unmark" -> XaeroEyes.mark(false, 0, 0, 0);
         case "quit" -> mc.stop();
         default -> throw new IllegalArgumentException(a[0]);
      }
   }

   private static void tell(Minecraft mc) {
      Map<String, String> s = new LinkedHashMap<>();
      s.put("done", "" + (next - 1));
      s.put("in", "" + (mc.level != null && mc.player != null));
      s.put("partymap", "" + ModList.get().isLoaded("party_map"));
      s.put("xaero", "" + XAERO);
      if (mc.level != null && mc.player != null) {
         s.put("dim", mc.level.dimension().location().getPath());
         if (XAERO) {
            try {
               List<String> mini = XaeroEyes.minimap(), world = XaeroEyes.world();
               s.put("mini", String.join(";", mini));
               s.put("world", String.join(";", world));
               for (String one : mini) {
                  EVER.add("mini:" + one.split("@")[0]);
               }
               for (String one : world) {
                  EVER.add("world:" + one.split("@")[0]);
               }
            } catch (Throwable e) {
               trouble = "eyes " + e;
            }
         }
         s.put("ever", String.join(";", EVER));
      }
      s.put("trouble", trouble);
      try {
         Path tmp = BUS.resolve(WHO + ".tmp");
         Files.writeString(tmp, s.entrySet().stream().map(e -> e.getKey() + "=" + e.getValue()).collect(Collectors.joining("\n")));
         Files.move(tmp, BUS.resolve(WHO + ".state"), StandardCopyOption.REPLACE_EXISTING);
      } catch (Exception e) {
         // the director is reading it: again in a moment
      }
   }
}
