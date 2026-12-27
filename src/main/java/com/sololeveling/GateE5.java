package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * Gate e5, The Puppet Cart (docs/gates/e5-puppet-cart.md): a wagon let down into a stage at night, and everything round it
 * hung from one cross in the sky. Cut a string, and what hangs from it drops.
 */
public final class GateE5 extends GatePlan {
   /** Strings and lamps; warnings, which nothing else here is coloured like. */
   static final int GOLD = 0xFFC860, CORAL = 0xFF3D5E;
   /** The two that are let down in a red gate. */
   static final int ENCORE_GROUP = 60;
   /** Moods, for the sky and the light: the show, the encore, the end. */
   public static final int SHOW = 0, ENCORE = 1, CLOSING = 2;
   /** Weights hang so high, fall for so long, and are drawn up again after this. */
   public static final int HIGH = 8, FALLS = 12, LIES = 320, RISES = 34;
   private static final String[] KINDS = {"bag", "whale", "lamp"};

   private static DeferredHolder<EntityType<?>, EntityType<GateE5Hung.Caper>> caper;
   private static DeferredHolder<EntityType<?>, EntityType<GateE5Hung.Major>> major;
   private static DeferredHolder<EntityType<?>, EntityType<GateE5Mother>> mother;
   private static final Map<GateStage, Show> SHOWS = new StageMap<>();

   public GateE5() {
      super("e5", 0x3FB8A8);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:string", 16, 32), GateSpoils.e("minecraft:red_wool", 8, 16), GateSpoils.e("silentgear:fine_silk", 2, 4));
   }

   static EntityType<GateE5Hung.Caper> caper() {
      return caper.get();
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-31, -8, -34, 31, 36, 30);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 24);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, GateE5Place.LOW, GateE5Place.RING_Z);
   }

   @Override
   public double lordReach() {
      return 9.0;
   }

   @Override
   public int fallBelow() {
      return -8;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return GateE5Place.inside(x, z);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateE5Place.build(canvas, arrangement);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.WARPED_PLANKS, Blocks.BIRCH_PLANKS, Blocks.STRIPPED_SPRUCE_LOG);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.WAX_ON;
   }

   @Override
   public List<String> shapes() {
      return GateE5Shapes.NAMES;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateE5Shapes.make(name, s);
   }

   @Override
   public double reach(String shape) {
      return shape.startsWith("line") || shape.equals("noose") || shape.equals("leash") ? 34.0 : 26.0;
   }

   @Override
   public List<View> views() {
      double low = GateE5Place.LOW + 0.5;
      return List.of(new View("entry", 0, 0.5, 24, 180, -12), new View("hollow", 0, 6, 20, 180, 14), new View("benches", 0, low, 13, 180, -6), new View("benches-near", -1.5, low + 0.5, 2, 32, 4),
         new View("ring", 0, low, 3, 180, -16), new View("cart", 0, low + 0.6, -11, 180, -10), new View("weights", 0, low, 2, 180, -40), new View("wheel", -14, low, -13, 215, -6),
         new View("behind", 9, low, -30, 86, 2), new View("child", 3, low + 1, -31.5, 0, 14), new View("back-at-the-way", 0, low + 1, -15, 0, -8), new View("side", 20, 3, 2, 125, 2), new View("above", 0, 26, 14, 180, 52),
         new View("caper", 0, low, 0, 180, -6, 6, "caper", FloorMob.REST), new View("caper-swing", 0, low, 0, 180, -14, 15, "caper", GateE5Hung.Caper.SWING),
         new View("caper-slaps", 0, low, 0, 180, -4, 13, "caper", GateE5Hung.Caper.SLAPS), new View("caper-tangled", 0, low, 0, 180, -4, 14, "caper", GateE5Hung.TANGLED),
         new View("major", 0, low, 0, 180, -6, 6, "major", FloorMob.REST), new View("major-sabre", 0, low, 0, 180, -6, 12, "major", GateE5Hung.Major.SABRE),
         new View("major-roll", 0, low, 0, 180, -6, 21, "major", GateE5Hung.Major.ROLL), new View("mother", 0, low, 0, 180, -12, 6, "mother", FloorMob.REST),
         new View("mother-needle", 0, low, 0, 180, -10, 16, "mother", GateE5Mother.NEEDLE), new View("mother-needle-blow", 0, low, 0, 180, -10, 22, "mother", GateE5Mother.NEEDLE),
         new View("mother-cradle", 0, low + 1, 0, 180, -4, 20, "mother", GateE5Mother.CRADLE), new View("mother-cradle-taut", 0, low + 1, 0, 180, -4, 30, "mother", GateE5Mother.CRADLE),
         new View("mother-catch", 0, low, 0, 180, -10, 16, "mother", GateE5Mother.CATCH), new View("mother-pinned", 0, low, 0, 180, -4, 30, "mother", GateE5Mother.PINNED),
         new View("mother-stumble", 0, low, 0, 180, -6, 20, "mother", GateE5Mother.STUMBLE), new View("mother-fallen", 0, low, 0, 180, -4, 50, "mother", GateE5Mother.FALLEN),
         new View("mother-threads", 0, low, 0, 180, -10, 24, "mother", GateE5Mother.THREADS), new View("mother-encore", 0, low, 0, 180, -10, 24, "mother", GateE5Mother.ENCORE),
         new View("mother-pendulum", 0, low, 0, 180, -10, 20, "mother", GateE5Mother.PENDULUM));
   }

   // ---------------------------------------------------------------- who is here

   @Override
   protected void register() {
      caper = FloorMob.type("ge5", "caper", GateE5Hung.Caper::new, 0.8F, 3.9F);
      major = FloorMob.type("ge5", "major", GateE5Hung.Major::new, 0.9F, 4.7F);
      mother = FloorMob.type("ge5", "mother", GateE5Mother::new, 1.6F, 5.6F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      // no fall hurts what hangs, and nobody steps up on a bench by chance
      event.put(caper.get(), FloorMob.stats(0.8, 0.8, 0.29).build());
      event.put(major.get(), FloorMob.stats(1.5, 1.0, 0.23).add(Attributes.KNOCKBACK_RESISTANCE, 0.4).build());
      event.put(mother.get(), GateLord.lord(Rank.E, 1.5, 0.25).build());
   }

   @Override
   public int enemies() {
      return 8;
   }

   @Override
   public int areas() {
      return 1;
   }

   // ---------------------------------------------------------------- one evening's show

   /** One of the three weights: 0 hung, 1 falling, 2 lying, 3 drawn up. */
   private static final class Weight {
      double x, z;
      FloorProp thing, line;
      int state, since;
      boolean lit;
   }

   /** What is kept about one stage. */
   static final class Show {
      final List<Weight> weights = new ArrayList<>();
      FloorProp hall, curtain;
      boolean woken, open;
      int note;
   }

   static Show show(GateStage stage) {
      return SHOWS.computeIfAbsent(stage, k -> new Show());
   }

   @Override
   protected void ended(GateStage stage) {
      SHOWS.remove(stage);
   }

   @Override
   protected void begin(GateStage stage) {
      SHOWS.remove(stage);
      Show show = show(stage);
      show.hall = stage.prop("hall", 0, 0, 0, 0, stage.arrangement * 10);
      show.curtain = stage.prop("curtain", 0, 0, GateE5Place.FRONT + 0.1, 0, 0);
      double[][] spots = GateE5Place.WEIGHTS[stage.arrangement];
      for (int i = 0; i < spots.length; i++) {
         Weight w = new Weight();
         w.x = spots[i][0];
         w.z = spots[i][1];
         w.thing = stage.prop(KINDS[i], w.x, GateE5Place.LOW, w.z, 40.0F * i - 30.0F, 0);
         w.line = stage.prop("line" + (stage.arrangement * 3 + i), spots[i][2], GateE5Place.LOW, spots[i][3], 0, 0, 1.3F, 3.2F, (line, hunter) -> this.cut(stage, w));
         show.weights.add(w);
      }
      stage.prop("child", 3, -1.0, GateE5Place.FRONT - 8.2, 180, 0, 0.9F, 1.4F, (child, hunter) -> {
         if (child.state() == 0) {
            child.state(1);
            stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 3, 0, GateE5Place.FRONT - 8, 1.2F, 1.5F);
            stage.after(12, () -> stage.find(hunter));
         }
      });
      if (stage.clear != GateRoll.Clear.HOLD) {
         this.audience(stage);
      }
      if (stage.clear != GateRoll.Clear.PURGE) {
         this.curtainUp(stage);
      }
   }

   /** The players: on their benches, or hung out in a row. */
   private void audience(GateStage stage) {
      int n = stage.count(8);
      for (int i = 0; i < n; i++) {
         double x, y, z;
         float yaw;
         if (stage.arrangement == 0) {
            int row = i % 12 / 3;
            int[] bench = GateE5Place.BENCHES[row];
            x = bench[0] + (i % 3 - 1) * 2.0;
            y = GateE5Place.LOW + 0.5;
            // those past the twelfth stand behind the last row
            z = bench[1] + (i >= 12 ? 1.6 : 0.0);
            y = i >= 12 ? GateE5Place.LOW : y;
            yaw = 180.0F;
         } else {
            x = 0.0 + i % 4 * 2.5 + (i >= 8 ? 1.2 : 0.0);
            y = GateE5Place.LOW;
            z = GateE5Place.LINES[i / 4 % 2];
            yaw = i % 2 == 0 ? 0.0F : 180.0F;
         }
         GateE5Hung one = i % 3 == 1 ? stage.add(1, major.get(), x, y, z, yaw) : stage.add(1, caper.get(), x, y, z, yaw);
         if (one != null) {
            one.flag(GateE5Hung.SITS, stage.arrangement == 0 && i < 12);
         }
      }
   }

   private void curtainUp(GateStage stage) {
      Show show = show(stage);
      if (!show.open) {
         show.open = true;
         show.curtain.state(1);
         stage.sound(SoundEvents.WOOL_PLACE, 0, 3, GateE5Place.FRONT, 3.0F, 0.6F);
         stage.sound(SoundEvents.ELYTRA_FLYING, 0, 3, GateE5Place.FRONT, 0.4F, 1.6F);
         stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0, 4, GateE5Place.FRONT, 3.0F, 1.0F);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      this.curtainUp(stage);
      stage.say("curtain");
   }

   @Override
   protected void lord(GateStage stage) {
      this.curtainUp(stage);
      stage.lord(mother.get(), 0, GateE5Place.LOW, GateE5Place.RING_Z - 6, 0);
      stage.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 0, 6, GateE5Place.RING_Z - 6, 3.0F, 0.7F);
      stage.sound(SoundEvents.CHAIN_PLACE, 0, 6, GateE5Place.RING_Z - 6, 2.0F, 0.5F);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.mood(ENCORE);
   }

   /** Rank E never rolls a hold; a trial may ask for one all the same. They are let down round the ring. */
   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int n = Math.min(stage.count(2 + wave), stage.most());
      for (int i = 0; i < n; i++) {
         double a = Math.PI * 2.0 * i / n + wave, x = Math.cos(a) * 9.0, z = GateE5Place.RING_Z + Math.sin(a) * 9.0;
         GateE5Hung one = i % 3 == 1 ? stage.add(stage.waveGroup(), major.get(), x, GateE5Place.LOW, z, 0) : stage.add(stage.waveGroup(), caper.get(), x, GateE5Place.LOW, z, 0);
         if (one != null) {
            one.rouse();
         }
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      Show show = show(stage);
      if (show.curtain == null) {
         return;
      }
      for (Weight w : show.weights) {
         this.weigh(stage, w);
      }
      if (stage.won) {
         return;
      }
      this.music(stage, show, 9);
      if (stage.clear != GateRoll.Clear.HOLD && stage.age % 10 == 0) {
         List<FloorMob> all = stage.group(1);
         long up = all.stream().filter(m -> !m.asleep()).count();
         if (!show.woken && stage.past(16.0)) {
            show.woken = true;
         }
         if (show.woken && up < 3 && !all.isEmpty()) {
            // the first four together, then one for each that falls
            int more = up == 0 && all.size() > 5 ? 4 : 1;
            for (FloorMob one : all) {
               if (more > 0 && one.asleep() && stage.awake() < stage.most()) {
                  one.rouse();
                  more--;
               }
            }
         }
      }
   }

   /** Eight bars of a slow waltz, in semitones over the lowest note of the box; -1 is a rest. */
   private static final int[] TUNE = {12, 16, 19, 24, -1, 19, 17, 14, 17, 21, -1, 17, 16, 19, 24, 23, -1, 19, 21, 17, 14, 12, -1, -1}, BASS = {0, 5, 0, 7, 0, 7, 5, 0};

   private void music(GateStage stage, Show show, int beat) {
      if (stage.age % beat != 0) {
         return;
      }
      int at = show.note++ % TUNE.length;
      if (TUNE[at] >= 0) {
         stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0, 3, GateE5Place.FRONT - 3, 1.5F, pitch(TUNE[at]));
      }
      if (at % 3 == 0) {
         stage.sound(SoundEvents.NOTE_BLOCK_HARP.value(), 0, 3, GateE5Place.FRONT - 3, 0.9F, pitch(BASS[at / 3]));
      }
   }

   private static float pitch(int note) {
      return (float)Math.pow(2.0, (note - 12) / 12.0);
   }

   // ---------------------------------------------------------------- weights

   private void cut(GateStage stage, Weight w) {
      if (w.state != 0 || stage.won) {
         return;
      }
      w.state = 1;
      w.since = 0;
      w.thing.state(1);
      w.line.state(2);
      GateE5Hung.snap(stage.level, w.line.getX(), w.line.getY() + 1.4, w.line.getZ());
      stage.sound(SoundEvents.ELYTRA_FLYING, w.x, 3, w.z, 0.5F, 2.0F);
   }

   private void weigh(GateStage stage, Weight w) {
      w.since++;
      if (stage.won) {
         return;
      }
      Vec3 at = stage.world(w.x, GateE5Place.LOW, w.z);
      if (w.state == 0) {
         // the line of a weight with something worth it under it glows
         if (stage.age % 4 == 0) {
            boolean lit = this.under(stage, at, 2.6).stream().anyMatch(m -> !m.asleep());
            if (lit != w.lit) {
               w.lit = lit;
               w.line.state(lit ? 1 : 0);
               if (lit) {
                  stage.level.playSound(null, w.line.getX(), w.line.getY() + 1, w.line.getZ(), SoundEvents.NOTE_BLOCK_HARP.value(), net.minecraft.sounds.SoundSource.BLOCKS, 1.4F, 1.6F);
               }
            }
         }
      } else if (w.state == 1) {
         if (w.since % 3 == 1) {
            DeepBoss.circle(stage.level, at.x, at.y + 0.15, at.z, 2.4, CORAL, 22);
         }
         if (w.since >= FALLS) {
            w.state = 2;
            w.since = 0;
            w.lit = false;
            w.thing.state(2);
            this.land(stage, w, at);
         }
      } else if (w.state == 2 && w.since >= LIES) {
         w.state = 3;
         w.since = 0;
         w.thing.state(3);
         w.line.state(3);
         stage.sound(SoundEvents.CHAIN_PLACE, w.x, 0, w.z, 1.4F, 0.6F);
      } else if (w.state == 3 && w.since >= RISES) {
         w.state = 0;
         w.since = 0;
         w.thing.state(0);
         w.line.state(0);
      }
   }

   private List<FloorMob> under(GateStage stage, Vec3 at, double wide) {
      return stage.level.getEntitiesOfClass(FloorMob.class, new net.minecraft.world.phys.AABB(at.x - wide, at.y - 1.0, at.z - wide, at.x + wide, at.y + 3.0, at.z + wide),
         m -> m.isAlive() && Math.hypot(m.getX() - at.x, m.getZ() - at.z) <= wide);
   }

   private void land(GateStage stage, Weight w, Vec3 at) {
      ServerLevel level = stage.level;
      level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 0.5F);
      level.playSound(null, at.x, at.y, at.z, SoundEvents.GENERIC_EXPLODE.value(), net.minecraft.sounds.SoundSource.HOSTILE, 0.5F, 1.4F);
      Fx.ring(level, at.x, at.y + 0.2, at.z, 0xE8DCC0);
      Fx.shards(level, at.x, at.y + 0.5, at.z, 40, 1.6, 0.5, 0xC8A878);
      for (FloorMob mob : this.under(stage, at, 2.9)) {
         if (mob instanceof GateE5Mother lord) {
            lord.crushed();
         } else if (!mob.asleep()) {
            stage.hurt(mob, 2.0F);
         }
      }
      for (ServerPlayer player : stage.hunters()) {
         if (Math.hypot(player.getX() - at.x, player.getZ() - at.z) < 2.2 && Math.abs(player.getY() - at.y) < 3.0) {
            stage.hurt(player, 0.12F);
            Fight.throwBack(player, at.x, at.z, 3.0, 0.35);
         }
      }
   }

   // ---------------------------------------------------------------- the end of the show

   @Override
   public int endingTicks() {
      return 260;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      Show show = show(stage);
      if (show.curtain == null) {
         return;
      }
      int z = GateE5Place.FRONT;
      if (t == 0) {
         if (stage.lord() instanceof GateE5Mother lord) {
            lord.quiet();
         }
         show.hall.state(stage.arrangement * 10 + 1);
         for (Weight w : show.weights) {
            // what still hangs is let down
            if (w.state == 0 || w.state == 3) {
               w.thing.state(4);
            }
            w.line.state(4);
         }
         stage.sound(SoundEvents.LEASH_KNOT_BREAK, 0, 4, -7, 3.0F, 0.6F);
      }
      if (t >= 20 && t < 110 && t % 14 == 6) {
         stage.sound(SoundEvents.CHAIN_STEP, 0, 8, -14, 2.0F, 0.6F);
         stage.sound(SoundEvents.LADDER_STEP, 0, 8, -14, 2.0F, 0.6F);
      }
      if (t == 80) {
         show.curtain.state(2);
         stage.mood(CLOSING);
         stage.sound(SoundEvents.WOOL_PLACE, 0, 3, z, 3.0F, 0.5F);
      }
      if (t == 100 || t == 120 || t == 138) {
         stage.sound(SoundEvents.WOOL_STEP, 0, 3, z, 3.0F, 0.5F);
      }
      // a few wooden hands, from benches where nobody sits
      if (t >= 146 && t <= 196) {
         double thin = (t - 146) / 50.0;
         for (int i = 0; i < 3; i++) {
            if (Sculpt.hash(t, i, 61) > 0.62 + 0.36 * thin) {
               stage.sound(SoundEvents.BAMBOO_WOOD_HIT, -7 + 14 * Sculpt.hash(t, i, 62), 0, 8, 1.0F, 1.2F + 0.5F * (float)Sculpt.hash(t, i, 63));
            }
         }
      }
      if (t >= LAMPS && t < LAMPS + 4 * (GateE5Shapes.FEET + GateE5Shapes.ARCH) && (t - LAMPS) % 4 == 0) {
         stage.sound(SoundEvents.CANDLE_EXTINGUISH, 0, 3, z + 2, 2.0F, 1.0F);
      }
      if (t == 252) {
         stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0, 3, z - 3, 2.0F, pitch(12));
      }
   }

   /** When the first lamp goes out, in ticks after the Lord has fallen; one more each fourth tick. */
   public static final int LAMPS = 156;

   /** From a line's peg to where it goes over the cross: for its art. */
   public static double[] span(int line) {
      double[] w = GateE5Place.WEIGHTS[line / 3][line % 3];
      return new double[]{w[0] - w[2], GateE5Shapes.CROSS_Y - GateE5Place.LOW, w[1] - w[3]};
   }
}
