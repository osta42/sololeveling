package com.sololeveling;

import java.util.List;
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
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate s8, Where Gates Go: pieces of every lost place, adrift, and one who keeps the doors between them because nobody ever
 * told him that he may stop. (docs/gates/s8-where-gates-go.md)
 */
public final class GateS8 extends GatePlan {
   /** The moods that are no rule's: dusk, the place ends, it grows dark door by door, day. A rule's is 10 and its door. */
   public static final int DUSK = 0, ENDS = 1, DARK = 2, DAY = 3, RULES = 10;
   /** Ticks of the ending: the key is in and what is left of him stands; the doors begin to slam, so far apart; the ring sinks; knocks; the last door comes, and opens. */
   public static final int STANDS = 72, FIRST = 78, EACH_DOOR = 14, SINKS = 196, KNOCKS = 236, COMES = 262, OPENS = 278;
   static final int GUESTS = 5;

   static DeferredHolder<EntityType<?>, EntityType<GateS8Folk.Hasp>> HASP;
   static DeferredHolder<EntityType<?>, EntityType<GateS8Folk.Draught>> DRAUGHT;
   static DeferredHolder<EntityType<?>, EntityType<GateS8Folk.Doorbearer>> DOORBEARER;
   static DeferredHolder<EntityType<?>, EntityType<GateS8Folk.Casement>> CASEMENT;
   static DeferredHolder<EntityType<?>, EntityType<GateS8Folk.Portcullis>> PORTCULLIS;
   static DeferredHolder<EntityType<?>, EntityType<GateS8Folk.Knocker>> KNOCKER;
   static DeferredHolder<EntityType<?>, EntityType<GateS8Ostiary>> OSTIARY;

   private static final StageMap<GateStage, GateS8Run> RUNS = new StageMap<>();

   public GateS8() {
      super("s8", 0xA888FF);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:ender_eye", 12, 16), GateSpoils.e("minecraft:ender_chest", 1, 2), GateSpoils.e("minecraft:obsidian", 48, 64));
   }

   static GateS8Run of(GateStage stage) {
      return RUNS.computeIfAbsent(stage, GateS8Run::new);
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-100, -50, -104, 100, 80, 100);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, GateS8Place.LOW, 86);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, GateS8Place.CZ);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(0, 0, GateS8Place.CZ - 3);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return arrangement == 0 ? new BlockPos(0, GateS8Place.LOW, 58) : new BlockPos(0, GateS8Place.HIGH, 24);
   }

   @Override
   public double lordReach() {
      return 24;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateS8Place.build(canvas, arrangement);
   }

   @Override
   public int fallBelow() {
      return -26;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return y > GateS8Place.LOW - 1.5;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return this.safe(x, y, z) && (z > GateS8Place.CZ + GateS8Place.WIDE || of(stage).ground(x, z));
   }

   @Override
   protected BlockPos back(GateStage stage) {
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      if (stage.lord() instanceof GateLord lord && (!hunt || lord.phase() > 1)) {
         return new BlockPos(0, 0, GateS8Place.CZ + 9);
      }
      if (hunt || stage.clear == GateRoll.Clear.HOLD) {
         return stage.clear == GateRoll.Clear.HOLD ? this.anchor(stage.arrangement).offset(0, 0, 3) : this.entry();
      }
      return stage.down(3) ? new BlockPos(0, GateS8Place.HIGH, 24) : this.entry();
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      // the round floor, the bridge and the ways are what the fight hangs on
      return !(Math.hypot(place.getX(), place.getZ() - GateS8Place.CZ) < 30 && place.getY() < 0) && !(Math.abs(place.getX()) < 4 && place.getZ() < 14 && place.getY() < 0);
   }

   // ---------------------------------------------------------------- its shapes

   @Override
   protected void shape(String name, SculptProps s) {
      GateS8Shapes.carve(name, s);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "ring", "hammer", "arch", "yours", "little", "rise", "door0", "door1", "door2", "door3", "door4", "door5", "door6", "door7", "grip", "beam", "kite", "bud", "shears", "horses", "sea", "fall", "sword", "jaws", "pane", "chunk", "last",
         "hasp", "draught", "doorbearer", "casement", "portcullis", "knocker", "ostiary");
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "ring" -> 300;
         case "hammer", "fall", "rise", "beam", "shears", "horses", "sea", "chunk", "sword" -> 120;
         case "door0", "door1", "door2", "door3", "door4", "door5", "door6", "door7", "arch", "kite", "last", "yours" -> 40;
         default -> 24;
      };
   }

   @Override
   public List<View> views() {
      int low = GateS8Place.LOW, mid = GateS8Place.MID, high = GateS8Place.HIGH;
      return List.of(new View("landing", 0, low, 87, 180, -8), new View("field", -5, low, 67, 200, -6), new View("fieldback", -4, low, 50, 320, -4), new View("street", -39, mid, 44, 95, -8), new View("blossom", 45, mid, 52, 230, -10),
         new View("wave", -52, high, 13, 160, -8), new View("hour", 47, high, 13, 215, -8), new View("crossing", 0, high, 31, 180, -10), new View("bridge", 0, high, 14, 180, -8), new View("doors", 0, 0, -11, 180, -10), new View("heart", 0, 0, -30, 135, -10),
         new View("heartback", 0, 0, -46, 0, -6), new View("little", 61, high, -10, 200, 12), new View("above", 34, 40, 96, 160, 26),
         new View("clamp", 0, 0, -20, 180, 4, 16, "hasp", GateS8Folk.Hasp.CLAMP), new View("behind", 0, 0, -20, 180, 2, 38, "draught", GateS8Folk.Draught.UNDER), new View("comein", 0, 0, -18, 180, 0, 26, "doorbearer", GateS8Folk.Doorbearer.COMEIN),
         new View("look", 0, 0, -18, 180, 0, 22, "casement", GateS8Folk.Casement.LOOK), new View("charge", 0, 0, -16, 180, 0, 28, "portcullis", GateS8Folk.Portcullis.CHARGE), new View("knocks", 0, 0, -18, 180, -2, 32, "knocker", GateS8Folk.Knocker.KNOCKS),
         new View("sweep", 0, 0, -16, 180, -14, 20, "ostiary", GateS8Ostiary.SWEEP), new View("lock", 0, 0, -16, 180, -12, 30, "ostiary", GateS8Ostiary.LOCK), new View("turnkey", 0, 0, -16, 180, -14, 34, "ostiary", GateS8Ostiary.TURNKEY));
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      HASP = FloorMob.type("gs8", "hasp", GateS8Folk.Hasp::new, 0.8F, 1.1F);
      DRAUGHT = FloorMob.type("gs8", "draught", GateS8Folk.Draught::new, 0.8F, 2.2F);
      DOORBEARER = FloorMob.type("gs8", "doorbearer", GateS8Folk.Doorbearer::new, 1.3F, 2.6F);
      CASEMENT = FloorMob.type("gs8", "casement", GateS8Folk.Casement::new, 1.1F, 2.8F);
      PORTCULLIS = FloorMob.type("gs8", "portcullis", GateS8Folk.Portcullis::new, 2.2F, 3.0F);
      KNOCKER = FloorMob.type("gs8", "knocker", GateS8Folk.Knocker::new, 2.0F, 3.8F);
      OSTIARY = FloorMob.type("gs8", "ostiary", GateS8Ostiary::new, 2.6F, 9.2F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(HASP.get(), FloorMob.stats(0.6, 0.7, 0.33).build());
      event.put(DRAUGHT.get(), FloorMob.stats(0.8, 0.85, 0.32).build());
      event.put(DOORBEARER.get(), FloorMob.stats(1.9, 1.15, 0.22).build());
      event.put(CASEMENT.get(), FloorMob.stats(1.1, 1.0, 0.24).build());
      event.put(PORTCULLIS.get(), FloorMob.stats(4.0, 1.35, 0.23).build());
      event.put(KNOCKER.get(), FloorMob.stats(3.6, 1.2, 0.20).build());
      event.put(OSTIARY.get(), GateLord.lord(Rank.S, 1.5, 0.25).build());
   }

   @Override
   public int enemies() {
      return 30;
   }

   @Override
   public int areas() {
      return 4;
   }

   // ---------------------------------------------------------------- who stands where

   /** So many of a kind at these places; those that come for a bigger party stand a little aside. */
   private static void put(GateStage stage, int group, EntityType<? extends GateS8Folk> type, boolean elite, int y, int... xz) {
      int spots = xz.length / 2, n = elite ? stage.elites(spots) : stage.count(spots);
      for (int i = 0; i < n; i++) {
         int k = i / spots, x = xz[i % spots * 2] + (k == 0 ? 0 : k % 2 == 0 ? -2 : 2), z = xz[i % spots * 2 + 1] + (k == 0 ? 0 : 1);
         float yaw = (float)Math.toDegrees(Math.atan2(90 - z, -x)) - 90;
         stage.add(group, type, x, y + 0.02, z, yaw);
      }
   }

   private static void second(GateStage stage, int group, int s) {
      int y = GateS8Place.MID;
      put(stage, group, DRAUGHT.get(), false, y, s * 53, 36, s * 47, 48, s * 45, 41, s * 56, 41);
      put(stage, group, CASEMENT.get(), false, y, s * 52, 46, s * 51, 28);
      put(stage, group, DOORBEARER.get(), false, y, s * 45, 45, s * 50, 33);
   }

   private static void third(GateStage stage, int group, int s) {
      int y = GateS8Place.HIGH;
      put(stage, group, PORTCULLIS.get(), true, y, s * 53, 7);
      if (s < 0) {
         put(stage, group, HASP.get(), false, y, -57, 11, -49, 3, -50, 10, -58, 5);
         put(stage, group, CASEMENT.get(), false, y, -47, 1, -57, 2);
         put(stage, group, DRAUGHT.get(), false, y, -53, 13);
      } else {
         put(stage, group, HASP.get(), false, y, 57, 11, 49, 3, 48, 8, 59, 7);
         put(stage, group, CASEMENT.get(), false, y, 46, 1, 50, -2);
         put(stage, group, DRAUGHT.get(), false, y, 56, 14);
      }
   }

   @Override
   protected void begin(GateStage stage) {
      GateS8Run run = of(stage);
      boolean hunt = stage.clear == GateRoll.Clear.HUNT, hold = stage.clear == GateRoll.Clear.HOLD;
      int s = stage.arrangement == 0 ? -1 : 1;
      run.hall = stage.prop("hall", 0, 0, 0, 0, 0);
      run.ring = stage.prop("ring", 0, 30, -150, 0, 0);
      stage.prop("hammer", -44, 30, -22, 40, 0);
      for (double[] at : GateS8Place.FRAMES) {
         stage.prop("arch", at[0], at[1], at[2], (float)at[3], 0);
      }
      for (int i = 0; i < 8; i++) {
         double[] at = GateS8Place.door(i);
         run.doors[i] = stage.prop("door" + i, at[0], 0, at[1], GateS8Run.yaw(i), GateS8Run.SHUT);
      }
      if (hold) {
         BlockPos at = this.anchor(stage.arrangement);
         stage.prop("yours", at.getX(), at.getY(), at.getZ(), 0, 10);
      } else {
         // it stands open behind them, and there is day in it
         stage.prop("yours", 0, GateS8Place.LOW, 92, 180, 2);
      }
      int lx = stage.arrangement == 0 ? 62 : -62;
      stage.prop("little", lx, GateS8Place.HIGH, -13, 0, 0, 1.4F, 2.0F, (prop, hunter) -> {
         if (prop.state() == 0) {
            prop.state(1);
            knock(stage, lx, GateS8Place.HIGH, -13, 1.0F, 1);
            stage.after(60, () -> knock(stage, lx, GateS8Place.HIGH, -13, 0.8F, 3));
            stage.after(96, () -> {
               prop.state(2);
               stage.sound(SoundEvents.WOODEN_DOOR_OPEN, lx, GateS8Place.HIGH, -13, 1.0F, 1.2F);
               stage.find(hunter);
            });
         }
      });
      if (stage.red) {
         this.guest(stage, -s);
      }
      if (hold) {
         run.noBridge();
         return;
      }
      if (!hunt) {
         run.noBridge();
      }
      put(stage, 1, HASP.get(), false, GateS8Place.LOW, -8, 65, 8, 67, -13, 55, 8, 57, -18, 60, 5, 53);
      put(stage, 1, DOORBEARER.get(), false, GateS8Place.LOW, 0, 61);
      if (!hunt) {
         second(stage, 2, s);
      }
      third(stage, 3, s);
      if (!hunt) {
         put(stage, 4, KNOCKER.get(), true, GateS8Place.HIGH, 0, 19);
         put(stage, 4, DOORBEARER.get(), false, GateS8Place.HIGH, -5, 23, 5, 23, 0, 28);
         put(stage, 4, CASEMENT.get(), false, GateS8Place.HIGH, 8, 25, -7, 26);
         put(stage, 4, DRAUGHT.get(), false, GateS8Place.HIGH, 4, 17);
      }
   }

   /** Three blows on wood. */
   private static void knock(GateStage stage, double x, double y, double z, float volume, int times) {
      for (int i = 0; i < times; i++) {
         stage.after(1 + i * 11, () -> stage.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, x, y + 1, z, volume, 0.8F));
      }
   }

   /** In a red gate somebody from elsewhere has got lost in here. */
   private void guest(GateStage stage, int s) {
      Mob one = stage.pack("cataclysm:ender_golem", s * 53, GateS8Place.HIGH + 0.02, 7, 0);
      if (one == null) {
         stage.add(GUESTS, PORTCULLIS.get(), s * 53, GateS8Place.HIGH + 0.02, 7, 0);
         stage.add(GUESTS, KNOCKER.get(), s * 50, GateS8Place.MID + 0.02, 33, 0);
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int g = stage.waveGroup();
      boolean field = stage.arrangement == 0;
      int y = field ? GateS8Place.LOW : GateS8Place.HIGH, w = field ? -18 : -12, e = field ? 18 : 12, m = field ? 60 : 20, n = field ? 70 : 16, d = field ? -1 : 1;
      stage.drawn = true;
      switch (wave) {
         case 1 -> put(stage, g, HASP.get(), false, y, w, m, e, m, w + 2, m - 2, 1, n);
         case 2 -> {
            put(stage, g, DOORBEARER.get(), false, y, 0, n);
            put(stage, g, DRAUGHT.get(), false, y, e, m, w + 2, m - 2);
         }
         case 3 -> {
            put(stage, g, PORTCULLIS.get(), true, y, w, m);
            put(stage, g, HASP.get(), false, y, e, m, 0, n);
         }
         case 4 -> {
            put(stage, g, CASEMENT.get(), false, y, w, m, e, m);
            put(stage, g, DRAUGHT.get(), false, y, 1, n);
            put(stage, g, DOORBEARER.get(), false, y, w + 3, m);
         }
         case 5 -> {
            put(stage, g, KNOCKER.get(), true, y, 0, n + d);
            put(stage, g, DOORBEARER.get(), false, y, w, m);
         }
         default -> {
            put(stage, g, PORTCULLIS.get(), true, y, e, m);
            put(stage, g, CASEMENT.get(), false, y, w, m, 0, n);
            put(stage, g, HASP.get(), false, y, w + 2, m - 2, e - 3, m + 2);
            if (wave > 6) {
               put(stage, g, KNOCKER.get(), false, y, 0, n + d);
            }
         }
      }
      of(stage).rouse(g);
      stage.sound(SoundEvents.IRON_DOOR_OPEN, 0, y + 2, n, 4.0F, 0.5F);
      for (int[] at : new int[][] {{w, m}, {e, m}, {0, n}}) {
         Vec3 to = stage.world(at[0], y + 1.4, at[1]);
         stage.level.sendParticles(ParticleTypes.REVERSE_PORTAL, to.x, to.y, to.z, 50, 0.8, 1, 0.8, 0.05);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      of(stage).lays();
   }

   @Override
   protected void lord(GateStage stage) {
      GateS8Run run = of(stage);
      if (stage.clear == GateRoll.Clear.HUNT) {
         stage.lord(OSTIARY.get(), 0, GateS8Place.HIGH, 22, 0);
         return;
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         stage.drawn = false;
         run.lays();
      }
      stage.lord(OSTIARY.get(), 0, 0, GateS8Place.CZ - 4, 0);
      for (int i = 0; i < 8; i++) {
         double[] at = GateS8Place.door(i);
         int n = i;
         stage.after(4 + i * 9, () -> stage.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, at[0], 4, at[1], 4.0F, 0.5F + 0.03F * n));
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateS8Run run = of(stage);
      run.unbolts();
      if (stage.lord() != null && Math.hypot(stage.x(stage.lord().getX()), stage.z(stage.lord().getZ()) - GateS8Place.CZ) > GateS8Place.WIDE - 1) {
         // out of the hunt, through a door, home
         stage.level.sendParticles(ParticleTypes.REVERSE_PORTAL, stage.lord().getX(), stage.lord().getY() + 4, stage.lord().getZ(), 160, 1, 3, 1, 0.1);
         stage.move(stage.lord(), 0, 0, GateS8Place.CZ);
         stage.sound(SoundEvents.IRON_DOOR_CLOSE, 0, 2, 0, 6.0F, 0.5F);
      }
      if (phase >= 3) {
         stage.mood(ENDS);
      }
   }

   @Override
   protected void tick(GateStage stage) {
      GateS8Run run = of(stage);
      if (!stage.won) {
         run.tick();
      }
      var random = stage.level.random;
      if (stage.age % 6 == 0) {
         for (ServerPlayer player : stage.everyone()) {
            stage.level.sendParticles(player, ParticleTypes.REVERSE_PORTAL, false, player.getX() + (random.nextDouble() - 0.5) * 22, player.getY() + random.nextDouble() * 7, player.getZ() + (random.nextDouble() - 0.5) * 22, 1, 0.1, 0.1, 0.1, 0.01);
         }
      }
      if (!stage.won && random.nextInt(420) == 0) {
         // somewhere, far off, a door
         stage.sound(random.nextBoolean() ? SoundEvents.WOODEN_DOOR_CLOSE : SoundEvents.IRON_DOOR_OPEN, random.nextInt(120) - 60, 10, random.nextInt(120) - 60, 3.0F, 0.4F + 0.2F * random.nextFloat());
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 320;
   }

   /** He turns the key in his own face. Every door closes but one. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateS8Run run = of(stage);
      if (t == 0) {
         stage.memory.put("x", stage.lord() == null ? 0 : (int)Math.round(stage.x(stage.lord().getX()) * 16));
         stage.memory.put("z", stage.lord() == null ? 16 * GateS8Place.CZ : (int)Math.round(stage.z(stage.lord().getZ()) * 16));
         stage.memory.put("yaw", stage.lord() == null ? 0 : Math.round(stage.lord().getYRot()));
         run.closes(false);
         stage.mood(ENDS);
      }
      double x = stage.memory.getOrDefault("x", 0) / 16.0, z = stage.memory.getOrDefault("z", 16 * GateS8Place.CZ) / 16.0;
      if (t == 34) {
         stage.sound(SoundEvents.CHAIN_PLACE, x, 8, z, 4.0F, 0.5F);
      }
      if (t == 58) {
         stage.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, x, 8, z, 6.0F, 0.4F);
         stage.sound(SoundEvents.BEACON_DEACTIVATE, x, 8, z, 5.0F, 0.5F);
      }
      if (t == STANDS) {
         stage.prop("last", x, stage.lord() == null ? 0 : stage.y(stage.lord().getY()), z, stage.memory.getOrDefault("yaw", 0), 0);
         stage.sound(SoundEvents.WOOL_FALL, x, 1, z, 5.0F, 0.5F);
         stage.sound(SoundEvents.DEEPSLATE_BRICKS_FALL, x, 1, z, 5.0F, 0.5F);
         Vec3 at = stage.world(x, 1, z);
         stage.level.sendParticles(ParticleTypes.POOF, at.x, at.y, at.z, 60, 1.4, 1, 1.4, 0.04);
         stage.mood(DARK);
      }
      if (t >= FIRST && (t - FIRST) % EACH_DOOR == 0 && (t - FIRST) / EACH_DOOR < 8) {
         run.slams((t - FIRST) / EACH_DOOR);
      }
      if (t == SINKS) {
         run.ring.state(1);
         stage.sound(SoundEvents.DRAGON_FIREBALL_EXPLODE, 0, 20, -90, 8.0F, 0.4F);
         stage.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, 0, 20, -80, 8.0F, 0.4F);
      }
      if (t == KNOCKS) {
         knock(stage, 0, 0, GateS8Place.CZ - 6, 3.0F, 3);
      }
      if (t == COMES) {
         stage.prop("yours", 0, 0, GateS8Place.CZ - 7, 0, 0);
         stage.sound(SoundEvents.CHAIN_STEP, 0, 1, GateS8Place.CZ - 7, 2.0F, 1.4F);
      }
      if (t == OPENS) {
         for (var prop : stage.level.getEntitiesOfClass(FloorProp.class, new net.minecraft.world.phys.AABB(stage.middle.offset(-2, -1, GateS8Place.CZ - 9).getCenter(), stage.middle.offset(2, 3, GateS8Place.CZ - 5).getCenter()), p -> p.shape().endsWith("yours"))) {
            prop.state(1);
         }
         stage.mood(DAY);
         run.daylight();
         stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 0, 1, GateS8Place.CZ - 7, 3.0F, 0.9F);
         stage.after(14, () -> stage.sound(SoundEvents.PARROT_AMBIENT, 0, 3, GateS8Place.CZ - 9, 1.6F, 1.7F));
         stage.after(24, () -> stage.sound(SoundEvents.PARROT_AMBIENT, 2, 3, GateS8Place.CZ - 9, 1.4F, 1.9F));
      }
   }

   @Override
   protected void ended(GateStage stage) {
      RUNS.remove(stage);
   }

   /** He finds his own way. */
   @Override
   public boolean ambushes() {
      return false;
   }

   // ---------------------------------------------------------------- its stone in the world

   @Override
   public List<Block> stone() {
      return GateS8Place.stone();
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.REVERSE_PORTAL;
   }

   /** Doors that belong to nothing lean against it: four kinds of wood, and a lantern before each side. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int out = (int)Math.ceil(ring) + 1, high = (int)Math.ceil(ring * 2);
      Block[] woods = {Blocks.OAK_TRAPDOOR, Blocks.WARPED_TRAPDOOR, Blocks.CHERRY_TRAPDOOR, Blocks.MANGROVE_TRAPDOOR};
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < 2; k++) {
            Block wood = woods[k + (side > 0 ? 2 : 0)];
            for (int y = 0; y < 2 + k; y++) {
               set(level, foot.offset(k == 0 ? 0 : -1, y, side * (out + k)), wood.defaultBlockState().setValue(TrapDoorBlock.FACING, side > 0 ? net.minecraft.core.Direction.SOUTH : net.minecraft.core.Direction.NORTH).setValue(TrapDoorBlock.OPEN, true));
            }
         }
         set(level, foot.offset(1, 0, side * (out + 1)), Blocks.LANTERN.defaultBlockState());
      }
      set(level, foot.offset(0, high + 1, 0), Blocks.AMETHYST_BLOCK.defaultBlockState());
      set(level, foot.offset(0, high + 2, 0), Blocks.AMETHYST_CLUSTER.defaultBlockState());
   }

   private static void set(ServerLevel level, BlockPos at, BlockState state) {
      if (level.getBlockState(at).canBeReplaced()) {
         level.setBlock(at, state, 2);
      }
   }

   /** Every half minute somebody on the other side knocks, three times. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      long k = Math.floorMod(now, 600L);
      if (k < 5 || k >= 12 && k < 17 || k >= 24 && k < 29) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, SoundSource.HOSTILE, 0.8F, 0.6F);
      }
      level.sendParticles(ParticleTypes.REVERSE_PORTAL, at.x, at.y - ring * 0.5, at.z, 3, 0.3, ring * 0.3, ring * 0.4, 0.02);
   }
}
