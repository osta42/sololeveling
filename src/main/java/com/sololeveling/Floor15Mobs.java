package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** The garrison of the Bleeding Pens: the young, the tapped and the beater (docs/floors/15-bleeding-pens.md, 6). */
public final class Floor15Mobs {
   public static final int NIP = 10, HOP = 11, CALL = 12, SNAP = 13, HOOK = 14, SKIM = 15, PLOUGH = 16, DOWNBEAT = 17, DROP = 18, GALE = 19, TEAR = 20, DAZED = 21, FALL = 22;
   /** Since the mob overhaul. The young: three pull a hunter down, cling, are shaken off, come down from a ledge or a wall. The tapped: spills, swings on its line. The beater: snatches, carries up, comes down, flies over. */
   public static final int PULL = 23, LATCH = 24, ROLL = 25, PERCH = 26, LEAK = 27, SWING = 28, SNATCH = 29, CARRY = 30, SETTLE = 31, OVER = 32;
   private static final int GOLD = 0xFFD070, ORANGE = 0xFF9A3C, VIOLET = 0xA764FF;
   /** Flags: furious; which side it strikes from (on: its left); its blow was turned aside; still on its line; guarding a young one. */
   public static final int FURY = 0, SIDE = 1, PARRIED = 2, TIED = 3, GUARD = 4;
   /** How far a line lets a drake go from its post. */
   static final double LINE = 14.0;

   private Floor15Mobs() {
   }

   /** What all of them share: they find their way round the mews, and go down gently. */
   abstract static class Drake extends FloorMob {
      private int fallen;
      private double lastX, lastZ;
      private int still, setBack;

      Drake(EntityType<? extends Drake> type, Level level) {
         super(type, level);
      }

      Floor15Fight fight() {
         return this.stage == null ? null : Floor15Fight.of(this.stage);
      }

      @Override
      public AABB getBoundingBoxForCulling() {
         return this.getBoundingBox().inflate(this.reach());
      }

      double reach() {
         return 5.0;
      }

      /** Which of the four ways round the arena a place lies on: 0 west, 1 the brood room, 2 east, 3 the south walk; -1 elsewhere. */
      private static int side(double x, double z) {
         return z <= -56.5 ? 1 : z >= 36.5 ? 3 : x < -44 ? 0 : x > 44 ? 2 : -1;
      }

      private static final double[][] CORNERS = {{-51, -62}, {51, -62}, {51, 42}, {-51, 42}};

      /** As {@link #stalk}, but round the corners of the mews, which are too far for the game's own way-finding. */
      void hunt(ServerPlayer hunter, double near, double speed) {
         if (this.stage == null) {
            this.stalk(hunter, near, speed);
            return;
         }
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
         int mine = side(x, z), theirs = side(hx, hz);
         if (mine < 0 || theirs < 0 || mine == theirs || Math.hypot(hx - x, hz - z) < 20) {
            this.stalk(hunter, near, speed);
         } else {
            // corner i lies between side i and side i + 1
            int turn = Math.floorMod(theirs - mine, 4), corner;
            if (turn == 2) {
               double[] on = CORNERS[mine], back = CORNERS[Math.floorMod(mine - 1, 4)], on2 = CORNERS[Math.floorMod(mine + 1, 4)], back2 = CORNERS[Math.floorMod(mine - 2, 4)];
               double a = Math.hypot(on[0] - x, on[1] - z) + Math.hypot(on2[0] - hx, on2[1] - hz), b = Math.hypot(back[0] - x, back[1] - z) + Math.hypot(back2[0] - hx, back2[1] - hz);
               corner = a <= b ? mine : Math.floorMod(mine - 1, 4);
            } else {
               corner = turn == 1 ? mine : Math.floorMod(mine - 1, 4);
            }
            double[] c = CORNERS[corner];
            if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
               Vec3 to = this.stage.world(c[0], 0, c[1]);
               if (Math.hypot(c[0] - x, c[1] - z) < 4) {
                  // round it, into the way they are on
                  double[] far = CORNERS[turn == 1 || turn == 2 && corner == mine ? Math.floorMod(corner + 1, 4) : Math.floorMod(corner - 1, 4)];
                  to = this.stage.world(c[0] + Math.clamp(far[0] - c[0], -14, 14), 0, c[1] + Math.clamp(far[1] - c[1], -14, 14));
               }
               this.getNavigation().moveTo(to.x, to.y, to.z, speed);
            }
         }
         this.unstick(hunter, near, new double[] {x, z});
      }

      /** What gets nowhere for six seconds is set down where it can go on. */
      private void unstick(ServerPlayer hunter, double near, double[] at) {
         if (Math.hypot(at[0] - this.lastX, at[1] - this.lastZ) > 0.8 || this.distanceTo(hunter) < near + 3.0) {
            this.lastX = at[0];
            this.lastZ = at[1];
            this.still = 0;
         } else if (++this.still > 120) {
            this.still = 0;
            Vec3 to = null;
            if (this.setBack++ % 2 == 0) {
               for (int i = 0; i < 16 && to == null; i++) {
                  double a = Math.PI * i / 8, r = i < 8 ? 7 : 4;
                  Vec3 p = new Vec3(hunter.getX() + Math.cos(a) * r, this.stage.middle.getY(), hunter.getZ() + Math.sin(a) * r);
                  int part = Floor15Hall.area((int)Math.round(this.stage.x(p.x)), 0, (int)Math.round(this.stage.z(p.z)));
                  if (part != 0 && this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(p))) {
                     to = p;
                  }
               }
            }
            if (to == null) {
               to = this.start();
            }
            ((ServerLevel)this.level()).sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 1, this.getZ(), 20, 0.8, 0.8, 0.8, 0.02);
            this.moveTo(to.x, to.y, to.z, this.getYRot(), 0);
            this.getNavigation().stop();
            ((ServerLevel)this.level()).sendParticles(ParticleTypes.POOF, to.x, to.y + 1, to.z, 20, 0.8, 0.8, 0.8, 0.02);
         }
      }

      private Vec3 start;

      Vec3 start() {
         return this.start == null ? this.position() : this.start;
      }

      @Override
      protected void always(ServerLevel level) {
         if (this.start == null) {
            this.start = this.position();
         }
         super.always(level);
         this.burning();
      }

      // ------------------------------------------------------------- places, leaps, spilled blood

      /** Its body has room there. */
      boolean free(Vec3 at) {
         return this.level().noCollision(this, this.getDimensions(this.getPose()).makeBoundingBox(at.add(0, 0.05, 0)));
      }

      /** Its body has room there, ground is under it, and it may go there. */
      boolean stands(Vec3 at) {
         return this.free(at) && !this.free(at.add(0, -0.4, 0)) && this.within(at)
            && (this.stage == null || Floor15Hall.area((int)Math.round(this.stage.x(at.x)), Math.max(0, (int)Math.floor(this.stage.y(at.y) + 0.1)), (int)Math.round(this.stage.z(at.z))) != 0);
      }

      /** Whether anything holds it back from there. */
      boolean within(Vec3 at) {
         return true;
      }

      /** Which way round it goes; it changes after a blow. */
      int way = 1;

      /** Walks round a hunter at this distance, not at them. False if there is no room to. */
      boolean round(ServerPlayer hunter, double radius, double speed) {
         if (this.tickCount % 8 != 0 && !this.getNavigation().isDone()) {
            return true;
         }
         double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int turn = 0; turn < 2; turn++) {
            for (double by : new double[] {0.8, 0.4, 0.0}) {
               Vec3 at = new Vec3(hunter.getX() + Math.cos(a + this.way * by) * radius, this.getY(), hunter.getZ() + Math.sin(a + this.way * by) * radius);
               if (at.distanceToSqr(this.position()) > 1.0 && this.stands(at) && this.getNavigation().moveTo(at.x, at.y, at.z, speed)) {
                  return true;
               }
            }
            this.way = -this.way;
         }
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 10);
         return false;
      }

      /** Goes there this tick, no faster than so many blocks; its own weight does not count meanwhile. */
      void carry(Vec3 to, double most) {
         Vec3 by = to.subtract(this.position());
         double l = by.length();
         this.setDeltaMovement(l > most ? by.scale(most / l) : by);
         this.hasImpulse = true;
         this.fallDistance = 0;
      }

      /** As {@link #carry}, on its feet. */
      void slide(double x, double z, double most) {
         double dx = x - this.getX(), dz = z - this.getZ(), l = Math.hypot(dx, dz), by = l > most ? most / l : 1;
         this.setDeltaMovement(dx * by, this.getDeltaMovement().y, dz * by);
         this.hasImpulse = true;
      }

      /** A place on the way from one to another, over a bow this high. */
      static Vec3 bow(Vec3 from, Vec3 to, double u, double high) {
         return from.lerp(to, u).add(0, high * Math.sin(Math.PI * u), 0);
      }

      private final List<double[]> pools = new ArrayList<>();

      /** Violet blood on the floor: it burns for four seconds. */
      void pool(double x, double y, double z) {
         if (this.stage != null) {
            this.pools.add(new double[] {x, y, z, 80});
            this.stage.prop("ember", this.stage.x(x), this.stage.y(y), this.stage.z(z), this.random.nextInt(360), 0).passing(80);
         }
      }

      private void burning() {
         if (this.pools.isEmpty()) {
            return;
         }
         this.pools.removeIf(p -> --p[3] <= 0);
         if (this.tickCount % 12 == 0) {
            for (ServerPlayer player : this.hunters(48)) {
               for (double[] p : this.pools) {
                  if (flat(p[0], p[2], player) < 1.8 && Math.abs(player.getY() - p[1]) < 1.4) {
                     if (this.burnt(player, 0.15F) && Wounds.stacks(player, Wounds.Kind.BURN) == 0) {
                        Wounds.add(player, Wounds.Kind.BURN, this, 1);
                     }
                     break;
                  }
               }
            }
         }
      }

      /** Whom {@link #sweep} has just hit. */
      final List<ServerPlayer> hit = new ArrayList<>();

      /** Everyone in a part of a ring about it, turned from where it looks: blows that a weapon can turn aside, or not. */
      int sweep(float turned, double reach, float arc, float power, boolean parry) {
         this.hit.clear();
         for (ServerPlayer player : this.hunters(reach + 4.0)) {
            float to = (float)Math.toDegrees(Mth.atan2(player.getZ() - this.getZ(), player.getX() - this.getX())) - 90.0F;
            if (flat(this.getX(), this.getZ(), player) > reach + 0.4 || Math.abs(player.getY() - this.getY()) > 4.0 || Math.abs(Mth.wrapDegrees(to - this.getYRot() - turned)) > arc / 2.0F || !this.sees(player)) {
               continue;
            }
            if (parry ? Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power)) : this.burnt(player, power)) {
               Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * Math.clamp(power, 0.6, 1.2), 0.36);
               this.hit.add(player);
            }
         }
         return this.hit.size();
      }

      /** Nothing solid stands between: a pillar, a partition, a drum. */
      boolean sees(ServerPlayer player) {
         return this.level().clip(new ClipContext(this.position().add(0, 1.4, 0), player.position().add(0, 1.0, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
      }

      // ------------------------------------------------------------- going down

      @Override
      public void die(DamageSource source) {
         super.die(source);
         if (!this.level().isClientSide && this.isDeadOrDying()) {
            this.act(FALL);
            this.getNavigation().stop();
            this.clearFloor();
            this.pools.clear();
            this.down();
         }
      }

      /** Without a floor round it, only for a picture: it plays it through. */
      void shown() {
         if (this.age >= 70) {
            this.done(20);
         }
      }

      /** It has just been beaten. */
      void down() {
      }

      /** It is gone: what is left where it lay. */
      void gone() {
      }

      @Override
      protected void tickDeath() {
         // no red flush and no shards: they lie down
         if (this.level().isClientSide) {
            return;
         }
         if (++this.fallen >= this.dying()) {
            this.gone();
            this.remove(RemovalReason.KILLED);
         }
      }
   }

   // ---------------------------------------------------------------- the young

   public static final class Eyas extends Drake {
      /** The number on its tag, 7 to 10: an empty cradle has the same. */
      int number = 7;
      private int callAgain, hopAgain, pullAgain = 40, perchAgain = 60;
      /** Pulling one down: from which side it comes, whether it has tried, whether it is the one that holds, and how many there were. */
      private double from;
      private boolean lead, tried, holds;
      private int many;
      private ServerPlayer on;
      /** Up on a ledge or a wall, and down again. */
      private Vec3 perch, leftFrom, aim;
      private boolean struck;

      public Eyas(EntityType<? extends Eyas> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "eyas";
      }

      /** Its number is its form: the art shows it. */
      void number(int n) {
         this.number = n;
         this.form(n);
      }

      @Override
      protected int waking() {
         return 16;
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.FOX_SNIFF, 1.0F, 1.3F);
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hurt = super.hurt(source, amount);
         if (hurt && !this.level().isClientSide) {
            this.sound(SoundEvents.PARROT_AMBIENT, 1.0F, 0.7F);
            Floor15Fight fight = this.fight();
            if (!this.struck && fight != null) {
               this.struck = true;
               fight.youngStruck();
            }
            if (this.act() == CALL && this.isAlive()) {
               this.done(20);
            } else if (this.act() == LATCH && this.isAlive()) {
               // struck off, by whoever it hangs on too
               this.letGo();
               this.act(ROLL);
            }
         }
         return hurt;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.callAgain--;
         this.hopAgain--;
         this.pullAgain--;
         this.perchAgain--;
         if (this.callAgain <= 0 && this.getHealth() < this.getMaxHealth() * 0.5F && this.guard() != null) {
            this.callAgain = 200;
            this.act(CALL);
            return;
         }
         if (this.stage != null && this.gap <= 0 && this.pullAgain <= 0 && distance < 6.0 && Math.abs(hunter.getY() - this.getY()) < 1.2 && Holds.can(hunter) && this.sees(hunter) && this.pull(level, hunter)) {
            return;
         }
         if (this.stage != null && this.perchAgain <= 0 && this.gap < 24 && distance > 2.0 && distance < 7.5 && Math.abs(hunter.getY() - this.getY()) < 1.5) {
            this.perchAgain = 50;
            this.perch = this.perch(hunter);
            if (this.perch != null) {
               this.perchAgain = 170;
               this.act(PERCH);
               return;
            }
         }
         if (this.gap > 12 && distance < 4.5) {
            // in and out
            if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
               double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + (this.getId() % 2 == 0 ? 0.6 : -0.6);
               this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * 6, this.getY(), hunter.getZ() + Math.sin(a) * 6, 1.1);
            }
            return;
         }
         this.hunt(hunter, 1.7, 1.0);
         if (this.gap <= 0 && Math.abs(hunter.getY() - this.getY()) < 2.0) {
            if (distance < 2.2) {
               this.act(NIP);
            } else if (this.hopAgain <= 0 && distance > 2.8 && distance < 5.0 && this.off(hunter) < 25 && this.sees(hunter)) {
               this.hopAgain = 90;
               this.act(HOP);
            }
         }
      }

      /** All the young near a hunter go for them together, each from its own side. */
      private boolean pull(ServerLevel level, ServerPlayer hunter) {
         List<Eyas> crew = level.getEntitiesOfClass(Eyas.class, hunter.getBoundingBox().inflate(9.0, 2.0, 9.0), one -> one != this && one.isAlive() && one.act() == REST && one.stage == this.stage && one.pullAgain <= 0 && !Combat.staggered(one));
         if (crew.isEmpty()) {
            return false;
         }
         crew = new ArrayList<>(crew.subList(0, Math.min(3, crew.size())));
         crew.add(0, this);
         double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int i = 0; i < crew.size(); i++) {
            Eyas one = crew.get(i);
            one.from = a + Math.PI * 2 * i / crew.size();
            one.lead = i == 0;
            one.tried = false;
            one.pullAgain = 260;
            one.on = hunter;
            one.prey(hunter);
            one.act(PULL);
         }
         return true;
      }

      private List<Eyas> latched() {
         return this.level().getEntitiesOfClass(Eyas.class, this.getBoundingBox().inflate(4.0), one -> one.isAlive() && one.act() == LATCH && one.on == this.on);
      }

      private void letGo() {
         if (this.holds) {
            this.holds = false;
            Holds.drop(this);
         }
      }

      /** They have the hunter on the ground, and all tear at once. */
      private void torn(ServerPlayer player) {
         this.holds = false;
         if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(this.many >= 3 ? 1.4F : 1.0F))) {
            Wounds.add(player, Wounds.Kind.BLEED, this, this.many >= 3 ? 2 : 1);
            Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this), 0.3);
         }
         this.sound(SoundEvents.FOX_BITE, 1.4F, 0.8F);
         for (Eyas one : this.latched()) {
            one.done(44);
         }
      }

      /** A ledge near by to spring up on, or a wall to hang on for a moment; null if there is neither. */
      private Vec3 perch(ServerPlayer hunter) {
         List<Vec3> ledges = new ArrayList<>(), walls = new ArrayList<>();
         Vec3 eye = this.position().add(0, 0.9, 0);
         for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16, dx = Math.cos(a), dz = Math.sin(a);
            for (double r = 2.0; r <= 5.0; r += 1.0) {
               for (int up = 1; up <= 3; up++) {
                  Vec3 at = new Vec3(this.getX() + dx * r, Math.floor(this.getY() + 0.1) + up, this.getZ() + dz * r);
                  if (this.good(at, hunter) && this.stands(at) && this.clear(this.position().add(0, up + 0.9, 0), at.add(0, 0.9, 0))) {
                     ledges.add(at);
                  }
               }
            }
            BlockHitResult wall = this.level().clip(new ClipContext(eye, eye.add(dx * 6, 0, dz * 6), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (wall.getType() == HitResult.Type.BLOCK && wall.getDirection().getAxis().isHorizontal()) {
               Vec3 at = wall.getLocation().add(wall.getDirection().getStepX() * 0.66, 0, wall.getDirection().getStepZ() * 0.66);
               at = new Vec3(at.x, this.getY() + 2.3, at.z);
               // the wall must go on up there
               if (this.good(at, hunter) && this.free(at) && !this.clear(at.add(0, 0.5, 0), at.add(wall.getDirection().getStepX() * -1.1, 0.5, wall.getDirection().getStepZ() * -1.1))) {
                  walls.add(at);
               }
            }
         }
         List<Vec3> all = ledges.isEmpty() ? walls : ledges;
         this.flag(SIDE, ledges.isEmpty());
         return all.isEmpty() ? null : all.get(this.random.nextInt(all.size()));
      }

      private boolean good(Vec3 at, ServerPlayer hunter) {
         double far = flat(at.x, at.z, hunter);
         return far > 2.4 && far < 8.0;
      }

      private boolean clear(Vec3 a, Vec3 b) {
         return this.level().clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS;
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == PULL) {
            this.act(ROLL);
         }
      }

      /** What the young do since the overhaul. */
      private void together(ServerLevel level, int act) {
         switch (act) {
            case PULL -> {
               if (this.on == null || !Fight.fair(this.on) || this.distanceTo(this.on) > 14) {
                  this.done(24);
                  return;
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.FOX_AGGRO, 1.2F, 0.9F);
               }
               if (this.age < 20) {
                  // each to its own side, low, eyes on them
                  this.face(this.on.getX(), this.on.getZ(), 24);
                  if (this.age < 17) {
                     this.slide(this.on.getX() + Math.cos(this.from) * 2.7, this.on.getZ() + Math.sin(this.from) * 2.7, 0.36);
                  } else {
                     this.slide(this.getX(), this.getZ(), 0);
                  }
                  if (this.lead && this.age % 3 == 1) {
                     circle(level, this.on.getX(), this.on.getY() + 0.15, this.on.getZ(), 1.6, GOLD, 16);
                  }
                  if (this.age == 15) {
                     this.sound(SoundEvents.PARROT_AMBIENT, 1.4F, 0.6F);
                  }
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.FOX_BITE, 1.0F, 0.9F);
                  this.lunge(0.55, 0.2);
               }
               if (this.age > 20 && this.age < 28 && !this.tried && flat(this.getX(), this.getZ(), this.on) < 1.5 && Math.abs(this.on.getY() - this.getY()) < 1.5) {
                  this.tried = true;
                  boolean landed = Fight.hurt(this.on, this.damageSources().mobAttack(this), this.power(0.5F));
                  if (this.act() == PULL && landed) {
                     this.holds = false;
                     this.act(LATCH);
                     return;
                  }
               }
               if (this.act() == PULL && this.age >= 38) {
                  this.done(36);
               }
            }
            case LATCH -> {
               if (this.on == null || !Fight.fair(this.on) || this.on.level() != this.level() || this.distanceTo(this.on) > 3.5) {
                  this.letGo();
                  this.done(30);
                  return;
               }
               this.face(this.on.getX(), this.on.getZ(), 30);
               if (this.holds) {
                  this.slide(this.getX(), this.getZ(), 0);
               } else {
                  this.slide(this.on.getX() + Math.cos(this.from) * 0.95, this.on.getZ() + Math.sin(this.from) * 0.95, 0.5);
               }
               List<Eyas> all = this.latched();
               if (this.holds) {
                  if (all.size() < 2) {
                     Holds.drop(this);
                  }
                  if (Holds.of(this) == null) {
                     // a friend's blow, or too few left to hold anyone
                     this.holds = false;
                     this.act(ROLL);
                     return;
                  }
               } else if (this.age >= 4 && this.age < 10 && all.size() >= 2 && all.stream().noneMatch(one -> one.holds) && all.stream().allMatch(one -> one.getId() >= this.getId())) {
                  this.many = all.size();
                  if (Holds.seize(this, this.on, this.many >= 3 ? 34 : 24, 0.9, 0.0, this::torn)) {
                     this.holds = true;
                     this.sound(SoundEvents.WOOL_BREAK, 1.4F, 0.6F);
                  }
               }
               if (this.age % 10 == 5) {
                  this.sound(SoundEvents.FOX_BITE, 0.8F, 1.3F);
                  this.burnt(this.on, 0.15F);
               }
               if (this.age >= 50 || this.age >= 14 && !this.holds && all.stream().noneMatch(one -> one.holds)) {
                  this.letGo();
                  this.done(36);
               }
            }
            case ROLL -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.PARROT_AMBIENT, 1.2F, 0.8F);
                  this.lunge(-0.4, 0.22);
               }
               if (this.age >= 32) {
                  this.done(24);
               }
            }
            case PERCH -> this.perched(level);
            default -> this.done(20);
         }
      }

      private void perched(ServerLevel level) {
         ServerPlayer hunter = this.nearest();
         if (this.perch == null) {
            this.done(20);
            return;
         }
         if (this.age < 8) {
            this.face(this.perch.x, this.perch.z, 30);
         }
         if (this.age == 8) {
            this.leftFrom = this.position();
            this.sound(SoundEvents.WOOL_BREAK, 1.0F, 0.9F);
         }
         if (this.age > 8 && this.age <= 18) {
            this.carry(bow(this.leftFrom, this.perch, (this.age - 8) / 10.0, 0.7), 1.1);
         }
         if (this.age == 19 && this.position().distanceTo(this.perch) > 1.3) {
            // something was in its way
            this.done(16);
            return;
         }
         if (this.age > 18 && this.age <= 36) {
            // it hangs there by its claws, or sits
            this.setDeltaMovement(0, this.flag(SIDE) ? 0 : Math.min(0, this.getDeltaMovement().y), 0);
            if (hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 24);
            }
         }
         if (this.age == 24) {
            this.aim = null;
            if (hunter == null || flat(this.getX(), this.getZ(), hunter) > 10 || !this.sees(hunter)) {
               this.done(16);
               return;
            }
            this.aim = new Vec3(hunter.getX(), Math.min(hunter.getY(), this.getY()), hunter.getZ());
            this.sound(SoundEvents.PARROT_AMBIENT, 1.4F, 0.7F);
         }
         if (this.aim == null) {
            return;
         }
         if (this.age >= 24 && this.age < 46 && this.age % 3 == 0) {
            circle(level, this.aim.x, this.aim.y + 0.15, this.aim.z, 2.1, GOLD, 18);
         }
         if (this.age == 36) {
            this.leftFrom = this.position();
            this.sound(SoundEvents.FOX_AGGRO, 1.1F, 1.2F);
         }
         if (this.age > 36 && this.age <= 46) {
            this.carry(bow(this.leftFrom, this.aim, (this.age - 36) / 10.0, 0.6), 1.3);
         }
         if (this.age == 46) {
            this.setDeltaMovement(Vec3.ZERO);
            this.sweep(0, 2.1, 360, 0.9F, true);
            level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 16, 0.7, 0.1, 0.7, 0.05);
         }
         if (this.age >= 62) {
            this.done(26);
         }
      }

      private Grown guard() {
         if (this.stage == null) {
            return null;
         }
         Grown best = null;
         for (int g = 1; g <= 4; g++) {
            for (FloorMob mob : this.stage.group(g)) {
               if (mob instanceof Grown one && one.distanceTo(this) < 16 && !one.flag(TIED) && (best == null || one.distanceTo(this) < best.distanceTo(this))) {
                  best = one;
               } else if (mob instanceof Grown one && one.distanceTo(this) < 12 && best == null) {
                  best = one;
               }
            }
         }
         return best;
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (act >= PULL) {
            if (this.stage == null) {
               this.shown();
            } else {
               this.together(level, act);
            }
            return;
         }
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case NIP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.FOX_AGGRO, 0.8F, 1.5F);
               }
               if (this.age < 9 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12);
               }
               if (this.age == 12) {
                  this.lunge(0.3, 0.05);
                  this.swing(2.2, 70, 0.6F);
                  this.sound(SoundEvents.FOX_BITE, 1.0F, 1.2F);
               }
               if (this.age >= 24) {
                  this.done(34);
               }
            }
            case HOP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_BREAK, 1.0F, 0.6F);
               }
               if (this.age < 8 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 14);
               }
               if (this.age == 18) {
                  this.sound(SoundEvents.FOX_AGGRO, 1.0F, 1.2F);
                  this.lunge(0.56, 0.36);
               }
               if (this.age == 26) {
                  this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1, 0.2));
                  this.sweep(0, 2.1, 360, 0.9F, true);
                  level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 14, 0.6, 0.1, 0.6, 0.05);
               }
               if (this.age >= 56) {
                  this.done(20);
               }
            }
            case FALL -> {
               if (this.age >= 90) {
                  this.done(20);
               }
            }
            case CALL -> {
               if (this.age % 7 == 1) {
                  this.sound(SoundEvents.PARROT_AMBIENT, 1.4F, 0.6F + this.age * 0.012F);
               }
               if (this.age == 24) {
                  Grown guard = this.guard();
                  if (guard != null) {
                     guard.guard(this);
                  }
               }
               if (this.age >= 30) {
                  this.done(20);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      void down() {
         this.sound(SoundEvents.FOX_SLEEP, 1.2F, 1.2F);
      }

      @Override
      void gone() {
         if (this.stage != null) {
            FloorProp asleep = this.stage.prop("eyas", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yBodyRot, this.number);
            Floor15Fight fight = this.fight();
            if (fight != null) {
               fight.young.add(asleep);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the grown: each on its line

   /** A grown drake: bled through a line from its collar to a post. */
   abstract static class Grown extends Drake {
      private Vec3 post;
      private FloorProp tap;
      private boolean loosed;
      private int guarding;
      private Eyas ward;

      Grown(EntityType<? extends Grown> type, Level level) {
         super(type, level);
      }

      /** Ties it to a post, whose thing draws the line. */
      void tie(FloorProp tap) {
         this.tap = tap;
         this.post = tap.position();
         this.flag(TIED, true);
         tap.state(this.getId() * 4);
      }

      boolean tied() {
         return this.flag(TIED);
      }

      Vec3 post() {
         return this.post;
      }

      boolean guards() {
         return this.guarding > 0;
      }

      @Override
      boolean within(Vec3 at) {
         return !this.tied() || Math.hypot(at.x - this.post.x, at.z - this.post.z) < LINE - 1.0;
      }

      /** Its tap was shut: the line falls off by itself, and it does not know what to do. */
      void shut() {
         if (!this.tied() || !this.isAlive()) {
            return;
         }
         this.loosed = true;
         this.untie(1);
         if (!this.asleep()) {
            this.act(DAZED);
         }
      }

      /** Comes loose by itself: it has to come to the hunters. */
      void tearLoose() {
         if (this.tied() && this.isAlive()) {
            if (this.asleep()) {
               this.rouse();
            }
            this.wantsLoose = true;
         }
      }

      private boolean wantsLoose;

      private void untie(int how) {
         this.flag(TIED, false);
         if (this.tap != null) {
            this.tap.state(this.getId() * 4 + how);
         }
      }

      void guard(Eyas ward) {
         if (this.asleep()) {
            this.rouse();
         }
         this.ward = ward;
         this.guarding = 80;
         this.flag(GUARD, true);
      }

      @Override
      protected float power(float share) {
         // even furious, no single blow above the heaviest
         return super.power(this.flag(FURY) ? Math.min(1.6F, share * 1.25F) : share);
      }

      @Override
      protected void done(int gap) {
         super.done(this.flag(FURY) ? gap * 3 / 4 : gap);
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != TEAR;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.flag(GUARD) ? amount * 0.75F : amount);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.guarding > 0 && --this.guarding == 0) {
            this.flag(GUARD, false);
            this.ward = null;
         }
         if (this.tied()) {
            double dx = this.getX() - this.post.x, dz = this.getZ() - this.post.z, far = Math.hypot(dx, dz);
            if (far > LINE) {
               // the line holds it
               double by = Math.min(0.6, far - LINE);
               this.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(-dx / far * by, 0, -dz / far * by));
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.2, 1, 0.2));
            }
            int act = this.act();
            if ((this.wantsLoose || this.getHealth() <= this.getMaxHealth() * 0.5F) && act != SLEEP && act != WAKE && act != TEAR && act != REEL && this.isAlive()) {
               this.wantsLoose = false;
               this.act(TEAR);
            }
            if (this.tickCount % 40 == 0) {
               this.level().playSound(null, this.post.x, this.post.y + 1, this.post.z, SoundEvents.GLASS_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 0.5F, 1.7F);
            }
         }
      }

      /** One tick of what all grown ones do; true if it was that. */
      boolean common(ServerLevel level, int act) {
         if (act == TEAR) {
            if (this.age == 1) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
            }
            if (this.age == 12) {
               if (this.tied()) {
                  this.untie(2);
                  this.sound(SoundEvents.GLASS_BREAK, 1.6F, 0.7F);
                  Fx.shards(level, this.getX(), this.getY() + this.getBbHeight() * 0.8, this.getZ(), 26, 0.7, 0.4, 0xA764FF);
               }
               this.flag(FURY, true);
               this.sound(SoundEvents.PHANTOM_HURT, 1.6F, 0.5F);
            }
            if (this.age >= 22) {
               this.done(10);
            }
            return true;
         }
         if (act == DAZED) {
            if (this.age == 1) {
               this.sound(SoundEvents.SNIFFER_IDLE, 1.3F, 1.1F);
            }
            if (this.age >= 60) {
               this.done(12);
            }
            return true;
         }
         if (act == FALL) {
            // only for a picture
            if (this.age >= 60) {
               this.done(12);
            }
            return true;
         }
         return false;
      }

      /** Walks: before the young one that called, round the end of its line, or to the hunter. */
      void roam(ServerPlayer hunter, double near, double speed) {
         if (this.guarding > 0 && this.ward != null && this.ward.isAlive()) {
            Vec3 to = this.ward.position().add(hunter.position().subtract(this.ward.position()).normalize().scale(2.4));
            if (this.distanceToSqr(to) > 4 && this.tickCount % 6 == 0) {
               this.getNavigation().moveTo(to.x, this.getY(), to.z, speed * 1.25);
               return;
            }
         }
         if (!this.tied()) {
            this.hunt(hunter, near, speed);
            return;
         }
         if (flat(this.post.x, this.post.z, hunter) < LINE + near) {
            this.stalk(hunter, near, speed);
         } else if (this.tickCount % 10 == 0) {
            // back and forth at the end of the line, looking at who stands outside it
            double a = Mth.atan2(hunter.getZ() - this.post.z, hunter.getX() - this.post.x) + 0.7 * Mth.sin(this.tickCount * 0.02F);
            this.getNavigation().moveTo(this.post.x + Math.cos(a) * 11, this.post.y, this.post.z + Math.sin(a) * 11, speed);
         }
      }

      @Override
      void down() {
         if (this.tied()) {
            this.untie(1);
         }
      }

      @Override
      protected int dying() {
         return 34;
      }
   }

   public static final class Tapped extends Grown {
      private final Set<UUID> cut = new HashSet<>();
      private int skimAgain, leakAgain = 60, swingAgain = 30;
      /** Its swing: how far from the post, where it begins, how far round and which way. */
      private double far, begins, turns;
      private boolean stopped;

      public Tapped(EntityType<? extends Tapped> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "tapped";
      }

      @Override
      double reach() {
         return 15.0;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.PHANTOM_FLAP, 1.2F, 0.7F);
         this.sound(SoundEvents.WARDEN_TENDRIL_CLICKS, 1.0F, 0.7F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.skimAgain--;
         this.leakAgain--;
         this.swingAgain--;
         if (this.gap > 6 && distance < 7.0 && !this.guards() && this.within(hunter.position())) {
            // after a blow it draws off and goes round them
            this.round(hunter, 5.6, 1.1);
         } else {
            this.roam(hunter, 2.9, 1.0);
         }
         if (this.flag(FURY) && this.tickCount % 44 == 0 && this.onGround()) {
            // the collar it tore open drips
            this.pool(this.getX(), this.getY(), this.getZ());
         }
         if (this.tickCount % 9 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.004) {
            this.sound(SoundEvents.GLASS_STEP, 0.4F, 1.6F);
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 3.0) {
            return;
         }
         if (this.stage != null && this.tied() && this.swingAgain <= 0 && this.swingAt(hunter)) {
            this.swingAgain = 150;
            this.act(SWING);
         } else if (this.stage != null && (this.tied() || this.flag(FURY)) && this.leakAgain <= 0 && distance > 2.6 && distance < 11 && this.sees(hunter)) {
            this.leakAgain = 170;
            this.act(LEAK);
         } else if (distance < 3.8 && this.off(hunter) < 50) {
            this.way = -this.way;
            boolean hook = this.random.nextInt(5) < 2;
            if (hook) {
               this.flag(SIDE, this.random.nextBoolean());
            }
            this.act(hook ? HOOK : SNAP);
         } else if (!this.tied() && this.skimAgain <= 0 && distance > 5 && distance < 12.5 && this.off(hunter) < 14 && this.sees(hunter)) {
            this.skimAgain = 130;
            this.act(SKIM);
         }
      }

      private Vec3 onLine(double angle) {
         return new Vec3(this.post().x + Math.cos(angle) * this.far, this.getY(), this.post().z + Math.sin(angle) * this.far);
      }

      /** Whether it can swing round its post through where this hunter stands, and how. */
      private boolean swingAt(ServerPlayer hunter) {
         double dx = hunter.getX() - this.post().x, dz = hunter.getZ() - this.post().z;
         this.far = Math.hypot(dx, dz);
         if (this.far < 4.5 || this.far > LINE - 1.5) {
            return false;
         }
         this.begins = Mth.atan2(this.getZ() - this.post().z, this.getX() - this.post().x);
         double to = Math.toRadians(Mth.wrapDegrees((float)Math.toDegrees(Mth.atan2(dz, dx) - this.begins))), way = Math.signum(to);
         if (Math.abs(to) * this.far < 4.0 || Math.abs(to) > 2.4 || this.onLine(this.begins).distanceTo(this.position()) > 5.0 || !this.stands(this.onLine(this.begins))) {
            return false;
         }
         // on past them as far as there is room, and no farther than it can run in the time
         double most = Math.min(Math.abs(to) + 1.1, 24.0 / this.far), step = 0.8 / this.far, reached = 0;
         while (reached + step <= most && this.stands(this.onLine(this.begins + way * (reached + step)))) {
            reached += step;
         }
         this.turns = way * reached;
         return reached >= Math.abs(to) + 0.5 / this.far;
      }

      /** Its path on the floor, both edges of it, in gold. */
      private void path(ServerLevel level) {
         DustParticleOptions gold = new DustParticleOptions(Vec3.fromRGB24(GOLD).toVector3f(), 1.5F);
         int n = Math.max(4, (int)(Math.abs(this.turns) * this.far / 0.7));
         for (int i = 0; i <= n; i++) {
            double a = this.begins + this.turns * i / n;
            for (int k = -1; k <= 1; k += 2) {
               level.sendParticles(gold, this.post().x + Math.cos(a) * (this.far + 1.7 * k), this.getY() + 0.15, this.post().z + Math.sin(a) * (this.far + 1.7 * k), 1, 0, 0, 0, 0);
            }
         }
      }

      /** Leaning on the glass line, it runs a bow round its post. */
      private void swinging(ServerLevel level) {
         Vec3 post = this.post();
         int way = this.turns < 0 ? -1 : 1;
         if (this.age == 1) {
            this.cut.clear();
            this.stopped = false;
            // the post lies on its left when it goes against the sun
            this.flag(SIDE, way < 0);
            this.sound(SoundEvents.CHAIN_PLACE, 1.2F, 0.8F);
            this.sound(SoundEvents.PHANTOM_FLAP, 1.2F, 0.6F);
         }
         double u = Math.clamp((this.age - 16) / 26.0, 0.0, 1.0), a = this.begins + this.turns * u;
         this.face(this.getX() - Math.sin(a) * way * 4, this.getZ() + Math.cos(a) * way * 4, this.age < 16 ? 16 : 30);
         if (this.age <= 16) {
            Vec3 at = this.onLine(this.begins);
            this.slide(at.x, at.z, 0.4);
            if (this.age % 3 == 1) {
               this.path(level);
            }
            if (this.age % 5 == 0) {
               level.playSound(null, post.x, post.y + 1, post.z, SoundEvents.GLASS_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 1.0F, 1.2F + this.age * 0.03F);
            }
         } else if (this.age <= 42 && !this.stopped) {
            if (this.age == 17) {
               this.sound(SoundEvents.PHANTOM_SWOOP, 1.5F, 0.9F);
            }
            Vec3 at = this.onLine(a);
            this.slide(at.x, at.z, 1.1);
            this.stopped = this.horizontalCollision && this.age > 20;
            if (this.age % 2 == 0) {
               level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 2, 0.6, 0.05, 0.6, 0.02);
            }
            for (ServerPlayer player : this.hunters(6)) {
               if (Math.abs(player.getY() - this.getY()) < 2.0 && flat(this.getX(), this.getZ(), player) < 1.9 && this.cut.add(player.getUUID()) && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.2F))) {
                  // outward, the way a thing at the end of a line throws
                  Fight.throwBack(player, post.x, post.z, Fight.blocks(this) * 1.2, 0.4);
               }
               if (this.act() != SWING) {
                  return;
               }
            }
         } else {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.3, 1, 0.3));
         }
         if (this.age >= 54) {
            this.done(34);
         }
      }

      /** Throws its neck about, and what runs from the collar flies: three pools, one where the hunter stood. */
      private void leaking(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.sound(SoundEvents.WARDEN_TENDRIL_CLICKS, 1.2F, 0.6F);
         }
         if (this.age < 14 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 10);
         }
         if (this.age == 10) {
            this.sound(SoundEvents.GLASS_HIT, 1.4F, 0.6F);
         }
         if (this.age == 14 && hunter != null) {
            Vec3 way = hunter.position().subtract(this.position()).multiply(1, 0, 1).normalize(), side = new Vec3(-way.z, 0, way.x);
            for (int i = -1; i <= 1; i++) {
               Vec3 at = hunter.position().add(side.scale(i * 3.4)).add(way.scale(i == 0 ? 0 : -1.2));
               Vec3 eye = this.position().add(0, 2.2, 0);
               if (this.level().clip(new ClipContext(eye, at.add(0, 0.6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == HitResult.Type.MISS) {
                  this.mark(at.x, at.y, at.z, 1.35, 16, 0.6F, ORANGE, () -> {
                     this.pool(at.x, at.y, at.z);
                     level.playSound(null, at.x, at.y, at.z, SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.8F);
                  });
               }
            }
         }
         if (this.age > 6 && this.age < 34) {
            Vec3 neck = this.ahead(1.6);
            level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(VIOLET).toVector3f(), 1.3F), neck.x, this.getY() + 3.2, neck.z, this.age < 24 ? 2 : 8, this.age < 24 ? 0.15 : 0.9, 0.3, this.age < 24 ? 0.15 : 0.9, 0);
         }
         if (this.age == 25) {
            this.sound(SoundEvents.PHANTOM_HURT, 1.3F, 0.7F);
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
         }
         if (this.age >= 46) {
            this.done(40);
         }
      }

      @Override
      protected void act(int act) {
         if (act == SNAP) {
            this.flag(PARRIED, false);
         }
         super.act(act);
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == SNAP) {
            this.flag(PARRIED, true);
            this.sound(SoundEvents.PHANTOM_HURT, 1.0F, 0.8F);
         } else if (this.act() == SKIM || this.act() == SWING) {
            this.act(PLOUGH);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.common(level, act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act == LEAK || act == SWING) {
            if (this.stage == null) {
               this.shown();
            } else if (act == LEAK) {
               this.leaking(level, hunter);
            } else if (this.age <= 16 && !this.tied()) {
               // its tap was shut, or the line went, before it could lean on it
               this.done(20);
            } else {
               this.swinging(level);
            }
            return;
         }
         switch (act) {
            case SNAP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WARDEN_TENDRIL_CLICKS, 1.0F, 1.2F);
               }
               if (this.age < 10 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.PHANTOM_BITE, 1.3F, 0.8F);
                  this.swing(3.6, 50, 1.0F);
               }
               if (this.age >= (this.flag(PARRIED) ? 52 : 28)) {
                  this.done(40);
               }
            }
            case HOOK -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.PHANTOM_FLAP, 1.0F, 0.6F);
               }
               if (this.age < 12 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8);
               }
               if (this.age == 18) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
                  this.sweep(0, 4.2, 140, 1.2F, true);
                  for (ServerPlayer player : this.hit) {
                     Wounds.add(player, Wounds.Kind.BLEED, this, 1);
                  }
                  Vec3 at = this.ahead(2.4);
                  level.sendParticles(ParticleTypes.SWEEP_ATTACK, at.x, at.y + 1.1, at.z, 2, 0.6, 0.2, 0.6, 0);
               }
               if (this.age >= 34) {
                  this.done(70);
               }
            }
            case SKIM -> {
               if (this.age == 1) {
                  this.cut.clear();
                  this.sound(SoundEvents.PHANTOM_FLAP, 1.5F, 0.5F);
               }
               if (this.age < 8 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8);
               }
               if (this.age < 22 && this.age % 3 == 0) {
                  Vec3 at = this.ahead(-2.0);
                  level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 3, 0.7, 0.05, 0.7, 0.02);
               }
               if (this.age == 22) {
                  this.sound(SoundEvents.PHANTOM_SWOOP, 1.5F, 0.8F);
               }
               if (this.age >= 22 && this.age < 34) {
                  Vec3 to = this.ahead(1.0).subtract(this.position());
                  this.setDeltaMovement(to.x * 1.08, this.getDeltaMovement().y, to.z * 1.08);
                  this.hasImpulse = true;
                  for (ServerPlayer player : this.hunters(5)) {
                     double up = player.getY() - this.getY();
                     if (up < 1.8 && up > -1.5 && flat(this.getX(), this.getZ(), player) < 1.8 && this.cut.add(player.getUUID())) {
                        if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.4F))) {
                           Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * 1.2, 0.4);
                        }
                        if (this.act() != SKIM) {
                           return;
                        }
                     }
                  }
                  if (this.horizontalCollision && this.age > 24) {
                     this.setDeltaMovement(Vec3.ZERO);
                     this.age = 34;
                  }
               }
               if (this.age == 34) {
                  this.setDeltaMovement(this.getDeltaMovement().multiply(0.15, 1, 0.15));
               }
               if (this.age >= 46) {
                  this.done(30);
               }
            }
            case PLOUGH -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.PHANTOM_HURT, 1.3F, 0.6F);
                  this.setDeltaMovement(this.getDeltaMovement().multiply(0.4, 1, 0.4));
                  level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 16, 0.9, 0.1, 0.9, 0.04);
               }
               if (this.age >= 42) {
                  this.done(30);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      void down() {
         super.down();
         this.sound(SoundEvents.PHANTOM_DEATH, 1.0F, 0.6F);
      }
   }

   public static final class Beater extends Grown {
      private int dropAgain, galeAgain, grabAgain = 20, overAgain = 50;
      private Vec3 begins, goal;
      private double high;
      private boolean let;
      /** Whom it has let fall, for how long, and how fast they were. */
      private ServerPlayer falling;
      private int fallFor;
      private double wasAt, speed;
      private final Set<UUID> thrown = new HashSet<>();

      public Beater(EntityType<? extends Beater> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "beater";
      }

      @Override
      double reach() {
         return 16.0;
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F);
         this.sound(SoundEvents.CAMEL_AMBIENT, 1.4F, 0.5F);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         this.dropAgain--;
         this.galeAgain--;
         this.grabAgain--;
         this.overAgain--;
         if (this.gap > 8 && distance < 8.0 && !this.guards() && this.within(hunter.position())) {
            this.round(hunter, 6.8, 1.1);
         } else {
            this.roam(hunter, 3.8, 1.0);
         }
         if (this.tickCount % 26 == 0) {
            this.sound(SoundEvents.WOOL_BREAK, 0.8F, 0.5F);
         }
         if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 3.5) {
            return;
         }
         if (this.tied() && this.dropAgain <= 0 && distance < 5.5) {
            this.dropAgain = 150;
            this.act(DROP);
         } else if (this.stage != null && !this.tied() && this.grabAgain <= 0 && distance < 4.8 && this.off(hunter) < 60 && Holds.can(hunter) && this.headroom(10) >= 5.5) {
            this.grabAgain = 260;
            this.act(SNATCH);
         } else if (this.stage != null && this.overAgain <= 0 && distance > 3.0 && distance < 11 && this.overAt(hunter)) {
            this.overAgain = 170;
            this.act(OVER);
         } else if (!this.tied() && this.galeAgain <= 0 && distance > 3.5 && distance < 13 && this.off(hunter) < 25 && this.sees(hunter)) {
            this.galeAgain = 150;
            this.act(GALE);
         } else if (distance < 6.4) {
            float to = (float)Math.toDegrees(Mth.atan2(hunter.getZ() - this.getZ(), hunter.getX() - this.getX())) - 90.0F;
            // its left lies at a smaller yaw
            this.flag(SIDE, Mth.wrapDegrees(to - this.getYRot()) < 0);
            this.act(DOWNBEAT);
            this.way = -this.way;
         }
      }

      /** How far up it can go from here, up to so much. */
      private double headroom(double most) {
         double up = 0;
         while (up < most && this.free(this.position().add(0, up + 0.5, 0))) {
            up += 0.5;
         }
         return up;
      }

      /** Whether it can fly over this hunter and come down behind them. */
      private boolean overAt(ServerPlayer hunter) {
         Vec3 way = hunter.position().subtract(this.position()).multiply(1, 0, 1).normalize();
         double most = Math.min(5.4, this.headroom(6) - 0.4);
         if (most < 3.0) {
            return false;
         }
         for (double past : new double[] {5.5, 7.0, 4.2}) {
            for (float turn : new float[] {0, 0.5F, -0.5F}) {
               Vec3 at = hunter.position().add(way.yRot(turn).scale(past));
               at = new Vec3(at.x, this.getY(), at.z);
               if (!this.stands(at)) {
                  continue;
               }
               boolean clear = true;
               for (int i = 1; i < 16 && clear; i++) {
                  clear = this.free(bow(this.position(), at, i / 16.0, most));
               }
               if (clear) {
                  this.goal = at;
                  this.high = most;
                  return true;
               }
            }
         }
         return false;
      }

      @Override
      protected boolean kicks() {
         int act = this.act();
         return super.kicks() && act != CARRY && act != SETTLE && act != OVER;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.falling == null) {
            return;
         }
         ServerPlayer player = this.falling;
         if (++this.fallFor > 60 || !Fight.fair(player) || player.hasDisconnected() || player.level() != level) {
            this.falling = null;
            return;
         }
         player.fallDistance = 0;
         if (this.fallFor > 3 && player.onGround()) {
            this.falling = null;
            if (this.speed > 0.35) {
               level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_BIG_FALL, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F);
               level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.2, player.getZ(), 20, 1.1, 0.1, 1.1, 0.05);
               Fight.burst(this, player.getX(), player.getY(), player.getZ(), UNDER, this.power(1.2F), 2.0);
            }
            return;
         }
         // who catches themself in the air just above the floor lands softly
         this.speed = this.speed * 0.5 + (this.wasAt - player.getY()) * 0.5;
         this.wasAt = player.getY();
         if (this.fallFor % 3 == 0) {
            this.under(level, player);
         }
      }

      /** How wide a hunter who is dropped lands. */
      private static final double UNDER = 2.4;

      private double floor(Vec3 from) {
         BlockHitResult down = this.level().clip(new ClipContext(from.add(0, 0.3, 0), from.add(0, -20, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
         return down.getType() == HitResult.Type.MISS ? from.y : down.getLocation().y;
      }

      private void under(ServerLevel level, ServerPlayer player) {
         circle(level, player.getX(), this.floor(player.position()) + 0.15, player.getZ(), UNDER, ORANGE, 20);
      }

      private void release(ServerPlayer player) {
         this.let = true;
         this.falling = player;
         this.fallFor = 0;
         this.speed = 0;
         this.wasAt = player.getY();
         player.setDeltaMovement(0, -0.25, 0);
         player.hurtMarked = true;
         this.sound(SoundEvents.CAMEL_AMBIENT, 1.6F, 0.6F);
         this.act(SETTLE);
      }

      /** What it does with its claws and its wings since the overhaul. */
      private void aloft(ServerLevel level, int act, ServerPlayer hunter) {
         switch (act) {
            case SNATCH -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
                  this.sound(SoundEvents.CAMEL_AMBIENT, 1.5F, 0.7F);
               }
               if (this.age < 17 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 6);
               }
               if (this.age == 22) {
                  this.sound(SoundEvents.RAVAGER_ATTACK, 1.2F, 0.8F);
                  this.lunge(0.3, 0.05);
                  for (ServerPlayer player : this.hunters(8)) {
                     if (flat(this.getX(), this.getZ(), player) > 5.2 || this.off(player) > 40 || Math.abs(player.getY() - this.getY()) > 2.5 || !this.sees(player)) {
                        continue;
                     }
                     boolean can = Holds.can(player);
                     if (!Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.6F))) {
                        continue;
                     }
                     if (can && Holds.of(this) == null && Holds.seize(this, player, 42, 1.0, -1.7, this::release)) {
                        this.let = false;
                        this.act(CARRY);
                        return;
                     }
                     Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this), 0.4);
                  }
               }
               if (this.age >= 44) {
                  this.done(40);
               }
            }
            case CARRY -> {
               if (this.age == 1) {
                  this.begins = this.position();
                  this.high = this.headroom(9.8);
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.6F, 0.8F);
               }
               ServerPlayer held = Holds.of(this);
               if (held == null || this.age > 50) {
                  // cut loose by a friend, or slipped out
                  Holds.drop(this);
                  this.sound(SoundEvents.PHANTOM_HURT, 1.4F, 0.5F);
                  this.act(SETTLE);
                  return;
               }
               if (this.age % 9 == 0) {
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 0.9F);
               }
               Vec3 to = this.position();
               ServerPlayer below = null;
               for (ServerPlayer player : this.hunters(14)) {
                  if (player != held && (below == null || flat(this.getX(), this.getZ(), player) < flat(this.getX(), this.getZ(), below))) {
                     below = player;
                  }
               }
               if (below != null && this.age > 8) {
                  // over a friend of theirs, if one is near
                  this.face(below.getX(), below.getZ(), 4);
                  double dx = below.getX() - held.getX(), dz = below.getZ() - held.getZ(), l = Math.max(0.01, Math.hypot(dx, dz)), by = Math.min(0.22, l);
                  Vec3 next = to.add(dx / l * by, 0, dz / l * by);
                  to = this.free(next) ? next : to;
               }
               this.carry(new Vec3(to.x, this.begins.y + this.high * Floor15Rig.ramp(this.age, 2, 36), to.z), 0.7);
               if (this.age > 14 && this.age % 3 == 0) {
                  this.under(level, held);
               }
            }
            case SETTLE -> {
               if (this.age == 1) {
                  this.begins = this.position();
                  this.goal = new Vec3(this.getX(), this.floor(this.position()), this.getZ());
               }
               if (this.age % 9 == 4 && this.age < 24) {
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.2F, 0.9F);
               }
               if (this.age <= 26) {
                  this.carry(this.begins.lerp(this.goal, Floor15Rig.ramp(this.age, 0, 26)), 0.9);
               }
               if (this.age == 26) {
                  this.sound(SoundEvents.RAVAGER_STEP, 1.4F, 0.6F);
               }
               if (this.age >= 38) {
                  this.done(this.let ? 24 : 40);
               }
            }
            case OVER -> {
               if (this.goal == null) {
                  this.done(20);
                  return;
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.4F);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.8F);
               }
               if (this.age < 16) {
                  this.face(this.goal.x, this.goal.z, 12);
               }
               if (this.age < 42 && this.age % 3 == 1) {
                  circle(level, this.goal.x, this.goal.y + 0.15, this.goal.z, 3.4, ORANGE, 28);
               }
               if (this.age == 16) {
                  this.begins = this.position();
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.6F, 0.7F);
                  level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.2, this.getZ(), 24, 1.8, 0.1, 1.8, 0.06);
               }
               if (this.age > 16 && this.age <= 42) {
                  this.carry(bow(this.begins, this.goal, (this.age - 16) / 26.0, this.high), 1.2);
                  if (this.age == 30) {
                     this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 0.9F);
                  }
                  if (this.age > 30 && hunter != null) {
                     // it comes about as it comes down
                     this.face(hunter.getX(), hunter.getZ(), 14);
                  }
               }
               if (this.age == 42) {
                  this.setDeltaMovement(Vec3.ZERO);
                  if (this.position().distanceTo(this.goal) < 2.0) {
                     Fight.burst(this, this.getX(), this.goal.y, this.getZ(), 3.4, this.power(0.9F), Fight.blocks(this));
                     this.sound(SoundEvents.MACE_SMASH_GROUND, 1.4F, 0.6F);
                     level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), this.getX(), this.goal.y + 0.1, this.getZ(), 40, 1.8, 0.1, 1.8, 0.1);
                  }
               }
               if (this.age >= 56) {
                  this.done(14);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         return super.hurt(source, this.act() == DROP && this.age > 30 ? amount * 1.5F : amount);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.common(level, act)) {
            return;
         }
         ServerPlayer hunter = this.nearest();
         if (act >= SNATCH) {
            if (this.stage == null) {
               this.shown();
            } else {
               this.aloft(level, act, hunter);
            }
            return;
         }
         switch (act) {
            case DOWNBEAT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.WOOL_BREAK, 1.6F, 0.4F);
               }
               if (this.age == 24) {
                  this.sweep(this.flag(SIDE) ? -90 : 90, 7, 180, 1.5F, true);
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 0.8F);
                  double a = Math.toRadians(this.getYRot() + (this.flag(SIDE) ? -90 : 90));
                  level.sendParticles(ParticleTypes.CLOUD, this.getX() - Math.sin(a) * 4, this.getY() + 0.2, this.getZ() + Math.cos(a) * 4, 30, 2, 0.1, 2, 0.08);
               }
               if (this.age >= 42) {
                  this.done(60);
               }
            }
            case DROP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.7F);
               }
               if (this.age == 12) {
                  this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 0.7F);
                  this.setDeltaMovement(0, 0.72, 0);
                  this.hasImpulse = true;
               }
               if (this.age == 22) {
                  this.sound(SoundEvents.CHAIN_BREAK, 1.8F, 0.6F);
               }
               if (this.age == 30) {
                  Fight.burst(this, this.getX(), this.getY(), this.getZ(), 4.5 * WIDER, this.power(1.6F), Fight.blocks(this));
                  this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.3F, 0.7F);
                  level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.PACKED_MUD.defaultBlockState()), this.getX(), this.getY() + 0.1, this.getZ(), 60, 2.2, 0.1, 2.2, 0.1);
               }
               if (this.age >= 82) {
                  this.done(34);
               }
            }
            case GALE -> {
               if (this.age == 1) {
                  this.thrown.clear();
                  this.sound(SoundEvents.BREEZE_INHALE, 1.5F, 0.6F);
               }
               if (this.age < 20 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 4);
               }
               if (this.age < 28 && this.age % 3 == 0) {
                  gather(level, this, 9, 70);
               }
               if (this.age >= 28 && this.age < 68) {
                  if (this.age % 7 == 0) {
                     this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.3F, 0.9F);
                  }
                  for (ServerPlayer player : this.hunters(16)) {
                     if (flat(this.getX(), this.getZ(), player) < 14 && flat(this.getX(), this.getZ(), player) > 2.6 && this.off(player) < 35 && this.sees(player)) {
                        blow(this, player, 0.25, 0.5F, this.thrown);
                     }
                  }
                  gust(level, this, 13, 70);
               }
               if (this.age >= 110) {
                  this.done(24);
               }
            }
            default -> this.done(20);
         }
      }

      @Override
      void down() {
         super.down();
         this.falling = null;
         this.sound(SoundEvents.CAMEL_DEATH, 1.3F, 0.5F);
      }

      @Override
      protected int dying() {
         return 40;
      }
   }

   // ---------------------------------------------------------------- wind, for the beater and for her

   /** Straw and dust run toward it: the sign of a gale. */
   static void gather(ServerLevel level, FloorMob from, double reach, float arc) {
      for (int i = 0; i < 5; i++) {
         double a = Math.toRadians(from.getYRot() + (from.getRandom().nextFloat() - 0.5F) * arc), r = 4 + from.getRandom().nextDouble() * reach;
         double x = from.getX() - Math.sin(a) * r, z = from.getZ() + Math.cos(a) * r;
         level.sendParticles(ParticleTypes.CLOUD, x, from.getY() + 0.25, z, 0, from.getX() - x, 0.2, from.getZ() - z, 0.05);
      }
   }

   static void gust(ServerLevel level, FloorMob from, double reach, float arc) {
      for (int i = 0; i < 3; i++) {
         double a = Math.toRadians(from.getYRot() + (from.getRandom().nextFloat() - 0.5F) * arc), r = 2 + from.getRandom().nextDouble() * reach * 0.5;
         level.sendParticles(ParticleTypes.CLOUD, from.getX() - Math.sin(a) * r, from.getY() + 0.4 + from.getRandom().nextDouble() * 1.4, from.getZ() + Math.cos(a) * r, 0, -Math.sin(a), 0.03, Math.cos(a), 0.9);
      }
   }

   /** Pushes one hunter away; thrown against something solid it hurts, once. */
   static void blow(FloorMob from, ServerPlayer player, double strength, float power, Set<UUID> thrown) {
      Vec3 away = player.position().subtract(from.position()).multiply(1, 0, 1).normalize();
      Vec3 now = player.getDeltaMovement();
      double along = now.dot(away);
      player.setDeltaMovement(now.add(away.scale(Math.max(0, strength - along))));
      player.hurtMarked = true;
      if (!from.level().noCollision(player, player.getBoundingBox().move(away.scale(0.4)).inflate(-0.05, -0.3, -0.05)) && thrown.add(player.getUUID())) {
         from.burnt(player, power);
      }
   }
}
