package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Gate e2, the Unreaped Field, and its Lord, Old Straw: scarecrows move only while nobody looks (docs/gates/e2-unreaped-field.md). */
public final class GateE2 extends GatePlan {
   static DeferredHolder<EntityType<?>, EntityType<GateE2Folk.Mawkin>> MAWKIN;
   static DeferredHolder<EntityType<?>, EntityType<GateE2Folk.Stook>> STOOK;
   static DeferredHolder<EntityType<?>, EntityType<GateE2Straw>> STRAW;

   public GateE2() {
      super("e2", 0xE8B040);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:hay_block", 8, 16), GateSpoils.e("minecraft:carved_pumpkin", 2, 4), GateSpoils.e("farmersdelight:straw_bale", 4, 8));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-GateE2Place.ROOM, -4, GateE2Place.NORTH, GateE2Place.ROOM, 34, GateE2Place.SOUTH);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 24);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, GateE2Place.CZ);
   }

   @Override
   public double lordReach() {
      return 13.0;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateE2Place.of(arrangement).build(canvas);
   }

   /** The gap is opened by a quiet field, not by a pickaxe; and the great post stays, since he comes back to it. */
   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      return !(Math.abs(place.getX()) <= 4 && Math.abs(place.getZ() + 1) <= 2) && !(Math.abs(place.getX()) <= 5 && Math.abs(place.getZ() - GateE2Place.CZ + 8) <= 2);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.HAY_BLOCK, Blocks.STRIPPED_SPRUCE_LOG, Blocks.MOSSY_COBBLESTONE);
   }

   @Override
   public ParticleOptions leak() {
      return new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.HAY_BLOCK.defaultBlockState());
   }

   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int far = (int)Math.ceil(ring);
      for (int i = 0; i < 16; i++) {
         int side = (i & 1) * 2 - 1;
         BlockPos at = foot.offset(side * (1 + (int)(Sculpt.hash(i, 1, 3) * 2.8)), 0, (i % 4 < 2 ? 1 : -1) * (far - 1 + (int)(Sculpt.hash(i, 2, 3) * 3)));
         if (!level.getBlockState(at).isAir() || !level.getBlockState(at.below()).isSolid()) {
            continue;
         }
         if (i % 5 == 4) {
            level.setBlock(at, Blocks.HAY_BLOCK.defaultBlockState(), 2);
         } else {
            // some of the field has come through with it
            for (int y = 0; y < 3 && level.getBlockState(at.above(y)).isAir(); y++) {
               level.setBlock(at.above(y), GateE2Wheat.at(y, 3), 2);
            }
         }
      }
   }

   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      double a = level.random.nextDouble() * Math.PI * 2, r = ring * Math.sqrt(level.random.nextDouble()) * 0.8;
      BlockState hay = Blocks.HAY_BLOCK.defaultBlockState();
      level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, hay), at.x, at.y + Math.cos(a) * r, at.z + Math.sin(a) * r, 2, 0.2, 0.2, 0.2, 0);
   }

   /** On the threshing floor, before its middle. */
   @Override
   public BlockPos chest() {
      return new BlockPos(0, 0, GateE2Place.CZ + 4);
   }

   /** For the art: every patch of the falling wheat, as {x, y, z}, in the order of its bones. */
   public static double[][] patches(int arrangement) {
      return GateE2Place.of(arrangement).patches().stream().map(p -> new double[] {p.x(), p.y(), p.z()}).toArray(double[][]::new);
   }

   /** For the art: the middle of the spot the crows circle over. */
   public static double[] doll(int arrangement) {
      return GateE2Place.of(arrangement).doll;
   }

   /** For the art: whether this block is wheat that still stands. */
   public static boolean stands(BlockState state) {
      return GateE2Wheat.hides(state);
   }

   /** For the art: how many straw figures an arrangement has, and the middle of the threshing floor. */
   public static final int FIGURES = 5, FLOOR_Z = GateE2Place.CZ;

   /** For the art: how high he hangs before he lets go. */
   public static final float HANG = (float)GateE2Place.HANG;

   // ---------------------------------------------------------------- its shapes

   @Override
   public List<String> shapes() {
      return GateE2Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateE2Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return shape.startsWith("fall") ? 60.0 : 10.0;
   }

   @Override
   public List<View> views() {
      return List.of(new View("way", 0, 0.5, 25, 180, -12), new View("lane", -5, 0.5, 17.3, 140, -8), new View("wheat", -8, 0.5, 20, 120, -6), new View("glade", -10, 0.5, 14, 175, -8), new View("gap", 0, 0.5, 3.4, 180, -12),
         new View("floor", 0, 0.5, -4, 180, -16), new View("back", 0, 0.5, -20, 0, -6), new View("side", 9, 0.5, -13, 80, -10), new View("above", 0, 26, 36, 180, 34),
         new View("mawkin", 0, 0.5, -8, 180, -2, 12, "mawkin", GateE2Folk.Mawkin.RAKE), new View("stook", 0, 0.5, -8, 180, 0, 12, "stook", GateE2Folk.Stook.CHAFF),
         new View("reap", 0, 0.5, -6, 180, -8, 18, "straw", GateE2Straw.REAP), new View("row", 0, 0.5, -6, 180, -8, 17, "straw", GateE2Straw.ROW), new View("stand", 0, 0.5, -6, 180, -8, 34, "straw", GateE2Straw.STAND));
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      GateE2Wheat.register();
      MAWKIN = FloorMob.type("ge2", "mawkin", GateE2Folk.Mawkin::new, 0.8F, 2.1F);
      STOOK = FloorMob.type("ge2", "stook", GateE2Folk.Stook::new, 0.7F, 1.4F);
      STRAW = FloorMob.type("ge2", "straw", GateE2Straw::new, 1.7F, 4.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(MAWKIN.get(), FloorMob.stats(1.0, 1.0, 0.30).build());
      event.put(STOOK.get(), FloorMob.stats(0.7, 0.8, 0.27).build());
      event.put(STRAW.get(), GateLord.lord(Rank.E, 1.6, 0.25).build());
   }

   @Override
   public int enemies() {
      return 8;
   }

   @Override
   public int areas() {
      return 1;
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void begin(GateStage stage) {
      GateE2Fight f = new GateE2Fight(stage);
      GateE2Place place = f.place;
      f.hall = stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      f.shut();
      f.hung = stage.prop("straw", 0, GateE2Place.HANG, GateE2Place.CZ - 8 + GateE2Place.BEFORE, 0, 1);
      f.doll = stage.prop("doll", place.doll[0], 0, place.doll[1], 180, 0, 0.9F, 1.2F, f::find);
      List<double[]> used = new ArrayList<>();
      this.put(stage, place, used, MAWKIN.get(), GateE2Place.MAWKINS[stage.arrangement], stage.count(5), 0.5);
      this.put(stage, place, used, STOOK.get(), GateE2Place.STOOKS[stage.arrangement], stage.count(3), 0.5);
   }

   /** So many of one kind at their places; for a large party the places come round again, a step aside. */
   private void put(GateStage stage, GateE2Place place, List<double[]> used, EntityType<? extends GateE2Folk> type, double[][] at, int many, double half) {
      for (int i = 0; i < many; i++) {
         double[] want = at[i % at.length], spot = want;
         for (int k = 0; k < 200; k++) {
            double a = k * 2.39996, r = 0.45 * Math.sqrt(k), x = want[0] + Math.cos(a) * r, z = want[1] + Math.sin(a) * r;
            boolean free = place.fits(x, z, half) && GateE2Place.away(x, z) < -1.5;
            for (double[] other : used) {
               free &= Math.hypot(other[0] - x, other[1] - z) > 1.8;
            }
            for (GateE2Place.Decoy d : place.decoys) {
               free &= Math.hypot(d.x() - x, d.z() - z) > 1.8;
            }
            if (free) {
               spot = new double[] {x, z};
               break;
            }
         }
         used.add(spot);
         // toward the way in, more or less: they were set out to be seen
         stage.add(1, type, spot[0], 0, spot[1], GateE2Fight.yaw(-spot[0] * 0.5, 26 - spot[1]) + (float)(Sculpt.hash(i, 4, 4) - 0.5) * 70);
      }
   }

   @Override
   protected void lord(GateStage stage) {
      GateE2Fight f = GateE2Fight.of(stage);
      if (f != null && f.hung != null) {
         f.hung.discard();
         f.hung = null;
      }
      stage.lord(STRAW.get(), 0, 0, GateE2Place.CZ - 5.2, 0);
      stage.say("letsgo");
   }

   @Override
   protected void opened(GateStage stage) {
      GateE2Fight f = GateE2Fight.of(stage);
      if (f != null) {
         f.letThrough();
      }
   }

   @Override
   protected void tick(GateStage stage) {
      GateE2Fight f = GateE2Fight.of(stage);
      if (f != null) {
         f.tick();
      }
   }

   @Override
   public int endingTicks() {
      return 240;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      GateE2Fight f = GateE2Fight.of(stage);
      if (f != null) {
         f.ending(t);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateE2Fight.forget(stage);
   }
}
