package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public final class Floor13 extends FloorPlan {
   public Floor13() { super(13); }
   public BoundingBox room() { return new BoundingBox(-80, -14, -80, 80, 74, 80); }
   public BlockPos entry() { return new BlockPos(0, 0, 73); }
   public BlockPos heart() { return new BlockPos(0, -8, -33); }
   public static volatile List<Floor13Ground.Lamp> row = List.of();
   protected void build(FloorCanvas c) { Floor13Ground g = Floor13Ground.get(); g.build(c); List<Floor13Ground.Lamp> r = g.lights(c); Floor13Works.build(c, r); row = List.copyOf(r); }
   public List<String> shapes() { return List.of("skull","jaw","neck","pair1","pair2","pair3","pair4","pair5","pair6","pair7","rib5","hip","hall","heart","casks","tank","saw","load","brake","scale"); }
   public double reach(String s) { return s.equals("casks") ? 74 : 60; }
   protected void shape(String n, SculptProps s) {
      switch (n) { case "skull" -> Floor13Bones.skull(s); case "jaw" -> Floor13Bones.lowerJaw(s); case "neck" -> Floor13Bones.neck(s); case "hip" -> Floor13Bones.hips(s); case "rib5" -> Floor13Bones.falling(s);
         case "hall" -> { s.blocksAt(0,0,0,0); Floor13Bones.tail(s); Floor13Bones.arm(s); Floor13Bones.wings(s); Floor13Bones.tidy(s); Floor13Works.hall(s); }
         case "heart" -> Floor13Works.heart(s); case "casks" -> Floor13Works.casks(s); case "tank" -> Floor13Works.tank(s); case "saw" -> Floor13Works.saw(s); case "load" -> Floor13Works.load(s); case "brake" -> Floor13Works.brake(s); case "scale" -> Floor13Works.scale(s);
         default -> Floor13Bones.pair(s, n.charAt(4) - '1'); }
   }
   public int enemies() { return 14; }
   protected void begin(FloorStage stage) { }
}
