package com.sololeveling;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/** The story's part of the self-test (docs/story/BUILDING.md, section 3): what a hunter reads, keeps, shows and is sent. Never prints a word of a piece. */
final class SelfTestLore {
   private final ServerLevel level;
   private final FakePlayer player;
   private final BiConsumer<String, Boolean> check;
   private final Map<UUID, ServerPlayer> all = new HashMap<>();

   private record Sent(ServerPlayer to, CustomPacketPayload what) {
   }

   private final List<Sent> sent = new ArrayList<>();

   SelfTestLore(ServerLevel level, FakePlayer player, BiConsumer<String, Boolean> check) {
      this.level = level;
      this.player = player;
      this.check = check;
   }

   private long got(ServerPlayer to, Class<?> kind) {
      return this.sent.stream().filter(s -> s.to == to && kind.isInstance(s.what)).count();
   }

   private static String resource(String path) throws java.io.IOException {
      try (var in = Lore.class.getResourceAsStream(path)) {
         return new String(in.readAllBytes(), StandardCharsets.UTF_8);
      }
   }

   void run() throws java.io.IOException {
      var sendWas = Lore.send;
      var lookupWas = Party.lookup;
      Party.reset();
      Lore.send = (to, what) -> this.sent.add(new Sent(to, what));
      Party.lookup = this.all::get;
      try {
         this.source();
         this.marks();
         this.floors();
         this.leaves();
         this.two();
         this.letters();
         this.last();
      } finally {
         Lore.send = sendWas;
         Party.lookup = lookupWas;
         Party.reset();
      }
   }

   private void source() throws java.io.IOException {
      this.check.accept("124 pieces, each number once, and the numbers are where they were on the first day", Lore.PIECES.size() == 124
         && Lore.PIECES.values().stream().map(Lore.Piece::number).distinct().count() == 124 && Lore.number("l01") == 0 && Lore.number("c01") == 64 && Lore.number("v33") == 160
         && Lore.number("h26") == 217 && Lore.number("f20") == 275 && Lore.number("z3") == 322 && Lore.number("e16") == 399);
      JsonObject words = JsonParser.parseString(resource("/assets/solo_leveling_lore/lang/en_us.json")).getAsJsonObject();
      boolean said = true, signs = true, hidden = false;
      for (Lore.Piece p : Lore.PIECES.values()) {
         said &= words.has(p.key() + ".title") && words.has(p.key() + ".by") && words.has(p.key() + ".text") && !words.get(p.key() + ".text").getAsString().isBlank();
         if (p.form().equals("sign")) {
            String[] lines = words.get(p.key() + ".text").getAsString().split("\n");
            signs &= lines.length <= 4 && java.util.Arrays.stream(lines).allMatch(l -> l.length() <= 15);
         }
      }
      for (var e : words.entrySet()) {
         for (String name : new String[]{"Hollow Crown", "Greywaste", "Dreadmere"}) {
            hidden |= e.getValue().getAsString().contains(name);
         }
      }
      this.check.accept("every piece has its title, writer and words, and every sign fits a sign", said && signs);
      this.check.accept("no old name in any of it", !hidden);
      boolean kept = Lore.QUESTIONS.size() == 11;
      String file = resource("/assets/solo_leveling_lore/lang/en_us.json") + resource("/assets/solo_leveling/lang/en_us.json");
      for (Lore.Question q : Lore.QUESTIONS) {
         kept &= !q.answer().isBlank() && !q.nudge().isBlank() && !file.contains(JsonParser.parseString(new com.google.gson.Gson().toJson(q.answer())).getAsString()) && !file.contains(q.nudge());
      }
      this.check.accept("eleven questions, and neither hint nor answer stands in a language file", kept);
   }

   private void marks() {
      FakePlayer a = SelfTest.hunter(this.level, "LoreAsh", this.player, this.all);
      PlayerData data = Sys.data(a);
      this.check.accept("a new hunter's Records are empty", Lore.have(data, (char)0) == 0 && Lore.count((char)0) > 0 && !Lore.all(data, 'f'));
      Lore.by(a, "read", "f03");
      Lore.by(a, "read", "e16");
      Lore.by(a, "give", "l02");
      this.check.accept("given is not read, read is both", Lore.has(data, Lore.PIECES.get("l02")) && !Lore.read(data, Lore.PIECES.get("l02")) && Lore.read(data, Lore.PIECES.get("f03"))
         && Lore.has(data, Lore.PIECES.get("f03")) && Lore.read(data, Lore.PIECES.get("e16")) && Lore.PIECES.values().stream().filter(p -> Lore.has(data, p)).count() == 3);
      this.check.accept("a piece given lies in the hunter's bag as paper", a.getInventory().contains(s -> Lore.of(s) == Lore.PIECES.get("l02")));
      // saved and loaded, and handed on at death
      CompoundTag saved = (CompoundTag)PlayerData.CODEC.codec().encodeStart(NbtOps.INSTANCE, data).getOrThrow();
      PlayerData again = PlayerData.CODEC.codec().parse(NbtOps.INSTANCE, saved).getOrThrow();
      this.check.accept("the marks are saved", Lore.PIECES.values().stream().allMatch(p -> Lore.has(data, p) == Lore.has(again, p) && Lore.read(data, p) == Lore.read(again, p)));
      FakePlayer reborn = SelfTest.hunter(this.level, "LoreReborn", this.player, this.all);
      a.setData(SoloLeveling.DATA, data);
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone(reborn, a, true));
      this.check.accept("the marks outlive the hunter", Lore.read(Sys.data(reborn), Lore.PIECES.get("f03")) && Lore.read(Sys.data(reborn), Lore.PIECES.get("e16")));
      // a later version with one piece more in the middle of the list
      Map<String, Lore.Piece> later = Lore.parse(JsonParser.parseString("{\"pieces\":[{\"id\":\"f01\",\"form\":\"book\",\"built\":true},{\"id\":\"f03\",\"form\":\"book\",\"built\":true},"
         + "{\"id\":\"f21\",\"form\":\"book\",\"built\":true},{\"id\":\"e16\",\"form\":\"book\",\"built\":true}]}").getAsJsonObject());
      this.check.accept("a new piece in the middle of the list moves no mark", Lore.read(again, later.get("f03")) && Lore.read(again, later.get("e16")) && !Lore.read(again, later.get("f21")) && !Lore.read(again, later.get("f01")));
      Lore.by(a, "forget", "all");
      this.check.accept("an operator can take them all back", Lore.PIECES.values().stream().noneMatch(p -> Lore.has(data, p)));
      Lore.by(a, "read", "all");
      this.check.accept("an operator can give them all, and then every set is full", Lore.all(data, (char)0) && Lore.floors(data, 1, 20) && Lore.reads(data, (char)0) == Lore.count((char)0));
      Lore.by(a, "forget", "f07");
      this.check.accept("with one taken back the set is not full", !Lore.all(data, 'f') && !Lore.floors(data, 1, 10) && Lore.floors(data, 11, 20));
   }

   private void floors() {
      FakePlayer a = SelfTest.hunter(this.level, "LoreBryn", this.player, this.all), b = SelfTest.hunter(this.level, "LoreCole", this.player, this.all);
      boolean once = true, own = true;
      for (int f = 1; f <= Floors.FLOORS; f++) {
         Lore.Piece piece = Lore.of(Lore.floorPiece(a, f));
         once &= piece != null && piece.floor() == f && Lore.has(Sys.data(a), piece) && !Lore.read(Sys.data(a), piece) && Lore.floorPiece(a, f).isEmpty();
         own &= piece != null && !Lore.has(Sys.data(b), piece);
      }
      this.check.accept("each of the 20 floors gives its page once, and to its own hunter", once && own);
      Lore.forget(a, Lore.PIECES.get("f05"));
      this.check.accept("a hunter without a floor's page gets it on a later clear", Lore.of(Lore.floorPiece(a, 5)) == Lore.PIECES.get("f05"));
      // the paper: opened from the hand by the server, never as the game's own empty book
      ItemStack paper = Lore.stack(Lore.PIECES.get("f05"));
      this.sent.clear();
      a.setItemInHand(InteractionHand.MAIN_HAND, paper);
      var click = new PlayerInteractEvent.RightClickItem(a, InteractionHand.MAIN_HAND);
      Lore.onUse(click);
      this.check.accept("a click with the paper opens its page, on that hunter's screen only, and it is read", click.isCanceled() && this.got(a, Net.LorePage.class) == 1 && this.got(b, Net.LorePage.class) == 0
         && Lore.read(Sys.data(a), Lore.PIECES.get("f05")) && !Lore.read(Sys.data(b), Lore.PIECES.get("f05")) && a.getMainHandItem() == paper);
      a.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.WRITTEN_BOOK));
      var plain = new PlayerInteractEvent.RightClickItem(a, InteractionHand.MAIN_HAND);
      Lore.onUse(plain);
      this.check.accept("a player's own book is left alone", !plain.isCanceled());
      // the last floor's page is addressed to one hunter
      this.sent.clear();
      b.setItemInHand(InteractionHand.MAIN_HAND, Lore.stack(Lore.PIECES.get("f20")));
      Lore.onUse(new PlayerInteractEvent.RightClickItem(b, InteractionHand.MAIN_HAND));
      this.check.accept("somebody else's last page stays shut", this.got(b, Net.LorePage.class) == 0 && !Lore.has(Sys.data(b), Lore.PIECES.get("f20")));
      a.getInventory().clearContent();
      b.getInventory().clearContent();
   }

   /** Three raids of one land give its three leaves, a fourth none of them again; each hunter has their own. */
   private void leaves() {
      if (Lore.count('l') == 0) {
         return;
      }
      FakePlayer a = SelfTest.hunter(this.level, "LoreGil", this.player, this.all), b = SelfTest.hunter(this.level, "LoreHana", this.player, this.all);
      List<Lore.Piece> got = new ArrayList<>();
      for (int i = 0; i < 4; i++) {
         got.add(Lore.leaf(a, Rings.Ring.STORMBELT));
      }
      this.check.accept("three raids in one land give its three leaves, a fourth one from further out", got.stream().distinct().count() == 4
         && got.subList(0, 3).stream().allMatch(p -> p.ring().equals("feverwold")) && got.get(3).ring().equals("palereach"));
      this.check.accept("the leaf is in the bag and in the Records, not yet read", got.stream().allMatch(p -> Lore.has(Sys.data(a), p) && !Lore.read(Sys.data(a), p))
         && a.getInventory().items.stream().filter(s -> got.contains(Lore.of(s))).count() == 4);
      this.check.accept("somebody else in the party starts at the first", Lore.reads(Sys.data(b), 'l') == 0 && Lore.leaf(b, Rings.Ring.STORMBELT) == got.getFirst());
      int more = 0;
      while (Lore.leaf(a, Rings.Ring.SPIRE_GROUNDS) != null) {
         more++;
      }
      this.check.accept("fifteen in all, and then no more", more == 11 && Lore.have(Sys.data(a), 'l') == 15);
      Raids.offer(b, new Raids.Info("minecraft:leaf_test", 0, 1, 0, false));
      Raids.enter(b);
      int had = Lore.have(Sys.data(b), 'l');
      Raids.finish(b, true);
      int now = Lore.have(Sys.data(b), 'l');
      Raids.offer(b, new Raids.Info("minecraft:leaf_test", 0, 1, 0, false));
      Raids.enter(b);
      Raids.finish(b, false);
      this.check.accept("a raid that is cleared pays one, a raid that is left pays none", now == had + 1 && Lore.have(Sys.data(b), 'l') == now);
   }

   private void two() {
      FakePlayer a = SelfTest.hunter(this.level, "LoreDara", this.player, this.all), b = SelfTest.hunter(this.level, "LoreEli", this.player, this.all), c = SelfTest.hunter(this.level, "LoreFinn", this.player, this.all);
      Party.create(a);
      Party.join(b, Party.of(a));
      Lore.Piece piece = Lore.PIECES.get("f12");
      Lore.open(a, piece);
      this.sent.clear();
      this.check.accept("what one hunter reads, the other has not", Lore.read(Sys.data(a), piece) && !Lore.has(Sys.data(b), piece));
      this.check.accept("a page cannot be held up by somebody who has not read it", Lore.show(b, piece.number()) == 0 && Lore.show(a, Lore.number("f13")) == 0 && this.sent.isEmpty());
      this.check.accept("a page held up is seen by the party and by nobody else", Lore.show(a, piece.number()) == 1 && this.got(b, Net.LoreHeld.class) == 1 && this.got(c, Net.LoreHeld.class) == 0
         && this.got(a, Net.LoreHeld.class) == 0 && this.got(b, Net.LorePage.class) == 0 && !Lore.has(Sys.data(b), piece));
      this.check.accept("and says that the friend has not been on that floor", this.sent.stream().anyMatch(s -> s.what instanceof Net.LoreHeld h && h.far() && h.piece() == piece.number()));
      this.check.accept("only one in ten seconds", Lore.show(a, piece.number()) == 0);
      this.check.accept("a stranger cannot look", !Lore.look(c) && this.got(c, Net.LorePage.class) == 0);
      this.check.accept("the friend may look, once, and has then read it", Lore.look(b) && this.got(b, Net.LorePage.class) == 1 && Lore.read(Sys.data(b), piece) && !Lore.look(b));
      Lore.by(a, "read", "f20");
      Lore.by(a, "read", "z1");
      this.check.accept("the last pages are nobody's to show", !Lore.PIECES.get("f20").shareable() && !Lore.PIECES.get("z1").shareable() && !Lore.PIECES.get("z2").shareable() && !Lore.PIECES.get("z3").shareable()
         && Lore.show(a, Lore.number("f20")) == 0 && Lore.show(a, Lore.number("z1")) == 0);
      this.sent.clear();
      Lore.again(b, Lore.number("f12"));
      Lore.again(b, Lore.number("f14"));
      this.check.accept("the Records open what is in them and nothing else", this.got(b, Net.LorePage.class) == 1);
      Party.reset();
   }

   private long pages(ServerPlayer of) {
      return of.getInventory().items.stream().filter(s -> Lore.of(s) == Lore.PIECES.get("z1")).count();
   }

   /** The last pages, each hunter's own. The word itself is not written here either: it is found by its hash among the ordinary words. */
   private void last() throws java.io.IOException {
      FakePlayer a = SelfTest.hunter(this.level, "LoreElm", this.player, this.all), b = SelfTest.hunter(this.level, "LoreFir", this.player, this.all), old = SelfTest.hunter(this.level, "LoreOak", this.player, this.all);
      JsonObject words = JsonParser.parseString(resource("/assets/solo_leveling_lore/lang/en_us.json")).getAsJsonObject();
      Lore.Piece z1 = Lore.PIECES.get("z1"), z2 = Lore.PIECES.get("z2"), z3 = Lore.PIECES.get("z3");
      String one = words.get(z1.key() + ".text").getAsString(), two = words.get(z2.key() + ".text").getAsString(), three = words.get(z3.key() + ".text").getAsString();
      boolean never = !LoreEnd.due(a);
      for (ServerPlayer p : List.of(a, b, old)) {
         Sys.data(p).time("descent.mine", 1L << Floors.FLOORS - 1);
      }
      LoreEnd.won(a, 2);
      LoreEnd.won(b, 2);
      boolean early = LoreEnd.due(a) || LoreEnd.due(b) || Lore.has(Sys.data(a), z1);
      Sys.data(a).time("lore.end.due", this.level.getGameTime());
      this.check.accept("the page after the last floor comes a minute later, not before and not without the floor", never && !early && LoreEnd.due(a) && Lore.has(Sys.data(a), z1) && this.pages(a) == 1);
      this.check.accept("once, also after a second win, and the other hunter's has its own time", !LoreEnd.due(a) && this.again(a) && this.pages(a) == 1 && this.pages(b) == 0 && !Lore.has(Sys.data(b), z1));
      this.check.accept("whoever won it before there was a page gets it now, once", LoreEnd.due(old) && !LoreEnd.due(old) && this.pages(old) == 1);
      String mine = LoreEnd.words(z1, one, Sys.data(a), "A", null), his = LoreEnd.words(z1, one, Sys.data(old), "A", null);
      this.check.accept("it counts who was there, in words", mine.contains("\nVisitors: two.\n") && his.contains("\nVisitors: one.\n") && !mine.contains("*") && !his.contains("*"));
      String letter = LoreEnd.words(z2, two, Sys.data(a), "A", null);
      this.check.accept("the letter has one half, without its heading", !letter.contains("**") && !letter.contains("---") && !letter.isBlank() && two.endsWith(letter) && letter.length() < two.length() * 2 / 3);

      String word = java.util.Arrays.stream(words.get("lore.solo_leveling.h24.text").getAsString().split("\\P{L}+")).filter(LoreEnd::right).findFirst().orElse("");
      boolean told = false;
      for (String file : new String[]{"/assets/solo_leveling_lore/lang/en_us.json", "/assets/solo_leveling/lang/en_us.json", "/data/solo_leveling/lore/questions.json"}) {
         told |= java.util.Arrays.stream(resource(file).split("\\P{L}+")).anyMatch(w -> !w.isEmpty() && Character.isUpperCase(w.charAt(0)) && LoreEnd.right(w));
      }
      this.check.accept("no text gives the name away", !word.isEmpty() && !told);
      this.check.accept("letters only, no case: three spellings are right", LoreEnd.right(word) && LoreEnd.right("  " + word.toUpperCase(java.util.Locale.ROOT) + " ") && LoreEnd.right("\"" + word.charAt(0) + "." + word.substring(1) + "!\""));
      this.check.accept("another word, more letters and no letters are wrong", !LoreEnd.right("") && !LoreEnd.right("?!") && !LoreEnd.right(word + "s") && !LoreEnd.right("King " + word) && !LoreEnd.right("king"));
      this.sent.clear();
      int before = Lore.have(Sys.data(b), (char)0), all = Lore.count((char)0);
      boolean wrong = !LoreEnd.call(b, "nobody") && this.sent.isEmpty() && !Lore.has(Sys.data(b), z3);
      boolean right = LoreEnd.call(b, " " + word + ".");
      this.check.accept("a wrong name opens nothing, the right one the page, for that hunter alone", wrong && right && Lore.read(Sys.data(b), z3) && !Lore.has(Sys.data(a), z3) && this.got(b, Net.LorePage.class) == 1
         && this.sent.stream().allMatch(s -> s.to == b));
      this.check.accept("the porter's line comes with it, before it, and stands in no language file", this.sent.stream().filter(s -> s.what instanceof Net.LoreLetter l && l.question() == 0 && l.answer() && l.text().equals(Lore.STONE)).count() == 1
         && this.sent.getLast().what instanceof Net.LorePage && Lore.STONE.length() > 20 && !resource("/assets/solo_leveling_lore/lang/en_us.json").contains(Lore.STONE));
      String page = LoreEnd.words(z3, three, Sys.data(b), "Li$a\\1", Lore.STONE);
      this.check.accept("the page has the name as a stone has it, and the finder's", page.contains("\n" + word.toUpperCase(java.util.Locale.ROOT) + "\n") && page.contains("Li$a\\1") && !page.contains("(") && page.endsWith("*" + Lore.STONE + "*"));
      this.check.accept("the Records count neither it nor the lack of it", Lore.have(Sys.data(b), (char)0) == before && Lore.count((char)0) == all && Lore.PIECES.values().stream().filter(Lore.Piece::built).count() == all + 1);
      this.sent.clear();
      Lore.again(b, z3.number());
      Lore.again(a, z3.number());
      this.check.accept("it can be read again, by its finder only", this.got(b, Net.LorePage.class) == 1 && this.got(b, Net.LoreLetter.class) == 1 && this.sent.stream().allMatch(s -> s.to == b));
      this.check.accept("every other piece says to everybody what is written", LoreEnd.words(Lore.PIECES.get("f12"), "(the name) *a*", Sys.data(b), "B", "x").equals("(the name) *a*"));
      for (ServerPlayer p : List.of(a, b, old)) {
         p.getInventory().clearContent();
      }
   }

   private boolean again(ServerPlayer player) {
      LoreEnd.won(player, 3);
      return !LoreEnd.due(player);
   }

   private void letters() {
      FakePlayer a = SelfTest.hunter(this.level, "LoreGale", this.player, this.all), b = SelfTest.hunter(this.level, "LoreHolt", this.player, this.all);
      boolean shut = true, hint = true, opens = true, own = true, dead = true;
      int live = 0;
      for (Lore.Question q : Lore.QUESTIONS) {
         this.sent.clear();
         Lore.by(a, "forget", "all");
         Lore.nudge(a, q.n());
         Lore.envelope(a, q.n());
         shut &= this.sent.isEmpty();
         for (Lore.Piece p : q.pieces().subList(0, q.pieces().size() - 1)) {
            Lore.by(a, "read", p.id());
         }
         Lore.by(a, "give", q.pieces().getLast().id()); // in the Records, but never opened
         this.sent.clear();
         Lore.envelope(a, q.n());
         shut &= this.sent.isEmpty() && !Lore.opened(Sys.data(a), q.n());
         Lore.nudge(a, q.n());
         if (!q.live()) {
            Lore.by(a, "read", q.pieces().getLast().id());
            Lore.envelope(a, q.n());
            dead &= this.sent.isEmpty();
            continue;
         }
         live++;
         hint &= this.sent.size() == 1 && this.sent.getFirst().what instanceof Net.LoreLetter l && !l.answer() && l.text().equals(q.nudge());
         this.sent.clear();
         Lore.by(a, "read", q.pieces().getLast().id());
         Lore.envelope(a, q.n());
         Lore.envelope(b, q.n());
         opens &= this.sent.size() == 1 && this.sent.getFirst().to == a && this.sent.getFirst().what instanceof Net.LoreLetter l && l.answer() && l.text().equals(q.answer()) && Lore.opened(Sys.data(a), q.n());
         own &= !Lore.opened(Sys.data(b), q.n());
      }
      this.check.accept("no envelope opens before every piece is read, not even with the last one unopened in the bag", shut);
      this.check.accept("the porter's hint comes with the first piece", hint);
      this.check.accept("the envelope opens after the last piece (" + live + " questions can be asked in this build)", opens);
      this.check.accept("another hunter's envelope stays shut", own);
      this.check.accept("a question whose pieces are not all there yet is not asked", dead);
      a.getInventory().clearContent();
   }
}
