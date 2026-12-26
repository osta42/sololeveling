package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

public final class GateE3 extends GatePlan {
   public GateE3() {
      super("e3", 0x8FB8A0);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-46, -52, -63, 46, 46, 49);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 34);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -24);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(0, 0, -30);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateE3Place.build(canvas, arrangement);
   }

   @Override
   protected void shape(String name, SculptProps s) {
   }

   @Override
   public List<String> shapes() {
      return List.of();
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 0.2, 35, 180, -2), new View("bridge", 0, 0.2, 18, 180, -6), new View("side", 40, 4, 8, 118, 8), new View("over", 30, 26, 24, 140, 30), new View("square", 0, 0.2, -14, 180, -14), new View("back", 0, 0.2, -30, 0, 0),
         new View("below", 22, -44, 4, 115, -22), new View("room", -3.4, -5, -1, 270, 6), new View("stair", 0, 1.5, 3, 125, 26));
   }

   @Override
   protected void register() {
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
   }

   @Override
   public int enemies() {
      return 8;
   }

   @Override
   public int areas() {
      return 1;
   }

   @Override
   protected void begin(GateStage stage) {
   }

   @Override
   protected void lord(GateStage stage) {
   }

   @Override
   protected void ending(GateStage stage, int t) {
   }
}
