package com.hollowcrown;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The Greywaste's roaming boss: the Ancient Remnant, a walking fossil as tall as a house, on a fixed round over the
 * eastern dunes and flats with the wanderers' ring as its own ground (docs/overhaul/outer/ash-hostiles.md).
 *
 * There is one in a world. While no hunter is near it is only a place on its path that moves on with time. Near it a
 * hunter hears it and sees the ash it throws up long before its shape, and within {@link #SEEN} blocks it stands in the
 * world and walks. It leaves its path to fight, but never farther than {@link #LEASH}, nor near a camp or the fog.
 * Once it falls it is gone for {@link #GONE} ticks.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
final class WasteWanderer {
   static final String TAG = "hc_waste_wanderer";
   static final WasteHostiles.Who BOSS = new WasteHostiles.Who("cataclysm:ancient_remnant", EntityType.RAVAGER, "has_necklace=1");

   /** Its round, x and z, back to the first: the ring, the southern flats, the eastern flats, the great dunes and home. Far from every camp, road's end and the fog (WasteCheck). */
   static final int[][] ROUND = {{2230, 1200}, {2120, 1350}, {2280, 1420}, {2420, 1230}, {2430, 980}, {2440, 720}, {2360, 470}, {2220, 270}, {2030, 340}, {2050, 560}, {2170, 780}, {2190, 1000}};
   private static final double[] UPTO = new double[ROUND.length + 1];

   static {
      for (int i = 0; i < ROUND.length; i++) {
         int[] a = ROUND[i], b = ROUND[(i + 1) % ROUND.length];
         UPTO[i + 1] = UPTO[i] + Math.hypot(b[0] - a[0], b[1] - a[1]);
      }
   }

   static final double LENGTH = UPTO[ROUND.length];
   /** Blocks a second along the path while nobody sees it: about its own slow walk. */
   static final double PACE = 2.2;
   /** It stands in the world for hunters this near, and is felt this far. */
   static final double SEEN = 112, FELT = 340;
   /** How far a fight may lead it from its path. */
   static final double LEASH = 100;
   /** No nearer than this to a camp's edge, and never past this ring towards the fog. */
   static final double CAMP = 80, FOG = 2850;
   /** It rests in its ring for two minutes each round. Fallen, it stays away for twelve days (four hours of play). */
   static final long REST = 2400, GONE = 288000;

   static Mob body;
   private static long calm, moved, waiting;
   private static double last;

   private WasteWanderer() {
   }

   static void forget() {
      body = null;
      calm = moved = waiting = 0;
   }

   /** The place this many blocks along the round. */
   static double[] at(double along) {
      along = ((along % LENGTH) + LENGTH) % LENGTH;
      int i = 0;
      while (i < ROUND.length - 1 && along >= UPTO[i + 1]) {
         i++;
      }
      int[] a = ROUND[i], b = ROUND[(i + 1) % ROUND.length];
      double t = (along - UPTO[i]) / (UPTO[i + 1] - UPTO[i]);
      return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t};
   }

   /** The nearest point of the round to a place: how far along it lies, and how far off. */
   static double[] nearest(double x, double z) {
      double best = 1e9, along = 0;
      for (int i = 0; i < ROUND.length; i++) {
         int[] a = ROUND[i], b = ROUND[(i + 1) % ROUND.length];
         double dx = b[0] - a[0], dz = b[1] - a[1], len = UPTO[i + 1] - UPTO[i];
         double t = Math.clamp(((x - a[0]) * dx + (z - a[1]) * dz) / (len * len), 0, 1), d = Math.hypot(a[0] + dx * t - x, a[1] + dz * t - z);
         if (d < best) {
            best = d;
            along = UPTO[i] + t * len;
         }
      }
      return new double[] {along, best};
   }

   /** Ground it must not tread. */
   static boolean barred(double x, double z) {
      return Math.hypot(x, z) > FOG || WasteHostiles.byCamp(x, z, CAMP);
   }

   @SubscribeEvent
   static void onLevelTick(LevelTickEvent.Post event) {
      if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD && level.getGameTime() % 10 == 4 && WasteHostiles.ours(level)) {
         tick(level, level.getGameTime());
      }
   }

   private static void tick(ServerLevel level, long now) {
      if (level.getDifficulty() == Difficulty.PEACEFUL) {
         body = null;
         return;
      }
      WasteHostiles.State state = WasteHostiles.State.of(level);
      if (now < state.deadUntil) {
         return;
      }
      if (body != null && (body.isRemoved() || body.level() != level)) {
         body = null;
      }
      if (body == null) {
         if (now >= state.restUntil) {
            moves(state, state.along + PACE / 2, now);
         }
         called(level, state);
         double[] p = at(state.along);
         List<ServerPlayer> felt = felt(level, p[0], p[1]);
         if (felt.isEmpty()) {
            return;
         }
         appear(level, state, p, now);
         if (body == null) {
            presence(level, p[0], ground(level, p[0], p[1]), p[1], 2.5, felt, now);
         }
         return;
      }
      List<ServerPlayer> felt = felt(level, body.getX(), body.getZ());
      if (felt.stream().noneMatch(p -> p.distanceToSqr(body) < 176 * 176)) {
         // out of everyone's sight: back to being a place on the path, and whole again
         state.along = nearest(body.getX(), body.getZ())[0];
         state.setDirty();
         body.discard();
         body = null;
         return;
      }
      if (body.isAlive()) {
         walk(level, state, now);
         presence(level, body.getX(), body.getY(), body.getZ(), body.getBbWidth(), felt, now);
      }
   }

   /** Moves its place on; past the end of the round it is home and rests. */
   private static void moves(WasteHostiles.State state, double to, long now) {
      if (to >= LENGTH) {
         to = 0;
         state.restUntil = now + REST;
      }
      state.along = to;
      state.setDirty();
   }

   private static List<ServerPlayer> felt(ServerLevel level, double x, double z) {
      return level.getPlayers(p -> !p.isSpectator() && Math.hypot(p.getX() - x, p.getZ() - z) < FELT);
   }

   private static double ground(ServerLevel level, double x, double z) {
      int bx = (int) Math.floor(x), bz = (int) Math.floor(z);
      return level.hasChunk(bx >> 4, bz >> 4) ? level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz) : Terrain.height(bx, bz) + 1;
   }

   /** Its own ground: a hunter who stands ten seconds in the middle of the ring calls it home, wherever it was. */
   private static void called(ServerLevel level, WasteHostiles.State state) {
      List<ServerPlayer> there = level.getPlayers(p -> !p.isSpectator() && Math.hypot(p.getX() - ROUND[0][0], p.getZ() - ROUND[0][1]) < 14);
      if (there.isEmpty()) {
         waiting = 0;
      } else if (++waiting == 20) {
         state.along = LENGTH - 70;
         state.restUntil = 0;
         state.setDirty();
         for (ServerPlayer p : there) {
            p.displayClientMessage(Component.literal("The ground trembles. Something is coming home."), true);
         }
      }
   }

   /** Stands it in the world where its path has brought it, if a hunter could see it there. */
   private static void appear(ServerLevel level, WasteHostiles.State state, double[] p, long now) {
      BlockPos at = BlockPos.containing(p[0], 64, p[1]);
      if (!level.isPositionEntityTicking(at) || level.getPlayers(q -> !q.isSpectator() && Math.hypot(q.getX() - p[0], q.getZ() - p[1]) < SEEN).isEmpty()) {
         return;
      }
      Entity mob = WasteHostiles.create(level, BOSS);
      if (mob instanceof Mob m && place(level, m, p[0], p[1]) && WasteHostiles.enter(level, m, BOSS, TAG, true)) {
         body = m;
         moved = now;
         last = state.along;
         WasteHostiles.burst(level, m);
      }
   }

   /** On clear ground at or near a place on its path. */
   private static boolean place(ServerLevel level, Mob mob, double x, double z) {
      for (int i = 0; i < 80; i++) {
         double a = i * 2.4, d = 1.1 * Math.sqrt(i), px = Math.floor(x + d * Math.cos(a)) + 0.5, pz = Math.floor(z + d * Math.sin(a)) + 0.5;
         if (WasteHostiles.fits(level, mob, px, pz, ground(level, px, pz), List.of())) {
            return true;
         }
      }
      return false;
   }

   private static void walk(ServerLevel level, WasteHostiles.State state, long now) {
      double[] near = nearest(body.getX(), body.getZ());
      boolean out = near[1] > LEASH || barred(body.getX(), body.getZ());
      if (out) {
         calm = now + 300;
      }
      if (near[1] > LEASH + 40 || out && barred(body.getX(), body.getZ())) {
         // thrown or lured too far: the ash takes it and gives it back on its path, as hurt as it was
         WasteHostiles.burst(level, body);
         double x = body.getX(), y = body.getY(), z = body.getZ();
         double[] p = at(near[0]);
         if (!level.isPositionEntityTicking(BlockPos.containing(p[0], 64, p[1])) || !place(level, body, p[0], p[1])) {
            body.moveTo(x, y, z);
            state.along = near[0];
            state.setDirty();
            body.discard();
            body = null;
            return;
         }
         body.setDeltaMovement(0, 0, 0);
         body.fallDistance = 0;
         body.getNavigation().stop();
         WasteHostiles.burst(level, body);
         near = nearest(body.getX(), body.getZ());
      }
      if (now < calm) {
         body.setTarget(null);
      } else if (body.getTarget() != null && body.getTarget().isAlive()) {
         moved = now;
         last = near[0];
         return;
      }
      if (now < state.restUntil && near[1] < 30) {
         moved = now;
         return;
      }
      if (near[1] < 12) {
         // on the path: a step on. Compared the short way round the loop, so the end of the round is not a step back
         double step = ((near[0] - last) % LENGTH + LENGTH * 1.5) % LENGTH - LENGTH / 2;
         if (step > 1.5) {
            moved = now;
            if (near[0] < last) {
               state.restUntil = now + REST;
            }
            last = near[0];
            state.along = near[0];
            state.setDirty();
         }
      }
      if (now - moved > 600) {
         // something in the way that it cannot get round: a little farther on
         double[] p = at(near[0] + 14);
         WasteHostiles.burst(level, body);
         if (place(level, body, p[0], p[1])) {
            WasteHostiles.burst(level, body);
         }
         moved = now;
         last = near[0];
      }
      double[] to = at(near[0] + (near[1] < 12 ? 12 : 2));
      body.getNavigation().moveTo(to[0], ground(level, to[0], to[1]), to[1], 0.75);
   }

   private static Holder<SoundEvent> voice(String id, SoundEvent standIn) {
      return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(BuiltInRegistries.SOUND_EVENT.getOptional(ResourceLocation.parse(id)).orElse(standIn));
   }

   /** What is felt of it: a plume of ash that stands over the land, dust at its feet, its tread, and now and then its voice. */
   private static void presence(ServerLevel level, double x, double y, double z, double wide, List<ServerPlayer> felt, long now) {
      boolean voice = now / 10 % 32 == 0, tread = now / 10 % 2 == 0;
      ParticleOptions dust = new BlockParticleOption(ParticleTypes.BLOCK, AshLayers.ASH.get().defaultBlockState());
      for (ServerPlayer p : felt) {
         double d = Math.hypot(p.getX() - x, p.getZ() - z);
         // no count: the numbers are then its speed, straight up
         level.sendParticles(p, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, x + level.random.nextGaussian() * wide * 0.4, y + 1, z + level.random.nextGaussian() * wide * 0.4, 0, 0, 0.09, 0, 1);
         if (d < 100 && tread) {
            level.sendParticles(p, dust, true, x, y + 0.2, z, 12, wide * 0.5, 0.1, wide * 0.5, 0.05);
         }
         if (d < 40) {
            continue; // its own sounds are enough
         }
         // from its side but close by, for a sound does not carry this far on its own
         double sx = p.getX() + (x - p.getX()) * 14 / d, sz = p.getZ() + (z - p.getZ()) * 14 / d;
         if (tread && d < 130) {
            hear(p, voice("cataclysm:remnant_charge_step", SoundEvents.RAVAGER_STEP), sx, sz, (float) (0.7 * (1 - d / 140)), 0.55F);
         }
         if (voice) {
            hear(p, voice("cataclysm:remnant_idle", SoundEvents.RAVAGER_ROAR), sx, sz, (float) (0.9 * (1 - d / (FELT + 60))), 0.6F);
         }
      }
   }

   private static void hear(ServerPlayer p, Holder<SoundEvent> sound, double x, double z, float volume, float pitch) {
      p.connection.send(new ClientboundSoundPacket(sound, SoundSource.HOSTILE, x, p.getY(), z, volume, pitch, p.getRandom().nextLong()));
   }

   static void fallen(ServerLevel level, Entity dead) {
      WasteHostiles.State state = WasteHostiles.State.of(level);
      state.deadUntil = level.getGameTime() + GONE;
      state.along = LENGTH / 2;
      state.restUntil = 0;
      state.setDirty();
      body = null;
      for (Player p : level.getPlayers(q -> q.distanceToSqr(dead) < 128 * 128)) {
         p.displayClientMessage(Component.literal("The wanderer has fallen. The eastern ash lies still."), false);
      }
   }
}
