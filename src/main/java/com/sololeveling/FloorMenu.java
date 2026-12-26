package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.Predicate;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The floor menu of a party (owner, 2026-12-26: "the menus need to show up to all party members"). Whoever opens it at
 * the dais or the car's dial opens it for every member in the game. The leader goes there and chooses; the others
 * watch the leader's choice move. Only the server knows who may choose, and only while they really stand at the dais.
 */
@EventBusSubscriber(modid = SoloLeveling.MODID)
public final class FloorMenu {
   /** One party's open menu. */
   static final class Session {
      final Party.Group group;
      /** Who opened it. */
      UUID opener;
      UUID chooser;
      /** The floor the chooser has picked out. */
      int look;
      /** While the ready check runs. */
      boolean asking;
      /** Who has it on screen. */
      final Set<UUID> shown = new LinkedHashSet<>();
      /** Who was told in chat instead. */
      final Set<UUID> told = new HashSet<>();

      Session(Party.Group group) {
         this.group = group;
      }
   }

   private static final Map<Integer, Session> OPEN = new HashMap<>();
   /** When each party's leader was last told that a member waits at the lift. */
   private static final Map<Integer, Long> WANTED = new HashMap<>();
   /** Whether a hunter stands where the menu is opened. The self-test, which has no hall, sets its own. */
   static Predicate<ServerPlayer> near = Floors::atDais;
   private static int ticks;

   private FloorMenu() {
   }

   static void reset() {
      OPEN.clear();
      WANTED.clear();
   }

   static Session of(Party.Group group) {
      return group == null ? null : OPEN.get(group.id);
   }

   /** Not in a fight, dead, watching, on a floor, in a raid or in a sealed gate: a menu may take this hunter's screen. */
   static boolean free(ServerPlayer player) {
      boolean hit = player.getLastHurtByMob() != null && player.tickCount - player.getLastHurtByMobTimestamp() < 200
         || player.getLastHurtMob() != null && player.tickCount - player.getLastHurtMobTimestamp() < 200;
      return !hit && loose(player);
   }

   /** Not dead, watching, on a floor, in a raid or in a sealed gate: this hunter can be taken along. */
   private static boolean loose(ServerPlayer player) {
      return player.isAlive() && !player.isSpectator() && !Party.spectating(player) && Floors.floor(player) == 0
         && Raids.state(Sys.data(player)) != Raids.INSIDE && !SealedGates.inside(player);
   }

   /** The hunter at the dais opens the menu: alone for themselves, in a party for everyone. */
   static void open(ServerPlayer player) {
      Party.Group group = Party.of(player);
      if (group == null || Party.online(group).size() <= 1) {
         Floors.sendMenu(player, "", false, 0);
         return;
      }
      Session session = OPEN.get(group.id);
      if (session != null) {
         // it is open already: whoever steps up sees it too
         give(session, player, false);
         return;
      }
      ServerPlayer head = Party.head(group);
      if (head != player && !near.test(head)) {
         // the leader goes to the lift and picks (owner, 2026-12-26): here they are told that they are wanted
         player.sendSystemMessage(Component.translatable("spire.solo_leveling.menu.leader", head.getDisplayName()).withColor(0x9FD8FF));
         long now = player.getServer().getTickCount();
         if (now - WANTED.getOrDefault(group.id, -1000L) >= 200L) {
            WANTED.put(group.id, now);
            head.sendSystemMessage(Component.translatable("spire.solo_leveling.menu.wanted", player.getDisplayName()).withColor(0xFFD866));
         }
         return;
      }
      session = new Session(group);
      session.opener = player.getUUID();
      session.chooser = head.getUUID();
      session.look = Math.min(Floors.cleared(player) + 1, Floors.FLOORS);
      OPEN.put(group.id, session);
      for (ServerPlayer member : Party.online(group)) {
         give(session, member, member != player);
      }
   }

   private static void give(Session session, ServerPlayer member, boolean called) {
      if (called && !free(member)) {
         tell(session, member);
         return;
      }
      session.shown.add(member.getUUID());
      boolean chooses = member.getUUID().equals(session.chooser);
      Floors.sendMenu(member, chooses ? "" : session.group.names.getOrDefault(session.chooser, "?"), called, session.look);
   }

   /** The line in chat for a hunter whose screen is left alone. Once for each menu. */
   private static void tell(Session session, ServerPlayer member) {
      if (session.told.add(member.getUUID())) {
         boolean chooses = member.getUUID().equals(session.chooser);
         member.sendSystemMessage(Component.translatable(chooses ? "spire.solo_leveling.menu.choose" : "spire.solo_leveling.menu.open",
            session.group.names.getOrDefault(session.opener, "?")).withColor(0x9FD8FF));
      }
   }

   private static void look(ServerPlayer player, int floor) {
      PacketDistributor.sendToPlayer(player, new Net.SpireLook(floor));
   }

   /** The party's menu, when this hunter is the one who may answer it. */
   static Session answering(ServerPlayer player) {
      Session session = of(Party.of(player));
      return session != null && !session.asking && session.chooser.equals(player.getUUID()) && session.shown.contains(player.getUUID()) && loose(player) && attended(session) ? session : null;
   }

   /** The one who chooses is still at the dais. */
   private static boolean attended(Session session) {
      ServerPlayer chooser = member(session, session.chooser);
      return chooser != null && near.test(chooser);
   }

   private static ServerPlayer member(Session session, UUID id) {
      ServerPlayer player = session.group.members.contains(id) ? Party.lookup.apply(id) : null;
      return player == null || player.hasDisconnected() ? null : player;
   }

   /** The chooser has picked out another floor: the others see it. */
   static void looking(ServerPlayer player, int floor) {
      Session session = answering(player);
      if (session == null || floor < 1 || floor > Floors.FLOORS || floor == session.look) {
         return;
      }
      session.look = floor;
      for (UUID id : session.shown) {
         ServerPlayer other = member(session, id);
         if (other != null && other != player) {
            look(other, floor);
         }
      }
   }

   /** A hunter closed the menu: the chooser closes it for all, anyone else only for themselves. */
   static void closed(ServerPlayer player) {
      Session session = of(Party.of(player));
      if (session != null && session.shown.remove(player.getUUID()) && player.getUUID().equals(session.chooser) && !session.asking) {
         end(session);
      }
   }

   /** The hunter had another screen open and kept it. */
   static void busy(ServerPlayer player) {
      Session session = of(Party.of(player));
      if (session != null && session.shown.remove(player.getUUID())) {
         tell(session, player);
      }
   }

   /** The choice is made: the others' menus close, and the ready check has their attention. The chooser sees the answers come in. */
   static void asked(Session session) {
      if (session == null || OPEN.get(session.group.id) != session) {
         return;
      }
      session.asking = true;
      for (UUID id : List.copyOf(session.shown)) {
         if (!id.equals(session.chooser)) {
            session.shown.remove(id);
            ServerPlayer other = member(session, id);
            if (other != null) {
               look(other, 0);
            }
         }
      }
   }

   /** Somebody was not ready: the chooser may choose again, if they still have the menu. */
   static void refused(Session session) {
      if (session != null) {
         session.asking = false;
         if (!session.shown.contains(session.chooser)) {
            end(session);
         }
      }
   }

   /** Closes it for everyone who has it on screen. */
   static void end(Session session) {
      if (session == null || !OPEN.remove(session.group.id, session)) {
         return;
      }
      for (UUID id : session.shown) {
         ServerPlayer other = Party.lookup.apply(id);
         if (other != null && !other.hasDisconnected()) {
            look(other, 0);
         }
      }
      session.shown.clear();
   }

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (!OPEN.isEmpty() && ++ticks % 20 == 0) {
         upkeep();
      }
   }

   /** Once a second: who has left, who chooses now, and whether they are still at the dais. */
   static void upkeep() {
      for (Session session : new ArrayList<>(OPEN.values())) {
         for (UUID id : List.copyOf(session.shown)) {
            if (member(session, id) == null) {
               session.shown.remove(id);
               ServerPlayer gone = Party.lookup.apply(id);
               if (gone != null && !gone.hasDisconnected()) {
                  look(gone, 0); // out of the party, not out of the game
               }
            }
         }
         if (session.asking) {
            if (session.group.check == null) {
               refused(session); // the check ended without an answer (the party broke up)
            }
            continue;
         }
         ServerPlayer head = Party.head(session.group);
         UUID now = head == null ? session.chooser : head.getUUID();
         if (Party.online(session.group).size() <= 1 || head == null || !near.test(head)) {
            end(session);
            continue;
         }
         if (!now.equals(session.chooser)) {
            session.chooser = now;
            session.told.remove(now);
            for (UUID id : List.copyOf(session.shown)) {
               give(session, member(session, id), false);
            }
         }
         ServerPlayer chooser = member(session, now);
         if (chooser != null && !session.shown.contains(now) && free(chooser)) {
            // it waits for them until their fight, floor or other screen is over
            give(session, chooser, true);
         }
      }
   }
}
