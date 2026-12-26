package com.sololeveling;

import java.util.List;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What all courtiers of the Amber Court share: honey holds them as it holds hunters, and what is stuck is struck a quarter harder. */
public abstract class GateB1Courtier extends FloorMob {
   /** Warnings are red with a white ring where the blow is full: everything else here is gold. */
   static final int RED = 0xFF3B1E, WHITE = 0xFFF4E8, GOLD = 0xFFCF70;
   /** Off balance, for its art: a parried or spent creature stands open. */
   public static final int OPEN = 40;
   /** The art's flag for one that comes down out of a cell of the wall. */
   static final int DROPS = 0;
   private int stuck, open;
   /** A hunter has parried it since it last looked. */
   protected boolean parried;

   GateB1Courtier(EntityType<? extends GateB1Courtier> type, Level level) {
      super(type, level);
   }

   GateB1Courtier(EntityType<? extends GateB1Courtier> type, Level level, BossEvent.BossBarColor bar) {
      super(type, level, bar);
   }

   /** It looks where it was turned, at once: a body that lags behind the head would miss what it swings at. */
   @Override
   protected BodyRotationControl createBodyControl() {
      return new BodyRotationControl(this) {
         @Override
         public void clientTick() {
            GateB1Courtier.this.yBodyRot = GateB1Courtier.this.getYRot();
            GateB1Courtier.this.yHeadRot = GateB1Courtier.this.getYRot();
         }
      };
   }

   /** The fight it is in, or null for one that was put down by a command. */
   protected GateB1Fight court() {
      return this.stage instanceof GateStage gate ? GateB1Fight.of(gate) : null;
   }

   protected boolean honeyed() {
      GateB1Fight court = this.court();
      return court != null && court.honey.in(this);
   }

   /** Splashed: it cannot lift its feet. */
   void stick(int ticks) {
      this.stuck = Math.max(this.stuck, ticks);
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.stuck > 0) {
         this.stuck--;
         this.getNavigation().stop();
         this.setDeltaMovement(0, Math.min(0, this.getDeltaMovement().y), 0);
         if (this.stuck % 6 == 0) {
            level.sendParticles(ParticleTypes.FALLING_HONEY, this.getX(), this.getY() + 0.5, this.getZ(), 4, 0.4, 0.2, 0.4, 0);
         }
      }
   }

   @Override
   protected void parried(ServerPlayer player) {
      super.parried(player);
      this.parried = true;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (!this.level().isClientSide && source.getEntity() instanceof ServerPlayer) {
         amount *= this.takes(source);
      }
      return super.hurt(source, amount);
   }

   /** How much of a hunter's blow gets through. */
   protected float takes(DamageSource source) {
      return this.honeyed() ? 1.25F : 1.0F;
   }

   /** Stands open for so many ticks. */
   protected void opened(int ticks) {
      this.parried = false;
      this.open = ticks;
      this.act(OPEN);
   }

   /** One tick of standing open; true while it does. */
   protected boolean standing(int act) {
      if (act != OPEN) {
         return false;
      }
      this.getNavigation().stop();
      if (this.age >= this.open) {
         this.done(12);
      }
      return true;
   }

   protected void turn(ServerPlayer hunter, float speed) {
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), speed);
      }
   }

   protected static void dust(ServerLevel level, Vec3 at, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), at.x, at.y, at.z, 1, 0, 0, 0, 0);
   }

   /** Warns of a ring as the marks do, and shows the half of it where the blow is full. */
   protected void warned(double x, double y, double z, double radius, int ticks, float power, Runnable then) {
      this.mark(x, y, z, radius, ticks, power, RED, then);
      if (this.level() instanceof ServerLevel level) {
         circle(level, x, y + 0.16, z, radius * WIDER * 0.5, WHITE, 12);
         if (this.stage != null) {
            this.stage.after(Math.max(1, ticks / 2), () -> circle(level, x, y + 0.16, z, radius * WIDER * 0.5, WHITE, 12));
         }
      }
   }

   /** Two red edges and a white line between: something will come along here. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.8; t <= length; t += 0.8) {
         for (int side = -1; side <= 1; side++) {
            dust(level, new Vec3(from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side), side == 0 ? WHITE : RED, side == 0 ? 0.8F : 1.3F);
         }
      }
   }

   /** Red light run round what is about to strike: for blows with no ring on the floor. */
   protected void flash(ServerLevel level, Vec3 at) {
      Fx.shards(level, at.x, at.y, at.z, 5, 0.1, 0.12, WHITE);
      this.sound(SoundEvents.AMETHYST_BLOCK_HIT, 0.9F, 1.9F);
   }

   /** Creatures of the court near this place. */
   protected List<GateB1Courtier> friends(double reach) {
      return this.level().getEntitiesOfClass(GateB1Courtier.class, this.getBoundingBox().inflate(reach), m -> m != this && m.isAlive() && !m.asleep());
   }

   /** Goes to a place on its feet. */
   protected void walk(Vec3 to, double speed) {
      if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
         this.getNavigation().moveTo(to.x, to.y, to.z, speed);
      }
   }
}
