package com.sololeveling;

import net.minecraft.core.Holder;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** The whales' song: one begins, another answers from where that whale is. Made of the game's own sounds, very low; never as loud as a blow. */
final class GateA7Song {
   /** One number for how loud it all is. */
   private static final float LOUD = .6F;
   private static final float[] VOICE = {.72F, .64F, .92F, .5F};

   private GateA7Song() {
   }

   static void tick(GateStage stage, GateA7Whales whales) {
      // slots of six to eleven seconds; in each, one voice, and a little later the one that answers it
      long now = stage.level.getGameTime();
      int slot = (int)(now / 170 % 4000), at = (int)(now % 170), one = (int)(HallMath.hash(slot, 3, 71) * 4), other = (one + 1 + (int)(HallMath.hash(slot, 4, 71) * 3)) % 4;
      int first = 4 + (int)(HallMath.hash(slot, 5, 71) * 40), second = first + 44 + (int)(HallMath.hash(slot, 6, 71) * 50);
      if (at == first) {
         call(stage, one, whales.where(stage, one), .7F);
      } else if (at == second && HallMath.hash(slot, 7, 71) < .7) {
         call(stage, other, whales.where(stage, other), .55F);
      }
   }

   /** One call, from the side that whale is on, softer the farther she is but never lost. */
   static void call(GateStage stage, int whale, Vec3 at, float loud) {
      float pitch = VOICE[whale] * (.94F + stage.level.random.nextFloat() * .12F);
      for (ServerPlayer hunter : stage.watchers()) {
         Vec3 way = at.subtract(hunter.getEyePosition());
         double far = Math.max(1, way.length());
         float v = LOUD * loud * (float)Math.clamp(26 / (far + 12), .28, 1);
         Vec3 from = hunter.getEyePosition().add(way.scale(Math.min(far, 7) / far));
         send(hunter, SoundEvents.CONDUIT_AMBIENT, from, v * .9F, pitch);
         send(hunter, whale == GateA7Paths.MOTHER ? SoundEvents.ELDER_GUARDIAN_AMBIENT : SoundEvents.DOLPHIN_AMBIENT_WATER, from, v * (whale == GateA7Paths.MOTHER ? .55F : .4F), Math.max(.5F, pitch * .8F));
         if (whale == GateA7Paths.MOTHER) {
            send(hunter, SoundEvents.BEACON_AMBIENT, from, v, .5F);
         }
      }
   }

   /** The song with an ending: calls that go upward, one voice after another. */
   static void end(GateStage stage, GateA7Whales whales, int step) {
      int whale = step % 4;
      float pitch = .5F + step * .034F;
      Vec3 at = whales.place(stage, whale);
      for (ServerPlayer hunter : stage.watchers()) {
         Vec3 way = at.subtract(hunter.getEyePosition());
         Vec3 from = hunter.getEyePosition().add(way.normalize().scale(6));
         float v = LOUD * (step < 18 ? 1 : 1 - (step - 18) * .12F);
         send(hunter, SoundEvents.CONDUIT_AMBIENT, from, v, pitch);
         send(hunter, SoundEvents.AMETHYST_BLOCK_RESONATE, from, v * 1.3F, pitch);
         if (whale == GateA7Paths.MOTHER) {
            send(hunter, SoundEvents.ELDER_GUARDIAN_AMBIENT, from, v * .6F, .5F + step * .012F);
         }
      }
   }

   private static void send(ServerPlayer hunter, SoundEvent sound, Vec3 at, float loud, float pitch) {
      hunter.connection.send(new ClientboundSoundPacket(Holder.direct(sound), SoundSource.AMBIENT, at.x, at.y, at.z, loud, pitch, hunter.getRandom().nextLong()));
   }
}
