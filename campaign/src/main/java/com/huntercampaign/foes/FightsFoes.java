package com.huntercampaign.foes;

import com.huntercampaign.FightsHand;
import com.huntercampaign.FightsHand.Kind;
import com.huntercampaign.FightsHand.Sight;
import com.huntercampaign.FightsHand.Sign;
import com.huntercampaign.places.Spots;
import java.util.List;
import net.minecraft.world.phys.Vec3;

/** For the test of the fights only: sets Ruddock's people against a hunter, and says what each of them shows. */
public final class FightsFoes {
   private FightsFoes() {
   }

   /** Two guards at once, as the Pit has them, or the overseer with one. */
   public static void pair(FightsHand hunter, Vec3 mid, String... kinds) {
      for (int i = 0; i < kinds.length; i++) {
         Foe one = (Foe)Foes.make(hunter.serverLevel(), kinds[i], new Spots.Spot(mid.add(0.0, 0.0, i * 3.0 - 1.5), 90.0F));
         one.belongTo(hunter, "pair", 0);
         if (one instanceof TollMan man) {
            man.flees = false;
         }
      }
      Foes.wake(hunter, "pair", hunter.position(), "foe_pit", "again");
   }

   public static List<Foe> left(FightsHand hunter, String group) {
      return Foes.of(hunter, group).stream().filter(one -> !one.beaten()).toList();
   }

   public static void clear(FightsHand hunter) {
      for (String group : List.of("road", "cold", "weigher", "pair", "pit")) {
         Foes.clear(hunter, group);
      }
   }

   public static Sight see(FightsHand hunter, String group) {
      Sight s = new Sight();
      List<Foe> all = left(hunter, group);
      Foe foe = all.stream().filter(Foe::fights).min(java.util.Comparator.comparingDouble(one -> one.distanceTo(hunter) - (open(one) ? 4.0 : 0.0))).orElse(null);
      if (foe == null) {
         s.foe = all.stream().filter(one -> one.mode() != Foe.TURN || Foes.next(one)).findFirst().orElse(all.isEmpty() ? null : all.get(0));
         s.poke = group.equals("pair") || group.equals("cold");
         return s;
      }
      s.foe = foe;
      s.open = open(foe);
      for (Foe one : all) {
         if (one.fights()) {
            signs(one, hunter, s);
         }
      }
      if (foe instanceof TollMan man && man.kind == TollMan.WAITER && (man.act() == Foe.READY || man.act() == Foe.SLIP)) {
         s.bait = "slips";
         s.baitKey = man.getId() + "slips" + (man.tickCount - man.since());
      }
      return s;
   }

   private static boolean open(Foe one) {
      return switch (one.act()) {
         case Foe.STUCK, Foe.REEL, Foe.SNEEZE, Foe.LEAN -> true;
         default -> false;
      };
   }

   private static void signs(Foe one, FightsHand hunter, Sight s) {
      int since = one.since();
      double far = one.distanceTo(hunter);
      Object key = one.getId() + "a" + one.act() + "t" + (one.tickCount - since);
      switch (one.act()) {
         case Foe.WIND -> s.signs.add(new Sign("chop", key, Kind.LINE, TollMan.CHOP_AT - since, one.position(), 0.95, true));
         case Foe.BASH_WIND -> s.signs.add(new Sign("bash", key, Kind.BLOW, TollMan.BASH_AT - since, one.position(), 3.2, true));
         case Foe.RAISE -> s.signs.add(new Sign("hit", key, Kind.BLOW, TollMan.HIT_AT - since, one.position(), 3.0, true));
         case Foe.DRAW -> s.signs.add(new Sign("thrust", one.getId() + "th" + (one.tickCount - since), Kind.LINE, TollMan.THRUST_AT - since + (int)(Math.max(0.0, far - 1.9) / 0.85), one.position(), 0.75, true));
         case Foe.THRUST -> s.signs.add(new Sign("thrust", one.getId() + "th" + (one.tickCount - since - TollMan.THRUST_AT), Kind.LINE, (int)(Math.max(0.0, far - 1.9) / 0.85), one.position(), 0.75, true));
         case Foe.HEAVE -> {
            int at = (boolean)FightsHand.peek(one, Weigher.class, "second") ? Weigher.AGAIN_AT : Weigher.HEAVE_AT;
            s.signs.add(new Sign("slam", key, Kind.ZONE, at - since, one.position().add(Vec3.directionFromRotation(0.0F, one.getYRot()).scale(2.6)), 1.7, true));
         }
         case Foe.SWING -> s.signs.add(new Sign("sweep", key, Kind.BLOW, Weigher.SWING_AT - since, one.position(), 4.3, true));
         default -> {
         }
      }
      if (one instanceof Weigher he) {
         for (Weigher.Ring ring : he.rings) {
            double left = hunter.position().subtract(ring.at).horizontalDistance() - ring.radius();
            if (!ring.spent && left > -0.6) {
               s.signs.add(new Sign("ring", ring, Kind.RING, (int)(left / 0.42), ring.at, 0.0, false));
            }
         }
      }
   }
}
