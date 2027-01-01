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

   /** The last evening: three more houses are lived in, and the long table stands in the square. Done while the hunter is far off. */
   static void grown(ServerLevel level, boolean grown) {
      com.huntercampaign.places.Town.stage(level, grown ? 1 : 0);
   }

   // ---------------------------------------------------------------- the road

   /** The road's own cart of blocks makes room for the one that rolls; the one on its side is there from the fall until Tess has fetched it home. */
   static void road(ServerLevel level, boolean wreck) {
      com.huntercampaign.places.Road.cart(level, false);
      com.huntercampaign.places.Road.wreck(level, wreck);
   }

   private static final java.util.Set<net.minecraft.world.level.block.Block> TRODDEN = java.util.Set.of(net.minecraft.world.level.block.Blocks.DIRT_PATH, net.minecraft.world.level.block.Blocks.COARSE_DIRT, net.minecraft.world.level.block.Blocks.PACKED_MUD, net.minecraft.world.level.block.Blocks.GRAVEL, net.minecraft.world.level.block.Blocks.COBBLESTONE);

   /** The middle of the road between two places, read off the ground: every four blocks the trodden stretch nearest to where it was before. */
   static List<Vec3> trace(ServerLevel level, Vec3 from, Vec3 to) {
      List<Vec3> way = new java.util.ArrayList<>();
      Vec3 ahead = to.subtract(from).multiply(1.0, 0.0, 1.0);
      double far = ahead.length();
      ahead = ahead.normalize();
      Vec3 side = new Vec3(-ahead.z, 0.0, ahead.x);
      double off = 0.0;
      for (double on = 4.0; on < far - 6.0; on += 4.0) {
         double sum = 0.0;
         int count = 0;
         for (double by = off - 5.0; by <= off + 5.0; by += 0.5) {
            Vec3 at = from.add(ahead.scale(on)).add(side.scale(by));
            int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(at.x), (int)Math.floor(at.z));
            if (TRODDEN.contains(level.getBlockState(BlockPos.containing(at.x, y - 1, at.z)).getBlock())) {
               sum += by;
               count++;
            }
         }
         if (count > 2) {
            off += Math.clamp(sum / count - off, -2.0, 2.0);
         }
         Vec3 at = from.add(ahead.scale(on)).add(side.scale(off));
         way.add(new Vec3(at.x, level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int)Math.floor(at.x), (int)Math.floor(at.z)), at.z));
      }
      return way;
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
      road(p.level(), false);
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
      if (story.get("pit.marrit").equals("free")) {
         com.huntercampaign.places.TollPit.openCage(p.level()); // also where the Pit has been built again since
      }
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
      com.huntercampaign.places.TollPit.openCage(p.level());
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
