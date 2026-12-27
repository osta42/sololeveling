package com.sololeveling;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What a hunter has found to read (docs/story/BUILDING.md). The pieces come from docs/story/PIECES.md by tools/GenLore.java; the words
 * stand in the language file, the answers to the eleven questions only in this side's data.
 *
 * <p>Two marks for each piece, kept in the hunter's own data: <b>have</b> (it is in their Records, whatever becomes of the paper) and
 * <b>read</b> (they opened it). Bits are by the piece's own number for ever ({@link #number}), never by its place in the list.
 * Everything here is each hunter's own; nothing goes to chat or to the log.
 */
public final class Lore {
   /** The sets by the letter of their pieces' ids, in the order of {@link #number}: FOR EVER, only add at the end. */
   public static final String SETS = "lcvhfze";
   static final String HAVE = "lore.have", READ = "lore.read", OPENED = "lore.opened", SOLVED = "lore.solved", MARK = "solo_leveling:lore";
   /** A page is held up for ten seconds, and at most one in ten seconds. */
   static final int HELD_TICKS = 200;

   /** One thing to read. {@code at}: how it reaches a hunter (floor, raid, house, camp, ash, town, last); {@code built}: this build has a way to it. */
   public record Piece(String id, String form, String at, int floor, String ring, String item, boolean built, String spot) {
      public char set() {
         return this.id.charAt(0);
      }

      public int number() {
         return Lore.number(this.id);
      }

      public String key() {
         return "lore.solo_leveling." + this.id;
      }

      public Component title() {
         return Component.translatable(this.key() + ".title");
      }

      /** Whether a hunter may show it to the party: not the last pages, nor the one on the last floor. */
      public boolean shareable() {
         return this.set() != 'z' && !this.id.equals("f20");
      }
   }

   /** A question of the quest book: solved by reading its pieces. */
   public record Question(int n, List<Piece> pieces, String nudge, String answer) {
      /** Every piece it asks for can be found in this build. */
      public boolean live() {
         return this.pieces.stream().allMatch(Piece::built);
      }
   }

   public static final Map<String, Piece> PIECES = parse(json("pieces.json"));
   private static final Map<Integer, Piece> BY_NUMBER = new HashMap<>();
   public static final List<Question> QUESTIONS = questions(json("questions.json"), PIECES);
   /** What the porter adds under the king's stone, for its finder only: letter 0. */
   static final String STONE = text(json("questions.json"), "stone");

   static {
      PIECES.values().forEach(p -> BY_NUMBER.put(p.number(), p));
   }

   /** How a packet leaves; the self-test listens in. */
   static BiConsumer<ServerPlayer, CustomPacketPayload> send = PacketDistributor::sendToPlayer;

   private Lore() {
   }

   private static JsonObject json(String file) {
      try (InputStream in = Lore.class.getResourceAsStream("/data/solo_leveling/lore/" + file); Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
         return JsonParser.parseReader(reader).getAsJsonObject();
      } catch (IOException e) {
         throw new IllegalStateException(e);
      }
   }

   static Map<String, Piece> parse(JsonObject json) {
      Map<String, Piece> pieces = new LinkedHashMap<>();
      for (JsonElement e : json.getAsJsonArray("pieces")) {
         JsonObject o = e.getAsJsonObject();
         String id = o.get("id").getAsString();
         Piece piece = new Piece(id, text(o, "form"), text(o, "at"), o.has("floor") ? o.get("floor").getAsInt() : 0, text(o, "ring"), text(o, "item"), o.get("built").getAsBoolean(), text(o, "spot"));
         if (pieces.put(id, piece) != null) {
            throw new IllegalStateException("the piece " + id + " is there twice");
         }
      }
      return java.util.Collections.unmodifiableMap(pieces);
   }

   private static List<Question> questions(JsonObject json, Map<String, Piece> pieces) {
      List<Question> list = new ArrayList<>();
      for (JsonElement e : json.getAsJsonArray("questions")) {
         JsonObject o = e.getAsJsonObject();
         List<Piece> needs = new ArrayList<>();
         JsonArray ids = o.getAsJsonArray("pieces");
         for (JsonElement id : ids) {
            Piece piece = pieces.get(id.getAsString());
            needs.add(piece);
         }
         list.add(new Question(o.get("n").getAsInt(), List.copyOf(needs), text(o, "nudge"), text(o, "answer")));
      }
      return List.copyOf(list);
   }

   private static String text(JsonObject o, String key) {
      return o.has(key) ? o.get(key).getAsString() : "";
   }

   /** A piece's number for ever: 64 for each set, so that a new piece never moves an old one. */
   public static int number(String id) {
      return SETS.indexOf(id.charAt(0)) * 64 + Integer.parseInt(id.substring(1)) - 1;
   }

   public static Piece byNumber(int number) {
      return BY_NUMBER.get(number);
   }

   public static Question question(int n) {
      return n >= 1 && n <= QUESTIONS.size() ? QUESTIONS.get(n - 1) : null;
   }

   // ---------------------------------------------------------------- what a hunter has

   private static boolean bit(PlayerData data, String key, int number) {
      long[] words = data.extra.getLongArray(key);
      return number >> 6 < words.length && (words[number >> 6] >> (number & 63) & 1L) != 0L;
   }

   /** Sets or clears one mark; true if that changed anything. */
   private static boolean bit(PlayerData data, String key, int number, boolean on) {
      if (bit(data, key, number) == on) {
         return false;
      }
      BitSet bits = BitSet.valueOf(data.extra.getLongArray(key));
      bits.set(number, on);
      data.extra.putLongArray(key, bits.toLongArray());
      return true;
   }

   /** It is in the hunter's Records. Works on either side. */
   public static boolean has(PlayerData data, Piece piece) {
      return bit(data, HAVE, piece.number());
   }

   public static boolean read(PlayerData data, Piece piece) {
      return bit(data, READ, piece.number());
   }

   /** Counts among all: the one page that answers a riddle is asked of nobody and told of nowhere (the king's stone, LoreEnd). */
   private static boolean asked(Piece piece, char set) {
      return piece.built() && (set == 0 ? !piece.id().equals("z3") : piece.set() == set);
   }

   /** How many pieces of a set (0: of all) this build has. */
   public static int count(char set) {
      return (int)PIECES.values().stream().filter(p -> asked(p, set)).count();
   }

   public static int have(PlayerData data, char set) {
      return (int)PIECES.values().stream().filter(p -> asked(p, set) && has(data, p)).count();
   }

   public static int reads(PlayerData data, char set) {
      return (int)PIECES.values().stream().filter(p -> asked(p, set) && read(data, p)).count();
   }

   /** Every piece of the set that this build has is read (0: of all sets). Never true for a set with nothing in it. */
   public static boolean all(PlayerData data, char set) {
      int count = count(set);
      return count > 0 && reads(data, set) >= count;
   }

   public static boolean floors(PlayerData data, int from, int to) {
      return PIECES.values().stream().filter(p -> p.floor() >= from && p.floor() <= to).allMatch(p -> read(data, p));
   }

   /** Its pieces are read, or were when it asked for fewer: what a hunter has once worked out stays theirs. */
   public static boolean solved(PlayerData data, Question question) {
      return question != null && question.live() && ((data.num(SOLVED) >> question.n() & 1) != 0 || question.pieces().stream().allMatch(p -> read(data, p)));
   }

   /** The hunter has this question's milestone, so its page is done: the envelope stays theirs too, whatever a later build asks for. */
   static void keep(ServerPlayer player, int question) {
      PlayerData data = Sys.data(player);
      if ((data.num(SOLVED) >> question & 1) == 0) {
         data.num(SOLVED, data.num(SOLVED) | 1 << question);
         sync(player);
      }
   }

   public static boolean opened(PlayerData data, int question) {
      return (data.num(OPENED) >> question & 1) != 0;
   }

   private static void sync(ServerPlayer player) {
      player.syncData(SoloLeveling.DATA);
   }

   /** Puts a piece into the hunter's Records; true if it is new there. The note at the edge of their screen says so. */
   public static boolean give(ServerPlayer player, Piece piece) {
      PlayerData data = Sys.data(player);
      if (!bit(data, HAVE, piece.number(), true)) {
         return false;
      }
      sync(player);
      send.accept(player, new Net.LoreNote(piece.number(), have(data, (char)0), count((char)0)));
      return true;
   }

   /** The hunter opens a piece: it is theirs and read from now on, and their own screen shows it. */
   public static void open(ServerPlayer player, Piece piece) {
      give(player, piece);
      if (bit(Sys.data(player), READ, piece.number(), true)) {
         sync(player);
      }
      if (piece.id().equals("z3")) {
         send.accept(player, new Net.LoreLetter(0, true, STONE));
      }
      send.accept(player, new Net.LorePage(piece.number()));
   }

   /** Operators: takes a piece out of the Records again. */
   static boolean forget(ServerPlayer player, Piece piece) {
      PlayerData data = Sys.data(player);
      boolean changed = bit(data, HAVE, piece.number(), false) | bit(data, READ, piece.number(), false);
      for (Question question : QUESTIONS) {
         if (question.pieces().contains(piece)) {
            data.num(OPENED, data.num(OPENED) & ~(1 << question.n()));
            data.num(SOLVED, data.num(SOLVED) & ~(1 << question.n()));
            Milestones.revoke(player, "lore_q" + question.n());
         }
      }
      sync(player);
      return changed;
   }

   // ---------------------------------------------------------------- the paper itself

   /** The piece as an item in hand: a book, or the thing it is about, with the piece's name. */
   public static ItemStack stack(Piece piece) {
      ItemStack stack = new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse(piece.item().isEmpty() ? "minecraft:written_book" : piece.item())));
      CompoundTag tag = new CompoundTag();
      tag.putString(MARK, piece.id());
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
      stack.set(DataComponents.ITEM_NAME, piece.title());
      stack.set(DataComponents.LORE, new ItemLore(List.of(Component.translatable(piece.key() + ".by").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC),
         Component.translatable("lore.solo_leveling.item").withStyle(style -> style.withColor(0x4A6C88).withItalic(false)))));
      stack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, false);
      stack.set(DataComponents.MAX_STACK_SIZE, 1);
      return stack;
   }

   /** The piece a paper holds, or null for any other item. */
   public static Piece of(ItemStack stack) {
      CustomData data = stack.isEmpty() ? null : stack.get(DataComponents.CUSTOM_DATA);
      return data == null || !data.contains(MARK) ? null : PIECES.get(data.copyTag().getString(MARK));
   }

   @SubscribeEvent
   static void onUse(PlayerInteractEvent.RightClickItem event) {
      Piece piece = of(event.getItemStack());
      if (piece == null) {
         return;
      }
      event.setCanceled(true);
      event.setCancellationResult(InteractionResult.SUCCESS);
      if (event.getEntity() instanceof ServerPlayer player) {
         // somebody's own last page says nothing to a friend who picks it up
         if (piece.shareable() || has(Sys.data(player), piece)) {
            open(player, piece);
         } else {
            Sys.overlay(player, Component.translatable("lore.solo_leveling.sealed").withColor(0x9FD8FF));
         }
      }
   }

   /** The floor's piece for this hunter's own chest: once, on the first clear, or on any later one while they have not got it. */
   static ItemStack floorPiece(ServerPlayer player, int floor) {
      for (Piece piece : PIECES.values()) {
         if (piece.built() && piece.floor() == floor && !has(Sys.data(player), piece)) {
            give(player, piece);
            return stack(piece);
         }
      }
      return ItemStack.EMPTY;
   }

   /** The lands that leaves blow about in, from the centre outwards, by the names of today. */
   private static final Map<Rings.Ring, String> LANDS = new java.util.EnumMap<>(Map.of(Rings.Ring.DREADMERE, "dirgemoor", Rings.Ring.STORMBELT, "feverwold", Rings.Ring.HOLLOW_REACH, "palereach",
      Rings.Ring.ASHFIELDS, "fallows", Rings.Ring.GREENMARCH, "halemark"));

   /**
    * A raid's loose leaf: the next one of its land that this hunter has not got, else one of a land further out, else a
    * piece that found no room where it should lie. In hand, and in the Records at once. Null if there is none left.
    */
   static Piece leaf(ServerPlayer player, Rings.Ring ring) {
      PlayerData data = Sys.data(player);
      Piece next = null;
      for (Rings.Ring land : Rings.Ring.values()) {
         String name = land.ordinal() < ring.ordinal() ? null : LANDS.get(land);
         if (next == null && name != null) {
            next = PIECES.values().stream().filter(p -> p.built() && p.at().equals("raid") && p.ring().equals(name) && !has(data, p)).findFirst().orElse(null);
         }
      }
      if (next == null) {
         var carried = LoreKeep.Kept.of(player.serverLevel()).carried;
         next = PIECES.values().stream().filter(p -> carried.contains(p.id()) && !has(data, p)).findFirst().orElse(null);
      }
      if (next != null) {
         give(player, next);
         ItemStack paper = stack(next);
         if (!player.getInventory().add(paper)) {
            player.drop(paper, false);
         }
      }
      return next;
   }

   // ---------------------------------------------------------------- asked for by the hunter's own window

   /** One page held up to one hunter, until when. */
   private record Held(Piece piece, UUID by, long until) {
   }

   private static final Map<UUID, Held> HELD = new HashMap<>();
   private static final Map<UUID, Long> LAST = new HashMap<>();

   /** A piece out of the hunter's own Records. */
   static void again(ServerPlayer player, int number) {
      Piece piece = byNumber(number);
      if (piece != null && has(Sys.data(player), piece)) {
         open(player, piece);
      }
   }

   /** The porter's hint: for whoever has read one of the question's pieces. */
   static void nudge(ServerPlayer player, int n) {
      Question question = question(n);
      if (question != null && question.live() && question.pieces().stream().anyMatch(p -> read(Sys.data(player), p))) {
         send.accept(player, new Net.LoreLetter(n, false, question.nudge()));
      }
   }

   /** The envelope: only for a hunter who has read every piece themselves. */
   static void envelope(ServerPlayer player, int n) {
      Question question = question(n);
      PlayerData data = Sys.data(player);
      if (!solved(data, question)) {
         return;
      }
      if (!opened(data, n)) {
         data.num(OPENED, data.num(OPENED) | 1 << n);
         sync(player);
      }
      send.accept(player, new Net.LoreLetter(n, true, question.answer()));
   }

   /** Holds a page up to the party: a small line on their screens, for ten seconds. Returns how many see it. */
   static int show(ServerPlayer player, int number) {
      Piece piece = byNumber(number);
      Party.Group group = Party.of(player);
      long now = player.server.overworld().getGameTime();
      if (piece == null || group == null || !piece.shareable() || !read(Sys.data(player), piece)) {
         return 0;
      }
      if (now - LAST.getOrDefault(player.getUUID(), -HELD_TICKS - 1L) < HELD_TICKS) {
         Sys.overlay(player, Component.translatable("lore.solo_leveling.show.wait").withColor(0x9FD8FF));
         return 0;
      }
      int seen = 0;
      for (ServerPlayer mate : Party.online(group)) {
         if (mate != player) {
            HELD.put(mate.getUUID(), new Held(piece, player.getUUID(), now + HELD_TICKS + 20L));
            send.accept(mate, new Net.LoreHeld(player.getScoreboardName(), number, !been(mate, piece)));
            seen++;
         }
      }
      if (seen > 0) {
         LAST.put(player.getUUID(), now);
      }
      Sys.overlay(player, Component.translatable(seen > 0 ? "lore.solo_leveling.show.done" : "lore.solo_leveling.show.nobody").withColor(0x9FD8FF));
      return seen;
   }

   /** The hunter wants to see the page that is held up to them. */
   static boolean look(ServerPlayer player) {
      Held held = HELD.remove(player.getUUID());
      ServerPlayer by = held == null ? null : Party.lookup.apply(held.by());
      if (held == null || player.server.overworld().getGameTime() > held.until() || by == null || !Party.sameParty(player, by)) {
         return false;
      }
      open(player, held.piece());
      return true;
   }

   /** Whether this hunter has been where a piece comes from, so that nobody is told of a place by surprise. */
   static boolean been(ServerPlayer player, Piece piece) {
      PlayerData data = Sys.data(player);
      if (has(data, piece)) {
         return true;
      }
      return switch (piece.at()) {
         case "floor" -> Floors.claimed(data, piece.floor());
         case "raid" -> piece.ring().equals("halemark") || reached(player, "land_" + switch (piece.ring()) {
            case "fallows" -> 10;
            case "palereach" -> 30;
            case "feverwold" -> 60;
            default -> 85;
         });
         case "house", "town", "camp" -> reached(player, "fog_passed");
         default -> false;
      };
   }

   private static boolean reached(ServerPlayer player, String milestone) {
      AdvancementHolder holder = player.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "milestone/" + milestone));
      return holder != null && player.getAdvancements().getOrStartProgress(holder).isDone();
   }

   @SubscribeEvent
   static void onLeave(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
      HELD.remove(event.getEntity().getUUID());
      LAST.remove(event.getEntity().getUUID());
   }

   // ---------------------------------------------------------------- operators

   /** The pieces a word names: one id, a set's letter, or all of them. */
   static List<Piece> named(String word) {
      if (word.equals("all")) {
         return List.copyOf(PIECES.values());
      }
      Piece one = PIECES.get(word);
      return one != null ? List.of(one) : word.length() == 1 ? PIECES.values().stream().filter(p -> p.set() == word.charAt(0)).toList() : List.of();
   }

   /** /system lore list|give|read|forget: answers in ids and numbers only, never in words out of a piece. */
   static void commands(net.neoforged.neoforge.event.RegisterCommandsEvent event) {
      var lore = net.minecraft.commands.Commands.literal("lore");
      lore.then(net.minecraft.commands.Commands.literal("list").then(net.minecraft.commands.Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.player()).executes(c -> {
         PlayerData data = Sys.data(net.minecraft.commands.arguments.EntityArgument.getPlayer(c, "target"));
         for (char set : SETS.toCharArray()) {
            String ids = String.join(" ", PIECES.values().stream().filter(p -> p.set() == set && has(data, p)).map(p -> read(data, p) ? p.id() : "(" + p.id() + ")").toList());
            c.getSource().sendSuccess(() -> Component.literal(set + " " + have(data, set) + "/" + count(set) + ": " + (ids.isEmpty() ? "-" : ids)), false);
         }
         return have(data, (char)0);
      })));
      for (String verb : new String[]{"give", "read", "forget"}) {
         lore.then(net.minecraft.commands.Commands.literal(verb).then(net.minecraft.commands.Commands.argument("target", net.minecraft.commands.arguments.EntityArgument.player())
            .then(net.minecraft.commands.Commands.argument("piece", com.mojang.brigadier.arguments.StringArgumentType.word())
               .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.stream.Stream.concat(java.util.stream.Stream.of("all"), PIECES.keySet().stream()), b))
               .executes(c -> {
                  ServerPlayer player = net.minecraft.commands.arguments.EntityArgument.getPlayer(c, "target");
                  int changed = by(player, verb, com.mojang.brigadier.arguments.StringArgumentType.getString(c, "piece"));
                  c.getSource().sendSuccess(() -> Component.literal(verb + ": " + changed), false);
                  return changed;
               }))));
      }
      event.getDispatcher().register(net.minecraft.commands.Commands.literal("system").requires(s -> s.hasPermission(2)).then(lore));
   }

   /** give: into the Records and as paper in hand (one piece only); read: marked as read, without opening it; forget: gone. */
   static int by(ServerPlayer player, String verb, String word) {
      List<Piece> pieces = named(word);
      PlayerData data = Sys.data(player);
      int changed = 0;
      for (Piece piece : pieces) {
         switch (verb) {
            case "give" -> {
               changed += pieces.size() > 1 ? bit(data, HAVE, piece.number(), true) ? 1 : 0 : give(player, piece) ? 1 : 0;
               if (pieces.size() == 1 && !player.getInventory().add(stack(piece))) {
                  player.drop(stack(piece), false);
               }
            }
            case "read" -> changed += bit(data, HAVE, piece.number(), true) | bit(data, READ, piece.number(), true) ? 1 : 0;
            default -> changed += forget(player, piece) ? 1 : 0;
         }
      }
      sync(player);
      return changed;
   }

   /** For the pictures and the self-test. */
   public static long[] marks(PlayerData data) {
      return Arrays.copyOf(data.extra.getLongArray(READ), SETS.length());
   }
}
