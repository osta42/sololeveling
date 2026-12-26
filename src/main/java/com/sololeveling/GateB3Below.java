package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Twin below. It walks on the other side of the water and hears only the rings hunters make on it. It has no life of its own:
 * what is done to its bill, or to it when it lies above, is done to the one life both have ({@link GateB3Heron}).
 *
 * <p>{@link #form}: 1 under the water, 2 only its bill is above, 3 it lies on the water, 4 it stands above.
 */
public final class GateB3Below extends FloorMob {
   public static final int WALKS = FIRST, SPEAR = FIRST + 1, STUCK = FIRST + 2, PULLED = FIRST + 3, FURROW = FIRST + 4, SINKS = FIRST + 5, COMES = FIRST + 6, CROSSES = FIRST + 7, ALOFT = FIRST + 8, CHANGES = FIRST + 9, BACK = FIRST + 10, MEETS = FIRST + 11;
   /** Flag: the dark one of the two. */
   public static final int DARK = 3;
   /** From the ring to the bill, and between one ring and the next. */
   public static final int WARNED = 26, NEXT = 18;
   private static final double SPEED = 0.24, LANE = 16;
   private final Set<ServerPlayer> hit = new HashSet<>();
   private Vec3 at;
   private int left, struck;
   private double heading;
   private long furrow, learned;

   public GateB3Below(EntityType<? extends GateB3Below> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   @Override
   public String shape() {
      return this.flag(DARK) ? "heron_dark" : "heron_pale";
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return switch (this.form()) {
         case 2 -> EntityDimensions.scalable(1.5F, 2.4F);
         case 3 -> EntityDimensions.scalable(3.4F, 1.8F);
         default -> super.getDefaultDimensions(pose);
      };
   }

   @Override
   protected int waking() {
      return 50;
   }

   @Override
   protected boolean small() {
      return false;
   }

   @Override
   protected boolean kicks() {
      return false;
   }

   @Override
   protected boolean canReel() {
      return false;
   }

   private GateB3Fight house() {
      return GateB3Fight.of(this.stage);
   }

   private GateB3Heron twin() {
      return this.stage instanceof GateStage gate && gate.lord() instanceof GateB3Heron he && he.isAlive() ? he : null;
   }

   private double floor() {
      return this.stage == null ? this.getY() : this.stage.middle.getY();
   }

   /** Puts it on this side of the water or the other. */
   private void side(int form) {
      if (this.form() != form) {
         this.form(form);
      }
      this.setDeltaMovement(Vec3.ZERO);
      this.setPos(this.getX(), form == 1 ? this.floor() - 7 : this.floor(), this.getZ());
   }

   // ---------------------------------------------------------------- one life

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, amount);
      }
      GateB3Heron he = this.twin();
      if (this.form() == 1 || he == null || !(source.getEntity() instanceof ServerPlayer) || this.invulnerableTime > 10) {
         return false;
      }
      this.invulnerableTime = 20;
      int act = this.act();
      boolean open = act == STUCK || act == PULLED;
      if (!he.through(source, open ? amount * 1.25F : amount)) {
         return false;
      }
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.4F, 0.7F + 0.1F * this.struck);
      if (act == STUCK && ++this.struck >= 5 + 2 * (this.stage instanceof GateStage gate ? gate.party - 1 : 0)) {
         // out it comes
         this.side(3);
         this.act(PULLED);
         this.sound(SoundEvents.PARROT_HURT, 2.6F, 0.4F);
         if (this.house() != null) {
            this.house().splash(this.getX(), this.getZ(), 2.2F);
         }
      }
      return true;
   }

   // ---------------------------------------------------------------- what the other one asks of it

   /** Both change sides: it comes to where the other is. */
   void change(Vec3 to) {
      this.clearFloor();
      this.at = to;
      this.side(1);
      this.act(CHANGES);
   }

   /** Nothing goes on that would keep it from a turn of both. */
   boolean free() {
      return this.act() == WALKS || this.act() == REST;
   }

   /** Comes up here, looks along {@code yaw}, and runs with the other. */
   void cross(Vec3 from, double yaw) {
      this.clearFloor();
      this.setPos(from.x, this.getY(), from.z);
      this.heading = yaw;
      this.setYRot((float)yaw);
      this.hit.clear();
      this.side(1);
      this.act(COMES);
      if (this.house() != null) {
         this.house().splash(from.x, from.z, 1.6F);
      }
   }

   void meet(Vec3 to) {
      this.clearFloor();
      this.at = to;
      this.side(1);
      this.act(MEETS);
   }

   /** The other one goes on into its next phase. */
   void away() {
      this.clearFloor();
      if (this.form() != 1) {
         this.act(SINKS);
      } else {
         this.act(WALKS);
         this.gap = 60;
      }
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.form() == 1) {
         this.act(WALKS);
      } else {
         this.act(SINKS);
      }
   }

   /** It goes on under the water, no further than the water goes. */
   private void walk(GateB3Fight house, Vec3 to, double speed) {
      double dx = to.x - this.getX(), dz = to.z - this.getZ(), d = Math.hypot(dx, dz);
      this.face(to.x, to.z, 9);
      if (d < 0.3) {
         return;
      }
      double k = Math.min(speed, d) / d, x = this.getX() + dx * k, z = this.getZ() + dz * k;
      if (house.water(this.stage.x(x), this.stage.z(z)) || !house.water(this.stage.x(this.getX()), this.stage.z(this.getZ()))) {
         this.setPos(x, this.getY(), z);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      GateB3Fight house = this.house();
      GateB3Heron he = this.twin();
      this.setDeltaMovement(Vec3.ZERO);
      if (act == MEETS) {
         // the other is dying: feet to feet with it
         if (this.at != null) {
            this.setPos(this.getX() + (this.at.x - this.getX()) * 0.12, this.getY(), this.getZ() + (this.at.z - this.getZ()) * 0.12);
         }
         if (this.stage instanceof GateStage gate && gate.lord() != null) {
            this.setYRot(gate.lord().getYRot());
         }
         return;
      }
      if (house == null || he == null) {
         return;
      }
      switch (act) {
         case WALKS -> this.walks(level, house, he);
         case SPEAR -> this.spear(level, house, he);
         case STUCK -> {
            if (this.age % 14 == 0) {
               house.ring(this.getX(), this.getZ(), 1.2, GateB3Fight.FOAM);
               this.sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_AMBIENT, 1.0F, 1.2F);
            }
            if (this.age >= 50) {
               this.act(SINKS);
            }
         }
         case PULLED -> {
            if (this.age % 16 == 0) {
               house.ring(this.getX(), this.getZ(), 2.4, GateB3Fight.FOAM);
            }
            if (this.age >= 80) {
               this.act(SINKS);
            }
         }
         case SINKS -> {
            if (this.age == 6) {
               house.splash(this.getX(), this.getZ(), 1.2F);
            }
            if (this.age >= 14) {
               this.side(1);
               this.gap = 50;
               this.act(WALKS);
            }
         }
         case FURROW -> this.furrow(level, house);
         case CHANGES -> {
            if (this.at != null && this.age < 20) {
               this.setPos(this.getX() + (this.at.x - this.getX()) * 0.3, this.getY(), this.getZ() + (this.at.z - this.getZ()) * 0.3);
            }
            if (this.age == 20) {
               this.flag(DARK, !this.flag(DARK));
            }
            if (this.age >= 42) {
               this.gap = 40;
               this.act(WALKS);
            }
         }
         case COMES -> {
            // up through the water while the lanes are drawn
            if (this.age == 8) {
               this.side(4);
               house.splash(this.getX(), this.getZ(), 1.6F);
            }
            if (this.age >= 6 && this.age < 30 && this.age % 4 == 2) {
               GateB3Fight.lane(level, new Vec3(this.getX(), this.floor(), this.getZ()), this.heading, 18, 1.4);
            }
            if (this.age >= 32) {
               this.act(CROSSES);
            }
         }
         case CROSSES -> {
            GateB3Heron.dash(this, house, this.heading, this.age, this.hit);
            if (this.age >= 14) {
               this.act(ALOFT);
               this.gap = 30;
            }
         }
         case ALOFT -> this.aloft(level, house, he);
         case BACK -> {
            if (this.age >= 20) {
               this.side(1);
               this.act(WALKS);
            }
         }
         default -> this.act(this.form() == 1 ? WALKS : SINKS);
      }
   }

   private void walks(ServerLevel level, GateB3Fight house, GateB3Heron he) {
      if (this.gap > 0) {
         this.gap--;
      }
      if (this.age % 9 == 0) {
         house.ring(this.getX(), this.getZ(), 0.9, GateB3Fight.DARK);
      }
      if (he.act() == SLEEP || he.act() == WAKE) {
         // the other one has not stirred yet: it goes round beneath it
         double a = this.tickCount * 0.02;
         this.walk(house, new Vec3(he.getX() + Math.cos(a) * 5, 0, he.getZ() + Math.sin(a) * 5), SPEED * 0.5);
         this.gap = 40;
         return;
      }
      ServerPlayer loud = house.heard(this.getX(), this.getZ(), 40);
      Vec3 to = loud != null ? loud.position() : house.lastRing(200);
      if (to == null) {
         // still water: it goes round, listening
         double a = this.tickCount * 0.02;
         to = new Vec3(he.getX() + Math.cos(a) * 8, 0, he.getZ() + Math.sin(a) * 8);
      }
      this.walk(house, to, loud != null ? SPEED : SPEED * 0.55);
      if (this.gap > 0 || loud == null || he.act() == GateLord.TURN) {
         return;
      }
      long now = level.getGameTime();
      double d = flat(this.getX(), this.getZ(), loud), near = Math.hypot(loud.getX() - he.getX(), loud.getZ() - he.getZ());
      if (now > this.furrow && d > 5 && d < 13 && house.pair(true)) {
         this.furrow = now + 260;
         this.heading = GateB3Fight.yaw(loud.getX() - this.getX(), loud.getZ() - this.getZ());
         this.at = this.position();
         this.hit.clear();
         this.act(FURROW);
         return;
      }
      // once it has struck its own twin it takes care for a while
      if (d < 3.4 && (now > this.learned || near > 4.5) && house.pair(true)) {
         this.left = he.phase();
         this.struck = 0;
         this.act(SPEAR);
         this.aim(level, house, he, loud.position(), WARNED);
      }
   }

   private void aim(ServerLevel level, GateB3Fight house, GateB3Heron he, Vec3 to, int ticks) {
      this.left--;
      this.at = new Vec3(to.x, this.floor(), to.z);
      Vec3 here = this.at;
      boolean last = this.left <= 0;
      level.playSound(null, here.x, here.y, here.z, SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, SoundSource.HOSTILE, 1.6F, 0.7F);
      this.markExactly(here.x, here.y, here.z, 2.0, ticks, 0, GateB3Fight.WARN, () -> this.lands(level, house, he, here, last));
   }

   private void lands(ServerLevel level, GateB3Fight house, GateB3Heron he, Vec3 here, boolean last) {
      house.splash(here.x, here.z, 1.4F);
      level.playSound(null, here.x, here.y, here.z, SoundEvents.TRIDENT_HIT, SoundSource.HOSTILE, 1.8F, 0.7F);
      for (ServerPlayer one : this.hunters(16)) {
         if (flat(here.x, here.z, one) <= 2.0 && one.getY() < this.floor() + GateB3Fight.REACH && this.burnt(one, 1.4F)) {
            Fight.throwBack(one, here.x, here.z, 3, 0.55);
         }
      }
      if (he.isAlive() && Math.hypot(he.getX() - here.x, he.getZ() - here.z) < 2.7 && he.pierced()) {
         this.learned = level.getGameTime() + 360;
         this.clearFloor();
         this.setPos(here.x, this.getY(), here.z);
         this.gap = 90;
         this.act(WALKS);
         return;
      }
      if (last) {
         this.setPos(here.x, this.getY(), here.z);
         this.side(2);
         this.act(STUCK);
      }
   }

   private void spear(ServerLevel level, GateB3Fight house, GateB3Heron he) {
      if (this.at != null) {
         this.face(this.at.x, this.at.z, 14);
         double dx = this.at.x - this.getX(), dz = this.at.z - this.getZ();
         this.setPos(this.getX() + dx * 0.12, this.getY(), this.getZ() + dz * 0.12);
      }
      if (this.left > 0 && this.age % NEXT == 0) {
         ServerPlayer loud = house.heard(this.getX(), this.getZ(), 14);
         if (loud != null) {
            this.aim(level, house, he, house.going(loud, 12), WARNED);
         } else {
            // it has lost whom it wanted: that one is saved the rest
            this.left = 0;
         }
      }
      if (this.age > WARNED + NEXT * 3) {
         this.gap = 50;
         this.act(WALKS);
      }
   }

   /** Its back cuts the water: a wake along a lane. */
   private void furrow(ServerLevel level, GateB3Fight house) {
      Vec3 from = new Vec3(this.at.x, this.floor(), this.at.z);
      if (this.age < 28) {
         this.setYRot((float)this.heading);
         if (this.age % 4 == 1) {
            GateB3Fight.lane(level, from, this.heading, LANE, 1.5);
         }
         return;
      }
      int t = this.age - 28;
      if (t <= 14) {
         double a = Math.toRadians(this.heading), d = LANE * t / 14, x = from.x - Math.sin(a) * d, z = from.z + Math.cos(a) * d;
         if (t == 0) {
            this.sound(SoundEvents.TRIDENT_RIPTIDE_2.value(), 1.6F, 0.7F);
         }
         if (!house.water(this.stage.x(x), this.stage.z(z))) {
            // a rock or a bank stops it
            this.age = 28 + 15;
            house.splash(this.getX(), this.getZ(), 1.4F);
            return;
         }
         this.setPos(x, this.getY(), z);
         if (t % 2 == 0) {
            house.splash(x, z, 1.0F);
         }
         for (ServerPlayer one : this.hunters(12)) {
            if (flat(x, z, one) < 1.6 && one.getY() < this.floor() + GateB3Fight.REACH && this.hit.add(one) && this.burnt(one, 1.0F)) {
               Fight.throwBack(one, x - Math.sin(a), z + Math.cos(a), 3, 0.5);
            }
         }
      }
      if (this.age >= 28 + 14 + 30) {
         this.gap = 30;
         this.act(WALKS);
      }
   }

   /** Above, with the other one. In a red gate it stays and fights. */
   private void aloft(ServerLevel level, GateB3Fight house, GateB3Heron he) {
      ServerPlayer hunter = this.closest();
      int stays = he.phase() >= 3 ? 160 : 40;
      if (this.age >= stays || hunter == null) {
         this.act(SINKS);
         return;
      }
      this.face(hunter.getX(), hunter.getZ(), 8);
      if (he.phase() < 3 || this.age > stays - 34) {
         return;
      }
      if (this.age % 44 == 20) {
         Vec3 to = new Vec3(hunter.getX(), this.floor(), hunter.getZ());
         if (flat(this.getX(), this.getZ(), hunter) < 7) {
            this.at = to;
            this.markExactly(to.x, to.y, to.z, 1.7, 20, 0.8F, GateB3Fight.WARN, () -> {
               this.sound(SoundEvents.TRIDENT_HIT, 1.2F, 1.1F);
               house.splash(to.x, to.z, 0.8F);
            });
         }
      } else if (this.age % 44 < 18 && flat(this.getX(), this.getZ(), hunter) > 4) {
         this.walk(house, hunter.position(), 0.2);
      }
   }
}
