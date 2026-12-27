package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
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

/** Gate e4, The Wishing Well (docs/gates/e4-wishing-well.md): the bottom of a well as deep as a tower, a thousand years of coins, and what swims in them. */
public final class GateE4 extends GatePlan {
   static DeferredHolder<EntityType<?>, EntityType<GateE4Tuppence>> tuppence;
   static DeferredHolder<EntityType<?>, EntityType<GateE4Dipper>> dipper;
   static DeferredHolder<EntityType<?>, EntityType<GateE4Wellwisher>> wellwisher;
   static DeferredHolder<EntityType<?>, EntityType<GateE4Gulp>> gulp;
   /** The middles of the three groups in arrangement 0; in 1 they are mirrored. */
   private static final double[][] GROUPS = {{-8, 10}, {14, -3}, {-12, -8}};
   /** Who is in a group: how many of each for one hunter (tuppences, dippers, wellwishers). */
   private static final int[][] WHO = {{3, 0, 0}, {2, 1, 1}, {1, 2, 1}};
   /** Where they stand round its middle; more than one hunter needs. */
   private static final double[][] SPOTS = {{0, 0}, {2.6, 1.4}, {-2.4, 1.8}, {0.6, -3}, {-3.2, -1.8}, {3.4, -2}, {0.4, 3.6}, {-1.6, 4.4}, {4.6, 0.4}, {-4.8, 0.6}};

   public GateE4() {
      super("e4", 0x62D8E6);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:gold_nugget", 32, 64), GateSpoils.e("minecraft:lily_pad", 4, 8));
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-37, -6, -37, 37, GateE4Well.TOP + 26, 37);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 2, 20);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, 0);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(0, GateE4Well.TOP, -14);
   }

   @Override
   public double lordReach() {
      return 12.0;
   }

   @Override
   public int fallBelow() {
      // nothing here lets anyone fall
      return -5;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return stage.won && stage.memory.containsKey("full") ? y > GateE4Well.TOP - 0.6 : y > -0.6;
   }

   @Override
   protected BlockPos back(GateStage stage) {
      return stage.memory.containsKey("full") ? new BlockPos(0, GateE4Well.TOP, -13) : this.entry();
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      // the heaps, not the floor and not the wall
      return at.getY() >= 0 && at.getY() < 6 && Math.hypot(at.getX(), at.getZ()) < GateE4Well.WIDE - 2;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateE4Place.build(canvas, arrangement);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.TUFF_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.CHISELED_TUFF_BRICKS);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.DRIPPING_WATER;
   }

   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      // a low kerb on both sides, and what people have thrown at it and missed
      int out = (int)Math.ceil(ring) + 1;
      for (int s = -1; s <= 1; s += 2) {
         for (int i = 0; i < 2; i++) {
            BlockPos at = foot.offset(0, 0, s * (out + i));
            if (level.getBlockState(at).canBeReplaced() && !level.getBlockState(at.below()).canBeReplaced()) {
               level.setBlockAndUpdate(at, (i == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.MOSSY_STONE_BRICK_SLAB).defaultBlockState());
               if (i == 0) {
                  level.setBlockAndUpdate(at.above(), Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE.defaultBlockState());
               }
            }
         }
      }
   }

   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      for (int i = 0; i < 3; i++) {
         double a = level.random.nextDouble() * Math.PI * 2;
         level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y + Math.abs(Math.cos(a)) * ring * 0.9, at.z + Math.sin(a) * ring * 0.9, 1, 0.0, 0.0, 0.0, 0.0);
      }
      if (now % 12 == 0) {
         // a coin falls through now and then
         level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(ParticleTypes.ITEM, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_NUGGET)), at.x, at.y + ring * 0.6, at.z, 2, 0.1, 0.0, 0.3, 0.02);
      }
   }

   // ---------------------------------------------------------------- shapes and pictures

   @Override
   protected void shape(String name, SculptProps s) {
      GateE4Shapes.shape(name, s);
   }

   @Override
   public List<String> shapes() {
      return GateE4Shapes.NAMES;
   }

   @Override
   public double reach(String shape) {
      return shape.equals("falls") ? 40.0 : 20.0;
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 2.2, 20, 180, -4), new View("up", 0, 0.2, 9, 180, -74), new View("heap", -4, 0.2, 3, 200, -4), new View("over", 15, 13, 15, 135, 30), new View("back", 3.5, 0.7, -18, 12, -6),
         new View("wreck", 6, 0.2, -4, 230, -2), new View("wreck1", -5, 0.2, -3, 130, -2), new View("drain", -12, 0.2, 2, 104, -2), new View("drain1", 12, 0.2, 2, 256, -2), new View("meadow", 11, GateE4Well.TOP + 1, 13, 150, 4),
         new View("roll", 3, 0.2, 6, 160, 6, 13, "tuppence", GateE4Tuppence.ROLL), new View("plunge", 3, 0.2, 6, 160, -4, 30, "dipper", GateE4Dipper.PLUNGE), new View("toss", 3, 0.2, 6, 160, 0, 12, "wellwisher", GateE4Wellwisher.TOSS),
         new View("snap", 3, 0.2, 8, 170, -2, 12, "gulp", GateE4Gulp.SNAP), new View("belly", 3, 0.2, 8, 170, -2, 14, "gulp", GateE4Gulp.FLOP), new View("comes", 3, 0.2, 8, 170, 0, 27, "gulp", GateE4Gulp.COMES),
         new View("change", 3, 0.2, 9, 170, -2, 28, "gulp", GateE4Gulp.CHANGE), new View("breathes", 3, 0.2, 9, 170, -2, 40, "gulp", GateE4Gulp.BREATHES), new View("churn", 6, 0.2, 12, 155, 4, 60, "gulp", GateE4Gulp.CHURN));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      tuppence = FloorMob.type("ge4", "tuppence", GateE4Tuppence::new, 1.0F, 0.95F);
      dipper = FloorMob.type("ge4", "dipper", GateE4Dipper::new, 1.15F, 1.6F);
      wellwisher = FloorMob.type("ge4", "wellwisher", GateE4Wellwisher::new, 0.8F, 2.0F);
      gulp = FloorMob.type("ge4", "gulp", GateE4Gulp::new, 3.2F, 3.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(tuppence.get(), FloorMob.stats(0.8, 0.8, 0.27).build());
      event.put(dipper.get(), FloorMob.stats(0.9, 0.9, 0.25).add(Attributes.FLYING_SPEED, 0.4).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(wellwisher.get(), FloorMob.stats(0.8, 0.8, 0.22).build());
      event.put(gulp.get(), GateLord.lord(Rank.E, 1.5, 0.21).build());
   }

   @Override
   public int enemies() {
      return 11;
   }

   @Override
   public int areas() {
      return 3;
   }

   private FloorProp thing(GateStage stage, String name) {
      return stage.level.getEntity(stage.memory.getOrDefault(name, -1)) instanceof FloorProp prop ? prop : null;
   }

   @Override
   protected void begin(GateStage stage) {
      stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      stage.memory.put("knobs", stage.prop("knobs", 0, GateE4Well.heap(0, GateE4Well.HEAPZ), GateE4Well.HEAPZ, 0, 0).getId());
      GateE4Fight.of(stage).lay(stage);
      int side = GateE4Well.side(stage.arrangement);
      stage.prop("silver", side * 32, 1, GateE4Well.DRAIN, side * 90, 0, 0.8F, 0.8F, (coin, hunter) -> {
         if (coin.state() == 0) {
            coin.state(1);
            stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), side * 32, 1, GateE4Well.DRAIN, 1.6F, 1.9F);
            hunter.displayClientMessage(Component.translatable("gatee4.kept"), true);
            stage.find(hunter);
         }
      });
      if (stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      for (int g = 0; g < 3; g++) {
         int n = 0;
         for (int kind = 0; kind < 3; kind++) {
            for (int i = 0; i < stage.count(WHO[g][kind]); i++) {
               this.put(stage, g + 1, g, kind, n++);
            }
         }
      }
   }

   /** One creature in its place in a group. */
   private FloorMob put(GateStage stage, int group, int where, int kind, int n) {
      double way = stage.arrangement == 0 ? 1.0 : -1.0;
      double[] middle = GROUPS[where], spot = SPOTS[n % SPOTS.length];
      double x = way * (middle[0] + spot[0]), z = middle[1] + spot[1], y = 0;
      // no shoulder in the slope beside it
      for (double dx = -0.5; dx <= 0.5; dx += 0.5) {
         for (double dz = -0.5; dz <= 0.5; dz += 0.5) {
            y = Math.max(y, GateE4Well.ground(stage.arrangement, Math.round(x + dx), Math.round(z + dz)));
         }
      }
      float yaw = (float)Math.toDegrees(Math.atan2(-x, z)) + 180.0F;
      return switch (kind) {
         case 0 -> stage.add(group, tuppence.get(), x, y, z, (float)(Sculpt.hash(n, where, 3) * 360));
         case 1 -> stage.add(group, dipper.get(), x, y + 3.0, z, yaw);
         default -> stage.add(group, wellwisher.get(), x, y, z, yaw);
      };
   }

   @Override
   protected void opened(GateStage stage) {
      FloorProp knobs = this.thing(stage, "knobs");
      if (knobs != null) {
         knobs.state(1);
      }
      stage.sound(SoundEvents.CHAIN_PLACE, 0, 3, GateE4Well.HEAPZ, 3.0F, 0.4F);
      stage.sound(SoundEvents.RAVAGER_AMBIENT, 0, 1, GateE4Well.HEAPZ, 1.6F, 0.4F);
      stage.say("stirs");
      Vec3 at = stage.world(0, 2, GateE4Well.HEAPZ);
      GateE4Fight.spray(stage.level, at.x, at.y, at.z, 60, 1.8, 0.1);
   }

   @Override
   protected void lord(GateStage stage) {
      stage.mood(GateE4Well.LORD);
      FloorProp knobs = this.thing(stage, "knobs");
      if (knobs != null) {
         knobs.state(2);
         knobs.passing(16);
      }
      // the heap runs off from the top, and then it comes
      for (int i = 0; i < 3; i++) {
         double above = 2 - i;
         stage.after(4 + i * 6, () -> GateE4Fight.flat(stage, above));
      }
      for (int i = 1; i < 6; i++) {
         stage.after(i * 3, () -> {
            Vec3 at = stage.world(0, 0.6, GateE4Well.HEAPZ);
            GateE4Fight.spray(stage.level, at.x, at.y, at.z, 70, 2.4, 0.15);
            stage.sound(SoundEvents.CHAIN_FALL, 0, 1, GateE4Well.HEAPZ, 2.0F, 0.6F);
         });
      }
      stage.lord(gulp.get(), 0, 0, GateE4Well.HEAPZ, 0);
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.sound(SoundEvents.RAVAGER_ROAR, 0, 3, 0, 2.0F, 0.6F);
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      // never rolled at rank E; the trial can ask for it
      int all = stage.count(2 + wave / 2);
      for (int i = 0; i < all; i++) {
         FloorMob one = this.put(stage, stage.waveGroup(), (i + wave) % 3, i % 3 == 2 ? 1 + wave % 2 : 0, i);
         if (one != null) {
            one.rouse();
         }
      }
   }

   @Override
   protected void tick(GateStage stage) {
      if (stage.won) {
         if (stage.memory.containsKey("full")) {
            GateE4Fight.top(stage);
         }
         return;
      }
      GateE4Fight.of(stage).tick(stage);
      if (stage.age % 90 == 20) {
         // a drop from very high up
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, stage.level.random.nextInt(24) - 12, 1, stage.level.random.nextInt(24) - 12, 2.0F, 0.6F);
      }
      if (stage.age % 230 == 120) {
         stage.sound(SoundEvents.CHAIN_FALL, stage.level.random.nextInt(30) - 15, 0, stage.level.random.nextInt(30) - 15, 0.6F, 0.8F);
      }
      if (stage.clear != GateRoll.Clear.HOLD && stage.age % 5 == 0) {
         this.rouse(stage);
      }
   }

   /** A group wakes when a hunter is near, but not while too many others are still up. */
   private void rouse(GateStage stage) {
      double way = stage.arrangement == 0 ? 1.0 : -1.0;
      for (int g = 1; g <= 3; g++) {
         List<FloorMob> all = stage.group(g);
         if (all.isEmpty() || !all.get(0).asleep()) {
            continue;
         }
         double[] at = GROUPS[g - 1];
         if (stage.awake() + all.size() > stage.most() + 2 || !stage.near(way * at[0], at[1], 10.0)) {
            continue;
         }
         stage.wake(g);
         return;
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return GateE4Well.ENDING;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      if (t == 0) {
         stage.mood(GateE4Well.FILLS);
         GateE4Fight.flat(stage, 0);
         stage.sound(SoundEvents.PLAYER_BURP, 0, 1, 0, 3.0F, 0.3F);
      }
      if (t >= GateE4Well.WISHES && t < 110 && t % 9 == 2) {
         stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 0, 4 + (t - 20) * 0.3, 0, 3.0F, 0.8F + (t - 20) * 0.012F);
      }
      if (t == GateE4Well.GREY) {
         stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0, GateE4Well.TOP - 8, 0, 6.0F, 0.6F);
      }
      if (t == GateE4Well.RAIN) {
         stage.say("fills");
      }
      double water = GateE4Well.water(t);
      if (t >= GateE4Well.RAIN && t < 420 && t % 8 == 0) {
         stage.sound(SoundEvents.WEATHER_RAIN, 0, Math.max(1, water + 2), 0, 1.4F, 1.0F);
      }
      if (t >= GateE4Well.WETS && t < GateE4Well.FULL) {
         GateE4Fight.douse(stage, GateE4Well.water(t - 1) - 0.4, water - 0.4);
         GateE4Fight.carry(stage, water);
         if (t % 26 == 0) {
            stage.sound(SoundEvents.WATER_AMBIENT, 0, water, 0, 1.6F, 0.9F);
         }
      }
      if (t == GateE4Well.FULL) {
         GateE4Fight.fill(stage);
         stage.memory.put("full", t);
         stage.sound(SoundEvents.PLAYER_SPLASH, 0, GateE4Well.TOP, 0, 2.0F, 0.7F);
         GateE4Fight.top(stage);
      }
      if (t == GateE4Well.FULL + 8 || t == GateE4Well.FULL + 30) {
         stage.sound(SoundEvents.PARROT_AMBIENT, t % 20 - 10, GateE4Well.TOP + 6, -20, 1.4F, 1.6F);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateE4Fight.forget(stage);
   }
}
