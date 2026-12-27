package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** One of the two who are not the Groom: his very likeness, but it throws a fox's shadow. One blow and it is leaves. */
public final class GateE8Double extends FloorMob {
   private GateE8Groom groom;
   private boolean burst;

   public GateE8Double(EntityType<? extends GateE8Double> type, Level level) {
      super(type, level);
      this.noPhysics = false;
   }

   @Override
   public String shape() {
      return "groom";
   }

   void of(GateE8Groom groom) {
      this.groom = groom;
      this.act(GateE8Groom.THREE);
   }

   @Override
   protected boolean canReel() {
      return false;
   }

   @Override
   protected boolean small() {
      return false;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || this.burst || source.getEntity() == null) {
         return false;
      }
      this.burst(true);
      return true;
   }

   /** Falls apart. Where it was struck a flame springs up. */
   void burst(boolean struck) {
      if (this.burst) {
         return;
      }
      this.burst = true;
      if (this.stage != null) {
         double x = this.stage.x(this.getX()), y = this.stage.y(this.getY()), z = this.stage.z(this.getZ());
         this.stage.prop("leaves", x, y, z, this.getYRot(), 0).passing(40);
         this.stage.sound(SoundEvents.AZALEA_LEAVES_BREAK, x, y + 2, z, 2.0F, 0.7F);
         this.stage.sound(SoundEvents.FOX_SCREECH, x, y + 2, z, 1.0F, 1.2F);
         if (struck && this.groom != null && this.groom.isAlive()) {
            this.groom.springs(this.getX(), this.getY(), this.getZ());
         }
      }
      this.discard();
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      this.getNavigation().stop();
   }

   /** It does whatever the Groom does, when its turn comes. */
   @Override
   protected void attack(ServerLevel level, int act) {
      if (this.groom == null) {
         // shown for a picture
         if (this.age > 200) {
            this.done(20);
         }
         return;
      }
      if (!this.groom.isAlive() || this.groom.act() != GateE8Groom.THREE && this.groom.act() != GateE8Groom.LAST) {
         this.burst(false);
         return;
      }
      if (act == GateE8Groom.THREE) {
         this.groom.stands(this);
      } else if (act == GateE8Groom.CLOSED) {
         GateE8Groom.thrust(this);
         if (this.age >= 34) {
            this.burst(false);
         }
      }
   }

   @Override
   protected int dying() {
      return 2;
   }
}
