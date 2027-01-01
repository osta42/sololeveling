package com.huntercampaign.chapters;

import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.people.People;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Scenes;
import com.huntercampaign.scenes.Sides;
import com.sololeveling.Sys;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Madder's three side stories: what red is, forty years a dyer, Corwen's chair. They are taken up by talking and never hold the
 * road up. Words: c3.side.red, c3.side.jars, c3.side.chair (open, done) and what each has so far.
 */
final class Chapter3Sides {
   static final int PAYS = 1600, WATCH = 900;
   private static final String[] SMELLS = {"hay", "privy", "earth", "wife"};
   /** The jar that is blue: the one that smells of the privy. */
   static final int BLUE = 2;
   private static final Map<UUID, Integer> SAT = new HashMap<>();
   private static final List<Chapter3Thing> JARS = new ArrayList<>();

   private Chapter3Sides() {
   }

   static void init() {
      Talk.ACTS.put("c3.", Chapter3Sides::act);
      Sides.MARKS.add(Chapter3Sides::marks);
      Sides.LINES.add(Chapter3Sides::lines);
      NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, Chapter3Sides::onUse);
      NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent event) -> {
         SAT.clear();
         JARS.clear();
         FINDS.clear();
      });
   }

   private static void pay(ServerPlayer hunter, String side) {
      Story story = Story.of(hunter);
      if (!story.get(side).equals("done")) {
         story.set(side, "done");
         Sys.addXp(hunter, PAYS, false);
         hunter.level().playSound(null, hunter.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.2F);
      }
   }

   /** A small gold mark over whoever still has something for the hunter, and over each jar that has not been smelt. */
   static List<Scenes.Mark> marks(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      Story story = Story.of(hunter);
      List<Scenes.Mark> marks = new ArrayList<>();
      if (Spots.get(level, "madder.home.3") == null) {
         return marks;
      }
      for (Chapter3Thing find : FINDS) {
         if (find.level() == level && !find.isRemoved() && find.distanceTo(hunter) < 9.0F && story.get("c3." + find.getPersistentData().getString("campaign.who")).isEmpty()) {
            marks.add(new Scenes.Mark(find.getX(), find.getY() + 1.3, find.getZ(), find.getId(), Scenes.Mark.SIDE));
         }
      }
      boolean smelt = true;
      for (int n = 1; n <= 4; n++) {
         smelt &= !story.get("c3.smelt." + n).isEmpty();
      }
      boolean jars = story.get("c3.side.jars").equals("open");
      over(marks, hunter, "pia", !story.get("c3.side.red").equals("done"));
      over(marks, hunter, "corwen", !story.get("c3.side.chair").equals("done"));
      over(marks, hunter, "bastian", !story.get("c3.side.jars").equals("done") && (!jars || smelt));
      if (jars && !smelt) {
         for (Chapter3Thing jar : JARS) {
            String who = jar.getPersistentData().getString("campaign.who");
            if (jar.level() == level && !jar.isRemoved() && jar.distanceTo(hunter) < 32.0F && who.startsWith("smell.") && story.get("c3.smelt." + who.substring(6)).isEmpty()) {
               marks.add(new Scenes.Mark(jar.getX(), jar.getY() + 1.1, jar.getZ(), jar.getId(), Scenes.Mark.SIDE));
            }
         }
      }
      return marks;
   }

   private static void over(List<Scenes.Mark> marks, ServerPlayer hunter, String who, boolean open) {
      var one = open ? People.get(hunter.serverLevel(), who) : null;
      if (one != null && one.isAlive() && one.distanceTo(hunter) < 32.0F) {
         marks.add(new Scenes.Mark(one.getX(), one.getY() + one.getBbHeight() + 0.6, one.getZ(), one.getId(), Scenes.Mark.SIDE));
      }
   }

   /** One dim line for each that is under way. */
   static List<String> lines(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      List<String> lines = new ArrayList<>();
      int reds = 0, smelt = 0;
      for (String one : List.of("hot", "sweet", "only")) {
         reds += story.get("c3.side." + one).isEmpty() ? 0 : 1;
      }
      for (int n = 1; n <= 4; n++) {
         smelt += story.get("c3.smelt." + n).isEmpty() ? 0 : 1;
      }
      if (reds > 0 && !story.get("c3.side.red").equals("done")) {
         lines.add("Red things for Pia: " + reds + " of 3");
      }
      if (story.get("c3.side.jars").equals("open")) {
         lines.add(smelt < 4 ? "Smell Bastian's jars: " + smelt + " of 4" : "Tell Bastian which jar is blue");
      }
      if (story.get("c3.side.chair").equals("open")) {
         lines.add("Sit with Corwen for a while");
      }
      return lines;
   }

   private static boolean take(ServerPlayer hunter, Item what) {
      for (ItemStack stack : hunter.getInventory().items) {
         if (stack.is(what)) {
            stack.shrink(1);
            return true;
         }
      }
      return false;
   }

   static void act(ServerPlayer hunter, String act) {
      Story story = Story.of(hunter);
      switch (act) {
         case "c3.red.show" -> {
            // hot, sour and sweet, and one that is only red
            String who = "Pia";
            boolean some = false;
            for (var one : Map.of("hot", Items.TORCH, "sweet", Items.SWEET_BERRIES, "only", Items.POPPY).entrySet()) {
               if (!some && story.get("c3.side." + one.getKey()).isEmpty() && take(hunter, one.getValue())) {
                  story.set("c3.side." + one.getKey(), "yes");
                  Ruddock.say(hunter, who, "c3_scenes", "side." + one.getKey(), 4);
                  some = true;
               }
            }
            if (!some) {
               Ruddock.say(hunter, who, "c3_scenes", "side.nothing", 4);
            } else if (story.holds("c3.side.hot=yes,c3.side.sweet=yes,c3.side.only=yes")) {
               Ruddock.say(hunter, who, "c3_scenes", "side.red.done", 90);
               ItemStack ribbon = new ItemStack(Items.WHITE_DYE);
               ribbon.set(DataComponents.ITEM_NAME, Component.literal("Pia's best ribbon"));
               hunter.getInventory().placeItemBackInInventory(ribbon);
               pay(hunter, "c3.side.red");
            }
         }
         case "c3.jars.right" -> {
            pay(hunter, "c3.side.jars");
            JARS.forEach(one -> one.discard());
            JARS.clear();
         }
         default -> com.huntercampaign.Campaign.LOG.warn("[campaign] chapter 3 knows no {}", act);
      }
   }

   private static void onUse(PlayerInteractEvent.EntityInteract event) {
      if (event.getHand() != InteractionHand.MAIN_HAND || !(event.getEntity() instanceof ServerPlayer hunter) || !(event.getTarget() instanceof Chapter3Thing jar)) {
         return;
      }
      String who = jar.getPersistentData().getString("campaign.who");
      if (who.startsWith("find.")) {
         int n = who.charAt(5) - '0';
         Talk.passing(hunter, CALLED[n - 1], "c3_scenes", who);
         if (Story.of(hunter).get("c3." + who).isEmpty()) {
            Story.of(hunter).set("c3." + who, "yes");
            Ruddock.say(hunter, "Tess", "c3_scenes", who + ".tess", 110);
         }
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.SUCCESS);
         return;
      }
      if (who.startsWith("smell.")) {
         int n = who.charAt(6) - '0';
         Talk.passing(hunter, "Jar " + n, "c3_scenes", "smell." + SMELLS[n - 1]);
         Story.of(hunter).set("c3.smelt." + n, "yes");
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.SUCCESS);
      }
   }

   /** Where the four jars stand: on the ground before Bastian's house. */
   static Vec3 jar(ServerLevel level, int n) {
      Spots.Spot door = Spots.get(level, "madder.home.3");
      Vec3 out = Vec3.directionFromRotation(0.0F, door.yaw()), side = new Vec3(-out.z, 0.0, out.x);
      return door.at().add(out.scale(1.2)).add(side.scale(n < 3 ? n - 3.6 : n - 1.4));
   }

   private static final List<Chapter3Thing> FINDS = new ArrayList<>();
   private static final int[] FOUND = {Chapter3Thing.TIN, Chapter3Thing.PEGS, Chapter3Thing.ELL};
   private static final String[] CALLED = {"A tin box", "A string of pegs", "A measuring stick"};

   /** In each loft lies something of whoever worked there. It is there for everybody, always. */
   private static void finds(ServerLevel level) {
      FINDS.removeIf(one -> one.isRemoved());
      for (int n = 1; n <= 3; n++) {
         String who = "find." + n;
         Spots.Spot at = Spots.get(level, "madder.loft." + n + ".find");
         if (at != null && FINDS.stream().noneMatch(one -> one.getPersistentData().getString("campaign.who").equals(who)) && level.players().stream().anyMatch(one -> one.distanceToSqr(at.at()) < 1600.0)) {
            FINDS.add(Chapter3Thing.make(level, FOUND[n - 1], 0, who, CALLED[n - 1], at.at(), at.yaw()));
         }
      }
   }

   static void tick(ServerLevel level) {
      if (level.getGameTime() % 10 != 0) {
         return;
      }
      finds(level);
      JARS.removeIf(one -> one.isRemoved());
      for (ServerPlayer hunter : level.players()) {
         Story story = Story.of(hunter);
         if (story.get("c3.side.jars").equals("open") && JARS.isEmpty() && Spots.get(level, "madder.home.3") != null && Spots.get(level, "madder.home.3").at().distanceTo(hunter.position()) < 40.0) {
            for (int n = 1; n <= 4; n++) {
               JARS.add(Chapter3Thing.make(level, Chapter3Thing.JAR, 0x999999, "smell." + n, "Smell jar " + n, jar(level, n), 0.0F));
            }
         }
         if (story.get("c3.side.chair").equals("open")) {
            var corwen = People.get(level, "corwen");
            boolean sits = corwen != null && corwen.distanceTo(hunter) < 4.5F;
            int sat = sits ? SAT.merge(hunter.getUUID(), 10, Integer::sum) : 0;
            if (!sits) {
               SAT.remove(hunter.getUUID());
            } else if (sat >= WATCH) {
               SAT.remove(hunter.getUUID());
               pay(hunter, "c3.side.chair");
               Ruddock.say(hunter, "Corwen", "c3_scenes", "shuttle", 0);
               Ruddock.say(hunter, "Hesper", "c3_scenes", "shuttle.hesper", 90);
            } else if (sat == WATCH / 3 || sat == WATCH * 2 / 3) {
               level.playSound(null, corwen.blockPosition(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundSource.NEUTRAL, 0.6F, 0.7F);
            }
         }
      }
   }
}
