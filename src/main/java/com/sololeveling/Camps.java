package com.sololeveling;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The Hollow Crown's 20 camps (docs/HOLLOW_CROWN.md, "Camps and travel" and "Death"). Where they stand is Hollow
 * Crown's ({@code com.hollowcrown.Camps}), read by reflection so neither mod needs the other; without Hollow Crown
 * there are no camps and nothing here does anything.
 *
 * <p>A held camp is guarded by one elite and a garrison from one monster family, rolled once and kept until the camp
 * is cleared. Nothing spawns on its own: walking in finds it empty. A hunter who comes within {@link #RADIUS} blocks
 * is asked by the System whether to clear it; yes (after the party's ready check) raises the garrison and the elite
 * together, and the party is offered a summon. Everything killed: the camp is secured, for good and for everyone.
 * Everyone gone from the radius: the fight resets with the same elite and family.
 *
 * <p>A secured camp's post opens the camp map, for travel between secured camps (a ridden mount comes along), and
 * secured camps are offered on the respawn screen.
 */
public final class Camps {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   /** The safe radius round a held camp (locked 2026-12-17). */
   public static final int RADIUS = 48;
   /** Blocks from its centre the largest camp is built out to. */
   private static final int REACH = 32;
   /** The kind of {@link Net.Prompt} that asks a hunter to clear a camp. */
   public static final int PROMPT_CAMP = 4; // prompt kinds share one number space with Party.PROMPT_READY (1), PROMPT_SUMMON (2), PROMPT_FLOOR (3)
   /** PLACEHOLDERS the owner has not chosen. How long the question stays up. */
   public static final int PROMPT_TICKS = 20 * 30;
   /** Seconds with nobody in the radius before a fight resets. */
   public static final int FLEE_SECONDS = 10;
   /** Seconds into a fight after which the monsters still alive glow. */
   public static final int GLOW_SECONDS = 180;
   /** The share of rolls that take the family of the camp's own region (Frost, Ember, Verdant, the Royal Pass). */
   public static final float THEMED = 0.6F;
   /** The elite has this many times its health, and this many levels above the land. */
   public static final double ELITE_HEALTH = 3.0;
   public static final int ELITE_LEVELS = 3;
   /** How far from the post a hunter may stand to use it, and where the camp map counts them as at the camp. */
   public static final int AT_CAMP = 6;
   private static final ResourceLocation ELITE_MODIFIER = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "camp_elite");
   /** Kept on every garrison monster: its camp's index plus one. */
   static final String TAG = "solo_leveling.camp";

   /** The camp map's two uses. */
   public static final int MAP_TRAVEL = 0;
   public static final int MAP_RESPAWN = 1;
   /** Flags of one camp on the map. */
   public static final int F_SECURED = 1;
   public static final int F_CHOOSE = 2;
   public static final int F_HOSTILE = 4;
   public static final int F_EDGE = 8;
   public static final int F_HERE = 16;

   /** One camp: its place in the list, Hollow Crown's name, the ground's height, whether it is an edge camp, its route (-1 between two entrances). */
   public record Site(int index, String name, int x, int y, int z, boolean edge, int route) {
      public double distanceTo(double px, double pz) {
         double dx = px - (this.x + 0.5);
         double dz = pz - (this.z + 0.5);
         return Math.sqrt(dx * dx + dz * dz);
      }

      public double fromCentre() {
         return Math.sqrt((double)this.x * this.x + (double)this.z * this.z);
      }
   }

   /** Null until read from Hollow Crown. The self-test sets its own. */
   static List<Site> sites;
   /** Who is looked at each second. The self-test replaces it: fake players are not in the level's list. */
   static Function<ServerLevel, List<ServerPlayer>> players = ServerLevel::players;

   interface Mover {
      void move(ServerPlayer player, ServerLevel level, double x, double y, double z, float yaw);
   }

   /** How a hunter is moved. The self-test replaces it: a fake player's connection ignores teleports. */
   static Mover mover = (player, level, x, y, z, yaw) -> player.teleportTo(level, x, y, z, yaw, 0.0F);

   static final class Fight {
      final Site site;
      final List<UUID> mobs = new ArrayList<>();
      UUID elite;
      int total;
      int group;
      int seconds;
      int empty;
      final Map<UUID, Integer> deaths = new HashMap<>();

      Fight(Site site) {
         this.site = site;
      }
   }

   private record Corpse(UUID owner, int site, long due) {
   }

   private record Remount(UUID rider, UUID mount, long due) {
   }

   static final Map<Integer, Fight> FIGHTS = new HashMap<>();
   /** The camp whose radius each hunter is in, as of the last look. */
   static final Map<UUID, Integer> INSIDE = new HashMap<>();
   private static final List<Corpse> CORPSES = new ArrayList<>();
   private static final List<Remount> REMOUNTS = new ArrayList<>();
   private static long ticks;

   private Camps() {
   }

   // ---------------------------------------------------------------- where the camps are

   public static List<Site> sites() {
      if (sites == null) {
         sites = read();
      }
      return sites;
   }

   private static List<Site> read() {
      if (ModList.get() == null || !ModList.get().isLoaded("hollow_crown")) {
         return List.of();
      }
      try {
         Class<?> camps = Class.forName("com.hollowcrown.Camps");
         List<?> all = (List<?>)camps.getField("ALL").get(null);
         List<Site> out = new ArrayList<>();
         for (Object camp : all) {
            Class<?> k = camp.getClass();
            out.add(new Site(out.size(), (String)k.getMethod("name").invoke(camp), (int)k.getMethod("x").invoke(camp), (int)k.getMethod("y").invoke(camp),
               (int)k.getMethod("z").invoke(camp), (boolean)k.getMethod("edge").invoke(camp), (int)k.getMethod("route").invoke(camp)));
         }
         LOG.info("[solo_leveling] {} Hollow Crown camps read", out.size());
         return List.copyOf(out);
      } catch (ReflectiveOperationException | RuntimeException e) {
         LOG.warn("Hollow Crown camps could not be read, so there are none: {}", e.toString());
         return List.of();
      }
   }

   public static Site site(int index) {
      List<Site> all = sites();
      return index >= 0 && index < all.size() ? all.get(index) : null;
   }

   /** The camp of this name, or null. */
   static Site named(String name) {
      for (Site site : sites()) {
         if (site.name.equals(name)) {
            return site;
         }
      }
      return null;
   }

   /** The nearest camp within {@code reach} blocks (across the ground), or null. */
   public static Site near(double x, double z, double reach) {
      Site best = null;
      double bestD = reach;
      for (Site site : sites()) {
         if (Math.abs(x - site.x) > reach || Math.abs(z - site.z) > reach) {
            continue;
         }
         double d = site.distanceTo(x, z);
         if (d <= bestD) {
            best = site;
            bestD = d;
         }
      }
      return best;
   }

   static boolean inside(Entity entity, Site site) {
      return entity.level().dimension() == Level.OVERWORLD && site.distanceTo(entity.getX(), entity.getZ()) <= RADIUS;
   }

   /**
    * Garrison size by how far in the camp stands: about 8 at the edge, 20 at the palace gates (8 and 20 locked; the steps
    * between are placeholders). Hollow Crown names 9 guards' places at an edge camp and 13 at a foot camp: these and the elite.
    */
   public static int garrison(String name) {
      if (name.endsWith("-edge")) {
         return 8;
      }
      if (name.endsWith("-foot")) {
         return 12;
      }
      if (name.endsWith("-mouth")) {
         return 18;
      }
      return name.endsWith("-gate") ? 20 : 10;
   }

   /** The land's level at a camp. */
   public static int landLevel(Site site) {
      return Rings.zoneLevel(site.fromCentre());
   }

   /** The family a camp's region leans to: Royal Pass undead, Frost frost, Ember flame, Verdant forest (placeholder pairing). */
   static Families.Family themed(int route) {
      return switch (route) {
         case 0 -> Families.Family.UNDEAD;
         case 1 -> Families.Family.FROST;
         case 2 -> Families.Family.FLAME;
         case 3 -> Families.Family.FOREST;
         default -> null;
      };
   }

   // ---------------------------------------------------------------- saved with the world

   /**
    * The camps by their place in the list up to Solo Leveling 2.37.0, when there were 28 and they were saved by that number.
    * Only to read such a world: -waste and -mid are gone, and the rest have other numbers now.
    */
   private static final String[] OLD_ORDER = {
      "pass-edge", "pass-frost-edge", "pass-waste", "pass-foot", "pass-mid", "pass-mouth", "pass-gate",
      "frost-edge", "frost-ember-edge", "frost-waste", "frost-foot", "frost-mid", "frost-mouth", "frost-gate",
      "ember-edge", "ember-verdant-edge", "ember-waste", "ember-foot", "ember-mid", "ember-mouth", "ember-gate",
      "verdant-edge", "verdant-pass-edge", "verdant-waste", "verdant-foot", "verdant-mid", "verdant-mouth", "verdant-gate"
   };

   /**
    * Each camp's state, and the blocks players have placed in secured camps. By index while the game runs, by name in the
    * file, so that a change in Hollow Crown's list never gives one camp's state to another.
    */
   static final class Store extends SavedData {
      static final SavedData.Factory<Store> TYPE = new SavedData.Factory<>(Store::new, (tag, registries) -> load(tag));
      final Map<Integer, CompoundTag> camps = new HashMap<>();
      final Map<Integer, Set<Long>> placed = new HashMap<>();
      /** What the file holds for camps this game does not have (gone, or Hollow Crown is missing): kept and written back as it was. */
      final Map<String, CompoundTag> unknown = new HashMap<>();

      CompoundTag camp(int index) {
         return this.camps.computeIfAbsent(index, i -> new CompoundTag());
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         this.unknown.forEach((name, c) -> tag.put(name, c.copy()));
         Set<Integer> all = new HashSet<>(this.camps.keySet());
         all.addAll(this.placed.keySet());
         for (int index : all) {
            Site site = site(index);
            if (site == null) {
               continue;
            }
            CompoundTag c = this.camps.getOrDefault(index, new CompoundTag()).copy();
            Set<Long> blocks = this.placed.get(index);
            if (blocks != null && !blocks.isEmpty()) {
               c.putLongArray("placed", blocks.stream().mapToLong(Long::longValue).toArray());
            }
            tag.put(site.name, c);
         }
         return tag;
      }

      static Store load(CompoundTag tag) {
         Store store = new Store();
         for (String key : tag.getAllKeys()) {
            CompoundTag c = tag.getCompound(key).copy();
            String name = key;
            if (key.matches("\\d{1,9}")) { // a world from before 20 camps
               int old = Integer.parseInt(key);
               if (old >= OLD_ORDER.length) {
                  continue;
               }
               name = OLD_ORDER[old];
            }
            Site site = named(name);
            if (site == null) {
               store.unknown.put(name, c);
               continue;
            }
            int index = site.index;
            Set<Long> blocks = new HashSet<>();
            for (long pos : c.getLongArray("placed")) {
               blocks.add(pos);
            }
            c.remove("placed");
            store.camps.put(index, c);
            if (!blocks.isEmpty()) {
               store.placed.put(index, blocks);
            }
         }
         return store;
      }
   }

   static Store store(ServerLevel level) {
      return level.getServer().overworld().getDataStorage().computeIfAbsent(Store.TYPE, "solo_leveling_camps");
   }

   public static boolean secured(ServerLevel level, Site site) {
      return store(level).camp(site.index).getBoolean("s");
   }

   static boolean secured(Store store, Site site) {
      return store.camp(site.index).getBoolean("s");
   }

   /** Marks a camp secured or held again (the operators' command and the self-test). */
   static void setSecured(ServerLevel level, Site site, boolean secured) {
      Store store = store(level);
      CompoundTag c = store.camp(site.index);
      c.putBoolean("s", secured);
      if (!secured) {
         // held again: a new elite and family, and the players' own blocks stay but are no longer theirs to break
         c.remove("f");
         c.remove("e");
      }
      store.setDirty();
   }

   /** The camp's family, or null when not rolled yet or when no family has monsters in this game. */
   public static Families.Family family(ServerLevel level, Site site) {
      return Families.Family.at(store(level).camp(site.index).getInt("f"));
   }

   static EntityType<?> eliteType(ServerLevel level, Site site) {
      ResourceLocation id = ResourceLocation.tryParse(store(level).camp(site.index).getString("e"));
      return id != null && BuiltInRegistries.ENTITY_TYPE.containsKey(id) ? BuiltInRegistries.ENTITY_TYPE.get(id) : EntityType.ZOMBIE;
   }

   /** Rolls the camp's family and elite once; they stay until the camp is cleared, so a party can scout it and come back. */
   static void roll(ServerLevel level, Site site) {
      Store store = store(level);
      CompoundTag c = store.camp(site.index);
      if (c.contains("f")) {
         return;
      }
      RandomSource random = level.getRandom();
      Families.Family family = pickFamily(site.route, random.nextFloat(), random);
      c.putInt("f", family == null ? -1 : family.ordinal() + 1);
      c.putString("e", BuiltInRegistries.ENTITY_TYPE.getKey(pickElite(family, random)).toString());
      store.setDirty();
   }

   static Families.Family pickFamily(int route, float roll, RandomSource random) {
      Families.Family theme = themed(route);
      if (theme != null && roll < THEMED && !Families.pool(theme).isEmpty()) {
         return theme;
      }
      List<Families.Family> open = new ArrayList<>();
      for (Families.Family family : Families.Family.values()) {
         if (!Families.pool(family).isEmpty()) {
            open.add(family);
         }
      }
      return open.isEmpty() ? null : open.get(random.nextInt(open.size()));
   }

   /** The elite: one of the strongest third of the family's monsters by base health. */
   static EntityType<?> pickElite(Families.Family family, RandomSource random) {
      List<EntityType<?>> pool = family == null ? new ArrayList<>() : new ArrayList<>(Families.pool(family));
      if (pool.isEmpty()) {
         return EntityType.ZOMBIE;
      }
      pool.sort(Comparator.comparingDouble(Camps::baseHealth).reversed());
      return pool.get(random.nextInt(Math.max(1, pool.size() / 3)));
   }

   @SuppressWarnings("unchecked")
   static double baseHealth(EntityType<?> type) {
      try {
         if (DefaultAttributes.hasSupplier(type)) {
            return DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>)type).getBaseValue(Attributes.MAX_HEALTH);
         }
      } catch (RuntimeException e) {
         // a mob with no attributes of its own
      }
      return 20.0;
   }

   /** What the camp's question carries in its second number: family (1 to 8), land level, garrison size. */
   public static int pack(Families.Family family, int land, int garrison) {
      return (family == null ? 0 : family.ordinal() + 1) | Math.clamp(land, 0, 1023) << 4 | Math.clamp(garrison, 0, 255) << 16;
   }

   public static int packedFamily(int b) {
      return b & 15;
   }

   public static int packedLand(int b) {
      return b >> 4 & 1023;
   }

   public static int packedGarrison(int b) {
      return b >> 16 & 255;
   }

   // ---------------------------------------------------------------- the fight

   /** A hunter has come within the radius of a held camp: the System asks whether to clear it. */
   static void ask(ServerLevel level, ServerPlayer player, Site site) {
      roll(level, site);
      // a built camp shows whose it is: the family's banners, trophies and fire
      look(BUILD_DRESS, level, site.index, family(level, site) == null ? "" : family(level, site).id());
      Party.prompt(player, PROMPT_CAMP, Party.CAMP, site.index, pack(family(level, site), landLevel(site), garrison(site.name)), PROMPT_TICKS, site.name,
         (who, yes) -> {
            if (yes && who != null) {
               accept(level, who, site);
            }
         });
   }

   /** Yes to the question: a ready check for the party, then the garrison rises. */
   static void accept(ServerLevel level, ServerPlayer player, Site site) {
      if (!inside(player, site) || secured(level, site) || FIGHTS.containsKey(site.index)) {
         return;
      }
      // a member of a party asks its leader first (owner, 2026-12-26)
      Party.approve(player, Party.CAMP, landLevel(site), site.name,
         () -> player.isAlive() && inside(player, site) && !secured(level, site) && !FIGHTS.containsKey(site.index),
         by -> Party.readyCheck(player, by == null ? null : by.getUUID(), Party.CAMP, site.index, 0, () -> begin(level, site, player), () -> {
         }));
   }

   /** Raises the elite and its garrison and starts the fight. False if the camp is secured or already being fought. */
   static boolean begin(ServerLevel level, Site site, ServerPlayer opener) {
      if (secured(level, site) || FIGHTS.containsKey(site.index)) {
         return false;
      }
      roll(level, site);
      Fight fight = new Fight(site);
      // in the table first: a garrison monster joining a camp with no fight is turned away
      FIGHTS.put(site.index, fight);
      Families.Family family = family(level, site);
      int land = landLevel(site);
      RandomSource random = level.getRandom();
      Mob elite = spawn(level, site, eliteType(level, site), 0, land + ELITE_LEVELS);
      if (elite != null) {
         AttributeInstance health = elite.getAttribute(Attributes.MAX_HEALTH);
         if (health != null) {
            health.removeModifier(ELITE_MODIFIER);
            health.addPermanentModifier(new AttributeModifier(ELITE_MODIFIER, ELITE_HEALTH - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
         }
         elite.setHealth(elite.getMaxHealth());
         elite.setCustomName(Component.translatable("camp.solo_leveling.elite", elite.getType().getDescription()).withColor(0xFFFFD866));
         elite.setCustomNameVisible(true);
         fight.elite = elite.getUUID();
         fight.mobs.add(elite.getUUID());
      }
      int count = garrison(site.name);
      for (int i = 1; i <= count; i++) {
         EntityType<?> type = family == null ? null : Families.pick(family, random);
         Mob mob = spawn(level, site, type == null ? EntityType.ZOMBIE : type, i, land);
         if (mob != null) {
            fight.mobs.add(mob.getUUID());
         }
      }
      fight.total = fight.mobs.size();
      for (ServerPlayer player : players.apply(level)) {
         if (inside(player, site)) {
            player.sendSystemMessage(Component.translatable("camp.solo_leveling.begun", title(site)));
         }
      }
      Party.Group group = opener == null ? null : Party.of(opener);
      if (group != null) {
         Party.engage(group);
         fight.group = group.id;
         Party.summon(opener, Party.CAMP, site.index, 0, member -> inside(member, site));
      }
      return true;
   }

   /** Hollow Crown's CampBuild, read by reflection like the camps: index 0 dress(level, camp, family), 1 secure(level, camp), 2 spots(camp). */
   private static final int BUILD_DRESS = 0, BUILD_SECURE = 1, BUILD_SPOTS = 2;
   private static java.lang.reflect.Method[] build;

   /** One of those methods, or null when Hollow Crown is absent or older than the method. */
   private static java.lang.reflect.Method build(int which) {
      if (build == null) {
         build = new java.lang.reflect.Method[3];
         if (ModList.get() != null && ModList.get().isLoaded("hollow_crown")) {
            try {
               Class<?> k = Class.forName("com.hollowcrown.CampBuild");
               build[BUILD_DRESS] = k.getMethod("dress", ServerLevel.class, int.class, String.class);
               build[BUILD_SECURE] = k.getMethod("secure", ServerLevel.class, int.class);
            } catch (ReflectiveOperationException | RuntimeException e) {
               LOG.warn("Hollow Crown's camp builds could not be read, so camps keep their plain look: {}", e.toString());
            }
            try {
               build[BUILD_SPOTS] = Class.forName("com.hollowcrown.CampBuild").getMethod("spots", int.class);
            } catch (ReflectiveOperationException | RuntimeException e) {
               LOG.info("[solo_leveling] This Hollow Crown names no places for its camps' guards: they stand in rings");
            }
         }
      }
      return build[which];
   }

   /** Calls the camp's look in Hollow Crown. False when Hollow Crown is absent or the camp has no build yet. */
   static boolean look(int which, Object... args) {
      java.lang.reflect.Method method = build(which);
      if (method == null) {
         return false;
      }
      try {
         return (boolean)method.invoke(null, args);
      } catch (ReflectiveOperationException | RuntimeException e) {
         LOG.warn("Hollow Crown's camp look failed: {}", e.toString());
         return false;
      }
   }

   /** Each camp's own places for its guards (x, z, the elite's first), asked of Hollow Crown once; empty for a camp without. */
   private static final Map<Integer, double[][]> PLACES = new HashMap<>();
   /** Who is asked. The self-test sets its own. */
   static java.util.function.IntFunction<double[][]> placesOf = Camps::readPlaces;

   private static double[][] readPlaces(int index) {
      java.lang.reflect.Method method = build(BUILD_SPOTS);
      if (method == null) {
         return null;
      }
      try {
         return (double[][])method.invoke(null, index);
      } catch (ReflectiveOperationException | RuntimeException e) {
         LOG.warn("Hollow Crown's places for the guards of camp {} could not be read, so they stand in rings: {}", index, e.toString());
         return null;
      }
   }

   static double[][] places(Site site) {
      return PLACES.computeIfAbsent(site.index, index -> {
         double[][] places = placesOf.apply(index);
         if (places == null) {
            return new double[0][];
         }
         for (double[] at : places) {
            if (at == null || at.length < 2 || !(site.distanceTo(at[0], at[1]) <= RADIUS)) {
               LOG.warn("Camp {} names a guard's place that is not in it, so its guards stand in rings", site.name);
               return new double[0][];
            }
         }
         return places;
      });
   }

   /**
    * Where the i-th monster is put: its spot, or another of the garrison's ring spots (all within 12 blocks of the post) on
    * open ground where the whole of this monster is clear of every block. If there is none, the first on open ground, clear or
    * not, so that no camp ever has fewer monsters. Looks at no chunk that is not loaded once it has a spot to fall back on.
    */
   static double[] stand(ServerLevel level, Site site, Mob mob, int i) {
      double[] plain = null;
      // a guard whose own place does not take it looks along the rings, not at the other guards' places
      int own = i < places(site).length ? 1 : 0;
      for (int k = 0; k < 64 + own; k++) {
         double[] at = k < own ? spot(site, i) : ring(site, i + (k - own) * 7);
         int x = (int)Math.floor(at[0]);
         int z = (int)Math.floor(at[1]);
         if (plain != null && !level.hasChunk(x >> 4, z >> 4)) {
            continue;
         }
         int y = Spire.surface(level, x, z);
         boolean open = y <= site.y + 2;
         if (plain == null && (open || k == 7)) {
            plain = new double[] {at[0], y, at[1]};
         }
         if (open && !level.getBlockCollisions(mob, mob.getDimensions(mob.getPose()).makeBoundingBox(at[0], y, at[1])).iterator().hasNext()) {
            return new double[] {at[0], y, at[1]};
         }
      }
      return plain;
   }

   /** Where the i-th monster stands: at the camp's own i-th place, or on the rings when it names none or fewer. */
   static double[] spot(Site site, int i) {
      double[][] places = places(site);
      return i < places.length ? places[i] : ring(site, i);
   }

   /** The elite near the post, the garrison in rings round it. */
   static double[] ring(Site site, int i) {
      double angle = i * 2.39996;
      double r = i == 0 ? 3.0 : 6.0 + i % 4 * 2.0;
      return new double[] {site.x + 0.5 + Math.cos(angle) * r, site.z + 0.5 + Math.sin(angle) * r};
   }

   private static Mob spawn(ServerLevel level, Site site, EntityType<?> type, int i, int mobLevel) {
      Entity entity = type.create(level);
      if (!(entity instanceof Mob mob)) {
         if (entity != null) {
            entity.discard();
         }
         return null;
      }
      double[] at = stand(level, site, mob, i);
      mob.moveTo(at[0], at[1], at[2], level.getRandom().nextFloat() * 360.0F, 0.0F);
      mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
      mob.setPersistenceRequired();
      mob.getPersistentData().putInt(TAG, site.index + 1);
      if (!level.addFreshEntity(mob)) {
         return null;
      }
      // difficulty is fixed per camp, not scaled to whoever is near
      Mobs.setLevel(mob, mobLevel);
      return mob;
   }

   /** The garrison monster's camp, or null for any other creature. */
   static Site campOf(Entity entity) {
      int tag = entity.getPersistentData().getInt(TAG);
      return tag > 0 ? site(tag - 1) : null;
   }

   private static void upkeep(ServerLevel level, Fight fight, List<ServerPlayer> here) {
      fight.seconds++;
      Site site = fight.site;
      List<ServerPlayer> fighting = new ArrayList<>();
      for (ServerPlayer player : here) {
         if (player.isAlive() && !player.isSpectator() && inside(player, site)) {
            fighting.add(player);
         }
      }
      if (fighting.isEmpty()) {
         if (++fight.empty >= FLEE_SECONDS) {
            end(level, fight, false);
         }
         return;
      }
      fight.empty = 0;
      for (Iterator<UUID> it = fight.mobs.iterator(); it.hasNext();) {
         Entity entity = level.getEntity(it.next());
         if (entity == null || !entity.isAlive()) {
            it.remove();
            continue;
         }
         if (entity instanceof Mob mob) {
            if (fight.seconds >= GLOW_SECONDS) {
               mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, false, false));
            }
            // one that strays out of the radius or sticks in a wall is brought back
            if (site.distanceTo(mob.getX(), mob.getZ()) > RADIUS || mob.isInWall()) {
               double[] at = stand(level, site, mob, level.getRandom().nextInt(12) + 1);
               mob.teleportTo(at[0], at[1], at[2]);
            }
         }
      }
      if (fight.mobs.isEmpty()) {
         secure(level, fight, fighting);
         return;
      }
      for (ServerPlayer player : fighting) {
         hud(player, fight);
      }
   }

   /** Everything is dead: the camp is secured, for good and for everyone. */
   private static void secure(ServerLevel level, Fight fight, List<ServerPlayer> fighting) {
      FIGHTS.remove(fight.site.index);
      Site site = fight.site;
      setSecured(level, site, true);
      // a built camp lights its waygate and its own fire; a placeholder camp lights a fire beside its post
      if (!look(BUILD_SECURE, level, site.index)) {
         BlockPos fire = new BlockPos(site.x + 2, site.y + 1, site.z);
         if (level.getBlockState(fire).isAir()) {
            level.setBlock(fire, Blocks.CAMPFIRE.defaultBlockState(), 3);
         }
      }
      for (ServerPlayer player : fighting) {
         hud(player, null);
         PacketDistributor.sendToPlayer(player, new Net.SystemMessage(Net.SystemMessage.CAMP_SECURED, site.index, 0));
         Guide.campSecured(player);
      }
      Party.Group group = Party.byId(fight.group);
      if (fight.group != 0 && group != null) {
         Party.release(group);
         // hunters brought here by the summon stay at the camp they won; where they came from is forgotten
         for (ServerPlayer member : Party.online(group)) {
            Sys.data(member).num("summon.set", 0);
         }
      }
      LOG.info("[solo_leveling] Camp {} secured", site.name);
   }

   /** Everyone has gone: the garrison is taken away and the camp waits, with the same elite and family. */
   static void end(ServerLevel level, Fight fight, boolean quiet) {
      FIGHTS.remove(fight.site.index);
      for (UUID id : fight.mobs) {
         Entity entity = level.getEntity(id);
         if (entity != null) {
            entity.discard();
         }
      }
      Party.Group group = Party.byId(fight.group);
      if (fight.group != 0 && group != null) {
         Party.release(group);
         for (ServerPlayer member : Party.online(group)) {
            Party.sendBack(member);
         }
      }
      if (!quiet) {
         for (ServerPlayer player : players.apply(level)) {
            if (player.level() == level && fight.site.distanceTo(player.getX(), player.getZ()) <= RADIUS * 3) {
               player.sendSystemMessage(Component.translatable("camp.solo_leveling.reset", title(fight.site)));
            }
         }
      }
   }

   /** The tracker on the HUD: kept in the hunter's data, which their client already gets. Null clears it. */
   static void hud(ServerPlayer player, Fight fight) {
      PlayerData data = Sys.data(player);
      if (fight == null) {
         if (data.num("camp.hud") != 0) {
            for (String key : new String[] {"camp.hud", "camp.left", "camp.total", "camp.elite", "camp.time", "camp.name"}) {
               data.extra.remove(key);
            }
            player.syncData(SoloLeveling.DATA);
         }
         return;
      }
      boolean eliteUp = fight.elite != null && fight.mobs.contains(fight.elite);
      boolean changed = data.num("camp.hud") != fight.site.index + 1 || data.num("camp.left") != fight.mobs.size() || data.num("camp.elite") != (eliteUp ? 1 : 0);
      data.num("camp.hud", fight.site.index + 1);
      data.num("camp.left", fight.mobs.size());
      data.num("camp.total", fight.total);
      data.num("camp.elite", eliteUp ? 1 : 0);
      data.num("camp.time", fight.seconds);
      data.extra.putString("camp.name", fight.site.name);
      // the clock is drawn from the seconds; a resend every five keeps it close without sending every second
      if (changed || fight.seconds % 5 == 0) {
         player.syncData(SoloLeveling.DATA);
      }
   }

   public static Component title(Site site) {
      return title(site.name);
   }

   /** "pass-mouth" reads "Pass Mouth"; a language file may give the camp a proper name. */
   public static Component title(String name) {
      StringBuilder words = new StringBuilder();
      for (String part : name.split("-")) {
         if (!part.isEmpty()) {
            if (!words.isEmpty()) {
               words.append(' ');
            }
            words.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
         }
      }
      return Component.translatableWithFallback("camp.solo_leveling." + name, words + " Camp");
   }

   // ---------------------------------------------------------------- each second

   /** Watches who comes near which camp, keeps the fights going, turns monsters away from secured camps. */
   static void tick(ServerLevel level) {
      if (sites().isEmpty()) {
         return;
      }
      List<ServerPlayer> here = new ArrayList<>();
      for (ServerPlayer player : players.apply(level)) {
         if (player.level() == level) {
            here.add(player);
         }
      }
      for (ServerPlayer player : here) {
         approach(level, player);
      }
      for (Fight fight : List.copyOf(FIGHTS.values())) {
         upkeep(level, fight, here);
      }
      Store store = store(level);
      for (Site site : sites()) {
         if (!secured(store, site)) {
            continue;
         }
         boolean watched = false;
         for (ServerPlayer player : here) {
            watched |= site.distanceTo(player.getX(), player.getZ()) <= RADIUS + 32;
         }
         if (watched) {
            turnAway(level, site);
         }
      }
      moveCorpses(level);
   }

   /** Whether all the land a camp is built on is loaded, without waiting for it. */
   private static boolean standing(ServerLevel level, Site site) {
      for (int x = site.x - REACH >> 4; x <= site.x + REACH >> 4; x++) {
         for (int z = site.z - REACH >> 4; z <= site.z + REACH >> 4; z++) {
            if (!level.getChunkSource().hasChunk(x, z)) {
               return false;
            }
         }
      }
      return true;
   }

   private static void approach(ServerLevel level, ServerPlayer player) {
      if (!player.isAlive() || player.isSpectator()) {
         return;
      }
      UUID id = player.getUUID();
      Site site = near(player.getX(), player.getZ(), RADIUS);
      Integer was = INSIDE.get(id);
      if (site == null) {
         if (was != null) {
            INSIDE.remove(id);
            hud(player, null);
         }
         return;
      }
      if (was != null && was == site.index) {
         return;
      }
      if (!secured(level, site) && !FIGHTS.containsKey(site.index) && !standing(level, site)) {
         return; // asked a moment later: dressing a camp that is not there yet held the whole game for 4 s (quality check, 2026-12-24)
      }
      INSIDE.put(id, site.index);
      if (secured(level, site)) {
         player.displayClientMessage(Component.translatable("camp.solo_leveling.safe", title(site)), true);
      } else if (FIGHTS.containsKey(site.index)) {
         player.displayClientMessage(Component.translatable("camp.solo_leveling.joining", title(site)), true);
      } else {
         ask(level, player, site);
      }
   }

   /** Monsters do not stay in a secured camp: they lose their target and are walked, or put, back over its edge. */
   static void turnAway(ServerLevel level, Site site) {
      AABB box = new AABB(site.x - RADIUS, site.y - 32, site.z - RADIUS, site.x + RADIUS + 1, site.y + 48, site.z + RADIUS + 1);
      for (Mob mob : level.getEntitiesOfClass(Mob.class, box, mob -> mob instanceof Enemy && campOf(mob) == null)) {
         double d = site.distanceTo(mob.getX(), mob.getZ());
         if (d > RADIUS) {
            continue;
         }
         mob.setTarget(null);
         double dx = d < 0.01 ? 1.0 : (mob.getX() - site.x - 0.5) / d;
         double dz = d < 0.01 ? 0.0 : (mob.getZ() - site.z - 0.5) / d;
         double ox = site.x + 0.5 + dx * (RADIUS + 6);
         double oz = site.z + 0.5 + dz * (RADIUS + 6);
         if (d < RADIUS / 2.0) {
            // deep inside (risen from the ground, or carried in): put out at the edge
            mob.teleportTo(ox, Spire.surface(level, (int)Math.floor(ox), (int)Math.floor(oz)), oz);
         } else {
            mob.getNavigation().moveTo(ox, mob.getY(), oz, 1.2);
         }
      }
   }

   // ---------------------------------------------------------------- travel

   /** The secured-or-not camp whose post this hunter stands at, or null. */
   static Site at(Entity entity) {
      if (entity.level().dimension() != Level.OVERWORLD) {
         return null;
      }
      Site site = near(entity.getX(), entity.getZ(), AT_CAMP);
      return site != null && Math.abs(entity.getY() - site.y) <= 10 ? site : null;
   }

   /** The first held camp further in along the same route, or null (the camps between two entrances have no route). */
   static Site nextHeld(Store store, Site from) {
      if (from.route < 0) {
         return null;
      }
      Site best = null;
      for (Site site : sites()) {
         if (site.route == from.route && !site.edge && site.fromCentre() < from.fromCentre() - 1.0 && !secured(store, site)
            && (best == null || site.fromCentre() > best.fromCentre())) {
            best = site;
         }
      }
      return best;
   }

   /** How a camp shows on the map opened at {@code from}: which may be chosen, and which arrive at a fight. */
   static int flags(Store store, Site from, Site to, boolean earned) {
      boolean safe = secured(store, to);
      int flags = (safe ? F_SECURED : 0) | (to.edge ? F_EDGE : 0) | (from != null && to.index == from.index ? F_HERE : 0);
      if (from == null || to.index == from.index) {
         return flags;
      }
      if (safe) {
         return flags | F_CHOOSE;
      }
      // a held camp: any edge camp once the fog has lifted, or the next one in along the route, arriving at its safe radius
      if (to.edge && earned || to == nextHeld(store, from)) {
         return flags | F_CHOOSE | F_HOSTILE;
      }
      return flags;
   }

   private static List<Net.CampMap.Entry> entries(Store store, Site from, boolean earned, Set<Integer> respawn) {
      List<Net.CampMap.Entry> list = new ArrayList<>();
      for (Site site : sites()) {
         int flags = respawn == null ? flags(store, from, site, earned) : (secured(store, site) ? F_SECURED : 0) | (site.edge ? F_EDGE : 0) | (respawn.contains(site.index) ? F_CHOOSE : 0);
         list.add(new Net.CampMap.Entry(site.index, site.name, site.x, site.z, flags));
      }
      return list;
   }

   static boolean openMap(ServerPlayer player, Site site) {
      ServerLevel level = player.serverLevel();
      if (!secured(level, site)) {
         player.displayClientMessage(Component.translatable("camp.solo_leveling.held", title(site)), true);
         return false;
      }
      PacketDistributor.sendToPlayer(player, new Net.CampMap(MAP_TRAVEL, site.index, site.x, site.z, entries(store(level), site, Mistward.earned(Sys.data(player)), null)));
      return true;
   }

   /** Where a hunter arrives: beside the post of a secured camp, or at the edge of a held camp's radius facing it. */
   static double[] arrival(ServerLevel level, Site to, Site from) {
      double px;
      double pz;
      if (from == null) {
         px = to.x + 2.5;
         pz = to.z + 1.5;
      } else {
         double dx = from.x - to.x;
         double dz = from.z - to.z;
         double d = Math.sqrt(dx * dx + dz * dz);
         if (d < 1.0) {
            dx = to.x;
            dz = to.z;
            d = Math.max(1.0, Math.sqrt(dx * dx + dz * dz));
         }
         px = to.x + 0.5 + dx / d * (RADIUS + 4);
         pz = to.z + 0.5 + dz / d * (RADIUS + 4);
      }
      int y = Spire.surface(level, (int)Math.floor(px), (int)Math.floor(pz));
      float yaw = (float)Math.toDegrees(Math.atan2(-(to.x + 0.5 - px), to.z + 0.5 - pz));
      return new double[] {px, y, pz, yaw};
   }

   /** The camp map's choice. Checked again here: the hunter must stand at a secured camp and the camp must be open to them. */
   static boolean travel(ServerPlayer player, int index) {
      ServerLevel level = player.serverLevel();
      Site from = at(player);
      Site to = site(index);
      if (!player.isAlive() || from == null || to == null || !secured(level, from) || FIGHTS.containsKey(to.index) && !secured(level, to)) {
         return false;
      }
      Store store = store(level);
      int flags = flags(store, from, to, Mistward.earned(Sys.data(player)));
      if ((flags & F_CHOOSE) == 0) {
         return false;
      }
      move(player, level, arrival(level, to, (flags & F_HOSTILE) != 0 ? from : null));
      player.displayClientMessage(Component.translatable((flags & F_HOSTILE) != 0 ? "camp.solo_leveling.arrive.held" : "camp.solo_leveling.arrive", title(to)), true);
      return true;
   }

   /** The nearest spot to an arrival point where this mount stands clear of every block, on ground near the same height; the point itself if there is none. */
   static double[] room(ServerLevel level, Entity mount, double[] to) {
      for (int r = 0; r <= 8; r++) {
         for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
               if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                  continue;
               }
               double x = Math.floor(to[0]) + dx + 0.5;
               double z = Math.floor(to[2]) + dz + 0.5;
               int y = Spire.surface(level, (int)Math.floor(x), (int)Math.floor(z));
               if (Math.abs(y - to[1]) > 3.0) {
                  continue;
               }
               AABB box = mount.getDimensions(mount.getPose()).makeBoundingBox(x, y, z).inflate(0.4, 0.0, 0.4).expandTowards(0.0, 1.0, 0.0);
               if (level.noCollision(mount, box) && !level.containsAnyLiquid(box)) {
                  return new double[] {x, y, z, to[3]};
               }
            }
         }
      }
      return to;
   }

   /** Moves a hunter, and the mount they ride: it is put beside them and they are back in the saddle a moment later. */
   static void move(ServerPlayer player, ServerLevel level, double[] to) {
      Entity mount = player.getVehicle();
      if (mount != null && mount.level() == level) {
         // a mount is wider than a hunter: beside a camp's pillar it stood in the stone and died of it (QC 2026-12-21)
         to = room(level, mount, to);
         player.stopRiding();
         mount.teleportTo(to[0], to[1], to[2]);
         REMOUNTS.add(new Remount(player.getUUID(), mount.getUUID(), ticks + 2));
      }
      mover.move(player, level, to[0], to[1], to[2], (float)to[3]);
   }

   // ---------------------------------------------------------------- death

   /**
   * Where a hunter who died here may rise: every secured camp, nearest first. From outside the region only the edge
   * camps, and only for a hunter whose fog has lifted (nothing else carries a hunter in). The hunter's own spawn point is
   * always offered besides, by the screen.
   */
   static List<Site> respawnOptions(Store store, boolean inside, boolean earned, double x, double z) {
      List<Site> list = new ArrayList<>();
      for (Site site : sites()) {
         if (secured(store, site) && (inside || site.edge && earned)) {
            list.add(site);
         }
      }
      list.sort(Comparator.comparingDouble(site -> site.distanceTo(x, z)));
      return list;
   }

   /** On death: tells the client which camps to offer, and keeps the list to check the answer against. */
   static List<Site> offer(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      ServerLevel overworld = player.getServer().overworld();
      boolean inside = Party.inCrown(player.level(), player.getX(), player.getZ());
      List<Site> options = sites().isEmpty() ? List.of() : respawnOptions(store(overworld), inside, Mistward.earned(data), player.getX(), player.getZ());
      data.num("camp.respawn", 0);
      if (options.isEmpty()) {
         data.extra.remove("camp.offered");
         return options;
      }
      data.extra.putIntArray("camp.offered", options.stream().mapToInt(Site::index).toArray());
      Set<Integer> chosen = new HashSet<>();
      for (Site site : options) {
         chosen.add(site.index);
      }
      PacketDistributor.sendToPlayer(player, new Net.CampMap(MAP_RESPAWN, -1, player.getBlockX(), player.getBlockZ(), entries(store(overworld), null, false, chosen)));
      return options;
   }

   /** The respawn screen's choice: a camp offered at death, or -1 for the hunter's own spawn point. */
   static boolean choose(ServerPlayer player, int index) {
      PlayerData data = Sys.data(player);
      if (player.isAlive()) {
         return false;
      }
      if (index < 0) {
         data.num("camp.respawn", 0);
         return true;
      }
      for (int offered : data.extra.getIntArray("camp.offered")) {
         if (offered == index) {
            data.num("camp.respawn", index + 1);
            return true;
         }
      }
      return false;
   }

   /** After the respawn: to the chosen camp, if it is still secured. */
   static boolean afterRespawn(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      int chosen = data.num("camp.respawn");
      data.extra.remove("camp.respawn");
      data.extra.remove("camp.offered");
      Site site = site(chosen - 1);
      if (site == null) {
         return false;
      }
      ServerLevel overworld = player.getServer().overworld();
      if (!secured(overworld, site)) {
         return false;
      }
      move(player, overworld, arrival(overworld, site, null));
      return true;
   }

   /** At a camp being cleared, a hunter's second death in the attempt sends their corpses to the edge of the radius. */
   static void deathInFight(ServerPlayer player) {
      for (Fight fight : FIGHTS.values()) {
         if (inside(player, fight.site)) {
            int deaths = fight.deaths.merge(player.getUUID(), 1, Integer::sum);
            if (deaths >= 2) {
               CORPSES.add(new Corpse(player.getUUID(), fight.site.index, ticks + 40));
            }
            return;
         }
      }
   }

   /** The Corpse mod's corpses, found by their type and asked whose they are; nothing happens without that mod. */
   private static void moveCorpses(ServerLevel level) {
      for (Iterator<Corpse> it = CORPSES.iterator(); it.hasNext();) {
         Corpse corpse = it.next();
         if (ticks < corpse.due()) {
            continue;
         }
         it.remove();
         Site site = site(corpse.site());
         if (site == null) {
            continue;
         }
         AABB box = new AABB(site.x - RADIUS - 8, site.y - 48, site.z - RADIUS - 8, site.x + RADIUS + 9, site.y + 64, site.z + RADIUS + 9);
         for (Entity entity : level.getEntities((Entity)null, box, e -> "corpse".equals(BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getNamespace()))) {
            if (corpse.owner().equals(owner(entity))) {
               double d = Math.max(0.01, site.distanceTo(entity.getX(), entity.getZ()));
               double ox = site.x + 0.5 + (entity.getX() - site.x - 0.5) / d * (RADIUS + 2);
               double oz = site.z + 0.5 + (entity.getZ() - site.z - 0.5) / d * (RADIUS + 2);
               entity.teleportTo(ox, Spire.surface(level, (int)Math.floor(ox), (int)Math.floor(oz)), oz);
            }
         }
      }
   }

   private static UUID owner(Entity corpse) {
      try {
         Object id = corpse.getClass().getMethod("getCorpseUUID").invoke(corpse);
         if (id instanceof java.util.Optional<?> optional) {
            id = optional.orElse(null);
         }
         return id instanceof UUID uuid ? uuid : null;
      } catch (ReflectiveOperationException | RuntimeException e) {
         return null;
      }
   }

   // ---------------------------------------------------------------- events

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      ticks++;
      ServerLevel overworld = event.getServer().overworld();
      if (!REMOUNTS.isEmpty()) {
         for (Iterator<Remount> it = REMOUNTS.iterator(); it.hasNext();) {
            Remount remount = it.next();
            if (ticks < remount.due()) {
               continue;
            }
            ServerPlayer rider = event.getServer().getPlayerList().getPlayer(remount.rider());
            Entity mount = rider == null ? null : rider.serverLevel().getEntity(remount.mount());
            // the mount may take a moment to be there after a long move: tried for three seconds, then given up
            boolean done = rider == null || !rider.isAlive() || rider.getVehicle() != null;
            if (!done && mount != null) {
               done = rider.startRiding(mount, true);
            }
            if (done || ticks > remount.due() + 60) {
               it.remove();
            }
         }
      }
      if (ticks % 20L == 0L) {
         tick(overworld);
      }
   }

   /** A garrison monster with no fight to belong to (the server restarted mid-fight) is not let back in. */
   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide() && event.getEntity() instanceof Mob mob && mob.getPersistentData().getInt(TAG) > 0
         && !FIGHTS.containsKey(mob.getPersistentData().getInt(TAG) - 1)) {
         event.setCanceled(true);
      }
   }

   /** Nothing spawns in a camp on its own: held camps are empty until their garrison is raised, secured ones stay empty. */
   @SubscribeEvent
   public static void onSpawnCheck(MobSpawnEvent.PositionCheck event) {
      double x = event.getX();
      double z = event.getZ();
      if (x * x + z * z > 3100.0 * 3100.0 || !(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
         return;
      }
      MobSpawnType reason = event.getSpawnType();
      if ((reason == MobSpawnType.NATURAL || reason == MobSpawnType.CHUNK_GENERATION || reason == MobSpawnType.REINFORCEMENT || reason == MobSpawnType.PATROL)
         && near(x, z, RADIUS) != null) {
         event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
      }
   }

   /** Monsters do not take up a hunter standing in a secured camp. */
   @SubscribeEvent
   public static void onTarget(LivingChangeTargetEvent event) {
      if (event.getNewAboutToBeSetTarget() instanceof ServerPlayer player && event.getEntity() instanceof Enemy && campOf(event.getEntity()) == null
         && player.level().dimension() == Level.OVERWORLD && player.getX() * player.getX() + player.getZ() * player.getZ() < 3100.0 * 3100.0) {
         Site site = near(player.getX(), player.getZ(), RADIUS);
         if (site != null && secured(player.serverLevel(), site)) {
            event.setCanceled(true);
         }
      }
   }

   /** The camp's post: at a secured camp it opens the camp map. */
   @SubscribeEvent
   public static void onUse(PlayerInteractEvent.RightClickBlock event) {
      if (event.getHand() != InteractionHand.MAIN_HAND || event.getLevel().dimension() != Level.OVERWORLD) {
         return;
      }
      BlockPos pos = event.getPos();
      Site site = near(pos.getX() + 0.5, pos.getZ() + 0.5, 1.5);
      if (site == null || pos.getY() <= site.y || pos.getY() > site.y + 5) {
         return;
      }
      event.setCanceled(true);
      event.setCancellationResult(InteractionResult.SUCCESS);
      if (event.getEntity() instanceof ServerPlayer player) {
         openMap(player, site);
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDeath(LivingDeathEvent event) {
      if (event.isCanceled() || !(event.getEntity() instanceof ServerPlayer player) || player instanceof net.neoforged.neoforge.common.util.FakePlayer) {
         return;
      }
      deathInFight(player);
      offer(player);
   }

   @SubscribeEvent
   public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         if (event.isEndConquered()) {
            Sys.data(player).extra.remove("camp.respawn");
            Sys.data(player).extra.remove("camp.offered");
         } else {
            afterRespawn(player);
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      INSIDE.remove(event.getEntity().getUUID());
   }

   /** Forgets every fight and who stood where (between worlds, and in the self-test). */
   static void reset() {
      FIGHTS.clear();
      INSIDE.clear();
      CORPSES.clear();
      REMOUNTS.clear();
      PLACES.clear();
   }

   @SubscribeEvent
   public static void onStarted(ServerStartedEvent event) {
      reset();
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      reset();
   }

   /** /camp list | secure <name> | reset <name>, for operators: to look at the network and set it up for a test. */
   static void commands(net.neoforged.neoforge.event.RegisterCommandsEvent event) {
      event.getDispatcher().register(net.minecraft.commands.Commands.literal("camp").requires(s -> s.hasPermission(2))
         .then(net.minecraft.commands.Commands.literal("list").executes(c -> {
            ServerLevel level = c.getSource().getServer().overworld();
            for (Site site : sites()) {
               boolean safe = secured(level, site);
               Families.Family family = family(level, site);
               c.getSource().sendSuccess(() -> Component.literal(site.name + "  " + site.x + " " + site.y + " " + site.z + "  "
                  + (safe ? "secured" : FIGHTS.containsKey(site.index) ? "fighting" : "held") + (family == null ? "" : "  " + family.id())), false);
            }
            return sites().size();
         }))
         .then(net.minecraft.commands.Commands.literal("secure").then(net.minecraft.commands.Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
            .executes(c -> named(c, true))))
         .then(net.minecraft.commands.Commands.literal("reset").then(net.minecraft.commands.Commands.argument("name", com.mojang.brigadier.arguments.StringArgumentType.word())
            .executes(c -> named(c, false))))
         // testing, by camp number (see /camp list): go puts the hunter at a camp, travel is the camp map's choice, choose is the respawn screen's, where logs
         .then(tested("go", (player, index) -> {
            Site site = site(index);
            if (site == null) {
               return false;
            }
            move(player, player.getServer().overworld(), arrival(player.getServer().overworld(), site, null));
            return true;
         })).then(tested("travel", Camps::travel)).then(tested("choose", Camps::choose)).then(tested("where", (player, index) -> {
            Site here = at(player);
            LOG.info("[solo_leveling] camp test: {} at {} {} {} in {}, camp {}, riding {}, alive {}", player.getGameProfile().getName(), player.getBlockX(), player.getBlockY(),
               player.getBlockZ(), player.level().dimension().location(), here == null ? "none" : here.name + " (" + here.index + (secured(player.getServer().overworld(), here) ? ", secured)" : ", held)"),
               player.getVehicle() == null ? "nothing" : player.getVehicle().getType().toShortString() + " (health " + (player.getVehicle() instanceof net.minecraft.world.entity.LivingEntity l ? l.getHealth() + "/" + l.getMaxHealth() : "-") + ")", player.isAlive());
            return true;
         })));
   }

   private static com.mojang.brigadier.builder.LiteralArgumentBuilder<net.minecraft.commands.CommandSourceStack> tested(String name,
      java.util.function.BiFunction<ServerPlayer, Integer, Boolean> what) {
      return net.minecraft.commands.Commands.literal(name).then(net.minecraft.commands.Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.player())
         .then(net.minecraft.commands.Commands.argument("camp", com.mojang.brigadier.arguments.IntegerArgumentType.integer(-1)).executes(c -> {
            ServerPlayer player = net.minecraft.commands.arguments.EntityArgument.getPlayer(c, "target");
            int index = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "camp");
            boolean ok = what.apply(player, index);
            LOG.info("[solo_leveling] camp test: {} {} {} -> {}", name, player.getGameProfile().getName(), index, ok);
            return ok ? 1 : 0;
         })));
   }

   private static int named(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c, boolean secure) {
      String name = com.mojang.brigadier.arguments.StringArgumentType.getString(c, "name");
      ServerLevel level = c.getSource().getServer().overworld();
      int done = 0;
      for (Site site : sites()) {
         if (name.equals("all") || site.name.equals(name)) {
            Fight fight = FIGHTS.get(site.index);
            if (fight != null) {
               end(level, fight, true);
            }
            setSecured(level, site, secure);
            done++;
         }
      }
      int count = done;
      c.getSource().sendSuccess(() -> Component.literal((secure ? "Secured " : "Reset ") + count + " camp(s)"), true);
      return done;
   }
}
