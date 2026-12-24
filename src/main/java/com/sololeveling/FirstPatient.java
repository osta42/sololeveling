package com.sololeveling;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The First Patient, floor 20: the king the Citadel was built to keep alive. One: frail, in the bed that was his throne,
 * fed by four tubes that guard him while they hold. Two: a knight of crystal whose armour is chipped away. Three: in the
 * Void, winged and too large to reach but for his heart, which lies open after each great attack.
 */
public final class FirstPatient extends DeepBoss {
   public static final int BED = 1, KNIGHT = 2, RISEN = 3;
   public static final int BURSTS = 10, CROSS = 11, SHELL = 12;
   public static final int CLEAVE = 20, SWEEP = 21, LUNGE = 22, QUAKE = 23, BEDS = 24, TEAR = 25;
   public static final int ARISE = 30, VOLLEY = 31, HANDS = 32, CROWN = 33, OPEN = 34;
   private static final int VIOLET = 0xB070FF;
   /** The island's edge as it stands, and what it has been worn down to at each step. */
   private static final double[] EDGE = {60.0, 28.0, 22.5, 17.5};
   /** How much of his health each form ends at. */
   private static final float FIRST_END = 0.74F, SECOND_END = 0.40F;
   private final List<HallProp> feeds = new ArrayList<>();
   private final Deque<int[]> crumbling = new ArrayDeque<>();
   private int last, step, warn;
   private double ring;
   private boolean dark;
   private Vec3 aim = Vec3.ZERO;

   public FirstPatient(EntityType<? extends FirstPatient> type, Level level) {
      super(type, level, BossEvent.BossBarColor.PURPLE);
   }

   @Override
   protected EntityDimensions getDefaultDimensions(Pose pose) {
      return switch (this.form()) {
         case RISEN -> EntityDimensions.fixed(6.0F, 6.0F).withEyeHeight(3.0F);
         case KNIGHT -> EntityDimensions.fixed(2.0F, 5.0F).withEyeHeight(4.3F);
         default -> EntityDimensions.fixed(3.0F, 4.6F).withEyeHeight(3.6F);
      };
   }

   private Vec3 at(double x, double y, double z) {
      return new Vec3(this.home.getX() + 0.5 + x, this.home.getY() + y, this.home.getZ() + 0.5 + z);
   }

   /** Whether he is fought where he belongs, and not where someone summoned him. */
   private boolean inHall() {
      return Pocket.is(this.level()) && this.home.getY() == Halls.Y && Halls.of(Pocket.floorAt((ServerLevel)this.level(), this.home.getX())) == Halls.CATHEDRAL;
   }

   @Override
   protected float floorHealth() {
      return this.form() == BED ? this.getMaxHealth() * FIRST_END : this.form() == KNIGHT ? this.getMaxHealth() * SECOND_END : 0.0F;
   }

   @Override
   protected boolean canReel() {
      int act = this.act();
      return super.canReel() && act != SHELL && act != TEAR && act != ARISE && this.form() == KNIGHT || this.form() == BED && act != SLEEP && act != WAKE && act != SHELL;
   }

   @Override
   protected void spent(ServerLevel level) {
      this.clearFloor();
      if (this.form() == BED) {
         this.act(SHELL);
         this.say("boss.solo_leveling.patient.shell");
         this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 4.0F, 0.5F);
      } else {
         this.act(TEAR);
         this.say("boss.solo_leveling.patient.tear");
         this.sound(SoundEvents.WARDEN_ROAR, 5.0F, 0.5F);
      }
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.act() == SHELL || this.act() == TEAR || this.act() == ARISE) {
         return super.hurt(source, source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY) ? amount : 0.0F);
      }
      if (!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (this.form() == BED) {
            // every tube that still holds feeds him back a fifth of the blow
            amount *= 1.0F - 0.2F * this.feeds.size();
         } else if (this.form() == KNIGHT) {
            for (int i = 0; i < 4; i++) {
               amount *= this.flag(i) ? 1.08F : 1.0F;
            }
         } else {
            amount *= this.act() == OPEN ? 1.0F + 0.12F * (4 - this.feeds.size()) : 0.2F;
         }
      }
      boolean hurt = super.hurt(source, amount);
      if (hurt && this.form() == KNIGHT && this.level() instanceof ServerLevel level) {
         // a plate goes at every fifth of the way
         float way = (this.getMaxHealth() * FIRST_END - this.getHealth()) / (this.getMaxHealth() * (FIRST_END - SECOND_END));
         for (int i = 0; i < 4; i++) {
            if (!this.flag(i) && way > 0.2F * (i + 1)) {
               this.flag(i, true);
               Fx.shards(level, this.getX(), this.getY() + 3.4, this.getZ(), 70, 0.7, 0.6, VIOLET);
               this.sound(SoundEvents.AMETHYST_CLUSTER_BREAK, 4.0F, 0.5F);
               this.sound(SoundEvents.GLASS_BREAK, 2.0F, 0.5F);
            }
         }
      }
      return hurt;
   }

   private void feed(ServerLevel level, int kind, double x, double y, double z, int index) {
      Vec3 p = this.at(x, y, z);
      this.feeds.add(HallProp.place(level, kind, p.x, p.y, p.z, index));
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void always(ServerLevel level) {
      if (this.act() == SLEEP) {
         if (this.age == 1 && this.inHall()) {
            Vec3 bed = this.at(0, 14, -49);
            this.moveTo(bed.x, bed.y, bed.z, 0.0F, 0.0F);
         }
         if (this.age == 2) {
            double y = this.getY() - this.home.getY(), z = this.getZ() - this.home.getZ() - 0.5;
            this.feed(level, HallProp.FEED, -6, y, z + 1, 0);
            this.feed(level, HallProp.FEED, 6, y, z + 1, 1);
            this.feed(level, HallProp.FEED, -9, y, z - 4, 2);
            this.feed(level, HallProp.FEED, 9, y, z - 4, 3);
         }
         ServerPlayer near = this.nearest();
         if (this.age > 10 && near != null && near.distanceToSqr(this) < 52.0 * 52.0) {
            this.act(WAKE);
            this.say("boss.solo_leveling.patient.wake");
            this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 5.0F, 0.4F);
         }
         return;
      }
      if (this.form() == KNIGHT && this.tickCount % 20 == 0 && this.inHall()) {
         // the island must be there when he tears free
         Floors.hold(level, Halls.middle(level, Halls.VOID));
      }
      int fed = this.feeds.size();
      this.feeds.removeIf(HallProp::isRemoved);
      if (this.feeds.size() < fed && this.form() != KNIGHT) {
         this.say(this.feeds.isEmpty() ? "boss.solo_leveling.patient.unfed" : "boss.solo_leveling.patient.cut");
         this.sound(SoundEvents.WARDEN_HURT, 3.0F, 0.5F);
      }
      if (this.form() != RISEN) {
         this.setNoGravity(this.form() == BED);
         if (this.form() == BED) {
            this.setDeltaMovement(Vec3.ZERO);
         }
         return;
      }
      this.setNoGravity(true);
      this.setDeltaMovement(Vec3.ZERO);
      if (this.feeds.isEmpty() && !this.dark && this.act() != ARISE) {
         // the last tube is cut: the Citadel overhead goes dark
         this.dark = true;
         this.flag(8, true);
         HallProp hall = HallProp.near(level, HallProp.VOID, this.home, 6.0);
         if (hall != null) {
            hall.state(hall.state() | 1);
         }
         this.say("boss.solo_leveling.patient.dark");
         level.playSound(null, this.home, SoundEvents.BEACON_DEACTIVATE, SoundSource.HOSTILE, 8.0F, 0.4F);
      }
      for (ServerPlayer player : level.players()) {
         // off the edge is no death: he lets go of nobody
         if (player.isAlive() && player.getY() < this.home.getY() - 14 && player.getY() > this.home.getY() - 90 && Math.hypot(player.getX() - this.home.getX(), player.getZ() - this.home.getZ()) < 120) {
            Vec3 back = this.at(0, 0.2, 5);
            player.teleportTo(level, back.x, back.y, back.z, player.getYRot(), player.getXRot());
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0.0F;
            if (!player.isSpectator() && !player.isCreative()) {
               this.burnt(player, 0.6F);
            }
         }
      }
      this.edge(level);
   }

   /** The island wears away in three steps, each shown first. */
   private void edge(ServerLevel level) {
      if (!this.inHall()) {
         return;
      }
      float share = this.getHealth() / (this.getMaxHealth() * SECOND_END);
      if (this.warn == 0 && this.step < 3 && share < 0.78F - 0.25F * this.step && this.act() != ARISE) {
         this.warn = 90;
         this.say("boss.solo_leveling.patient.edge");
         level.playSound(null, this.home, SoundEvents.WARDEN_DIG, SoundSource.HOSTILE, 6.0F, 0.4F);
      }
      if (this.warn > 0) {
         double r = EDGE[this.step + 1];
         if (this.warn % 4 == 0) {
            circle(level, this.home.getX() + 0.5, this.home.getY() + 0.2, this.home.getZ() + 0.5, r, 0xFF4060, (int)(r * 4));
         }
         if (--this.warn == 0) {
            this.step++;
            List<int[]> out = new ArrayList<>();
            for (int x = -46; x <= 46; x++) {
               for (int z = -46; z <= 46; z++) {
                  double d = Math.hypot(x, z);
                  if (d > r && d <= EDGE[this.step - 1]) {
                     out.add(new int[] {x, z, (int)(d * 100)});
                  }
               }
            }
            out.sort((a, b) -> b[2] - a[2]);
            this.crumbling.addAll(out);
            level.playSound(null, this.home, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.HOSTILE, 6.0F, 0.4F);
         }
      }
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      BlockState air = Blocks.AIR.defaultBlockState();
      for (int i = 0; i < 50 && !this.crumbling.isEmpty(); i++) {
         int[] c = this.crumbling.poll();
         for (int y = -50; y < 44; y++) {
            pos.set(this.home.getX() + c[0], this.home.getY() + y, this.home.getZ() + c[1]);
            BlockState was = level.getBlockState(pos);
            if (!was.isAir()) {
               if (y == -1 && i % 9 == 0) {
                  level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, was), pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5, 12, 0.6, 0.4, 0.6, 0.1);
               }
               level.setBlock(pos, air, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
            }
         }
      }
   }

   // ---------------------------------------------------------------- choosing

   private int pick(List<Integer> can) {
      if (can.size() > 1) {
         can.remove(Integer.valueOf(this.last));
      }
      return this.last = can.get(this.random.nextInt(can.size()));
   }

   @Override
   protected void idle(ServerLevel level) {
      ServerPlayer target = this.nearest();
      if (target == null) {
         return;
      }
      if (this.form() == BED) {
         if (this.gap <= 0) {
            this.act(this.pick(new ArrayList<>(List.of(BURSTS, CROSS))));
         }
         return;
      }
      if (this.form() == RISEN) {
         this.hover(0.12);
         if (this.gap <= 0) {
            this.act(this.pick(new ArrayList<>(List.of(VOLLEY, HANDS, CROWN))));
         }
         return;
      }
      this.face(target.getX(), target.getZ(), 10.0F);
      double d = flat(this.getX(), this.getZ(), target);
      if (this.gap <= 0) {
         List<Integer> can = new ArrayList<>();
         if (d < 6.0) {
            can.add(CLEAVE);
            can.add(SWEEP);
         }
         if (d > 5.0 && d < 16.0) {
            can.add(LUNGE);
         }
         if (d > 4.0) {
            can.add(QUAKE);
         }
         if (this.inHall() && this.flag(0)) {
            can.add(BEDS);
         }
         if (!can.isEmpty()) {
            this.aim = target.position();
            this.act(this.pick(can));
            return;
         }
      }
      if (d > 3.6) {
         this.getNavigation().moveTo(target, 1.0);
      } else {
         this.getNavigation().stop();
      }
   }

   /** Drifts towards the place he hangs at, outside the island's north rim. */
   private void hover(double speed) {
      this.go(this.at(0, 10.0 + Math.sin(this.tickCount * 0.05) * 0.8, -40), speed);
      this.face(this.home.getX() + 0.5, this.home.getZ() + 0.5, 20.0F);
   }

   private void go(Vec3 to, double speed) {
      Vec3 way = to.subtract(this.position());
      this.setPos(this.position().add(way.scale(speed)));
   }

   private void spike(ServerLevel level, double x, double y, double z, double radius, int ticks) {
      this.mark(x, y, z, radius, ticks, 0.95F, VIOLET, () -> {
         HallProp.passing(level, HallProp.SPIKE, x, y, z, this.random.nextInt(4), 34);
         level.playSound(null, x, y, z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 2.0F, 0.5F);
      });
   }

   /** The height of the floor under a point: the stair counts. */
   private double ground(ServerLevel level, double x, double z, double from) {
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int y = Mth.floor(from) + 2; y > Mth.floor(from) - 18; y--) {
         if (level.getBlockState(pos.set(Mth.floor(x), y, Mth.floor(z))).blocksMotion()) {
            return y + 1.0;
         }
      }
      return from;
   }

   // ---------------------------------------------------------------- what he does

   @Override
   protected void playing(ServerLevel level, int act) {
      int t = this.age;
      ServerPlayer target = this.nearest();
      if (target != null && (act == CLEAVE && t < 20 || act == SWEEP && t < 15 || act == LUNGE && t < 17 || act == QUAKE && t < 18)) {
         this.face(target.getX(), target.getZ(), 5.0F);
         this.aim = target.position();
      }
      switch (act) {
         case WAKE -> {
            if (t >= 50) {
               this.done(20);
            }
         }
         case BURSTS -> {
            if (t == 6 || t == 24 || t == 42) {
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 4.0F, 0.5F);
               for (ServerPlayer player : this.hunters(110.0)) {
                  this.spike(level, player.getX(), this.ground(level, player.getX(), player.getZ(), player.getY()), player.getZ(), 2.3, 22);
                  for (int i = 0; i < 3; i++) {
                     double a = this.random.nextDouble() * 6.283, r = 4.0 + this.random.nextDouble() * 5.0, x = player.getX() + Math.cos(a) * r, z = player.getZ() + Math.sin(a) * r;
                     this.spike(level, x, this.ground(level, x, z, player.getY()), z, 2.0, 26);
                  }
               }
            }
            if (t >= 70) {
               this.done(26 + 6 * (4 - this.feeds.size()));
            }
         }
         case CROSS -> {
            // a line of crystal runs at each hunter from his bed, and one across their path
            if (t == 8) {
               for (ServerPlayer player : this.hunters(110.0)) {
                  Vec3 way = player.position().subtract(this.position()).multiply(1, 0, 1), dir = way.normalize();
                  double far = way.length() + 8.0;
                  for (double s = 5.0; s < far; s += 3.4) {
                     double x = this.getX() + dir.x * s, z = this.getZ() + dir.z * s;
                     this.spike(level, x, this.ground(level, x, z, Math.max(this.getY(), player.getY())), z, 1.9, 18 + (int)(s * 0.8));
                  }
                  for (int i = -2; i <= 2; i++) {
                     double x = player.getX() - dir.z * i * 3.4, z = player.getZ() + dir.x * i * 3.4;
                     this.spike(level, x, this.ground(level, x, z, player.getY()), z, 1.8, 62);
                  }
               }
            }
            if (t >= 84) {
               this.done(24 + 6 * (4 - this.feeds.size()));
            }
         }
         case SHELL -> this.shell(level, t);
         case CLEAVE -> {
            if (t == 4) {
               this.sound(SoundEvents.AMETHYST_BLOCK_RESONATE, 3.0F, 0.6F);
            }
            if (t == 24) {
               this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.5F);
               this.swing(6.6, 80.0F, 1.35F);
               Vec3 at = this.ahead(4.5);
               Fx.ring(level, at.x, at.y + 0.2, at.z, VIOLET);
               Fx.shards(level, at.x, at.y + 0.5, at.z, 40, 0.9, 0.5, VIOLET);
            }
            if (t >= 46) {
               this.done(18);
            }
         }
         case SWEEP -> {
            if (t == 18) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.5F);
               this.swing(6.2, 230.0F, 1.0F);
               for (int i = -3; i <= 3; i++) {
                  double a = Math.toRadians(this.getYRot() + i * 32);
                  Fx.slash(level, this.getX() - Math.sin(a) * 4.8, this.getY() + 1.6, this.getZ() + Math.cos(a) * 4.8, 2, 0.3, 0xD0A0FF);
               }
            }
            if (t >= 36) {
               this.done(14);
            }
         }
         case LUNGE -> {
            if (t == 20) {
               this.sound(SoundEvents.TRIDENT_RIPTIDE_3.value(), 2.0F, 0.6F);
            }
            if (t >= 20 && t < 27) {
               Vec3 to = this.ahead(1.7);
               this.move(net.minecraft.world.entity.MoverType.SELF, new Vec3(to.x - this.getX(), 0.0, to.z - this.getZ()));
               Fx.motes(level, this.getX(), this.getY() + 1.5, this.getZ(), 6, 0.6, 0.02, VIOLET);
               if (this.swing(3.4, 110.0F, 1.1F) > 0) {
                  this.age = 27;
               }
            }
            if (t >= 40) {
               this.done(16);
            }
         }
         case QUAKE -> {
            if (t == 22) {
               this.sound(SoundEvents.ANVIL_LAND, 2.0F, 0.4F);
               for (int i = -1; i <= 1; i++) {
                  double a = Math.toRadians(this.getYRot() + i * 24), dx = -Math.sin(a), dz = Math.cos(a);
                  for (int s = 0; s < 7; s++) {
                     double x = this.getX() + dx * (3.5 + s * 3.0), z = this.getZ() + dz * (3.5 + s * 3.0);
                     this.spike(level, x, this.ground(level, x, z, this.getY()), z, 1.7, 8 + s * 4);
                  }
               }
            }
            if (t >= 48) {
               this.done(18);
            }
         }
         case BEDS -> {
            if (t == 10) {
               this.dropBeds(level);
            }
            if (t >= 56) {
               this.done(16);
            }
         }
         case TEAR -> this.tear(level, t);
         case ARISE -> {
            this.hover(0.05);
            if (t >= 80) {
               this.act(this.pick(new ArrayList<>(List.of(VOLLEY, HANDS))));
            }
         }
         case VOLLEY -> {
            this.hover(0.12);
            if (t == 14 || t == 34 || t == 54) {
               this.sound(SoundEvents.ENDER_DRAGON_FLAP, 5.0F, 0.6F);
               List<Vec3> spots = new ArrayList<>();
               this.hunters(120.0).forEach(player -> spots.add(player.position()));
               for (int i = 0; i < 9; i++) {
                  double a = this.random.nextDouble() * 6.283, r = Math.sqrt(this.random.nextDouble()) * Math.min(30.0, EDGE[this.step]);
                  spots.add(this.at(Math.cos(a) * r, 0, Math.sin(a) * r));
               }
               for (Vec3 spot : spots) {
                  double y = this.home.getY();
                  this.mark(spot.x, y, spot.z, 2.2, 24, 0.8F, 0xD0A8FF, () -> {
                     HallProp.passing(level, HallProp.SPIKE, spot.x, y, spot.z, 4, 26);
                     level.playSound(null, spot.x, y, spot.z, SoundEvents.AMETHYST_CLUSTER_BREAK, SoundSource.HOSTILE, 1.5F, 0.8F);
                  });
               }
            }
            if (t >= 84) {
               this.act(OPEN);
            }
         }
         case HANDS -> {
            this.hover(0.12);
            if (t % 16 == 8 && t < 72) {
               for (ServerPlayer player : this.hunters(120.0)) {
                  Vec3 spot = player.position();
                  double y = this.home.getY();
                  HallProp.passing(level, HallProp.HAND, spot.x, y, spot.z, 26, 60);
                  this.mark(spot.x, y, spot.z, 2.0, 26, 0.55F, 0xFF80C0, () -> {
                     this.sound(SoundEvents.RAVAGER_ATTACK, 3.0F, 0.5F);
                     for (ServerPlayer caught : this.hunters(160.0)) {
                        if (flat(spot.x, spot.z, caught) < 2.0 && caught.getY() < y + 3.0) {
                           caught.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.LEVITATION, 26, 3, false, false));
                           caught.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOW_FALLING, 70, 0, false, false));
                        }
                     }
                  });
               }
            }
            if (t >= 108) {
               this.act(OPEN);
            }
         }
         case CROWN -> {
            this.hover(0.12);
            if (t == 2) {
               this.sound(SoundEvents.BEACON_POWER_SELECT, 5.0F, 0.5F);
               this.say("boss.solo_leveling.patient.crown");
            }
            // three rings of light close over the island from his side: jump them
            int in = t - 26;
            if (in >= 0 && in < 135) {
               int wave = in / 45, w = in % 45;
               this.ring = 6.0 + w * 1.55;
               double x = this.home.getX() + 0.5, z = this.home.getZ() + 0.5 - 34;
               if (w == 0) {
                  this.sound(SoundEvents.TRIDENT_THUNDER.value(), 3.0F, 0.7F + wave * 0.1F);
               }
               if (w % 2 == 0) {
                  this.wave(level, x, z);
               }
               for (ServerPlayer player : this.hunters(140.0)) {
                  if (Math.abs(flat(x, z, player) - this.ring) < 0.95 && player.getY() < this.home.getY() + 0.7 && player.getY() > this.home.getY() - 2) {
                     this.burnt(player, 0.7F);
                  }
               }
            }
            if (t >= 164) {
               this.act(OPEN);
            }
         }
         case OPEN -> {
            // spent, he falls across the rim with his heart bare
            if (t < 90 + 14 * (4 - this.feeds.size())) {
               this.go(this.at(0, 0.2, -Math.min(29.0, EDGE[this.step] + 1.0)), 0.16);
               if (t == 12) {
                  this.sound(SoundEvents.WARDEN_HEARTBEAT, 6.0F, 0.5F);
                  this.say("boss.solo_leveling.patient.open");
               }
               if (t % 20 == 0) {
                  this.sound(SoundEvents.WARDEN_HEARTBEAT, 5.0F, 0.6F);
                  Fx.motes(level, this.getX(), this.getY() + 3.0, this.getZ(), 20, 1.4, 0.05, 0xE0B8FF);
               }
            } else {
               this.sound(SoundEvents.WARDEN_ROAR, 4.0F, 0.6F);
               this.done(26);
            }
         }
         default -> this.done(10);
      }
   }

   private void wave(ServerLevel level, double x, double z) {
      var dust = new net.minecraft.core.particles.DustParticleOptions(Vec3.fromRGB24(0xF0D080).toVector3f(), 2.4F);
      for (ServerPlayer player : level.players()) {
         // only the stretch near each hunter: the ring is a hundred blocks round
         double a = Math.atan2(player.getZ() - z, player.getX() - x);
         for (int i = -26; i <= 26; i++) {
            double b = a + i * 0.9 / this.ring;
            level.sendParticles(player, dust, true, x + Math.cos(b) * this.ring, this.home.getY() + 0.35, z + Math.sin(b) * this.ring, 1, 0.0, 0.1, 0.0, 0.0);
         }
      }
   }

   /** Out of the bed and into the crystal. */
   private void shell(ServerLevel level, int t) {
      if (t % 4 == 0) {
         Fx.shards(level, this.getX(), this.getY() + 2.5, this.getZ(), 20, 1.6, 0.2, VIOLET);
      }
      if (t == 1 && this.inHall()) {
         // the island is laid out of sight while the knight is fought
         Halls.begin(level, Halls.VOID);
      }
      if (t == 46) {
         this.sound(SoundEvents.GLASS_BREAK, 5.0F, 0.4F);
         this.sound(SoundEvents.WARDEN_ROAR, 4.0F, 0.7F);
         this.feeds.forEach(HallProp::discard);
         this.feeds.clear();
         this.form(KNIGHT);
         this.setNoGravity(false);
         if (this.inHall()) {
            Vec3 at = this.at(0, 0, -26);
            this.moveTo(at.x, at.y, at.z, 0.0F, 0.0F);
            HallProp hall = HallProp.near(level, HallProp.CATHEDRAL, this.home, 6.0);
            if (hall != null) {
               hall.state(hall.state() | 1 << 24);
            }
         }
         Fx.ring(level, this.getX(), this.getY() + 0.2, this.getZ(), VIOLET);
         Fx.shards(level, this.getX(), this.getY() + 2.5, this.getZ(), 90, 1.0, 0.6, VIOLET);
      }
      if (t >= 80) {
         this.done(10);
      }
   }

   /** The three hung beds nearest each hunter let go. */
   private void dropBeds(ServerLevel level) {
      HallProp hall = HallProp.near(level, HallProp.CATHEDRAL, this.home, 6.0);
      if (hall == null) {
         return;
      }
      int fallen = hall.state();
      this.say("boss.solo_leveling.patient.beds");
      for (ServerPlayer player : this.hunters(90.0)) {
         for (int n = 0; n < 3; n++) {
            int best = -1;
            double near = 26.0;
            for (int i = 0; i < 22; i++) {
               Vec3 bed = this.at(-0.5 - 13 + 26 * Sculpt.hash(i, 1, 21), 0, -0.5 + 36 - 62 * (i + Sculpt.hash(i, 2, 21)) / 22);
               double d = flat(bed.x, bed.z, player);
               if ((fallen & 1 << i) == 0 && d < near) {
                  near = d;
                  best = i;
               }
            }
            if (best < 0) {
               break;
            }
            fallen |= 1 << best;
            int bed = best;
            Vec3 at = this.at(-0.5 - 13 + 26 * Sculpt.hash(bed, 1, 21), 0, -0.5 + 36 - 62 * (bed + Sculpt.hash(bed, 2, 21)) / 22);
            this.mark(at.x, at.y, at.z, 2.6, 26 + n * 8, 1.1F, 0xC02030, () -> {
               level.playSound(null, at.x, at.y, at.z, SoundEvents.ANVIL_LAND, SoundSource.HOSTILE, 2.0F, 0.5F);
               level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF, at.x, at.y + 0.5, at.z, 20, 1.0, 0.3, 1.0, 0.05);
            });
         }
      }
      hall.state(fallen);
   }

   /** The window breaks, the roof lifts, the floor tears free. */
   private void tear(ServerLevel level, int t) {
      this.setDeltaMovement(0.0, this.getDeltaMovement().y, 0.0);
      boolean hall = this.inHall();
      if (hall && t % 3 == 0) {
         Halls.broken = true;
         BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
         for (int i = 0; i < 34; i++) {
            // out of the round window first, then the vault over the nave
            boolean window = t < 70;
            int x = this.random.nextInt(32) - 16, y = window ? 26 + this.random.nextInt(31) : 46 + this.random.nextInt(20), z = window ? -64 : 40 - this.random.nextInt(90);
            pos.set(this.home.getX() + x, this.home.getY() + y, this.home.getZ() + z);
            BlockState was = level.getBlockState(pos);
            if (!was.isAir()) {
               level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
               level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(net.minecraft.core.particles.ParticleTypes.BLOCK, was), pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 14, 0.5, 0.5, 0.5, 0.1);
            }
         }
      }
      if (t % 20 == 1) {
         this.sound(SoundEvents.GENERIC_EXPLODE.value(), 5.0F, 0.4F);
         this.sound(SoundEvents.GLASS_BREAK, 5.0F, 0.4F);
      }
      if (t < 130) {
         return;
      }
      this.form(RISEN);
      this.clearFloor();
      if (hall) {
         Halls.finish(level, Halls.VOID);
         BlockPos cathedral = this.home;
         this.home = Halls.middle(level, Halls.VOID);
         HallProp.place(level, HallProp.VOID, this.home.getX(), this.home.getY(), this.home.getZ(), 0);
         int n = 0;
         for (ServerPlayer player : List.copyOf(level.players())) {
            if (Math.abs(player.getX() - cathedral.getX()) < 60 && Math.abs(player.getZ() - cathedral.getZ()) < 90) {
               Vec3 to = this.at(-4 + n++ % 5 * 2, 0.1, 8);
               player.teleportTo(level, to.x, to.y, to.z, 180.0F, -10.0F);
               player.fallDistance = 0.0F;
            }
         }
         Floors.deepen(20, this.home.offset(0, 0, 8), this.home.offset(0, 0, 3));
      }
      Vec3 from = this.at(0, -26, -44);
      this.moveTo(from.x, from.y, from.z, 0.0F, 0.0F);
      double r = 19.0;
      for (int i = 0; i < 4; i++) {
         double a = Math.PI * (0.12 + 0.76 * i / 3.0);
         this.feed(level, HallProp.ANCHOR, Math.cos(a) * r * 0.82, 0, Math.sin(a) * r * 0.82, i);
      }
      this.act(ARISE);
      this.say("boss.solo_leveling.patient.risen");
      this.sound(SoundEvents.ENDER_DRAGON_GROWL, 8.0F, 0.4F);
   }

   @Override
   public void remove(RemovalReason reason) {
      if (!this.level().isClientSide) {
         this.feeds.forEach(HallProp::discard);
      }
      super.remove(reason);
   }
}
