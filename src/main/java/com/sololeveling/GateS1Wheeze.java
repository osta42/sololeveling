package com.sololeveling;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A hand bellows as high as a hunter. It blows the others hot, and hunters over edges; any blow takes its breath away. */
public final class GateS1Wheeze extends GateS1Thing {
   public static final int STOKE = FIRST, GUST = FIRST + 1;
   private static final int FULL = 30, BLOWS = 22;
   private long stokes, gusts;
   private GateS1Thing friend;

   public GateS1Wheeze(EntityType<? extends GateS1Wheeze> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "wheeze";
   }

   @Override
   protected int dying() {
      return 40;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      long now = level.getGameTime();
      GateS1Thing other = this.friend(20.0, m -> !(m instanceof GateS1Wheeze));
      if (distance < 9.0 && this.tickCount % 10 == 0) {
         // behind another, or simply away
         Vec3 from = other != null ? other.position() : this.position(), away = from.subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(5.0).add(from);
         if (this.ground(away.x, away.z)) {
            this.getNavigation().moveTo(away.x, away.y, away.z, 1.1);
         }
      } else if (distance > 14.0) {
         this.stalk(hunter, 13.0, 1.0);
      } else if (this.getNavigation().isDone()) {
         this.face(hunter.getX(), hunter.getZ(), 6.0F);
      }
      if (this.gap > 0) {
         return;
      }
      if (now > this.stokes) {
         this.friend = this.friend(14.0, m -> !(m instanceof GateS1Wheeze) && !m.hot() && m.act() != QUENCHED);
         if (this.friend != null) {
            this.stokes = now + 180;
            this.act(STOKE);
            return;
         }
      }
      if (now > this.gusts && distance < 11.0 && this.hasLineOfSight(hunter) && this.fairGust(hunter)) {
         this.gusts = now + 140;
         this.act(GUST);
      }
   }

   /** Not over an edge, unless the hunter has chosen to stand at one. */
   private boolean fairGust(ServerPlayer hunter) {
      Vec3 way = hunter.position().subtract(this.position()).multiply(1, 0, 1).normalize(), near = hunter.position().add(way.scale(3.0)), far = hunter.position().add(way.scale(8.0));
      return !this.ground(near.x, near.z) || this.ground(far.x, far.z);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      if (this.age == 1) {
         this.sound(SoundEvents.BREEZE_INHALE, 1.2F, act == STOKE ? 0.8F : 1.1F);
      }
      if (act == STOKE) {
         if (this.friend == null || !this.friend.isAlive()) {
            this.done(40);
            return;
         }
         this.face(this.friend.getX(), this.friend.getZ(), 10.0F);
         if (this.age % 2 == 0 && this.age < FULL) {
            Vec3 a = this.ahead(1.4).add(0, 1.0, 0), b = this.friend.position().add(0, this.friend.getBbHeight() * 0.6, 0), p = a.lerp(b, this.age / (double)FULL);
            level.sendParticles(ParticleTypes.SMALL_FLAME, p.x, p.y, p.z, 2, 0.05, 0.05, 0.05, 0.0);
         }
         if (this.age == FULL) {
            this.friend.stoke(160);
            this.sound(SoundEvents.BREEZE_SHOOT, 1.0F, 0.6F);
         }
         if (this.age >= FULL + 14) {
            this.done(30);
         }
         return;
      }
      ServerPlayer hunter = this.nearest();
      if (hunter != null && this.age < BLOWS - 5) {
         this.face(hunter.getX(), hunter.getZ(), 6.0F);
      }
      if (this.age < BLOWS && this.age % 3 == 1) {
         lane(level, this.position(), this.getYRot(), 12.0, 1.5, PALE);
      }
      if (this.age == BLOWS) {
         this.sound(SoundEvents.BREEZE_SHOOT, 1.6F, 0.7F);
         Vec3 to = this.ahead(1.0).subtract(this.position());
         for (int i = 1; i < 12; i++) {
            Vec3 p = this.ahead(i);
            level.sendParticles(ParticleTypes.CLOUD, p.x, p.y + 0.8, p.z, 3, 0.7, 0.4, 0.7, 0.02);
         }
         for (ServerPlayer player : this.hunters(16.0)) {
            if (inLane(player, this.position(), this.getYRot(), 12.0, 1.5) && this.hasLineOfSight(player) && this.burnt(player, 0.4F)) {
               // along the lane, not away from the middle of it
               Fight.throwBack(player, player.getX() - to.x, player.getZ() - to.z, 7.0, 0.36);
            }
         }
      }
      if (this.age >= BLOWS + 16) {
         this.done(40);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      boolean landed = super.hurt(source, amount);
      if (landed && !this.level().isClientSide && this.isAlive() && (this.act() == STOKE && this.age < FULL || this.act() == GUST && this.age < BLOWS)) {
         this.sound(SoundEvents.BREEZE_IDLE_AIR, 1.6F, 0.5F);
         this.done(50);
      }
      return landed;
   }

   /** Its last breath is a long one. */
   @Override
   public void die(DamageSource source) {
      super.die(source);
      if (this.level() instanceof ServerLevel level) {
         this.sound(SoundEvents.BREEZE_IDLE_AIR, 2.0F, 0.5F);
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1.0, this.getZ(), 40, 1.6, 0.4, 1.6, 0.1);
         for (GateS1Thing other : level.getEntitiesOfClass(GateS1Thing.class, this.getBoundingBox().inflate(5.0), m -> m != this && m.isAlive() && !m.elite() && !m.asleep())) {
            Vec3 away = other.position().subtract(this.position()).multiply(1, 0, 1);
            if (away.lengthSqr() > 0.01) {
               Fight.fling(other, other.position().add(away.normalize().scale(4.0)), 0.5);
            }
         }
      }
   }
}
