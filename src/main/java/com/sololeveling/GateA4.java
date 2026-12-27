package com.sololeveling;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate a4, The Long Fall: a tower that came apart in the air a hundred years ago and has not landed. Its rooms lie still,
 * and the sky rushes up past them. Lord: Ostrand, the Architect. The plan is docs/gates/a4-long-fall.md.
 */
public final class GateA4 extends GatePlan {
   /** What a hold defends: the first stone, which has not been laid yet. */
   static final BlockPos STONE = new BlockPos(0, 0, 5);
   private static final int SIDE = 7;
   private static final String GUEST = "sl_ga4_guest";

   private static DeferredHolder<EntityType<?>, EntityType<GateA4Creatures.Foldling>> foldling;
   private static DeferredHolder<EntityType<?>, EntityType<GateA4Creatures.Lintel>> lintel;
   private static DeferredHolder<EntityType<?>, EntityType<GateA4Creatures.Hod>> hod;
   private static DeferredHolder<EntityType<?>, EntityType<GateA4Elites.OldScaffold>> scaffold;
   private static DeferredHolder<EntityType<?>, EntityType<GateA4Elites.WindingStair>> stair;
   private static DeferredHolder<EntityType<?>, EntityType<GateA4Ostrand>> ostrand;

   /** What is remembered of one fight. */
   private static final class Run {
      final FloorMob[][] elites = new FloorMob[2][2];
      FloorProp anchor, find;
      Mob guest;
      Vec3 guestAt;
      int quiet;
      boolean opened, laid, bumped, model;
   }

   private static final Map<GateStage, Run> RUNS = new StageMap<>();

   public GateA4() {
      super("a4", 0x6FD0FF);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:wind_charge", 32, 64), GateSpoils.e("minecraft:quartz_bricks", 48, 64));
   }

   private static Run run(GateStage stage) {
      return RUNS.computeIfAbsent(stage, s -> new Run());
   }

   @Override
   protected void ended(GateStage stage) {
      RUNS.remove(stage);
      GateA4Works.forget(stage);
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-82, -30, -82, 82, 62, 82);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 6, 70);
   }

   @Override
   public BlockPos heart() {
      return BlockPos.ZERO;
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return STONE;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateA4Place.build(canvas, arrangement);
   }

   @Override
   public int fallBelow() {
      return -24;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      double r = Math.hypot(x, z);
      if (r <= GateA4Pieces.CORE - .6) {
         return true;
      }
      return r > GateA4Pieces.RIM + 2 && !(Math.abs(x) < 5 && z < 0 && z > -50);
   }

   @Override
   protected BlockPos back(GateStage stage) {
      Mob lord = stage.lord();
      return stage.won || lord != null && (stage.clear != GateRoll.Clear.HUNT || stage.mood() >= GateA4Air.STORM) || stage.clear == GateRoll.Clear.HOLD && stage.near(0, 0, 14) ? new BlockPos(0, 0, 0) : this.entry();
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      int x = place.getX(), z = place.getZ();
      return Math.hypot(x, z) > GateA4Pieces.RIM + 2 && !(Math.abs(x) <= 4 && z < 0 && z >= -49) && !(Math.abs(x) <= 13 && z >= 58);
   }

   @Override
   public double lordReach() {
      return 18;
   }

   @Override
   public int sight() {
      return 14;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.BRICKS, Blocks.STONE_BRICKS, Blocks.WAXED_OXIDIZED_CUT_COPPER);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.CLOUD;
   }

   /** What leaks out of the stone goes up, fast, along its ring. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      for (int i = 0; i < 4; i++) {
         double z = (level.random.nextDouble() * 2 - 1) * ring * .8;
         level.sendParticles(ParticleTypes.CLOUD, at.x, at.y - ring * .7 + level.random.nextDouble() * ring, at.z + z, 0, 0, 1, 0, .34);
      }
      if (now % 60 < 5) {
         double z = (level.random.nextDouble() * 2 - 1) * ring * .5;
         level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z + z, 12, .3, ring * .4, .3, .2);
      }
      if (now % 200 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ELYTRA_FLYING, SoundSource.HOSTILE, .12F, .7F);
      }
   }

   /** A doormat, on either side. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            BlockPos pos = foot.offset(dx, 0, dz);
            if (Math.abs(dx) > 0 && level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isSolid()) {
               level.setBlock(pos, Blocks.BROWN_CARPET.defaultBlockState(), 2);
            }
         }
      }
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return List.of("hall", "piece", "lines", "bob", "safe", "anchor", "drawing", "model", "foldling", "lintel", "hod", "scaffold", "stair", "ostrand");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateA4Shapes.shape(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "piece" -> 110;
         case "lines" -> 60;
         case "bob", "drawing" -> 48;
         default -> 24;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("doorstep", 0, 6.5, 73, 180, 2), new View("reading", -40, 3.5, 51, 145, 2), new View("stairwell", -52, -1.5, 4, 180, 0), new View("windows", -52, -1.5, -10, 180, 48),
         new View("garden", -15, .5, -58, 250, 4), new View("belfry", 44, 10.5, 45, 220, -14), new View("spire", 54, 9.5, 20, 200, 8), new View("floor", 0, .5, 24, 180, -8), new View("storeys", 0, .5, 12, 180, -58),
         new View("over", 60, 60, 80, 142, 34), new View("under", -40, -20, 60, 215, -18), new View("foldling", 0, .5, 10, 180, -8, 14, "foldling", GateA4Creatures.Foldling.DART),
         new View("lintel", 0, .5, 10, 180, 0, 20, "lintel", GateA4Creatures.Lintel.COME), new View("hod", 0, .5, 10, 180, 0, 14, "hod", GateA4Creatures.Hod.LAY),
         new View("scaffold", 0, .5, 11, 180, -10, 22, "scaffold", GateA4Elites.OldScaffold.GANGWAY), new View("stair", 0, .5, 10, 180, -10, 22, "stair", GateA4Elites.WindingStair.UNWIND),
         new View("rule", 0, .5, 11, 180, -12, 14, "ostrand", GateA4Ostrand.RULE), new View("square", 0, .5, 11, 180, -12, 22, "ostrand", GateA4Ostrand.SQUARE),
         new View("plumb", 0, .5, 11, 180, -12, 34, "ostrand", GateA4Ostrand.PLUMB), new View("colonnade", 0, .5, 11, 180, -12, 40, "ostrand", GateA4Ostrand.COLONNADE),
         new View("strikeout", 0, .5, 11, 180, -12, 40, "ostrand", GateA4Ostrand.STRIKEOUT), new View("elevation", 0, .5, 11, 180, -12, 80, "ostrand", GateA4Ostrand.ELEVATION),
         new View("roll", 0, .5, 11, 180, -12, 20, "ostrand", GateA4Ostrand.ROLL), new View("letgo", 0, .5, 11, 180, -12, 60, "ostrand", GateA4Ostrand.LETGO));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      foldling = FloorMob.type("ga4", "foldling", GateA4Creatures.Foldling::new, .9F, .7F);
      lintel = FloorMob.type("ga4", "lintel", GateA4Creatures.Lintel::new, 1.4F, 2.9F);
      hod = FloorMob.type("ga4", "hod", GateA4Creatures.Hod::new, 1.0F, 2.3F);
      scaffold = FloorMob.type("ga4", "scaffold", GateA4Elites.OldScaffold::new, 2.6F, 5.8F);
      stair = FloorMob.type("ga4", "stair", GateA4Elites.WindingStair::new, 1.6F, 5.4F);
      ostrand = FloorMob.type("ga4", "ostrand", GateA4Ostrand::new, 2.0F, 7.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(foldling.get(), FloorMob.stats(.5, 1.0, .30).build());
      event.put(lintel.get(), FloorMob.stats(1.2, 1.0, .22).build());
      event.put(hod.get(), FloorMob.stats(1.0, 1.0, .24).build());
      event.put(scaffold.get(), FloorMob.stats(6.0, 1.3, .22).build());
      event.put(stair.get(), FloorMob.stats(5.0, 1.0, .24).build());
      event.put(ostrand.get(), GateLord.lord(Rank.A, 1.6, .24).build());
   }

   @Override
   public int enemies() {
      return 24;
   }

   @Override
   public int areas() {
      return 6;
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- the fight begins

   /** Middles of the groups in both arrangements (x is mirrored in the second): first two in slot 1, two in slot 2, two in slot 3, the side way. */
   private static final double[][][] SPOTS = {{{-42, 45, 3}, {-54, 34, 3}, {-52, -8, -2}, {-52, -29, -2}, {-11, -64, 0}, {2, -53, 0}, {50, 38, 10}}, {{-39, 44, 3}, {-57, 36, 3}, {-50, -11, 3}, {-55, -25, 3}, {-12, -62, 0}, {4, -62, 0}, {48, -38, 4}}};

   @Override
   protected void begin(GateStage stage) {
      Run run = run(stage);
      GateA4Works works = GateA4Works.of(stage);
      works.begin(stage);
      this.hidden(stage, run);
      if (stage.red) {
         this.guest(stage, run);
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         this.firstStone(stage, run);
         return;
      }
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      this.group(stage, 1, 13, stage.count(4), 0, 1);
      if (!hunt) {
         this.group(stage, 2, 9, 1, 2, 1);
      }
      this.group(stage, 3, 13, 1, stage.count(2), stage.count(2));
      if (!hunt) {
         run.elites[0][0] = this.put(stage, 4, scaffold.get(), 0, 0, 10);
         if (stage.twist == GateRoll.Twist.DOUBLE_ELITES) {
            run.elites[0][1] = this.put(stage, 4, scaffold.get(), 0, -4.5, 0);
         }
      }
      this.group(stage, 5, 13, stage.count(3), 1, 1);
      run.elites[1][0] = this.put(stage, 6, stair.get(), 0, 0, 10);
      this.put(stage, 6, lintel.get(), -4, 2, 10);
      this.put(stage, 6, lintel.get(), 4, 2, 10);
      this.put(stage, 6, hod.get(), 5, -4, 10);
      if (stage.twist == GateRoll.Twist.DOUBLE_ELITES) {
         run.elites[1][1] = this.put(stage, 6, stair.get(), -6, -3, 0);
      }
      if (!stage.red) {
         this.group(stage, SIDE, 11, 2, 1, 2);
      }
      if (stage.clear == GateRoll.Clear.PURGE) {
         stage.after(30, () -> works.flightsGo(stage));
      }
   }

   private void group(GateStage stage, int group, double sense, int foldlings, int lintels, int hods) {
      int all = foldlings + lintels + hods;
      for (int k = 0; k < all; k++) {
         double a = Math.PI * 2 * k / all + group, r = k < foldlings ? 4.6 : 3.4;
         EntityType<? extends GateA4Creature> type = k < foldlings ? foldling.get() : k < foldlings + lintels ? lintel.get() : hod.get();
         this.put(stage, group, type, Math.cos(a) * r, Math.sin(a) * r, sense);
      }
   }

   /** Puts one down asleep at the free place nearest to this one, counted from its group's middle. */
   private <T extends GateA4Creature> T put(GateStage stage, int group, EntityType<T> type, double dx, double dz, double sense) {
      double[] mid = SPOTS[stage.arrangement][group - 1];
      double m = stage.arrangement == 0 ? 1 : -1;
      for (int k = 0; k < 220; k++) {
         double a = k * 2.39996, r = .6 * Math.sqrt(k);
         int x = (int)Math.round((mid[0] + dx) * m + Math.cos(a) * r), z = (int)Math.round(mid[1] + dz + Math.sin(a) * r);
         Vec3 at = stage.world(x, mid[2], z);
         double y = GateA4Creature.ground(stage.level, at.x, at.y, at.z, 1);
         if (Double.isNaN(y) || Math.abs(y - at.y) > .7) {
            continue;
         }
         var box = type.getDimensions().makeBoundingBox(at.x, y + .02, at.z);
         // floor under all of it, air for all of it, nobody there yet
         double w = type.getWidth() * .5;
         boolean floor = true;
         for (int i = 0; i < 4 && floor; i++) {
            floor = !Double.isNaN(GateA4Creature.ground(stage.level, at.x + (i < 2 ? w : -w), y, at.z + (i % 2 == 0 ? w : -w), 1));
         }
         if (!floor || !stage.level.noCollision(box) || stage.level.getEntitiesOfClass(FloorMob.class, box.inflate(.7)).stream().anyMatch(Mob::isAlive)) {
            continue;
         }
         float yaw = (float)Math.toDegrees(Math.atan2(70 - z, -x)) - 90;
         T one = stage.add(group, type, x, stage.y(y), z, yaw);
         if (one != null) {
            one.sensing(sense);
         }
         return one;
      }
      return null;
   }

   /** A red gate: one of the pack's own under the bell, or a second great one of ours if its mod is not there. */
   private void guest(GateStage stage, Run run) {
      double[] mid = SPOTS[stage.arrangement][SIDE - 1];
      double x = stage.arrangement == 0 ? mid[0] : -mid[0], z = mid[1];
      Mob guest = stage.pack(stage.arrangement == 0 ? "cataclysm:kobolediator" : "threateningly_mobs:the_regalhart", x, mid[2], z, 180);
      if (guest != null) {
         guest.getPersistentData().putBoolean(GUEST, true);
         run.guest = guest;
         run.guestAt = guest.position();
         return;
      }
      if (stage.arrangement == 0) {
         this.put(stage, SIDE, stair.get(), 0, 0, 10);
      } else {
         this.put(stage, SIDE, scaffold.get(), 0, 0, 10);
      }
   }

   /** The first stone, on its trestles: a block with a year on it, and a garland that has dried. */
   private void firstStone(GateStage stage, Run run) {
      BlockPos at = stage.middle.offset(STONE);
      int flags = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
      for (int side = -1; side <= 1; side += 2) {
         stage.level.setBlock(at.offset(side, 0, 0), Blocks.DARK_OAK_FENCE.defaultBlockState(), flags);
      }
      for (int x = -1; x <= 1; x++) {
         stage.level.setBlock(at.offset(x, 1, 0), (x == 0 ? Blocks.CHISELED_STONE_BRICKS : Blocks.POLISHED_ANDESITE).defaultBlockState(), flags);
      }
      run.anchor = stage.prop("anchor", STONE.getX(), 0, STONE.getZ(), 0, 0);
   }

   /** The one paper here that does not go up: a child's drawing under a stone. */
   private void hidden(GateStage stage, Run run) {
      double[] at = stage.arrangement == 0 ? new double[]{56.4, 10, 43} : new double[]{-57.6, 4.6, -11.5};
      Vec3 w = stage.world(at[0], at[1], at[2]);
      double y = GateA4Creature.ground(stage.level, w.x, w.y, w.z, 4);
      run.find = stage.prop("drawing", at[0], Double.isNaN(y) ? at[1] : stage.y(y), at[2], 25, 0, .9F, .7F, (drawing, hunter) -> {
         if (drawing.state() != 0) {
            return;
         }
         drawing.state(1);
         stage.level.playSound(null, drawing.blockPosition(), SoundEvents.STONE_HIT, SoundSource.PLAYERS, .8F, 1.2F);
         stage.level.playSound(null, drawing.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.2F, 1.1F);
         stage.after(60, () -> stage.find(hunter));
         drawing.passing(400);
      });
   }

   // ---------------------------------------------------------------- the way

   @Override
   protected void opened(GateStage stage) {
      run(stage).opened = true;
      GateA4Works.of(stage).flightsCome(stage);
   }

   @Override
   protected void lord(GateStage stage) {
      run(stage).opened = true;
      GateA4Works works = GateA4Works.of(stage);
      if (stage.clear == GateRoll.Clear.HUNT) {
         GateA4Ostrand one = stage.lord(ostrand.get(), 0, 0, -6, 0);
         if (one != null) {
            one.setOut();
         }
         return;
      }
      // the floor is closed: the wind brings whoever is still on the way, and the flights go again
      for (ServerPlayer hunter : stage.everyone()) {
         double x = stage.x(hunter.getX()), z = stage.z(hunter.getZ());
         if (Math.hypot(x, z) > GateA4Pieces.RIM) {
            GateA4Works.carry(stage, hunter, 10);
         }
      }
      stage.lord(ostrand.get(), 0, 0, stage.clear == GateRoll.Clear.HOLD ? -9 : -6, 0);
      if (stage.clear == GateRoll.Clear.PURGE) {
         stage.after(20, () -> works.flightsGo(stage));
      }
      stage.mood(GateA4Air.FIRST);
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int group = stage.waveGroup(), sides = wave < 3 ? 2 : 4;
      int[] n = switch (wave) {
         case 1 -> new int[]{4, 0, 0, 0, 0};
         case 2 -> new int[]{2, 2, 0, 0, 0};
         case 3 -> new int[]{2, 1, 2, 0, 0};
         case 4 -> new int[]{2, 2, 2, 0, 0};
         case 5 -> new int[]{2, 0, 1, stage.elites(1), 0};
         default -> new int[]{0, 2, 0, 0, stage.elites(1)};
      };
      List<EntityType<? extends GateA4Creature>> types = List.of(foldling.get(), lintel.get(), hod.get(), scaffold.get(), stair.get());
      int k = 0;
      for (int kind = 0; kind < 5; kind++) {
         int many = kind < 3 ? n[kind] == 0 ? 0 : stage.count(n[kind]) : n[kind];
         for (int i = 0; i < many; i++, k++) {
            // they come up over the rim on a gust
            double a = Math.PI * 2 * (k % sides) / sides + wave * .8 + (k / sides) * .2, r = kind == 0 ? 23 : 21, x = Math.cos(a) * r, z = Math.sin(a) * r;
            Vec3 at = stage.world(x, 0, z);
            for (int t = 0; t < 30; t += 4) {
               stage.after(1 + t, () -> stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + .2, at.z, 6, .8, .1, .8, .05));
            }
            EntityType<? extends GateA4Creature> type = types.get(kind);
            GateA4Creature one = stage.add(group, type, x, 0, z, (float)Math.toDegrees(a) + 90);
            if (one != null) {
               one.sensing(0);
               stage.after(30, one::rouse);
            }
         }
      }
      stage.sound(SoundEvents.BREEZE_JUMP, 0, 1, 0, 3, .6F);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.mood(phase == 2 ? GateA4Air.STORM : GateA4Air.LAND);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      Run run = run(stage);
      GateA4Works works = GateA4Works.of(stage);
      if (works.hall == null) {
         return;
      }
      works.tick(stage);
      if (stage.won) {
         return;
      }
      if (stage.age % 10 == 0) {
         if (run.anchor != null && run.anchor.state() != 100 - stage.anchor()) {
            run.anchor.state(100 - stage.anchor());
         }
         Mob lord = stage.lord();
         if (stage.timeLeft() >= 0) {
            works.land(stage.timeLeft() / (20F * 60 * 19));
         } else if (lord instanceof GateA4Ostrand one && one.phase() >= 3) {
            works.land(one.getHealth() / (one.getMaxHealth() / 3));
         }
      }
      if (run.guest != null && stage.age % 20 == 3) {
         if (!run.guest.isAlive()) {
            run.guest = null;
         } else if (run.guest.position().distanceTo(run.guestAt) > 9 || run.guest.getY() < run.guestAt.y - 4) {
            run.guest.teleportTo(run.guestAt.x, run.guestAt.y, run.guestAt.z);
         }
      }
      if (stage.clear != GateRoll.Clear.HOLD && stage.age % 5 == 0) {
         this.wakes(stage, run);
      }
   }

   /** Groups wake whole; the second of two great ones when the first is down; and nobody is left over. */
   private void wakes(GateStage stage, Run run) {
      for (FloorMob[] pair : run.elites) {
         if (pair[1] != null && pair[1].asleep() && pair[0] != null && !pair[0].isAlive()) {
            pair[1].rouse();
         }
      }
      boolean any = false;
      for (int group = 1; group <= SIDE; group++) {
         List<FloorMob> all = stage.group(group);
         boolean awake = all.stream().anyMatch(m -> !m.asleep());
         any |= awake && group != SIDE;
         if (awake) {
            for (FloorMob one : all) {
               if (one.asleep() && one != run.elites[0][1] && one != run.elites[1][1] && stage.awake() < stage.most() + 1) {
                  one.rouse();
               }
            }
         }
      }
      for (int first = 1; first <= 5; first += 2) {
         if (stage.group(first).size() <= 1) {
            this.call(stage, first + 1, first == 3 ? 34 : 26);
         }
      }
      boolean out = stage.hunters().stream().anyMatch(p -> stage.z(p.getZ()) < 58);
      run.quiet = any || !out || run.opened && stage.clear == GateRoll.Clear.PURGE ? 0 : run.quiet + 5;
      if (run.quiet > 500) {
         run.quiet = 0;
         FloorMob next = null;
         double near = 1e9;
         for (int group = 1; group <= this.areas(); group++) {
            for (FloorMob one : stage.group(group)) {
               for (ServerPlayer hunter : stage.hunters()) {
                  if (one.asleep() && one.distanceToSqr(hunter) < near) {
                     near = one.distanceToSqr(hunter);
                     next = one;
                  }
               }
            }
         }
         if (next != null) {
            stage.wake(next.group());
         }
      }
   }

   /** Wakes a group if a hunter is about there already. */
   private void call(GateStage stage, int group, double reach) {
      for (FloorMob one : stage.group(group)) {
         if (one.asleep() && one != run(stage).elites[0][1] && one != run(stage).elites[1][1] && stage.near(stage.x(one.getX()), stage.z(one.getZ()), reach) && stage.awake() < stage.most()) {
            one.rouse();
         }
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return GateA4Air.END;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      Run run = run(stage);
      GateA4Works works = GateA4Works.of(stage);
      if (t == 0) {
         stage.mood(GateA4Air.DOWN);
         stage.sound(SoundEvents.CALCITE_PLACE, 0, 1, 0, 2, .7F);
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.removeEffect(net.minecraft.world.effect.MobEffects.JUMP);
            hunter.removeEffect(net.minecraft.world.effect.MobEffects.LEVITATION);
         }
      }
      if (t == 30 && !run.model) {
         // the tower as he drew it stays where he stood
         run.model = true;
         Mob lord = stage.lord();
         double x = lord == null ? 0 : stage.x(lord.getX()), z = lord == null ? 4 : stage.z(lord.getZ()), r = Math.hypot(x, z), far = r > 10 ? 10 / r : r < 2.5 ? 0 : 1;
         stage.prop("model", far == 0 ? 0 : x * far, 0, far == 0 ? -3 : z * far, 12, 0);
         stage.sound(SoundEvents.BOOK_PAGE_TURN, 0, 2, 0, 2.4F, .5F);
      }
      // the wind that has been there since the first step gets less, and then there is nothing
      if (t < 150 && t % 50 == 5) {
         float loud = .10F * (1 - t / 150F);
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(SoundEvents.ELYTRA_FLYING.getLocation(), SoundSource.AMBIENT));
            hunter.playNotifySound(SoundEvents.ELYTRA_FLYING, SoundSource.AMBIENT, loud, .55F);
         }
      }
      if (t == 165) {
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(SoundEvents.ELYTRA_FLYING.getLocation(), SoundSource.AMBIENT));
         }
      }
      if (t == GateA4Air.LAY && !run.laid) {
         run.laid = true;
         works.land(stage);
      }
      if (t == GateA4Air.BUMP && !run.bumped) {
         run.bumped = true;
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.playNotifySound(SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.AMBIENT, 1.0F, .5F);
            hunter.playNotifySound(SoundEvents.ROOTED_DIRT_PLACE, SoundSource.AMBIENT, 1.4F, .5F);
            if (hunter.onGround()) {
               hunter.setDeltaMovement(0, .16, 0);
               hunter.hurtMarked = true;
            }
         }
         stage.after(16, () -> stage.sound(SoundEvents.BELL_BLOCK, stage.arrangement == 0 ? 50 : -48, 10, stage.arrangement == 0 ? 38 : -38, 6, .7F));
      }
      if (t > GateA4Air.CLEARS + 10 && t % 26 == 0) {
         this.birds(stage);
      }
   }

   private void birds(GateStage stage) {
      double a = stage.level.random.nextDouble() * Math.PI * 2;
      stage.sound(SoundEvents.PARROT_AMBIENT, Math.cos(a) * 14, 5, Math.sin(a) * 14, .5F, 1.5F + stage.level.random.nextFloat() * .4F);
   }
}
