package com.huntercampaign.chapters;

import static com.huntercampaign.chapters.Chapter4Scenes.*;

import com.huntercampaign.Company;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import com.sololeveling.Fx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Chapter 4, scenes 9 to 13: the pour, what was under it, the duel, what becomes of it, and home. */
final class Chapter4Later {
   private Chapter4Later() {
   }

   static void init() {
      pour();
      truth();
      duel();
      choice();
      home();
   }

   /** A night goes by: black, and the hunter stands here. */
   static void sleep(Play p, String spot) {
      dark(p, 34, 30);
      p.hunter.setHealth(p.hunter.getMaxHealth());
      stand(p, spot);
      if (Company.tess(p.hunter) != null) {
         Company.fetch(p.hunter, Company.tess(p.hunter));
      }
   }

   private static void cast(Play p, int stage, int glow, int runs) {
      Chapter4Yard.stage(p.level(), stage, glow, runs);
   }

   // ---------------------------------------------------------------- 9. the pour

   private static final String[] FIRE = {"Mother", "Patience", "the Glutton", "Thursday"};

   private static void tap(Scene s, int n) {
      s.mark("fire" + n);
      s.say("Greer", "c4_pour", "call" + n);
      s.aim("Knock out the plug of " + FIRE[n - 1]).way("yard.tap." + n);
      s.until("tap " + n, p -> Chapter4Use.waits(p.hunter, "yard.tap." + n, 4.6), p -> Chapter4Use.take(p.hunter, "yard.tap." + n));
      s.act(p -> {
         Chapter4Use.done(p.hunter, "yard.tap." + n);
         p.way();
         p.sound(SoundEvents.ANVIL_LAND, "yard.tap." + n, 1.2F, 0.8F);
      });
   }

   /** The light runs down to the middle. */
   private static void runs(Scene s, int n) {
      s.act(p -> {
         cast(p, Chapter4Works.VEILED == Chapter4Yard.stage(p.level()) ? Chapter4Works.BARE : Chapter4Yard.stage(p.level()), n, (1 << n) - 1);
         p.sound(SoundEvents.LAVA_AMBIENT, "yard.tap." + n, 2.0F, 0.6F);
         p.sound(SoundEvents.FIRECHARGE_USE, "yard.tap." + n, 1.5F, 0.5F);
      });
      s.run("it runs " + n, 70, p -> {
      }, p -> {
         int[] f = Chapter4Shape.FIRES[n - 1];
         BlockPos zero = Chapter4Yard.zero(p.level());
         double v = f[1] + f[2] * (7 + Math.min(18, p.age * 0.35));
         p.level().sendParticles(ParticleTypes.LAVA, zero.getX() + f[0] + 0.5, zero.getY() + 1.2, zero.getZ() + v, 3, 0.3, 0.1, 0.6, 0.0);
         p.level().sendParticles(ParticleTypes.LARGE_SMOKE, zero.getX() + f[0] + 0.5, zero.getY() + 1.6, zero.getZ() + v, 2, 0.3, 0.1, 0.6, 0.01);
         return p.age >= 60;
      }, p -> {
      });
   }

   private static void pour() {
      Scene s = Scene.of("c4_pour").needs("yard.tap.1", "yard.foot");
      s.stand(p -> Chapter4Crew.go(p.hunter, Chapter4Crew.Do.ROUND));
      s.stand(wakes("yard.under"));
      s.act(p -> {
         Chapter4Slag.clear(p.hunter, "");
         sleep(p, "yard.foot");
         cast(p, Chapter4Works.BARE, 0, 0);
      });
      s.sky(17200L, 1, 17000L, 19500L);
      s.stand(p -> {
         Chapter4Greer greer = greer(p);
         greer.told();
         greer.hat(false);
         greer.place(p.spot("yard.lip"), Stance.HAT);
      });
      s.near("yard.under", 9.0);
      s.say("Greer", "c4_pour", "dark");
      tap(s, 1);
      runs(s, 1);
      tap(s, 2);
      runs(s, 2);
      tap(s, 3);
      runs(s, 3);
      s.mark("guests");
      s.say("Greer", "c4_pour", "guests");
      s.aim("Keep the clinkers out of the runs");
      s.until("the guests", p -> {
         Chapter4Slag.clear(p.hunter, "pour");
         greer(p).along();
         for (int i = 1; i <= 6; i++) {
            clinker(p, "yard.run.clinker." + i, "pour", TIPS + 4, false);
         }
      }, p -> p.age > 20 && over(p, "pour"));
      s.act(p -> {
         greer(p).told();
         greer(p).walk(p.spot("yard.lip").at(), 90.0F, 1.6, Stance.HAT);
      });
      tap(s, 4);
      s.pause(50).say("The bellows boy", "c4_pour", "not");
      s.mark("blow");
      s.aim("Lean on Thursday's pole when he calls").way("yard.bellows.4");
      s.until("thursday draws", p -> {
         Chapter4Hand boy = Chapter4Crew.of("bellows");
         if (boy != null) {
            boy.walk(p.spot("yard.boy.4"), 1.8);
         }
      }, p -> !far(p, "yard.bellows.4", 9.0) && blows(p, 4, "count"));
      s.aim("").way();
      s.say("The bellows boy", "c4_pour", "draws");
      runs(s, 4);
      s.pause(60);
      s.act(p -> Chapter4Crew.all().forEach(one -> one.hold(Stance.HAT)));
      s.say("One old voice", "c4_pour", "song");
      for (int i = 0; i < 14; i++) { // the hammer song, low
         float pitch = new float[] {0.6F, 0.6F, 0.8F, 0.9F, 0.8F, 0.6F, 0.67F, 0.6F, 0.6F, 0.9F, 1.0F, 0.9F, 0.8F, 0.6F}[i];
         s.sound(SoundEvents.NOTE_BLOCK_DIDGERIDOO.value(), "yard.under", 1.6F, pitch).sound(SoundEvents.NOTE_BLOCK_BASS.value(), "yard.lip", 1.2F, pitch).pause(i % 4 == 3 ? 14 : 9);
      }
      s.say("Greer", "c4_pour", "there");
      s.act(Chapter4Scenes::noWake).pause(30).done();
      s.add();
   }

   // ---------------------------------------------------------------- 10. what was under it

   private static void truth() {
      Scene s = Scene.of("c4_truth").needs("yard.under", "yard.foot");
      s.stand(p -> Chapter4Crew.go(p.hunter, Chapter4Crew.Do.ROUND));
      s.act(p -> {
         sleep(p, "yard.wake");
         cast(p, Chapter4Works.BARE, 4, 0);
      });
      s.sky(1000L, 1, 900L, 4500L);
      greerAt(s, "yard.pin.tess");
      s.pause(70);
      s.sound(SoundEvents.ANVIL_LAND, "yard.pin", 1.0F, 0.7F).pause(14).sound(SoundEvents.ANVIL_LAND, "yard.pin", 1.0F, 0.7F).pause(14);
      s.act(p -> {
         cast(p, Chapter4Works.OPEN, 0, 0);
         Vec3 at = p.spot("yard.pin").at();
         p.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.BROWN_TERRACOTTA.defaultBlockState()), at.x + 9.0, at.y + 8.0, at.z, 400, 7.0, 7.0, 7.0, 0.1);
         p.level().sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, at.x + 9.0, at.y + 2.0, at.z, 80, 7.0, 1.0, 7.0, 0.02);
         p.sound(SoundEvents.DEEPSLATE_BRICKS_BREAK, "yard.pin", 3.0F, 0.5F);
         p.sound(SoundEvents.ROOTED_DIRT_BREAK, "yard.pin", 3.0F, 0.5F);
      });
      s.pause(80);
      s.near("yard.under", 9.0);
      s.say("tess", "c4_truth", "tess");
      talk(s, "greer", "c4_truth");
      s.mark("house");
      s.stand(p -> {
         greer(p).told();
         if (greer(p).distanceTo(p.hunter) > 50.0F) {
            greer(p).place(p.spot("yard.pin.tess"));
         }
      });
      leads(s, "yard.house.foot", 7.0);
      leads(s, "yard.house.door", 5.0);
      talk(s, "greer", "c4_why", "c4.why=yes");
      s.mark("pin");
      s.act(p -> {
         dark(p, 20, 20);
         stand(p, "yard.edge");
      });
      s.stand(p -> {
         greer(p).told();
         greer(p).place(p.spot("yard.floor.greer"), Stance.READY);
      });
      s.bring("tess", "yard.pin.tess").look("tess", "hunter").pause(40);
      s.act(p -> greer(p).look(p.actor("tess")));
      s.say("tess", "c4_truth", "pin").say("Greer", "c4_truth", "hand").say("tess", "c4_truth", "no");
      s.act(p -> greer(p).look(p.hunter));
      talk(s, "greer", "c4_stand", "c4.stood=yes");
      s.done();
      s.add();
   }

   // ---------------------------------------------------------------- 11. who taught you

   private static void duel() {
      Scene s = Scene.of("c4_greer").needs("yard.floor", "yard.edge");
      s.stand(p -> Chapter4Crew.go(p.hunter, Chapter4Crew.Do.ROUND));
      s.stand(p -> {
         if (Chapter4Yard.stage(p.level()) != Chapter4Works.OPEN) {
            cast(p, Chapter4Works.OPEN, 0, 0);
         }
      });
      s.bring("tess", "yard.pin.tess").look("tess", "hunter");
      s.until("the duel", p -> {
         p.hunter.setHealth(p.hunter.getMaxHealth());
         if (!p.story().holds("c4.beaten=yes")) {
            greer(p).waits(p.hunter);
         }
      }, p -> {
         Chapter4Greer she = greer(p);
         if (!she.beaten() && !p.story().holds("c4.beaten=yes") && she.mode() != Chapter4Greer.WAITS && she.mode() != Chapter4Greer.DUEL) {
            she.waits(p.hunter);
         }
         if (p.age == 2) {
            p.actor("tess").setTarget(null);
         }
         return p.story().holds("c4.beaten=yes");
      });
      s.pause(16).act(p -> greer(p).show(Stance.HEAD_DOWN)).pause(34); // she looks at her back foot
      s.act(p -> greer(p).show(Stance.GROUND)).pause(30);
      s.say("Greer", "c4_duel", "foot").pause(20).done();
      s.add();
   }

   // ---------------------------------------------------------------- 12. one stroke

   private static void choice() {
      Scene s = Scene.of("c4_choice").needs("yard.pin", "yard.edge");
      s.stand(p -> {
         Chapter4Crew.go(p.hunter, Chapter4Crew.Do.HUSHED);
         Chapter4Greer greer = greer(p);
         greer.told();
         if (off(p, greer) > 14.0) {
            greer.place(p.spot("yard.floor.greer"));
         }
         greer.hold(Stance.GROUND);
      });
      s.bring("tess", "yard.pin.tess").look("tess", "hunter");
      s.act(p -> {
         Chapter4Hand sorter = Chapter4Crew.of("sorter");
         if (sorter != null) {
            sorter.walk(p.spot("yard.floor.you"), 1.4);
         }
      }).pause(40);
      s.say("The sorter", "c4_choice", "sorter").say("tess", "c4_choice", "tess").say("Greer", "c4_choice", "greer");
      s.way("yard.pin").near("yard.pin", 6.0);
      s.until("talk c4_choice", p -> com.huntercampaign.Talk.open(p.hunter, Company.tess(p.hunter), "c4_choice"), p -> {
         if (p.talking()) {
            return false;
         }
         if (!p.story().get("c4.end").isEmpty()) {
            return true;
         }
         if (p.age % 60 == 59 && p.at("yard.pin", 7.0)) {
            com.huntercampaign.Talk.open(p.hunter, Company.tess(p.hunter), "c4_choice");
         }
         return false;
      });
      s.mark("done");
      s.when("c4.end=broken", w -> {
         w.say("tess", "c4_choice", "pull").pause(20);
         w.act(p -> {
            cast(p, Chapter4Works.BROKEN, 0, 0);
            Vec3 at = p.spot("yard.pin").at();
            p.sound(SoundEvents.ANVIL_DESTROY, "yard.pin", 3.0F, 0.5F);
            p.sound(SoundEvents.COPPER_BREAK, "yard.pin", 3.0F, 0.5F);
            p.sound(SoundEvents.BELL_BLOCK, "yard.pin", 2.0F, 0.5F);
            p.level().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.COPPER_BLOCK.defaultBlockState()), at.x + 2.0, at.y + 5.0, at.z, 300, 2.0, 4.0, 3.0, 0.2);
         });
         w.pause(70).say("The sorter", "c4_choice", "broken").say("Greer", "c4_choice", "broken.greer");
      });
      s.when("c4.end=rung", w -> {
         w.say("Greer", "c4_choice", "once").pause(20);
         w.act(p -> {
            p.hunter.connection.send(new net.minecraft.network.protocol.game.ClientboundStopSoundPacket(null, SoundSource.RECORDS));
            p.bell(1.0F);
            p.sound(SoundEvents.BELL_BLOCK, "yard.pin", 4.0F, 0.5F);
            p.sound(SoundEvents.BELL_RESONATE, "yard.pin", 4.0F, 0.5F);
            Vec3 at = p.spot("yard.pin").at();
            Fx.ring(p.level(), at.x + 13.0, at.y + 0.5, at.z, 0xFFD890);
            Fx.ring(p.level(), at.x, at.y + 0.5, at.z, 0xFFD890);
         });
         w.pause(130).say("tess", "c4_choice", "heard").say("tess", "c4_choice", "heard2");
         w.act(p -> {
            cast(p, Chapter4Works.SILENT, 0, 0);
            p.sound(SoundEvents.CHAIN_BREAK, "yard.pin", 2.0F, 0.6F);
         }).say("Greer", "c4_choice", "word");
      });
      s.mark("ivo");
      s.say("The bread carter", "c4_choice", "ivo").pause(10).say("tess", "c4_choice", "darned");
      s.act(p -> greer(p).walk(p.spot("yard.house.foot").at(), 90.0F, 1.0, Stance.STAND));
      s.pause(60).free("tess");
      s.say("tess", "c4_choice", "leave").pause(20).done();
      s.add();
   }

   private static double off(Play p, Chapter4Greer greer) {
      return greer.position().subtract(p.spot("yard.floor").at()).horizontalDistance();
   }

   // ---------------------------------------------------------------- 13. counting smoke

   private static void home() {
      Scene s = Scene.of("c4_home").needs("town.square", "road.hill");
      s.act(p -> {
         boolean broken = p.story().holds("c4.end=broken");
         if (p.story().get("c4.counted").isEmpty()) {
            p.story().set("c4.counted", "yes");
            p.story().set("town.chimneys", String.valueOf(Math.max(12, p.story().number("town.chimneys")) + (broken ? 5 : 2)));
         }
         if (far(p, "road.hill", 300.0)) {
            Chapter4Greer.away(p.hunter);
            dark(p, 60, 40);
            stand(p, "road.hill");
            if (Company.tess(p.hunter) != null) {
               Company.fetch(p.hunter, Company.tess(p.hunter));
            }
         }
         trophy(p.level(), p.story(), broken);
      });
      s.sky(12300L, 1, 12000L, 13500L).pause(70);
      s.when("c4.end=broken", w -> w.say("tess", "c4_home", "count5"));
      s.when("c4.end=rung", w -> w.say("tess", "c4_home", "count2"));
      s.mark("square");
      s.bring("marrit", "town.smithy");
      s.near("town.smithy", 9.0);
      s.look("marrit", "hunter").say("marrit", "c4_home", "marrit").say("tess", "c4_home", "four").say("marrit", "c4_home", "shows");
      s.free("marrit");
      s.bring("osbert", "town.bellpost").hold("osbert", "PALM");
      s.near("town.bellpost", 6.0);
      s.when("c4.end=broken", w -> w.say("osbert", "c4_home", "osbert5"));
      s.when("c4.end=rung", w -> w.say("osbert", "c4_home", "osbert2"));
      s.free("osbert");
      s.mark("posy");
      s.sky(13700L, 200, 13300L, 14500L);
      s.bring("posy", "town.square").look("posy", "hunter").near("town.square", 8.0);
      s.talk("posy", "c4_posy");
      s.look("tess", "hunter").say("tess", "c4_home", "him").free("posy");
      s.sky(18000L, 200, 17900L, 19500L).pause(210);
      s.bell(0.5F).pause(90);
      s.card("THE CASTING YARD", "END OF CHAPTER FOUR").pause(90);
      s.done();
      s.add();
   }

   /** What was brought home lies by the smithy: shards under a cloth, or a tongue of iron on a rope. */
   static void trophy(ServerLevel level, com.huntercampaign.Story story, boolean broken) {
      Spots.Spot at = Spots.get(level, "town.smithy");
      if (at == null) {
         return;
      }
      BlockPos by = null;
      for (int i = 0; i < 48 && by == null; i++) { // the nearest free and level bit of ground that is in nobody's way
         double a = Math.toRadians(at.yaw() + 90.0 + i * 45.0), far = 3.0 + i / 8;
         BlockPos q = BlockPos.containing(at.at().x + Math.cos(a) * far, at.at().y + 0.1, at.at().z + Math.sin(a) * far);
         boolean free = level.canSeeSky(q) && level.canSeeSky(q.offset(1, 0, 1)); // beside the smithy, not in its door
         for (BlockPos r : BlockPos.betweenClosed(q, q.offset(1, 2, 1))) {
            free &= level.getBlockState(r).isAir();
         }
         for (BlockPos r : BlockPos.betweenClosed(q.below(), q.offset(1, -1, 1))) {
            free &= level.getBlockState(r).isFaceSturdy(level, r, net.minecraft.core.Direction.UP);
         }
         by = free ? q : null;
      }
      if (by == null || !story.get("c4.trophy").isEmpty()) {
         return;
      }
      story.set("c4.trophy", by.toShortString().replace(" ", ""));
      for (BlockPos q : BlockPos.betweenClosed(by, by.offset(1, 0, 1))) { // planks to lie on
         level.setBlock(q, Blocks.SPRUCE_SLAB.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
      }
      Chapter4Cloth c = new Chapter4Cloth(); // counted from the first plank
      if (broken) { // shards, leaning on one another, and a cloth half over them
         Block[] of = {Blocks.WAXED_COPPER_BLOCK, Blocks.WAXED_EXPOSED_COPPER, Blocks.WAXED_CUT_COPPER, Blocks.WAXED_EXPOSED_CUT_COPPER, Blocks.WAXED_COPPER_BLOCK};
         double[][] lie = {{0.2, 0.5, 0.3, 0.75, 1.35, 0.55}, {1.75, 0.5, 0.5, 1.15, 1.5, 0.8}, {0.45, 0.5, 1.7, 0.85, 1.2, 1.15}, {1.5, 0.5, 1.75, 1.05, 1.05, 1.3}, {1.0, 0.5, 0.25, 1.3, 0.95, 0.9}};
         for (int i = 0; i < lie.length; i++) {
            double[] p = lie[i];
            for (int k = 0; k < 2; k++) { // each bent once, as the wall of a great round thing is
               Vec3 a = new Vec3(p[0], p[1], p[2]), b = new Vec3(p[3], p[4], p[5]), side = b.subtract(a).cross(new Vec3(0, 1, 0)).normalize().scale(0.27);
               Vec3 off = side.scale(k == 0 ? -0.5 : 0.5), bend = b.subtract(a).cross(side).normalize().scale(k == 0 ? 0.0 : 0.05);
               c.pole(a.add(off).add(bend), b.add(off).add(bend), 0.28 - 0.03 * (i % 3), of[i]);
            }
         }
         c.cloth(new Vec3[] {new Vec3(1.15, 1.56, 0.1), new Vec3(1.6, 1.3, 0.1), new Vec3(1.98, 0.85, 0.1), new Vec3(2.12, 0.1, 0.1)}, new Vec3(0, 0, 1.7), 2, 0.05, Blocks.BROWN_WOOL);
      } else { // a tongue of iron, as long as a man, and the rope it came down on
         c.pole(new Vec3(0.25, 0.72, 0.3), new Vec3(1.5, 0.8, 1.45), 0.26, Blocks.POLISHED_BASALT);
         c.pole(new Vec3(1.32, 0.82, 1.28), new Vec3(1.72, 0.84, 1.65), 0.6, Blocks.POLISHED_DEEPSLATE);
         c.pole(new Vec3(0.14, 0.7, 0.2), new Vec3(0.3, 0.72, 0.35), 0.38, Blocks.CHISELED_DEEPSLATE);
         for (int k = 0; k < 3; k++) {
            for (int i = 0; i < 10; i++) {
               double w = Math.PI * 2.0 * i / 10.0, w2 = Math.PI * 2.0 * (i + 1) / 10.0, r = 0.36 - k * 0.05;
               c.pole(new Vec3(1.5 + Math.cos(w) * r, 0.54 + k * 0.07, 0.5 + Math.sin(w) * r), new Vec3(1.5 + Math.cos(w2) * r, 0.54 + k * 0.07, 0.5 + Math.sin(w2) * r), 0.08, Blocks.BROWN_WOOL);
            }
         }
      }
      Chapter4Cloth.write(level, by, c, "home", new net.minecraft.world.phys.AABB(by).inflate(4.0));
   }
}
