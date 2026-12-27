package com.sololeveling;

import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import org.slf4j.Logger;

/**
 * The pieces in the real Citadel (docs/story/BUILDING.md, piece 3): all of them lie there, once, and nobody can take one.
 * {@code gradle --offline runHouseServer}, with Hollow Crown beside this mod; "[house] RESULT" in the log. Prints no word of a piece.
 */
final class HouseCheck {
   private static final Logger LOG = LogUtils.getLogger();
   private int passed, failed, tick;
   /** The Citadel's own; the camps and the ash are looked at apart. */
   private static final List<LoreKeep.Spot> HOUSE = LoreKeep.SPOTS.stream().filter(s -> s.piece().at().equals("house")).toList();
   private static final List<LoreKeep.Spot> LANDS = LoreKeep.SPOTS.stream().filter(s -> !s.piece().at().equals("house") && !s.piece().at().equals("last")).toList(); // the last letter: letter()
   private final MinecraftServer server;
   private final Runnable then;

   private HouseCheck(MinecraftServer server, Runnable then) {
      this.server = server;
      this.then = then;
   }

   static void start(MinecraftServer server, Runnable then) {
      HouseCheck check = new HouseCheck(server, then);
      for (int x = -6; x <= 5; x++) {
         for (int z = -4; z <= 8; z++) {
            server.overworld().setChunkForced(x, z, true);
         }
      }
      int[] flats = LoreKeep.middle("pale-kneel");
      server.overworld().setChunkForced(flats[0] - 4 >> 4, flats[1] + 13 >> 4, true);
      for (LoreKeep.Spot s : LANDS) {
         for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
               server.overworld().setChunkForced((s.pos().getX() >> 4) + x, (s.pos().getZ() >> 4) + z, true);
            }
         }
         server.overworld().getChunk(s.pos());
      }
      NeoForge.EVENT_BUS.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Post.class, event -> check.onTick());
   }

   private void check(String name, boolean ok) {
      if (ok) {
         this.passed++;
      } else {
         this.failed++;
      }
      LOG.info("[house] {}: {}", ok ? "PASS" : "FAIL", name);
   }

   private void onTick() {
      if (++this.tick != 100) {
         return;
      }
      try {
         this.run(this.server.overworld());
      } catch (Throwable t) {
         LOG.error("[house] FAIL crashed", t);
         this.failed++;
      }
      LOG.info("[house] RESULT {}: {} passed, {} failed", this.failed == 0 ? "PASSED" : "FAILED", this.passed, this.failed);
      this.then.run();
   }

   private static int lying(ServerLevel level) {
      LoreKeep.Kept kept = LoreKeep.Kept.of(level);
      return (int)HOUSE.stream().filter(s -> kept.at.containsKey(s.piece().id()) && LoreKeep.lies(level, kept.at.get(s.piece().id()), s)).count();
   }

   private static int all(ServerLevel level) {
      return HOUSE.stream().mapToInt(s -> LoreKeep.near(level, s.pos())).sum();
   }

   private static PlayerInteractEvent.RightClickBlock click(Player player, BlockPos pos) {
      return NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(player, InteractionHand.MAIN_HAND, pos, new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)));
   }

   /** The camps and the ash: each piece by its thing, seen from where one comes, and none lost where the ground lies otherwise. */
   private void lands(ServerLevel level, Player a) {
      LoreKeep.Kept kept = LoreKeep.Kept.of(level);
      long built = Lore.PIECES.values().stream().filter(p -> p.built() && (p.at().equals("camp") || p.at().equals("ash") || p.at().equals("town"))).count();
      this.check(built + " pieces lie at the camps, in the ash and in the valley, and each place is known", built > 0 && LANDS.size() == built);
      for (LoreKeep.Spot s : LANDS) {
         String id = s.piece().id();
         LoreKeep.near(level, s.pos());
         BlockPos at = kept.at.get(id), front = s.pos().relative(s.face());
         boolean free = level.getBlockState(front).getCollisionShape(level, front).isEmpty() && level.getBlockState(front.above()).getCollisionShape(level, front.above()).isEmpty();
         this.check(id + " lies at " + (at == null ? "no place" : at.toShortString()) + ", planned " + s.pos().toShortString() + ", its front free", s.pos().equals(at) && LoreKeep.lies(level, at, s) && free);
         if (at == null) {
            continue;
         }
         boolean kept1 = NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, at, level.getBlockState(at), a)).isCanceled();
         this.check(id + " is read by a click and stays", click(a, at).isCanceled() && Lore.read(Sys.data(a), s.piece()) && kept1 && LoreKeep.near(level, s.pos()) == 0);
         if (level.getBlockEntity(at) instanceof net.minecraft.world.level.block.entity.SignBlockEntity sign) {
            this.check(id + " is a waxed sign with words on it", sign.isWaxed() && sign.getFrontText().getMessage(0, false).getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents t
               && t.getKey().endsWith(id + ".line1"));
         }
      }
      // land that lies three blocks higher than ours, as in an older world
      LoreKeep.Spot hill = LANDS.stream().filter(s -> s.piece().at().equals("camp")).findFirst().orElseThrow();
      BlockPos at = hill.pos();
      level.removeBlockEntity(at);
      for (BlockPos p : BlockPos.betweenClosed(at.offset(-2, 0, -2), at.offset(2, 7, 2))) {
         level.setBlock(p, p.getY() < at.getY() + 3 ? Blocks.DIRT.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
      }
      LoreKeep.near(level, at);
      this.check("where the ground lies three higher, it lies three higher", at.above(3).equals(kept.at.get(hill.piece().id())) && LoreKeep.lies(level, at.above(3), hill));
   }

   private static net.minecraft.world.item.ItemStack named(String name) {
      var stack = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE);
      stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, net.minecraft.network.chat.Component.literal(name));
      return stack;
   }

   /** The last letter: nothing before the king's rest nor before its lectern stands, then on that very lectern, for each hunter. */
   private void kneel(ServerLevel level, net.minecraft.server.level.ServerPlayer a, net.minecraft.server.level.ServerPlayer b, List<Object> sent) throws ReflectiveOperationException {
      Lore.Piece piece = Lore.PIECES.get("z2");
      int[] mid = LoreKeep.middle("pale-kneel");
      // not where it is planned: as if a player had built there
      BlockPos desk = new BlockPos(mid[0] - 4, 200, mid[1] + 13);
      level.getChunk(desk);
      level.setBlock(desk.below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
      level.setBlock(desk, Blocks.LECTERN.defaultBlockState(), Block.UPDATE_CLIENTS);
      var change = Class.forName("com.hollowcrown.KneelChange").getDeclaredMethod("of", ServerLevel.class);
      change.setAccessible(true);
      Object notes = change.invoke(null, level);
      var field = notes.getClass().getDeclaredField("desk");
      field.setAccessible(true);
      Object was = field.get(notes);
      int floors = Floors.cleared(level.getServer());
      LoreKeep.Kept kept = LoreKeep.Kept.of(level);
      Floors.setCleared(level.getServer(), Floors.FLOORS);
      field.set(notes, null);
      int early = LoreKeep.near(level, desk);
      field.set(notes, desk);
      Floors.setCleared(level.getServer(), Floors.FLOORS - 1);
      early += LoreKeep.near(level, desk);
      this.check("the last letter waits for the king's rest and for its lectern", early == 0 && !kept.at.containsKey("z2") && !kept.carried.contains("z2"));
      Floors.setCleared(level.getServer(), Floors.FLOORS);
      int put = LoreKeep.near(level, desk);
      this.check("then it lies on that lectern, once", put == 1 && desk.equals(kept.at.get("z2")) && LoreKeep.at(level, desk) == piece && LoreKeep.near(level, desk) == 0);
      boolean none = !reached(a, "veda_after") && !reached(b, "veda_after");
      boolean read = click(a, desk).isCanceled() && reached(a, "veda_after") && !reached(b, "veda_after");
      this.check("each hunter reads it for themselves, and it stays", none && read && click(b, desk).isCanceled() && reached(b, "veda_after") && LoreKeep.at(level, desk) == piece
         && NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, desk, level.getBlockState(desk), a)).isCanceled());
      // the first hunter has read it, and then the lectern is gone, by whatever way there may be: whoever comes later finds it again
      Lore.forget(b, piece);
      level.removeBlockEntity(desk);
      level.setBlock(desk, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
      int again = LoreKeep.near(level, desk);
      this.check("a lectern that is gone stands there again, with the letter, for whoever comes later", again == 1 && level.getBlockState(desk).is(Blocks.LECTERN) && LoreKeep.at(level, desk) == piece
         && !reached(b, "veda_after") && click(b, desk).isCanceled() && reached(b, "veda_after") && !kept.carried.contains("z2"));
      level.removeBlockEntity(desk);
      level.setBlock(desk, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
      kept.at.remove("z2");
      kept.setDirty();
      field.set(notes, was);
      Floors.setCleared(level.getServer(), floors);
   }

   /** The great stone in the quarry: who names it, who does not, and what the others see of it. The word is found by its hash. */
   private void stone(ServerLevel level, net.minecraft.server.level.ServerPlayer a, net.minecraft.server.level.ServerPlayer b, List<Object> sent) throws java.io.IOException {
      int[] mid = LoreKeep.middle(LoreEnd.SITE);
      String words;
      try (var in = Lore.class.getResourceAsStream("/assets/solo_leveling_lore/lang/en_us.json")) {
         words = new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
      }
      String word = java.util.Arrays.stream(words.split("\\P{L}+")).filter(LoreEnd::right).findFirst().orElseThrow();
      java.util.function.Supplier<Long> flowers = () -> BlockPos.betweenClosedStream(new BlockPos(mid[0] + 18, 57, mid[1] - 5), new BlockPos(mid[0] + 22, 61, mid[1] + 5)).filter(p -> level.getBlockState(p).is(Blocks.LILY_OF_THE_VALLEY)).count();
      BlockPos low = new BlockPos(mid[0] + 23, 62, mid[1] + 1), side = new BlockPos(mid[0] + 24, 65, mid[1] - 3), top = new BlockPos(mid[0] + 23, 73, mid[1]), sign = new BlockPos(mid[0] + 22, 61, mid[1]), off = new BlockPos(mid[0] + 23, 61, mid[1] + 5);
      this.check("the great stone stands, all of it takes a name, and nothing beside it", LoreEnd.stone(level, low) && LoreEnd.stone(level, side) && LoreEnd.stone(level, top) && !LoreEnd.stone(level, off) && flowers.get() == 0);
      var before = level.getBlockState(low);
      var hand = InteractionHand.MAIN_HAND;
      Lore.Piece page = Lore.PIECES.get("z3");
      sent.clear();
      a.setItemInHand(hand, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.COBBLESTONE));
      boolean plain = !click(a, low).isCanceled() && sent.isEmpty();
      a.setItemInHand(hand, named("Nobody"));
      boolean wrong = click(a, low).isCanceled() && sent.isEmpty() && flowers.get() == 0 && !Lore.has(Sys.data(a), page);
      click(a, sign);
      boolean read = sent.stream().filter(what -> what instanceof Net.LorePage).toList().equals(List.of(new Net.LorePage(Lore.number("v22"))));
      this.check("a thing without a name does nothing, a wrong name nothing to be seen, and the sign is read with it in hand", plain && wrong && read);
      sent.clear();
      a.setItemInHand(hand, named(" " + word.toUpperCase(java.util.Locale.ROOT) + "! "));
      boolean done = click(a, side).isCanceled() && Lore.read(Sys.data(a), page) && reached(a, "king_named") && a.getMainHandItem().getCount() == 1;
      this.check("the right name: this hunter's page, the thing is not used up", done);
      this.check("the other hunter has nothing of it, the stone and its sign are as they were, and one flower stands there", !Lore.has(Sys.data(b), page) && !reached(b, "king_named") && level.getBlockState(low).equals(before)
         && LoreKeep.at(level, sign) == Lore.PIECES.get("v22") && flowers.get() == 1);
      click(a, low);
      this.check("a second time by the same hunter brings no second flower", flowers.get() == 1);
      b.setItemInHand(hand, named(word));
      this.check("the other can still do it, on the sign too, and there are two", click(b, sign).isCanceled() && reached(b, "king_named") && flowers.get() == 2);
      for (int i = 0; i < 13; i++) {
         Lore.forget(b, page);
         click(b, low);
      }
      var kept = LoreKeep.Kept.of(level);
      var again = kept.save(new net.minecraft.nbt.CompoundTag(), level.registryAccess());
      this.check("never more than twelve, all on earth, and the world remembers it", flowers.get() == 12 && kept.flowers == 12 && again.getInt("flowers") == 12);
      a.getInventory().clearContent();
      b.getInventory().clearContent();
   }

   private static boolean reached(net.minecraft.server.level.ServerPlayer player, String id) {
      return Milestones.ALL.stream().filter(m -> m.id().equals(id)).findFirst().orElseThrow().reached().test(player);
   }

   /** A Lord of the ash counts for everybody Hollow Crown says was there, and for nobody else. */
   private void lord(net.minecraft.server.level.ServerPlayer a, net.minecraft.server.level.ServerPlayer b, net.minecraft.server.level.ServerPlayer away) throws ReflectiveOperationException {
      boolean before = reached(a, "lord_any") || reached(a, "lord_crake") || reached(b, "lord_any");
      var of = Class.forName("com.hollowcrown.Places").getDeclaredMethod("of", String.class);
      of.setAccessible(true);
      var beaten = Class.forName("com.hollowcrown.Explored").getDeclaredMethod("beatenBy", net.minecraft.server.level.ServerPlayer.class, Class.forName("com.hollowcrown.WasteSite"), String.class);
      beaten.setAccessible(true);
      for (var player : List.of(a, b)) {
         beaten.invoke(null, player, of.invoke(null, "open-graves"), "crake");
      }
      this.check("a Lord beaten counts for the two who were there and not for the third", !before && reached(a, "lord_any") && reached(a, "lord_crake") && reached(b, "lord_any") && reached(b, "lord_crake")
         && !reached(away, "lord_any") && !reached(away, "lord_crake"));
      for (var player : List.of(a, b)) {
         beaten.invoke(null, player, of.invoke(null, "rays-shoal"), "vael");
         beaten.invoke(null, player, of.invoke(null, "choir-steps"), "choirmaster");
      }
      this.check("any captain counts as one, and the Choirmaster as himself", reached(a, "vale_captain") && reached(a, "vale_captain_choir_steps") && !reached(a, "vale_captain_westgate") && !reached(away, "vale_captain_choir_steps"));
      for (var player : List.of(a, b)) {
         beaten.invoke(null, player, of.invoke(null, "westgate"), "gate-sergeant");
      }
      this.check("so do the second Lord and the Westgate's captain", List.of("lord_vael", "vale_captain", "vale_captain_westgate").stream().allMatch(m -> reached(a, m) && reached(b, m) && !reached(away, m)));
      this.rest(a, b);
      this.fires(a, b);
      Class<?>[] at = {net.minecraft.server.level.ServerPlayer.class, Class.forName("com.hollowcrown.WasteSite")};
      var was = a.position();
      BlockPos mound = Explored.where("kings-barrow");
      a.setPos(mound.getX() + 0.5, mound.getY(), mound.getZ() + 0.5);
      of("Explored", "look", new Class<?>[] {net.minecraft.server.level.ServerPlayer.class}, a);
      boolean outside = Explored.seen(a, "kings-barrow") && !reached(a, "vale_kings_barrow");
      of("Explored", "reachedBy", at, a, of.invoke(null, "kings-barrow"));
      this.check("the barrow counts for whoever reached its third chamber, not for having seen it", outside && reached(a, "vale_kings_barrow") && !reached(b, "vale_kings_barrow"));
      a.setPos(was);
      for (int road = 0; road < 4; road++) {
         ValleyRoads.cleared(a, road);
         boolean first = reached(a, "vale_road"), all = reached(a, "vale_roads");
         this.check("a road made quiet counts for its hunter alone, and " + (road + 1) + " of 4 " + (road == 3 ? "are" : "are not") + " all", first && all == (road == 3) && !reached(b, "vale_road"));
      }
   }

   private static Object of(String type, String method, Class<?>[] kinds, Object... with) throws ReflectiveOperationException {
      var found = Class.forName("com.hollowcrown." + type).getDeclaredMethod(method, kinds);
      found.setAccessible(true);
      return found.invoke(null, with);
   }

   /**
    * A great basket after the king's rest, for whoever is near it. And over a real restart: the first run leaves a note that one
    * has had its fire, the next run of the same world (run/house/world) must find it.
    */
   private void fires(net.minecraft.server.level.ServerPlayer a, net.minecraft.server.level.ServerPlayer b) throws ReflectiveOperationException {
      ServerLevel level = a.serverLevel();
      Class<?>[] world = {ServerLevel.class};
      Class<?> site = Class.forName("com.hollowcrown.WasteSite");
      Object north = of("Places", "of", new Class<?>[] {String.class}, "beacon-north-west"), south = of("Places", "of", new Class<?>[] {String.class}, "beacon-south-east");
      var free = new Class<?>[] {ServerLevel.class, site};
      Object lit = of("GreatFires$Lit", "of", world, level), clears = of("Clears", "of", world, level);
      var done = lit.getClass().getDeclaredField("done");
      done.setAccessible(true);
      @SuppressWarnings("unchecked")
      var names = (java.util.Set<String>)done.get(lit);
      if (names.contains("beacon-south-east")) {
         this.check("after a real restart the world still knows which basket has had its fire", (Boolean)of("GreatFires", "free", free, level, south) && !(Boolean)of("GreatFires", "free", free, level, north));
      } else {
         LOG.info("[house] a new world: run this once more on it to see the baskets over a restart");
         names.add("beacon-south-east");
         ((net.minecraft.world.level.saveddata.SavedData)lit).setDirty();
      }
      var rest = clears.getClass().getDeclaredField("rest");
      rest.setAccessible(true);
      boolean was = rest.getBoolean(clears);
      BlockPos top = (BlockPos)of("GreatFires", "top", new Class<?>[] {site}, north);
      level.getChunk(top);
      var before = level.getBlockState(top);
      var fire = net.minecraft.world.level.block.CampfireBlock.LIT;
      this.check("a basket is laid on the north-western beacon", before.hasProperty(fire));
      if (!before.hasProperty(fire)) {
         return;
      }
      var at = a.position();
      a.setPos(top.getX() + 20.5, top.getY(), top.getZ() + 0.5);
      level.setBlock(top, before.setValue(fire, true), 2);
      rest.setBoolean(clears, false);
      boolean early = reached(a, "beacons_after");
      rest.setBoolean(clears, true);
      boolean near = reached(a, "beacons_after"), other = reached(b, "beacons_after");
      a.setPos(top.getX() + 70.5, top.getY(), top.getZ() + 0.5);
      boolean far = reached(a, "beacons_after");
      a.setPos(top.getX() + 20.5, top.getY(), top.getZ() + 0.5);
      level.setBlock(top, before.setValue(fire, false), 2);
      boolean dark = reached(a, "beacons_after");
      this.check("a burning basket counts after the king's rest, near it, for that hunter alone", near && !early && !other && !far && !dark);
      level.setBlock(top, before, 2);
      rest.setBoolean(clears, was);
      a.setPos(at);
   }

   private static boolean letter(List<Object> sent, net.minecraft.server.level.ServerPlayer who) {
      sent.clear();
      Lore.envelope(who, 4);
      return sent.stream().anyMatch(what -> what instanceof Net.LoreLetter l && l.answer() && l.question() == 4);
   }

   private static PlayerData reloaded(net.minecraft.server.level.ServerPlayer who) {
      var ops = net.minecraft.nbt.NbtOps.INSTANCE;
      return PlayerData.CODEC.codec().parse(ops, PlayerData.CODEC.codec().encodeStart(ops, Sys.data(who)).getOrThrow()).getOrThrow();
   }

   /** The fourth question asks for one piece more than it did: whoever had finished it keeps page and envelope, everybody else needs the new piece. */
   private void fourth(net.minecraft.server.level.ServerPlayer had, net.minecraft.server.level.ServerPlayer late, List<Object> sent) {
      Lore.Question four = Lore.question(4);
      Lore.Piece last = Lore.PIECES.get("v24");
      for (var who : List.of(had, late)) {
         Lore.forget(who, last);
         four.pieces().stream().filter(p -> p != last).forEach(p -> Lore.open(who, p));
      }
      this.check("the fourth question asks for its last piece", four.pieces().contains(last) && four.live() && !Lore.solved(Sys.data(had), four) && !letter(sent, had));
      // a stand-in is never given a milestone: the way there, with the page, is in the trial of two games (tools/party-trial, "fourth")
      Lore.keep(had, 4);
      this.check("whoever had finished it may open the envelope without the new piece", Lore.solved(Sys.data(had), four) && letter(sent, had) && letter(sent, had) && !Lore.read(Sys.data(had), last));
      PlayerData again = reloaded(had);
      this.check("also after leaving and coming back", Lore.solved(again, four) && Lore.opened(again, 4) && !Lore.read(again, last));
      boolean shut = !Lore.solved(Sys.data(late), four) && !letter(sent, late) && !reached(late, "lore_q4");
      Lore.open(late, last);
      this.check("whoever had not needs the new piece, and then has both", shut && reached(late, "lore_q4") && letter(sent, late));
   }

   /** The bath and the bed: the middle of the terraces' water and the inn's own ground, each hunter for themselves. */
   private void rest(net.minecraft.server.level.ServerPlayer a, net.minecraft.server.level.ServerPlayer b) {
      ServerLevel level = a.serverLevel();
      BlockPos terraces = Explored.where("steam-terraces"), inn = Explored.where("caravanserai"), water = null;
      for (BlockPos p : BlockPos.betweenClosed(terraces.offset(-30, -10, -30), terraces.offset(30, 14, 30))) {
         if (level.getFluidState(p).is(net.minecraft.tags.FluidTags.WATER) && level.getBlockState(p.above()).isAir()) {
            water = p.immutable();
            break;
         }
      }
      this.check("the Steam Terraces have water to bathe in", water != null);
      if (water == null) {
         return;
      }
      var was = a.position();
      a.setPos(water.getX() + 0.5, water.getY(), water.getZ() + 0.5);
      boolean bathes = Explored.bathes(a) && !Explored.bathes(b);
      Sys.data(a).num(AshRest.KEY, AshRest.BATH);
      boolean half = reached(a, "terraces_and_bed");
      AshRest.woke(a, true); // slept, but not at the inn
      half |= reached(a, "terraces_and_bed");
      a.setPos(inn.getX() + 0.5, inn.getY(), inn.getZ() + 0.5);
      AshRest.woke(a, false); // at the inn, but only lay down
      half |= reached(a, "terraces_and_bed");
      AshRest.woke(a, true);
      this.check("a bath and a sleep at the inn count together, for that hunter alone", bathes && !half && reached(a, "terraces_and_bed") && !reached(b, "terraces_and_bed"));
      a.setPos(was);
   }

   private void run(ServerLevel level) throws ReflectiveOperationException, java.io.IOException {
      var sendWas = Lore.send;
      List<Object> sent = new ArrayList<>();
      Lore.send = (to, what) -> sent.add(what);
      var all = new HashMap<java.util.UUID, net.minecraft.server.level.ServerPlayer>();
      FakePlayer first = new FakePlayer(level, new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(), "HouseAda"));
      FakePlayer a = SelfTest.hunter(level, "HouseBea", first, all), b = SelfTest.hunter(level, "HouseCy", first, all);
      int spots = HOUSE.size();
      try {
         this.check("the Citadel stands, and 26 pieces have a place in it", LoreKeep.house(level) && spots == 26);
         LoreKeep.Kept kept = LoreKeep.Kept.of(level);
         int put = all(level);
         for (LoreKeep.Spot s : HOUSE) {
            BlockPos at = kept.at.get(s.piece().id());
            if (at == null || !at.equals(s.pos())) {
               LOG.info("[house]    {} is {} and not at {}, where {} stands", s.piece().id(), at == null ? "carried" : "at " + at.toShortString(), s.pos().toShortString(), level.getBlockState(s.pos()));
            }
         }
         this.check("all lie where they should: " + put + " put down", put == spots && lying(level) == spots && kept.carried.isEmpty()
            && HOUSE.stream().allMatch(s -> s.pos().equals(kept.at.get(s.piece().id()))));
         boolean open = true;
         for (LoreKeep.Spot s : HOUSE) {
            BlockPos front = s.pos().relative(s.face());
            boolean free = level.getBlockState(front).getCollisionShape(level, front).isEmpty() || level.getBlockState(front.above()).getCollisionShape(level, front.above()).isEmpty();
            // a desk between benches is read from beside it
            free |= s.piece().form().equals("book") && Direction.Plane.HORIZONTAL.stream().anyMatch(d -> level.getBlockState(s.pos().relative(d)).isAir() && level.getBlockState(s.pos().relative(d).above()).isAir());
            if (!free) {
               LOG.info("[house]    the front of {} is shut: {}, above it {}; its sides {} and {}", s.piece().id(), level.getBlockState(front), level.getBlockState(front.above()), level.getBlockState(s.pos().relative(s.face().getClockWise())), level.getBlockState(s.pos().relative(s.face().getCounterClockWise())));
            }
            open &= free;
         }
         this.check("each is open to the side one reads it from", open);
         this.check("a second look puts nothing down", all(level) == 0 && lying(level) == spots);

         LoreKeep.Spot guarded = HOUSE.stream().filter(s -> s.room() >= 0 && s.piece().form().equals("book")).findFirst().orElseThrow();
         LoreKeep.Spot quiet = HOUSE.stream().filter(s -> s.room() < 0 && s.piece().form().equals("book")).findFirst().orElseThrow();
         boolean shut = click(a, guarded.pos()).isCanceled() && !Lore.has(Sys.data(a), guarded.piece()) && sent.isEmpty();
         this.check("a guarded room's piece cannot be read before the room is clear", shut);
         CompoundTag root = a.getPersistentData(), saved = root.getCompound(Player.PERSISTED_NBT_TAG);
         saved.putLong("hc_citadel_rooms", 1L << guarded.room());
         root.put(Player.PERSISTED_NBT_TAG, saved);
         click(a, guarded.pos());
         this.check("and can be after it, by the hunter who cleared it", Lore.read(Sys.data(a), guarded.piece()) && click(b, guarded.pos()).isCanceled() && !Lore.has(Sys.data(b), guarded.piece()));
         sent.clear();
         click(a, quiet.pos());
         click(b, quiet.pos());
         this.check("two hunters read the same one, and it stays", Lore.read(Sys.data(a), quiet.piece()) && Lore.read(Sys.data(b), quiet.piece())
            && sent.stream().filter(Net.LorePage.class::isInstance).count() == 2 && lying(level) == spots);

         boolean kept1 = true;
         for (LoreKeep.Spot s : HOUSE) {
            if (s.piece().form().equals("book")) {
               kept1 &= NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, s.pos(), level.getBlockState(s.pos()), a)).isCanceled();
            }
         }
         LoreKeep.Spot thing = HOUSE.stream().filter(s -> s.piece().form().equals("thing")).findFirst().orElseThrow();
         var frame = level.getEntitiesOfClass(net.minecraft.world.entity.decoration.ItemFrame.class, new net.minecraft.world.phys.AABB(thing.pos()).inflate(0.5)).getFirst();
         a.attack(frame);
         frame.hurt(level.damageSources().playerAttack(a), 100.0F);
         this.check("nobody can take one, neither book nor thing", kept1 && lying(level) == spots);
         boolean thingRead = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.EntityInteract(a, InteractionHand.MAIN_HAND, frame)).isCanceled();
         this.check("a thing in its frame is read by a click", thingRead && (thing.room() >= 0 || Lore.read(Sys.data(a), thing.piece())));
         level.explode(null, quiet.pos().getX() + 0.5, quiet.pos().getY() + 1.5, quiet.pos().getZ() + 0.5, 3.0F, net.minecraft.world.level.Level.ExplosionInteraction.TNT);
         this.check("a blast leaves it", lying(level) == spots);

         // as in a castle somebody has lived in: their own book on the lectern, their own things on the ground
         level.setBlock(quiet.pos(), Blocks.LECTERN.defaultBlockState(), Block.UPDATE_CLIENTS);
         kept.at.remove(quiet.piece().id());
         ItemStack diary = new ItemStack(Items.WRITABLE_BOOK);
         LecternBlock.tryPlaceBook(null, level, quiet.pos(), level.getBlockState(quiet.pos()), diary);
         // the four cells beside it are made free, as they are in some rooms and not in others
         for (Direction dir : Direction.Plane.HORIZONTAL) {
            level.setBlock(quiet.pos().relative(dir), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(quiet.pos().relative(dir).above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            level.setBlock(quiet.pos().relative(dir).below(), Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
         }
         LoreKeep.near(level, quiet.pos());
         BlockPos beside = kept.at.get(quiet.piece().id());
         boolean theirs = level.getBlockEntity(quiet.pos()) instanceof net.minecraft.world.level.block.entity.LecternBlockEntity desk && desk.getBook().is(Items.WRITABLE_BOOK);
         this.check("a lectern with a player's book stays, and the piece lies beside it", theirs && beside != null && beside.distManhattan(quiet.pos()) == 1 && lying(level) == spots);
         this.check("a player's own book is theirs to open", !click(a, quiet.pos()).isCanceled());

         LoreKeep.Kept again = LoreKeep.Kept.of(level);
         CompoundTag tag = again.save(new CompoundTag(), level.registryAccess());
         this.check("the world remembers where they lie", tag.getCompound("at").getAllKeys().size() == spots);

         for (BlockPos pos : List.of(quiet.pos(), quiet.pos().north(), quiet.pos().south(), quiet.pos().east(), quiet.pos().west())) {
            level.removeBlockEntity(pos);
            level.setBlock(pos, Blocks.OAK_PLANKS.defaultBlockState(), Block.UPDATE_CLIENTS);
         }
         LoreKeep.near(level, quiet.pos());
         FakePlayer late = SelfTest.hunter(level, "HouseLate", first, all);
         HOUSE.stream().filter(s -> s != quiet).forEach(s -> Lore.give(late, s.piece()));
         Lore.PIECES.values().stream().filter(p -> p.at().equals("raid")).forEach(p -> Lore.give(late, p));
         this.check("walled in by a player, it comes with the loose leaves", kept.carried.contains(quiet.piece().id()) && Lore.leaf(late, Rings.Ring.GREENMARCH) == quiet.piece()
            && Lore.leaf(late, Rings.Ring.GREENMARCH) == null);

         this.lands(level, b);
         this.lord(a, b, late);
         this.fourth(a, b, sent);
         this.stone(level, a, b, sent);
         this.kneel(level, a, b, sent);

         long start = System.nanoTime();
         for (int i = 0; i < 200; i++) {
            LoreKeep.near(level, new BlockPos(0, 150, 20));
         }
         double ms = (System.nanoTime() - start) / 1e6 / 200 / 20 * 4;
         this.check(String.format("four hunters in the Citadel cost %.4f ms a tick", ms), ms < 0.05);
      } finally {
         Lore.send = sendWas;
      }
   }
}
