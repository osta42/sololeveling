package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Gate d5, The Crows' Assize: a bare hill in the wind, one great tree black with crows, and under it a court that takes
 * whoever comes. Its Lord is the Crow Judge. (docs/gates/d5-crows-assize.md)
 */
public final class GateD5 extends GatePlan {
   /** What the flock does: it sits; one hunter is named; it has risen, and again with one named; hush; it leaves; it is gone. */
   public static final int SITTING = 0, NAMED = 1, RISEN = 2, RISEN_NAMED = 3, HUSH = 4, LEAVING = 5, EMPTY = 6;

   static DeferredHolder<EntityType<?>, EntityType<GateD5Crow.Tipstaff>> TIPSTAFF;
   static DeferredHolder<EntityType<?>, EntityType<GateD5Crow.Pleader>> PLEADER;
   static DeferredHolder<EntityType<?>, EntityType<GateD5Jury>> JURY;
   static DeferredHolder<EntityType<?>, EntityType<GateD5Judge>> JUDGE;

   private static final Map<GateStage, Court> COURTS = new StageMap<>();
   private static final double WAKES = 13;

   public GateD5() {
      super("d5", 0xE6C27A);
   }

   @Override
   GateSpoils.Entry[] own() {
      return GateSpoils.things(GateSpoils.e("minecraft:black_wool", 8, 16), GateSpoils.e("minecraft:dark_oak_log", 16, 32), GateSpoils.e("supplementaries:feather_block", 4, 8));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-56, -30, -72, 56, 62, 56);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, GateD5Place.FOOT, 37);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, 0);
   }

   @Override
   protected void build(FloorCanvas canvas, int arrangement) {
      GateD5Place.build(canvas, arrangement);
   }

   @Override
   public int fallBelow() {
      return -20;
   }

   @Override
   public float fallCost() {
      return 0;
   }

   @Override
   protected boolean safe(double x, double y, double z) {
      return GateD5Place.safe(x, y, z);
   }

   @Override
   protected boolean digs(GateStage stage, BlockPos place) {
      return !GateD5Place.kept(place.getX(), place.getY(), place.getZ());
   }

   // ---------------------------------------------------------------- its shapes

   @Override
   protected void shape(String name, SculptProps s) {
      GateD5Shapes.carve(name, s);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "roost", "wheel", "stream", "cordon", "spout", "papers", "jurybox", "heap", "bell", "mirror", "key", "gate", "hoard", "last", "relics", "quill", "tipstaff", "pleader", "jury", "judge");
   }

   @Override
   public double reach(String shape) {
      return switch (shape) {
         case "roost", "wheel", "stream", "papers" -> 170;
         case "cordon", "spout" -> 60;
         case "jurybox" -> 40;
         default -> 24;
      };
   }

   @Override
   public List<View> views() {
      return List.of(new View("foot", 0, -10, 37.5, 180, -14), new View("fold", -17, -7, 29, 145, -6), new View("stones", 17, -7, 29, 215, -6), new View("gallery", -23, -2, 9, 215, -8), new View("pens", 23, -2, 9, 145, -8),
         new View("gateway", -17, 0, 0, 262, -4), new View("gateway2", 16, 0, 1, 98, -4), new View("court", 0, 0, 9, 180, -20), new View("dock", 2, 0, 5, 30, 4), new View("bench", -7, 0, -3, 205, -8), new View("hollow", 1, 0, -37, 12, 6), new View("tree", 12, 0, 6, 160, -34),
         new View("above", -30, 26, 44, 212, 22),
         new View("crook", -5, 0, -2, 180, 0, 14, "tipstaff", GateD5Crow.Tipstaff.CROOK), new View("stoop", -5, 0, -2, 180, -4, 12, "pleader", GateD5Crow.Pleader.STOOP), new View("jury", -5, 0, -2, 180, -4, 20, "jury", GateD5Jury.AFTER),
         new View("order", 0, 0, 2, 180, -8, 20, "judge", GateD5Judge.ORDER), new View("wings", 0, 0, 2, 180, -8, 13, "judge", GateD5Judge.WINGS), new View("sentence", 0, 0, 2, 180, -8, 28, "judge", GateD5Judge.SENTENCE));
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      TIPSTAFF = FloorMob.type("gd5", "tipstaff", GateD5Crow.Tipstaff::new, 0.9F, 2.6F);
      PLEADER = FloorMob.type("gd5", "pleader", GateD5Crow.Pleader::new, 1.0F, 1.1F);
      JURY = FloorMob.type("gd5", "jury", GateD5Jury::new, 2.6F, 2.6F);
      JUDGE = FloorMob.type("gd5", "judge", GateD5Judge::new, 2.0F, 4.2F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(TIPSTAFF.get(), FloorMob.stats(1.7, 1.0, 0.24).build());
      event.put(PLEADER.get(), FloorMob.stats(0.75, 0.8, 0.30).build());
      event.put(JURY.get(), FloorMob.stats(1.4, 1.0, 0.30).build());
      event.put(JUDGE.get(), GateLord.lord(Rank.D, 1.45, 0.24).build());
   }

   @Override
   public int enemies() {
      return 11;
   }

   @Override
   public int areas() {
      return 2;
   }

   // ---------------------------------------------------------------- one session of the court

   static Court of(GateStage stage) {
      return COURTS.computeIfAbsent(stage, Court::new);
   }

   /** Stars over whoever stands open. */
   static void stars(ServerLevel level, LivingEntity mob) {
      double y = mob.getY() + mob.getBbHeight() + 0.35, r = 0.35 + mob.getBbWidth() * 0.35, from = mob.tickCount * 0.3;
      for (int i = 0; i < 4; i++) {
         double a = from + i * Math.PI / 2;
         level.sendParticles(ParticleTypes.WAX_ON, mob.getX() + Math.cos(a) * r, y, mob.getZ() + Math.sin(a) * r, 1, 0, 0, 0, 0);
      }
   }

   /** One of the things the crows cannot let lie. */
   private static final class Shining {
      FloorProp prop;
      Vec3 at;
      int struck = -10000;
   }

   /** What is kept about one fight: its things, who is named, what the flock does. */
   static final class Court {
      private static final int RINGS = 100, DULL = 800;
      final GateStage stage;
      private final List<Shining> shining = new ArrayList<>();
      private final List<GateD5Jury> juries = new ArrayList<>();
      private final Set<Integer> roused = new HashSet<>();
      private FloorProp hall, papers, jurybox, heap, gate, cordon, hoard, relics;
      private int idle;
      private boolean shut, risen, ringed, witness;

      Court(GateStage stage) {
         this.stage = stage;
      }

      private void mood() {
         boolean named = !this.juries.isEmpty();
         int now = this.risen ? named ? RISEN_NAMED : RISEN : named ? NAMED : SITTING;
         if (this.stage.mood() != now) {
            this.stage.mood(now);
         }
      }

      GateD5Judge judge() {
         return this.stage.lord() instanceof GateD5Judge judge && judge.isAlive() ? judge : null;
      }

      // ------------------------------------------------------- what shines

      private void shining(String shape, double x, double y, double z) {
         Shining one = new Shining();
         one.at = this.stage.world(x, y + 1, z);
         one.prop = this.stage.prop(shape, x, y, z, 0, 0, 1.5F, 2.1F, (prop, hunter) -> {
            if (one.prop.state() != 0) {
               this.stage.sound(SoundEvents.CHAIN_HIT, x, y + 1, z, 0.8F, 0.7F);
               return;
            }
            one.struck = this.stage.age;
            one.prop.state(1);
            switch (shape) {
               case "bell" -> this.stage.sound(SoundEvents.BELL_BLOCK, x, y + 1, z, 4.0F, 0.9F);
               case "mirror" -> this.stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, x, y + 1, z, 4.0F, 1.2F);
               default -> this.stage.sound(SoundEvents.CHAIN_PLACE, x, y + 1, z, 4.0F, 1.6F);
            }
            this.stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), x, y + 1, z, 3.0F, 0.8F);
            Vec3 at = one.at;
            this.stage.level.sendParticles(ParticleTypes.WAX_ON, at.x, at.y + 0.4, at.z, 24, 0.5, 0.5, 0.5, 0.4);
         });
         this.shining.add(one);
      }

      /** The nearest thing that flashes now, within so far; null if there is none. */
      Vec3 shines(Vec3 from, double reach) {
         Vec3 best = null;
         for (Shining one : this.shining) {
            if (this.stage.age - one.struck < RINGS && one.at.distanceTo(from) < reach && (best == null || one.at.distanceTo(from) < best.distanceTo(from))) {
               best = one.at;
            }
         }
         return best;
      }

      private void dim() {
         for (Shining one : this.shining) {
            int since = this.stage.age - one.struck;
            if (one.prop.state() == 1 && since >= RINGS) {
               one.prop.state(2);
               Vec3 at = one.at;
               this.stage.level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y, at.z, 6, 0.3, 0.3, 0.3, 0.02);
            } else if (one.prop.state() == 2 && since >= RINGS + DULL) {
               one.prop.state(0);
               this.stage.level.playSound(null, one.at.x, one.at.y, one.at.z, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.BLOCKS, 0.8F, 1.6F);
            }
         }
      }

      // ------------------------------------------------------- the officers

      List<GateD5Crow.Pleader> pleaders(Vec3 from, double reach) {
         return this.stage.level.getEntitiesOfClass(GateD5Crow.Pleader.class, new AABB(from, from).inflate(reach), m -> m.isAlive() && !m.asleep());
      }

      /** Three knocks: whoever speaks goes for this hunter, two by two. */
      void knocked(Vec3 from, ServerPlayer hunter) {
         int i = 0;
         for (GateD5Crow.Pleader one : this.pleaders(from, 28)) {
            one.called(hunter, i / 2 * 22);
            i++;
         }
      }

      // ------------------------------------------------------- the sentence

      boolean out() {
         this.juries.removeIf(j -> !j.isAlive() || j.isRemoved());
         return !this.juries.isEmpty();
      }

      void name(ServerPlayer hunter) {
         hunter.addEffect(new MobEffectInstance(MobEffects.GLOWING, 280, 0, false, false));
         this.stage.mood(this.risen ? RISEN_NAMED : NAMED);
         this.stage.sound(SoundEvents.PHANTOM_FLAP, 0, 26, -20, 7.0F, 0.5F);
         this.stage.sound(SoundEvents.PARROT_IMITATE_PHANTOM, 0, 22, -20, 6.0F, 0.5F);
      }

      void forget(ServerPlayer hunter) {
         if (hunter != null) {
            hunter.removeEffect(MobEffects.GLOWING);
         }
      }

      /** Twelve leave their posts. */
      void goes(ServerPlayer hunter) {
         int m = this.stage.arrangement == 0 ? 1 : -1;
         GateD5Jury jury = this.stage.add(0, JURY.get(), 14 * m, 1.4, 0, 90 * m);
         if (jury == null) {
            return;
         }
         GateStage.worthless(jury);
         jury.after(hunter);
         this.juries.add(jury);
         this.jurybox.state(1);
         this.stage.sound(SoundEvents.PHANTOM_FLAP, 14 * m, 2, 0, 4.0F, 0.9F);
      }

      /** One of the juries is done: if none is left they sit again. */
      void home(GateD5Jury jury) {
         this.juries.remove(jury);
         this.stage.prop("spout", this.stage.x(jury.getX()), this.stage.y(jury.getY()), this.stage.z(jury.getZ()), 0, 3).passing(60);
         if (!this.out() && this.jurybox.state() == 1) {
            this.jurybox.state(2);
         }
      }

      /** He has them on him: the flock laughs. */
      void calm() {
         this.stage.sound(SoundEvents.PARROT_IMITATE_VEX, 0, 24, -20, 7.0F, 0.6F);
         this.stage.after(5, () -> this.stage.sound(SoundEvents.PARROT_IMITATE_VEX, 6, 26, -18, 7.0F, 0.75F));
         this.stage.after(9, () -> this.stage.sound(SoundEvents.PARROT_IMITATE_VEX, -6, 28, -22, 7.0F, 0.5F));
      }

      /** Whatever flies about on the court's business comes back at once. */
      void recall() {
         for (GateD5Jury jury : List.copyOf(this.juries)) {
            this.forget(jury.named());
            this.home(jury);
            jury.discard();
         }
      }

      // ------------------------------------------------------- all rise

      void heads() {
         this.stage.mood(NAMED);
         this.stage.sound(SoundEvents.PARROT_HURT, 0, 26, -22, 7.0F, 0.5F);
      }

      void empties() {
         this.risen = true;
         this.stage.mood(RISEN);
         for (int i = 0; i < 5; i++) {
            this.spout(-16 + i * 10, 26 + i % 2 * 8, -26 + i % 3 * 5, i * 4);
         }
         this.stage.sound(SoundEvents.ENDER_DRAGON_FLAP, 0, 24, -20, 10.0F, 0.5F);
         this.stage.sound(SoundEvents.PHANTOM_FLAP, 8, 24, -16, 9.0F, 0.6F);
         this.stage.sound(SoundEvents.PARROT_IMITATE_PHANTOM, -6, 28, -20, 9.0F, 0.5F);
      }

      private void spout(double x, double y, double z, int after) {
         this.stage.after(Math.max(1, after), () -> this.stage.prop("spout", x, y, z, 0, 2).passing(90));
      }

      void stands() {
         this.cordon = this.stage.prop("cordon", 0, 0, 0, 0, 0);
         this.stage.after(26, () -> this.ringed = true);
         this.stage.sound(SoundEvents.ENDER_DRAGON_FLAP, 0, 6, 0, 8.0F, 0.6F);
      }

      /** Who touches the wall of crows is pecked, and pushed in. */
      private void wall() {
         if (!this.ringed || this.cordon == null) {
            return;
         }
         if (this.stage.age % 9 == 0) {
            double a = this.stage.level.random.nextDouble() * Math.PI * 2;
            this.stage.sound(SoundEvents.PHANTOM_FLAP, Math.cos(a) * 15, 2, Math.sin(a) * 15, 1.4F, 1.1F);
         }
         GateD5Judge judge = this.judge();
         if (judge == null) {
            return;
         }
         for (ServerPlayer one : this.stage.hunters()) {
            double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ()), d = Math.hypot(x, z);
            if (d > 14.3 && d < 17.6 && this.stage.y(one.getY()) > -1 && this.stage.y(one.getY()) < 6.5 && this.stage.age % 10 == 0) {
               Vec3 out = this.stage.world(x * 2, 0, z * 2);
               Fight.throwBack(one, out.x, out.z, 2.6, 0.16);
               if (this.stage.age % 20 == 0) {
                  Fight.hurt(one, Fight.area(judge), judge.power(0.28F));
                  this.stage.level.playSound(null, one.blockPosition(), SoundEvents.PARROT_HURT, SoundSource.HOSTILE, 1.0F, 0.6F);
               }
            }
         }
      }

      // ------------------------------------------------------- the hurdle in the gateway

      private void bar(boolean on) {
         if (this.shut == on) {
            return;
         }
         this.shut = on;
         int s = GateD5Place.side(this.stage.arrangement);
         for (int k = 0; k < 2; k++) {
            for (int z = -2; z <= 1; z++) {
               for (int y = 0; y < 5; y++) {
                  BlockPos at = this.stage.middle.offset(s > 0 ? 17 + k : -18 - k, y, z);
                  BlockState now = this.stage.level.getBlockState(at);
                  if (on ? now.isAir() : now.is(Blocks.BARRIER)) {
                     this.stage.level.setBlock(at, on ? Blocks.BARRIER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 2);
                  }
               }
            }
         }
      }

      // ------------------------------------------------------- waking

      /** Never more awake than the party is meant for: the rest of a roused group come as places fall free. */
      private void wakes() {
         GateStage s = this.stage;
         if (s.age % 5 != 0) {
            return;
         }
         for (int group = 1; group <= 2; group++) {
            if (!this.roused.contains(group) && s.group(group).stream().anyMatch(m -> !m.asleep() || s.everyone().stream().anyMatch(p -> p.distanceToSqr(m) < WAKES * WAKES && Math.abs(p.getY() - m.getY()) < 7))) {
               this.roused.add(group);
            }
         }
         // if nobody comes to them they come
         this.idle = s.awake() == 0 && s.near(0, 0, 60) && s.age > 300 ? this.idle + 5 : 0;
         if (this.idle > 700) {
            this.idle = 0;
            for (int group = 1; group <= 2; group++) {
               if (!this.roused.contains(group) && !s.down(group)) {
                  this.roused.add(group);
                  break;
               }
            }
         }
         int free = s.most() - s.awake();
         for (int group : this.roused) {
            for (FloorMob one : s.group(group)) {
               if (one.asleep() && free > 0) {
                  one.rouse();
                  free--;
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- the fight

   /** Pleaders on whatever stands there. Walls and fences stop feet half a block higher than they look: there they are drawn lower. */
   private static void perched(GateStage stage, int group, int... xz) {
      int spots = xz.length / 2;
      for (int i = 0, n = stage.count(spots); i < n; i++) {
         int x = xz[i % spots * 2] + (i >= spots ? 1 : 0), z = xz[i % spots * 2 + 1] + (i >= spots ? 1 : 0);
         double y = (int)Math.floor(GateD5Place.ground(x + 0.5, z + 0.5));
         boolean wall = false;
         for (int up = 9; up >= -2; up--) {
            BlockPos at = stage.middle.offset(x, (int)y + up, z);
            BlockState state = stage.level.getBlockState(at);
            if (!state.isAir() && !state.is(Blocks.LIGHT) && !state.is(Blocks.BARRIER)) {
               var body = state.getCollisionShape(stage.level, at);
               wall = state.getBlock() instanceof WallBlock || state.getBlock() instanceof FenceBlock;
               y += up + (body.isEmpty() ? 0 : body.max(net.minecraft.core.Direction.Axis.Y));
               break;
            }
         }
         GateD5Crow.Pleader one = stage.add(group, PLEADER.get(), x, y, z, (float)Math.toDegrees(Math.atan2(x, 37 - z)) + 20 * (i % 3 - 1));
         if (one != null && wall) {
            one.low();
         }
      }
   }

   private static void staffs(GateStage stage, int group, float yaw, double... xyz) {
      int spots = xyz.length / 3;
      for (int i = 0, n = stage.count(spots); i < n; i++) {
         int k = i % spots * 3;
         stage.add(group, TIPSTAFF.get(), xyz[k] + (i >= spots ? 1.4 : 0), xyz[k + 1], xyz[k + 2] + (i >= spots ? 1.4 : 0), yaw);
      }
   }

   @Override
   protected void begin(GateStage stage) {
      Court c = of(stage);
      int arr = stage.arrangement, m = arr == 0 ? 1 : -1, s = GateD5Place.side(arr);
      boolean hunt = stage.clear == GateRoll.Clear.HUNT;
      // the hall and the tree are made from the corner of the middle block, as the blocks are
      c.hall = stage.prop("hall", -0.5, 0, -0.5, 0, 0);
      stage.prop("roost", -0.5, 0, -0.5, 0, 0);
      c.jurybox = arr == 0 ? stage.prop("jurybox", -0.5, 0, -0.5, 0, 0) : stage.prop("jurybox", 0.5, 0, 0.5, 180, 0);
      for (int i = 0; i < 5; i++) {
         stage.prop("wheel", 3, 34, -24, 0, i);
      }
      stage.prop("stream", 0, 0, 0, 0, 0);
      c.papers = stage.prop("papers", 0, 0, 0, 0, 0);
      String[] names = {"bell", "mirror", "key"};
      for (int i = 0; i < 3; i++) {
         c.shining(names[i], GateD5Place.SHINES[i][0] * m, 1.5, GateD5Place.SHINES[i][1]);
      }
      int wx = -m * -GateD5Place.WAYSIDE[0], wz = GateD5Place.WAYSIDE[1];
      c.shining("mirror", wx, Math.floor(GateD5Place.ground(wx + 0.5, wz + 0.5)) + 1.5, wz);
      c.hoard = stage.prop("hoard", 0, 0, -31.1, 180, 0, 1.6F, 1.4F, (prop, hunter) -> {
         if (prop.state() == 0) {
            prop.state(1);
            c.witness = true;
            stage.sound(SoundEvents.PARROT_AMBIENT, 0, 1, -31, 1.0F, 1.3F);
            stage.after(24, () -> stage.sound(SoundEvents.CHAIN_PLACE, 0, 0, -31, 1.0F, 1.8F));
            stage.find(hunter);
         }
      });
      c.gate = stage.prop("gate", s > 0 ? 18 : -19, 0, -0.5, 0, hunt ? 1 : 0);
      if (!hunt) {
         c.bar(true);
         c.heap = stage.prop("heap", 0, GateD5Place.BENCH, GateD5Place.BENCHZ + 0.4, 0, 0);
      }
      if (arr == 0) {
         if (hunt) {
            perched(stage, 1, -28, 24, -19, 32, -12, 20);
            staffs(stage, 1, 330, -20, -7, 19);
            perched(stage, 2, -29, 2, -31, 8);
            staffs(stage, 2, 330, -23, -2, 4);
         } else {
            perched(stage, 1, -28, 24, -19, 32, -12, 20, -26, 29);
            staffs(stage, 1, 330, -20, -7, 19);
            perched(stage, 2, -29, 2, -31, 8, -27, 7, -31, 3);
            staffs(stage, 2, 330, -23, -2, 3, -22, -2, 7);
         }
      } else if (hunt) {
         perched(stage, 1, 26, 25, 24, 29, 15, 29);
         staffs(stage, 1, 30, 20, -7, 19);
         perched(stage, 2, 27, 1, 30, 7);
         staffs(stage, 2, 30, 23, -2, 4);
      } else {
         perched(stage, 1, 26, 25, 24, 29, 15, 29, 26, 20);
         staffs(stage, 1, 30, 20, -7, 19);
         perched(stage, 2, 27, 1, 29, 4, 27, 7, 31, 10);
         staffs(stage, 2, 30, 23, -2, 3, 28, -2, 5.6);
      }
   }

   /** The hurdle swings open, and somebody knocks three times. */
   @Override
   protected void opened(GateStage stage) {
      Court c = of(stage);
      int x = GateD5Place.side(stage.arrangement) * 18;
      c.gate.state(1);
      c.bar(false);
      stage.sound(SoundEvents.PHANTOM_FLAP, x, 3, 0, 4.0F, 0.9F);
      stage.after(10, () -> stage.sound(SoundEvents.FENCE_GATE_OPEN, x, 1, 0, 4.0F, 0.5F));
      for (int i = 0; i < 3; i++) {
         stage.after(44 + i * 14, () -> stage.sound(SoundEvents.WOOD_PLACE, 0, 6, -15, 9.0F, 0.5F));
      }
   }

   @Override
   protected void lord(GateStage stage) {
      Court c = of(stage);
      if (stage.clear == GateRoll.Clear.HUNT) {
         stage.lord(JUDGE.get(), 0, 0, -7, 0);
         return;
      }
      c.gate.state(1);
      c.bar(false);
      if (c.heap != null) {
         c.heap.state(1);
         c.heap.passing(60);
      }
      stage.prop("spout", 0, GateD5Place.BENCH, GateD5Place.BENCHZ + 0.5, 0, 0).passing(80);
      GateD5Judge judge = stage.lord(JUDGE.get(), 0, GateD5Place.BENCH, GateD5Place.BENCHZ + 0.5, 0);
      if (judge != null) {
         judge.onBench();
      }
      stage.sound(SoundEvents.PARROT_IMITATE_PHANTOM, 0, 6, -15, 5.0F, 0.5F);
      stage.sound(SoundEvents.ENDER_DRAGON_FLAP, 0, 6, -15, 4.0F, 0.9F);
   }

   @Override
   protected void tick(GateStage stage) {
      Court c = of(stage);
      if (stage.won) {
         return;
      }
      c.wakes();
      c.dim();
      c.out();
      if (stage.age % 4 == 0 && (stage.lord() == null || c.judge() != null && c.judge().act() != GateD5Judge.RISE && c.judge().act() != GateLord.TURN && c.judge().act() != GateD5Judge.SENTENCE)) {
         c.mood();
      }
      c.wall();
      this.air(stage);
   }

   /** Wind, all the time; dust and dry grass that go by; a caw from up there. */
   private void air(GateStage stage) {
      var random = stage.level.random;
      for (ServerPlayer player : stage.everyone()) {
         if (stage.age % 5 == 0) {
            stage.level.sendParticles(player, ParticleTypes.WHITE_ASH, false, player.getX() - 5, player.getY() + 2, player.getZ(), 4, 5, 2, 7, 0);
            // a speed and no number: it goes the way it is given
            stage.level.sendParticles(player, ParticleTypes.POOF, false, player.getX() - 9 + random.nextDouble() * 6, player.getY() + random.nextDouble() * 2, player.getZ() + (random.nextDouble() - 0.5) * 18, 0, 1, 0.02, 0.05, 0.24);
         }
         if ((stage.age + player.getId()) % 90 == 0) {
            stage.level.playSound(null, player.getX() - 6, player.getY() + 3, player.getZ(), SoundEvents.BREEZE_IDLE_AIR, SoundSource.AMBIENT, 0.5F, 0.5F);
         }
      }
      if (random.nextInt(70) == 0) {
         stage.sound(random.nextBoolean() ? SoundEvents.PARROT_HURT : SoundEvents.PARROT_IMITATE_VEX, random.nextInt(40) - 18, 24 + random.nextInt(18), -24 + random.nextInt(16), 4.0F, 0.42F + 0.2F * random.nextFloat());
      }
      if (random.nextInt(120) == 0) {
         stage.sound(SoundEvents.PHANTOM_FLAP, random.nextInt(50) - 25, 34, -24, 4.0F, 0.6F);
      }
   }

   // ---------------------------------------------------------------- the ending

   @Override
   public int endingTicks() {
      return 300;
   }

   /** There was nobody in the robe. The wind stops; the court rises; the tree is a tree. */
   @Override
   protected void ending(GateStage stage, int t) {
      Court c = of(stage);
      if (t == 0) {
         double x = stage.lord() == null ? 0 : stage.x(stage.lord().getX()), y = stage.lord() == null ? 0 : stage.y(stage.lord().getY()), z = stage.lord() == null ? 0 : stage.z(stage.lord().getZ());
         c.recall();
         c.bar(false);
         c.ringed = false;
         for (ServerPlayer one : stage.everyone()) {
            c.forget(one);
         }
         for (FloorMob one : List.copyOf(stage.level.getEntitiesOfClass(FloorMob.class, new AABB(stage.middle).inflate(90), m -> m.isAlive() && m != stage.lord()))) {
            stage.prop("spout", stage.x(one.getX()), stage.y(one.getY()), stage.z(one.getZ()), 0, 3).passing(60);
            one.discard();
         }
         stage.memory.put("rx", (int)Math.round(x * 10));
         stage.memory.put("ry", (int)Math.round(y * 10));
         stage.memory.put("rz", (int)Math.round(z * 10));
         stage.mood(HUSH);
         stage.sound(SoundEvents.WOOD_BREAK, x, y + 1, z, 3.0F, 0.5F);
      }
      double rx = stage.memory.getOrDefault("rx", 0) / 10.0, ry = stage.memory.getOrDefault("ry", 0) / 10.0, rz = stage.memory.getOrDefault("rz", 0) / 10.0;
      if (t == 6 || t == 16) {
         stage.prop("spout", rx, ry + (t == 6 ? 0.2 : 0.8), rz, t * 9, 1).passing(70);
         stage.sound(SoundEvents.PHANTOM_FLAP, rx, ry + 2, rz, 5.0F, 0.9F);
      }
      if (t == 20) {
         c.relics = stage.prop("relics", rx, ry, rz, 25, 0);
      }
      if (t == 26 && c.cordon != null) {
         c.cordon.state(1);
         c.cordon.passing(80);
      }
      if (t == 40) {
         // the wind stops
         c.hall.state(1);
         c.papers.state(1);
      }
      if (t == 60) {
         stage.sound(SoundEvents.WOOL_FALL, rx, ry, rz, 1.4F, 0.6F);
      }
      if (t == 90) {
         stage.sound(SoundEvents.PARROT_HURT, 2, 22, -20, 8.0F, 0.45F);
      }
      if (t == 100) {
         stage.mood(LEAVING);
         stage.prop("stream", 0, 0, 0, 0, 1).passing(270);
      }
      if (t >= 104 && t < 208 && (t - 104) % 13 == 0) {
         // part after part, from the west side on
         int g = (t - 104) / 13;
         stage.prop("spout", -20 + g * 7, 26 + g % 3 * 4, -27 + g % 2 * 6, 0, 2).passing(90);
      }
      if (t >= 100 && t < 220 && t % 7 == 0) {
         float k = (t - 100) / 120.0F;
         stage.sound(t % 2 == 0 ? SoundEvents.ENDER_DRAGON_FLAP : SoundEvents.PHANTOM_FLAP, -10 - 60 * k, 20, -10, 7.0F * (1 - k) + 0.6F, 0.7F + 0.3F * k);
      }
      if (t == 222) {
         stage.mood(EMPTY);
         stage.prop("last", 0, GateD5Place.BENCH, GateD5Place.BENCHZ + 1.2, 0, c.witness ? 1 : 0);
         if (c.witness) {
            c.hoard.discard();
         }
         stage.sound(SoundEvents.PHANTOM_FLAP, 0, 5, -14, 1.6F, 1.4F);
      }
      if (t == 270) {
         FloorProp last = this.last(stage);
         if (last != null) {
            last.state(c.witness ? 3 : 2);
            last.passing(110);
         }
         stage.sound(SoundEvents.PHANTOM_FLAP, 0, 5, -14, 2.0F, 1.3F);
      }
      if (t == 288) {
         // a lark, far up
         for (int i = 0; i < 4; i++) {
            int n = i;
            stage.after(1 + i * 3, () -> stage.sound(SoundEvents.PARROT_AMBIENT, 12, 30, 10, 3.0F, 1.7F + 0.1F * n));
         }
      }
      if (t == 279) {
         stage.sound(SoundEvents.PHANTOM_FLAP, 0, 7, -10, 1.6F, 1.35F);
      }
   }

   private FloorProp last(GateStage stage) {
      List<FloorProp> all = stage.level.getEntitiesOfClass(FloorProp.class, new AABB(stage.middle).inflate(30), p -> p.shape().endsWith("/last"));
      return all.isEmpty() ? null : all.get(0);
   }

   @Override
   protected void ended(GateStage stage) {
      COURTS.remove(stage);
   }

   // ---------------------------------------------------------------- its stone in the world

   @Override
   public List<Block> stone() {
      return GateD5Place.stone();
   }

   @Override
   public ParticleOptions leak() {
      return ParticleTypes.WHITE_ASH;
   }

   /** Fence posts at its foot, of all heights; a bell on the tallest; a dead bush, a skirt of drystone, brass in the crown. */
   @Override
   protected void dress(ServerLevel level, BlockPos foot, double ring) {
      int high = (int)Math.ceil(ring * 2.0), out = (int)Math.ceil(ring) + 1;
      for (int side = -1; side <= 1; side += 2) {
         for (int k = 0; k < 3; k++) {
            BlockPos at = foot.offset(k % 2 == 0 ? -2 : 2, 0, side * (out - k));
            set(level, at, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
            for (int y = 1; y <= 3 - k; y++) {
               set(level, at.above(y), Blocks.SPRUCE_FENCE.defaultBlockState());
            }
         }
         set(level, foot.offset(-1, 0, side * (out + 1)), Blocks.COBBLESTONE_SLAB.defaultBlockState());
         set(level, foot.offset(0, high + 1, side), Blocks.SPRUCE_FENCE.defaultBlockState());
      }
      set(level, foot.offset(3, 0, out), Blocks.ANDESITE.defaultBlockState());
      set(level, foot.offset(3, 1, out), Blocks.BELL.defaultBlockState());
      set(level, foot.offset(0, high + 2, 0), Blocks.GOLD_BLOCK.defaultBlockState());
   }

   private static void set(ServerLevel level, BlockPos at, BlockState state) {
      if (level.getBlockState(at).canBeReplaced()) {
         level.setBlock(at, state, 2);
      }
   }

   /** Wind comes out of it, always to the east, and now and then somebody in there says something. */
   @Override
   protected void drift(ServerLevel level, Vec3 at, double ring, long now) {
      long beat = Math.floorMod(now, 420L);
      if (beat < 5) {
         level.playSound(null, at.x, at.y, at.z, SoundEvents.PARROT_HURT, SoundSource.HOSTILE, 1.2F, 0.45F);
      }
      if (beat > 24 && beat < 40) {
         level.sendParticles(ParticleTypes.SQUID_INK, at.x, at.y, at.z, 1, 0.2, ring * 0.3, ring * 0.3, 0.02);
      }
      level.sendParticles(ParticleTypes.WHITE_ASH, at.x + 1, at.y, at.z, 2, 0.8, ring * 0.4, ring * 0.4, 0.0);
   }
}
