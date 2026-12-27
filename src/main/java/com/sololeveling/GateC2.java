package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate c2, the Salt Saints (docs/gates/c2-salt-saints.md): a village cut out of rose salt, its people at ordinary things, and the man
 * who carves them. What has a face gets up; what has none yet can be broken.
 */
public final class GateC2 extends GatePlan {
   /** Moods, for fog and light: the rose; the time runs out; it weeps; and it is only a cave. */
   public static final int ROSE = 0, LATE = 1, WEEPING = 2, PALE = 3;
   /** Ticks into the ending: the first water, the face goes from chin to brow, the colour goes. */
   static final int WEEPS = 60, SMOOTH = 90, SMOOTHED = 180, FADES = 185;
   private static DeferredHolder<EntityType<?>, EntityType<GateC2Folk.Neighbour>> neighbour;
   private static DeferredHolder<EntityType<?>, EntityType<GateC2Folk.Chipling>> chipling;
   private static DeferredHolder<EntityType<?>, EntityType<GateC2Folk.Hand>> hand;
   private static DeferredHolder<EntityType<?>, EntityType<GateC2Folk.Likeness>> likeness;
   private static DeferredHolder<EntityType<?>, EntityType<GateC2Carver>> carver;

   public GateC2() {
      super("c2", 0xF0A8A0);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:calcite", 32, 64), GateSpoils.e("minecraft:chiseled_quartz_block", 8, 16), GateSpoils.e("silentgems:rose_quartz", 3, 5));
   }

   static EntityType<GateC2Folk.Neighbour> neighbour() {
      return neighbour.get();
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-54, -9, -53, 54, 39, 52);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 10, 42);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, GateC2Place.SHOP, -22);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      GateC2Place p = GateC2Place.of(arrangement);
      return new BlockPos((int)p.first.x(), p.first.y(), 14);
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear, int arrangement) {
      return clear == GateRoll.Clear.HOLD ? this.anchor(arrangement).offset(0, 0, 5) : this.heart();
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateC2Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.CALCITE, Blocks.PINK_TERRACOTTA, Blocks.STRIPPED_CHERRY_WOOD);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.WHITE_ASH;
   }

   /** Rose dust sinks out of its ring, as from under a chisel. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      double a = now * 0.37, r = ring * (0.2 + 0.7 * Math.abs(Math.sin(now * 0.11)));
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(now % 3 == 0 ? 0xFFF0E8 : 0xF0A8A0).toVector3f(), 1.2F), at.x + Math.cos(a) * r, at.y + Math.abs(Math.sin(a)) * r, at.z, 1, 0.1, 0.3, 0.5, 0);
   }

   @Override
   protected int fallBelow(GateStage stage) {
      return -6;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      double floor = GateC2Place.of(stage.arrangement).ground(x, z);
      return !Double.isNaN(floor) && y > floor - 1.2 && y < floor + 6;
   }

   /** It is a shell of salt round a hollow, and holds because nobody digs in it. Only what stands in the village may be taken apart. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      double floor = GateC2Place.of(stage.arrangement).ground(at.getX(), at.getZ());
      return !Double.isNaN(floor) && at.getY() >= Math.ceil(floor) && at.getY() < floor + 6 && at.getZ() > -10;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateC2Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateC2Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "tears" -> 120.0;
         case "table", "lines", "carver", "crystals", "crack" -> 80.0;
         default -> 48.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("landing", 0, 10.5, 45, 180, 2), new View("gallery", 0, 10.3, 38.5, 180, 0), new View("first", -31, 2.5, 25, 200, -2), new View("second", 14, 0.5, 9, 262, -2), new View("firsteast", 31, 2.5, 25, 160, -2), new View("secondeast", -14, 0.5, 9, 98, -2),
         new View("shop", 13, -1.5, -13, 155, -14), new View("face", 0, -1.5, -14, 180, -22), new View("room", 0, 1.2, 15.6, 0, 10), new View("back", 0, -1.5, -34, 0, -14), new View("arch", -9, 2, 12, 275, -4),
         new View("peel", 0, -2, -16, 180, 2, 14, "neighbour", GateC2Folk.Neighbour.PEEL), new View("leap", 0, -2, -16, 180, 8, 14, "chipling", GateC2Folk.Chipling.LEAP), new View("stab", 0, -2, -16, 180, 4, 14, "hand", GateC2Folk.Hand.STAB),
         new View("shawl", 0, -2, -15, 180, -2, 16, "likeness", GateC2Folk.Likeness.SHAWL), new View("faces", 0, -2, -15, 180, -2, 22, "likeness", GateC2Folk.Likeness.FACES), new View("embrace", 0, -2, -15, 180, -2, 28, "likeness", GateC2Folk.Likeness.EMBRACE),
         new View("chisel", 0, -2, -14, 180, -8, 15, "carver", GateC2Carver.CHISEL), new View("mallet", 0, -2, -14, 180, -8, 33, "carver", GateC2Carver.CHISEL), new View("drive", 0, -2, -14, 180, -8, 30, "carver", GateC2Carver.DRIVE),
         new View("shavings", 0, -2, -14, 180, -8, 22, "carver", GateC2Carver.SHAVINGS), new View("setting", 0, -2, -14, 180, -8, 20, "carver", GateC2Carver.SETTING), new View("grief", 0, -2, -14, 180, -8, 14, "carver", GateC2Carver.GRIEF),
         new View("carve", 0, -2, -14, 180, -8, 18, "carver", GateC2Carver.CARVE), new View("kneel", 0, -2, -14, 180, -8, 30, "carver", GateC2Carver.KNEEL));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      neighbour = FloorMob.type("gc2", "neighbour", GateC2Folk.Neighbour::new, 0.8F, 2.1F);
      chipling = FloorMob.type("gc2", "chipling", GateC2Folk.Chipling::new, 0.8F, 0.9F);
      hand = FloorMob.type("gc2", "hand", GateC2Folk.Hand::new, 1.3F, 1.7F);
      likeness = FloorMob.type("gc2", "likeness", GateC2Folk.Likeness::new, 1.0F, 3.0F);
      carver = FloorMob.type("gc2", "carver", GateC2Carver::new, 1.8F, 5.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(neighbour.get(), FloorMob.stats(1.1, 1.0, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.3).build());
      event.put(chipling.get(), FloorMob.stats(0.4, 0.9, 0.31).build());
      event.put(hand.get(), FloorMob.stats(1.6, 1.1, 0.28).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).build());
      event.put(likeness.get(), FloorMob.stats(6.0, 1.5, 0.24).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(carver.get(), GateLord.lord(Rank.C, 1.6, 0.21).build());
   }

   @Override
   public int enemies() {
      return 12;
   }

   @Override
   public int sight() {
      return 9;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      GateC2Fight f = new GateC2Fight(stage);
      GateC2Place p = f.place;
      boolean hold = stage.clear == GateRoll.Clear.HOLD, hunt = stage.clear == GateRoll.Clear.HUNT;
      for (GateC2Place.Area a : new GateC2Place.Area[] {p.first, p.second}) {
         for (GateC2Place.Person one : p.people(a)) {
            stage.prop(one.shape(), one.x(), a.y(), one.z(), one.yaw(), 0);
         }
      }
      f.tears = stage.prop("tears", 0, GateC2Place.SHOP, GateC2Place.WALL + 1, 0, 0);
      stage.prop("portrait", 2, 2, 21, 180, 0, 0.8F, 0.9F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            stage.sound(SoundEvents.WOOD_HIT, 2, 2, 21, 1.2F, 0.8F);
            stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2, 2, 21, 1.0F, 0.6F);
            stage.say("portrait");
            stage.find(hunter);
         }
      });
      // his own, in the Workshop
      for (double[] b : GateC2Place.BLOCKS) {
         GateC2Fight.Place one = f.place(b[0], GateC2Place.SHOP, b[1], GateC2Fight.yaw(-b[0], -25 - b[1]), 0);
         f.block(one, Math.min(3, (int)b[2] + (stage.red ? 1 : 0)));
      }
      this.unfinished(f, p.first, 1, hold);
      if (hold) {
         BlockPos at = this.anchor(stage.arrangement);
         f.spring = stage.prop("spring", at.getX(), at.getY(), at.getZ(), 0, 20);
         return;
      }
      this.unfinished(f, p.second, 2, false);
      int[] k = {1}, l = {2};
      this.put(stage, f, 1, hand.get(), p.first, k, 1);
      this.put(stage, f, 1, neighbour.get(), p.first, k, stage.count(hunt ? 1 : 2));
      this.put(stage, f, 1, chipling.get(), p.first, k, stage.count(hunt ? 1 : 3));
      int elites = stage.elites(1);
      this.put(stage, f, 2, likeness.get(), p.second, l, elites);
      this.put(stage, f, 2, hand.get(), p.second, l, 1);
      this.put(stage, f, 2, neighbour.get(), p.second, l, Math.max(0, stage.count(hunt ? 1 : 2) - (elites - 1)));
      this.put(stage, f, 2, chipling.get(), p.second, l, stage.count(hunt ? 1 : 2));
      if (!hunt) {
         f.bar();
      }
   }

   /** Two unfinished figures in an area, or four about the spring. */
   private void unfinished(GateC2Fight f, GateC2Place.Area a, int group, boolean four) {
      int s = a.x() < 0 ? 1 : -1;
      double[][] at = four ? new double[][] {{-5, -4}, {5, -4}, {-5, 5}, {5, 5}} : new double[][] {{-7.5, 1.5}, {4.5, -1.5}};
      for (int i = 0; i < at.length; i++) {
         double x = a.x() + at[i][0] * s, z = a.z() + at[i][1];
         f.block(f.place(x, a.y(), z, GateC2Fight.yaw(a.x() - x, a.z() - z), group), four ? i % 2 : 1 + i % 2);
      }
   }

   /** Asleep, at their work among those who have no face. */
   private void put(GateStage stage, GateC2Fight f, int group, EntityType<? extends GateC2Creature> type, GateC2Place.Area area, int[] k, int count) {
      for (int i = 0; i < count; i++) {
         double[] at = f.spot(area, k);
         GateC2Creature mob = stage.add(group, type, at[0], at[1], at[2], GateC2Fight.yaw(area.x() - at[0], area.z() - at[2]) + (k[0] * 47) % 80 - 40);
         if (mob instanceof GateC2Folk.Neighbour one) {
            one.trade(k[0] % 3);
         }
      }
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateC2Fight f = GateC2Fight.of(stage);
      if (f == null) {
         return;
      }
      GateC2Place.Area c = f.place.first;
      int two = stage.elites(1) > 1 ? 1 : 0;
      int[] n = switch (wave) {
         case 1 -> new int[] {2, 1, 0, 0};
         case 2 -> new int[] {2, 1, 1, 0};
         case 3 -> new int[] {1, 2, 1, 0};
         case 4 -> new int[] {2, 0, 0, 1 + two};
         case 5 -> new int[] {3, 2, 1, 0};
         default -> new int[] {2, 2, 1, 0};
      };
      BlockPos spring = this.anchor(stage.arrangement);
      int[] k = {5 + wave * 3};
      for (int kind = 0; kind < 4; kind++) {
         int count = kind >= 2 ? n[kind] : stage.count(n[kind]);
         for (int i = 0; i < count; i++) {
            double[] at = null;
            for (int t = 0; t < 40; t++) {
               at = f.spot(c, k);
               if (Math.hypot(at[0] - spring.getX(), at[2] - spring.getZ()) > 6.5) {
                  break;
               }
            }
            EntityType<? extends GateC2Creature> type = kind == 0 ? chipling.get() : kind == 1 ? neighbour.get() : kind == 2 ? hand.get() : likeness.get();
            GateC2Creature mob = stage.add(stage.waveGroup(), type, at[0], at[1], at[2], GateC2Fight.yaw(spring.getX() - at[0], spring.getZ() - at[2]));
            if (mob != null) {
               if (mob instanceof GateC2Folk.Neighbour one) {
                  one.trade(k[0] % 3);
                  one.fresh();
               }
               mob.rouse();
               Vec3 w = stage.world(at[0], at[1], at[2]);
               f.chips(w.x, w.y + 0.4, w.z, 30, 0.7);
               stage.sound(SoundEvents.CALCITE_BREAK, at[0], at[1], at[2], 1.6F, 0.6F);
            }
         }
      }
      // the floor gives new blocks to work on, half a stage nearer each time
      int blocks = 0;
      for (GateC2Fight.Place one : f.places) {
         if (one.group == 1 && one.figure == null && blocks < 2 && !stage.near(one.x, one.z, 2)) {
            f.block(one, wave >= 4 ? 1 : 0);
            blocks++;
         }
      }
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateC2Fight f = GateC2Fight.of(stage);
      if (f == null) {
         return;
      }
      GateC2Place p = f.place;
      if (stage.clear == GateRoll.Clear.HOLD) {
         stage.lord(carver.get(), p.first.x() - 9 * p.side, p.first.y(), p.first.z() + 1, GateC2Fight.yaw(p.side, 0));
         for (GateC2Fight.Place one : f.places) {
            if (one.group == 1 && !stage.near(one.x, one.z, 2)) {
               f.block(one, 1);
            }
         }
      } else if (stage.clear == GateRoll.Clear.HUNT) {
         // somewhere in the village, at work
         stage.lord(carver.get(), p.second.x(), p.second.y(), p.second.z() + 1, 180);
      } else {
         // before her, his back to those who come
         stage.lord(carver.get(), -2, GateC2Place.SHOP, -33, 180);
      }
      stage.sound(SoundEvents.ANVIL_PLACE, 0, 2, -30, 4.0F, 0.6F);
      stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 8, -34, 5.0F, 0.5F);
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      stage.sound(SoundEvents.ANVIL_PLACE, 0, 4, -30, 6.0F, 0.9F - group * 0.12F);
   }

   @Override
   protected void opened(GateStage stage) {
      GateC2Fight f = GateC2Fight.of(stage);
      if (f != null) {
         double[] m = f.place.mouth();
         f.unbar();
         stage.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, m[0], 1, m[1], 5.0F, 0.5F);
         stage.sound(SoundEvents.GLASS_BREAK, m[0], 1, m[1], 4.0F, 0.6F);
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateC2Fight f = GateC2Fight.of(stage);
      if (f == null) {
         return;
      }
      boolean hold = stage.clear == GateRoll.Clear.HOLD;
      if (stage.clear == GateRoll.Clear.HUNT && stage.lord() != null) {
         stage.after(30, () -> {
            if (!stage.won && stage.lord() != null && stage.lord().isAlive()) {
               stage.move(stage.lord(), -2, GateC2Place.SHOP, -30);
            }
         });
      }
      // new blocks push up out of the floor where places are empty
      stage.after(24, () -> {
         int left = 4;
         for (GateC2Fight.Place one : f.places) {
            if (left > 0 && one.group == (hold ? 1 : 0) && one.figure == null && !stage.near(one.x, one.z, 2.2)) {
               f.block(one, phase >= 3 ? 1 : 0);
               Vec3 w = stage.world(one.x, one.y, one.z);
               f.chips(w.x, w.y + 0.5, w.z, 40, 0.8);
               left--;
            }
         }
         stage.sound(SoundEvents.CALCITE_BREAK, 0, 0, -26, 4.0F, 0.5F);
      });
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateC2Fight f = GateC2Fight.of(stage);
      if (f == null) {
         return;
      }
      f.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 10 == 0 && stage.clear != GateRoll.Clear.HOLD) {
         f.call(1, f.place.first);
         f.call(2, f.place.second);
      }
      if (f.spring != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.spring.state() != left) {
            f.spring.state(left);
         }
      }
      if (stage.lord() == null && stage.age % 160 < 72 && stage.age % 24 == 0) {
         // three strokes, a pause: he is at work somewhere
         stage.sound(SoundEvents.ANVIL_PLACE, 0, 2, -34, 2.6F, 1.3F);
      }
      if (stage.age % 53 == 0) {
         double x = (stage.level.random.nextDouble() - 0.5) * 60, z = (stage.level.random.nextDouble() - 0.5) * 60;
         Vec3 at = stage.world(x, 13, z);
         stage.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 24, 6, 5, 6, 0);
      }
      if (stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180) {
         if (stage.mood() == ROSE) {
            stage.mood(LATE);
         }
         if (stage.age % 30 == 0) {
            this.drips(stage, 3);
         }
      }
   }

   private void drips(GateStage stage, int count) {
      for (int i = 0; i < count; i++) {
         double x = (stage.level.random.nextDouble() - 0.5) * 50, z = -34 + stage.level.random.nextDouble() * 60;
         Vec3 at = stage.world(x, 12 + 6 * stage.level.random.nextDouble(), z);
         stage.level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y, at.z, 4, 0.6, 0.5, 0.6, 0);
         if (i == 0) {
            stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, x, 4, z, 2.0F, 0.8F + 0.4F * stage.level.random.nextFloat());
         }
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 260;
   }

   /** The salt weeps. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateC2Fight f = GateC2Fight.of(stage);
      if (f == null) {
         return;
      }
      if (t == 0) {
         f.unbar();
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 0, 6, -34, 4.0F, 0.6F);
      }
      if (t == 24 || t == 44) {
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 0, 6, -34, 4.0F, 0.8F);
      }
      if (t > 40 && t < 230 && t % 5 == 0) {
         this.drips(stage, 7);
      }
      if (t == WEEPS) {
         stage.mood(WEEPING);
         f.tears.state(1);
         stage.sound(SoundEvents.WATER_AMBIENT, 0, 6, -34, 5.0F, 0.8F);
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER_INTO_CAULDRON, 0, 2, -34, 4.0F, 0.6F);
      }
      if (t > WEEPS && t % 40 == 0) {
         stage.sound(SoundEvents.WATER_AMBIENT, 0, 3, -30, 4.0F, 1.0F);
      }
      int high = GateC2Place.FACE_HIGH - GateC2Place.FACE_LOW + 1;
      if (t >= SMOOTH && t < SMOOTHED) {
         int from = (t - SMOOTH) * high / (SMOOTHED - SMOOTH), to = (t + 1 - SMOOTH) * high / (SMOOTHED - SMOOTH);
         for (int row = from; row < to; row++) {
            int y = GateC2Place.FACE_LOW + row;
            GateC2Place.smooth(stage.level, stage.middle, y);
            Vec3 at = stage.world(-2, y, GateC2Place.WALL + 4);
            stage.level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y, at.z, 26, 6, 0.4, 0.6, 0);
            stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 6, 6, 0.3, 0.4, 0.01);
         }
         if (t % 12 == 0) {
            stage.sound(SoundEvents.SAND_BREAK, 0, 8, -36, 3.0F, 0.5F);
         }
      }
      if (t == FADES) {
         stage.mood(PALE);
         stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 10, -34, 4.0F, 0.9F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateC2Fight.forget(stage);
   }
}
