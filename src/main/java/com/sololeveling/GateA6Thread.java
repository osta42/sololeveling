package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The red thread of one fight in gate a6: the way it shows on the ground, the ball in each clearing, what a hunter lays
 * with it, and the standing stones that stop whoever follows it. Sections 2 and 4 of docs/gates/a6-red-thread.md.
 *
 * <p>A thing on the ground can be told one number only, so both threads are written in steps: the way in steps of a cell,
 * twelve to a piece; the laid one in steps of two blocks in 31 directions, six to a piece. The server keeps the same
 * rounded steps: the Bull runs exactly on what is seen.
 */
public final class GateA6Thread {
   /** Steps of the laid thread: how long one is, how many there are, how many directions, how many to a piece. */
   public static final double STEP = 2;
   public static final int STEPS = 24, WAYS = 31, PIECE = 6, CELLS = 12;
   /** Added to a piece's number while it glows. */
   public static final int LIT = 1 << 30;
   /** How near a stone the thread must pass, and for how long a stone lies broken. */
   static final double CORNER = 2.3;
   private static final int BROKEN = 800, HOLDS = 200, AGAIN = 600;
   static final Vec3 RED = Vec3.fromRGB24(0xE0182C);
   private static final Map<GateStage, GateA6Thread> ALL = new WeakHashMap<>();

   /** A stone that stands, or lies broken until then. */
   static final class Stone {
      final double x, z;
      FloorProp prop;
      int until;

      Stone(double x, double z) {
         this.x = x;
         this.z = z;
      }
   }

   /** The thread one hunter has laid. */
   static final class Trail {
      /** Which clearing it is in: 1 to 4, or 5 for the heart. */
      final int part;
      final List<double[]> points = new ArrayList<>();
      final List<FloorProp> pieces = new ArrayList<>();
      final List<Integer> numbers = new ArrayList<>();
      ServerPlayer holder;
      int age;
      boolean lit;

      Trail(int part, double x, double z, ServerPlayer holder) {
         this.part = part;
         this.holder = holder;
         this.points.add(new double[]{x, z});
      }

      /** It is as long as it will be. */
      boolean done() {
         return this.holder == null;
      }

      double length() {
         return (this.points.size() - 1) * STEP;
      }
   }

   private static final class Ball {
      FloorProp prop;
      double x, z;
      int back;
   }

   private final GateStage stage;
   final List<Stone> stones = new ArrayList<>();
   private final Ball[] balls = new Ball[6];
   private final List<FloorProp> way = new ArrayList<>();
   private final List<Long> shown = new ArrayList<>();
   /** What is laid now; one at a time. */
   Trail trail;
   /** His run through a clearing, before he has risen. */
   GateA6Round round;
   /** Somebody has had the ball in the heart: the Bull counts from here until he drops the next. */
   int used;

   private GateA6Thread(GateStage stage) {
      this.stage = stage;
   }

   static GateA6Thread of(GateStage stage) {
      return ALL.computeIfAbsent(stage, GateA6Thread::new);
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   void begin() {
      GateA6Maze maze = GateA6Hedges.of(this.stage).maze;
      for (double[] s : GateA6Place.STONES) {
         this.stones.add(new Stone(s[0], s[1]));
      }
      for (int part = 1; part <= 4; part++) {
         for (double[] s : GateA6Place.PAIR) {
            double[] at = GateA6Place.out(maze, part, s[0], s[1]);
            this.stones.add(new Stone(Math.round(at[0]), Math.round(at[1])));
         }
      }
      int n = 0;
      for (Stone s : this.stones) {
         s.prop = this.stage.prop("stone", s.x, 0, s.z, n++ * 73 % 360, 0);
         this.stand(s, true);
      }
      if (this.stage.clear != GateRoll.Clear.HOLD) {
         for (int part = 1; part <= 4; part++) {
            double[] at = GateA6Place.out(maze, part, 0, 0);
            this.put(part, at[0], at[1]);
         }
      }
   }

   private void stand(Stone stone, boolean stands) {
      for (int y = 0; y < 5; y++) {
         BlockPos at = this.stage.middle.offset((int)Math.round(stone.x), y, (int)Math.round(stone.z));
         this.stage.level.setBlock(at, stands ? Blocks.ANDESITE.defaultBlockState() : Blocks.AIR.defaultBlockState(), GateA6Hedges.FLAGS);
      }
   }

   // ---------------------------------------------------------------- the ball

   /** Puts the ball down here, unless it lies there already. */
   void put(int part, double x, double z) {
      if (this.balls[part] != null && this.balls[part].prop != null) {
         return;
      }
      Ball ball = new Ball();
      ball.x = x;
      ball.z = z;
      ball.prop = this.stage.prop("ball", x, 0, z, 0, 0, 1.3F, 1.3F, (prop, hunter) -> this.take(part, hunter));
      this.balls[part] = ball;
      this.stage.sound(SoundEvents.WOOL_PLACE, x, .5, z, 1.2F, .7F);
   }

   boolean lies(int part) {
      return this.balls[part] != null && this.balls[part].prop != null;
   }

   private void take(int part, ServerPlayer hunter) {
      Ball ball = this.balls[part];
      if (ball == null || ball.prop == null || this.trail != null || this.round != null || this.stage.won) {
         return;
      }
      ball.prop.discard();
      ball.prop = null;
      ball.back = 0;
      this.used = this.stage.age;
      this.trail = new Trail(part, ball.x, ball.z, hunter);
      this.stage.sound(SoundEvents.NOTE_BLOCK_HARP.value(), ball.x, 1, ball.z, 2, .5F);
      this.stage.sound(SoundEvents.WOOL_BREAK, ball.x, 1, ball.z, 1.4F, .8F);
      hunter.displayClientMessage(net.minecraft.network.chat.Component.translatable("gatea6.thread"), true);
   }

   // ---------------------------------------------------------------- laying it

   private void lay(Trail trail) {
      trail.age++;
      ServerPlayer hunter = trail.holder;
      if (hunter == null) {
         return;
      }
      if (!hunter.isAlive() || hunter.isSpectator() || hunter.isRemoved() || trail.age > HOLDS || trail.points.size() > STEPS || Math.abs(this.stage.y(hunter.getY())) > 6) {
         trail.holder = null;
         return;
      }
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
      GateA6Hedges hedges = GateA6Hedges.of(this.stage);
      for (int k = 0; k < 3 && trail.points.size() <= STEPS; k++) {
         double[] last = trail.points.get(trail.points.size() - 1);
         double dx = x - last[0], dz = z - last[1];
         if (Math.hypot(dx, dz) < STEP + .2) {
            break;
         }
         int d = Math.floorMod((int)Math.round(Math.atan2(dz, dx) / (Math.PI * 2) * WAYS), WAYS);
         double a = d * Math.PI * 2 / WAYS;
         double[] at = {last[0] + Math.cos(a) * STEP, last[1] + Math.sin(a) * STEP};
         if (hedges.solid(at[0], at[1])) {
            // it does not go through a hedge
            trail.holder = null;
            return;
         }
         trail.points.add(at);
         this.piece(trail, d + 1);
         if (trail.points.size() % 3 == 0) {
            this.stage.sound(SoundEvents.WOOL_STEP, at[0], 0, at[1], .8F, 1.2F);
         }
      }
      if (this.stage.age % 2 == 0) {
         this.stage.level.sendParticles(new DustParticleOptions(RED.toVector3f(), 1.3F), hunter.getX(), hunter.getY() + .9, hunter.getZ(), 3, .15, .2, .15, 0);
      }
   }

   private void piece(Trail trail, int direction) {
      int step = trail.points.size() - 2, k = step % PIECE;
      if (k == 0) {
         double[] from = trail.points.get(step);
         trail.numbers.add(direction);
         trail.pieces.add(this.stage.prop("strand", from[0], 0, from[1], 0, direction | (trail.lit ? LIT : 0)));
      } else {
         int last = trail.pieces.size() - 1, number = trail.numbers.get(last) | direction << 5 * k;
         trail.numbers.set(last, number);
         trail.pieces.get(last).state(number | (trail.lit ? LIT : 0));
      }
   }

   /** The whole of it lights up: he has found it. */
   void light() {
      Trail trail = this.trail;
      if (trail == null || trail.lit) {
         return;
      }
      trail.lit = true;
      for (int i = 0; i < trail.pieces.size(); i++) {
         trail.pieces.get(i).state(trail.numbers.get(i) | LIT);
      }
      double[] at = trail.points.get(0);
      this.stage.sound(SoundEvents.NOTE_BLOCK_HARP.value(), at[0], 1, at[1], 3, .6F);
      this.stage.sound(SoundEvents.NOTE_BLOCK_BASS.value(), at[0], 1, at[1], 3, .5F);
   }

   /** He has run it to its end, or been stopped on it. */
   void clear() {
      if (this.trail != null) {
         this.trail.pieces.forEach(FloorProp::discard);
         if (this.trail.part < 5 && this.balls[this.trail.part] != null) {
            this.balls[this.trail.part].back = this.stage.age + AGAIN;
         }
         this.trail = null;
      }
   }

   /** Two yellow lines beside the thread: so wide is he. */
   void edges() {
      if (this.trail == null) {
         return;
      }
      List<double[]> p = this.trail.points;
      for (int i = 0; i + 1 < p.size(); i++) {
         double[] a = p.get(i), b = p.get(i + 1);
         double nx = -(b[1] - a[1]) / STEP * 1.7, nz = (b[0] - a[0]) / STEP * 1.7;
         for (int side = -1; side <= 1; side += 2) {
            GateA6Creature.line(this.stage.level, this.stage.world(a[0] + nx * side, .15, a[1] + nz * side), this.stage.world(b[0] + nx * side, .15, b[1] + nz * side), GateA6Creature.YELLOW, 1.3F, .8);
         }
      }
   }

   // ---------------------------------------------------------------- stones

   /** The stone that stands this near, or null. */
   Stone stone(double x, double z, double near) {
      for (Stone s : this.stones) {
         if (s.until == 0 && Math.hypot(s.x - x, s.z - z) < near) {
            return s;
         }
      }
      return null;
   }

   void breaks(Stone stone) {
      stone.until = this.stage.age + BROKEN;
      stone.prop.state(1);
      this.stand(stone, false);
      Vec3 at = this.stage.world(stone.x, 2.4, stone.z);
      this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.ANDESITE.defaultBlockState()), at.x, at.y, at.z, 120, .7, 1.4, .7, .3);
      this.stage.sound(SoundEvents.STONE_BREAK, stone.x, 1, stone.z, 3, .5F);
      this.stage.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, stone.x, 1, stone.z, 2, .6F);
   }

   // ---------------------------------------------------------------- the way

   /** Lays the way anew: from the terrace through these clearings to the heart. Pieces that stay as they are are left alone. */
   void show(List<Integer> cells) {
      List<Long> want = new ArrayList<>();
      for (int from = 0; from + 1 < cells.size(); from += CELLS) {
         int number = 0, n = 0;
         for (int k = from; k + 1 < cells.size() && n < CELLS; k++, n++) {
            int step = cells.get(k + 1) - cells.get(k);
            int way = step == 1 ? 0 : step == GateA6Maze.WIDE ? 1 : step == -1 ? 2 : 3;
            number |= way << 2 * n;
         }
         want.add((long)cells.get(from) << 32 | number | (long)n << 24);
      }
      for (int i = 0; i < Math.max(want.size(), this.shown.size()); i++) {
         boolean same = i < want.size() && i < this.shown.size() && want.get(i).equals(this.shown.get(i));
         if (same) {
            continue;
         }
         if (i < this.way.size()) {
            this.way.get(i).discard();
         }
         if (i < want.size()) {
            int cell = (int)(want.get(i) >> 32), number = (int)(want.get(i) & 0xFFFFFFFFL);
            FloorProp prop = this.stage.prop("way", GateA6Maze.x(cell), 0, GateA6Maze.z(cell), 0, number);
            if (i < this.way.size()) {
               this.way.set(i, prop);
            } else {
               this.way.add(prop);
            }
         }
      }
      while (this.way.size() > want.size()) {
         this.way.remove(this.way.size() - 1);
      }
      this.shown.clear();
      this.shown.addAll(want);
   }

   // ---------------------------------------------------------------- every tick

   void tick() {
      GateStage stage = this.stage;
      for (Stone s : this.stones) {
         if (s.until > 0 && stage.age > s.until) {
            Vec3 at = stage.world(s.x, 1, s.z);
            // not on anybody
            if (stage.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(at, at).inflate(1.2, 2, 1.2)).isEmpty()) {
               s.until = 0;
               s.prop.state(0);
               this.stand(s, true);
               stage.sound(SoundEvents.STONE_PLACE, s.x, 1, s.z, 1.6F, .5F);
            }
         }
      }
      for (int part = 1; part <= 5; part++) {
         Ball ball = this.balls[part];
         if (ball == null) {
            continue;
         }
         if (ball.prop == null) {
            if (ball.back > 0 && stage.age > ball.back && part < 5 && this.wanted(part)) {
               this.put(part, ball.x, ball.z);
            }
         } else if (this.trail == null && this.round == null) {
            for (ServerPlayer hunter : stage.hunters()) {
               if (Math.hypot(stage.x(hunter.getX()) - ball.x, stage.z(hunter.getZ()) - ball.z) < 1.25 && Math.abs(stage.y(hunter.getY())) < 1.8) {
                  this.take(part, hunter);
                  break;
               }
            }
         }
      }
      Trail trail = this.trail;
      if (trail != null) {
         this.lay(trail);
         Mobs: {
            if (trail.done() && trail.length() < 8) {
               // not worth following: it can be tried again at once
               this.clear();
               if (trail.part < 5 && this.balls[trail.part] != null) {
                  this.balls[trail.part].back = stage.age + 60;
               }
               break Mobs;
            }
            if (this.round == null && !this.hisOwn() && (trail.done() || trail.length() >= 36)) {
               GateA6.comes(stage, this);
            }
         }
      }
      if (this.round != null && this.round.isRemoved()) {
         this.round = null;
         this.clear();
      }
   }

   /** The Lord himself is about, and follows it himself. */
   private boolean hisOwn() {
      return this.stage.lord() instanceof GateA6Bull bull && bull.isAlive();
   }

   private boolean wanted(int part) {
      if (part == GateA6Maze.SIDE) {
         return !this.stage.down(7) || this.stage.lord() != null && this.stage.clear == GateRoll.Clear.HUNT;
      }
      return !this.stage.down(part * 2 - 1) || !this.stage.down(part * 2) || this.stage.clear == GateRoll.Clear.HUNT;
   }

   /** Everything goes slack. */
   void end() {
      this.clear();
      for (Ball ball : this.balls) {
         if (ball != null && ball.prop != null) {
            ball.prop.discard();
            ball.prop = null;
         }
      }
      this.way.forEach(FloorProp::discard);
      this.way.clear();
      this.shown.clear();
   }
}
