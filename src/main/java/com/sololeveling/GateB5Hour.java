package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/** One night under the Foundling Moon: who is heavy, what falls, where light comes down, when the dust shines, and whose turn it is. */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class GateB5Hour {
   /** Warnings are coral: nothing else here is warm but a few windows. */
   static final int CORAL = 0xFF6A3C, SILVER = 0xC8DCFF, WHITE = 0xFFFFFF;
   private static final Map<GateStage, GateB5Hour> ALL = new StageMap<>();

   final GateStage stage;
   final GateB5Place place;
   FloorProp ropes, foundling, little, adrift;
   private final List<Stone> stones = new ArrayList<>();
   private final List<Shaft> shafts = new ArrayList<>();
   private final Map<UUID, Integer> heavy = new HashMap<>();
   private int called, lastBlow = -100, turn, next, fullAt = -1, fullAgain, tideAt = -1, dazed = -1, phases = 1;
   private boolean told;

   /** A piece of the moon: falling, lying there, or struck and flying. */
   private static final class Stone {
      double x, y, z, dx, dy, dz, gone;
      int at;
      boolean flies;
      FloorProp prop;
      ServerPlayer by;
      final List<Mob> hit = new ArrayList<>();
   }

   private static final class Shaft {
      double x, y, z;
      int at;
      final List<ServerPlayer> hit = new ArrayList<>();
   }

   GateB5Hour(GateStage stage) {
      this.stage = stage;
      this.place = GateB5Place.of(stage.arrangement);
      ALL.put(stage, this);
   }

   static GateB5Hour of(FloorStage stage) {
      return stage instanceof GateStage gate ? ALL.get(gate) : null;
   }

   static void forget(GateStage stage) {
      ALL.remove(stage);
   }

   static float yaw(double dx, double dz) {
      return (float)Math.toDegrees(Math.atan2(-dx, dz));
   }

   // ---------------------------------------------------------------- manners and waking

   /** Two blows a second at most, one more for each hunter more. */
   boolean turn() {
      if (this.stage.age - this.lastBlow < 20 / (1 + this.stage.party)) {
         return false;
      }
      this.lastBlow = this.stage.age;
      return true;
   }

   /** A group is called when hunters come to it, and wakes as fast as there may be more awake. */
   void call(int group, GateB5Place.Area at, double r) {
      List<FloorMob> all = this.stage.group(group);
      if (all.isEmpty()) {
         return;
      }
      int bit = 1 << group;
      if ((this.called & bit) == 0) {
         boolean near = this.stage.everyone().stream().anyMatch(p -> Math.hypot(this.stage.x(p.getX()) - at.x(), this.stage.z(p.getZ()) - at.z()) < r && Math.abs(this.stage.y(p.getY()) - at.level()) < 5);
         if (!near && all.stream().allMatch(FloorMob::asleep)) {
            return;
         }
         this.called |= bit;
         this.stage.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), at.x(), at.level() + 2, at.z(), 2.0F, 0.7F);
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
   double[] spot(double cx, double cz, int level, double r, int wide, int high, int[] k) {
      for (int tries = 0; tries < 200; tries++, k[0]++) {
         double a = k[0] * 2.39996, d = 1.5 + (k[0] * 1.7) % (r - 1.5), x = cx + Math.cos(a) * d, z = cz + Math.sin(a) * d;
         if (GateB5Place.clear(this.stage, x, level, z, wide, high)) {
            k[0]++;
            return new double[] {x, level, z};
         }
      }
      return new double[] {cx, level, cz};
   }

   // ---------------------------------------------------------------- weight

   /** Tied down: for so many ticks no jump worth the name. */
   void heavy(ServerPlayer hunter, int ticks) {
      this.heavy.put(hunter.getUUID(), this.stage.age + ticks);
      this.stage.level.playSound(null, hunter.getX(), hunter.getY(), hunter.getZ(), SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 0.7F, 0.5F);
   }

   boolean heavy(ServerPlayer hunter) {
      Integer until = this.heavy.get(hunter.getUUID());
      return until != null && until > this.stage.age;
   }

   /** What is taken off everyone's weight now. */
   double less = GateB5Weight.DOWN;

   private void weigh() {
      for (ServerPlayer hunter : this.stage.watchers()) {
         boolean tied = !this.stage.won && this.heavy(hunter);
         GateB5Weight.set(hunter, this.less, tied);
         if (tied && this.stage.age % 5 == 0) {
            this.stage.level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(0x545A68).toVector3f(), 1.4F), hunter.getX(), hunter.getY() + 0.2, hunter.getZ(), 5, 0.3, 0.1, 0.3, 0);
         }
      }
   }

   /** In the crib: on its floor or over it, under the moon or on its back. */
   private boolean crib(ServerPlayer hunter) {
      return GateB5Place.far(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ())) < GateB5Place.CRIB + 0.5;
   }

   /** The ground's height under a hunter: the moon's back counts, if they are over it. */
   private double under(double x, double y, double z) {
      if (y > GateB5Place.MOONY && Math.hypot(x, z - GateB5Place.MID) < GateB5Place.MOON) {
         for (int k = (int)Math.floor(y); k > GateB5Place.MOONY - 4; k--) {
            if (GateB5Place.moon((int)Math.round(x), k - 1, (int)Math.round(z))) {
               return k;
            }
         }
      }
      return this.place.stand(x, z);
   }

   // ---------------------------------------------------------------- moonfall

   /** Ticks a piece falls, and how long it lies there. */
   static final int FALLS = 34, LIES = 400;
   private static final double STONE = 2.4;

   /** Drops a piece here. */
   void fall(double x, double z) {
      double y = this.place.stand(x, z);
      if (y < GateB5Place.FLOOR - 1 || GateB5Place.far(x, z) > GateB5Place.EDGE - 4) {
         return;
      }
      Stone one = new Stone();
      one.x = x;
      one.y = y;
      one.z = z;
      one.prop = this.stage.prop("stone", x, y, z, this.stage.level.random.nextInt(360), 0, 2.2F, 2.0F, (prop, hunter) -> this.struck(one, hunter));
      one.prop.passing(FALLS + LIES + 20);
      this.stones.add(one);
      this.stage.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, x, y + 14, z, 3.0F, 0.6F);
   }

   private void struck(Stone one, ServerPlayer by) {
      if (one.flies || one.at < FALLS || one.prop.isRemoved() || this.stage.won) {
         return;
      }
      Vec3 look = by.getLookAngle();
      // it lies on the ground: who looks down at it still sends it along
      double up = Math.max(look.y, -0.02), flat = Math.max(0.05, Math.hypot(look.x, look.z)), wide = Math.sqrt(Math.max(0.0, 1 - up * up));
      one.dx = look.x / flat * wide;
      one.dz = look.z / flat * wide;
      one.dy = up;
      one.y += 1.0;
      one.gone = 0;
      one.flies = true;
      one.by = by;
      one.prop.discard();
      one.prop = this.stage.prop("flung", one.x, one.y, one.z, yaw(one.dx, one.dz), 100 + (int)Math.round(Math.toDegrees(Math.asin(one.dy))));
      one.prop.passing(60);
      this.stage.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, one.x, one.y, one.z, 2.0F, 0.6F);
      this.stage.sound(SoundEvents.PLAYER_ATTACK_STRONG, one.x, one.y, one.z, 1.2F, 0.8F);
   }

   private void stones() {
      ServerLevel level = this.stage.level;
      for (Iterator<Stone> it = this.stones.iterator(); it.hasNext();) {
         Stone one = it.next();
         one.at++;
         Vec3 at = this.stage.world(one.x, one.y, one.z);
         if (one.flies) {
            if (this.flying(one)) {
               it.remove();
               this.shatter(this.stage.world(one.x, one.y, one.z));
               one.prop.discard();
            }
            continue;
         }
         if (one.at < FALLS && one.at % 3 == 0) {
            DeepBoss.circle(level, at.x, at.y + 0.15, at.z, STONE, CORAL, 22);
         } else if (one.at == FALLS) {
            this.stage.sound(SoundEvents.CALCITE_BREAK, one.x, one.y, one.z, 3.0F, 0.5F);
            this.stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, one.x, one.y, one.z, 3.0F, 0.5F);
            Fx.shards(level, at.x, at.y + 0.5, at.z, 26, 1.0, 0.35, SILVER);
            for (ServerPlayer hunter : this.stage.hunters()) {
               if (Math.hypot(hunter.getX() - at.x, hunter.getZ() - at.z) < STONE + 0.3 && Math.abs(hunter.getY() - at.y) < 3) {
                  this.stage.hurt(hunter, 0.10F);
                  Fight.throwBack(hunter, at.x, at.z, 3, 0.2);
               }
            }
            if (!this.told) {
               this.told = true;
               this.stage.say("stone");
            }
         } else if (one.at > FALLS && one.at % 14 == 0) {
            level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 1.2, at.z, 1, 0.6, 0.4, 0.6, 0.005);
         }
         if (one.at > FALLS + LIES || this.stage.won) {
            it.remove();
            this.shatter(at.add(0, 0.8, 0));
            one.prop.discard();
         }
      }
   }

   /** Blocks a tick that a struck piece flies: its art moves it by the same number. */
   public static final double FLIES = 1.15;

   /** True when it is over: in a wall, in the Lord, or at the end of its way. */
   private boolean flying(Stone one) {
      ServerLevel level = this.stage.level;
      for (int part = 0; part < 3; part++) {
         one.x += one.dx * FLIES / 3;
         one.y += one.dy * FLIES / 3;
         one.z += one.dz * FLIES / 3;
         one.gone += FLIES / 3;
         Vec3 at = this.stage.world(one.x, one.y, one.z);
         for (Mob mob : level.getEntitiesOfClass(Mob.class, new AABB(at, at).inflate(1.0), m -> m.isAlive() && !one.hit.contains(m))) {
            one.hit.add(mob);
            if (mob == this.stage.lord()) {
               this.daze(mob, one.by);
               return true;
            }
            if (mob instanceof FloorMob ours) {
               this.stage.hurt(ours, 0.33F);
               ours.setDeltaMovement(one.dx * 0.6, 0.25, one.dz * 0.6);
            }
         }
         BlockPos in = BlockPos.containing(at);
         if (!level.getBlockState(in).getCollisionShape(level, in).isEmpty() && one.gone > 1.2) {
            return true;
         }
      }
      return one.gone > 24;
   }

   private void shatter(Vec3 at) {
      Fx.shards(this.stage.level, at.x, at.y, at.z, 30, 0.6, 0.4, SILVER);
      this.stage.level.sendParticles(ParticleTypes.END_ROD, at.x, at.y, at.z, 12, 0.3, 0.3, 0.3, 0.12);
      this.stage.level.playSound(null, at.x, at.y, at.z, SoundEvents.AMETHYST_CLUSTER_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.8F);
   }

   /** Struck by the moon it keeps tied: for six seconds the Lord is slow, and open. */
   private void daze(Mob lord, ServerPlayer by) {
      this.dazed = this.stage.age + 120;
      var source = by != null ? this.stage.level.damageSources().indirectMagic(by, by) : this.stage.level.damageSources().magic();
      this.stage.sound(SoundEvents.BELL_RESONATE, this.stage.x(lord.getX()), this.stage.y(lord.getY()) + 2, this.stage.z(lord.getZ()), 3.0F, 1.2F);
      Fx.ring(this.stage.level, lord.getX(), lord.getY() + 0.4, lord.getZ(), WHITE);
      if (lord instanceof GateB5Nurse nurse) {
         nurse.dazed();
      } else {
         lord.invulnerableTime = 0;
         lord.hurt(source, lord.getMaxHealth() * 0.025F);
         lord.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3));
         if (by != null && lord.isAlive()) {
            Combat.addPosture(lord, Combat.maxPosture(lord) * 0.4F, by);
         }
      }
   }

   @SubscribeEvent
   public static void onBlow(LivingIncomingDamageEvent event) {
      if (ALL.isEmpty() || !(event.getEntity() instanceof Mob mob) || mob.level().isClientSide || !(event.getSource().getEntity() instanceof ServerPlayer)) {
         return;
      }
      for (GateB5Hour hour : ALL.values()) {
         if (hour.stage.lord() == mob && hour.stage.age < hour.dazed) {
            event.setAmount(event.getAmount() * 1.25F);
         }
      }
   }

   // ---------------------------------------------------------------- shafts of light

   /** Ticks a line stands before the light comes down it, and until it is gone. Its art knows them too. */
   public static final int LINE = 32, LIT = 12;
   private static final double WIDE = 1.35;

   void shaft(double x, double z) {
      double y = this.place.stand(x, z);
      if (y < GateB5Place.FLOOR - 1 || GateB5Place.far(x, z) > GateB5Place.EDGE - 3) {
         return;
      }
      Shaft one = new Shaft();
      one.x = x;
      one.y = y;
      one.z = z;
      this.shafts.add(one);
      this.stage.prop("shaft", x, y, z, this.stage.level.random.nextInt(360), 0).passing(LINE + LIT + 14);
      this.stage.sound(SoundEvents.AMETHYST_BLOCK_HIT, x, y + 1, z, 1.6F, 1.6F);
   }

   private void shafts() {
      for (Iterator<Shaft> it = this.shafts.iterator(); it.hasNext();) {
         Shaft one = it.next();
         int t = one.at++;
         if (t < LINE && t % 6 == 0) {
            Vec3 at = this.stage.world(one.x, one.y, one.z);
            DeepBoss.circle(this.stage.level, at.x, at.y + 0.15, at.z, WIDE, CORAL, 12);
         }
         if (t == LINE) {
            this.stage.sound(SoundEvents.BEACON_ACTIVATE, one.x, one.y + 1, one.z, 1.6F, 1.8F);
         }
         if (t >= LINE && t < LINE + 8 && !this.stage.won) {
            for (ServerPlayer hunter : this.stage.hunters()) {
               if (Math.hypot(this.stage.x(hunter.getX()) - one.x, this.stage.z(hunter.getZ()) - one.z) < WIDE + 0.15 && this.stage.y(hunter.getY()) > one.y - 2 && !one.hit.contains(hunter)) {
                  one.hit.add(hunter);
                  this.stage.hurt(hunter, 0.09F);
               }
            }
         }
         if (t >= LINE + LIT) {
            it.remove();
         }
      }
   }

   /** Lines where hunters are going, and round them, so that no way is quite closed. */
   private void ring(int round) {
      var random = this.stage.level.random;
      for (ServerPlayer hunter : this.stage.hunters()) {
         double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ());
         Vec3 going = hunter.getKnownMovement();
         this.shaft(x + Math.clamp(going.x * 14, -5, 5), z + Math.clamp(going.z * 14, -5, 5));
         double from = random.nextDouble() * Math.PI * 2;
         int many = this.stage.hunters().size() > 2 ? 2 : 4;
         for (int i = 0; i < many; i++) {
            double a = from + Math.PI * 2 * i / many + round * 0.6, d = 4.0 + 2.5 * random.nextDouble();
            this.shaft(x + Math.cos(a) * d, z + Math.sin(a) * d);
         }
      }
   }

   // ---------------------------------------------------------------- the Full Moon

   /** Ticks from the first shine until the ring has closed. */
   public static final int CLOSES = 60, CLOSES_AGAIN = 30;

   private void full(int ticks) {
      this.fullAt = ticks;
      this.stage.prop("full", 0, GateB5Place.FLOOR, GateB5Place.MID, 0, ticks == CLOSES ? 0 : 1).passing(ticks + 24);
      this.stage.mood(GateB5.FULL);
      this.stage.sound(SoundEvents.BEACON_AMBIENT, 0, GateB5Place.FLOOR + 3, GateB5Place.MID, 6.0F, 0.8F);
      this.stage.sound(SoundEvents.BELL_RESONATE, 0, GateB5Place.FLOOR + 3, GateB5Place.MID, 6.0F, 0.6F);
   }

   private final Map<UUID, Integer> low = new HashMap<>();

   private void shining() {
      if (this.fullAt < 0) {
         return;
      }
      int left = this.fullAt--;
      if (left == 20 || left == 10) {
         this.stage.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0, GateB5Place.FLOOR + 3, GateB5Place.MID, 5.0F, left == 20 ? 0.8F : 1.0F);
      }
      // three ticks count: whoever was off the ground in one of them was in time
      if (left <= 2) {
         for (ServerPlayer hunter : this.stage.hunters()) {
            double x = this.stage.x(hunter.getX()), y = this.stage.y(hunter.getY()), z = this.stage.z(hunter.getZ());
            boolean floor = this.crib(hunter) && (y < GateB5Place.FLOOR + 0.55 || y > GateB5Place.MOONY && y < this.under(x, y, z) + 0.55);
            this.low.merge(hunter.getUUID(), floor ? 1 : 0, Integer::sum);
         }
      }
      if (left > 0) {
         return;
      }
      this.stage.sound(SoundEvents.BEACON_DEACTIVATE, 0, GateB5Place.FLOOR + 2, GateB5Place.MID, 6.0F, 1.6F);
      this.stage.sound(SoundEvents.AMETHYST_BLOCK_BREAK, 0, GateB5Place.FLOOR + 2, GateB5Place.MID, 6.0F, 0.5F);
      Vec3 mid = this.stage.world(0, GateB5Place.FLOOR + 0.4, GateB5Place.MID);
      this.stage.level.sendParticles(ParticleTypes.END_ROD, mid.x, mid.y, mid.z, 220, GateB5Place.CRIB * 0.45, 0.1, GateB5Place.CRIB * 0.45, 0.06);
      for (ServerPlayer hunter : this.stage.hunters()) {
         if (this.low.getOrDefault(hunter.getUUID(), 0) >= 3) {
            this.stage.hurt(hunter, 0.14F);
            hunter.setDeltaMovement(hunter.getDeltaMovement().x, 0.42, hunter.getDeltaMovement().z);
            hunter.hurtMarked = true;
         }
      }
      this.low.clear();
      if (this.fullAgain > 0) {
         this.fullAgain--;
         this.full(CLOSES_AGAIN);
      } else {
         this.mood();
      }
   }

   /** The light that belongs to this part of the night. */
   void mood() {
      this.stage.mood(this.phases > 1 ? GateB5.BRIGHT : this.stage.timeLeft() >= 0 && this.stage.timeLeft() < 20 * 180 ? GateB5.LATE : GateB5.NIGHT);
   }

   // ---------------------------------------------------------------- the Tide

   private void tide() {
      if (this.tideAt < 0) {
         return;
      }
      int t = this.tideAt++;
      ServerLevel level = this.stage.level;
      if (t == 0) {
         this.stage.sound(SoundEvents.PORTAL_TRIGGER, 0, GateB5Place.FLOOR + 3, GateB5Place.MID, 2.5F, 1.4F);
      }
      if (t < 44 && t % 2 == 0) {
         Vec3 mid = this.stage.world(0, GateB5Place.FLOOR + 0.3 + (t > 20 ? 3 : 0), GateB5Place.MID);
         for (int i = 0; i < 14; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, d = GateB5Place.CRIB * Math.sqrt(level.random.nextDouble());
            level.sendParticles(i % 4 == 0 ? ParticleTypes.END_ROD : ParticleTypes.WHITE_ASH, mid.x + Math.cos(a) * d, mid.y, mid.z + Math.sin(a) * d, 0, 0, 0.35, 0, 1);
         }
      }
      if (t == 20) {
         this.stage.sound(SoundEvents.BREEZE_JUMP, 0, GateB5Place.FLOOR + 3, GateB5Place.MID, 5.0F, 0.6F);
         for (ServerPlayer hunter : this.stage.hunters()) {
            if (this.crib(hunter) && this.stage.y(hunter.getY()) < GateB5Place.TERRACE + 1 && !this.heavy(hunter)) {
               hunter.setDeltaMovement(hunter.getDeltaMovement().x, 0.6, hunter.getDeltaMovement().z);
               hunter.hurtMarked = true;
            }
         }
      }
      if (t == 26 || t == 44) {
         this.ring(t);
      }
      if (t > 60) {
         this.tideAt = -1;
      }
   }

   // ---------------------------------------------------------------- the night goes on round its Lord

   private void night() {
      Mob lord = this.stage.lord();
      if (lord == null || !lord.isAlive() || this.stage.won) {
         return;
      }
      int now = this.stage.age;
      if (this.next == 0) {
         this.next = now + 130;
      }
      if (now < this.next || this.fullAt >= 0 || this.tideAt >= 0) {
         return;
      }
      List<ServerPlayer> all = this.stage.hunters();
      // where nobody fights nothing falls
      double x = this.stage.x(lord.getX()), z = this.stage.z(lord.getZ());
      if (all.stream().noneMatch(p -> p.distanceToSqr(lord) < 40 * 40)) {
         this.next = now + 40;
         return;
      }
      this.next = now + (this.phases >= 3 ? 115 : this.phases == 2 ? 135 : 160);
      boolean crib = this.stage.clear != GateRoll.Clear.HOLD && GateB5Place.far(x, z) < GateB5Place.CRIB && all.stream().anyMatch(this::crib);
      int what = this.turn++ % (this.phases > 1 ? 4 : 3);
      switch (what) {
         case 0 -> this.moonfall(all);
         case 1 -> this.shower();
         case 2 -> {
            if (crib) {
               this.fullAgain = this.phases >= 3 ? 1 : 0;
               this.full(CLOSES);
            } else {
               this.moonfall(all);
            }
         }
         default -> {
            if (crib) {
               this.tideAt = 0;
            } else {
               this.shower();
            }
         }
      }
   }

   private void shower() {
      this.ring(0);
      if (this.phases > 1) {
         this.stage.after(24, () -> {
            if (!this.stage.won) {
               this.ring(1);
            }
         });
      }
   }

   private void moonfall(List<ServerPlayer> all) {
      for (int i = 0; i < 3 + (this.stage.party > 2 ? 1 : 0); i++) {
         ServerPlayer hunter = all.get(i % all.size());
         int k = i;
         this.stage.after(1 + i * 12, () -> {
            if (this.stage.won) {
               return;
            }
            double a = this.stage.level.random.nextDouble() * Math.PI * 2, d = k == 0 ? 0 : 3 + 3 * this.stage.level.random.nextDouble();
            this.fall(this.stage.x(hunter.getX()) + Math.cos(a) * d, this.stage.z(hunter.getZ()) + Math.sin(a) * d);
         });
      }
   }

   void phase(int phase) {
      this.phases = phase;
      this.turn = 3;
      this.next = Math.max(this.stage.age + 70, 1);
      this.mood();
   }

   int phase() {
      return this.phases;
   }

   /** All that was still to come is called off. */
   void still() {
      this.shafts.clear();
      this.fullAt = this.tideAt = -1;
      this.fullAgain = 0;
      this.heavy.clear();
   }

   // ---------------------------------------------------------------- light on the ground

   static void dust(ServerLevel level, double x, double y, double z, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), x, y, z, 1, 0, 0, 0, 0);
   }

   /** Two coloured edges and a white line between: something will come along here. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.4; t <= length; t += 0.8) {
         for (int side = -1; side <= 1; side++) {
            dust(level, from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side, side == 0 ? WHITE : CORAL, side == 0 ? 0.8F : 1.5F);
         }
      }
   }

   void tick() {
      this.weigh();
      this.stones();
      this.shafts();
      if (!this.stage.won) {
         this.shining();
         this.tide();
         this.night();
         Mob lord = this.stage.lord();
         if (lord != null && this.stage.age < this.dazed && this.stage.age % 4 == 0) {
            for (int i = 0; i < 3; i++) {
               double a = this.stage.age * 0.3 + i * 2.09;
               this.stage.level.sendParticles(ParticleTypes.END_ROD, lord.getX() + Math.cos(a) * 1.3, lord.getY() + lord.getBbHeight() + 0.3, lord.getZ() + Math.sin(a) * 1.3, 1, 0, 0, 0, 0);
            }
         }
      }
   }
}
