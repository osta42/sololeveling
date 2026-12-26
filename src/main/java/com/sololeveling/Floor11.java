package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Floor 11, the Cold Store (docs/floors/11-cold-store.md): where the theatre's audience went. */
public final class Floor11 extends FloorPlan {
   private static DeferredHolder<EntityType<?>, EntityType<Floor11Crowd.Standee>> standee;
   private static DeferredHolder<EntityType<?>, EntityType<Floor11Crowd.Fanwing>> fanwing;
   private static DeferredHolder<EntityType<?>, EntityType<Floor11Crowd.Slump>> slump;
   private static DeferredHolder<EntityType<?>, EntityType<Floor11Crowd.Understudy>> understudy;
   /** The hall's state: so many rows are dark, and this bit once the work lamp burns over the boards. */
   public static final int LAMP = 16;
   /** Where a camera must stand for the test to see what only happens once ({@link #views}). */
   private static final double[][] PREVIEWS = {{0.31, 20.5}, {0.32, 20.5}, {0.33, 20.5}, {-20.31, 0.5}, {0.34, -43.5}};
   Fight fight;

   public Floor11() {
      super(11);
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-50, -4, -80, 50, 40, 80);
   }

   @Override
   public int sight() {
      return 10;
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 72);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -50);
   }

   @Override
   protected void build(FloorCanvas canvas) {
      Floor11Aisles.build(canvas);
   }

   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "trolley", "draught", "tongs" -> 32;
         case "strip", "rack_long", "rack_short" -> 16;
         default -> 10;
      };
   }

   @Override
   public List<String> shapes() {
      return Floor11Shapes.all();
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor11Shapes.make(name, s);
   }

   @Override
   public List<View> views() {
      List<View> all = new ArrayList<>();
      all.add(new View("lift", 0, 0.5, 72, 180, -4));
      all.add(new View("door", 0, 0.5, 58, 180, -6));
      all.add(new View("through", 10, 0.6, 34, 110, -4));
      all.add(new View("house", 0, 1, -40.5, 180, -22));
      all.add(new View("house_stage", -9, 0.5, -52, 215, -28));
      all.add(new View("moment_1", 0.31, 0.6, 20.5, 180, -4, 24, null, -1));
      all.add(new View("moment_7", 0.32, 0.6, 20.5, 180, -4, 142, null, -1));
      all.add(new View("moment_11", 0.33, 0.6, 20.5, 180, -4, 226, null, -1));
      all.add(new View("rack", -20.31, 1.2, 0.5, 200, 2, 52, null, -1));
      for (int act : new int[] {FloorMob.SLEEP, FloorMob.WAKE, FloorMob.REST, FloorMob.REEL, 10, 11, 12, 13, 14, 15, 16, 17, 18}) {
         all.add(new View("standee_" + act, -20, 0.5, 20, 180, 6, act == 12 ? 26 : act == 11 || act == 17 ? 17 : act == 18 ? 3 : 13, "standee", act));
      }
      for (int act : new int[] {FloorMob.SLEEP, FloorMob.REST, 10, 11, 12, 13, 14}) {
         all.add(new View("fanwing_" + act, 20, 0.5, 20, 180, 10, act == 10 ? 13 : act == 11 ? 21 : act == 14 ? 28 : 12, "fanwing", act));
      }
      for (int act : new int[] {FloorMob.SLEEP, FloorMob.WAKE, FloorMob.REST, 10, 11, 12, 13, 14, 15}) {
         all.add(new View("slump_" + act, -20, 0.8, 21, 180, 6, act == 11 ? 29 : act == 12 ? 24 : act == 14 ? 26 : 18, "slump", act));
      }
      for (int act : new int[] {FloorMob.WAKE, FloorMob.REST, 10, 11, 12, 13, 14, 15, 16, 18, 19, 20, 21, 22}) {
         all.add(new View("understudy_" + act, 0, 0.5, -43, 180, 4, act == 11 ? 18 : act == 12 ? 26 : act == 10 ? 13 : 20, "understudy", act));
      }
      all.add(new View("office", -22, 0.5, 70, 90, -4));
      all.add(new View("thaw", 22, 0.5, 72, -100, 4));
      all.add(new View("coils", 47, 0.5, 34, 180, 0));
      all.add(new View("high", 0, 19, 22, 180, 28));
      all.add(new View("dome", 0, 24, -66, 0, 24));
      all.add(new View("saw", 24, 1, 19, -140, 6));
      all.add(new View("bow", 0.34, 0.7, -43.5, 180, -4, 118, null, -1));
      return all;
   }

   @Override
   protected void register() {
      standee = FloorMob.type(11, "standee", Floor11Crowd.Standee::new, 0.8F, 2.2F);
      fanwing = FloorMob.type(11, "fanwing", Floor11Crowd.Fanwing::new, 0.9F, 0.8F);
      slump = FloorMob.type(11, "slump", Floor11Crowd.Slump::new, 2.4F, 3.2F);
      understudy = FloorMob.type(11, "understudy", Floor11Crowd.Understudy::new, 0.8F, 2.5F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(standee.get(), FloorMob.stats(1.0, 1.0, 0.23).build());
      event.put(fanwing.get(), FloorMob.stats(0.4, 1.0, 0.25).build());
      event.put(slump.get(), FloorMob.stats(2.5, 1.0, 0.17).build());
      event.put(understudy.get(), FloorMob.stats(3.0, 1.0, 0.26).build());
   }

   @Override
   public int enemies() {
      return 17;
   }

   @Override
   protected void begin(FloorStage stage) {
      this.fight = new Fight(stage);
   }

   @Override
   protected void tick(FloorStage stage) {
      if (this.fight != null && this.fight.stage == stage) {
         this.fight.tick();
      }
   }

   @Override
   protected void won(FloorStage stage) {
      if (this.fight != null && this.fight.stage == stage) {
         this.fight.over = 0;
      }
   }

   /** On one of the warm grates. */
   static boolean warm(double x, double z) {
      for (int[] g : Floor11Aisles.GRATES) {
         if (Math.abs(x - g[0]) < 2.7 && Math.abs(z - g[1]) < 2.7) {
            return true;
         }
      }
      return false;
   }

   /** One rolling rack: its place now, counted from the middle of its track. */
   private static final class Rack {
      int[] track;
      int offset, rest;
      boolean rolling;
      FloorProp body, grip;
   }

   /** All that one fight remembers. */
   static final class Fight {
      final FloorStage stage;
      final Floor11Aisles.Grid grid;
      private final FloorProp hall, trolley, wheels, runner;
      private final FloorProp[] breath = new FloorProp[Floor11Aisles.CELLS.length];
      private final Floor11Crowd.Standee[] sleepers = new Floor11Crowd.Standee[Floor11Aisles.CELLS.length];
      private final Rack[] racks = new Rack[Floor11Aisles.ROLLING.length];
      private final Map<UUID, Integer> rime = new HashMap<>();
      private final Map<UUID, Long> stared = new HashMap<>();
      /** By hunter: the gesture the Understudy would play to show what last struck them here. */
      private final Map<UUID, Integer> learned = new HashMap<>();
      private final RandomSource random = RandomSource.create();
      private Floor11Crowd.Understudy actor;
      /** Ticks of the moment, or -1; and whether the way into the House is cut. */
      private int moment = -1;
      private boolean seen, cut, ran;
      private int past, house, long_, calm, dark;
      private int seventh = -1, first = -1;
      private double bowX, bowZ;
      private int bowed = -1;
      private double[] preview;
      /** Ticks since the last one fell, or -1. */
      int over = -1;

      Fight(FloorStage stage) {
         this.stage = stage;
         this.restore();
         this.grid = new Floor11Aisles.Grid(stage.level, stage.middle);
         this.hall = stage.prop("hall", 0, 0, 0, 0, 0);
         this.trolley = stage.prop("trolley", 0, 0, 13, 0, 0);
         this.wheels = stage.prop("flywheels", 49.3, 0, 18, 0, 0);
         this.runner = stage.prop("tongs", -18, 15, 13, 0, 0);
         for (int i = 0; i < this.racks.length; i++) {
            Rack rack = this.racks[i] = new Rack();
            rack.track = Floor11Aisles.ROLLING[i];
            rack.body = stage.prop(rack.track[2] - rack.track[1] == 12 ? "rack_long" : "rack_short", rack.track[0], 0, (rack.track[1] + rack.track[2]) / 2.0, 0, 44);
            this.grip(rack);
         }
         boolean gown = false;
         for (int i = 0; i < Floor11Aisles.CELLS.length; i++) {
            Floor11Aisles.Cell c = Floor11Aisles.CELLS[i];
            Floor11Crowd.Standee one = stage.add(c.group(), standee.get(), c.x(), 0, c.z(), c.yaw());
            if (one != null) {
               one.dress(i, gown);
               this.sleepers[i] = one;
            }
            gown = !gown;
            int cell = i;
            this.breath[i] = stage.prop("breath", c.x() + c.fx() * 0.95, 0, c.z() + c.fz() * 0.95, c.yaw(), i, 1.4F, 2.4F, (prop, hunter) -> this.struck(cell));
         }
         for (int i = 0; i < Floor11Aisles.HOOKS.length; i++) {
            int[] h = Floor11Aisles.HOOKS[i];
            stage.add(i < 3 ? 2 : 4, fanwing.get(), h[0], 3.2, h[1], h[0] < 0 ? 90 : -90);
         }
         stage.add(3, slump.get(), 18, 0, 13, 90);
         stage.add(5, slump.get(), 12, 0, -20, 0);
         this.actor = stage.add(6, understudy.get(), 0, 0, -50, 180);
         if (this.actor != null) {
            this.actor.away(true);
         }
      }

      // ---------------------------------------------------------------- blocks

      private void put(int x, int y, int z, BlockState state) {
         BlockPos pos = this.stage.middle.offset(x, y, z);
         if (this.stage.level.getBlockState(pos) != state) {
            this.stage.level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            if (this.grid != null && y >= -1 && y <= 1) {
               this.grid.changed(x, z);
            }
         }
      }

      private void put(int x0, int y0, int z0, int x1, int y1, int z1, BlockState state) {
         for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
               for (int y = y0; y <= y1; y++) {
                  this.put(x, y, z, state);
               }
            }
         }
      }

      private static BlockState air() {
         return Blocks.AIR.defaultBlockState();
      }

      /** Everything the last fight broke, opened or moved stands as it was built; and the arch is shut. */
      private void restore() {
         BlockState ice = Floor11Aisles.ice();
         this.put(-2, 0, -38, 2, 4, -38, ice);
         for (int[] w : Floor11Aisles.WALLS) {
            this.put(w[0], 0, w[2], w[1], w[3] - 1, w[2], ice);
         }
         for (Floor11Aisles.Cell c : Floor11Aisles.CELLS) {
            this.front(c, ice);
         }
         for (int[] r : Floor11Aisles.ROLLING) {
            for (int x = -5; x <= 5; x++) {
               this.put(r[0] + x, 0, r[1], r[0] + x, 7, r[2], Math.abs(x) < 2 ? Blocks.BARRIER.defaultBlockState() : air());
            }
         }
         this.lamp(true);
         for (int row = 0; row < 12; row++) {
            this.row(row, true);
         }
      }

      private void front(Floor11Aisles.Cell c, BlockState state) {
         int wx = c.fz() != 0 ? 1 : 0, wz = c.fx() != 0 ? 1 : 0;
         this.put(c.x() + c.fx() - wx, 0, c.z() + c.fz() - wz, c.x() + c.fx() + wx, 2, c.z() + c.fz() + wz, state);
      }

      /** The light of the lamp over the trolley. */
      private void lamp(boolean on) {
         for (int[] p : Floor11Aisles.TROLLEY_LAMP) {
            this.put(p[0], p[1], p[2], on ? Floor11Aisles.light(10) : air());
         }
      }

      /** The light in one of the House's rows, as it was laid ({@link Floor11Aisles}). */
      private void row(int row, boolean on) {
         for (int x = -34; x <= 34; x++) {
            for (int z = -80; z <= -46; z++) {
               double d = Floor11Aisles.round(x, z);
               if (d >= 20 && d < 34.5 && (int)(d - 20) == row + 1 && !Floor11Aisles.stair(x, z) && Floor11Aisles.lit(x, z)) {
                  this.put(x, Floor11Aisles.ROW[row] + 1, z, on ? Floor11Aisles.light(Floor11Aisles.ROWLIGHT) : air());
               }
            }
         }
      }

      // ---------------------------------------------------------------- the sleepers

      private boolean near(double x, double z, double reach) {
         for (ServerPlayer player : this.stage.hunters()) {
            if (Math.hypot(this.stage.x(player.getX()) - x, this.stage.z(player.getZ()) - z) <= reach) {
               return true;
            }
         }
         return false;
      }

      /** A hunter stands between these lines. */
      private boolean between(double x0, double x1, double z0, double z1) {
         for (ServerPlayer player : this.stage.hunters()) {
            double x = this.stage.x(player.getX()), z = this.stage.z(player.getZ());
            if (x >= x0 && x <= x1 && z >= z0 && z <= z1) {
               return true;
            }
         }
         return false;
      }

      private boolean sleeps(int group) {
         for (FloorMob mob : this.stage.group(group)) {
            if (mob.asleep()) {
               return true;
            }
         }
         return false;
      }

      private int awake() {
         int n = 0;
         for (int group = 1; group <= 7; group++) {
            for (FloorMob mob : this.stage.group(group)) {
               n += mob.asleep() ? 0 : 1;
            }
         }
         return n;
      }

      /** The front of a block falls out: whoever stood in it is awake. */
      void open(int cell) {
         Floor11Aisles.Cell c = Floor11Aisles.CELLS[cell];
         this.front(c, air());
         if (this.breath[cell] != null) {
            this.breath[cell].discard();
            this.breath[cell] = null;
         }
         double x = c.x() + c.fx(), z = c.z() + c.fz();
         this.stage.prop("slabs", x, 0, z, c.yaw(), 0).passing(40);
         this.stage.sound(SoundEvents.GLASS_BREAK, x, 1, z, 1.6F, 0.6F);
         this.stage.sound(SoundEvents.SNOW_BREAK, x, 1, z, 1.6F, 0.6F);
         Vec3 at = this.stage.world(x, 1.4, z);
         this.stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 24, 0.6, 0.8, 0.6, 0.04);
         Fx.shards(this.stage.level, at.x, at.y, at.z, 30, 1.0, 0.3, 0xB9E6FF);
      }

      /** Someone struck the ice before it woke: it comes out dazed and alone, its group after it. */
      private void struck(int cell) {
         Floor11Crowd.Standee one = this.sleepers[cell];
         if (one == null || !one.isAlive() || !one.asleep() || this.moment >= 0) {
            return;
         }
         int group = one.group();
         one.rouse();
         this.stage.after(one.waking() + 2, () -> {
            if (one.isAlive() && one.act() != FloorMob.REEL) {
               one.act(Floor11Crowd.Standee.DAZED);
            }
         });
         this.stage.after(60, () -> this.stage.wake(group));
      }

      private void wake(int group) {
         if (this.sleeps(group)) {
            this.stage.wake(group);
         }
      }

      private void wakes() {
         if (this.first < 0 && (this.near(-15, 43, 7) || this.near(-15, 49, 7)) && this.sleeps(1)) {
            this.first = 0;
            Floor11Crowd.Standee one = this.sleepers[this.near(-15, 49, 4) ? 1 : 0];
            if (one != null) {
               one.rouse();
            }
            this.stage.after(60, () -> this.stage.wake(1));
         }
         if (this.between(-24, -16, 25, 43) || this.near(-17, 33, 5)) {
            this.wake(2);
         }
         if (this.between(-45, 45, 4, 26) && (this.near(-12, 6, 14) || this.near(18, 13, 14)) && this.sleeps(3)) {
            this.wake(3);
            if (!this.ran) {
               this.ran = true;
               this.runner.state(1);
               this.stage.sound(SoundEvents.CHAIN_PLACE, -18, 13, 13, 2.0F, 0.6F);
               this.stage.sound(SoundEvents.MINECART_RIDING, -10, 14, 13, 0.6F, 0.6F);
            }
         }
         if (this.near(20, -12, 9)) {
            this.wake(4);
         }
         if (this.near(12, -20, 12) && this.between(-45, 45, -37, -1)) {
            this.wake(5);
         }
         if (this.cut && this.between(-19, 19, -66, -43.5) && this.actor != null && this.actor.asleep()) {
            this.actor.rouse();
         }
         // nobody is left behind asleep: they come after those who went by
         this.past = this.between(-50, 50, -80, -5) ? this.past + 5 : 0;
         this.house = this.between(-35, 35, -80, -40) ? this.house + 5 : 0;
         this.calm += 5;
         if (this.calm >= 60 && this.awake() <= 3) {
            for (int group = 1; group <= 5; group++) {
               if ((group < 4 ? this.past : this.house) > 200 && this.sleeps(group)) {
                  this.wake(group);
                  this.calm = 0;
                  break;
               }
            }
         }
      }

      // ---------------------------------------------------------------- cold

      /** The eye of a fan-winged one is on them: the others hurry. */
      void stare(ServerPlayer hunter) {
         this.stared.put(hunter.getUUID(), this.stage.level.getGameTime() + 100);
      }

      double haste(Floor11Mob mob, ServerPlayer hunter) {
         return mob instanceof Floor11Crowd.Fanwing || this.stared.getOrDefault(hunter.getUUID(), 0L) < this.stage.level.getGameTime() ? 1.0 : 1.33;
      }

      /** They have just been struck like this: somebody has watched. */
      void learn(ServerPlayer hunter, int gesture) {
         this.learned.put(hunter.getUUID(), gesture);
      }

      /** What last struck this hunter, or 0. */
      int learned(ServerPlayer hunter) {
         return this.learned.getOrDefault(hunter.getUUID(), 0);
      }

      void forget(ServerPlayer hunter) {
         this.learned.remove(hunter.getUUID());
      }

      /** Whether another may strike at this hunter now: no more than so many of those on foot at once. */
      boolean turn(Floor11Mob mob, ServerPlayer hunter, int most) {
         int busy = 0;
         for (int group = 1; group <= 7; group++) {
            for (FloorMob one : this.stage.group(group)) {
               if (one != mob && one.isAlive() && one.act() >= FloorMob.FIRST && !(one instanceof Floor11Crowd.Fanwing) && one.distanceToSqr(hunter) < 36.0
                  && !(one instanceof Floor11Crowd.Standee && one.act() == Floor11Crowd.Standee.STATUE)) {
                  busy++;
               }
            }
         }
         return busy < most;
      }

      private boolean ice(int x, int z) {
         BlockState state = this.stage.level.getBlockState(this.stage.middle.offset(x, 2, z));
         return state == Floor11Aisles.ice() || state.is(Blocks.PACKED_ICE) || state.is(Blocks.SNOW_BLOCK) || state.is(Blocks.BARRIER);
      }

      /**
       * A place with its back to a rack or a row of the House, between these distances of another and in the open from it: x,
       * z, and the step into the ice. Null if there is none. Never through the arch.
       */
      int[] nook(double x, double z, double from, double to) {
         for (int i = 0; i < 80; i++) {
            double a = this.random.nextDouble() * Math.PI * 2, r = from + (to - from) * this.random.nextDouble();
            int cx = (int)Math.round(x + Math.cos(a) * r), cz = (int)Math.round(z + Math.sin(a) * r);
            if (!this.grid.free(cx, cz) || cz < -39 != z < -39) {
               continue;
            }
            for (net.minecraft.core.Direction side : net.minecraft.core.Direction.Plane.HORIZONTAL) {
               int dx = side.getStepX(), dz = side.getStepZ();
               if (!this.grid.free(cx + dx, cz + dz) && this.ice(cx + dx, cz + dz) && this.grid.clear(x, z, cx, cz, 0.42)) {
                  return new int[] {cx, cz, dx, dz};
               }
            }
         }
         return null;
      }

      /** Thrown slush lies here for five seconds: rime for whoever stands in it. */
      void slush(double x, double z, double radius) {
         for (int t = 1; t <= 96; t += 5) {
            boolean bites = t % 10 == 1;
            this.stage.after(t, () -> {
               Vec3 at = this.stage.world(x, 0.1, z);
               DeepBoss.circle(this.stage.level, at.x, at.y + 0.05, at.z, radius, 0xB9E6FF, 16);
               this.stage.level.sendParticles(ParticleTypes.ITEM_SNOWBALL, at.x, at.y, at.z, 10, radius * 0.45, 0.02, radius * 0.45, 0.0);
               if (bites) {
                  for (ServerPlayer player : this.stage.hunters()) {
                     if (Math.hypot(this.stage.x(player.getX()) - x, this.stage.z(player.getZ()) - z) < radius && this.stage.y(player.getY()) < 1.2) {
                        this.rime(player, 1);
                     }
                  }
               }
            });
         }
      }

      /** Others are awake beside this one. */
      boolean others(Floor11Mob mob) {
         for (int group = 1; group <= 7; group++) {
            for (FloorMob one : this.stage.group(group)) {
               if (one != mob && !one.asleep() && !(one instanceof Floor11Crowd.Fanwing)) {
                  return true;
               }
            }
         }
         return false;
      }

      /** Rime on a hunter. At four their feet freeze to the floor for a second. */
      void rime(ServerPlayer player, int more) {
         if (warm(this.stage.x(player.getX()), this.stage.z(player.getZ()))) {
            return;
         }
         int now = this.rime.getOrDefault(player.getUUID(), 0) + more;
         this.stage.level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_HURT_FREEZE, net.minecraft.sounds.SoundSource.PLAYERS, 0.35F, 1.4F);
         if (now >= 4) {
            now = 0;
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 9, false, false, true));
            player.setDeltaMovement(0, Math.min(0, player.getDeltaMovement().y), 0);
            player.hurtMarked = true;
            this.stage.level.playSound(null, player.blockPosition(), SoundEvents.GLASS_PLACE, net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.6F);
            this.stage.level.sendParticles(ParticleTypes.SNOWFLAKE, player.getX(), player.getY() + 0.2, player.getZ(), 24, 0.4, 0.2, 0.4, 0.02);
         }
         this.rime.put(player.getUUID(), now);
      }

      private void thaw() {
         for (ServerPlayer player : this.stage.hunters()) {
            int now = this.rime.getOrDefault(player.getUUID(), 0);
            if (now > 0) {
               boolean warm = warm(this.stage.x(player.getX()), this.stage.z(player.getZ()));
               if (warm || this.stage.age % 20 == 0) {
                  now = warm ? 0 : now - 1;
                  this.rime.put(player.getUUID(), now);
               }
               // white at the edges of sight, never enough to hurt
               player.setTicksFrozen(now == 0 ? 0 : Math.min(120, 30 * now));
            }
         }
      }

      /** Cold falls from a duct into the aisle of a hunter. */
      private void draught() {
         List<ServerPlayer> all = new ArrayList<>(this.stage.hunters());
         int strips = all.size() > 2 ? 2 : 1;
         for (int i = 0; i < strips && !all.isEmpty(); i++) {
            ServerPlayer at = all.remove(this.random.nextInt(all.size()));
            double hx = this.stage.x(at.getX()), hz = this.stage.z(at.getZ());
            if (hz < -36 || hz > 58 || hz > 3 && hz < 23 || Math.abs(hx) > 44) {
               continue;
            }
            int cx = (int)Math.round(hx), z = hz > 0 ? Math.clamp((int)Math.round(hz), 28, 54) : Math.clamp((int)Math.round(hz), -32, -2), w = cx, e = cx;
            if (!this.grid.free(cx, z)) {
               continue;
            }
            while (cx - w < 4 && this.grid.free(w - 1, z)) {
               w--;
            }
            while (e - cx < 4 && this.grid.free(e + 1, z)) {
               e++;
            }
            double x = e - w < 7 ? (w + e) / 2.0 : cx;
            this.fall(x, z);
         }
      }

      private void fall(double x, int z) {
         int[] aisles = {0, -10, 10, -20, 20, -30, 30, -41, 41};
         int near = 0;
         for (int a : aisles) {
            near = Math.abs(a - x) < Math.abs(near - x) ? a : near;
         }
         double duct = near + (near < 0 ? -2.2 : 2.2);
         int told = (Math.abs(near) < 14 ? 2 : 0) + ((int)Math.round((duct - x) * 10) + 128) * 4;
         FloorProp cold = this.stage.prop("draught", x, 0, z, 0, told);
         cold.passing(112);
         this.stage.sound(SoundEvents.COPPER_TRAPDOOR_OPEN, x, 6, z, 2.0F, 0.5F);
         this.stage.after(30, () -> {
            cold.state(told + 1);
            this.stage.sound(SoundEvents.BREEZE_INHALE, x, 2, z, 1.6F, 0.5F);
         });
         for (int t = 30; t <= 90; t += 10) {
            this.stage.after(t, () -> {
               Vec3 at = this.stage.world(x, 0.3, z);
               this.stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 10, 0.9, 0.1, 2.4, 0.01);
               this.stage.level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 3, at.z, 26, 0.8, 2.4, 2.2, 0.01);
               for (ServerPlayer player : this.stage.hunters()) {
                  if (Math.abs(this.stage.x(player.getX()) - x) < 1.7 && Math.abs(this.stage.z(player.getZ()) - z) < 4.2 && this.stage.y(player.getY()) < 7) {
                     this.rime(player, 1);
                  }
               }
               for (LivingEntity mob : this.stage.level.getEntitiesOfClass(LivingEntity.class, new AABB(at.x - 1.5, at.y - 1, at.z - 4, at.x + 1.5, at.y + 4, at.z + 4))) {
                  if (mob instanceof Floor11Crowd.Standee one) {
                     one.mend();
                  } else if (mob instanceof Floor11Crowd.Slump one) {
                     one.glaze();
                  }
               }
            });
         }
         this.stage.after(104, () -> this.stage.sound(SoundEvents.COPPER_TRAPDOOR_CLOSE, x, 6, z, 1.6F, 0.5F));
      }

      // ---------------------------------------------------------------- the rolling racks

      private void grip(Rack rack) {
         if (rack.grip != null) {
            rack.grip.discard();
         }
         rack.grip = this.stage.prop("grip", rack.track[0] + rack.offset, 0, rack.track[3], 0, 0, 1.6F, 2.3F, (prop, hunter) -> this.roll(rack, this.stage.x(hunter.getX())));
      }

      /** Four blocks away from the side the hunter stands on, or back if it is at the end of its track. */
      private void roll(Rack rack, double hunter) {
         if (rack.rolling || rack.rest > 0) {
            return;
         }
         int way = hunter > rack.track[0] + rack.offset ? -1 : 1;
         if (Math.abs(rack.offset + way * 4) > 4) {
            way = -way;
         }
         int from = rack.offset, dir = way;
         double mz = (rack.track[1] + rack.track[2]) / 2.0;
         rack.rolling = true;
         rack.body.state(100 + from + 4 + (from + way * 4 + 4) * 10);
         this.stage.sound(SoundEvents.CHAIN_STEP, rack.track[0] + from, 1, rack.track[3], 2.0F, 0.6F);
         this.stage.sound(SoundEvents.CHAIN_PLACE, rack.track[0] + from, 1, rack.track[3], 1.6F, 0.6F);
         for (int step = 0; step < 4; step++) {
            int to = from + dir * (step + 1);
            this.stage.after(22 + step * 10, () -> this.shift(rack, to, dir));
         }
         this.stage.after(62, () -> {
            rack.rolling = false;
            rack.rest = 160;
            rack.body.state((rack.offset + 4) * 11);
            this.grip(rack);
            this.stage.sound(SoundEvents.IRON_DOOR_CLOSE, rack.track[0] + rack.offset, 1, mz, 2.0F, 0.5F);
         });
      }

      private void shift(Rack rack, int to, int way) {
         int x = rack.track[0] + to, z0 = rack.track[1], z1 = rack.track[2];
         double front = x + way * 1.5;
         // whoever stands in the way is pushed on, never shut in
         Vec3 a = this.stage.world(x - 1.5, 0, z0 - 0.5), b = this.stage.world(x + 1.5, 8, z1 + 0.5);
         for (LivingEntity one : this.stage.level.getEntitiesOfClass(LivingEntity.class, new AABB(a, b))) {
            if (one.isSpectator()) {
               continue;
            }
            double at = this.stage.world(front + way * (one.getBbWidth() / 2 + 0.05), 0, 0).x;
            if (one instanceof ServerPlayer player) {
               player.teleportTo(this.stage.level, at, player.getY(), player.getZ(), java.util.Set.of(), player.getYRot(), player.getXRot());
            } else {
               one.setPos(at, one.getY(), one.getZ());
            }
         }
         this.put(x + way, 0, z0, x + way, 7, z1, Blocks.BARRIER.defaultBlockState());
         this.put(x - way * 2, 0, z0, x - way * 2, 7, z1, air());
         rack.offset = to;
         this.stage.sound(SoundEvents.CHAIN_STEP, x, 1, (z0 + z1) / 2.0, 1.6F, 0.5F);
      }

      // ---------------------------------------------------------------- the moment

      private void moment() {
         int t = this.moment++;
         switch (t) {
            case 0 -> {
               this.wheels.state(1);
               this.trolley.state(1);
               this.stage.sound(SoundEvents.PISTON_CONTRACT, 47, 2, 18, 2.0F, 0.5F);
            }
            case 30, 60 -> this.stage.sound(SoundEvents.BREEZE_IDLE_GROUND, 0, 2, 13, 0.9F, 0.7F);
            case 84 -> this.stage.sound(SoundEvents.GLASS_HIT, 0, 2, 13, 1.0F, 0.5F);
            case 180 -> this.stage.sound(SoundEvents.GLASS_HIT, 0, 2, 13, 0.6F, 0.7F);
            case 200 -> {
               this.lamp(false);
               this.stage.sound(SoundEvents.STONE_BUTTON_CLICK_OFF, 0, 5, 13, 1.6F, 0.6F);
            }
            case 214 -> {
               this.lamp(true);
               this.stage.sound(SoundEvents.STONE_BUTTON_CLICK_ON, 0, 5, 13, 1.6F, 0.6F);
               this.stage.sound(SoundEvents.CHAIN_STEP, 1, 3, 14, 0.8F, 1.8F);
            }
            case 240 -> {
               this.trolley.state(2);
               this.enter();
               this.wheels.state(0);
               this.moment = -1;
            }
            default -> {
            }
         }
      }

      /** The doorway is cut in the ice, the lamp burns over the boards, and somebody stands there. */
      private void enter() {
         if (this.cut) {
            return;
         }
         this.cut = true;
         this.put(-2, 0, -38, 2, 4, -38, air());
         this.wheels.state(0);
         this.hall.state(this.dark | LAMP);
         this.stage.sound(SoundEvents.GLASS_BREAK, 0, 2, -38, 3.0F, 0.5F);
         this.stage.sound(SoundEvents.PISTON_EXTEND, 47, 2, 18, 2.0F, 0.5F);
         Vec3 at = this.stage.world(0, 2, -38);
         Fx.shards(this.stage.level, at.x, at.y, at.z, 60, 2.2, 0.3, 0xB9E6FF);
         if (this.actor != null) {
            this.actor.away(false);
         }
      }

      // ---------------------------------------------------------------- the bow

      /** The Understudy has fallen here: they turn to the rows and bow. */
      void bow(double x, double z) {
         this.bowX = x;
         this.bowZ = z;
         this.bowed = 0;
         for (FloorMob mob : this.stage.group(7)) {
            this.stage.hurt(mob, 2.0F);
         }
         for (int group = 1; group <= 5; group++) {
            this.wake(group);
         }
      }

      private void bowing() {
         if (this.bowed == 49) {
            this.stage.prop("bowed", this.bowX, 0, this.bowZ, 180, 0);
         }
         if (this.bowed == 52) {
            this.wheels.state(1);
            this.stage.sound(SoundEvents.PISTON_CONTRACT, 47, 2, 18, 2.0F, 0.5F);
         }
         if (this.bowed == 58 || this.bowed == 74) {
            this.stage.sound(SoundEvents.GLASS_PLACE, this.bowX, 1, this.bowZ, 1.0F, 0.5F);
         }
         this.bowed++;
      }

      private void knock(int row, float volume) {
         double a = Math.PI * (0.08 + 0.84 * this.random.nextDouble()), r = 21 + row, x = Math.cos(a) * r, z = -46 - Math.sin(a) * r;
         boolean wood = this.random.nextBoolean();
         this.stage.sound(wood ? SoundEvents.WOOD_HIT : SoundEvents.PACKED_MUD_HIT, x, Floor11Aisles.ROW[row] + 1.4, z, volume, 0.45F + this.random.nextFloat() * 0.2F);
      }

      private void ending(int t) {
         if (t == 0) {
            this.knock(0, 2.0F);
         }
         if (t == 24 || t == 29 || t == 37) {
            this.knock(this.random.nextInt(3), 2.0F);
         }
         if (t >= 48 && t < 120) {
            int n = Math.min(5, 1 + (t - 48) / 14);
            for (int i = 0; i < n; i++) {
               this.knock(this.random.nextInt(12), 1.3F);
            }
         }
         // the rows go dark, the highest first
         if (t >= 136 && (t - 136) % 6 == 0 && this.dark < 12) {
            this.row(11 - this.dark, false);
            this.dark++;
            this.hall.state(this.dark | LAMP);
            this.stage.sound(SoundEvents.STONE_BUTTON_CLICK_OFF, 0, 20 - this.dark, -70, 1.0F, 0.5F);
         }
         if (t == 220) {
            for (int[] w : Floor11Aisles.WALLS) {
               if (w[0] == -3) {
                  this.put(w[0], 0, w[2], w[1], w[3] - 1, w[2], air());
                  this.stage.sound(SoundEvents.GLASS_BREAK, 0, 2, w[2], 2.0F, 0.5F);
                  Vec3 at = this.stage.world(0, 2, w[2]);
                  Fx.shards(this.stage.level, at.x, at.y, at.z, 50, 2.6, 0.3, 0xB9E6FF);
               }
            }
            this.wheels.state(0);
            this.stage.sound(SoundEvents.PISTON_EXTEND, 47, 2, 18, 2.0F, 0.5F);
         }
      }

      // ---------------------------------------------------------------- every tick

      void tick() {
         int age = this.stage.age;
         this.watched();
         if (this.moment >= 0) {
            this.moment();
         }
         if (this.bowed >= 0 && this.bowed < 200) {
            this.bowing();
         }
         for (Rack rack : this.racks) {
            if (rack.rest > 0) {
               rack.rest--;
            }
         }
         if (this.over >= 0) {
            // the knocking waits until the bow is done
            if (this.over > 0 || this.bowed < 0 || this.bowed >= 100) {
               this.ending(this.over++);
            }
         } else {
            if (this.moment < 0 && age % 5 == 0) {
               this.wakes();
            }
            if (!this.seen && this.moment < 0 && this.stage.down(1) && this.stage.down(2) && this.stage.down(3) && (this.near(0, 13, 7) || this.between(-50, 50, -80, 6))) {
               this.seen = true;
               this.moment = 0;
            }
            // no one stands before shut ice for ever
            if (!this.cut) {
               this.long_ = this.between(-50, 50, -80, -30) ? this.long_ + 1 : this.long_;
               if (this.long_ > 900 || this.between(-34, 34, -80, -40)) {
                  this.enter();
               }
            }
            if (this.seventh < 0 && this.actor != null && this.actor.flag(Floor11Crowd.Understudy.SURE)) {
               this.seventh = age;
            }
            if (this.seventh >= 0 && age - this.seventh == 60) {
               this.wake(7);
            }
            if (this.moment < 0 && age % 280 == 200 && this.awake() > 0) {
               this.draught();
            }
         }
         if (age % 5 == 0) {
            this.thaw();
         }
         this.around(age);
      }

      private void around(int age) {
         boolean still = this.moment >= 0 || this.bowed > 52 && !(this.over > 220);
         if (!still && (age % 80 == 0 || age % 80 == 9)) {
            this.stage.sound(SoundEvents.PISTON_EXTEND, 47, 2, 18, 2.4F, 0.5F);
         }
         if (age % 47 == 0) {
            this.stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 32, 0, 70, 1.6F, 0.7F);
         }
         if (!still && age % 613 == 300) {
            this.stage.sound(SoundEvents.GLASS_HIT, this.random.nextInt(80) - 40, 6, this.random.nextInt(90) - 34, 2.0F, 0.5F);
         }
         if (age % 60 == 0) {
            for (int i = 0; i < this.breath.length; i++) {
               if (this.breath[i] != null) {
                  Floor11Aisles.Cell c = Floor11Aisles.CELLS[i];
                  this.stage.sound(SoundEvents.BREEZE_IDLE_GROUND, c.x() + c.fx(), 1.7, c.z() + c.fz(), 0.18F, 0.7F);
               }
            }
         }
         if (age % 8 == 0) {
            for (int[] g : Floor11Aisles.GRATES) {
               Vec3 at = this.stage.world(g[0], 0.2, g[1]);
               this.stage.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y + 1, at.z, 4, 1.4, 0.8, 1.4, 0.0);
               this.stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 1, 1.3, 0.05, 1.3, 0.015);
            }
         }
      }

      /** For pictures alone: with nobody here but a camera on one of its marks, what happens once is played for it. */
      private void watched() {
         List<ServerPlayer> all = this.stage.everyone();
         if (all.isEmpty() || !all.stream().allMatch(ServerPlayer::isCreative)) {
            return;
         }
         ServerPlayer camera = all.getFirst();
         double[] now = null;
         for (double[] p : PREVIEWS) {
            if (Math.abs(this.stage.x(camera.getX()) - p[0]) < 0.004 && Math.abs(this.stage.z(camera.getZ()) - p[1]) < 0.004) {
               now = p;
            }
         }
         if (now == null || now == this.preview) {
            return;
         }
         this.preview = now;
         if (now == PREVIEWS[3]) {
            this.roll(this.racks[0], -30);
         } else if (now == PREVIEWS[4]) {
            this.bow(0, -50);
            if (this.actor != null) {
               this.actor.away(true);
               this.actor.discard();
            }
            this.over = 0;
         } else {
            this.cut = false;
            this.lamp(true);
            this.moment = 0;
         }
      }
   }
}
