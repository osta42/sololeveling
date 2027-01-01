package com.huntercampaign.chapters;

import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Thing;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * Beside the lift, between two floors: one line from whoever waits there after every floor, whatever they pass the time with, and a
 * goal that always says which floor is next. Nobody has to come up, and nobody has to listen. Texts: talk/c8_lift.json.
 */
final class EndingLift {
   static final String TALK = "c8_lift";
   private static final String MINE = "campaign.ending.lift";

   /** This line instead of the plain one of that floor, if this holds. The first that does. */
   private record Other(String line, String if_, String says) {
   }

   private static final List<Other> OTHERS = List.of(
      new Other("tess.4", "e.ivo=home", "home"), new Other("tess.4", "e.ivo=stays", "stays"), new Other("marrit.3", "e.trust=yes", "trust"),
      new Other("ruddock.7", "e.ruddock=walk", "walk"), new Other("ruddock.14", "e.ruddock=work", "work"),
      new Other("greer.3", "e.work=used", "used"), new Other("greer.3", "e.work=broken", "broken"), new Other("greer.8", "e.medicine=greer", "greer"),
      new Other("tess.11", "c8.ten=quiet", "quiet"), new Other("ruddock.11", "c8.ten=quiet", "quiet"), new Other("greer.11", "c8.ten=quiet", "quiet"), new Other("ivo.11", "c8.ten=quiet", "quiet"),
      new Other("tess.19", "c8.window=home", "home"), new Other("marrit.19", "c8.window=home", "home"), new Other("ruddock.19", "c8.window=home", "home"),
      new Other("greer.19", "c8.window=home", "home"), new Other("ivo.19", "c8.window=home", "home"));

   private EndingLift() {
   }

   /** What they say after this floor, as the hunter has chosen before. */
   static String line(Story story, String who, int floor) {
      String plain = who + "." + floor;
      return OTHERS.stream().filter(one -> one.line.equals(plain) && story.holds(one.if_)).findFirst().map(one -> plain + "." + one.says).orElse(plain);
   }

   /** Every line there may be: for the test. */
   static List<String> all() {
      List<String> all = new ArrayList<>();
      for (String who : List.of("tess", "marrit", "ruddock", "greer", "ivo")) {
         for (int floor = 1; floor < 20; floor++) {
            all.add(who + "." + floor);
         }
         for (int i = 1; i <= 4; i++) {
            all.add(who + ".thing." + i);
         }
      }
      OTHERS.forEach(one -> all.add(one.line + "." + one.says));
      return all;
   }

   // ---------------------------------------------------------------- the floors between

   private static boolean heard(Story story, int floor) {
      return (" " + story.get("c8.heard") + " ").contains(" " + floor + " ");
   }

   /** Each tick while the hunter is on the way to this floor of the road. */
   static void between(Play p, String who, int floor) {
      if (p.age % 10 != 0) {
         return;
      }
      goal(p, floor);
      if (!p.hunter.level().dimension().equals(Level.OVERWORLD) || p.talking() || p.age < 60 || !p.at("lift.hall", 24.0)) {
         return;
      }
      int last = 0;
      Story story = p.story();
      for (int one = 1; one < 20; one++) {
         if (!EndingWatch.ROAD.contains(one) && !heard(story, one) && EndingWatch.won(p.hunter, "floor." + one)) {
            last = one;
            story.set("c8.heard", (story.get("c8.heard") + " " + one).trim()); // several at once: only the last one is spoken of
         }
      }
      if (last > 0) {
         p.say(EndingFolk.of(who), TALK, line(story, who, last));
      }
   }

   /** Which floor, and that the ones on the way to it are there for whoever likes. */
   private static void goal(Play p, int floor) {
      int before = EndingWatch.ROAD.stream().filter(one -> one < floor).reduce(0, Math::max);
      List<Integer> open = new ArrayList<>();
      for (int one = before + 1; one < floor; one++) {
         if (!EndingWatch.won(p.hunter, "floor." + one)) {
            open.add(one);
         }
      }
      String more = open.isEmpty() ? "" : open.size() == 1 ? " (" + open.get(0) + " if you like)" : " (" + open.get(0) + " to " + open.get(open.size() - 1) + " if you like)";
      p.aim((floor == 20 ? "Open the last door, floor 20" : (floor == 1 ? "Take the lift down and win floor " : "Take the lift and win floor ") + floor) + more);
   }

   // ---------------------------------------------------------------- what they pass the time with

   static int stage(ServerPlayer hunter) {
      int won = 0;
      for (int floor : EndingWatch.ROAD) {
         won = EndingWatch.won(hunter, "floor." + floor) ? floor : won;
      }
      return won < 5 ? 1 : won < 12 ? 2 : won < 18 ? 3 : 4;
   }

   private static Item item(String who, int stage) {
      return switch (who) {
         case "marrit" -> stage == 1 ? Items.IRON_INGOT : Items.IRON_SHOVEL;
         case "ruddock" -> stage == 1 ? Items.BOOK : Items.WRITABLE_BOOK;
         case "greer" -> Items.MAP;
         case "ivo" -> Items.PAPER;
         default -> Items.PAPER;
      };
   }

   private static String label(String who, int stage) {
      return switch (who) {
         case "marrit" -> stage == 1 ? "A piece of iron, half bent" : stage < 4 ? "A ladle, nearly" : "A very large ladle";
         case "ruddock" -> "Ruddock's new book";
         case "greer" -> "A drawing";
         case "ivo" -> "Some old letters";
         default -> "Tess's list";
      };
   }

   /** It lies on the blanket, and it is a little further on every time the hunter comes up. */
   static void thing(Play p, String who, double ahead, double side) {
      int stage = stage(p.hunter);
      Entity one = EndingBridge.thing(p.level(), "lift.thing", new ItemStack(item(who, stage)), label(who, stage), Thing.FLAT);
      var at = EndingProps.on(p, p.spot("lift.wait"), ahead, side);
      if (one == null || at == null) {
         return;
      }
      one.getPersistentData().putString(MINE, who + ".thing." + stage);
      p.prop(one, at.add(0.0, 0.06, 0.0), p.spot("lift.wait").yaw() + 40.0F);
   }

   /** True: it was that, and they have said something about it. */
   static boolean used(ServerPlayer hunter, Entity what) {
      String line = what.getPersistentData().getString(MINE);
      if (line.isEmpty()) {
         return false;
      }
      String who = line.substring(0, line.indexOf('.'));
      Talk.passing(hunter, Character.toUpperCase(who.charAt(0)) + who.substring(1), TALK, line);
      return true;
   }
}
