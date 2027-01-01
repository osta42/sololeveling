package com.huntercampaign.foes;

import com.huntercampaign.Talk;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The man with the cold, alone at the last bend before the Pit. Three ways past him, each with its word in the story as
 * "foes.cold": talk (friend), a walk behind his back while he sneezes (sneaked), or a fight (beaten).
 */
public final class Cold extends TollMan {
   /** He sneezes this often. */
   static final int EVERY = 400;
   /** How far he looks, and how far when the hunter is crouched. */
   static final double SEES = 11.0, CROUCHED = 7.0;
   private int clock = EVERY - 120;
   private boolean greeted;

   public Cold(EntityType<? extends TollMan> type, Level level) {
      super(type, level, COLD);
   }

   /** Ticks until the next sneeze. */
   int until() {
      return EVERY - this.clock;
   }

   /** Whether he would see the hunter where they stand. */
   boolean sees(ServerPlayer one) {
      return !this.blind() && this.distanceTo(one) < (one.isCrouching() ? CROUCHED : SEES) && this.before(one.position(), 0.25) && this.getSensing().hasLineOfSight(one);
   }

   @Override
   protected void idle(ServerPlayer one) {
      if (this.home != null) {
         this.face(this.homeYaw);
      }
      if (this.act() == SNEEZE) {
         this.sneeze(this.since());
      } else if (++this.clock >= EVERY && !Talk.talking(one)) {
         this.clock = 0;
         this.act(SNEEZE);
      }
      if (!this.story(one).get("foes.cold").isEmpty() || this.home == null) {
         return;
      }
      double far = this.distanceTo(one);
      if (far > 14.0) {
         this.greeted = false; // he forgets; his head is full of something else
      }
      Vec3 look = Vec3.directionFromRotation(0.0F, this.homeYaw), to = one.position().subtract(this.home);
      boolean behind = to.x * look.x + to.z * look.z < -2.5 && far < 22.0;
      if (behind && !Talk.talking(one)) {
         if (this.greeted) {
            this.says(one, "foe_cold", "must"); // walked past him to his face: now he has to
            this.begin(one);
         } else {
            Foes.cold(one, this, "sneaked");
         }
      } else if (!this.greeted && this.sees(one) && !Talk.talking(one)) {
         this.greeted = true;
         this.story(one).set("foes.soup", Foes.soup(one) >= 0 ? "yes" : "");
         Talk.open(one, this, "foe_cold");
      }
   }

   @Override
   public void begin(ServerPlayer one) {
      if (this.mode != FIGHT && !this.beaten()) {
         Talk.close(one);
         Foes.wake(one, "cold", one.position(), "foe_road", "again");
      }
      super.begin(one);
   }

   @Override
   protected float open(ServerPlayer one, DamageSource source) {
      if (this.story(one).get("foes.cold").equals("friend")) {
         return 0.0F; // not him
      }
      return super.open(one, source);
   }

   @Override
   protected void again() {
      super.again();
      this.greeted = true;
   }

   @Override
   protected void fallen(ServerPlayer one) {
      super.fallen(one);
      this.act(DOWN); // he sits where he sat down, and sneezes
      Foes.cold(one, this, "beaten");
   }
}
