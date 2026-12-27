package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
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
 * Gate d3, the Mushroom Parish (docs/gates/d3-mushroom-parish.md): a village under great glowing caps where evening service has
 * never been let end. Everything that hurts here goes with the wind. Its Lord is the pack's Warped Fungussus.
 */
public final class GateD3 extends GatePlan {
   /** Moods: the long evening; its last minutes; night at last. */
   public static final int EVENING = 0, LATE = 1, NIGHT = 2;
   static final String FUNGUSSUS = "legendary_monsters:warped_fungussus";
   static DeferredHolder<EntityType<?>, EntityType<GateD3Folk.Chorister>> CHORISTER;
   static DeferredHolder<EntityType<?>, EntityType<GateD3Folk.Sexton>> SEXTON;
   static DeferredHolder<EntityType<?>, EntityType<GateD3Warden>> WARDEN;

   public GateD3() {
      super("d3", 0xFFB45A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:shroomlight", 6, 12), GateSpoils.e("minecraft:red_mushroom_block", 16, 32), GateSpoils.e("farmersdelight:red_mushroom_colony", 2, 4));
   }

   // ---------------------------------------------------------------- what server and picture both know

   /** A bank of spores: ticks it is warned of, blocks a tick it goes, how wide to each side. */
   public static final int WARNS = 36;
   public static final double GOES = 0.5, HALF = 2.8;

   /** How far a cloud has gone with the wind after so many ticks. */
   public static double drift(double t) {
      return 0.05 * t;
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-41, -12, -54, 41, 42, 46);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 37);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, GateD3Place.V, GateD3Place.YARD);
   }

   @Override
   public double lordReach() {
      return 13.0;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateD3Place.build(canvas, arrangement);
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return GateD3Place.out(x, z) < -0.5;
   }

   /** The ground, the caps and the church stay; what stands about on the grass may go. */
   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      return at.getY() * 2 >= GateD3Place.halves(at.getX(), at.getZ()) && GateD3Place.CAPS.stream().noneMatch(c -> Math.hypot(at.getX() - c.x(), at.getZ() - c.z()) < c.stem() + 3) && at.getZ() > GateD3Place.FRONT + 3 && at.getY() < 6;
   }

   @Override
   public int fallBelow() {
      return -9;
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.MOSSY_STONE_BRICKS, Blocks.MUSHROOM_STEM, Blocks.RED_MUSHROOM_BLOCK);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.SPORE_BLOSSOM_AIR;
   }

   /** Spores come out of its ring, and now and then a bar of the hymn. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, at.x, at.y, at.z, 3, 0.4, ring * 0.5, ring * 0.5, 0);
      if (now % 400 < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.BELL_RESONATE, net.minecraft.sounds.SoundSource.AMBIENT, 0.7F, 0.7F);
      }
   }

   // ---------------------------------------------------------------- shapes

   @Override
   public List<String> shapes() {
      return GateD3Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateD3Shapes.make(name, s);
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "bank" -> 60.0;
         case "bell", "doors" -> 50.0;
         case "cloud", "jet", "thread" -> 24.0;
         default -> 12.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("gate", 0, 0.5, 40, 180, 2), new View("hill", 0, 0.5, 29, 180, 0), new View("lane", 0, -3.5, 20, 180, -8), new View("village", 0, -3.5, 7, 0, -12), new View("under", -4, -3.5, 5, 40, -28),
         new View("yard", 0, -3.5, 5, 180, -14), new View("yardback", 0, -3.5, -23, 0, -14), new View("church", 6, -3.5, -14, 150, -20), new View("tower", 0, -3.5, -12, 150, -35), new View("sleeper", -21.5, -3, 10.5, 0, 14), new View("sleepereast", 21.5, -3, 9.5, 0, 14),
         new View("high", 32, 26, 38, 142, 30), new View("roofs", 0, 14, 30, 180, 22),
         new View("sing", 0, -3.5, -5, 180, 2, 26, "chorister", GateD3Folk.Chorister.SING), new View("book", 0, -3.5, -5, 180, 2, 12, "chorister", GateD3Folk.Chorister.BOOK),
         new View("spade", 0, -3.5, -5, 180, 0, 12, "sexton", GateD3Folk.Sexton.SPADE), new View("dig", 0, -3.5, -5, 180, 4, 24, "sexton", GateD3Folk.Sexton.DIG),
         new View("crook", 0, -3.5, -4, 180, -8, 16, "churchwarden", GateD3Warden.CROOK), new View("breath", 0, -3.5, -4, 180, -8, 40, "churchwarden", GateD3Warden.BREATH),
         new View("ring", 0, -3.5, -4, 180, -8, 30, "churchwarden", GateD3Warden.RING), new View("threads", 0, -3.5, -4, 180, -8, 38, "churchwarden", GateD3Warden.THREADS));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      CHORISTER = FloorMob.type("gd3", "chorister", GateD3Folk.Chorister::new, 0.8F, 1.5F);
      SEXTON = FloorMob.type("gd3", "sexton", GateD3Folk.Sexton::new, 1.1F, 1.9F);
      WARDEN = FloorMob.type("gd3", "churchwarden", GateD3Warden::new, 1.5F, 3.7F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(CHORISTER.get(), FloorMob.stats(0.8, 0.9, 0.27).build());
      event.put(SEXTON.get(), FloorMob.stats(1.6, 1.1, 0.22).add(Attributes.KNOCKBACK_RESISTANCE, 0.5).build());
      event.put(WARDEN.get(), GateLord.lord(Rank.D, 1.6, 0.22).build());
   }

   @Override
   public int enemies() {
      return 11;
   }

   @Override
   public int sight() {
      return 9;
   }

   @Override
   public int areas() {
      return 1;
   }

   // ---------------------------------------------------------------- it begins

   /** Where they stand at service: in the lanes and before the doors. Those that do not fit an arrangement are passed over. */
   private static final double[][] CHOIR = {{-9, 15}, {13, 5}, {-13, 2}, {6.5, 5.5}, {-3.5, 8.5}, {15, 14.8}, {-15, 14.5}, {3.5, 11.5}, {4, 18}, {-14, 11}, {-6, 14}, {8, 16}, {14, 9}, {-9, 3.5}, {20, 9}},
      DIGGERS = {{-11.5, 5.5}, {16, 8.6}, {6.5, 16.2}, {2.5, 7.2}, {-6.5, 17}, {-16.5, 13.5}, {13, 2.5}, {18, 12}, {-4, 12}};

   @Override
   protected void begin(GateStage stage) {
      GateD3Service s = new GateD3Service(stage);
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      s.hall = stage.prop("hall", 0, 0, 0, 0, s.state());
      s.bell = stage.prop("bell", GateD3Place.TOWER_X, GateD3Place.V + GateD3Place.BELFRY + 4.4, GateD3Place.TOWER_Z, 0, 0);
      s.doors = stage.prop("doors", 0, GateD3Place.V, GateD3Place.FRONT + 0.2, 0, 0);
      for (double[] at : GateD3Place.RIPE[stage.arrangement]) {
         s.ripe(at[0], at[1]);
      }
      double[] bed = GateD3Place.SLEEPER[stage.arrangement];
      double by = GateD3Place.stands(bed[0], bed[1], 1.6);
      s.sleeper = stage.prop("sleeper", bed[0], by, bed[1], (float)bed[2], 0, 1.4F, 1.2F, (prop, hunter) -> {
         if (prop.state() == 0 && !stage.won) {
            prop.state(1);
            stage.sound(SoundEvents.WOOL_PLACE, bed[0], by, bed[1], 1.2F, 1.2F);
            stage.say("sleeper");
            stage.find(hunter);
         }
      });
      int[] k = {0};
      this.stand(stage, CHORISTER.get(), stage.count(hunt ? 5 : 7), CHOIR, k);
      k[0] = 0;
      this.stand(stage, SEXTON.get(), stage.count(hunt ? 2 : 4), DIGGERS, k);
   }

   private void stand(GateStage stage, EntityType<? extends FloorMob> type, int count, double[][] spots, int[] k) {
      double wide = type.getWidth();
      for (int put = 0, tries = 0; put < count && tries < 200; tries++, k[0]++) {
         double[] at = spots[k[0] % spots.length];
         double turn = k[0] / spots.length * 1.3, more = k[0] / spots.length * 1.7, x = at[0] + Math.sin(turn + k[0]) * more, z = at[1] + Math.cos(turn + k[0]) * more;
         if (!GateD3Place.free(x, z, wide, stage.arrangement)) {
            continue;
         }
         stage.add(1, type, x, GateD3Place.stands(x, z, wide), z, GateD3Service.yaw(-x, GateD3Place.YARD - z));
         put++;
      }
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      GateD3Service s = GateD3Service.of(stage);
      if (s == null) {
         return;
      }
      s.doors.state(1);
      s.ring();
      stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 0, -3, GateD3Place.FRONT, 4.0F, 0.5F);
      Mob he = stage.lord(FUNGUSSUS, 0, GateD3Place.V, GateD3Place.FRONT + 4, 0);
      if (he == null) {
         stage.lord(WARDEN.get(), 0, GateD3Place.V, GateD3Place.FRONT + 4, 0);
      }
      for (int i = 0; i < 6; i++) {
         stage.after(4 + i * 5, () -> {
            Vec3 at = stage.world(0, GateD3Place.V + 1.5, GateD3Place.FRONT + 1.5);
            stage.level.sendParticles(ParticleTypes.WARPED_SPORE, at.x, at.y, at.z, 60, 1.2, 1.2, 0.8, 0.02);
            stage.level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, at.x, at.y, at.z, 30, 1.2, 1.2, 1.2, 0.02);
         });
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      half(stage);
   }

   /** A Lord of this rank has one phase, and a turn at half its health; a red one has its second phase there. It comes once either way. */
   static void half(GateStage stage) {
      GateD3Service s = GateD3Service.of(stage);
      if (s == null || s.phase > 1) {
         return;
      }
      s.phase = 2;
      s.turnWind();
      Mob lord = stage.lord();
      if (lord == null) {
         return;
      }
      if (stage.clear == GateRoll.Clear.HUNT) {
         stage.after(30, () -> {
            if (!stage.won && lord.isAlive()) {
               stage.move(lord, 0, GateD3Place.V, GateD3Place.FRONT + 5);
            }
         });
      }
      if (!(lord instanceof GateLord)) {
         Fx.ring(stage.level, lord.getX(), lord.getY() + 0.4, lord.getZ(), GateD3Service.GREEN);
         for (var hunter : stage.hunters()) {
            if (hunter.distanceToSqr(lord) < 36) {
               Fight.throwBack(hunter, lord.getX(), lord.getZ(), 4, 0.35);
            }
         }
      }
      stage.after(50, () -> {
         if (!stage.won) {
            s.choir();
         }
      });
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      GateD3Service s = GateD3Service.of(stage);
      if (s == null) {
         return;
      }
      s.tick();
      if (stage.won) {
         return;
      }
      if (stage.age % 160 == 20) {
         // the hymn: it has gone round to its first line for longer than anyone here has been alive
         float[] tune = {0.79F, 0.94F, 1.06F, 0.94F, 0.79F, 0.70F, 0.79F};
         for (int i = 0; i < tune.length; i++) {
            float at = tune[i];
            stage.after(1 + i * 16, () -> {
               if (!stage.won) {
                  stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 0, 2, GateD3Place.FRONT - 4, 2.4F, at);
               }
            });
         }
      }
      if (stage.timeLeft() >= 0 && stage.timeLeft() < 20 * 180 && stage.mood() == EVENING) {
         stage.mood(LATE);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 260;
   }

   /** The last amen, and the caps close for the night. */
   @Override
   protected void ending(GateStage stage, int t) {
      GateD3Service s = GateD3Service.of(stage);
      if (s == null) {
         return;
      }
      if (t == 10 || t == 40 || t == 70) {
         s.ring();
      }
      if (t == 60) {
         stage.mood(NIGHT);
         s.hall.state(s.state() | GateD3Service.CLOSING);
      }
      if (t >= 74 && t <= 224) {
         s.dusk((t - 74) / 150.0);
         if (t % 14 == 0) {
            stage.sound(SoundEvents.CANDLE_EXTINGUISH, (t % 5 - 2) * 8, -2, 12 - (t - 74) * 0.24, 3.0F, 0.7F);
         }
         if (t % 24 == 2) {
            stage.sound(SoundEvents.WOOL_PLACE, (t % 7 - 3) * 6, 8, 20 - (t - 74) * 0.3, 5.0F, 0.5F);
         }
      }
      if (t == 200) {
         s.doors.state(2);
         stage.sound(SoundEvents.WOODEN_DOOR_CLOSE, 0, -3, GateD3Place.FRONT, 3.0F, 0.6F);
      }
      if (t == 236) {
         stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 0, 2, GateD3Place.FRONT, 2.0F, 0.53F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateD3Service.forget(stage);
   }
}
