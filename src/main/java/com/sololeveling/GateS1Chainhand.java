package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The chain that lifts things, knotted into something with long arms. It strikes from afar, hooks hunters to it, climbs what hangs there and lets go over somebody. */
public final class GateS1Chainhand extends GateS1Thing {
   public static final int LASH = FIRST, HOOK = FIRST + 1, LET_GO = FIRST + 2;
   private static final int CLIMB = 18, HANG = 50, WARN = 28;
   private long hook, climb;
   private Vec3 over;
   private boolean fell;

   public GateS1Chainhand(EntityType<? extends GateS1Chainhand> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "chainhand";
   }

   @Override
   protected boolean elite() {
      return true;
   }

   @Override
   protected int waking() {
      return 34;
   }

   @Override
   protected int dying() {
      return 60;
   }

   @Override
   protected void woken(ServerLevel level) {
      super.woken(level);
      this.links(8, 1.4F);
   }

   /** Of two, the second gets up when the first is half gone. */
   @Override
   protected boolean ready() {
      if (this.stage == null) {
         return true;
      }
      for (FloorMob other : this.stage.group(this.group())) {
         if (other instanceof GateS1Chainhand one && one != this && one.getHealth() > one.getMaxHealth() * 0.5F && (!one.asleep() || one.getId() < this.getId())) {
            return false;
         }
      }
      return true;
   }

   /** Links that run through a ring. */
   private void links(int count, float pitch) {
      if (this.stage != null) {
         for (int i = 0; i < count; i++) {
            float at = pitch + i * 0.03F;
            this.stage.after(1 + i * 2, () -> this.sound(SoundEvents.CHAIN_PLACE, 0.9F, at));
         }
      }
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.act() != LET_GO && this.isNoGravity()) {
         this.setNoGravity(false);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      long now = level.getGameTime();
      if (this.gap > 0) {
         this.round(hunter, 7.0, 1.0);
         return;
      }
      if (now > this.climb && distance < 16.0 && ground(level, hunter.getX(), hunter.getY(), hunter.getZ())) {
         this.climb = now + 280;
         this.act(LET_GO);
      } else if (now > this.hook && distance > 5.0 && distance < 13.0 && this.hasLineOfSight(hunter) && Math.abs(hunter.getY() - this.getY()) < 2.5) {
         this.hook = now + 180;
         this.act(HOOK);
      } else if (distance < 6.0 && Math.abs(hunter.getY() - this.getY()) < 2.5) {
         this.act(LASH);
      } else {
         this.stalk(hunter, 5.0, 1.1);
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case LASH -> {
            if (hunter != null && this.age < 11) {
               this.face(hunter.getX(), hunter.getZ(), 10.0F);
            }
            if (this.age == 2) {
               this.links(4, 1.0F);
            }
            if (this.age == 16) {
               this.sound(SoundEvents.CHAIN_HIT, 1.6F, 0.5F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 0.5F);
               for (ServerPlayer player : this.hunters(10.0)) {
                  double d = flat(this.getX(), this.getZ(), player);
                  // inside its reach there is nothing but slack chain
                  if (d > 2.5 && d <= 6.4 && this.off(player) <= 60.0F && Math.abs(player.getY() - this.getY()) < 3.0) {
                     this.blow(player, 0.8F, 4.0, Wounds.Kind.BLEED);
                  }
               }
            }
            if (this.act() == LASH && this.age >= 30) {
               this.done(40);
            }
         }
         case HOOK -> this.hooking(level, hunter);
         case LET_GO -> this.above(level, hunter);
         default -> this.done(20);
      }
   }

   private void hooking(ServerLevel level, ServerPlayer hunter) {
      if (hunter != null && this.age < 19) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age < 24) {
         if (this.age % 8 == 1) {
            this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.7F);
         }
         if (this.age % 3 == 1) {
            lane(level, this.position(), this.getYRot(), 14.0, 0.8, PALE);
         }
         return;
      }
      if (this.age == 24) {
         this.sound(SoundEvents.CHAIN_FALL, 1.6F, 0.8F);
         ServerPlayer first = null;
         for (ServerPlayer player : this.hunters(16.0)) {
            if (inLane(player, this.position(), this.getYRot(), 14.0, 0.8) && (first == null || player.distanceToSqr(this) < first.distanceToSqr(this))) {
               first = player;
            }
         }
         if (first != null && this.blow(first, 0.5F, 0.0, null)) {
            ServerPlayer caught = first;
            Fight.fling(caught, this.ahead(2.0), 1.0);
            if (this.stage != null) {
               this.stage.after(9, () -> {
                  if (this.isAlive() && this.act() == HOOK && caught.distanceTo(this) < 4.5) {
                     Holds.seize(this, caught, 24, 2.0, 0.4, this::away);
                  }
               });
            }
         }
      }
      if (this.act() == HOOK && this.age >= 40 && Holds.of(this) == null) {
         this.done(40);
      }
   }

   private void away(ServerPlayer player) {
      for (int k = 0; k < 12; k++) {
         Vec3 near = this.ahead(6.0), far = this.ahead(10.0);
         if (this.ground(near.x, near.z) && this.ground(far.x, far.z)) {
            break;
         }
         this.setYRot(this.getYRot() + 30.0F);
      }
      this.yBodyRot = this.getYRot();
      Holds.toss(this, player, 7.0, this.power(0.7F));
      this.links(4, 0.8F);
   }

   private void above(ServerLevel level, ServerPlayer hunter) {
      if (this.age == 1) {
         this.fell = false;
         this.over = null;
         this.links(8, 1.2F);
         this.setNoGravity(true);
      }
      if (hunter == null) {
         this.setNoGravity(false);
         this.done(40);
         return;
      }
      if (this.age <= CLIMB) {
         this.setDeltaMovement(0, 0.55, 0);
      } else if (this.age <= HANG) {
         Vec3 way = hunter.position().subtract(this.position()).multiply(1, 0, 1);
         double far = way.length();
         way = far < 0.4 ? Vec3.ZERO : way.scale(Math.min(0.34, far) / far);
         this.setDeltaMovement(way.x, 0, way.z);
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
         this.over = null;
      } else if (this.age == HANG + 1) {
         // the floor under it: over the deep it swings back to where it came from
         double y = hunter.getY();
         this.over = ground(level, this.getX(), y, this.getZ()) ? new Vec3(this.getX(), y, this.getZ()) : ground(level, hunter.getX(), y, hunter.getZ()) ? hunter.position() : null;
         if (this.over == null) {
            this.setNoGravity(false);
            this.done(40);
            return;
         }
         this.teleportTo(this.over.x, this.getY(), this.over.z);
         this.links(10, 1.5F);
         this.smash(this.over.x, this.over.y, this.over.z, 3.0 / WIDER, WARN, 1.4F, 5.0, Wounds.Kind.DENT, () -> {
            this.sound(SoundEvents.CHAIN_FALL, 2.0F, 0.5F);
            this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.6F);
         });
         this.setDeltaMovement(Vec3.ZERO);
      } else if (this.age < HANG + WARN - 5) {
         this.setDeltaMovement(Vec3.ZERO);
      } else if (!this.fell) {
         this.fell = true;
         this.setNoGravity(false);
         this.setDeltaMovement(0, -2.0, 0);
         this.hasImpulse = true;
      }
      this.fallDistance = 0.0F;
      if (this.age > HANG + WARN + 2) {
         this.open(50, true);
      }
   }

   /** Struck while it hangs, it comes down as a heap. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      boolean landed = super.hurt(source, amount);
      if (landed && !this.level().isClientSide && this.isAlive() && this.act() == LET_GO && this.age > 6 && this.age <= HANG && source.getEntity() instanceof ServerPlayer) {
         this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.6F);
         this.open(50, true);
      }
      return landed;
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == HOOK) {
         // it is pulled to the hunter, on its face
         Fight.fling(this, this.position().lerp(player.position(), 0.75), 0.9);
         this.open(50, true);
      } else if (this.act() == LASH) {
         this.sound(SoundEvents.CHAIN_BREAK, 1.2F, 0.8F);
      }
   }
}
