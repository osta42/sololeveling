package com.sololeveling;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Kitemaker, Lord of Kite Hill. To every gust he opens the great kite on his back. With the wind behind him it carries
 * him to whoever stands downwind; if a hunter has got him to look into the wind, it takes him off his feet.
 */
public final class GateE6Maker extends GateLord {
   public static final int CUT = FIRST, PRICK = FIRST + 1, PAPER = FIRST + 2, OPENS = FIRST + 3, SAILS = FIRST + 4, TAKEN = FIRST + 5, SLACK = FIRST + 6;
   /** Ticks he is up in the air, is blown along, and then lies before he gets up. */
   public static final int ALOFT = 30, BLOWN = 16, LIES = 90;
   private int gust = -1, sincePaper = 60, sinceCall = 0, side = 1, last;
   private Vec3 from, to;

   public GateE6Maker(EntityType<? extends GateE6Maker> type, Level level) {
      super(type, level, BossEvent.BossBarColor.YELLOW);
   }

   @Override
   public String shape() {
      return "maker";
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   private GateE6.Hill hill() {
      return this.stage instanceof GateStage gate ? GateE6.hill(gate) : null;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, this.level().isClientSide ? amount : this.eased(source, amount));
   }

   private float eased(DamageSource source, float amount) {
      GateE6.Hill hill = this.hill();
      // while he lies there the wind behind a blow is already counted
      return this.act() == TAKEN ? amount * 1.5F : hill == null ? amount : hill.backed(this, source, amount);
   }

   @Override
   protected boolean canReel() {
      return this.act() != TAKEN && this.act() != SAILS && super.canReel();
   }

   // ---------------------------------------------------------------- what he does

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.sincePaper++;
      this.sinceCall++;
      if (this.act() != SAILS) {
         this.noPhysics = false;
      }
      // he keeps to the top of the hill
      if (this.stage != null && this.act() != SAILS && this.tickCount % 5 == 0) {
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()) - GateE6Place.MIDDLE, far = Math.hypot(x, z);
         if (far > GateE6Place.CROWN + 0.5) {
            this.setDeltaMovement(-x / far * 0.3, this.getDeltaMovement().y, -z / far * 0.3);
         }
      }
      if (this.tickCount % 90 == 40 && this.act() == REST) {
         this.sound(SoundEvents.VILLAGER_AMBIENT, 1.0F, 0.75F);
      }
   }

   /** A gust is on its way and has not reached him: time to open the kite, once for each. */
   private boolean called(GateE6.Hill hill) {
      if (hill == null || !hill.gusting() || hill.number == this.gust) {
         return false;
      }
      double left = GateE6Wind.comes(hill.way, this.stage.x(this.getX()), this.stage.z(this.getZ())) - hill.since();
      if (left < 14.0) {
         this.gust = hill.number;
         return false;
      }
      return true;
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateE6.Hill hill = this.hill();
      if (this.called(hill)) {
         this.gust = hill.number;
         this.act(OPENS);
         return;
      }
      // he feels one coming, and begins nothing new
      if (this.gap <= 0 && (hill == null || hill.gust || hill.rest > 24)) {
         if (this.phase() >= 2 && this.sinceCall > 440 && this.stage != null && this.stage.group(GateE6.LOOSE).size() < 2) {
            this.sinceCall = 0;
            this.loose();
         }
         if (this.sincePaper > 170 && distance > 3.5 && this.last != PAPER) {
            this.act(PAPER);
            return;
         }
         if (distance < 4.0) {
            this.act(this.last == CUT && this.getRandom().nextInt(3) > 0 ? PRICK : CUT);
            return;
         }
         if (distance < 6.4 && this.getRandom().nextInt(12) == 0) {
            this.act(PRICK);
            return;
         }
         this.stalk(hunter, 3.4, 1.2);
         return;
      }
      if (this.tickCount % 8 == 0 || this.getNavigation().isDone()) {
         double a = Mth.atan2(this.getZ() - hunter.getZ(), this.getX() - hunter.getX());
         for (int tries = 0; tries < 2; tries++) {
            double x = hunter.getX() + Math.cos(a + this.side * 0.6) * 5.5, z = hunter.getZ() + Math.sin(a + this.side * 0.6) * 5.5;
            if (this.open(x, z)) {
               this.getNavigation().moveTo(x, this.getY(), z, 1.0);
               break;
            }
            this.side = -this.side;
         }
      }
      this.getLookControl().setLookAt(hunter, 30.0F, 30.0F);
   }

   /** Room for him on the top. */
   private boolean open(double x, double z) {
      return !(this.stage instanceof GateStage gate) || Math.hypot(this.stage.x(x), this.stage.z(z) - GateE6Place.MIDDLE) < GateE6Place.CROWN - 1.0 && GateE6Place.free(this.stage.x(x), this.stage.z(z), gate.arrangement);
   }

   private void over(int act, int gap) {
      this.last = act;
      this.done(this.phase() >= 2 ? Math.max(10, gap - 10) : gap);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case CUT -> {
            if (this.age == 1) {
               this.sound(SoundEvents.BAMBOO_HIT, 1.6F, 0.6F);
               this.sound(SoundEvents.VILLAGER_NO, 1.0F, 0.7F);
            }
            if (hunter != null && this.age < 14) {
               this.face(hunter.getX(), hunter.getZ(), 8.0F);
            }
            if (this.age == 17) {
               this.lunge(0.4, 0.0);
            }
            if (this.age == 18) {
               this.swing(4.6, 160.0F, 1.0F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.7F);
               Vec3 at = this.ahead(2.4);
               Fx.slash(level, at.x, this.getY() + 1.4, at.z, 5, 1.4, 0xFFF4E0);
            }
            if (this.age >= 42) {
               this.over(CUT, 24);
            }
         }
         case PRICK -> {
            if (this.age == 1) {
               this.sound(SoundEvents.BAMBOO_HIT, 1.6F, 1.1F);
            }
            if (this.age == 9) {
               this.sound(SoundEvents.TRIDENT_RETURN, 1.0F, 1.5F);
            }
            if (hunter != null && this.age < 12) {
               this.face(hunter.getX(), hunter.getZ(), 9.0F);
            }
            if (this.age == 15) {
               this.lunge(0.7, 0.0);
            }
            if (this.age == 16) {
               this.swing(5.6, 34.0F, 1.1F);
               this.sound(SoundEvents.TRIDENT_THROW.value(), 1.4F, 0.9F);
            }
            if (this.age >= 40) {
               this.over(PRICK, 22);
            }
         }
         case PAPER -> this.paper(hunter);
         case OPENS -> this.opens(level, hunter);
         case SAILS -> this.sails(level);
         case TAKEN -> this.taken(level);
         case SLACK -> {
            if (this.age == 1) {
               this.sound(SoundEvents.WOOL_FALL, 2.0F, 0.6F);
            }
            if (this.age >= 34) {
               this.over(SLACK, 12);
            }
         }
         default -> this.done(10);
      }
   }

   // ---------------------------------------------------------------- paper

   private void paper(ServerPlayer hunter) {
      if (this.stage == null) {
         this.done(20);
         return;
      }
      if (hunter != null && this.age < 20) {
         this.face(hunter.getX(), hunter.getZ(), 8.0F);
      }
      if (this.age == 1) {
         this.sincePaper = 0;
         this.sound(SoundEvents.BOOK_PAGE_TURN, 2.0F, 0.7F);
      }
      if (this.age == 9) {
         this.sound(SoundEvents.BOOK_PAGE_TURN, 2.0F, 1.0F);
      }
      if (this.age == 20) {
         this.sound(SoundEvents.WIND_CHARGE_THROW, 1.2F, 1.4F);
         List<ServerPlayer> all = this.hunters(26.0);
         for (int i = 0; i < 5; i++) {
            Vec3 at;
            if (!all.isEmpty() && (i == 0 || i == 3)) {
               at = all.get(i == 0 ? 0 : all.size() - 1).position();
            } else {
               double a = Math.toRadians(this.getYRot() + 90.0F) + (this.getRandom().nextDouble() - 0.5) * 1.7, r = 3.0 + 6.0 * this.getRandom().nextDouble();
               at = new Vec3(this.getX() + Math.cos(a) * r, 0.0, this.getZ() + Math.sin(a) * r);
            }
            double x = this.stage.x(at.x), z = this.stage.z(at.z), y = GateE6Place.feet(x, z);
            int falls = 20 + i * 5;
            Vec3 there = this.stage.world(x, y, z);
            this.mark(there.x, there.y, there.z, 1.0, falls, 0.7F, GateE6.VIOLET, () -> this.sound(SoundEvents.ARROW_HIT, 1.4F, 0.8F));
            this.stage.prop("dart", x, y, z, this.getYRot() + (float)(this.getRandom().nextDouble() - 0.5) * 30.0F, falls).passing(falls + 40);
         }
      }
      if (this.age >= 46) {
         this.over(PAPER, 26);
      }
   }

   // ---------------------------------------------------------------- the great kite

   private void opens(ServerLevel level, ServerPlayer hunter) {
      GateE6.Hill hill = this.hill();
      this.getNavigation().stop();
      if (hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 6.0F);
      }
      if (this.age == 1) {
         this.sound(SoundEvents.WOOL_PLACE, 2.0F, 0.6F);
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 2.0F, 0.5F);
      }
      if (this.age == 10) {
         this.sound(SoundEvents.BAMBOO_WOOD_TRAPDOOR_OPEN, 2.0F, 0.7F);
      }
      if (hill == null || !hill.gusting() || this.age > 100) {
         this.over(OPENS, 10);
         return;
      }
      double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ());
      if (GateE6Wind.blows(hill.way, hill.since(), x, z) < 0.3) {
         return;
      }
      if (GateE6Wind.open(hill.arrangement, hill.way, x, z) < 0.5) {
         this.act(SLACK);
         return;
      }
      double yaw = Math.toRadians(this.getYRot()), into = Math.sin(yaw) * GateE6Wind.wx(hill.way) - Math.cos(yaw) * GateE6Wind.wz(hill.way);
      if (into > 0.34) {
         this.act(TAKEN);
         this.stage.hurt(this, 0.04F);
         if (this.act() == TAKEN) {
            this.stage.say("taken");
         }
      } else {
         this.act(SAILS);
      }
   }

   /** Down the wind, to whoever stands there. */
   private void sails(ServerLevel level) {
      GateE6.Hill hill = this.hill();
      if (hill == null) {
         this.done(10);
         return;
      }
      if (this.age == 1) {
         double wx = GateE6Wind.wx(hill.way), wz = GateE6Wind.wz(hill.way), best = 99.0;
         Vec3 at = null;
         for (ServerPlayer player : this.hunters(16.0)) {
            double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), far = Math.hypot(x, z);
            if (far > 1.0 && (x * wx + z * wz) / far > 0.2 && far < best) {
               best = far;
               at = player.position();
            }
         }
         double x = this.stage.x(at == null ? this.getX() + wx * 8.0 : at.x), z = this.stage.z(at == null ? this.getZ() + wz * 8.0 : at.z) - GateE6Place.MIDDLE;
         double far = Math.hypot(x, z), most = GateE6Place.CROWN - 1.2;
         if (far > most) {
            x *= most / far;
            z *= most / far;
         }
         // not on top of a stone: back towards the middle until there is room
         for (int i = 0; i < 12 && !GateE6Place.free(x, z + GateE6Place.MIDDLE, hill.arrangement); i++) {
            x *= 0.86;
            z *= 0.86;
         }
         this.from = this.position();
         this.to = this.stage.world(x, GateE6Place.TOP, z + GateE6Place.MIDDLE);
         this.noPhysics = true;
         this.mark(this.to.x, this.to.y, this.to.z, 1.8, ALOFT, 1.3F, GateE6.VIOLET, () -> this.sound(SoundEvents.WIND_CHARGE_BURST.value(), 1.6F, 0.7F));
         this.sound(SoundEvents.BREEZE_JUMP, 1.6F, 0.7F);
         this.sound(SoundEvents.VILLAGER_YES, 1.4F, 0.8F);
      }
      if (this.from != null && this.age <= ALOFT) {
         double u = this.age / (double)ALOFT, w = u * u * (3.0 - 2.0 * u), up = 5.4 * 4.0 * u * (1.0 - u);
         Vec3 at = new Vec3(this.from.x + (this.to.x - this.from.x) * w, this.from.y + (this.to.y - this.from.y) * w + up, this.from.z + (this.to.z - this.from.z) * w);
         this.setDeltaMovement(at.subtract(this.position()));
         this.hasImpulse = true;
         this.fallDistance = 0.0F;
         this.face(this.to.x, this.to.z, 14.0F);
      }
      if (this.age == ALOFT + 1) {
         this.noPhysics = false;
         this.setPos(this.to);
         this.setDeltaMovement(Vec3.ZERO);
         level.sendParticles(ParticleTypes.GUST, this.to.x, this.to.y + 0.6, this.to.z, 2, 0.6, 0.1, 0.6, 0.0);
      }
      if (this.age >= ALOFT + 24) {
         this.over(SAILS, 20);
      }
   }

   /** He looked into the wind, and it took him. */
   private void taken(ServerLevel level) {
      GateE6.Hill hill = this.hill();
      if (this.age == 1) {
         this.sound(SoundEvents.VILLAGER_HURT, 1.6F, 0.7F);
         this.sound(SoundEvents.WOOL_BREAK, 2.0F, 0.6F);
         this.sound(SoundEvents.WIND_CHARGE_BURST.value(), 1.6F, 0.9F);
      }
      if (hill != null && this.age <= BLOWN) {
         double wx = GateE6Wind.wx(hill.way), wz = GateE6Wind.wz(hill.way), x = this.stage.x(this.getX()) + wx, z = this.stage.z(this.getZ()) + wz - GateE6Place.MIDDLE;
         boolean on = Math.hypot(x, z) < GateE6Place.CROWN;
         this.setDeltaMovement(on ? wx * 0.46 : 0.0, this.age < 4 ? 0.24 : this.getDeltaMovement().y, on ? wz * 0.46 : 0.0);
         this.hasImpulse = true;
      }
      if (this.age == BLOWN + 2) {
         this.sound(SoundEvents.PLAYER_BIG_FALL, 1.8F, 0.7F);
         this.sound(SoundEvents.BAMBOO_BREAK, 1.8F, 0.6F);
         Fx.shards(level, this.getX(), this.getY() + 0.4, this.getZ(), 20, 0.9, 0.3, 0xF4BC2E);
      }
      if (this.age >= BLOWN + LIES + 18) {
         this.over(TAKEN, 14);
      }
   }

   // ---------------------------------------------------------------- the Gale: a red gate's second phase

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.noPhysics = false;
         this.sound(SoundEvents.VILLAGER_NO, 2.0F, 0.5F);
         this.sound(SoundEvents.BREEZE_INHALE, 2.0F, 0.5F);
      }
      if (this.age == 30) {
         this.sound(SoundEvents.WIND_CHARGE_BURST.value(), 2.0F, 0.5F);
         level.sendParticles(ParticleTypes.GUST_EMITTER_SMALL, this.getX(), this.getY() + 1.6, this.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
         for (ServerPlayer player : this.hunters(6.0)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 5.0, 0.35);
         }
         this.sinceCall = 0;
         this.loose();
      }
   }

   /** Two kites cut from their lines: they come down as Tatters. */
   private void loose() {
      if (!(this.stage instanceof GateStage gate)) {
         return;
      }
      this.sound(SoundEvents.SNOW_GOLEM_SHEAR, 2.0F, 0.8F);
      for (int i = this.stage.group(GateE6.LOOSE).size(); i < 2; i++) {
         double a = this.getRandom().nextDouble() * Math.PI * 2.0;
         for (int k = 0; k < 12; k++, a += 0.55) {
            double x = Math.cos(a) * 8.5, z = GateE6Place.MIDDLE + Math.sin(a) * 8.5;
            if (GateE6Place.free(x, z, gate.arrangement)) {
               GateE6Beast one = gate.add(GateE6.LOOSE, GateE6.tatter(), x, GateE6Place.TOP, z, 0.0F);
               if (one != null) {
                  one.rouse();
               }
               break;
            }
         }
      }
   }

   @Override
   public void die(DamageSource source) {
      // struck down in the air he must still land on the hill
      this.noPhysics = false;
      super.die(source);
   }

   @Override
   protected int dying() {
      return 80;
   }
}
