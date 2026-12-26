package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A pot of glowing rivets on three legs with a thumb of iron over it. It keeps its distance, and changes its place after each volley. */
public final class GateS1Riveter extends GateS1Thing {
   public static final int RIVET = FIRST, SEAM = FIRST + 1;
   private long seam, back;
   private int going;
   private float aim;

   public GateS1Riveter(EntityType<? extends GateS1Riveter> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "riveter";
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      long now = level.getGameTime();
      boolean sees = this.hasLineOfSight(hunter);
      if (this.going > 0) {
         this.going--;
         this.round(hunter, 12.0, 1.2);
      } else if (distance < 5.0 && now > this.back) {
         // away once, and then it stands
         this.back = now + 200;
         Vec3 away = this.position().subtract(hunter.position()).multiply(1, 0, 1).normalize().scale(4.5).add(this.position());
         if (this.ground(away.x, away.z)) {
            this.getNavigation().moveTo(away.x, away.y, away.z, 1.5);
         }
      } else if (distance > 16.0 || !sees) {
         this.stalk(hunter, 11.0, 1.1);
         if (this.gap > 0 || !sees) {
            return;
         }
      } else if (this.getNavigation().isDone()) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.gap <= 0 && sees && distance < 19.0 && this.turnFree()) {
         this.getNavigation().stop();
         if (now > this.seam && distance < 16.0) {
            this.seam = now + 150;
            this.act(SEAM);
         } else {
            this.act(RIVET);
         }
      }
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      int at = act == RIVET ? 16 : 24;
      if (hunter != null && this.age <= at - 5) {
         this.face(hunter.getX(), hunter.getZ(), 14.0F);
         this.aim = this.getYRot();
      }
      if (act == RIVET) {
         if (this.age == 2) {
            this.sound(SoundEvents.CROSSBOW_LOADING_MIDDLE.value(), 1.0F, 0.7F);
         }
         if (this.age < at && this.age % 3 == 1) {
            lane(level, this.position(), this.aim, 20.0, 0.12, PALE);
         }
         if (this.age == at) {
            this.shoot(hunter, 0.0F, 0.7F);
         }
         if (this.age >= 26) {
            this.going = 24;
            this.done(45);
         }
         return;
      }
      if (this.age == 4 || this.age == 11 || this.age == 18) {
         this.sound(SoundEvents.IRON_GOLEM_STEP, 1.2F, 1.4F);
      }
      if (this.age < at && this.age % 3 == 1) {
         for (int k = -1; k <= 1; k++) {
            lane(level, this.position(), this.aim + k * 8.0, 18.0, 0.35, PALE);
         }
      }
      if (this.age == at) {
         for (int k = -1; k <= 1; k++) {
            this.shoot(hunter, k * 8.0F, 0.5F);
         }
      }
      if (this.age >= 36) {
         this.going = 30;
         this.done(50);
      }
   }

   private void shoot(ServerPlayer hunter, float aside, float power) {
      if (this.gate() == null) {
         return;
      }
      double a = Math.toRadians(this.aim + aside);
      Vec3 from = this.position().add(-Math.sin(a) * 0.7, 1.5, Math.cos(a) * 0.7);
      double far = hunter == null ? 12.0 : Math.max(3.0, flat(this.getX(), this.getZ(), hunter)), down = hunter == null ? -0.05 : (hunter.getY() + 0.9 - from.y) / far;
      GateS1Hammer.of(this.gate()).shoot(this, from, new Vec3(-Math.sin(a) * 1.1, Math.clamp(down, -0.6, 0.6) * 1.1, Math.cos(a) * 1.1), power);
      this.sound(SoundEvents.CROSSBOW_SHOOT, 1.1F, 0.7F);
   }

   /** One of its rivets has been struck back at it: it glows. */
   @Override
   protected void parried(ServerPlayer player) {
      this.sound(SoundEvents.ANVIL_PLACE, 0.8F, 1.6F);
      this.open(60, true);
   }
}
