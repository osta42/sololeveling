package com.sololeveling;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Gate e1, The Last Lamp (docs/gates/e1-last-lamp.md): the top of a lighthouse over a sea of fog. What the fog made can only be hurt in the light. */
public final class GateE1 extends GatePlan {
   static DeferredHolder<EntityType<?>, EntityType<GateE1Deckhand>> deckhand;
   static DeferredHolder<EntityType<?>, EntityType<GateE1Rower>> rower;
   static DeferredHolder<EntityType<?>, EntityType<GateE1Wick>> wick;
   /** Where creatures hang, in degrees from south to the east, for each arrangement. */
   private static final int[][] HANDS = {{60, 300, 140, 220, 160, 110, 200}, {110, 250, 60, 290, 180, 150, 210}}, ROWERS = {{255, 20, 200, 330, 125}, {125, 235, 20, 335, 160}};
   /** From how far out they hang, clear of the stones. */
   static final double HUNG = 28.2;
   /** The moods its art knows. */
   public static final int NIGHT = 0, LORD = 1, RED = 2, DAWN = 3;
   /** What the thing on the balcony is told: he walks round, or (with the angle he was at) goes to the north and stands. */
   public static final int WALKS = 0, WAITS = 1;
   /** Degrees a tick he walks. */
   public static final double PACE = 0.32;
   private static final int DARKENS = 90;

   public GateE1() {
      super("e1", 0xFFC860);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:lantern", 4, 8), GateSpoils.e("minecraft:glow_ink_sac", 3, 6), GateSpoils.e("supplementaries:rope", 8, 16));
   }

   @Override
   public BoundingBox room() {
      return new BoundingBox(-32, -42, -32, 32, 32, 32);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 21);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 4, -9);
   }

   @Override
   public double lordReach() {
      return 8.5;
   }

   @Override
   public int fallBelow() {
      return -7;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return y > -4.5 && y < 5.0 && Math.hypot(x, z) < 31.0;
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos at) {
      double d = Math.hypot(at.getX(), at.getZ());
      if (at.getY() >= 4 && d < 7.5 || GateE1Place.bars(stage.arrangement).contains(at)) {
         return false;
      }
      for (double[] lamp : GateE1Light.lamps(stage.arrangement)) {
         if (at.getX() == (int)lamp[0] && at.getZ() == (int)lamp[2] && at.getY() >= lamp[1] - 1 && at.getY() <= lamp[1] + 2) {
            return false;
         }
      }
      // the chest needs its floor
      return !(at.getY() == 3 && Math.hypot(at.getX(), at.getZ() + 9) < 2.5);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateE1Place.build(canvas, arrangement);
   }

   @Override
   public List<Block> stone() {
      return List.of(Blocks.CALCITE, Blocks.POLISHED_DIORITE, Blocks.WAXED_WEATHERED_CUT_COPPER);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.CLOUD;
   }

   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      // a lantern on each side, as at the foot of a harbour stair
      int out = (int)Math.ceil(ring) + 1;
      for (int s = -1; s <= 1; s += 2) {
         BlockPos at = foot.offset(0, 0, s * out);
         if (level.getBlockState(at).canBeReplaced() && !level.getBlockState(at.below()).canBeReplaced()) {
            level.setBlockAndUpdate(at, Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState());
            level.setBlockAndUpdate(at.above(), Blocks.LANTERN.defaultBlockState());
         }
      }
   }

   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      // fog runs out along the ground on both sides
      for (int s = -1; s <= 1; s += 2) {
         double z = at.z + (level.random.nextDouble() - 0.5) * ring * 1.6;
         level.sendParticles(ParticleTypes.CLOUD, at.x + s * 0.4, at.y - ring + 0.4, z, 0, s * 0.09, 0.003, (level.random.nextDouble() - 0.5) * 0.05, 1.0);
      }
      // and every four seconds the light goes round inside
      double a = now % 80 / 80.0 * Math.PI * 2;
      if (now % 160 < 80) {
         DustParticleOptions amber = new DustParticleOptions(Vec3.fromRGB24(this.color & 0xFFFFFF).toVector3f(), 1.7F);
         for (int i = 0; i < 5; i++) {
            level.sendParticles(amber, at.x, at.y + Math.sin(a) * ring * (0.25 + i * 0.16), at.z + Math.cos(a) * ring * (0.25 + i * 0.16), 1, 0.05, 0.05, 0.05, 0.0);
         }
      }
   }

   // ---------------------------------------------------------------- shapes and pictures

   @Override
   protected void shape(String name, SculptProps s) {
      GateE1Shapes.shape(name, s);
   }

   @Override
   public List<String> shapes() {
      return GateE1Shapes.NAMES;
   }

   @Override
   public double reach(String shape) {
      return shape.equals("beam") ? 250.0 : shape.equals("sweep") ? 40.0 : 24.0;
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 0.5, 24, 180, -14), new View("gallery", 22, 0.5, 4, 150, 2), new View("over", 26, 18, 26, 135, 28), new View("stairs", 3, 0.5, -23, -10, -10),
         new View("deck", -11, 4.5, -6, 242, -6), new View("fog", 24, 0.5, -8, 240, 6), new View("ledge", 24.5, 0.5, 7, 250, 26),
         new View("hand", 14, 0.5, 16, 233, 4, 14, "deckhand", GateE1Deckhand.HAND), new View("line", -14, 0.5, 16, 127, 4, 16, "deckhand", GateE1Deckhand.LINE),
         new View("rower", 20, 0.5, -6, 171, 4, 24, "rower", GateE1Rower.AGROUND), new View("oar", 20, 0.5, -6, 171, 4, 12, "rower", GateE1Rower.OAR),
         new View("pole", 9, 4.5, -10, 90, -8, 16, "wick", GateE1Wick.POLE), new View("snuff", 9, 4.5, -10, 90, -8, 20, "wick", GateE1Wick.SNUFF),
         new View("glass", 9, 4.5, -10, 90, -12, 60, "wick", GateE1Wick.GLASS));
   }

   // ---------------------------------------------------------------- creatures

   @Override
   protected void register() {
      deckhand = FloorMob.type("ge1", "deckhand", GateE1Deckhand::new, 0.8F, 2.1F);
      rower = FloorMob.type("ge1", "rower", GateE1Rower::new, 1.5F, 2.1F);
      wick = FloorMob.type("ge1", "wick", GateE1Wick::new, 1.2F, 4.1F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(deckhand.get(), FloorMob.stats(0.7, 1.0, 0.25).build());
      event.put(rower.get(), FloorMob.stats(1.0, 1.1, 0.25).build());
      event.put(wick.get(), GateLord.lord(Rank.E, 1.6, 0.25).build());
   }

   @Override
   public int enemies() {
      return 8;
   }

   @Override
   public int areas() {
      return 1;
   }

   @Override
   protected void begin(GateStage stage) {
      stage.prop("hall", 0, 0, 0, 0, stage.arrangement);
      GateE1Lamp.light(stage);
      FloorProp keeper = stage.prop("wick", 0, 10, 0, 0, WALKS);
      stage.memory.put("keeper", keeper.getId());
      double side = GateE1Place.ledgeSide(stage.arrangement);
      stage.prop("night", side * 30, -4, 0.6, (float)(side * 90), 0, 1.6F, 1.0F, (lamp, hunter) -> {
         if (lamp.state() == 0) {
            lamp.state(1);
            Vec3 at = stage.world(side * 30, -3.4, 0.6);
            stage.level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 10, 0.1, 0.1, 0.1, 0.01);
            stage.sound(SoundEvents.CANDLE_EXTINGUISH, side * 30, -4, 0, 1.4F, 0.8F);
            stage.sound(SoundEvents.BOAT_PADDLE_WATER, side * 33, -6, 0, 1.4F, 0.6F);
            stage.find(hunter);
         }
      });
      if (stage.clear != GateRoll.Clear.PURGE) {
         // rank E only rolls the purge; a trial may ask for more
         return;
      }
      for (BlockPos at : GateE1Place.bars(stage.arrangement)) {
         stage.level.setBlock(stage.middle.offset(at), this.bar(stage, at), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
      }
      int hands = stage.count(5), boats = stage.count(3);
      for (int i = 0; i < hands; i++) {
         double a = Math.toRadians(HANDS[stage.arrangement][i % 7] + i / 7 * 9);
         stage.add(1, deckhand.get(), Math.sin(a) * HUNG, -2.2, Math.cos(a) * HUNG, GateE1Foggy.yaw(-Math.sin(a), -Math.cos(a)));
      }
      for (int i = 0; i < boats; i++) {
         double a = Math.toRadians(ROWERS[stage.arrangement][i % 5] + i / 5 * 14);
         stage.add(1, rower.get(), Math.sin(a) * 28.8, -2.4, Math.cos(a) * 28.8, GateE1Foggy.yaw(Math.cos(a), -Math.sin(a)));
      }
   }

   /** A bar of the grating, joined to its neighbours. */
   private BlockState bar(GateStage stage, BlockPos at) {
      boolean along = GateE1Place.ways(stage.arrangement)[0][1] != 0;
      return Blocks.IRON_BARS.defaultBlockState().setValue(net.minecraft.world.level.block.IronBarsBlock.EAST, along).setValue(net.minecraft.world.level.block.IronBarsBlock.WEST, along)
         .setValue(net.minecraft.world.level.block.IronBarsBlock.NORTH, !along).setValue(net.minecraft.world.level.block.IronBarsBlock.SOUTH, !along);
   }

   @Override
   protected void opened(GateStage stage) {
      // the grating sinks, one row after another
      for (BlockPos at : GateE1Place.bars(stage.arrangement)) {
         stage.after(20 + (6 - at.getY()) * 9, () -> {
            BlockPos there = stage.middle.offset(at);
            if (stage.level.getBlockState(there).is(Blocks.IRON_BARS)) {
               stage.level.levelEvent(2001, there, Block.getId(stage.level.getBlockState(there)));
               stage.level.setBlock(there, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
         });
      }
      for (int[] w : GateE1Place.ways(stage.arrangement)) {
         stage.sound(SoundEvents.IRON_DOOR_OPEN, w[0] * 13, 5, w[1] * 13, 2.0F, 0.5F);
      }
      stage.sound(SoundEvents.CHAIN_BREAK, 0, 8, 0, 3.0F, 0.5F);
      // he has heard it, and goes to the north side to look
      if (stage.level.getEntity(stage.memory.getOrDefault("keeper", -1)) instanceof FloorProp keeper) {
         int at = Math.floorMod((int)Math.round(keeper.since(0.0F) * PACE), 360);
         keeper.state(WAITS | at << 4);
      }
      stage.mood(LORD);
   }

   @Override
   protected void lord(GateStage stage) {
      if (stage.level.getEntity(stage.memory.getOrDefault("keeper", -1)) instanceof FloorProp keeper) {
         keeper.discard();
      }
      stage.mood(LORD);
      stage.lord(wick.get(), 0, 4, -9, 180);
      GateE1Lamp lamp = GateE1Lamp.of(stage);
      if (lamp != null) {
         lamp.faster(0.9, false);
      }
      stage.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(1).value(), 0, 12, 0, 3.0F, 0.6F);
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      stage.mood(RED);
   }

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      // never rolled at rank E; the trial can ask for it
      for (int i = 0; i < stage.count(2 + wave); i++) {
         double a = Math.toRadians(i * 77 + wave * 40);
         FloorMob one = stage.add(stage.waveGroup(), deckhand.get(), Math.sin(a) * HUNG, -2.2, Math.cos(a) * HUNG, GateE1Foggy.yaw(-Math.sin(a), -Math.cos(a)));
         if (one != null) {
            one.rouse();
         }
      }
   }

   @Override
   protected void tick(GateStage stage) {
      GateE1Lamp lamp = GateE1Lamp.of(stage);
      if (lamp != null) {
         lamp.tick();
      }
      if (stage.won) {
         return;
      }
      // the fog horn
      if (stage.age % 640 == 40) {
         double a = Math.toRadians(stage.level.random.nextInt(360));
         stage.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(stage.age % 1280 == 40 ? 0 : 6).value(), Math.sin(a) * 40, -6, Math.cos(a) * 40, 3.4F, 0.5F);
      }
      if (stage.age % 90 == 20) {
         stage.sound(SoundEvents.ELYTRA_FLYING, 0, 14, 0, 0.12F, 0.5F);
      }
      if (stage.clear == GateRoll.Clear.PURGE && stage.age % 5 == 0) {
         this.rouse(stage);
      }
   }

   /** Who comes over the rail, and when: whoever hangs nearest to a hunter, never more at once than the plan says. */
   private void rouse(GateStage stage) {
      List<FloorMob> left = stage.group(1);
      List<FloorMob> asleep = left.stream().filter(FloorMob::asleep).toList();
      if (asleep.isEmpty()) {
         return;
      }
      if (!stage.memory.containsKey("begun")) {
         BlockPos in = this.entry();
         boolean moved = stage.hunters().stream().anyMatch(p -> Math.hypot(stage.x(p.getX()) - in.getX(), stage.z(p.getZ()) - in.getZ()) > 5.0);
         if (stage.age < 60 || !moved && stage.age < 160) {
            return;
         }
         stage.memory.put("begun", stage.age);
      }
      int all = this.enemiesOf(stage), down = all - left.size(), awake = left.size() - asleep.size(), more = 2 * (stage.party - 1);
      int most = 3 + (down >= 2 ? 1 : 0) + (down >= 4 ? 1 : 0) + more;
      if (awake >= most || stage.age < stage.memory.getOrDefault("next", 0)) {
         return;
      }
      long boats = left.stream().filter(m -> m instanceof GateE1Rower && !m.asleep()).count();
      boolean boat = (down >= 2 || stage.age - stage.memory.get("begun") > 900) && boats < 1 + stage.party;
      FloorMob next = null;
      double best = 1e9;
      for (FloorMob one : asleep) {
         boolean isBoat = one instanceof GateE1Rower;
         if (isBoat && !boat) {
            continue;
         }
         for (ServerPlayer hunter : stage.hunters()) {
            // the first boat comes as soon as it may
            double d = one.distanceTo(hunter) - (isBoat && boats == 0 ? 40.0 : 0.0);
            if (d < best) {
               best = d;
               next = one;
            }
         }
      }
      if (next != null) {
         next.rouse();
         stage.memory.put("next", stage.age + (awake < 3 && down == 0 ? 15 : 45));
      }
   }

   private int enemiesOf(GateStage stage) {
      return stage.count(5) + stage.count(3);
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 260;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      GateE1Lamp lamp = GateE1Lamp.of(stage);
      if (lamp == null) {
         return;
      }
      if (t == 0) {
         lamp.stop();
         if (stage.lord() != null) {
            stage.memory.put("hatX", (int)Math.round(stage.x(stage.lord().getX()) * 16));
            stage.memory.put("hatZ", (int)Math.round(stage.z(stage.lord().getZ()) * 16));
            stage.memory.put("hatY", stage.y(stage.lord().getY()) > 2.5 ? 4 : 0);
            stage.memory.put("hatYaw", (int)stage.lord().getYRot());
         }
         stage.sound(SoundEvents.GRINDSTONE_USE, 0, 11, 0, 2.0F, 0.5F);
      }
      if (t == GateE1Light.STOPS) {
         lamp.goOut();
         stage.sound(SoundEvents.FIRE_EXTINGUISH, 0, 13, 0, 4.0F, 0.5F);
         stage.sound(SoundEvents.CANDLE_EXTINGUISH, 0, 8, 0, 4.0F, 0.6F);
      }
      if (t == 60 && stage.memory.containsKey("hatX")) {
         stage.prop("hat", stage.memory.get("hatX") / 16.0, stage.memory.get("hatY"), stage.memory.get("hatZ") / 16.0, stage.memory.get("hatYaw"), 0);
      }
      if (t >= 40 && t < 40 + lamp.storms() * 6 && t % 6 == 4) {
         lamp.last((t - 40) / 6);
      }
      if (t == DARKENS) {
         lamp.out();
         stage.mood(DAWN);
         for (BlockPos at : GateE1Place.lights()) {
            this.gone(stage, at);
         }
      }
      if (t >= 44 && t < 88) {
         this.candles(stage, (t - 44) / 44.0, (t - 43) / 44.0);
      }
      if (t > 50 && t < 120 && t % 3 == 0) {
         Vec3 at = stage.world(0, 13.0, 0);
         stage.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, 1, 0.8, 0.5, 0.8, 0.01);
      }
      if (t == 140) {
         stage.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(2).value(), 36, -4, -20, 4.0F, 0.6F);
      }
      if (t == 182) {
         stage.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0).value(), -30, -4, -34, 4.0F, 0.75F);
      }
      if (t == 160 || t == 205 || t == 236) {
         stage.sound(SoundEvents.PARROT_AMBIENT, 12, 12, t / 10.0 - 20, 1.6F, 1.7F);
      }
      if (t == 120) {
         stage.sound(SoundEvents.AMBIENT_UNDERWATER_EXIT, 0, -20, 0, 3.0F, 0.5F);
      }
   }

   /** The candles of the rails between these two shares of a turn go out. */
   private void candles(GateStage stage, double from, double to) {
      for (int x = -27; x <= 27; x++) {
         for (int z = -27; z <= 27; z++) {
            double d = Math.hypot(x, z), turn = (Math.toDegrees(Math.atan2(x, z)) + 360.0) % 360.0 / 360.0;
            if (turn < from || turn >= to || !(d > 14.5 && d < 17.0 || d > 24.5 && d < 27.0)) {
               continue;
            }
            BlockPos at = stage.middle.offset(x, d < 20.0 ? 5 : 1, z);
            BlockState state = stage.level.getBlockState(at);
            if (GateE1Place.candle(state) && state.getValue(CandleBlock.LIT)) {
               stage.level.setBlock(at, state.setValue(CandleBlock.LIT, false), Block.UPDATE_ALL);
               stage.level.sendParticles(ParticleTypes.SMOKE, at.getX() + 0.5, at.getY() + 0.6, at.getZ() + 0.5, 3, 0.05, 0.1, 0.05, 0.005);
               stage.level.playSound(null, at, SoundEvents.CANDLE_EXTINGUISH, net.minecraft.sounds.SoundSource.HOSTILE, 0.6F, 1.0F);
            }
         }
      }
   }

   private void gone(GateStage stage, BlockPos at) {
      BlockPos there = stage.middle.offset(at);
      if (stage.level.getBlockState(there).is(Blocks.LIGHT)) {
         stage.level.setBlock(there, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
      }
   }

   @Override
   protected void ended(GateStage stage) {
      GateE1Lamp.forget(stage);
   }
}
