package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate c6, Drum Mountain (docs/gates/c6-drum-mountain.md): one beat for everything on it. All strikes fall on the beat, all answers between
 * two beats; rings run over the ground and are jumped. What is here is also the clock and the measures its art draws by.
 */
public final class GateC6 extends GatePlan {
   /** Moods, for sky and light: the beat goes on; the time runs out; it is quiet; the other mountain answers; morning. */
   public static final int BEATS = 0, LATE = 1, QUIET = 2, ANSWERS = 3, MORNING = 4;
   /** Ticks in half a beat, by the Lord's phase; the state of the hall when there is no beat any more. */
   public static final int[] HALF = {18, 16, 14};
   public static final int HUSH = 9;
   /** An answer lands this near the middle between two beats, and is worth so much more. */
   public static final int WINDOW = 5;
   static final float ANSWER = 1.5F;
   /** Rings and walls, blocks a tick; the state of a ring that comes back; how wide the gap in a wall is, in degrees; how far a great drum is felt. */
   public static final double RUNS = 0.55, WALLS = 0.45, GAP = 80;
   public static final int ECHO = 64;
   static final double HOUSE = 15;
   /** A Cymbalist's plate: how far, how long it takes, and the state of one that was struck down. */
   public static final double FLIGHT = 11;
   public static final int FLIES = 11, FALLEN = -1;
   /** The other mountain's drum, as the hall has it. */
   public static final double FARX = 18, FARZ = -150;
   /** Ticks into the ending. */
   static final int[] STROKES = {68, 104, 140, 176, 212};
   static final int GONE = 70, DAWN = 222;
   private static final ResourceKey<Biome> JADE = ResourceKey.create(Registries.BIOME, ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_c6"));
   private static DeferredHolder<EntityType<?>, EntityType<GateC6Folk.Clapper>> clapper;
   private static DeferredHolder<EntityType<?>, EntityType<GateC6Folk.Cymbalist>> cymbalist;
   private static DeferredHolder<EntityType<?>, EntityType<GateC6Folk.Thudder>> thudder;
   private static DeferredHolder<EntityType<?>, EntityType<GateC6Drummer>> drummer;

   public GateC6() {
      super("c6", 0xE0563A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:note_block", 8, 16), GateSpoils.e("minecraft:bell", 1, 2));
   }

   // ---------------------------------------------------------------- what the fight and its art both count by

   private static double speed(boolean wall) {
      return wall ? WALLS : RUNS;
   }

   /** How wide a ring is after so many ticks: -1 when it is over. */
   public static double wide(int state, double t, boolean wall) {
      double r = 1 + speed(wall) * t, most = state & 63;
      if (r <= most) {
         return r;
      }
      double back = 2 * most - r;
      return (state & ECHO) != 0 && back > 0.4 ? back : -1;
   }

   static boolean returns(int state, double t) {
      return 1 + RUNS * t > (state & 63);
   }

   static int life(int state, boolean wall) {
      double most = state & 63;
      return (int)Math.ceil(((state & ECHO) != 0 ? 2 * most - 1.4 : most - 1) / speed(wall));
   }

   /** Whether this way from a wall's middle is its gap. A step to spare at each side for those who stand near. */
   public static boolean gap(int state, double dx, double dz, double r) {
      double way = Math.toDegrees(Math.atan2(dx, dz)), off = Math.abs(net.minecraft.util.Mth.wrapDegrees(way - (state >> 8) * 10));
      return off < GAP / 2 + Math.toDegrees(0.4 / Math.max(1, r));
   }

   /** Whether a ring on this step of the mountain runs over this place. */
   public static boolean runs(int arrangement, double x, double z, int level) {
      return GateC6Place.of(arrangement).top((int)Math.round(x), (int)Math.round(z)) == level - 1;
   }

   /** How far off a plate is after so many ticks: out on the beat, back on the next. */
   public static double flight(double t, int half, double most) {
      if (t < 2 * half) {
         double k = Math.min(1, t / FLIES);
         return most * (1 - (1 - k) * (1 - k));
      }
      double k = Math.min(1, (t - 2 * half) / FLIES);
      return most * (1 - k * k);
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-62, -12, -64, 62, 44, 58);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 42);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, GateC6Place.TOP, -28);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      GateC6Place.Area a = GateC6Place.of(arrangement).first;
      return new BlockPos((int)a.x(), a.level(), (int)a.z());
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear, int arrangement) {
      return clear == GateRoll.Clear.HOLD ? this.anchor(arrangement).offset(0, 0, 4) : new BlockPos(5, GateC6Place.TOP, -20);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateC6Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.MANGROVE_PLANKS, Blocks.DARK_OAK_PLANKS, Blocks.STRIPPED_MANGROVE_WOOD);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.CLOUD;
   }

   /** Rings run outwards in its ring, one on every beat, and it is heard. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      double r = ring * 0.9 * (now % 36) / 36.0;
      for (int i = 0; i < 9; i++) {
         double a = Math.PI * 2 * i / 9 + now * 0.01;
         level.sendParticles(ParticleTypes.CLOUD, at.x + Math.cos(a) * r, at.y + Math.sin(a) * r, at.z, 1, 0.02, 0.02, 0.1, 0.002);
      }
      if (now % 36 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.BLOCKS, 0.8F, 0.5F);
      }
   }

   @Override
   protected int fallBelow(GateStage stage) {
      return -5;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return GateC6Place.of(stage.arrangement).safe(x, y, z);
   }

   /** What grows and stands may be taken apart; the ground, the skin and the great drums stay. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      GateC6Place p = GateC6Place.of(stage.arrangement);
      int top = p.top(at.getX(), at.getZ());
      if (top == GateC6Place.NONE || at.getY() <= top || GateC6Place.far(at.getX(), at.getZ()) < GateC6Place.SKIN + 1) {
         return false;
      }
      for (GateC6Place.House h : p.houses) {
         if (Math.abs(at.getX() - h.x()) < 8 && Math.abs(at.getZ() - h.z()) < 6) {
            return false;
         }
      }
      return true;
   }

   /** Grass like jade and red leaves are its biome's. The void comes back when the gate is gone. */
   private static boolean colour(GateStage stage, ResourceKey<Biome> key) {
      Holder<Biome> biome = stage.level.registryAccess().registry(Registries.BIOME).flatMap(all -> all.getHolder(key)).orElse(null);
      if (biome == null) {
         return true;
      }
      boolean all = true;
      for (int i = 0; i < 16; i++) {
         BlockPos from = stage.middle.offset(-64 + i % 4 * 32, -8, -64 + i / 4 * 32);
         all &= FillBiomeCommand.fill(stage.level, from, from.offset(28, 32, 28), biome).left().isPresent();
      }
      return all;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateC6Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateC6Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "answer" -> 260.0;
         case "ring", "ring_gold", "wall", "drummer", "skin", "drum" -> 90.0;
         default -> 48.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("arrive", 0, 0, 42, 180, -8), new View("fields", 0, 0, 32, 250, 2), new View("terrace", -8, 4, 16, 110, 0), new View("terracetwo", 28, 4, 4, 200, 0), new View("house", -11, 4, 15.5, 160, -8), new View("upper", 0, 9, 1, 100, 0),
         new View("uppertwo", 6, 9, 0, 235, 0), new View("stairs", 0, 9, 2, 180, -14), new View("skin", 0, 14, -11, 180, 0), new View("rim", -8, 14, -13, 215, 0), new View("back", 0, 14, -42, 0, 6), new View("high", 0, 70, 50, 180, 50), new View("valley", 30, 0, 36, 160, -4),
         new View("snap", 0, 14, -22, 180, 14, 12, "clapper", GateC6Folk.Clapper.SNAP), new View("plate", 0, 14, -20, 180, 4, 14, "cymbalist", GateC6Folk.Cymbalist.PLATE), new View("clash", 0, 14, -21, 180, 6, 19, "cymbalist", GateC6Folk.Cymbalist.CLASH),
         new View("stamp", 0, 14, -20, 180, 6, 19, "thudder", GateC6Folk.Thudder.STAMP), new View("roll", 0, 14, -19, 180, 4, 24, "thudder", GateC6Folk.Thudder.ROLL),
         new View("downbeat", 0, 14, -17, 180, -4, 14, "drummer", GateC6Drummer.DOWNBEAT), new View("sweeps", 0, 14, -18, 180, -4, 19, "drummer", GateC6Drummer.SWEEPS), new View("sticks", 0, 14, -17, 180, -2, 20, "drummer", GateC6Drummer.STICKS),
         new View("longroll", 0, 14, -16, 180, -2, 24, "drummer", GateC6Drummer.ROLL), new View("lost", 0, 14, -18, 180, -2, 30, "drummer", GateC6Drummer.LOST));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      clapper = FloorMob.type("gc6", "clapper", GateC6Folk.Clapper::new, 0.9F, 1.2F);
      cymbalist = FloorMob.type("gc6", "cymbalist", GateC6Folk.Cymbalist::new, 0.9F, 2.4F);
      thudder = FloorMob.type("gc6", "thudder", GateC6Folk.Thudder::new, 1.7F, 2.3F);
      drummer = FloorMob.type("gc6", "drummer", GateC6Drummer::new, 1.8F, 5.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(clapper.get(), FloorMob.stats(0.5, 0.8, 0.3).build());
      event.put(cymbalist.get(), FloorMob.stats(1.1, 1.0, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.3).build());
      event.put(thudder.get(), FloorMob.stats(2.6, 1.3, 0.24).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(drummer.get(), GateLord.lord(Rank.C, 1.6, 0.25).build());
   }

   @Override
   public int enemies() {
      return 15;
   }

   @Override
   public int areas() {
      return 2;
   }

   @Override
   public double lordReach() {
      return 17.0;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateC6Fight f = new GateC6Fight(stage);
      GateC6Place p = f.place;
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      if (!colour(stage, JADE)) {
         stage.after(60, () -> colour(stage, JADE));
      }
      f.drums();
      this.toy(stage, p);
      if (stage.clear == GateRoll.Clear.HOLD) {
         BlockPos at = this.anchor(stage.arrangement);
         f.old = stage.prop("old", at.getX(), at.getY(), at.getZ(), 0, 20);
         return;
      }
      int[] k = {1}, l = {4};
      int one = stage.elites(1), two = stage.elites(hunt ? 1 : 2);
      this.put(stage, f, 1, thudder.get(), p.first, k, hunt ? 0 : one);
      this.put(stage, f, 1, cymbalist.get(), p.first, k, stage.count(hunt ? 1 : 2));
      this.put(stage, f, 1, clapper.get(), p.first, k, Math.max(1, stage.count(hunt ? 1 : 4) - (hunt ? 0 : one - 1)));
      this.put(stage, f, 2, thudder.get(), p.second, l, two);
      this.put(stage, f, 2, cymbalist.get(), p.second, l, stage.count(hunt ? 1 : 3));
      this.put(stage, f, 2, clapper.get(), p.second, l, Math.max(1, stage.count(hunt ? 1 : 3) - (hunt ? 0 : Math.max(0, two - 2))));
   }

   /** Somebody's rattle drum. The whole story, for whoever listens. */
   private void toy(GateStage stage, GateC6Place p) {
      int x = p.toy[0], z = p.toy[1], y = p.stand(x, z);
      stage.prop("rattle", x, y, z, 30, 0, 1.0F, 0.8F, (prop, hunter) -> {
         if (prop.state() != 0 || stage.won) {
            return;
         }
         prop.state(1);
         Vec3 at = stage.world(x, y + 0.6, z);
         Fx.motes(stage.level, at.x, at.y, at.z, 14, 0.3, 0.05, GateC6Fight.GOLD);
         for (int i = 0; i < 2; i++) {
            stage.after(1 + i * 9, () -> stage.sound(SoundEvents.NOTE_BLOCK_SNARE.value(), x, y, z, 1.0F, 1.8F));
         }
         // and something answers
         stage.after(46, () -> {
            for (Ear one : Ear.all(stage)) {
               one.hears(0.5F, 0.6F);
            }
            stage.say("far");
         });
         stage.find(hunter);
      });
   }

   /** The far drum, as each of them hears it. */
   private record Ear(net.minecraft.server.level.ServerPlayer player) {
      static List<Ear> all(GateStage stage) {
         return stage.watchers().stream().map(Ear::new).toList();
      }

      void hears(float volume, float pitch) {
         this.player.playNotifySound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), SoundSource.AMBIENT, volume, pitch);
         this.player.playNotifySound(SoundEvents.BELL_RESONATE, SoundSource.AMBIENT, volume * 0.6F, pitch);
      }
   }

   private void put(GateStage stage, GateC6Fight f, int group, EntityType<? extends GateC6Creature> type, GateC6Place.Area area, int[] k, int count) {
      for (int i = 0; i < count; i++) {
         double[] at = f.spot(area, k, 0.12, type == thudder.get() ? 2 : 1);
         stage.add(group, type, at[0], area.level(), at[1], GateC6Fight.yaw(area.x() - at[0], area.z() - at[1]) + (k[0] * 47) % 120 - 60);
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateC6Fight f = GateC6Fight.of(stage);
      if (f == null) {
         return;
      }
      int more = stage.elites(1) > 1 ? 1 : 0;
      // clappers, cymbalists, thudders
      int[] n = switch (wave) {
         case 1 -> new int[] {4, 1, 0};
         case 2 -> new int[] {2, 2, 0};
         case 3 -> new int[] {3, 0, 1 + more};
         case 4 -> new int[] {4, 2, 0};
         case 5 -> new int[] {2, 1, 1 + more};
         default -> new int[] {3, 2, 1};
      };
      GateC6Place.Area area = f.place.first;
      int[] k = {5 + wave * 3};
      for (int kind = 2; kind >= 0; kind--) {
         int count = kind == 2 ? n[kind] : stage.count(n[kind]);
         EntityType<? extends GateC6Creature> type = kind == 0 ? clapper.get() : kind == 1 ? cymbalist.get() : thudder.get();
         for (int i = 0; i < count; i++) {
            double[] at = f.spot(area, k, 0.55, kind == 2 ? 2 : 1);
            GateC6Creature mob = stage.add(stage.waveGroup(), type, at[0], area.level(), at[1], GateC6Fight.yaw(area.x() - at[0], area.z() - at[1]));
            if (mob != null) {
               mob.rouse();
               this.puff(stage, mob.position(), 1);
            }
         }
      }
      stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), area.x(), area.level() + 2, area.z(), 4.0F, 0.7F);
   }

   /** Out of the mist. */
   private void puff(GateStage stage, Vec3 at, double wide) {
      stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + wide, at.z, (int)(26 * wide), 0.6 * wide, 0.7 * wide, 0.6 * wide, 0.05);
      Fx.ring(stage.level, at.x, at.y + 0.2, at.z, GateC6Fight.WARN);
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateC6Fight f = GateC6Fight.of(stage);
      if (f == null) {
         return;
      }
      double x = 0, y = GateC6Place.TOP, z = -32;
      float yaw = 0;
      if (stage.clear == GateRoll.Clear.HOLD) {
         double[] at = f.spot(f.place.first, new int[] {9}, 0.55, 2);
         x = at[0];
         y = f.place.first.level();
         z = at[1];
         yaw = GateC6Fight.yaw(f.place.first.x() - x, f.place.first.z() - z);
         stage.drawn = false;
      } else if (stage.clear == GateRoll.Clear.HUNT) {
         x = 0;
         y = GateC6Place.FIRST;
         z = 16;
      }
      stage.lord(drummer.get(), x, y, z, yaw);
      this.puff(stage, stage.world(x, y, z), 2.4);
      stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), x, y + 3, z, 6.0F, 0.5F);
      stage.sound(SoundEvents.RAID_HORN.value(), x, y + 3, z, 8.0F, 0.5F);
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      if (group <= 2) {
         stage.sound(SoundEvents.BELL_BLOCK, 0, GateC6Place.TOP + 3, -28, 8.0F, 0.9F - group * 0.15F);
      }
   }

   /** Nothing bars the way: the four drums on the rim call. */
   @Override
   protected void opened(GateStage stage) {
      for (int i = 0; i < 4; i++) {
         stage.after(1 + i * 9, () -> stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 0, GateC6Place.TOP + 3, -28, 8.0F, 0.6F));
      }
      stage.sound(SoundEvents.BELL_RESONATE, 0, GateC6Place.TOP + 3, -28, 6.0F, 0.6F);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      if (stage.clear == GateRoll.Clear.HUNT && phase == 2) {
         // up to his own ground
         stage.after(46, () -> {
            if (!stage.won && stage.lord() != null && stage.lord().isAlive()) {
               this.puff(stage, stage.lord().position(), 2.4);
               stage.move(stage.lord(), 0, GateC6Place.TOP, -30);
               this.puff(stage, stage.lord().position(), 2.4);
               stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 0, GateC6Place.TOP + 3, -30, 10.0F, 0.5F);
               stage.sound(SoundEvents.RAID_HORN.value(), 0, GateC6Place.TOP + 3, -30, 10.0F, 0.6F);
            }
         });
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateC6Fight f = GateC6Fight.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 10 == 0 && stage.clear != GateRoll.Clear.HOLD) {
         f.call(1, f.place.first, 15);
         f.call(2, f.place.second, 13);
      }
      if (f.old != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.old.state() != left) {
            f.old.state(left);
         }
      }
      var random = stage.level.random;
      if (stage.age % 14 == 0) {
         // mist comes up over the edge
         double a = random.nextDouble() * Math.PI * 2;
         Vec3 at = stage.world(Math.sin(a) * 47, random.nextInt(3), -4 + Math.cos(a) * 44);
         stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 3, 3, 0.4, 3, 0.004);
      }
      if (stage.age % 9 == 0) {
         Vec3 at = stage.world((random.nextDouble() - 0.5) * 80, 9 + random.nextInt(8), -30 + random.nextDouble() * 66);
         stage.level.sendParticles(ParticleTypes.CHERRY_LEAVES, at.x, at.y, at.z, 1, 2, 1, 2, 0);
      }
      if (stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180 && stage.mood() == BEATS) {
         stage.mood(LATE);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 290;
   }

   /** The answer. It has come every night. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateC6Fight f = GateC6Fight.of(stage);
      if (f == null) {
         return;
      }
      if (t == 0) {
         f.hush();
         stage.mood(QUIET);
         if (stage.lord() != null) {
            f.last = stage.lord().position();
            f.lastYaw = stage.lord().getYRot();
         }
      }
      if (t == GONE && f.last != null) {
         stage.prop("sticks", stage.x(f.last.x), stage.y(f.last.y), stage.z(f.last.z), f.lastYaw, 0);
      }
      for (int i = 0; i < STROKES.length; i++) {
         if (t == STROKES[i]) {
            if (i == 0) {
               stage.mood(ANSWERS);
            }
            stage.prop("answer", FARX, GateC6Place.TOP + 1.2, FARZ, 0, i).passing(82);
            float volume = 1.3F * (float)Math.pow(0.66, i), pitch = 0.5F + 0.02F * i;
            // it takes a while to come over the valley
            stage.after(8, () -> Ear.all(stage).forEach(one -> one.hears(volume, pitch)));
         }
      }
      if (t == DAWN) {
         stage.mood(MORNING);
      }
      if (t > DAWN + 14 && t % 19 == 0) {
         stage.sound(SoundEvents.PARROT_AMBIENT, stage.level.random.nextInt(60) - 30, 14, stage.level.random.nextInt(60) - 30, 1.8F, 1.6F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      colour(stage, Biomes.THE_VOID);
      GateC6Fight.forget(stage);
   }
}
