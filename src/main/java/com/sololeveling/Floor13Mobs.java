package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The four drakes of floor 13 (docs/floors/13-marrow-quarry.md, 6): diggers, hatched in one nest, with nothing but each other. */
public final class Floor13Mobs {
   static final int GOLD = 0xFFD24A, ORANGE = 0xFF9A3C, RIM = 0x1C120A, VIOLET = 0x9A58F0, BONE = 0xEFE5CB;
   static final ParticleOptions DUST = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BONE_BLOCK.defaultBlockState());

   private Floor13Mobs() {
   }

   /** The same thing, thrown: a lump of the great bones. */
   private static BlockState lump() {
      return Blocks.BONE_BLOCK.defaultBlockState();
   }

   private static DustParticleOptions dye(int colour, float size) {
      return new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size);
   }

   /** One grain of light on the floor, seen from afar. */
   static void dot(ServerLevel level, ParticleOptions what, double x, double y, double z) {
      for (ServerPlayer player : java.util.List.copyOf(level.players())) {
         if (player.distanceToSqr(x, y, z) < 70.0 * 70.0) {
            level.sendParticles(player, what, true, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
         }
      }
   }

   /** What every drake has: the cry when another falls, the fury after it, and its place to go back to. */
   public abstract static class Drake extends FloorMob {
      /** Head straight up, all on one note: half as much again hurts it. */
      public static final int CRY = FIRST;
      static final int FURY = 0;
      private int fury;
      private double postX, postY, postZ;
      private boolean posted, wants, grief;
      private int still, about = 1;
      private double lastX, lastZ;
      /** Pale bone needs a dark rim inside each ring. */
      private final List<double[]> rims = new ArrayList<>();

      protected Drake(EntityType<? extends Drake> type, Level level) {
         super(type, level);
      }

      protected boolean grieves() {
         return true;
      }

      public final boolean isFurious() {
         return this.flag(FURY);
      }

      protected abstract SoundEvent voice();

      protected float pitch() {
         return 1.0F;
      }

      @Override
      protected SoundEvent getHurtSound(DamageSource source) {
         return this.voice();
      }

      @Override
      protected SoundEvent getDeathSound() {
         return this.voice();
      }

      @Override
      public float getVoicePitch() {
         return this.pitch() * (0.94F + this.random.nextFloat() * 0.12F);
      }

      // ------------------------------------------------------------- grief

      /** Another has fallen near it. */
      final void mourn() {
         int act = this.act();
         if (this.away()) {
            // it hears of it when it comes up
            this.grief = true;
            return;
         }
         if (this.grieves() && this.isAlive() && act != SLEEP && act != WAKE && act != REEL && act != CRY && !this.isFurious()) {
            this.letGo();
            this.act(CRY);
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            this.sound(SoundEvents.SNIFFER_IDLE, 2.0F, 1.62F + this.random.nextFloat() * 0.16F);
            this.sound(SoundEvents.GOAT_SCREAMING_AMBIENT, 1.2F, 0.46F + this.random.nextFloat() * 0.08F);
         }
      }

      /** Not to be reached now: it is in the ground. */
      protected boolean away() {
         return false;
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && !this.away();
      }

      @Override
      protected boolean kicks() {
         return super.kicks() && !this.away();
      }

      /** Whatever it holds, it lets go of. */
      protected void letGo() {
      }

      @Override
      protected void done(int gap) {
         super.done(this.isFurious() ? Math.round(gap * 0.75F) : gap);
      }

      @Override
      protected float power(float share) {
         // even in its fury no blow is heavier than the heaviest
         return super.power(Math.min(1.6F, share * (this.isFurious() ? 1.25F : 1.0F)));
      }

      /** How much more, or less, this blow does now. */
      protected float open(DamageSource source) {
         return this.act() == CRY ? 1.5F : 1.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (!this.level().isClientSide && this.away() && source.getEntity() != null) {
            return false;
         }
         return super.hurt(source, this.level().isClientSide || source.getEntity() == null ? amount : amount * this.open(source));
      }

      @Override
      public void die(DamageSource source) {
         boolean first = !this.dead;
         super.die(source);
         if (first && this.dead && this.stage != null && this.level() instanceof ServerLevel && this.stage.plan instanceof Floor13 floor) {
            this.letGo();
            this.clearFloor();
            floor.fallen(this.stage, this);
         }
      }

      // ------------------------------------------------------------- its place

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (!this.posted) {
            this.posted = true;
            this.postX = this.getX();
            this.postY = this.stage == null ? this.getY() : this.stage.middle.getY() + this.groundOf(this.getX(), this.getZ(), this.getY());
            this.postZ = this.getZ();
         }
         for (Iterator<double[]> it = this.rims.iterator(); it.hasNext();) {
            double[] r = it.next();
            if ((int)r[4] % 3 == 1) {
               circle(level, r[0], r[1] + 0.12, r[2], r[3], RIM, (int)(r[3] * 5) + 4);
            }
            if (--r[4] <= 0) {
               it.remove();
            }
         }
         if (this.fury > 0 && --this.fury == 0) {
            this.flag(FURY, false);
         }
         if (this.isFurious() && this.tickCount % 6 == 0) {
            Vec3 mouth = this.ahead(this.getBbWidth() * 0.9);
            level.sendParticles(ParticleTypes.CLOUD, mouth.x, this.getY() + this.getBbHeight() * 0.4, mouth.z, 2, 0.08, 0.05, 0.08, 0.02);
         }
         if (this.asleep()) {
            return;
         }
         if (this.grief && this.act() == REST) {
            this.grief = false;
            this.mourn();
         }
         // what gets nowhere for six seconds, or has fallen out of the world, goes back to its place
         boolean lost = this.stage != null && this.getY() < this.stage.middle.getY() - 11.0;
         if (lost || ++this.still >= 120) {
            if (lost || this.wants && Math.hypot(this.getX() - this.lastX, this.getZ() - this.lastZ) < 0.8) {
               this.back(level);
            }
            this.still = 0;
            this.wants = false;
            this.lastX = this.getX();
            this.lastZ = this.getZ();
         }
      }

      private void back(ServerLevel level) {
         if (!this.posted || this.distanceToSqr(this.postX, this.postY, this.postZ) < 4.0) {
            return;
         }
         level.sendParticles(DUST, this.getX(), this.getY() + 0.5, this.getZ(), 30, 0.6, 0.4, 0.6, 0.1);
         this.letGo();
         this.getNavigation().stop();
         this.moveTo(this.postX, this.postY + 0.05, this.postZ, this.getYRot(), 0.0F);
         this.setDeltaMovement(Vec3.ZERO);
         level.sendParticles(DUST, this.postX, this.postY + 0.5, this.postZ, 30, 0.6, 0.4, 0.6, 0.1);
         this.done(20);
      }

      protected final double fromPost() {
         return this.posted ? Math.hypot(this.getX() - this.postX, this.getZ() - this.postZ) : 0.0;
      }

      protected final double postTo(double x, double z) {
         return this.posted ? Math.hypot(x - this.postX, z - this.postZ) : 0.0;
      }

      protected final void homeward(double speed) {
         if (this.tickCount % 10 == 0) {
            this.getNavigation().moveTo(this.postX, this.postY, this.postZ, speed);
         }
      }

      /** Walks to a hunter until this near, and turns to them no faster than {@code turn} degrees a tick. */
      protected final void come(ServerPlayer hunter, double near, double speed, float turn) {
         if (flat(this.getX(), this.getZ(), hunter) > near || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            this.go(hunter.getX(), hunter.getY(), hunter.getZ(), speed);
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), turn);
            this.still = 0;
         }
      }

      protected final void go(double x, double y, double z, double speed) {
         this.wants = true;
         if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
            this.getNavigation().moveTo(x, y, z, speed);
         }
      }

      /** It is about something that keeps it in one place. */
      protected final void settle() {
         this.still = 0;
      }

      /** Goes round a hunter at this distance, the other way when it can go no farther. */
      protected final void round(ServerPlayer hunter, double far, double speed) {
         if (this.tickCount % 8 != 0) {
            return;
         }
         for (int i = 0; i < 2; i++) {
            double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + this.about * 2.6 / far;
            double x = hunter.getX() + Math.cos(a) * far, z = hunter.getZ() + Math.sin(a) * far;
            if (this.solid(x, z)) {
               this.go(x, this.getY(), z, speed);
               return;
            }
            this.about = -this.about;
         }
         this.getNavigation().stop();
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }

      /** One of the big ones is busy with this hunter: a back is turned. */
      protected final boolean covered(ServerPlayer hunter) {
         for (Drake other : this.level().getEntitiesOfClass(Drake.class, hunter.getBoundingBox().inflate(7.0))) {
            if (other != this && !(other instanceof Gnawer) && other.isAlive() && other.act() > CRY) {
               return true;
            }
         }
         return false;
      }

      // ------------------------------------------------------------- the ground and what is drawn on it

      /** The floor's own height of the ground here, if it is the ground this creature is on. */
      private double groundOf(double x, double z, double y) {
         double own = y - this.stage.middle.getY();
         double h = Floor13Ground.walk((int)Math.round(this.stage.x(x)), (int)Math.round(this.stage.z(z)));
         return h == Floor13Ground.NONE || own - h > 6.0 && own < 15.0 && this.posted ? own : h;
      }

      protected final double ground(double x, double z) {
         return this.stage == null ? this.getY() : this.stage.middle.getY() + this.groundOf(x, z, this.getY());
      }

      protected final boolean solid(double x, double z) {
         if (this.stage == null) {
            return true;
         }
         double h = Floor13Ground.walk((int)Math.round(this.stage.x(x)), (int)Math.round(this.stage.z(z)));
         return h != Floor13Ground.NONE && Math.abs(h + this.stage.middle.getY() - this.getY()) < 1.7;
      }

      /** Whether something on this height can stand there. */
      protected final boolean stands(double x, double z, double y) {
         if (this.stage == null) {
            return true;
         }
         double h = Floor13Ground.walk((int)Math.round(this.stage.x(x)), (int)Math.round(this.stage.z(z)));
         return h != Floor13Ground.NONE && Math.abs(h + this.stage.middle.getY() - y) < 1.7;
      }

      /** Throws a lump of bone so that it comes down there. */
      protected final void heave(Vec3 from, Vec3 to, float size, float share, double radius) {
         Fight.hurl(this, from, to, lump(), size, this.power(share), radius);
      }

      /** Shows where a thrown lump will come down, from {@code before} ticks before it leaves until it lands. */
      protected final void aim(Vec3 from, Vec3 to, double radius, int before) {
         int ticks = before + (int)Math.ceil(Math.max(6.0, to.subtract(from).horizontalDistance() / 1.1));
         this.markExactly(to.x, to.y, to.z, radius, ticks, 0.0F, ORANGE, null);
         this.rims.add(new double[] {to.x, to.y, to.z, Math.max(0.2, radius - 0.22), ticks});
      }

      /** A ring on the ground, orange with a dark rim inside it, and what lands in it. */
      protected final void warn(double x, double z, double radius, int ticks, float power, Runnable then) {
         double y = this.ground(x, z);
         this.mark(x, y, z, radius, ticks, power, ORANGE, then);
         this.rims.add(new double[] {x, y, z, Math.max(0.2, radius * WIDER - 0.22), ticks});
      }

      @Override
      protected void clearFloor() {
         super.clearFloor();
         this.rims.clear();
      }

      /** Two lines along the way it looks: a lane. */
      protected final void lane(ServerLevel level, double from, double to, double half, int colour) {
         double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
         ParticleOptions light = dye(colour, 1.5F), dark = dye(RIM, 1.0F);
         for (double d = from; d <= to; d += 0.55) {
            for (int k = -1; k <= 1; k += 2) {
               double x = this.getX() + dx * d - dz * half * k, z = this.getZ() + dz * d + dx * half * k;
               dot(level, light, x, this.ground(x, z) + 0.15, z);
               dot(level, dark, x + dz * 0.22 * k, this.ground(x, z) + 0.12, z - dx * 0.22 * k);
            }
         }
      }

      /** An arc on the ground, in degrees from where it looks, positive to its right. */
      protected final void arc(ServerLevel level, double radius, double from, double to, int colour) {
         ParticleOptions light = dye(colour, 1.5F);
         double step = 32.0 / radius;
         for (double q = from; q <= to; q += step) {
            double a = Math.toRadians(this.getYRot() + q);
            double x = this.getX() - Math.sin(a) * radius, z = this.getZ() + Math.cos(a) * radius;
            dot(level, light, x, this.ground(x, z) + 0.15, z);
         }
      }

      /** Degrees from where it looks to a place, positive to its right. */
      protected final float bearing(double x, double z) {
         return Mth.wrapDegrees((float)Math.toDegrees(Mth.atan2(z - this.getZ(), x - this.getX())) - 90.0F - this.getYRot());
      }

      protected final void puff(ServerLevel level, double x, double z, int count, double wide) {
         level.sendParticles(DUST, x, this.ground(x, z) + 0.2, z, count, wide, 0.15, wide, 0.08);
         level.sendParticles(ParticleTypes.WHITE_ASH, x, this.ground(x, z) + 0.6, z, count, wide, 0.4, wide, 0.02);
      }

      /** The bone that a heavy blow makes ring: seven ribs, seven notes. */
      protected final void ring() {
         if (this.stage != null) {
            Floor13.ring(this.stage, this.stage.x(this.getX()), this.stage.z(this.getZ()));
         }
      }

      @Override
      protected final void attack(ServerLevel level, int act) {
         if (act == CRY) {
            if (this.age >= 40) {
               this.fury = 160;
               this.flag(FURY, true);
               this.done(4);
            }
            return;
         }
         this.blow(level, act);
      }

      protected abstract void blow(ServerLevel level, int act);
   }

   // ---------------------------------------------------------------- the Gnawer

   public static final class Gnawer extends Drake {
      public static final int NIP = FIRST + 1, LATCH = FIRST + 2, HANG = FIRST + 3, BACK = FIRST + 4, WALL = FIRST + 5, POUNCE = FIRST + 6;
      /** The wall it runs along is on its left. */
      static final int LEFT = 1;
      private int leapt = 60, struck, climb = 30 + this.random.nextInt(60), walked;
      /** The foot of the wall it makes for, the way into the wall, and the way along it. */
      private double wallX, wallY, wallZ, inX, inZ, onX, onZ;
      private boolean toWall;
      private UUID held;
      private double hideX, hideZ;

      public Gnawer(EntityType<? extends Gnawer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "gnawer";
      }

      @Override
      protected SoundEvent voice() {
         return SoundEvents.FOX_AGGRO;
      }

      @Override
      protected float pitch() {
         return 0.7F;
      }

      @Override
      protected int dying() {
         return 30;
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != HANG;
      }

      @Override
      protected float open(DamageSource source) {
         return this.act() == BACK ? 1.5F : super.open(source);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.leapt > 0) {
            this.leapt--;
         }
         if (this.climb > 0) {
            this.climb--;
         }
         if (this.asleep() ? this.tickCount % 26 == this.getId() % 26 : this.tickCount % 90 == this.getId() % 90) {
            this.sound(SoundEvents.BONE_BLOCK_BREAK, 0.45F, 1.6F);
         }
         if (this.act() == REST && this.getDeltaMovement().horizontalDistanceSqr() > 0.01 && this.tickCount % 9 == 0) {
            this.sound(SoundEvents.ARMADILLO_STEP, 0.7F, 0.9F);
         }
      }

      /** A block that claws find a hold in. */
      private static boolean rock(Level level, double x, double y, double z) {
         BlockPos at = BlockPos.containing(x, y, z);
         return level.getBlockState(at).isCollisionShapeFullBlock(level, at);
      }

      private static boolean open(Level level, double x, double y, double z) {
         BlockPos at = BlockPos.containing(x, y, z);
         return level.getBlockState(at).getCollisionShape(level, at).isEmpty();
      }

      /** Looks for a wall three high and four long that runs towards the hunter. */
      private boolean findWall(ServerLevel level, ServerPlayer hunter) {
         double best = 1.0E9, y = Math.floor(this.getY() + 0.01) + 0.5;
         for (int i = -8; i <= 8; i++) {
            for (int j = -8; j <= 8; j++) {
               double x = this.getBlockX() + i + 0.5, z = this.getBlockZ() + j + 0.5, far = flat(x, z, hunter);
               if (far < 3.0 || far > 11.0 || !this.solid(x, z) || !open(level, x, y, z) || !open(level, x, y + 2, z)) {
                  continue;
               }
               for (int d = 0; d < 4; d++) {
                  int dx = d == 0 ? 1 : d == 1 ? -1 : 0, dz = d == 2 ? 1 : d == 3 ? -1 : 0;
                  if (!rock(level, x + dx, y, z + dz)) {
                     continue;
                  }
                  double way = -dz * (hunter.getX() - x) + dx * (hunter.getZ() - z), k = way < 0.0 ? -1.0 : 1.0, tx = -dz * k, tz = dx * k;
                  double score = Math.hypot(i, j) + Math.abs(far - 6.0) * 0.5 - Math.min(6.0, Math.abs(way)) * 0.5;
                  if (score >= best) {
                     continue;
                  }
                  boolean good = true;
                  for (int n = 0; n < 4 && good; n++) {
                     for (int h = 0; h < 3 && good; h++) {
                        good = rock(level, x + dx + tx * n, y + h, z + dz + tz * n) && open(level, x + tx * n, y + h, z + tz * n);
                     }
                  }
                  if (good) {
                     best = score;
                     this.wallX = x;
                     this.wallY = this.getY();
                     this.wallZ = z;
                     this.inX = dx;
                     this.inZ = dz;
                     this.onX = tx;
                     this.onZ = tz;
                  }
               }
            }
         }
         return best < 1.0E9;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap > 0 && this.gap < 200 && distance < 7.0 && this.hideX != 0.0) {
            // it has bitten: out again, behind something
            this.go(this.hideX, this.getY(), this.hideZ, 1.0);
            return;
         }
         boolean level_ = Math.abs(hunter.getY() - this.getY()) < 1.6;
         if (this.gap <= 0 && !this.toWall && this.climb <= 0 && this.leapt <= 0 && distance > 2.6 && distance < 15.0) {
            this.walked = 0;
            this.toWall = this.findWall(level, hunter);
            if (!this.toWall) {
               this.climb = 40;
            }
         }
         if (this.gap <= 0 && level_) {
            if (distance < 2.5 && this.off(hunter) < 60.0F) {
               this.act(NIP);
               return;
            }
            if (!this.toWall && this.leapt <= 0 && distance > 3.2 && distance < 6.2 && this.hasLineOfSight(hunter)) {
               this.act(LATCH);
               return;
            }
         }
         if (this.toWall) {
            if (++this.walked > 60 || distance > 17.0 || Math.abs(this.wallY - this.getY()) > 1.2) {
               this.toWall = false;
               this.climb = 80;
            } else if (Math.hypot(this.wallX - this.getX(), this.wallZ - this.getZ()) < 0.8) {
               this.toWall = false;
               this.act(WALL);
               return;
            } else {
               this.go(this.wallX, this.wallY, this.wallZ, 1.15);
               return;
            }
         }
         if (this.covered(hunter) && distance > 2.6) {
            double a = Math.toRadians(hunter.getYRot());
            this.go(hunter.getX() + Math.sin(a) * 1.8, hunter.getY(), hunter.getZ() - Math.cos(a) * 1.8, 1.05);
         } else {
            this.come(hunter, 1.9, 1.0, 16.0F);
         }
      }

      private void hide(ServerPlayer hunter) {
         // of six places about it, the one farthest from the hunter that it can stand on
         double best = -1;
         this.hideX = 0.0;
         for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * i / 8 + this.getId(), x = this.getX() + Math.cos(a) * 6.0, z = this.getZ() + Math.sin(a) * 6.0;
            double far = hunter == null ? 1.0 : flat(x, z, hunter);
            if (far > best && this.solid(x, z)) {
               best = far;
               this.hideX = x;
               this.hideZ = z;
            }
         }
      }

      @Override
      protected void blow(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case NIP -> {
               if (this.age < 9 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12.0F);
               }
               if (this.age < 13 && this.age % 2 == 0) {
                  Vec3 at = this.ahead(1.3);
                  level.sendParticles(ParticleTypes.CRIT, at.x, this.getY() + 0.1, at.z, 3, 0.15, 0.02, 0.15, 0.08);
               }
               if (this.age == 2) {
                  this.sound(SoundEvents.GRINDSTONE_USE, 0.5F, 1.7F);
               }
               if (this.age == 13) {
                  this.swing(2.4, 70.0F, 0.6F);
                  this.sound(SoundEvents.FOX_BITE, 1.0F, 0.7F);
               }
               if (this.age >= 20) {
                  this.hide(hunter);
                  this.done(34);
               }
            }
            case LATCH -> {
               if (this.age < 4 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 20.0F);
               }
               if (this.age >= 4 && this.age < 18 && this.age % 3 == 1) {
                  this.lane(level, 0.8, 6.6, 0.6, GOLD);
               }
               if (this.age == 3 || this.age == 10) {
                  this.sound(SoundEvents.FOX_AGGRO, 0.9F, this.age == 3 ? 1.0F : 1.3F);
               }
               if (this.age == 18) {
                  this.lunge(1.02, 0.24);
                  this.sound(SoundEvents.FOX_SCREECH, 0.9F, 0.8F);
               }
               if (this.age > 18 && this.age < 27) {
                  this.bite(LATCH);
               }
               if (this.act() == LATCH && this.age >= 32) {
                  this.leapt = 100;
                  this.hide(hunter);
                  this.done(50);
               }
            }
            case HANG -> {
               ServerPlayer on = this.held == null ? null : level.getServer().getPlayerList().getPlayer(this.held);
               if (on == null || !on.isAlive() || on.level() != level || this.struck >= 2 || this.age >= 60) {
                  this.leapt = 100;
                  this.letGo();
                  this.hide(on);
                  this.done(120);
                  return;
               }
               if (this.age % 20 == 1) {
                  Wounds.add(on, Wounds.Kind.BLEED, this, 1);
               }
               on.setSprinting(false);
               on.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 6, 0, false, false));
               double a = Math.toRadians(on.getYRot());
               this.moveTo(on.getX() - Math.sin(a) * 0.75 + Math.cos(a) * 0.35, on.getY() + 0.05, on.getZ() + Math.cos(a) * 0.75 + Math.sin(a) * 0.35, on.getYRot() + 160.0F, 0.0F);
               this.yBodyRot = this.yHeadRot = this.getYRot();
               this.setDeltaMovement(Vec3.ZERO);
               this.fallDistance = 0.0F;
               if (this.age % 14 == 0) {
                  this.sound(SoundEvents.BONE_BLOCK_HIT, 0.8F, 1.5F);
               }
            }
            case WALL -> this.along(level, hunter);
            case POUNCE -> {
               if (this.age < 14) {
                  // it hangs there head down and looks at the one it wants
                  this.setDeltaMovement(this.inX * 0.05, 0.0, this.inZ * 0.05);
                  this.fallDistance = 0.0F;
                  if (hunter != null) {
                     this.face(hunter.getX(), hunter.getZ(), 18.0F);
                  }
                  if (this.age == 2 || this.age == 8) {
                     this.sound(SoundEvents.FOX_AGGRO, 1.0F, this.age == 2 ? 1.0F : 1.3F);
                  }
                  if (this.age > 5 && this.age % 3 == 0) {
                     this.lane(level, 0.8, hunter == null ? 6.0 : Math.clamp(flat(this.getX(), this.getZ(), hunter), 2.0, 9.0), 0.6, GOLD);
                  }
               }
               if (this.age == 14) {
                  Vec3 to = hunter == null ? this.ahead(4.0) : this.ahead(Math.clamp(flat(this.getX(), this.getZ(), hunter), 1.5, 9.0));
                  if (!this.stands(to.x, to.z, this.wallY)) {
                     to = this.ahead(1.6);
                  }
                  Fight.fling(this, new Vec3(to.x, this.ground(to.x, to.z) + 0.3, to.z), 0.75);
                  this.sound(SoundEvents.FOX_SCREECH, 1.0F, 0.8F);
               }
               if (this.age > 14 && this.age < 32) {
                  this.bite(POUNCE);
               }
               if (this.act() == POUNCE && (this.age >= 40 || this.age > 20 && this.onGround())) {
                  this.leapt = 100;
                  this.climb = 160 + this.random.nextInt(80);
                  this.hide(hunter);
                  this.done(40);
               }
            }
            default -> {
               if (this.age >= 40) {
                  this.leapt = 100;
                  this.done(40);
               }
            }
         }
      }

      /** In its leap: whoever it meets, it hangs on to. */
      private void bite(int leap) {
         for (ServerPlayer player : this.hunters(3.0)) {
            if (flat(this.getX(), this.getZ(), player) < 1.35 && Math.abs(player.getY() - this.getY()) < 1.9) {
               boolean bit = Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.5F));
               if (this.act() == leap && bit && player.isAlive()) {
                  this.held = player.getUUID();
                  this.struck = 0;
                  this.climb = 200;
                  this.act(HANG);
                  this.sound(SoundEvents.FOX_BITE, 1.2F, 0.6F);
               }
               break;
            }
         }
      }

      /** Up the wall and along it, until the hunter is near enough or the wall ends. */
      private void along(ServerLevel level, ServerPlayer hunter) {
         if (hunter == null || this.inX == 0.0 && this.inZ == 0.0 || this.distanceToSqr(hunter) > 16.0 * 16.0) {
            this.climb = 120;
            this.done(10);
            return;
         }
         this.settle();
         this.fallDistance = 0.0F;
         this.face(this.getX() + this.onX, this.getZ() + this.onZ, 30.0F);
         if (this.age == 1) {
            this.flag(LEFT, this.inX * this.onZ - this.inZ * this.onX > 0.0);
            this.sound(SoundEvents.FOX_AGGRO, 0.8F, 1.4F);
         }
         if (this.age % 3 == 0) {
            this.sound(SoundEvents.ARMADILLO_STEP, 1.0F, 1.2F);
            level.sendParticles(DUST, this.getX() + this.inX * 0.5, this.getY() + 0.4, this.getZ() + this.inZ * 0.5, 5, 0.1, 0.15, 0.1, 0.03);
         }
         if (this.age > 6) {
            double y = this.getY() + 0.5, x = this.getX() + this.onX * 0.8, z = this.getZ() + this.onZ * 0.8;
            boolean ends = !rock(level, x + this.inX, y, z + this.inZ) || !this.stands(x, z, this.wallY) || !level.noCollision(this, this.getBoundingBox().deflate(0.05).move(this.onX * 0.5, 0.0, this.onZ * 0.5));
            double left = (hunter.getX() - this.getX()) * this.onX + (hunter.getZ() - this.getZ()) * this.onZ;
            if (ends || this.age >= 40 || this.age >= 14 && left < 2.0) {
               if (flat(this.getX(), this.getZ(), hunter) < 9.5) {
                  this.act(POUNCE);
               } else {
                  this.climb = 80;
                  this.done(5);
               }
               return;
            }
         }
         double speed = this.age <= 4 ? 0.12 : 0.42;
         this.setDeltaMovement(this.onX * speed + this.inX * 0.08, this.age <= 8 ? 0.27 : 0.0, this.onZ * speed + this.inZ * 0.08);
         this.hasImpulse = true;
      }

      /** It is set down where the one it held stands: there is always room there. */
      @Override
      protected void letGo() {
         if (this.held != null && this.level() instanceof ServerLevel level) {
            ServerPlayer on = level.getServer().getPlayerList().getPlayer(this.held);
            this.held = null;
            if (on != null && on.level() == level && on.distanceToSqr(this) < 16.0) {
               this.moveTo(on.getX(), on.getY(), on.getZ(), this.getYRot(), 0.0F);
               this.lunge(-0.5, 0.25);
            }
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == LATCH || this.act() == POUNCE) {
            this.climb = 200;
            this.act(BACK);
            this.lunge(-0.35, 0.3);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean did = super.hurt(source, amount);
         if (did && this.act() == HANG && source.getEntity() instanceof ServerPlayer) {
            this.struck++;
         }
         return did;
      }
   }

   // ---------------------------------------------------------------- the Hewer

   public static final class Hewer extends Drake {
      public static final int PICK = FIRST + 1, SPLIT = FIRST + 2, THROAT = FIRST + 3, HURL = FIRST + 4, DIG = FIRST + 5, RISE = FIRST + 6;
      static final int LEFT = 1;
      private int split = 40, rock = 30 + this.random.nextInt(60), dig = 80 + this.random.nextInt(120), waits;
      /** Where it throws, and where it is under the ground. */
      private Vec3 at = Vec3.ZERO;
      private double digX, digY, digZ;

      public Hewer(EntityType<? extends Hewer> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "hewer";
      }

      @Override
      protected SoundEvent voice() {
         return SoundEvents.SNIFFER_HURT;
      }

      @Override
      protected float pitch() {
         return 1.2F;
      }

      @Override
      protected int waking() {
         return 24;
      }

      @Override
      protected int dying() {
         return 40;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.split > 0) {
            this.split--;
         }
         if (this.rock > 0) {
            this.rock--;
         }
         if (this.dig > 0) {
            this.dig--;
         }
         // asleep means at work: a blow on the bone every two seconds, and all of them in step with the art
         if (this.asleep() && Math.floorMod((int)level.getGameTime() + this.beat(), 40) == 20 && this.nearest() != null) {
            this.sound(SoundEvents.BONE_BLOCK_HIT, 2.2F, 0.6F);
            this.sound(SoundEvents.ANVIL_LAND, 0.10F, 1.8F);
            Vec3 at = this.ahead(1.9);
            level.sendParticles(DUST, at.x, this.getY() + 1.2, at.z, 10, 0.2, 0.3, 0.2, 0.05);
         }
      }

      /** The blow it strikes at work falls at its own moment. */
      public int beat() {
         return this.getId() * 13 % 40;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean flat = Math.abs(hunter.getY() - this.getY()) < 1.8;
         if (this.gap <= 0) {
            boolean dig = this.dig <= 0 && distance > 6.5 && distance < 26.0;
            boolean hurl = this.rock <= 0 && distance > 5.5 && distance < 20.0 && this.hasLineOfSight(hunter);
            if (dig && (!hurl || this.random.nextBoolean())) {
               this.act(DIG);
               return;
            }
            if (hurl) {
               this.settle();
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 8.0F);
               if (this.off(hunter) < 20.0F) {
                  this.flag(LEFT, this.random.nextBoolean());
                  this.act(HURL);
               }
               return;
            }
         }
         // another is at it: it goes round to the side, but it does not wait for long
         if (distance < 8.0 && this.waits < 40 && this.covered(hunter)) {
            this.waits++;
            this.round(hunter, 5.0, 1.0);
            return;
         }
         if (this.gap <= 0 && flat && this.off(hunter) < 35.0F) {
            if (this.split <= 0 && distance > 2.6 && distance < 9.0 && this.hasLineOfSight(hunter)) {
               this.waits = 0;
               this.act(SPLIT);
               return;
            }
            if (distance < 3.3) {
               this.flag(LEFT, this.random.nextBoolean());
               this.waits = 0;
               this.act(PICK);
               return;
            }
         }
         if (this.gap > 8 && distance < 6.0 && this.tickCount % 200 < 120) {
            // after a blow it works its way round
            this.round(hunter, 3.8, 0.9);
            return;
         }
         this.come(hunter, 2.7, 1.0, 6.0F);
      }

      @Override
      protected boolean away() {
         return this.act() == DIG && this.age >= 18 || this.act() == RISE && this.age < 14;
      }

      /** A place to come up beside a hunter: to the side they do not look to, or behind them. */
      private Vec3 beside(ServerLevel level, ServerPlayer hunter) {
         if (this.stage == null) {
            return null;
         }
         int k = this.random.nextBoolean() ? 1 : -1;
         for (int q : new int[] {100, -100, 150, -150, 60, -60}) {
            double a = Math.toRadians(hunter.getYRot() + q * k), x = hunter.getX() - Math.sin(a) * 2.5, z = hunter.getZ() + Math.cos(a) * 2.5;
            double h = Floor13Ground.walk((int)Math.round(this.stage.x(x)), (int)Math.round(this.stage.z(z))), y = h + this.stage.middle.getY();
            if (h == Floor13Ground.NONE || Math.abs(y - hunter.getY()) > 2.5) {
               continue;
            }
            double w = this.getBbWidth() / 2.0;
            if (level.noCollision(this, new AABB(x - w, y + 0.6, z - w, x + w, y + 0.6 + this.getBbHeight(), z + w))) {
               return new Vec3(x, y + 0.6, z);
            }
         }
         return null;
      }

      @Override
      protected void blow(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case PICK -> {
               if (this.age < 11 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 6.0F);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.SNIFFER_SNIFFING, 1.2F, 0.7F);
               }
               if (this.age == 9) {
                  double a = Math.toRadians(this.getYRot()), k = this.flag(LEFT) ? 1 : -1;
                  level.sendParticles(dye(GOLD, 2.0F), this.getX() + Math.cos(a) * 1.1 * k, this.getY() + 3.0, this.getZ() + Math.sin(a) * 1.1 * k, 10, 0.15, 0.25, 0.15, 0.0);
                  this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0.7F, 1.6F);
               }
               if (this.age == 16) {
                  this.swing(3.4, 60.0F, 1.0F);
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
                  this.sound(SoundEvents.BONE_BLOCK_BREAK, 1.2F, 0.7F);
                  Vec3 at = this.ahead(2.6);
                  this.puff(level, at.x, at.z, 10, 0.4);
                  this.ring();
               }
               if (this.age >= 26 && this.act() == PICK) {
                  this.done(40);
               }
            }
            case SPLIT -> {
               if (this.age <= 5 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 9.0F);
               }
               if (this.age == 2) {
                  this.sound(SoundEvents.BREEZE_INHALE, 1.3F, 0.5F);
               }
               if (this.age == 6) {
                  // five blows in a row along one line, each a little later
                  for (int i = 0; i < 5; i++) {
                     Vec3 at = this.ahead(2.2 + i * 1.9);
                     if (this.solid(at.x, at.z) || this.ground(at.x, at.z) == this.getY()) {
                        this.warn(at.x, at.z, 0.8, 20 + i * 2, 1.4F, () -> {
                           this.puff(level, at.x, at.z, 14, 0.4);
                           level.playSound(null, at.x, at.y, at.z, SoundEvents.BONE_BLOCK_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.6F);
                        });
                     }
                  }
               }
               if (this.age > 6 && this.age < 26 && this.age % 4 == 0) {
                  this.lane(level, 1.2, 10.6, 0.8 * WIDER, ORANGE);
               }
               if (this.age == 26) {
                  this.sound(SoundEvents.ANVIL_LAND, 0.5F, 0.7F);
                  this.sound(SoundEvents.BONE_BLOCK_BREAK, 1.8F, 0.5F);
                  this.ring();
               }
               if (this.age >= 64) {
                  this.split = 150;
                  this.done(78);
               }
            }
            case HURL -> {
               if (this.age < 16 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 6.0F);
               }
               if (this.age == 2) {
                  this.sound(SoundEvents.SNIFFER_SNIFFING, 1.4F, 0.6F);
               }
               if (this.age == 10) {
                  Vec3 at = this.ahead(1.8);
                  this.sound(SoundEvents.BONE_BLOCK_BREAK, 1.6F, 0.5F);
                  this.sound(SoundEvents.ANVIL_LAND, 0.25F, 1.5F);
                  this.puff(level, at.x, at.z, 18, 0.4);
               }
               if (this.age == 16) {
                  if (hunter == null) {
                     this.done(20);
                     return;
                  }
                  this.at = new Vec3(hunter.getX(), hunter.onGround() ? hunter.getY() : Math.min(hunter.getY(), this.ground(hunter.getX(), hunter.getZ()) + 0.1), hunter.getZ());
                  if (hunter.getY() - this.at.y > 4.0) {
                     this.at = hunter.position();
                  }
                  this.aim(this.ahead(1.0).add(0.0, 3.0, 0.0), this.at, 1.8, 11);
                  this.sound(SoundEvents.SNIFFER_HURT, 1.2F, 0.6F);
               }
               if (this.age > 16 && this.age < 27) {
                  this.face(this.at.x, this.at.z, 6.0F);
               }
               if (this.age == 27) {
                  if (this.at != Vec3.ZERO) {
                     this.heave(this.ahead(1.0).add(0.0, 3.0, 0.0), this.at, 1.0F, 1.0F, 1.8);
                  }
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
               }
               if (this.age >= 42) {
                  this.rock = 150 + this.random.nextInt(60);
                  this.done(36);
               }
            }
            case DIG -> {
               this.settle();
               if (this.age <= 6 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8.0F);
               }
               if (this.age == 2) {
                  this.sound(SoundEvents.SNIFFER_SNIFFING, 1.6F, 0.5F);
               }
               if (this.age >= 7 && this.age < 20 && this.age % 3 == 1) {
                  Vec3 at = this.ahead(0.9);
                  this.sound(SoundEvents.BONE_BLOCK_BREAK, 1.2F, 0.5F + this.age * 0.02F);
                  this.puff(level, at.x, at.z, 16, 0.7);
               }
               if (this.age == 20) {
                  this.digX = this.getX();
                  this.digY = this.getY();
                  this.digZ = this.getZ();
               }
               if (this.age > 20) {
                  double dx = hunter == null ? 0.0 : hunter.getX() - this.digX, dz = hunter == null ? 0.0 : hunter.getZ() - this.digZ, far = Math.hypot(dx, dz);
                  if (far > 2.4) {
                     this.digX += dx / far * 0.62;
                     this.digZ += dz / far * 0.62;
                     if (this.stage != null) {
                        double h = Floor13Ground.walk((int)Math.round(this.stage.x(this.digX)), (int)Math.round(this.stage.z(this.digZ)));
                        this.digY = h == Floor13Ground.NONE ? this.digY : h + this.stage.middle.getY();
                     }
                  }
                  // the ground heaves up over it as it goes
                  level.sendParticles(DUST, this.digX, this.digY + 0.15, this.digZ, 8, 0.35, 0.1, 0.35, 0.08);
                  if (this.age % 2 == 0) {
                     dot(level, dye(ORANGE, 1.5F), this.digX, this.digY + 0.25, this.digZ);
                  }
                  if (this.age % 4 == 0) {
                     level.playSound(null, this.digX, this.digY, this.digZ, SoundEvents.BONE_BLOCK_HIT, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.5F);
                  }
                  if (this.age >= 32 && far <= 2.8 || this.age >= 66) {
                     Vec3 up = hunter == null || far > 6.0 ? null : this.beside(level, hunter);
                     if (up != null) {
                        this.moveTo(up.x, up.y, up.z, this.getYRot(), 0.0F);
                        this.setDeltaMovement(Vec3.ZERO);
                     }
                     this.act(RISE);
                  }
               }
            }
            case RISE -> {
               this.settle();
               if (this.age < 14 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 24.0F);
               }
               if (this.age == 1) {
                  this.warn(this.getX(), this.getZ(), 1.6, 13, 0.9F, () -> {
                     this.puff(level, this.getX(), this.getZ(), 50, 1.2);
                     this.sound(SoundEvents.BONE_BLOCK_BREAK, 2.0F, 0.5F);
                     this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.5F, 1.2F);
                     this.ring();
                  });
               }
               if (this.age < 14 && this.age % 3 == 1) {
                  this.puff(level, this.getX(), this.getZ(), 8, 0.7);
                  this.sound(SoundEvents.BONE_BLOCK_HIT, 1.6F, 0.5F + this.age * 0.04F);
               }
               if (this.age >= 28) {
                  this.dig = 240 + this.random.nextInt(100);
                  this.done(6);
               }
            }
            default -> {
               if (this.age >= 40) {
                  this.done(16);
               }
            }
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == PICK) {
            this.act(THROAT);
            this.sound(SoundEvents.SNIFFER_HURT, 1.4F, 0.8F);
         }
      }

      /** Both claws are in the ground, or its throat is open, or it has nothing left to hold the plate up with. */
      private boolean plated() {
         int act = this.act();
         return act != THROAT && act != CRY && act != REEL && !(act == SPLIT && this.age > 26) && !this.dead;
      }

      @Override
      protected float open(DamageSource source) {
         if (this.act() == THROAT) {
            return 1.5F;
         }
         Vec3 from = source.getSourcePosition() == null ? source.getEntity().position() : source.getSourcePosition();
         if (this.plated() && Math.abs(this.bearing(from.x, from.z)) <= 50.0F && this.level() instanceof ServerLevel level) {
            Vec3 at = this.ahead(1.7);
            level.sendParticles(ParticleTypes.CRIT, at.x, this.getY() + 1.7, at.z, 8, 0.2, 0.3, 0.2, 0.2);
            this.sound(SoundEvents.SHIELD_BLOCK, 0.7F, 1.3F);
            return 0.34F;
         }
         return super.open(source);
      }
   }

   // ---------------------------------------------------------------- the Hauler

   public static final class Hauler extends Drake {
      public static final int SWEEP = FIRST + 1, TRAMPLE = FIRST + 2, SIT = FIRST + 3, JOLT = FIRST + 4, CAST = FIRST + 5, WHEEL = FIRST + 6;
      /** What lies on its sled: three lumps, and the sawn block. {@link #form} less one is how many it has thrown. */
      public static final int LOAD = 4;
      /** The side it sweeps from is its left; its trace is broken. */
      static final int LEFT = 1, LOOSE = 2;
      public static final double TRACE = 4.7;
      private static final double GROUND = 26.0;
      /** Where the sled is, counted from the Hauler: degrees behind it (0 straight behind), and how far. The same rule on both sides. */
      public float sledTurn, sledTurnO, sledYaw, sledYawO;
      private double sledX, sledZ;
      private boolean sledSet;
      private final Set<UUID> hit = new HashSet<>();
      private final Set<UUID> ran = new HashSet<>();
      private int last, cast = 60, wheel = 100;
      private float wheels;
      private Vec3 at = Vec3.ZERO;

      public Hauler(EntityType<? extends Hauler> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "hauler";
      }

      @Override
      protected SoundEvent voice() {
         return SoundEvents.CAMEL_HURT;
      }

      @Override
      protected float pitch() {
         return 0.5F;
      }

      @Override
      protected int waking() {
         return 30;
      }

      @Override
      protected int dying() {
         return 50;
      }

      @Override
      protected boolean small() {
         return false;
      }

      public boolean loose() {
         return this.flag(LOOSE);
      }

      /** Degrees from straight ahead, to its right, at which the sled is during a sweep. */
      public static float swept(float t, boolean left) {
         float f = Mth.clamp((t - 28.0F) / 10.0F, 0.0F, 1.0F), back = Mth.clamp((t - 20.0F) / 8.0F, 0.0F, 1.0F) * (1.0F - f) * 12.0F;
         return (left ? -1 : 1) * (180.0F + back - 200.0F * f);
      }

      /** How far the sled lags, in degrees, while it turns its back to a hunter and swings the sled between. */
      public static float lagging(float t) {
         return t <= 14.0F || t >= 34.0F ? 0.0F : 50.0F * Mth.sin((t - 14.0F) / 20.0F * Mth.PI);
      }

      /** It stands behind its sled. */
      private boolean walled() {
         return this.act() == WHEEL && this.age >= 30;
      }

      @Override
      protected boolean kicks() {
         return super.kicks() && this.act() != WHEEL;
      }

      @Override
      public void tick() {
         super.tick();
         this.drag();
      }

      private void drag() {
         float yaw = this.yBodyRot;
         if (!this.sledSet) {
            double a = Math.toRadians(yaw);
            this.sledSet = true;
            this.sledX = this.getX() + Math.sin(a) * TRACE;
            this.sledZ = this.getZ() - Math.cos(a) * TRACE;
            this.sledYaw = yaw;
         }
         this.sledTurnO = this.sledTurn;
         this.sledYawO = this.sledYaw;
         if (this.act() == SWEEP && this.acting(0.0F) >= 20.0F && this.acting(0.0F) <= 38.0F) {
            double b = Math.toRadians(yaw + swept(this.acting(0.0F), this.flag(LEFT)));
            this.sledX = this.getX() - Math.sin(b) * (TRACE + 0.5);
            this.sledZ = this.getZ() + Math.cos(b) * (TRACE + 0.5);
         }
         if (this.act() == WHEEL && this.acting(0.0F) >= 14.0F && this.acting(0.0F) <= 34.0F) {
            double b = Math.toRadians(yaw + 180.0F - (this.flag(LEFT) ? 1 : -1) * lagging(this.acting(0.0F)));
            this.sledX = this.getX() - Math.sin(b) * TRACE;
            this.sledZ = this.getZ() + Math.cos(b) * TRACE;
         }
         double dx = this.sledX - this.getX(), dz = this.sledZ - this.getZ(), far = Math.max(0.01, Math.hypot(dx, dz));
         double keep = this.act() == SWEEP ? TRACE + 0.5 : TRACE;
         if (far > keep || far < keep - 1.2) {
            double to = far > keep ? keep : keep - 1.2;
            this.sledX = this.getX() + dx / far * to;
            this.sledZ = this.getZ() + dz / far * to;
         }
         // where it lies, from straight behind; from the front it is drawn round again
         float behind = Mth.wrapDegrees((float)Math.toDegrees(Mth.atan2(this.sledZ - this.getZ(), this.sledX - this.getX())) + 90.0F - yaw);
         if (this.act() != SWEEP && Math.abs(behind) > 75.0F) {
            behind -= Math.signum(behind) * Math.min(4.0F, Math.abs(behind) - 75.0F);
            double b = Math.toRadians(yaw + behind), d = Math.hypot(this.sledX - this.getX(), this.sledZ - this.getZ());
            this.sledX = this.getX() + Math.sin(b) * d;
            this.sledZ = this.getZ() - Math.cos(b) * d;
         }
         this.sledTurn = behind;
         this.sledYaw = Mth.wrapDegrees(yaw + behind);
      }

      public double sledFar() {
         return Math.hypot(this.sledX - this.getX(), this.sledZ - this.getZ());
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.cast > 0) {
            this.cast--;
         }
         if (this.wheel > 0) {
            this.wheel--;
         }
         if (!this.loose() && !this.asleep() && this.getHealth() < this.getMaxHealth() * 0.5F && this.isAlive()) {
            this.snap();
         }
         if (this.act() == REST && this.getDeltaMovement().horizontalDistanceSqr() > 0.002 && this.tickCount % 16 == 0) {
            this.sound(SoundEvents.RAVAGER_STEP, 1.0F, 0.6F);
            this.puff(level, this.getX(), this.getZ(), 4, 0.8);
            if (!this.loose()) {
               this.sound(SoundEvents.CHAIN_STEP, 0.8F, 0.7F);
               this.sound(SoundEvents.WOOD_STEP, 0.9F, 0.4F);
            }
         }
      }

      /** The trace breaks: the sled stays where it is. */
      void snap() {
         if (this.loose() || !(this.level() instanceof ServerLevel level) || this.stage == null) {
            return;
         }
         this.flag(LOOSE, true);
         this.clearFloor();
         this.stage.prop("sled", this.stage.x(this.sledX), this.ground(this.sledX, this.sledZ) - this.stage.middle.getY(), this.stage.z(this.sledZ), this.sledYaw, Mth.clamp(this.form() - 1, 0, LOAD));
         this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.24);
         this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.6F);
         this.sound(SoundEvents.CAMEL_HURT, 1.6F, 0.45F);
         this.puff(level, this.sledX, this.sledZ, 20, 1.0);
         if (this.act() != SLEEP && this.act() != WAKE) {
            this.act(JOLT);
         }
      }

      /** Its own ground: not the mouth, not the hip, not the arm road, and no farther from its place than this. */
      private boolean mine(double x, double z) {
         if (this.postTo(x, z) > GROUND || this.stage == null) {
            return this.stage == null;
         }
         double fx = this.stage.x(x), fz = this.stage.z(z);
         return fz < 8.0 && fx > -34.0 && !(fz < -56.0 && fx < 32.0);
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && !this.loose() && this.cast <= 0 && this.form() <= LOAD && distance > 7.0 && distance < 24.0 && this.hasLineOfSight(hunter)) {
            // whoever stands off gets what lies on the sled, on its own ground or not
            this.settle();
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 5.0F);
            if (this.off(hunter) < 20.0F) {
               this.begin(CAST);
            }
            return;
         }
         if (!this.mine(hunter.getX(), hunter.getZ()) && distance > 7.0) {
            if (this.fromPost() > 5.0) {
               this.homeward(1.0);
            } else {
               this.face(hunter.getX(), hunter.getZ(), 3.0F);
            }
            return;
         }
         if (this.gap <= 0 && Math.abs(hunter.getY() - this.getY()) < 2.4) {
            if (this.loose() && distance < 3.9 && this.last != SIT) {
               this.begin(SIT);
               return;
            }
            if (!this.loose() && this.wheel <= 0 && distance < 7.5 && this.off(hunter) < 60.0F && this.getHealth() < this.getMaxHealth() * 0.92F) {
               float away = Mth.wrapDegrees(this.bearing(hunter.getX(), hunter.getZ()) + 180.0F);
               this.wheels = away / 16.0F;
               this.flag(LEFT, away > 0.0F);
               this.begin(WHEEL);
               return;
            }
            if (!this.loose() && distance > 2.4 && distance < 7.2 && this.last != SWEEP) {
               this.flag(LEFT, this.bearing(hunter.getX(), hunter.getZ()) < 0.0F);
               this.begin(SWEEP);
               return;
            }
            if (distance > 3.0 && distance < 11.0 && this.off(hunter) < 45.0F) {
               this.begin(TRAMPLE);
               return;
            }
            if (!this.loose() && distance > 2.4 && distance < 7.2) {
               this.flag(LEFT, this.bearing(hunter.getX(), hunter.getZ()) < 0.0F);
               this.begin(SWEEP);
               return;
            }
            if (this.loose() && distance < 3.9) {
               this.begin(SIT);
               return;
            }
         }
         this.come(hunter, this.gap > 0 ? 3.4 : 2.9, 1.0, 5.0F);
      }

      private void begin(int act) {
         this.last = act;
         this.hit.clear();
         this.ran.clear();
         this.act(act);
      }

      private void strike(ServerPlayer player, float power, double push) {
         if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * push, 0.36);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SWEEP -> {
               boolean left = this.flag(LEFT);
               if (this.age == 2) {
                  this.sound(SoundEvents.CAMEL_AMBIENT, 1.6F, 0.5F);
               }
               if (this.age % 7 == 5 && this.age < 28) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.5F + this.age * 0.02F);
               }
               if (this.age < 28 && this.age % 4 == 1) {
                  double from = left ? -180.0 : -20.0, to = left ? 20.0 : 180.0;
                  this.arc(level, 3.0, from, to, RIM);
                  this.arc(level, 3.2, from, to, ORANGE);
                  this.arc(level, 7.5, from, to, ORANGE);
               }
               if (this.age == 28) {
                  this.sound(SoundEvents.WOOD_BREAK, 1.8F, 0.4F);
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.4F);
               }
               if (this.age >= 28 && this.age <= 38) {
                  float at = swept(this.age, left);
                  double b = Math.toRadians(this.getYRot() + at);
                  this.puff(level, this.getX() - Math.sin(b) * 5.2, this.getZ() + Math.cos(b) * 5.2, 6, 0.7);
                  for (ServerPlayer player : this.hunters(9.0)) {
                     double d = flat(this.getX(), this.getZ(), player);
                     if (d > 2.9 && d < 7.7 && Math.abs(player.getY() - this.getY()) < 2.4 && Math.abs(Mth.wrapDegrees(this.bearing(player.getX(), player.getZ()) - at)) < 20.0F && this.hit.add(player.getUUID())) {
                        this.strike(player, 1.5F, 1.2);
                        if (this.act() != SWEEP) {
                           return;
                        }
                     }
                  }
               }
               if (this.age == 38) {
                  this.ring();
               }
               if (this.age >= 48) {
                  this.done(70);
               }
            }
            case TRAMPLE -> {
               if (this.age <= 4 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12.0F);
               }
               if (this.age == 3) {
                  this.sound(SoundEvents.CAMEL_DASH_READY, 1.6F, 0.5F);
                  this.sound(SoundEvents.WOOD_BREAK, 1.0F, 0.3F);
               }
               if (this.age >= 4 && this.age < 24 && this.age % 4 == 0) {
                  this.lane(level, 1.4, 12.4, 1.5, GOLD);
               }
               if (this.age >= 24 && this.age < 40) {
                  Vec3 to = this.ahead(1.6);
                  if (!this.solid(to.x, to.z) || !this.mine(to.x, to.z)) {
                     this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                  } else {
                     Vec3 way = this.ahead(0.70).subtract(this.position());
                     this.setDeltaMovement(way.x, this.getDeltaMovement().y, way.z);
                     this.hasImpulse = true;
                  }
                  if (this.age % 5 == 0) {
                     this.sound(SoundEvents.RAVAGER_STEP, 1.6F, 0.5F);
                     this.puff(level, this.getX(), this.getZ(), 10, 1.0);
                  }
                  for (ServerPlayer player : this.hunters(5.0)) {
                     double q = Math.toRadians(this.bearing(player.getX(), player.getZ())), d = flat(this.getX(), this.getZ(), player);
                     if (Math.abs(Math.sin(q) * d) < 1.6 && Math.cos(q) * d > -0.6 && Math.cos(q) * d < 2.6 && Math.abs(player.getY() - this.getY()) < 2.4 && this.hit.add(player.getUUID())) {
                        this.strike(player, 1.3F, 1.0);
                        if (this.act() != TRAMPLE) {
                           return;
                        }
                     }
                  }
               }
               // the sled comes by a little later, over the same ground
               if (!this.loose() && this.age >= 30 && this.age < 48) {
                  for (ServerPlayer player : this.hunters(9.0)) {
                     if (flat(this.sledX, this.sledZ, player) < 1.7 && Math.abs(player.getY() - this.getY()) < 2.0 && this.ran.add(player.getUUID())) {
                        this.burnt(player, 0.8F);
                     }
                  }
               }
               if (this.age >= 52) {
                  this.done(100);
               }
            }
            case SIT -> {
               if (this.age == 1) {
                  this.warn(this.getX(), this.getZ(), 3.6, 24, 1.5F, () -> {
                     this.puff(level, this.getX(), this.getZ(), 50, 2.0);
                     this.ring();
                  });
                  this.sound(SoundEvents.CAMEL_STAND, 1.6F, 0.5F);
               }
               if (this.age == 25) {
                  this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.7F, 0.6F);
                  this.sound(SoundEvents.CAMEL_SIT, 1.8F, 0.5F);
               }
               if (this.age >= 42) {
                  this.done(74);
               }
            }
            case CAST -> {
               boolean block = this.form() == LOAD;
               double radius = block ? 2.8 : 2.0;
               Vec3 from = new Vec3(this.sledX, this.getY() + (block ? 2.4 : 3.0), this.sledZ);
               if (this.age < 18 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 5.0F);
               }
               if (this.age == 2) {
                  this.sound(SoundEvents.CAMEL_DASH_READY, 1.6F, 0.4F);
               }
               if (this.age % 6 == 2 && this.age < 28) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.5F + this.age * 0.02F);
               }
               if (this.age == 18) {
                  if (hunter == null || this.loose() || this.form() > LOAD) {
                     this.done(20);
                     return;
                  }
                  this.at = hunter.onGround() ? hunter.position() : new Vec3(hunter.getX(), hunter.getY() - this.ground(hunter.getX(), hunter.getZ()) > 4.0 ? hunter.getY() : this.ground(hunter.getX(), hunter.getZ()), hunter.getZ());
                  this.aim(from, this.at, radius, 12);
                  this.sound(SoundEvents.WOOD_BREAK, 1.4F, 0.4F);
               }
               if (this.age == 30) {
                  if (this.at != Vec3.ZERO && !this.loose() && this.form() <= LOAD) {
                     this.heave(from, this.at, block ? 2.0F : 1.1F, block ? 1.5F : 1.2F, radius);
                     this.form(this.form() + 1);
                  }
                  this.sound(SoundEvents.WOOD_BREAK, 2.0F, 0.6F);
                  this.sound(SoundEvents.CAMEL_DASH, 1.8F, 0.5F);
                  this.puff(level, this.sledX, this.sledZ, 20, 0.9);
               }
               if (this.age >= 46) {
                  this.cast = 150;
                  this.done(50);
               }
            }
            case WHEEL -> {
               boolean left = this.flag(LEFT);
               this.settle();
               if (this.age == 1) {
                  this.sound(SoundEvents.CAMEL_AMBIENT, 1.8F, 0.4F);
               }
               if (this.age < 14 && this.age % 4 == 1) {
                  double a = left ? -180.0 : -10.0, b = left ? 10.0 : 180.0;
                  this.arc(level, 2.8, a, b, ORANGE);
                  this.arc(level, 6.8, a, b, ORANGE);
                  this.arc(level, 6.6, a, b, RIM);
                  this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 0.6F);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.WOOD_BREAK, 1.6F, 0.5F);
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.5F);
               }
               if (this.age >= 14 && this.age < 30) {
                  float yaw = this.getYRot() + this.wheels;
                  this.setYRot(yaw);
                  this.yBodyRot = yaw;
                  this.setYHeadRot(yaw);
               }
               if (this.age >= 15 && this.age <= 34) {
                  this.puff(level, this.sledX, this.sledZ, 6, 0.7);
                  for (ServerPlayer player : this.hunters(9.0)) {
                     if (flat(this.sledX, this.sledZ, player) < 2.1 && Math.abs(player.getY() - this.getY()) < 2.4 && this.hit.add(player.getUUID())) {
                        this.strike(player, 0.7F, 0.8);
                        if (this.act() != WHEEL) {
                           return;
                        }
                     }
                  }
               }
               if (this.age == 34) {
                  this.sound(SoundEvents.WOOD_HIT, 1.8F, 0.4F);
                  this.ring();
               }
               if (this.age > 34 && hunter != null) {
                  // it keeps the sled between them
                  this.face(this.getX() * 2.0 - hunter.getX(), this.getZ() * 2.0 - hunter.getZ(), 2.5F);
               }
               if (this.age >= 72 || this.age > 36 && this.loose()) {
                  this.wheel = 260;
                  if (hunter != null && !this.loose() && flat(this.getX(), this.getZ(), hunter) < 8.0) {
                     // and from there the sled comes round
                     this.flag(LEFT, this.bearing(hunter.getX(), hunter.getZ()) < 0.0F);
                     this.begin(SWEEP);
                  } else {
                     this.done(20);
                  }
               }
            }
            default -> {
               if (this.age >= 40) {
                  this.done(20);
               }
            }
         }
      }

      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == SWEEP || this.act() == TRAMPLE || this.act() == WHEEL) {
            this.wheel = Math.max(this.wheel, 200);
            this.act(JOLT);
            this.setDeltaMovement(Vec3.ZERO);
            this.sound(SoundEvents.WOOD_BREAK, 1.8F, 0.6F);
         }
      }

      @Override
      protected float open(DamageSource source) {
         if (this.walled()) {
            Vec3 from = source.getSourcePosition() == null ? source.getEntity().position() : source.getSourcePosition();
            if (Math.abs(this.bearing(from.x, from.z)) >= 130.0F) {
               this.sound(SoundEvents.SHIELD_BLOCK, 0.8F, 0.7F);
               return 0.25F;
            }
         }
         return this.act() == JOLT ? 1.25F : super.open(source);
      }
   }

   // ---------------------------------------------------------------- the Glut

   public static final class Glut extends Drake {
      public static final int BUTT = FIRST + 1, SPILL = FIRST + 2, BELLY = FIRST + 3, SEAM = FIRST + 4, GULP = FIRST + 5, FULL = FIRST + 6, SPIT = FIRST + 7, CHOKE = FIRST + 8, ROLL = FIRST + 9;
      /** The side it rolls to is its left. */
      static final int LEFT = 1;
      /** Ticks a hunter stays in it. */
      private static final int INSIDE = 44;
      private final List<double[]> pools = new ArrayList<>();
      private final Set<UUID> hit = new HashSet<>();
      private int spilt, gulped = 60, rolled = 40;
      private double rollX, rollZ;

      public Glut(EntityType<? extends Glut> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "glut" + Mth.clamp(this.form(), 1, 3);
      }

      @Override
      protected boolean grieves() {
         return false;
      }

      @Override
      protected SoundEvent voice() {
         return SoundEvents.SLIME_BLOCK_HIT;
      }

      @Override
      protected float pitch() {
         return 0.5F;
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected int dying() {
         return 64;
      }

      @Override
      protected boolean small() {
         return false;
      }

      private double belly() {
         return this.form() == 1 ? 4.4 : this.form() == 2 ? 3.8 : 3.2;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.spilt > 0) {
            this.spilt--;
         }
         if (this.gulped > 0) {
            this.gulped--;
         }
         if (this.rolled > 0) {
            this.rolled--;
         }
         for (Iterator<double[]> it = this.pools.iterator(); it.hasNext();) {
            double[] p = it.next();
            if (--p[4] <= 0) {
               it.remove();
               continue;
            }
            if ((int)p[4] % 5 == 0) {
               circle(level, p[0], p[1] + 0.12, p[2], p[3], VIOLET, (int)(p[3] * 7));
               level.sendParticles(ParticleTypes.DRAGON_BREATH, p[0], p[1] + 0.15, p[2], 5, p[3] * 0.4, 0.05, p[3] * 0.4, 0.005);
            }
         }
         if (!this.pools.isEmpty() && this.tickCount % 10 == 0) {
            for (ServerPlayer player : this.hunters(40.0)) {
               for (double[] p : this.pools) {
                  if (flat(p[0], p[2], player) <= p[3] && Math.abs(player.getY() - p[1]) < 1.4) {
                     // however many pools one stands in, it burns once
                     this.burnt(player, 0.15F);
                     break;
                  }
               }
            }
         }
         if (!this.isAlive() || this.asleep()) {
            return;
         }
         float left = this.getHealth() / this.getMaxHealth();
         int want = left < 0.34F ? 3 : left < 0.67F ? 2 : 1;
         if (want > this.form() && this.act() == REST) {
            this.form(this.form() + 1);
            this.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(this.form() == 2 ? 0.24 : 0.28);
            this.act(SEAM);
            this.sound(SoundEvents.SLIME_BLOCK_BREAK, 2.0F, 0.5F);
            this.sound(SoundEvents.HONEY_BLOCK_BREAK, 2.0F, 0.6F);
            Fx.shards(level, this.getX(), this.getY() + 2.0, this.getZ(), 50, 1.4, 0.4, VIOLET);
         }
         if (this.act() == REST && this.getDeltaMovement().horizontalDistanceSqr() > 0.002 && this.tickCount % 18 == 0) {
            this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.2F, 0.6F);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && Math.abs(hunter.getY() - this.getY()) < 2.4) {
            if (this.gulped <= 0 && distance < 4.8 && this.off(hunter) < 40.0F && Holds.can(hunter)) {
               this.act(GULP);
               return;
            }
            if (this.rolled <= 0 && distance > 4.6 && distance < 11.0 && this.hasLineOfSight(hunter)) {
               this.act(ROLL);
               return;
            }
            if (distance < 4.2) {
               boolean ahead = this.off(hunter) < 42.0F;
               this.act(ahead && this.random.nextInt(3) != 0 ? BUTT : BELLY);
               return;
            }
            if (this.spilt <= 0 && distance < 10.0 && this.off(hunter) < 40.0F) {
               this.act(SPILL);
               return;
            }
         }
         this.come(hunter, 3.6, 1.0, 5.0F);
      }

      /** Whom it swallowed is free again. */
      @Override
      protected void letGo() {
         Holds.drop(this);
      }

      /** Its bite was turned aside, or a friend struck it with its mouth full. */
      @Override
      protected void parried(ServerPlayer player) {
         if (this.act() == GULP) {
            this.choke();
         }
      }

      private void choke() {
         this.gulped = 260;
         this.act(CHOKE);
         this.sound(SoundEvents.CAMEL_HURT, 1.6F, 0.4F);
         this.sound(SoundEvents.SLIME_BLOCK_BREAK, 1.6F, 0.6F);
      }

      /** Out again, at a friend if one stands about that way. */
      private void spit(ServerPlayer player) {
         if (!(this.level() instanceof ServerLevel level)) {
            return;
         }
         this.gulped = 320;
         this.act(SPIT);
         Vec3 mouth = this.ahead(3.0);
         double half = player.getBbWidth() / 2.0;
         if (level.noCollision(player, new AABB(mouth.x - half, mouth.y + 0.8, mouth.z - half, mouth.x + half, mouth.y + 0.8 + player.getBbHeight(), mouth.z + half))) {
            player.teleportTo(mouth.x, mouth.y + 0.8, mouth.z);
         }
         Holds.toss(this, player, 9.0, this.power(0.8F));
         this.sound(SoundEvents.LLAMA_SPIT, 2.0F, 0.4F);
         this.sound(SoundEvents.SLIME_BLOCK_BREAK, 2.0F, 0.5F);
         Fx.shards(level, mouth.x, mouth.y + 1.4, mouth.z, 30, 0.6, 0.4, VIOLET);
      }

      /** The edge of where it will roll: from beside it, as wide as it is long. */
      private void track(ServerLevel level) {
         ParticleOptions light = dye(ORANGE, 1.5F), dark = dye(RIM, 1.0F);
         for (double d = 1.6; d <= 10.6; d += 0.6) {
            for (int k = -1; k <= 1; k += 2) {
               double x = this.getX() + this.rollX * d - this.rollZ * 3.0 * k, z = this.getZ() + this.rollZ * d + this.rollX * 3.0 * k;
               dot(level, light, x, this.ground(x, z) + 0.15, z);
               dot(level, dark, x + this.rollZ * 0.22 * k, this.ground(x, z) + 0.12, z - this.rollX * 0.22 * k);
            }
         }
         for (double q = -3.0; q <= 3.0; q += 0.6) {
            double x = this.getX() + this.rollX * 10.6 - this.rollZ * q, z = this.getZ() + this.rollZ * 10.6 + this.rollX * q;
            dot(level, light, x, this.ground(x, z) + 0.15, z);
         }
      }

      @Override
      protected void blow(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case BUTT -> {
               if (this.age < 13 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 5.0F);
               }
               if (this.age == 10) {
                  Vec3 at = this.ahead(2.4);
                  level.sendParticles(dye(GOLD, 2.0F), at.x, this.getY() + 1.6, at.z, 10, 0.25, 0.2, 0.25, 0.0);
                  this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 0.7F, 1.4F);
               }
               if (this.age == 18) {
                  this.swing(4.0, 90.0F, 1.0F);
                  this.sound(SoundEvents.SLIME_BLOCK_FALL, 1.5F, 0.6F);
               }
               if (this.age >= 28) {
                  this.done(40);
               }
            }
            case SPILL -> {
               if (this.age < 16 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 3.0F);
               }
               if (this.age == 14) {
                  this.sound(SoundEvents.GENERIC_DRINK, 2.0F, 0.5F);
               }
               if (this.age < 24 && this.age % 3 == 0) {
                  this.arc(level, 2.2, -32.0, 32.0, ORANGE);
                  this.arc(level, 10.4, -32.0, 32.0, ORANGE);
                  this.arc(level, 10.1, -32.0, 32.0, RIM);
                  ParticleOptions light = dye(ORANGE, 1.5F);
                  for (int k = -1; k <= 1; k += 2) {
                     double a = Math.toRadians(this.getYRot() + 32.0 * k);
                     for (double d = 2.2; d < 10.4; d += 0.6) {
                        double x = this.getX() - Math.sin(a) * d, z = this.getZ() + Math.cos(a) * d;
                        dot(level, light, x, this.ground(x, z) + 0.15, z);
                     }
                  }
               }
               if (this.age == 24) {
                  this.sound(SoundEvents.SLIME_BLOCK_FALL, 2.0F, 0.5F);
                  this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 2.0F, 0.8F);
                  for (ServerPlayer player : this.hunters(13.0)) {
                     double d = flat(this.getX(), this.getZ(), player);
                     if (d > 1.8 && d < 10.6 && this.off(player) < 33.0F && Math.abs(player.getY() - this.getY()) < 2.4 && this.burnt(player, 1.2F)) {
                        Fight.throwBack(player, this.getX(), this.getZ(), 3.0, 0.3);
                     }
                  }
                  double[][] at = {{3.4, 0, 1.1}, {5.8, -14, 1.3}, {6, 15, 1.2}, {8.6, -20, 1.4}, {8.8, 1, 1.3}, {8.5, 21, 1.4}};
                  for (double[] p : at) {
                     double a = Math.toRadians(this.getYRot() + p[1]), x = this.getX() - Math.sin(a) * p[0], z = this.getZ() + Math.cos(a) * p[0];
                     if (this.solid(x, z)) {
                        this.pools.add(new double[] {x, this.ground(x, z), z, p[2] * WIDER, 80});
                        Fx.shards(level, x, this.ground(x, z) + 0.4, z, 12, 0.5, 0.25, VIOLET);
                     }
                  }
               }
               if (this.age >= 40) {
                  this.spilt = 150;
                  this.done(100);
               }
            }
            case BELLY -> {
               if (this.age == 1) {
                  this.warn(this.getX(), this.getZ(), this.belly(), 30, 1.6F, () -> {
                     this.puff(level, this.getX(), this.getZ(), 60, 2.2);
                     Fx.shards(level, this.getX(), this.getY() + 0.5, this.getZ(), 40, 1.8, 0.4, VIOLET);
                     this.ring();
                  });
                  this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 2.0F, 0.5F);
               }
               if (this.age == 31) {
                  this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.9F, 0.5F);
                  this.sound(SoundEvents.SLIME_BLOCK_FALL, 2.0F, 0.4F);
               }
               if (this.age >= 66) {
                  this.done(76);
               }
            }
            case GULP -> {
               if (this.age < 15 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 5.0F);
               }
               if (this.age == 2) {
                  this.sound(SoundEvents.BREEZE_INHALE, 1.8F, 0.4F);
                  this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.6F, 0.5F);
               }
               if (this.age >= 4 && this.age < 20 && this.age % 3 == 1) {
                  this.lane(level, 1.6, 4.8, 1.3, GOLD);
                  Vec3 at = this.ahead(4.2), to = this.ahead(3.0).subtract(at);
                  for (int i = 0; i < 4; i++) {
                     level.sendParticles(ParticleTypes.WHITE_ASH, at.x + this.random.nextGaussian() * 0.5, at.y + 0.6 + this.random.nextDouble(), at.z + this.random.nextGaussian() * 0.5, 0, to.x, 0.2, to.z, 0.4);
                  }
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.GENERIC_EAT, 2.0F, 0.4F);
                  for (ServerPlayer player : this.hunters(7.0)) {
                     double q = Math.toRadians(this.bearing(player.getX(), player.getZ())), d = flat(this.getX(), this.getZ(), player);
                     if (Math.cos(q) * d < 0.5 || Math.cos(q) * d > 4.8 || Math.abs(Math.sin(q) * d) > 1.6 || Math.abs(player.getY() - this.getY()) > 2.4) {
                        continue;
                     }
                     boolean bit = Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.6F));
                     if (this.act() != GULP) {
                        return;
                     }
                     if (bit && player.isAlive() && Holds.seize(this, player, INSIDE, 0.3, 0.7, this::spit)) {
                        this.act(FULL);
                        this.sound(SoundEvents.GENERIC_DRINK, 2.0F, 0.4F);
                        return;
                     }
                     if (bit) {
                        Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * 0.6, 0.3);
                     }
                  }
               }
               if (this.age >= 36) {
                  this.gulped = 160;
                  this.done(40);
               }
            }
            case FULL -> {
               ServerPlayer in = Holds.of(this);
               if (in == null) {
                  this.choke();
                  return;
               }
               this.settle();
               if (this.age % 12 == 0) {
                  this.burnt(in, 0.15F);
                  this.sound(SoundEvents.SLIME_BLOCK_HIT, 1.4F, 0.5F);
               }
               if (this.age % 5 == 0) {
                  Fx.shards(level, this.getX(), this.getY() + 1.6, this.getZ(), 4, 1.2, 0.1, VIOLET);
               }
               ServerPlayer friend = null;
               for (ServerPlayer other : this.hunters(15.0)) {
                  if (other != in && (friend == null || other.distanceToSqr(this) < friend.distanceToSqr(this))) {
                     friend = other;
                  }
               }
               if (friend != null) {
                  this.face(friend.getX(), friend.getZ(), 5.0F);
               }
               if (this.age == INSIDE - 12) {
                  this.sound(SoundEvents.BREEZE_INHALE, 1.8F, 0.6F);
               }
            }
            case SPIT -> {
               if (this.age >= 24) {
                  this.done(50);
               }
            }
            case CHOKE -> {
               if (this.age % 9 == 3 && this.age < 34) {
                  Vec3 at = this.ahead(3.2);
                  this.sound(SoundEvents.SLIME_BLOCK_HIT, 1.6F, 0.4F);
                  Fx.shards(level, at.x, at.y + 0.9, at.z, 8, 0.3, 0.2, VIOLET);
               }
               if (this.age >= 44) {
                  this.done(30);
               }
            }
            case ROLL -> {
               if (this.age <= 18 && hunter != null) {
                  double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ(), far = Math.max(0.1, Math.hypot(dx, dz));
                  if (this.age == 1) {
                     this.hit.clear();
                     this.flag(LEFT, this.bearing(hunter.getX(), hunter.getZ()) < 0.0F);
                     this.sound(SoundEvents.HONEY_BLOCK_SLIDE, 2.0F, 0.4F);
                  }
                  this.rollX = dx / far;
                  this.rollZ = dz / far;
               }
               if (this.age <= 26) {
                  // it turns its side to them: it will come over them like a cask
                  int k = this.flag(LEFT) ? 1 : -1;
                  this.face(this.getX() - this.rollZ * 5.0 * k, this.getZ() + this.rollX * 5.0 * k, 10.0F);
                  if (this.age >= 6 && this.age % 3 == 0) {
                     this.track(level);
                  }
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.SLIME_BLOCK_HIT, 1.8F, 0.4F);
               }
               if (this.age > 26 && this.age <= 44) {
                  double x = this.getX() + this.rollX * 2.2, z = this.getZ() + this.rollZ * 2.2;
                  boolean clear = this.solid(x, z);
                  this.setDeltaMovement(clear ? this.rollX * 0.5 : 0.0, this.getDeltaMovement().y, clear ? this.rollZ * 0.5 : 0.0);
                  this.hasImpulse = true;
                  if (this.age % 4 == 0) {
                     this.sound(SoundEvents.SLIME_BLOCK_FALL, 1.8F, 0.4F);
                     this.puff(level, this.getX(), this.getZ(), 14, 1.6);
                  }
                  for (ServerPlayer player : this.hunters(7.0)) {
                     double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ();
                     if (Math.abs(dx * this.rollX + dz * this.rollZ) < 2.0 && Math.abs(dx * this.rollZ - dz * this.rollX) < 3.2 && Math.abs(player.getY() - this.getY()) < 2.4 && this.hit.add(player.getUUID())
                        && this.burnt(player, 1.1F)) {
                        Fight.throwBack(player, this.getX() - this.rollX * 1.5, this.getZ() - this.rollZ * 1.5, Fight.blocks(this), 0.4);
                     }
                  }
               }
               if (this.age == 45) {
                  // it comes up on its side once more, and down on its belly
                  this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
                  this.warn(this.getX(), this.getZ(), 2.8, 14, 1.2F, () -> {
                     this.puff(level, this.getX(), this.getZ(), 50, 1.8);
                     Fx.shards(level, this.getX(), this.getY() + 0.5, this.getZ(), 30, 1.4, 0.4, VIOLET);
                     this.sound(SoundEvents.GENERIC_EXPLODE.value(), 0.8F, 0.6F);
                     this.sound(SoundEvents.SLIME_BLOCK_FALL, 2.0F, 0.4F);
                     this.ring();
                  });
               }
               if (this.age >= 88) {
                  this.rolled = 220;
                  this.done(50);
               }
            }
            default -> {
               if (this.age >= 24) {
                  this.done(16);
               }
            }
         }
      }

      /** It lies flat after its fall, or its throat is full: half as much again. */
      @Override
      protected float open(DamageSource source) {
         return this.act() == BELLY && this.age > 31 || this.act() == ROLL && this.age > 60 || this.act() == CHOKE ? 1.5F : 1.0F;
      }
   }
}
