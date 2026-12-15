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
      "system.solo_leveling.rune.heading", "system.solo_leveling.rune", "system.solo_leveling.rune.detail"};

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
      Screen screen = mc.gui.screen();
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
      if (this.t == 0 && (this.worldTicks < 100 || mc.gui.screen() instanceof LevelLoadingScreen || ++this.viewTicks < 60)) {
         if (this.worldTicks > 2400) {
            this.check("the loading screen closes", false, mc.gui.screen());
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

   private void step(Minecraft mc, int t) {
      MinecraftServer server = mc.getSingleplayerServer();
      PlayerData data = Sys.data(mc.player);
      switch (t) {
         case 1 -> {
            this.check("the test world loads", true, mc.level.dimension().identifier());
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
            for (String key : new String[] {"gui.solo_leveling.quest.hint", "gui.solo_leveling.job.hint", "gui.solo_leveling.job.trial.hint", "gui.solo_leveling.shades.hint",
               "gui.solo_leveling.shades.hint2", "gui.solo_leveling.shades.locked"}) {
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
         case 35 -> mc.gui.setScreen(new StatusScreen());
         case 50 -> {
            this.check("the status window is open", mc.gui.screen() instanceof StatusScreen, mc.gui.screen());
            this.check("the status window does not pause the game", !mc.isPaused(), "");
            this.check("GUI scale 2", mc.getWindow().getGuiScale() == 2, mc.getWindow().getGuiScale());
            shoot(mc, "sl-status-scale2.png");
         }
         case 52 -> {
            if (mc.gui.screen() instanceof StatusScreen status) {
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
            mc.gui.setScreen(null);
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
            mc.gui.setScreen(new StatusScreen());
         }
         case 145 -> shoot(mc, "sl-status-scale3.png");
         case 150 -> {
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
         default -> {
            // every other page of the window, one after another
            StatusScreen.Page[] pages = StatusScreen.Page.values();
            int i = (t - 180) / 15 + 1;
            if (t >= 180 && (t - 180) % 15 == 0 && i < pages.length) {
               mc.gui.setScreen(new StatusScreen(pages[i]));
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
               mc.gui.setScreen(screen);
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
               mc.gui.setScreen(null);
               SystemHud.clear();
               SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.SHADE_REMNANT, 67, 0));
            } else if (t == 230 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-hud-shade-scale3.png");
               SystemHud.clear();
               SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.COMBO, 5, 200));
            } else if (t == 240 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-hud-skills-scale3.png");
               this.scale(mc, 2);
            } else if (t == 250 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-hud-skills-scale2.png");
            } else if (t == 255 + 15 * (pages.length - 1)) {
               this.scale(mc, this.oldScale);
               this.finish(mc);
            }
         }
      }
   }

   /** Fills the later pages with something to look at. */
   private static void demo(ServerPlayer player) {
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
      d.num("job", com.sololeveling.Jobs.Job.SUMMONER.ordinal());
      d.num("quest.slay", com.sololeveling.Quests.goal(d, com.sololeveling.Quests.Task.SLAY));
      d.num("quest.run", 512);
      d.num("quest.endure", 7);
      d.num("quest.streak", 4);
      net.minecraft.nbt.ListTag shades = new net.minecraft.nbt.ListTag();
      String[] types = {"minecraft:zombie", "minecraft:wither_skeleton", "minecraft:warden", "minecraft:ravager"};
      for (int i = 0; i < types.length; i++) {
         net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
         tag.putString("type", types[i]);
         tag.putFloat("health", 40.0F);
         tag.putBoolean("boss", i == 2);
         tag.putLong("rest", i == 3 ? player.level().getGameTime() + 3000L : 0L);
         shades.add(tag);
      }
      d.extra.put("shades", shades);
      d.num("shades.out", 3);
      d.mana = Sys.maxMana(d) * 0.6F;
      player.syncData(SoloLeveling.DATA);
   }

   private void scale(Minecraft mc, int scale) {
      mc.options.guiScale().set(scale);
      mc.resizeGui();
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
      LevelSettings settings = new LevelSettings(WORLD, GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true,
         WorldDataConfiguration.DEFAULT);
      mc.createWorldOpenFlows().createFreshLevel(WORLD, settings, new WorldOptions(20261215L, false, false),
         registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(WorldPresets.FLAT).value().createWorldDimensions(), new TitleScreen());
   }

   /** Saves a screenshot to run/client/screenshots. */
   private static void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, name, mc.gameRenderer.mainRenderTarget(), 1, msg -> LOG.info(P + "screenshot {}", name));
   }

   private void finish(Minecraft mc) {
      this.done = true;
      LOG.info(P + "SUMMARY {} passed, {} failed", this.pass, this.fail);
      mc.stop();
   }
}
