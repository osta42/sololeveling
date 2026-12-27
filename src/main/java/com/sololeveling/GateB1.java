package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate b1, the Amber Court (docs/gates/b1-amber-court.md): a hive that is a palace, and a queen in it who lets no heir hatch.
 * Honey holds: hunters, courtiers, and at last her.
 */
public final class GateB1 extends GatePlan {
   /** Moods, for sky, fog and light. */
   public static final int AMBER = 0, WINTER = 1, HUSH = 2, LAST_AUDIENCE = 3, LATE = 4;
   private static final int USHER = 0, CUP = 1, CHANDLER = 2, SEALER = 3;
   /** Her throne's comb, asleep. */
   private static final Vec3 SLEEPS = new Vec3(0, 14, -55);
   private static DeferredHolder<EntityType<?>, EntityType<GateB1Court.Usher>> usher;
   private static DeferredHolder<EntityType<?>, EntityType<GateB1Court.Cupbearer>> cupbearer;
   private static DeferredHolder<EntityType<?>, EntityType<GateB1Court.Chandler>> chandler;
   private static DeferredHolder<EntityType<?>, EntityType<GateB1Court.Sealer>> sealer;
   private static DeferredHolder<EntityType<?>, EntityType<GateB1Queen>> queen;

   public GateB1() {
      super("b1", 0xE8A83A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:honey_block", 12, 24), GateSpoils.e("minecraft:honeycomb", 24, 48), GateSpoils.e("alexscaves:amber", 8, 16));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-65, -14, -67, 65, 80, 66);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 58);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, GateB1Place.CZ);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return arrangement == 0 ? new BlockPos(-42, 0, 36) : new BlockPos(0, 0, 30);
   }

   /** After a hold on the Doorstep: the one floor near both cells that both arrangements have. */
   @Override
   public BlockPos chest(GateRoll.Clear clear) {
      return clear == GateRoll.Clear.HOLD ? new BlockPos(0, 0, 54) : this.chest();
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateB1Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.HONEYCOMB_BLOCK, Blocks.WAXED_CUT_COPPER, Blocks.OCHRE_FROGLIGHT);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.FALLING_HONEY;
   }

   /** Warm motes out of its ring, as from a lit window. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      double a = level.random.nextDouble() * Math.PI * 2, r = ring * Math.sqrt(level.random.nextDouble()) * 0.8;
      level.sendParticles(dust(0xFFCF70, 1.2F), at.x + Math.cos(a) * r, at.y + Math.sin(a) * r, at.z, 2, 0.2, 0.2, 1.4, 0);
   }

   private static DustParticleOptions dust(int colour, float size) {
      return new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size);
   }

   @Override
   protected int fallBelow(GateStage stage) {
      return -5;
   }

   @Override
   public float fallCost() {
      return 0.10F;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      double floor = GateB1Place.of(stage.arrangement).ground(x, z);
      return !Double.isNaN(floor) && y > floor - 1.2 && y < floor + 6;
   }

   /** Nobody digs away the ways over the lake. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      boolean tongue = Math.abs(at.getX()) <= 6 && at.getZ() >= -4 && at.getZ() <= 5, bridge = GateB1Place.of(stage.arrangement).bridge.near(at.getX(), at.getZ())[0] <= 4.5;
      return at.getY() > 0 || !tongue && !bridge;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      List<String> all = new ArrayList<>(GateB1Shapes.NAMES);
      for (String one : List.of("queen", "usher", "cupbearer", "chandler", "sealer")) {
         if (!all.contains(one)) {
            all.add(one);
         }
      }
      return all;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateB1Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "comb", "comblet", "kept", "swarm", "queen", "day", "young", "lake", "pale" -> 130.0;
         case "larder", "lid", "seventh", "caps" -> 90.0;
         default -> 40.0;
      };
   }

   /** The hall's bones that belong to only one arrangement: its art hides the other's. */
   public static String[] only(int arrangement) {
      SculptProps s = new SculptProps();
      GateB1Shapes.carve("hall", s);
      return s.bones.stream().map(b -> b.name).filter(n -> n.startsWith("a" + arrangement + "_")).toArray(String[]::new);
   }

   @Override
   public List<View> views() {
      return List.of(new View("doorstep", 0, 0.5, 58, 180, -14), new View("court", 0, 0.5, 3, 180, -12), new View("lid", 0, 0.5, -22, 180, -80), new View("pouring", -33, 0.5, 42, 100, -10),
         new View("sealed", 33, -2.5, 41, 260, -8), new View("nursery", -49, 5.5, 5, 180, -12), new View("street", 0, 0.5, 44, 180, -8),
         new View("needle", 0, 0.5, -20, 180, 0, 12, "usher", GateB1Court.Usher.NEEDLE), new View("tails", 0, 0.5, -20, 180, 0, 12, "usher", GateB1Court.Usher.TAILS),
         new View("last", 0, 0.5, -20, 180, 0, 20, "usher", GateB1Court.Usher.LAST), new View("ladle", 0, 0.5, -20, 180, 0, 16, "cupbearer", GateB1Court.Cupbearer.LADLE),
         new View("shove", 0, 0.5, -20, 180, 0, 13, "cupbearer", GateB1Court.Cupbearer.SHOVE), new View("flat", 0, 0.5, -20, 180, 0, 20, "cupbearer", GateB1Court.Cupbearer.FLAT),
         new View("door", 0, 0.5, -20, 180, 0, 18, "chandler", GateB1Court.Chandler.DOOR), new View("wall", 0, 0.5, -20, 180, 0, 12, "chandler", GateB1Court.Chandler.WALL),
         new View("wicks", 0, 0.5, -20, 180, 0, 18, "chandler", GateB1Court.Chandler.WICKS), new View("stamp", 0, 0.5, -20, 180, -4, 20, "sealer", GateB1Court.Sealer.STAMP),
         new View("cross", 0, 0.5, -20, 180, -4, 16, "sealer", GateB1Court.Sealer.CROSS), new View("sealing", 0, 0.5, -20, 180, -4, 20, "sealer", GateB1Court.Sealer.SEALED),
         new View("reap", 0, 0.5, -18, 180, -8, 16, "queen", GateB1Queen.REAP), new View("sting", 0, 0.5, -18, 180, -8, 21, "queen", GateB1Queen.STING),
         new View("descent", 0, 0.5, -14, 180, -16, 22, "queen", GateB1Queen.DESCENT), new View("decree", 0, 0.5, -18, 180, -10, 40, "queen", GateB1Queen.DECREE),
         new View("gale", 0, 0.5, -14, 180, -8, 60, "queen", GateB1Queen.GALE), new View("kept", 0, 0.5, -18, 180, -8, 24, "queen", GateB1Queen.KEPT),
         new View("mired", 0, 0.5, -18, 180, -4, 30, "queen", GateB1Queen.MIRED));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      usher = FloorMob.type("gb1", "usher", GateB1Court.Usher::new, 0.7F, 2.1F);
      cupbearer = FloorMob.type("gb1", "cupbearer", GateB1Court.Cupbearer::new, 1.3F, 1.8F);
      chandler = FloorMob.type("gb1", "chandler", GateB1Court.Chandler::new, 1.6F, 2.4F);
      sealer = FloorMob.type("gb1", "sealer", GateB1Court.Sealer::new, 1.4F, 3.5F);
      queen = FloorMob.type("gb1", "queen", GateB1Queen::new, 2.6F, 7.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(usher.get(), FloorMob.stats(1.0, 1.0, 0.29).build());
      event.put(cupbearer.get(), FloorMob.stats(0.7, 0.9, 0.23).build());
      event.put(chandler.get(), FloorMob.stats(2.2, 1.4, 0.20).build());
      event.put(sealer.get(), FloorMob.stats(7.0, 1.7, 0.24).build());
      event.put(queen.get(), GateLord.lord(Rank.B, 1.6, 0.27).build());
   }

   @Override
   public int enemies() {
      return 19;
   }

   @Override
   public int sight() {
      return 10;
   }

   @Override
   public int areas() {
      return 2;
   }

   /** She comes and goes by the shafts, on her own. */
   @Override
   public boolean ambushes() {
      return false;
   }

   private static EntityType<? extends GateB1Courtier> kind(int kind) {
      return switch (kind) {
         case USHER -> usher.get();
         case CUP -> cupbearer.get();
         case CHANDLER -> chandler.get();
         default -> sealer.get();
      };
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateB1Fight f = new GateB1Fight(stage);
      GateB1Place place = f.place;
      boolean hold = stage.clear == GateRoll.Clear.HOLD, hunt = stage.clear == GateRoll.Clear.HUNT;
      f.hall = stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      for (int i = 0; i < GateB1Place.COMBS.length; i++) {
         double[] c = GateB1Place.COMBS[i];
         stage.prop(i == 0 ? "comb" : "comblet", c[0], c[2], c[1], (float)c[3], i);
      }
      stage.prop("comblet", -7, 22, 30, 14, 5).size(0.7F);
      stage.prop("comblet", 7, 22, 22, -18, 6).size(0.7F);
      f.seventh = stage.prop("seventh", GateB1Place.SEVENTH[0], 0, GateB1Place.SEVENTH[1], 0, 0);
      f.lid = stage.prop("lid", 0, GateB1Place.LID, GateB1Place.CZ, 0, 0);
      for (GateB1Place.Hall hall : place.halls) {
         f.hatches.put(hall, stage.prop("lid", hall.x(), hall.y() + hall.h(), hall.z(), 0, 0).size(0.7F));
      }
      f.sleeper = stage.prop("queen", SLEEPS.x, SLEEPS.y, SLEEPS.z, 0, 0).size(1.2F);
      if (stage.twist == GateRoll.Twist.TIME_LIMIT) {
         f.lake = stage.prop("lake", 0, -6.95, GateB1Place.CZ, 0, 0);
      }
      this.sealedHouse(stage, f);
      if (hold) {
         BlockPos at = this.anchor(stage.arrangement);
         f.honey.clear.add(new double[] {at.getX(), at.getZ(), 2.4});
         f.cell = stage.prop("opencell", at.getX(), at.getY(), at.getZ(), 0, 20);
         double[][] larders = stage.arrangement == 0 ? new double[][] {{-50, 26}, {-34, 46}, {-55, 36}} : new double[][] {{-8, 24}, {8, 29}, {-8, 36}};
         for (double[] one : larders) {
            f.larder(one[0], one[1], at.getX(), at.getZ());
         }
         if (stage.arrangement == 1) {
            f.honey.pour(0, 20, 3.0, 0, 0);
            f.honey.pour(4, 40, 3.0, 0, 0);
         }
         return;
      }
      for (double[] one : GateB1Place.LARDERS) {
         f.larder(one[0], one[1], 0, GateB1Place.CZ);
      }
      this.courtiers(stage, f, hunt);
      if (!hunt) {
         double[] g = place.gate;
         f.film = stage.prop("film", g[0], 0, g[1], GateB1Fight.yaw(g[2], g[3]), 0);
         for (int[] at : place.film()) {
            BlockPos pos = stage.middle.offset(at[0], at[1], at[2]);
            if (f.honey.empty(pos)) {
               f.honey.put(pos, Blocks.BARRIER.defaultBlockState());
            }
         }
      }
   }

   /** What is in the Sealed House: the caps, one of them crooked, and the Great Tap; in a red gate the winter that has got in. */
   private void sealedHouse(GateStage stage, GateB1Fight f) {
      GateB1Place.Hall hall = f.place.sealed;
      stage.prop("caps", hall.x(), hall.y(), hall.z(), 0, 0);
      double[] at = new GateB1Place.HallSkin(hall).at(GateB1Shapes.CROOKED_U + (stage.arrangement == 1 ? 48 : 0), GateB1Shapes.CROOKED_V, 0.9),
         in = new GateB1Place.HallSkin(hall).at(GateB1Shapes.CROOKED_U + (stage.arrangement == 1 ? 48 : 0), GateB1Shapes.CROOKED_V, 1.9);
      double cx = at[0], cy = at[1] - 1.2, cz = at[2];
      f.crooked = stage.prop("crooked", cx, cy, cz, GateB1Fight.yaw(in[0] - at[0], in[2] - at[2]), 0, 2.4F, 2.4F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            f.finder = hunter;
            stage.sound(SoundEvents.CANDLE_BREAK, cx, cy + 1, cz, 1.2F, 0.8F);
            stage.sound(SoundEvents.BEE_POLLINATE, cx, cy + 1, cz, 0.7F, 1.9F);
            stage.find(hunter);
         }
      });
      double tx = stage.arrangement == 0 ? 52 : -52, tz = 30;
      stage.prop("tap", tx, hall.y(), tz, GateB1Fight.yaw(hall.x() - tx, hall.z() - tz), 0, 2.4F, 3.4F, (prop, hunter) -> {
         if (stage.won || prop.state() >= 3) {
            return;
         }
         if (!stage.down(3) || f.larders.isEmpty()) {
            stage.sound(SoundEvents.CHAIN_HIT, tx, hall.y() + 2, tz, 1.0F, 0.6F);
            return;
         }
         prop.state(prop.state() + 1);
         stage.sound(SoundEvents.IRON_TRAPDOOR_OPEN, tx, hall.y() + 2, tz, 1.4F, 0.4F + prop.state() * 0.1F);
         if (prop.state() == 3) {
            stage.sound(SoundEvents.HONEY_BLOCK_SLIDE, tx, hall.y() + 5, tz, 2.0F, 0.4F);
            for (int i = 0; i < 2 && i < f.larders.size(); i++) {
               f.larders.get(i).burst(null);
            }
         }
      });
      if (stage.red) {
         this.winter(stage, f, hall);
      }
   }

   /** Snow has broken in through the wall away from the ways in, and lies in drifts. */
   private void winter(GateStage stage, GateB1Fight f, GateB1Place.Hall hall) {
      for (int x = (int)hall.x() - 8; x <= hall.x() + 8; x++) {
         for (int z = (int)hall.z() - 14; z <= hall.z(); z++) {
            if (!hall.holds(x, z, 0) || Double.isNaN(f.place.ground(x, z))) {
               continue;
            }
            double back = z - (hall.z() - 13.8), side = Math.abs(x - hall.x()), h = 7.5 - back * 1.35 - side * side * 0.07 + 1.6 * Sculpt.hash(x, 3, z);
            int full = (int)Math.floor(Math.max(0, h));
            for (int y = 0; y < full; y++) {
               BlockPos at = stage.middle.offset(x, hall.y() + y, z);
               if (f.honey.empty(at)) {
                  f.honey.put(at, (y > 3 && Sculpt.hash(x, y, z) > 0.7 ? Blocks.PACKED_ICE : Blocks.SNOW_BLOCK).defaultBlockState());
               }
            }
            BlockPos top = stage.middle.offset(x, hall.y() + full, z);
            if (h > -2.5 && f.honey.empty(top) && !f.honey.empty(top.below())) {
               f.honey.put(top, Blocks.SNOW.defaultBlockState().setValue(net.minecraft.world.level.block.SnowLayerBlock.LAYERS, Math.clamp((int)((h - full) * 8), 1, 8)));
            }
         }
      }
   }

   // ---------------------------------------------------------------- who stands where

   /** Free to stand here, with a block round it. */
   private static boolean free(GateStage stage, GateB1Fight f, double x, double z) {
      double y = f.place.ground(x, z);
      if (Double.isNaN(y) || y != Math.floor(y) || f.honey.nearest(x, z, 4.6) != null) {
         return false;
      }
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            for (int up = 0; up < 4; up++) {
               BlockPos at = stage.middle.offset((int)Math.round(x) + dx, (int)y + up, (int)Math.round(z) + dz);
               if (!stage.level.getBlockState(at).getCollisionShape(stage.level, at).isEmpty()) {
                  return false;
               }
            }
         }
      }
      return true;
   }

   /** The next free place in a hall, or on the street if there is no hall. */
   private static Vec3 spot(GateStage stage, GateB1Fight f, GateB1Place.Hall hall) {
      Object key = hall == null ? "street" : hall;
      for (int k = f.used.getOrDefault(key, 0); k < 200; k++) {
         double a = k * 2.39996, r = hall == null ? 0 : 3.0 + (k * 1.7) % (hall.r() * 0.866 - 5.5), x = hall == null ? (k % 3 - 1) * 4.5 : hall.x() + Math.cos(a) * r, z = hall == null ? 40 - k / 3 * 3.5 : hall.z() + Math.sin(a) * r;
         if (hall == null && z < 17) {
            break;
         }
         if (free(stage, f, x, z)) {
            f.used.put(key, k + 3);
            return new Vec3(x, f.place.ground(x, z), z);
         }
      }
      return hall == null ? new Vec3(0, 0, 38) : new Vec3(hall.x(), hall.y(), hall.z());
   }

   /** Puts so many of each kind down in one group, asleep; Ushers in pairs that bow to each other. */
   private void post(GateStage stage, GateB1Fight f, int group, GateB1Place.Hall hall, int ushers, int cups, int chandlers, int sealers) {
      for (int i = 0; i < ushers; i += 2) {
         Vec3 at = spot(stage, f, hall);
         boolean pair = i + 1 < ushers;
         stage.add(group, usher.get(), at.x - (pair ? 0.9 : 0), at.y, at.z, pair ? -90 : 0);
         if (pair) {
            stage.add(group, usher.get(), at.x + 0.9, at.y, at.z, 90);
         }
      }
      for (int kind = CUP; kind <= SEALER; kind++) {
         int count = kind == CUP ? cups : kind == CHANDLER ? chandlers : sealers;
         for (int i = 0; i < count; i++) {
            Vec3 at = spot(stage, f, hall);
            stage.add(group, kind(kind), at.x, at.y, at.z, hall == null ? 0 : GateB1Fight.yaw(hall.x() - at.x, hall.z() - at.z));
         }
      }
   }

   private void courtiers(GateStage stage, GateB1Fight f, boolean hunt) {
      GateB1Place place = f.place;
      boolean first = stage.arrangement == 0;
      int s = first ? -1 : 1;
      Mob guest = null;
      GateB1Place.Hall house = place.sealed;
      if (stage.red) {
         guest = stage.pack("mowziesmobs:frostmaw", house.x(), house.y(), house.z() - 1, 0);
      }
      // the Sealer who has no place in its house stands in the second group, in a Chandler's stead; so does a second one
      int more = (stage.elites(1) > 1 ? 1 : 0) + (guest != null ? 1 : 0);
      // the first lesson: one Cupbearer apart, by the door, its back turned, and two Ushers bowing beside it
      double lx = first ? -36 : 0, lz = first ? 40 : 42, y = f.floor(lx, lz);
      stage.add(1, cupbearer.get(), lx, y, lz, first ? 90 : 180);
      stage.add(1, usher.get(), lx + (first ? -1 : -3.4), y, lz + (first ? 3 : 0), first ? 0 : -90);
      stage.add(1, usher.get(), lx + (first ? -1 : -1.6), y, lz + (first ? 4.8 : 0), first ? 180 : 90);
      GateB1Place.Hall one = first ? place.pouring : null, two = first ? place.nursery : place.pouring;
      if (hunt) {
         this.post(stage, f, 1, one, Math.max(0, stage.count(3) - 3), 0, 0, 0);
         int second = stage.count(3);
         this.post(stage, f, 2, two, Math.max(0, second - 1 - more), first ? 0 : 1, first ? 1 : 0, more);
      } else {
         int extra = stage.count(6) - 6;
         this.post(stage, f, 1, one, (first ? 1 : 2) + (extra + 1) / 2, (first ? 2 : 0) + extra / 2, first ? 0 : 1, 0);
         int heavy = first ? 2 : 1;
         this.post(stage, f, 2, two, (first ? 3 : 2) + (extra + 1) / 2, (first ? 1 : 3) + extra / 2, Math.max(0, heavy - more), more);
      }
      // the side way: at work, pressing a cap that has long been shut
      if (guest == null) {
         double sx = house.x() - s * 3, sz = house.z() - 11;
         if (stage.red || !free(stage, f, sx, sz)) {
            Vec3 at = spot(stage, f, house);
            sx = at.x;
            sz = at.z;
         }
         stage.add(3, sealer.get(), sx, house.y(), sz, 180);
         f.sealer = new Vec3(sx, house.y(), sz);
         this.post(stage, f, 3, house, hunt ? 1 : first ? stage.count(3) : 1, hunt || first ? 0 : stage.count(2), 0, 0);
      } else {
         f.sealer = new Vec3(house.x(), house.y(), house.z());
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateB1Fight f = GateB1Fight.of(stage);
      if (f == null) {
         return;
      }
      boolean first = stage.arrangement == 0;
      double[][] from = first ? new double[][] {{-44, 24}, {-31, 40}, {-42, 47}} : new double[][] {{0, 16}, {9, 26}, {-8, 46}};
      if (wave >= 6) {
         Mob guest = stage.pack("mowziesmobs:frostmaw", from[0][0], f.floor(from[0][0], from[0][1]) , from[0][1] + (first ? 3 : 2), 0);
         if (guest != null) {
            return;
         }
      }
      int twice = stage.elites(1) > 1 && wave == 4 ? 1 : 0;
      int[] n = switch (wave) {
         case 1 -> new int[] {3, 0, 0, 0};
         case 2 -> new int[] {2, 2, 0, 0};
         case 3 -> new int[] {2, 1, 1, 0};
         case 4 -> new int[] {0, 2, 2 - twice, twice};
         case 5 -> new int[] {1, 1, 1, 1};
         default -> new int[] {2, 0, 2, 0};
      };
      int ways = wave == 1 ? 1 : wave < 4 ? 2 : 3, put = 0;
      for (int kind = SEALER; kind >= USHER; kind--) {
         int count = kind == SEALER ? n[kind] : stage.count(n[kind]);
         for (int i = 0; i < count; i++) {
            double[] at = from[put % ways];
            double x = at[0], z = at[1];
            // round the place they climb down to, wherever there is room
            for (int k = put; k < put + 40; k++) {
               double a = k * 2.4, r = 0.7 * Math.sqrt(k) + (k == 0 ? 0 : 0.6), px = at[0] + Math.cos(a) * r, pz = at[1] + Math.sin(a) * r;
               if (free(stage, f, px, pz)) {
                  x = px;
                  z = pz;
                  break;
               }
            }
            BlockPos cell = this.anchor(stage.arrangement);
            GateB1Courtier mob = stage.add(stage.waveGroup(), kind(kind), x, f.floor(x, z), z, GateB1Fight.yaw(cell.getX() - x, cell.getZ() - z));
            if (mob != null) {
               mob.flag(GateB1Courtier.DROPS, true);
               mob.rouse();
               stage.sound(SoundEvents.BEEHIVE_EXIT, x, f.floor(x, z) + 5, z, 1.2F, 0.6F);
            }
            put++;
         }
      }
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateB1Fight f = GateB1Fight.of(stage);
      if (f == null) {
         return;
      }
      boolean hold = stage.clear == GateRoll.Clear.HOLD;
      if (f.sleeper != null) {
         f.sleeper.discard();
         f.sleeper = null;
      }
      if (hold) {
         boolean street = stage.arrangement == 1;
         GateB1Place.Hall hall = street ? null : f.place.pouring;
         Vec3 from = street ? new Vec3(0, 28, 6) : new Vec3(hall.x(), hall.y() + hall.h() + 2, hall.z()), to = street ? new Vec3(0, 0.6, 21) : new Vec3(-41, 0.6, 29);
         GateB1Queen she = stage.lord(queen.get(), from.x, from.y, from.z, 0);
         if (she != null) {
            she.arrive(from, to, hall, street);
         }
         if (!street) {
            hatch(stage, hall, 2);
         }
      } else if (stage.clear == GateRoll.Clear.HUNT) {
         Vec3 at = new Vec3(0, 0.6, -36);
         GateB1Queen she = stage.lord(queen.get(), at.x, at.y, at.z, 0);
         if (she != null) {
            she.arrive(at, at, null, false);
         }
         return;
      } else {
         GateB1Queen she = stage.lord(queen.get(), SLEEPS.x, SLEEPS.y, SLEEPS.z, 0);
         if (she != null) {
            she.arrive(SLEEPS, new Vec3(0, 0.6, -44), null, false);
         }
      }
      stage.mood(HUSH);
      stage.after(64, () -> {
         if (!stage.won) {
            stage.mood(AMBER);
         }
      });
   }

   /** Tells the Lid (no hall) or a hall's hatch: 0 shut, 1 open for good, 2 it trembles for a while. */
   static void hatch(GateStage stage, GateB1Place.Hall hall, int state) {
      GateB1Fight f = GateB1Fight.of(stage);
      FloorProp prop = f == null ? null : hall == null ? f.lid : f.hatches.get(hall);
      if (prop == null || prop.state() == 1) {
         return;
      }
      prop.state(state);
      if (state == 2) {
         stage.after(90, () -> {
            if (prop.state() == 2) {
               prop.state(0);
            }
         });
      }
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 10, GateB1Place.CZ, 6.0F, 0.9F - group * 0.12F);
   }

   @Override
   protected void opened(GateStage stage) {
      GateB1Fight f = GateB1Fight.of(stage);
      if (f == null || f.film == null) {
         return;
      }
      FloorProp film = f.film;
      f.film = null;
      film.state(1);
      double[] g = f.place.gate;
      stage.sound(SoundEvents.HONEY_BLOCK_SLIDE, g[0], 3, g[1], 3.0F, 0.4F);
      stage.after(40, () -> {
         for (int[] at : f.place.film()) {
            f.honey.back(stage.middle.offset(at[0], at[1], at[2]));
         }
         stage.sound(SoundEvents.CANDLE_EXTINGUISH, g[0], 2, g[1], 2.0F, 0.6F);
      });
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateB1Fight f = GateB1Fight.of(stage);
      if (f == null) {
         return;
      }
      boolean hold = stage.clear == GateRoll.Clear.HOLD;
      if (phase == 3) {
         stage.mood(LAST_AUDIENCE);
         f.larders.forEach(GateB1Fight.Larder::drunk);
         stage.sound(SoundEvents.CANDLE_EXTINGUISH, 0, 4, GateB1Place.CZ, 4.0F, 0.5F);
      }
      if (phase != 2 || hold) {
         return;
      }
      for (int k = 0; k < 8; k++) {
         stage.after(1 + k * 5, () -> {
            for (double[] c : GateB1Place.SINKS) {
               for (int i = 0; i < 18; i++) {
                  double a = Math.PI * 2 * i / 18, r = 3.6 / Math.max(0.87, Math.cos((a + Math.PI / 6) % (Math.PI / 3) - Math.PI / 6));
                  Vec3 at = stage.world(c[0] + Math.cos(a) * r * 0.87, 0.2, c[1] + Math.sin(a) * r * 0.87);
                  stage.level.sendParticles(dust(0xFFF4E8, 1.8F), at.x, at.y, at.z, 1, 0, 0, 0, 0);
               }
            }
         });
      }
      stage.after(42, () -> {
         if (stage.won) {
            return;
         }
         for (double[] c : GateB1Place.SINKS) {
            f.honey.sink(c[0], c[1]);
         }
         stage.sound(SoundEvents.HONEY_BLOCK_FALL, 0, 0, GateB1Place.CZ, 5.0F, 0.4F);
      });
      // three pieces of comb: her marks were wiped as she turned, so these come a moment later
      stage.after(3, () -> {
         if (stage.won || !(stage.lord() instanceof GateB1Queen she) || !she.isAlive()) {
            return;
         }
         for (int i = 0; i < GateB1Place.FALLEN.length; i++) {
            double[] c = GateB1Place.FALLEN[i];
            Vec3 at = stage.world(c[0], 0, c[1]);
            stage.prop("piece", c[0], 0, c[1], 0, 0);
            she.mark(at.x, at.y, at.z, 2.2, 40, 0.8F, GateB1Courtier.RED, () -> {
               stage.sound(SoundEvents.GENERIC_EXPLODE.value(), c[0], 1, c[1], 1.4F, 1.2F);
               stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEYCOMB_BLOCK.defaultBlockState()), at.x, at.y + 0.6, at.z, 70, 1.4, 0.8, 1.4, 0.2);
               f.fallen(c[0], c[1]);
            });
         }
      });
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      int[] kinds = hunt ? new int[] {USHER, CUP} : stage.arrangement == 0 ? new int[] {USHER, USHER, CUP} : new int[] {USHER, CUP, CHANDLER};
      for (int i = 0; i < stage.count(kinds.length); i++) {
         GateB1Courtier one = stage.add(4, kind(kinds[i % kinds.length]), (i % 3 - 1) * 2.6, 0, 1.5 - i / 3 * 2.4, 180);
         if (one != null) {
            one.rouse();
         }
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateB1Fight f = GateB1Fight.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      this.air(stage, f);
      if (stage.won) {
         return;
      }
      Mob lord = stage.lord();
      int fallen = 0;
      for (int g = 1; g <= 3; g++) {
         fallen += stage.clear != GateRoll.Clear.HOLD && stage.down(g) ? 1 : 0;
      }
      if (lord == null && stage.age % 70 == 0) {
         // the hum under everything: a tone lower for every group that is down
         stage.sound(SoundEvents.BEACON_AMBIENT, 0, 8, GateB1Place.CZ, 6.0F, (float)(0.62 * Math.pow(0.89, fallen)) + (stage.mood() == LATE ? 0.08F : 0));
      }
      if (stage.age % 160 == 30) {
         for (GateB1Place.Hall hall : f.place.halls) {
            stage.sound(SoundEvents.BEE_LOOP, hall.x(), hall.y() + 6, hall.z(), 0.5F, 0.5F);
         }
      }
      if (stage.age % 37 == 0) {
         double[] rope = GateB1Place.ROPES[stage.level.random.nextInt(GateB1Place.ROPES.length)];
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, rope[0], -4, rope[1], 1.2F, 0.6F);
      }
      if (stage.age % 10 == 0) {
         for (int g = 1; g <= 3; g++) {
            this.call(stage, f, g);
         }
      }
      if (f.cell != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.cell.state() != left) {
            f.cell.state(left);
         }
      }
      if (f.lake != null && stage.timeLeft() >= 0 && stage.age % 200 == 0) {
         f.lake.state(Math.min(200, stage.age / 200));
         if (stage.timeLeft() < 20 * 180 && stage.mood() == AMBER) {
            stage.mood(LATE);
         }
      }
      if (f.crooked != null && f.crooked.state() == 0) {
         int beat = stage.age % 180;
         if (beat == 0 || beat == 7 || beat == 14) {
            Vec3 at = f.crooked.position();
            if (stage.level.getEntitiesOfClass(FloorMob.class, new AABB(at, at).inflate(20), m -> m.isAlive() && !m.asleep()).isEmpty()) {
               stage.level.playSound(null, at.x, at.y + 1.2, at.z, SoundEvents.AMETHYST_CLUSTER_STEP, net.minecraft.sounds.SoundSource.AMBIENT, 0.55F, 1.8F);
            }
         }
      }
   }

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake. */
   private void call(GateStage stage, GateB1Fight f, int group) {
      List<FloorMob> all = stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((f.called & bit) == 0) {
         boolean here = all.stream().anyMatch(m -> !m.asleep());
         if (group == 3) {
            here |= stage.near(f.sealer.x, f.sealer.z, 12);
         } else if (group == 1 && stage.arrangement == 1) {
            here |= stage.everyone().stream().anyMatch(p -> Math.abs(stage.x(p.getX())) < 12 && stage.z(p.getZ()) < 45 && stage.z(p.getZ()) > 12);
         } else {
            GateB1Place.Hall hall = group == 1 || stage.arrangement == 1 ? f.place.pouring : f.place.nursery;
            here |= stage.near(hall.x(), hall.z(), hall.r() - 2);
         }
         if (!here) {
            return;
         }
         f.called |= bit;
      }
      int room = Math.max(stage.most() - stage.awake(), stage.awake() == 0 ? 1 : 0);
      for (FloorMob one : all) {
         if (room > 0 && one.asleep()) {
            one.rouse();
            room--;
         }
      }
   }

   /** Motes that drift toward her, drops under the ropes; when it is over, snow. */
   private void air(GateStage stage, GateB1Fight f) {
      if (stage.age % 5 != 0) {
         return;
      }
      ServerLevel level = stage.level;
      boolean winter = stage.mood() == WINTER;
      Mob lord = stage.lord();
      Vec3 her = lord != null && lord.isAlive() ? lord.position().add(0, 4, 0) : stage.world(0, 16, -54);
      for (ServerPlayer one : stage.watchers()) {
         double x = one.getX() + (level.random.nextDouble() - 0.5) * 18, y = one.getY() + level.random.nextDouble() * 6, z = one.getZ() + (level.random.nextDouble() - 0.5) * 18;
         if (winter) {
            level.sendParticles(one, ParticleTypes.SNOWFLAKE, false, x, y + 5, z, 5, 5, 2, 5, 0.01);
            continue;
         }
         Vec3 way = her.subtract(x, y, z).normalize();
         level.sendParticles(one, ParticleTypes.END_ROD, false, x, y, z, 0, way.x, way.y, way.z, 0.03);
         level.sendParticles(one, dust(0xFFCF70, 0.8F), false, x, y, z, 2, 3, 1.5, 3, 0);
      }
      if (!winter && stage.age % 15 == 0) {
         double[] rope = GateB1Place.ROPES[level.random.nextInt(GateB1Place.ROPES.length)];
         Vec3 at = stage.world(rope[0], -6.6, rope[1]);
         level.sendParticles(ParticleTypes.LANDING_HONEY, at.x, at.y, at.z, 8, 1.2, 0, 1.2, 0);
      }
      if (f.finder != null && !stage.won && f.finder.level() == level && f.finder.isAlive()) {
         // she sits on the finder's shoulder
         double a = Math.toRadians(f.finder.yBodyRot);
         level.sendParticles(ParticleTypes.WAX_ON, f.finder.getX() - Math.cos(a) * 0.4, f.finder.getY() + 1.6, f.finder.getZ() - Math.sin(a) * 0.4, 1, 0.05, 0.05, 0.05, 0);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 240;
   }

   /** What a small queen's prop is told: 1 she flies here from so far off and so much higher, 3 she goes up. */
   static int flight(int what, double far, double higher) {
      return what + 10 * Math.clamp(Math.round(far * 4), 0, 999) + 10000 * Math.clamp(Math.round((higher + 32) * 4), 0, 999);
   }

   /** She is kept. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateB1Fight f = GateB1Fight.of(stage);
      if (f == null) {
         return;
      }
      ServerLevel level = stage.level;
      boolean hold = stage.clear == GateRoll.Clear.HOLD;
      Mob lord = stage.lord();
      if (t == 0) {
         f.clear();
         f.grave = !hold ? new Vec3(0, 0, GateB1Place.POOLS[0][1]) : stage.arrangement == 0 ? new Vec3(-46, 0, 43.5) : new Vec3(1.5, 0, 19.5);
         if (stage.mood() != AMBER) {
            stage.mood(AMBER);
         }
      }
      double x = f.grave.x, y = f.grave.y, z = f.grave.z;
      if (f.queen == null) {
         boolean there = lord != null && !lord.isRemoved() && t < 44;
         if (there) {
            // slack in the air, she is drawn back to where she will stay
            Vec3 to = stage.world(x, y + 1.7, z), at = lord.position();
            double k = Math.min(1, 1.0 / Math.max(1, 34 - t) * 1.6);
            lord.setPos(at.x + (to.x - at.x) * k, at.y + (to.y - at.y) * k, at.z + (to.z - at.z) * k);
            lord.setYRot(net.minecraft.util.Mth.approachDegrees(lord.getYRot(), 0, 6));
         } else {
            f.queen = stage.prop("queen", x, y + 1.7, z, 0, 1).size(1.2F);
         }
      }
      if (f.queen != null && t >= 46 && f.queen.state() == 1) {
         f.queen.state(2);
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, x, y + 5, z, 4.0F, 0.5F);
      }
      if (t == 58) {
         f.hall.state(stage.arrangement + 2);
         stage.sound(SoundEvents.HONEY_BLOCK_SLIDE, x, y + 10, z, 5.0F, 0.4F);
      }
      if (t >= 58 && t < 88 && t % 2 == 0) {
         // the column that comes down on her
         Vec3 at = stage.world(x, y, z);
         BlockParticleOption honey = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HONEY_BLOCK.defaultBlockState());
         for (int k = 0; k < 9; k++) {
            level.sendParticles(honey, at.x, at.y + 13 + k * 2.2, at.z, 10, 0.7, 1.2, 0.7, 0);
         }
      }
      if (t == 60) {
         f.kept = stage.prop("kept", x, y, z, 0, 0);
      }
      if (t == 70 && f.queen != null) {
         f.queen.state(3);
      }
      if (t >= 60 && t < 90 && t % 7 == 0) {
         stage.sound(SoundEvents.HONEY_BLOCK_PLACE, x, y + (t - 60) * 0.4, z, 2.4F, 1.0F - (t - 60) * 0.02F);
      }
      if (t == 90) {
         f.kept.state(1);
         stage.sound(SoundEvents.GLASS_BREAK, x, y + 6, z, 6.0F, 0.5F);
         stage.sound(SoundEvents.CALCITE_PLACE, x, y + 6, z, 6.0F, 0.6F);
         stage.prop("pale", 0, -6.9, GateB1Place.CZ, 0, 0);
         Vec3 at = stage.world(x, y + 0.3, z);
         Fx.ring(level, at.x, at.y, at.z, 0xFFF4DC);
         if (f.cell != null && f.cell.state() < 20) {
            f.cell.state(20);
         }
      }
      if (t >= 90 && t <= 114) {
         f.honey.harden(x, z, (t - 89) * 3.0, t == 114);
         this.close(stage, f, t == 114);
      }
      if (t == 104) {
         f.larders.forEach(GateB1Fight.Larder::drunk);
         for (GateB1Place.Hall hall : f.place.halls) {
            stage.sound(SoundEvents.GLASS_BREAK, hall.x(), hall.y() + 6, hall.z(), 2.0F, 0.4F);
         }
      }
      double sx = hold ? this.anchor(stage.arrangement).getX() : GateB1Place.SEVENTH[0], sz = hold ? this.anchor(stage.arrangement).getZ() : GateB1Place.SEVENTH[1] + 1.5, sy = hold ? y + 2.4 : 6.0;
      if (t == 120) {
         if (!hold) {
            f.seventh.state(1);
            stage.after(14, () -> stage.sound(SoundEvents.AMETHYST_BLOCK_HIT, GateB1Place.SEVENTH[0], 0, GateB1Place.SEVENTH[1] + 3, 2.4F, 1.7F));
         } else if (f.cell != null) {
            f.cell.state(21);
         }
      }
      if (t == 130) {
         double top = y + GateB1Shapes.KEPT_HIGH + 1.3;
         f.young = stage.prop("young", x, top, z, GateB1Fight.yaw(sx - x, sz - z), flight(1, Math.hypot(sx - x, sz - z), sy - top)).size(0.25F);
         stage.sound(SoundEvents.BEE_POLLINATE, sx, sy, sz, 1.6F, 2.0F);
      }
      if (t == 158) {
         stage.sound(SoundEvents.BEEHIVE_SHEAR, x, 20, z, 6.0F, 0.5F);
         stage.sound(SoundEvents.ELYTRA_FLYING, x, 20, z, 2.0F, 0.4F);
         hatch(stage, null, 1);
         f.hatches.keySet().forEach(hall -> hatch(stage, hall, 1));
      }
      if (t == 160) {
         stage.mood(WINTER);
         f.young.state(flight(3, 0, 0));
         stage.sound(SoundEvents.BEE_LOOP, x, y + 12, z, 2.0F, 2.0F);
         if (f.finder != null && f.finder.isAlive() && f.finder.level() == level) {
            // two go up, not one
            stage.prop("young", stage.x(f.finder.getX()), stage.y(f.finder.getY()) + 1.7, stage.z(f.finder.getZ()), 0, flight(3, 0, 0)).size(0.25F);
            f.finder = null;
         }
         stage.prop("day", 0, 0, GateB1Place.CZ, 0, GateB1Place.LID);
         for (GateB1Place.Hall hall : f.place.halls) {
            stage.prop("day", hall.x(), hall.y(), hall.z(), 30, hall.h()).size(0.7F);
         }
      }
      if (t == 172) {
         stage.prop("swarm", 0, 2, GateB1Place.CZ, 0, 0);
         for (GateB1Place.Hall hall : f.place.halls) {
            stage.prop("swarm", hall.x(), hall.y() + 1, hall.z(), 90, 1).size(0.5F);
         }
         stage.sound(SoundEvents.BEE_LOOP, 0, 20, GateB1Place.CZ, 4.0F, 1.3F);
         stage.sound(SoundEvents.VEX_AMBIENT, 0, 30, GateB1Place.CZ, 3.0F, 1.6F);
      }
      if (t >= 200 && t < 240) {
         this.pinch(stage, f, (t - 200) * 4, t);
         BlockPos at = this.heart().offset(level.random.nextInt(13) - 6, 0, level.random.nextInt(13) - 6), chest = this.chest(stage.clear), in = stage.middle.offset(at);
         if (!at.equals(chest) && level.getBlockState(in).isAir() && Blocks.SNOW.defaultBlockState().canSurvive(level, in)) {
            f.honey.put(in, Blocks.SNOW.defaultBlockState());
         }
      }
   }

   /** One can walk round her, not through her. No block closes on a hunter. */
   private void close(GateStage stage, GateB1Fight f, boolean last) {
      for (int dx = -6; dx <= 6; dx++) {
         for (int dz = -6; dz <= 6; dz++) {
            double px = Math.round(f.grave.x) + dx, pz = Math.round(f.grave.z) + dz;
            if (!GateB1Place.six(px - f.grave.x, pz - f.grave.z, GateB1Shapes.KEPT_WIDE + 0.2)) {
               continue;
            }
            Vec3 at = stage.world(px, f.grave.y, pz);
            boolean someone = stage.watchers().stream().anyMatch(p -> Math.abs(p.getX() - at.x) < 1.1 && Math.abs(p.getZ() - at.z) < 1.1 && p.getY() < at.y + 4);
            for (int up = 0; up < 4 && !someone; up++) {
               BlockPos pos = stage.middle.offset((int)px, (int)f.grave.y + up, (int)pz);
               if (f.honey.empty(pos)) {
                  f.honey.put(pos, Blocks.BARRIER.defaultBlockState());
               }
            }
         }
      }
      if (last) {
         // whoever is in there still is set down before her
         for (ServerPlayer one : stage.watchers()) {
            if (GateB1Place.six(stage.x(one.getX()) - f.grave.x, stage.z(one.getZ()) - f.grave.z, GateB1Shapes.KEPT_WIDE) && Math.abs(stage.y(one.getY()) - f.grave.y) < 4) {
               Vec3 to = stage.world(f.grave.x, f.grave.y, f.grave.z + 6.5);
               one.teleportTo(stage.level, to.x, to.y, to.z, 180, -20);
            }
         }
      }
   }

   /** The candles of the place go out, ring after ring, from the middle of the Court. */
   private void pinch(GateStage stage, GateB1Fight f, int near, int t) {
      boolean heard = false;
      BoundingBox room = this.room();
      for (int side = -1; side <= 1; side += 2) {
         for (int k = near; k < near + 4; k++) {
            int z = GateB1Place.CZ + side * k;
            if (z < room.minZ() || z > room.maxZ() || side < 0 && k == 0) {
               continue;
            }
            for (int x = room.minX(); x <= room.maxX(); x++) {
               for (int y = -3; y <= 7; y++) {
                  BlockPos at = stage.middle.offset(x, y, z);
                  BlockState now = stage.level.getBlockState(at);
                  if (now.getBlock() instanceof CandleBlock && now.getValue(CandleBlock.LIT)) {
                     f.honey.put(at, now.setValue(CandleBlock.LIT, false));
                     heard = true;
                  }
               }
            }
         }
      }
      if (heard && t % 3 == 0) {
         stage.sound(SoundEvents.CANDLE_EXTINGUISH, 0, 1, GateB1Place.CZ + near, 2.0F, 0.8F);
      }
   }
}
