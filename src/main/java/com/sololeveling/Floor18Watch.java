package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Night Watch: he puts them to bed. Seven sleepers on ribbons hold him up; with each seventh of his health one of them goes home, and he comes nearer to the ground. */
public final class Floor18Watch extends Floor18Sleeper {
   public static final int CROOK = FIRST, LAMP = FIRST + 1, WELL = FIRST + 2, ROUNDS = FIRST + 3, SLACK = FIRST + 4, GUARD = FIRST + 5, HOOK = FIRST + 6, SWUNG = FIRST + 7, STEP = FIRST + 8;
   /** How long he swings whoever hangs in his crook, and when he goes out and is lit again. */
   public static final int HOLD = 36, OUT = 19;
   private static final double HOOKS = 6.4;
   private static final ResourceLocation LIGHTER = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "f18_lighter");
   private final Set<Integer> rung = new HashSet<>();
   private long well, rounds, hook, step;
   private float turn;
   private int let = -1;
   private Vec3 lamp = Vec3.ZERO;
   private int gone;
   private Vec3 over = Vec3.ZERO;

   public Floor18Watch(EntityType<? extends Floor18Watch> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "watch";
   }

   /** How many sleepers still hold him. */
   int held() {
      return 7 - this.gone;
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
   protected boolean drifts() {
      return false;
   }

   /** Thin as he is, he knows who stands behind him. */
   @Override
   protected boolean kicks() {
      return true;
   }

   @Override
   protected float open() {
      return this.act() == SLACK ? 1.25F : 1.0F;
   }

   @Override
   public void knockback(double strength, double x, double z) {
      super.knockback(strength * 0.3, x, z);
   }

   @Override
   protected void woken(ServerLevel level) {
      rattle(this.stage, this.getX(), this.getY() + 3, this.getZ(), 2.0F);
   }

   /** A wooden rattle, his alone. */
   static void rattle(FloorStage stage, double x, double y, double z, float volume) {
      if (stage == null) {
         return;
      }
      for (int i = 0; i < 8; i++) {
         stage.after(1 + i * 2, () -> stage.level.playSound(null, x, y, z, SoundEvents.WOODEN_TRAPDOOR_CLOSE, net.minecraft.sounds.SoundSource.HOSTILE, volume, 1.8F));
      }
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.stage == null || !this.isAlive()) {
         return;
      }
      int should = Math.clamp((int)Math.floor((1.0F - this.getHealth() / this.getMaxHealth()) * 7.0F + 0.001F), 0, 7);
      while (this.gone < should) {
         this.flag(this.gone, true);
         int n = this.gone++;
         // that one drifts home to its chimney
         this.stage.prop("drifter" + n % 3, this.stage.x(this.getX()), this.stage.y(this.getY()) + 6.5, this.stage.z(this.getZ()), this.random.nextFloat() * 360.0F, 0).passing(160);
         this.sound(SoundEvents.WOOL_BREAK, 1.4F, 0.6F);
         for (int i = 0; i < 7 - n; i++) {
            float pitch = (float)Math.pow(2, new int[] {0, 4, 7, 12, 9, 7, 4}[i] / 12.0 - 0.5);
            this.stage.after(4 + i * 5, () -> this.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.2F, pitch));
         }
         var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
         if (speed != null) {
            speed.addOrUpdateTransientModifier(new AttributeModifier(LIGHTER, 0.04 * this.gone, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
         }
      }
      if (this.act() != ROUNDS && this.isNoGravity()) {
         this.setNoGravity(false);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap > 15 && distance < 7.0) {
         this.pace(hunter, 5.2, 0.9);
      } else {
         this.stalk(hunter, 3.6, 1.0);
      }
      long now = level.getGameTime();
      if (this.tickCount % 26 == 0 && this.walkAnimation.speed() > 0.1F) {
         this.sound(SoundEvents.WOOL_STEP, 0.8F, 0.5F);
      }
      if (this.gap > 0) {
         return;
      }
      if (now >= this.rounds && this.getHealth() < this.getMaxHealth() * 0.9F && distance < 20.0) {
         this.act(ROUNDS);
      } else if (now >= this.step && this.steps(level, hunter, distance)) {
         this.step = now + 240;
         this.act(STEP);
      } else if (now >= this.well && distance < 12.0) {
         this.act(WELL);
      } else if (now >= this.hook && distance > 2.4 && distance < 6.2 && Math.abs(hunter.getY() - this.getY()) < 2.5 && Holds.can(hunter)) {
         this.hook = now + 260;
         this.act(HOOK);
      } else if (distance < 5.4 && distance > 1.9 && Math.abs(hunter.getY() - this.getY()) < 4.5) {
         this.act(CROOK);
      } else if (distance < 9.4) {
         this.act(LAMP);
      }
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case CROOK -> {
            if (hunter != null && this.age < 17) {
               this.face(hunter.getX(), hunter.getZ(), 7.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.LANTERN_PLACE, 1.4F, 0.6F);
            }
            if (this.age == 14) {
               this.sound(SoundEvents.FIRECHARGE_USE, 0.5F, 1.8F);
            }
            if (this.age == 23) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.5F);
               // whoever has stepped inside the swing is not touched by it
               this.strike(2.0, 5.5, 160.0F, 1.3F, -2.0, 4.6, true);
               if (this.parried) {
                  this.act(GUARD);
                  return;
               }
            }
            if (this.age >= 40) {
               this.done(50);
            }
         }
         case LAMP -> {
            if (hunter != null && this.age < 8) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.LANTERN_PLACE, 1.4F, 0.9F);
               Vec3 at = hunter == null ? this.ahead(4) : hunter.position();
               Vec3 d = at.subtract(this.position()).multiply(1, 0, 1);
               if (d.length() > 9.0) {
                  d = d.normalize().scale(9.0);
               }
               this.over = new Vec3(this.getX() + d.x, hunter == null ? this.getY() : Math.min(hunter.getY(), this.getY() + 5.0), this.getZ() + d.z);
               double x = this.over.x, y = this.over.y, z = this.over.z;
               this.mark(x, y, z, 2.4, 24, 1.4F, ORANGE, () -> {
                  level.playSound(null, x, y, z, SoundEvents.LANTERN_PLACE, net.minecraft.sounds.SoundSource.HOSTILE, 2.0F, 0.5F);
                  level.playSound(null, x, y, z, SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 0.7F);
               });
            }
            if (this.age >= 38) {
               this.done(70);
            }
         }
         case WELL -> {
            if (this.age == 1) {
               this.well = level.getGameTime() + 260;
               this.rung.clear();
            }
            if (this.age == 1 || this.age == 11 || this.age == 21) {
               this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 2.0F, 1.6F);
               this.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, 2.0F, 1.9F);
               circle(level, this.getX(), this.getY() + 0.2, this.getZ(), 1.0 + this.age * 0.05, ORANGE, 16);
            }
            if (this.age == 31) {
               this.over = this.position();
               this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 2.0F, 0.6F);
               if (this.stage != null) {
                  this.stage.prop("ring", this.stage.x(this.over.x), this.stage.y(this.over.y), this.stage.z(this.over.z), 0, 0).passing(36);
               }
            }
            if (this.age > 31 && this.age <= 63) {
               // half a block a tick, and the drawn ring with it; one in the air is missed
               double r = (this.age - 31) * 0.5;
               for (ServerPlayer player : this.hunters(24.0)) {
                  double d = flat(this.over.x, this.over.z, player), dy = player.getY() - this.over.y;
                  if (Math.abs(d - r) < 0.75 && dy > -1.0 && dy < 0.8 && player.onGround() && this.rung.add(player.getId()) && this.burnt(player, 0.5F)) {
                     player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                     Wounds.add(player, Wounds.Kind.UNMOORED, this, 1);
                     lift(player, this.over.x, this.over.z, 2.0);
                  }
               }
            }
            if (this.age >= 66) {
               this.done(40);
            }
         }
         case ROUNDS -> {
            boolean tired = this.held() <= 3;
            if (this.age == 1) {
               this.rounds = level.getGameTime() + 300;
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.2F, 0.5F);
               this.over = this.position();
            }
            if (this.age <= 12 && hunter != null) {
               this.over = this.clear(hunter.position());
               this.face(hunter.getX(), hunter.getZ(), 10.0F);
            }
            if (this.age == 12) {
               this.mark(this.over.x, this.over.y, this.over.z, 3.2, 24, 1.6F, ORANGE, () -> {
                  this.sound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.4F);
                  level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, this.over.x, this.over.y + 0.3, this.over.z, 34, 1.6, 0.1, 1.6, 0.08);
               });
            }
            this.setNoGravity(true);
            double high = tired ? 4.0 : 8.0;
            if (this.age < 34) {
               Vec3 to = new Vec3(this.over.x, this.over.y + high, this.over.z), d = to.subtract(this.position());
               double len = d.length();
               this.setDeltaMovement(len < 0.05 ? Vec3.ZERO : d.scale(Math.min(1.1, Math.max(0.12, len * 0.2)) / Math.max(len, 0.2)));
            } else {
               this.setDeltaMovement(0, -high / 2.6, 0);
            }
            if (this.age >= 39) {
               this.setNoGravity(false);
               this.setDeltaMovement(Vec3.ZERO);
               this.act(SLACK);
            }
         }
         case HOOK -> {
            if (hunter != null && this.age < 17) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.LANTERN_PLACE, 1.4F, 0.5F);
            }
            if (this.age == 12) {
               this.sound(SoundEvents.CHAIN_STEP, 1.6F, 0.6F);
            }
            if (this.age >= 5 && this.age < 23 && this.age % 3 == 0) {
               Vec3 low = this.position().add(0, 0.4, 0);
               lane(level, low, low.add(this.ahead(HOOKS).subtract(this.position())), 0.9);
            }
            if (this.age == 23) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.7F);
               if (this.catches(level)) {
                  this.act(SWUNG);
                  return;
               }
               if (this.parried) {
                  this.act(GUARD);
                  return;
               }
            }
            if (this.age >= 46) {
               this.done(45);
            }
         }
         case SWUNG -> this.swings();
         case STEP -> {
            if (this.age == 1) {
               this.sound(SoundEvents.LANTERN_BREAK, 1.0F, 0.6F);
            }
            if (this.age < OUT && this.age % 3 == 0) {
               // the lamp he will come out of flares, and a ring lies at its foot
               circle(level, this.over.x, this.over.y + 0.15, this.over.z, 1.2, ORANGE, 12);
               level.sendParticles(new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(ORANGE).toVector3f(), 1.8F), this.lamp.x, this.lamp.y + 3.9, this.lamp.z, 8, 0.25, 0.3, 0.25, 0);
            }
            if (this.age == 9 || this.age == 15) {
               level.playSound(null, this.lamp.x, this.lamp.y + 3, this.lamp.z, SoundEvents.FIRECHARGE_USE, net.minecraft.sounds.SoundSource.HOSTILE, 0.8F, 1.7F);
            }
            if (this.age == OUT) {
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_SMOKE, this.getX(), this.getY() + 2.5, this.getZ(), 24, 0.3, 1.2, 0.3, 0.02);
               if (this.fits(this.over.add(0, 0.05, 0))) {
                  this.teleportTo(this.over.x, this.over.y + 0.05, this.over.z);
               }
               if (hunter != null) {
                  this.face(hunter.getX(), hunter.getZ(), 360.0F);
               }
               this.sound(SoundEvents.LANTERN_PLACE, 1.6F, 0.8F);
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.WHITE_SMOKE, this.getX(), this.getY() + 2.5, this.getZ(), 24, 0.3, 1.2, 0.3, 0.02);
            }
            if (this.age >= 36) {
               this.done(8);
            }
         }
         case SLACK -> {
            if (this.age >= (this.held() <= 3 ? 30 : 45)) {
               this.done(40);
            }
         }
         case GUARD -> {
            if (this.age == 1) {
               this.sound(SoundEvents.LANTERN_BREAK, 1.2F, 0.6F);
            }
            if (this.age >= 40) {
               this.done(20);
            }
         }
         default -> this.done(20);
      }
   }

   /** The crook goes out along the lane and closes round the first neck in it. True if he has someone. */
   private boolean catches(ServerLevel level) {
      this.parried = false;
      Vec3 dir = this.ahead(1).subtract(this.position());
      java.util.List<ServerPlayer> all = this.hunters(HOOKS + 4.0);
      all.sort(java.util.Comparator.comparingDouble(p -> p.distanceToSqr(this)));
      for (ServerPlayer player : all) {
         double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), t = x * dir.x + z * dir.z, dy = player.getY() - this.getY();
         if (t < 0.3 || t > HOOKS + 0.3 || Math.abs(x * dir.z - z * dir.x) > 1.2 || dy < -2.0 || dy > 4.0 || !this.hasLineOfSight(player)) {
            continue;
         }
         PlayerData data = Sys.data(player);
         boolean ready = data.time("parry.until") >= level.getGameTime();
         if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(0.6F))) {
            this.rung.clear();
            this.let = -1;
            if (player.isAlive() && Holds.seize(this, player, HOLD, 4.3, 1.5, p -> {
               this.let = this.age;
               Holds.toss(this, p, 9.0, this.power(0.8F));
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.5F);
            })) {
               this.turn = this.toOther(player);
               this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.6F);
               return true;
            }
            Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this), 0.36);
            return false;
         }
         if (ready && data.time("parry.until") == 0L) {
            this.parried = true;
            return false;
         }
      }
      return false;
   }

   /** How far he turns each tick, so that he lets go towards somebody else: at least half round, at most one and a half times. */
   private float toOther(ServerPlayer held) {
      ServerPlayer best = null;
      for (ServerPlayer player : this.hunters(14.0)) {
         if (player != held && (best == null || player.distanceToSqr(this) < best.distanceToSqr(this))) {
            best = player;
         }
      }
      if (best == null) {
         return 360.0F / HOLD;
      }
      float to = (float)Math.toDegrees(Math.atan2(best.getZ() - this.getZ(), best.getX() - this.getX())) - 90.0F, more = net.minecraft.util.Mth.positiveModulo(to - this.getYRot(), 360.0F);
      return (more < 180.0F ? more + 360.0F : more) / HOLD;
   }

   /** Round and round with one hunter in the crook; whoever they are swung into is struck, and then he lets go. */
   private void swings() {
      if (this.let >= 0) {
         if (this.age - this.let >= 18) {
            this.done(60);
         }
         return;
      }
      ServerPlayer held = Holds.of(this);
      if (held == null) {
         // a friend's blow, and the crook is empty
         this.done(45);
         return;
      }
      if (this.age > HOLD + 20) {
         Holds.drop(this);
         this.done(45);
         return;
      }
      float yaw = this.getYRot() + this.turn;
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.setYHeadRot(yaw);
      if (this.age % 8 == 2) {
         this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.5F);
      }
      for (ServerPlayer other : this.hunters(9.0)) {
         if (other != held && other.distanceToSqr(held) < 2.0 * 2.0 && this.rung.add(other.getId()) && this.burnt(other, 0.7F)) {
            Fight.throwBack(other, this.getX(), this.getZ(), Fight.blocks(this), 0.4);
            if (this.rung.size() <= 2) {
               this.burnt(held, 0.25F);
            }
            this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.4F, 0.7F);
         }
      }
   }

   /** Looks for a street lamp to step out of: near whoever stands back, behind them if there is one. */
   private boolean steps(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.stage == null) {
         return false;
      }
      ServerPlayer back = distance > 7.0 ? hunter : null;
      for (ServerPlayer player : this.hunters(34.0)) {
         double d = flat(this.getX(), this.getZ(), player);
         if (d > 7.0 && (back == null || d > flat(this.getX(), this.getZ(), back))) {
            back = player;
         }
      }
      if (back == null) {
         return false;
      }
      Vec3 look = back.getLookAngle();
      double least = 1.0E9;
      for (double[] l : Floor18Shapes.lamps()) {
         Vec3 post = this.stage.world(l[0], l[1], l[2]), way = back.position().subtract(post).multiply(1, 0, 1);
         double d = way.length(), score = d * 0.5 - (way.x * look.x + way.z * look.z) / Math.max(d, 0.1) * 3.0;
         if (d < 3.6 || d > 10.0 || score >= least || Math.hypot(post.x - this.getX(), post.z - this.getZ()) < 5.0) {
            continue;
         }
         Vec3 at = post.add(way.scale(1.5 / d));
         at = new Vec3(at.x, under(level, at.x, post.y + 0.5, at.z), at.z);
         if (Math.abs(at.y - post.y) < 1.4 && this.fits(at.add(0, 0.05, 0)) && this.wall(at.add(0, 2, 0), back.position().add(0, 1.2, 0)) == null) {
            least = score;
            this.over = at;
            this.lamp = post;
         }
      }
      if (least >= 1.0E9) {
         return false;
      }
      this.prey(back);
      return true;
   }

   /** Not on the dome: he comes down on the paving round it. */
   private Vec3 clear(Vec3 at) {
      if (this.stage == null) {
         return at;
      }
      double x = this.stage.x(at.x), z = this.stage.z(at.z) - Floor18City.SQUARE_Z, d = Math.hypot(x, z), y = Math.min(at.y, this.stage.world(0, 0, 0).y + 8.5);
      if (d < 10.0) {
         double k = d < 0.1 ? 0 : 10.0 / d;
         return this.stage.world(d < 0.1 ? 10 : x * k, 0, Floor18City.SQUARE_Z + (d < 0.1 ? 0 : z * k)).with(net.minecraft.core.Direction.Axis.Y, Math.min(y, at.y));
      }
      return new Vec3(at.x, y, at.z);
   }

   @Override
   protected void tickDeath() {
      super.tickDeath();
      if (this.deathTime == 3) {
         this.sound(SoundEvents.WOOL_FALL, 1.4F, 0.5F);
      }
      if (this.deathTime == this.dying() - 1 && !this.level().isClientSide && this.stage != null && this.stage.plan instanceof Floor18 floor) {
         floor.sits(this.stage, this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.yBodyRot);
      }
   }
}
