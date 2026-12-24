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
   public static final int CROOK = FIRST, LAMP = FIRST + 1, WELL = FIRST + 2, ROUNDS = FIRST + 3, SLACK = FIRST + 4, GUARD = FIRST + 5;
   private static final ResourceLocation LIGHTER = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "f18_lighter");
   private final Set<Integer> rung = new HashSet<>();
   private long well, rounds;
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
      this.stalk(hunter, 3.6, 1.0);
      long now = level.getGameTime();
      if (this.tickCount % 26 == 0 && this.walkAnimation.speed() > 0.1F) {
         this.sound(SoundEvents.WOOL_STEP, 0.8F, 0.5F);
      }
      if (this.gap > 0) {
         return;
      }
      if (now >= this.rounds && this.getHealth() < this.getMaxHealth() * 0.9F && distance < 20.0) {
         this.act(ROUNDS);
      } else if (now >= this.well && distance < 12.0) {
         this.act(WELL);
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
               this.strike(2.0, 5.5, 160.0F, 1.6F, -2.0, 4.6, true);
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
               this.mark(x, y, z, 2.4, 24, 1.8F, ORANGE, () -> {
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
                     lift(player);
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
               this.mark(this.over.x, this.over.y, this.over.z, 3.2, 24, 2.4F, ORANGE, () -> {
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
