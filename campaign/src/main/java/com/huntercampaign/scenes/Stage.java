package com.huntercampaign.scenes;

import com.huntercampaign.Campaign;
import com.huntercampaign.Company;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Plays the scene of the step each hunter is at, beat by beat (docs/campaign/SCENES.md). Three promises: a scene never stands
 * still because somebody cannot walk, was left behind or has gone; whoever leaves the game goes on at the last mark; and the
 * hunter can always move and look about.
 */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Stage {
   private record Leaver(Mob one, int since) {
   }

   private record Left(Entity thing, UUID hunter, double far) {
   }

   private static final Map<UUID, Play> PLAYS = new HashMap<>();
   private static final List<Leaver> LEAVERS = new ArrayList<>();
   private static final List<Left> LEFT = new ArrayList<>();
   private static final Set<String> MISSING = new HashSet<>();
   /** Hunters moved by a test for whom scenes are played; the others' test hunters are left alone. */
   public static final Set<UUID> TESTED = new HashSet<>();

   private Stage() {
   }

   /** What is playing for this hunter; null: nothing. */
   public static Play of(ServerPlayer hunter) {
      return PLAYS.get(hunter.getUUID());
   }

   static void missing(String what) {
      if (MISSING.add(what)) {
         Campaign.LOG.warn("[campaign scenes] there is no {}: the scene goes on without", what);
      }
   }

   // ---------------------------------------------------------------- each tick

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      ServerLevel level = event.getServer().overworld();
      int now = event.getServer().getTickCount();
      Sky.tick(level);
      for (var one : List.copyOf(level.players())) {
         if (one instanceof ServerPlayer hunter && hunter.isAlive() && !hunter.isSpectator() && (!(hunter instanceof FakePlayer) || TESTED.contains(hunter.getUUID()))) {
            tick(hunter);
         }
      }
      LEAVERS.removeIf(leaver -> {
         Mob one = leaver.one;
         int age = now - leaver.since;
         var near = one.level().getNearestPlayer(one, 200.0);
         if (one.isRemoved() || Cast.there(one) || age > 900 || age > 60 && (near == null || near.distanceToSqr(one) > 30.0 * 30.0)) {
            Cast.gone(one);
            return true;
         }
         return false;
      });
      LEFT.removeIf(left -> {
         var hunter = level.getPlayerByUUID(left.hunter);
         if (left.thing.isRemoved() || hunter == null || hunter.distanceToSqr(left.thing) > left.far * left.far) {
            left.thing.discard();
            return true;
         }
         return false;
      });
   }

   /** The System's own guide line points to raids and the fog: one goal at a time, so it waits until the story is over. */
   private static void guide(ServerPlayer hunter, boolean waits) {
      var data = com.sololeveling.Sys.data(hunter);
      Story story = Story.of(hunter);
      if (waits && (data.num("guide.given") != 1 || data.num("guide.step") != com.sololeveling.Guide.DONE)) {
         story.set("scene.guide", String.valueOf(data.num("guide.given") == 1 ? data.num("guide.step") : 0));
         data.num("guide.given", 1);
         data.num("guide.step", com.sololeveling.Guide.DONE);
         hunter.syncData(com.sololeveling.SoloLeveling.DATA);
      } else if (!waits && !story.get("scene.guide").isEmpty()) {
         data.num("guide.step", story.number("scene.guide"));
         story.set("scene.guide", "");
         hunter.syncData(com.sololeveling.SoloLeveling.DATA);
      }
   }

   private static void tick(ServerPlayer hunter) {
      String step = Steps.now(hunter);
      if (step.isEmpty()) {
         if (!(hunter instanceof FakePlayer) && hunter.tickCount > 5 && Spots.get(hunter.serverLevel(), "road.cart") != null) {
            Steps.begin(hunter); // a new hunter in a land where the road is built: the story begins
         }
         return;
      }
      if (hunter.tickCount % 10 == 0) {
         guide(hunter, !step.equals("end"));
      }
      Play p = PLAYS.get(hunter.getUUID());
      if (p != null && !p.scene.step.equals(step)) {
         close(p);
         p = null;
      }
      if (p == null) {
         p = begin(hunter, step);
      }
      if (p != null) {
         p.hunter = hunter;
         lastWords(p);
         advance(p);
         p.skippable(p.at < p.scene.beats.size() && !p.scene.beats.get(p.at).waits);
         if (hunter.tickCount % 4 == 0 || p.age == 1) {
            p.tell(false);
         }
      }
      Sides.tick(hunter);
   }

   /** Talks that end in a line without an answer: read, they are over; nobody has to find out how to leave them. */
   private static final Set<String> LAST_WORDS = Set.of("me", "nothing", "in", "enormous", "go", "wait");

   private static void lastWords(Play p) {
      if (!p.talking() || !LAST_WORDS.contains(Talk.node(p.hunter))) {
         p.read = 0;
      } else if (++p.read > 64) {
         p.read = 0;
         p.hush();
      }
   }

   private static Play begin(ServerPlayer hunter, String step) {
      Scene scene = Scene.ALL.get(step);
      if (scene == null || scene.needs != null && Spots.get(hunter.serverLevel(), scene.needs) == null) {
         return null;
      }
      Play p = new Play(hunter, scene);
      String[] kept = p.story().get("scene.mark").split(":", 2);
      p.at = kept.length == 2 && kept[0].equals(step) ? scene.index(kept[1]) : 0;
      PLAYS.put(hunter.getUUID(), p);
      for (int i = 0; i < p.at; i++) {
         Scene.Beat beat = scene.beats.get(i);
         if (beat.stands && scene.holds(beat, p)) {
            safely(p, beat, () -> beat.start.accept(p));
         }
      }
      p.tell(true);
      return p;
   }

   private static void advance(Play p) {
      boolean skip = p.skip;
      p.skip = false;
      for (int guard = 0; guard < 400 && p.at < p.scene.beats.size(); guard++) {
         Scene.Beat beat = p.scene.beats.get(p.at);
         if (!p.begun) {
            if (!p.scene.holds(beat, p)) {
               p.at++;
               continue;
            }
            p.begun = true;
            p.age = 0;
            p.used = "";
            if (beat.mark) {
               p.story().set("scene.mark", p.scene.step + ":" + beat.name);
            }
            safely(p, beat, () -> beat.start.accept(p));
         }
         boolean[] over = {skip && !beat.waits};
         if (!over[0]) {
            if (!safely(p, beat, () -> over[0] = beat.over.test(p))) {
               over[0] = !beat.waits || p.broken > 100; // a beat that breaks is left behind, never stood in
            }
            over[0] |= beat.longest > 0 && p.age >= beat.longest;
         }
         if (!over[0]) {
            p.age++;
            return;
         }
         safely(p, beat, () -> beat.end.accept(p));
         p.begun = false;
         p.at++;
         if (!Steps.now(p.hunter).equals(p.scene.step)) {
            return; // on to the next scene, with the next tick
         }
      }
   }

   private static boolean safely(Play p, Scene.Beat beat, Runnable what) {
      try {
         what.run();
         return true;
      } catch (RuntimeException e) {
         if (p.broken++ < 3) {
            Campaign.LOG.error("[campaign scenes] {} / {} broke", p.scene.step, beat.name, e);
         }
         return false;
      }
   }

   /** The hunter wants to go on: everything up to the next thing that only they can do is over. */
   public static void skip(ServerPlayer hunter) {
      Play p = of(hunter);
      if (p != null) {
         p.skip = true;
      }
   }

   static void close(Play p) {
      PLAYS.remove(p.hunter.getUUID(), p);
      for (String who : List.copyOf(p.cast.keySet())) {
         p.free(who);
      }
      for (Entity prop : p.props) {
         if (prop instanceof Wagon wagon) {
            wagon.locked = false;
         }
         prop.ejectPassengers();
         prop.discard();
      }
      p.closing.forEach(Runnable::run);
      p.hud = Scenes.Hud.NONE;
      p.way();
      p.tell(true);
   }

   /** They go out by that spot; once there, or out of sight, they are gone (or back at their own day). */
   static void leaves(Mob one, Spots.Spot by, double pace) {
      Cast.walk(one, by, pace);
      LEAVERS.add(new Leaver(one, one.getServer().getTickCount()));
   }

   /** A thing of a scene that stays lying there until its hunter is so far off. */
   static void stays(Play p, Entity thing, double far) {
      p.props.remove(thing);
      LEFT.add(new Left(thing, p.hunter.getUUID(), far));
   }

   // ---------------------------------------------------------------- beats that take thinking

   static boolean lead(Play p, String who, String spot, double near) {
      Mob one = p.actor(who);
      Spots.Spot to = p.spot(spot);
      boolean here = p.at(spot, near);
      double behind = p.hunter.distanceTo(one), left = flat(p.hunter.position(), to.at()), lefts = flat(one.position(), to.at());
      if (here) {
         int stood = (int)p.notes.merge("lead.stood", 1, (a, b) -> (int)a + 1);
         if (Cast.there(one) || lefts < 3.0 || stood > 60 && lefts > 14.0 || stood > 160) {
            if (lefts > 14.0 || stood > 160) {
               Cast.SET_DOWN.add(who + " led to " + spot + " from " + one.blockPosition().toShortString());
               Cast.place(one, to);
            }
            p.notes.remove("lead.stood");
            p.notes.remove("lead.waits");
            return true;
         }
      } else {
         p.notes.remove("lead.stood");
      }
      boolean waits = p.notes.containsKey("lead.waits");
      if (behind > 48.0) {
         if (left < lefts && one instanceof com.huntercampaign.Tess tess) {
            Company.fetch(p.hunter, tess); // ran ahead: she turns up behind them
            Cast.walk(one, to, 1.4);
            p.notes.remove("lead.waits");
         }
      }
      if (!waits && behind > 13.0 && left > lefts) {
         p.notes.put("lead.waits", 1);
         Cast.stay(one);
         Cast.face(one, p.hunter);
      } else if (waits && (behind < 7.0 || left < lefts)) {
         p.notes.remove("lead.waits");
         Cast.walk(one, to, 1.0);
      } else if (!waits && p.age % 20 == 19) {
         Cast.pace(one, p.hunter.isSprinting() || left < lefts || behind < 3.0 ? 1.45 : 1.05);
      }
      return false;
   }

   static double flat(Vec3 a, Vec3 b) {
      return a.subtract(b).horizontalDistance();
   }

   static boolean talk(Play p, String who, String talk, String holds) {
      if (p.talking()) {
         return false;
      }
      if (p.story().holds(holds)) {
         p.way();
         return true;
      }
      Mob one = p.actor(who);
      double far = p.hunter.distanceTo(one);
      if (!p.notes.containsKey("talk.left")) {
         p.notes.put("talk.left", far > 6.0);
         p.way("@" + who);
         p.used = "";
      }
      if (far > 6.0) {
         p.notes.put("talk.left", true);
      }
      if (p.used(who) || far < 3.5 && (boolean)p.notes.get("talk.left")) {
         p.notes.remove("talk.left");
         p.open(who, talk);
      }
      return false;
   }

   // ---------------------------------------------------------------- what the hunter does

   /** A thing or a person was used. True: that was meant for a scene, and nothing else happens. */
   static boolean used(ServerPlayer hunter, Entity what) {
      String who = Cast.who(what);
      if (who.isEmpty()) {
         return false;
      }
      Play p = of(hunter);
      if (p != null && p.at < p.scene.beats.size()) {
         String beat = p.scene.beats.get(p.at).name;
         if (what instanceof Thing thing) {
            thing.touch();
         }
         // one blow of a wide weapon can meet several at once: what the scene waits for is not forgotten for who stands beside it
         if (p.used.isEmpty() || !beat.startsWith("use " + p.used)) {
            p.used = who;
            p.notes.put("used.thing", what);
         }
         if (p.notes.containsKey("talk.left") && p.cast.get(who) == what || beat.startsWith("use " + who)) {
            return true;
         }
      }
      return Sides.used(hunter, what, who);
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onUse(PlayerInteractEvent.EntityInteract event) {
      if (event.getHand() == InteractionHand.MAIN_HAND && event.getEntity() instanceof ServerPlayer hunter && !(event.getTarget() instanceof Thing) && used(hunter, event.getTarget())) {
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.SUCCESS);
      }
   }

   /** Where a scene says so nobody dies: the hunter wakes at its place, whole, and what felled them is still there. */
   @SubscribeEvent(priority = EventPriority.HIGH)
   public static void onDeath(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer hunter) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      Play p = of(hunter);
      if (p == null || p.wake == null) {
         return;
      }
      event.setCanceled(true);
      hunter.setHealth(hunter.getMaxHealth());
      hunter.removeAllEffects();
      hunter.clearFire();
      hunter.fallDistance = 0.0F;
      hunter.setDeltaMovement(Vec3.ZERO);
      hunter.teleportTo(p.wake.at().x, p.wake.at().y, p.wake.at().z);
      p.story().set("falls", String.valueOf(p.story().number("falls") + 1));
      Steps.fell(hunter, 40);
      if (p.woken != null) {
         p.woken.accept(p);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         leftGame(hunter);
      }
   }

   static void leftGame(ServerPlayer hunter) {
      Play p = of(hunter);
      if (p != null) {
         close(p);
      }
      Sides.close(hunter);
      LEFT.removeIf(left -> {
         if (left.hunter.equals(hunter.getUUID())) {
            left.thing.discard();
            return true;
         }
         return false;
      });
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         PLAYS.remove(hunter.getUUID());
         // a scene that the game's end cut off may have left her waiting
         var tess = Company.tess(hunter);
         if (tess != null && !Story.of(hunter).get("tess.waits").equals("yes")) {
            tess.waits(false);
         }
      }
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      PLAYS.clear();
      LEAVERS.clear();
      LEFT.clear();
      MISSING.clear();
      Cast.clear();
      Sky.clear();
   }

   // ---------------------------------------------------------------- for trying things

   /** To this step (and mark, or ""), at the place where it begins. */
   public static boolean jump(ServerPlayer hunter, String step, String mark) {
      Play p = of(hunter);
      if (p != null) {
         close(p);
      }
      Talk.close(hunter);
      Story.of(hunter).set("scene.mark", mark.isEmpty() ? "" : step + ":" + mark);
      if (!Steps.jump(hunter, step)) {
         return false;
      }
      Scene scene = Scene.ALL.get(step);
      if (scene != null && scene.from != null && Spots.get(hunter.serverLevel(), scene.from) != null) {
         Vec3 at = Spots.get(hunter.serverLevel(), scene.from).at();
         hunter.teleportTo(at.x, at.y, at.z);
      }
      if (!step.equals("cart")) {
         Company.join(hunter);
      }
      return true;
   }
}
