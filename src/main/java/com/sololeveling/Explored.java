package com.sololeveling;

import java.lang.reflect.InvocationTargetException;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

/**
 * What a hunter has done at the named places of the Hollow Crown ({@code com.hollowcrown.Explored}, read by reflection, so
 * neither mod needs the other): places seen, watch lamps lit or visited, Lords beaten. Without that mod everything is
 * "no", none and null. Places by their names in its list ({@code cairn-saddle}), Lords by their own ({@code cortege}).
 */
public final class Explored {
   private static Class<?> there;
   private static boolean looked;

   private Explored() {
   }

   private static Object ask(String method, Object none, Class<?>[] kinds, Object... with) {
      if (!looked) {
         looked = true;
         if (ModList.get() != null && ModList.get().isLoaded("hollow_crown")) {
            try {
               there = Class.forName("com.hollowcrown.Explored");
            } catch (ClassNotFoundException old) {
               // an older Hollow Crown, without named places
            }
         }
      }
      if (there == null) {
         return none;
      }
      try {
         return there.getMethod(method, kinds).invoke(null, with);
      } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException e) {
         org.slf4j.LoggerFactory.getLogger(Explored.class).error("[solo_leveling] com.hollowcrown.Explored.{} cannot be asked", method, e);
         return none;
      }
   }

   private static final Class<?>[] OF_HUNTER = {ServerPlayer.class, String.class};

   /** Where the lectern of the Pale Kneel stands: null until that place has changed for this world, after the king's rest. */
   public static BlockPos kneelDesk(ServerLevel level) {
      return (BlockPos)ask("kneelDesk", null, new Class<?>[] {ServerLevel.class}, level);
   }

   /** After the king is at rest: does a beacon's great basket burn within 60 blocks of this hunter? */
   public static boolean fire(ServerPlayer player) {
      return (Boolean)ask("fire", false, new Class<?>[] {ServerPlayer.class}, player);
   }

   /** Has this hunter seen the place? */
   public static boolean seen(ServerPlayer player, String place) {
      return (Boolean)ask("seen", false, OF_HUNTER, player, place);
   }

   /** Has this hunter lit its watch lamp, or stood by it burning? */
   public static boolean lamp(ServerPlayer player, String place) {
      return (Boolean)ask("lamp", false, OF_HUNTER, player, place);
   }

   /** Was this hunter there when this Lord fell? */
   public static boolean beaten(ServerPlayer player, String lord) {
      return (Boolean)ask("beaten", false, OF_HUNTER, player, lord);
   }

   /** Has this hunter stood in the place's innermost room (the third chamber of {@code kings-barrow})? Not the same as {@link #seen}. */
   public static boolean reached(ServerPlayer player, String place) {
      return (Boolean)ask("reached", false, OF_HUNTER, player, place);
   }

   /** Does this hunter stand within the place's reach now? */
   public static boolean at(ServerPlayer player, String place) {
      return (Boolean)ask("at", false, OF_HUNTER, player, place);
   }

   /** Is this hunter in the water of the Steam Terraces? */
   public static boolean bathes(ServerPlayer player) {
      return (Boolean)ask("bathes", false, new Class<?>[] {ServerPlayer.class}, player);
   }

   @SuppressWarnings("unchecked")
   public static List<String> allSeen(ServerPlayer player) {
      return (List<String>)ask("allSeen", List.of(), new Class<?>[] {ServerPlayer.class}, player);
   }

   @SuppressWarnings("unchecked")
   public static List<String> allLamps(ServerPlayer player) {
      return (List<String>)ask("allLamps", List.of(), new Class<?>[] {ServerPlayer.class}, player);
   }

   /** The names of all Lords this hunter has beaten: count these for "three of the six". */
   @SuppressWarnings("unchecked")
   public static List<String> allBeaten(ServerPlayer player) {
      return (List<String>)ask("allBeaten", List.of(), new Class<?>[] {ServerPlayer.class}, player);
   }

   /** Every built place of a region: "ash" or "valley". */
   @SuppressWarnings("unchecked")
   public static List<String> places(String region) {
      return (List<String>)ask("places", List.of(), new Class<?>[] {String.class}, region);
   }

   /** The middle of a place on its ground, or null if it is not in the game. */
   public static BlockPos where(String place) {
      return (BlockPos)ask("where", null, new Class<?>[] {String.class}, place);
   }

   /** Whether creatures live at its middle now. */
   public static boolean loaded(ServerLevel level, String place) {
      return (Boolean)ask("loaded", false, new Class<?>[] {ServerLevel.class, String.class}, level, place);
   }

   /** Told when something new is saved for a hunter: {@code seen/<place>}, {@code lamp/<place>}, {@code beaten/<Lord>}, {@code reached/<place>}. Call it once, when the mod starts. */
   public static void listen(BiConsumer<ServerPlayer, String> listener) {
      ask("listen", null, new Class<?>[] {BiConsumer.class}, listener);
   }
}
