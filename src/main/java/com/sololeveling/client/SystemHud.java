package com.sololeveling.client;

import com.sololeveling.Mastery;
import com.sololeveling.Net;
import com.sololeveling.Passives;
import com.sololeveling.PlayerData;
import com.sololeveling.Rank;
import com.sololeveling.Skills;
import com.sololeveling.Sys;
import java.util.ArrayDeque;
import java.util.Deque;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/** The always-on part of the System: the level label in the top-left corner and the message box that slides in at the top. */
final class SystemHud {
   private static final long SLIDE_IN = 350L;
   private static final long STAY = 3800L;
   /** Typing: letters a second, and how long after the box starts sliding in the first letter shows. */
   private static final long TYPE_RATE = 60L;
   private static final long TYPE_START = 150L;
   // letters typed when the last tick sounded; where last frame's box ended (for the Well Fed label)
   private static int ticked;
   private static int boxRight;
   private static int boxBottom;
   private static int boxW;

   /** The width of the System box now on screen, 0 for none (the client test reads it). */
   static int boxWidth() {
      return boxRight == 0 ? 0 : boxW;
   }
   private static final long SLIDE_OUT = 300L;

   /** One System box: a heading, the message and a smaller line under it. */
   /** {@code countFrom} and {@code countTo}: a level-up box counts its level up between them (0, 0 for none). */
   record Message(Component heading, Component line, Component detail, SoundEvent sound, float pitch, int countFrom, int countTo) {
      Message(Component heading, Component line, Component detail, SoundEvent sound, float pitch) {
         this(heading, line, detail, sound, pitch, 0, 0);
      }
   }

   private static final Deque<Message> QUEUE = new ArrayDeque<>();
   private static Message current;
   private static long startedAt;
   private static int combo;
   private static long comboUntil;

   private SystemHud() {
   }

   static void push(Message message) {
      QUEUE.add(message);
   }

   /** True while a box is on screen or waiting. */
   static boolean busy() {
      return current != null || !QUEUE.isEmpty();
   }

   static void clear() {
      QUEUE.clear();
      current = null;
      combo = 0;
      CombatHud.clear();
   }

   /** The level a hunter had before reaching this one with so many stat points. */
   private static int from(int level, int points) {
      int from = level;
      while (from > 0 && points > 0) {
         points -= com.sololeveling.Sys.pointsFor(from--);
      }
      return from;
   }

   /** Turns the server's packet into a System box. */
   static void onMessage(Net.SystemMessage message) {
      Component key = SoloLevelingClient.STATUS.getTranslatedKeyMessage();
      switch (message.kind()) {
         case Net.SystemMessage.LEVEL_UP -> push(new Message(
            Component.translatable("system.solo_leveling.level_up.heading"),
            Component.translatable("system.solo_leveling.level_up", message.a()),
            Component.translatable("system.solo_leveling.level_up.detail", message.b(), key),
            SoundEvents.BEACON_POWER_SELECT, 1.35F, from(message.a(), message.b()), message.a()));
         case Net.SystemMessage.RANK_UP -> {
            Rank[] ranks = Rank.values();
            Rank rank = ranks[Math.clamp(message.a(), 0, ranks.length - 1)];
            MutableComponent letter = Component.literal(rank.name()).withColor(rank.color & 0xFFFFFF);
            Ceremony.start(Component.translatable("hud.solo_leveling.ceremony.rank"), Component.literal(rank.name()), rank.color, 4.0F);
            SystemSounds.play(SystemSounds.Cue.RANK_UP);
            push(new Message(
               Component.translatable("system.solo_leveling.rank_up.heading"),
               Component.translatable("system.solo_leveling.rank_up", letter),
               Component.translatable("system.solo_leveling.rank_up.detail"),
               null, 1.0F));
         }
         case Net.SystemMessage.MASTERY_UP -> {
            Mastery.Weapon[] weapons = Mastery.Weapon.values();
            Mastery.Weapon weapon = weapons[Math.clamp(message.a(), 0, weapons.length - 1)];
            push(new Message(
               Component.translatable("system.solo_leveling.mastery.heading"),
               Component.translatable("system.solo_leveling.mastery", Component.translatable(weapon.key()), message.b()),
               weapon == Mastery.Weapon.DUAL
                  ? Component.translatable("system.solo_leveling.mastery.detail.speed", StatusScreen.trim(message.b() * Mastery.DUAL_SPEED_PER_LEVEL * 100.0))
                  : Component.translatable("system.solo_leveling.mastery.detail", StatusScreen.trim(message.b() * Mastery.DAMAGE_PER_LEVEL * 100.0)),
               SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F));
         }
         case Net.SystemMessage.SKILL_NEW -> {
            Skills.Skill skill = Skills.Skill.values()[Math.clamp(message.a(), 0, Skills.Skill.values().length - 1)];
            push(new Message(
               Component.translatable("system.solo_leveling.skill_new.heading"),
               Component.translatable("system.solo_leveling.skill_new", Component.translatable(skill.key()).withColor(skill.color & 0xFFFFFF)),
               Component.translatable(skill.key() + ".desc"),
               SoundEvents.BEACON_ACTIVATE, 1.5F));
         }
         case Net.SystemMessage.SKILL_UP -> {
            Skills.Skill skill = Skills.Skill.values()[Math.clamp(message.a(), 0, Skills.Skill.values().length - 1)];
            push(new Message(
               Component.translatable("system.solo_leveling.skill_up.heading"),
               Component.translatable("system.solo_leveling.skill_up", Component.translatable(skill.key()).withColor(skill.color & 0xFFFFFF), message.b()),
               Component.translatable(message.b() >= Skills.USE_CAP && message.b() < Skills.MAX_LEVEL ? "system.solo_leveling.skill_up.rune" : "system.solo_leveling.skill_up.detail"),
               SoundEvents.AMETHYST_BLOCK_CHIME, 1.2F));
         }
         case Net.SystemMessage.PASSIVE_UP -> {
            Passives.Passive passive = Passives.Passive.values()[Math.clamp(message.a(), 0, Passives.Passive.values().length - 1)];
            push(new Message(
               Component.translatable("system.solo_leveling.passive.heading"),
               Component.translatable("system.solo_leveling.passive", Component.translatable(passive.key()), message.b()),
               Component.translatable(passive.key() + ".desc"),
               SoundEvents.BEACON_POWER_SELECT, 0.9F));
         }
         case Net.SystemMessage.TREE_POINT -> push(new Message(
            Component.translatable("system.solo_leveling.tree_point.heading"),
            Component.translatable("system.solo_leveling.tree_point", Component.translatable("system.solo_leveling.tree_point.tree." + Math.clamp(message.a(), 0, 2))),
            Component.translatable("system.solo_leveling.tree_point.detail", message.b()),
            SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F));
         case Net.SystemMessage.RUNE -> push(new Message(
            Component.translatable("system.solo_leveling.rune.heading"),
            Component.translatable("system.solo_leveling.rune", message.a()),
            Component.translatable("system.solo_leveling.rune.detail", key),
            SoundEvents.AMETHYST_BLOCK_CHIME, 0.8F));
         case Net.SystemMessage.QUEST_NEW -> push(new Message(
            Component.translatable("system.solo_leveling.quest.heading"),
            Component.translatable("system.solo_leveling.quest_new"),
            Component.translatable("system.solo_leveling.quest_new.detail", key),
            SoundEvents.BEACON_POWER_SELECT, 1.3F));
         case Net.SystemMessage.QUEST_TASK -> {
            com.sololeveling.Quests.Task task = com.sololeveling.Quests.Task.values()[Math.clamp(message.a(), 0, 2)];
            push(new Message(
               Component.translatable("system.solo_leveling.quest.heading"),
               Component.translatable("system.solo_leveling.quest_task", Component.translatable(task.key() + ".name")),
               Component.translatable("system.solo_leveling.quest_task.detail"),
               SoundEvents.AMETHYST_BLOCK_CHIME, 1.4F));
         }
         case Net.SystemMessage.GRADED_DROP -> {
            Rank grade = Rank.values()[Math.clamp(message.a(), 0, Rank.values().length - 1)];
            net.minecraft.world.item.Item item = net.minecraft.core.registries.BuiltInRegistries.ITEM.byId(message.b());
            push(new Message(
               Component.translatable("system.solo_leveling.graded.heading", grade.name()),
               Component.translatable("system.solo_leveling.graded", Component.literal(grade.name()).withColor(grade.color & 0xFFFFFF), item.getDescription()),
               Component.translatable("system.solo_leveling.graded.detail"),
               SoundEvents.PLAYER_LEVELUP, 1.2F));
         }
         case Net.SystemMessage.QUEST_DONE -> push(new Message(
            Component.translatable("system.solo_leveling.quest.heading"),
            Component.translatable("system.solo_leveling.quest_done"),
            Component.translatable("system.solo_leveling.quest_done.detail", key),
            SoundEvents.PLAYER_LEVELUP, 1.3F));
         case Net.SystemMessage.QUEST_CLAIMED -> push(new Message(
            Component.translatable("system.solo_leveling.quest_claimed.heading"),
            Component.translatable("system.solo_leveling.quest_claimed", message.a(), message.b()),
            Component.translatable("system.solo_leveling.quest_claimed.detail"),
            SoundEvents.PLAYER_LEVELUP, 0.9F));
         case Net.SystemMessage.JOB_OPEN -> push(new Message(
            Component.translatable("system.solo_leveling.job.heading"),
            Component.translatable("system.solo_leveling.job_open"),
            Component.translatable("system.solo_leveling.job_open.detail", key),
            SoundEvents.BEACON_ACTIVATE, 0.9F));
         case Net.SystemMessage.JOB_TRIAL -> {
            com.sololeveling.Jobs.Job job = com.sololeveling.Jobs.Job.values()[Math.clamp(message.a(), 0, 6)];
            push(new Message(
               Component.translatable("system.solo_leveling.job.heading"),
               Component.translatable("system.solo_leveling.job_trial", Component.translatable(job.key()).withColor(job.color & 0xFFFFFF)),
               Component.translatable("system.solo_leveling.job_trial.detail", com.sololeveling.Jobs.TRIAL_KILLS, com.sololeveling.Jobs.TRIAL_ELITES),
               SoundEvents.BEACON_POWER_SELECT, 0.8F));
         }
         case Net.SystemMessage.JOB -> {
            com.sololeveling.Jobs.Job job = com.sololeveling.Jobs.Job.values()[Math.clamp(message.a(), 0, 6)];
            Ceremony.start(Component.translatable("hud.solo_leveling.ceremony.job"), Component.translatable(job.key()), job.color, 2.5F);
            SystemSounds.play(SystemSounds.Cue.JOB);
            push(new Message(
               Component.translatable("system.solo_leveling.job.heading"),
               Component.translatable("system.solo_leveling.job", Component.translatable(job.key()).withColor(job.color & 0xFFFFFF)),
               Component.translatable(job.key() + ".desc"),
               null, 1.0F));
         }
         case Net.SystemMessage.PARRY -> {
            CombatHud.flash("hud.solo_leveling.parry", Ui.BRIGHT);
            CombatFx.shake(0.6F);
         }
         case Net.SystemMessage.SHAKE -> CombatFx.shake(message.a() / 10.0F);
         case Net.SystemMessage.STAGGER -> {
            CombatHud.flash("hud.solo_leveling.stagger", Ui.GOLD);
            CombatFx.shake(1.0F);
         }
         case Net.SystemMessage.TRIAL_OPEN -> {
            Rank rank = Rank.values()[Math.clamp(message.a(), 0, Rank.values().length - 1)];
            push(new Message(
               Component.translatable("system.solo_leveling.trial.heading"),
               Component.translatable("system.solo_leveling.trial_open", Component.literal(rank.name()).withColor(rank.color & 0xFFFFFF)),
               Component.translatable("system.solo_leveling.trial_open.detail", key),
               SoundEvents.BEACON_ACTIVATE, 0.8F));
         }
         case Net.SystemMessage.TRIAL_WAVE -> push(new Message(
            Component.translatable("system.solo_leveling.trial.heading"),
            Component.translatable("system.solo_leveling.trial_wave", message.a(), com.sololeveling.Trials.WAVES),
            Component.translatable(message.a() >= com.sololeveling.Trials.WAVES ? "system.solo_leveling.trial_wave.last" : "system.solo_leveling.trial_wave.detail"),
            SoundEvents.BEACON_POWER_SELECT, 0.7F));
         case Net.SystemMessage.TRIAL_FAILED -> push(new Message(
            Component.translatable("system.solo_leveling.trial.heading"),
            Component.translatable("system.solo_leveling.trial_failed"),
            Component.translatable("system.solo_leveling.trial_failed.detail", message.b()),
            SoundEvents.BEACON_DEACTIVATE, 0.7F));
         case Net.SystemMessage.TRIAL_REFUSED -> push(new Message(
            Component.translatable("system.solo_leveling.trial.heading"),
            Component.translatable("system.solo_leveling.trial_refused"),
            message.a() == 3 ? Component.translatable("system.solo_leveling.trial_refused.boss.any")
               : message.a() == 2 ? Component.translatable("system.solo_leveling.trial_refused.boss", com.sololeveling.Rank.values()[Math.clamp(message.b(), 0, com.sololeveling.Rank.values().length - 1)].name())
               : Component.translatable(message.a() == 0 ? "system.solo_leveling.trial_refused.peaceful" : "system.solo_leveling.trial_refused.wait", message.b()),
            SoundEvents.BEACON_DEACTIVATE, 0.9F));
         case Net.SystemMessage.GUIDE_NEW -> {
            com.sololeveling.Guide.Step step = com.sololeveling.Guide.Step.at(message.a());
            if (step != null) {
               push(new Message(
                  Component.translatable("system.solo_leveling.guide.heading"),
                  Component.translatable("system.solo_leveling.guide_new", Component.translatable(step.key()).withColor(0xFFD27A)),
                  Component.translatable(step.key() + ".hint"),
                  SoundEvents.BEACON_POWER_SELECT, 0.8F));
            }
         }
         case Net.SystemMessage.GUIDE_DONE -> {
            com.sololeveling.Guide.Step step = com.sololeveling.Guide.Step.at(message.a());
            if (step != null) {
               push(new Message(
                  Component.translatable("system.solo_leveling.guide_done.heading"),
                  Component.translatable("system.solo_leveling.guide_done", Component.translatable(step.key()).withColor(0xFFD27A)),
                  Component.translatable("system.solo_leveling.guide_done.detail", message.b()),
                  SoundEvents.PLAYER_LEVELUP, 1.4F));
            }
         }
         case Net.SystemMessage.FOG_WARN -> push(new Message(
            Component.translatable("system.solo_leveling.fog.heading"),
            Component.translatable("system.solo_leveling.fog_warn"),
            Component.translatable("system.solo_leveling.fog_warn.detail", message.a(), message.b()),
            SoundEvents.BEACON_DEACTIVATE, 0.7F));
         case Net.SystemMessage.FOG_THROWN -> push(new Message(
            Component.translatable("system.solo_leveling.fog.heading"),
            Component.translatable("system.solo_leveling.fog_thrown"),
            Component.translatable("system.solo_leveling.fog_thrown.detail"),
            SoundEvents.BEACON_DEACTIVATE, 0.6F));
         case Net.SystemMessage.FOG_PEARL -> push(new Message(
            Component.translatable("system.solo_leveling.fog.heading"),
            Component.translatable("system.solo_leveling.fog_pearl"),
            Component.translatable("system.solo_leveling.fog_pearl.detail"),
            SoundEvents.BEACON_DEACTIVATE, 0.8F));
         case Net.SystemMessage.MISTWARD -> push(new Message(
            Component.translatable("system.solo_leveling.mistward.heading"),
            Component.translatable("system.solo_leveling.mistward", Component.translatable("skill.solo_leveling.mistward").withColor(0x9FE8FF)),
            Component.translatable("system.solo_leveling.mistward.detail"),
            SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F));
         case Net.SystemMessage.SPIRE_DONE -> push(new Message(
            Component.translatable("system.solo_leveling.spire_done.heading"),
            Component.translatable("system.solo_leveling.spire_done"),
            Component.translatable("system.solo_leveling.spire_done.detail", message.a()),
            SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0.8F));
         case Net.SystemMessage.CAMP_SECURED -> push(new Message(
            Component.translatable("system.solo_leveling.camp.heading"),
            Component.translatable("system.solo_leveling.camp"),
            Component.translatable("system.solo_leveling.camp.detail"),
            SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F));
         case com.sololeveling.ValleyRoads.MESSAGE -> push(new Message(
            Component.translatable("system.solo_leveling.road.heading"),
            Component.translatable("system.solo_leveling.road", Component.translatable(com.sololeveling.ValleyRoads.key(message.a()))),
            Component.translatable("system.solo_leveling.road.detail"),
            SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1.0F));
         case Net.SystemMessage.REALM_SEALED -> {
            String realm = message.a() == 2 ? "deeper_dark" : message.a() == 1 ? "end" : "nether";
            push(new Message(
               Component.translatable("system.solo_leveling.realm.heading"),
               Component.translatable("system.solo_leveling.realm." + realm),
               Component.translatable("system.solo_leveling.realm.detail", message.b(), Sys.data(Minecraft.getInstance().player).level),
               SoundEvents.BEACON_DEACTIVATE, 0.6F));
         }
         case Net.SystemMessage.COMBO -> {
            combo = message.a();
            comboUntil = System.currentTimeMillis() + message.b() * 50L;
         }
         case Net.SystemMessage.MIGRATED -> push(new Message(
            Component.translatable("system.solo_leveling.migrated.heading"),
            Component.translatable("system.solo_leveling.migrated", message.a()),
            Component.translatable("system.solo_leveling.migrated.detail", message.b(), key),
            SoundEvents.BEACON_ACTIVATE, 1.2F));
         default -> {
         }
      }
   }

   /** When the HUD last drew, for holding a System box while a window covers it. */
   private static long lastFrame;

   static void render(GuiGraphics g, DeltaTracker delta) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || mc.options.hideGui) {
         return;
      }
      // A window or container covers the HUD (chat does not): trackers, party frames, the level box, the skill bar and
      // System boxes drew underneath and showed through the panels at GUI scale 3 (QC 2026-12-21). They wait instead;
      // a box that was showing keeps its remaining time.
      long frame = System.currentTimeMillis();
      boolean covered = mc.screen != null && !(mc.screen instanceof net.minecraft.client.gui.screens.ChatScreen);
      if (covered) {
         if (current != null && lastFrame > 0L) {
            startedAt += frame - lastFrame;
         }
         lastFrame = frame;
         Ceremony.render(g, mc);
         WindowFx.renderFold(g);
         return;
      }
      lastFrame = frame;
      if (!mc.gui.getDebugOverlay().showDebugScreen()) {
         label(g, mc);
      }
      combo(g, mc);
      SkillBar.render(g, mc);
      CombatHud.render(g, mc, current != null || !QUEUE.isEmpty());
      Ceremony.render(g, mc);
      WindowFx.renderFold(g);
      LoreHud.render(g, mc);
      messages(g, mc);
   }

   /** The running combo, to the right of the crosshair; it fades as its time runs out. */
   private static void combo(GuiGraphics g, Minecraft mc) {
      long left = comboUntil - System.currentTimeMillis();
      if (combo < 2 || left <= 0L || mc.screen != null) {
         return;
      }
      int alpha = (int)Math.clamp(left * 255L / 600L, 24L, 255L);
      int x = g.guiWidth() / 2 + 16;
      int y = g.guiHeight() / 2 - 9;
      Component count = Component.literal("x" + combo);
      Ui.textScaled(g, mc.font, count, x + mc.font.width(count) * 0.75F, y, 1.5F, Ui.alpha(combo >= 5 ? Ui.GOLD : Ui.BRIGHT, alpha), true);
      g.drawString(mc.font, Component.translatable("hud.solo_leveling.combo"), x, y + 14, Ui.alpha(Ui.TEXT, alpha), true);
   }

   /** Rows of effect icons Minecraft draws in the top right: one for good effects, one for bad, each only when shown. */
   static int effectRows(Minecraft mc) {
      boolean good = false;
      boolean bad = false;
      for (var effect : mc.player.getActiveEffects()) {
         if (!effect.showIcon()) {
            continue;
         }
         if (effect.getEffect().value().isBeneficial()) {
            good = true;
         } else {
            bad = true;
         }
      }
      // Minecraft always draws harmful effects on the second row, even with no good effect above them
      return bad ? 2 : good ? 1 : 0;
   }

   /** "Lv. 12 [E]", the points waiting to be spent, and a thin XP bar under them. */
   private static void label(GuiGraphics g, Minecraft mc) {
      Font font = mc.font;
      PlayerData data = Sys.data(mc.player);
      Rank rank = Sys.rank(data);
      Component level = Component.translatable("hud.solo_leveling.level", data.level);
      Component letter = Component.literal(rank.name());
      Component points = data.points > 0 ? Component.literal("+" + data.points) : null;
      int levelW = font.width(level);
      int badgeW = font.width(letter) + 6;
      int w = 7 + levelW + 5 + badgeW + (points == null ? 0 : 5 + font.width(points)) + 5;
      int h = 18;
      // top right (owner, 2026-12-19: the top left is Xaero's minimap), below the effect icons while there are any
      int x = g.guiWidth() - 6 - w;
      int y = 6 + effectRows(mc) * 26;
      g.fillGradient(x, y, x + w, y + h, 0xB00A1C36, 0xB0030A16);
      g.renderOutline(x, y, w, h, 0x802FA8E0);
      g.fill(x, y, x + 2, y + h, Ui.CYAN);
      int tx = x + 7;
      g.drawString(font, level, tx, y + 4, Ui.TEXT, true);
      tx += levelW + 5;
      // rank badge: the letter in its colour inside a thin frame of the same colour
      g.fill(tx, y + 2, tx + badgeW, y + 13, Ui.alpha(rank.color, 0x30));
      g.renderOutline(tx, y + 2, badgeW, 11, Ui.alpha(rank.color, 0xC0));
      g.drawString(font, letter, tx + 3, y + 4, rank.color, false);
      tx += badgeW + 5;
      if (points != null) {
         g.drawString(font, points, tx, y + 4, Ui.CYAN, true);
      }
      float fraction = data.level >= Sys.MAX_LEVEL ? 1.0F : (float)data.xp / Sys.xpForLevel(data.level);
      int bx = x + 4;
      int bw = w - 6;
      g.fill(bx, y + h - 3, bx + bw, y + h - 1, 0xFF06101E);
      int filled = Math.round(bw * Math.clamp(fraction, 0.0F, 1.0F));
      if (filled > 0) {
         g.fill(bx, y + h - 3, bx + filled, y + h - 1, Ui.CYAN);
      }
      // Well Fed: the XP bonus and how long it has left, beside the label
      long now = mc.level.getGameTime();
      int fed = com.sololeveling.Meals.fed(data, now);
      if (fed > 0) {
         long left = (data.time("fed.until") - now) / 20L;
         Component line = Component.translatable("hud.solo_leveling.fed", Math.round(com.sololeveling.Meals.bonus(fed) * 100.0F),
            left / 60L + ":" + String.format(java.util.Locale.ROOT, "%02d", left % 60L));
         int lineX = x - 6 - font.width(line);
         int lineY = y + 5;
         // a System box or a boss bar reaching across it: the label steps down under the level box instead
         boolean bossAcross = CombatHud.topOffset() > 0 && g.guiWidth() / 2 + 112 > lineX - 4;
         if (boxRight > lineX - 4 && boxBottom > y || bossAcross) {
            lineX = x + w - font.width(line);
            lineY = y + h + 3;
         }
         g.drawString(font, line, lineX, lineY, fed >= 2 ? Ui.GOLD : 0xFF9CF27A, true);
      }
   }

   /** How long a box holds once in: the usual time, plus the time its text takes to type. */
   private static long stay(Message m) {
      return STAY + (length(m.heading()) + length(m.line()) + length(m.detail())) * 1000L / TYPE_RATE;
   }

   private static int length(Component text) {
      return text.getString().length();
   }

   /** The first {@code count} letters of a line, its colours kept. */
   private static net.minecraft.util.FormattedCharSequence typed(Component text, int count) {
      return typed(text.getVisualOrderText(), count);
   }

   /** The widest a System box's text may be before it wraps (GUI px). */
   static final int MAX_TEXT = 280;

   private static int length(net.minecraft.util.FormattedCharSequence row) {
      int[] n = {0};
      row.accept((index, style, codePoint) -> {
         n[0]++;
         return true;
      });
      return n[0];
   }

   private static net.minecraft.util.FormattedCharSequence typed(net.minecraft.util.FormattedCharSequence all, int count) {
      if (count <= 0) {
         return net.minecraft.util.FormattedCharSequence.EMPTY;
      }
      return sink -> {
         int[] seen = {0};
         return all.accept((index, style, codePoint) -> seen[0]++ < count && sink.accept(index, style, codePoint));
      };
   }

   private static void messages(GuiGraphics g, Minecraft mc) {
      long now = System.currentTimeMillis();
      if (current != null && now - startedAt >= SLIDE_IN + stay(current) + SLIDE_OUT) {
         current = null;
      }
      if (current == null) {
         current = QUEUE.poll();
         if (current == null) {
            boxRight = 0;
            return;
         }
         startedAt = now;
         SystemSounds.play(current.countTo() > 0 ? SystemSounds.Cue.LEVEL_UP : SystemSounds.forSound(current.sound(), current.pitch()));
         ticked = 0;
      }
      long t = now - startedAt;
      Font font = mc.font;
      Message m = current;
      int icon = 24;
      // a long line wraps to a second row instead of spreading the box over the trackers (QC 2026-12-21)
      int textW = Math.min(MAX_TEXT, Math.max(font.width(m.heading()), Math.max(font.width(m.line()), font.width(m.detail()))));
      int w = Math.max(190, 8 + icon + 8 + textW + 10);
      int lineRows = Math.clamp(font.split(m.line(), MAX_TEXT).size(), 1, 2);
      int detailRows = Math.clamp(font.split(m.detail(), MAX_TEXT).size(), 1, 2);
      int h = 40 + 11 * (lineRows + detailRows - 2);
      int x = (g.guiWidth() - w) / 2;
      int restY = 10 + CombatHud.topOffset();
      int hiddenY = -h - 6;
      float shown;
      if (t < SLIDE_IN) {
         float p = 1.0F - (float)t / SLIDE_IN;
         shown = 1.0F - p * p * p;
      } else if (t < SLIDE_IN + stay(m)) {
         shown = 1.0F;
      } else {
         float p = (float)(t - SLIDE_IN - stay(m)) / SLIDE_OUT;
         shown = 1.0F - p * p;
      }
      int y = hiddenY + Math.round((restY - hiddenY) * shown);

      Ui.panel(g, x, y, w, h);
      // the emblem: a framed square with an exclamation mark
      int ix = x + 8;
      int iy = y + 8;
      g.fill(ix, iy, ix + icon, iy + icon, 0x304FD8FF);
      g.renderOutline(ix, iy, icon, icon, Ui.CYAN);
      g.fill(ix + 11, iy + 5, ix + 13, iy + 15, Ui.BRIGHT);
      g.fill(ix + 11, iy + 17, ix + 13, iy + 19, Ui.BRIGHT);
      int tx = ix + icon + 8;
      // the text types itself out, a soft tick every few letters
      int typed = (int)Math.max(0L, (t - TYPE_START) * TYPE_RATE / 1000L);
      int headLen = length(m.heading());
      g.drawString(font, typed(m.heading(), typed), tx, y + 5, Ui.CYAN, false);
      if (typed / 3 > ticked && typed < length(m.heading()) + length(m.line()) + length(m.detail())) {
         ticked = typed / 3;
         SystemSounds.play(SystemSounds.Cue.TICK);
      }
      Component line = m.line();
      if (m.countTo() > 0 && m.countTo() - m.countFrom() > 1) {
         // several levels at once: the number counts up from the old level to the new
         float p = Math.clamp((t - SLIDE_IN) / 700.0F, 0.0F, 1.0F);
         line = Component.translatable("system.solo_leveling.level_up", m.countFrom() + Math.round((m.countTo() - m.countFrom()) * (1.0F - (1.0F - p) * (1.0F - p))));
      }
      int ry = y + 16;
      int before = headLen;
      var rows = font.split(line, MAX_TEXT);
      for (int i = 0; i < Math.min(lineRows, rows.size()); i++) {
         g.drawString(font, typed(rows.get(i), typed - before), tx, ry, Ui.TEXT, false);
         before += length(rows.get(i));
         ry += 11;
      }
      ry = y + 16 + 11 * lineRows;
      before = headLen + length(m.line());
      rows = font.split(m.detail(), MAX_TEXT);
      for (int i = 0; i < Math.min(detailRows, rows.size()); i++) {
         g.drawString(font, typed(rows.get(i), typed - before), tx, ry, Ui.DIM, false);
         before += length(rows.get(i));
         ry += 11;
      }
      boxRight = x + w;
      boxW = w;
      boxBottom = y + h;
      // time left, as a line along the bottom edge
      float left = 1.0F - Math.clamp((float)(t - SLIDE_IN) / stay(m), 0.0F, 1.0F);
      int lw = Math.round((w - 2) * left);
      if (lw > 0) {
         g.fill(x + 1, y + h - 2, x + 1 + lw, y + h - 1, Ui.alpha(Ui.BRIGHT, 0xC0));
      }
   }
}
