package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** One evening service in the Mushroom Parish: the wind, what is on it, the ripe caps, and the lamps that go out at the end. */
final class GateD3Service {
   /** Warnings are pink, as the threads in the ground are: green is harm already in the air, gold helps the hunters. */
   static final int PINK = 0xFF62B4, WHITE = 0xFFFFFF, GOLD = 0xFFC030, GREEN = 0xC4D860;
   /** Bits of the hall's state: which way the wind goes (eighths of a turn from south to east), which way it went, whether the caps close. */
   static final int BEFORE = 3, CLOSING = 64;
   /** Ticks after the bell until the wind has turned. */
   static final int TURNS = 40;
   private static final Map<GateStage, GateD3Service> ALL = new StageMap<>();

   final GateStage stage;
   FloorProp hall, bell, doors, sleeper;
   final List<Ripe> ripe = new ArrayList<>();
   private final List<Cloud> clouds = new ArrayList<>();
   private final List<Bank> banks = new ArrayList<>();
   private final List<BlockState> dark = List.of(Blocks.MUSHROOM_STEM.defaultBlockState(), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState());
   private int wind, before, turned = -1000, turnNext, lastBlow = -100, gustNext, called = -1000;
   int phase = 1;

   static final class Ripe {
      double x, z;
      FloorProp prop;
      int at = -1;
   }

   private static final class Cloud {
      double x, z, dx, dz;
      int t;
   }

   /** Spores coming over the yard in a front, along the wind. */
   private static final class Bank {
      double x, z, dx, dz, long_;
      int t;
      final Set<ServerPlayer> met = new HashSet<>();
   }

   GateD3Service(GateStage stage) {
      this.stage = stage;
      this.wind = this.before = stage.level.random.nextInt(8);
      this.turnNext = 460;
      ALL.put(stage, this);
   }

   static GateD3Service of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- the wind

   private int now() {
      return this.stage.age - this.turned < TURNS ? this.before : this.wind;
   }

   /** Where the wind goes to. */
   double wx() {
      return Math.sin(this.now() * Math.PI / 4);
   }

   double wz() {
      return Math.cos(this.now() * Math.PI / 4);
   }

   int state() {
      return this.wind | this.before << BEFORE;
   }

   /** The bell is rung, and two breaths later the wind has gone round. */
   void turnWind() {
      this.before = this.wind;
      int by = 2 + this.stage.level.random.nextInt(2);
      this.wind = Math.floorMod(this.wind + (this.stage.level.random.nextBoolean() ? by : -by), 8);
      this.turned = this.stage.age;
      this.turnNext = this.stage.age + (this.phase > 1 ? 300 : 440);
      this.hall.state(this.state());
      this.ring();
   }

   void ring() {
      this.bell.state(this.bell.state() + 1);
      this.stage.sound(SoundEvents.BELL_BLOCK, GateD3Place.TOWER_X, 14, GateD3Place.TOWER_Z, 6.0F, 0.6F);
      this.stage.sound(SoundEvents.BELL_RESONATE, GateD3Place.TOWER_X, 14, GateD3Place.TOWER_Z, 4.0F, 0.8F);
   }

   // ---------------------------------------------------------------- manners and waking

   /** One blow is begun at a time, with a breath between. */
   boolean turn() {
      if (this.stage.age - this.lastBlow < Math.max(6, 22 - 4 * this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   /** Once one of the parish is up, its neighbours follow, nearest first and never more than may be awake. */
   private void neighbours() {
      List<FloorMob> all = this.stage.group(1);
      if (all.stream().allMatch(FloorMob::asleep)) {
         if (this.called < 0) {
            return;
         }
      } else if (this.called < 0) {
         this.called = this.stage.age;
      }
      int room = this.stage.most() - this.stage.awake();
      if (room <= 0) {
         return;
      }
      boolean none = this.stage.awake() == 0;
      FloorMob next = null;
      double best = none ? 1.0E6 : 15.0;
      for (FloorMob one : all) {
         if (one.isAlive() && one.asleep()) {
            for (ServerPlayer hunter : this.stage.hunters()) {
               double d = one.distanceTo(hunter);
               if (d < best) {
                  best = d;
                  next = one;
               }
            }
         }
      }
      if (next != null) {
         next.rouse();
      }
   }

   // ---------------------------------------------------------------- spores

   /** How wide a cloud is, how long it hangs, how fast it goes with the wind. */
   static final double CLOUD = 1.9;
   static final int HANGS = 150;

   void cloud(double x, double z) {
      if (this.clouds.size() >= 8 + 2 * this.stage.party) {
         return;
      }
      Cloud c = new Cloud();
      c.x = x;
      c.z = z;
      c.dx = this.wx();
      c.dz = this.wz();
      this.clouds.add(c);
      this.stage.prop("cloud", x, GateD3Place.feet(x, z) + 1.1, z, yaw(c.dx, c.dz), 0).passing(HANGS + 12);
   }

   private void clouds() {
      for (Iterator<Cloud> it = this.clouds.iterator(); it.hasNext();) {
         Cloud c = it.next();
         c.t++;
         if (c.t > HANGS || this.stage.won) {
            it.remove();
            continue;
         }
         if (c.t < 12 || c.t % 10 != 0) {
            continue;
         }
         double far = GateD3.drift(c.t), x = c.x + c.dx * far, z = c.z + c.dz * far;
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (Math.hypot(this.stage.x(hunter.getX()) - x, this.stage.z(hunter.getZ()) - z) < CLOUD && Math.abs(this.stage.y(hunter.getY()) - GateD3Place.feet(x, z)) < 3) {
               this.breathe(hunter, 0.022F);
            }
         }
      }
   }

   private void breathe(ServerPlayer hunter, float share) {
      this.stage.hurt(hunter, share);
      hunter.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0, false, false));
      hunter.serverLevel().sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, hunter.getX(), hunter.getEyeY(), hunter.getZ(), 6, 0.3, 0.2, 0.3, 0);
   }

   /** A front of spores along the wind, from here; it is shown for {@link GateD3#WARNS} ticks before it goes. */
   void bank(double x, double z, double far) {
      Bank b = new Bank();
      b.x = x;
      b.z = z;
      b.dx = this.wx();
      b.dz = this.wz();
      b.long_ = far;
      this.banks.add(b);
      this.stage.prop("bank", x, GateD3Place.feet(x, z) + 1.2, z, yaw(b.dx, b.dz), (int)far).passing(GateD3.WARNS + (int)(far / GateD3.GOES) + 24);
      this.stage.sound(SoundEvents.PUFFER_FISH_BLOW_UP, x, 0, z, 3.0F, 0.5F);
   }

   private void banks() {
      for (Iterator<Bank> it = this.banks.iterator(); it.hasNext();) {
         Bank b = it.next();
         int t = b.t++;
         if (t < GateD3.WARNS) {
            if (t % 6 == 0) {
               lane(this.stage.level, this.stage.world(b.x, GateD3Place.V, b.z), yaw(b.dx, b.dz), b.long_, GateD3.HALF, PINK);
            }
            continue;
         }
         if (t == GateD3.WARNS) {
            this.stage.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), b.x, 0, b.z, 3.0F, 0.6F);
         }
         double front = (t - GateD3.WARNS) * GateD3.GOES;
         if (front > b.long_ + 2 || this.stage.won) {
            it.remove();
            continue;
         }
         for (ServerPlayer hunter : this.stage.hunters()) {
            double px = this.stage.x(hunter.getX()) - b.x, pz = this.stage.z(hunter.getZ()) - b.z, along = px * b.dx + pz * b.dz, across = Math.abs(px * b.dz - pz * b.dx);
            if (across < GateD3.HALF && along > front - 3 && along < Math.min(front + 0.6, b.long_) && along > 0 && this.stage.y(hunter.getY()) < GateD3Place.V + 3 && b.met.add(hunter)) {
               this.breathe(hunter, 0.17F);
               Fight.throwBack(hunter, hunter.getX() - b.dx, hunter.getZ() - b.dz, 5, 0.3);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the ripe caps

   /** What one of them throws, along the wind: so far, and so wide to each side; ticks from the blow till it goes, and till it is ripe again. */
   static final double JET = 10.5, JET_HALF = 1.9;
   static final int GOES_OFF = 7, RIPENS = 400;

   void ripe(double x, double z) {
      Ripe r = new Ripe();
      r.x = x;
      r.z = z;
      r.prop = this.stage.prop("ripe", x, GateD3Place.feet(x, z), z, (float)(x * 40 + z * 17), 0, 1.7F, 1.8F, (prop, hunter) -> this.strike(r, hunter));
      this.ripe.add(r);
   }

   private void strike(Ripe r, ServerPlayer hunter) {
      if (r.at >= 0 || this.stage.won) {
         return;
      }
      r.at = 0;
      r.prop.state(1);
      double dx = this.wx(), dz = this.wz(), y = GateD3Place.feet(r.x, r.z);
      this.stage.sound(SoundEvents.PUFFER_FISH_BLOW_UP, r.x, y, r.z, 1.6F, 1.1F);
      lane(this.stage.level, this.stage.world(r.x, y, r.z), yaw(dx, dz), JET, JET_HALF, GOLD);
      this.stage.after(GOES_OFF, () -> {
         this.stage.prop("jet", r.x, y + 1.0, r.z, yaw(dx, dz), 0).passing(44);
         this.stage.sound(SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, r.x, y, r.z, 2.0F, 0.7F);
         Vec3 at = this.stage.world(r.x, y, r.z);
         for (Mob mob : this.stage.level.getEntitiesOfClass(Mob.class, new AABB(at.x - 14, at.y - 3, at.z - 14, at.x + 14, at.y + 5, at.z + 14), Mob::isAlive)) {
            double px = mob.getX() - at.x, pz = mob.getZ() - at.z, along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx), more = mob.getBbWidth() * 0.5;
            if (along > -0.5 - more && along < JET + more && across < JET_HALF + more) {
               this.sneeze(mob, hunter);
            }
         }
         // it takes the green out of the air as it goes
         this.clouds.removeIf(c -> {
            double far = GateD3.drift(c.t), px = c.x + c.dx * far - r.x, pz = c.z + c.dz * far - r.z, along = px * dx + pz * dz;
            return along > -1 && along < JET + 1 && Math.abs(px * dz - pz * dx) < JET_HALF + 1;
         });
      });
   }

   private void sneeze(Mob mob, ServerPlayer by) {
      if (mob == this.stage.lord()) {
         if (mob instanceof GateD3Warden he) {
            he.caught(0.04F);
         } else {
            mob.invulnerableTime = 0;
            mob.hurt(this.stage.level.damageSources().indirectMagic(by, by), mob.getMaxHealth() * 0.04F);
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2));
            Combat.addPosture(mob, Combat.maxPosture(mob) * 0.5F, by);
         }
      } else if (mob instanceof GateD3Folk.One one) {
         this.stage.hurt(one, 0.4F);
         if (one.isAlive()) {
            one.sneezes();
         }
      }
      Fx.shards(this.stage.level, mob.getX(), mob.getY() + mob.getBbHeight() * 0.7, mob.getZ(), 26, 0.6, 0.3, GOLD);
      this.stage.sound(SoundEvents.PANDA_SNEEZE, this.stage.x(mob.getX()), this.stage.y(mob.getY()), this.stage.z(mob.getZ()), 2.0F, mob.getBbHeight() > 2.6F ? 0.5F : 1.2F);
   }

   private void ripen(Ripe r) {
      if (r.at < 0) {
         return;
      }
      r.at++;
      if (r.at == 60) {
         r.prop.state(2);
      }
      if (r.at >= RIPENS && !this.stage.won) {
         r.at = -1;
         r.prop.state(0);
         this.stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, r.x, 0, r.z, 1.4F, 1.4F);
      }
   }

   // ---------------------------------------------------------------- the Lord's part of it

   /** The wind itself is on his side: from half his health on it brings a bank over the yard every so often. */
   private void lord() {
      Mob lord = this.stage.lord();
      if (lord == null || !lord.isAlive()) {
         return;
      }
      if (this.phase == 1 && lord.getHealth() < lord.getMaxHealth() * 0.5F && !(lord instanceof GateD3Warden he && !he.halfway())) {
         GateD3.half(this.stage);
      }
      int now = this.stage.age;
      if (this.gustNext == 0) {
         this.gustNext = now + 160;
      }
      if (now < this.gustNext || this.stage.hunters().isEmpty() || now - this.turned < TURNS) {
         return;
      }
      ServerPlayer hunter = this.stage.hunters().get(this.stage.level.random.nextInt(this.stage.hunters().size()));
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
      if (Math.hypot(x, z - GateD3Place.YARD) > GateD3Place.ROUND) {
         this.gustNext = now + 40;
         return;
      }
      if (this.phase > 1) {
         // from the yard's upwind side, through where a hunter stands
         double dx = this.wx(), dz = this.wz(), back = (x * dx + (z - GateD3Place.YARD) * dz) + GateD3Place.ROUND - 1;
         this.bank(x - dx * back, z - dz * back, 2 * GateD3Place.ROUND - 3);
         this.gustNext = now + 250;
      } else if (!(lord instanceof GateD3Warden)) {
         // the pack's own Lord sheds spores like all here
         this.cloud(this.stage.x(lord.getX()) + this.wx() * 1.6, this.stage.z(lord.getZ()) + this.wz() * 1.6);
         this.gustNext = now + 110;
      } else {
         this.gustNext = now + 40;
      }
   }

   /** From half on two of the choir stand by him; they pay nothing. */
   void choir() {
      for (int e = -1; e <= 1; e += 2) {
         if (this.stage.group(4).size() < 2 * this.stage.party && this.stage.awake() < this.stage.most()) {
            GateD3Folk.Chorister one = this.stage.add(4, GateD3.CHORISTER.get(), 5.5 * e, GateD3Place.V, -23, 0);
            if (one != null) {
               GateStage.worthless(one);
               one.rouse();
            }
         }
      }
   }

   // ---------------------------------------------------------------- the lamps

   private List<int[]> out;
   private int gone;

   /** Puts the lamps out in turn: the small caps, the cottages, the great cap, the church. {@code k} from 0 to 1. */
   void dusk(double k) {
      if (this.out == null) {
         this.out = new ArrayList<>();
         for (int i = GateD3Place.CAPS.size() - 1; i > 0; i--) {
            for (int[] at : GateD3Place.glows(GateD3Place.CAPS.get(i))) {
               this.out.add(new int[] {at[0], at[1], at[2], 0});
            }
            if (i <= GateD3Place.COTTAGES[this.stage.arrangement].length) {
               for (int[] at : GateD3Place.lamps(GateD3Place.COTTAGES[this.stage.arrangement][i - 1])) {
                  this.out.add(new int[] {at[0], at[1], at[2], 1});
               }
            }
         }
         for (int[] at : GateD3Place.glows(GateD3Place.CAPS.get(0))) {
            this.out.add(new int[] {at[0], at[1], at[2], 0});
         }
         for (int[] at : GateD3Place.churchLamps()) {
            this.out.add(new int[] {at[0], at[1], at[2], 1});
         }
      }
      int to = Math.min(this.out.size(), (int)Math.ceil(this.out.size() * k));
      for (; this.gone < to; this.gone++) {
         int[] at = this.out.get(this.gone);
         BlockPos pos = this.stage.middle.offset(at[0], at[1], at[2]);
         BlockState is = this.stage.level.getBlockState(pos);
         if (is.is(Blocks.SHROOMLIGHT) || is.is(Blocks.OCHRE_FROGLIGHT)) {
            this.stage.level.setBlock(pos, this.dark.get(at[3]), 2);
         }
      }
   }

   // ---------------------------------------------------------------- light on the ground

   static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0, 0, 0, 0);
   }

   /** Two coloured edges and a white line between: something will come along here. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half, int colour) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.4; t <= length; t += 0.8) {
         for (int side = -1; side <= 1; side++) {
            dust(level, from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side, side == 0 ? WHITE : colour, side == 0 ? 0.8F : 1.5F);
         }
      }
   }

   void tick() {
      this.clouds();
      this.banks();
      this.ripe.forEach(this::ripen);
      if (this.stage.won) {
         return;
      }
      if (this.stage.age >= this.turnNext) {
         this.turnWind();
      }
      if (this.stage.age % 10 == 0) {
         this.neighbours();
      }
      this.lord();
   }
}
