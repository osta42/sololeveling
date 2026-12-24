package com.sololeveling;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
public final class Floor17 extends FloorPlan {
   static final int[] CANDLES = {66, 48, 34, 18, 4, -12, -26, -42, -56};
   public Floor17() { super(17); }
   public BoundingBox room() { return new BoundingBox(-50, -4, -100, 49, 66, 100); }
   public BlockPos entry() { return new BlockPos(0, 0, 88); }
   public BlockPos heart() { return new BlockPos(0, 8, -58); }
   protected void build(FloorCanvas c) { Floor17Room.build(c); }
   public List<String> shapes() { return List.of("hall"); }
   protected void shape(String name, SculptProps s) { Floor17Statues st = new Floor17Statues(s); for (int i = 0; i < 8; i++) st.heir(i); }
   public int enemies() { return 14; }
   protected void begin(FloorStage stage) { }
}
