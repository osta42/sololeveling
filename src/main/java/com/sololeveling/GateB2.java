package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate b2, The Lantern Night (docs/gates/b2-lantern-night.md): a market street that climbs a hill under a thousand red
 * lanterns, and at the top a mask as high as a house. People hired a face here for one night, and Madam Nine has not let
 * it be morning. When she falls the lanterns go out one by one and the great mask opens.
 */
public final class GateB2 extends GatePlan {
   private static DeferredHolder<EntityType<?>, EntityType<GateB2Crowd.Reveller>> reveller;
   private static DeferredHolder<EntityType<?>, EntityType<GateB2Crowd.Seller>> seller;
   private static DeferredHolder<EntityType<?>, EntityType<GateB2Crowd.Tumbler>> tumbler;
   private static DeferredHolder<EntityType<?>, EntityType<GateB2Crowd.Doorkeeper>> doorkeeper;
   private static DeferredHolder<EntityType<?>, EntityType<GateB2Nine>> nine;

   /** Moods the art knows: the night, the court dimmed, its lanterns coming back, the morning. */
   public static final int NIGHT = 0, DIM = 1, BACK = 2, MORNING = 3;
   /** Bits of the hall's state: which arrangement, the ending, the Great Mask breathing. */
   public static final int OTHER = 1, ENDING = 2, BREATH = 4;
   /** States of the Great Mask. */
   public static final int SLEEPS = 0, SEES = 1, BREATHES = 2, CRACKS = 3, OPENS = 4;
   /** Ticks after the Lord's last breath before the lanterns begin to go out: her robe must have sunk first. */
   public static final int AFTER = 60;
   private static final int FALLS = 24, SETTLED = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS;
   /** Nine notes, and the one that is always missing. */
   private static final float[] TUNE = {0.75F, 0.89F, 1.0F, 1.19F, 1.0F, 0.89F, 1.19F, 1.33F, 1.12F, 1.5F};
   private static final int[] BEATS = {0, 10, 20, 34, 48, 56, 66, 80, 94, 114};

   /** What one party's night remembers. */
   private static final class Night {
      FloorProp hall, great, shutter, robe, closed, bench, lamp, umbrella, carp;
      final FloorProp[] cleats = new FloorProp[8], strings = new FloorProp[8], stalls = new FloorProp[6];
      final List<Integer> asleep = new ArrayList<>();
      int knocks, knockedAt = -100, struck, struckAt = -100, breathAt, breath = -1, lamps = -1, guest;
      Vec3 robeAt;
      float robeYaw;
      List<GateB2Shapes.Lit> dark;
   }

   private final Map<GateStage, Night> nights = new StageMap<>();

   public GateB2() {
      super("b2", 0xFF5A2A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:lantern", 24, 48), GateSpoils.e("minecraft:firework_rocket", 32, 64), GateSpoils.e("minecraft:red_candle", 16, 32));
   }

   private Night night(GateStage stage) {
      synchronized (this.nights) {
         return this.nights.computeIfAbsent(stage, k -> new Night());
      }
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-65, -6, -65, 65, 66, 65);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 0, 56);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 14, -45);
   }

   @Override
   public BlockPos anchor(int arrangement) {
      int[] at = GateB2Street.lamp(arrangement);
      return new BlockPos(at[0], at[1], at[2]);
   }

   @Override
   public BlockPos chest(GateRoll.Clear clear) {
      // near the lamp in both arrangements: the base does not say here which of them this is
      return clear == GateRoll.Clear.HOLD ? new BlockPos(0, 0, 29) : this.heart();
   }

   @Override
   public double lordReach() {
      return 17.0;
   }

   @Override
   public int sight() {
      return 14;
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "greatmask" -> 60.0;
         case "carp", "string0", "string1", "string2", "shutter", "umbrella" -> 30.0;
         default -> 24.0;
      };
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateB2Street.build(canvas, arrangement);
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      // the gate of the Great Mask, the row of shutters, and what the lamp and the cleats stand on
      int x = place.getX(), y = place.getY(), z = place.getZ();
      if (z <= -60 && y >= 13 || z >= -29 && z <= -27 && y >= 13 && Math.abs(x) <= 14) {
         return false;
      }
      int[] lamp = GateB2Street.lamp(stage.arrangement);
      return Math.abs(x - lamp[0]) > 2 || Math.abs(z - lamp[2]) > 2 || y > lamp[1] + 3 || y < lamp[1] - 2;
   }

   @Override
   public List<String> shapes() {
      List<String> all = new ArrayList<>(List.of("hall", "greatmask", "shutter", "string0", "string1", "string2", "cleat", "carp", "bench", "closed", "lamp", "plate", "falsemask", "fallen", "folded", "umbrella", "bigmask"));
      for (int i = 0; i < 5; i++) {
         all.add("reveller" + i);
      }
      all.addAll(List.of("seller", "tumbler", "doorkeeper", "nine"));
      return all;
   }

   @Override
   protected void shape(String name, SculptProps s) {
      GateB2Shapes.make(name, s);
   }

   @Override
   public List<View> views() {
      return List.of(new View("entry", 0, 0.5, 56, 180, -8), new View("market", 0, 1, 50, 180, -14), new View("under", -3, 0.5, 41, 170, -34), new View("terrace", -18, 12, 3, -120, 8), new View("yard0", -34, 5, 8, 128, 2),
         new View("yard1", 34, 5, 8, -128, 2), new View("loft", -40, 15.5, 5, 130, 2), new View("steps", 0, 9, -9, 180, -16), new View("court", 0, 14.5, -30, 180, -18), new View("mask", 0, 14.5, -45, 180, -40),
         new View("closed0", 9, 0.5, 38, -100, 0), new View("closed1", 34, 0.5, 33, -100, 0), new View("high", 44, 50, 50, 140, 32), new View("fan", 0, 0.5, 40, 180, 0, 12, "reveller", GateB2Crowd.Reveller.CUT),
         new View("behind", 0, 0.5, 40, 180, 0, 16, "reveller", GateB2Crowd.Reveller.STAB), new View("throw", 0, 0.5, 40, 180, 0, 14, "seller", GateB2Crowd.Seller.THROW),
         new View("snap", 0, 0.5, 40, 180, 0, 11, "tumbler", GateB2Crowd.Tumbler.SNAP), new View("sweep", 0, 0.5, 40, 180, 0, 20, "doorkeeper", GateB2Crowd.Doorkeeper.SWEEP),
         new View("fold", 0, 0.5, 40, 180, 0, 20, "doorkeeper", GateB2Crowd.Doorkeeper.FOLD), new View("parasol", 0, 14.5, -38, 180, -6, 18, "nine", GateB2Nine.PARASOL), new View("white", 0, 14.5, -38, 180, -6, 18, "nine", GateB2Nine.WHITE),
         new View("red", 0, 14.5, -38, 180, -6, 16, "nine", GateB2Nine.RED), new View("gold", 0, 14.5, -38, 180, -10, 20, "nine", GateB2Nine.GOLD), new View("black", 0, 14.5, -38, 180, -6, 30, "nine", GateB2Nine.BLACK),
         new View("tenth", 0, 14.5, -38, 180, -6, 24, "nine", GateB2Nine.TENTH));
   }

   // ---------------------------------------------------------------- its stone in the world

   @Override
   public List<Block> stone() {
      return List.of(Blocks.RED_NETHER_BRICKS, Blocks.DEEPSLATE_TILES, Blocks.SHROOMLIGHT);
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.SMALL_FLAME;
   }

   // ---------------------------------------------------------------- who is here

   @Override
   protected void register() {
      reveller = FloorMob.type("gb2", "reveller", GateB2Crowd.Reveller::new, 0.7F, 2.0F);
      seller = FloorMob.type("gb2", "seller", GateB2Crowd.Seller::new, 0.9F, 2.2F);
      tumbler = FloorMob.type("gb2", "tumbler", GateB2Crowd.Tumbler::new, 0.7F, 1.9F);
      doorkeeper = FloorMob.type("gb2", "doorkeeper", GateB2Crowd.Doorkeeper::new, 2.0F, 4.2F);
      nine = FloorMob.type("gb2", "nine", GateB2Nine::new, 1.8F, 5.8F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(reveller.get(), FloorMob.stats(0.6, 0.9, 0.27).build());
      event.put(seller.get(), FloorMob.stats(0.9, 1.0, 0.23).build());
      event.put(tumbler.get(), FloorMob.stats(1.0, 1.0, 0.30).build());
      event.put(doorkeeper.get(), FloorMob.stats(6.0, 1.5, 0.21).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 0.9).build());
      event.put(nine.get(), GateLord.lord(Rank.B, 1.6, 0.26).build());
   }

   @Override
   public int enemies() {
      return 19;
   }

   @Override
   public int areas() {
      return 4;
   }

   @Override
   public boolean ambushes() {
      return false;
   }

   private static EntityType<? extends FloorMob> kind(char kind) {
      return switch (kind) {
         case 'R' -> reveller.get();
         case 'S' -> seller.get();
         case 'T' -> tumbler.get();
         default -> doorkeeper.get();
      };
   }

   private FloorMob put(GateStage stage, int group, char kind, double x, double y, double z, float yaw) {
      FloorMob mob = stage.add(group, kind(kind), x, y, z, yaw);
      if (mob instanceof GateB2Crowd.Seller one && stage.twist == GateRoll.Twist.BURST_ON_DEATH) {
         one.flag(GateB2Crowd.Seller.BURSTS, true);
      }
      if (mob instanceof GateB2Crowd.Reveller one && stage.red && one.getId() % 2 == 0) {
         one.flag(GateB2Crowd.Reveller.WEEPS, true);
      }
      return mob;
   }

   /** Puts a group in its place, with more of each kind for a larger party. */
   private void place(GateStage stage, int group) {
      for (char kind : new char[] {'D', 'R', 'S', 'T'}) {
         List<GateB2Street.Spot> spots = GateB2Street.spots(stage.arrangement).stream().filter(s -> s.group() == group && s.kind() == kind).toList();
         if (spots.isEmpty()) {
            continue;
         }
         if (kind == 'D') {
            GateB2Street.Spot s = spots.getFirst();
            this.put(stage, group, kind, s.x(), s.y(), s.z(), s.yaw());
            if (stage.elites(1) > 1 && this.put(stage, group, kind, 6, 14, -26, 0) instanceof GateB2Crowd.Doorkeeper second) {
               second.waits();
            }
            continue;
         }
         // where there is room beside a place: toward the middle in the street, away from it in the yard and the loft
         boolean outward = group == 5 || stage.arrangement == 1 && (group == 2 || group == 3);
         int n = stage.count(spots.size());
         for (int i = 0; i < n; i++) {
            GateB2Street.Spot s = spots.get(i % spots.size());
            double step = 1.8 * (i / spots.size()) * (s.x() < 0 ? -1 : 1) * (outward ? 1 : -1);
            this.put(stage, group, kind, s.x() + step, s.y(), s.z(), s.yaw());
         }
      }
      this.night(stage).asleep.add(group);
   }

   // ---------------------------------------------------------------- where things are

   /** The Tumblers' roads in this arrangement, each as x, y, z of both ends. */
   static List<double[]> lines(int arrangement) {
      List<double[]> all = new ArrayList<>(List.of(GateB2Shapes.MARKET_LINES));
      int side = GateB2Street.side(arrangement);
      for (double[] l : GateB2Shapes.YARD_LINES) {
         all.add(new double[] {side * l[0], l[1], l[2], side * l[3], l[4], l[5]});
      }
      if (arrangement == 1) {
         all.add(new double[] {-57, 21, -8, -39, 21, -8});
         all.add(new double[] {-57, 21, 2, -39, 21, 2});
      }
      return all;
   }

   /** Where she steps out of a stall in a hunt: x, y, z, and then its great mask, x, y, z and the way it looks. */
   static double[][] stalls(int arrangement) {
      return new double[][] {{-10, 0, 45, -12.2, 1, 47.4, -90}, {9, 0, 27, 12.2, 1, 31.2, 90}, {-17, 8, -9, -20.3, 9, -5, -90}, {17, 8, 3, 20.3, 9, -1, 90},
         arrangement == 0 ? new double[] {-49, 4, -10, -52, 5, -12.4, -90} : new double[] {45, 4, -13, 45, 5, -16.2, 0}, {0, 14, -55, 0, 15, -59, 0}};
   }

   private static double[] bench(int arrangement) {
      return arrangement == 0 ? new double[] {-52, 4, -9} : new double[] {-55, 15, -3};
   }

   /** The front of the stall that closed, and its middle. */
   private static int[] shut(int arrangement) {
      return arrangement == 0 ? new int[] {14, 37} : new int[] {39, 32};
   }

   // ---------------------------------------------------------------- the way in

   @Override
   protected void begin(GateStage stage) {
      Night night = this.night(stage);
      int arr = stage.arrangement;
      night.hall = stage.prop("hall", 0, 0, 0, 0, arr);
      night.great = stage.prop("greatmask", 0, 33.5, -62, 0, SLEEPS);
      if (arr == 1) {
         night.carp = stage.prop("carp", 0, 2.5, 17, 0, 0);
      }
      boolean purge = stage.clear == GateRoll.Clear.PURGE;
      night.shutter = stage.prop("shutter", 0, 14, -28, 0, purge ? 0 : 2);
      if (purge) {
         this.wall(stage, -13, 14, -28, 13, 24, -28, true);
         night.robe = stage.prop("nine", 0, 14, -52, 0, 0);
      }
      for (int i = 0; i < 8; i++) {
         this.string(stage, night, i);
      }
      this.stall(stage, night);
      this.mender(stage, night);
      switch (stage.clear) {
         case PURGE -> {
            for (int group = 1; group <= 5; group++) {
               this.place(stage, group);
            }
         }
         case HUNT -> {
            this.place(stage, 1);
            this.place(stage, 3);
            this.place(stage, 4);
            double[][] stalls = stalls(arr);
            for (int i = 0; i < 6; i++) {
               int which = i;
               night.stalls[i] = stage.prop("bigmask", stalls[i][3], stalls[i][4], stalls[i][5], (float)stalls[i][6], 0, 2.2F, 2.6F, (prop, hunter) -> {
                  if (stage.lord() instanceof GateB2Nine lord) {
                     lord.thrownOut(which);
                  }
               });
            }
         }
         case HOLD -> {
            int[] at = GateB2Street.lamp(arr);
            night.lamp = stage.prop("lamp", at[0], at[1], at[2], 0, 10);
         }
      }
      if (stage.red && !purge) {
         this.guest(stage, night);
      }
      night.breathAt = 260;
   }

   private void wall(GateStage stage, int x0, int y0, int z0, int x1, int y1, int z1, boolean there) {
      BlockState state = there ? Blocks.BARRIER.defaultBlockState() : Blocks.AIR.defaultBlockState();
      for (int x = x0; x <= x1; x++) {
         for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
               BlockPos at = stage.middle.offset(x, y, z);
               BlockState now = stage.level.getBlockState(at);
               // lights that hang in the air stay as they are
               if (there ? now.isAir() : now.is(Blocks.BARRIER)) {
                  stage.level.setBlock(at, state, SETTLED);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- strings that can be cut

   private void string(GateStage stage, Night night, int i) {
      double[] c = GateB2Shapes.CLEATS[i];
      int side = c[0] < 0 ? -1 : 1, z = (int)c[3], half = GateB2Street.half(z);
      // the ones on the terrace hang on the lacquer posts, the others on the house behind them
      double x = Math.abs(c[0]) == 13 ? 13.35 : 20.35;
      night.strings[i] = stage.prop(half == 13 ? "string0" : half == 22 ? "string1" : "string2", 0, GateB2Street.level(z), z, 0, 0);
      night.cleats[i] = stage.prop("cleat", side * x, c[1], c[2], side < 0 ? -90 : 90, 0, 1.3F, 2.2F, (prop, hunter) -> this.cut(stage, i));
   }

   private void cut(GateStage stage, int i) {
      Night night = this.night(stage);
      if (stage.won || night.cleats[i].state() != 0) {
         return;
      }
      double[] c = GateB2Shapes.CLEATS[i];
      double z = c[3];
      int y = GateB2Street.level((int)z), half = GateB2Street.half((int)z);
      night.cleats[i].state(1);
      night.strings[i].state(1);
      stage.sound(SoundEvents.CROSSBOW_SHOOT, c[0], c[1] + 1, c[2], 1.6F, 0.6F);
      stage.sound(SoundEvents.CHAIN_PLACE, 0, y + 9, z, 2.5F, 1.6F);
      for (int t = 1; t <= FALLS; t += 4) {
         stage.after(t, () -> {
            for (int e = -1; e <= 1; e += 2) {
               Vec3 at = stage.world(0, y, z);
               GateB2Crowd.strip(stage.level, at.x, at.y, at.z, e * 90, 0, half, 3.0, GateB2Crowd.WARN);
            }
         });
      }
      stage.after(8, () -> {
         if (stage.lord() instanceof GateB2Nine lord && lord.isAlive()) {
            lord.sees(z);
         }
      });
      stage.after(FALLS, () -> this.fallen(stage, y, z, half));
   }

   private void fallen(GateStage stage, int y, double z, int half) {
      stage.sound(SoundEvents.LANTERN_BREAK, 0, y + 1, z, 3.0F, 0.6F);
      stage.sound(SoundEvents.CHAIN_FALL, 0, y + 1, z, 3.0F, 0.8F);
      stage.sound(SoundEvents.FIRECHARGE_USE, 0, y + 1, z, 1.6F, 0.7F);
      for (int x = -half + 1; x < half; x += 2) {
         Vec3 at = stage.world(x, y + 0.4, z);
         stage.level.sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 4, 0.7, 0.2, 0.6, 0.03);
         stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.RED_WOOL.defaultBlockState()), at.x, at.y, at.z, 5, 0.6, 0.2, 0.6, 0.1);
      }
      if (stage.won) {
         return;
      }
      for (ServerPlayer player : stage.hunters()) {
         if (Math.abs(stage.z(player.getZ()) - z) < 1.7 && Math.abs(stage.x(player.getX())) <= half + 0.5 && Math.abs(stage.y(player.getY()) - y) < 4.0) {
            // it is never what kills a hunter
            float cost = Math.min(player.getMaxHealth() * 0.1F, player.getHealth() - 1.0F);
            if (cost > 0.0F) {
               stage.hurt(player, cost / player.getMaxHealth());
            }
         }
      }
      List<FloorMob> under = new ArrayList<>();
      for (var one : stage.level.getEntitiesOfClass(FloorMob.class, new net.minecraft.world.phys.AABB(stage.world(-half - 1, y - 1, z - 2.6), stage.world(half + 1, y + 7, z + 2.6)))) {
         if (one.isAlive() && Math.abs(stage.z(one.getZ()) - z) < 1.6 + one.getBbWidth() / 2) {
            under.add(one);
         }
      }
      for (FloorMob one : under) {
         if (one instanceof GateB2Nine lord) {
            lord.tangled(60);
            stage.hurt(one, 0.01F);
         } else {
            one.rouse();
            stage.hurt(one, one instanceof GateB2Crowd.Doorkeeper ? 0.1F : 0.35F);
         }
      }
   }

   // ---------------------------------------------------------------- the mender's bench, the guest

   private void mender(GateStage stage, Night night) {
      double[] at = bench(stage.arrangement);
      night.bench = stage.prop("bench", at[0], at[1], at[2], 0, 0, 1.8F, 3.2F, (prop, hunter) -> {
         if (stage.won || prop.state() >= 3 || stage.age - night.struckAt < 10 || this.guarded(stage, night)) {
            return;
         }
         night.struckAt = stage.age;
         prop.state(prop.state() + 1);
         stage.sound(SoundEvents.DECORATED_POT_HIT, at[0], at[1] + 2, at[2], 1.6F, 0.6F + 0.15F * prop.state());
         Vec3 p = stage.world(at[0] + 0.3, at[1] + 2.1, at[2]);
         Fx.shards(stage.level, p.x, p.y, p.z, 8 * prop.state(), 0.2, 0.3, 0xF0C050);
         if (prop.state() == 3) {
            stage.sound(SoundEvents.DECORATED_POT_SHATTER, at[0], at[1] + 2, at[2], 2.4F, 0.6F);
            stage.memory.put("mended", 1);
            stage.say("bench");
            if (stage.lord() instanceof GateB2Nine lord && lord.isAlive()) {
               lord.lose(GateB2Nine.LANDLORD + 4);
            }
         }
      });
   }

   /** Somebody still stands by the bench: the fifth group, or the guest. */
   private boolean guarded(GateStage stage, Night night) {
      return !stage.down(5) || !stage.down(6) || stage.red && stage.clear == GateRoll.Clear.PURGE && night.guest == 0
         || night.guest != 0 && stage.level.getEntity(night.guest) instanceof Mob mob && mob.isAlive();
   }

   /** In a red gate: somebody very large, for sale. */
   private void guest(GateStage stage, Night night) {
      boolean yard = stage.arrangement == 0;
      double x = yard ? -45 : -47, y = yard ? 4 : 15, z = yard ? 0 : -3;
      Mob mob = stage.pack("mowziesmobs:ferrous_wroughtnaut", x, y, z, -90);
      if (mob == null) {
         mob = this.put(stage, 6, 'D', x, y, z, -90);
         night.asleep.add(6);
      }
      if (mob != null) {
         night.guest = mob.getId();
         stage.sound(SoundEvents.ANVIL_PLACE, x, y, z, 1.6F, 0.5F);
      }
   }

   // ---------------------------------------------------------------- the stall that closed on time

   private void stall(GateStage stage, Night night) {
      int[] at = shut(stage.arrangement);
      this.wall(stage, at[0], 0, at[1] - 2, at[0], 4, at[1] + 2, true);
      double x = at[0] - 0.5, z = at[1];
      night.closed = stage.prop("closed", x, 0, z, 90, 0, 2.4F, 2.6F, (prop, hunter) -> {
         if (stage.won || stage.age - night.knockedAt < 15) {
            return;
         }
         night.knockedAt = stage.age;
         int state = prop.state();
         if (state < 3) {
            stage.sound(SoundEvents.WOODEN_DOOR_CLOSE, x, 1.5, z, 0.7F, 1.6F);
            stage.sound(SoundEvents.BAMBOO_WOOD_HIT, x, 1.5, z, 1.4F, 0.8F);
            prop.state(state + 1);
            if (state == 1) {
               stage.after(8, () -> stage.sound(SoundEvents.FLINTANDSTEEL_USE, x + 1, 1.5, z, 0.5F, 1.3F));
            } else if (state == 2) {
               stage.after(24, () -> stage.sound(SoundEvents.BAMBOO_WOOD_TRAPDOOR_OPEN, x, 2, z, 1.2F, 0.6F));
               stage.after(64, () -> {
                  this.wall(stage, at[0], 0, at[1] - 2, at[0], 4, at[1] + 2, false);
                  stage.sound(SoundEvents.BARREL_OPEN, x, 2, z, 1.2F, 0.7F);
               });
            }
         } else if (state == 3 && prop.since(0) > 70) {
            prop.state(4);
            stage.sound(SoundEvents.CHEST_OPEN, x + 1.8, 1.4, z, 0.8F, 1.5F);
            stage.find(hunter);
         }
      });
   }

   // ---------------------------------------------------------------- waves

   @Override
   protected void wave(GateStage stage, int wave, int waves) {
      int d = stage.elites(1);
      switch (wave) {
         case 1 -> this.come(stage, "RRR", 0, stage.arrangement == 0 ? 0 : 1);
         case 2 -> this.come(stage, "TTS", stage.arrangement == 0 ? 1 : 2, 2);
         case 3 -> this.come(stage, "RRSS", stage.arrangement == 0 ? 3 : 0, stage.arrangement == 0 ? 3 : 1);
         case 4 -> this.come(stage, "TTRR", stage.arrangement == 0 ? 0 : 2, stage.arrangement == 0 ? 3 : 0);
         case 5 -> {
            for (int i = 0; i < d; i++) {
               this.comes(stage, 'D', 3, i * 2, 0);
            }
            stage.owe(1);
            stage.after(50, () -> {
               stage.paid();
               this.come(stage, "SSTR", 3, stage.arrangement == 0 ? 1 : 0);
            });
         }
         default -> this.come(stage, "TTRRS", 1, stage.arrangement == 0 ? 3 : 0);
      }
   }

   /** These come, by turns from two ways; more of each kind for a larger party. */
   private void come(GateStage stage, String who, int first, int second) {
      int put = 0;
      for (char kind : new char[] {'R', 'S', 'T'}) {
         int usual = (int)who.chars().filter(c -> c == kind).count(), n = usual == 0 ? 0 : stage.count(usual);
         for (int i = 0; i < n; i++) {
            this.comes(stage, kind, put % 2 == 0 ? first : second, put / 2, put % 2);
            put++;
         }
      }
      for (int way : new int[] {first, second}) {
         double[] at = GateB2Street.ways(stage.arrangement)[way];
         stage.sound(SoundEvents.FENCE_GATE_OPEN, at[0], at[1] + 1, at[2], 2.5F, 0.6F);
         Vec3 p = stage.world(at[0], at[1] + 1, at[2]);
         stage.level.sendParticles(ParticleTypes.CLOUD, p.x, p.y, p.z, 20, 1.4, 0.8, 1.4, 0.03);
      }
   }

   private void comes(GateStage stage, char kind, int way, int place, int row) {
      double[] at = GateB2Street.ways(stage.arrangement)[way];
      double x = at[0], z = at[2];
      if (Math.abs(x) < 1) {
         // on the steps and the landing: side by side
         x += (place % 5 - 2) * 2.2 + row * 1.1;
      } else if (stage.arrangement == 1 && way >= 2) {
         // one behind another down the alley
         x += place * 1.9;
         z += row * 1.8 - 0.9;
      } else {
         x -= Math.signum(x) * (place * 1.8);
         z += row * 1.8 - 0.9;
      }
      FloorMob mob = this.put(stage, stage.waveGroup(), kind, x, at[1], z, 0);
      if (mob != null) {
         int[] lamp = GateB2Street.lamp(stage.arrangement);
         Vec3 to = stage.world(lamp[0], lamp[1], lamp[2]);
         mob.face(to.x, to.z, 180.0F);
         mob.rouse();
      }
   }

   // ---------------------------------------------------------------- the Lord

   @Override
   protected void opened(GateStage stage) {
      Night night = this.night(stage);
      night.shutter.state(1);
      for (int k = 0; k < 5; k++) {
         int part = k;
         stage.after(1 + k * 5, () -> stage.sound(SoundEvents.BAMBOO_WOOD_TRAPDOOR_OPEN, -10.6 + part * 5.3, 16, -28, 2.6F, 0.55F + 0.05F * part));
      }
      stage.after(34, () -> this.wall(stage, -13, 14, -28, 13, 24, -28, false));
   }

   @Override
   protected void lord(GateStage stage) {
      Night night = this.night(stage);
      double[] at = stage.clear == GateRoll.Clear.HOLD ? stage.arrangement == 0 ? new double[] {0, 8, -10} : new double[] {0, 0, 24} : new double[] {0, 14, -52};
      GateB2Nine lord = stage.lord(nine.get(), at[0], at[1], at[2], 0);
      if (night.robe != null) {
         night.robe.discard();
         night.robe = null;
      }
      if (lord == null) {
         return;
      }
      stage.sound(SoundEvents.BREEZE_INHALE, at[0], at[1] + 3, at[2], 3.0F, 0.5F);
      stage.after(22, () -> stage.sound(SoundEvents.BRUSH_GENERIC, at[0], at[1] + 3, at[2], 2.0F, 0.7F));
      stage.after(32, () -> stage.sound(SoundEvents.WOODEN_BUTTON_CLICK_ON, at[0], at[1] + 5, at[2], 2.6F, 1.0F));
      stage.after(42, () -> stage.sound(SoundEvents.BAMBOO_WOOD_TRAPDOOR_OPEN, at[0], at[1] + 5, at[2], 3.0F, 1.7F));
      if (night.carp != null && stage.clear == GateRoll.Clear.HOLD) {
         night.carp.state(2);
      }
   }

   @Override
   protected void turned(GateStage stage, int phase) {
      Night night = this.night(stage);
      if (stage.clear == GateRoll.Clear.HUNT && stage.lord() != null) {
         stage.move(stage.lord(), 0, 14, -52);
      }
      night.great.state(SEES);
      night.breath = -1;
      night.breathAt = stage.age + 240;
      stage.sound(SoundEvents.BELL_BLOCK, 0, 33, -58, 5.0F, 0.5F);
      if (phase == 2) {
         stage.after(30, () -> stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 0, 36, -58, 4.0F, 0.5F));
      }
   }

   /** The court's lanterns go half down, or come up again. */
   static void dim(GateStage stage, boolean down) {
      if (stage != null && !stage.won && (down || stage.mood() == DIM)) {
         stage.mood(down ? DIM : BACK);
      }
   }

   /** She has thrown her parasol away: it hangs over the court and turns. */
   static void umbrella(GateStage stage) {
      if (stage != null && stage.gate instanceof GateB2 plan) {
         Night night = plan.night(stage);
         if (night.umbrella == null) {
            night.umbrella = stage.prop("umbrella", 0, 27, -45, 0, 0);
         }
      }
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void tick(GateStage stage) {
      Night night = this.night(stage);
      if (night.hall == null) {
         return;
      }
      if (stage.won) {
         return;
      }
      if (stage.age % 5 == 0) {
         this.wakes(stage, night);
      }
      if (stage.red && stage.clear == GateRoll.Clear.PURGE && night.guest == 0 && stage.age % 20 == 0 && stage.down(5)) {
         this.guest(stage, night);
      }
      if (night.lamp != null && stage.age % 10 == 0) {
         int left = Math.clamp((stage.anchor() + 9) / 10, 0, 10);
         if (left != night.lamps) {
            night.lamps = left;
            night.lamp.state(left);
         }
      }
      if (stage.lord() instanceof GateB2Nine lord && lord.isAlive()) {
         this.beside(stage, night, lord);
      }
      this.air(stage, night);
   }

   /** Groups wake here, and only as many as may be awake together. */
   private void wakes(GateStage stage, Night night) {
      for (int group : List.copyOf(night.asleep)) {
         List<FloorMob> all = stage.group(group);
         if (all.isEmpty() || all.stream().anyMatch(m -> !m.asleep())) {
            night.asleep.remove((Integer)group);
            continue;
         }
         boolean purge = stage.clear == GateRoll.Clear.PURGE;
         boolean near;
         if (group == 4 && purge) {
            near = stage.down(3) && stage.hunters().stream().anyMatch(p -> stage.y(p.getY()) > 7.0 && stage.z(p.getZ()) < 6.0 && stage.z(p.getZ()) > -28.0 && Math.abs(stage.x(p.getX())) < 23.0);
         } else {
            double reach = group == 6 ? 4.0 : group == 3 || group == 4 ? 14.0 : 12.0;
            near = stage.hunters().stream().anyMatch(p -> all.stream().anyMatch(m -> Math.abs(m.getY() - p.getY()) < 5.0 && m.distanceToSqr(p) < reach * reach));
         }
         if (near && stage.awake() + all.size() <= Math.max(stage.most(), all.size())) {
            night.asleep.remove((Integer)group);
            stage.wake(group);
         }
      }
   }

   /** What the place does while she is on her feet: the drum, the stalls she comes from, the Great Mask's breath. */
   private void beside(GateStage stage, Night night, GateB2Nine lord) {
      if (stage.age % 16 == 0 && !lord.asleep() && lord.act() != FloorMob.WAKE) {
         stage.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), stage.x(lord.getX()), stage.y(lord.getY()) + 2, stage.z(lord.getZ()), stage.age % 64 == 0 ? 2.4F : 1.5F, lord.phase() > 1 ? 0.7F : 0.6F);
      }
      int coming = lord.coming();
      for (int i = 0; i < 6; i++) {
         if (night.stalls[i] != null) {
            int to = i == coming ? 1 : 0;
            if (night.stalls[i].state() != to) {
               night.stalls[i].state(to);
            }
            if (to == 1 && stage.age % 3 == 0) {
               double[] at = stalls(stage.arrangement)[i];
               stage.sound(SoundEvents.BONE_BLOCK_HIT, at[3], at[4] + 1, at[5], 1.8F, 1.2F + stage.level.random.nextFloat() * 0.6F);
            }
         }
      }
      if (lord.phase() < 2) {
         return;
      }
      if (night.breath < 0) {
         boolean busy = lord.act() == GateB2Nine.GOLD || lord.act() == GateB2Nine.TENTH || lord.act() == GateLord.TURN;
         boolean there = stage.hunters().stream().anyMatch(p -> stage.z(p.getZ()) < -28 && stage.y(p.getY()) > 12);
         if (stage.age >= night.breathAt && !busy && there) {
            night.breath = 0;
            night.great.state(BREATHES);
            night.hall.state(stage.arrangement | BREATH);
            stage.sound(SoundEvents.BREEZE_INHALE, 0, 28, -58, 5.0F, 0.4F);
            stage.sound(SoundEvents.CHAIN_STEP, 0, 28, -45, 4.0F, 0.6F);
         }
         return;
      }
      int t = night.breath++;
      if (t < 30 && t % 4 == 0) {
         // where the wind will go
         Vec3 at = stage.world(0, 14, -61);
         GateB2Crowd.strip(stage.level, at.x, at.y, at.z, 0, 0, 32, 10, GateB2Crowd.WARN);
      }
      if (t == 30) {
         stage.sound(SoundEvents.BREEZE_SHOOT, 0, 26, -58, 5.0F, 0.4F);
         stage.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0, 20, -50, 3.0F, 0.6F);
         lord.blownOut();
      }
      if (t >= 30 && t < 60) {
         for (ServerPlayer player : stage.hunters()) {
            double x = stage.x(player.getX()), y = stage.y(player.getY()), z = stage.z(player.getZ());
            if (Math.abs(x) < 5.4 && y > 12.5 && y < 20 && z > -61.5 && z < -28 && !Holds.held(player)) {
               Vec3 going = player.getDeltaMovement();
               player.setDeltaMovement(going.x, going.y, Math.max(going.z, 0.24));
               player.hurtMarked = true;
            }
         }
         Vec3 from = stage.world(0, 21, -60);
         for (int k = 0; k < 5; k++) {
            RandomSource r = stage.level.random;
            // with no count the three numbers are the way it flies
            stage.level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(k % 3 == 0 ? Items.RED_DYE : Items.PAPER)), from.x + (r.nextDouble() - 0.5) * 9, from.y - r.nextDouble() * 5, from.z + r.nextDouble() * 22, 0,
               (r.nextDouble() - 0.5) * 0.2, 0.1, 1.0, 0.9);
         }
         if (t % 6 == 0) {
            stage.level.sendParticles(ParticleTypes.CLOUD, from.x, from.y - 4, from.z + 3, 0, 0, -0.1, 1.0, 0.9);
         }
      }
      if (t == 66) {
         night.great.state(SEES);
      }
      if (t >= 80) {
         night.breath = -1;
         night.hall.state(stage.arrangement);
         night.breathAt = stage.age + (lord.phase() > 2 ? 240 : 360 + stage.level.random.nextInt(120));
      }
   }

   // ---------------------------------------------------------------- the air of the place

   private void air(GateStage stage, Night night) {
      RandomSource r = stage.level.random;
      List<ServerPlayer> all = stage.everyone();
      if (all.isEmpty()) {
         return;
      }
      ServerPlayer one = all.get(r.nextInt(all.size()));
      double px = stage.x(one.getX()), py = stage.y(one.getY()), pz = stage.z(one.getZ());
      if (stage.age % 14 == 0) {
         // a crowd behind walls: steps and silk, never a word
         double a = r.nextDouble() * Math.PI * 2;
         stage.sound(r.nextBoolean() ? SoundEvents.WOOL_STEP : SoundEvents.BAMBOO_WOOD_STEP, px + Math.cos(a) * 13, py + 1, pz + Math.sin(a) * 13, 0.7F, 0.6F + r.nextFloat() * 0.5F);
      }
      boolean lord = stage.lord() != null;
      if (stage.age % 500 == 60 && !lord) {
         for (int i = 0; i < 9; i++) {
            float pitch = TUNE[i];
            stage.after(1 + BEATS[i], () -> {
               if (stage.lord() == null && !stage.won) {
                  stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 0, 30, -58, 9.0F, pitch);
               }
            });
         }
      }
      if (stage.age % 6 == 0) {
         // an ember by the string nearest to somebody
         double[] near = null;
         for (double[] q : GateB2Shapes.STRINGS) {
            near = near == null || Math.abs(q[0] - pz) < Math.abs(near[0] - pz) ? q : near;
         }
         int half = GateB2Street.half((int)near[0]);
         Vec3 at = stage.world((r.nextDouble() - 0.5) * 2 * half, GateB2Street.level((int)near[0]) + near[1] - 4, near[0]);
         stage.level.sendParticles(ParticleTypes.SMALL_FLAME, at.x, at.y, at.z, 1, 0.3, 0.4, 0.3, 0.004);
      }
      if (stage.age % 4 == 0) {
         // the rain has only just stopped
         int z = (int)Math.clamp(pz + r.nextInt(24) - 12, -58, 60), half = GateB2Street.half(z), side = r.nextBoolean() ? 1 : -1;
         Vec3 at = stage.world(side * (half - 0.6), GateB2Street.level(z) + 5, z);
         stage.level.sendParticles(ParticleTypes.FALLING_WATER, at.x, at.y, at.z, 1, 0.1, 0, 0.3, 0);
         if (stage.age % 40 == 0) {
            stage.sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, side * (half - 1), GateB2Street.level(z), z, 0.8F, 0.9F + r.nextFloat() * 0.4F);
         }
      }
      if (stage.age % 8 == 0) {
         // three stalls cook
         double[] at = new double[][] {{-12, 0, 27}, {12, 0, 43}, {20, 8, 3}}[stage.age / 8 % 3];
         Vec3 p = stage.world(at[0], at[1] + 2, at[2] + (r.nextDouble() - 0.5) * 3);
         stage.level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.x, p.y, p.z, 0, 0.0, 0.05, 0.0, 0.5);
      }
      if (stage.arrangement == 1 && stage.age % 10 == 0) {
         Vec3 p = stage.world(40 + r.nextInt(14), 7, -10.5);
         stage.level.sendParticles(ParticleTypes.FALLING_LAVA, p.x, p.y, p.z, 1, 0.3, 0, 0.1, 0);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return AFTER + 320;
   }

   /** All that is lit in this arrangement, in the order it goes out: from the top of the hill to the foot, and in each row from the west to the east. */
   public static List<GateB2Shapes.Lit> dark(int arrangement) {
      return GateB2Shapes.lits().stream().filter(l -> (l.stands() >> arrangement & 1) != 0)
         .sorted(Comparator.comparingInt((GateB2Shapes.Lit l) -> (int)Math.floor((l.z() + 64) / 4.0)).thenComparingDouble(GateB2Shapes.Lit::x).thenComparing(GateB2Shapes.Lit::bone)).toList();
   }

   /** When the i-th of n goes out, in ticks of the ending: slowly at first, then like a hand along a keyboard. */
   public static float out(int i, int n) {
      return i == 0 ? 2.0F : 20.0F + 160.0F * (float)Math.pow(i / (double)n, 1.0 / 2.2);
   }

   @Override
   protected void ending(GateStage stage, int tick) {
      Night night = this.night(stage);
      if (tick == 0) {
         stage.mood(NIGHT);
         night.dark = dark(stage.arrangement);
         night.hall.state(stage.arrangement);
         night.great.state(SLEEPS);
         if (night.umbrella != null) {
            night.umbrella.state(1);
         }
         for (FloorProp stall : night.stalls) {
            if (stall != null) {
               stall.state(0);
            }
         }
      }
      if (stage.lord() != null && !stage.lord().isRemoved()) {
         night.robeAt = stage.lord().position();
         night.robeYaw = stage.lord().yBodyRot;
      } else if (night.robeAt != null) {
         // she is gone: what lies there is only a robe
         stage.prop("fallen", stage.x(night.robeAt.x), stage.y(night.robeAt.y), stage.z(night.robeAt.z), night.robeYaw, 0);
         night.robeAt = null;
      }
      int t = tick - AFTER;
      if (t < 0) {
         return;
      }
      if (t == 0) {
         stage.mood(MORNING);
         night.hall.state(stage.arrangement | ENDING);
         if (night.carp != null) {
            night.carp.state(1);
         }
      }
      for (int i = 0; i < 8; i++) {
         // the strings nobody cut go out with those beside them
         if (night.strings[i].state() == 0 && t >= 20 + 160 * Math.pow((GateB2Shapes.CLEATS[i][3] + 64) / 128, 1 / 2.2)) {
            night.strings[i].state(3);
         }
      }
      // one small breath for each, where it goes out
      int told = 0;
      for (int i = 0; i < night.dark.size() && told < 2; i++) {
         if ((int)out(i, night.dark.size()) == t) {
            GateB2Shapes.Lit l = night.dark.get(i);
            stage.sound(SoundEvents.CANDLE_EXTINGUISH, l.x(), l.y(), l.z(), 2.2F, 0.7F + 0.6F * i / night.dark.size());
            Vec3 at = stage.world(l.x(), l.y() - 0.6, l.z());
            stage.level.sendParticles(ParticleTypes.SMOKE, at.x, at.y, at.z, 3, 0.1, 0.1, 0.1, 0.005);
            told++;
         }
      }
      switch (t) {
         case 80, 236, 292 -> stage.sound(SoundEvents.PARROT_AMBIENT, t == 236 ? 15 : -14, 12, t == 80 ? -30 : 20, 2.0F, 1.5F);
         case 120 -> {
            // the one that closed on time hangs out its lantern for the new day
            this.wall(stage, shut(stage.arrangement)[0], 0, shut(stage.arrangement)[1] - 2, shut(stage.arrangement)[0], 4, shut(stage.arrangement)[1] + 2, false);
            night.closed.state(5);
         }
         case 150 -> {
            night.great.state(CRACKS);
            stage.sound(SoundEvents.WOODEN_DOOR_OPEN, 0, 33, -58, 6.0F, 0.5F);
            stage.sound(SoundEvents.LADDER_STEP, 0, 33, -58, 6.0F, 0.5F);
         }
         case 180 -> {
            night.great.state(OPENS);
            stage.sound(SoundEvents.IRON_DOOR_OPEN, -12, 33, -60, 7.0F, 0.5F);
            stage.sound(SoundEvents.IRON_DOOR_OPEN, 12, 33, -60, 7.0F, 0.55F);
            stage.sound(SoundEvents.BAMBOO_WOOD_TRAPDOOR_OPEN, 0, 17, -60, 5.0F, 0.5F);
         }
         case 200 -> stage.sound(SoundEvents.ELYTRA_FLYING, 0, 20, -50, 0.5F, 0.6F);
         case 240 -> stage.sound(SoundEvents.BELL_RESONATE, 0, 33, -60, 3.0F, 1.2F);
         case 260 -> {
            for (ServerPlayer player : stage.everyone()) {
               Vec3 at = player.position().add(player.getLookAngle().multiply(1, 0, 1).normalize().scale(1.6));
               stage.prop("folded", stage.x(at.x), stage.y(at.y), stage.z(at.z), player.getYRot(), 0);
               stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.BOOK_PAGE_TURN, net.minecraft.sounds.SoundSource.AMBIENT, 1.0F, 0.8F);
            }
         }
         case 300 -> stage.sound(SoundEvents.BRUSH_GENERIC, 8, 0, 44, 1.6F, 0.8F);
         default -> {
         }
      }
      // the tune once more, and this time with its last note
      for (int i = 0; i < TUNE.length; i++) {
         if (t == 200 + BEATS[i]) {
            stage.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 0, 30, -58, 9.0F, TUNE[i]);
         }
      }
      if (t > 220 && t < 300 && t % 5 == 0) {
         // the shutters of the shops, one after another, down the hill
         int z = -56 + (t - 220) / 5 * 7;
         stage.sound(SoundEvents.BAMBOO_WOOD_TRAPDOOR_CLOSE, t % 10 == 0 ? -13 : 13, GateB2Street.level(z) + 2, z, 1.6F, 0.8F);
      }
   }
}
