package com.huntercampaign.chapters;

import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.foes.Foes;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.sololeveling.Fx;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.Vec3;

/** Chapter 4, scenes 1 to 8 (docs/campaign/CHAPTER-4.md). The words stand in talk/c4_*.json. Scenes 9 to 13: {@link Chapter4Later}. */
final class Chapter4Scenes {
   static final int CLINKERS = 45, TIPS = 50, DEEP = 55, BEAST = 58;

   private Chapter4Scenes() {
   }

   static void init() {
      road();
      clinkers();
      yard();
      work();
      supper();
      spar();
      tips();
      cold();
      Chapter4Later.init();
   }

   // ---------------------------------------------------------------- what the beats of this chapter need

   static Chapter4Greer greer(Play p) {
      return Chapter4Greer.need(p.hunter, p.has("yard.foot") ? p.spot("yard.foot") : new Spots.Spot(p.hunter.position(), 0.0F));
   }

   /** Somebody of this chapter: Greer, or one of the yard; null if they are not there. */
   static Chapter4Body body(Play p, String who) {
      return who.equals("greer") ? greer(p) : Chapter4Crew.of(who);
   }

   /** Greer stands here, told. Again whenever the scene goes on later. */
   static void greerAt(Scene s, String spot) {
      s.stand(p -> {
         Chapter4Greer greer = greer(p);
         greer.told();
         greer.place(p.spot(spot));
      });
   }

   static void along(Scene s) {
      s.stand(p -> {
         Chapter4Greer greer = greer(p);
         if (greer.distanceTo(p.hunter) > 40.0F) {
            Vec3 at = com.huntercampaign.Company.spot(p.hunter);
            greer.place(new Spots.Spot(at, 0.0F));
         }
         greer.along();
      });
   }

   /** A line of somebody's, and they look at the hunter. */
   static void says(Scene s, String who, String talk, String occasion) {
      s.act(p -> {
         Chapter4Body one = body(p, who);
         if (one != null && one.there() && !(one instanceof Chapter4Greer g && g.mode() != Chapter4Greer.TOLD)) {
            one.look(p.hunter);
         }
      });
      s.say(who.equals("greer") ? "Greer" : Chapter4Hand.NAMES.getOrDefault(who, who), talk, occasion);
   }

   /** A talk with one of them; going away from it is an answer too. */
   static void talk(Scene s, String who, String talk) {
      s.run("talk " + talk, 0, p -> open(p, who, talk), p -> !p.talking(), p -> p.hush());
   }

   static void open(Play p, String who, String talk) {
      Chapter4Body one = body(p, who);
      if (one != null) {
         one.look(p.hunter);
      }
      Talk.open(p.hunter, one, talk);
   }

   /** A talk that must end in this: whoever goes away comes back to it by using them, or by coming near again. */
   static void talk(Scene s, String who, String talk, String holds) {
      s.until("talk " + talk, p -> {
         p.notes.put("c4.far", false);
         open(p, who, talk);
      }, p -> {
         if (p.talking()) {
            return false;
         }
         if (p.story().holds(holds)) {
            p.way();
            return true;
         }
         Chapter4Body one = body(p, who);
         if (one == null) {
            return false;
         }
         double far = one.distanceTo(p.hunter);
         if (far > 6.0) {
            p.notes.put("c4.far", true);
         }
         if (Chapter4Use.take(p.hunter, who) || far < 3.5 && (boolean)p.notes.getOrDefault("c4.far", false)) {
            p.notes.put("c4.far", false);
            open(p, who, talk);
         }
         return false;
      });
   }

   /** Greer goes there, and the scene waits for it. */
   static void walks(Scene s, String spot, double pace, Stance then) {
      s.run("greer to " + spot, 400, p -> greer(p).walk(p.spot(spot).at(), p.spot(spot).yaw(), pace, then), p -> p.age > 5 && greer(p).there(), p -> {
         if (!greer(p).there()) {
            greer(p).place(p.spot(spot), then);
         }
      });
   }

   /** The road up is long and winds: there she goes step by step as it was laid. */
   private static void send(Play p, String spot, double pace) {
      Chapter4Greer she = greer(p);
      if (spot.equals("yard.look") && she.distanceToSqr(p.spot(spot).at()) > 64.0) {
         she.walk(Chapter4Road.up(p.level()), p.spot(spot), pace);
      } else {
         she.walk(p.spot(spot), pace);
      }
   }

   /** She walks ahead and waits for whoever falls behind; over when both are there. */
   static void leads(Scene s, String spot, double near) {
      s.way(spot);
      s.until("lead greer " + spot, p -> send(p, spot, 1.5), p -> {
         Chapter4Greer she = greer(p);
         Vec3 to = p.spot(spot).at();
         double behind = she.distanceTo(p.hunter), hers = she.position().distanceTo(to), yours = p.hunter.position().distanceTo(to);
         boolean here = p.at(spot, near);
         if (here && (she.there() && hers < 3.0 || (int)p.notes.merge("c4.stood", 1, (a, b) -> (int)a + 1) > 120)) {
            p.notes.remove("c4.stood");
            if (hers > 3.0) {
               Chapter4Body.setDown++;
               she.place(p.spot(spot));
            }
            return true;
         }
         if (p.age % 10 == 9) {
            if (behind > 14.0 && yours > hers) {
               she.halt();
               she.look(p.hunter);
            } else if (she.there() && hers > 2.0) {
               send(p, spot, 1.5);
            } else if (!she.there()) { // she keeps ahead, however fast one comes
               she.pace(yours < hers ? 3.6 : behind < 4.0 ? 3.0 : behind < 8.0 ? 2.1 : 1.4);
            }
         }
         return false;
      });
      s.way();
   }

   static Consumer<Play> wakes(String spot) {
      return p -> Foes.wake(p.hunter, "c4", p.spot(spot).at(), "c4_fight", "again");
   }

   static void noWake(Play p) {
      Foes.noWake(p.hunter, "c4");
   }

   static boolean over(Play p, String group) {
      return Chapter4Slag.of(p.hunter, group).isEmpty();
   }

   static Chapter4Clinker clinker(Play p, String spot, String group, int level, boolean asleep) {
      return Chapter4Slag.make(Chapter4.CLINKER.get(), p.hunter, p.spot(spot).at(), group, level, asleep);
   }

   static void dark(Play p, int hold, int fade) {
      p.hunter.connection.send(new net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket(new com.huntercampaign.scenes.Scenes.Dark(0, hold, fade)));
   }

   /** The hunter stands here now. */
   static void stand(Play p, String spot) {
      Spots.Spot at = p.spot(spot);
      p.hunter.stopRiding();
      p.hunter.setDeltaMovement(Vec3.ZERO);
      p.hunter.fallDistance = 0.0F;
      p.hunter.connection.teleport(at.at().x, at.at().y, at.at().z, at.yaw(), 0.0F);
      p.hunter.setPos(at.at());
   }

   static boolean far(Play p, String spot, double far) {
      return p.hunter.position().subtract(p.spot(spot).at()).horizontalDistance() > far;
   }

   // ---------------------------------------------------------------- 1. forty kitchens

   private static void road() {
      Scene s = Scene.of("c4_road").needs("yard.way.start", "yard.way.start");
      s.act(p -> {
         if (!far(p, "yard.way.start", 300.0)) {
            p.story().set("c4.left", "yes"); // came on foot
         }
      });
      s.when("!c4.left", w -> w.bring("tess", "town.gate").near("town.gate", 7.0).talk("tess", "c4_leave", "c4.left=yes"));
      s.act(p -> {
         if (far(p, "yard.way.start", 300.0)) {
            dark(p, 50, 40);
            stand(p, "yard.way.start");
         }
      });
      s.mark("there");
      s.stand(p -> {
         if (p.hunter.distanceToSqr(p.spot("yard.way.start").at()) < 90000.0 && p.notes.get("carter") == null) {
            Chapter4Hand carter = Chapter4Hand.make(p.level(), "carter", p.spot("yard.way.carter"), Stance.STAND);
            p.notes.put("carter", carter);
            p.prop(carter, p.spot("yard.way.carter").at(), p.spot("yard.way.carter").yaw());
            carter.place(p.spot("yard.way.carter"), Stance.CHAT);
         }
      });
      s.sky(10600L, 1, 10000L, 12400L);
      s.near("yard.way.start", 26.0);
      s.card("CHAPTER FOUR", "THE CASTING YARD");
      s.act(p -> p.bring("tess", "yard.way.start")).free("tess").pause(60);
      s.near("yard.way.carter", 5.0);
      s.act(p -> ((Chapter4Hand)p.notes.get("carter")).look(p.hunter));
      s.run("talk c4_carts", 0, p -> Talk.open(p.hunter, (Chapter4Hand)p.notes.get("carter"), "c4_carts"), p -> !p.talking(), Play::hush);
      s.sound(SoundEvents.NOTE_BLOCK_CHIME.value(), "yard.way.carter", 1.0F, 1.3F);
      s.walk("tess", "yard.way.knot", 1.0);
      s.say("tess", "c4_road", "knot").say("tess", "c4_road", "knot2");
      s.free("tess").pause(10).done();
      s.add();
   }

   // ---------------------------------------------------------------- 2. hot is soft

   private static void clinkers() {
      Scene s = Scene.of("c4_clinkers").needs("yard.way.cut", "yard.way.start");
      s.stand(wakes("yard.way.wake"));
      s.act(p -> Chapter4Slag.clear(p.hunter, ""));
      s.near("yard.way.cut", 7.0);
      s.mark("first");
      s.sound(SoundEvents.BASALT_BREAK, "yard.way.clinker.1", 1.5F, 0.5F);
      s.say("tess", "c4_fight", "moves");
      s.aim("Let it jump, then hit it");
      s.until("the first", p -> clinker(p, "yard.way.clinker.1", "way", CLINKERS, false), p -> over(p, "way"));
      s.pause(24);
      s.mark("four");
      s.aim("");
      s.act(p -> p.sound(SoundEvents.BASALT_BREAK, "", 1.5F, 0.5F));
      s.until("the four", p -> {
         for (int i = 2; i <= 5; i++) {
            clinker(p, "yard.way.clinker." + i, "way", CLINKERS, false);
         }
      }, p -> {
         if (p.age == 70) { // a grey coat goes past
            Chapter4Greer greer = greer(p);
            greer.told();
            greer.place(p.spot("yard.way.end"));
            greer.along();
            p.say("Greer", "c4_fight", "wait");
         }
         if (p.age == 200) {
            p.say("Greer", "c4_fight", "there");
         }
         return p.age > 75 && over(p, "way");
      });
      s.mark("she");
      along(s);
      s.pause(20).act(p -> greer(p).told());
      s.act(p -> greer(p).look(p.hunter)).pause(16);
      talk(s, "greer", "c4_meet");
      s.act(p -> greer(p).walk(p.spot("yard.way.greer"), 1.3));
      s.look("tess", "hunter").talk("tess", "c4_nuisance");
      s.free("tess");
      s.act(Chapter4Scenes::noWake).done();
      s.add();
   }

   // ---------------------------------------------------------------- 3. four fires

   private static void yard() {
      Scene s = Scene.of("c4_yard").needs("yard.rim", "yard.look");
      s.stand(p -> {
         Chapter4Greer greer = greer(p);
         greer.told();
         if (greer.distanceTo(p.hunter) > 40.0F) {
            greer.place(Chapter4Road.ahead(p.level(), p.hunter.position()));
         }
      });
      s.sky(12200L, 200, 11500L, 13200L);
      leads(s, "yard.look", 4.5);
      s.pause(50);
      says(s, "greer", "c4_yard", "rim");
      s.say("tess", "c4_yard", "tess.rim");
      leads(s, "yard.rim", 7.0);
      s.mark("heap");
      leads(s, "yard.sorting", 8.0);
      says(s, "greer", "c4_yard", "heap");
      says(s, "sorter", "c4_yard", "sorter");
      s.mark("book");
      leads(s, "yard.book.greer", 7.0);
      says(s, "greer", "c4_yard", "book");
      s.walk("tess", "yard.book", 1.2).say("tess", "c4_yard", "tess.book").say("tess", "c4_yard", "tess.chair");
      says(s, "greer", "c4_yard", "chair");
      s.free("tess");
      s.mark("fires");
      leads(s, "yard.fire.2", 9.0);
      says(s, "greer", "c4_yard", "fires");
      says(s, "greer", "c4_yard", "thursday");
      s.mark("floor");
      leads(s, "yard.floor", 6.0);
      says(s, "greer", "c4_yard", "floor");
      leads(s, "yard.under", 6.0);
      s.sound(SoundEvents.COPPER_STEP, "yard.pin", 1.0F, 0.6F).pause(30);
      talk(s, "greer", "c4_what");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 4. hands wanted

   private static final int CALLS = 46;

   /** The bellows: somebody calls, and the pole is leaned on in time. True once four good ones are done. */
   static boolean blows(Play p, int fire, String word) {
      String spot = "yard.bellows." + fire;
      Chapter4Use.waits(p.hunter, spot, 3.6);
      int age = (int)p.notes.merge("c4.beat", 1, (a, b) -> (int)a + 1), good = (int)p.notes.getOrDefault("c4.good", 0), beat = age % CALLS;
      Vec3 at = p.spot(spot).at();
      if (beat == 0) {
         p.say("The bellows boy", "c4_hands", "now");
         p.sound(SoundEvents.NOTE_BLOCK_BASS.value(), spot, 1.5F, 1.2F);
         Fx.ring(p.level(), at.x, at.y + 0.1, at.z, 0xFFC060);
         p.notes.remove("c4.hit");
      }
      if (Chapter4Use.take(p.hunter, spot) && p.notes.get("c4.hit") == null) {
         p.notes.put("c4.hit", 1);
         boolean right = beat < 20 && age >= CALLS;
         good = right ? good + 1 : good;
         p.notes.put("c4.good", good);
         p.sound(right ? SoundEvents.RAVAGER_STUNNED : SoundEvents.WOODEN_TRAPDOOR_CLOSE, spot, 0.9F, right ? 1.4F : 0.7F);
         int[] f = Chapter4Shape.FIRES[fire - 1];
         Vec3 mouth = Vec3.atCenterOf(Chapter4Yard.zero(p.level()).offset(f[0], 6, f[1] + f[2] * 7));
         p.level().sendParticles(ParticleTypes.FLAME, mouth.x, mouth.y, mouth.z, right ? 40 : 4, 0.8, 0.8, 0.5, 0.03);
         if (!right) {
            p.say("The bellows boy", "c4_hands", "early");
         } else if (good < 4) {
            p.say("The bellows boy", "c4_hands", word + good);
         }
      }
      if (good >= 4) {
         Chapter4Use.done(p.hunter, spot);
         p.notes.remove("c4.good");
         p.notes.remove("c4.beat");
         return true;
      }
      return false;
   }

   private static void work() {
      Scene s = Scene.of("c4_work").needs("yard.sorter", "yard.foot");
      s.stand(p -> {
         Chapter4Greer greer = greer(p);
         greer.told();
         greer.place(p.spot("yard.haul.1.a"), Stance.CARRY);
         p.list("Sort five things with the sorter", "Blow the fire with the bellows boy", "Free the rope on the great crane");
         Foes.wake(p.hunter, "c4", p.spot("yard.crane").at(), "c4_hands", "fell");
         Chapter4Use.waits(p.hunter, "yard.crane.rope", 3.4);
      });
      says(s, "greer", "c4_hands", "greer.work");
      s.until("the three", p -> p.notes.put("c4.carry", 0), p -> {
         Story story = p.story();
         boolean sorted = story.holds("c4.sorted=yes"), blown = story.holds("c4.blown=yes"), freed = story.holds("c4.rope=yes");
         p.tick(0, sorted);
         p.tick(1, blown);
         p.tick(2, freed);
         List<String> way = new java.util.ArrayList<>();
         if (!sorted) {
            way.add("yard.sorting");
         }
         if (!blown) {
            way.add(story.holds("c4.blow=on") ? "yard.bellows.2" : "yard.boy.2");
         }
         if (!freed) {
            way.add("yard.crane");
         }
         p.way(way.toArray(String[]::new));
         Chapter4Greer she = greer(p);
         if (she.there() && p.age % 90 == 0) { // baskets, like everybody
            int n = (int)p.notes.merge("c4.carry", 1, (a, b) -> (int)a + 1);
            Spots.Spot to = p.spot(n % 2 == 0 ? "yard.haul.1.a" : "yard.haul.1.b");
            she.walk(to.at(), to.yaw(), 1.2, Stance.CARRY);
         }
         if (p.talking()) {
            return false;
         }
         if (!sorted && Chapter4Use.take(p.hunter, "sorter")) {
            open(p, "sorter", "c4_sorting");
         } else if (!blown && Chapter4Use.take(p.hunter, "bellows")) {
            story.set("c4.blow", "on");
            open(p, "bellows", "c4_blowing");
         }
         if (!blown && story.holds("c4.blow=on") && !far(p, "yard.bellows.2", 9.0) && blows(p, 2, "good")) {
            story.set("c4.blown", "yes");
            p.say("The bellows boy", "c4_hands", "blown");
         }
         if (!freed && Chapter4Use.take(p.hunter, "yard.crane.rope")) {
            story.set("c4.rope", "yes");
            p.sound(SoundEvents.LEASH_KNOT_BREAK, "", 1.5F, 0.7F);
            p.sound(SoundEvents.CHAIN_FALL, "yard.pin", 1.5F, 0.6F);
            p.say("You", "c4_hands", "view");
         }
         return story.holds("c4.sorted=yes") && story.holds("c4.blown=yes") && story.holds("c4.rope=yes");
      });
      s.act(p -> {
         p.list();
         p.way();
         Chapter4Use.done(p.hunter, "yard.crane.rope");
      });
      s.pause(70).done();
      s.add();
   }

   // ---------------------------------------------------------------- 5. the long table

   private static void supper() {
      Scene s = Scene.of("c4_supper").needs("yard.table", "yard.foot");
      s.stand(p -> Chapter4Crew.go(p.hunter, Chapter4Crew.Do.TABLE));
      greerAt(s, "yard.pot");
      s.sky(13300L, 260, 12800L, 14500L);
      s.near("yard.table", 6.0);
      s.bring("tess", "yard.table");
      s.sound(SoundEvents.NOTE_BLOCK_HARP.value(), "yard.table", 1.0F, 1.0F);
      says(s, "yardcook", "c4_hands", "cook.sit");
      s.act(p -> {
         Spots.Spot at = p.spot("yard.table.11");
         greer(p).walk(at.at(), at.yaw(), 1.2, Stance.SIT);
      });
      s.run("she sits down last", 260, p -> {
      }, p -> greer(p).there(), p -> {
         if (!greer(p).there()) {
            greer(p).place(p.spot("yard.table.11"), Stance.SIT);
         }
      });
      s.pause(20);
      talk(s, "greer", "c4_supper", "c4.supper=yes");
      s.say("tess", "c4_hands", "sad");
      s.mark("bowl");
      s.stand(p -> Chapter4Crew.go(p.hunter, Chapter4Crew.Do.TABLE));
      walks(s, "yard.pot", 1.2, Stance.STAND);
      s.act(p -> greer(p).walk(p.spot("yard.house.foot").at(), p.spot("yard.house.foot").yaw(), 1.2, Stance.CARRY)).pause(50);
      says(s, "yardcook", "c4_hands", "cook.night");
      s.look("tess", "hunter").say("tess", "c4_hands", "like").free("tess");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 6. the back foot

   private static void lesson(Scene s, int n, String goal, String name) {
      s.mark("lesson" + n);
      s.stand(p -> {
         greer(p).told();
         if (far(p, "yard.floor", 30.0) || greer(p).distanceTo(p.hunter) > 30.0F) {
            greer(p).place(p.spot("yard.floor.greer"));
         }
      });
      s.aim(goal);
      says(s, "greer", "c4_spar", name);
      s.until("lesson " + name, p -> greer(p).spar(n), p -> {
         Chapter4Greer she = greer(p);
         if (she.mode() != Chapter4Greer.SPAR) {
            she.spar(n);
         }
         if (she.touched == 59) {
            p.say("Greer", "c4_spar", "touched" + n);
         }
         int had = (int)p.notes.getOrDefault("c4.learned", 0);
         if (she.learned != had) {
            p.notes.put("c4.learned", she.learned);
            if (she.learned == 1) {
               p.say("Greer", "c4_spar", "once");
            }
         }
         if (far(p, "yard.floor", 24.0) && p.age % 200 == 0) {
            p.way("yard.floor");
         }
         return she.learned >= 2;
      });
      s.act(p -> {
         greer(p).told();
         p.notes.remove("c4.learned");
      });
      says(s, "greer", "c4_spar", name + ".done");
   }

   private static void spar() {
      Scene s = Scene.of("c4_spar").needs("yard.floor", "yard.foot");
      s.stand(p -> Chapter4Crew.go(p.hunter, Chapter4Crew.Do.WORK));
      s.sky(14600L, 200, 14400L, 17000L);
      s.act(p -> {
         greer(p).told();
         greer(p).place(p.spot("yard.floor.greer"));
      });
      s.near("yard.floor.you", 5.0);
      talk(s, "greer", "c4_spar_begin", "c4.spar=yes");
      lesson(s, 1, "Step past her lunge, twice", "foot");
      lesson(s, 2, "Wait for the third cut, twice", "late");
      lesson(s, 3, "Strike when the door opens, twice", "door");
      s.aim("");
      talk(s, "greer", "c4_spar_end");
      talk(s, "greer", "c4_ask_bowl", "c4.supperdoor");
      s.mark("bowl");
      s.when("c4.supperdoor=on", w -> {
         w.act(p -> p.aim("Take the covered bowl up to the house")).way("yard.house.door").near("yard.house.door", 3.0);
         w.sound(SoundEvents.WOODEN_TRAPDOOR_CLOSE, "yard.house.door", 0.8F, 1.4F).pause(30);
         w.until("talk c4_door", p -> com.huntercampaign.Talk.open(p.hunter, null, "c4_door"), p -> {
            if (!p.talking() && p.age % 60 == 59 && !p.story().holds("c4.supperdoor=heard") && p.at("yard.house.door", 4.0)) {
               com.huntercampaign.Talk.open(p.hunter, null, "c4_door");
            }
            return !p.talking() && p.story().holds("c4.supperdoor=heard");
         });
      });
      s.when("c4.supperdoor=heard", w -> w.act(p -> p.aim("Tell Greer")).near("yard.floor.greer", 5.0));
      s.when("c4.supperdoor=heard", w -> w.act(p -> p.aim("")).until("talk c4_bowl", p -> open(p, "greer", "c4_bowl"), p -> {
         if (!p.talking() && p.age % 60 == 59 && p.story().holds("c4.supperdoor=heard")) {
            open(p, "greer", "c4_bowl");
         }
         return !p.talking() && !p.story().holds("c4.supperdoor=heard");
      }));
      s.act(p -> Chapter4Later.sleep(p, "yard.foot"));
      s.sky(13600L, 1, 0L, 1L).pause(50).done();
      s.add();
   }

   // ---------------------------------------------------------------- 7. night shift

   private static void tips() {
      Scene s = Scene.of("c4_tips").needs("yard.tips", "yard.foot");
      s.sky(13800L, 1, 13700L, 18000L);
      s.stand(wakes("yard.tips.rest"));
      s.stand(p -> Chapter4Crew.go(p.hunter, Chapter4Crew.Do.WORK));
      s.run("the iron bar", 60, p -> Chapter4Slag.clear(p.hunter, ""), p -> {
         if (p.age % 12 == 0) {
            p.sound(SoundEvents.ANVIL_LAND, "", 0.6F, 1.3F);
         }
         return false;
      }, p -> {
      });
      along(s);
      s.say("Greer", "c4_fight", "shift");
      s.near("yard.tips", 9.0);
      s.act(p -> greer(p).hers = 0);
      wave(s, 1, "c4.w1", p -> {
         for (int i = 1; i <= 4; i++) {
            clinker(p, "yard.tips.clinker." + i, "tips", TIPS, false);
         }
      });
      wave(s, 2, "c4.w2", p -> {
         for (int i = 1; i <= 6; i++) { // from above, rolling
            Spots.Spot at = p.spot("yard.tips.clinker." + i);
            Chapter4Clinker one = Chapter4Slag.make(Chapter4.CLINKER.get(), p.hunter, at.at().add(1.5, 3.0, 0.0), "tips", TIPS, false);
            Vec3 by = p.hunter.position().subtract(one.position()).multiply(1.0, 0.0, 1.0).normalize();
            one.setDeltaMovement(by.x * 0.6, 0.3, by.z * 0.6);
         }
      });
      wave(s, 3, "c4.w3", p -> {
         Chapter4Clinker mother = clinker(p, "yard.tips.clinker.2", "tips", TIPS + 2, false);
         mother.brood(5);
         clinker(p, "yard.tips.clinker.4", "tips", TIPS, false);
      });
      s.mark("after");
      s.act(p -> {
         noWake(p);
         p.story().set("c4.hers", String.valueOf(greer(p).hers));
      });
      s.say("Greer", "c4_fight", "count");
      s.act(p -> greer(p).told());
      s.stand(p -> greer(p).told());
      walks(s, "yard.tips.rest", 1.3, Stance.GROUND);
      s.near("yard.tips.rest", 6.0);
      talk(s, "greer", "c4_wall");
      s.act(p -> Chapter4Later.sleep(p, "yard.foot"));
      s.sky(1200L, 1, 1100L, 1101L).pause(50).done();
      s.add();
   }

   private static void wave(Scene s, int n, String word, Consumer<Play> who) {
      s.mark("wave" + n);
      s.say("Greer", "c4_fight", "wave" + n);
      s.until("wave " + n, p -> {
         Chapter4Slag.clear(p.hunter, "tips");
         greer(p).along();
         who.accept(p);
      }, p -> p.age > 20 && over(p, "tips"));
      s.pause(40);
   }

   // ---------------------------------------------------------------- 8. the cold furnace

   private static void cold() {
      Scene s = Scene.of("c4_cold").needs("yard.cold", "yard.foot");
      s.stand(p -> Chapter4Crew.go(p.hunter, Chapter4Crew.Do.WORK));
      s.act(p -> {
         Chapter4Slag.clear(p.hunter, "");
         greer(p).told();
         greer(p).place(p.spot("yard.tap.4"));
      });
      s.pause(30);
      s.when("c4.village=asked", w -> w.say("tess", "c4_cold", "tess.village").pause(20));
      says(s, "greer", "c4_cold", "last");
      leads(s, "yard.cold", 7.0);
      says(s, "greer", "c4_cold", "moved");
      s.mark("moulds");
      s.stand(p -> {
         wakes("yard.cold").accept(p);
         if (p.notes.putIfAbsent("c4.asleep", 1) == null && p.story().get("c4.beast").isEmpty()) {
            Chapter4Slag.clear(p.hunter, "");
            for (int i = 1; i <= 6; i++) {
               clinker(p, "yard.cold.sleeper." + i, "moulds", DEEP, true);
            }
         }
      });
      along(s);
      s.near("yard.cold.in", 6.0);
      s.aim("Step softly past the sleepers");
      s.say("Greer", "c4_cold", "softly");
      s.near("yard.cold.arch", 3.5);
      s.mark("beast");
      s.stand(wakes("yard.cold.wake"));
      along(s);
      s.aim("Strike its back while it looks at Greer");
      s.until("the slagback", p -> {
         Chapter4Slag.clear(p.hunter, "beast");
         Chapter4Slagback beast = Chapter4Slag.make(Chapter4.SLAGBACK.get(), p.hunter, p.spot("yard.cold.beast").at(), "beast", BEAST, true);
         beast.turn(p.spot("yard.cold.middle").at(), 360.0F);
         p.say("Greer", "c4_cold", "there");
      }, p -> beast(p));
      s.act(p -> {
         p.story().set("c4.beast", "dead");
         noWake(p);
         Chapter4Use.done(p.hunter, "yard.cold.tin");
         p.aim("");
         greer(p).along();
      });
      s.mark("owed");
      s.pause(40).act(p -> {
         greer(p).told();
         greer(p).hat(false);
         greer(p).look(p.hunter);
      });
      talk(s, "greer", "c4_owed", "c4.owed=yes");
      s.aim("Take the tin from the old foundry").way("yard.cold.tin");
      s.until("the tin", p -> Chapter4Use.waits(p.hunter, "yard.cold.tin", 4.5), p -> Chapter4Use.take(p.hunter, "yard.cold.tin"));
      s.act(p -> {
         Chapter4Use.done(p.hunter, "yard.cold.tin");
         p.sound(SoundEvents.ARMOR_EQUIP_IRON.value(), "", 1.0F, 0.7F);
         p.give(hammer());
      });
      s.aim("").way();
      says(s, "greer", "c4_cold", "hammer");
      along(s);
      s.aim("Bring the tin out to the yard").near("yard.cold", 8.0).aim("");
      s.say("Greer", "c4_cold", "sleep");
      s.pause(20).done();
      s.add();
   }

   private static net.minecraft.world.item.ItemStack hammer() {
      net.minecraft.world.item.ItemStack one = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MACE);
      one.set(net.minecraft.core.component.DataComponents.ITEM_NAME, net.minecraft.network.chat.Component.literal("Master founder's hammer"));
      one.set(net.minecraft.core.component.DataComponents.LORE, new net.minecraft.world.item.component.ItemLore(List.of(net.minecraft.network.chat.Component.literal("Knock on it: it still sings."))));
      return one;
   }

   /** The fight with the Slagback as the goal line tells it; true when it is over. */
   private static boolean beast(Play p) {
      Chapter4Slagback beast = (Chapter4Slagback)Chapter4Slag.of(p.hunter, "beast").stream().findFirst().orElse(null);
      if (beast == null) {
         return p.age > 10;
      }
      Chapter4Greer she = greer(p);
      if (she.pinned()) {
         int held = (int)p.notes.getOrDefault("c4.held", 0);
         if (Chapter4Use.holding(p.hunter) && she.distanceTo(p.hunter) < 4.5) {
            held++;
            if (held % 12 == 0) {
               p.sound(SoundEvents.DEEPSLATE_STEP, "", 1.0F, 0.6F);
            }
         } else if (p.age % 4 == 0 && held > 0) {
            held--;
         }
         p.notes.put("c4.held", held);
         p.aim(held == 0 ? "Pull Greer out: hold on to her" : "Pull Greer out: " + Math.min(99, held * 100 / 60) + " of 100");
         if (held >= 60) {
            she.freed(p.hunter);
            p.say("Greer", "c4_cold", "angry");
         }
         return false;
      }
      p.aim(beast.asleep() ? "See what lies in the old hearth" : beast.mindsHunter() ? "Hold it: Greer has its back" : "Strike its back while it looks at Greer");
      return false;
   }
}
