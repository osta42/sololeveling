package com.hollowcrown.client;

/**
 * The fog's voice, worked out as it plays instead of read from a file: it never loops, and nothing had to be downloaded.
 * No game classes; tools/FogSoundCheck writes it to a wave file and measures it.
 */
final class FogSoundSynth {
   static final int RATE = 32000;
   /** Heard from about 60 blocks: low wind, far rumble, a faint resonance. */
   static final int OUTSIDE = 0;
   /** Within: the same, near and strong, with ash hissing past. */
   static final int INSIDE = 1;
   /** Once, on stepping in: the storm closes over. */
   static final int ENTER = 2;
   /** The slow movements are worked out once for so many samples: nobody can hear the difference. */
   private static final int SLOWLY = 32;
   private static final double[] TONES = {73.4, 110.4, 146.2, 219.1, 329.0}, GLASS = {523.8, 741.2, 987.0};

   /** A resonant filter; out holds low, band and high after each step. */
   private static final class Filter {
      double low, band, high, f;

      void tune(double hz) {
         this.f = 2 * Math.sin(Math.PI * Math.min(hz, RATE / 7.0) / RATE);
      }

      void step(double in, double tight) {
         this.low += this.f * this.band;
         this.high = in - this.low - tight * this.band;
         this.band += this.f * this.high;
      }
   }

   /** A value that wanders slowly between 0 and 1 without ever jumping. */
   private final class Drift {
      final double seconds;
      double from = 0.5, to = 0.5, at = 1;

      Drift(double seconds) {
         this.seconds = seconds;
      }

      double step() {
         this.at += (double) SLOWLY / (RATE * this.seconds);
         if (this.at >= 1) {
            this.at = 0;
            this.from = this.to;
            this.to = FogSoundSynth.this.chance();
         }
         double t = this.at;
         return this.from + (this.to - this.from) * t * t * (3 - 2 * t);
      }
   }

   private final int kind;
   private long seed, frame;
   private final Filter[] deep = {new Filter(), new Filter()}, wind = {new Filter(), new Filter()}, whistle = {new Filter(), new Filter()}, ash = {new Filter(), new Filter()}, rumble = {new Filter(), new Filter()},
         rumble2 = {new Filter(), new Filter()};
   private final Drift gust = new Drift(2.3), slow = new Drift(5.1), pitch = new Drift(3.4), side = new Drift(4.2), hush = new Drift(1.1), swell = new Drift(6.3), voice = new Drift(7.7);
   private final double[] phase = new double[(TONES.length + GLASS.length) * 2];
   /** How loud each tone is now. */
   private final double[] loud = new double[TONES.length + GLASS.length];
   private double sub, g, s, p, lr, h, v, start, blow, far, breath;

   FogSoundSynth(int kind, long seed) {
      this.kind = kind;
      this.seed = seed * 0x9E3779B97F4A7C15L | 1;
   }

   private double chance() {
      this.seed ^= this.seed << 13;
      this.seed ^= this.seed >>> 7;
      this.seed ^= this.seed << 17;
      return (this.seed >>> 11) * 0x1.0p-53;
   }

   private double hiss() {
      return this.chance() * 2 - 1;
   }

   /** True when there is nothing more to play. */
   boolean over() {
      return this.kind == ENTER && this.frame > RATE * 4L;
   }

   /** Fills with left and right in turn, each within -1 to 1. */
   void render(float[] out) {
      for (int i = 0; i + 1 < out.length; i += 2) {
         double t = this.frame++ / (double) RATE;
         if (this.kind == ENTER) {
            this.enter(out, i, t);
         } else {
            this.bed(out, i, t, this.kind == INSIDE);
         }
      }
   }

   private void bed(float[] out, int i, double t, boolean in) {
      if ((this.frame - 1) % SLOWLY == 0) {
         this.move(t, in);
      }
      double both = this.hiss(), hum = 0, glass = 0;
      for (int k = 0; k < TONES.length + GLASS.length; k++) {
         boolean low = k < TONES.length;
         double hz = low ? TONES[k] : GLASS[k - TONES.length], beat = 0.23 + 0.11 * k, loud = this.loud[k];
         for (int d = 0; d < 2; d++) {
            this.phase[k * 2 + d] = (this.phase[k * 2 + d] + (hz + d * beat) / RATE) % 1.0;
            double tone = Math.sin(this.phase[k * 2 + d] * Math.PI * 2) * loud;
            if (low) {
               hum += tone / (1.5 + k);
            } else {
               glass += tone / (2 + k - TONES.length);
            }
         }
      }
      for (int c = 0; c < 2; c++) {
         double noise = 0.55 * this.hiss() + 0.45 * both, pan = c == 0 ? 0.72 + 0.56 * (1 - this.lr) : 0.72 + 0.56 * this.lr;
         this.deep[c].step(noise, 0.9);
         this.wind[c].step(noise, 0.55);
         this.rumble[c].step(noise, 0.8);
         this.rumble2[c].step(this.rumble[c].low, 1.0);
         double x = this.deep[c].low * (in ? 1.5 : 1.7) + this.wind[c].band * (in ? 1.05 : 0.62) * this.blow * pan + this.rumble2[c].low * (in ? 2.4 + 5 * this.far : 1.2 + 6 * this.far) + hum * (0.012 + 0.030 * this.v) * (in ? 1.5 : 0.9);
         if (in) {
            this.whistle[c].step(noise, 0.14);
            this.ash[c].step(noise, 0.8);
            x += this.whistle[c].band * 0.060 * this.blow * this.g * pan + this.ash[c].band * 0.075 * (0.25 + this.h * this.blow) * (c == 0 ? 0.6 + 0.8 * this.h : 1.4 - 0.8 * this.h) + glass * 0.010 * this.v;
         }
         out[i + c] = (float) (Math.tanh(x * this.breath * 1.05) * this.start * 0.85);
      }
   }

   private void move(double t, boolean in) {
      this.g = this.gust.step();
      this.s = this.slow.step();
      this.p = this.pitch.step();
      this.lr = this.side.step();
      this.h = this.hush.step();
      this.v = this.voice.step();
      this.start = Math.min(1, t / 1.5);
      this.blow = 0.35 + 0.65 * this.g * (0.5 + 0.5 * this.s);
      this.far = Math.pow(Math.max(0, this.swell.step() - 0.35) / 0.65, 1.6);
      this.breath = in ? 0.8 + 0.2 * Math.sin(t * 0.75) : 1;
      for (int k = 0; k < this.loud.length; k++) {
         this.loud[k] = 0.5 + 0.5 * Math.sin(t * (0.11 + 0.037 * k) + k * 2);
      }
      for (int c = 0; c < 2; c++) {
         this.deep[c].tune(95 + 70 * this.g);
         this.wind[c].tune((in ? 260 : 190) + 260 * this.p * this.blow);
         this.rumble[c].tune(46 + 14 * this.s);
         this.rumble2[c].tune(60);
         this.whistle[c].tune(620 + 520 * this.p);
         this.ash[c].tune(3400 + 900 * this.h);
      }
   }

   private void enter(float[] out, int i, double t) {
      double rise = Math.min(1, t / 0.28), env = rise * rise * Math.exp(-Math.max(0, t - 0.3) * 1.15) * Math.min(1, Math.max(0, 4 - t)), both = this.hiss();
      double hz = 180 + 900 * Math.exp(-t * 1.5) * rise;
      this.sub += (31 + 34 * Math.exp(-t * 1.3)) / RATE;
      for (int c = 0; c < 2; c++) {
         double noise = 0.5 * this.hiss() + 0.5 * both;
         if ((this.frame - 1) % SLOWLY == 0) {
            this.wind[c].tune(hz * (c == 0 ? 0.93 : 1.07));
            this.deep[c].tune(90);
         }
         this.wind[c].step(noise, 0.7);
         this.deep[c].step(noise, 0.9);
         out[i + c] = (float) (Math.tanh((this.wind[c].band * 1.9 + this.deep[c].low * 2.6 + 0.36 * Math.sin(this.sub * Math.PI * 2)) * env) * 0.85);
      }
   }
}
