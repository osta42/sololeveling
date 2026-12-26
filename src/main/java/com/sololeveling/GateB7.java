package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class GateB7 extends GatePlan {
   public GateB7() { super("b7", 0x3FC98A); }
   @Override public BoundingBox room() { return new BoundingBox(-63, -8, -63, 63, 46, 63); }
   @Override public BlockPos entry() { return new BlockPos(0, 0, 57); }
   @Override public BlockPos heart() { return new BlockPos(0, 0, -36); }
   @Override protected void build(FloorCanvas c, int a) { GateB7Place.of(a).build(c); }
   @Override protected void shape(String n, SculptProps s) { }
   @Override public int areas() { return 2; }
   @Override public int enemies() { return 19; }
   @Override protected void begin(GateStage s) { }
   @Override protected void lord(GateStage s) { }
   @Override protected void ending(GateStage s, int t) { }
   @Override public List<View> views() { return List.of(new View("raft", 0, 0.5, 57, 180, -12), new View("gangway", -15.5, 0.5, 48, 170, -6), new View("side", -45, 6, 10, 250, 0), new View("deck", 0, 0.5, 27, 180, -4), new View("saloon", 0, 0.5, 22, 180, -8),
      new View("balcony", 14.5, 8.5, 20, 130, 12), new View("arcade", 0, 0.5, 0, 180, -2), new View("cabinets", 0, 8.5, 0, 180, 2), new View("hall", 0, 0.5, -22, 180, -8), new View("halltop", 0, 12, -22, 180, 40), new View("gallery", -19.5, 8.5, 20, 180, 0), new View("bow", 40, 14, -75, 40, 10), new View("above", 0, 44, 60, 180, 35)); }
}
