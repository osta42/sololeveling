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
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Groom, Lord of the Fox Wedding. Everyone here throws the shadow of a fox; he throws the shadow of a man. When there
 * are three of him, that is how he is known.
 */
public final class GateE8Groom extends GateLord {
   public static final int TURNS = FIRST, CLOSED = FIRST + 1, GUST = FIRST + 2, FIRE = FIRST + 3, WHIRL = FIRST + 4, THREE = FIRST + 5, LAST = FIRST + 6, CAUGHT = FIRST + 7;
   /** The Gust: when it breaks, how fast it goes, how far, and half its width in degrees. */
   public static final int BREAKS = 24;
   public static final double PACE = 0.6, FAR = 9.0, HALF = 27.0;
   /** Ticks the three stand still, ticks between their thrusts, and how long he is caught. */
   public static final int STAND = 80, EACH = 18, HELD = 80;
   private static final double RING = 5.6;
   private int sinceThree, sinceGust = 100, sinceFire = 100, last, told, gusts, turnOf;
   private double gustX, gustZ, gustYaw;
   private boolean hidden;
   private final Set<UUID> hit = new HashSet<>();
   private final List<GateE8Double> others = new ArrayList<>();

   public GateE8Groom(EntityType<? extends GateE8Groom> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "groom";
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide) {
         return super.hurt(source, amount);
      }
      boolean caught = this.act() == CAUGHT, found = this.act() == THREE && this.hidden && source.getEntity() instanceof ServerPlayer;
      boolean done = super.hurt(source, caught ? amount * 1.5F : amount);
      if (done && found && this.isAlive() && this.act() == THREE) {
         this.caught();
      }
      return done;
   }

   @Override
   protected boolean canReel() {
      return this.act() != WHIRL && this.act() != THREE && this.act() != LAST && this.act() != CAUGHT && super.canReel();
   }

   /** The right one was struck. */
   private void caught() {
      this.act(CAUGHT);
      this.others();
      this.sound(SoundEvents.FOX_SCREECH, 2.0F, 0.6F);
      this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.0F, 0.6F);
      if (this.stage != null && this.told < 3) {
         this.stage.say("caught");
      }
   }

   /** The two others are gone. */
   private void others() {
      this.hidden = false;
      for (GateE8Double one : this.others) {
         if (one.isAlive()) {
            one.burst(false);
         }
      }
      this.others.clear();
   }

   /** Blue fire where a wrong one was struck. */
   void springs(double x, double y, double z) {
      this.sound(SoundEvents.SOUL_ESCAPE.value(), 2.0F, 0.7F);
      this.mark(x, y, z, 1.35, 16, 0.6F, GateE8.RED, () -> this.sound(SoundEvents.FIRECHARGE_USE, 1.2F, 1.3F));
      if (this.stage != null) {
         this.stage.prop("flame", this.stage.x(x), this.stage.y(y), this.stage.z(z), 0, -16).passing(44);
      }
   }

   // ---------------------------------------------------------------- what he does

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.sinceThree++;
      this.sinceGust++;
      this.sinceFire++;
      // he keeps to the floor
      if (this.stage != null && this.tickCount % 5 == 0) {
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()) - GateE8Place.MIDDLE, far = Math.hypot(x, z);
         if (far > GateE8Place.FLOOR + 0.5) {
            this.setDeltaMovement(-x / far * 0.3, this.getDeltaMovement().y, -z / far * 0.3);
         }
      }
      if (this.hidden && this.act() != THREE && this.act() != LAST) {
         this.others();
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0) {
         if (this.sinceThree > (this.told == 0 ? 300 : this.phase() >= 2 ? 440 : 500) && this.stage instanceof GateStage) {
            this.act(WHIRL);
            return;
         }
         if (this.sinceGust > 210 && distance > 2.6 && distance < 8.5 && this.last != GUST) {
            this.act(GUST);
            return;
         }
         if (this.sinceFire > 240 && distance > 3.0 && this.last != FIRE) {
            this.act(FIRE);
            return;
         }
         if (distance < 4.0) {
            this.act(this.last == TURNS && this.getRandom().nextInt(3) > 0 ? CLOSED : TURNS);
            return;
         }
         if (distance < 8.0 && this.last != CLOSED && this.getRandom().nextInt(20) == 0) {
            this.act(CLOSED);
            return;
         }
      }
      this.stalk(hunter, 3.2, 1.15);
   }

   private void over(int act, int gap) {
      this.last = act;
      this.done(this.phase() >= 2 ? Math.max(10, gap - 10) : gap);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case TURNS -> {
            if (hunter != null && (this.age < 13 || this.age > 18 && this.age < 28)) {
               this.face(hunter.getX(), hunter.getZ(), 8.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.WOOL_BREAK, 1.4F, 0.6F);
            }
            if (this.age == 16 || this.age == 30) {
               this.lunge(0.34, 0.0);
               this.swing(4.2, 140.0F, 0.8F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.7F);
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 0.7F, 1.5F);
            }
            if (this.age >= 56) {
               this.over(TURNS, 24);
            }
         }
         case CLOSED -> {
            thrust(this);
            if (this.age >= 46) {
               this.over(CLOSED, 22);
            }
         }
         case GUST -> this.gust(level, hunter);
         case FIRE -> this.fire(hunter);
         case WHIRL -> this.whirl();
         case THREE -> {
            this.stands(this);
            if (this.age >= STAND) {
               this.act(LAST);
            }
         }
         case LAST -> this.theirTurn();
         case CAUGHT -> {
            this.getNavigation().stop();
            if (this.age % 20 == 10) {
               this.sound(SoundEvents.FOX_SNIFF, 1.6F, 0.6F);
            }
            if (this.age >= HELD) {
               this.over(CAUGHT, 16);
            }
         }
         default -> this.done(10);
      }
   }

   /** The shut fan: he points, and is there. The two others do the same. */
   static void thrust(FloorMob who) {
      ServerPlayer hunter = who.nearest();
      if (hunter != null && who.age < 12) {
         who.face(hunter.getX(), hunter.getZ(), 11.0F);
      }
      if (who.age == 1) {
         who.sound(SoundEvents.CROSSBOW_LOADING_END.value(), 1.8F, 0.7F);
      }
      if (who.age == 15) {
         double far = hunter == null ? 4.0 : flat(who.getX(), who.getZ(), hunter);
         who.lunge(Math.clamp(far * 0.24, 0.5, 1.5), 0.05);
         who.sound(SoundEvents.TRIDENT_RIPTIDE_1.value(), 1.2F, 1.5F);
      }
      if (who.age == 18) {
         who.swing(3.6, 60.0F, 1.1F);
         who.sound(SoundEvents.PLAYER_ATTACK_STRONG, 1.6F, 0.7F);
      }
   }

   private void gust(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.gusts = this.phase() >= 2 && this.gusts == 0 ? 1 : 0;
         this.sinceGust = 0;
         this.sound(SoundEvents.TRIDENT_RIPTIDE_2.value(), 1.4F, 0.6F);
      }
      if (hunter != null && this.age < 11) {
         this.face(hunter.getX(), hunter.getZ(), 9.0F);
      }
      if (this.age < BREAKS && this.age >= 9 && this.age % 3 == 0) {
         for (int e = -1; e <= 1; e += 2) {
            for (double d = 1.0; d <= FAR; d += 0.7) {
               double a = Math.toRadians(this.getYRot() + 90.0F + e * HALF);
               circle(level, this.getX() + Math.cos(a) * d, this.getY() + 0.15, this.getZ() + Math.sin(a) * d, 0.05, GateE8.RED, 1);
            }
         }
         for (int k = -4; k <= 4; k++) {
            double a = Math.toRadians(this.getYRot() + 90.0F + k * HALF / 4);
            circle(level, this.getX() + Math.cos(a) * FAR, this.getY() + 0.15, this.getZ() + Math.sin(a) * FAR, 0.05, GateE8.RED, 1);
         }
      }
      if (this.age == BREAKS) {
         this.hit.clear();
         this.gustX = this.getX();
         this.gustZ = this.getZ();
         this.gustYaw = this.getYRot();
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.0F, 0.7F);
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 1.6F, 0.8F);
         if (this.stage != null) {
            this.stage.prop("gust", this.stage.x(this.gustX), this.stage.y(this.getY()), this.stage.z(this.gustZ), (float)this.gustYaw, 0).passing(24);
         }
      }
      double now = (this.age - BREAKS) * PACE;
      if (this.age >= BREAKS && now <= FAR + 0.5) {
         for (ServerPlayer player : this.hunters(16.0)) {
            double far = flat(this.gustX, this.gustZ, player);
            float to = (float)Math.toDegrees(Mth.atan2(player.getZ() - this.gustZ, player.getX() - this.gustX)) - 90.0F;
            if (far < FAR + 0.4 && far > now - 1.3 && far < now + 1.0 && Math.abs(Mth.wrapDegrees(to - (float)this.gustYaw)) < HALF + 3.0 && Math.abs(player.getY() - this.getY()) < 2.6 && this.hit.add(player.getUUID()) && this.burnt(player, 1.2F)) {
               Fight.throwBack(player, this.gustX, this.gustZ, 6.5, 0.4);
            }
         }
      }
      if (this.gusts > 0 && this.age == BREAKS + 18) {
         // once more, from where he stands
         this.act(GUST);
         return;
      }
      if (this.age >= BREAKS + 56) {
         this.over(GUST, 16);
      }
   }

   private void fire(ServerPlayer hunter) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 5.0F);
      }
      if (this.age == 1) {
         this.sinceFire = 0;
         this.sound(SoundEvents.SOUL_ESCAPE.value(), 2.0F, 0.6F);
         this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.6F, 0.7F);
      }
      if (this.age >= 16 && this.age <= 48 && (this.age - 16) % 8 == 0 && this.stage != null) {
         List<ServerPlayer> all = this.hunters(26.0);
         int i = (this.age - 16) / 8;
         Vec3 at = all.isEmpty() ? this.ahead(3.0 + i) : all.get(i % all.size()).position();
         double x = this.stage.x(at.x), z = this.stage.z(at.z), y = this.stage instanceof GateStage gate ? GateE8Place.stands(x, z, 0.2, gate.arrangement) : 0.0;
         Vec3 there = this.stage.world(x, y, z);
         this.mark(there.x, there.y, there.z, 1.05, 20, 0.6F, GateE8.RED, () -> this.sound(SoundEvents.SOUL_ESCAPE.value(), 1.6F, 0.9F));
         this.stage.prop("flame", x, y, z, i * 70.0F, 20).passing(44);
      }
      if (this.age >= 78) {
         this.over(FIRE, 18);
      }
   }

   // ---------------------------------------------------------------- three of him

   /** Everyone's place in the ring: 0, 1 or 2. In the second phase the ring turns. */
   private Vec3 spot(int k) {
      double a = Math.toRadians(90.0 + k * 120.0) + this.turnOf * 0.7 + (this.phase() >= 2 && this.act() == THREE ? this.age * 0.012 : 0.0);
      return this.stage.world(Math.cos(a) * RING, GateE8Place.TOP, GateE8Place.MIDDLE + Math.sin(a) * RING);
   }

   private int mine;

   private void whirl() {
      if (!(this.stage instanceof GateStage gate)) {
         if (this.age >= 24) {
            this.done(20);
         }
         return;
      }
      if (this.age == 1) {
         this.sinceThree = 0;
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 1.4F, 1.4F);
         this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.0F, 0.8F);
      }
      if (this.age % 5 == 0) {
         this.sound(SoundEvents.AZALEA_LEAVES_PLACE, 1.8F, 0.7F + this.age * 0.02F);
      }
      if (this.age < 20) {
         return;
      }
      gate.prop("leaves", gate.x(this.getX()), gate.y(this.getY()), gate.z(this.getZ()), this.getYRot(), 0).passing(40);
      if (this.told++ < 3) {
         gate.say("three");
      }
      this.others();
      this.mine = this.getRandom().nextInt(3);
      this.turnOf = this.getRandom().nextInt(9);
      this.hidden = true;
      this.act(THREE);
      for (int k = 0; k < 3; k++) {
         Vec3 at = this.spot(k);
         double x = gate.x(at.x), z = gate.z(at.z);
         float yaw = (float)Math.toDegrees(Mth.atan2(GateE8Place.MIDDLE - z, -x)) - 90.0F;
         gate.prop("leaves", x, GateE8Place.TOP, z, yaw, 0).passing(40);
         if (k == this.mine) {
            gate.move(this, x, GateE8Place.TOP, z);
            this.face(at.x + (0 - x), at.z + (GateE8Place.MIDDLE - z), 180.0F);
         } else {
            GateE8Double one = gate.add(GateE8.OTHERS, GateE8.other(), x, GateE8Place.TOP, z, yaw);
            if (one != null) {
               GateStage.worthless(one);
               one.of(this);
               this.others.add(one);
            }
         }
      }
      this.sound(SoundEvents.NOTE_BLOCK_BASEDRUM.value(), 2.0F, 0.6F);
   }

   /** Fan wide open, looking at the hunter: all three alike. */
   void stands(FloorMob one) {
      one.getNavigation().stop();
      ServerPlayer hunter = one.closest();
      if (hunter != null) {
         one.face(hunter.getX(), hunter.getZ(), 6.0F);
      }
      if (this.phase() >= 2 && this.stage != null && this.hidden) {
         int k = one == this ? this.mine : -1;
         for (int i = 0, other = 0; k < 0 && i < 3; i++) {
            if (i != this.mine && this.others.indexOf(one) == other++) {
               k = i;
            }
         }
         if (k >= 0) {
            Vec3 at = this.spot(k);
            one.setDeltaMovement(Math.clamp(at.x - one.getX(), -0.2, 0.2), one.getDeltaMovement().y, Math.clamp(at.z - one.getZ(), -0.2, 0.2));
            one.hasImpulse = true;
         }
      }
      if (one == this && this.age % 20 == 10) {
         this.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 1.6F, 0.6F);
      }
   }

   /** Nobody struck him: they come, one after another, and he among them. */
   private void theirTurn() {
      this.others.removeIf(one -> !one.isAlive());
      int order = this.mine;
      if (this.age == 1) {
         int k = 0;
         for (GateE8Double one : List.copyOf(this.others)) {
            if (k == this.mine) {
               k++;
            }
            int wait = k++ * EACH + 1;
            if (this.stage != null) {
               this.stage.after(wait, () -> {
                  if (this.isAlive() && one.isAlive() && this.act() == LAST) {
                     one.act(CLOSED);
                  }
               });
            }
         }
      }
      // his own thrust, on the same clock as theirs
      int began = order * EACH + 1, now = this.age - began;
      if (now >= 1 && now <= 18) {
         int kept = this.age;
         this.age = now;
         thrust(this);
         if (this.act() == LAST) {
            // a parry has caught him otherwise, and that counts from now
            this.age = kept;
         }
      }
      if (this.age >= 3 * EACH + 34) {
         this.others();
         this.over(LAST, 26);
      }
   }

   /** For his art: how far his own thrust is, below 0 before it. */
   public float thrusts(float t) {
      return t - this.flagged() * EACH - 1;
   }

   private int flagged() {
      return (this.flag(0) ? 1 : 0) + (this.flag(1) ? 2 : 0);
   }

   @Override
   protected void act(int act) {
      super.act(act);
      if (act == LAST) {
         this.flag(0, (this.mine & 1) != 0);
         this.flag(1, (this.mine & 2) != 0);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == LAST) {
         this.caught();
      }
   }

   // ---------------------------------------------------------------- the Second Cup: a red gate's second phase

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.others();
         this.sound(SoundEvents.TRIDENT_THUNDER.value(), 1.6F, 0.6F);
      }
      if (this.age == 28) {
         this.sound(SoundEvents.ENDER_DRAGON_FLAP, 2.0F, 0.6F);
         for (ServerPlayer player : this.hunters(6.0)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 5.0, 0.35);
         }
         this.sinceThree = 400;
      }
   }

   @Override
   protected int dying() {
      return 70;
   }

   @Override
   protected void tickDeath() {
      if (this.deathTime == 0) {
         this.others();
      }
      super.tickDeath();
      if (this.level() instanceof ServerLevel level && this.deathTime % 6 == 0) {
         level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.2, this.getZ(), 8, 0.7, 0.1, 0.7, 0.0);
      }
   }
}
