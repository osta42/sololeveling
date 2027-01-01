package com.huntercampaign.scenes;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;

/** The tune at the long table, our own: a slow round in three-time, a flute over a plucked string, one note to a beat of six ticks. */
public final class Tune {
   private static final int BEAT = 6;
   /** Notes as steps of the note block (12 is F sharp in the middle); -1 is a rest. */
   private static final int[] FLUTE = {8, -1, 11, 13, -1, 11, 8, -1, 6, 8, -1, -1, 6, -1, 8, 11, -1, 8, 6, -1, 4, 1, -1, -1, 8, -1, 11, 13, -1, 15, 16, -1, 15, 13, -1, 11, 13, -1, 11, 8, -1, 6, 8, -1, -1, -1, -1, -1};
   private static final int[] STRING = {1, 8, 13, 1, 8, 11, 6, 13, 18, 1, 8, 13, 4, 11, 16, 1, 8, 13, 6, 13, 18, 1, 8, 13, 1, 8, 13, 9, 13, 16, 4, 11, 16, 6, 13, 18, 9, 13, 16, 6, 10, 13, 1, 8, 13, 1, 8, 1};

   private Tune() {
   }

   /** Once a tick while it should be heard. */
   public static void play(Play p) {
      int tick = (int)p.notes.merge("tune", 1, (a, b) -> (int)a + 1);
      if (tick % BEAT != 0) {
         return;
      }
      int i = tick / BEAT % FLUTE.length;
      Vec3 at = p.spot("town.table.1").at();
      note(p, at, SoundEvents.NOTE_BLOCK_GUITAR, STRING[i], 0.55F);
      if (tick / BEAT >= STRING.length / 2) { // the string begins alone
         note(p, at, SoundEvents.NOTE_BLOCK_FLUTE, FLUTE[i], 0.45F);
      }
   }

   private static void note(Play p, Vec3 at, Holder<SoundEvent> what, int note, float loud) {
      if (note >= 0) {
         p.level().playSound(null, at.x, at.y + 1.0, at.z, what.value(), SoundSource.RECORDS, loud * 2.0F, (float)Math.pow(2.0, (note - 12) / 12.0));
      }
   }
}
