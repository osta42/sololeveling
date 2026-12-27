package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate c3, the Siege of Nowhere (docs/gates/c3-siege-of-nowhere.md): one castle wall with nothing behind it, stormed every night by
 * half of those who hold it. Its Lord is the pack's Possessed Paladin; the siege round him is the gate's.
 */
public final class GateC3 extends GatePlan {
   /** Moods: the one night; its last hour; nobody has answered; the sun. */
   public static final int NIGHT = 0, LATE = 1, SILENT = 2, DAWN = 3;
   /** Ticks into the ending: the horn, the far fires, the sun. */
   static final int CALL = 20, NOBODY = 74, RISES = 110;
   static final String PALADIN = "legendary_monsters:posessed_paladin";
   private static DeferredHolder<EntityType<?>, EntityType<GateC3Men.Ladderman>> ladderman;
   private static DeferredHolder<EntityType<?>, EntityType<GateC3Men.Pavisier>> pavisier;
   private static DeferredHolder<EntityType<?>, EntityType<GateC3Men.Pitchman>> pitchman;
   private static DeferredHolder<EntityType<?>, EntityType<GateC3Castellan>> castellan;

   public GateC3() {
      super("c3", 0x9CB4D8);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:tnt", 6, 12), GateSpoils.e("minecraft:spectral_arrow", 24, 48));
   }

   static EntityType<GateC3Men.Ladderman> ladderman() {
      return ladderman.get();
   }

   // ---------------------------------------------------------------- the ram, as server and picture both know it

   /** Where the ram's middle rests; ticks it is drawn back, runs, and until it stands there again. */
   public static final double RAM_REST = 7;
   public static final int RAM_WARNS = 44, RAM_RUNS = 22, RAM_ALL = 226;

   /** How far the ram is from its rest after so many ticks, along z. */
   public static double ram(double t) {
      if (t < RAM_WARNS) {
         double k = Math.clamp(t / 36.0, 0.0, 1.0);
         return 3 * k * k * (3 - 2 * k);
      }
      if (t < RAM_WARNS + RAM_RUNS) {
         double k = (t - RAM_WARNS) / RAM_RUNS;
         return 3 - 43 * (0.35 * k + 0.65 * k * k);
      }
      return -40 * (1 - Math.clamp((t - RAM_WARNS - RAM_RUNS - 40) / 118.0, 0.0, 1.0));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-54, -26, -50, 54, 40, 55);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 43);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -29);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      return new BlockPos(0, 0, -1);
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear) {
      return clear == GateRoll.Clear.HOLD ? new BlockPos(0, 0, 4) : this.heart();
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateC3Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS, Blocks.STRIPPED_SPRUCE_LOG);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.SMALL_FLAME;
   }

   /** Smoke of watch fires out of its ring, and a horn, far off, with no answer. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y - ring * 0.6, at.z, 0, 0, 0.05, 0, 1);
      if (now % 640 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.RAID_HORN.value(), net.minecraft.sounds.SoundSource.AMBIENT, 0.7F, 0.7F);
      }
   }

   @Override
   public int fallBelow() {
      return -5;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return y > 10 ? Math.abs(x) < 44 : z > GateC3Place.OUT ? GateC3Place.field(x, z) < 0.95 : GateC3Place.yard(x, z) < 0.92;
   }

   /** What the fight hangs on is not dug away: the wall, the mound, the stair, and the ground. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return at.getY() >= 0 && at.getZ() > GateC3Place.FOOT + 1;
   }

   @Override
   public double lordReach() {
      return 17.0;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateC3Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateC3Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "host" -> 200.0;
         case "ram", "ladders", "sling" -> 90.0;
         case "stone" -> 60.0;
         default -> 40.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("trench", 0, 0.5, 43, 180, -10), new View("lines", -14, 0.5, 26, 120, -4), new View("slings", 14, 0.5, 24, 240, -8), new View("mound", -32, 2, 24, 180, -14), new View("walk", -25, 12.5, -11, 270, 2),
         new View("roof", -8, 12.5, -15, 305, 4), new View("behind", 0, 12.5, -16, 180, 14), new View("host", 0, 12.5, -9, 0, 4), new View("stair", 38, 12.5, -17, 128, 16), new View("yard", 0, 0.5, -40, 0, -14), new View("yardside", -28, 1, -34, 300, -8), new View("nowhere", 0, 0.5, -26, 180, 0),
         new View("gate", 0, 0.5, 14, 180, -8), new View("table", -34, 12.5, -11, 90, 8), new View("high", 46, 34, 44, 138, 32),
         new View("fell", 0, 0.5, -26, 180, 0, 14, "ladderman", GateC3Men.Ladderman.FELL), new View("vault", 0, 0.5, -26, 180, -6, 22, "ladderman", GateC3Men.Ladderman.VAULT),
         new View("bolt", 0, 0.5, -26, 180, 0, 18, "pavisier", GateC3Men.Pavisier.BOLT), new View("shove", 0, 0.5, -26, 180, 0, 14, "pavisier", GateC3Men.Pavisier.SHOVE),
         new View("pot", 0, 0.5, -26, 180, 0, 12, "pitchman", GateC3Men.Pitchman.POT), new View("fuse", 0, 0.5, -26, 180, 0, 20, "pitchman", GateC3Men.Pitchman.FUSE),
         new View("bash", 0, 0.5, -24, 180, -10, 10, "castellan", GateC3Castellan.BASH), new View("thrust", 0, 0.5, -24, 180, -10, 20, "castellan", GateC3Castellan.THRUST),
         new View("sweep", 0, 0.5, -24, 180, -10, 16, "castellan", GateC3Castellan.SWEEP), new View("plant", 0, 0.5, -24, 180, -10, 24, "castellan", GateC3Castellan.PLANT),
         new View("horn", 0, 0.5, -24, 180, -10, 24, "castellan", GateC3Castellan.HORN));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      ladderman = FloorMob.type("gc3", "ladderman", GateC3Men.Ladderman::new, 0.75F, 2.0F);
      pavisier = FloorMob.type("gc3", "pavisier", GateC3Men.Pavisier::new, 0.95F, 2.1F);
      pitchman = FloorMob.type("gc3", "pitchman", GateC3Men.Pitchman::new, 0.95F, 2.0F);
      castellan = FloorMob.type("gc3", "castellan", GateC3Castellan::new, 1.7F, 4.9F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(ladderman.get(), FloorMob.stats(1.0, 1.0, 0.29).build());
      event.put(pavisier.get(), FloorMob.stats(1.5, 1.1, 0.21).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).build());
      event.put(pitchman.get(), FloorMob.stats(1.4, 1.1, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.3).build());
      event.put(castellan.get(), GateLord.lord(Rank.C, 1.6, 0.23).build());
   }

   @Override
   public int enemies() {
      return 13;
   }

   @Override
   public int sight() {
      return 10;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateC3Siege f = new GateC3Siege(stage);
      int side = f.place.side;
      boolean hold = stage.clear == GateRoll.Clear.HOLD, hunt = stage.clear == GateRoll.Clear.HUNT;
      f.host = stage.prop("host", 0, -8, 128, 0, 0);
      stage.prop("ladders", 0, 0, GateC3Place.OUT + 1, 0, 0);
      for (int[] at : GateC3Place.SLINGS) {
         stage.prop("sling", at[0], 0, at[1], 180, 0);
      }
      for (double[] at : GateC3Place.FIRES) {
         f.fires.add(stage.prop("fire", at[0], 0, at[1], (float)(at[0] * 37), 0));
      }
      for (int s = -1; s <= 1; s += 2) {
         f.flags.add(stage.prop("flag", 20.5 * s, 11.2, GateC3Place.OUT + 1.1, 0, 0));
         f.flags.add(stage.prop("flag", 7.5 * s, 11.2, GateC3Place.BACK - 0.7, 180, 0));
         f.flags.add(stage.prop("pennon", 25 * s, 0, 37, 180, 0));
         f.pot(GateC3Place.POT_X * s, GateC3Place.POT_Z, -s, -0.45);
      }
      double[] t = f.place.table();
      f.supper = stage.prop("supper", t[0], t[1], t[2], 90 * side, 0, 1.8F, 1.4F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            f.found = true;
            stage.sound(SoundEvents.CANDLE_EXTINGUISH, t[0], t[1] + 1, t[2], 1.4F, 0.8F);
            stage.say("supper");
            stage.find(hunter);
         }
      });
      f.grille = stage.prop("grille", 0, 0, -11, 0, 0);
      if (hold) {
         f.open();
         BlockPos at = this.anchor(stage.arrangement);
         f.standard = stage.prop("standard", at.getX(), at.getY(), at.getZ(), 0, 20);
         f.pot(-9, 1, 0.25, 1);
         f.pot(9, 1, -0.25, 1);
         return;
      }
      f.ram = stage.prop("ram", 0, 0, RAM_REST, 0, 0);
      if (hunt) {
         f.open();
      } else {
         f.shut();
      }
      int[] k = {2};
      double ax = 26 * side, az = 27;
      this.lines(stage, f, ladderman.get(), stage.count(hunt ? 2 : 3), ax, az, k);
      this.lines(stage, f, pavisier.get(), stage.count(1), ax, az, k);
      if (!hunt) {
         this.lines(stage, f, pitchman.get(), stage.count(1), ax, az, k);
      }
      int[] r = {0};
      this.roof(stage, f, pavisier.get(), stage.count(hunt ? 1 : 2) + (stage.elites(1) > 1 ? 1 : 0), r);
      this.roof(stage, f, ladderman.get(), stage.count(hunt ? 1 : 3), r);
      this.roof(stage, f, pitchman.get(), stage.count(hunt ? 1 : 2), r);
   }

   private void lines(GateStage stage, GateC3Siege f, EntityType<? extends FloorMob> type, int count, double x, double z, int[] k) {
      for (int i = 0; i < count; i++) {
         double[] at = f.spot(x, z, 10, k);
         stage.add(1, type, at[0], at[1], at[2], GateC3Siege.yaw(-at[0], 43 - at[2]));
      }
   }

   /** On the gatehouse roof, and along the walk towards the mound. */
   private void roof(GateStage stage, GateC3Siege f, EntityType<? extends FloorMob> type, int count, int[] k) {
      double[][] spots = {{4, -14}, {-4, -8}, {0, -11}, {-7, -13}, {7, -9}, {-3, -15}, {8, -14}, {3, -8}, {-8, -9}, {0, -14.5}, {17, -11}, {21, -10}, {24, -12}, {-6, -11}, {6, -11.5}, {19, -12}};
      for (int i = 0; i < count; i++, k[0]++) {
         double[] at = spots[k[0] % spots.length];
         double x = at[0] * f.place.side;
         stage.add(2, type, x, GateC3Place.WALK, at[1], 90 * -f.place.side);
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateC3Siege f = GateC3Siege.of(stage);
      if (f == null) {
         return;
      }
      int two = stage.elites(1) > 1 ? 1 : 0;
      int[] n = switch (wave) {
         case 1 -> new int[] {3, 0, 0};
         case 2 -> new int[] {2, 1, 0};
         case 3 -> new int[] {2, 0, 2};
         case 4 -> new int[] {1, 2 + two, 1};
         case 5 -> new int[] {4, 0, 1};
         default -> new int[] {2, 2, 1 + two};
      };
      int[] k = {wave * 3};
      BlockPos at = this.anchor(stage.arrangement);
      for (int kind = 0, put = 0; kind < 3; kind++) {
         EntityType<? extends FloorMob> type = kind == 0 ? ladderman.get() : kind == 1 ? pavisier.get() : pitchman.get();
         int count = stage.count(n[kind]);
         for (int i = 0; i < count; i++, put++) {
            // out of both lines by turns, nearer ones first
            double[] p = f.spot((put + wave) % 2 == 0 ? 22 : -22, 23, 7, k);
            FloorMob mob = stage.add(stage.waveGroup(), type, p[0], p[1], p[2], GateC3Siege.yaw(at.getX() - p[0], at.getZ() - p[2]));
            if (mob != null) {
               mob.rouse();
            }
         }
      }
      stage.sound(SoundEvents.RAID_HORN.value(), 0, 6, 30, 5.0F, 0.8F + wave * 0.04F);
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateC3Siege f = GateC3Siege.of(stage);
      if (f == null) {
         return;
      }
      boolean hold = stage.clear == GateRoll.Clear.HOLD;
      f.open();
      // from here on whoever comes over the wall comes for the hunters: two at the Standard would have it down in nine seconds
      if (hold) {
         stage.drawn = false;
      }
      double z = hold ? -14 : -20;
      Mob he = stage.lord(PALADIN, 0, 0, z, hold ? 0 : 180);
      if (he == null) {
         he = stage.lord(castellan.get(), 0, 0, z, hold ? 0 : 180);
      }
      stage.sound(SoundEvents.RAID_HORN.value(), 0, 12, -11, 6.0F, 0.6F);
      // the fires along the wall flare, from its ends to the gate
      for (int i = 0; i < 8; i++) {
         double x = 42 - i * 5;
         stage.after(1 + i * 5, () -> {
            for (int s = -1; s <= 1; s += 2) {
               Vec3 at = stage.world(x * s, 13.5, hold ? -8 : -14);
               stage.level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 26, 0.3, 0.7, 0.3, 0.03);
               stage.sound(SoundEvents.FIRECHARGE_USE, x * s, 13, -11, 2.0F, 0.7F);
            }
         });
      }
      stage.after(42, () -> {
         Vec3 at = stage.world(0, 0.4, z);
         Fx.ring(stage.level, at.x, at.y, at.z, GateC3Siege.EMBER);
         stage.sound(SoundEvents.ANVIL_LAND, 0, 1, z, 2.0F, 0.5F);
      });
   }

   @Override
   protected void opened(GateStage stage) {
      GateC3Siege f = GateC3Siege.of(stage);
      if (f != null) {
         f.open();
      }
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      stage.sound(SoundEvents.BELL_BLOCK, 0, 14, -11, 5.0F, 0.6F);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateC3Siege f = GateC3Siege.of(stage);
      if (f == null) {
         return;
      }
      f.phase(phase);
      stage.sound(SoundEvents.RAID_HORN.value(), 0, 14, -11, 6.0F, 0.7F);
      Mob lord = stage.lord();
      if (lord == null) {
         return;
      }
      if (stage.clear == GateRoll.Clear.HUNT) {
         stage.after(30, () -> {
            if (!stage.won && lord.isAlive()) {
               stage.move(lord, 0, 0, -24);
            }
         });
      }
      if (!(lord instanceof GateLord)) {
         // his own body has no turn to show: the siege shows it for him
         Fx.ring(stage.level, lord.getX(), lord.getY() + 0.4, lord.getZ(), GateC3Siege.ICE);
         stage.level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, lord.getX(), lord.getY() + 1.5, lord.getZ(), 50, 0.5, 1.0, 0.5, 0.06);
         for (var hunter : stage.hunters()) {
            if (hunter.distanceToSqr(lord) < 36) {
               Fight.throwBack(hunter, lord.getX(), lord.getZ(), 4, 0.35);
            }
         }
      }
      f.over();
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateC3Siege f = GateC3Siege.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      mercy(stage);
      if (stage.age % 10 == 0 && stage.clear != GateRoll.Clear.HOLD) {
         f.call(1, 26 * f.place.side, 0, 27, 15);
         f.call(2, 6 * f.place.side, GateC3Place.WALK, -11, 20);
      }
      if (f.standard != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.standard.state() != left) {
            f.standard.state(left);
         }
      }
      if (stage.age % 60 == 0) {
         double[] at = GateC3Place.FIRES[stage.age / 60 % GateC3Place.FIRES.length];
         stage.sound(SoundEvents.CAMPFIRE_CRACKLE, at[0], 1, at[1], 2.0F, 0.9F);
      }
      if (stage.age % 700 == 300) {
         // the great host that never comes any nearer
         stage.sound(SoundEvents.RAID_HORN.value(), 0, 5, 70, 5.0F, 0.5F);
      }
      if (stage.age % 9 == 0) {
         double[] at = GateC3Place.FIRES[stage.level.random.nextInt(GateC3Place.FIRES.length)];
         Vec3 w = stage.world(at[0], 1.2, at[1]);
         stage.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, w.x, w.y, w.z, 0, 0.01, 0.06, 0, 1);
      }
      if (stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180 && stage.mood() == NIGHT) {
         stage.mood(LATE);
      }
   }

   /**
    * The paladin's blows break the soul: a fifth of the greatest health for each, and after five of them a hunter has one point left,
    * which no fight with oil and a ram allows. In his own mod it is `soul_fracture`; here it stops at two fifths.
    */
   private static void mercy(GateStage stage) {
      var broken = BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.parse("legendary_monsters:soul_fracture")).orElse(null);
      if (broken == null) {
         return;
      }
      for (var hunter : stage.hunters()) {
         MobEffectInstance has = hunter.getEffect(broken);
         if (has != null && has.getAmplifier() > 1) {
            hunter.removeEffect(broken);
            hunter.addEffect(new MobEffectInstance(broken, has.getDuration(), 1, has.isAmbient(), has.isVisible(), has.showIcon()));
         }
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 260;
   }

   /** Nobody comes, and the sun rises. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateC3Siege f = GateC3Siege.of(stage);
      if (f == null) {
         return;
      }
      if (t == 0) {
         f.open();
      }
      if (t == CALL) {
         stage.sound(SoundEvents.RAID_HORN.value(), 0, 16, -11, 8.0F, 1.0F);
      }
      if (t == NOBODY) {
         // it was only ever fires
         stage.mood(SILENT);
         f.host.state(1);
      }
      if (t == RISES) {
         stage.mood(DAWN);
         for (int i = 0; i < f.fires.size(); i++) {
            FloorProp one = f.fires.get(i);
            stage.after(1 + i * 7, () -> one.state(1));
         }
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 8, -40, 5.0F, 0.7F);
      }
      if (t >= RISES + 10 && (t - RISES - 10) % 12 == 0) {
         int i = (t - RISES - 10) / 12;
         if (i < f.flags.size()) {
            f.flags.get(i).state(1);
            stage.sound(SoundEvents.WOOL_FALL, stage.x(f.flags.get(i).getX()), 4, stage.z(f.flags.get(i).getZ()), 3.0F, 0.6F);
         }
      }
      if (t == 170 || t == 196 || t == 214) {
         // the first bird anyone has heard here
         stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 12, 13, -14, 2.0F, t == 170 ? 1.5F : t == 196 ? 1.78F : 1.68F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateC3Siege.forget(stage);
   }
}
