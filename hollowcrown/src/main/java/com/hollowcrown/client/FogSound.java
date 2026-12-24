package com.hollowcrown.client;

import com.hollowcrown.FogWall;
import com.hollowcrown.HollowCrown;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.CompletableFuture;
import javax.sound.sampled.AudioFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * What the fog wall sounds like: a low wind and a far rumble from about 60 blocks, the storm itself within, one gust on
 * stepping in, silence once it has lifted. For looks only: nothing here is heard by monsters or sent to anyone.
 * <p>
 * The sounds are made by {@link FogSoundSynth} and handed to the game as streams on the Ambient/Environment slider. They
 * have no place in the world (relative, no fading by distance), which Sound Physics leaves alone; loudness follows the
 * hunter's distance here. At most two of the game's eight stream channels are used, three for four seconds on entering.
 */
final class FogSound {
   /** Blocks from the fog's face at which the wind is first heard. */
   static final double HEARD = 60.0;
   static final float LOUD_OUTSIDE = 0.55F, LOUD_INSIDE = 0.80F, LOUD_ENTER = 0.75F;
   private static final Voice[] BEDS = new Voice[2];
   private static int wait;

   private FogSound() {
   }

   static void init() {
      NeoForge.EVENT_BUS.addListener(FogSound::onTick);
   }

   /** How loud each bed should be now, for a hunter at distance r from the centre. */
   static float wanted(int kind, double r, float within, float strength) {
      if (kind == FogSoundSynth.INSIDE) {
         return LOUD_INSIDE * within;
      }
      double away = Math.max(0, Math.max(r - FogWall.OUTER, FogWall.INNER - r)), near = Mth.clamp(1 - away / HEARD, 0, 1);
      return (float) (LOUD_OUTSIDE * near * near * (3 - 2 * near) * strength);
   }

   private static void onTick(ClientTickEvent.Post event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level == null || mc.player == null) {
         BEDS[0] = BEDS[1] = null;
         return;
      }
      if (wait > 0) {
         wait--;
      }
      Vec3 at = mc.gameRenderer.getMainCamera().getPosition();
      double r = Math.sqrt(at.x * at.x + at.z * at.z);
      float strength = FogInside.strength(), within = FogInside.within();
      boolean started = false;
      for (int kind = 0; kind < 2; kind++) {
         float want = wanted(kind, r, within, strength);
         Voice voice = BEDS[kind];
         if (voice != null && (voice.isStopped() || !mc.getSoundManager().isActive(voice))) {
            // the game dropped it (sound off, device changed, a long freeze): try again later
            voice = BEDS[kind] = null;
         }
         // the inner storm is started at the first wind, silent, so that it is there the moment the hunter steps in
         float near = kind == FogSoundSynth.INSIDE ? wanted(FogSoundSynth.OUTSIDE, r, within, strength) : want;
         if (voice == null && near > 0.01F && wait == 0) {
            BEDS[kind] = voice = new Voice(kind);
            mc.getSoundManager().play(voice);
            started = true;
         }
         if (voice != null) {
            voice.want = want;
            voice.needed = near > 0.004F;
         }
      }
      if (started) {
         wait = 60;
      }
   }

   /** For the test run's log: each bed's loudness, or - when it is not playing. */
   static String state() {
      StringBuilder out = new StringBuilder();
      for (Voice voice : BEDS) {
         out.append(voice == null ? "- " : String.format("%.3f ", voice.getVolume()));
      }
      return out.toString().trim();
   }

   static void enter() {
      Voice gust = new Voice(FogSoundSynth.ENTER);
      Minecraft.getInstance().getSoundManager().play(gust);
   }

   /** One of the three sounds, playing. */
   static final class Voice extends AbstractTickableSoundInstance {
      private final int kind;
      float want;
      boolean needed = true;
      private int idle;

      Voice(int kind) {
         super(SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, kind == 0 ? "fog_outside" : kind == 1 ? "fog_inside" : "fog_enter")), SoundSource.AMBIENT, RandomSource.create());
         this.kind = kind;
         this.relative = true;
         this.attenuation = SoundInstance.Attenuation.NONE;
         this.volume = kind == FogSoundSynth.ENTER ? LOUD_ENTER : 0.0F;
      }

      @Override
      public void tick() {
         if (this.kind == FogSoundSynth.ENTER) {
            return;
         }
         this.volume += (this.want - this.volume) * (this.want > this.volume ? 0.16F : 0.08F);
         this.idle = this.needed ? 0 : this.idle + 1;
         if (this.idle > 100) {
            this.stop();
         }
      }

      @Override
      public boolean canStartSilent() {
         return true;
      }

      /** No entry in sounds.json and no file: the sound is described here and made in {@link #getStream}. */
      @Override
      public WeighedSoundEvents resolve(SoundManager manager) {
         this.sound = new Sound(this.location, ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Sound.Type.FILE, true, false, 16);
         return new WeighedSoundEvents(this.location, null);
      }

      @Override
      public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers, Sound sound, boolean looping) {
         return CompletableFuture.completedFuture(new Stream(new FogSoundSynth(this.kind, System.nanoTime())));
      }
   }

   record Stream(FogSoundSynth synth) implements AudioStream {
      private static final AudioFormat FORMAT = new AudioFormat(FogSoundSynth.RATE, 16, 2, true, false);

      @Override
      public AudioFormat getFormat() {
         return FORMAT;
      }

      @Override
      public ByteBuffer read(int size) {
         if (this.synth.over()) {
            return null;
         }
         float[] part = new float[size / 4 * 2];
         this.synth.render(part);
         ByteBuffer out = ByteBuffer.allocateDirect(part.length * 2).order(ByteOrder.nativeOrder());
         for (float f : part) {
            out.putShort((short) (f * 32767.0F));
         }
         return out.flip();
      }

      @Override
      public void close() {
      }
   }
}
