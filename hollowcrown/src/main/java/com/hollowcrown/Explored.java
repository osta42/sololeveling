package com.hollowcrown;

import java.util.List;
import java.util.TreeSet;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * What each hunter has done at the named places, saved with the hunter and kept through death: places seen, watch lamps lit
 * or visited, Lords beaten, the innermost room of a place reached. Everybody who was there has it, not only whoever struck last. Names never change; each region
 * has a store of its own. The other mod asks through these public methods by reflection (com.sololeveling.Explored).
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class Explored {
   private static final String SEEN = "seen", LAMP = "lamp", BEATEN = "beaten", REACHED = "reached";
   private static final List<BiConsumer<ServerPlayer, String>> LISTENERS = new CopyOnWriteArrayList<>();

   /** What the System pays a hunter for a captain of the valley, `true` the first time; set by Solo Leveling, null without it. */
   public static java.util.function.BiFunction<ServerPlayer, Boolean, List<net.minecraft.world.item.ItemStack>> captain;

   private Explored() {
   }

   /** Told when something new is saved for a hunter: {@code seen/<place>}, {@code lamp/<place>}, {@code beaten/<Lord>} or {@code reached/<place>}. */
   public static void listen(BiConsumer<ServerPlayer, String> listener) {
      LISTENERS.add(listener);
   }

   /** Is the king at rest, and does a beacon's great basket burn within 60 blocks of this hunter ({@link GreatFires#near})? */
   public static boolean fire(ServerPlayer player) {
      return GreatFires.near(player);
   }

   /**
    * Where the desk of the Pale Kneel stands: null until the place has changed for this world (once, after the king's rest, unseen), and for ever
    * after it the lectern's own spot. Safe to ask at any time, also when that chunk is not loaded.
    */
   public static BlockPos kneelDesk(ServerLevel level) {
      return KneelChange.of(level).desk;
   }

   // ---- of the places ----

   /** Not a place but a spot of the road round the ash: the empty lectern by the bench at the Mourners' Way. */
   public static final String RING = "mourners-ring";

   /** The middle of a place, on the land there; null if no such place is built. For {@link #RING} the lectern itself. */
   public static BlockPos where(String place) {
      if (place.equals(RING)) {
         return WasteRoadside.marshal();
      }
      Waste.Site s = Places.site(place);
      return s == null ? null : new BlockPos(s.x(), Terrain.height(s.x(), s.z()) + 1, s.z());
   }

   /** Whether creatures live at its middle now, so that something can be put there. */
   public static boolean loaded(ServerLevel level, String place) {
      BlockPos at = where(place);
      return at != null && WasteHostiles.ours(level) && level.isPositionEntityTicking(at);
   }

   /** Whether this hunter stands within a place's reach. */
   public static boolean at(ServerPlayer player, String place) {
      if (place.equals(RING)) {
         return WasteHostiles.ours(player.serverLevel()) && where(RING).closerToCenterThan(player.position(), 8);
      }
      Waste.Site s = Places.site(place);
      return s != null && WasteHostiles.ours(player.serverLevel()) && within(player, s, 0);
   }

   /** Whether this hunter is in the water of the Steam Terraces. */
   public static boolean bathes(ServerPlayer player) {
      return WasteSiteSteamTerraces.bathes(player);
   }

   /** Every built place of a region ("ash", "valley"). */
   public static List<String> places(String region) {
      return Places.sites(Places.Area.of(region)).stream().map(Waste.Site::name).toList();
   }

   // ---- of a hunter ----

   public static boolean seen(ServerPlayer player, String place) {
      return has(player, SEEN, place);
   }

   public static boolean lamp(ServerPlayer player, String place) {
      return has(player, LAMP, place);
   }

   /** By the Lord's own name ({@link LordGround.Lord#called}), such as "cortege". */
   public static boolean beaten(ServerPlayer player, String lord) {
      return has(player, BEATEN, lord);
   }

   /** Whether this hunter has stood in the innermost room of a place that has one: the third chamber of "kings-barrow". */
   public static boolean reached(ServerPlayer player, String place) {
      return has(player, REACHED, place);
   }

   public static List<String> allSeen(ServerPlayer player) {
      return all(player, SEEN);
   }

   public static List<String> allLamps(ServerPlayer player) {
      return all(player, LAMP);
   }

   public static List<String> allBeaten(ServerPlayer player) {
      return all(player, BEATEN);
   }

   private static boolean has(ServerPlayer player, String kind, String name) {
      for (Places.Area area : Places.Area.values()) {
         if (CitadelHostiles.saved(player).getCompound(area.known).getCompound(kind).contains(name)) {
            return true;
         }
      }
      return false;
   }

   private static List<String> all(ServerPlayer player, String kind) {
      TreeSet<String> all = new TreeSet<>();
      for (Places.Area area : Places.Area.values()) {
         all.addAll(CitadelHostiles.saved(player).getCompound(area.known).getCompound(kind).getAllKeys());
      }
      return List.copyOf(all);
   }

   private static boolean add(ServerPlayer player, Places.Area area, String kind, String name) {
      CompoundTag saved = CitadelHostiles.saved(player), known = saved.getCompound(area.known), names = known.getCompound(kind);
      if (names.contains(name)) {
         return false;
      }
      names.putBoolean(name, true);
      known.put(kind, names);
      saved.put(area.known, known);
      for (BiConsumer<ServerPlayer, String> listener : LISTENERS) {
         try {
            listener.accept(player, kind + "/" + name);
         } catch (RuntimeException e) {
            HollowCrown.LOG.error("a listener failed at {}/{}", kind, name, e);
         }
      }
      return true;
   }

   /** This hunter stands by a burning watch lamp. The first time, its chart marks every place in its quarter for them. */
   static void lampOf(ServerPlayer player, WasteSite site) {
      if (add(player, site.area, LAMP, site.name)) {
         Pointing.quarter(player, site);
      }
   }

   static void beatenBy(ServerPlayer player, WasteSite site, String lord) {
      add(player, site.area, BEATEN, lord);
   }

   static void reachedBy(ServerPlayer player, WasteSite site) {
      add(player, site.area, REACHED, site.name);
   }

   private static boolean within(ServerPlayer p, Waste.Site s, double more) {
      return Math.hypot(p.getX() - s.x(), p.getZ() - s.z()) <= s.reach() + more && Math.abs(p.getY() - Terrain.height(s.x(), s.z())) < 90;
   }

   /** A place is seen by whoever comes near enough: 60 blocks beyond its reach on the open ash, 24 in the valley's woods. */
   static void look(ServerPlayer player) {
      for (Places.Area area : Places.Area.values()) {
         for (Waste.Site s : Places.sites(area)) {
            if (within(player, s, area.sight)) {
               add(player, area, SEEN, s.name());
            }
         }
      }
   }

   @SubscribeEvent
   static void onLevelTick(LevelTickEvent.Post event) {
      if (event.getLevel() instanceof ServerLevel level && level.getGameTime() % 20 == 3 && WasteHostiles.ours(level)) {
         for (ServerPlayer player : level.players()) {
            if (!player.isSpectator()) {
               look(player);
            }
         }
      }
   }
}
