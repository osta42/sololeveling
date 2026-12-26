package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The four common kinds of the Stilled Storm: Stillhand, Spindrift, Leadsman, Bulkhead. */
public final class GateS2Crew {
   private GateS2Crew() {
   }

   // ---------------------------------------------------------------- Stillhand

   /** A sailor in stiff oilskin. One presses, the rest stand like posts; two of them walk a rope over a hunter. */
   public static final class Stillhand extends GateS2Mob {
      public static final int GAFF = FIRST, LONG = FIRST + 1, LINE = FIRST + 2, HAUL = FIRST + 3, SALUTE = FIRST + 4;
      private int longs, lines = 60, last;
      private Stillhand mate;
      private boolean leads;
      private Vec3 rope, way;
      private double length;
      private FloorProp drawn;
      private final Set<UUID> struck = new HashSet<>();
      private Vec3 post;

      public Stillhand(EntityType<? extends Stillhand> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "stillhand";
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.longs--;
         this.lines--;
         if (this.hurtTime > 0) {
            this.last = this.tickCount;
         }
         if (this.act() != LINE && this.mate != null) {
            this.fall();
         }
      }

      @Override
      protected void move(ServerLevel level, ServerPlayer hunter, double distance) {
         GateS2Fight storm = this.storm();
         if (storm != null && storm.netted > 0 && this.gate().hunters().size() > 1) {
            // the net has somebody: they stand round it with their backs to it
            this.getNavigation().stop();
            this.face(this.getX() * 2 - hunter.getX(), this.getZ() * 2 - hunter.getZ(), 12.0F);
            return;
         }
         if (this.gap <= 0 && this.lines <= 0 && distance < 13 && this.line(hunter)) {
            return;
         }
         if (storm != null && !storm.presses(this)) {
            this.circle(hunter, distance);
            return;
         }
         if (this.gap <= 0 && this.longs <= 0 && distance > 4.5 && distance < 9 && this.hasLineOfSight(hunter)) {
            if (this.begin(LONG, hunter, 16)) {
               this.longs = 90;
            }
            return;
         }
         this.stalk(hunter, 2.4, 1.05);
         if (this.gap <= 0 && distance < 3.2) {
            this.begin(GAFF, hunter, 14);
         }
      }

      /** Five blocks off, each on a side of its own: a few steps, then like a post again. */
      private void circle(ServerPlayer hunter, double distance) {
         if (this.post == null || this.tickCount % 50 == this.getId() % 50 || distance > 9) {
            double a = this.getId() * 2.39996 + this.tickCount / 50 * 0.6;
            this.post = hunter.position().add(Math.cos(a) * 5.0, 0, Math.sin(a) * 5.0);
         }
         if (this.position().subtract(this.post).horizontalDistance() > 1.4 && this.tickCount % 50 < 34) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               this.getNavigation().moveTo(this.post.x, hunter.getY(), this.post.z, 1.0);
            }
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 14.0F);
         }
      }

      private boolean line(ServerPlayer hunter) {
         if (this.stage == null || this.tickCount - this.last < 20) {
            return false;
         }
         for (Stillhand other : this.level().getEntitiesOfClass(Stillhand.class, this.getBoundingBox().inflate(14.0))) {
            double far = other.distanceTo(this);
            if (other == this || other.stage != this.stage || !other.isAlive() || other.act() != REST || other.lines > 0 || other.tickCount - other.last < 20 || far < 6 || far > 14
               || Math.abs(other.getY() - this.getY()) > 1.2) {
               continue;
            }
            Vec3 mid = this.position().add(other.position()).scale(0.5), across = other.position().subtract(this.position()).multiply(1, 0, 1).normalize(), to = new Vec3(-across.z, 0, across.x);
            Vec3 at = hunter.position().subtract(mid);
            if (to.dot(at) < 0) {
               to = to.scale(-1);
            }
            double along = to.dot(at);
            if (along < 1.5 || along > 7 || Math.abs(across.dot(at)) > far / 2 - 0.5 || !this.begin(LINE, hunter, 20)) {
               continue;
            }
            other.act(LINE);
            other.mate = this;
            other.leads = false;
            this.mate = other;
            this.leads = true;
            this.lines = other.lines = 160;
            this.rope = mid;
            other.way = this.way = to;
            this.length = far;
            this.struck.clear();
            this.drawn = this.stage.prop("rope", this.stage.x(mid.x), this.stage.y(mid.y), this.stage.z(mid.z), (float)Math.toDegrees(Math.atan2(-to.x, to.z)), (int)(far * 10));
            this.drawn.passing(52);
            this.sound(SoundEvents.FISHING_BOBBER_THROW, 1.0F, 0.6F);
            // a Leadsman throws where one must step to
            for (Leadsman lead : this.level().getEntitiesOfClass(Leadsman.class, this.getBoundingBox().inflate(24.0))) {
               if (lead.isAlive() && lead.act() == REST) {
                  lead.across = hunter.position().add(to.scale(-2.6));
                  lead.gap = Math.min(lead.gap, 4);
                  break;
               }
            }
            return true;
         }
         return false;
      }

      /** The rope falls: one of them was struck, or it is over. */
      private void fall() {
         Stillhand other = this.mate;
         this.mate = null;
         if (this.drawn != null) {
            this.drawn.discard();
            this.drawn = null;
            this.sound(SoundEvents.WOOL_BREAK, 1.0F, 0.5F);
         }
         if (other != null && other.mate == this) {
            other.fall();
            if (other.act() == LINE) {
               other.rest(24);
            }
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case GAFF -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.FISHING_BOBBER_THROW, 1.0F, 0.6F);
               }
               if (this.age < 9 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 10.0F);
               }
               if (this.age == 15) {
                  this.lunge(0.35, 0.0);
                  // past the hook, close to him, it does not bite
                  blow(this, 1.1, 3.2, 90.0F, 0.6F, this.throwing() * 0.7, p -> Wounds.add(p, Wounds.Kind.BLEED, this, 1));
               }
               if (this.age >= 26) {
                  this.rest(36);
               }
            }
            case LONG -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.FISHING_BOBBER_THROW, 1.2F, 0.5F);
               }
               if (this.age < 8 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 12.0F);
               }
               if (this.age < 16) {
                  this.warn(9.0, 0.5);
               }
               if (this.age == 17) {
                  for (ServerPlayer player : before(this, 9.0, 0.5)) {
                     if (land(this, player, 0.5F, 0)) {
                        Vec3 off = player.position().add(player.position().subtract(this.position()));
                        Fight.throwBack(player, off.x, off.z, 4.0, 0.3);
                     }
                     break;
                  }
               }
               if (this.age >= 32) {
                  this.rest(40);
               }
            }
            case LINE -> this.walk(level);
            case HAUL -> {
               if (this.age > 70) {
                  this.rest(20);
               }
            }
            default -> {
               if (this.age >= 40) {
                  this.rest(10);
               }
            }
         }
      }

      private void walk(ServerLevel level) {
         if (this.mate == null || !this.mate.isAlive() || this.age > 3 && this.hurtTime > 0) {
            this.fall();
            this.rest(24);
            return;
         }
         Vec3 look = this.position().add(this.way);
         this.face(look.x, look.z, 20.0F);
         if (this.leads && this.age < 20 && this.age % 4 == 1) {
            Vec3 side = new Vec3(this.way.z, 0, -this.way.x).scale(this.length / 2), up = new Vec3(0, 0.3, 0);
            lane(this.gate(), this.rope.add(side).add(up), this.rope.subtract(side).add(up), 0.05, 1.5);
         }
         if (this.age > 20 && this.age <= 44) {
            this.setDeltaMovement(this.way.x * 0.33, this.getDeltaMovement().y, this.way.z * 0.33);
            if (this.leads) {
               double gone = (this.age - 20) / 3.0;
               for (ServerPlayer player : this.hunters(24.0)) {
                  Vec3 at = player.position().subtract(this.rope);
                  double along = at.dot(this.way), side = Math.abs(at.x * this.way.z - at.z * this.way.x);
                  if (Math.abs(along - gone) < 0.6 && side < this.length / 2 && player.getY() < this.getY() + 0.7 && player.getY() > this.getY() - 1.5 && this.struck.add(player.getUUID())
                     && this.burnt(player, 0.5F)) {
                     Fight.throwBack(player, player.getX() - this.way.x, player.getZ() - this.way.z, 1.5, 0.45);
                  }
               }
            }
         }
         if (this.age >= 50) {
            if (this.leads) {
               this.fall();
            }
            this.mate = null;
            this.rest(40);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.fall();
      }
   }

   // ---------------------------------------------------------------- Spindrift

   /** A bird of blown spray. It holds itself in the air, and lies as a heap after every scatter. */
   public static final class Spindrift extends GateS2Mob {
      public static final int STOOP = FIRST, SCATTER = FIRST + 1, HEAP = FIRST + 2;
      private int made, low, idle, side = 1;
      private Vec3 dive;
      private final Set<UUID> struck = new HashSet<>();

      public Spindrift(EntityType<? extends Spindrift> type, Level level) {
         super(type, level);
         this.setNoGravity(true);
         this.side = this.random.nextBoolean() ? 1 : -1;
      }

      @Override
      public String shape() {
         return "spindrift";
      }

      @Override
      protected int waking() {
         return 12;
      }

      @Override
      protected int dying() {
         return 20;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.idle++;
         this.low--;
         boolean down = this.act() == HEAP || this.act() == REEL;
         this.setNoGravity(!down);
         if (this.act() == SLEEP || this.act() == WAKE) {
            this.setDeltaMovement(Vec3.ZERO);
         }
      }

      private void glide(Vec3 to, double speed) {
         Vec3 d = to.subtract(this.position());
         double len = d.length();
         Vec3 want = len < 0.05 ? Vec3.ZERO : d.scale(Math.min(speed, len * 0.25) / len);
         if (this.horizontalCollision) {
            want = new Vec3(want.x * 0.4, 0.28, want.z * 0.4);
         }
         this.setDeltaMovement(this.getDeltaMovement().scale(0.7).add(want.scale(0.3)));
         this.hasImpulse = true;
      }

      @Override
      protected void move(ServerLevel level, ServerPlayer hunter, double distance) {
         double a = Math.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX()) + 0.35 * this.side, up = this.low > 0 ? 1.5 : 4.6 + Math.sin(this.getId()) * 0.8;
         if (this.tickCount % 90 == 0 && this.random.nextInt(3) == 0) {
            this.side = -this.side;
         }
         this.glide(hunter.position().add(Math.cos(a) * 5.5, up, Math.sin(a) * 5.5), 0.34);
         this.face(hunter.getX(), hunter.getZ(), 16.0F);
         if (this.gap > 0 || distance > 11 || this.low > 0) {
            return;
         }
         // it stoops at whoever has just leapt or stands in frost; at others only when it has waited long
         boolean open = !hunter.onGround() || Wounds.stacks(hunter, Wounds.Kind.FROST) > 0 || this.idle > 160;
         if (this.begin(open ? STOOP : SCATTER, hunter, open ? 16 : 18)) {
            this.idle = 0;
            this.struck.clear();
            this.dive = null;
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case STOOP -> {
               if (this.age == 1) {
                  this.sound(SoundEvents.PHANTOM_SWOOP, 0.7F, 1.8F);
               }
               if (this.age <= 16) {
                  this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
                  if (this.age <= 6 && hunter != null) {
                     this.dive = hunter.position().add(0, 0.7, 0).subtract(this.position()).normalize();
                     this.face(hunter.getX(), hunter.getZ(), 40.0F);
                  }
                  if (this.dive != null && this.age % 4 == 1) {
                     lane(this.gate(), this.position(), this.position().add(this.dive.scale(12)), 0.6, 1.3);
                  }
                  return;
               }
               if (this.dive != null && this.age <= 30) {
                  this.setDeltaMovement(this.dive.scale(0.92));
                  this.hasImpulse = true;
                  for (ServerPlayer player : this.hunters(4.0)) {
                     if (player.position().add(0, 0.9, 0).distanceTo(this.position()) < 1.7 && this.struck.add(player.getUUID())) {
                        if (land(this, player, 0.5F, 1.5)) {
                           this.storm().frost(player, this, 1);
                        } else if (this.turned) {
                           // turned aside, it goes to pieces
                           Fx.shards(level, this.getX(), this.getY(), this.getZ(), 20, 0.5, 0.3, 0xDDF2FF);
                           this.sound(SoundEvents.GLASS_BREAK, 1.0F, 1.6F);
                           this.act(HEAP);
                           return;
                        }
                     }
                  }
                  if (this.onGround() || this.horizontalCollision) {
                     this.dive = null;
                  }
               } else {
                  this.over(44);
               }
            }
            case SCATTER -> {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
               if (this.age == 1) {
                  this.sound(SoundEvents.AMETHYST_CLUSTER_STEP, 1.4F, 1.6F);
               }
               if (this.age < 6 && hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 30.0F);
                  this.dive = hunter.position();
               }
               if (this.dive == null) {
                  this.over(20);
                  return;
               }
               if (this.age < 18 && this.age % 5 == 1) {
                  this.needles(level, false);
               }
               if (this.age == 19) {
                  this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.2F, 1.4F);
                  this.needles(level, true);
                  this.act(HEAP);
               }
            }
            default -> {
               if (this.age == 1) {
                  this.setDeltaMovement(0, 0.1, 0);
               }
               if (this.age >= 40) {
                  this.over(60);
               }
            }
         }
      }

      private void over(int gap) {
         this.made++;
         if (this.made % 2 == 0) {
            this.low = 40;
         }
         this.rest(gap);
         this.still = 0;
      }

      private void needles(ServerLevel level, boolean strike) {
         double base = Math.toRadians(this.getYRot()), y = this.dive.y;
         Set<UUID> hit = new HashSet<>();
         for (int i = -2; i <= 2; i++) {
            double a = base + Math.toRadians(i * 14), dx = -Math.sin(a), dz = Math.cos(a);
            Vec3 from = new Vec3(this.getX(), y + 0.3, this.getZ());
            if (!strike) {
               lane(this.gate(), from, from.add(dx * 10, 0, dz * 10), 0.05, 1.2);
               continue;
            }
            for (double t = 1; t < 10; t += 1.2) {
               level.sendParticles(ParticleTypes.SNOWFLAKE, from.x + dx * t, y + 0.6, from.z + dz * t, 2, 0.1, 0.1, 0.1, 0.02);
            }
            for (ServerPlayer player : this.hunters(16.0)) {
               double px = player.getX() - this.getX(), pz = player.getZ() - this.getZ(), along = px * dx + pz * dz, side = Math.abs(px * dz - pz * dx);
               if (along > 0 && along < 10.3 && side < 0.55 && Math.abs(player.getY() - y) < 2 && hit.add(player.getUUID())) {
                  this.burnt(player, 0.35F);
               }
            }
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.setNoGravity(false);
         this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 1.2F, 1.7F);
      }
   }

   // ---------------------------------------------------------------- Leadsman

   /** Tall, with a bell for a head. He sounds the depth under a hunter's feet. */
   public static final class Leadsman extends GateS2Mob {
      public static final int CAST = FIRST, MARK = FIRST + 1, SWING = FIRST + 2;
      private int casts, swings;
      /** Where the rope drives somebody: the next lead goes there. */
      Vec3 across;

      public Leadsman(EntityType<? extends Leadsman> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "leadsman";
      }

      @Override
      protected int dying() {
         return 28;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.swings--;
      }

      @Override
      protected void move(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0 && distance < 4.2 && this.swings <= 0 && this.begin(SWING, hunter, 16)) {
            this.swings = 90;
            return;
         }
         if (this.gap <= 0 && distance > 4 && distance < 16 && this.hasLineOfSight(hunter)) {
            this.begin(this.casts % 3 == 2 ? MARK : CAST, hunter, this.casts % 3 == 2 ? 30 : 20);
            return;
         }
         if (distance < 6) {
            if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
               Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(5).add(this.position());
               this.getNavigation().moveTo(away.x, this.getY(), away.z, 1.2);
            }
         } else {
            this.stalk(hunter, 12.0, 1.0);
         }
      }

      private void drop(ServerLevel level, Vec3 at, double wide, int ticks, float share) {
         this.mark(at.x, at.y, at.z, wide, ticks, share, GateS2Fight.ORANGE, () -> {
            this.stage.prop("star", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), this.random.nextInt(360), 0).passing(240);
            level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 0.6F, 1.4F);
         });
         this.stage.after(Math.max(1, ticks - 10), () -> this.stage.prop("lead", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), 0, (int)(wide * 10)).passing(20));
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         ServerPlayer hunter = this.nearest();
         if (this.age == 1) {
            this.sound(SoundEvents.CHAIN_PLACE, 1.0F, 0.7F);
         }
         if (hunter != null && this.age < 12) {
            this.face(hunter.getX(), hunter.getZ(), 12.0F);
         }
         switch (act) {
            case CAST -> {
               if (this.age == 2 && hunter != null) {
                  Vec3 at = this.across != null && this.across.distanceTo(hunter.position()) < 6 ? this.across : hunter.position();
                  this.across = null;
                  this.casts++;
                  this.drop(level, at, 1.6, 20, 0.9F);
               }
               if (this.age >= 34) {
                  this.rest(50);
               }
            }
            case MARK -> {
               if (this.age == 2 && hunter != null) {
                  this.casts++;
                  Vec3 at = hunter.position();
                  List<Vec3> stars = new ArrayList<>();
                  double from = this.random.nextDouble() * Math.PI;
                  for (int i = 0; i < 3; i++) {
                     Vec3 one = at.add(Math.cos(from + i * Math.PI * 2 / 3) * 5, 0, Math.sin(from + i * Math.PI * 2 / 3) * 5);
                     stars.add(one);
                     this.stage.prop("star", this.stage.x(one.x), this.stage.y(one.y), this.stage.z(one.z), i * 40, 0).passing(60);
                  }
                  for (int t = 0; t < 7; t++) {
                     this.stage.after(1 + t * 4, () -> {
                        for (int i = 0; i < 3; i++) {
                           lane(this.gate(), stars.get(i).add(0, 0.2, 0), stars.get((i + 1) % 3).add(0, 0.2, 0), 0.05, 1.4);
                        }
                     });
                  }
                  this.drop(level, at, 2.6, 30, 1.1F);
               }
               if (this.age >= 46) {
                  this.rest(70);
               }
            }
            default -> {
               if (this.age < 16 && this.age % 4 == 1) {
                  ring(this.gate(), this.getX(), this.getY() + 0.2, this.getZ(), 4.0, 22);
               }
               if (this.age == 17) {
                  blow(this, 0, 4.0, 360.0F, 0.7F, this.throwing(), p -> Wounds.add(p, Wounds.Kind.DENT, this, 1));
               }
               if (this.age >= 30) {
                  this.rest(36);
               }
            }
         }
      }
   }

   // ---------------------------------------------------------------- Bulkhead

   /** A watertight door that walks, and the sea it keeps behind it. */
   public static final class Bulkhead extends GateS2Mob {
      public static final int DOOR = FIRST, BEAR = FIRST + 1, SPILL = FIRST + 2, OPEN = FIRST + 3;
      private int bears;
      private boolean broke;
      private final Set<UUID> pushed = new HashSet<>();

      public Bulkhead(EntityType<? extends Bulkhead> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "bulkhead";
      }

      @Override
      protected int dying() {
         return 36;
      }

      @Override
      protected float open(DamageSource source) {
         if (this.act() == OPEN || this.act() == REEL) {
            return 1.25F;
         }
         if (this.act() == SPILL || source.getEntity() == null) {
            return 1.0F;
         }
         float to = (float)Math.toDegrees(Math.atan2(source.getEntity().getZ() - this.getZ(), source.getEntity().getX() - this.getX())) - 90.0F;
         return Math.abs(net.minecraft.util.Mth.wrapDegrees(to - this.getYRot())) < 80.0F ? 0.3F : 1.0F;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         this.bears--;
         if (this.act() == REEL) {
            this.broke = true;
         } else if (this.broke && this.act() == REST) {
            this.broke = false;
            this.act(SPILL);
         }
      }

      @Override
      protected void stalk(ServerPlayer hunter, double near, double speed) {
         if (flat(this.getX(), this.getZ(), hunter) > near) {
            super.stalk(hunter, near, speed);
         } else {
            this.getNavigation().stop();
            this.face(hunter.getX(), hunter.getZ(), 4.0F);
         }
      }

      @Override
      protected void move(ServerLevel level, ServerPlayer hunter, double distance) {
         if (this.gap <= 0) {
            if (distance < 3.8 && this.off(hunter) < 50 && this.begin(DOOR, hunter, 22)) {
               return;
            }
            if (this.bears <= 0 && distance > 3.5 && distance < 7.5 && this.off(hunter) < 20 && this.begin(BEAR, hunter, 18)) {
               this.bears = 110;
               this.pushed.clear();
               return;
            }
         }
         if (distance > 5) {
            // between the hunter and the nearest who throws
            Leadsman near = null;
            for (Leadsman one : level.getEntitiesOfClass(Leadsman.class, this.getBoundingBox().inflate(18.0))) {
               if (one.isAlive() && one.stage == this.stage && (near == null || one.distanceTo(this) < near.distanceTo(this))) {
                  near = one;
               }
            }
            if (near != null) {
               Vec3 to = near.position().add(hunter.position().subtract(near.position()).multiply(1, 0, 1).normalize().scale(3.2));
               if (this.position().distanceTo(to) > 1.6) {
                  if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
                     this.getNavigation().moveTo(to.x, to.y, to.z, 1.2);
                  }
               } else {
                  this.getNavigation().stop();
                  this.face(hunter.getX(), hunter.getZ(), 4.0F);
               }
               return;
            }
         }
         this.stalk(hunter, 2.8, 1.0);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         switch (act) {
            case DOOR -> {
               if (this.age == 4) {
                  this.sound(SoundEvents.IRON_DOOR_OPEN, 1.4F, 0.5F);
               }
               if (this.age < 22 && this.age % 4 == 1) {
                  arc(this, this.gate(), 3.8, 120.0F);
               }
               if (this.age == 23) {
                  this.sound(SoundEvents.IRON_DOOR_CLOSE, 1.6F, 0.5F);
                  blow(this, 0, 3.8, 120.0F, 1.3F, this.throwing(), p -> Wounds.add(p, Wounds.Kind.DENT, this, 1));
                  if (this.turned) {
                     this.act(OPEN);
                     return;
                  }
               }
               if (this.age >= 40) {
                  this.rest(50);
               }
            }
            case BEAR -> {
               if (this.age < 18) {
                  this.warn(7.0, 1.3);
               } else if (this.age <= 30) {
                  Vec3 to = this.ahead(1.0).subtract(this.position());
                  this.setDeltaMovement(to.x * 0.55, this.getDeltaMovement().y, to.z * 0.55);
                  if (this.age == 18) {
                     this.sound(SoundEvents.IRON_DOOR_CLOSE, 1.2F, 0.7F);
                  }
                  for (ServerPlayer player : before(this, 1.9, 1.3)) {
                     if (this.pushed.add(player.getUUID())) {
                        if (!land(this, player, 0.7F, 0) && this.turned) {
                           this.act(OPEN);
                           return;
                        }
                     }
                     player.setDeltaMovement(to.x * 0.6, 0.08, to.z * 0.6);
                     player.hurtMarked = true;
                  }
               } else if (this.age >= 42) {
                  this.rest(50);
               }
            }
            case SPILL -> {
               if (this.age < 14 && this.age % 4 == 1) {
                  arc(this, this.gate(), 5.0, 70.0F);
               }
               if (this.age == 15) {
                  this.sound(SoundEvents.GENERIC_SPLASH, 1.4F, 0.6F);
                  Vec3 at = this.ahead(2.5);
                  level.sendParticles(ParticleTypes.SPLASH, at.x, at.y + 0.6, at.z, 80, 1.2, 0.6, 1.2, 0.3);
                  for (ServerPlayer player : this.hunters(9.0)) {
                     if (flat(this.getX(), this.getZ(), player) < 5.3 && this.off(player) < 35 && this.burnt(player, 0.4F)) {
                        Fight.throwBack(player, this.getX(), this.getZ(), 6.0, 0.4);
                     }
                  }
                  this.act(OPEN);
               }
            }
            default -> {
               if (this.age >= 50) {
                  this.sound(SoundEvents.IRON_DOOR_CLOSE, 1.0F, 0.6F);
                  this.rest(30);
               }
            }
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.sound(SoundEvents.GENERIC_SPLASH, 1.6F, 0.5F);
      }
   }
}
