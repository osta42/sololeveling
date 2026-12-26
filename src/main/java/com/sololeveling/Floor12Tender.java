package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The nurse who still tends the empty beds: twenty-six blocks long, under the ice. She swims below, knocks three times at
 * the pane under a hunter, comes up through it and leans on the ice, and goes down again. Whoever stands back has a slab of
 * ice thrown at them, and is the one she swims to next.
 */
public final class Floor12Tender extends Floor12Mob {
   public static final int COMES = FIRST, SWIM = FIRST + 1, WAIT = FIRST + 2, KNOCK = FIRST + 3, RISE = FIRST + 4, HAND = FIRST + 5, SMOOTH = FIRST + 6, TAKE = FIRST + 7, FOLD = FIRST + 8, HELD = FIRST + 9, SLAB = FIRST + 10;
   /** Forms: out of the ice, and under it. */
   public static final int UP = 1, BELOW = 2;
   /** The ticks she strikes the ice at. */
   public static final int[] KNOCKS = {20, 32, 44};
   /** Flags for her art: the sweep goes to her left; she holds someone by the hand. */
   public static final int LEFT = 0, HOLDS = 1, RUSH = 2;
   /** The slab leaves her hands at. */
   public static final int THROWS = 28;
   private static final double SLAB_WIDE = 2.4;
   static final double DEPTH = -5.2;
   private static final EntityDataAccessor<Float> AIM_X = SynchedEntityData.defineId(Floor12Tender.class, EntityDataSerializers.FLOAT), AIM_Z = SynchedEntityData.defineId(Floor12Tender.class, EntityDataSerializers.FLOAT);
   private int pane = -1, second = -1, smooths = 60, takes = 120, slabs = 50, up, swum, wait;
   private float cameUp, before;
   private double bx, bz;
   private boolean parriedOnce;
   private ServerPlayer taken;
   /** Whom she swims to. */
   private ServerPlayer quarry;
   /** Client only: where her head has been, newest first at {@link #head}. */
   private final double[][] trail = new double[96][];
   private int head = -1;

   public Floor12Tender(EntityType<? extends Floor12Tender> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(AIM_X, 0.0F).define(AIM_Z, 0.0F);
   }

   public boolean below() {
      return this.form() == BELOW;
   }

   @Override
   public String shape() {
      return this.below() ? "below" : "tender";
   }

   /** For pictures: out of the ice for what she does out of it. */
   @Override
   public void show(int act) {
      boolean down = act < RISE;
      this.form(down ? BELOW : UP);
      this.setPos(this.getX(), this.wy(down ? DEPTH : 0), this.getZ());
      super.show(act);
   }

   /** Where the hand goes, from her own place. */
   public float aimX() {
      return this.entityData.get(AIM_X);
   }

   public float aimZ() {
      return this.entityData.get(AIM_Z);
   }

   private void aim(double x, double z) {
      this.entityData.set(AIM_X, (float)(x - this.getX()));
      this.entityData.set(AIM_Z, (float)(z - this.getZ()));
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return this.below() ? EntityDimensions.fixed(1.0F, 0.6F) : super.getDefaultDimensions(pose);
   }

   // ---------------------------------------------------------------- her length

   @Override
   public void tick() {
      super.tick();
      if (this.level().isClientSide) {
         this.head = (this.head + 1) % this.trail.length;
         this.trail[this.head] = new double[] {this.getX(), this.getY(), this.getZ()};
      }
   }

   /** The place her body passes this far behind the head, along the way she has swum. Straight on where nothing is known. */
   public Vec3 behind(double far, float partial) {
      Vec3 last = this.getPosition(partial);
      double left = far;
      double a = Math.toRadians(this.yBodyRot);
      Vec3 way = new Vec3(Math.sin(a), 0, -Math.cos(a));
      for (int i = 0; i < this.trail.length && this.head >= 0; i++) {
         double[] t = this.trail[Math.floorMod(this.head - i, this.trail.length)];
         if (t == null) {
            break;
         }
         Vec3 p = new Vec3(t[0], t[1], t[2]);
         double d = p.distanceTo(last);
         if (d < 0.02) {
            continue;
         }
         if (d > 6) {
            break;
         }
         if (d >= left) {
            return last.add(p.subtract(last).scale(left / d));
         }
         way = p.subtract(last).scale(1 / d);
         left -= d;
         last = p;
      }
      // she does not stand on her tail: what is not known lies level
      return last.add(new Vec3(way.x, way.y * 0.2, way.z).normalize().scale(left));
   }

   @Override
   public AABB getBoundingBoxForCulling() {
      return this.getBoundingBox().inflate(28.0);
   }

   // ---------------------------------------------------------------- what can be done to her

   @Override
   protected boolean aloft() {
      return true;
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && !this.below() && this.act() != RISE && this.act() != FOLD;
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return super.untouched(source) || this.below();
   }

   @Override
   protected float open() {
      return this.act() == HELD ? 1.25F : 1.0F;
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public boolean isPickable() {
      return !this.below() && super.isPickable();
   }

   /** Under the ice, or on her way through it, she strikes at nobody behind her. */
   @Override
   protected boolean kicks() {
      return super.kicks() && !this.below() && this.act() != RISE && this.act() != FOLD;
   }

   /** She knows the room: nothing it does hurts her. */
   @Override
   public boolean canBeAffected(MobEffectInstance effect) {
      return false;
   }

   @Override
   protected void act(int act) {
      if (this.taken != null && act != TAKE) {
         this.letGo();
      }
      if (act != SWIM) {
         this.flag(RUSH, false);
      }
      super.act(act);
   }

   private void letGo() {
      if (this.taken != null) {
         this.taken.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
         this.taken = null;
      }
      this.flag(HOLDS, false);
   }

   // ---------------------------------------------------------------- her own clock

   /** She comes: from the south end of the ward up the aisle, to under this hunter. */
   void comes() {
      this.form(BELOW);
      this.act(COMES);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0;
      if (this.stage == null || !this.isAlive()) {
         return;
      }
      if (!this.below() && this.pane >= 0) {
         this.ice().keep(this.pane, true);
      }
      this.smooths--;
      this.takes--;
      this.slabs--;
      if (this.up > 0) {
         this.up--;
      }
   }

   private boolean onIce(ServerPlayer one) {
      return Floor12Ice.kind(this.stage.x(one.getX()), this.stage.z(one.getZ())) != Floor12Ice.LAND;
   }

   /** The one who stands farthest from her within fifty blocks, and not the same as last time if there is another. */
   private ServerPlayer farthest() {
      ServerPlayer best = null;
      double most = -1;
      java.util.List<ServerPlayer> all = this.hunters(50);
      all.removeIf(one -> !this.onIce(one));
      for (ServerPlayer one : all) {
         double d = flat(this.getX(), this.getZ(), one);
         if (d > most && (one != this.quarry || all.size() == 1)) {
            most = d;
            best = one;
         }
      }
      return best;
   }

   private ServerPlayer prey() {
      ServerPlayer mine = this.quarry;
      if (mine != null && Fight.fair(mine) && !mine.hasDisconnected() && mine.level() == this.level() && this.onIce(mine) && mine.distanceToSqr(this) < 160 * 160) {
         return mine;
      }
      ServerPlayer best = null;
      double least = 1e9;
      for (ServerPlayer one : this.hunters(160)) {
         double x = this.stage.x(one.getX()), z = this.stage.z(one.getZ()), d = Math.hypot(x - this.fx(), z - this.fz());
         if (Floor12Ice.kind(x, z) != Floor12Ice.LAND && d < least) {
            least = d;
            best = one;
         }
      }
      return best;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.below()) {
         this.swim();
         return;
      }
      this.face(hunter.getX(), hunter.getZ(), 4);
      if (this.pane < 0) {
         // stood here for a picture
         return;
      }
      if (this.up <= 0 || this.getHealth() < this.cameUp - this.getMaxHealth() * 0.2F) {
         this.act(FOLD);
         return;
      }
      ServerPlayer far = this.gap > 0 || this.slabs > 0 ? null : this.standsBack();
      if (far != null) {
         this.prey(far);
         this.act(SLAB);
         return;
      }
      if (distance > 11.5) {
         this.up -= 3;
         return;
      }
      if (this.gap > 0) {
         return;
      }
      if (this.takes <= 0 && distance > 3.6 && distance < 9.4 && Math.abs(hunter.getY() - this.wy(0)) < 1.6) {
         this.act(TAKE);
      } else if (this.smooths <= 0 && distance > 2.8 && distance < 9.2) {
         this.act(SMOOTH);
      } else if (distance < 10.6) {
         this.act(HAND);
      }
   }

   /** Someone who thinks they are out of her reach. */
   private ServerPlayer standsBack() {
      ServerPlayer best = null;
      double most = 9.8;
      for (ServerPlayer one : this.hunters(32)) {
         double d = flat(this.getX(), this.getZ(), one);
         if (d > most && this.onIce(one)) {
            most = d;
            best = one;
         }
      }
      return best;
   }

   private void swim() {
      this.quarry = this.farthest();
      this.swum = 0;
      this.bx = this.getX();
      this.bz = this.getZ();
      this.act(SWIM);
   }

   /** Moves her head on toward a place under the ice, never turning sharply. */
   private void toward(double x, double z, double y, double speed) {
      double dx = x - this.fx(), dz = z - this.fz(), d = Math.hypot(dx, dz);
      // round the shaft of the stair
      double sx = this.fx() - Floor12Ice.STAIR_X, sz = this.fz() - Floor12Ice.STAIR_Z, s = Math.hypot(sx, sz);
      double push = s < 9 ? (9 - s) * 0.5 : 0;
      if (d > 0.05) {
         this.face(this.getX() + dx / d + sx / Math.max(s, 0.1) * push, this.getZ() + dz / d + sz / Math.max(s, 0.1) * push, this.swum > 240 ? 180 : (float)Math.max(d < 6 ? 20 : 7, Math.toDegrees(speed / (0.4 * Math.max(d, 1)))));
      }
      double go = Math.min(speed, d);
      Vec3 on = this.ahead(go);
      if (d < 4) {
         // the last of it straight, or she would circle it
         on = new Vec3(this.getX() + dx / Math.max(d, 0.01) * go, 0, this.getZ() + dz / Math.max(d, 0.01) * go);
      }
      this.setPos(on.x, Mth.lerp(0.12, this.getY(), this.wy(y)), on.z);
   }

   /** The black pane she will come up through: under a hunter, else the nearest; where none is left a scar goes clear first. */
   private int choose(double x, double z) {
      int best = -1, scar = -1;
      double least = 1e9, scarred = 1e9;
      for (int p = 0; p < Floor12Ice.PANES; p++) {
         if (!Floor12Ice.BREAKS[p] || Floor12Ice.DEEP[p] < 1) {
            continue;
         }
         double d = Floor12Ice.pane(x, z) == p ? 0 : Math.hypot(Floor12Ice.MID_X[p] - x, Floor12Ice.MID_Z[p] - z) + (Floor12Ice.DEEP[p] < 2 ? 1.5 : 0);
         if (d < least && this.ice().canGo(p, true)) {
            least = d;
            best = p;
         }
         if (d < scarred && this.ice().step(p) == Floor12Ice.SCAR) {
            scarred = d;
            scar = p;
         }
      }
      if (scar >= 0 && (best < 0 || least > 9 && scarred < least - 2)) {
         this.ice().clear(scar);
         this.wait = 60;
         return scar;
      }
      this.wait = 0;
      return best;
   }

   private void claim(int p) {
      this.pane = p;
      this.ice().keep(p, true);
   }

   private double paneX() {
      return this.wx(Floor12Ice.MID_X[this.pane]);
   }

   private double paneZ() {
      return this.wz(Floor12Ice.MID_Z[this.pane]);
   }

   @Override
   protected void play(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case COMES -> this.coming();
         case SWIM -> this.swimming();
         case WAIT -> this.waiting();
         case KNOCK -> this.knocking(level);
         case RISE -> {
            if (this.age == 1) {
               this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.8F, 0.6F);
               this.sound(SoundEvents.WET_SPONGE_PLACE, 2.0F, 0.6F);
               level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.wy(0.2), this.getZ(), 90, 1.4, 0.4, 1.4, 0.4);
            }
            if (this.age >= 18) {
               this.done(12);
            }
         }
         case HAND -> this.hand(level, hunter);
         case SMOOTH -> this.smooth(level, hunter);
         case SLAB -> this.slab(hunter);
         case TAKE -> this.take(level, hunter);
         case HELD -> {
            if (this.age >= 60) {
               this.done(20);
            }
         }
         case FOLD -> {
            if (this.age == 1) {
               this.sound(SoundEvents.WET_SPONGE_PLACE, 1.8F, 0.5F);
            }
            if (this.age >= 16) {
               this.ice().keep(this.pane, false);
               this.pane = -1;
               this.form(BELOW);
               this.setPos(this.getX(), this.wy(-3), this.getZ());
               this.swim();
            }
         }
         default -> this.done(10);
      }
   }

   // ---------------------------------------------------------------- under the ice

   private void coming() {
      ServerPlayer hunter = this.prey();
      double hx = hunter == null ? 0 : Math.clamp(this.stage.x(hunter.getX()), -14, 14), hz = hunter == null ? -12 : Math.clamp(this.stage.z(hunter.getZ()), -34, 20);
      double t = Math.min(1, this.age / 122.0), on = t * t * (3 - 2 * t), side = Math.sin(this.age * 0.05) * 1.1 * (1 - on);
      double x = hx * Math.max(0, (t - 0.6) / 0.4) + side, z = 50 + (hz - 50) * on, dx = this.wx(x) - this.getX(), dz = this.wz(z) - this.getZ();
      if (Math.hypot(dx, dz) > 0.05) {
         this.face(this.getX() + dx, this.getZ() + dz, 9);
      }
      this.setPos(Mth.lerp(0.3, this.getX(), this.wx(x)), Mth.lerp(0.2, this.getY(), this.wy(DEPTH - 1.6 + 1.2 * on)), Mth.lerp(0.3, this.getZ(), this.wz(z)));
      if (this.age == 196) {
         this.claim(this.choose(hx, hz));
         this.act(KNOCK);
      }
   }

   private void swimming() {
      ServerPlayer hunter = this.prey();
      if (hunter == null) {
         // everyone is on the Landing: she goes her rounds
         double a = this.tickCount * 0.02;
         this.toward(Math.cos(a) * 12, -10 + Math.sin(a) * 24, DEPTH, 0.4);
         return;
      }
      this.swum++;
      // once she has made up her mind she lays her arms back and shoots along under the sheet of ice
      boolean rush = this.swum >= 60 && this.pane >= 0;
      this.flag(RUSH, rush);
      double speed = rush ? Math.min(1.15, 0.6 + (this.swum - 60) * 0.03) : 0.45;
      if (this.swum % 3 == 0 && Floor12Ice.lake(this.fx(), this.fz())) {
         circle((ServerLevel)this.level(), this.getX(), this.wy(0.12), this.getZ(), rush ? 1.7 : 1.1, 0xDCECF6, rush ? 12 : 7);
      }
      if (this.swum < 60 || this.pane < 0) {
         double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
         // not straight there: her whole length passes before the lamps
         double a = this.swum * 0.07 + this.getId();
         this.toward(hx + Math.cos(a) * 7, hz + Math.sin(a) * 7, DEPTH, speed);
         if (this.swum >= 60) {
            int p = this.choose(hx, hz);
            if (p >= 0) {
               this.claim(p);
            }
         }
         return;
      }
      double px = Floor12Ice.MID_X[this.pane], pz = Floor12Ice.MID_Z[this.pane];
      this.toward(px, pz, DEPTH + 0.6, speed);
      if (Math.hypot(px - this.fx(), pz - this.fz()) < 2.6) {
         this.act(this.wait > 0 ? WAIT : KNOCK);
      }
   }

   /** Under a pane, a hand on the ice: until it is clear, or until someone is there again. */
   private void waiting() {
      if (this.pane < 0) {
         this.swim();
         return;
      }
      this.toward(Floor12Ice.MID_X[this.pane], Floor12Ice.MID_Z[this.pane], -3.1, 0.12);
      if (this.age % 20 == 1 && this.wait > 0) {
         this.sound(SoundEvents.FIRE_EXTINGUISH, 0.6F, 0.5F);
      }
      if (this.wait > 0) {
         this.wait--;
      } else if (this.prey() != null) {
         this.act(KNOCK);
      }
   }

   private void knocking(ServerLevel level) {
      if (this.pane < 0) {
         // stood here for a picture
         this.claim(Floor12Ice.nearestPane(this.fx(), this.fz()));
         this.form(BELOW);
         this.setPos(this.paneX(), this.wy(-3.1), this.paneZ());
      }
      if (this.age < 16 && this.prey() == null && this.group() != 9) {
         this.act(WAIT);
         return;
      }
      this.toward(Floor12Ice.MID_X[this.pane], Floor12Ice.MID_Z[this.pane], -3.1, 0.2);
      if (this.age == 8) {
         this.sound(SoundEvents.WET_SPONGE_PLACE, 1.4F, 0.6F);
      }
      if (this.age == 1) {
         this.second = -1;
         if (this.getHealth() < this.getMaxHealth() / 3) {
            this.other();
         }
      }
      for (int i = 0; i < 3; i++) {
         if (this.age == KNOCKS[i]) {
            this.level().playSound(null, this.paneX(), this.wy(0), this.paneZ(), SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, net.minecraft.sounds.SoundSource.HOSTILE, 1.8F, 0.5F);
            this.level().playSound(null, this.paneX(), this.wy(0), this.paneZ(), SoundEvents.GLASS_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.5F);
            Fx.ring(level, this.paneX(), this.wy(0.1), this.paneZ(), 0xDCECF6);
            if (i < 2) {
               this.ice().crack(this.pane);
               this.ice().crack(this.second);
            } else if (!this.ice().go(this.pane, true)) {
               // something else broke beside it meanwhile: she looks for another
               this.ice().keep(this.pane, false);
               this.pane = -1;
               this.swim();
               return;
            }
         }
      }
      if (this.age > KNOCKS[2] && this.ice().step(this.pane) == Floor12Ice.OPEN) {
         for (ServerPlayer one : this.hunters(12)) {
            if (Floor12Ice.pane(this.stage.x(one.getX()), this.stage.z(one.getZ())) == this.pane && Math.abs(one.getY() - this.wy(0)) < 1.6) {
               this.burnt(one, 0.8F);
            }
         }
         this.form(UP);
         this.setPos(this.paneX(), this.wy(0), this.paneZ());
         ServerPlayer hunter = this.prey();
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 360);
         }
         this.slabs = Math.max(this.slabs, 40);
         this.up = 260;
         this.cameUp = this.getHealth();
         this.act(RISE);
      } else if (this.age > KNOCKS[2] + 50) {
         this.ice().keep(this.pane, false);
         this.pane = -1;
         this.swim();
      }
   }

   /** Her other hand knocks somewhere else, and only waves. */
   private void other() {
      ServerPlayer hunter = this.prey();
      if (hunter == null) {
         return;
      }
      double x = this.stage.x(hunter.getX()), z = this.stage.z(hunter.getZ()), least = 1e9;
      for (int p = 0; p < Floor12Ice.PANES; p++) {
         double d = Math.hypot(Floor12Ice.MID_X[p] - x, Floor12Ice.MID_Z[p] - z);
         if (p != this.pane && Floor12Ice.BREAKS[p] && d < least && d < 14 && this.ice().step(p) == Floor12Ice.SOUND) {
            least = d;
            this.second = p;
         }
      }
      if (this.second >= 0) {
         this.stage.prop("hand", Floor12Ice.MID_X[this.second], -1.1, Floor12Ice.MID_Z[this.second], this.random.nextInt(360), 1).passing(92);
      }
   }

   // ---------------------------------------------------------------- out of it

   private void hand(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         Vec3 there = hunter == null ? this.ahead(4.5) : hunter.position();
         double dx = there.x - this.getX(), dz = there.z - this.getZ(), d = Math.max(0.1, Math.hypot(dx, dz)), far = Math.clamp(d, 2.8, 9.8);
         this.bx = this.getX() + dx / d * far;
         this.bz = this.getZ() + dz / d * far;
         this.aim(this.bx, this.bz);
         this.sound(SoundEvents.WET_SPONGE_STEP, 1.6F, 0.6F);
         double x = this.bx, z = this.bz;
         this.mark(x, this.groundAt(x, z), z, 2.0, 20, 1.4F, ORANGE, () -> this.lands(x, z));
      }
      this.face(this.bx, this.bz, 5);
      if (this.age >= 46) {
         this.done(24);
      }
   }

   /** The hand lies there for a second, and it counts as her. */
   private void lands(double x, double z) {
      this.level().playSound(null, x, this.wy(0), z, SoundEvents.WET_SPONGE_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.6F);
      this.level().playSound(null, x, this.wy(0), z, SoundEvents.GLASS_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
      double fx = this.stage.x(x), fz = this.stage.z(z);
      this.palm(fx, fz, 20);
   }

   private void palm(double fx, double fz, int ticks) {
      this.stage.prop("print", fx, Floor12Ice.ground(fx, fz) + 0.01, fz, this.getYRot(), 0, 2.2F, 0.9F, (print, hunter) -> {
         if (this.isAlive()) {
            this.invulnerableTime = 0;
            this.hurt(this.damageSources().playerAttack(hunter), (float)hunter.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
         }
      }).passing(ticks);
   }

   /** She breaks a slab from the rim of her hole, lifts it over her cap with both hands, and throws it. */
   private void slab(ServerPlayer hunter) {
      if (this.age == 1) {
         this.slabs = 130;
         this.bx = this.bz = Double.NaN;
         this.sound(SoundEvents.WET_SPONGE_STEP, 1.8F, 0.5F);
      }
      if (this.age == 7) {
         this.sound(SoundEvents.GLASS_BREAK, 1.8F, 0.5F);
         this.sound(SoundEvents.GLASS_HIT, 2.0F, 0.5F);
      }
      if (this.age < 14) {
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 9);
         }
         return;
      }
      if (this.age == 14) {
         Vec3 there = hunter == null ? this.ahead(13) : hunter.position();
         double dx = there.x - this.getX(), dz = there.z - this.getZ(), d = Math.max(0.1, Math.hypot(dx, dz)), far = Math.clamp(d, 5, 32);
         this.bx = this.getX() + dx / d * far;
         this.bz = this.getZ() + dz / d * far;
         int flies = (int)Math.ceil(Math.max(6, (far - 2.2) / 1.1));
         this.markExactly(this.bx, this.groundAt(this.bx, this.bz), this.bz, SLAB_WIDE, THROWS - 14 + flies, 0, ORANGE, null);
      }
      if (this.age <= THROWS && !Double.isNaN(this.bx)) {
         this.face(this.bx, this.bz, 9);
      }
      if (this.age == THROWS && !Double.isNaN(this.bx)) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 1.8F, 0.5F);
         Vec3 from = this.ahead(2.2);
         Hurled thrown = Fight.hurl(this, new Vec3(from.x, this.wy(6.2), from.z), new Vec3(this.bx, this.groundAt(this.bx, this.bz), this.bz), FloorBlocks.PALE_ICE.get().defaultBlockState(), 2.2F, this.power(1.3F), SLAB_WIDE,
            Wounds.Kind.FROST);
         thrown.landed = at -> {
            if (this.stage != null) {
               this.ice().crack(Floor12Ice.pane(this.stage.x(at.x), this.stage.z(at.z)));
            }
         };
      }
      if (this.age >= 50) {
         this.done(26);
      }
   }

   private void smooth(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.smooths = 130;
         this.flag(LEFT, this.random.nextBoolean());
         this.sound(SoundEvents.WOOL_BREAK, 1.8F, 0.5F);
      }
      if (this.age < 14 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 4);
      }
      if (this.age == 20) {
         this.sound(SoundEvents.BREEZE_SLIDE, 1.6F, 0.6F);
      }
      // the arm needs six ticks from side to side: it strikes each where it has come to
      if (this.age >= 22 && this.age <= 28) {
         double t = (this.age - 22) / 6.0, side = this.flag(LEFT) ? 1 : -1, at = side * (100 - 200 * t);
         for (ServerPlayer one : this.hunters(12)) {
            double d = flat(this.getX(), this.getZ(), one);
            Vec3 b = this.before(one);
            double a = Math.toDegrees(Math.atan2(b.z, b.x));
            if (d > 3.0 && d <= 9.3 && Math.abs(a) <= 100 && Math.abs(a - at) <= 24 && Math.abs(one.getY() - this.wy(0)) < 1.8 && this.blow(one, 1.4F, Fight.blocks(this)) == 2 && this.caught()) {
               return;
            }
         }
      }
      if (this.age >= 42) {
         this.done(40);
      }
   }

   /** The first clean parry holds her where she is. */
   private boolean caught() {
      if (this.parriedOnce) {
         return false;
      }
      this.parriedOnce = true;
      this.up = Math.max(this.up, 90);
      this.sound(SoundEvents.WET_SPONGE_PLACE, 2.0F, 0.4F);
      this.act(HELD);
      return true;
   }

   private void take(ServerLevel level, ServerPlayer hunter) {
      if (this.taken == null && this.age <= 18) {
         if (this.age == 1) {
            this.takes = 210;
            this.sound(SoundEvents.WET_SPONGE_STEP, 1.6F, 0.4F);
         }
         if (this.age < 10 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 6);
         }
         Vec3 at = this.ahead(2.5 + 6.5 * Math.min(1, this.age / 14.0));
         this.aim(at.x, at.z);
         if (this.age == 18) {
            ServerPlayer near = null;
            for (ServerPlayer one : this.hunters(12)) {
               Vec3 b = this.before(one);
               if (b.x > 1 && b.x <= 9.4 && Math.abs(b.z) < 1.1 && Math.abs(one.getY() - this.wy(0)) < 1.6 && (near == null || flat(this.getX(), this.getZ(), one) < flat(this.getX(), this.getZ(), near))) {
                  near = one;
               }
            }
            this.sound(SoundEvents.WET_SPONGE_PLACE, 1.6F, 0.7F);
            int hit = near == null ? 0 : this.blow(near, 0.5F, 0);
            if (hit == 2 && this.caught()) {
               return;
            }
            if (hit != 1 || !near.isAlive()) {
               this.done(60);
               return;
            }
            this.taken = near;
            this.before = this.getHealth();
            this.flag(HOLDS, true);
            this.palm(this.stage.x(near.getX()), this.stage.z(near.getZ()), 3);
         }
         return;
      }
      ServerPlayer one = this.taken;
      double d = one == null ? 0 : flat(this.getX(), this.getZ(), one);
      if (one == null || !one.isAlive() || one.isRemoved() || one.level() != this.level() || d > 11 || one.getY() < this.wy(-0.7) || this.age > 170 || this.getHealth() <= this.before - this.getMaxHealth() * 0.03F) {
         this.letGo();
         this.done(50);
         return;
      }
      // led by the hand to the hole, at the pace one leads a patient
      double dx = (this.getX() - one.getX()) / Math.max(d, 0.1), dz = (this.getZ() - one.getZ()) / Math.max(d, 0.1);
      one.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 5, false, false));
      one.setDeltaMovement(dx * 0.06 / 0.6, Math.min(0, one.getDeltaMovement().y), dz * 0.06 / 0.6);
      one.hurtMarked = true;
      this.aim(one.getX(), one.getZ());
      this.face(one.getX(), one.getZ(), 5);
      if (this.age % 10 == 0) {
         // the wrist can be struck
         this.palm(this.stage.x(one.getX() + dx * 1.1), this.stage.z(one.getZ() + dz * 1.1), 11);
      }
   }

   // ---------------------------------------------------------------- the end

   @Override
   protected int dying() {
      return 50;
   }

   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (!this.level().isClientSide && this.stage != null) {
         this.clearFloor();
         this.letGo();
         this.fight().tenderDown(this.pane, this.fx(), this.fz());
      }
   }

   @Override
   protected void tickDeath() {
      this.setDeltaMovement(Vec3.ZERO);
      super.tickDeath();
   }
}
