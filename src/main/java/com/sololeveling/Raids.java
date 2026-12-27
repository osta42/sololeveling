package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.locale.Language;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/**
 * What the System shows a hunter about a raid: the entrance panel, the live tracker, the short results box and the
 * dungeon log. This class only keeps that record in the hunter's data, where the client reads it; it does not find
 * dungeons, count their monsters or know their boss: {@link RaidRegistry} does, and calls {@link #offer},
 * {@link #progress}, {@link #kill}, {@link #death} and {@link #finish}. The operators' command {@code /system raid}
 * can still drive the screens by hand.
 */
public final class Raids {
   public static final int NONE = 0;
   /** Standing at a raid's entrance: the Raids page shows the entrance panel. */
   public static final int ENTRANCE = 1;
   public static final int INSIDE = 2;
   /** A hunter's corpses are moved to the entrance on this death (docs/RAIDS.md). */
   public static final int MAX_DEATHS = 3;
   public static final int MAX_GRADE = 5;
   public static final int LOG_SIZE = 12;
   /** How long the results box stays on the HUD. */
   public static final int RESULT_TICKS = 300;
   public static final int BOSS_NONE = 0;
   public static final int BOSS_ALIVE = 1;
   public static final int BOSS_DEAD = 2;

   /** A raid as its entrance panel shows it. family: 1 to 8 as in {@link Families.Family#at}, 0 for mixed. */
   public record Info(String id, int rank, int grade, int family, boolean boss) {
   }

   /** One finished raid, as the results box and the log show it. */
   public record Entry(String id, int rank, boolean cleared, int kills, int deaths, long ticks, long xp, int boss) {
      CompoundTag save() {
         CompoundTag tag = new CompoundTag();
         tag.putString("id", this.id);
         tag.putInt("rank", this.rank);
         tag.putBoolean("cleared", this.cleared);
         tag.putInt("kills", this.kills);
         tag.putInt("deaths", this.deaths);
         tag.putLong("ticks", this.ticks);
         tag.putLong("xp", this.xp);
         tag.putInt("boss", this.boss);
         return tag;
      }

      static Entry read(CompoundTag tag) {
         return new Entry(tag.getString("id"), tag.getInt("rank"), tag.getBoolean("cleared"), tag.getInt("kills"), tag.getInt("deaths"), tag.getLong("ticks"),
            tag.getLong("xp"), tag.getInt("boss"));
      }
   }

   private Raids() {
   }

   // ---------------------------------------------------------------- reading (both sides)

   public static int state(PlayerData data) {
      return data.num("raid.state");
   }

   public static Info info(PlayerData data) {
      return new Info(data.extra.getString("raid.id"), data.num("raid.rank"), data.num("raid.grade"), data.num("raid.family"), data.num("raid.boss") != BOSS_NONE);
   }

   /** The raid's name: its own line in the language file if it has one, else the structure's id made readable. */
   public static Component title(String id) {
      ResourceLocation location = ResourceLocation.tryParse(id);
      if (location == null) {
         return Component.literal(id);
      }
      String key = "raid.solo_leveling." + location.getNamespace() + "." + location.getPath().replace('/', '.');
      if (Language.getInstance().has(key)) {
         return Component.translatable(key);
      }
      String path = location.getPath();
      path = path.substring(path.lastIndexOf('/') + 1);
      StringBuilder name = new StringBuilder();
      for (String word : path.split("_")) {
         if (!word.isEmpty()) {
            name.append(name.isEmpty() ? "" : " ").append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
         }
      }
      return Component.literal(name.toString());
   }

   /** Finished raids, newest first. */
   public static List<Entry> log(PlayerData data) {
      List<Entry> entries = new ArrayList<>();
      ListTag list = data.extra.getList("raid.log", Tag.TAG_COMPOUND);
      for (int i = 0; i < list.size(); i++) {
         entries.add(Entry.read(list.getCompound(i)));
      }
      return entries;
   }

   /** Whether the hunter has cleared a boss raid of this rank or a higher one. */
   public static boolean bossRaidCleared(PlayerData data, Rank rank) {
      return data.num("raid.boss.best") > rank.ordinal();
   }

   /** m:ss, or h:mm:ss from an hour up. */
   public static String clock(long ticks) {
      long seconds = Math.max(0L, ticks) / 20L;
      return seconds >= 3600L ? String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600L, seconds / 60L % 60L, seconds % 60L)
         : String.format(Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L);
   }

   // ---------------------------------------------------------------- writing (server)

   private static void sync(ServerPlayer player) {
      player.syncData(SoloLeveling.DATA);
   }

   private static void clear(PlayerData data) {
      for (String key : new String[]{"raid.state", "raid.id", "raid.rank", "raid.grade", "raid.family", "raid.boss", "raid.boss.hp", "raid.mobs", "raid.kills",
         "raid.deaths", "raid.since", "raid.xp", "raid.registry", "raid.back", "raid.key", "raid.snap", "raid.logout", "raid.mark.x", "raid.mark.y", "raid.mark.z", "raid.mark.dim"}) {
         data.extra.remove(key);
      }
   }

   /** Hours until a cleared raid comes back; 0 when it can be entered. */
   public static int backIn(PlayerData data) {
      return data.num("raid.back");
   }

   /** The hunter stands at this raid's entrance. Does nothing while they are inside one. */
   public static boolean offer(ServerPlayer player, Info info) {
      return offer(player, info, 0);
   }

   /**
    * The hunter stands at this raid's entrance; backHours above 0 means it is cleared and comes back in that many
    * hours, and the panel says so instead of offering the way in. Does nothing while they are inside a raid.
    */
   public static boolean offer(ServerPlayer player, Info info, int backHours) {
      PlayerData data = Sys.data(player);
      if (state(data) == INSIDE) {
         return false;
      }
      if (state(data) == ENTRANCE && data.extra.getString("raid.id").equals(info.id()) && info(data).equals(info) && backIn(data) == Math.max(0, backHours)) {
         return true;
      }
      clear(data);
      if (backHours > 0) {
         data.num("raid.back", backHours);
      }
      data.num("raid.state", ENTRANCE);
      data.extra.putString("raid.id", info.id());
      data.num("raid.rank", Math.clamp(info.rank(), 0, Rank.values().length - 1));
      data.num("raid.grade", Math.clamp(info.grade(), 1, MAX_GRADE));
      data.num("raid.family", Families.Family.at(info.family()) == null ? 0 : info.family());
      data.num("raid.boss", info.boss() ? BOSS_ALIVE : BOSS_NONE);
      data.num("raid.boss.hp", info.boss() ? 100 : 0);
      sync(player);
      return true;
   }

   /** The hunter walked away from the entrance. */
   public static void withdraw(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (state(data) == ENTRANCE) {
         clear(data);
         sync(player);
      }
   }

   /** From the entrance into the raid: the tracker starts. */
   public static boolean enter(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (state(data) != ENTRANCE || backIn(data) > 0) {
         return false;
      }
      data.num("raid.state", INSIDE);
      snapshot(data);
      data.num("raid.mobs", 0);
      data.num("raid.kills", 0);
      data.num("raid.deaths", 0);
      data.extra.putLong("raid.xp", 0L);
      data.time("raid.since", player.level().getGameTime());
      data.extra.remove("raid.result.until");
      sync(player);
      RaidRegistry.entered(player);
      return true;
   }

   /**
    * The Enter button of the entrance panel. The leader of a party starts a ready check, another member asks the leader
    * first; when everyone has agreed, every member who stands at the same entrance goes in. Summoning the members who are
    * elsewhere is the registry's part.
    */
   public static boolean request(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (state(data) != ENTRANCE || backIn(data) > 0) {
         return false;
      }
      Party.Group group = Party.of(player);
      if (group == null || Party.online(group).size() <= 1 || RaidRegistry.partyInside(player, group)) {
         return enter(player);
      }
      String id = data.extra.getString("raid.id");
      boolean[] started = {false};
      boolean asked = Party.approve(player, Party.RAID, data.num("raid.rank"), id,
         () -> state(Sys.data(player)) == ENTRANCE && Sys.data(player).extra.getString("raid.id").equals(id) && backIn(Sys.data(player)) <= 0,
         by -> started[0] = begin(player, by, group, id));
      return asked && (started[0] || group.request != 0);
   }

   /** The leader has started it, or said yes to {@code player} who asked: the rest of the party gets the ready check. */
   private static boolean begin(ServerPlayer player, ServerPlayer by, Party.Group group, String id) {
      return Party.readyCheck(player, by == null ? null : by.getUUID(), Party.RAID, 0, 0, () -> {
         for (ServerPlayer member : Party.online(group)) {
            PlayerData theirs = Sys.data(member);
            if (state(theirs) == ENTRANCE && theirs.extra.getString("raid.id").equals(id)) {
               enter(member);
            }
         }
         // the members who are somewhere else are asked whether to come
         Party.summon(player, Party.RAID, 0, 0, member -> state(Sys.data(member)) == INSIDE);
      }, () -> {
      });
   }

   /** Monsters alive in the raid, and the boss's health in percent (ignored when the raid has no boss). */
   public static void progress(ServerPlayer player, int mobs, int bossPercent) {
      PlayerData data = Sys.data(player);
      if (state(data) != INSIDE) {
         return;
      }
      int hp = Math.clamp(bossPercent, 0, 100);
      boolean boss = data.num("raid.boss") != BOSS_NONE;
      if (data.num("raid.mobs") == mobs && (!boss || data.num("raid.boss.hp") == hp)) {
         return;
      }
      data.num("raid.mobs", Math.max(0, mobs));
      if (boss) {
         data.num("raid.boss.hp", hp);
         data.num("raid.boss", hp > 0 ? BOSS_ALIVE : BOSS_DEAD);
      }
      sync(player);
   }

   /** The hunter killed something in the raid, for this much XP. */
   public static void kill(ServerPlayer player, long xp) {
      PlayerData data = Sys.data(player);
      if (state(data) == INSIDE) {
         data.add("raid.kills", 1);
         data.extra.putLong("raid.xp", data.extra.getLong("raid.xp") + Math.max(0L, xp));
         sync(player);
      }
   }

   /** The hunter died in the raid. Returns true on the death that moves their corpses to the entrance; the count then starts again. */
   public static boolean death(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (state(data) != INSIDE) {
         return false;
      }
      data.add("raid.deaths.all", 1);
      boolean third = data.add("raid.deaths", 1) >= MAX_DEATHS;
      if (third) {
         data.num("raid.deaths", 0);
      }
      sync(player);
      return third;
   }

   /** Progress the logout penalty can take back: weapon mastery, skill levels and uses, runes. */
   static boolean progressKey(String key) {
      return key.startsWith("mastery.") || key.startsWith("skill.") || key.equals("runes");
   }

   /** What the hunter had on the way in: level, XP and skill progress. */
   static void snapshot(PlayerData data) {
      CompoundTag snap = new CompoundTag();
      snap.putInt("level", data.level);
      snap.putLong("xp", data.xp);
      CompoundTag keys = new CompoundTag();
      for (String key : data.extra.getAllKeys()) {
         if (progressKey(key)) {
            keys.putInt(key, data.extra.getInt(key));
         }
      }
      snap.put("keys", keys);
      data.extra.put("raid.snap", snap);
   }

   /**
    * The logout penalty: the XP and skill progress gained in the raid are taken back (the loot picked up is kept), and
    * the run ends unfinished. Points that came with lost levels are taken back as far as they are unspent.
    */
   public static void forfeit(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (state(data) != INSIDE) {
         return;
      }
      CompoundTag snap = data.extra.getCompound("raid.snap");
      if (snap.contains("level")) {
         int level = snap.getInt("level");
         long xp = snap.getLong("xp");
         if (data.level > level || data.level == level && data.xp > xp) {
            data.points = Math.max(0, data.points - Math.max(0, Sys.pointsAt(data.level) - Sys.pointsAt(level)));
            data.level = level;
            data.xp = xp;
         }
         CompoundTag keys = snap.getCompound("keys");
         for (String key : new ArrayList<>(data.extra.getAllKeys())) {
            if (progressKey(key) && !keys.contains(key)) {
               data.extra.remove(key);
            }
         }
         for (String key : keys.getAllKeys()) {
            data.extra.putInt(key, keys.getInt(key));
         }
         data.mana = Math.min(data.mana, Sys.maxMana(data));
         Sys.applyAttributes(player);
      }
      data.extra.putLong("raid.xp", 0L);
      finish(player, false);
   }

   /** The raid is over for this hunter: cleared, or left unfinished. Writes the log and shows the results box. */
   public static Entry finish(ServerPlayer player, boolean cleared) {
      PlayerData data = Sys.data(player);
      if (state(data) != INSIDE) {
         return null;
      }
      long now = player.level().getGameTime();
      Entry entry = new Entry(data.extra.getString("raid.id"), data.num("raid.rank"), cleared, data.num("raid.kills"), data.num("raid.deaths.all"),
         now - data.time("raid.since"), data.extra.getLong("raid.xp"), data.num("raid.boss"));
      if (cleared && entry.boss() == BOSS_DEAD) {
         GearGrades.bossDrop(player, Rank.values()[Math.clamp(entry.rank(), 0, Rank.values().length - 1)]);
         // the highest rank of boss raid this hunter has cleared, kept as rank + 1 so that 0 means none: rank trials ask for it
         data.num("raid.boss.best", Math.max(data.num("raid.boss.best"), entry.rank() + 1));
      }
      Families.Family family = Families.Family.at(data.num("raid.family"));
      ListTag log = data.extra.getList("raid.log", Tag.TAG_COMPOUND).copy();
      log.add(0, entry.save());
      while (log.size() > LOG_SIZE) {
         log.remove(log.size() - 1);
      }
      clear(data);
      data.extra.remove("raid.deaths.all");
      data.extra.put("raid.log", log);
      data.time("raid.result.until", now + RESULT_TICKS);
      if (cleared) {
         data.add("raid.cleared", 1);
         if (family != null) {
            data.add("raid.cleared." + family.id(), 1); // the quest book's raids by family
         }
         Lore.leaf(player, Rings.ringAt(Rings.distance(player.level(), player.getX(), player.getZ())));
      }
      sync(player);
      return entry;
   }
}
