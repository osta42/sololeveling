package com.sololeveling.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sololeveling.Fx;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import org.joml.Quaternionf;

/** The System's particles (see {@link Fx}): tinted with the skill's colour, lit at full brightness, see-through. */
public class SystemParticle extends TextureSheetParticle {
   enum Kind {
      SHARD, GLYPH, MOTE, RING, SLASH, RUNE, GRAND_RUNE
   }

   private final Kind kind;
   private final float size;
   private float spin;
   private float oSpin;
   private final float spinSpeed;

   SystemParticle(ClientLevel level, double x, double y, double z, double dx, double dy, double dz, ColorParticleOption colour, SpriteSet sprites, Kind kind) {
      super(level, x, y, z);
      this.kind = kind;
      this.xd = dx;
      this.yd = dy;
      this.zd = dz;
      this.rCol = colour.getRed();
      this.gCol = colour.getGreen();
      this.bCol = colour.getBlue();
      this.hasPhysics = false;
      this.gravity = 0.0F;
      this.pickSprite(sprites);
      this.spin = this.random.nextFloat() * Mth.TWO_PI;
      this.oSpin = this.spin;
      switch (kind) {
         case SHARD -> {
            this.lifetime = 10 + this.random.nextInt(7);
            this.size = 0.09F + this.random.nextFloat() * 0.05F;
            this.friction = 0.86F;
            this.spinSpeed = 0.0F;
         }
         case GLYPH -> {
            this.lifetime = 22 + this.random.nextInt(12);
            this.size = 0.09F + this.random.nextFloat() * 0.04F;
            this.friction = 0.9F;
            this.yd += 0.025;
            this.spinSpeed = 0.0F;
         }
         case MOTE -> {
            this.lifetime = 24 + this.random.nextInt(18);
            this.size = 0.09F + this.random.nextFloat() * 0.05F;
            this.friction = 0.94F;
            this.yd += 0.012;
            this.spinSpeed = 0.0F;
         }
         case RING -> {
            this.lifetime = 10;
            this.size = 1.7F;
            this.friction = 1.0F;
            this.spinSpeed = 0.0F;
         }
         case SLASH -> {
            this.lifetime = 7;
            this.size = 0.8F + this.random.nextFloat() * 0.3F;
            this.friction = 1.0F;
            this.roll = this.random.nextFloat() * Mth.TWO_PI;
            this.oRoll = this.roll;
            this.spinSpeed = 0.0F;
         }
         case RUNE -> {
            this.lifetime = 28;
            this.size = 1.4F;
            this.friction = 1.0F;
            this.spinSpeed = 0.05F;
         }
         default -> {
            this.lifetime = 46;
            this.size = 3.0F;
            this.friction = 1.0F;
            this.spinSpeed = 0.03F;
         }
      }
      this.quadSize = this.size;
   }

   @Override
   public void tick() {
      super.tick();
      this.oSpin = this.spin;
      this.spin += this.spinSpeed;
      float t = (float)this.age / this.lifetime;
      this.alpha = switch (this.kind) {
         // circles fade in over four ticks and out over the last third
         case RUNE, GRAND_RUNE -> Math.min(1.0F, this.age / 4.0F) * Math.min(1.0F, (1.0F - t) * 3.0F) * 0.9F;
         case RING, SLASH -> (1.0F - t) * 0.95F;
         default -> Math.min(1.0F, (1.0F - t) * 2.0F);
      };
   }

   @Override
   public float getQuadSize(float partialTicks) {
      float t = Mth.clamp((this.age + partialTicks) / this.lifetime, 0.0F, 1.0F);
      return switch (this.kind) {
         case RING -> this.size * (0.15F + 0.85F * (1.0F - (1.0F - t) * (1.0F - t)));
         case SLASH -> this.size * (0.7F + 0.3F * t);
         case RUNE, GRAND_RUNE -> this.size * (0.6F + 0.4F * Math.min(1.0F, (this.age + partialTicks) / 6.0F));
         case SHARD -> this.size * (1.0F - t * 0.6F);
         default -> this.size;
      };
   }

   @Override
   public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
      if (this.kind != Kind.RUNE && this.kind != Kind.GRAND_RUNE) {
         super.render(buffer, camera, partialTicks);
         return;
      }
      // the rune circle lies flat on the ground, turning slowly; both faces, so it shows from below too
      float angle = Mth.lerp(partialTicks, this.oSpin, this.spin);
      this.renderRotatedQuad(buffer, camera, new Quaternionf().rotationX(-Mth.HALF_PI).rotateZ(angle), partialTicks);
      this.renderRotatedQuad(buffer, camera, new Quaternionf().rotationX(Mth.HALF_PI).rotateZ(-angle), partialTicks);
   }

   @Override
   protected int getLightColor(float partialTicks) {
      return 0xF000F0;
   }

   @Override
   public ParticleRenderType getRenderType() {
      return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
   }

   static void register(RegisterParticleProvidersEvent event) {
      provider(event, Fx.SHARD.get(), Kind.SHARD);
      provider(event, Fx.GLYPH.get(), Kind.GLYPH);
      provider(event, Fx.MOTE.get(), Kind.MOTE);
      provider(event, Fx.RING.get(), Kind.RING);
      provider(event, Fx.SLASH.get(), Kind.SLASH);
      provider(event, Fx.RUNE.get(), Kind.RUNE);
      provider(event, Fx.GRAND_RUNE.get(), Kind.GRAND_RUNE);
   }

   private static void provider(RegisterParticleProvidersEvent event, ParticleType<ColorParticleOption> type, Kind kind) {
      event.registerSpriteSet(type, sprites -> (colour, level, x, y, z, dx, dy, dz) -> new SystemParticle(level, x, y, z, dx, dy, dz, colour, sprites, kind));
   }
}
