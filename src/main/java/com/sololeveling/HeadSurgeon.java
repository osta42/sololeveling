package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Head Surgeon, floor 10: a scalpel of his own and four arms on his back, each with one thing it does. What is hit
 * while an arm is out counts against that arm; broken, it takes its attack with it. At half health he goes to his table
 * to stitch one back on, and can be stopped. The great lamp goes out from then on, and the dome's own arms join in.
 */
public final class HeadSurgeon extends DeepBoss {
   public static final int SCALPEL = 10, SAW = 11, HOOK = 12, NEEDLE = 13, LANTERN = 14, STITCH = 15, DARK = 16;
   /** Flags: arms 0 lantern, 1 saw, 2 hook, 3 needle broken; the lamp out; the second phase. */
   public static final int LAMP_OUT = 4, SECOND = 5, JAR = 6;
   private static final int[] ARM_OF = {1, 2, 3, 0};
   private final float[] worn = new float[4];
   private int dark, lampNext = 500, ceilingNext = 160, last;
   private float stitched;
   private boolean table;
   private Vec3 aim = Vec3.ZERO;

   public HeadSurgeon(EntityType<? extends HeadSurgeon> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   /** The arm an attack is made with, or -1. */
   private static int arm(int act) {
      return act >= SAW && act <= LANTERN ? ARM_OF[act - SAW] : -1;
   }

   @Override
   protected float floorHealth() {
      return this.table ? 0.0F : this.getMaxHealth() * 0.5F;
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && this.act() != DARK;
   }

   @Override
   protected void spent(ServerLevel level) {
      this.table = true;
      this.flag(SECOND, true);
      this.stitched = 0.0F;
      Vec3 at = Vec3.atBottomCenterOf(this.home.offset(0, 0, -2));
      Fx.shards(level, this.getX(), this.getY() + 2.5, this.getZ(), 40, 0.8, 0.4, 0xE0B060);
      this.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
      this.act(STITCH);
      this.say("boss.solo_leveling.surgeon.stitch");
      this.sound(SoundEvents.SMITHING_TABLE_USE, 3.0F, 0.6F);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      float before = this.getHealth();
      boolean hurt = super.hurt(source, amount);
      float lost = before - this.getHealth();
      if (!hurt || !(this.level() instanceof ServerLevel level) || !this.isAlive()) {
         return hurt;
      }
      if (this.act() == STITCH) {
         this.stitched += lost;
         if (this.stitched >= this.getMaxHealth() * 0.05F) {
            // stopped at the table: nothing is mended
            this.say("boss.solo_leveling.surgeon.stopped");
            this.act(REEL);
            this.age = -40;
         }
         return true;
      }
      int arm = arm(this.act());
      if (arm >= 0 && !this.flag(arm)) {
         this.worn[arm] += lost;
         if (this.worn[arm] >= this.getMaxHealth() * 0.055F) {
            this.breakArm(level, arm);
         }
      }
      return true;
   }

   private void breakArm(ServerLevel level, int arm) {
      this.flag(arm, true);
      Vec3 at = this.position().add(0.0, 4.0, 0.0);
      Fx.shards(level, at.x, at.y, at.z, 50, 0.9, 0.5, 0xE0A040);
      level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 30, 0.6, 0.6, 0.6, 0.5);
      this.sound(SoundEvents.ITEM_BREAK, 3.0F, 0.5F);
      this.sound(SoundEvents.ANVIL_LAND, 1.5F, 0.7F);
      this.say("boss.solo_leveling.surgeon.arm." + arm);
      this.act(REEL);
      this.age = -26;
   }

   @Override
   protected void always(ServerLevel level) {
      if (this.act() == SLEEP) {
         ServerPlayer near = this.nearest();
         if (near != null && near.distanceToSqr(this) < 23.0 * 23.0) {
            this.act(WAKE);
            this.say("boss.solo_leveling.surgeon.wake");
            this.sound(SoundEvents.BELL_RESONATE, 3.0F, 0.5F);
         }
         return;
      }
      // the channel round the floor burns whoever falls in, and spits them out
      if (this.tickCount % 10 == 0) {
         for (ServerPlayer player : this.hunters(80.0)) {
            double x = player.getX() - this.home.getX() - 0.5, z = player.getZ() - this.home.getZ() - 0.5, d = Math.hypot(x, z);
            if (player.getY() < this.home.getY() - 1.6 && d > 18.0 && d < 32.0) {
               this.burnt(player, 0.35F);
               player.setDeltaMovement(-x / d * 0.75, 1.05, -z / d * 0.75);
               player.hurtMarked = true;
               player.fallDistance = 0.0F;
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.SCULK_SOUL, player.getX(), player.getY() + 0.5, player.getZ(), 20, 0.4, 0.4, 0.4, 0.1);
            }
         }
      }
      // nobody lures him into it
      double hx = this.getX() - this.home.getX() - 0.5, hz = this.getZ() - this.home.getZ() - 0.5, away = Math.hypot(hx, hz);
      if (away > 20.5) {
         this.setPos(this.getX() - hx / away * (away - 20.5), Math.max(this.getY(), this.home.getY()), this.getZ() - hz / away * (away - 20.5));
      }
      if (this.dark > 0 && --this.dark == 0) {
         this.flag(LAMP_OUT, false);
         this.sound(SoundEvents.COPPER_BULB_TURN_ON, 4.0F, 0.5F);
      }
      if (!this.flag(SECOND) || this.act() == STITCH) {
         return;
      }
      if (--this.ceilingNext <= 0) {
         // the dome's own arms: a shadow, then the blow
         this.ceilingNext = 110 - (int)(30 * (1.0F - this.getHealth() / this.getMaxHealth()));
         for (ServerPlayer player : this.hunters(60.0)) {
            Vec3 lead = player.position().add(player.getDeltaMovement().multiply(6.0, 0.0, 6.0));
            this.ceiling(level, lead.x, lead.z, 26);
            double a = this.random.nextDouble() * Math.PI * 2;
            this.ceiling(level, player.getX() + Math.cos(a) * 5.0, player.getZ() + Math.sin(a) * 5.0, 38);
         }
      }
      if (!this.flag(JAR) && this.getHealth() < this.getMaxHealth() * 0.25F) {
         // late in the fight one of the great jars gives way
         this.flag(JAR, true);
         BlockPos at = this.home.offset(15, 0, 0);
         HallProp hall = HallProp.near(level, HallProp.THEATRE, this.home, 4.0);
         if (hall != null) {
            hall.state(hall.state() | 1);
         }
         this.say("boss.solo_leveling.surgeon.jar");
         level.playSound(null, at, SoundEvents.GLASS_BREAK, net.minecraft.sounds.SoundSource.HOSTILE, 5.0F, 0.4F);
         for (int i = 0; i < 3; i++) {
            this.mark(at.getX() + 0.5, at.getY(), at.getZ() - 9.5 + i * 9.0, 4.6, 40, 1.0F, 0x40E090, null);
            this.patch(at.getX() + 0.5, at.getY(), at.getZ() - 9.5 + i * 9.0, 4.4, 20 * 600, true);
         }
      }
   }

   private void ceiling(ServerLevel level, double x, double z, int ticks) {
      double dx = x - this.home.getX() - 0.5, dz = z - this.home.getZ() - 0.5;
      if (dx * dx + dz * dz > 21.5 * 21.5) {
         return;
      }
      double y = this.home.getY();
      HallProp.passing(level, HallProp.STRIKE, x, y, z, ticks, ticks + 26);
      this.mark(x, y, z, 2.4, ticks, 1.1F, 0xFF5040, () -> level.playSound(null, x, y, z, SoundEvents.ANVIL_LAND, net.minecraft.sounds.SoundSource.HOSTILE, 1.6F, 0.6F));
   }

   @Override
   protected void idle(ServerLevel level) {
      ServerPlayer target = this.nearest();
      if (target == null) {
         return;
      }
      this.face(target.getX(), target.getZ(), 14.0F);
      double d = flat(this.getX(), this.getZ(), target);
      if (this.flag(SECOND) && this.dark <= 0 && --this.lampNext <= 0) {
         this.lampNext = 560;
         this.act(DARK);
         return;
      }
      if (this.gap <= 0) {
         List<Integer> can = new ArrayList<>();
         if (d < 4.6) {
            can.add(SCALPEL);
         }
         if (!this.flag(1) && d < 6.0) {
            can.add(SAW);
         }
         if (!this.flag(3) && d < 6.5) {
            can.add(NEEDLE);
         }
         if (!this.flag(2) && d > 6.0 && d < 22.0) {
            can.add(HOOK);
         }
         if (!this.flag(0) && d > 4.0) {
            can.add(LANTERN);
         }
         if (can.size() > 1) {
            can.remove(Integer.valueOf(this.last));
         }
         if (!can.isEmpty()) {
            this.last = can.get(this.random.nextInt(can.size()));
            this.aim = target.position();
            this.act(this.last);
            return;
         }
      }
      double speed = this.dark > 0 ? 1.5 : this.flag(SECOND) ? 1.2 : 1.0;
      if (d > 3.2) {
         this.getNavigation().moveTo(target, speed);
      } else {
         this.getNavigation().stop();
      }
   }

   private int after() {
      return this.dark > 0 ? 6 : this.flag(SECOND) ? 12 : 20;
   }

   @Override
   protected void playing(ServerLevel level, int act) {
      ServerPlayer target = this.nearest();
      int t = this.age;
      if (target != null && (act == SCALPEL && t < 20 || act == SAW && t < 18 || act == NEEDLE && t < 12 || act == LANTERN || act == HOOK && t < 14)) {
         this.face(target.getX(), target.getZ(), act == SCALPEL ? 9.0F : 6.0F);
         this.aim = target.position();
      }
      switch (act) {
         case WAKE -> {
            if (t == 30) {
               this.sound(SoundEvents.CHAIN_PLACE, 3.0F, 0.5F);
            }
            if (t >= 60) {
               this.done(16);
            }
         }
         case SCALPEL -> {
            if (t == 10 || t == 21) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.5F, 1.3F);
               this.swing(4.4, 130.0F, 0.75F);
               Vec3 at = this.ahead(2.6);
               Fx.slash(level, at.x, at.y + 1.6, at.z, 3, 0.5, 0xE8F0FF);
            }
            if (t >= 32) {
               this.done(this.after());
            }
         }
         case SAW -> {
            if (t == 2) {
               this.sound(SoundEvents.GRINDSTONE_USE, 3.0F, 0.6F);
            }
            if (t > 4 && t < 26 && t % 3 == 0) {
               Vec3 at = this.ahead(1.6);
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 3.6, at.z, 5, 0.5, 0.3, 0.5, 0.2);
            }
            if (t == 22) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.6F);
               this.swing(6.4, 220.0F, 1.25F);
               for (int i = -3; i <= 3; i++) {
                  double a = Math.toRadians(this.getYRot() + i * 30);
                  Fx.slash(level, this.getX() - Math.sin(a) * 4.6, this.getY() + 1.3, this.getZ() + Math.cos(a) * 4.6, 2, 0.3, 0xFFC060);
               }
            }
            if (t >= 40) {
               this.done(this.after());
            }
         }
         case HOOK -> {
            if (t == 4) {
               this.sound(SoundEvents.CHAIN_PLACE, 2.5F, 0.6F);
            }
            if (t >= 6 && t < 17 && t % 3 == 0) {
               // the line it will fly along
               for (int i = 2; i < 22; i += 2) {
                  Vec3 at = this.ahead(i);
                  Fx.motes(level, at.x, at.y + 0.3, at.z, 1, 0.05, 0.0, 0xD0D8E0);
               }
            }
            if (t == 18) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 3.0F, 0.6F);
               for (int i = 1; i < 22; i++) {
                  Vec3 at = this.ahead(i);
                  level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, at.x, at.y + 1.1, at.z, 2, 0.1, 0.1, 0.1, 0.0);
               }
               double yaw = Math.toRadians(this.getYRot()), fx = -Math.sin(yaw), fz = Math.cos(yaw);
               for (ServerPlayer player : this.hunters(24.0)) {
                  double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * fx + z * fz, side = Math.abs(x * fz - z * fx);
                  if (along > 0.0 && along < 22.0 && side < 1.3 && Math.abs(player.getY() - this.getY()) < 3.5 && player.hurt(this.damageSources().mobAttack(this), this.power(0.5F))) {
                     double pull = Math.max(0.0, along - 3.0) * 0.16;
                     player.setDeltaMovement(-fx * pull, 0.35, -fz * pull);
                     player.hurtMarked = true;
                     this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.6F);
                  }
               }
            }
            if (t >= 32) {
               // whoever was pulled in meets the scalpel
               this.last = SCALPEL;
               this.act(target != null && flat(this.getX(), this.getZ(), target) < 5.5 ? SCALPEL : REST);
               this.gap = this.after();
            }
         }
         case NEEDLE -> {
            if (t == 3) {
               this.sound(SoundEvents.BREWING_STAND_BREW, 3.0F, 0.6F);
            }
            if (t < 15 && t % 3 == 0) {
               Vec3 at = this.ahead(3.0);
               circle(level, at.x, at.y + 0.1, at.z, 1.4, 0xA050FF, 8);
               at = this.ahead(5.6);
               circle(level, at.x, at.y + 0.1, at.z, 1.4, 0xA050FF, 8);
            }
            if (t == 15) {
               this.sound(SoundEvents.TRIDENT_HIT, 2.0F, 1.4F);
               for (ServerPlayer player : this.hunters(9.0)) {
                  if (flat(this.getX(), this.getZ(), player) < 7.2 && this.off(player) < 24.0F && Math.abs(player.getY() - this.getY()) < 4.0 && this.burnt(player, 0.6F)) {
                     player.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1));
                     player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1));
                  }
               }
               Vec3 at = this.ahead(4.5);
               Fx.shards(level, at.x, at.y + 1.2, at.z, 16, 0.5, 0.3, 0xA050FF);
            }
            if (t >= 32) {
               this.done(this.after());
            }
         }
         case LANTERN -> {
            if (t == 3) {
               this.sound(SoundEvents.FIRECHARGE_USE, 2.0F, 0.5F);
            }
            if (t == 12) {
               Vec3 at = this.aim;
               this.mark(at.x, this.home.getY(), at.z, 3.0, 22, 0.8F, 0xFF9030, () -> {
                  level.sendParticles(net.minecraft.core.particles.ParticleTypes.LAVA, at.x, this.home.getY() + 0.3, at.z, 24, 1.2, 0.2, 1.2, 0.0);
                  level.playSound(null, at.x, this.home.getY(), at.z, SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.HOSTILE, 1.5F, 0.5F);
                  this.patch(at.x, this.home.getY(), at.z, 3.0, 130, false);
               });
            }
            if (t >= 36) {
               this.done(this.after());
            }
         }
         case STITCH -> {
            this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
            if (t % 14 == 0) {
               this.sound(SoundEvents.SHEEP_SHEAR, 2.0F, 0.6F);
               Fx.glyphs(level, this.getX(), this.getY() + 3.0, this.getZ(), 6, 0.8, 0.03, 0xE0B060);
            }
            if (t >= 150) {
               for (int i = 0; i < 4; i++) {
                  if (this.flag(i)) {
                     this.flag(i, false);
                     this.worn[i] = 0.0F;
                     break;
                  }
               }
               this.heal(this.getMaxHealth() * 0.06F);
               this.say("boss.solo_leveling.surgeon.stitched");
               this.lampNext = 40;
               this.done(10);
            }
         }
         case DARK -> {
            if (t == 1) {
               this.say("boss.solo_leveling.surgeon.lamp");
               HallProp hall = HallProp.near(level, HallProp.THEATRE, this.home, 4.0);
               if (hall != null) {
                  // the lamp swings
                  hall.state(hall.state() ^ 2);
               }
            }
            if (t % 12 == 0) {
               this.sound(SoundEvents.CHAIN_STEP, 4.0F, 0.4F);
            }
            if (t == 44) {
               this.flag(LAMP_OUT, true);
               this.dark = 170;
               this.sound(SoundEvents.COPPER_BULB_TURN_OFF, 4.0F, 0.4F);
               this.sound(SoundEvents.WARDEN_NEARBY_CLOSER, 2.0F, 0.6F);
               this.done(8);
            }
         }
         default -> this.done(10);
      }
   }
}
