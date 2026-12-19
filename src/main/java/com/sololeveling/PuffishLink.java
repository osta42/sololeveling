package com.sololeveling;

import java.lang.reflect.Method;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

/**
 * The link to Puffish Skills, when it is installed: the hunter's System level is worth skill points in every skill
 * tree that mod has. The points are set, not added, under the System's own name, so they can never be handed out twice.
 * Read by reflection: nothing here needs Puffish Skills to compile or load.
 */
public final class PuffishLink {
   public static final String MODID = "puffish_skills";
   /** One skill point for every this many System levels. */
   public static final int LEVELS_PER_POINT = 5;
   private static final ResourceLocation SOURCE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "system");
   private static boolean broken;

   private PuffishLink() {
   }

   public static boolean loaded() {
      return !broken && ModList.get().isLoaded(MODID);
   }

   public static int points(int hunterLevel) {
      return hunterLevel / LEVELS_PER_POINT;
   }

   /** Sets the System's share of skill points in every tree. Returns how many trees it reached. */
   public static int sync(ServerPlayer player) {
      // inside a sealed gate the points are left as they are; SealedGates syncs again when the hunter comes out
      if (!loaded() || player instanceof net.neoforged.neoforge.common.util.FakePlayer || SealedGates.inside(player)) {
         return 0;
      }
      try {
         Method categories = Class.forName("net.puffish.skillsmod.api.SkillsAPI").getMethod("streamCategories");
         Method set = Class.forName("net.puffish.skillsmod.api.Category").getMethod("setPointsSilently", ServerPlayer.class, ResourceLocation.class, int.class);
         int points = points(Sys.data(player).level);
         int reached = 0;
         for (Object category : ((Stream<?>)categories.invoke(null)).toList()) {
            set.invoke(category, player, SOURCE, points);
            reached++;
         }
         return reached;
      } catch (ReflectiveOperationException | RuntimeException e) {
         broken = true;
         com.mojang.logging.LogUtils.getLogger().warn("Puffish Skills link turned off: {}", e.toString());
         return 0;
      }
   }
}
