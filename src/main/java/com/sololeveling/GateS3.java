package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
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

/** Gate s3, The Parted Sea (docs/gates/s3-parted-sea.md): a stair down into a sea cut in two, and the one who holds it open. */
public final class GateS3 extends GatePlan {
   private static DeferredHolder<EntityType<?>, EntityType<GateS3Deep.Stitchfish>> stitchfish;
   private static DeferredHolder<EntityType<?>, EntityType<GateS3Deep.Hawser>> hawser;
   private static DeferredHolder<EntityType<?>, EntityType<GateS3Deep.Bell>> bell;
   private static DeferredHolder<EntityType<?>, EntityType<GateS3Deep.Keelback>> keelback;
   private static DeferredHolder<EntityType<?>, EntityType<GateS3Deep.Figurehead>> figurehead;
   private static DeferredHolder<EntityType<?>, EntityType<GateS3Deep.Mantle>> mantle;
   private static DeferredHolder<EntityType<?>, EntityType<GateS3Fathom>> fathom;
   /** What {@link GateStage#mood} says: the day, Crush Depth, the end of the light, within the sea, the morning. */
   public static final int DAY = 0, CRUSHED = 1, DUSK = 2, UNDER = 3, MORNING = 4;

   public GateS3() {
      super("s3", 0x3CC0B8);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:nautilus_shell", 8, 16), GateSpoils.e("minecraft:sponge", 6, 12), GateSpoils.e("silentgems:pearl", 6, 10));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-60, -8, -118, 60, 90, 118);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 66, 102);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -78);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, -66);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(8, 66, 106);
   }

   @Override
   public int fallBelow() {
      return -12;
   }

   @Override
   protected BlockPos back(GateStage stage) {
      GateS3Run run = GateS3Run.of(stage);
      return !stage.won && run.part[0] != null && run.shut(0) ? new BlockPos(0, 0, -58) : this.entry();
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      if (stage.won || z > 97) {
         return true;
      }
      GateS3Run run = GateS3Run.of(stage);
      return run.part[0] == null || !run.shut(GateS3Sea.part(GateS3Sea.slice(z))) && x > run.edge(-1, z) + 1.5 && x < run.edge(1, z) - 1.5;
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      return !GateS3Place.kept(place);
   }

   @Override
   public int sight() {
      return 16;
   }

   @Override
   public double lordReach() {
      return 18.0;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.DARK_PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.WAXED_OXIDIZED_COPPER);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.FALLING_WATER;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateS3Place.build(canvas, arrangement);
   }

   @Override
   public List<String> shapes() {
      return GateS3Shapes.all();
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateS3Shapes.shape(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "sea1", "sea2", "sea3", "sea4", "sea5", "seatop", "deep", "lamp" -> 200.0;
         case "weir", "veil", "wave", "foamline", "thread", "needle", "lane" -> 72.0;
         default -> 24.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 67.6, 102, 180, 20), new View("ebb", 2, 60, 88, 180, 12), new View("stakes", 7, 53.6, 82, 180, 6), new View("t2", 5, 40.6, 50, 180, 4), new View("t3", 0, 27.6, 15, 180, 2),
         new View("t4", -8, 14.6, -20, 180, 0), new View("side", -27, 27.6, 12, 180, 0), new View("weir", -2, 9, -42, 180, 0), new View("floor", 0, 1.6, -56, 180, -8), new View("scene", 0, 10, -54, 180, -12),
         new View("back", 0, 4, -100, 0, -14), new View("shore", 0, 67.6, 112, 180, 4),
         new View("stitch", 0, 1.6, -60, 180, 0, 12, "stitchfish", GateS3Deep.Stitchfish.LAND), new View("hawser", 0, 1.6, -60, 180, 0, 16, "hawser", GateS3Deep.Hawser.HANG),
         new View("bell", 0, 1.6, -60, 180, 0, 18, "bell", GateS3Deep.Bell.TOLL), new View("claw", 0, 1.6, -60, 180, 0, 14, "keelback", GateS3Deep.Keelback.CLAW),
         new View("sprit", 0, 1.6, -60, 180, 0, 15, "figurehead", GateS3Deep.Figurehead.SPRIT), new View("mantle", 0, 1.6, -60, 180, 0, 20, "mantle", GateS3Deep.Mantle.OUT),
         new View("thrust", 0, 3, -60, 180, -14, 18, "fathom", GateS3Fathom.THRUST), new View("round", 0, 3, -60, 180, -14, 18, "fathom", GateS3Fathom.ROUND), new View("boot", 0, 3, -60, 180, -14, 18, "fathom", GateS3Fathom.BOOT),
         new View("lure", 0, 3, -60, 180, -14, 40, "fathom", GateS3Fathom.LURE), new View("crush", 0, 3, -60, 180, -14, 40, "fathom", GateS3Fathom.CRUSH));
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      stitchfish = FloorMob.type("gs3", "stitchfish", GateS3Deep.Stitchfish::new, 1.0F, 1.0F);
      hawser = FloorMob.type("gs3", "hawser", GateS3Deep.Hawser::new, 1.6F, 1.6F);
      bell = FloorMob.type("gs3", "bell", GateS3Deep.Bell::new, 1.5F, 2.0F);
      keelback = FloorMob.type("gs3", "keelback", GateS3Deep.Keelback::new, 2.4F, 1.8F);
      figurehead = FloorMob.type("gs3", "figurehead", GateS3Deep.Figurehead::new, 1.5F, 4.4F);
      mantle = FloorMob.type("gs3", "mantle", GateS3Deep.Mantle::new, 3.0F, 1.2F);
      fathom = FloorMob.type("gs3", "fathom", GateS3Fathom::new, 3.6F, 9.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(stitchfish.get(), FloorMob.stats(0.6, 0.9, 0.25).build());
      event.put(hawser.get(), FloorMob.stats(1.0, 1.0, 0.22).build());
      event.put(bell.get(), FloorMob.stats(0.6, 0.8, 0.2).build());
      event.put(keelback.get(), FloorMob.stats(2.5, 1.2, 0.24).build());
      event.put(figurehead.get(), FloorMob.stats(6.0, 1.4, 0.3).build());
      event.put(mantle.get(), FloorMob.stats(6.5, 1.4, 0.25).build());
      event.put(fathom.get(), GateLord.lord(Rank.S, 1.6, 0.24).build());
   }

   @Override
   public int enemies() {
      return 30;
   }

   @Override
   public int areas() {
      return 8;
   }

   /** One of a wall's own, on the skin, half seen. Where the ship or the reef is in the way it comes from the other wall. */
   private static <T extends GateS3Deep.Sea> T wall(GateStage stage, int group, EntityType<T> type, int side, double z, double up) {
      GateS3Run run = GateS3Run.of(stage);
      int s = run.open(side, z) ? side : 1;
      double x = run.edge(s, z) + s * 0.8, y = Math.round(GateS3Sea.bed(z));
      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            y = Math.max(y, run.ground(x + dx, z + dz));
         }
      }
      T mob = stage.add(group, type, x, y + up, z, s > 0 ? 90 : -90);
      if (mob != null) {
         mob.side = s;
         mob.swim(true);
      }
      return mob;
   }

   /** Stitchfish, so many for one hunter: the first stand where the plan says, more of them along the same walls. */
   private static void fish(GateStage stage, int group, int... at) {
      int alone = at.length, left = stage.count(alone);
      for (int i = 0; i < left; i++) {
         int z = at[i % alone];
         wall(stage, group, stitchfish.get(), z > 900 ? 1 : -1, (z > 900 ? z - 1000 : z + 1000) + (i / alone) * 2.2, 0.9);
      }
   }

   private static int e(int z) {
      return 1000 + z;
   }

   private static int w(int z) {
      return z - 1000;
   }

   private static void ropes(GateStage stage, int group, int... at) {
      int left = stage.count(at.length);
      for (int i = 0; i < left; i++) {
         int z = at[i % at.length];
         wall(stage, group, hawser.get(), z > 900 ? 1 : -1, (z > 900 ? z - 1000 : z + 1000) + (i / at.length) * 5, 0.6);
      }
   }

   private static void bells(GateStage stage, int group, double[]... at) {
      int left = stage.count(at.length);
      for (int i = 0; i < left; i++) {
         double[] p = at[i % at.length];
         GateS3Deep.Bell one = stage.add(group, bell.get(), p[0] + i / at.length * 2, p[1] + 1, p[2] + i / at.length * 2, 0);
         if (one != null) {
            one.setNoGravity(true);
         }
      }
   }

   private static void crab(GateStage stage, int group, double x, double z) {
      stage.add(group, keelback.get(), x, GateS3Run.of(stage).ground(x, z), z, 0);
   }

   private static void maiden(GateStage stage, int group, double x, double z) {
      stage.add(group, figurehead.get(), x, GateS3Run.of(stage).ground(x, z), z, 0);
      stage.memory.put("maiden", group);
   }

   private static void ray(GateStage stage, int group, int side, double z) {
      wall(stage, group, mantle.get(), side, z, 2.2);
      stage.memory.put("ray", group);
   }

   private static double[] p(double x, double y, double z) {
      return new double[]{x, y, z};
   }

   @Override
   protected void begin(GateStage stage) {
      GateS3Run run = GateS3Run.of(stage);
      int a = stage.arrangement;
      stage.prop("hall", 0, 0, 0, 0, a);
      for (int i = 0; i < GateS3Sea.PARTS; i++) {
         run.part[i] = stage.prop("sea" + (i + 1), 0, GateS3Sea.UP[i], GateS3Sea.AT[i], 0, GateS3Sea.pack(GateS3Sea.OPEN, GateS3Sea.OPEN, 0, false));
      }
      stage.prop("seatop", 0, 13, -28, 0, a);
      stage.prop("deep", 0, 13, -28, 0, a);
      run.lamp = stage.prop("lamp", 0, 13, -28, 0, GateS3Run.lampState(66, 66, 1, false, false, false, 0));
      for (int i = 0; i < 3; i++) {
         run.falseLamps.add(stage.prop("lamp", 0, 13, -28, 0, GateS3Run.lampState(-78, -78, 1, false, false, true, 0)));
      }
      run.pump = stage.prop("pump", -8, 66, 106, 20, 0);
      run.shot = stage.prop("shot", 0, 0, -66, 0, 0, 2.9F, 2.6F, (shot, hunter) -> run.valve(hunter));
      int[] s = GateS3Place.SMALL[a];
      run.small = stage.prop("small", s[0], s[1], s[2], a == 0 ? -120 : -60, 0, 1.0F, 1.0F, (small, hunter) -> this.found(stage, hunter));
      if (stage.clear == GateRoll.Clear.PURGE) {
         run.weir = stage.prop("weir", GateS3Sea.middle(a, -50), 2, -50, 0, 0);
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         run.lamp(-92, 0, false, false);
         if (stage.red) {
            this.guest(stage);
         }
         return;
      }
      boolean all = stage.clear == GateRoll.Clear.PURGE;
      if (a == 0) {
         fish(stage, 1, w(78), e(74), w(70));
         ropes(stage, 3, w(46), e(38));
         fish(stage, 3, e(48), e(33));
         ropes(stage, 5, e(12), e(0));
         fish(stage, 5, e(6), e(-3));
         bells(stage, 7, p(-12, 15, -24), p(-4, 15, -30), p(-11, 15, -34));
         ropes(stage, 7, w(-37), e(-26));
         if (all) {
            fish(stage, 2, e(80), e(68));
            crab(stage, 2, 8, 67);
            bells(stage, 4, p(4, 41, 36), p(10, 41, 44));
            crab(stage, 4, 6, 31);
            maiden(stage, 6, -14, -2);
            crab(stage, 6, -2, -4);
            bells(stage, 6, p(2, 28, 4));
            ray(stage, 8, 1, -32);
            crab(stage, 8, -7, -37);
            fish(stage, 8, w(-36), e(-22), e(-28));
         }
      } else {
         fish(stage, 1, w(80), e(76), w(70), e(67));
         bells(stage, 3, p(-10, 41, 46), p(-4, 41, 38), p(0, 41, 46));
         ropes(stage, 3, e(36));
         ropes(stage, 5, e(13), e(8), e(-2));
         fish(stage, 5, e(3), e(-5));
         fish(stage, 7, e(-19), w(-36));
         crab(stage, 7, 4, -30);
         ropes(stage, 7, e(-21), w(-38));
         if (all) {
            crab(stage, 2, -7, 67);
            bells(stage, 2, p(-9, 54, 74));
            ray(stage, 4, 1, 42);
            fish(stage, 4, e(48), e(32));
            crab(stage, 6, 5, -3);
            bells(stage, 6, p(8, 28, 6));
            maiden(stage, 8, 13, -34);
            crab(stage, 8, 6, -37);
            fish(stage, 8, w(-35), w(-40));
            bells(stage, 8, p(2, 15, -24));
         }
      }
      if (all && stage.twist == GateRoll.Twist.DOUBLE_ELITES) {
         // the second of each sleeps in the wall, or at the edge of the road, until the first is at half
         int g = stage.memory.get("maiden");
         stage.add(g, figurehead.get(), a == 0 ? 8 : -4, GateS3Run.of(stage).ground(a == 0 ? 8 : -4, a == 0 ? -4 : -24), a == 0 ? -4 : -24, 0);
         wall(stage, stage.memory.get("ray"), mantle.get(), 1, a == 0 ? -24 : 34, 2.2);
      }
   }

   private void guest(GateStage stage) {
      if (stage.memory.putIfAbsent("guest", 1) != null) {
         return;
      }
      int[] g = GateS3Place.GUEST[stage.arrangement];
      Mob one = stage.pack("cataclysm:coralssus", g[0], g[1], g[2], 0);
      if (one == null) {
         // its mod is not in this game: another of hers
         stage.add(90, figurehead.get(), g[0], g[1], g[2], 0);
         stage.wake(90);
      }
   }

   // ---------------------------------------------------------------- the fight

   private void rouse(GateStage stage, int group) {
      if (stage.memory.putIfAbsent("woke" + group, stage.age) != null) {
         return;
      }
      List<FloorMob> all = stage.group(group);
      for (String kind : new String[]{"maiden", "ray"}) {
         if (stage.twist == GateRoll.Twist.DOUBLE_ELITES && stage.memory.getOrDefault(kind, 0) == group) {
            Class<?> type = kind.equals("maiden") ? GateS3Deep.Figurehead.class : GateS3Deep.Mantle.class;
            List<FloorMob> two = all.stream().filter(type::isInstance).toList();
            if (two.size() > 1) {
               all.remove(two.get(1));
               this.second(stage, two.get(0), two.get(1));
            }
         }
      }
      int i = 0;
      for (FloorMob mob : all) {
         stage.after(1 + 9 * i++, mob::rouse);
      }
   }

   /** The second of two elites wakes when the first is at half its health. */
   private void second(GateStage stage, FloorMob one, FloorMob two) {
      stage.after(10, () -> {
         if (!two.isAlive() || !two.asleep()) {
            return;
         }
         if (!one.isAlive() || one.getHealth() < one.getMaxHealth() * 0.5F) {
            two.rouse();
         } else {
            this.second(stage, one, two);
         }
      });
   }

   @Override
   protected void tick(GateStage stage) {
      GateS3Run run = GateS3Run.of(stage);
      run.tick();
      if (stage.won) {
         return;
      }
      if (run.weir != null && run.weir.state() == 0) {
         this.curtain(stage);
      }
      int age = stage.age;
      if (stage.clear != GateRoll.Clear.HOLD && age % 5 == 0) {
         int[] line = {82, 52, 17, -18};
         for (int t = 0; t < 4; t++) {
            int first = t * 2 + 1;
            if (stage.past(line[t])) {
               this.rouse(stage, first);
            }
            if (stage.clear == GateRoll.Clear.PURGE && stage.memory.containsKey("woke" + first) && stage.group(first).size() <= 1) {
               this.rouse(stage, first + 1);
            }
         }
      }
      if (stage.red && age % 10 == 0 && !stage.memory.containsKey("guest")) {
         int[] g = GateS3Place.GUEST[stage.arrangement];
         boolean near = stage.everyone().stream().anyMatch(p -> stage.x(p.getX()) < -20 && Math.abs(stage.z(p.getZ()) - g[2]) < 32 && stage.z(p.getZ()) < 34);
         if (near || stage.memory.containsKey("woke3") && stage.down(3) && (stage.clear == GateRoll.Clear.HUNT || stage.memory.containsKey("woke4") && stage.down(4))) {
            this.guest(stage);
         }
      }
      if (run.small != null && run.small.state() == 0 && age % 50 == 0) {
         int[] s = GateS3Place.SMALL[stage.arrangement];
         if (stage.near(s[0], s[2], 6)) {
            stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, s[0], s[1], s[2], 0.7F, 0.6F);
         }
      }
      if (stage.clear == GateRoll.Clear.HOLD && stage.lord() == null) {
         this.gnaw(stage);
      }
   }

   /** The Weir throws back whoever touches it, at any height, from both sides. */
   private void curtain(GateStage stage) {
      for (ServerPlayer player : stage.everyone()) {
         double z = stage.z(player.getZ());
         if (player.isSpectator() || player.isCreative() || Math.abs(z + 50) > 1.2 && !(z < -50)) {
            continue;
         }
         if (z < -51.2) {
            // a leap or a blink through it
            Vec3 at = stage.world(GateS3Sea.middle(stage.arrangement, -46), GateS3Sea.bed(-46) + 1.1, -46);
            GateS3Run.of(stage).set(player, at, player.getYRot());
            continue;
         }
         player.setDeltaMovement(player.getDeltaMovement().x * 0.3, 0.3, 0.62);
         player.hurtMarked = true;
         if (player.tickCount % 10 == 0) {
            stage.hurt(player, 0.01F);
            stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, stage.x(player.getX()), stage.y(player.getY()) + 1, -50, 1.0F, 0.7F);
         }
      }
   }

   @Override
   protected void opened(GateStage stage) {
      GateS3Run run = GateS3Run.of(stage);
      if (run.weir != null) {
         run.weir.state(1);
         stage.sound(SoundEvents.GENERIC_SPLASH, 0, 14, -50, 6.0F, 0.5F);
         stage.sound(SoundEvents.BREEZE_IDLE_AIR, 0, 14, -50, 5.0F, 0.4F);
      }
      run.lamp(-78, 160, false, false);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      if (stage.clear == GateRoll.Clear.HUNT && phase == 2) {
         GateS3Run.of(stage).lamp(-92, 200, false, false);
      }
   }

   /** He finds his own way: he is the lamp in the wall. */
   @Override
   public boolean ambushes() {
      return false;
   }

   @Override
   protected void lord(GateStage stage) {
      GateS3Run run = GateS3Run.of(stage);
      run.move(4, run.floor(1), 60, false);
      if (stage.clear == GateRoll.Clear.HUNT) {
         GateS3Fathom one = stage.lord(fathom.get(), run.edge(1, 66) + 4, 52, 66, 90);
         if (one != null) {
            one.flag(GateS3Fathom.WALLED, true);
            one.noPhysics = true;
            one.setNoGravity(true);
         }
         return;
      }
      GateS3Fathom one = stage.lord(fathom.get(), 18, 0, -78, 90);
      if (one != null) {
         one.flag(GateS3Fathom.SHORT, stage.clear == GateRoll.Clear.HOLD);
      }
      run.lamp(-78, 20, true, false);
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int g = stage.waveGroup();
      GateS3Run run = GateS3Run.of(stage);
      if (wave > 1) {
         run.breath(4, 25, 100);
      }
      switch (wave) {
         case 1 -> fish(stage, g, w(-70), e(-74), w(-86), e(-90));
         case 2 -> {
            fish(stage, g, w(-88), e(-92), e(-84));
            ropes(stage, g, w(-66), e(-62));
         }
         case 3 -> {
            crab(stage, g, -3, -44);
            fish(stage, g, w(-72), e(-80), w(-94));
            bells(stage, g, p(3, 9, -44));
         }
         case 4 -> {
            bells(stage, g, p(-6, 2, -101), p(0, 2, -103), p(6, 2, -101));
            ropes(stage, g, w(-68), e(-72));
            crab(stage, g, 0, -99);
         }
         case 5 -> {
            wall(stage, g, mantle.get(), 1, -80, 2.2);
            fish(stage, g, w(-70), e(-90), w(-90));
            ropes(stage, g, e(-64));
         }
         case 6 -> {
            stage.add(g, figurehead.get(), -2, run.ground(-2, -45), -45, 180);
            crab(stage, g, -7, -42);
            crab(stage, g, 5, -42);
            bells(stage, g, p(-4, 10, -40), p(2, 10, -40));
         }
         default -> {
            fish(stage, g, w(-66), w(-74), w(-82), w(-90));
            crab(stage, g, 0, -99);
         }
      }
      if (stage.twist == GateRoll.Twist.DOUBLE_ELITES && (wave == 5 || wave == 6)) {
         if (wave == 5) {
            wall(stage, g, mantle.get(), -1, -86, 2.2);
         } else {
            stage.add(g, figurehead.get(), 3, run.ground(3, -47), -47, 180);
         }
      }
      stage.wake(g);
   }

   /** In a hold the wall's own cannot walk to the Shot: a Stitchfish left alone goes for it instead, and lies there a while. */
   private void gnaw(GateStage stage) {
      if (stage.age % 160 != 0 || stage.near(0, -66, 10)) {
         return;
      }
      for (FloorMob one : stage.group(stage.waveGroup())) {
         if (one instanceof GateS3Deep.Stitchfish fish && fish.act() == FloorMob.REST) {
            fish.swim(false);
            Vec3 at = stage.world(1.8, 0.5, -64.4);
            fish.teleportTo(at.x, at.y, at.z);
            GateS3Run.of(stage).dust(ParticleTypes.SPLASH, 1.8, 0.8, -64.4, 20, 0.4);
            fish.show(GateS3Deep.Stitchfish.LAND);
            return;
         }
      }
   }

   /** The child's helmet. Its light goes round the finder, through the wall, and into the sea. */
   private void found(GateStage stage, ServerPlayer hunter) {
      GateS3Run run = GateS3Run.of(stage);
      if (run.child || stage.won) {
         return;
      }
      run.child = true;
      run.small.state(1);
      int[] s = GateS3Place.SMALL[stage.arrangement];
      stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, s[0], s[1], s[2], 1.6F, 0.7F);
      stage.after(70, () -> run.lamp(run.lampAt(), 40, false, run.lamp.state() >> 19 == 1));
      stage.find(hunter);
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 420;
   }

   private static void all(GateStage stage, SoundEvent sound, float volume, float pitch) {
      for (ServerPlayer player : stage.watchers()) {
         player.playNotifySound(sound, SoundSource.AMBIENT, volume, pitch);
      }
   }

   @Override
   protected void ending(GateStage stage, int t) {
      GateS3Run run = GateS3Run.of(stage);
      Mob lord = stage.lord();
      if (t == 0) {
         // the pump stops
         run.pump.state(1);
         stage.memory.put("lordx", lord == null ? 0 : (int)Math.round(stage.x(lord.getX())));
         stage.memory.put("lordz", lord == null ? -78 : (int)Math.round(stage.z(lord.getZ())));
         run.lamp(-78, 0, false, true);
         if (run.child && lord != null) {
            FloorProp light = stage.prop("small", stage.x(lord.getX()) + 1.4, 0, stage.z(lord.getZ()) + 2.6, 0, 3);
            light.passing(150);
         }
      }
      if (t == 50) {
         stage.sound(SoundEvents.LEVER_CLICK, stage.memory.get("lordx"), 1, stage.memory.get("lordz"), 2.0F, 0.6F);
      }
      if (t == 90) {
         stage.sound(SoundEvents.GENERIC_SPLASH, stage.memory.get("lordx"), 1, stage.memory.get("lordz"), 0.8F, 0.6F);
      }
      if (t == 110) {
         stage.mood(DUSK);
         all(stage, SoundEvents.BREEZE_INHALE, 1.0F, 0.3F);
      }
      if (t >= 120 && t < 220 && t % 16 == 0) {
         all(stage, SoundEvents.LIGHTNING_BOLT_THUNDER, 0.6F, 0.4F);
      }
      if (t == 126) {
         // slice after slice, from the north
         run.move(4, GateS3Sea.SHUT, 40, true);
      }
      if (t == 140) {
         for (ServerPlayer player : stage.watchers()) {
            this.embrace(stage, player);
         }
         stage.mood(UNDER);
         all(stage, SoundEvents.AMBIENT_UNDERWATER_ENTER, 1.0F, 0.6F);
         for (int i = 0; i < 4; i++) {
            if (!run.shut(i)) {
               run.move(i, GateS3Sea.SHUT, 70, false);
            }
         }
      }
      if (t >= 146 && t < 220) {
         for (ServerPlayer player : stage.watchers()) {
            this.lift(stage, player, t);
         }
         if (t % 22 == 0) {
            all(stage, SoundEvents.WARDEN_HEARTBEAT, 1.0F, 0.5F);
         }
         if (t == 180) {
            all(stage, SoundEvents.ELDER_GUARDIAN_AMBIENT, 0.8F, 0.4F);
         }
      }
      if (t == 220) {
         this.surface(stage);
      }
      if (t == 260) {
         all(stage, SoundEvents.GENERIC_SPLASH, 0.5F, 0.4F);
      }
      if (t == 280) {
         stage.mood(MORNING);
         all(stage, SoundEvents.WEATHER_RAIN_ABOVE, 0.2F, 0.4F);
      }
      if (t == 380) {
         run.pump.state(2);
         run.stroke(0.8F);
      }
      if (t > 220 && t % 90 == 0) {
         all(stage, SoundEvents.PHANTOM_AMBIENT, 0.12F, 2.0F);
      }
   }

   private static boolean free(ServerLevel level, Vec3 at, double top) {
      for (double y = at.y; y < top; y += 1) {
         BlockPos pos = BlockPos.containing(at.x, y, at.z);
         if (!level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
            return false;
         }
      }
      return true;
   }

   /** The sea closes round one hunter: a tube of clear water, wherever the way up is free. */
   private void embrace(GateStage stage, ServerPlayer player) {
      double x = stage.x(player.getX()), y = stage.y(player.getY()), z = stage.z(player.getZ());
      if (z > 97) {
         return;
      }
      double top = stage.world(0, 64, 0).y;
      Vec3 best = null;
      for (int r = 0; r <= 3 && best == null; r++) {
         for (int k = 0; k < Math.max(1, r * 8) && best == null; k++) {
            double a = Math.PI * 2 * k / Math.max(1, r * 8);
            Vec3 at = stage.world(x + Math.cos(a) * r, y + 0.2, z + Math.sin(a) * r);
            if (free(stage.level, at, top)) {
               best = at;
            }
         }
      }
      if (best == null) {
         best = stage.world((player.getId() % 5 - 2) * 3, 0.2, -60);
      }
      GateS3Run.of(stage).set(player, best, player.getYRot());
      double bed = stage.y(best.y);
      stage.prop("veil", stage.x(best.x), bed, stage.z(best.z), 0, (GateS3Run.of(stage).child ? 1 : 0) | (int)Math.clamp(64 - bed, 1, 66) << 1).passing(84);
      stage.memory.put("up" + player.getId(), (int)Math.round((63 - bed) / 66.0 * 1000));
      stage.level.sendParticles(ParticleTypes.BUBBLE_POP, best.x, best.y + 1, best.z, 40, 1.4, 1.0, 1.4, 0.05);
   }

   private void lift(GateStage stage, ServerPlayer player, int t) {
      Integer way = stage.memory.get("up" + player.getId());
      if (way == null || stage.z(player.getZ()) > 97) {
         return;
      }
      player.fallDistance = 0.0F;
      double up = t < 154 ? way / 1000.0 * (t - 145) / 9.0 : way / 1000.0;
      player.setDeltaMovement(0, stage.y(player.getY()) > 61 ? 0.02 : up, 0);
      player.hurtMarked = true;
   }

   /** They stand on the beach, and the sea is whole. */
   private void surface(GateStage stage) {
      int i = 0;
      for (ServerPlayer player : stage.watchers()) {
         if (stage.z(player.getZ()) <= 97 || stage.memory.containsKey("up" + player.getId())) {
            Vec3 at = stage.world(new double[]{0, -2, 2, -3, 3}[i % 5], 66.05, 112 - i / 5);
            GateS3Run.of(stage).set(player, at, 180.0F);
            player.connection.teleport(at.x, at.y, at.z, 180.0F, 4.0F);
            i++;
         }
         player.playNotifySound(SoundEvents.PLAYER_BREATH, SoundSource.AMBIENT, 1.0F, 0.8F);
         player.playNotifySound(SoundEvents.AMBIENT_UNDERWATER_EXIT, SoundSource.AMBIENT, 1.0F, 0.8F);
      }
      stage.mood(DUSK);
      // nobody walks out on the water: it is only drawn
      for (int x = -46; x <= 46; x++) {
         for (int y = 66; y <= 71; y++) {
            BlockPos pos = stage.middle.offset(x, y, 97);
            stage.level.setBlock(pos, Blocks.BARRIER.defaultBlockState(), 2);
         }
      }
   }
}
