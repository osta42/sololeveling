package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 15, the Bleeding Pens (docs/floors/15-bleeding-pens.md): drakes bled for the king under a painted sky, and the
 * Broodmother who wants her eggs back. The place is {@link Floor15Hall}, the fight {@link Floor15Fight}.
 */
public final class Floor15 extends FloorPlan {
   static DeferredHolder<EntityType<?>, EntityType<Floor15Mobs.Eyas>> eyas;
   static DeferredHolder<EntityType<?>, EntityType<Floor15Mobs.Tapped>> tapped;
   static DeferredHolder<EntityType<?>, EntityType<Floor15Mobs.Beater>> beater;
   static DeferredHolder<EntityType<?>, EntityType<Floor15Mother>> mother;
   /** Where the Broodmother can be struck besides her body. Drawn by nothing. */
   public static DeferredHolder<EntityType<?>, EntityType<Floor15Part>> PART;

   public Floor15() {
      super(15);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-Floor15Hall.X, Floor15Hall.LOW, -Floor15Hall.X, Floor15Hall.X, Floor15Hall.HIGH, Floor15Hall.X);
   }

   @Override
   public int sight() {
      return 10;
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 8, 66);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, Floor15Hall.M);
   }

   @Override
   protected void build(FloorCanvas c) {
      Floor15Hall.build(c);
   }

   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "mother", "tapped", "beater", "eyas", "hung", "bollard0", "bollard1", "tap", "chain", "post", "cradles", "canvas", "bench", "slabs", "crack", "north", "south", "shade", "ember");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor15Shapes.make(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "mother" -> 48.0;
         case "chain", "slabs", "crack" -> 70.0;
         case "post" -> 26.0;
         default -> super.reach(shape);
      };
   }

   @Override
   public List<View> views() {
      int m = Floor15Hall.M;
      return List.of(
         new View("lift", 0, 8.5, 66, 180, -3),
         new View("rail", 0, 8.5, 38, 180, 4),
         new View("sky", 0, 0.5, 24, 180, -38),
         new View("high", 0, 50, 18, 180, 52),
         new View("grooves", -31, 0.5, -43, -40, 14),
         new View("eggs", 0, 0.5, -40, 180, -2),
         new View("brood", -40, 0.5, -64, -90, -2),
         new View("mews", -51, 0.5, 34, 180, -6),
         new View("mews_east", 51, 0.5, 34, 180, -6),
         new View("hung", -53, 0.5, -30, 60, -6),
         new View("walk", -50, 0.5, 42, -90, -4),
         new View("stairs", -36, 0.5, 58, -100, -8),
         new View("bench", 50, 0.5, 25, 120, 16),
         new View("bollard", 18, 0.5, 8, -45, 2),
         new View("eyas_asleep", -51, 0.5, 20, 180, 12, 30, "eyas", 1), new View("eyas_nip", -51, 0.5, 20, 180, 10, 11, "eyas", Floor15Mobs.NIP), new View("eyas_hop", -51, 0.5, 20, 180, 10, 16, "eyas", Floor15Mobs.HOP),
         new View("eyas_rolls", -51, 0.5, 20, 180, 12, 40, "eyas", Floor15Mobs.HOP), new View("eyas_call", -51, 0.5, 20, 180, 10, 14, "eyas", Floor15Mobs.CALL),
         new View("eyas_pull", -51, 0.5, 20, 180, 10, 16, "eyas", Floor15Mobs.PULL), new View("eyas_tugs", -51, 0.5, 20, 180, 10, 14, "eyas", Floor15Mobs.LATCH), new View("eyas_perch", -51, 0.5, 20, 180, 10, 28, "eyas", Floor15Mobs.PERCH),
         new View("tapped_leak", -51, 0.5, 20, 180, -2, 28, "tapped", Floor15Mobs.LEAK), new View("tapped_swing", -51, 0.5, 20, 180, -2, 30, "tapped", Floor15Mobs.SWING),
         new View("beater_snatch", 13, 0.5, -64, 90, -6, 18, "beater", Floor15Mobs.SNATCH), new View("beater_carry", 13, 0.5, -64, 90, -6, 24, "beater", Floor15Mobs.CARRY), new View("beater_over", 13, 0.5, -64, 90, -6, 28, "beater", Floor15Mobs.OVER),
         new View("her_lash", 0, 0.5, 26, 180, -8, 26, "mother", Floor15Mother.LASH), new View("her_whirl", 0, 0.5, 26, 180, -8, 14, "mother", Floor15Mother.WHIRL),
         new View("tapped", -51, 0.5, 20, 180, -2, 30, "tapped", 0), new View("tapped_snap", -51, 0.5, 20, 180, -2, 12, "tapped", Floor15Mobs.SNAP), new View("tapped_hook", -51, 0.5, 20, 180, -2, 16, "tapped", Floor15Mobs.HOOK),
         new View("tapped_skim", -51, 0.5, 20, 180, 4, 18, "tapped", Floor15Mobs.SKIM), new View("tapped_tears", -51, 0.5, 20, 180, -4, 13, "tapped", Floor15Mobs.TEAR), new View("tapped_dazed", -51, 0.5, 20, 180, 2, 30, "tapped", Floor15Mobs.DAZED),
         new View("tapped_falls", -51, 0.5, 20, 180, 8, 28, "tapped", Floor15Mobs.FALL),
         new View("beater", 13, 0.5, -64, 90, -4, 30, "beater", 0), new View("beater_beat", 13, 0.5, -64, 90, -2, 20, "beater", Floor15Mobs.DOWNBEAT), new View("beater_drop", 13, 0.5, -64, 90, -4, 24, "beater", Floor15Mobs.DROP),
         new View("beater_back", 13, 0.5, -64, 90, 4, 50, "beater", Floor15Mobs.DROP), new View("beater_gale", 13, 0.5, -64, 90, -6, 24, "beater", Floor15Mobs.GALE), new View("beater_falls", 13, 0.5, -64, 90, 4, 14, "beater", Floor15Mobs.FALL),
         new View("her_asleep", 0, 0.5, 26, 180, -2, 30, "mother", 1), new View("her_wakes", 0, 0.5, 26, 180, -6, 34, "mother", 2),
         new View("her", 0, 0.5, 26, 180, -10, 40, "mother", 101), new View("her_loose", 0, 0.5, 26, 180, -10, 40, "mother", 105), new View("her_last", 0, 0.5, 26, 180, -8, 40, "mother", 106),
         new View("her_rake", 0, 0.5, 26, 180, -8, 16, "mother", Floor15Mother.RAKE), new View("her_bite", 0, 0.5, 26, 180, -8, 18, "mother", Floor15Mother.BITE), new View("her_bitten", 0, 0.5, 26, 180, -4, 30, "mother", Floor15Mother.BITE),
         new View("her_tail", 0, 0.5, 26, 180, -8, 17, "mother", Floor15Mother.TAIL), new View("her_chains", 0, 0.5, 26, 180, -8, 21, "mother", Floor15Mother.CHAINS), new View("her_gutters", 0, 0.5, 26, 180, -6, 52, "mother", Floor15Mother.GUTTER),
         new View("her_fire_sign", 0, 0.5, 26, 180, -8, 30, "mother", Floor15Mother.FIRE), new View("her_fire", 0, 0.5, 26, 180, -6, 60, "mother", Floor15Mother.FIRE), new View("her_stoop", 0, 0.5, 26, 180, -4, 110, "mother", Floor15Mother.STOOP),
         new View("her_gale", 0, 0.5, 26, 180, -12, 26, "mother", Floor15Mother.GALE), new View("her_heave", 0, 0.5, 26, 180, -8, 36, "mother", Floor15Mother.HEAVE), new View("her_gaze", 0, 0.5, 26, 180, -6, 30, "mother", Floor15Mother.GAZE),
         new View("moment_look", 0, 0.5, 26, 180, -10, 45, "mother", Floor15Mother.MOMENT), new View("moment_wings", 0, 0.5, 26, 180, -14, 80, "mother", Floor15Mother.MOMENT), new View("moment_down", 0, 0.5, 26, 180, -4, 155, "mother", Floor15Mother.MOMENT),
         new View("moment_roar", 0, 0.5, 26, 180, -10, 208, "mother", Floor15Mother.MOMENT), new View("her_end", 0, 0.5, 26, 180, -2, 190, "mother", Floor15Mother.FALL),
         new View("under_sky", 0, 50, m, 0, -60));
   }

   // ---------------------------------------------------------------- its creatures and its fight

   @Override
   protected void register() {
      eyas = FloorMob.type(15, "eyas", Floor15Mobs.Eyas::new, 1.1F, 1.3F);
      tapped = FloorMob.type(15, "tapped", Floor15Mobs.Tapped::new, 1.8F, 3.6F);
      beater = FloorMob.type(15, "beater", Floor15Mobs.Beater::new, 3.2F, 4.4F);
      mother = FloorMob.type(15, "mother", Floor15Mother::new, 8.0F, 7.0F);
      PART = Deep.TYPES.register("f15_part", () -> EntityType.Builder.<Floor15Part>of(Floor15Part::new, MobCategory.MISC).sized(2.0F, 2.0F).clientTrackingRange(12).updateInterval(1).fireImmune().noSummon().build("f15_part"));
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(eyas.get(), FloorMob.stats(0.5, 1.0, 0.32).build());
      event.put(tapped.get(), FloorMob.stats(1.0, 1.0, 0.24).add(Attributes.FOLLOW_RANGE, 110.0).build());
      event.put(beater.get(), FloorMob.stats(2.5, 1.0, 0.19).add(Attributes.FOLLOW_RANGE, 110.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(mother.get(), FloorMob.stats(12.7, 5.0, 0.2).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
      event.put(PART.get(), LivingEntity.createLivingAttributes().add(Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
   }

   @Override
   public int enemies() {
      return 9;
   }

   @Override
   protected void begin(FloorStage stage) {
      Floor15Fight.begin(stage);
   }

   @Override
   protected void tick(FloorStage stage) {
      Floor15Fight fight = Floor15Fight.of(stage);
      if (fight != null) {
         fight.tick();
      }
   }

   @Override
   protected void won(FloorStage stage) {
      Floor15Fight fight = Floor15Fight.of(stage);
      if (fight != null) {
         fight.won();
      }
   }
}
