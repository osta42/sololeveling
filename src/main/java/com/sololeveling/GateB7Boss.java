package com.sololeveling;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The Pit Boss: he pulls his own arm, and three reels in his chest say what he does. {@link #form}: 1 hammers, 2 coins, 3 arrows, 4 mixed. */
public final class GateB7Boss extends GateB7Folk {
   public static final int PULL = FIRST, SLAM = 11, PAYOUT = 12, RUN = 13, OPEN = 14, TILT = 15, NOTHING = 16;
   /** When each reel stops, when they have turned; the blows' warnings. */
   public static final int[] STOPS = {14, 22, 30};
   public static final int PULLS = 36, SLAMS = 18, PAYS = 14, RUNS = 16;
   static final double RING = 3.0, BEFORE = 3.0, CONE = 8.0;
   private int open, struck;
   private final Map<UUID, Integer> coins = new HashMap<>();

   GateB7Boss(EntityType<? extends GateB7Boss> type, Level level) {
      super(type, level, BossEvent.BossBarColor.RED);
   }

   @Override
   public String shape() {
      return "pitboss";
   }

   @Override
   protected int waking() {
      return 30;
   }

   @Override
   protected boolean small() {
      return false;
   }

   @Override
   protected int dying() {
      return 40;
   }

   @Override
   protected void woken(ServerLevel level) {
      this.sound(SoundEvents.IRON_DOOR_CLOSE, 2.0F, 0.6F);
      this.sound(SoundEvents.CHAIN_PLACE, 2.0F, 0.6F);
   }

   private void opened(int ticks) {
      this.open = ticks;
      this.act(OPEN);
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.gap <= 0 && distance < 9) {
         int was = this.form(), now = 1 + this.random.nextInt(4);
         if (now == was) {
            now = 1 + now % 4;
         }
         if (now == 1 && distance > 6) {
            now = 3;
         }
         this.form(now);
         this.struck = 0;
         this.act(PULL);
         return;
      }
      this.stalk(hunter, 3.0, 1.0);
      if (this.tickCount % 14 == 0 && distance > 3) {
         this.sound(SoundEvents.CHAIN_STEP, 1.0F, 0.6F);
      }
   }

   /** Three hits while the reels turn, and the machine locks. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      boolean turning = this.act() == PULL && this.age < STOPS[2], open = this.act() == OPEN || this.act() == TILT || this.act() == NOTHING;
      boolean hurt = super.hurt(source, !this.level().isClientSide && open ? amount * 1.25F : amount);
      if (hurt && turning && !this.level().isClientSide && this.isAlive() && ++this.struck >= 3) {
         this.act(TILT);
         this.sound(SoundEvents.NOTE_BLOCK_BIT.value(), 3.0F, 0.5F);
         this.sound(SoundEvents.CHAIN_BREAK, 2.0F, 0.7F);
         if (this.stage != null) {
            this.stage.say("tilt");
         }
      }
      return hurt;
   }

   @Override
   protected void attack(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      if (act != RUN || this.age < RUNS) {
         this.stay();
      }
      switch (act) {
         case PULL -> {
            this.turn(hunter, 5);
            if (this.age == 4) {
               this.sound(SoundEvents.LEVER_CLICK, 2.0F, 0.6F);
               this.sound(SoundEvents.CHAIN_PLACE, 1.6F, 0.8F);
            }
            if (this.age > 5 && this.age < STOPS[2] && this.age % 2 == 0) {
               this.sound(SoundEvents.WOODEN_BUTTON_CLICK_OFF, 0.8F, 1.7F);
            }
            for (int i = 0; i < 3; i++) {
               if (this.age == STOPS[i]) {
                  this.sound(SoundEvents.NOTE_BLOCK_BELL.value(), 1.6F, this.form() == 4 && i == 2 ? 0.6F : 1.0F + i * 0.2F);
               }
            }
            if (this.age >= PULLS) {
               this.parried = false;
               this.hit.clear();
               this.coins.clear();
               this.act(switch (this.form()) {
                  case 1 -> SLAM;
                  case 2 -> PAYOUT;
                  case 3 -> RUN;
                  default -> NOTHING;
               });
            }
         }
         case SLAM -> {
            if (this.age < 9) {
               this.turn(hunter, 9);
            }
            Vec3 at = this.ahead(BEFORE);
            if (this.age < SLAMS && this.age % 3 == 1) {
               circle(level, at.x, at.y + 0.15, at.z, RING, VIOLET, 28);
            }
            if (this.age == SLAMS) {
               this.sound(SoundEvents.MACE_SMASH_GROUND_HEAVY, 1.8F, 0.8F);
               Fx.ring(level, at.x, at.y + 0.2, at.z, VIOLET);
               Fx.shards(level, at.x, at.y + 0.4, at.z, 26, 1.4, 0.4, GateB7Table.GOLD);
               Fight.burst(this, at.x, at.y, at.z, RING, this.power(1.5F), 5);
            }
            if (this.age >= SLAMS + 4) {
               this.opened(36);
            }
         }
         case PAYOUT -> {
            if (this.age < PAYS) {
               this.turn(hunter, 9);
               if (this.age % 3 == 1) {
                  fan(level, this.position(), this.getYRot(), 50, CONE);
                  lane(level, this.position(), this.getYRot() - 25, 1, CONE, 0);
                  lane(level, this.position(), this.getYRot() + 25, 1, CONE, 0);
               }
            } else if (this.age < PAYS + 28) {
               this.turn(hunter, 1.6F);
               Vec3 mouth = this.ahead(0.9).add(0, 1.6, 0);
               double a = Math.toRadians(this.getYRot() + (this.random.nextFloat() - 0.5F) * 46);
               for (int i = 0; i < 3; i++) {
                  level.sendParticles(Fx.of(Fx.SHARD, 0xFFC040), mouth.x, mouth.y, mouth.z, 0, -Math.sin(a), 0.05 - i * 0.12, Math.cos(a), 0.9);
               }
               if (this.age % 3 == 0) {
                  this.sound(SoundEvents.CHAIN_HIT, 1.4F, 1.5F + this.random.nextFloat() * 0.4F);
               }
               for (ServerPlayer player : this.hunters(CONE + 1)) {
                  int seen = this.coins.getOrDefault(player.getUUID(), 0);
                  if (seen < 4 && this.age >= PAYS + seen * 7 && flat(this.getX(), this.getZ(), player) <= CONE && this.off(player) <= 25 && Math.abs(player.getY() - this.getY()) < 3
                     && this.getSensing().hasLineOfSight(player)) {
                     this.coins.put(player.getUUID(), seen + 1);
                     if (this.burnt(player, 0.35F)) {
                        Fight.throwBack(player, this.getX(), this.getZ(), 1, 0.12);
                     }
                  }
               }
            } else {
               this.opened(26);
            }
         }
         case RUN -> {
            if (this.age < RUNS) {
               if (this.age < 11) {
                  this.turn(hunter, 11);
               }
               if (this.age % 3 == 1) {
                  lane(level, this.position(), this.getYRot(), 1, 9, 1.1);
               }
               if (this.age == 1) {
                  this.sound(SoundEvents.RAVAGER_STEP, 2.0F, 0.6F);
               }
               return;
            }
            this.lunge(0.66, this.getDeltaMovement().y);
            this.rams(2.0, 1.3F, 6);
            if (this.age % 3 == 0) {
               this.sound(SoundEvents.RAVAGER_STEP, 1.6F, 0.8F);
            }
            if (this.parried) {
               this.opened(44);
            } else if (this.age > RUNS + 2 && this.horizontalCollision) {
               this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.6F);
               this.chips(20);
               this.opened(44);
            } else if (this.age >= RUNS + 14) {
               this.opened(20);
            }
         }
         case NOTHING -> {
            if (this.age == 4) {
               this.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), 2.0F, 0.6F);
            }
            if (this.age >= 50) {
               this.done(16);
            }
         }
         case TILT -> {
            if (this.age % 4 == 0) {
               this.sound(SoundEvents.CHAIN_HIT, 1.0F, 0.6F + this.random.nextFloat() * 0.5F);
               Fx.shards(level, this.getX(), this.getY() + 2, this.getZ(), 4, 0.5, 0.3, 0xFF4A38);
            }
            if (this.age >= 60) {
               this.done(16);
            }
         }
         default -> {
            if (this.age >= this.open) {
               this.done(26);
            }
         }
      }
   }
}
