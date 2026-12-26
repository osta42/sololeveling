package com.sololeveling;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A giant's tongs that walk on their handles. They shut on a hunter and carry them to whoever strikes hardest. */
public final class GateS1Nipper extends GateS1Thing {
   public static final int SNAP = FIRST, CARRY = FIRST + 1, VAULT = FIRST + 2, CLICK = FIRST + 3;
   /** It holds somebody: its jaws are shut. */
   public static final int HOLDS = 2;
   private long carry, vault;
   private int clicks;
   private boolean had;

   public GateS1Nipper(EntityType<? extends GateS1Nipper> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "nipper";
   }

   @Override
   protected int waking() {
      return 26;
   }

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.flag(HOLDS) && Holds.of(this) == null) {
         this.flag(HOLDS, false);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      long now = level.getGameTime();
      if (this.gap > 0 || !this.turnFree()) {
         this.round(hunter, 5.0, 1.0);
         return;
      }
      if (this.clicks < 1 && distance < 9.0) {
         // twice, before it comes
         this.clicks++;
         this.act(CLICK);
         return;
      }
      this.stalk(hunter, 2.6, 1.15);
      if (Math.abs(hunter.getY() - this.getY()) > 2.0) {
         return;
      }
      if (now > this.carry && distance > 3.0 && distance < 6.5 && Holds.can(hunter)) {
         this.carry = now + 160;
         this.act(CARRY);
      } else if (now > this.vault && distance > 5.0 && distance < 9.0 && ground(level, hunter.getX(), hunter.getY(), hunter.getZ())) {
         this.vault = now + 140;
         this.act(VAULT);
      } else if (distance < 3.0) {
         this.act(SNAP);
      }
   }

   @Override
   protected void done(int gap) {
      this.clicks = this.random.nextInt(3) == 0 ? 0 : 1;
      super.done(gap);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case CLICK -> {
            if (hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 4 || this.age == 10) {
               this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.0F, 1.6F);
            }
            if (this.age >= 14) {
               this.act(REST);
            }
         }
         case SNAP -> {
            if (hunter != null && this.age < 10) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (this.age == 14) {
               this.sound(SoundEvents.SHEEP_SHEAR, 1.4F, 0.5F);
               this.cut(3.0, 70.0F, 0.7F, 3.0, null);
            }
            if (this.age >= 24) {
               this.done(35);
            }
         }
         case CARRY -> this.carrying(level, hunter);
         case VAULT -> {
            if (this.age == 1 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 180.0F);
               Vec3 to = hunter.position();
               this.smash(to.x, to.y, to.z, 1.8, 32, 0.9F, 3.0, Wounds.Kind.DENT, () -> this.sound(SoundEvents.IRON_GOLEM_STEP, 1.4F, 0.7F));
               if (this.stage != null) {
                  this.stage.after(20, () -> {
                     if (this.isAlive() && this.act() == VAULT) {
                        Fight.fling(this, to, Math.max(0.35, to.distanceTo(this.position()) / 12.0));
                        this.sound(SoundEvents.CHAIN_STEP, 1.0F, 0.7F);
                     }
                  });
               }
            }
            if (this.age >= 40) {
               this.done(30);
            }
         }
         default -> this.done(20);
      }
   }

   private void carrying(ServerLevel level, ServerPlayer hunter) {
      if (this.age <= 14 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 10.0F);
      }
      if (this.age < 18 && this.age % 3 == 1) {
         lane(level, this.position(), this.getYRot(), 6.5, 0.8, PALE);
      }
      if (this.age == 1) {
         this.had = false;
         this.sound(SoundEvents.GRINDSTONE_USE, 0.7F, 1.6F);
      }
      if (this.age >= 18 && this.age < 28 && !this.had) {
         if (!this.dash(0.75)) {
            this.done(40);
            return;
         }
         for (ServerPlayer player : this.hunters(3.0)) {
            if (flat(this.getX(), this.getZ(), player) < 1.9 && this.off(player) < 60.0F && Math.abs(player.getY() - this.getY()) < 2.0) {
               this.had = true;
               if (this.blow(player, 0.5F, 0.0, null) && Holds.seize(this, player, 30, 0.9, 1.5, this::letGo)) {
                  this.flag(HOLDS, true);
                  this.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 1.4F, 0.7F);
               }
               if (this.act() != CARRY) {
                  return;
               }
               break;
            }
         }
      }
      if (this.had && Holds.of(this) != null) {
         // to where it hurts most; from one that is about to burst it runs, and drops what it has
         GateS1Thing to = this.friend(24.0, m -> m instanceof GateS1Striker || m instanceof GateS1Clinker);
         if (to != null && to.distanceTo(this) < 3.0 && to.act() == GateS1Clinker.FLARE && to instanceof GateS1Clinker) {
            Holds.drop(this);
            this.done(60);
            return;
         }
         if (to != null) {
            this.face(to.getX(), to.getZ(), 14.0F);
         }
         if (to == null || to.distanceTo(this) > 2.6) {
            this.dash(0.36);
         }
      } else if (this.age > (this.had ? 34 : 30)) {
         this.done(30);
      }
   }

   /** Thrown six blocks, never over an edge. */
   private void letGo(ServerPlayer player) {
      for (int k = 0; k < 12; k++) {
         Vec3 near = this.ahead(5.0), far = this.ahead(9.0);
         if (this.ground(near.x, near.z) && this.ground(far.x, far.z)) {
            break;
         }
         this.setYRot(this.getYRot() + 30.0F);
      }
      this.yBodyRot = this.getYRot();
      Holds.toss(this, player, 6.0, this.power(0.6F));
      this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.0F, 0.6F);
      this.done(30);
   }

   @Override
   protected void parried(ServerPlayer player) {
      if (this.act() == SNAP || this.act() == CARRY) {
         this.sound(SoundEvents.BELL_BLOCK, 0.8F, 1.7F);
         this.open(40, true);
      }
   }
}
