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
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> PILLAR = type("pillar", false);
   public static final DeferredHolder<ParticleType<?>, ParticleType<ColorParticleOption>> GRAND_PILLAR = type("grand_pillar", false);
   /** Ascensions running: a level, a job or a rank, rising round a hunter for a second or so. */
   private static final java.util.List<Ascension> ASCENSIONS = new java.util.ArrayList<>();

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
         case ZENITH, SEVERANCE, GRAVEWELL, BREAKING_ROAR, ECHO_EDGE, UNDYING_EMBER, CINDERFALL, OVERCHANNEL, EMBER_FIELD, LAST_WORD, AUREOLE, NONE_SHALL_FALL,
            SANCTUM, OATHWALL, RED_HARVEST, UNBOWED, RAZOR_WALTZ, LAST_DANCE -> true;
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

   // ---------------------------------------------------------------- ascension (look and feel 3)

   /** How big an ascension is: a level, a job taken, a rank won. */
   public enum Rise {
      LEVEL(false, 0.9, 20, 5),
      JOB(true, 1.2, 26, 7),
      RANK(true, 1.5, 32, 9);

      final boolean grand;
      final double radius;
      final int ticks;
      final int shards;

      Rise(boolean grand, double radius, int ticks, int shards) {
         this.grand = grand;
         this.radius = radius;
         this.ticks = ticks;
         this.shards = shards;
      }
   }

   private static final class Ascension {
      final ServerPlayer player;
      final int rgb;
      final Rise rise;
      int age;

      Ascension(ServerPlayer player, int rgb, Rise rise) {
         this.player = player;
         this.rgb = rgb;
         this.rise = rise;
      }
   }

   /**
    * A hunter rises: a rune circle opens under them, a pillar of light stands up, shards and glyphs climb round them
    * for a second or so and a ring pulses out. Seen by everyone nearby.
    */
   public static void ascend(ServerPlayer player, int rgb, Rise rise) {
      ServerLevel world = (ServerLevel)player.level();
      world.sendParticles(of(rise.grand ? GRAND_RUNE : RUNE, rgb), player.getX(), player.getY() + 0.06, player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
      world.sendParticles(of(rise.grand ? GRAND_PILLAR : PILLAR, rgb), player.getX(), player.getY(), player.getZ(), 1, 0.0, 0.0, 0.0, 0.0);
      ring(world, player.getX(), player.getY() + 1.0, player.getZ(), rgb);
      ASCENSIONS.removeIf(a -> a.player == player);
      ASCENSIONS.add(new Ascension(player, rgb, rise));
   }

   @net.neoforged.bus.api.SubscribeEvent
   public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
      if (ASCENSIONS.isEmpty()) {
         return;
      }
      for (java.util.Iterator<Ascension> it = ASCENSIONS.iterator(); it.hasNext();) {
         Ascension a = it.next();
         if (a.age >= a.rise.ticks || !a.player.isAlive() || a.player.isRemoved()) {
            it.remove();
            continue;
         }
         ServerLevel world = (ServerLevel)a.player.level();
         double x = a.player.getX(), y = a.player.getY(), z = a.player.getZ();
         if (a.age % 2 == 0) {
            // shards climbing round the hunter in a turning spiral; count 0 sends each with its own velocity
            for (int i = 0; i < a.rise.shards; i++) {
               double angle = a.age * 0.35 + i * Math.PI * 2 / a.rise.shards;
               double px = x + Math.cos(angle) * a.rise.radius, pz = z + Math.sin(angle) * a.rise.radius;
               world.sendParticles(of(SHARD, a.rgb), px, y + 0.1, pz, 0, 0.0, 1.0, 0.0, 0.32);
            }
            glyphs(world, x, y + 0.4, z, a.rise.grand ? 3 : 2, a.rise.radius * 0.6, 0.02, a.rgb);
         }
         // the shockwave: a second ring halfway through, and for a rank a third at the end
         if (a.age == a.rise.ticks / 2 || a.rise == Rise.RANK && a.age == a.rise.ticks - 2) {
            ring(world, x, y + 0.3, z, a.rgb);
            motes(world, x, y + 1.0, z, a.rise.grand ? 30 : 16, a.rise.radius * 0.5, 0.06, a.rgb);
         }
         a.age++;
      }
   }

   /** Crescent slashes where a blade passes. */
   public static void slash(ServerLevel world, double x, double y, double z, int count, double spread, int rgb) {
      world.sendParticles(of(SLASH, rgb), x, y, z, count, spread, spread * 0.6, spread, 0.0);
   }
}
