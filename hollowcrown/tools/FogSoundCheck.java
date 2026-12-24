package com.hollowcrown.client;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

/** Writes the fog's three sounds to wave files, so they can be heard and measured without the game: java ... FogSoundCheck <folder> */
final class FogSoundCheck {
   public static void main(String[] args) throws Exception {
      new File(args[0]).mkdirs();
      String[] names = {"fog_outside", "fog_inside", "fog_enter"};
      for (int kind = 0; kind < 3; kind++) {
         FogSoundSynth synth = new FogSoundSynth(kind, 5);
         int seconds = kind == 2 ? 4 : 30;
         float[] all = new float[FogSoundSynth.RATE * seconds * 2];
         long t0 = System.nanoTime();
         synth.render(all);
         double ms = (System.nanoTime() - t0) * 1.0E-6 / seconds;
         ByteBuffer b = ByteBuffer.allocate(all.length * 2).order(ByteOrder.LITTLE_ENDIAN);
         for (float f : all) {
            b.putShort((short) (f * 32767));
         }
         AudioFormat format = new AudioFormat(FogSoundSynth.RATE, 16, 2, true, false);
         AudioSystem.write(new AudioInputStream(new ByteArrayInputStream(b.array()), format, all.length / 2), AudioFileFormat.Type.WAVE, new File(args[0], names[kind] + ".wav"));
         System.out.printf("%s: %.1f ms of work for each second of sound%n", names[kind], ms);
      }
   }
}
