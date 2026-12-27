package com.hollowcrown;

import com.mojang.authlib.GameProfile;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/**
 * Part of a captain's check ({@link ChoirCheck}, {@link WestgateCheck}): he waits while a hunter stands just out of his
 * waking distance and further off, in plain sight; he wakes for one within it, and for a blow from beyond it. The hunter here
 * can be hurt: no creature ever picks the check's other hunters as a target, so they never showed that he began by himself.
 */
final class WaitCheck {
   private static final int LOOK = 300;
   private final ServerLevel level;
   private final WasteSite site;
   private final LordGround.Fight f;
   private final double wakes;
   private final double[] far;
   private final BiConsumer<Boolean, String> check;
   private final ServerPlayer hunter;
   private int part, t, began;
   private boolean anew, seen;
   private double angle, up;
   private Mob old;

   WaitCheck(ServerLevel level, WasteSite site, ServerPlayer other, double wakes, BiConsumer<Boolean, String> check) {
      this.level = level;
      this.site = site;
      this.f = LordGround.fight(site);
      this.wakes = wakes;
      this.far = new double[] {wakes + 0.6, wakes + 2.5, wakes + 4.5, wakes + 6.5, wakes + 9};
      this.check = check;
      this.hunter = new ServerPlayer(level.getServer(), level, new GameProfile(UUID.nameUUIDFromBytes("WaitHunter".getBytes()), "WaitHunter"), net.minecraft.server.level.ClientInformation.createDefault());
      this.hunter.connection = other.connection;
      try {
         var safe = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
         safe.setAccessible(true);
         safe.setInt(this.hunter, 0);
      } catch (ReflectiveOperationException e) {
         check.accept(false, "the hunter cannot be made one who can be hurt: " + e);
      }
      this.hunter.setGameMode(GameType.SURVIVAL);
      this.hunter.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100000);
      this.hunter.setHealth(100000);
   }

   /** Exactly this far from him, where there is room and he sees the hunter. */
   private boolean stand(Mob lord, double off) {
      if (this.stand(lord, off, this.angle, this.up)) {
         return true;
      }
      for (double dy = 0; dy <= 4; dy += 0.5) {
         for (int a = 0; a < 360; a += 10) {
            for (int side = -1; side <= 1; side += 2) {
               if (this.stand(lord, off, Math.toRadians(a), dy * side)) {
                  this.angle = Math.toRadians(a);
                  this.up = dy * side;
                  return true;
               }
            }
         }
      }
      return false;
   }

   private boolean stand(Mob lord, double off, double a, double dy) {
      double flat = Math.sqrt(off * off - dy * dy);
      Vec3 p = lord.position().add(flat * Math.cos(a), dy, flat * Math.sin(a));
      this.hunter.moveTo(p.x, p.y, p.z, 0, 0);
      this.hunter.setDeltaMovement(0, 0, 0);
      this.hunter.invulnerableTime = 0;
      return this.level.noCollision(this.hunter) && lord.hasLineOfSight(this.hunter);
   }

   private void renew() {
      this.level.players().remove(this.hunter);
      this.old = this.f.body;
      if (this.old != null) {
         this.old.discard();
      }
      this.anew = true;
      this.t = 0;
   }

   private void next() {
      this.part++;
      this.t = 0;
   }

   /** One tick; true when all has been asked, with a new, whole captain waiting. */
   boolean run() {
      Mob lord = this.f.body;
      if (this.anew) {
         if (lord == null || lord == this.old || !lord.isAlive()) {
            if (this.t++ > 400) {
               this.check.accept(false, "no new captain has risen in twenty seconds");
               return true;
            }
            return false;
         }
         this.anew = false;
         this.t = 0;
      }
      if (this.part > this.far.length + 1) {
         return true;
      }
      if (this.t == 0) {
         if (!this.level.players().contains(this.hunter)) {
            this.level.players().add(this.hunter);
         }
         this.seen = true;
         this.began = -1;
      }
      boolean out = this.part < this.far.length;
      double off = out ? this.far[this.part] : this.part == this.far.length ? this.far[2] : this.wakes - 1;
      this.seen &= this.stand(lord, off);
      if (this.began < 0 && this.f.begun) {
         this.began = this.t;
      }
      if (out) {
         if (this.began >= 0 || this.t == LOOK) {
            this.check.accept(this.began < 0 && this.seen && lord.getTarget() == null && lord.getHealth() == lord.getMaxHealth(),
                  String.format("a hunter in plain sight %.1f blocks off for fifteen seconds: he waits, whole%s%s", off, this.seen ? "" : " (NOT SEEN ALL THE TIME)", this.began < 0 ? "" : " (BEGUN AFTER " + this.began + " TICKS)"));
            this.next();
            if (this.began >= 0) {
               this.renew();
            }
            return false;
         }
      } else if (this.part == this.far.length) {
         if (this.t == 5) {
            lord.invulnerableTime = 0;
            lord.hurt(this.level.damageSources().playerAttack(this.hunter), 50);
         } else if (this.t == 25) {
            this.check.accept(this.began >= 5, String.format("struck by this hunter from %.1f blocks off he begins", off));
            this.next();
            this.renew();
            return false;
         }
      } else if (this.began >= 0 || this.t == LOOK) {
         this.check.accept(this.began >= 0 && this.f.struck.isEmpty(), String.format("a hunter %.1f blocks off and no blow struck: he begins%s", off, this.began < 0 ? " NOT" : " after " + this.began + " ticks"));
         this.next();
         this.renew();
         return false;
      }
      this.t++;
      return false;
   }
}
