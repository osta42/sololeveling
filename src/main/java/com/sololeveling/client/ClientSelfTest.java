package com.sololeveling.client;

import com.mojang.logging.LogUtils;
import com.sololeveling.Net;
import com.sololeveling.PlayerData;
import com.sololeveling.Rank;
import com.sololeveling.Skills;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.item.ItemStack;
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
   /** Where step 924 put the System Refinery (set on the server thread, read two steps later). */
   private volatile net.minecraft.core.BlockPos refineryAt;
   private static final Logger LOG = LogUtils.getLogger();
   private static final String P = "[solo_leveling clienttest] ";
   private static final String WORLD = "sl-clienttest";
   /** Just one part of the test: "bars". */
   private static final String ONLY = System.getProperty("sololeveling.clienttest.only", "");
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
   private int framedBefore;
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
   private final java.util.List<net.minecraft.server.level.ServerBossEvent> demoBars = new java.util.ArrayList<>();
   /** Rank, rank.set and raid.boss.best before the rank C trial shots. */
   private int[] savedRank = new int[3];
   /** The main hand before the Art slot shots, put back after. */
   private volatile ItemStack savedHand = ItemStack.EMPTY;

   /**
    * An iron Silent Gear sword, crafted through Silent Gear's own blueprint recipe so it has real parts; a bare sword item
    * if the recipe isn't there. Only used when Silent Gear Expansion is loaded (and so Silent Gear).
    */
   private static ItemStack artSword(net.minecraft.server.level.ServerLevel level) {
      net.minecraft.world.item.Item blueprint = net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
         net.minecraft.resources.ResourceLocation.parse("silentgear:sword_blueprint"));
      java.util.List<ItemStack> grid = new java.util.ArrayList<>(java.util.List.of(new ItemStack(blueprint),
         new ItemStack(net.minecraft.world.item.Items.IRON_INGOT), new ItemStack(net.minecraft.world.item.Items.IRON_INGOT),
         new ItemStack(net.minecraft.world.item.Items.STICK)));
      while (grid.size() < 9) {
         grid.add(ItemStack.EMPTY);
      }
      net.minecraft.world.item.crafting.CraftingInput input = net.minecraft.world.item.crafting.CraftingInput.of(3, 3, grid);
      return level.getServer().getRecipeManager().getRecipeFor(net.minecraft.world.item.crafting.RecipeType.CRAFTING, input, level)
         .map(r -> r.value().assemble(input, level.registryAccess()))
         .filter(s -> !s.isEmpty())
         .orElseGet(() -> new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse("silentgear:sword"))));
   }
   private int pass;
   // skills cast in the look-and-feel shots (counted on the server thread)
   private volatile int casts;
   private volatile net.minecraft.world.entity.monster.Zombie dummy;
   private volatile int levelAfter;
   private int fail;
   /** The tick the Spire menu views began, or 0 before them. */
   private int menuFrom;
   private int marksFrom;
   private int barsFrom;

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
         boolean title = screen instanceof TitleScreen || screen instanceof SystemTitleScreen;
         // the System's title and loading screens: shots of both, the loading one from a resource reload
         if (title && mc.getOverlay() == null && this.titleTicks == 0) {
            mc.getWindow().setWindowed(1600, 900);
            this.scale(mc, 2);
         } else if (title && mc.getOverlay() == null && this.titleTicks == 10) {
            KeyLayout keys = KeyLayout.parse(java.util.List.of("# note", "layout = 3", "a.b = key.keyboard.r | was key.keyboard.r:CONTROL, key.keyboard.home"));
            KeyLayout.Line line = keys.lines.get("a.b");
            this.check("the pack's key list is read", keys.version == 3 && line != null && line.key().equals("key.keyboard.r") && line.was().size() == 2, line);
            this.check("a key the player chose stays, one the pack or the mod set moves", KeyLayout.moves(line, "key.keyboard.home", "key.keyboard.k")
               && KeyLayout.moves(line, "key.keyboard.k", "key.keyboard.k") && !KeyLayout.moves(line, "key.keyboard.j", "key.keyboard.k"), line);
            this.check("the title screen is the System's", screen instanceof SystemTitleScreen, screen.getClass().getSimpleName());
            shoot(mc, "sl-title-scale2.png");
         } else if (title && this.titleTicks == 14) {
            mc.reloadResourcePacks();
         } else if (title && this.titleTicks == 17) {
            this.check("a resource reload shows the System's loading screen", mc.getOverlay() instanceof SystemLoadingOverlay,
               mc.getOverlay() == null ? "none" : mc.getOverlay().getClass().getSimpleName());
            shoot(mc, "sl-loading-scale2.png");
         }
         // the world starts once the reload is over
         if (title && (mc.getOverlay() == null || this.titleTicks >= 14) && ++this.titleTicks >= 40 && mc.getOverlay() == null) {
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
      if (ONLY.equals("bars")) {
         if (BarShots.step(mc, t, (what, ok) -> this.check(what, ok, ""))) {
            this.finish(mc);
         }
         return;
      }
      if (ONLY.equals("pets")) {
         if (PetShots.step(mc, t, (what, ok) -> this.check(what, ok, ""))) {
            this.finish(mc);
         }
         return;
      }
      MinecraftServer server = mc.getSingleplayerServer();
      PlayerData data = Sys.data(mc.player);
      switch (t) {
         case 1 -> {
            this.check("the test world loads", true, mc.level.dimension().location());
            this.check("a long boss name is written smaller, never under seven tenths, a short one as it is",
               BossBars.nameScale(80, 100) == 1.0F && Math.abs(BossBars.nameScale(125, 100) - 0.8F) < 0.001F && BossBars.nameScale(400, 100) == 0.7F, BossBars.nameScale(125, 100));
            this.check("the names pack renames Threateningly Mobs' lich", "Ashen Lich".equals(Language.getInstance().getOrDefault("entity.threateningly_mobs.lich_re")),
               Language.getInstance().getOrDefault("entity.threateningly_mobs.lich_re"));
            for (var vial : java.util.List.of(com.sololeveling.ModItems.MANA_VIAL_MINOR, com.sololeveling.ModItems.MANA_VIAL_GREATER, com.sololeveling.ModItems.MANA_VIAL_SUPREME)) {
               var model = mc.getItemRenderer().getModel(new net.minecraft.world.item.ItemStack(vial.get()), mc.level, null, 0);
               this.check("the " + vial.getId().getPath() + " has its own model and texture",
                  model != mc.getModelManager().getMissingModel() && !model.getParticleIcon().contents().name().getPath().contains("missing"),
                  model.getParticleIcon().contents().name());
            }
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
            for (int path = 0; path < 2; path++) {
               for (int line = 1; line <= 4; line++) {
                  String key = com.sololeveling.Support.pathKey(path) + "." + line;
                  int width = mc.font.width(net.minecraft.network.chat.Component.translatable(key));
                  this.check(key + " fits its card", Language.getInstance().has(key) && width <= (StatusScreen.W - 32) / 2 - 12, width);
               }
            }
            for (com.sololeveling.Jobs.Job job : com.sololeveling.Jobs.Job.values()) {
               this.check("lang has " + job.key(), Language.getInstance().has(job.key()), "");
               if (job != com.sololeveling.Jobs.Job.NONE) {
                  int width = mc.font.width(net.minecraft.network.chat.Component.translatable(job.key() + ".desc"));
                  this.check(job.key() + ".desc fits the window", Language.getInstance().has("title.solo_leveling." + job.id()) && width <= StatusScreen.W - 32, width);
               }
            }
            for (com.sololeveling.Jobs.Job job : com.sololeveling.Jobs.Job.values()) {
               if (com.sololeveling.ClassKit.gauged(job)) {
                  String key = com.sololeveling.ClassKit.key(job), line = "gui." + key.replace("skill.solo_leveling", "solo_leveling.skill");
                  this.check("lang has " + key, Language.getInstance().has(key) && Language.getInstance().has(key + ".desc") && Language.getInstance().has(line), "");
                  int width = mc.font.width(net.minecraft.network.chat.Component.translatable(key + ".desc"));
                  this.check(key + ".desc fits the window", width <= StatusScreen.W - 24, width);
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
               Sys.allocate(player, Stat.VITALITY, 4);
               Sys.allocate(player, Stat.AGILITY, 17);
               Sys.allocate(player, Stat.INTELLIGENCE, 2);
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
            // 2.52.0 costs (Stat.cost: 3 a rank to 25, then 4): STR 12 = 36, VIT 4 = 12, AGI 17 = 51, INT 2 = 6, so 105 of 197
            this.check("the client got the points", data.points == Sys.pointsAt(25) - 105, data.points);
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
            this.check("the points went down by 15 (5 ranks at 3 each)", data.points == Sys.pointsAt(25) - 105 - 15, data.points);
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
            members.add(new Net.PartyState.Member(java.util.UUID.randomUUID(), "Ashgrove", 74, 4, 0.62F, 2 | 4 | 2 << 4, 14, -9));
            members.add(new Net.PartyState.Member(java.util.UUID.randomUUID(), "Brynhild_02", 41, 3, 0.0F, 2 | 4 | 8 | 1 << 4, 30, 2));
            members.add(new Net.PartyState.Member(java.util.UUID.randomUUID(), "Cole", 0, 0, 0.0F, 0, 0, 0));
            PartyClient.onState(new Net.PartyState(1, members, java.util.List.of(), Net.PartyState.CHECKING));
            PartyClient.hold = true;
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
               // a cleared raid's entrance: when it comes back, in place of the way in
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  com.sololeveling.Raids.offer(player, new com.sololeveling.Raids.Info("cataclysm:burning_arena", com.sololeveling.Rank.S.ordinal(), 5, 6, true), 31);
               });
               mc.setScreen(new StatusScreen(StatusScreen.Page.RAIDS));
            } else if (t == 205 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-page-raids-cleared-scale3.png");
               mc.setScreen(null);
               PartyClient.onPrompt(new Net.Prompt(7, com.sololeveling.Party.PROMPT_SUMMON, com.sololeveling.Party.RAID, 0, 0, 1200, "Ashgrove"));
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  com.sololeveling.Raids.offer(player, new com.sololeveling.Raids.Info("cataclysm:burning_arena", com.sololeveling.Rank.S.ordinal(), 5, 6, true));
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
               // a fight: a staggered level 80 enemy in the frame (with its defence), a parry, spent stamina, a rank trial under way
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  PlayerData d = Sys.data(player);
                  server.setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
                  var husk = net.minecraft.world.entity.EntityType.HUSK.create(player.level());
                  husk.setNoAi(true);
                  var look = player.getLookAngle();
                  husk.moveTo(player.getX() + look.x * 4.0, player.getY(), player.getZ() + look.z * 4.0, player.getYRot() + 180.0F, 0.0F);
                  com.sololeveling.Mobs.setLevel(husk, 80);
                  player.level().addFreshEntity(husk);
                  husk.setHealth(husk.getMaxHealth() * 0.62F);
                  husk.setData(com.sololeveling.Mobs.POSTURE, 70);
                  this.demoMob = husk.getId();
                  // two boss bars: the husk's, found by name, and one with no creature behind it
                  this.demoBars.add(new net.minecraft.server.level.ServerBossEvent(husk.getDisplayName(), net.minecraft.world.BossEvent.BossBarColor.RED,
                     net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS));
                  this.demoBars.add(new net.minecraft.server.level.ServerBossEvent(net.minecraft.network.chat.Component.literal("The Hollow Tide"),
                     net.minecraft.world.BossEvent.BossBarColor.PURPLE, net.minecraft.world.BossEvent.BossBarOverlay.NOTCHED_10));
                  this.demoBars.get(0).setProgress(0.62F);
                  this.demoBars.get(1).setProgress(0.35F);
                  // and a nameless one, the second gauge some bosses send (Cataclysm's Maledictus): drawn as a slim strip
                  this.demoBars.add(new net.minecraft.server.level.ServerBossEvent(net.minecraft.network.chat.Component.empty(),
                     net.minecraft.world.BossEvent.BossBarColor.BLUE, net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS));
                  this.demoBars.get(2).setProgress(0.6F);
                  // and the husk's a second time: left out
                  this.demoBars.add(new net.minecraft.server.level.ServerBossEvent(husk.getDisplayName(), net.minecraft.world.BossEvent.BossBarColor.RED,
                     net.minecraft.world.BossEvent.BossBarOverlay.PROGRESS));
                  this.demoBars.get(3).setProgress(0.62F);
                  this.demoBars.forEach(bar -> bar.addPlayer(player));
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
                  this.check("a boss bar finds its creature by name", BossBars.byName(mc, living.getDisplayName().getString()) == living
                     && BossBars.byName(mc, "Nobody By This Name") == null, living.getDisplayName().getString());
                  this.check("one creature, one boss bar", BossBars.isHidden(this.demoBars.get(3).getId()) && !BossBars.isHidden(this.demoBars.get(0).getId())
                     && !BossBars.isHidden(this.demoBars.get(1).getId()) && BossBars.hasBar(living), this.demoBars.size());
                  this.check("the enemy's level reached the client", com.sololeveling.Mobs.level(living) == 80, com.sololeveling.Mobs.level(living));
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
               // the bars were for the first shot; this one shows the target frame, staggered
               server.execute(() -> this.demoBars.forEach(net.minecraft.server.level.ServerBossEvent::removeAllPlayers));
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
            } else if (t == 301 + 15 * (pages.length - 1)) {
               // the Skills page at level 100 with a job and a boss skill: the top of the list, then scrolled to the end
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  Sys.data(player).num("job", com.sololeveling.Jobs.Job.MAGE.ordinal());
                  // two skills in view of the middle shot get a slot each, one per set, so lit chips show
                  com.sololeveling.Skills.assign(player, 1, com.sololeveling.Skills.Skill.SECOND_WIND.ordinal());
                  com.sololeveling.Skills.assign(player, 6, com.sololeveling.Skills.Skill.GRAVEWELL.ordinal());
                  player.syncData(SoloLeveling.DATA);
               });
               mc.setScreen(new StatusScreen(StatusScreen.Page.SKILLS));
            } else if (t == 302 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-page-skills-top-scale2.png");
               if (mc.screen instanceof StatusScreen screen) {
                  screen.skillScroll = 10000;
               }
            } else if (t == 304 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-page-skills-end-scale2.png");
               this.check("the Skills page scrolls", mc.screen instanceof StatusScreen screen && screen.skillScroll > 0, mc.screen instanceof StatusScreen screen ? screen.skillScroll : -1);
               this.scale(mc, 3);
               // the middle of the list at scale 3, with Mistward (earned at 85) in view
               if (mc.screen instanceof StatusScreen screen) {
                  int offset = 0;
                  for (StatusScreen.SkillRow row : StatusScreen.skillRows(data)) {
                     if (row.kind() == StatusScreen.RowKind.MISTWARD) {
                        break;
                     }
                     offset += row.height();
                  }
                  screen.skillScroll = offset - 3 * 21;
               }
            } else if (t == 308 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-page-skills-mid-scale3.png");
               this.check("Mistward is earned at level 100", com.sololeveling.Mistward.earned(data), "");
               this.check("every skill is on the Skills page", StatusScreen.skillRows(data).stream().filter(r -> r.kind() == StatusScreen.RowKind.SKILL).count()
                  == com.sololeveling.Skills.Skill.values().length, "");
               if (mc.screen instanceof StatusScreen screen) {
                  screen.skillScroll = 0;
               }
            } else if (t == 312 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-page-skills-top-scale3.png");
               mc.setScreen(null);
               SkillBar.swap(mc);
               if (ArtSlot.available()) {
                  // Silent Gear Expansion is in this run: a Silent Gear sword in hand puts its Art on the bar for the set 2 shots
                  server.execute(() -> {
                     ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                     this.savedHand = player.getMainHandItem().copy();
                     player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, artSword(player.serverLevel()));
                  });
               }
            } else if (t == 320 + 15 * (pages.length - 1)) {
               this.check("the set key swaps the bar to set 2", com.sololeveling.Skills.activeSet(data) == 1, com.sololeveling.Skills.activeSet(data));
               if (ArtSlot.available()) {
                  ArtSlot.View art = ArtSlot.view(mc.player);
                  this.check("a Silent Gear sword puts Crosscut on the skill bar", art != null && art.nameKey().equals("art.sgexpansion.crosscut"),
                     art == null ? "no Art" : art.nameKey());
               }
               shoot(mc, "sl-hud-skillset2-scale3.png");
               this.scale(mc, 2);
            } else if (t == 326 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-hud-skillset2-scale2.png");
               SkillBar.swap(mc);
               if (ArtSlot.available()) {
                  ItemStack hand = this.savedHand;
                  server.execute(() -> server.getPlayerList().getPlayers().getFirst().setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, hand));
               }
               // the Status page offering the rank C trial, the chip clear of the level box
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  PlayerData d = Sys.data(player);
                  this.savedRank = new int[] {d.num("rank"), d.num("rank.set"), d.num("raid.boss.best")};
                  d.num("rank", Rank.D.ordinal());
                  d.num("rank.set", 1);
                  d.num("raid.boss.best", 1);
                  player.syncData(SoloLeveling.DATA);
               });
               mc.setScreen(new StatusScreen(StatusScreen.Page.STATUS));
            } else if (t == 334 + 15 * (pages.length - 1)) {
               this.check("the set key swaps back to set 1", com.sololeveling.Skills.activeSet(data) == 0, com.sololeveling.Skills.activeSet(data));
               this.check("the rank C trial is offered", com.sololeveling.Trials.next(data) == Rank.C && !com.sololeveling.Trials.needsBossRaid(data, Rank.C), "");
               shoot(mc, "sl-status-trial-c-scale2.png");
               this.scale(mc, 3);
            } else if (t == 340 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-status-trial-c-scale3.png");
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  Sys.data(player).num("raid.boss.best", 0);
                  player.syncData(SoloLeveling.DATA);
               });
            } else if (t == 346 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-status-trial-locked-scale3.png");
               mc.setScreen(null);
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  PlayerData d = Sys.data(player);
                  d.num("rank", this.savedRank[0]);
                  d.num("rank.set", this.savedRank[1]);
                  d.num("raid.boss.best", this.savedRank[2]);
                  player.syncData(SoloLeveling.DATA);
               });
            } else if (t == 365 + 15 * (pages.length - 1)) {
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
            } else if (t == 485 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-spire-far.png");
            } else if (t == 490 + 15 * (pages.length - 1)) {
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  player.teleportTo(player.serverLevel(), this.spireX + 16.5, this.spireY + 6.0, this.spireZ + 78.5, java.util.Set.of(), 166.0F, -24.0F);
               });
            } else if (t == 540 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-spire-door.png");
            } else if (t == 545 + 15 * (pages.length - 1)) {
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  player.teleportTo(player.serverLevel(), this.spireX + 0.5, this.spireY + 3.0, this.spireZ + 19.5, java.util.Set.of(), 180.0F, -12.0F);
               });
            } else if (t == 595 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-spire-inside.png");
            } else if (t == 600 + 15 * (pages.length - 1)) {
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), "time set midnight");
                  player.teleportTo(player.serverLevel(), this.spireX + 110.5, this.spireY + 60.0, this.spireZ + 140.5, java.util.Set.of(), 140.7F, -32.0F);
               });
            } else if (t == 680 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-spire-night.png");
            } else if (t == 685 + 15 * (pages.length - 1)) {
               // the camp map, the respawn screen, the camp-clear question and the tracker, on a made-up network
               if (mc.options.hideGui) {
                  mc.options.hideGui = !mc.options.hideGui;
               }
               this.scale(mc, 3);
               mc.setScreen(new CampScreen(sampleCamps(com.sololeveling.Camps.MAP_TRAVEL)));
            } else if (t == 700 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-camp-map-scale3.png");
            } else if (t == 705 + 15 * (pages.length - 1)) {
               CampRespawnScreen.preview = true;
               mc.setScreen(new CampRespawnScreen(net.minecraft.network.chat.Component.literal("Ash was slain by Elite Wither Skeleton"), sampleCamps(com.sololeveling.Camps.MAP_RESPAWN)));
            } else if (t == 720 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-camp-respawn-scale3.png");
            } else if (t == 725 + 15 * (pages.length - 1)) {
               CampRespawnScreen.preview = false;
               mc.setScreen(null);
               PartyClient.onPrompt(new Net.Prompt(9001, com.sololeveling.Camps.PROMPT_CAMP, com.sololeveling.Party.CAMP, 13,
                  com.sololeveling.Camps.pack(com.sololeveling.Families.Family.UNDEAD, 97, 18), 20 * 30, "pass-mouth"));
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  PlayerData d = Sys.data(player);
                  d.num("camp.hud", 14);
                  d.num("camp.left", 11);
                  d.num("camp.total", 19);
                  d.num("camp.elite", 1);
                  d.num("camp.time", 74);
                  d.extra.putString("camp.name", "pass-mouth");
                  player.syncData(com.sololeveling.SoloLeveling.DATA);
               });
            } else if (t == 740 + 15 * (pages.length - 1)) {
               shoot(mc, "sl-hud-camp-scale3.png");
            } else if (t == 745 + 15 * (pages.length - 1)) {
               server.execute(() -> {
                  ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                  Sys.data(player).num("camp.hud", 0);
                  player.syncData(com.sololeveling.SoloLeveling.DATA);
               });
               PartyClient.prompt = null;
               HudShots.setUp(mc, server, (what, ok) -> this.check(what, ok, ""));
            } else if (this.guideAt == 0 && t > 745 + 15 * (pages.length - 1) && HudShots.step(mc, server, t - 745 - 15 * (pages.length - 1), (what, ok) -> this.check(what, ok, ""))) {
               // then the guide line's boxes and the raid mark lines
               this.guideAt = t;
            } else if (this.guideAt > 0 && this.menuFrom == 0 && this.guideShots(mc, t - this.guideAt)) {
               // then the Spire floor menu, on made-up menus
               this.menuFrom = t;
            } else if (this.menuFrom > 0 && this.marksFrom == 0 && SpireMenuShots.step(mc, t - this.menuFrom, (what, ok) -> this.check(what, ok, ""))) {
               // then the party's marks over the world
               this.marksFrom = t;
            } else if (this.marksFrom > 0 && this.barsFrom == 0 && MarkShots.step(mc, t - this.marksFrom, (what, ok) -> this.check(what, ok, ""))) {
               // then the health bars over creatures
               this.barsFrom = t;
            } else if (this.barsFrom > 0 && BarShots.step(mc, t - this.barsFrom, (what, ok) -> this.check(what, ok, ""))) {
               this.finish(mc);
            }
         }
      }
   }

   /**
    * A network like the Hollow Crown's 20 camps (four routes of an edge camp and three inner camps, four edge camps
    * between), some secured, for looking at the camp screens without that mod. Royal Pass mouth is where the hunter is.
    */
   static Net.CampMap sampleCamps(int mode) {
      String[] routes = {"pass", "frost", "ember", "verdant"};
      double[] angles = {Math.PI, -Math.PI / 2, 0.0, Math.PI / 2};
      int[] radii = {2900, 1570, 930, 322};
      String[] parts = {"edge", "foot", "mouth", "gate"};
      java.util.List<Net.CampMap.Entry> entries = new java.util.ArrayList<>();
      int here = mode == com.sololeveling.Camps.MAP_TRAVEL ? 2 : -1;
      for (int r = 0; r < 4; r++) {
         for (int i = 0; i < parts.length; i++) {
            int index = entries.size();
            double a = angles[r] + 0.18 * Math.sin(i * 1.7 + r);
            boolean secured = r == 0 && i <= 2 || r == 3 && i <= 1 || r == 1 && i == 0;
            boolean next = r == 0 && i == 3;
            int flags = (secured ? com.sololeveling.Camps.F_SECURED : 0) | (i == 0 ? com.sololeveling.Camps.F_EDGE : 0) | (index == here ? com.sololeveling.Camps.F_HERE : 0)
               | (secured && index != here ? com.sololeveling.Camps.F_CHOOSE : 0) | (next && mode == com.sololeveling.Camps.MAP_TRAVEL ? com.sololeveling.Camps.F_CHOOSE | com.sololeveling.Camps.F_HOSTILE : 0);
            entries.add(new Net.CampMap.Entry(index, routes[r] + "-" + parts[i], (int)Math.round(Math.cos(a) * radii[i]), (int)Math.round(Math.sin(a) * radii[i]), flags));
         }
         double a = angles[r] + Math.PI / 4;
         entries.add(new Net.CampMap.Entry(entries.size(), routes[r] + "-" + routes[(r + 1) % 4] + "-edge", (int)Math.round(Math.cos(a) * 2900), (int)Math.round(Math.sin(a) * 2900),
            com.sololeveling.Camps.F_EDGE));
      }
      return new Net.CampMap(mode, here, -900, 40, entries);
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
      // the raid's place, as the registry keeps it for the entrance panel's map button
      work.num("raid.mark.x", -1184);
      work.num("raid.mark.y", 71);
      work.num("raid.mark.z", 2210);
      work.extra.putString("raid.mark.dim", "minecraft:overworld");
      // the guide line on its third step, the fog's level
      work.num("guide.given", 1);
      work.num("guide.step", com.sololeveling.Guide.Step.LEVEL.ordinal());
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
      d.num("learned.cinderfall", 1);
      d.num("skill.arcane_lance.lvl", 2);
      d.num("skill.zenith.uses", 9);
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

   /** The tick the guide line's and raid markers' shots began, after the HUD shots; 0 before. */
   private int guideAt;

   /**
    * The guide line's System boxes and the raid marker chat lines: one with Xaero's map click and one without, in an
    * open chat. True when done.
    */
   private boolean guideShots(Minecraft mc, int t) {
      switch (t) {
         case 1 -> {
            mc.setScreen(null);
            this.scale(mc, 3);
            SystemHud.clear();
            SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.GUIDE_DONE, com.sololeveling.Guide.Step.RAID.ordinal(), 4120));
            SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.GUIDE_NEW, com.sololeveling.Guide.Step.LEVEL.ordinal(), 0));
         }
         case 30 -> shoot(mc, "sl-hud-guide-done-scale3.png");
         case 31 -> {
            String expected = "/xaero_waypoint_add:Burning Arena:S:-1184:71:2210:6:false:0:Internal-overworld-waypoints";
            String made = RaidMarks.xaeroCommand("Burning Arena", com.sololeveling.Rank.S, "minecraft:overworld", -1184, 71, 2210);
            this.check("the map click is Xaero's own add-waypoint text", made.equals(expected), made);
            MinimapSpace.forcedBottom = 60;
            int under = MinimapSpace.top(mc);
            MinimapSpace.forcedBottom = -1;
            this.check("the left column starts under a minimap in the top left corner, and at its own top without one",
               under == 76 && MinimapSpace.top(mc) == MinimapSpace.TOP, under + " / " + MinimapSpace.top(mc));
            this.check("a ':' in a name and a modded dimension are written Xaero's way",
               RaidMarks.xaeroCommand("A:B", com.sololeveling.Rank.E, "twilightforest:twilight_forest", 1, 2, 3)
                  .equals("/xaero_waypoint_add:A^col^B:E:1:2:3:7:false:0:Internal-dim%twilightforest$twilight_forest-waypoints")
               && RaidMarks.xaeroDimension("minecraft:the_nether").equals("the_nether"), "");
            var plain = RaidMarks.line("cataclysm:burning_arena", "minecraft:overworld", -1184, 71, 2210, com.sololeveling.Rank.S.ordinal(), false);
            var marked = RaidMarks.line("cataclysm:burning_arena", "minecraft:overworld", -1184, 71, 2210, com.sololeveling.Rank.S.ordinal(), true);
            this.check("without Xaero the line has the coordinates and no click that would become a command", plain.getString().contains("-1184, 71, 2210")
               && !plain.getString().contains("MARK ON MAP") && marked.getString().contains("MARK ON MAP"), plain.getString());
            mc.gui.getChat().clearMessages(false);
            mc.gui.getChat().addMessage(plain);
            mc.gui.getChat().addMessage(marked);
            RaidMarks.post("betterdungeons:skeleton_dungeon", "minecraft:the_nether", 312, 48, -95, com.sololeveling.Rank.D.ordinal());
            mc.setScreen(new net.minecraft.client.gui.screens.ChatScreen(""));
         }
         case 45 -> shoot(mc, "sl-chat-raid-mark-scale3.png");
         case 46 -> {
            mc.setScreen(null);
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               PlayerData d = Sys.data(player);
               com.sololeveling.Raids.finish(player, false);
               com.sololeveling.Raids.offer(player, new com.sololeveling.Raids.Info("dungeons_arise:shiraz_palace", com.sololeveling.Rank.B.ordinal(), 4, 3, true));
               d.num("raid.mark.x", -1184);
               d.num("raid.mark.y", 71);
               d.num("raid.mark.z", 2210);
               d.extra.putString("raid.mark.dim", "minecraft:overworld");
               player.syncData(SoloLeveling.DATA);
            });
         }
         case 50 -> mc.setScreen(new StatusScreen(StatusScreen.Page.RAIDS));
         case 65 -> shoot(mc, "sl-page-raids-mark-scale3.png");
         case 70 -> {
            // one progression: the box a System level shows when it brings a skill tree point
            mc.setScreen(null);
            SystemHud.clear();
            SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.TREE_POINT, com.sololeveling.PuffishLink.CLASS, 3));
         }
         case 95 -> shoot(mc, "sl-hud-tree-point-scale3.png");
         case 96 -> {
            // pop-ups: an advancement becomes a System box; a tutorial hint is dropped; a game notice and a mod's pop-up keep
            // their content in a System frame
            SystemHud.clear();
            mc.getToasts().clear();
            var toasts = mc.getToasts();
            var holder = net.minecraft.advancements.Advancement.Builder.advancement()
               .display(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD), net.minecraft.network.chat.Component.literal("Monster Hunter"),
                  net.minecraft.network.chat.Component.literal("Kill any hostile monster"), null, net.minecraft.advancements.AdvancementType.GOAL, true, false, false)
               .addCriterion("never", net.minecraft.advancements.CriteriaTriggers.IMPOSSIBLE.createCriterion(new net.minecraft.advancements.critereon.ImpossibleTrigger.TriggerInstance()))
               .build(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("solo_leveling", "test/monster_hunter"));
            toasts.addToast(new net.minecraft.client.gui.components.toasts.AdvancementToast(holder));
            toasts.addToast(new net.minecraft.client.gui.components.toasts.TutorialToast(net.minecraft.client.gui.components.toasts.TutorialToast.Icons.MOVEMENT_KEYS,
               net.minecraft.network.chat.Component.literal("Move"), net.minecraft.network.chat.Component.literal("Use W, A, S and D"), false));
            net.minecraft.client.gui.components.toasts.SystemToast.addOrUpdate(toasts, net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION,
               net.minecraft.network.chat.Component.literal("World backed up"), net.minecraft.network.chat.Component.literal("Saved to backups/New World"));
            toasts.addToast(new ModToast());
            this.check("an advancement pop-up becomes a System box", toasts.getToast(net.minecraft.client.gui.components.toasts.AdvancementToast.class, net.minecraft.client.gui.components.toasts.Toast.NO_TOKEN) == null
               && SystemHud.busy(), "");
            this.check("a tutorial pop-up is not shown", toasts.getToast(net.minecraft.client.gui.components.toasts.TutorialToast.class, net.minecraft.client.gui.components.toasts.Toast.NO_TOKEN) == null, "");
            this.check("a game notice is still queued as itself, so it can be updated", toasts.getToast(net.minecraft.client.gui.components.toasts.SystemToast.class,
               net.minecraft.client.gui.components.toasts.SystemToast.SystemToastId.PERIODIC_NOTIFICATION) != null, "");
            this.framedBefore = SystemToasts.framed;
         }
         case 122 -> {
            this.check("pop-ups are drawn in the System frame", SystemToasts.framed > this.framedBefore, SystemToasts.framed - this.framedBefore);
            shoot(mc, "sl-toasts-scale3.png");
         }
         case 123 -> {
            SystemHud.clear();
            mc.getToasts().clear();
            // tooltips: the pack's frame definitions for Legendary Tooltips, and four tooltips, one per rarity
            String defs = mc.getResourceManager().getResource(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("legendarytooltips", "frame_definitions.json"))
               .map(r -> {
                  try (var reader = r.openAsReader()) {
                     return reader.lines().reduce("", String::concat);
                  } catch (java.io.IOException e) {
                     return "";
                  }
               }).orElse("");
            this.check("the pack gives Legendary Tooltips the System's frames", defs.contains("solo_leveling:textures/gui/tooltip_frames.png")
               && mc.getResourceManager().getResource(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("solo_leveling", "textures/gui/tooltip_frames.png")).isPresent(), "");
            mc.setScreen(new TooltipShots());
         }
         case 140 -> shoot(mc, "sl-tooltips-scale3.png");
         case 141 -> {
            // JEI in the System's skin (only with -PwithJei): two recipe windows, with its list beside them
            mc.setScreen(null);
            // a long System box wraps to a second row instead of spreading over the trackers
            SystemHud.push(new SystemHud.Message(net.minecraft.network.chat.Component.translatable("system.solo_leveling.quest.heading"),
               net.minecraft.network.chat.Component.literal("Quest: Bring the three sigils to the gate."),
               net.minecraft.network.chat.Component.literal("The seal breaks only when every room past the gate is cleared and lit."),
               net.minecraft.sounds.SoundEvents.BEACON_POWER_SELECT, 1.0F, 0, 0));
         }
         case 174 -> {
            this.check("a long System box wraps instead of growing", SystemHud.boxWidth() > 0 && SystemHud.boxWidth() <= 50 + SystemHud.MAX_TEXT, SystemHud.boxWidth());
            shoot(mc, "sl-toast-long-scale3.png");
            SystemHud.clear();
         }
         case 175 -> {
            if (jei()) {
               this.check("JEI opens a recipe window for iron ingots", jeiRecipes(mc, net.minecraft.world.item.Items.IRON_INGOT), "");
            }
         }
         case 185 -> {
            if (jei()) {
               shoot(mc, "sl-jei-recipes-scale3.png");
               jeiRecipes(mc, net.minecraft.world.item.Items.IRON_PICKAXE);
            }
         }
         case 210 -> {
            if (jei()) {
               shoot(mc, "sl-jei-crafting-scale3.png");
            }
            // Minecraft's own menus in the System's look: buttons, sliders, lists, text boxes, tabs
            mc.setScreen(new net.minecraft.client.gui.screens.PauseScreen(true));
         }
         case 230 -> {
            shoot(mc, "sl-ui-pause-scale3.png");
            mc.setScreen(new net.minecraft.client.gui.screens.options.OptionsScreen(mc.screen, mc.options));
         }
         case 250 -> {
            shoot(mc, "sl-ui-options-scale3.png");
            mc.setScreen(new net.minecraft.client.gui.screens.options.VideoSettingsScreen(mc.screen, mc, mc.options));
         }
         case 270 -> {
            shoot(mc, "sl-ui-video-scale3.png");
            mc.setScreen(new net.minecraft.client.gui.screens.worldselection.SelectWorldScreen(null));
         }
         case 300 -> {
            shoot(mc, "sl-ui-worlds-scale3.png");
            net.minecraft.client.gui.screens.worldselection.CreateWorldScreen.openFresh(mc, null);
         }
         case 340 -> {
            shoot(mc, "sl-ui-create-scale3.png");
            this.check("the create-world screen opens", mc.screen instanceof net.minecraft.client.gui.screens.worldselection.CreateWorldScreen,
               String.valueOf(mc.screen));
         }
         case 341 -> {
            // containers in the System's colours: the inventory, a chest, a furnace, the creative inventory
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(mc.player));
         }
         case 360 -> {
            shoot(mc, "sl-ui-inventory-scale3.png");
            this.check("the inventory's panel takes the System's colours", SystemRecolour.recoloured > 0, SystemRecolour.recoloured);
            net.minecraft.world.entity.player.Inventory inv = mc.player.getInventory();
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.ContainerScreen(
               net.minecraft.world.inventory.ChestMenu.threeRows(0, inv), inv, net.minecraft.network.chat.Component.translatable("container.chest")));
         }
         case 380 -> {
            shoot(mc, "sl-ui-chest-scale3.png");
            net.minecraft.world.entity.player.Inventory inv = mc.player.getInventory();
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.FurnaceScreen(
               new net.minecraft.world.inventory.FurnaceMenu(0, inv), inv, net.minecraft.network.chat.Component.translatable("container.furnace")));
         }
         case 400 -> {
            shoot(mc, "sl-ui-furnace-scale3.png");
            mc.setScreen(new net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen(mc.player,
               mc.player.connection.enabledFeatures(), true));
         }
         case 425 -> {
            shoot(mc, "sl-ui-creative-scale3.png");
            // the HUD in the System's look: survival, so hearts, hunger, armour and the XP bar show; a few items, an offhand
            mc.setScreen(null);
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
               player.getInventory().setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD));
               player.getInventory().setItem(1, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.BREAD, 12));
               player.getInventory().setItem(2, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.TORCH, 40));
               player.getInventory().selected = 1;
               player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.OFFHAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.SHIELD));
               player.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_CHESTPLATE));
               player.giveExperienceLevels(-player.experienceLevel);
               player.giveExperiencePoints(60);
               player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED, 2400));
               player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.REGENERATION, 2400, 0, true, true));
            });
         }
         case 450 -> {
            shoot(mc, "sl-ui-hud-scale3.png");
            this.check("the HUD shows in survival", mc.gameMode != null && mc.gameMode.canHurtPlayer(), mc.gameMode == null ? "none" : mc.gameMode.getPlayerMode());
         }
         case 451 -> {
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> server.getPlayerList().getPlayers().getFirst().setGameMode(net.minecraft.world.level.GameType.CREATIVE));
            // the advancements screen, then (with -PwithPuffish) a skill tree: System frames, tabs and background
            mc.setScreen(new net.minecraft.client.gui.screens.advancements.AdvancementsScreen(mc.player.connection.getAdvancements()));
         }
         case 475 -> {
            shoot(mc, "sl-ui-advancements-scale3.png");
            mc.setScreen(null);
            if (net.neoforged.fml.ModList.get().isLoaded("puffish_skills")) {
               try {
                  Class<?> mod = Class.forName("net.puffish.skillsmod.client.SkillsClientMod");
                  Object instance = mod.getMethod("getInstance").invoke(null);
                  mod.getMethod("openScreen", java.util.Optional.class)
                     .invoke(instance, java.util.Optional.of(net.minecraft.resources.ResourceLocation.parse("skill_tree_rpgs:class_skills")));
               } catch (ReflectiveOperationException e) {
                  LOG.error(P + "could not open the skill tree", e);
               }
            }
         }
         case 500 -> {
            if (net.neoforged.fml.ModList.get().isLoaded("puffish_skills")) {
               shoot(mc, "sl-ui-skills-scale3.png");
               this.check("the skill tree screen opens", mc.screen != null && mc.screen.getClass().getName().contains("puffish"), String.valueOf(mc.screen));
            }
         }
         case 501 -> {
            // skill casts in the System's own particles (look and feel 1): night, seen from behind the hunter
            mc.setScreen(null);
            mc.options.hideGui = true;
            mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               net.minecraft.server.level.ServerLevel level = player.serverLevel();
               level.setDayTime(18000L);
               level.setWeatherParameters(6000, 0, false, false);
               int x = player.getBlockX() + 48, z = player.getBlockZ();
               int y = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
               player.getAbilities().flying = false;
               player.onUpdateAbilities();
               player.teleportTo(level, x + 0.5, y, z + 0.5, java.util.Set.of(), 0.0F, 20.0F);
               com.sololeveling.PlayerData data = com.sololeveling.Sys.data(player);
               data.level = 100;
               player.syncData(com.sololeveling.SoloLeveling.DATA);
            });
         }
         case 530, 570, 610, 650 -> {
            Skills.Skill skill = switch (t) {
               case 530 -> Skills.Skill.ZENITH;
               case 570 -> Skills.Skill.SUNDER;
               case 610 -> Skills.Skill.GRAVEWELL;
               default -> Skills.Skill.DREAD;
            };
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               com.sololeveling.Sys.data(player).mana = 100000.0F;
               if (Skills.cast(player, skill)) {
                  this.casts++;
               }
            });
         }
         case 536 -> shoot(mc, "sl-fx-zenith.png");
         case 578 -> shoot(mc, "sl-fx-sunder.png");
         case 628 -> shoot(mc, "sl-fx-gravewell.png");
         case 655 -> shoot(mc, "sl-fx-dread.png");
         case 690 -> {
            // every particle kind in a row in front of the hunter, in a few skill colours
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               net.minecraft.server.level.ServerLevel level = player.serverLevel();
               double x = player.getX(), y = player.getY() + 1.4, z = player.getZ() + 6.0;
               com.sololeveling.Fx.shards(level, x - 3.0, y, z, 20, 0.3, 0.05, Skills.Skill.QUICKSTEP.color);
               com.sololeveling.Fx.glyphs(level, x - 1.5, y, z, 10, 0.4, 0.0, Skills.Skill.SECOND_WIND.color);
               com.sololeveling.Fx.motes(level, x, y, z, 20, 0.4, 0.0, Skills.Skill.GRASP.color);
               com.sololeveling.Fx.ring(level, x + 1.5, y, z, Skills.Skill.RUIN.color);
               com.sololeveling.Fx.slash(level, x + 3.0, y, z, 2, 0.2, Skills.Skill.SEVERANCE.color);
               com.sololeveling.Fx.mark(player, Skills.Skill.BULWARK, new net.minecraft.world.phys.Vec3(x, player.getY(), z - 2.5));
            });
         }
         case 696 -> {
            shoot(mc, "sl-fx-kinds.png");
            this.check("four skills cast with their marks", this.casts == 4, this.casts);
            net.minecraft.client.renderer.texture.TextureAtlas atlas = (net.minecraft.client.renderer.texture.TextureAtlas) mc.getTextureManager()
               .getTexture(net.minecraft.client.renderer.texture.TextureAtlas.LOCATION_PARTICLES);
            int found = 0;
            for (String name : new String[]{"shard", "glyph_0", "glyph_5", "mote", "ring", "slash", "rune_circle", "grand_rune_circle"}) {
               ResourceLocation id = ResourceLocation.fromNamespaceAndPath(com.sololeveling.SoloLeveling.MODID, name);
               if (atlas.getSprite(id).contents().name().equals(id)) {
                  found++;
               }
            }
            this.check("the System particles are in the particle atlas", found == 8, found);
         }
         case 697 -> {
            // combat feedback (look and feel 2): a dummy in front of the hunter takes a skill, a crit, a hit, a stagger
            mc.options.hideGui = false;
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               net.minecraft.world.entity.monster.Zombie dummy = net.minecraft.world.entity.EntityType.ZOMBIE.create(player.serverLevel());
               dummy.moveTo(player.getX() + 1.4, player.getY(), player.getZ() + 3.4, 160.0F, 0.0F);
               dummy.setNoAi(true);
               dummy.setPersistenceRequired();
               dummy.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(400.0);
               dummy.setHealth(400.0F);
               player.serverLevel().addFreshEntity(dummy);
               this.dummy = dummy;
            });
         }
         case 720 -> {
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               com.sololeveling.Sys.data(player).mana = 100000.0F;
               com.sololeveling.Sys.data(player).time("cd." + Skills.Skill.SUNDER.id(), 0L);
               this.check("Sundering Line casts on the dummy", Skills.cast(player, Skills.Skill.SUNDER), "");
            });
         }
         case 722, 727, 730 -> {
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               if (t == 722) {
                  // a falling, fully charged swing: a crit
                  player.fallDistance = 1.5F;
                  player.setOnGround(false);
               }
               this.dummy.invulnerableTime = 0;
               player.attack(this.dummy);
            });
         }
         case 728 -> {
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               com.sololeveling.Combat.addPosture(this.dummy, 100000.0F, server.getPlayerList().getPlayers().getFirst());
               // checked at once: the next swing uses the stagger up (2.38.0)
               this.check("the dummy staggers", com.sololeveling.Combat.staggered(this.dummy), this.dummy.getData(com.sololeveling.Mobs.POSTURE));
            });
         }
         case 733 -> {
            shoot(mc, "sl-fx-combat.png");
            this.check("damage numbers show for the hits", CombatFx.shown >= 4, CombatFx.shown);
            // the hit at 730 used the stagger up (2.38.0: a stagger pays for one hit)
            this.check("the next hit ends the stagger", !com.sololeveling.Combat.staggered(this.dummy) && this.dummy.isAlive(), this.dummy.getData(com.sololeveling.Mobs.POSTURE));
         }
         case 745 -> {
            // the level-up moment (look and feel 3): five levels at once, from 41 to 46
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               this.dummy.discard();
               ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
               PlayerData data = Sys.data(player);
               data.level = 41;
               data.xp = 0L;
               long xp = 0L;
               for (int level = 41; level < 46; level++) {
                  xp += Sys.xpForLevel(level);
               }
               Sys.addXp(player, xp);
               this.levelAfter = data.level;
            });
         }
         case 757 -> {
            shoot(mc, "sl-fx-levelup.png");
            this.check("five levels at once reach 46", this.levelAfter == 46, this.levelAfter);
         }
         case 800 -> {
            // a job taken: the job's ceremony
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> com.sololeveling.Jobs.grant(server.getPlayerList().getPlayers().getFirst(), com.sololeveling.Jobs.Job.BERSERKER));
         }
         case 808 -> {
            shoot(mc, "sl-fx-job.png");
            this.check("the job ceremony plays", Ceremony.active(), "");
         }
         case 860 -> {
            // a rank won: the rank's ceremony, on screen and in the world
            SystemHud.onMessage(new Net.SystemMessage(Net.SystemMessage.RANK_UP, Rank.B.ordinal(), 3));
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> com.sololeveling.Fx.ascend(server.getPlayerList().getPlayers().getFirst(), Rank.B.color & 0xFFFFFF, com.sololeveling.Fx.Rise.RANK));
         }
         case 870 -> shoot(mc, "sl-fx-rankup.png");
         case 880 -> {
            // look and feel 4 to 7: a System box typing itself out (the Well Fed label steps aside), then a window
            // opening and closing
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            SystemHud.clear();
            SystemHud.push(new SystemHud.Message(net.minecraft.network.chat.Component.literal("SYSTEM  -  A TEST OF THE TYPED BOX"),
               net.minecraft.network.chat.Component.literal("The System's words type themselves out, letter by letter."),
               net.minecraft.network.chat.Component.literal("A soft tick every few letters; the box holds longer."), net.minecraft.sounds.SoundEvents.BEACON_POWER_SELECT,
               0.9F));
         }
         case 888 -> {
            shoot(mc, "sl-ui-typing.png");
            this.check("a System box is typing", SystemHud.busy(), "");
         }
         case 900 -> mc.setScreen(new StatusScreen());
         case 902 -> shoot(mc, "sl-ui-window-open.png");
         case 920 -> {
            this.check("the Status window opens with the System's unfold", mc.screen instanceof StatusScreen, String.valueOf(mc.screen));
            mc.setScreen(null);
         }
         case 922 -> shoot(mc, "sl-ui-window-close.png");
         case 924 -> {
            // the System Refinery (docs/GEAR.md): placed three blocks south, seen from a little above
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> {
               var sp = server.getPlayerList().getPlayers().getFirst();
               var at = sp.blockPosition().south(3);
               this.refineryAt = at; // the hunter is moved below: check this spot, not one near them
               sp.serverLevel().setBlock(at, com.sololeveling.Refinery.BLOCK.get().defaultBlockState(), 3);
               sp.serverLevel().setBlock(at.east(2), net.minecraft.world.level.block.Blocks.DEEPSLATE_TILES.defaultBlockState(), 3);
               sp.serverLevel().setDayTime(13000L);
               sp.teleportTo(sp.serverLevel(), sp.getX() - 0.6, sp.getY(), sp.getZ() + 0.4, -18.0F, 28.0F);
            });
            mc.options.hideGui = true;
         }
         case 934 -> {
            net.minecraft.core.BlockPos at = this.refineryAt;
            this.check("the Refinery stands in the world", at != null && mc.level.getBlockState(at).is(com.sololeveling.Refinery.BLOCK.get()), String.valueOf(at));
            shoot(mc, "sl-refinery.png");
         }
         case 940 -> {
            MinecraftServer server = mc.getSingleplayerServer();
            server.execute(() -> com.sololeveling.Jobs.grant(server.getPlayerList().getPlayers().getFirst(), com.sololeveling.Jobs.Job.NONE));
            mc.options.hideGui = false;
            mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
            server.execute(() -> server.getPlayerList().getPlayers().getFirst().serverLevel().setDayTime(6000L));
            return true;
         }
         default -> {
         }
      }
      return false;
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
   private static void shoot(Minecraft mc, String name) {
      Screenshot.grab(mc.gameDirectory, name, mc.getMainRenderTarget(), msg -> LOG.info(P + "screenshot {}", name));
   }

   private void finish(Minecraft mc) {
      this.done = true;
      LOG.info(P + "SUMMARY {} passed, {} failed", this.pass, this.fail);
      mc.stop();
   }

   /** A stand-in for another mod's pop-up: its own full-size background, an item and dark text, as many mods draw them. */
   static final class ModToast implements net.minecraft.client.gui.components.toasts.Toast {
      @Override
      public Visibility render(net.minecraft.client.gui.GuiGraphics g, net.minecraft.client.gui.components.toasts.ToastComponent component, long time) {
         g.blit(net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/gui/demo_background.png"), 0, 0, 0, 0, this.width(), this.height());
         g.renderItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.CHEST), 8, 8);
         g.drawString(component.getMinecraft().font, "Loot found", 30, 7, 0x404040, false);
         g.drawString(component.getMinecraft().font, "A chest of your own", 30, 18, 0x202020, false);
         return time < 8000L ? Visibility.SHOW : Visibility.HIDE;
      }
   }

   /** Four tooltips side by side, one for each rarity, as the item screens show them. */
   static final class TooltipShots extends net.minecraft.client.gui.screens.Screen {
      TooltipShots() {
         super(net.minecraft.network.chat.Component.literal("tooltips"));
      }

      @Override
      public void render(net.minecraft.client.gui.GuiGraphics g, int mouseX, int mouseY, float partialTick) {
         super.render(g, mouseX, mouseY, partialTick);
         net.minecraft.world.item.ItemStack[] stacks = {
            new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD),
            new net.minecraft.world.item.ItemStack(com.sololeveling.ModItems.MANA_VIAL_MINOR.get()),
            new net.minecraft.world.item.ItemStack(com.sololeveling.ModItems.REWARD_BOX.get()),
            new net.minecraft.world.item.ItemStack(com.sololeveling.ModItems.SKILL_RUNE.get())};
         int i = 0;
         for (net.minecraft.world.item.ItemStack stack : stacks) {
            g.renderTooltip(this.font, stack, i % 2 == 0 ? 0 : this.width / 2, i < 2 ? 30 : 110);
            i++;
         }
      }
   }

   private static boolean jei() {
      return net.neoforged.fml.ModList.get().isLoaded("jei");
   }

   /** Opens JEI's recipe window for how to make {@code item}, through JEI's own runtime (read by reflection). */
   static boolean jeiRecipes(Minecraft mc, net.minecraft.world.item.Item item) {
      try {
         Object runtime = Class.forName("mezz.jei.common.Internal").getMethod("getJeiRuntime").invoke(null);
         Class<?> runtimeType = Class.forName("mezz.jei.api.runtime.IJeiRuntime");
         Object helpers = runtimeType.getMethod("getJeiHelpers").invoke(runtime);
         Object factory = Class.forName("mezz.jei.api.helpers.IJeiHelpers").getMethod("getFocusFactory").invoke(helpers);
         Class<?> role = Class.forName("mezz.jei.api.recipe.RecipeIngredientRole");
         Class<?> ingredientType = Class.forName("mezz.jei.api.ingredients.IIngredientType");
         Object itemStack = Class.forName("mezz.jei.api.constants.VanillaTypes").getField("ITEM_STACK").get(null);
         Object focus = Class.forName("mezz.jei.api.recipe.IFocusFactory").getMethod("createFocus", role, ingredientType, Object.class)
            .invoke(factory, role.getField("OUTPUT").get(null), itemStack, new net.minecraft.world.item.ItemStack(item));
         Object gui = runtimeType.getMethod("getRecipesGui").invoke(runtime);
         Class.forName("mezz.jei.api.runtime.IRecipesGui").getMethod("show", java.util.List.class).invoke(gui, java.util.List.of(focus));
         return mc.screen != null && mc.screen.getClass().getName().contains("jei");
      } catch (ReflectiveOperationException | RuntimeException e) {
         LOG.error(P + "could not open JEI's recipe window", e);
         return false;
      }
   }
}
