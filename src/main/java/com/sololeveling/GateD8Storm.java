package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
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
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** One fight in the harbour: whom the lightning takes, when the cloud swells, whose turn it is. Lightning takes the highest. */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class GateD8Storm {
   /** Warnings are magenta: nothing else here is. */
   static final int MAGENTA = 0xFF3CA0, SKY = 0x9CD4F0, WHITE = 0xFFFFFF;
   /** Ticks from the first crackle to the strike; the last of them the ring stands still; how wide it is. */
   public static final int FEELS = 44, HELD = 14;
   static final double WIDE = 2.2, EARTHS = 5.0;
   /** The swell: warning, high, gone. */
   public static final int CREEPS = 40, STANDS = 30, SINKS = 24;
   private static final Map<GateStage, GateD8Storm> ALL = new StageMap<>();

   final GateStage stage;
   final GateD8Place place;
   FloorProp cones, storm, ropes;
   final List<FloorProp> boats = new ArrayList<>();
   private int called, lastBlow = -100, next, feels = -1, swell = -1, open = -1, turn;
   private ServerPlayer highest;
   private int[] mast;
   private double x, y, z;
   private boolean dark, toldStrike, toldMast;
   private final Set<ServerPlayer> hit = new HashSet<>();

   GateD8Storm(GateStage stage) {
      this.stage = stage;
      this.place = GateD8Place.of(stage.arrangement);
      ALL.put(stage, this);
   }

   static GateD8Storm of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   boolean dark() {
      return this.dark;
   }

   // ---------------------------------------------------------------- manners and waking

   /** Two blows a second at most, one more for each hunter more. */
   boolean turn() {
      if (this.stage.age - this.lastBlow < 22 / (1 + this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake. */
   void call(int group, double x, double z, double r) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         if (!this.stage.near(x, z, r) && all.stream().allMatch(FloorMob::asleep)) {
            return;
         }
         this.called |= bit;
         this.stage.sound(SoundEvents.BELL_BLOCK, x, 3, z, 3.0F, 0.7F);
      }
      int room = Math.max(this.stage.most() - this.stage.awake(), this.stage.awake() == 0 ? 1 : 0);
      for (FloorMob one : all) {
         if (room > 0 && one.isAlive() && one.asleep()) {
            one.rouse();
            room--;
         }
      }
   }

   /** The next free place about a middle for a body this wide. */
   double[] spot(double cx, double cz, double r, int wide, int high, int[] k) {
      for (int tries = 0; tries < 200; tries++, k[0]++) {
         double a = k[0] * 2.39996, d = 1.5 + (k[0] * 1.7) % (r - 1.5), px = cx + Math.cos(a) * d, pz = cz + Math.sin(a) * d;
         if (this.place.stand(px, pz) == 0 && GateD8Place.clear(this.stage, px, pz, wide, high)) {
            k[0]++;
            return new double[] {px, 0, pz};
         }
      }
      return new double[] {cx, 0, cz};
   }

   // ---------------------------------------------------------------- lightning

   /** What it will take: the highest hunter who is not down on a low step; else the mast nearest to the Lord. */
   private void aim() {
      this.highest = this.stage.hunters().stream().filter(p -> this.stage.y(p.getY()) > GateD8Place.UNDER && this.stage.y(p.getY()) < 30).max(Comparator.comparingDouble(ServerPlayer::getY)).orElse(null);
      if (this.highest != null) {
         this.mast = null;
         this.x = this.stage.x(this.highest.getX());
         this.z = this.stage.z(this.highest.getZ());
         double at = this.place.stand(this.x, this.z), up = this.stage.y(this.highest.getY());
         this.y = at < -50 || up > at + 1.6 ? up : at;
         return;
      }
      Mob lord = this.stage.lord();
      double lx = lord == null ? 0 : this.stage.x(lord.getX()), lz = lord == null ? GateD8Place.MID : this.stage.z(lord.getZ());
      int[] best = this.place.masts[0];
      for (int[] m : this.place.masts) {
         if (Math.hypot(m[0] - lx, m[1] - lz) < Math.hypot(best[0] - lx, best[1] - lz)) {
            best = m;
         }
      }
      this.mast = best;
      this.x = best[0];
      this.y = GateD8Place.MAST + 1;
      this.z = best[1];
   }

   private void lightning() {
      if (this.feels < 0) {
         return;
      }
      int left = --this.feels;
      ServerLevel level = this.stage.level;
      if (left >= HELD) {
         this.aim();
      }
      Vec3 at = this.stage.world(this.x, this.y, this.z);
      if (left == HELD) {
         // held: from here on it falls where it falls
         this.stage.prop("bolt", this.x, this.y, this.z, level.random.nextInt(360), this.mast == null ? 0 : 1).passing(HELD + 16);
         this.stage.sound(SoundEvents.TRIDENT_RETURN, this.x, this.y + 1, this.z, 3.0F, 0.5F);
      }
      if (left > 0) {
         if (left % 3 == 0) {
            if (this.mast == null) {
               DeepBoss.circle(level, at.x, at.y + 0.15, at.z, WIDE, MAGENTA, left < HELD ? 34 : 20);
            }
            for (int i = 0; i < 3; i++) {
               level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 2.3 + i * 0.7, at.z, 2, 0.25, 0.3, 0.25, 0.1);
            }
         }
         if (left % 9 == 0) {
            this.stage.sound(SoundEvents.AMETHYST_BLOCK_HIT, this.x, this.y + 2, this.z, 2.0F, 2.0F - left * 0.02F);
         }
         return;
      }
      this.feels = -1;
      this.strike(at);
   }

   private void strike(Vec3 at) {
      ServerLevel level = this.stage.level;
      this.stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, this.x, this.y + 2, this.z, 5.0F, 1.1F);
      this.stage.sound(SoundEvents.LIGHTNING_BOLT_IMPACT, this.x, this.y + 1, this.z, 3.0F, 1.2F);
      level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.4, at.z, 50, 0.7, 0.4, 0.7, 0.6);
      if (this.mast == null) {
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (Math.hypot(hunter.getX() - at.x, hunter.getZ() - at.z) < WIDE + 0.2 && Math.abs(hunter.getY() - at.y) < 3.5) {
               this.stage.hurt(hunter, 0.18F);
               Fight.throwBack(hunter, at.x, at.z, 2, 0.25);
            }
         }
         // it asks nobody's name
         for (int group = 1; group <= 4; group++) {
            for (FloorMob one : this.stage.group(group)) {
               if (one.isAlive() && one.distanceToSqr(at.x, one.getY(), at.z) < WIDE * WIDE) {
                  this.stage.hurt(one, 0.4F);
               }
            }
         }
         if (!this.toldStrike) {
            this.toldStrike = true;
            this.stage.say("strike");
         }
         return;
      }
      Mob lord = this.stage.lord();
      if (lord != null && lord.isAlive() && Math.hypot(lord.getX() - at.x, lord.getZ() - at.z) < EARTHS) {
         this.earth(lord, at);
      }
   }

   /** The mast has it, and he stood by the mast. */
   private void earth(Mob lord, Vec3 mast) {
      this.open = this.stage.age + 100;
      ServerLevel level = this.stage.level;
      for (int i = 0; i <= 14; i++) {
         Vec3 p = mast.lerp(lord.position().add(0, lord.getBbHeight() * 0.6, 0), i / 14.0);
         level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 4, 0.1, 0.1, 0.1, 0.05);
      }
      Fx.ring(level, lord.getX(), lord.getY() + 0.3, lord.getZ(), WHITE);
      this.stage.sound(SoundEvents.TRIDENT_THUNDER.value(), this.stage.x(lord.getX()), this.stage.y(lord.getY()) + 1, this.stage.z(lord.getZ()), 3.0F, 1.3F);
      if (lord instanceof GateD8Warning ours) {
         ours.earthed();
      } else {
         ServerPlayer by = lord.level().getNearestPlayer(lord, 60) instanceof ServerPlayer p ? p : null;
         lord.invulnerableTime = 0;
         lord.hurt(by != null ? level.damageSources().indirectMagic(by, by) : level.damageSources().magic(), lord.getMaxHealth() * 0.03F);
         lord.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 4));
         if (by != null && lord.isAlive()) {
            Combat.addPosture(lord, Combat.maxPosture(lord) * 0.5F, by);
         }
      }
      if (!this.toldMast) {
         this.toldMast = true;
         this.stage.say("mast");
      }
   }

   @SubscribeEvent
   public static void onBlow(LivingIncomingDamageEvent event) {
      if (ALL.isEmpty() || !(event.getEntity() instanceof Mob mob) || mob.level().isClientSide || !(event.getSource().getEntity() instanceof ServerPlayer)) {
         return;
      }
      for (GateD8Storm storm : ALL.values()) {
         if (storm.stage.lord() == mob && storm.stage.age < storm.open) {
            event.setAmount(event.getAmount() * 1.25F);
         }
      }
   }

   // ---------------------------------------------------------------- the swell

   private void swelling() {
      if (this.swell < 0) {
         return;
      }
      int t = this.swell++;
      ServerLevel level = this.stage.level;
      Vec3 mid = this.stage.world(0, -1.8, GateD8Place.MID);
      if (t == 0) {
         this.hit.clear();
         this.stage.prop("swell", 0, 0, GateD8Place.MID, 0, 0).passing(CREEPS + STANDS + SINKS + 4);
         this.stage.sound(SoundEvents.BREEZE_INHALE, 0, -2, GateD8Place.MID, 6.0F, 0.5F);
      }
      if (t < CREEPS && t % 4 == 0) {
         for (int i = 0; i < 40; i++) {
            double a = Math.PI * i / 20 + t * 0.02;
            for (double r : new double[] {GateD8Place.STEP + 0.3, GateD8Place.EDGE - 0.8}) {
               level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(MAGENTA).toVector3f(), 1.6F), mid.x + Math.cos(a) * r, mid.y, mid.z + Math.sin(a) * r, 1, 0, 0, 0, 0);
            }
         }
      }
      if (t == CREEPS) {
         this.stage.sound(SoundEvents.BREEZE_WIND_CHARGE_BURST.value(), 0, -1, GateD8Place.MID, 6.0F, 0.5F);
      }
      if (t >= CREEPS && t < CREEPS + STANDS) {
         for (ServerPlayer hunter : this.stage.hunters()) {
            double px = this.stage.x(hunter.getX()), pz = this.stage.z(hunter.getZ()), d = GateD8Place.far(px, pz);
            if (d > GateD8Place.STEP - 1.2 && d < GateD8Place.EDGE + 3 && this.stage.y(hunter.getY()) < GateD8Place.UNDER && this.hit.add(hunter)) {
               this.stage.hurt(hunter, 0.12F);
               // up onto the deck with them
               hunter.setDeltaMovement(-px / d * 0.55, 0.72, (GateD8Place.MID - pz) / d * 0.55);
               hunter.hurtMarked = true;
               hunter.fallDistance = 0;
            }
         }
      }
      if (t > CREEPS + STANDS + SINKS) {
         this.swell = -1;
      }
   }

   // ---------------------------------------------------------------- the weather goes on round its Lord

   private void weather() {
      Mob lord = this.stage.lord();
      if (lord == null || !lord.isAlive()) {
         return;
      }
      int now = this.stage.age;
      if (!this.dark && lord.getHealth() <= lord.getMaxHealth() * 0.5F) {
         this.darken(lord);
      }
      if (this.next == 0) {
         this.next = now + 110;
      }
      if (now < this.next || this.feels >= 0 || this.swell >= 0) {
         return;
      }
      List<ServerPlayer> all = this.stage.hunters();
      if (all.stream().noneMatch(p -> p.distanceToSqr(lord) < 40 * 40)) {
         this.next = now + 40;
         return;
      }
      boolean deck = all.stream().anyMatch(p -> GateD8Place.far(this.stage.x(p.getX()), this.stage.z(p.getZ())) < GateD8Place.EDGE + 1);
      if (this.dark && deck && this.turn++ % 2 == 0) {
         this.swell = 0;
         this.next = now + CREEPS + STANDS + 50;
      } else {
         this.feels = FEELS;
         this.next = now + (this.dark ? 130 : 180);
      }
   }

   /** Half of him is gone, and he goes black. */
   private void darken(Mob lord) {
      this.dark = true;
      this.next = this.stage.age + 60;
      this.stage.mood(GateD8.BLACK);
      if (this.storm != null) {
         this.storm.state(1);
      }
      this.stage.say("dark");
      this.stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0, 20, -60, 10.0F, 0.6F);
      Fx.ring(this.stage.level, lord.getX(), lord.getY() + 0.4, lord.getZ(), SKY);
      this.stage.level.sendParticles(ParticleTypes.LARGE_SMOKE, lord.getX(), lord.getY() + lord.getBbHeight() * 0.6, lord.getZ(), 60, 1.0, 1.0, 1.0, 0.03);
      if (lord instanceof GateD8Warning ours) {
         ours.blackens();
      }
      for (ServerPlayer hunter : this.stage.hunters()) {
         if (hunter.distanceToSqr(lord) < 30) {
            Fight.throwBack(hunter, lord.getX(), lord.getZ(), 4, 0.3);
         }
      }
   }

   /** All that was still to come is called off. */
   void still() {
      this.feels = this.swell = -1;
   }

   // ---------------------------------------------------------------- light on the ground

   static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0, 0, 0, 0);
   }

   /** Two coloured edges and a white line between; {@code opens} makes it a cone. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half, double opens) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.4; t <= length; t += 0.8) {
         double w = half + opens * t;
         for (int side = -1; side <= 1; side++) {
            dust(level, from.x + dx * t - dz * w * side, from.y + 0.15, from.z + dz * t + dx * w * side, side == 0 ? WHITE : MAGENTA, side == 0 ? 0.8F : 1.5F);
         }
      }
   }

   /** Whether there is ground to stand on there, at most a step up or two down, and room. */
   static boolean ground(ServerLevel level, Vec3 at) {
      for (int k = 1; k >= -2; k--) {
         BlockPos p = BlockPos.containing(at.x, at.y + 0.1 + k, at.z);
         if (!level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty()) {
            return level.getBlockState(p).getCollisionShape(level, p).isEmpty() || level.getBlockState(p).getCollisionShape(level, p).max(net.minecraft.core.Direction.Axis.Y) < 0.6;
         }
      }
      return false;
   }

   void tick() {
      if (this.stage.won) {
         return;
      }
      this.lightning();
      this.swelling();
      this.weather();
      Mob lord = this.stage.lord();
      if (lord != null && this.stage.age < this.open && this.stage.age % 3 == 0) {
         this.stage.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, lord.getX(), lord.getY() + lord.getBbHeight() * 0.6, lord.getZ(), 6, lord.getBbWidth() * 0.5, lord.getBbHeight() * 0.35, lord.getBbWidth() * 0.5, 0.15);
      }
   }
}
