package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Gate d2, The Chained Falls (docs/gates/d2-chained-falls.md): a river hung up on three chains, and the one who was told to hold it for a little while. */
public final class GateD2 extends GatePlan {
   static DeferredHolder<EntityType<?>, EntityType<GateD2Fetter>> fetter;
   static DeferredHolder<EntityType<?>, EntityType<GateD2Gatehand>> gatehand;
   static DeferredHolder<EntityType<?>, EntityType<GateD2Marl>> marl;
   /** Where they lie, group by group, for arrangement 0: the other is the same from the other side. More than one hunter needs. */
   private static final double[][][] FETTERS = {{{-5, 24}, {6, 22}, {-9, 16.5}, {8, 16}, {-17, 28}, {1, 26}, {-19, 19}, {13, 27}}, {{-12, 11}, {15, 11}, {-2, 12}, {3, 14}, {-23, 14}, {-7, 13.5}, {19, 9}}},
      HANDS = {{{-3, 19.5}, {5, 19}, {-10, 21}, {10, 24}}, {{2, 9.5}, {-7, 9.5}, {-14, 14}, {12.5, 14}}};
   /** Where Marl stands at the winch, and where it comes down. */
   static final double[] STANDS = {0, 6, 2.2}, COMES = {0, 0, 13};

   public GateD2() {
      super("d2", 0x5FBFA8);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:chain", 12, 24), GateSpoils.e("minecraft:prismarine_crystals", 6, 12));
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-GateD2Place.SIDE, GateD2Place.LOW, GateD2Place.NORTH, GateD2Place.SIDE, GateD2Place.HIGH, GateD2Place.SOUTH);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 34);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, 14);
   }

   @Override
   public BlockPos chest() {
      return new BlockPos(0, GateD2Falls.TIER[2], -21);
   }

   @Override
   public double lordReach() {
      return 16.0;
   }

   // ---------------------------------------------------------------- the water

   /** Where the water stands now, below 0 if there is none. */
   static double water(GateStage stage) {
      return stage.mood() >= GateD2Falls.ENDS ? GateD2Falls.water(stage.mood(), stage.age - stage.memory.getOrDefault("ends", stage.age)) : GateD2Fight.of(stage).water(stage);
   }

   @Override
   public int fallBelow() {
      return -4;
   }

   @Override
   protected int fallBelow(GateStage stage) {
      // over the head: whoever still stands down there is washed out
      double water = water(stage);
      return water < 2.0 ? this.fallBelow() : (int)Math.ceil(water - 1.6);
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return y > -0.5 && y < 16 && z < GateD2Falls.GATES && z > GateD2Falls.CLIFF && Math.abs(x) < GateD2Falls.wide(z) + 1;
   }

   @Override
   protected boolean safe(GateStage stage, double x, double y, double z) {
      return this.safe(x, y, z) && y > water(stage) + 0.4 && GateD2Falls.tierOf(y) >= this.dry(stage);
   }

   private int dry(GateStage stage) {
      return stage.won ? water(stage) > 1 ? 2 : 0 : GateD2Fight.of(stage).tier;
   }

   @Override
   protected BlockPos back(GateStage stage) {
      int side = GateD2Falls.side(stage.arrangement);
      return switch (this.dry(stage)) {
         case 0 -> this.entry();
         case 1 -> new BlockPos(side * 8, GateD2Falls.TIER[1], GateD2Falls.EDGE1 - 3);
         default -> new BlockPos(-side * 7, GateD2Falls.TIER[2], GateD2Falls.EDGE2 - 3);
      };
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      // the bed is what holds the hunters up
      return false;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateD2Place.build(canvas, arrangement);
   }

   // ---------------------------------------------------------------- its stone in the world

   @Override
   public List<Block> stone() {
      return List.of(Blocks.STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS, Blocks.WAXED_EXPOSED_CUT_COPPER);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.FALLING_WATER;
   }

   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      // a mooring post on each side, one with its chain still on it
      int out = (int)Math.ceil(ring) + 1;
      for (int s = -1; s <= 1; s += 2) {
         BlockPos at = foot.offset(0, 0, s * out);
         if (level.getBlockState(at).canBeReplaced() && !level.getBlockState(at.below()).canBeReplaced()) {
            level.setBlockAndUpdate(at, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
            level.setBlockAndUpdate(at.above(), Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
            level.setBlockAndUpdate(at.above(2), s < 0 ? Blocks.CHAIN.defaultBlockState() : Blocks.SPRUCE_SLAB.defaultBlockState());
            BlockPos by = at.offset(1, 0, 0);
            if (level.getBlockState(by).canBeReplaced() && !level.getBlockState(by.below()).canBeReplaced()) {
               level.setBlockAndUpdate(by, Blocks.MOSS_CARPET.defaultBlockState());
            }
         }
      }
   }

   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      // drops that stop on their way down, all at one height, and then let go
      boolean lets = now % 100 > 84;
      for (int i = 0; i < 6; i++) {
         double z = at.z + (level.random.nextDouble() - 0.5) * ring * 1.5;
         level.sendParticles(lets ? ParticleTypes.SPLASH : ParticleTypes.FALLING_WATER, at.x + (level.random.nextDouble() - 0.5) * 0.4, lets ? at.y - ring + 0.3 : at.y + ring * 0.55, z, lets ? 5 : 1, 0.1, 0.0, 0.1, 0.0);
      }
   }

   // ---------------------------------------------------------------- shapes and pictures

   @Override
   protected void shape(String name, SculptProps s) {
      GateD2Shapes.carve(name, s);
   }

   @Override
   public List<String> shapes() {
      return GateD2Shapes.NAMES;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "hall" -> 250.0;
         case "bollard", "drop", "marl", "bird", "boat" -> 60.0;
         default -> 30.0;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 0.2, 36.5, 180, -20), new View("under", -6, 0.5, 25, 172, -38), new View("winch", 5, 0.5, 15, 148, -8), new View("back", 3, 12.5, -24, 8, 12), new View("over", 16, 24, 32, 155, 20),
         new View("culvert", -22, 0.3, 24, 90, 14), new View("side", 6, 0.5, 26, 262, 0), new View("top", 0, 12.3, -13, 180, -34),
         new View("leap", 3, 0.5, 20, 180, 8, 10, "fetter", GateD2Fetter.LEAP), new View("snap", 3, 0.5, 20, 180, 8, 10, "fetter", GateD2Fetter.SNAP), new View("shove", 3, 0.5, 20, 180, 6, 14, "gatehand", GateD2Gatehand.SHOVE),
         new View("hook", 3, 0.5, 20, 180, 6, 17, "gatehand", GateD2Gatehand.HOOK), new View("marl", 0, 0.5, 25, 180, -4, 10, "marl", FloorMob.REST), new View("crank", 0, 0.5, 25, 180, 0, 16, "marl", GateD2Marl.CRANK),
         new View("anchor", 0, 0.5, 25, 180, 0, 16, "marl", GateD2Marl.ANCHOR), new View("sluice", 0, 0.5, 25, 180, 0, 40, "marl", GateD2Marl.SLUICE), new View("whirl", 0, 0.5, 25, 180, 0, 30, "marl", GateD2Marl.WHIRL),
         new View("bound", 0, 0.5, 25, 180, 0, 40, "marl", GateD2Marl.BOUND), new View("breaks", 0, 0.5, 25, 180, -8, 24, "marl", GateD2Marl.BREAKS));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      fetter = FloorMob.type("gd2", "fetter", GateD2Fetter::new, 0.9F, 0.95F);
      gatehand = FloorMob.type("gd2", "gatehand", GateD2Gatehand::new, 1.0F, 2.3F);
      marl = FloorMob.type("gd2", "marl", GateD2Marl::new, 2.4F, 4.4F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(fetter.get(), FloorMob.stats(0.6, 0.9, 0.3).build());
      event.put(gatehand.get(), FloorMob.stats(1.4, 1.0, 0.24).build());
      event.put(marl.get(), GateLord.lord(Rank.D, 1.6, 0.2).build());
   }

   @Override
   public int enemies() {
      return 11;
   }

   @Override
   public int areas() {
      return 2;
   }

   @Override
   protected void begin(GateStage stage) {
      stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      GateD2Fight.of(stage).lay(stage);
      int side = GateD2Falls.side(stage.arrangement);
      stage.prop("boat", -side * 28, 0, GateD2Place.CULVERT, side * 70, 0, 1.2F, 0.9F, (boat, hunter) -> {
         if (boat.state() == 0) {
            boat.state(1);
            stage.sound(SoundEvents.BOOK_PAGE_TURN, -side * 28, 0, GateD2Place.CULVERT, 1.4F, 1.2F);
            stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), -side * 28, 0, GateD2Place.CULVERT, 0.8F, 1.4F);
            stage.find(hunter);
         }
      });
      if (stage.clear != GateRoll.Clear.HUNT) {
         stage.memory.put("seated", stage.prop("marl", STANDS[0], STANDS[1], STANDS[2], 0, 0, 2.4F, 4.4F, (prop, hunter) -> {
            Vec3 at = stage.world(STANDS[0], STANDS[1] + 2.5, STANDS[2] + 1.0);
            stage.level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 8, 0.6, 0.8, 0.3, 0.1);
            stage.sound(SoundEvents.SHIELD_BLOCK, STANDS[0], STANDS[1] + 2, STANDS[2], 1.0F, 0.5F);
         }).getId());
      }
      if (stage.clear == GateRoll.Clear.HOLD) {
         return;
      }
      int fetters = stage.count(7), hands = stage.count(4), more = Math.min(fetters / 2, stage.elites(0));
      for (int i = 0; i < fetters; i++) {
         // four before the bollards, three behind them
         int group = i % 7 < 4 ? 0 : 1, at = i / 7 * (group == 0 ? 4 : 3) + (group == 0 ? i % 7 : i % 7 - 4);
         this.put(stage, group + 1, i < more, FETTERS[group], at, i);
      }
      for (int i = 0; i < hands; i++) {
         this.put(stage, i % 2 + 1, true, HANDS[i % 2], i / 2, i + 40);
      }
   }

   private FloorMob put(GateStage stage, int group, boolean hand, double[][] all, int i, int seed) {
      double[] at = all[i % all.length];
      double more = i / all.length * 1.3, x = at[0] + more, z = at[1] - more;
      float yaw = (float)(Sculpt.hash(seed, 5, 2) * 80 - 40);
      x *= GateD2Falls.side(stage.arrangement);
      return hand ? stage.add(group, gatehand.get(), x, 0, z, yaw) : stage.add(group, fetter.get(), x, 0, z, yaw);
   }

   @Override
   protected void cleared(GateStage stage, int group) {
      if (group == 1) {
         stage.wake(2);
      }
   }

   @Override
   protected void opened(GateStage stage) {
      // the winch stops. That is the first thing it has not heard for a hundred years
      stage.sound(SoundEvents.CHAIN_FALL, 0, 7, 4, 4.0F, 0.4F);
      stage.sound(SoundEvents.BELL_RESONATE, 0, 8, 4, 3.0F, 0.6F);
   }

   @Override
   protected void lord(GateStage stage) {
      if (stage.level.getEntity(stage.memory.getOrDefault("seated", -1)) instanceof FloorProp seated) {
         seated.discard();
      }
      stage.mood(GateD2Falls.LORD);
      stage.lord(marl.get(), STANDS[0], STANDS[1], STANDS[2], 0);
      stage.sound(SoundEvents.BELL_BLOCK, 0, 10, 4, 4.0F, 0.5F);
   }

   @Override
   public boolean ambushes() {
      // it comes by its own chain
      return false;
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.sound(SoundEvents.BELL_BLOCK, 0, 14, -10, 4.0F, 0.4F);
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      // never rolled at rank D; the trial can ask for it
      int all = stage.count(2 + wave);
      for (int i = 0; i < all; i++) {
         FloorMob one = this.put(stage, stage.waveGroup(), i % 3 == 0, i % 3 == 0 ? HANDS[1] : FETTERS[1], i, i + wave * 9);
         if (one != null) {
            one.rouse();
         }
      }
   }

   @Override
   protected void tick(GateStage stage) {
      if (stage.won) {
         return;
      }
      this.rouse(stage);
      GateD2Fight fight = GateD2Fight.of(stage);
      fight.tick(stage);
      if (stage.age % 34 == 0 && stage.mood() == 0) {
         // the winch, up there
         stage.sound(SoundEvents.CHAIN_STEP, 0, 7, 4, 1.6F, 0.5F);
      }
      if (stage.age % 110 == 20) {
         stage.sound(SoundEvents.CHAIN_PLACE, 0, 26, GateD2Falls.CHAINS[Math.min(2, fight.tier)][0], 2.2F, 0.4F);
      }
      if (stage.age % 4 == 0) {
         // it drips from the lowest fold
         double x = -14 + 28 * stage.level.random.nextDouble();
         double[] chain = GateD2Falls.CHAINS[Math.min(2, fight.tier)];
         Vec3 at = stage.world(x, chain[1] - 4, chain[0] + 1);
         stage.level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y, at.z, 1, 0.3, 0.0, 0.3, 0.0);
      }
      if (!stage.memory.containsKey("woke") && stage.group(1).size() * 2 <= stage.count(4) + stage.count(2)) {
         stage.memory.put("woke", 1);
         stage.wake(2);
      }
   }

   /** Who wakes, and when: nobody until a hunter has moved, then whoever is nearest, one after the other. */
   private void rouse(GateStage stage) {
      if (stage.clear == GateRoll.Clear.HOLD || stage.age % 5 != 0 || stage.age < 60) {
         return;
      }
      BlockPos in = this.entry();
      if (stage.age < 200 && stage.hunters().stream().noneMatch(p -> Math.hypot(stage.x(p.getX()) - in.getX(), stage.z(p.getZ()) - in.getZ()) > 4.5)) {
         return;
      }
      FloorMob next = null;
      double near = 1.0E9;
      for (FloorMob mob : stage.group(1)) {
         if (mob.asleep()) {
            for (ServerPlayer hunter : stage.hunters()) {
               double far = mob.distanceTo(hunter);
               if (far < near) {
                  near = far;
                  next = mob;
               }
            }
         }
      }
      if (next != null && (near < 9 || stage.age >= stage.memory.getOrDefault("next", 0))) {
         next.rouse();
         stage.memory.put("next", stage.age + 60);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return GateD2Falls.ENDING;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      if (t == 0) {
         stage.memory.put("ends", stage.age);
         stage.mood(GateD2Falls.ENDS + GateD2Fight.of(stage).tier);
         if (stage.lord() != null) {
            stage.prop("bird", stage.x(stage.lord().getX()), stage.y(stage.lord().getY()) + 4.4, stage.z(stage.lord().getZ()), 0, 0).passing(180);
         }
         stage.sound(SoundEvents.PARROT_AMBIENT, 0, 16, -20, 1.6F, 1.7F);
         stage.sound(SoundEvents.CHAIN_FALL, 0, 13, -20, 3.0F, 0.4F);
      }
      if (t == 20) {
         this.lift(stage);
      }
      if (t == GateD2Falls.LETS) {
         stage.sound(SoundEvents.CHAIN_BREAK, 0, 30, -17, 5.0F, 0.4F);
         stage.sound(SoundEvents.ANVIL_DESTROY, 0, 30, -17, 3.0F, 0.4F);
      }
      if (t == GateD2Falls.LETS + 14) {
         stage.sound(SoundEvents.CHAIN_FALL, 0, 14, -17, 5.0F, 0.4F);
      }
      if (t == GateD2Falls.COMES) {
         stage.sound(SoundEvents.WARDEN_AMBIENT, 0, 50, -38, 5.0F, 0.4F);
      }
      if (t == GateD2Falls.CRASH) {
         stage.sound(SoundEvents.GENERIC_EXPLODE.value(), 0, 12, -36, 4.0F, 0.4F);
         stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0, 12, -36, 5.0F, 0.4F);
         for (int i = 0; i < 20; i++) {
            Vec3 at = stage.world(-15 + 30 * stage.level.random.nextDouble(), 12, -34 + 4 * stage.level.random.nextDouble());
            GateD2Fight.splash(stage.level, at.x, at.y, at.z, 40, 1.4, 0.7);
         }
         for (ServerPlayer one : stage.everyone()) {
            if (stage.z(one.getZ()) < -22) {
               Fight.throwBack(one, one.getX(), one.getZ() - 1.0, 5.0, 0.4);
            }
         }
      }
      if (t > GateD2Falls.CRASH && t % 12 == 0) {
         float loud = 3.4F - 1.6F * Math.min(1.0F, (t - GateD2Falls.CRASH) / 200.0F);
         stage.sound(SoundEvents.WEATHER_RAIN, 0, 13, -34, loud, 0.5F);
         stage.sound(SoundEvents.WATER_AMBIENT, 0, 11, -20, loud, 0.6F);
      }
      if (t > GateD2Falls.CRASH && t % 3 == 0) {
         Vec3 at = stage.world(-14 + 28 * stage.level.random.nextDouble(), 12, -33.5);
         GateD2Fight.splash(stage.level, at.x, at.y, at.z, 16, 1.2, 0.4);
      }
      if (t == GateD2Falls.OPENS) {
         stage.sound(SoundEvents.IRON_DOOR_OPEN, 0, 4, 40, 5.0F, 0.4F);
         stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 0, 4, 40, 5.0F, 0.4F);
         stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 0, 2, 40, 4.0F, 0.4F);
      }
      if (t == GateD2Falls.OPENS + 60) {
         stage.sound(SoundEvents.PARROT_AMBIENT, 14, 18, -14, 1.4F, 1.8F);
         stage.sound(SoundEvents.BELL_BLOCK, 0, 14, 40, 3.0F, 0.9F);
      }
   }

   /** The water is coming: whoever is still further down is brought up to the last tier. */
   private void lift(GateStage stage) {
      for (ServerPlayer one : stage.watchers()) {
         if (stage.y(one.getY()) < GateD2Falls.TIER[2] - 0.6) {
            double[] at = GateD2Fight.spot(stage.arrangement, 2, stage.x(one.getX()), -18);
            Vec3 to = stage.world(at[0], GateD2Falls.TIER[2], at[1]);
            one.fallDistance = 0.0F;
            one.setDeltaMovement(Vec3.ZERO);
            one.teleportTo(stage.level, to.x, to.y, to.z, 180, -20);
         }
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateD2Fight.forget(stage);
   }
}
