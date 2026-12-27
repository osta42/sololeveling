package com.sololeveling;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** A Flashhorn (docs/gates/d4-glass-dunes.md, section 4): an oryx that carries two lightning rods and has got used to it. */
public final class GateD4Oryx extends FloorMob {
   public static final int CHARGE = FIRST, CALL = FIRST + 1, SITS = FIRST + 2;
   /** Ticks: it scrapes, it runs, all of it; the first bolt falls so many after the call, each next so many later; all of it; on its knees. */
   public static final int SCRAPES = 20, RUNS = 12, CHARGE_ENDS = 56, FALLS = 28, EACH = 6, CALL_ENDS = 58, SITS_ENDS = 44;
   public static final double FAR = 9.0, HALF = 1.1, ROUND = 1.8;
   private Vec3 along = Vec3.ZERO;
   private boolean hit;

   public GateD4Oryx(EntityType<? extends GateD4Oryx> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "oryx";
   }

   @Override
   public AABB getBoundingBoxForCulling() {
      return super.getBoundingBoxForCulling().inflate(10.0, 3.0, 10.0);
   }

   @Override
   protected int waking() {
      return 26;
   }

   @Override
   protected double throwing() {
      return 5.0;
   }

   @Override
   protected boolean canReel() {
      return !(this.act() == CHARGE && this.age > SCRAPES - 4) && super.canReel();
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.GOAT_SCREAMING_PREPARE_RAM, 1.6F, 0.5F);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.act() == REST && this.tickCount % 9 == 0 && this.getDeltaMovement().horizontalDistanceSqr() > 0.003) {
         this.sound(SoundEvents.GLASS_STEP, 1.0F, 0.6F);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.stalk(hunter, 6.5, 1.0);
      if (this.gap > 0 || Math.abs(hunter.getY() - this.getY()) > 2.0) {
         return;
      }
      if (distance < FAR - 1.0 && this.off(hunter) < 40.0F && this.random.nextInt(5) < 3) {
         this.act(CHARGE);
      } else if (distance < 18.0) {
         this.act(CALL);
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.setDeltaMovement(Vec3.ZERO);
      this.sound(SoundEvents.GOAT_HORN_BREAK, 1.8F, 0.7F);
      this.act(SITS);
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      this.getNavigation().stop();
      switch (act) {
         case CHARGE -> this.charge(hunter);
         case CALL -> this.calls(hunter);
         default -> {
            if (this.age >= SITS_ENDS) {
               this.done(16);
            }
         }
      }
   }

   private void charge(ServerPlayer hunter) {
      if (this.age == 1) {
         this.hit = false;
         this.sound(SoundEvents.GOAT_SCREAMING_PREPARE_RAM, 1.4F, 0.7F);
      }
      if (this.age == 5 || this.age == 12) {
         this.sound(SoundEvents.GLASS_HIT, 1.6F, 0.6F);
      }
      if (this.age < SCRAPES - 5 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 11.0F);
      }
      if (this.age == SCRAPES) {
         this.along = this.ahead(1.0).subtract(this.position());
         this.sound(SoundEvents.GOAT_RAM_IMPACT, 1.4F, 0.6F);
      }
      if (this.age >= SCRAPES && this.age < SCRAPES + RUNS) {
         this.setDeltaMovement(this.along.x * FAR / RUNS, this.getDeltaMovement().y, this.along.z * FAR / RUNS);
         if (!this.hit) {
            Vec3 at = this.ahead(0.9);
            for (ServerPlayer one : this.hunters(4.0)) {
               if (Math.hypot(one.getX() - at.x, one.getZ() - at.z) < HALF + 0.4 && Math.abs(one.getY() - this.getY()) < 2.0) {
                  this.hit = true;
                  if (Fight.hurt(one, this.damageSources().mobAttack(this), this.power(1.0F))) {
                     Fight.throwBack(one, one.getX() - this.along.x, one.getZ() - this.along.z, 4.5, 0.4);
                  }
                  if (this.act() != CHARGE) {
                     return;
                  }
               }
            }
         }
      }
      if (this.age >= CHARGE_ENDS) {
         this.done(26 + this.random.nextInt(20));
      }
   }

   private void calls(ServerPlayer hunter) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 6.0F);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.BEACON_ACTIVATE, 1.6F, 1.6F);
      }
      if (this.age == 3 && this.stage != null) {
         List<ServerPlayer> hunters = this.hunters(26.0);
         for (int i = 0; i < 3; i++) {
            double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), a = this.random.nextDouble() * Math.PI * 2, r = i == 0 && !hunters.isEmpty() ? 0.0 : 2.6 + 2.4 * this.random.nextDouble();
            if (!hunters.isEmpty()) {
               ServerPlayer one = hunters.get(i % hunters.size());
               x = this.stage.x(one.getX());
               z = this.stage.z(one.getZ());
            }
            bolt(this, x + Math.sin(a) * r, z + Math.cos(a) * r, ROUND, FALLS - 3 + i * EACH, 0.75F);
         }
      }
      if (this.age >= CALL_ENDS) {
         this.done(40 + this.random.nextInt(30));
      }
   }

   /** Lightning, after so many ticks: it hurts, and where the floor is open it makes glass. */
   static void bolt(FloorMob by, double x, double z, double wide, int ticks, float share) {
      FloorStage stage = by.stage;
      stage.prop("ring", x, 0, z, 0, (int)Math.round(wide * 10) + ticks * 1000).passing(ticks);
      stage.prop("strike", x, 0, z, by.getRandom().nextInt(360), ticks).passing(ticks + 9);
      stage.after(ticks, () -> {
         if (by.isRemoved() || !by.isAlive() || !(by.level() instanceof ServerLevel level) || stage instanceof GateStage gate && gate.won) {
            return;
         }
         Vec3 at = stage.world(x, 0, z);
         level.playSound(null, at.x, at.y, at.z, SoundEvents.TRIDENT_THUNDER.value(), SoundSource.HOSTILE, 1.4F, 1.5F);
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 0.2, at.z, 40, wide * 0.5, 0.2, wide * 0.5, 0.3);
         for (ServerPlayer one : by.hunters(60.0)) {
            if (flat(at.x, at.z, one) <= wide + 0.3 && Math.abs(one.getY() - at.y) < 3.0 && by.burnt(one, share)) {
               Fight.throwBack(one, at.x, at.z, 2.0, 0.3);
            }
         }
         if (stage instanceof GateStage gate) {
            GateD4Floor.of(gate).mend(gate, x, z, wide);
         }
      });
   }
}
