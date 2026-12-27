package com.hollowcrown;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The System points the way (docs/overhaul/WASTELAND.md, section 3): now and then one quiet line in chat with the nearest
 * place of the region the hunter has not seen, what kind it is, how far and where. And what marks several places at once: a
 * beacon's chart, a map in a floor. The hunter's own game adds the click for Xaero's map and can leave the hints out
 * ({@link com.hollowcrown.client.PointingLine}), so the server needs to know nothing of either.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class Pointing {
   /** The hint, and a row of a chart: the hunter's game knows both by these. */
   public static final String HINT = "waste.hollow_crown.point", ROW = "waste.hollow_crown.chart.row";
   /** Ticks after joining before the first hint, at least between any two, and without a fight. */
   private static final int SETTLE = 200, LEAST = 600, CALM = 200;
   private static final String[] WINDS = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};

   /** What is remembered of a hunter while they play: when the next hint is due, and where they were. */
   static final class Walk {
      long last = Long.MIN_VALUE / 2, joined = -1;
      Places.Area area;
      boolean camp;
   }

   static final Map<UUID, Walk> WALKS = new HashMap<>();

   private Pointing() {
   }

   // ---- for places: mark several at once ----

   /** The nearest places of a region this hunter has not seen, at most `n`; how many were marked. */
   static int nearest(ServerPlayer player, Places.Area area, int n) {
      return chart(player, unseen(player, area).limit(n).toList());
   }

   /** Every place of a region but the one the hunter stands in. */
   static int all(ServerPlayer player, Places.Area area) {
      return chart(player, near(player, area).filter(s -> !inside(player, s)).toList());
   }

   /** Every place in the quarter of the ring round this beacon. */
   static int quarter(ServerPlayer player, WasteSite beacon) {
      return chart(player, near(player, beacon.area).filter(s -> !s.name().equals(beacon.name) && s.x() * (double) beacon.x + s.z() * (double) beacon.z > Math.cos(Math.PI / 4) * Math.hypot(s.x(), s.z()) * Math.hypot(beacon.x, beacon.z)).toList());
   }

   private static int chart(ServerPlayer player, List<Waste.Site> sites) {
      if (!sites.isEmpty()) {
         player.sendSystemMessage(Component.translatable("waste.hollow_crown.system").withColor(0x4FD8FF).append(" ").append(Component.translatable("waste.hollow_crown.chart", sites.size()).withColor(0xA8C8DC)));
         for (Waste.Site s : sites) {
            player.sendSystemMessage(line(ROW, player, s, Component.translatable("place.hollow_crown." + s.name())));
         }
      }
      return sites.size();
   }

   // ---- one line ----

   private static java.util.stream.Stream<Waste.Site> near(ServerPlayer player, Places.Area area) {
      return Places.sites(area).stream().sorted(Comparator.comparingDouble(s -> Math.hypot(s.x() - player.getX(), s.z() - player.getZ())));
   }

   private static java.util.stream.Stream<Waste.Site> unseen(ServerPlayer player, Places.Area area) {
      return near(player, area).filter(s -> !Explored.seen(player, s.name()));
   }

   private static boolean inside(ServerPlayer player, Waste.Site s) {
      return Math.hypot(s.x() - player.getX(), s.z() - player.getZ()) <= s.reach();
   }

   static String wind(double dx, double dz) {
      return WINDS[(int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4)) & 7];
   }

   private static String kind(Waste.Site s) {
      WasteSite own = Places.of(s.name());
      return own != null ? own.kind() : s.rank().name().toLowerCase(java.util.Locale.ROOT);
   }

   /** The arguments are, for the hunter's game: what it is called, blocks to it, the wind, "x, y, z". */
   private static MutableComponent line(String key, ServerPlayer player, Waste.Site s, Component called) {
      BlockPos at = Explored.where(s.name());
      double dx = s.x() - player.getX(), dz = s.z() - player.getZ();
      Component where = Component.literal(at.getX() + ", " + at.getY() + ", " + at.getZ()).withStyle(Style.EMPTY.withColor(0xBFEFFF).withUnderlined(true)
            .withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, at.getX() + " " + at.getY() + " " + at.getZ()))
            .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("waste.hollow_crown.point.copy"))));
      return Component.translatable(key, called.copy().withColor(0xFFFFFF), Math.max(10, Math.round(Math.hypot(dx, dz) / 10) * 10), Component.translatable("wind.hollow_crown." + wind(dx, dz)), where).withColor(0xA8C8DC);
   }

   /** Says the nearest place not seen yet; false if there is none. */
   static boolean hint(ServerPlayer player, Places.Area area) {
      Waste.Site s = unseen(player, area).findFirst().orElse(null);
      if (s == null) {
         return false;
      }
      player.sendSystemMessage(line(HINT, player, s, Component.translatable("kind.hollow_crown." + kind(s))));
      return true;
   }

   // ---- when ----

   private static boolean fighting(ServerPlayer p) {
      return p.getLastHurtByMob() != null && p.tickCount - p.getLastHurtByMobTimestamp() < CALM || p.getLastHurtMob() != null && p.tickCount - p.getLastHurtMobTimestamp() < CALM || LordGround.fought(p.getBlockX(), p.getBlockZ(), 60);
   }

   /** The region round a hunter; null where nothing is pointed at: in the castle, beyond the fog. */
   static Places.Area area(double x, double z) {
      double r = Math.hypot(x, z);
      return r > Region.FOG_WALL || r < Palace.R + 22 ? null : r < Region.RANGE_OUTER ? Places.Area.VALLEY : Places.Area.ASH;
   }

   /** One look at a hunter, once a second. On entering a region, on reaching an outer camp, and every so often. */
   static boolean walk(ServerPlayer player, long now) {
      Walk w = WALKS.computeIfAbsent(player.getUUID(), id -> new Walk());
      if (w.joined < 0) {
         w.joined = now;
      }
      Places.Area area = area(player.getX(), player.getZ());
      boolean camp = Camps.ALL.stream().anyMatch(c -> c.edge() && Math.hypot(c.x() - player.getX(), c.z() - player.getZ()) < c.size().reach + 6);
      boolean due = area != null && (area != w.area || camp && !w.camp || now - w.last >= area.every);
      if (area == null) {
         w.area = null;
      }
      if (!due || now - w.joined < SETTLE || now - w.last < LEAST || fighting(player)) {
         return false; // what was due stays due until there is peace
      }
      w.area = area;
      w.camp = camp;
      if (!hint(player, area)) {
         return false;
      }
      w.last = now;
      return true;
   }

   @SubscribeEvent
   static void onLevelTick(LevelTickEvent.Post event) {
      if (event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD && level.getGameTime() % 20 == 9 && WasteHostiles.ours(level)) {
         for (ServerPlayer player : level.players()) {
            if (!player.isSpectator() && player.isAlive()) {
               walk(player, level.getGameTime());
            }
         }
      }
   }

   @SubscribeEvent
   static void onLeave(PlayerEvent.PlayerLoggedOutEvent event) {
      WALKS.remove(event.getEntity().getUUID());
   }
}
