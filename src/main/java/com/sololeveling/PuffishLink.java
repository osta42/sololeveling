package com.sololeveling;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The link to Puffish Skills, when it is installed: the System is the one progression (owner, 2026-12-20). Skill Tree's
 * own kill experience is hidden by the {@code one_progression} data pack, so its trees get points only from here: Class
 * Skills one every 7 System levels (13, its limit, by level 91), Weapon Skills one every 15 (6 by level 90), any other
 * tree one every 7. The points are set, not added, under the System's own name, so they can never be handed out twice;
 * when a level brings a new one the System says so.
 * Read by reflection: nothing here needs Puffish Skills to compile or load.
 */
public final class PuffishLink {
   public static final String MODID = "puffish_skills";
   /** One skill point for every this many System levels, by tree. */
   public static final int CLASS_LEVELS = 7;
   public static final int WEAPON_LEVELS = 15;
   public static final int OTHER_LEVELS = 7;
   /** The trees' message kinds: Class Skills, Weapon Skills, any other. */
   public static final int CLASS = 0;
   public static final int WEAPON = 1;
   public static final int OTHER = 2;
   private static final ResourceLocation SOURCE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "system");
   private static boolean broken;

   private PuffishLink() {
   }

   public static boolean loaded() {
      return !broken && ModList.get().isLoaded(MODID);
   }

   /** Which kind of tree a category is, by its name. */
   public static int kind(ResourceLocation category) {
      return switch (category.getPath()) {
         case "class_skills" -> CLASS;
         case "weapon_skills" -> WEAPON;
         default -> OTHER;
      };
   }

   /** The points a tree of this kind gets at this System level. */
   public static int points(int kind, int hunterLevel) {
      return hunterLevel / switch (kind) {
         case CLASS -> CLASS_LEVELS;
         case WEAPON -> WEAPON_LEVELS;
         default -> OTHER_LEVELS;
      };
   }

   /** Sets the System's share of skill points in every tree. Returns how many trees it reached. */
   public static int sync(ServerPlayer player) {
      // inside a sealed gate the points are left as they are; SealedGates syncs again when the hunter comes out
      if (player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         return 0;
      }
      return apply(player, true).size();
   }

   /** What a sync did to one tree: its kind, the points it had from the System and has now, and the points left to spend. */
   public record Change(ResourceLocation category, int kind, int before, int after, int left) {
   }

   /** Sets the points and, if {@code announce}, sends a System message for each tree that gained some. */
   static List<Change> apply(ServerPlayer player, boolean announce) {
      List<Change> changes = new ArrayList<>();
      if (!loaded() || SealedGates.inside(player)) {
         return changes;
      }
      try {
         Class<?> type = Class.forName("net.puffish.skillsmod.api.Category");
         Method categories = Class.forName("net.puffish.skillsmod.api.SkillsAPI").getMethod("streamCategories");
         Method id = type.getMethod("getId");
         Method get = type.getMethod("getPoints", ServerPlayer.class, ResourceLocation.class);
         Method set = type.getMethod("setPointsSilently", ServerPlayer.class, ResourceLocation.class, int.class);
         Method left = type.getMethod("getPointsLeft", ServerPlayer.class);
         int level = Sys.data(player).level;
         for (Object category : ((Stream<?>)categories.invoke(null)).toList()) {
            ResourceLocation name = (ResourceLocation)id.invoke(category);
            int kind = kind(name);
            int before = (Integer)get.invoke(category, player, SOURCE);
            int after = points(kind, level);
            set.invoke(category, player, SOURCE, after);
            Change change = new Change(name, kind, before, after, (Integer)left.invoke(category, player));
            changes.add(change);
            if (announce && after > before && !(player instanceof net.neoforged.neoforge.common.util.FakePlayer)) {
               PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.TREE_POINT, kind, change.left()));
            }
         }
         return changes;
      } catch (ReflectiveOperationException | RuntimeException e) {
         broken = true;
         com.mojang.logging.LogUtils.getLogger().warn("Puffish Skills link turned off: {}", e.toString());
         return changes;
      }
   }

   /** For the self-test: whether a tree still has an experience bar (Skill Tree's are hidden by the pack). */
   static Boolean hasExperience(ResourceLocation category) {
      try {
         Object found = ((java.util.Optional<?>)Class.forName("net.puffish.skillsmod.api.SkillsAPI").getMethod("getCategory", ResourceLocation.class)
            .invoke(null, category)).orElse(null);
         if (found == null) {
            return null;
         }
         return ((java.util.Optional<?>)Class.forName("net.puffish.skillsmod.api.Category").getMethod("getExperience").invoke(found)).isPresent();
      } catch (ReflectiveOperationException | RuntimeException e) {
         return null;
      }
   }
}
