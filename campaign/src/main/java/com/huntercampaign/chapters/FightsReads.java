package com.huntercampaign.chapters;

import com.huntercampaign.FightsHand;
import com.huntercampaign.FightsHand.Kind;
import com.huntercampaign.FightsHand.Sight;
import com.huntercampaign.FightsHand.Sign;
import com.huntercampaign.client.Chapter3Parts;
import com.huntercampaign.places.Spots;
import com.sololeveling.Combat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

/** For the test of the fights only: what the foes of chapters 2 to 5 show whoever fights them. */
final class FightsReads {
   private static final Map<UUID, Map<String, Integer>> MEMORY = new HashMap<>();

   private FightsReads() {
   }

   private static int mind(FightsHand one, String what) {
      return MEMORY.computeIfAbsent(one.getUUID(), k -> new HashMap<>()).getOrDefault(what, 0);
   }

   private static void mind(FightsHand one, String what, int much) {
      MEMORY.computeIfAbsent(one.getUUID(), k -> new HashMap<>()).put(what, much);
   }

   private static Vec3 spot(ServerLevel level, String name) {
      return Spots.get(level, name).at();
   }

   // ---------------------------------------------------------------- the Lodger

   static Sight lodger(Chapter2Lodger it, FightsHand one, Random chance) {
      Sight s = new Sight();
      s.middle = spot(one.serverLevel(), "c2.green");
      s.within = 24.0;
      if (it.mode() != Chapter2Lodger.FIGHT) {
         s.go = s.middle;
         return s;
      }
      int since = (int)it.since(0.0F), act = it.act(), start = it.tickCount - since;
      double far = it.distanceTo(one);
      boolean seen = Chapter2Lodger.seen(one, it);
      if (act == Chapter2Lodger.OPEN) {
         s.foe = it;
         s.open = true;
         mind(one, "opened", mind(one, "opened") + (since == 1 ? 1 : 0));
         return s;
      }
      if (act == Chapter2Lodger.THROW) {
         s.signs.add(new Sign("plate", "plate" + start, Kind.LINE, 16 - since + (int)(far / 0.78), it.position(), 0.8, true));
      }
      if (act == Chapter2Lodger.BOW) {
         s.foe = it;
         s.poke = false;
         return s;
      }
      if (it.part() == 3) {
         s.foe = it;
         s.keep = 4.0;
         if (act == Chapter2Lodger.RAISE) {
            s.signs.add(new Sign("dark", "dark" + start, Kind.BLOW, Chapter2Lodger.DARK_SIGN - since, it.position(), 3.3, true));
         }
         return s;
      }
      if (act == Chapter2Lodger.HIDE) {
         guests(it, one, s, chance);
         return s;
      }
      // the good host: it comes while nobody looks
      if (act == Chapter2Lodger.RAISE) {
         s.signs.add(new Sign("back", "back" + start, Kind.LOOK, Chapter2Lodger.SIGN - since, it.position().add(0.0, 1.5, 0.0), 0.0, true));
      }
      int wise = one.skill.name().equals("clumsy") ? 3 : one.skill.name().equals("ordinary") ? 2 : 1;
      if (mind(one, "opened") >= wise && act != Chapter2Lodger.THROW) {
         // has understood it: turns their back, and waits for the spoons
         Vec3 off = one.position().subtract(it.position()).multiply(1.0, 0.0, 1.0);
         s.look = act == Chapter2Lodger.RAISE && since > 4 && one.answers.containsKey("back") ? null : one.getEyePosition().add(off.normalize().scale(4.0));
         if (act == Chapter2Lodger.RAISE) {
            s.look = one.getEyePosition().add(off.normalize().scale(4.0)); // the sign turns them, or nothing does
         }
         return s;
      }
      if (!seen) {
         // looks about, now this way and now that
         int until = mind(one, "until"), now = one.tickCount;
         if (now >= until) {
            mind(one, "until", now + 14 + chance.nextInt(26));
            mind(one, "yaw", chance.nextInt(3) == 0 && far < 9.0 ? 999 : chance.nextInt(360));
         }
         int yaw = mind(one, "yaw");
         s.look = yaw == 999 ? it.position().add(0.0, 1.5, 0.0) : one.getEyePosition().add(Vec3.directionFromRotation(0.0F, yaw).scale(5.0));
         return s;
      }
      s.foe = it;
      return s;
   }

   private static void guests(Chapter2Lodger it, FightsHand one, Sight s, Random chance) {
      int now = one.tickCount;
      Chapter2Straw at = null;
      int chosen = mind(one, "guest");
      for (Chapter2Straw guest : it.guests()) {
         if (guest.getId() == chosen && !guest.isRemoved()) {
            at = guest;
         }
         if (!Chapter2Lodger.seen(one, guest) && guest.distanceTo(one) < 4.5F) {
            s.signs.add(new Sign(guest.scarf() ? "guest" : "pinch", "g" + guest.getId() + "w" + guest.wait / 46, Kind.LOOK, (int)((guest.distanceTo(one) - 1.7) / 0.2), guest.position().add(0.0, 1.2, 0.0), 0.0, true));
         }
      }
      if (at == null && now >= mind(one, "until")) {
         // one after the other: is that a scarf?
         mind(one, "until", now + (int)(8 + one.skill.react() * 0.8) + chance.nextInt(10));
         List<Chapter2Straw> all = it.guests().stream().filter(g -> !g.isRemoved()).toList();
         if (!all.isEmpty()) {
            Chapter2Straw next = all.get(Math.floorMod(mind(one, "turn"), all.size()));
            mind(one, "turn", mind(one, "turn") + 1);
            mind(one, "eye", next.getId());
            boolean takes = next.scarf() ? chance.nextDouble() < one.skill.sees() : chance.nextDouble() < one.skill.rash() * 0.12;
            mind(one, "guest", takes ? next.getId() : 0);
         }
      }
      if (at != null) {
         s.foe = at;
         s.poke = true;
         return;
      }
      int eye = mind(one, "eye");
      it.guests().stream().filter(g -> g.getId() == eye).findFirst().ifPresent(g -> s.look = g.position().add(0.0, 1.2, 0.0));
   }

   // ---------------------------------------------------------------- moths

   static Sight moths(List<Chapter3Moth> all, FightsHand one, double reach) {
      Sight s = new Sight();
      s.foe = all.stream().filter(m -> m.distanceTo(one) < reach).min(java.util.Comparator.comparingDouble(m -> m.distanceTo(one) + Math.abs(m.getY() - one.getY()) - (m.act() == Chapter3Parts.FALLEN ? 3.0 : 0.0))).orElse(null);
      s.open = s.foe instanceof Chapter3Moth moth && moth.act() == Chapter3Parts.FALLEN;
      for (Chapter3Moth moth : all) {
         int since = (int)moth.since(0.0F), wind = moth.big() ? 18 : 13;
         double far = moth.distanceTo(one);
         if (moth.act() == Chapter3Parts.SWOOP && far < 12.0 && !(since > wind + 2 && far > 4.0)) {
            s.signs.add(new Sign(moth.big() ? "big swoop" : "swoop", "m" + moth.getId() + "t" + (moth.tickCount - since), Kind.LINE, Math.max(0, wind - since) + (int)(Math.max(0.0, far - 0.9) / (moth.big() ? 0.95 : 0.8)), moth.position(), 0.8, true));
         }
         Vec3 ring = (Vec3)FightsHand.peek(moth, Chapter3Moth.class, "ring");
         if (ring != null) {
            s.signs.add(new Sign("moth ring", "r" + moth.getId() + ring, Kind.ZONE, (int)FightsHand.peek(moth, Chapter3Moth.class, "bursts") - moth.tickCount, ring, 2.4, false));
         }
         for (Object ripple : (List<?>)FightsHand.peek(moth, Chapter3Moth.class, "ripples")) {
            wave(one, s, "ripple", (Vec3)FightsHand.peek(ripple, ripple.getClass(), "from"), (moth.tickCount - (int)FightsHand.peek(ripple, ripple.getClass(), "began")) * 0.34, 0.34);
         }
      }
      return s;
   }

   private static void wave(FightsHand one, Sight s, String name, Vec3 from, double wide, double pace) {
      double left = one.position().subtract(from).horizontalDistance() - wide;
      if (left > -0.6) {
         s.signs.add(new Sign(name, name + from, Kind.RING, (int)(left / pace), from, 0.0, false));
      }
   }

   // ---------------------------------------------------------------- Motley

   static Sight motley(Chapter3Motley it, FightsHand one, Random chance) {
      Sight s = new Sight();
      s.middle = spot(one.serverLevel(), "madder.cellar.middle");
      s.within = 11.0;
      if (!it.fights()) {
         s.go = spot(one.serverLevel(), "madder.cellar.look");
         return s;
      }
      int since = (int)it.since(0.0F), act = it.act(), start = it.tickCount - since;
      double far = it.position().subtract(one.position()).horizontalDistance();
      boolean clear = it.stage() == 3 && it.hue() == Chapter3Motley.CLEAR;
      s.foe = it;
      s.open = act == Chapter3Parts.FALLEN || act == Chapter3Parts.DRINK;
      switch (act) {
         case Chapter3Parts.SWOOP -> {
            int wind = clear ? 22 : 15;
            if (since < wind + 3 || far < 3.0) {
               s.signs.add(new Sign("swoop", "sw" + start, Kind.LINE, Math.max(0, wind - since) + (int)(Math.max(0.0, far - 1.2) / 0.95), it.position(), 1.2, true));
            }
         }
         case Chapter3Parts.BEAT -> {
            if (since < 28) {
               s.signs.add(new Sign("beat", "be" + start, Kind.LINE, Math.max(0, 18 - since) + (int)(Math.max(0.0, far - 1.5) / 0.95), it.position(), 3.0, true));
            }
         }
         case Chapter3Parts.DROP -> {
            if (since < 19) {
               s.signs.add(new Sign("drop", "dr" + start, Kind.ZONE, 19 - since, (Vec3)FightsHand.peek(it, Chapter3Motley.class, "spot"), 2.0, true));
            }
         }
         default -> {
         }
      }
      for (Object cloud : (List<?>)FightsHand.peek(it, Chapter3Motley.class, "clouds")) {
         s.signs.add(new Sign("cloud", cloud, Kind.ZONE, (int)FightsHand.peek(cloud, cloud.getClass(), "bursts") - it.tickCount, (Vec3)FightsHand.peek(cloud, cloud.getClass(), "at"), 3.6, false));
      }
      for (Object wave : (List<?>)FightsHand.peek(it, Chapter3Motley.class, "waves")) {
         int began = (int)FightsHand.peek(wave, wave.getClass(), "began");
         double left = one.position().subtract((Vec3)FightsHand.peek(wave, wave.getClass(), "from")).horizontalDistance() - (it.tickCount - began) * 0.42;
         if (left > -0.6) {
            s.signs.add(new Sign("wave", "wave" + began, Kind.RING, (int)(left / 0.42), (Vec3)FightsHand.peek(wave, wave.getClass(), "from"), 0.0, false));
         }
      }
      Map<?, ?> flames = (Map<?, ?>)FightsHand.peek(it, Chapter3Motley.class, "flames");
      if (!flames.isEmpty()) {
         s.badKey = "flames" + it.stage();
         s.bad = at -> flames.keySet().stream().anyMatch(f -> ((Vec3)f).subtract(at).horizontalDistance() < 0.9);
      }
      if (clear) {
         // the jars that stand about: to the nearest one, and throw it at the dust
         s.poke = false;
         Chapter3Thing jar = one.level().getEntitiesOfClass(Chapter3Thing.class, one.getBoundingBox().inflate(40.0, 6.0, 40.0), t -> t.kind() == Chapter3Thing.JAR && !t.spent()).stream().min(java.util.Comparator.comparingDouble(t -> t.distanceTo(one))).orElse(null);
         if (jar != null && jar.distanceTo(one) > 2.6F) {
            s.go = jar.position();
         } else if (jar != null && one.tickCount >= mind(one, "throw")) {
            mind(one, "throw", one.tickCount + 20 + (int)(one.skill.react() * 3.0) + chance.nextInt(20));
            double off = (1.0 - one.skill.hits()) * 9.0;
            Vec3 by = it.position().add(chance.nextGaussian() * off, 0.5, chance.nextGaussian() * off).subtract(one.getEyePosition());
            one.setYRot((float)Math.toDegrees(Math.atan2(-by.x, by.z)));
            one.setXRot((float)-Math.toDegrees(Math.atan2(by.y, by.horizontalDistance())));
            one.interactOn(jar, InteractionHand.MAIN_HAND);
         }
      }
      return s;
   }

   // ---------------------------------------------------------------- slag

   static Sight slag(FightsHand one, String floor) {
      Sight s = new Sight();
      List<Chapter4Slag> all = Chapter4Slag.of(one, "").stream().filter(x -> !x.asleep()).toList();
      Chapter4Greer she = Chapter4Greer.of(one);
      Chapter4Slag foe = all.stream().min(java.util.Comparator.comparingDouble(x -> x.distanceTo(one) - (x instanceof Chapter4Clinker c && c.soft() && c.act() != Chapter4Slag.LEAP ? 4.0 : 0.0))).orElse(null);
      if (foe == null) {
         return s;
      }
      s.foe = foe;
      for (Chapter4Slag x : all) {
         int since = (int)x.since(0.0F), start = x.tickCount - since;
         double far = x.distanceTo(one);
         if (x instanceof Chapter4Clinker && far < 9.0) {
            if (x.act() == Chapter4Slag.GLOW) {
               s.signs.add(new Sign("leap", "l" + x.getId() + "t" + start, Kind.LINE, Chapter4Clinker.SIGN - since + 8, x.position(), 0.8, true));
            } else if (x.act() == Chapter4Slag.LEAP) {
               s.signs.add(new Sign("leap", "l" + x.getId() + "t" + (start - Chapter4Clinker.SIGN), Kind.LINE, Math.max(0, 8 - since), x.position(), 0.8, true));
            }
         } else if (x instanceof Chapter4Slagback beast) {
            beast(beast, one, she, s, since, start, far);
         }
      }
      if (foe instanceof Chapter4Clinker c) {
         s.open = c.act() == Chapter4Slag.SOFT || c.act() == Chapter4Slag.CRACKED;
         if (!s.open) {
            s.bait = "cold"; // it is hard: no use
            s.baitKey = "c" + c.getId() + "t" + (c.tickCount - (int)c.since(0.0F));
            s.keep = 4.6;
         }
      }
      return s;
   }

   private static void beast(Chapter4Slagback beast, FightsHand one, Chapter4Greer she, Sight s, int since, int start, double far) {
      if (beast.act() == Chapter4Slag.STAMP && since <= Chapter4Slagback.STAMP_AT) {
         s.signs.add(new Sign("stamp", "st" + start, Kind.RING, Chapter4Slagback.STAMP_AT - since + (int)(Math.max(0.0, far - 2.0) / 0.42), beast.position(), 0.0, false));
      }
      double wave = (double)FightsHand.peek(beast, Chapter4Slagback.class, "wave");
      if (wave >= 0.0 && !(boolean)FightsHand.peek(beast, Chapter4Slagback.class, "waved") && beast.act() == Chapter4Slag.STAMP && since > Chapter4Slagback.STAMP_AT) {
         s.signs.add(new Sign("stamp", "st" + start, Kind.RING, (int)((one.position().subtract((Vec3)FightsHand.peek(beast, Chapter4Slagback.class, "waveAt")).horizontalDistance() - wave) / 0.42), beast.position(), 0.0, false));
      }
      if (beast.act() == Chapter4Slag.GLOW && beast.mindsHunter()) {
         s.signs.add(new Sign("charge", "ch" + start, Kind.LINE, Chapter4Slagback.CHARGE_AT - since + (int)(Math.max(0.0, far - 2.0) / 0.75), beast.position(), 2.0, true));
      } else if (beast.act() == Chapter4Slag.CHARGE && since < 12 && beast.mindsHunter()) {
         s.signs.add(new Sign("charge", "ch" + (start - Chapter4Slagback.CHARGE_AT), Kind.LINE, (int)(Math.max(0.0, far - 2.0) / 0.75), beast.position(), 2.0, true));
      }
      s.foe = beast;
      s.open = beast.act() == Chapter4Slag.CHARGE && since > 12;
      Vec3 ahead = Vec3.directionFromRotation(0.0F, beast.getYRot());
      if (she != null && she.pinned()) {
         if (one.distanceTo(she) > 2.6F) {
            s.go = she.position();
         } else {
            Chapter4Use.used(one, "greer");
            s.poke = false;
            s.keep = 50.0;
            s.go = one.position();
         }
      } else if (!beast.mindsHunter()) {
         Vec3 back = beast.position().subtract(ahead.scale(2.6));
         if (one.position().subtract(beast.position()).horizontalDistance() > 0.1 && one.position().subtract(beast.position()).multiply(1.0, 0.0, 1.0).normalize().dot(ahead) < -0.2) {
            s.open = true;
         } else { // round it, not through it
            Vec3 side = one.position().subtract(beast.position()).multiply(1.0, 0.0, 1.0);
            double turn = Math.signum(ahead.x * side.z - ahead.z * side.x);
            s.go = beast.position().add(new Vec3(-ahead.z, 0.0, ahead.x).scale((turn == 0.0 ? 1.0 : turn) * 3.6)).subtract(ahead.scale(1.5));
            if (one.position().distanceTo(s.go) < 1.2) {
               s.go = back;
            }
            s.poke = false;
         }
      } else if (!s.open) {
         s.bait = "stone";
         s.baitKey = "b" + start;
         s.keep = 6.0;
      }
   }

   // ---------------------------------------------------------------- Greer

   static Sight greer(Chapter4Greer she, FightsHand one) {
      Sight s = new Sight();
      s.middle = spot(one.serverLevel(), "yard.floor");
      s.within = 11.5;
      if (she.mode() != Chapter4Greer.DUEL) {
         s.go = s.middle;
         return s;
      }
      s.foe = she;
      int began = (int)FightsHand.peek(she, Chapter4Greer.class, "moveAt"), since = she.tickCount - began;
      int sign = she.part() == 3 ? Chapter4Greer.FAST_SIGN : Chapter4Greer.SIGN;
      double far = she.distanceTo(one);
      switch (she.doing()) {
         case "WIND" -> s.signs.add(new Sign("lunge", "lu" + began, Kind.LINE, sign - since + (int)(Math.max(0.0, far - 1.2) / 1.25), she.position(), 1.0, true));
         case "LUNGE" -> {
            if (since <= 6) {
               s.signs.add(new Sign("lunge", "lu" + (began - sign), Kind.LINE, (int)(Math.max(0.0, far - 1.2) / 1.25), she.position(), 1.0, true));
            }
         }
         case "CUT", "BACKCUT" -> {
            if (since <= Chapter4Greer.CUT_AT) {
               s.signs.add(new Sign("cut", "cu" + began, Kind.BLOW, Chapter4Greer.CUT_AT - since, she.position(), 3.1, true));
            }
         }
         // the wait is part of the sign: whoever knows it does not count to two
         case "LATE" -> {
            if (one.answers.containsKey("late one")) {
               s.signs.add(new Sign("late one", "th" + (began + (she.part() == 3 ? 12 : 16)), Kind.BLOW, (she.part() == 3 ? 11 : 15) - since + Chapter4Greer.CUT_AT, she.position(), 3.1, true));
            }
         }
         case "THIRD" -> {
            if (since <= Chapter4Greer.CUT_AT) {
               s.signs.add(new Sign("late one", "th" + began, Kind.BLOW, Chapter4Greer.CUT_AT - since, she.position(), 3.1, true));
            }
         }
         case "ANSWER" -> {
            if (since < 6) {
               s.signs.add(new Sign("answer", "an" + began, Kind.LINE, 3 - since, she.position(), 1.2, true));
            }
         }
         case "DOOR" -> {
            s.bait = "door";
            s.baitKey = "door" + began;
            s.keep = 2.9;
         }
         case "OPEN", "REEL", "TIRED" -> s.open = true;
         default -> {
         }
      }
      if (Combat.staggered(she)) {
         s.open = true;
      }
      @SuppressWarnings("unchecked")
      Map<BlockPos, ?> lit = (Map<BlockPos, ?>)FightsHand.peek(she, Chapter4Greer.class, "lit");
      if (!lit.isEmpty()) {
         s.badKey = "floor" + FightsHand.peek(she, Chapter4Greer.class, "floorAt");
         s.bad = at -> {
            BlockPos p = BlockPos.containing(at.x, at.y - 0.5, at.z);
            for (int x = -1; x <= 1; x++) {
               for (int z = -1; z <= 1; z++) {
                  BlockPos q = p.offset(x, 0, z);
                  if (lit.containsKey(q) && Math.abs(at.x - q.getX() - 0.5) < 0.7 && Math.abs(at.z - q.getZ() - 0.5) < 0.7) {
                     return true;
                  }
               }
            }
            return false;
         };
      }
      return s;
   }

   // ---------------------------------------------------------------- what answers

   static Sight bird(Chapter5Bird he, FightsHand one) {
      Sight s = new Sight();
      Vec3 in = spot(one.serverLevel(), "c5.cause.in"), mid = new Vec3(Math.clamp(one.getX(), in.x + 18.0, in.x + 52.0), in.y, in.z);
      if (he == null || he.mode() == Chapter5Bird.WAITING) {
         s.go = in.add(28.0, 0.0, 0.0);
         return s;
      }
      if (he.mode() != Chapter5Bird.FIGHT) {
         return s;
      }
      int t = (int)he.since(0.0F), start = he.tickCount - t;
      double far = he.position().subtract(one.position()).horizontalDistance();
      Vec3 aim = (Vec3)FightsHand.peek(he, Chapter5Bird.class, "aim");
      s.look = he.getBoundingBox().getCenter();
      if (he.open()) {
         s.look = null;
         s.foe = he;
         s.open = true;
         return s;
      }
      // who has met a blow a few times hears it coming: the bells stop, the voice ends
      int walks = 56 + ((int)FightsHand.peek(he, Chapter5Bird.class, "turn") * 13) % 27, kicks = one.met("kick"), beaks = one.met("beak");
      switch (he.act()) {
         case Chapter5Acts.CIRCLE -> {
            if (kicks >= 2 && t >= walks) {
               s.signs.add(new Sign("kick", "ki" + (start + walks + 15), Kind.ZONE, walks + 15 - t + Chapter5Bird.KICK_AT, one.position().add(he.position().subtract(one.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.2)), 2.1, true));
            }
         }
         case Chapter5Acts.SPEAK -> {
            if (beaks >= 2 && t >= 14) {
               s.signs.add(new Sign("beak", "bk" + (start + 14 + Chapter5Bird.SPEAKS), Kind.LINE, 14 + Chapter5Bird.SPEAKS - t + Chapter5Bird.DRAWS + 4, he.position(), 1.6, true));
            }
         }
         case Chapter5Acts.KICK -> {
            if (t <= Chapter5Bird.KICK_AT) {
               s.signs.add(new Sign("kick", "ki" + start, Kind.ZONE, Chapter5Bird.KICK_AT - t, t <= 7 ? one.position().add(he.position().subtract(one.position()).multiply(1.0, 0.0, 1.0).normalize().scale(0.2)) : aim, 2.1, true));
            }
         }
         case Chapter5Acts.DRAW -> s.signs.add(new Sign("beak", "bk" + start, Kind.LINE, Chapter5Bird.DRAWS + 4 - t, he.position(), 1.6, true));
         case Chapter5Acts.STAB -> {
            if (t <= 4) {
               s.signs.add(new Sign("beak", "bk" + (start - Chapter5Bird.DRAWS), Kind.LINE, 4 - t, he.position(), 1.6, true));
            }
         }
         case Chapter5Acts.CALL, Chapter5Acts.RUN -> {
            boolean runs = he.act() == Chapter5Acts.RUN;
            if (runs || t >= 8) {
               // it comes along the causeway: off its middle, into the water if need be
               Vec3 at = new Vec3(one.getX(), in.y, in.z + (one.getZ() >= in.z ? -0.2 : 0.2));
               s.signs.add(new Sign("run", "ru" + (runs ? start - 8 - Chapter5Bird.CALLS : start), Kind.ZONE, (runs ? 0 : 8 + Chapter5Bird.CALLS - t) + (int)(far / 1.45), at, 3.0, false));
            }
         }
         case Chapter5Acts.ABOVE -> {
            if (t >= Chapter5Bird.FOLLOWS) {
               s.signs.add(new Sign("stamp", "sm" + start, Kind.ZONE, Chapter5Bird.FOLLOWS + 16 - t, he.position(), 2.4, true));
            }
         }
         case Chapter5Acts.STAMP -> {
            if (t <= 3) {
               s.signs.add(new Sign("stamp", "sm" + (start - Chapter5Bird.FOLLOWS - 13), Kind.ZONE, 3 - t, he.position(), 2.4, true));
            }
         }
         default -> {
            if (one.position().subtract(mid).horizontalDistance() > 2.0) {
               s.go = mid;
            }
         }
      }
      if (he.act() == Chapter5Acts.ABOVE && t < Chapter5Bird.FOLLOWS && far < 4.0) { // one does not stand still under a shadow
         s.go = one.position().add(one.position().subtract(he.position()).multiply(1.0, 0.0, 1.0).normalize().scale(3.0));
         s.go = new Vec3(Math.clamp(s.go.x, in.x + 14.0, in.x + 60.0), s.go.y, Math.clamp(s.go.z, in.z - 2.0, in.z + 2.0));
      }
      return s;
   }

   static void forget() {
      MEMORY.clear();
   }
}
