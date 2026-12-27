package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StainedGlassBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate s7, The Burning Minute (docs/gates/s7-burning-minute.md): a city in the minute in which it burned, its flames still as glass.
 * Its shape is in {@link GateS7Ground}, its blocks in {@link GateS7Place}. The fire moves for one second each time its Lord dies.
 */
public final class GateS7 extends GatePlan {
   private static DeferredHolder<EntityType<?>, EntityType<GateS7Kin.Firedog>> firedog;
   private static DeferredHolder<EntityType<?>, EntityType<GateS7Kin.Flueswift>> flueswift;
   private static DeferredHolder<EntityType<?>, EntityType<GateS7Kin.Pailman>> pailman;
   private static DeferredHolder<EntityType<?>, EntityType<GateS7Kin.Firehook>> firehook;
   private static DeferredHolder<EntityType<?>, EntityType<GateS7Elites.Inglenook>> inglenook;
   private static DeferredHolder<EntityType<?>, EntityType<GateS7Elites.Weathercock>> weathercock;
   private static DeferredHolder<EntityType<?>, EntityType<GateS7Cinderane>> cinderane;
   /** Moods ({@code FloorArt.mood}): the seconds from the 57th on; the last one running; what comes after. */
   public static final int FIRST = 0, SECOND = 1, THIRD = 2, LAST = 3, ASH = 4;
   /** Ticks for which the fire moves when a second goes by. */
   public static final int MOVES = 20;
   /** Where the top of the Watch hangs, and where the bird of fire stands. */
   public static final double TOPX = 3, TOPY = GateS7Ground.HIGH + GateS7Ground.BREAK + 3, TOPZ = GateS7Ground.TZ + 2, BIRDY = GateS7Ground.HIGH + GateS7Ground.BREAK + 12;
   static final int WARN = 0x9A5CFF, FIRE = 0xFFA23C, WATER = 0x7CC4F0;
   private static final int GUEST = 50, SET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS, HX = 0, HZ = GateS7Ground.PZ;

   /** What one fight keeps in mind. */
   private static final class Run {
      /** How many walls of fire are broken; which second it is; whether the top of the Watch lies on the square. */
      int broken, second, gone, green;
      boolean fallen;
      final FloorProp[][] walls = new FloorProp[4][];
      final List<FloorProp> fires = new ArrayList<>(), sparks = new ArrayList<>();
      FloorProp top, bird, tree;
      List<int[]> columns, grows;
      List<GateS7Place.Cell> lay;
      int laid;
      boolean found;
   }

   private static final Map<GateStage, Run> RUNS = new StageMap<>();

   public GateS7() {
      super("s7", FIRE);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:fire_charge", 32, 64), GateSpoils.e("minecraft:blaze_rod", 24, 32), GateSpoils.e("minecraft:magma_cream", 16, 32));
   }

   private static Run run(GateStage stage) {
      return RUNS.computeIfAbsent(stage, s -> new Run());
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-72, -6, -101, 72, 84, 119);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 98);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(HX, GateS7Ground.HIGH, HZ);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(0, GateS7Ground.HIGH, HZ + 8);
   }

   @Override
   public double lordReach() {
      return 21.0;
   }

   @Override
   public int fallBelow() {
      return -5;
   }

   @Override
   public int sight() {
      return 14;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateS7Place.build(canvas, arrangement);
   }

   /** Only what stands free on open ground, and no glass: the city is front and roof, with nothing behind. */
   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      BlockPos at = place.subtract(stage.middle);
      double top = GateS7Ground.top(at.getX(), at.getZ(), stage.arrangement);
      return top > -90 && at.getY() >= top && !(stage.level.getBlockState(place).getBlock() instanceof StainedGlassBlock) && GateS7Ground.fallen(at.getX(), at.getZ()) == 0;
   }

   /** Whether glass or a fallen stone of the fight stands there now. */
   private static boolean taken(GateStage stage, int x, int z) {
      Run run = RUNS.get(stage);
      if (run == null) {
         return false;
      }
      if (run.fallen && GateS7Ground.fallen(x, z) > 0) {
         return true;
      }
      if (run.second >= 0 && run.second < 3 && !stage.won) {
         for (double[] f : GateS7Ground.STILLS[run.second]) {
            if (Math.abs(x - f[0]) <= 1.1 && Math.abs(z - f[1]) <= 1.1) {
               return true;
            }
         }
      }
      return false;
   }

   /** Where feet stand here now, in the gate's own numbers, or {@link GateS7Ground#NONE}. */
   static double ground(GateStage stage, double x, double z) {
      int bx = Mth.floor(x + 0.5), bz = Mth.floor(z + 0.5);
      return taken(stage, bx, bz) ? GateS7Ground.NONE : GateS7Ground.top(bx, bz, stage.arrangement);
   }

   static boolean firm(GateStage stage, double x, double z, double round) {
      if (ground(stage, x, z) < -90) {
         return false;
      }
      for (int k = 0; k < 8; k++) {
         if (ground(stage, x + Math.cos(Math.PI * k / 4) * round, z + Math.sin(Math.PI * k / 4) * round) < -90) {
            return false;
         }
      }
      return true;
   }

   /** Whether he can lie here while this second goes by: no fire comes to stand in him, and the Watch does not come down on him. */
   static boolean spared(GateStage stage, double x, double z, int second) {
      if (!firm(stage, x, z, 2.4) || second == 2 && z < -44) {
         return false;
      }
      for (double[] f : GateS7Ground.STILLS[Math.clamp(second, 0, 2)]) {
         if (Math.hypot(x - f[0], z - f[1]) < 4.6) {
            return false;
         }
      }
      return true;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return firm(stage, x, z, 1.0) && Math.abs(ground(stage, x, z) - y) < 1.3;
   }

   @Override
   protected BlockPos back(GateStage stage) {
      return run(stage).broken >= 4 ? new BlockPos(0, GateS7Ground.HIGH, HZ + 18) : this.entry();
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.BLACKSTONE, Blocks.ORANGE_STAINED_GLASS, Blocks.SHROOMLIGHT);
   }

   @Override
   public ParticleOptions leak() {
      return new DustParticleOptions(Vec3.fromRGB24(0xFFA23C).toVector3f(), 0.8F);
   }

   // ---------------------------------------------------------------- shapes

   @Override
   protected void shape(String name, SculptProps s) {
      GateS7Shapes.make(name, s);
   }

   @Override
   public List<String> shapes() {
      return GateS7Shapes.all();
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "bird", "spire" -> 130.0;
         case "strip", "lane" -> 60.0;
         case "cinderane" -> 28.0;
         default -> 14.0;
      };
   }

   @Override
   public List<View> views() {
      double y = GateS7Ground.HIGH + 0.6;
      return List.of(new View("entry", 0, 0.6, 98, 180, -9), new View("bucket", 12, 0.6, 84, 210, 0), new View("street", -1, 1.6, 54, 180, -4), new View("market", -18, 2.6, 38, 118, -4), new View("yard", 18, 2.6, 38, 242, -4),
         new View("upper", -1, 2.6, 20, 180, -8), new View("square", 0, y, -14, 180, -16), new View("above", 0, 66, 40, 180, 28),
         new View("firedog", 0, y, -31, 180, 6, 15, "firedog", GateS7Kin.Firedog.LEAP), new View("flueswift", 0, y, -31, 180, -6, 12, "flueswift", GateS7Kin.Flueswift.PECK), new View("pailman", 0, y, -31, 180, 0, 16, "pailman", GateS7Kin.Pailman.THROW),
         new View("firehook", 0, y, -30, 180, -4, 17, "firehook", GateS7Kin.Firehook.PULL), new View("inglenook", 0, y, -28, 180, -2, 34, "inglenook", GateS7Elites.Inglenook.DRAUGHT), new View("weathercock", 0, y, -29, 180, -2, 26, "weathercock", GateS7Elites.Weathercock.POINTS),
         new View("cinderane", 0, y, -20, 180, -12, 14, "cinderane", GateS7Cinderane.BEAK), new View("wings", 0, y, -20, 180, -12, 30, "cinderane", GateS7Cinderane.WINGS), new View("held", 3, y, -18, 180, -10, 44, "cinderane", GateS7Cinderane.BREATH));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      firedog = FloorMob.type("gs7", "firedog", GateS7Kin.Firedog::new, 1.0F, 1.2F);
      flueswift = FloorMob.type("gs7", "flueswift", GateS7Kin.Flueswift::new, 1.1F, 0.9F);
      pailman = FloorMob.type("gs7", "pailman", GateS7Kin.Pailman::new, 0.9F, 2.1F);
      firehook = FloorMob.type("gs7", "firehook", GateS7Kin.Firehook::new, 1.0F, 2.6F);
      inglenook = FloorMob.type("gs7", "inglenook", GateS7Elites.Inglenook::new, 2.3F, 3.0F);
      weathercock = FloorMob.type("gs7", "weathercock", GateS7Elites.Weathercock::new, 1.5F, 3.4F);
      cinderane = FloorMob.type("gs7", "cinderane", GateS7Cinderane::new, 3.4F, 9.5F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(firedog.get(), FloorMob.stats(0.8, 0.8, 0.32).build());
      event.put(flueswift.get(), FloorMob.stats(0.7, 0.8, 0.30).build());
      event.put(pailman.get(), FloorMob.stats(1.2, 0.9, 0.25).build());
      event.put(firehook.get(), FloorMob.stats(1.6, 1.0, 0.24).build());
      event.put(inglenook.get(), FloorMob.stats(6.5, 1.2, 0.20).build());
      event.put(weathercock.get(), FloorMob.stats(6.0, 1.2, 0.27).build());
      event.put(cinderane.get(), GateLord.lord(Rank.S, 1.6, 0.27).build());
   }

   private static EntityType<? extends GateS7Kin> type(char kind) {
      return switch (kind) {
         case 's' -> flueswift.get();
         case 'p' -> pailman.get();
         case 'h' -> firehook.get();
         case 'I' -> inglenook.get();
         case 'W' -> weathercock.get();
         default -> firedog.get();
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

   /** He finds the hunters himself: his stoop goes to wherever they are. */
   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- the beginning

   private static final String[] GROUPS = {"dddddss", "pppdddss", "Ihhpppdd", "Whhddss"};

   /** Where a group lies: middle, half width, from z to z. */
   private static double[] lies(GateStage stage, int group) {
      return switch (group) {
         case 1 -> new double[]{0, 17, 67, 88};
         case 2 -> new double[]{-2, 5, 37, 58};
         case 3 -> new double[]{GateS7Ground.side(stage.arrangement) * 33, 14, 18, 42};
         default -> new double[]{-1, 5, -8, 20};
      };
   }

   @Override
   protected void begin(GateStage stage) {
      Run run = run(stage);
      boolean purge = stage.clear == GateRoll.Clear.PURGE;
      stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      run.top = stage.prop("spire", TOPX, TOPY, TOPZ, 0, 0);
      run.bird = stage.prop("bird", 0, BIRDY, GateS7Ground.TZ, 0, 0).size(1.35F);
      stage.mood(FIRST);
      run.broken = purge ? 0 : 4;
      if (purge) {
         for (int wall = 0; wall < 4; wall++) {
            for (GateS7Place.Cell c : GateS7Place.glass(wall, stage.arrangement)) {
               put(stage, c.x(), c.y(), c.z(), c.state());
            }
            double[] w = GateS7Place.wall(wall, stage.arrangement);
            int many = w[3] == 1 ? 3 : 2;
            run.walls[wall] = new FloorProp[many];
            for (int i = 0; i < many; i++) {
               double by = (i - (many - 1) / 2.0) * (w[3] == 1 ? 5.4 : 3), x = w[0] + (w[3] == 1 ? by + GateS7Ground.axis(w[1]) : 0.5), z = w[1] + (w[3] == 1 ? 0.5 : by);
               run.walls[wall][i] = stage.prop("blaze", x, GateS7Ground.level((int)w[1]), z, (float)(i * 97 + wall * 40), 0).size(1.25F);
            }
         }
      }
      this.fires(stage, 0);
      this.next(stage, 1);
      switch (stage.clear) {
         case PURGE -> {
            for (int group = 1; group <= 4; group++) {
               this.put(stage, group, lies(stage, group), GROUPS[group - 1], group * 7 + stage.arrangement);
            }
         }
         case HUNT -> {
            this.put(stage, 1, lies(stage, 1), GROUPS[0], 7);
            this.put(stage, 4, lies(stage, 4), GROUPS[3], 28);
         }
         case HOLD -> run.tree = stage.prop("linden", HX, GateS7Ground.HIGH, HZ, 0, 0);
      }
      int side = -GateS7Ground.side(stage.arrangement);
      stage.prop("sapling", side * 51, 3, 24, side * -90, 0, 1.6F, 1.8F, (pot, hunter) -> {
         if (pot.state() == 0) {
            pot.state(1);
            run(stage).found = true;
            stage.sound(SoundEvents.CANDLE_EXTINGUISH, side * 51, 4, 24, 1.6F, 0.9F);
            stage.after(24, () -> stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, side * 51, 4, 24, 1.6F, 1.1F));
            stage.find(hunter);
         }
      });
      if (stage.red && purge && stage.pack("threateningly_mobs:solscarab_maximus", side * 40, 2, 30, side * 90) == null) {
         stage.add(GUEST, inglenook.get(), side * 40, 2, 30, side * 90);
      }
   }

   static void put(GateStage stage, int x, int y, int z, BlockState state) {
      stage.level.setBlock(stage.middle.offset(x, y, z), state, SET);
   }

   /** Free places, far from one another, the same each time. */
   private static List<double[]> spots(GateStage stage, double[] in, int many, int seed) {
      List<double[]> all = new ArrayList<>();
      for (double apart = 5.0; all.size() < many && apart > 1.0; apart -= 0.5) {
         for (int i = 0; i < 500 && all.size() < many; i++) {
            int x = Mth.floor(in[0] + (GateS7Ground.hash(i, seed, 11) * 2 - 1) * in[1]), z = Mth.floor(in[2] + GateS7Ground.hash(i, seed, 12) * (in[3] - in[2]));
            double least = apart;
            if (!firm(stage, x, z, 1.6) || all.stream().anyMatch(p -> Math.hypot(p[0] - x, p[2] - z) < least)) {
               continue;
            }
            double y = ground(stage, x, z);
            boolean free = true;
            for (int k = 0; k < 9; k++) {
               double by = ground(stage, x + k % 3 - 1, z + k / 3 - 1);
               y = Math.max(y, by);
               for (int up = 0; up < 4 && free; up++) {
                  BlockState state = stage.level.getBlockState(stage.middle.offset(x + k % 3 - 1, Mth.ceil(by) + up, z + k / 3 - 1));
                  free = state.isAir() || state.is(Blocks.LIGHT);
               }
            }
            if (free) {
               all.add(new double[]{x, y, z});
            }
         }
      }
      return all;
   }

   private void put(GateStage stage, int group, double[] in, String who, int seed) {
      List<Character> come = new ArrayList<>();
      for (char kind : new char[]{'I', 'W', 'h', 'p', 'd', 's'}) {
         int usual = (int)who.chars().filter(c -> c == kind).count();
         int many = usual == 0 ? 0 : Character.isUpperCase(kind) ? stage.elites(usual) : stage.count(usual);
         for (int i = 0; i < many; i++) {
            come.add(kind);
         }
      }
      List<double[]> at = spots(stage, in, come.size(), seed);
      for (int i = 0; i < come.size() && !at.isEmpty(); i++) {
         double[] p = at.get(i % at.size());
         stage.add(group, type(come.get(i)), p[0], p[1] + 0.02, p[2], (float)(40 * GateS7Ground.hash(i, seed, 13) - 20));
      }
   }

   // ---------------------------------------------------------------- a hold

   private static final String[] WAVES = {"ddddd", "dddss", "pphdd", "Idds", "sspphd", "Whddp", "IWs"};
   /** Up the street, and out of the doors in the west and in the east of the square. */
   private static final double[][] COMES = {{0, 5, -16, -9}, {-20, 3, -44, -30}, {20, 3, -46, -28}};

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      double[] in = COMES[wave % COMES.length];
      this.put(stage, stage.waveGroup(), in, WAVES[Math.clamp(wave, 1, WAVES.length) - 1], 40 + wave);
      stage.sound(SoundEvents.GLASS_BREAK, in[0], 8, in[2], 5.0F, 0.5F);
   }

   // ---------------------------------------------------------------- walls of fire

   @Override
   protected void cleared(GateStage stage, int group) {
      if (stage.clear != GateRoll.Clear.PURGE) {
         return;
      }
      int down = 0;
      while (down < 4 && stage.over(down + 1)) {
         down++;
      }
      this.breaks(stage, down);
   }

   @Override
   protected void opened(GateStage stage) {
      this.breaks(stage, 4);
   }

   /** All walls up to this many go to pieces, one after the other. */
   private void breaks(GateStage stage, int to) {
      Run run = run(stage);
      while (run.broken < to) {
         int wall = run.broken++;
         double[] w = GateS7Place.wall(wall, stage.arrangement);
         double y = GateS7Ground.level((int)w[1]);
         if (run.walls[wall] == null) {
            continue;
         }
         // it rings first, then it goes
         stage.sound(SoundEvents.AMETHYST_CLUSTER_STEP, w[0], y + 2, w[1], 5.0F, 0.5F);
         stage.after(16, () -> {
            for (GateS7Place.Cell c : GateS7Place.glass(wall, stage.arrangement)) {
               put(stage, c.x(), c.y(), c.z(), GateS7Place.bare(c.x(), c.y(), c.z()));
               if ((c.x() + c.y() + c.z()) % 2 == 0) {
                  Vec3 at = stage.world(c.x(), c.y() + 0.5, c.z());
                  stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, c.state()), at.x, at.y, at.z, 5, 0.4, 0.4, 0.4, 0.1);
               }
            }
            for (FloorProp fire : run.walls[wall]) {
               fire.state(1);
               fire.passing(16);
            }
            stage.sound(SoundEvents.GLASS_BREAK, w[0], y + 2, w[1], 6.0F, 0.5F);
            stage.sound(SoundEvents.GLASS_BREAK, w[0], y + 2, w[1], 6.0F, 0.8F);
         });
      }
   }

   // ---------------------------------------------------------------- fire on the square, and the second that goes by

   private void fires(GateStage stage, int second) {
      Run run = run(stage);

      for (GateS7Place.Cell c : GateS7Place.still(second)) {
         put(stage, c.x(), c.y(), c.z(), c.state());
      }
      for (double[] f : GateS7Ground.STILLS[second]) {
         run.fires.add(stage.prop("blaze", f[0], GateS7Ground.HIGH, f[1], (float)(f[0] * 9), 0).size((float)(f[2] / 5)));
      }
   }

   /** Violet sparks where fire will stand after his next death. */
   private void next(GateStage stage, int second) {
      for (double[] f : GateS7Ground.STILLS[second]) {
         run(stage).sparks.add(stage.prop("sparks", f[0], GateS7Ground.HIGH, f[1], 0, 0));
      }
   }

   /** The fire lives for one second. Everything it had been about to do, it does. */
   void second(GateStage stage, DeepBoss by, int second) {
      Run run = run(stage);
      if (run.second >= second) {
         return;
      }
      int was = run.second;
      stage.mood(second);
      this.roar(stage);
      for (FloorProp fire : run.fires) {
         fire.state(1);
         fire.passing(12);
      }
      run.fires.clear();
      for (GateS7Place.Cell c : GateS7Place.still(was)) {
         put(stage, c.x(), c.y(), c.z(), Blocks.AIR.defaultBlockState());
      }
      run.second = second;
      if (run.top != null) {
         run.top.state(second);
      }
      for (FloorProp spark : run.sparks) {
         spark.state(1);
         spark.passing(8);
      }
      run.sparks.clear();
      for (double[] f : GateS7Ground.STILLS[second]) {
         Vec3 at = stage.world(f[0], GateS7Ground.HIGH, f[1]);
         Fight.burst(by, at.x, at.y, at.z, 2.4, by.power(1.2F), by.throwing());
      }
      this.fires(stage, second);
      this.aside(stage);
      if (second == 2) {
         stage.after(MOVES - 4, () -> this.crash(stage, by));
      } else {
         stage.after(MOVES + 10, () -> {
            if (!stage.won) {
               this.next(stage, second + 1);
            }
         });
      }
   }

   private void roar(GateStage stage) {
      for (ServerPlayer hunter : stage.watchers()) {
         hunter.playNotifySound(SoundEvents.FIRECHARGE_USE, SoundSource.AMBIENT, 1.6F, 0.4F);
         hunter.playNotifySound(SoundEvents.BLAZE_SHOOT, SoundSource.AMBIENT, 1.2F, 0.35F);
         hunter.playNotifySound(SoundEvents.FIRE_AMBIENT, SoundSource.AMBIENT, 2.0F, 0.6F);
      }
      stage.after(MOVES, () -> {
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.AMBIENT, 1.8F, 0.5F);
         }
      });
   }

   /** The top of the Watch comes down across the north of the square. */
   private void crash(GateStage stage, DeepBoss by) {
      Run run = run(stage);
      if (stage.won || run.fallen) {
         return;
      }
      for (ServerPlayer hunter : stage.hunters()) {
         double x = stage.x(hunter.getX()), z = stage.z(hunter.getZ());
         if (z < -47 && Math.abs(x) < 15 && by.isAlive()) {
            Fight.hurt(hunter, Fight.area(by), by.power(1.2F));
         }
      }
      run.fallen = true;
      for (GateS7Place.Cell c : GateS7Place.fallen()) {
         put(stage, c.x(), c.y(), c.z(), c.state());
      }
      this.aside(stage);
      stage.sound(SoundEvents.GENERIC_EXPLODE.value(), 0, 10, -56, 7.0F, 0.5F);
      stage.sound(SoundEvents.ANVIL_LAND, 0, 8, -54, 5.0F, 0.4F);
      Vec3 at = stage.world(0, GateS7Ground.HIGH + 2, -52);
      stage.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, 70, 9.0, 1.5, 3.0, 0.03);
   }

   /** Nobody is left inside what has just come to stand there: they are set down beside it, towards the middle. */
   private void aside(GateStage stage) {
      for (ServerPlayer hunter : stage.hunters()) {
         double x = stage.x(hunter.getX()), z = stage.z(hunter.getZ()), y = stage.y(hunter.getY());
         if (y > GateS7Ground.HIGH + 9 || y < GateS7Ground.HIGH - 1 || !taken(stage, Mth.floor(x + 0.5), Mth.floor(z + 0.5))) {
            continue;
         }
         double l = Math.max(0.1, Math.hypot(HX - x, HZ - z)), dx = (HX - x) / l, dz = (HZ - z) / l;
         for (double d = 1; d < 16; d += 0.5) {
            if (firm(stage, x + dx * d, z + dz * d, 0.6)) {
               Vec3 to = stage.world(x + dx * d, GateS7Ground.HIGH + 0.05, z + dz * d);
               hunter.teleportTo(to.x, to.y, to.z);
               break;
            }
         }
      }
   }

   /** A flame on the square goes to pieces, if one stands in this lane: he has run into it. In the gate's own numbers. */
   boolean shatter(GateStage stage, double x, double z) {
      Run run = run(stage);
      for (double[] f : GateS7Ground.STILLS[run.second]) {
         if (Math.hypot(f[0] - x, f[1] - z) > 4.2) {
            continue;
         }
         boolean stood = false;
         for (GateS7Place.Cell c : GateS7Place.still(run.second)) {
            if (Math.abs(c.x() - f[0]) <= 1.1 && Math.abs(c.z() - f[1]) <= 1.1 && stage.level.getBlockState(stage.middle.offset(c.x(), c.y(), c.z())).getBlock() instanceof StainedGlassBlock) {
               stood = true;
               put(stage, c.x(), c.y(), c.z(), Blocks.AIR.defaultBlockState());
               Vec3 at = stage.world(c.x(), c.y() + 0.5, c.z());
               stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, c.state()), at.x, at.y, at.z, 9, 0.4, 0.4, 0.4, 0.2);
            }
         }
         if (stood) {
            run.fires.removeIf(fire -> {
               boolean it = Math.hypot(stage.x(fire.getX()) - f[0], stage.z(fire.getZ()) - f[1]) < 0.6;
               if (it) {
                  fire.state(1);
                  fire.passing(12);
               }
               return it;
            });
            stage.sound(SoundEvents.GLASS_BREAK, f[0], GateS7Ground.HIGH + 2, f[1], 5.0F, 0.5F);
            return true;
         }
      }
      return false;
   }

   /** Whether a flame of glass stands between these two, so that fire goes past. The places are in the level. */
   static boolean behind(GateStage stage, Vec3 from, Vec3 to) {
      return stage.level.clip(new net.minecraft.world.level.ClipContext(from, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty()))
         .getType() != net.minecraft.world.phys.HitResult.Type.MISS;
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      Run run = run(stage);
      stage.lord(cinderane.get(), 0, GateS7Ground.HIGH, HZ - 7, 0);
      if (run.bird != null) {
         run.bird.state(1);
         run.bird.passing(64);
         run.bird = null;
      }
      stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 60, GateS7Ground.TZ, 9.0F, 0.5F);
      stage.sound(SoundEvents.PHANTOM_SWOOP, 0, 40, GateS7Ground.TZ, 9.0F, 0.4F);
   }

   // ---------------------------------------------------------------- warnings: violet, always

   /** A ring on the ground, as wide as it says; then the blow, if whoever makes it still stands. The place is in the level. */
   static void mark(GateStage stage, DeepBoss by, Vec3 at, double radius, int ticks, float power, Runnable then) {
      double x = stage.x(at.x), z = stage.z(at.z), top = ground(stage, x, z), y = top > -90 && Math.abs(top - stage.y(at.y)) < 4 ? top : stage.y(at.y);
      stage.prop("mark", x, y + 0.06, z, 0, ticks).size((float)radius).passing(ticks + 6);
      stage.after(ticks, () -> {
         if (!by.isAlive() || stage.won) {
            return;
         }
         Vec3 p = stage.world(x, y, z);
         Fx.ring(stage.level, p.x, p.y + 0.2, p.z, FIRE);
         Fight.burst(by, p.x, p.y, p.z, radius, by.power(power), by.throwing());
         if (then != null) {
            then.run();
         }
      });
   }

   /** A strip on the ground where something will come through. */
   static void lane(GateStage stage, Vec3 from, float yaw, double far, double wide, int ticks) {
      int turn = Mth.floor(Mth.positiveModulo(yaw, 360.0F)), state = Math.min(ticks, 127) | turn << 7 | Math.min((int)Math.round(far), 127) << 16 | Math.min((int)Math.round(wide * 4), 63) << 23;
      stage.prop("lane", stage.x(from.x), stage.y(from.y) + 0.07, stage.z(from.z), 0, state).passing(ticks + 5);
   }

   /** Sparks along a strip, and after so many ticks the fire they were waiting for. {@code half} is how far it goes to each side of the place, in the level. */
   static void strip(GateStage stage, Vec3 middle, float yaw, double half, double wide, int ticks) {
      int cells = Mth.clamp((int)Math.ceil(half), 1, 26);
      stage.prop("strip", stage.x(middle.x), stage.y(middle.y) + 0.05, stage.z(middle.z), yaw, Math.min(ticks, 127) | cells << 7 | Math.min((int)Math.round(wide * 4), 63) << 13).passing(ticks + 26);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      if (stage.won) {
         return;
      }
      if (stage.age % 170 == 60) {
         // it is quiet here. Now and then glass rings
         for (ServerPlayer hunter : stage.watchers()) {
            var random = stage.level.random;
            stage.level.playSound(null, hunter.getX() + random.nextGaussian() * 14, hunter.getY() + 6, hunter.getZ() + random.nextGaussian() * 14, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.AMBIENT, 0.7F, 0.5F + random.nextFloat() * 0.3F);
         }
      }
   }

   // ---------------------------------------------------------------- the ending: the minute passes

   @Override
   public int endingTicks() {
      return 320;
   }

   private static final int FROM = 52, TO = 178;

   @Override
   protected void ending(GateStage stage, int t) {
      Run run = run(stage);
      if (t == 0) {
         for (FloorProp spark : run.sparks) {
            spark.state(1);
            spark.passing(8);
         }
         run.sparks.clear();
         if (stage.lord() != null) {
            FloorMob he = (FloorMob)stage.lord();
            stage.after(20, () -> stage.prop("ashes", stage.x(he.getX()), stage.y(he.getY()), stage.z(he.getZ()), 0, 1).passing(120));
         }
      }
      if (t == 24) {
         stage.mood(LAST);
         this.roar(stage);
         if (run.top != null) {
            run.top.passing(26);
         }
         if (run.bird != null) {
            run.bird.passing(26);
         }
         for (FloorProp fire : run.fires) {
            fire.state(1);
            fire.passing(26);
         }
      }
      if (t == 44) {
         stage.mood(ASH);
         stage.sound(SoundEvents.WIND_CHARGE_BURST.value(), 0, 12, HZ, 8.0F, 0.4F);
      }
      if (t >= FROM && t <= TO) {
         this.falls(stage, run, (t - FROM + 1) / (double)(TO - FROM + 1));
         if (t % 26 == 0) {
            stage.sound(SoundEvents.GRAVEL_FALL, stage.level.random.nextGaussian() * 20, 8, HZ + stage.level.random.nextGaussian() * 20, 5.0F, 0.5F);
         }
      }
      if (t > 44 && t < 230 && t % 2 == 0) {
         for (ServerPlayer hunter : stage.watchers()) {
            var random = stage.level.random;
            for (int i = 0; i < 6; i++) {
               stage.level.sendParticles(hunter, ParticleTypes.WHITE_ASH, true, hunter.getX() + random.nextGaussian() * 7, hunter.getY() + 2 + random.nextDouble() * 6, hunter.getZ() + random.nextGaussian() * 7, 0, 0.1, -0.6, 0.0, 0.5);
            }
         }
      }
      if (t == 200) {
         if (run.tree == null) {
            run.tree = stage.prop("linden", HX, GateS7Ground.HIGH, HZ, 0, 1);
         }
         if (run.found) {
            int side = -GateS7Ground.side(stage.arrangement);
            stage.prop("linden", side * 48, 2, 26, 40, 1);
         }
         stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0, 8, HZ, 6.0F, 0.6F);
      }
      if (t >= 210 && t <= 305) {
         this.greens(stage, run, (t - 209) / 96.0);
      }
      if (t == 300) {
         stage.sound(SoundEvents.FLOWERING_AZALEA_PLACE, 0, 8, HZ, 5.0F, 0.8F);
      }
   }

   /** The city goes, column by column, while nobody can see far. The ground hunters stand on keeps its height. */
   private void falls(GateStage stage, Run run, double part) {
      if (run.columns == null) {
         run.columns = new ArrayList<>();
         for (int x = -72; x <= 72; x++) {
            for (int z = -101; z <= 118; z++) {
               if (GateS7Ground.far(x, z) < 20 || Math.abs(x) <= 14 && z < -56) {
                  run.columns.add(new int[]{x, z});
               }
            }
         }
         java.util.Collections.shuffle(run.columns, new java.util.Random(7));
      }
      int to = (int)(part * run.columns.size());
      var at = new BlockPos.MutableBlockPos();
      BlockState air = Blocks.AIR.defaultBlockState();
      while (run.gone < to) {
         int[] c = run.columns.get(run.gone++);
         int x = c[0], z = c[1], foot = GateS7Place.field(x, z);
         boolean watch = Math.abs(x) <= 13 && z <= -64, open = GateS7Ground.open(x, z);
         int most = watch ? 82 : 32, keep = watch ? GateS7Ground.HIGH + (int)(2 + 5 * GateS7Ground.hash(x / 2, z / 2, 91)) : foot;
         boolean post = !open && !watch && GateS7Ground.hash(x, z, 92) < 0.02;
         double level = GateS7Ground.level(z);
         boolean half = open && level > Math.floor(level);
         for (int y = most; y > foot; y--) {
            at.set(stage.middle.getX() + x, stage.middle.getY() + y, stage.middle.getZ() + z);
            if (y <= keep) {
               break;
            }
            if (post && y <= foot + 1 + (int)(4 * GateS7Ground.hash(x, z, 93))) {
               stage.level.setBlock(at, Blocks.BASALT.defaultBlockState(), SET);
            } else if (half && y == foot + 1) {
               stage.level.setBlock(at, Blocks.ANDESITE_SLAB.defaultBlockState(), SET);
            } else if (!stage.level.getBlockState(at).isAir()) {
               stage.level.setBlock(at, air, SET);
            }
         }
         for (int y = keep; watch && y >= GateS7Ground.HIGH; y--) {
            // no fire is left in the door either
            BlockState left = stage.level.getBlockState(stage.middle.offset(x, y, z));
            if (left.getBlock() instanceof StainedGlassBlock || left.is(Blocks.SHROOMLIGHT)) {
               put(stage, x, y, z, Blocks.BLACKSTONE.defaultBlockState());
            }
         }
         for (int y = foot; y > foot - 3; y--) {
            put(stage, x, y, z, GateS7Place.ash(x, z));
         }
      }
   }

   /** Green, from the lime tree outward. */
   private void greens(GateStage stage, Run run, double part) {
      if (run.grows == null) {
         run.grows = new ArrayList<>();
         int side = -GateS7Ground.side(stage.arrangement);
         for (int x = -40; x <= 40; x++) {
            for (int z = HZ - 40; z <= HZ + 40; z++) {
               double far = Math.hypot(x - HX, z - HZ);
               if (far < 40 && GateS7Ground.far(x, z) < 16 && GateS7Ground.hash(x / 2, z / 2, 94) + 0.4 * GateS7Ground.hash(x, z, 95) > 0.35 + far * 0.022 && !(GateS7Ground.open(x, z) && GateS7Ground.level(z) % 1 != 0) && !(Math.abs(x) <= 13 && z <= -64)) {
                  run.grows.add(new int[]{x, z, (int)(far * 10)});
               }
            }
         }
         if (run.found) {
            for (int x = -7; x <= 7; x++) {
               for (int z = -7; z <= 7; z++) {
                  if (Math.hypot(x, z) < 4 + 3 * GateS7Ground.hash(x, z, 96) && GateS7Ground.far(side * 46 + x, 28 + z) < 16) {
                     run.grows.add(new int[]{side * 46 + x, 28 + z, (int)(Math.hypot(x, z) * 30)});
                  }
               }
            }
         }
         run.grows.sort(java.util.Comparator.comparingInt(g -> g[2]));
      }
      int to = (int)(part * run.grows.size());
      while (run.green < to) {
         int[] g = run.grows.get(run.green++);
         int x = g[0], z = g[1], foot = GateS7Place.field(x, z);
         put(stage, x, foot, z, Blocks.MOSS_BLOCK.defaultBlockState());
         double k = GateS7Ground.hash(x, z, 97);
         if (Math.hypot(x - HX, z - HZ) > 2.6 && Math.hypot(x, z - HZ - 8) > 2.0 && stage.level.getBlockState(stage.middle.offset(x, foot + 1, z)).isAir()) {
            Block grows = k < 0.3 ? Blocks.SHORT_GRASS : k < 0.42 ? Blocks.FERN : k < 0.5 ? Blocks.MOSS_CARPET : k < 0.54 ? Blocks.OXEYE_DAISY : k < 0.57 ? Blocks.AZURE_BLUET : null;
            if (grows != null) {
               put(stage, x, foot + 1, z, grows.defaultBlockState());
            }
         }
      }
   }

   @Override
   protected void ended(GateStage stage) {
      RUNS.remove(stage);
   }
}
