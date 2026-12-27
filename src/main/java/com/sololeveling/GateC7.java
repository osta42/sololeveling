package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate c7, The Giant's Table: a feast that was laid and never eaten, seen by those as small as mice. One candle lights it,
 * and the candle breathes. Its Lord is Crumb, the Rat King. (docs/gates/c7-giants-table.md)
 */
public final class GateC7 extends GatePlan {
   /** How the flame burns: quietly; it leans, somebody breathes in; it lies down; it leaps. Then the ending's own. */
   public static final int STEADY = 0, BREATH = 1, LOW = 2, FLARE = 3, LEAN = 4, STILL = 5, DARK = 6, WINDOW = 7;

   static DeferredHolder<EntityType<?>, EntityType<GateC7Folk.Nibbler>> NIBBLER;
   static DeferredHolder<EntityType<?>, EntityType<GateC7Folk.Thimble>> THIMBLE;
   static DeferredHolder<EntityType<?>, EntityType<GateC7Folk.Straw>> STRAW;
   static DeferredHolder<EntityType<?>, EntityType<GateC7Folk.Underling>> UNDERLING;
   static DeferredHolder<EntityType<?>, EntityType<GateC7Folk.Corkscrew>> CORKSCREW;
   static DeferredHolder<EntityType<?>, EntityType<GateC7Crumb>> CRUMB;

   private static final Map<GateStage, Table> TABLES = new StageMap<>();
   private static final double WAKES = 13;

   public GateC7() {
      super("c7", 0xFFD58A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:cookie", 32, 64), GateSpoils.e("minecraft:candle", 8, 16), GateSpoils.e("farmersdelight:smoked_ham", 2, 4));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-76, -32, -90, 76, 78, 64);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 47);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, GateC7Place.DISHZ);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, 24);
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear) {
      return clear == GateRoll.Clear.HOLD ? new BlockPos(0, 0, 14) : this.heart();
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateC7Place.build(canvas, arrangement);
   }

   @Override
   public int fallBelow() {
      return -12;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return GateC7Place.ground(x, y, z);
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      return !GateC7Place.kept(stage.arrangement, place.getX(), place.getY(), place.getZ());
   }

   // ---------------------------------------------------------------- its shapes

   @Override
   protected void shape(String name, SculptProps s) {
      GateC7Shapes.carve(name, s);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "flame", "redflame", "cloche", "slice", "seesaw", "grip", "ring", "kingfork", "gob", "lump", "setting", "nibbler", "thimble", "straw", "underling", "corkscrew", "crumb");
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "flame", "redflame", "cloche" -> 120;
         case "gob", "lump", "ring" -> 48;
         default -> 24;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("cup", 0, 0, 48, 180, -6), new View("table", 0, 0, 36, 180, -10), new View("cake", -7, 0, 29, 122, -10), new View("icing", -22, 10, 20, 112, -4), new View("bread", 13, 0, 24, 268, -8),
         new View("rooms", 22, 2, 34, 205, -4), new View("crack", -40, 0, 7, 212, 2), new View("dish", 0, 0, -10, 180, -22), new View("behind", 7, 0, -45, 10, 0), new View("glass", 22, 0, -30, 230, -14),
         new View("guest", 33, 0, 50, 165, 8), new View("above", 0, 60, 60, 180, 48),
         new View("nip", 13, 0, -10, 200, 6, 8, "nibbler", GateC7Folk.Nibbler.NIP), new View("pin", 13, 0, -10, 200, 0, 11, "thimble", GateC7Folk.Thimble.PIN), new View("button", 13, 0, -10, 200, 0, 11, "thimble", GateC7Folk.Thimble.BUTTON),
         new View("podful", 13, 0, -10, 200, 0, 18, "straw", GateC7Folk.Straw.PODFUL), new View("bite", 13, 0, -10, 200, 0, 8, "underling", GateC7Folk.Underling.BITE), new View("drill", 13, 0, -10, 200, -4, 16, "corkscrew", GateC7Folk.Corkscrew.DRILL),
         new View("fork", 0, 0, -8, 180, -8, 14, "crumb", GateC7Crumb.FORK), new View("knot", 0, 0, -8, 180, -6, 20, "crumb", GateC7Crumb.KNOT), new View("tallow", 0, 0, -8, 180, -10, 12, "crumb", GateC7Crumb.TALLOW));
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      NIBBLER = FloorMob.type("gc7", "nibbler", GateC7Folk.Nibbler::new, 0.8F, 0.9F);
      THIMBLE = FloorMob.type("gc7", "thimble", GateC7Folk.Thimble::new, 1.0F, 2.0F);
      STRAW = FloorMob.type("gc7", "straw", GateC7Folk.Straw::new, 0.7F, 1.7F);
      UNDERLING = FloorMob.type("gc7", "underling", GateC7Folk.Underling::new, 0.9F, 1.8F);
      CORKSCREW = FloorMob.type("gc7", "corkscrew", GateC7Folk.Corkscrew::new, 1.3F, 3.2F);
      CRUMB = FloorMob.type("gc7", "crumb", GateC7Crumb::new, 2.4F, 4.8F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(NIBBLER.get(), FloorMob.stats(0.5, 0.8, 0.31).build());
      event.put(THIMBLE.get(), FloorMob.stats(1.2, 1.0, 0.24).build());
      event.put(STRAW.get(), FloorMob.stats(0.9, 0.9, 0.25).build());
      event.put(UNDERLING.get(), FloorMob.stats(1.6, 1.1, 0.30).build());
      event.put(CORKSCREW.get(), FloorMob.stats(6, 1.3, 0.27).build());
      event.put(CRUMB.get(), GateLord.lord(Rank.C, 1.6, 0.27).build());
   }

   @Override
   public int enemies() {
      return 15;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- one party's evening

   static Table of(GateStage stage) {
      return TABLES.computeIfAbsent(stage, Table::new);
   }

   /** Ticks since the flame last changed. */
   static int since(GateStage stage) {
      return stage == null ? 1000 : stage.age - of(stage).changed;
   }

   /** Stars over whoever stands open. */
   static void stars(ServerLevel level, LivingEntity mob) {
      double y = mob.getY() + mob.getBbHeight() + 0.35, r = 0.35 + mob.getBbWidth() * 0.35, from = mob.tickCount * 0.3;
      for (int i = 0; i < 4; i++) {
         double a = from + i * Math.PI / 2;
         level.sendParticles(ParticleTypes.WAX_ON, mob.getX() + Math.cos(a) * r, y, mob.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
      }
   }

   /** What is kept about one fight: its things, the flame's clock, who has been woken. */
   static final class Table {
      final GateStage stage;
      private FloorProp cover, slice, spoon, grip, fork, ring;
      private int changed, round, idle;
      private boolean walled, sat;
      private final Set<Integer> roused = new HashSet<>();

      Table(GateStage stage) {
         this.stage = stage;
      }

      private void flame(int mood) {
         this.stage.mood(mood);
         this.changed = this.stage.age;
      }

      // ------------------------------------------------------- the flame's clock

      /** Steady, breath, low, flare: shorter once he has gnawed the candle. */
      private int lasts(int mood) {
         int phase = this.stage.lord() instanceof GateC7Crumb crumb ? crumb.phase() : 1;
         return switch (mood) {
            case BREATH -> 24;
            case LOW -> phase >= 2 ? 90 : 70;
            case FLARE -> 46;
            default -> this.round == 0 ? 300 : phase >= 3 ? 160 : phase == 2 ? 230 : 360;
         };
      }

      private void breathe() {
         int mood = this.stage.mood();
         if (this.stage.age - this.changed < this.lasts(mood)) {
            return;
         }
         int z = GateC7Place.CANDLEZ;
         switch (mood) {
            case STEADY -> {
               this.round++;
               this.flame(BREATH);
               this.stage.sound(SoundEvents.BREEZE_INHALE, 0, 44, z - 14, 8.0F, 0.5F);
               this.stage.sound(SoundEvents.PLAYER_BREATH, 0, 40, z - 14, 8.0F, 0.5F);
            }
            case BREATH -> {
               this.flame(LOW);
               this.stage.sound(SoundEvents.BREEZE_SHOOT, 0, 44, z - 10, 7.0F, 0.5F);
               this.stage.sound(SoundEvents.CANDLE_EXTINGUISH, 0, 44, z, 6.0F, 0.6F);
            }
            case LOW -> {
               this.stage.memory.put("round", this.round);
               this.flame(FLARE);
               this.stage.sound(SoundEvents.FIRECHARGE_USE, 0, 44, z, 8.0F, 0.7F);
               this.stage.sound(SoundEvents.BLAZE_SHOOT, 0, 44, z, 5.0F, 1.3F);
            }
            default -> this.flame(STEADY);
         }
      }

      // ------------------------------------------------------- the cover

      /** He sits under it, and nobody walks through it. */
      private void wall(boolean on) {
         if (this.walled == on) {
            return;
         }
         this.walled = on;
         BlockState wall = Blocks.BARRIER.defaultBlockState();
         for (int x = -9; x <= 9; x++) {
            for (int z = -9; z <= 9; z++) {
               double d = Math.hypot(x, z);
               if (d > 7.3 && d < 8.7) {
                  for (int y = 0; y < 5; y++) {
                     BlockPos at = this.stage.middle.offset(x, y, GateC7Place.DISHZ + z);
                     BlockState now = this.stage.level.getBlockState(at);
                     if (on ? now.isAir() : now.is(Blocks.BARRIER)) {
                        this.stage.level.setBlock(at, on ? wall : Blocks.AIR.defaultBlockState(), 2);
                     }
                  }
               }
            }
         }
      }

      // ------------------------------------------------------- the tilting spoon

      /** Where he sits: the bowl, on the cloth. */
      Vec3 seat() {
         return this.stage.world(GateC7Place.seesawX(this.stage.arrangement), 0.75, GateC7Place.SEESAWZ - 3.3);
      }

      void sits() {
         this.sat = true;
         if (this.spoon != null) {
            this.spoon.state(1);
            this.grip.state(1);
         }
      }

      /** He has got up. */
      void rises() {
         if (this.sat) {
            this.sat = false;
            this.spoon.state(0);
            this.grip.state(0);
         }
      }

      /** A hunter strikes the raised end: if he sits in the bowl he flies. */
      private void struck(ServerPlayer hunter) {
         if (!this.sat || !(this.stage.lord() instanceof GateC7Crumb crumb) || !crumb.isAlive()) {
            this.stage.sound(SoundEvents.CHAIN_HIT, GateC7Place.seesawX(this.stage.arrangement), 2, GateC7Place.SEESAWZ + 6, 1.0F, 1.2F);
            return;
         }
         this.sat = false;
         this.spoon.state(2);
         this.grip.state(2);
         this.stage.after(46, () -> {
            this.spoon.state(3);
            this.grip.state(3);
         });
         this.stage.after(66, () -> {
            if (!this.sat) {
               this.spoon.state(0);
               this.grip.state(0);
            }
         });
         crumb.thrown(hunter);
      }

      // ------------------------------------------------------- his fork

      void forkAt(double x, double y, double z, float yaw) {
         this.forkGone();
         this.fork = this.stage.prop("kingfork", x, y, z, yaw, 0);
      }

      void forkGone() {
         if (this.fork != null) {
            this.fork.discard();
            this.fork = null;
         }
      }

      // ------------------------------------------------------- waking

      /** Never more awake than the party is meant for: the rest of a roused group come as places fall free. */
      private void wakes() {
         GateStage s = this.stage;
         if (s.age % 5 != 0) {
            return;
         }
         if (s.clear != GateRoll.Clear.HOLD) {
            for (int group = 1; group <= 2; group++) {
               if (this.roused.contains(group)) {
                  continue;
               }
               List<FloorMob> all = s.group(group);
               boolean near = all.stream().anyMatch(m -> !m.asleep() || s.everyone().stream().anyMatch(p -> p.distanceToSqr(m) < WAKES * WAKES && Math.abs(p.getY() - m.getY()) < 4));
               if (near) {
                  this.roused.add(group);
               }
            }
            // if nobody comes to them they come
            this.idle = s.awake() == 0 && s.past(40) ? this.idle + 5 : 0;
            if (this.idle > 400) {
               this.idle = 0;
               for (int group = 1; group <= 2; group++) {
                  if (!this.roused.contains(group) && !s.down(group)) {
                     this.roused.add(group);
                     break;
                  }
               }
            }
         }
         int free = s.most() - s.awake();
         for (int group : this.roused) {
            for (FloorMob one : s.group(group)) {
               if (one.asleep() && free > 0) {
                  one.rouse();
                  free--;
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the fight

   private static void nibblers(GateStage stage, int group, double[]... at) {
      for (int i = 0, n = stage.count(at.length); i < n; i++) {
         double[] p = at[i % at.length];
         stage.add(group, NIBBLER.get(), p[0] + (i >= at.length ? 1.4 : 0), p[1], p[2] + (i >= at.length ? 1 : 0), i * 77);
      }
   }

   private static void some(GateStage stage, int group, EntityType<? extends FloorMob> type, float yaw, double[]... at) {
      for (int i = 0, n = stage.count(at.length); i < n; i++) {
         double[] p = at[i % at.length];
         FloorMob one = stage.add(group, type, p[0] + (i >= at.length ? 1.6 : 0), p[1], p[2], yaw);
         if (one instanceof GateC7Folk.Underling underling) {
            underling.dive();
         }
      }
   }

   private static void elites(GateStage stage, int group, double x, double y, double z, float yaw, double dx, double dz) {
      for (int i = 0, n = stage.elites(1); i < n; i++) {
         stage.add(group, CORKSCREW.get(), x + dx * i, y, z + dz * i, yaw);
      }
   }

   private static double[] at(double x, double y, double z) {
      return new double[] {x, y, z};
   }

   @Override
   protected void begin(GateStage stage) {
      Table t = of(stage);
      int arr = stage.arrangement, sx = GateC7Place.seesawX(arr);
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      stage.prop("hall", 0, 0, 0, 0, arr);
      stage.prop(stage.red ? "redflame" : "flame", 0, CANDLETOP, GateC7Place.CANDLEZ, 0, 0);
      t.slice = stage.prop("slice", 0, 0, 24, 0, 0);
      t.spoon = stage.prop("seesaw", sx, 0, GateC7Place.SEESAWZ, 0, 0);
      t.grip = stage.prop("grip", sx, 0, GateC7Place.SEESAWZ + 6.2, 0, 0, 2.6F, 4.4F, (prop, hunter) -> t.struck(hunter));
      stage.prop("setting", GateC7Place.GUESTX, 0, GateC7Place.GUESTZ, 0, 0, 2.6F, 1.5F, (prop, hunter) -> {
         if (prop.state() == 0) {
            prop.state(1);
            stage.sound(SoundEvents.GENERIC_DRINK, GateC7Place.GUESTX, 1, GateC7Place.GUESTZ, 1.0F, 1.0F);
            stage.find(hunter);
         }
      });
      if (hunt) {
         t.cover = stage.prop("cloche", 28, 0, -53, 0, 3);
      } else {
         t.cover = stage.prop("cloche", 0, 0, GateC7Place.DISHZ, 0, 0);
         t.wall(true);
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      boolean up = arr == 0;
      if (hunt) {
         if (up) {
            nibblers(stage, 1, at(-5, 0, 18), at(6, 0, 17), at(-7, 0, 29), at(8, 0, 28));
            some(stage, 1, STRAW.get(), 0, at(3, 0, 9));
            some(stage, 2, THIMBLE.get(), 270, at(-28, 10, 25));
            elites(stage, 2, -30, 10, 13, 0, 5, 1);
         } else {
            nibblers(stage, 1, at(-6, 0, 12), at(-5, 0, 32), at(6, 0, 28), at(9, 0, 16));
            some(stage, 1, STRAW.get(), 0, at(1, 0, 8));
            some(stage, 2, THIMBLE.get(), 0, at(26, 2, 26));
            elites(stage, 2, 23, 2, 19, 0, 5, 0);
         }
         return;
      }
      if (up) {
         nibblers(stage, 1, at(-5, 0, 18), at(6, 0, 17), at(-7, 0, 29), at(8, 0, 28));
         some(stage, 1, THIMBLE.get(), 0, at(0, 0, 15));
         some(stage, 1, STRAW.get(), 0, at(3, 0, 9));
         some(stage, 1, UNDERLING.get(), 0, at(-9, 0, 10));
         nibblers(stage, 2, at(-26, 10, 17), at(-24, 10, 28));
         some(stage, 2, THIMBLE.get(), 270, at(-28, 10, 19), at(-28, 10, 25));
         some(stage, 2, STRAW.get(), 270, at(-34, 10, 14), at(-33, 10, 29));
         some(stage, 2, UNDERLING.get(), 270, at(-32, 10, 22));
         elites(stage, 2, -30, 10, 13, 300, 5, 1);
      } else {
         nibblers(stage, 1, at(-6, 0, 12), at(-5, 0, 32), at(6, 0, 28), at(9, 0, 16));
         some(stage, 1, THIMBLE.get(), 0, at(-2, 0, 15), at(4, 0, 14));
         some(stage, 1, STRAW.get(), 0, at(1, 0, 8));
         some(stage, 1, UNDERLING.get(), 0, at(10, 0, 24));
         nibblers(stage, 2, at(21, 2, 33), at(27, 2, 33));
         some(stage, 2, THIMBLE.get(), 0, at(26, 2, 26));
         some(stage, 2, STRAW.get(), 0, at(27, 2, 12), at(29, 2, 11));
         some(stage, 2, UNDERLING.get(), 0, at(15, 0, 21));
         elites(stage, 2, 23, 2, 19, 0, 5, 0);
      }
   }

   static final int CANDLETOP = GateC7Place.CANDLEY;

   /** A hold: they come for the slice. The first wave shows one side, the later ones come from two. */
   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      Table t = of(stage);
      int g = stage.waveGroup();
      boolean up = stage.arrangement == 0;
      double ax = up ? -12 : 14, az = up ? 32 : 33, bx = up ? -8 : 10, bz = 7, s = up ? 1 : -1;
      float yaw = up ? 270 : 90;
      switch (wave) {
         case 1 -> {
            nibblers(stage, g, at(ax, 0, az), at(ax + s, 0, az + 1.6), at(ax - s, 0, az - 1.6), at(ax + 2 * s, 0, az));
            some(stage, g, STRAW.get(), yaw, at(ax - s, 0, az + 2));
         }
         case 2 -> {
            some(stage, g, THIMBLE.get(), yaw, at(ax, 0, az), at(ax, 0, az + 2));
            some(stage, g, STRAW.get(), 0, at(bx, 0, bz), at(bx + 2 * s, 0, bz));
            nibblers(stage, g, at(bx + s, 0, bz + 1.5));
         }
         case 3 -> {
            some(stage, g, UNDERLING.get(), 0, at(bx, 0, bz));
            nibblers(stage, g, at(ax, 0, az), at(ax + s, 0, az + 1.6), at(bx + 2 * s, 0, bz), at(bx + 3 * s, 0, bz + 1));
         }
         case 4 -> {
            elites(stage, g, bx, 0, bz, 0, 5 * s, 0);
            some(stage, g, THIMBLE.get(), yaw, at(ax, 0, az));
            some(stage, g, STRAW.get(), yaw, at(ax - s, 0, az + 1.6), at(ax - s, 0, az - 1.6));
         }
         default -> {
            elites(stage, g, ax, 0, az, yaw, 0, -5);
            some(stage, g, UNDERLING.get(), 0, at(bx, 0, bz), at(bx + 3 * s, 0, bz));
            nibblers(stage, g, at(bx + s, 0, bz + 1.5), at(ax + 2 * s, 0, az + 1));
         }
      }
      t.roused.add(g);
      stage.sound(SoundEvents.FOX_SCREECH, up || wave != 1 ? ax : bx, 1, az, 3.0F, 1.3F);
   }

   /** The last one is down: far over the crack the cover rattles. */
   @Override
   protected void opened(GateStage stage) {
      this.rattle(stage);
   }

   private void rattle(GateStage stage) {
      Table t = of(stage);
      if (t.cover != null && stage.lord() == null) {
         t.cover.state(1);
         stage.memory.put("rattled", stage.age);
         stage.sound(SoundEvents.CHAIN_HIT, 0, 3, GateC7Place.DISHZ, 7.0F, 0.6F);
         stage.after(6, () -> stage.sound(SoundEvents.ANVIL_LAND, 0, 3, GateC7Place.DISHZ, 4.0F, 1.5F));
         stage.after(16, () -> stage.sound(SoundEvents.CHAIN_HIT, 0, 3, GateC7Place.DISHZ, 5.0F, 0.8F));
      }
   }

   @Override
   protected void lord(GateStage stage) {
      Table t = of(stage);
      if (stage.clear == GateRoll.Clear.HOLD) {
         GateC7Crumb crumb = stage.lord(CRUMB.get(), 0, -7, 2, 0);
         if (crumb != null) {
            crumb.climb();
         }
         return;
      }
      if (stage.clear == GateRoll.Clear.PURGE) {
         t.wall(false);
         if (t.cover != null) {
            t.cover.state(2);
            t.cover.passing(80);
         }
         stage.sound(SoundEvents.BELL_BLOCK, 0, 6, GateC7Place.DISHZ, 5.0F, 0.6F);
         stage.sound(SoundEvents.BEACON_ACTIVATE, 0, 20, GateC7Place.DISHZ, 4.0F, 0.5F);
      }
      stage.lord(CRUMB.get(), 0, 0, GateC7Place.DISHZ, 0);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      if (stage.clear == GateRoll.Clear.HUNT && phase == 2 && stage.lord() != null) {
         // home to the dish, and the hunters after him
         Vec3 was = stage.lord().position();
         stage.level.sendParticles(ParticleTypes.LARGE_SMOKE, was.x, was.y + 1.5, was.z, 40, 1, 1, 1, 0.02);
         stage.move(stage.lord(), 0, 0, GateC7Place.DISHZ);
      }
   }

   @Override
   protected void tick(GateStage stage) {
      Table t = of(stage);
      if (stage.won) {
         return;
      }
      if (stage.lord() == null || stage.lord().isAlive()) {
         t.breathe();
      }
      t.wakes();
      if (stage.lord() != null && stage.lord().isAlive()) {
         stage.memory.put("lx", (int)Math.round(stage.x(stage.lord().getX())));
         stage.memory.put("lz", (int)Math.round(stage.z(stage.lord().getZ())));
      } else if (stage.lord() == null && stage.memory.containsKey("rattled") && stage.age - stage.memory.get("rattled") > 260) {
         this.rattle(stage);
      }
      if (stage.clear == GateRoll.Clear.HOLD && t.slice != null && stage.age % 5 == 0) {
         int gone = 4 - (int)Math.ceil(stage.anchor() / 25.0);
         if (gone != t.slice.state()) {
            t.slice.state(gone);
            stage.sound(SoundEvents.GENERIC_EAT, 0, 1, 24, 2.0F, 0.7F);
            stage.sound(SoundEvents.CAKE_ADD_CANDLE, 0, 1, 24, 2.0F, 0.5F);
         }
      }
      this.air(stage);
   }

   /** Small feet at the edge of the light; the candle spits; dust in the light. */
   private void air(GateStage stage) {
      var random = stage.level.random;
      if (random.nextInt(140) == 0 && !stage.everyone().isEmpty()) {
         ServerPlayer one = stage.everyone().get(random.nextInt(stage.everyone().size()));
         double a = random.nextDouble() * Math.PI * 2;
         for (int i = 0; i < 5; i++) {
            double b = a + i * 0.08;
            stage.after(1 + i * 3, () -> stage.level.playSound(null, one.getX() + Math.cos(b) * 13, one.getY(), one.getZ() + Math.sin(b) * 13, SoundEvents.WOOL_STEP, SoundSource.AMBIENT, 0.7F, 1.8F));
         }
      }
      if (random.nextInt(110) == 0) {
         stage.sound(SoundEvents.CANDLE_AMBIENT, 0, CANDLETOP, GateC7Place.CANDLEZ, 5.0F, 0.6F);
         Vec3 drip = stage.world(random.nextInt(9) - 4, 38, GateC7Place.CANDLEZ + 6.5);
         stage.level.sendParticles(ParticleTypes.FALLING_HONEY, drip.x, drip.y, drip.z, 1, 0, 0, 0, 0);
      }
      if (stage.age % 8 == 0) {
         for (ServerPlayer player : stage.everyone()) {
            stage.level.sendParticles(player, ParticleTypes.WHITE_ASH, false, player.getX(), player.getY() + 4, player.getZ(), 3, 9, 3, 9, 0);
         }
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 340;
   }

   /** The ring rolls and lies still. Somebody blows out the candle, takes what was theirs, and goes. */
   @Override
   protected void ending(GateStage stage, int t) {
      Table table = of(stage);
      boolean hold = stage.clear == GateRoll.Clear.HOLD;
      double rx = hold ? 7 : 0, rz = hold ? 17 : -21;
      int chair = GateC7Place.CANDLEZ - 26;
      if (t == 0) {
         table.flame(STEADY);
         table.forkGone();
         table.wall(false);
         for (FloorMob one : List.copyOf(stage.level.getEntitiesOfClass(FloorMob.class, new net.minecraft.world.phys.AABB(stage.middle).inflate(110), m -> m.isAlive() && m != stage.lord()))) {
            stage.level.sendParticles(ParticleTypes.POOF, one.getX(), one.getY() + 0.5, one.getZ(), 8, 0.3, 0.3, 0.3, 0.02);
            one.discard();
         }
      }
      if (t == 20) {
         table.ring = stage.prop("ring", rx, 0, rz, 0, 1);
         stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, rx, 1, rz, 3.0F, 0.6F);
      }
      if (t > 20 && t < 72 && t % 9 == 0) {
         stage.sound(SoundEvents.CHAIN_STEP, rx, 1, rz, 1.6F, 1.6F);
      }
      if (t == 72 && table.ring != null) {
         table.ring.state(2);
      }
      if (t >= 72 && t < 118) {
         // faster and faster, and softer
         int k = t - 72, every = Math.max(1, 8 - k / 6);
         if (k % every == 0) {
            stage.sound(SoundEvents.AMETHYST_BLOCK_HIT, rx, 0, rz, 1.8F - k * 0.03F, 1.2F + k * 0.015F);
         }
      }
      if (t == 122) {
         stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 0, 20, chair, 9.0F, 0.5F);
      }
      if (t == 130) {
         table.flame(LEAN);
         stage.sound(SoundEvents.BREEZE_INHALE, 0, 44, chair, 10.0F, 0.5F);
         stage.sound(SoundEvents.PLAYER_BREATH, 0, 44, chair, 10.0F, 0.5F);
      }
      if (t == 150) {
         stage.sound(SoundEvents.BREEZE_INHALE, 0, 44, chair, 9.0F, 0.6F);
      }
      if (t == 170) {
         table.flame(STILL);
      }
      if (t == 180) {
         table.flame(DARK);
         stage.sound(SoundEvents.BREEZE_SHOOT, 0, 44, chair + 20, 10.0F, 0.5F);
         stage.sound(SoundEvents.CANDLE_EXTINGUISH, 0, 44, GateC7Place.CANDLEZ, 10.0F, 0.5F);
         this.snuff(stage);
         for (ServerPlayer player : stage.watchers()) {
            stage.level.sendParticles(player, ParticleTypes.POOF, true, player.getX(), player.getY() + 0.3, player.getZ() - 5, 24, 6, 0.1, 3, 0.02);
         }
      }
      if (t == 204) {
         stage.sound(SoundEvents.LADDER_STEP, 0, 10, chair, 10.0F, 0.5F);
         stage.sound(SoundEvents.WOODEN_TRAPDOOR_OPEN, 0, 10, chair, 9.0F, 0.5F);
      }
      if (t == 226) {
         // a small clink of gold on silver
         if (table.ring != null) {
            table.ring.discard();
            table.ring = null;
         }
         stage.sound(SoundEvents.AMETHYST_BLOCK_HIT, rx, 1, rz, 2.4F, 1.7F);
      }
      if (t == 236) {
         table.flame(WINDOW);
      }
      if (t >= 256 && t < 330 && (t - 256) % 15 == 0) {
         int k = (t - 256) / 15;
         stage.sound(SoundEvents.RAVAGER_STEP, -20 - k * 12, -20, chair + k * 4, 9.0F - k * 1.5F, 0.5F);
         stage.sound(SoundEvents.CHAIN_PLACE, 39, 24, -53, 1.6F - k * 0.3F, 1.9F);
      }
      if (t == 334) {
         stage.sound(SoundEvents.WOODEN_DOOR_CLOSE, -90, -10, chair + 20, 6.0F, 0.5F);
      }
   }

   /** The five on the cake go out with it. */
   private void snuff(GateStage stage) {
      for (int[] at : GateC7Place.CANDLES) {
         BlockPos pos = stage.middle.offset(at[0], GateC7Place.CAKEH + 8, at[1]);
         BlockState state = stage.level.getBlockState(pos);
         if (state.getBlock() instanceof CandleBlock) {
            stage.level.setBlock(pos, state.setValue(CandleBlock.LIT, false), 2);
         }
         stage.level.sendParticles(ParticleTypes.SMOKE, pos.getX() + 0.5, pos.getY() + 0.8, pos.getZ() + 0.5, 6, 0.1, 0.2, 0.1, 0.01);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      TABLES.remove(stage);
   }

   // ---------------------------------------------------------------- its stone in the world

   @Override
   public List<Block> stone() {
      return GateC7Place.stone();
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.WAX_ON;
   }

   /** Candles at its feet, as on a cake, and a gold setting with a clear stone over the crown: it is a ring too. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int high = (int)Math.ceil(ring * 2.0), out = (int)Math.ceil(ring) + 1;
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < 3; k++) {
            BlockPos at = foot.offset(-2 - k % 2, 0, side * (2 + k * 2));
            for (int y = 0; y < 2 - k % 2; y++) {
               set(level, at.above(y), (y + k) % 2 == 0 ? Blocks.PINK_CONCRETE.defaultBlockState() : Blocks.WHITE_CONCRETE.defaultBlockState());
            }
            set(level, at.above(2 - k % 2), Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.LIT, true).setValue(CandleBlock.CANDLES, 1 + k));
         }
         set(level, foot.offset(2, 0, side * out), Blocks.CAKE.defaultBlockState());
      }
      for (int dz = -1; dz <= 1; dz++) {
         set(level, foot.offset(0, high + 2, dz), Blocks.GOLD_BLOCK.defaultBlockState());
         set(level, foot.offset(1, high + 2, dz), Blocks.GOLD_BLOCK.defaultBlockState());
      }
      set(level, foot.offset(0, high + 3, 0), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState());
      set(level, foot.offset(1, high + 3, 0), Blocks.LIGHT_BLUE_STAINED_GLASS.defaultBlockState());
   }

   private static void set(ServerLevel level, BlockPos at, BlockState state) {
      if (level.getBlockState(at).canBeReplaced()) {
         level.setBlock(at, state, 2);
      }
   }

   /** Now and then somebody breathes in there, and what leaks out is drawn back. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      long beat = Math.floorMod(now, 500L);
      if (beat < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.PLAYER_BREATH, SoundSource.HOSTILE, 1.0F, 0.5F);
      }
      if (beat > 24 && beat < 60) {
         level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 3, 0.3, ring * 0.4, ring * 0.4, 0.01);
      } else {
         level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y + ring * 0.3, at.z, 1, 0.3, ring * 0.3, ring * 0.4, 0.0);
      }
   }
}
