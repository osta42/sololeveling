package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 13, the Marrow Quarry (docs/floors/13-marrow-quarry.md): a mine in a pale cliff, and the cliff is the head of a
 * dragon three hundred blocks long. Its bones are in {@link Floor13Bones}, the cave in {@link Floor13Ground}, what the
 * quarry brought in {@link Floor13Works}, the drakes that work it in {@link Floor13Mobs} and {@link Floor13Drakes}.
 */
public final class Floor13 extends FloorPlan {
   private static DeferredHolder<EntityType<?>, EntityType<Floor13Mobs.Gnawer>> gnawer;
   private static DeferredHolder<EntityType<?>, EntityType<Floor13Mobs.Hewer>> hewer;
   private static DeferredHolder<EntityType<?>, EntityType<Floor13Mobs.Hauler>> hauler;
   private static DeferredHolder<EntityType<?>, EntityType<Floor13Mobs.Glut>> glut;

   /** Each great bone's place, whose light says whether it is seen yet, and when that comes on (-1: from the start). */
   public record Great(String shape, double x, double y, double z, int level, int when) {
   }

   public static final List<Great> BONES = bones();
   /** The unseen lights that wait for the moment, in the order they come on. Filled as the floor is built. */
   private static volatile List<Floor13Ground.Lamp> row = List.of();

   private final Map<FloorStage, Fight> fights = new WeakHashMap<>();

   public Floor13() {
      super(13);
   }

   private static List<Great> bones() {
      List<Great> all = new ArrayList<>();
      double[] s = Floor13Bones.SKULL_AT, n = Floor13Bones.NECK_AT, h = Floor13Bones.HIP_AT, f = Floor13Bones.FALL_AT;
      all.add(new Great("skull", s[0], s[1], s[2], 12, -1));
      all.add(new Great("jaw", 0, 2, 28, 11, -1));
      all.add(new Great("neck", n[0], n[1], n[2], 13, 58));
      for (int i = 0; i < 7; i++) {
         double[] p = Floor13Bones.pairAt(i);
         all.add(new Great("pair" + (i + 1), p[0], p[1], p[2], 13, Floor13Works.lit(i)));
      }
      all.add(new Great("rib5", f[0], f[1], f[2], 13, Floor13Works.lit(Floor13Bones.FALLS)));
      all.add(new Great("hip", h[0], h[1], h[2], 13, 138));
      return List.copyOf(all);
   }

   public static List<Floor13Ground.Lamp> row() {
      return row;
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-80, -14, -80, 80, 74, 80);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 73);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, -8, -33);
   }

   @Override
   public int fallBelow() {
      return -12;
   }

   @Override
   protected void build(FloorCanvas c) {
      Floor13Ground ground = Floor13Ground.get();
      ground.build(c);
      List<Floor13Ground.Lamp> all = ground.lights(c);
      Floor13Works.build(c, all);
      for (Great b : BONES) {
         int x = (int)Math.round(b.x), y = (int)Math.floor(b.y + 1.2), z = (int)Math.round(b.z);
         if (b.when < 0) {
            c.set(x, y, z, Floor13Ground.light(b.level));
         } else {
            // a bone takes its light from this one place: it comes up in three steps
            c.set(x, y, z, Floor13Ground.light(Floor13Ground.DARK));
            all.add(new Floor13Ground.Lamp(x, y, z, 6, b.when));
            all.add(new Floor13Ground.Lamp(x, y, z, 10, b.when + 3));
            all.add(new Floor13Ground.Lamp(x, y, z, b.level, b.when + 6));
         }
      }
      all.sort(Comparator.comparingInt(Floor13Ground.Lamp::when));
      row = List.copyOf(all);
   }

   // ---------------------------------------------------------------- its shapes

   @Override
   public List<String> shapes() {
      return List.of("skull", "jaw", "neck", "pair1", "pair2", "pair3", "pair4", "pair5", "pair6", "pair7", "rib5", "hip", "hall", "heart", "casks", "tank", "saw", "load", "brake", "scale", "gnawer", "hewer", "hauler", "sled",
         "glut1", "glut2", "glut3", "husk");
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "casks" -> 74;
         case "tank", "saw", "load", "brake", "scale", "sled", "husk" -> 24;
         default -> 60;
      };
   }

   @Override
   protected void shape(String name, SculptProps s) {
      switch (name) {
         case "skull" -> Floor13Bones.skull(s);
         case "jaw" -> Floor13Bones.lowerJaw(s);
         case "neck" -> Floor13Bones.neck(s);
         case "hip" -> Floor13Bones.hips(s);
         case "rib5" -> Floor13Bones.falling(s);
         case "hall" -> {
            s.blocksAt(0, 0, 0, 0);
            Floor13Bones.tail(s);
            Floor13Bones.arm(s);
            Floor13Bones.wings(s);
            Floor13Bones.tidy(s);
            Floor13Works.hall(s);
         }
         case "heart" -> Floor13Works.heart(s);
         case "casks" -> Floor13Works.casks(s);
         case "tank" -> Floor13Works.tank(s);
         case "saw" -> Floor13Works.saw(s);
         case "load" -> Floor13Works.load(s);
         case "brake" -> Floor13Works.brake(s);
         case "scale" -> Floor13Works.scale(s);
         case "gnawer" -> Floor13Drakes.gnawer(s);
         case "hewer" -> Floor13Drakes.hewer(s);
         case "hauler" -> Floor13Drakes.hauler(s);
         case "sled" -> {
            s.blocksAt(0, 0, 0, 0);
            Floor13Drakes.sled(s);
         }
         case "glut1" -> Floor13Drakes.glut(s, 1);
         case "glut2" -> Floor13Drakes.glut(s, .8);
         case "glut3" -> Floor13Drakes.glut(s, .6);
         case "husk" -> Floor13Drakes.husk(s);
         default -> {
            if (name.startsWith("pair")) {
               Floor13Bones.pair(s, name.charAt(4) - '1');
            }
         }
      }
   }

   @Override
   public List<View> views() {
      return List.of(new View("lift", 0, 0.5, 73, 180, -8), new View("yard", 30, 12, 70, 145, 0), new View("cut", 0, 0.5, 31, 112, -2), new View("jaw", 0, 0.5, 38, 180, -4), new View("moment1", 0, 0.5, 20, 180, -14, 70, null, -1),
         new View("moment2", 0, 0.5, 20, 180, -14, 125, null, -1), new View("moment3", 0, 0.5, 6, 180, -28, 170, null, -1), new View("ribs", 8, -7.5, -23, 190, -32, 190, null, -1), new View("gallery", -41.6, 14.5, -36, -90, -14, 190, null, -1),
         new View("east", 50, 0.5, -14, 150, -8, 190, null, -1), new View("hip", 0, 0.5, -52, 180, -14, 190, null, -1), new View("arm", -40, 6, 60, 150, 8), new View("skull", 27, 19, 62, 142, 0), new View("high", 16, 39, 2, 155, 24, 190, null, -1),
         new View("nip", 4, 0.5, 60, 180, 6, 11, "gnawer", Floor13Mobs.Gnawer.NIP), new View("latch", 4, 0.5, 60, 180, 6, 14, "gnawer", Floor13Mobs.Gnawer.LATCH), new View("onback", 4, 0.5, 60, 180, 6, 14, "gnawer", Floor13Mobs.Gnawer.BACK),
         new View("cry", 4, 0.5, 60, 180, 2, 20, "hewer", Floor13Mobs.Drake.CRY), new View("pick", 4, 0.5, 60, 180, 0, 13, "hewer", Floor13Mobs.Hewer.PICK), new View("split", 4, 0.5, 60, 180, 0, 20, "hewer", Floor13Mobs.Hewer.SPLIT),
         new View("throat", 4, 0.5, 60, 180, 0, 20, "hewer", Floor13Mobs.Hewer.THROAT), new View("sweep", 0, 0.5, 60, 180, 0, 26, "hauler", Floor13Mobs.Hauler.SWEEP), new View("swept", 0, 0.5, 60, 180, 0, 33, "hauler", Floor13Mobs.Hauler.SWEEP),
         new View("trample", 0, 0.5, 60, 180, 0, 20, "hauler", Floor13Mobs.Hauler.TRAMPLE), new View("sit", 0, 0.5, 60, 180, 0, 20, "hauler", Floor13Mobs.Hauler.SIT), new View("butt", 0, 0.5, 60, 180, 0, 14, "glut", Floor13Mobs.Glut.BUTT),
         new View("spill", 0, 0.5, 60, 180, 0, 20, "glut", Floor13Mobs.Glut.SPILL), new View("belly", 0, 0.5, 60, 180, 0, 26, "glut", Floor13Mobs.Glut.BELLY),
         new View("hurl", 4, 0.5, 60, 180, 0, 22, "hewer", Floor13Mobs.Hewer.HURL), new View("dig", 4, 0.5, 60, 180, 0, 14, "hewer", Floor13Mobs.Hewer.DIG), new View("rise", 4, 0.5, 60, 180, 0, 17, "hewer", Floor13Mobs.Hewer.RISE),
         new View("cast", 0, 0.5, 60, 180, 0, 31, "hauler", Floor13Mobs.Hauler.CAST), new View("wheel", 0, 0.5, 60, 180, 0, 24, "hauler", Floor13Mobs.Hauler.WHEEL), new View("gulp", 0, 0.5, 60, 180, 0, 17, "glut", Floor13Mobs.Glut.GULP),
         new View("choke", 0, 0.5, 60, 180, 0, 16, "glut", Floor13Mobs.Glut.CHOKE), new View("roll", 0, 0.5, 60, 180, 0, 33, "glut", Floor13Mobs.Glut.ROLL), new View("pounce", 4, 0.5, 60, 180, 0, 10, "gnawer", Floor13Mobs.Gnawer.POUNCE));
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   protected void register() {
      gnawer = FloorMob.type(13, "gnawer", Floor13Mobs.Gnawer::new, 1.2F, 1.0F);
      hewer = FloorMob.type(13, "hewer", Floor13Mobs.Hewer::new, 1.8F, 2.3F);
      hauler = FloorMob.type(13, "hauler", Floor13Mobs.Hauler::new, 2.6F, 3.4F);
      glut = FloorMob.type(13, "glut", Floor13Mobs.Glut::new, 2.8F, 3.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      var stiff = net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE;
      event.put(gnawer.get(), FloorMob.stats(0.5, 1.0, 0.33).build());
      event.put(hewer.get(), FloorMob.stats(1.0, 1.0, 0.23).add(stiff, 0.5).build());
      event.put(hauler.get(), FloorMob.stats(2.5, 1.0, 0.18).add(stiff, 1.0).build());
      event.put(glut.get(), FloorMob.stats(3.0, 1.0, 0.20).add(stiff, 1.0).build());
   }

   /** Its far end was missing at 8 chunks (test T10, 2026-12-24). */
   @Override
   public int sight() {
      return 10;
   }

   @Override
   public int enemies() {
      return 14;
   }

   /** Each placed drake: its group, what it is (0 Gnawer, 1 Hewer, 2 Hauler, 3 Glut), x, z and where it looks. Its height is the ground's. */
   public static final double[][] PLACED = {{2, 1, -30, -23, 90}, {2, 1, -30, -30, 90}, {3, 2, 6, -36, 20}, {3, 0, -4, -37, -30}, {4, 1, 40.6, -37.4, 90}, {4, 1, 40.6, -42.6, 90}, {4, 0, 47, -38, 70}, {5, 2, 47.5, -53.5, 10}, {5, 1, 39.5, -57, 90}, {5, 0, 53, -52, 30},
      {6, 3, 0, -67, 0}};
   /** Where the three of the first group let go of the neck. */
   public static final double[][] DROPS = {{-3.4, 12, -2}, {3.6, 12, -5}, {0, 11, 2}};

   private EntityType<? extends FloorMob> kind(int k) {
      return switch (k) {
         case 0 -> gnawer.get();
         case 1 -> hewer.get();
         case 2 -> hauler.get();
         default -> glut.get();
      };
   }

   // ---------------------------------------------------------------- one fight

   private static final class Fight {
      FloorProp hall, skull, jaw, rib, heart, casks, tank, saw, scale;
      final FloorProp[] loads = new FloorProp[5];
      final List<FloorProp> brakes = new ArrayList<>();
      /** Ticks since the moment began, -1 before it. */
      int moment = -1;
      int lamp, inside, quiet, sinceFour = -1, falling = -1, afterWin, eye = -1, note = 120;
      boolean first, rib5, inMouth;
      final boolean[] woken = new boolean[8];
      int extra;
   }

   private static double floorAt(double x, double z) {
      double h = Floor13Ground.walk((int)Math.round(x), (int)Math.round(z));
      return h == Floor13Ground.NONE ? 0 : h;
   }

   @Override
   protected void begin(FloorStage stage) {
      Fight f = new Fight();
      this.fights.put(stage, f);
      // as it was laid: the lamps dark, nothing lying in the east cut
      for (Floor13Ground.Lamp l : row) {
         this.light(stage, l.x(), l.y(), l.z(), Floor13Ground.DARK);
      }
      for (int[] c : fallen()) {
         BlockPos at = stage.middle.offset(c[0], c[1], c[2]);
         if (stage.level.getBlockState(at).is(Blocks.BARRIER)) {
            stage.level.setBlock(at, Blocks.AIR.defaultBlockState(), 2);
         }
      }
      f.hall = stage.prop("hall", 0, 0, 0, 0, 0);
      for (Great b : BONES) {
         FloorProp p = stage.prop(b.shape, b.x, b.y, b.z, 0, 0);
         switch (b.shape) {
            case "skull" -> f.skull = p;
            case "jaw" -> f.jaw = p;
            case "rib5" -> f.rib = p;
            default -> {
            }
         }
      }
      double[] h = Floor13Works.HEART, t = Floor13Works.TANK, w = Floor13Works.SAW, y = Floor13Works.SCALE;
      f.heart = stage.prop("heart", h[0], h[1], h[2], 0, 0);
      f.casks = stage.prop("casks", t[0], t[1], Floor13Works.CASKS_Z, 0, 0);
      f.tank = stage.prop("tank", t[0], t[1], t[2], 0, 0);
      f.saw = stage.prop("saw", w[0], w[1], w[2], 0, 0);
      f.scale = stage.prop("scale", y[0], y[1], y[2], 0, 0);
      for (int i = 0; i < 5; i++) {
         double[] l = Floor13Works.LOADS[i];
         f.loads[i] = stage.prop("load", l[0], l[2] + Floor13Works.HANG, l[1], 0, 0);
      }
      for (double[] b : Floor13Works.BRAKES) {
         int load = (int)b[0];
         f.brakes.add(stage.prop("brake", b[1], b[2], b[3], (float)b[4], 0, 1.0F, 2.4F, (brake, hunter) -> this.loose(stage, f, load)));
      }
      for (double[] m : PLACED) {
         stage.add((int)m[0], this.kind((int)m[1]), m[2], floorAt(m[2], m[3]), m[3], (float)m[4]);
      }
      // three Gnawers hang in the neck and come down
      stage.owe(3);
      f.extra = stage.hunters().size() >= 3 ? 1 : 0;
   }

   private void light(FloorStage stage, int x, int y, int z, int level) {
      BlockPos at = stage.middle.offset(x, y, z);
      var now = stage.level.getBlockState(at);
      var then = Floor13Ground.light(level);
      // only ever in place of air or another light
      if (now != then && (now.isAir() || now.is(Blocks.LIGHT))) {
         stage.level.setBlock(at, then, 2);
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(FloorStage stage) {
      Fight f = this.fights.get(stage);
      if (f == null) {
         return;
      }
      this.moment(stage, f);
      this.air(stage, f);
      if (stage.won) {
         this.ending(stage, f);
         return;
      }
      this.wakes(stage, f);
      this.fifth(stage, f);
   }

   private static boolean at(FloorStage stage, ServerPlayer p, double x0, double x1, double z0, double z1) {
      double x = stage.x(p.getX()), z = stage.z(p.getZ());
      return x >= x0 && x <= x1 && z >= z0 && z <= z1;
   }

   private static boolean any(FloorStage stage, double x0, double x1, double z0, double z1) {
      return stage.everyone().stream().anyMatch(p -> at(stage, p, x0, x1, z0, z1));
   }

   // ---------------------------------------------------------------- the moment

   private void moment(FloorStage stage, Fight f) {
      if (f.moment < 0) {
         if (any(stage, -40, 80, -80, 8)) {
            f.inside++;
         }
         if (any(stage, -9, 9, 8, 24) || f.inside > 600 || any(stage, -80, 80, -80, 4)) {
            f.moment = 0;
            f.jaw.state(1);
            f.skull.state(1);
            f.hall.state(1);
            f.heart.state(1);
            stage.sound(SoundEvents.ANVIL_LAND, 0, 8, 40, 0.7F, 0.5F);
            stage.sound(SoundEvents.IRON_GOLEM_DAMAGE, 0, 8, 20, 1.6F, 0.5F);
            for (int i = 0; i < 9; i++) {
               int side = i % 2 == 0 ? -7 : 7;
               stage.after(2 + i * 2, () -> stage.sound(SoundEvents.BONE_BLOCK_HIT, side, 3, 26, 2.0F, 0.55F + stage.level.random.nextFloat() * 0.2F));
            }
            // dust from the seam of the palate
            for (int z = 12; z < 45; z += 2) {
               Vec3 p = stage.world(0, 11, z);
               stage.level.sendParticles(ParticleTypes.WHITE_ASH, p.x, p.y, p.z, 24, 0.25, 0.4, 0.6, 0.02);
               stage.level.sendParticles(Floor13Mobs.DUST, p.x, p.y, p.z, 4, 0.2, 0.1, 0.5, 0.02);
            }
         }
         return;
      }
      int t = f.moment++;
      List<Floor13Ground.Lamp> all = row;
      for (int n = 0; f.lamp < all.size() && all.get(f.lamp).when() <= t && n < 9; n++) {
         Floor13Ground.Lamp l = all.get(f.lamp++);
         this.light(stage, l.x(), l.y(), l.z(), l.level());
      }
      if (t > 160) {
         return;
      }
      List<Floor13Works.Light> lamps = Floor13Works.ROW;
      for (Floor13Works.Light l : lamps) {
         if (l.when() == t && l.kind() != Floor13Works.STAND && l.kind() != Floor13Works.FOOTLAMP) {
            float low = l.kind() == Floor13Works.NECK ? 1.25F - (t - 40) * 0.008F : 0.9F;
            stage.sound(SoundEvents.FIRECHARGE_USE, l.x(), l.y(), l.z(), l.kind() == Floor13Works.RIB ? 0.6F : 1.8F, low + 0.5F);
            Vec3 p = stage.world(l.x(), l.y(), l.z());
            stage.level.sendParticles(ParticleTypes.WHITE_ASH, p.x, p.y, p.z, 6, 0.3, 0.3, 0.3, 0.02);
         }
      }
      for (int i = 0; i < 7; i++) {
         if (t == Floor13Works.lit(i)) {
            stage.sound(SoundEvents.BONE_BLOCK_HIT, 0, 20, Floor13Bones.PAIRS[i], 4.0F, 0.92F - i * 0.06F);
            stage.sound(SoundEvents.BELL_RESONATE, 0, 20, Floor13Bones.PAIRS[i], 0.7F, 1.0F - i * 0.07F);
         }
      }
      if (t == 144) {
         for (int i = 0; i < 4; i++) {
            stage.sound(SoundEvents.BELL_RESONATE, 0, 16, -33, 4.0F, 0.5F + i * 0.16F);
         }
         stage.sound(SoundEvents.BELL_BLOCK, 0, 16, -33, 2.0F, 0.5F);
      }
   }

   /** The bone that a heavy blow makes ring: the nearest pair of ribs, each with its own note. */
   static void ring(FloorStage stage, double x, double z) {
      int best = 0;
      for (int i = 1; i < 7; i++) {
         if (Math.abs(Floor13Bones.PAIRS[i] - z) < Math.abs(Floor13Bones.PAIRS[best] - z)) {
            best = i;
         }
      }
      if (z < 10 && z > -74) {
         stage.sound(SoundEvents.BONE_BLOCK_HIT, x < 0 ? -33 : 33, 8, Floor13Bones.PAIRS[best], 3.0F, 0.9F - best * 0.065F);
      }
   }

   private void air(FloorStage stage, Fight f) {
      if (stage.age % 8 == 0) {
         for (ServerPlayer p : stage.everyone()) {
            stage.level.sendParticles(p, ParticleTypes.WHITE_ASH, false, p.getX(), p.getY() + 5, p.getZ(), 9, 9, 4, 9, 0.0);
         }
      }
      if (--f.note <= 0) {
         // wind over hollow bones, from another rib each time
         f.note = 160 + stage.level.random.nextInt(140);
         int i = stage.level.random.nextInt(7), side = stage.level.random.nextBoolean() ? 30 : -30;
         stage.sound(SoundEvents.BREEZE_IDLE_GROUND, side, 20, Floor13Bones.PAIRS[i], 1.6F, 0.5F + 0.04F * i);
         stage.after(12, () -> stage.sound(SoundEvents.BONE_BLOCK_HIT, side, 20, Floor13Bones.PAIRS[i], 1.0F, 0.5F));
      }
      if (!stage.won) {
         if (stage.age % 20 == 0) {
            stage.sound(SoundEvents.CHAIN_STEP, Floor13Works.TANK[0], -4, Floor13Works.CASKS_Z, 0.8F, 0.7F);
         }
         if (f.saw.state() == 0 && stage.age % 24 == 0) {
            double[] w = Floor13Works.SAW;
            stage.sound(SoundEvents.GRINDSTONE_USE, w[0], w[1], w[2], 0.7F, stage.age % 48 == 0 ? 0.55F : 0.65F);
            Vec3 at = stage.world(w[0], w[1] - 0.2, w[2]);
            stage.level.sendParticles(Floor13Mobs.DUST, at.x, at.y, at.z, 8, 0.6, 0.1, 1.2, 0.03);
         }
      }
   }

   // ---------------------------------------------------------------- who wakes, and when

   private void wakes(FloorStage stage, Fight f) {
      List<ServerPlayer> hunters = stage.everyone();
      if (!f.first && (any(stage, -32, 32, -80, 4) && hunters.stream().anyMatch(p -> at(stage, p, -32, 32, -80, 4) && stage.y(p.getY()) < 10) || stage.standing() == 0)) {
         this.drop(stage, f);
      }
      int limit = Math.min(9, 5 + Math.max(1, stage.hunters().size())), awake = 0, near = 0;
      for (int g = 0; g <= 6; g++) {
         for (FloorMob mob : stage.group(g)) {
            if (!mob.asleep()) {
               awake++;
               f.woken[g] = true;
               near += hunters.stream().anyMatch(p -> p.distanceToSqr(mob) < 24.0 * 24.0) ? 1 : 0;
            }
         }
      }
      if (stage.age % 5 != 0) {
         return;
      }
      boolean[] call = new boolean[7];
      call[2] = any(stage, -32, 32, -80, -16) || stage.near(-30, -26, 14);
      call[3] = stage.group(2).size() <= 1 && hunters.stream().anyMatch(p -> at(stage, p, -19, 19, -50, -19) && stage.y(p.getY()) < -5);
      call[4] = any(stage, 32, 80, -80, -6);
      call[5] = stage.down(4) && any(stage, 30, 80, -80, -44);
      call[6] = stage.standing() <= 3 && any(stage, -32, 32, -80, -57);
      f.quiet = near == 0 && any(stage, -80, 80, -80, 10) ? f.quiet + 5 : 0;
      if (f.quiet >= 500) {
         // nothing is left over: the next come to the hunters
         f.quiet = 0;
         if (!f.first) {
            this.drop(stage, f);
         } else {
            for (int g = 2; g <= 6; g++) {
               if (!stage.down(g) && !f.woken[g]) {
                  this.rouse(stage, f, g);
                  break;
               }
            }
         }
      }
      for (int g = 2; g <= 6; g++) {
         int size = stage.group(g).size();
         if (call[g] && !f.woken[g] && size > 0 && (awake == 0 || awake + size <= limit)) {
            this.rouse(stage, f, g);
            awake += size;
         }
      }
      // one of a group struck in its sleep wakes the rest of it by itself; the saw stops with them
      if (f.woken[4] && f.sinceFour < 0) {
         f.sinceFour = 0;
         f.saw.state(1);
      }
   }

   private void rouse(FloorStage stage, Fight f, int group) {
      f.woken[group] = true;
      stage.wake(group);
      if (f.extra > 0 && (group == 3 || group == 5)) {
         double x = group == 3 ? -6 : 44, z = group == 3 ? -36 : -60;
         stage.add(0, this.kind(group == 3 ? 1 : 0), x, floorAt(x, z), z, 0);
      }
   }

   private void drop(FloorStage stage, Fight f) {
      f.first = true;
      f.woken[1] = true;
      for (int i = 0; i < 3; i++) {
         double[] d = DROPS[i];
         stage.after(1 + i * 12, () -> {
            stage.sound(SoundEvents.BONE_BLOCK_BREAK, d[0], d[1], d[2], 1.4F, 1.4F);
            Vec3 at = stage.world(d[0], d[1], d[2]);
            stage.level.sendParticles(Floor13Mobs.DUST, at.x, at.y, at.z, 24, 0.5, 0.3, 0.5, 0.05);
            stage.add(0, gnawer.get(), d[0], d[1], d[2], 0);
            stage.paid();
         });
      }
   }

   /** A drake has fallen: those near it cry, and then they are dreadful. */
   void fallen(FloorStage stage, Floor13Mobs.Drake gone) {
      Fight f = this.fights.get(stage);
      for (int g = 0; g <= 6; g++) {
         for (FloorMob mob : stage.group(g)) {
            if (mob != gone && mob instanceof Floor13Mobs.Drake drake && drake.distanceToSqr(gone) < 24.0 * 24.0) {
               drake.mourn();
            }
         }
      }
      if (f == null) {
         return;
      }
      if (gone.group() == 4 && f.falling < 0 && !f.rib5) {
         f.falling = 0;
      }
      if (gone instanceof Floor13Mobs.Glut) {
         // the light runs out of it into the bone it lies on, and for three seconds the hip shines from within
         double x = stage.x(gone.getX()), y = stage.y(gone.getY()), z = stage.z(gone.getZ());
         float yaw = gone.getYRot();
         stage.after(46, () -> stage.prop("husk", x, y, z, yaw, 0));
         BlockPos hip = BlockPos.containing(Floor13Bones.HIP_AT[0], Floor13Bones.HIP_AT[1] + 1.2, Floor13Bones.HIP_AT[2]);
         this.light(stage, hip.getX(), hip.getY(), hip.getZ(), 15);
         stage.after(60, () -> this.light(stage, hip.getX(), hip.getY(), hip.getZ(), 13));
         for (int i = 0; i < 20; i++) {
            int k = i;
            stage.after(3 + i * 3, () -> {
               var dye = new DustParticleOptions(Vec3.fromRGB24(Floor13Mobs.VIOLET).toVector3f(), 2.4F);
               for (int side = -1; side <= 1; side += 2) {
                  Floor13Bones.Line ring = Floor13Bones.hip(side);
                  double[] p = ring.at(ring.length * k / 20.0).p();
                  Vec3 at = stage.world(p[0], p[1], p[2]);
                  stage.level.sendParticles(dye, at.x, at.y, at.z, 24, 1.8, 1.4, 1.8, 0.0);
               }
            });
         }
         stage.sound(SoundEvents.BELL_RESONATE, 0, 10, -67, 3.0F, 0.5F);
         stage.sound(SoundEvents.HONEY_BLOCK_SLIDE, x, y, z, 2.0F, 0.4F);
      }
   }

   // ---------------------------------------------------------------- the fifth rib

   private static final double[][] REST = new double[5][];

   static {
      for (int k = 0; k < 5; k++) {
         double[] p = Floor13Bones.piece(k), a = Floor13Bones.FALL_AT;
         REST[k] = new double[] {p[0] - a[0], p[1] - a[1], Floor13Bones.pieceTurn(k)};
      }
   }

   /** The middle of one of the five pieces of the fifth rib while it stands, counted from the cut, and the way it runs in degrees. */
   public static double[] rest(int k) {
      return REST[k];
   }

   /** The unseen body of the broken rib: three pieces with two ways between them. */
   static List<int[]> fallen() {
      List<int[]> all = new ArrayList<>();
      for (int[] x : new int[][] {{38, 45}, {51, 58}}) {
         for (int i = x[0]; i <= x[1]; i++) {
            for (int z = -41; z <= -39; z++) {
               for (int y = 0; y < 2; y++) {
                  all.add(new int[] {i, y, z});
               }
            }
         }
      }
      return all;
   }

   private void fifth(FloorStage stage, Fight f) {
      if (f.rib5) {
         return;
      }
      if (f.falling < 0) {
         if (f.sinceFour >= 0 && ++f.sinceFour > 500) {
            f.falling = 0;
         }
         return;
      }
      int t = f.falling++;
      if (t == 0) {
         f.rib.state(1);
         f.saw.state(2);
         stage.sound(SoundEvents.BONE_BLOCK_BREAK, 36, 10, -40, 4.0F, 0.5F);
         stage.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 36, 10, -40, 3.0F, 0.5F);
         Vec3 at = stage.world(36, 10, -40);
         stage.level.sendParticles(Floor13Mobs.DUST, at.x, at.y, at.z, 120, 1.2, 0.3, 1.2, 0.3);
         stage.level.sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 30, 1.0, 0.2, 1.0, 0.1);
      }
      if (t % 4 == 0 && t < 60) {
         strip(stage, 37, 63, -43, -37);
      }
      if (t == 20 || t == 38 || t == 50) {
         stage.sound(SoundEvents.WARDEN_STEP, 38, 14, -40, 2.5F, 0.5F);
         stage.sound(SoundEvents.BONE_BLOCK_HIT, 38, 14, -40, 3.0F, 0.5F);
      }
      if (t < 60) {
         return;
      }
      f.rib5 = true;
      for (ServerPlayer p : stage.hunters()) {
         if (at(stage, p, 36.7, 66, -43.3, -36.7) && stage.y(p.getY()) < 6) {
            stage.hurt(p, 0.24F);
         }
      }
      for (int g = 0; g <= 6; g++) {
         for (FloorMob mob : stage.group(g)) {
            double x = stage.x(mob.getX()), z = stage.z(mob.getZ());
            if (x > 36.7 && x < 66 && z > -43.6 && z < -36.4) {
               stage.hurt(mob, 0.4F);
            }
         }
      }
      // nobody is left inside it: they are set down beside it, on the side they are nearer to
      for (ServerPlayer p : stage.everyone()) {
         if (inPiece(stage, p)) {
            Vec3 to = stage.world(stage.x(p.getX()), 0.1, stage.z(p.getZ()) < -40 ? -42.4 : -37.6);
            p.teleportTo(stage.level, to.x, to.y, to.z, p.getYRot(), p.getXRot());
         }
      }
      for (int g = 0; g <= 6; g++) {
         for (FloorMob mob : stage.group(g)) {
            if (inPiece(stage, mob)) {
               Vec3 to = stage.world(stage.x(mob.getX()), 0.1, stage.z(mob.getZ()) < -40 ? -43.6 : -36.4);
               mob.moveTo(to.x, to.y, to.z, mob.getYRot(), 0.0F);
            }
         }
      }
      for (int[] c : fallen()) {
         BlockPos at = stage.middle.offset(c[0], c[1], c[2]);
         if (stage.level.getBlockState(at).isAir() || stage.level.getBlockState(at).is(Blocks.LIGHT)) {
            stage.level.setBlock(at, Blocks.BARRIER.defaultBlockState(), 2);
         }
      }
      for (int x = 38; x < 64; x += 3) {
         Vec3 at = stage.world(x, 0.6, -40);
         stage.level.sendParticles(Floor13Mobs.DUST, at.x, at.y, at.z, 40, 1.4, 0.4, 2.4, 0.3);
         stage.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, 6, 1.4, 0.3, 4.0, 0.02);
         stage.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y + 2, at.z, 60, 2, 2, 6, 0.05);
      }
      stage.sound(SoundEvents.GENERIC_EXPLODE.value(), 50, 1, -40, 4.0F, 0.6F);
      stage.sound(SoundEvents.BONE_BLOCK_BREAK, 50, 1, -40, 4.0F, 0.5F);
      for (int i = 0; i < 7; i++) {
         int k = i;
         stage.after(4 + i * 5, () -> {
            stage.sound(SoundEvents.BELL_RESONATE, k % 2 == 0 ? 20 : -20, 16, Floor13Bones.PAIRS[6 - k], 2.5F, 0.5F + 0.03F * k);
            stage.sound(SoundEvents.BONE_BLOCK_HIT, k % 2 == 0 ? 30 : -30, 10, Floor13Bones.PAIRS[6 - k], 3.0F, 0.5F + 0.05F * k);
         });
      }
   }

   private static boolean inPiece(FloorStage stage, Entity who) {
      double x = stage.x(who.getX()), z = stage.z(who.getZ()), r = who.getBbWidth() / 2 + 0.1;
      return stage.y(who.getY()) < 2.2 && Math.abs(z + 40) < 1.5 + r && (x > 37.5 - r && x < 45.5 + r || x > 50.5 - r && x < 58.5 + r);
   }

   /** The edge of a place where something will land: orange, with a dark rim inside it. */
   private static void strip(FloorStage stage, double x0, double x1, double z0, double z1) {
      var light = new DustParticleOptions(Vec3.fromRGB24(Floor13Mobs.ORANGE).toVector3f(), 1.7F);
      var dark = new DustParticleOptions(Vec3.fromRGB24(Floor13Mobs.RIM).toVector3f(), 1.2F);
      double step = x1 - x0 > 10 ? 0.9 : 0.5;
      for (double x = x0; x <= x1; x += step) {
         for (int k = 0; k < 2; k++) {
            spot(stage, light, x, k == 0 ? z0 : z1);
            spot(stage, dark, x, k == 0 ? z0 + 0.25 : z1 - 0.25);
         }
      }
      for (double z = z0; z <= z1; z += step) {
         for (int k = 0; k < 2; k++) {
            spot(stage, light, k == 0 ? x0 : x1, z);
            spot(stage, dark, k == 0 ? x0 + 0.25 : x1 - 0.25, z);
         }
      }
   }

   private static void spot(FloorStage stage, DustParticleOptions what, double x, double z) {
      Vec3 at = stage.world(x, floorAt(x, z) + 0.15, z);
      Floor13Mobs.dot(stage.level, what, at.x, at.y, at.z);
   }

   // ---------------------------------------------------------------- the loads

   private void loose(FloorStage stage, Fight f, int i) {
      FloorProp load = f.loads[i];
      if (stage.won || load.state() != 0) {
         return;
      }
      load.state(1);
      for (int k = 0; k < Floor13Works.BRAKES.length; k++) {
         if ((int)Floor13Works.BRAKES[k][0] == i) {
            f.brakes.get(k).state(1);
         }
      }
      double[] l = Floor13Works.LOADS[i];
      double x = l[0], z = l[1], y = l[2];
      stage.sound(SoundEvents.CHAIN_BREAK, x, y + 8, z, 2.5F, 0.7F);
      for (int t = 0; t < 20; t += 2) {
         int k = t;
         stage.after(t + 1, () -> {
            if (k % 4 == 0) {
               strip(stage, x - 2, x + 2, z - 2, z + 2);
            }
            stage.sound(SoundEvents.CHAIN_PLACE, x, y + 9, z, 1.6F, 0.9F + k * 0.03F);
         });
      }
      stage.after(22, () -> {
         load.state(2);
         for (ServerPlayer p : stage.hunters()) {
            if (at(stage, p, x - 2.2, x + 2.2, z - 2.2, z + 2.2) && Math.abs(stage.y(p.getY()) - y) < 4) {
               stage.hurt(p, 0.18F);
            }
         }
         for (int g = 0; g <= 6; g++) {
            for (FloorMob mob : stage.group(g)) {
               double reach = 2.0 + mob.getBbWidth() / 2;
               if (Math.abs(stage.x(mob.getX()) - x) < reach && Math.abs(stage.z(mob.getZ()) - z) < reach && Math.abs(stage.y(mob.getY()) - y) < 4) {
                  boolean big = mob instanceof Floor13Mobs.Hauler;
                  stage.hurt(mob, mob instanceof Floor13Mobs.Gnawer ? 1.05F : big ? 0.25F : mob instanceof Floor13Mobs.Glut ? 0.125F : 0.5F);
                  if (big && mob.isAlive()) {
                     ((Floor13Mobs.Hauler)mob).snap();
                  }
               }
            }
         }
         Vec3 at = stage.world(x, y + 0.6, z);
         stage.level.sendParticles(Floor13Mobs.DUST, at.x, at.y, at.z, 160, 1.4, 0.7, 1.4, 0.35);
         stage.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, 14, 1.6, 0.4, 1.6, 0.02);
         Fx.shards(stage.level, at.x, at.y, at.z, 24, 1.0, 0.3, Floor13Mobs.VIOLET);
         stage.sound(SoundEvents.GENERIC_EXPLODE.value(), x, y, z, 2.0F, 0.8F);
         stage.sound(SoundEvents.BONE_BLOCK_BREAK, x, y, z, 3.0F, 0.5F);
         ring(stage, x, z);
      });
   }

   // ---------------------------------------------------------------- the end: the eye

   @Override
   protected void won(FloorStage stage) {
      Fight f = this.fights.get(stage);
      if (f == null) {
         return;
      }
      // the saw, the chain and the taps stop; the lamps go on burning
      f.casks.state(1);
      f.tank.state(1);
      f.saw.state(Math.max(1, f.saw.state()));
      f.hall.state(f.moment >= 0 ? 2 : 0);
      stage.sound(SoundEvents.CHAIN_FALL, Floor13Works.TANK[0], -4, Floor13Works.CASKS_Z, 2.0F, 0.5F);
      if (f.falling >= 0 && !f.rib5) {
         f.falling = Math.max(f.falling, 1);
      }
   }

   private void ending(FloorStage stage, Fight f) {
      // a rib that had begun to fall still falls
      if (f.falling >= 0 && !f.rib5) {
         this.fifth(stage, f);
      }
      if (f.eye < 0) {
         f.inMouth |= any(stage, -10, 10, 8, 48);
         boolean out = f.inMouth && any(stage, -38, 38, 50, 80);
         if (!out && ++f.afterWin < 3600) {
            return;
         }
         f.eye = 0;
         boolean west = stage.everyone().stream().filter(p -> at(stage, p, -40, 40, 48, 80)).findFirst().map(p -> stage.x(p.getX()) < 0).orElse(false);
         f.skull.state(west ? 2 : 3);
         f.jaw.state(2);
         int x = west ? -15 : 15;
         this.light(stage, x, 22, 36, 14);
         this.light(stage, x, 6, 54, 12);
         stage.sound(SoundEvents.BONE_BLOCK_HIT, 0, 6, 40, 1.2F, 0.5F);
         stage.after(120, () -> {
            this.light(stage, x, 22, 36, Floor13Ground.DARK);
            this.light(stage, x, 6, 54, Floor13Ground.DARK);
            stage.sound(SoundEvents.BELL_RESONATE, 0, 20, 34, 4.0F, 0.5F);
            stage.sound(SoundEvents.WARDEN_AMBIENT, 0, 20, 34, 0.8F, 0.5F);
         });
      }
   }
}
