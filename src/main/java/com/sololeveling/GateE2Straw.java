package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Old Straw, who was told to keep watch until the harvest is in (docs/gates/e2-unreaped-field.md, section 8). */
public final class GateE2Straw extends GateLord {
   public static final int REAP = FIRST, ROW = 11, STAND = 12, HOP = 13, PLANT = 14, BACK = 15, OPEN = 40;
   /** When each lands, and how long he looks. */
   public static final int SWEEPS = 22, KNOCKS = 18, LOOKS = 26, LOOKED = 40, SECOND = 18, RETURNS = 16, HOPS = 12;
   static final double NEAR = 2.0, REACH = 5.6, LOW = 3.4, LENGTH = 14, HALF = 0.7, SEES = 24;
   static final float BOW = 230, GAZE = 110;
   /** For his art: open after a look, so his head sinks; the scythe in both hands; the second of two looks. */
   public static final int SUNK = 2, BOTH = 3, TURNED = 4;
   private static final int BLUE = GateE2Folk.BLUE;
   private int unseen, open, stands = 150, plants = 500, hops;
   private boolean parried, planted;
   private final List<double[]> rows = new ArrayList<>();
   private final Set<UUID> struck = new HashSet<>();
   private final Map<UUID, Vec3> stood = new HashMap<>();
   private final Map<UUID, Integer> moved = new HashMap<>();

   GateE2Straw(EntityType<? extends GateE2Straw> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "straw";
   }

   private GateE2Fight field() {
      return this.stage instanceof GateStage gate ? GateE2Fight.of(gate) : null;
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateE2Straw.this.yBodyRot = GateE2Straw.this.getYRot();
            GateE2Straw.this.yHeadRot = GateE2Straw.this.getYRot();
         }
      };
   }

   @Override
   protected int waking() {
      return 50;
   }

   @Override
   protected int turns() {
      return 60;
   }

   @Override
   protected void act(int act) {
      if (act != OPEN) {
         this.flag(SUNK, false);
      }
      if (act != STAND) {
         this.flag(TURNED, false);
      }
      super.act(act);
   }

   private void opened(int ticks, boolean sunk) {
      this.open = ticks;
      this.act(OPEN);
      this.flag(SUNK, sunk);
   }

   private void stay() {
      this.getNavigation().stop();
      Vec3 v = this.getDeltaMovement();
      this.setDeltaMovement(0, Math.min(0, v.y), 0);
   }

   private void wood(float volume, float pitch) {
      this.sound(SoundEvents.WOOD_PLACE, volume, pitch);
      this.sound(SoundEvents.STONE_HIT, volume, pitch);
   }

   // ---------------------------------------------------------------- always

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      GateE2Fight f = this.field();
      if (f == null || !this.isAlive() || this.asleep()) {
         return;
      }
      this.unseen = f.sight.watched(this) ? 0 : this.unseen + 1;
      this.stands = Math.max(0, this.stands - 1);
      if (this.act() == WAKE) {
         if (this.age == 1) {
            this.sound(SoundEvents.LEASH_KNOT_BREAK, 3.0F, 0.5F);
         } else if (this.age == 12) {
            this.wood(3.0F, 0.5F);
            this.straw(level, 30);
         }
         return;
      }
      if (!this.flag(BOTH) && this.getHealth() <= this.getMaxHealth() * 0.5F) {
         this.flag(BOTH, true);
         this.sound(SoundEvents.TRIDENT_RETURN, 2.0F, 0.5F);
      }
      this.plants = f.raised() == 0 ? this.plants + 1 : 0;
   }

   private void straw(ServerLevel level, int many) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.HAY_BLOCK.defaultBlockState()), this.getX(), this.getY() + 2.4, this.getZ(), many, 0.7, 1.0, 0.7, 0.05);
   }

   // ---------------------------------------------------------------- what he does next

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateE2Fight f = this.field();
      if (f == null) {
         return;
      }
      this.face(hunter.getX(), hunter.getZ(), 7.0F);
      if (this.gap <= 0) {
         if (!this.planted || this.plants > 500) {
            this.planted = true;
            this.plants = 0;
            this.act(PLANT);
            return;
         }
         if (this.stands == 0) {
            this.act(STAND);
            return;
         }
         if (distance <= REACH - 0.3 && (this.hops >= 2 || this.random.nextInt(3) > 0)) {
            this.hops = 0;
            this.act(REAP);
            return;
         }
         if (distance <= LENGTH && this.random.nextInt(this.free(distance) ? 26 : 5) == 0) {
            this.hops = 0;
            this.act(ROW);
            return;
         }
      }
      // on his one foot, and only while nobody looks: or if they keep too far away to be looked for
      if (distance > 3.4 && this.free(distance)) {
         this.act(HOP);
      }
   }

   private boolean free(double distance) {
      return this.unseen >= 6 || distance > LENGTH;
   }

   /** Where to hop: straight at them, or first to the gap in the wall if that is between. */
   private Vec3 way(ServerPlayer hunter) {
      GateStage s = (GateStage)this.stage;
      double x = s.x(this.getX()), z = s.z(this.getZ()), hx = s.x(hunter.getX()), hz = s.z(hunter.getZ());
      boolean in = Math.hypot(x, z - GateE2Place.CZ) < GateE2Place.RING, there = Math.hypot(hx, hz - GateE2Place.CZ) < GateE2Place.RING;
      if (in == there) {
         return hunter.position();
      }
      double gap = GateE2Place.CZ + GateE2Place.RING;
      return in ? Math.abs(x) < 1 && z > gap - 4.5 ? s.world(0, 0, gap + 3) : s.world(0, 0, gap - 3) : Math.abs(x) < 1 && z < gap + 4 ? s.world(0, 0, gap - 4) : s.world(0, 0, gap + 2.5);
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   // ---------------------------------------------------------------- his attacks

   @Override
   protected void strike(ServerLevel level, int act) {
      GateE2Fight f = this.field();
      ServerPlayer hunter = this.nearest();
      if (f == null) {
         this.done(20);
         return;
      }
      if (act != HOP) {
         this.stay();
      }
      switch (act) {
         case HOP -> this.hop(level, f, hunter);
         case REAP -> this.reap(level, f, hunter);
         case BACK -> this.back(level, f);
         case ROW -> this.row(level, f, hunter);
         case STAND -> this.look(level, f, hunter);
         case PLANT -> {
            if (this.age == 6 || this.age == 13 || this.age == 20) {
               this.wood(2.4F, 0.6F);
               Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), GateE2Folk.GOLD);
            }
            if (this.age == 20) {
               f.plant(this);
            }
            if (this.age >= 30) {
               this.done(24);
            }
         }
         default -> {
            if (this.age >= this.open) {
               this.done(8);
            }
         }
      }
   }

   private void hop(ServerLevel level, GateE2Fight f, ServerPlayer hunter) {
      if (hunter == null) {
         this.done(5);
         return;
      }
      Vec3 to = this.way(hunter);
      double d = Math.hypot(to.x - this.getX(), to.z - this.getZ());
      this.face(to.x, to.z, 30);
      if (this.age == 4) {
         double speed = Math.min(0.52, Math.max(0, d - 2.4) * 0.17);
         this.setDeltaMovement((to.x - this.getX()) / Math.max(0.1, d) * speed, 0.44, (to.z - this.getZ()) / Math.max(0.1, d) * speed);
         this.hasImpulse = true;
         this.sound(SoundEvents.FENCE_GATE_OPEN, 1.2F, 0.5F);
      } else if (this.age > 4 && this.unseen == 0 && flat(this.getX(), this.getZ(), hunter) <= LENGTH) {
         // looked at: he drops where he is
         Vec3 v = this.getDeltaMovement();
         this.setDeltaMovement(0, Math.min(0, v.y), 0);
      }
      if (this.age % 3 == 0) {
         f.wheat.mow(f.stage.x(this.getX()), f.stage.z(this.getZ()), 0, 1.3, 0, 360);
      }
      if (this.age >= HOPS) {
         this.hops++;
         this.wood(2.0F, 0.7F);
         this.done(Math.min(this.gap, 6));
         this.getNavigation().stop();
         this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
      }
   }

   /** Points of cold light on the ground along a bow round him. */
   private void bow(ServerLevel level, double radius, float yaw, float arc, int points) {
      var dust = new DustParticleOptions(Vec3.fromRGB24(BLUE).toVector3f(), 1.5F);
      for (int i = 0; i <= points; i++) {
         double a = Math.toRadians(yaw - arc / 2 + arc * i / points);
         level.sendParticles(dust, this.getX() - Math.sin(a) * radius, this.getY() + 0.15, this.getZ() + Math.cos(a) * radius, 1, 0, 0, 0, 0);
      }
   }

   private void line(ServerLevel level, double yaw, double side, double from, double to) {
      var dust = new DustParticleOptions(Vec3.fromRGB24(BLUE).toVector3f(), 1.5F);
      double a = Math.toRadians(yaw), sx = -Math.sin(a), sz = Math.cos(a);
      for (double d = from; d <= to; d += 0.7) {
         level.sendParticles(dust, this.getX() + sx * d + sz * side, this.getY() + 0.15, this.getZ() + sz * d - sx * side, 1, 0, 0, 0, 0);
      }
   }

   private void reap(ServerLevel level, GateE2Fight f, ServerPlayer hunter) {
      if (this.age == 1) {
         this.parried = false;
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.4F, 0.5F);
      }
      if (this.age <= 12 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 9);
      }
      if (this.age < SWEEPS && this.age % 3 == 1) {
         this.bow(level, REACH, this.getYRot(), BOW, 34);
         this.bow(level, NEAR, this.getYRot(), BOW, 14);
      }
      if (this.age == SWEEPS) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.4F, 0.5F);
         this.sound(SoundEvents.TRIDENT_THROW.value(), 2.0F, 0.5F);
      }
      if (this.age == SWEEPS + 2) {
         this.cut(level, f, NEAR, REACH, BOW, 1.3F);
      }
      if (this.age >= SWEEPS + 6) {
         if (this.parried) {
            this.opened(60, false);
         } else if (this.flag(BOTH)) {
            this.act(BACK);
         } else {
            this.opened(34, false);
         }
      }
   }

   private void cut(ServerLevel level, GateE2Fight f, double from, double to, float arc, float power) {
      f.wheat.mow(f.stage.x(this.getX()), f.stage.z(this.getZ()), 0, to + 0.3, this.getYRot(), arc);
      for (ServerPlayer player : this.hunters(to + 4)) {
         double d = flat(this.getX(), this.getZ(), player);
         if (d >= from && d <= to + 0.3 && this.off(player) <= arc / 2 && Math.abs(player.getY() - this.getY()) < 2.6 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(player, this.getX(), this.getZ(), this.throwing(), 0.36);
         }
      }
   }

   /** Below half his health the scythe comes back, low and close. */
   private void back(ServerLevel level, GateE2Fight f) {
      if (this.age % 3 == 1 && this.age < RETURNS) {
         circle(level, this.getX(), this.getY() + 0.15, this.getZ(), LOW, BLUE, 26);
      }
      if (this.age == 1) {
         this.parried = false;
         this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.4F, 0.8F);
      }
      if (this.age == RETURNS) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.2F, 0.7F);
         this.cut(level, f, 0, LOW, 360, 1.0F);
      }
      if (this.age >= RETURNS + 6) {
         this.opened(this.parried ? 60 : 40, false);
      }
   }

   private void row(ServerLevel level, GateE2Fight f, ServerPlayer hunter) {
      if (this.age == 1) {
         this.rows.clear();
         this.struck.clear();
         List<ServerPlayer> all = this.hunters(LENGTH + 4);
         for (ServerPlayer player : all) {
            if (this.rows.size() < 3) {
               this.rows.add(new double[] {Math.toDegrees(Math.atan2(-(player.getX() - this.getX()), player.getZ() - this.getZ()))});
            }
         }
         if (this.rows.isEmpty()) {
            this.rows.add(new double[] {this.getYRot()});
         }
         if (this.phase() > 1) {
            double first = this.rows.get(0)[0];
            this.rows.clear();
            this.rows.add(new double[] {first});
            this.rows.add(new double[] {first - 26});
            this.rows.add(new double[] {first + 26});
         }
         this.wood(2.4F, 0.5F);
      }
      if (this.age < 10 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 12);
      }
      if (this.age < KNOCKS && this.age % 3 == 1) {
         for (double[] line : this.rows) {
            this.line(level, line[0], HALF, 1.4, LENGTH);
            this.line(level, line[0], -HALF, 1.4, LENGTH);
         }
      }
      if (this.age == KNOCKS) {
         this.wood(3.0F, 0.6F);
         this.sound(SoundEvents.ROOTED_DIRT_BREAK, 2.4F, 0.6F);
      }
      int t = this.age - KNOCKS;
      if (t >= 0 && t < 7) {
         for (double[] line : this.rows) {
            double a = Math.toRadians(line[0]), sx = -Math.sin(a), sz = Math.cos(a), from = 1.6 + t * 1.8, to = from + 1.8;
            for (double d = from; d < to; d += 0.45) {
               for (int k = -1; k <= 1; k += 2) {
                  f.wheat.raise((int)Math.floor(f.stage.x(this.getX()) + sx * d + sz * k * 0.4 + 0.5), (int)Math.floor(f.stage.z(this.getZ()) + sz * d - sx * k * 0.4 + 0.5));
               }
            }
            Vec3 at = new Vec3(this.getX() + sx * (from + 0.9), this.getY() + 0.4, this.getZ() + sz * (from + 0.9));
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COARSE_DIRT.defaultBlockState()), at.x, at.y, at.z, 12, 0.5, 0.3, 0.5, 0.1);
            for (ServerPlayer player : this.hunters(LENGTH + 4)) {
               double px = player.getX() - this.getX(), pz = player.getZ() - this.getZ(), along = px * sx + pz * sz, side = Math.abs(px * sz - pz * sx);
               if (along >= from - 0.3 && along <= to + 0.3 && side <= HALF + 0.3 && player.getY() - this.getY() < 1.2 && this.struck.add(player.getUUID()) && this.burnt(player, 0.9F)) {
                  Fight.throwBack(player, this.getX(), this.getZ(), this.throwing() * 0.6, 0.45);
               }
            }
         }
      }
      if (this.age >= KNOCKS + 10) {
         this.opened(24, false);
      }
   }

   /** He lifts his hat and looks: now it is the hunters who may not move. */
   private void look(ServerLevel level, GateE2Fight f, ServerPlayer hunter) {
      int warn = this.flag(TURNED) ? SECOND : LOOKS, t = this.age - warn;
      if (this.age == 1) {
         this.struck.clear();
         f.stage.say("stand");
         this.sound(SoundEvents.BELL_BLOCK, 2.6F, 0.5F);
      }
      if (t < -8 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10);
      }
      if (this.age % 4 == 1 && t < LOOKED) {
         float yaw = this.getYRot();
         this.line(level, yaw - GAZE / 2, 0, 1.2, SEES * 0.6);
         this.line(level, yaw + GAZE / 2, 0, 1.2, SEES * 0.6);
         this.bow(level, t < 0 ? 3 + 11 * this.age / (double)warn : 14, yaw, GAZE, 24);
      }
      if (t == 0) {
         this.sound(SoundEvents.BEACON_ACTIVATE, 2.0F, 0.5F);
         this.stood.clear();
         this.moved.clear();
      }
      if (t >= 0 && t < LOOKED) {
         Vec3 eye = this.position().add(0, 3.4, 0);
         for (ServerPlayer player : this.hunters(SEES)) {
            Vec3 was = this.stood.put(player.getUUID(), player.position());
            if (t < 3 || was == null || this.struck.contains(player.getUUID()) || this.off(player) > GAZE / 2 || !GateE2Sight.clear(level, eye, player.getEyePosition().add(0, -0.4, 0))) {
               continue;
            }
            // three steps in one look, or a blow, is what he sees; a shove from outside is forgiven
            boolean steps = player.hurtTime == 0 && Math.hypot(player.getX() - was.x, player.getZ() - was.z) > 0.07;
            int n = this.moved.merge(player.getUUID(), steps ? 1 : 0, Integer::sum);
            if (n < 3 && !f.swung(player)) {
               continue;
            }
            this.struck.add(player.getUUID());
            level.sendParticles(ParticleTypes.SQUID_INK, player.getX(), player.getY() + 1.5, player.getZ(), 24, 0.4, 0.6, 0.4, 0.08);
            level.playSound(null, player.blockPosition(), SoundEvents.PARROT_HURT, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.5F);
            if (this.burnt(player, 1.1F)) {
               Fight.throwBack(player, this.getX(), this.getZ(), this.throwing(), 0.4);
            }
         }
      }
      if (t >= LOOKED) {
         if (this.phase() > 1 && !this.flag(TURNED)) {
            // red: once more, to the other side
            float yaw = this.getYRot() + 180;
            this.act(STAND);
            this.flag(TURNED, true);
            this.setYRot(yaw);
            this.yBodyRot = yaw;
            this.setYHeadRot(yaw);
            return;
         }
         this.stands = 420;
         this.opened(50, true);
      }
   }

   // ---------------------------------------------------------------- the red gate's turn

   @Override
   protected void turning(ServerLevel level, int phase) {
      this.stay();
      if (this.age == 1) {
         this.clearFloor();
         this.stands = 80;
      }
      if (this.age == 18) {
         this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 2.0F, 0.6F);
         this.straw(level, 60);
         for (ServerPlayer player : this.hunters(4.5)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 3, 0.4);
         }
      }
   }

   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (this.level() instanceof ServerLevel level) {
         if (this.deathTime % 6 == 0) {
            this.straw(level, 14);
         }
         if (this.deathTime >= this.dying()) {
            this.remove(RemovalReason.KILLED);
         }
      }
   }
}
