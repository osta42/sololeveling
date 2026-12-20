package com.sololeveling.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/**
 * The System's own sounds (look and feel 4, owner's quiz 2026-12-20: "cold digital chimes"). Each cue layers a few
 * vanilla sounds, pitched up and quiet, some a few ticks apart so they ring out as a short phrase: amethyst and chime
 * tones, a soft beacon hum under the big moments. Heard only by the hunter they are for.
 */
public final class SystemSounds {
   /** One layer: a sound, its pitch and volume, and how many ticks after the cue starts it plays. */
   record Layer(SoundEvent sound, float pitch, float volume, int delay) {
   }

   public enum Cue {
      /** An ordinary System box. */
      PING(l(SoundEvents.AMETHYST_BLOCK_CHIME, 1.7F, 0.5F, 0), l(chime(), 2.0F, 0.2F, 2)),
      /** Something earned: a quest done, a skill learned or grown, mastery. */
      REWARD(l(SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F, 0.5F, 0), l(chime(), 1.5F, 0.35F, 0), l(chime(), 2.0F, 0.35F, 3)),
      /** A level gained: a rising four-note phrase over a soft resonance. */
      LEVEL_UP(l(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.6F, 0.4F, 0), l(SoundEvents.BEACON_POWER_SELECT, 1.8F, 0.22F, 0), l(chime(), 1.0F, 0.35F, 0),
         l(chime(), 1.26F, 0.35F, 2), l(chime(), 1.5F, 0.35F, 4), l(chime(), 2.0F, 0.4F, 6)),
      /** A job taken. */
      JOB(l(SoundEvents.BEACON_ACTIVATE, 1.5F, 0.45F, 0), l(chime(), 1.0F, 0.4F, 0), l(chime(), 1.26F, 0.4F, 3), l(chime(), 1.68F, 0.4F, 6),
         l(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.3F, 0.45F, 6)),
      /** A rank won: a bell under a slower five-note climb, ending in a resonance. */
      RANK_UP(l(SoundEvents.BEACON_ACTIVATE, 1.3F, 0.55F, 0), l(SoundEvents.BELL_RESONATE, 1.8F, 0.3F, 0), l(chime(), 0.75F, 0.4F, 0),
         l(chime(), 1.0F, 0.4F, 3), l(chime(), 1.26F, 0.4F, 6), l(chime(), 1.5F, 0.4F, 9), l(chime(), 2.0F, 0.45F, 12),
         l(SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, 0.5F, 12)),
      /** A danger or a summons: a gate, a raid, a boss. */
      ALERT(l(SoundEvents.BEACON_ACTIVATE, 0.9F, 0.45F, 0), l(SoundEvents.BELL_RESONATE, 1.2F, 0.25F, 0), l(chime(), 1.0F, 0.3F, 2)),
      /** Something refused or failed: a falling pair over a low hum. */
      WARN(l(SoundEvents.BEACON_DEACTIVATE, 0.9F, 0.35F, 0), l(chime(), 1.0F, 0.3F, 0), l(chime(), 0.75F, 0.3F, 3)),
      /** A System window opening, and closing. */
      OPEN(l(SoundEvents.AMETHYST_BLOCK_HIT, 1.8F, 0.35F, 0), l(chime(), 2.0F, 0.14F, 1), l(SoundEvents.BEACON_POWER_SELECT, 2.0F, 0.08F, 0)),
      CLOSE(l(SoundEvents.AMETHYST_BLOCK_HIT, 1.2F, 0.28F, 0), l(chime(), 1.33F, 0.1F, 1)),
      /** A letter typed into a System box. */
      TICK(l(hat(), 2.0F, 0.05F, 0));

      final Layer[] layers;

      Cue(Layer... layers) {
         this.layers = layers;
      }
   }

   private static final RandomSource RANDOM = RandomSource.create();

   private SystemSounds() {
   }

   private static Layer l(SoundEvent sound, float pitch, float volume, int delay) {
      return new Layer(sound, pitch, volume, delay);
   }

   private static SoundEvent chime() {
      return value(SoundEvents.NOTE_BLOCK_CHIME);
   }

   private static SoundEvent hat() {
      return value(SoundEvents.NOTE_BLOCK_HAT);
   }

   private static SoundEvent value(Holder<SoundEvent> holder) {
      return holder.value();
   }

   public static void play(Cue cue) {
      if (cue == null) {
         return;
      }
      var sounds = Minecraft.getInstance().getSoundManager();
      for (Layer layer : cue.layers) {
         SoundInstance instance = new SimpleSoundInstance(layer.sound.getLocation(), SoundSource.MASTER, layer.volume, layer.pitch, RANDOM, false, 0,
            SoundInstance.Attenuation.NONE, 0.0, 0.0, 0.0, true);
         if (layer.delay > 0) {
            sounds.playDelayed(instance, layer.delay);
         } else {
            sounds.play(instance);
         }
      }
   }

   /** The cue for an older System box that named a vanilla sound. */
   static Cue forSound(SoundEvent sound, float pitch) {
      if (sound == null) {
         return null;
      }
      if (sound == SoundEvents.BEACON_DEACTIVATE) {
         return Cue.WARN;
      }
      if (sound == SoundEvents.BEACON_ACTIVATE) {
         return pitch < 1.0F ? Cue.ALERT : Cue.REWARD;
      }
      if (sound == SoundEvents.PLAYER_LEVELUP || sound == SoundEvents.UI_TOAST_CHALLENGE_COMPLETE) {
         return Cue.REWARD;
      }
      return Cue.PING;
   }
}
