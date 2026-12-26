package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

public final class GateB3 extends GatePlan {
   public GateB3() { super("b3", 0xBFE6D8); }
   public BoundingBox room() { return new BoundingBox(-63, -59, -62, 63, 57, 61); }
   public BlockPos entry() { return new BlockPos(0, 1, 50); }
   public BlockPos heart() { return new BlockPos(0, 0, -23); }
   public BlockPos anchor(int a) { GateB3Place p = GateB3Place.of(a); return new BlockPos((int)p.first.x(), 0, (int)p.first.z()); }
   public BlockPos chest(GateRoll.Clear clear, int a) { return this.heart(); }
   protected void build(FloorCanvas canvas, int a) { GateB3Place.of(a).build(canvas); }
   public List<Block> stone() { return List.of(Blocks.STONE_BRICKS, Blocks.CALCITE, Blocks.MOSS_BLOCK); }
   public List<String> shapes() { return GateB3Shapes.NAMES; }
   protected void shape(String name, SculptProps s) { GateB3Shapes.carve(name, s); }
   protected void register() { }
   protected void attributes(EntityAttributeCreationEvent event) { }
   public int enemies() { return 19; }
   public int areas() { return 2; }
   protected void begin(GateStage stage) {
      GateB3Place p = GateB3Place.of(stage.arrangement);
      for (double[] b : p.beds) stage.prop("reeds", b[0], 0, b[1], (float)(b[0] * 40), 0);
      stage.prop("boat", p.first.x() + 3, 0, p.first.z() + 5, 60, 0);
      double[] h = p.hook(); stage.prop("hook", h[0], h[1], h[2], 0, 0);
   }
   protected void lord(GateStage stage) { }
   protected void ending(GateStage stage, int t) { }
   public List<View> views() {
      return List.of(new View("landing", 0, 1, 50, 180, 2), new View("out", 0, 0, 30, 180, 10), new View("down", 0, 0, 10, 180, 40), new View("bridge", 0, 0, -14, 180, -4), new View("first", -14, 0, 28, 125, 6), new View("second", 14, 0, 6, 262, 4), new View("islet", -22, 0, -8, 115, 2), new View("back", 0, 0, -30, 0, 0), new View("high", 0, 60, 58, 180, 48), new View("under", 0, -9, 34, 180, 4));
   }
}
