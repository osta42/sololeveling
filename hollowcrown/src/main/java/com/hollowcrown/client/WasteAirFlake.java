package com.hollowcrown.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * One fleck of ash: it falls, or in a storm is driven sideways as a streak. It lives only under open sky: where its
 * column's ground, wall or roof is higher than it is, it is gone, so there is never one indoors or behind a wall.
 * It touches nothing but itself when it ticks (Particle Core ticks particles on other threads).
 */
final class WasteAirFlake extends TextureSheetParticle {
   /** Mean lives in ticks. */
   static final int LIFE = 110, STREAK_LIFE = 24;
   private final boolean streak;
   private final float full, width, swing, phase, heavy;
   private int landed;

   WasteAirFlake(ClientLevel level, double x, double y, double z, boolean streak, float storm, TextureAtlasSprite sprite) {
      super(level, x, y, z);
      this.streak = streak;
      this.setSprite(sprite);
      this.hasPhysics = false;
      this.lifetime = Math.round((streak ? STREAK_LIFE : LIFE) * (0.7F + 0.6F * this.random.nextFloat()));
      this.heavy = streak ? 0.01F + 0.03F * this.random.nextFloat() : 0.028F + 0.04F * this.random.nextFloat();
      this.swing = 0.006F + 0.012F * this.random.nextFloat();
      this.phase = this.random.nextFloat() * 6.28F;
      this.xd = WasteAir.windX;
      this.zd = WasteAir.windZ;
      this.yd = -this.heavy;
      // pale ash, some of it charred; a storm's is warmer
      float v = this.random.nextFloat() < 0.24F ? 0.30F + 0.12F * this.random.nextFloat() : 0.70F + 0.2F * this.random.nextFloat();
      this.setColor(v, v * Mth.lerp(storm, 0.985F, 0.91F), v * Mth.lerp(storm, 0.96F, 0.78F));
      this.full = streak ? 0.38F + 0.32F * this.random.nextFloat() : 0.75F + 0.2F * this.random.nextFloat();
      this.width = 0.018F + 0.022F * this.random.nextFloat();
      this.quadSize = streak ? 0.28F + 0.42F * this.random.nextFloat() : 0.035F + 0.05F * this.random.nextFloat() * this.random.nextFloat() + 0.012F;
      this.roll = this.oRoll = streak ? 0 : this.phase;
      this.alpha = 0;
   }

   @Override
   public void tick() {
      this.xo = this.x;
      this.yo = this.y;
      this.zo = this.z;
      this.oRoll = this.roll;
      if (++this.age >= this.lifetime || this.landed > 0 && ++this.landed > 16) {
         this.remove();
         return;
      }
      float ends = Math.min(1, Math.min(this.age, this.lifetime - this.age) / (this.streak ? 5F : 14F));
      this.alpha = this.full * (this.landed > 0 ? Math.min(ends, 1 - this.landed / 16F) : ends);
      if (this.landed > 0) {
         return;
      }
      double ease = this.streak ? 0.2 : 0.07, wave = this.age * 0.11 + this.phase;
      this.xd += (WasteAir.windX * (this.streak ? 1.25 : 0.8) - this.xd) * ease;
      this.zd += (WasteAir.windZ * (this.streak ? 1.25 : 0.8) - this.zd) * ease;
      this.yd = -this.heavy + (this.streak ? 0.02 : 0.004) * Math.sin(wave * 1.7);
      double x = this.x + this.xd + this.swing * Math.sin(wave), y = this.y + this.yd, z = this.z + this.zd + this.swing * Math.cos(wave * 0.8);
      double ground = this.level.getHeight(Heightmap.Types.MOTION_BLOCKING, Mth.floor(x), Mth.floor(z));
      if (y < ground + 0.03) {
         if (this.streak || ground - y > 0.4) {
            this.remove(); // a wall
            return;
         }
         this.landed = 1;
         y = ground + 0.03;
      }
      this.setPos(x, y, z);
      if (!this.streak) {
         this.roll += 0.05F * Mth.sin((float) wave * 0.6F);
      }
   }

   @Override
   public void render(VertexConsumer out, Camera camera, float partial) {
      if (!this.streak) {
         super.render(out, camera, partial);
         return;
      }
      // a thin blade lying along its way, turned to the eye
      Vec3 cam = camera.getPosition();
      double x = Mth.lerp(partial, this.xo, this.x) - cam.x, y = Mth.lerp(partial, this.yo, this.y) - cam.y, z = Mth.lerp(partial, this.zo, this.z) - cam.z;
      double speed = Math.sqrt(this.xd * this.xd + this.yd * this.yd + this.zd * this.zd);
      if (speed < 1.0E-4) {
         return;
      }
      double dx = this.xd / speed, dy = this.yd / speed, dz = this.zd / speed;
      double sx = dy * z - dz * y, sy = dz * x - dx * z, sz = dx * y - dy * x, side = Math.sqrt(sx * sx + sy * sy + sz * sz);
      if (side < 1.0E-4) {
         return;
      }
      double w = this.width / side, l = this.quadSize * Math.min(1, 0.25 + speed);
      sx *= w;
      sy *= w;
      sz *= w;
      dx *= l;
      dy *= l;
      dz *= l;
      int light = this.getLightColor(partial);
      this.corner(out, x - dx - sx, y - dy - sy, z - dz - sz, this.getU0(), this.getV1(), light);
      this.corner(out, x + dx - sx, y + dy - sy, z + dz - sz, this.getU1(), this.getV1(), light);
      this.corner(out, x + dx + sx, y + dy + sy, z + dz + sz, this.getU1(), this.getV0(), light);
      this.corner(out, x - dx + sx, y - dy + sy, z - dz + sz, this.getU0(), this.getV0(), light);
      // seen from the other side as well
      this.corner(out, x - dx + sx, y - dy + sy, z - dz + sz, this.getU0(), this.getV0(), light);
      this.corner(out, x + dx + sx, y + dy + sy, z + dz + sz, this.getU1(), this.getV0(), light);
      this.corner(out, x + dx - sx, y + dy - sy, z + dz - sz, this.getU1(), this.getV1(), light);
      this.corner(out, x - dx - sx, y - dy - sy, z - dz - sz, this.getU0(), this.getV1(), light);
   }

   private void corner(VertexConsumer out, double x, double y, double z, float u, float v, int light) {
      out.addVertex((float) x, (float) y, (float) z).setUv(u, v).setColor(this.rCol, this.gCol, this.bCol, this.alpha).setLight(light);
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }
}
