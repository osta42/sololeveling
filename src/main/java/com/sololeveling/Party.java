package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Parties (owner's answers, 2026-12-17). At most four hunters. A party is open: anyone standing near one of its
 * members may join. A ready check comes before anything shared starts (raid, camp, floor). Kill XP is split evenly
 * inside a party and by damage dealt between parties. A hunter who leaves in the middle of a shared fight stays where
 * they are as a spectator until that fight is over.
 *
 * <p>Raids, camps and floors use this through {@link #readyCheck}, {@link #summon}, {@link #sendBack},
 * {@link #engage} and {@link #release}.
 */
public final class Party {
   public static final int MAX_SIZE = 4;
   /** How near a hunter must stand to a member to join. */
   public static final double JOIN_RANGE = 24.0;
   /** Members further than this from a kill get no share of it. */
   public static final double SHARE_RANGE = 64.0;
   public static final int READY_TICKS = 20 * 30;
   public static final int SUMMON_TICKS = 20 * 60;
   /** A member gone this long is dropped from the party (a crash or a short break is not). */
   static final long ABSENT_MS = 30L * 60L * 1000L;
   /** The outer face of the Hollow Crown's fog wall: no summon crosses it, in or out. */
   static final double CROWN_RADIUS = 3020.0;

   /** What a ready check or a summon is for; the prompt's words depend on it. */
   public static final int GENERAL = 0;
   public static final int RAID = 1;
   public static final int CAMP = 2;
   public static final int FLOOR = 3;
   public static final int GATE = 4;

   /** Prompt kinds. */
   public static final int PROMPT_CLOSE = 0;
   public static final int PROMPT_READY = 1;
   public static final int PROMPT_SUMMON = 2;
   /** After a Spire floor is cleared: on to the next floor (a = its number), or back to the hall. */
   public static final int PROMPT_FLOOR = 3;
   /** No question: somebody else is being asked whether to go on to floor a, and this hunter waits. (4 camps, 6 gates.) */
   public static final int PROMPT_WAIT = 9;
   /** A member asks the leader to start something: a = its rank, who = the member's name, a line break, and a raid's id. */
   public static final int PROMPT_APPROVE = 10;
   /** A hunter asks the leader to be let into the party: a = their level, b = their rank, who = their name. */
   public static final int PROMPT_JOIN = 11;
   /** A request to join lapses after this long, and after a no the hunter may ask again after this long. */
   static final int JOIN_WAIT = 20 * 120, JOIN_AGAIN = 20 * 20;
   /** When a refused hunter may ask again. */
   private static final Map<UUID, Long> REFUSED = new HashMap<>();

   /** A member's answer in a ready check. */
   public static final int WAITING = 1;
   public static final int YES = 2;
   public static final int NO = 3;

   public enum Result {
      OK, IN_PARTY, NO_PARTY, FULL, TOO_FAR, FIGHTING, NOT_LEADER, NOT_MEMBER, BUSY, ASKED, REFUSED, NOBODY;

      public String key() {
         return "party.solo_leveling.result." + this.name().toLowerCase(java.util.Locale.ROOT);
      }
   }

   public static final class Group {
      public final int id;
      public UUID leader;
      /** In joining order. */
      public final List<UUID> members = new ArrayList<>();
      /** Names as last seen, so an absent member can still be listed. */
      public final Map<UUID, String> names = new HashMap<>();
      final Map<UUID, Long> lastSeen = new HashMap<>();
      /** Above zero while the party is in a shared fight. Not saved: a restart ends every fight. */
      public int engaged;
      Check check;
      /** The prompt of a member's request that waits for the leader, or 0, and who asked. */
      int request;
      UUID asker;
      /** Hunters who asked to join, in the order they asked. The leader sees one at a time. */
      final List<Join> joins = new ArrayList<>();

      Group(int id) {
         this.id = id;
      }

      public int size() {
         return this.members.size();
      }
   }

   /** One hunter's request to join. Its box gives way to any other question the leader gets, and comes back after it. */
   static final class Join {
      final UUID asker;
      final String name;
      /** When it lapses even if the leader never had a quiet moment for it. */
      final long until;
      /** Ticks its box still has, the box, and whose screen it is on. */
      int left = READY_TICKS;
      int prompt;
      UUID shownTo;

      Join(ServerPlayer asker) {
         this.asker = asker.getUUID();
         this.name = asker.getGameProfile().getName();
         this.until = ticks + JOIN_WAIT;
      }
   }

   static final class Check {
      final int purpose;
      final int a;
      final int b;
      final Runnable go;
      /** Runs instead of {@link #go} when somebody says no or does not answer. */
      Runnable refused = () -> {
      };
      final Map<UUID, Integer> answers = new LinkedHashMap<>();
      final List<Integer> prompts = new ArrayList<>();
      /** Who started it, and the leader who approved it or null: without them there is nothing left to be ready for. */
      UUID starter;
      UUID agreed;

      Check(int purpose, int a, int b, Runnable go) {
         this.purpose = purpose;
         this.a = a;
         this.b = b;
         this.go = go;
      }
   }

   /** A question waiting for one hunter's answer. The handler gets false when time runs out. */
   private record Pending(int id, UUID target, long until, BiConsumer<ServerPlayer, Boolean> handler) {
   }

   private static final Map<Integer, Group> GROUPS = new LinkedHashMap<>();
   static final Map<UUID, Group> OF = new HashMap<>();
   private static final Map<Integer, Pending> PROMPTS = new LinkedHashMap<>();
   /** Damage dealt to each living creature, by hunter: entity id to hunter to damage. Not saved. */
   private static final Map<Integer, Map<UUID, Float>> DAMAGE = new HashMap<>();
   private static int nextGroup = 1;
   private static int nextPrompt = 1;
   private static MinecraftServer server;
   private static long ticks;

   /** How a hunter is found by id. The self-test replaces it: fake players are not on the server's list. */
   static Function<UUID, ServerPlayer> lookup = id -> server == null ? null : server.getPlayerList().getPlayer(id);
   /** How a hunter is moved. The self-test replaces it: a fake player.s connection ignores teleports. */
   interface Mover {
      void move(ServerPlayer player, ServerLevel level, double x, double y, double z);
   }

   static Mover mover = (player, level, x, y, z) -> player.teleportTo(level, x, y, z, player.getYRot(), player.getXRot());
   /** Whether the Hollow Crown's limit on summons applies. The self-test sets it. */
   static boolean crown = ModList.get() != null && ModList.get().isLoaded("hollow_crown");

   private Party() {
   }

   // ---------------------------------------------------------------- who is in what

   public static Group of(UUID id) {
      return OF.get(id);
   }

   public static Group of(Player player) {
      return OF.get(player.getUUID());
   }

   public static Group byId(int id) {
      return GROUPS.get(id);
   }

   /**
    * Who leads the party right now (owner, 2026-12-26: one party leader system): the leader, or while they are out of the
    * game a stand-in, the first member who is in it. Null if nobody is.
    */
   public static ServerPlayer head(Group group) {
      ServerPlayer leader = lookup.apply(group.leader);
      if (leader != null && !leader.hasDisconnected()) {
         return leader;
      }
      List<ServerPlayer> here = online(group);
      return here.isEmpty() ? null : here.getFirst();
   }

   /** The members who are in the game now, in joining order. */
   public static List<ServerPlayer> online(Group group) {
      List<ServerPlayer> list = new ArrayList<>();
      for (UUID id : group.members) {
         ServerPlayer player = lookup.apply(id);
         if (player != null && !player.hasDisconnected()) {
            list.add(player);
         }
      }
      return list;
   }

   /** True for a hunter who left mid-fight and is watching until it ends. */
   public static boolean spectating(Player player) {
      return Sys.data(player).num("party.spec") != 0;
   }

   public static boolean sameParty(Player a, Player b) {
      Group group = of(a);
      return group != null && group == of(b);
   }

   // ---------------------------------------------------------------- make, join, leave

   public static Result create(ServerPlayer player) {
      if (of(player) != null) {
         return Result.IN_PARTY;
      }
      if (spectating(player)) {
         return Result.FIGHTING;
      }
      Group group = new Group(nextGroup++);
      group.leader = player.getUUID();
      add(group, player);
      GROUPS.put(group.id, group);
      tell(player, Component.translatable("party.solo_leveling.created"));
      changed(group);
      return Result.OK;
   }

   /** Whether this hunter could be let in now, standing within {@code range} of a member. */
   private static Result joinable(ServerPlayer player, Group group, double range) {
      if (group == null || !GROUPS.containsKey(group.id)) {
         return Result.NO_PARTY;
      }
      if (of(player) != null) {
         return Result.IN_PARTY;
      }
      if (spectating(player) || group.engaged > 0) {
         return Result.FIGHTING;
      }
      if (group.size() >= MAX_SIZE) {
         return Result.FULL;
      }
      return distanceTo(player, group) > range ? Result.TOO_FAR : Result.OK;
   }

   /**
    * Asks to be let into an open party: its leader, or the stand-in, says yes or no (owner, 2026-12-26: "Yes, approve
    * joins"). The hunter must stand within {@link #JOIN_RANGE} of a member, and within twice that when the yes comes.
    */
   public static Result request(ServerPlayer player, Group group) {
      if (of(player) == null && group != null && GROUPS.containsKey(group.id) && head(group) == null) {
         return Result.NOBODY;
      }
      Result result = joinable(player, group, JOIN_RANGE);
      if (result != Result.OK) {
         return result;
      }
      if (GROUPS.values().stream().anyMatch(other -> other.joins.stream().anyMatch(join -> join.asker.equals(player.getUUID())))) {
         return Result.ASKED;
      }
      if (REFUSED.getOrDefault(player.getUUID(), 0L) > ticks) {
         return Result.REFUSED;
      }
      group.joins.add(new Join(player));
      tell(player, Component.translatable("party.solo_leveling.join.asked", head(group).getDisplayName()));
      joins(group);
      return Result.OK;
   }

   /** Takes a request's box off the leader's screen; it comes back when they have nothing else to answer. */
   private static void hold(Join join) {
      Pending pending = PROMPTS.get(join.prompt);
      if (pending != null) {
         join.left = (int)Math.max(100L, pending.until() - ticks);
         cancel(join.prompt);
      }
      join.prompt = 0;
      join.shownTo = null;
   }

   /** Any other question to this hunter comes before a request to join. */
   private static void makeWay(UUID target) {
      for (Group group : GROUPS.values()) {
         for (Join join : group.joins) {
            if (target.equals(join.shownTo)) {
               hold(join);
            }
         }
      }
   }

   /** Moves a party's requests to join along: who has gone, whose time is up, and the next box for the leader. */
   private static void joins(Group group) {
      for (Join join : List.copyOf(group.joins)) {
         ServerPlayer asker = lookup.apply(join.asker);
         if (asker == null || asker.hasDisconnected() || of(asker) != null) {
            hold(join);
            group.joins.remove(join);
         } else if (ticks >= join.until || head(group) == null) {
            hold(join);
            group.joins.remove(join);
            tell(asker, Component.translatable(head(group) == null ? Result.NOBODY.key() : "party.solo_leveling.join.late"));
         }
      }
      if (group.joins.isEmpty()) {
         return;
      }
      ServerPlayer head = head(group);
      Join join = group.joins.getFirst();
      if (join.prompt != 0 && (group.check != null || !head.getUUID().equals(join.shownTo))) {
         hold(join);
      }
      // not during a ready check: whoever came in then would be taken along without having been asked
      if (join.prompt != 0 || group.check != null || promptOf(head.getUUID()) != 0) {
         return;
      }
      PlayerData data = Sys.data(lookup.apply(join.asker));
      int id = prompt(head, PROMPT_JOIN, GENERAL, data.level, Sys.rank(data).ordinal(), join.left, join.name, (player, yes) -> letIn(group, join, player, yes));
      join.prompt = id;
      join.shownTo = head.getUUID();
   }

   /** The leader's answer to a request to join; everything is checked again, a little more walking allowed. */
   private static void letIn(Group group, Join join, ServerPlayer head, boolean yes) {
      group.joins.remove(join);
      join.prompt = 0;
      ServerPlayer asker = lookup.apply(join.asker);
      boolean here = asker != null && !asker.hasDisconnected();
      if (!yes) {
         REFUSED.values().removeIf(until -> until <= ticks);
         REFUSED.put(join.asker, ticks + JOIN_AGAIN);
         if (here) {
            tell(asker, Component.translatable("party.solo_leveling.join.no"));
         }
         return;
      }
      Result result = here ? joinable(asker, group, JOIN_RANGE * 2.0) : Result.TOO_FAR;
      if (result == Result.OK) {
         result = join(asker, group, JOIN_RANGE * 2.0);
      }
      if (result != Result.OK) {
         tell(head, Component.translatable("party.solo_leveling.join.failed", join.name));
         if (here) {
            tell(asker, Component.translatable(result.key()));
         }
      }
   }

   /** Joins a party at once, without asking (after the leader's yes, and in tests). */
   static Result join(ServerPlayer player, Group group) {
      return join(player, group, JOIN_RANGE);
   }

   private static Result join(ServerPlayer player, Group group, double range) {
      Result result = joinable(player, group, range);
      if (result != Result.OK) {
         return result;
      }
      add(group, player);
      tell(group, Component.translatable("party.solo_leveling.joined", player.getDisplayName(), group.size(), MAX_SIZE));
      changed(group);
      return Result.OK;
   }

   /** Blocks to the nearest member in the same dimension, or infinity. */
   static double distanceTo(ServerPlayer player, Group group) {
      double best = Double.POSITIVE_INFINITY;
      for (ServerPlayer member : online(group)) {
         if (member.level() == player.level() && !spectating(member)) {
            best = Math.min(best, member.distanceTo(player));
         }
      }
      return best;
   }

   private static void add(Group group, ServerPlayer player) {
      group.members.add(player.getUUID());
      group.names.put(player.getUUID(), player.getGameProfile().getName());
      group.lastSeen.put(player.getUUID(), System.currentTimeMillis());
      OF.put(player.getUUID(), group);
   }

   /** Leaves the party. In the middle of a shared fight the hunter stays where they are, as a spectator, until it ends. */
   public static Result leave(ServerPlayer player) {
      Group group = of(player);
      if (group == null) {
         return Result.NO_PARTY;
      }
      boolean fighting = group.engaged > 0;
      remove(group, player.getUUID());
      tell(player, Component.translatable(fighting ? "party.solo_leveling.left.watching" : "party.solo_leveling.left"));
      tell(group, Component.translatable("party.solo_leveling.left.other", player.getDisplayName()));
      if (fighting) {
         spectate(player, group);
      }
      send(player);
      return Result.OK;
   }

   /** The leader removes a member. Not during a shared fight. */
   public static Result kick(ServerPlayer leader, UUID member) {
      Group group = of(leader);
      if (group == null) {
         return Result.NO_PARTY;
      }
      if (!leader.getUUID().equals(group.leader)) {
         return Result.NOT_LEADER;
      }
      if (!group.members.contains(member) || member.equals(group.leader)) {
         return Result.NOT_MEMBER;
      }
      if (group.engaged > 0) {
         return Result.FIGHTING;
      }
      String name = group.names.getOrDefault(member, "?");
      remove(group, member);
      tell(group, Component.translatable("party.solo_leveling.kicked", name));
      ServerPlayer gone = lookup.apply(member);
      if (gone != null) {
         tell(gone, Component.translatable("party.solo_leveling.kicked.you"));
         send(gone);
      }
      return Result.OK;
   }

   private static void remove(Group group, UUID member) {
      starterGone(group, member);
      group.members.remove(member);
      group.names.remove(member);
      group.lastSeen.remove(member);
      OF.remove(member);
      PartyMarks.left(group, member);
      if (group.check != null && group.check.answers.remove(member) != null) {
         settle(group);
      }
      if (group.members.isEmpty()) {
         disband(group);
         return;
      }
      if (member.equals(group.leader)) {
         passLead(group);
      }
      changed(group);
   }

   /** The first member in the game leads; if nobody is, the longest-standing member. */
   private static void passLead(Group group) {
      UUID next = group.members.getFirst();
      for (ServerPlayer player : online(group)) {
         if (!player.getUUID().equals(group.leader)) {
            next = player.getUUID();
            break;
         }
      }
      if (!next.equals(group.leader)) {
         group.leader = next;
         tell(group, Component.translatable("party.solo_leveling.leader", group.names.getOrDefault(next, "?")));
      }
   }

   private static void disband(Group group) {
      endCheck(group);
      GROUPS.remove(group.id);
      if (group.engaged > 0) {
         group.engaged = 0;
         restoreSpectators(group.id);
      }
      dirty();
   }

   // ---------------------------------------------------------------- prompts

   /**
    * Asks one hunter a yes or no question on their screen. The handler runs once: with their answer, or with false
    * when the time is up. Returns the prompt's id.
    */
   public static int prompt(ServerPlayer target, int kind, int purpose, int a, int b, int forTicks, String who, BiConsumer<ServerPlayer, Boolean> handler) {
      if (kind != PROMPT_JOIN) {
         makeWay(target.getUUID());
      }
      int id = nextPrompt++;
      PROMPTS.put(id, new Pending(id, target.getUUID(), ticks + forTicks, handler));
      PacketDistributor.sendToPlayer(target, new Net.Prompt(id, kind, purpose, a, b, forTicks, who));
      return id;
   }

   /** The hunter's answer to a prompt. Answers to prompts that are over, or someone else's, are ignored. */
   public static boolean answer(ServerPlayer player, int id, boolean yes) {
      Pending pending = PROMPTS.get(id);
      if (pending == null || !pending.target().equals(player.getUUID())) {
         return false;
      }
      PROMPTS.remove(id);
      pending.handler().accept(player, yes);
      return true;
   }

   /** The id of a prompt waiting for this hunter, or 0. */
   static int promptOf(UUID target) {
      for (Pending pending : PROMPTS.values()) {
         if (pending.target().equals(target)) {
            return pending.id();
         }
      }
      return 0;
   }

   /** Takes a prompt back without an answer, and off the hunter's screen. */
   static void cancel(int id) {
      Pending pending = PROMPTS.remove(id);
      if (pending != null) {
         ServerPlayer target = lookup.apply(pending.target());
         if (target != null) {
            PacketDistributor.sendToPlayer(target, new Net.Prompt(id, PROMPT_CLOSE, 0, 0, 0, 0, ""));
         }
      }
   }

   // ---------------------------------------------------------------- ready check

   /**
    * The check that comes before anything shared starts. {@code go} runs once every member in the game has said yes;
    * a hunter alone (no party, or nobody else here) goes at once. Returns false only when a check is already running.
    */
   public static boolean readyCheck(ServerPlayer starter, int purpose, int a, int b, Runnable go) {
      return readyCheck(starter, purpose, a, b, go, () -> {
      });
   }

   /** As above; {@code refused} runs if somebody says no or lets the time run out. */
   public static boolean readyCheck(ServerPlayer starter, int purpose, int a, int b, Runnable go, Runnable refused) {
      return readyCheck(starter, null, purpose, a, b, go, refused);
   }

   /** As above; {@code agreed} has said yes already (the leader who approved it) and is not asked again. */
   static boolean readyCheck(ServerPlayer starter, UUID agreed, int purpose, int a, int b, Runnable go, Runnable refused) {
      Group group = of(starter);
      List<ServerPlayer> others = new ArrayList<>();
      if (group != null) {
         for (ServerPlayer member : online(group)) {
            if (member != starter && !member.getUUID().equals(agreed)) {
               others.add(member);
            }
         }
      }
      if (others.isEmpty()) {
         go.run();
         return true;
      }
      if (group.check != null) {
         tell(starter, Component.translatable(Result.BUSY.key()));
         return false;
      }
      Check check = new Check(purpose, a, b, go);
      check.refused = refused;
      check.starter = starter.getUUID();
      check.agreed = agreed;
      group.check = check;
      group.joins.forEach(Party::hold);
      check.answers.put(starter.getUUID(), YES);
      if (agreed != null) {
         check.answers.put(agreed, YES);
      }
      String who = starter.getGameProfile().getName();
      for (ServerPlayer member : others) {
         check.answers.put(member.getUUID(), WAITING);
         check.prompts.add(prompt(member, PROMPT_READY, purpose, a, b, READY_TICKS, who, (player, yes) -> {
            if (group.check == check) {
               check.answers.put(member.getUUID(), yes ? YES : NO);
               settle(group);
            }
         }));
      }
      tell(group, Component.translatable("party.solo_leveling.ready.asked", starter.getDisplayName()));
      push(group);
      return true;
   }

   /**
    * Only the leader starts what a party does together: a raid, a sealed gate, a camp, the next floor. A member's request
    * needs the leader's yes (owner, 2026-12-26: "leader needs to approve all party activities"). The leader answers from
    * wherever they are, in a box that leaves their screen alone. {@code go} gets the one who approved, or null when the
    * asker leads or has no party. {@code still} says whether the thing is there to be started when the yes comes.
    */
   static boolean approve(ServerPlayer asker, int purpose, int rank, String what, java.util.function.BooleanSupplier still, java.util.function.Consumer<ServerPlayer> go) {
      return approve(asker, purpose, rank, what, still, go, () -> {
      });
   }

   /** As above; {@code refused} runs when the leader says no or does not answer. */
   static boolean approve(ServerPlayer asker, int purpose, int rank, String what, java.util.function.BooleanSupplier still, java.util.function.Consumer<ServerPlayer> go, Runnable refused) {
      Group group = of(asker);
      ServerPlayer head = group == null ? asker : head(group);
      if (head == null || head == asker) {
         go.accept(null);
         return true;
      }
      if (group.check != null || group.request != 0) {
         tell(asker, Component.translatable(group.check != null ? Result.BUSY.key() : "party.solo_leveling.request.busy"));
         return false;
      }
      String name = asker.getGameProfile().getName();
      group.asker = asker.getUUID();
      group.request = prompt(head, PROMPT_APPROVE, purpose, rank, 0, READY_TICKS, name + "\n" + what, (player, yes) -> {
         group.request = 0;
         boolean here = !asker.hasDisconnected() && of(asker) == group;
         if (!yes) {
            if (here) {
               tell(asker, Component.translatable("party.solo_leveling.request.no", group.names.getOrDefault(head.getUUID(), "?")));
            }
            refused.run();
         } else if (!here || !still.getAsBoolean()) {
            tell(player, Component.translatable("party.solo_leveling.request.gone"));
            if (here) {
               tell(asker, Component.translatable("party.solo_leveling.request.gone"));
            }
         } else {
            go.accept(player);
         }
      });
      tell(asker, Component.translatable("party.solo_leveling.request.asked", head.getDisplayName()));
      return true;
   }

   /** Ends the check once it is decided: one no ends it, and so does everyone's yes. */
   private static void settle(Group group) {
      Check check = group.check;
      if (check == null) {
         return;
      }
      UUID refused = null;
      boolean waiting = false;
      for (Map.Entry<UUID, Integer> entry : check.answers.entrySet()) {
         if (entry.getValue() == NO) {
            refused = entry.getKey();
         } else if (entry.getValue() == WAITING) {
            waiting = true;
         }
      }
      if (refused != null) {
         endCheck(group);
         tell(group, Component.translatable("party.solo_leveling.ready.no", group.names.getOrDefault(refused, "?")));
         push(group);
         check.refused.run();
      } else if (!waiting) {
         endCheck(group);
         tell(group, Component.translatable("party.solo_leveling.ready.yes"));
         push(group);
         check.go.run();
      } else {
         push(group);
      }
   }

   /** Whoever started the check or approved it has gone: it ends, and nobody is taken along to something they had asked for. */
   private static boolean starterGone(Group group, UUID who) {
      Check check = group.check;
      if (check == null || !who.equals(check.starter) && !who.equals(check.agreed)) {
         return false;
      }
      endCheck(group);
      tell(group, Component.translatable("party.solo_leveling.ready.gone", group.names.getOrDefault(who, "?")));
      push(group);
      check.refused.run();
      return true;
   }

   private static void endCheck(Group group) {
      Check check = group.check;
      group.check = null;
      if (check != null) {
         for (int id : check.prompts) {
            cancel(id);
         }
      }
   }

   /** A member's answer in the running check: 0 when there is none. */
   public static int readyState(Group group, UUID member) {
      return group.check == null ? 0 : group.check.answers.getOrDefault(member, 0);
   }

   // ---------------------------------------------------------------- summon

   static boolean inCrown(Level level, double x, double z) {
      return crown && level.dimension() == Level.OVERWORLD && x * x + z * z < CROWN_RADIUS * CROWN_RADIUS;
   }

   /**
    * A member has opened something: every other member in the game is asked whether to come, and those who say yes are
    * brought to where the opener stood. Saying no is always allowed. Nothing brings a hunter into or out of the Hollow
    * Crown this way. Returns how many were asked.
    */
   public static int summon(ServerPlayer opener, int purpose, int a, int b) {
      return summon(opener, purpose, a, b, member -> false);
   }

   /** As above, leaving out the members {@code skip} names (those who are already there). */
   public static int summon(ServerPlayer opener, int purpose, int a, int b, java.util.function.Predicate<ServerPlayer> skip) {
      Group group = of(opener);
      if (group == null) {
         return 0;
      }
      ServerLevel level = opener.serverLevel();
      double x = opener.getX();
      double y = opener.getY();
      double z = opener.getZ();
      int asked = 0;
      for (ServerPlayer member : online(group)) {
         if (member == opener || spectating(member) || skip.test(member)) {
            continue;
         }
         if (inCrown(level, x, z) != inCrown(member.level(), member.getX(), member.getZ())) {
            tell(member, Component.translatable("party.solo_leveling.summon.crown", opener.getDisplayName()));
            continue;
         }
         asked++;
         prompt(member, PROMPT_SUMMON, purpose, a, b, SUMMON_TICKS, opener.getGameProfile().getName(), (player, yes) -> {
            if (yes && player != null && of(player) == group && !spectating(player)) {
               accept(player, level, x, y, z);
            }
         });
      }
      return asked;
   }

   /** Brings a hunter to the summon, remembering where they stood so they can be sent back afterwards. */
   static void accept(ServerPlayer player, ServerLevel level, double x, double y, double z) {
      PlayerData data = Sys.data(player);
      if (data.num("summon.set") == 0) {
         data.num("summon.set", 1);
         data.extra.putString("summon.dim", player.level().dimension().location().toString());
         data.extra.putDouble("summon.x", player.getX());
         data.extra.putDouble("summon.y", player.getY());
         data.extra.putDouble("summon.z", player.getZ());
      }
      player.stopRiding();
      mover.move(player, level, x, y, z);
      player.syncData(SoloLeveling.DATA);
   }

   /** Returns a summoned hunter to where they stood when they accepted. False if they were not summoned. */
   public static boolean sendBack(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (data.num("summon.set") == 0) {
         return false;
      }
      ServerLevel level = level(data.extra.getString("summon.dim"));
      data.num("summon.set", 0);
      if (level != null) {
         player.stopRiding();
         mover.move(player, level, data.extra.getDouble("summon.x"), data.extra.getDouble("summon.y"), data.extra.getDouble("summon.z"));
      }
      player.syncData(SoloLeveling.DATA);
      return level != null;
   }

   private static ServerLevel level(String dimension) {
      ResourceLocation id = ResourceLocation.tryParse(dimension);
      return server == null || id == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
   }

   // ---------------------------------------------------------------- shared fights

   /** A shared fight begins (a raid, a camp, a floor). Until {@link #release}, nobody joins and leavers spectate. */
   public static void engage(Group group) {
      group.engaged++;
      push(group);
   }

   /** The shared fight is over: hunters who left during it stop spectating. */
   public static void release(Group group) {
      if (group.engaged > 0 && --group.engaged == 0) {
         restoreSpectators(group.id);
         push(group);
      }
   }

   private static void spectate(ServerPlayer player, Group group) {
      PlayerData data = Sys.data(player);
      data.num("party.spec", group.id);
      data.num("party.spec.mode", player.gameMode.getGameModeForPlayer().getId());
      data.extra.putString("party.spec.dim", player.level().dimension().location().toString());
      data.extra.putDouble("party.spec.x", player.getX());
      data.extra.putDouble("party.spec.y", player.getY());
      data.extra.putDouble("party.spec.z", player.getZ());
      player.setGameMode(GameType.SPECTATOR);
      player.syncData(SoloLeveling.DATA);
   }

   /** Puts a hunter who was watching back on their feet, where they left the party. */
   static boolean restore(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (data.num("party.spec") == 0) {
         return false;
      }
      data.num("party.spec", 0);
      ServerLevel level = level(data.extra.getString("party.spec.dim"));
      if (level != null) {
         mover.move(player, level, data.extra.getDouble("party.spec.x"), data.extra.getDouble("party.spec.y"), data.extra.getDouble("party.spec.z"));
      }
      player.setGameMode(GameType.byId(data.num("party.spec.mode")));
      player.syncData(SoloLeveling.DATA);
      tell(player, Component.translatable("party.solo_leveling.watching.over"));
      return true;
   }

   private static void restoreSpectators(int groupId) {
      if (server == null) {
         return;
      }
      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         if (Sys.data(player).num("party.spec") == groupId) {
            restore(player);
         }
      }
   }

   // ---------------------------------------------------------------- XP

   @SubscribeEvent
   public static void onDamage(LivingDamageEvent.Post event) {
      if (event.getEntity() instanceof Mob mob && !mob.level().isClientSide && event.getSource().getEntity() instanceof ServerPlayer player && event.getNewDamage() > 0.0F) {
         DAMAGE.computeIfAbsent(mob.getId(), id -> new HashMap<>()).merge(player.getUUID(), event.getNewDamage(), Float::sum);
      }
   }

   @SubscribeEvent
   public static void onLeave(EntityLeaveLevelEvent event) {
      if (!event.getLevel().isClientSide()) {
         DAMAGE.remove(event.getEntity().getId());
      }
   }

   /** Records damage as if dealt; the self-test uses it, fake hits never reach the damage event. */
   static void credit(LivingEntity target, Player by, float damage) {
      DAMAGE.computeIfAbsent(target.getId(), id -> new HashMap<>()).merge(by.getUUID(), damage, Float::sum);
   }

   /**
    * Pays out a kill. Between parties (a lone hunter counts as one) the XP follows the damage each dealt; inside a party
    * it is split evenly among the members within {@link #SHARE_RANGE} of the kill. A kill nobody else touched pays its
    * killer everything, as before parties. Returns what each hunter was given.
    */
   public static Map<UUID, Long> shareKill(ServerPlayer killer, LivingEntity dead, long xp) {
      Map<UUID, Float> dealt = DAMAGE.remove(dead.getId());
      if (dealt == null) {
         dealt = new HashMap<>();
      }
      if (dealt.getOrDefault(killer.getUUID(), 0.0F) <= 0.0F) {
         // a kill by something the damage event never saw (a skill's own damage type, a fall it caused)
         dealt.put(killer.getUUID(), Math.max(1.0F, dead.getMaxHealth() * 0.05F));
      }
      // one unit per party, one per lone hunter
      Map<Object, Float> units = new LinkedHashMap<>();
      float total = 0.0F;
      for (Map.Entry<UUID, Float> entry : dealt.entrySet()) {
         Group group = of(entry.getKey());
         units.merge(group != null ? group : entry.getKey(), entry.getValue(), Float::sum);
         total += entry.getValue();
      }
      Map<UUID, Long> paid = new LinkedHashMap<>();
      for (Map.Entry<Object, Float> unit : units.entrySet()) {
         long pool = Math.max(1L, Math.round((double)xp * unit.getValue() / total));
         List<ServerPlayer> share = new ArrayList<>();
         if (unit.getKey() instanceof Group group) {
            for (ServerPlayer member : online(group)) {
               if (member.level() == dead.level() && member.isAlive() && !member.isSpectator() && member.distanceTo(dead) <= SHARE_RANGE) {
                  share.add(member);
               }
            }
            if (share.isEmpty() && of(killer) == group) {
               share.add(killer);
            }
         } else {
            ServerPlayer solo = unit.getKey().equals(killer.getUUID()) ? killer : lookup.apply((UUID)unit.getKey());
            if (solo != null) {
               share.add(solo);
            }
         }
         for (ServerPlayer hunter : share) {
            long each = Math.max(1L, pool / share.size());
            Sys.addXp(hunter, each);
            paid.merge(hunter.getUUID(), each, Long::sum);
         }
      }
      return paid;
   }

   // ---------------------------------------------------------------- keeping everyone told

   private static void tell(ServerPlayer player, Component line) {
      player.sendSystemMessage(line);
   }

   private static void tell(Group group, Component line) {
      for (ServerPlayer member : online(group)) {
         member.sendSystemMessage(line);
      }
   }

   private static void changed(Group group) {
      dirty();
      push(group);
   }

   /** Sends the party to each of its members. */
   static void push(Group group) {
      for (ServerPlayer member : online(group)) {
         PacketDistributor.sendToPlayer(member, state(member, false));
      }
   }

   /** Sends one hunter their party (or that they have none), with the parties near enough to join. */
   public static void send(ServerPlayer player) {
      PacketDistributor.sendToPlayer(player, state(player, true));
   }

   /** What a hunter's screen needs to know. */
   static Net.PartyState state(ServerPlayer viewer, boolean withNear) {
      Group group = of(viewer);
      List<Net.PartyState.Member> members = new ArrayList<>();
      if (group != null) {
         for (UUID id : group.members) {
            ServerPlayer member = lookup.apply(id);
            boolean here = member != null && !member.hasDisconnected();
            int flags = (id.equals(group.leader) ? Net.PartyState.LEADER : 0) | (here ? Net.PartyState.ONLINE : 0)
               | (here && member.level() == viewer.level() ? Net.PartyState.SAME_WORLD : 0) | (here && !member.isAlive() ? Net.PartyState.DOWN : 0)
               | readyState(group, id) << Net.PartyState.READY_SHIFT;
            PlayerData data = here ? Sys.data(member) : null;
            members.add(new Net.PartyState.Member(id, group.names.getOrDefault(id, "?"), here ? data.level : 0, here ? Sys.rank(data).ordinal() : 0,
               here ? Math.clamp(member.getHealth() / member.getMaxHealth(), 0.0F, 1.0F) : 0.0F, flags, here ? member.getBlockX() : 0, here ? member.getBlockZ() : 0));
         }
      }
      List<Net.PartyState.Near> near = new ArrayList<>();
      if (withNear && group == null) {
         for (Group other : GROUPS.values()) {
            double blocks = distanceTo(viewer, other);
            if (blocks <= JOIN_RANGE) {
               near.add(new Net.PartyState.Near(other.id, other.names.getOrDefault(other.leader, "?"), other.size(), (int)Math.round(blocks),
                  other.joins.stream().anyMatch(join -> join.asker.equals(viewer.getUUID())) ? 2 : other.engaged > 0 || other.size() >= MAX_SIZE ? 0 : 1));
            }
         }
      }
      int flags = (group != null && group.engaged > 0 ? Net.PartyState.ENGAGED : 0) | (group != null && group.check != null ? Net.PartyState.CHECKING : 0)
         | (withNear ? Net.PartyState.WITH_NEAR : 0);
      return new Net.PartyState(group == null ? 0 : group.id, members, near, flags);
   }

   // ---------------------------------------------------------------- commands

   /** /party create | join <hunter> | leave | kick <hunter> | ready, for every hunter. The Party page does the same. */
   static void commands(net.neoforged.neoforge.event.RegisterCommandsEvent event) {
      event.getDispatcher().register(net.minecraft.commands.Commands.literal("party")
         .then(net.minecraft.commands.Commands.literal("create").executes(c -> said(c.getSource().getPlayerOrException(), create(c.getSource().getPlayerOrException()))))
         .then(net.minecraft.commands.Commands.literal("join").then(net.minecraft.commands.Commands.argument("hunter", net.minecraft.commands.arguments.EntityArgument.player()).executes(c -> {
            ServerPlayer player = c.getSource().getPlayerOrException();
            return said(player, request(player, of(net.minecraft.commands.arguments.EntityArgument.getPlayer(c, "hunter"))));
         })))
         .then(net.minecraft.commands.Commands.literal("leave").executes(c -> said(c.getSource().getPlayerOrException(), leave(c.getSource().getPlayerOrException()))))
         .then(net.minecraft.commands.Commands.literal("kick").then(net.minecraft.commands.Commands.argument("hunter", net.minecraft.commands.arguments.EntityArgument.player()).executes(c -> {
            ServerPlayer player = c.getSource().getPlayerOrException();
            return said(player, kick(player, net.minecraft.commands.arguments.EntityArgument.getPlayer(c, "hunter").getUUID()));
         })))
         .then(net.minecraft.commands.Commands.literal("ready").executes(c -> {
            ServerPlayer player = c.getSource().getPlayerOrException();
            if (of(player) == null) {
               return said(player, Result.NO_PARTY);
            }
            return readyCheck(player, GENERAL, 0, 0, () -> {
            }) ? 1 : 0;
         })));
   }

   private static int said(ServerPlayer player, Result result) {
      if (result != Result.OK) {
         tell(player, Component.translatable(result.key()));
      }
      send(player);
      return result == Result.OK ? 1 : 0;
   }

   // ---------------------------------------------------------------- upkeep

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      ticks++;
      if (!PROMPTS.isEmpty()) {
         List<Pending> over = new ArrayList<>();
         for (Pending pending : PROMPTS.values()) {
            if (ticks >= pending.until()) {
               over.add(pending);
            }
         }
         for (Pending pending : over) {
            if (PROMPTS.remove(pending.id()) != null) {
               ServerPlayer target = lookup.apply(pending.target());
               if (target != null) {
                  PacketDistributor.sendToPlayer(target, new Net.Prompt(pending.id(), PROMPT_CLOSE, 0, 0, 0, 0, ""));
               }
               pending.handler().accept(target, false);
            }
         }
      }
      for (Group group : List.copyOf(GROUPS.values())) {
         if (!group.joins.isEmpty()) {
            joins(group);
         }
      }
      if (ticks % 20L == 0L && !GROUPS.isEmpty()) {
         long now = System.currentTimeMillis();
         for (Group group : List.copyOf(GROUPS.values())) {
            List<ServerPlayer> here = online(group);
            for (ServerPlayer member : here) {
               group.lastSeen.put(member.getUUID(), now);
            }
            if (group.engaged == 0) {
               for (UUID id : List.copyOf(group.members)) {
                  if (now - group.lastSeen.getOrDefault(id, now) > ABSENT_MS) {
                     String name = group.names.getOrDefault(id, "?");
                     remove(group, id);
                     tell(group, Component.translatable("party.solo_leveling.absent", name));
                  }
               }
            }
            if (group.size() > 1 && GROUPS.containsKey(group.id)) {
               push(group);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Group group = of(player);
         if (group != null) {
            group.names.put(player.getUUID(), player.getGameProfile().getName());
            group.lastSeen.put(player.getUUID(), System.currentTimeMillis());
            push(group);
         } else {
            send(player);
         }
         // a hunter who was watching a fight that has since ended (or a server that restarted)
         int watching = Sys.data(player).num("party.spec");
         if (watching != 0 && (byId(watching) == null || byId(watching).engaged == 0)) {
            restore(player);
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      UUID id = event.getEntity().getUUID();
      for (Iterator<Pending> it = PROMPTS.values().iterator(); it.hasNext();) {
         Pending pending = it.next();
         if (pending.target().equals(id)) {
            it.remove();
         }
      }
      Group group = of(id);
      if (group == null) {
         return;
      }
      // someone who has gone is not waited for
      if (!starterGone(group, id) && group.check != null && group.check.answers.getOrDefault(id, 0) == WAITING) {
         group.check.answers.remove(id);
         settle(group);
      }
      if (id.equals(group.leader)) {
         boolean others = false;
         for (ServerPlayer member : online(group)) {
            others |= !member.getUUID().equals(id);
         }
         if (others) {
            passLead(group);
            dirty();
         }
      }
      push(group);
   }

   // ---------------------------------------------------------------- saved with the world

   /** Parties outlive a restart: who is in which, and who leads. */
   static final class Store extends SavedData {
      static final SavedData.Factory<Store> TYPE = new SavedData.Factory<>(Store::new, (tag, registries) -> {
         read(tag);
         return new Store();
      });

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         ListTag list = new ListTag();
         for (Group group : GROUPS.values()) {
            CompoundTag g = new CompoundTag();
            g.putInt("id", group.id);
            g.putUUID("leader", group.leader);
            ListTag members = new ListTag();
            for (UUID id : group.members) {
               CompoundTag m = new CompoundTag();
               m.putUUID("id", id);
               m.putString("name", group.names.getOrDefault(id, "?"));
               members.add(m);
            }
            g.put("members", members);
            list.add(g);
         }
         tag.put("groups", list);
         tag.putInt("next", nextGroup);
         return tag;
      }
   }

   static void read(CompoundTag tag) {
      reset();
      nextGroup = Math.max(1, tag.getInt("next"));
      long now = System.currentTimeMillis();
      ListTag list = tag.getList("groups", 10);
      for (int i = 0; i < list.size(); i++) {
         CompoundTag g = list.getCompound(i);
         Group group = new Group(g.getInt("id"));
         ListTag members = g.getList("members", 10);
         for (int j = 0; j < members.size() && j < MAX_SIZE; j++) {
            CompoundTag m = members.getCompound(j);
            UUID id = m.getUUID("id");
            if (!OF.containsKey(id)) {
               group.members.add(id);
               group.names.put(id, m.getString("name"));
               group.lastSeen.put(id, now);
               OF.put(id, group);
            }
         }
         if (!group.members.isEmpty()) {
            group.leader = g.hasUUID("leader") && group.members.contains(g.getUUID("leader")) ? g.getUUID("leader") : group.members.getFirst();
            GROUPS.put(group.id, group);
            nextGroup = Math.max(nextGroup, group.id + 1);
         }
      }
   }

   private static void dirty() {
      if (server != null) {
         server.overworld().getDataStorage().computeIfAbsent(Store.TYPE, "solo_leveling_parties").setDirty();
      }
   }

   /** Forgets everything in memory. Between worlds, and in the self-test. */
   static void reset() {
      GROUPS.clear();
      OF.clear();
      PROMPTS.clear();
      REFUSED.clear();
      DAMAGE.clear();
      nextGroup = 1;
   }

   @SubscribeEvent
   public static void onStarted(ServerStartedEvent event) {
      reset();
      server = event.getServer();
      // reading the file fills the tables
      server.overworld().getDataStorage().computeIfAbsent(Store.TYPE, "solo_leveling_parties");
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      reset();
      server = null;
   }
}
