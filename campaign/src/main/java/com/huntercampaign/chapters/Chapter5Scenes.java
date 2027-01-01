package com.huntercampaign.chapters;

import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.Talk;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.huntercampaign.scenes.Stage;
import com.sololeveling.Sys;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The End of the Tracks: the ten scenes of docs/campaign/CHAPTER-5.md. The texts stand in talk/c5_*.json. */
final class Chapter5Scenes {
   static final int OPENS = 85;

   private Chapter5Scenes() {
   }

   static void init() {
      road();
      camp();
      ivo();
      day();
      fire();
      night();
      boss();
      dawn();
      after();
      wall();
   }

   // ---------------------------------------------------------------- small things they share

   /** Somebody of the camp, led by this scene from now on. */
   private static Folk one(Play p, String who) {
      return Chapter5Camp.take(p, who);
   }

   private static void put(Play p, String who, String spot, Stance stance) {
      one(p, who).place(p.spot(spot)).hold(stance).quiet(true);
   }

   private static void go(Play p, String who, String spot, double pace, Stance then) {
      Spots.Spot at = p.spot(spot);
      one(p, who).walk(at.at(), at.yaw(), pace).hold(then).quiet(true);
   }

   private static void stand(Play p, String spot) {
      Spots.Spot at = p.spot(spot);
      p.hunter.stopRiding();
      p.hunter.setDeltaMovement(Vec3.ZERO);
      p.hunter.fallDistance = 0.0F;
      p.hunter.connection.teleport(at.at().x, at.at().y, at.at().z, at.yaw(), 0.0F);
      p.hunter.setPos(at.at());
   }

   /** A line of somebody who is no part of the stage's own cast, and time to read it. */
   private static Scene says(Scene s, String title, String talk, String occasion, int ticks) {
      return s.run("say " + occasion, ticks, p -> Talk.passing(p.hunter, title, talk, occasion), p -> p.age >= ticks, p -> {
      });
   }

   private static void sound(Play p, SoundEvent what, String at, float loud, float pitch) {
      Vec3 from = p.spot(at).at();
      p.level().playSound(null, from.x, from.y, from.z, what, SoundSource.NEUTRAL, loud, pitch);
   }

   /** A talk with one of the camp that must end in this; whoever goes away from it is spoken to again when they come back. */
   private static Scene ask(Scene s, String who, String talk, String holds) {
      return s.until("use " + who + " " + talk, p -> {
         one(p, who).face(p.hunter).quiet(true);
         Talk.open(p.hunter, one(p, who), talk);
         p.notes.put("c5.left", false);
      }, p -> {
         if (p.talking()) {
            return false;
         }
         if (p.story().holds(holds)) {
            p.way();
            return true;
         }
         Folk he = one(p, who);
         double far = p.hunter.distanceTo(he);
         if (far > 6.0) {
            p.notes.put("c5.left", true);
         }
         boolean used = p.used(who);
         if (used || far < 3.5 && (boolean)p.notes.get("c5.left")) {
            p.notes.put("c5.left", false);
            Talk.open(p.hunter, he, talk);
         }
         return false;
      });
   }

   /** Every beat of the crowd's hearing: all heads at once. */
   private static void crowd(Play p, Stance stance) {
      for (String who : Chapter5Camp.people()) {
         one(p, who).hold(stance);
      }
      for (String who : Chapter5Looks.QUIET) {
         Folk quiet = com.huntercampaign.people.People.get(p.level(), who);
         if (quiet != null && quiet.there()) {
            quiet.hold(stance);
         }
      }
   }

   private static void freeCrowd() {
      Chapter5Camp.people().forEach(Chapter5Camp::give);
   }

   // ---------------------------------------------------------------- 1. what people put down

   private static boolean far(Play p) {
      return p.hunter.position().subtract(p.spot("c5.start").at()).horizontalDistance() > 300.0;
   }

   private static void road() {
      Scene s = Scene.of("c5_road").needs("c5.start", "c5.start");
      // chapter 4 ends in Threescore, and the tracks are twenty-seven thousand blocks off: out by the gate, and the rest in the dark
      s.act(p -> {
         if (!far(p) || !p.has("town.gate")) {
            p.story().set("c5.left", "yes");
         }
      });
      s.when("!c5.left", w -> w.bring("tess", "town.gate").near("town.gate", 7.0));
      s.act(p -> {
         p.story().set("c5.left", "yes");
         if (far(p)) {
            EndingBridge.dark(p, 0, 50, 40);
            stand(p, "c5.start");
            com.huntercampaign.Company.fetch(p.hunter, com.huntercampaign.Company.join(p.hunter));
         }
      });
      s.near("c5.start", 30.0);
      s.card("CHAPTER FIVE", "THE END OF THE TRACKS");
      s.sky(10200L, 200, 8500L, 11000L).rain(false);
      s.pause(60).say("tess", "c5_road", "first");
      String[] lines = {"chair", "cradle", "clock", "boots", "cage"};
      s.way("c5.stone");
      for (int i = 0; i < 5; i++) {
         String spot = "c5.put." + (i + 1);
         // whoever walks by on the other side, or runs, has seen it too
         s.until("near " + spot, p -> p.hunter.getX() > p.spot(spot).at().x - 4.0);
         s.say("tess", "c5_road", lines[i]);
      }
      s.near("c5.stone", 6.0);
      s.mark("stone");
      s.talk("tess", "c5_stone", "c5.stone=yes");
      s.say("tess", "c5_road", "clever").free("tess").done();
      s.add();
   }

   // ---------------------------------------------------------------- 2. tomorrow

   private static void camp() {
      Scene s = Scene.of("c5_camp").needs("c5.shore", "c5.stone");
      s.sky(12500L, 300, 12300L, 13200L);
      s.near("c5.rise", 5.0);
      s.send("tess", "c5.rise.tess", 1.2).pause(25).say("tess", "c5_camp", "down").free("tess");
      s.near("c5.shore", 9.0);
      s.mark("shore");
      s.sky(12700L, 60, 12300L, 13400L);
      s.act(p -> {
         for (int i = 1; i <= 12; i++) {
            put(p, Chapter5Camp.people().get(i - 1), "c5.crowd." + i, i % 4 == 0 ? Stance.ARMS_FOLDED : Stance.LISTEN);
         }
      });
      s.send("tess", "c5.shore.tess", 1.3);
      s.say("tess", "c5_camp", "what").pause(30);
      s.bell(1.0F);
      s.act(p -> crowd(p, Stance.LOOK_UP)).pause(45);
      s.say("tess", "c5_camp", "birds");
      s.act(p -> crowd(p, Stance.LISTEN));
      s.act(p -> one(p, "c5_carpenter").hold(Stance.WAVE));
      says(s, "Somebody at the front", "c5_camp", "hello", 50);
      s.act(p -> one(p, "c5_carpenter").hold(Stance.LISTEN)).pause(50);
      s.act(p -> Chapter5Net.sign(p.hunter, Chapter5Net.VOICE, p.spot("c5.cause.out").at().add(0.0, 4.0, 0.0), 50));
      s.sound(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, "c5.cause.mid", 3.0F, 0.6F);
      says(s, "From the fog", "c5_camp", "echo", 60);
      s.act(p -> crowd(p, Stance.CHEER)).pause(40);
      s.act(p -> {
         for (String who : Chapter5Camp.people()) {
            if (!who.equals("c5_maud")) {
               one(p, who).hold(Stance.CHAT);
            }
         }
         Folk maud = one(p, "c5_maud");
         Vec3 by = maud.position().subtract(p.hunter.position()).multiply(1.0, 0.0, 1.0).normalize().scale(1.9);
         maud.walk(p.hunter.position().add(by), 0.0F, 1.5).quiet(true);
      });
      s.run("maud comes", 160, p -> {
      }, p -> p.age > 10 && one(p, "c5_maud").there(), p -> {
      });
      ask(s, "c5_maud", "c5_camp", "c5.maud=met");
      s.free("tess").done();
      s.add();
   }

   // ---------------------------------------------------------------- 3. the one with the ladle

   private static void ivo() {
      Scene s = Scene.of("c5_ivo").needs("c5.kitchen", "c5.shore");
      s.sky(13100L, 200, 12900L, 14500L);
      s.act(p -> put(p, "ivo", "c5.pot", Stance.STIR));
      s.near("c5.guest", 5.5);
      s.send("tess", "c5.guest", 1.0);
      ask(s, "ivo", "c5_meet", "c5.ivo=seen");
      s.mark("seen");
      s.act(p -> {
         if (p.hunter.distanceTo(p.actor("tess")) > 8.0F || p.actor("tess").position().distanceTo(p.spot("c5.kitchen").at()) > 8.0) {
            p.bring("tess", "c5.guest");
         }
      });
      s.act(p -> {
         put(p, "ivo", "c5.kitchen", Stance.STAND);
         one(p, "ivo").face(p.actor("tess"));
      });
      s.look("tess", "tess").act(p -> p.bare(true)).pause(75);
      says(s, "Ivo", "c5_meet", "taller", 60);
      says(s, "Tess", "c5_meet", "age", 55);
      says(s, "Ivo", "c5_meet", "fingers", 75);
      // once, with the flat hand, not hard
      s.act(p -> {
         Vec3 to = p.spot("c5.kitchen").at(), at = to.add(p.actor("tess").position().subtract(to).multiply(1.0, 0.0, 1.0).normalize().scale(1.1));
         p.notes.put("c5.step", at);
         p.actor("tess").getNavigation().moveTo(at.x, at.y, at.z, 1.0);
      });
      s.pause(30).act(p -> {
         p.actor("tess").swing(net.minecraft.world.InteractionHand.MAIN_HAND);
         sound(p, SoundEvents.PLAYER_ATTACK_WEAK, "c5.kitchen", 0.7F, 1.1F);
         one(p, "ivo").hold(Stance.HEAD_DOWN);
      });
      s.pause(50);
      says(s, "Tess", "c5_meet", "fetch", 65);
      says(s, "Ivo", "c5_meet", "eat", 75);
      s.act(p -> {
         p.bare(false);
         one(p, "ivo").hold(Stance.STIR);
      });
      says(s, "Tess", "c5_meet", "noyes", 70);
      s.free("tess").done();
      s.add();
   }

   // ---------------------------------------------------------------- 4. a day here

   private static void day() {
      Scene s = Scene.of("c5_day").needs("c5.bed", "c5.guest");
      s.act(p -> {
         if (p.story().get("c5.morning").isEmpty()) {
            p.story().set("c5.morning", "yes");
            Steps.card(p.hunter, "", "MORNING");
            stand(p, "c5.bed");
            Chapter5Camp.begin();
         }
      });
      s.dark(30, 50).sky(1000L, 1, 500L, 9000L);
      s.act(p -> {
         put(p, "ivo", "c5.peel.1", Stance.SIT);
         var ruddock = p.story().get("ruddock.end").equals("walk") ? p.prop(new Ruddock(com.huntercampaign.Campaign.RUDDOCK.get(), p.level()), p.spot("c5.ruddock").at(), p.spot("c5.ruddock").yaw()) : null;
         p.notes.put("c5.ruddock", ruddock != null);
      });
      s.bring("tess", "c5.guest").pause(70);
      says(s, "Ivo", "c5_day", "morning", 90);
      s.list("Take soup to the three on the causeway", "Nail up the board on the tower", "Count the tents and tell Maud");
      says(s, "Ivo", "c5_day", "soup", 80);
      s.until("the three things", p -> p.notes.put("c5.said", 0), p -> {
         boolean soup = p.story().holds("c5.soup"), board = p.story().holds("c5.board"), tents = p.story().holds("c5.tents");
         p.tick(0, soup);
         p.tick(1, board);
         p.tick(2, tents);
         int done = (soup ? 1 : 0) + (board ? 1 : 0) + (tents ? 1 : 0);
         if (p.age % 10 == 0) {
            boolean up = p.hunter.getY() > p.spot("c5.tower").at().y + 3.0;
            p.way(java.util.stream.Stream.of(soup ? "" : "c5.end.4", board ? "" : up ? "c5.tower.top" : "c5.tower", tents ? "" : "c5.list").filter(w -> !w.isEmpty()).toArray(String[]::new));
         }
         // what the two say over the turnips, one stretch of it for each thing done; heard when one comes by
         int said = (int)p.notes.get("c5.said"), next = (int)p.notes.getOrDefault("c5.next", 0);
         if (p.at("c5.guest", 14.0) && !p.talking() && done > 0 && p.age >= next) {
            String[] all = {"Ivo:peel1", "Tess:peel1b", "Ivo:peel1c", "Tess:peel2", "Ivo:peel2b"};
            if (said < (done == 1 ? 3 : 5)) {
               String[] line = all[said].split(":");
               Talk.passing(p.hunter, line[0], "c5_day", line[1]);
               p.notes.put("c5.said", said + 1);
               p.notes.put("c5.next", p.age + 75);
            }
         }
         if ((boolean)p.notes.getOrDefault("c5.ruddock", false) && p.at("c5.ruddock", 6.0)) {
            p.notes.put("c5.ruddock", false);
            Talk.passing(p.hunter, "Ruddock", "c5_day", "ruddock");
         }
         return done == 3 && !p.talking();
      });
      s.way().list();
      says(s, "Ivo", "c5_day", "evening", 90);
      s.free("tess").done();
      s.add();
   }

   // ---------------------------------------------------------------- 5. the fire

   private static void fire() {
      Scene s = Scene.of("c5_fire").needs("c5.fire", "c5.guest");
      s.sky(15500L, 300, 15000L, 17500L);
      s.act(p -> put(p, "ivo", "c5.fire.1", Stance.SIT));
      s.bring("tess", "c5.fire.3");
      s.near("c5.fire", 4.0);
      says(s, "Ivo", "c5_fire", "sit", 70);
      s.mark("sit");
      s.act(p -> put(p, "ivo", "c5.fire.1", Stance.SIT));
      s.bring("tess", "c5.fire.3");
      s.until("use ivo by the fire", p -> {
         p.notes.put("c5.hint", false);
         Talk.open(p.hunter, one(p, "ivo"), "c5_fire");
      }, p -> {
         if (p.talking()) {
            return false;
         }
         boolean heard = p.story().holds("c5.heard");
         if (!(boolean)p.notes.get("c5.hint")) {
            p.notes.put("c5.hint", true);
            p.aim(heard ? "Go to sleep: the tent with the free bed" : "Sit down by Ivo again, or go to sleep");
            p.way("c5.bed");
            if (!heard) {
               Ruddock.say(p.hunter, "Tess", "c5_fire", "unfinished", 30);
            }
         }
         if (p.used("ivo") && !heard) {
            Talk.open(p.hunter, one(p, "ivo"), "c5_fire");
            p.notes.put("c5.hint", false);
         }
         return p.at("c5.bed", 2.6);
      });
      s.way().aim("");
      // what it will say back in the night, it has heard here
      says(s, "Tess", "c5_fire", "late", 50);
      says(s, "Ivo", "c5_fire", "coming", 70);
      s.free("tess").done();
      s.add();
   }

   // ---------------------------------------------------------------- 6. somebody called

   private static void night() {
      Scene s = Scene.of("c5_night").needs("c5.cause.in", "c5.bed");
      s.act(p -> {
         stand(p, "c5.bed");
         Chapter5Camp.begin();
      });
      s.dark(50, 60).sky(18200L, 1, 17900L, 19500L);
      s.bring("tess", "c5.cause.in");
      s.act(p -> {
         put(p, "ivo", "c5.cause.in", Stance.STAND);
         one(p, "ivo").setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.LANTERN));
      });
      s.pause(50).sound(SoundEvents.CHAIN_PLACE, "c5.kitchen", 2.0F, 1.3F).pause(40);
      s.act(p -> go(p, "ivo", "c5.cause.mid", 1.1, Stance.LISTEN));
      s.act(p -> Chapter5Net.sign(p.hunter, Chapter5Net.VOICE, p.spot("c5.cause.out").at().add(0.0, 4.0, 0.0), 60));
      s.sound(SoundEvents.ALLAY_AMBIENT_WITHOUT_ITEM, "c5.cause.in", 3.0F, 0.6F);
      says(s, "Tess's voice, from the fog", "c5_fire", "late", 70);
      s.way("c5.cause.in");
      s.until("near the causeway", p -> p.at("c5.cause.in", 8.0));
      s.way();
      s.act(p -> Chapter5Net.air(p.hunter, 0.6, 1200, false));
      s.talk("tess", "c5_voice", "c5.voice=yes");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 7. what answers

   private static void boss() {
      Scene s = Scene.of("c5_boss").needs("c5.cause.in", "c5.wake");
      s.sky(18400L, 1, 17900L, 21500L);
      s.bring("tess", "c5.wake.tess");
      s.act(p -> put(p, "ivo", "c5.bay.6", Stance.GROUND));
      s.until("what answers", p -> p.way("c5.cause.mid"), p -> {
         boolean beaten = p.story().holds("c5.beaten");
         Chapter5Bird he = Chapter5Bird.of(p.hunter);
         if (he == null) {
            if (beaten) {
               return true;
            }
            he = Chapter5Bird.make(p.hunter);
         }
         if (p.age % 10 == 0) {
            p.way(he.mode() == Chapter5Bird.WAITING ? new String[] {"c5.cause.mid"} : new String[0]);
            if (he.mode() == Chapter5Bird.WAITING && p.hunter.getX() > p.spot("c5.shore").at().x) {
               Chapter5Net.air(p.hunter, 0.8, 60, false);
            }
            if ((he.part() == 3 || beaten) && !p.notes.containsKey("c5.iron")) {
               p.notes.put("c5.iron", true);
               put(p, "ivo", "c5.iron", Stance.HAMMER);
            }
         }
         return false;
      });
      s.act(p -> Chapter5Net.air(p.hunter, 0.0, 1, false));
      s.aim("Go back to the shore");
      s.near("c5.cause.in", 9.0);
      s.aim("");
      says(s, "Ivo", "c5_fight", "after", 80);
      says(s, "Ivo", "c5_fight", "after2", 130);
      s.free("tess").done();
      s.add();
   }

   // ---------------------------------------------------------------- 8. dawn

   private static void dawn() {
      Scene s = Scene.of("c5_dawn").needs("c5.dawn.1", "c5.cause.in");
      s.sky(23300L, 120, 22900L, 23990L);
      s.act(p -> {
         for (int i = 1; i <= 12; i++) {
            if (i != 1) {
               go(p, Chapter5Camp.people().get(i - 1), "c5.crowd." + i, 1.2, Stance.LISTEN);
            }
         }
         go(p, "ivo", "c5.dawn.1", 1.0, Stance.STAND);
         go(p, "c5_maud", "c5.dawn.2", 1.0, Stance.STAND);
      });
      s.send("tess", "c5.dawn.4", 1.0);
      s.near("c5.dawn.3", 4.0);
      s.act(p -> p.bare(true)).pause(80);
      s.act(p -> one(p, "c5_carpenter").hold(Stance.WAVE));
      says(s, "Somebody at the front", "c5_dawn", "hello", 50);
      s.act(p -> {
         crowd(p, Stance.LISTEN);
         // nobody answers: for as long as it lasts not even the birds
         Chapter5Net.air(p.hunter, 0.0, 130, true);
      }).pause(140);
      s.act(p -> {
         p.bare(false);
         crowd(p, Stance.HEAD_DOWN);
         one(p, "c5_maud").hold(Stance.STAND);
         one(p, "ivo").face(p.hunter);
      });
      s.mark("choice");
      s.act(p -> put(p, "ivo", "c5.dawn.1", Stance.STAND));
      ask(s, "c5_maud", "c5_dawn", "ivo.end");
      s.free("tess").done();
      s.add();
   }

   // ---------------------------------------------------------------- 9. what you said

   private static void after() {
      Scene s = Scene.of("c5_after").needs("c5.kitchen", "c5.cause.in");
      s.sky(500L, 100, 0L, 4000L);
      s.when("ivo.end=home", x -> {
         x.act(p -> {
            go(p, "ivo", "c5.pot", 1.4, Stance.STAND);
            go(p, "c5_maud", "c5.guest", 1.4, Stance.STAND);
         });
         x.near("c5.guest", 9.0);
         says(x, "Ivo", "c5_after", "home1", 80);
         x.act(p -> one(p, "c5_maud").hold(Stance.STIR));
         says(x, "Ivo", "c5_after", "home2", 90);
         x.act(p -> go(p, "ivo", "c5.rise", 1.3, Stance.WAVE));
         x.send("tess", "c5.gate", 1.2).near("c5.gate", 8.0);
         x.run("he waves", 500, p -> {
         }, p -> one(p, "ivo").there() && p.age > 20, p -> put(p, "ivo", "c5.rise", Stance.WAVE));
         x.pause(50).act(p -> go(p, "ivo", "c5.leave", 1.3, Stance.STAND));
         says(x, "Tess", "c5_after", "home3", 110);
      });
      s.when("ivo.end=stays", x -> {
         x.act(p -> go(p, "ivo", "c5.pot", 1.4, Stance.HAMMER));
         x.near("c5.guest", 9.0);
         x.act(p -> {
            for (int i = 0; i < 4; i++) {
               sound(p, SoundEvents.ANVIL_LAND, "c5.pot", 0.5F, 1.5F);
            }
         });
         says(x, "Ivo", "c5_after", "stays1", 90);
         x.send("tess", "c5.guest", 1.2).pause(40);
         says(x, "Tess", "c5_after", "stays2", 110);
         x.act(p -> one(p, "ivo").hold(Stance.PALM)).pause(40);
         says(x, "Tess", "c5_after", "stays3", 80);
      });
      s.when("ivo.end=leads", x -> {
         x.act(p -> go(p, "ivo", "c5.list", 1.3, Stance.STAND));
         x.near("c5.list", 10.0);
         says(x, "Ivo", "c5_after", "leads1", 80);
         x.pause(50);
         says(x, "", "c5_after", "leads2", 90);
         x.act(p -> {
            crowd(p, Stance.CHEER);
            p.sound(SoundEvents.VILLAGER_CELEBRATE, "c5.list", 0.01F, 1.0F);
         }).pause(40);
         x.act(p -> {
            go(p, "ivo", "c5.rise", 1.3, Stance.WAVE);
            for (String who : Chapter5Looks.EVERY.subList(1, Chapter5Looks.EVERY.size())) {
               go(p, who, "c5.leave", 1.0 + p.hunter.getRandom().nextDouble() * 0.5, Stance.STAND);
            }
         });
         x.send("tess", "c5.gate", 1.2).near("c5.gate", 8.0);
         x.run("he waves", 500, p -> {
         }, p -> one(p, "ivo").there() && p.age > 20, p -> put(p, "ivo", "c5.rise", Stance.WAVE));
         says(x, "Ivo", "c5_after", "leads3", 100);
         x.act(p -> go(p, "ivo", "c5.leave", 1.2, Stance.STAND)).pause(80);
         says(x, "Tess", "c5_after", "leads4", 90);
      });
      s.free("tess").done();
      s.add();
   }

   // ---------------------------------------------------------------- 10. the wall

   /** What is missing to the level at which the fog lets a hunter in comes now, whatever was left out on the way. */
   static void grown(ServerPlayer hunter) {
      var data = Sys.data(hunter);
      for (int guard = 0; guard < 60 && data.level < OPENS; guard++) {
         Sys.addXp(hunter, Math.max(1L, Sys.xpForLevel(data.level) - data.xp), false);
      }
   }

   private static void wall() {
      Scene s = Scene.of("c5_wall").needs("c5.wall", "c5.cause.in");
      says(s, "Tess", "c5_wall", "you", 90);
      s.near("c5.cause.out", 6.0);
      s.act(p -> grown(p.hunter));
      s.near("c5.wall", 6.0);
      s.send("tess", "c5.wall", 1.2).pause(30);
      s.talk("tess", "c5_wall", "c5.sleeve=yes");
      s.mark("in");
      s.act(p -> grown(p.hunter)).free("tess");
      s.way("c5.in");
      // without Hollow Crown there is no wall to go through: then this is the end of it
      s.until("through the wall", p -> !net.neoforged.fml.ModList.get().isLoaded("hollow_crown") && !net.neoforged.fml.ModList.get().isLoaded("hollowcrown") || p.hunter.getX() > p.spot("c5.in").at().x - 8.0);
      s.way().act(p -> Steps.card(p.hunter, "THE END OF THE TRACKS", "END OF CHAPTER FIVE")).done();
      s.add();
   }

   /** Every word the chapter has set, for a fresh beginning. */
   static void forget(ServerPlayer hunter) {
      for (String word : java.util.List.of("c5.left", "c5.stone", "c5.maud", "c5.ivo", "c5.morning", "c5.soup", "c5.board", "c5.tents", "c5.heard", "c5.voice", "c5.met", "c5.beaten", "c5.falls", "ivo.end", "c5.sleeve", "c5.seven", "c5.one", "c5.bag", "c5.sella", "c5.paid.bag", "c5.paid.sella",
         "c5.paid.seven", "scene.mark")) {
         com.huntercampaign.Story.of(hunter).set(word, "");
      }
      Chapter5Camp.forget();
   }
}
