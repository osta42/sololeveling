package com.sololeveling.partymaptrial;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import xaero.common.HudMod;
import xaero.common.minimap.waypoints.Waypoint;
import xaero.hud.minimap.BuiltInHudModules;
import xaero.hud.minimap.waypoint.WaypointColor;
import xaero.map.WorldMap;
import xaero.map.WorldMapSession;

/** What Xaero's two maps draw as tracked players, taken from the lists they draw from. Only loaded with Xaero there. */
final class XaeroEyes {
   private static final ResourceLocation MARKS = ResourceLocation.fromNamespaceAndPath("party_map_trial", "ping");

   private static String line(UUID id, double x, double z, String dim) {
      var info = Minecraft.getInstance().getConnection().getPlayerInfo(id);
      return (info == null ? id.toString() : info.getProfile().getName()) + "@" + Math.round(x) + "," + Math.round(z) + "," + dim;
   }

   static List<String> minimap() {
      List<String> list = new ArrayList<>();
      for (var e : HudMod.INSTANCE.getTrackedPlayerRenderer().getCollector().getElements()) {
         list.add(line(e.getPlayerId(), e.getX(), e.getZ(), e.getDimension().location().getPath()));
      }
      return list;
   }

   static List<String> world() {
      List<String> list = new ArrayList<>();
      WorldMap.trackedPlayerRenderer.getCollector().update(Minecraft.getInstance()); // it does this itself while the map is open
      for (var e : WorldMap.trackedPlayerRenderer.getCollector().getElements()) {
         list.add(line(e.getPlayerId(), e.getX(), e.getZ(), e.getDimension().location().getPath()));
      }
      return list;
   }

   static void open(Minecraft mc) throws ReflectiveOperationException {
      // by name: its parent class is in a jar inside the jar, which the compiler does not see
      var made = Class.forName("xaero.map.gui.GuiMap").getConstructors()[0].newInstance(null, null, WorldMapSession.getCurrentSession().getMapProcessor(), mc.player);
      mc.setScreen((net.minecraft.client.gui.screens.Screen)made);
   }

   /** A mark that is there by itself, as a ping would be: Xaero's own place for other mods' waypoints. */
   static void mark(boolean on, int x, int y, int z) {
      var marks = BuiltInHudModules.MINIMAP.getCurrentSession().getWorldManager().getAutoWorld().getContainer().getThirdPartyWaypointManager().get(MARKS);
      if (on) {
         marks.add("ping", new Waypoint(x, y, z, "Ping", "!", WaypointColor.AQUA));
      } else {
         marks.remove("ping");
      }
   }
}
