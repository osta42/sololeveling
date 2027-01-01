package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.people.Folk;
import com.huntercampaign.people.Look;
import com.huntercampaign.people.People;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Play;
import com.huntercampaign.scenes.Scene;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The one table of people. The chapters that bring Ivo, Hesper and Wat make them at the same time as this is written: once a
 * Look of that name is there it is used, and until then somebody of Threescore stands in.
 */
final class EndingFolk {
   private static final Map<String, String> STAND_INS = Map.of("ivo", "folk3", "hesper", "folk6", "wat", "folk21", "toll_cold", "folk18");
   /** Whom our scenes have brought out into the land, and for which step. */
   private static final Map<Folk, String> OUT = new HashMap<>();
   private static final Map<Folk, Integer> LATE = new HashMap<>();

   private EndingFolk() {
   }

   static String of(String who) {
      return Look.ALL.containsKey(who) || !STAND_INS.containsKey(who) ? who : STAND_INS.get(who);
   }

   /** Who is still somebody else. */
   static List<String> missing() {
      return STAND_INS.keySet().stream().filter(who -> !Look.ALL.containsKey(who)).sorted().toList();
   }

   // ---------------------------------------------------------------- bringing

   /** They are there: so far ahead of the spot and to its right, turned to it. */
   static Mob bring(Play p, String who, String spot, double ahead, double side, Stance stance) {
      return bring(p, who, spot, ahead, side, 180.0F, stance);
   }

   static Mob bring(Play p, String who, String spot, double ahead, double side, float turn, Stance stance) {
      Spots.Spot at = EndingSpots.by(p.level(), p.spot(spot), ahead, side, turn);
      if (who.equals("ruddock")) {
         ruddock(p, at);
      }
      Mob one = p.bring(of(who), at);
      if (one instanceof Folk folk) {
         OUT.put(folk, p.scene.step);
         LATE.remove(folk);
         folk.hold(stance);
      }
      return one;
   }

   /** Ruddock, on his feet and with nobody to fight. */
   private static void ruddock(Play p, Spots.Spot at) {
      if (!p.level().getEntitiesOfClass(Ruddock.class, p.hunter.getBoundingBox().inflate(96.0)).isEmpty()) {
         return;
      }
      for (Ruddock old : p.level().getEntitiesOfClass(Ruddock.class, new AABB(at.at(), at.at()).inflate(64.0))) {
         old.discard();
      }
      Mob he = Campaign.RUDDOCK.get().create(p.level());
      CompoundTag tag = new CompoundTag();
      he.addAdditionalSaveData(tag);
      tag.putInt("Mode", -1);
      he.readAdditionalSaveData(tag);
      he.setInvulnerable(true);
      p.prop(he, at.at(), at.yaw()); // gone with the scene
   }

   static void stance(Play p, String who, Stance stance) {
      if (p.actor(of(who)) instanceof Folk folk) {
         folk.hold(stance);
      }
   }

   static void face(Play p, String who) {
      if (p.actor(of(who)) instanceof Folk folk) {
         folk.face(p.hunter);
      }
   }

   static void walk(Play p, String who, String spot, double ahead, double side, double pace, Stance then) {
      if (p.actor(of(who)) instanceof Folk folk) {
         Spots.Spot at = EndingSpots.by(p.level(), p.spot(spot), ahead, side, 180.0F);
         folk.walk(at.at(), at.yaw(), pace).hold(then);
      }
   }

   static void talk(Scene s, String who, String talk) {
      s.talk(of(who), talk);
   }

   static void talk(Scene s, String who, String talk, String holds) {
      s.talk(of(who), talk, holds);
   }

   static void say(Scene s, String who, String talk, String occasion) {
      s.say(of(who), talk, occasion);
   }

   // ---------------------------------------------------------------- and home again

   /** Nobody of Threescore is left standing in the castle: once their scene is over and no other has asked for them, they are gone from there and live at home. */
   static void tidy(ServerPlayer hunter) {
      if (!hunter.level().dimension().equals(net.minecraft.world.level.Level.OVERWORLD)) {
         return;
      }
      ServerLevel level = hunter.serverLevel();
      Spots.Spot town = Spots.get(level, "town.square");
      String step = Steps.now(hunter);
      for (Folk one : new ArrayList<>(OUT.keySet())) {
         if (one.isRemoved()) {
            OUT.remove(one);
            LATE.remove(one);
         } else if (!OUT.get(one).equals(step) && LATE.merge(one, 1, Integer::sum) > 3) {
            OUT.remove(one);
            LATE.remove(one);
            if (town == null || far(one.position(), town.at()) > 400.0) {
               one.discard();
            }
         }
      }
   }

   private static double far(Vec3 a, Vec3 b) {
      return a.subtract(b).horizontalDistance();
   }

   static void forget() {
      OUT.clear();
      LATE.clear();
   }

   /** Everybody lives at home again, the widow too. */
   static void home(Play p) {
      People.home(p.level(), "ansel");
      People.town(p.level(), true);
   }
}
