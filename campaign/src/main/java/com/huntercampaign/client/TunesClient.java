package com.huntercampaign.client;

import com.huntercampaign.Campaign;
import com.huntercampaign.Tunes;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.SelectMusicEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Plays the campaign's own music, under the game's Music slider. Fights and tense scenes go round as long as they last; everything else
 * plays once and then leaves room, in which the game's own music may come. Never two at once: while ours plays the game's own is silent,
 * and a quiet piece of ours waits until the game's own is over.
 */
final class TunesClient {
   private static final Set<String> ROUND = Set.of("battle", "boss", "boss2", "tense"), NOW = Set.of("battle", "boss", "boss2", "tense", "sad", "ending", "title");
   /** These have a fight that asks for the larger of the two. */
   private static final Set<String> LARGE = Set.of("Greer Averill", "What Answers");
   private static final boolean TRIAL = System.getProperty("huntercampaign.pack.opt", "").contains("music");
   private static final Map<String, Integer> REST = new HashMap<>();
   /** What the sound engine has really played, for the trial. */
   static final Set<String> HEARD = new java.util.TreeSet<>();
   private static String wanted = "";
   private static Piece piece;
   private static SoundInstance theirs;
   private static java.lang.reflect.Field events;
   private static int ticks, quiet;

   private TunesClient() {
   }

   static void init() {
      Tunes.take = track -> wanted = track;
      NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> tick(Minecraft.getInstance()));
      NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, (SelectMusicEvent event) -> {
         theirs = event.getPlayingMusic();
         if (piece != null || ticks < quiet) {
            event.setMusic(null);
         }
      });
   }

   private static String boss(Minecraft mc) {
      try {
         if (events == null) {
            events = BossHealthOverlay.class.getDeclaredField("events");
            events.setAccessible(true);
         }
         for (Object one : ((Map<?, ?>)events.get(mc.gui.getBossOverlay())).values()) {
            String name = ((LerpingBossEvent)one).getName().getString();
            return LARGE.contains(name) ? "boss2" : "boss";
         }
      } catch (ReflectiveOperationException e) {
         Campaign.LOG.warn("[campaign music] the boss bars cannot be read", e);
         events = null;
      }
      return "";
   }

   private static void tick(Minecraft mc) {
      ticks++;
      if (TRIAL && mc.options.getSoundSourceVolume(SoundSource.MASTER) == 0.0F) {
         mc.options.getSoundSourceOptionInstance(SoundSource.MASTER).set(0.001); // at nought the game starts nothing at all
      }
      String track;
      if (mc.level == null) {
         wanted = "";
         track = mc.getOverlay() == null && mc.screen instanceof net.minecraft.client.gui.screens.TitleScreen || piece != null && piece.track.equals("title") && mc.getOverlay() == null ? "title" : "";
      } else {
         track = wanted;
         if (!track.isEmpty()) {
            String boss = boss(mc);
            track = boss.isEmpty() ? track : boss;
         }
      }

      if (piece != null && !mc.getSoundManager().isActive(piece) && ticks - piece.began > 20) { // played to its end, or the game threw every sound away
         boolean whole = piece.age > 400;
         REST.put(piece.track, ticks + (ROUND.contains(piece.track) ? 40 : !whole ? 400 : 3600 + RandomSource.create().nextInt(2400)));
         quiet = ticks + 1200;
         Campaign.LOG.info("[campaign music] {} is over", piece.track);
         piece = null;
      }
      if (TRIAL && piece != null && piece.age > 40) {
         HEARD.add(piece.track);
      }
      if (piece != null && !piece.track.equals(track)) {
         piece.leave(NOW.contains(track) ? 25 : 70);
      } else if (piece != null) {
         piece.stay();
      }
      if (piece == null && !track.isEmpty() && ticks >= REST.getOrDefault(track, 0) && (NOW.contains(track) || theirs == null || !mc.getSoundManager().isActive(theirs))) {
         piece = new Piece(track, ticks);
         mc.getSoundManager().play(piece);
         Campaign.LOG.info("[campaign music] {} begins", track);
      }
   }

   private static final class Piece extends AbstractTickableSoundInstance {
      final String track;
      final int began;
      int age;
      private int leaving;
      private float loud;

      Piece(String track, int began) {
         super(SoundEvent.createVariableRangeEvent(Campaign.id("music." + track)), SoundSource.MUSIC, RandomSource.create());
         this.track = track;
         this.began = began;
         this.looping = ROUND.contains(track);
         this.delay = 0;
         this.relative = true;
         this.attenuation = Attenuation.NONE;
         this.loud = ROUND.contains(track) ? 0.35F : 1.0F;
         this.volume = this.loud;
      }

      void leave(int over) {
         this.leaving = this.leaving == 0 ? over : Math.min(this.leaving, over);
      }

      void stay() {
         this.leaving = 0;
      }

      /** With the slider at nought it runs on unheard, and is there when the slider goes up. */
      @Override
      public boolean canStartSilent() {
         return true;
      }

      @Override
      public void tick() {
         this.age++;
         this.loud = this.leaving > 0 ? this.loud - 1.0F / this.leaving : Math.min(1.0F, this.loud + 0.05F);
         this.volume = Math.max(0.0F, this.loud);
         if (this.loud <= 0.0F) {
            this.stop();
         }
      }
   }
}
