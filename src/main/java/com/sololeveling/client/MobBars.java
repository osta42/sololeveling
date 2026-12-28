package com.sololeveling.client;

import com.sololeveling.Affixes;
import com.sololeveling.Combat;
import com.sololeveling.DeepBoss;
import com.sololeveling.Events;
import com.sololeveling.Mobs;
import com.sololeveling.Rank;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;

/**
 * Health bars over creatures, for whoever fights from afar (docs/HEALTH-BARS.md; owner, 2026-12-27: "a system health bar
 * system aswell for ranged players"). The creature aimed at has the whole bar: name, level, rank, health in numbers,
 * posture, affixes. Others that were hurt a moment ago have a small one with level, rank and health. They are drawn on the
 * HUD like the party's marks, so they keep their size at any distance and shaders do not touch them.
 *
 * <p>One creature, one bar: none over a creature that has a boss bar or stands in the target frame, and the level plate
 * gives way to the bar. Only what this client really draws is asked about ({@code RenderNameTagEvent}), so nothing shows
 * that the game itself has culled, and never through a wall. All numbers are the game's own synced ones.
 */
final class MobBars {
   /** Blocks. A bar begins to fade at {@link #FADE} and is gone at {@link #RANGE}; the game stops drawing most creatures sooner. */
   static final double FADE = 112.0, RANGE = 128.0;
   /** How long a bar stays after the last wound, after the aim has left it, and over the fallen. */
   static final long HURT_MS = 6000L, AIM_MS = 2500L, FALLEN_MS = 700L;
   /** The most bars at once; the one aimed at comes first, then the nearest creatures. */
   static final int MOST = 12;
   /** A small bar that would have to go farther from its creature than this, in its own heights, is left out: no towers of bars over a crowd. */
   static final float STRAY = 1.2F;
   /** GUI pixels: how far beside a small creature the crosshair still means it, and how far a bar keeps off the crosshair. */
   static final float NEAR_AIM = 9.0F, GAP = 7.0F;
   static final int SMALL_W = 54, SMALL_H = 18, BARE_H = 8, FULL_W = 116, FULL_MOST = 172, FULL_H = 27;
   private static final int GLASS_TOP = 0xD00A1C36, GLASS_BOTTOM = 0xD0030A16, LOST = 0xFFC27E3C;

   /** What this client knows of one creature. */
   private static final class Track {
      final LivingEntity entity;
      /** When it was last drawn in the world, last lost health, and died; 0 for never. */
      long drawn, hurt, fallen;
      /** Health in the last tick, and the share the pale part of the bar still shows. */
      float health, ghost;
      boolean sight, named, pushed, placed;
      float alpha, y = Float.NaN;

      Track(LivingEntity entity) {
         this.entity = entity;
         this.health = entity.getHealth();
         this.ghost = share(entity);
      }
   }

   /** What was drawn in the last frame, for the tests. */
   record Drawn(LivingEntity entity, boolean full, float alpha, MarkLayout.Box box, float headX, float headY) {
   }

   private record Item(Track track, boolean full, double away, float x, float headY, float home, float scale, float alpha, MarkLayout.Box box) {
   }

   /** A creature on the screen, in GUI pixels: its middle, head, feet and half its width. */
   record Shape(float x, float top, float bottom, float half) {
   }

   private static final Map<Integer, Track> TRACKS = new HashMap<>();
   private static Level level;
   private static Track focus;
   private static long focusAt, frameAt;
   private static int ticks;
   static List<Drawn> last = List.of();
   /** For the self-test: nanoseconds spent on drawing and on looking for walls, and the frames that took. */
   static long spent, looked;
   static int frames;

   private MobBars() {
   }

   static void clear() {
      TRACKS.clear();
      focus = null;
      last = List.of();
   }

   static boolean on() {
      return MarkSettings.on(MarkSettings.ENEMY_BARS);
   }

   // ---------------------------------------------------------------- which creatures

   /** Every renderer asks this for each creature it draws: that is how a creature comes to our notice. Before the level plates. */
   static void onNameTag(RenderNameTagEvent event) {
      if (!on() || !(event.getEntity() instanceof LivingEntity entity) || entity instanceof Player || entity instanceof ArmorStand) {
         return;
      }
      Track track = TRACKS.get(entity.getId());
      if (track == null || track.entity != entity) {
         TRACKS.put(entity.getId(), track = new Track(entity));
      }
      track.drawn = System.currentTimeMillis();
      track.named = event.canRender().isTrue() || event.canRender().isDefault() && entity.shouldShowName();
      if (track.named && shown(entity)) {
         event.setCanRender(TriState.FALSE); // the bar has the name
      }
   }

   /** Whether this creature has a bar now: its level plate stays away meanwhile. */
   static boolean shown(LivingEntity entity) {
      Track track = TRACKS.get(entity.getId());
      return track != null && track.entity == entity && track.alpha > 0.0F && track.placed;
   }

   /** Whether a creature nobody has touched yet shows its health when aimed at: what fights, and not what still lies in wait. */
   static boolean fights(LivingEntity entity) {
      if (entity instanceof DeepBoss sleeper && sleeper.act() == DeepBoss.SLEEP || entity instanceof OwnableEntity pet && pet.getOwnerUUID() != null) {
         return false;
      }
      return Mobs.level(entity) > 0 || Events.category(entity) != Events.Category.NONE || entity instanceof NeutralMob angry && angry.isAngry();
   }

   private static boolean may(Minecraft mc, LivingEntity entity) {
      return entity != mc.getCameraEntity() && entity != mc.player.getVehicle() && !entity.isInvisibleTo(mc.player) && (entity.isPickable() || entity.isDeadOrDying())
         && !BossBars.hasBar(entity) && !CombatHud.frames(entity);
   }

   static void tick(Minecraft mc) {
      long from = System.nanoTime();
      look(mc);
      looked += System.nanoTime() - from;
      spent += System.nanoTime() - from;
   }

   static void render(GuiGraphics g, DeltaTracker delta) {
      long from = System.nanoTime();
      draw(g, delta);
      spent += System.nanoTime() - from;
      frames++;
   }

   private static void look(Minecraft mc) {
      if (mc.level != level) {
         clear();
         level = mc.level;
      }
      if (mc.level == null || mc.player == null) {
         return;
      }
      if (!on()) {
         clear();
         return;
      }
      ticks++;
      long now = System.currentTimeMillis();
      TRACKS.values().removeIf(t -> t.entity.isRemoved() || now - t.drawn > 1500L && now - t.hurt > HURT_MS);
      if (focus != null && (TRACKS.get(focus.entity.getId()) != focus || now - focusAt > AIM_MS)) {
         focus = null;
      }
      for (Track track : TRACKS.values()) {
         float health = track.entity.getHealth();
         if (health < track.health - 0.01F) {
            track.hurt = now;
         }
         track.health = health;
         if (track.fallen == 0L && track.entity.isDeadOrDying()) {
            track.fallen = now;
         }
      }
      aim(mc, now);
      for (Track track : TRACKS.values()) {
         // a look for walls is only taken for a bar that is wanted, and five times a second
         if ((ticks + track.entity.getId()) % 4 == 0 && wanted(track, now)) {
            track.sight = inSight(mc, track.entity);
         }
      }
   }

   private static boolean wanted(Track track, long now) {
      if (now - track.drawn > 300L || track.fallen != 0L && now - track.fallen > FALLEN_MS) {
         return false;
      }
      return track == focus || track.hurt != 0L && now - track.hurt < HURT_MS;
   }

   /** Finds the creature the hunter means: the one under the crosshair, else the nearest one just beside or, with a bow, below it. */
   private static void aim(Minecraft mc, long now) {
      int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
      ItemStack held = mc.player.getMainHandItem();
      boolean drops = drops(held) || drops(mc.player.getOffhandItem());
      record Found(Track track, float score) {
      }
      List<Found> found = new ArrayList<>();
      Vec3 eye = mc.player.getEyePosition();
      for (Track track : TRACKS.values()) {
         LivingEntity entity = track.entity;
         double distance = entity.position().distanceTo(eye);
         if (now - track.drawn > 300L || track.fallen != 0L || distance > RANGE || !may(mc, entity) || !(fights(entity) || track.hurt != 0L && now - track.hurt < HURT_MS)) {
            continue;
         }
         Shape shape = shape(entity, 1.0F, w, h);
         if (shape != null) {
            // blocks to GUI pixels at this distance, read off the creature itself
            float block = (shape.bottom - shape.top) / Math.max(0.1F, entity.getBbHeight());
            float score = score(shape, w / 2.0F, h / 2.0F, drops ? (float)drop(distance) * block : 0.0F);
            if (score >= 0.0F) {
               found.add(new Found(track, score + (float)distance * 0.001F));
            }
         }
      }
      found.sort(Comparator.comparingDouble(Found::score));
      for (int i = 0; i < Math.min(3, found.size()); i++) {
         Track track = found.get(i).track;
         if (inSight(mc, track.entity)) {
            track.sight = true;
            focus = track;
            focusAt = now;
            return;
         }
      }
   }

   /** A weapon whose shot falls on its way: one aims above a far target. */
   private static boolean drops(ItemStack held) {
      UseAnim use = held.getUseAnimation();
      return held.getItem() instanceof ProjectileWeaponItem || use == UseAnim.BOW || use == UseAnim.CROSSBOW || use == UseAnim.SPEAR;
   }

   /** Blocks an arrow at full draw falls on its way there, with a little to spare. */
   static double drop(double distance) {
      return distance * distance * 0.0035 + 0.5;
   }

   /** How far the crosshair is from meaning this creature: 0 on its body, more beside it, -1 when it does not. {@code room}: pixels over its head that still count. */
   static float score(Shape s, float x, float y, float room) {
      float side = Math.max(0.0F, Math.abs(x - s.x) - s.half);
      float over = Math.max(0.0F, s.top - y), under = Math.max(0.0F, y - s.bottom);
      if (side > NEAR_AIM || over > NEAR_AIM + room || under > NEAR_AIM) {
         return -1.0F;
      }
      return side * 2.0F + under * 2.0F + over * 0.5F;
   }

   private static boolean inSight(Minecraft mc, LivingEntity entity) {
      Vec3 eye = mc.player.getEyePosition();
      if (mc.player.isSpectator()) {
         return true;
      }
      return clear(mc, eye, entity.getEyePosition()) || clear(mc, eye, entity.getBoundingBox().getCenter())
         || entity.getBbHeight() > 2.5F && clear(mc, eye, entity.position().add(0.0, entity.getBbHeight() * 0.95, 0.0));
   }

   private static boolean clear(Minecraft mc, Vec3 from, Vec3 to) {
      return mc.level.clip(new ClipContext(from, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS;
   }

   // ---------------------------------------------------------------- where on the screen

   /** Null when it is behind the camera. */
   private static Shape shape(LivingEntity entity, float partial, int w, int h) {
      Vec3 feet = entity.getPosition(partial);
      org.joml.Vector4f low = MarkHud.clip(feet), high = MarkHud.clip(feet.add(0.0, entity.getBbHeight(), 0.0));
      if (low == null || low.w < 0.1F || high.w < 0.1F) {
         return null;
      }
      float x = (high.x / high.w * 0.5F + 0.5F) * w, top = (0.5F - high.y / high.w * 0.5F) * h, bottom = (0.5F - low.y / low.w * 0.5F) * h;
      float tall = Math.abs(bottom - top);
      return new Shape(x, Math.min(top, bottom), Math.max(top, bottom), tall * entity.getBbWidth() / Math.max(0.1F, entity.getBbHeight()) / 2.0F);
   }

   /** How opaque a bar is at this distance. */
   static float alpha(double distance) {
      return (float)Math.clamp((RANGE - distance) / (RANGE - FADE), 0.0, 1.0);
   }

   /**
    * Whether a bar at {@code home} has to make way for the crosshair, which it would hide: it then stands right above it.
    * A crosshair higher still, as for a long shot, leaves it at home. {@code pushed}: it does so already, and goes back a little later.
    */
   static boolean inTheWay(MarkLayout.Box box, float home, float x, float y, boolean pushed) {
      float more = pushed ? 4.0F : 0.0F;
      return x > box.x - GAP - more && x < box.x + box.w + GAP + more && y > home - GAP - more && y < home + box.h + GAP + more;
   }

   static float share(LivingEntity entity) {
      return Math.clamp(entity.getHealth() / Math.max(1.0F, entity.getMaxHealth()), 0.0F, 1.0F);
   }

   // ---------------------------------------------------------------- drawing

   private static void draw(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      last = List.of();
      long now = System.currentTimeMillis();
      float step = Math.clamp(now - frameAt, 0L, 100L);
      frameAt = now;
      if (mc.player == null || mc.level == null || mc.level != level || TRACKS.isEmpty() || mc.options.hideGui || mc.gui.getDebugOverlay().showDebugScreen()
         || mc.screen != null && !(mc.screen instanceof ChatScreen)) {
         return;
      }
      float partial = delta.getGameTimeDeltaPartialTick(true);
      int w = g.guiWidth(), h = g.guiHeight();
      float midX = w / 2.0F, midY = h / 2.0F;
      float scale = MarkLayout.scale(mc.getWindow().getGuiScale(), MarkSettings.enemySize());
      Vec3 eye = mc.player.getEyePosition(partial);
      List<Item> items = new ArrayList<>();
      for (Track track : TRACKS.values()) {
         LivingEntity entity = track.entity;
         boolean show = wanted(track, now) && track.sight && may(mc, entity);
         track.alpha = Math.clamp(track.alpha + (show ? step / 120.0F : -step / 250.0F), 0.0F, 1.0F);
         float share = share(entity);
         // the part just lost stays pale for a moment, then runs out
         track.ghost = share >= track.ghost ? share : now - track.hurt < 350L ? track.ghost : Math.max(share, track.ghost - step / 700.0F);
         Shape shape = track.alpha <= 0.0F ? null : shape(entity, entity.isDeadOrDying() ? 1.0F : partial, w, h);
         if (shape == null || shape.x < -40 || shape.x > w + 40 || shape.top > h || shape.bottom < 0) {
            track.y = Float.NaN;
            track.placed = false;
            continue;
         }
         boolean full = track == focus || track.named;
         float bw = (full ? fullWidth(mc.font, entity) : SMALL_W) * scale, bh = (full ? fullHeight(entity) : Mobs.level(entity) > 0 ? SMALL_H : BARE_H) * scale;
         float x = Math.clamp(shape.x - bw / 2.0F, 2.0F, Math.max(2.0F, w - bw - 2.0F));
         // a tall thing close by has its head over the screen's edge: the bar stays under the boss bars and the target frame
         float least = Math.abs(x + bw / 2.0F - midX) < bw / 2.0F + 114.0F ? 4.0F + CombatHud.topOffset() : 2.0F;
         float home = Math.max(least, shape.top - 4.0F - bh);
         MarkLayout.Box box = new MarkLayout.Box(x, home, bw, bh);
         track.pushed = full && inTheWay(box, home, midX, midY, track.pushed);
         if (track.pushed) {
            box.y = Math.max(least, midY - GAP - bh);
         }
         double away = entity.position().distanceTo(eye);
         float alpha = track.alpha * alpha(away);
         if (!full) {
            alpha *= Math.max(0.65F, MarkLayout.fade(box.x, box.y, box.w, box.h, w, h));
         }
         items.add(new Item(track, full, away, shape.x, shape.top, box.y, scale, alpha, box));
      }
      if (items.isEmpty()) {
         return;
      }
      items.sort(Comparator.<Item>comparingInt(i -> i.track == focus ? 0 : i.full ? 1 : 2).thenComparingDouble(Item::away).thenComparingInt(i -> i.track.entity.getId()));
      // the crosshair stays free, and the party's marks, which are drawn already, stay where they are
      List<MarkLayout.Box> boxes = new ArrayList<>();
      boxes.add(new MarkLayout.Box(midX - GAP + 1.0F, midY - GAP + 1.0F, 2.0F * GAP - 2.0F, 2.0F * GAP - 2.0F));
      MarkHud.last.forEach(d -> boxes.add(d.box()));
      int others = boxes.size();
      items.removeIf(item -> {
         boolean fits = boxes.size() - others < MOST;
         if (fits) {
            boxes.add(item.box);
            MarkLayout.place(boxes, boxes.size() - 1, h);
            // one that has its place already keeps it a little longer, so it does not come and go
            fits = item.full || Math.abs(item.box.y - item.home) <= item.box.h * (item.track.placed ? STRAY + 0.3F : STRAY);
            if (!fits) {
               boxes.removeLast();
            }
         }
         item.track.placed = fits;
         if (!fits) {
            item.track.y = Float.NaN;
         }
         return !fits;
      });
      double pixel = mc.getWindow().getGuiScale();
      List<Drawn> drawn = new ArrayList<>();
      record Ready(Item item, float x, float y) {
      }
      List<Ready> ready = new ArrayList<>();
      for (Item item : items.reversed()) {
         Track track = item.track;
         // it slides to a new place beside the crosshair or another bar, but goes with its creature at once
         float off = item.box.y - item.headY;
         track.y = Float.isNaN(track.y) ? off : track.y + (off - track.y) * (1.0F - (float)Math.exp(-step / 60.0F));
         float y = item.headY + track.y;
         // on whole pixels of the screen, else the letters blur
         ready.add(new Ready(item, (float)(Math.round(item.box.x * pixel) / pixel), (float)(Math.round(y * pixel) / pixel)));
         drawn.add(new Drawn(track.entity, item.full, item.alpha, new MarkLayout.Box(item.box.x, y, item.box.w, item.box.h), item.x, item.headY));
      }
      // all the glass in one go, then all the letters: left to itself the game sends every single rectangle to the graphics card on its own
      for (boolean letters : new boolean[]{false, true}) {
         g.drawManaged(() -> {
            for (Ready r : ready) {
               Item item = r.item;
               fade = item.alpha;
               if (fade < 0.04F) {
                  continue; // so faint that the game would write its letters opaque
               }
               if (!letters && !item.full && Math.abs(item.box.y - item.home) > 6.0F) {
                  // moved out of another one's way: a thin line back to its creature
                  int x = Math.round(item.x), head = Math.round(item.headY), under = Math.round(r.y + item.box.h), over = Math.round(r.y);
                  if (under < head) {
                     g.fill(x, under, x + 1, head, c(Ui.alpha(Ui.FRAME, 0x90)));
                  } else if (over > head) {
                     g.fill(x, head, x + 1, over, c(Ui.alpha(Ui.FRAME, 0x90)));
                  }
               }
               g.pose().pushPose();
               g.pose().translate(r.x, r.y, 0.0F);
               g.pose().scale(item.scale, item.scale, 1.0F);
               if (item.full) {
                  full(g, mc.font, item.track, now, letters);
               } else {
                  small(g, mc.font, item.track, now, letters);
               }
               g.pose().popPose();
            }
         });
      }
      last = drawn;
   }

   /** How opaque the bar being drawn is. */
   private static float fade = 1.0F;

   /** A colour as faint as the bar it is drawn on. */
   private static int c(int argb) {
      return Ui.alpha(argb, Math.round((argb >>> 24) * fade));
   }

   private static int fullWidth(Font font, LivingEntity entity) {
      int level = Mobs.level(entity);
      int right = level <= 0 ? 0 : font.width(Component.translatable("hud.solo_leveling.level", level)) + font.width(Rank.of(level).name()) + 6 + 10;
      return Math.clamp(12 + font.width(entity.getDisplayName().getString()) + right, FULL_W, FULL_MOST);
   }

   private static int fullHeight(LivingEntity entity) {
      return FULL_H + (Affixes.of(entity).isEmpty() ? 0 : 10);
   }

   private static int posture(LivingEntity entity) {
      return entity.hasData(Mobs.POSTURE) ? entity.getData(Mobs.POSTURE) : 0;
   }

   /** Dark glass with a thin frame, the rank's colour down its left side; gold while the creature is staggered, bright as it is struck. */
   private static void glass(GuiGraphics g, int w, int h, int stripe, boolean staggered, long hurt, long now, boolean glow) {
      int frame = staggered ? Ui.GOLD : now - hurt < 140L ? Ui.BRIGHT : Ui.FRAME;
      g.renderOutline(-1, -1, w + 2, h + 2, c(Ui.alpha(glow ? frame : 0x000000, glow ? 0x40 : 0x60)));
      g.fillGradient(0, 0, w, h, c(GLASS_TOP), c(GLASS_BOTTOM));
      g.renderOutline(0, 0, w, h, c(Ui.alpha(frame, glow ? 0xFF : 0xC0)));
      g.fill(0, 0, 2, h, c(stripe));
   }

   private static void health(GuiGraphics g, int x, int y, int w, int h, Track track) {
      float share = share(track.entity);
      // as Ui.bar draws it
      int from = x + 1 + (share <= 0.0F ? 0 : Math.max(1, Math.round((w - 2) * share))), to = x + 1 + Math.round((w - 2) * track.ghost);
      g.fill(x, y, x + w, y + h, c(0xD0050D1A));
      if (from > x + 1) {
         g.fillGradient(x + 1, y + 1, from, y + h - 1, c(0xFFFF6A6A), c(0xFFA01E2C));
         if (h >= 5) {
            g.fill(x + 1, y + 1, from, y + 2, c(0x50FFFFFF));
         }
      }
      if (to > from) {
         g.fill(from, y + 1, to, y + h - 1, c(LOST));
      }
      g.renderOutline(x, y, w, h, c(0xFF1F5578));
   }

   /** Level, rank and health. */
   private static void small(GuiGraphics g, Font font, Track track, long now, boolean letters) {
      int level = Mobs.level(track.entity);
      Rank rank = Rank.of(level);
      int h = level > 0 ? SMALL_H : BARE_H;
      if (!letters) {
         glass(g, SMALL_W, h, level > 0 ? rank.color : Ui.FRAME, posture(track.entity) >= Combat.STAGGERED, track.hurt, now, false);
         health(g, 4, h - 6, SMALL_W - 6, 4, track);
      }
      if (level > 0) {
         badge(g, font, rank, SMALL_W - 2, 1, 10, letters);
         if (letters) {
            g.drawString(font, Component.translatable("hud.solo_leveling.level", level), 5, 2, c(Ui.TEXT), true);
         }
      }
   }

   private static int badge(GuiGraphics g, Font font, Rank rank, int right, int y, int h, boolean letters) {
      int w = font.width(rank.name()) + 5;
      if (letters) {
         g.drawString(font, rank.name(), right - w + 3, y + (h - 8) / 2, c(Ui.alpha(Nameplates.mix(rank.color, 0xFFFFFF, 0.25F), 0xFF)), true);
      } else {
         g.fill(right - w, y, right, y + h, c(Ui.alpha(rank.color, 0x48)));
      }
      return w;
   }

   /** Everything the target frame says, as small as it can be read. */
   private static void full(GuiGraphics g, Font font, Track track, long now, boolean letters) {
      LivingEntity entity = track.entity;
      int w = fullWidth(font, entity), h = fullHeight(entity), posture = posture(entity), level = Mobs.level(entity);
      boolean staggered = posture >= Combat.STAGGERED;
      Rank rank = Rank.of(level);
      int right = w - 3;
      if (!letters) {
         glass(g, w, h, level > 0 ? rank.color : Ui.FRAME, staggered, track.hurt, now, true);
         g.fillGradient(2, 1, w - 1, 11, c(0x284FD8FF), 0x004FD8FF);
         if (level > 0) {
            badge(g, font, rank, right, 2, 11, false);
         }
         health(g, 5, 14, w - 8, 9, track);
         g.fill(5, 24, w - 3, 25, c(0xFF06101E));
         if (posture > 0) {
            g.fill(5, 24, 5 + Math.round((w - 8) * Math.min(100, posture) / 100.0F), 25, c(Ui.GOLD));
         }
         return;
      }
      if (level > 0) {
         right -= badge(g, font, rank, right, 2, 11, true) + 4;
         Component lv = Component.translatable("hud.solo_leveling.level", level);
         right -= font.width(lv);
         g.drawString(font, lv, right, 4, c(Ui.TEXT), true);
         right -= 5;
      }
      String name = entity.getDisplayName().getString();
      int room = right - 6;
      g.drawString(font, font.width(name) > room ? font.plainSubstrByWidth(name, room - font.width("..")) + ".." : name, 6, 4, c(staggered ? Ui.GOLD : Ui.BRIGHT), true);
      String numbers = CombatHud.amount(entity.getHealth()) + " / " + CombatHud.amount(entity.getMaxHealth());
      g.drawString(font, numbers, 5 + (w - 8 - font.width(numbers)) / 2, 15, c(0xFFFFFFFF), true);
      List<Affixes.Affix> affixes = Affixes.of(entity);
      int ax = 6;
      for (Affixes.Affix affix : affixes) {
         Component label = Component.translatable(affix.key());
         if (ax + font.width(label) > w - 3) {
            g.drawString(font, "..", ax, 27, c(Ui.DIM), true);
            break;
         }
         g.drawString(font, label, ax, 27, c(affix.color), true);
         ax += font.width(label) + 6;
      }
   }
}
