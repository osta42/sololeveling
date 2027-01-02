package com.huntercampaign.chapters;

import com.huntercampaign.people.Stance;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.huntercampaign.scenes.Thing;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The Ash: docs/campaign/CHAPTER-6.md. The texts stand in talk/c6_*.json. */
final class Ending6 {
   private Ending6() {
   }

   static void init() {
      mist();
      road();
      night();
      town();
      ray();
      foot();
   }

   /** Every scene of the ending begins so: the earlier choices, read anew. */
   static Scene scene(String step, String needs) {
      return Scene.of(step).needs(needs, needs).stand(p -> EndingWords.read(p.hunter));
   }

   /** Something to use, lying by a spot. */
   static void lay(Play p, String what, ItemStack item, String label, int how, String spot, double ahead, double side) {
      if (!p.notes.containsKey("thing." + what)) {
         var at = EndingSpots.by(p.level(), p.spot(spot), ahead, side, 0.0F);
         Entity one = EndingBridge.thing(p.level(), what, item, label, how);
         if (one != null) {
            p.notes.put("thing." + what, p.prop(one, at.at(), at.yaw()));
         }
      }
   }

   /** Ticks a box of the small list, and remembers it. */
   static void box(Play p, int line) {
      p.tick(line, true);
      p.notes.put("box." + line, 1);
   }

   static boolean boxed(Play p, int... lines) {
      for (int line : lines) {
         if (!p.notes.containsKey("box." + line)) {
            return false;
         }
      }
      return true;
   }

   static ItemStack named(ItemStack stack, String name) {
      stack.set(DataComponents.ITEM_NAME, Component.literal(name));
      return stack;
   }

   /** Chapter 5 ends with the mist behind one. Whoever stands outside all the same is told what is missing. */
   private static void mist() {
      Scene s = Scene.of("c6_mist").needs("ash.edge", "ash.edge").stand(p -> EndingWords.read(p.hunter));
      s.way("ash.edge");
      s.until("through the mist", p -> {
         if (p.age == 60 && !EndingWatch.won(p.hunter, "mist") && EndingWatch.level(p.hunter) < com.sololeveling.Mistward.LEVEL) { // whoever may go in keeps the mark on the other side
            p.way("ash.wall");
            p.aim("Reach level 85: then the mist lets you in");
            p.say("tess", "c6_mist", "known");
         }
         return EndingWatch.won(p.hunter, "mist");
      });
      s.aim("").way().pause(40).card("CHAPTER SIX", "THE ASH").pause(90);
      s.say("tess", "c6_mist", "far").pause(20);
      s.talk("tess", "c6_mist").free("tess");
      s.done().add();
   }

   private static void road() {
      Scene s = Scene.of("c6_inn").needs("ash.inn", "ash.edge").stand(p -> EndingWords.read(p.hunter));
      s.way("ash.inn");
      s.until("on the road", p -> {
         if (p.at("ash.edge", 24.0) && p.notes.putIfAbsent("edge", 1) == null) {
            p.say("tess", "c6_road", "edge");
         } else if (p.age > 200 && p.hunter.position().horizontalDistance() < 2620.0 && p.notes.putIfAbsent("kneel", p.age) == null) {
            p.say("tess", "c6_road", "kneel");
         } else if (p.notes.get("kneel") instanceof Integer since && p.age == since + 90) {
            p.say("tess", "c6_road", "kneel2");
         }
         return p.at("ash.inn", 20.0);
      });
      s.say("tess", "c6_road", "inn").done().add();
   }

   private static void night() {
      Scene s = scene("c6_night", "ash.inn");
      s.until("in the court", p -> p.at("ash.inn", 26.0));
      s.sky(13600L, 500, 13000L, 22800L);
      s.when("e.ruddock=work", w -> {
         w.stand(p -> EndingFolk.bring(p, "ansel", "ash.fire", 1.0, 2.0, Stance.STIR));
         w.way("@ansel");
         EndingFolk.talk(w, "ansel", "c6_ansel", "c6.host");
      });
      s.when("e.ruddock=walk", w -> {
         w.stand(p -> EndingFolk.bring(p, "ruddock", "ash.fire", 1.0, 2.0, Stance.STAND));
         w.way("@ruddock");
         EndingFolk.talk(w, "ruddock", "c6_ruddock", "c6.host");
      });
      s.when("e.ruddock=town,!c6.host", w -> {
         w.say("tess", "c6_road", "seeds");
         w.act(p -> {
            p.give(named(new ItemStack(Items.TORCHFLOWER_SEEDS, 6), "Seeds from Ansel's garden"));
            p.story().set("c6.host", "seeds");
         });
      });
      s.mark("fire");
      s.act(p -> lay(p, "cup", new ItemStack(Items.FLOWER_POT), "A cup, still warm", Thing.BLOCK, "ash.fire", 0.0, -2.0));
      s.act(p -> lay(p, "bill", new ItemStack(Items.PAPER), "The bill", Thing.FLAT, "ash.fire", -1.0, -3.0));
      s.when("e.cold=friend", w -> w.act(p -> lay(p, "scarf", named(new ItemStack(Items.RED_WOOL), "A scarf"), "FOR THE ENORMOUS ONE", Thing.SACK, "ash.fire", -1.0, -1.0)));
      s.way("ash.fire");
      s.until("by the fire", p -> p.at("ash.fire", 5.0));
      s.talk("tess", "c6_fire", "c6.after").free("tess");
      s.aim("Look at the cup and the bill by the fire");
      s.stand(p -> p.list("The cup", "The bill"));
      s.until("use what lies there", p -> {
         if (p.talking()) {
            return false;
         }
         if (p.used("cup")) {
            box(p, 0);
            p.say("tess", "c6_fire", "cup." + p.story().get("e.trust"));
         } else if (p.used("bill")) {
            p.open("", "c6_bill");
         } else if (p.used("scarf")) {
            p.say("tess", "c6_fire", "scarf");
         }
         if (!p.story().get("c6.bill").isEmpty()) {
            box(p, 1);
         }
         return (boxed(p, 0) && boxed(p, 1)) || !p.notes.containsKey("thing.cup");
      });
      s.aim("").list().way().pause(50).done().add();
   }

   private static void town() {
      Scene s = scene("c6_town", "ash.crooked");
      s.way("ash.crooked");
      s.until("before the town", p -> p.at("ash.crooked", 130.0) || p.at("ash.street", 90.0));
      s.say("tess", "c6_town", "smoke");
      s.list("The long street", "The tents", "The crooked inn");
      s.way("ash.street", "ash.tents", "ash.crooked");
      s.until("look round", p -> {
         look(p, 0, "ash.street", "street");
         look(p, 1, "ash.tents", "tents");
         if (p.at("ash.crooked", 30.0)) {
            lay(p, "guests", named(new ItemStack(Items.BOOK), "The book of guests"), "The book of guests", Thing.FLAT, "ash.crooked", -1.0, 1.0);
         }
         if (p.used("guests")) {
            box(p, 2);
         }
         return p.notes.containsKey("street") && p.notes.containsKey("tents") && boxed(p, 2);
      });
      s.list().way();
      s.run("talk c6_guests", 0, p -> p.open("tess", "c6_guests"), p -> !p.talking(), Play::hush);
      s.when("e.wat=greer", w -> w.say("tess", "c6_town", "boots"));
      s.done().add();
   }

   private static void look(Play p, int line, String spot, String says) {
      if (p.at(spot, 13.0) && p.notes.putIfAbsent(says, 1) == null) {
         box(p, line);
         p.say("tess", "c6_town", says);
      }
   }

   private static void ray() {
      Scene s = scene("c6_ray", "ash.shoal");
      s.way("ash.shoal");
      s.until("by the dunes", p -> EndingWatch.won(p.hunter, "vael") || p.at("ash.shoal", 60.0));
      s.when("!c6.rocks", w -> w.say("tess", "c6_ray", "rocks").say("tess", "c6_ray", "rocks2").act(p -> p.story().set("c6.rocks", "told")));
      s.mark("fight");
      s.way("ash.ray");
      s.until("bring him down", p -> {
         if (p.age % 20 == 0) {
            p.aim(p.level().getDifficulty() == Difficulty.PEACEFUL ? "He does not come on Peaceful" : "");
         }
         return EndingWatch.won(p.hunter, "vael");
      });
      s.aim("").way().pause(70);
      s.talk("tess", "c6_cloth").done().add();
   }

   private static void foot() {
      Scene s = scene("c6_foot", "ash.foot");
      s.way("ash.foot");
      s.until("the last camp", p -> p.at("ash.foot", 16.0));
      s.way().act(p -> { // it is evening when they sit down, whenever they came: the time between is not seen
         long hour = p.level().getDayTime() % 24000L;
         if (hour < 11000L || hour > 13300L) {
            EndingBridge.dark(p, 14, 50, 40);
         }
      }).pause(14).sky(12500L, 40, 11800L, 13300L);
      s.act(p -> { // she has sat down where one sees back over all of it
         p.bring("tess", EndingSpots.by(p.level(), p.spot("ash.foot"), -3.0, 1.2, 0.0F));
         EndingProps.camp(p, p.spot("ash.foot"), -3.2, -0.4, 2);
      });
      s.pause(50);
      EndingFolk.talk(s, "tess", "c6_answer", "c6.said");
      s.pause(40).bell(0.7F).sound(SoundEvents.CHAIN_HIT, "", 0.7F, 0.6F).pause(36);
      s.say("tess", "c6_road", "kettle").say("tess", "c6_road", "kettle2");
      s.card("THE ASH", "END OF CHAPTER SIX").pause(90);
      s.done().add();
   }
}
