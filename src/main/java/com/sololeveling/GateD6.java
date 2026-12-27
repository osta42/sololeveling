package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate d6, The Iron Carousel (docs/gates/d6-iron-carousel.md): a fairground in the rain with nobody on it, and a carousel
 * as wide as a town square that was never told to stop. Its floor turns, faster in each half of the fight; horses charge
 * along its rails. When the Ringmaster has run down, the music does too, and it stops raining.
 */
public final class GateD6 extends GatePlan {
   private static DeferredHolder<EntityType<?>, EntityType<GateD6Crowd.Galloper>> galloper;
   private static DeferredHolder<EntityType<?>, EntityType<GateD6Crowd.DrumHorse>> drumhorse;
   private static DeferredHolder<EntityType<?>, EntityType<GateD6Crowd.Hoopla>> hoopla;
   private static DeferredHolder<EntityType<?>, EntityType<GateD6Ringmaster>> ringmaster;

   /** Moods the art knows: rain, and the night clearing. */
   public static final int RAIN = 0, CLEAR = 1;
   /** Bits of the hall's state: the other arrangement, the ending. */
   public static final int OTHER = 1, ENDING = 2;
   /** In the ending: when the rain stops, when the last bulb goes, when the flute begins. */
   public static final int DRY = 100, LAST = 320, FLUTE = 250;
   private static final int END = 340, SETTLED = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
   private static final double GATE_Z = 11;

   /** What one party's evening remembers. */
   private static final class Evening {
      GateD6Ride ride;
      FloorProp hall, lever, striker, arm, queue;
      final boolean[] awake = new boolean[4];
      int bell, arm2, beat, wait, silent;
      boolean opened, stands;
      Vec3 lord;
      float lordYaw;
   }

   private final Map<GateStage, Evening> evenings = new StageMap<>();

   public GateD6() {
      super("d6", 0xFFD282);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:redstone_lamp", 4, 8), GateSpoils.e("minecraft:firework_rocket", 12, 24), GateSpoils.e("supplementaries:candy", 8, 16));
   }

   private Evening evening(GateStage stage) {
      synchronized (this.evenings) {
         return this.evenings.computeIfAbsent(stage, k -> new Evening());
      }
   }

   GateD6Ride ride(GateStage stage) {
      return this.evening(stage).ride;
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-40, -4, -40, 40, 36, 40);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 34);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 1, -1);
   }

   @Override
   public BlockPos chest() {
      // on the still rim: nothing carries it away
      return new BlockPos(0, 1, 7);
   }

   @Override
   public double lordReach() {
      return 16.0;
   }

   @Override
   public int fallBelow() {
      return -6;
   }

   @Override
   public int sight() {
      return 10;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "rails", "ride" -> 30.0;
         case "ringmaster" -> 18.0;
         default -> 12.0;
      };
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      // what bears the hunters must not be dug away under a floor that turns, and the way round has to stay the way
      return false;
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateD6Fair.build(canvas, arrangement);
   }

   @Override
   public List<String> shapes() {
      return GateD6Shapes.ALL;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateD6Shapes.make(name, s);
   }

   /** Under a roof, where it does not rain. */
   public static boolean covered(int arrangement, double x, double z) {
      return Math.hypot(x, z - GateD6Deck.CZ) < 21.6 || x > -37.6 && x < -19.4 && z > 13.4 && z < 34.6 || Math.hypot(x - GateD6Fair.TENT_X, z - GateD6Fair.TENT_Z) < 12.4;
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 0.6, 34, 180, -8), new View("roundabout", 5, 0.6, 31, 150, 0), new View("dodgems", -21, 0.6, 24, 90, 4), new View("tent", 17.5, 0.6, 30.5, -135, -8), new View("slip", 6, 0.6, 31, 130, -14),
         new View("gate", 0, 0.6, 16, 180, -10), new View("rim", 0, 1.6, 8, 180, -12), new View("deck", 9, 1.6, -4, 150, -14), new View("under", 0, 1.6, -4, 180, -40), new View("engine", -25, 1.6, -6, 125, -2), new View("winter", 27, 1.6, -4, -140, 4),
         new View("back", 0, 1.6, -30, 0, -10), new View("high", 34, 26, 36, 140, 30), new View("charge", 0, 1.6, 2, 180, 0, 20, "galloper", GateD6Crowd.Galloper.STRAIGHT), new View("stamp", 0, 1.6, 2, 180, 0, 12, "galloper", GateD6Crowd.Galloper.STAMP),
         new View("tattoo", 0, 1.6, 2, 180, 0, 18, "drumhorse", GateD6Crowd.Galloper.TATTOO), new View("hoopla", 0, 1.6, 2, 180, 0, 16, "hoopla", GateD6Crowd.Hoopla.THROW), new View("crook", 0, 1.6, 2, 180, 0, 11, "hoopla", GateD6Crowd.Hoopla.CROOK),
         new View("crack", 0, 1.6, 4, 180, -8, 12, "ringmaster", GateD6Ringmaster.CRACK), new View("wheel", 0, 1.6, 4, 180, -8, 22, "ringmaster", GateD6Ringmaster.WHEEL), new View("aboard", 0, 1.6, 4, 180, -8, 14, "ringmaster", GateD6Ringmaster.ABOARD),
         new View("seat", 0, 1.6, 4, 180, -8, 18, "ringmaster", GateD6Ringmaster.SEAT), new View("spent", 0, 1.6, 4, 180, -8, 26, "ringmaster", GateD6Ringmaster.SPENT));
   }

   // ---------------------------------------------------------------- its stone in the world

   @Override
   public List<Block> stone() {
      return List.of(Blocks.WAXED_WEATHERED_CUT_COPPER, Blocks.POLISHED_DEEPSLATE, Blocks.SHROOMLIGHT);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.FALLING_WATER;
   }

   @Override
   protected void drift(net.minecraft.server.level.ServerLevel level, Vec3 at, double ring, long now) {
      // now and then two bars of the waltz, as if from far off
      long t = now % 600;
      if (t < 48) {
         int beat = (int)(t / 8);
         if (now - t + beat * 8L <= now && t % 8 < 4 && TUNE[beat] >= 0) {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.BLOCKS, 0.5F, pitch(TUNE[beat]) * 0.94F);
         }
      }
   }

   // ---------------------------------------------------------------- who is here

   @Override
   protected void register() {
      galloper = FloorMob.type("gd6", "galloper", GateD6Crowd.Galloper::new, 1.3F, 2.2F);
      drumhorse = FloorMob.type("gd6", "drumhorse", GateD6Crowd.DrumHorse::new, 1.7F, 2.9F);
      hoopla = FloorMob.type("gd6", "hoopla", GateD6Crowd.Hoopla::new, 0.9F, 3.0F);
      ringmaster = FloorMob.type("gd6", "ringmaster", GateD6Ringmaster::new, 1.4F, 4.2F);
      NeoForge.EVENT_BUS.addListener(PlayerTickEvent.Pre.class, GateD6Deck::carry);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(galloper.get(), FloorMob.stats(1.2, 1.1, 0.29).build());
      event.put(drumhorse.get(), FloorMob.stats(5.0, 1.3, 0.27).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.8).build());
      event.put(hoopla.get(), FloorMob.stats(0.9, 0.9, 0.25).build());
      event.put(ringmaster.get(), GateLord.lord(Rank.D, 1.5, 0.26).build());
   }

   @Override
   public int enemies() {
      return 10;
   }

   @Override
   public int areas() {
      return 3;
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   @Override
   public int endingTicks() {
      return END;
   }

   /** Where a group stands: G a horse, H a Hoopla Man; x, z and the way it looks. */
   record Spot(char kind, double x, double z, float yaw) {
   }

   static List<Spot> spots(int arrangement, int group) {
      if (arrangement == 0) {
         return switch (group) {
            case 1 -> List.of(new Spot('G', 3.6, 22, 0), new Spot('G', -3.6, 22, 180), new Spot('H', 9, 26, 60));
            case 2 -> List.of(new Spot('G', -29, 21.5, -90), new Spot('H', -35, 21.5, -90), new Spot('H', -26.5, 29.5, -120));
            default -> List.of(new Spot('G', -2, 13.6, 0), new Spot('G', 2, 13.6, 0), new Spot('G', -12, 13.6, -30), new Spot('H', 7, 16, 10));
         };
      }
      return switch (group) {
         case 1 -> List.of(new Spot('G', 1, 28.8, 0), new Spot('H', -5, 29.5, -30));
         case 2 -> List.of(new Spot('G', 28.8, 23, 180), new Spot('G', 21.2, 23, 0), new Spot('H', 25, 30, 130), new Spot('H', 31.6, 25.5, 90));
         default -> List.of(new Spot('G', -2, 13.6, -60), new Spot('G', 2, 13.6, -60), new Spot('G', 9.5, 14, -90), new Spot('H', -3.5, 15.6, -60));
      };
   }

   /** Where a group's middle is, and how near a hunter wakes it. */
   static double[] area(int arrangement, int group) {
      return switch (group) {
         case 1 -> arrangement == 0 ? new double[] {0, 23, 9} : new double[] {0, 28, 9};
         case 2 -> arrangement == 0 ? new double[] {-28.5, 24, 10} : new double[] {25, 23, 10};
         default -> new double[] {0, 14, 9};
      };
   }

   /** Where those stand who come only with a second, third or fourth hunter. */
   private static List<Spot> more(int arrangement, int group) {
      if (arrangement == 0) {
         return switch (group) {
            case 1 -> List.of(new Spot('G', 0.6, 25.8, 90), new Spot('G', -0.6, 18.2, -90), new Spot('H', 6.2, 30, 40));
            case 2 -> List.of(new Spot('G', -29, 27.5, -90), new Spot('H', -35, 29.5, -90), new Spot('H', -23.5, 24, -120));
            default -> List.of(new Spot('G', -15.5, 14.5, -30), new Spot('G', -3.6, 16.9, -10), new Spot('G', 0, 16.6, 0), new Spot('H', 3.4, 16.9, 10));
         };
      }
      return switch (group) {
         case 1 -> List.of(new Spot('G', 3.6, 30.8, 0), new Spot('H', 5.8, 29, 30));
         case 2 -> List.of(new Spot('G', 25, 26.8, 90), new Spot('G', 25, 19.2, -90), new Spot('H', 18.4, 27, -120), new Spot('H', 31, 19, 60));
         default -> List.of(new Spot('G', -12.5, 13.8, -60), new Spot('G', 12.4, 16.3, -90), new Spot('G', 13, 14, -90), new Spot('H', -15, 16, -60));
      };
   }

   /** A group for a party of this size. Beyond four hunters the places are used again: they push each other apart as they wake. */
   static List<Spot> all(int arrangement, int group, java.util.function.IntUnaryOperator count) {
      List<Spot> out = new ArrayList<>();
      for (char kind : new char[] {'G', 'H'}) {
         List<Spot> mine = new ArrayList<>(spots(arrangement, group));
         mine.removeIf(s -> s.kind() != kind);
         int n = count.applyAsInt(mine.size());
         more(arrangement, group).stream().filter(s -> s.kind() == kind).forEach(mine::add);
         for (int i = 0; i < n; i++) {
            out.add(mine.get(i % mine.size()));
         }
      }
      return out;
   }

   private void place(GateStage stage, int group) {
      boolean elite = group > 1 && stage.elites(0) > 0;
      for (Spot s : all(stage.arrangement, group, stage::count)) {
         EntityType<? extends FloorMob> who = elite && s.kind() == 'G' ? drumhorse.get() : kind(s.kind());
         elite &= s.kind() != 'G';
         stage.add(group, who, s.x(), 0, s.z(), s.yaw());
      }
   }

   private static EntityType<? extends FloorMob> kind(char kind) {
      return kind == 'G' ? galloper.get() : hoopla.get();
   }

   // ---------------------------------------------------------------- it begins

   @Override
   protected void begin(GateStage stage) {
      Evening e = this.evening(stage);
      int arr = stage.arrangement;
      e.hall = stage.prop("hall", 0, 0, 0, 0, arr);
      e.ride = new GateD6Ride(stage);
      if (arr == 0) {
         for (int[] car : GateD6Fair.CARS) {
            boolean along = Math.abs(Math.sin(Math.toRadians(car[2]))) < 0.7;
            stage.prop("car", car[0] + (along ? 0 : 0.5), 0, car[1] + (along ? 0.5 : 0), car[2], 0);
         }
      }
      e.queue = stage.prop("queue", 0, 0, GATE_Z, 0, stage.clear == GateRoll.Clear.PURGE ? 0 : 1);
      if (stage.clear == GateRoll.Clear.PURGE) {
         this.shut(stage, true);
      } else {
         e.opened = true;
      }
      e.lever = stage.prop("lever", 0, 1, -8.35, 0, 0, 1.4F, 2.9F, (prop, hunter) -> this.brake(stage, hunter));
      e.striker = stage.prop("striker", -8, 0, 14, 0, 0, 1.6F, 2.4F, (prop, hunter) -> this.strike(stage));
      e.arm = stage.prop("ringarm", 22.0, 1, -14, 90, 0, 3.4F, 3.4F, (prop, hunter) -> this.reach(stage, hunter));
      for (int group = 1; group <= 3; group++) {
         this.place(stage, group);
      }
   }

   private void shut(GateStage stage, boolean there) {
      BlockState state = there ? Blocks.BARRIER.defaultBlockState() : Blocks.AIR.defaultBlockState();
      for (int x = -3; x <= 3; x++) {
         for (int y = 0; y < 10; y++) {
            BlockPos at = stage.middle.offset(x, y, (int)GATE_Z);
            BlockState now = stage.level.getBlockState(at);
            if (there ? now.isAir() : now.is(Blocks.BARRIER)) {
               stage.level.setBlock(at, state, SETTLED);
            }
         }
      }
   }

   @Override
   protected void opened(GateStage stage) {
      Evening e = this.evening(stage);
      e.opened = true;
      e.queue.state(1);
      stage.sound(SoundEvents.IRON_DOOR_OPEN, 0, 2, GATE_Z, 2.5F, 0.6F);
      stage.sound(SoundEvents.BELL_BLOCK, 0, 6, GATE_Z, 3.0F, 1.2F);
      stage.after(18, () -> this.shut(stage, false));
   }

   // ---------------------------------------------------------------- things to use

   private void brake(GateStage stage, ServerPlayer hunter) {
      Evening e = this.evening(stage);
      if (!e.ride.pull()) {
         return;
      }
      e.lever.state(1);
      stage.sound(SoundEvents.PISTON_EXTEND, 0, 2, -8, 2.0F, 0.5F);
      stage.sound(SoundEvents.ANVIL_LAND, 0, 1, -14, 2.0F, 0.4F);
      stage.say("brake");
      for (int k = 0; k < 14; k++) {
         stage.after(1 + k * 3, () -> {
            double a = stage.level.random.nextDouble() * Math.PI * 2;
            Vec3 at = e.ride.place(a, stage.level.random.nextBoolean() ? 12.0 : 20.0);
            Fx.shards(stage.level, at.x, at.y + 0.1, at.z, 6, 0.2, 0.3, 0xFFB040);
            stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.8F, 0.5F);
         });
      }
      if (stage.lord() instanceof GateD6Ringmaster lord && lord.isAlive()) {
         lord.pulled(hunter);
      }
   }

   private void strike(GateStage stage) {
      Evening e = this.evening(stage);
      if (e.bell > 0 || stage.won) {
         return;
      }
      e.bell = 500;
      e.striker.state(1);
      stage.sound(SoundEvents.ANVIL_LAND, -8, 0.5, 14, 1.2F, 0.8F);
      stage.after(12, () -> {
         stage.sound(SoundEvents.BELL_BLOCK, -8, 6.5, 14, 4.0F, 1.0F);
         stage.sound(SoundEvents.BELL_RESONATE, -8, 6.5, 14, 2.0F, 1.2F);
         Vec3 at = stage.world(-8, 6.6, 14);
         Fx.ring(stage.level, at.x, at.y, at.z, GateD6Ride.GOLD);
         for (GateD6Crowd.Galloper one : stage.level.getEntitiesOfClass(GateD6Crowd.Galloper.class, new net.minecraft.world.phys.AABB(at, at).inflate(24.0))) {
            if (one.distanceToSqr(at) < 24.0 * 24.0) {
               one.shy();
            }
         }
      });
   }

   /** The brass ring: only for one who is riding, four seconds at least. From anyone else it draws itself up. */
   private void reach(GateStage stage, ServerPlayer hunter) {
      Evening e = this.evening(stage);
      if (e.arm.state() != 0) {
         return;
      }
      if (e.ride.rode(hunter) >= 80 && e.ride.deck(hunter.getX(), hunter.getY(), hunter.getZ()) == GateD6Deck.OUTER) {
         e.arm.state(2);
         stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 20, 3, -14, 2.0F, 1.5F);
         Vec3 at = stage.world(19.6, 3.1, -14);
         Fx.shards(stage.level, at.x, at.y, at.z, 24, 0.2, 0.3, GateD6Ride.GOLD);
         stage.find(hunter);
      } else {
         e.arm.state(1);
         stage.sound(SoundEvents.CHAIN_PLACE, 20, 3, -14, 1.0F, 1.4F);
         stage.after(60, () -> e.arm.state(0));
      }
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void lord(GateStage stage) {
      Evening e = this.evening(stage);
      GateD6Ringmaster lord = stage.lord(ringmaster.get(), 0, 1, -1, 0);
      if (lord == null) {
         return;
      }
      // the music breaks off in the middle of a bar while he comes down his pole
      e.silent = 46;
      stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0, 9, -1, 3.0F, 0.5F);
      for (int k = 0; k < 5; k++) {
         stage.after(3 + k * 5, () -> stage.sound(SoundEvents.CHAIN_STEP, 0, 6, -1, 2.0F, 1.6F));
      }
      stage.after(26, () -> stage.sound(SoundEvents.ANVIL_LAND, 0, 1, -1, 1.6F, 0.8F));
      for (int k = 0; k < 3; k++) {
         stage.after(36 + k * 4, () -> stage.sound(SoundEvents.SPYGLASS_USE, 0, 3, -1, 2.0F, 0.7F));
      }
      stage.after(46, () -> {
         if (!stage.won && !lord.second()) {
            e.ride.speed(GateD6Deck.FIRST, GateD6Deck.FIRST);
         }
      });
   }

   /** The lever is thrown: the second pace, and in a red gate a worse one. */
   void faster(GateStage stage, boolean red) {
      Evening e = this.evening(stage);
      e.ride.brake = 0;
      e.ride.speed(red ? GateD6Deck.RED_BACK : GateD6Deck.SECOND_BACK, red ? GateD6Deck.RED : GateD6Deck.SECOND);
      e.lever.state(1);
      e.silent = 10;
      stage.sound(SoundEvents.PISTON_EXTEND, 0, 2, -8, 2.5F, 0.5F);
      stage.sound(SoundEvents.ANVIL_LAND, 0, 1, -14, 3.0F, 0.4F);
      stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0, 9, -14, 3.0F, 0.7F);
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      Evening e = this.evening(stage);
      if (e.ride == null) {
         return;
      }
      e.ride.tick();
      if (stage.lord() != null && !stage.lord().isRemoved()) {
         e.lord = stage.lord().position();
         e.lordYaw = stage.lord().yBodyRot;
      }
      if (e.bell > 0 && --e.bell == 0) {
         e.striker.state(0);
      }
      if (e.lever.state() == 1 && e.ride.brakeAgain <= 0 && e.lever.since(0) > 60) {
         e.lever.state(0);
      }
      this.wakes(stage, e);
      this.music(stage, e);
      this.weather(stage);
   }

   private void wakes(GateStage stage, Evening e) {
      if (stage.won || stage.age % 5 != 0) {
         return;
      }
      for (int group = 1; group <= 3; group++) {
         if (e.awake[group]) {
            continue;
         }
         List<FloorMob> all = stage.group(group);
         if (all.isEmpty() || !all.getFirst().asleep()) {
            // struck awake: then all of them are
            e.awake[group] = true;
            stage.wake(group);
            continue;
         }
         double[] area = area(stage.arrangement, group);
         if (stage.near(area[0], area[1], area[2]) && (stage.awake() == 0 || stage.awake() + all.size() <= stage.most())) {
            e.awake[group] = true;
            stage.wake(group);
         }
      }
   }

   // ---------------------------------------------------------------- the waltz

   /** Our own, sixteen bars of three. Notes as a note block counts them, -1 for a rest. */
   private static final int[] TUNE = {10, 15, 18, 17, -1, 14, 15, 18, 22, 20, -1, 17, 18, 15, 11, 17, 14, 10, 15, -1, 10, 14, -1, -1, 10, 15, 18, 20, 18, 17, 22, -1, 18, 20, 17, 14, 15, 18, 15, 17, 14, 10, 15, 10, 6, 15, -1, -1};
   /** The root of each bar, and whether its third is a great one. */
   private static final int[] ROOTS = {3, 10, 3, 10, 11, 10, 3, 10, 3, 8, 6, 10, 11, 10, 3, 3};
   private static final boolean[] MAJOR = {false, true, false, true, true, true, false, true, false, false, true, true, true, true, false, false};

   private static float pitch(double note) {
      return (float)Math.pow(2.0, (note - 12.0) / 12.0);
   }

   private void note(GateStage stage, SoundEvent sound, double note, float volume) {
      stage.sound(sound, 0, 6, GateD6Deck.CZ, volume, pitch(note));
   }

   private void music(GateStage stage, Evening e) {
      if (e.silent > 0) {
         e.silent--;
         return;
      }
      if (e.stands || --e.wait > 0) {
         return;
      }
      int speed = e.ride.braked() ? 12 : 9;
      double sinks = 0.0;
      if (stage.won) {
         // slower and lower with the floor
         double gone = Math.min(1.0, (stage.age - stage.memory.getOrDefault("fell", stage.age)) / 220.0);
         if (gone >= 1.0) {
            e.stands = true;
            return;
         }
         speed = 6 + (int)(20 * gone * gone);
         sinks = 7.0 * gone * gone;
      } else if (stage.lord() instanceof GateD6Ringmaster lord && !e.ride.braked()) {
         speed = lord.second() ? stage.red ? 4 : 5 : 7;
      }
      e.wait = speed;
      int at = e.beat++ % TUNE.length, bar = at / 3, root = ROOTS[bar];
      if (at % 3 == 0) {
         this.note(stage, SoundEvents.NOTE_BLOCK_BASS.value(), root + (root < 8 ? 7 : 0) - sinks, 2.4F);
      } else {
         this.note(stage, SoundEvents.NOTE_BLOCK_BIT.value(), root + (MAJOR[bar] ? 4 : 3) - sinks, 0.7F);
         this.note(stage, SoundEvents.NOTE_BLOCK_BIT.value(), root + 7 - sinks, 0.7F);
      }
      if (TUNE[at] >= 0) {
         this.note(stage, SoundEvents.NOTE_BLOCK_FLUTE.value(), TUNE[at] - sinks, 2.8F);
         if (stage.lord() != null && !stage.won) {
            this.note(stage, SoundEvents.NOTE_BLOCK_CHIME.value(), TUNE[at] - 5 < 0 ? TUNE[at] : TUNE[at] - 5, 0.6F);
         }
      }
   }

   // ---------------------------------------------------------------- rain, steam

   private void weather(GateStage stage) {
      boolean dry = stage.mood() == CLEAR;
      if (!stage.won && stage.age % 24 == 0) {
         stage.sound(SoundEvents.FIRE_EXTINGUISH, -34, 4, -14, 0.6F, 0.5F);
         Vec3 at = stage.world(-35, 15.4, -14);
         stage.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x, at.y, at.z, 3, 0.2, 0.2, 0.2, 0.02);
      }
      if (dry) {
         return;
      }
      for (ServerPlayer player : stage.watchers()) {
         double x = stage.x(player.getX()), z = stage.z(player.getZ());
         boolean under = covered(stage.arrangement, x, z);
         if ((stage.age + player.getId()) % 50 == 0) {
            player.playNotifySound(under ? SoundEvents.WEATHER_RAIN_ABOVE : SoundEvents.WEATHER_RAIN, SoundSource.WEATHER, under ? 0.35F : 0.25F, under ? 0.7F : 1.0F);
         }
         if (stage.age % 3 != 0) {
            continue;
         }
         for (int i = 0; i < 5; i++) {
            double a = x + (stage.level.random.nextDouble() - 0.5) * 18.0, b = z + (stage.level.random.nextDouble() - 0.5) * 18.0;
            if (!covered(stage.arrangement, a, b)) {
               double d = Math.hypot(a, b - GateD6Deck.CZ);
               Vec3 at = stage.world(a, d < 23.5 ? 1.05 : 0.05, b);
               stage.level.sendParticles(player, ParticleTypes.RAIN, false, at.x, at.y, at.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the music winds down

   /** When a group of bulbs goes out in the ending, for the art and for the clicks; the order is the plan's. */
   public static int out(String group) {
      int n = group.length() > 2 ? Character.isDigit(group.charAt(group.length() - 1)) ? Integer.parseInt(group.replaceAll("\\D", "")) : 0 : group.length() == 2 && Character.isDigit(group.charAt(1)) ? group.charAt(1) - '0' : 0;
      if (group.startsWith("bw")) {
         return 160 + n * 2;
      }
      if (group.startsWith("be")) {
         return 212 + n * 4;
      }
      if (group.startsWith("bs")) {
         return 236 + n * 6;
      }
      if (group.startsWith("bl")) {
         return 232;
      }
      return switch (group) {
         case "bf" -> 198;
         case "bt" -> 206;
         case "br" -> 224;
         case "bd" -> 228;
         case "bq" -> 252;
         case "ba" -> LAST;
         // the strings, one after another toward the way out: the fifth hangs nearest to the carousel
         default -> group.startsWith("s") ? 262 + (4 - n) * 11 : LAST;
      };
   }

   /** Ticks into the ending at which this horse under the roof begins to sink. */
   public static int sinks(int horse) {
      return 40 + horse * 7 % GateD6Shapes.HORSES * 6;
   }

   @Override
   protected void ending(GateStage stage, int t) {
      Evening e = this.evening(stage);
      if (t == 0) {
         stage.memory.put("fell", stage.age);
         e.ride.still();
         e.hall.state(stage.arrangement | ENDING);
         e.queue.state(e.opened ? 2 : 3);
         if (!e.opened) {
            this.shut(stage, false);
         }
         stage.sound(SoundEvents.SPYGLASS_USE, 0, 3, -8, 2.0F, 0.5F);
      }
      Mob lord = stage.lord();
      if (e.lord != null && !stage.memory.containsKey("figure") && (lord == null || lord.isRemoved())) {
         // he is a figure on a carousel now
         stage.memory.put("figure", 1);
         e.ride.lay("ringmaster", e.lord.x, e.lord.y, e.lord.z, e.lordYaw, 0, 1.0F, 1_000_000);
         stage.sound(SoundEvents.WOODEN_BUTTON_CLICK_OFF, stage.x(e.lord.x), 3, stage.z(e.lord.z), 2.0F, 0.5F);
      }
      for (int k = 0; k < GateD6Shapes.HORSES; k++) {
         if (t == sinks(k)) {
            stage.sound(SoundEvents.PISTON_CONTRACT, 0, 5, -14, 0.8F, 1.4F + 0.02F * k);
         }
      }
      if (t == DRY) {
         stage.mood(CLEAR);
      }
      if (t > DRY && t < 260 && t % 17 == 0) {
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 0, 2, 6, 1.4F, 0.8F + 0.4F * stage.level.random.nextFloat());
      }
      this.clicks(stage, t);
      // the last two bars once more, by one flute, half as fast
      if (t >= FLUTE && (t - FLUTE) % 14 == 0) {
         int beat = (t - FLUTE) / 14;
         int[] last = {17, 14, 10, 15};
         if (beat < last.length) {
            this.note(stage, SoundEvents.NOTE_BLOCK_FLUTE.value(), last[beat], 2.6F);
         }
      }
   }

   private void clicks(GateStage stage, int t) {
      List<String> all = new ArrayList<>(List.of("bf", "bt", "br", "bd", "bq", "ba", "be0", "be1", "be2", "bl0", "bs0"));
      for (int k = 0; k < 16; k += 2) {
         all.add("bw" + k);
      }
      for (int k = 0; k < 5; k++) {
         all.add("s" + k);
      }
      for (String one : all) {
         if (out(one) == t) {
            boolean far = one.startsWith("bw") || one.equals("bf"), way = one.equals("ba") || one.startsWith("s") || one.startsWith("bs") || one.startsWith("bl");
            stage.sound(SoundEvents.LEVER_CLICK, 0, 4, far ? -30 : one.equals("ba") ? 36 : one.startsWith("s") ? GateD6Fair.STRINGS[one.charAt(1) - '0'] : way ? 26 : -14, far ? 4.0F : 2.2F, far ? 0.5F : 0.7F);
         }
      }
   }

   @Override
   protected void ended(GateStage stage) {
      synchronized (this.evenings) {
         this.evenings.remove(stage);
      }
   }
}
