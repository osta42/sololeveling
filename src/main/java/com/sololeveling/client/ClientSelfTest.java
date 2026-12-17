package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.Net;
import com.sololeveling.PlayerData;
import com.sololeveling.Rank;
import com.sololeveling.SoloLeveling;
import com.sololeveling.Stat;
import com.sololeveling.Sys;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.LevelLoadingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;
import net.neoforged.neoforge.client.gui.LoadingErrorScreen;
import org.slf4j.Logger;

/**
 * The client smoke test (gradle --offline runSelftestClient). It creates a flat world, levels the player up on the
 * server, and photographs the HUD with a System message and the status window at GUI scale 2 and 3 into
 * run/client/screenshots. Along the way it checks the data sync, the + button and the lang file. Then it quits.
 */
public class ClientSelfTest {
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[solo_leveling clienttest] ";
   private static final String WORLD = "sl-clienttest";
   private static final String[] KEYS = {
      "key.category.solo_leveling.system", "key.solo_leveling.status", "gui.solo_leveling.status", "gui.solo_leveling.name", "gui.solo_leveling.rank",
      "gui.solo_leveling.rank.value", "gui.solo_leveling.job", "gui.solo_leveling.title", "gui.solo_leveling.none", "gui.solo_leveling.level",
      "gui.solo_leveling.hp", "gui.solo_leveling.mp", "gui.solo_leveling.xp", "gui.solo_leveling.max", "gui.solo_leveling.cost", "gui.solo_leveling.points",
      "gui.solo_leveling.hint", "hud.solo_leveling.level", "system.solo_leveling.level_up.heading", "system.solo_leveling.level_up",
      "system.solo_leveling.level_up.detail", "system.solo_leveling.rank_up.heading", "system.solo_leveling.rank_up", "system.solo_leveling.rank_up.detail",
      "system.solo_leveling.migrated.heading", "system.solo_leveling.migrated", "system.solo_leveling.migrated.detail", "command.solo_leveling.level",
      "command.solo_leveling.xp", "command.solo_leveling.respec", "hud.solo_leveling.combo", "gui.solo_leveling.mastery.damage",
      "gui.solo_leveling.mastery.speed", "gui.solo_leveling.mastery.hint", "gui.solo_leveling.mastery.hint2", "system.solo_leveling.mastery.heading",
      "system.solo_leveling.mastery", "system.solo_leveling.mastery.detail", "system.solo_leveling.mastery.detail.speed", "key.solo_leveling.skill_1", "key.solo_leveling.skill_4",
      "item.solo_leveling.skill_rune", "gui.solo_leveling.skill.locked", "gui.solo_leveling.skill.cost", "gui.solo_leveling.skill.uses",
      "gui.solo_leveling.skill.needs_rune", "gui.solo_leveling.skill.hint", "gui.solo_leveling.passives", "gui.solo_leveling.runes",
      "system.solo_leveling.skill_new.heading", "system.solo_leveling.skill_new", "system.solo_leveling.skill_up.heading", "system.solo_leveling.skill_up",
      "system.solo_leveling.skill_up.detail", "system.solo_leveling.skill_up.rune", "system.solo_leveling.passive.heading", "system.solo_leveling.passive",
      "system.solo_leveling.rune.heading", "system.solo_leveling.rune", "system.solo_leveling.rune.detail",
      "command.solo_leveling.job", "item.solo_leveling.reward_box", "gui.solo_leveling.page.quests", "gui.solo_leveling.tab.quests", "gui.solo_leveling.page.job", "gui.solo_leveling.tab.job", "gui.solo_leveling.quest.daily", "gui.solo_leveling.quest.resets", "gui.solo_leveling.quest.reward", "gui.solo_leveling.quest.reward.points", "gui.solo_leveling.quest.reward.xp", "gui.solo_leveling.quest.reward.heal", "gui.solo_leveling.quest.reward.box", "gui.solo_leveling.quest.claim", "gui.solo_leveling.quest.claimed", "gui.solo_leveling.quest.unfinished", "gui.solo_leveling.quest.streak", "gui.solo_leveling.quest.hint", "gui.solo_leveling.job.yours", "gui.solo_leveling.job.trial", "gui.solo_leveling.job.kills", "gui.solo_leveling.job.elites", "gui.solo_leveling.job.trial.hint", "gui.solo_leveling.job.permanent", "gui.solo_leveling.job.locked", "gui.solo_leveling.job.choose", "gui.solo_leveling.job.begin", "gui.solo_leveling.job.hint", "system.solo_leveling.quest.heading", "system.solo_leveling.quest_new", "system.solo_leveling.quest_new.detail", "system.solo_leveling.quest_task", "system.solo_leveling.quest_task.detail", "system.solo_leveling.quest_done", "system.solo_leveling.quest_done.detail", "system.solo_leveling.quest_claimed.heading", "system.solo_leveling.quest_claimed", "system.solo_leveling.quest_claimed.detail", "system.solo_leveling.job.heading", "system.solo_leveling.job_open", "system.solo_leveling.job_open.detail", "system.solo_leveling.job_trial", "system.solo_leveling.job_trial.detail", "system.solo_leveling.job", "key.solo_leveling.dodge", "key.solo_leveling.parry", "entity.solo_leveling.champion", "hud.solo_leveling.staggered", "hud.solo_leveling.parry", "hud.solo_leveling.stagger", "hud.solo_leveling.trial", "hud.solo_leveling.trial.wave", "gui.solo_leveling.trial.begin", "gui.solo_leveling.trial.running", "system.solo_leveling.trial.heading", "system.solo_leveling.trial_open", "system.solo_leveling.trial_open.detail", "system.solo_leveling.trial_wave", "system.solo_leveling.trial_wave.detail", "system.solo_leveling.trial_wave.last", "system.solo_leveling.trial_failed", "system.solo_leveling.trial_failed.detail", "system.solo_leveling.trial_refused", "system.solo_leveling.trial_refused.peaceful", "system.solo_leveling.trial_refused.wait"};

   private int titleTicks;
   private boolean worldStarted;
   private boolean done;
   private int waitTicks;
   private int worldTicks;
   /** Ticks the world has been on screen (no loading screen over it). */
   private int viewTicks;
   /** Ticks since the test proper began. */
   private int t;
   private int oldScale;
   private int demoMob;
   private int pass;
   private int fail;

   private void check(String what, boolean ok, Object detail) {
      if (ok) {
         this.pass++;
         LOG.info(P + "PASS {} ({})", what, detail);
      } else {
         this.fail++;
         LOG.error(P + "FAIL {} ({})", what, detail);
      }
   }

   @SubscribeEvent
   public void onTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      Screen screen = mc.screen;
      if (screen instanceof LoadingErrorScreen) {
         screen.onClose();
         return;
      }
      if (!this.worldStarted) {
         if (screen instanceof TitleScreen && ++this.titleTicks == 40) {
            LOG.info(P + "reached the title screen; creating a world");
            this.worldStarted = true;
            mc.options.pauseOnLostFocus = false;
            // big enough for GUI scale 3
            mc.getWindow().setWindowed(1600, 900);
            this.startWorld(mc);
         }
         return;
      }
      if (this.done) {
         return;
      }
      if (mc.level == null || mc.player == null || mc.getSingleplayerServer() == null) {
         if (++this.waitTicks > 20 * 240) {
            this.check("the test world loads", false, "timed out");
            this.finish(mc);
         }
         return;
      }
      this.worldTicks++;
      if (this.t == 0 && (this.worldTicks < 100 || mc.screen instanceof LevelLoadingScreen || ++this.viewTicks < 60)) {
         if (this.worldTicks > 2400) {
            this.check("the loading screen closes", false, mc.screen);
            this.finish(mc);
         }
         return;
      }
      try {
         this.step(mc, ++this.t);
      } catch (Throwable e) {
         this.fail++;
         LOG.error(P + "FAIL step " + this.t + " threw", e);
         this.finish(mc);
      }
   }

   private int spireX;
   private int spireY;
   private int spireZ;

   private void step(Minecraft mc, int t) {
      MinecraftServer server = mc.getSingleplayerServer();
      PlayerData data = Sys.data(mc.player);
      switch (t) {
         case 1 -> {
            this.check("the test world loads", true, mc.level.dimension().location());
            for (String key : KEYS) {
               this.check("lang has " + key, Language.getInstance().has(key), "");
            }
            for (StatusScreen.Page page : StatusScreen.Page.values()) {
               String name = page.name().toLowerCase(java.util.Locale.ROOT);
               this.check("lang has the " + name + " page", Language.getInstance().has("gui.solo_leveling.tab." + name) && Language.getInstance().has("gui.solo_leveling.page." + name), "");
            }
            for (com.sololeveling.Mastery.Weapon weapon : com.sololeveling.Mastery.Weapon.values()) {
               this.check("lang has " + weapon.key(), Language.getInstance().has(weapon.key()), "");
            }
            for (com.sololeveling.Skills.Skill skill : com.sololeveling.Skills.Skill.values()) {
               this.check("lang has " + skill.key(), Language.getInstance().has(skill.key()) && Language.getInstance().has(skill.key() + ".desc"), "");
               int width = mc.font.width(net.minecraft.network.chat.Component.translatable(skill.key() + ".desc"));
               this.check(skill.key() + ".desc fits the window", width <= StatusScreen.W - 24, width);
            }
            for (com.sololeveling.Jobs.Job job : com.sololeveling.Jobs.Job.values()) {
               this.check("lang has " + job.key(), Language.getInstance().has(job.key()), "");
               if (job != com.sololeveling.Jobs.Job.NONE) {
                  int width = mc.font.width(net.minecraft.network.chat.Component.translatable(job.key() + ".desc"));
                  this.check(job.key() + ".desc fits the window", Language.getInstance().has("title.solo_leveling." + job.id()) && width <= StatusScreen.W - 32, width);
               }
            }
            for (com.sololeveling.Quests.Task task : com.sololeveling.Quests.Task.values()) {
               this.check("lang has " + task.key(), Language.getInstance().has(task.key()) && Language.getInstance().has(task.key() + ".name"), "");
            }
            for (String key : new String[] {"gui.solo_leveling.quest.hint", "gui.solo_leveling.job.hint", "gui.solo_leveling.job.trial.hint", "gui.solo_leveling.party.hint",
               "gui.solo_leveling.party.hint2", "gui.solo_leveling.party.share", "gui.solo_leveling.party.fighting", "gui.solo_leveling.party.near.none", "gui.solo_leveling.raids.above",
               "gui.solo_leveling.raids.rule", "gui.solo_leveling.raids.log.none2", "gui.solo_leveling.raids.total"}) {
               int width = mc.font.width(net.minecraft.network.chat.Component.translatable(key, "25", "2"));
               this.check(key + " fits the window", Language.getInstance().has(key) && width <= StatusScreen.W - 24, width);
            }
            for (com.sololeveling.Passives.Passive passive : com.sololeveling.Passives.Passive.values()) {
               this.check("lang has " + passive.key(), Language.getInstance().has(passive.key()) && Language.getInstance().has(passive.key() + ".desc"), "");
               int width = mc.font.width(net.minecraft.network.chat.Component.translatable(passive.key() + ".desc"));
               this.check(passive.key() + ".desc fits the window", width <= StatusScreen.W - 24, width);
            }
            this.check("the hint fits the window", mc.font.width(net.minecraft.network.chat.Component.translatable("gui.solo_leveling.skill.hint")) <= StatusScreen.W - 24, "");
            for (Stat stat : Stat.values()) {
               this.check("lang has " + stat.key(), Language.getInstance().has(stat.key()) && Language.getInstance().has(stat.key() + ".desc"), "");
               int width = mc.font.width(net.minecraft.network.chat.Component.translatable(stat.key() + ".desc"));
               this.check(stat.key() + ".desc fits the window", width <= StatusScreen.W - 24, width);
            }
            this.oldScale = mc.options.guiScale().get();
            this.scale(mc, 2);
            // level 24 with some stats, then enough XP for level 25: a level-up and the rank-up to C
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               net.minecraft.nbt.CompoundTag beatenBosses = new net.minecraft.nbt.CompoundTag();
               beatenBosses.putInt("minecraft:zombie", 3);
               beatenBosses.putInt("minecraft:blaze", 1);
               beatenBosses.putInt("minecraft:warden", 1);
               com.sololeveling.Sys.data(player).extra.put("bosses", beatenBosses);
               Sys.setLevel(player, 24);
               Sys.allocate(player, Stat.STRENGTH, 12);
               Sys.allocate(player, Stat.VITALITY, 8);
               Sys.allocate(player, Stat.AGILITY, 17);
               Sys.allocate(player, Stat.INTELLIGENCE, 5);
               Sys.addXp(player, Sys.xpForLevel(24) + 900L);
               PlayerData d = Sys.data(player);
               d.mana = Sys.maxMana(d) * 0.35F;
               player.setHealth(player.getMaxHealth() * 0.7F);
               player.syncData(SoloLeveling.DATA);
            });
         }
         case 30 -> {
            this.check("the client got level 25", data.level == 25, data.level);
            this.check("the client got the XP", data.xp == 900L, data.xp);
            this.check("the client got the stat ranks", data.rank(Stat.AGILITY) == 17 && data.rank(Stat.STRENGTH) == 12, data.rank(Stat.AGILITY));
            this.check("the client got the points", data.points == 25 * 5 - 44, data.points);
            this.check("a System message is showing", SystemHud.busy(), "");
            shoot(mc, "sl-hud-scale2.png");
         }
         case 35 -> mc.setScreen(new StatusScreen());
         case 50 -> {
            this.check("the status window is open", mc.screen instanceof StatusScreen, mc.screen);
            this.check("the status window does not pause the game", !mc.isPaused(), "");
            this.check("GUI scale 2", mc.getWindow().getGuiScale() == 2, mc.getWindow().getGuiScale());
            shoot(mc, "sl-status-scale2.png");
         }
         case 52 -> {
            if (mc.screen instanceof StatusScreen status) {
               this.check("shift-click on + is sent", status.allocate(Stat.PERCEPTION, true), "");
               status.forcedHover = Stat.AGILITY.ordinal();
            }
         }
         case 65 -> {
            this.check("shift-click bought 5 ranks", data.rank(Stat.PERCEPTION) == 5, data.rank(Stat.PERCEPTION));
            this.check("the points went down by 5", data.points == 25 * 5 - 44 - 5, data.points);
            shoot(mc, "sl-status-hover-scale2.png");
         }
         case 70 -> {
            mc.setScreen(null);
            this.scale(mc, 3);
            SystemHud.clear();
            SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.RANK_UP, Rank.C.ordinal(), 0));
         }
         case 95 -> {
            this.check("GUI scale 3", mc.getWindow().getGuiScale() == 3, mc.getWindow().getGuiScale());
            shoot(mc, "sl-hud-scale3.png");
         }
         case 100 -> {
            SystemHud.clear();
            SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.MIGRATED, 37, 185));
         }
         case 125 -> shoot(mc, "sl-hud-migrated-scale3.png");
         case 130 -> {
            SystemHud.clear();
            mc.setScreen(new StatusScreen());
         }
         case 145 -> shoot(mc, "sl-status-scale3.png");
         case 150 -> {
            // a party of four in the middle of a ready check; the server is not asked while the test looks at it
            java.util.List<Net.PartyState.Member> members = new java.util.ArrayList<>();
            members.add(new Net.PartyState.Member(mc.player.getUUID(), mc.player.getGameProfile().getName(), 100, 5, 1.0F, 1 | 2 | 4 | 2 << 4, 0, 0));
            // two of them stand ahead of the camera, so the HUD pictures show their markers; one of those has fallen
            net.minecraft.world.phys.Vec3 at = mc.player.position();
            net.minecraft.world.phys.Vec3 ahead = mc.player.getLookAngle().multiply(1.0, 0.0, 1.0).normalize();
            net.minecraft.world.phys.Vec3 side = new net.minecraft.world.phys.Vec3(-ahead.z, 0.0, ahead.x);
            net.minecraft.world.phys.Vec3 ash = at.add(ahead.scale(22.0)).add(side.scale(-7.0));
            net.minecraft.world.phys.Vec3 bryn = at.add(ahead.scale(40.0)).add(side.scale(11.0));
            members.add(new Net.PartyState.Member(java.util.UUID.randomUUID(), "Ashgrove", 74, 4, 0.62F, 2 | 4 | 2 << 4, (int)Math.floor(ash.x), (int)Math.floor(ash.z), (int)at.y));
            members.add(new Net.PartyState.Member(java.util.UUID.randomUUID(), "Brynhild_02", 41, 3, 0.0F, 2 | 4 | 8 | 1 << 4, (int)Math.floor(bryn.x), (int)Math.floor(bryn.z), (int)at.y));
            members.add(new Net.PartyState.Member(java.util.UUID.randomUUID(), "Cole", 0, 0, 0.0F, 0, 0, 0));
            PartyClient.onState(new Net.PartyState(1, members, java.util.List.of(), Net.PartyState.CHECKING));
            PartyClient.hold = true;
            // hunters with no party, for the invite list: near, far, in another world, already asked, busy, a long name
            PartyClient.free = java.util.List.of(new Net.PartyState.Free(1, "Dara", 58, 3, 12, 0), new Net.PartyState.Free(2, "Eli", 23, 1, 340, 1),
               new Net.PartyState.Free(3, "Fenwick_the_Unbroken_01", 91, 5, 2210, 0), new Net.PartyState.Free(4, "Garnet", 7, 0, -1, 0),
               new Net.PartyState.Free(5, "Hale", 66, 4, -1, 2));
            // a sample ladder long enough to scroll: ordinary monsters stand in for the pack's bosses
            String[] standIns = {"zombie", "husk", "skeleton", "stray", "spider", "cave_spider", "creeper", "witch", "blaze", "ghast", "piglin_brute", "hoglin",
               "ravager", "evoker", "vindicator", "guardian", "elder_guardian", "shulker", "enderman", "wither_skeleton", "warden", "wither", "ender_dragon"};
            java.util.List<com.sololeveling.Bosses.Entry> ladder = new java.util.ArrayList<>();
            for (int i = 0; i < standIns.length; i++) {
               ladder.add(new com.sololeveling.Bosses.Entry("minecraft:" + standIns[i], 20 + i * 45));
            }
            ladder.add(new com.sololeveling.Bosses.Entry("solo_leveling:sample_boss", 1200));
            BossLadder.onList(new Net.BossList(ladder));
            // the far end of the numbers: level 100, a maxed stat, long values
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               Sys.setLevel(player, 100);
               Sys.respec(player);
               Sys.allocate(player, Stat.INTELLIGENCE, 60);
               Sys.allocate(player, Stat.STRENGTH, 45);
               demo(player);
               player.setHealth(player.getMaxHealth());
            });
         }
         case 170 -> shoot(mc, "sl-status-max-scale3.png");
         case 172 -> {
            // the invite list of the Party page: a full party has none, so the test's party is three hunters for this picture
            this.fullParty = PartyClient.state;
            PartyClient.state = new Net.PartyState(this.fullParty.id(), this.fullParty.members().subList(0, 3), java.util.List.of(), 0);
            StatusScreen screen = new StatusScreen(StatusScreen.Page.PARTY);
            screen.inviting = true;
            mc.setScreen(screen);
         }
         case 178 -> {
            shoot(mc, "sl-page-party-invite-scale3.png");
            PartyClient.state = this.fullParty;
         }
         default -> {
            // every other page of the window, one after another
            StatusScreen.Page[] pages = StatusScreen.Page.values();
            int i = (t - 180) / 15 + 1;
            if (t >= 180 && (t - 180) % 15 == 0 && i < pages.length) {
               mc.setScreen(new StatusScreen(pages[i]));
            } else if (t >= 190 && (t - 190) % 15 == 0 && i < pages.length) {
               shoot(mc, "sl-page-" + pages[i].name().toLowerCase(java.util.Locale.ROOT) + "-scale3.png");
            } else if (t == 180 + 15 * (pages.length - 1)) {
               // the job page before a job: the picker, then a running trial
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  Sys.data(player).num("job", 0);
                  player.syncData(SoloLeveling.DATA);
               });
               StatusScreen screen = new StatusScreen(StatusScreen.Page.JOB);
               screen.jobPick = com.sololeveling.Jobs.Job.BERSERKER;
               mc.setScreen(screen);
            } else if (t == 190 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-page-job-pick-scale3.png");
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  PlayerData d = Sys.data(player);
                  d.num("job.trial", 1);
                  d.num("job.pick", com.sololeveling.Jobs.Job.MAGE.ordinal());
                  d.num("job.kills", 14);
                  d.num("job.elites", 1);
                  player.syncData(SoloLeveling.DATA);
               });
            } else if (t == 200 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-page-job-trial-scale3.png");
            } else if (t == 205 + 15 * (pages.length - 1)) {
               mc.setScreen(null);
               PartyClient.onPrompt(new Net.Prompt(7, com.sololeveling.Party.PROMPT_INVITE, com.sololeveling.Party.GENERAL, 3, 4, 1200, "Ashgrove"));
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  com.sololeveling.Raids.enter(player);
                  com.sololeveling.Raids.progress(player, 23, 64);
                  com.sololeveling.Raids.death(player);
                  Sys.data(player).time("raid.result.until", player.level().getGameTime() + 280L);
                  player.syncData(SoloLeveling.DATA);
               });
               SystemHud.clear();
               SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.COMBO, 5, 200));
            } else if (t == 240 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-hud-skills-scale3.png");
               // a fight: a staggered level 43 enemy in the frame, a parry, spent stamina, a rank trial under way
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  PlayerData d = Sys.data(player);
                  server.setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
                  var husk = net.minecraft.world.entity.EntityType.HUSK.create(player.level());
                  husk.setNoAi(true);
                  var look = player.getLookAngle();
                  husk.moveTo(player.getX() + look.x * 4.0, player.getY(), player.getZ() + look.z * 4.0, player.getYRot() + 180.0F, 0.0F);
                  com.sololeveling.Mobs.setLevel(husk, 43);
                  player.level().addFreshEntity(husk);
                  husk.setHealth(husk.getMaxHealth() * 0.62F);
                  husk.setData(com.sololeveling.Mobs.POSTURE, 70);
                  this.demoMob = husk.getId();
                  d.level = 12;
                  d.num("rank", 0);
                  d.num("rank.set", 1);
                  d.num("trial.wave", 2);
                  d.num("trial.left", 3);
                  d.num("trial.rank", 1);
                  d.time("trial.end", player.level().getGameTime() + 2900L);
                  d.num("stamina.used", 50);
                  d.time("stamina.t", player.level().getGameTime() + 400L);
                  com.sololeveling.Affixes.apply(husk, com.sololeveling.Affixes.Affix.SWIFT.bit() | com.sololeveling.Affixes.Affix.VAMPIRIC.bit());
                  d.num("fed.tier", 2);
                  d.time("fed.until", player.level().getGameTime() + 6100L);
                  var mark = com.sololeveling.Hunts.startAt(player, net.minecraft.world.entity.EntityType.RAVAGER, player.blockPosition().offset(-30, 0, 22), com.sololeveling.Hunts.MARKED);
                  if (mark != null) {
                     mark.setNoAi(true);
                  }
                  player.syncData(SoloLeveling.DATA);
               });
            } else if (t == 255 + 15 * (pages.length - 1)) {
               if (mc.level.getEntity(this.demoMob) instanceof net.minecraft.world.entity.LivingEntity living) {
                  CombatHud.forcedTarget = living;
                  this.check("the enemy's level reached the client", com.sololeveling.Mobs.level(living) == 43, com.sololeveling.Mobs.level(living));
                  this.check("and its posture", living.getData(com.sololeveling.Mobs.POSTURE) == 70, living.getData(com.sololeveling.Mobs.POSTURE));
               } else {
                  this.check("the demo enemy is on the client", false, this.demoMob);
               }
               this.check("stamina is half spent", com.sololeveling.Combat.stamina(data, mc.level.getGameTime()) == 50.0F, com.sololeveling.Combat.stamina(data, mc.level.getGameTime()));
               this.check("the trial is offered", com.sololeveling.Trials.next(data) == Rank.D, com.sololeveling.Trials.next(data));
               SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.PARRY, 0, 0));
            } else if (t == 258 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-hud-combat-scale3.png");
            } else if (t == 262 + 15 * (pages.length - 1)) {
               server.execute(() -> {
                  if (server.getPlayerList().getPlayers().getFirst().level().getEntity(this.demoMob) instanceof net.minecraft.world.entity.LivingEntity living) {
                     living.setData(com.sololeveling.Mobs.POSTURE, com.sololeveling.Combat.STAGGERED);
                  }
               });
               SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.STAGGER, 0, 0));
               this.scale(mc, 2);
            } else if (t == 268 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-hud-combat-scale2.png");
            } else if (t == 272 + 15 * (pages.length - 1)) {
               CombatHud.forcedTarget = null;
               this.scale(mc, 3);
               mc.setScreen(new StatusScreen(StatusScreen.Page.STATUS));
            } else if (t == 282 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-status-trial-scale3.png");
            } else if (t == 285 + 15 * (pages.length - 1)) {
               mc.setScreen(null);
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  Sys.data(player).num("trial.wave", 0);
                  Sys.data(player).num("stamina.used", 0);
                  Sys.setLevel(player, 100);
               });
               this.scale(mc, 2);
            } else if (t == 300 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-hud-skills-scale2.png");
            } else if (t == 305 + 15 * (pages.length - 1)) {
               // the Spire, raised a little way off, seen whole, at its door and from inside
               this.scale(mc, this.oldScale);
               if (!mc.options.hideGui) {
                  mc.options.hideGui = !mc.options.hideGui;
               }
               mc.options.renderDistance().set(24);
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  net.minecraft.server.level.ServerLevel level = (net.minecraft.server.level.ServerLevel) player.level();
                  this.spireX = player.getBlockX();
                  this.spireZ = player.getBlockZ() - 400;
                  this.spireY = com.sololeveling.Spire.surface(level, this.spireX, this.spireZ) + com.sololeveling.SpireDesign.GRAND.podium();
                  com.sololeveling.Spire.raiseNow(level, com.sololeveling.SpireDesign.GRAND, this.spireX, this.spireZ, this.spireY);
                  player.getAbilities().flying = true;
                  player.onUpdateAbilities();
                  player.teleportTo(level, this.spireX + 0.5, this.spireY + 140.0, this.spireZ + 330.5, java.util.Set.of(), 180.0F, 0.0F);
               });
            } else if (t == 425 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-spire-far.png");
            } else if (t == 430 + 15 * (pages.length - 1)) {
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  player.teleportTo(player.serverLevel(), this.spireX + 16.5, this.spireY + 6.0, this.spireZ + 78.5, java.util.Set.of(), 166.0F, -24.0F);
               });
            } else if (t == 480 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-spire-door.png");
            } else if (t == 485 + 15 * (pages.length - 1)) {
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  player.teleportTo(player.serverLevel(), this.spireX + 0.5, this.spireY + 3.0, this.spireZ + 19.5, java.util.Set.of(), 180.0F, -12.0F);
               });
            } else if (t == 535 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-spire-inside.png");
            } else if (t == 540 + 15 * (pages.length - 1)) {
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "time set midnight");
                  player.teleportTo(player.serverLevel(), this.spireX + 110.5, this.spireY + 60.0, this.spireZ + 140.5, java.util.Set.of(), 140.7F, -32.0F);
               });
            } else if (t == 620 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-spire-night.png");
            } else if (t == 625 + 15 * (pages.length - 1)) {
               if (mc.options.hideGui) {
                  mc.options.hideGui = !mc.options.hideGui;
               }
               this.finish(mc);
            }
         }
      }
   }

   /** Fills the later pages with something to look at. */
   private static void demo(ServerPlayer player) {
      PlayerData work = Sys.data(player);
      // a dungeon log, and the hunter at an entrance above their rank
      String[] raided = {"betterdungeons:skeleton_dungeon", "dungeons_arise:shiraz_palace", "legendary_monsters:collapsed_kingdom", "minecraft:trial_chambers"};
      for (int i = 0; i < raided.length; i++) {
         com.sololeveling.Raids.offer(player, new com.sololeveling.Raids.Info(raided[i], i + 1, i + 1, i, i == 2));
         com.sololeveling.Raids.enter(player);
         work.time("raid.since", player.level().getGameTime() - 20L * (431 + i * 977));
         for (int k = 0; k < 12 + i * 23; k++) {
            com.sololeveling.Raids.kill(player, 140L + i * 60L);
         }
         if (i == 1) {
            com.sololeveling.Raids.death(player);
         }
         com.sololeveling.Raids.progress(player, 0, 0);
         com.sololeveling.Raids.finish(player, i != 1);
      }
      work.extra.remove("raid.result.until");
      com.sololeveling.Raids.offer(player, new com.sololeveling.Raids.Info("cataclysm:burning_arena", com.sololeveling.Rank.S.ordinal(), 5, 6, true));
      player.syncData(SoloLeveling.DATA);
      work.num("work.mining", 1500);
      work.num("work.logging", 300);
      work.num("work.farming", 6000);
      work.num("work.fishing", 90);
      PlayerData d = Sys.data(player);
      d.num("mastery.sword", 5200);
      d.num("mastery.axe", 950);
      d.num("mastery.dagger", 130);
      d.num("mastery.bow", 2600);
      d.num("mastery.dual", 10000);
      com.sololeveling.Skills.fillSlots(player, 100);
      d.num("skill.quickstep.lvl", 9);
      d.num("skill.grasp.lvl", 4);
      d.num("skill.rend.lvl", 2);
      d.num("skill.rend.uses", 31);
      d.num("skill.dread.uses", 6);
      d.num("runes", 2);
      d.num("passive.antivenom", 190);
      d.num("passive.fleet", 41000);
      d.num("passive.tenacity", 4);
      d.time("cd.rend", player.level().getGameTime() + 20L * 600L);
      d.num("job", com.sololeveling.Jobs.Job.MAGE.ordinal());
      d.num("quest.slay", com.sololeveling.Quests.goal(d, com.sololeveling.Quests.Task.SLAY));
      d.num("quest.run", 512);
      d.num("quest.endure", 7);
      d.num("quest.streak", 4);
      d.mana = Sys.maxMana(d) * 0.6F;
      player.syncData(SoloLeveling.DATA);
   }

   private void scale(Minecraft mc, int scale) {
      mc.options.guiScale().set(scale);
      mc.resizeDisplay();
   }

   private void startWorld(Minecraft mc) {
      Path saves = mc.gameDirectory.toPath().resolve("saves").resolve(WORLD);
      if (Files.exists(saves)) {
         try (Stream<Path> walk = Files.walk(saves)) {
            walk.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
         } catch (IOException e) {
            LOG.warn(P + "could not clear the old test world", e);
         }
      }
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new net.minecraft.world.level.GameRules(),
         WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(20261215L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }

   /** Saves a screenshot to run/client/screenshots. */
   /** The test's party of four, set aside while the invite list is pictured. */
   private Net.PartyState fullParty;

   private static void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
   }

   private void finish(Minecraft mc) {
      this.done = true;
      LOG.info(P + "SUMMARY {} passed, {} failed", this.pass, this.fail);
      mc.stop();
   }
}
