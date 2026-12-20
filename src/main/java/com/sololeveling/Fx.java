package com.sololeveling;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * The System's own particles (owner's quiz, 2026-12-20): hand-drawn light shards, glyphs, motes, impact rings, slashes and
 * the rune circle under every cast, each tinted with the skill's colour. Drawn client-side by
 * {@code client.SystemParticle}; textures from {@code tools/GenParticles.java}. Minecraft's Particles setting thins them
 * as it does vanilla's, except the rune circles, which show even on Minimal.
 */
public final class Fx {
   public static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, SoloLeveling.MODID);
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> SHARD = type("shard", false);
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> GLYPH = type("glyph", false);
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> MOTE = type("mote", false);
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> RING = type("ring", false);
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> SLASH = type("slash", false);
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> RUNE = type("rune_circle", true);
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> GRAND_RUNE = type("grand_rune_circle", true);

   private Fx() {
   }

   private static DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> type(String name, boolean always) {
      return PARTICLES.register(name, () -> new ParticleType<ColorParticleOption>(always) {
         @Override
         public MapCodec<ColorParticleOption> codec() {
            return ColorParticleOption.codec(this);
         }

         @Override
         public StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec() {
            return ColorParticleOption.streamCodec(this);
         }
      });
   }

   public static ColorParticleOption of(DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> type, int rgb) {
      return ColorParticleOption.create(type.get(), 0xFF000000 | rgb);
   }

   /** Ultimates and boss skills: a wider, slower rune circle. */
   static boolean grand(Skills.Skill skill) {
      return switch (skill) {
         case ZENITH, SEVERANCE, GRAVEWELL, BREAKING_ROAR, ECHO_EDGE, UNDYING_EMBER, CINDERFALL -> true;
         default -> false;
      };
   }

   /** The cast mark: a rune circle on the ground where the skill was cast, and glyphs rising off it. */
   public static void mark(ServerPlayer player, Skills.Skill skill, Vec3 at) {
      ServerLevel world = (ServerLevel)player.level();
      boolean grand = grand(skill);
      world.sendParticles(of(grand ? GRAND_RUNE : RUNE, skill.color), at.x, at.y + 0.06, at.z, 1, 0.0, 0.0, 0.0, 0.0);
      glyphs(world, at.x, at.y + 0.2, at.z, grand ? 14 : 6, grand ? 1.4 : 0.7, 0.02, skill.color);
   }

   /** Light shards flung out from a point. */
   public static void shards(ServerLevel world, double x, double y, double z, int count, double spread, double speed, int rgb) {
      world.sendParticles(of(SHARD, rgb), x, y, z, count, spread, spread * 0.8, spread, speed);
   }

   /** Small System glyphs that drift upwards and fade. */
   public static void glyphs(ServerLevel world, double x, double y, double z, int count, double spread, double speed, int rgb) {
      world.sendParticles(of(GLYPH, rgb), x, y, z, count, spread, spread * 0.5, spread, speed);
   }

   /** Soft glowing motes. */
   public static void motes(ServerLevel world, double x, double y, double z, int count, double spread, double speed, int rgb) {
      world.sendParticles(of(MOTE, rgb), x, y, z, count, spread, spread, spread, speed);
   }

   /** One ring of light that swells and fades where something lands. */
   public static void ring(ServerLevel world, double x, double y, double z, int rgb) {
      world.sendParticles(of(RING, rgb), x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
   }

   /** Crescent slashes where a blade passes. */
   public static void slash(ServerLevel world, double x, double y, double z, int count, double spread, int rgb) {
      world.sendParticles(of(SLASH, rgb), x, y, z, count, spread, spread * 0.6, spread, 0.0);
   }
}
