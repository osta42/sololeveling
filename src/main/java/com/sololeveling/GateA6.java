package com.sololeveling;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate a6, The Red Thread: a maze whose hedges sink and rise, one red thread that always shows the way, and a toy bull
 * grown as large as a barn that runs wherever the thread is laid. The plan is docs/gates/a6-red-thread.md.
 */
public final class GateA6 extends GatePlan {
   /** What a hold defends: the foot of the great needle. */
   static final BlockPos FOOT = BlockPos.ZERO;
   /** How the place looks: still, the hedges in the heart, he comes apart, the end. */
   static final int STILL = 0, IN = 1, APART = 2, END = 3;
   /** The moments of the ending: the toy, the mist, the line, the garden gate, the last. */
   public static final int TOY = 100, MIST = 160, LINE = 280, OPENS = 320, LAST = 420;
   private static final int SIDE = 7, HIS = 8;

   private static DeferredHolder<EntityType<?>, EntityType<GateA6Creatures.Moppet>> moppet;
   private static DeferredHolder<EntityType<?>, EntityType<GateA6Creatures.Snips>> snips;
   private static DeferredHolder<EntityType<?>, EntityType<GateA6Creatures.Pincushion>> pincushion;
   private static DeferredHolder<EntityType<?>, EntityType<GateA6Elites.Pleacher>> pleacher;
   private static DeferredHolder<EntityType<?>, EntityType<GateA6Elites.Distaff>> distaff;
   private static DeferredHolder<EntityType<?>, EntityType<GateA6Round>> round;
   private static DeferredHolder<EntityType<?>, EntityType<GateA6Bull>> bull;

   /** What is remembered of one fight. */
   private static final class Run {
      final FloorMob[][] elites = new FloorMob[2][2];
      FloorProp hall, anchor;
      Mob guest;
      Vec3 guestAt;
      double toyX, toyZ = 4;
      int quiet, next = -1;
      boolean opened, toy, wheel;
   }

   private static final Map<GateStage, Run> RUNS = new StageMap<>();

   public GateA6() {
      super("a6", 0xE0182C);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:red_wool", 32, 64), GateSpoils.e("minecraft:redstone_block", 12, 24), GateSpoils.e("silentgems:ruby", 5, 8));
   }

   private static Run run(GateStage stage) {
      return RUNS.computeIfAbsent(stage, s -> new Run());
   }

   @Override
   protected void ended(GateStage stage) {
      RUNS.remove(stage);
      GateA6Hedges.forget(stage);
      GateA6Thread.forget(stage);
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-82, -8, -82, 82, 62, 82);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, GateA6Place.UP, 73);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, 8);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return FOOT;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateA6Place.build(canvas, arrangement);
   }

   @Override
   public int fallBelow() {
      return -6;
   }

   @Override
   public float fallCost() {
      return .05F;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return y > -1 && y < 1.5 && GateA6Maze.at(x, z) >= 0 && z < 56 && !GateA6Hedges.of(stage).solid(x, z);
   }

   @Override
   protected BlockPos back(GateStage stage) {
      return stage.won || stage.lord() != null && !(stage.lord() instanceof GateA6Bull one && one.hunts()) || stage.clear == GateRoll.Clear.HOLD ? new BlockPos(6, 0, 15) : this.entry();
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      return false;
   }

   @Override
   public double lordReach() {
      return 26;
   }

   @Override
   public int sight() {
      return 14;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.MOSS_BLOCK, Blocks.SMOOTH_SANDSTONE, Blocks.SPRUCE_LEAVES);
   }

   @Override
   public ParticleOptions leak() {
      return new DustParticleOptions(GateA6Thread.RED.toVector3f(), .8F);
   }

   /** One red thread that hangs through the ring and is drawn in, a hand's breadth at a time. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      DustParticleOptions red = new DustParticleOptions(GateA6Thread.RED.toVector3f(), 1.1F);
      double pull = now % 60 < 8 ? now % 60 / 8.0 : 1;
      for (int i = 0; i < 12; i++) {
         double t = i / 11.0, x = 3.4 * (1 - t) - pull * .3 * (1 - t), sag = Math.sin(Math.PI * t) * .6;
         double y = at.y - ring * .2 - (1 - t) * (ring * .7 - .1) - sag;
         level.sendParticles(red, at.x + x, y, at.z + .3 * Math.sin(t * 5), 1, .01, .01, .01, 0);
      }
      if (now % 60 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOL_STEP, SoundSource.HOSTILE, .3F, .6F);
      }
   }

   /** Leaves round its foot. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int wide = (int)Math.ceil(ring * .8);
      for (int x = -2; x <= 2; x++) {
         for (int z = -wide - 1; z <= wide + 1; z++) {
            BlockPos pos = foot.offset(x, 0, z);
            boolean side = Math.abs(z) >= wide;
            if ((side || Math.abs(x) == 2 && Math.abs(z) > 1) && HallMath.hash(pos.getX(), pos.getZ(), 5) > .45 && level.getBlockState(pos).isAir() && level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), Direction.UP)) {
               level.setBlock(pos, (HallMath.hash(x, z, 3) > .6 ? Blocks.AZALEA_LEAVES : Blocks.SPRUCE_LEAVES).defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), 2);
            }
         }
      }
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return List.of("hall", "way", "strand", "ball", "stone", "line", "root", "ground", "straight", "toy", "wheel", "moppet", "snips", "pincushion", "pleacher", "distaff", "bull");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateA6Shapes.shape(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "way" -> 130;
         case "strand", "stone", "ball", "line" -> 80;
         case "straight" -> 160;
         default -> 30;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("terrace", 0, GateA6Place.UP, 73, 180, 8), new View("stairs", 0, 1, 56, 180, -8), new View("first", -41, 0, 29, 82, -4), new View("second", -41, 0, -18, 170, -6), new View("third", 4, 0, -49, 80, -6),
         new View("blind", 50, 0, 2, 178, -4), new View("lane", -30, 0, 23, 180, -12), new View("heart", 0, 0, 20, 180, -16), new View("over", 60, 56, 78, 142, 38), new View("needle", -14, 0, 14, 225, -30),
         new View("moppet", 0, 0, 17, 180, -4, 14, "moppet", GateA6Creatures.Moppet.POUNCE), new View("snips", 0, 0, 17, 180, -6, 14, "snips", GateA6Creatures.Snips.CUT), new View("pincushion", 0, 0, 17, 180, -2, 17, "pincushion", GateA6Creatures.Pincushion.VOLLEY),
         new View("pleacher", 0, 0, 18, 180, -10, 20, "pleacher", GateA6Elites.Pleacher.BILL), new View("distaff", 0, 0, 18, 180, -10, 22, "distaff", GateA6Elites.Distaff.WHIRL),
         new View("horns", 0, 0, 20, 180, -8, 15, "bull", GateA6Bull.HORNS), new View("charge", 0, 0, 20, 180, -8, 30, "bull", GateA6Bull.CHARGE), new View("stamp", 0, 0, 20, 180, -8, 22, "bull", GateA6Bull.STAMP),
         new View("follow", 0, 0, 20, 180, -8, 26, "bull", GateA6Bull.FOLLOW), new View("toss", 0, 0, 20, 180, -8, 21, "bull", GateA6Bull.TOSS), new View("winding", 0, 0, 20, 180, -8, 40, "bull", GateA6Bull.WIND), new View("stuck", 0, 0, 20, 180, -8, 40, "bull", GateA6Bull.STUCK));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      moppet = FloorMob.type("ga6", "moppet", GateA6Creatures.Moppet::new, .8F, 1.8F);
      snips = FloorMob.type("ga6", "snips", GateA6Creatures.Snips::new, .9F, 2.3F);
      pincushion = FloorMob.type("ga6", "pincushion", GateA6Creatures.Pincushion::new, 1.2F, 1.3F);
      pleacher = FloorMob.type("ga6", "pleacher", GateA6Elites.Pleacher::new, 2.2F, 4.7F);
      distaff = FloorMob.type("ga6", "distaff", GateA6Elites.Distaff::new, 1.4F, 4.3F);
      round = FloorMob.type("ga6", "round", GateA6Round::new, 3.4F, 6.4F);
      bull = FloorMob.type("ga6", "bull", GateA6Bull::new, 3.4F, 6.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(moppet.get(), FloorMob.stats(1.0, 1.0, .29).build());
      event.put(snips.get(), FloorMob.stats(.9, 1.0, .27).build());
      event.put(pincushion.get(), FloorMob.stats(1.1, .9, .20).build());
      event.put(pleacher.get(), FloorMob.stats(6.0, 1.3, .21).build());
      event.put(distaff.get(), FloorMob.stats(5.0, 1.1, .28).build());
      event.put(round.get(), FloorMob.stats(10.0, 1.6, .30).build());
      event.put(bull.get(), GateLord.lord(Rank.A, 1.6, .27).build());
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

   /** The middle of a group: which clearing, and which half of it. */
   private static double[] spot(GateStage stage, int group) {
      GateA6Maze maze = GateA6Hedges.of(stage).maze;
      if (group == SIDE) {
         return GateA6Place.out(maze, GateA6Maze.SIDE, -2, 0);
      }
      int part = (group + 1) / 2;
      double[] room = maze.room(part);
      // the first of the two is the one nearer to where the thread comes in
      double[] a = GateA6Place.out(maze, part, -GateA6Place.SPOT, 0), b = GateA6Place.out(maze, part, GateA6Place.SPOT, 0);
      double[] from = part == 1 ? new double[]{0, 50} : maze.room(part - 1);
      boolean near = Math.hypot(a[0] - from[0], a[1] - from[1]) < Math.hypot(b[0] - from[0], b[1] - from[1]);
      return room[0] > 999 ? room : near == (group % 2 == 1) ? a : b;
   }

   @Override
   protected void begin(GateStage stage) {
      Run run = run(stage);
      GateA6Hedges hedges = GateA6Hedges.of(stage);
      run.hall = stage.prop("hall", 0, 0, 0, 0, stage.arrangement * 2000);
      // the great needle is iron where one can walk into it
      for (int x = -1; x <= 1; x++) {
         for (int z = -1; z <= 1; z++) {
            for (int y = 0; y < (x == 0 && z == 0 ? 12 : 4); y++) {
               if (x == 0 || z == 0) {
                  stage.level.setBlock(stage.middle.offset(x, y, z), Blocks.BARRIER.defaultBlockState(), GateA6Hedges.FLAGS);
               }
            }
         }
      }
      GateA6Thread.of(stage).begin();
      this.hidden(stage, run);
      if (stage.red) {
         this.guest(stage, run);
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         GateA6Maze.straight().forEach(edge -> hedges.now(edge, false));
         run.anchor = stage.prop("ground", 0, 0, 0, 0, 0);
         return;
      }
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      if (!hunt) {
         hedges.now(hedges.maze.gate(), true);
      }
      this.group(stage, 1, 11, stage.count(3), 1, 0);
      if (!hunt) {
         this.group(stage, 2, 9, 0, 2, 2);
      }
      this.group(stage, 3, 11, stage.count(3), 0, 2);
      if (!hunt) {
         run.elites[0][0] = this.put(stage, 4, pleacher.get(), 0, 0, 9);
         if (stage.twist == GateRoll.Twist.DOUBLE_ELITES) {
            run.elites[0][1] = this.put(stage, 4, pleacher.get(), 0, 5, 0);
         }
      }
      this.group(stage, 5, 11, 2, stage.count(2), 1);
      run.elites[1][0] = this.put(stage, 6, distaff.get(), 0, 0, 9);
      this.group(stage, 6, 9, 2, 0, 2);
      if (stage.twist == GateRoll.Twist.DOUBLE_ELITES) {
         run.elites[1][1] = this.put(stage, 6, distaff.get(), 3, 4, 0);
      }
      if (!stage.red) {
         this.group(stage, SIDE, 11, 2, 2, 1);
      }
   }

   private void group(GateStage stage, int group, double sense, int moppets, int snipses, int cushions) {
      int all = moppets + snipses + cushions;
      for (int k = 0; k < all; k++) {
         double a = Math.PI * 2 * k / all + group, r = k < moppets ? 3.6 : 4.6;
         EntityType<? extends GateA6Creature> type = k < moppets ? moppet.get() : k < moppets + snipses ? snips.get() : pincushion.get();
         this.put(stage, group, type, Math.cos(a) * r, Math.sin(a) * r, sense);
      }
   }

   /** Puts one down asleep at the free place nearest to this one, counted from its group's middle, in its own clearing. */
   private <T extends GateA6Creature> T put(GateStage stage, int group, EntityType<T> type, double dx, double dz, double sense) {
      double[] mid = spot(stage, group);
      GateA6Maze maze = GateA6Hedges.of(stage).maze;
      int part = group == SIDE ? GateA6Maze.SIDE : (group + 1) / 2;
      for (int k = 0; k < 400; k++) {
         double a = k * 2.39996, r = .6 * Math.sqrt(k);
         double x = Math.round(mid[0] + dx + Math.cos(a) * r), z = Math.round(mid[1] + dz + Math.sin(a) * r);
         if (maze.part(GateA6Maze.at(x, z)) != part) {
            continue;
         }
         Vec3 at = stage.world(x, 0, z);
         double w = type.getWidth() * .5;
         boolean floor = true;
         for (int i = 0; i < 5 && floor; i++) {
            double gx = i == 4 ? 0 : i < 2 ? w : -w, gz = i == 4 ? 0 : i % 2 == 0 ? w : -w, gy = GateA6Creature.ground(stage.level, at.x + gx, at.y, at.z + gz, 1);
            floor = !Double.isNaN(gy) && Math.abs(gy - at.y) < .3;
         }
         var box = type.getDimensions().makeBoundingBox(at.x, at.y + .02, at.z);
         if (!floor || !stage.level.noCollision(box.inflate(.25, 0, .25)) || stage.level.getEntitiesOfClass(FloorMob.class, box.inflate(.6)).stream().anyMatch(Mob::isAlive)) {
            continue;
         }
         float yaw = (float)(HallMath.hash((int)x, (int)z, 3) * 360);
         T one = stage.add(group, type, x, 0, z, yaw);
         if (one != null) {
            one.sensing(sense);
         }
         return one;
      }
      return null;
   }

   /** A red gate: one of the pack's own in the Blind Corner, or a great one of ours if its mod is not there. */
   private void guest(GateStage stage, Run run) {
      double[] mid = spot(stage, SIDE);
      Mob guest = stage.pack(stage.arrangement == 0 ? "mowziesmobs:ferrous_wroughtnaut" : "cataclysm:kobolediator", mid[0], 0, mid[1], 180);
      if (guest != null) {
         run.guest = guest;
         run.guestAt = guest.position();
         return;
      }
      EntityType<? extends GateA6Creature> own = stage.arrangement == 0 ? pleacher.get() : distaff.get();
      this.put(stage, SIDE, own, 0, 0, 9);
   }

   /** One small wooden wheel in the Blind Corner, half in the grass. */
   private void hidden(GateStage stage, Run run) {
      double[] at = GateA6Place.out(GateA6Hedges.of(stage).maze, GateA6Maze.SIDE, 9.5, 5);
      stage.prop("wheel", at[0], 0, at[1], 35, 0, .9F, .9F, (wheel, hunter) -> {
         if (wheel.state() != 0) {
            return;
         }
         wheel.state(1);
         run.wheel = true;
         stage.level.playSound(null, wheel.blockPosition(), SoundEvents.WOOD_HIT, SoundSource.PLAYERS, 1, 1.6F);
         stage.after(46, () -> {
            stage.level.playSound(null, wheel.blockPosition(), SoundEvents.WOOD_FALL, SoundSource.PLAYERS, 1, 1.5F);
            stage.find(hunter);
         });
      });
   }

   @Override
   protected void opened(GateStage stage) {
      Run run = run(stage);
      run.opened = true;
      if (stage.clear == GateRoll.Clear.PURGE) {
         GateA6Hedges hedges = GateA6Hedges.of(stage);
         hedges.sink(hedges.maze.gate());
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.playNotifySound(SoundEvents.COW_AMBIENT, SoundSource.HOSTILE, .8F, .45F);
         }
      }
   }

   /** Where he stands with his nose on the thread: behind the needle, from the gate. */
   static double[] stand(GateStage stage) {
      return stage.arrangement == 0 || stage.clear == GateRoll.Clear.HOLD ? new double[]{0, stage.clear == GateRoll.Clear.HOLD ? -14 : 12} : new double[]{12, 0};
   }

   @Override
   protected void lord(GateStage stage) {
      run(stage).opened = true;
      GateA6Thread thread = GateA6Thread.of(stage);
      if (thread.round != null) {
         thread.round.discard();
         thread.round = null;
         thread.clear();
      }
      double[] at = stand(stage);
      GateA6Bull one = stage.lord(bull.get(), at[0], 0, at[1], stage.arrangement == 0 ? 180 : 90);
      if (one != null && stage.clear == GateRoll.Clear.HUNT) {
         one.setOut();
      }
   }

   /** A thread has been laid in a clearing, and he comes along it out of the maze. */
   static void comes(GateStage stage, GateA6Thread thread) {
      double[] from = thread.trail.points.get(0);
      GateA6Hedges hedges = GateA6Hedges.of(stage);
      GateA6Round one = stage.add(HIS, round.get(), from[0], -9, from[1], 0);
      if (one == null) {
         thread.clear();
         return;
      }
      GateStage.worthless(one);
      thread.round = one;
      one.sets(hedges, thread);
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int group = stage.waveGroup(), sides = wave < 3 ? 2 : 4;
      // Moppets, Snips, Pincushions, the Pleacher, the Distaff
      int[] n = switch (wave) {
         case 1 -> new int[]{3, 1, 0, 0, 0};
         case 2 -> new int[]{0, 2, 2, 0, 0};
         case 3 -> new int[]{3, 0, 2, 0, 0};
         case 4 -> new int[]{2, 2, 2, 0, 0};
         case 5 -> new int[]{2, 0, 1, stage.elites(1), 0};
         default -> new int[]{0, 2, 0, 0, stage.elites(1)};
      };
      List<EntityType<? extends GateA6Creature>> types = List.of(moppet.get(), snips.get(), pincushion.get(), pleacher.get(), distaff.get());
      int k = 0;
      for (int kind = 0; kind < 5; kind++) {
         int many = kind < 3 ? n[kind] == 0 ? 0 : stage.count(n[kind]) : n[kind];
         for (int i = 0; i < many; i++, k++) {
            // out of the hedge at the rim: west and east, then north and south too
            int side = k % sides;
            double along = ((k / sides) % 5 - 1) * 4 + (kind >= 3 ? 2 : 0), x = side == 0 ? -20 : side == 1 ? 20 : along + 5, z = side < 2 ? along : side == 2 ? -20 : 20;
            Vec3 at = stage.world(x, 0, z);
            for (int t = 0; t < 30; t += 5) {
               stage.after(1 + t, () -> stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_LEAVES.defaultBlockState()), at.x, at.y + 1.4, at.z, 14, .6, 1, .6, .1));
            }
            stage.after(3, () -> stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.HOSTILE, 1.6F, .6F));
            GateA6Creature one = stage.add(group, types.get(kind), x, 0, z, (float)Math.toDegrees(Math.atan2(-z, -x)) - 90);
            if (one != null) {
               one.sensing(0);
               stage.after(30, one::rouse);
            }
         }
      }
      if (wave >= 2) {
         GateA6Thread.of(stage).put(GateA6Maze.HEART, wave % 2 == 0 ? 7 : -7, 5);
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.mood(phase == 2 ? IN : APART);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      Run run = run(stage);
      if (run.hall == null) {
         return;
      }
      if (stage.won) {
         return;
      }
      GateA6Hedges hedges = GateA6Hedges.of(stage);
      GateA6Thread thread = GateA6Thread.of(stage);
      boolean his = stage.lord() instanceof GateA6Bull one && !one.hunts();
      boolean inside = stage.everyone().stream().anyMatch(p -> stage.z(p.getZ()) < 55);
      hedges.tick(inside && !his && stage.clear != GateRoll.Clear.HOLD);
      thread.tick();
      if (stage.age % 5 == 0) {
         this.way(stage, run, hedges, thread);
      }
      if (stage.age % 10 == 0) {
         if (run.anchor != null && run.anchor.state() != 100 - stage.anchor()) {
            run.anchor.state(100 - stage.anchor());
         }
         if (stage.timeLeft() >= 0) {
            // the sun goes down as the time does
            int left = Math.clamp((long)(stage.timeLeft() * 255.0 / (20 * 60 * 19)), 0, 255), state = stage.arrangement * 2000 + 1000 + left;
            if (run.hall.state() != state) {
               run.hall.state(state);
            }
         }
      }
      if (run.guest != null && stage.age % 20 == 3) {
         if (!run.guest.isAlive()) {
            run.guest = null;
         } else if (run.guest.position().distanceTo(run.guestAt) > 15 || run.guest.getY() > run.guestAt.y + 5) {
            run.guest.teleportTo(run.guestAt.x, run.guestAt.y, run.guestAt.z);
         }
      }
      if (stage.clear != GateRoll.Clear.HOLD && stage.age % 5 == 0) {
         this.wakes(stage, run);
      }
      if (stage.age % 170 == 60 && stage.lord() == null && inside) {
         // hoofs, far off, from where he is
         double[] at = stand(stage);
         for (int k = 0; k < 4; k++) {
            stage.after(k * 9, () -> stage.sound(SoundEvents.CAMEL_STEP, at[0], 0, at[1], 4.5F, .5F));
         }
      }
   }

   /** The thread on the ground: through the clearings still to be cleared, to the heart. */
   private void way(GateStage stage, Run run, GateA6Hedges hedges, GateA6Thread thread) {
      int next = 1;
      if (stage.clear == GateRoll.Clear.HOLD || stage.lord() instanceof GateA6Bull one && !one.hunts()) {
         next = 4;
      } else {
         while (next < 4 && stage.down(next * 2 - 1) && stage.down(next * 2)) {
            next++;
         }
      }
      if (hedges.changed || next != run.next) {
         hedges.changed = false;
         run.next = next;
         thread.show(hedges.maze.thread(GateA6Maze.DOOR, next));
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
            this.call(stage, run, first + 1);
         }
      }
      boolean out = stage.hunters().stream().anyMatch(p -> stage.z(p.getZ()) < 55);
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

   /** Wakes a group if a hunter is in that clearing already. */
   private void call(GateStage stage, Run run, int group) {
      double[] at = spot(stage, group);
      for (FloorMob one : stage.group(group)) {
         if (one.asleep() && one != run.elites[0][1] && one != run.elites[1][1] && stage.near(at[0], at[1], 18) && stage.awake() < stage.most()) {
            one.rouse();
         }
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return LAST;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      Run run = run(stage);
      if (t == 0) {
         stage.mood(END);
         GateA6Thread.of(stage).end();
         if (run.anchor != null) {
            run.anchor.discard();
         }
         Mob lord = stage.lord();
         run.toyX = lord == null ? 0 : Math.clamp(stage.x(lord.getX()), -13, 13);
         run.toyZ = lord == null ? 4 : Math.clamp(stage.z(lord.getZ()), -13, 13);
         if (Math.hypot(run.toyX, run.toyZ - 8) < 3) {
            // the chest rises there
            run.toyX = -4;
         }
         stage.sound(SoundEvents.LEASH_KNOT_BREAK, 0, 2, 0, 3, .5F);
      }
      GateA6Hedges.of(stage).ending(t);
      if (t == 60) {
         // the needle's foot goes with the needle. The stones stay: they were here before the maze
         for (int x = -11; x <= 11; x++) {
            for (int z = -11; z <= 11; z++) {
               for (int y = 0; y < 12; y++) {
                  BlockPos pos = stage.middle.offset(x, y, z);
                  Block block = stage.level.getBlockState(pos).getBlock();
                  if (block == Blocks.BARRIER) {
                     stage.level.setBlock(pos, Blocks.AIR.defaultBlockState(), GateA6Hedges.FLAGS);
                  }
               }
            }
         }
      }
      if (t == TOY && !run.toy) {
         run.toy = true;
         float yaw = (float)Math.toDegrees(Math.atan2(65 - run.toyZ, -run.toyX)) - 90;
         stage.prop("toy", run.toyX, 0, run.toyZ, yaw, run.wheel ? 1 : 0);
         stage.sound(SoundEvents.WOOD_FALL, run.toyX, 0, run.toyZ, 1.4F, 1.3F);
      }
      if (t == LINE) {
         // it is not far. It never was
         double dx = -run.toyX, dz = 57 - run.toyZ;
         stage.prop("straight", run.toyX, 0, run.toyZ, (float)Math.toDegrees(Math.atan2(dz, dx)) - 90, (int)Math.round(Math.hypot(dx, dz) * 4));
         stage.sound(SoundEvents.NOTE_BLOCK_HARP.value(), run.toyX, 1, run.toyZ, 2.4F, .7F);
      }
      if (t == OPENS) {
         for (int x = -2; x <= 2; x++) {
            for (int y = GateA6Place.UP; y < GateA6Place.UP + 5; y++) {
               stage.level.setBlock(stage.middle.offset(x, y, 81), Blocks.AIR.defaultBlockState(), GateA6Hedges.FLAGS);
            }
         }
         stage.sound(SoundEvents.FENCE_GATE_OPEN, 0, 13, 78, 5, .5F);
         stage.sound(SoundEvents.CHAIN_FALL, 0, 13, 78, 4, .6F);
      }
      if (t >= MIST && t % 46 == 0) {
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.playNotifySound(SoundEvents.PARROT_AMBIENT, SoundSource.AMBIENT, .18F, 1.5F + (t / 46 % 3) * .15F);
         }
      }
   }
}
