package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Umbral, Lord of gate s4 (docs/gates/s4-eclipse-wyrm.md, section 7), the wyrm that swallowed the light. In his first two phases he
 * crawls on the dark one's back and flies past it; in the third this is only his head, on a neck that grows out of a back as
 * wide as a dragon's. Whenever his mouth stands wide the light in it is bare, and there he can be hurt.
 */
public final class GateS4Umbral extends GateLord {
   public static final int BITE = FIRST, RAKE = FIRST + 1, TAIL = FIRST + 2, DUSK = FIRST + 3, PLUNGE = FIRST + 4, PASS = FIRST + 5, TOTALITY = FIRST + 6, SWALLOW = FIRST + 7, HEADFALL = FIRST + 8, SHUDDER = FIRST + 9,
      DOWN = FIRST + 10;
   /** Flags: his mouth stands wide and the light is bare; he is in the air. */
   public static final int OPEN = 0, FLIES = 1;
   /** Where his neck comes out of his back, in the gate's own numbers, and how far his head goes from there. */
   public static final double ROOTX = 88, ROOTY = 1, ROOTZ = -52, NECK = 52;
   /** How far he breathes in from, and between which ticks. */
   static final double PULL = 14.0;
   static final int DRAWS = 14, BITES = 60, FALLS = 26, DARK = 80;
   private static final float BARE = 1.5F;
   private ServerPlayer mark;
   private final Set<UUID> hit = new HashSet<>();
   private final List<double[]> lights = new ArrayList<>();
   private final List<FloorProp> lamps = new ArrayList<>();
   private int last, passed = -100, dark = -300, plunged = -400, breathed = -200, swallowed = -300, shook = -200, fell = -100, tipped;
   private Vec3 from, to;
   private float yaw, swept;
   private boolean again;

   public GateS4Umbral(EntityType<? extends GateS4Umbral> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return this.phase() < 3 || this.act() == TURN && this.acting(0) < 45 ? "umbral" : "maw";
   }

   @Override
   public float scale() {
      return "maw".equals(this.shape()) ? 1.5F : 1.0F;
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return this.phase() >= 3 ? EntityDimensions.scalable(4.4F, 4.4F).withEyeHeight(2.6F) : super.getDefaultDimensions(pose);
   }

   private GateStage gate() {
      return this.stage instanceof GateStage gate ? gate : null;
   }

   @Override
   protected int waking() {
      return 90;
   }

   @Override
   protected int turns() {
      return this.phase() >= 3 ? 120 : 60;
   }

   @Override
   protected int dying() {
      return 100;
   }

   /** His ground is 32 wide. */
   @Override
   protected double throwing() {
      return 5.0;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 0.5F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      boolean head = this.phase() >= 3, free = head || this.flag(FLIES);
      this.noPhysics = free;
      this.setNoGravity(free);
      if (this.act() < FIRST) {
         this.flag(OPEN, false);
         if (this.act() != WAKE) {
            this.flag(FLIES, false);
         }
      }
      if (free) {
         this.fallDistance = 0.0F;
      }
   }

   // ---------------------------------------------------------------- moving

   private void rest() {
      this.getNavigation().stop();
      this.setDeltaMovement(0.0, this.isNoGravity() ? 0.0 : Math.min(0.0, this.getDeltaMovement().y), 0.0);
   }

   private void aim(float turn) {
      if (turn > 0 && this.mark != null && this.mark.isAlive()) {
         this.face(this.mark.getX(), this.mark.getZ(), turn);
      }
      this.rest();
   }

   private boolean go(double blocks) {
      Vec3 ahead = this.ahead(1.0).subtract(this.position());
      if (this.phase() >= 3) {
         this.setDeltaMovement(Vec3.ZERO);
         this.setPos(this.leashed(this.position().add(ahead.scale(blocks))));
         return true;
      }
      return GateS4Kin.drift(this, this.stage, ahead.x * blocks, ahead.z * blocks, 2.4, 1.6);
   }

   private void fly(Vec3 to) {
      this.getNavigation().stop();
      this.setDeltaMovement(Vec3.ZERO);
      this.setPos(to);
   }

   /** No further from his neck's root than the neck is long. */
   private Vec3 leashed(Vec3 at) {
      Vec3 root = this.stage.world(ROOTX, ROOTY, ROOTZ), way = at.subtract(root);
      double far = way.horizontalDistance();
      return far <= NECK ? at : new Vec3(root.x + way.x / far * NECK, at.y, root.z + way.z / far * NECK);
   }

   private double floor(double wx, double wz, double none) {
      double top = GateS4.ground(this.gate(), Mth.floor(this.stage.x(wx) + 0.5), Mth.floor(this.stage.z(wz) + 0.5));
      return top < -5 ? none : this.stage.world(0, top, 0).y;
   }

   /** The head comes to a hunter from the side of its neck and stays a little way off. */
   private void hover(ServerPlayer hunter, double near, double pace) {
      Vec3 root = this.stage.world(ROOTX, 0, ROOTZ), away = root.subtract(hunter.position()).multiply(1, 0, 1).normalize();
      double sway = Math.sin(this.tickCount * 0.045) * 2.2;
      Vec3 at = this.leashed(hunter.position().add(away.x * near - away.z * sway, 0, away.z * near + away.x * sway));
      double y = this.floor(at.x, at.z, hunter.getY()) + 0.5 + 0.35 * Math.sin(this.tickCount * 0.09);
      Vec3 way = new Vec3(at.x, y, at.z).subtract(this.position());
      double far = way.length();
      this.setDeltaMovement(way.scale(Math.min(pace, far * 0.14) / Math.max(0.01, far)));
      this.face(hunter.getX(), hunter.getZ(), 7.0F);
   }

   // ---------------------------------------------------------------- what he does next

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateStage gate = this.gate();
      if (gate == null) {
         return;
      }
      this.mark = hunter;
      int phase = this.phase();
      if (phase >= 2 && this.tickCount - this.tipped > (phase == 2 ? 460 : 560) && ((GateS4)gate.gate).tip(gate, this.getRandom().nextBoolean())) {
         this.tipped = this.tickCount;
      }
      if (this.gap > 0) {
         this.walk(hunter, distance);
         return;
      }
      int next = phase >= 3 ? this.head(hunter, distance) : this.whole(hunter, distance, phase);
      if (next != 0) {
         this.begin(next);
      } else {
         this.walk(hunter, distance);
      }
   }

   private void walk(ServerPlayer hunter, double distance) {
      if (this.phase() >= 3) {
         this.hover(hunter, 6.5, 0.5);
      } else {
         this.stalk(hunter, 6.0, 1.0);
      }
   }

   private void begin(int act) {
      this.last = act;
      this.hit.clear();
      this.act(act);
   }

   private boolean rested(int since, int ticks) {
      return this.tickCount - since > ticks;
   }

   private int whole(ServerPlayer hunter, double distance, int phase) {
      var random = this.getRandom();
      if (distance > 26.0 || Math.abs(hunter.getY() - this.getY()) > 6.0) {
         this.plunged = this.tickCount;
         return PLUNGE;
      }
      if (phase >= 2) {
         if (this.rested(this.dark, 640)) {
            this.dark = this.tickCount;
            return TOTALITY;
         }
         if (this.rested(this.passed, 260) && random.nextInt(3) == 0) {
            this.passed = this.tickCount;
            return PASS;
         }
      }
      if (this.rested(this.plunged, 340) && random.nextInt(4) == 0) {
         this.plunged = this.tickCount;
         return PLUNGE;
      }
      if (distance < 13.0 && this.rested(this.swallowed, 300) && random.nextInt(4) == 0) {
         this.swallowed = this.tickCount;
         return SWALLOW;
      }
      if (distance < 14.0 && this.rested(this.breathed, 200) && random.nextInt(3) == 0) {
         this.breathed = this.tickCount;
         return DUSK;
      }
      if (distance < 7.6) {
         return this.last != RAKE && random.nextInt(2) == 0 ? RAKE : this.last != TAIL && random.nextInt(3) == 0 ? TAIL : BITE;
      }
      return distance < 15.0 && this.last != TAIL ? random.nextInt(8) == 0 ? TAIL : 0 : 0;
   }

   private int head(ServerPlayer hunter, double distance) {
      var random = this.getRandom();
      if (distance > 9.0) {
         if (distance < 16.0 && this.rested(this.breathed, 150)) {
            this.breathed = this.tickCount;
            return DUSK;
         }
         return 0;
      }
      boolean on = this.stage.x(hunter.getX()) > 75;
      if (on && this.rested(this.shook, 240) && random.nextInt(2) == 0) {
         this.shook = this.tickCount;
         return SHUDDER;
      }
      if (this.rested(this.fell, 170) && random.nextInt(2) == 0) {
         this.fell = this.tickCount;
         return HEADFALL;
      }
      if (this.rested(this.swallowed, 380) && random.nextInt(4) == 0) {
         this.swallowed = this.tickCount;
         return SWALLOW;
      }
      if (this.rested(this.breathed, 300) && random.nextInt(4) == 0) {
         this.breathed = this.tickCount;
         return DUSK;
      }
      return this.last != RAKE && random.nextInt(2) == 0 ? RAKE : BITE;
   }

   // ---------------------------------------------------------------- the blows

   @Override
   protected void strike(ServerLevel level, int act) {
      GateStage gate = this.gate();
      if (gate == null) {
         this.done(20);
         return;
      }
      switch (act) {
         case BITE -> {
            this.aim(this.age < 14 ? 9.0F : 0.0F);
            if (this.age == 3) {
               this.sound(SoundEvents.WARDEN_AMBIENT, 2.0F, 0.6F);
            }
            if (this.age > 14 && this.age <= 20 && (this.mark == null || flat(this.getX(), this.getZ(), this.mark) > 4.5)) {
               this.go(0.42);
            }
            if (this.age == 20) {
               GateS4Kin.strip(this, this.position(), this.getYRot(), this.phase() >= 3 ? 6.0 : 9.0, 3.4, 1.0F, this.hit);
               this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 2.4F, 0.4F);
               Vec3 f = this.ahead(5.0);
               Fx.shards(level, f.x, f.y + 1.2, f.z, 10, 0.6, 0.3, GateS4.GOLD);
            }
            if (this.age >= 38) {
               this.done(14);
            }
         }
         case RAKE -> this.rake(level);
         case TAIL -> {
            this.aim(this.age < 8 ? 6.0F : 0.0F);
            if (this.age == 4 && this.mark != null) {
               // it comes over the flank and lies across the back
               Vec3 at = this.mark.position();
               boolean west = this.getRandom().nextBoolean();
               this.from = at.add(west ? -11 : 11, 0, 0);
               this.yaw = west ? 270.0F : 90.0F;
               GateS4.lane(gate, this.from, this.yaw, 22.0, 3.0, 22);
               gate.prop("lash", gate.x(at.x), gate.y(at.y), gate.z(at.z), this.yaw, 22).passing(50);
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.4F, 0.4F);
            }
            if (this.age == 26 && this.from != null) {
               GateS4Kin.strip(this, this.from, this.yaw, 22.0, 3.0, 1.3F, this.hit);
               level.playSound(null, this.from.x, this.from.y, this.from.z, SoundEvents.RAVAGER_STEP, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.4F);
            }
            if (this.age >= 46) {
               this.done(14);
            }
         }
         case DUSK -> this.dusk(level, gate);
         case PLUNGE -> this.plunge(level, gate);
         case PASS -> this.pass(level, gate);
         case TOTALITY -> this.totality(level, gate);
         case SWALLOW -> this.swallow(level);
         case HEADFALL -> this.headfall(level, gate);
         case SHUDDER -> this.shudder(gate);
         case DOWN -> {
            this.rest();
            if (this.age == 1) {
               this.flag(OPEN, true);
            }
            if (this.age >= 50) {
               this.flag(OPEN, false);
               this.done(16);
            }
         }
         default -> this.done(20);
      }
   }

   /** One arm, then the other; when he is only a head, the head goes across low and back. */
   private void rake(ServerLevel level) {
      this.aim(this.age < 12 || this.age > 20 && this.age < 28 ? 8.0F : 0.0F);
      if (this.age == 4 || this.age == 21) {
         this.sound(SoundEvents.RAVAGER_ATTACK, 1.8F, 0.5F);
      }
      boolean head = this.phase() >= 3;
      if (this.age == 18 || this.age == 34) {
         this.swing(head ? 6.5 : 7.5, 160.0F, this.age == 18 ? 0.8F : head ? 1.1F : 1.0F);
         Vec3 f = this.ahead(4.2);
         Fx.slash(level, f.x, f.y + 1.2, f.z, 5, 1.2, 0xBBA8E8);
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 2.2F, 0.4F);
      }
      if (this.age >= 50) {
         this.done(14);
      }
   }

   /** Where his breath points now, in degrees from where he looks, or -99 while there is none. */
   public static float breath(float t) {
      return t < 24 || t > 58 ? -99 : -55 + 110 * (t - 24) / 34;
   }

   private void dusk(ServerLevel level, GateStage gate) {
      this.aim(this.age < 16 ? 7.0F : 0.0F);
      if (this.age == 2) {
         this.sound(SoundEvents.BREEZE_INHALE, 3.0F, 0.4F);
      }
      if (this.age == 6) {
         gate.prop("lane", gate.x(this.getX()), gate.y(this.getY()) + 0.07, gate.z(this.getZ()), 0, 18 | Mth.floor(Mth.positiveModulo(this.getYRot() - 55.0F, 360.0F)) << 7 | 13 << 16 | 14 << 23).passing(20);
      }
      float now = breath(this.age);
      if (now > -90) {
         double a = Math.toRadians(this.getYRot() + now), dx = -Math.sin(a), dz = Math.cos(a);
         Vec3 mouth = this.position().add(dx * 3.0, this.phase() >= 3 ? 2.0 : 5.0, dz * 3.0);
         for (int i = 0; i < 7; i++) {
            double d = 2 + 12 * level.random.nextDouble();
            level.sendParticles(ParticleTypes.SQUID_INK, mouth.x + dx * d, this.getY() + 0.6 + (1 - d / 14) * 2.5, mouth.z + dz * d, 1, 0.5, 0.4, 0.5, 0.01);
         }
         Fx.motes(level, mouth.x + dx * 6, this.getY() + 1.4, mouth.z + dz * 6, 3, 1.6, 0.02, 0x8060C0);
         if (this.age % 3 == 0) {
            this.sound(SoundEvents.BREEZE_IDLE_GROUND, 1.6F, 0.4F);
         }
         if (this.age % 6 == 0) {
            for (ServerPlayer player : this.hunters(20.0)) {
               double far = flat(this.getX(), this.getZ(), player), at = Math.toDegrees(Mth.atan2(player.getZ() - this.getZ(), player.getX() - this.getX())) - 90.0;
               if (far < 2.6 || far > 14.0 || Math.abs(player.getY() - this.getY()) > 4.0 || Math.abs(Mth.wrapDegrees(at - this.getYRot() - now)) > 13.0) {
                  continue;
               }
               // behind a plate, a stump or a fin it goes past
               if (level.clip(new ClipContext(mouth, player.position().add(0, 1.0, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this)).getType() != HitResult.Type.MISS) {
                  continue;
               }
               if (Fight.hurt(player, Fight.area(this), this.power(0.35F))) {
                  Wounds.add(player, Wounds.Kind.FROST, this, 1);
               }
            }
         }
      }
      if (this.age >= 72) {
         this.done(18);
      }
   }

   /** Firm ground near there, for all of him. */
   private Vec3 landing(GateStage gate, double x, double z) {
      for (int r = 0; r <= 14; r += 2) {
         for (int k = 0; k < 8; k++) {
            double px = x + Math.cos(Math.PI * k / 4) * r, pz = z + Math.sin(Math.PI * k / 4) * r;
            if (GateS4.firm(gate, px, pz, 2.6)) {
               return gate.world(Mth.floor(px + 0.5), GateS4.ground(gate, px, pz), Mth.floor(pz + 0.5));
            }
         }
      }
      return gate.world(36, 0, -18);
   }

   private static double ease(double t) {
      t = Math.clamp(t, 0.0, 1.0);
      return t * t * (3 - 2 * t);
   }

   private void plunge(ServerLevel level, GateStage gate) {
      if (this.age == 1) {
         this.flag(FLIES, true);
         this.from = this.position();
         double x = gate.x(this.getX()), side = x > 36 || x < 0 && x > -36 ? 1 : -1;
         this.to = gate.world(x + side * 22, -14, gate.z(this.getZ()) + 6);
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 3.0F, 0.5F);
      }
      if (this.age <= 20) {
         double t = this.age / 20.0;
         this.face(this.to.x, this.to.z, 16.0F);
         this.fly(this.from.lerp(this.to, ease(t)).add(0, Math.sin(t * Math.PI) * 6.0, 0));
         return;
      }
      if (this.age == 22) {
         ServerPlayer hunter = this.mark != null && this.mark.isAlive() ? this.mark : this.nearest();
         Vec3 at = hunter == null ? gate.world(36, 0, -18) : hunter.position();
         this.to = this.landing(gate, gate.x(at.x), gate.z(at.z));
         GateS4.mark(gate, this, this.to, 4.4, 28, 1.5F, () -> {
            this.sound(SoundEvents.GENERIC_EXPLODE.value(), 2.4F, 0.5F);
            level.sendParticles(ParticleTypes.CLOUD, this.to.x, this.to.y + 0.5, this.to.z, 50, 2.6, 0.6, 2.6, 0.1);
         });
      }
      if (this.age > 22 && this.age < 50) {
         if (this.age % 5 == 0) {
            level.playSound(null, this.to.x, this.to.y, this.to.z, SoundEvents.WARDEN_HEARTBEAT, net.minecraft.sounds.SoundSource.HOSTILE, 3.0F, 0.5F + this.age * 0.01F);
         }
         this.fly(new Vec3(this.to.x, this.to.y + Mth.clampedLerp(-14.0, 0.0, ease((this.age - 42) / 8.0)), this.to.z));
         if (this.mark != null && this.age < 40) {
            this.face(this.mark.getX(), this.mark.getZ(), 30.0F);
         }
      }
      if (this.age >= 50) {
         this.fly(this.to);
         this.flag(FLIES, false);
         this.begin(DOWN);
      }
   }

   /** The length of the back with both arms down. */
   private void pass(ServerLevel level, GateStage gate) {
      if (this.age == 1) {
         this.flag(FLIES, true);
         this.from = this.position();
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 3.0F, 0.5F);
         this.again = gate.red;
      }
      if (this.age < 16) {
         Vec3 up = gate.world(gate.x(this.from.x), 24, gate.z(this.from.z) - 34);
         this.face(up.x, up.z, 20.0F);
         this.fly(this.from.lerp(up, ease(this.age / 16.0)));
         return;
      }
      if (this.age == 16) {
         ServerPlayer hunter = this.nearest();
         Vec3 at = hunter == null ? gate.world(36, 0, -18) : hunter.position();
         double z = gate.z(at.z);
         this.yaw = this.again && gate.red || this.getRandom().nextBoolean() ? 0.0F : 180.0F;
         this.hit.clear();
         this.to = gate.world(gate.x(at.x), 0, z + (this.yaw == 0.0F ? -28 : 28));
         double y = this.floor(at.x, at.z, at.y);
         this.to = new Vec3(this.to.x, y, this.to.z);
         GateS4.lane(gate, this.to, this.yaw, 56.0, 8.0, 40);
         this.sound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 0.6F);
      }
      Vec3 ahead = new Vec3(0, 0, this.yaw == 0.0F ? 1 : -1);
      if (this.age < 34) {
         double t = ease((this.age - 16) / 18.0);
         this.setYRot(this.yaw);
         this.yBodyRot = this.yHeadRot = this.yaw;
         this.fly(this.to.add(ahead.scale(-26 * (1 - t))).add(0, 20 * (1 - t), 0));
         return;
      }
      if (this.age <= 54) {
         double along = 56.0 * (this.age - 34) / 20.0;
         this.fly(this.to.add(ahead.scale(along)));
         GateS4Kin.strip(this, this.position().add(ahead.scale(-1.5)), this.yaw, 4.5, 8.0, 1.2F, this.hit);
         if (this.age % 3 == 0) {
            this.sound(SoundEvents.RAVAGER_STEP, 2.4F, 0.5F);
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.4, this.getZ(), 14, 3.0, 0.3, 1.0, 0.08);
         }
         return;
      }
      if (this.again) {
         this.again = false;
         this.from = this.position();
         this.age = 15;
         return;
      }
      this.back(level, gate, 55, 26);
   }

   /** He comes down again from wherever he is, on the back his prey is on, and lies open a while. */
   private void back(ServerLevel level, GateStage gate, int from, int ticks) {
      if (this.age == from) {
         this.from = this.position();
         ServerPlayer hunter = this.nearest();
         Vec3 at = hunter == null ? gate.world(36, 0, -18) : hunter.position().add(0, 0, -7);
         this.to = this.landing(gate, gate.x(at.x), gate.z(at.z));
         GateS4.mark(gate, this, this.to, 4.0, ticks, 1.0F, () -> this.sound(SoundEvents.RAVAGER_STEP, 3.0F, 0.4F));
      }
      double t = Math.min(1.0, (this.age - from) / (double)ticks);
      if (this.mark != null) {
         this.face(this.mark.getX(), this.mark.getZ(), 14.0F);
      }
      this.fly(this.from.lerp(this.to, ease(t)).add(0, Math.sin(t * Math.PI) * 9.0, 0));
      if (t >= 1.0) {
         this.flag(FLIES, false);
         this.begin(DOWN);
      }
   }

   /** He lies across the sun, and only a few lights stay. Each holds two hunters. */
   private void totality(ServerLevel level, GateStage gate) {
      if (this.age == 1) {
         this.flag(FLIES, true);
         this.from = this.position();
         this.to = gate.world(36, 27, -64);
         this.sound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 0.4F);
         this.lights.clear();
         this.lamps.clear();
      }
      if (this.age <= 30) {
         this.face(this.to.x, this.to.z, 14.0F);
         this.fly(this.from.lerp(this.to, ease(this.age / 30.0)));
      } else if (this.age <= DARK) {
         this.fly(this.to);
         this.setYRot(this.getYRot() + Mth.wrapDegrees(-this.getYRot()) * 0.15F);
      }
      if (this.age == 12) {
         gate.mood(GateS4.TOTAL);
         this.sound(SoundEvents.BEACON_DEACTIVATE, 5.0F, 0.4F);
         int many = gate.red ? 2 : 3;
         for (int i = 0; i < many; i++) {
            this.lamp(gate, DARK - 12);
         }
      }
      if (gate.red && this.age == 42 && !this.lights.isEmpty()) {
         // one goes out and comes up somewhere else
         this.lights.remove(0);
         this.lamps.remove(0).passing(2);
         this.lamp(gate, DARK - 42);
      }
      if (this.age > 20 && this.age < DARK && this.age % 12 == 0) {
         this.sound(SoundEvents.WARDEN_HEARTBEAT, 5.0F, 0.5F + this.age * 0.006F);
      }
      if (this.age == DARK) {
         this.sound(SoundEvents.WARDEN_SONIC_BOOM, 5.0F, 0.5F);
         int[] held = new int[this.lights.size()];
         List<ServerPlayer> all = new ArrayList<>(gate.hunters());
         all.sort(Comparator.comparingDouble(this::deep));
         for (ServerPlayer player : all) {
            boolean lit = false;
            for (int i = 0; i < held.length && !lit; i++) {
               double[] p = this.lights.get(i);
               if (held[i] < 2 && Math.hypot(gate.x(player.getX()) - p[0], gate.z(player.getZ()) - p[2]) < 2.6) {
                  held[i]++;
                  lit = true;
               }
            }
            if (!lit) {
               Fight.hurt(player, Fight.area(this), this.power(1.6F));
               Fx.shards(level, player.getX(), player.getY() + 1, player.getZ(), 20, 0.4, 0.3, GateS4.SHADE);
            }
         }
         gate.mood(GateS4.UP);
      }
      if (this.age > DARK) {
         this.back(level, gate, DARK + 1, 24);
      }
   }

   /** How deep in a light a hunter stands. */
   private double deep(ServerPlayer player) {
      double least = 99;
      for (double[] p : this.lights) {
         least = Math.min(least, Math.hypot(this.stage.x(player.getX()) - p[0], this.stage.z(player.getZ()) - p[2]));
      }
      return least;
   }

   private void lamp(GateStage gate, int ticks) {
      List<ServerPlayer> hunters = gate.hunters();
      double mx = 36, mz = -20;
      if (!hunters.isEmpty()) {
         Vec3 at = hunters.get(this.getRandom().nextInt(hunters.size())).position();
         mx = gate.x(at.x);
         mz = gate.z(at.z);
      }
      double[] best = null;
      double far = -1;
      for (int i = 0; i < 40; i++) {
         double a = this.getRandom().nextDouble() * Math.PI * 2, r = 4 + this.getRandom().nextDouble() * 11;
         double x = Mth.floor(mx + Math.cos(a) * r + 0.5), z = Mth.floor(mz + Math.sin(a) * r + 0.5), apart = 30;
         if (!GateS4.firm(gate, x, z, 2.4)) {
            continue;
         }
         for (double[] p : this.lights) {
            apart = Math.min(apart, Math.hypot(p[0] - x, p[2] - z));
         }
         if (apart > far) {
            far = apart;
            best = new double[]{x, GateS4.ground(gate, x, z), z};
         }
      }
      if (best == null) {
         best = new double[]{mx, GateS4.ground(gate, mx, mz), mz};
      }
      this.lights.add(best);
      this.lamps.add(gate.prop("glow", best[0], best[1] + 0.03, best[2], 0, 0).passing(ticks + 8));
      gate.sound(SoundEvents.AMETHYST_BLOCK_CHIME, best[0], best[1], best[2], 2.0F, 0.8F + 0.2F * this.lights.size());
   }

   /** He breathes in; each hunter's own game draws them ({@link GateS4Flight}). Whoever crouches holds on. */
   private void swallow(ServerLevel level) {
      this.aim(this.age < BITES - 6 ? 3.0F : 0.0F);
      if (this.age == 2) {
         this.swept = 0;
         this.sound(SoundEvents.WARDEN_ROAR, 2.0F, 0.5F);
      }
      if (this.age == DRAWS) {
         this.flag(OPEN, true);
         this.sound(SoundEvents.BREEZE_INHALE, 5.0F, 0.3F);
      }
      if (this.age > DRAWS && this.age < BITES && this.age % 2 == 0) {
         Vec3 at = this.ahead(4 + level.random.nextDouble() * 10), way = this.position().add(0, 2, 0).subtract(at);
         level.sendParticles(ParticleTypes.WHITE_ASH, at.x + level.random.nextGaussian() * 3, at.y + level.random.nextDouble() * 2, at.z + level.random.nextGaussian() * 3, 0, way.x, way.y, way.z, 0.1);
      }
      if (this.age == BITES) {
         this.flag(OPEN, false);
         this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 3.0F, 0.35F);
         ServerPlayer caught = null;
         for (ServerPlayer player : this.hunters(9.0)) {
            if (flat(this.getX(), this.getZ(), player) < 5.4 && this.off(player) < 65.0F && Math.abs(player.getY() - this.getY()) < 4.0 && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.8F)) && caught == null && !GateS4Flight.holds(player)) {
               caught = player;
            }
         }
         if (caught != null && Holds.seize(this, caught, 26, 4.6, this.phase() >= 3 ? 2.4 : 4.6, p -> Holds.toss(this, p, 7.0, this.power(0.8F)))) {
            this.swept = 1;
         }
      }
      if (this.age >= BITES + (this.swept > 0 ? 36 : 18)) {
         this.done(18);
      }
   }

   /** On his own back the whole head comes down, and lies there. */
   private void headfall(ServerLevel level, GateStage gate) {
      if (this.age <= 14) {
         this.aim(8.0F);
      } else {
         this.rest();
      }
      if (this.age == 1) {
         this.sound(SoundEvents.WARDEN_ROAR, 3.0F, 0.6F);
      }
      if (this.age == 12) {
         this.from = this.position();
      }
      if (this.age == 14) {
         GateS4.lane(gate, new Vec3(this.getX(), this.floor(this.getX(), this.getZ(), this.getY()), this.getZ()), this.getYRot(), 14.0, 4.0, FALLS - 14);
      }
      if (this.age > 12 && this.age <= FALLS && this.from != null) {
         double t = (this.age - 12) / (double)(FALLS - 12);
         Vec3 end = this.leashed(this.ahead(1.0).subtract(this.position()).scale(7.0).add(this.from));
         double y = this.floor(end.x, end.z, this.from.y);
         this.fly(new Vec3(Mth.lerp(t * t, this.from.x, end.x), Mth.lerp(t, this.from.y, y) + Math.sin(t * Math.PI) * 5.0, Mth.lerp(t * t, this.from.z, end.z)));
      }
      if (this.age == FALLS && this.from != null) {
         GateS4Kin.strip(this, new Vec3(this.from.x, this.getY(), this.from.z), this.getYRot(), 14.0, 4.0, 1.5F, this.hit);
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 2.4F, 0.5F);
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.4, this.getZ(), 40, 3.0, 0.4, 3.0, 0.08);
         this.flag(OPEN, true);
      }
      if (this.age >= FALLS + 50) {
         this.flag(OPEN, false);
         this.done(16);
      }
   }

   /** Rows of his scales stand up from the neck to the tail; a third of each row stays down. */
   private void shudder(GateStage gate) {
      if (this.mark != null) {
         this.hover(this.mark, 7.5, 0.3);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.WARDEN_SONIC_CHARGE, 3.0F, 0.5F);
      }
      for (int i = 0; i < 13; i++) {
         if (this.age != 1 + 5 * i) {
            continue;
         }
         int z = -44 + 6 * i, free = this.getRandom().nextInt(3) - 1;
         double x = GateS4Backs.axis(GateS4Backs.WYRM, z), y = GateS4.ground(gate, Mth.floor(x + 0.5), z);
         if (y < -5) {
            continue;
         }
         gate.prop("row", x, y, z, 0, free + 1).passing(44);
         gate.after(24, () -> {
            if (!this.isAlive() || gate.won) {
               return;
            }
            gate.sound(SoundEvents.ANVIL_LAND, x, y, z, 1.4F, 0.5F);
            for (ServerPlayer player : gate.hunters()) {
               double u = gate.x(player.getX()) - x, up = gate.y(player.getY()) - y;
               if (Math.abs(gate.z(player.getZ()) - z) < 1.3 && Math.abs(u) < 13.0 && up < 1.2 && up > -3.5 && Math.round(u / 7.0) != free && Fight.hurt(player, Fight.area(this), this.power(0.8F))) {
                  Fight.throwBack(player, player.getX(), player.getZ() - 1, 2.6, 0.5);
               }
            }
         });
      }
      if (this.age >= 90) {
         this.done(16);
      }
   }

   // ---------------------------------------------------------------- blows he takes, and his turns

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer && this.flag(OPEN)) {
         amount *= BARE;
         Vec3 at = this.ahead(2.4);
         Fx.shards((ServerLevel)this.level(), at.x, at.y + (this.phase() >= 3 ? 1.6 : 3.0), at.z, 7, 0.6, 0.3, GateS4.GOLD);
      }
      return super.hurt(source, amount);
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      GateStage gate = this.gate();
      this.rest();
      if (gate == null) {
         return;
      }
      if (this.age == 1) {
         this.flag(OPEN, false);
         Holds.drop(this);
         for (FloorProp lamp : this.lamps) {
            lamp.discard();
         }
         this.lamps.clear();
         this.from = this.position();
         this.sound(SoundEvents.ENDER_DRAGON_GROWL, 4.0F, 0.4F);
         this.flag(FLIES, true);
         this.dark = this.tickCount - 400;
      }
      if (phase < 3) {
         // back onto the ground, if he was in the air, and there he throws them off
         if (this.age == 1) {
            this.to = this.landing(gate, gate.x(this.from.x), gate.z(this.from.z));
         }
         this.fly(this.from.lerp(this.to, ease(this.age / 18.0)));
         if (this.age == 24) {
            this.flag(FLIES, false);
            this.sound(SoundEvents.WARDEN_ROAR, 3.0F, 0.6F);
            for (ServerPlayer player : this.hunters(10.0)) {
               if (flat(this.getX(), this.getZ(), player) < 7.5) {
                  Fight.throwBack(player, this.getX(), this.getZ(), 3.0, 0.4);
               }
            }
         }
         return;
      }
      if (this.age <= 44) {
         // over the flank and away under everything
         Vec3 high = gate.world(66, 16, -34), low = gate.world(84, -15, -34);
         double t = this.age / 44.0, u = 1 - t;
         this.fly(this.from.scale(u * u).add(high.scale(2 * u * t)).add(low.scale(t * t)));
         this.face(low.x, low.z, 14.0F);
         return;
      }
      if (this.age == 60) {
         ((GateS4)gate.gate).neck(gate);
      }
      Vec3 low = gate.world(ROOTX, -14, ROOTZ + 4), up = gate.world(82, 9, -34);
      double t = ease((this.age - 60) / 50.0);
      this.fly(low.lerp(up, t).add(0, Math.sin(t * Math.PI) * 8.0, 0));
      Vec3 look = gate.world(36, 0, -20);
      this.face(look.x, look.z, 12.0F);
      if (this.age == 112) {
         this.sound(SoundEvents.WARDEN_ROAR, 4.0F, 0.4F);
      }
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.WARDEN_HURT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return SoundEvents.ENDER_DRAGON_GROWL;
   }
}
