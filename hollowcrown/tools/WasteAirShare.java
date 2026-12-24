import com.hollowcrown.client.WasteAirClock;

/** How much of the time the Greywaste's air is in each state, over 2,000 hours. java -cp hollowcrown/build/classes/java/main hollowcrown/tools/WasteAirShare.java */
public class WasteAirShare {
   public static void main(String[] a) {
      long n = 0, haze = 0, fall = 0, clear = 0, rise = 0, storm = 0, poor = 0, over200 = 0, run = 0, longest = 0, gap = 0, longestGap = 0;
      double log = 0, least = 9999, step = 0, before = WasteAirClock.at(0).sight();
      for (long t = 0; t < 2000L * 72000; t += 20, n++) {
         var air = WasteAirClock.at(t);
         if (air.storm() > 0.5) storm++; else if (air.wind() > 0.6) rise++; else if (air.clear() > 0.5) clear++; else if (air.fall() > 0.67) fall++; else haze++;
         log += Math.log(air.sight());
         least = Math.min(least, air.sight());
         step = Math.max(step, Math.abs(Math.log(air.sight() / before)));
         before = air.sight();
         if (air.sight() < 90) { poor++; run++; longest = Math.max(longest, run); } else run = 0;
         if (air.storm() < 0.5) { gap++; longestGap = Math.max(longestGap, gap); } else gap = 0;
         if (air.sight() >= 200) over200++;
      }
      System.out.printf("haze %.1f%%  ash fall %.1f%%  clear %.1f%%  storm's wind before and after %.1f%%  storm %.1f%%%n", 100.0 * haze / n, 100.0 * fall / n, 100.0 * clear / n, 100.0 * rise / n, 100.0 * storm / n);
      System.out.printf("sight: middle (log mean) %.0f, least %.0f, 200 or more %.1f%% of the time, under 90 %.1f%%, longest under 90: %d s, longest without a storm: %d min, fastest change %.1f%% a second%n",
            Math.exp(log / n), least, 100.0 * over200 / n, 100.0 * poor / n, longest, longestGap / 60, 100 * step);
   }
}
