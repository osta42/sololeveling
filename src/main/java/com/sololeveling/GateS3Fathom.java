package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Old Fathom, the Lamp Below (docs/gates/s3-parted-sea.md, section 9): he holds the sea open for the last one across, and is a danger to anyone who is not that one. */
public final class GateS3Fathom extends GateLord {
   public static final int THRUST = 10, ROUND = 11, BOOT = 12, CAST = 13, HAUL = 14, HOLD = 15, LURE = 16, SNAP = 17, INTO = 18, WALL = 19, THROUGH = 20, DRAW = 21, CLOAK = 22, CRUSH = 23, WAVE = 24, CHOKE = 25, KNEEL = 26,
      LURK = 27, EMERGE = 28, GAZE = 29;
   /** Flags: his net is thrown, he is behind the skin, his spear is off its hand, he came in a hold or a hunt (a shorter entrance), the blow was parried, he looks back to the shore. */
   public static final int BARE = 0, WALLED = 1, THROWN = 2, SHORT = 3, FOILED = 4, HEED = 5;
   private static final int ORANGE = GateS3Run.ORANGE, GOLD = 0xFFE6A0;
   private final int[] cool = new int[32];
   private final Set<UUID> struck = new HashSet<>();
   private final Map<UUID, Float> blows = new HashMap<>();
   private final List<FloorProp> nets = new ArrayList<>();
   private int last, bare, far, wallSide = 1, wallFor, kneel, warn, fish = 600, outside, gazed, shutParts;
   private int lost;
   private float cameWith;
   private double wx, wz, wy, dx, dz, waveZ;
   private boolean foiled, down, first = true;
   private Vec3 aim = Vec3.ZERO;
   private ServerPlayer caught;

   public GateS3Fathom(EntityType<? extends GateS3Fathom> type, Level level) {
      super(type, level, BossEvent.BossBarColor.WHITE);
   }

   @Override
   public String shape() {
      return "fathom";
   }

   @Override
   public float scale() {
      return 2.0F;
   }

   /** Without his gate (put up for a picture, or by a command) he only stands as he was told to. */
   @Override
   protected void customServerAiStep() {
      if (this.stage instanceof GateStage) {
         super.customServerAiStep();
      }
   }

   private GateS3Run run() {
      return GateS3Run.of(this.stage);
   }

   private GateStage gate() {
      return (GateStage)this.stage;
   }

   private boolean hunt() {
      return this.gate().clear == GateRoll.Clear.HUNT && !this.down;
   }

   /** Behind the skin of the sea: only his lamp is seen. */
   public boolean walled() {
      return this.flag(WALLED);
   }

   private double lx() {
      return this.stage.x(this.getX());
   }

   private double lz() {
      return this.stage.z(this.getZ());
   }

   private double bed(double z) {
      return Math.round(GateS3Sea.bed(z));
   }

   private void put(double x, double y, double z) {
      Vec3 at = this.stage.world(x, y, z);
      this.setDeltaMovement(Vec3.ZERO);
      this.fallDistance = 0.0F;
      this.setPos(at.x, at.y, at.z);
   }

   private void look(double x, double z) {
      float yaw = GateS3Run.yaw(x, z);
      this.setYRot(yaw);
      this.yBodyRot = yaw;
      this.setYHeadRot(yaw);
   }

   // ---------------------------------------------------------------- what he is made of

   @Override
   protected int waking() {
      return this.stage != null && this.gate().clear == GateRoll.Clear.HUNT ? 2 : this.flag(SHORT) ? 90 : 130;
   }

   @Override
   protected int turns() {
      return 100;
   }

   @Override
   protected int dying() {
      return 120;
   }

   @Override
   protected boolean canReel() {
      return super.canReel() && !this.walled() && !this.noPhysics;
   }

   @Override
   protected boolean untouched(DamageSource source) {
      return super.untouched(source) || this.walled();
   }

   @Override
   protected void act(int act) {
      this.foiled = false;
      this.struck.clear();
      if (act != HAUL && act != HOLD) {
         this.caught = null;
      }
      if (this.level() instanceof ServerLevel) {
         this.flag(FOILED, false);
         this.flag(THROWN, act == HAUL || act == HOLD);
         if (act != INTO && act != WALL && act != THROUGH && act != LURK && act != EMERGE) {
            this.solid();
         }
         if (this.act() == CRUSH && act != CRUSH && this.stage != null && !this.stage.won) {
            this.gate().mood(0);
         }
      }
      super.act(act);
   }

   /** He has weight again, and stands on the road, whatever broke his move. */
   private void solid() {
      if (this.noPhysics && this.stage != null) {
         double z = this.lz(), x = this.lx(), west = this.run().limit(-1, z) + 3.5, east = this.run().limit(1, z) - 3.5;
         x = west > east ? this.run().middle(z) : Math.clamp(x, west, east);
         this.put(x, this.bed(z) + 0.1, z);
      }
      this.noPhysics = false;
      this.setNoGravity(false);
      this.flag(WALLED, false);
   }

   private void ghost() {
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   @Override
   protected void parried(ServerPlayer player) {
      this.foiled = true;
      this.flag(FOILED, true);
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (source.getEntity() instanceof ServerPlayer player && !this.level().isClientSide) {
         float off = this.off(player);
         int act = this.act();
         if (act == SNAP && this.age > 12 && off < 70) {
            amount *= 1.33F;
         } else if (act == KNEEL || act == CHOKE) {
            amount *= 1.15F;
         } else if (this.bare > 0 && off > 110) {
            amount *= 1.25F;
         }
         float before = this.getHealth();
         boolean hit = super.hurt(source, amount);
         if (hit) {
            this.blows.merge(player.getUUID(), Math.max(0, before - this.getHealth()), Float::sum);
         }
         return hit;
      }
      return super.hurt(source, amount);
   }

   @Override
   public void die(DamageSource source) {
      if (!this.level().isClientSide && this.stage != null) {
         Holds.drop(this);
         this.solid();
         this.clearFloor();
         this.unlit();
         this.nets.forEach(FloorProp::discard);
         this.nets.clear();
      }
      super.die(source);
   }

   /** He was never anybody: water runs out of the suit, and that is all. */
   @Override
   protected void tickDeath() {
      this.deathTime++;
      if (this.level() instanceof ServerLevel level) {
         if (this.deathTime > 86 && this.deathTime % 3 == 0) {
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 0.8, this.getZ(), 14, 1.0, 0.4, 1.0, 0.05);
         }
         if (this.deathTime >= this.dying()) {
            this.remove(RemovalReason.KILLED);
         }
      }
   }

   @Override
   protected SoundEvent getAmbientSound() {
      return null;
   }

   @Override
   protected SoundEvent getHurtSound(DamageSource source) {
      return SoundEvents.CHAIN_HIT;
   }

   @Override
   protected SoundEvent getDeathSound() {
      return null;
   }

   // ---------------------------------------------------------------- every tick

   @Override
   protected void always(ServerLevel level) {
      super.always(level);
      if (this.stage == null) {
         return;
      }
      for (int i = 0; i < this.cool.length; i++) {
         this.cool[i] = Math.max(0, this.cool[i] - 1);
      }
      if (this.bare > 0 && --this.bare == 0) {
         this.flag(BARE, false);
      }
      this.nets.removeIf(FloorProp::isRemoved);
      if (this.act() == WAKE) {
         this.entrance(level);
      }
      float health = this.getHealth() / this.getMaxHealth();
      int phase = this.phase();
      if (phase >= 3 && this.act() != TURN) {
         // behind the hunters the road falls shut, terrace by terrace
         float[] at = {0.34F, 0.27F, 0.20F, 0.13F};
         if (this.shutParts < 4 && health <= at[this.shutParts]) {
            this.shut(this.shutParts++);
         }
      } else if (phase == 1 && !this.hunt() && --this.fish <= 0 && !this.hunters(60).isEmpty() && this.act() != TURN && this.act() != WAKE) {
         this.fish = 600;
         ServerPlayer hunter = this.nearest();
         if (hunter != null && this.stage.z(hunter.getZ()) < -52) {
            this.run().called(this, this.getRandom().nextBoolean() ? 1 : -1, Math.clamp(this.stage.z(hunter.getZ()) + 6, -98, -58), hunter.position(), 18, false, 1.0, 0.5F);
         }
      }
      // his boots
      if (this.act() == REST && this.walkAnimation.speed() > 0.1F && this.tickCount % 17 == 0) {
         this.sound(SoundEvents.ANVIL_LAND, 0.35F, 0.5F);
         level.sendParticles(ParticleTypes.CLOUD, this.getX(), this.getY() + 0.1, this.getZ(), 6, 1.0, 0.05, 1.0, 0.02);
      }
   }

   private void shut(int part) {
      double z = GateS3Sea.AT[part], y = GateS3Sea.UP[part] + 8;
      this.run().foam(part, GateS3Sea.SHUT, 200);
      this.flag(HEED, true);
      this.stage.after(24, () -> this.flag(HEED, false));
      this.stage.sound(SoundEvents.LIGHTNING_BOLT_THUNDER, 0, y, z, 8.0F, 0.5F);
      for (ServerPlayer player : this.stage.everyone()) {
         player.playNotifySound(SoundEvents.BREEZE_SHOOT, net.minecraft.sounds.SoundSource.AMBIENT, 1.0F, 0.4F);
      }
      this.stage.after(part == 0 ? 60 : 200, () -> {
         if (this.stage.won) {
            // the ending shuts the sea itself
            return;
         }
         this.run().move(part, GateS3Sea.SHUT, 200, false);
         this.stage.after(170, () -> {
            for (ServerPlayer player : this.stage.everyone()) {
               double at = this.stage.z(player.getZ());
               if (!this.stage.won && !player.isSpectator() && at > GateS3Sea.end(GateS3Sea.first(part + 1)) - 1) {
                  this.run().carry(player);
               }
            }
         });
      });
   }

   /** He comes out of the wall, the sea running off him. */
   private void entrance(ServerLevel level) {
      if (this.gate().clear == GateRoll.Clear.HUNT) {
         return;
      }
      int t = this.age + (this.flag(SHORT) ? 40 : 0);
      this.look(-1, 0);
      Vec3 skin = this.stage.world(this.run().edge(1, -78) - 0.5, 3, -78);
      if (t == 20 || t == 34) {
         this.stage.sound(SoundEvents.ANVIL_LAND, 34, 2, -78, 1.2F, 0.5F);
      }
      if (t == 60) {
         this.stage.sound(SoundEvents.BREEZE_INHALE, 28, 6, -78, 5.0F, 0.4F);
      }
      if (t > 56 && t < 96 && t % 3 == 0) {
         level.sendParticles(ParticleTypes.SPLASH, skin.x, skin.y, skin.z, 40, 0.5, 3.0, 2.2, 0.2);
         level.sendParticles(ParticleTypes.CLOUD, skin.x, skin.y - 2.6, skin.z, 6, 0.5, 0.2, 2.4, 0.02);
      }
      if (t == 80) {
         this.stage.sound(SoundEvents.GENERIC_SPLASH, 28, 3, -78, 5.0F, 0.5F);
         this.stage.sound(SoundEvents.PLAYER_SPLASH_HIGH_SPEED, 28, 3, -78, 5.0F, 0.4F);
         this.run().lamp(-78, 0, true, true);
      }
      if (t == 104 || t == 118) {
         this.sound(SoundEvents.ANVIL_LAND, 1.0F, 0.5F);
         Fx.ring(level, this.getX(), this.getY() + 0.1, this.getZ(), 0x8A9A90);
      }
      if (t == 125) {
         this.sound(SoundEvents.BELL_BLOCK, 2.0F, 0.5F);
      }
      if (t == 84) {
         // whoever stands where he comes out is set aside
         for (ServerPlayer player : this.hunters(9)) {
            Fight.throwBack(player, this.getX(), this.getZ(), 5, 0.4);
         }
      }
   }

   // ---------------------------------------------------------------- the choice

   @Override
   protected void fight(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.hunt()) {
         this.hunting(level, hunter, distance);
         return;
      }
      if (this.first) {
         this.first = false;
         if (this.gate().red) {
            this.act(INTO);
            return;
         }
      }
      if (this.stage.z(hunter.getZ()) > -46) {
         // he waits for them below: he never leaves the floor
         if (Math.hypot(this.lx(), this.lz() + 84) > 3 && this.tickCount % 10 == 0) {
            Vec3 at = this.stage.world(0, 0, -84);
            this.getNavigation().moveTo(at.x, at.y, at.z, 1.0);
         }
         return;
      }
      if (this.gate().clear == GateRoll.Clear.HOLD && distance > 10) {
         Vec3 at = this.stage.world(0, 0, -67.5);
         if (this.tickCount % 10 == 0) {
            this.getNavigation().moveTo(at.x, at.y, at.z, 1.0);
         }
      } else {
         this.stalk(hunter, 5.0, 1.0);
      }
      this.far = distance > 9 ? this.far + 1 : 0;
      if (this.gap <= 0) {
         this.choose(hunter, distance, true);
      }
   }

   private void choose(ServerPlayer hunter, double d, boolean floor) {
      int phase = floor ? this.phase() : 1;
      boolean wide = floor && (phase >= 2 || this.gate().red), calm = floor && !this.run().moving(4) && this.nets.isEmpty();
      List<int[]> all = new ArrayList<>();
      if (phase >= 3 && this.run().child && this.gazed == 0 && calm) {
         this.gazed = 1;
         this.act(GAZE);
         return;
      }
      if (d < 9) {
         all.add(new int[]{THRUST, 5});
      }
      if (d < 8 && d > 2) {
         all.add(new int[]{ROUND, 4});
      }
      if (d < 5.4) {
         all.add(new int[]{BOOT, 5});
      }
      if (d > 7 || this.hunters(28).size() > 1) {
         all.add(new int[]{CAST, this.far > 120 ? 14 : 4});
      }
      if (phase < 3 && d < 17 && d > 4) {
         all.add(new int[]{LURE, 5});
      }
      if (wide && phase < 3 && calm) {
         all.add(new int[]{INTO, this.far > 120 ? 14 : 5});
      }
      if (phase >= 2 && calm) {
         all.add(new int[]{DRAW, 5});
      }
      if (wide && phase < 3 && d < 16 && calm) {
         all.add(new int[]{CLOAK, 5});
      }
      if (phase >= 3 && calm) {
         all.add(new int[]{CRUSH, 6});
         all.add(new int[]{WAVE, 6});
      }
      all.removeIf(one -> one[0] == this.last || this.cool[one[0]] > 0);
      int sum = all.stream().mapToInt(one -> one[1]).sum();
      if (sum == 0) {
         return;
      }
      int roll = this.getRandom().nextInt(sum);
      for (int[] one : all) {
         roll -= one[1];
         if (roll < 0) {
            this.last = one[0];
            this.act(one[0]);
            return;
         }
      }
   }

   private void rest() {
      this.done(new int[]{30, 24, 20}[Math.min(3, this.phase()) - 1]);
   }

   // ---------------------------------------------------------------- the hunt: he is the lamp in the wall

   private void hunting(ServerLevel level, ServerPlayer hunter, double distance) {
      if (this.first) {
         this.first = false;
         this.wallFor = 200;
         this.act(LURK);
         return;
      }
      this.outside++;
      if (this.outside > 1200 || this.getHealth() < this.cameWith - this.getMaxHealth() * 0.11F) {
         this.act(INTO);
         return;
      }
      int zone = GateS3Run.zone(this.lz());
      if (GateS3Run.zone(this.stage.z(hunter.getZ())) == zone) {
         this.stalk(hunter, 5.0, 1.0);
      } else if (this.outside > 200) {
         this.act(INTO);
         return;
      }
      if (this.gap <= 0) {
         this.choose(hunter, distance, false);
      }
   }

   /** He waits in the sea until they are where he wants them: on a terrace, or for ten seconds on none. */
   private void lurking() {
      this.ghost();
      this.flag(WALLED, true);
      double z = this.run().lampAt();
      this.put(this.run().edge(1, z) + 4, this.bed(z), z);
      this.look(-1, 0);
      if (--this.wallFor > 0) {
         return;
      }
      ServerPlayer hunter = null;
      for (ServerPlayer one : this.stage.hunters()) {
         double at = this.stage.z(one.getZ());
         if (at < 86 && (GateS3Sea.terrace(at) >= 0 || this.lost >= 10 && hunter == null)) {
            hunter = one;
         }
      }
      if (hunter == null || this.gate().awake() > 4) {
         this.lost = hunter == null ? this.lost + 1 : 0;
         this.wallFor = 20;
         return;
      }
      this.lost = 0;
      // the Weir is shut as long as he hunts: whoever waits before it is met on the last terrace
      int zone = Math.min(3, GateS3Run.zone(this.stage.z(hunter.getZ())));
      this.wz = Math.clamp(this.stage.z(hunter.getZ()) + (this.getRandom().nextBoolean() ? 5 : -5), GateS3Run.north(zone) + 3, GateS3Run.south(zone) - 3);
      this.run().lamp(this.wz, 40, false, false);
      this.act(EMERGE);
   }

   private void emerging(ServerLevel level) {
      double skin = this.run().edge(1, this.wz), y = this.bed(this.wz);
      this.look(-1, 0);
      if (this.age <= 40) {
         this.ghost();
         this.put(skin + 4, y, this.wz);
         return;
      }
      if (this.age == 41) {
         this.run().lamp(this.wz, 20, true, false);
         this.run().lane(skin, y, this.wz, 90, 7, 4, 26);
         this.stage.sound(SoundEvents.BREEZE_INHALE, skin, y + 3, this.wz, 3.0F, 0.4F);
      }
      if (this.age == 66) {
         this.run().lamp(this.wz, 0, true, true);
         this.stage.sound(SoundEvents.GENERIC_SPLASH, skin, y + 3, this.wz, 5.0F, 0.5F);
         this.flag(WALLED, false);
         for (ServerPlayer player : this.stage.hunters()) {
            double x = this.stage.x(player.getX());
            if (x > skin - 7 && Math.abs(this.stage.z(player.getZ()) - this.wz) < 2.4 && this.burnt(player, 0.6F)) {
               Fight.throwBack(player, this.stage.world(skin + 2, 0, 0).x, this.stage.world(0, 0, this.wz).z, 5, 0.4);
            }
         }
      }
      if (this.age > 64) {
         this.run().dust(ParticleTypes.SPLASH, skin, y + 3, this.wz, 24, 1.2);
         this.put(Math.max(skin - 6, skin + 4 - (this.age - 64) * 0.36), y, this.wz);
      }
      if (this.age >= 92) {
         this.outside = 0;
         this.cameWith = this.getHealth();
         this.done(20);
      }
   }

   // ---------------------------------------------------------------- the turns

   @Override
   protected void turning(ServerLevel level, int phase) {
      if (this.age == 1) {
         Holds.drop(this);
         this.clearFloor();
         this.unlit();
         this.sound(SoundEvents.WARDEN_SONIC_CHARGE, 2.0F, 0.5F);
      }
      if (this.gate().clear == GateRoll.Clear.HUNT && !this.down) {
         // down to the Lamp Floor, for good
         if (this.age > 40 && this.age % 2 == 0) {
            level.sendParticles(ParticleTypes.SPLASH, this.getX(), this.getY() + 3, this.getZ(), 40, 1.2, 3.0, 1.2, 0.1);
         }
         if (this.age == 60) {
            this.sound(SoundEvents.GENERIC_SPLASH, 4.0F, 0.5F);
            this.down = true;
            this.first = false;
            this.gate().move(this, 0, 0.1, -88);
            this.look(0, 1);
         }
         if (this.age < 62) {
            return;
         }
      }
      if (this.age == 30) {
         this.sound(phase == 2 ? SoundEvents.TRIDENT_HIT_GROUND : SoundEvents.CHAIN_BREAK, 3.0F, 0.5F);
      }
      if (phase == 3 && this.age >= 30 && this.age < 70 && this.age % 4 == 0) {
         this.stage.sound(SoundEvents.FIRE_EXTINGUISH, 0, 2, -66, 2.0F, 0.6F);
         this.run().dust(ParticleTypes.CLOUD, 0, 1.6, -67, 14, 0.3);
      }
      if (this.age == 64) {
         this.run().foam(4, this.run().floor(phase), 160);
         this.stage.sound(SoundEvents.BREEZE_INHALE, 0, 8, -78, 6.0F, 0.4F);
         this.run().move(4, this.run().floor(phase), 200, false);
         var speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
         if (phase == 3 && speed != null) {
            speed.setBaseValue(0.28);
         }
      }
      if (this.age == 80 && phase == 3) {
         this.shutParts = 1;
         this.shut(0);
      }
   }

   /** The valve on the Shot: his air is shut. It breaks off the Lure and Draw In, and only those. */
   void choke() {
      if (this.phase() < 3 && (this.act() == LURE || this.act() == DRAW)) {
         if (this.act() == DRAW) {
            this.run().move(4, this.run().floor(this.phase()), 40, false);
         }
         this.sound(SoundEvents.PLAYER_BREATH, 3.0F, 0.4F);
         this.act(CHOKE);
      }
   }

   // ---------------------------------------------------------------- the attacks

   /** A mooring stone (or the Shot) stands between: it stops his spear. */
   private boolean behindStone(ServerPlayer player) {
      double ax = this.lx(), az = this.lz(), px = this.stage.x(player.getX()), pz = this.stage.z(player.getZ()), l = Math.max(0.1, Math.hypot(px - ax, pz - az));
      for (int[] s : GateS3Place.STONES) {
         double along = ((s[0] - ax) * (px - ax) + (s[1] - az) * (pz - az)) / l, off = Math.abs((s[0] - ax) * (pz - az) - (s[1] - az) * (px - ax)) / l;
         if (along > 0 && along < l - 0.6 && off < 1.1) {
            return true;
         }
      }
      return false;
   }

   /** Hits everyone in a strip before him, once, and tells who was first. */
   private ServerPlayer strip(double to, double wide, float power, double blocks, Wounds.Kind wound, boolean stops) {
      ServerPlayer near = null;
      double fx = -Math.sin(Math.toRadians(this.getYRot())), fz = Math.cos(Math.toRadians(this.getYRot())), best = 999;
      for (ServerPlayer player : this.hunters(to + 8.0)) {
         double x = player.getX() - this.getX(), z = player.getZ() - this.getZ(), along = x * fx + z * fz, off = Math.abs(x * fz - z * fx);
         if (along < -0.3 || along > to + 0.4 || off > wide * 0.5 + 0.35 || Math.abs(player.getY() - this.getY()) > 4.5 || this.struck.contains(player.getUUID()) || stops && this.behindStone(player)) {
            continue;
         }
         this.struck.add(player.getUUID());
         if (Fight.hurt(player, this.damageSources().mobAttack(this), this.power(power))) {
            if (blocks > 0) {
               Fight.throwBack(player, this.getX(), this.getZ(), blocks, 0.36);
            }
            if (wound != null) {
               Wounds.add(player, wound, this, 1);
            }
            if (along < best) {
               best = along;
               near = player;
            }
         }
      }
      return near;
   }

   @Override
   protected void strike(ServerLevel level, int act) {
      ServerPlayer hunter = this.nearest();
      int t = this.age;
      switch (act) {
         case THRUST -> {
            if (t == 1) {
               this.sound(SoundEvents.CHAIN_STEP, 2.4F, 0.6F);
            }
            if (t < 10 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 11.0F);
            }
            if (t == 10) {
               this.run().lane(this.lx(), this.stage.y(this.getY()), this.lz(), this.getYRot(), 9, 2, 12);
            }
            if (t == 22) {
               this.sound(SoundEvents.TRIDENT_THROW.value(), 2.4F, 0.5F);
               this.strip(9, 2, 1.2F, 6, Wounds.Kind.BLEED, true);
               Vec3 at = this.ahead(8.4);
               Fx.shards(level, at.x, at.y + 0.4, at.z, 18, 0.6, 0.3, 0x9AB0A8);
            }
            if (t >= (this.foiled ? 72 : 46)) {
               this.rest();
            }
         }
         case ROUND -> {
            if (t == 1) {
               this.sound(SoundEvents.CHAIN_STEP, 2.4F, 0.8F);
            }
            if (t < 12 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 8.0F);
            }
            if (t < 22 && t % 3 == 0) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 8, ORANGE, 46);
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 2.5, ORANGE, 16);
            }
            if (t == 22) {
               this.sound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.4F);
               for (ServerPlayer player : this.hunters(11)) {
                  double d = flat(this.getX(), this.getZ(), player);
                  if (d >= 2.5 && d <= 8.4 && this.off(player) <= 120 && Math.abs(player.getY() - this.getY()) < 4 && !this.behindStone(player) && Fight.hurt(player, this.damageSources().mobAttack(this), this.power(1.0F))) {
                     Fight.throwBack(player, this.getX(), this.getZ(), 6, 0.38);
                  }
               }
            }
            if (t >= 46) {
               this.rest();
            }
         }
         case BOOT -> {
            if (t == 1) {
               this.cool[BOOT] = 280;
               this.sound(SoundEvents.CHAIN_STEP, 2.0F, 0.5F);
               this.aim = hunter == null || flat(this.getX(), this.getZ(), hunter) > 2.6 ? this.ahead(2.4) : hunter.position();
               this.markExactly(this.aim.x, this.getY(), this.aim.z, 4.6, 28, 1.5F, ORANGE, () -> {
                  this.sound(SoundEvents.ANVIL_LAND, 1.6F, 0.4F);
                  for (ServerPlayer player : this.stage.hunters()) {
                     if (flat(this.aim.x, this.aim.z, player) < 4.9) {
                        Wounds.add(player, Wounds.Kind.DENT, this, 1);
                     }
                  }
               });
            }
            if (t == 44 || t == 60 || t == 74) {
               this.sound(SoundEvents.STONE_BREAK, 1.4F, 0.5F);
            }
            if (t >= 84) {
               this.rest();
            }
         }
         case CAST -> this.casting(level);
         case HAUL -> this.hauling();
         case HOLD -> {
            if (this.caught == null || Holds.of(this) != this.caught) {
               this.rest();
               return;
            }
            // along the road, never at the sea
            double z = this.lz();
            Vec3 at = this.stage.world(0, 0, z > -78 ? -96 : -60);
            this.face(at.x, at.z, 9.0F);
            if (t > 24) {
               this.rest();
            }
         }
         case LURE -> {
            if (t == 1) {
               this.cool[LURE] = 440;
               this.sound(SoundEvents.BEACON_AMBIENT, 3.0F, 1.6F);
            }
            if (t < 30 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 5.0F);
            }
            if (t % 8 == 0) {
               circle(level, this.getX(), this.getY() + 0.15, this.getZ(), 18 - (t % 40) * 0.36, GOLD, 40);
            }
            if (t == 40) {
               this.sound(SoundEvents.BEACON_AMBIENT, 3.0F, 1.6F);
            }
            if (t > 30 && t <= 75) {
               for (ServerPlayer player : this.hunters(18)) {
                  Vec3 way = this.position().subtract(player.position()), look = player.getLookAngle();
                  double l = way.horizontalDistance(), g = Math.max(0.05, Math.hypot(look.x, look.z));
                  // whoever looks at it goes to it
                  if (l > 2.6 && (way.x * look.x + way.z * look.z) / (l * g) > 0.707) {
                     player.push(way.x / l * 0.12, 0, way.z / l * 0.12);
                     player.hurtMarked = true;
                  }
               }
            }
            if (t >= 76) {
               this.act(SNAP);
            }
         }
         case SNAP -> {
            if (t < 6 && hunter != null) {
               this.face(hunter.getX(), hunter.getZ(), 12.0F);
            }
            if (t == 2) {
               this.sound(SoundEvents.IRON_TRAPDOOR_OPEN, 2.6F, 0.4F);
            }
            if (t < 12 && t % 3 == 0) {
               Vec3 at = this.ahead(2.4);
               circle(level, at.x, at.y + 0.15, at.z, 2.4, ORANGE, 20);
            }
            if (t == 12) {
               this.sound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.6F, 0.6F);
               Map<ServerPlayer, Float> before = new HashMap<>();
               this.hunters(9).forEach(p -> before.put(p, p.getHealth() + p.getAbsorptionAmount()));
               this.swing(4.5, 100, 1.3F);
               before.forEach((p, had) -> {
                  if (p.isAlive() && p.getHealth() + p.getAbsorptionAmount() < had) {
                     Wounds.add(p, Wounds.Kind.UNMOORED, this, 1);
                  }
               });
            }
            if (t >= 62) {
               this.rest();
            }
         }
         case INTO -> this.leaving();
         case WALL -> this.walling(level, hunter);
         case THROUGH -> this.through(level, hunter);
         case LURK -> this.lurking();
         case EMERGE -> this.emerging(level);
         case DRAW -> this.drawing(hunter);
         case CLOAK -> this.cloak(level, hunter);
         case CRUSH -> this.crush(level);
         case WAVE -> this.wave(level);
         case KNEEL -> {
            if (t >= this.kneel) {
               this.rest();
            }
         }
         case CHOKE -> {
            if (t % 18 == 0) {
               this.sound(SoundEvents.PLAYER_BREATH, 2.0F, 0.4F);
            }
            if (t >= 70) {
               this.rest();
            }
         }
         case GAZE -> {
            // he looks at the small light. Nobody was promised this
            if (t == 1) {
               this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.6F);
            }
            Vec3 at = this.stage.world(30, 0, -78);
            this.face(at.x, at.z, 6.0F);
            if (t >= 50) {
               this.rest();
            }
         }
         default -> this.rest();
      }
   }

   private void casting(ServerLevel level) {
      int t = this.age;
      if (t == 1) {
         this.caught = null;
         this.sound(SoundEvents.CHAIN_STEP, 2.6F, 0.5F);
         ServerPlayer goal = this.hunters(27).stream().max(Comparator.comparingDouble(p -> p.distanceToSqr(this))).orElse(this.nearest());
         if (goal != null) {
            this.prey(goal);
         }
      }
      ServerPlayer goal = this.nearest();
      if (t < 18 && goal != null) {
         this.face(goal.getX(), goal.getZ(), 11.0F);
      }
      if (t == 18) {
         this.run().lane(this.lx(), this.stage.y(this.getY()), this.lz(), this.getYRot(), 26, 1.4, 8);
      }
      if (t == 26) {
         this.sound(SoundEvents.TRIDENT_THROW.value(), 3.0F, 0.6F);
         this.flag(THROWN, true);
         ServerPlayer one = this.strip(26, 1.4, 0.8F, 0, null, true);
         if (one != null && Holds.can(one)) {
            this.sound(SoundEvents.CHAIN_BREAK, 2.4F, 0.6F);
            this.act(HAUL);
            this.caught = one;
            return;
         }
      }
      if (t > 34 && t % 9 == 0) {
         this.sound(SoundEvents.CHAIN_STEP, 2.0F, 0.6F);
      }
      if (t >= 86) {
         this.rest();
      }
   }

   private void hauling() {
      ServerPlayer player = this.caught;
      if (player == null || !Fight.fair(player) || player.level() != this.level() || this.age > 28) {
         this.rest();
         return;
      }
      this.face(player.getX(), player.getZ(), 10.0F);
      if (this.age % 4 == 1) {
         this.sound(SoundEvents.CHAIN_STEP, 2.6F, 0.7F);
      }
      Vec3 way = this.ahead(4.0).add(0, 1.4, 0).subtract(player.position());
      if (way.length() < 3.6 && this.age > 3) {
         if (Holds.seize(this, player, 16, 4.0, 1.8, this::hurlAway)) {
            this.act(HOLD);
            this.caught = player;
         } else {
            this.rest();
         }
         return;
      }
      player.setDeltaMovement(way.normalize().scale(Math.min(1.5, way.length() * 0.42)).add(0, 0.08, 0));
      player.hurtMarked = true;
      player.fallDistance = 0.0F;
   }

   private void hurlAway(ServerPlayer player) {
      if (this.isAlive() && this.act() == HOLD) {
         Holds.toss(this, player, 7.0, this.power(0.6F));
         this.sound(SoundEvents.PLAYER_ATTACK_KNOCKBACK, 2.4F, 0.5F);
         this.rest();
      }
   }

   /** A friend's blow frees the one on the hose, also before he has them in his hand. */
   @Override
   protected void actuallyHurt(DamageSource source, float amount) {
      super.actuallyHurt(source, amount);
      if (this.act() == HAUL && this.caught != null && source.getEntity() instanceof ServerPlayer friend && friend != this.caught) {
         this.caught = null;
      }
   }

   // ---------------------------------------------------------------- into the sea, and through it

   private void leaving() {
      double z = this.lz();
      if (this.age == 1) {
         this.cool[INTO] = 520;
         this.wallSide = this.lx() > this.run().middle(z) || !this.run().open(-1, z) ? 1 : -1;
         this.sound(SoundEvents.CHAIN_STEP, 2.0F, 0.4F);
         this.wx = this.lx();
         this.wz = z;
         this.wy = this.stage.y(this.getY());
      }
      this.ghost();
      double skin = this.run().edge(this.wallSide, this.wz), far = skin + this.wallSide * 4.5 - this.wx;
      this.wx += Math.signum(far) * Math.min(0.42, Math.abs(far));
      this.wy += Mth.clamp(this.bed(this.wz) - this.wy, -0.3, 0.3);
      this.put(this.wx, this.wy, this.wz);
      this.look(this.wallSide, 0);
      double in = (this.wx - skin) * this.wallSide;
      if (in > -2 && this.age % 2 == 0) {
         this.run().dust(ParticleTypes.SPLASH, skin, this.wy + 3, this.wz, 30, 1.4);
      }
      if (in > 1.8 && !this.walled()) {
         this.flag(WALLED, true);
         this.stage.sound(SoundEvents.GENERIC_SPLASH, skin, 3 + this.wy, this.wz, 4.0F, 0.6F);
      }
      if (Math.abs(far) < 0.5) {
         if (this.hunt()) {
            this.wallFor = 300;
            this.run().lamp(this.wz, 0, false, false);
            this.act(LURK);
         } else {
            this.act(WALL);
         }
      }
   }

   /** Three lamps in the walls. Fish flee from one. */
   private void walling(ServerLevel level, ServerPlayer hunter) {
      this.ghost();
      this.flag(WALLED, true);
      if (this.age == 1) {
         this.wallFor = 60 + this.getRandom().nextInt(31);
         this.wallSide = this.getRandom().nextBoolean() ? 1 : -1;
         this.wz = -92 + this.getRandom().nextInt(29);
         double[] at = {this.wz, -92 + this.getRandom().nextInt(29), -92 + this.getRandom().nextInt(29)};
         int[] side = {this.wallSide, -this.wallSide, this.getRandom().nextBoolean() ? 1 : -1};
         if (side[2] == this.wallSide && Math.abs(at[2] - at[0]) < 9 || side[2] != this.wallSide && Math.abs(at[2] - at[1]) < 9) {
            at[2] = at[2] > -78 ? at[2] - 14 : at[2] + 14;
         }
         for (int i = 0; i < 3; i++) {
            this.run().falseLamps.get(i).state(GateS3Run.lampState(at[i] + (i % 2 == 0 ? 9 : -9), at[i], side[i], false, false, false, 60));
         }
      }
      double skin = this.run().edge(this.wallSide, this.wz);
      this.put(skin + this.wallSide * 4.5, 0, this.wz);
      this.look(-this.wallSide, 0);
      if (this.age > 10 && this.age % 5 == 0) {
         // everything that lives there gets out of his way
         this.run().dust(ParticleTypes.BUBBLE_POP, skin - this.wallSide * 0.6, 3 + this.getRandom().nextInt(4), this.wz + this.getRandom().nextInt(9) - 4, 10, 0.6);
         if (this.age % 15 == 0) {
            this.stage.sound(SoundEvents.DOLPHIN_SWIM, skin, 3, this.wz, 1.6F, 0.6F);
         }
      }
      if (this.age >= this.wallFor) {
         this.act(THROUGH);
      }
   }

   private void unlit() {
      for (FloorProp lamp : this.run().falseLamps) {
         lamp.state(GateS3Run.lampState(-78, -78, 1, false, false, true, 0));
      }
   }

   private void through(ServerLevel level, ServerPlayer hunter) {
      double skin = this.run().edge(this.wallSide, this.wz);
      if (this.age == 1) {
         double tx = hunter == null ? 0 : this.stage.x(hunter.getX()), tz = hunter == null ? -78 : Math.clamp(this.stage.z(hunter.getZ()), -98, -58), l = Math.max(1, Math.hypot(tx - skin, tz - this.wz));
         this.dx = (tx - skin) / l;
         this.dz = (tz - this.wz) / l;
         if (-this.wallSide * this.dx < 0.75) {
            this.dx = -this.wallSide * 0.9;
            this.dz = Math.copySign(0.43, this.dz);
         }
         this.run().lane(skin, 0, this.wz, GateS3Run.yaw(this.dx, this.dz), this.across(skin) - 3, 5, 28);
         this.stage.sound(SoundEvents.BREEZE_INHALE, skin, 4, this.wz, 4.0F, 0.4F);
      }
      this.look(this.dx, this.dz);
      if (this.age <= 28) {
         this.ghost();
         this.put(skin - this.dx * (4.5 - this.age * 0.1), 0, this.wz - this.dz * (4.5 - this.age * 0.1));
         if (this.age % 3 == 0) {
            this.run().dust(ParticleTypes.SPLASH, skin, 3, this.wz, 26, 1.4);
         }
         return;
      }
      if (this.age == 29) {
         this.wx = this.lx();
         this.flag(WALLED, false);
         this.unlit();
         this.stage.sound(SoundEvents.GENERIC_SPLASH, skin, 4, this.wz, 5.0F, 0.5F);
      }
      double x = this.lx() + this.dx * 0.9, z = this.lz() + this.dz * 0.9;
      this.put(x, 0, z);
      for (ServerPlayer player : this.hunters(8)) {
         double px = player.getX() - this.getX(), pz = player.getZ() - this.getZ(), along = px * this.dx + pz * this.dz, off = Math.abs(px * this.dz - pz * this.dx);
         if (Math.abs(along) < 2 && off < 2.8 && player.getY() - this.getY() < 5 && this.struck.add(player.getUUID()) && this.burnt(player, 1.4F)) {
            Fight.throwBack(player, player.getX() - this.dx + (this.dz * 0.4), player.getZ() - this.dz, 7, 0.45);
         }
      }
      if (this.age % 5 == 0) {
         this.sound(SoundEvents.ANVIL_LAND, 0.8F, 0.5F);
      }
      double left = (x - this.run().edge(-this.wallSide, z)) * this.wallSide;
      if (left < 6 && this.age > 34 || this.age > 110) {
         this.kneel = 60;
         this.sound(SoundEvents.ANVIL_LAND, 1.4F, 0.4F);
         this.act(KNEEL);
      }
   }

   private double across(double skin) {
      double far = 6;
      while (far < 62 && (skin + this.dx * far - this.run().edge(-this.wallSide, this.wz + this.dz * far)) * this.wallSide > 0) {
         far++;
      }
      return far;
   }

   // ---------------------------------------------------------------- what he does with the sea

   private void drawing(ServerPlayer hunter) {
      int t = this.age, phase = this.phase(), cap = phase >= 3 ? 10 : 17;
      if (t == 1) {
         this.cool[DRAW] = 520;
         this.sound(SoundEvents.TRIDENT_HIT_GROUND, 2.4F, 0.5F);
         this.run().foam(4, cap, 90);
      }
      if (t % 13 == 0 && t < 92) {
         this.sound(SoundEvents.GRINDSTONE_USE, 2.0F, 0.5F);
      }
      if (t == 40) {
         this.run().move(4, cap, 50, false);
         if (phase == 2 && hunter != null) {
            for (int i = 0; i < 3; i++) {
               int k = i;
               this.stage.after(24 + i * 14, () -> {
                  if (this.act() == DRAW) {
                     this.run().called(this, k % 2 == 0 ? 1 : -1, -66 - k * 10, hunter.position(), 18, false, 1.0, 0.6F);
                  }
               });
            }
         }
      }
      if (t > 40 && t <= 92) {
         for (ServerPlayer player : this.stage.hunters()) {
            double x = this.stage.x(player.getX()), z = this.stage.z(player.getZ()), y = this.stage.y(player.getY());
            if (z < -52 && z > -106 && Math.max(this.run().skin(-1, z, y) - x, x - this.run().skin(1, z, y)) > -0.9 && this.struck.add(player.getUUID())) {
               this.burnt(player, 0.8F);
            }
         }
      }
      if (t == 150) {
         this.run().move(4, this.run().floor(phase), 60, false);
      }
      if (t >= 156) {
         this.rest();
      }
   }

   private void cloak(ServerLevel level, ServerPlayer hunter) {
      int t = this.age;
      if (t == 1) {
         this.cool[CLOAK] = 400;
         // over the one who has struck him most
         ServerPlayer goal = this.hunters(18).stream().max(Comparator.comparingDouble(p -> this.blows.getOrDefault(p.getUUID(), 0.0F))).orElse(hunter);
         this.aim = goal == null ? this.ahead(8) : goal.position();
         this.blows.clear();
         this.sound(SoundEvents.FISHING_BOBBER_THROW, 2.6F, 0.4F);
         this.markExactly(this.aim.x, this.aim.y, this.aim.z, 3.4, 26, 0.0F, ORANGE, null);
      }
      if (t < 20) {
         this.face(this.aim.x, this.aim.z, 10.0F);
      }
      if (t == 12) {
         this.flag(BARE, true);
         this.bare = 230;
         this.stage.prop("net", this.stage.x(this.aim.x), this.stage.y(this.aim.y), this.stage.z(this.aim.z), 0, 0).passing(16);
      }
      if (t == 27) {
         this.sound(SoundEvents.CHAIN_FALL, 2.4F, 0.6F);
         for (ServerPlayer player : this.stage.hunters()) {
            if (flat(this.aim.x, this.aim.z, player) <= 3.6 && Math.abs(player.getY() - this.aim.y) < 3 && this.burnt(player, 0.4F)) {
               this.netted(player);
            }
         }
      }
      if (t >= 44) {
         this.rest();
         this.last = 0;
      }
   }

   /** One friend's blow cuts it; alone it takes three. */
   private void netted(ServerPlayer player) {
      int[] cuts = {0};
      FloorProp net = this.stage.prop("net", this.stage.x(player.getX()), this.stage.y(player.getY()), this.stage.z(player.getZ()), 0, 1, 2.6F, 1.0F, (prop, who) -> {
         cuts[0] += who == player ? 1 : 3;
         prop.level().playSound(null, prop.blockPosition(), SoundEvents.WOOL_BREAK, SoundSource.PLAYERS, 1.2F, 0.6F);
         if (cuts[0] >= 3) {
            prop.discard();
         }
      }).passing(50);
      this.nets.add(net);
      for (int t = 0; t < 50; t += 5) {
         this.stage.after(1 + t, () -> {
            if (!net.isRemoved() && player.isAlive()) {
               Wounds.root(player, 6);
            }
         });
      }
   }

   private void crush(ServerLevel level) {
      int t = this.age;
      if (t == 1) {
         this.cool[CRUSH] = 600;
         this.aim = this.ahead(3.0);
         this.warn = this.stage.hunters().stream().anyMatch(p -> flat(this.aim.x, this.aim.z, p) > 12) ? 80 : 60;
         this.gate().mood(1);
         this.sound(SoundEvents.WARDEN_SONIC_CHARGE, 4.0F, 0.6F);
         this.sound(SoundEvents.TRIDENT_HIT_GROUND, 2.4F, 0.5F);
      }
      if (t < this.warn && t % 3 == 0) {
         circle(level, this.aim.x, this.getY() + 0.15, this.aim.z, 7, GOLD, 48);
      }
      if (t < this.warn && t % 15 == 0) {
         this.sound(SoundEvents.WARDEN_HEARTBEAT, 4.0F, 0.6F);
      }
      if (t == this.warn) {
         this.sound(SoundEvents.WARDEN_SONIC_BOOM, 4.0F, 0.5F);
         for (ServerPlayer player : this.stage.hunters()) {
            level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 2, player.getZ(), 30, 1.6, 0.6, 1.6, 0.05);
            if (flat(this.aim.x, this.aim.z, player) > 7.2 && this.burnt(player, 1.6F)) {
               Wounds.add(player, Wounds.Kind.UNMOORED, this, 1);
            }
         }
      }
      if (t >= this.warn + 10) {
         this.kneel = 80;
         this.act(KNEEL);
      }
   }

   private void wave(ServerLevel level) {
      int t = this.age;
      if (t == 1) {
         this.cool[WAVE] = 560;
         this.sound(SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(1).value(), 3.0F, 0.4F);
         this.stage.prop("wave", 0, 0, -104, 0, 44).passing(44 + 114);
         this.waveZ = -104;
      }
      if (t < 30) {
         Vec3 gate = this.stage.world(0, 0, -104);
         this.face(gate.x, gate.z, 10.0F);
      }
      if (t == 20 || t == 40) {
         this.stage.sound(SoundEvents.GENERIC_SPLASH, 0, 4, -104, 6.0F, 0.5F);
      }
      if (t > 44 && this.waveZ < -54) {
         this.waveZ += 0.45;
         if (t % 6 == 0) {
            this.stage.sound(SoundEvents.GENERIC_SPLASH, 0, 3, this.waveZ, 3.0F, 0.5F);
         }
         if (t % 3 == 0) {
            this.run().dust(ParticleTypes.SPLASH, this.getRandom().nextInt(33) - 16, 4, this.waveZ, 20, 2.0);
         }
         for (ServerPlayer player : this.stage.hunters()) {
            double x = this.stage.x(player.getX()), z = this.stage.z(player.getZ());
            if (Math.abs(z - this.waveZ) < 1.2 && this.stage.y(player.getY()) < 5 && !this.struck.contains(player.getUUID()) && !this.lee(x, z)) {
               this.struck.add(player.getUUID());
               if (this.burnt(player, 1.3F)) {
                  Fight.throwBack(player, player.getX(), player.getZ() - 3, 8, 0.45);
               }
            }
         }
      }
      // he leans against his own wave, and has to find his feet
      if (t > 44 && this.waveZ > this.lz() + 1 || t > 170) {
         this.kneel = 50;
         if (this.waveZ >= -54 || t > 170) {
            this.act(KNEEL);
            this.kneel = Math.max(20, 50 - (int)((-54 - this.lz()) / 0.45));
         }
      }
   }

   private boolean lee(double x, double z) {
      for (int[] s : GateS3Place.STONES) {
         if (z - s[1] > 0 && z - s[1] < 6.4 && Math.abs(x - s[0]) < 1.7) {
            return true;
         }
      }
      return z - this.lz() > 0 && z - this.lz() < 5.4 && Math.abs(x - this.lx()) < 2.0;
   }
}
