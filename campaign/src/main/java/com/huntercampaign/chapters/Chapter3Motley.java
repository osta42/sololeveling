package com.huntercampaign.chapters;

import com.huntercampaign.Company;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Tess;
import com.huntercampaign.client.Chapter3Parts;
import com.huntercampaign.places.Spots;
import com.sololeveling.Combat;
import com.sololeveling.Fx;
import com.sololeveling.Mobs;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * Motley, the moth that lives on the last colour of Madder. It drinks a vat white and a third of the room with it; the colour
 * goes into its wings and says what comes next: red burns, yellow blinds, blue runs cold along the floor. When all three are
 * gone it is white in a white room, and only a jar of dye shows where it is. It dies giving everything back.
 */
public final class Chapter3Motley extends Chapter3Moth {
   public static final int QUILT = 0, RED = 1, YELLOW = 2, BLUE = 3, CLEAR = 4;
   static final int WAITING = 0, FIGHT = 1, DYING = 2;
   static final int[] COLORS = {0xC9A25A, Chapter3Thing.RED, Chapter3Thing.YELLOW, Chapter3Thing.BLUE, 0xF2F0EC};
   /** The vats in the order it drinks them, and how much of its health is left before it goes to the next. */
   private static final int[] ORDER = {RED, BLUE, YELLOW};
   private static final float[] FLOOR = {0.76F, 0.53F, 0.30F, 0.0F};
   static final int DRINKS = 50, SPLASHED = 240;
   private static final float BURN = 0.18F, SWOOP_SHARE = 0.19F, FLAME = 0.05F, CLOUD = 0.2F, WAVE = 0.15F;
   static final Map<UUID, Chapter3Motley> FIGHTS = new HashMap<>();

   private record Cloud(Vec3 at, int bursts) {
   }

   private record Wave(Vec3 from, int began) {
   }

   private final ServerBossEvent bar = new ServerBossEvent(Component.literal("Motley"), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
   private final List<Cloud> clouds = new ArrayList<>();
   private final List<Wave> waves = new ArrayList<>();
   private final Map<Vec3, Integer> flames = new HashMap<>();
   private UUID hunter;
   private int mode, stage, blows, rest, alone, splashed, unseen;
   private boolean hit, choked, drunk;
   private float had;
   private Vec3 home, back, line = Vec3.ZERO, spot;
   private double turn;
   /** What has happened in this fight, for the test. */
   int drinks, chokes, splashes, falls;

   public Chapter3Motley(EntityType<? extends Chapter3Motley> type, Level level) {
      super(type, level);
   }

   @Override
   protected Component getTypeName() {
      return Component.literal("Motley");
   }

   /** It hangs there as a cloth among cloths until {@link #begin}. */
   static Chapter3Motley hang(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      level.getEntities(Chapter3.MOTLEY.get(), one -> true).forEach(one -> one.discard());
      Spots.Spot at = Spots.get(level, "madder.cellar.hang"), in = Spots.get(level, "madder.cellar.in");
      Chapter3Motley one = new Chapter3Motley(Chapter3.MOTLEY.get(), level);
      one.home = at.at();
      one.back = in.at();
      one.hunter = hunter.getUUID();
      one.moveTo(one.home.x, one.home.y, one.home.z, at.yaw(), 0.0F);
      one.setYBodyRot(at.yaw());
      one.setYHeadRot(at.yaw());
      level.addFreshEntity(one);
      Mobs.setLevel(one, 42);
      one.stage = Math.min(3, com.huntercampaign.Ease.reached(hunter)); // left in the middle of it: on from there
      if (one.stage > 0) {
         one.setHealth(one.getMaxHealth() * FLOOR[one.stage - 1]);
      }
      one.act(Chapter3Parts.CLOTH);
      return one;
   }

   public int mode() {
      return this.mode;
   }

   int stage() {
      return this.stage;
   }

   boolean fights() {
      return this.mode == FIGHT;
   }

   private ServerLevel in() {
      return (ServerLevel)this.level();
   }

   ServerPlayer hunter() {
      return this.hunter != null && this.level().getPlayerByUUID(this.hunter) instanceof ServerPlayer one && one.isAlive() && !one.isSpectator() ? one : null;
   }

   private Vec3 spot(String name) {
      return Spots.get(this.in(), "madder.cellar." + name).at();
   }

   private double floor() {
      return this.back.y;
   }

   private void hue(int hue) {
      this.entityData.set(HUE, hue);
      this.bar.setColor(switch (hue) {
         case RED -> BossEvent.BossBarColor.RED;
         case YELLOW -> BossEvent.BossBarColor.YELLOW;
         case BLUE -> BossEvent.BossBarColor.BLUE;
         default -> BossEvent.BossBarColor.WHITE;
      });
   }

   void begin() {
      ServerPlayer one = this.hunter();
      if (one == null || this.mode != WAITING) {
         return;
      }
      this.mode = FIGHT;
      this.blows = 0;
      this.choked = this.drunk = false;
      FIGHTS.put(one.getUUID(), this);
      this.bar.addPlayer(one);
      this.hue(QUILT);
      if (this.stage == 3) {
         this.fade(one);
      } else {
         for (int i = 0; i < this.stage; i++) { // what it has drunk stays drunk
            Chapter3Colour.cellar(this.in(), ORDER[i] == RED ? 0 : ORDER[i] == BLUE ? 1 : 2, true, this.home, 0.35);
         }
      }
      this.act(Chapter3Parts.UNFOLD);
      this.sound(SoundEvents.PHANTOM_AMBIENT, 2.0F, 0.5F);
      this.sound(SoundEvents.WOOL_BREAK, 2.0F, 0.5F);
      if (Story.of(one).get("c3.motley.met").isEmpty()) {
         Story.of(one).set("c3.motley.met", "yes");
         Steps.card(one, "WHAT EATS THE LAST COLOUR", "MOTLEY");
      }
   }

   /** The moth on its wall, the room in its colours; but the vats it was done with stay done with. */
   private void again() {
      if (this.hunter != null) {
         FIGHTS.remove(this.hunter);
      }
      this.bar.removeAllPlayers();
      this.clouds.clear();
      this.waves.clear();
      this.flames.clear();
      this.mode = WAITING;
      this.splashed = this.alone = 0;
      this.setDeltaMovement(Vec3.ZERO);
      this.teleportTo(this.home.x, this.home.y, this.home.z);
      this.setYRot(-90.0F);
      this.setYBodyRot(-90.0F);
      this.setYHeadRot(-90.0F);
      this.setHealth(this.stage == 0 ? this.getMaxHealth() : Math.max(this.getHealth(), this.getMaxHealth() * FLOOR[this.stage - 1]));
      this.hue(QUILT);
      this.act(Chapter3Parts.CLOTH);
      Chapter3Colour.cellar(this.in(), -1, false, this.home, 0.0);
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void customServerAiStep() {
      ServerPlayer one = this.hunter();
      if (this.mode == WAITING) {
         this.setDeltaMovement(Vec3.ZERO);
         return;
      }
      if (this.mode == DYING) {
         this.dying();
         return;
      }
      if (one == null || one.distanceToSqr(this) > 60.0 * 60.0) {
         if (++this.alone > 100) {
            this.again();
         }
         return;
      }
      this.alone = 0;
      this.fight(one);
   }

   private int since() {
      return this.tickCount - this.actStart;
   }

   private void fight(ServerPlayer one) {
      int since = this.since(), act = this.act();
      float left = this.getHealth() / this.getMaxHealth();
      this.bar.setProgress(left);
      this.hazards(one);
      if (this.hue() != CLEAR) {
         if (this.tickCount % 5 == 0) {
            this.in().sendParticles(Chapter3Colour.dust(COLORS[this.hue()], 1.0F), this.getX(), this.getY(), this.getZ(), 4, 1.3, 0.3, 1.3, 0.0);
         }
         if (this.stage == 3 && --this.splashed <= 0) {
            this.hue(CLEAR);
            this.unseen = 0;
         }
      } else {
         this.trace(one);
      }
      if (this.tickCount % 9 == 0 && act != Chapter3Parts.FALLEN) {
         this.sound(SoundEvents.PHANTOM_FLAP, 1.1F, 0.55F);
      }
      if (Combat.staggered(this) && act != Chapter3Parts.FALLEN) {
         this.down();
         return;
      }
      switch (act) {
         case Chapter3Parts.UNFOLD -> {
            if (since > 14) {
               this.steer(this.home.add(-5.0, 1.0, 0.0), 0.3, 0.1);
               this.face(one.position(), 6.0F);
            }
            if (since > 44) {
               this.fly(10);
            }
         }
         case Chapter3Parts.DRINK -> this.drink(since, one);
         case Chapter3Parts.BEAT -> this.beat(since, one);
         case Chapter3Parts.SWOOP -> this.swoop(since, one);
         case Chapter3Parts.SHAKE -> this.shake(since, one);
         case Chapter3Parts.DROP -> this.drop(since, one);
         case Chapter3Parts.FALLEN -> {
            this.setDeltaMovement(this.getDeltaMovement().multiply(0.7, 1.0, 0.7).add(0.0, this.onGround() ? 0.0 : -0.08, 0.0));
            if (since > 64 && !Combat.staggered(this)) {
               this.fly(16);
            }
         }
         default -> this.hover(one, left);
      }
   }

   private void fly(int rest) {
      this.rest = rest;
      this.act(Chapter3Parts.FLY);
   }

   private void down() {
      this.falls++;
      this.act(Chapter3Parts.FALLEN);
      this.sound(SoundEvents.PHANTOM_HURT, 1.6F, 0.6F);
   }

   /** Round the hunter, then to the next vat or the next blow. */
   private void hover(ServerPlayer one, float left) {
      boolean thirsty = this.stage < 3 && !this.drunk;
      if (!thirsty && this.stage < 3 && (left <= FLOOR[this.stage] + 0.01F || this.blows >= 6)) {
         this.stage++;
         com.huntercampaign.Ease.reach(one, this.stage);
         this.blows = 0;

         this.drunk = this.choked = false;
         thirsty = this.stage < 3;
         if (this.stage == 3) {
            this.fade(one);
         }
      }
      if (thirsty) {
         Vec3 vat = this.vat();
         Vec3 to = vat.add(0.0, 1.2, 0.0), flat = to.subtract(this.position()).multiply(1.0, 0.0, 1.0);
         this.face(vat.add(flat.lengthSqr() < 0.5 ? new Vec3(-3.0, 0.0, 0.0) : Vec3.ZERO), 10.0F);
         this.steer(to, 0.42, 0.14);
         if (this.position().distanceToSqr(to) < 1.0) {
            this.had = this.getHealth();
            this.act(Chapter3Parts.DRINK);
            this.sound(SoundEvents.HONEY_DRINK, 2.0F, 0.5F);
         }
         return;
      }
      this.turn += 0.03;
      double high = this.hue() == CLEAR ? 1.3 : 2.0;
      Vec3 middle = this.spot("middle"), to = one.position().add(Math.cos(this.turn) * 5.5, 0.0, Math.sin(this.turn) * 5.5);
      to = new Vec3(Math.clamp(to.x, middle.x - Chapter3Place.CL + 3, middle.x + Chapter3Place.CL - 3), this.floor() + high + 0.5 * Math.sin(this.tickCount * 0.08), Math.clamp(to.z, middle.z - Chapter3Place.CW + 3, middle.z + Chapter3Place.CW - 3));
      this.steer(to, 0.34, 0.14);
      this.face(one.position(), 12.0F);
      if (--this.rest > 0 || this.distanceToSqr(one) > 15.0 * 15.0) {
         return;
      }
      this.blows++;
      this.hit = false;
      switch (this.hue()) {
         case RED -> this.act(this.blows % 2 == 1 ? Chapter3Parts.BEAT : Chapter3Parts.SWOOP);
         case YELLOW -> this.act(Chapter3Parts.SHAKE);
         case BLUE -> this.act(Chapter3Parts.DROP);
         default -> this.act(Chapter3Parts.SWOOP);
      }
      this.spot = one.position();
   }

   private Vec3 vat() {
      return this.spot(ORDER[this.stage] == RED ? "vat.red" : ORDER[this.stage] == BLUE ? "vat.blue" : "vat.yellow");
   }

   private void drink(int since, ServerPlayer one) {
      int hue = ORDER[this.stage];
      Vec3 vat = this.vat();
      this.steer(vat.add(0.0, 0.9, 0.0), 0.2, 0.2);
      if (since % 5 == 0) {
         // the colour runs up into it
         this.in().sendParticles(Chapter3Colour.dust(COLORS[hue], 1.5F), vat.x, vat.y + since * 0.02, vat.z, 10, 0.9, 0.2, 0.9, 0.0);
         this.sound(SoundEvents.GENERIC_DRINK, 1.2F, 0.5F);
      }
      if (since == 12 && !this.choked) {
         Ruddock.say(one, "Hesper", "c3_scenes", this.stage == 0 ? "drinks" : "drinks.again", 0);
      }
      if (!this.choked && this.had - this.getHealth() > this.getMaxHealth() * 0.045F) {
         // hit hard enough: it chokes
         this.choked = true;
         this.chokes++;
         this.setDeltaMovement(this.position().subtract(vat).multiply(1.0, 0.0, 1.0).add(this.spot("middle").subtract(vat).normalize().scale(0.45)).add(0.0, 0.25, 0.0));
         Chapter3Colour.burst(this.in(), this.position(), COLORS[hue], 60, 1.2);
         Ruddock.say(one, "Tess", "c3_scenes", "chokes", 6);
         this.down();
         return;
      }
      if (since >= DRINKS) {
         this.drunk = true;
         this.drinks++;
         this.blows = 0;
         this.hue(hue);
         Chapter3Colour.cellar(this.in(), hue == RED ? 0 : hue == BLUE ? 1 : 2, true, vat, 0.35);
         Chapter3Colour.burst(this.in(), this.position(), COLORS[hue], 80, 1.5);
         this.sound(SoundEvents.BEACON_DEACTIVATE, 1.6F, 0.8F);
         Ruddock.say(one, "Tess", "c3_scenes", hue == RED ? "red" : hue == BLUE ? "blue" : "yellow", 14);
         this.fly(24);
      }
   }

   private void fade(ServerPlayer one) {
      this.hue(CLEAR);
      this.unseen = 0;
      this.splashed = 0;
      Chapter3Colour.cellar(this.in(), -1, true, this.position(), 0.6);
      this.sound(SoundEvents.ILLUSIONER_MIRROR_MOVE, 1.6F, 0.6F);
      Ruddock.say(one, "Tess", "c3_scenes", "where", 24);
      Ruddock.say(one, "Orla", "c3_scenes", "jars", 90);
   }

   /** Nobody sees it; but dust falls from it, and it has a shadow. */
   private void trace(ServerPlayer one) {
      if (this.tickCount % 3 == 0) {
         this.in().sendParticles(ParticleTypes.WHITE_ASH, this.getX(), this.getY(), this.getZ(), 5, 0.9, 0.1, 0.9, 0.0);
         this.in().sendParticles(Chapter3Colour.dust(0x77747A, 1.3F), this.getX(), this.floor() + 0.06, this.getZ(), 3, 0.7, 0.0, 0.7, 0.0);
      }
      if (++this.unseen > 300) {
         // long enough: Orla has a good arm
         this.unseen = 0;
         Ruddock.say(one, "Orla", "c3_scenes", "throws", 0);
         this.splash(1 + this.random.nextInt(3));
      }
   }

   /** Dye has burst near it. True if it got some. */
   boolean splash(int hue) {
      if (this.mode != FIGHT || this.stage < 3) {
         return false;
      }
      this.splashes++;
      this.hue(hue);
      this.splashed = SPLASHED;
      this.unseen = 0;
      Chapter3Colour.burst(this.in(), this.position(), COLORS[hue], 90, 1.4);
      this.sound(SoundEvents.GLASS_BREAK, 1.2F, 0.9F);
      this.sound(SoundEvents.PHANTOM_HURT, 1.3F, 0.8F);
      if (this.act() != Chapter3Parts.FALLEN) {
         this.fly(40);
      }
      return true;
   }

   private void beat(int since, ServerPlayer one) {
      this.setDeltaMovement(this.getDeltaMovement().scale(0.7));
      if (since < 15) {
         this.face(one.position(), 12.0F);
         if (since % 4 == 0) {
            this.in().sendParticles(ParticleTypes.SMALL_FLAME, this.getX(), this.getY(), this.getZ(), 8, 1.2, 0.5, 1.2, 0.01);
         }
      }
      Vec3 ahead = Vec3.directionFromRotation(0.0F, this.getYRot());
      if (since == 18) {
         this.sound(SoundEvents.PHANTOM_FLAP, 2.0F, 0.4F);
         this.sound(SoundEvents.FIRECHARGE_USE, 1.4F, 0.7F);
      }
      if (since >= 18 && since < 27) {
         double out = 1.5 + (since - 18) * 0.95;
         for (int i = -3; i <= 3; i++) {
            Vec3 by = ahead.yRot(i * 0.18F), at = this.position().add(by.scale(out));
            this.in().sendParticles(ParticleTypes.FLAME, at.x, this.floor() + 0.6, at.z, 3, 0.25, 0.4, 0.25, 0.02);
            this.in().sendParticles(Chapter3Colour.dust(0xE0502E, 1.4F), at.x, this.floor() + 1.0, at.z, 2, 0.3, 0.5, 0.3, 0.0);
         }
         Vec3 to = one.position().subtract(this.position()).multiply(1.0, 0.0, 1.0);
         if (!this.hit && to.length() < out + 0.8 && to.length() > out - 2.2 && to.normalize().dot(ahead) > 0.8 && one.getY() < this.floor() + 3.0) {
            this.hit = true;
            if (strike(this, one, BURN) == TOOK) {
               one.igniteForSeconds(2.0F);
            }
         }
      }
      if (since > 40) {
         this.fly(22);
      }
   }

   private void swoop(int since, ServerPlayer one) {
      boolean clear = this.hue() == CLEAR, burns = this.hue() == RED && this.stage < 3;
      int wind = clear ? 22 : 15;
      if (since < wind) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.6));
         this.face(one.position(), 30.0F);
         this.line = one.position().add(0.0, 0.9, 0.0).subtract(this.position()).normalize();
         if (since == wind - 7) {
            this.sound(SoundEvents.TRIDENT_RETURN, 1.2F, clear ? 0.9F : 1.3F);
            Fx.slash(this.in(), this.getX(), this.getY() + 0.3, this.getZ(), 4, 0.3, 0xFFFFFF);
         }
         return;
      }
      this.setDeltaMovement(this.line.scale(0.95));
      if (burns && since % 2 == 0) {
         this.flames.put(new Vec3(this.getX(), this.floor(), this.getZ()), this.tickCount + 70);
      }
      if (!this.hit && one.getBoundingBox().inflate(0.9, 0.4, 0.9).intersects(this.getBoundingBox())) {
         this.hit = true;
         if (strike(this, one, SWOOP_SHARE) == PARRIED) {
            this.setDeltaMovement(this.line.scale(-0.3).add(0.0, 0.2, 0.0));
            this.down();
            return;
         }
      }
      if (since > wind + 15 || this.horizontalCollision) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.3));
         this.fly(clear ? 50 : 24);
      }
   }

   private void shake(int since, ServerPlayer one) {
      this.steer(this.spot("middle").add(0.0, 3.2, 0.0), 0.3, 0.1);
      this.face(one.position(), 8.0F);
      if (since == 8 || since == 20 || since == 32) {
         Vec3 to = one.position().add(one.getDeltaMovement().multiply(6.0, 0.0, 6.0));
         this.clouds.add(new Cloud(new Vec3(to.x, this.floor(), to.z), this.tickCount + 38));
         this.sound(SoundEvents.SAND_FALL, 1.6F, 0.6F);
      }
      if (since > 48) {
         this.fly(26);
      }
   }

   private void drop(int since, ServerPlayer one) {
      if (since < 15) {
         this.steer(new Vec3(this.spot.x, this.floor() + 4.5, this.spot.z), 0.5, 0.2);
         if (since % 3 == 0) {
            Fx.ring(this.in(), this.spot.x, this.floor() + 0.1, this.spot.z, 0x3C6EC8);
         }
      } else if (since < 19) {
         this.setDeltaMovement(0.0, -1.3, 0.0);
      } else {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.5));
      }
      if (since == 19 || since == 29) {
         this.waves.add(new Wave(new Vec3(this.getX(), this.floor(), this.getZ()), this.tickCount));
         this.sound(SoundEvents.GENERIC_SPLASH, 1.5F, 0.6F);
         this.sound(SoundEvents.GLASS_BREAK, 0.7F, 0.5F);
         if (since == 19 && one.position().subtract(this.position()).horizontalDistance() < 2.0) {
            strike(this, one, WAVE);
         }
      }
      if (since > 48) {
         this.fly(30);
      }
   }

   /** What lies or runs about the room. */
   private void hazards(ServerPlayer one) {
      // copies: what brings the hunter down ends the fight, and clears them all
      List.copyOf(this.clouds).stream().filter(cloud -> {
         int left = cloud.bursts - this.tickCount;
         if (left > 0) {
            if (left % 3 == 0) {
               double wide = 3.4 * (1.0 - left / 42.0);
               for (int i = 0; i < 20; i++) {
                  double a = i * 0.314;
                  this.in().sendParticles(Chapter3Colour.dust(0xEDB41F, 1.0F), cloud.at.x + Math.cos(a) * 3.4, cloud.at.y + 0.15, cloud.at.z + Math.sin(a) * 3.4, 1, 0.0, 0.0, 0.0, 0.0);
               }
               this.in().sendParticles(Chapter3Colour.dust(0xF6DC7A, 1.2F), cloud.at.x, cloud.at.y + 0.15, cloud.at.z, 8, wide * 0.5, 0.05, wide * 0.5, 0.0);
            }
            return false;
         }
         this.in().sendParticles(Chapter3Colour.dust(0xEDB41F, 2.2F), cloud.at.x, cloud.at.y + 1.0, cloud.at.z, 110, 1.6, 0.9, 1.6, 0.0);
         this.in().playSound(null, cloud.at.x, cloud.at.y, cloud.at.z, SoundEvents.WIND_CHARGE_BURST.value(), SoundSource.HOSTILE, 1.3F, 0.8F);
         if (one.position().subtract(cloud.at).horizontalDistance() < 3.6 && one.getY() < cloud.at.y + 3.0 && strike(this, one, CLOUD) == TOOK) {
            one.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 35, 0, false, false, false));
         }
         return true;
      }).toList().forEach(this.clouds::remove);
      List.copyOf(this.waves).stream().filter(wave -> {
         double wide = (this.tickCount - wave.began) * 0.42;
         int many = 10 + (int)(wide * 5);
         for (int i = 0; i < many; i++) {
            double a = i * 6.2832 / many;
            this.in().sendParticles(Chapter3Colour.dust(i % 3 == 0 ? 0xBFE0F6 : 0x3C7CD0, 1.5F), wave.from.x + Math.cos(a) * wide, wave.from.y + 0.25, wave.from.z + Math.sin(a) * wide, 1, 0.05, 0.1, 0.05, 0.0);
         }
         double far = one.position().subtract(wave.from).horizontalDistance();
         if (Math.abs(far - wide) < 0.45 && one.getY() < wave.from.y + 0.45 && one.onGround() && strike(this, one, WAVE) == TOOK) {
            one.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2, false, false, false));
         }
         return wide > 15.0;
      }).toList().forEach(this.waves::remove);
      List.copyOf(this.flames.entrySet()).stream().filter(flame -> {
         Vec3 at = flame.getKey();
         if (this.tickCount % 4 == 0) {
            this.in().sendParticles(ParticleTypes.FLAME, at.x, at.y + 0.2, at.z, 2, 0.3, 0.1, 0.3, 0.01);
         }
         if (this.tickCount % 12 == 0 && one.position().subtract(at).horizontalDistance() < 0.8 && one.getY() < at.y + 1.0) {
            strike(this, one, FLAME);
         }
         return this.tickCount > flame.getValue();
      }).toList().forEach(this.flames.entrySet()::remove);
   }

   // ---------------------------------------------------------------- the end of it

   private void die(ServerPlayer one) {
      this.mode = DYING;
      FIGHTS.remove(one.getUUID());
      this.bar.removeAllPlayers();
      this.clouds.clear();
      this.waves.clear();
      this.flames.clear();
      this.setTarget(null);
      this.act(Chapter3Parts.DYING);
      this.hue(CLEAR);
      this.sound(SoundEvents.PHANTOM_DEATH, 1.6F, 0.5F);
   }

   private void dying() {
      int since = this.since();
      Vec3 middle = this.spot("middle");
      if (since < 30) {
         this.steer(middle.add(0.0, 0.2, 0.0), 0.5, 0.2);
      } else {
         this.setDeltaMovement(Vec3.ZERO);
      }
      if (since >= 30 && since % 4 == 0) {
         int c = COLORS[1 + since / 4 % 3];
         this.in().sendParticles(Chapter3Colour.dust(c, 1.8F), this.getX(), this.getY() + 0.5, this.getZ(), 16, 1.2, 0.6, 1.2, 0.0);
         Fx.motes(this.in(), this.getX(), this.getY() + 0.6, this.getZ(), 3, 1.0, 0.08, c);
      }
      if (since == 36) {
         Chapter3Colour.cellar(this.in(), -1, false, this.position(), 0.17);
         this.sound(SoundEvents.BEACON_ACTIVATE, 1.5F, 0.8F);
      }
      if (since == 60) {
         this.entityData.set(HUE, QUILT); // for a moment it is everything it ever ate
      }
      if (since >= 130) {
         for (int c : COLORS) {
            Chapter3Colour.burst(this.in(), this.position().add(0.0, 0.6, 0.0), c, 60, 1.8);
         }
         this.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 2.0F, 0.7F);
         ServerPlayer one = this.hunter();
         if (one != null) {
            Story.of(one).set("c3.motley", "dead");
            super.hurt(this.damageSources().playerAttack(one), this.getMaxHealth() * 20.0F);
         }
         if (this.isAlive()) {
            this.discard();
         }
      }
   }

   /** A hunter fell to it: they wake at the blue door, and it hangs on its wall again. */
   void fell() {
      this.again();
   }

   Vec3 back() {
      return this.back;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      if (this.level().isClientSide || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return super.hurt(source, amount);
      }
      if (this.mode != FIGHT || source.getEntity() == null || this.act() == Chapter3Parts.UNFOLD) {
         return false;
      }
      float before = this.getHealth();
      boolean hit = super.hurt(source, this.act() == Chapter3Parts.FALLEN || this.act() == Chapter3Parts.DRINK ? amount * 1.4F : this.stage == 3 && this.hue() != CLEAR ? amount * 1.5F : amount);
      if (source.getEntity() instanceof Tess) {
         this.setHealth(Math.max(this.getHealth(), before - this.getMaxHealth() * 0.005F));
      }
      return hit;
   }

   /** The last word on what a blow takes: no single one ends the fight, none is wasted, and no vat is skipped. */
   float takes(float damage, boolean byHunter) {
      // it is won while it lies or drinks or shows its colour at the end, not by striking at it in the air
      boolean open = this.act() == Chapter3Parts.FALLEN || this.act() == Chapter3Parts.DRINK;
      float whole = this.getMaxHealth(), most = Math.clamp(damage, byHunter ? whole * 0.008F : 0.0F, whole * (open ? 0.04F : this.stage == 3 && this.hue() != CLEAR ? 0.03F : 0.024F));
      float floor = this.stage < 3 ? (FLOOR[this.stage] - 0.04F) * whole : 1.0F;
      if (this.stage < 3 && !this.drunk) {
         // not before it has drunk: the vat comes first
         floor = Math.max(floor, (this.stage == 0 ? 0.88F : FLOOR[this.stage - 1] - 0.1F) * whole);
      }
      if (byHunter && this.hunter() != null) {
         most /= com.huntercampaign.Ease.brings(this.hunter());
      }
      most = Math.max(0.0F, Math.min(most, this.getHealth() - floor));
      if (this.stage == 3 &&
 this.getHealth() - most <= 1.5F) {
         ServerPlayer one = this.hunter();
         if (one != null) {
            this.die(one);
         }
      }
      return most;
   }

   /** Cloths and lanterns hang where it flies: it goes through those, and keeps to the room and over the vats. */
   @Override
   public void travel(Vec3 input) {
      if (this.level().isClientSide || this.back == null) {
         super.travel(input);
         return;
      }
      Vec3 middle = this.spot("middle"), to = this.position().add(this.getDeltaMovement());
      double x = Math.clamp(to.x, middle.x - Chapter3Place.CL + 1.6, middle.x + Chapter3Place.CL - (this.act() == Chapter3Parts.CLOTH || this.act() == Chapter3Parts.UNFOLD ? 0.0 : 1.6)), z = Math.clamp(to.z, middle.z - Chapter3Place.CW + 1.4, middle.z + Chapter3Place.CW - 1.4), low = this.floor();
      for (String vat : List.of("vat.red", "vat.blue", "vat.yellow")) {
         if (this.spot(vat).subtract(x, 0.0, z).horizontalDistance() < 4.4) {
            low = this.floor() + 1.2;
         }
      }
      double y = Math.clamp(to.y, low, this.floor() + 6.5);
      this.horizontalCollision = Math.abs(x - to.x) + Math.abs(z - to.z) > 0.01;
      this.setOnGround(to.y <= low);
      this.setPos(x, y, z);
      this.setDeltaMovement(this.getDeltaMovement().scale(0.92));
      this.calculateEntityAnimation(false);
   }

   @Override
   public boolean isPushable() {
      return false;
   }

   @Override
   public void knockback(double strength, double x, double z) {
   }

   @Override
   public void remove(RemovalReason reason) {
      this.bar.removeAllPlayers();
      super.remove(reason);
   }

   @Override
   public boolean shouldBeSaved() {
      return false; // the scene hangs it up again
   }

   @Override
   public void addAdditionalSaveData(CompoundTag tag) {
      super.addAdditionalSaveData(tag);
   }
}
