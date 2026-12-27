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
 * Gate c1, the Moth Observatory (docs/gates/c1-moth-observatory.md): a dome whose shutter was never closed, with the moon caught
 * in it. What is pale goes to the light, and hunters turn the light.
 */
public final class GateC1 extends GatePlan {
   /** Moods, for sky, fog and light: her one night; the time runs out; the shutter closes; and it is dark. */
   public static final int MOONLIT = 0, LATE = 1, SHUTTING = 2, NIGHT = 3;
   /** Ticks into the ending: the glass goes home, the leaves begin and meet, the painted stars. */
   static final int HOME = 60, SHUTS = 100, SHUT = 190, KINDLE = 200;
   private static DeferredHolder<EntityType<?>, EntityType<GateC1Flight.Moth>> moth;
   private static DeferredHolder<EntityType<?>, EntityType<GateC1Flight.Page>> page;
   private static DeferredHolder<EntityType<?>, EntityType<GateC1Flight.Clerk>> clerk;
   private static DeferredHolder<EntityType<?>, EntityType<GateC1Flight.Swaddler>> swaddler;
   private static DeferredHolder<EntityType<?>, EntityType<GateC1Astronomer>> astronomer;

   public GateC1() {
      super("c1", 0xA9C4FF);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:amethyst_shard", 24, 32), GateSpoils.e("minecraft:tinted_glass", 8, 16), GateSpoils.e("silentgear:fine_silk_cloth", 2, 4));
   }

   static EntityType<GateC1Flight.Moth> moth() {
      return moth.get();
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-55, -33, -53, 55, 42, 53);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 42);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, GateC1Place.FLOOR, -10);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      GateC1Place p = GateC1Place.of(arrangement);
      return new BlockPos((int)p.first.x() + 6 * p.side, p.first.y(), (int)p.first.z());
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear, int arrangement) {
      return clear == GateRoll.Clear.HOLD ? this.anchor(arrangement).offset(0, 0, -4) : this.heart();
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateC1Place.of(arrangement).build(canvas);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.CALCITE, Blocks.WAXED_OXIDIZED_CUT_COPPER, Blocks.BLUE_STAINED_GLASS);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.WHITE_ASH;
   }

   /** Pale motes out of its ring, as moths go round a lamp. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      double a = now * 0.21, r = ring * (0.45 + 0.35 * Math.sin(now * 0.037));
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(0xDCE6FF).toVector3f(), 1.3F), at.x + Math.cos(a) * r, at.y + Math.sin(a) * r, at.z, 1, 0.1, 0.1, 0.6, 0);
   }

   @Override
   protected int fallBelow(GateStage stage) {
      return -8;
   }

   @Override
   public float fallCost() {
      return 0.10F;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      double floor = GateC1Place.of(stage.arrangement).ground(x, z);
      return !Double.isNaN(floor) && y > floor - 1.2 && y < floor + 6 && Math.hypot(x, z - GateC1Place.CZ) > 3.4;
   }

   /** Nobody digs away the ways over the clouds, the pier or the walls about the fight. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return at.getY() >= GateC1Place.of(stage.arrangement).second.y() + 2 && GateC1Place.of(stage.arrangement).dome.far(at.getX(), at.getZ()) > 28;
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateC1Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateC1Shapes.carve(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "shutter", "stars", "window" -> 140.0;
         case "glass", "orrery", "cocoons", "astronomer" -> 90.0;
         default -> 40.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("landing", 0, 0.5, 45, 180, -12), new View("first", -14, 1, 34, 118, -6), new View("firsteast", 14, 1, 34, 242, -6), new View("second", -34, 3.5, 2, 168, -8), new View("secondeast", 34, 3.5, 2, 192, -8),
         new View("dome", 9, 4.5, -4, 152, -14), new View("slit", 0, 4.5, -2, 180, -34), new View("bench", 19, 0.5, 41, 200, -6), new View("back", -12, 4.5, -36, 318, -12),
         new View("moth", 0, 4.5, -5, 180, 4, 12, "moth", GateC1Flight.Moth.DIVE), new View("poke", 0, 4.5, -5, 180, 0, 13, "page", GateC1Flight.Page.POKE), new View("lantern", 0, 4.5, -5, 180, 0, 20, "page", GateC1Flight.Page.LANTERN),
         new View("sweep", 0, 4.5, -5, 180, -4, 16, "clerk", GateC1Flight.Page.SWEEP), new View("roll", 0, 4.5, -5, 180, -4, 22, "clerk", GateC1Flight.Page.ROLL),
         new View("thread", 0, 4.5, -5, 180, 0, 20, "swaddler", GateC1Flight.Swaddler.THREAD), new View("fall", 0, 4.5, -5, 180, 0, 40, "swaddler", GateC1Flight.Swaddler.FALL),
         new View("measure", 0, 4.5, -3, 180, -10, 16, "astronomer", GateC1Astronomer.MEASURE), new View("thrust", 0, 4.5, -3, 180, -10, 48, "astronomer", GateC1Astronomer.MEASURE),
         new View("circle", 0, 4.5, -3, 180, -8, 24, "astronomer", GateC1Astronomer.CIRCLE), new View("chart", 0, 4.5, -3, 180, -10, 30, "astronomer", GateC1Astronomer.CHART),
         new View("wings", 0, 4.5, -3, 180, -10, 22, "astronomer", GateC1Astronomer.WINGS), new View("burning", 0, 4.5, -3, 180, -10, 40, "astronomer", GateC1Astronomer.GLASS),
         new View("blind", 0, 4.5, -3, 180, -8, 30, "astronomer", GateC1Astronomer.BLIND));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      moth = FloorMob.type("gc1", "moth", GateC1Flight.Moth::new, 0.95F, 1.0F);
      page = FloorMob.type("gc1", "page", GateC1Flight.Page::new, 0.7F, 2.1F);
      clerk = FloorMob.type("gc1", "clerk", GateC1Flight.Clerk::new, 1.0F, 3.1F);
      swaddler = FloorMob.type("gc1", "swaddler", GateC1Flight.Swaddler::new, 1.4F, 2.4F);
      astronomer = FloorMob.type("gc1", "astronomer", GateC1Astronomer::new, 1.7F, 5.0F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(moth.get(), FloorMob.stats(0.45, 0.9, 0.25).add(Attributes.FLYING_SPEED, 0.5).build());
      event.put(page.get(), FloorMob.stats(1.0, 1.0, 0.27).build());
      event.put(clerk.get(), FloorMob.stats(6.0, 1.5, 0.25).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(swaddler.get(), FloorMob.stats(2.0, 1.2, 0.19).add(Attributes.KNOCKBACK_RESISTANCE, 0.6).build());
      event.put(astronomer.get(), GateLord.lord(Rank.C, 1.6, 0.22).build());
   }

   @Override
   public int enemies() {
      return 13;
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
      GateC1Fight f = new GateC1Fight(stage);
      GateC1Place p = f.place;
      boolean hold = stage.clear == GateRoll.Clear.HOLD, hunt = stage.clear == GateRoll.Clear.HUNT;
      // the great light lies out of the door, towards those who come
      f.glass(true, 0, GateC1Place.FLOOR, GateC1Place.CZ, 0);
      f.glass(false, p.first.x(), p.first.y(), p.first.z(), 0);
      f.glass(false, p.second.x(), p.second.y(), p.second.z(), 0);
      f.shutter = stage.prop("shutter", 0, GateC1Place.FLOOR, GateC1Place.CZ, 0, 0);
      f.stars = stage.prop("stars", 0, GateC1Place.FLOOR, GateC1Place.CZ, 0, 0);
      f.orrery = stage.prop("orrery", p.court.x(), p.court.y(), p.court.z(), 0, 0);
      stage.prop("cocoons", p.house.x(), p.house.y(), p.house.z(), 0, 0);
      f.window = stage.prop("window", -46 * p.side, 6, 120, 0, 0);
      stage.prop("spyglass", p.bench.x(), p.bench.y(), p.bench.z() - 1.5, GateC1Fight.yaw(-p.bench.x(), GateC1Place.CZ + 25 - p.bench.z()), 0, 1.6F, 1.7F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            f.found = true;
            stage.sound(SoundEvents.SPYGLASS_USE, p.bench.x(), p.bench.y() + 1, p.bench.z() - 1.5, 1.2F, 1.0F);
            stage.say("glass");
            stage.find(hunter);
         }
      });
      if (hold) {
         BlockPos at = this.anchor(stage.arrangement);
         f.lamp = stage.prop("lamp", at.getX(), at.getY(), at.getZ(), 0, 20);
         return;
      }
      int[] k = {1}, l = {2};
      int moths = stage.count(hunt ? 2 : 4), pages = stage.count(hunt ? 1 : 2);
      for (int i = 0; i < pages; i++) {
         this.put(stage, f, 1, page.get(), p.first, k);
      }
      for (int i = 0; i < moths; i++) {
         this.put(stage, f, 1, moth.get(), p.first, k);
      }
      int elites = stage.elites(1);
      for (int i = 0; i < elites; i++) {
         this.put(stage, f, 2, clerk.get(), p.second, l);
      }
      int heavy = Math.max(0, stage.count(hunt ? 1 : 2) - (elites - 1));
      for (int i = 0; i < heavy; i++) {
         this.put(stage, f, 2, swaddler.get(), p.second, l);
      }
      if (!hunt) {
         for (int i = 0; i < stage.count(1); i++) {
            this.put(stage, f, 2, page.get(), p.second, l);
         }
      }
      for (int i = 0; i < stage.count(hunt ? 2 : 3); i++) {
         this.put(stage, f, 2, moth.get(), p.second, l);
      }
      if (!hunt) {
         f.bar();
      }
   }

   /** Asleep, its face to the glass of its area. */
   private void put(GateStage stage, GateC1Fight f, int group, EntityType<? extends GateC1Creature> type, GateC1Place.Crag crag, int[] k) {
      double[] at = f.spot(crag, k);
      stage.add(group, type, at[0], at[1], at[2], GateC1Fight.yaw(crag.x() - at[0], crag.z() - at[2]));
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      GateC1Fight f = GateC1Fight.of(stage);
      if (f == null) {
         return;
      }
      GateC1Place.Crag c = f.place.first;
      int two = stage.elites(1) > 1 ? 1 : 0;
      int[] n = switch (wave) {
         case 1 -> new int[] {3, 0, 0, 0};
         case 2 -> new int[] {3, 1, 0, 0};
         case 3 -> new int[] {2, 1, 1, 0};
         case 4 -> new int[] {2, 0, 0, 1 + two};
         case 5 -> new int[] {3, 2, 1, 0};
         default -> new int[] {2, 2, 1, 0};
      };
      int put = 0;
      BlockPos lamp = this.anchor(stage.arrangement);
      int[] k = {5 + wave * 3};
      for (int kind = 0; kind < 4; kind++) {
         int count = kind == 3 ? n[3] : stage.count(n[kind]);
         for (int i = 0; i < count; i++, put++) {
            double x, y, z;
            if (kind == 0) {
               // over the edge, out of the clouds
               double a = Math.PI * 2 * (put * 0.31 + wave * 0.17);
               x = c.x() + Math.sin(a) * 15;
               z = c.z() + Math.cos(a) * 15;
               y = c.y() + 5;
            } else {
               double[] at = null;
               for (int t = 0; t < 40; t++) {
                  at = f.spot(c, k);
                  if (Math.hypot(at[0] - lamp.getX(), at[2] - lamp.getZ()) > 7) {
                     break;
                  }
               }
               x = at[0];
               y = at[1];
               z = at[2];
            }
            EntityType<? extends GateC1Creature> type = kind == 0 ? moth.get() : kind == 1 ? page.get() : kind == 2 ? swaddler.get() : clerk.get();
            GateC1Creature mob = stage.add(stage.waveGroup(), type, x, y, z, GateC1Fight.yaw(lamp.getX() - x, lamp.getZ() - z));
            if (mob != null) {
               mob.rouse();
               Vec3 at = stage.world(x, y + 1, z);
               Fx.motes(stage.level, at.x, at.y, at.z, 24, 0.6, 0.15, GateC1Fight.PALE);
               stage.sound(SoundEvents.PHANTOM_FLAP, x, y + 1, z, 1.2F, 1.2F);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateC1Fight f = GateC1Fight.of(stage);
      if (f == null) {
         return;
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         GateC1Place.Crag c = f.place.first;
         GateC1Astronomer he = stage.lord(astronomer.get(), c.x() - 5 * f.place.side, c.y(), c.z() - 4, 0);
         if (he != null) {
            he.flag(GateC1Astronomer.DESCENDS, true);
         }
      } else {
         // by the pier, his back to those who come, looking up
         stage.lord(astronomer.get(), 0, GateC1Place.FLOOR, GateC1Place.CZ + 7, 180);
      }
      stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 12, GateC1Place.CZ, 5.0F, 0.5F);
      stage.sound(SoundEvents.PHANTOM_AMBIENT, 0, 12, GateC1Place.CZ, 3.0F, 0.5F);
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 0, 10, GateC1Place.CZ, 6.0F, 0.9F - group * 0.12F);
   }

   @Override
   protected void opened(GateStage stage) {
      GateC1Fight f = GateC1Fight.of(stage);
      if (f != null) {
         double[] d = f.place.door();
         f.unbar();
         stage.sound(SoundEvents.WOOL_BREAK, d[0], 7, d[1], 4.0F, 0.5F);
         stage.sound(SoundEvents.PHANTOM_FLAP, d[0], 7, d[1], 3.0F, 0.8F);
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      GateC1Fight f = GateC1Fight.of(stage);
      if (f == null) {
         return;
      }
      if (stage.clear == GateRoll.Clear.HUNT && stage.lord() != null) {
         stage.after(30, () -> {
            if (!stage.won && stage.lord() != null && stage.lord().isAlive()) {
               stage.move(stage.lord(), 0, GateC1Place.FLOOR, GateC1Place.CZ + 8);
            }
         });
      }
      GateC1Place.Crag c = stage.clear == GateRoll.Clear.HOLD ? f.place.first : f.place.dome;
      if (phase == 2) {
         for (int i = 0; i < stage.count(2); i++) {
            // down through the slit
            GateC1Flight.Moth one = stage.add(4, moth.get(), c.x() + (i % 3 - 1) * 3, c.y() + 14, c.z() + 8 + i % 2 * 2, 0);
            if (one != null) {
               one.rouse();
            }
         }
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateC1Fight f = GateC1Fight.of(stage);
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
      if (f.lamp != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 4) / 5, 0, 20);
         if (f.lamp.state() != left) {
            f.lamp.state(left);
         }
      }
      if (stage.age % 80 == 0) {
         stage.sound(SoundEvents.BEACON_AMBIENT, 0, 10, GateC1Place.CZ, 4.0F, 0.55F);
      }
      if (stage.age % 47 == 0) {
         // she is a little nearer than she should be: dust in her light
         double a = stage.level.random.nextDouble() * Math.PI * 2, r = 20 * Math.sqrt(stage.level.random.nextDouble());
         Vec3 at = stage.world(Math.cos(a) * r, 14, GateC1Place.CZ + Math.sin(a) * r);
         stage.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 30, 4, 5, 4, 0);
      }
      for (GateC1Glass one : f.glasses) {
         if (one.shines() && stage.age % 3 == 0) {
            Vec3 at = one.at(stage.level.random.nextDouble(), stage.level.random.nextDouble() * 2 - 1, 0.4 + 2 * stage.level.random.nextDouble()), w = stage.world(at.x, at.y, at.z);
            Fx.motes(stage.level, w.x, w.y, w.z, 2, 0.2, 0.02, GateC1Fight.PALE);
         }
      }
      if (stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180 && stage.mood() == MOONLIT) {
         stage.mood(LATE);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 260;
   }

   /** The shutter closes. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateC1Fight f = GateC1Fight.of(stage);
      if (f == null) {
         return;
      }
      double z = GateC1Place.CZ;
      if (t == 0) {
         f.unbar();
         f.glasses.forEach(GateC1Glass::free);
         stage.sound(SoundEvents.PHANTOM_FLAP, 0, 10, z, 4.0F, 0.7F);
      }
      if (t < 60 && t % 4 == 0 && stage.lord() != null) {
         // what sat on him goes up and out
         Vec3 at = stage.lord().position();
         Fx.motes(stage.level, at.x, at.y + 4 + t * 0.35, at.z, 12, 1.0 + t * 0.03, 0.12, GateC1Fight.PALE);
      }
      if (t == HOME) {
         for (GateC1Glass one : f.glasses) {
            one.home(GateC1Glass.LAMPS);
         }
         stage.sound(SoundEvents.GRINDSTONE_USE, 0, 12, z, 3.0F, 0.4F);
      }
      if (t > HOME + 34 && t <= HOME + 34 + 8 * 5 && (t - HOME - 34) % 5 == 0) {
         int left = 8 - (t - HOME - 34) / 5;
         f.glasses.forEach(one -> one.dim(left));
         stage.sound(SoundEvents.CANDLE_EXTINGUISH, 0, 8, z, 3.0F, 0.6F + left * 0.05F);
      }
      if (t == SHUTS) {
         f.shutter.state(1);
         stage.mood(SHUTTING);
         stage.sound(SoundEvents.IRON_DOOR_OPEN, 0, 30, z, 6.0F, 0.4F);
      }
      if (t > SHUTS && t < SHUT && t % 9 == 0) {
         stage.sound(SoundEvents.CHAIN_PLACE, 0, 28, z, 5.0F, 0.5F);
         stage.sound(SoundEvents.COPPER_GRATE_STEP, 0, 28, z, 5.0F, 0.5F);
      }
      if (t == SHUT) {
         stage.sound(SoundEvents.IRON_DOOR_CLOSE, 0, 30, z, 8.0F, 0.4F);
         stage.sound(SoundEvents.ANVIL_LAND, 0, 30, z, 3.0F, 0.4F);
      }
      if (t == KINDLE) {
         stage.mood(NIGHT);
         f.stars.state(1);
         if (f.found) {
            f.window.state(1);
         }
      }
      if (t > KINDLE && t < KINDLE + 6 * GateC1Shapes.SIGNS && (t - KINDLE) % 6 == 0) {
         stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0, 14, z, 3.0F, 0.7F + (t - KINDLE) * 0.012F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateC1Fight.forget(stage);
   }
}
