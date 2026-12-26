package com.sololeveling;

import com.sololeveling.Floor08House.Bed;
import com.sololeveling.Floor08Mobs.Cloche;
import com.sololeveling.Floor08Mobs.Cutting;
import com.sololeveling.Floor08Mobs.Espalier;
import com.sololeveling.Floor08Mobs.Grown;
import com.sololeveling.Floor08Mobs.Heliotrope;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 8 of the descent, the Physic Garden (docs/floors/08-physic-garden.md): glasshouses round a sun of brass, where the
 * dead are planted and the king's medicine grows out of them. Monsters mend in sunlight, and hunters can put the light
 * out. Half way through, the sun sets.
 */
public final class Floor08 extends FloorPlan {
   /** The sun's way from its noon to a horizon: how far aside and how high its middle is. The other side is its mirror. */
   public static final double[][] SKY = {{0, 38}, {9, 36}, {17, 31.5}, {22, 25.5}, {25, 22}, {27, 19.5}, {40, 19.5}};
   /** What the hall does: 0 to 3 the sun's steps down, then as low as it goes by itself, the sunset with the night after it, dawn. */
   public static final int LOW = 4, DUSK = 5, DAWN = 7;
   private static final int FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
   /** Ticks into the sunset: the blades shut, the first moonflower, the gates, the first of those who climb out. */
   public static final int SHUT = 100, MOONRISE = 140, GATES = 230, CLIMB = 260;

   private static DeferredHolder<EntityType<?>, EntityType<Cutting>> cutting;
   private static DeferredHolder<EntityType<?>, EntityType<Espalier>> espalier;
   private static DeferredHolder<EntityType<?>, EntityType<Heliotrope>> heliotrope;
   private static DeferredHolder<EntityType<?>, EntityType<Cloche>> cloche;
   private static final Map<FloorStage, Garden> GARDENS = new WeakHashMap<>();

   public Floor08() {
      super(8);
   }

   static Garden garden(FloorStage stage) {
      return GARDENS.get(stage);
   }

   /** How many beds are in flower, and where each is: for the art. */
   public static int beds() {
      return Floor08House.FLOWER.size();
   }

   public static double[] bed(int n) {
      Bed b = Floor08House.FLOWER.get(n);
      return new double[] {b.x(), b.y(), b.z()};
   }

   /** Monsters mend here only in sunlight ({@link Floor08Mobs.Grown}), not everywhere as on other forest floors. */
   @Override
   public boolean ownTwist() {
      return true;
   }

   @Override
   public double reach(String shape) {
      return shape.equals("blind") ? 48.0 : super.reach(shape);
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-70, -12, -70, 70, 52, 70);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 62);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(12, 3, Floor08House.GZ);
   }

   @Override
   protected void build(FloorCanvas canvas) {
      new Floor08House(canvas).build();
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "lamp", "wander", "ball", "cord", "winch", "blind", "gate_wide", "gate_small", "grasp", "hedge", "cutting", "espalier", "heliotrope", "cloche");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      new Floor08Shapes(s).make(name);
   }

   @Override
   public List<View> views() {
      List<View> all = new ArrayList<>(List.of(new View("lift", 0, 0.5, 62, 180, -6), new View("seedhouse", -12, 0.5, 47, 215, -4), new View("eastlamp", 13, 0.5, 45, 235, -14), new View("rootheap", 0, 0.5, 33, 180, -14),
         new View("trellis", 53, 3.5, 13, 180, 0), new View("great", 28, 3.5, -12, 90, -12), new View("sun", 14, 3.5, 4, 138, -48), new View("well", 11, 3.5, -5, 122, 14), new View("bed", 10.5, 4.6, 3, 128, 34),
         new View("high", 24, 24, 12, 135, 28), new View("shade", -42, 0.5, 0, 125, 2), new View("harvest", 30, 6.5, -58, 90, -8), new View("still", 1.5, 6.5, -61, 172, 4), new View("winch", 28, 3.5, -16, 230, 8)));
      String[][] who = {{"cutting", "Clutch", "Tumble", "Back", "Thorns", "Dive", "Lurk", "Spring"}, {"espalier", "RakeL", "RakeR", "Shut", "Runner", "Hedge", "Haul"}, {"heliotrope", "Glass", "Bow", "Beam", "Glide"},
         {"cloche", "Set", "Lash", "Hot", "Out", "Sit", "Break", "Stuck", "Trap", "Trapped", "Roll", "Bump"}};
      for (String[] one : who) {
         for (int i = 1; i < one.length; i++) {
            all.add(new View(one[0] + one[i], 20, 3.5, -12, 90, 6, i == 3 && one[0].equals("cloche") ? 20 : 15, one[0], FloorMob.FIRST + i - 1));
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      cutting = FloorMob.type(8, "cutting", Cutting::new, 0.9F, 1.15F);
      espalier = FloorMob.type(8, "espalier", Espalier::new, 1.2F, 3.0F);
      heliotrope = FloorMob.type(8, "heliotrope", Heliotrope::new, 0.9F, 3.4F);
      cloche = FloorMob.type(8, "cloche", Cloche::new, 2.4F, 4.2F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(cutting.get(), FloorMob.stats(0.5, 1.0, 0.27).build());
      event.put(espalier.get(), FloorMob.stats(1.0, 1.0, 0.22).build());
      event.put(heliotrope.get(), FloorMob.stats(0.8, 1.0, 0.2).build());
      event.put(cloche.get(), FloorMob.stats(2.5, 1.0, 0.16).build());
   }

   @Override
   public int enemies() {
      return 17;
   }

   // ---------------------------------------------------------------- the light

   /** A lamp one can shut: a pool of sunlight on the ground. */
   static final class Lamp {
      double x;
      final double z, r;
      final int ground;
      int shutUntil;
      FloorProp prop;

      Lamp(double x, double z, double r, int ground) {
         this.x = x;
         this.z = z;
         this.r = r;
         this.ground = ground;
      }

      boolean open() {
         return this.shutUntil == 0;
      }
   }

   private record Change(BlockPos at, BlockState to) {
   }

   /** What an Espalier's hedge is made of inside. The house itself has none, so one left over from a fight broken off is found again. */
   private static final BlockState HEDGE = Blocks.DARK_OAK_LEAVES.defaultBlockState().setValue(net.minecraft.world.level.block.LeavesBlock.PERSISTENT, true).setValue(net.minecraft.world.level.block.LeavesBlock.DISTANCE, 1);
   /** Ticks a hedge stands. */
   private static final int STANDS = 120;

   /** Five columns of leaves, three high, that a hunter can cut through. */
   private static final class Hedge {
      final BlockPos[] foot = new BlockPos[5];
      FloorProp prop;
      int mask, born;
   }

   private static final class Still {
      Vec3 at = Vec3.ZERO;
      int ticks;
   }

   /** One fight's sunlight, and what else the floor keeps in mind. */
   static final class Garden {
      final FloorStage stage;
      final Lamp west = new Lamp(-25, 36, 10, 0), east = new Lamp(25, 36, 10, 0), wander = new Lamp(-38, -58, 7, 6);
      final List<Lamp> lamps = List.of(this.west, this.east, this.wander);
      /** Until when each half of the dome has its blind down: west, east. */
      final int[] blind = new int[2];
      final FloorProp[] blinds = new FloorProp[2], winches = new FloorProp[2];
      final List<FloorProp> gates = new ArrayList<>();
      final Deque<Change> changes = new ArrayDeque<>();
      final Map<UUID, Integer> held = new HashMap<>();
      final Map<UUID, Still> stills = new HashMap<>();
      final Map<Bed, Integer> asked = new HashMap<>();
      final Map<UUID, Integer> strays = new HashMap<>();
      final List<BlockPos> carried = new ArrayList<>();
      final List<Hedge> hedges = new ArrayList<>();
      FloorProp hall, ball;
      boolean day = true;
      /** When the sunset began, 0 before it; when somebody first stood in the Great House. */
      int dusk, entered, dawn, low;
      int way = 1, rest, late;

      Garden(FloorStage stage) {
         this.stage = stage;
      }

      boolean many() {
         return this.stage.hunters().size() >= 3;
      }

      /** Is this place in sunlight now? */
      boolean sunny(double x, double z) {
         if (this.day && Floor08House.great(x, z)) {
            return this.blind[x < 0 ? 0 : 1] == 0;
         }
         for (Lamp lamp : this.lamps) {
            if (lamp.open() && Math.hypot(x - lamp.x, z - lamp.z) < lamp.r) {
               return true;
            }
         }
         return false;
      }

      /** The nearest sunlight in the same house, or null. */
      double[] light(double x, double z, double reach) {
         int house = Floor08House.house((int)Math.round(x), (int)Math.round(z));
         if (this.day && house == Floor08House.GREAT) {
            for (int side = 0; side < 2; side++) {
               if (this.blind[side] == 0) {
                  double to = side == 0 ? Math.min(x, -4) : Math.max(x, 4);
                  // not through the well
                  double north = Math.abs(z - Floor08House.GZ) < 11 && Math.abs(x) < 12 && to != x ? Floor08House.GZ + (z < Floor08House.GZ ? -12 : 12) : z;
                  return new double[] {to, north};
               }
            }
            return null;
         }
         for (Lamp lamp : this.lamps) {
            double d = Math.hypot(x - lamp.x, z - lamp.z);
            if (lamp.open() && d - lamp.r < reach && Floor08House.house((int)Math.round(lamp.x), (int)Math.round(lamp.z)) == house) {
               return new double[] {lamp.x, lamp.z};
            }
         }
         return null;
      }

      /** Closes round a hunter's ankle, unless something did only just. */
      boolean hold(ServerPlayer player, int ticks) {
         Integer last = this.held.get(player.getUUID());
         if (last != null && this.stage.age - last < 80) {
            return false;
         }
         this.held.put(player.getUUID(), this.stage.age + ticks);
         player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 6, false, false));
         player.setDeltaMovement(0, Math.min(0, player.getDeltaMovement().y), 0);
         player.hurtMarked = true;
         return true;
      }

      private static boolean empty(FloorStage stage, BlockPos at) {
         return stage.level.getBlockState(at).isAir() && stage.level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new net.minecraft.world.phys.AABB(at)).isEmpty();
      }

      /** Grows a hedge here, along x or along z. False if there is no room for one, or three stand already. */
      boolean hedge(Vec3 at, boolean alongX) {
         int x = (int)Math.round(this.stage.x(at.x)), z = (int)Math.round(this.stage.z(at.z));
         double base = Floor08House.ground(x, z);
         if (this.hedges.size() >= 3 || this.stage.won || Double.isNaN(base) || base != Math.rint(base) || Math.abs(base - this.stage.y(at.y)) > 1.1) {
            return false;
         }
         Hedge hedge = new Hedge();
         for (int i = 0; i < 5; i++) {
            int cx = alongX ? x + i - 2 : x, cz = alongX ? z : z + i - 2;
            hedge.foot[i] = this.stage.middle.offset(cx, (int)base, cz);
            if (Floor08House.ground(cx, cz) == base && Math.hypot(cx, cz - Floor08House.GZ) > 9.0 && empty(this.stage, hedge.foot[i]) && empty(this.stage, hedge.foot[i].above())) {
               hedge.mask |= 1 << i;
            }
         }
         if (Integer.bitCount(hedge.mask) < 3) {
            return false;
         }
         hedge.born = this.stage.age;
         hedge.prop = this.stage.prop("hedge", x, base, z, alongX ? 0.0F : 90.0F, hedge.mask);
         this.hedges.add(hedge);
         return true;
      }

      /** Hedges come up row by row, are cut down column by column, and wither from the top. */
      void hedges() {
         for (java.util.Iterator<Hedge> it = this.hedges.iterator(); it.hasNext();) {
            Hedge h = it.next();
            int t = this.stage.age - h.born;
            if (this.stage.won && t < STANDS) {
               h.born = this.stage.age - STANDS;
               t = STANDS;
            }
            if (t == 2 || t == 5 || t == 8) {
               for (int i = 0; i < 5; i++) {
                  BlockPos at = h.foot[i].above((t - 2) / 3);
                  if ((h.mask >> i & 1) != 0 && empty(this.stage, at)) {
                     this.stage.level.setBlock(at, HEDGE, FLAGS);
                  }
               }
            } else if (t == 16) {
               h.prop.state(h.mask | 32);
            } else if (t > 16 && t < STANDS && t % 4 == 0) {
               int left = h.mask;
               for (int i = 0; i < 5; i++) {
                  if ((left >> i & 1) != 0 && !this.leaves(h.foot[i]) && !this.leaves(h.foot[i].above())) {
                     left &= ~(1 << i);
                     this.fell(h.foot[i].above(2));
                  }
               }
               if (left != h.mask) {
                  h.mask = left;
                  h.prop.state(left | 32);
               }
            } else if (t == STANDS || t == STANDS + 4 || t == STANDS + 8) {
               if (t == STANDS) {
                  h.prop.state(h.mask | 64);
                  h.prop.passing(18);
                  this.stage.level.playSound(null, h.foot[2], SoundEvents.AZALEA_LEAVES_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.5F);
               }
               for (BlockPos foot : h.foot) {
                  this.fell(foot.above(2 - (t - STANDS) / 4));
               }
               if (t == STANDS + 8) {
                  it.remove();
               }
            }
         }
      }

      private boolean leaves(BlockPos at) {
         return this.stage.level.getBlockState(at).is(HEDGE.getBlock());
      }

      private void fell(BlockPos at) {
         if (this.leaves(at)) {
            this.stage.level.setBlock(at, Blocks.AIR.defaultBlockState(), FLAGS);
         }
      }

      void change(BlockPos at, int light) {
         this.changes.add(new Change(at, Floor08House.light(light)));
      }

      void work(int most) {
         for (int i = 0; i < most && !this.changes.isEmpty(); i++) {
            Change one = this.changes.poll();
            this.set(one.at, one.to);
         }
      }

      /** Only where there is air or a light or an unseen wall: never into the house itself. */
      void set(BlockPos at, BlockState to) {
         BlockPos pos = this.stage.middle.offset(at);
         BlockState is = this.stage.level.getBlockState(pos);
         if (is != to && (is.isAir() || is.is(Blocks.LIGHT) || is.is(Blocks.BARRIER))) {
            this.stage.level.setBlock(pos, to, FLAGS);
         }
      }
   }

   private static List<BlockPos> gate() {
      List<BlockPos> all = new ArrayList<>();
      for (int y = 6; y <= 12; y++) {
         for (int x = -6; x <= 6; x++) {
            all.add(new BlockPos(x, y, -46));
         }
         for (int x = 40; x <= 45; x++) {
            all.add(new BlockPos(x, y, -46));
            all.add(new BlockPos(-x, y, -46));
         }
      }
      return all;
   }

   private static BlockPos mid(double x, double z) {
      return new BlockPos((int)Math.round(x), 0, (int)Math.round(z));
   }

   private static List<BlockPos> lights(Lamp lamp) {
      BlockPos at = mid(lamp.x, lamp.z);
      return Floor08House.lamp(at.getX(), at.getZ(), lamp.ground);
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void begin(FloorStage stage) {
      Garden g = new Garden(stage);
      GARDENS.keySet().removeIf(old -> old.level == stage.level && old.middle.equals(stage.middle));
      GARDENS.put(stage, g);
      // day again, and the gates shut, whatever the last fight left
      for (BlockPos p : Floor08House.DAY) {
         g.set(p, Floor08House.light(15));
      }
      for (BlockPos p : Floor08House.MOON) {
         g.set(p, Floor08House.light(0));
      }
      // a hedge of a fight that was broken off
      for (BlockPos p : BlockPos.betweenClosed(stage.middle.offset(-69, 0, -69), stage.middle.offset(69, 9, 69))) {
         if (stage.level.getBlockState(p) == HEDGE) {
            stage.level.setBlock(p, Blocks.AIR.defaultBlockState(), FLAGS);
         }
      }
      for (int x = -44; x <= 44; x++) {
         for (int y = 9; y <= 10; y++) {
            // where a wandering lamp was left standing
            BlockPos p = new BlockPos(x, y, -58);
            if (stage.level.getBlockState(stage.middle.offset(p)).is(Blocks.LIGHT)) {
               g.set(p, Blocks.AIR.defaultBlockState());
            }
         }
      }
      for (Lamp lamp : List.of(g.west, g.east)) {
         for (BlockPos p : lights(lamp)) {
            g.set(p, Floor08House.light(15));
         }
      }
      for (BlockPos p : gate()) {
         g.set(p, Blocks.BARRIER.defaultBlockState());
      }

      g.hall = stage.prop("hall", 0, 0, 0, 0, 0);
      for (int i = 0; i < 2; i++) {
         int side = i == 0 ? -1 : 1, n = i;
         Lamp lamp = i == 0 ? g.west : g.east;
         lamp.prop = stage.prop("lamp", lamp.x, 13, lamp.z, 0, 0);
         stage.prop("cord", side * 15, 0, 31.5, 0, 0, 1.3F, 2.4F, (cord, hunter) -> {
            cord.state(cord.state() + 1);
            this.shut(g, lamp);
         });
         g.blinds[i] = stage.prop("blind", 0, 21.5, Floor08House.GZ, i == 0 ? 180 : 0, 0);
         g.winches[i] = stage.prop("winch", side * 31, 3, -19, i == 0 ? 90 : -90, 0, 1.6F, 2.0F, (winch, hunter) -> this.draw(g, n));
      }
      g.wander.prop = stage.prop("wander", g.wander.x, 17, g.wander.z, 0, 0);
      g.ball = stage.prop("ball", g.wander.x + 1.9, 6, g.wander.z, 0, 0, 1.6F, 2.6F, (ball, hunter) -> {
         ball.state(ball.state() + 1);
         this.shut(g, g.wander);
      });
      g.gates.add(stage.prop("gate_wide", 0, 6, -46, 0, 0));
      g.gates.add(stage.prop("gate_small", 42.5, 6, -46, 0, 0));
      g.gates.add(stage.prop("gate_small", -42.5, 6, -46, 0, 0));

      // among real pots by the runner's end
      stage.add(1, cutting.get(), 4, 0, 42, 10);
      stage.add(1, cutting.get(), -5, 0, 41, -20);
      stage.add(1, cutting.get(), 5, 0, 38, 30);
      stage.add(2, espalier.get(), 23, 0, 40.5, 60);
      stage.add(2, heliotrope.get(), 28, 0, 32, 40);
      // on the second lane's trellises, as those beside them
      stage.add(3, espalier.get(), 57.4, 3, 9, 90);
      stage.add(3, espalier.get(), 48.7, 3, -1, -90);
      stage.add(3, cutting.get(), 62, 3, 0, 90);
      stage.add(4, cloche.get(), 15, 3, Floor08House.GZ, -90);
      stage.add(4, heliotrope.get(), 10, 3, -26, -60);
      stage.owe(4);
      stage.add(6, cloche.get(), 9, 6, -58, 0);
      stage.add(6, heliotrope.get(), 17, 6, -60, 0);
      stage.add(6, espalier.get(), 2, 6, -56, 0);

      String early = System.getenv("SL_F08_DUSK");
      if (early != null) {
         // pictures of the night: the sun sets this many ticks after the fight begins, whoever still stands
         stage.after(Math.max(1, Integer.parseInt(early)), () -> this.dusk(g));
      }
   }

   /** The iris of a lamp shuts, for a while. */
   private void shut(Garden g, Lamp lamp) {
      if (!lamp.open()) {
         return;
      }
      lamp.shutUntil = g.stage.age + (g.many() ? 360 : 500);
      lamp.prop.state(1);
      g.stage.sound(SoundEvents.COPPER_GRATE_STEP, lamp.x, lamp.ground + 4, lamp.z, 2.0F, 0.7F);
      g.stage.sound(SoundEvents.COPPER_TRAPDOOR_CLOSE, lamp.x, lamp.ground + 4, lamp.z, 1.6F, 0.8F);
      for (BlockPos p : lamp == g.wander ? g.carried : lights(lamp)) {
         g.change(p, 3);
      }
   }

   private void open(Garden g, Lamp lamp) {
      lamp.shutUntil = 0;
      lamp.prop.state(0);
      g.stage.sound(SoundEvents.COPPER_TRAPDOOR_OPEN, lamp.x, lamp.ground + 4, lamp.z, 1.8F, 1.1F);
      for (BlockPos p : lamp == g.wander ? g.carried : lights(lamp)) {
         g.change(p, 15);
      }
   }

   /** Half the dome's blind runs down. */
   private void draw(Garden g, int side) {
      if (g.blind[side] != 0 || !g.day) {
         return;
      }
      g.blind[side] = g.stage.age + (g.many() ? 400 : 600);
      g.blinds[side].state(1);
      g.winches[side].state(1);
      g.stage.sound(SoundEvents.CHAIN_PLACE, side == 0 ? -31 : 31, 4, -19, 2.0F, 0.6F);
      g.stage.sound(SoundEvents.WOOL_FALL, side == 0 ? -16 : 16, 20, Floor08House.GZ, 4.0F, 0.5F);
      this.half(g, side, 6);
   }

   private void half(Garden g, int side, int light) {
      for (BlockPos p : Floor08House.DAY) {
         if (p.getX() < 0 == (side == 0)) {
            g.change(p, light);
         }
      }
   }

   @Override
   protected void tick(FloorStage stage) {
      Garden g = garden(stage);
      if (g == null) {
         return;
      }
      g.work(3);
      g.hedges();
      this.lamps(g);
      if (stage.won) {
         this.dawning(g);
         return;
      }
      this.wakes(g);
      this.sun(g);
      if (g.dusk > 0) {
         this.sunset(g, stage.age - g.dusk);
      }
      if (g.dusk == 0 || stage.age - g.dusk > 320) {
         this.beds(g);
         if (stage.age % 20 == 0) {
            this.strays(g);
         }
      }
      this.air(g);
   }

   // ---------------------------------------------------------------- lamps

   private void lamps(Garden g) {
      FloorStage stage = g.stage;
      for (Lamp lamp : g.lamps) {
         if (!lamp.open()) {
            int left = lamp.shutUntil - stage.age;
            if (left == 60 || left == 40 || left == 20) {
               stage.sound(SoundEvents.COPPER_GRATE_STEP, lamp.x, lamp.ground + 4, lamp.z, 1.6F, 1.5F);
            } else if (left <= 0) {
               this.open(g, lamp);
            }
         }
      }
      for (int side = 0; side < 2; side++) {
         if (g.blind[side] != 0) {
            int left = g.blind[side] - stage.age;
            if (left == 60 || left == 40 || left == 20) {
               stage.sound(SoundEvents.CHAIN_STEP, side == 0 ? -31 : 31, 4, -19, 2.0F, 1.2F);
            } else if (left <= 0) {
               g.blind[side] = 0;
               g.blinds[side].state(2);
               g.winches[side].state(2);
               stage.sound(SoundEvents.CHAIN_PLACE, side == 0 ? -31 : 31, 4, -19, 2.0F, 0.9F);
               if (g.day) {
                  this.half(g, side, 15);
               }
            }
         }
      }
      // the wandering lamp walks the hall, and stands a while at each end
      Lamp w = g.wander;
      if (g.rest > 0) {
         g.rest--;
      } else {
         w.x += 0.1 * g.way;
         if (Math.abs(w.x) >= 38) {
            w.x = 38 * g.way;
            g.way = -g.way;
            g.rest = 160;
         }
         Vec3 lamp = stage.world(w.x, 17, w.z), ball = stage.world(w.x + 1.9, 6, w.z);
         w.prop.moveTo(lamp.x, lamp.y, lamp.z);
         g.ball.moveTo(ball.x, ball.y, ball.z);
         if (stage.age % 40 == 0 && stage.past(-40)) {
            stage.sound(SoundEvents.CHAIN_STEP, w.x, 18, w.z, 1.2F, 0.6F);
         }
      }
      if (stage.age % 10 == 1) {
         List<BlockPos> now = lights(w);
         if (!now.equals(g.carried)) {
            for (BlockPos p : g.carried) {
               if (!now.contains(p)) {
                  g.set(p, Blocks.AIR.defaultBlockState());
               }
            }
            for (BlockPos p : now) {
               g.set(p, Floor08House.light(w.open() ? 15 : 3));
            }
            g.carried.clear();
            g.carried.addAll(now);
         }
      }
   }

   // ---------------------------------------------------------------- who wakes when

   private void wakes(Garden g) {
      FloorStage stage = g.stage;
      if (stage.age % 5 != 0) {
         return;
      }
      if (stage.near(3, 42, 9)) {
         stage.wake(1);
      }
      if (stage.near(25, 36, 13)) {
         stage.wake(2);
      }
      boolean inside = false;
      for (ServerPlayer player : stage.everyone()) {
         double x = stage.x(player.getX()), z = stage.z(player.getZ());
         if (x > 47.5 && x < 59 && z < 4 && z > -30) {
            // past the first of them: one before, one behind
            stage.wake(3);
         }
         inside |= Floor08House.great(x * 1.16, Floor08House.GZ + (z - Floor08House.GZ) * 1.16);
      }
      if (inside) {
         stage.wake(4);
         if (g.entered == 0) {
            g.entered = stage.age;
            g.late = stage.age + 200;
         }
      }
      if (g.dusk > 0 && stage.near(9, -58, 16)) {
         stage.wake(6);
      }
      // nobody is left behind: other groups come, one at a time
      if (g.entered > 0 && g.dusk == 0 && stage.age >= g.late) {
         int awake = 0, next = 0;
         for (int group = 4; group >= 1; group--) {
            for (FloorMob mob : stage.group(group)) {
               if (mob.asleep()) {
                  next = group;
               } else {
                  awake++;
               }
            }
         }
         if (next > 0 && awake <= 3) {
            stage.wake(next);
            g.late = stage.age + 200;
         }
      }
   }

   /** Whoever is awake and far from everyone comes up through a bed near a hunter. */
   private void strays(Garden g) {
      FloorStage stage = g.stage;
      List<ServerPlayer> hunters = stage.hunters();
      if (hunters.isEmpty()) {
         return;
      }
      for (int group = 0; group <= 6; group++) {
         for (FloorMob mob : stage.group(group)) {
            if (mob.asleep() || !(mob instanceof Grown one)) {
               continue;
            }
            ServerPlayer near = hunters.stream().min(java.util.Comparator.comparingDouble(p -> p.distanceToSqr(mob))).get();
            if (near.distanceTo(mob) < 32) {
               g.strays.remove(mob.getUUID());
               continue;
            }
            if (g.strays.merge(mob.getUUID(), 1, Integer::sum) < 12) {
               continue;
            }
            double x = stage.x(near.getX()), z = stage.z(near.getZ());
            Bed best = null;
            for (List<Bed> beds : List.of(Floor08House.SOWN, Floor08House.FLOWER, Floor08House.CUT, Floor08House.BARE)) {
               for (Bed b : beds) {
                  double d = Math.hypot(b.x() - x, b.z() - z);
                  if (d > 7 && d < 22 && (best == null || d < Math.hypot(best.x() - x, best.z() - z)) && Floor08House.house((int)b.x(), b.z()) == Floor08House.house((int)Math.round(x), (int)Math.round(z))) {
                     best = b;
                  }
               }
            }
            if (best != null) {
               g.strays.remove(mob.getUUID());
               one.sprout(stage.level, best.x(), best.y(), best.z());
            }
         }
      }
   }

   // ---------------------------------------------------------------- the sun

   private void sun(Garden g) {
      FloorStage stage = g.stage;
      if (g.dusk > 0 || stage.age % 5 != 0) {
         return;
      }
      int down = 0;
      for (int group = 1; group <= 4; group++) {
         down += stage.down(group) ? 1 : 0;
      }
      if (down != g.hall.state()) {
         g.hall.state(down);
         for (int i = 0; i < 6; i++) {
            float pitch = 0.6F + 0.02F * i;
            stage.after(1 + i * 10, () -> {
               stage.sound(SoundEvents.CHAIN_STEP, -12, 34, Floor08House.GZ, 6.0F, pitch);
               stage.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, -12, 34, Floor08House.GZ, 6.0F, 0.6F);
            });
         }
      }
      if (down == 4) {
         boolean here = stage.everyone().stream().anyMatch(p -> Floor08House.great(stage.x(p.getX()), stage.z(p.getZ())));
         if (g.low == 0) {
            g.low = stage.age;
         }
         // it waits for somebody to see it, but not for ever
         if (stage.age - g.low > (here ? 60 : 1200)) {
            this.dusk(g);
         }
      }
   }

   private void dusk(Garden g) {
      if (g.dusk > 0 || g.stage.won) {
         return;
      }
      g.dusk = g.stage.age;
      g.hall.state(DUSK);
      for (int side = 0; side < 2; side++) {
         if (g.blind[side] != 0) {
            g.blind[side] = 0;
            g.blinds[side].state(2);
         }
      }
   }

   private void sunset(Garden g, int t) {
      FloorStage stage = g.stage;
      if (t > 330) {
         return;
      }
      int gz = Floor08House.GZ;
      if (t == 0) {
         stage.sound(SoundEvents.ITEM_BREAK, -22, 26, gz, 6.0F, 0.5F);
         stage.say("dusk");
      }
      if (t < 45 && t % Math.max(2, 7 - t / 7) == 0) {
         stage.sound(SoundEvents.CHAIN_STEP, -25, 22, gz, 5.0F, 0.7F + t * 0.012F);
      }
      if (t >= 18 && t < 39 && t % 3 == 0) {
         stage.sound(SoundEvents.COPPER_TRAPDOOR_OPEN, -33, 18, gz, 4.0F, 0.6F + (t - 18) * 0.02F);
      }
      if (t == 50) {
         // nobody is in the sun any more, and the light goes in rings from the edge
         g.day = false;
         for (BlockPos p : Floor08House.DAY) {
            g.change(p, 0);
         }
      }
      if (t >= SHUT && t < SHUT + 14 && t % 2 == 0) {
         stage.sound(SoundEvents.COPPER_TRAPDOOR_CLOSE, -33, 14 + (t - SHUT), gz, 4.0F, 0.7F);
      }
      if (t == 120) {
         for (int[] p : new int[][] {{0, 5}, {-18, -12}, {18, -12}, {0, -30}}) {
            stage.sound(SoundEvents.BREEZE_INHALE, p[0], 4, p[1], 1.6F, 0.4F);
         }
      }
      if (t >= MOONRISE && t < MOONRISE + 60) {
         int all = Floor08House.MOON.size(), from = (t - MOONRISE) * all / 60, to = (t + 1 - MOONRISE) * all / 60;
         for (int i = from; i < to; i++) {
            g.change(Floor08House.MOON.get(i), 11);
         }
         if ((t - MOONRISE) % 9 == 0) {
            double r = 8 + (t - MOONRISE) * 0.4;
            for (int i = 0; i < 3; i++) {
               double a = i * Math.PI * 2 / 3 + t;
               stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, Math.cos(a) * r, 5, gz + Math.sin(a) * r, 2.5F, 0.6F + (t - MOONRISE) * 0.018F);
            }
         }
      }
      if (t == 180) {
         stage.sound(SoundEvents.BAMBOO_WOOD_DOOR_OPEN, -15, 4, gz, 3.0F, 0.4F);
         stage.sound(SoundEvents.BAMBOO_WOOD_DOOR_OPEN, 15, 4, gz, 3.0F, 0.45F);
         stage.sound(SoundEvents.ROOTS_BREAK, 0, 4, gz, 3.0F, 0.5F);
      }
      if (t >= 192 && t < 212 && t % 2 == 0) {
         double a = t * 2.4;
         stage.sound(SoundEvents.CHAIN_PLACE, Math.cos(a) * 19, 4, gz + Math.sin(a) * 19, 0.7F, 1.8F);
      }
      if (t == 212) {
         stage.sound(SoundEvents.BREEZE_IDLE_GROUND, 0, 4, gz, 1.6F, 0.4F);
      }
      if (t == GATES) {
         for (FloorProp gate : g.gates) {
            gate.state(1);
         }
         for (BlockPos p : gate()) {
            g.changes.add(new Change(p, Blocks.AIR.defaultBlockState()));
         }
         stage.sound(SoundEvents.AZALEA_LEAVES_BREAK, 0, 8, -46, 3.0F, 0.5F);
         stage.sound(SoundEvents.VINE_STEP, 0, 8, -46, 3.0F, 0.5F);
      }
      double[][] out = {{-7.5, -28}, {7.5, -28}, {7.5, -36}, {0, -39}};
      if (t >= GATES && t < CLIMB && t % 4 == 0) {
         for (double[] p : out) {
            Vec3 at = stage.world(p[0], 3, p[1]);
            Floor08Mobs.soil(stage.level, at.x, at.y, at.z, 10);
            stage.sound(SoundEvents.ROOTED_DIRT_HIT, p[0], 3, p[1], 1.2F, 0.6F);
         }
      }
      for (int i = 0; i < 4; i++) {
         if (t == CLIMB + i * 8) {
            if (i < 3) {
               stage.add(0, cutting.get(), out[i][0], 3, out[i][1], 0);
            } else {
               stage.add(0, espalier.get(), out[i][0], 3, out[i][1], 0);
            }
            stage.paid();
         }
      }
   }

   // ---------------------------------------------------------------- the beds

   /** Whoever stands still on a bed feels it. */
   private void beds(Garden g) {
      FloorStage stage = g.stage;
      for (ServerPlayer player : stage.hunters()) {
         Still still = g.stills.computeIfAbsent(player.getUUID(), k -> new Still());
         if (still.at.distanceToSqr(player.position()) > 0.0016) {
            still.at = player.position();
            still.ticks = 0;
            continue;
         }
         if (++still.ticks != 40) {
            continue;
         }
         double x = stage.x(player.getX()), y = stage.y(player.getY()), z = stage.z(player.getZ());
         for (List<Bed> beds : List.of(Floor08House.SOWN, Floor08House.FLOWER)) {
            for (Bed b : beds) {
               if (Math.abs(x - b.x()) > 1.1 || Math.abs(z - b.z()) > 2.6 || Math.abs(y - b.y()) > 0.6 || stage.age - g.asked.getOrDefault(b, -999) < 200) {
                  continue;
               }
               g.asked.put(b, stage.age);
               stage.prop("grasp", x + 0.35, b.y(), z + 0.2, player.getYRot(), 0).passing(78);
               stage.sound(SoundEvents.ROOTED_DIRT_BREAK, x, y, z, 1.0F, 0.6F);
               Vec3 at = player.position();
               for (int i = 0; i < 20; i += 4) {
                  stage.after(1 + i, () -> DeepBoss.circle(stage.level, at.x, at.y + 0.1, at.z, 0.9, Floor08Mobs.ORANGE, 10));
               }
               stage.after(20, () -> {
                  if (player.isAlive() && player.position().distanceTo(at) < 0.9 && g.hold(player, 30)) {
                     stage.sound(SoundEvents.ROOTS_BREAK, x, y, z, 1.4F, 0.5F);
                  }
               });
            }
         }
      }
   }

   // ---------------------------------------------------------------- air and sounds

   /** Gold motes in every pool of sunlight and nowhere else; at night, spores from the open flowers. */
   private void air(Garden g) {
      FloorStage stage = g.stage;
      var random = stage.level.random;
      if (stage.age % 4 == 0) {
         DustParticleOptions gold = new DustParticleOptions(Vec3.fromRGB24(0xFFE9A0).toVector3f(), 0.7F);
         for (Lamp lamp : g.lamps) {
            if (lamp.open()) {
               Vec3 at = stage.world(lamp.x, lamp.ground + 2.5, lamp.z);
               stage.level.sendParticles(gold, at.x, at.y, at.z, 4, lamp.r * 0.42, 1.6, lamp.r * 0.42, 0.0);
            }
         }
         for (ServerPlayer player : stage.everyone()) {
            double x = stage.x(player.getX()), z = stage.z(player.getZ());
            if (!Floor08House.great(x, z)) {
               continue;
            }
            if (g.day) {
               if (g.sunny(x, z)) {
                  stage.level.sendParticles(player, gold, false, player.getX(), player.getY() + 3, player.getZ(), 4, 6, 2.2, 6, 0.0);
               }
            } else if (g.dusk > 0 && stage.age - g.dusk > MOONRISE + 60) {
               stage.level.sendParticles(player, ParticleTypes.WHITE_ASH, false, player.getX(), player.getY() + 1.5, player.getZ(), 4, 7, 1.5, 7, 0.0);
            }
         }
      }
      if (stage.age % 8 == 0) {
         // mist in the Shade House
         for (int i = 0; i < 2; i++) {
            Vec3 at = stage.world(-66 + random.nextDouble() * 26, 0.3, -32 + random.nextDouble() * 50);
            stage.level.sendParticles(ParticleTypes.CLOUD, at.x, at.y, at.z, 1, 0.8, 0.05, 0.8, 0.002);
         }
      }
      if (stage.age % 34 == 0) {
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, -54.5, 1, -12.5, 1.6F, 0.7F + random.nextFloat() * 0.4F);
      }
      if (g.dusk > 0) {
         if (stage.age % 26 == 0 && stage.age - g.dusk > 330) {
            double a = random.nextDouble() * 6.28;
            stage.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, Math.cos(a) * 20, 4, Floor08House.GZ + Math.sin(a) * 20, 0.5F, 1.9F);
         }
         if (stage.age % 170 == 0) {
            stage.sound(SoundEvents.CHAIN_PLACE, random.nextInt(40) - 20, 4, Floor08House.GZ + random.nextInt(40) - 20, 0.6F, 1.8F);
         }
      } else if (stage.age % 90 == 0) {
         stage.sound(SoundEvents.BEACON_AMBIENT, 25, 8, 36, 0.6F, 1.6F);
         stage.sound(SoundEvents.BEACON_AMBIENT, -25, 8, 36, 0.6F, 1.6F);
      }
      // the tin bird, until it has run down
      if (stage.age < 260 && stage.age % (14 + stage.age / 12) == 0) {
         stage.sound(SoundEvents.PARROT_AMBIENT, -11.7, 1.4, 53.2, 0.6F, 1.8F - stage.age * 0.003F);
      }
   }

   // ---------------------------------------------------------------- dawn

   @Override
   protected void won(FloorStage stage) {
      Garden g = garden(stage);
      if (g == null) {
         return;
      }
      g.dawn = stage.age;
      g.hall.state(DAWN);
      for (Lamp lamp : g.lamps) {
         if (!lamp.open()) {
            this.open(g, lamp);
         }
      }
      stage.say("dawn");
   }

   private void dawning(Garden g) {
      FloorStage stage = g.stage;
      int t = stage.age - g.dawn;
      if (g.dawn == 0 || t > 260) {
         return;
      }
      int gz = Floor08House.GZ;
      if (t >= 6 && t < 27 && t % 3 == 0) {
         stage.sound(SoundEvents.COPPER_TRAPDOOR_OPEN, 33, 18, gz, 4.0F, 0.7F + t * 0.01F);
      }
      if (t > 20 && t < 170 && t % 8 == 0) {
         stage.sound(SoundEvents.CHAIN_STEP, 25 - t * 0.14, 20 + t * 0.1, gz, 5.0F, 0.8F + t * 0.002F);
      }
      if (t == 40) {
         g.day = true;
         List<BlockPos> rings = new ArrayList<>(Floor08House.DAY);
         java.util.Collections.reverse(rings);
         for (BlockPos p : rings) {
            g.change(p, 15);
         }
         for (BlockPos p : Floor08House.MOON) {
            g.change(p, 0);
         }
      }
      if (t == 120) {
         stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_LAVA_INTO_CAULDRON, 1.9, 7, -66, 2.0F, 1.4F);
      }
      if (t == 132) {
         stage.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, 1.9, 7, -67, 2.0F, 1.4F);
      }
      if (t == 140) {
         stage.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 1.9, 7, -68, 1.6F, 0.7F);
      }
      if (t > 150 && t % 14 == 0) {
         stage.sound(SoundEvents.PARROT_AMBIENT, -11.7, 1.4, 53.2, 0.8F, 1.8F);
      }
   }
}
