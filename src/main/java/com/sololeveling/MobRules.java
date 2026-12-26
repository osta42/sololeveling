package com.sololeveling;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Switches for the mob overhaul (docs/MOB-OVERHAUL.md): each part can be turned off on its own. */
public final class MobRules {
   public static final ModConfigSpec SPEC;
   private static final ModConfigSpec.BooleanValue TARGETS, THROW_BACK, HITS_COUNT, WOUNDS, GRABS, JOBS, CITADEL;

   static {
      ModConfigSpec.Builder b = new ModConfigSpec.Builder();
      TARGETS = b.comment("Creatures choose again whom they attack, so the whole party is in the fight").define("mobs.targets", true);
      THROW_BACK = b.comment("Blows throw hunters farther; knockback resistance counts for half").define("mobs.throw_back", true);
      HITS_COUNT = b.comment("A small hit no longer protects from a big one right after it").define("mobs.hits_count", true);
      WOUNDS = b.comment("Bleeding, rot, venom, burns, frost, unmoored and dents").define("mobs.wounds", true);
      GRABS = b.comment("Creatures may seize and throw hunters").define("mobs.grabs", true);
      JOBS = b.comment("Creatures of other mods get a special move by their job, from level 25 on").define("mobs.jobs", true);
      CITADEL = b.comment("The Citadel's creatures get moves of their own").define("mobs.citadel_moves", true);
      SPEC = b.build();
   }

   private MobRules() {
   }

   private static boolean on(ModConfigSpec.BooleanValue value) {
      return !SPEC.isLoaded() || value.get();
   }

   public static boolean targets() {
      return on(TARGETS);
   }

   public static boolean throwBack() {
      return on(THROW_BACK);
   }

   public static boolean hitsCount() {
      return on(HITS_COUNT);
   }

   public static boolean wounds() {
      return on(WOUNDS);
   }

   public static boolean grabs() {
      return on(GRABS);
   }

   public static boolean jobs() {
      return on(JOBS);
   }

   public static boolean citadel() {
      return on(CITADEL);
   }
}
