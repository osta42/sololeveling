package com.sololeveling.client;

import com.mojang.authlib.GameProfile;
import com.sololeveling.Net;
import com.sololeveling.PartyMarks;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * The client test's look at the party's marks, on a made-up party in open land: where a mark goes that is in view, beside
 * the hunter or behind them, ten at once, the head bar, and the three switches. Saved as run/client/screenshots/sl-marks-*.png.
 */
final class MarkShots {
   private static final UUID RHEA = UUID.fromString("0b6a3f0e-0000-4000-8000-000000000002");
   private static final UUID TAMSIN = UUID.fromString("0b6a3f0e-0000-4000-8000-000000000003");
   private static final UUID ODO = UUID.fromString("0b6a3f0e-0000-4000-8000-000000000004");
   private static final double X = 300.5, Y = -60.0, Z = 300.5;
   private static RemotePlayer near;

   private MarkShots() {
   }

   private static void math(BiConsumer<String, Boolean> check) {
      Matrix4f lens = new Matrix4f().perspective((float)Math.toRadians(70.0), 800.0F / 450.0F, 0.05F, 1000.0F), still = new Matrix4f();
      MarkLayout.Spot ahead = spot(lens, still, 0, 0, -10), right = spot(lens, still, 50, 0, -1), left = spot(lens, still, -50, 0, 5), behind = spot(lens, still, 0, 0, 20),
         above = spot(lens, still, 0, 60, -1);
      check.accept("a mark straight ahead is in the middle of the screen", !ahead.edge() && Math.abs(ahead.x() - 400) < 0.5F && Math.abs(ahead.y() - 225) < 0.5F);
      check.accept("one to the right waits at the right edge and points there", right.edge() && right.x() > 780 && Math.abs(right.angle()) < 20.0F);
      check.accept("one behind to the left waits at the left edge", left.edge() && left.x() < 20 && Math.abs(left.angle()) > 160.0F);
      check.accept("one right behind is at the bottom edge over the health bar, not mirrored to the front", behind.edge() && Math.abs(behind.y() - (450 - MarkLayout.LIFT)) < 0.5F);
      check.accept("one overhead is at the top", above.edge() && above.y() <= MarkLayout.TOP + 0.5F && Math.abs(above.angle() + 90.0F) < 1.0F);
      check.accept("a mark on the crosshair is faint, one away from it is whole", MarkLayout.fade(390, 215, 20, 20, 800, 450) < 0.25F && MarkLayout.fade(500, 215, 60, 20, 800, 450) == 1.0F);
      List<MarkLayout.Box> ten = new ArrayList<>();
      for (int i = 0; i < 10; i++) {
         ten.add(new MarkLayout.Box(380 + i * 3, 200 + i % 3, 60, 28));
      }
      MarkLayout.separate(ten, 450);
      check.accept("ten marks on one spot do not lie on each other", apart(ten, 450));
      for (double gui : new double[] {1, 2, 3, 4}) {
         for (int size = 0; size < 3; size++) {
            double pixel = MarkLayout.scale(gui, size) * gui;
            check.accept("letters are whole pixels at GUI scale " + gui + ", size " + size, Math.abs(pixel - Math.rint(pixel)) < 1.0E-4 && pixel >= 0.99);
         }
      }
      String command = RaidMarks.xaeroCommand("Odo: x", "!", 12, "minecraft:overworld", 1, 2, 3);
      check.accept("a ping's map click is Xaero's own waypoint text", command.equals("/xaero_waypoint_add:Odo^col^ x:!:1:2:3:12:false:0:Internal-overworld-waypoints"));
   }

   private static MarkLayout.Spot spot(Matrix4f lens, Matrix4f view, double x, double y, double z) {
      return MarkLayout.project(lens, view, Vec3.ZERO, new Vec3(x, y, z), 800, 450);
   }

   private static boolean apart(List<MarkLayout.Box> boxes, int height) {
      for (int i = 0; i < boxes.size(); i++) {
         MarkLayout.Box box = boxes.get(i);
         if (box.y < 0.0F || box.y + box.h > height) {
            return false;
         }
         for (int j = 0; j < i; j++) {
            if (box.overlaps(boxes.get(j), box.y)) {
               return false;
            }
         }
      }
      return true;
   }

   private static Net.PartyState state(Minecraft mc) {
      int here = Net.PartyState.ONLINE | Net.PartyState.SAME_WORLD;
      return new Net.PartyState(7, List.of(
         new Net.PartyState.Member(mc.player.getUUID(), mc.player.getGameProfile().getName(), 120, 3, 1.0F, here, 0, 0),
         new Net.PartyState.Member(RHEA, "Rhea", 118, 4, 0.7F, here | Net.PartyState.LEADER, 0, 0),
         new Net.PartyState.Member(TAMSIN, "Tamsin_Vale", 121, 5, 0.4F, here, 0, 0),
         new Net.PartyState.Member(ODO, "Odo", 64, 2, 0.0F, here | Net.PartyState.DOWN, 0, 0)), List.of(), 0);
   }

   private static Net.Marks.Friend friend(UUID id, double x, double y, double z, float health, boolean down) {
      return new Net.Marks.Friend(id, X + x, Y + y, Z + z, health, 52.0F, 310.0F, 480.0F, com.sololeveling.Jobs.Job.MAGE.ordinal(), down);
   }

   private static Net.Marks.Ping ping(int id, String name, int kind, double x, double y, double z) {
      return new Net.Marks.Ping(id, new UUID(9L, id), name, kind, -1, X + x, Y + y, Z + z, 160);
   }

   /** The hunter looks south (+z), so -x is to the right. */
   private static Net.Marks some(double up) {
      return new Net.Marks(List.of(friend(RHEA, 2.0, 0, 5.0, 36.4F, false), friend(TAMSIN, -22, up, 60, 21.0F, false), friend(ODO, 14, up, 34, 0.0F, true)),
         List.of(ping(1, "Rhea", PartyMarks.HERE, -8, up, 40), ping(2, "Tamsin_Vale", PartyMarks.DANGER, 30, up + 2, 90), ping(3, "Odo", PartyMarks.LOOK, -90, 0, 10),
            ping(4, "Mira", PartyMarks.HERE, 20, 0, -40)));
   }

   private static void look(Minecraft mc, float pitch, long time) {
      mc.getSingleplayerServer().execute(() -> {
         var player = mc.getSingleplayerServer().getPlayerList().getPlayers().getFirst();
         player.serverLevel().setDayTime(time);
         player.teleportTo(player.serverLevel(), X, Y, Z, Set.of(), 0.0F, pitch);
      });
   }

   private static void scale(Minecraft mc, int scale) {
      mc.options.guiScale().set(scale);
      mc.resizeDisplay();
   }

   private static MarkHud.Drawn drawn(String what, String name) {
      return MarkHud.last.stream().filter(d -> d.what().equals(what) && d.name().equals(name)).findFirst().orElse(null);
   }

   private static boolean any(String what) {
      return MarkHud.last.stream().anyMatch(d -> d.what().equals(what));
   }

   /** One tick of the run, counted from its start. True when it is over. */
   static boolean step(Minecraft mc, int t, BiConsumer<String, Boolean> check) {
      switch (t) {
         case 1 -> {
            math(check);
            mc.setScreen(null);
            mc.options.hideGui = false;
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            mc.gui.getChat().clearMessages(true);
            scale(mc, 2);
            look(mc, -4.0F, 6000L);
         }
         case 60 -> {
            PartyClient.hold = true;
            PartyClient.state = state(mc);
            MarkHud.hold = true;
            near = new RemotePlayer(mc.level, new GameProfile(RHEA, "Rhea"));
            near.setId(-77001);
            near.moveTo(X + 2.0, Y, Z + 5.0, 180.0F, 0.0F);
            mc.level.addEntity(near);
            MarkHud.show(some(0));
         }
         case 80 -> {
            MarkHud.Drawn ahead = drawn("ping", "Rhea"), side = drawn("ping", "Odo"), behind = drawn("ping", "Mira");
            check.accept("a ping in view is drawn on its spot", ahead != null && !ahead.spot().edge());
            check.accept("a ping beside the hunter waits at the right edge", side != null && side.spot().edge() && side.spot().x() > mc.getWindow().getGuiScaledWidth() / 2.0F);
            check.accept("a ping behind the hunter waits at an edge", behind != null && behind.spot().edge());
            check.accept("a friend near and in sight has the head bar and no marker", drawn("bar", "Rhea") != null && drawn("friend", "Rhea") == null);
            check.accept("a friend far off has the marker and no head bar", drawn("friend", "Tamsin_Vale") != null && drawn("bar", "Tamsin_Vale") == null);
            check.accept("a fallen friend is shown as down", drawn("down", "Odo") != null);
            shoot(mc, "sl-marks-day-scale2.png");
         }
         case 82 -> scale(mc, 3);
         case 90 -> shoot(mc, "sl-marks-day-scale3.png");
         case 92 -> {
            scale(mc, 2);
            look(mc, -4.0F, 18000L);
         }
         case 112 -> shoot(mc, "sl-marks-dark-scale2.png");
         case 114 -> {
            // the marks high up, the noon sky behind them
            look(mc, -35.0F, 6000L);
            MarkHud.show(some(34));
         }
         case 134 -> shoot(mc, "sl-marks-sky-scale2.png");
         case 136 -> {
            look(mc, -4.0F, 6000L);
            List<Net.Marks.Ping> ten = new ArrayList<>();
            for (int i = 0; i < 10; i++) {
               ten.add(ping(20 + i, "Hunter_" + i, i % 3, 6 + i % 4 * 0.6, 3 + i % 2, 50 + i));
            }
            MarkHud.show(new Net.Marks(List.of(), ten));
         }
         case 150 -> {
            check.accept("ten marks at once do not lie on each other", MarkHud.last.size() == 10 && apart(MarkHud.last.stream().map(MarkHud.Drawn::box).toList(), mc.getWindow().getGuiScaledHeight()));
            shoot(mc, "sl-marks-ten-scale2.png");
         }
         case 152 -> {
            MarkHud.show(some(0));
            MarkSettings.set(MarkSettings.PINGS, false);
         }
         case 156 -> {
            check.accept("pings switched off: none are drawn, the friends stay", !any("ping") && any("friend") && any("bar"));
            MarkSettings.set(MarkSettings.PINGS, true);
            MarkSettings.set(MarkSettings.FRIENDS, false);
         }
         case 160 -> {
            check.accept("friend markers switched off: the pings and the head bar stay", any("ping") && !any("friend") && !any("down") && any("bar"));
            MarkSettings.set(MarkSettings.FRIENDS, true);
            MarkSettings.set(MarkSettings.HEAD_BAR, false);
         }
         case 170 -> {
            check.accept("the head bar switched off: no marker in its place", !any("bar") && drawn("friend", "Rhea") == null && any("friend"));
            shoot(mc, "sl-marks-headbar-off-scale2.png");
         }
         case 172 -> {
            MarkSettings.set(MarkSettings.HEAD_BAR, true);
            MarkSettings.set(MarkSettings.SIZE, 2);
         }
         case 180 -> shoot(mc, "sl-marks-large-scale2.png");
         case 182 -> MarkSettings.set(MarkSettings.SIZE, 0);
         case 190 -> shoot(mc, "sl-marks-small-scale2.png");
         case 192 -> {
            MarkSettings.set(MarkSettings.SIZE, 1);
            MarkHud.show(new Net.Marks(List.of(), List.of()));
         }
         case 196 -> {
            check.accept("an empty list takes every mark away", MarkHud.last.isEmpty());
            if (near != null) {
               mc.level.removeEntity(near.getId(), Entity.RemovalReason.DISCARDED);
            }
            MarkHud.hold = false;
            MarkHud.clear();
            PartyClient.hold = false;
            PartyClient.clear();
            return true;
         }
         default -> {
         }
      }
      return false;
   }

   private static void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> {
      });
   }
}
