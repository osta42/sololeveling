package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate s5, The Orrery (docs/gates/s5-orrery.md): four small worlds on brass arms round a hanging sun, and the spring that will
 * not let them come into line. The worlds are in {@link GateS5Worlds}; how they travel in {@link GateS5Orbit} and
 * {@link GateS5Path}, who makes them in {@link GateS5Gears}; what stands still in {@link GateS5Place}.
 */
public final class GateS5 extends GatePlan {
   private static DeferredBlock<GateS5Path> path;
   private static DeferredHolder<EntityType<?>, EntityType<GateS5Folk.Rowel>> rowel;
   private static DeferredHolder<EntityType<?>, EntityType<GateS5Folk.Oiler>> oiler;
   private static DeferredHolder<EntityType<?>, EntityType<GateS5Folk.Detent>> detent;
   private static DeferredHolder<EntityType<?>, EntityType<GateS5Folk.Stray>> stray;
   private static DeferredHolder<EntityType<?>, EntityType<GateS5Folk.Governor>> governor;
   private static DeferredHolder<EntityType<?>, EntityType<GateS5Folk.Occulter>> occulter;
   private static DeferredHolder<EntityType<?>, EntityType<GateS5Spring>> mainspring;
   /** Moods ({@code FloorArt.mood}). */
   public static final int CALM = 0, UP = 1, RED = 2, LAST = 3, STILL = 4;
   private static final int GUEST = 50;

   /** What one fight keeps in mind. */
   private static final class Run {
      FloorProp sits, plates, flame;
      int shaking = -1, shakes, rested, quarter, piece;
      boolean loose;
   }

   private static final Map<GateStage, Run> RUNS = new StageMap<>();

   public GateS5() {
      super("s5", 0x5FD8A4);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:clock", 8, 16), GateSpoils.e("minecraft:copper_block", 32, 64), GateSpoils.e("supplementaries:cog_block", 8, 16));
   }

   private static Run run(GateStage stage) {
      return RUNS.computeIfAbsent(stage, s -> new Run());
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-110, -24, -110, 110, 44, 110);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, GateS5Place.QUAY, 104);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, 0);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, 0);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(0, 0, 4);
   }

   @Override
   public double lordReach() {
      return 13.0;
   }

   @Override
   public int fallBelow() {
      return -14;
   }

   @Override
   public int sight() {
      return 14;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateS5Place.build(canvas, arrangement);
   }

   static BlockState path() {
      return path.get().defaultBlockState();
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      return false;
   }

   /** Ground that stays where it is: the quays and the ring, and the table while it is whole. */
   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      double d = Math.hypot(x, z);
      GateS5Gears g = GateS5Gears.of(stage);
      return d > 98.5 || d < 7.0 || d < 14.0 && g != null && !g.hub;
   }

   @Override
   protected void fell(FloorStage stage, ServerPlayer player) {
      GateS5Gears g = GateS5Gears.of((GateStage)stage);
      if (g != null) {
         g.back(player);
      }
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.DARK_PRISMARINE, Blocks.GOLD_BLOCK);
   }

   @Override
   public ParticleOptions leak() {
      return new DustParticleOptions(Vec3.fromRGB24(0x8FE8C0).toVector3f(), 0.8F);
   }

   // ---------------------------------------------------------------- shapes

   @Override
   protected void shape(String name, SculptProps s) {
      GateS5Shapes.make(name, s);
   }

   @Override
   public List<String> shapes() {
      List<String> all = new ArrayList<>(List.of("hall", "plates", "mark", "lane", "wave", "third", "pool", "moon", "piece", "disc", "arbor", "toy", "spring", "mainspring"));
      all.addAll(GateS5Folk.names());
      for (int way = 0; way < GateS5Orbit.WAYS; way++) {
         all.add("gear" + way + 0);
         all.add("gear" + way + 1);
      }
      return all;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "arbor", "toy", "spring" -> 12.0;
         case "plates", "third" -> 60.0;
         // these stand in the middle and are drawn where their world is
         default -> GateS5Folk.names().contains(shape) || "mainspring".equals(shape) ? 24.0 : 130.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("quay", 0, GateS5Place.QUAY + 0.5, 105, 180, 8), new View("reef", 0, 3, 92, 180, 6), new View("table", -6, 0.5, 11, 210, -12), new View("under", 40, -14, 60, 146, -10), new View("above", 70, 40, 80, 139, 24),
         new View("rowel", 0, 0.5, 4, 180, 0, 24, "rowel", GateS5Folk.Rowel.ROLL), new View("oiler", 0, 0.5, 4, 180, 0, 12, "oiler", GateS5Folk.Oiler.SPILL),
         new View("detent", 0, 0.5, 5, 180, 0, 12, "detent", GateS5Folk.Detent.FRO), new View("stray", 0, 0.5, 4, 180, 0, 10, "stray", GateS5Folk.Stray.FALL),
         new View("governor", 0, 0.5, 6, 180, -4, 60, "governor", GateS5Folk.Governor.WHIRL), new View("occulter", 0, 0.5, 6, 180, -4, 10, "occulter", GateS5Folk.Occulter.EDGE),
         new View("mainspring", 0, 0.5, 10, 180, -12, 40, "mainspring", GateS5Spring.CHAIN + 2), new View("sweep", 0, 0.5, 11, 180, -8, 50, "mainspring", GateS5Spring.SWEEP));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      path = Refinery.BLOCKS.register("gs5_path", () -> new GateS5Path(GateS5Path.like()));
      NeoForge.EVENT_BUS.addListener(GateS5Orbit::carry);
      rowel = FloorMob.type("gs5", "rowel", GateS5Folk.Rowel::new, 0.8F, 1.5F);
      oiler = FloorMob.type("gs5", "oiler", GateS5Folk.Oiler::new, 0.8F, 1.9F);
      detent = FloorMob.type("gs5", "detent", GateS5Folk.Detent::new, 0.8F, 2.7F);
      stray = FloorMob.type("gs5", "stray", GateS5Folk.Stray::new, 0.9F, 0.9F);
      governor = FloorMob.type("gs5", "governor", GateS5Folk.Governor::new, 1.3F, 3.6F);
      occulter = FloorMob.type("gs5", "occulter", GateS5Folk.Occulter::new, 1.4F, 3.6F);
      mainspring = FloorMob.type("gs5", "mainspring", GateS5Spring::new, 2.0F, 7.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(rowel.get(), FloorMob.stats(0.8, 0.8, 0.30).build());
      event.put(oiler.get(), FloorMob.stats(1.0, 0.9, 0.22).build());
      event.put(detent.get(), FloorMob.stats(1.2, 1.0, 0.24).build());
      event.put(stray.get(), FloorMob.stats(0.6, 0.8, 0.30).build());
      event.put(governor.get(), FloorMob.stats(6.0, 1.2, 0.21).build());
      event.put(occulter.get(), FloorMob.stats(7.0, 1.3, 0.19).build());
      event.put(mainspring.get(), GateLord.lord(Rank.S, 1.6, 0.28).build());
   }

   private static EntityType<? extends GateS5Folk> type(char kind) {
      return switch (kind) {
         case 'o' -> oiler.get();
         case 'd' -> detent.get();
         case 's' -> stray.get();
         case 'G' -> governor.get();
         case 'O' -> occulter.get();
         default -> rowel.get();
      };
   }

   @Override
   public int enemies() {
      return 30;
   }

   @Override
   public int areas() {
      return 4;
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- the beginning

   private static final String[] GROUPS = {"rrrroos", "Grrrddooss", "sssdddr", "Oddssr"};

   @Override
   protected void begin(GateStage stage) {
      Run run = run(stage);
      boolean hold = stage.clear == GateRoll.Clear.HOLD;
      GateS5Gears g = GateS5Gears.begin(stage, hold);
      stage.prop("hall", 0, 0, 0, 0, 0);
      stage.mood(stage.red ? RED : CALM);
      stage.drawn = false;
      this.toy(stage);
      switch (stage.clear) {
         case PURGE -> {
            for (int group = 1; group <= 4; group++) {
               this.group(stage, g, group);
            }
            run.sits = stage.prop("spring", 0, 0, -3, 0, 0);
         }
         case HUNT -> {
            this.group(stage, g, 1);
            this.group(stage, g, 4);
         }
         case HOLD -> run.flame = stage.prop("arbor", 0, 0, 0, 0, 0);
      }
      if (stage.red && stage.clear == GateRoll.Clear.PURGE) {
         Mob guest = stage.pack("cataclysm:kobolediator", 0, GateS5Place.QUAY, -103, 0);
         if (guest == null) {
            stage.add(GUEST, occulter.get(), 0, GateS5Place.QUAY, -103, 0);
         }
      }
   }

   /** Free places on a world, far from one another, the same each time. */
   static List<int[]> spots(GateS5Worlds.World world, int many, int seed) {
      List<int[]> all = new ArrayList<>();
      for (double apart = 4.2; all.size() < many && apart > 0.9; apart -= 0.4) {
         for (int i = 0; i < 600 && all.size() < many; i++) {
            double a = Math.PI * 2 * GateS5Worlds.hash(i, seed, 11), r = (world.r - 2.0) * Math.sqrt(GateS5Worlds.hash(i, seed, 12));
            int x = (int)Math.round(Math.cos(a) * r), z = (int)Math.round(Math.sin(a) * r);
            double top = world.top(x, z), least = apart;
            boolean free = top > -0.6 && top < 1.1;
            for (int d = 0; d < 8 && free; d++) {
               double by = world.top(x + (d % 3 - 1), z + (d / 3 - 1));
               free = by > -0.6 && by < top + 1.1;
            }
            if (free && all.stream().noneMatch(p -> Math.hypot(p[0] - x, p[1] - z) < least)) {
               all.add(new int[]{x, z});
            }
         }
      }
      return all;
   }

   private void group(GateStage stage, GateS5Gears g, int group) {
      this.put(stage, g, group, group - 1, GROUPS[group - 1], group * 7 + stage.arrangement);
   }

   private void put(GateStage stage, GateS5Gears g, int group, int way, String who, int seed) {
      List<Character> come = new ArrayList<>();
      for (char kind : new char[]{'G', 'O', 'd', 'o', 's', 'r'}) {
         int usual = (int)who.chars().filter(c -> c == kind).count();
         int many = usual == 0 ? 0 : Character.isUpperCase(kind) ? stage.elites(usual) : stage.count(usual);
         for (int i = 0; i < many; i++) {
            come.add(kind);
         }
      }
      GateS5Worlds.World world = g.sky.world(way);
      List<int[]> at = spots(world, come.size(), seed);
      for (int i = 0; i < come.size() && !at.isEmpty(); i++) {
         int[] p = at.get(i % at.size());
         GateS5Folk mob = stage.add(group, type(come.get(i)), g.sky.x[way] + p[0], world.top(p[0], p[1]) + 0.02, g.sky.z[way] + p[1], (float)(360.0 * GateS5Worlds.hash(i, seed, 13)));
         if (mob != null) {
            mob.on(way);
         }
      }
   }

   /** The first of them all: somebody's, when they were small. */
   private void toy(GateStage stage) {
      stage.prop("toy", 4, GateS5Place.QUAY, -105, 200, 0, 1.6F, 1.4F, (toy, hunter) -> {
         if (toy.state() == 0) {
            toy.state(1);
            stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 4, GateS5Place.QUAY + 1, -105, 1.2F, 1.4F);
            stage.find(hunter);
         }
      });
   }

   // ---------------------------------------------------------------- a hold

   private static final String[] WAVES = {"rrrrr", "rrroo", "dddo", "Grrs", "ssddoo", "Orrds", "GOr"};

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      Run run = run(stage);
      GateS5Gears g = GateS5Gears.of(stage);
      if (g == null) {
         return;
      }
      if (!run.loose) {
         this.apart(stage, g);
      }
      this.put(stage, g, stage.waveGroup(), 3, WAVES[Math.min(wave, WAVES.length) - 1], 40 + wave);
      stage.sound(SoundEvents.CHAIN_STEP, g.sky.x[3], 0, g.sky.z[3], 4.0F, 0.5F);
   }

   /** The line is torn: every world its own way. */
   private void apart(GateStage stage, GateS5Gears g) {
      run(stage).loose = true;
      g.loose();
      stage.sound(SoundEvents.CHAIN_BREAK, 0, 2, 0, 6.0F, 0.5F);
      stage.sound(SoundEvents.ANVIL_LAND, 0, 2, 0, 4.0F, 0.5F);
   }

   // ---------------------------------------------------------------- the way, and the Lord

   @Override
   protected void cleared(GateStage stage, int group) {
      GateS5Gears g = GateS5Gears.of(stage);
      if (g == null || stage.clear != GateRoll.Clear.PURGE) {
         return;
      }
      if (group >= 1 && group <= 3) {
         g.fallIn(group - 1);
      }
      stage.sound(SoundEvents.BELL_BLOCK, 0, 6, 0, 8.0F, 0.5F + 0.1F * group);
   }

   @Override
   protected void opened(GateStage stage) {
      stage.after(30, () -> stage.sound(SoundEvents.BELL_RESONATE, 0, 6, 0, 8.0F, 0.7F));
   }

   @Override
   protected void lord(GateStage stage) {
      Run run = run(stage);
      GateS5Gears g = GateS5Gears.of(stage);
      if (run.sits != null) {
         run.sits.discard();
         run.sits = null;
      }
      if (stage.clear == GateRoll.Clear.HUNT) {
         stage.lord(mainspring.get(), g.sky.x[1], 0.05, g.sky.z[1], 0);
         return;
      }
      stage.lord(mainspring.get(), 0, 0, -3, 0);
      stage.mood(stage.red ? RED : UP);
      stage.after(44, () -> this.apart(stage, g));
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      Run run = run(stage);
      GateS5Gears g = GateS5Gears.of(stage);
      if (g == null) {
         return;
      }
      if (phase == 2) {
         run.plates = stage.prop("plates", 0, 0, 0, 0, 0);
         stage.sound(SoundEvents.CHAIN_STEP, 0, 0, 0, 4.0F, 0.4F);
         stage.after(100, () -> {
            if (!stage.won && phase(stage) == 2) {
               g.hub = true;
               this.plates(stage, false);
               run.plates.state(1);
               stage.sound(SoundEvents.CHAIN_BREAK, 0, 0, 0, 6.0F, 0.5F);
            }
         });
         run.rested = stage.age + 300;
      } else if (phase == 3) {
         stage.mood(stage.red ? RED : LAST);
         this.whole(stage, g, run);
         if (stage.lord() instanceof GateS5Spring he) {
            he.sent = GateS5Gears.TABLE;
         }
         run.quarter = 0;
         run.piece = stage.age + 200;
      }
   }

   private static int phase(GateStage stage) {
      return stage.lord() instanceof GateLord he ? he.phase() : 0;
   }

   /** The plates come up again and every world is there. */
   private void whole(GateStage stage, GateS5Gears g, Run run) {
      for (int way = 0; way < GateS5Orbit.COMET; way++) {
         g.raise(way);
      }
      run.shaking = -1;
      if (run.plates == null) {
         return;
      }
      if (g.hub) {
         run.plates.state(2);
         stage.sound(SoundEvents.PISTON_EXTEND, 0, 0, 0, 5.0F, 0.5F);
         FloorProp plates = run.plates;
         stage.after(40, () -> {
            g.hub = false;
            this.plates(stage, true);
            plates.discard();
            stage.sound(SoundEvents.ANVIL_LAND, 0, 0, 0, 4.0F, 0.6F);
         });
      } else {
         run.plates.discard();
      }
      run.plates = null;
   }

   private void plates(GateStage stage, boolean there) {
      for (int x = -14; x <= 14; x++) {
         for (int z = -14; z <= 14; z++) {
            if (GateS5Place.falls(x, z)) {
               stage.level.setBlock(stage.middle.offset(x, -1, z), there ? GateS5Place.table(x, z) : Blocks.AIR.defaultBlockState(), 2);
            }
         }
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateS5Gears g = GateS5Gears.of(stage);
      if (g == null) {
         return;
      }
      g.tick();
      Run run = run(stage);
      if (stage.won || !(stage.lord() instanceof GateS5Spring he) || !he.isAlive()) {
         return;
      }
      if (he.phase() == 2 && g.hub) {
         this.falling(stage, g, run, he);
      } else if (he.phase() >= 3) {
         float share = he.getHealth() / (he.getMaxHealth() / 3.0F);
         int quarter = Math.min(3, (int)((1.0F - share) * 4.0F));
         while (run.quarter < quarter) {
            g.fallIn(run.quarter++);
         }
         if (stage.age >= run.piece) {
            run.piece = stage.age + 70;
            this.piece(stage, g, he);
         }
      }
      if (stage.red && stage.age % 12 == 0) {
         double x = g.sky.x[GateS5Orbit.COMET], z = g.sky.z[GateS5Orbit.COMET];
         for (ServerPlayer hunter : stage.hunters()) {
            // the red comet drops its ice on whoever it passes
            if (Math.hypot(stage.x(hunter.getX()) - x, stage.z(hunter.getZ()) - z) < 9.0 && stage.y(hunter.getY()) < 6.0) {
               Vec3 at = hunter.position();
               g.mark(he, at.x, at.y, at.z, 2.2, 26, 0.8F, p -> Fx.shards(stage.level, p.x, p.y + 0.4, p.z, 20, 0.8, 0.4, 0xC0E4FF));
               break;
            }
         }
      }
   }

   /** Phase two: when the two inner worlds meet, the one he stands on is about to fall. */
   private void falling(GateStage stage, GateS5Gears g, Run run, GateS5Spring he) {
      if (run.shaking >= 0) {
         run.shakes++;
         if (run.shakes % 9 == 0 && run.shakes < 100) {
            stage.sound(SoundEvents.CHAIN_STEP, g.sky.x[run.shaking], 0, g.sky.z[run.shaking], 3.0F, 0.4F + run.shakes * 0.004F);
         }
         int way = run.shaking;
         if (run.shakes == 100) {
            g.drop(way);
         } else if (run.shakes == 400) {
            g.raise(way);
         } else if (run.shakes > 460) {
            run.shaking = -1;
            run.rested = stage.age + 200;
         }
         return;
      }
      if (stage.age < run.rested || Math.abs(g.apart(2, 3)) > 14.0) {
         return;
      }
      int way = he.way();
      if (way != 2 && way != 3) {
         int on2 = 0, on3 = 0;
         for (ServerPlayer hunter : stage.hunters()) {
            int under = g.under(hunter);
            on2 += under == 2 ? 1 : 0;
            on3 += under == 3 ? 1 : 0;
         }
         if (on2 + on3 == 0) {
            return;
         }
         way = on2 > on3 ? 2 : 3;
      }
      run.shaking = way;
      run.shakes = 0;
      g.shake(way);
   }

   /** Something comes off the machine and down on the table. */
   private void piece(GateStage stage, GateS5Gears g, GateS5Spring he) {
      List<ServerPlayer> hunters = stage.hunters();
      if (hunters.isEmpty()) {
         return;
      }
      ServerPlayer hunter = hunters.get(stage.level.random.nextInt(hunters.size()));
      double x = stage.x(hunter.getX()) + (stage.level.random.nextDouble() - 0.5) * 5.0, z = stage.z(hunter.getZ()) + (stage.level.random.nextDouble() - 0.5) * 5.0;
      if (Math.hypot(x, z) > 13.0) {
         return;
      }
      g.lay("piece", GateS5Gears.TABLE, x, 0, z, 26, 1.1F, 40);
      Vec3 at = stage.world(x, 0, z);
      g.mark(he, at.x, at.y, at.z, 2.0, 26, 0.7F, p -> stage.sound(SoundEvents.ANVIL_LAND, x, 0, z, 1.6F, 0.8F));
   }

   // ---------------------------------------------------------------- the ending: the worlds stop in line

   @Override
   public int endingTicks() {
      return 300;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      GateS5Gears g = GateS5Gears.of(stage);
      if (g == null) {
         return;
      }
      if (t == 0) {
         this.whole(stage, g, run(stage));
         stage.sound(SoundEvents.LEVER_CLICK, 0, 3, 0, 4.0F, 0.5F);
      }
      if (t == 20) {
         g.rest(90.0, 200, 14);
      }
      if (t == 60) {
         stage.mood(STILL);
         g.speed(GateS5Orbit.COMET, g.cruise(GateS5Orbit.COMET) * 0.2);
      }
      for (int i = 0; i < 4; i++) {
         if (t == 220 + 14 * i) {
            // four low notes, from the outermost in
            stage.sound(SoundEvents.BELL_BLOCK, 0, 0, i == 3 ? 14 : GateS5Orbit.RADIUS[i] - 10, 6.0F, new float[]{0.5F, 0.6F, 0.75F, 1.0F}[i]);
            stage.sound(SoundEvents.COPPER_BULB_TURN_ON, 0, 0, 14, 4.0F, 0.5F);
         }
      }
      if (t == 284) {
         stage.sound(SoundEvents.BELL_RESONATE, 0, 10, 0, 8.0F, 1.0F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateS5Gears.end(stage);
      RUNS.remove(stage);
   }
}
