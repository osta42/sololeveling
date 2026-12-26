package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The rule of the Kiln Village, for everything made of its clay (docs/gates/d1-kiln-village.md, section 2): wet clay heals,
 * baked clay breaks. One of these goes with each creature and counts how hot it is; creatures and the Potter share it.
 */
final class GateD1Clay {
   /** Warnings are glaze blue with white: everything else that shines here is orange. */
   static final int BLUE = 0x58C8FF, WHITE = 0xF2FBFF, ORANGE = 0xFF8A2C;
   /** The creature's flags its art and shape go by. */
   static final int DRYING = 0, FIRED = 1;
   private static final ResourceLocation PACE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gd1_baked");

   /** What a creature of clay has to say about itself. */
   interface Of {
      GateD1Clay clay();

      /** It has just been baked. */
      void baked(ServerLevel level);

      /** It has just been made wet again. */
      default void soaked(ServerLevel level) {
      }

      /** A kiln breathed on it. */
      default void breath(ServerLevel level) {
         this.clay().warm(level, 1000);
      }
   }

   final FloorMob mob;
   /** Heat it takes to be dry to look at, and to be baked. */
   final double dry, full;
   /** What of a blow gets through wet and baked, what it heals wet (a share a second), and its pace once baked. */
   final float wetShare, bakedShare, heals;
   final double pace;
   double heat;
   private int unhurt;

   GateD1Clay(FloorMob mob, double full, float wetShare, float bakedShare, float heals, double pace) {
      this.mob = mob;
      this.full = full;
      this.dry = full * 0.42;
      this.wetShare = wetShare;
      this.bakedShare = bakedShare;
      this.heals = heals;
      this.pace = pace;
   }

   boolean fired() {
      return this.mob.flag(FIRED);
   }

   boolean drying() {
      return this.mob.flag(DRYING);
   }

   /** What its shape's name ends in. */
   String suffix() {
      return this.fired() ? "_fired" : this.drying() ? "_dry" : "";
   }

   // ---------------------------------------------------------------- heat

   /** Every tick: {@code rate} is what a tick on the tiles gives. */
   void tick(ServerLevel level, GateD1Fight fight, double rate, float most) {
      this.unhurt++;
      if (!this.fired()) {
         if (fight != null && fight.hot(this.mob)) {
            this.warm(level, rate);
         } else {
            this.heat = Math.max(0, this.heat - 0.25);
            if (this.drying() && this.heat < this.dry * 0.7) {
               this.mob.flag(DRYING, false);
               this.mob.sound(SoundEvents.MUD_STEP, 1.0F, 0.6F);
            }
         }
      }
      double w = this.mob.getBbWidth() * 0.5, h = this.mob.getBbHeight();
      if (this.fired()) {
         if (this.mob.tickCount % 7 == 0) {
            level.sendParticles(ParticleTypes.LAVA, this.mob.getX(), this.mob.getY() + h * 0.6, this.mob.getZ(), 1, w * 0.5, h * 0.2, w * 0.5, 0);
         }
      } else if (this.heat > 3) {
         if (this.mob.tickCount % Math.max(1, 5 - (int)(4 * this.heat / this.full)) == 0) {
            level.sendParticles(ParticleTypes.CLOUD, this.mob.getX(), this.mob.getY() + h * 0.7, this.mob.getZ(), 1, w * 0.7, h * 0.3, w * 0.7, 0.02);
         }
         if (this.mob.tickCount % 12 == 0) {
            this.mob.sound(SoundEvents.LAVA_EXTINGUISH, 0.35F, 0.9F + 0.6F * (float)(this.heat / this.full));
         }
      } else if (this.mob.tickCount % 9 == 0) {
         level.sendParticles(new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.CLAY.defaultBlockState()), this.mob.getX(), this.mob.getY() + h * 0.5, this.mob.getZ(), 1, w, h * 0.2, w, 0);
      }
      if (!this.fired() && !this.drying() && this.unhurt > 50 && this.unhurt % 10 == 0 && this.mob.isAlive() && this.mob.getHealth() < this.mob.getMaxHealth() * most) {
         this.mob.setHealth(Math.min(this.mob.getMaxHealth() * most, this.mob.getHealth() + this.mob.getMaxHealth() * this.heals * 0.5F));
         // it closes: wet light runs up it
         Fx.motes(level, this.mob.getX(), this.mob.getY() + h * 0.4, this.mob.getZ(), 3, w, 0.05, 0xA8BACE);
         if (this.unhurt % 20 == 0) {
            this.mob.sound(SoundEvents.SLIME_BLOCK_PLACE, 0.6F, 0.6F);
         }
      }
   }

   /** Takes in heat. Past {@link #full} it is baked. */
   void warm(ServerLevel level, double by) {
      if (this.fired() || !this.mob.isAlive() || by <= 0) {
         return;
      }
      this.heat += by;
      if (this.heat >= this.full) {
         this.bake(level);
      } else if (!this.drying() && this.heat >= this.dry) {
         this.mob.flag(DRYING, true);
         this.mob.sound(SoundEvents.FIRE_EXTINGUISH, 0.8F, 1.3F);
      }
   }

   private void bake(ServerLevel level) {
      this.heat = this.full;
      this.mob.flag(DRYING, false);
      this.mob.flag(FIRED, true);
      this.pace(this.pace);
      double h = this.mob.getBbHeight();
      this.mob.sound(SoundEvents.FIRE_EXTINGUISH, 1.4F, 0.7F);
      this.mob.sound(SoundEvents.DECORATED_POT_PLACE, 1.6F, 0.7F);
      level.sendParticles(ParticleTypes.POOF, this.mob.getX(), this.mob.getY() + h * 0.5, this.mob.getZ(), 14, this.mob.getBbWidth() * 0.5, h * 0.3, this.mob.getBbWidth() * 0.5, 0.05);
      Fx.shards(level, this.mob.getX(), this.mob.getY() + h * 0.6, this.mob.getZ(), 18, 0.5, 0.3, ORANGE);
      ((Of)this.mob).baked(level);
   }

   /** Water: whatever it was, it is wet clay again. */
   void soak(ServerLevel level) {
      boolean was = this.fired() || this.drying();
      this.heat = 0;
      this.mob.flag(DRYING, false);
      this.mob.flag(FIRED, false);
      this.pace(0);
      if (was) {
         this.mob.sound(SoundEvents.FIRE_EXTINGUISH, 1.2F, 1.0F);
         level.sendParticles(ParticleTypes.CLOUD, this.mob.getX(), this.mob.getY() + this.mob.getBbHeight() * 0.5, this.mob.getZ(), 16, 0.4, 0.5, 0.4, 0.06);
         ((Of)this.mob).soaked(level);
      }
   }

   private void pace(double more) {
      AttributeInstance speed = this.mob.getAttribute(Attributes.MOVEMENT_SPEED);
      if (speed != null) {
         speed.removeModifier(PACE);
         if (more != 0) {
            speed.addTransientModifier(new AttributeModifier(PACE, more, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
         }
      }
   }

   // ---------------------------------------------------------------- blows

   /** What is left of a blow, by the state of the clay. Fire of any kind also dries it. */
   float takes(DamageSource source, float amount) {
      if (!(source.getEntity() instanceof LivingEntity) || !(this.mob.level() instanceof ServerLevel level)) {
         return amount;
      }
      this.unhurt = 0;
      if (source.is(DamageTypeTags.IS_FIRE)) {
         this.warm(level, 6 + 90 * Math.min(0.5, amount / this.mob.getMaxHealth()));
      }
      boolean fired = this.fired();
      if (this.mob.tickCount % 2 == 0) {
         this.mob.sound(fired ? SoundEvents.DECORATED_POT_HIT : this.drying() ? SoundEvents.PACKED_MUD_HIT : SoundEvents.SLIME_BLOCK_HIT, 1.0F, fired ? 1.2F : 0.7F);
      }
      bits(level, this.mob, fired ? Blocks.TERRACOTTA : Blocks.CLAY, 7);
      return amount * (fired ? this.bakedShare : this.drying() ? 1.0F : this.wetShare);
   }

   /** It is over: slumps wet, or goes to pieces, and the pieces fly at clay near by but never at a hunter. */
   void broken(ServerLevel level, GateD1Fight fight) {
      if (!this.fired()) {
         this.mob.sound(SoundEvents.MUD_BREAK, 1.4F, 0.5F);
         this.mob.sound(SoundEvents.HONEY_BLOCK_SLIDE, 1.0F, 0.6F);
         bits(level, this.mob, Blocks.CLAY, 24);
         return;
      }
      this.mob.sound(SoundEvents.DECORATED_POT_SHATTER, 2.0F, 0.8F);
      this.mob.sound(SoundEvents.DECORATED_POT_BREAK, 1.6F, 0.6F);
      bits(level, this.mob, Blocks.TERRACOTTA, 60);
      Fx.shards(level, this.mob.getX(), this.mob.getY() + this.mob.getBbHeight() * 0.5, this.mob.getZ(), 26, 0.9, 0.5, ORANGE);
      if (fight == null || fight.stage.won) {
         return;
      }
      for (FloorMob other : near(this.mob, SHATTER)) {
         float share = other instanceof GateD1Potter ? 0.02F : ((Of)other).clay().fired() ? 0.4F : 0.1F;
         // one after another, so a row of them goes like a row of plates
         fight.stage.after(3, () -> {
            if (other.isAlive() && !fight.stage.won) {
               fight.stage.hurt(other, share);
               bits(level, other, Blocks.TERRACOTTA, 10);
               other.sound(SoundEvents.DECORATED_POT_HIT, 1.2F, 0.9F);
            }
         });
      }
   }

   /** How far the pieces of a baked one fly. */
   static final double SHATTER = 2.6;

   // ---------------------------------------------------------------- shared by the creatures

   /** Everything of clay near this one and awake. */
   static List<FloorMob> near(FloorMob mob, double reach) {
      List<FloorMob> all = new ArrayList<>();
      for (FloorMob other : mob.level().getEntitiesOfClass(FloorMob.class, mob.getBoundingBox().inflate(reach), m -> m != mob && m instanceof Of && m.isAlive() && !m.asleep())) {
         all.add(other);
      }
      return all;
   }

   static void bits(ServerLevel level, FloorMob mob, Block of, int many) {
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, of.defaultBlockState()), mob.getX(), mob.getY() + mob.getBbHeight() * 0.55, mob.getZ(), many, mob.getBbWidth() * 0.4, mob.getBbHeight() * 0.25,
         mob.getBbWidth() * 0.4, 0.1);
   }

   static void dust(ServerLevel level, Vec3 at, int colour, float size) {
      level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(colour).toVector3f(), size), at.x, at.y, at.z, 1, 0, 0, 0, 0);
   }

   /** Two blue edges and a white line between: something will come along here. */
   static void lane(ServerLevel level, Vec3 from, double yaw, double length, double half) {
      double a = Math.toRadians(yaw), dx = -Math.sin(a), dz = Math.cos(a);
      for (double t = 0.8; t <= length; t += 0.8) {
         for (int side = -1; side <= 1; side++) {
            dust(level, new Vec3(from.x + dx * t - dz * half * side, from.y + 0.15, from.z + dz * t + dx * half * side), side == 0 ? WHITE : BLUE, side == 0 ? 0.8F : 1.3F);
         }
      }
   }

   /** A weapon's blow at everyone in reach before it, which can be parried: {@code then} for each it hurt. Returns how many. */
   static int strike(FloorMob mob, double reach, float arc, float power, Consumer<ServerPlayer> then) {
      int hit = 0;
      for (ServerPlayer player : mob.hunters(reach + 4.0)) {
         if (DeepBoss.flat(mob.getX(), mob.getZ(), player) <= reach + 0.4 && mob.off(player) <= arc / 2.0F && Math.abs(player.getY() - mob.getY()) < 4.0
            && Fight.hurt(player, mob.damageSources().mobAttack(mob), mob.power(power))) {
            hit++;
            then.accept(player);
         }
      }
      return hit;
   }

   static void push(FloorMob mob, ServerPlayer player, float power) {
      Fight.throwBack(player, mob.getX(), mob.getZ(), mob.throwing() * Math.clamp(power, 0.6, 1.2), 0.36);
   }
}
