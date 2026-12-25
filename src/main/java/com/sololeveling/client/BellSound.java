package com.sololeveling.client;

import com.sololeveling.Net;
import com.sololeveling.SoloLeveling;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.concurrent.CompletableFuture;
import javax.sound.sampled.AudioFormat;
import net.minecraft.Util;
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
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.world.phys.Vec3;

/**
 * The king's bell: one stroke of a great cast bell, worked out here from the tones such a bell has (no recording). Far
 * away only its low tones are left and the stroke is soft. It is heard from the centre of the world, or from below on
 * the descent's floors, on the Ambient/Environment slider.
 */
public final class BellSound extends AbstractTickableSoundInstance {
   static final int RATE = 44100;
   static final float SECONDS = 11.0F;
   /** The bell's prime, in hertz. */
   private static final double PRIME = 98.0;
   /** Each tone: its place above the prime, its strength, and the seconds until it has died away. */
   private static final double[][] TONES = {{0.5, 0.75, 14}, {1.0, 0.70, 9.5}, {1.19, 0.62, 7.5}, {1.5, 0.28, 5}, {2.0, 1.0, 6}, {2.51, 0.24, 3.2}, {2.66, 0.22, 3},
      {3.0, 0.42, 2.8}, {4.17, 0.28, 1.8}, {5.43, 0.20, 1.1}, {6.79, 0.13, 0.7}, {8.21, 0.08, 0.45}};

   private final float loud;
   private final boolean below;

   private BellSound(float loud, boolean below) {
      super(SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "kings_bell")), SoundSource.AMBIENT, RandomSource.create());
      this.loud = loud;
      this.below = below;
      this.volume = Math.clamp(loud, 0.0F, 1.0F);
      this.attenuation = SoundInstance.Attenuation.NONE;
      this.place();
   }

   public static void toll(Net.Toll toll) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         mc.getSoundManager().play(new BellSound(toll.loud(), toll.below()));
      }
   }

   /** Close by the hunter's head, on the side it comes from. */
   private void place() {
      Vec3 at = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
      Vec3 way = this.below ? new Vec3(0, -1, 0) : new Vec3(-at.x, 0, -at.z);
      way = way.lengthSqr() < 1.0E-4 ? new Vec3(0, -1, 0) : way.normalize();
      this.x = at.x + way.x * 1.5;
      this.y = at.y + way.y * 1.5;
      this.z = at.z + way.z * 1.5;
   }

   @Override
   public void tick() {
      this.place();
   }

   /** No entry in sounds.json and no file: the sound is described here and made in {@link #getStream}. */
   @Override
   public WeighedSoundEvents resolve(SoundManager manager) {
      this.sound = new Sound(this.location, ConstantFloat.of(1.0F), ConstantFloat.of(1.0F), 1, Sound.Type.FILE, true, false, 16);
      return new WeighedSoundEvents(this.location, "subtitles.solo_leveling.kings_bell");
   }

   @Override
   public CompletableFuture<AudioStream> getStream(SoundBufferLibrary buffers, Sound sound, boolean looping) {
      return CompletableFuture.supplyAsync(() -> new Stream(render(this.loud)), Util.backgroundExecutor());
   }

   /** The whole stroke. {@code loud} is 1 beside the bell and near 0 far away. */
   static short[] render(float loud) {
      double far = 1.0 - Math.clamp(loud, 0.0F, 1.0F);
      int length = (int)(RATE * SECONDS);
      double[] sum = new double[length];
      for (int i = 0; i < TONES.length; i++) {
         double ratio = TONES[i][0], strength = TONES[i][1] * Math.exp(-0.55 * far * ratio);
         // a cast bell is never quite round: each tone is two, a hair apart, and beats
         double one = 2 * Math.PI * PRIME * ratio / RATE, two = one + 2 * Math.PI * (0.22 + 0.09 * i) / RATE, fall = Math.log(1000) / (TONES[i][2] * RATE);
         for (int k = 0; k < length; k++) {
            sum[k] += strength * Math.exp(-fall * k) * (0.6 * Math.sin(one * k) + 0.4 * Math.sin(two * k + i));
         }
      }
      // the clapper: a short dull knock, only heard near by; far off the stroke swells in instead
      java.util.Random random = new java.util.Random(20);
      double knock = 0, soft = RATE * (0.003 + 0.09 * far);
      double most = 0;
      for (int k = 0; k < length; k++) {
         if (k < RATE / 8) {
            knock += 0.12 * (random.nextDouble() * 2 - 1 - knock);
            sum[k] += 2.2 * loud * knock * Math.exp(-k / (RATE * 0.018));
         }
         double left = (double)(length - k) / RATE;
         sum[k] *= Math.min(1.0, k / soft) * Math.min(1.0, left);
         most = Math.max(most, Math.abs(sum[k]));
      }
      short[] out = new short[length];
      for (int k = 0; k < length; k++) {
         out[k] = (short)(sum[k] / most * 0.89 * Short.MAX_VALUE);
      }
      return out;
   }

   private static final class Stream implements AudioStream {
      private static final AudioFormat FORMAT = new AudioFormat(RATE, 16, 1, true, false);
      private final short[] samples;
      private int at;

      private Stream(short[] samples) {
         this.samples = samples;
      }

      @Override
      public AudioFormat getFormat() {
         return FORMAT;
      }

      @Override
      public ByteBuffer read(int size) {
         int count = Math.min(size / 2, this.samples.length - this.at);
         if (count <= 0) {
            return null;
         }
         ByteBuffer out = ByteBuffer.allocateDirect(count * 2).order(ByteOrder.nativeOrder());
         for (int i = 0; i < count; i++) {
            out.putShort(this.samples[this.at++]);
         }
         return out.flip();
      }

      @Override
      public void close() {
      }
   }
}
