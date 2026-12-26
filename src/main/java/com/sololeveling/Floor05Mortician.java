package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Mortician, keeper of the hospital's dead and the second of them. First a square: bent under a cabinet of nine
 * drawers, slow, letting the room do the reaching. At half their health they set it down and stand up, and go on
 * standing up. Not cruel: tidy. Hunters are simply not yet filed.
 */
final class Floor05Mortician extends FloorMob {
   static final int SWEEP = FIRST, LONG = FIRST + 1, SETDOWN = FIRST + 2, TAG = FIRST + 3, STROKES = FIRST + 4, SLIP = FIRST + 5, EMPTY = FIRST + 6, FILED = FIRST + 7, MOMENT = FIRST + 8, LIFT = FIRST + 9, CROSS = FIRST + 10;
   static final int LOADED = 1, UNLOADED = 2;
   /** Bits: inside the wall; stuck under their own load; somebody hangs on the hook. */
   static final int INSIDE = 0, STUCK = 1, HOLDING = 2;
   /** Ticks before the hook goes in, how long it holds a hunter, and how far it reaches. */
   private static final int HOOKS = 22, HOLDS = 34;
   private static final double HOOK = 6.4;
   /** The tick of the moment at which the load is off. */
   static final int SET = 24;
   private final int[] again = new int[CROSS + 1];
   private final Set<UUID> struck = new HashSet<>();
   private boolean ready, heaved;
   /** Ticks somebody has kept close to them. */
   private int pressed;
   private int filings;
   private double slipTo, bedAt;
   private Vec3 from = Vec3.ZERO, way = Vec3.ZERO;
   private FloorProp front;

   Floor05Mortician(EntityType<? extends Floor05Mortician> type, Level level) {
      super(type, level, BossEvent.BossBarColor.WHITE);
   }

   private Floor05Room room() {
      return Floor05Room.of(this.stage);
   }

   @Override
   public String shape() {
      return this.form() == UNLOADED ? "unloaded" : "loaded";
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return this.form() == UNLOADED ? EntityDimensions.fixed(1.2F, 5.4F).withEyeHeight(5.0F) : EntityDimensions.fixed(2.2F, 5.0F).withEyeHeight(3.2F);
   }

   @Override
   protected int waking() {
      return 60;
   }

   @Override
   protected int dying() {
      return 120;
   }

   @Override
   protected boolean small() {
      return false;
   }

   @Override
   protected List<ServerPlayer> hunters(double reach) {
      List<ServerPlayer> all = super.hunters(reach);
      Floor05Room room = this.room();
      if (room != null) {
         all.removeIf(room::filed);
      }
      return all;
   }

   /** Whoever has just been shut in a drawer is dealt with. */
   @Override
   protected ServerPlayer nearest() {
      ServerPlayer hunter = super.nearest();
      Floor05Room room = this.room();
      if (hunter != null && room != null && room.filed(hunter)) {
         this.prey(null);
         hunter = super.nearest();
      }
      return hunter;
   }

   /** The whole washing floor is theirs. */
   @Override
   protected double reaches() {
      return 60.0;
   }

   /** Nobody stays behind them, but not while they lie on their load, have somebody on the hook or are in the wall. */
   @Override
   protected boolean kicks() {
      int act = this.act();
      return act != MOMENT && act != SLIP && act != CROSS && act != LIFT && act != SETDOWN && !this.flag(INSIDE) && !this.flag(STUCK);
   }

   /** Whoever stands back, for what reaches far: the hunter farthest off, if that is well away; else this one. */
   private ServerPlayer back(ServerPlayer hunter) {
      ServerPlayer best = hunter;
      double far = 9.0;
      for (ServerPlayer player : this.hunters(44.0)) {
         double d = flat(this.getX(), this.getZ(), player);
         if (d > far && Math.abs(player.getY() - this.getY()) < 4.0) {
            far = d;
            best = player;
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- when they can be touched

   /** Their dead are down, and somebody stands on the washing floor. */
   void begin() {
      this.ready = true;
      this.again[LIFT] = this.tickCount + 200;
      this.again[CROSS] = this.tickCount + 300;
      this.rouse();
   }

   /** Work comes first: nothing wakes them before {@link #begin}. */
   @Override
   public void rouse() {
      if (this.ready) {
         super.rouse();
      }
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.ANVIL_USE, 1.2F, 0.7F);
      Floor05Room room = this.room();
      if (room != null) {
         room.fight();
      }
   }

   private boolean out() {
      int act = this.act();
      return act == SLEEP || act == WAKE || act == MOMENT || this.flag(INSIDE);
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return this.out() || super.untouched(source);
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != MOMENT && this.act() != SLIP && this.act() != CROSS;
   }

   @Override
   public boolean isPickable() {
      return !this.flag(INSIDE) && super.isPickable();
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level() instanceof ServerLevel level && source.getEntity() instanceof ServerPlayer player && !this.out()) {
         if (this.flag(STUCK)) {
            amount *= 1.25F;
         }
         if (player.onGround() && player.getY() - this.getY() > 3.0) {
            // from above: the cabinet takes it, or a drawer's front
            amount *= 0.25F;
            this.sound(SoundEvents.ANVIL_LAND, 1.0F, 1.1F);
            Vec3 at = this.position().add(0, this.getBbHeight() * 0.8, 0);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 14, 0.5, 0.4, 0.5, 0.3);
         }
      }
      return super.hurt(source, amount);
   }

   /** Half their health ends the first phase, however large the blow. */
   @Override
   protected float floorHealth() {
      return this.form() == LOADED && this.stage != null ? this.getMaxHealth() * 0.5F : 0.0F;
   }

   @Override
   protected void spent(ServerLevel level) {
      this.clearFloor();
      this.flag(STUCK, false);
      this.letGo();
      this.act(MOMENT);
   }

   /** Their own tag has come back at them. */
   void stunned() {
      if (this.isAlive() && !this.out() && this.act() != SLIP && this.act() != CROSS) {
         this.letGo();
         this.act(REEL);
         this.age = -26;
         this.sound(SoundEvents.ANVIL_LAND, 1.4F, 1.4F);
      }
   }

   // ---------------------------------------------------------------- what they do next

   private boolean may(int act, int every) {
      if (this.tickCount < this.again[act]) {
         return false;
      }
      this.again[act] = this.tickCount + every;
      return true;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      Floor05Room room = this.room();
      if (room == null) {
         this.stalk(hunter, 3.5, 1.0);
         if (this.gap <= 0 && distance < 7.0) {
            this.act(this.form() == UNLOADED ? STROKES : SWEEP);
         }
         return;
      }
      boolean tall = this.form() == UNLOADED;
      double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ());
      if (Math.hypot(x, z) > 34.0) {
         Vec3 home = this.stage.world(x * 0.8, 0, z * 0.8);
         this.getNavigation().moveTo(home.x, home.y, home.z, 1.0);
      } else if (tall && this.gap > 0 && distance < 7.5) {
         // the thin one never stands before a hunter: round them, this way and then that
         Floor05Dead.orbit(this, hunter, 5.0, 1.4, this.tickCount / 90 % 2 == 0 ? 1 : -1);
      } else {
         this.stalk(hunter, tall ? 3.2 : 3.6, tall ? 1.55 : 1.0);
      }
      this.pressed = distance < 5.5 ? this.pressed + 1 : Math.max(0, this.pressed - 2);
      if (this.gap > 0) {
         return;
      }
      boolean level0 = Math.abs(hunter.getY() - this.getY()) < 3.5;
      int crowd = this.stage.hunters().size();
      ServerPlayer far = this.back(hunter);
      boolean aloof = flat(this.getX(), this.getZ(), far) > 11.0 || this.pressed > 90;
      if (tall) {
         float left = this.getHealth() / this.getMaxHealth();
         ServerPlayer wanted = room.wanted(hunter);
         if (this.filings < 2 && left <= (this.filings == 0 ? 0.25F : 0.10F) && flat(this.getX(), this.getZ(), wanted) < 4.0 && Math.abs(wanted.getY() - this.getY()) < 2.0) {
            this.filings++;
            this.act(FILED);
         } else if (room.cabinetStands() && this.may(EMPTY, 180)) {
            this.act(EMPTY);
         } else if (this.hooks(hunter, distance)) {
            this.act(LIFT);
         } else if (distance < 6.0 && level0 && this.may(STROKES, 60)) {
            this.act(STROKES);
         } else if (this.may(SLIP, 280)) {
            this.again[CROSS] = Math.max(this.again[CROSS], this.tickCount + 200);
            this.prey(far);
            this.act(SLIP);
         } else if (aloof && this.may(CROSS, 260)) {
            this.cross(far);
         } else if (room.out() < (crowd > 2 ? 3 : 2) && this.may(LONG, 110)) {
            this.prey(far);
            this.act(LONG);
         } else if (room.tagged() < (crowd > 2 ? 2 : 1) && distance < 20.0 && this.may(TAG, 240)) {
            this.act(TAG);
         }
         return;
      }
      if (distance < 4.6 && level0 && (this.off(hunter) > 90.0F || this.random.nextInt(3) == 0) && this.may(SETDOWN, 200)) {
         this.act(SETDOWN);
      } else if (this.hooks(hunter, distance)) {
         this.act(LIFT);
      } else if (distance < 7.0 && level0 && this.may(SWEEP, 70)) {
         this.act(SWEEP);
      } else if (distance > 5.0 && distance < 20.0 && room.tagged() < (crowd > 2 ? 2 : 1) && this.may(TAG, 240)) {
         this.act(TAG);
      } else if (aloof && this.may(CROSS, 260)) {
         this.cross(far);
      } else if (room.out() < 1 && this.may(LONG, 110)) {
         this.prey(far);
         this.act(LONG);
      }
   }

   private boolean hooks(ServerPlayer hunter, double distance) {
      return distance > 1.4 && distance < HOOK && Math.abs(hunter.getY() - this.getY()) < 2.0 && Holds.can(hunter) && this.may(LIFT, 220);
   }

   /** To the other side of the hall, through the wall: it brings them out behind this hunter. */
   private void cross(ServerPlayer hunter) {
      this.pressed = 0;
      this.again[SLIP] = Math.max(this.again[SLIP], this.tickCount + 200);
      this.prey(hunter);
      this.act(CROSS);
   }

   private void letGo() {
      Holds.drop(this);
      this.flag(HOLDING, false);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.flag(STUCK) && this.act() != SETDOWN) {
         this.flag(STUCK, false);
      }
      if (this.act() != LIFT && this.flag(HOLDING)) {
         this.letGo();
      }
      if (this.act() != SLIP && this.act() != CROSS && this.act() != MOMENT && (this.flag(INSIDE) || this.isNoGravity())) {
         this.inside(false);
      }
      if (this.asleep() && level.getGameTime() % 120 == 0) {
         // one tag every six seconds
         this.sound(SoundEvents.ANVIL_USE, 1.6F, 1.4F);
      }
      if (this.act() == REST && this.tickCount % 13 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.0008) {
         this.sound(SoundEvents.CHAIN_STEP, this.form() == LOADED ? 1.2F : 0.7F, 1.7F);
         if (this.form() == LOADED) {
            this.sound(SoundEvents.WOOD_STEP, 1.0F, 0.5F);
         }
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case SWEEP -> this.sweep(level, hunter);
         case LONG -> this.pull(hunter);
         case SETDOWN -> this.setDown(level);
         case TAG -> this.tag(level, hunter);
         case STROKES -> this.strokes(level, hunter);
         case SLIP, CROSS -> this.slip(level, hunter);
         case LIFT -> this.lift(level, hunter);
         case EMPTY -> this.empty(level, hunter);
         case FILED -> this.filing(level, hunter);
         case MOMENT -> this.moment(level);
         default -> this.done(10);
      }
   }

   private void look(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   /** A blow that leaves out those who stand too near for it. */
   private boolean blow(double near, double reach, float arc, float power) {
      boolean parried = false;
      for (ServerPlayer player : this.hunters(reach + 4.0)) {
         double d = flat(this.getX(), this.getZ(), player);
         if (d >= near && d <= reach + 0.4 && this.off(player) <= arc / 2.0F && Math.abs(player.getY() - this.getY()) < 4.5) {
            parried |= Floor05Dead.guarding(player);
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * Math.clamp(power, 0.6, 1.2), 0.36);
            }
         }
      }
      return parried;
   }

   private void arc(ServerLevel level, double reach, float arc, double high) {
      for (float a = -arc / 2; a <= arc / 2; a += 14) {
         double b = Math.toRadians(this.getYRot() + a);
         level.sendParticles(ParticleTypes.SWEEP_ATTACK, this.getX() - Math.sin(b) * reach * 0.8, this.getY() + high, this.getZ() + Math.cos(b) * reach * 0.8, 1, 0, 0, 0, 0);
      }
   }

   private void sweep(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 1.5F);
      }
      if (this.age < 13) {
         this.look(hunter, 6.0F);
      }
      if (this.age == 17) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
         this.arc(level, 7.0, 160.0F, 1.2);
         this.blow(2.0, 7.0, 160.0F, 0.8F);
      }
      if (this.age >= 36) {
         this.done(14);
      }
   }

   private void pull(ServerPlayer hunter) {
      Floor05Room room = this.room();
      if (this.age == 1 && room != null && hunter != null) {
         ServerPlayer wanted = room.wanted(hunter);
         double t = room.drawer(wanted, -1);
         if (this.form() == UNLOADED) {
            int more = this.stage.hunters().size() > 2 ? 2 : 1;
            for (int i = 0; i < more && t >= 0; i++) {
               ServerPlayer other = i == 0 ? wanted : hunter;
               if (room.out() < 1 + more) {
                  room.drawer(other, t);
               }
            }
         }
         if (t < 0) {
            // nobody any drawer reaches
            this.done(8);
            return;
         }
         this.bedAt = t;
      }
      if (this.age < 20 && this.stage != null) {
         // they look at the drawer, not at the hunter
         Vec3 at = this.stage.world(Floor05Tower.x(this.bedAt, 38), 0, Floor05Tower.z(this.bedAt, 38));
         this.face(at.x, at.z, 14.0F);
      }
      if (this.age == 22) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.7F);
      }
      if (this.age >= 36) {
         this.done(this.form() == UNLOADED ? 8 : 16);
      }
   }

   private void setDown(ServerLevel level) {
      if (this.age == 1) {
         this.mark(this.getX(), this.getY(), this.getZ(), 5.0, 24, 1.25F, Floor05.WARNING, null);
      }
      if (this.age == 5 || this.age == 13) {
         this.sound(SoundEvents.IRON_GOLEM_STEP, 1.8F, 0.6F);
      }
      if (this.age == 25) {
         this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.8F, 0.5F);
         this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.5F);
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 50, 2.4, 0.1, 2.4, 0.06);
         this.flag(STUCK, true);
      }
      if (this.age >= 86) {
         this.flag(STUCK, false);
      }
      if (this.age >= 100) {
         this.done(12);
      }
   }

   private void tag(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 4) {
         this.sound(SoundEvents.ANVIL_USE, 1.6F, 1.4F);
         Vec3 at = this.ahead(1.2);
         Fx.shards(level, at.x, at.y + 2.4, at.z, 10, 0.2, 0.2, 0xFFD070);
      }
      this.look(hunter, 12.0F);
      if (this.age == 17 && hunter != null && this.room() != null) {
         ServerPlayer at = hunter;
         for (ServerPlayer one : this.hunters(22.0)) {
            if (!this.room().tagged(one)) {
               at = one;
               break;
            }
         }
         this.room().fling(this.ahead(1.0).add(0, this.form() == UNLOADED ? 3.4 : 2.4, 0), at);
      }
      if (this.age >= 32) {
         this.done(12);
      }
   }

   private void strokes(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.CHAIN_PLACE, 1.2F, 1.8F);
      }
      if (this.age < 12 || this.age > 16 && this.age < 24) {
         this.look(hunter, 9.0F);
      }
      if (this.age == 15 || this.age == 27) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, this.age == 15 ? 0.8F : 0.55F);
         this.arc(level, 6.0, 120.0F, this.age == 15 ? 1.9 : 0.7);
         this.blow(0.0, 6.0, 120.0F, 0.6F);
      }
      if (this.age >= 44) {
         this.done(10);
      }
   }

   // ---------------------------------------------------------------- off the floor, and away

   /** The hook goes in low, comes up with a hunter on it, and they are flung at the nearest drawer: it opens for them. */
   private void lift(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.heaved = false;
         this.letGo();
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.6F);
      }
      if (this.age == 10) {
         this.sound(SoundEvents.GRINDSTONE_USE, 1.0F, 0.6F);
      }
      if (this.age < 17) {
         this.look(hunter, 8.0F);
      }
      Vec3 to = this.ahead(1.0).subtract(this.position());
      if (this.age >= 3 && this.age < HOOKS && this.age % 3 == 0) {
         Floor05Dead.lane(level, this.getX(), this.getY(), this.getZ(), to.x, to.z, HOOK, 1.2, Floor05.WARNING);
      }
      if (this.age < HOOKS) {
         return;
      }
      if (this.age == HOOKS) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.7F);
         boolean caught = false;
         for (ServerPlayer player : this.hunters(HOOK + 4.0)) {
            double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), f = dx * to.x + dz * to.z, side = Math.abs(dx * -to.z + dz * to.x);
            if (f < 0.9 || f > HOOK + 0.3 || side > 1.45 || Math.abs(player.getY() - this.getY()) > 2.5) {
               continue;
            }
            boolean parried = Floor05Dead.guarding(player);
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.5F))) {
               if (!caught && player.isAlive() && Holds.seize(this, player, HOLDS, 4.2, 3.0, this::heave)) {
                  caught = true;
                  this.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.TRIDENT_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
               } else {
                  Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this), 0.36);
               }
            } else if (parried) {
               this.letGo();
               this.act(REEL);
               this.age = -16;
               return;
            }
         }
         if (caught) {
            this.flag(HOLDING, true);
            this.bedAt = this.nearestRunner(this.stage == null ? 0 : this.stage.x(this.getX()), this.stage == null ? 0 : this.stage.z(this.getZ()), -999);
            this.sound(SoundEvents.CHAIN_BREAK, 1.4F, 0.6F);
         } else {
            this.sound(SoundEvents.PLAYER_ATTACK_NODAMAGE, 1.6F, 0.5F);
         }
         return;
      }
      if (this.heaved) {
         if (this.age >= 80) {
            this.done(14);
         }
         return;
      }
      if (!this.flag(HOLDING)) {
         if (this.age >= 44) {
            this.done(14);
         }
         return;
      }
      if (Holds.of(this) == null || this.age > HOOKS + HOLDS + 10) {
         // a friend's blow, or they got away: the pole swings empty
         this.letGo();
         this.act(REEL);
         return;
      }
      if (this.stage != null) {
         Vec3 wall = this.stage.world(Floor05Tower.x(this.bedAt, 39), 0, Floor05Tower.z(this.bedAt, 39));
         this.face(wall.x, wall.z, 9.0F);
      }
      if (this.age % 9 == 0) {
         this.sound(SoundEvents.CHAIN_STEP, 1.4F, 0.7F);
      }
      if (this.age == HOOKS + 16 && this.stage != null) {
         this.stage.sound(SoundEvents.IRON_TRAPDOOR_OPEN, Floor05Tower.x(this.bedAt, 39), 1, Floor05Tower.z(this.bedAt, 39), 2.4F, 0.6F);
      }
   }

   private void heave(ServerPlayer player) {
      this.heaved = true;
      this.flag(HOLDING, false);
      this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
      Floor05Room room = this.room();
      double wall = 99;
      if (room != null) {
         wall = Math.hypot(this.stage.x(this.getX()) - Floor05Tower.x(this.bedAt, 39), this.stage.z(this.getZ()) - Floor05Tower.z(this.bedAt, 39));
      }
      Holds.toss(this, player, wall < 13.0 ? wall + 1.0 : 9.0, this.power(0.6F));
      if (room == null) {
         return;
      }
      if (wall < 13.0) {
         room.burst(this.bedAt, 2, 0);
         return;
      }
      // too far for the wall: the wall comes to them
      int most = this.form() == UNLOADED ? 2 : 1;
      this.stage.after(14, () -> {
         if (this.isAlive() && this.act() != MOMENT && player.isAlive() && !player.hasDisconnected() && !room.filed(player) && this.stage.hunters().contains(player) && room.out() < most) {
            room.drawer(player, -1);
         }
      });
   }

   // ---------------------------------------------------------------- into one drawer, out of another

   private double nearestRunner(double x, double z, double notThis) {
      double best = Floor05Tower.HOURS[0], t = Floor05Tower.angle(x, z);
      double most = 999;
      for (int hour : Floor05Tower.HOURS) {
         if (hour == 180 || Floor05Tower.apart(hour, notThis) < 25) {
            continue;
         }
         if (Floor05Tower.apart(hour, t) < most) {
            most = Floor05Tower.apart(hour, t);
            best = hour;
         }
      }
      return best;
   }

   private void place(double x, double y, double z) {
      Vec3 at = this.stage.world(x, y, z);
      this.setPos(at.x, at.y, at.z);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
   }

   private void inside(boolean on) {
      this.flag(INSIDE, on);
      this.noPhysics = on;
      this.setNoGravity(on);
   }

   private void slip(ServerLevel level, ServerPlayer hunter) {
      Floor05Room room = this.room();
      // crossing they only step out, close to the wall; the other is an attack along a whole lane
      boolean cross = this.act() == CROSS;
      int length = cross ? 7 : 12;
      if (room == null || hunter == null && this.age <= 18) {
         this.inside(false);
         this.done(10);
         return;
      }
      if (this.age == 1) {
         this.from = new Vec3(this.stage.x(this.getX()), 0, this.stage.z(this.getZ()));
         this.bedAt = this.nearestRunner(this.from.x, this.from.z, -999);
         this.noPhysics = true;
         this.setNoGravity(true);
         this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.5F);
         room.burst(this.bedAt, 5, 0);
      }
      double ex = Floor05Tower.x(this.bedAt, 41.6), ez = Floor05Tower.z(this.bedAt, 41.6);
      if (this.age <= 18) {
         // backwards, as if the floor drew them
         double f = Math.clamp((this.age - 4) / 14.0, 0.0, 1.0);
         f *= f;
         this.place(this.from.x + (ex - this.from.x) * f, 0, this.from.z + (ez - this.from.z) * f);
         Vec3 middle = this.stage.world(0, 0, 0);
         this.face(middle.x, middle.z, 30.0F);
         if (this.age == 18) {
            this.flag(INSIDE, true);
            ServerPlayer at = room.wanted(hunter);
            double hx = this.stage.x(at.getX()), hz = this.stage.z(at.getZ());
            if (cross) {
               // where that hunter has their back
               hx = this.stage.x(hunter.getX());
               hz = this.stage.z(hunter.getZ());
               double dx = hx - this.from.x, dz = hz - this.from.z, l = Math.max(0.2, Math.hypot(dx, dz));
               hx += dx / l * 40.0;
               hz += dz / l * 40.0;
            }
            this.slipTo = this.nearestRunner(hx, hz, this.bedAt);
            this.way = null;
         }
         return;
      }
      if (this.age <= 58) {
         double turn = this.slipTo - this.bedAt, f = Math.min(1.0, (this.age - 18) / 22.0), t = this.bedAt + turn * f;
         if (this.age % 3 == 0 && this.age < 41) {
            this.stage.sound(SoundEvents.CHAIN_STEP, Floor05Tower.x(t, 38), 1, Floor05Tower.z(t, 38), 2.8F, 0.8F + (float)f * 0.5F);
            Vec3 at = this.stage.world(Floor05Tower.x(t, 39), 1.2, Floor05Tower.z(t, 39));
            level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 14, 0.5, 0.6, 0.5, 0.0);
         }
         double sx = Floor05Tower.x(this.slipTo, Floor05Room.EDGE), sz = Floor05Tower.z(this.slipTo, Floor05Room.EDGE);
         if (this.age == 38) {
            // the way they will come is settled now, and shown
            Vec3 to = new Vec3(-Floor05Tower.x(this.slipTo, 1), 0, -Floor05Tower.z(this.slipTo, 1));
            if (hunter != null) {
               Vec3 at = new Vec3(this.stage.x(hunter.getX()) - sx, 0, this.stage.z(hunter.getZ()) - sz);
               if (at.lengthSqr() > 1 && at.normalize().dot(to) > 0.8) {
                  to = at.normalize();
               }
            }
            this.way = to;
            this.front = room.glow(this.slipTo, to.x, to.z, length);
            this.struck.clear();
         }
         if (this.age >= 38 && this.age % 3 == 0) {
            Vec3 at = this.stage.world(sx, 0, sz);
            Floor05Dead.lane(level, at.x, at.y, at.z, this.way.x, this.way.z, length, 1.6, Floor05.WARNING);
         }
         this.place(Floor05Tower.x(t, 41.6), 0, Floor05Tower.z(t, 41.6));
         if (this.way != null) {
            Vec3 at = this.stage.world(sx + this.way.x * 9, 0, sz + this.way.z * 9);
            this.face(at.x, at.z, 180.0F);
         }
         return;
      }
      double sx = Floor05Tower.x(this.slipTo, Floor05Room.EDGE), sz = Floor05Tower.z(this.slipTo, Floor05Room.EDGE);
      if (this.age == 59) {
         this.flag(INSIDE, false);
         if (this.front != null) {
            this.front.state(Floor05Room.BURST + length * 10);
            this.front.passing(44);
            this.front = null;
         }
         this.sound(SoundEvents.BARREL_OPEN, 2.6F, 0.6F);
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.0F, 0.5F);
      }
      if (this.age <= 68) {
         double d = (length - 1.0) * (this.age - 58) / 10.0;
         this.place(sx + this.way.x * d, 0, sz + this.way.z * d);
         for (ServerPlayer player : this.hunters(6.0)) {
            double px = this.stage.x(player.getX()) - sx, pz = this.stage.z(player.getZ()) - sz, f = px * this.way.x + pz * this.way.z, side = Math.abs(px * -this.way.z + pz * this.way.x);
            if (f > d - 2.0 && f < d + 2.4 && side < 1.8 && Math.abs(player.getY() - this.getY()) < 2.5 && this.struck.add(player.getUUID())) {
               boolean parried = Floor05Dead.guarding(player);
               if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(cross ? 0.6F : 1.0F))) {
                  Fight.throwBack(player, player.getX() - this.way.x, player.getZ() - this.way.z, Fight.blocks(this), 0.35);
               } else if (parried) {
                  // hands met by steel: they stop where they are
                  this.inside(false);
                  this.act(REEL);
                  this.age = -16;
                  return;
               }
            }
         }
         return;
      }
      this.inside(false);
      if (this.age >= (cross ? 80 : 86)) {
         this.done(cross ? 6 : 14);
      }
   }

   // ---------------------------------------------------------------- the rest of the second phase

   private void empty(ServerLevel level, ServerPlayer hunter) {
      Floor05Room room = this.room();
      if (this.age == 2) {
         this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 1.6F, 0.5F);
      }
      if (this.age == 8 && room != null && hunter != null) {
         int circles = this.stage.hunters().size() > 2 ? 6 : 4, living = room.mayCall() ? this.random.nextInt(circles) : -1;
         ServerPlayer wanted = room.wanted(hunter);
         double cx = this.stage.x(wanted.getX()), cz = this.stage.z(wanted.getZ()), turn = this.random.nextDouble() * Math.PI * 2;
         for (int i = 0; i < circles; i++) {
            double a = turn + Math.PI * 2 * i / Math.max(1, circles - 1), d = i == 0 ? 0 : 5.0 + this.random.nextDouble() * 2.0, x = cx + Math.cos(a) * d, z = cz + Math.sin(a) * d, r = Math.hypot(x, z);
            double most = Floor05Tower.angle(x, z) > 245 && Floor05Tower.angle(x, z) < 335 ? 32.0 : 37.0;
            if (r > most) {
               x *= most / r;
               z *= most / r;
            }
            if (Math.abs(x) < 2.4 && z > -11.4 && z < -3.6) {
               x += x < 0 ? -3 : 3;
            }
            Vec3 at = this.stage.world(x, 0, z);
            this.mark(at.x, at.y, at.z, 2.4, 26, 0.7F, Floor05.WARNING, () -> level.playSound(null, at.x, at.y, at.z, SoundEvents.WOOL_FALL, net.minecraft.sounds.SoundSource.HOSTILE, 2.4F, 0.5F));
            room.pour(x, z, i == living, 26);
         }
      }
      if (this.age >= 26) {
         this.done(10);
      }
   }

   private void filing(ServerLevel level, ServerPlayer hunter) {
      Floor05Room room = this.room();
      if (this.age == 1) {
         this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 2.0F, 0.6F);
         this.sound(SoundEvents.BEACON_POWER_SELECT, 1.0F, 0.6F);
         if (this.stage != null) {
            // the nearest hour's drawer runs open and waits
            double t = this.nearestRunner(this.stage.x(this.getX()), this.stage.z(this.getZ()), -999);
            this.front = this.stage.prop("long", Floor05Tower.x(t, Floor05Room.EDGE), 0, Floor05Tower.z(t, Floor05Room.EDGE), Floor05Tower.inward(t), Floor05Room.BED + 40);
            this.front.passing(26);
         }
      }
      if (this.age < 22) {
         this.look(room == null || hunter == null ? hunter : room.wanted(hunter), 7.0F);
         if (this.age % 3 == 0) {
            circle(level, this.ahead(2.0).x, this.getY() + 0.15, this.ahead(2.0).z, 2.2, Floor05.WARNING, 22);
         }
      }
      if (this.age == 24) {
         boolean caught = false;
         for (ServerPlayer player : this.hunters(6.0)) {
            if (!caught && flat(this.getX(), this.getZ(), player) <= 4.3 && this.off(player) <= 65.0F && Math.abs(player.getY() - this.getY()) < 2.5) {
               boolean parried = Floor05Dead.guarding(player);
               if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.4F)) && player.isAlive() && room != null) {
                  this.bedAt = room.file(player);
                  caught = true;
               } else if (parried) {
                  this.act(REEL);
                  this.age = -16;
                  return;
               }
            }
         }
         if (!caught) {
            this.sound(SoundEvents.PLAYER_ATTACK_NODAMAGE, 1.6F, 0.5F);
         }
      }
      if (this.age > 24) {
         if (room == null || room.busy() < 0 || this.age > 150) {
            if (this.age >= 44) {
               this.done(16);
            }
            return;
         }
         // a hand on the front, and the next tag punched
         double t = this.bedAt == 180 ? 174 : this.bedAt;
         Vec3 at = this.stage.world(Floor05Tower.x(t, 36), 0, Floor05Tower.z(t, 36)), wall = this.stage.world(Floor05Tower.x(t, 41), 0, Floor05Tower.z(t, 41));
         if (this.position().distanceToSqr(at) > 2.5) {
            if (this.age % 8 == 0) {
               this.getNavigation().moveTo(at.x, at.y, at.z, 1.8);
            }
         } else {
            this.getNavigation().stop();
            this.face(wall.x, wall.z, 14.0F);
            if (this.age % 24 == 0) {
               this.sound(SoundEvents.ANVIL_USE, 1.4F, 1.4F);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the moment

   private void moment(ServerLevel level) {
      Floor05Room room = this.room();
      int t = this.age;
      if (t == 1) {
         if (room != null) {
            room.drawersHome();
         }
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.6F);
      }
      if (t == 7) {
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.5F);
      }
      if (t == SET) {
         this.form(UNLOADED);
         Vec3 at = this.ahead(-1.5);
         if (room != null) {
            room.setCabinet(this.stage.x(at.x), this.stage.z(at.z), this.getYRot());
         }
      }
      if (room != null) {
         if (t == 40) {
            room.hall(Floor05Room.SPIRAL + Floor05Room.GATE);
            this.stage.sound(SoundEvents.CHAIN_STEP, 0, Floor05Tower.KING, -38, 6.0F, 0.6F);
         }
         if (t == 52) {
            this.stage.sound(SoundEvents.BARREL_OPEN, 0, Floor05Tower.KING, -38, 6.0F, 0.4F);
         }
         if (t >= 64 && t < 104) {
            // the opening runs down round the wall; the ear follows it
            double f = (t - 64) / 40.0, a = 180 + f * 4 * 360;
            this.stage.sound(SoundEvents.BARREL_OPEN, Floor05Tower.x(a, 32), Floor05Tower.WAVE[(int)(f * 4)], Floor05Tower.z(a, 32), 3.0F, 1.2F - (float)f * 0.7F);
         }
         if (t == 104) {
            this.stage.sound(SoundEvents.ANVIL_LAND, 0, 4, 34, 3.0F, 0.5F);
         }
         if (t == 116) {
            this.stage.sound(SoundEvents.WARDEN_SONIC_CHARGE, 0, 12, 0, 4.0F, 0.5F);
            this.stage.sound(SoundEvents.IRON_DOOR_CLOSE, 0, 12, 0, 5.0F, 0.5F);
         }
      }
      if (t >= 140) {
         this.again[SLIP] = this.tickCount + 280;
         this.again[EMPTY] = this.tickCount + 120;
         if (this.stage == null) {
            this.done(10);
         } else {
            this.act(SLIP);
         }
      }
   }

   // ---------------------------------------------------------------- and the end

   @Override
   public void die(DamageSource source) {
      boolean first = !this.dead && !this.isRemoved() && !this.level().isClientSide;
      super.die(source);
      if (first) {
         this.clearFloor();
         this.letGo();
         this.inside(false);
         if (this.front != null) {
            this.front.discard();
            this.front = null;
         }
         if (this.room() != null) {
            this.room().keeperFell();
         }
      }
   }

   /** They sink down, a drawer comes, they lie in it, and it shuts. */
   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (!(this.level() instanceof ServerLevel)) {
         return;
      }
      Floor05Room room = this.room();
      this.setDeltaMovement(Vec3.ZERO);
      if (room != null) {
         int t = this.deathTime;
         if (t == 1) {
            this.from = new Vec3(this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()));
            this.bedAt = this.nearestRunner(this.from.x, this.from.z, -999);
            this.noPhysics = true;
            this.setNoGravity(true);
            this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.7F);
         }
         if (t == 14) {
            this.front = room.bed(this.bedAt);
         }
         // to the foot of the tray, then in with it
         double lie = 33.6, r = t < 96 ? lie : lie + (t - 96) / 14.0 * 8.0;
         double tx = Floor05Tower.x(this.bedAt, Math.min(r, 41.6)), tz = Floor05Tower.z(this.bedAt, Math.min(r, 41.6)), f = Math.clamp((t - 16) / 36.0, 0.0, 1.0);
         f = f * f * (3 - 2 * f);
         this.place(this.from.x + (tx - this.from.x) * f, this.from.y * (1 - f), this.from.z + (tz - this.from.z) * f);
         Vec3 wall = this.stage.world(t < 50 ? tx : 0, 0, t < 50 ? tz : 0);
         if (t > 14) {
            this.face(wall.x, wall.z, 12.0F);
         }
         if (t == 96) {
            this.stage.sound(SoundEvents.PISTON_CONTRACT, tx, 1, tz, 1.4F, 0.4F);
         }
         if (t == 112) {
            this.flag(INSIDE, true);
            this.stage.sound(SoundEvents.BARREL_CLOSE, tx, 1, tz, 2.6F, 0.4F);
            if (this.front != null) {
               this.front.passing(4);
               this.front = null;
            }
            room.filedThemself(this.bedAt);
         }
      }
      if (this.deathTime >= this.dying()) {
         this.remove(RemovalReason.KILLED);
      }
   }
}
