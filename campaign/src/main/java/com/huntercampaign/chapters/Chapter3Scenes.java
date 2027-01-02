package com.huntercampaign.chapters;

import com.huntercampaign.Company;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.Tess;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.sololeveling.Fx;
import com.sololeveling.Jobs;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Madder, the eleven scenes of docs/campaign/CHAPTER-3.md. What is said in passing stands in talk/c3_scenes.json, the talks in talk/c3_*.json. */
final class Chapter3Scenes {
   private static final String SAID = "c3_scenes";

   private Chapter3Scenes() {
   }

   static void init() {
      line();
      washing();
      round();
      book();
      lamps();
      trade();
      cellar();
      motley();
      drain();
      phial();
      red();
      Chapter3Sides.init();
   }

   // ---------------------------------------------------------------- small help

   private static Folk folk(Play p, String who) {
      return (Folk)p.actor(who);
   }

   /** The hunter and who walks with them, somewhere else. Only in the dark. */
   static void travel(Play p, String spot) {
      Spots.Spot at = p.spot(spot);
      p.hunter.stopRiding();
      p.hunter.teleportTo(at.at().x, at.at().y, at.at().z);
      p.hunter.connection.teleport(at.at().x, at.at().y, at.at().z, at.yaw(), 0.0F);
      Company.fetch(p.hunter, Company.join(p.hunter));
   }

   /** Somebody stands there already: they walk; else they are simply there. */
   private static void come(Play p, String who, String spot, double pace) {
      Folk one = People.get(p.level(), who);
      if (one == null || one.gone() || one.position().distanceTo(p.spot(spot).at()) > 40.0) {
         place(p, who, spot);
      } else {
         p.actor(who);
         one.quiet(true);
         one.walk(p.spot(spot).at(), p.spot(spot).yaw(), pace);
      }
   }

   private static Folk place(Play p, String who, String spot) {
      if (!who.equals("greer")) {
         Chapter3People.make(p.level(), who, p.spot(spot));
      }
      return ((Folk)p.bring(who, spot)).quiet(true);
   }

   private static void dust(Play p, Vec3 at, int color, int many, double wide) {
      p.level().sendParticles(Chapter3Colour.dust(color, 1.3F), at.x, at.y, at.z, many, wide, wide * 0.6, wide, 0.0);
   }

   private static void free(Play p, String... who) {
      for (String one : who) {
         if (People.get(p.level(), one) != null) {
            p.actor(one);
            p.free(one);
         }
      }
   }

   // ---------------------------------------------------------------- 1. the line

   private static void line() {
      Scene s = Scene.of("line").needs("madder.line", "madder.line.start");
      s.when("!c3.off=yes", w -> {
         w.talk("tess", "c3_off", "c3.off=yes");
         w.dark(46, 30).pause(16).act(p -> travel(p, "madder.line.start")).pause(40);
      });
      s.mark("line");
      s.stand(p -> {
         if (!p.at("madder.line", 400.0)) {
            travel(p, "madder.line.start"); // came back from somewhere else altogether
         }
         p.way("madder.line");
      });
      s.sky(7000L, 60, 5000L, 9500L);
      s.send("tess", "madder.line", 1.0);
      s.until("the line", p -> p.at("madder.line", 7.0));
      s.way();
      s.say("tess", SAID, "stop").send("tess", "madder.line.tess", 1.0).pause(20).say("tess", SAID, "feet").look("tess", "hunter");
      s.talk("tess", "c3_line");
      s.walk("tess", "madder.line.post", 1.0).say("tess", SAID, "knot").look("tess", "hunter").say("tess", SAID, "knot2");
      s.bell(0.42F);
      s.act(p -> {
         // all the grey leaves, one way
         Vec3 at = p.spot("madder.line.tess").at();
         p.level().sendParticles(ParticleTypes.WHITE_ASH, at.x + 8.0, at.y + 4.0, at.z, 220, 9.0, 3.0, 9.0, 0.0);
         p.sound(SoundEvents.AZALEA_LEAVES_BREAK, "madder.line.tess", 1.4F, 0.5F);
      });
      s.pause(40).say("tess", SAID, "now").talk("tess", "c3_bell", "c3.bell").say("tess", SAID, "wool");
      s.mark("road");
      s.way("madder.gate");
      s.lead("tess", "madder.gate", 8.0);
      s.way().card("CHAPTER THREE", "MADDER").pause(50);
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 2. white washing

   private static void washing() {
      Scene s = Scene.of("washing").needs("madder.square", "madder.gate");
      s.act(p -> Chapter3People.town(p.level()));
      s.stand(p -> {
         place(p, "orla", "madder.vats.by");
         p.way("@orla");
      });
      s.hold("orla", "STIR").send("tess", "madder.phial.tess", 1.0);
      s.until("the vats", p -> p.at("madder.vats.by", 6.5));
      s.look("orla", "hunter").say("orla", SAID, "mind").talk("orla", "c3_washing").look("tess", "orla").say("tess", SAID, "white").look("orla", "tess").say("orla", SAID, "stops");
      s.act(p -> {
         place(p, "bastian", "madder.bastian.from");
         folk(p, "bastian").hold(com.huntercampaign.people.Stance.CARRY);
         folk(p, "orla").hold(com.huntercampaign.people.Stance.STIR);
      });
      s.walk("bastian", "madder.bastian", 1.3).hold("bastian", "CARRY").look("bastian", "hunter").talk("bastian", "c3_bastian").say("bastian", SAID, "blues").say("bastian", SAID, "wept");
      s.leave("bastian", "madder.home.3", 1.0);
      s.mark("pia");
      s.stand(p -> {
         place(p, "orla", "madder.vats.by");
         place(p, "pia", "madder.pia").face(p.hunter);
         p.way("@pia");
      });
      s.say("pia", SAID, "what").look("orla", "pia").say("orla", SAID, "seven").talk("pia", "c3_pia", "c3.red");
      s.say("pia", SAID, "think").look("orla", "hunter").say("orla", SAID, "first").say("orla", SAID, "doctor");
      s.mark("sick house");
      s.stand(p -> place(p, "hesper", "madder.sick.door"));
      s.act(p -> free(p, "orla", "pia"));
      s.way("madder.sick.yard").send("tess", "madder.sick.tess", 1.1);
      s.until("the sick house", p -> p.at("madder.sick.door", 6.0));
      s.way().look("hesper", "hunter").pause(24).talk("hesper", "c3_hesper", "c3.bag=yes");
      s.say("tess", SAID, "likes");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 3. the round

   private static void round() {
      Scene s = Scene.of("round").needs("madder.sick.door", "madder.sick.yard");
      s.stand(p -> {
         Folk hesper = People.get(p.level(), "hesper");
         if (hesper == null || hesper.gone()) {
            place(p, "hesper", "madder.sick.door");
         }
         p.actor("hesper");
      });
      s.sky(12300L, 500, 11500L, 13600L);
      s.act(p -> place(p, "corwen", "madder.corwen").hold(com.huntercampaign.people.Stance.HEAD_DOWN));
      s.way("madder.door.corwen").free("tess").lead("hesper", "madder.door.corwen", 5.0);
      s.way("madder.in.corwen").walk("hesper", "madder.in.corwen", 1.0);
      s.until("the weaver", p -> p.at("madder.in.corwen", 3.6));
      s.way().look("hesper", "corwen").hold("hesper", "PALM");
      s.act(p -> {
         dust(p, p.actor("hesper").getEyePosition().add(0.0, -0.4, 0.0), 0xB0202C, 14, 0.15);
         p.sound(SoundEvents.WOOL_STEP, "@hesper", 0.8F, 1.4F);
      });
      s.say("hesper", SAID, "thread").say("hesper", SAID, "what.colour").pause(20).say("corwen", SAID, "whatever").look("hesper", "hunter").say("hesper", SAID, "answer").hold("hesper", "READ").say("hesper", SAID, "third.week");
      s.mark("second door");
      s.act(p -> free(p, "corwen"));
      s.act(p -> {
         place(p, "orla", "madder.in.orla");
         place(p, "pia", "madder.bed.orla").face(p.hunter);
      });
      s.way("madder.door.orla").lead("hesper", "madder.door.orla", 5.0);
      s.way("@pia").walk("hesper", "madder.in.orla", 1.0);
      s.until("Pia", p -> p.hunter.distanceTo(p.actor("pia")) < 5.0F);
      s.way().look("pia", "hesper").hold("pia", "PALM").look("hesper", "pia").pause(50).say("pia", SAID, "grey").say("hesper", SAID, "rude").look("hesper", "hunter").say("hesper", SAID, "cold");
      s.talk("hesper", "c3_cold");
      s.say("hesper", SAID, "still").say("orla", SAID, "no");
      s.mark("third door");
      s.act(p -> free(p, "orla", "pia"));
      s.way("madder.nobody").lead("hesper", "madder.nobody", 5.0);
      s.way("madder.nobody.in").walk("hesper", "madder.nobody.in", 0.8);
      s.until("nobody", p -> p.at("madder.nobody.in", 4.5));
      s.way().pause(50).say("hesper", SAID, "got.up").look("hesper", "hunter").say("tess", SAID, "which.way").hold("hesper", "POINT").pause(50).say("hesper", SAID, "this.door");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 4. the book

   private static Chapter3Thing thing(Play p, int kind, int color, String who, String label, String spot) {
      Spots.Spot at = p.spot(spot);
      Chapter3Thing one = Chapter3Thing.of(p.level(), kind, color, who, label);
      return p.prop(one, at.at(), at.yaw());
   }

   private static void sleepers(Play p) {
      for (int i = 1; i <= 8; i++) {
         if (p.has("madder.bed." + i)) {
            Spots.Spot bed = p.spot("madder.bed." + i);
            Vec3 head = Vec3.directionFromRotation(0.0F, bed.yaw());
            p.prop(Chapter3Thing.of(p.level(), Chapter3Thing.SLEEPER, 0, "", ""), bed.at().add(head.scale(1.5)).add(0.0, 0.5625, 0.0), bed.yaw() + 180.0F);
         }
      }
   }

   private static void book() {
      Scene s = Scene.of("book").needs("madder.sick.in", "madder.nobody");
      s.stand(Chapter3Scenes::sleepers);
      s.sky(15000L, 400, 14000L, 21000L);
      s.stand(p -> {
         Folk hesper = People.get(p.level(), "hesper");
         if (hesper == null || hesper.gone()) {
            place(p, "hesper", "madder.sick.door");
         }
         p.actor("hesper");
         p.aim("Go back to the sick house with Hesper");
      });
      s.way("madder.sick.door").lead("hesper", "madder.sick.door", 6.0);
      s.way("madder.sick.by").walk("hesper", "madder.sick.hesper", 1.0).send("tess", "madder.sick.by", 1.0);
      s.until("inside", p -> p.at("madder.sick.by", 4.5));
      s.stand(p -> thing(p, Chapter3Thing.BOOK, 0, "c3.book", "Hesper's book", "madder.sick.book"));
      s.look("hesper", "hunter").say("hesper", SAID, "everybody").say("tess", SAID, "everybody.tess");
      s.aim("").way("madder.sick.book");
      s.until("use c3.book", p -> p.used("c3.book"));
      s.way().until("the pages", p -> p.open("", "c3_page"), p -> !p.talking() && p.age > 5 && reread(p));
      s.look("tess", "hesper").look("hesper", "tess").say("tess", SAID, "let.go").say("hesper", SAID, "yes").say("tess", SAID, "down").say("hesper", SAID, "thursday");
      s.talk("tess", "c3_thursday", "c3.thursday");
      s.say("hesper", SAID, "sorry").pause(50).say("tess", SAID, "pump").say("hesper", SAID, "never.so.well");
      s.mark("trade");
      s.stand(p -> {
         if (!p.at("madder.sick.by", 30.0)) {
            p.way("madder.sick.by");
         }
         place(p, "hesper", "madder.sick.hesper");
      });
      s.look("hesper", "hunter").hold("hesper", "READ").talk("hesper", "c3_name", "c3.line=empty");
      s.done();
      s.add();
   }

   /** Closed before one came to his page: the book still lies there. */
   private static boolean reread(Play p) {
      if (p.story().get("c3.page").equals("read")) {
         return true;
      }
      p.way("madder.sick.book");
      if (p.used("c3.book") || p.at("madder.sick.book", 1.8) && p.age % 40 == 0) {
         p.open("", "c3_page");
      }
      return false;
   }

   // ---------------------------------------------------------------- 5. lamps out

   private static final int[] WAVES = {3, 5, 5};

   private static void lamp(Play p, int n, boolean lit) {
      BlockPos at = BlockPos.containing(p.spot("madder.lamp." + n).at());
      BlockPos own = p.level().getBlockState(at).is(Blocks.LANTERN) || p.level().getBlockState(at).is(Blocks.CHAIN) ? at : at.above();
      if (lit) {
         p.level().setBlock(own, Blocks.LANTERN.defaultBlockState(), 2 | 16);
         p.sound(SoundEvents.FLINTANDSTEEL_USE, "madder.lamp." + n, 0.6F, 1.1F);
      } else if (p.level().getBlockState(own).is(Blocks.LANTERN)) {
         p.level().setBlock(own, Blocks.CHAIN.defaultBlockState(), 2 | 16); // a burnt-out wick
         p.sound(SoundEvents.FIRE_EXTINGUISH, "madder.lamp." + n, 0.8F, 0.8F);
         p.level().sendParticles(ParticleTypes.LARGE_SMOKE, own.getX() + 0.5, own.getY() + 0.5, own.getZ() + 0.5, 8, 0.1, 0.2, 0.1, 0.01);
      }
   }

   private static void lit(Play p, boolean all) {
      for (int i = 1; i <= 8; i++) {
         lamp(p, i, all);
      }
   }

   private static void showLamps(Play p, int wave) {
      int out = (int)p.notes.getOrDefault("out", 0);
      p.list("Lamps burning: " + (8 - out) + " of 8", "Moths still to beat: " + living(p).size(), "Wave " + wave + " of 3");
   }

   @SuppressWarnings("unchecked")
   private static List<Chapter3Moth> living(Play p) {
      List<Chapter3Moth> all = (List<Chapter3Moth>)p.notes.computeIfAbsent("moths", k -> new ArrayList<Chapter3Moth>());
      all.removeIf(one -> !one.isAlive() || one.isRemoved() || one.mode() == Chapter3Moth.AWAY);
      return all;
   }

   private static void wave(Play p, int n) {
      int out = (int)p.notes.getOrDefault("out", 0), many = WAVES[n - 1] + Math.min(2, out); // a lamp lost is felt in the next wave, but one bad wave does not lose the night
      p.notes.put("out", 0);
      lit(p, true);
      List<Chapter3Moth> all = living(p);
      Vec3 door = p.spot("madder.sick.door").at().add(0.0, 1.6, 0.3);
      for (int i = 0; i < many; i++) {
         boolean big = n == 3 && i == 0;
         Vec3 from = p.spot("madder.sky." + (1 + (i * 2 + n) % 6)).at().add(i * 0.9 - 2.0, i % 3, 0.0);
         // one after the other: about as long as one of them takes to strike down
         from = from.add(from.subtract(door).multiply(1.0, 0.0, 1.0).normalize().scale(i * 7.0));
         all.add(Chapter3Moth.make(p.level(), big, from, Chapter3Moth.LAMP).to(door, moth -> {
            int gone = Math.min(8, (int)p.notes.merge("out", 1, (a, b) -> (int)a + (int)b));
            lamp(p, gone, false);
            if (gone == 1 || gone == 4) {
               p.say("hesper", SAID, "lamp.out");
            }
         }));
      }
      p.sound(SoundEvents.PHANTOM_FLAP, "madder.sick.yard", 1.6F, 0.9F);
   }

   private static boolean waved(Play p, int n) {
      List<Chapter3Moth> all = living(p);
      showLamps(p, n);
      if (p.age % 130 == 90 && !all.isEmpty()) {
         // Hesper throws at whichever comes nearest
         Mob hesper = p.actor("hesper");
         all.stream().filter(one -> one.distanceTo(hesper) < 17.0F).min((a, b) -> Float.compare(a.distanceTo(hesper), b.distanceTo(hesper)))
            .ifPresent(one -> Chapter3Hesper.powder(p.level(), hesper.getEyePosition(), one.position().add(0.0, 0.4, 0.0)));
      }
      if (p.age > 20 * 100) {
         all.forEach(Chapter3Moth::away); // none of them hides for ever
      }
      return p.age > 20 && all.isEmpty();
   }

   private static void lamps() {
      Scene s = Scene.of("lamps").needs("madder.sick.yard", "madder.sick.by");
      s.stand(Chapter3Scenes::sleepers);
      s.sky(17000L, 100, 15500L, 21500L);
      s.stand(p -> {
         if (!p.notes.containsKey("hesper")) {
            p.notes.put("hesper", 1);
            place(p, "hesper", "madder.sick.hesper");
         }
      });
      s.pause(30).act(p -> lamp(p, 3, false)).pause(40).look("hesper", "hunter").say("hesper", SAID, "thread.white");
      s.sound(SoundEvents.WOOL_HIT, "madder.sick.door", 1.4F, 0.6F).pause(30).sound(SoundEvents.WOOL_HIT, "madder.sick.door", 1.6F, 0.6F);
      s.say("hesper", SAID, "colour").say("tess", SAID, "outside");
      s.mark("yard");
      s.stand(p -> {
         Chapter3.guard(p.hunter, "madder.sick.in", "Hesper", "wake.lamps");
         place(p, "hesper", "madder.sick.door");
         p.way("madder.sick.yard");
         lit(p, true);
      });
      s.free("tess");
      s.until("the yard", p -> p.at("madder.sick.yard", 9.0));
      s.way();
      for (int i = 1; i <= 3; i++) {
         int n = i;
         s.until("wave " + n, p -> wave(p, n), p -> waved(p, n));
         if (n == 1) {
            s.say("tess", SAID, "pretty").pause(50);
         } else if (n == 2) {
            s.say("hesper", SAID, "relight").pause(70);
         }
      }
      s.act(p -> {
         p.list();
         lit(p, true);
         Chapter3.guard(p.hunter, null, "", "");
         p.sound(SoundEvents.BELL_BLOCK, "madder.square", 2.0F, 0.8F);
      });
      s.pause(50).look("hesper", "hunter").say("hesper", SAID, "clothes.moths").hold("hesper", "POINT").say("hesper", SAID, "fly").say("hesper", SAID, "daylight");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 6. trade

   private static boolean chosen(Play p) {
      var data = Sys.data(p.hunter);
      return Jobs.of(data) != Jobs.Job.NONE || Jobs.trial(data) != Jobs.Job.NONE || data.level < Jobs.JOB_LEVEL || p.story().get("c3.trade").equals("later");
   }

   /** From 34 on the work of the night is counted up to the level at which one may choose. */
   private static void upTo40(Play p) {
      var data = Sys.data(p.hunter);
      if (data.level < 34 || data.level >= Jobs.JOB_LEVEL) {
         return;
      }
      long missing = -(long)data.xp;
      for (int l = data.level; l < Jobs.JOB_LEVEL; l++) {
         missing += Sys.xpForLevel(l);
      }
      Sys.addXp(p.hunter, Math.max(0, missing), false);
      for (int i = 0; i < 20 && data.level < Jobs.JOB_LEVEL; i++) {
         Sys.addXp(p.hunter, Sys.xpForLevel(data.level), false);
      }
   }

   /** The three bolts of the third loft that still have a pattern, in the order they are eaten. */
   private static List<Chapter3Cloth> patterned(Play p) {
      List<Chapter3Cloth> all = p.level().getEntitiesOfClass(Chapter3Cloth.class, new net.minecraft.world.phys.AABB(p.spot("madder.loft.3.up").at(), p.spot("madder.loft.3.up").at()).inflate(12.0, 5.0, 12.0), one -> one.patterned() > 0);
      all.sort(java.util.Comparator.comparingInt(Chapter3Cloth::patterned));
      return all;
   }

   /** The first loft: as soon as somebody comes, one after another puts its tongue into a lamp. */
   private static void sips(Play p, List<Chapter3Moth> all) {
      if (p.age % 20 != 0 || !p.at("madder.loft.1", 17.0) || all.stream().filter(one -> one.mode() == Chapter3Moth.SIP).count() >= (all.size() > 3 ? 2 : 1)) {
         return;
      }
      for (Chapter3Moth one : all) {
         if (one.mode() == Chapter3Moth.SIP || one.hue() == Chapter3Moth.FED || one.act() == com.huntercampaign.client.Chapter3Parts.SWOOP || one.act() == com.huntercampaign.client.Chapter3Parts.FALLEN) {
            continue;
         }
         Vec3 best = null;
         for (int i = 1; p.has("madder.loft.1.lamp." + i); i++) {
            Vec3 lamp = p.spot("madder.loft.1.lamp." + i).at().add(0.0, 0.4, 0.0);
            if (p.level().getBlockState(BlockPos.containing(lamp)).is(Blocks.LANTERN) && Math.abs(lamp.y - one.getY()) < 3.0 && all.stream().noneMatch(other -> other.mode() == Chapter3Moth.SIP && other.at(lamp)) && (best == null || lamp.distanceToSqr(one.position()) < best.distanceToSqr(one.position()))) {
               best = lamp;
            }
         }
         if (best != null) {
            Vec3 lamp = best;
            one.sip(lamp, () -> {
               BlockPos at = BlockPos.containing(lamp);
               if (p.level().getBlockState(at).is(Blocks.LANTERN)) {
                  p.level().setBlock(at, Blocks.CHAIN.defaultBlockState(), 2 | 16);
                  p.level().playSound(null, at, SoundEvents.FIRE_EXTINGUISH, net.minecraft.sounds.SoundSource.BLOCKS, 0.8F, 0.8F);
               }
            });
            if (p.notes.putIfAbsent("told", true) == null) {
               p.say("tess", SAID, "sips");
            }
            return;
         }
      }
   }

   private static void loft(Play p, int n) {
      List<Chapter3Moth> all = living(p);
      int many = n == 1 ? 7 : 8;
      for (int i = 1; i <= many; i++) {
         if (p.has("madder.loft." + n + ".moth." + i)) {
            all.add(Chapter3Moth.make(p.level(), false, p.spot("madder.loft." + n + ".moth." + i).at(), Chapter3Moth.SIT));
         }
      }
      if (n > 1) {
         all.add(Chapter3Moth.make(p.level(), true, p.spot("madder.loft." + n + ".big").at(), Chapter3Moth.SIT));
      }
      switch (n) {
         case 1 -> {
            for (int i = 1; p.has("madder.loft.1.lamp." + i); i++) {
               p.level().setBlock(BlockPos.containing(p.spot("madder.loft.1.lamp." + i).at()), Blocks.LANTERN.defaultBlockState().setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true), 2 | 16);
            }
         }
         case 2 -> {
            all.forEach(Chapter3Moth::sheet);
            for (int i = 1; p.has("madder.loft.2.ash." + i); i++) {
               thing(p, Chapter3Thing.JAR, Chapter3Thing.ASH, "jar.ash" + i, "Throw the ashes", "madder.loft.2.ash." + i);
            }
         }
         default -> {
            List<Chapter3Cloth> bolts = patterned(p);
            bolts.forEach(one -> one.eaten(false));
            all.stream().filter(Chapter3Moth::big).forEach(one -> one.eats(bolts, p.spot("madder.loft.3.up").at().y));
         }
      }
   }

   private static boolean cleared(Play p, int n) {
      List<Chapter3Moth> all = living(p);
      p.list("Loft " + n + " of 3: " + (n == 1 ? "the lamps" : n == 2 ? "the sheets" : "the bolts"), "Moths still in it: " + all.size());
      if (n == 1) {
         sips(p, all);
      } else if (n == 2 && p.at("madder.loft.2", 13.0) && all.stream().anyMatch(one -> one.mode() == Chapter3Moth.HUNT)) {
         int seen = (int)p.notes.merge("seen", 1, (a, b) -> (int)a + (int)b);
         if (seen == 1) {
            p.say("tess", SAID, "sheets");
         } else if (seen == 130) {
            p.say("tess", SAID, "ashes");
         }
      }
      if (p.age > 20 * 60 && p.age % 200 == 0 || all.size() <= 2 && p.at("madder.loft." + n, 24.0) && p.age % 60 == 0) {
         all.stream().filter(one -> one.mode() == Chapter3Moth.SIT).forEach(Chapter3Moth::rouse);
      }
      if (p.age > 20 * 300 && p.at("madder.loft." + n, 30.0)) {
         all.forEach(Chapter3Moth::away);
      }
      return p.age > 10 && all.isEmpty();
   }

   /** Tess has an eye for a moth too; what the trial still wants comes out of the wood. */
   private static boolean trialDone(Play p) {
      var data = Sys.data(p.hunter);
      if (Jobs.trial(data) == Jobs.Job.NONE) {
         living(p).forEach(Chapter3Moth::away);
         return true;
      }
      List<Chapter3Moth> all = living(p);
      int kills = Jobs.TRIAL_KILLS - Jobs.trialKills(data), elites = Jobs.TRIAL_ELITES - Jobs.trialElites(data);
      p.list("The trial still asks for " + Math.max(Math.max(kills, 0), elites) + " more");
      int sent = (int)p.notes.getOrDefault("sent", 0);
      if (all.size() < 3 && p.age % 30 == 10) {
         if (sent >= 24) {
            all.forEach(Chapter3Moth::away);
            return true; // the System goes on counting elsewhere
         }
         p.notes.put("sent", sent + 1);
         boolean big = elites > 0 && all.stream().noneMatch(Chapter3Moth::big);
         all.add(Chapter3Moth.make(p.level(), big, p.hunter.position().add(Math.cos(sent * 2.4) * 15.0, 9.0, Math.sin(sent * 2.4) * 15.0), Chapter3Moth.HUNT));
      }
      return false;
   }

   private static void trade() {
      Scene s = Scene.of("trade").needs("madder.sick.table", "madder.sick.in");
      s.stand(Chapter3Scenes::sleepers);
      s.sky(1000L, 300, 0L, 9000L);
      s.stand(p -> {
         place(p, "hesper", "madder.sick.hesper");
         p.aim("Talk to Hesper in the sick house");
         p.way("@hesper");
      });
      s.talk("hesper", "c3_trade", "c3.asked=yes").act(Chapter3Scenes::upTo40);
      s.say("tess", SAID, "snore");
      s.when("!c3.trade=later", w -> {
         w.stand(p -> {
            if (Sys.data(p.hunter).level < Jobs.JOB_LEVEL) {
               p.say("hesper", SAID, "not.yet");
            }
         });
         w.aim("").way("@hesper");
         w.until("use hesper", p -> {
            if (!p.talking() && p.used("hesper")) {
               p.open("hesper", "c3_later");
            }
            return !p.talking() && chosen(p);
         });
      });
      s.mark("lofts");
      s.act(p -> free(p, "hesper"));
      s.stand(p -> {
         p.aim("Clear the moths out of the drying lofts");
         Chapter3.guard(p.hunter, "madder.square", "Orla", "wake.lofts");
      });
      s.free("tess");
      for (int i = 1; i <= 3; i++) {
         int n = i;
         s.mark("loft " + n);
         s.way("madder.loft." + n);
         s.until("loft " + n, p -> loft(p, n), p -> cleared(p, n));
         s.way().say("tess", SAID, "loft" + n);
      }
      s.until("the trial", Chapter3Scenes::trialDone);
      s.mark("written");
      s.stand(p -> {
         p.list();
         Chapter3.guard(p.hunter, null, "", "");
         p.aim("Tell Hesper what you are");
         place(p, "hesper", "madder.sick.hesper");
         p.way("madder.sick.by");
      });
      s.until("the table", p -> p.at("madder.sick.by", 5.0));
      s.way().aim("").look("hesper", "hunter").hold("hesper", "READ").act(p -> {
         String job = Jobs.of(Sys.data(p.hunter)).name().toLowerCase(java.util.Locale.ROOT);
         p.say("hesper", SAID, List.of("blade_dancer", "berserker", "mage", "ranger", "guardian").contains(job) ? "is." + job : "is.none");
      }).pause(80);
      s.act(p -> place(p, "orla", "madder.sick.in").face(p.hunter));
      s.say("orla", SAID, "watched").talk("orla", "c3_key", "c3.key=yes");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 7. the cellar

   private static void phialStands(Play p) {
      Vec3 at = p.spot("madder.cellar.still").at().add(0.0, 2.1, -1.0);
      p.prop(Chapter3Thing.of(p.level(), Chapter3Thing.PHIAL, 0, "", "The phial"), at, 0.0F);
   }

   private static void cellar() {
      Scene s = Scene.of("cellar").needs("madder.cellar.in", "madder.dye.door");
      s.stand(p -> {
         Chapter3Colour.cellar(p.level(), -1, false, Vec3.ZERO, 0.0);
         Chapter3Place.drain(p.level(), 0);
         Folk orla = People.get(p.level(), "orla");
         if (orla == null || orla.gone() || !orla.told()) {
            place(p, "orla", "madder.dye.door");
         }
         p.actor("orla");
         phialStands(p);
      });
      s.free("tess").way("madder.dye.in").lead("orla", "madder.dye.in", 6.0);
      s.way("madder.cellar.stair").say("orla", SAID, "stair").lead("orla", "madder.cellar.stair", 5.0);
      s.way("madder.cellar.door").lead("orla", "madder.cellar.door", 5.0);
      s.act(p -> p.sound(SoundEvents.IRON_DOOR_OPEN, "madder.cellar.door", 1.0F, 0.7F)).pause(20);
      s.way("madder.cellar.look").send("orla", "madder.cellar.orla", 0.9);
      s.act(p -> {
         place(p, "hesper", "madder.cellar.hesper");
         if (Chapter3Hesper.of(p.hunter) == null) {
            folk(p, "hesper").hold(com.huntercampaign.people.Stance.LOOK_UP);
         }
         Chapter3Motley.hang(p.hunter);
      });
      s.until("the colours", p -> p.at("madder.cellar.look", 6.0));
      s.way().act(p -> p.sound(SoundEvents.AMETHYST_BLOCK_CHIME, "", 1.4F, 0.6F)).pause(70);
      s.look("orla", "hunter").say("orla", SAID, "we.were").pause(60).look("hesper", "hunter").hold("hesper", "POLISH").say("hesper", SAID, "dust").hold("hesper", "STAND");
      s.act(p -> dust(p, p.spot("madder.cellar.still").at().add(0.0, 2.6, -1.0), 0xD8324A, 12, 0.1)).sound(SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, "madder.cellar.still", 2.0F, 1.0F);
      s.say("hesper", SAID, "one").say("hesper", SAID, "careful");
      s.look("orla", "madder.cellar.hang").hold("orla", "POINT").say("orla", SAID, "green").pause(30);
      s.act(p -> p.sound(SoundEvents.PHANTOM_AMBIENT, "madder.cellar.hang", 2.0F, 0.5F));
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 8. Motley

   private static boolean motleyDead(Play p) {
      if (p.story().get("c3.motley").equals("dead") && p.level().getEntities(Chapter3.MOTLEY.get(), one -> one.isAlive()).isEmpty()) {
         return true;
      }
      if (p.age % 20 == 0 && p.at("madder.cellar.middle", 60.0)) {
         var there = p.level().getEntities(Chapter3.MOTLEY.get(), one -> one.isAlive());
         Chapter3Motley one = there.isEmpty() ? Chapter3Motley.hang(p.hunter) : (Chapter3Motley)there.get(0);
         if (one.mode() == Chapter3Motley.WAITING && p.at("madder.cellar.look", 7.0) && p.hunter.isAlive()) {
            one.begin();
         }
         p.way(one.mode() == Chapter3Motley.WAITING ? new String[] {"madder.cellar.look"} : new String[0]);
      }
      return false;
   }

   private static void motley() {
      Scene s = Scene.of("motley").needs("madder.cellar.middle", "madder.cellar.in");
      s.stand(p -> {
         Chapter3.guard(p.hunter, "madder.cellar.in", "Orla", "wake.cellar");
         Chapter3Colour.cellar(p.level(), -1, false, Vec3.ZERO, 0.0);
         place(p, "orla", "madder.cellar.in");
         place(p, "hesper", "madder.cellar.hesper");
         phialStands(p);
         int[] colors = {Chapter3Thing.RED, Chapter3Thing.BLUE, Chapter3Thing.YELLOW};
         for (int i = 1; i <= 8; i++) {
            if (p.has("madder.cellar.jar." + i)) {
               thing(p, Chapter3Thing.JAR, colors[i % 3], "jar." + i, "Throw it", "madder.cellar.jar." + i);
            }
         }
      });
      s.free("tess");
      s.until("Motley", Chapter3Scenes::motleyDead);
      s.act(p -> {
         Chapter3.guard(p.hunter, null, "", "");
         p.way();
         Chapter3Colour.cellar(p.level(), -1, false, p.spot("madder.cellar.middle").at(), 0.25);
      });
      s.pause(60).say("tess", SAID, "dead").say("orla", SAID, "my.green");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 9. the drain

   private static void drain() {
      Scene s = Scene.of("drain").needs("madder.cellar.drain", "madder.cellar.in");
      s.stand(p -> {
         Chapter3Place.drain(p.level(), 1);
         come(p, "hesper", "madder.cellar.drain.hesper", 1.0);
         come(p, "orla", "madder.cellar.drain.orla", 1.0);
         p.way("madder.cellar.drain");
         phialStands(p);
      });
      s.send("tess", "madder.cellar.drain.tess", 1.0);
      s.until("the hole", p -> p.at("madder.cellar.drain", 4.0));
      s.way().look("hesper", "madder.cellar.drain").say("hesper", SAID, "animal").pause(40).say("tess", SAID, "running").say("tess", SAID, "food").say("hesper", SAID, "way").pause(40);
      s.hold("hesper", "READ").say("hesper", SAID, "orders").say("hesper", SAID, "close").say("hesper", SAID, "date").say("tess", SAID, "knew").say("hesper", SAID, "nobody");
      s.look("hesper", "hunter").talk("hesper", "c3_drain", "c3.book");
      s.when("c3.book=burnt", w -> w.act(p -> {
         Vec3 at = p.actor("hesper").position().add(0.0, 1.0, 0.0);
         p.level().sendParticles(ParticleTypes.FLAME, at.x, at.y, at.z, 24, 0.2, 0.2, 0.2, 0.02);
         p.sound(SoundEvents.FLINTANDSTEEL_USE, "@hesper", 1.0F, 1.0F);
      }).pause(20).say("hesper", SAID, "burnt"));
      s.when("c3.book=kept", w -> w.say("hesper", SAID, "kept"));
      s.stand(p -> {
         thing(p, Chapter3Thing.PLUG, 0, "c3.plug", "Push", "madder.cellar.plug");
         p.aim("Push the oak plug into the drain");
         p.way("madder.cellar.plug");
      });
      s.say("tess", SAID, "plug");
      s.until("use c3.plug", p -> p.used("c3.plug"));
      s.way().act(p -> {
         p.level().getEntitiesOfClass(Chapter3Thing.class, p.hunter.getBoundingBox().inflate(40.0), one -> one.kind() == Chapter3Thing.PLUG).forEach(one -> one.discard());
         Chapter3Place.drain(p.level(), 2);
         p.sound(SoundEvents.BARREL_CLOSE, "madder.cellar.drain", 1.6F, 0.5F);
         p.sound(SoundEvents.CHAIN_PLACE, "madder.cellar.drain", 1.2F, 0.7F);
      });
      s.pause(50).say("tess", SAID, "stopped").say("hesper", SAID, "up");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 10. one phial

   private static void phial() {
      Scene s = Scene.of("phial").needs("madder.greer", "madder.dye.door");
      s.stand(p -> {
         place(p, "greer", "madder.greer").hold(com.huntercampaign.people.Stance.SIT);
         place(p, "hesper", "madder.pump.hesper");
         place(p, "orla", "madder.phial.orla");
         place(p, "pia", "madder.phial.pia");
         p.way("@greer");
      });
      s.sky(12200L, 300, 11600L, 12900L);
      s.send("tess", "madder.phial.tess", 1.1);
      s.until("the square", p -> p.at("madder.phial", 10.0));
      s.way().look("greer", "hunter").say("greer", SAID, "bottle").say("greer", SAID, "bread").talk("greer", "c3_greer");
      s.say("greer", SAID, "price");
      s.stand(p -> {
         Folk hesper = folk(p, "hesper");
         hesper.face(p.hunter).hold(com.huntercampaign.people.Stance.PALM);
         p.prop(Chapter3Thing.of(p.level(), Chapter3Thing.PHIAL, 0, "", "The phial"), hesper.position().add(Vec3.directionFromRotation(0.0F, hesper.getYRot()).scale(0.5)).add(0.0, 0.9, 0.0), 0.0F);
      });
      s.say("hesper", SAID, "ground").say("hesper", SAID, "slowly").say("hesper", SAID, "you.do.it").talk("hesper", "c3_phial", "c3.phial");
      s.mark("given");
      s.act(p -> p.level().getEntitiesOfClass(Chapter3Thing.class, p.hunter.getBoundingBox().inflate(30.0), one -> one.kind() == Chapter3Thing.PHIAL).forEach(one -> one.discard()));
      s.when("c3.phial=greer", w -> {
         w.hold("greer", "STAND").look("greer", "hunter").act(p -> p.sound(SoundEvents.GLASS_PLACE, "@greer", 1.0F, 1.3F)).pause(40).say("greer", SAID, "remember");
         w.leave("greer", "madder.gate", 1.2);
         w.pause(40).walk("hesper", "madder.phial.pia", 0.9).hold("hesper", "KNEEL").pause(30);
         w.act(p -> {
            p.sound(SoundEvents.SHEEP_SHEAR, "@hesper", 1.0F, 0.8F);
            dust(p, p.spot("madder.phial.pia").at().add(0.0, 1.0, 0.0), 0xB0202C, 30, 0.3);
         }).pause(30).act(Chapter3Scenes::scarf).pause(30);
      });
      s.when("c3.phial=town", w -> {
         w.walk("hesper", "madder.pump", 0.9).hold("hesper", "KNEEL").pause(20).act(p -> {
            p.sound(SoundEvents.BOTTLE_EMPTY, "madder.pump", 1.2F, 0.8F);
            dust(p, p.spot("madder.pump").at().add(0.0, 0.3, 0.0), 0xD8324A, 30, 0.3);
         });
         w.pause(60).say("orla", SAID, "nothing").act(p -> {
            Chapter3Colour.town(p.level(), p.spot("madder.pump").at(), 0.28);
            p.sound(SoundEvents.BEACON_ACTIVATE, "madder.pump", 1.6F, 0.7F);
         });
         w.pause(110).hold("hesper", "LOOK_UP").pause(60).hold("greer", "STAND").look("greer", "hunter").say("greer", SAID, "pretty.greer").say("greer", SAID, "worth");
         w.leave("greer", "madder.gate", 1.1);
      });
      s.mark("red");
      s.act(p -> {
         String who = p.story().get("c3.phial").equals("greer") ? "pia_red" : "pia";
         if (People.get(p.level(), who) == null) {
            place(p, who, "madder.phial.pia");
         }
         Folk pia = folk(p, who);
         pia.face(p.hunter).hold(com.huntercampaign.people.Stance.LOOK_UP);
         p.say(who, SAID, "is.it.red");
      });
      s.pause(60).look("orla", "hunter").say("orla", SAID, "thats.it").pause(50);
      s.act(p -> {
         String who = p.story().get("c3.phial").equals("greer") ? "pia_red" : "pia", said = p.story().get("c3.red");
         p.say(who, SAID, "said." + (said.isEmpty() ? "hot" : said));
         folk(p, who).hold(com.huntercampaign.people.Stance.CHEER);
      });
      s.pause(90);
      s.when("c3.side.red=done", w -> w.act(p -> p.say(p.story().get("c3.phial").equals("greer") ? "pia_red" : "pia", SAID, "poppy")).pause(80));
      s.done();
      s.add();
   }

   private static void scarf(Play p) {
      Chapter3Ground.of(p.level()).scarf = true;
      Chapter3Ground.of(p.level()).setDirty();
      Folk pia = People.get(p.level(), "pia");
      if (pia != null) {
         p.free("pia");
         pia.discard();
      }
      place(p, "pia_red", "madder.phial.pia").face(p.hunter);
      p.sound(SoundEvents.ARMOR_EQUIP_LEATHER.value(), "madder.phial.pia", 1.0F, 1.0F);
   }

   // ---------------------------------------------------------------- 11. red

   private static final int[] SIX = {Chapter3Cloth.RED, Chapter3Cloth.BLUE, Chapter3Cloth.YELLOW, Chapter3Cloth.GREEN, Chapter3Cloth.ORANGE, Chapter3Cloth.PURPLE};

   /** Six long cloths on a line in Threescore's square, wherever a stretch of it is free. Once; they stay. */
   static boolean hang(ServerLevel level) {
      Spots.Spot square = Spots.get(level, "town.square");
      if (square == null || Chapter3Ground.of(level).cloths) {
         return square != null;
      }
      BlockPos middle = BlockPos.containing(square.at());
      for (int far = 4; far <= 20; far++) {
         for (int turn = 0; turn < 8; turn++) {
            boolean alongX = turn % 2 == 0;
            int side = turn / 2 % 2 == 0 ? far : -far, off = turn >= 4 ? 5 : -5;
            BlockPos from = middle.offset(alongX ? off - 7 : side, 0, alongX ? side : off - 7);
            if (free(level, from, alongX)) {
               for (int i = 0; i <= 13; i += 13) {
                  BlockPos p = alongX ? from.east(i) : from.south(i);
                     for (int y = 0; y < 5; y++) {
                        level.setBlock(p.above(y), Blocks.SPRUCE_FENCE.defaultBlockState(), 3);
                     }
               }
               Vec3 o = Vec3.atLowerCornerOf(from);
               float yaw = alongX ? 0.0F : 90.0F;
               double high = 4.85, sag = 0.35;
               Chapter3Cloth.make(level, new Chapter3Cloth.Spec(Chapter3Cloth.ROPE, alongX ? 7.0 : 0.5, high, alongX ? 0.5 : 7.0, yaw, 13.0, 1.0, sag, 0.0, 0, Chapter3Cloth.AWAY, 0), o, 0);
               for (int i = 0; i < 6; i++) {
                  double at = 1.45 + i * 2.02, t = at / 13.0, along = 0.5 + at;
                  Chapter3Cloth.make(level, new Chapter3Cloth.Spec(Chapter3Cloth.HANG, alongX ? along : 0.5, high - 4 * sag * t * (1 - t), alongX ? 0.5 : along, yaw, 1.6, 2.2 + i % 3 * 0.3, 0.0, 0.05, SIX[i], Chapter3Cloth.AWAY, 0), o, 0);
               }
               Chapter3Ground.of(level).cloths = true;
               Chapter3Ground.of(level).setDirty();
               return true;
            }
         }
      }
      return false;
   }

   private static boolean free(ServerLevel level, BlockPos from, boolean alongX) {
      for (int i = 0; i <= 13; i++) {
         BlockPos p = alongX ? from.east(i) : from.south(i);
         if ((i == 0 || i == 13) && !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP)) {
            return false;
         }
         for (int y = 0; y < 6; y++) {
            for (int a = -1; a <= 1; a++) {
               BlockPos q = (alongX ? p.south(a) : p.east(a)).above(y);
               if (!level.getBlockState(q).isAir() && !(y == 0 && level.getBlockState(q).canBeReplaced())) {
                  return false;
               }
            }
         }
      }
      return true;
   }

   private static void red() {
      Scene s = Scene.of("red").needs("madder.sick.door", "madder.phial");
      s.when("!hesper.with=yes", w -> {
         w.stand(p -> {
            come(p, "hesper", "madder.sick.door", 1.1);
            p.way("@hesper");
            p.aim("Say goodbye to Madder");
         });
         w.act(p -> free(p, "orla", "pia", "pia_red"));
         w.until("her bag is packed", p -> p.hunter.distanceTo(p.actor("hesper")) < 5.0F && p.at("madder.sick.door", 9.0));
         w.way().look("hesper", "hunter").say("hesper", SAID, "pulse").say("hesper", SAID, "roof").talk("hesper", "c3_with", "hesper.with=yes");
         w.act(p -> {
            p.free("hesper");
            People.leaves(p.level(), "hesper");
         });
      });
      s.aim("");
      s.when("!c3.home=yes", w -> {
         w.dark(50, 40).pause(16).act(p -> {
            p.story().set("c3.home", "yes");
            if (p.has("road.hill")) {
               travel(p, "road.hill");
            } else if (p.has("town.gate")) {
               travel(p, "town.gate");
            }
            if (p.has("town.square")) {
               People.town(p.level(), true);
            }
         });
         w.pause(50);
      });
      s.mark("street");
      s.sky(12500L, 200, 11900L, 13400L);
      s.stand(p -> {
         hang(p.level());
         p.way("town.square");
      });
      s.say("tess", SAID, "hill");
      s.until("the square", p -> !p.has("town.square") || p.at("town.square", 9.0));
      s.way().act(p -> {
         for (String who : List.of("osbert", "marrit")) {
            Folk one = People.get(p.level(), who);
            Vec3 by = Company.spot(p.hunter);
            if (one == null || one.distanceTo(p.hunter) > 30.0F) {
               p.bring(who, new Spots.Spot(by, p.hunter.getYRot() + 180.0F));
            } else {
               p.actor(who);
            }
            folk(p, who).quiet(true).face(p.hunter);
         }
      });
      s.say("tess", SAID, "colour.home").say("osbert", SAID, "did.she.say").pause(10);
      s.act(p -> com.huntercampaign.Ruddock.say(p.hunter, "Hesper", SAID, "wax", 0)).pause(90).say("osbert", SAID, "thursday.osbert").say("marrit", SAID, "bed");
      s.look("tess", "hunter").say("tess", SAID, "post.rider").say("tess", SAID, "anything");
      s.act(p -> free(p, "osbert", "marrit"));
      s.mark("night");
      s.stand(p -> {
         p.aim("Go up to your room");
         p.way("town.posthouse.bed");
      });
      s.free("tess");
      s.until("the room", p -> !p.has("town.posthouse.bed") || p.at("town.posthouse.bed", 5.0));
      s.way().aim("").sky(18000L, 120, 17600L, 19000L).pause(60);
      s.act(p -> p.notes.put("glow", 1)).look("tess", "hunter").say("tess", SAID, "early");
      s.run("the light", 160, p -> {
      }, p -> {
         glow(p);
         return p.age > 100;
      }, p -> {
      });
      s.talk("tess", "c3_window").say("tess", SAID, "no.").act(Chapter3Scenes::glow).bell(0.4F).pause(70);
      s.act(p -> {
         glow(p);
         Vec3 at = p.hunter.position().add(24.0, 6.0, 0.0);
         p.level().playSound(null, at.x, at.y, at.z, SoundEvents.BELL_RESONATE, net.minecraft.sounds.SoundSource.AMBIENT, 3.0F, 0.5F);
         p.level().playSound(null, at.x, at.y, at.z, SoundEvents.BELL_BLOCK, net.minecraft.sounds.SoundSource.AMBIENT, 2.0F, 0.5F);
      });
      s.pause(90).say("tess", SAID, "heard").pause(20);
      s.card("THREESCORE", "END OF CHAPTER THREE").pause(90);
      s.done();
      s.add();
   }

   /** Red light low in the east, where the middle lies. */
   private static void glow(Play p) {
      if (p.age % 6 != 0) {
         return;
      }
      Vec3 at = p.hunter.position();
      for (int i = -5; i <= 5; i++) {
         p.level().sendParticles(p.hunter, Chapter3Colour.dust(i % 2 == 0 ? 0xD0361E : 0xF06A2A, 4.0F), true, at.x + 70.0, at.y + 3.0, at.z + i * 7.0, 8, 1.0, 2.5, 3.5, 0.0);
      }
   }
}
