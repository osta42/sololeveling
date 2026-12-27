package com.sololeveling;

import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate a1, The Last Charge (docs/gates/a1-last-charge.md): two dead armies that fence in their sleep under a black sun, and
 * the Marshal whom nobody ever relieved. The ground is in {@link GateA1Field}, what is carved in {@link GateA1Shapes}, what
 * happens during one fight in {@link GateA1Run}.
 */
public final class GateA1 extends GatePlan {
   private static DeferredHolder<EntityType<?>, EntityType<GateA1Soldier.Standfast>> standfast;
   private static DeferredHolder<EntityType<?>, EntityType<GateA1Soldier.Unhorser>> unhorser;
   private static DeferredHolder<EntityType<?>, EntityType<GateA1Soldier.Fletcher>> fletcher;
   private static DeferredHolder<EntityType<?>, EntityType<GateA1Soldier.Lancer>> lancer;
   private static DeferredHolder<EntityType<?>, EntityType<GateA1Soldier.Bearer>> bearer;
   private static DeferredHolder<EntityType<?>, EntityType<GateA1Lord>> marshal;
   /** The side way, and the guest of a red gate: neither counts for the way to the Lord. */
   private static final int ASIDE = 6, GUEST = 7;
   private static final BlockPos GRAVE = new BlockPos(0, 0, -12);
   /** The ending: when the light comes over the hill, from where, and how far it goes in a tick. The art asks too. */
   public static final int DAWN = 100;
   public static final double LIGHT_FROM = -92, LIGHT_RUNS = 2.2;

   public GateA1() {
      super("a1", 0xE0582A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:red_banner", 8, 16), GateSpoils.e("minecraft:spectral_arrow", 48, 64));
   }

   static EntityType<GateA1Soldier.Standfast> standfast() {
      return standfast.get();
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-80, -12, -96, 80, 70, 80);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 5, 72);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -22);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(arrangement == 0 ? -12 : 12, 0, 46);
   }

   @Override
   public BlockPos chest() {
      return GRAVE;
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear) {
      return clear == GateRoll.Clear.HOLD ? new BlockPos(0, 0, 41) : GRAVE;
   }

   @Override
   public double lordReach() {
      return 24.0;
   }

   @Override
   public int fallBelow() {
      return -12;
   }

   @Override
   public int sight() {
      return 12;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateA1Field.build(canvas, arrangement);
   }

   /** The bank round the Killing Ground stays: a wave comes over it and nobody else does. */
   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      double far = Math.hypot(place.getX(), place.getZ() + 22);
      return far < 29 || far > 37 || place.getY() < -1;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.MUD_BRICKS, Blocks.PACKED_MUD, Blocks.DARK_OAK_LOG);
   }

   @Override
   public ParticleOptions leak() {
      return new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.RED_WOOL.defaultBlockState());
   }

   // ---------------------------------------------------------------- shapes

   @Override
   protected void shape(String name, SculptProps s) {
      GateA1Shapes.make(name, s);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "colours", "press", "ranks", "square", "shieldwall", "wave", "towers", "engine", "wagon", "bonfire", "hedge", "beacon", "courier", "arrow", "standard_red",
         "standard_slate", "standfast_red", "standfast_slate", "unhorser_red", "unhorser_slate", "fletcher_red", "fletcher_slate", "bearer_red", "bearer_slate", "lancer", "marshal_mounted",
         "marshal_foot", "horse");
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "colours", "ranks", "wave", "towers", "engine" -> 200.0;
         case "marshal_mounted", "marshal_foot", "square", "horse" -> 40.0;
         default -> 24.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("road", 0, 5.5, 72, 180, -4), new View("fencers", 1, 0.5, 50, 110, 4), new View("camp", 24, 0.5, 34, 60, 2), new View("ditch", -47, -3, 46, 105, 4),
         new View("engine", 60, 0.5, 51, 180, -6), new View("press", 0, 0.5, 30, 180, 2), new View("ground", 0, 0.5, 4, 180, -6), new View("redoubt", -60, 0.5, 11, 180, -4),
         new View("high", 70, 44, 74, 142, 26), new View("standfast", 0, 0.5, 0, 180, 0, 14, "standfast", GateA1Soldier.Standfast.THRUST),
         new View("unhorser", 0, 0.5, 0, 180, 0, 16, "unhorser", GateA1Soldier.Unhorser.DRAG), new View("fletcher", 0, 0.5, 0, 180, 0, 12, "fletcher", GateA1Soldier.Fletcher.LOOSE),
         new View("lancer", 0, 0.5, 0, 180, -8, 22, "lancer", GateA1Soldier.Lancer.CHARGE), new View("bearer", 0, 0.5, 0, 180, -8, 18, "bearer", GateA1Soldier.Bearer.SWEEP),
         new View("ride", 0, 0.5, -2, 180, -24, 28, "marshal", GateA1Lord.RIDE), new View("sweep", 0, 0.5, -2, 180, -24, 20, "marshal", GateA1Lord.SWEEP),
         new View("rear", 0, 0.5, -2, 180, -24, 20, "marshal", GateA1Lord.REAR));
   }

   private static double[][] banners;

   /** Where the banners stand, for the art that lets them drop: x, foot, z, height of the cloth. Null for a number without one. */
   public static double[][] banners() {
      if (banners == null) {
         double[][] all = new double[GateA1Shapes.banners()][];
         for (int i = 0; i < all.length; i++) {
            all[i] = GateA1Shapes.banner(i);
         }
         banners = all;
      }
      return banners;
   }

   /** The ground, for what gallops over it. */
   public static double ground(double x, double z) {
      return GateA1Field.smooth(x, z);
   }

   /** The wave: where it is so many ticks after it was called, and how far a side of the Square stands from its middle. */
   public static double front(int field, float since) {
      return GateA1Run.start(field) + Math.max(0.0F, since - GateA1Run.THUNDER) * GateA1Run.RUNS;
   }

   public static double half(float since, boolean small) {
      return GateA1Run.half(since, small);
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      standfast = FloorMob.type("ga1", "standfast", GateA1Soldier.Standfast::new, 0.9F, 2.3F);
      unhorser = FloorMob.type("ga1", "unhorser", GateA1Soldier.Unhorser::new, 0.8F, 2.1F);
      fletcher = FloorMob.type("ga1", "fletcher", GateA1Soldier.Fletcher::new, 0.8F, 2.2F);
      lancer = FloorMob.type("ga1", "lancer", GateA1Soldier.Lancer::new, 1.6F, 3.2F);
      bearer = FloorMob.type("ga1", "bearer", GateA1Soldier.Bearer::new, 1.2F, 2.9F);
      marshal = FloorMob.type("ga1", "marshal", GateA1Lord::new, 2.8F, 8.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(standfast.get(), FloorMob.stats(1.2, 1.0, 0.22).build());
      event.put(unhorser.get(), FloorMob.stats(0.8, 0.9, 0.31).build());
      event.put(fletcher.get(), FloorMob.stats(0.6, 0.9, 0.25).build());
      event.put(lancer.get(), FloorMob.stats(4.0, 1.3, 0.32).build());
      event.put(bearer.get(), FloorMob.stats(4.0, 1.1, 0.22).build());
      event.put(marshal.get(), GateLord.lord(Rank.A, 1.6, 0.30).build());
   }

   @Override
   public int enemies() {
      return 24;
   }

   @Override
   public int areas() {
      return 5;
   }

   // ---------------------------------------------------------------- the beginning

   @Override
   protected void begin(GateStage stage) {
      GateA1Run run = GateA1Run.of(stage);
      boolean purge = stage.clear == GateRoll.Clear.PURGE, hold = stage.clear == GateRoll.Clear.HOLD;
      int s = stage.arrangement == 0 ? -1 : 1;
      stage.prop("hall", 0, 0, 0, 0, 0);
      run.colours = stage.prop("colours", 0, 0, 0, 0, 0);
      run.towers = stage.prop("towers", 0, 0, 0, 0, 0);
      run.ranks = stage.prop("ranks", 0, 0, 0, 0, 0);
      run.press = stage.prop("press", 0, 0, 21, 0, 0);
      stage.prop("engine", 0, 0, 0, 0, 0);
      stage.prop("wagon", s * 26, 0, 42, 0, 0);
      stage.prop("wagon", s * 30, 0, 50, 180, 0);
      stage.prop("bonfire", -s * 27, 0, 46, 0, 0);
      stage.prop("bonfire", -s * 15, 0, 44, 40, 0);
      run.hedge(-14, -10, false);
      run.hedge(14, -10, false);
      run.hedge(0, -29, false);
      if (!purge) {
         run.hedge(-22, 40, true);
         run.hedge(22, 52, true);
      }
      this.courier(stage, run);
      if (purge) {
         run.vigil = stage.prop("marshal_mounted", 0, 0, -40, 180, 0);
         run.walls.add(stage.prop("shieldwall", 0, 0, 12.6, 0, 0));
         run.walls.add(stage.prop("shieldwall", -34.4, 0, -22, 90, 0).size(0.86F));
         run.walls.add(stage.prop("shieldwall", 34.4, 0, -22, -90, 0).size(0.86F));
         run.wagons.add(stage.prop("wagon", -2.8, 0, 32, 0, 0));
         run.wagons.add(stage.prop("wagon", 2.8, 0, 32, 0, 0));
         this.gates(run, true);
      }
      if (hold) {
         BlockPos at = this.anchor(stage.arrangement);
         run.beacon = stage.prop("beacon", at.getX(), 0, at.getZ(), 0, 100);
      } else {
         this.first(stage, run);
         this.across(stage, run, 3, stage.arrangement == 0);
         this.crossing(stage, run, -s);
         if (purge) {
            this.wagons(stage, run, s);
            this.redoubt(stage, run, s * 60);
            this.aside(stage, run, stage.arrangement == 1);
         }
      }
      if (stage.red) {
         this.guest(stage, run, -s * 60);
      }
   }

   /** The three gates of the purge that open together, and the Camp's. */
   private void gates(GateA1Run run, boolean shut) {
      run.barrier(-5, 0, 10, 5, 9, 11, shut);
      run.barrier(-33, 0, -26, -32, 9, -18, shut);
      run.barrier(32, 0, -26, 33, 9, -18, shut);
      run.barrier(-5, 0, 32, 5, 7, 32, shut);
   }

   /** He sits against his horse off the side way, and has carried the order for a hundred years. */
   private void courier(GateStage stage, GateA1Run run) {
      double x = stage.arrangement == 0 ? 70 : -72, z = stage.arrangement == 0 ? 53 : 40, y = GateA1Field.height(x, z);
      run.courier = stage.prop("courier", x, y, z, stage.arrangement == 0 ? 120 : -90, 0, 1.4F, 1.4F, (man, hunter) -> {
         if (man.state() != 0) {
            return;
         }
         man.state(1);
         stage.memory.put("order", 1);
         stage.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, x, y + 1, z, 1.0F, 0.7F);
         stage.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), x, y + 1, z, 0.8F, 0.6F);
         stage.find(hunter);
      });
   }

   // ---------------------------------------------------------------- who stands where

   private static float towards(double x, double z, double tx, double tz) {
      return (float)Math.toDegrees(Math.atan2(tz - z, tx - x)) - 90.0F;
   }

   /** Two who fence with each other in their sleep: the red one first. {@code turn} is the way from the first to the second, 0 to the east. */
   private void pair(GateA1Run run, int group, EntityType<? extends GateA1Soldier> red, EntityType<? extends GateA1Soldier> slate, double x, double y, double z, double turn) {
      double a = Math.toRadians(turn), dx = Math.cos(a) * 1.6, dz = Math.sin(a) * 1.6;
      GateA1Soldier one = run.add(group, red, x - dx, y, z - dz, towards(0, 0, dx, dz), false), two = run.add(group, slate, x + dx, y, z + dz, towards(dx, dz, 0, 0), true);
      if (one != null) {
         one.fencing(false);
      }
      if (two != null) {
         two.fencing(true);
      }
   }

   /** Group 1, about the first fire: the rule of the two armies is seen here before it is needed. */
   private void first(GateStage stage, GateA1Run run) {
      double[][] at = {{-4.5, 50, 20}, {4, 52.6, -15}, {-8.5, 46, 75}, {9.5, 48, 100}, {0, 42.5, 0}};
      for (int i = 0; i < Math.min(at.length, stage.count(2)); i++) {
         this.pair(run, 1, standfast.get(), unhorser.get(), at[i][0], 0, at[i][1], at[i][2]);
      }
   }

   /** Group 2: bows on the wagons, and shields that have marched at them for ever. */
   private void wagons(GateStage stage, GateA1Run run, int s) {
      double[][] bows = {{26, 2, 42}, {30, 2, 50}, {32.5, 0, 45.6}, {33, 0, 47.4}}, shields = {{20.6, 0, 43}, {24.4, 0, 49.6}, {21, 0, 47}, {23, 0, 52.4}};
      for (int i = 0; i < Math.min(4, stage.count(2)); i++) {
         run.add(2, fletcher.get(), s * bows[i][0], bows[i][1], bows[i][2], towards(s * bows[i][0], bows[i][2], 0, 47), true);
         run.add(2, standfast.get(), s * shields[i][0], 0, shields[i][2], towards(0, 0, s, 0), false);
      }
   }

   /** Group 3 (and, on the other side, those of the side way): in the ditch, or in the engine's rooms. */
   private void across(GateStage stage, GateA1Run run, int group, boolean ditch) {
      int more = stage.count(2) - 2;
      if (ditch) {
         this.pair(run, group, unhorser.get(), unhorser.get(), -60, -3.4, 36.44, -24);
         double[][] at = {{-64, 26.8}, {-54, 30.5}, {-56, 29.8}};
         for (int i = 0; i <= Math.min(2, more); i++) {
            run.add(group, unhorser.get(), at[i][0], -3.4, at[i][1], -90, i % 2 == 0);
         }
         run.add(group, fletcher.get(), -60, 1, 32.4, -70, false);
         if (more > 0) {
            run.add(group, fletcher.get(), -62, 1, 32.5, -70, false);
         }
      } else {
         this.pair(run, group, unhorser.get(), unhorser.get(), 60, 0, 42, 0);
         double[][] at = {{62, 34}, {58, 26}, {63, 26}};
         for (int i = 0; i <= Math.min(2, more); i++) {
            run.add(group, unhorser.get(), at[i][0], 0, at[i][1], 0, i % 2 == 0);
         }
         run.add(group, fletcher.get(), 60, 0, 18, 0, false);
         if (more > 0) {
            run.add(group, fletcher.get(), 58, 0, 18.6, 0, false);
         }
      }
   }

   /** Group 6, in whichever of the two the way does not lead through. */
   private void aside(GateStage stage, GateA1Run run, boolean ditch) {
      double[][] at = ditch ? new double[][] {{-60, 36.44}, {-64, 26.8}, {-54, 30.5}, {-66, 26}} : new double[][] {{60, 36}, {60, 24}, {58, 42}, {62, 28}};
      for (int i = 0; i < Math.min(4, stage.count(2)); i++) {
         run.add(ASIDE, unhorser.get(), at[i][0], ditch ? -3.4 : 0, at[i][1], ditch ? -90 : 0, false);
      }
      run.add(ASIDE, fletcher.get(), ditch ? -60 : 60, ditch ? 1 : 0, ditch ? 32.4 : 18, ditch ? -70 : 0, true);
   }

   /** Group 4: one army, well led. */
   private void redoubt(GateStage stage, GateA1Run run, int x) {
      for (int i = 0; i < stage.elites(1); i++) {
         run.add(4, bearer.get(), x + (i == 0 ? 0 : i % 2 == 0 ? -4.5 : 4.5), 0, -3.5, 0, true);
      }
      double[][] shields = {{-2.6, 5}, {2.6, 5}, {-5.4, 4.4}, {5.4, 4.4}};
      for (int i = 0; i < Math.min(4, stage.count(2)); i++) {
         run.add(4, standfast.get(), x + shields[i][0], 0, shields[i][1], 0, true);
      }
      for (int i = 0; i < stage.count(1); i++) {
         run.add(4, fletcher.get(), x + (i == 0 ? -2.4 : 2.4), 0, -6.4, 0, true);
      }
   }

   /** Group 5: horse against line, on {@code s} side of the Press. */
   private void crossing(GateStage stage, GateA1Run run, int s) {
      for (int i = 0; i < stage.elites(1); i++) {
         run.add(5, lancer.get(), s * 23, 0, i == 0 ? 20 : i % 2 == 0 ? 14.6 : 25.4, towards(0, 0, -s, 0), false);
      }
      double[][] shields = {{13, 18.6}, {13, 21.4}, {13, 15.8}, {13, 24.2}};
      for (int i = 0; i < Math.min(4, stage.count(2)); i++) {
         run.add(5, standfast.get(), s * shields[i][0], 0, shields[i][1], towards(0, 0, s, 0), true);
      }
      for (int i = 0; i < stage.count(1); i++) {
         run.add(5, unhorser.get(), s * (15 + 2 * i), 0, 27, towards(0, 0, s, -1), true);
         run.add(5, fletcher.get(), s * (25.6 - 2 * i), 0, 15.4 - i, towards(0, 0, -s, 0), false);
      }
   }

   /** A red gate has a guest, in the round fort of the side way. */
   private void guest(GateStage stage, GateA1Run run, int x) {
      run.guest = stage.pack("mowziesmobs:ferrous_wroughtnaut", x, 0, -4.5, 0);
      if (run.guest == null) {
         run.add(GUEST, lancer.get(), x, 0, -4, 0, false);
         run.add(GUEST, standfast.get(), x - 3, 0, -2, 0, true);
         run.add(GUEST, standfast.get(), x + 3, 0, -2, 0, true);
      }
   }

   // ---------------------------------------------------------------- a hold

   /** So many of a kind, from one of the Camp's three gates: 0 north, 1 west, 2 east. They come one by one while there is room. */
   private void come(GateStage stage, GateA1Run run, EntityType<? extends GateA1Soldier> type, int many, boolean slate, int... gates) {
      int group = stage.waveGroup();
      for (int i = 0; i < many; i++) {
         int gate = gates[i % gates.length], n = i;
         Supplier<FloorMob> one = () -> {
            RandomSource r = stage.level.getRandom();
            double x = gate == 0 ? (n % 2 == 0 ? -1 : 1) * (9.5 + r.nextDouble() * 3) : (gate == 1 ? -1 : 1) * (46 + r.nextDouble() * 1.5), z = gate == 0 ? 15 + r.nextDouble() * 2 : 44.5 + r.nextDouble() * 3;
            return run.add(group, type, x, GateA1Field.height(x, z) + 0.6, z, gate == 0 ? 0 : towards(x, z, 0, 46), slate);
         };
         run.call(one);
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateA1Run run = GateA1Run.of(stage);
      int side = stage.arrangement == 0 ? 1 : 2;
      stage.sound(SoundEvents.RAID_HORN.value(), wave == 1 || wave == 4 ? 0 : side == 1 ? -50 : 50, 4, wave == 1 || wave == 4 ? 16 : 46, 4.0F, 0.7F);
      switch (wave) {
         case 1 -> {
            this.come(stage, run, standfast.get(), stage.count(3), false, 0);
            this.come(stage, run, fletcher.get(), stage.count(1), false, 0);
         }
         case 2 -> {
            this.come(stage, run, unhorser.get(), stage.count(2), true, 1, 2);
            this.come(stage, run, unhorser.get(), stage.count(2), false, 2, 1);
            this.come(stage, run, fletcher.get(), stage.count(1), true, side);
         }
         case 3 -> {
            this.come(stage, run, lancer.get(), stage.elites(1), false, side);
            this.come(stage, run, standfast.get(), stage.count(3), true, side);
            this.come(stage, run, fletcher.get(), stage.count(1), true, side);
         }
         case 4 -> {
            this.come(stage, run, bearer.get(), stage.elites(1), true, 0);
            this.come(stage, run, standfast.get(), stage.count(2), true, 0);
            this.come(stage, run, unhorser.get(), stage.count(1), false, 0);
         }
         case 5 -> {
            this.come(stage, run, lancer.get(), stage.elites(1), false, 3 - side);
            this.come(stage, run, bearer.get(), stage.elites(1), false, 0);
            this.come(stage, run, unhorser.get(), stage.count(2), true, 1, 2);
            this.come(stage, run, standfast.get(), stage.count(1), false, 0);
            this.come(stage, run, fletcher.get(), stage.count(1), true, side);
         }
         default -> {
            this.come(stage, run, lancer.get(), stage.elites(2), false, 1, 2);
            this.come(stage, run, standfast.get(), stage.count(2), true, 0);
            this.come(stage, run, fletcher.get(), stage.count(1), false, 0);
         }
      }
   }

   // ---------------------------------------------------------------- the way opens, and he rises

   @Override
   protected void cleared(GateStage stage, int group) {
      if (group < 5) {
         stage.sound(SoundEvents.BELL_RESONATE, 0, 8, -30, 3.0F, 0.5F);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      GateA1Run run = GateA1Run.of(stage);
      run.press.state(1);
      stage.after(20, () -> {
         run.walls.forEach(wall -> wall.state(1));
         for (int i = 0; i < run.wagons.size(); i++) {
            run.wagons.get(i).state(1 + i);
         }
         stage.sound(SoundEvents.SHIELD_BLOCK, 0, 1, 12, 5.0F, 0.5F);
         stage.sound(SoundEvents.SHIELD_BLOCK, -33, 1, -22, 4.0F, 0.5F);
         stage.sound(SoundEvents.SHIELD_BLOCK, 33, 1, -22, 4.0F, 0.5F);
         stage.sound(SoundEvents.CHAIN_FALL, 0, 1, 32, 4.0F, 0.5F);
      });
      stage.after(50, () -> this.gates(run, false));
   }

   @Override
   protected void lord(GateStage stage) {
      GateA1Run run = GateA1Run.of(stage);
      if (run.vigil != null) {
         run.vigil.discard();
         run.vigil = null;
      }
      switch (stage.clear) {
         case PURGE -> stage.lord(marshal.get(), 0, 0, -40, 180);
         case HUNT -> stage.lord(marshal.get(), 0, 0, -36, 180);
         case HOLD -> stage.lord(marshal.get(), 0, 0, 27, 0);
      }
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateA1Run run = GateA1Run.of(stage);
      run.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 5 == 0) {
         if (stage.clear != GateRoll.Clear.HOLD) {
            this.wakes(stage, run);
         } else if (stage.red) {
            this.wakes(stage, run, GUEST, this.seen(stage, GUEST, 11));
         }
         this.ranks(stage, run);
      }
      this.clock(stage, run);
      this.sounds(stage, run);
      if (run.beacon != null && stage.age % 10 == 0) {
         int left = stage.anchor();
         if (Math.abs(left - run.beacon.state()) >= 4 || left < 4 && run.beacon.state() != left) {
            run.beacon.state(left);
         }
         if (left < 34 && stage.age % 20 == 0) {
            BlockPos at = this.anchor(stage.arrangement);
            stage.sound(SoundEvents.BELL_RESONATE, at.getX(), 3, at.getZ(), 1.6F, 1.7F);
            Vec3 p = stage.world(at.getX(), 3.4, at.getZ());
            stage.level.sendParticles(ParticleTypes.LAVA, p.x, p.y, p.z, 3, 0.3, 0.2, 0.3, 0.0);
         }
      }
      if (stage.age % 3 == 0) {
         // ash, and now and then a spark, about each hunter
         RandomSource r = stage.level.getRandom();
         for (ServerPlayer p : stage.watchers()) {
            for (int i = 0; i < 3; i++) {
               stage.level.sendParticles(p, r.nextInt(14) == 0 ? ParticleTypes.SMALL_FLAME : r.nextInt(3) == 0 ? ParticleTypes.WHITE_ASH : ParticleTypes.ASH, false, p.getX() + r.nextGaussian() * 9, p.getY() + 1 + r.nextDouble() * 7,
                  p.getZ() + r.nextGaussian() * 9, 1, 0.0, 0.0, 0.0, 0.01);
            }
         }
      }
   }

   /** A hunter is so near to one of this group that they must have been seen. */
   private boolean seen(GateStage stage, int group, double reach) {
      List<FloorMob> all = stage.group(group);
      for (ServerPlayer p : stage.hunters()) {
         for (FloorMob mob : all) {
            if (mob.distanceToSqr(p) < reach * reach) {
               return true;
            }
         }
      }
      return false;
   }

   private void wakes(GateStage stage, GateA1Run run) {
      int s = stage.arrangement == 0 ? -1 : 1;
      this.wakes(stage, run, 1, this.seen(stage, 1, 12));
      if (stage.clear == GateRoll.Clear.PURGE) {
         this.wakes(stage, run, 2, stage.down(1) && this.seen(stage, 2, 14));
         this.wakes(stage, run, 4, stage.near(s * 60, 2, 12.5));
         this.wakes(stage, run, ASIDE, this.seen(stage, ASIDE, 12));
      }
      this.wakes(stage, run, 3, this.seen(stage, 3, 13));
      this.wakes(stage, run, 5, stage.near(0, 20, 16) || this.seen(stage, 5, 12));
      if (stage.red) {
         this.wakes(stage, run, GUEST, this.seen(stage, GUEST, 11));
      }
   }

   /** Wakes a group if there is room for it among those awake. */
   private void wakes(GateStage stage, GateA1Run run, int group, boolean now) {
      if (!now) {
         return;
      }
      List<FloorMob> all = stage.group(group);
      if (all.isEmpty() || all.stream().noneMatch(FloorMob::asleep)) {
         return;
      }
      int awake = run.awake();
      if (awake == 0 || awake + all.size() <= stage.most()) {
         stage.wake(group);
      }
   }

   /** Those who look on flinch when he reels. */
   private void ranks(GateStage stage, GateA1Run run) {
      int want = run.unit >= 1 ? 2 : 0;
      if (stage.lord() instanceof GateA1Lord lord && lord.isAlive() && (lord.act() == DeepBoss.REEL || lord.act() == GateA1Lord.FELLED)) {
         want = want == 2 ? 3 : 1;
      }
      if (run.ranks.state() != want) {
         run.ranks.state(want);
      }
   }

   /** What the sky is told: how much of a time limit has gone (tens), and whether the field rides (units). */
   private void clock(GateStage stage, GateA1Run run) {
      int left = stage.timeLeft();
      if (left > 0) {
         run.time = Math.max(run.time, left);
         run.gone = Math.clamp(8 - (int)Math.ceil(left * 8.0 / run.time), 0, 8);
         if (left <= 2400 && left % 400 == 0) {
            stage.sound(SoundEvents.RAID_HORN.value(), 0, 20, -80, 9.0F, 0.5F);
         }
      }
      stage.mood(run.gone * 10 + run.unit);
   }

   private void sounds(GateStage stage, GateA1Run run) {
      RandomSource r = stage.level.getRandom();
      if (stage.age % 150 == 20) {
         this.everyone(stage, SoundEvents.BREEZE_IDLE_GROUND, 0.5F, 0.5F);
      }
      // the fencers, near and far, fewer the nearer the end
      int far = stage.lord() != null ? 1 : 1 + stage.group(1).size() / 2 + (stage.down(2) ? 0 : 1) + (stage.down(3) ? 0 : 1) + (stage.down(4) ? 0 : 1) + (stage.down(5) ? 0 : 1);
      int beat = (int)(stage.level.getGameTime() % GateA1Soldier.LOOP);
      if (beat == 13 || beat == 31 || beat == 49) {
         for (int i = 0; i < Math.min(4, far); i++) {
            double a = i * 2.4 + 1, x = Math.sin(a) * 66, z = -20 + Math.cos(a) * 70;
            stage.sound(SoundEvents.ANVIL_PLACE, x, 4, z, 2.4F, beat == 49 ? 1.5F : 1.9F);
         }
      }
      if (run.press.state() == 0 && stage.age % 160 == 40) {
         stage.sound(SoundEvents.BARREL_OPEN, 0, 1, 21, 1.4F, 0.5F);
      }
      if (stage.age % 240 == 90) {
         stage.sound(SoundEvents.CHAIN_STEP, 60, 7, 20 + r.nextInt(30), 0.9F, 0.5F);
         stage.sound(SoundEvents.CAMPFIRE_CRACKLE, 4, 0, 47, 1.2F, 0.7F);
      }
      if (run.courier.state() == 0 && stage.age % 120 == 0) {
         stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), stage.x(run.courier.getX()), stage.y(run.courier.getY()) + 0.6, stage.z(run.courier.getZ()), 0.35F, 1.6F);
      }
      if (stage.lord() instanceof GateA1Lord lord && lord.isAlive()) {
         // drums: a canter, then half as fast, then twice
         int phase = lord.phase(), t = stage.age % (phase == 1 ? 24 : phase == 2 ? 40 : 12);
         boolean beaten = phase == 1 ? t == 0 || t == 5 || t == 10 : phase == 2 ? t == 0 || t == 20 : t % 4 == 0 && t < 12;
         if (beaten) {
            for (ServerPlayer p : stage.watchers()) {
               if (p.distanceToSqr(lord) < 60 * 60) {
                  p.playNotifySound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.HOSTILE, t == 0 ? 0.55F : 0.32F, t == 0 ? 0.5F : 0.62F);
               }
            }
         }
      }
   }

   private void everyone(GateStage stage, SoundEvent sound, float volume, float pitch) {
      for (ServerPlayer p : stage.watchers()) {
         p.playNotifySound(sound, SoundSource.AMBIENT, volume, pitch);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 280;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      GateA1Run run = GateA1Run.of(stage);
      RandomSource r = stage.level.getRandom();
      switch (t) {
         case 0 -> this.stop(stage, run);
         case 40 -> stage.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0).value(), 0, 8, 76, 8.0F, 1.0F);
         case 62 -> {
            // out of his hand: he looks south by now, and it stands where his right hand was. It falls by its own art, last of all
            stage.prop("standard_red", run.endX - 1.5, run.marshal == null ? 0 : stage.y(run.marshal.getY()), run.endZ + 1.1, 180, 5);
            stage.sound(SoundEvents.MUD_BREAK, run.endX, 1, run.endZ, 2.0F, 0.5F);
            stage.sound(SoundEvents.ANVIL_PLACE, run.endX, 5, run.endZ, 0.6F, 1.7F);
         }
         case 90 -> this.everyone(stage, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 1.0F, 0.6F);
         case 104 -> this.everyone(stage, SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 0.8F, 0.5F);
         case 120 -> {
            run.ranks.state(4);
            run.press.state(2);
            run.walls.forEach(wall -> wall.state(2));
         }
         case 126, 150 -> this.everyone(stage, SoundEvents.BREEZE_IDLE_AIR, 0.6F, 0.5F);
         case 200 -> {
            stage.sound(SoundEvents.CHAIN_FALL, run.endX, 1, run.endZ, 2.0F, 0.5F);
            stage.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), run.endX, 1, run.endZ, 1.6F, 0.5F);
         }
         case 214 -> stage.sound(SoundEvents.WOOL_FALL, run.endX, 3, run.endZ, 3.0F, 0.5F);
         case 226, 238, 262 -> stage.sound(SoundEvents.PARROT_AMBIENT, 14, 26, 0, 3.0F, 1.9F);
         default -> {
         }
      }
      double line = LIGHT_FROM + (t - DAWN) * LIGHT_RUNS;
      if (t < DAWN || line > 80) {
         return;
      }
      // the edge of the light, from the hill to the road
      DustParticleOptions gold = new DustParticleOptions(new Vec3(1.0, 0.93, 0.72).toVector3f(), 2.2F);
      for (int i = 0; i < 34; i++) {
         double x = -76 + i * 4.6 + r.nextDouble() * 4;
         Vec3 at = stage.world(x, GateA1Field.height(x, line) + 0.2 + r.nextDouble() * 1.6, line);
         for (ServerPlayer p : stage.watchers()) {
            if (p.distanceToSqr(at) < 90 * 90) {
               stage.level.sendParticles(p, gold, true, at.x, at.y, at.z, 1, 0.3, 0.2, 0.3, 0.0);
            }
         }
      }
      if (t % 2 == 0) {
         stage.sound(t % 4 == 0 ? SoundEvents.WOOL_BREAK : SoundEvents.WOOL_FALL, r.nextGaussian() * 24, 3, line, 1.6F, 0.6F + r.nextFloat() * 0.4F);
      }
   }

   /** He stops in the middle of a blow, and everything with him. */
   private void stop(GateStage stage, GateA1Run run) {
      run.waiting.clear();
      run.clear();
      run.unit = 2;
      stage.mood(run.gone * 10 + 2);
      Mob lord = stage.lord();
      double x = lord == null ? 0 : stage.x(lord.getX()), y = lord == null ? 0 : Math.max(0, stage.y(lord.getY())), z = lord == null ? -30 : stage.z(lord.getZ());
      float yaw = lord == null ? 0 : lord.getYRot();
      BlockPos chest = this.chest(stage.clear);
      if (Math.hypot(x - chest.getX(), z - chest.getZ()) < 4) {
         x = chest.getX() - 4;
      }
      run.endX = x;
      run.endZ = z;
      run.marshal = stage.prop("marshal_foot", x, y, z, yaw, stage.memory.containsKey("order") ? 2 : 1);
      if (lord instanceof GateA1Lord he && he.mounted()) {
         // in a red gate the horse stood under him to the last: it lies down behind him
         run.horse = stage.prop("horse", x + 3.4, y, z - 1.5, 200, 4);
      } else if (run.horse != null) {
         run.horse.state(3);
      }
      run.colours.state(1);
      run.towers.state(1);
      if (run.beacon != null) {
         run.beacon.state(100);
      }
   }
}
