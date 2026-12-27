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

/** Gate d1, the Kiln Village, and its Lord, the Potter: wet clay heals, baked clay breaks (docs/gates/d1-kiln-village.md). */
public final class GateD1 extends GatePlan {
   static DeferredHolder<EntityType<?>, EntityType<GateD1Folk.Neighbour>> NEIGHBOUR;
   static DeferredHolder<EntityType<?>, EntityType<GateD1Folk.Crock>> CROCK;
   static DeferredHolder<EntityType<?>, EntityType<GateD1Folk.Carrier>> CARRIER;
   static DeferredHolder<EntityType<?>, EntityType<GateD1Folk.Likeness>> LIKENESS;
   static DeferredHolder<EntityType<?>, EntityType<GateD1Potter>> POTTER;

   public GateD1() {
      super("d1", 0xFF9A48);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:terracotta", 24, 48), GateSpoils.e("minecraft:brick", 24, 48), GateSpoils.e("minecraft:decorated_pot", 2, 4));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-GateD1Place.ROOM, -6, GateD1Place.NORTH - 1, GateD1Place.ROOM, 46, GateD1Place.SOUTH);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 35);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, GateD1Place.CZ);
   }

   @Override
   public double lordReach() {
      return 14.0;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateD1Place.of(arrangement).build(canvas);
   }

   /** The clay in the gate is the Potter's to open, and a kiln must keep its mouth. */
   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      GateD1Fight f = GateD1Fight.of(stage);
      if (f == null) {
         return true;
      }
      for (GateD1Place.Kiln kiln : f.place.kilns) {
         if (Math.hypot(place.getX() - kiln.x(), place.getZ() - kiln.z()) < kiln.r() + 2.5 || place.getY() < 0 && kiln.heats(place.getX(), place.getZ())) {
            return false;
         }
      }
      return !f.stopped(place) && !(Math.abs(place.getX()) <= 9 && place.getZ() >= -4 && place.getZ() <= 3);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.MUD_BRICKS, Blocks.PACKED_MUD, Blocks.BRICKS);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.CAMPFIRE_COSY_SMOKE;
   }

   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int far = (int)Math.ceil(ring);
      BlockState[] things = {Blocks.DECORATED_POT.defaultBlockState(), Blocks.CLAY.defaultBlockState(), Blocks.FLOWER_POT.defaultBlockState(), Blocks.DECORATED_POT.defaultBlockState(), Blocks.TERRACOTTA.defaultBlockState()};
      for (int i = 0; i < 10; i++) {
         int side = (i & 1) * 2 - 1;
         BlockPos at = foot.offset(side * (1 + (int)(Sculpt.hash(i, 1, 3) * 2.6)), 0, (i % 4 < 2 ? 1 : -1) * (far - 1 + (int)(Sculpt.hash(i, 2, 3) * 3)));
         if (level.getBlockState(at).isAir() && level.getBlockState(at.below()).isSolid()) {
            level.setBlock(at, things[i % things.length], 2);
         }
      }
   }

   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      double a = level.random.nextDouble() * Math.PI * 2, r = ring * Math.sqrt(level.random.nextDouble()) * 0.8;
      level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.TERRACOTTA.defaultBlockState()), at.x, at.y + Math.cos(a) * r, at.z + Math.sin(a) * r, 2, 0.2, 0.2, 0.2, 0);
      if (level.random.nextInt(4) == 0) {
         level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y - ring * 0.6, at.z + (level.random.nextDouble() - 0.5) * ring, 1, 0.1, 0.1, 0.1, 0.01);
      }
   }

   /** Before the wheel, which stays where the Potter went into it. */
   @Override
   public BlockPos chest() {
      return new BlockPos(0, 0, GateD1Place.CZ + 4);
   }

   /** For the art: everyone on the steps as {x, y, z, yaw}, in the order of the crowd's bones. */
   public static double[][] crowd(int arrangement) {
      return GateD1Place.of(arrangement).crowd().stream().map(w -> new double[] {w.x(), w.y(), w.z(), w.yaw()}).toArray(double[][]::new);
   }

   // ---------------------------------------------------------------- its shapes

   @Override
   public List<String> shapes() {
      return GateD1Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateD1Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return shape.startsWith("crowd") || shape.equals("rain") ? 90.0 : shape.equals("thumb") ? 14.0 : 10.0;
   }

   @Override
   public List<View> views() {
      return List.of(new View("cut", 0, 0.5, 38, 180, -8), new View("lane", 13, 0.5, 30.5, 104, -8), new View("kiln", 0, 0.5, -7, 104, -14), new View("gate", 0, 0.5, 13, 180, -6),
         new View("yard", 0, 0.5, 0, 180, -14), new View("crowd", 6, 0.5, -12, 225, -10), new View("back", 0, 0.5, -30, 0, -8), new View("above", 0, 24, 38, 180, 32),
         new View("neighbour", 0, 0.5, -8, 180, -2, 14, "neighbour", GateD1Folk.Neighbour.SLAP), new View("crock", 0, 0.5, -8, 180, -2, 14, "crock", GateD1Folk.Crock.SLIP),
         new View("carrier", 0, 0.5, -8, 180, -6, 16, "carrier", GateD1Folk.Carrier.YOKE), new View("likeness", 0, 0.5, -8, 180, -2, 10, "likeness", GateD1Folk.Likeness.CUT),
         new View("wire", 0, 0.5, -8, 180, -10, 12, "potter", GateD1Potter.WIRE), new View("top", 0, 0.5, -8, 180, -10, 20, "potter", GateD1Potter.TOP),
         new View("raise", 0, 0.5, -8, 180, -8, 30, "potter", GateD1Potter.RAISE));
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      NEIGHBOUR = FloorMob.type("gd1", "neighbour", GateD1Folk.Neighbour::new, 0.8F, 2.1F);
      CROCK = FloorMob.type("gd1", "crock", GateD1Folk.Crock::new, 1.3F, 1.9F);
      CARRIER = FloorMob.type("gd1", "carrier", GateD1Folk.Carrier::new, 1.3F, 2.9F);
      LIKENESS = FloorMob.type("gd1", "likeness", GateD1Folk.Likeness::new, 0.7F, 2.0F);
      POTTER = FloorMob.type("gd1", "potter", GateD1Potter::new, 1.9F, 4.2F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(NEIGHBOUR.get(), FloorMob.stats(1.0, 1.0, 0.23).build());
      event.put(CROCK.get(), FloorMob.stats(1.6, 1.0, 0.19).build());
      event.put(CARRIER.get(), FloorMob.stats(6.0, 1.5, 0.22).build());
      event.put(LIKENESS.get(), FloorMob.stats(1.4, 1.0, 0.27).build());
      event.put(POTTER.get(), GateLord.lord(Rank.D, 1.6, 0.26).build());
   }

   @Override
   public int enemies() {
      return 11;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void begin(GateStage stage) {
      GateD1Fight f = new GateD1Fight(stage);
      GateD1Place place = f.place;
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      f.crowd = stage.prop("crowd" + stage.arrangement, 0, 0, GateD1Place.CZ, 0, 0);
      for (GateD1Place.Kiln kiln : place.kilns) {
         f.ovens.add(f.new Oven(kiln));
      }
      double[] seat = place.seat();
      f.sitter = stage.prop("sitter", seat[0], 0, seat[1], 180, 0, 1.1F, 2.0F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            stage.sound(SoundEvents.DECORATED_POT_PLACE, seat[0], 1, seat[1], 1.0F, 1.3F);
            stage.find(hunter);
            stage.after(20, () -> prop.state(2));
         }
      });
      List<double[]> used = new ArrayList<>();
      double[][] at = stage.arrangement == 0 ? new double[][] {{-10, 17}, {2, 9}} : new double[][] {{-17, 18}, {17, 18}};
      boolean carriers = stage.elites(0) > 0;
      if (hunt) {
         this.put(stage, f, used, 1, at[0], stage.count(2), stage.count(1), carriers);
         this.put(stage, f, used, 2, at[1], stage.count(2), stage.count(1), carriers);
      } else {
         this.put(stage, f, used, 1, at[0], stage.count(3), stage.count(2), carriers);
         this.put(stage, f, used, 2, at[1], stage.count(4), stage.count(2), carriers);
         f.stopUp();
         f.seated = stage.prop("potter", 0, 0, GateD1Place.CZ, 180, 1);
      }
   }

   /** A group round a kiln's tiles. The first of the first group stands on them with its hands to the fire. */
   private void put(GateStage stage, GateD1Fight f, List<double[]> used, int group, double[] mid, int neighbours, int crocks, boolean carrier) {
      GateD1Place.Kiln kiln = f.place.heat(mid[0], mid[1]);
      if (group == 1 && kiln != null) {
         double x = kiln.outX(kiln.r() + 4.0, 0), z = kiln.outZ(kiln.r() + 4.0, 0);
         GateD1Folk first = stage.add(group, NEIGHBOUR.get(), x, 0, z, GateD1Fight.yaw(kiln.x() - x, kiln.z() - z));
         used.add(new double[] {x, z});
         if (first != null) {
            first.clay.heat = first.clay.full * 0.55;
            first.flag(GateD1Clay.DRYING, true);
         }
         neighbours--;
      }
      for (int i = 0; i < neighbours + crocks; i++) {
         EntityType<? extends GateD1Folk> type = i >= neighbours ? CROCK.get() : i == 0 && carrier ? CARRIER.get() : NEIGHBOUR.get();
         double[] spot = this.spot(f.place, used, mid, type == NEIGHBOUR.get() ? 0.5 : 0.9);
         stage.add(group, type, spot[0], 0, spot[1], GateD1Fight.yaw(-spot[0], 36 - spot[1]) + (float)(Sculpt.hash(i, group, 4) - 0.5) * 60);
      }
   }

   /** Free level ground near the middle of a group, off the tiles and away from the others. */
   private double[] spot(GateD1Place place, List<double[]> used, double[] mid, double half) {
      for (int k = 6; k < 600; k++) {
         double a = k * 2.39996, r = 0.62 * Math.sqrt(k), x = mid[0] + Math.cos(a) * r, z = mid[1] + Math.sin(a) * r;
         if (z < 3.5 || !place.fits(x, z, half + 0.3) || place.heat(x, z) != null || indoors(place, x, z)) {
            continue;
         }
         boolean free = true;
         for (double[] other : used) {
            free &= Math.hypot(other[0] - x, other[1] - z) > 2.6;
         }
         if (free) {
            double[] spot = {x, z};
            used.add(spot);
            return spot;
         }
      }
      return mid;
   }

   private static boolean indoors(GateD1Place place, double x, double z) {
      for (GateD1Place.House h : place.houses) {
         if (x >= h.x0() && x <= h.x1() && z >= h.z0() && z <= h.z1()) {
            return true;
         }
      }
      return false;
   }

   @Override
   protected void lord(GateStage stage) {
      GateD1Fight f = GateD1Fight.of(stage);
      double[] at = {0, GateD1Place.CZ};
      if (f.seated != null) {
         f.seated.discard();
         f.seated = null;
      } else if (stage.clear == GateRoll.Clear.HUNT) {
         double[] free = f.place.near(0, stage.arrangement == 0 ? 14 : 11, 1.3);
         at = free == null ? at : free;
      }
      stage.lord(POTTER.get(), at[0], 0, at[1], 0);
      stage.sound(SoundEvents.GRINDSTONE_USE, at[0], 2, at[1], 3.0F, 0.5F);
      stage.after(40, () -> {
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 3, GateD1Place.CZ, 4.0F, 2.0F);
         stage.sound(SoundEvents.TRIDENT_RETURN, 0, 3, GateD1Place.CZ, 2.0F, 1.8F);
      });
   }

   @Override
   protected void opened(GateStage stage) {
      GateD1Fight f = GateD1Fight.of(stage);
      if (f != null) {
         f.letThrough();
      }
   }

   @Override
   protected void tick(GateStage stage) {
      GateD1Fight f = GateD1Fight.of(stage);
      if (f != null) {
         f.tick();
      }
   }

   @Override
   public int endingTicks() {
      return 260;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      GateD1Fight f = GateD1Fight.of(stage);
      if (f != null) {
         f.ending(t);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateD1Fight.forget(stage);
   }
}
