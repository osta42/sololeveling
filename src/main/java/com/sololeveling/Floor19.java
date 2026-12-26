package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 19, the Last Corridor (docs/floors/19-last-corridor.md): floor 2's ward, torn to pieces that hang in the king's
 * sky, and one red runner through all of them to his doors. Where everything is: {@link Floor19Map}; blocks:
 * {@link Floor19Room}; things: {@link Floor19Hall}, {@link Floor19Ward}, {@link Floor19Shapes}; the fight:
 * {@link Floor19Fight}, {@link Floor19Mobs}. Nothing here calls another floor.
 */
public final class Floor19 extends FloorPlan {
   static DeferredHolder<EntityType<?>, EntityType<Floor19Mobs.Visitor>> visitor;
   static DeferredHolder<EntityType<?>, EntityType<Floor19Mobs.Feeder>> feeder;
   static DeferredHolder<EntityType<?>, EntityType<Floor19Mobs.Bearer>> bearer;
   static DeferredHolder<EntityType<?>, EntityType<Floor19Mobs.Shade>> shade;

   public Floor19() {
      super(19);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-35, -20, -110, 35, 39, 110);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 102);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -70);
   }

   @Override
   public int fallBelow() {
      return -12;
   }

   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   public boolean openVoid() {
      return true;
   }

   /** Nobody is set back on a ribbon, a loose stone, or among the doors. */
   @Override
   protected boolean safe(double x, double y, double z) {
      int piece = Floor19Map.piece((int)Math.floor(x + 0.5), (int)Math.floor(z + 0.5));
      return piece != 0 && piece != Floor19Map.RIBBON && piece != Floor19Map.STONE && z > -91;
   }

   @Override
   protected void build(FloorCanvas c) {
      Floor19Room.build(c);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "bell", "board", "visitor", "feeder", "bearer", "shade", "runners", "home", "arc", "line", "beam", "ring", "petals", "drop", "wet", "bunch", "hose", "twin");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor19Shapes.make(name, s);
   }

   /** Those who run come from the lift to the doors. */
   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "runners" -> 160.0;
         case "home" -> 60.0;
         default -> super.reach(shape);
      };
   }

   /** The bell rings for whoever only looks as soon as they stand before the desk: all that needs it quiet comes first. */
   @Override
   public List<View> views() {
      List<View> all = new ArrayList<>();
      all.add(new View("lift", 0, 0.5, 102, 180, -4, 120, null, -1));
      all.add(new View("ward", 0, 0.5, 92, 180, -6));
      all.add(new View("cubicle", 1, 0.5, 78.5, 270, 4));
      all.add(new View("torn-edge", 0, 0.5, 75, 180, -4, 80, null, -1));
      all.add(new View("torn-edge-back", 0, 0.5, 56, 0, -10, 80, null, -1));
      all.add(new View("split-ward", 3, 0.5, 60, 200, -4));
      all.add(new View("weight-line", 3, 0.5, 52, 20, 16));
      all.add(new View("crossing", 0, 0.5, 33, 180, 2));
      all.add(new View("turned-ward", 0, 0.5, -9, 180, -2));
      all.add(new View("above", 34, 34, 60, 145, 24, 100, null, -1));
      all.add(new View("below", 14, -9, 40, 200, -22, 80, null, -1));
      visitor(all);
      feeder(all);
      bearer(all);
      all.add(new View("desk", 7, 0.5, -38, 160, -4, 60, null, -1));
      all.add(new View("doors", 3, 0.5, -57, 176, -14, 80, null, -1));
      all.add(new View("moment-3", 2, 0.5, -44, 10, -4, 70, null, -1));
      all.add(new View("moment-5", 2, 0.5, -44, 150, -14, 34, null, -1));
      all.add(new View("moment-9", 2.5, 2.5, -42, 20, 14, 76, null, -1));
      all.add(new View("moment-12", 3, 0.5, -70, 174, -4, 90, null, -1));
      shade(all);
      // whoever only looks sees the end by standing this near the doors
      all.add(new View("end-lamps", 1.2, 1.5, -84, 0, -6, 150, null, -1));
      all.add(new View("end-open", 2.5, 0.5, -80, 176, -6, 110, null, -1));
      all.add(new View("end-room", 1.2, 0.5, -90, 180, 0, 60, null, -1));
      return all;
   }

   private static void visitor(List<View> all) {
      all.add(new View("visitor-sits", 3, 0.5, 84, 215, 6));
      all.add(new View("visitor-wakes", 0, 0.5, 86, 180, 4, 20, "visitor", FloorMob.WAKE));
      all.add(new View("visitor-cane", 0, 0.5, 86, 180, 4, 12, "visitor", Floor19Mobs.Visitor.CANE));
      all.add(new View("visitor-across", 1, 0.5, 48, 180, 4, 17, "visitor", Floor19Mobs.Visitor.ACROSS));
      all.add(new View("visitor-flowers", 0, 0.5, 86, 180, 6, 20, "visitor", Floor19Mobs.Visitor.FLOWERS));
      all.add(new View("visitor-thrust", 0, 0.5, 86, 180, 4, 31, "visitor", Floor19Mobs.Visitor.THRUST));
      all.add(new View("visitor-drops", 0, 0.5, 86, 180, 4, 22, "visitor", Floor19Mobs.Visitor.DROP));
   }

   private static void feeder(List<View> all) {
      all.add(new View("feeder", 0, 0.5, 86, 180, 0, 60, "feeder", FloorMob.REST));
      all.add(new View("feeder-drops", 0, 0.5, 86, 180, 2, 24, "feeder", Floor19Mobs.Feeder.DROPS));
      all.add(new View("feeder-needle", 1.4, 0.5, 86, 190, 2, 14, "feeder", Floor19Mobs.Feeder.NEEDLE));
      all.add(new View("feeder-drip", 1.4, 0.5, 86, 190, 2, 20, "feeder", Floor19Mobs.Feeder.DRIP));
   }

   private static void bearer(List<View> all) {
      all.add(new View("bearer", 0, 0.5, 86, 180, -4, 60, "bearer", FloorMob.REST));
      all.add(new View("bearer-back", 0, -1.5, 13, 180, -6));
      all.add(new View("bearer-sets-down", 0, 0.5, 86, 180, -2, 21, "bearer", Floor19Mobs.Bearer.SET));
      all.add(new View("bearer-strap", 0, 0.5, 86, 180, -2, 17, "bearer", Floor19Mobs.Bearer.STRAP));
      all.add(new View("bearer-takes-up", 0, 0.5, 86, 180, 0, 18, "bearer", Floor19Mobs.Bearer.TAKE));
      all.add(new View("bearer-lowers", 0, 0.5, 86, 180, 0, 20, "bearer", Floor19Mobs.Bearer.CHARGE));
   }

   private static void shade(List<View> all) {
      all.add(new View("shade-light", 4, 0.5, -75, 180, -4, 60, "shade", FloorMob.REST));
      all.add(new View("shade-dark", -14, 0.5, -66, 180, -8, 60, "shade", FloorMob.REST));
      all.add(new View("shade-cleave", -14, 0.5, -66, 180, -8, 22, "shade", Floor19Mobs.Shade.CLEAVE));
      all.add(new View("shade-sweep-line", -14, 0.5, -66, 180, -8, 14, "shade", Floor19Mobs.Shade.SWEEP));
      all.add(new View("shade-two-sides", -14, 0.5, -66, 180, -8, 18, "shade", Floor19Mobs.Shade.TWIN));
      all.add(new View("shade-behind", -14, 0.5, -66, 180, -8, 18, "shade", Floor19Mobs.Shade.BACKSTAB));
      all.add(new View("shade-lunge", -14, 0.5, -66, 180, -6, 18, "shade", Floor19Mobs.Shade.LUNGE));
      all.add(new View("shade-laid-down", -14, 0.5, -66, 180, 8, 7, "shade", Floor19Mobs.Shade.LAID));
      all.add(new View("shade-rises", -14, 0.5, -66, 180, 0, 18, "shade", Floor19Mobs.Shade.RISE));
      all.add(new View("shade-lamp-out", 4, 0.5, -69, 180, -10, 34, "shade", Floor19Mobs.Shade.OUT));
   }

   @Override
   protected void register() {
      visitor = FloorMob.type(19, "visitor", Floor19Mobs.Visitor::new, 0.7F, 2.2F);
      feeder = FloorMob.type(19, "feeder", Floor19Mobs.Feeder::new, 0.8F, 3.0F);
      bearer = FloorMob.type(19, "bearer", Floor19Mobs.Bearer::new, 1.6F, 3.4F);
      shade = FloorMob.type(19, "shade", Floor19Mobs.Shade::new, 1.2F, 3.2F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(visitor.get(), FloorMob.stats(1.0, 1.0, 0.25).build());
      event.put(feeder.get(), FloorMob.stats(0.8, 1.0, 0.20).build());
      event.put(bearer.get(), FloorMob.stats(2.5, 1.0, 0.20).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
      event.put(shade.get(), FloorMob.stats(3.0, 1.0, 0.26).build());
   }

   /** Its far end was missing at 8 chunks (test T10, 2026-12-24). */
   @Override
   public int sight() {
      return 12;
   }

   @Override
   public int enemies() {
      return 12;
   }

   @Override
   protected void begin(FloorStage stage) {
      Floor19Fight.begin(stage);
   }

   @Override
   protected void tick(FloorStage stage) {
      Floor19Fight fight = Floor19Fight.of(stage);
      if (fight != null) {
         fight.tick();
      }
   }

   @Override
   protected void won(FloorStage stage) {
      Floor19Fight fight = Floor19Fight.of(stage);
      if (fight != null) {
         fight.won();
      }
   }
}
