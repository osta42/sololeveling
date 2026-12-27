package com.sololeveling.partymaptrial;

import com.mojang.authlib.GameProfile;
import com.sololeveling.Floors;
import com.sololeveling.Party;
import com.sololeveling.partymap.Friends;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/** On a server without a screen: who is shown to whom, and that both of Xaero's maps have been told (or are not there). */
public final class ServerCheck {
   private static boolean ran, finished;

   @SubscribeEvent
   public static void onTick(ServerTickEvent.Post event) {
      if (ran || event.getServer().getTickCount() < 3) {
         return;
      }
      ran = true;
      try {
         run(event.getServer());
      } catch (Throwable t) {
         Trial.LOG.error("[party map trial] broke off", t);
         Trial.check(false, "the check broke off: %s", t);
      }
      Trial.result();
      finished = true;
   }

   @GameTest(templateNamespace = "solo_leveling", template = "selftest", timeoutTicks = 10000)
   @PrefixGameTestTemplate(false)
   public static void waitForCheck(GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (!finished) {
            throw new GameTestAssertException("not finished");
         }
      });
   }

   private static void run(MinecraftServer server) throws Exception {
      Map<UUID, ServerPlayer> all = new HashMap<>();
      ServerPlayer[] p = new ServerPlayer[4];
      for (int i = 0; i < 4; i++) {
         p[i] = new FakePlayer(server.overworld(), new GameProfile(UUID.randomUUID(), "Hunter" + i));
         p[i].setPos(i * 5000.0, 80, 0);
         all.put(p[i].getUUID(), p[i]);
      }
      Field lookup = Party.class.getDeclaredField("lookup"); // fake players are not on the server's list
      lookup.setAccessible(true);
      lookup.set(null, (Function<UUID, ServerPlayer>)all::get);

      Trial.check(!Friends.shown(p[0], p[1]) && !Friends.shown(p[1], p[0]), "two hunters without a party are not shown to each other");
      Party.create(p[0]);
      Trial.check(!Friends.shown(p[0], p[1]) && !Friends.shown(p[1], p[0]), "one with a party and one without are not shown to each other");
      Trial.join(p[1], p[0]);
      Trial.check(Friends.shown(p[0], p[1]) && Friends.shown(p[1], p[0]), "members are shown to each other, 5000 blocks apart");
      Trial.check(!Friends.shown(p[0], p[0]), "nobody is shown to themselves");
      Party.create(p[2]);
      Trial.join(p[3], p[2]);
      boolean apart = true;
      for (int a = 0; a < 2; a++) {
         for (int b = 2; b < 4; b++) {
            apart &= !Friends.shown(p[a], p[b]) && !Friends.shown(p[b], p[a]);
         }
      }
      Trial.check(apart && Friends.shown(p[2], p[3]), "two parties: each sees its own only, in all eight directions");
      Map<UUID, Integer> in = Trial.field(Floors.class, "IN");
      in.put(p[0].getUUID(), 3);
      Trial.check(!Friends.shown(p[0], p[1]) && !Friends.shown(p[1], p[0]), "one on a floor, the other not: not shown");
      in.put(p[1].getUUID(), 4);
      Trial.check(!Friends.shown(p[0], p[1]) && !Friends.shown(p[1], p[0]), "on different floors: not shown");
      in.put(p[1].getUUID(), 3);
      Trial.check(Friends.shown(p[0], p[1]) && Friends.shown(p[1], p[0]), "on the same floor: shown");
      in.clear();
      boolean minimap = ModList.get().isLoaded("xaerominimap"), world = ModList.get().isLoaded("xaeroworldmap");
      Trial.LOG.info("[party map trial] Xaero's Minimap here: {}, World Map here: {}", minimap, world);
      if (minimap) {
         Trial.check(XaeroServer.minimap(server, p[0], p[1]) == 2 && XaeroServer.minimap(server, p[0], p[2]) == 0, "Xaero's Minimap asks this mod: 2 for a member, 0 for an outsider");
      }
      if (world) {
         Trial.check(XaeroServer.world(server, p[0], p[1]) == 2 && XaeroServer.world(server, p[0], p[2]) == 0, "Xaero's World Map asks this mod: 2 for a member, 0 for an outsider");
      }
      Party.leave(p[1]);
      Trial.check(!Friends.shown(p[0], p[1]) && !Friends.shown(p[1], p[0]), "not shown any more after leaving");
   }
}
