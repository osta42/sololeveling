package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Those who hold floor 2 (docs/floors/02-long-ward.md, section 6). The first number of an attack's times is its warning. */
public final class Floor02Mobs {
   private Floor02Mobs() {
   }

   /** What the four share: warnings on the floor, blows that know when they were parried, reeling, and a way out when stuck. */
   abstract static class Patient extends FloorMob {
      public static final int DAZED = 40;
      private int daze, stuck;
      private double wasX, wasZ;
      /** Somebody turned the last blow aside. */
      protected boolean parried;
      /** Warnings of the attack going on: they go if it is broken off before it lets fly. */
      private final List<FloorProp> laid = new ArrayList<>();
      private int laidFor;
      /** Which way round a hunter it goes. */
      private int round = this.getId() % 2 == 0 ? 1 : -1;

      Patient(EntityType<? extends FloorMob> type, Level level) {
         super(type, level);
      }

      final Floor02Fight fight() {
         return Floor02Fight.of(this.stage);
      }

      /** Lays a warning down for some ticks: its colour in the lowest two bits, how long it lasts above them. */
      final FloorProp warn(String shape, Vec3 at, float yaw, float size, int colour, int ticks) {
         return FloorProp.place((ServerLevel)this.level(), "f02/" + shape, at.x, at.y + 0.02, at.z, yaw, size, colour | ticks << 2).passing(ticks + 2);
      }

      /** As {@link #warn}, taken up again if the attack is broken off before {@link #loose}. */
      final FloorProp lay(String shape, Vec3 at, float yaw, float size, int colour, int ticks) {
         FloorProp prop = this.warn(shape, at, yaw, size, colour, ticks);
         this.laid.add(prop);
         this.laidFor = this.act();
         return prop;
      }

      /** It has let fly: what it warned of will come now. */
      final void loose() {
         this.laid.clear();
      }

      final void unlay() {
         this.laid.forEach(FloorProp::discard);
         this.laid.clear();
      }

      /** For the art of a thing that flies from where it is put: how far, how much higher, in how many ticks. */
      static int flight(double far, double up, int ticks) {
         return (int)Math.round(Math.clamp(far * 10, 0, 500)) | Math.clamp(ticks, 1, 63) << 9 | (int)Math.round(Math.clamp(up + 6, 0, 12) * 8) << 15;
      }

      /** It can stand there: nothing in the way, and a floor under it. */
      final boolean stands(Vec3 at) {
         AABB box = this.getDimensions(this.getPose()).makeBoundingBox(at);
         return this.level().noCollision(this, box) && !this.level().noCollision(this, box.move(0, -0.6, 0));
      }

      /** No wall or furniture between two places, a knee above them. */
      final boolean open(Vec3 from, Vec3 to) {
         return this.level().clip(new ClipContext(from.add(0, 0.5, 0), to.add(0, 0.5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
      }

      /** The height of the floor a hunter is over, also while they jump. */
      final double ground(ServerPlayer hunter) {
         Vec3 from = hunter.position().add(0, 0.2, 0);
         HitResult hit = this.level().clip(new ClipContext(from, from.add(0, -5, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         return hit.getType() == HitResult.Type.MISS ? hunter.getY() : hit.getLocation().y;
      }

      /** Whoever stands back the farthest and can be seen, this far off at least and at most; or null. */
      final ServerPlayer distant(double from, double to) {
         ServerPlayer best = null;
         double most = from;
         for (ServerPlayer hunter : this.hunters(to + 4.0)) {
            double far = flat(this.getX(), this.getZ(), hunter);
            if (far >= most && far <= to && this.hasLineOfSight(hunter)) {
               best = hunter;
               most = far;
            }
         }
         return best;
      }

      /** Goes round them at this distance, and the other way where something stands there. */
      final void about(ServerPlayer hunter, double radius, double speed) {
         if (this.tickCount % 10 != 0 && !this.getNavigation().isDone()) {
            return;
         }
         double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int i = 0; i < 2; i++) {
            double to = a + this.round * 0.6;
            Vec3 at = new Vec3(hunter.getX() + Math.cos(to) * radius, this.getY(), hunter.getZ() + Math.sin(to) * radius);
            if (this.stands(at) && this.open(this.position(), at)) {
               this.getNavigation().moveTo(at.x, at.y, at.z, speed);
               return;
            }
            this.round = -this.round;
         }
         this.stalk(hunter, radius, speed);
      }

      /** An area that hurts nobody by itself any more: thrown out from its middle. */
      final void thrown(ServerPlayer player, double x, double z, double share) {
         Fight.throwBack(player, x, z, Fight.blocks(this) * share, 0.36);
      }

      final void daze(int ticks) {
         this.daze = ticks;
         this.act(DAZED);
      }

      /** For the art: a long reel. */
      protected boolean reeled(int act) {
         if (act != DAZED) {
            return false;
         }
         if (this.age >= this.daze) {
            this.done(14);
         }
         return true;
      }

      /** As {@link #swing}, but nothing nearer than {@code from} is hit, and it is known afterwards whether it was parried. {@code push} is a share of how far it usually throws. */
      final List<ServerPlayer> strike(double from, double reach, float arc, float power, double push) {
         List<ServerPlayer> hit = new ArrayList<>();
         this.parried = false;
         long now = this.level().getGameTime();
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            double far = flat(this.getX(), this.getZ(), player);
            if (far > reach + 0.4 || far < from || this.off(player) > arc / 2.0F || Math.abs(player.getY() - this.getY()) > 3.5) {
               continue;
            }
            boolean ready = Sys.data(player).time("parry.until") >= now;
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               if (push > 0) {
                  this.thrown(player, this.getX(), this.getZ(), push);
               }
               hit.add(player);
            } else if (ready && Sys.data(player).time("parry.until") == 0L) {
               this.parried = true;
            }
         }
         return hit;
      }

      /** A straight blow, {@code wide} across. */
      final List<ServerPlayer> thrust(double reach, double wide, float power, double push) {
         List<ServerPlayer> hit = new ArrayList<>();
         this.parried = false;
         long now = this.level().getGameTime();
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * dx + z * dz, off = Math.abs(x * dz - z * dx);
            if (along < 0.2 || along > reach + 0.3 || off > wide / 2 + 0.3 || Math.abs(player.getY() - this.getY()) > 3) {
               continue;
            }
            boolean ready = Sys.data(player).time("parry.until") >= now;
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               if (push > 0) {
                  this.thrown(player, player.getX() - dx, player.getZ() - dz, push);
               }
               hit.add(player);
            } else if (ready && Sys.data(player).time("parry.until") == 0L) {
               this.parried = true;
            }
         }
         return hit;
      }

      final void turnTo(float speed) {
         ServerPlayer hunter = this.nearest();
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), speed);
         }
      }

      /** Steps away from them, still looking at them. */
      final void back(ServerPlayer hunter, double blocks, double speed) {
         double x = this.getX() - hunter.getX(), z = this.getZ() - hunter.getZ(), l = Math.max(0.1, Math.hypot(x, z));
         if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(this.getX() + x / l * blocks, this.getY(), this.getZ() + z / l * blocks, speed);
         }
      }

      /** Runs a warning's end back along where it looks. */
      final float yaw() {
         return this.getYRot();
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (!this.laid.isEmpty() && this.act() != this.laidFor) {
            this.unlay();
         }
         // one that finds no way for five seconds steps through a curtain and out of another
         if (this.act() != REST || this.stage == null) {
            this.stuck = 0;
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (this.tickCount % 10 == 0) {
            boolean still = Math.hypot(this.getX() - this.wasX, this.getZ() - this.wasZ) < 0.3;
            this.wasX = this.getX();
            this.wasZ = this.getZ();
            this.stuck = still && hunter != null && this.distanceTo(hunter) > 9.0 ? this.stuck + 10 : 0;
         }
         if (this.stuck >= 100 && hunter != null) {
            this.stuck = 0;
            this.through(level, hunter);
         }
      }

      private void through(ServerLevel level, ServerPlayer hunter) {
         double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
         double side = hx > 0 ? 1 : -1;
         for (double step : new double[] {8, -8, 5, -5, 11, -11}) {
            double z = Mth.clamp(hz + step, -77, 76);
            double y = z < -18.5 && z > -42.5 ? -2 : 0;
            Vec3 to = this.stage.world(side * 6, y, z);
            AABB box = this.getDimensions(this.getPose()).makeBoundingBox(to);
            if (level.noCollision(this, box) && !level.noCollision(this, box.move(0, -0.6, 0))) {
               level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 1, this.getZ(), 20, 0.4, 0.8, 0.4, 0.01);
               this.teleportTo(to.x, to.y, to.z);
               level.sendParticles(ParticleTypes.WHITE_ASH, to.x, to.y + 1, to.z, 20, 0.4, 0.8, 0.4, 0.01);
               this.sound(SoundEvents.WOOL_FALL, 1.4F, 0.7F);
               return;
            }
         }
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.WOOL_HIT;
      }
   }

   // ================================================================ the Bedridden

   public static final class Bedridden extends Patient {
      public static final int GRAB = FIRST, HOLD = FIRST + 1, DRAG = FIRST + 2, TANGLED = FIRST + 3, CRAWL = FIRST + 4, CARRIED = FIRST + 5, FLOWN = FIRST + 6;
      private static final double OUT = 5.9;
      /** Ticks it holds an ankle, then ticks it drags. */
      private static final int GRIP = 16, DRAGS = 24;
      /** The curtain it lies behind. */
      Floor02Fight.Front front;
      private ServerPlayer holding;
      private int shy, crawl = 60;
      /** It has dragged as long as it could, and let go by itself. */
      private boolean fed;
      private Vec3 lair;
      /** The way under the beds, where it comes out, and how far along it is. */
      private List<Vec3> way = List.of();
      private int leg;
      private Floor02Fight.Front exit;
      private Turner by;
      private Vec3 from, to;
      private int flies;

      public Bedridden(EntityType<? extends Bedridden> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "bedridden";
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected int dying() {
         return 60;
      }

      /** Still behind its cloth. */
      boolean abed() {
         return this.asleep() || this.act() == WAKE && this.age < 20;
      }

      boolean holds() {
         return (this.act() == HOLD || this.act() == DRAG) && this.holding != null;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.PLAYER_BREATH, 1.6F, 0.6F);
         this.sound(SoundEvents.CHAIN_PLACE, 0.8F, 0.6F);
      }

      private double side() {
         return this.front == null ? 0 : this.front.side;
      }

      /** Puts it on the way from its bed to the floor before its curtain: 0 in bed, 1 there. */
      private void out(double t) {
         if (this.front == null) {
            return;
         }
         Vec3 to = this.stage.world(this.side() * (Floor02Ward.BED + (OUT - Floor02Ward.BED) * t), (1 - t * t) + Math.sin(Math.PI * t) * 0.5, this.front.z);
         this.setPos(to.x, to.y, to.z);
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.shy > 0) {
            this.shy--;
         }
         this.crawl--;
         int act = this.act();
         if (this.holding != null && act != HOLD && act != DRAG) {
            this.release();
         }
         if (!this.way.isEmpty() && act != CRAWL) {
            // staggered under a bed: it must not stay in there
            Vec3 at = this.leg >= 3 ? this.way.get(this.way.size() - 1) : this.way.get(0);
            this.way = List.of();
            this.setPos(at.x, at.y, at.z);
            this.setDeltaMovement(Vec3.ZERO);
         }
         if (this.act() == WAKE && this.front != null) {
            if (this.age == 12) {
               this.sound(SoundEvents.PLAYER_BREATH, 1.8F, 0.9F);
            }
            if (this.age == 20 && this.fight() != null) {
               this.fight().open(this.front);
            }
            if (this.age >= 22 && this.age <= 29) {
               this.out((this.age - 21) / 8.0);
            }
            if (this.age == 29) {
               this.sound(SoundEvents.MUD_FALL, 1.2F, 0.9F);
            }
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (this.level().isClientSide || !(source.getEntity() instanceof ServerPlayer)) {
            return super.hurt(source, amount);
         }
         if (this.abed()) {
            // struck through the cloth: it comes down with it
            this.act(TANGLED);
            if (this.fight() != null && this.front != null) {
               this.fight().drop(this.front);
               this.out(1);
            }
            this.sound(SoundEvents.RAVAGER_STUNNED, 0.7F, 1.7F);
            Fx.shards((ServerLevel)this.level(), this.getX(), this.getY() + 0.6, this.getZ(), 16, 0.8, 0.3, 0xFFD080);
            return super.hurt(source, amount * 2.0F);
         }
         boolean held = this.holds(), carried = this.act() == CARRIED;
         boolean done = super.hurt(source, amount);
         if (done && held && this.isAlive()) {
            this.release();
            this.daze(16);
         } else if (done && carried && this.isAlive()) {
            // struck out of his hands
            this.daze(16);
         }
         return done;
      }

      private void release() {
         if (this.holding != null && this.fight() != null) {
            this.fight().held.remove(this.holding.getUUID());
         }
         Holds.drop(this);
         this.holding = null;
         this.shy = 50;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.crawl <= 0 && (this.shy > 0 || distance > 5.0) && this.under(hunter, this.shy > 0)) {
            return;
         }
         if (this.shy > 0) {
            this.back(hunter, 5, 0.9);
            return;
         }
         // quick bursts of four blocks with stops between, never straight at them: to their side first
         boolean moves = (this.tickCount + this.getId() * 7) % 34 < 20;
         if (this.gap > 0 && distance < 7.0) {
            this.about(hunter, 4.6, 1.0);
         } else if (moves && distance > 4.5) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               double a = Math.toRadians(hunter.getYRot()) + (this.getId() % 2 == 0 ? 1.8 : -1.8);
               Vec3 side = new Vec3(hunter.getX() - Math.sin(a) * 2.6, hunter.getY(), hunter.getZ() + Math.cos(a) * 2.6);
               if (!this.stands(side) || !this.getNavigation().moveTo(side.x, side.y, side.z, 1.1)) {
                  this.getNavigation().moveTo(hunter, 1.0);
               }
            }
         } else if (moves || distance < 2.4) {
            this.stalk(hunter, 2.3, 1.0);
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 16.0F);
         }
         if (this.gap <= 0 && distance < 3.0 && Math.abs(hunter.getY() - this.getY()) < 1.5) {
            this.act(GRAB);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.reeled(act)) {
            return;
         }
         switch (act) {
            case GRAB -> {
               if (this.age == 1) {
                  this.turnTo(90.0F);
                  this.warn("line", this.position(), this.yaw(), 3.2F, Floor02Shapes.WHITE, 14);
                  this.sound(SoundEvents.PLAYER_BREATH, 1.6F, 1.3F);
               }
               if (this.age == 13) {
                  this.lunge(0.35, 0.1);
               }
               if (this.age == 15) {
                  this.sound(SoundEvents.MUD_HIT, 1.2F, 1.2F);
                  List<ServerPlayer> hit = this.thrust(3.0, 0.9, 0.7F, 0);
                  if (this.parried) {
                     this.daze(40);
                     return;
                  }
                  Floor02Fight fight = this.fight();
                  for (ServerPlayer who : hit) {
                     if (fight != null && fight.held.size() < 2 && !fight.held.containsKey(who.getUUID()) && Holds.seize(this, who, GRIP + DRAGS, 1.5, 0.0, p -> this.fed = true)) {
                        this.fed = false;
                        this.holding = who;
                        fight.held.put(who.getUUID(), this);
                        this.act(HOLD);
                        return;
                     }
                  }
                  hit.forEach(who -> this.thrown(who, this.getX(), this.getZ(), 1.0));
               }
               if (this.age >= 26) {
                  this.shy = 24;
                  this.done(60);
               }
            }
            case HOLD -> this.hold(level);
            case DRAG -> this.drag(level);
            case CRAWL -> this.crawling(level);
            case CARRIED -> {
               if (this.by == null ? this.age >= 26 : !this.by.isAlive() || this.by.act() != Turner.HURL || this.age > 40) {
                  this.by = null;
                  this.done(10);
               } else if (this.by != null) {
                  this.setPos(this.from.lerp(this.by.hands(), Mth.clamp((this.age - 4) / 9.0, 0, 1)));
                  this.setDeltaMovement(Vec3.ZERO);
                  this.fallDistance = 0;
                  this.setYRot(this.by.getYRot() + 90);
                  this.yBodyRot = this.getYRot();
                  this.setYHeadRot(this.getYRot());
               }
            }
            case FLOWN -> this.flown(level);
            case TANGLED -> {
               if (this.age % 9 == 3) {
                  this.sound(SoundEvents.WOOL_STEP, 1.0F, 0.8F);
               }
               if (this.age >= 50) {
                  this.done(12);
               }
            }
            default -> this.done(10);
         }
      }

      /** Whether whom it holds is still in its hands; if not, it reels. A dodge slips out of them, as any blow does. */
      private boolean kept() {
         ServerPlayer who = this.holding;
         if (Skills.IFRAMES.getOrDefault(who.getUUID(), 0L) < this.level().getGameTime() && Holds.of(this) == who) {
            return true;
         }
         this.release();
         this.daze(12);
         return false;
      }

      private void hold(ServerLevel level) {
         ServerPlayer who = this.holding;
         if (who == null) {
            if (this.age >= GRIP) {
               this.act(DRAG);
            }
            return;
         }
         if (!this.kept()) {
            return;
         }
         this.face(who.getX(), who.getZ(), 30.0F);
         if (this.age % 5 == 1) {
            this.sound(SoundEvents.WOOL_STEP, 1.0F, 0.5F + this.age * 0.03F);
            level.sendParticles(ParticleTypes.CRIT, who.getX(), who.getY() + 0.3, who.getZ(), 4, 0.2, 0.1, 0.2, 0.05);
         }
         if (this.age >= GRIP) {
            // towards the nearest curtain of its side, else simply backwards
            this.lair = null;
            if (this.fight() != null) {
               double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), best = 9.0;
               for (Floor02Fight.Front one : this.fight().fronts) {
                  double far = Math.hypot(one.side * 7.4 - x, one.z - z);
                  if (far < best) {
                     Vec3 at = this.stage.world(one.side * 7.4, 0, one.z);
                     if (this.open(this.position(), at)) {
                        best = far;
                        this.lair = at;
                     }
                  }
               }
            }
            if (this.lair == null) {
               this.lair = this.ahead(-5.0);
            }
            this.sound(SoundEvents.WOOL_BREAK, 1.5F, 0.6F);
            this.act(DRAG);
         }
      }

      /** Backwards to its bed with the hunter by the ankle, and it bites twice on the way. */
      private void drag(ServerLevel level) {
         ServerPlayer who = this.holding;
         if (who == null || this.fed) {
            if (who != null) {
               this.release();
            }
            if (this.age >= DRAGS + 6 || who == null && this.age >= DRAGS) {
               this.shy = 50;
               this.crawl = 0;
               this.done(60);
            }
            return;
         }
         if (!this.kept()) {
            return;
         }
         double x = this.lair.x - this.getX(), z = this.lair.z - this.getZ(), l = Math.hypot(x, z);
         if (l > 0.7) {
            this.face(this.getX() - x, this.getZ() - z, 12.0F);
            this.setDeltaMovement(x / l * 0.24, this.getDeltaMovement().y, z / l * 0.24);
            this.hasImpulse = true;
         }
         if (this.age % 4 == 1) {
            this.sound(SoundEvents.MUD_STEP, 1.0F, 0.6F);
            level.sendParticles(ParticleTypes.WHITE_ASH, who.getX(), who.getY() + 0.1, who.getZ(), 5, 0.4, 0.05, 0.4, 0.01);
         }
         if (this.age == 8 || this.age == 19) {
            this.sound(SoundEvents.FOX_BITE, 1.5F, 0.6F);
            if (Fight.hurt(who, Fight.area(this), this.power(0.45F))) {
               Wounds.add(who, Wounds.Kind.ROT, this, 1);
            }
         }
      }

      // ---- under the beds

      private static int wardOf(Floor02Fight.Front front) {
         return front.bay / 5;
      }

      private Vec3 before(Floor02Fight.Front front) {
         return this.stage.world(front.side * OUT, 0, front.z);
      }

      /** Nobody sleeps there and no hand of the Sister's is on the cloth. */
      private static boolean free(Floor02Fight.Front front) {
         return front.state() != Floor02Fight.HAND && front.state() != Floor02Fight.DARK && (front.sleeper == null || !front.sleeper.isAlive() || !front.sleeper.abed());
      }

      /** Goes in at the nearest curtain, along the wall under the beds, and out beside a hunter, or far from them. False if there is no such way. */
      private boolean under(ServerPlayer hunter, boolean away) {
         if (this.fight() == null || Math.abs(this.stage.y(this.getY())) > 0.6) {
            return false;
         }
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()), best = 7.0;
         Floor02Fight.Front in = null;
         for (Floor02Fight.Front one : this.fight().fronts) {
            double far = Math.hypot(one.side * OUT - x, one.z - z);
            if (far < best && free(one) && this.stands(this.before(one)) && this.open(this.position(), this.stage.world(one.side * 7.0, 0, one.z))) {
               best = far;
               in = one;
            }
         }
         if (in == null) {
            this.crawl = 30;
            return false;
         }
         Floor02Fight.Front out = null;
         best = 1000;
         for (Floor02Fight.Front one : this.fight().fronts) {
            double far = Math.hypot(one.side * OUT - hx, one.z - hz);
            if (one == in || one.side != in.side || wardOf(one) != wardOf(in) || !free(one) || !this.stands(this.before(one)) || (away ? far < 6.0 : far > 9.0)) {
               continue;
            }
            // beside them if it comes to strike, out of sight if it can be had
            Vec3 at = this.before(one);
            double look = Math.toRadians(hunter.getYRot()), seen = (-Math.sin(look) * (at.x - hunter.getX()) + Math.cos(look) * (at.z - hunter.getZ())) / Math.max(0.5, far);
            double score = Math.abs(far - (away ? 9.0 : 3.5)) + 2.0 * seen;
            if (score < best) {
               best = score;
               out = one;
            }
         }
         if (out == null) {
            this.crawl = 40;
            return false;
         }
         this.exit = out;
         this.leg = 0;
         this.way = List.of(this.before(in), this.stage.world(in.side * Floor02Ward.BED, 0, in.z), this.stage.world(out.side * Floor02Ward.BED, 0, out.z), this.before(out));
         this.crawl = 200;
         this.act(CRAWL);
         return true;
      }

      private void crawling(ServerLevel level) {
         if (this.age == 1) {
            this.sound(SoundEvents.WOOL_FALL, 1.2F, 0.6F);
         }
         if (this.way.isEmpty()) {
            // only shown
            if (this.age >= 40) {
               this.done(10);
            }
            return;
         }
         if (this.age < 7) {
            this.face(this.way.get(1).x, this.way.get(1).z, 30.0F);
            return;
         }
         Vec3 to = this.way.get(this.leg);
         double x = to.x - this.getX(), z = to.z - this.getZ(), l = Math.hypot(x, z), step = Math.min(0.5, l);
         if (l > 0.05) {
            this.face(to.x, to.z, 34.0F);
            this.setPos(this.getX() + x / l * step, to.y, this.getZ() + z / l * step);
         }
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0;
         if (this.age % 5 == 0) {
            // heard and seen all the way: nails on tile, dust along the wall
            this.sound(SoundEvents.MUD_STEP, 1.3F, 1.5F);
            level.sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY() + 0.2, this.getZ(), 4, 0.3, 0.05, 0.3, 0.01);
         }
         if (l - step < 0.1) {
            this.leg++;
            if (this.leg == 3) {
               // the cloth it will come out of moves first
               if (this.exit.state() == Floor02Fight.SHUT) {
                  this.exit.set(Floor02Fight.SHUT);
               }
               this.stage.sound(SoundEvents.PLAYER_BREATH, this.exit.x, 1, this.exit.z, 1.8F, 1.2F);
            }
         }
         if (this.leg > 3 || this.age > 140) {
            Vec3 at = this.way.get(3);
            this.setPos(at.x, at.y, at.z);
            this.way = List.of();
            ServerPlayer hunter = this.nearest();
            if (this.shy <= 0 && hunter != null && flat(at.x, at.z, hunter) < 3.4) {
               this.act(GRAB);
            } else {
               this.done(8);
            }
         }
      }

      // ---- thrown by the Turner

      void lifted(Turner by) {
         this.by = by;
         this.from = this.position();
         this.act(CARRIED);
         this.sound(SoundEvents.PLAYER_BREATH, 1.8F, 1.5F);
      }

      boolean carried(Turner by) {
         return this.isAlive() && this.act() == CARRIED && this.by == by;
      }

      void flies(Vec3 to, int ticks) {
         this.from = this.position();
         this.to = to;
         this.flies = Math.max(1, ticks);
         this.act(FLOWN);
      }

      private void flown(ServerLevel level) {
         if (this.to == null) {
            // only shown
            if (this.age >= 20) {
               this.done(10);
            }
            return;
         }
         double f = Math.min(1.0, this.age / (double)this.flies);
         Vec3 at = this.from.lerp(this.to, f);
         this.setPos(at.x, at.y + 4 * f * (1 - f) * (1.0 + this.from.distanceTo(this.to) * 0.1), at.z);
         this.setDeltaMovement(Vec3.ZERO);
         this.fallDistance = 0;
         this.face(this.to.x, this.to.z, 40.0F);
         if (f < 1.0) {
            return;
         }
         Turner by = this.by;
         this.by = null;
         this.to = null;
         if (by != null) {
            by.landed(at);
         }
         if (!this.stands(at)) {
            this.setPos(this.from.x, at.y, this.from.z);
            for (double back = 0.5; back < 4.0; back += 0.5) {
               Vec3 near = at.add(this.from.subtract(at).multiply(1, 0, 1).normalize().scale(back));
               if (this.stands(near)) {
                  this.setPos(near.x, near.y, near.z);
                  break;
               }
            }
         }
         this.daze(14);
      }

      @Override
      public void die(DamageSource source) {
         this.release();
         super.die(source);
         this.unlay();
         this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 0.8F, 1.7F);
      }

      @Override
      public boolean isPushable() {
         int act = this.act();
         return !this.asleep() && act != WAKE && act != CRAWL && act != CARRIED && act != FLOWN && super.isPushable();
      }
   }

   // ================================================================ the Snuffer

   public static final class Snuffer extends Patient {
      public static final int THRUST = FIRST, HOOK = FIRST + 1, SNUFF = FIRST + 2, DOUSE = FIRST + 3, LOW = FIRST + 4, STEP = FIRST + 5;
      /** The flag that its low sweep comes back again. */
      public static final int TWICE = 0;
      private int hook, snuff, low = 60, unstruck, bay;
      private Vec3 stepTo;
      private final List<ServerPlayer> swept = new ArrayList<>();

      public Snuffer(EntityType<? extends Snuffer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "snuffer";
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 44;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_HIT, 1.6F, 0.6F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.hook--;
         this.snuff--;
         this.low--;
         this.unstruck++;
         if (this.act() == REST && this.tickCount % 24 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.001) {
            this.sound(SoundEvents.CHAIN_STEP, 0.7F, 1.3F);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter) {
            this.unstruck = 0;
            if (this.off(hunter) > 120.0F) {
               // the pole is slow to turn
               amount *= 1.25F;
            }
            if (this.act() == DOUSE) {
               this.sound(SoundEvents.CHAIN_BREAK, 1.2F, 1.1F);
               this.done(20);
            }
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor02Fight fight = this.fight();
         if (this.unstruck > 240 && fight != null && this.gap <= 0) {
            int near = fight.nearestLit(this.stage.z(this.getZ()), 24);
            if (near != 0) {
               this.bay = near;
               double z = Floor02Hall.lo(near) + 5.5;
               Vec3 under = this.stage.world(0, 0, z);
               if (Math.hypot(this.getX() - under.x, this.getZ() - under.z) < 5.5) {
                  this.act(DOUSE);
               } else if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
                  this.getNavigation().moveTo(under.x, under.y, under.z, 1.1);
               }
               return;
            }
            this.unstruck = 0;
         }
         if (distance < 2.4) {
            this.back(hunter, 5, 1.15);
         } else if (this.gap > 0 && distance < 7.0) {
            this.about(hunter, 4.6, 1.0);
         } else {
            this.stalk(hunter, 4.0, 1.0);
         }
         if (this.gap > 0) {
            return;
         }
         ServerPlayer far = this.snuff <= 0 ? this.distant(3.0, 9.0) : null;
         if (far != null) {
            this.snuff = 260;
            this.prey(far);
            this.act(SNUFF);
         } else if (this.low <= 0 && distance < 4.0) {
            this.low = 150;
            this.act(LOW);
         } else if (this.hook <= 0 && distance > 1.2 && distance < 3.9) {
            this.hook = 130;
            this.act(HOOK);
         } else if (distance < 4.8 && distance > 0.8) {
            this.act(THRUST);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.reeled(act)) {
            return;
         }
         switch (act) {
            case THRUST -> {
               if (this.age == 1) {
                  this.turnTo(120.0F);
                  this.warn("line", this.position(), this.yaw(), 5.0F, Floor02Shapes.AMBER, 14);
                  this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.2F, 1.6F);
               }
               if (this.age == 15) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 0.8F);
                  this.thrust(5.0, 0.8, 1.0F, 0.8);
                  if (this.parried) {
                     this.daze(26);
                     return;
                  }
               }
               if (this.age >= 26) {
                  // out of their reach again after every thrust
                  this.stepTo = this.behind();
                  if (this.stepTo == null) {
                     this.done(40);
                  } else {
                     this.act(STEP);
                  }
               }
            }
            case STEP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.2F, 1.5F);
               }
               if (this.age >= 2 && this.age <= 9 && this.stepTo != null) {
                  double x = this.stepTo.x - this.getX(), z = this.stepTo.z - this.getZ(), l = Math.hypot(x, z);
                  if (l > 0.3) {
                     double v = Math.min(0.42, l);
                     this.setDeltaMovement(x / l * v, this.age == 2 ? 0.18 : this.getDeltaMovement().y, z / l * v);
                     this.hasImpulse = true;
                  }
               }
               this.turnTo(12.0F);
               if (this.age >= 14) {
                  this.stepTo = null;
                  this.done(26);
               }
            }
            case LOW -> this.sweepLow(level);
            case HOOK -> {
               if (this.age == 1) {
                  this.turnTo(120.0F);
                  this.warn("arc", this.position(), this.yaw(), 4.0F, Floor02Shapes.AMBER, 18);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
               }
               if (this.age == 19) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                  this.strike(1.5, 4.0, 180.0F, 1.2F, 1.3);
                  if (this.parried) {
                     this.daze(26);
                     return;
                  }
               }
               if (this.age >= 34) {
                  this.done(70);
               }
            }
            case SNUFF -> {
               if (this.age == 1) {
                  ServerPlayer hunter = this.nearest();
                  Vec3 at = hunter == null ? this.ahead(3.0) : new Vec3(hunter.getX(), this.stage == null ? hunter.getY() : this.ground(hunter), hunter.getZ());
                  this.warn("ring", at, 0, (float)WIDER, Floor02Shapes.AMBER, 24);
                  this.warn("cone", at, 0, (float)WIDER, 0, 42);
                  this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.5F);
                  this.mark(at.x, at.y, at.z, 1.0, 24, 1.5F, 0xFFD080, () -> {
                     this.level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, this.getSoundSource(), 0.7F, 1.3F);
                     for (ServerPlayer player : this.hunters(60.0)) {
                        if (flat(at.x, at.z, player) <= WIDER + 0.3 && Math.abs(player.getY() - at.y) < 3) {
                           player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                        }
                     }
                  });
               }
               if (this.age < 20) {
                  this.turnTo(8.0F);
               }
               if (this.age >= 38) {
                  this.done(50);
               }
            }
            case DOUSE -> {
               if (this.age % 7 == 1 && this.age < 30) {
                  this.sound(SoundEvents.CHAIN_STEP, 1.8F, 0.5F + this.age * 0.02F);
               }
               if (this.age == 30) {
                  if (this.fight() != null && this.bay != 0) {
                     this.fight().douse(this.bay, 1.6F);
                  }
                  this.unstruck = 0;
               }
               if (this.age >= 44) {
                  this.done(30);
               }
            }
            default -> this.done(10);
         }
      }

      /** Three blocks back, straight or to a side, where it can stand; or null. */
      private Vec3 behind() {
         int first = this.getRandom().nextBoolean() ? 30 : -30;
         for (int turn : new int[] {first, 0, -first, first * 2, -first * 2}) {
            double a = Math.toRadians(this.getYRot() + 180 + turn);
            Vec3 at = new Vec3(this.getX() - Math.sin(a) * 3.0, this.getY(), this.getZ() + Math.cos(a) * 3.0);
            if (this.stands(at) && this.open(this.position(), at)) {
               return at;
            }
         }
         return null;
      }

      /** The pole goes round at the height of an ankle, and below half its health it comes back. No weapon turns it: it is jumped. */
      private void sweepLow(ServerLevel level) {
         int warned = 20, takes = 7, back = 34;
         if (this.age == 1) {
            this.swept.clear();
            this.flag(TWICE, this.getHealth() < this.getMaxHealth() * 0.5F);
            this.turnTo(120.0F);
            this.lay("low", this.position(), this.yaw(), 4.4F, this.flag(TWICE) ? 1 : 0, (this.flag(TWICE) ? back : warned) + takes);
            this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 1.4F);
         }
         if (this.age == 12) {
            this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.6F);
         }
         boolean second = this.flag(TWICE) && this.age > back;
         int k = this.age - (second ? back : warned);
         if (k == 1) {
            this.swept.clear();
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, second ? 0.6F : 0.5F);
            this.sound(SoundEvents.CHAIN_HIT, 1.2F, 0.5F);
         }
         if (k >= 1 && k <= takes) {
            // from its one side to the other: whoever the pole is passing now
            double to = 100.0 - 200.0 * k / takes, from = to + 200.0 / takes;
            for (ServerPlayer player : this.hunters(9.0)) {
               double far = flat(this.getX(), this.getZ(), player), up = player.getY() - this.getY();
               double turn = Mth.wrapDegrees(Math.toDegrees(Mth.atan2(player.getZ() - this.getZ(), player.getX() - this.getX())) - 90.0 - this.getYRot());
               if (second) {
                  turn = -turn;
               }
               if (this.swept.contains(player) || far > 4.6 || turn > from + 4 || turn < to || up > 0.35 || up < -1.0) {
                  continue;
               }
               this.swept.add(player);
               if (this.burnt(player, 1.0F)) {
                  this.thrown(player, this.getX(), this.getZ(), 0.8);
               }
            }
         }
         if (this.age >= (this.flag(TWICE) ? back : warned) + takes + 13) {
            this.done(45);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.unlay();
         this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.7F);
         this.sound(SoundEvents.BELL_BLOCK, 0.7F, 1.8F);
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.CHAIN_HIT;
      }
   }

   // ================================================================ the Turner

   public static final class Turner extends Patient {
      public static final int CHARGE = FIRST, SWEEP = FIRST + 1, TURN = FIRST + 2, DROP = FIRST + 3, BREAK = FIRST + 4, HURL = FIRST + 5, SHOVE = FIRST + 6;
      /** The flag that his bed is over his head. */
      public static final int LOAD = 0;
      private static final int WARNED = 26, RUNS = 32;
      private int charges, turn;
      private float bed;
      private boolean dropped, crashed;
      private final List<ServerPlayer> thrown = new ArrayList<>();
      private float way;
      /** How wide what he throws strikes. */
      private static final double SPREAD = 1.6 * WIDER;
      private static final int LETS_GO = 26, SHOVES = 22, STAYS = 110;
      private int hurl = 100, shove = 60, fetch, rush;
      private Vec3 aim;
      private Bedridden taken;
      private boolean took;
      /** A bed he has set rolling: from where, to where, for how long, and since when. */
      private Vec3 rollsFrom, rollsTo;
      private int rolls, rolled = -1;
      private final List<ServerPlayer> ridden = new ArrayList<>();

      public Turner(EntityType<? extends Turner> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "turner";
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2.4F, 0.6F);
      }

      /** Going with the bed, past its warning. */
      private boolean runs() {
         return this.act() == CHARGE && this.age > WARNED;
      }

      @Override
      protected boolean kicks() {
         // heavy, if not wide enough for the common rule; while he reels from a crash his back is free
         return !this.runs() && this.act() != DAZED && this.act() != HURL;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.turn--;
         this.hurl--;
         this.shove--;
         this.rush--;
         this.rolling(level);
         if (this.flag(LOAD) && this.act() != DROP && this.act() != HURL) {
            this.flag(LOAD, false);
         }
         if (this.asleep() || !this.isAlive()) {
            return;
         }
         if (this.form() == 1 && this.tickCount % 22 == 0) {
            // the one wheel, heard long before he is seen
            this.sound(SoundEvents.ITEM_FRAME_ROTATE_ITEM, 2.6F, 0.5F);
            this.sound(SoundEvents.BAT_AMBIENT, 0.8F, 0.6F);
         }
         if (this.tickCount % 90 == 0 || this.tickCount % 90 == 14) {
            this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 1.4F, this.tickCount % 90 == 0 ? 0.6F : 0.5F);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer hunter) {
            if (this.act() == DAZED && this.crashed) {
               amount *= 1.5F;
            } else if (this.form() == 2 && this.act() == REST && this.off(hunter) < 60.0F) {
               amount *= 0.667F;
               this.sound(SoundEvents.SHIELD_BLOCK, 0.8F, 0.6F);
            }
            this.bed += this.form() == 1 ? amount : 0;
         }
         return super.hurt(source, amount);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.crashed = false;
         if (this.form() == 1) {
            if (this.charges >= 3 || this.bed >= this.getMaxHealth() * 0.24F) {
               this.act(BREAK);
               return;
            }
            // the one farthest off, so that nobody is out of it
            ServerPlayer far = hunter;
            for (ServerPlayer one : this.hunters(26.0)) {
               if (flat(this.getX(), this.getZ(), one) > flat(this.getX(), this.getZ(), far)) {
                  far = one;
               }
            }
            this.stalk(far, 12.0, 1.0);
            if (this.gap <= 0 && flat(this.getX(), this.getZ(), far) < 22.0 && this.hasLineOfSight(far)) {
               this.face(far.getX(), far.getZ(), 180.0F);
               this.act(CHARGE);
            }
            return;
         }
         ServerPlayer far = this.hurl <= 0 && this.gap <= 0 ? this.distant(6.5, 20.0) : null;
         if (far != null) {
            // a patient to throw, if one is about; he goes to fetch it
            Bedridden one = this.patient(12.0);
            if (one != null && one.distanceTo(this) > 4.5F && this.fetch < 60) {
               this.fetch++;
               if (this.fetch % 8 == 1) {
                  this.getNavigation().moveTo(one, 1.5);
               }
               return;
            }
            this.fetch = 0;
            this.hurl = 220;
            this.prey(far);
            this.act(HURL);
            return;
         }
         if (this.shove <= 0 && this.gap <= 0 && distance > 3.5 && distance < 13.0) {
            if (this.bedFor(hunter)) {
               this.shove = 260;
               this.act(SHOVE);
               return;
            }
            this.shove = 20;
         }
         // with their way cut off he comes on fast
         this.stalk(hunter, 2.4, this.rush > 0 ? 1.7 : 1.0);
         if (this.gap > 0) {
            return;
         }
         if (!this.dropped && this.getHealth() < this.getMaxHealth() * 0.5F && distance < 12.0) {
            this.dropped = true;
            this.act(DROP);
         } else if (this.turn <= 0 && distance < 2.6) {
            this.turn = 220;
            this.act(TURN);
         } else if (distance < 3.8) {
            this.act(SWEEP);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.reeled(act)) {
            return;
         }
         switch (act) {
            case CHARGE -> this.charge(level);
            case HURL -> this.hurls(level);
            case SHOVE -> this.shoves(level);
            case BREAK -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.5F);
               }
               if (this.age == 16) {
                  this.sound(SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, 1.4F, 0.7F);
                  this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.8F);
                  this.form(2);
                  this.warn("wreck", this.ahead(2.4), this.yaw(), 1.0F, 0, 900);
                  Vec3 at = this.ahead(2.4);
                  level.sendParticles(ParticleTypes.POOF, at.x, at.y + 0.6, at.z, 24, 0.7, 0.4, 0.7, 0.05);
               }
               if (this.age >= 30) {
                  this.done(16);
               }
            }
            case SWEEP -> {
               if (this.age == 1) {
                  this.form(2);
                  this.turnTo(90.0F);
                  this.warn("arc", this.position(), this.yaw(), 4.0F, Floor02Shapes.AMBER, 20);
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.5F);
               }
               if (this.age == 21) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
                  this.strike(0, 4.0, 180.0F, 1.8F, 1.0);
                  if (this.parried) {
                     this.daze(30);
                     return;
                  }
               }
               if (this.age >= 36) {
                  this.done(60);
               }
            }
            case TURN -> {
               if (this.age == 1) {
                  this.form(2);
                  this.turnTo(90.0F);
                  this.warn("ring", this.ahead(1.6), 0, 1.25F, Floor02Shapes.WHITE, 22);
                  this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.7F);
               }
               if (this.age == 23) {
                  List<ServerPlayer> hit = this.strike(0, 2.5, 100.0F, 1.6F, 0);
                  if (this.parried) {
                     this.daze(30);
                     return;
                  }
                  for (ServerPlayer player : hit) {
                     // over his shoulder, six blocks
                     Fight.fling(player, this.ahead(-6.0), 0.55);
                  }
                  this.sound(SoundEvents.WOOL_BREAK, 1.8F, 0.5F);
               }
               if (this.age >= 40) {
                  this.done(70);
               }
            }
            case DROP -> {
               if (this.age == 1) {
                  this.form(2);
                  this.flag(LOAD, true);
                  ServerPlayer hunter = this.nearest();
                  Vec3 at = hunter == null ? this.ahead(4.5) : new Vec3(hunter.getX(), Math.min(hunter.getY(), this.getY() + 1.0), hunter.getZ());
                  if (hunter != null) {
                     this.face(at.x, at.z, 180.0F);
                  }
                  this.warn("ring", at, 0, (float)(2.5 * WIDER), Floor02Shapes.ORANGE, 28);
                  this.warn("bedfall", at, this.yaw() + 90, 1.0F, 0, 70);
                  this.sound(SoundEvents.RAVAGER_ROAR, 1.0F, 0.7F);
                  this.mark(at.x, at.y, at.z, 2.5, 28, 2.2F, 0xFF7A2A, () -> {
                     this.level().playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, this.getSoundSource(), 1.4F, 0.6F);
                     this.level().playSound(null, at.x, at.y, at.z, SoundEvents.ZOMBIE_BREAK_WOODEN_DOOR, this.getSoundSource(), 1.2F, 0.6F);
                  });
               }
               if (this.age == 23) {
                  this.flag(LOAD, false);
               }
               if (this.age >= 46) {
                  this.done(50);
               }
            }
            default -> this.done(10);
         }
      }

      // ---- throwing

      /** The nearest patient on the floor who is free to be picked up, or null. */
      private Bedridden patient(double reach) {
         Bedridden best = null;
         for (Bedridden one : this.level().getEntitiesOfClass(Bedridden.class, this.getBoundingBox().inflate(reach, 2.0, reach))) {
            if (one.isAlive() && one.act() == REST && !Combat.staggered(one) && (best == null || one.distanceToSqr(this) < best.distanceToSqr(this)) && this.hasLineOfSight(one)) {
               best = one;
            }
         }
         return best;
      }

      /** Where his hands are while he has someone over his head. */
      Vec3 hands() {
         double back = this.act() != HURL ? 0 : Mth.clamp((this.age - 17) / 6.0, 0, 1) * 0.9 - Mth.clamp((this.age - 23) / 3.0, 0, 1) * 1.8;
         return this.ahead(0.5 - back).add(0, 3.5, 0);
      }

      /** What he threw has come down. */
      void landed(Vec3 at) {
         ServerLevel level = (ServerLevel)this.level();
         Fight.burst(this, at.x, at.y, at.z, SPREAD, this.power(1.3F), Fight.blocks(this));
         level.sendParticles(ParticleTypes.POOF, at.x, at.y + 0.3, at.z, 22, 0.9, 0.2, 0.9, 0.04);
         Fx.ring(level, at.x, at.y + 0.2, at.z, 0xFF7A2A);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.MUD_FALL, this.getSoundSource(), 2.0F, 0.6F);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.CHAIN_BREAK, this.getSoundSource(), 1.2F, 0.6F);
      }

      private int flightTo(Vec3 at) {
         return Mth.clamp((int)Math.round(at.subtract(this.position()).horizontalDistance() / 0.9), 10, 22);
      }

      /** Picks up a patient, or else a rolled mattress still in its straps, and throws it at whoever stands back. */
      private void hurls(ServerLevel level) {
         if (this.age == 1) {
            this.form(2);
            this.aim = null;
            this.taken = this.patient(4.5);
            this.took = this.taken != null;
            this.flag(LOAD, !this.took);
            if (this.took) {
               this.taken.lifted(this);
            }
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.5F);
            this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2.0F, 0.7F);
         }
         if (this.age < 8) {
            this.turnTo(16.0F);
            return;
         }
         if (this.age == 8) {
            ServerPlayer hunter = this.nearest();
            this.aim = hunter == null || flat(this.getX(), this.getZ(), hunter) > 24.0 ? this.ahead(8.0) : new Vec3(hunter.getX(), this.ground(hunter), hunter.getZ());
            this.lay("ring", this.aim, 0, (float)SPREAD, Floor02Shapes.ORANGE, LETS_GO - 8 + this.flightTo(this.aim));
            this.sound(SoundEvents.RAVAGER_ROAR, 0.9F, 0.8F);
         }
         if (this.age < LETS_GO && this.aim != null) {
            this.face(this.aim.x, this.aim.z, 14.0F);
         }
         if (this.took && this.age <= LETS_GO && !this.taken.carried(this)) {
            // it was struck out of his hands, and he stands there without it
            this.taken = null;
            this.took = false;
            this.daze(26);
            return;
         }
         if (this.age == LETS_GO && this.aim != null) {
            this.loose();
            int ticks = this.flightTo(this.aim);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.4F);
            if (this.took) {
               this.taken.flies(this.aim, ticks);
               this.taken = null;
               this.took = false;
            } else {
               this.flag(LOAD, false);
               Vec3 at = this.aim, way = at.subtract(this.position());
               double far = way.horizontalDistance();
               FloorProp.place(level, "f02/bundle", this.getX(), this.getY(), this.getZ(), (float)Math.toDegrees(Mth.atan2(way.z, way.x)) - 90.0F, 1.0F, flight(far, way.y, ticks)).passing(ticks + 60);
               this.markExactly(at.x, at.y, at.z, SPREAD, ticks, 0, 0xFF7A2A, () -> this.landed(at));
            }
         }
         if (this.age >= 48) {
            this.done(50);
         }
      }

      // ---- beds across the way

      private boolean rolls(Vec3 at) {
         AABB box = new AABB(at.x - 0.7, at.y + 0.1, at.z - 0.7, at.x + 0.7, at.y + 1.0, at.z + 0.7);
         return this.level().noBlockCollision(this, box) && !this.level().noBlockCollision(this, box.move(0, -0.45, 0));
      }

      /** Looks for a bed that can be sent across behind a hunter: out through a curtain, or in the open what is left of his own, past them. */
      private boolean bedFor(ServerPlayer hunter) {
         if (this.fight() == null || this.rolled >= 0) {
            return false;
         }
         this.rollsFrom = null;
         double hz = this.stage.z(hunter.getZ()), way = hz < this.stage.z(this.getZ()) ? -1 : 1, best = 5.0;
         if (Math.abs(this.stage.y(hunter.getY())) < 1.5) {
            for (Floor02Fight.Front front : this.fight().fronts) {
               double past = (front.z - hz) * way;
               if (past < -1.0 || Math.abs(past - 1.5) > best || !Bedridden.free(front)) {
                  continue;
               }
               Vec3 to = this.along(this.stage.world(front.side * 6.2, 0, front.z), this.stage.world(-front.side * 3.0, 0, front.z));
               if (to != null && Math.abs(this.stage.x(to.x) - front.side * 8.4) > 6.0) {
                  best = Math.abs(past - 1.5);
                  this.rollsFrom = this.stage.world(front.side * 8.4, 0, front.z);
                  this.rollsTo = to;
               }
            }
         }
         if (this.rollsFrom == null && this.hasLineOfSight(hunter)) {
            Vec3 line = hunter.position().subtract(this.position()).multiply(1, 0, 1);
            if (line.length() < 2.0) {
               return false;
            }
            Vec3 one = line.normalize(), start = this.position().add(one.scale(2.0)), end = this.along(start, this.position().add(one.scale(line.length() + 3.0)));
            if (end != null && end.distanceTo(start) > 4.5) {
               this.rollsFrom = start;
               this.rollsTo = end;
            }
         }
         return this.rollsFrom != null;
      }

      /** How far a bed rolls from here to there before something stops it; null if it cannot begin. */
      private Vec3 along(Vec3 from, Vec3 to) {
         Vec3 step = to.subtract(from).normalize().scale(0.5), last = null;
         int steps = (int)(from.distanceTo(to) / 0.5);
         for (int i = 0; i <= steps; i++) {
            Vec3 at = from.add(step.scale(i));
            if (!this.rolls(at)) {
               break;
            }
            last = at;
         }
         return last;
      }

      private void shoves(ServerLevel level) {
         if (this.age == 1) {
            this.form(2);
            if (this.rollsFrom == null) {
               // only shown
               this.rollsFrom = this.ahead(2.0);
               this.rollsTo = this.ahead(9.0);
            }
            Vec3 way = this.rollsTo.subtract(this.rollsFrom);
            float yaw = (float)Math.toDegrees(Mth.atan2(way.z, way.x)) - 90.0F;
            double far = way.horizontalDistance();
            this.rolls = Math.max(6, (int)Math.round(far / 0.85));
            this.lay("line", this.rollsFrom, yaw, (float)Math.max(7.0, far + 1.0), Floor02Shapes.ORANGE, SHOVES);
            this.lay("cot", this.rollsFrom, yaw, 1.0F, 0, SHOVES + this.rolls + STAYS).state(flight(far, 0, this.rolls));
            this.sound(SoundEvents.CHAIN_PLACE, 1.8F, 0.6F);
         }
         if (this.rollsFrom == null) {
            this.done(20);
            return;
         }
         if (this.age <= SHOVES) {
            this.face(this.rollsFrom.x, this.rollsFrom.z, 18.0F);
            if (this.age % 6 == 2) {
               level.playSound(null, this.rollsFrom.x, this.rollsFrom.y, this.rollsFrom.z, SoundEvents.BAT_AMBIENT, this.getSoundSource(), 1.2F, 0.5F + this.age * 0.01F);
            }
            // the strap he hauls it by
            if (this.age >= 8 && this.age % 2 == 0) {
               Vec3 hand = this.ahead(1.0).add(0, 1.4, 0), bed = this.rollsFrom.add(0, 0.7, 0);
               for (int i = 1; i < 8; i++) {
                  Vec3 at = hand.lerp(bed, i / 8.0);
                  level.sendParticles(ParticleTypes.CRIT, at.x, at.y, at.z, 1, 0, 0, 0, 0);
               }
            }
         }
         if (this.age == SHOVES) {
            this.loose();
            this.rolled = 0;
            this.ridden.clear();
            this.rush = 70;
            this.sound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.2F, 0.6F);
            level.playSound(null, this.rollsFrom.x, this.rollsFrom.y, this.rollsFrom.z, SoundEvents.WOOL_FALL, this.getSoundSource(), 1.8F, 0.6F);
         }
         if (this.age >= SHOVES + 14) {
            this.done(10);
         }
      }

      /** The bed rolls, throws whoever is in its way along with it, and then stands there and lets nobody through who does not jump it. */
      private void rolling(ServerLevel level) {
         if (this.rolled < 0) {
            return;
         }
         if (++this.rolled > this.rolls + STAYS - 10 || this.rollsFrom == null) {
            this.rolled = -1;
            return;
         }
         Vec3 way = this.rollsTo.subtract(this.rollsFrom).normalize();
         double f = Math.min(1.0, this.rolled / (double)this.rolls);
         Vec3 at = this.rollsFrom.lerp(this.rollsTo, 1 - (1 - f) * (1 - f));
         if (f < 1.0 && this.rolled % 4 == 1) {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.MINECART_RIDING, this.getSoundSource(), 0.8F, 1.5F);
         }
         if (this.rolled == this.rolls) {
            level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, this.getSoundSource(), 0.7F, 1.1F);
         }
         for (ServerPlayer player : java.util.List.copyOf(level.players())) {
            double x = player.getX() - at.x, z = player.getZ() - at.z, along = x * way.x + z * way.z, off = x * way.z - z * way.x, up = player.getY() - at.y;
            if (!Fight.fair(player) || Math.abs(along) > 1.5 || Math.abs(off) > 0.95 || up > 0.85 || up < -1.0) {
               continue;
            }
            if (f < 1.0) {
               if (!this.ridden.contains(player)) {
                  this.ridden.add(player);
                  if (this.burnt(player, 1.0F)) {
                     Fight.throwBack(player, player.getX() - way.x, player.getZ() - way.z, Fight.blocks(this) * 0.8, 0.35);
                  }
               }
            } else if (this.rolled % 3 == 0) {
               // out over the nearer side
               double s = off >= 0 ? 0.24 : -0.24;
               player.setDeltaMovement(way.z * s, player.getDeltaMovement().y, -way.x * s);
               player.hurtMarked = true;
            }
         }
      }

      private void charge(ServerLevel level) {
         if (this.age == 1) {
            this.way = this.yaw();
            this.thrown.clear();
            this.warn("lane", this.position(), this.way, 1.0F, 0, WARNED + 4);
            this.sound(SoundEvents.RAVAGER_ROAR, 1.2F, 0.6F);
         }
         // the lane does not turn any more, so neither does he
         this.setYRot(this.way);
         this.yBodyRot = this.way;
         this.setYHeadRot(this.way);
         if (this.age <= WARNED) {
            if (this.age % 6 == 2) {
               this.sound(SoundEvents.BAT_AMBIENT, 1.4F, 0.5F + this.age * 0.02F);
            }
            return;
         }
         double a = Math.toRadians(this.way), dx = -Math.sin(a), dz = Math.cos(a);
         if (this.age <= WARNED + RUNS) {
            // the bed goes before him: what it strikes stops it, be it only a step
            Vec3 nose = this.position().add(dx * 3.6, 0, dz * 3.6);
            boolean stopped = !level.noBlockCollision(this, new AABB(nose.x - 0.6, nose.y + 0.15, nose.z - 0.6, nose.x + 0.6, nose.y + 1.0, nose.z + 0.6)) || this.age > WARNED + 3 && this.horizontalCollision;
            boolean hole = level.noBlockCollision(this, new AABB(nose.x - 0.4, nose.y - 0.35, nose.z - 0.4, nose.x + 0.4, nose.y - 0.05, nose.z + 0.4));
            if (stopped || hole) {
               this.setDeltaMovement(Vec3.ZERO);
               this.charges++;
               this.crashed = true;
               this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.7F);
               this.sound(SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, 1.4F, 0.6F);
               level.sendParticles(ParticleTypes.POOF, nose.x, nose.y + 0.6, nose.z, 18, 0.6, 0.4, 0.6, 0.05);
               this.daze(60);
               return;
            }
            this.setDeltaMovement(dx * 0.75, this.getDeltaMovement().y, dz * 0.75);
            this.hasImpulse = true;
            if (this.age % 5 == 0) {
               this.sound(SoundEvents.MINECART_RIDING, 0.9F, 1.4F);
            }
            for (ServerPlayer player : this.hunters(8.0)) {
               double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * dx + z * dz, off = x * dz - z * dx;
               if (along > -0.6 && along < 4.4 && Math.abs(off) < 1.5 && Math.abs(player.getY() - this.getY()) < 1.4 && !this.thrown.contains(player)) {
                  this.thrown.add(player);
                  if (this.burnt(player, 2.6F)) {
                     double s = off >= 0 ? 1 : -1;
                     Fight.throwBack(player, player.getX() - dz * s - dx * 0.4, player.getZ() + dx * s - dz * 0.4, Fight.blocks(this) * 1.2, 0.45);
                  }
               }
            }
            return;
         }
         this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
         if (this.age >= WARNED + RUNS + 14) {
            this.charges++;
            this.done(90);
         }
      }

      @Override
      public boolean isPushable() {
         return !this.runs() && super.isPushable();
      }

      @Override
      public void knockback(double strength, double x, double z) {
         if (!this.runs()) {
            super.knockback(strength * 0.4, x, z);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.unlay();
         this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2.0F, 0.5F);
      }

      @Override
      protected net.minecraft.sounds.SoundEvent getHurtSound(DamageSource source) {
         return SoundEvents.ARMOR_EQUIP_LEATHER.value();
      }
   }

   // ================================================================ the Night Sister

   public static final class Sister extends Patient {
      public static final int SWING = FIRST, SHADOW = FIRST + 1, HUSH = FIRST + 2, ROUND = FIRST + 3, HIDE = FIRST + 4, LEAP = FIRST + 5, OIL = FIRST + 6, SWAP = FIRST + 7;
      /** Flags: her lamp is out; she cannot be seen. */
      public static final int OUT = 0, GONE = 1;
      /** How wide burning oil spreads, and how long it burns. */
      private static final double POOL = 1.5 * WIDER;
      private static final int POURS = 20, BURNS = 90;
      private int shadow = 60, hush = 160, oil = 90, swap = 120, crowded, rounds;
      private final List<Vec3> pools = new ArrayList<>();
      private Vec3 shade;
      private boolean hidden;
      private float before;
      private Floor02Fight.Front behind;
      private Bedridden patient;
      private final List<Floor02Fight.Front> hands = new ArrayList<>();
      private final List<ServerPlayer> waved = new ArrayList<>();

      public Sister(EntityType<? extends Sister> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "sister";
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected int dying() {
         return 70;
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != HIDE;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_HIT, 2.0F, 1.6F);
         this.sound(SoundEvents.PLAYER_BREATH, 2.0F, 0.4F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.shadow--;
         this.hush--;
         this.oil--;
         this.swap--;
         if (this.act() != SHADOW && !this.hands.isEmpty()) {
            // staggered out of it: the hands let go
            this.letGo();
         }
         if (this.asleep() || !this.isAlive() || this.flag(GONE)) {
            return;
         }
         if (this.tickCount % 26 == 0) {
            this.sound(SoundEvents.CHAIN_HIT, 0.5F, 1.8F);
         }
         if (this.tickCount % 80 == 0 || this.tickCount % 80 == 40) {
            // the two notes he hummed
            this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 1.2F, this.tickCount % 80 == 0 ? 0.6F : 0.5F);
         }
      }

      @Override
      protected boolean untouched(DamageSource source) {
         return this.flag(GONE) || super.untouched(source);
      }

      /** Struck through the cloth she stands behind. */
      void found(ServerPlayer hunter) {
         if (this.act() != HIDE || this.behind == null) {
            return;
         }
         Floor02Fight.Front front = this.behind;
         this.fight().drop(front);
         this.behind = null;
         this.flag(GONE, false);
         Vec3 to = this.stage.world(front.side * 6.2, 0, front.z);
         this.setPos(to.x, to.y, to.z);
         this.sound(SoundEvents.RAVAGER_STUNNED, 1.0F, 1.4F);
         this.daze(60);
         this.flag(OUT, false);
         this.hurt(this.damageSources().playerAttack(hunter), (float)hunter.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE));
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor02Fight fight = this.fight();
         float health = this.getHealth() / this.getMaxHealth();
         if (fight != null && (this.rounds == 0 && health < 0.75F || this.rounds == 1 && health < 0.35F)) {
            this.rounds++;
            this.patient = null;
            for (FloorMob mob : this.stage.group(7)) {
               if (mob.asleep() && mob instanceof Bedridden one) {
                  this.patient = one;
                  break;
               }
            }
            if (this.patient != null) {
               this.act(ROUND);
               return;
            }
         }
         if (fight != null && !this.hidden && health < 0.5F) {
            List<Floor02Fight.Front> all = fight.cloths(this.stage.x(this.getX()), this.stage.z(this.getZ()), 22);
            if (!all.isEmpty()) {
               this.hidden = true;
               this.behind = all.get(Math.min(all.size() - 1, 1 + this.getRandom().nextInt(3)));
               this.act(HIDE);
               return;
            }
         }
         // she does not stay where she is pressed, nor far from whom she wants
         this.crowded = distance < 3.0 ? this.crowded + 1 : Math.max(0, this.crowded - 1);
         if (this.swap <= 0 && (this.crowded > 24 || distance > 9.0 && distance < 24.0)) {
            this.shade = this.shadeBy(hunter, distance > 9.0 ? 3.0 : 6.0);
            if (this.shade != null) {
               this.swap = 180;
               this.crowded = 0;
               this.act(SWAP);
               return;
            }
            this.swap = 30;
         }
         if (this.gap > 14 && distance < 8.0) {
            this.about(hunter, 4.4, 1.0);
         } else {
            this.stalk(hunter, 2.6, 1.0);
         }
         if (this.gap > 0) {
            return;
         }
         ServerPlayer far = this.oil <= 0 ? this.distant(4.5, 18.0) : null;
         if (far != null) {
            this.oil = 200;
            this.prey(far);
            this.act(OIL);
            return;
         }
         if (this.shadow <= 0 && fight != null && distance < 16.0 && !this.cloths(hunter).isEmpty()) {
            this.shadow = 170;
            this.act(SHADOW);
         } else if (this.hush <= 0 && distance < 10.0) {
            this.hush = 320;
            this.act(HUSH);
         } else if (distance < 3.3) {
            this.act(SWING);
         }
      }

      private List<Floor02Fight.Front> cloths(ServerPlayer hunter) {
         return this.fight().cloths(this.stage.x(hunter.getX()), this.stage.z(hunter.getZ()), 11);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.reeled(act)) {
            return;
         }
         switch (act) {
            case SWING -> this.swingLamp(level, 16);
            case LEAP -> this.swingLamp(level, 20);
            case SHADOW -> this.longShadow(level);
            case HUSH -> this.hushed(level);
            case ROUND -> this.round(level);
            case HIDE -> this.hide(level);
            case OIL -> this.oiled(level);
            case SWAP -> this.swaps(level);
            default -> this.done(10);
         }
      }

      /** Lamp oil, thrown burning at each of them, three at most; at one alone it runs on behind them. */
      private void oiled(ServerLevel level) {
         if (this.age == 1) {
            this.pools.clear();
            this.turnTo(120.0F);
            this.sound(SoundEvents.CHAIN_STEP, 1.6F, 1.2F);
            this.sound(SoundEvents.BOTTLE_FILL, 1.6F, 0.6F);
         }
         if (this.age == 5) {
            List<ServerPlayer> all = new ArrayList<>(this.hunters(18.0));
            ServerPlayer first = this.nearest();
            all.removeIf(p -> p != first && !this.hasLineOfSight(p));
            all.sort(java.util.Comparator.comparingDouble(p -> p == first ? -1000 : -p.distanceToSqr(this)));
            for (ServerPlayer hunter : all.subList(0, Math.min(3, all.size()))) {
               this.pools.add(new Vec3(hunter.getX(), this.ground(hunter), hunter.getZ()));
            }
            if (this.pools.isEmpty()) {
               this.pools.add(this.ahead(6.0));
            }
            if (this.pools.size() == 1) {
               Vec3 at = this.pools.get(0), way = at.subtract(this.position()).multiply(1, 0, 1), on = at.add(way.normalize().scale(3.2));
               if (this.stands(on) && this.open(at, on)) {
                  this.pools.add(on);
               }
            }
            for (Vec3 at : this.pools) {
               this.lay("ring", at, 0, (float)POOL, Floor02Shapes.ORANGE, POURS - 5 + this.pours(at));
            }
         }
         if (this.age > 5 && this.age < POURS && !this.pools.isEmpty()) {
            this.face(this.pools.get(0).x, this.pools.get(0).z, 14.0F);
            if (this.age % 3 == 0) {
               Vec3 lamp = this.ahead(0.7);
               level.sendParticles(ParticleTypes.FLAME, lamp.x, this.getY() + 1.4, lamp.z, 3, 0.15, 0.15, 0.15, 0.01);
            }
         }
         if (this.age == POURS) {
            this.loose();
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.9F);
            this.sound(SoundEvents.FIRECHARGE_USE, 1.4F, 0.8F);
            for (Vec3 at : this.pools) {
               Vec3 way = at.subtract(this.position());
               int ticks = this.pours(at);
               FloorProp.place(level, "f02/oil", this.getX(), this.getY(), this.getZ(), (float)Math.toDegrees(Mth.atan2(way.z, way.x)) - 90.0F, 1.0F, flight(way.horizontalDistance(), way.y, ticks)).passing(ticks + BURNS);
               this.markExactly(at.x, at.y, at.z, POOL, ticks, 1.0F, 0xFF7A2A, () -> this.burning(at));
            }
         }
         if (this.age >= 38) {
            this.done(40);
         }
      }

      private int pours(Vec3 at) {
         return Mth.clamp((int)Math.round(at.subtract(this.position()).horizontalDistance() / 0.8), 8, 22);
      }

      private void burning(Vec3 at) {
         this.level().playSound(null, at.x, at.y, at.z, SoundEvents.GLASS_BREAK, this.getSoundSource(), 1.2F, 0.7F);
         this.level().playSound(null, at.x, at.y, at.z, SoundEvents.FIRECHARGE_USE, this.getSoundSource(), 1.6F, 0.6F);
         this.patch(at.x, at.y, at.z, POOL, BURNS - 8, false);
         for (ServerPlayer player : this.hunters(60.0)) {
            if (flat(at.x, at.z, player) <= POOL && Math.abs(player.getY() - at.y) < 2.0) {
               Wounds.add(player, Wounds.Kind.BURN, this, 1);
            }
         }
      }

      /** A place for her shadow: across from her, this far from the hunter, in their sight and on the same floor. Null if there is none. */
      private Vec3 shadeBy(ServerPlayer hunter, double far) {
         double a = Math.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX());
         for (double turn : new double[] {0, 0.6, -0.6, 1.2, -1.2, 1.8, -1.8}) {
            for (double less : new double[] {0, 1.2}) {
               Vec3 at = new Vec3(hunter.getX() + Math.cos(a + turn) * (far - less), this.ground(hunter), hunter.getZ() + Math.sin(a + turn) * (far - less));
               if (this.stands(at) && this.open(new Vec3(hunter.getX(), at.y, hunter.getZ()), at) && (this.stage == null || Math.abs(this.stage.x(at.x)) < 7.2)) {
                  return at;
               }
            }
         }
         return null;
      }

      /** Her shadow stands up somewhere else, and then it is she who stands there. */
      private void swaps(ServerLevel level) {
         if (this.age == 1) {
            if (this.shade == null) {
               // only shown
               Vec3 at = this.ahead(4.0);
               this.shade = this.stands(at) ? at : this.position();
            }
            ServerPlayer hunter = this.nearest();
            float yaw = hunter == null ? this.yaw() : (float)Math.toDegrees(Mth.atan2(hunter.getZ() - this.shade.z, hunter.getX() - this.shade.x)) - 90.0F;
            this.lay("shade", this.shade, yaw, 1.0F, 0, 18);
            this.sound(SoundEvents.PLAYER_BREATH, 1.8F, 0.4F);
            level.playSound(null, this.shade.x, this.shade.y + 1, this.shade.z, SoundEvents.CHAIN_HIT, this.getSoundSource(), 1.6F, 1.6F);
         }
         if (this.age < 16) {
            if (this.age % 3 == 0) {
               level.sendParticles(ParticleTypes.SQUID_INK, this.shade.x, this.shade.y + 0.2, this.shade.z, 4, 0.4, 0.05, 0.4, 0.01);
            }
            return;
         }
         if (this.age == 16) {
            if (!this.stands(this.shade)) {
               this.shade = null;
               this.done(20);
               return;
            }
            this.unlay();
            this.warn("shade", this.position(), this.yaw(), 1.0F, 1, 24);
            this.teleportTo(this.shade.x, this.shade.y, this.shade.z);
            this.shade = null;
            this.turnTo(360.0F);
            this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.4F, 1.3F);
            this.sound(SoundEvents.CHAIN_HIT, 2.0F, 1.8F);
         }
         if (this.age >= 24) {
            this.shade = null;
            ServerPlayer hunter = this.nearest();
            if (hunter != null && flat(this.getX(), this.getZ(), hunter) < 3.8) {
               this.act(LEAP);
            } else {
               this.done(6);
            }
         }
      }

      private void swingLamp(ServerLevel level, int warned) {
         if (this.age == 1) {
            this.turnTo(120.0F);
            this.warn("arc", this.position(), this.yaw(), 3.5F, Floor02Shapes.AMBER, warned);
            this.sound(SoundEvents.CHAIN_STEP, 1.4F, 1.7F);
         }
         if (this.age == warned + 1) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.8F);
            this.sound(SoundEvents.FIRECHARGE_USE, 0.8F, 1.3F);
            this.strike(0, 3.5, 180.0F, 1.4F, 0.6);
            if (this.parried) {
               this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.6F, 1.0F);
               this.daze(40);
               return;
            }
         }
         if (this.age >= warned + 16) {
            this.done(45);
         }
      }

      private void longShadow(ServerLevel level) {
         Floor02Fight fight = this.fight();
         if (this.age == 1) {
            this.hands.clear();
            this.sound(SoundEvents.PLAYER_BREATH, 1.8F, 0.5F);
            List<ServerPlayer> hunters = this.hunters(26.0);
            if (fight != null && hunters.isEmpty()) {
               // looked at by nobody who can be hurt
               this.hands.addAll(fight.cloths(this.stage.x(this.getX()), this.stage.z(this.getZ()), 12).stream().limit(3).toList());
            }
            int most = hunters.size() < 2 ? 3 : 1;
            for (ServerPlayer hunter : hunters) {
               if (fight != null && this.hands.size() < 4) {
                  this.cloths(hunter).stream().filter(f -> !this.hands.contains(f)).limit(most).forEach(this.hands::add);
               }
            }
            for (Floor02Fight.Front front : this.hands) {
               front.set(Floor02Fight.HAND);
               this.warn("hatch", this.stage.world(front.x, 0, front.z), front.side * 90, 1.0F, 0, 24);
               this.stage.sound(SoundEvents.WOOL_STEP, front.x, 2, front.z, 1.6F, 0.5F);
            }
         }
         if (this.age == 25) {
            for (Floor02Fight.Front front : this.hands) {
               if (front.state() != Floor02Fight.HAND) {
                  // torn down before it could close
                  continue;
               }
               this.stage.sound(SoundEvents.PLAYER_ATTACK_SWEEP, front.x, 1, front.z, 1.6F, 0.5F);
               Vec3 mid = this.stage.world(front.side * 6.0, 0.8, front.z);
               level.sendParticles(ParticleTypes.SQUID_INK, mid.x, mid.y, mid.z, 26, 0.6, 0.4, 0.9, 0.02);
               for (ServerPlayer player : this.hunters(40.0)) {
                  double x = this.stage.x(player.getX()) * front.side, z = this.stage.z(player.getZ()) - front.z;
                  if (x > 4.3 && x < 8.0 && Math.abs(z) < 2.2 && this.stage.y(player.getY()) < 3.0) {
                     if (this.burnt(player, 1.3F)) {
                        // out from the cloth, towards the runner
                        this.thrown(player, mid.x + (mid.x - this.stage.world(0, 0, 0).x) * 0.5, player.getZ(), 0.7);
                     }
                  }
               }
            }
         }
         if (this.age >= 40) {
            this.letGo();
            this.done(30);
         }
      }

      /** A wave of white that runs out over the floor. Whoever it reaches is not healed for five seconds. */
      private void hushed(ServerLevel level) {
         if (this.age == 1) {
            this.waved.clear();
            this.warn("ring", this.position(), 0, 1.4F, Floor02Shapes.WHITE, 28);
            this.sound(SoundEvents.PLAYER_BREATH, 2.4F, 1.6F);
         }
         if (this.age < 24) {
            this.turnTo(8.0F);
         }
         if (this.age == 28) {
            this.warn("hush", this.position(), 0, 12.0F, 0, 16);
            this.sound(SoundEvents.PLAYER_BREATH, 3.0F, 1.9F);
            this.sound(SoundEvents.WARDEN_SONIC_CHARGE, 0.6F, 1.7F);
         }
         if (this.age > 28 && this.age <= 44) {
            double r = (this.age - 28) * 0.75;
            for (ServerPlayer player : this.hunters(16.0)) {
               double far = flat(this.getX(), this.getZ(), player);
               if (this.waved.contains(player) || far > r + 0.5 || far < r - 1.1) {
                  continue;
               }
               if (!player.onGround() && player.getY() > this.getY() + 0.35 || this.covered(player)) {
                  continue;
               }
               this.waved.add(player);
               if (this.burnt(player, 1.0F)) {
                  Floor02Hush.hush(player, 100);
                  this.thrown(player, this.getX(), this.getZ(), 0.5);
               }
            }
         }
         if (this.age >= 56) {
            this.done(40);
         }
      }

      private boolean covered(ServerPlayer player) {
         return this.level().clip(new ClipContext(this.position().add(0, 0.4, 0), player.position().add(0, 0.4, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS;
      }

      /** She bows over a bed. Struck hard enough meanwhile she lets them sleep. */
      private void round(ServerLevel level) {
         if (this.age == 1) {
            this.before = this.getHealth();
            this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.6F, 0.6F);
         }
         if (this.patient != null && this.patient.isAlive() && this.age < 40) {
            Vec3 to = this.stage.world(this.patient.side() * 5.6, 0, this.patient.front.z);
            if (Math.hypot(to.x - this.getX(), to.z - this.getZ()) > 0.8) {
               if (this.age % 5 == 1) {
                  this.getNavigation().moveTo(to.x, to.y, to.z, 1.6);
               }
            } else {
               this.getNavigation().stop();
               this.face(this.patient.getX(), this.patient.getZ(), 14.0F);
            }
         }
         if (this.age < 60) {
            if (this.patient != null && this.before - this.getHealth() >= this.getMaxHealth() * 0.15F) {
               this.sound(SoundEvents.CANDLE_EXTINGUISH, 1.6F, 0.8F);
               this.patient = null;
               this.daze(40);
            }
            return;
         }
         if (this.patient != null && this.patient.isAlive()) {
            this.patient.rouse();
         }
         this.patient = null;
         this.done(30);
      }

      /** Her lamp goes out and she with it: behind the one cloth that is dark. */
      private void hide(ServerLevel level) {
         Floor02Fight.Front front = this.behind;
         if (this.age == 1) {
            this.flag(OUT, true);
            this.sound(SoundEvents.CANDLE_EXTINGUISH, 2.0F, 0.7F);
         }
         if (front == null) {
            // only shown, or nowhere to go
            if (this.age >= 60) {
               this.flag(OUT, false);
               this.done(20);
            }
            return;
         }
         if (this.age == 14) {
            level.sendParticles(ParticleTypes.LARGE_SMOKE, this.getX(), this.getY() + 1.6, this.getZ(), 40, 0.5, 1.0, 0.5, 0.01);
            this.flag(GONE, true);
            Vec3 to = this.stage.world(front.side * 8.7, 0, front.z);
            this.setPos(to.x, to.y, to.z);
            front.set(Floor02Fight.DARK);
         }
         if (this.age > 14) {
            this.setDeltaMovement(Vec3.ZERO);
            if (this.age % 30 == 0) {
               this.sound(SoundEvents.CHAIN_HIT, 1.0F, 1.7F);
            }
         }
         if (this.age >= 160) {
            this.behind = null;
            this.flag(GONE, false);
            this.flag(OUT, false);
            this.fight().open(front);
            Vec3 to = this.stage.world(front.side * 6.2, 0, front.z);
            this.setPos(to.x, to.y, to.z);
            this.act(LEAP);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.unlay();
         this.flag(GONE, false);
         this.sound(SoundEvents.BELL_BLOCK, 2.0F, 0.5F);
         this.letGo();
      }

      private void letGo() {
         for (Floor02Fight.Front front : this.hands) {
            if (front.state() == Floor02Fight.HAND) {
               front.set(Floor02Fight.SHUT);
            }
         }
         this.hands.clear();
      }
   }
}
