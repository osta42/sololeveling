package com.sololeveling;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The Blot, Lord of the Blank Page: the last drop of the bottle, which stood up and took the pen. The lines it draws can be
 * cut while they are wet. Dry they are cover from the one thing no blade can stop: when it tips itself out.
 */
public final class GateE7Blot extends GateLord {
   public static final int STROKE = FIRST, STOP = FIRST + 1, SPATTER = FIRST + 2, LINE = FIRST + 3, BEAST = FIRST + 4, SPILL = FIRST + 5, HOLLOW = FIRST + 6;
   /** The Spill: when it breaks, how fast it runs out over the floor and how far. Then how long it is empty. */
   public static final int BREAKS = 34, EMPTY = 80;
   public static final double PACE = 0.5, FAR = 11.0;
   private int sinceSpill, sinceLine = 160, sinceSpatter = 60, sinceBeast = 200, last, stuck;
   private int drawnLines;
   private double fromX, fromZ;
   private final Set<UUID> hit = new HashSet<>();

   public GateE7Blot(EntityType<? extends GateE7Blot> type, Level level) {
      super(type, level, BossEvent.BossBarColor.WHITE);
   }

   @Override
   public String shape() {
      return "blot";
   }

   @Override
   protected double throwing() {
      return 4.5;
   }

   private GateE7Ink ink() {
      return this.stage instanceof GateStage gate ? GateE7.ink(gate) : null;
   }

   /** Empty, there is nothing to it but its outline. */
   @Override
   public boolean hurt(DamageSource source, float amount) {
      return super.hurt(source, !this.level().isClientSide && this.act() == HOLLOW ? amount * 1.5F : amount);
   }

   @Override
   protected boolean canReel() {
      return this.act() != SPILL && this.act() != HOLLOW && super.canReel();
   }

   // ---------------------------------------------------------------- what it does

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      this.sinceSpill++;
      this.sinceLine++;
      this.sinceSpatter++;
      this.sinceBeast++;
      // it keeps to its own ground
      if (this.stage != null && this.tickCount % 5 == 0) {
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()) - GateE7Place.MIDDLE, far = Math.hypot(x, z);
         if (far > GateE7Place.GROUND) {
            this.setDeltaMovement(-x / far * 0.3, this.getDeltaMovement().y, -z / far * 0.3);
         }
      }
      if (this.tickCount % 70 == 30 && this.act() == REST) {
         this.sound(SoundEvents.SLIME_SQUISH, 1.0F, 0.5F);
      }
   }

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      GateE7Ink ink = this.ink();
      if (this.gap <= 0 && ink != null) {
         if (this.sinceSpill > 320 && ink.anyDry() || this.sinceSpill > 700) {
            this.act(SPILL);
            return;
         }
         if (this.sinceLine > (this.phase() >= 2 ? 190 : 230) && this.last != LINE && distance > 2.4) {
            this.act(LINE);
            return;
         }
         if (this.sinceBeast > 520 && this.stage.group(GateE7.DRAWN).size() < this.phase() && this.last != BEAST) {
            this.act(BEAST);
            return;
         }
         if (this.sinceSpatter > 170 && distance > 3.4 && this.last != SPATTER) {
            this.act(SPATTER);
            return;
         }
         if (distance < 4.2) {
            this.act(this.last == STROKE && this.getRandom().nextInt(3) > 0 ? STOP : STROKE);
            return;
         }
      }
      double x = this.getX(), z = this.getZ();
      this.stalk(hunter, 3.3, 1.15);
      // a line of its own in its way: it takes it back
      if (distance > 4.4 && Math.hypot(x - this.xo, z - this.zo) < 0.03) {
         if (++this.stuck > 30 && ink != null) {
            this.stuck = 0;
            GateE7Ink.Line line = ink.near(x, z, 3.2);
            if (line != null) {
               ink.drop(line);
            }
         }
      } else {
         this.stuck = Math.max(0, this.stuck - 1);
      }
   }

   private void over(int act, int gap) {
      this.last = act;
      this.done(this.phase() >= 2 ? Math.max(10, gap - 10) : gap);
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case STROKE -> {
            if (this.age == 1) {
               this.sound(SoundEvents.INK_SAC_USE, 1.6F, 0.6F);
            }
            if (hunter != null && this.age < 14) {
               this.face(hunter.getX(), hunter.getZ(), 8.0F);
            }
            if (this.age == 17) {
               this.lunge(0.36, 0.0);
            }
            if (this.age == 18) {
               this.swing(4.6, 150.0F, 1.0F);
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 1.6F, 0.6F);
               this.sound(SoundEvents.SLIME_ATTACK, 1.6F, 0.7F);
               GateE7Ink ink = this.ink();
               double yaw = Math.toRadians(this.getYRot() + 90.0F);
               for (int i = -5; ink != null && i <= 5; i++) {
                  double a = yaw + i * 0.22;
                  ink.splash(this.getX() + Math.cos(a) * 3.8, this.getY() + 1.3, this.getZ() + Math.sin(a) * 3.8, 3, 0.1);
               }
            }
            if (this.age >= 42) {
               this.over(STROKE, 24);
            }
         }
         case STOP -> {
            if (this.age == 1) {
               this.sound(SoundEvents.TRIDENT_RETURN, 1.4F, 0.7F);
               Vec3 at = hunter != null && flat(this.getX(), this.getZ(), hunter) < 4.4 ? hunter.position() : this.ahead(2.8);
               this.face(at.x, at.z, 180.0F);
               Vec3 there = this.ahead(Math.clamp(Math.hypot(at.x - this.getX(), at.z - this.getZ()), 2.0, 3.4));
               this.markExactly(there.x, this.getY(), there.z, 1.9, 20, 1.3F, GateE7.RED, () -> {
                  this.sound(SoundEvents.TRIDENT_HIT_GROUND, 2.0F, 0.6F);
                  this.sound(SoundEvents.SLIME_BLOCK_FALL, 2.0F, 0.6F);
                  GateE7Ink ink = this.ink();
                  if (ink != null) {
                     ink.splash(there.x, there.y + 0.3, there.z, 26, 0.7);
                  }
               });
            }
            if (this.age >= 48) {
               this.over(STOP, 22);
            }
         }
         case SPATTER -> this.spatter(hunter);
         case LINE -> this.line(hunter);
         case BEAST -> this.beast(level);
         case SPILL -> this.spill(level);
         case HOLLOW -> {
            if (this.age == 1) {
               this.stage.say("hollow");
            }
            if (this.age == EMPTY - 20) {
               this.sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.6F, 0.6F);
            }
            if (this.age >= EMPTY) {
               this.over(HOLLOW, 14);
            }
         }
         default -> this.done(10);
      }
   }

   private void spatter(ServerPlayer hunter) {
      if (this.stage == null) {
         this.done(20);
         return;
      }
      if (hunter != null && this.age < 18) {
         this.face(hunter.getX(), hunter.getZ(), 8.0F);
      }
      if (this.age == 1) {
         this.sinceSpatter = 0;
      }
      if (this.age % 5 == 1 && this.age < 18) {
         this.sound(SoundEvents.SLIME_SQUISH_SMALL, 1.8F, 0.7F + this.age * 0.03F);
      }
      if (this.age == 18) {
         this.sound(SoundEvents.SLIME_JUMP, 1.8F, 0.7F);
         List<ServerPlayer> all = this.hunters(26.0);
         for (int i = 0; i < 5; i++) {
            Vec3 at;
            if (!all.isEmpty() && (i == 0 || i == 3)) {
               at = all.get(i == 0 ? 0 : all.size() - 1).position();
            } else {
               double a = Math.toRadians(this.getYRot() + 90.0F) + (this.getRandom().nextDouble() - 0.5) * 2.0, r = 3.0 + 6.0 * this.getRandom().nextDouble();
               at = new Vec3(this.getX() + Math.cos(a) * r, 0.0, this.getZ() + Math.sin(a) * r);
            }
            double x = this.stage.x(at.x), z = this.stage.z(at.z), y = GateE7Place.feet(x, z);
            int falls = 18 + i * 5;
            Vec3 there = this.stage.world(x, y, z);
            this.mark(there.x, there.y, there.z, 1.0, falls, 0.7F, GateE7.RED, () -> this.sound(SoundEvents.SLIME_BLOCK_HIT, 1.6F, 0.7F));
            this.stage.prop("drop", x, y, z, i * 70.0F, falls).passing(falls + 34);
         }
      }
      if (this.age >= 46) {
         this.over(SPATTER, 26);
      }
   }

   // ---------------------------------------------------------------- lines

   private void line(ServerPlayer hunter) {
      GateE7Ink ink = this.ink();
      if (ink == null) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.sinceLine = 0;
         this.sound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 2.0F, 0.5F);
      }
      if (hunter != null && this.age < 24) {
         this.face(hunter.getX(), hunter.getZ(), 7.0F);
      }
      if (this.age == 14) {
         this.sound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 2.0F, 0.6F);
      }
      if (this.age == 26) {
         double x = this.stage.x(this.getX()), z = this.stage.z(this.getZ()), a = Math.toRadians(this.getYRot() + 90.0F);
         boolean two = this.phase() >= 2, behind = hunter != null && !two && flat(this.getX(), this.getZ(), hunter) < 6.0 && this.getRandom().nextInt(3) == 0;
         boolean drawn = false;
         if (hunter != null && (two || behind)) {
            // round behind the hunter's back
            double hx = this.stage.x(hunter.getX()), hz = this.stage.z(hunter.getZ());
            drawn = ink.draw(hx, hz, Math.atan2(hz - z, hx - x), 3.4, 7);
         }
         if (!drawn || two) {
            double far = hunter == null ? 6.0 : flat(this.getX(), this.getZ(), hunter);
            drawn |= ink.draw(x, z, a, Math.clamp(far * 0.55, 2.3, 4.6), 5);
         }
         if (drawn && ++this.drawnLines <= 2) {
            this.stage.say("line");
         }
      }
      // then it wipes its pen: whoever gets through has it to themselves
      if (this.age == 44 || this.age == 60) {
         this.sound(SoundEvents.BRUSH_GENERIC, 1.4F, 0.7F);
      }
      if (this.age >= 88) {
         this.over(LINE, 14);
      }
   }

   // ---------------------------------------------------------------- a beast

   private void beast(ServerLevel level) {
      if (!(this.stage instanceof GateStage gate)) {
         this.done(20);
         return;
      }
      if (this.age == 1) {
         this.sinceBeast = 0;
      }
      if (this.age % 9 == 1 && this.age < 40) {
         this.sound(SoundEvents.UI_CARTOGRAPHY_TABLE_TAKE_RESULT, 1.6F, 0.8F + this.age * 0.01F);
      }
      if (this.age == 40) {
         double a = Math.toRadians(this.getYRot() + 90.0F);
         for (int k = 0; k < 14; k++) {
            double by = a + (k % 2 == 0 ? 1 : -1) * k * 0.24, x = this.stage.x(this.getX()) + Math.cos(by) * 2.8, z = this.stage.z(this.getZ()) + Math.sin(by) * 2.8;
            Vec3 at = this.stage.world(x, GateE7Place.TOP, z);
            if (GateE7Place.free(x, z, gate.arrangement) && Math.hypot(x, z - GateE7Place.MIDDLE) < GateE7Place.GROUND && this.ink().near(at.x, at.z, 1.6) == null) {
               GateE7Beast one = gate.add(GateE7.DRAWN, GateE7.scrawl(), x, GateE7Place.stands(x, z, 1.0), z, this.getYRot());
               if (one != null) {
                  GateStage.worthless(one);
                  one.rouse();
                  this.ink().splash(at.x, at.y + 0.3, at.z, 20, 0.5);
               }
               break;
            }
         }
      }
      if (this.age >= 56) {
         this.over(BEAST, 20);
      }
   }

   // ---------------------------------------------------------------- the Spill

   private void spill(ServerLevel level) {
      GateE7Ink ink = this.ink();
      if (ink == null) {
         this.done(20);
         return;
      }
      this.getNavigation().stop();
      if (this.age == 1) {
         this.hit.clear();
         this.stage.say("spill");
         this.sound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 2.5F, 0.6F);
      }
      if (this.age < BREAKS) {
         if (this.age % 3 == 1) {
            circle(level, this.getX(), this.getY() + 0.15, this.getZ(), FAR, GateE7.RED, 90);
            circle(level, this.getX(), this.getY() + 0.15, this.getZ(), FAR * this.age / BREAKS, GateE7.RED, 40);
         }
         if (this.age % 8 == 0) {
            this.sound(SoundEvents.SLIME_SQUISH, 2.0F, 0.5F + this.age * 0.015F);
         }
         return;
      }
      if (this.age == BREAKS) {
         this.sinceSpill = 0;
         this.fromX = this.getX();
         this.fromZ = this.getZ();
         this.stage.prop("spill", this.stage.x(this.fromX), GateE7Place.TOP, this.stage.z(this.fromZ), 0, 0).passing(70);
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.5F, 0.5F);
         this.sound(SoundEvents.GENERIC_SPLASH, 2.5F, 0.5F);
      }
      double before = (this.age - BREAKS - 1) * PACE, now = before + PACE;
      for (ServerPlayer player : ink.caught(this.fromX, this.fromZ, before - 0.3, Math.min(FAR, now + 0.4))) {
         if (this.hit.add(player.getUUID()) && this.burnt(player, 1.2F)) {
            Fight.throwBack(player, this.fromX, this.fromZ, 5.0, 0.35);
         }
      }
      for (GateE7Ink.Line line : List.copyOf(ink.lines)) {
         if (!line.dry && line.parts.stream().anyMatch(p -> Math.hypot(p.getX() - this.fromX, p.getZ() - this.fromZ) <= now)) {
            ink.wash(line);
         }
      }
      if (now >= FAR) {
         this.act(HOLLOW);
      }
   }

   // ---------------------------------------------------------------- Overleaf: a red gate's second phase

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         this.sound(SoundEvents.BOOK_PAGE_TURN, 3.0F, 0.5F);
         this.sound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 2.5F, 0.5F);
      }
      if (this.age == 28) {
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.5F, 0.5F);
         for (ServerPlayer player : this.hunters(6.0)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 5.0, 0.35);
         }
         this.sinceLine = 400;
         this.sinceBeast = 460;
      }
   }

   @Override
   protected int dying() {
      return 80;
   }
}
