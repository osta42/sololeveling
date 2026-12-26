package com.sololeveling;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 16, the Crown Foundry (docs/floors/16-crown-foundry.md): one hammer rules the hall. When it falls all the gold
 * sets, and for three seconds the rivers are roads. The gold is drawn over a solid bed; there is no lava here.
 */
public final class Floor16 extends FloorPlan {
   static DeferredHolder<EntityType<?>, EntityType<Floor16Mobs.Dross>> dross;
   static DeferredHolder<EntityType<?>, EntityType<Floor16Mobs.Sprue>> sprue;
   static DeferredHolder<EntityType<?>, EntityType<Floor16Mobs.Mould>> mould;
   static DeferredHolder<EntityType<?>, EntityType<Floor16Mobs.Refused>> refused;
   private static final Map<FloorStage, Floor16Fight> FIGHTS = new WeakHashMap<>();

   public Floor16() {
      super(16);
   }

   static Floor16Fight fight(FloorStage stage) {
      return stage == null ? null : FIGHTS.get(stage);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-65, -13, -65, 65, 57, 65);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 4, 57);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(21, 0, -27);
   }

   @Override
   protected void build(FloorCanvas canvas) {
      Floor16Room.build(canvas);
   }

   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "hammer" -> 60;
         case "crown", "last" -> 80;
         case "pillar", "wheel" -> 32;
         default -> 24;
      };
   }

   @Override
   public List<String> shapes() {
      return Floor16Shapes.ALL;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor16Shapes.shape(name, s);
   }

   @Override
   protected void register() {
      dross = FloorMob.type(16, "dross", Floor16Mobs.Dross::new, 1.4F, 1.0F);
      sprue = FloorMob.type(16, "sprue", Floor16Mobs.Sprue::new, 0.8F, 2.5F);
      mould = FloorMob.type(16, "mould", Floor16Mobs.Mould::new, 2.0F, 3.8F);
      refused = FloorMob.type(16, "refused", Floor16Mobs.Refused::new, 1.5F, 4.8F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(dross.get(), FloorMob.stats(0.5, 1.0, 0.27).build());
      event.put(sprue.get(), FloorMob.stats(1.0, 1.0, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.2).build());
      event.put(mould.get(), FloorMob.stats(2.5, 1.0, 0.17).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
      event.put(refused.get(), FloorMob.stats(3.0, 1.0, 0.23).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
   }

   @Override
   public int enemies() {
      return 14;
   }

   @Override
   protected void begin(FloorStage stage) {
      Floor16Fight fight = new Floor16Fight(stage);
      FIGHTS.put(stage, fight);
      fight.begin();
   }

   @Override
   protected void tick(FloorStage stage) {
      Floor16Fight fight = fight(stage);
      if (fight != null) {
         fight.tick();
      }
   }

   @Override
   protected void won(FloorStage stage) {
      Floor16Fight fight = fight(stage);
      if (fight != null) {
         fight.won();
      }
   }

   @Override
   public List<View> views() {
      int a = FloorMob.FIRST;
      return List.of(
         // four of the same, 40 ticks apart: whatever the beat, one is just before the blow and one just after
         new View("lift-1", 0, 4.1, 52, 180, -14, 40, null, -1), new View("lift-2", 0, 4.1, 52, 180, -14, 40, null, -1), new View("lift-3", 0, 4.1, 52, 180, -14, 40, null, -1),
         new View("lift-4", 0, 4.1, 52, 180, -14, 40, null, -1),
         new View("lane-1", 1.5, 0.1, 37, 180, 6, 40, null, -1), new View("lane-2", 1.5, 0.1, 37, 180, 6, 40, null, -1), new View("lane-3", 1.5, 0.1, 37, 180, 6, 40, null, -1), new View("lane-4", 1.5, 0.1, 37, 180, 6, 40, null, -1),
         new View("hammer-1", -10, 1, 8, 220, -26, 40, null, -1), new View("hammer-2", -10, 1, 8, 220, -26, 40, null, -1), new View("hammer-3", -10, 1, 8, 220, -26, 40, null, -1), new View("hammer-4", -10, 1, 8, 220, -26, 40, null, -1),
         new View("crane", -5, 2, 13.5, 215, 2, 40, null, -1), new View("crane-2", -5, 2, 13.5, 215, 2, 40, null, -1), new View("heads", 2, 4.1, 50, 85, 0), new View("fall", -34, 2, -34, 150, -8), new View("beds", -33, 7, 56, 175, 24),
         new View("wheel", 17, 6, -40, 125, -8), new View("heap", 10, 1, -20, 250, -4), new View("high", 52, 30, 50, 135, 28), new View("above", 0, 45, 24, 180, 62),
         new View("sprue-thrust", -2, 0.1, 36, 90, 2, 12, "sprue", a), new View("sprue-thrust-2", -2, 0.1, 36, 90, 2, 18, "sprue", a), new View("sprue-broad", -2, 0.1, 36, 90, 2, 14, "sprue", a + 1), new View("sprue-broad-2", -2, 0.1, 36, 90, 2, 20, "sprue", a + 1),
         new View("sprue-break", -2, 0.1, 36, 90, 2, 15, "sprue", a + 2), new View("sprue-throw", -2, 0.1, 36, 90, 2, 25, "sprue", a + 2), new View("sprue-set", -2, 0.1, 36, 90, 2, 20, "sprue", Floor16Mobs.SET),
         new View("dross-slop", -2, 0.1, 36, 90, 8, 13, "dross", a), new View("dross-drag", -2, 0.1, 36, 90, 8, 12, "dross", a + 1), new View("dross-drag-2", -2, 0.1, 36, 90, 8, 16, "dross", a + 1), new View("dross-set", -2, 0.1, 36, 90, 8, 20, "dross", Floor16Mobs.SET),
         new View("mould-clap", -2, 0.1, 36, 90, -4, 20, "mould", a), new View("mould-clap-2", -2, 0.1, 36, 90, -4, 28, "mould", a), new View("mould-pour", -2, 0.1, 36, 90, -2, 30, "mould", a + 1), new View("mould-casts", -2, 0.1, 36, 90, -4, 90, "mould", a + 2),
         new View("dross-smear", -2, 0.1, 36, 90, 8, 14, "dross", a + 2), new View("dross-smear-2", -2, 0.1, 36, 90, 8, 28, "dross", a + 2),
         new View("sprue-arm", -2, 0.1, 36, 90, 2, 8, "sprue", a + 3), new View("sprue-arm-2", -2, 0.1, 36, 90, 2, 15, "sprue", a + 3), new View("sprue-arm-3", -2, 0.1, 36, 90, 2, 26, "sprue", a + 3), new View("sprue-guard", -2, 0.1, 36, 90, 2, 20, "sprue", a + 4),
         new View("sprue-riposte", -2, 0.1, 36, 90, 2, 15, "sprue", a + 5), new View("mould-snatch", -2, 0.1, 36, 90, -4, 20, "mould", a + 6), new View("mould-topple", -2, 0.1, 36, 90, -4, 18, "mould", a + 7), new View("mould-topple-2", -2, 0.1, 36, 90, -4, 36, "mould", a + 7),
         new View("mould-spews", -2, 0.1, 36, 90, -4, 10, "mould", a + 8), new View("refused-anvil", 5, 0.1, -26, 90, -10, 23, "refused", a + 3), new View("refused-falls", 5, 0.1, -26, 90, -6, 13, "refused", a + 4),
         new View("mould-spoilt", -2, 0.1, 36, 90, -4, 14, "mould", a + 4), new View("mould-jammed", -2, 0.1, 36, 90, -4, 14, "mould", a + 5),
         // whoever only looks round and comes this near sees the moment at once: seconds 3, 6, 8, 9 and 10
         new View("moment-1", 14, 1.5, -19, 215, 2, 60, null, -1), new View("moment-2", 14, 1.5, -19, 215, -4, 60, null, -1), new View("moment-3", 14, 1.5, -19, 215, -12, 42, null, -1), new View("moment-4", 14, 1.5, -19, 215, -12, 20, null, -1),
         new View("moment-5", 14, 1.5, -19, 215, -6, 16, null, -1), new View("moment-6", 14, 1.5, -19, 215, -6, 40, null, -1),
         new View("refused-draw", 5, 0.1, -26, 90, -10, 15, "refused", a), new View("refused-long", 5, 0.1, -26, 90, -6, 22, "refused", a), new View("refused-hoops", 5, 0.1, -26, 90, -6, 18, "refused", a + 1), new View("refused-rolling", 5, 0.1, -26, 90, -2, 30, "refused", a + 1),
         new View("refused-up", 5, 0.1, -26, 90, -14, 28, "refused", a + 2), new View("refused-down", 5, 0.1, -26, 90, -4, 40, "refused", a + 2));
   }
}
