package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.people.Stance;
import com.huntercampaign.places.Spots;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** The four hundred, thirty of whom one sees: there while a hunter of this chapter is near, at work, at table, or standing round the floor. And what they say when they are spoken to. */
@EventBusSubscriber(modid = Campaign.MODID)
final class Chapter4Crew {
   enum Do { WORK, TABLE, ROUND, HUSHED }

   private static final List<Chapter4Hand> ALL = new ArrayList<>();
   private static Do now = Do.WORK;
   private static final Set<String> STEPS = Set.of("c4_clinkers", "c4_yard", "c4_work", "c4_supper", "c4_spar", "c4_tips", "c4_cold", "c4_pour", "c4_truth", "c4_greer", "c4_choice", "c4_home");
   private static final Stance[] WORK = {Stance.STAND, Stance.GARDEN, Stance.CHAT, Stance.HAMMER, Stance.CARRY, Stance.HAMMER, Stance.STIR, Stance.CHAT, Stance.GROUND, Stance.LOOK_UP};
   static final List<String> NAMED = List.of("sorter", "bellows", "rigger", "yardcook", "spoonman", "carter");
   private static final String[] NAMED_AT = {"yard.sorter", "yard.boy.2", "yard.rigger", "yard.pot", "yard.sorting", "yard.book"};

   private Chapter4Crew() {
   }

   static List<Chapter4Hand> all() {
      ALL.removeIf(one -> one.isRemoved());
      return ALL;
   }

   static Chapter4Hand of(String who) {
      return all().stream().filter(one -> one.who().equals(who)).findFirst().orElse(null);
   }

   static void clear() {
      all().forEach(one -> one.discard());
      ALL.clear();
   }

   /** What they all do from now on. */
   static void go(ServerPlayer hunter, Do what) {
      boolean other = now != what;
      now = what;
      if (other) {
         int i = 0;
         for (Chapter4Hand one : all()) {
            put(hunter.serverLevel(), one, i++, false);
         }
      }
   }

   private static Spots.Spot spot(ServerLevel level, String name) {
      return Spots.get(level, name);
   }

   /** Where number i is now and what they do there. */
   private static void put(ServerLevel level, Chapter4Hand one, int i, boolean atOnce) {
      int named = NAMED.size(), hands = Chapter4Yard.HANDS.length;
      Spots.Spot to = null;
      Stance then = Stance.STAND;
      one.haul = null;
      switch (now) {
         case TABLE -> {
            if (i < 12 && !one.who().equals("yardcook")) {
               to = spot(level, "yard.table." + (i + 1));
               then = Stance.EAT;
            }
         }
         case ROUND, HUSHED -> {
            to = i < 24 ? spot(level, "yard.round." + (i + 1)) : null;
            then = now == Do.HUSHED ? Stance.HEAD_DOWN : i % 5 == 0 ? Stance.ARMS_FOLDED : i % 5 == 2 ? Stance.HANDS_BACK : Stance.STAND;
         }
         default -> {
         }
      }
      if (to == null) {
         if (i < named) {
            to = spot(level, NAMED_AT[i]);
            then = new Stance[] {Stance.HAMMER, Stance.STAND, Stance.LOOK_UP, Stance.STIR, Stance.HAT, Stance.STAND}[i];
         } else if (i < named + hands) {
            to = spot(level, "yard.hand." + (i - named + 1));
            then = WORK[Chapter4Yard.HANDS[i - named][3]];
         } else {
            int n = i - named - hands + 1;
            to = spot(level, "yard.haul." + n + ".a");
            Spots.Spot end = spot(level, "yard.haul." + n + ".b");
            if (to != null && end != null && now == Do.WORK) {
               one.haul = new Spots.Spot[] {to, end};
            }
         }
      }
      if (to == null) {
         return;
      }
      if (atOnce) {
         one.place(to, then);
      } else {
         one.walk(to.at(), to.yaw(), 1.3 + i % 4 * 0.1, then);
      }
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         tick(hunter);
      }
   }

   private static String waiting = "";
   private static int waited;

   static void tick(ServerPlayer hunter) {
      if (!(hunter.level() instanceof ServerLevel level) || level.dimension() != net.minecraft.world.level.Level.OVERWORLD) {
         return;
      }
      if (hunter.tickCount % 20 == 0) {
         Spots.Spot floor = Spots.get(level, "yard.floor");
         boolean mine = Steps.now(hunter).startsWith("c4_"), near = floor != null && mine && STEPS.contains(Steps.now(hunter)) && hunter.position().subtract(floor.at()).horizontalDistance() < 112.0;
         if (near && all().isEmpty() && level.isLoaded(net.minecraft.core.BlockPos.containing(floor.at()))) {
            fill(level);
         } else if (!near && !all().isEmpty() && (floor == null || level.getNearestPlayer(floor.at().x, floor.at().y, floor.at().z, 130.0, false) == null)) {
            clear();
         }
      }
      // spoken to, and no scene has asked for it: they have a word of their own
      String used = Chapter4Use.peek(hunter);
      if (used.isEmpty() || !Chapter4Hand.NAMES.containsKey(used) && !used.startsWith("hand")) {
         waiting = "";
      } else if (!used.equals(waiting)) {
         waiting = used;
         waited = 0;
      } else if (++waited > 3) {
         waiting = "";
         Chapter4Use.take(hunter, used);
         if (!Talk.talking(hunter)) {
            word(hunter, used);
         }
      }
   }

   static void fill(ServerLevel level) {
      clear();
      int i = 0;
      for (String who : NAMED) {
         ALL.add(Chapter4Hand.make(level, who, new Spots.Spot(spot(level, NAMED_AT[i]).at(), 0.0F), Stance.STAND));
         put(level, ALL.getLast(), i++, true);
      }
      for (int n = 0; n < Chapter4Yard.HANDS.length + Chapter4Yard.HAULS.length; n++) {
         ALL.add(Chapter4Hand.make(level, "hand" + (n % 14 + 1), spot(level, "yard.foot"), Stance.STAND));
         put(level, ALL.getLast(), i++, true);
      }
   }

   // ---------------------------------------------------------------- what they say, and the three side stories

   private static void word(ServerPlayer hunter, String who) {
      Chapter4Hand one = of(who);
      if (who.equals("greer")) {
         Chapter4Greer greer = Chapter4Greer.of(hunter);
         if (greer != null && greer.mode() != Chapter4Greer.DUEL && greer.mode() != Chapter4Greer.SPAR) {
            if (Story.of(hunter).holds("c4.supperdoor=on") || Story.of(hunter).holds("c4.supperdoor=heard")) {
               Talk.open(hunter, greer, "c4_bowl");
            } else {
               Talk.passing(hunter, "Greer", "c4_hands", greer.beaten() ? "greer.beaten" : "greer");
            }
         }
         return;
      }
      if (one != null && one.there() && !one.stance().seated()) {
         one.look(hunter);
      }
      if (NAMED.contains(who) && !Steps.now(hunter).equals("c4_greer")) {
         Talk.open(hunter, one, "c4_" + who);
      } else {
         Talk.passing(hunter, "One of the yard", "c4_hands", now == Do.HUSHED ? "hushed" : now == Do.TABLE ? "table" : "work");
      }
   }

   /** "c4.pay.wager": a side story is over, once. */
   static void act(ServerPlayer hunter, String act) {
      Story story = Story.of(hunter);
      if (act.startsWith("c4.pay.")) {
         String what = "c4.paid." + act.substring(7);
         if (story.get(what).isEmpty()) {
            story.set(what, "yes");
            Sys.addXp(hunter, 5000, false);
         }
      } else if (act.equals("c4.travel")) {
         story.set("c4.left", "yes");
      } else {
         Campaign.LOG.warn("[chapter4] a talk wants {}", act);
      }
   }

   /** The runs are full of metal for one night: who steps in gets a burn and a push, not a death. */
   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onBurn(LivingIncomingDamageEvent event) {
      if (event.getEntity() instanceof ServerPlayer one && Steps.now(one).startsWith("c4_") && Chapter4Slag.share == 0.0F && event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FIRE) && event.getSource().getEntity() == null) {
         Spots.Spot floor = Spots.get(one.serverLevel(), "yard.floor");
         if (floor != null && floor.at().distanceTo(one.position()) < 90.0) {
            event.setAmount(0.0F);
            event.setCanceled(true);
            one.clearFire();
            if (one.isInLava()) {
               one.setDeltaMovement(one.getDeltaMovement().x * 1.5, 0.55, one.getDeltaMovement().z * 1.5);
               one.hurtMarked = true;
               one.setHealth(Math.max(one.getHealth() * 0.9F, 1.0F));
            }
         }
      }
   }

   /** The metal in the runs sets nothing on fire: the cradle stands on wood. */
   @SubscribeEvent
   public static void onFire(net.neoforged.neoforge.event.level.BlockEvent.FluidPlaceBlockEvent event) {
      if (event.getLevel() instanceof ServerLevel level && event.getNewState().is(net.minecraft.world.level.block.Blocks.FIRE)) {
         Spots.Spot floor = Spots.get(level, "yard.floor");
         if (floor != null && floor.at().distanceTo(event.getPos().getCenter()) < 100.0) {
            event.setNewState(event.getOriginalState());
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         Chapter4Greer.away(hunter);
         Chapter4Slag.clear(hunter, "");
         clear();
      }
   }

   @SubscribeEvent
   public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre event) {
      Chapter4Slagback.clean();
   }
}
