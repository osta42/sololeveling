package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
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
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** The heirs, their pages, and the ninth. Every blow of theirs begins with a bow, a curtsey or an open hand. */
public final class Floor17Mobs {
   /** Common to all who can wear a crown or fetch one. */
   public static final int LIFT = 30, GIVE = 31, DON = 32, OPEN = 33, PRESENT = 34;
   /** Flags: wears the crown; carries it; has a hunter's strength in its sleeves. */
   public static final int CROWN = 0, CARRY = 1, LOOT = 2;
   /** The heaviest share of a blow, fury and all: more would fell a hunter at once. */
   static final float HEAVIEST = 1.6F;
   /** The Ninth's thrown crown: ticks out and back, how far to the side it swings, and the state of one that has been struck down. */
   public static final int FLIGHT = 36, FALLEN = 1 << 20;

   /** Where the thrown crown is after so many ticks: ahead, and to the side, in blocks. It goes out on one side and comes home on the other. */
   public static double[] flight(double ticks, double reach) {
      double k = Math.PI * Math.clamp(ticks / FLIGHT, 0, 1);
      return new double[] {reach * Math.sin(k), Math.min(3.0, reach * 0.24) * Math.sin(2 * k)};
   }
   static final int GOLD = 0xFFD56A, ORANGE = 0xFF7A1E, FLAKE = 0xE2BA60;

   private Floor17Mobs() {
   }

   abstract static class Heir extends FloorMob {
      /** Which crown, 0 to 3, and which seat, 0 to 7; -1 is a Page. */
      protected int pair, seat = -1;
      protected boolean turned;
      /** When the last attack ended, on the stage's clock. */
      protected int ended = -100;
      private Vec3 post, was;
      private float postYaw;
      private int still, side = 1, open = 40;
      protected final Set<ServerPlayer> hit = new HashSet<>();
      /** A Page of the Ninth's: it has no pair and no crown to fetch. */
      boolean serves;
      private ServerPlayer told;
      private int toldUntil, favour;

      Heir(EntityType<? extends Heir> type, Level level) {
         super(type, level);
      }

      void is(int pair, int seat) {
         this.pair = pair;
         this.seat = seat;
         this.form(this.kind());
         this.post = this.position();
         this.postYaw = this.getYRot();
         this.side = seat % 2 == 0 ? 1 : -1;
      }

      /** The form its shape is chosen by. */
      protected int kind() {
         return this.pair + 1;
      }

      protected final Floor17Fight hall() {
         return Floor17.fight(this.stage);
      }

      void crown(boolean on) {
         this.flag(CROWN, on);
         this.flag(CARRY, false);
      }

      final boolean crowned() {
         return this.flag(CROWN);
      }

      /** In the middle of a blow, or of its warning. */
      final boolean striking() {
         return this.isAlive() && this.act() >= FIRST && this.act() < LIFT;
      }

      // ------------------------------------------------------------- fury

      @Override
      protected float power(float share) {
         return super.power(Math.min(HEAVIEST, share * (this.crowned() ? 1.25F : 1.0F)));
      }

      /** Its Page has brought it something: for so long it rests less. */
      final void favour(int ticks) {
         this.favour = this.tickCount + ticks;
      }

      /** The Ninth has pointed: this hunter and no other, for so long. */
      final void told(ServerPlayer hunter, int ticks) {
         this.told = hunter;
         this.toldUntil = this.tickCount + ticks;
         this.prey(hunter);
         this.gap = Math.min(this.gap, 10);
      }

      @Override
      protected ServerPlayer nearest() {
         if (this.told != null) {
            if (this.tickCount < this.toldUntil && Fight.fair(this.told) && !this.told.hasDisconnected() && this.told.level() == this.level()) {
               return this.told;
            }
            this.told = null;
         }
         return super.nearest();
      }

      @Override
      protected void done(int gap) {
         if (this.act() >= FIRST && this.act() < LIFT && this.stage != null) {
            this.ended = this.stage.age;
         }
         super.done(this.crowned() || this.tickCount < this.favour ? gap * 3 / 4 : gap);
      }

      @Override
      protected void parried(ServerPlayer player) {
         this.turned = true;
      }

      /** Its blow was turned aside: it stands open for this long. */
      protected final void open(int ticks) {
         this.turned = false;
         this.open = ticks;
         this.act(OPEN);
      }

      // ------------------------------------------------------------- every tick

      protected boolean flies() {
         return false;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.post == null) {
            this.post = this.position();
            this.postYaw = this.getYRot();
         }
         if (this.isNoGravity() && !this.flies()) {
            this.setNoGravity(false);
         }
         this.fallDistance = 0;
         if (this.stage == null) {
            return;
         }
         if ((this.crowned() || this.tickCount < this.favour) && this.tickCount % 12 == 0 && !this.asleep()) {
            Fx.motes(level, this.getX(), this.getY() + this.getBbHeight() * 0.9, this.getZ(), 2, 0.4, 0.02, GOLD);
         }
         this.lost(level);
      }

      /** Who gets nowhere, or is where nobody should be, goes back to its seat and starts again. */
      private void lost(ServerLevel level) {
         if (this.asleep() || this.flies() || this.tickCount % 20 != 0) {
            return;
         }
         double x = this.stage.x(this.getX()), y = this.stage.y(this.getY()), z = this.stage.z(this.getZ());
         boolean out = y < Floor17Room.ground(z) - 1.6 || y > Floor17Room.ground(x, z) + 3.2 && this.onGround() && this.act() == REST || Math.abs(x) > 48.4 || z > 95 || z < -97;
         ServerPlayer hunter = this.nearest();
         boolean goes = this.act() == REST && this.getNavigation().isInProgress() && hunter != null;
         if (!goes || this.was == null || this.was.distanceToSqr(this.position()) > 0.5) {
            this.was = this.position();
            this.still = 0;
         } else {
            this.still += 20;
         }
         if (out || this.still >= 120 || this.isInWall()) {
            this.back(level);
         }
      }

      final void back(ServerLevel level) {
         Fx.motes(level, this.getX(), this.getY() + 1.2, this.getZ(), 26, 0.6, 0.05, FLAKE);
         this.getNavigation().stop();
         this.teleportTo(this.post.x, this.post.y + 0.05, this.post.z);
         this.setYRot(this.postYaw);
         this.setDeltaMovement(Vec3.ZERO);
         Fx.motes(level, this.getX(), this.getY() + 1.2, this.getZ(), 26, 0.6, 0.05, FLAKE);
         this.sound(SoundEvents.PHANTOM_FLAP, 0.8F, 1.2F);
         this.was = null;
         this.still = 0;
         if (this.act() != REST) {
            this.done(20);
         }
      }

      // ------------------------------------------------------------- the crown

      @Override
      protected final void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor17Fight hall = this.hall();
         if (hall != null && hall.errand(this)) {
            return;
         }
         this.duel(level, hunter, distance);
      }

      protected abstract void duel(ServerLevel level, ServerPlayer hunter, double distance);

      @Override
      protected final void attack(ServerLevel level, int act) {
         Floor17Fight hall = this.hall();
         switch (act) {
            case LIFT -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 0.7F, 0.7F);
               }
               if (this.age >= 30) {
                  this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 1.5F);
                  this.done(4);
                  if (hall != null) {
                     hall.lifted(this);
                  }
               }
            }
            case GIVE -> {
               if (this.age >= 20) {
                  this.done(30);
                  if (hall != null) {
                     hall.given(this);
                  }
               }
            }
            case DON -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.BELL_RESONATE, 0.5F, 1.8F);
                  this.crown(true);
               }
               if (this.age >= 18) {
                  this.done(14);
               }
            }
            case OPEN -> {
               this.setDeltaMovement(0, this.getDeltaMovement().y, 0);
               if (this.age >= this.open) {
                  this.done(24);
               }
            }
            default -> this.play(level, act);
         }
      }

      protected abstract void play(ServerLevel level, int act);

      /** How much harder blows land on it now. */
      protected float bare() {
         return 1.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean hunter = source.getEntity() instanceof ServerPlayer;
         if (hunter && this.asleep() && this.hall() != null) {
            this.hall().ambush(this);
         }
         boolean done = super.hurt(source, hunter ? amount * this.bare() : amount);
         if (done && hunter && this.isAlive() && (this.act() == LIFT || this.act() == GIVE)) {
            // any blow makes it drop
            this.done(26);
            this.sound(SoundEvents.CHAIN_BREAK, 1.0F, 1.4F);
         }
         return done;
      }

      @Override
      public void die(DamageSource source) {
         boolean first = !this.dead;
         super.die(source);
         this.setNoGravity(false);
         if (first && this.dead && this.level() instanceof ServerLevel && this.hall() != null) {
            this.hall().fell(this);
         }
      }

      @Override
      protected void tickDeath() {
         this.deathTime++;
         if (this.level() instanceof ServerLevel level) {
            if (this.deathTime % 3 == 0) {
               float k = this.deathTime / (float)this.dying();
               Fx.motes(level, this.getX(), this.getY() + this.getBbHeight() * k * 0.8, this.getZ(), 5, this.getBbWidth() * 0.4, 0.03, FLAKE);
            }
            if (this.deathTime >= this.dying()) {
               this.remove(RemovalReason.KILLED);
            }
         }
      }

      // ------------------------------------------------------------- blows

      /** True if this one may begin: for each hunter only one heir at a time is in the middle of an attack. */
      protected final boolean mine(ServerPlayer hunter) {
         return this.hall() == null || this.hall().turn(this, hunter);
      }

      /** Not its turn: goes round them, always turned to them. */
      protected final void round(ServerPlayer hunter, double far, double speed) {
         double d = flat(this.getX(), this.getZ(), hunter);
         if (d > far + 2.5 || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            this.stalk(hunter, far, 1.15);
            return;
         }
         if (this.tickCount % 60 == 0 && this.random.nextInt(3) == 0) {
            this.side = -this.side;
         }
         if (this.tickCount % 7 == 0) {
            double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + this.side * 0.6;
            this.getNavigation().moveTo(hunter.getX() + Math.cos(a) * far, this.getY(), hunter.getZ() + Math.sin(a) * far, speed);
         }
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }

      /** Just struck, or not its turn, and the hunter too near: goes back, still turned to them. */
      protected final void giveGround(ServerPlayer hunter, double speed) {
         if (this.tickCount % 6 == 0 || this.getNavigation().isDone()) {
            Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(3.5);
            // straight back, or slanting where a wall is
            for (double a : new double[] {0, 0.8, -0.8, 1.5, -1.5}) {
               Vec3 to = this.position().add(away.yRot((float)a));
               if (this.roomy(to)) {
                  this.getNavigation().moveTo(to.x, this.ground(to.x, to.z), to.z, speed);
                  break;
               }
            }
         }
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }

      protected final boolean roomy(Vec3 at) {
         return this.hall() == null || this.hall().roomy(at);
      }

      /** A blow at all before it, as {@link #swing}, that tells whom it landed on. {@code push} is a share of its usual throw. */
      protected final List<ServerPlayer> cut(double reach, float arc, float power, double push) {
         List<ServerPlayer> landed = new ArrayList<>();
         for (ServerPlayer player : this.hunters(reach + 4)) {
            if (flat(this.getX(), this.getZ(), player) <= reach + 0.4 && this.off(player) <= arc / 2 && Math.abs(player.getY() - this.getY()) < 3.5
               && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * push, 0.12 + 0.24 * push);
               landed.add(player);
            }
         }
         return landed;
      }

      /** Hunters over the line between two places, each only once in an attack; a parried blow opens it. {@code push} is a share of its usual throw. Tells whom it landed on. */
      protected final List<ServerPlayer> sweep(Vec3 a, Vec3 b, double wide, float power, double push) {
         List<ServerPlayer> landed = new ArrayList<>();
         double dx = b.x - a.x, dz = b.z - a.z, l = dx * dx + dz * dz;
         for (ServerPlayer player : this.hunters(20.0)) {
            double t = l < 1e-6 ? 0 : Math.clamp(((player.getX() - a.x) * dx + (player.getZ() - a.z) * dz) / l, 0, 1);
            double off = Math.hypot(player.getX() - a.x - dx * t, player.getZ() - a.z - dz * t);
            if (off > wide / 2 + 0.35 || player.getY() > Math.max(a.y, b.y) + 3.4 || player.getY() < Math.min(a.y, b.y) - 2.6 || !this.hit.add(player)) {
               continue;
            }
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
               if (push > 0) {
                  Fight.throwBack(player, a.x, a.z, Fight.blocks(this) * push, 0.36);
               }
               landed.add(player);
            }
         }
         return landed;
      }

      /** Gold dust along a line on the floor: here something will pass. */
      protected final void lane(ServerLevel level, double x, double z, double dx, double dz, double from, double to, double wide, int colour) {
         ParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), 1.3F);
         for (ServerPlayer player : java.util.List.copyOf(level.players())) {
            if (player.distanceToSqr(x, this.getY(), z) > 70 * 70) {
               continue;
            }
            for (double d = from + this.random.nextDouble() * 0.8; d < to; d += 0.8) {
               for (int q = -1; q <= 1; q += 2) {
                  double px = x + dx * d - dz * q * wide / 2, pz = z + dz * d + dx * q * wide / 2;
                  level.sendParticles(player, dust, true, px, this.ground(px, pz) + 0.12, pz, 1, 0, 0, 0, 0);
               }
            }
         }
      }

      protected final double ground(double x, double z) {
         return this.stage == null ? this.getY() : this.stage.middle.getY() + Floor17Room.ground(this.stage.x(x), this.stage.z(z));
      }

      protected final Vec3 look() {
         return this.ahead(1.0).subtract(this.position());
      }

      /** Moves by hand, blocks still in its way. */
      protected final void glide(double dx, double dy, double dz) {
         this.setDeltaMovement(Vec3.ZERO);
         this.move(MoverType.SELF, new Vec3(dx, dy, dz));
         this.hasImpulse = true;
      }

      protected final void hold() {
         this.getNavigation().stop();
         this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
      }
   }

   // ---------------------------------------------------------------- the Page

   /** A child of them. It is not after the hunter, it is after the crown. */
   public static final class Page extends Heir {
      public static final int PLUCK = FIRST, FLIT = FIRST + 1, SNATCH = FIRST + 2;
      private int flit = 60, snatch = 50, zig = 1;
      /** What it has taken, from whom, and when; and whether that was theirs to begin with. */
      private MobEffectInstance prize;
      private ServerPlayer robbed;
      private int taken;
      private boolean theirs;
      private Vec3 way = Vec3.ZERO;

      public Page(EntityType<? extends Page> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "page" + Mth.clamp(this.form(), 1, 4);
      }

      @Override
      protected boolean flies() {
         return this.act() == FLIT && this.isAlive();
      }

      @Override
      protected void duel(ServerLevel level, ServerPlayer hunter, double distance) {
         this.flit--;
         this.snatch--;
         Floor17Fight hall = this.hall();
         if (this.prize != null) {
            this.deliver(hall == null ? null : hall.master(this));
            return;
         }
         boolean bold = hall == null || this.serves || hall.worn(this.pair), even = Math.abs(hunter.getY() - this.getY()) < 2;
         if (this.gap <= 0 && this.snatch <= 0 && !this.crowned() && even && distance > 2.0 && distance < 6.5 && this.hasLineOfSight(hunter) && this.mine(hunter)) {
            this.act(SNATCH);
         } else if (this.gap <= 0 && distance < 2.3 && Math.abs(hunter.getY() - this.getY()) < 2 && this.mine(hunter)) {
            this.act(PLUCK);
         } else if (bold && this.gap <= 0 && this.flit <= 0 && distance > 3.5 && distance < 8.5 && Math.abs(hunter.getY() - this.getY()) < 2.5 && this.hasLineOfSight(hunter) && this.mine(hunter)) {
            this.act(FLIT);
         } else if (this.crowned()) {
            this.chase(hunter, 1.7);
         } else {
            Heir master = hall == null ? null : hall.master(this);
            if (master == null) {
               // nobody left to serve: it stays where it is, and does not run
               this.getNavigation().stop();
               this.face(hunter.getX(), hunter.getZ(), 8.0F);
            } else if (bold && this.gap <= 0 && (this.serves || distance < 9) && this.mine(hunter)) {
               this.chase(hunter, 1.9);
            } else if (this.snatch <= 0 && this.gap <= 0 && distance < 12 && this.mine(hunter)) {
               // it has seen something it would like to bring home
               this.chase(hunter, 4.0);
            } else if (this.serves && distance < 12) {
               this.round(hunter, 7.0, 0.9);
            } else if (this.tickCount % 10 == 0) {
               // behind its heir, out of the way
               Vec3 to = master.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(3.2).add(master.position());
               this.getNavigation().moveTo(to.x, master.getY(), to.z, 0.9);
            } else if (this.getNavigation().isDone()) {
               this.face(hunter.getX(), hunter.getZ(), 10.0F);
            }
         }
      }

      /** At a hunter, but never straight at them. */
      private void chase(ServerPlayer hunter, double near) {
         if (flat(this.getX(), this.getZ(), hunter) < near + 2.0) {
            this.stalk(hunter, near, 0.95);
         } else {
            this.weave(hunter.position(), 1.0);
         }
      }

      /** Runs somewhere in a zigzag, and round the far side of every candle stand on the way. */
      private void weave(Vec3 to, double speed) {
         if (this.tickCount % 12 != 0 && !this.getNavigation().isDone()) {
            return;
         }
         double dx = to.x - this.getX(), dz = to.z - this.getZ(), l = Math.hypot(dx, dz);
         if (l > 3.5 && this.stage != null) {
            this.zig = -this.zig;
            dx /= l;
            dz /= l;
            double step = Math.min(4.5, l * 0.7);
            Vec3 at = new Vec3(this.getX() + dx * step - dz * this.zig * 2.4, 0, this.getZ() + dz * step + dx * this.zig * 2.4);
            for (int z : Floor17.CANDLES) {
               for (int q = -1; q <= 1; q += 2) {
                  Vec3 stand = this.stage.world(q * 9, 0, z);
                  if (Math.hypot(stand.x - at.x, stand.z - at.z) < 3.2) {
                     at = new Vec3(stand.x - dz * this.zig * 1.5, 0, stand.z + dx * this.zig * 1.5);
                  }
               }
            }
            if (this.roomy(at) && this.getNavigation().moveTo(at.x, this.ground(at.x, at.z), at.z, speed)) {
               return;
            }
         }
         this.getNavigation().moveTo(to.x, to.y, to.z, speed);
      }

      // ------------------------------------------------------------- the thief

      /** Takes a strength from a hunter: the longest they have. Who has none loses their quick feet for a moment. */
      private void rob(ServerPlayer hunter) {
         MobEffectInstance best = null;
         for (MobEffectInstance one : hunter.getActiveEffects()) {
            if (one.getEffect().value().isBeneficial() && !one.isInfiniteDuration() && one.showIcon() && one.getDuration() > 60 && (best == null || one.getDuration() > best.getDuration())) {
               best = one;
            }
         }
         this.theirs = best != null;
         if (best != null) {
            this.prize = new MobEffectInstance(best);
            hunter.removeEffect(best.getEffect());
         } else {
            this.prize = new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 200, 0);
            hunter.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
         }
         hunter.displayClientMessage(Component.translatable("floor17.stolen", Component.translatable(this.prize.getEffect().value().getDescriptionId())).withColor(GOLD), true);
         this.robbed = hunter;
         this.taken = this.tickCount;
         this.flag(LOOT, true);
         this.sound(SoundEvents.ALLAY_ITEM_TAKEN, 1.0F, 0.7F);
         Fx.motes((ServerLevel)this.level(), hunter.getX(), hunter.getY() + 1.1, hunter.getZ(), 14, 0.3, 0.06, GOLD);
      }

      /** Any blow, and it lets go: what it took flies home. */
      private void giveBack() {
         if (this.prize == null) {
            return;
         }
         ServerPlayer hunter = this.robbed;
         if (hunter != null && Fight.fair(hunter) && !hunter.hasDisconnected() && hunter.level() == this.level()) {
            int left = this.prize.getDuration() - (this.tickCount - this.taken);
            if (this.theirs && left > 0) {
               hunter.addEffect(new MobEffectInstance(this.prize.getEffect(), left, this.prize.getAmplifier(), this.prize.isAmbient(), this.prize.isVisible(), this.prize.showIcon()));
            } else if (!this.theirs) {
               hunter.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
            hunter.displayClientMessage(Component.translatable("floor17.returned").withColor(GOLD), true);
            Fx.motes((ServerLevel)this.level(), hunter.getX(), hunter.getY() + 1.1, hunter.getZ(), 14, 0.3, 0.06, GOLD);
         }
         this.sound(SoundEvents.ALLAY_ITEM_GIVEN, 1.0F, 1.3F);
         this.empty();
      }

      private void empty() {
         this.prize = null;
         this.robbed = null;
         this.flag(LOOT, false);
      }

      /** Home with it, by a crooked way. */
      private void deliver(Heir master) {
         if (master == null || this.tickCount - this.taken > 400) {
            this.enjoy(this);
         } else if (this.distanceToSqr(master) < 2.8 * 2.8) {
            this.face(master.getX(), master.getZ(), 60.0F);
            this.act(PRESENT);
         } else {
            this.weave(master.position(), 1.15);
         }
      }

      private void enjoy(Heir heir) {
         heir.addEffect(new MobEffectInstance(this.prize.getEffect(), Math.min(200, Math.max(60, this.prize.getDuration())), Math.min(1, this.prize.getAmplifier())));
         heir.favour(200);
         heir.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 0.8F);
         Fx.motes((ServerLevel)this.level(), heir.getX(), heir.getY() + heir.getBbHeight() * 0.7, heir.getZ(), 24, 0.5, 0.06, GOLD);
         this.empty();
      }

      private void snatch(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.snatch = 180;
            this.hit.clear();
            this.turned = false;
            this.sound(SoundEvents.ALLAY_AMBIENT_WITH_ITEM, 0.9F, 0.6F);
         }
         if (this.age <= 16) {
            this.hold();
            if (hunter != null && this.age < 13) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
            }
            this.way = this.look();
            if (this.age % 4 == 1) {
               this.lane(level, this.getX(), this.getZ(), this.way.x, this.way.z, 0, 7, 1.4, GOLD);
            }
         } else if (this.age <= 24) {
            if (this.age == 17) {
               this.sound(SoundEvents.BAT_TAKEOFF, 0.8F, 1.1F);
            }
            // under the arm, past them, and away with it
            Vec3 from = this.position();
            this.glide(this.way.x * 0.88, -0.12, this.way.z * 0.88);
            List<ServerPlayer> landed = this.sweep(from, this.position(), 1.4, 0.5F, 0);
            if (this.turned) {
               this.open(30);
            } else if (!landed.isEmpty() && this.prize == null) {
               this.rob(landed.get(0));
            }
         } else if (this.age >= 32) {
            this.done(40);
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean done = super.hurt(source, amount);
         if (done && !this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
            this.giveBack();
            if (this.isAlive() && this.act() == PRESENT) {
               this.done(26);
            }
         }
         return done;
      }

      @Override
      protected void play(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (act == SNATCH) {
            this.snatch(level, hunter);
            return;
         }
         if (act == PRESENT) {
            this.hold();
            Heir master = this.hall() == null ? null : this.hall().master(this);
            if (master != null) {
               this.face(master.getX(), master.getZ(), 20.0F);
            }
            if (this.age >= 16) {
               if (this.prize != null) {
                  this.enjoy(master != null && this.distanceToSqr(master) < 6 * 6 ? master : this);
               }
               this.done(30);
            }
            return;
         }
         if (act == PLUCK) {
            this.hold();
            if (hunter != null && this.age < 11) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, 0.8F, 0.6F);
            }
            if (this.age == 13) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7F, 1.5F);
               for (ServerPlayer player : this.hunters(6)) {
                  if (flat(this.getX(), this.getZ(), player) <= 2.6 && this.off(player) <= 35 && Math.abs(player.getY() - this.getY()) < 2.5 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.6F))) {
                     Vec3 pull = this.position().subtract(player.position()).multiply(1, 0, 1).normalize().scale(0.55);
                     player.setDeltaMovement(pull.x, 0.18, pull.z);
                     player.hurtMarked = true;
                  }
               }
               if (this.turned) {
                  this.open(24);
                  return;
               }
            }
            if (this.age >= (this.crowned() ? 38 : 24)) {
               this.done(45);
            }
            return;
         }
         // FLIT
         this.setNoGravity(true);
         if (this.age == 1) {
            this.flit = 100;
            this.hit.clear();
            this.turned = false;
            this.sound(SoundEvents.BAT_TAKEOFF, 0.8F, 0.7F);
         }
         if (this.age <= 18) {
            if (hunter != null && this.age < 12) {
               this.face(hunter.getX(), hunter.getZ(), 14.0F);
            }
            this.way = this.look();
            this.glide(0, this.age < 14 ? 0.1 : 0, 0);
            if (this.age % 4 == 1) {
               this.lane(level, this.getX(), this.getZ(), this.way.x, this.way.z, 0, 8, 1.2, GOLD);
            }
         } else if (this.age <= 30) {
            Vec3 from = this.position();
            this.glide(this.way.x * 0.68, -0.11, this.way.z * 0.68);
            this.sweep(from, this.position(), 1.2, 0.7F, 0.8);
            if (this.turned) {
               this.setNoGravity(false);
               this.open(30);
            }
         } else {
            this.setNoGravity(false);
            this.done(40);
         }
      }

      @Override
      protected int dying() {
         return 24;
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         if (!this.level().isClientSide) {
            this.giveBack();
         }
         this.sound(SoundEvents.ALLAY_DEATH, 0.7F, 0.6F);
      }
   }

   // ---------------------------------------------------------------- the Cadet

   /** Heirs I to VI: a white upright line with one bright needle. Answer the bow. */
   public static final class Cadet extends Heir {
      public static final int BOW = FIRST, AGAIN = FIRST + 1, GUARD = FIRST + 2, RIPOSTE = FIRST + 3, DESCEND = FIRST + 4, SALUTE = FIRST + 5, TRIPLE = FIRST + 6;
      private int guard = 80, descend = 60, salute = 30, triple = 50;
      private Vec3 way = Vec3.ZERO;
      private Vec3 from = Vec3.ZERO, perch = Vec3.ZERO, step = Vec3.ZERO;

      public Cadet(EntityType<? extends Cadet> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "cadet" + Mth.clamp(this.form(), 1, 3);
      }

      @Override
      protected int waking() {
         return 26;
      }

      @Override
      protected boolean flies() {
         return this.act() == DESCEND && this.isAlive();
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && !(this.act() == DESCEND && this.age < 13);
      }

      @Override
      protected void duel(ServerLevel level, ServerPlayer hunter, double distance) {
         this.guard--;
         this.descend--;
         this.salute--;
         this.triple--;
         boolean turn = this.gap <= 0 && this.mine(hunter), even = Math.abs(hunter.getY() - this.getY()) < 2;
         if (turn && even && distance < 5.2 && this.hasLineOfSight(hunter)) {
            this.act(this.guard <= 0 && distance < 4 && this.random.nextInt(3) == 0 ? GUARD : this.triple <= 0 && distance < 4.2 ? TRIPLE : BOW);
         } else if (turn && even && this.salute <= 0 && distance < 9 && this.hasLineOfSight(hunter)) {
            this.act(SALUTE);
         } else if (turn && this.form() > 1 && this.descend <= 0 && distance > 5 && distance < 15 && this.random.nextInt(12) == 0 && this.throne(hunter) != null) {
            this.act(DESCEND);
         } else if (turn) {
            this.stalk(hunter, 4.0, 1.0);
         } else if (distance < 3.4 && even) {
            // a blow, and back out of reach
            this.giveGround(hunter, 1.1);
         } else {
            this.round(hunter, 5.8, 0.85);
         }
      }

      /** The back of a throne near by from which the hunter is in reach. */
      private Vec3 throne(ServerPlayer hunter) {
         if (this.stage == null) {
            return null;
         }
         Vec3 best = null;
         double least = 14;
         for (int i = 0; i < 8; i++) {
            int[] h = Floor17Room.HEIRS[i];
            Vec3 at = this.stage.world(h[0] < 0 ? -19 : 19, Floor17Room.ground(h[1]) + 2 + Floor17Room.BACKS[i / 2] + 0.02, h[1]);
            double d = Math.hypot(at.x - this.getX(), at.z - this.getZ());
            if (d < least && (hunter == null || flat(at.x, at.z, hunter) > 4 && flat(at.x, at.z, hunter) < 13)) {
               least = d;
               best = at;
            }
         }
         return best;
      }

      @Override
      protected void play(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case BOW, AGAIN -> {
               int at = act == BOW ? 18 : 14;
               if (this.age == 1) {
                  this.hit.clear();
                  this.turned = false;
                  if (act == BOW) {
                     this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.8F, 0.7F);
                  }
               }
               if (this.age < at - 4 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 9.0F);
               }
               if (this.age == at - 7) {
                  this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.7F);
               }
               if (this.age < at) {
                  this.hold();
               } else if (this.age == at) {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.6F);
                  Vec3 to = this.look();
                  this.sweep(this.position(), this.position().add(to.scale(5.5)), 1.2, act == BOW ? 1.2F : 0.7F, 1.0);
                  this.lunge(0.75, 0.02);
                  if (this.turned) {
                     this.open(40);
                  }
               } else if (this.age >= at + 10) {
                  if (act == BOW && this.form() == 3) {
                     this.act(AGAIN);
                  } else {
                     this.done(45);
                  }
               }
            }
            case GUARD -> {
               this.hold();
               if (this.age == 1) {
                  this.guard = 110 + 52;
                  this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.2F, 1.5F);
               }
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 4.0F);
               }
               if (this.age >= 52) {
                  this.done(20);
               }
            }
            case RIPOSTE -> {
               this.hold();
               if (this.age == 1) {
                  this.turned = false;
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.0F, 1.9F);
                  this.swing(3.5, 90.0F, 1.0F);
                  if (this.turned) {
                     this.open(40);
                     return;
                  }
               }
               if (this.age >= 14) {
                  this.done(40);
               }
            }
            case DESCEND -> this.descend(level, hunter);
            case SALUTE -> this.salute(level, hunter);
            case TRIPLE -> this.triple(level, hunter);
            default -> this.done(10);
         }
      }

      /** Blade to the brow, as one does before a duel; then nine blocks in seven ticks. */
      private void salute(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.salute = 130;
            this.hit.clear();
            this.turned = false;
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.1F, 1.2F);
         }
         if (this.age < 20) {
            this.hold();
            if (hunter != null && this.age < 17) {
               this.face(hunter.getX(), hunter.getZ(), 10.0F);
            }
            this.way = this.look();
            if (this.age > 3 && this.age % 3 == 0) {
               this.lane(level, this.getX(), this.getZ(), this.way.x, this.way.z, 0, 10, 1.3, GOLD);
            }
            if (this.age == 13) {
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.8F);
            }
         } else if (this.age <= 26) {
            if (this.age == 20) {
               this.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 0.8F, 1.6F);
            }
            Vec3 was = this.position();
            this.glide(this.way.x * 1.25, -0.12, this.way.z * 1.25);
            // the needle is ahead of him
            this.sweep(was, this.position().add(this.way.scale(1.4)), 1.3, 1.1F, 1.1);
            if (this.turned) {
               this.open(40);
            }
         } else {
            this.hold();
            if (this.age >= 40) {
               this.done(40);
            }
         }
      }

      /** One, two, and a third that waits until the hunter has dodged too early. Only the third leaves him open when it is parried. */
      private void triple(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.triple = 190;
            this.turned = false;
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.9F, 0.9F);
         }
         boolean steps = this.age >= 14 && this.age <= 16 || this.age >= 25 && this.age <= 27 || this.age >= 48 && this.age <= 50;
         if (hunter != null && !steps) {
            this.face(hunter.getX(), hunter.getZ(), this.age > 27 ? 5.0F : 9.0F);
         }
         if (steps && (hunter == null || flat(this.getX(), this.getZ(), hunter) > 1.8)) {
            Vec3 to = this.look();
            this.glide(to.x * 0.42, -0.1, to.z * 0.42);
         } else {
            this.hold();
         }
         if (this.age == 9 || this.age == 41) {
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, this.age == 9 ? 1.7F : 1.3F);
         }
         if (this.age == 16 || this.age == 27) {
            this.sound(SoundEvents.TRIDENT_THROW.value(), 0.9F, this.age == 16 ? 1.7F : 1.9F);
            this.cut(3.3, 110.0F, 0.55F, 0.35);
            this.turned = false;
         }
         if (this.age == 50) {
            this.sound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 1.2F);
            for (ServerPlayer player : this.cut(3.8, 60.0F, 1.3F, 1.2)) {
               Wounds.add(player, Wounds.Kind.BLEED, this, 1);
            }
            if (this.turned) {
               this.open(40);
               return;
            }
         }
         if (this.age >= 64) {
            this.done(45);
         }
      }

      private void descend(ServerLevel level, ServerPlayer hunter) {
         this.setNoGravity(true);
         if (this.age == 1) {
            this.descend = 160;
            this.hit.clear();
            this.turned = false;
            this.from = this.position();
            this.perch = this.throne(hunter);
            if (this.perch == null) {
               this.perch = this.throne(null);
            }
            if (this.perch == null) {
               this.setNoGravity(false);
               this.done(20);
               return;
            }
            this.sound(SoundEvents.PHANTOM_FLAP, 1.0F, 1.1F);
         }
         if (this.age <= 11) {
            double k = this.age / 11.0;
            Vec3 at = this.from.lerp(this.perch, k);
            this.setDeltaMovement(Vec3.ZERO);
            this.setPos(at.x, at.y + Math.sin(k * Math.PI) * 2.6, at.z);
            this.hasImpulse = true;
         }
         if (this.age <= 24) {
            // where it will come down: over the hunter, or straight into the nave
            Vec3 aim = hunter != null ? hunter.position() : this.perch.add(this.stage.x(this.perch.x) < 0 ? 10 : -10, 0, 1);
            if (this.age < 19) {
               this.face(aim.x, aim.z, 30.0F);
               Vec3 to = aim.subtract(this.perch).multiply(1, 0, 1).normalize();
               double x = this.perch.x + to.x * 13, z = this.perch.z + to.z * 13;
               this.step = new Vec3(to.x * 13 / 15, (this.ground(x, z) - this.perch.y) / 15, to.z * 13 / 15);
            }
            if (this.age > 11 && this.age % 3 == 0) {
               double l = Math.hypot(this.step.x, this.step.z);
               this.lane(level, this.perch.x, this.perch.z, this.step.x / l, this.step.z / l, 1, 13, 2, GOLD);
            }
         } else if (this.age <= 39) {
            if (this.age == 25) {
               this.sound(SoundEvents.PHANTOM_SWOOP, 1.0F, 1.2F);
            }
            Vec3 was = this.position();
            this.glide(this.step.x, this.step.y, this.step.z);
            this.sweep(was, this.position(), 2.0, 1.4F, 1.2);
            if (this.turned) {
               this.setNoGravity(false);
               this.open(40);
            }
         } else {
            this.setNoGravity(false);
            if (this.age >= 50) {
               this.done(30);
            }
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         if (this.act() == GUARD && this.age >= 12 && source.getEntity() instanceof ServerPlayer player && this.off(player) <= 55) {
            this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.4F, 1.9F);
            Fx.shards((ServerLevel)this.level(), this.getX() + this.look().x, this.getY() + 1.8, this.getZ() + this.look().z, 8, 0.2, 0.3, GOLD);
            this.act(RIPOSTE);
            return false;
         }
         return super.hurt(source, amount);
      }

      @Override
      protected int dying() {
         return 40;
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 0.6F);
      }
   }

   // ---------------------------------------------------------------- the Pretender

   /** Heirs VII and VIII: a pale bell with a fan on top. Watch the hem. */
   public static final class Pretender extends Heir {
      public static final int FAN = FIRST, WALTZ = FIRST + 1, CURTSEY = FIRST + 2, ASK = FIRST + 3, SPIN = FIRST + 4;
      private static final double LONG = 14;
      private int fan = 40, waltz = 20, curtsey = 60, ask = 30, beat = 1;
      /** When it let go of its partner, 0 while it has them. */
      private int free;
      private final double[] reach = new double[5];
      private Vec3 from = Vec3.ZERO, way = Vec3.ZERO;
      private double across;
      private int curve = 1;

      public Pretender(EntityType<? extends Pretender> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "pretender";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.act() != CURTSEY) {
            // stopped in the middle of it: nothing lands
            this.clearFloor();
         }
         if (this.getNavigation().isInProgress() && this.tickCount % 9 == 0) {
            this.sound(SoundEvents.SAND_STEP, 0.7F, 0.5F);
         }
      }

      @Override
      protected void duel(ServerLevel level, ServerPlayer hunter, double distance) {
         this.fan--;
         this.waltz--;
         this.curtsey--;
         this.ask--;
         boolean turn = this.gap <= 0 && this.mine(hunter), even = Math.abs(hunter.getY() - this.getY()) < 2.5;
         if (turn && even && this.curtsey <= 0 && distance < 3.8) {
            this.act(CURTSEY);
         } else if (turn && even && this.ask <= 0 && distance < 3.9 && Holds.can(hunter) && this.hasLineOfSight(hunter)) {
            this.act(ASK);
         } else if (turn && even && this.waltz <= 0 && distance > 3 && distance < 8.5 && this.hasLineOfSight(hunter)) {
            this.act(WALTZ);
         } else if (turn && even && this.fan <= 0 && distance > 4.5 && distance < 13 && this.hasLineOfSight(hunter)) {
            this.act(FAN);
         } else if (Math.abs(hunter.getY() - this.getY()) > 2.5) {
            this.stalk(hunter, 3.0, 1.0);
         } else {
            this.dance(hunter, distance, turn ? 3.0 : 5.5);
         }
      }

      /** Three beats to one side, three to the other, each a little nearer: never straight. */
      private void dance(ServerPlayer hunter, double distance, double far) {
         if (this.tickCount % 36 == 0) {
            this.beat = -this.beat;
            this.sound(SoundEvents.PHANTOM_FLAP, 0.6F, 0.6F);
         }
         if (this.tickCount % 9 == 0 || this.getNavigation().isDone()) {
            double r = distance > far ? Math.max(far, distance - 3.0) : Math.min(far, distance + 2.0), from = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
            double turn = Math.min(0.9, 3.4 / Math.max(2.0, r));
            Vec3 to = hunter.position();
            for (int q = 1; q >= -1; q -= 2) {
               double a = from + q * this.beat * turn;
               to = new Vec3(hunter.getX() + Math.cos(a) * r, this.getY(), hunter.getZ() + Math.sin(a) * r);
               if (this.roomy(to)) {
                  // a wall on this side: then the other way round
                  this.beat *= q;
                  break;
               }
            }
            this.getNavigation().moveTo(to.x, this.ground(to.x, to.z), to.z, 1.15);
         }
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
      }

      private Vec3 ray(int i) {
         double a = Math.toRadians(this.getYRot() + (i - 2) * 13);
         return new Vec3(-Math.sin(a), 0, Math.cos(a));
      }

      @Override
      protected void play(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case FAN -> {
               this.hold();
               if (this.age == 1) {
                  this.fan = 90 + 40;
                  this.hit.clear();
                  this.turned = false;
                  this.sound(SoundEvents.CROSSBOW_LOADING_END.value(), 1.2F, 0.6F);
               }
               if (this.age < 14 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 8.0F);
               }
               if (this.age >= 14 && this.age < 20 && this.age % 3 == 2 || this.age == 6 || this.age == 10) {
                  for (int i = 0; i < 5; i++) {
                     Vec3 r = this.ray(i);
                     this.lane(level, this.getX(), this.getZ(), r.x, r.z, 1.4, LONG, 0.9, GOLD);
                  }
               }
               if (this.age == 20) {
                  this.sound(SoundEvents.CROSSBOW_SHOOT, 1.4F, 0.7F);
                  for (int i = 0; i < 5; i++) {
                     Vec3 r = this.ray(i), eye = this.position().add(0, 1.3, 0);
                     // it stops in whatever stands there: behind a plinth one is safe
                     Vec3 end = level.clip(new ClipContext(eye, eye.add(r.scale(LONG)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getLocation();
                     this.reach[i] = Math.max(1, end.distanceTo(eye));
                     if (this.stage != null) {
                        FloorProp quill = this.stage.prop("quill", this.stage.x(this.getX()), this.stage.y(this.getY()) + 1.3, this.stage.z(this.getZ()), this.getYRot() + (i - 2) * 13, (int)(this.reach[i] * 8));
                        quill.passing(50);
                     }
                  }
               }
               if (this.age >= 20 && this.age < 30) {
                  double a = (this.age - 20) * 1.5, b = a + 1.7;
                  for (int i = 0; i < 5; i++) {
                     if (a < this.reach[i]) {
                        Vec3 r = this.ray(i);
                        this.sweep(this.position().add(r.scale(a)), this.position().add(r.scale(Math.min(b, this.reach[i]))), 1.0, 0.8F, 0.6);
                     }
                  }
               }
               if (this.age >= 40) {
                  boolean turned = this.turned;
                  this.turned = false;
                  this.done(turned ? 50 : 30);
               }
            }
            case WALTZ -> this.waltz(level, hunter);
            case ASK -> this.ask(hunter);
            case SPIN -> this.spin(level);
            default -> {
               this.hold();
               if (this.age == 1) {
                  this.curtsey = 150 + 68;
                  this.sound(SoundEvents.PHANTOM_FLAP, 1.4F, 0.4F);
                  this.mark(this.getX(), this.getY(), this.getZ(), 4.4, 27, 1.5F, ORANGE, () -> this.sound(SoundEvents.HEAVY_CORE_PLACE, 1.6F, 0.6F));
               }
               if (this.age >= 78) {
                  this.done(24);
               }
            }
         }
      }

      @Override
      protected boolean kicks() {
         // whom it holds swings round behind it
         return super.kicks() && this.act() != SPIN;
      }

      /** A hand held out to the hunter. Parry it, or step away: whoever is taken by it dances. */
      private void ask(ServerPlayer hunter) {
         this.hold();
         if (this.age == 1) {
            this.ask = 240;
            this.turned = false;
            this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.2F, 0.5F);
         }
         if (this.age < 18 && hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), 8.0F);
         }
         if (this.age == 14) {
            this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F, 0.9F);
         }
         if (this.age == 22) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
            ServerPlayer partner = null;
            for (ServerPlayer player : this.hunters(8)) {
               if (flat(this.getX(), this.getZ(), player) <= 4.0 && this.off(player) <= 35 && Math.abs(player.getY() - this.getY()) < 3 && (partner == null || player == hunter)) {
                  partner = player;
               }
            }
            if (partner != null && Fight.hurt(partner, this.damageSources().mobAttack(this), this.power(0.6F))) {
               if (Holds.seize(this, partner, 40, 2.4, 0.35, this::letGo)) {
                  this.free = 0;
                  this.hit.clear();
                  this.hit.add(partner);
                  this.act(SPIN);
                  return;
               }
               Fight.throwBack(partner, this.getX(), this.getZ(), Fight.blocks(this) * 0.6, 0.3);
            }
            if (this.turned) {
               this.open(40);
               return;
            }
         }
         if (this.age >= 36) {
            this.done(40);
         }
      }

      /** Round and round, faster and faster, and then it opens its hand: at another hunter, if there is one. */
      private void letGo(ServerPlayer partner) {
         if (this.act() != SPIN) {
            return;
         }
         ServerPlayer other = null;
         for (ServerPlayer player : this.hunters(15)) {
            if (player != partner && this.hasLineOfSight(player) && (other == null || player.distanceToSqr(this) < other.distanceToSqr(this))) {
               other = player;
            }
         }
         if (other != null) {
            this.face(other.getX(), other.getZ(), 360.0F);
         }
         this.free = Math.max(1, this.age);
         this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4F, 0.6F);
         Holds.toss(this, partner, 10, this.power(0.9F));
      }

      private void spin(ServerLevel level) {
         this.hold();
         if (this.free > 0) {
            if (this.age >= this.free + 14) {
               this.done(50);
            }
            return;
         }
         if (Holds.of(this) == null || this.age > 60) {
            // a friend has struck it, or its partner slipped away
            Holds.drop(this);
            this.sound(SoundEvents.PHANTOM_FLAP, 1.0F, 0.9F);
            this.open(24);
            return;
         }
         float yaw = this.getYRot() + Math.min(24.0F, 5.0F + this.age);
         this.setYRot(yaw);
         this.yBodyRot = yaw;
         this.setYHeadRot(yaw);
         if (this.age % 7 == 1) {
            this.sound(SoundEvents.PHANTOM_FLAP, 1.0F, 0.7F + this.age * 0.012F);
         }
         if (this.age % 3 == 0) {
            circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 3.2, ORANGE, 18);
         }
         if (this.age > 12) {
            // whoever stands too near is swept off their feet by the two of them
            for (ServerPlayer player : this.hunters(6)) {
               if (flat(this.getX(), this.getZ(), player) <= 3.2 && Math.abs(player.getY() - this.getY()) < 2.5 && this.hit.add(player) && Fight.hurt(player, Fight.area(this), this.power(0.5F))) {
                  Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * 0.7, 0.35);
               }
            }
         }
      }

      private Vec3 path(double k) {
         double a = Math.PI * k, r = this.across / 2;
         double f = r - r * Math.cos(a), s = Math.sin(a) * r * this.curve;
         return this.from.add(this.way.x * f - this.way.z * s, 0, this.way.z * f + this.way.x * s);
      }

      private void waltz(ServerLevel level, ServerPlayer hunter) {
         if (this.age == 1) {
            this.waltz = 80 + 45;
            this.hit.clear();
            this.turned = false;
            this.curve = this.random.nextBoolean() ? 1 : -1;
            this.sound(SoundEvents.PHANTOM_FLAP, 1.0F, 0.7F);
         }
         if (this.age <= 24) {
            this.hold();
            if (this.age < 16) {
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               this.from = this.position();
               this.way = this.look();
               this.across = hunter == null ? 8 : Mth.clamp(flat(this.getX(), this.getZ(), hunter) + 1.5, 6, 9);
            }
            if (this.age > 8 && this.age % 3 == 0) {
               for (int i = 0; i < 8; i++) {
                  Vec3 a = this.path(i / 8.0), b = this.path((i + 1) / 8.0);
                  double l = Math.hypot(b.x - a.x, b.z - a.z);
                  this.lane(level, a.x, a.z, (b.x - a.x) / l, (b.z - a.z) / l, 0, l, 3, GOLD);
               }
            }
         } else if (this.age <= 40) {
            Vec3 a = this.path((this.age - 25) / 16.0), b = this.path((this.age - 24) / 16.0), was = this.position();
            this.glide(b.x - a.x, this.onGround() ? -0.1 : -0.4, b.z - a.z);
            this.sweep(was, this.position(), 3.0, 1.5F, 1.2);
            if (this.turned) {
               this.open(40);
            }
         } else if (this.age >= 52) {
            this.done(30);
         }
      }

      @Override
      protected float bare() {
         return this.act() == CURTSEY && this.age > 28 && this.age < 72 ? 1.5F : 1.0F;
      }

      @Override
      public boolean isPushable() {
         return false;
      }

      @Override
      public void knockback(double strength, double x, double z) {
         super.knockback(strength * 0.3, x, z);
      }

      @Override
      protected int dying() {
         return 60;
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.clearFloor();
         Holds.drop(this);
         this.sound(SoundEvents.PHANTOM_FLAP, 1.4F, 0.4F);
      }
   }

   // ---------------------------------------------------------------- the Ninth

   /** He was given no crown. He wants the one that hangs above him. */
   public static final class Ninth extends Heir {
      public static final int HAND = FIRST, GILDING = FIRST + 1, AUDIENCE = FIRST + 2, REACH = FIRST + 3, THROW = FIRST + 4, ORDER = FIRST + 5;
      private static final EntityDataAccessor<Float> RING_X = SynchedEntityData.defineId(Ninth.class, EntityDataSerializers.FLOAT), RING_Z = SynchedEntityData.defineId(Ninth.class, EntityDataSerializers.FLOAT),
         MIDDLE = SynchedEntityData.defineId(Ninth.class, EntityDataSerializers.FLOAT), FLOOR = SynchedEntityData.defineId(Ninth.class, EntityDataSerializers.FLOAT);
      private int gild = 60, ring = 90, reached, going, wreath = 40, order = 160;
      /** The crown he made of his own scales, in the air: its thing, where it began, its way ahead, how far, and how much higher or lower the other end is. */
      private FloorProp flying;
      private Vec3 from = Vec3.ZERO, way = Vec3.ZERO, air = Vec3.ZERO;
      private double far, rise;
      /** For the art: where he has been, newest first. */
      public final List<Vec3> trail = new ArrayList<>();

      public Ninth(EntityType<? extends Ninth> type, Level level) {
         super(type, level);
      }

      @Override
      protected void defineSynchedData(SynchedEntityData.Builder builder) {
         super.defineSynchedData(builder);
         builder.define(RING_X, 0.0F).define(RING_Z, 0.0F).define(MIDDLE, 0.0F).define(FLOOR, 0.0F);
      }

      @Override
      void is(int pair, int seat) {
         super.is(pair, seat);
         this.entityData.set(MIDDLE, this.stage.middle.getX() + 0.5F);
         this.entityData.set(FLOOR, (float)this.stage.middle.getY());
      }

      /** World places for the art: the floor's middle, and the ring round a hunter. */
      public double middle() {
         return this.entityData.get(MIDDLE);
      }

      public double floorY() {
         return this.entityData.get(FLOOR);
      }

      public double ringX() {
         return this.entityData.get(RING_X);
      }

      public double ringZ() {
         return this.entityData.get(RING_Z);
      }

      @Override
      protected int kind() {
         return 1;
      }

      @Override
      public String shape() {
         return "ninth";
      }

      @Override
      public AABB getBoundingBoxForCulling() {
         return this.getBoundingBox().inflate(26);
      }

      /** The slide round the plinth, the rising, the bow. */
      @Override
      protected int waking() {
         return 110;
      }

      @Override
      protected boolean canReel() {
         return super.canReel() && this.act() != REACH && !(this.act() == AUDIENCE && this.age < 44);
      }

      @Override
      public void tick() {
         super.tick();
         if (this.level().isClientSide && (this.trail.isEmpty() || this.trail.get(0).distanceToSqr(this.position()) > 0.09)) {
            this.trail.add(0, this.position());
            while (this.trail.size() > 90) {
               this.trail.remove(this.trail.size() - 1);
            }
         }
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.flying != null && this.act() != THROW) {
            // broken off: it falls where it is
            this.falls(this.air);
         }
         if (this.act() == WAKE && this.stage != null) {
            // first his back to the hunter, then he turns
            ServerPlayer hunter = this.nearest();
            if (this.age > 30 && this.age <= 46) {
               this.face(this.getX(), this.getZ() - 10, 12.0F);
            } else if (this.age > 46) {
               this.face(hunter == null ? this.stage.world(0, 0, 0).x : hunter.getX(), hunter == null ? this.getZ() + 20 : hunter.getZ(), 7.0F);
            }
         }
         if (this.getNavigation().isInProgress() && this.tickCount % 5 == 0) {
            this.sound(SoundEvents.CHAIN_STEP, 0.6F, 1.6F);
         }
      }

      @Override
      protected void duel(ServerLevel level, ServerPlayer hunter, double distance) {
         this.gild--;
         this.ring--;
         this.wreath--;
         this.order--;
         if (this.going == 0 && this.reached < 2 && this.getHealth() < this.getMaxHealth() * (this.reached == 0 ? 0.667F : 0.334F)) {
            this.going = 220;
            this.reached++;
            this.getNavigation().stop();
         }
         if (this.going > 0) {
            // up the flight, whoever strikes him
            Vec3 to = this.stage.world(0, Floor17Room.TOP, Floor17Room.PLINTH_Z);
            this.going--;
            if (Math.hypot(this.getX() - to.x, this.getZ() - to.z) < 1.3 && this.getY() > to.y - 0.6) {
               this.going = 0;
               this.act(REACH);
            } else if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
               Vec3 foot = this.stage.world(0, 8, -62.5);
               boolean far = this.getY() < to.y - 0.4 && Math.abs(this.getX() - to.x) > 2.0;
               this.getNavigation().moveTo(far ? foot.x : to.x, far ? foot.y : to.y, far ? foot.z : to.z, 1.7);
            }
            return;
         }
         boolean turn = this.gap <= 0, even = Math.abs(hunter.getY() - this.getY()) < 2.5;
         if (turn && this.order <= 0 && this.hall() != null && this.hall().obeyed()) {
            this.act(ORDER);
            return;
         }
         if (turn && this.wreath <= 0) {
            // at whoever keeps away from him
            ServerPlayer back = null;
            for (ServerPlayer player : this.hunters(20)) {
               double d = flat(this.getX(), this.getZ(), player);
               if (d > 5.5 && d < 16 && Math.abs(player.getY() - this.getY()) < 8 && this.hasLineOfSight(player) && (back == null || d > flat(this.getX(), this.getZ(), back))) {
                  back = player;
               }
            }
            if (back != null) {
               this.prey(back);
               this.act(THROW);
               return;
            }
         }
         if (turn && even && this.ring <= 0 && distance > 3 && distance < 11) {
            this.act(AUDIENCE);
         } else if (turn && even && this.gild <= 0 && distance > 2.5 && distance < 9 && this.hasLineOfSight(hunter)) {
            this.act(GILDING);
         } else if (turn && even && distance < 4.4) {
            this.act(HAND);
         } else {
            this.stalk(hunter, 3.4, 1.0);
         }
      }

      private int rest(int ticks) {
         return (int)(ticks * (1 - 0.1 * this.reached));
      }

      @Override
      protected void play(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case HAND -> {
               this.hold();
               if (hunter != null && this.age < 13) {
                  this.face(hunter.getX(), hunter.getZ(), 7.0F);
               }
               if (this.age == 1) {
                  this.turned = false;
                  this.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.0F, 0.6F);
               }
               if (this.age == 18) {
                  this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.6F);
                  this.swing(4.6, 90.0F, 1.3F);
                  if (this.turned) {
                     this.open(30);
                     return;
                  }
               }
               if (this.age >= 34) {
                  this.done(this.rest(35));
               }
            }
            case GILDING -> {
               this.hold();
               if (hunter != null && this.age < 40) {
                  this.face(hunter.getX(), hunter.getZ(), 3.0F);
               }
               if (this.age == 1) {
                  this.gild = this.rest(130) + 46;
                  this.sound(SoundEvents.BREEZE_INHALE, 1.6F, 0.6F);
               }
               Vec3 look = this.look();
               if (this.age <= 26 && this.age % 3 == 0) {
                  for (int q = -1; q <= 1; q += 2) {
                     double a = Math.toRadians(this.getYRot() + q * 25);
                     this.lane(level, this.getX(), this.getZ(), -Math.sin(a), Math.cos(a), 1, 10, 0.1, ORANGE);
                  }
                  // leaf runs towards his face
                  Vec3 face = this.position().add(look.scale(0.6)).add(0, 4.7, 0);
                  for (int i = 0; i < 5; i++) {
                     Vec3 p = face.add(look.scale(2 + this.random.nextDouble() * 6)).add(this.random.nextGaussian(), this.random.nextGaussian() - 1.5, this.random.nextGaussian()), v = face.subtract(p).scale(0.08);
                     level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(FLAKE).toVector3f(), 0.8F), p.x, p.y, p.z, 0, v.x, v.y, v.z, 1);
                  }
               }
               if (this.age == 27) {
                  this.sound(SoundEvents.BREEZE_SHOOT, 1.4F, 0.6F);
               }
               if (this.age >= 27 && this.age <= 40) {
                  double far = Math.min(10, (this.age - 26) * 1.6);
                  for (int i = 0; i < 14; i++) {
                     double a = Math.toRadians(this.getYRot() + (this.random.nextDouble() - 0.5) * 48), d = this.random.nextDouble() * far;
                     Fx.motes(level, this.getX() - Math.sin(a) * d, this.getY() + 3.6 - d * 0.26, this.getZ() + Math.cos(a) * d, 1, 0.25, 0.05, i % 3 == 0 ? 0xFFF0B0 : GOLD);
                  }
               }
               if (this.age == 30) {
                  for (ServerPlayer player : this.hunters(14)) {
                     if (flat(this.getX(), this.getZ(), player) <= 10.3 && this.off(player) <= 25 && Math.abs(player.getY() - this.getY()) < 4 && this.burnt(player, 1.1F)) {
                        Fight.throwBack(player, this.getX(), this.getZ(), 3, 0.25);
                        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                        this.hall().gild(player);
                     }
                  }
               }
               if (this.age >= 46) {
                  this.done(this.rest(40));
               }
            }
            case AUDIENCE -> this.audience(level, hunter);
            case THROW -> this.wreath(level, hunter);
            case ORDER -> this.order(level);
            default -> {
               // REACH
               this.hold();
               Floor17Fight hall = this.hall();
               if (this.age < 40) {
                  this.face(this.getX(), this.getZ() - 10, 9.0F);
               }
               if (this.age == 1 && hall != null) {
                  hall.tease(true);
               }
               if (this.age == 62 && hall != null) {
                  hall.tease(false);
               }
               if (this.age >= 90) {
                  this.done(20);
               }
            }
         }
      }

      // ------------------------------------------------------------- his own crown

      private Vec3 at(double ticks) {
         double[] f = flight(ticks, this.far);
         return this.from.add(this.way.x * f[0] + this.way.z * f[1], this.rise * f[0] / this.far, this.way.z * f[0] - this.way.x * f[1]);
      }

      /** The longest loop towards this hunter that no wall is in. */
      private void aim(ServerLevel level, ServerPlayer hunter) {
         this.from = this.position();
         this.way = this.look();
         double d = hunter == null ? 10 : flat(this.getX(), this.getZ(), hunter), up = hunter == null ? 0 : hunter.getY() - this.getY();
         this.far = Mth.clamp(d + 1.5, 6, 17);
         this.rise = Mth.clamp(up, -8, 8);
         for (; this.far > 3; this.far -= 1) {
            boolean clear = true;
            for (int i = 0; i < 12 && clear; i++) {
               Vec3 a = this.at(i * FLIGHT / 12.0).add(0, 1.4, 0), b = this.at((i + 1) * FLIGHT / 12.0).add(0, 1.4, 0);
               clear = level.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
            }
            if (clear) {
               break;
            }
         }
      }

      /** Struck out of the air, or let go of. */
      private void falls(Vec3 at) {
         this.flying.discard();
         this.flying = null;
         if (this.stage != null) {
            double high = Math.max(0, at.y - this.ground(at.x, at.z)) + 1.4;
            this.stage.prop("wreath", this.stage.x(at.x), this.stage.y(at.y) + 1.4 - high, this.stage.z(at.z), this.getYRot(), FALLEN | Math.min(255, (int)(high * 8))).passing(44);
         }
         this.level().playSound(null, at.x, at.y + 1, at.z, SoundEvents.CHAIN_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 1.4F, 0.9F);
      }

      /** He was given none, so he has made one, of his own scales. It goes out on one side and comes home on the other. */
      private void wreath(ServerLevel level, ServerPlayer hunter) {
         this.hold();
         int out = 24;
         if (this.age == 1) {
            this.wreath = this.rest(170) + 70;
            this.hit.clear();
            this.turned = false;
            this.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.4F, 0.8F);
         }
         if (this.age <= 10 && this.age % 2 == 0) {
            Fx.motes(level, this.getX(), this.getY() + 1.6, this.getZ(), 5, 0.6, 0.04, FLAKE);
         }
         if (this.age < out) {
            if (hunter != null && this.age < 20) {
               this.face(hunter.getX(), hunter.getZ(), 7.0F);
            }
            if (this.age < 21 && this.age % 3 == 0 || this.age == 20) {
               this.aim(level, hunter);
            }
            if (this.age >= 6 && this.age % 3 == 0) {
               for (int i = 0; i < 12; i++) {
                  Vec3 a = this.at(i * FLIGHT / 12.0), b = this.at((i + 1) * FLIGHT / 12.0);
                  double l = Math.hypot(b.x - a.x, b.z - a.z);
                  if (l > 0.05) {
                     this.lane(level, a.x, a.z, (b.x - a.x) / l, (b.z - a.z) / l, 0, l, 0.5, GOLD);
                  }
               }
            }
            if (this.age == 16) {
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 0.7F);
            }
            return;
         }
         int t = this.age - out;
         if (t == 0) {
            this.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.7F);
            if (this.stage != null) {
               int state = Mth.clamp((int)Math.round(this.far * 4), 1, 127) | Mth.clamp((int)Math.round(this.rise * 4) + 64, 0, 127) << 8;
               this.flying = this.stage.prop("wreath", this.stage.x(this.from.x), this.stage.y(this.from.y) + 1.4, this.stage.z(this.from.z), this.getYRot(), state);
               this.flying.passing(FLIGHT + 6);
               this.air = this.from;
            }
         } else if (t <= FLIGHT) {
            if (t == FLIGHT / 2 + 1) {
               // and once more on its way home
               this.hit.clear();
            }
            Vec3 a = this.at(t - 1), b = this.at(t);
            this.air = b;
            if (t % 3 == 0) {
               this.level().playSound(null, b.x, b.y + 1.4, b.z, SoundEvents.PLAYER_ATTACK_SWEEP, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 1.6F);
            }
            for (ServerPlayer player : this.sweep(a, b, 1.7, 0.9F, 0.7)) {
               Wounds.add(player, Wounds.Kind.DENT, this, 1);
            }
            if (this.turned) {
               if (this.flying != null) {
                  this.falls(b);
               }
               this.open(34);
               return;
            }
            if (t == FLIGHT) {
               this.sound(SoundEvents.CHAIN_PLACE, 1.4F, 1.2F);
               if (this.flying != null) {
                  this.flying.discard();
                  this.flying = null;
               }
            }
         } else if (t >= FLIGHT + 12) {
            this.done(this.rest(35));
         }
      }

      /** Both hands, to both sides. Two who hid behind the plinth come out, and each has a hunter of its own. */
      private void order(ServerLevel level) {
         this.hold();
         Floor17Fight hall = this.hall();
         if (this.age == 1) {
            this.order = this.rest(300);
            this.sound(SoundEvents.ARMOR_EQUIP_CHAIN.value(), 1.2F, 0.5F);
         }
         if (this.age == 12) {
            this.sound(SoundEvents.BELL_RESONATE, 0.8F, 1.4F);
            if (hall != null) {
               hall.attend();
            }
         }
         if (this.age >= 12 && this.age < 30 && this.age % 4 == 0) {
            for (ServerPlayer player : this.hunters(28)) {
               circle(level, player.getX(), player.getY() + 0.15, player.getZ(), 1.1, GOLD, 12);
            }
         }
         if (this.age == 30 && hall != null) {
            hall.split();
         }
         if (this.age >= 40) {
            this.done(this.rest(20));
         }
      }

      private void audience(ServerLevel level, ServerPlayer hunter) {
         this.hold();
         if (this.age == 1) {
            this.ring = this.rest(180) + 92;
            Vec3 at = hunter == null ? this.ahead(6.5) : hunter.position();
            this.entityData.set(RING_X, (float)at.x);
            this.entityData.set(RING_Z, (float)at.z);
            this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.6F);
         }
         double x = this.ringX(), z = this.ringZ();
         this.face(x, z, 12.0F);
         if (this.age <= 34 && this.age % 3 == 0) {
            this.sound(SoundEvents.CHAIN_STEP, 1.2F, 1.4F);
            circle(level, x, this.ground(x, z) + 0.15, z, 4.2 * (1 - (this.age % 12) / 14.0), ORANGE, 26);
         }
         if (this.age > 10 && this.age < 34) {
            // it is knee-high: one steps out by the gap, or jumps
            for (ServerPlayer player : this.hunters(20)) {
               double dx = player.getX() - x, dz = player.getZ() - z, d = Math.hypot(dx, dz);
               if (Math.abs(d - 5) < 0.6 && player.onGround() && Math.abs(Math.toDegrees(Math.atan2(dx, dz))) > 30) {
                  double k = d < 5 ? -0.32 : 0.32;
                  player.setDeltaMovement(dx / d * k, 0, dz / d * k);
                  player.hurtMarked = true;
               }
            }
         }
         if (this.age == 34) {
            this.sound(SoundEvents.CHAIN_BREAK, 1.6F, 0.6F);
         }
         if (this.age == 40) {
            Fx.ring(level, x, this.ground(x, z) + 0.4, z, ORANGE);
            this.sound(SoundEvents.ANVIL_LAND, 0.7F, 0.7F);
            // the ring keeps its size: the train is no longer than it is. Beyond it only the splash
            Fight.burst(this, x, this.ground(x, z), z, 4.9, this.power(1.5F), 3);
         }
         if (this.age >= 92) {
            // then it was knotted, and held him fast
            this.done(this.rest(30));
         }
      }

      @Override
      protected float bare() {
         return this.act() == REACH ? 1.5F : 1.0F;
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         // a garland is only carving until the last eight are gone
         return !(this.asleep() && source.getEntity() != null) && super.hurt(source, amount);
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         if (this.flying != null && !this.level().isClientSide) {
            this.falls(this.air);
         }
      }

      @Override
      public boolean isPushable() {
         return false;
      }

      @Override
      public void knockback(double strength, double x, double z) {
      }

      @Override
      protected int dying() {
         return 100;
      }

      @Override
      protected void tickDeath() {
         super.tickDeath();
         if (this.stage != null && !this.level().isClientSide && this.deathTime < 40) {
            Vec3 to = this.stage.world(0, 0, Floor17Room.PLINTH_Z);
            this.face(to.x, to.z, 7.0F);
            if (this.deathTime % 8 == 0) {
               this.sound(SoundEvents.CHAIN_STEP, 1.0F, 1.6F - this.deathTime * 0.02F);
            }
         }
      }
   }
}
