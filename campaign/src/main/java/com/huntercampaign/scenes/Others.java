package com.huntercampaign.scenes;

import com.huntercampaign.Story;
import com.huntercampaign.foes.Foes;
import com.huntercampaign.foes.Shed;
import com.huntercampaign.foes.Watch;
import com.huntercampaign.foes.Weigher;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.People;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.IronBarsBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** What the other builders make and the scenes only start: the town's people, the fights, the Pit's watch. */
final class Others {
   private Others() {
   }

   static void init() {
      // the road's fight ends its scene, not the step: there is a breath after it
      Foes.onWon("road", hunter -> Story.of(hunter).set("scene.road", "won"));
      // the ten in the shed are the ten who sit at the table afterwards
      Shed.bodies = (level, number, spot) -> People.make(level, "folk" + (13 + number), spot).quiet(true).hold(number % 3 == 0 ? Stance.HEAD_DOWN : Stance.STAND);
   }

   // ---------------------------------------------------------------- the town

   static void town(Play p, boolean freed) {
      if (Story.of(p.hunter).get("ruddock.end").equals("work")) {
         Folk ansel = People.get(p.level(), "ansel");
         if (ansel == null || ansel.distanceTo(p.hunter) > 48.0F) { // never before one's eyes
            People.leaves(p.level(), "ansel");
         }
      }
      People.town(p.level(), freed);
   }

   /** Somebody of the town waits at a spot for the scene; they walk there if the hunter could see them appear. */
   static void meets(Play p, String who, String spot, String stance) {
      Mob one = Cast.find(p, who);
      if (one != null && Stage.flat(one.position(), p.spot(spot).at()) < 30.0) {
         p.cast.put(who, one);
         if (Stage.flat(one.position(), p.spot(spot).at()) > 1.5) {
            Cast.walk(one, p.spot(spot), 1.3);
         }
      } else {
         p.bring(who, spot);
      }
      Cast.hold(p.actor(who), stance);
   }

   /** Work: two of his men stand at the gate now, and look the other way no more. */
   static void after(Play p) {
      if (p.story().get("ruddock.end").equals("work") && p.has("town.gate")) {
         Spots.Spot gate = p.spot("town.gate");
         Vec3 side = Vec3.directionFromRotation(0.0F, gate.yaw() + 90.0F);
         for (int i = 0; i < 2; i++) {
            p.bring("toll_man" + (i + 1), new Spots.Spot(Chapter1.low(p.level(), gate.at().add(side.scale(i == 0 ? 2.2 : -2.2))), gate.yaw() + 180.0F));
         }
      }
   }

   /** Everybody at the long table. The first place is the hunter's own, and Tess stands beside it. */
   static void table(Play p) {
      List<String> who = List.of("osbert", "marrit", "cook", "posy", "folk5", "folk7", "folk1", "folk9", "folk13", "folk20", "folk6", "folk16", "folk4");
      int spot = 2;
      for (String one : who) {
         while (spot <= 14 && !p.has("town.table." + spot)) {
            spot++;
         }
         Mob body = Cast.find(p, one);
         if (spot > 14 || body == null) {
            continue;
         }
         String name = "town.table." + spot++;
         p.cast.put(one, body);
         if (body.distanceTo(p.hunter) < 40.0F && Stage.flat(body.position(), p.spot(name).at()) < 40.0) {
            Cast.walk(body, p.spot(name), 1.3);
         } else {
            Cast.place(body, p.spot(name));
         }
         Cast.hold(body, one.equals("marrit") ? "ASLEEP" : "EAT");
      }
      Spots.Spot first = p.spot("town.table.1");
      Mob tess = p.actor("tess");
      Cast.walk(tess, new Spots.Spot(Chapter1.low(p.level(), first.at().add(Vec3.directionFromRotation(0.0F, first.yaw() + 180.0F).scale(1.3))), first.yaw()), 1.1);
   }

   static void greer(Play p) {
      p.bring("greer", "town.streetend");
      Cast.face(p.actor("greer"), p.hunter);
   }

   static void greerGone(Play p) {
      Mob greer = p.cast.remove("greer");
      if (greer != null) {
         greer.discard();
      }
   }

   /** The sexton behind the inn, over the pot. */
   static Mob sexton(ServerLevel level, Spots.Spot spot) {
      return People.make(level, "folk12", spot).hold(Stance.GROUND);
   }

   static void sextonGoes(Entity one) {
      if (one instanceof Folk folk && !folk.isRemoved()) {
         folk.free();
      }
   }

   // ---------------------------------------------------------------- the fights

   static void fight(Play p) {
      p.story().set("scene.road", "");
      p.actor("tess");
      p.free("tess");
      Foes.road(p.hunter, p.spot("road.tess").at());
   }

   static boolean beaten(Play p) {
      return p.story().get("scene.road").equals("won");
   }

   /** The three are picked up by whoever they have; nobody sees it. */
   static void roadClear(Play p) {
      Foes.clear(p.hunter, "road");
   }

   static void cold(Play p) {
      if (p.story().get("foes.cold").isEmpty()) {
         Foes.cold(p.hunter, p.spot("road.pitbend"));
      }
   }

   // ---------------------------------------------------------------- the Pit

   static void pit(Play p) {
      Watch.begin(p.hunter);
      p.story().set("foes.shed", "");
   }

   /** Whoever is not there, after coming back to the game as well as at the first time. */
   static void pitAgain(Play p) {
      Story story = p.story();
      AABB all = new AABB(p.spot("pit.shed").at(), p.spot("pit.shed").at()).inflate(200.0);
      boolean ten = !p.level().getEntitiesOfClass(Mob.class, all, one -> one.getPersistentData().contains("foes_captive") && one.isAlive()).isEmpty();
      if (!ten && !story.get("foes.shed").equals("gone")) {
         if (story.get("foes.shed").equals("going")) {
            story.set("foes.shed", "gone"); // they were on their way out when the game was left
            Foes.freed(p.hunter, Math.max(0, 10 - story.number("pit.freed")));
         } else {
            Shed.fill(p.hunter);
         }
      }
      if (!story.get("foes.weigher").equals("beaten") && p.level().getEntitiesOfClass(Weigher.class, all, Entity::isAlive).isEmpty()) {
         Foes.weigher(p.hunter, p.spot("pit.weigher"));
      }
   }

   /** The ten, on their way up the drain. */
   static void going(Play p) {
      if (p.age % 20 != 0 || !p.story().get("foes.shed").equals("going") || !p.has("pit.drain")) {
         return;
      }
      for (int i = 13; i <= 22; i++) {
         Folk one = People.get(p.level(), "folk" + i);
         if (one != null && one.there() && one.getPersistentData().getInt("foes_gone") > one.getPersistentData().getInt("foes_captive") * 8) {
            one.walk(p.spot("pit.drain").at(), 0.0F, 1.7);
         }
      }
   }

   /** Her cage stands open: the bars before her are gone. */
   static void opens(Play p) {
      Spots.Spot cage = p.spot("pit.cage");
      Vec3 ahead = Vec3.directionFromRotation(0.0F, cage.yaw());
      for (int far = 1; far <= 3; far++) {
         BlockPos foot = BlockPos.containing(cage.at().add(ahead.scale(far)));
         boolean bars = false;
         for (int y = 0; y < 2; y++) {
            if (p.level().getBlockState(foot.above(y)).getBlock() instanceof IronBarsBlock) {
               p.level().destroyBlock(foot.above(y), false);
               bars = true;
            }
         }
         if (bars) {
            p.sound(SoundEvents.ANVIL_LAND, "pit.cage", 0.5F, 1.4F);
            return;
         }
      }
   }
}
