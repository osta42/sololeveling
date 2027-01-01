package com.huntercampaign.people;

import com.huntercampaign.Campaign;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * The people of the story who do not fight (docs/campaign/PEOPLE.md). Each is there once in a world, by name: making one who is
 * there already moves them. Scenes: {@link #make}, {@link #get}, {@link #town}, {@link #gather}, {@link #free}, and what
 * {@link Folk} can be told.
 */
public final class People {
   /**
    * work: the spot of their trade ("smithy" is town.smithy), at: what they do there, always: even when others walk about; habits: what they do when they
    * wait; home: which door; pace: 1 is a grown person's stroll; minds: goes in from the rain; freed: in the Pit until the town has them back.
    */
   public record Life(String work, Stance at, boolean always, int home, double pace, boolean minds, boolean child, boolean freed, Stance... habits) {
   }

   public static final DeferredHolder<EntityType<?>, EntityType<Folk>> FOLK = Campaign.TYPES.register("folk",
      () -> EntityType.Builder.of(Folk::new, MobCategory.MISC).sized(0.6F, 1.8F).eyeHeight(1.62F).clientTrackingRange(8).updateInterval(2).fireImmune().build("folk"));

   private static final Map<String, Life> LIVES = new LinkedHashMap<>();
   /** Who lives in another place than Threescore, and where: the beginning of its spots, "madder.". */
   private static final Map<String, String> ELSEWHERE = new HashMap<>();
   private static final Map<UUID, Long> HEARD = new HashMap<>();

   /** Another talk than folk_NAME when somebody is spoken to: by name, asked each time; null for the usual one. Side stories put theirs here. */
   public static final Map<String, java.util.function.Function<ServerPlayer, String>> TALKS = new java.util.concurrent.ConcurrentHashMap<>();

   /** Another life than the one of {@link #lives}, asked each time; null for the usual one: who has moved to another place, or has something else to do now. */
   public static final Map<String, java.util.function.Function<Folk, Life>> TURNS = new java.util.concurrent.ConcurrentHashMap<>();

   static {
      LIVES.put("osbert", new Life("bellpost", Stance.POLISH, true, 1, 0.85, false, false, false, Stance.HANDS_BACK, Stance.LOOK_UP));
      LIVES.put("marrit", new Life("smithy", Stance.HAMMER, true, 10, 1.1, false, false, true, Stance.ARMS_FOLDED, Stance.STAND));
      LIVES.put("greer", new Life("", Stance.STAND, false, 1, 1.15, false, false, true, Stance.HANDS_BACK, Stance.STAND));
      LIVES.put("ansel", new Life("home.2", Stance.GARDEN, false, 2, 0.85, true, false, false, Stance.STAND, Stance.HEAD_DOWN));
      LIVES.put("posy", new Life("founders", Stance.DRAW, false, 3, 1.35, true, true, false, Stance.COUNT, Stance.LOOK_UP, Stance.DRAW));
      LIVES.put("cook", new Life("inn", Stance.STIR, true, 4, 0.85, true, false, false, Stance.ARMS_FOLDED, Stance.STIR));
      folk(1, "", null, 5, 0.9, true, false, false, Stance.ARMS_FOLDED, Stance.LOOK_UP);
      folk(2, "", null, 5, 0.85, true, false, false, Stance.STAND, Stance.COUNT);
      folk(3, "", null, 6, 1.1, false, false, false, Stance.LEAN, Stance.STAND);
      folk(4, "", null, 6, 0.6, true, false, false, Stance.LEAN, Stance.SIT);
      folk(5, "", null, 3, 0.95, true, false, false, Stance.ARMS_FOLDED, Stance.HEAD_DOWN);
      folk(6, "", null, 7, 1.0, true, false, false, Stance.READ, Stance.HANDS_BACK);
      folk(7, "", null, 3, 1.5, true, true, false, Stance.COUNT, Stance.GROUND, Stance.WAVE);
      folk(8, "", null, 8, 1.15, true, true, false, Stance.GROUND, Stance.STAND);
      folk(9, "", null, 7, 0.95, false, false, false, Stance.LEAN, Stance.LOOK_UP);
      folk(10, "gate", Stance.STAND, true, 9, 1.0, false, false, false, Stance.STAND);
      folk(11, "", null, 8, 0.85, true, false, false, Stance.STAND, Stance.HEAD_DOWN);
      folk(12, "", null, 9, 0.8, false, false, false, Stance.LEAN, Stance.HEAD_DOWN);
      folk(13, "", null, 11, 0.9, false, false, true, Stance.ARMS_FOLDED, Stance.SIT);
      folk(14, "", null, 11, 1.05, false, false, true, Stance.STAND, Stance.ARMS_FOLDED);
      folk(15, "", null, 12, 0.95, true, false, true, Stance.COUNT, Stance.STAND);
      folk(16, "", null, 12, 1.05, true, false, true, Stance.ARMS_FOLDED, Stance.SIT);
      folk(17, "", null, 12, 1.05, true, false, true, Stance.SIT, Stance.ARMS_FOLDED);
      folk(18, "", null, 4, 1.05, true, false, true, Stance.HANDS_BACK, Stance.COUNT);
      folk(19, "", null, 10, 0.95, true, false, true, Stance.STAND, Stance.ARMS_FOLDED);
      folk(20, "", null, 5, 1.2, false, false, true, Stance.STAND, Stance.LOOK_UP);
      folk(21, "", null, 11, 1.4, false, true, true, Stance.GROUND, Stance.COUNT);
      folk(22, "", null, 4, 0.6, true, false, true, Stance.LEAN, Stance.SIT);
   }

   private static void folk(int n, String work, Stance at, int home, double pace, boolean minds, boolean child, boolean freed, Stance... habits) {
      folk(n, work, at, false, home, pace, minds, child, freed, habits);
   }

   private static void folk(int n, String work, Stance at, boolean always, int home, double pace, boolean minds, boolean child, boolean freed, Stance... habits) {
      LIVES.put("folk" + n, new Life(work, at, always, home, pace, minds, child, freed, habits));
   }

   private People() {
   }

   public static void init(IEventBus bus) {
      bus.addListener((EntityAttributeCreationEvent event) -> event.put(FOLK.get(), Folk.attributes().build()));
      NeoForge.EVENT_BUS.addListener(People::onJoin);
      NeoForge.EVENT_BUS.addListener(People::onCommands);
   }

   // ---------------------------------------------------------------- for scenes and places

   /**
    * This person, here, standing and waiting to be told what to do; whoever should simply live there is set free:
    * {@code People.make(level, "osbert", spot).free()}. Never a second one of the same name.
    */
   public static Folk make(ServerLevel level, String who, Spots.Spot spot) {
      if (!Look.ALL.containsKey(who)) {
         throw new IllegalArgumentException("nobody is called " + who);
      }
      Folk one = get(level, who);
      if (one == null) {
         Roll roll = Roll.of(level);
         one = new Folk(FOLK.get(), level);
         one.who(who);
         one.day.place = ELSEWHERE.getOrDefault(who, one.day.place);
         one.serial = roll.serials.merge(who, 1, Integer::sum);
         roll.ids.put(who, one.getUUID());
         roll.setDirty();
         one.moveTo(spot.at().x, spot.at().y, spot.at().z, spot.yaw(), 0.0F);
         one.anchor = spot.at();
         one.anchorYaw = spot.yaw();
         one.place(spot);
         level.addFreshEntity(one);
         return one;
      }
      one.anchor = spot.at();
      one.anchorYaw = spot.yaw();
      one.hide(false);
      one.place(spot);
      one.quiet(false);
      return one;
   }

   /** Them, if they are loaded; else null. */
   public static Folk get(ServerLevel level, String who) {
      UUID id = Roll.of(level).ids.get(who);
      return id != null && level.getEntity(id) instanceof Folk one && !one.isRemoved() ? one : null;
   }

   /** Somebody of a later chapter: how they spend their days, and where. Call it while the mod loads. */
   public static void lives(String who, String place, Life life) {
      LIVES.put(who, life);
      ELSEWHERE.put(who, place);
   }

   /**
    * Lives in Threescore from now on, whatever place they come from, by the life {@link #TURNS} says. Who is not there yet comes out of this door;
    * null when that would happen before a hunter's eyes, or the door is not built: ask again later.
    */
   public static Folk settles(ServerLevel level, String who, String door) {
      Folk one = get(level, who);
      if (one == null) {
         Spots.Spot at = first(level, door, "town.square");
         if (at == null || !level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(net.minecraft.core.BlockPos.containing(at.at()))) || seen(level, at.at())) {
            return null;
         }
         home(level, who);
         one = make(level, who, at);
      }
      one.day.place = "town.";
      one.free();
      return one;
   }

   /** For the tests: why somebody is not there. */
   public static String why(ServerLevel level, String who, String door) {
      Roll roll = Roll.of(level);
      Spots.Spot at = first(level, door, "town.square");
      return "number " + roll.serials.get(who) + ", away " + roll.away.contains(who) + ", id " + roll.ids.get(who) + ", door " + at + ", loaded " + level.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(net.minecraft.core.BlockPos.containing(at.at()))) + ", seen " + seen(level, at.at());
   }

   /** Everybody of Threescore, Greer too. */
   public static java.util.Set<String> residents() {
      return LIVES.keySet().stream().filter(who -> !ELSEWHERE.containsKey(who)).collect(java.util.stream.Collectors.toCollection(java.util.LinkedHashSet::new));
   }

   /**
    * Everybody who lives in Threescore now, each at their own day: the nine chimneys, and with freed also those back from the
    * Pit. Call it as often as you like (after building, after loading, after a chapter): who is there already is left alone.
    */
   public static List<Folk> town(ServerLevel level, boolean freed) {
      return town(level, freed, "town.");
   }

   static List<Folk> town(ServerLevel level, boolean freed, String place) {
      List<Folk> all = new ArrayList<>();
      Roll roll = Roll.of(level);
      LIVES.forEach((who, life) -> {
         if (who.equals("greer") || ELSEWHERE.containsKey(who) || life.freed && !freed || roll.away.contains(who)) {
            return;
         }
         Folk one = get(level, who);
         if (one == null) {
            Spots.Spot door = first(level, place + "home." + life.home, place + "home.1", place + "square");
            if (door == null) {
               return;
            }
            one = make(level, who, door);
            one.day.place = place;
            one.free();
         }
         all.add(one);
      });
      return all;
   }

   /** Gone from the town for good or for a while (the widow, after a choice); back: {@link #home}. */
   public static void leaves(ServerLevel level, String who) {
      Roll.of(level).away.add(who);
      Roll.of(level).setDirty();
      Folk one = get(level, who);
      if (one != null) {
         one.discard();
      }
   }

   public static void home(ServerLevel level, String who) {
      Roll.of(level).away.remove(who);
      Roll.of(level).setDirty();
   }

   /** An occasion: each of these goes to the next spot of that name ("town.table.") and holds this there, until {@link #free}. Returns who found a place. */
   public static List<Folk> gather(ServerLevel level, String spots, Stance stance, List<String> who) {
      List<Folk> come = new ArrayList<>();
      var places = Spots.under(level, spots).entrySet().stream().sorted(java.util.Comparator.comparingInt((Map.Entry<String, Spots.Spot> e) -> number(e.getKey())).thenComparing(Map.Entry::getKey)).toList();
      for (String name : who) {
         Folk one = get(level, name);
         if (one != null && come.size() < places.size()) {
            one.walk(places.get(come.size()).getValue()).hold(stance);
            come.add(one);
         }
      }
      return come;
   }

   /** Everybody back to their own day. */
   public static void free(ServerLevel level) {
      loaded(level).forEach(Folk::free);
   }

   /** All of them that are loaded. */
   public static List<Folk> loaded(ServerLevel level) {
      List<Folk> all = new ArrayList<>();
      for (UUID id : Roll.of(level).ids.values()) {
         if (level.getEntity(id) instanceof Folk one && !one.isRemoved()) {
            all.add(one);
         }
      }
      return all;
   }

   // ---------------------------------------------------------------- lines

   /** Has a talk of their own, folk_NAME. */
   static String talk(ServerPlayer hunter, String who) {
      String other = TALKS.containsKey(who) ? TALKS.get(who).apply(hunter) : null;
      return other != null ? other : talks(who) ? "folk_" + who : null;
   }

   private static boolean talks(String who) {
      return !who.startsWith("folk");
   }

   /** How the town feels: "ditch" before the blow in the square, "bell" until the Pit is open, "people" after. */
   static String mood(ServerPlayer hunter) {
      String where = Story.of(hunter).get("where");
      return where.isEmpty() || where.equals("ditch") ? "ditch" : where.equals("bell") ? where : "people"; // later chapters have words of their own
   }

   /** A line in passing. occasion: "hit", or empty for whatever fits now. */
   static void says(ServerPlayer hunter, Folk one, String occasion) {
      Story story = Story.of(hunter);
      String who = one.who(), mood = mood(hunter), ruddock = story.get("ruddock.end");
      if (occasion.isEmpty()) {
         boolean rain = one.day.rain || one.level().isRainingAt(one.blockPosition().above());
         if (rain && one.getRandom().nextInt(3) == 0) {
            occasion = "rain";
         } else if (mood.equals("people") && !ruddock.isEmpty() && !talks(who) && !life(who).child && one.getRandom().nextInt(4) == 0) {
            occasion = "ruddock." + ruddock;
         } else {
            Talk.passing(hunter, one.look().title, talks(who) ? "folk_" + who : "folk_town", talks(who) ? mood : who + "." + mood);
            return;
         }
      }
      Talk.passing(hunter, one.look().title, "folk_town", life(who).child && occasion.equals("hit") ? "hit.child" : occasion);
   }

   /** One voice at a time, and not too many. */
   static boolean mayHear(ServerPlayer hunter, long now) {
      if (now < HEARD.getOrDefault(hunter.getUUID(), 0L) && HEARD.get(hunter.getUUID()) - now < 400) {
         return false;
      }
      HEARD.put(hunter.getUUID(), now + 180);
      return true;
   }

   // ---------------------------------------------------------------- behind it

   static Life life(Folk one) {
      Life other = TURNS.containsKey(one.who()) ? TURNS.get(one.who()).apply(one) : null;
      return other != null ? other : life(one.who());
   }

   static Life life(String who) {
      return LIVES.getOrDefault(who, LIVES.get("folk1"));
   }

   static int index(String who) {
      int i = 0;
      for (String one : LIVES.keySet()) {
         if (one.equals(who)) {
            return i;
         }
         i++;
      }
      return 0;
   }

   private static Spots.Spot first(ServerLevel level, String... names) {
      for (String name : names) {
         if (Spots.get(level, name) != null) {
            return Spots.get(level, name);
         }
      }
      return null;
   }

   private static int number(String name) {
      try {
         return Integer.parseInt(name.substring(name.lastIndexOf('.') + 1));
      } catch (NumberFormatException none) {
         return 0;
      }
   }

   /** Whether a hunter could see somebody stand there. */
   static boolean seen(Folk one, Vec3 at) {
      return seen((ServerLevel)one.level(), at);
   }

   static boolean seen(ServerLevel level, Vec3 at) {
      Vec3 head = at.add(0.0, 1.4, 0.0);
      for (Player hunter : level.players()) {
         Vec3 to = head.subtract(hunter.getEyePosition());
         if (hunter.isSpectator() || to.length() > 64.0) {
            continue;
         }
         if (to.length() < 4.0 || to.normalize().dot(hunter.getLookAngle()) > 0.2 && level.clip(new ClipContext(hunter.getEyePosition(), head, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, hunter)).getType() == HitResult.Type.MISS) {
            return true;
         }
      }
      return false;
   }

   static void forget(ServerLevel level, Folk one) {
      Roll roll = Roll.of(level);
      if (one.getUUID().equals(roll.ids.get(one.who()))) {
         roll.ids.remove(one.who());
         roll.setDirty();
      }
   }

   /** An older one out of a chunk that was not loaded when a new one was made, or one without a name: not let in. */
   private static void onJoin(EntityJoinLevelEvent event) {
      if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof Folk one) {
         Roll roll = Roll.of(level);
         if (one.who().isEmpty() || one.serial < roll.serials.getOrDefault(one.who(), 0)) {
            event.setCanceled(true);
         } else if (!one.getUUID().equals(roll.ids.get(one.who()))) {
            Entity other = roll.ids.containsKey(one.who()) ? level.getEntity(roll.ids.get(one.who())) : null;
            if (other != null && !other.isRemoved()) {
               event.setCanceled(true); // a copy, by command or by another mod
            } else {
               roll.ids.put(one.who(), one.getUUID());
               roll.setDirty();
            }
         }
      }
   }

   /** For building: /people make NAME, /people town [freed], /people all (a line-up), /people stance NAME STANCE, /people free. */
   private static void onCommands(RegisterCommandsEvent event) {
      var word = com.mojang.brigadier.arguments.StringArgumentType.word();
      event.getDispatcher().register(net.minecraft.commands.Commands.literal("people").requires(source -> source.hasPermission(2))
         .then(net.minecraft.commands.Commands.literal("make").then(net.minecraft.commands.Commands.argument("who", word).suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(Look.ALL.keySet(), b)).executes(context -> {
            String who = com.mojang.brigadier.arguments.StringArgumentType.getString(context, "who");
            if (!Look.ALL.containsKey(who)) {
               return 0;
            }
            ServerPlayer hunter = context.getSource().getPlayerOrException();
            make(hunter.serverLevel(), who, new Spots.Spot(hunter.position().add(Vec3.directionFromRotation(0.0F, hunter.getYRot()).scale(2.5)), hunter.getYRot() + 180.0F));
            return 1;
         })))
         .then(net.minecraft.commands.Commands.literal("all").executes(context -> {
            ServerPlayer hunter = context.getSource().getPlayerOrException();
            int i = 0;
            for (String who : Look.ALL.keySet()) {
               make(hunter.serverLevel(), who, new Spots.Spot(hunter.position().add(i++ * 1.5 - 20.0, 0.0, 6.0), 180.0F));
            }
            return i;
         }))
         .then(net.minecraft.commands.Commands.literal("stance").then(net.minecraft.commands.Commands.argument("who", word).then(net.minecraft.commands.Commands.argument("stance", word).executes(context -> {
            Folk one = get(context.getSource().getLevel(), com.mojang.brigadier.arguments.StringArgumentType.getString(context, "who"));
            for (Stance stance : Stance.values()) {
               if (one != null && stance.name().equalsIgnoreCase(com.mojang.brigadier.arguments.StringArgumentType.getString(context, "stance"))) {
                  one.hold(stance);
                  return 1;
               }
            }
            return 0;
         }))))
         .then(net.minecraft.commands.Commands.literal("town").executes(context -> town(context.getSource().getLevel(), false).size())
            .then(net.minecraft.commands.Commands.literal("freed").executes(context -> town(context.getSource().getLevel(), true).size())))
         .then(net.minecraft.commands.Commands.literal("free").executes(context -> {
            free(context.getSource().getLevel());
            return 1;
         })));
   }

   /** Who is where: one of each name in a world. Kept with the world. */
   static final class Roll extends SavedData {
      private static final Factory<Roll> FACTORY = new Factory<>(Roll::new, Roll::load);
      final Map<String, UUID> ids = new HashMap<>();
      final Map<String, Integer> serials = new HashMap<>();
      final java.util.Set<String> away = new java.util.HashSet<>();

      static Roll of(ServerLevel level) {
         return level.getDataStorage().computeIfAbsent(FACTORY, "hunter_campaign_people");
      }

      static Roll load(CompoundTag tag, HolderLookup.Provider lookup) {
         Roll roll = new Roll();
         for (String who : tag.getAllKeys()) {
            CompoundTag one = tag.getCompound(who);
            if (one.hasUUID("id")) {
               roll.ids.put(who, one.getUUID("id"));
            }
            roll.serials.put(who, one.getInt("serial"));
            if (one.getBoolean("away")) {
               roll.away.add(who);
            }
         }
         return roll;
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider lookup) {
         java.util.Set<String> all = new java.util.HashSet<>(this.serials.keySet());
         all.addAll(this.away);
         for (String who : all) {
            CompoundTag one = new CompoundTag();
            if (this.ids.containsKey(who)) {
               one.putUUID("id", this.ids.get(who));
            }
            one.putInt("serial", this.serials.getOrDefault(who, 0));
            one.putBoolean("away", this.away.contains(who));
            tag.put(who, one);
         }
         return tag;
      }
   }
}
