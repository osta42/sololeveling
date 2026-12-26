package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class GateC7 extends GatePlan {
   public static final int STEADY = 0, BREATH = 1, LOW = 2, FLARE = 3, LEAN = 4, STILL = 5, DARK = 6, WINDOW = 7;

   public GateC7() {
      super("c7", 0xFFD58A);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-76, -32, -90, 76, 78, 64);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 47);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, GateC7Place.DISHZ);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateC7Place.build(canvas, arrangement);
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateC7Shapes.carve(name, s);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "flame", "redflame", "cloche", "slice", "seesaw", "ring", "kingfork", "gob", "setting", "nibbler", "thimble", "straw", "underling", "corkscrew", "crumb");
   }

   @Override
   public double reach(String shape) {
      return shape.endsWith("flame") ? 120 : shape.equals("cloche") ? 80 : 40;
   }

   @Override
   public int fallBelow() {
      return -12;
   }

   @Override
   public int areas() {
      return 2;
   }

   @Override
   public int enemies() {
      return 15;
   }

   @Override
   public List<Block> stone() {
      return GateC7Place.stone();
   }

   @Override
   protected void begin(GateStage stage) {
      int arr = stage.arrangement;
      stage.prop("hall", 0, 0, 0, 0, arr);
      stage.prop(stage.red ? "redflame" : "flame", 0, GateC7Place.CANDLEY, GateC7Place.CANDLEZ, 0, 0);
      stage.prop("slice", 0, 0, 24, 0, 0);
      stage.prop("seesaw", GateC7Place.seesawX(arr), 0, GateC7Place.SEESAWZ, 0, 0);
      stage.prop("setting", GateC7Place.GUESTX, 0, GateC7Place.GUESTZ, 0, 0);
      stage.prop("cloche", 0, 0, GateC7Place.DISHZ, 0, 0);
   }

   @Override
   protected void lord(GateStage stage) {
   }

   @Override
   protected void ending(GateStage stage, int t) {
   }

   @Override
   public List<View> views() {
      return List.of(new View("cup", 0, 0, 48, 180, -6), new View("table", 0, 0, 36, 180, -10), new View("cake", -8, 0, 32, 120, -8), new View("icing", -30, 10, 30, 190, 4), new View("bread", 8, 0, 26, 250, -4),
         new View("rooms", 25, 2, 34, 180, 0), new View("crack", -34, 0, 7, 200, 2), new View("dish", 0, 0, -10, 180, -22), new View("behind", 0, 0, -44, 0, 2), new View("glass", 22, 0, -30, 230, -14),
         new View("guest", 33, 0, 50, 165, 8), new View("chair", 38, 0, 20, 270, -12), new View("above", 0, 60, 60, 180, 48), new View("low", 0, 0, -10, 180, -22), new View("flare", 0, 0, 36, 180, -10), new View("dark", 0, 0, 0 - 12, 180, -22), new View("window", 10, 0, -20, 80, -10));
   }
}
