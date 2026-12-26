package com.sololeveling;

import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Mob;

/** The Citadel's creatures' own moves (docs/MOB-OVERHAUL.md, section 5; docs/jobs/citadel.md): who has which. */
final class CitadelMoves {
   private static final String LEGEND = "legendary_monsters:", MUTANT = "mutantmonsters:", CATACLYSM = "cataclysm:";
   private static final Map<String, MobJobs.Job> ROOMS = Map.ofEntries(
      Map.entry(MUTANT + "mutant_zombie", CitadelRoomMoves.MUTANT_ZOMBIE),
      Map.entry(MUTANT + "mutant_skeleton", CitadelRoomMoves.MUTANT_SKELETON),
      Map.entry(MUTANT + "mutant_enderman", CitadelRoomMoves.MUTANT_ENDERMAN),
      Map.entry(MUTANT + "mutant_creeper", CitadelRoomMoves.MUTANT_CREEPER),
      Map.entry(LEGEND + "haunted_guard", CitadelRoomMoves.HAUNTED_GUARD),
      Map.entry(LEGEND + "beheaded_knight", CitadelRoomMoves.BEHEADED_KNIGHT),
      Map.entry(LEGEND + "haunted_knight", CitadelRoomMoves.HAUNTED_KNIGHT),
      Map.entry(LEGEND + "resurrected_knight", CitadelRoomMoves.RESURRECTED_KNIGHT),
      Map.entry(LEGEND + "guard", CitadelRoomMoves.GUARD_LINE),
      Map.entry(LEGEND + "knights_armor", CitadelRoomMoves.GUARD_LINE),
      Map.entry(LEGEND + "wandering_eye", CitadelRoomMoves.WANDERING_EYE),
      Map.entry(LEGEND + "fractured", CitadelRoomMoves.FRACTURED_JOB),
      Map.entry(CATACLYSM + "draugr", CitadelRoomMoves.DRAUGR_JOB),
      Map.entry(CATACLYSM + "elite_draugr", CitadelRoomMoves.ELITE_DRAUGR),
      Map.entry(CATACLYSM + "royal_draugr", CitadelRoomMoves.ROYAL_DRAUGR),
      Map.entry(CATACLYSM + "amethyst_crab", CitadelRoomMoves.AMETHYST_CRAB));
   private static final Map<String, MobJobs.Job> BOSSES = Map.of(
      "mowziesmobs:ferrous_wroughtnaut", CitadelBossMoves.WROUGHTNAUT,
      "mowziesmobs:frostmaw", CitadelBossMoves.FROSTMAW,
      CATACLYSM + "ignis", CitadelBossMoves.IGNIS,
      "bosses_of_mass_destruction:void_blossom", CitadelBossMoves.VOID_BLOSSOM,
      LEGEND + "posessed_paladin", CitadelBossMoves.PALADIN_JOB,
      CATACLYSM + "aptrgangr", CitadelBossMoves.APTRGANGR,
      LEGEND + "fractured_apostle", CitadelBossMoves.APOSTLE,
      LEGEND + "withered_abomination", CitadelBossMoves.ABOMINATION,
      CATACLYSM + "maledictus", CitadelBossMoves.MALEDICTUS);

   private CitadelMoves() {
   }

   private static String name(Mob mob) {
      return BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).toString();
   }

   /** This creature's own, or null: then its job's. Guests of the descent's floors keep their job. */
   static MobJobs.Job of(Mob mob) {
      if (CitadelSpoils.boss(mob)) {
         return BOSSES.get(name(mob));
      }
      return mob.getTags().stream().anyMatch(tag -> tag.startsWith(CitadelSpoils.ROOM_TAG)) ? ROOMS.get(name(mob)) : null;
   }

   /** One that covers others with its shield. */
   static boolean guard(Mob mob) {
      return name(mob).equals(LEGEND + "haunted_guard");
   }

   /** One that stands in the line. */
   static boolean line(Mob mob) {
      String name = name(mob);
      return name.equals(LEGEND + "guard") || name.equals(LEGEND + "knights_armor");
   }
}
