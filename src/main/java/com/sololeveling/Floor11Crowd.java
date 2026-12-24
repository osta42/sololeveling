package com.sololeveling;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Four of the audience who want to see the rest of it (docs/floors/11-cold-store.md, section 6). */
public final class Floor11Crowd {
   private Floor11Crowd() {
   }

   // ---------------------------------------------------------------- the Standee

   /** A soldier with a bar of ice too long for a narrow aisle. Form 1 wears a tailcoat, form 2 a gown. */
   public static final class Standee extends Floor11Mob {
      public static final int SHOVE = 10, SWEEP = 11, DROP = 12, STUCK = 13, DAZED = 14;
      /** Flag: its bar has lost both ends. */
      public static final int BROKEN = 0;
      /** The block it stands in, or -1. */
      int cell = -1;
      private int parries;
      private float lane;

      public Standee(EntityType<? extends Standee> type, Level level) {
         super(type, level);
      }

      void dress(int cell, boolean gown) {
         this.cell = cell;
         this.form(gown ? 2 : 1);
      }

      @Override
      public String shape() {
         return this.form() == 2 ? "standee_gown" : "standee_coat";
      }

      @Override
      protected int waking() {
         return 26;
      }

      @Override
      protected int dying() {
         return 46;
      }

      @Override
      protected void woken(ServerLevel level) {
         if (this.cold() != null && this.cell >= 0) {
            this.cold().open(this.cell);
         }
      }

      /** A draught gives it its ice back. */
      void mend() {
         if (this.flag(BROKEN) && !this.asleep()) {
            this.flag(BROKEN, false);
            this.parries = 0;
            this.hear(SoundEvents.POWDER_SNOW_PLACE, 1.2F, 0.6F);
         }
      }

      private void snap(ServerLevel level) {
         if (!this.flag(BROKEN)) {
            this.flag(BROKEN, true);
            this.hear(SoundEvents.GLASS_BREAK, 1.2F, 0.7F);
            Vec3 at = this.ahead(1.0);
            Fx.shards(level, at.x, at.y + 1.2, at.z, 26, 0.8, 0.3, COLD);
         }
      }

      @Override
      protected float softness() {
         return this.act() == STUCK || this.act() == DAZED ? 1.25F : 1.0F;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean broken = this.flag(BROKEN);
         this.come(hunter, broken ? 1.5 : 2.3, 1.0);
         if (this.tickCount % 26 == 0 && this.walkAnimation.speed() > 0.1F) {
            this.hear(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 0.5F, 0.6F);
         }
         if (this.gap > 0 || distance > 4.2 || !this.open(hunter) || Math.abs(hunter.getY() - this.getY()) > 2.5) {
            return;
         }
         if (!broken && this.ready(DROP) && distance > 1.6 && distance < 3.9) {
            this.begin(DROP, 150);
         } else if (this.ready(SWEEP) && distance < (broken ? 2.4 : 3.6)) {
            this.begin(SWEEP, 80);
         } else if (this.ready(SHOVE) && distance < (broken ? 1.9 : 2.8)) {
            this.begin(SHOVE, 60);
         }
      }

      private void knock(ServerLevel level) {
         if (this.parried && ++this.parries >= 2) {
            this.snap(level);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         int t = this.age;
         ServerPlayer hunter = this.nearest();
         double less = this.flag(BROKEN) ? 1.5 : 0;
         switch (act) {
            case SHOVE -> {
               if (t == 1) {
                  this.hear(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.2F, 0.5F);
               }
               if (hunter != null && t < 10) {
                  this.face(hunter.getX(), hunter.getZ(), 9.0F);
               }
               if (t == 14) {
                  this.lunge(0.32, 0.0);
                  this.hear(SoundEvents.AMETHYST_BLOCK_HIT, 1.4F, 0.7F);
                  for (ServerPlayer player : this.cut(0, 3 - less, 90.0F, 0.8F) > 0 ? this.hunters(3.6) : List.<ServerPlayer>of()) {
                     player.knockback(0.9, this.getX() - player.getX(), this.getZ() - player.getZ());
                  }
                  this.knock(level);
               }
               if (t >= 26) {
                  this.done(12);
               }
            }
            case SWEEP -> {
               if (t == 1) {
                  this.hear(SoundEvents.POWDER_SNOW_STEP, 1.4F, 0.5F);
               }
               if (hunter != null && t < 12) {
                  this.face(hunter.getX(), hunter.getZ(), 7.0F);
               }
               if (t == 18) {
                  boolean narrow = !this.flag(BROKEN) && this.cold() != null && this.cold().grid.narrow((int)Math.round(this.fx()), (int)Math.round(this.fz()));
                  if (narrow) {
                     // too long for the aisle: it bites into the ice
                     this.hear(SoundEvents.GLASS_HIT, 1.6F, 0.5F);
                     this.hear(SoundEvents.AXE_STRIP, 1.4F, 0.5F);
                     Vec3 at = this.ahead(1.2);
                     Fx.shards(level, at.x, at.y + 1.3, at.z, 24, 0.7, 0.25, COLD);
                     this.act(STUCK);
                     return;
                  }
                  this.hear(SoundEvents.PLAYER_ATTACK_SWEEP, 1.4F, 0.6F);
                  Vec3 at = this.ahead(1.8);
                  Fx.slash(level, at.x, at.y + 1.2, at.z, 3, 0.7, COLD);
                  this.cut(0, 4 - less, 200.0F, 1.2F);
                  this.knock(level);
               }
               if (t >= 34) {
                  this.done(16);
               }
            }
            case DROP -> {
               if (hunter != null && t < 6) {
                  this.face(hunter.getX(), hunter.getZ(), 16.0F);
               }
               if (t == 6) {
                  this.lane = this.getYRot();
                  this.strip(this.lane, 1.5, 4, 22);
                  this.hear(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.4F, 0.6F);
               }
               if (t > 6) {
                  this.turn(this.lane);
               }
               if (t == 28) {
                  for (ServerPlayer player : this.hunters(8.0)) {
                     if (within(player, this.getX(), this.getZ(), this.lane, 1.5, 4) && Math.abs(player.getY() - this.getY()) < 2.0) {
                        this.burnt(player, 1.6F);
                     }
                  }
                  this.hear(SoundEvents.GLASS_BREAK, 1.8F, 0.5F);
                  for (int i = 1; i < 5; i++) {
                     Vec3 at = this.ahead(i * 0.9);
                     Fx.shards(level, at.x, at.y + 0.3, at.z, 9, 0.3, 0.25, COLD);
                  }
                  this.snap(level);
               }
               if (t >= 46) {
                  this.done(22);
               }
            }
            case STUCK -> {
               if (t % 12 == 4) {
                  this.hear(SoundEvents.GLASS_HIT, 1.0F, 0.6F);
                  Vec3 at = this.ahead(1.2);
                  Fx.shards(level, at.x, at.y + 1.3, at.z, 5, 0.6, 0.1, COLD);
               }
               if (t >= 50) {
                  this.done(14);
               }
            }
            default -> {
               if (t >= (act == DAZED ? 40 : 1)) {
                  this.done(10);
               }
            }
         }
      }

      @Override
      protected void falling(ServerLevel level, int t) {
         if (t == 4) {
            this.hear(SoundEvents.AMETHYST_BLOCK_BREAK, 1.0F, 0.6F);
         }
         if (t > 8 && t < 34 && t % 3 == 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + t * 0.07, this.getZ(), 6, 0.35, 0.1, 0.35, 0.01);
         }
         if (t == 36) {
            this.hear(SoundEvents.SNOW_BREAK, 1.6F, 0.6F);
            level.sendParticles(ParticleTypes.ITEM_SNOWBALL, this.getX(), this.getY() + 1.0, this.getZ(), 60, 0.35, 0.7, 0.35, 0.03);
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.6, this.getZ(), 12, 0.4, 0.4, 0.4, 0.02);
            if (this.stage != null) {
               this.stage.prop("heap", this.fx(), 0, this.fz(), this.getYRot(), 0).passing(400);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Fanwing

   /** Weak, over the racks, down only to strike. */
   public static final class Fanwing extends Floor11Mob {
      public static final int STOOP = 10, FAN = 11, STARE = 12, FOLDED = 13;
      private final Set<UUID> struck = new HashSet<>();
      private float lane;
      private double depth = 5;
      private int low;

      public Fanwing(EntityType<? extends Fanwing> type, Level level) {
         super(type, level);
         this.setNoGravity(true);
      }

      @Override
      public String shape() {
         return "fanwing";
      }

      @Override
      protected boolean grounded() {
         return false;
      }

      @Override
      protected int waking() {
         return 18;
      }

      @Override
      protected int dying() {
         return 34;
      }

      @Override
      public boolean causeFallDamage(float distance, float power, DamageSource source) {
         return false;
      }

      @Override
      protected float softness() {
         return this.act() == FOLDED ? 1.25F : 1.0F;
      }

      private double high() {
         return this.stage == null ? 0 : this.stage.y(this.getY());
      }

      /** Under the high roofs, where it can go over the racks. */
      private static boolean sky(double x, double z) {
         return Math.abs(x) < 43.5 && z > -37 && z < 59 || Math.abs(x) < 19 && z > -64 && z < -40;
      }

      private void fly(double x, double y, double z, double speed) {
         Vec3 to = this.stage.world(x, y, z).subtract(this.position());
         double d = to.length();
         Vec3 want = d < 0.05 ? Vec3.ZERO : to.scale(Math.min(speed, d * 0.25) / d);
         this.setDeltaMovement(this.getDeltaMovement().lerp(want, 0.35));
         this.hasImpulse = true;
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         boolean down = this.act() == FOLDED || this.act() == REEL;
         this.setNoGravity(!down);
         if (this.low > 0) {
            this.low--;
         }
         if (this.asleep()) {
            this.setDeltaMovement(Vec3.ZERO);
         } else if (this.tickCount % 14 == 0 && !down) {
            this.hear(SoundEvents.BOOK_PAGE_TURN, 0.8F, 1.4F);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         Floor11.Fight cold = this.cold();
         if (cold == null) {
            return;
         }
         this.face(hunter.getX(), hunter.getZ(), 16.0F);
         double x = this.fx(), z = this.fz(), hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ()), hy = this.stage.y(hunter.getY()), haste = cold.haste(this, hunter);
         boolean over = !cold.grid.cut((int)Math.round(x), (int)Math.round(z), hunter, hx, hz), open = cold.grid.clear(x, z, hx, hz, 0.35);
         double sway = Math.sin((this.tickCount + this.getId() * 37) * 0.07);
         if (open && over) {
            // round them, out of reach; low for a while after it has struck
            double a = Math.atan2(z - hz, x - hx) + 0.22 * Math.signum((this.getId() & 1) - 0.5), r = this.low > 0 ? 2.6 : 5.2;
            double tx = hx + Math.cos(a) * r, tz = hz + Math.sin(a) * r;
            if (!cold.grid.free((int)Math.round(tx), (int)Math.round(tz))) {
               tx = x + (hx - x) * 0.1;
               tz = z + (hz - z) * 0.1;
            }
            double roof = sky(x, z) ? 5.0 : 2.3;
            this.fly(tx, this.low > 0 ? hy + 1.0 + sway * 0.2 : Math.min(roof, hy + 4.4) + sway * 0.5, tz, 0.24 * haste);
         } else if (sky(x, z) && sky(hx, hz) && z > -38 == hz > -38) {
            // over the racks: first up, then across
            double y = this.high();
            boolean up = y > 8.3;
            this.fly(up ? hx : x, 9.2 + sway * 0.4, up ? hz : z, 0.3 * haste);
         } else if (!over) {
            int[] near = cold.grid.back((int)Math.round(x), (int)Math.round(z), false, hunter, hx, hz);
            if (near != null) {
               this.fly(near[0], this.high() > 7.6 ? 9.0 : 2.3, near[1], 0.26);
            }
         } else {
            // through doors, by the way everyone walks
            Vec3 to = cold.grid.step(x, z, hunter, hx, hz, false);
            if (to != null) {
               boolean deep = this.high() > 3.2;
               this.fly(deep ? x : to.x, 2.2 + sway * 0.15, deep ? z : to.z, 0.26 * haste);
            } else {
               this.fly(x, 2.6, z, 0.1);
            }
            return;
         }
         if (this.gap > 0 || !open || !over || Math.abs(this.high() - hy) > 6.5) {
            return;
         }
         if (this.ready(STARE) && distance < 18 && this.random.nextInt(3) == 0 && this.hasLineOfSight(hunter) && cold.others(this)) {
            this.begin(STARE, 200);
         } else if (this.ready(STOOP) && distance > 1.8 && distance < 8) {
            this.begin(STOOP, 90);
         } else if (this.ready(FAN) && distance < 5.5) {
            this.begin(FAN, 80);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         int t = this.age;
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case STOOP -> {
               if (t == 1) {
                  this.struck.clear();
                  if (hunter != null) {
                     this.turn(this.toward(hunter));
                     this.depth = Math.clamp(flat(this.getX(), this.getZ(), hunter), 2, 8);
                  }
                  this.lane = this.getYRot();
                  this.strip(this.lane, 1, 9, 16);
                  this.hear(SoundEvents.WOODEN_BUTTON_CLICK_ON, 1.6F, 1.7F);
                  this.hear(SoundEvents.BOOK_PAGE_TURN, 1.4F, 0.8F);
               }
               this.turn(this.lane);
               if (t < 16) {
                  this.setDeltaMovement(this.getDeltaMovement().scale(0.6).add(0, 0.006, 0));
               } else if (t < 30) {
                  double a = Math.toRadians(this.lane), run = 0.72, y = this.high(), left = Math.max(1.0, (this.depth - 0.6) / run - (t - 16));
                  this.setDeltaMovement(-Math.sin(a) * run, y > 0.75 ? -(y - 0.7) / left : 0, Math.cos(a) * run);
                  if (t == 16) {
                     this.hear(SoundEvents.PHANTOM_SWOOP, 1.2F, 1.5F);
                  }
                  for (ServerPlayer player : this.hunters(4.0)) {
                     if (!this.struck.contains(player.getUUID()) && player.getBoundingBox().intersects(this.getBoundingBox().inflate(0.45, 0.4, 0.45))) {
                        this.struck.add(player.getUUID());
                        float posture = Combat.posture(this);
                        if (!player.hurt(this.damageSources().mobAttack(this), this.power(0.7F)) && (Combat.posture(this) > posture + 0.1F || Combat.staggered(this))) {
                           this.act(FOLDED);
                           return;
                        }
                     }
                  }
                  if (this.horizontalCollision) {
                     this.low = 44;
                     this.done(20);
                     return;
                  }
               }
               if (t >= 30) {
                  this.low = 44;
                  this.done(24);
               }
            }
            case FAN -> {
               if (hunter != null && t < 9) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               this.setDeltaMovement(this.getDeltaMovement().multiply(0.6, 0, 0.6).add(0, Math.clamp((1.5 - this.high()) * 0.16, -0.3, 0.2), 0));
               if (t == 3 || t == 9) {
                  this.hear(SoundEvents.BOOK_PAGE_TURN, 1.5F, 0.6F);
               }
               if (t == 9) {
                  this.lane = this.getYRot();
                  if (this.stage != null) {
                     this.stage.prop("wedge", this.fx(), 0.02, this.fz(), this.lane, 14).passing(18);
                  }
               }
               if (t > 9) {
                  this.turn(this.lane);
               }
               if (t == 23) {
                  this.hear(SoundEvents.BREEZE_SHOOT, 1.0F, 1.2F);
                  double a = Math.toRadians(this.lane);
                  for (int i = 0; i < 26; i++) {
                     double b = a + (this.random.nextDouble() - 0.5) * 1.05, s = 0.35 + this.random.nextDouble() * 0.3;
                     level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.5, this.getZ(), 0, -Math.sin(b) * s, 0.0, Math.cos(b) * s, 1.0);
                  }
                  for (ServerPlayer player : this.hunters(6.0)) {
                     if (flat(this.getX(), this.getZ(), player) < 5.3 && this.off(player) < 32 && Math.abs(player.getY() - this.getY()) < 3 && this.hasLineOfSight(player) && this.burnt(player, 0.3F) && this.cold() != null) {
                        this.cold().rime(player, 1);
                     }
                  }
               }
               if (t >= 34) {
                  this.low = 36;
                  this.done(20);
               }
            }
            case STARE -> {
               this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
               if (hunter == null || !this.hasLineOfSight(hunter)) {
                  this.done(20);
                  return;
               }
               this.face(hunter.getX(), hunter.getZ(), 20.0F);
               if (t == 1 || t == 6 || t == 10) {
                  this.hear(SoundEvents.SPYGLASS_USE, 1.4F, 1.2F + t * 0.04F);
               }
               if (t % 3 == 0) {
                  circle(level, hunter.getX(), hunter.getY() + 0.12, hunter.getZ(), Math.max(0.8, 2.6 - t * 0.12), 0xE8F6FF, 14);
               }
               if (t == 14 && this.cold() != null) {
                  this.cold().stare(hunter);
                  this.hear(SoundEvents.SPYGLASS_STOP_USING, 1.6F, 1.5F);
               }
               if (t >= 24) {
                  this.done(24);
               }
            }
            default -> {
               // folded: buzzing on the floor
               if (t % 9 == 2) {
                  this.hear(SoundEvents.BOOK_PAGE_TURN, 0.7F, 1.9F);
               }
               if (t >= 60) {
                  this.setDeltaMovement(0, 0.3, 0);
                  this.done(24);
               }
            }
         }
      }

      @Override
      public boolean hurt(DamageSource source, float amount) {
         boolean shot = source.getDirectEntity() != source.getEntity() && source.getEntity() instanceof ServerPlayer, awake = !this.asleep() && this.act() != WAKE;
         boolean hurt = super.hurt(source, amount);
         if (hurt && shot && awake && this.isAlive() && this.act() != FOLDED && this.act() != REEL && !this.level().isClientSide) {
            this.act(FOLDED);
         }
         return hurt;
      }

      @Override
      protected void falling(ServerLevel level, int t) {
         if (t < 26 && t % 2 == 0) {
            level.sendParticles(ParticleTypes.SNOWFLAKE, this.getX(), this.getY() + 0.6, this.getZ(), 5, 0.7, 0.3, 0.7, 0.01);
         }
         if (t % 5 == 1 && t < 24) {
            this.hear(SoundEvents.BOOK_PAGE_TURN, 0.8F, 1.0F + t * 0.03F);
         }
         if (t == 26) {
            this.hear(SoundEvents.AMETHYST_BLOCK_HIT, 1.2F, 1.8F);
         }
      }
   }

   // ---------------------------------------------------------------- the Slump

   /** Three who froze together. The ground decides how hard it is. */
   public static final class Slump extends Floor11Mob {
      public static final int HANDS = 10, LEAN = 11, SLUSH = 12, LYING = 13;
      /** Flags: glassy from a draught, soft from a warm grate. */
      public static final int GLASS = 0, SOFT = 1;
      private int glass, soft;
      private float lane;

      public Slump(EntityType<? extends Slump> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "slump";
      }

      @Override
      protected boolean wide() {
         return true;
      }

      @Override
      protected int waking() {
         return 40;
      }

      @Override
      protected int dying() {
         return 70;
      }

      void glaze() {
         if (this.soft <= 0) {
            if (this.glass <= 0) {
               this.hear(SoundEvents.GLASS_PLACE, 1.6F, 0.5F);
            }
            this.glass = 100;
         }
      }

      @Override
      protected float softness() {
         return (this.glass > 0 ? 0.5F : this.soft > 0 ? 1.5F : 1.0F) * (this.act() == LYING ? 1.25F : 1.0F);
      }

      @Override
      protected void always(ServerLevel level) {
         super.always(level);
         if (this.asleep()) {
            return;
         }
         if (this.glass > 0) {
            this.glass--;
         }
         if (this.soft > 0) {
            this.soft--;
         }
         if (this.stage != null && Floor11.warm(this.fx(), this.fz())) {
            if (this.soft <= 0) {
               this.hear(SoundEvents.FIRE_EXTINGUISH, 1.0F, 0.6F);
            }
            this.soft = 100;
            this.glass = 0;
         }
         this.flag(GLASS, this.glass > 0);
         this.flag(SOFT, this.soft > 0);
         if (this.soft > 0 && this.tickCount % 5 == 0) {
            level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 1.6, this.getZ(), 2, 0.9, 0.7, 0.9, 0.02);
            level.sendParticles(ParticleTypes.DRIPPING_WATER, this.getX(), this.getY() + 1.4, this.getZ(), 6, 1.0, 0.8, 1.0, 0.0);
         } else if (this.tickCount % 30 == 0) {
            level.sendParticles(ParticleTypes.DRIPPING_WATER, this.getX(), this.getY() + 1.4, this.getZ(), 2, 1.0, 0.8, 1.0, 0.0);
         }
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         boolean way = this.come(hunter, 2.6, this.soft > 0 ? 1.5 : 1.0), open = this.open(hunter), sight = this.hasLineOfSight(hunter);
         if (this.tickCount % 70 == 0) {
            this.hear(SoundEvents.POWDER_SNOW_STEP, 1.6F, 0.5F);
            this.hear(SoundEvents.VILLAGER_AMBIENT, 0.25F, 0.5F);
         }
         if (this.gap > 0) {
            return;
         }
         if (!way && sight && distance < 13 && this.ready(SLUSH)) {
            // it cannot come to them
            this.begin(SLUSH, 70);
         } else if (open && distance < 4.8 && this.ready(LEAN)) {
            this.begin(LEAN, 160);
         } else if (open && distance < 3.9 && this.glass <= 0 && this.ready(HANDS)) {
            this.begin(HANDS, 80);
         } else if (open && distance > 4 && distance < 11 && this.ready(SLUSH)) {
            this.begin(SLUSH, 140);
         }
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         int t = this.age;
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case HANDS -> {
               if (hunter != null && t < 14) {
                  this.face(hunter.getX(), hunter.getZ(), 5.0F);
               }
               if (t == 1 || t == 7 || t == 13) {
                  this.hear(SoundEvents.POWDER_SNOW_BREAK, 1.6F, 0.5F + t * 0.02F);
               }
               if (t == 20) {
                  this.hear(SoundEvents.PLAYER_ATTACK_STRONG, 1.6F, 0.5F);
                  Vec3 at = this.ahead(2.4);
                  Fx.shards(level, at.x, at.y + 0.4, at.z, 20, 0.9, 0.2, COLD);
                  this.cut(0, 3.8, 140.0F, 1.1F);
               }
               if (t >= 40) {
                  this.done(20);
               }
            }
            case LEAN -> {
               if (hunter != null && t < 5) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (t == 5) {
                  this.lane = this.getYRot();
                  this.strip(this.lane, 3.4, 5, 28);
                  this.hear(SoundEvents.WARDEN_AMBIENT, 0.8F, 0.6F);
                  this.hear(SoundEvents.GLASS_HIT, 1.6F, 0.5F);
               }
               if (t > 5) {
                  this.turn(this.lane);
               }
               if (t == 33) {
                  this.hear(SoundEvents.GLASS_BREAK, 2.0F, 0.5F);
                  this.hear(SoundEvents.SNOW_BREAK, 2.0F, 0.5F);
                  for (int i = 1; i < 5; i++) {
                     Vec3 at = this.ahead(i * 1.1);
                     Fx.shards(level, at.x, at.y + 0.3, at.z, 14, 0.9, 0.3, COLD);
                     level.sendParticles(ParticleTypes.CLOUD, at.x, at.y + 0.2, at.z, 6, 0.9, 0.1, 0.9, 0.03);
                  }
                  for (ServerPlayer player : this.hunters(9.0)) {
                     if (within(player, this.getX(), this.getZ(), this.lane, 3.4, 5) && player.getY() - this.getY() < 3.0 && this.hasLineOfSight(player)) {
                        this.burnt(player, 2.3F);
                     }
                  }
                  this.act(LYING);
               }
            }
            case SLUSH -> {
               if (hunter != null && t < 6) {
                  this.face(hunter.getX(), hunter.getZ(), 14.0F);
               }
               if (t == 6) {
                  this.lane = this.getYRot();
                  this.strip(this.lane, 3, 12, 24);
                  this.hear(SoundEvents.BREEZE_INHALE, 1.6F, 0.5F);
               }
               if (t > 6) {
                  this.turn(this.lane);
                  if (t < 28 && t % 3 == 0) {
                     Vec3 at = this.ahead(3.0);
                     level.sendParticles(ParticleTypes.SNOWFLAKE, at.x, at.y + 0.8, at.z, 8, 1.0, 0.5, 1.0, 0.02);
                  }
               }
               if (t == 30) {
                  this.hear(SoundEvents.BREEZE_SHOOT, 1.8F, 0.5F);
                  double a = Math.toRadians(this.lane);
                  for (int i = 0; i < 60; i++) {
                     double side = (this.random.nextDouble() - 0.5) * 2.6, far = this.random.nextDouble() * 11 + 1;
                     Vec3 at = this.ahead(far);
                     level.sendParticles(i % 3 == 0 ? ParticleTypes.CLOUD : ParticleTypes.ITEM_SNOWBALL, at.x + Math.cos(a) * side, at.y + 0.4, at.z + Math.sin(a) * side, 1, 0.1, 0.2, 0.1, 0.02);
                  }
                  for (ServerPlayer player : this.hunters(14.0)) {
                     if (within(player, this.getX(), this.getZ(), this.lane, 3, 12) && player.getY() - this.getY() < 2.6 && this.hasLineOfSight(player) && this.burnt(player, 0.9F) && this.cold() != null) {
                        this.cold().rime(player, 2);
                     }
                  }
               }
               if (t >= 46) {
                  this.done(24);
               }
            }
            default -> {
               if (t >= 50) {
                  this.done(20);
               }
            }
         }
      }

      @Override
      protected void falling(ServerLevel level, int t) {
         if (t == 2) {
            this.hear(SoundEvents.GLASS_BREAK, 2.0F, 0.5F);
            this.hear(SoundEvents.AMETHYST_CLUSTER_BREAK, 2.0F, 0.5F);
            Fx.shards(level, this.getX(), this.getY() + 1.6, this.getZ(), 60, 1.2, 0.4, COLD);
         }
         if (t == 52) {
            this.hear(SoundEvents.SNOW_BREAK, 1.8F, 0.5F);
            for (int i = -1; i <= 1; i++) {
               double a = Math.toRadians(this.getYRot());
               level.sendParticles(ParticleTypes.ITEM_SNOWBALL, this.getX() + Math.cos(a) * i, this.getY() + 1.0, this.getZ() + Math.sin(a) * i, 40, 0.3, 0.6, 0.3, 0.03);
            }
         }
      }
   }

   // ---------------------------------------------------------------- the Understudy

   /** 35208. They have watched every operation, and have only the gestures. */
   public static final class Understudy extends Floor11Mob {
      public static final int SCALPEL = 10, SAW = 11, HOOK = 12, NEEDLE = 13, CLOSING = 14, PAUSE = 15, CALL = 16;
      /** Flags: not yet come to the stage; below half. */
      public static final int AWAY = 0, SURE = 1;
      private int gestures, last;
      private float lane;

      public Understudy(EntityType<? extends Understudy> type, Level level) {
         super(type, level);
      }

      @Override
      public String shape() {
         return "understudy";
      }

      @Override
      protected int waking() {
         return 34;
      }

      @Override
      protected int dying() {
         return 50;
      }

      void away(boolean away) {
         this.flag(AWAY, away);
      }

      @Override
      public boolean isPushable() {
         return !this.asleep() && super.isPushable();
      }

      @Override
      protected void woken(ServerLevel level) {
         this.away(false);
         this.hear(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.5F);
      }

      @Override
      protected float softness() {
         return this.act() == PAUSE || this.act() == CLOSING && this.age > 30 ? 1.25F : 1.0F;
      }

      @Override
      protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
         if (!this.flag(SURE) && this.getHealth() < this.getMaxHealth() * 0.5F) {
            this.flag(SURE, true);
            this.gestures = 0;
            this.act(CALL);
            return;
         }
         if (this.gestures >= (this.flag(SURE) ? 4 : 3)) {
            this.gestures = 0;
            this.act(PAUSE);
            return;
         }
         // from chalk mark to chalk mark, as long as one of them is near enough
         double hx = this.stage == null ? 0 : this.stage.x(hunter.getX()), hz = this.stage == null ? 0 : this.stage.z(hunter.getZ());
         double[] mark = null;
         double least = 3.0;
         for (double[] m : Floor11Shapes.MARKS) {
            double d = Math.hypot(m[0] - hx, m[1] - hz);
            if (d < least && d > 0.9) {
               least = d;
               mark = m;
            }
         }
         if (mark != null && distance > 3.0 && this.cold() != null && this.cold().grid.clear(this.fx(), this.fz(), mark[0], mark[1], 0.42)) {
            this.walk(new Vec3(mark[0], 0, mark[1]), 1.15 * this.cold().haste(this, hunter));
         } else {
            this.come(hunter, 2.4, 1.15);
         }
         if (this.tickCount % 9 == 0 && this.walkAnimation.speed() > 0.2F) {
            this.hear(SoundEvents.WOOD_STEP, 0.7F, 1.3F);
         }
         if (this.gap > 0 || !this.open(hunter)) {
            return;
         }
         List<Integer> can = new ArrayList<>();
         if (distance < 3.3 && this.ready(SCALPEL)) {
            can.add(SCALPEL);
         }
         if (distance < 4.8 && this.ready(SAW)) {
            can.add(SAW);
         }
         if (distance > 4.5 && distance < 14 && this.ready(HOOK)) {
            can.add(HOOK);
         }
         if (distance < 16 && this.ready(NEEDLE)) {
            can.add(NEEDLE);
         }
         if (this.flag(SURE) && distance < 6 && this.ready(CLOSING)) {
            can.add(CLOSING);
         }
         if (can.size() > 1) {
            can.remove(Integer.valueOf(this.last));
         }
         if (!can.isEmpty()) {
            this.last = can.get(this.random.nextInt(can.size()));
            this.gestures++;
            this.begin(this.last, switch (this.last) {
               case SCALPEL -> 40;
               case SAW -> 70;
               case HOOK -> 120;
               case NEEDLE -> 110;
               default -> 260;
            });
         }
      }

      private void tick(float pitch) {
         this.hear(SoundEvents.AMETHYST_CLUSTER_PLACE, 1.3F, pitch);
      }

      private void crumble(ServerLevel level) {
         Vec3 at = this.ahead(1.2);
         this.hear(SoundEvents.GLASS_BREAK, 0.7F, 1.5F);
         Fx.shards(level, at.x, at.y + 1.0, at.z, 14, 0.4, 0.2, COLD);
      }

      @Override
      protected void attack(ServerLevel level, int act) {
         int t = this.age;
         ServerPlayer hunter = this.nearest();
         switch (act) {
            case SCALPEL -> {
               if (t == 2) {
                  this.tick(1.6F);
               }
               if (hunter != null && t < 22) {
                  this.face(hunter.getX(), hunter.getZ(), 8.0F);
               }
               if (t == 14 || t == 24) {
                  this.hear(SoundEvents.PLAYER_ATTACK_SWEEP, 1.2F, 1.4F);
                  Vec3 at = this.ahead(1.8);
                  Fx.slash(level, at.x, at.y + 1.4, at.z, 2, 0.4, 0xE8F6FF);
                  this.cut(0, 3.2, 90.0F, 0.8F);
                  if (this.parried) {
                     // the second is lost
                     this.crumble(level);
                     this.done(26);
                     return;
                  }
               }
               if (t == 30) {
                  this.crumble(level);
               }
               if (t >= 36) {
                  this.done(12);
               }
            }
            case SAW -> {
               if (t == 2) {
                  this.tick(0.8F);
               }
               if (t > 5 && t < 19 && t % 4 == 0) {
                  this.hear(SoundEvents.AXE_SCRAPE, 1.0F, 0.6F);
               }
               if (hunter != null && t < 14) {
                  this.face(hunter.getX(), hunter.getZ(), 7.0F);
               }
               if (t == 20) {
                  this.hear(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.6F);
                  Vec3 at = this.ahead(2.6);
                  Fx.slash(level, at.x, at.y + 1.2, at.z, 4, 0.9, COLD);
                  this.cut(1.5, 5, 200.0F, 1.6F);
               }
               if (t == 32) {
                  this.crumble(level);
               }
               if (t >= 38) {
                  this.done(16);
               }
            }
            case HOOK -> {
               if (hunter != null && t < 5) {
                  this.face(hunter.getX(), hunter.getZ(), 18.0F);
               }
               if (t == 5) {
                  this.lane = this.getYRot();
                  this.strip(this.lane, 2, 14, 22);
                  this.tick(1.1F);
               }
               if (t > 5) {
                  this.turn(this.lane);
               }
               if (t == 27) {
                  this.hear(SoundEvents.TRIDENT_THROW.value(), 1.6F, 0.8F);
                  double a = Math.toRadians(this.lane), fx = -Math.sin(a), fz = Math.cos(a);
                  for (int i = 1; i < 14; i++) {
                     Vec3 at = this.ahead(i);
                     Fx.shards(level, at.x, at.y + 0.9, at.z, 3, 0.15, 0.05, COLD);
                  }
                  for (ServerPlayer player : this.hunters(17.0)) {
                     if (within(player, this.getX(), this.getZ(), this.lane, 2, 14) && Math.abs(player.getY() - this.getY()) < 2.5 && this.hasLineOfSight(player) && this.burnt(player, 0.5F)) {
                        double pull = Math.max(0.0, flat(this.getX(), this.getZ(), player) - 3.0) * 0.16;
                        player.setDeltaMovement(-fx * pull, 0.3, -fz * pull);
                        player.hurtMarked = true;
                     }
                  }
               }
               if (t == 36) {
                  this.crumble(level);
               }
               if (t >= 42) {
                  this.done(8);
               }
            }
            case NEEDLE -> {
               if (hunter != null && t < 20) {
                  this.face(hunter.getX(), hunter.getZ(), 8.0F);
               }
               if (t == 2) {
                  this.tick(1.9F);
               }
               List<ServerPlayer> all = this.hunters(17.0);
               int rings = all.size() > 2 ? 5 : 3;
               if (t >= 4 && (t - 4) % 6 == 0 && (t - 4) / 6 < rings && !all.isEmpty()) {
                  int n = (t - 4) / 6;
                  ServerPlayer at = all.get(n % all.size());
                  this.hear(SoundEvents.STONE_BUTTON_CLICK_ON, 1.4F, 1.6F);
                  this.prick(at.getX(), at.getY(), at.getZ());
               }
               if (t >= 24 + rings * 6) {
                  this.done(14);
               }
            }
            case CLOSING -> {
               double x = this.getX(), y = this.getY(), z = this.getZ();
               if (t == 1) {
                  this.mark(x, y, z, 6.0, 30, 2.2F, WARN, null);
                  this.tick(0.5F);
                  this.hear(SoundEvents.WOOD_PLACE, 1.4F, 0.6F);
               }
               if (t < 30 && t % 2 == 0) {
                  circle(level, x, y + 0.1, z, 6.0 * (1 - t / 31.0) + 0.3, WARN, 26);
               }
               if (t % 8 == 0 && t < 30) {
                  this.hear(SoundEvents.GLASS_HIT, 1.0F, 0.6F + t * 0.03F);
               }
               if (t == 31) {
                  this.hear(SoundEvents.GLASS_BREAK, 2.0F, 0.6F);
                  for (int i = 0; i < 16; i++) {
                     double a = Math.PI * i / 8;
                     Fx.shards(level, x + Math.cos(a) * 4, y + 0.4, z + Math.sin(a) * 4, 5, 0.6, 0.3, COLD);
                  }
               }
               if (t >= 72) {
                  this.done(14);
               }
            }
            case PAUSE -> {
               if (t == 1) {
                  this.hear(SoundEvents.WOOD_STEP, 1.0F, 1.1F);
               }
               if (t >= (this.flag(SURE) ? 30 : 40)) {
                  this.done(6);
               }
            }
            case CALL -> {
               if (t == 14) {
                  this.hear(SoundEvents.GLASS_HIT, 2.0F, 0.6F);
                  if (this.stage != null) {
                     this.stage.wake(7);
                  }
               }
               if (t >= 34) {
                  this.done(10);
               }
            }
            default -> this.done(10);
         }
      }

      private void prick(double x, double y, double z) {
         this.mark(x, y, z, 1.8, 24, 1.2F, WARN, () -> this.hear(SoundEvents.GLASS_BREAK, 1.2F, 1.2F));
         if (this.stage != null) {
            this.stage.prop("icicle", this.stage.x(x), Math.max(0, this.stage.y(y)), this.stage.z(z), 0, 0).passing(44);
         }
      }

      @Override
      protected void falling(ServerLevel level, int t) {
         if (t == 1) {
            this.clearFloor();
            this.crumble(level);
            if (this.cold() != null) {
               this.cold().bow(this.fx(), this.fz());
            }
         }
         if (t == 14) {
            this.hear(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.4F, 0.6F);
         }
      }

      @Override
      public void die(DamageSource source) {
         super.die(source);
         this.setYBodyRot(this.getYRot());
      }
   }
}
