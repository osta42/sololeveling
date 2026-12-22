package com.sololeveling.client;

import java.lang.reflect.Method;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

/**
 * Where Xaero's minimap ends, so the HUD's left column can start below it (owner, 2026-12-21: "Trackers below the map").
 *
 * <p>Xaero's Minimap has no API to compile against and its licence does not allow changing it, so its own public methods
 * are called by name (read from 26.6.0 for 1.21.1): {@code HudSession.getCurrentSession().getHudMod().getHud()
 * .getModuleManager().get(xaerominimap:minimap).getCurrentSession()}, then {@code isActive}, {@code getEffectiveX},
 * {@code getEffectiveY}, {@code getWidth} and {@code getHeight} with the GUI scale. If any of that is missing (another
 * version, no minimap) the column stays where it was.
 */
final class MinimapSpace {
   /** Room for the minimap's own line of coordinates under the map. */
   private static final int INFO = 16;
   /** The left column's own top without a minimap. */
   static final int TOP = 28;
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final ResourceLocation MODULE = ResourceLocation.fromNamespaceAndPath("xaerominimap", "minimap");
   private static boolean broken;
   private static long checkedAt = -1000L;
   private static int cached = TOP;
   /** Set by the self-test to stand in for a minimap: the y its box ends at, or -1 for none. */
   static int forcedBottom = -1;

   private MinimapSpace() {
   }

   /** The y the left column starts at: its usual top, or just under a minimap that sits in the top left corner. */
   static int top(Minecraft mc) {
      if (forcedBottom >= 0) {
         return Math.max(TOP, forcedBottom + INFO);
      }
      if (broken || mc.level == null) {
         return TOP;
      }
      long now = mc.level.getGameTime();
      if (Math.abs(now - checkedAt) >= 10L) {
         checkedAt = now;
         cached = measure(mc);
      }
      return cached;
   }

   private static int measure(Minecraft mc) {
      boolean there = false;
      for (String id : RaidMarks.XAERO) {
         there |= ModList.get().isLoaded(id);
      }
      if (!there) {
         broken = true;
         return TOP;
      }
      try {
         Object session = Class.forName("xaero.hud.HudSession").getMethod("getCurrentSession").invoke(null);
         if (session == null) {
            return TOP;
         }
         Object mod = call(session, "getHudMod");
         Object manager = call(call(mod, "getHud"), "getModuleManager");
         Object module = manager.getClass().getMethod("get", ResourceLocation.class).invoke(manager, MODULE);
         Object map = module == null ? null : call(module, "getCurrentSession");
         if (map == null || !(Boolean) call(map, "isActive")) {
            return TOP;
         }
         double scale = mc.getWindow().getGuiScale();
         int width = mc.getWindow().getGuiScaledWidth(), height = mc.getWindow().getGuiScaledHeight();
         int w = (Integer) map.getClass().getMethod("getWidth", double.class).invoke(map, scale);
         int h = (Integer) map.getClass().getMethod("getHeight", double.class).invoke(map, scale);
         int x = (Integer) map.getClass().getMethod("getEffectiveX", int.class, double.class).invoke(map, width, scale);
         int y = (Integer) map.getClass().getMethod("getEffectiveY", int.class, double.class).invoke(map, height, scale);
         // only a map in the top left corner is in the column's way
         if (x > 160 || y > TOP + 80 || w <= 0 || h <= 0) {
            return TOP;
         }
         return Math.max(TOP, Math.min(height / 2, y + h + INFO));
      } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
         broken = true;
         LOG.warn("[solo_leveling] Xaero's minimap could not be measured; the HUD's left column keeps its place", e);
         return TOP;
      }
   }

   private static Object call(Object target, String name) throws ReflectiveOperationException {
      Method method = target.getClass().getMethod(name);
      return method.invoke(target);
   }
}
