package com.huntercampaign.foes;

import com.huntercampaign.Campaign;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Story;
import com.huntercampaign.Talk;
import com.huntercampaign.places.Spots;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Pit's guards: pairs at the posts pit.guard.1 and on, and the overseer whose whistle makes everybody change places.
 * Every second pair of posts stands empty, and at the whistle all move on by one pair. Seen since the last whistle, three
 * men come with the next one and go where the hunter was; unseen, one comes for each whistle while somebody is missing.
 */
public final class Watch {
   /** From one whistle to the next, and how long before it a friend's warning comes. */
   public static final int EVERY = 1300, WARNING = 120;
   private static final int MOST = 8;
   private static final Map<UUID, Watch> ALL = new HashMap<>();
   private static final List<Consumer<ServerPlayer>> WHISTLED = new ArrayList<>();

   int clock, whistles;
   boolean seen;
   Vec3 last;
   private List<Spots.Spot> posts = List.of();

   private Watch() {
   }

   /** Called at every whistle, for whoever else moves in the Pit. */
   public static void onWhistle(Consumer<ServerPlayer> then) {
      WHISTLED.add(then);
   }

   private static List<Spots.Spot> posts(ServerLevel level) {
      return Spots.under(level, "pit.guard.").entrySet().stream().sorted(Comparator.comparingInt(e -> Integer.parseInt(e.getKey().substring(10)))).map(Map.Entry::getValue).toList();
   }

   /** Scene 8: sets the guards and the overseer, and lets a fallen hunter wake at pit.wake. False when the Pit has no posts. */
   public static boolean begin(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      Foes.clear(hunter, "pit");
      Watch watch = new Watch();
      watch.posts = posts(level);
      if (watch.posts.size() < 2) {
         Campaign.LOG.warn("[foes] the Pit has no posts for its guards");
         return false;
      }
      ALL.put(hunter.getUUID(), watch);
      Story story = Story.of(hunter);
      story.set("foes.watch", "on");
      story.set("foes.overseer", "");
      for (int pair = 0; pair < watch.posts.size() / 2 && pair < MOST; pair += 2) {
         for (int i = 0; i < 2; i++) {
            watch.man(hunter, pair + i, pair * 2 + i, watch.posts.get(pair * 2 + i));
         }
      }
      Spots.Spot over = Spots.get(level, "pit.overseer");
      if (over != null) {
         TollMan he = (TollMan)Foes.make(level, "toll_overseer", over);
         he.belongTo(hunter, "pit", 0);
         he.post(-1, over.at(), over.yaw());
      }
      Spots.Spot wake = Spots.get(level, "pit.wake");
      Foes.wake(hunter, "pit", wake != null ? wake.at() : hunter.position(), "foe_pit", "again");
      return true;
   }

   private TollMan man(ServerPlayer hunter, int n, int post, Spots.Spot from) {
      String[] kinds = {"toll_sword", "toll_shield", "toll_waiter", "toll_sword"};
      TollMan man = (TollMan)Foes.make(hunter.serverLevel(), kinds[n % kinds.length], from, 6);
      man.belongTo(hunter, "pit", 0);
      Spots.Spot to = this.posts.get(post % this.posts.size());
      man.post(post % this.posts.size(), to.at(), to.yaw());
      return man;
   }

   /** Everybody left takes to his heels, and there is no more whistle. */
   public static void end(ServerPlayer hunter) {
      Story.of(hunter).set("foes.watch", "");
      Foes.noWake(hunter, "pit");
      ALL.remove(hunter.getUUID());
      for (Foe one : Foes.of(hunter, "pit")) {
         if (!one.beaten() && one instanceof TollMan man) {
            man.run();
         }
      }
   }

   static void forget(UUID hunter) {
      ALL.remove(hunter);
   }

   /** Null when nobody is on watch against this hunter. */
   static Watch of(ServerPlayer hunter) {
      Watch watch = ALL.get(hunter.getUUID());
      if (watch == null && Story.of(hunter).get("foes.watch").equals("on")) {
         watch = new Watch(); // the game was loaded in the middle of it
         watch.posts = posts(hunter.serverLevel());
         ALL.put(hunter.getUUID(), watch);
      }
      return watch;
   }

   static void tick(ServerPlayer hunter) {
      Watch watch = of(hunter);
      if (watch == null || watch.posts.isEmpty()) {
         return;
      }
      watch.clock++;
      if (watch.clock == EVERY - WARNING && Story.of(hunter).get("foes.cold").equals("friend") && watch.whistler(hunter)) {
         Talk.passing(hunter, "You", "foe_pit", "soon");
      }
      if (watch.clock >= EVERY) {
         watch.clock = 0;
         if (watch.whistler(hunter)) {
            watch.whistle(hunter);
         }
      }
   }

   private TollMan overseer(ServerPlayer hunter) {
      return (TollMan)Foes.of(hunter, "pit").stream().filter(one -> one instanceof TollMan man && man.kind == TollMan.OVERSEER).findFirst().orElse(null);
   }

   /** With the overseer down nobody whistles any more. */
   private boolean whistler(ServerPlayer hunter) {
      return !Story.of(hunter).get("foes.overseer").equals("beaten");
   }

   void whistle(ServerPlayer hunter) {
      this.whistles++;
      TollMan over = this.overseer(hunter);
      Vec3 from = over == null ? hunter.position() : over.position();
      // loud enough for the whole quarry
      for (int i = 0; i < 3; i++) {
         hunter.serverLevel().playSound(null, from.x, from.y + 1.6, from.z, SoundEvents.NOTE_BLOCK_FLUTE.value(), SoundSource.HOSTILE, 7.0F, 1.78F + i * 0.1F);
      }
      if (over != null && over.mode() == Foe.DUTY) {
         over.act(Foe.WHISTLE);
      }
      int pairs = this.posts.size() / 2, on = 0;
      for (Foe one : Foes.of(hunter, "pit")) {
         if (one instanceof TollMan man && man.post >= 0 && !man.beaten()) {
            on++;
            int next = (man.post / 2 + 1) % pairs * 2 + man.post % 2;
            if (man.mode() == Foe.DUTY) {
               Spots.Spot to = this.posts.get(next);
               man.post(next, to.at(), to.yaw());
            }
         }
      }
      int should = 0;
      for (int pair = 0; pair < pairs && pair < MOST; pair += 2) {
         should += 2;
      }
      int come = this.seen ? 3 : on < should ? 1 : 0;
      Spots.Spot gate = Spots.get(hunter.serverLevel(), "pit.gate");
      for (int i = 0; i < come && on < should + 3; i++, on++) {
         int post = (this.whistles * 2 + i) % this.posts.size();
         TollMan man = this.man(hunter, this.whistles + i, post, gate != null ? gate : this.posts.get(post));
         if (this.seen && this.last != null) {
            man.sent = this.last.add(i - 1.0, 0.0, 0.0);
         }
      }
      if (this.seen) {
         Ruddock.say(hunter, "Tess", "foe_pit", "three", 20);
      }
      this.seen = false;
      Shed.whistled(hunter);
      WHISTLED.forEach(then -> then.accept(hunter));
   }

   /** One of them is sure: he shouts, and whoever is near him comes too. */
   void seen(ServerPlayer hunter, TollMan by) {
      if (!this.seen) {
         by.says(hunter, "foe_pit", by.kind == TollMan.OVERSEER ? "overseer" : "seen");
      }
      this.seen = true;
      this.last = hunter.position();
      for (Foe one : Foes.of(hunter, "pit")) {
         if (one.mode() == Foe.DUTY && one instanceof TollMan man && (one == by || one.distanceToSqr(by) < 12.0 * 12.0 && man.kind != TollMan.OVERSEER)) {
            man.sent = null;
            one.notice(100);
            one.begin(hunter);
         }
      }
      if (by.kind == TollMan.OVERSEER) {
         by.act(Foe.WHISTLE);
         this.clock = Math.max(this.clock, EVERY - 30); // he does not wait for the hour
      }
   }

   /** A chain breaks, a stone falls: whoever heard it goes to look, and at the next whistle three come. */
   public static void noise(ServerPlayer hunter) {
      Watch watch = of(hunter);
      if (watch != null) {
         watch.seen = true;
         watch.last = hunter.position();
      }
   }

   /** Ticks until the next whistle, for anything that wants to show it. -1 without a watch. */
   public static int until(ServerPlayer hunter) {
      Watch watch = of(hunter);
      return watch == null || !watch.whistler(hunter) ? -1 : EVERY - watch.clock;
   }

   /**
    * How fast this guard grows sure of the hunter, in points of a hundred a tick; 0 unseen. He looks ahead, not through
    * walls; crouching halves how far, so does the dark nearly, and a toll man's coat makes him look twice.
    */
   static float sight(TollMan man, ServerPlayer hunter) {
      if (man.act() == Foe.WHISTLE || man.blind()) {
         return 0.0F;
      }
      double far = man.distanceTo(hunter), reach = man.kind == TollMan.OVERSEER ? 24.0 : 18.0;
      if (far < 2.2 && !hunter.isCrouching()) {
         return 8.0F; // he hears that
      }
      if (hunter.isCrouching()) {
         reach *= 0.5;
      }
      if (hunter.level().getMaxLocalRawBrightness(hunter.blockPosition()) < 5) {
         reach *= 0.6;
      }
      if (Foes.inCoat(hunter)) {
         reach *= 0.6;
      }
      if (far > reach || !man.before(hunter.position(), 0.42)) {
         return 0.0F;
      }
      boolean clear = clear(man, hunter, hunter.getEyePosition()) || !hunter.isCrouching() && clear(man, hunter, hunter.position().add(0.0, 0.9, 0.0));
      return clear ? (float)(100.0 / (6.0 + far * 2.2)) : 0.0F;
   }

   private static boolean clear(TollMan man, ServerPlayer hunter, Vec3 to) {
      return man.level().clip(new ClipContext(man.getEyePosition(), to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, man)).getType() == HitResult.Type.MISS;
   }
}
