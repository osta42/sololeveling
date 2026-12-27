package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The parish: the Chorister, who sings spores down the wind, and the Sexton, who digs. */
public final class GateD3Folk {
   private GateD3Folk() {
   }

   /** What both share: they look where they were turned, take turns, stand open once parried, and sneeze. */
   public abstract static class One extends FloorMob {
      public static final int OPEN = 40;
      private int open;
      protected boolean parried;

      One(EntityType<? extends One> type, Level level) {
         super(type, level);
      }

      @Override
      protected BodyRotationControl createBodyControl() {
         return new BodyRotationControl(this) {
            @Override
            public void clientTick() {
               One.this.yBodyRot = One.this.getYRot();
               One.this.yHeadRot = One.this.getYRot();
            }
         };
      }

      protected boolean may() {
         GateD3Service service = GateD3Service.of(this.stage);
         return this.gap <= 0 && (service == null || service.turn());
      }

      @Override
      protected void parried(ServerPlayer player) {
         super.parried(player);
         this.parried = true;
      }

      @Override
      protected void woken(ServerLevel level) {
         this.sound(SoundEvents.FUNGUS_BREAK, 1.4F, 0.7F);
      }

      /** Golden spores: nobody here can stand them. */
      void sneezes() {
         if (this.act() != SLEEP && this.act() != WAKE) {
            this.opened(46);
         } else {
            this.rouse();
         }
      }

      protected void opened(int ticks) {
         this.parried = false;
         this.open = ticks;
         this.clearFloor();
         this.act(OPEN);
      }

      protected boolean standing(int act) {
         if (act != OPEN) {
            return false;
         }
         this.getNavigation().stop();
         if (this.age >= this.open) {
            this.done(14);
         }
         return true;
      }

      protected void turn(ServerPlayer hunter, float speed) {
         if (hunter != null) {
            this.face(hunter.getX(), hunter.getZ(), speed);
         }
      }

      protected void glint(ServerLevel level, double up) {
         Fx.shards(level, this.ahead(0.8).x, this.getY() + up, this.ahead(0.8).z, 5, 0.1, 0.12, GateD3Service.WHITE);
         this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.8F);
      }

      protected boolean ground(Vec3 at) {
         net.minecraft.core.BlockPos p = net.minecraft.core.BlockPos.containing(at);
         Level level = this.level();
         return !level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty() && level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty();
      }
   }

   // ---------------------------------------------------------------- the Chorister

   /** Sings, and what it sings can be seen: a cloud that goes with the wind. It wants to stand upwind of its hunter. */
   public static final class Chorister extends One {
      public static final int SING = FIRST, BOOK = FIRST + 1;
      private long sang;

      public Chorister(EntityType<? extends Chorister> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "chorister";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance < 2.4 && this.may()) {
            this.act(BOOK);
            return;
         }
         GateD3Service service = GateD3Service.of(this.stage);
         if (service == null) {
            this.stalk(hunter, 1.8, 1.0);
            return;
         }
         if (level.getGameTime() > this.sang && distance < 9 && this.may()) {
            this.sang = level.getGameTime() + 150;
            this.act(SING);
            return;
         }
         // where its song would carry to the hunter; if that is no place to stand, straight on
         if (distance > 2.4 && level.getGameTime() + 60 > this.sang && this.gap > 0) {
            if (this.tickCount % 10 == 0 || this.getNavigation().isDone()) {
               double side = this.getId() % 2 == 0 ? 0.5 : -0.5;
               Vec3 to = new Vec3(hunter.getX() - service.wx() * 4.5 + service.wz() * side * 3, hunter.getY(), hunter.getZ() - service.wz() * 4.5 - service.wx() * side * 3);
               if (this.ground(to)) {
                  this.getNavigation().moveTo(to.x, to.y, to.z, 1.0);
               } else {
                  this.stalk(hunter, 3.5, 1.0);
               }
            }
         } else {
            this.stalk(hunter, 1.8, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         GateD3Service service = GateD3Service.of(this.stage);
         if (act == SING) {
            double wx = service == null ? 0 : service.wx(), wz = service == null ? 1 : service.wz();
            if (this.age < 20) {
               this.face(this.getX() + wx * 4, this.getZ() + wz * 4, 16);
            }
            if (this.age == 1) {
               this.sound(SoundEvents.BREEZE_INHALE, 1.0F, 1.4F);
            }
            if (this.age == 6 || this.age == 13 || this.age == 20) {
               GateD3Service.lane(level, this.position(), GateD3Service.yaw(wx, wz), 7.5, GateD3Service.CLOUD, GateD3Service.PINK);
            }
            if (this.age == 24 || this.age == 34) {
               this.sound(SoundEvents.NOTE_BLOCK_FLUTE.value(), 1.6F, this.age == 24 ? 0.8F : 1.0F);
               if (service != null) {
                  double far = this.age == 24 ? 1.0 : 1.8;
                  service.cloud(this.stage.x(this.getX()) + wx * far, this.stage.z(this.getZ()) + wz * far);
               }
            }
            if (this.age >= 52) {
               this.done(26);
            }
         } else if (act == BOOK) {
            if (this.age < 9) {
               this.turn(hunter, 22);
            }
            if (this.age == 7) {
               this.glint(level, 1.2);
            }
            if (this.age == 13) {
               this.lunge(0.35, 0.05);
               this.sound(SoundEvents.BOOK_PUT, 1.6F, 0.7F);
               this.swing(2.3, 90, 0.7F);
            }
            if (this.parried) {
               this.opened(32);
            } else if (this.age >= 32) {
               this.done(28);
            }
         } else {
            this.done(10);
         }
      }
   }

   // ---------------------------------------------------------------- the Sexton

   /** Digs graves and does not much mind for whom. */
   public static final class Sexton extends One {
      public static final int SPADE = FIRST, DIG = FIRST + 1;
      private long dug;

      public Sexton(EntityType<? extends Sexton> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "sexton";
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (distance > 4 && distance < 11 && level.getGameTime() > this.dug && this.may()) {
            this.dug = level.getGameTime() + 130;
            this.act(DIG);
         } else if (distance < 3.2 && this.may()) {
            this.act(SPADE);
         } else {
            this.stalk(hunter, 2.6, 1.0);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         if (this.standing(act)) {
            return;
         }
         if (this.age == 1) {
            this.parried = false;
         }
         ServerPlayer hunter = this.nearest();
         if (act == SPADE) {
            if (this.age < 12) {
               this.turn(hunter, 16);
            }
            if (this.age == 8 || this.age == 13) {
               GateD3Service.lane(level, this.position(), this.getYRot(), 3.6, 0.9, GateD3Service.PINK);
            }
            if (this.age == 13) {
               this.glint(level, 2.2);
            }
            if (this.age == 19) {
               this.sound(SoundEvents.SHOVEL_FLATTEN, 1.8F, 0.6F);
               this.swing(3.4, 60, 1.1F);
               Vec3 at = this.ahead(2.8);
               Fx.shards(level, at.x, at.y + 0.2, at.z, 14, 0.5, 0.3, 0x6A5038);
            }
            if (this.parried) {
               this.opened(40);
            } else if (this.age >= 52) {
               // the blade is in the ground
               this.done(22);
            }
         } else if (act == DIG) {
            if (this.age < 8) {
               this.turn(hunter, 16);
            }
            if (this.age == 9) {
               this.sound(SoundEvents.ROOTED_DIRT_BREAK, 1.8F, 0.6F);
               if (hunter != null && this.stage != null) {
                  Vec3 at = hunter.position();
                  double dx = at.x - this.getX(), dz = at.z - this.getZ(), far = Math.hypot(dx, dz);
                  this.stage.prop("thread", this.stage.x(this.getX()), this.stage.y(this.getY()), this.stage.z(this.getZ()), GateD3Service.yaw(dx, dz), Math.clamp((int)Math.round(far), 1, GateD3Shapes.KNOTS)).passing(70);
                  this.stage.prop("ring", this.stage.x(at.x), this.stage.y(at.y), this.stage.z(at.z), 0, 19).passing(60);
                  this.markExactly(at.x, at.y, at.z, 1.9, 30, 1.0F, GateD3Service.PINK, () -> this.sound(SoundEvents.FUNGUS_BREAK, 2.0F, 0.5F));
               }
            }
            if (this.age >= 58) {
               this.done(26);
            }
         } else {
            this.done(10);
         }
      }
   }
}
