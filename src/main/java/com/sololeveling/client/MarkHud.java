package com.sololeveling.client;

import com.mojang.math.Axis;
import com.sololeveling.Jobs;
import com.sololeveling.Net;
import com.sololeveling.PartyMarks;
import com.sololeveling.Rank;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;
import org.joml.Matrix4f;

/**
 * The party's marks over the world (docs/PARTY-PING.md): pings, friends who are far off or behind a wall, and the head bar
 * over a friend who is near. They are drawn on the HUD, so walls, fog and shaders do not touch them. The server says what
 * may be seen ({@link Net.Marks}); nothing here adds to that.
 */
final class MarkHud {
   /** Blocks: up to here, and in plain sight, a friend has the head bar; the marker comes back a block later, so it does not flicker. */
   static final double NEAR = 12.0, NEAR_OUT = 13.0;
   static final int HERE = 0xFF4FD8FF, DANGER = 0xFFFF5A5A, LOOK = Ui.GOLD;
   static final int BAR_W = 108, BAR_H = 35;
   private static final int GLASS_TOP = 0xC00A1C36, GLASS_BOTTOM = 0xC0030A16;
   /** Between two lists from the server. */
   private static final long STEP_MS = 250L;
   /** A server that says nothing for this long shows nothing. */
   private static final long STALE_MS = 3000L;

   /** A place that glides from one message to the next. */
   private static final class Track {
      private Vec3 from, to;
      private long at;

      Track(Vec3 to, long now) {
         this.from = to;
         this.to = to;
         this.at = now;
      }

      Vec3 now(long now) {
         return this.from.lerp(this.to, Math.clamp((now - this.at) / (double)STEP_MS, 0.0, 1.0));
      }

      void move(Vec3 next, long now) {
         Vec3 here = this.now(now);
         this.from = here.distanceToSqr(next) > 256.0 ? next : here;
         this.to = next;
         this.at = now;
      }
   }

   /** What was drawn in the last frame, for the self-test. */
   record Drawn(String what, String name, MarkLayout.Spot spot, MarkLayout.Box box) {
   }

   private interface Painter {
      void draw(GuiGraphics g, Font font);
   }

   private record Item(Drawn drawn, float wantY, float scale, float alpha, int color, Painter painter) {
   }

   private static Net.Marks marks = new Net.Marks(List.of(), List.of());
   private static long marksAt;
   private static final Map<Object, Track> TRACKS = new HashMap<>();
   /** Friends with the head bar now (near and in plain sight). */
   private static final Set<UUID> CLOSE = new java.util.HashSet<>();
   /** When a hunter's name was last drawn by us: the game's own name tag stays away meanwhile. */
   private static final Map<UUID, Long> NAMED = new HashMap<>();
   private static final Set<Integer> HEARD = new LinkedHashSet<>();
   private static final Matrix4f VIEW = new Matrix4f(), PROJECTION = new Matrix4f();
   private static Vec3 camera;
   private static Level level;
   private static int ticks;
   static List<Drawn> last = List.of();
   /** The self-test shows made-up marks: nothing the server says replaces them, and they do not run out. */
   static boolean hold;

   private MarkHud() {
   }

   static void clear() {
      marks = new Net.Marks(List.of(), List.of());
      TRACKS.clear();
      CLOSE.clear();
      NAMED.clear();
      HEARD.clear();
      last = List.of();
   }

   /** The pings and friends the server last told of. */
   static Net.Marks marks() {
      return marks;
   }

   static boolean close(UUID friend) {
      return CLOSE.contains(friend);
   }

   static void onMarks(Net.Marks next) {
      if (!hold) {
         show(next);
      }
   }

   static void show(Net.Marks next) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != level) {
         clear();
         level = mc.level;
      }
      long now = System.currentTimeMillis();
      marks = next;
      marksAt = now;
      Set<Object> keep = new java.util.HashSet<>();
      for (Net.Marks.Friend friend : next.friends()) {
         keep.add(friend.id());
         track(friend.id(), new Vec3(friend.x(), friend.y(), friend.z()), now);
      }
      for (Net.Marks.Ping ping : next.pings()) {
         keep.add(ping.id());
         track(ping.id(), new Vec3(ping.x(), ping.y(), ping.z()), now);
         if (HEARD.add(ping.id()) && mc.player != null && !ping.owner().equals(mc.player.getUUID()) && MarkSettings.on(MarkSettings.PINGS)) {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME.value(), 1.6F, 0.35F));
            mc.gui.getChat().addMessage(RaidMarks.ping(ping, mc.level.dimension().location().toString(), RaidMarks.xaero()));
         }
      }
      TRACKS.keySet().retainAll(keep);
      while (HEARD.size() > 64) {
         HEARD.remove(HEARD.iterator().next());
      }
   }

   private static void track(Object key, Vec3 at, long now) {
      Track track = TRACKS.get(key);
      if (track == null) {
         TRACKS.put(key, new Track(at, now));
      } else {
         track.move(at, now);
      }
   }

   static void tick(Minecraft mc) {
      if (mc.level != level) {
         clear();
         level = mc.level;
      }
      if (mc.level == null || mc.player == null) {
         return;
      }
      if (!hold && System.currentTimeMillis() - marksAt > STALE_MS && !(marks.friends().isEmpty() && marks.pings().isEmpty())) {
         marks = new Net.Marks(List.of(), List.of());
         TRACKS.clear();
      }
      if (++ticks % 2 == 0) {
         for (Net.Marks.Friend friend : marks.friends()) {
            if (inSight(mc, friend, CLOSE.contains(friend.id()) ? NEAR_OUT : NEAR)) {
               CLOSE.add(friend.id());
            } else {
               CLOSE.remove(friend.id());
            }
         }
         CLOSE.removeIf(id -> marks.friends().stream().noneMatch(f -> f.id().equals(id)));
      }
   }

   private static boolean inSight(Minecraft mc, Net.Marks.Friend friend, double range) {
      Player player = friend.down() ? null : mc.level.getPlayerByUUID(friend.id());
      if (player == null || player.isSpectator() || player.distanceToSqr(mc.player) > range * range) {
         return false;
      }
      Vec3 eye = mc.player.getEyePosition();
      return clear(mc, eye, player.getEyePosition()) || clear(mc, eye, player.getBoundingBox().getCenter());
   }

   private static boolean clear(Minecraft mc, Vec3 from, Vec3 to) {
      return mc.level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS;
   }

   /** Remembers how this frame looks at the world: the HUD is drawn after it. */
   static void onStage(RenderLevelStageEvent event) {
      if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_LEVEL) {
         VIEW.set(event.getModelViewMatrix());
         PROJECTION.set(event.getProjectionMatrix());
         camera = event.getCamera().getPosition();
      }
   }

   /** A place in the world as the last frame's lens sees it; in front of the camera when {@code w} is above 0. Null before the first frame. */
   static org.joml.Vector4f clip(Vec3 at) {
      if (camera == null) {
         return null;
      }
      org.joml.Vector4f v = new org.joml.Vector4f((float)(at.x - camera.x), (float)(at.y - camera.y), (float)(at.z - camera.z), 1.0F);
      return PROJECTION.transform(VIEW.transform(v));
   }

   /** Our bar or marker has the name already: the game's own tag would lie under it. */
   static void onNameTag(RenderNameTagEvent event) {
      Long at = event.getEntity() instanceof Player player ? NAMED.get(player.getUUID()) : null;
      if (at != null && System.currentTimeMillis() - at < 300L) {
         event.setCanRender(TriState.FALSE);
      }
   }

   static int color(int kind) {
      return kind == PartyMarks.DANGER ? DANGER : kind == PartyMarks.LOOK ? LOOK : HERE;
   }

   /** Where a ping is now: with its creature when this client has it, else gliding between the server's places. */
   static Vec3 where(Minecraft mc, Net.Marks.Ping ping, float partial) {
      Entity on = ping.entity() < 0 || mc.level == null ? null : mc.level.getEntity(ping.entity());
      if (on != null && !on.isRemoved()) {
         return on.getPosition(partial).add(0.0, on.getBbHeight() + (on instanceof ItemEntity ? 0.5 : 1.1), 0.0);
      }
      Track track = TRACKS.get(ping.id());
      return track == null ? new Vec3(ping.x(), ping.y(), ping.z()) : track.now(System.currentTimeMillis());
   }

   static void render(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      last = List.of();
      if (mc.player == null || mc.level == null || mc.level != level || camera == null || mc.options.hideGui || mc.gui.getDebugOverlay().showDebugScreen()
         || mc.screen != null && !(mc.screen instanceof ChatScreen) || marks.friends().isEmpty() && marks.pings().isEmpty()) {
         return;
      }
      long now = System.currentTimeMillis();
      float partial = delta.getGameTimeDeltaPartialTick(true);
      float scale = MarkLayout.scale(mc.getWindow().getGuiScale(), MarkSettings.size());
      Vec3 self = mc.player.getPosition(partial);
      List<Item> bars = new ArrayList<>(), pings = new ArrayList<>(), friends = new ArrayList<>();
      for (Net.Marks.Friend friend : marks.friends().stream().sorted(Comparator.comparing(Net.Marks.Friend::id)).toList()) {
         Player player = friend.down() ? null : mc.level.getPlayerByUUID(friend.id());
         Track track = TRACKS.get(friend.id());
         Vec3 feet = player != null ? player.getPosition(partial) : track == null ? new Vec3(friend.x(), friend.y(), friend.z()) : track.now(now);
         Vec3 over = feet.add(0.0, friend.down() ? 0.9 : player != null ? player.getBbHeight() + 0.45 : 2.25, 0.0);
         Net.PartyState.Member member = member(friend.id());
         String name = member != null ? member.name() : player != null ? player.getGameProfile().getName() : "?";
         if (CLOSE.contains(friend.id()) && !friend.down()) {
            if (MarkSettings.on(MarkSettings.HEAD_BAR)) {
               Item item = headBar(g, friend, member, name, over, scale);
               if (item != null) {
                  bars.add(item);
               }
               NAMED.put(friend.id(), now);
            }
         } else if (MarkSettings.on(MarkSettings.FRIENDS)) {
            Item item = friend(g, mc.font, friend, member, name, over, (int)Math.round(feet.distanceTo(self)), scale, now);
            if (item != null) {
               friends.add(item);
            }
            NAMED.put(friend.id(), now);
         }
      }
      if (MarkSettings.on(MarkSettings.PINGS)) {
         for (Net.Marks.Ping ping : marks.pings().stream().sorted(Comparator.comparingInt(Net.Marks.Ping::id)).toList()) {
            long left = hold ? 1000L : ping.left() * 50L - (now - marksAt);
            if (left > 0L) {
               Vec3 at = where(mc, ping, partial);
               pings.add(ping(g, mc.font, ping, at, (int)Math.round(at.distanceTo(self)), scale, Math.clamp(left / 500.0F, 0.2F, 1.0F)));
            }
         }
      }
      bars.addAll(pings);
      bars.addAll(friends);
      MarkLayout.separate(bars.stream().map(item -> item.drawn().box()).toList(), g.guiHeight());
      double pixel = mc.getWindow().getGuiScale();
      for (Item item : bars.reversed()) {
         paint(g, mc.font, item, pixel);
      }
      g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      last = bars.stream().map(Item::drawn).toList();
   }

   private static void paint(GuiGraphics g, Font font, Item item, double pixel) {
      MarkLayout.Box box = item.drawn().box();
      float fade = MarkLayout.fade(box.x, box.y, box.w, box.h, g.guiWidth(), g.guiHeight());
      // the head bar is there to be read when one looks at it: it steps back only half
      g.setColor(1.0F, 1.0F, 1.0F, item.alpha() * (item.drawn().what().equals("bar") ? Math.max(0.5F, fade) : fade));
      if (Math.abs(box.y - item.wantY()) > 3.0F && !item.drawn().spot().edge()) {
         // moved out of another one's way: a thin line back to the place it means
         int x = Math.round(item.drawn().spot().x()), y = Math.round(item.drawn().spot().y());
         int from = box.y > y ? y : Math.round(box.y + box.h), to = box.y > y ? Math.round(box.y) : y;
         if (to > from) {
            g.fill(x, from, x + 1, to, Ui.alpha(item.color(), 0x90));
         }
         g.fill(x - 1, y - 1, x + 2, y + 2, item.color());
      }
      g.pose().pushPose();
      // on whole pixels of the screen, else the letters blur
      g.pose().translate(Math.round(box.x * pixel) / pixel, Math.round(box.y * pixel) / pixel, 0.0);
      g.pose().scale(item.scale(), item.scale(), 1.0F);
      item.painter().draw(g, font);
      g.pose().popPose();
   }

   /** A box of w by h letters' pixels, over (or around) its spot; it never hangs over the screen's sides. */
   private static Item item(GuiGraphics g, String what, String name, MarkLayout.Spot spot, int w, int h, float up, float scale, float alpha, int color, Painter painter) {
      float bw = w * scale, bh = h * scale;
      float x = spot.x() - bw / 2.0F;
      if (spot.edge() && spot.angle() > 30.0F && spot.angle() < 150.0F) {
         // something behind: beside the chat, which stands in the lower left, not under it
         var chat = Minecraft.getInstance().gui.getChat();
         x = Math.max(x, (float)(chat.getWidth() * chat.getScale()) + 14.0F);
      }
      x = Math.clamp(x, 2.0F, Math.max(2.0F, g.guiWidth() - bw - 2.0F));
      float y = Math.clamp(spot.y() - up * scale, 1.0F, Math.max(1.0F, g.guiHeight() - bh - 1.0F));
      return new Item(new Drawn(what, name, spot, new MarkLayout.Box(x, y, bw, bh)), y, scale, alpha, color, painter);
   }

   private static Component blocks(int blocks) {
      return Component.translatable("mark.solo_leveling.blocks", blocks);
   }

   // ---------------------------------------------------------------- the three marks

   private static Item ping(GuiGraphics g, Font font, Net.Marks.Ping ping, Vec3 at, int away, float scale, float alpha) {
      MarkLayout.Spot spot = MarkLayout.project(PROJECTION, VIEW, camera, at, g.guiWidth(), g.guiHeight());
      int color = color(ping.kind());
      Component blocks = blocks(away);
      int nameW = font.width(ping.name()), w = Math.max(17, nameW + 5 + font.width(blocks) + 6);
      return item(g, "ping", ping.name(), spot, w, 28, 8.0F, scale, alpha, color, (gg, f) -> {
         if (spot.edge()) {
            arrow(gg, w / 2.0F, 8.5F, spot.angle(), color);
         } else {
            diamond(gg, w / 2.0F, 8.5F, color);
         }
         gg.fillGradient(0, 17, w, 28, GLASS_TOP, GLASS_BOTTOM);
         gg.fill(0, 27, w, 28, Ui.alpha(color, 0xC0));
         gg.drawString(f, ping.name(), 3, 18, Ui.TEXT, true);
         gg.drawString(f, blocks, 3 + nameW + 5, 18, color, true);
      });
   }

   private static Item friend(GuiGraphics g, Font font, Net.Marks.Friend friend, Net.PartyState.Member member, String name, Vec3 at, int away, float scale, long now) {
      MarkLayout.Spot spot = MarkLayout.project(PROJECTION, VIEW, camera, at, g.guiWidth(), g.guiHeight());
      if (spot.edge() && !friend.down()) {
         return null; // the party frame has a friend out of view; only one who fell calls from the edge
      }
      Component line = friend.down() ? Component.translatable("mark.solo_leveling.down", away) : blocks(away);
      int rank = friend.down() ? PartyClient.RED : member == null ? Ui.CYAN : PartyClient.rank(member.rank()).color;
      int nameW = font.width(name), w = 5 + nameW + 5 + font.width(line) + 3;
      int top = spot.edge() ? 14 : 0;
      float alpha = friend.down() ? 0.8F + 0.2F * Mth.sin(now % 1200L / 1200.0F * Mth.TWO_PI) : 1.0F;
      return item(g, friend.down() ? "down" : "friend", name, spot, w, top + 15, spot.edge() ? 7.0F : 15.0F, scale, alpha, rank, (gg, f) -> {
         if (spot.edge()) {
            arrow(gg, w / 2.0F, 6.5F, spot.angle(), rank);
         }
         gg.fillGradient(0, top, w, top + 15, friend.down() ? 0xD0300810 : GLASS_TOP, friend.down() ? 0xD0180408 : GLASS_BOTTOM);
         gg.fill(0, top, 2, top + 15, rank);
         gg.drawString(f, name, 5, top + 2, friend.down() ? 0xFFFFC8C8 : Ui.TEXT, true);
         gg.drawString(f, line, 5 + nameW + 5, top + 2, friend.down() ? PartyClient.RED : Ui.DIM, true);
         gg.fill(4, top + 12, w - 2, top + 13, 0xFF1F3348);
         if (!friend.down() && friend.maxHealth() > 0.0F) {
            int full = w - 6;
            gg.fill(4, top + 12, 4 + Math.clamp(Math.round(full * friend.health() / friend.maxHealth()), friend.health() > 0.0F ? 1 : 0, full), top + 13, 0xFFFF6B6B);
         }
      });
   }

   private static Item headBar(GuiGraphics g, Net.Marks.Friend friend, Net.PartyState.Member member, String name, Vec3 at, float scale) {
      MarkLayout.Spot spot = MarkLayout.project(PROJECTION, VIEW, camera, at, g.guiWidth(), g.guiHeight());
      if (spot.edge()) {
         return null;
      }
      Rank rank = PartyClient.rank(member == null ? 0 : member.rank());
      return item(g, "bar", name, spot, BAR_W, BAR_H, BAR_H, scale, 1.0F, rank.color, (gg, f) -> {
         gg.fillGradient(0, 0, BAR_W, BAR_H, GLASS_TOP, GLASS_BOTTOM);
         gg.renderOutline(0, 0, BAR_W, BAR_H, Ui.alpha(rank.color, 0xA0));
         gg.fill(0, 0, 2, BAR_H, rank.color);
         int x = 6, right = BAR_W - 4;
         if (member != null) {
            int badge = f.width(rank.name()) + 4;
            gg.fill(right - badge, 3, right, 13, Ui.alpha(rank.color, 0x50));
            gg.drawString(f, rank.name(), right - badge + 2, 4, rank.color, true);
            Component lv = Component.translatable("hud.solo_leveling.level", member.level());
            right -= badge + 3 + f.width(lv);
            gg.drawString(f, lv, right, 4, rank.color, true);
            if (member.is(Net.PartyState.LEADER)) {
               PartyClient.leaderMark(gg, x, 4);
               x += 8;
            }
         }
         int room = right - 4 - x;
         gg.drawString(f, f.width(name) > room ? f.plainSubstrByWidth(name, room - f.width("..")) + ".." : name, x, 4, Ui.TEXT, true);
         Jobs.Job job = Jobs.Job.values()[Math.clamp(friend.job(), 0, Jobs.Job.values().length - 1)];
         gg.drawString(f, Component.translatable(job.key()), 6, 15, job == Jobs.Job.NONE ? Ui.DIM : job.color, true);
         String health = Mth.ceil(friend.health()) + " / " + Mth.ceil(friend.maxHealth());
         gg.drawString(f, health, BAR_W - 4 - f.width(health), 15, Ui.TEXT, true);
         Ui.bar(gg, 6, 25, BAR_W - 10, 5, friend.health() / Math.max(1.0F, friend.maxHealth()), 0xFFFF6B6B, 0xFFA02030);
         Ui.bar(gg, 6, 30, BAR_W - 10, 3, friend.mana() / Math.max(1.0F, friend.maxMana()), 0xFF6BA8FF, 0xFF2040B0);
      });
   }

   /** The System's diamond: a thin frame of dark glass with a bright heart. */
   private static void diamond(GuiGraphics g, float x, float y, int color) {
      g.pose().pushPose();
      g.pose().translate(x, y, 0.0F);
      g.pose().mulPose(Axis.ZP.rotationDegrees(45.0F));
      g.fill(-5, -5, 5, 5, 0xB0040C18);
      g.renderOutline(-5, -5, 10, 10, color);
      g.fill(-2, -2, 2, 2, color);
      g.pose().popPose();
   }

   /** A small arrow head that points the way to turn. */
   private static void arrow(GuiGraphics g, float x, float y, float angle, int color) {
      g.pose().pushPose();
      g.pose().translate(x, y, 0.0F);
      g.pose().mulPose(Axis.ZP.rotationDegrees(angle));
      for (int i = 0; i < 6; i++) {
         g.fill(i - 3, i - 6, i - 2, 6 - i, 0xB0040C18);
      }
      for (int i = 0; i < 5; i++) {
         g.fill(i - 2, i - 4, i - 1, 4 - i, i == 0 ? Ui.alpha(color, 0x80) : color);
      }
      g.pose().popPose();
   }

   private static Net.PartyState.Member member(UUID id) {
      for (Net.PartyState.Member member : PartyClient.state.members()) {
         if (member.id().equals(id)) {
            return member;
         }
      }
      return null;
   }
}
