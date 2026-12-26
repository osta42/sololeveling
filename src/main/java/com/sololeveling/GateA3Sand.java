package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What the place itself does in one fight in gate a3: the tick, the glass going over, the crossing of the hunters from
 * one bulb to the other, and every block that changes. No tick ever changes more than {@link #RATE} blocks.
 */
public final class GateA3Sand {
   /** The states of the glass, as the hall's prop and the gate's mood carry them. From {@link #RINGS} on: the bare dial, with so many rings of sand left above. */
   public static final int UPRIGHT = 0, OVER_GOES = 1, OVER = 2, BACK_GOES = 3, BARE = 4, ENDS = 5, SPIN = 6, ENDS_LOW = 15, RINGS = 100;
   /** The hall's state also carries which of twenty game ticks is the tick, so that every client keeps the same time: {@link #of(int)} and {@link #beat(int)} take it apart. */
   private static final int PHASE = 1000;
   /** The turning, tick by tick. */
   public static final int LIFTS = 40, CROSSES = 72, LANDS = 112, TURNS = 160;
   static final int BRONZE = 0xFF7A1E, SAND = 0xFFF0C0, DARK = 0x6A4A20;
   private static final int RATE = 150, SCAN = 8000;
   private static final int SET = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
   private static final Map<GateStage, GateA3Sand> ALL = new WeakHashMap<>();

   private record Change(int x, int y, int z, BlockState to) {
   }

   /** One of the numerals with sand heaped on it: its hour, 0 for XII. */
   record Heap(int hour, int born) {
   }

   private final ArrayDeque<Change> queue = new ArrayDeque<>();
   FloorProp hall;
   private FloorProp cover, mask, noon;
   private final FloorProp[] chutes = new FloorProp[2];
   int state;
   /** Nothing ticks, nothing sounds. */
   boolean silent;
   /** Goes up with every turning: what was planned before it does not happen after it. */
   int era;
   /** How wide the crater is, an index of {@link GateA3Glass#EDGES}, and when it grows next. */
   int edge;
   private int warned = -1;
   final List<Heap> heaps = new ArrayList<>();
   private final List<int[]> hanging = new ArrayList<>(List.of(GateA3Glass.HANGING));
   private int nextFall = 200, nextSlip = 360;
   /** The lower bulb is being swept, then the upper: the layer and the place in it that is looked at next. */
   private int sweepY = Integer.MIN_VALUE, sweepAt, clearY = Integer.MIN_VALUE, clearAt, mendAt;
   private boolean swept;
   private int phase;
   private int landed;
   /** The Minute that is coming in, and when the next one may. */
   private GateA3Creatures.Minute pricker;
   private int nextPrick;
   /** Where the last Minute fell, for the Unwinder. */
   Vec3 fallen;
   int fallenAt;

   /** The state of the glass in what the hall's prop says. */
   public static int of(int hall) {
      return hall % PHASE;
   }

   /** The tick of the game, modulo 20, on which bronze moves. */
   public static int beat(int hall) {
      return hall / PHASE;
   }

   static GateA3Sand of(GateStage stage) {
      return ALL.computeIfAbsent(stage, s -> new GateA3Sand());
   }

   // ---------------------------------------------------------------- begin

   void begin(GateStage stage) {
      ALL.values().removeIf(old -> old != this && old.hall != null && old.hall.isRemoved());
      this.phase = (int)Math.floorMod(stage.level.getGameTime() - stage.age, 20L) * PHASE;
      this.hall = stage.prop("hall", 0, 0, 0, 0, UPRIGHT + this.phase);
      stage.mood(UPRIGHT);
      for (int i = 0; i < 2; i++) {
         this.chutes[i] = stage.prop("chute", i == 0 ? -17 : 17, 3, -54, 0, 0);
      }
      if (stage.clear == GateRoll.Clear.PURGE) {
         this.bury(stage);
      }
      if (stage.twist == GateRoll.Twist.TIME_LIMIT) {
         this.noon = stage.prop("noon", 0, 1.1, 54, 0, 0);
      }
   }

   /** The desert runs in over Noon Court, from its wall inward, the studs last. */
   private void bury(GateStage stage) {
      List<int[]> cells = new ArrayList<>();
      for (int x = -22; x <= 22; x++) {
         for (int z = 18; z <= 62; z++) {
            if (GateA3Glass.court(x, z) && !GateA3Glass.steps(x, z) && GateA3Glass.wall(x, z) == 0) {
               cells.add(new int[]{x, z});
            }
         }
      }
      cells.sort((a, b) -> Double.compare(Math.hypot(b[0], b[1] - 40.0), Math.hypot(a[0], a[1] - 40.0)));
      for (int[] at : cells) {
         for (int y = 0; y <= 2; y++) {
            this.queue.add(new Change(at[0], y, at[1], GateA3Glass.sand.get().defaultBlockState()));
         }
      }
      stage.sound(SoundEvents.SAND_BREAK, 0, 1, 40, 4.0F, 0.5F);
   }

   /** The way is won: the court drains, in a spiral, and what lay under it looks up. */
   void open(GateStage stage) {
      if (this.state != UPRIGHT) {
         return;
      }
      List<int[]> cells = new ArrayList<>();
      for (int y = 2; y >= 0; y--) {
         for (int x = -22; x <= 22; x++) {
            for (int z = 18; z <= 62; z++) {
               if (GateA3Glass.court(x, z) && !GateA3Glass.steps(x, z) && GateA3Glass.wall(x, z) == 0) {
                  cells.add(new int[]{x, y, z});
               }
            }
         }
      }
      cells.sort((a, b) -> a[1] != b[1] ? b[1] - a[1] : Double.compare(spiral(a), spiral(b)));
      for (int[] at : cells) {
         this.queue.add(new Change(at[0], at[1], at[2], Blocks.AIR.defaultBlockState()));
      }
      this.mask = stage.prop("mask", 0, 0, 40, 0, 0);
      this.cover = stage.prop("cover", 0, 0, 40, 0, 0);
      int now = this.era;
      stage.after(34, () -> {
         if (now == this.era && this.cover != null) {
            this.cover.state(1);
            this.cover.passing(60);
         }
      });
      stage.sound(SoundEvents.SAND_FALL, 0, 1, 40, 6.0F, 0.5F);
      stage.sound(SoundEvents.CHAIN_PLACE, 0, 2, 40, 4.0F, 0.5F);
   }

   private static double spiral(int[] at) {
      double d = Math.hypot(at[0], at[2] - 40.0), a = (Math.atan2(at[2] - 40.0, at[0]) / (Math.PI * 2) + 1) % 1;
      return d + a * 6;
   }

   /** The mask is taken up from the floor. */
   void unmask() {
      if (this.mask != null) {
         this.mask.state(1);
         this.mask.passing(30);
         this.mask = null;
      }
   }

   // ---------------------------------------------------------------- every tick

   /** True on the one tick in a second that belongs to bronze. */
   static boolean beat(FloorStage stage) {
      return stage.age % 20 == 0;
   }

   /** Whether a blow so many ticks from now falls on the tick. */
   static boolean onBeat(FloorStage stage, int from) {
      return (stage.age + from) % 20 == 0;
   }

   /** So many ticks, or a few more, so that sand never lands within four ticks of a tick. */
   static int offBeat(FloorStage stage, int ticks) {
      int at = (stage.age + ticks) % 20;
      return at <= 4 ? ticks + 5 - at + 1 : at >= 16 ? ticks + 26 - at : ticks;
   }

   void tick(GateStage stage) {
      this.sweep(stage, this.run(stage));
      if (this.silent || this.hall == null) {
         return;
      }
      if (beat(stage) && !(stage.won && this.state != UPRIGHT)) {
         this.tock(stage);
      }
      if (stage.age % 7 == 0 && !stage.won) {
         double y = this.state == OVER ? 120 : this.state >= BARE ? 1 : 23;
         stage.sound(SoundEvents.SAND_FALL, 0, y, 0, 2.4F, 0.6F);
      }
      if (stage.won) {
         return;
      }
      this.stray(stage);
      if (this.state == UPRIGHT) {
         this.slides(stage);
         this.gears(stage);
      }
      if (this.noon != null && stage.age % 10 == 0 && stage.timeLeft() >= 0) {
         // the shadow of the neck goes once round the ring way and comes to the Sill as the time runs out
         double a = Math.PI * 2 * Math.min(1.0, stage.timeLeft() / (20.0 * 60.0 * 19.0));
         double x = -Math.sin(a) * 54, z = Math.cos(a) * 54;
         Vec3 at = stage.world(x, this.state == OVER || this.state == OVER_GOES ? -8 : 1.1, z);
         this.noon.setPos(at.x, at.y, at.z);
      }
   }

   /** One second. */
   void tock(GateStage stage) {
      double[] at = this.state == OVER ? new double[]{34, 172, 2} : this.state >= BARE && this.state != ENDS_LOW ? new double[]{60, 14, 2} : new double[]{34, 12, 2};
      stage.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, at[0], at[1], at[2], 2.6F, 0.7F);
      for (ServerPlayer hunter : stage.watchers()) {
         hunter.playNotifySound(SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.AMBIENT, 0.25F, 0.5F);
      }
      // from the first turn on one low note lies under it, a half tone higher when he can keep nothing any more
      if (this.state >= OVER && !stage.won && stage.age % 80 == 0) {
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.playNotifySound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), SoundSource.AMBIENT, 0.35F, this.state >= BARE ? 0.53F : 0.5F);
         }
      }
   }

   /** Changes what is planned; gives how many blocks more may be changed in this tick. */
   private int run(GateStage stage) {
      int left = RATE;
      while (left > 0 && !this.queue.isEmpty()) {
         Change c = this.queue.poll();
         if (this.change(stage, c.x, c.y, c.z, c.to)) {
            left--;
         }
      }
      return left;
   }

   /** Sets a block if it is not so already. */
   private boolean change(GateStage stage, int x, int y, int z, BlockState to) {
      BlockPos pos = stage.middle.offset(x, y, z);
      BlockState is = stage.level.getBlockState(pos);
      if (is == to || to.isAir() && (is.isAir() || is.is(Blocks.LIGHT))) {
         return false;
      }
      stage.level.setBlock(pos, to, SET);
      return true;
   }

   /** Everything over the Great Dial goes while nobody is there to see it: whole layers, from the top down. */
   private void sweep(GateStage stage, int left) {
      int look = SCAN;
      while (this.sweepY != Integer.MIN_VALUE && left > 0 && look > 0) {
         int x = this.sweepAt % 89 - 44, z = this.sweepAt / 89 - 44, y = this.sweepY;
         look--;
         if (Math.hypot(x, z) <= GateA3Glass.DIAL) {
            BlockState to = y >= 0 ? Blocks.AIR.defaultBlockState() : y == -1 ? GateA3Glass.dial(x, z).defaultBlockState() : Blocks.SMOOTH_SANDSTONE.defaultBlockState();
            if ((y != -2 || GateA3Glass.hatch(x, z)) && !(y == -1 && Math.hypot(x, z) > GateA3Glass.DIAL) && this.change(stage, x, y, z, to)) {
               left--;
            }
         }
         if (++this.sweepAt >= 89 * 89) {
            this.sweepAt = 0;
            if (--this.sweepY < -2) {
               this.sweepY = Integer.MIN_VALUE;
               this.swept = true;
               this.lean();
            }
         }
      }
      while (this.clearY != Integer.MIN_VALUE && left > 0 && look > 0) {
         int x = this.clearAt % 123 - 61, z = this.clearAt / 123 - 61;
         look--;
         if (Math.hypot(x, z) <= 61 && !stage.level.getBlockState(stage.middle.offset(x, this.clearY, z)).is(Blocks.BARRIER) && this.change(stage, x, this.clearY, z, Blocks.AIR.defaultBlockState())) {
            left--;
         }
         if (++this.clearAt >= 123 * 123) {
            this.clearAt = 0;
            this.clearY = --this.clearY == 150 ? 134 : this.clearY < 97 ? Integer.MIN_VALUE : this.clearY;
         }
      }
      if (this.swept && this.state >= BARE && !stage.won && this.sweepY == Integer.MIN_VALUE) {
         this.mend(stage, Math.min(40, left));
      }
   }

   /** The clock has slid off with the hill: where it leans on the glass now nobody walks through it. */
   private void lean() {
      for (int z = -14; z <= 18; z++) {
         for (int y = 0; y <= 29; y++) {
            if (Math.hypot(z - 2, y + .5 - 14) <= 16.6) {
               for (int x = 0; x <= 2; x++) {
                  int at = 58 + x + (int)Math.round((y - 14) * .29);
                  if (Math.hypot(at, z) < 70) {
                     this.queue.add(new Change(at, y, z, Blocks.BARRIER.defaultBlockState()));
                  }
               }
            }
         }
      }
   }

   /** Holes in the Great Dial close again when nobody stands near them. */
   private void mend(GateStage stage, int left) {
      for (int i = 0; i < 400 && left > 0; i++) {
         this.mendAt = (this.mendAt + 1) % (89 * 89);
         int x = this.mendAt % 89 - 44, z = this.mendAt / 89 - 44;
         if (Math.hypot(x, z) <= GateA3Glass.DIAL && stage.level.getBlockState(stage.middle.offset(x, -1, z)).isAir() && !stage.near(x, z, 3.0)) {
            this.change(stage, x, -1, z, GateA3Glass.dial(x, z).defaultBlockState());
            left--;
         }
      }
   }

   boolean swept() {
      return this.swept && this.queue.size() < 200;
   }

   boolean settled() {
      return this.queue.isEmpty();
   }

   /** Only one Minute at a time comes in; the next on the next tick but one. */
   boolean pricker(GateA3Creatures.Minute one, int now) {
      if (this.pricker == one) {
         return true;
      }
      if (now < this.nextPrick || this.pricker != null && this.pricker.isAlive() && !this.pricker.asleep()) {
         return false;
      }
      this.pricker = one;
      return true;
   }

   void pricked(GateA3Creatures.Minute one, int now) {
      if (this.pricker == one) {
         this.pricker = null;
         this.nextPrick = now + 40;
      }
   }

   // ---------------------------------------------------------------- the lower bulb, on the way

   private void slides(GateStage stage) {
      int beat = stage.age % 240;
      for (int i = 0; i < 2; i++) {
         boolean runs = stage.arrangement == 1 ? beat < 120 : (beat < 120) == (i == 0);
         FloorProp chute = this.chutes[i];
         int start = stage.arrangement == 1 || i == 0 ? 0 : 120;
         if ((beat + 30) % 240 == start && stage.near(chute.getX() - stage.middle.getX() - .5, -54, 40)) {
            stage.sound(SoundEvents.SAND_FALL, i == 0 ? -17 : 17, 6, -60, 2.0F, 1.4F);
         }
         if (runs != (chute.state() == 1)) {
            chute.state(runs ? 1 : 0);
         }
         if (runs && stage.age % 9 == 0) {
            stage.sound(SoundEvents.SAND_STEP, i == 0 ? -17 : 17, 2, -52, 1.0F, 0.6F);
         }
      }
   }

   /** Whoever stands on one of the Movement's gears is carried round with it, a tooth or two each second. */
   static final double[][] GEARS = {{-6.4, -4.8, 6.4, 1}, {7.4, -1, 5.6, -1}, {-.6, 9.2, 4.8, -1}};

   private void gears(GateStage stage) {
      if (!beat(stage)) {
         return;
      }
      for (ServerPlayer hunter : stage.hunters()) {
         double x = stage.x(hunter.getX()), y = stage.y(hunter.getY()), z = stage.z(hunter.getZ());
         if (y > -13 || y < -14.6 || !hunter.onGround()) {
            continue;
         }
         for (double[] gear : GEARS) {
            double dx = x - gear[0], dz = z - gear[1];
            if (Math.hypot(dx, dz) < gear[2]) {
               Vec3 own = hunter.getKnownMovement();
               hunter.setDeltaMovement(own.x * .5 + -dz * gear[3] * .11, hunter.getDeltaMovement().y, own.z * .5 + dx * gear[3] * .11);
               hunter.hurtMarked = true;
               break;
            }
         }
      }
      if (stage.arrangement == 0 && stage.near(0, 0, 34)) {
         stage.sound(SoundEvents.COPPER_STEP, 0, -13, 0, 1.4F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- the glass goes over

   void state(GateStage stage, int state) {
      this.state = state;
      this.hall.state(state + this.phase);
      stage.mood(state);
   }

   /** A stream of sand from above: to there, for so long. */
   FloorProp fall(GateStage stage, double x, double y, double z, int ticks) {
      FloorProp fall = stage.prop("fall", x, y, z, 0, 0);
      fall.passing(ticks);
      stage.sound(SoundEvents.SAND_FALL, x, y + 1, z, 2.0F, 0.8F);
      return fall;
   }

   /** One tick of the turning, from 1. {@code up}: into the upper bulb; else back. */
   void turn(GateStage stage, GateA3Meridian lord, int t, boolean up) {
      ServerLevel level = stage.level;
      if (t == 1) {
         this.era++;
         this.silent = true;
         this.unmask();
         if (this.cover != null) {
            this.cover.discard();
            this.cover = null;
         }
         this.state(stage, up ? OVER_GOES : BACK_GOES);
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(null, SoundSource.HOSTILE));
         }
         if (lord != null) {
            Holds.drop(lord);
         }
         for (int group = 0; group <= 7; group++) {
            stage.group(group).forEach(mob -> {
               if (mob instanceof GateA3Creature one) {
                  if (up && one.group() == 7 && stage.arrangement == 1) {
                     // the crown of the hill goes, and whoever stood on it
                     one.discard();
                  } else {
                     one.sink();
                  }
               }
            });
         }
         for (int wave = 1; wave <= 8; wave++) {
            stage.group(100 + wave).forEach(mob -> {
               if (mob instanceof GateA3Creature one) {
                  one.sink();
               }
            });
         }
         for (net.minecraft.world.entity.Mob mob : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, AABB.ofSize(stage.world(0, 10, 0), 160, 80, 160),
            m -> !(m instanceof FloorMob) && m.getPersistentData().getBoolean(GateA3.GUEST))) {
            level.sendParticles(dust(), mob.getX(), mob.getY() + 1, mob.getZ(), 60, .8, 1.2, .8, 0);
            mob.discard();
         }
         if (up && stage.red) {
            this.crater(1);
         }
      }
      if (t == 12) {
         stage.watchers().forEach(p -> p.playNotifySound(SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 0.9F, 0.5F));
      }
      if (t == 30) {
         stage.watchers().forEach(p -> {
            p.playNotifySound(SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 0.8F, 0.5F);
            p.playNotifySound(SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 0.12F, 0.5F);
         });
      }
      if (t >= LIFTS && t < CROSSES) {
         for (ServerPlayer hunter : stage.watchers()) {
            if (hunter.isSpectator()) {
               continue;
            }
            Vec3 v = hunter.getKnownMovement();
            hunter.setDeltaMovement(v.x * .5, .17, v.z * .5);
            hunter.fallDistance = 0;
            hunter.hurtMarked = true;
            if (t % 3 == 0) {
               level.sendParticles(dust(), hunter.getX(), hunter.getY() + .4, hunter.getZ(), 14, 1.4, .3, 1.4, 0);
               level.sendParticles(ParticleTypes.END_ROD, hunter.getX(), hunter.getY(), hunter.getZ(), 2, 1.6, .2, 1.6, .04);
            }
         }
      }
      if (t == CROSSES) {
         this.cross(stage, lord, up);
      }
      if (t > CROSSES && t < LANDS) {
         for (ServerPlayer hunter : stage.watchers()) {
            hunter.fallDistance = 0;
            if (!hunter.isSpectator() && !hunter.onGround()) {
               hunter.setDeltaMovement(0, -.2, 0);
               hunter.hurtMarked = true;
            }
         }
      }
      if (t == LANDS) {
         this.silent = false;
         this.state(stage, up ? OVER : BARE);
         stage.watchers().forEach(p -> {
            p.fallDistance = 0;
            p.playNotifySound(SoundEvents.MACE_SMASH_GROUND_HEAVY, SoundSource.HOSTILE, 0.9F, 0.6F);
         });
         this.landed = stage.age;
         this.nextFall = stage.age + 160;
         if (!up) {
            this.clearY = 187;
            this.clearAt = 0;
         }
      }
   }

   static BlockParticleOption dust() {
      return new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.SAND.defaultBlockState());
   }

   /** Everyone goes from one bulb to the other in one tick, each on their own bearing. x and z hardly change, so nothing has to be loaded. */
   private void cross(GateStage stage, GateA3Meridian lord, boolean up) {
      List<double[]> taken = new ArrayList<>();
      int number = 0;
      for (ServerPlayer hunter : List.copyOf(stage.watchers())) {
         double x = stage.x(hunter.getX()), z = stage.z(hunter.getZ()), r = Math.hypot(x, z), a = r < 1 ? number * 1.7 : Math.atan2(z, x);
         r = up ? Math.clamp(r, 24, 42) : Math.clamp(r, 14, 38);
         double[] at = place(stage, a, r, up, taken);
         taken.add(at);
         List<LivingEntity> own = stage.level.getEntitiesOfClass(LivingEntity.class, hunter.getBoundingBox().inflate(24.0), e -> e instanceof OwnableEntity one && one.getOwner() == hunter);
         hunter.stopRiding();
         hunter.stopFallFlying();
         carry(stage, hunter, at[0], at[1] + (hunter.isSpectator() ? 3 : 8), at[2]);
         if (!hunter.isSpectator()) {
            hunter.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 80, 0, false, false));
         }
         for (LivingEntity mine : own) {
            Vec3 to = stage.world(at[0], at[1] + .1, at[2]);
            mine.stopRiding();
            mine.teleportTo(to.x, to.y, to.z);
            mine.fallDistance = 0;
         }
         number++;
      }
      if (lord != null) {
         // on the far side from them all
         double mx = 0, mz = 0;
         for (double[] at : taken) {
            mx += at[0];
            mz += at[2];
         }
         double a = Math.atan2(mz, mx) + Math.PI, r = up ? 32 : 0;
         double[] at = up ? place(stage, a, r, true, List.of()) : new double[]{0, 0, 0};
         stage.move(lord, at[0], at[1], at[2]);
         lord.setDeltaMovement(Vec3.ZERO);
      }
      if (up) {
         this.sweepY = 40;
         this.sweepAt = 0;
      }
   }

   private static void carry(GateStage stage, ServerPlayer hunter, double x, double y, double z) {
      Vec3 to = stage.world(x, y, z);
      hunter.setDeltaMovement(Vec3.ZERO);
      hunter.teleportTo(stage.level, to.x, to.y, to.z, hunter.getYRot(), hunter.getXRot());
      hunter.setDeltaMovement(Vec3.ZERO);
      hunter.fallDistance = 0;
   }

   /** Where one can be set down on this bearing, or the next free one round the ring. */
   private static double[] place(GateStage stage, double a, double r, boolean up, List<double[]> taken) {
      double[] first = null;
      for (int k = 0; k < 36; k++) {
         double b = a + Math.toRadians(10) * ((k + 1) / 2) * (k % 2 == 0 ? 1 : -1), x = Math.cos(b) * r, z = Math.sin(b) * r;
         int bx = (int)Math.round(x), bz = (int)Math.round(z);
         double y = up ? GateA3Glass.bowl(bx, bz, GateA3Glass.EDGES[stage.red ? 1 : 0]) : 0;
         double[] at = {bx, y, bz};
         if (first == null) {
            first = at;
         }
         BlockPos pos = stage.middle.offset(bx, (int)Math.ceil(y), bz);
         boolean free = stage.level.getBlockState(pos).getCollisionShape(stage.level, pos).isEmpty() && stage.level.getBlockState(pos.above()).getCollisionShape(stage.level, pos.above()).isEmpty();
         if (free && taken.stream().allMatch(t -> Math.hypot(t[0] - bx, t[2] - bz) >= 2)) {
            return at;
         }
      }
      BlockPos pos = stage.middle.offset((int)first[0], (int)Math.ceil(first[1]), (int)first[2]);
      stage.level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
      stage.level.setBlock(pos.above(), Blocks.AIR.defaultBlockState(), 3);
      return first;
   }

   /** Whoever is in the wrong bulb (back after a crash, up a tower of their own) is brought to the others, free of cost. */
   private void stray(GateStage stage) {
      if (this.state < BARE || !(stage.age % 20 == 7)) {
         return;
      }
      for (ServerPlayer hunter : stage.watchers()) {
         if (stage.y(hunter.getY()) > 60 && !hunter.isSpectator()) {
            double a = Math.atan2(stage.z(hunter.getZ()), stage.x(hunter.getX()));
            double[] at = place(stage, a, 24, false, List.of());
            hunter.stopRiding();
            carry(stage, hunter, at[0], at[1] + .2, at[2]);
            stage.level.sendParticles(dust(), hunter.getX(), hunter.getY() + 1, hunter.getZ(), 80, .8, 1.2, .8, 0);
            stage.sound(SoundEvents.SAND_BREAK, at[0], 1, at[2], 1.4F, 0.6F);
         }
      }
   }

   // ---------------------------------------------------------------- the Bowl

   /** The crater grows to this edge: from the middle outward, no column by more than three blocks. */
   private void crater(int to) {
      double before = GateA3Glass.EDGES[this.edge], after = GateA3Glass.EDGES[to];
      this.edge = to;
      BlockState whole = GateA3Glass.sand.get().defaultBlockState(), half = GateA3Glass.sandSlab.get().defaultBlockState(), air = Blocks.AIR.defaultBlockState();
      List<int[]> cells = new ArrayList<>();
      for (int x = -37; x <= 37; x++) {
         for (int z = -37; z <= 37; z++) {
            double r = Math.hypot(x, z);
            if (r >= GateA3Glass.NECK && r < after) {
               cells.add(new int[]{x, z});
            }
         }
      }
      cells.sort((a, b) -> Double.compare(Math.hypot(a[0], a[1]), Math.hypot(b[0], b[1])));
      for (int[] at : cells) {
         double was = GateA3Glass.bowl(at[0], at[1], before), is = GateA3Glass.bowl(at[0], at[1], after);
         int top = (int)Math.floor(is);
         // the new ground first, then what lay over it: nobody ever stands over nothing
         for (int y = top - 2; y < top; y++) {
            this.queue.add(new Change(at[0], y, at[1], whole));
         }
         for (int y = (int)Math.floor(was) + 1; y >= top; y--) {
            this.queue.add(new Change(at[0], y, at[1], y == top && is > top ? half : air));
         }
      }
   }

   /** Phase 2, every tick: {@code gone} is how much of it is over, 0 to 1. */
   void bowl(GateStage stage, GateA3Meridian lord, float gone) {
      int first = stage.red ? 1 : 0, want = Math.min(3, first + (int)(gone * 4));
      if (want > this.edge && this.settled() && stage.age - this.landed > 60) {
         int next = this.edge + 1;
         if (this.warned < 0) {
            this.warned = stage.age;
            stage.sound(SoundEvents.SAND_BREAK, 0, 118, 0, 5.0F, 0.5F);
         }
         int since = stage.age - this.warned;
         if (since % 4 == 0) {
            Vec3 at = stage.world(0, 120, 0);
            GateA3Creature.ring(stage.level, at.x, at.y + .2, at.z, GateA3Glass.EDGES[next], SAND, 70);
         }
         if (since >= 40) {
            this.warned = -1;
            this.crater(next);
            stage.sound(SoundEvents.SAND_FALL, 0, 116, 0, 6.0F, 0.5F);
         }
      }
      if (stage.age >= this.nextFall && lord.act() != GateLord.TURN) {
         this.nextFall = stage.age + 280;
         this.loosen(stage, lord);
      }
      if (stage.age % 12 == 0) {
         // single grains from the ceiling
         Vec3 at = stage.world(0, 172, 0);
         stage.level.sendParticles(dust(), at.x, at.y, at.z, 6, 20, 3, 20, 0);
      }
   }

   /** One of the pillars overhead lets go, over a hunter if one hangs there. */
   private void loosen(GateStage stage, GateA3Meridian lord) {
      int[] best = null;
      double near = 1e9;
      for (int[] at : this.hanging) {
         if (Math.hypot(at[0], at[1]) > 46) {
            continue;
         }
         for (ServerPlayer hunter : stage.hunters()) {
            double d = Math.hypot(stage.x(hunter.getX()) - at[0], stage.z(hunter.getZ()) - at[1]);
            if (d < near) {
               near = d;
               best = at;
            }
         }
      }
      if (best == null) {
         return;
      }
      int[] at = best;
      this.hanging.remove(at);
      double x = at[0] + .5, z = at[1] + .5;
      int ticks = offBeat(stage, 54), now = this.era;
      double y = GateA3Glass.bowl(at[0], at[1], GateA3Glass.EDGES[this.edge]);
      if (Double.isNaN(y)) {
         return;
      }
      FloorProp pillar = stage.prop("pillar", x, y, z, 0, ticks);
      pillar.passing(ticks + 2);
      stage.sound(SoundEvents.DEEPSLATE_BREAK, x, 150, z, 5.0F, 0.5F);
      stage.after(ticks - 24, () -> {
         for (int k = 1; k <= at[2]; k++) {
            for (int dx = -1; dx <= 2; dx++) {
               for (int dz = -1; dz <= 2; dz++) {
                  this.queue.add(new Change(at[0] + dx, GateA3Glass.CEILING - k, at[1] + dz, Blocks.AIR.defaultBlockState()));
               }
            }
         }
      });
      Vec3 to = stage.world(x, y, z);
      lord.warn(to.x, to.y, to.z, 3.0, ticks, 1.0F, () -> {
         stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.CUT_SANDSTONE.defaultBlockState()), to.x, to.y + 1, to.z, 120, 1.4, 1.2, 1.4, .1);
         stage.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, x, y, z, 2.0F, 0.7F);
         if (now == this.era && lord.isAlive() && Math.hypot(lord.getX() - to.x, lord.getZ() - to.z) < 3.4) {
            lord.struck();
         }
      });
   }

   // ---------------------------------------------------------------- the Great Dial

   static double hourX(int hour, double r) {
      return Math.sin(Math.PI * hour / 6) * r;
   }

   static double hourZ(int hour, double r) {
      return -Math.cos(Math.PI * hour / 6) * r;
   }

   /** The heap a place lies on, or null. */
   Heap heapAt(double x, double z, double reach) {
      for (Heap heap : this.heaps) {
         if (Math.hypot(hourX(heap.hour, 26) - x, hourZ(heap.hour, 26) - z) <= reach) {
            return heap;
         }
      }
      return null;
   }

   private void heap(int hour, boolean stands) {
      int hx = (int)Math.round(hourX(hour, 26)), hz = (int)Math.round(hourZ(hour, 26));
      BlockState whole = GateA3Glass.sand.get().defaultBlockState(), half = GateA3Glass.sandSlab.get().defaultBlockState(), air = Blocks.AIR.defaultBlockState();
      for (int y = 0; y <= 1; y++) {
         int layer = stands ? y : 1 - y;
         for (int dx = -4; dx <= 4; dx++) {
            for (int dz = -4; dz <= 4; dz++) {
               double d = Math.hypot(dx, dz), h = d <= 1.5 ? 2 : d <= 2.3 ? 1.5 : d <= 3.2 ? 1 : d <= 4.2 ? .5 : 0;
               if (h > 0) {
                  this.queue.add(new Change(hx + dx, layer, hz + dz, !stands || h <= layer ? air : h - layer >= 1 ? whole : half));
               }
            }
         }
      }
   }

   /** A heap is lost: split by a blow, or run off. */
   void split(GateStage stage, Heap heap) {
      if (this.heaps.remove(heap)) {
         this.heap(heap.hour, false);
         Vec3 at = stage.world(hourX(heap.hour, 26), 1, hourZ(heap.hour, 26));
         stage.level.sendParticles(dust(), at.x, at.y, at.z, 90, 2, .8, 2, 0);
         stage.sound(SoundEvents.SAND_BREAK, hourX(heap.hour, 26), 1, hourZ(heap.hour, 26), 2.0F, 0.6F);
      }
   }

   void splitAll(GateStage stage) {
      for (Heap heap : List.copyOf(this.heaps)) {
         this.split(stage, heap);
      }
   }

   /** A stream strikes a numeral and leaves a heap on it. */
   void strike(GateStage stage, GateA3Meridian lord) {
      if (this.heaps.size() >= 5) {
         this.split(stage, this.heaps.getFirst());
      }
      // the free numeral farthest from the heaps there are, and by preference one near a hunter
      int best = -1;
      double most = -1e9;
      for (int hour = 0; hour < 12; hour++) {
         double x = hourX(hour, 26), z = hourZ(hour, 26), score = stage.level.random.nextDouble() * 6;
         for (Heap heap : this.heaps) {
            score -= heap.hour == hour ? 1000 : Math.max(0, 30 - Math.hypot(hourX(heap.hour, 26) - x, hourZ(heap.hour, 26) - z));
         }
         score += stage.near(x, z, 8) ? 5 : 0;
         if (score > most) {
            most = score;
            best = hour;
         }
      }
      int hour = best, now = this.era, ticks = offBeat(stage, 30);
      double x = Math.round(hourX(hour, 26)), z = Math.round(hourZ(hour, 26));
      this.fall(stage, x, 0, z, ticks + 34);
      Vec3 at = stage.world(x, 0, z);
      lord.warn(at.x, at.y, at.z, 3.0, ticks, .9F, () -> {
         if (now == this.era && !stage.won) {
            this.heaps.add(new Heap(hour, stage.age));
            this.heap(hour, true);
         }
      });
   }

   /** The Last Hour wants two heaps: the next stream comes soon. */
   void hurry(GateStage stage) {
      this.nextFall = Math.min(this.nextFall, stage.age + 40);
   }

   /** Phase 3, every tick: falls, and how much sand is left above. */
   void dial(GateStage stage, GateA3Meridian lord, float left) {
      if (stage.age >= this.nextFall && lord.act() != GateLord.TURN && lord.act() != GateA3Meridian.LAST_HOUR && lord.act() != GateA3Meridian.THIRD) {
         this.nextFall = stage.age + 180;
         this.strike(stage, lord);
      }
      int rings = RINGS + Math.clamp((int)Math.ceil(left * 12), 0, 12);
      if (stage.age % 10 == 0 && of(this.hall.state()) != rings && this.state == BARE && stage.age - this.landed > 5) {
         this.hall.state(rings + this.phase);
      }
   }

   /** Phase 1, every tick: now and then the hill slips. */
   void hill(GateStage stage, GateA3Meridian lord) {
      if (stage.age < this.nextSlip || lord.act() == GateA3Meridian.STRIKE) {
         return;
      }
      this.nextSlip = stage.age + 500;
      // down the Steps, or over one of the court's shoulders: where the hunter it fights is nearest
      double[][] ways = {{0, 21, 0}, {-15, 25, -45}, {15, 25, 45}};
      ServerPlayer hunter = lord.quarry();
      if (hunter == null) {
         return;
      }
      double[] way = ways[0];
      for (double[] one : ways) {
         if (Math.hypot(stage.x(hunter.getX()) - one[0], stage.z(hunter.getZ()) - one[1]) < Math.hypot(stage.x(hunter.getX()) - way[0], stage.z(hunter.getZ()) - way[1]) - 2) {
            way = one;
         }
      }
      double[] from = way;
      int ticks = offBeat(stage, 30), now = this.era;
      double a = Math.toRadians(from[2]), dx = Math.sin(-a) * -1, dz = Math.cos(a);
      // yaw of the tongue: 0 runs south; it turns towards the court's middle
      dx = -Math.signum(from[0]) * Math.abs(Math.sin(a));
      float yaw = (float)Math.toDegrees(Math.atan2(-dx, dz));
      FloorProp slip = stage.prop("slip", from[0], 0, from[1], yaw, ticks);
      slip.passing(ticks + 70);
      stage.sound(SoundEvents.SAND_FALL, from[0], 4, from[1], 3.0F, 0.5F);
      double fx = dx, fz = dz;
      for (int k = 0; k < ticks; k += 5) {
         stage.after(k + 1, () -> {
            if (now == this.era) {
               lane(stage, from[0], .15, from[1], fx, fz, 14, 6, SAND);
            }
         });
      }
      stage.after(ticks, () -> {
         if (now != this.era || stage.won || !lord.isAlive()) {
            return;
         }
         stage.sound(SoundEvents.SAND_BREAK, from[0], 1, from[1], 2.4F, 0.5F);
         for (ServerPlayer one : stage.hunters()) {
            if (inLane(stage.x(one.getX()) - from[0], stage.z(one.getZ()) - from[1], fx, fz, 14, 6) && stage.y(one.getY()) < 3 && lord.burn(one, .5F)) {
               Vec3 to = one.position().add(fx * 5, 0, fz * 5);
               Fight.fling(one, to, .5);
            }
         }
         if (inLane(stage.x(lord.getX()) - from[0], stage.z(lord.getZ()) - from[1], fx, fz, 15, 7)) {
            lord.bury();
         }
      });
   }

   static boolean inLane(double x, double z, double dx, double dz, double length, double wide) {
      double along = x * dx + z * dz, off = Math.abs(x * dz - z * dx);
      return along >= -.5 && along <= length && off <= wide / 2 + .3;
   }

   /** The outline of a lane on the ground, in the gate's own places. */
   static void lane(GateStage stage, double x, double y, double z, double dx, double dz, double length, double wide, int colour) {
      GateA3Creature.lane(stage.level, stage.world(x, y, z), dx, dz, length, wide, colour);
   }
}
