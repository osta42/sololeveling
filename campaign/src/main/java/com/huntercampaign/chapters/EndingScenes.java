package com.huntercampaign.chapters;

import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import com.sololeveling.Explored;
import com.sololeveling.Sys;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** What runs beside the scenes of chapters 6 to 8: spots made exact, floors opened, people sent home, and the side stories one finds by walking. */
final class EndingScenes {
   /** Who fell, and where the road stood. */
   private static final Map<UUID, String> FELL = new HashMap<>();

   private EndingScenes() {
   }

   /** Near Threescore: whoever went home by themselves needs no cart. */
   static boolean home(ServerPlayer hunter) {
      Spots.Spot hill = Spots.get(hunter.serverLevel(), "road.hill"), square = Spots.get(hunter.serverLevel(), "town.square");
      return hill != null && hunter.position().subtract(hill.at()).horizontalDistance() < 160.0 || square != null && hunter.position().subtract(square.at()).horizontalDistance() < 260.0;
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         camps(hunter);
      }
      if (event.getEntity() instanceof ServerPlayer hunter && hunter.tickCount % 20 == 9) {
         tick(hunter);
      }
   }

   /** Scenes that play in a camp of the road: the System's question whether to clear it waits until they are over. */
   private static final java.util.Set<String> IN_CAMP = java.util.Set.of("c6_inn", "c6_night", "c6_foot", "c7_pass");
   private static final java.util.Set<UUID> HELD_BACK = new java.util.HashSet<>();

   @SuppressWarnings("unchecked")
   private static void camps(ServerPlayer hunter) {
      boolean scene = IN_CAMP.contains(Steps.now(hunter)) && hunter.level().dimension().equals(Level.OVERWORLD);
      if (!scene && !HELD_BACK.contains(hunter.getUUID())) {
         return;
      }
      if (!(EndingBridge.field(com.sololeveling.Camps.class.getName(), "INSIDE", null) instanceof Map<?, ?> inside)) {
         return;
      }
      if (!scene) { // now it may ask
         HELD_BACK.remove(hunter.getUUID());
         inside.remove(hunter.getUUID());
         return;
      }
      var site = com.sololeveling.Camps.near(hunter.getX(), hunter.getZ(), com.sololeveling.Camps.RADIUS);
      if (site != null && !inside.containsKey(hunter.getUUID())) {
         HELD_BACK.add(hunter.getUUID());
         ((Map<UUID, Integer>)inside).put(hunter.getUUID(), site.index());
      }
   }

   static void tick(ServerPlayer hunter) {
      EndingFolk.tidy(hunter);
      boolean ours = EndingWatch.ours(hunter);
      if (!ours && !Steps.now(hunter).equals("end")) {
         return;
      }
      if (Steps.now(hunter).startsWith("c8_")) {
         for (int floor : EndingWatch.ROAD) { // also while they rest on a floor: the next one is open when it is asked for
            if (!EndingWatch.won(hunter, "floor." + floor)) {
               EndingWatch.open(hunter, floor);
               break;
            }
         }
      }
      if (!hunter.level().dimension().equals(Level.OVERWORLD)) {
         return;
      }
      EndingSpots.ready(hunter.serverLevel());
      EndingSpots.near(hunter);
      wakes(hunter);
      sides(hunter);
      EndingTents.tick(hunter);
      EndingTents.court(hunter);
      EndingCamps.tick(hunter);
      EndingShoal.tick(hunter);
      if (!ours) {
         Ending8.late(hunter);
      }
      if (Steps.now(hunter).startsWith("c7_") || Steps.now(hunter).startsWith("c8_")) {
         EndingTents.smithy(hunter);
      }
      EndingSides.tick(hunter);
      if (hunter.isAlive() && FELL.containsKey(hunter.getUUID()) && hunter.tickCount > 40) {
         String step = FELL.remove(hunter.getUUID());
         if (step.equals(Steps.now(hunter))) {
            Talk.passing(hunter, "Tess", "c6_ray", step.equals("c6_ray") ? "fell" : "fell.castle");
         }
      }
   }

   /** Where the road goes past a fire one wakes there after a fall, and not in a bed thirty thousand blocks away. */
   private static final Map<String, String> FIRES = Map.of("c6_night", "ash.inn", "c6_ray", "ash.shoal", "c6_foot", "ash.foot", "c7_pass", "vale.mouth", "c7_bridge", "keep.front", "c7_doors", "keep.door", "c7_up", "keep.door", "c8_home", "town.posthouse.bed", "c8_ring", "town.posthouse.bed");

   private static void wakes(ServerPlayer hunter) {
      String fire = FIRES.get(Steps.now(hunter));
      Spots.Spot at = fire == null || fire.equals(Story.of(hunter).get("c6.wake")) ? null : Spots.get(hunter.serverLevel(), fire);
      if (at != null && hunter.position().subtract(at.at()).horizontalDistance() < (fire.startsWith("town") ? 260.0 : 40.0)) {
         Story.of(hunter).set("c6.wake", fire);
         hunter.setRespawnPosition(Level.OVERWORLD, net.minecraft.core.BlockPos.containing(at.at()), at.yaw(), true, false);
      }
   }

   // ---------------------------------------------------------------- side stories

   /** Each is found once: a word of its own, a line from Tess, and XP. */
   private static void sides(ServerPlayer hunter) {
      side(hunter, "bath", Explored.bathes(hunter));
      side(hunter, "grave", Explored.beaten(hunter, "crake"));
      side(hunter, "field", Explored.at(hunter, "open-graves"));
      side(hunter, "cistern", Explored.seen(hunter, "cistern-deep") && !Explored.at(hunter, "cistern-deep"));
      side(hunter, "mill", Explored.at(hunter, "windmill-row"));
      side(hunter, "quarry", Explored.at(hunter, "headstone-quarry"));
      side(hunter, "statue", Explored.at(hunter, "unfinished-king"));
      side(hunter, "flats", Explored.at(hunter, "pale-kneel"));
      side(hunter, "choir", Explored.beaten(hunter, "choirmaster"));
      side(hunter, "barrow", Explored.reached(hunter, "kings-barrow"));
   }

   static void side(ServerPlayer hunter, String name, boolean found) {
      Story story = Story.of(hunter);
      if (!found || !story.get("c6.side." + name).isEmpty()) {
         return;
      }
      story.set("c6.side." + name, "found");
      if (name.equals("cistern")) {
         story.set("e.cistern", "yes");
      }
      Talk.passing(hunter, "Tess", "c6_side", name);
      Sys.addXp(hunter, name.equals("bath") || name.equals("grave") || name.equals("cistern") || name.equals("choir") ? 1500 : 500, false);
   }

   // ---------------------------------------------------------------- what the hunter does

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDeath(LivingDeathEvent event) {
      if (event.getEntity() instanceof ServerPlayer hunter && EndingWatch.ours(hunter) && hunter.level().dimension().equals(Level.OVERWORLD)) {
         FELL.put(hunter.getUUID(), Steps.now(hunter));
      }
   }

   @SubscribeEvent
   public static void onUse(PlayerInteractEvent.RightClickBlock event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         Ending8.rings(hunter, event.getPos());
      }
   }

   @SubscribeEvent
   public static void onStrike(PlayerInteractEvent.LeftClickBlock event) {
      if (event.getEntity() instanceof ServerPlayer hunter && event.getAction() == PlayerInteractEvent.LeftClickBlock.Action.START && Ending8.rings(hunter, event.getPos())) {
         event.setCanceled(true); // it stays where Osbert has hung it
      }
   }

   /** People and the numbers in the walls. A blow at a number is as good as a hand, see Thing. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onHand(PlayerInteractEvent.EntityInteract event) {
      if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND && event.getEntity() instanceof ServerPlayer hunter && EndingSides.used(hunter, event.getTarget())) {
         event.setCanceled(true);
         event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
      }
   }

   @SubscribeEvent(priority = EventPriority.HIGHEST)
   public static void onBlow(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
      if (event.getEntity() instanceof ServerPlayer hunter && event.getTarget() instanceof com.huntercampaign.scenes.Thing && EndingSides.used(hunter, event.getTarget())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      FELL.remove(event.getEntity().getUUID());
      EndingSides.forget(event.getEntity().getUUID());
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      FELL.clear();
      HELD_BACK.clear();
      EndingSides.forget();
      EndingFolk.forget();
      EndingSpots.forget();
   }
}
