package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Fields;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.places.Places;
import com.huntercampaign.places.Spots;
import com.huntercampaign.places.Town;
import com.huntercampaign.places.TownLaterCheck;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** A town of nine chimneys, taken through the words of every chapter, one way and the other: -Pfield=townlater, "[field townlater]" in the log. */
@EventBusSubscriber(modid = Campaign.MODID)
@GameTestHolder("hunter_townlater")
public final class TownLaterTest {
   private static final List<BooleanSupplier> STEPS = new ArrayList<>();
   private static ServerLevel level;
   private static FakePlayer hunter;
   private static BlockPos chest, post;
   private static int at, age, passed, failed;
   private static boolean finished;

   private TownLaterTest() {
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 100000)
   @PrefixGameTestTemplate(false)
   public static void townlater(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (Fields.on("townlater") && !finished) {
            throw new GameTestAssertException("the test has not finished");
         }
      });
   }

   private static void check(String what, boolean good) {
      if (good) {
         passed++;
      } else {
         failed++;
      }
      Campaign.LOG.info("[field townlater] {} {}", good ? "ok  " : "FAIL", what);
   }

   private static void step(Runnable what) {
      STEPS.add(() -> {
         what.run();
         return true;
      });
   }

   private static void wait(int ticks) {
      STEPS.add(() -> age > ticks);
   }

   // ---------------------------------------------------------------- the hunter

   private static void words(String... pairs) {
      for (String pair : pairs) {
         String[] one = pair.split("=", 2);
         Story.of(hunter).set(one[0], one[1]);
      }
   }

   private static void far() {
      BlockPos o = Fields.origin("townlater");
      hunter.setPos(o.getX() + 320.0, 251.0, o.getZ());
   }

   /** On the square, eyes to the sky in the east: most doors are behind them. */
   private static void near() {
      Vec3 square = Spots.get(level, "town.square").at();
      hunter.setPos(square.x, square.y + 40.0, square.z);
      hunter.setXRot(-89.0F);
   }

   private static void chimneys(String when, int want) {
      int smoke = TownLaterCheck.smoke(level);
      check(when + ": " + want + " chimneys (" + smoke + " smoke, the town says " + Town.chimneys(level) + ")", smoke == want && Town.chimneys(level) == want);
   }

   private static void whole(String when) {
      List<String> faults = TownLaterCheck.faults(level);
      faults.forEach(one -> Campaign.LOG.info("[field townlater]      {}", one));
      check(when + ": every spot is free and can be walked to (" + faults.size() + " faults)", faults.isEmpty());
      TownLaterCheck.remember(level);
      Places.ALL.get("town").build(level);
      List<String> off = TownLaterCheck.differ(level);
      off.stream().limit(12).forEach(one -> Campaign.LOG.info("[field townlater]      {}", one));
      check(when + ": drawn anew it is the same (" + off.size() + " blocks differ)", off.isEmpty());
      check(when + ": and after saving and loading", TownLaterCheck.saved(level));
   }

   private static void people(String when, String... names) {
      List<String> want = List.of(names), due = TownLater.due(hunter);
      check(when + ": who should be there " + due, due.size() == want.size() && due.containsAll(want));
      List<String> missing = new ArrayList<>(), stuck = new ArrayList<>();
      for (String who : due) {
         Folk one = People.get(level, who);
         if (one == null || !one.place().equals("town.") || one.told()) {
            missing.add(who + (one == null ? " (not there: " + People.why(level, who, "town.home." + (who.equals("hesper") ? 2 : 13)) + ")" : one.told() ? " (told)" : " (of " + one.place() + ")"));
         } else if (!one.gone() && !level.noCollision(one, one.getBoundingBox().deflate(0.1))) {
            stuck.add(who + " at " + one.position());
         }
      }
      check(when + ": all of them live there" + (missing.isEmpty() ? "" : ", but for " + missing), missing.isEmpty());
      check(when + ": nobody stands in a wall " + stuck, stuck.isEmpty());
      for (Map.Entry<String, Integer> house : TownLaterCheck.opened(level).entrySet()) {
         Spots.Spot door = Spots.get(level, "town.home." + Town.DOORS.get(house.getKey()));
         check(when + ": " + house.getKey() + " has a door of its own", door != null);
      }
   }

   private static void apart(String when) {
      Spots.Spot line = Spots.get(level, "line.town");
      List<Chapter3Cloth> cloths = level.getEntitiesOfClass(Chapter3Cloth.class, new AABB(line.at(), line.at().add(14.0, 6.0, 1.0)).inflate(1.0));
      check(when + ": a rope and six cloths hang there (" + cloths.size() + ")", cloths.size() == 7);
      int in = 0;
      for (Chapter3Cloth one : cloths) {
         if (one.style() == Chapter3Cloth.HANG) {
            for (BlockPos p : BlockPos.betweenClosed(BlockPos.containing(one.getX() - 0.7, one.getY() - one.long_(), one.getZ()), BlockPos.containing(one.getX() + 0.7, one.getY() - 0.1, one.getZ()))) {
               in += level.getBlockState(p).isAir() ? 0 : 1;
            }
         }
      }
      check(when + ": no cloth hangs in a block (" + in + ")", in == 0);
      boolean clear = true;
      for (int i = 1; i <= 14; i++) {
         clear &= Math.abs(Spots.get(level, "town.table." + i).at().z - line.at().z) > 3.0;
      }
      check(when + ": the line keeps off the long table", clear);
      String said = Story.of(hunter).get("c4.trophy");
      check(when + ": what was brought home has found a place (" + said + ")", !said.isEmpty());
      if (!said.isEmpty()) {
         String[] n = said.split(",");
         Vec3 lies = new Vec3(Integer.parseInt(n[0]) + 1.0, Integer.parseInt(n[1]), Integer.parseInt(n[2]) + 1.0);
         String close = Spots.under(level, "town.").entrySet().stream().filter(one -> !one.getKey().equals("town.smithy") && one.getValue().at().distanceTo(lies) < 1.3).map(Map.Entry::getKey).findFirst().orElse("");
         check(when + ": and is in nobody's way " + close, close.isEmpty());
         check(when + ": nor under the line", lies.distanceTo(line.at().add(7.0, 0.0, 0.0)) > 9.0);
      }
   }

   // ---------------------------------------------------------------- the town's years

   static {
      step(() -> TownLaterCheck.ground(level));
      step(() -> Places.ALL.get("town").build(level));
      step(() -> Places.ALL.get("road").build(level));
      step(() -> {
         chimneys("as it is found", 9);
         TownLaterCheck.remember(level);
         hunter = new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes("TownLater".getBytes()), "TownLater"));
         far();
         level.addNewPlayer(hunter);
         Steps.jump(hunter, "pit");
         TownLater.look(level, List.of(hunter), false);
         chimneys("in chapter 1 it is left alone", 9);
         int free = TownLaterCheck.free(level);
         check("there are houses for everybody (" + free + ")", free >= 9);
      });
      // ---- one way: everybody comes here
      step(() -> {
         Steps.jump(hunter, "c2_road");
         near();
         TownLater.look(level, List.of(hunter), false);
         chimneys("nothing changes while the hunter is there", 9);
         far();
         TownLater.look(level, List.of(hunter), false);
         chimneys("chapter 2 begins, the forge burns", 13);
      });
      step(() -> {
         // the player has moved into the next empty house, and put a post in the street
         chest = TownLaterCheck.next(level);
         level.setBlock(chest, Blocks.CHEST.defaultBlockState(), 3);
         ((ChestBlockEntity)level.getBlockEntity(chest)).setItem(0, new ItemStack(Items.DIAMOND, 3));
         post = BlockPos.containing(Spots.get(level, "town.walk.5").at()).above(3);
         level.setBlock(post, Blocks.GLOWSTONE.defaultBlockState(), 3);
         words("c2.wat=town", "c2.bar=town");
         Steps.jump(hunter, "c2_home");
         TownLater.look(level, List.of(hunter), false);
         chimneys("Wat and the door man", 15);
         check("the school is open", Town.isOpen(level, "school") && Spots.get(level, "town.school") != null);
         words("town.chimneys=15");
         // as chapter 2 leaves him: held where he stood at the homecoming
         People.make(level, "wat", Spots.get(level, "town.founders")).hold(com.huntercampaign.people.Stance.GROUND);
         Steps.jump(hunter, "line");
         near();
      });
      STEPS.add(() -> looks(300));
      step(() -> people("after chapter 2", "wat", "doorman"));
      step(() -> {
         ItemStack cap = new ItemStack(Items.LEATHER_HELMET);
         cap.set(DataComponents.ITEM_NAME, Component.literal(TownLater.CAP));
         hunter.getInventory().add(cap);
         Vec3 nail = Spots.get(level, "nail.posthouse").at();
         hunter.setPos(nail.x, nail.y, nail.z);
         TownLater.look(level, List.of(hunter), false);
         TownLater.look(level, List.of(hunter), false);
         List<ArmorStand> hung = level.getEntitiesOfClass(ArmorStand.class, new AABB(nail, nail).inflate(2.0), one -> one.getTags().contains("later.cap"));
         check("the cap hangs on its nail, once, and not in the bag", hung.size() == 1 && hunter.getInventory().items.stream().noneMatch(one -> one.is(Items.LEATHER_HELMET)));
         far();
         words("hesper.with=yes");
         Steps.jump(hunter, "red");
         TownLater.look(level, List.of(hunter), false);
         chimneys("Hesper moves in with somebody", 15);
         check("there is a line for the cloths", Town.has(level, Town.LINE) && Spots.get(level, "line.town") != null);
         check("chapter 3 finds them hung", Chapter3Scenes.hang(level));
         words("c3.home=yes");
         near();
      });
      STEPS.add(() -> looks(300));
      step(() -> {
         people("after chapter 3", "wat", "doorman", "hesper");
         // she also goes along with the hunter: not both at once
         hunter.setXRot(0.0F);
         for (int i = 0; i < 4; i++) {
            hunter.setYRot(i * 90.0F);
            Chapter3Hesper.keep(hunter);
         }
         check("Hesper is at home and not at the hunter's side too", Chapter3Hesper.of(hunter) == null && People.get(level, "hesper") != null);
         hunter.setXRot(-89.0F);
         far();
         words("c4.end=broken");
         Steps.jump(hunter, "c4_home");
      });
      // as in the game: drawn beside it, and put there when it is ready. Real time: the ticks of a test run much faster than the drawing
      long[] since = {0L};
      STEPS.add(() -> {
         since[0] = since[0] == 0L ? System.nanoTime() : since[0];
         if (age % 20 == 0) {
            TownLater.look(level, List.of(hunter));
         }
         return Town.chimneys(level) == 20 || System.nanoTime() - since[0] > 120_000_000_000L;
      });
      step(() -> {
         words("town.chimneys=20");
         chimneys("five more from the yard", 20);
         check("as many as the story counts", Town.chimneys(level) == Story.of(hunter).number("town.chimneys"));
         near();
         Chapter4Later.trophy(level, Story.of(hunter), true);
      });
      STEPS.add(() -> looks(300));
      step(() -> {
         people("after chapter 4", "wat", "doorman", "hesper", "later_rigger", "later_sorter", "later_bellows", "later_carter", "later_spoonman", "later_cook");
         apart("after chapter 4");
         far();
         words("ivo.end=home");
         Steps.jump(hunter, "c5_wall");
         TownLater.look(level, List.of(hunter), false);
         near();
      });
      STEPS.add(() -> looks(300));
      step(() -> {
         people("Ivo is home", "wat", "doorman", "hesper", "ivo", "later_rigger", "later_sorter", "later_bellows", "later_carter", "later_spoonman", "later_cook");
         check("the player's chest is as it was", level.getBlockState(chest).is(Blocks.CHEST) && level.getBlockEntity(chest) instanceof ChestBlockEntity box && box.getItem(0).getCount() == 3);
         check("so is what stands in the street", level.getBlockState(post).is(Blocks.GLOWSTONE));
         // the last evening
         Steps.jump(hunter, "c8_ring");
         TownLaterCheck.table(level);
         level.setBlock(post, Blocks.AIR.defaultBlockState(), 3);
         level.removeBlockEntity(chest);
         level.setBlock(chest, Blocks.AIR.defaultBlockState(), 2);
         apart("with the long table");
         far();
         TownLater.look(level, List.of(hunter), false);
         check("the table of the last evening stays", Town.has(level, Town.TABLE));
         chimneys("the last evening", 20);
         away();
         whole("the last evening");
      });
      // ---- the other way
      step(() -> {
         People.loaded(level).forEach(Entity::discard);
         TownLaterCheck.bare(level);
         chimneys("another story begins", 9);
         check("nobody of the first is due", TownLater.due(fresh()).isEmpty());
         far();
         words("c2.wat=greer", "c2.bar=", "hesper.with=yes", "c3.home=yes", "c4.end=rung", "ivo.end=stays", "e.trust=yes", "town.chimneys=15");
         Steps.jump(hunter, "c5_wall");
         TownLater.look(level, List.of(hunter), false);
         chimneys("Wat with Greer, nobody at the bar, the other end of chapter 4", 15);
         check("there is no school", !Town.isOpen(level, "school"));
         near();
      });
      STEPS.add(() -> looks(300));
      step(() -> {
         people("the other way", "hesper", "later_carter", "later_spoonman");
         far();
         whole("the other way");
         Steps.jump(hunter, "end");
         Story.of(hunter).set("step", "end");
         TownLater.look(level, List.of(hunter), false);
         TownLater.look(level, List.of(hunter), false);
         chimneys("when all is over he is sent to school here", 16);
         check("and the story counts it once", Story.of(hunter).number("town.chimneys") == 16);
         near();
      });
      STEPS.add(() -> looks(300));
      step(() -> {
         people("when all is over", "hesper", "ivo", "wat", "later_carter", "later_spoonman");
         words("ivo.end=leads");
         check("the third way Ivo is home in the end too", TownLater.due(hunter).contains("ivo"));
      });
   }

   /** What is no block of the town's drawing, so that the town can be compared with its drawing. */
   private static void away() {
      String said = Story.of(hunter).get("c4.trophy");
      if (!said.isEmpty()) {
         String[] n = said.split(",");
         BlockPos by = new BlockPos(Integer.parseInt(n[0]), Integer.parseInt(n[1]), Integer.parseInt(n[2]));
         BlockPos.betweenClosed(by, by.offset(1, 0, 1)).forEach(p -> level.setBlock(p, Blocks.AIR.defaultBlockState(), 2 | 16));
      }
   }

   private static FakePlayer fresh() {
      FakePlayer one = new FakePlayer(level, new GameProfile(UUID.nameUUIDFromBytes("Fresh".getBytes()), "Fresh"));
      Steps.jump(one, "pit");
      return one;
   }

   private static boolean looks(int ticks) {
      level.getChunkSource().move(hunter);
      if (age % 20 == 0) {
         TownLater.look(level, List.of(hunter), false);
      }
      if (age <= 1) {
         since = System.currentTimeMillis();
      }
      // the test's game runs ahead of its own loading of the land: until they are there, or twenty seconds
      boolean there = TownLater.due(hunter).stream().allMatch(who -> People.get(level, who) != null && People.get(level, who).place().equals("town."));
      return age > ticks && there || System.currentTimeMillis() - since > 20000L;
   }

   private static long since;

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (finished || !Fields.on("townlater") || event.getServer().getTickCount() < 40) {
         return;
      }
      level = event.getServer().overworld();
      if (at >= STEPS.size()) {
         finished = true;
         if (hunter != null) {
            hunter.discard();
         }
         Campaign.LOG.info("[field townlater] {}: {} passed, {} failed", failed == 0 ? "PASSED" : "FAILED", passed, failed);
         return;
      }
      age++;
      try {
         if (!STEPS.get(at).getAsBoolean()) {
            return;
         }
      } catch (RuntimeException e) {
         Campaign.LOG.error("[field townlater] FAIL step " + at, e);
         failed++;
      }
      at++;
      age = 0;
   }
}
