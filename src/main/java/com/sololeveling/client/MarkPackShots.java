package com.sololeveling.client;

import com.mojang.authlib.GameProfile;
import com.sololeveling.GateTrial;
import com.sololeveling.Jobs;
import com.sololeveling.Net;
import com.sololeveling.PartyMarks;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/**
 * The party's marks in the whole pack, in a saved world (tools/gate-pack.sh with ONLY=marks): the ping key is pressed as a
 * hunter would, on the ground ahead, and Xaero's minimap has to draw it; then a made-up friend close by and one far off.
 */
final class MarkPackShots {
   private static final Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final UUID RHEA = UUID.fromString("0b6a3f0e-0000-4000-8000-000000000002"), TAMSIN = UUID.fromString("0b6a3f0e-0000-4000-8000-000000000003");
   private static RemotePlayer near;
   private static float yaw;
   private static long pressed;

   private MarkPackShots() {
   }

   private static void check(String what, boolean ok) {
      if (ok) {
         LOG.info(GateTrial.P + "MARKS ok: {}", what);
      } else {
         LOG.error(GateTrial.P + "FAULT marks: {}", what);
      }
   }

   private static boolean drawn(String what, String name) {
      return MarkHud.last.stream().anyMatch(d -> d.what().equals(what) && (name == null || d.name().equals(name)));
   }

   /** The way with the most open air ahead, at eye height. */
   private static float open(Minecraft mc) {
      Vec3 eye = mc.player.getEyePosition();
      double best = -1.0;
      float way = 0.0F;
      for (int i = 0; i < 16; i++) {
         Vec3 end = eye.add(Vec3.directionFromRotation(0.0F, i * 22.5F).scale(24.0));
         HitResult hit = mc.level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player));
         double far = hit.getLocation().distanceTo(eye);
         if (far > best) {
            best = far;
            way = i * 22.5F;
         }
      }
      return way;
   }

   /** One tick of the look, counted from its start. True when it is over. */
   static boolean step(Minecraft mc, int t, Consumer<String> shoot) {
      mc.options.hideGui = false;
      if (t >= 20 && mc.player != null) {
         mc.player.setYRot(yaw);
         mc.player.setXRot(t < 200 ? 40.0F : 0.0F);
      }
      switch (t) {
         case 10 -> yaw = open(mc);
         case 40 -> {
            LOG.info(GateTrial.P + "marks: the ping key is {}, minimap {}", SoloLevelingClient.PING.getTranslatedKeyMessage().getString(), MinimapPing.state());
            pressed = System.currentTimeMillis();
            KeyMapping.click(SoloLevelingClient.PING.getKey());
         }
         case 80 -> {
            check("a press of the key marks the ground, seen by the one who pressed it", drawn("ping", null));
            check("Xaero's minimap is told about pings: " + MinimapPing.state(), MinimapPing.state().equals("on"));
            check("Xaero's minimap has drawn it", MinimapPing.drawnAt > pressed);
            shoot.accept("marks-ping");
         }
         case 240 -> check("after its time the mark is gone", !drawn("ping", null));
         case 245 -> {
            Vec3 at = mc.player.position(), ahead = Vec3.directionFromRotation(0.0F, yaw), side = Vec3.directionFromRotation(0.0F, yaw + 90.0F);
            Vec3 a = at.add(ahead.scale(4.0)), b = at.add(ahead.scale(70.0)).add(side.scale(18.0)), c = at.subtract(ahead.scale(30.0));
            int here = Net.PartyState.ONLINE | Net.PartyState.SAME_WORLD;
            PartyClient.hold = MarkHud.hold = true;
            PartyClient.state = new Net.PartyState(7, List.of(
               new Net.PartyState.Member(mc.player.getUUID(), mc.player.getGameProfile().getName(), 120, 3, 1.0F, here, 0, 0),
               new Net.PartyState.Member(RHEA, "Rhea", 118, 4, 0.7F, here | Net.PartyState.LEADER, 0, 0),
               new Net.PartyState.Member(TAMSIN, "Tamsin_Vale", 121, 5, 0.4F, here, 0, 0)), List.of(), 0);
            near = new RemotePlayer(mc.level, new GameProfile(RHEA, "Rhea"));
            near.setId(-77001);
            near.moveTo(a.x, a.y, a.z, yaw + 180.0F, 0.0F);
            mc.level.addEntity(near);
            MarkHud.show(new Net.Marks(List.of(new Net.Marks.Friend(RHEA, a.x, a.y, a.z, 36.4F, 52.0F, 310.0F, 480.0F, Jobs.Job.MAGE.ordinal(), false),
               new Net.Marks.Friend(TAMSIN, b.x, b.y, b.z, 21.0F, 52.0F, 310.0F, 480.0F, Jobs.Job.MAGE.ordinal(), false)),
               List.of(new Net.Marks.Ping(9001, new UUID(9L, 1L), "Tamsin_Vale", PartyMarks.DANGER, -1, b.x, b.y, b.z, 160),
                  new Net.Marks.Ping(9002, new UUID(9L, 2L), "Rhea", PartyMarks.HERE, -1, c.x, c.y, c.z, 160))));
         }
         case 285 -> {
            check("a friend close by has the head bar", drawn("bar", "Rhea"));
            check("a friend far off has the marker", drawn("friend", "Tamsin_Vale"));
            check("their pings are drawn", drawn("ping", "Tamsin_Vale") && drawn("ping", "Rhea"));
            shoot.accept("marks-friends");
         }
         case 300 -> {
            mc.level.removeEntity(near.getId(), Entity.RemovalReason.DISCARDED);
            MarkHud.hold = PartyClient.hold = false;
            MarkHud.clear();
            PartyClient.clear();
            return true;
         }
         default -> {
         }
      }
      return false;
   }
}
