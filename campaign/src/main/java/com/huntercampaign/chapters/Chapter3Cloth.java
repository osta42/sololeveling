package com.huntercampaign.chapters;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/**
 * What hangs, drips and steeps in Madder: cloths, the lines they hang on, the dye in the vats with hoops and ladle, spills. Each
 * knows its own dye and whose colour it goes with; it is white while that is gone. One walks through it and it gives way.
 */
public final class Chapter3Cloth extends Entity {
   /** HANG: a cloth over a line or a beam. SWAG: one slung from beam to beam. BOLT: one rolled up; drop says its pattern (0 none, 1 stripes, 2 rings, 3 waves). VAT: dye, hoops, ladle. ROPE, SPILL. */
   public static final int HANG = 0, SWAG = 1, VAT = 2, ROPE = 3, SPILL = 4, BOLT = 5;
   /** Zones 0 to 2 are the cellar's vats. TOWN has its colour when the town has; FIXED always. AWAY does not belong to Madder's plan. */
   static final int TOWN = 3, FIXED = 4, AWAY = 5;
   static final int RED = 0xC41F2E, ORANGE = 0xEB7426, PINK = 0xE8799E, MAGENTA = 0xBE2C82, BLUE = 0x2156C4, SKY = 0x4FA9E6, TEAL = 0x149AA0, PURPLE = 0x7433B4, YELLOW = 0xF6C01E, LIME = 0x93C62C, GREEN = 0x2A9146, CRIMSON = 0x8E1230;
   static final int PALE = 0xECE9E2;

   private static final EntityDataAccessor<Integer> STYLE = of(EntityDataSerializers.INT), COLOR = of(EntityDataSerializers.INT), SEED = of(EntityDataSerializers.INT), GLOW = of(EntityDataSerializers.INT);
   private static final EntityDataAccessor<Float> WIDE = of(EntityDataSerializers.FLOAT), LONG = of(EntityDataSerializers.FLOAT), DROP = of(EntityDataSerializers.FLOAT), THICK = of(EntityDataSerializers.FLOAT);

   private static <T> EntityDataAccessor<T> of(net.minecraft.network.syncher.EntityDataSerializer<T> kind) {
      return SynchedEntityData.defineId(Chapter3Cloth.class, kind);
   }

   /** One of them on paper, in the plan's own coordinates. long_: how far it hangs or reaches; drop: from where it hangs to the floor (0: no puddle). */
   record Spec(int style, double x, double y, double z, float yaw, double wide, double long_, double drop, double thick, int dye, int zone, int glow) {
   }

   private int dye = PALE, zone = FIXED, stamp;
   private float pattern;

   // what only the client keeps: the colour soaking in from the hem, and who pushes
   public int was, now = -1;
   /** What the renderer keeps of it between two frames. */
   public Object drawn;
   public float soak = 1.0F, push, pushAt, pushWas, wind = 1.0F;

   public Chapter3Cloth(EntityType<? extends Chapter3Cloth> type, Level level) {
      super(type, level);
      this.noPhysics = true;
      this.setNoGravity(true);
   }

   static Chapter3Cloth make(ServerLevel level, Spec s, Vec3 o, int stamp) {
      Chapter3Cloth one = new Chapter3Cloth(Chapter3.CLOTH.get(), level);
      one.moveTo(o.x + s.x, o.y + s.y, o.z + s.z, s.yaw, 0.0F);
      one.dye = s.dye;
      one.zone = s.zone;
      one.stamp = stamp;
      one.entityData.set(STYLE, s.style);
      one.entityData.set(WIDE, (float)s.wide);
      one.entityData.set(LONG, (float)s.long_);
      one.entityData.set(DROP, (float)s.drop);
      one.entityData.set(THICK, (float)s.thick);
      one.entityData.set(GLOW, s.glow);
      one.entityData.set(SEED, (int)(Chapter3Kit.chance(Mth.floor(s.x * 7), Mth.floor(s.y * 7), Mth.floor(s.z * 7)) * 100000));
      one.entityData.set(COLOR, one.dyed(level));
      level.addFreshEntity(one);
      return one;
   }

   /** Madder's own; the ones in Threescore are not. */
   boolean mine() {
      return this.zone != AWAY;
   }

   /** A Bolt-Eater has had its pattern, or (false) it is whole again. */
   void eaten(boolean eaten) {
      if (this.pattern == 0.0F) {
         this.pattern = this.drop();
      }
      this.entityData.set(DROP, eaten ? 0.0F : this.pattern);
   }

   /** The pattern of a bolt, eaten or not; 0: none, or no bolt. */
   int patterned() {
      return this.style() == BOLT ? Math.round(this.pattern > 0.0F ? this.pattern : this.drop()) : 0;
   }

   private int dyed(ServerLevel level) {
      return this.zone >= FIXED || !Chapter3Colour.white(level, this.zone, this.position()) ? this.dye : this.style() == SPILL ? 0xD3CFC6 : PALE;
   }

   @Override
   protected void defineSynchedData(SynchedEntityData.Builder builder) {
      builder.define(STYLE, 0).define(COLOR, PALE).define(SEED, 0).define(GLOW, 0).define(WIDE, 1.0F).define(LONG, 1.0F).define(DROP, 0.0F).define(THICK, 0.0F);
   }

   public int style() {
      return this.entityData.get(STYLE);
   }

   public int color() {
      return this.entityData.get(COLOR);
   }

   public int seed() {
      return this.entityData.get(SEED);
   }

   public int glow() {
      return this.entityData.get(GLOW);
   }

   public float wide() {
      return this.entityData.get(WIDE);
   }

   public float long_() {
      return this.entityData.get(LONG);
   }

   public float drop() {
      return this.entityData.get(DROP);
   }

   public float thick() {
      return this.entityData.get(THICK);
   }

   @Override
   public void tick() {
      this.baseTick();
      if (this.level() instanceof ServerLevel level) {
         if ((this.tickCount + this.getId()) % 4 == 0) {
            if (this.zone != AWAY && this.stamp != Chapter3Ground.of(level).stamp) {
               this.discard(); // Madder was built anew since
               return;
            }
            int to = this.dyed(level);
            if (to != this.color()) {
               this.entityData.set(COLOR, to);
            }
         }
         return;
      }
      int color = this.color();
      if (this.now == -1) {
         this.was = this.now = color;
      } else if (this.now != color) {
         this.was = this.now;
         this.now = color;
         this.soak = 0.0F;
      }
      this.soak = Math.min(1.0F, this.soak + 0.022F);
      if (this.tickCount % 40 == 1) {
         this.wind = this.level().canSeeSky(this.blockPosition().above()) ? 2.4F : 1.0F;
      }
      int style = this.style();
      if (style == HANG) {
         this.pushed();
      } else if (style == VAT && this.wide() > 3.0F && this.random.nextInt(5) == 0) {
         // the great vats breathe their colour
         double a = this.random.nextDouble() * Math.PI * 2, r = Math.sqrt(this.random.nextDouble()) * (this.wide() - 0.4);
         Vector3f c = new Vector3f((color >> 16 & 255) / 255.0F, (color >> 8 & 255) / 255.0F, (color & 255) / 255.0F);
         this.level().addParticle(new DustParticleOptions(c, 0.7F + this.random.nextFloat() * 0.5F), this.getX() + Math.cos(a) * r, this.getY() + this.drop() + 0.1 + this.random.nextDouble() * 1.2, this.getZ() + Math.sin(a) * r, 0.0, 0.05, 0.0);
      }
   }

   /** Whoever comes near moves it out of the way. */
   private void pushed() {
      this.pushWas = this.push;
      float want = 0.0F;
      double cos = Math.cos(Math.toRadians(this.getYRot())), sin = Math.sin(Math.toRadians(this.getYRot()));
      for (Player one : this.level().players()) {
         double dx = one.getX() - this.getX(), dz = one.getZ() - this.getZ(), along = dx * cos + dz * sin, off = -dx * sin + dz * cos;
         if (Math.abs(along) < this.wide() / 2 + 0.5 && Math.abs(off) < 1.0 && one.getY() < this.getY() && one.getY() + 1.9 > this.getY() - this.long_()) {
            want = (float)((off > 0 ? -1 : 1) * (1.0 - Math.abs(off)) * 0.9);
            this.pushAt = (float)along;
         }
      }
      this.push += (want - this.push) * (want == 0.0F ? 0.08F : 0.35F);
   }

   @Override
   public AABB getBoundingBoxForCulling() {
      double side = (this.style() == VAT ? this.long_() : this.style() == SWAG ? Math.max(this.wide(), this.long_()) / 2 : this.style() == SPILL ? this.wide() : this.wide() / 2) + 0.8;
      double under = this.style() == HANG ? Math.max(this.long_(), this.drop()) + 0.3 : 1.5, over = this.style() == VAT ? 3.0 : 0.5;
      return new AABB(this.getX() - side, this.getY() - under, this.getZ() - side, this.getX() + side, this.getY() + over, this.getZ() + side);
   }

   @Override
   public boolean shouldRenderAtSqrDistance(double far) {
      double most = this.style() == SPILL || this.style() == ROPE ? 48.0 : 100.0;
      return far < most * most;
   }

   @Override
   public boolean isPickable() {
      return false;
   }

   @Override
   public boolean canBeHitByProjectile() {
      return false;
   }

   @Override
   public boolean hurt(DamageSource source, float amount) {
      return false;
   }

   @Override
   public net.minecraft.world.level.material.PushReaction getPistonPushReaction() {
      return net.minecraft.world.level.material.PushReaction.IGNORE;
   }

   @Override
   protected void readAdditionalSaveData(CompoundTag tag) {
      this.dye = tag.getInt("dye");
      this.zone = tag.getInt("zone");
      this.stamp = tag.getInt("stamp");
      this.entityData.set(STYLE, tag.getInt("style"));
      this.entityData.set(COLOR, tag.getInt("color"));
      this.entityData.set(SEED, tag.getInt("seed"));
      this.entityData.set(GLOW, tag.getInt("glow"));
      this.entityData.set(WIDE, tag.getFloat("wide"));
      this.entityData.set(LONG, tag.getFloat("long"));
      this.entityData.set(DROP, tag.getFloat("drop"));
      this.entityData.set(THICK, tag.getFloat("thick"));
   }

   @Override
   protected void addAdditionalSaveData(CompoundTag tag) {
      tag.putInt("dye", this.dye);
      tag.putInt("zone", this.zone);
      tag.putInt("stamp", this.stamp);
      tag.putInt("style", this.style());
      tag.putInt("color", this.color());
      tag.putInt("seed", this.seed());
      tag.putInt("glow", this.glow());
      tag.putFloat("wide", this.wide());
      tag.putFloat("long", this.long_());
      tag.putFloat("drop", this.pattern > 0.0F ? this.pattern : this.drop());
      tag.putFloat("thick", this.thick());
   }
}
