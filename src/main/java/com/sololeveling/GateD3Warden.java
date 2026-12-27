package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Churchwarden: takes the service where the pack's Warped Fungussus is not there to. Everything it does goes with the wind, or under the grass. */
public final class GateD3Warden extends GateLord {
   public static final int CROOK = FIRST, BREATH = FIRST + 1, RING = FIRST + 2, THREADS = FIRST + 3, OPEN = 40;
   private boolean parried;
   private int open, last;
   private long breath, ring;

   public GateD3Warden(EntityType<? extends GateD3Warden> type, Level level) {
      super(type, level, BossEvent.BossBarColor.GREEN);
   }

   @Override
   public String shape() {
      return "churchwarden";
   }

   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateD3Warden.this.yBodyRot = GateD3Warden.this.getYRot();
            GateD3Warden.this.yHeadRot = GateD3Warden.this.getYRot();
         }
      };
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   private void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      this.clearFloor();
      this.act(OPEN);
   }

   /** Half its health is gone: it draws itself up, as soon as what it is doing is done. False if it cannot yet. */
   boolean halfway() {
      if (this.act() != REST && this.act() != OPEN) {
         return this.act() == TURN;
      }
      this.act(TURN);
      return true;
   }

   /** Golden spores have got into its gills. */
   void caught(float share) {
      if (this.act() == TURN || this.act() == WAKE || !this.isAlive()) {
         return;
      }
      this.roomHurt(this.getMaxHealth() * share);
      if (this.isAlive() && this.act() != TURN) {
         this.opened(60);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, !this.level().isClientSide && this.act() == OPEN && source.getEntity() instanceof ServerPlayer ? amount * 1.25F : amount);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0) {
         long now = level.getGameTime();
         GateD3Service service = GateD3Service.of(this.stage);
         double dx = hunter.getX() - this.getX(), dz = hunter.getZ() - this.getZ();
         // it breathes at whoever stands downwind of it
         if (service != null && now > this.breath && distance < 13 && (dx * service.wx() + dz * service.wz()) > 0.6 * distance) {
            this.breath = now + 200;
            this.act(BREATH);
            return;
         }
         if (now > this.ring && distance > 3) {
            this.ring = now + 240;
            this.act(RING);
            return;
         }
         if (distance < 4.6) {
            this.last = CROOK;
            this.act(CROOK);
            return;
         }
         if (distance < 11 && this.last != THREADS) {
            this.last = THREADS;
            this.act(THREADS);
            return;
         }
      }
      if (distance < 5) {
         this.last = 0;
      }
      this.stalk(hunter, this.gap > 14 ? 5.0 : 3.2, 1.0);
      if (this.tickCount % 90 == 0) {
         this.last = 0;
      }
   }

   private void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      GateD3Service service = GateD3Service.of(this.stage);
      if (this.age == 1) {
         this.parried = false;
      }
      switch (act) {
         case OPEN -> {
            this.getNavigation().stop();
            if (this.age >= this.open) {
               this.done(12);
            }
         }
         case CROOK -> {
            if (this.age < 16) {
               this.turn(hunter, 12);
            }
            if (this.age == 15) {
               Vec3 at = this.ahead(1.3);
               Fx.shards(level, at.x, this.getY() + 2.4, at.z, 8, 0.15, 0.15, GateD3Service.WHITE);
               this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 1.4F, 1.5F);
            }
            if (this.age == 21) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.8F, 0.5F);
               Vec3 at = this.ahead(2.2);
               Fx.slash(level, at.x, this.getY() + 1.3, at.z, 2, 0.4, GateD3Service.PINK);
               this.swing(4.4, 200, 1.0F);
            }
            if (this.parried) {
               this.opened(44);
            } else if (this.age >= 54) {
               this.done(24);
            }
         }
         case BREATH -> {
            double wx = service == null ? 0 : service.wx(), wz = service == null ? 1 : service.wz();
            if (this.age < 24) {
               this.face(this.getX() + wx * 5, this.getZ() + wz * 5, 14);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.BREEZE_INHALE, 2.4F, 0.5F);
               if (service != null) {
                  service.bank(this.stage.x(this.getX()) + wx, this.stage.z(this.getZ()) + wz, 13);
               }
            }
            if (this.age >= 86) {
               // it has no breath left, and gets it back
               this.done(26);
            }
         }
         case RING -> {
            if (this.age < 14) {
               this.turn(hunter, 10);
            }
            if (this.age == 14) {
               this.sound(SoundEvents.EVOKER_PREPARE_ATTACK, 1.6F, 0.7F);
               for (ServerPlayer one : this.hunters(24)) {
                  Vec3 at = one.position();
                  this.stage.prop("ring", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), 0, 29).passing(66);
                  this.markExactly(at.x, at.y, at.z, 2.9, 32, 1.2F, GateD3Service.PINK, () -> {
                     this.stage.prop("burst", this.stage.x(at.x), this.stage.y(at.y) + 0.8, this.stage.z(at.z), 0, 0).passing(30);
                     this.sound(SoundEvents.FUNGUS_BREAK, 2.4F, 0.4F);
                  });
               }
            }
            if (this.age >= 62) {
               this.done(24);
            }
         }
         case THREADS -> {
            if (this.age < 16) {
               this.turn(hunter, 10);
            }
            if (this.age == 17) {
               this.sound(SoundEvents.ROOTED_DIRT_BREAK, 2.4F, 0.5F);
               this.stage.prop("thread", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), this.getYRot(), GateD3Shapes.KNOTS).passing(80);
            }
            if (this.age == 17 || this.age == 24 || this.age == 31) {
               GateD3Service.lane(level, this.position(), this.getYRot(), 12, 1.1, GateD3Service.PINK);
            }
            if (this.age == 37) {
               this.sound(SoundEvents.EVOKER_FANGS_ATTACK, 2.0F, 0.6F);
               double a = Math.toRadians(this.getYRot()), dx = -Math.sin(a), dz = Math.cos(a);
               for (ServerPlayer one : this.hunters(15)) {
                  double px = one.getX() - this.getX(), pz = one.getZ() - this.getZ(), along = px * dx + pz * dz, across = Math.abs(px * dz - pz * dx);
                  if (along > 0 && along < 12.2 && across < 1.35 && Math.abs(one.getY() - this.getY()) < 1.8 && this.burnt(one, 1.1F)) {
                     Fight.throwBack(one, one.getX() - dx, one.getZ() - dz, 1.5, 0.6);
                  }
               }
            }
            if (this.age >= 74) {
               // the crook is fast in the ground
               this.done(22);
            }
         }
         default -> this.done(10);
      }
   }

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.clearFloor();
         this.sound(SoundEvents.FUNGUS_BREAK, 3.0F, 0.4F);
      }
      if (this.age == 24) {
         this.sound(SoundEvents.WARDEN_ROAR, 1.4F, 1.5F);
         Fx.ring(level, this.getX(), this.getY() + 0.4, this.getZ(), GateD3Service.GREEN);
         for (ServerPlayer one : this.hunters(6)) {
            Fight.throwBack(one, this.getX(), this.getZ(), 4, 0.35);
         }
      }
   }
}
