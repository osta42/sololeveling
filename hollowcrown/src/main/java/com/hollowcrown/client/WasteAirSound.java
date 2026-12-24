package com.hollowcrown.client;

import com.hollowcrown.HollowCrown;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * The Greywaste's wind: a low bed that never quite stops, a higher voice for storms, and single gusts and hisses of ash
 * between. Under the player's Weather volume. The recordings are the game's own, named in sounds.json.
 */
final class WasteAirSound {
   private static final RandomSource RANDOM = RandomSource.create();
   private static final Loop LOW = new Loop("waste.wind_low"), HIGH = new Loop("waste.wind_storm");
   private static Voice low, high;
   private static int gustIn = 100;

   private record Loop(String name) {
   }

   private WasteAirSound() {
   }

   private static SoundEvent sound(String name) {
      return SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, name));
   }

   /** One looping voice that glides to the volume and pitch it is given. */
   private static final class Voice extends AbstractTickableSoundInstance {
      private float loud, tone = 1;
      private int quiet;

      void pitch(float tone) {
         this.pitch = tone;
      }

      Voice(Loop loop) {
         super(sound(loop.name), SoundSource.WEATHER, SoundInstance.createUnseededRandom());
         this.looping = true;
         this.delay = 0;
         this.volume = 0.001F;
         this.relative = true;
         this.attenuation = Attenuation.NONE;
      }

      void to(float loud, float tone) {
         this.loud = loud;
         this.tone = tone;
      }

      @Override
      public boolean canStartSilent() {
         return true;
      }

      @Override
      public void tick() {
         this.volume += (this.loud - this.volume) * 0.06F;
         this.pitch += (this.tone - this.pitch) * 0.08F;
         this.quiet = this.loud < 0.004F ? this.quiet + 1 : 0;
         if (this.quiet > 100) {
            this.stop();
         }
      }
   }

   private static Voice run(Minecraft mc, Voice voice, Loop loop, float loud, float tone) {
      if (loud >= 0.004F && (voice == null || voice.isStopped() || !mc.getSoundManager().isActive(voice)) && mc.level.getGameTime() % 20 == 0) {
         voice = new Voice(loop);
         voice.pitch(tone);
         mc.getSoundManager().play(voice);
      }
      if (voice != null) {
         voice.to(loud, tone);
      }
      return voice;
   }

   /** Every tick. `wind`, `storm`: 0 to 1; `gust`: round 1. */
   static void tick(Minecraft mc, float wind, float storm, float gust) {
      float open = 0.22F + 0.78F * WasteAir.open(), swell = Mth.clamp(gust, 0.5F, 1.4F);
      low = run(mc, low, LOW, wind * (0.10F + 0.34F * wind) * open * (0.7F + 0.3F * swell), 0.52F + 0.12F * wind * swell);
      high = run(mc, high, HIGH, (0.12F * Math.max(0, wind - 0.4F) + 0.42F * storm) * swell * open * open, 0.66F + 0.2F * storm * swell);
      if (wind < 0.05F || --gustIn > 0) {
         return;
      }
      gustIn = Math.round(Mth.lerp(wind, 420, 110) * (0.6F + 0.8F * RANDOM.nextFloat()));
      one(mc, "waste.gust", (0.10F + 0.45F * wind) * open, 0.75F + 0.25F * RANDOM.nextFloat());
      if (storm > 0.25F) {
         one(mc, "waste.hiss", 0.5F * storm * open * open, 0.9F + 0.2F * RANDOM.nextFloat());
      }
   }

   private static void one(Minecraft mc, String name, float loud, float tone) {
      mc.getSoundManager().play(new SimpleSoundInstance(sound(name).getLocation(), SoundSource.WEATHER, loud, tone, SoundInstance.createUnseededRandom(), false, 0, SoundInstance.Attenuation.NONE, 0, 0, 0, true));
   }
}
