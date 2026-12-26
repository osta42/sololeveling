package com.sololeveling;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The two horses nearest the coach, harnessed so long that they are one beast, with the coach's pole grown in between. */
public final class Floor07Wheeler extends Floor07Beast {
   public static final int POLE = FIRST, HEADS = FIRST + 1, WAVE = FIRST + 2, STUCK = FIRST + 3, CATCH = FIRST + 4, HANG = FIRST + 5, RUN = FIRST + 6;
   /** The wave: warned this long, then as many blocks a tick, as far. */
   public static final int WAVE_AT = 26;
   public static final double WAVE_PACE = 0.5, WAVE_FAR = 14.0;
   private final Set<UUID> washed = new HashSet<>();
   private int waves;
   /** The run along the wall: warned this long, then so many blocks a tick. */
   public static final int RUN_AT = 24;
   private static final double RUN_PACE = 0.42;
   /** How long a hunter hangs on the pole. */
   public static final int HUNG = 30;
   private int nextCatch, nextRun, halted;
   private double wayX, wayZ, wayFar, ran, lastX, lastZ;
   private boolean thrown;

   public Floor07Wheeler(EntityType<? extends Floor07Wheeler> type, Level level) {
      super(type, level);
   }

   @Override
   public String shape() {
      return "wheeler";
   }

   @Override
   protected float fallRadius() {
      return 3.5F;
   }

   @Override
   public int fallTicks() {
      return 28;
   }

   @Override
   protected float ringWide() {
      return 6.0F;
   }

   @Override
   protected float fallPower() {
      return 1.6F;
   }

   @Override
   protected boolean needsRoom() {
      return true;
   }

   @Override
   protected double pace() {
      return 0.3;
   }

   @Override
   protected void risen(ServerLevel level, boolean hit) {
      if (hit) {
         this.done(24);
      } else {
         // nobody there: the heads fall out over it
         this.act(STUCK);
      }
   }

   @Override
   protected void stand(ServerLevel level, ServerPlayer hunter, double distance) {
      float off = this.off(hunter);
      this.waves = Math.max(0, this.waves - 1);
      if (this.gap <= 0) {
         if (distance < 5.6 && off < 26.0F && this.tickCount >= this.nextCatch && Holds.can(hunter) && !Floor07Halter.tied(hunter)) {
            this.nextCatch = this.tickCount + 260;
            this.act(CATCH);
            return;
         }
         if (this.tickCount >= this.nextRun && !this.ashore() && this.track(hunter)) {
            this.nextRun = this.tickCount + 280;
            this.act(RUN);
            return;
         }
         if (distance < 3.2 && off < 40.0F && this.random.nextInt(3) > 0) {
            this.act(HEADS);
            return;
         }
         if (distance < 5.0 && off < 90.0F) {
            this.flag(1, this.random.nextBoolean());
            this.act(POLE);
            return;
         }
         if (this.waves == 0 && distance > 4.5 && distance < 14.0 && off < 12.0F && !this.ashore()) {
            this.waves = 180;
            this.act(WAVE);
            return;
         }
      }
      if (this.gap > 20 && distance < 8.0 && this.orbit(hunter.getX(), hunter.getZ(), 5.6, 0.14, true)) {
         // between blows it swings wide, broad and slow, and keeps to its water
         this.face(hunter.getX(), hunter.getZ(), 3.5F);
         return;
      }
      if (distance > 3.0) {
         this.tread(hunter, 2.9, 0.17, 4.5F);
      } else {
         this.face(hunter.getX(), hunter.getZ(), 4.5F);
      }
      if (distance > 4.5 && distance < 14.0) {
         this.face(hunter.getX(), hunter.getZ(), 3.0F);
      }
      if (this.tickCount % 14 == 0) {
         this.sound(SoundEvents.HORSE_STEP_WOOD, 1.1F, 0.45F);
      }
   }

   @Override
   protected void blow(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      switch (act) {
         case POLE -> {
            if (this.age == 1) {
               this.sound(SoundEvents.WOOD_BREAK, 1.6F, 0.5F);
            }
            if (this.age < 14 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 3.0F);
            }
            if (this.age == 22) {
               boolean there = this.inReach(5.2, 200.0F);
               int hit = this.swing(5.0, 200.0F, 1.5F);
               this.sound(SoundEvents.WOOD_HIT, 1.8F, 0.35F);
               if (there && hit == 0) {
                  // turned away, or slipped under: the pole drags the two apart
                  this.act(STUCK);
                  return;
               }
            }
            if (this.age >= 40) {
               this.done(70);
            }
         }
         case HEADS -> {
            if (this.age == 1) {
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.5F);
            }
            if (this.age == 14 || this.age == 28) {
               this.swing(3.4, 60.0F, this.age == 14 ? 0.7F : 0.9F);
               this.sound(SoundEvents.WOOD_HIT, 1.3F, 0.7F);
            }
            if (this.age >= 42) {
               this.done(44);
            }
         }
         case WAVE -> this.wave(level);
         case CATCH -> this.reach(hunter);
         case HANG -> this.hang(level);
         case RUN -> this.run(level);
         case STUCK -> {
            if (this.age == 1) {
               this.sound(SoundEvents.WOOD_BREAK, 1.4F, 0.4F);
               this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.5F);
            }
            if (this.age >= 50) {
               this.done(16);
            }
         }
         default -> this.done(10);
      }
   }

   // ---------------------------------------------------------------- caught on the pole

   /** The pole goes under, both step in, and up it comes. */
   private void reach(ServerPlayer hunter) {
      if (this.age == 1) {
         this.sound(SoundEvents.WOOD_BREAK, 1.6F, 0.4F);
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.4F);
      }
      if (this.age < 18 && hunter != null) {
         this.face(hunter.getX(), hunter.getZ(), 3.5F);
      }
      if (this.age % 4 == 0 && this.age < 22 && this.level() instanceof ServerLevel level) {
         for (int i = 2; i <= 6; i++) {
            Vec3 at = this.ahead(i);
            circle(level, at.x, this.waterY() + 0.65, at.z, 0.7, ORANGE, 5);
         }
      }
      if (this.age == 22) {
         this.sound(SoundEvents.GENERIC_SPLASH, 1.5F, 0.6F);
      }
      if (this.age >= 22 && this.age < 28) {
         Vec3 to = this.ahead(4.0);
         this.go(to.x, to.z, 0.4);
      }
      if (this.age == 23 || this.age == 25 || this.age == 27) {
         ServerPlayer first = null;
         boolean there = false;
         for (ServerPlayer player : this.hunters(8.0)) {
            double d = flat(this.getX(), this.getZ(), player);
            if (d <= 4.1 && this.off(player) <= 24.0F && Math.abs(player.getY() - this.getY()) < 2.2) {
               there = true;
               if ((first == null || d < flat(this.getX(), this.getZ(), first))) {
                  first = player;
               }
            }
         }
         if (there) {
            if (!Fight.hurt(first, this.damageSources().mobAttack(this), this.power(0.8F))) {
               // turned aside: the two pull apart over it
               this.act(STUCK);
               return;
            }
            this.thrown = false;
            if (Holds.seize(this, first, HUNG, 2.6, 2.1, this::loose)) {
               this.act(HANG);
            } else {
               Fight.throwBack(first, this.getX(), this.getZ(), Fight.blocks(this), 0.4);
               this.done(50);
            }
            return;
         }
      }
      if (this.age >= 46) {
         this.done(50);
      }
   }

   /** Someone hangs on the pole. It turns to where they are to go: another hunter, or the nearest stone. */
   private void hang(ServerLevel level) {
      ServerPlayer hunter = Holds.of(this);
      if (this.age == 1) {
         this.sound(SoundEvents.GENERIC_SPLASH, 1.6F, 0.5F);
      }
      if (!this.thrown) {
         if (this.age > 1 && hunter == null || this.age > HUNG + 10) {
            // a friend struck it, or they got away
            Holds.drop(this);
            this.act(STUCK);
            return;
         }
         double[] to = this.away(hunter);
         if (to != null) {
            this.face(to[0], to[1], 8.0F);
         }
         if (this.age % 5 == 0) {
            level.sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_WATER, this.ahead(2.6).x, this.getY() + 2.2, this.ahead(2.6).z, 8, 0.4, 0.3, 0.4, 0.0);
         }
         if (this.age == HUNG - 10) {
            this.sound(SoundEvents.WOOD_BREAK, 1.5F, 0.7F);
         }
      }
      if (this.age >= HUNG + 18) {
         this.done(64);
      }
   }

   private void loose(ServerPlayer hunter) {
      if (!this.isAlive() || this.act() != HANG) {
         return;
      }
      this.thrown = true;
      this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 1.8F, 0.5F);
      double[] to = this.away(hunter);
      double far = to == null ? 7.0 : Math.clamp(Math.hypot(to[0] - this.getX(), to[1] - this.getZ()), 5.0, 9.0);
      Holds.toss(this, hunter, far, this.power(0.5F));
   }

   /** Where to throw them, in the world's places: at a friend, else onto stone; null if there is neither. */
   private double[] away(ServerPlayer hunter) {
      ServerPlayer friend = null;
      for (ServerPlayer player : this.hunters(13.0)) {
         if (player != hunter && flat(this.getX(), this.getZ(), player) > 3.0 && this.hasLineOfSight(player) && (friend == null || player.distanceToSqr(this) < friend.distanceToSqr(this))) {
            friend = player;
         }
      }
      if (friend != null) {
         return new double[] {friend.getX(), friend.getZ()};
      }
      double x = this.fx(this.getX()), z = this.fz(this.getZ()), least = 1e9;
      double[] best = null;
      for (int cz = (int)z - 9; cz <= z + 9; cz++) {
         for (int cx = (int)x - 9; cx <= x + 9; cx++) {
            double d = Math.hypot(cx - x, cz - z);
            if (d > 4.5 && d < least && d < 9.0 && Floor07Water.kind(cx, cz) == Floor07Water.DRY && Floor07Water.room(cx, cz)) {
               least = d;
               best = new double[] {this.wx(cx), this.wz(cz)};
            }
         }
      }
      return best;
   }

   // ---------------------------------------------------------------- along the wall

   /** Looks for a long straight way through water that passes near the hunter, along a wall rather than in the open. */
   private boolean track(ServerPlayer hunter) {
      double x = this.fx(this.getX()), z = this.fz(this.getZ()), hx = this.fx(hunter.getX()), hz = this.fz(hunter.getZ()), top = 3.0;
      if (!this.inWater(hunter.getX(), hunter.getZ())) {
         return false;
      }
      boolean found = false;
      for (int i = 0; i < 24; i++) {
         double a = Math.PI * 2 * i / 24, dx = Math.cos(a), dz = Math.sin(a), walls = 0.0;
         int n = 0;
         while (n < 17) {
            double px = x + dx * (n + 1), pz = z + dz * (n + 1);
            int cx = (int)Math.round(px), cz = (int)Math.round(pz);
            if (!Floor07Water.room(cx, cz) || !Floor07Water.wet(cx, cz)) {
               break;
            }
            n++;
            int near = 9;
            for (int k = 2; k < near; k++) {
               for (int s = -1; s <= 1; s += 2) {
                  if (!Floor07Water.walks((int)Math.round(px + dz * s * k), (int)Math.round(pz - dx * s * k))) {
                     near = k;
                  }
               }
            }
            walls += (9 - near) / 7.0;
         }
         if (n < 9) {
            continue;
         }
         double along = Math.clamp((hx - x) * dx + (hz - z) * dz, 0.0, n), past = Math.hypot(x + dx * along - hx, z + dz * along - hz);
         if (past > 4.4 || along < 2.0) {
            continue; // its wave would miss them
         }
         double score = n * 0.2 + walls / n * 5.0;
         if (score > top) {
            top = score;
            this.wayX = dx;
            this.wayZ = dz;
            this.wayFar = n - 1.0;
            found = true;
         }
      }
      return found;
   }

   /** Heads down, along the wall as fast as it can, and the water stands up on both sides of it. */
   private void run(ServerLevel level) {
      if (this.age == 1) {
         ServerPlayer hunter = this.nearest();
         if (hunter == null || !this.track(hunter)) {
            this.done(10);
            return;
         }
         this.washed.clear();
         this.ran = 0.0;
         this.halted = 0;
         this.sound(SoundEvents.CONDUIT_DEACTIVATE, 1.6F, 0.9F);
         this.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), 1.6F, 0.4F);
      }
      double dx = this.wayX, dz = this.wayZ;
      this.face(this.getX() + dx * 10.0, this.getZ() + dz * 10.0, 11.0F);
      if (this.age < RUN_AT) {
         if (this.age % 4 == 0) {
            // both edges of the water it will throw up
            for (double far = 2.0; far <= this.wayFar + 2.0; far += 2.0) {
               for (int s = -1; s <= 1; s += 2) {
                  double px = this.getX() + dx * far + dz * s * 4.4, pz = this.getZ() + dz * far - dx * s * 4.4;
                  if (this.inWater(px, pz)) {
                     circle(level, px, this.waterY() + 0.6, pz, 0.35, ORANGE, 3);
                  }
               }
            }
            this.sound(SoundEvents.HORSE_STEP_WOOD, 1.4F, 0.4F);
         }
         this.lastX = this.getX();
         this.lastZ = this.getZ();
         return;
      }
      if (this.age == RUN_AT) {
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.0F, 0.45F);
      }
      double went = Math.hypot(this.getX() - this.lastX, this.getZ() - this.lastZ);
      this.lastX = this.getX();
      this.lastZ = this.getZ();
      this.ran += went;
      this.halted = went < 0.08 && this.age > RUN_AT + 5 ? this.halted + 1 : 0;
      if (this.ran >= this.wayFar || this.halted > 5 || this.age > RUN_AT + 60 || this.ashore()) {
         this.done(44);
         return;
      }
      this.go(this.getX() + dx * 3.0, this.getZ() + dz * 3.0, RUN_PACE);
      if (this.age % 4 == 0) {
         this.sound(SoundEvents.HORSE_STEP_WOOD, 1.3F, 0.5F);
         level.sendParticles(net.minecraft.core.particles.ParticleTypes.SPLASH, this.getX() + dx * 1.5, this.waterY() + 0.6, this.getZ() + dz * 1.5, 24, 1.6, 0.2, 1.6, 0.2);
      }
      for (ServerPlayer player : this.hunters(9.0)) {
         double px = player.getX() - this.getX(), pz = player.getZ() - this.getZ(), along = px * dx + pz * dz, across = px * dz - pz * dx;
         if (this.washed.contains(player.getUUID())) {
            continue;
         }
         if (Math.abs(across) < 1.8 && along > -0.6 && along < 2.4 && Math.abs(player.getY() - this.getY()) < 2.4) {
            // under its feet
            this.washed.add(player.getUUID());
            if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.3F))) {
               Fight.throwBack(player, this.getX() - dx, this.getZ() - dz, Fight.blocks(this), 0.4);
            }
         } else if (Math.abs(across) <= 4.6 && Math.abs(along - (2.0 - Math.abs(across) * 0.55)) <= 1.0 && player.getY() <= this.waterY() + 0.75 && this.inWater(player.getX(), player.getZ())
            && Floor07Water.straight(this.fx(this.getX()), this.fz(this.getZ()), this.fx(player.getX()), this.fz(player.getZ()), true)) {
            this.washed.add(player.getUUID());
            if (this.burnt(player, 0.8F)) {
               Fight.throwBack(player, this.getX(), this.getZ(), Fight.blocks(this) * 0.8, 0.34);
            }
         }
      }
   }

   /** A front of water nine wide runs on before it: over nothing dry, and not through walls. */
   private void wave(ServerLevel level) {
      if (this.age == 1) {
         this.washed.clear();
         this.sound(SoundEvents.CONDUIT_DEACTIVATE, 1.6F, 0.7F);
      }
      if (this.age == WAVE_AT) {
         this.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 2.0F, 0.5F);
      }
      double front = 2.0 + (this.age - WAVE_AT) * WAVE_PACE;
      if (this.age >= WAVE_AT && front <= WAVE_FAR) {
         double yaw = Math.toRadians(this.getYRot()), fx = -Math.sin(yaw), fz = Math.cos(yaw);
         for (ServerPlayer player : this.hunters(20.0)) {
            double dx = player.getX() - this.getX(), dz = player.getZ() - this.getZ(), along = dx * fx + dz * fz, across = dx * fz - dz * fx;
            if (Math.abs(along - front) > 0.8 || Math.abs(across) > 4.6 || player.getY() > this.waterY() + 0.75 || !this.inWater(player.getX(), player.getZ()) || this.washed.contains(player.getUUID())) {
               continue;
            }
            if (!Floor07Water.straight(this.fx(player.getX() - fx * along), this.fz(player.getZ() - fz * along), this.fx(player.getX()), this.fz(player.getZ()), true)) {
               continue; // behind something
            }
            this.washed.add(player.getUUID());
            if (this.burnt(player, 1.2F)) {
               Fight.throwBack(player, player.getX() - fx, player.getZ() - fz, Fight.blocks(this), 0.34);
            }
         }
      }
      if (front > WAVE_FAR + 6.0) {
         this.done(40);
      }
   }
}
