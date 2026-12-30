package com.sololeveling;

import com.mojang.logging.LogUtils;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

/** Server self-test (run selftestServer). Logs one line per check and a final PASSED or FAILED line. */
public final class SelfTest {
   private static final Logger LOG = LogUtils.getLogger();
   private int passed;
   private int failed;

   private void check(String name, boolean ok) {
      if (ok) {
         this.passed++;
      } else {
         this.failed++;
         LOG.error("[sololeveling selftest] FAIL: {}", name);
      }
   }

   /** Chunk x and z of the open air where {@link #moreSkills} runs. */
   private static final int MORE_SKILLS_CHUNK = 40;
   private boolean ran;

   /** Loads the chunk the fake player stands in, so entity searches around it find things. */
   @SubscribeEvent
   public void onServerStarted(ServerStartedEvent event) {
      ServerLevel level = event.getServer().overworld();
      level.setChunkForced(0, 0, true);
      level.getChunk(0, 0);
      SelfTestMounts.prepare(event.getServer());
      // and the patch of open air the new skills are tried in
      for (int i = -1; i <= 1; i++) {
         for (int k = -1; k <= 1; k++) {
            level.setChunkForced(MORE_SKILLS_CHUNK + i, MORE_SKILLS_CHUNK + k, true);
            level.getChunk(MORE_SKILLS_CHUNK + i, MORE_SKILLS_CHUNK + k);
         }
      }
   }

   @SubscribeEvent
   public void onTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
      if (this.ran || event.getServer().getTickCount() < 3) {
         return;
      }
      this.ran = true;
      try {
         this.run(event.getServer().overworld());
      } catch (Throwable t) {
         this.failed++;
         LOG.error("[sololeveling selftest] crashed", t);
      }
      LOG.info("[sololeveling selftest] {}: {} passed, {} failed", this.failed == 0 ? "PASSED" : "FAILED", this.passed, this.failed);
      if (!this.balanceRunning) {
         finished = true;
      }
   }

   private static volatile boolean finished;
   private boolean balanceRunning;

   /** A 1.21.1 game-test server refuses to start without a test, and stops when its tests end: this one ends when the self-test has. */
   @net.minecraft.gametest.framework.GameTest(templateNamespace = SoloLeveling.MODID, template = "selftest", timeoutTicks = 100000)
   @net.neoforged.neoforge.gametest.PrefixGameTestTemplate(false)
   public static void waitForSelfTest(net.minecraft.gametest.framework.GameTestHelper helper) {
      helper.succeedWhen(() -> {
         if (!finished) {
            throw new net.minecraft.gametest.framework.GameTestAssertException("the self-test has not finished");
         }
      });
   }

   private void run(ServerLevel level) {
      if (Boolean.getBoolean("sololeveling.mountcheck")) {
         // mounts called and taken along (runMountCheckServer), over many ticks, nothing else
         this.balanceRunning = true;
         SelfTestMounts mounts = new SelfTestMounts(level.getServer(), this::check);
         mounts.run();
         mounts.far(() -> {
            LOG.info("[sololeveling selftest] {}: {} passed, {} failed", this.failed == 0 ? "PASSED" : "FAILED", this.passed, this.failed);
            finished = true;
         });
         return;
      }
      if (Boolean.getBoolean("sololeveling.gearcheck")) {
         GearCheck.run(level); // Silent Gear beside the class mods (runGearCheckServer), nothing else
         return;
      }
      if (Boolean.getBoolean("sololeveling.oldgear")) {
         // the check of the retired class gear against the real mods (runOldGearServer), nothing else
         this.balanceRunning = true;
         OldGearCheck.start(level.getServer(), () -> finished = true);
         return;
      }
      if (Boolean.getBoolean("sololeveling.housecheck")) {
         // the story's pieces in the real Citadel (runHouseServer, with Hollow Crown), nothing else
         this.balanceRunning = true;
         HouseCheck.start(level.getServer(), () -> finished = true);
         return;
      }
      String balance = System.getProperty("sololeveling.balance", "");
      if (!balance.isEmpty()) {
         // the balance pass's measuring run (runBalanceServer): fights over many ticks, then writes its report
         this.balanceRunning = true;
         new BalanceSim(level, java.nio.file.Path.of(balance), () -> finished = true).start();
         return;
      }
      String duel = System.getProperty("sololeveling.ashduel", "");
      if (!duel.isEmpty()) {
         // whole fights with one Lord of the ash on its own ground (runAshDuelServer -Plord=Crake)
         this.balanceRunning = true;
         new AshDuel(level, duel, () -> finished = true).start();
         return;
      }
      String mage = System.getProperty("sololeveling.magesim", "");
      if (!mage.isEmpty()) {
         // the Mage's measuring run (runMageServer)
         this.balanceRunning = true;
         new MageSim(level, java.nio.file.Path.of(mage), () -> finished = true).start();
         return;
      }
      String classes = System.getProperty("sololeveling.classsim", "");
      if (!classes.isEmpty()) {
         // the close fighters' measuring run (runClassServer)
         this.balanceRunning = true;
         new ClassSim(level, java.nio.file.Path.of(classes), () -> finished = true).start();
         return;
      }
      String landscapes = System.getProperty("sololeveling.landscapes", "");
      if (!landscapes.isEmpty()) {
         // the landscape builder's run (runLandscapesServer): build and save the Spire's landscapes, nothing else
         try {
            SpireLandscapes.saveAll(level, java.nio.file.Path.of(landscapes));
            this.check("the eight landscapes were saved", true);
         } catch (java.io.IOException e) {
            LOG.error("[sololeveling selftest] could not save the landscapes", e);
            this.check("the eight landscapes were saved", false);
         }
         return;
      }
      // the curve
      this.check("level 1 needs 120 XP", Sys.xpForLevel(1) == 120L);
      this.check("level 50 needs 7171 XP", Sys.xpForLevel(50) == 7171L);
      this.check("level 99 needs 10111 XP", Sys.xpForLevel(99) == 7171L + 60L * 49L);
      long total = 0L;
      for (int l = 1; l < Sys.SOFT_CAP; l++) {
         total += Sys.xpForLevel(l);
      }
      this.check("level 100 takes 500k-650k XP in all (" + total + ")", total > 500_000L && total < 650_000L);

      // ranks and costs
      this.check("rank E at 1", Rank.of(1) == Rank.E);
      this.check("rank D at 10", Rank.of(9) == Rank.E && Rank.of(10) == Rank.D);
      this.check("rank S at 80", Rank.of(79) == Rank.A && Rank.of(100) == Rank.S);
      int max = 0;
      for (int r = 0; r < Stat.MAX_RANK; r++) {
         max += Stat.cost(r);
      }
      this.check("maxing a stat costs 450 (3, 4, 5, 6 a rank)", max == 450 && Stat.cost(0) == 3 && Stat.cost(99) == 6);
      this.check("all five stats are full by level 120 (" + Sys.pointsAt(120) + " points), not by 110", Sys.pointsAt(120) >= 5 * max && Sys.pointsAt(110) < 5 * max);
      this.check("level 9 fills a sixth of a stat, not half", BalanceSim.ranksFor(Sys.pointsAt(9)) == 17);

      // kill XP
      this.check("zombie pays 20", Events.killXp(Events.Category.MONSTER, 20.0F, 1) == 20L);
      this.check("monster caps at 100", Events.killXp(Events.Category.MONSTER, 500.0F, 1) == 100L);
      this.check("elite floor 75", Events.killXp(Events.Category.ELITE, 20.0F, 1) == 75L);
      this.check("elite pays 2% of the level", Events.killXp(Events.Category.ELITE, 20.0F, 99) == Math.round(Sys.xpForLevel(99) * 0.02));
      this.check("boss floor 500", Events.killXp(Events.Category.BOSS, 100.0F, 1) == 500L);
      this.check("boss pays 15% of the level", Events.killXp(Events.Category.BOSS, 200.0F, 99) == Math.round(Sys.xpForLevel(99) * 0.15));
      this.check("boss cap 5000", Events.killXp(Events.Category.BOSS, 100000.0F, 1) == 5000L);
      this.check("advancement XP", Events.advancementXp(AdvancementType.TASK) == 40L && Events.advancementXp(AdvancementType.CHALLENGE) == 300L);

      // a player
      FakePlayer player = FakePlayerFactory.getMinecraft(level);
      player.setData(SoloLeveling.DATA, new PlayerData());
      PlayerData data = Sys.data(player);
      this.check("starts at level 1 with 5 points", data.level == 1 && data.points == 5);
      Sys.addXp(player, 119L);
      this.check("119 XP: still level 1", data.level == 1 && data.xp == 119L);
      Sys.addXp(player, 1L);
      this.check("120 XP: level 2, 10 points", data.level == 2 && data.xp == 0L && data.points == 10);
      Sys.addXp(player, total - 120L);
      this.check("the steady climb ends at level 100 with 1725 points", data.level == 100 && data.xp == 0L && data.points == 1725);
      this.check("hunters can pass 100, to 999", Sys.MAX_LEVEL == 999 && Sys.addXp(player, 50L) == 50L && data.level == 100 && data.xp == 50L);
      data.xp = 0L;
      this.check("past 100 every level costs 3% more (" + Sys.xpForLevel(200) + ", " + Sys.xpForLevel(300) + ")", Sys.xpForLevel(100) == 10171L
         && Sys.xpForLevel(101) == Math.round(10171.0 * 1.03) && Sys.xpForLevel(200) > 190_000L && Sys.xpForLevel(300) > 3_500_000L && Sys.xpForLevel(998) > 0L);
      // loose ends (2026-12-20): the spawn watch names the mod code behind an effect; levitation on a hunter is logged
      this.check("the spawn watch names who called (" + SpawnWatch.caller() + ")", SpawnWatch.caller().contains("com.sololeveling.SelfTest"));
      // the balance pass (2026-12-20): a hunter's level adds to their damage; creatures above them hit harder
      this.check("a hunter's level adds 3.2% damage a level past 10", Mobs.hunterDamage(10) == 1.0 && Math.abs(Mobs.hunterDamage(100) - 3.88) < 1.0E-9);
      PlayerData unspent = new PlayerData(), built = new PlayerData();
      unspent.level = built.level = 111;
      java.util.Arrays.fill(built.stats, 15);
      this.check("a level 111 hunter with no stat points spent hits for the weapon's own damage", Mobs.hunterDamage(unspent) == 1.0);
      this.check("the levels count as far as the points are spent (" + Mobs.hunterDamage(built) + " with 225 of " + Sys.pointsAt(111) + " points)",
         Math.abs(Mobs.hunterDamage(built) - 1.0 - (Mobs.hunterDamage(111) - 1.0) * 225.0 / Sys.pointsAt(111)) < 1.0E-9);
      this.check("a creature hits 5% harder per level above the hunter, at most double, never softer",
         Math.abs(Mobs.gapDamage(60, 50) - 1.5) < 1.0E-9 && Mobs.gapDamage(200, 50) == 2.0 && Mobs.gapDamage(40, 50) == 1.0 && Mobs.gapDamage(0, 50) == 1.0);
      this.check("bosses grow as fast as other monsters", Mobs.BOSS_HEALTH_PER_LEVEL == Mobs.HEALTH_PER_LEVEL);
      this.check("boss and quest rewards keep growing past 100", Sys.rewardBasis(200) == Sys.xpForLevel(200)
         && Events.killXp(Events.Category.BOSS, 300.0F, 200) > Events.killXp(Events.Category.BOSS, 300.0F, 100));

      // stats
      double baseHealth = player.getAttributeValue(Attributes.MAX_HEALTH);
      double baseDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      this.check("buys 5 Vitality for 15", Sys.allocate(player, Stat.VITALITY, 5) == 5 && data.points == 1710);
      this.check("5 Vitality = +5 health", Math.abs(player.getAttributeValue(Attributes.MAX_HEALTH) - baseHealth - 5.0) < 1.0E-6);
      this.check("Vitality gives more the higher it is, 310 health in all", Stat.health(15) == 15.0 && Stat.health(30) == 45.0 && Stat.health(45) == 90.0 && Stat.health(60) == 150.0 && Stat.health(Stat.MAX_RANK) == 310.0);
      this.check("a hunter with Vitality heals 2% of their health a second, one without none", Vigour.heals(100.0F, 5, 20, 200) == 2.0F && Vigour.heals(100.0F, 0, 20, 200) == 0.0F
         && Vigour.heals(100.0F, 5, 17, 200) == 0.0F && Vigour.heals(100.0F, 5, 20, 100) == 0.0F);
      for (int i = 0; i < 20; i++) {
         Sys.allocate(player, Stat.STRENGTH, 5);
      }
      this.check("Strength maxes at 100 for 450 points", data.rank(Stat.STRENGTH) == 100 && data.points == 1260);
      this.check("100 Strength = +500% damage", Math.abs(player.getAttributeValue(Attributes.ATTACK_DAMAGE) - baseDamage * 6.0) < 1.0E-6);
      var legs = player.getAttribute(Attributes.MOVEMENT_SPEED);
      double walk = legs.getValue();
      legs.addOrReplacePermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "stat/minecraft/generic.movement_speed"), 0.15,
         net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
      Sys.applyAttributes(player);
      this.check("Agility gives no walking speed, and an old hunter loses what it gave", Math.abs(legs.getValue() - walk) < 1.0E-9 && Stat.AGILITY.bonuses.stream().noneMatch(b -> b.attribute().endsWith("movement_speed")));
      this.check("60 ranks of Perception and Intelligence give 300% too, speed far less", Stat.PERCEPTION.bonuses.stream().anyMatch(b -> Math.abs(Stat.PERCEPTION.given(b, 60) - 3.0) < 1.0E-9)
         && Stat.INTELLIGENCE.bonuses.stream().filter(b -> Math.abs(Stat.INTELLIGENCE.given(b, 60) - 3.0) < 1.0E-9).count() == 14 && Stat.AGILITY.bonuses.stream().noneMatch(b -> b.perRank() < 0.1 && Stat.AGILITY.given(b, 60) > 0.5));
      this.check("past 100 a rank costs 7 and gives half: 110 Strength is +525%, 110 Vitality 330 health", Stat.cost(100) == 7 && Sys.allocate(player, Stat.STRENGTH, 10) == 10 && data.points == 1190
         && Math.abs(player.getAttributeValue(Attributes.ATTACK_DAMAGE) - baseDamage * 6.25) < 1.0E-6 && Stat.health(110) == 330.0);
      this.check("speed, dodging and the other small bonuses stop at 100, and so does Agility", Stat.AGILITY.limit() == 100
         && Stat.STRENGTH.bonuses.stream().filter(b -> b.attribute().equals("critical_strike:damage")).allMatch(b -> Stat.STRENGTH.given(b, 200) == Stat.STRENGTH.given(b, 100)));
      Sys.allocate(player, Stat.INTELLIGENCE, 5);
      this.check("max mana counts level and Intelligence", Sys.maxMana(data) == 100.0F + 200.0F + 40.0F);
      this.check("spent points add up", Sys.spent(data) == 1725 - data.points);
      Sys.respec(player);
      this.check("respec refunds everything", data.points == 1725 && data.rank(Stat.STRENGTH) == 0);
      this.check("respec removes the bonuses", Math.abs(player.getAttributeValue(Attributes.MAX_HEALTH) - baseHealth) < 1.0E-6
         && Math.abs(player.getAttributeValue(Attributes.ATTACK_DAMAGE) - baseDamage) < 1.0E-6);
      data.points += 40;
      Sys.allocate(player, Stat.VITALITY, 10);
      Sys.refund(player);
      this.check("a refund keeps the points quests and trials paid (" + data.points + ")", data.points == 1765 && Sys.spent(data) == 0);
      Sys.setLevel(player, 1);
      this.check("set level 1: 5 points", data.level == 1 && data.points == 5);
      this.check("can't overspend: 5 points buy one rank", Sys.allocate(player, Stat.AGILITY, 5) == 1 && Sys.allocate(player, Stat.AGILITY, 1) == 0);
      Sys.respec(player);
      // the 2.34.0 repricing: ranks bought at the old prices come back once, as points; a fresh hunter is only marked
      Sys.setLevel(player, 9);
      data.num("stats.prices", 0);
      data.stats[Stat.STRENGTH.ordinal()] = 30;
      this.check("old ranks are refunded once at the new prices", Sys.repriceStats(player) && data.rank(Stat.STRENGTH) == 0 && data.points == 53
         && !Sys.repriceStats(player));
      data.num("stats.prices", 2);
      data.stats[Stat.STRENGTH.ordinal()] = 16;
      data.points = 7;
      this.check("from the prices of 2.34.0: 49 spent, 7 left and 8 the levels now give come back (" + data.points + ")", Sys.repriceStats(player) && data.points == 64 && Sys.spent(data) == 0);
      data.num("stats.prices", 0);
      this.check("a hunter with nothing bought is only marked", !Sys.repriceStats(player) && data.num("stats.prices") == Sys.STAT_PRICES);
      // no hunter XP for a tab's root, which mods grant on join (a new hunter was level 5 in a minute, 2026-12-21)
      var advancements = level.getServer().getAdvancements();
      this.check("a tab's root pays no XP, an advancement under it does",
         !Events.paysXp(advancements.get(net.minecraft.resources.ResourceLocation.parse("minecraft:story/root")).value())
         && Events.paysXp(advancements.get(net.minecraft.resources.ResourceLocation.parse("minecraft:story/mine_stone")).value()));
      Sys.setLevel(player, 1);
      Sys.respec(player);

      // saving
      var saved = PlayerData.CODEC.codec().encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, data).getOrThrow();
      PlayerData loaded = PlayerData.CODEC.codec().parse(net.minecraft.nbt.NbtOps.INSTANCE, saved).getOrThrow();
      this.check("data survives a save", loaded.level == data.level && loaded.points == data.points && loaded.xp == data.xp);

      // a real kill, and the tags
      Zombie zombie = EntityType.ZOMBIE.create(level);
      zombie.setPos(player.getX(), player.getY(), player.getZ());
      level.addFreshEntity(zombie);
      this.check("zombie is a monster", Events.category(zombie) == Events.Category.MONSTER);
      // a fixed level, so the kill never pays enough to level the hunter up mid-check
      Mobs.setLevel(zombie, 2);
      float health = zombie.getMaxHealth();
      long due = Math.max(1L, Math.round(Events.killXp(Events.Category.MONSTER, (float)(health / Mobs.TOUGHER), data.level) * Mobs.xpFactor(Mobs.level(zombie), data.level)));
      zombie.hurt(level.damageSources().playerAttack(player), 10000.0F);
      this.check("killing a zombie pays its health, by its level (" + data.xp + ")", Mobs.level(zombie) > 0 && data.xp == due);
      this.check("warden is a boss", EntityType.WARDEN.builtInRegistryHolder().is(Events.BOSSES));
      this.check("ender dragon is a boss", EntityType.ENDER_DRAGON.builtInRegistryHolder().is(Events.BOSSES));
      this.check("wither is a boss", EntityType.WITHER.builtInRegistryHolder().is(Events.BOSSES));
      this.check("evoker is an elite", EntityType.EVOKER.builtInRegistryHolder().is(Events.ELITES));
      var cow = EntityType.COW.create(level);
      this.check("a cow pays nothing", Events.category(cow) == Events.Category.NONE);
      this.mastery(level, player, data);
      this.work(level, player, data);
      this.jobsPlus(level, player, data);
      this.hunts(level, player, data);
      this.calmRings(level, player, data);
      this.affixes(level, player, data);
      this.gearGrades(level, player, data);
      this.milestones(level, player, data);
      this.meals(level, player, data);
      this.gates(level, player, data);
      this.sealedGates(level, player, data);
      AshLordTest.run(level, player, this::check);
      this.rings(level, player, data);
      this.spire(level, player, data);
      FloorPlan.aside = true;
      this.floors(level, player, data);
      FloorPlan.aside = false;
      this.party(level, player, data);
      this.partyJoin(level, player);
      try {
         new SelfTestFriendly(level, player, this::check).run();
      } catch (ReflectiveOperationException e) {
         LOG.error("friendly fire", e);
         this.check("friendly fire could be tested", false);
      }
      try {
         new SelfTestPets(level, player, this::check).run();
      } catch (ReflectiveOperationException e) {
         LOG.error("pets", e);
         this.check("pets could be tested", false);
      }
      try {
         new SelfTestDragons(level, player, this::check).run();
      } catch (ReflectiveOperationException e) {
         LOG.error("dragons", e);
         this.check("tamed dragons could be tested", false);
      }
      new SelfTestMounts(level.getServer(), this::check).run();
      try {
         new SelfTestLore(level, player, this::check).run();
      } catch (java.io.IOException e) {
         throw new IllegalStateException(e);
      }
      this.partyMarks(level, player);
      this.families();
      this.camps(level, player);
      this.valleyRoads(player);
      this.raids(level, player, data);
      this.registry(level, player, data);
      this.guide(level, player, data);
      this.bosses(level, player, data);
      this.spawnRise(level, player, data);
      this.systemLoot(level, player, data);
      Realms.selfTest(player, this::check);
      this.check("about a third of spawner creatures are swapped for the pack's dungeon creatures", Dungeons.swaps(0.1F) && !Dungeons.swaps(0.5F)
         && Dungeons.pick(level, level.getRandom()) != null);
      this.skills(level, player, data);
      this.moreSkills(level, player, data);
      this.phase4(level, player, data);
      this.phase5(level, player, data);
      Sys.setLevel(player, 1);
      player.removeData(SoloLeveling.DATA);
   }

   private static net.minecraft.world.entity.animal.Cow target(ServerLevel level, FakePlayer player) {
      var cow = EntityType.COW.create(level);
      cow.setPos(player.getX(), player.getY(), player.getZ());
      level.addFreshEntity(cow);
      return cow;
   }

   /** Phase 4: the daily quest and jobs. */
   private void phase4(ServerLevel level, FakePlayer player, PlayerData data) {
      // ---- daily quest
      Sys.setLevel(player, 20);
      data.num("quest.set", 0);
      Quests.refresh(player, 1000L);
      this.check("the quest scales with level", Quests.goal(data, Quests.Task.SLAY) == 14 && Quests.goal(data, Quests.Task.RUN) == 1000 && Quests.goal(data, Quests.Task.ENDURE) == 30);
      Quests.advance(player, Quests.Task.SLAY, 20);
      this.check("a task stops at its goal", Quests.done(data, Quests.Task.SLAY) && Quests.progress(data, Quests.Task.SLAY) == 14);
      this.check("no reward before every task is done", !Quests.allDone(data) && !Quests.claim(player));
      Quests.onRun(player, 1000);
      Quests.advance(player, Quests.Task.ENDURE, 29);
      Quests.onDeath(new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(player, level.damageSources().generic()));
      this.check("dying starts Endure over", Quests.progress(data, Quests.Task.ENDURE) == 0 && Quests.done(data, Quests.Task.RUN));
      Quests.advance(player, Quests.Task.ENDURE, 30);
      int points = data.points, questPoints = Quests.rewardPoints(data.level);
      this.check("a daily quest gives a third of a level's stat points and never under 3, a trial a whole level's", Quests.rewardPoints(1) == 3 && Quests.rewardPoints(27) == 4 && Quests.rewardPoints(100) == 10
         && Trials.rewardPoints(10) == 7 && Trials.rewardPoints(100) == 30);
      this.check("a finished quest can be claimed", Quests.allDone(data) && Quests.claim(player));
      this.check("the claim pays points and a box", data.points == points + questPoints && Quests.claimed(data)
         && player.getInventory().countItem(ModItems.REWARD_BOX.get()) == 1);
      this.check("only once", !Quests.claim(player) && Quests.streak(data) == 1);
      Quests.refresh(player, 1000L);
      this.check("the same day changes nothing", Quests.claimed(data));
      Quests.refresh(player, 1001L);
      this.check("the next day brings a new quest", !Quests.claimed(data) && Quests.progress(data, Quests.Task.SLAY) == 0 && Quests.streak(data) == 1);
      for (Quests.Task task : Quests.Task.values()) {
         Quests.advance(player, task, 5000);
      }
      this.check("days in a row build a streak", Quests.claim(player) && Quests.streak(data) == 2);
      Quests.refresh(player, 1003L);
      this.check("a missed day ends it", Quests.streak(data) == 0);
      // Reward Boxes grow with the hunter (owner, 2026-12-24)
      boolean full = true, sized = true, plain = true, fitting = true;
      for (int lv = 1; lv <= 200; lv++) {
         BoxLoot.Step step = BoxLoot.step(lv);
         for (int n = 0; n < 10; n++) {
            java.util.List<ItemStack> loot = BoxLoot.roll((ServerLevel)player.level(), player.getRandom(), lv, player);
            full &= loot.size() >= 2 && loot.stream().noneMatch(ItemStack::isEmpty);
            sized &= loot.stream().allMatch(s -> s.getCount() <= s.getMaxStackSize());
            plain &= lv < Rank.C.level || loot.stream().noneMatch(s -> s.is(Items.IRON_INGOT) || s.is(Items.GOLD_INGOT) || s.is(Items.GOLDEN_CARROT));
         }
         fitting &= lv >= step.level() && BoxLoot.grade(step, player.getRandom()).ordinal() <= Rank.S.ordinal();
      }
      this.check("a Reward Box is never empty, at any level, and no stack is too big", full && sized);
      this.check("no iron, gold or carrots from a Reward Box once a hunter is rank C", plain && fitting);
      boolean grows = BoxLoot.STEPS.size() == 7 && BoxLoot.step(1).level() == 1 && BoxLoot.step(79).level() == 60 && BoxLoot.step(100).level() == 100 && BoxLoot.step(200).level() == 100;
      for (int i = 1; i < BoxLoot.STEPS.size(); i++) {
         BoxLoot.Step low = BoxLoot.STEPS.get(i - 1), high = BoxLoot.STEPS.get(i);
         grows &= high.level() > low.level() && high.finds() >= low.finds() && high.graded() >= low.graded() && high.metal().ordinal() >= low.metal().ordinal()
            && high.grade().ordinal() >= low.grade().ordinal() && high.endgame() >= low.endgame() && high.vial() >= low.vial() && high.supreme() >= low.supreme()
            && high.rune() > low.rune() && high.gear() >= low.gear() && high.scroll() >= low.scroll();
      }
      this.check("a Reward Box is better at every rank and again from level 100", grows);
      // the last box of a stack, opened as a player opens it: its first find lands in the emptied hand and has to stay there (2.85.1)
      java.util.List<ItemStack> bag = new java.util.ArrayList<>();
      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         bag.add(player.getInventory().getItem(i).copy());
      }
      int chosen = player.getInventory().selected, kept = 0;
      for (int n = 0; n < 20; n++) {
         player.getInventory().clearContent();
         player.getInventory().selected = 0;
         ItemStack box = new ItemStack(ModItems.REWARD_BOX.get());
         player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, box);
         player.gameMode.useItem(player, player.level(), box, net.minecraft.world.InteractionHand.MAIN_HAND);
         ItemStack first = player.getMainHandItem();
         kept += !first.isEmpty() && !first.is(ModItems.REWARD_BOX.get()) ? 1 : 0;
      }
      player.getInventory().clearContent();
      for (int i = 0; i < bag.size(); i++) {
         player.getInventory().setItem(i, bag.get(i));
      }
      player.getInventory().selected = chosen;
      this.check("the last Reward Box of a stack loses none of its loot (" + kept + " of 20)", kept == 20);

      // ---- jobs
      Sys.setLevel(player, 39);
      this.check("no job before level 40", !Jobs.beginTrial(player, Jobs.Job.BERSERKER));
      Sys.setLevel(player, 40);
      double damageBefore = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      this.check("the trial begins at 40", Jobs.beginTrial(player, Jobs.Job.BERSERKER) && Jobs.trial(data) == Jobs.Job.BERSERKER && Jobs.of(data) == Jobs.Job.NONE);
      for (int i = 0; i < Jobs.TRIAL_KILLS; i++) {
         Jobs.onKill(player, Events.Category.MONSTER);
      }
      this.check("kills alone don't pass it", Jobs.of(data) == Jobs.Job.NONE && Jobs.trialKills(data) == Jobs.TRIAL_KILLS);
      Jobs.onKill(player, Events.Category.ELITE);
      Jobs.onKill(player, Events.Category.BOSS);
      this.check("two elites finish the trial", Jobs.of(data) == Jobs.Job.BERSERKER && Jobs.trial(data) == Jobs.Job.NONE);
      double base = player.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
      this.check("Berserker: +10% damage", Math.abs(player.getAttributeValue(Attributes.ATTACK_DAMAGE) - damageBefore - base * 0.10) < 1.0E-6);
      this.check("a job is for life", !Jobs.beginTrial(player, Jobs.Job.MAGE));
      var cow = target(level, player);
      player.setHealth(player.getMaxHealth() / 2.0F);
      var rage = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(cow,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().playerAttack(player), 10.0F));
      Jobs.onHit(rage);
      this.check("Berserker rage at half health (" + rage.getAmount() + ")", Math.abs(rage.getAmount() - 11.25F) < 0.01F);
      player.setHealth(player.getMaxHealth());
      cow.discard();
      float manaBefore = Sys.maxMana(data);
      Jobs.grant(player, Jobs.Job.MAGE);
      this.check("changing job takes the old bonus away", Math.abs(player.getAttributeValue(Attributes.ATTACK_DAMAGE) - damageBefore) < 1.0E-6);
      this.check("Mage: +25% mana, cheaper skills", Math.abs(Sys.maxMana(data) - manaBefore * 1.25F) < 0.01F && Jobs.manaCostFactor(data) == 0.8F);
      double armor = player.getAttributeValue(Attributes.ARMOR);
      Jobs.grant(player, Jobs.Job.GUARDIAN);
      this.check("Guardian: +6 armour", Math.abs(player.getAttributeValue(Attributes.ARMOR) - armor - 6.0) < 1.0E-6);
      Jobs.grant(player, Jobs.Job.BLADE_DANCER);
      this.check("Blade Dancer: +2 combo hits", Jobs.comboBonus(data) == 2);

      // ---- the Job Change Rune
      this.check("no second job without a rune", !Jobs.beginTrial(player, Jobs.Job.RANGER));
      this.check("a Job Change Rune opens the choice, once", Jobs.absorbChange(player) && Jobs.changing(data) && !Jobs.absorbChange(player));
      int levelNow = data.level;
      data.level = Math.max(levelNow, Jobs.JOB_LEVEL);
      this.check("the job held can't be taken again; another's trial begins, and the old job stays meanwhile", !Jobs.beginTrial(player, Jobs.Job.BLADE_DANCER)
         && Jobs.beginTrial(player, Jobs.Job.RANGER) && Jobs.of(data) == Jobs.Job.BLADE_DANCER && Jobs.trial(data) == Jobs.Job.RANGER);
      for (int i = 0; i < Jobs.TRIAL_KILLS; i++) {
         Jobs.onKill(player, i < Jobs.TRIAL_ELITES ? Events.Category.ELITE : Events.Category.MONSTER);
      }
      this.check("the trial passed, the new job takes the old one's place", Jobs.of(data) == Jobs.Job.RANGER && !Jobs.changing(data) && Jobs.comboBonus(data) == 0
         && !Jobs.beginTrial(player, Jobs.Job.MAGE));
      data.level = levelNow;
      Jobs.grant(player, Jobs.Job.NONE);
      this.check("a hunter without a job has nothing to change", !Jobs.absorbChange(player));

      // ---- the Summoner job is gone: its holders choose again
      data.num("job", 6);
      data.extra.put("shades", new net.minecraft.nbt.ListTag());
      this.check("a Summoner from an old save has no job", Jobs.of(data) == Jobs.Job.NONE);
      this.check("and is set free to choose again", Jobs.retireSummoner(player) && data.num("job") == 0 && !data.extra.contains("shades") && !Jobs.retireSummoner(player));
      Jobs.grant(player, Jobs.Job.NONE);
   }

   /** Phase 5: enemy levels, posture and stagger, dodge, parry, rank trials. */
   private void phase5(ServerLevel level, FakePlayer player, PlayerData data) {
      // ---- enemy levels
      this.check("enemies have the land's level whatever the hunter's; only land without one follows the hunter", Mobs.levelFor(50, 30000.0, false, false, Events.Category.MONSTER) == 1
         && Mobs.levelFor(200, 26000.0, false, false, Events.Category.MONSTER) == 13 && Mobs.levelFor(50, -1.0, false, false, Events.Category.MONSTER) == 50);
      this.check("the land nearer the centre, the End and bosses run higher", Mobs.levelFor(5, 9000.0, false, false, Events.Category.MONSTER) == 66
         && Mobs.levelFor(200, 0.0, false, true, Events.Category.BOSS) == 58 && Mobs.levelFor(200, -1.0, false, true, Events.Category.MONSTER) == 50 && Mobs.levelFor(100, 30000.0, true, false, Events.Category.ELITE) == 12
         && Mobs.levelFor(1, 0.0, false, false, Events.Category.MONSTER) == 100);
      var small = net.minecraft.resources.ResourceLocation.parse("grimoireofgaia:behender");
      this.check("in the open End creatures of other mods stay out, Saint's Dragons and endermen do not", !EndSpawns.allowed(small, false, true)
         && !EndSpawns.allowed(small, false, false) && EndSpawns.allowed(net.minecraft.resources.ResourceLocation.parse("saintsdragons:any"), false, true) && EndSpawns.room(3, 1) && !EndSpawns.room(4, 1) && EndSpawns.room(7, 2) && !EndSpawns.room(4, 0) && EndSpawns.allowed(net.minecraft.world.entity.EntityType.ENDERMAN, true)
         && !EndSpawns.allowed(net.minecraft.world.entity.EntityType.ZOMBIE, true) && EndSpawns.allowed(net.minecraft.world.entity.EntityType.ZOMBIE, false));
      this.check("a farm's drop leaves an enderman of any level a fortieth of its health", EndSpawns.fall(39.0F, 0) == 39.0F && Math.abs(EndSpawns.fall(39.0F, 1) - 78.0F) < 1.0E-4
         && Math.abs(EndSpawns.fall(39.0F, 55) / (40.0 * Mobs.healthFactor(55, false)) - 39.0 / 40.0) < 1.0E-5);
      var zombie = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
      zombie.moveTo(player.getX() + 2.0, player.getY(), player.getZ(), 0.0F, 0.0F);
      double health = zombie.getMaxHealth();
      double damage = zombie.getAttributeValue(Attributes.ATTACK_DAMAGE);
      Mobs.setLevel(zombie, 41);
      this.check("level 41: 11.6 times the health, 2.2 times the damage (" + zombie.getMaxHealth() + ")", Mobs.level(zombie) == 41 && Math.abs(zombie.getMaxHealth() - health * 11.6) < 0.01
         && Math.abs(zombie.getAttributeValue(Attributes.ATTACK_DAMAGE) - damage * 2.2) < 0.01 && zombie.getHealth() == zombie.getMaxHealth());
      Mobs.setLevel(zombie, 1);
      this.check("setting the level again doesn't stack, and level 1 has twice the game's health", Math.abs(zombie.getMaxHealth() - health * 2.0) < 0.01);
      var summoned = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
      summoned.moveTo(player.getX() + 3.0, player.getY(), player.getZ(), 0.0F, 0.0F);
      level.addFreshEntity(summoned);
      summoned.addTag("sl_test_moblevel");
      level.getServer().getCommands().performPrefixedCommand(level.getServer().createCommandSourceStack().withSuppressedOutput(), "system moblevel @e[tag=sl_test_moblevel] 51");
      this.check("/system moblevel sets a creature's level and health (" + summoned.getMaxHealth() + ")", Mobs.level(summoned) == 51 && Math.abs(summoned.getMaxHealth() - health * 14.0 * 1.01) < 0.01);
      this.check("the climb gets steep: the same to 50, then 2.05 times the health at 75, 3.1 at 100, 7.3 at 200, bosses the same",
         Math.abs(Mobs.healthFactor(50, false) - 2.0 * (1.0 + 0.12 * 49)) < 1.0E-9 && Math.abs(Mobs.healthFactor(75, false) / 19.76 - 2.05) < 1.0E-6 && Mobs.healthFactor(75, true) == Mobs.healthFactor(75, false)
         && Math.abs(Mobs.healthFactor(100, true) / 25.76 - 3.1) < 1.0E-6 && Math.abs(Mobs.healthFactor(200, true) / 49.76 - 7.3) < 1.0E-6
         && Math.abs(Mobs.monsterDamage(50) - Mobs.damageBonus(50)) < 1.0E-9 && Math.abs((1.0 + Mobs.monsterDamage(100)) / (1.0 + Mobs.damageBonus(100)) - 1.24) < 1.0E-6);
      var golem = net.minecraft.world.entity.EntityType.IRON_GOLEM.create(level);
      Mobs.setLevel(golem, 10); // at 50 it would pass the bare game's limit of 1,024
      this.check("a golem is a guard: it grows with its level, but pays nothing", Guards.is(golem) && !Guards.is(summoned) && Events.category(golem) == Events.Category.NONE
         && Math.abs(golem.getMaxHealth() - 100.0 * Mobs.healthFactor(10, false)) < 0.1);
      this.check("every 25 levels is a jump", Mobs.healthFactor(75, false) / Mobs.healthFactor(74, false) > 1.6 && Mobs.healthFactor(100, false) / Mobs.healthFactor(99, false) > 1.3);
      this.check("defence: none at 49, a tenth at 50, a fifth at 100, never past 40%", Mobs.defence(49) == 0.0 && Mobs.defence(50) == 0.10
         && Math.abs(Mobs.defence(100) - 0.20) < 1.0E-9 && Mobs.defence(999) == 0.40);
      this.check("Guardbreaker V ignores 60% of it", Math.abs(Mobs.defence(100, 5) - 0.08) < 1.0E-9);
      var breaker = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SWORD);
      var guardbreaker = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(Mobs.GUARDBREAKER_KEY);
      breaker.enchant(guardbreaker, 5);
      this.check("Guardbreaker loads, fits swords and is read from the weapon", guardbreaker.value().canEnchant(breaker) && Mobs.guardbreaker(breaker, level.registryAccess()) == 5
         && !guardbreaker.value().canEnchant(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_HELMET)));
      // every staff of every mod that is there; with -PwithSpells also the expansion's own and the Wizards'
      var staffs = net.minecraft.core.registries.BuiltInRegistries.ITEM.stream().map(net.minecraft.world.item.ItemStack::new).filter(s -> Mastery.of(s) == Mastery.Weapon.STAFF).toList();
      var fits = staffs.stream().filter(s -> guardbreaker.value().canEnchant(s) || s.supportsEnchantment(guardbreaker)).toList();
      var works = staffs.stream().filter(s -> {
         s.enchant(guardbreaker, 5);
         return Mobs.guardbreaker(s, level.registryAccess()) != 0;
      }).toList();
      this.check("Guardbreaker fits no staff, and does nothing on one that has it (" + staffs.size() + " staffs; fits " + fits + ", works " + works + ")", fits.isEmpty() && works.isEmpty()
         && (!net.neoforged.fml.ModList.get().isLoaded("sgexpansion") || !staffs.isEmpty()));
      var past = new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SWORD);
      past.enchant(guardbreaker, 200);
      this.check("Guardbreaker works past its limit: levels up to 200 are read, each ignores more, never all",
         Mobs.guardbreaker(past, level.registryAccess()) == 200 && Math.abs(Mobs.guardbreakerShare(5) - 0.60) < 1.0E-9
         && Math.abs(Mobs.guardbreakerShare(10) - 0.789) < 0.001
         && java.util.stream.IntStream.range(0, 100).allMatch(n -> Mobs.guardbreakerShare(n + 1) > Mobs.guardbreakerShare(n)) && Mobs.guardbreakerShare(255) <= 1.0);
      var hand = player.getMainHandItem();
      Mobs.setLevel(summoned, 100);
      float[] taken = new float[2];
      for (int n = 0; n < 2; n++) {
         player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, n == 0 ? new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.NETHERITE_SWORD) : breaker);
         var cut = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(summoned,
            new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().playerAttack(player), 10.0F));
         Mobs.onLevelledDamage(cut);
         taken[n] = cut.getAmount();
      }
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, hand);
      this.check("a level 100 monster takes 80% of a blow, 92% from Guardbreaker V (" + taken[0] + ", " + taken[1] + ")", Math.abs(taken[1] / taken[0] - 0.92F / 0.80F) < 1.0E-4);
      summoned.discard();
      this.check("a rolled level runs from 80% to 140% of its place", Mobs.rollLevel(50, 0.0F, 1.0F) == 40 && Mobs.rollLevel(50, 0.5F, 1.0F) == 55 && Mobs.rollLevel(50, 1.0F, 1.0F) == 70);
      this.check("a surge is far above it, and levels stay in range", Mobs.rollLevel(50, 0.5F, 0.0F) == 88 && Mobs.rollLevel(1, 0.0F, 1.0F) == 1
         && Mobs.rollLevel(900, 1.0F, 0.0F) == Mobs.MAX_LEVEL);
      this.check("creatures go to level 999; damage climbs slower past 100", Mobs.MAX_LEVEL == 999 && Math.abs(Mobs.damageBonus(100) - 2.97) < 1.0E-6
         && Math.abs(Mobs.damageBonus(999) - 11.96) < 1.0E-6);
      this.check("XP follows the level gap", Mobs.xpFactor(30, 20) == 1.4F && Mobs.xpFactor(10, 40) == 0.4F && Mobs.xpFactor(90, 10) == 2.0F && Mobs.xpFactor(0, 50) == 1.0F);
      level.addFreshEntity(zombie);
      this.check("a levelled creature keeps its level on joining", Mobs.level(zombie) == 1);
      var fresh = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
      fresh.moveTo(player.getX() + 3.0, player.getY(), player.getZ(), 0.0F, 0.0F);
      level.addFreshEntity(fresh);
      this.check("a hostile creature gets a level on joining (" + Mobs.level(fresh) + ")", Mobs.level(fresh) >= 1);
      var cow = target(level, player);
      this.check("a cow gets none", Mobs.level(cow) == 0);
      fresh.discard();

      // ---- posture
      float max = Combat.maxPosture(zombie);
      this.check("a zombie's posture is 39, by its doubled health (" + max + ")", Math.abs(max - 39.0F) < 0.01F);
      Combat.addPosture(zombie, 10.0F, player);
      this.check("hits build posture", Combat.posture(zombie) == 10.0F && !Combat.staggered(zombie) && zombie.getData(Mobs.POSTURE) == 26);
      Combat.addPosture(zombie, 30.0F, player);
      this.check("a full bar staggers", Combat.staggered(zombie) && zombie.getData(Mobs.POSTURE) == Combat.STAGGERED
         && zombie.getAttributeValue(Attributes.MOVEMENT_SPEED) == 0.0);
      var bite = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(zombie), 4.0F));
      Combat.onIncoming(bite);
      this.check("the staggered can't strike", bite.isCanceled());
      var blow = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(zombie,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().playerAttack(player), 10.0F));
      Combat.onIncoming(blow);
      this.check("and take 1.75 times as much", blow.getAmount() == 17.5F);
      zombie.invulnerableTime = 0;
      zombie.setHealth(zombie.getMaxHealth());
      zombie.hurt(level.damageSources().playerAttack(player), 1.0F);
      this.check("one hit uses the stagger up: it is free again and its posture empty", zombie.isAlive() && !Combat.staggered(zombie) && Combat.posture(zombie) == 0.0F
         && Combat.struckNow(zombie) && zombie.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.0);
      var after = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(zombie,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().playerAttack(player), 10.0F));
      Combat.onIncoming(after);
      this.check("the hit after it is an ordinary one", after.getAmount() == 10.0F);
      Combat.addPosture(zombie, 500.0F, player);
      this.check("a full bar staggers it again", Combat.staggered(zombie));
      Combat.endStagger(zombie);
      this.check("the stagger ends", !Combat.staggered(zombie) && zombie.getData(Mobs.POSTURE) == 0 && zombie.getAttributeValue(Attributes.MOVEMENT_SPEED) > 0.0);
      this.check("blunt weapons break posture fastest", Combat.weaponFactor(Mastery.Weapon.BLUNT) > Combat.weaponFactor(Mastery.Weapon.AXE)
         && Combat.weaponFactor(Mastery.Weapon.AXE) > Combat.weaponFactor(Mastery.Weapon.SWORD) && Combat.weaponFactor(Mastery.Weapon.BOW) < 1.0F);
      Combat.addPosture(cow, 500.0F, player);
      this.check("a cow can be staggered too", Combat.staggered(cow));
      Combat.endStagger(cow);
      cow.discard();

      // ---- combat harmony (owner, 2026-12-19): boss tuning file, Better Combat categories, spell power
      try (var reader = level.getServer().getResourceManager().openAsReader(BossCombat.FILE)) {
         BossCombat.load(net.minecraft.util.GsonHelper.parse(reader));
      } catch (Exception e) {
         BossCombat.load(new com.google.gson.JsonObject());
      }
      var ignis = BossCombat.line(net.minecraft.resources.ResourceLocation.parse("cataclysm:ignis"));
      this.check("the boss tuning sheet lists 21 bosses at the built numbers (" + BossCombat.listed() + ")", BossCombat.listed() == 21
         && ignis != null && ignis.posture() == 1.5F && ignis.staggerTicks() == Combat.BOSS_STAGGER_TICKS && ignis.staggerable());
      var warden = net.minecraft.world.entity.EntityType.WARDEN.create(level);
      this.check("a boss with no line keeps the built posture and stagger (" + Combat.maxPosture(warden) + ")",
         Math.abs(Combat.maxPosture(warden) - 472.5F) < 0.01F && Combat.staggerTicks(warden) == Combat.BOSS_STAGGER_TICKS
         && Combat.staggerTicks(zombie) == Combat.STAGGER_TICKS);
      var tuned = new com.google.gson.JsonObject();
      var bosses = new com.google.gson.JsonObject();
      var line = new com.google.gson.JsonObject();
      line.addProperty("posture", 2.0F);
      line.addProperty("stagger_seconds", 1.0F);
      bosses.add("minecraft:zombie", line);
      tuned.add("bosses", bosses);
      BossCombat.load(tuned);
      this.check("a line sets a creature's posture and stagger", Math.abs(Combat.maxPosture(zombie) - 78.0F) < 0.01F && Combat.staggerTicks(zombie) == 20);
      line.addProperty("staggerable", false);
      BossCombat.load(tuned);
      Combat.addPosture(zombie, 500.0F, player);
      this.check("a creature marked not staggerable takes no posture", !Combat.staggered(zombie) && Combat.posture(zombie) == 0.0F);
      try (var reader = level.getServer().getResourceManager().openAsReader(BossCombat.FILE)) {
         BossCombat.load(net.minecraft.util.GsonHelper.parse(reader));
      } catch (Exception e) {
         BossCombat.load(new com.google.gson.JsonObject());
      }
      this.check("Better Combat categories name weapons", BetterCombatLink.weaponOf("claymore") == Mastery.Weapon.SWORD
         && BetterCombatLink.weaponOf("heavy_axe") == Mastery.Weapon.AXE && BetterCombatLink.weaponOf("glaive") == Mastery.Weapon.POLEARM
         && BetterCombatLink.weaponOf("mace") == Mastery.Weapon.BLUNT && BetterCombatLink.weaponOf("twin_blade") == Mastery.Weapon.DUAL
         && BetterCombatLink.weaponOf("sickle") == Mastery.Weapon.DAGGER && BetterCombatLink.weaponOf("staff") == null
         && BetterCombatLink.weaponOf(null) == null);
      this.check("without Better Combat no hit is a finisher", !BetterCombatLink.finisher(player));
      long schools = Stat.INTELLIGENCE.bonuses.stream().filter(b -> b.attribute().startsWith("spell_power:") && !b.attribute().endsWith("haste")
         && b.operation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL).count();
      long mage = Jobs.Job.MAGE.bonuses.stream().filter(b -> b.attribute().startsWith("spell_power:") && b.operation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL).count();
      this.check("Intelligence and the Mage multiply all 14 spell schools (" + schools + ", " + mage + ")", schools == 14 && mage == 14);

      // ---- dodge
      long now = level.getGameTime();
      Sys.respec(player);
      data.num("stamina.used", 0);
      data.time("stamina.t", 0L);
      this.check("stamina starts full, a dodge costs 25", Combat.stamina(data, now) == 100.0F && Combat.dodgeCost(data) == 25);
      player.setOnGround(false);
      this.check("no dodge in the air", !Combat.dodge(player, 0));
      player.setOnGround(true);
      player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
      Skills.IFRAMES.remove(player.getUUID());
      this.check("a dodge dashes", Combat.dodge(player, 180) && player.getDeltaMovement().horizontalDistance() > 0.9 && Combat.stamina(data, now) == 75.0F);
      var graze = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(zombie), 4.0F));
      Skills.onDamage(graze);
      this.check("nothing hits mid-dodge", graze.isCanceled());
      this.check("no second dodge straight away", !Combat.dodge(player, 0));
      this.check("stamina waits, then returns", Combat.stamina(data, now + Combat.REGEN_DELAY) == 75.0F && Combat.stamina(data, now + Combat.REGEN_DELAY + 10) == 81.0F
         && Combat.stamina(data, now + 2000L) == 100.0F);
      data.num("stamina.used", 90);
      data.time("stamina.t", now - 15L);
      this.check("no dodge without the stamina", !Combat.dodge(player, 0));
      data.points = Math.max(data.points, 270);
      Sys.allocate(player, Stat.AGILITY, 60);
      this.check("Agility makes it cheaper", Combat.dodgeCost(data) == 15);
      // ---- air step, plunge
      data.num("stamina.used", 0);
      data.time("stamina.t", 0L);
      player.setOnGround(true);
      this.check("no air step from the ground", !Combat.airStep(player, 0));
      player.setOnGround(false);
      player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
      this.check("an air step lifts and pushes, for 15 stamina", Combat.airStep(player, 0) && player.getDeltaMovement().y > 0.6
         && player.getDeltaMovement().horizontalDistance() > 0.45 && Combat.stamina(data, level.getGameTime()) == 85.0F);
      this.check("one air step a leap", !Combat.airStep(player, 0));
      var landing = new net.neoforged.neoforge.event.entity.living.LivingFallEvent(player, 30.0F, 1.0F);
      Combat.onFall(landing);
      this.check("the landing after an air step costs no fall damage", landing.getDamageMultiplier() == 0.0F);
      player.setOnGround(true);
      Combat.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
      player.setOnGround(false);
      player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
      this.check("landing gives it back; with no direction it goes straight up", Combat.airStep(player, 360) && player.getDeltaMovement().horizontalDistance() < 1.0E-6);
      player.setOnGround(true);
      Combat.onPlayerTick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(player));
      this.check("a plunge hits harder the further it fell", Combat.plungeDamage(10.0F, 0.0) == 6.0F && Math.abs(Combat.plungeDamage(10.0F, 6.0) - 12.0F) < 1.0E-4F
         && Combat.plungeDamage(10.0F, 50.0) == 20.0F);
      var dummy = EntityType.HUSK.create(level);
      dummy.moveTo(player.getX() + 2.0, player.getY(), player.getZ(), 0.0F, 0.0F);
      level.addFreshEntity(dummy);
      Mobs.setLevel(dummy, 60);
      float dummyHealth = dummy.getHealth();
      zombie.setInvulnerable(true);
      int struck = Combat.land(player, 8.0);
      zombie.setInvulnerable(false);
      this.check("the landing hits what stands around it (" + struck + ", " + (dummyHealth - dummy.getHealth()) + ")", struck >= 1 && dummy.getHealth() < dummyHealth
         && !Combat.plunging(player));
      dummy.discard();
      // ---- slide, launcher
      data.num("stamina.used", 0);
      data.time("stamina.t", 0L);
      player.setOnGround(true);
      player.setSprinting(true);
      player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
      this.check("a sprinting dodge forwards is a slide, and faster", Combat.slides(player, 0) && !Combat.slides(player, 180) && Combat.dodge(player, 0)
         && player.getDeltaMovement().horizontalDistance() > 1.25);
      player.setSprinting(false);
      this.check("without the sprint it is a dodge", !Combat.slides(player, 0));
      var thrown = EntityType.HUSK.create(level);
      thrown.moveTo(player.getX(), player.getY(), player.getZ() + 2.0, 0.0F, 0.0F);
      level.addFreshEntity(thrown);
      Mobs.setLevel(thrown, 60);
      float postureWas = Combat.posture(thrown);
      player.setYRot(0.0F);
      this.check("a slide bowls into what stands ahead", Combat.bowl(player, 0.0) >= 1 && Combat.posture(thrown) > postureWas);
      Combat.endStagger(thrown);
      data.num("stamina.used", 0);
      data.time("stamina.t", 0L);
      data.time("launch.cd", 0L);
      this.check("a launcher throws the creature up, for 20 stamina", Combat.launcher(player, thrown) && thrown.getDeltaMovement().y > 0.8 && Combat.juggled(thrown)
         && Combat.stamina(data, level.getGameTime()) == 80.0F);
      this.check("and not again at once", !Combat.launcher(player, thrown));
      var airHit = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(thrown,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().playerAttack(player), 10.0F));
      Combat.onJuggle(airHit);
      this.check("a thrown creature takes a quarter more in the air", airHit.getAmount() == 12.5F);
      thrown.setOnGround(true);
      var groundHit = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(thrown,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().playerAttack(player), 10.0F));
      Combat.onJuggle(groundHit);
      this.check("and the usual once it lands", groundHit.getAmount() == 10.0F);
      thrown.discard();
      data.time("launch.cd", 0L);
      Skills.IFRAMES.remove(player.getUUID());

      // ---- parry
      data.time("parry.cd", 0L);
      data.time("parry.until", 0L);
      var unguarded = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(zombie), 4.0F));
      Combat.onIncoming(unguarded);
      this.check("an unguarded blow lands", !unguarded.isCanceled());
      this.check("the guard goes up", Combat.parry(player) && !Combat.parry(player));
      var turned = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(zombie), 4.0F));
      Combat.onIncoming(turned);
      this.check("a timed parry turns the blow", turned.isCanceled());
      this.check("and shakes the attacker", Math.abs(Combat.posture(zombie) - max * Combat.PARRY_POSTURE) < 0.01F);
      var second = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(zombie), 4.0F));
      Combat.onIncoming(second);
      this.check("one parry, one blow", !second.isCanceled());
      data.time("parry.cd", 0L);
      Combat.parry(player);
      var fall = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().fall(), 4.0F));
      Combat.onIncoming(fall);
      this.check("a fall can't be parried", !fall.isCanceled());
      data.time("parry.until", 0L);
      zombie.discard();

      // ---- rank trials
      Sys.respec(player);
      Sys.setLevel(player, 9);
      this.check("a set level brings its rank", Sys.rank(data) == Rank.E && Trials.next(data) == null && !Trials.begin(player));
      data.level = 12;
      this.check("the level no longer hands out the rank", Sys.rank(data) == Rank.E && Trials.next(data) == Rank.D);
      level.getServer().setDifficulty(net.minecraft.world.Difficulty.NORMAL, true);
      this.check("the trial begins", Trials.begin(player) && Trials.active(player) && data.num("trial.wave") == 1 && data.num("trial.left") == Trials.waveSize(Rank.D));
      this.check("its enemies are of the new rank", Trials.wave(player).size() == 4 && Mobs.level(Trials.wave(player).getFirst()) == Rank.D.level
         && Trials.isTrialMob(Trials.wave(player).getFirst()));
      this.check("only one trial at a time", !Trials.begin(player));
      for (int wave = 1; wave <= Trials.WAVES; wave++) {
         this.check("wave " + wave + " is running", data.num("trial.wave") == wave && Sys.rank(data) == Rank.E);
         if (wave == Trials.WAVES) {
            this.check("the last wave has a champion", Trials.wave(player).getFirst().hasCustomName() && Mobs.level(Trials.wave(player).getFirst()) == Rank.D.level + 5);
         }
         for (var mob : Trials.wave(player)) {
            mob.kill();
         }
         Trials.stepNow(player);
      }
      int pointsBefore = data.points;
      this.check("three waves cleared: rank D", Sys.rank(data) == Rank.D && !Trials.active(player) && data.num("trial.wave") == 0);
      data.level = 30;
      this.check("rank C is closed until some boss raid is cleared", Trials.needsBossRaid(data, Rank.C) && !Trials.needsBossRaid(data, Rank.D) && !Trials.begin(player)
         && !Trials.active(player));
      data.num("raid.boss.best", Rank.E.ordinal() + 1);
      this.check("any boss raid opens C, but B asks for one of its own rank", !Trials.needsBossRaid(data, Rank.C) && Trials.needsBossRaid(data, Rank.B));
      data.num("raid.boss.best", Rank.B.ordinal() + 1);
      this.check("a cleared B-rank boss raid opens C and B, not A", !Trials.needsBossRaid(data, Rank.C) && !Trials.needsBossRaid(data, Rank.B) && Trials.needsBossRaid(data, Rank.A));
      this.check("the next trial is C", Trials.next(data) == Rank.C && Trials.begin(player));
      var left = Trials.wave(player);
      player.setPos(player.getX() + 100.0, player.getY(), player.getZ());
      Trials.stepNow(player);
      player.setPos(player.getX() - 100.0, player.getY(), player.getZ());
      this.check("walking away fails it", !Trials.active(player) && Sys.rank(data) == Rank.D && left.stream().noneMatch(m -> m.isAlive() && !m.isRemoved()));
      this.check("no retry straight away", !Trials.begin(player));
      data.time("trial.retry", 0L);
      PlayerData old = new PlayerData();
      old.level = 45;
      Trials.grandfather(old);
      this.check("old hunters keep the rank their level earned", Sys.rank(old) == Rank.B && Trials.next(old) == null);
   }

   /** Phase 3: unlocks, slots, casting, costs, levels, runes and passives. */
   private void skills(ServerLevel level, FakePlayer player, PlayerData data) {
      Skills.Skill q = Skills.Skill.QUICKSTEP;
      // a clean slate: rewards now grow with the level, so earlier checks may have levelled this hunter and filled slots
      data.extra = new net.minecraft.nbt.CompoundTag();
      Sys.setLevel(player, 4);
      Skills.fillSlots(player, 1);
      this.check("no skill before level 5", Skills.level(data, q) == 0 && Skills.slot(data, 0) == null && !Skills.cast(player, q));
      Sys.setLevel(player, 30);
      Skills.fillSlots(player, 4);
      this.check("the first four skills fill the slots (" + Skills.slot(data, 0) + " " + Skills.slot(data, 1) + " " + Skills.slot(data, 2) + " " + Skills.slot(data, 3) + ")",
         Skills.slot(data, 0) == q && Skills.slot(data, 1) == Skills.Skill.GRASP
         && Skills.slot(data, 2) == Skills.Skill.REND && Skills.slot(data, 3) == Skills.Skill.DREAD);
      Skills.assign(player, 0, Skills.Skill.VEIL.ordinal());
      this.check("assigning replaces the slot", Skills.slot(data, 0) == Skills.Skill.VEIL);
      Skills.assign(player, 0, Skills.Skill.GRASP.ordinal());
      this.check("a skill moved from another slot swaps", Skills.slot(data, 0) == Skills.Skill.GRASP && Skills.slot(data, 1) == Skills.Skill.VEIL);
      Skills.assign(player, 1, -1);
      this.check("a slot can be emptied", Skills.slot(data, 1) == null);
      Skills.assign(player, 0, q.ordinal());
      data.mana = 10.0F;
      this.check("no cast without the mana", !Skills.cast(player, 0));
      data.mana = 100.0F;
      this.check("Quickstep casts", Skills.cast(player, 0) && data.mana == 85.0F);
      this.check("it moves the player", player.getDeltaMovement().horizontalDistance() > 1.0);
      this.check("it is on cooldown", Skills.cooldownLeft(data, q, level.getGameTime()) == q.cooldown && !Skills.cast(player, 0));
      var blow = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().generic(), 5.0F));
      Skills.onDamage(blow);
      this.check("nothing hurts mid-step", blow.isCanceled());
      this.check("one use counted", Skills.uses(data, q) == 1);
      data.num("skill.quickstep.uses", Skills.usesFor(1) - 1);
      data.time("cd.quickstep", 0L);
      Skills.cast(player, 0);
      this.check("15 uses: level 2", Skills.level(data, q) == 2 && Skills.uses(data, q) == 0);
      data.num("skill.quickstep.lvl", 4);
      this.check("level 5 needs a rune", Skills.level(data, q) == 5 && !Skills.upgrade(player, q));
      data.num("runes", 1);
      this.check("a rune buys level 6", Skills.upgrade(player, q) && Skills.level(data, q) == 6 && Skills.runes(data) == 0);
      data.time("cd.quickstep", 0L);
      int uses = Skills.uses(data, q);
      Skills.cast(player, 0);
      this.check("use no longer levels past 5", Skills.level(data, q) == 6 && Skills.uses(data, q) == uses);

      // two bars of four: a loadout saved with one bar is set 1, the set key swaps, set 2 casts from slots 4 to 7
      int[] saved = new int[Skills.SLOTS];
      for (int i = 0; i < Skills.SLOTS; i++) {
         saved[i] = data.num("slot." + i);
      }
      data.extra.remove("skillset");
      for (int i = 0; i < Skills.SLOTS; i++) {
         data.num("slot." + i, i < Skills.BAR ? Skills.Skill.values()[i].ordinal() + 1 : 0);
      }
      this.check("an old four-slot loadout is set 1, as it was", Skills.activeSet(data) == 0 && Skills.slot(data, Skills.barSlot(data, 2)) == Skills.Skill.REND
         && Skills.slot(data, 4) == null);
      Skills.assign(player, 6, q.ordinal());
      this.check("a skill can sit in set 2", Skills.slot(data, 6) == q);
      Skills.assign(player, 7, q.ordinal());
      this.check("and moves within set 2 like in set 1", Skills.slot(data, 7) == q && Skills.slot(data, 6) == null);
      Skills.assign(player, Skills.SLOTS, Skills.Skill.TEMPEST.ordinal());
      this.check("there is no ninth slot", Skills.slot(data, Skills.SLOTS) == null);
      Actions.handle(player, Actions.SKILL_SET, 0, 0);
      this.check("the set key swaps to set 2", Skills.activeSet(data) == 1 && Skills.barSlot(data, 3) == 7);
      data.mana = 100.0F;
      data.time("cd.quickstep", 0L);
      this.check("the fourth key now casts set 2's fourth slot", Skills.cast(player, Skills.barSlot(data, 3)) && Skills.cooldownLeft(data, q, level.getGameTime()) > 0L);
      Skills.swapSet(player);
      this.check("and back to set 1", Skills.activeSet(data) == 0 && Skills.barSlot(data, 3) == 3);
      for (int i = 0; i < Skills.SLOTS; i++) {
         data.num("slot." + i, saved[i]);
      }
      data.time("cd.quickstep", 0L);
      player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);

      // Grasp pulls and hurts what the player looks at. In the open air the other skill checks use: at the origin the
      // Spire's blocks could stand between (these two checks failed in about 2 runs of 5)
      net.minecraft.world.phys.Vec3 graspHome = player.position();
      player.moveTo(MORE_SKILLS_CHUNK * 16 + 8.5, level.getMaxBuildHeight() - 40.0, MORE_SKILLS_CHUNK * 16 + 8.5, 0.0F, 0.0F);
      var cow = target(level, player);
      cow.setPos(player.getX(), player.getY(), player.getZ() + 6.0);
      player.setYRot(0.0F);
      // a little downwards: the eye is above a cow's back
      player.setXRot(10.0F);
      data.mana = 200.0F;
      float cowHealth = cow.getHealth();
      this.check("Grasp hits the creature in front (" + (cowHealth - cow.getHealth()) + ")", Skills.cast(player, Skills.Skill.GRASP) && cow.getHealth() < cowHealth);
      this.check("and pulls it closer", cow.getDeltaMovement().z < 0.0);
      this.check("skills do not train weapons", Mastery.xp(data, Mastery.Weapon.SWORD) == 0);
      player.setYRot(180.0F);
      data.time("cd.grasp", 0L);
      float mana = data.mana;
      this.check("Grasp with no target costs nothing", !Skills.cast(player, Skills.Skill.GRASP) && data.mana == mana);
      player.setYRot(0.0F);
      player.moveTo(graspHome.x, graspHome.y, graspHome.z, 0.0F, 0.0F);

      // Rending Leap lands as a shockwave
      cow.setPos(player.getX() + 2.0, player.getY(), player.getZ());
      cow.setHealth(cow.getMaxHealth());
      cow.invulnerableTime = 0;
      Skills.slam(player, 1);
      this.check("the slam hurts what is close", cow.getHealth() < cow.getMaxHealth());

      // Dread frightens, Veil hides
      var zombie = EntityType.ZOMBIE.create(level);
      zombie.setPos(player.getX() + 3.0, player.getY(), player.getZ());
      level.addFreshEntity(zombie);
      this.check("Dread casts", Skills.cast(player, Skills.Skill.DREAD));
      this.check("the zombie is weakened", zombie.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS));
      zombie.setTarget(player);
      this.check("a frightened mob picks no fight", zombie.getTarget() == null);
      this.check("Veil casts", Skills.cast(player, Skills.Skill.VEIL) && Skills.veiled(player));
      cow.setHealth(cow.getMaxHealth());
      cow.invulnerableTime = 0;
      // the hits before may have broken its posture now that a hunter's level adds to them: a stagger adds half again
      Combat.endStagger(cow);
      cow.hurt(level.damageSources().playerAttack(player), 2.0F);
      // the hunter's level raises it too
      this.check("the strike from the Veil hits harder (" + (cow.getMaxHealth() - cow.getHealth()) + " at level " + Sys.data(player).level + ")",
         Math.abs(cow.getMaxHealth() - cow.getHealth() - 2.0F * Skills.veilStrike(1) * Mobs.hunterDamage(Sys.data(player))) < 1.0E-3);
      this.check("and ends it", !Skills.veiled(player));
      cow.discard();
      zombie.discard();

      // passives
      Passives.Passive fleet = Passives.Passive.FLEET;
      this.check("no passive at the start", Passives.level(data, fleet) == 0);
      double speed = player.getAttributeValue(Attributes.MOVEMENT_SPEED);
      Passives.advance(player, fleet, 3000);
      this.check("3000 blocks sprinted: Fleet 1, +2% speed", Passives.level(data, fleet) == 1
         && Math.abs(player.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * 1.02) < 1.0E-6);
      Passives.advance(player, fleet, 1_000_000);
      this.check("passives stop at level 3", Passives.level(data, fleet) == 3);
      // Mistward, the fog wall's skill: free at level 85, never before
      int levelNow = data.level;
      data.level = Mistward.LEVEL - 1;
      this.check("level 84: no Mistward", !Mistward.check(player) && !Mistward.earned(data));
      Guide.reset(data);
      this.check("the fog's warning sets no quest of its own: the guide line holds it", !Mistward.questGiven(data) && Mistward.speak(player, "warn")
         && !Mistward.questGiven(data));
      data.level = Mistward.LEVEL;
      this.check("level 85: Mistward is given, once", Mistward.check(player) && Mistward.earned(data) && !Mistward.check(player));
      data.level = levelNow;
      data.num("mistward", 0);
      data.num("passive.emberskin", 60);
      var burn = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().onFire(), 4.0F));
      Passives.onIncoming(burn);
      this.check("Emberskin 1 takes 15% off fire (" + burn.getAmount() + ")", Math.abs(burn.getAmount() - 3.4F) < 1.0E-4);

      // the rune item
      this.check("the Skill Rune is registered", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(ModItems.SKILL_RUNE.get()).getPath().equals("skill_rune"));
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(ModItems.SKILL_RUNE.get()));
      ModItems.SKILL_RUNE.get().use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
      this.check("using a rune stores it", Skills.runes(data) == 1 && player.getMainHandItem().isEmpty());
      data.extra = new net.minecraft.nbt.CompoundTag();
      Passives.apply(player);
   }

   /** The skills added for the rough draft (docs/SKILLS.md): unlocks by source, each skill's rule, and the boss scrolls. */
   private void moreSkills(ServerLevel level, FakePlayer player, PlayerData data) {
      net.minecraft.world.phys.Vec3 home = player.position();
      // in open air away from the origin (earlier tests build the Spire there), in chunks kept loaded for the test
      final int cx = MORE_SKILLS_CHUNK;
      final int cz = MORE_SKILLS_CHUNK;
      final double sx = cx * 16 + 8.5;
      final double sz = cz * 16 + 8.5;
      double y = level.getMaxBuildHeight() - 40.0;
      player.moveTo(sx, y, sz, 0.0F, 0.0F);
      MoreSkills.reset();
      data.extra = new net.minecraft.nbt.CompoundTag();
      Skills.Skill[] all = Skills.Skill.values();
      java.util.function.Consumer<Skills.Skill> ready = s -> {
         data.time("cd." + s.id(), 0L);
         data.mana = 10000.0F;
      };
      java.util.function.BiFunction<Double, Double, net.minecraft.world.entity.animal.Cow> cowAt = (dx, dz) -> {
         var c = target(level, player);
         c.setPos(player.getX() + dx, player.getY(), player.getZ() + dz);
         // deep health: a level-100 hunter's blow (the level adds to it) must not kill what a check watches
         c.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(400.0);
         c.setHealth(400.0F);
         return c;
      };
      java.util.function.BiFunction<Double, Double, Zombie> zombieAt = (dx, dz) -> {
         Zombie z = EntityType.ZOMBIE.create(level);
         z.setPos(player.getX() + dx, player.getY(), player.getZ() + dz);
         z.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(400.0);
         z.setHealth(400.0F);
         level.addFreshEntity(z);
         return z;
      };
      java.util.List<net.minecraft.world.entity.Entity> spawned = new java.util.ArrayList<>();
      java.util.function.Supplier<net.minecraft.world.phys.Vec3> reset = () -> {
         // each check starts with nothing left over from the one before
         spawned.forEach(net.minecraft.world.entity.Entity::discard);
         spawned.clear();
         player.moveTo(sx, y, sz, 0.0F, 0.0F);
         // the look follows the head, not the body
         player.setYHeadRot(0.0F);
         player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
         return player.position();
      };

      // ---- what opens what
      long general = java.util.Arrays.stream(all).filter(s -> s.source == Skills.Source.GENERAL && s.unlockLevel > 30).count();
      this.check("six general skills past 30, all between levels 40 and 100", general == 6
         && java.util.Arrays.stream(all).filter(s -> s.source == Skills.Source.GENERAL && s.unlockLevel > 30).allMatch(s -> s.unlockLevel >= 40 && s.unlockLevel <= 100));
      boolean jobsHaveSkills = true;
      for (Jobs.Job job : Jobs.Job.values()) {
         long count = java.util.Arrays.stream(all).filter(s -> s.source == Skills.Source.JOB && s.job == job).count();
         jobsHaveSkills &= job == Jobs.Job.NONE ? count == 0 : count == (job == Jobs.Job.MAGE ? 11 : job == Jobs.Job.RANGER ? 2 : 5);
      }
      java.util.function.IntFunction<Long> onPath = path -> java.util.Arrays.stream(all).filter(s -> s.source == Skills.Source.JOB && s.job == Jobs.Job.MAGE && Support.pathOf(s) == path).count();
      this.check("the Ranger has two skills of their own, the close fighters five; the Mage two for both paths, three for the attacker and six for the support", jobsHaveSkills
         && onPath.apply(-1) == 2 && onPath.apply(0) == 3 && onPath.apply(1) == 6);
      this.check("four boss skills", java.util.Arrays.stream(all).filter(s -> s.source == Skills.Source.BOSS).count() == 4);
      Sys.setLevel(player, 39);
      this.check("level 39: no Riftstep", !Skills.unlocked(data, Skills.Skill.RIFTSTEP) && !Skills.cast(player, Skills.Skill.RIFTSTEP));
      Sys.setLevel(player, 40);
      this.check("level 40: Riftstep, not yet Sundering Line", Skills.unlocked(data, Skills.Skill.RIFTSTEP) && !Skills.unlocked(data, Skills.Skill.SUNDER));
      Sys.setLevel(player, 100);
      this.check("level 100: every general skill", java.util.Arrays.stream(all).filter(s -> s.source == Skills.Source.GENERAL).allMatch(s -> Skills.unlocked(data, s)));
      this.check("no job: no job skills, at any level", !Skills.unlocked(data, Skills.Skill.RIBBON_CUT) && !Skills.cast(player, Skills.Skill.RIBBON_CUT));
      this.check("boss skills stay sealed until their scroll is read", !Skills.unlocked(data, Skills.Skill.BREAKING_ROAR) && Skills.level(data, Skills.Skill.CINDERFALL) == 0);
      for (Skills.Skill s : all) {
         if (s.source == Skills.Source.GENERAL) {
            data.num("auto." + s.id(), 1);
         }
      }
      Jobs.grant(player, Jobs.Job.BLADE_DANCER);
      this.check("passing the trial opens that job's skills and only those", Skills.unlocked(data, Skills.Skill.RIBBON_CUT) && Skills.unlocked(data, Skills.Skill.MIRRORSTEP)
         && !Skills.unlocked(data, Skills.Skill.BLOOD_OATH) && !Skills.unlocked(data, Skills.Skill.AEGIS));
      this.check("the job's skills go into free slots", Skills.slot(data, 0) == Skills.Skill.RIBBON_CUT && Skills.slot(data, 1) == Skills.Skill.MIRRORSTEP);
      Jobs.grant(player, Jobs.Job.NONE);
      this.check("without the job its skills close and leave their slots", !Skills.unlocked(data, Skills.Skill.RIBBON_CUT) && Skills.slot(data, 0) == null);

      // ---- general skills
      net.minecraft.world.phys.Vec3 start = reset.get();
      ready.accept(Skills.Skill.RIFTSTEP);
      this.check("Riftstep blinks to the point in sight (" + (player.getZ() - start.z) + ")", Skills.cast(player, Skills.Skill.RIFTSTEP) && player.getZ() - start.z > 8.0
         && Math.abs(player.getX() - start.x) < 0.01);
      start = reset.get();
      net.minecraft.core.BlockPos wall = net.minecraft.core.BlockPos.containing(start.x, start.y, start.z + 4.0);
      level.setBlockAndUpdate(wall, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
      level.setBlockAndUpdate(wall.above(), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
      ready.accept(Skills.Skill.RIFTSTEP);
      boolean blinked = Skills.cast(player, Skills.Skill.RIFTSTEP);
      this.check("Riftstep never passes a wall (" + (player.getZ() - start.z) + ")", blinked && player.getZ() - start.z > 1.0 && player.getZ() + 0.3 < wall.getZ());
      level.setBlockAndUpdate(wall, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
      level.setBlockAndUpdate(wall.above(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());

      reset.get();
      var inLine = cowAt.apply(0.0, 5.0);
      var aside = cowAt.apply(4.0, 2.0);
      spawned.add(inLine);
      spawned.add(aside);
      this.check("Sundering Line strikes what is on its line and nothing beside it", MoreSkills.sunder(player, 1, false) == 1 && inLine.getHealth() < inLine.getMaxHealth()
         && aside.getHealth() == aside.getMaxHealth());

      player.setHealth(10.0F);
      player.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON, 200, 0));
      ready.accept(Skills.Skill.SECOND_WIND);
      this.check("Second Wind heals " + Math.round(MoreSkills.windHeal(1) * 100) + "% and lifts poison (" + player.getHealth() + ")", Skills.cast(player, Skills.Skill.SECOND_WIND)
         && player.getHealth() >= 10.0F + player.getMaxHealth() * MoreSkills.windHeal(1) - 0.01F && !player.hasEffect(net.minecraft.world.effect.MobEffects.POISON));
      player.removeAllEffects();
      player.setHealth(player.getMaxHealth());

      reset.get();
      var drawn = cowAt.apply(4.0, 0.0);
      spawned.add(drawn);
      var well = new MoreSkills.Well(player, player.position(), level.getGameTime() + 10L, 1);
      MoreSkills.pull(well);
      this.check("Gravewell drags creatures toward it", drawn.getDeltaMovement().x < 0.0);
      this.check("and hurts what is in it when it bursts", MoreSkills.burst(well) >= 1 && drawn.getHealth() < drawn.getMaxHealth());
      ready.accept(Skills.Skill.GRAVEWELL);
      boolean opened = Skills.cast(player, Skills.Skill.GRAVEWELL) && MoreSkills.WELLS.size() == 1;
      MoreSkills.advance(level.getGameTime() + MoreSkills.WELL_TICKS);
      this.check("a cast well opens, then closes after " + MoreSkills.WELL_TICKS + " ticks", opened && MoreSkills.WELLS.isEmpty());

      reset.get();
      player.setXRot(10.0F);
      var prey = cowAt.apply(0.0, 6.0);
      spawned.add(prey);
      ready.accept(Skills.Skill.SEVERANCE);
      this.check("Severance marks the creature in sight", Skills.cast(player, Skills.Skill.SEVERANCE) && MoreSkills.severed(prey));
      prey.hurt(level.damageSources().playerAttack(player), 3.0F);
      float beforeClose = prey.getHealth();
      MoreSkills.advance(level.getGameTime() + MoreSkills.SEVER_TICKS);
      this.check("when the mark closes the damage under it cuts again (" + (beforeClose - prey.getHealth()) + ")", !MoreSkills.severed(prey)
         && beforeClose - prey.getHealth() > 2.0F);
      player.setXRot(0.0F);

      ready.accept(Skills.Skill.ZENITH);
      this.check("Zenith casts", Skills.cast(player, Skills.Skill.ZENITH) && MoreSkills.zenith(player));
      ready.accept(Skills.Skill.QUICKSTEP);
      Skills.cast(player, Skills.Skill.QUICKSTEP);
      this.check("under Zenith cooldowns run at half", Skills.cooldownLeft(data, Skills.Skill.QUICKSTEP, level.getGameTime()) == Skills.Skill.QUICKSTEP.cooldown / 2);
      var hit = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().generic(), 10.0F));
      MoreSkills.onIncoming(hit);
      this.check("and blows taken are lighter (" + hit.getAmount() + ")", Math.abs(hit.getAmount() - 10.0F * MoreSkills.ZENITH_TAKEN) < 1.0E-4);
      MoreSkills.reset();
      Skills.IFRAMES.remove(player.getUUID());

      // ---- Blade Dancer
      Jobs.grant(player, Jobs.Job.BLADE_DANCER);
      start = reset.get();
      var cut = cowAt.apply(0.0, 4.0);
      var behind = cowAt.apply(0.0, -3.0);
      spawned.add(cut);
      spawned.add(behind);
      this.check("Ribbon Cut: through the cow ahead, not the one behind, and out the far side", MoreSkills.ribbonCut(player, 1, false) == 1
         && cut.getHealth() < cut.getMaxHealth() && behind.getHealth() == behind.getMaxHealth() && player.getZ() - start.z > 5.0);
      reset.get();
      ready.accept(Skills.Skill.MIRRORSTEP);
      Zombie striker = zombieAt.apply(0.0, 2.0);
      striker.setYRot(180.0F);
      spawned.add(striker);
      this.check("Mirrorstep takes its stance", Skills.cast(player, Skills.Skill.MIRRORSTEP) && MoreSkills.mirror(player));
      var swing = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(striker), 5.0F));
      MoreSkills.onIncoming(swing);
      this.check("the next blow is slipped and answered from behind", swing.isCanceled() && !MoreSkills.mirror(player) && striker.getHealth() < striker.getMaxHealth()
         && player.getZ() > striker.getZ());
      Skills.IFRAMES.remove(player.getUUID());

      // ---- Berserker
      Jobs.grant(player, Jobs.Job.BERSERKER);
      reset.get();
      player.setHealth(20.0F);
      ready.accept(Skills.Skill.BLOOD_OATH);
      this.check("Blood Oath costs a fifth of health", Skills.cast(player, Skills.Skill.BLOOD_OATH) && Math.abs(player.getHealth() - 16.0F) < 1.0E-4 && MoreSkills.oath(player));
      var victim = cowAt.apply(0.0, 2.0);
      spawned.add(victim);
      var blow = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(victim,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().playerAttack(player), 10.0F));
      MoreSkills.onIncoming(blow);
      this.check("under the oath blows land harder (" + blow.getAmount() + ")", Math.abs(blow.getAmount() - 10.0F * (1.0F + MoreSkills.oathBonus(1))) < 1.0E-4);
      victim.hurt(level.damageSources().playerAttack(player), 4.0F);
      this.check("and heal the hunter (" + player.getHealth() + ")", player.getHealth() > 16.0F);
      player.setHealth(3.0F);
      ready.accept(Skills.Skill.BLOOD_OATH);
      this.check("too weak to pay: no oath, nothing taken", !Skills.cast(player, Skills.Skill.BLOOD_OATH) && player.getHealth() == 3.0F);
      MoreSkills.reset();
      this.check("Ruinous Blow is heavier the closer to death", MoreSkills.ruinDamage(10.0F, 1, 0.5F) > MoreSkills.ruinDamage(10.0F, 1, 0.0F)
         && Math.abs(MoreSkills.ruinDamage(10.0F, 1, 0.5F) - 79.5F) < 1.0E-4);
      player.setHealth(player.getMaxHealth());
      reset.get();
      var anvil = cowAt.apply(0.0, 2.5);
      spawned.add(anvil);
      ready.accept(Skills.Skill.RUIN);
      this.check("Ruinous Blow lands and shakes the creature's footing", Skills.cast(player, Skills.Skill.RUIN) && anvil.getHealth() < anvil.getMaxHealth()
         && (Combat.posture(anvil) > 0.0F || Combat.staggered(anvil)));

      // ---- Mage
      Jobs.grant(player, Jobs.Job.MAGE);
      reset.get();
      var near = cowAt.apply(0.0, 5.0);
      var far = cowAt.apply(0.0, 9.0);
      spawned.add(near);
      spawned.add(far);
      this.check("a job is strong in its own style and poor in the others", Jobs.styleFactor(Jobs.Job.MAGE, Jobs.Style.MELEE, false) == Jobs.OFF_STYLE
         && Jobs.styleFactor(Jobs.Job.MAGE, Jobs.Style.MAGIC, false) == 1.0F && Jobs.styleFactor(Jobs.Job.RANGER, Jobs.Style.BOW, false) == Jobs.RANGER_BOW
         && Jobs.styleFactor(Jobs.Job.BLADE_DANCER, Jobs.Style.BOW, false) == Jobs.OFF_STYLE && Jobs.styleFactor(Jobs.Job.GUARDIAN, Jobs.Style.MAGIC, true) == 1.0F
         && Jobs.styleFactor(Jobs.Job.NONE, Jobs.Style.MAGIC, false) == 1.0F);
      ItemStack inHand = player.getMainHandItem().copy();
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
      var mageSwing = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(near,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().playerAttack(player), 10.0F));
      Jobs.onHit(mageSwing);
      this.check("a Mage's sword is a poor one (" + mageSwing.getAmount() + ")", Math.abs(mageSwing.getAmount() - 4.0F * MageNumbers.DAMAGE) < 1.0E-3);
      Zombie grip = zombieAt.apply(0.0, -6.0);
      spawned.add(grip);
      var caught = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(grip), 10.0F));
      Jobs.onHit(caught);
      this.check("a blow up close hurts a Mage more (" + caught.getAmount() + ")", Math.abs(caught.getAmount() - 12.5F) < 1.0E-3);
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, inHand);
      this.check("a staff's power adds to the Mage's skills", Math.abs(MageNumbers.lance(100, 10, 100.0F) - MageNumbers.lance(100, 10, 0.0F) - 3360.0F) < 1.0E-3
         && Math.abs(MageNumbers.rime(100, 10, 100.0F) - MageNumbers.rime(100, 10, 0.0F) - 2130.0F) < 1.0E-3);
      this.check("Intelligence and the job raise a staff's power (" + StaffPower.factor(Jobs.Job.MAGE, 100) + ")",
         Math.abs(StaffPower.factor(Jobs.Job.MAGE, 100) - 6.6F) < 1.0E-3 && StaffPower.factor(Jobs.Job.NONE, 0) == 1.0F);
      this.check("Arcane Lance goes through every creature on its line", MoreSkills.lance(player, 1, false) == 2);
      Zombie chilled = zombieAt.apply(3.0, 0.0);
      spawned.add(chilled);
      ready.accept(Skills.Skill.RIMEBIND);
      var slow = net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN;
      this.check("Rimebind locks the creatures around in frost", Skills.cast(player, Skills.Skill.RIMEBIND) && chilled.hasEffect(slow)
         && chilled.getEffect(slow).getAmplifier() >= 5 && chilled.getTicksFrozen() > 0);
      reset.get();
      new SelfTestMage(level, player, data, this::check).run();
      reset.get();
      new SelfTestClasses(level, player, data, this::check).run();
      reset.get();

      // ---- Ranger
      // a Skyforged bow, Power X, 100 Perception: arrow 24, Power 5, speed 3.3, and 17.67 times that with the arrow's own damage divided by it
      double pace = 53.0 / 3.0;
      this.check("Power counts on a full draw, once, whatever the arrow's speed", Math.abs(Archery.blow((float)(24 * 3.3 * 1.35), 24, 29, 3.3, 1, true) - 29 * 3.3 * 1.35) < 0.01
         && Math.abs(Archery.blow((float)(24 * 3.3 * 1.35), 24 / pace, 24 / pace + 5, 3.3 * pace, pace, true) - 29 * 3.3 * 1.35) < 0.01);
      this.check("and once on a quick shot", Math.abs(Archery.blow((float)((24 / pace + 5) * 1.5 * pace), 24 / pace, 24 / pace + 5, 1.5 * pace, pace, false) - 29 * 1.5) < 0.01
         && Archery.blow(10, 2, 2, 3, 1, true) == 10);
      Jobs.grant(player, Jobs.Job.RANGER);
      reset.get();
      var arrows = MoreSkills.fanfire(player, 1, false);
      this.check("Fanfire looses " + MoreSkills.fanArrows(1) + " arrows, " + MoreSkills.fanArrows(10) + " at level 10, the hunter's own and not to be picked up",
         arrows.size() == 5 && MoreSkills.fanArrows(10) == 8 && arrows.stream().allMatch(a -> a.getOwner() == player && a.isAlive()
            && a.pickup == net.minecraft.world.entity.projectile.AbstractArrow.Pickup.CREATIVE_ONLY));
      arrows.forEach(net.minecraft.world.entity.Entity::discard);
      player.setXRot(10.0F);
      var quarry = cowAt.apply(0.0, 6.0);
      spawned.add(quarry);
      ready.accept(Skills.Skill.QUARRY_MARK);
      this.check("Quarry Mark marks the creature in sight", Skills.cast(player, Skills.Skill.QUARRY_MARK) && MoreSkills.marked(quarry)
         && quarry.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING));
      player.setXRot(0.0F);
      var shot = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(quarry,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().playerAttack(player), 10.0F));
      MoreSkills.onIncoming(shot);
      Zombie wolfish = zombieAt.apply(2.0, 6.0);
      spawned.add(wolfish);
      var bite = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(quarry,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(wolfish), 10.0F));
      MoreSkills.onIncoming(bite);
      this.check("marked prey takes more from hunters, not from creatures (" + shot.getAmount() + ", " + bite.getAmount() + ")",
         Math.abs(shot.getAmount() - 10.0F * (1.0F + MoreSkills.markBonus(1))) < 1.0E-4 && bite.getAmount() == 10.0F);

      // ---- Guardian
      Jobs.grant(player, Jobs.Job.GUARDIAN);
      reset.get();
      Zombie taunted = zombieAt.apply(5.0, 0.0);
      spawned.add(taunted);
      ready.accept(Skills.Skill.BULWARK);
      this.check("Bulwark Cry turns creatures on the hunter", Skills.cast(player, Skills.Skill.BULWARK) && taunted.getTarget() == player);
      var maul = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().mobAttack(taunted), 10.0F));
      MoreSkills.onIncoming(maul);
      var shove = new net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent(player, 0.5F, 1.0, 0.0);
      MoreSkills.onKnockback(shove);
      this.check("and takes less from them, unmoved (" + maul.getAmount() + ")", Math.abs(maul.getAmount() - 10.0F * MoreSkills.BULWARK_TAKEN) < 1.0E-4 && shove.isCanceled());
      MoreSkills.reset();
      this.check("Aegis shields the hunter alone when there is no party", MoreSkills.aegis(player, 9, false) == 1
         && player.getEffect(net.minecraft.world.effect.MobEffects.ABSORPTION).getAmplifier() == MoreSkills.aegisAmplifier(9, player.getMaxHealth()));
      player.removeAllEffects();
      Jobs.grant(player, Jobs.Job.NONE);

      // ---- boss skills and their scrolls
      this.check("a raid boss's scroll is the roar or the echo", MoreSkills.scrollPool(true, false).equals(java.util.List.of(Skills.Skill.BREAKING_ROAR, Skills.Skill.ECHO_EDGE)));
      this.check("a Spire guardian's is the ember or the falling star", MoreSkills.scrollPool(false, true).equals(java.util.List.of(Skills.Skill.UNDYING_EMBER, Skills.Skill.CINDERFALL)));
      this.check("other creatures drop no scroll", MoreSkills.scrollFor(false, false, data, level.getRandom()) == null);
      data.num("learned.breaking_roar", 1);
      boolean unknownFirst = true;
      for (int i = 0; i < 20; i++) {
         unknownFirst &= MoreSkills.scrollFor(true, false, data, level.getRandom()) == Skills.Skill.ECHO_EDGE;
      }
      this.check("a boss drops a scroll the hunter does not know yet", unknownFirst);
      data.num("learned.breaking_roar", 0);
      var crowned = cowAt.apply(0.0, 0.0);
      spawned.add(crowned);
      boolean plain = !MoreSkills.spireBoss(crowned) && !MoreSkills.raidBoss(crowned);
      crowned.getPersistentData().putBoolean("sl_spire", true);
      boolean taggedOnly = !MoreSkills.spireBoss(crowned);
      crowned.setCustomName(net.minecraft.network.chat.Component.literal("Guardian"));
      this.check("only a Spire guardian (tagged and named) counts as one", plain && taggedOnly && MoreSkills.spireBoss(crowned));
      this.check("the Skill Scroll is registered", net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(ModItems.SKILL_SCROLL.get()).getPath().equals("skill_scroll"));
      ItemStack scroll = ModItems.SkillScroll.of(Skills.Skill.CINDERFALL);
      this.check("a scroll knows its skill; a blank one has none", ModItems.SkillScroll.skill(scroll) == Skills.Skill.CINDERFALL
         && ModItems.SkillScroll.skill(new ItemStack(ModItems.SKILL_SCROLL.get())) == null);
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, scroll);
      ModItems.SKILL_SCROLL.get().use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
      this.check("reading it teaches the skill and uses it up", Skills.unlocked(data, Skills.Skill.CINDERFALL) && player.getMainHandItem().isEmpty());
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ModItems.SkillScroll.of(Skills.Skill.CINDERFALL));
      ModItems.SKILL_SCROLL.get().use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND);
      this.check("a skill already known keeps the scroll", player.getMainHandItem().getCount() == 1);
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      this.check("only boss skills can be learned from a scroll", !Skills.learn(player, Skills.Skill.QUICKSTEP) && !Skills.learn(player, Skills.Skill.CINDERFALL));

      reset.get();
      var star = cowAt.apply(1.0, 1.0);
      spawned.add(star);
      this.check("Cinderfall burns and hurts what is under it", MoreSkills.land(new MoreSkills.Star(player, player.position(), 0L, 1)) >= 1
         && star.getHealth() < star.getMaxHealth() && star.getRemainingFireTicks() > 0);
      player.setXRot(10.0F);
      var mark = cowAt.apply(0.0, 6.0);
      spawned.add(mark);
      ready.accept(Skills.Skill.CINDERFALL);
      this.check("a cast star falls after " + MoreSkills.CINDER_DELAY + " ticks", Skills.cast(player, Skills.Skill.CINDERFALL) && MoreSkills.STARS.size() == 1);
      MoreSkills.advance(level.getGameTime() + MoreSkills.CINDER_DELAY);
      this.check("and lands on its mark", MoreSkills.STARS.isEmpty() && mark.getHealth() < mark.getMaxHealth());
      player.setXRot(0.0F);

      Skills.learn(player, Skills.Skill.BREAKING_ROAR);
      reset.get();
      Zombie front = zombieAt.apply(0.0, 4.0);
      Zombie back = zombieAt.apply(0.0, -4.0);
      spawned.add(front);
      spawned.add(back);
      this.check("Breaking Roar staggers what is in front and nothing behind", MoreSkills.roar(player, 1, false) == 1 && Combat.staggered(front) && !Combat.staggered(back));

      Skills.learn(player, Skills.Skill.ECHO_EDGE);
      ready.accept(Skills.Skill.ECHO_EDGE);
      this.check("Echo Edge casts", Skills.cast(player, Skills.Skill.ECHO_EDGE) && MoreSkills.echoing(player));
      var echoed = cowAt.apply(0.0, 1.0);
      spawned.add(echoed);
      echoed.hurt(level.damageSources().playerAttack(player), 4.0F);
      float afterBlow = echoed.getHealth();
      boolean queued = MoreSkills.ECHOES.size() == 1;
      MoreSkills.advance(level.getGameTime() + MoreSkills.ECHO_DELAY);
      this.check("each blow is struck again a moment later (" + (afterBlow - echoed.getHealth()) + ")", queued && echoed.getHealth() < afterBlow && MoreSkills.ECHOES.isEmpty());
      this.check("and the echo is a share of the blow, not more", afterBlow - echoed.getHealth() <= (echoed.getMaxHealth() - afterBlow) * MoreSkills.echoShare(1) + 0.01F);

      Skills.learn(player, Skills.Skill.UNDYING_EMBER);
      ready.accept(Skills.Skill.UNDYING_EMBER);
      this.check("Undying Ember casts", Skills.cast(player, Skills.Skill.UNDYING_EMBER) && MoreSkills.ember(player));
      var death = new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(player, level.damageSources().generic());
      MoreSkills.onDeath(death);
      this.check("the blow that would kill leaves the hunter at " + Math.round(MoreSkills.emberHealth(1) * 100) + "%", death.isCanceled()
         && Math.abs(player.getHealth() - player.getMaxHealth() * MoreSkills.emberHealth(1)) < 1.0E-3 && !MoreSkills.ember(player));
      var second = new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(player, level.damageSources().generic());
      MoreSkills.onDeath(second);
      this.check("once only", !second.isCanceled());

      // tidy up
      spawned.forEach(net.minecraft.world.entity.Entity::discard);
      MoreSkills.reset();
      Skills.IFRAMES.remove(player.getUUID());
      player.removeAllEffects();
      player.setHealth(player.getMaxHealth());
      player.moveTo(home.x, home.y, home.z, 0.0F, 0.0F);
      data.extra = new net.minecraft.nbt.CompoundTag();
      Jobs.apply(player);
      Sys.setLevel(player, 1);
   }

   /** Phase 2: weapon kinds, mastery levels, the damage bonus, combos and dual wield. */
   private void jobsPlus(ServerLevel level, FakePlayer player, PlayerData data) {
      this.check("half a job level is 0.5 progress; a level and a half across a level-up is 1.5",
         Math.abs(JobsPlus.progress(3, 10.0, 3, 60.0, new double[]{100.0}) - 0.5) < 1.0E-9
            && Math.abs(JobsPlus.progress(3, 50.0, 5, 0.0, new double[]{100.0, 200.0, 300.0}) - 1.5) < 1.0E-9
            && JobsPlus.progress(5, 0.0, 3, 0.0, new double[]{100.0}) == 0.0);
      long basis = Sys.rewardBasis(50);
      this.check("a job level pays 2% of a hunter level plus 0.2% per job level, to 10%", JobsPlus.xp(1.0, 0, 50) == Math.round(basis * 0.02)
         && JobsPlus.xp(1.0, 10, 50) == Math.round(basis * 0.04) && JobsPlus.xp(1.0, 90, 50) == Math.round(basis * 0.10)
         && JobsPlus.xp(1.0, 10, 200) == Math.round(Sys.rewardBasis(200) * 0.04));
      if (!JobsPlus.loaded()) {
         this.check("without Jobs+ the link does nothing", JobsPlus.poll(player) == 0L);
         return;
      }
      try {
         Class<?> instanceClass = Class.forName("com.daqem.jobsplus.integration.arc.holder.holders.job.JobInstance");
         Object instance = instanceClass.getMethod("of", net.minecraft.resources.ResourceLocation.class)
            .invoke(null, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("jobsplus", "miner"));
         this.check("Jobs+ knows the miner job", instance != null);
         Class<?> jobsPlayer = Class.forName("com.daqem.jobsplus.player.JobsPlayer");
         Object job = jobsPlayer.getMethod("jobsplus$addNewJob", instanceClass).invoke(player, instance);
         Class<?> jobClass = job.getClass();
         int jobLevel = (Integer)jobClass.getMethod("getLevel").invoke(job);
         double need = (Double)jobClass.getMethod("getExperienceToLevelUp", int.class).invoke(null, jobLevel);
         this.check("the first look at a job pays nothing", JobsPlus.poll(player) == 0L);
         data.level = 50;
         data.xp = 0L;
         jobClass.getMethod("addExperienceWithoutEvent", double.class).invoke(job, need / 2.0);
         long paid = JobsPlus.poll(player);
         int now = (Integer)jobClass.getMethod("getLevel").invoke(job);
         this.check("half a Jobs+ level pays its System XP (" + paid + ", job level " + jobLevel + " needs " + need + ")",
            now == jobLevel && paid == JobsPlus.xp(0.5, jobLevel, 50) && paid > 0L && data.xp == paid);
         this.check("nothing gained, nothing paid", JobsPlus.poll(player) == 0L);
         jobClass.getMethod("setLevel", int.class).invoke(job, jobLevel + 2);
         long more = JobsPlus.poll(player);
         this.check("Jobs+ levels gained pay too (" + more + ")", more > paid);
         jobsPlayer.getMethod("jobsplus$removeJob", instanceClass).invoke(player, instance);
         this.check("the link is still on after the test", JobsPlus.loaded());
      } catch (ReflectiveOperationException | RuntimeException e) {
         this.check("Jobs+ link against the real mod: " + e + (e.getCause() != null ? " / " + e.getCause() : ""), false);
      }
   }

   private void hunts(ServerLevel level, FakePlayer player, PlayerData data) {
      this.check("a mark is well above the hunter, a calamity further", Hunts.levelFor(50, Hunts.MARKED) == 61 && Hunts.levelFor(50, Hunts.CALAMITY) == 73
         && Hunts.levelFor(999, Hunts.CALAMITY) == Mobs.MAX_LEVEL);
      this.check("a hunt pays a share of a level, a calamity more, growing past 100", Hunts.reward(50, Hunts.MARKED) > 0L
         && Hunts.reward(50, Hunts.CALAMITY) > 2L * Hunts.reward(50, Hunts.MARKED) && Hunts.reward(200, Hunts.MARKED) > Hunts.reward(100, Hunts.MARKED));
      this.check("every fourth hunt is a calamity, from level 20", Hunts.calamityDue(3, 20) && Hunts.calamityDue(7, 50) && !Hunts.calamityDue(3, 19)
         && !Hunts.calamityDue(2, 50) && !Hunts.calamityDue(0, 50));
      this.check("compass points", Hunts.compass(0, 0, 0, -10) == 0 && Hunts.compass(0, 0, 10, 0) == 2 && Hunts.compass(0, 0, 0, 10) == 4
         && Hunts.compass(0, 0, -10, 0) == 6 && Hunts.compass(0, 0, 10, -10) == 1);
      int levelWas = data.level;
      Sys.setLevel(player, 50);
      int count = data.num("hunt.count");
      net.minecraft.world.entity.Mob mark = Hunts.startAt(player, EntityType.RAVAGER, player.blockPosition().offset(3, 0, 0), Hunts.MARKED);
      this.check("a hunt marks a creature: glowing, named, level " + (mark == null ? -1 : Mobs.level(mark)), mark != null && Hunts.tier(mark) == Hunts.MARKED
         && Mobs.level(mark) == 61 && mark.isCurrentlyGlowing() && Integer.bitCount(Affixes.mask(mark)) == 1 && mark.hasCustomName() && Hunts.open(player) && data.num("hunt.count") == count + 1);
      if (mark != null) {
         Affixes.apply(mark, 0);
         long before = data.xp;
         mark.hurt(level.damageSources().playerAttack(player), 1.0E9F);
         this.check("killing the mark pays the hunt and closes it", !mark.isAlive() && !Hunts.open(player)
            && (data.level > 50 || data.xp - before >= Hunts.reward(50, Hunts.MARKED)) && data.num("hunt.kills") >= 1);
      }
      net.minecraft.world.entity.Mob second = Hunts.startAt(player, EntityType.VINDICATOR, player.blockPosition().offset(3, 0, 0), Hunts.CALAMITY);
      this.check("a calamity is marked at its own level", second != null && Hunts.tier(second) == Hunts.CALAMITY && Mobs.level(second) == 73);
      Hunts.close(player, true);
      this.check("a mark that slips away is gone and the hunt is closed", second != null && second.isRemoved() && !Hunts.open(player));
      Sys.setLevel(player, levelWas);
   }

   /** The Halemark and the Fallows stay calm for a strong hunter; from the Palereach inwards nothing changes. */
   private void calmRings(ServerLevel level, FakePlayer player, PlayerData data) {
      this.check("the Halemark is home, the Fallows mild, the Palereach and further in without limits", CalmRings.at(30000.0) == CalmRings.Calm.HOME && CalmRings.at(90000.0) == CalmRings.Calm.HOME
         && CalmRings.at(29999.0) == CalmRings.Calm.MILD && CalmRings.at(23250.0) == CalmRings.Calm.MILD && CalmRings.at(23249.0) == CalmRings.Calm.NONE && CalmRings.at(0.0) == CalmRings.Calm.NONE);
      int levelWas = data.level;
      net.minecraft.core.BlockPos near = player.blockPosition().offset(3, 0, 0);
      Sys.setLevel(player, 61);
      try {
         CalmRings.forced = 31000.0;
         this.check("no hunt, calamity or rift opens at home, whatever the hunter", Hunts.start(player, Hunts.MARKED) == null && Hunts.start(player, Hunts.CALAMITY) == null && !Gates.open(player, true));
         this.check("wild big creatures stay out at home, ordinary ones come", this.kept(level, EntityType.ZOMBIE, near, MobSpawnType.NATURAL) && this.kept(level, EntityType.ENDERMAN, near, MobSpawnType.NATURAL)
            && !this.kept(level, EntityType.RAVAGER, near, MobSpawnType.PATROL) && !this.kept(level, EntityType.WITHER_SKELETON, near, MobSpawnType.NATURAL));
         this.check("a spawner or a summons still makes a big one", this.kept(level, EntityType.WITHER_SKELETON, near, MobSpawnType.SPAWNER) && this.kept(level, EntityType.RAVAGER, near, MobSpawnType.COMMAND));
         net.minecraft.world.entity.Mob zombie = EntityType.ZOMBIE.create(level);
         zombie.moveTo(near.getX() + 0.5, near.getY(), near.getZ() + 0.5);
         this.check("a wild creature at home is level 1 even on a surge", CalmRings.level(zombie, 7) == 1);
         zombie.finalizeSpawn(level, level.getCurrentDifficultyAt(near), MobSpawnType.NATURAL, null);
         Mobs.setLevel(zombie, 60);
         Affixes.apply(zombie, Affixes.Affix.SWIFT.bit());
         this.check("a strong one saved at home comes back at level 1 with no affix", !CalmRings.settle(zombie) && Mobs.level(zombie) == 1 && Affixes.mask(zombie) == 0);
         Mobs.setLevel(zombie, 60);
         zombie.setCustomName(net.minecraft.network.chat.Component.literal("Kept"));
         this.check("a named one is left alone", !CalmRings.settle(zombie) && Mobs.level(zombie) == 60);
         net.minecraft.world.entity.Mob ravager = EntityType.RAVAGER.create(level);
         ravager.moveTo(near.getX() + 0.5, near.getY(), near.getZ() + 0.5);
         ravager.finalizeSpawn(level, level.getCurrentDifficultyAt(near), MobSpawnType.NATURAL, null);
         this.check("a big wild one saved at home goes", CalmRings.settle(ravager));

         CalmRings.forced = 25000.0; // the Fallows, land level 17
         int land = Rings.zoneLevel(25000.0);
         this.check("in the Fallows wild creatures stop at the land's level", land > 1 && CalmRings.level(zombie, 40) == land && CalmRings.level(zombie, 3) == 3
            && !this.kept(level, EntityType.RAVAGER, near, MobSpawnType.NATURAL));
         net.minecraft.world.entity.Mob mark = Hunts.startAt(player, EntityType.VINDICATOR, near, Hunts.MARKED);
         this.check("a hunt there is the land's level for a level 61 hunter", mark != null && Mobs.level(mark) == land && data.num("hunt.level") == land);
         if (mark != null) {
            Affixes.apply(mark, 0);
            long before = data.xp;
            mark.hurt(level.damageSources().playerAttack(player), 1.0E9F);
            long paid = data.xp - before;
            this.check("and pays by the mark's level (" + paid + ")", !mark.isAlive() && data.level == 61 && paid >= Hunts.reward(land, Hunts.MARKED) && paid < Hunts.reward(61, Hunts.MARKED));
         }
         Hunts.close(player, false);
         Gates.openAt(player, player.position().add(6.0, 0.0, 0.0), Rank.of(land), false, false);
         net.minecraft.world.phys.Vec3 stood = player.position();
         player.setPos(stood.x + 6.0, stood.y, stood.z);
         Gates.stepNow(player);
         this.check("a rift there holds creatures of the land's level at most", !Gates.wave(player).isEmpty() && Gates.wave(player).stream().allMatch(mob -> Mobs.level(mob) <= land));
         CalmRings.forced = 31000.0;
         Gates.stepNow(player);
         this.check("and it closes when the hunter comes home", Gates.state(player) == 0 && Gates.wave(player).isEmpty());
         player.setPos(stood.x, stood.y, stood.z);
         this.check("a calamity or a mark above the Fallows ends there, a fitting hunt goes on; home ends all, further in none", !CalmRings.huntFits(CalmRings.Calm.MILD, Hunts.CALAMITY, 10)
            && !CalmRings.huntFits(CalmRings.Calm.MILD, Hunts.MARKED, 73) && CalmRings.huntFits(CalmRings.Calm.MILD, Hunts.MARKED, 22) && !CalmRings.huntFits(CalmRings.Calm.HOME, Hunts.MARKED, 1)
            && CalmRings.huntFits(CalmRings.Calm.NONE, Hunts.CALAMITY, 87));

         CalmRings.forced = 20000.0; // the Palereach
         net.minecraft.world.entity.Mob calamity = Hunts.startAt(player, EntityType.VINDICATOR, near, Hunts.CALAMITY);
         this.check("from the Palereach inwards nothing is held back", calamity != null && Mobs.level(calamity) == 87 && CalmRings.level(zombie, 99) == 99
            && this.kept(level, EntityType.RAVAGER, near, MobSpawnType.NATURAL));
      } finally {
         CalmRings.forced = -1.0;
         Hunts.close(player, false);
         Gates.close(player);
         Sys.setLevel(player, levelWas);
      }
   }

   /** Whether a creature of this kind coming this way passes the calm rings. */
   private boolean kept(ServerLevel level, EntityType<? extends net.minecraft.world.entity.Mob> type, net.minecraft.core.BlockPos at, MobSpawnType reason) {
      var event = new net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent(type.create(level), level, at.getX(), at.getY(), at.getZ(), level.getCurrentDifficultyAt(at), reason, null, null);
      CalmRings.onSpawn(event);
      return !event.isSpawnCancelled();
   }

   private void affixes(ServerLevel level, FakePlayer player, PlayerData data) {
      this.check("few monsters, many elites and half the bosses roll an affix", Affixes.count(Events.Category.MONSTER, 0.05F) == 1
         && Affixes.count(Events.Category.MONSTER, 0.5F) == 0 && Affixes.count(Events.Category.ELITE, 0.1F) == 2 && Affixes.count(Events.Category.ELITE, 0.3F) == 1
         && Affixes.count(Events.Category.ELITE, 0.9F) == 0 && Affixes.count(Events.Category.BOSS, 0.4F) == 1 && Affixes.count(Events.Category.NONE, 0.0F) == 0);
      int regen = Affixes.Affix.REGENERATING.bit();
      this.check("a boss that rolls Regenerating gets another affix instead, other monsters keep it", (Affixes.fitting(regen, true) & regen) == 0
         && Integer.bitCount(Affixes.fitting(regen, true)) == 1 && Affixes.fitting(regen, false) == regen);
      net.minecraft.world.entity.monster.WitherSkeleton captain = net.minecraft.world.entity.EntityType.WITHER_SKELETON.create(player.serverLevel());
      captain.getPersistentData().put(Affixes.LORD, new net.minecraft.nbt.CompoundTag());
      Affixes.apply(captain, regen);
      this.check("the Lord of a place never regenerates, whatever creature it is", !Affixes.has(captain, Affixes.Affix.REGENERATING) && Integer.bitCount(Affixes.mask(captain)) == 1);
      Double most = AshLordTest.limit(null);
      AshLordTest.limit(1000000.0);
      captain.getAttribute(Attributes.MAX_HEALTH).setBaseValue(12000);
      float firm = Combat.maxPosture(captain);
      AshLordTest.limit(most);
      this.check("and it stands as firm as a gate's Lord (" + firm + ")", firm >= 12000 * Combat.HARD_POSTURE - 1);
      this.check("a pick of two is two different affixes", Integer.bitCount(Affixes.pick(2, player.getRandom())) == 2
         && Integer.bitCount(Affixes.pick(99, player.getRandom())) == Affixes.Affix.values().length && Affixes.pick(0, player.getRandom()) == 0);
      var husk = EntityType.HUSK.create(level);
      husk.moveTo(player.getX() + 2.0, player.getY(), player.getZ(), 0.0F, 0.0F);
      level.addFreshEntity(husk);
      this.check("the self-test world rolls no affixes of its own", Affixes.mask(husk) == 0);
      double speed = husk.getAttributeValue(Attributes.MOVEMENT_SPEED);
      Affixes.apply(husk, Affixes.Affix.SWIFT.bit() | Affixes.Affix.ARMORED.bit());
      this.check("Swift is a quarter faster", Math.abs(husk.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed * 1.25) < 1.0E-6
         && Affixes.of(husk).size() == 2 && Affixes.has(husk, Affixes.Affix.ARMORED) && !Affixes.has(husk, Affixes.Affix.VOLATILE));
      husk.setHealth(husk.getMaxHealth());
      float full = husk.getHealth();
      husk.hurt(level.damageSources().generic(), 4.0F);
      this.check("Armored takes a quarter less (" + (full - husk.getHealth()) + ")", Math.abs(full - husk.getHealth() - 3.0F) < 0.01F);
      Affixes.apply(husk, 0);
      this.check("taking affixes away takes Swift's speed away", Math.abs(husk.getAttributeValue(Attributes.MOVEMENT_SPEED) - speed) < 1.0E-6 && Affixes.mask(husk) == 0);
      this.check("an affixed kill pays 4% of a level per affix", Affixes.killBonus(50, 2) == Math.round(Sys.rewardBasis(50) * (double)Affixes.KILL_SHARE * 2)
         && Affixes.killBonus(50, 0) == 0L);
      husk.discard();
      // 2026-12-26: a blast that killed another volatile creature stopped the whole game
      var sky = player.position().add(0.0, 60.0, 0.0);
      var pair = new net.minecraft.world.entity.monster.Husk[2];
      for (int i = 0; i < 2; i++) {
         pair[i] = EntityType.HUSK.create(level);
         pair[i].moveTo(sky.x + i, sky.y, sky.z);
         pair[i].setNoAi(true);
         pair[i].setNoGravity(true);
         level.addFreshEntity(pair[i]);
         Affixes.apply(pair[i], Affixes.Affix.VOLATILE.bit());
         pair[i].setHealth(1.0F);
      }
      pair[0].hurt(level.damageSources().genericKill(), Float.MAX_VALUE);
      var clock = (net.minecraft.world.level.storage.ServerLevelData)level.getLevelData();
      long now = level.getGameTime();
      var tick = new net.neoforged.neoforge.event.tick.ServerTickEvent.Post(() -> true, level.getServer());
      String fault = "";
      try {
         clock.setGameTime(now + 200L);
         Affixes.onServerTick(tick);
         clock.setGameTime(now + 400L);
         Affixes.onServerTick(tick);
      } catch (RuntimeException e) {
         fault = e.toString();
      } finally {
         clock.setGameTime(now);
      }
      this.check("a volatile creature's blast may kill another one without stopping the game " + fault,
         fault.isEmpty() && pair[0].isDeadOrDying() && pair[1].isDeadOrDying());
      pair[0].discard();
      pair[1].discard();
      // the owner's 20% more (2026-12-26), through the real event: a young creature, one of level 50 outside, and a wound's tick counted once
      var beast = EntityType.HUSK.create(level);
      beast.moveTo(player.getX() + 2.0, player.getY(), player.getZ());
      double[] took = new double[3];
      for (int i = 0; i < 3; i++) {
         Mobs.setLevel(beast, i == 0 ? 1 : 50);
         var hit = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(player,
            new net.neoforged.neoforge.common.damagesource.DamageContainer(i == 2 ? Fight.area(beast) : level.damageSources().mobAttack(beast), 10.0F));
         Mobs.onLevelledDamage(hit);
         took[i] = hit.getAmount() / Mobs.gapDamage(Mobs.level(beast), data.level);
      }
      this.check("every creature hits a fifth harder, and from level 50 on outside the Citadel with the 35% on top (" + java.util.Arrays.toString(took) + ")",
         Mobs.HARDER == 1.2 && Math.abs(took[0] - 12.0) < 0.01 && Math.abs(took[1] - 16.2) < 0.01 && Math.abs(took[2] - 16.2) < 0.01);
   }

   /** The quest book's milestones (docs/QUESTS.md): every one has its advancement, and they read the hunter's progress. */
   private void milestones(ServerLevel level, FakePlayer player, PlayerData data) {
      // the old class gear (docs/MAGIC.md): the switch is off in a new install, and the list is whole; against the real mods: runOldGearServer
      this.check("the old class gear is in circulation until its switch is on", !OldGear.on()
         && OldGear.conversions().isEmpty() != (OldGear.runesExist() && net.neoforged.fml.ModList.get().isLoaded("wizards")));
      this.check("279 old pieces are listed", OldGear.PIECES.size() == 279 && OldGear.PIECES.values().stream().allMatch(p -> OldGear.LOOT.containsKey(p.group()) && OldGear.WARES.containsKey(p.group())));
      this.check("a job rune is known by its name", OldGear.isJobRune(OldGear.rune("holy_guard", 3)) && !OldGear.isJobRune(net.minecraft.resources.ResourceLocation.parse("sgexpansion:rune_slate")));
      long missing = Milestones.ALL.stream().filter(m -> level.getServer().getAdvancements().get(Milestones.id(m)) == null).count();
      this.check("every milestone has its advancement (" + Milestones.ALL.size() + ")", missing == 0 && Milestones.ALL.size() == 162);
      this.check("a milestone nobody knows is awarded to nobody, and nothing breaks", !Milestones.award(player, "no_such_deed") && !Milestones.award(player, "Not a Name!") && !Milestones.award(player, null));
      int was = data.level;
      data.level = 7;
      java.util.function.Function<String, Boolean> at = id -> Milestones.ALL.stream().filter(m -> m.id().equals(id)).findFirst().orElseThrow().reached().test(player);
      this.check("at level 7 the level 5 milestone is reached and level 10 is not", at.apply("level_5") && !at.apply("level_10"));
      data.level = was;
      int got = data.num("grade.got");
      data.num("grade.got", 1);
      this.check("a graded material counts for the book", at.apply("graded_material"));
      data.num("grade.got", got);
      data.num("raid.cleared.frost", 1);
      int campsWas = data.num("guide.camps");
      data.num("guide.camps", 3);
      this.check("a cleared frost raid and three camps count for the side books, other families do not",
         at.apply("raid_frost") && !at.apply("raid_flame") && at.apply("camps_3") && !at.apply("camps_10"));
      data.extra.remove("raid.cleared.frost");
      data.num("guide.camps", campsWas);
      data.level = 4;
      this.check("no skill is usable at level 4, the first one at level 5 counts as learned for the book", !at.apply("skill_learned"));
      data.level = 5;
      this.check("a general skill unlocked by level counts as a skill learned", at.apply("skill_learned"));
      boolean noSpell = !at.apply("spell_learned");
      data.num("spell.learned", 1);
      this.check("a learned staff spell counts for the book, none does not", noSpell && at.apply("spell_learned"));
      data.num("spell.learned", 0);
      if (net.neoforged.fml.ModList.get().isLoaded("sgexpansion") && net.neoforged.fml.ModList.get().isLoaded("spell_engine")) {
         // for real: a scroll of the gear mod, read with a right-click
         var handWas = player.getMainHandItem();
         boolean before = at.apply("spell_learned"), scroll = false;
         try {
            var found = (net.minecraft.world.item.ItemStack) Class.forName("com.sgexpansion.api.SpellScrolls")
               .getMethod("random", ServerLevel.class, int.class, int.class, net.minecraft.util.RandomSource.class).invoke(null, level, 0, 4, level.random);
            scroll = !found.isEmpty();
            player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, found);
            net.neoforged.neoforge.common.CommonHooks.onItemRightClick(player, net.minecraft.world.InteractionHand.MAIN_HAND);
         } catch (ReflectiveOperationException e) {
            LOG.error("no spell scroll to read", e);
         }
         this.check("a spell scroll that is read counts for the book (scroll " + scroll + ")", !before && scroll && at.apply("spell_learned"));
         player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, handWas);
      }
      this.check("the king's bell grows louder inwards and downwards, and is silent on the last floor", KingsBell.land(0, false) > KingsBell.land(1500, false)
         && KingsBell.land(1500, false) > KingsBell.land(3000, false) && KingsBell.land(3000, false) > KingsBell.FAR && KingsBell.land(500, true) > KingsBell.land(500, false)
         && KingsBell.floor(19) > KingsBell.floor(1) && KingsBell.floor(19) <= 1.0F && KingsBell.floor(20) == 0.0F);
      net.minecraft.nbt.CompoundTag extraWas = data.extra.copy();
      for (String key : java.util.List.of("floor.solo", "floor.swift", "floor.together", "floor.solo.10")) {
         data.extra.remove(key);
      }
      Floors.trials(data, 10, 1, false, Floors.SWIFT);
      this.check("a boss floor cleared alone and slowly counts as alone, not as swift or as a party", at.apply("floor_solo") && at.apply("solo_surgeon")
         && !at.apply("floor_swift") && !at.apply("floor_together"));
      Floors.trials(data, 3, 2, true, 100L);
      this.check("a party floor on which somebody fell is swift but not unhurt", at.apply("floor_swift") && !at.apply("floor_together"));
      data.extra.merge(extraWas);
      for (String key : java.util.List.of("floor.solo", "floor.swift", "floor.together", "floor.solo.10")) {
         if (!extraWas.contains(key)) {
            data.extra.remove(key);
         }
      }
      data.level = was;
   }

   /** Graded Silent Gear's System bonuses (docs/GEAR.md), set directly since the dev run has no Silent Gear. */
   private void gearGrades(ServerLevel level, FakePlayer player, PlayerData data) {
      this.check("anvil: five-level enchantments go on to ten, one-level and capped ones stay, a level past the maximum is kept",
         Limitless.cap(5, 5, false, 10) == 10 && Limitless.cap(1, 1, false, 10) == 1 && Limitless.cap(3, 3, true, 10) == 3 && Limitless.cap(3, 4, true, 10) == 4
            && Limitless.cap(4, 4, false, 5) == 5 && Limitless.cap(5, 14, false, 10) == 14);
      var enchantments = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT);
      this.check("Protection ends at 5, Sharpness at 10, and Protection stops 70% of a blow but still 80% of a fall",
         Limitless.top(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.PROTECTION)) == 5
            && Limitless.top(enchantments.getHolderOrThrow(net.minecraft.world.item.enchantment.Enchantments.SHARPNESS)) == 10
            && Limitless.protection(40.0F, player.damageSources().generic()) == 17.5F && Limitless.protection(16.0F, player.damageSources().generic()) == 16.0F
            && Limitless.protection(20.0F, player.damageSources().fall()) == 20.0F);
      this.check("table: Sharpness V at an offer of 45, X at 100 and still at 300, a one-level enchantment stays, a strong offer costs more",
         Limitless.tableLevel(45, 1, 45, 5, false, 10) == 5 && Limitless.tableLevel(100, 1, 45, 5, false, 10) == 10
            && Limitless.tableLevel(300, 1, 45, 5, false, 10) == 10 && Limitless.tableLevel(300, 25, 25, 1, false, 10) == 1
            && Limitless.tableLevel(300, 1, 23, 3, true, 10) == 3 && Limitless.price(3, 30) == 3 && Limitless.price(3, 150) == 15);
      this.check("without Silent Gear Expansion a sword has no grade bonuses", GearGrades.of(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD)).isEmpty());
      var damage = player.getAttribute(Attributes.ATTACK_DAMAGE);
      net.minecraft.resources.ResourceLocation modId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gear_grade/minecraft/generic.attack_damage");
      GearGrades.setForTest(player, java.util.Map.of("strength", 10.0, "posture_damage", 20.0, "mana_regen", 10.0, "bane:undead", 25.0));
      var mod = damage.getModifier(modId);
      this.check("+10 Strength from gear adds ten ranks of Strength's damage", mod != null && Math.abs(mod.amount() - 10 * 0.012) < 1.0E-9);
      this.check("posture +20% and mana +10%", Math.abs(GearGrades.postureFactor(player) - 1.2F) < 1.0E-5 && Math.abs(GearGrades.manaFactor(player) - 1.1F) < 1.0E-5);
      var zombie = EntityType.ZOMBIE.create(level);
      var cow = EntityType.COW.create(level);
      boolean undead = Families.of(zombie) == Families.Family.UNDEAD;
      this.check("Bane of the undead: +25% to a zombie, nothing to a cow", (!undead || Math.abs(GearGrades.baneFactor(player, zombie) - 1.25F) < 1.0E-5)
         && GearGrades.baneFactor(player, cow) == 1.0F);
      GearGrades.setForTest(player, java.util.Map.of());
      this.check("taking the gear off takes the Strength away", damage.getModifier(modId) == null && GearGrades.postureFactor(player) == 1.0F);
      net.minecraft.util.RandomSource seeded = net.minecraft.util.RandomSource.create(7L);
      int[] got = new int[Rank.values().length];
      for (int n = 0; n < 10000; n++) {
         got[GearGrades.gradeFor(Rank.S, seeded).ordinal()]++;
      }
      this.check("an S boss never drops above S, S about 20%, A about 44%, B about 36% (" + java.util.Arrays.toString(got) + ")",
         got[0] + got[1] + got[2] == 0 && Math.abs(got[5] - 2000) < 250 && Math.abs(got[4] - 4400) < 300 && Math.abs(got[3] - 3600) < 300);
      boolean ceiling = true;
      for (Rank rank : Rank.values()) {
         for (int n = 0; n < 200; n++) {
            ceiling &= GearGrades.gradeFor(rank, seeded).ordinal() <= rank.ordinal();
         }
      }
      this.check("a boss's rank is the ceiling at every rank, and an E boss drops E", ceiling && GearGrades.gradeFor(Rank.E, seeded) == Rank.E);
      this.check("E to C bosses drop one, B and A two, S three", GearGrades.countFor(Rank.E) == 1 && GearGrades.countFor(Rank.C) == 1
         && GearGrades.countFor(Rank.B) == 2 && GearGrades.countFor(Rank.A) == 2 && GearGrades.countFor(Rank.S) == 3);
      this.check("the descent's bosses count as A and S", GearGrades.spireRank(10) == Rank.A && GearGrades.spireRank(20) == Rank.S);
      this.check("chest grades top out at E, then D from land level 30, C from 60", GearGrades.chestCeiling(1) == Rank.E
         && GearGrades.chestCeiling(30) == Rank.D && GearGrades.chestCeiling(85) == Rank.C);
      this.check("the Refinery raises a material one grade at a time, all the way to S", Refinery.next(null).to() == Rank.D
         && Refinery.next(Rank.E).to() == Rank.D && Refinery.next(Rank.D).to() == Rank.C && Refinery.next(Rank.C).to() == Rank.B
         && Refinery.next(Rank.B).to() == Rank.A && Refinery.next(Rank.A).to() == Rank.S && Refinery.next(Rank.S) == null);
      this.check("each step costs more: 5, 10, 20 levels, minor to supreme vials, failing 0%, 20%, 35%",
         Refinery.STEPS[0].levels() == 5 && Refinery.STEPS[1].levels() == 10 && Refinery.STEPS[2].levels() == 20
         && Refinery.STEPS[0].vial().get() == ModItems.MANA_VIAL_MINOR.get() && Refinery.STEPS[2].vial().get() == ModItems.MANA_VIAL_SUPREME.get()
         && Refinery.STEPS[0].fail() == 0.0F && Refinery.STEPS[2].fail() > Refinery.STEPS[1].fail());
      Refinery.Step a = Refinery.STEPS[3], s = Refinery.STEPS[4];
      this.check("grade A costs 40 levels and 4 vials and fails half the time; S costs 100, 8 and a catalyst and fails four in five",
         a.levels() == 40 && a.vials() == 4 && !a.catalyst() && a.fail() == 0.5F && s.levels() == 100 && s.vials() == 8 && s.catalyst() && s.fail() == 0.8F);
      var refineryAt = player.blockPosition().offset(3, 0, 3);
      level.setBlock(refineryAt, Refinery.BLOCK.get().defaultBlockState(), 3);
      this.check("the Refinery places, glows and has its recipe", level.getBlockState(refineryAt).is(Refinery.BLOCK.get())
         && level.getBlockState(refineryAt).getLightEmission(level, refineryAt) == 7
         && level.getServer().getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "refinery")).isPresent());
      level.setBlock(refineryAt, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 3);
      boolean gear = net.neoforged.fml.ModList.get().isLoaded("sgexpansion");
      this.check(gear ? "with the gear mod a boss drops graded material" : "without Silent Gear a boss drops no graded material",
         GearGrades.graded(Rank.S, Rank.S, seeded).isEmpty() != gear);
      this.recipeListeners(level);
      this.citadel(level);
   }

   /** The Citadel's endgame chests and its monsters' levels (docs/GEAR.md). The dev run has no Silent Gear, so only the odds are checked here. */
   private void citadel(ServerLevel level) {
      this.check("armour stops at most 65% of a Citadel blow in B gear, 72% in A, 80% in S", Math.abs(CitadelSpoils.lands(4.0F, 40.0F, 0.0F, 6.0F, CitadelSpoils.stops(Rank.B)) - 17.5F) < 0.01F
         && Math.abs(CitadelSpoils.lands(4.0F, 40.0F, 0.0F, 6.0F, CitadelSpoils.stops(Rank.A)) - 14.0F) < 0.01F && Math.abs(CitadelSpoils.lands(4.0F, 40.0F, 0.0F, 6.0F, CitadelSpoils.stops(Rank.S)) - 10.0F) < 0.01F
         && CitadelSpoils.stops((Rank)null) == CitadelSpoils.STOPS_B);
      this.check("a blow armour hardly stops stays as it is, and Resistance still counts", CitadelSpoils.lands(30.0F, 20.0F, 0.0F, 0.0F, 0.7) == 30.0F
         && Math.abs(CitadelSpoils.lands(2.0F, 40.0F, 5.0F, 3.0F, 0.7) - 7.5F) < 0.01F);
      this.check("only the Citadel's own chests are Citadel chests", "rare".equals(CitadelSpoils.kind(net.minecraft.resources.ResourceLocation.parse("hollow_crown:citadel/chests/rare")))
         && CitadelSpoils.kind(net.minecraft.resources.ResourceLocation.parse("minecraft:chests/end_city_treasure")) == null
         && CitadelSpoils.kind(net.minecraft.resources.ResourceLocation.parse("hollow_crown:valley/chests/wayside")) == null && CitadelSpoils.kind(null) == null);
      net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(11L);
      boolean never = true, last = true;
      int rareS = 0;
      int[] good = new int[6];
      CitadelSpoils.Tier[] tiers = {CitadelSpoils.STASH, CitadelSpoils.ROOM, CitadelSpoils.RARE, CitadelSpoils.HOARD, CitadelSpoils.BOSS, CitadelSpoils.LAST};
      for (int n = 0; n < 4000; n++) {
         never &= CitadelSpoils.grade(CitadelSpoils.ROOM, random).ordinal() >= Rank.B.ordinal() && CitadelSpoils.material(CitadelSpoils.ROOM, random).ordinal() >= Rank.A.ordinal();
         last &= CitadelSpoils.grade(CitadelSpoils.LAST, random) == Rank.S && CitadelSpoils.material(CitadelSpoils.LAST, random) == Rank.S;
         rareS += CitadelSpoils.grade(CitadelSpoils.RARE, random) == Rank.S ? 1 : 0;
         for (int i = 0; i < 6; i++) {
            good[i] += tiers[i].stacks() * (CitadelSpoils.grade(tiers[i], random).ordinal() - 1);
         }
         never &= CitadelSpoils.grade(CitadelSpoils.STASH, random).ordinal() >= Rank.B.ordinal();
      }
      this.check("no Citadel chest holds anything below grade B or an A metal", never);
      this.check("the last boss's chest and the vault are all S, a rare chest about 30% (" + rareS + " of 4000)", last && Math.abs(rareS - 1200) < 160);
      this.check("each kind of Citadel chest is better than the one before: stash, room, rare, hoard, boss, last " + java.util.Arrays.toString(good),
         good[0] < good[1] && good[1] < good[2] && good[2] < good[3] && good[3] < good[4] && good[4] < good[5]);
      // the descent's floors (owner, 2026-12-24: "yes better floor rewards")
      double[] deep = new double[Floors.FLOORS + 1];
      boolean deeper = true, replays = true, fits = true;
      for (int f = 1; f <= Floors.FLOORS; f++) {
         CitadelSpoils.Tier first = CitadelSpoils.floor(f, true), again = CitadelSpoils.floor(f, false);
         deep[f] = worth(first);
         deeper &= Floors.guardian(f) || f == 1 || deep[f] >= deep[Floors.guardian(f - 1) ? f - 2 : f - 1];
         replays &= worth(again) < deep[f] * 0.5 && again.stacks() == 1 && again.scroll() == 0.0F;
         fits &= CitadelSpoils.roll(level, random, first, null).size() <= 27;
      }
      this.check("a floor of the descent never pays less than the one above, floor 1 more than a room of the Citadel " + java.util.Arrays.toString(deep),
         deeper && deep[1] > worth(CitadelSpoils.ROOM) && deep[19] > deep[1]);
      this.check("both bosses of the descent pay more than Maledictus, the last the most", deep[10] > worth(CitadelSpoils.LAST) && deep[20] > deep[10] && deep[10] > deep[19]);
      this.check("a replay pays less than half and every floor's loot fits its chest", replays && fits);
      this.check("a boss's chest has a rune, boxes and vials even without Silent Gear", CitadelSpoils.roll(level, random, "boss", null).stream().anyMatch(s -> s.is(ModItems.SKILL_RUNE.get())));
      this.check("the climb: grounds 86, wings 90, keep 95, Warden 88, Maledictus 100, nobody else", CitadelSpoils.levelOf("hc_citadel_room_32") == 86 && CitadelSpoils.levelOf("hc_citadel_room_0") == 90
         && CitadelSpoils.levelOf("hc_citadel_room_63") == 95 && CitadelSpoils.levelOf("hc_citadel_boss_0") == 88 && CitadelSpoils.levelOf("hc_citadel_boss_5") == 100 && CitadelSpoils.levelOf("other") == 0);
      var guard = EntityType.ZOMBIE.create(level);
      var plain = EntityType.ZOMBIE.create(level);
      guard.addTag("hc_citadel_room_48");
      boolean taken = CitadelSpoils.level(guard, null);
      Mobs.setLevel(plain, Mobs.level(guard));
      this.check("a keep guard is level 95 to 98 with half as much health again (" + Mobs.level(guard) + ", " + guard.getMaxHealth() + ")", taken && Mobs.level(guard) >= 95 && Mobs.level(guard) <= 98
         && (Math.abs(guard.getMaxHealth() / plain.getMaxHealth() - 1.5F) < 0.01F || guard.getMaxHealth() >= 1024.0F) && guard.getHealth() == guard.getMaxHealth());
      // a zombie in the Warden's place has about 230 health by its level; the game's own limit is 1024 where no mod lifts it
      var warden = EntityType.ZOMBIE.create(level);
      warden.addTag("hc_citadel_boss_0");
      boolean met = CitadelSpoils.level(warden, null);
      double limit = ((net.minecraft.world.entity.ai.attributes.RangedAttribute)net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH.value()).getMaxValue();
      this.check("the Gate Warden has at least " + CitadelSpoils.BOSS_HEALTH[0] + " health, or all the game allows (" + warden.getMaxHealth() + ")",
         met && Math.abs(warden.getMaxHealth() - Math.min(limit, CitadelSpoils.BOSS_HEALTH[0])) < 1.0 && warden.getHealth() == warden.getMaxHealth());
      this.check("any other monster is left to the land", !CitadelSpoils.level(plain, null));
      // the bosses hit harder than their guards, and every blow of a guard or a floor creature is worth 50 (owner, 2026-12-24)
      var harm = net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE;
      var claw = level.damageSources().mobAttack(guard);
      boolean climbs = true;
      for (int i = 0; i < CitadelSpoils.BOSS_BLOW.length; i++) {
         climbs &= CitadelSpoils.BOSS_BLOW[i] >= 150.0 && (i == 0 || CitadelSpoils.BOSS_BLOW[i] >= CitadelSpoils.BOSS_BLOW[i - 1] && CitadelSpoils.BOSS_HEALTH[i] >= CitadelSpoils.BOSS_HEALTH[i - 1]);
      }
      this.check("the Gate Warden's attack is at least " + CitadelSpoils.BOSS_BLOW[0] + " (" + warden.getAttributeValue(harm) + "), and each boss is at least the one before it",
         climbs && warden.getAttributeValue(harm) >= CitadelSpoils.BOSS_BLOW[0] - 0.01);
      this.check("a castle guard's blow does what floor 1's of its health do, burning does not, and a monster outside keeps its own", CitadelSpoils.blow(guard, claw, 14.0F) == (float)CitadelSpoils.roomBlow(guard) && CitadelSpoils.roomBlow(guard) >= 60.0 && CitadelSpoils.blow(guard, claw, 377.0F) == 377.0F
         && CitadelSpoils.blow(guard, level.damageSources().onFire(), 1.0F) == 1.0F && CitadelSpoils.blow(plain, level.damageSources().mobAttack(plain), 3.0F) == 3.0F);
      this.check("a boss whose mod writes fixed blows hits with its attack (knife 14 of 11, dagger past armour), and a blow that already does is left",
         Math.abs(CitadelSpoils.raised(14.0F, 155.0, 11.0, false) - 197.3F) < 0.1F && Math.abs(CitadelSpoils.raised(4.0F, 155.0, 11.0, true) - 38.75F) < 0.01F && CitadelSpoils.raised(155.0F, 155.0, 11.0, false) == 155.0F);
      CitadelSpoils.deadly(plain, 1, 100);
      // against the castle's own at level 100: draugr 1,920, Haunted Guard 2,990, Mutant Zombie 8,980 and 71, crab 11,980 and 77
      double room = Mobs.healthFactor(100, false) * (1.0 + CitadelSpoils.ROOM_HEALTH);
      double[] twins = {32.0, 50.0, 150.0, 200.0}, claws = {60.0, 95.0, 170.0, 210.0};
      boolean above = true;
      for (CitadelSpoils.FloorRank rank : CitadelSpoils.FloorRank.values()) {
         double more = rank.health / (twins[rank.ordinal()] * room);
         above &= more > 1.0 && more < 1.15 && rank.attack == claws[rank.ordinal()];
      }
      this.check("floor 1 is a little stronger than the castle, rank for rank", above && CitadelSpoils.FloorRank.of(0.5) == CitadelSpoils.FloorRank.SMALL && CitadelSpoils.FloorRank.of(3.0) == CitadelSpoils.FloorRank.LEADER && CitadelSpoils.FloorRank.of(12.7) == null);
      boolean climbs2 = true;
      for (int floor = 2; floor <= 19; floor++) {
         climbs2 &= CitadelSpoils.deeper(floor, 110) > CitadelSpoils.deeper(floor - 1, 110) && CitadelSpoils.deeper(floor, 150) > CitadelSpoils.deeper(floor - 1, 150);
      }
      this.check("every floor is stronger than the one above it", climbs2);
      this.check("a floor creature's attack is at least 50, a real blow too, a touch stays light", plain.getAttributeValue(harm) >= 49.99 && CitadelSpoils.floorBlow(30.0F, 50.0, 50.0, true, false) == 50.0F
         && CitadelSpoils.floorBlow(12.5F, 50.0, 50.0, true, false) == 12.5F && CitadelSpoils.floorBlow(90.0F, 50.0, 50.0, true, false) == 62.0F && Math.abs(CitadelSpoils.floorBlow(144.0F, 50.0, 80.0, true, false) - 99.2F) < 0.01F && CitadelSpoils.floorBlow(50.0F, 50.0, 50.0, true, true) == 25.0F
         && Math.abs(CitadelSpoils.floorBlow(73.75F, 73.75, 73.75, true, true) - 25.0F) < 0.01F);
      this.check("a floor has its own level, or the hunter's if that is higher, and the last floors hit harder than the first", Floors.mobLevel(1, 90) == 101 && Floors.mobLevel(1, 130) == 130
         && Floors.mobLevel(20, 130) == 250 && Floors.mobLevel(10, 130) == 200 && CitadelSpoils.leastBlow(90) == 50.0 && CitadelSpoils.leastBlow(195) > 70.0);
      var surgeon = Deep.SURGEON.get().create(level);
      var patient = Deep.PATIENT.get().create(level);
      Mobs.setLevel(surgeon, Floors.mobLevel(10));
      Mobs.setLevel(patient, Floors.mobLevel(20));
      this.check("the descent's bosses outlast Maledictus, the last the most (" + surgeon.getMaxHealth() + ", " + patient.getMaxHealth() + "), or have all the game allows",
         surgeon.getMaxHealth() >= Math.min(limit, 142000.0) && patient.getMaxHealth() >= Math.min(limit, 198000.0) && patient.getAttributeValue(harm) > surgeon.getAttributeValue(harm));
      // at any level a boss keeps more health than any creature under it (owner, 2026-12-24)
      boolean kings = true;
      for (int hunter = 101; hunter <= 400; hunter++) {
         double grown = Mobs.healthFactor(hunter, false);
         kings &= CitadelSpoils.deepHealth(true, hunter) > CitadelSpoils.FloorRank.LEADER.health * CitadelSpoils.deeper(19, hunter)
            && CitadelSpoils.deepHealth(false, hunter) > CitadelSpoils.FloorRank.LEADER.health * CitadelSpoils.deeper(11, hunter)
            && CitadelSpoils.BOSS_HEALTH[0] * Mobs.healthFactor(hunter, true) / Mobs.healthFactor(100, true) > 200.0 * (1.0 + CitadelSpoils.ROOM_HEALTH) * grown;
      }
      CitadelSpoils.deadly(patient, 20, 200);
      this.check("bosses stay above their floors' leaders and the castle's largest guards at every level (the Patient has " + patient.getMaxHealth() + " at 200)", kings
         && patient.getMaxHealth() >= Math.min(limit, CitadelSpoils.deepHealth(true, 200)) - 1.0);
      // the owner's double health and 15% (2026-12-27), and more for the last boss; put on once however often it is asked for, and not paid for
      CitadelSpoils.deadly(surgeon, 10, 150);
      var small = EntityType.ZOMBIE.create(level);
      Mobs.setLevel(small, 1);
      float bare = small.getMaxHealth();
      double[] hits = {Mobs.harder(small), 0.0, Mobs.harder(surgeon), Mobs.harder(patient)};
      CitadelSpoils.deadly(small, 1, 100);
      CitadelSpoils.deadly(small, 1, 100);
      hits[1] = Mobs.harder(small);
      this.check("everything in the descent has twice the health, the last boss three times (" + bare + ", " + small.getMaxHealth() + ", " + CitadelSpoils.descentHealth(patient) + ")",
         Math.abs(small.getMaxHealth() / bare - 2.0F) < 0.001F && small.getHealth() == small.getMaxHealth() && CitadelSpoils.descentHealth(small) == 2.0
         && CitadelSpoils.descentHealth(surgeon) == 2.0 && CitadelSpoils.descentHealth(patient) == 3.0 && CitadelSpoils.descentHealth(guard) == 1.0);
      this.check("and hits 15% harder, the last boss half as hard again (" + java.util.Arrays.toString(hits) + ")", Math.abs(hits[0] - 1.2) < 1.0E-9 && Math.abs(hits[1] - 1.38) < 1.0E-9
         && Math.abs(hits[2] - 1.38) < 1.0E-9 && Math.abs(hits[3] - 1.794) < 1.0E-9 && Math.abs(Mobs.harder(guard) - 1.2) < 1.0E-9);
      CitadelSpoils.Pace spent = new CitadelSpoils.Pace();
      this.check("one blow on a boss has no limit, but uses up the seconds after it", new CitadelSpoils.Pace().lands(5000.0F, 100L) == 5000.0F && spent.lands(14000.0F, 100L) == 14000.0F
         && spent.lands(700.0F, 120L) == 0.0F && spent.lands(700.0F, 200L) == 700.0F
         && CitadelSpoils.PACED.contains(net.minecraft.resources.ResourceLocation.parse("legendary_monsters:cloud_golem")) && CitadelSpoils.PACED.contains(net.minecraft.resources.ResourceLocation.parse("cataclysm:scylla")) && CitadelSpoils.PACED.contains(net.minecraft.resources.ResourceLocation.parse("legendary_monsters:the_obliterator")));
      CitadelSpoils.Pace pace = new CitadelSpoils.Pace();
      double lost = 0.0;
      for (int tick = 0; tick < 1200; tick += 8) {
         lost += pace.lands(3000.0F, tick);
      }
      this.check("a minute of heavy blows takes about 3500 a second (" + lost / 60.0 + ")", lost / 60.0 > 3450.0 && lost / 60.0 < 3650.0);
      boolean heirs = true;
      for (int hunter = 100; hunter <= 400; hunter++) {
         double health = CitadelSpoils.BOSS_HEALTH[5] * Mobs.healthFactor(hunter, true) / Mobs.healthFactor(100, true);
         double attack = CitadelSpoils.BOSS_BLOW[5] * (1.0 + Mobs.monsterDamage(hunter)) / (1.0 + Mobs.monsterDamage(100));
         int tenth = Floors.mobLevel(10, hunter), twentieth = Floors.mobLevel(20, hunter);
         double surgeonBlow = 1.26 * CitadelSpoils.deepBlow(false, tenth, hunter) * Mobs.gapDamage(tenth, hunter);
         heirs &= CitadelSpoils.deepHealth(false, hunter) > health && CitadelSpoils.deepHealth(true, hunter) > CitadelSpoils.deepHealth(false, hunter)
            && surgeonBlow > attack && 1.35 * CitadelSpoils.deepBlow(true, twentieth, hunter) * Mobs.gapDamage(twentieth, hunter) > surgeonBlow;
      }
      this.check("for any hunter the Surgeon is stronger than Maledictus and the Patient than the Surgeon", heirs);
   }

   /** One number for how good a kind of chest is: materials by amount and grade, gear, boxes and vials. Runes are left out: Floors adds the bosses'. */
   private static double worth(CitadelSpoils.Tier t) {
      return t.stacks() * (2 + t.most()) / 2.0 * (1.0 + t.s()) * (1.0 + t.endgame()) + 6.0 * t.gear() * t.gearChance() + 2.0 * t.boxes() + t.vials() + 5.0 * t.catalyst() + 3.0 * t.scroll();
   }

   private void meals(ServerLevel level, FakePlayer player, PlayerData data) {
      this.check("a snack is nothing, 6 hunger is a meal, 10 a feast", Meals.tier(4) == 0 && Meals.tier(6) == 1 && Meals.tier(9) == 1 && Meals.tier(10) == 2
         && Meals.duration(8) == 4800L && Meals.duration(40) == Meals.LONGEST);
      data.num("fed.tier", 0);
      data.time("fed.until", 0L);
      long now = level.getGameTime();
      this.check("an unfed hunter earns plain XP", Meals.fed(data, now) == 0 && Meals.boosted(data, now, 1000L) == 1000L && !Meals.eat(player, 2));
      this.check("a meal is +10% for its time", Meals.eat(player, 8) && Meals.fed(data, now) == 1 && Meals.boosted(data, now, 1000L) == 1100L
         && Meals.fed(data, now + 4800L) == 0);
      this.check("a feast replaces a meal, a meal does not replace a feast", Meals.eat(player, 14) && Meals.boosted(data, now, 1000L) == 1200L && !Meals.eat(player, 8)
         && Meals.fed(data, now) == 2);
      int levelWas = data.level;
      Sys.setLevel(player, 50);
      data.xp = 0L;
      long flat = Sys.addXp(player, 100L, false);
      this.check("quest XP (/system xp) is flat: a feast does not raise it", flat == 100L && data.xp == 100L);
      data.xp = 0L;
      Sys.addXp(player, 100L);
      this.check("Well Fed raises what the System pays (" + data.xp + ")", data.xp == 120L);
      Sys.setLevel(player, levelWas);
      data.num("fed.tier", 0);
      data.time("fed.until", 0L);
      this.puffish(player, data);
   }

   /** One progression (owner, 2026-12-20): skill tree points only from System levels, filling both trees by about level 90. */
   private void puffish(FakePlayer player, PlayerData data) {
      this.check("Class Skills: a point every 7 levels, 13 (its limit) by level 91", PuffishLink.points(PuffishLink.CLASS, 6) == 0
         && PuffishLink.points(PuffishLink.CLASS, 7) == 1 && PuffishLink.points(PuffishLink.CLASS, 91) == 13);
      this.check("Weapon Skills: a point every 15 levels, 6 (its limit) by level 90", PuffishLink.points(PuffishLink.WEAPON, 14) == 0
         && PuffishLink.points(PuffishLink.WEAPON, 15) == 1 && PuffishLink.points(PuffishLink.WEAPON, 90) == 6);
      this.check("trees are told apart by name", PuffishLink.kind(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("skill_tree_rpgs", "class_skills")) == PuffishLink.CLASS
         && PuffishLink.kind(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("skill_tree_rpgs", "weapon_skills")) == PuffishLink.WEAPON
         && PuffishLink.kind(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("other", "tree")) == PuffishLink.OTHER);
      this.check("a fake player never syncs", PuffishLink.sync(player) == 0);
      if (!PuffishLink.loaded()) {
         LOG.info("[sololeveling selftest] Puffish Skills is not in this run (-PwithPuffish adds it); its live checks are skipped");
         return;
      }
      net.minecraft.resources.ResourceLocation classTree = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("skill_tree_rpgs", "class_skills");
      net.minecraft.resources.ResourceLocation weaponTree = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("skill_tree_rpgs", "weapon_skills");
      net.minecraft.resources.ResourceLocation control = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "control_tree");
      this.check("Skill Tree's trees have no experience of their own; other trees keep theirs (" + PuffishLink.hasExperience(classTree) + " " + PuffishLink.hasExperience(weaponTree) + " " + PuffishLink.hasExperience(control) + ")",
         Boolean.FALSE.equals(PuffishLink.hasExperience(classTree)) && Boolean.FALSE.equals(PuffishLink.hasExperience(weaponTree))
            && Boolean.TRUE.equals(PuffishLink.hasExperience(control)));
      int levelWas = data.level;
      Sys.setLevel(player, 30);
      java.util.List<PuffishLink.Change> changes = PuffishLink.apply(player, false);
      java.util.Map<net.minecraft.resources.ResourceLocation, PuffishLink.Change> by = new java.util.HashMap<>();
      changes.forEach(c -> by.put(c.category(), c));
      this.check("at level 30 the System sets 4 Class, 2 Weapon and 4 other points (" + changes + ")", changes.size() == 3
         && by.get(classTree).after() == 4 && by.get(classTree).left() == 4 && by.get(weaponTree).after() == 2 && by.get(control).after() == 4);
      Sys.setLevel(player, 31);
      java.util.List<PuffishLink.Change> again = PuffishLink.apply(player, false);
      this.check("setting again hands nothing out twice", again.stream().allMatch(c -> c.before() == c.after()) && again.size() == 3);
      Sys.setLevel(player, levelWas);
      PuffishLink.apply(player, false);
   }

   private void gates(ServerLevel level, FakePlayer player, PlayerData data) {
      this.check("a gate is the hunter's rank, or now and then the one above; S has none above", Gates.rankFor(30, 0.5F) == Rank.C && Gates.rankFor(30, 0.1F) == Rank.B
         && Gates.rankFor(90, 0.0F) == Rank.S);
      this.check("gate creatures keep pace with the hunter and the lord is above them", Gates.mobLevel(30, Rank.C, 1, false) == 31
         && Gates.mobLevel(30, Rank.B, 4, true) == 50 && Gates.waveSize(Rank.E, 1) == 3 && Gates.waveSize(Rank.S, 4) == 7);
      this.check("a gate pays 80% of a level, more if it outranked the hunter, double if red", Gates.reward(50, false, false) == Math.round(Sys.rewardBasis(50) * 0.8)
         && Gates.reward(50, true, false) == Math.round(Sys.rewardBasis(50) * 1.2) && Gates.reward(50, true, true) == Math.round(Sys.rewardBasis(50) * 2.4));
      int levelWas = data.level;
      Sys.setLevel(player, 30);
      net.minecraft.world.phys.Vec3 at = player.position().add(6.0, 0.0, 0.0);
      Gates.openAt(player, at, Rank.C, false, false);
      this.check("a gate opens and waits", Gates.state(player) == Gates.WAITING && data.num("gate.state") == Gates.WAITING && Gates.wave(player).isEmpty());
      Gates.stepNow(player);
      this.check("it does nothing until the hunter steps in", Gates.state(player) == Gates.WAITING);
      net.minecraft.world.phys.Vec3 home = player.position();
      player.setPos(at.x, at.y, at.z);
      Gates.stepNow(player);
      this.check("stepping in starts wave 1 (" + Gates.wave(player).size() + " out)", Gates.state(player) == Gates.ACTIVE && data.num("gate.wave") == 1
         && Gates.wave(player).size() == Gates.waveSize(Rank.C, 1) && Mobs.level(Gates.wave(player).get(0)) == 31);
      int cleared = data.num("gate.cleared");
      long xpWas = data.xp;
      int lvWas = data.level;
      boolean lordSeen = false;
      for (int wave = 1; wave <= Gates.WAVES && Gates.state(player) == Gates.ACTIVE; wave++) {
         for (net.minecraft.world.entity.Mob mob : Gates.wave(player)) {
            lordSeen |= mob.hasCustomName() && Integer.bitCount(Affixes.mask(mob)) == 2;
            Affixes.apply(mob, 0);
            mob.discard();
         }
         Gates.stepNow(player);
      }
      this.check("the last wave brings a Gate Lord with two affixes", lordSeen);
      this.check("clearing every wave closes the gate and pays", Gates.state(player) == 0 && data.num("gate.state") == 0 && data.num("gate.cleared") == cleared + 1
         && (data.level > lvWas || data.xp > xpWas));
      Gates.openAt(player, at, Rank.C, true, true);
      Gates.stepNow(player);
      this.check("a red gate has six waves", data.num("gate.waves") == Gates.RED_WAVES && data.num("gate.red") == 1 && Gates.state(player) == Gates.ACTIVE);
      player.setPos(home.x + 200.0, home.y, home.z);
      Gates.stepNow(player);
      this.check("leaving a gate fails it and takes its creatures away", Gates.state(player) == 0);
      player.setPos(home.x, home.y, home.z);
      Sys.setLevel(player, levelWas);
   }

   /** Sealed gates: the roll, sites by land, the record, the chest, the four built environments, and a run of each clear. */
   private void sealedGates(ServerLevel level, FakePlayer player, PlayerData data) {
      net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(42L);
      boolean ePurge = true;
      boolean dNoHold = true;
      boolean holdNoClock = true;
      boolean twistRank = true;
      boolean packs = true;
      int[] clears = new int[3];
      java.util.Set<GateRoll.Environment> envs = new java.util.HashSet<>();
      for (int i = 0; i < 3000; i++) {
         Rank rank = Rank.values()[i % Rank.values().length];
         GateRoll.Roll roll = GateRoll.roll(rank, random);
         envs.add(roll.environment());
         if (rank == Rank.E) {
            ePurge &= roll.clear() == GateRoll.Clear.PURGE && roll.twist() == GateRoll.Twist.NONE && !roll.red();
         }
         if (rank == Rank.D) {
            dNoHold &= roll.clear() != GateRoll.Clear.HOLD;
         }
         if (rank.ordinal() >= Rank.C.ordinal()) {
            clears[roll.clear().ordinal()]++;
         }
         holdNoClock &= !(roll.clear() == GateRoll.Clear.HOLD && roll.twist() == GateRoll.Twist.TIME_LIMIT);
         twistRank &= roll.twist().from <= rank.ordinal();
         packs &= GateRoll.Roll.unpack(roll.pack()).equals(roll);
      }
      this.check("a rank E gate is always a purge with no twist", ePurge);
      this.check("rank D gates purge or hunt; a hold never has the time limit; twists only from their rank", dNoHold && holdNoClock && twistRank);
      this.check("from C all three clears roll, purge the most (" + java.util.Arrays.toString(clears) + ")", clears[0] > clears[1] && clears[0] > clears[2]
         && clears[1] > 0 && clears[2] > 0 && envs.size() == 4);
      this.check("a gate's roll survives packing", packs);
      this.check("A and S always have a twist, E never", GateRoll.TWIST_CHANCE[Rank.A.ordinal()] == 1.0F && GateRoll.TWIST_CHANCE[Rank.E.ordinal()] == 0.0F);
      // sites by land
      this.check("a gate's rank is the land's: E far out, S near the fog", SealedGates.rankAt(30_000) == Rank.E && SealedGates.rankAt(Rings.FOG_RADIUS + 300) == Rank.S
         && SealedGates.rankAt(9000) == Rank.of(Rings.zoneLevel(9000)));
      int outer = 0;
      int inner = 0;
      int fog = 0;
      for (int cx = 0; cx < 120; cx++) {
         for (int cz = 0; cz < 120; cz++) {
            outer += SealedGates.holdsGate(99L, 1900 + cx, cz) ? 1 : 0;
            inner += SealedGates.holdsGate(99L, 200 + cx, 120 + cz) ? 1 : 0;
            fog += SealedGates.holdsGate(99L, cx - 60, cz - 60) ? 1 : 0;
         }
      }
      this.check("gates are rarer the higher the rank, and none inside the fog (outer " + outer + ", inner " + inner + ")", outer > inner && inner > 0 && fog == 0);
      // the record
      PlayerData record = new PlayerData();
      GateRecord.ban(record, Rank.E);
      boolean eFree = GateRecord.banned(record) == null;
      GateRecord.ban(record, Rank.C);
      GateRecord.tally(record);
      boolean barred = GateRecord.banned(record, Rank.C) && !GateRecord.banned(record, Rank.D);
      GateRecord.cleared(record, Rank.E);
      GateRecord.cleared(record, Rank.D);
      boolean still = GateRecord.banned(record, Rank.C);
      GateRecord.cleared(record, Rank.D);
      this.check("a wipe bars the tier until two below it are cleared; E bars nothing; the tally stays", eFree && barred && still && GateRecord.banned(record) == null
         && GateRecord.fails(record) == 1 && GateRecord.clears(record) == 3);
      // which gates: each once, however often and in whatever colour; an old save knows only the number
      boolean none = GateRecord.kinds(record) == 0;
      GatePlan first = GatePlan.of(Rank.E).get(0), last = GatePlan.at(48);
      GateRecord.cleared(record, Rank.E, first);
      GateRecord.cleared(record, Rank.E, first);
      boolean once = GateRecord.kinds(record) == 1 && GateRecord.has(record, first.index) && !GateRecord.has(record, 2) && !GateRecord.has(record, 48);
      GateRecord.cleared(record, Rank.S, last);
      GateRecord.cleared(record, Rank.E, null);
      this.check("a gate cleared twice counts once by kind, the last of the 48 too, and clears from before are kept as a number", none && once && GateRecord.kinds(record) == 2 && GateRecord.has(record, 48)
         && GateRecord.kinds(record, Rank.S) == 1 && GateRecord.kinds(record, Rank.E) == 1 && GateRecord.kinds(record, Rank.A) == 0 && GateRecord.clears(record) == 7);
      boolean same = true;
      for (int index = 1; index <= 48; index++) {
         GatePlan plan = GatePlan.at(index);
         same &= plan != null && plan.index == index;
      }
      this.check("all 48 gates have their own number", same);
      // the chest
      net.minecraft.world.SimpleContainer chest = GateSpoils.roll(Rank.A, GatePlan.of(Rank.A).get(0), GateRoll.Clear.PURGE, false, random);
      int runes = 0;
      int boxes = 0;
      int other = 0;
      for (int i = 0; i < chest.getContainerSize(); i++) {
         net.minecraft.world.item.ItemStack stack = chest.getItem(i);
         if (stack.is(ModItems.SKILL_RUNE.get())) {
            runes += stack.getCount();
         } else if (stack.is(ModItems.REWARD_BOX.get())) {
            boxes++;
         } else if (!stack.isEmpty() && !stack.is(ModItems.SKILL_SCROLL.get())) {
            other++;
         }
      }
      this.check("the Lord's chest: runes by rank, a Reward Box and treasure from the tier (" + runes + ", " + other + ")", runes == GateSpoils.RUNES[Rank.A.ordinal()]
         && boxes == 1 && other >= 8 && GateSpoils.tier(Rank.S, true) == 6 && GateSpoils.tier(Rank.E, false) == 0);
      // never past the Citadel (owner, 2026-12-26)
      boolean poorer = true;
      for (Rank rank : Rank.values()) {
         poorer &= GateSpoils.runes(rank, true) <= CitadelSpoils.BOSS.runes() && GateSpoils.SCROLL[rank.ordinal()] + GateSpoils.RED_SCROLL < CitadelSpoils.BOSS.scroll();
      }
      this.check("no gate's chest holds more runes or surer scrolls than a boss of the Citadel", poorer);
      this.spoils(random);
      StringBuilder over = new StringBuilder();
      int lords = 0;
      for (var holder : Deep.CREATURES) {
         if (holder.get().create(level) instanceof GateLord lord && !(lord instanceof AshLord)) {
            lords++;
            for (Rank rank : Rank.values()) {
               Mobs.setLevel(lord, Rings.CENTRE_LEVEL + SealedGates.LORD_LEVELS);
               GateLords.limit(lord, rank);
               if (lord.getMaxHealth() > GateLords.mostHealth(rank) + 1.0 || lord.getMaxHealth() >= CitadelSpoils.BOSS_HEALTH[0]
                  || lord.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE) >= CitadelSpoils.BOSS_BLOW[0]) {
                  over.append(lord.getType()).append(rank).append(' ');
               }
            }
            lord.discard();
         }
      }
      this.check("no Lord of the " + lords + " new ones is stronger than the Citadel's weakest boss (" + over + ")", lords >= 8 && over.isEmpty());
      this.check("teleport items and linked storage are stopped inside, buckets are not", SealedGates.blockedInside(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.ENDER_PEARL))
         && !SealedGates.blockedInside(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WATER_BUCKET))
         && !SealedGates.blockedInside(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.IRON_SWORD)));
      // the four environments, built whole
      for (GateRoll.Environment env : GateRoll.Environment.values()) {
         GateSpace.Layout layout = SealedGates.preview(level.getServer(), env, GateRoll.Clear.PURGE, Rank.C, 9000 + env.ordinal());
         boolean standing = layout != null && level.getBlockState(layout.entry.below()).blocksMotion() && level.getBlockState(layout.entry).isAir()
            && level.getBlockState(layout.entry.above()).isAir();
         boolean rooms = layout != null && layout.rooms.size() == GateSpace.rooms(Rank.C) && layout.hall != null && !layout.seal.isEmpty()
            && layout.rooms.stream().allMatch(r -> !r.spawns().isEmpty());
         boolean spawnsOk = layout != null && layout.rooms.stream().flatMap(r -> r.spawns().stream()).allMatch(p -> level.getBlockState(p.below()).blocksMotion());
         int lights = 0;
         int solid = 0;
         if (layout != null) {
            for (net.minecraft.core.BlockPos p : net.minecraft.core.BlockPos.betweenClosed(layout.hall.centre().offset(-14, -1, -14), layout.hall.centre().offset(14, 14, 14))) {
               net.minecraft.world.level.block.state.BlockState state = level.getBlockState(p);
               lights += state.getLightEmission(level, p) > 0 ? 1 : 0;
               solid += state.isAir() ? 0 : 1;
            }
         }
         this.check(env.key + ": the gate is built with rooms, a hall, a seal and lights (" + lights + " lights)", standing && rooms && spawnsOk && lights >= 6 && solid > 500);
         if (layout != null) {
            GateSpace.wipeNow(level, layout.box);
         }
      }
      // a run: a C purge in the Barrow, from the ring to the chest and home
      net.minecraft.world.phys.Vec3 home = player.position();
      int levelWas = data.level;
      Sys.setLevel(player, 30);
      var moverWas = Party.mover;
      Party.mover = (hunter, world, x, y, z) -> hunter.setPos(x, y, z);
      data.num("summon.set", 0);
      net.minecraft.core.BlockPos at = player.blockPosition().offset(10, 0, 0);
      SealedGates.Site site = SealedGates.placeAt(level, at, Rank.C, new GateRoll.Roll(GateRoll.Environment.BARROW, GateRoll.Clear.PURGE, GateRoll.Twist.NONE, false));
      this.check("a gate stone stands open with crying obsidian at its foot", site.state == SealedGates.OPEN && level.getBlockState(at.below()).is(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN));
      // a member of a party asks the leader before the gate is opened (owner, 2026-12-26)
      Party.reset();
      java.util.Map<java.util.UUID, net.minecraft.server.level.ServerPlayer> all = new java.util.HashMap<>();
      var lookupWas = Party.lookup;
      Party.lookup = all::get;
      FakePlayer head = hunter(level, "GateAsh", player, all);
      FakePlayer member = hunter(level, "GateBryn", player, all);
      FakePlayer third = hunter(level, "GateCole", player, all);
      FakePlayer fourth = hunter(level, "GateDrew", player, all);
      Party.create(head);
      Party.join(member, Party.of(head));
      Party.join(third, Party.of(head));
      Party.join(fourth, Party.of(head));
      SealedGates.ask(member, site);
      Party.answer(member, Party.promptOf(member.getUUID()), true);
      boolean waits = Party.promptOf(head.getUUID()) != 0 && !site.busy;
      Party.answer(head, Party.promptOf(head.getUUID()), false);
      this.check("a member's yes at a sealed gate asks the leader; a refusal leaves the gate as it was", waits && !site.busy && site.state == SealedGates.OPEN && SealedGates.runState(member) == 0);
      SealedGates.ask(third, site);
      Party.answer(third, Party.promptOf(third.getUUID()), true);
      int late = Party.promptOf(head.getUUID());
      site.state = SealedGates.LOST;
      Party.answer(head, late, true);
      this.check("the gate is gone when the leader's yes comes: nothing opens", late != 0 && !site.busy && SealedGates.runState(third) == 0 && Party.of(head).request == 0
         && Party.promptOf(member.getUUID()) == 0);
      site.state = SealedGates.OPEN;
      SealedGates.ask(fourth, site);
      Party.answer(fourth, Party.promptOf(fourth.getUUID()), true);
      Party.answer(head, Party.promptOf(head.getUUID()), true);
      this.check("the leader agrees: the gate opens, and only the others are asked", site.busy && SealedGates.runState(fourth) == SealedGates.OPENING
         && Party.promptOf(head.getUUID()) == 0 && Party.promptOf(member.getUUID()) != 0 && Party.promptOf(third.getUUID()) != 0);
      Party.answer(member, Party.promptOf(member.getUUID()), true);
      SealedGates.stepNow(fourth, 1);
      boolean held = SealedGates.runState(fourth) == SealedGates.OPENING;
      Party.answer(third, Party.promptOf(third.getUUID()), false);
      SealedGates.stepNow(fourth, 1);
      GateSpace.Layout shared = SealedGates.layoutOf(fourth);
      boolean together = shared != null;
      for (FakePlayer hunter : new FakePlayer[] {head, member, fourth}) {
         together &= shared != null && SealedGates.runState(hunter) == SealedGates.ACTIVE && SealedGates.inside(hunter) && shared.inside(hunter.blockPosition());
      }
      this.check("it waits for every answer, then all who agreed are taken in together", held && together);
      this.check("whoever said no stays outside", SealedGates.runState(third) == 0 && !SealedGates.inside(third));
      SealedGates.endNow(fourth);
      this.check("the shared gate is closed again for the next check", !site.busy && site.state == SealedGates.OPEN && SealedGates.runState(head) == 0);
      for (FakePlayer hunter : new FakePlayer[] {head, member, third, fourth}) {
         hunter.setData(SoloLeveling.DATA, new PlayerData());
      }
      Party.reset();
      Party.lookup = lookupWas;
      SealedGates.ask(player, site);
      int asked = Party.promptOf(player.getUUID());
      this.check("stepping into the ring shows the entrance panel", asked != 0);
      Party.answer(player, asked, true);
      this.check("yes opens the gate: it is built in its own space", SealedGates.runState(player) == SealedGates.OPENING && site.busy);
      SealedGates.stepNow(player, 1);
      GateSpace.Layout layout = SealedGates.layoutOf(player);
      this.check("a solo hunter is taken in and the gate seals", SealedGates.runState(player) == SealedGates.ACTIVE && layout != null && layout.inside(player.blockPosition())
         && data.num("sgate.in") == 1 && data.extra.contains("sgate.snap") && data.num("sgate.state") == SealedGates.ACTIVE && SealedGates.inside(player));
      this.check("inside a gate Puffish points are held", PuffishLink.sync(player) == 0);
      SealedGates.Site other2 = site;
      SealedGates.ask(player, other2);
      this.check("one party per gate: nobody is asked into a gate in use", Party.promptOf(player.getUUID()) == 0 || !SealedGates.open(player, other2));
      boolean woke = true;
      boolean levels = true;
      boolean elitesOk = true;
      for (GateSpace.Room room : layout.rooms) {
         player.setPos(room.centre().getX() + 0.5, room.centre().getY(), room.centre().getZ() + 0.5);
         SealedGates.stepNow(player, 10);
         java.util.List<net.minecraft.world.entity.Mob> mobs = SealedGates.mobsOf(player);
         woke &= mobs.size() == SealedGates.roomSize(Rank.C, GateRoll.Clear.PURGE) + SealedGates.elites(Rank.C, GateRoll.Twist.NONE);
         levels &= mobs.stream().allMatch(m -> Mobs.level(m) >= Math.max(site.land, Rank.C.level));
         elitesOk &= mobs.stream().filter(net.minecraft.world.entity.Mob::hasCustomName).count() == SealedGates.elites(Rank.C, GateRoll.Twist.NONE);
         this.check("the seal holds until every room is clear", !SealedGates.sealOpen(player));
         for (net.minecraft.world.entity.Mob mob : mobs) {
            mob.discard();
         }
         SealedGates.stepNow(player, 10);
      }
      this.check("each room wakes as a hunter reaches it, at the gate's level, with its elite", woke && levels && elitesOk);
      this.check("every room clear: the seal on the hall breaks", SealedGates.sealOpen(player) && level.getBlockState(layout.seal.getFirst()).isAir());
      net.minecraft.core.BlockPos hall = layout.hall.centre();
      player.setPos(hall.getX() + 0.5, hall.getY(), hall.getZ() + 0.5);
      SealedGates.stepNow(player, 10);
      net.minecraft.world.entity.Mob lord = SealedGates.lordOf(player);
      this.check("entering the hall raises the Mound King, a Lord of two phases", lord != null && lord.getType() == net.minecraft.world.entity.EntityType.WITHER_SKELETON
         && lord.hasCustomName() && lord.getCustomName().getString().contains("Mound King") && data.num("sgate.phases") == 2
         && Mobs.level(lord) == Math.max(site.land, Rank.C.level) + SealedGates.LORD_LEVELS && lord.getMaxHealth() > 200.0F);
      if (lord != null) {
         lord.setHealth(lord.getMaxHealth() * 0.4F);
         SealedGates.stepNow(player, 1);
         this.check("at half health the Lord turns to phase II and cannot be hurt for a moment", SealedGates.lordPhase(player) == 2 && lord.isInvulnerable());
         SealedGates.stepNow(player, GateLords.TURN_TICKS + 1);
         this.check("then it can be hurt again", !lord.isInvulnerable());
         lord.discard();
      }
      long xpWas = data.xp;
      int lvWas = data.level;
      int clearsWas = GateRecord.clears(data);
      int kindsWas = GateRecord.kinds(data);
      SealedGates.stepNow(player, 10);
      net.minecraft.world.SimpleContainer mine = SealedGates.chestOf(player);
      this.check("the Lord dead: the gate is cleared, pays, sets down the chest and goes dark", SealedGates.runState(player) == SealedGates.EXITING
         && (data.level > lvWas || data.xp > xpWas) && GateRecord.clears(data) == clearsWas + 1 && GateRecord.kinds(data) == kindsWas + (site.roll.plan() == null || kindsWas > 0 ? 0 : 1) && mine != null && !mine.isEmpty()
         && level.getBlockState(layout.chest).is(net.minecraft.world.level.block.Blocks.CHEST) && site.state == SealedGates.CLEARED
         && level.getBlockState(at.below()).is(net.minecraft.world.level.block.Blocks.OBSIDIAN));
      SealedGates.agreeNow(player);
      SealedGates.stepNow(player, 10);
      this.check("everyone agrees: all go home and the gate is over", SealedGates.runState(player) == 0 && data.num("sgate.in") == 0 && !SealedGates.inside(player)
         && player.position().distanceTo(home) < 4.0 && data.num("sgate.state") == 0);
      GateSpace.wipeNow(level, layout.box);
      this.plannedGates(level, player, data, home);
      // a hunt that wipes: the Lord is loose from the start; a fall rewinds, bars the tier and adds to the tally
      player.setPos(home.x, home.y, home.z);
      net.minecraft.core.BlockPos at2 = player.blockPosition().offset(-12, 0, 0);
      SealedGates.Site hunt = SealedGates.placeAt(level, at2, Rank.D, new GateRoll.Roll(GateRoll.Environment.HIVE, GateRoll.Clear.HUNT, GateRoll.Twist.DARKNESS, false));
      player.getInventory().clearContent();
      player.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND, 7));
      int failsWas = GateRecord.fails(data);
      int levelIn = data.level;
      this.check("a gate already cleared cannot be opened again", !SealedGates.open(player, site));
      this.check("the hunt gate opens", SealedGates.open(player, hunt));
      SealedGates.stepNow(player, 1);
      GateSpace.Layout huntLayout = SealedGates.layoutOf(player);
      net.minecraft.world.entity.Mob queen = SealedGates.lordOf(player);
      this.check("in a hunt the Brood Queen is loose from the start", SealedGates.runState(player) == SealedGates.ACTIVE && queen != null
         && queen.getType() == net.minecraft.world.entity.EntityType.SPIDER && data.num("sgate.lord") == 1);
      player.getInventory().clearContent();
      Sys.addXp(player, 5000);
      SealedGates.fallNow(player);
      SealedGates.stepNow(player, 10);
      this.check("every hunter fallen: the gate is lost and the hunter rewound with what they had", SealedGates.runState(player) == 0 && hunt.state == SealedGates.LOST
         && player.getInventory().countItem(net.minecraft.world.item.Items.DIAMOND) == 7 && data.level == levelIn && !SealedGates.inside(player));
      this.check("the wipe bars rank D and adds to the tally", GateRecord.banned(data, Rank.D) && GateRecord.fails(data) == failsWas + 1);
      SealedGates.Site shut = SealedGates.placeAt(level, at2.offset(0, 0, 20), Rank.D, new GateRoll.Roll(GateRoll.Environment.FROZEN_REACH, GateRoll.Clear.PURGE, GateRoll.Twist.NONE, false));
      SealedGates.ask(player, shut);
      this.check("a barred hunter is not asked in", Party.promptOf(player.getUUID()) == 0 && !SealedGates.open(player, shut));
      data.num("sgate.ban", 0);
      if (huntLayout != null) {
         GateSpace.wipeNow(level, huntLayout.box);
      }
      // a hold: the anchor in the first room, waves from the far rooms, drained by monsters at it, then the Lord
      player.setPos(home.x, home.y, home.z);
      SealedGates.Site holdSite = SealedGates.placeAt(level, player.blockPosition().offset(0, 0, 14), Rank.B,
         new GateRoll.Roll(GateRoll.Environment.FORGE_DEEP, GateRoll.Clear.HOLD, GateRoll.Twist.NONE, false));
      SealedGates.open(player, holdSite);
      SealedGates.stepNow(player, 1);
      GateSpace.Layout holdLayout = SealedGates.layoutOf(player);
      this.check("a hold has its anchor standing in the first room", holdLayout != null && holdLayout.anchor != null
         && level.getBlockState(holdLayout.anchor.above()).is(net.minecraft.world.level.block.Blocks.LODESTONE) && SealedGates.anchorOf(player) == SealedGates.ANCHOR_MAX);
      if (holdLayout != null) {
         player.setPos(holdLayout.anchor.getX() + 2.5, holdLayout.anchor.getY(), holdLayout.anchor.getZ() + 0.5);
      }
      SealedGates.stepNow(player, 200);
      java.util.List<net.minecraft.world.entity.Mob> wave = SealedGates.mobsOf(player);
      this.check("the first wave comes (" + wave.size() + ")", !wave.isEmpty() && data.num("sgate.wave") == 1);
      if (!wave.isEmpty() && holdLayout != null) {
         wave.getFirst().teleportTo(holdLayout.anchor.getX() + 1.5, holdLayout.anchor.getY(), holdLayout.anchor.getZ() + 0.5);
         SealedGates.stepNow(player, 10);
      }
      this.check("a monster at the anchor drains it", SealedGates.anchorOf(player) < SealedGates.ANCHOR_MAX);
      boolean lordCame = false;
      for (int i = 0; i < 40 && !lordCame; i++) {
         for (net.minecraft.world.entity.Mob mob : SealedGates.mobsOf(player)) {
            mob.discard();
         }
         SealedGates.stepNow(player, 130);
         lordCame = SealedGates.lordOf(player) != null;
      }
      this.check("after the last wave the forge's Lord comes for the anchor", lordCame && SealedGates.lordOf(player).getType() == net.minecraft.world.entity.EntityType.PIGLIN_BRUTE);
      SealedGates.dropAll();
      if (holdLayout != null) {
         GateSpace.wipeNow(level, holdLayout.box);
      }
      Party.sendBack(player);
      data.extra.remove("sgate.snap");
      data.num("sgate.in", 0);
      data.num("sgate.state", 0);
      player.setPos(home.x, home.y, home.z);
      Sys.setLevel(player, levelWas);
      // the gates' level-ups slotted skills; the skill phase expects a hunter who never had any
      for (String key : new java.util.ArrayList<>(data.extra.getAllKeys())) {
         if (key.startsWith("auto.") || key.startsWith("slot.")) {
            data.extra.remove(key);
         }
      }
      Party.mover = moverWas;
   }

   /** The fuller chests (docs/gates/LOOT.md): every rank's table, every gate's own things, and 1,000 chests for each rank, red and not. */
   private void spoils(net.minecraft.util.RandomSource random) {
      StringBuilder wrong = new StringBuilder();
      int missing = 0;
      for (int tier = 0; tier < GateSpoils.TIERS.size(); tier++) {
         java.util.Set<String> ids = new java.util.HashSet<>();
         for (GateSpoils.Entry entry : GateSpoils.TIERS.get(tier)) {
            ids.add(entry.id());
            missing += this.spoil(entry, "tier " + tier, wrong) ? 0 : 1;
         }
         if (ids.size() < 12 || ids.size() != GateSpoils.TIERS.get(tier).size()) {
            wrong.append("tier ").append(tier).append(" has ").append(ids.size()).append("; ");
         }
      }
      this.check("the gates' tables have at least twelve entries, each once and no more than a stack; none of the game's own is missing (" + missing
         + " of the pack's not in this game) (" + wrong + ")", wrong.isEmpty());
      // each gate's own things
      wrong.setLength(0);
      java.util.Set<String> sets = new java.util.HashSet<>();
      int gates = 0;
      for (GatePlan gate : GatePlan.gates()) {
         GateSpoils.Entry[] own = gate.own();
         int here = 0;
         java.util.TreeSet<String> ids = new java.util.TreeSet<>();
         for (GateSpoils.Entry entry : own) {
            here += this.spoil(entry, gate.id, wrong) ? 1 : 0;
            ids.add(entry.id());
            if (GateSpoils.DEAR.contains(entry.id())) {
               wrong.append(gate.id).append(" names the dear ").append(entry.id()).append("; ");
            }
         }
         gates++;
         if (own.length < 2 || own.length > 3 || ids.size() != own.length || here < 2 || !sets.add(gate.rank + " " + ids)) {
            wrong.append(gate.id).append(" names ").append(ids).append(", ").append(here).append(" here; ");
         }
      }
      this.check("each of the 48 gates (" + gates + ") names two or three things of its own, no two of a rank the same, at least two in any game (" + wrong + ")",
         gates == 48 && wrong.isEmpty());
      // the chests
      for (Rank rank : Rank.values()) {
         for (boolean red : new boolean[]{false, true}) {
            wrong.setLength(0);
            int least = 99, most = 0, dearest = 0;
            int tier = GateSpoils.tier(rank, red);
            java.util.List<GatePlan> plans = GatePlan.of(rank);
            for (int n = 0; n < 1000 && wrong.length() < 300; n++) {
               GatePlan gate = plans.get(n % plans.size());
               GateRoll.Clear clear = GateRoll.Clear.at(n / plans.size());
               net.minecraft.world.SimpleContainer chest = GateSpoils.roll(rank, gate, clear, red, random);
               java.util.Map<String, Integer> held = new java.util.HashMap<>();
               int stacks = 0, scrolls = 0;
               for (int i = 0; i < chest.getContainerSize(); i++) {
                  net.minecraft.world.item.ItemStack stack = chest.getItem(i);
                  if (stack.isEmpty()) {
                     continue;
                  }
                  stacks++;
                  String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
                  scrolls += stack.is(ModItems.SKILL_SCROLL.get()) ? 1 : 0;
                  if (held.put(id, stack.getCount()) != null || stack.getCount() > stack.getMaxStackSize()) {
                     wrong.append(stack).append(" twice or too many; ");
                  }
                  if (stack.isDamageableItem() || stack.isEnchanted() || stack.has(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS)
                     || id.startsWith("sgexpansion:") || id.contains("catalyst") || id.contains("ignitium") || stack.is(ModItems.JOB_CHANGE_RUNE.get())) {
                     wrong.append(stack).append(" does not belong; ");
                  }
               }
               int fixed = 3 + scrolls;
               int due = GateSpoils.PICKS[tier] + (red ? 1 : 0) + (clear == GateRoll.Clear.PURGE ? 0 : 1) + GateSpoils.LOWER[tier] + GateSpoils.OWN[tier];
               long own = java.util.Arrays.stream(gate.own()).filter(e -> held.containsKey(e.id())).count();
               int dear = 0;
               for (String id : GateSpoils.DEAR) {
                  dear += held.containsKey(id) ? 1 : 0;
                  if (held.getOrDefault(id, 0) > GateSpoils.TIERS.stream().limit(tier + 1).flatMap(java.util.List::stream).filter(e -> e.id().equals(id)).mapToInt(GateSpoils.Entry::max).max().orElse(0)) {
                     wrong.append("too much ").append(id).append("; ");
                  }
               }
               if (stacks - fixed != due || stacks > 27 || scrolls > 1 || own < GateSpoils.OWN[tier] || dear > GateSpoils.MOST_DEAR) {
                  wrong.append(gate.id).append(' ').append(clear).append(": ").append(stacks).append(" stacks, due ").append(due + fixed).append(", own ").append(own).append(", dear ").append(dear).append("; ");
               }
               int boxes = held.getOrDefault("solo_leveling:reward_box", 0), runes = held.getOrDefault("solo_leveling:skill_rune", 0);
               int vials = held.getOrDefault(net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(GateSpoils.vial(tier)).toString(), 0);
               int supreme = held.getOrDefault("solo_leveling:mana_vial_supreme", 0);
               if (boxes != GateSpoils.BOXES[tier] || vials != GateSpoils.VIALS[tier] || runes != GateSpoils.runes(rank, red)
                  || boxes >= CitadelSpoils.BOSS.boxes() || supreme >= CitadelSpoils.BOSS.vials() || runes > CitadelSpoils.BOSS.runes()) {
                  wrong.append("boxes ").append(boxes).append(", vials ").append(vials).append(", runes ").append(runes).append("; ");
               }
               least = Math.min(least, stacks);
               most = Math.max(most, stacks);
               dearest = Math.max(dearest, dear);
            }
            this.check("1,000 chests of rank " + rank + (red ? " red" : "") + ": as full as they should be and below the Citadel (" + least + " to " + most + " stacks of 27, at most "
               + dearest + " dear) (" + wrong + ")", wrong.isEmpty() && least > 0);
         }
      }
      // the hidden thing stays small
      boolean small = true;
      for (int n = 0; n < 1000; n++) {
         net.minecraft.world.item.ItemStack found = GateSpoils.find(Rank.values()[n % 6], n % 2 == 0, random);
         small &= !found.isEmpty() && found.getCount() <= found.getMaxStackSize();
      }
      this.check("the one hidden thing in a gate gives one stack, never nothing", small);
   }

   /** Whether this game has it. One of the game's own must be there, and no more than fits a stack. */
   private boolean spoil(GateSpoils.Entry entry, String of, StringBuilder wrong) {
      net.minecraft.world.item.Item item = GateSpoils.item(entry.id());
      if (item == null && entry.id().startsWith("minecraft:") || entry.min() < 1 || entry.max() < entry.min()
         || item != null && entry.max() > item.getDefaultInstance().getMaxStackSize()) {
         wrong.append(of).append(": ").append(entry).append("; ");
      }
      return item != null;
   }

   private void rings(ServerLevel level, FakePlayer player, PlayerData data) {
      this.check("the land is level 1 from 30,000 out, 85 at the fog wall, 100 at the Spire", Rings.zoneLevel(30000.0) == 1 && Rings.zoneLevel(40000.0) == 1
         && Rings.zoneLevel(29000.0) == 4 && Rings.zoneLevel(16500.0) == 43 && Rings.zoneLevel(9000.0) == 66 && Rings.zoneLevel(3000.0) == 85
         && Rings.zoneLevel(1500.0) == 93 && Rings.zoneLevel(0.0) == 100);
      this.check("seven rings from the Spire outwards", Rings.ringAt(500.0) == Rings.Ring.SPIRE_GROUNDS && Rings.ringAt(1000.0) == Rings.Ring.CROWNLANDS
         && Rings.ringAt(3000.0) == Rings.Ring.DREADMERE && Rings.ringAt(12000.0) == Rings.Ring.STORMBELT && Rings.ringAt(29999.0) == Rings.Ring.ASHFIELDS
         && Rings.ringAt(30000.0) == Rings.Ring.GREENMARCH && Rings.ringAt(90000.0) == Rings.Ring.GREENMARCH);
      this.check("entering the Ashfields names levels 1 to 22; the Greenmarch just level 1",
         Rings.entered(Rings.Ring.ASHFIELDS).getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents a && a.getKey().equals("ring.solo_leveling.entered")
            && a.getArgs()[1].equals(1) && a.getArgs()[2].equals(22)
            && Rings.entered(Rings.Ring.GREENMARCH).getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents b
            && b.getKey().equals("ring.solo_leveling.entered_flat"));
      this.check("a raid 9,000 blocks out is level 66 or more", RaidRegistry.raidLevel(Rings.zoneLevel(9000.0), 1, false, false) >= 66
         && RaidRegistry.raidLevel(Rings.zoneLevel(20000.0), 1, false, false) >= 1);
      int[] start = Rings.startPoint(Math.PI / 2.0);
      int[] landed = Rings.landInBand(level, level.getRandom());
      this.check("hunters and the world spawn start 30,000 to 30,200 blocks out", start[0] == 0 && start[1] == 30000
         && Math.abs(Math.hypot(Rings.startPoint(1.0)[0], Rings.startPoint(1.0)[1]) - 30000.0) < 2.0
         && Rings.inStartBand(landed[0], landed[2]) && !Rings.inStartBand(29990.0, 0.0) && !Rings.inStartBand(30210.0, 0.0));
      this.check("no flying within 1,000 blocks of the Spire, in the overworld", Rings.noFly(level, 600.0, 700.0) && !Rings.noFly(level, 800.0, 700.0)
         && Rings.distance(level, 300.0, 400.0) == 500.0);
      var horse = EntityType.HORSE.create(level);
      horse.moveTo(player.getX() + 2.0, player.getY(), player.getZ() + 2.0, 0.0F, 0.0F);
      level.addFreshEntity(horse);
      var hit = new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(horse,
         new net.neoforged.neoforge.common.damagesource.DamageContainer(level.damageSources().generic(), 10.0F));
      Rings.onIncoming(hit);
      this.check("a riderless horse takes the full blow", hit.getAmount() == 10.0F);
      horse.discard();
   }

   private void spire(ServerLevel level, FakePlayer player, PlayerData data) {
      SpireDesign.Form f = SpireDesign.LESSER;
      SpireDesign.Form g = SpireDesign.GRAND;
      this.check("the lesser Spire tapers from 26 blocks at the foot to 13 at the top, 240 tall; the grand one (in the castle keep) is 150", f.radius(0) == 26 && f.radius(9) == 13
         && f.floorOf(3) == 60 && f.height() == 240 && g.height() == 150);
      this.check("walls, open rooms and nothing beyond the plaza", SpireDesign.part(f, 24, 3, 10) == SpireDesign.Part.WALL
         && SpireDesign.part(g, 17, 3, 6) == SpireDesign.Part.WALL);
      this.check("a room is open and its floor is paved", SpireDesign.part(f, 10, 3, 2) == SpireDesign.Part.AIR && SpireDesign.part(f, 0, 0, 0) == SpireDesign.Part.DAIS_CORE
         && SpireDesign.part(f, 10, 0, 2) != SpireDesign.Part.AIR && SpireDesign.part(f, 40, 3, 0) == SpireDesign.Part.NONE
         && SpireDesign.part(f, 0, 300, 0) == SpireDesign.Part.NONE && SpireDesign.part(g, 12, 4, 3) == SpireDesign.Part.AIR);
      this.check("the gate is in the south face of the first tier only, with steps up to it", SpireDesign.part(f, 0, 2, 26) == SpireDesign.Part.AIR
         && SpireDesign.part(f, 0, 2, -26) != SpireDesign.Part.AIR && SpireDesign.part(f, 0, 22, 25) != SpireDesign.Part.AIR
         && SpireDesign.part(f, 2, 0, 29) == SpireDesign.Part.STEP && SpireDesign.part(f, 2, 0, 27) == SpireDesign.Part.FLOOR_A
         && SpireDesign.part(g, 0, 3, 18) == SpireDesign.Part.AIR && SpireDesign.part(g, 0, 3, 21) == SpireDesign.Part.AIR
         && SpireDesign.part(g, 2, -3, g.stairFoot()) == SpireDesign.Part.STEP);
      this.check("purple windows on the eight faces, lit from behind", SpireDesign.part(f, 26, 8, 0) == SpireDesign.Part.GLASS
         && SpireDesign.part(f, 25, 8, 0) == SpireDesign.Part.GLOW && SpireDesign.part(f, 0, 28, -25) == SpireDesign.Part.GLASS
         && SpireDesign.part(f, 26, 8, 3) == SpireDesign.Part.FRAME);
      this.check("a needle tops the crown", SpireDesign.part(f, 0, f.height() - 1, 0) == SpireDesign.Part.ROD && SpireDesign.part(f, 0, f.body(), 5) == SpireDesign.Part.ROOF
         && SpireDesign.part(g, 0, g.height() - 1, 0) == SpireDesign.Part.ROD && SpireDesign.part(g, 0, g.height(), 0) == SpireDesign.Part.NONE);
      int cx = 480;
      int cz = 480;
      int base = Spire.baseFor(level, f, Spire.groundAt(level, cx, cz));
      long began = System.nanoTime();
      Spire.raiseNow(level, f, cx, cz, base);
      long ms = (System.nanoTime() - began) / 1000000L;
      net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
      this.check("the Spire is raised whole in the world (" + ms + " ms, hall floor y " + base + ")", base >= Spire.MIN_BASE && base <= Spire.MAX_BASE
         && level.getBlockState(pos.set(cx, base, cz)).is(net.minecraft.world.level.block.Blocks.SEA_LANTERN)
         && level.getBlockState(pos.set(cx + 10, base + 3, cz + 2)).isAir()
         && level.getBlockState(pos.set(cx + 26, base + 8, cz)).is(net.minecraft.world.level.block.Blocks.PURPLE_STAINED_GLASS)
         && level.getBlockState(pos.set(cx, base + f.height() - 1, cz)).is(net.minecraft.world.level.block.Blocks.END_ROD)
         && level.getBlockState(pos.set(cx, base + 2, cz + 26)).isAir());
      this.check("the Spire and its plaza cannot be touched; the land beside them can", Spire.covers(f, 70, 5, 100, 5) && Spire.covers(f, 70, 28, 60, 0)
         && !Spire.covers(f, 70, 40, 100, 0) && !Spire.covers(f, 70, 0, 400, 0) && !Spire.covers(f, Spire.State.UNSET, 0, 70, 0)
         && Spire.covers(g, 170, 28, 170, 0) && !Spire.covers(g, 170, 32, 170, 0));
      this.check("a world with the normal build limit gets the lesser Spire", Spire.formFor(level, 300) == f
         && (Spire.formFor(level, 20) == g) == (level.getMaxBuildHeight() > 320 && 20 + g.podium() + g.height() <= level.getMaxBuildHeight()));
      SpireDesign.Form s = SpireDesign.SANCTUM;
      this.check("in another mod's hall the Spire is only a dais in the floor: one layer, an amethyst core, nothing above or beside it",
         SpireDesign.form(s.id()) == s && Spire.first(s) == 0 && Spire.top(s) == 1 && SpireDesign.part(s, 0, 0, 0) == SpireDesign.Part.GOLD
         && SpireDesign.part(s, 3, 0, 0) == SpireDesign.Part.DAIS && SpireDesign.part(s, 5, 0, 0) == SpireDesign.Part.FLOOR_GOLD
         && SpireDesign.part(s, 0, 1, 0) == SpireDesign.Part.NONE && SpireDesign.part(s, 0, -1, 0) == SpireDesign.Part.NONE && SpireDesign.part(s, 6, 0, 3) == SpireDesign.Part.NONE
         && Spire.covers(s, 120, 3, 120, 0) && !Spire.covers(s, 120, 3, 121, 0) && !Spire.covers(s, 120, 9, 120, 0));
      Spire.State state = Spire.state(level.getServer().overworld());
      this.check("the centre of the test world has no Spire unless one is asked for", !state.raised() && !state.complete());
   }

   /**
    * The boss chests' loot tables: every floor's first-clear and replay table loads and always holds Reward Boxes on a
    * first clear; a pack mod's table is simply absent when the mod is (none of them are in the test), so the chest still
    * fills; and the Silent Gear Expansion spot is absent without that mod.
    */
   private void spireLoot(ServerLevel level, FakePlayer player) {
      var tables = level.getServer().reloadableRegistries();
      java.util.function.Function<String, net.minecraft.world.level.storage.loot.LootTable> get = path -> tables.getLootTable(
         net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, path)));
      var empty = net.minecraft.world.level.storage.loot.LootTable.EMPTY;
      boolean load = true;
      boolean boxes = true;
      int[] least = {1, 2, 2, 3};
      for (int t = 0; t < 4; t++) {
         int floor = 10 * (t + 1);
         var first = get.apply("spire/boss_" + floor);
         load &= first != empty && get.apply("spire/boss_" + floor + "_replay") != empty;
         for (int roll = 0; roll < 16 && first != empty; roll++) {
            var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
               .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, player.position())
               .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, player)
               .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            int count = 0;
            for (net.minecraft.world.item.ItemStack stack : first.getRandomItems(params)) {
               count += stack.is(ModItems.REWARD_BOX.get()) ? stack.getCount() : 0;
            }
            boxes &= count >= least[t];
         }
      }
      this.check("every Spire boss has a first-clear and a replay chest table", load);
      this.check("a first-clear boss chest always holds its floor's Reward Boxes (1, 2, 2, 3 at least)", boxes);
      boolean absent = true;
      for (String mod : new String[] {"silentgear", "jewelry", "relics_rpgs", "cataclysm", "bosses_of_mass_destruction", "arsenal"}) {
         if (!net.neoforged.fml.ModList.get().isLoaded(mod)) {
            absent &= get.apply("spire/pack/" + mod + "_t4") == empty;
         }
      }
      this.check("a pack mod that is not installed has no chest table (its picks give nothing, the chest still fills)", absent);
      this.check("the Silent Gear Expansion material spot is held for each boss", net.neoforged.fml.ModList.get().isLoaded("sgexpansion")
         || get.apply("spire/sgexpansion/boss_10") == empty);
   }

   /** The eight landscape templates, read as the game reads them. */
   private void landscapes(ServerLevel level) {
      java.util.Set<net.minecraft.world.level.block.Block> precious = java.util.Set.of(net.minecraft.world.level.block.Blocks.IRON_BLOCK,
         net.minecraft.world.level.block.Blocks.GOLD_BLOCK, net.minecraft.world.level.block.Blocks.DIAMOND_BLOCK, net.minecraft.world.level.block.Blocks.EMERALD_BLOCK,
         net.minecraft.world.level.block.Blocks.NETHERITE_BLOCK, net.minecraft.world.level.block.Blocks.RAW_IRON_BLOCK, net.minecraft.world.level.block.Blocks.RAW_GOLD_BLOCK,
         net.minecraft.world.level.block.Blocks.ANVIL, net.minecraft.world.level.block.Blocks.GILDED_BLACKSTONE, net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS,
         net.minecraft.world.level.block.Blocks.BUDDING_AMETHYST, net.minecraft.world.level.block.Blocks.SPAWNER);
      for (int n = 1; n <= Floors.LANDSCAPES; n++) {
         var found = level.getStructureManager().get(Pocket.landscapeFile(n));
         boolean loads = found.isPresent();
         int entries = 0;
         int spawns = 0;
         boolean inside = true;
         boolean clean = true;
         if (loads) {
            var template = found.get();
            var settings = new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings();
            net.minecraft.core.Vec3i size = template.getSize();
            loads = size.getX() == SpireLandscapes.SIZE && size.getZ() == SpireLandscapes.SIZE && size.getY() == SpireLandscapes.HEIGHT;
            for (var info : template.filterBlocks(net.minecraft.core.BlockPos.ZERO, settings, net.minecraft.world.level.block.Blocks.STRUCTURE_BLOCK)) {
               String name = info.nbt() == null ? "" : info.nbt().getString("metadata");
               entries += name.equals("entry") ? 1 : 0;
               spawns += name.equals("spawn") ? 1 : 0;
               inside &= info.pos().getX() > 2 && info.pos().getZ() > 2 && info.pos().getX() < SpireLandscapes.SIZE - 3 && info.pos().getZ() < SpireLandscapes.SIZE - 3
                  && info.pos().getY() > 0 && info.pos().getY() < SpireLandscapes.HEIGHT - 2;
            }
            for (var block : precious) {
               clean &= template.filterBlocks(net.minecraft.core.BlockPos.ZERO, settings, block).isEmpty();
            }
         }
         this.check("landscape " + n + " loads, 65 x 26 x 65, with one entry and at least eight spawn points inside its walls (" + entries + ", " + spawns + ")",
            loads && entries == 1 && spawns >= 8 && inside);
         this.check("landscape " + n + " holds nothing worth mining out", clean);
      }
   }

   /** The hunter is on floor 1 (the undead crypt): its twist, and the others tried on the same floor. */
   private void twistsOnFloor(ServerLevel level, FakePlayer player) {
      Pocket.Slot slot = Floors.slot(1);
      boolean standing = slot != null && !slot.spawns().isEmpty();
      if (standing) {
         for (net.minecraft.core.BlockPos at : java.util.stream.Stream.concat(java.util.stream.Stream.of(slot.entry()), slot.spawns().stream()).toList()) {
            var pocket = Pocket.level(level.getServer());
            standing &= pocket.getBlockState(at.below()).blocksMotion() && pocket.getBlockState(at).getCollisionShape(pocket, at).isEmpty()
               && pocket.getBlockState(at.above()).getCollisionShape(pocket, at.above()).isEmpty() && pocket.getFluidState(at).isEmpty();
         }
      }
      this.check("on a built landscape the entry and every spawn point are open ground to stand on", standing);
      boolean shut = slot != null;
      if (shut) {
         var pocket = Pocket.level(level.getServer());
         var box = slot.box();
         for (net.minecraft.core.BlockPos at : net.minecraft.core.BlockPos.betweenClosed(box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ())) {
            if (slot.edge(at) && at.getX() >= box.minX() && at.getX() <= box.maxX() && pocket.getBlockState(at).getCollisionShape(pocket, at).isEmpty()) {
               shut = false;
               break;
            }
         }
      }
      this.check("a built landscape is shut in on every side, the roof and the floor", shut);
      this.check("floor 1 is fought under Grave Hush", SpireTwists.on(player) == SpireTwists.Twist.GRAVE_HUSH);
      player.setHealth(10.0F);
      player.heal(4.0F);
      this.check("Grave Hush halves healing (" + player.getHealth() + ")", Math.abs(player.getHealth() - 12.0F) < 0.01F);
      player.setHealth(player.getMaxHealth());
      SpireTwists.apply(player, SpireTwists.Twist.BITTER_COLD);
      this.check("Bitter Cold slows the hunter", player.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN));
      SpireTwists.apply(player, SpireTwists.Twist.WEIGHTLESS);
      this.check("Weightless: slow falling and a higher jump", player.hasEffect(net.minecraft.world.effect.MobEffects.SLOW_FALLING)
         && player.hasEffect(net.minecraft.world.effect.MobEffects.JUMP));
      boolean all = !Floors.mobs(player).isEmpty();
      var mobs = Floors.mobs(player);
      for (net.minecraft.world.entity.Mob mob : mobs) {
         mob.setHealth(mob.getMaxHealth() * 0.5F);
      }
      float[] hurt = new float[mobs.size()];
      for (int i = 0; i < mobs.size(); i++) {
         hurt[i] = mobs.get(i).getHealth();
      }
      SpireTwists.applyMobs(mobs, SpireTwists.Twist.HUNTING_GROUND);
      SpireTwists.applyMobs(mobs, SpireTwists.Twist.IRON_HIDE);
      SpireTwists.applyMobs(mobs, SpireTwists.Twist.HOARD_FURY);
      SpireTwists.applyMobs(mobs, SpireTwists.Twist.VERDANT_MENDING);
      for (int i = 0; i < mobs.size(); i++) {
         var mob = mobs.get(i);
         all &= mob.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED) && mob.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE)
            && mob.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST) && mob.getHealth() > hurt[i];
      }
      this.check("the monster twists land on the floor's monsters: speed, resistance, strength, mending", all);
      SpireTwists.reset();
      SpireTwists.Burn burn = SpireTwists.kindle(player);
      boolean warned = SpireTwists.burns().size() == 1 && burn.at() == player.serverLevel().getGameTime() + SpireTwists.BURN_WARNING
         && burn.pos().distSqr(player.blockPosition()) <= 25;
      SpireTwists.burnStep();
      boolean early = SpireTwists.burns().size() == 1;
      SpireTwists.reset();
      SpireTwists.Burn now = new SpireTwists.Burn(player.serverLevel(), player.blockPosition(), player.serverLevel().getGameTime());
      SpireTwists.burns.add(now);
      boolean here = SpireTwists.caught(now, player);
      SpireTwists.Burn away = new SpireTwists.Burn(player.serverLevel(), player.blockPosition().east(3), player.serverLevel().getGameTime());
      SpireTwists.burnStep();
      this.check("Burning Ground glows near the hunter first, then bursts on whoever still stands in it, not a step away", warned && early && here
         && !SpireTwists.caught(away, player) && SpireTwists.burns().isEmpty());
      player.clearFire();
      player.removeAllEffects();
      player.setHealth(player.getMaxHealth());
   }

   private void twists() {
      java.util.Set<SpireTwists.Twist> seen = java.util.EnumSet.noneOf(SpireTwists.Twist.class);
      boolean floors = true;
      for (int f = 1; f <= Floors.FLOORS; f++) {
         SpireTwists.Twist twist = SpireTwists.forFloor(f);
         floors &= Floors.guardian(f) ? twist == null : twist != null && twist.family == Floors.family(f);
      }
      for (Families.Family family : Families.Family.values()) {
         seen.add(SpireTwists.of(family));
      }
      this.check("one twist per family, on every floor but the boss floors", floors && seen.size() == 8 && !seen.contains(null));
      boolean named = false;
      try (var in = SelfTest.class.getResourceAsStream("/assets/solo_leveling/lang/en_us.json")) {
         var lang = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
         named = true;
         for (SpireTwists.Twist twist : SpireTwists.Twist.values()) {
            named &= lang.has(twist.nameKey()) && lang.has(twist.descKey()) && lang.get(twist.descKey()).getAsString().length() <= 60;
         }
      } catch (Exception e) {
         LOG.error("[sololeveling selftest] could not read the lang file", e);
      }
      this.check("every twist has a name and a short line in the lang file", named);
   }

   /** One line for the play-test sheet: a creature's name, number, level, health and blow, without the game's own limit of 1024 health. */
   private static void sheet(int floor, java.util.Collection<net.minecraft.world.entity.Mob> met) {
      java.util.Map<String, Integer> count = new java.util.LinkedHashMap<>();
      java.util.Map<String, net.minecraft.world.entity.Mob> one = new java.util.HashMap<>();
      for (net.minecraft.world.entity.Mob mob : met) {
         String name = mob.getName().getString();
         count.merge(name, 1, Integer::sum);
         one.putIfAbsent(name, mob);
      }
      count.forEach((name, n) -> {
         net.minecraft.world.entity.Mob mob = one.get(name);
         var health = mob.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
         double full = health.getBaseValue();
         for (var m : health.getModifiers()) {
            full = m.operation() == net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE ? full + m.amount() : full * (1.0 + m.amount());
         }
         LOG.info("[sololeveling selftest] sheet | {} | {} | {} | {} | {} | {} | {}%", floor, name, n, Mobs.level(mob), Math.round(full),
            String.format(java.util.Locale.ROOT, "%.1f", mob.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE)), Math.round(Mobs.defence(Mobs.level(mob)) * 100.0));
      });
   }

   /** Every one of the 48 gates that is built (docs/gates), in both arrangements and each clear its rank can roll: its blocks, its creatures, its Lord, its ending. */
   private void plannedGates(ServerLevel level, FakePlayer player, PlayerData data, net.minecraft.world.phys.Vec3 home) {
      this.check("a roll of the 48 gates packs and unpacks, also beside rank and land; an old roll has no place", java.util.stream.IntStream.rangeClosed(0, 48).allMatch(w -> {
         GateRoll.Roll roll = new GateRoll.Roll(GateRoll.Environment.HIVE, GateRoll.Clear.HOLD, GateRoll.Twist.BURST_ON_DEATH, true, w, w & 1);
         SealedGates.Site site = new SealedGates.Site(1, 0, 0, Rank.S, 1000, roll, 0);
         int b = SealedGates.packInfo(site);
         return GateRoll.Roll.unpack(roll.pack()).equals(roll) && SealedGates.packedRoll(b).equals(roll) && SealedGates.packedRank(b) == Rank.S && SealedGates.packedLand(b) == 1000;
      }) && GateRoll.Roll.unpack(0x7FF).world() == 0);
      // all gates in one run fill the memory: the whole of it is one tick, and no chunk is let go (-Pgates=b1,b2 or -Pgates=none)
      java.util.List<String> chosen = java.util.List.of(System.getProperty("sololeveling.selftest.gates", "").split(","));
      StageMap.sweep(level);
      int kept = StageMap.kept();
      for (GatePlan plan : GatePlan.gates()) {
         if (!chosen.contains("") && !chosen.contains(plan.id)) {
            continue;
         }
         int turn = 0;
         for (GateRoll.Clear clear : GateRoll.clears(plan.rank)) {
            for (int arrangement = 0; arrangement < 2; arrangement++) {
               String what = "gate " + plan.id + ", " + clear + ", arrangement " + arrangement;
               FloorCheck look = new FloorCheck(plan, arrangement);
               player.setPos(home.x, home.y, home.z);
               data.num("sgate.ban", 0);
               SealedGates.Site site = SealedGates.placeAt(level, player.blockPosition().offset(24 + 24 * turn++, 0, 24), plan.rank,
                  new GateRoll.Roll(GateRoll.Environment.BARROW, clear, GateRoll.Twist.NONE, false, plan.index, arrangement));
               boolean open = SealedGates.open(player, site);
               SealedGates.stepNow(player, 1);
               GateSpace.Layout layout = SealedGates.layoutOf(player);
               GateStage stage = SealedGates.stageOf(player);
               boolean in = open && stage != null && SealedGates.runState(player) == SealedGates.ACTIVE;
               boolean met = false, rose = false;
               if (in) {
                  look.creatures(stage, SealedGates.mobsOf(player));
                  // while a boss of another mod has its turn no block changes, and before and after it they do
                  net.minecraft.core.BlockPos air = stage.middle.offset(plan.heart()).above(30);
                  net.minecraft.world.level.block.state.BlockState was = stage.level.getBlockState(air), glass = net.minecraft.world.level.block.Blocks.GLASS.defaultBlockState();
                  GateGuests.turn(player.level() == stage.level ? SealedGates.mobsOf(player).stream().findFirst().orElse(null) : null);
                  boolean held = SealedGates.mobsOf(player).isEmpty() || !stage.level.setBlock(air, glass, 2) && stage.level.getBlockState(air) == was;
                  GateGuests.turn(null);
                  stage.level.setBlock(air, glass, 2);
                  this.check(what + ", a guest's turn changes no block, another's does", held && stage.level.getBlockState(air) == glass);
                  stage.level.setBlock(air, was, 2);
                  // one that stands in the gully is brought back: nobody could reach it there
                  for (net.minecraft.world.entity.Mob one : SealedGates.mobsOf(player)) {
                     net.minecraft.world.phys.Vec3 at = one.position();
                     if (one.isNoGravity() || one.noPhysics || stage.y(at.y) < stage.bottom() || one instanceof FloorMob f && f.act() > FloorMob.SLEEP) {
                        continue;
                     }
                     one.setPos(at.x, stage.world(0, stage.bottom() - 2, 0).y, at.z);
                     one.setOnGround(true);
                     boolean away = stage.strayed(one, at);
                     one.setPos(at.x, at.y, at.z);
                     this.check(what + ", a creature below the line is brought back, one in its place is not", away && !stage.strayed(one, at));
                     break;
                  }
                  for (int i = 0; i < 1200 && SealedGates.runState(player) == SealedGates.ACTIVE; i++) {
                     java.util.List<net.minecraft.world.entity.Mob> mobs = SealedGates.mobsOf(player);
                     met |= !mobs.isEmpty();
                     rose |= stage.lord() != null;
                     mobs.forEach(net.minecraft.world.entity.Entity::discard);
                     net.minecraft.world.phys.Vec3 heart = stage.world(plan.heart().getX(), plan.heart().getY(), plan.heart().getZ());
                     player.setPos(heart.x, heart.y, heart.z);
                     player.setHealth(player.getMaxHealth());
                     SealedGates.stepNow(player, 10);
                  }
               }
               this.check(what + ", keeps to the rules (" + look.count() + " blocks) " + look.faults, in && look.faults.isEmpty());
               this.check(what + ", has creatures and a Lord, ends and is cleared", met && rose && site.state == SealedGates.CLEARED && layout != null
                  && level.getBlockState(layout.chest).is(net.minecraft.world.level.block.Blocks.CHEST));
               SealedGates.dropAll();
               if (layout != null) {
                  GateSpace.wipeNow(level, layout.box);
               }
            }
         }
      }
      StageMap.sweep(level);
      this.check("no finished gate is kept in memory (" + StageMap.kept() + " kept, " + kept + " before)", StageMap.kept() <= kept);
      this.check("no creature's attack broke off by a mistake (" + FloorMob.faults + ")", FloorMob.faults == 0);
      player.setPos(home.x, home.y, home.z);
      data.num("sgate.in", 0);
      data.num("sgate.state", 0);
      data.extra.remove("sgate.snap");
   }

   /** Every floor with a plan of its own (docs/floors): its blocks, its creatures, and a fight won. */
   private void plannedFloors(ServerLevel level, FakePlayer player) {
      net.minecraft.server.MinecraftServer server = level.getServer();
      int cleared = Floors.cleared(server);
      for (FloorPlan plan : FloorPlan.all()) {
         Floors.withdraw(player);
         Lore.forget(player, Lore.PIECES.get(String.format("f%02d", plan.floor))); // an earlier check may have won this floor already
         FloorCheck look = new FloorCheck(plan);
         Floors.setCleared(server, plan.floor - 1);
         boolean went = Floors.start(player, plan.floor);
         java.util.List<net.minecraft.world.entity.Mob> mobs = went ? java.util.List.copyOf(Floors.mobs(player)) : java.util.List.of();
         if (went) {
            look.creatures(Floors.fightOn(plan.floor), mobs);
         }
         this.check("floor " + plan.floor + " keeps to the rules of the descent (" + look.count() + " blocks, " + mobs.size() + " creatures) " + look.faults, went && !mobs.isEmpty()
            && look.faults.isEmpty());
         java.util.List<String> stats = Floors.stats(player);
         LOG.info("[sololeveling selftest] floor {}: {} blocks, {} creatures: {}", plan.floor, look.count(), mobs.size(), stats);
         this.check("floor " + plan.floor + " lists its creatures for a play test: " + stats, !stats.isEmpty() && stats.stream().noneMatch(l -> l.contains("NaN")));
         // struck down as they come, whatever is still owed must come and the floor must end
         java.util.Set<net.minecraft.world.entity.Mob> met = new java.util.LinkedHashSet<>();
         for (int i = 0; i < 6000 && went && Floors.cleared(server) < plan.floor; i++) {
            met.addAll(Floors.mobs(player));
            for (net.minecraft.world.entity.Mob mob : java.util.List.copyOf(Floors.mobs(player))) {
               mob.discard();
            }
            Floors.fightOn(plan.floor).tick();
            Floors.stepNow(player);
         }
         this.check("floor " + plan.floor + " is won when all that hold it are down", Floors.cleared(server) == plan.floor);
         sheet(plan.floor, met);
         // its reward: a full chest beside the way out of the lift, for this hunter alone; unopened it comes along
         Pocket.Slot slot = Floors.slot(plan.floor);
         net.minecraft.world.level.block.entity.ChestBlockEntity left = null;
         if (slot != null) {
            for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(slot.entry().offset(-3, -2, -2), slot.entry().offset(3, 2, 0))) {
               if (level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity found && !found.isEmpty()) {
                  left = found;
               }
            }
         }
         this.check("floor " + plan.floor + " leaves a chest by the lift, on firm ground, its lid free, the way out open", left != null
            && level.getBlockState(left.getBlockPos().below()).blocksMotion() && !level.getBlockState(left.getBlockPos().above()).isRedstoneConductor(level, left.getBlockPos().above())
            && Math.abs(left.getBlockPos().getX() - slot.entry().getX()) >= 2 && !Floors.lockedFor(level, left.getBlockPos(), player));
         int pages = 0;
         for (int i = 0; left != null && i < left.getContainerSize(); i++) {
            Lore.Piece page = Lore.of(left.getItem(i));
            pages += page == null ? 0 : page.floor() == plan.floor ? 1 : 100;
         }
         this.check("floor " + plan.floor + "'s own page lies in the chest, once", pages == 1);
         player.getInventory().clearContent();
         Floors.withdraw(player);
         this.check("floor " + plan.floor + "'s chest, left unopened, comes along with its hunter", left != null && left.isEmpty() && !player.getInventory().isEmpty());
         player.getInventory().clearContent();
         Floors.wipeEmpty(server, true);
      }
      Floors.setCleared(server, cleared);
   }

   private void floors(ServerLevel level, FakePlayer player, PlayerData data) {
      net.minecraft.server.MinecraftServer server = level.getServer();
      this.landscapes(level);
      this.twists();
      java.util.Set<Integer> landscapes = new java.util.HashSet<>();
      int[] uses = new int[Floors.LANDSCAPES + 1];
      for (int f = 1; f <= Floors.FLOORS; f++) {
         landscapes.add(Floors.landscape(f));
         uses[Floors.landscape(f)]++;
      }
      this.check("twenty floors: bosses on 10 and 20, an elite on the fifth of each ten, levels 101 to 250, 200 half way", Floors.FLOORS == 20 && Floors.guardian(10)
         && Floors.guardian(20) && !Floors.guardian(15) && Floors.elite(15) && !Floors.elite(10) && Floors.mobLevel(1) == 101 && Floors.mobLevel(10) == 200 && Floors.mobLevel(20) == 250
         && Floors.mobLevel(11) > Floors.mobLevel(10) && Floors.enemies(10) == 1 && Floors.enemies(5) == Floors.count(5) + 1);
      this.check("the six long floors ask for a longer view: 11, 12, 13 and 15 of 10 chunks, 2 and 19 of 12", FloorPlan.all().stream().allMatch(p -> p.sight()
         == (p.floor == 2 || p.floor == 19 ? 12 : p.floor == 11 || p.floor == 12 || p.floor == 13 || p.floor == 15 ? 10 : 0)));
      this.check("eighteen floors share eight landscapes; the two boss floors have halls", landscapes.size() == 9 && uses[0] == 2 && java.util.Arrays.stream(uses, 1, 9).allMatch(n -> n >= 2)
         && Floors.landscape(10) == 0 && Floors.family(1) != null && Floors.family(10) == null);
      this.check("the bosses are the descent's own: the Head Surgeon and the First Patient", Floors.boss(10).type() == Deep.SURGEON.get()
         && Floors.boss(20).type() == Deep.PATIENT.get() && Floors.boss(11) == null);
      this.check("a first clear pays half a level, an elite one, floor 10 three, the last five; a replay a quarter of that",
         Floors.reward(120, 3) == Math.round(Sys.rewardBasis(120) * 0.5) && Floors.reward(120, 5) == Sys.rewardBasis(120)
         && Floors.reward(120, 10) == Sys.rewardBasis(120) * 3L && Floors.reward(120, 20) == Sys.rewardBasis(120) * 5L
         && Floors.reward(120, 10, false) == Math.round(Sys.rewardBasis(120) * 3.0 * Floors.REPLAY) && Floors.runes(3) == 0 && Floors.runes(10) == 3
         && Floors.runes(20) == 4);
      ServerLevel overworld = server.overworld();
      Spire.State spire = Spire.state(overworld);
      net.minecraft.world.phys.Vec3 home = player.position();
      int levelWas = data.level;
      spire.begin(SpireDesign.LESSER, Spire.baseFor(overworld, SpireDesign.LESSER, Spire.groundAt(overworld, 0, 0)));
      Spire.raiseNow(overworld, SpireDesign.LESSER, 0, 0, spire.base);
      spire.finish();
      Sys.setLevel(player, 120);
      Floors.setCleared(server, 0);
      data.time("descent.mine", 0L);
      data.time("spire.rest", 0L);
      double hall = spire.base + 1.0;
      player.setPos(0.5, hall, 0.5);
      this.check("the menu cannot send a hunter past the floor after the world's last clear", !Floors.start(player, 3) && !Floors.start(player, 0) && Floors.floor(player) == 0);
      this.check("floor 1 is built in the pocket space from its landscape and holds three creatures of the hunter's level, 120", Floors.start(player) && Floors.floor(player) == 1
         && Floors.mobs(player).size() == 3 && Mobs.level(Floors.mobs(player).get(0)) == 120 && data.num("spire.now") == 1
         && Floors.slot(1) != null && Floors.slot(1).kind() == Pocket.Kind.TEMPLATE && Floors.slot(1).box().isInside(player.blockPosition()));
      this.twistsOnFloor(level, player);
      for (net.minecraft.world.entity.Mob mob : Floors.mobs(player)) {
         mob.discard();
      }
      Floors.stepNow(player);
      int asked = Party.promptOf(player.getUUID());
      this.check("a clear counts for the world and for the hunter's own first clear, and the System offers the next floor", Floors.cleared(server) == 1
         && Floors.claimed(data, 1) && !Floors.claimed(data, 2) && data.num("spire.rest") == 1 && asked != 0);
      Party.answer(player, asked, true);
      this.check("saying yes takes the hunter on to floor 2", Floors.floor(player) == 2 && !Floors.mobs(player).isEmpty() && data.num("spire.rest") == 0);
      net.minecraft.world.level.levelgen.structure.BoundingBox first = Floors.slot(1).box();
      player.setHealth(1.0F);
      var death = new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(player, level.damageSources().generic());
      Floors.onDeath(death);
      this.check("a hunter who falls alone is returned to the hall alive; the world keeps its floors", death.isCanceled() && Floors.floor(player) == 0
         && Floors.cleared(server) == 1 && player.getHealth() > 1.0F && data.num("spire.now") == 0 && Math.abs(player.getY() - hall) < 0.5
         && player.getX() * player.getX() + player.getZ() * player.getZ() < 100.0);
      Floors.wipeEmpty(server, true);
      net.minecraft.core.BlockPos middle = first.getCenter();
      this.check("an empty floor's place is wiped", Floors.slot(1) == null && Floors.slot(2) == null
         && level.getBlockState(new net.minecraft.core.BlockPos(middle.getX(), Pocket.Y, middle.getZ())).isAir());
      this.partyMenu(server, level, player, data, hall);
      Floors.setCleared(server, 9);
      data.time("spire.rest", 0L);
      player.setPos(0.5, hall, 0.5);
      Floors.start(player);
      boolean guardian = false;
      for (net.minecraft.world.entity.Mob mob : Floors.mobs(player)) {
         guardian |= mob instanceof HeadSurgeon && Mobs.level(mob) == Floors.mobLevel(10);
         mob.discard();
      }
      Floors.stepNow(player);
      Pocket.Slot boss = Floors.slot(10);
      this.check("floor 10 is the Great Theatre, whole, with the Head Surgeon in it", guardian && boss != null && boss.kind() == Pocket.Kind.HALL
         && Halls.stands(Halls.THEATRE) && HallProp.near(level, HallProp.THEATRE, Halls.middle(level, Halls.THEATRE), 4.0) != null
         && level.getBlockState(boss.entry().below()).blocksMotion() && level.getBlockState(boss.entry()).isAir() && level.getBlockState(boss.entry().above()).isAir() && Floors.cleared(server) == 10);
      net.minecraft.world.level.block.entity.ChestBlockEntity chest = null;
      for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(boss.centre().offset(-4, -2, -4), boss.centre().offset(4, 2, 4))) {
         if (level.getBlockEntity(pos) instanceof net.minecraft.world.level.block.entity.ChestBlockEntity found) {
            chest = found;
            break;
         }
      }
      FakePlayer other = FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.fromString("5f0e0c1a-1d2b-4c3d-8e4f-0a1b2c3d4e5f"), "sl_other"));
      other.setData(SoloLeveling.DATA, new PlayerData());
      boolean runes = false;
      boolean box = false;
      if (chest != null) {
         for (int i = 0; i < chest.getContainerSize(); i++) {
            runes |= chest.getItem(i).is(ModItems.SKILL_RUNE.get()) && chest.getItem(i).getCount() == 3;
            box |= chest.getItem(i).is(ModItems.REWARD_BOX.get());
         }
      }
      this.check("after the boss a chest is left for the hunter alone, with three Skill Runes and a Reward Box", chest != null && runes && box
         && !Floors.lockedFor(level, chest.getBlockPos(), player) && Floors.lockedFor(level, chest.getBlockPos(), other));
      this.check("progress is the world's, rewards the hunter's: another hunter sees floor 10 cleared but has not claimed it", Floors.cleared(other) == 10
         && !Floors.claimed(Sys.data(other), 10) && Floors.claimed(data, 10));
      Net.SpireMenu mine = Floors.menu(player);
      Net.SpireMenu theirs = Floors.menu(other);
      this.check("the floor menu is told the world's climb and each hunter's own first clears", mine.cleared() == 10 && theirs.cleared() == 10
         && mine.taken(10) && mine.taken(1) && !mine.taken(11) && !theirs.taken(10) && mine.mates().isEmpty());
      boolean blank = false;
      if (chest != null) {
         for (int i = 0; i < chest.getContainerSize(); i++) {
            blank |= chest.getItem(i).is(ModItems.SKILL_SCROLL.get()) && ModItems.SkillScroll.skill(chest.getItem(i)) == null;
         }
      }
      this.check("a Skill Scroll in a boss chest is written with a guardian's skill, never blank", chest != null && !blank);
      this.spireLoot(level, player);
      Floors.skipRest(player);
      Floors.stepNow(player);
      this.check("when the wait after a boss is over the hunter is back in the hall", Floors.floor(player) == 0 && Math.abs(player.getY() - hall) < 0.5);
      data.time("spire.rest", 0L);
      player.setPos(0.5, hall, 0.5);
      Floors.enter(player, 12);
      boolean locked = Floors.floor(player) == 0;
      Floors.enter(player, 4);
      this.check("from the dais the menu takes a hunter back to a cleared floor, and not to a locked one", locked && Floors.floor(player) == 4);
      Floors.eject(player, "hall");
      Floors.wipeEmpty(server, true);
      player.getInventory().clearContent();
      player.removeAllEffects();
      player.setHealth(player.getMaxHealth());
      FloorPlan.aside = false;
      this.plannedFloors(level, player);
      data.time("descent.mine", 0L);
      Floors.setCleared(server, 0);
      spire.clear();
      Sys.setLevel(player, levelWas);
      player.setPos(home.x, home.y, home.z);
   }

   private void spawnRise(ServerLevel level, FakePlayer player, PlayerData data) {
      var husk = EntityType.HUSK.create(level);
      husk.moveTo(player.getX() + 3.0, player.getY(), player.getZ() - 3.0, 0.0F, 0.0F);
      level.addFreshEntity(husk);
      net.minecraft.core.BlockPos under = net.minecraft.core.BlockPos.containing(husk.getX(), husk.getY() - 0.2, husk.getZ());
      net.minecraft.world.level.block.state.BlockState underWas = level.getBlockState(under);
      level.setBlockAndUpdate(under, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
      double y = husk.getY();
      this.check("only other mods' walking monsters rise from the ground; a rise starts a body-length down", !SpawnRise.rises(husk)
         && SpawnRise.sunk(2.0F, 0) == 2.0 && SpawnRise.sunk(2.0F, 10) == 1.0 && SpawnRise.sunk(2.0F, 20) == 0.0);
      boolean began = SpawnRise.begin(husk);
      this.check("a rising creature starts under the ground, still and unhurtable", began && husk.getY() < y - 1.5 && husk.isNoAi() && husk.isInvulnerable()
         && SpawnRise.rising(husk));
      for (int i = 0; i < SpawnRise.TICKS / 2; i++) {
         SpawnRise.tick();
      }
      double half = husk.getY();
      for (int i = 0; i < SpawnRise.TICKS; i++) {
         SpawnRise.tick();
      }
      this.check("it climbs out in a second and is itself again", half > y - 1.5 && half < y && Math.abs(husk.getY() - y) < 0.01 && !husk.isNoAi() && !husk.isInvulnerable()
         && !husk.isNoGravity() && !SpawnRise.rising(husk));
      husk.discard();
      level.setBlockAndUpdate(under, underWas);
   }

   private void work(ServerLevel level, FakePlayer player, PlayerData data) {
      var ore = net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState();
      this.check("an ore mined is Mining; the same ore picked up whole is not",
         Work.tradeOf(ore, java.util.List.of(new ItemStack(Items.RAW_IRON))) == Work.Trade.MINING
            && Work.tradeOf(ore, java.util.List.of(new ItemStack(Items.IRON_ORE))) == null);
      var wheat = net.minecraft.world.level.block.Blocks.WHEAT.defaultBlockState();
      var ripe = wheat.setValue(net.minecraft.world.level.block.CropBlock.AGE, 7);
      this.check("a log is Logging, ripe wheat is Farming, young wheat and stone are nothing",
         Work.tradeOf(net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState(), java.util.List.of()) == Work.Trade.LOGGING
            && Work.tradeOf(ripe, java.util.List.of()) == Work.Trade.FARMING && Work.tradeOf(wheat, java.util.List.of()) == null
            && Work.tradeOf(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), java.util.List.of()) == null);
      this.check("100 ores are a level at any level, and other work pays by its value", Work.xp(Work.Trade.MINING, 100, 10) == Sys.xpForLevel(10) && Work.xp(Work.Trade.MINING, 100, 110) == Sys.xpForLevel(110)
         && Math.abs(Work.xp(Work.Trade.FISHING, 200, 100) - 5 * Sys.xpForLevel(100)) <= 1 && Work.xp(Work.Trade.LOGGING, 1, 1) == 1L);
      int best = Work.gearUnits(new ItemStack(Items.NETHERITE_SWORD)), iron = Work.gearUnits(new ItemStack(Items.IRON_SWORD));
      this.check("ten of the best pieces of gear are a level, forty iron swords, ten tamed animals (" + best + ", " + iron + ")", Math.abs(Work.xp(Work.Trade.SMITHING, 10 * best, 100) - Sys.xpForLevel(100)) <= 1
         && Math.abs(Work.xp(Work.Trade.SMITHING, 40 * iron, 100) - Sys.xpForLevel(100)) <= 1 && Math.abs(Work.xp(Work.Trade.TAMING, 10 * Work.TAME_UNITS, 100) - Sys.xpForLevel(100)) <= 1);
      this.check("ancient debris is Mining though it drops itself", Work.tradeOf(net.minecraft.world.level.block.Blocks.ANCIENT_DEBRIS.defaultBlockState(), java.util.List.of(new ItemStack(Items.ANCIENT_DEBRIS))) == Work.Trade.MINING);
      data.num("work.mining", 0);
      int levelWas = data.level;
      long xpWas = data.xp;
      Work.did(player, Work.Trade.MINING, 14);
      this.check("14 ores: 56 points, still Mining 0", Work.points(data, Work.Trade.MINING) == 56 && Work.level(data, Work.Trade.MINING) == 0);
      Work.did(player, Work.Trade.MINING, 1);
      this.check("15 ores: Mining 1, and the work paid System XP", Work.level(data, Work.Trade.MINING) == 1 && (data.level > levelWas || data.xp > xpWas));
      var speed = player.getAttribute(Attributes.BLOCK_BREAK_SPEED);
      this.check("Mining 1 breaks blocks 2% faster (" + speed.getValue() + ")", Math.abs(speed.getValue() - speed.getBaseValue() * 1.02) < 1.0E-6);
      this.check("trade levels: 60 points for 1, 6000 for 10, and no further", Work.pointsFor(1) == 60 && Work.pointsFor(10) == 6000);
      data.num("work.fishing", 6000 * 4);
      Work.apply(player);
      this.check("Fishing stops at 10: +2 luck", Work.level(data, Work.Trade.FISHING) == 10 && Math.abs(player.getAttributeValue(Attributes.LUCK) - 2.0) < 1.0E-6);
      data.num("work.mining", 0);
      data.num("work.fishing", 0);
      Work.apply(player);
      this.sidePaths(level, player, data);
   }

   private void sidePaths(ServerLevel level, FakePlayer player, PlayerData data) {
      this.check("gear is Smithing by durability: wooden sword 1, iron sword 2, diamond sword 7, netherite 8; bread nothing",
         Work.gearUnits(new ItemStack(Items.WOODEN_SWORD)) == 1 && Work.gearUnits(new ItemStack(Items.IRON_SWORD)) == 2
            && Work.gearUnits(new ItemStack(Items.DIAMOND_SWORD)) == 7 && Work.gearUnits(new ItemStack(Items.NETHERITE_SWORD)) == 8
            && Work.gearUnits(new ItemStack(Items.BREAD)) == 0);
      this.check("Silent Gear parts are known by name", Work.isSilentGearPart(net.minecraft.resources.ResourceLocation.parse("silentgear:sword_blade"))
         && Work.isSilentGearPart(net.minecraft.resources.ResourceLocation.parse("silentgear:binding")) && !Work.isSilentGearPart(net.minecraft.resources.ResourceLocation.parse("silentgear:crimson_iron_ingot"))
         && !Work.isSilentGearPart(net.minecraft.resources.ResourceLocation.parse("minecraft:sword_blade")));
      this.check("Smithing gives a level back every second level, never below a cost of 1",
         Work.anvilRefund(0, 10) == 0 && Work.anvilRefund(5, 10) == 2 && Work.anvilRefund(10, 3) == 2 && Work.anvilRefund(10, 1) == 0);
      ItemStack[] before = {new ItemStack(Items.NETHERITE_UPGRADE_SMITHING_TEMPLATE), new ItemStack(Items.DIAMOND_SWORD), new ItemStack(Items.NETHERITE_INGOT),
         new ItemStack(Items.NETHERITE_SWORD)};
      ItemStack[] taken = {ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY};
      ItemStack[] handOnly = {before[0].copy(), ItemStack.EMPTY, before[2].copy(), ItemStack.EMPTY};
      this.check("a smithing-table upgrade is seen; taking one input back out is not", Work.smithed(before, taken) && !Work.smithed(before, handOnly));
      int levelWas = data.level;
      Sys.setLevel(player, 10);
      data.num("side.day", 0);
      data.num("work.smithing", 0);
      data.num("work.taming", 0);
      Work.did(player, Work.Trade.SMITHING, 2);
      Work.did(player, Work.Trade.TAMING, Work.TAME_UNITS);
      long now = level.getGameTime();
      this.check("Smithing and Taming earn points and side XP", Work.points(data, Work.Trade.SMITHING) == 4 && Work.points(data, Work.Trade.TAMING) == 9
         && Work.sideUsed(data, now) == Work.xp(Work.Trade.SMITHING, 2, 10) + Work.xp(Work.Trade.TAMING, Work.TAME_UNITS, 10));
      long allowance = Work.sideAllowance(10);
      data.num("work.logging", 0);
      Work.did(player, Work.Trade.LOGGING, 6000);
      data.level = 10;
      this.check("work but mining stops paying System XP at a level a day, while trade points still count (" + allowance + ")",
         allowance == Sys.xpForLevel(10) && Work.sideUsed(data, now) == allowance && Work.sideXp(player, 50L) == 0L && Work.points(data, Work.Trade.LOGGING) >= 6000);
      data.num("smelt.day", 0);
      Work.did(player, Work.Trade.COOKING, 5000);
      data.level = 10;
      data.num("farm.day", 0);
      Work.did(player, Work.Trade.FARMING, 5000);
      data.level = 10;
      this.check("farming pays up to two levels a day, apart from the rest", Work.farmUsed(data, now) == 2 * Sys.xpForLevel(10) && Work.sideUsed(data, now) == allowance);
      this.check("smelting has a limit of its own", Work.smeltUsed(data, now) == allowance && Work.sideUsed(data, now) == allowance);
      data.xp = 0L;
      Work.did(player, Work.Trade.MINING, 100);
      this.check("mining has no daily limit: 100 ores took a level 10 hunter to 11 (" + data.level + ", " + data.xp + ")", data.level == 11 && Work.sideUsed(data, now) == allowance);
      data.num("side.day", 0);
      this.check("work pays past level 100 too", Work.sideAllowance(110) == Sys.xpForLevel(110));
      this.check("trading pays a thousandth of a level for each of the villager's XP and one more", Work.tradeXp(9, 100) == Math.round(Sys.xpForLevel(100) * 0.01) && Work.tradeXp(0, 1) == 1L);
      this.check("Taming 10: the hunter's own animals take 30% less", Math.abs(Work.petGuard(10, 10.0F) - 7.0F) < 1.0E-4 && Work.petGuard(0, 10.0F) == 10.0F);
      // ores by ring
      this.check("ore bonus: none on level-1 land, half at 50, one extra of each at 100", Ores.bonus(1) == 0.0 && Math.abs(Ores.bonus(50) - 49.0 / 99.0) < 1.0E-9
         && Ores.bonus(100) == 1.0 && Ores.bonus(140) == 1.0);
      this.check("extra drops: whole part plus a chance", Ores.extra(1, 1.0, 0.9F) == 1 && Ores.extra(3, 0.5, 0.4F) == 2 && Ores.extra(3, 0.5, 0.6F) == 1
         && Ores.extra(1, 0.0, 0.0F) == 0);
      net.minecraft.core.BlockPos spot = player.blockPosition().offset(3, 0, 3);
      Ores.mark(level, spot, true);
      boolean marked = Ores.placed(level, spot);
      Ores.mark(level, spot, false);
      this.check("a placed ore is remembered by its chunk, then forgotten", marked && !Ores.placed(level, spot));
      // the base
      net.minecraft.core.BlockPos bed = player.blockPosition().offset(-3, 0, -3);
      data.num("home.set", 0);
      data.num("rested.day", 0);
      data.time("rested.until", 0L);
      int first = Home.slept(player, bed);
      int second = Home.slept(player, bed);
      int third = Home.slept(player, bed);
      now = level.getGameTime();
      this.check("first night makes a base, the next one rests, once a day", first == 1 && second == 2 && third == 0 && Home.rested(data, now)
         && Home.boosted(data, now, 100L) == 110L);
      net.minecraft.core.BlockPos away = bed.offset(40, 0, 0);
      int awayOne = Home.slept(player, away);
      int other = Home.slept(player, bed.offset(80, 0, 0));
      int awayTwo = Home.slept(player, away);
      int awayThree = Home.slept(player, away);
      int awayFour = Home.slept(player, away);
      this.check("a carried bed is no base: another bed takes over after 3 nights in it (a third bed restarts the count)", awayOne == 3
         && other == 3 && awayTwo == 3 && awayThree == 3 && awayFour == 1 && Home.isBase(data, level.dimension().location().toString(), away));
      this.check("Ores and logs placed are tracked, stone is not", Ores.tracked(net.minecraft.world.level.block.Blocks.IRON_ORE.defaultBlockState())
         && Ores.tracked(net.minecraft.world.level.block.Blocks.OAK_LOG.defaultBlockState())
         && !Ores.tracked(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState()));
      data.num("home.cand.n", 0);
      data.time("rested.until", 0L);
      data.num("home.set", 0);
      data.num("side.day", 0);
      data.num("work.mining", 0);
      data.num("work.smithing", 0);
      data.num("work.taming", 0);
      Work.apply(player);
      Sys.setLevel(player, levelWas);
   }

   private void mastery(ServerLevel level, FakePlayer player, PlayerData data) {
      var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
      this.check("iron sword is a sword", Mastery.of(new ItemStack(Items.IRON_SWORD)) == Mastery.Weapon.SWORD);
      this.check("netherite axe is an axe", Mastery.of(new ItemStack(Items.NETHERITE_AXE)) == Mastery.Weapon.AXE);
      this.check("a pickaxe is no weapon", Mastery.of(new ItemStack(Items.IRON_PICKAXE)) == null);
      this.check("bow and crossbow", Mastery.of(new ItemStack(Items.BOW)) == Mastery.Weapon.BOW && Mastery.of(new ItemStack(Items.CROSSBOW)) == Mastery.Weapon.CROSSBOW);
      this.check("trident is a polearm", Mastery.of(new ItemStack(Items.TRIDENT)) == Mastery.Weapon.POLEARM);
      this.check("mace is blunt", Mastery.of(new ItemStack(Items.MACE)) == Mastery.Weapon.BLUNT);
      this.check("mastery level 1 at 100 XP, 10 at 10000", Mastery.xpFor(1) == 100 && Mastery.xpFor(10) == 10000);
      player.setItemInHand(hand, new ItemStack(Items.IRON_SWORD));
      var cow = target(level, player);
      cow.hurt(level.damageSources().playerAttack(player), 2.0F);
      this.check("a hit trains the weapon (" + Mastery.xp(data, Mastery.Weapon.SWORD) + ")", Mastery.xp(data, Mastery.Weapon.SWORD) == 2);
      this.check("an untrained first hit does plain damage", Math.abs(cow.getHealth() - (cow.getMaxHealth() - 2.0F)) < 1.0E-4);
      this.check("the combo starts at 1", Mastery.combo(player) == 1);
      data.num("mastery.sword", 400);
      this.check("400 XP is level 2", Mastery.level(data, Mastery.Weapon.SWORD) == 2 && Mastery.comboCap(data, Mastery.Weapon.SWORD) == 4);
      cow.invulnerableTime = 0;
      float before = cow.getHealth();
      cow.hurt(level.damageSources().playerAttack(player), 2.0F);
      this.check("level 2 and a 2-hit combo: x1.04 x1.03 (" + (before - cow.getHealth()) + ")", Math.abs(before - cow.getHealth() - 2.0F * 1.04F * 1.03F) < 1.0E-4);
      for (int i = 0; i < 6; i++) {
         cow.setHealth(cow.getMaxHealth());
         cow.invulnerableTime = 0;
         cow.hurt(level.damageSources().playerAttack(player), 1.0F);
      }
      this.check("the combo stops at its cap", Mastery.combo(player) == 4);
      if (net.neoforged.fml.ModList.get().isLoaded("bettercombat") && net.neoforged.fml.ModList.get().isLoaded("paladins")) {
         SelfTestPairs.run(player, this::check);
         SelfTestPairs.moves(this::check);
      }
      this.check("one sword is not dual wielding", !Mastery.dualWielding(player));
      player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(Items.IRON_AXE));
      this.check("sword and axe is dual wielding", Mastery.dualWielding(player));
      cow.setHealth(cow.getMaxHealth());
      cow.invulnerableTime = 0;
      cow.hurt(level.damageSources().playerAttack(player), 4.0F);
      this.check("dual wielding trains Dual Wield at half rate", Mastery.xp(data, Mastery.Weapon.DUAL) == 2);
      // Twin Tempest: only with a weapon in each hand; the hands take turns, each with its own weapon's damage
int levelWas = data.level;
      data.level = Math.max(data.level, Skills.Skill.TEMPEST.unlockLevel);
      data.num("skill.tempest.lvl", 1);
      data.mana = 200.0F;
      this.check("the off hand cuts with its own weapon (" + Skills.handDamage(player, net.minecraft.world.InteractionHand.MAIN_HAND) + " / "
         + Skills.handDamage(player, net.minecraft.world.InteractionHand.OFF_HAND) + ")",
         Skills.handDamage(player, net.minecraft.world.InteractionHand.OFF_HAND) > Skills.handDamage(player, net.minecraft.world.InteractionHand.MAIN_HAND));
      net.minecraft.world.phys.Vec3 ahead = net.minecraft.world.phys.Vec3.directionFromRotation(0.0F, player.getYRot());
      // the cuts are counted: a slime or animal of the test world that wandered into reach would count too
      for (var stray : level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, player.getBoundingBox().inflate(8.0), e -> e != cow)) {
         LOG.info("[sololeveling selftest] cleared a stray {} beside the hunter", stray.getType());
         stray.discard();
      }
      cow.setPos(player.getX() + ahead.x * 2.0, player.getY(), player.getZ() + ahead.z * 2.0);
      cow.setHealth(cow.getMaxHealth());
      float tempestMana = data.mana;
      this.check("Twin Tempest starts with a weapon in each hand and its first cut lands", Skills.cast(player, Skills.Skill.TEMPEST)
         && cow.getHealth() < cow.getMaxHealth() && data.mana < tempestMana);
      float afterFirst = cow.getHealth();
      long[] burst = {1, 0, 3, 1};
      this.check("the next cut lands at once, from the other hand", Skills.cut(player, burst) == 1 && cow.getHealth() < afterFirst && burst[2] == 2L && burst[3] == 2L);
      this.check("Twin Tempest is " + Skills.tempestHits(1) + " cuts at level 1 and " + Skills.tempestHits(10) + " at level 10",
         Skills.tempestHits(1) == 7 && Skills.tempestHits(10) == 16);
      cow.setPos(player.getX() - ahead.x * 2.0, player.getY(), player.getZ() - ahead.z * 2.0);
      this.check("it does not reach behind", Skills.cut(player, new long[] {1, 0, 3, 0}) == 0);
      net.minecraft.world.item.ItemStack offWeapon = player.getOffhandItem().copy();
      player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, ItemStack.EMPTY);
      data.time("cd.tempest", 0L);
      tempestMana = data.mana;
      this.check("with one weapon it does not start and costs nothing", !Skills.cast(player, Skills.Skill.TEMPEST) && data.mana == tempestMana);
      this.check("one sword has no dual wield speed", Mastery.dualSpeed(player) == 0.0);
      data.level = levelWas;
      player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, offWeapon);
      cow.setHealth(cow.getMaxHealth());
      cow.invulnerableTime = 0;
      data.num("mastery.dual", 100000);
      this.check("mastery stops at level 10", Mastery.level(data, Mastery.Weapon.DUAL) == 10 && Mastery.progress(data, Mastery.Weapon.DUAL) == 1.0F);
      cow.discard();
      player.setItemInHand(hand, ItemStack.EMPTY);
      player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, ItemStack.EMPTY);
      var saved = PlayerData.CODEC.codec().encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, data).getOrThrow();
      PlayerData loaded = PlayerData.CODEC.codec().parse(net.minecraft.nbt.NbtOps.INSTANCE, saved).getOrThrow();
      this.check("mastery survives a save", Mastery.xp(loaded, Mastery.Weapon.SWORD) == Mastery.xp(data, Mastery.Weapon.SWORD));
      var old = new net.minecraft.nbt.CompoundTag();
      old.putInt("level", 7);
      old.putLong("xp", 3L);
      old.putInt("points", 2);
      old.put("stats", new net.minecraft.nbt.ListTag());
      old.putFloat("mana", 50.0F);
      old.putBoolean("migrated", true);
      this.check("a phase 1 save still loads", PlayerData.CODEC.codec().parse(net.minecraft.nbt.NbtOps.INSTANCE, old).result().map(d -> d.level == 7).orElse(false));
      data.extra = new net.minecraft.nbt.CompoundTag();
   }

   static FakePlayer hunter(ServerLevel level, String name, FakePlayer beside, java.util.Map<java.util.UUID, net.minecraft.server.level.ServerPlayer> all) {
      FakePlayer hunter = FakePlayerFactory.get(level, new com.mojang.authlib.GameProfile(java.util.UUID.nameUUIDFromBytes(("sl-test-" + name).getBytes()), name));
      hunter.setData(SoloLeveling.DATA, new PlayerData());
      hunter.setPos(beside.getX() + 2.0, beside.getY(), beside.getZ());
      hunter.setHealth(hunter.getMaxHealth());
      all.put(hunter.getUUID(), hunter);
      return hunter;
   }

   /** The floor menu and the "go on?" box of a party: everyone sees them, one hunter answers (owner, 2026-12-26). */
   private void partyMenu(net.minecraft.server.MinecraftServer server, ServerLevel level, FakePlayer lead, PlayerData data, double hall) {
      Party.reset();
      FloorMenu.reset();
      java.util.Map<java.util.UUID, net.minecraft.server.level.ServerPlayer> all = new java.util.HashMap<>();
      var lookupWas = Party.lookup;
      Party.lookup = all::get;
      try {
         data.time("spire.rest", 0L);
         lead.setPos(0.5, hall, 0.5);
         all.put(lead.getUUID(), lead);
         ServerLevel overworld = server.overworld();
         FakePlayer b = hunter(overworld, "MenuBryn", lead, all);
         FakePlayer c = hunter(overworld, "MenuCole", lead, all);
         for (FakePlayer hunter : new FakePlayer[] {b, c}) {
            Sys.setLevel(hunter, 120);
            hunter.setPos(0.5, hall, 1.5);
         }
         boolean made = Party.create(lead) == Party.Result.OK;
         Party.Group group = Party.of(lead);
         made &= Party.join(b, group) == Party.Result.OK && Party.join(c, group) == Party.Result.OK;

         // ---- the leader goes there and picks
         lead.setPos(400.5, hall, 0.5);
         Floors.showMenu(b);
         Floors.enter(b, 1);
         Floors.enter(lead, 1);
         this.check("while the leader is away a member opens nothing, and nobody can choose", FloorMenu.of(group) == null && group.check == null);
         lead.setPos(0.5, hall, 0.5);
         Floors.showMenu(b);
         FloorMenu.Session menu = FloorMenu.of(group);
         this.check("a member opens the floor menu: all three have it, and the leader chooses", made && menu != null && menu.shown.size() == 3 && menu.chooser.equals(lead.getUUID()));
         FloorMenu.looking(b, 1);
         int looked = menu == null ? 0 : menu.look;
         FloorMenu.looking(lead, 1);
         this.check("only the leader's pick moves the others' view", looked == 2 && menu != null && menu.look == 1);
         Floors.enter(b, 1);
         Floors.enter(c, 1);
         this.check("nobody else can choose, whatever their game sends", group.check == null && FloorMenu.answering(b) == null);
         FloorMenu.closed(c);
         this.check("closing it closes only one's own view", menu != null && menu.shown.size() == 2 && FloorMenu.of(group) == menu);
         Floors.enter(lead, 1);
         this.check("the leader picks, and the others are asked", group.check != null && menu != null && menu.asking && menu.shown.size() == 1
            && Party.promptOf(b.getUUID()) != 0 && Party.promptOf(c.getUUID()) != 0);
         Party.answer(b, Party.promptOf(b.getUUID()), false);
         this.check("one is not ready: the leader still has the menu and may choose again", group.check == null && FloorMenu.of(group) == menu && FloorMenu.answering(lead) == menu);
         FloorMenu.closed(lead);
         this.check("the leader closes it for everyone", FloorMenu.of(group) == null);
         lead.setPos(20.5, hall, 0.5);
         Floors.enter(lead, 1);
         this.check("a choice made away from the dais is refused", group.check == null && Floors.floor(lead) == 0);
         lead.setPos(0.5, hall, 0.5);

         // ---- who is not disturbed
         var zombie = EntityType.ZOMBIE.create(level);
         c.setLastHurtByMob(zombie);
         Floors.showMenu(b);
         menu = FloorMenu.of(group);
         this.check("a member in a fight keeps their screen and is told in chat", menu != null && !menu.shown.contains(c.getUUID()) && menu.told.contains(c.getUUID()) && menu.shown.size() == 2);
         c.setLastHurtByMob(null);
         FloorMenu.busy(lead);
         boolean kept = menu != null && !menu.shown.contains(lead.getUUID()) && menu.told.contains(lead.getUUID()) && FloorMenu.answering(lead) == null;
         FloorMenu.upkeep();
         this.check("a leader with another screen open is told, and gets the menu when that is over", kept && menu.shown.contains(lead.getUUID()) && FloorMenu.answering(lead) == menu);
         all.remove(lead.getUUID());
         FloorMenu.upkeep();
         this.check("the leader leaves the game: the first member in it stands in", Party.head(group) == b && menu != null && menu.chooser.equals(b.getUUID()) && FloorMenu.answering(b) == menu);
         all.put(lead.getUUID(), lead);
         FloorMenu.upkeep();
         this.check("the leader is back and chooses again", menu != null && menu.chooser.equals(lead.getUUID()) && FloorMenu.answering(b) == null);
         lead.setPos(60.5, hall, 0.5);
         FloorMenu.upkeep();
         this.check("the leader has left the dais: the menu closes", FloorMenu.of(group) == null);

         // ---- after a clear
         b.setPos(0.5, hall, 1.5);
         lead.setPos(0.5, hall, 0.5);
         Floors.setCleared(server, 0);
         boolean on = Floors.start(lead, 1) && Floors.start(b, 1) && Floors.start(c, 1);
         for (net.minecraft.world.entity.Mob mob : Floors.mobs(lead)) {
            mob.discard();
         }
         Floors.stepNow(lead);
         this.check("after a clear the others see who is being asked", on && Floors.waitsFor(lead.getUUID()) == null && lead.getUUID().equals(Floors.waitsFor(b.getUUID()))
            && lead.getUUID().equals(Floors.waitsFor(c.getUUID())) && Party.promptOf(lead.getUUID()) != 0);
         Party.answer(b, Party.promptOf(b.getUUID()), true);
         this.check("a waiting member's answer decides nothing", group.check == null && Floors.floor(b) == 1 && Floors.floor(lead) == 1);
         Party.answer(lead, Party.promptOf(lead.getUUID()), true);
         this.check("the leader says yes: the waiting boxes go and the ready check comes", group.check != null && Floors.waitsFor(c.getUUID()) == null && Party.promptOf(c.getUUID()) != 0);
         Party.answer(c, Party.promptOf(c.getUUID()), false);
         this.check("one no: the leader is asked again, and the others see it again", group.check == null && lead.getUUID().equals(Floors.waitsFor(c.getUUID())) && Party.promptOf(lead.getUUID()) != 0);
         Floors.withdraw(lead);
         this.check("the leader goes: the box no longer names them", !lead.getUUID().equals(Floors.waitsFor(b.getUUID())) && !lead.getUUID().equals(Floors.waitsFor(c.getUUID())));
         boolean member = Party.promptOf(b.getUUID()) != 0;
         Party.answer(b, Party.promptOf(b.getUUID()), true);
         this.check("the leader is elsewhere: a member's yes to the next floor asks the leader", member && Party.promptOf(lead.getUUID()) != 0 && group.check == null && Floors.floor(b) == 1);
         Party.answer(lead, Party.promptOf(lead.getUUID()), false);
         this.check("the leader refuses: the member is asked again", group.check == null && Floors.floor(b) == 1 && Party.promptOf(b.getUUID()) != 0);
         all.remove(lead.getUUID());
         Party.answer(b, Party.promptOf(b.getUUID()), true);
         this.check("the leader is out of the game: the stand-in's yes is enough", group.check != null && Party.promptOf(c.getUUID()) != 0);
         Party.answer(c, Party.promptOf(c.getUUID()), false);
         all.put(lead.getUUID(), lead);
         Party.answer(b, Party.promptOf(b.getUUID()), true);
         Party.answer(lead, Party.promptOf(lead.getUUID()), true);
         this.check("the leader agrees: the rest get the ready check", group.check != null && Party.promptOf(c.getUUID()) != 0 && Party.promptOf(lead.getUUID()) == 0);
         Party.answer(c, Party.promptOf(c.getUUID()), true);
         this.check("everyone is ready: the leader is fetched and all go on to floor 2", Floors.floor(lead) == 2 && Floors.floor(b) == 2 && Floors.floor(c) == 2);
         Floors.withdraw(lead);
         Floors.withdraw(b);
         Floors.withdraw(c);
         this.check("nobody waits after leaving the floor", Floors.waitsFor(b.getUUID()) == null && Floors.waitsFor(c.getUUID()) == null);
         Floors.wipeEmpty(server, true);
         this.partyLift(server, level, lead, b, c, all, hall);
      } finally {
         Ride.lift = Spire::car;
         Floors.withdraw(lead);
         Floors.wipeEmpty(server, true);
         FloorMenu.reset();
         Party.reset();
         Party.lookup = lookupWas;
      }
   }

   /** The lift takes a party that is ready as one: all of it arrives, in the same tick (owner, 2026-12-26). */
   private void partyLift(net.minecraft.server.MinecraftServer server, ServerLevel level, FakePlayer lead, FakePlayer b, FakePlayer c,
      java.util.Map<java.util.UUID, net.minecraft.server.level.ServerPlayer> all, double hall) {
      Party.Group group = Party.of(lead);
      FakePlayer d = hunter(server.overworld(), "MenuDrew", lead, all);
      Sys.setLevel(d, 120);
      d.setPos(0.5, hall, 1.5);
      boolean four = Party.join(d, group) == Party.Result.OK;
      FakePlayer[] rest = {lead, b, c};
      for (int i = 0; i < 20 && !Ride.free(); i++) {
         Ride.tick(server);
      }
      Ride.lift = world -> true;

      // ---- the first ride: one steps out while the gate shuts, one is far away
      for (int i = 0; i < 4; i++) {
         Ride.seat(server.overworld(), i < 3 ? rest[i] : d, i);
      }
      boolean apart = lead.distanceTo(b) > 0.9F && b.distanceTo(c) > 0.9F && lead.distanceTo(c) > 0.9F && c.distanceTo(d) > 0.9F;
      boolean called = Ride.call(server, lead, 1, java.util.List.of(lead, b, c, d));
      ServerLevel nether = server.getLevel(net.minecraft.world.level.Level.NETHER);
      this.check("the test world has a second dimension", nether != null);
      if (nether != null) {
         c.setServerLevel(nether);
      }
      c.setPos(500.5, 80.0, 0.5);
      for (int i = 0; i < 20; i++) {
         Ride.tick(server);
      }
      this.check("one of the party is in another dimension while the gate shuts", nether != null && c.level() == nether && !Ride.aboard(c));
      b.setPos(14.5, hall, 0.5);
      for (int i = 0; i < Ride.BOARDING; i++) {
         Ride.tick(server);
      }
      this.check("each rider has their own place in the car", four && apart);
      this.check("whoever said yes and got out is back in the car when it goes", called && Ride.aboard(b) && Ride.aboard(c) && Floors.floor(b) == 0);
      b.setPos(14.5, hall, 0.5);
      Ride.tick(server);
      this.check("and nobody walks out of it on the way", Ride.aboard(b));
      int ticks = 0;
      while (ticks++ < Ride.FIRST + 5 && Floors.floor(lead) == 0 && Floors.floor(b) == 0 && Floors.floor(c) == 0 && Floors.floor(d) == 0) {
         Ride.tick(server);
      }
      this.check("the whole party arrives on the floor in the same tick", Floors.floor(lead) == 1 && Floors.floor(b) == 1 && Floors.floor(c) == 1 && Floors.floor(d) == 1);

      // ---- on to the next floor: one leaves the game on the way
      for (net.minecraft.world.entity.Mob mob : Floors.mobs(lead)) {
         mob.discard();
      }
      Floors.stepNow(lead);
      Party.answer(lead, Party.promptOf(lead.getUUID()), true);
      for (FakePlayer member : new FakePlayer[] {b, c, d}) {
         Party.answer(member, Party.promptOf(member.getUUID()), true);
      }
      boolean riding = Ride.travelling(lead) && Ride.travelling(b) && Ride.travelling(c) && Ride.travelling(d);
      this.check("everyone is ready: the whole party is in the car, each in their own place", riding && lead.distanceTo(b) > 0.9F && b.distanceTo(c) > 0.9F && c.distanceTo(d) > 0.9F && lead.distanceTo(d) < 3.0F);
      Ride.tick(server);
      b.setPos(b.getX() + 40.0, b.getY(), b.getZ());
      Ride.tick(server);
      this.check("whoever is pushed out is put back", b.distanceTo(lead) < 3.0F);
      d.disconnect();
      all.remove(d.getUUID());
      Floors.withdraw(d);
      ticks = 0;
      while (ticks++ < 260 && Floors.floor(lead) == 1 && Floors.floor(b) == 1 && Floors.floor(c) == 1) {
         Ride.tick(server);
      }
      this.check("one leaves the game on the way: the others still arrive together on floor 2", Floors.floor(lead) == 2 && Floors.floor(b) == 2 && Floors.floor(c) == 2 && Floors.floor(d) == 0
         && !Ride.travelling(lead));
      HallProp dial = null;
      for (HallProp prop : lead.serverLevel().getEntitiesOfClass(HallProp.class, lead.getBoundingBox().inflate(120.0))) {
         dial = prop.kind() == HallProp.CAR && (dial == null || prop.distanceToSqr(lead) < dial.distanceToSqr(lead)) ? prop : dial;
      }
      this.check("the floor has a car with a dial", dial != null);
      if (dial != null) {
         for (FakePlayer member : rest) {
            member.setPos(dial.getX(), dial.getY(), dial.getZ() - 2.4);
         }
         Ride.up(b, dial);
         boolean alone = Ride.travelling(b) && !Ride.travelling(lead) && !Ride.travelling(c);
         Ride.up(lead, dial);
         this.check("up again: a member goes alone, the leader takes the others along", alone && Ride.travelling(lead) && Ride.travelling(c));
      }
      // ---- the car that comes down after the last fight
      net.minecraft.core.BlockPos where = lead.blockPosition().offset(0, 0, 9);
      Ride.lower(lead.serverLevel(), 2, where);
      this.check("sent down: nothing is seen at once", Ride.sent() == null);
      for (int i = 0; i < Ride.SENT + 5; i++) {
         Ride.tick(server);
      }
      HallProp sent = Ride.sent();
      this.check("then it hangs over its place, and its dial does nothing yet", sent != null && sent.state() == HallProp.LOWERING && sent.blockPosition().north(2).equals(where));
      Floors.withdraw(b);
      if (sent != null && Floors.floor(c) == 2) {
         Ride.up(c, sent);
      }
      for (int i = 0; i < Ride.LOWERS; i++) {
         Ride.tick(server);
      }
      this.check("it stands", sent != null && sent == Ride.sent() && sent.state() == HallProp.LOWERED && !sent.isRemoved());
      Ride.recall();
      this.check("and goes when its floor closes", sent != null && sent.isRemoved() && Ride.sent() == null);
      for (FakePlayer member : rest) {
         Floors.withdraw(member);
      }
      Ride.tick(server);
      for (int i = 0; i < 20 && !Ride.free(); i++) {
         Ride.tick(server);
      }
   }

   private static void wait(int ticks) {
      for (int i = 0; i < ticks; i++) {
         Party.onTick(null);
      }
   }

   /** The leader says who joins the party (owner, 2026-12-26: "Yes, approve joins"). */
   /** The party ping and the friend markers (docs/PARTY-PING.md), high over the forced chunks of the new skills. */
   private void partyMarks(ServerLevel level, FakePlayer player) {
      Party.reset();
      PartyMarks.reset();
      java.util.Map<java.util.UUID, net.minecraft.server.level.ServerPlayer> all = new java.util.HashMap<>();
      var lookupWas = Party.lookup;
      Party.lookup = all::get;
      int x = MORE_SKILLS_CHUNK * 16 + 2, y = 250, z = MORE_SKILLS_CHUNK * 16 + 8;
      java.util.List<net.minecraft.core.BlockPos> placed = new java.util.ArrayList<>();
      java.util.List<net.minecraft.world.entity.Entity> made = new java.util.ArrayList<>();
      java.util.function.BiConsumer<Integer, net.minecraft.world.level.block.Block> put = (dx, block) -> {
         net.minecraft.core.BlockPos at = new net.minecraft.core.BlockPos(x + dx, y + 1, z);
         level.setBlock(at, block.defaultBlockState(), 2);
         placed.add(at);
      };
      try {
         for (int cx = MORE_SKILLS_CHUNK; cx <= MORE_SKILLS_CHUNK + 10; cx++) {
            level.setChunkForced(cx, MORE_SKILLS_CHUNK, true);
            level.getChunk(cx, MORE_SKILLS_CHUNK);
         }
         FakePlayer a = hunter(level, "MarkAsh", player, all), b = hunter(level, "MarkBryn", player, all), e = hunter(level, "MarkEli", player, all);
         a.setPos(x + 0.5, y, z + 0.5);
         b.setPos(x + 0.5, y, z + 4.5);
         e.setPos(x + 0.5, y, z + 5.5);
         boolean made2 = Party.create(a) == Party.Result.OK && Party.join(b, Party.of(a)) == Party.Result.OK;
         float east = -90.0F;

         // ---- who gets it, and how often
         put.accept(10, net.minecraft.world.level.block.Blocks.STONE);
         PartyMarks.Result first = PartyMarks.ping(a, east, 0.0F);
         PartyMarks.Ping ping = PartyMarks.pingOf(a.getUUID());
         this.check("a ping marks the place looked at (" + first + ")", made2 && first == PartyMarks.Result.OK && ping != null && ping.kind == PartyMarks.HERE && Math.abs(ping.at.x - (x + 10)) < 0.01);
         this.check("the party gets the ping, and its sender", PartyMarks.marks(b).pings().size() == 1 && PartyMarks.marks(b).pings().getFirst().name().equals("MarkAsh")
            && PartyMarks.marks(a).pings().size() == 1);
         this.check("nobody outside the party gets it", PartyMarks.marks(e).pings().isEmpty() && PartyMarks.marks(e).friends().isEmpty());
         this.check("a second ping at once is refused", PartyMarks.ping(a, east, 0.0F) == PartyMarks.Result.TOO_OFTEN);
         this.check("a look that is no number is refused", PartyMarks.ping(b, Float.NaN, 0.0F) == PartyMarks.Result.CANNOT);
         int ok = 1;
         for (int i = 0; i < 5; i++) {
            pass(PartyMarks.GAP);
            ok += PartyMarks.ping(a, east, 0.0F) == PartyMarks.Result.OK ? 1 : 0;
         }
         this.check("five in ten seconds, not a sixth (" + ok + ")", ok == PartyMarks.BURST);
         pass(PartyMarks.BURST_TICKS);
         this.check("later it works again", PartyMarks.ping(a, east, 0.0F) == PartyMarks.Result.OK);
         this.check("one ping for each hunter at a time", PartyMarks.marks(b).pings().size() == 1);
         pass(PartyMarks.LIFE - 5);
         boolean still = PartyMarks.marks(b).pings().size() == 1;
         pass(10);
         this.check("a ping is over after eight seconds", still && PartyMarks.marks(b).pings().isEmpty() && PartyMarks.pingOf(a.getUUID()) == null);

         // ---- walls and distance
         put.accept(10, net.minecraft.world.level.block.Blocks.CHEST);
         PartyMarks.Found chest = PartyMarks.look(a, east, 0.0F);
         this.check("a chest is worth a look", chest != null && chest.kind() == PartyMarks.LOOK);
         put.accept(5, net.minecraft.world.level.block.Blocks.GLASS);
         this.check("glass hides nothing", PartyMarks.look(a, east, 0.0F) != null && PartyMarks.look(a, east, 0.0F).kind() == PartyMarks.LOOK);
         put.accept(5, net.minecraft.world.level.block.Blocks.STONE);
         PartyMarks.Found wall = PartyMarks.look(a, east, 0.0F);
         this.check("no ping through a wall: the wall itself is marked", wall != null && wall.kind() == PartyMarks.HERE && Math.abs(wall.at().x - (x + 5)) < 0.01);
         put.accept(5, net.minecraft.world.level.block.Blocks.AIR);
         put.accept(10, net.minecraft.world.level.block.Blocks.AIR);
         put.accept(155, net.minecraft.world.level.block.Blocks.STONE);
         this.check("155 blocks away is too far", PartyMarks.ping(a, east, 0.0F) == PartyMarks.Result.NOTHING);
         put.accept(140, net.minecraft.world.level.block.Blocks.STONE);
         pass(PartyMarks.GAP);
         this.check("140 blocks away is not", PartyMarks.ping(a, east, 0.0F) == PartyMarks.Result.OK && PartyMarks.marks(b).pings().size() == 1);
         b.setPos(x - 20.0, y, z + 4.5);
         this.check("a ping more than 150 blocks from the viewer is not shown", PartyMarks.marks(b).pings().isEmpty() && PartyMarks.marks(b).friends().size() == 1);
         b.setPos(x + 0.5, y, z + 4.5);

         // ---- creatures
         Zombie zombie = EntityType.ZOMBIE.create(level);
         zombie.setNoAi(true);
         zombie.setNoGravity(true);
         zombie.moveTo(x + 8.5, y, z + 0.5, 0.0F, 0.0F);
         level.addFreshEntity(zombie);
         made.add(zombie);
         pass(PartyMarks.BURST_TICKS);
         zombie.setInvisible(true);
         PartyMarks.Found unseen = PartyMarks.look(a, east, 0.0F);
         this.check("an invisible creature is not given away", unseen == null || unseen.entity() == null);
         zombie.setInvisible(false);
         put.accept(5, net.minecraft.world.level.block.Blocks.STONE);
         PartyMarks.Found hidden = PartyMarks.look(a, east, 0.0F);
         this.check("nor one behind a wall", hidden != null && hidden.entity() == null);
         put.accept(5, net.minecraft.world.level.block.Blocks.AIR);
         PartyMarks.Result danger = PartyMarks.ping(a, east, 0.0F);
         ping = PartyMarks.pingOf(a.getUUID());
         this.check("a creature that fights is danger (" + danger + ")", danger == PartyMarks.Result.OK && ping.kind == PartyMarks.DANGER && ping.follows == zombie);
         zombie.setPos(x + 8.5, y, z + 6.5);
         pass(PartyMarks.EVERY);
         this.check("the mark follows it", PartyMarks.marks(b).pings().size() == 1 && Math.abs(PartyMarks.marks(b).pings().getFirst().z() - (z + 6.5)) < 0.01);
         zombie.setHealth(0.0F);
         pass(PartyMarks.EVERY);
         this.check("its death ends the mark", PartyMarks.marks(b).pings().isEmpty() && PartyMarks.marks(a).pings().isEmpty());
         net.minecraft.world.entity.animal.Cow cow = EntityType.COW.create(level);
         cow.setNoAi(true);
         cow.setNoGravity(true);
         cow.moveTo(x + 6.5, y + 0.5, z + 0.5, 0.0F, 0.0F);
         level.addFreshEntity(cow);
         made.add(cow);
         PartyMarks.Found calm = PartyMarks.look(a, east, 0.0F);
         this.check("a peaceful one is only worth a look", calm != null && calm.entity() == cow && calm.kind() == PartyMarks.LOOK);
         cow.discard();
         pass(PartyMarks.BURST_TICKS);

         // ---- friends, other worlds, other runs
         this.check("the friend is told of, with health and class", PartyMarks.marks(a).friends().size() == 1 && PartyMarks.marks(a).friends().getFirst().id().equals(b.getUUID())
            && PartyMarks.marks(a).friends().getFirst().health() == b.getHealth() && !PartyMarks.marks(a).friends().getFirst().down());
         b.setPos(x + 0.5, y, z + 152.5);
         this.check("not 152 blocks away", PartyMarks.marks(a).friends().isEmpty());
         b.setPos(x + 0.5, y, z + 4.5);
         put.accept(10, net.minecraft.world.level.block.Blocks.STONE);
         this.check("a new ping for the next checks", PartyMarks.ping(a, east, 0.0F) == PartyMarks.Result.OK && PartyMarks.marks(b).pings().size() == 1);
         Sys.data(b).num("raid.state", Raids.INSIDE);
         Sys.data(b).extra.putString("raid.key", "somewhere");
         this.check("one inside a raid and one outside see nothing of each other", PartyMarks.marks(b).pings().isEmpty() && PartyMarks.marks(b).friends().isEmpty()
            && PartyMarks.marks(a).friends().isEmpty() && !PartyMarks.together(a, b));
         Sys.data(b).num("raid.state", 0);
         ServerLevel nether = level.getServer().getLevel(net.minecraft.world.level.Level.NETHER);
         if (nether != null) {
            FakePlayer n = hunter(nether, "MarkNell", player, all);
            n.setPos(a.getX(), a.getY(), a.getZ());
            Party.Group group = Party.of(a);
            group.members.add(n.getUUID());
            Party.OF.put(n.getUUID(), group);
            this.check("a member in another world sees none of it", Party.sameParty(a, n) && PartyMarks.marks(n).pings().isEmpty() && PartyMarks.marks(n).friends().isEmpty() && PartyMarks.marks(a).friends().size() == 1);
            group.members.remove(n.getUUID());
            Party.OF.remove(n.getUUID());
         }
         b.setHealth(0.0F);
         this.check("a fallen friend is down", PartyMarks.marks(a).friends().size() == 1 && PartyMarks.marks(a).friends().getFirst().down());
         this.check("and cannot ping", PartyMarks.ping(b, east, 0.0F) == PartyMarks.Result.CANNOT);
         b.setHealth(b.getMaxHealth());

         // ---- leaving, and being alone
         b.setPos(x + 0.5, y, z + 0.5);
         this.check("both have a ping before the parting", PartyMarks.ping(b, east, 0.0F) == PartyMarks.Result.OK && PartyMarks.marks(a).pings().size() == 2);
         Party.leave(b);
         this.check("leaving the party takes all marks away at once", PartyMarks.marks(a).friends().isEmpty() && PartyMarks.marks(b).friends().isEmpty() && PartyMarks.marks(b).pings().isEmpty()
            && PartyMarks.marks(a).pings().stream().allMatch(p -> p.owner().equals(a.getUUID())));
         e.setPos(x + 0.5, y, z + 0.5);
         this.check("alone, a hunter sees their own ping, nobody else does", PartyMarks.ping(e, east, 0.0F) == PartyMarks.Result.OK && PartyMarks.marks(e).pings().size() == 1
            && PartyMarks.marks(b).pings().isEmpty() && PartyMarks.marks(a).pings().size() == 1);
      } finally {
         placed.forEach(at -> level.removeBlock(at, false));
         made.forEach(net.minecraft.world.entity.Entity::discard);
         for (int cx = MORE_SKILLS_CHUNK + 2; cx <= MORE_SKILLS_CHUNK + 10; cx++) {
            level.setChunkForced(cx, MORE_SKILLS_CHUNK, false);
         }
         PartyMarks.reset();
         Party.reset();
         Party.lookup = lookupWas;
      }
   }

   private static void pass(int ticks) {
      for (int i = 0; i < ticks; i++) {
         PartyMarks.step();
      }
   }

   private void partyJoin(ServerLevel level, FakePlayer player) {
      Party.reset();
      java.util.Map<java.util.UUID, net.minecraft.server.level.ServerPlayer> all = new java.util.HashMap<>();
      var lookupWas = Party.lookup;
      Party.lookup = all::get;
      try {
         FakePlayer a = hunter(level, "JoinAsh", player, all);
         FakePlayer b = hunter(level, "JoinBryn", player, all);
         FakePlayer x = hunter(level, "JoinXan", player, all);
         FakePlayer y = hunter(level, "JoinYlva", player, all);
         Party.create(a);
         Party.Group group = Party.of(a);
         Party.join(b, group);
         this.check("a request to join asks the leader and lets nobody in yet", Party.request(x, group) == Party.Result.OK && Party.of(x) == null
            && Party.promptOf(a.getUUID()) != 0 && Party.promptOf(b.getUUID()) == 0 && Party.state(x, true).near().getFirst().open() == 2);
         this.check("one open request per hunter", Party.request(x, group) == Party.Result.ASKED && group.joins.size() == 1);
         Party.answer(a, Party.promptOf(a.getUUID()), false);
         this.check("refused: not in the party, and a moment to wait before asking again", Party.of(x) == null && group.joins.isEmpty() && Party.request(x, group) == Party.Result.REFUSED);
         wait(Party.JOIN_AGAIN);
         boolean again = Party.request(x, group) == Party.Result.OK;
         Party.answer(a, Party.promptOf(a.getUUID()), true);
         this.check("allowed: the hunter is in the party", again && Party.of(x) == group && group.size() == 3);
         Party.leave(x);
         Party.request(x, group);
         wait(Party.READY_TICKS + 1);
         this.check("no answer in time is a no", Party.of(x) == null && group.joins.isEmpty() && Party.promptOf(a.getUUID()) == 0);
         wait(Party.JOIN_AGAIN);

         Party.request(x, group);
         Party.request(y, group);
         int first = Party.promptOf(a.getUUID());
         Party.answer(a, first, true);
         wait(1);
         boolean next = Party.of(x) == group && Party.of(y) == null && Party.promptOf(a.getUUID()) != 0;
         Party.answer(a, Party.promptOf(a.getUUID()), true);
         this.check("two ask at once: the leader answers one after the other", next && Party.of(y) == group && group.size() == 4);
         Party.leave(x);
         Party.leave(y);

         Party.request(x, group);
         Party.engage(group);
         Party.answer(a, Party.promptOf(a.getUUID()), true);
         this.check("the party is fighting when the yes comes: not let in", Party.of(x) == null && group.joins.isEmpty());
         Party.release(group);
         Party.request(x, group);
         java.util.List<FakePlayer> crowd = new java.util.ArrayList<>();
         while (group.size() < Party.MAX_SIZE) {
            FakePlayer more = hunter(level, "JoinMore" + crowd.size(), player, all);
            crowd.add(more);
            if (Party.join(more, group) != Party.Result.OK) {
               break;
            }
         }
         Party.answer(a, Party.promptOf(a.getUUID()), true);
         this.check("the party is full when the yes comes: not let in", group.size() == Party.MAX_SIZE && Party.of(x) == null);
         crowd.forEach(Party::leave);

         net.minecraft.world.phys.Vec3 home = x.position();
         Party.request(x, group);
         x.setPos(home.x + Party.JOIN_RANGE * 1.5, home.y, home.z);
         Party.answer(a, Party.promptOf(a.getUUID()), true);
         boolean near = Party.of(x) == group;
         Party.leave(x);
         x.setPos(home);
         Party.request(x, group);
         x.setPos(home.x + Party.JOIN_RANGE * 3.0, home.y, home.z);
         Party.answer(a, Party.promptOf(a.getUUID()), true);
         this.check("a few steps away while waiting is fine, far away is not", near && Party.of(x) == null);
         x.setPos(home);

         Party.request(x, group);
         boolean shown = Party.promptOf(a.getUUID()) != 0;
         Party.readyCheck(a, Party.GENERAL, 0, 0, () -> {
         });
         wait(5);
         this.check("a ready check comes first: the request steps back", shown && group.check != null && Party.promptOf(a.getUUID()) == 0 && group.joins.size() == 1);
         Party.answer(b, Party.promptOf(b.getUUID()), true);
         wait(1);
         int back = Party.promptOf(a.getUUID());
         boolean sent = Party.approve(b, Party.RAID, 0, "minecraft:x", () -> true, by -> {
         });
         int raid = Party.promptOf(a.getUUID());
         this.check("it comes back afterwards, and gives way to a member's raid request", group.check == null && back != 0 && sent && raid != 0 && raid != back && group.request == raid);
         Party.answer(a, raid, false);
         wait(1);
         Party.answer(a, Party.promptOf(a.getUUID()), true);
         this.check("and can still be allowed then", Party.of(x) == group);
         Party.leave(x);

         all.remove(a.getUUID());
         Party.request(x, group);
         boolean standIn = Party.promptOf(b.getUUID()) != 0;
         Party.answer(b, Party.promptOf(b.getUUID()), true);
         this.check("the leader is out of the game: the stand-in answers", standIn && Party.of(x) == group);
         Party.leave(x);
         all.remove(b.getUUID());
         this.check("nobody of the party is in the game: refused with a reason", Party.request(x, group) == Party.Result.NOBODY && group.joins.isEmpty());
         all.put(a.getUUID(), a);
         all.put(b.getUUID(), b);
         Party.request(y, group);
         all.remove(y.getUUID());
         wait(1);
         this.check("the asker leaves the game: the request is gone", group.joins.isEmpty() && Party.promptOf(a.getUUID()) == 0);
      } finally {
         Party.reset();
         Party.lookup = lookupWas;
      }
   }

   /** A camp needs the leader's yes too (owner, 2026-12-26: "leader needs to approve all party activities"). */
   private void partyCamp(ServerLevel level, FakePlayer player, Camps.Site site, int y) {
      java.util.Map<java.util.UUID, net.minecraft.server.level.ServerPlayer> all = new java.util.HashMap<>();
      var lookupWas = Party.lookup;
      Party.lookup = all::get;
      try {
         FakePlayer a = hunter(level, "CampAsh", player, all);
         FakePlayer b = hunter(level, "CampBryn", player, all);
         FakePlayer c = hunter(level, "CampCole", player, all);
         for (FakePlayer hunter : new FakePlayer[] {a, b, c}) {
            hunter.setPos(site.x() + 3.5, y, site.z() + 3.5);
         }
         Party.create(a);
         Party.Group group = Party.of(a);
         Party.join(b, group);
         Party.join(c, group);
         a.setPos(site.x() + 500.5, y, site.z() + 3.5);
         Camps.accept(level, b, site);
         this.check("a member's yes at a camp asks the leader, wherever they are", Party.promptOf(a.getUUID()) != 0 && Party.promptOf(c.getUUID()) == 0 && group.check == null && Camps.FIGHTS.isEmpty());
         Party.answer(a, Party.promptOf(a.getUUID()), false);
         this.check("the leader refuses: no camp", group.check == null && group.request == 0 && Camps.FIGHTS.isEmpty());
         Camps.accept(level, b, site);
         wait(Party.READY_TICKS + 1);
         this.check("no answer about a camp is a no", group.check == null && group.request == 0 && Camps.FIGHTS.isEmpty());
         Camps.accept(level, b, site);
         Camps.FIGHTS.put(site.index(), new Camps.Fight(site));
         Party.answer(a, Party.promptOf(a.getUUID()), true);
         this.check("the camp is being fought over when the yes comes: nothing starts", group.check == null && group.request == 0);
         Camps.FIGHTS.remove(site.index());
         Camps.accept(level, b, site);
         Party.answer(a, Party.promptOf(a.getUUID()), true);
         this.check("the leader agrees: the others get the ready check", group.check != null && Party.promptOf(c.getUUID()) != 0 && Party.promptOf(a.getUUID()) == 0);
         Party.answer(c, Party.promptOf(c.getUUID()), false);
         a.setPos(site.x() + 3.5, y, site.z() + 3.5);
         Camps.accept(level, a, site);
         this.check("the leader's own yes goes straight to the ready check", group.check != null && group.request == 0 && Party.promptOf(b.getUUID()) != 0);
         Party.answer(b, Party.promptOf(b.getUUID()), false);
         all.remove(a.getUUID());
         Camps.accept(level, b, site);
         this.check("the leader is out of the game: the stand-in starts it", group.check != null && group.request == 0 && Party.promptOf(c.getUUID()) != 0);
         Party.answer(c, Party.promptOf(c.getUUID()), false);
      } finally {
         Party.reset();
         Party.lookup = lookupWas;
      }
   }

   /** The raid registry: the list, levels, walking in, the raid's monsters, clearing, the refresh, saving. */
   private void registry(ServerLevel level, FakePlayer player, PlayerData data) {
      RaidRegistry.reset();
      var lookupWas = Party.lookup;
      Party.lookup = id -> id.equals(player.getUUID()) ? player : null;
      this.check("the raid list is read (" + RaidRegistry.listed() + ")", RaidRegistry.listed() > 100);
      RaidRegistry.Def arena = RaidRegistry.def(net.minecraft.resources.ResourceLocation.parse("cataclysm:burning_arena"));
      this.check("a boss seat is grade 5 with a boss", arena != null && arena.grade() == 5 && arena.boss());
      boolean sound = true;
      for (RaidRegistry.Def def : RaidRegistry.all().values()) {
         sound &= def.grade() >= 1 && def.grade() <= Raids.MAX_GRADE && def.family() >= 0 && def.family() <= Families.Family.values().length;
      }
      this.check("every raid has a grade and a known family", sound);
      this.check("a raid's level comes from the land, its grade and its dimension", RaidRegistry.raidLevel(0, 1, false, false) == 1
         && RaidRegistry.raidLevel(0, 5, false, false) == 60 && RaidRegistry.raidLevel(90, 1, false, false) == 90 && RaidRegistry.raidLevel(0, 3, true, false) == 33
         && RaidRegistry.raidLevel(0, 3, false, true) == 40);
      this.check("a boss seat is never below rank A", Rank.of(RaidRegistry.raidLevel(0, 5, false, false)) == Rank.A && Rank.of(RaidRegistry.raidLevel(0, 1, false, false)) == Rank.E);
      this.check("a raid's monsters stay near its level", RaidRegistry.mobLevel(60, Events.Category.MONSTER, 0.0F) == 54
         && RaidRegistry.mobLevel(60, Events.Category.MONSTER, 1.0F) == 66 && Math.abs(RaidRegistry.mobLevel(60, Events.Category.BOSS, 0.5F) - 68) <= 1);
      this.check("no ordinary hit takes more than 60% of a hunter's health", RaidRegistry.cap(50.0F, 20.0F) == 12.0F && RaidRegistry.cap(5.0F, 20.0F) == 5.0F);

      int px = player.blockPosition().getX();
      int py = player.blockPosition().getY();
      int pz = player.blockPosition().getZ();
      var box = new net.minecraft.world.level.levelgen.structure.BoundingBox(px - 8, py - 2, pz - 8, px + 8, py + 6, pz + 8);
      var chunk = new net.minecraft.world.level.ChunkPos(player.blockPosition());
      var cryptId = net.minecraft.resources.ResourceLocation.parse("solo_leveling:test_crypt");
      RaidRegistry.Def cryptDef = new RaidRegistry.Def(2, 1, false);
      RaidRegistry.Instance crypt = RaidRegistry.open(level, cryptId, cryptDef, box, chunk);
      this.check("a raid found for the first time takes its level and is remembered (" + crypt.level() + ")", crypt.level() == 10 && RaidRegistry.remembered() == 1
         && RaidRegistry.open(level, cryptId, cryptDef, box, chunk) == crypt && Raids.state(data) == Raids.NONE);
      data.extra.remove("raid.marked");
      this.check("walking in shows the entrance panel", RaidRegistry.arrive(player, crypt) && Raids.state(data) == Raids.ENTRANCE
         && Raids.info(data).equals(new Raids.Info("solo_leveling:test_crypt", Rank.D.ordinal(), 2, 1, false)) && RaidRegistry.of(player) == crypt);
      this.check("a raid found is marked: its place kept for the map button, remembered for chat", data.num("raid.mark.x") == px && data.num("raid.mark.z") == pz
         && data.extra.getString("raid.mark.dim").equals("minecraft:overworld") && data.extra.getIntArray("raid.marked").length == 1
         && data.extra.getIntArray("raid.marked")[0] == crypt.key.hashCode());
      this.check("the chat line goes out once per raid, the map place every time", !RaidRegistry.mark(player, crypt) && data.extra.getIntArray("raid.marked").length == 1
         && data.num("raid.mark.x") == px);
      int[] many = new int[RaidRegistry.MARKS_KEPT];
      java.util.Arrays.fill(many, 7);
      data.extra.putIntArray("raid.marked", many);
      this.check("a hunter's data keeps the last " + RaidRegistry.MARKS_KEPT + " raids put in chat", RaidRegistry.mark(player, crypt)
         && data.extra.getIntArray("raid.marked").length == RaidRegistry.MARKS_KEPT && data.extra.getIntArray("raid.marked")[0] == crypt.key.hashCode());
      Raids.withdraw(player);
      this.check("walking away forgets the map place", data.extra.getString("raid.mark.dim").isEmpty() && Raids.state(data) == Raids.NONE
         && RaidRegistry.arrive(player, crypt) && data.num("raid.mark.x") == px);
      // the camp test killed a garrison on this spot: its magma cubes and slimes split as they died, and the small ones would count here
      // (taking away a dying one makes it split there and then, so again until none is left)
      for (int i = 0; i < 8; i++) {
         level.getEntitiesOfClass(net.minecraft.world.entity.monster.Slime.class, net.minecraft.world.phys.AABB.of(box).inflate(4)).forEach(net.minecraft.world.entity.Entity::discard);
      }
      java.util.List<Zombie> zombies = new java.util.ArrayList<>();
      for (int i = 0; i < 3; i++) {
         Zombie zombie = EntityType.ZOMBIE.create(level);
         zombie.moveTo(px + 2.5 + i, py, pz + 2.5, 0.0F, 0.0F);
         level.addFreshEntity(zombie);
         zombies.add(zombie);
      }
      var outsider = EntityType.HUSK.create(level);
      outsider.moveTo(px + 40.5, py, pz + 0.5, 0.0F, 0.0F);
      level.addFreshEntity(outsider);
      this.check("a hunter alone walks in", Raids.request(player) && Raids.state(data) == Raids.INSIDE);
      boolean levelled = true;
      for (Zombie zombie : zombies) {
         levelled &= Mobs.level(zombie) >= 9 && Mobs.level(zombie) <= 11;
      }
      this.check("its monsters take the raid's level and are counted (" + data.num("raid.mobs") + " of " + level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class, net.minecraft.world.phys.AABB.of(box)).stream().map(m -> EntityType.getKey(m.getType()).getPath()).toList() + ")", levelled && data.num("raid.mobs") == 3
         && !outsider.getPersistentData().contains("solo_leveling.raid"));
      for (int i = 0; i < 2; i++) {
         RaidRegistry.onKill(player, zombies.get(i), 40L);
         zombies.get(i).discard();
      }
      RaidRegistry.onKill(player, outsider, 40L);
      RaidRegistry.scan(level, crypt);
      this.check("kills inside count for the hunter and the raid, and two do not clear it", data.num("raid.kills") == 2 && crypt.kills() == 2
         && data.extra.getLong("raid.xp") == 80L && Raids.state(data) == Raids.INSIDE && data.num("raid.mobs") == 1);
      crypt.mobs = RaidRegistry.MAX_MOBS;
      this.check("past 50 monsters nothing more spawns", RaidRegistry.full(crypt));
      RaidRegistry.onKill(player, zombies.get(2), 40L);
      zombies.get(2).discard();
      RaidRegistry.scan(level, crypt);
      this.check("with nothing left alive a small raid is cleared", Raids.state(data) == Raids.NONE && Raids.log(data).getFirst().cleared()
         && Raids.log(data).getFirst().id().equals("solo_leveling:test_crypt") && Raids.log(data).getFirst().kills() == 3 && crypt.cleared() && RaidRegistry.of(player) == null);
      RaidRegistry.Instance shut = RaidRegistry.open(level, cryptId, cryptDef, box, chunk);
      this.check("a cleared raid says when it comes back, and cannot be entered", RaidRegistry.arrive(player, shut) && Raids.state(data) == Raids.ENTRANCE
         && Raids.backIn(data) == 48 && !Raids.request(player) && Raids.state(data) == Raids.ENTRANCE);
      this.check("the hours count down", RaidRegistry.hoursLeft(shut, shut.backAt() - 90L * 60_000L) == 2 && RaidRegistry.hoursLeft(shut, shut.backAt() - 1000L) == 1);
      this.check("spawners in a cleared raid are paused, and only there", RaidRegistry.paused(level, player.blockPosition())
         && !RaidRegistry.paused(level, player.blockPosition().offset(100, 0, 0)));
      long real = System.currentTimeMillis();
      RaidRegistry.clock = () -> real + RaidRegistry.REFRESH_MS + 1L;
      RaidRegistry.Instance again = RaidRegistry.open(level, cryptId, cryptDef, box, chunk);
      this.check("after two real days it can be raided again", RaidRegistry.arrive(player, again) && again.kills() == 0 && !again.cleared() && Raids.state(data) == Raids.ENTRANCE
         && Raids.backIn(data) == 0);
      this.check("and its spawners run again", !RaidRegistry.paused(level, player.blockPosition()));
      RaidRegistry.clock = System::currentTimeMillis;
      RaidRegistry.leave(player);
      this.check("walking away takes the panel down", Raids.state(data) == Raids.NONE && RaidRegistry.of(player) == null);

      // dying in a raid: the third death carries the hunter's corpse and gear to the entrance
      RaidRegistry.arrive(player, again);
      Raids.request(player);
      net.minecraft.core.BlockPos door = again.entrance();
      var mine = new net.minecraft.world.entity.item.ItemEntity(level, px + 6.5, py + 1, pz + 6.5, new ItemStack(Items.IRON_SWORD));
      var theirs = new net.minecraft.world.entity.item.ItemEntity(level, px - 5.5, py + 1, pz + 6.5, new ItemStack(Items.IRON_AXE));
      mine.setNoGravity(true);
      theirs.setNoGravity(true);
      level.addFreshEntity(mine);
      level.addFreshEntity(theirs);
      java.util.UUID stranger = java.util.UUID.randomUUID();
      RaidRegistry.mark(mine, player.getUUID());
      RaidRegistry.mark(theirs, stranger);
      net.minecraft.world.phys.Vec3 doorAt = net.minecraft.world.phys.Vec3.atBottomCenterOf(door == null ? player.blockPosition() : door);
      this.check("the entrance is where the first hunter went in", door != null && door.equals(player.blockPosition()));
      this.check("gear dropped in a raid is its owner's alone", RaidRegistry.belongs(mine, player.getUUID()) && !RaidRegistry.belongs(theirs, player.getUUID())
         && RaidRegistry.belongs(theirs, null) && !RaidRegistry.belongs(outsider, null));
      boolean firstDeath = RaidRegistry.died(player, again);
      boolean secondDeath = RaidRegistry.died(player, again);
      this.check("two deaths leave the corpse where it fell", !firstDeath && !secondDeath && again.deaths(player.getUUID()) == 2 && data.num("raid.deaths") == 2
         && mine.position().distanceTo(doorAt) > 3.0);
      boolean thirdDeath = RaidRegistry.died(player, again);
      RaidRegistry.carry(level.getServer());
      this.check("the third death carries the hunter's corpse and gear to the entrance", thirdDeath && again.deaths(player.getUUID()) == 0 && data.num("raid.deaths") == 0
         && mine.position().distanceTo(doorAt) < 1.0 && theirs.position().distanceTo(doorAt) > 3.0);
      RaidRegistry.leave(player);

      // the table of summoned bosses
      var burning = RaidRegistry.def(net.minecraft.resources.ResourceLocation.parse("cataclysm:burning_arena"));
      this.check("the summoned-boss table is read: Ignis is the Burning Arena's boss", burning != null && burning.boss()
         && burning.bosses().contains(net.minecraft.resources.ResourceLocation.parse("cataclysm:ignis")));
      var factory = RaidRegistry.def(net.minecraft.resources.ResourceLocation.parse("cataclysm:ancient_factory"));
      this.check("a raid ends with its named boss, not its lesser ones", factory != null && factory.boss()
         && factory.bosses().contains(net.minecraft.resources.ResourceLocation.parse("cataclysm:the_harbinger"))
         && !factory.bosses().contains(net.minecraft.resources.ResourceLocation.parse("cataclysm:the_prowler")));
      var altarId = net.minecraft.resources.ResourceLocation.parse("solo_leveling:test_altar");
      RaidRegistry.Def altarDef = new RaidRegistry.Def(5, 0, true, java.util.Set.of(net.minecraft.resources.ResourceLocation.parse("minecraft:husk")));
      RaidRegistry.Instance altar = RaidRegistry.open(level, altarId, altarDef, box, chunk);
      var summoned = EntityType.HUSK.create(level);
      summoned.moveTo(px - 3.5, py, pz - 3.5, 0.0F, 0.0F);
      level.addFreshEntity(summoned);
      this.check("a summoned boss counts as its raid's boss; other monsters do not", altar.isBoss(summoned) && !altar.isBoss(zombies.get(0)) && !again.isBoss(summoned));

      // nobody back within a day: every corpse goes to the entrance and the boss heals
      theirs.teleportTo(px - 5.5, py + 1, pz + 6.5);
      summoned.setHealth(summoned.getMaxHealth() / 2.0F);
      altar.saved.entrance = door;
      long now = System.currentTimeMillis();
      altar.saved.lastTry = now - RaidRegistry.DAY_MS - 1L;
      boolean early = RaidRegistry.overdue(level, altar, altar.saved.lastTry + 60_000L);
      boolean late = RaidRegistry.overdue(level, altar, now);
      this.check("a day with nobody back: every corpse goes to the entrance and the boss heals", !early && late && summoned.getHealth() == summoned.getMaxHealth()
         && theirs.position().distanceTo(doorAt) < 1.0);
      summoned.discard();
      mine.discard();
      theirs.discard();

      // leaving the game inside a raid
      RaidRegistry.arrive(player, again);
      Raids.request(player);
      int levelWas = data.level;
      long xpWas = data.xp;
      int pointsWas = data.points;
      int masteryWas = data.num("mastery.sword");
      data.level += 2;
      data.points += Sys.pointsAt(data.level) - Sys.pointsAt(levelWas);
      data.add("mastery.sword", 50);
      data.num("skill.selftest.lvl", 3);
      data.extra.putLong("raid.logout", System.currentTimeMillis() - 60_000L);
      this.check("back within five minutes is a crash: nothing is lost", !RaidRegistry.returned(player) && Raids.state(data) == Raids.INSIDE && data.level == levelWas + 2);
      data.extra.putLong("raid.logout", System.currentTimeMillis() - RaidRegistry.GRACE_MS - 1000L);
      this.check("back later is a logout: the raid's XP and skill progress are taken back and the run ends", RaidRegistry.returned(player) && data.level == levelWas
         && data.xp == xpWas && data.points == pointsWas && data.num("mastery.sword") == masteryWas && !data.extra.contains("skill.selftest.lvl")
         && Raids.state(data) == Raids.NONE && !Raids.log(data).getFirst().cleared() && Raids.log(data).getFirst().xp() == 0L);
      if (masteryWas == 0) {
         data.extra.remove("mastery.sword");
      }
      RaidRegistry.leave(player);

      // distance banding
      this.check("raids are banded by grade: a boss seat only on strong land, a small one anywhere", !RaidRegistry.bandAllows(5, 39) && RaidRegistry.bandAllows(5, 40)
         && RaidRegistry.bandAllows(1, 1) && RaidRegistry.bandAllows(2, 1) && !RaidRegistry.bandAllows(3, 9));
      this.check("bands follow the land's level from Rings: a boss seat near the centre, never far out", RaidRegistry.bandAllows(5, Rings.zoneLevel(2000.0))
         && !RaidRegistry.bandAllows(5, Rings.zoneLevel(20000.0)) && RaidRegistry.bandAllows(1, Rings.zoneLevel(40000.0)));
      this.check("no banding in a world without rings, and strongholds are never banded", !RaidRegistry.refuse(net.minecraft.resources.ResourceLocation.parse("cataclysm:burning_arena"),
         new net.minecraft.world.level.ChunkPos(2000, 0)) && !RaidRegistry.refuse(net.minecraft.resources.ResourceLocation.parse("minecraft:stronghold"), new net.minecraft.world.level.ChunkPos(2000, 0)));

      var seatId = net.minecraft.resources.ResourceLocation.parse("solo_leveling:test_seat");
      RaidRegistry.Def seatDef = new RaidRegistry.Def(5, 0, true);
      RaidRegistry.Instance seat = RaidRegistry.open(level, seatId, seatDef, box, chunk);
      RaidRegistry.arrive(player, seat);
      Raids.request(player);
      seat.saved.kills = 500;
      RaidRegistry.scan(level, seat);
      this.check("kills alone never clear a raid that has a boss", Raids.state(data) == Raids.INSIDE && Raids.info(data).rank() == Rank.A.ordinal()
         && data.num("raid.boss") == Raids.BOSS_ALIVE);
      seat.saved.bossDead = true;
      RaidRegistry.scan(level, seat);
      this.check("the boss's death clears it", Raids.state(data) == Raids.NONE && Raids.log(data).getFirst().cleared() && Raids.log(data).getFirst().boss() == Raids.BOSS_DEAD
         && seat.cleared());
      this.check("and counts as a boss raid of its rank for the rank trials", Raids.bossRaidCleared(data, Rank.A) && !Raids.bossRaidCleared(data, Rank.S));
      net.minecraft.nbt.CompoundTag saved = RaidRegistry.write(new net.minecraft.nbt.CompoundTag());
      RaidRegistry.read(saved);
      RaidRegistry.Instance reread = RaidRegistry.open(level, seatId, seatDef, box, chunk);
      this.check("raids are saved with the world", reread != seat && reread.cleared() && reread.kills() == 500 && reread.level() == 60);
      RaidRegistry.Instance altarBack = RaidRegistry.open(level, altarId, altarDef, box, chunk);
      this.check("with their entrance, bounds and day clock", altarBack != altar && door.equals(altarBack.entrance()) && altarBack.saved.lastTry == altar.saved.lastTry
         && RaidRegistry.paused(level, player.blockPosition()));
      // the real lookup: a mineshaft's start is put in the world, and a hunter stands in it
      var structures = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE);
      var mineshaft = structures.get(net.minecraft.resources.ResourceLocation.parse("minecraft:mineshaft"));
      var shaftChunk = new net.minecraft.world.level.ChunkPos(chunk.x + 12, chunk.z);
      var generator = level.getChunkSource().getGenerator();
      var shaft = mineshaft.generate(level.registryAccess(), generator, generator.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(),
         level.getSeed(), shaftChunk, 0, level, biome -> true);
      this.check("the test mineshaft generates", shaft.isValid());
      if (shaft.isValid()) {
         net.minecraft.core.BlockPos middle = shaft.getBoundingBox().getCenter();
         level.getChunk(shaftChunk.x, shaftChunk.z).setStartForStructure(mineshaft, shaft);
         level.getChunk(middle.getX() >> 4, middle.getZ() >> 4).addReferenceForStructure(mineshaft, shaftChunk.toLong());
         FakePlayer scout = hunter(level, "Scout", player, new java.util.HashMap<>());
         scout.setPos(middle.getX() + 0.5, middle.getY(), middle.getZ() + 0.5);
         RaidRegistry.Instance found = RaidRegistry.find(scout);
         this.check("a hunter standing in a listed structure is at a raid", found != null && found.id.toString().equals("minecraft:mineshaft") && found.def.grade() == 2
            && found.level() == 10 && RaidRegistry.arrive(scout, found) && Raids.state(Sys.data(scout)) == Raids.ENTRANCE);
         scout.setPos(middle.getX() + 0.5, middle.getY(), middle.getZ() + 1000.5);
         RaidRegistry.look(scout);
         this.check("and no longer once they have walked off", RaidRegistry.find(scout) == null && Raids.state(Sys.data(scout)) == Raids.NONE && RaidRegistry.of(scout) == null);
      }
      // the refresh places a structure again: an outpost's start is put in the world (its blocks are not), then refreshed
      var outpostId = net.minecraft.resources.ResourceLocation.parse("minecraft:pillager_outpost");
      var outpost = structures.get(outpostId);
      var postChunk = new net.minecraft.world.level.ChunkPos(chunk.x - 12, chunk.z);
      var post = outpost.generate(level.registryAccess(), generator, generator.getBiomeSource(), level.getChunkSource().randomState(), level.getStructureManager(),
         level.getSeed(), postChunk, 0, level, biome -> true);
      this.check("the test outpost generates", post.isValid());
      if (post.isValid()) {
         level.getChunk(postChunk.x, postChunk.z).setStartForStructure(outpost, post);
         var sb = post.getBoundingBox();
         RaidRegistry.Instance camp = RaidRegistry.open(level, outpostId, new RaidRegistry.Def(2, 0, false), sb, postChunk);
         net.minecraft.core.BlockPos looted = new net.minecraft.core.BlockPos(sb.minX(), sb.maxY(), sb.minZ());
         level.getChunk(looted);
         level.setBlock(looted, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState(), 2);
         boolean chestPlaced = level.getBlockState(looted).is(net.minecraft.world.level.block.Blocks.CHEST);
         // the test world is kept between runs: clear the last run's outpost first, or the count could not go up
         for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(sb.minX(), Math.max(sb.minY(), level.getMinBuildHeight()), sb.minZ(),
            sb.maxX(), Math.min(sb.maxY(), level.getMaxBuildHeight() - 1), sb.maxZ())) {
            var state = level.getBlockState(pos);
            if (state.is(net.minecraft.tags.BlockTags.PLANKS) || state.is(net.minecraft.tags.BlockTags.FENCES) || state.is(net.minecraft.world.level.block.Blocks.RAIL)) {
               level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
         }
         int before = timber(level, sb);
         camp.saved.clearedAt = 1L;
         camp.saved.seenAt = 1L;
         boolean refreshed = RaidRegistry.refresh(level, camp);
         int after = timber(level, sb);
         this.check("the refresh places the structure again (timber " + before + " -> " + after + ")", refreshed && after > before && !camp.cleared());
         this.check("a looted chest is cleared so that the structure can put a full one back", chestPlaced
            && !level.getBlockState(looted).is(net.minecraft.world.level.block.Blocks.CHEST));
      }
      outsider.discard();
      RaidRegistry.reset();
      Party.lookup = lookupWas;
   }

   /** The guide line: six System quests in order, one open at a time, each paid once; the fog's quest folded in. */
   private void guide(ServerLevel level, FakePlayer player, PlayerData data) {
      int levelWas = data.level;
      long xpWas = data.xp;
      int pointsWas = data.points;
      // the XP paid levels the hunter up, which fills skill slots and the like: everything is put back afterwards
      net.minecraft.nbt.CompoundTag extraWas = data.extra.copy();
      float manaWas = data.mana;
      double x0 = player.getX();
      double y0 = player.getY();
      double z0 = player.getZ();
      var inSpireWas = Guide.inSpire;
      boolean[] spire = {false};
      Guide.inSpire = p -> spire[0];
      net.minecraft.world.item.Item box = ModItems.REWARD_BOX.get();
      int boxesWas = player.getInventory().countItem(box);
      try {
         Guide.reset(data);
         data.num("raid.cleared", 0);
         data.level = 10;
         player.setPos(Rings.START_RADIUS + 0.5, y0, 0.5);
         this.check("the line opens on its first step, and pays nothing for it", Guide.check(player) == null && Guide.step(data) == Guide.Step.INWARD
            && data.num("guide.given") == 1 && player.getInventory().countItem(box) == boxesWas && !Mistward.questGiven(data));
         this.check("on the outer ring the first step waits", Guide.check(player) == null && Guide.step(data) == Guide.Step.INWARD
            && Guide.progress(data, Guide.Step.INWARD, Rings.START_RADIUS) == 0.0F);
         player.setPos(14000.5, y0, 0.5);
         this.check("where the land's level rises the first step is done, with a Reward Box, and the next opens", Guide.check(player) == Guide.Step.INWARD
            && Guide.step(data) == Guide.Step.RAID && player.getInventory().countItem(box) == boxesWas + 1);
         this.check("a step pays a quarter of a level's XP (" + Guide.rewardXp(40) + ")", Guide.rewardXp(40) == Math.max(50L, Sys.rewardBasis(40) / 4));
         data.level = Mistward.LEVEL;
         this.check("one step at a time: level 85 waits while no raid is cleared", Guide.check(player) == null && Guide.step(data) == Guide.Step.RAID
            && !Mistward.questGiven(data));
         data.num("raid.cleared", 1);
         this.check("a cleared raid finishes the second step and opens the fog's level", Guide.check(player) == Guide.Step.RAID && Guide.step(data) == Guide.Step.LEVEL
            && Mistward.questGiven(data));
         this.check("a step already met when it opens is done on the next check", Guide.check(player) == Guide.Step.LEVEL && Guide.step(data) == Guide.Step.FOG);
         player.setPos(Rings.FOG_RADIUS + 5.5, y0, 0.5);
         this.check("in the fog wall itself the fog step waits", Guide.check(player) == null && Guide.step(data) == Guide.Step.FOG);
         player.setPos(Guide.PAST_FOG - 5.5, y0, 0.5);
         this.check("through the wall the fog step is done", Guide.check(player) == Guide.Step.FOG && Guide.step(data) == Guide.Step.CAMP);
         this.check("no camp secured, no camp step", Guide.check(player) == null && Guide.step(data) == Guide.Step.CAMP);
         Guide.campSecured(player);
         this.check("a camp secured with the hunter in the fight counts", data.num("guide.camps") == 1 && Guide.check(player) == Guide.Step.CAMP
            && Guide.step(data) == Guide.Step.SPIRE);
         this.check("outside the Spire the last step waits", Guide.check(player) == null && Guide.step(data) == Guide.Step.SPIRE);
         spire[0] = true;
         this.check("inside the Spire the line is done: six boxes in all, and nothing more", Guide.check(player) == Guide.Step.SPIRE && Guide.step(data) == null
            && data.num("guide.step") == Guide.DONE && Guide.check(player) == null && player.getInventory().countItem(box) == boxesWas + 6);
         Guide.reset(data);
         data.level = 120;
         data.num("raid.cleared", 3);
         data.num("guide.camps", 2);
         player.setPos(100.5, y0, 0.5);
         Guide.check(player);
         int steps = 0;
         while (Guide.check(player) != null && steps < 10) {
            steps++;
         }
         this.check("a hunter who is already further along is walked through the line one step a check (" + steps + ")", steps == 6 && Guide.step(data) == null);
      } finally {
         Guide.inSpire = inSpireWas;
         player.setPos(x0, y0, z0);
         player.getInventory().clearOrCountMatchingItems(s -> s.is(box), player.getInventory().countItem(box) - boxesWas, player.inventoryMenu.getCraftSlots());
         data.extra = extraWas;
         data.mana = manaWas;
         data.level = levelWas;
         data.xp = xpWas;
         data.points = pointsWas;
      }
   }

   /** The boss ladder: what it lists, and what counts as beating a boss. */
   private void bosses(ServerLevel level, FakePlayer player, PlayerData data) {
      java.util.List<Bosses.Entry> list = Bosses.list();
      boolean sorted = true;
      boolean dragon = false;
      for (int i = 0; i < list.size(); i++) {
         sorted &= i == 0 || list.get(i - 1).health() <= list.get(i).health();
         dragon |= list.get(i).id().equals("minecraft:ender_dragon") && list.get(i).health() == 200;
      }
      this.check("the ladder lists the installed bosses, weakest first (" + list.size() + ")", list.size() >= 4 && sorted && dragon);
      data.extra.remove("bosses");
      var warden = EntityType.WARDEN.create(level);
      var zombie = EntityType.ZOMBIE.create(level);
      Bosses.onKill(player, warden, java.util.List.of());
      Bosses.onKill(player, warden, java.util.List.of(player.getUUID()));
      Bosses.onKill(player, zombie, java.util.List.of());
      this.check("a beaten boss is counted each time, an ordinary monster never", Bosses.kills(data, "minecraft:warden") == 2 && Bosses.beaten(data) == 1
         && Bosses.kills(data, "minecraft:zombie") == 0);
      data.extra.remove("bosses");
   }

   /** Parties: open joining, the size limit, the XP split, ready checks, summons, leaving mid-fight, saving. */
   private void party(ServerLevel level, FakePlayer player, PlayerData data) {
      Party.reset();
      java.util.Map<java.util.UUID, net.minecraft.server.level.ServerPlayer> all = new java.util.HashMap<>();
      var lookupWas = Party.lookup;
      Party.lookup = all::get;
      var moverWas = Party.mover;
      Party.mover = (hunter, world, x, y, z) -> hunter.setPos(x, y, z);
      FakePlayer a = hunter(level, "Ash", player, all);
      FakePlayer b = hunter(level, "Bryn", player, all);
      FakePlayer c = hunter(level, "Cole", player, all);
      FakePlayer d = hunter(level, "Dara", player, all);
      FakePlayer e = hunter(level, "Eli", player, all);

      // ---- making and joining
      this.check("a hunter makes a party and leads it", Party.create(a) == Party.Result.OK && Party.of(a) != null && Party.of(a).leader.equals(a.getUUID()));
      this.check("not a second one", Party.create(a) == Party.Result.IN_PARTY);
      Party.Group group = Party.of(a);
      b.setPos(a.getX() + 200.0, a.getY(), a.getZ());
      this.check("too far away to join", Party.join(b, group) == Party.Result.TOO_FAR && Party.of(b) == null);
      b.setPos(a.getX() + 2.0, a.getY(), a.getZ());
      this.check("anyone nearby may join", Party.join(b, group) == Party.Result.OK && Party.sameParty(a, b));
      this.check("four at most", Party.join(c, group) == Party.Result.OK && Party.join(d, group) == Party.Result.OK && group.size() == Party.MAX_SIZE
         && Party.join(e, group) == Party.Result.FULL);
      this.check("the page hears of a full party nearby", Party.state(e, true).near().size() == 1 && Party.state(e, true).near().getFirst().open() == 0
         && Party.state(a, false).members().size() == 4 && Party.state(a, false).members().getFirst().is(Net.PartyState.LEADER));

      // ---- XP: even inside a party, by damage between parties
      for (FakePlayer hunter : new FakePlayer[] {a, b, c, d, e}) {
         Sys.data(hunter).level = 50;
         Sys.data(hunter).xp = 0L;
      }
      Zombie prey = EntityType.ZOMBIE.create(level);
      prey.setPos(a.getX(), a.getY(), a.getZ());
      Party.credit(prey, a, 20.0F);
      Party.shareKill(a, prey, 400L);
      this.check("a party's kill is split evenly (" + Sys.data(a).xp + ")", Sys.data(a).xp == 100L && Sys.data(b).xp == 100L && Sys.data(c).xp == 100L && Sys.data(d).xp == 100L);
      Party.credit(prey, a, 20.0F);
      Party.credit(prey, b, 10.0F);
      Party.credit(prey, e, 10.0F);
      Party.shareKill(b, prey, 400L);
      this.check("between parties it follows the damage dealt (" + Sys.data(e).xp + ", " + Sys.data(a).xp + ")", Sys.data(e).xp == 100L && Sys.data(a).xp == 175L && Sys.data(d).xp == 175L);
      d.setPos(a.getX() + 300.0, a.getY(), a.getZ());
      Party.credit(prey, a, 5.0F);
      Party.shareKill(a, prey, 300L);
      this.check("a member far from the kill has no share", Sys.data(a).xp == 275L && Sys.data(d).xp == 175L);
      d.setPos(a.getX() + 2.0, a.getY(), a.getZ());
      Party.shareKill(e, prey, 60L);
      this.check("a lone hunter's kill is all theirs", Sys.data(e).xp == 160L && Sys.data(a).xp == 275L);

      // ---- ready check
      boolean[] went = {false};
      this.check("a lone hunter needs no check", Party.readyCheck(e, Party.GENERAL, 0, 0, () -> went[0] = true) && went[0]);
      went[0] = false;
      this.check("a party is asked first", Party.readyCheck(a, Party.RAID, 0, 0, () -> went[0] = true) && !went[0] && Party.readyState(group, b.getUUID()) == Party.WAITING
         && Party.readyState(group, a.getUUID()) == Party.YES && Party.promptOf(b.getUUID()) != 0);
      this.check("one check at a time", !Party.readyCheck(b, Party.RAID, 0, 0, () -> went[0] = true));
      this.check("nobody answers for another", !Party.answer(c, Party.promptOf(b.getUUID()), true));
      Party.answer(b, Party.promptOf(b.getUUID()), true);
      Party.answer(c, Party.promptOf(c.getUUID()), true);
      this.check("not until everyone is ready", !went[0] && Party.readyState(group, b.getUUID()) == Party.YES);
      Party.answer(d, Party.promptOf(d.getUUID()), true);
      this.check("everyone ready: it starts", went[0] && Party.readyState(group, b.getUUID()) == 0);
      went[0] = false;
      Party.readyCheck(a, Party.CAMP, 0, 0, () -> went[0] = true);
      Party.answer(b, Party.promptOf(b.getUUID()), false);
      this.check("one no ends the check", !went[0] && Party.readyState(group, c.getUUID()) == 0 && Party.promptOf(c.getUUID()) == 0);
      Party.readyCheck(a, Party.FLOOR, 7, 0, () -> went[0] = true);
      Party.answer(b, Party.promptOf(b.getUUID()), true);
      for (int i = 0; i <= Party.READY_TICKS; i++) {
         Party.onTick(null);
      }
      this.check("no answer in time counts as no", !went[0] && Party.readyState(group, c.getUUID()) == 0 && Party.promptOf(c.getUUID()) == 0);
      boolean[] off = {false};
      Party.readyCheck(d, Party.FLOOR, 7, 0, () -> went[0] = true, () -> off[0] = true);
      Party.answer(b, Party.promptOf(b.getUUID()), true);
      Party.leave(d);
      this.check("whoever started the check leaves: it is off and nobody is asked any more", !went[0] && off[0] && group.check == null && Party.promptOf(c.getUUID()) == 0
         && Party.promptOf(a.getUUID()) == 0 && group.size() == 3 && Party.join(d, group) == Party.Result.OK);

      // ---- summon
      Party.crown = true;
      a.setPos(100.0, a.getY(), 100.0);
      b.setPos(120.0, a.getY(), 100.0);
      c.setPos(4000.0, a.getY(), 100.0);
      d.setPos(140.0, a.getY(), 100.0);
      this.check("a summon asks the others, but not across the Hollow Crown's edge", Party.summon(a, Party.RAID, 0, 0) == 2 && Party.promptOf(c.getUUID()) == 0);
      Party.answer(b, Party.promptOf(b.getUUID()), true);
      Party.answer(d, Party.promptOf(d.getUUID()), false);
      this.check("yes brings the hunter, no leaves them", Math.abs(b.getX() - 100.0) < 0.01 && Math.abs(d.getX() - 140.0) < 0.01 && Sys.data(b).num("summon.set") == 1);
      this.check("afterwards they are sent back", Party.sendBack(b) && Math.abs(b.getX() - 120.0) < 0.01 && !Party.sendBack(b) && !Party.sendBack(d));
      Party.crown = false;
      for (FakePlayer hunter : new FakePlayer[] {a, b, c, d, e}) {
         hunter.setPos(player.getX() + 2.0, player.getY(), player.getZ());
      }

      // ---- leaving, kicking, leading
      this.check("only the leader removes a member", Party.kick(b, c.getUUID()) == Party.Result.NOT_LEADER && Party.kick(a, c.getUUID()) == Party.Result.OK && Party.of(c) == null
         && group.size() == 3);
      Party.engage(group);
      this.check("nobody joins in the middle of a fight", Party.join(c, group) == Party.Result.FIGHTING && Party.kick(a, d.getUUID()) == Party.Result.FIGHTING);
      double leftAt = d.getX();
      this.check("leaving mid-fight: a spectator, where they stood", Party.leave(d) == Party.Result.OK && Party.of(d) == null && d.isSpectator() && Party.spectating(d)
         && d.getX() == leftAt && Party.create(d) == Party.Result.FIGHTING);
      Party.release(group);
      this.check("when the fight ends they are on their feet again", Party.restore(d) && !d.isSpectator() && !Party.spectating(d) && !Party.restore(d));
      this.check("the lead passes on when the leader leaves", Party.leave(a) == Party.Result.OK && group.leader.equals(b.getUUID()) && group.size() == 1 && !a.isSpectator());

      // ---- saved with the world
      Party.join(c, group);
      var saved = new Party.Store().save(new net.minecraft.nbt.CompoundTag(), level.registryAccess());
      Party.read(saved);
      Party.Group loaded = Party.of(b);
      this.check("parties survive a restart", loaded != null && loaded != group && loaded.leader.equals(b.getUUID()) && loaded.size() == 2 && Party.of(c) == loaded
         && loaded.names.get(c.getUUID()).equals("Cole") && Party.of(a) == null);
      Party.leave(b);
      Party.leave(c);
      this.check("an empty party is gone", Party.byId(loaded.id) == null && Party.state(e, true).near().isEmpty());

      Party.reset();
      Party.lookup = lookupWas;
      Party.mover = moverWas;
   }

   /** What a cleared road pays; who is paid for it is Hollow Crown's own check (ValeCheck). */
   private void valleyRoads(FakePlayer player) {
      net.minecraft.world.item.Item box = ModItems.REWARD_BOX.get();
      int before = player.getInventory().countItem(box);
      ValleyRoads.cleared(player, 2);
      this.check("a cleared road pays one Reward Box, and its message names the road", player.getInventory().countItem(box) == before + 1 && ValleyRoads.key(2).equals("road.hollow_crown.physic"));
      player.getInventory().clearOrCountMatchingItems(s -> s.is(box), 1, player.inventoryMenu.getCraftSlots());
      this.check("a road pays less than a first floor does, box for box and nothing besides", ValleyRoads.BOXES <= CitadelSpoils.FLOOR_1.boxes() && CitadelSpoils.FLOOR_1.stacks() > 0);
   }

   /**
    * The Hollow Crown's camps, on made-up sites (Hollow Crown is not loaded here): the question on approach, the
    * garrison, fleeing, clearing, the secured camp, travel rules, respawn choices, protection, saving.
    */
   private void camps(ServerLevel level, FakePlayer player) {
      Party.reset();
      Camps.reset();
      var sitesWas = Camps.sites;
      var playersWas = Camps.players;
      var moverWas = Camps.mover;
      var placesWas = Camps.placesOf;
      int reachWas = Wards.palaceReach;
      double px = player.getX(), py = player.getY(), pz = player.getZ();
      java.util.List<net.minecraft.server.level.ServerPlayer> here = new java.util.ArrayList<>();
      here.add(player);
      Camps.players = l -> here;
      Camps.mover = (hunter, world, x, y, z, yaw) -> hunter.setPos(x, y, z);
      Wards.palaceReach = 0;
      for (int cx = -1; cx <= 1; cx++) {
         for (int cz = -1; cz <= 1; cz++) {
            level.setChunkForced(cx, cz, true);
         }
      }
      int gy = Spire.surface(level, 8, 8) - 1;
      // what earlier checks left standing here may reach over the camp's fire: free air above its ground
      for (net.minecraft.core.BlockPos at : net.minecraft.core.BlockPos.betweenClosed(2, gy + 1, 2, 14, gy + 8, 14)) {
         level.setBlock(at, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
      }
      // the camp fought over stands in the middle; the others are along one route, outermost first, and one between entrances
      Camps.Site gate = new Camps.Site(0, "test-gate", 8, gy, 8, false, 0);
      Camps.Site edge = new Camps.Site(1, "test-edge", 900, Spire.surface(level, 900, 8) - 1, 8, true, 0);
      Camps.Site foot = new Camps.Site(2, "test-foot", 600, Spire.surface(level, 600, 8) - 1, 8, false, 0);
      Camps.Site mouth = new Camps.Site(3, "test-mouth", 300, Spire.surface(level, 300, 8) - 1, 8, false, 0);
      Camps.Site between = new Camps.Site(4, "test-frost-edge", 8, Spire.surface(level, 8, 900) - 1, 900, true, -1);
      Camps.sites = java.util.List.of(gate, edge, foot, mouth, between);
      Camps.Store store = Camps.store(level);
      store.camps.clear();
      store.placed.clear();
      try {
         this.check("garrisons grow inward: 8 at the edge, 20 at a gate", Camps.garrison("pass-edge") == 8 && Camps.garrison("pass-foot") == 12
            && Camps.garrison("ember-mouth") == 18
            && Camps.garrison("frost-gate") == 20 && Camps.garrison("ember-frost-edge") == 8);
         net.minecraft.util.RandomSource random = level.getRandom();
         this.check("Frost camps lean to the frost family", Camps.themed(1) == Families.Family.FROST && Camps.themed(2) == Families.Family.FLAME && Camps.themed(-1) == null
            && (Families.pool(Families.Family.FROST).isEmpty() || Camps.pickFamily(1, 0.0F, random) == Families.Family.FROST) && Camps.pickFamily(1, 0.99F, random) != null);
         java.util.List<EntityType<?>> undead = new java.util.ArrayList<>(Families.pool(Families.Family.UNDEAD));
         undead.sort(java.util.Comparator.comparingDouble(Camps::baseHealth).reversed());
         EntityType<?> eliteType = Camps.pickElite(Families.Family.UNDEAD, random);
         this.check("the elite is one of the strongest of its family (" + EntityType.getKey(eliteType) + ")",
            undead.isEmpty() || undead.indexOf(eliteType) >= 0 && undead.indexOf(eliteType) < Math.max(1, undead.size() / 3));
         int packed = Camps.pack(Families.Family.FROST, 97, 20);
         this.check("the question carries family, land level and garrison", Camps.packedFamily(packed) == Families.Family.FROST.ordinal() + 1
            && Camps.packedLand(packed) == 97 && Camps.packedGarrison(packed) == 20);

         // ---- the question on approach
         for (int cx = -2; cx <= 2; cx++) {
            for (int cz = -2; cz <= 2; cz++) {
               level.getChunk(cx, cz); // the System asks only once the camp's land is loaded
            }
         }
         this.partyCamp(level, player, gate, gy + 1);
         player.setPos(8.5, gy + 1, 30.5);
         Camps.tick(level);
         int asked = Party.promptOf(player.getUUID());
         Families.Family family = Camps.family(level, gate);
         EntityType<?> elite = Camps.eliteType(level, gate);
         this.check("coming within 48 blocks of a held camp, the System asks (" + (family == null ? "none" : family.id()) + ", " + EntityType.getKey(elite) + ")",
            asked != 0 && store.camp(0).contains("f") && Camps.FIGHTS.isEmpty());
         Party.answer(player, asked, false);
         Camps.tick(level);
         this.check("declining is free, and is not asked again while there", Party.promptOf(player.getUUID()) == 0 && Camps.FIGHTS.isEmpty());
         player.setPos(8.5, gy + 1, 200.5);
         Camps.tick(level);
         player.setPos(8.5, gy + 1, 30.5);
         Camps.tick(level);
         asked = Party.promptOf(player.getUUID());
         this.check("the question returns on the next approach", asked != 0);

         // ---- the fight
         Party.answer(player, asked, true);
         Camps.Fight fight = Camps.FIGHTS.get(0);
         this.check("yes raises the elite with its garrison of 20", fight != null && fight.total == 21 && fight.elite != null);
         boolean sameFamily = true;
         net.minecraft.world.entity.Entity eliteMob = fight == null ? null : level.getEntity(fight.elite);
         if (fight != null) {
            for (java.util.UUID id : fight.mobs) {
               net.minecraft.world.entity.Entity mob = level.getEntity(id);
               if (mob != null && !id.equals(fight.elite) && family != null && Families.of(mob) != family) {
                  sameFamily = false;
               }
            }
         }
         this.check("the garrison is drawn from the camp's one family", sameFamily);
         this.check("the elite is named, stronger, above the land's level", eliteMob instanceof net.minecraft.world.entity.Mob m && m.hasCustomName()
            && Mobs.level(m) == Camps.landLevel(gate) + Camps.ELITE_LEVELS && m.getType() == elite);
         Camps.tick(level);
         this.check("the tracker shows the garrison left", Sys.data(player).num("camp.hud") == 1 && Sys.data(player).num("camp.left") == 21);
         // a garrison monster with no fight to belong to is turned away
         Zombie stray = EntityType.ZOMBIE.create(level);
         stray.setPos(8.5, gy + 1, 8.5);
         stray.getPersistentData().putInt(Camps.TAG, 4);
         this.check("a garrison monster from a fight that is over does not come back", !level.addFreshEntity(stray));

         // ---- fleeing
         player.setPos(8.5, gy + 1, 200.5);
         for (int i = 0; i <= Camps.FLEE_SECONDS; i++) {
            Camps.tick(level);
         }
         boolean gone = true;
         if (fight != null) {
            for (java.util.UUID id : fight.mobs) {
               net.minecraft.world.entity.Entity mob = level.getEntity(id);
               gone &= mob == null || mob.isRemoved();
            }
         }
         this.check("everyone leaving resets the fight, with the same elite and family", Camps.FIGHTS.isEmpty() && gone && !Camps.secured(level, gate)
            && Camps.family(level, gate) == family && Camps.eliteType(level, gate) == elite && Sys.data(player).num("camp.hud") == 0);

         // ---- clearing
         player.setPos(8.5, gy + 1, 30.5);
         Camps.tick(level);
         Party.answer(player, Party.promptOf(player.getUUID()), true);
         fight = Camps.FIGHTS.get(0);
         if (fight != null) {
            for (java.util.UUID id : fight.mobs) {
               net.minecraft.world.entity.Entity mob = level.getEntity(id);
               if (mob instanceof net.minecraft.world.entity.LivingEntity living) {
                  living.kill();
               }
            }
         }
         Camps.tick(level);
         LOG.info("[sololeveling selftest] camp after the kill: fights={} secured={} fire={} hud={}", Camps.FIGHTS.size(), Camps.secured(level, gate),
            level.getBlockState(new net.minecraft.core.BlockPos(10, gy + 1, 8)), Sys.data(player).num("camp.hud"));
         if (fight != null && !Camps.FIGHTS.isEmpty()) { // what is still standing, for the log
            for (java.util.UUID id : fight.mobs) {
               net.minecraft.world.entity.Entity mob = level.getEntity(id);
               if (mob != null && !mob.isRemoved()) {
                  LOG.info("[sololeveling selftest] camp mob still standing: {} alive={} health={}", mob.getType(), mob.isAlive(),
                     mob instanceof net.minecraft.world.entity.LivingEntity l ? l.getHealth() : -1);
               }
            }
         }
         this.check("everything killed: the camp is secured and its fire lit", Camps.FIGHTS.isEmpty() && Camps.secured(level, gate)
            && level.getBlockState(new net.minecraft.core.BlockPos(10, gy + 1, 8)).is(net.minecraft.world.level.block.Blocks.CAMPFIRE) && Sys.data(player).num("camp.hud") == 0);
         player.setPos(8.5, gy + 1, 200.5);
         Camps.tick(level);
         player.setPos(8.5, gy + 1, 30.5);
         Camps.tick(level);
         this.check("a secured camp asks nothing again", Party.promptOf(player.getUUID()) == 0 && Camps.FIGHTS.isEmpty());
         Zombie walker = EntityType.ZOMBIE.create(level);
         walker.setPos(8.5, gy + 1, 12.5);
         level.addFreshEntity(walker);
         Camps.turnAway(level, gate);
         this.check("monsters are put out of a secured camp", gate.distanceTo(walker.getX(), walker.getZ()) > Camps.RADIUS);
         walker.discard();

         // ---- protection
         net.minecraft.core.BlockPos post = new net.minecraft.core.BlockPos(8, gy + 2, 8);
         net.minecraft.core.BlockPos table = new net.minecraft.core.BlockPos(13, gy + 1, 8);
         this.check("a held camp can be dug and built on", Wards.mayBreak(level, new net.minecraft.core.BlockPos(300, mouth.y(), 8), player)
            && Wards.mayPlace(level, new net.minecraft.core.BlockPos(301, mouth.y() + 1, 8), player));
         this.check("a camp's post stays, and only players place there", !Wards.mayBreak(level, post, player) && !Wards.mayPlace(level, table, null));
         boolean mayPlace = Wards.mayPlace(level, table, player);
         Wards.remember(level, table);
         boolean mayBreakOwn = Wards.mayBreak(level, table, player);
         Wards.forget(level, table);
         this.check("in a secured camp a player may place their own blocks and break them again", mayPlace && mayBreakOwn && Wards.mayBreak(level, table, player));
         this.check("outside the camps nothing is stopped", Wards.mayBreak(level, new net.minecraft.core.BlockPos(100, gy, 100), player)
            && Wards.mayPlace(level, new net.minecraft.core.BlockPos(100, gy + 1, 100), null));
         java.util.List<net.minecraft.core.BlockPos> blast = new java.util.ArrayList<>(java.util.List.of(post, new net.minecraft.core.BlockPos(100, gy, 100)));
         blast.removeIf(pos -> Wards.guarded(level, pos));
         this.check("an explosion leaves a camp whole", blast.size() == 1 && blast.getFirst().getX() == 100);
         Wards.palaceReach = 322;
         this.check("players may dig and build at the palace, nobody else", Wards.mayBreak(level, new net.minecraft.core.BlockPos(150, gy, 60), player)
            && !Wards.mayPlace(level, new net.minecraft.core.BlockPos(0, gy + 1, 321), null) && Wards.mayPlace(level, new net.minecraft.core.BlockPos(0, gy + 1, 321), player) && Wards.mayBreak(level, new net.minecraft.core.BlockPos(0, gy, 340), player));
         Wards.palaceReach = 0;

         // ---- travel
         Camps.setSecured(level, edge, true);
         this.check("from a camp: the next held camp in along the route, arriving into the fight", (Camps.flags(store, edge, foot, false) & (Camps.F_CHOOSE | Camps.F_HOSTILE))
            == (Camps.F_CHOOSE | Camps.F_HOSTILE) && (Camps.flags(store, edge, mouth, false) & Camps.F_CHOOSE) == 0);
         this.check("a held edge camp only once the fog has lifted", (Camps.flags(store, edge, between, false) & Camps.F_CHOOSE) == 0
            && (Camps.flags(store, edge, between, true) & Camps.F_HOSTILE) != 0);
         Camps.setSecured(level, foot, true);
         this.check("every secured camp, and the next held one beyond", (Camps.flags(store, edge, foot, false) & (Camps.F_CHOOSE | Camps.F_HOSTILE)) == Camps.F_CHOOSE
            && (Camps.flags(store, edge, mouth, false) & Camps.F_HOSTILE) != 0 && (Camps.flags(store, edge, gate, false) & Camps.F_CHOOSE) != 0);
         player.setPos(900.5, edge.y() + 1, 10.5);
         // (a fake player cannot ride, so the mount that travels along is not checked here)
         this.check("travel between secured camps", Camps.travel(player, foot.index()) && Math.abs(player.getX() - 602.5) < 0.01);
         boolean atFoot = Camps.at(player) == foot;
         boolean onward = Camps.travel(player, mouth.index());
         this.check("and on to the next held camp, at its safe radius", atFoot && onward
            && Math.abs(mouth.distanceTo(player.getX(), player.getZ()) - Camps.RADIUS - 4) < 1.0);
         this.check("no travel from a camp that is not secured", !Camps.travel(player, gate.index()));
         player.setPos(8.5, gy + 1, 9.5);
         this.check("an inner camp that is held and not next is closed", !Camps.travel(player, mouth.index()) && Camps.travel(player, edge.index()));

         // ---- death
         java.util.List<Camps.Site> options = Camps.respawnOptions(store, true, false, 620.0, 8.0);
         this.check("rising: the nearest secured camp first, then the others", options.size() == 3 && options.getFirst() == foot && !options.contains(mouth));
         this.check("from outside the region only edge camps, once the fog has lifted", Camps.respawnOptions(store, false, false, 620.0, 8.0).isEmpty()
            && Camps.respawnOptions(store, false, true, 620.0, 8.0).equals(java.util.List.of(edge)));
         player.setPos(620.5, foot.y() + 1, 8.5);
         this.check("a hunter outside the fog with no skill is offered no camp", Camps.offer(player).isEmpty());
         Party.crown = true;
         this.check("inside the region the camps are offered", Camps.offer(player).size() == 3 && Sys.data(player).extra.getIntArray("camp.offered").length == 3);
         Party.crown = false;
         float health = player.getHealth();
         this.check("the living choose nothing", !Camps.choose(player, foot.index()));
         player.setHealth(0.0F);
         boolean chose = Camps.choose(player, foot.index());
         boolean refused = !Camps.choose(player, mouth.index());
         player.setHealth(health);
         this.check("a fallen hunter may choose only what was offered", chose && refused && Sys.data(player).num("camp.respawn") == foot.index() + 1);
         player.setPos(0.5, gy + 1, 0.5);
         this.check("and rises there", Camps.afterRespawn(player) && Math.abs(player.getX() - 602.5) < 0.01 && Sys.data(player).num("camp.respawn") == 0);

         // ---- saved with the world
         Wards.remember(level, table);
         Camps.Store loaded = Camps.Store.load(store.save(new net.minecraft.nbt.CompoundTag(), level.registryAccess()));
         this.check("secured camps, rolls and players' blocks survive a restart", Camps.secured(loaded, gate) && Camps.secured(loaded, foot) && !Camps.secured(loaded, mouth)
            && loaded.camp(gate.index()).getInt("f") == store.camp(gate.index()).getInt("f") && loaded.placed.get(gate.index()).contains(table.asLong()));

         // ---- a world saved with 28 camps, by number: 3 was pass-foot, 5 pass-mouth, 2 pass-waste, 7 frost-edge
         net.minecraft.nbt.CompoundTag before = new net.minecraft.nbt.CompoundTag();
         for (int old : new int[] {2, 3, 7}) {
            net.minecraft.nbt.CompoundTag c = new net.minecraft.nbt.CompoundTag();
            c.putBoolean("s", true);
            c.putLongArray("placed", new long[] {old});
            before.put(Integer.toString(old), c);
         }
         before.put("5", new net.minecraft.nbt.CompoundTag());
         before.put("99", new net.minecraft.nbt.CompoundTag());
         Camps.sites = java.util.List.of(new Camps.Site(0, "pass-edge", 0, 64, 0, true, 0), new Camps.Site(1, "pass-frost-edge", 0, 64, 0, true, -1),
            new Camps.Site(2, "pass-foot", 0, 64, 0, false, 0), new Camps.Site(3, "pass-mouth", 0, 64, 0, false, 0), new Camps.Site(4, "pass-gate", 0, 64, 0, false, 0),
            new Camps.Site(5, "frost-edge", 0, 64, 0, true, 1));
         loaded = Camps.Store.load(before);
         boolean right = true;
         for (Camps.Site site : Camps.sites) {
            boolean was = site.name().equals("pass-foot") || site.name().equals("frost-edge");
            right &= Camps.secured(loaded, site) == was && loaded.placed.containsKey(site.index()) == was;
         }
         this.check("a world saved with 28 camps gives each camp its own state, and none of a camp that is gone", right && loaded.placed.get(2).contains(3L));
         net.minecraft.nbt.CompoundTag again = loaded.save(new net.minecraft.nbt.CompoundTag(), level.registryAccess());
         this.check("and is saved by name from then on", again.getCompound("pass-foot").getBoolean("s") && again.getCompound("pass-waste").getBoolean("s")
            && again.getAllKeys().stream().noneMatch(key -> Character.isDigit(key.charAt(0))));
         Camps.sites = java.util.List.of();
         loaded = Camps.Store.load(Camps.Store.load(before).save(new net.minecraft.nbt.CompoundTag(), level.registryAccess()));
         this.check("without Hollow Crown nothing of the camps is lost", loaded.unknown.get("pass-foot").getBoolean("s") && loaded.unknown.get("pass-foot").getLongArray("placed").length == 1);
         Camps.sites = java.util.List.of(gate, edge, foot, mouth, between);

         // ---- the guards' own places
         Zombie guard = EntityType.ZOMBIE.create(level);
         double[] ringed = Camps.stand(level, gate, guard, 1);
         this.check("a camp that names no places keeps its rings", java.util.Arrays.equals(Camps.spot(gate, 1), Camps.ring(gate, 1)));
         Camps.reset();
         // open ground for the elite and one guard: the land differs from run to run, and what stands on it may take either place
         java.util.List<double[]> clear = new java.util.ArrayList<>();
         // on steep or wooded land there may be none: then two places are levelled (three checks failed on such land, 2026-12-26)
         for (int[] at : new int[][] {{14, 2}, {11, 2}}) {
            for (int y = Math.max(gy, Spire.surface(level, at[0], at[1])) + 24; y > gy; y--) {
               level.setBlock(new net.minecraft.core.BlockPos(at[0], y, at[1]), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
            }
            level.setBlock(new net.minecraft.core.BlockPos(at[0], gy, at[1]), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
         }
         for (int x = 14; x > 1 && clear.size() < 2; x -= 3) {
            for (int z = 2; z < 15; z++) {
               if (Spire.surface(level, x, z) == gy + 1) {
                  clear.add(new double[] {x + 0.5, z + 0.5});
                  break;
               }
            }
         }
         this.check("the test camp has open ground for its elite and a guard", clear.size() == 2);
         double[] eliteAt = clear.size() == 2 ? clear.get(0) : new double[] {12.5, 5.5};
         double[] guardAt = clear.size() == 2 ? clear.get(1) : new double[] {3.5, 12.5};
         Camps.placesOf = index -> index == 0 ? new double[][] {eliteAt, guardAt} : index == 1 ? new double[][] {{0, 0}} : null;
         double[] first = Camps.stand(level, gate, guard, 0), second = Camps.stand(level, gate, guard, 1);
         this.check("the elite and the guards rise at the camp's own places, the rest on the rings", first[0] == eliteAt[0] && first[2] == eliteAt[1] && second[0] == guardAt[0] && second[2] == guardAt[1]
            && java.util.Arrays.equals(Camps.spot(gate, 2), Camps.ring(gate, 2)));
         this.check("places outside the camp are not used", java.util.Arrays.equals(Camps.spot(edge, 0), Camps.ring(edge, 0)));
         net.minecraft.core.BlockPos taken = net.minecraft.core.BlockPos.containing(guardAt[0], second[1], guardAt[1]);
         for (int dy = 0; dy < 4; dy++) {
            level.setBlock(taken.above(dy), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(), 2);
         }
         double[] moved = Camps.stand(level, gate, guard, 1);
         for (int dy = 0; dy < 4; dy++) {
            level.setBlock(taken.above(dy), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2);
         }
         this.check("a place with something built on it is left for the rings", java.util.Arrays.equals(moved, ringed));
         guard.discard();
      } finally {
         Camps.placesOf = placesWas;
         for (Camps.Fight left : java.util.List.copyOf(Camps.FIGHTS.values())) {
            Camps.end(level, left, true);
         }
         Camps.reset();
         Party.reset();
         store.camps.clear();
         store.placed.clear();
         store.setDirty();
         Camps.sites = sitesWas;
         Camps.players = playersWas;
         Camps.mover = moverWas;
         Wards.palaceReach = reachWas;
         Sys.data(player).extra.remove("camp.respawn");
         Sys.data(player).extra.remove("camp.offered");
         player.setPos(px, py, pz);
         for (int cx = -1; cx <= 1; cx++) {
            for (int cz = -1; cz <= 1; cz++) {
               if (cx != 0 || cz != 0) {
                  level.setChunkForced(cx, cz, false);
               }
            }
         }
      }
   }

   /** Monster families: the file is sound, and what it says about the game's own mobs is right. */
   private void families() {
      this.check("the families file sorts mobs into all eight families", Families.listed() > 100 && Families.bossesListed() > 0);
      this.check("no mob is listed twice: " + Families.doubles(), Families.doubles().isEmpty());
      java.util.List<String> unknown = new java.util.ArrayList<>();
      for (net.minecraft.resources.ResourceLocation id : Families.ids()) {
         if (id.getNamespace().equals("minecraft") && !net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
            unknown.add(id.toString());
         }
      }
      this.check("every vanilla mob it names exists: " + unknown, unknown.isEmpty());
      boolean pools = true;
      for (Families.Family family : Families.Family.values()) {
         for (net.minecraft.world.entity.EntityType<?> type : Families.pool(family)) {
            pools &= Families.of(type) == family && !Families.boss(type);
         }
      }
      this.check("a pool holds only its own family, and no boss", pools);
      this.check("zombies and skeletons are undead, blazes are flame", Families.of(net.minecraft.world.entity.EntityType.ZOMBIE) == Families.Family.UNDEAD
         && Families.of(net.minecraft.world.entity.EntityType.SKELETON) == Families.Family.UNDEAD && Families.of(net.minecraft.world.entity.EntityType.BLAZE) == Families.Family.FLAME);
      this.check("the undead pool has vanilla mobs to pick from", Families.pool(Families.Family.UNDEAD).contains(net.minecraft.world.entity.EntityType.ZOMBIE)
         && Families.pick(Families.Family.UNDEAD, net.minecraft.util.RandomSource.create(1L)) != null);
      this.check("the wither and the dragon are bosses and come out of no pool", Families.boss(net.minecraft.world.entity.EntityType.WITHER)
         && Families.boss(net.minecraft.world.entity.EntityType.ENDER_DRAGON));
      this.check("a mob the file does not sort has no family", Families.of(net.minecraft.world.entity.EntityType.COW) == null && Families.of(net.minecraft.world.entity.EntityType.ARMOR_STAND) == null);
      var watcher = net.minecraft.resources.ResourceLocation.parse("alexscaves:watcher");
      this.check("the Watcher comes out of no pool: taken away while it possesses a hunter, it leaves them unhurtable", Families.ids().contains(watcher)
         && java.util.Arrays.stream(Families.Family.values()).flatMap(f -> Families.pool(f).stream()).noneMatch(t -> watcher.equals(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(t))));
      this.check("family numbers: 1 to 8, and 0 is none", Families.Family.at(0) == null && Families.Family.at(1) == Families.Family.UNDEAD && Families.Family.at(8) == Families.Family.VOID
         && Families.Family.at(9) == null);
   }

   /** Planks, fences and rails in a box: what a mineshaft is built of. */
   private static int timber(ServerLevel level, net.minecraft.world.level.levelgen.structure.BoundingBox box) {
      int count = 0;
      for (net.minecraft.core.BlockPos pos : net.minecraft.core.BlockPos.betweenClosed(box.minX(), Math.max(box.minY(), level.getMinBuildHeight()), box.minZ(), box.maxX(),
         Math.min(box.maxY(), level.getMaxBuildHeight() - 1), box.maxZ())) {
         var state = level.getBlockState(pos);
         if (state.is(net.minecraft.tags.BlockTags.PLANKS) || state.is(net.minecraft.tags.BlockTags.FENCES) || state.is(net.minecraft.world.level.block.Blocks.RAIL)) {
            count++;
         }
      }
      return count;
   }

   /** The raid record behind the raid screens: entrance, tracker, deaths, results and the log. */
   private void raids(ServerLevel level, FakePlayer player, PlayerData data) {
      Raids.Info info = new Raids.Info("cataclysm:burning_arena", Rank.A.ordinal(), 5, 6, true);
      this.check("nothing is tracked before a raid", Raids.state(data) == Raids.NONE && !Raids.enter(player) && Raids.finish(player, true) == null && !Raids.death(player));
      this.check("standing at an entrance shows its panel", Raids.offer(player, info) && Raids.state(data) == Raids.ENTRANCE && Raids.info(data).equals(info));
      this.check("a raid is named from its structure", Raids.title("cataclysm:burning_arena").getString().equals("Burning Arena")
         && Raids.title("betterdungeons:small/skeleton_dungeon").getString().equals("Skeleton Dungeon"));
      Raids.withdraw(player);
      this.check("walking away clears it", Raids.state(data) == Raids.NONE && !data.extra.contains("raid.id"));
      Raids.offer(player, info);
      this.check("a hunter alone walks straight in", Raids.request(player) && Raids.state(data) == Raids.INSIDE && !Raids.offer(player, info));
      Raids.progress(player, 14, 100);
      Raids.kill(player, 120L);
      Raids.kill(player, 80L);
      this.check("the tracker counts monsters, kills and XP", data.num("raid.mobs") == 14 && data.num("raid.kills") == 2 && data.extra.getLong("raid.xp") == 200L
         && data.num("raid.boss") == Raids.BOSS_ALIVE);
      this.check("the third death moves the gear, and the count starts again", !Raids.death(player) && !Raids.death(player) && Raids.death(player) && data.num("raid.deaths") == 0
         && !Raids.death(player) && data.num("raid.deaths") == 1);
      Raids.progress(player, 3, 0);
      this.check("the boss falls", data.num("raid.boss") == Raids.BOSS_DEAD && data.num("raid.boss.hp") == 0);
      Raids.Entry entry = Raids.finish(player, true);
      this.check("a clear is summed up", entry != null && entry.cleared() && entry.kills() == 2 && entry.deaths() == 4 && entry.xp() == 200L && entry.boss() == Raids.BOSS_DEAD
         && entry.rank() == Rank.A.ordinal());
      this.check("and written to the log, with the results box up", Raids.state(data) == Raids.NONE && Raids.log(data).size() == 1 && Raids.log(data).getFirst().equals(entry)
         && data.time("raid.result.until") > level.getGameTime() && data.num("raid.cleared") == 1 && !data.extra.contains("raid.deaths.all"));
      for (int i = 0; i < Raids.LOG_SIZE + 3; i++) {
         Raids.offer(player, new Raids.Info("minecraft:dungeon_" + i, 0, 1, 0, false));
         Raids.enter(player);
         Raids.finish(player, false);
      }
      java.util.List<Raids.Entry> log = Raids.log(data);
      this.check("the log keeps the newest raids only", log.size() == Raids.LOG_SIZE && log.getFirst().id().equals("minecraft:dungeon_" + (Raids.LOG_SIZE + 2)) && !log.getFirst().cleared()
         && log.getFirst().boss() == Raids.BOSS_NONE && data.num("raid.cleared") == 1);
      this.check("the clock reads m:ss, then h:mm:ss", Raids.clock(20L * 75L).equals("1:15") && Raids.clock(20L * 3725L).equals("1:02:05"));

      // a party goes in after its ready check
      Party.reset();
      java.util.Map<java.util.UUID, net.minecraft.server.level.ServerPlayer> all = new java.util.HashMap<>();
      var lookupWas = Party.lookup;
      Party.lookup = all::get;
      FakePlayer a = hunter(level, "Ash", player, all);
      FakePlayer b = hunter(level, "Bryn", player, all);
      FakePlayer c = hunter(level, "Cole", player, all);
      Party.create(a);
      Party.join(b, Party.of(a));
      Party.join(c, Party.of(a));
      Raids.offer(a, info);
      Raids.offer(b, info);
      this.check("in a party the Enter button starts a ready check", Raids.request(a) && Raids.state(Sys.data(a)) == Raids.ENTRANCE && Party.promptOf(b.getUUID()) != 0);
      Party.answer(b, Party.promptOf(b.getUUID()), true);
      Party.answer(c, Party.promptOf(c.getUUID()), true);
      this.check("everyone at the entrance goes in together; a member elsewhere does not", Raids.state(Sys.data(a)) == Raids.INSIDE && Raids.state(Sys.data(b)) == Raids.INSIDE
         && Raids.state(Sys.data(c)) == Raids.NONE);
      // another member asks the leader first (owner, 2026-12-26)
      for (FakePlayer hunter : new FakePlayer[] {a, b, c}) {
         hunter.setData(SoloLeveling.DATA, new PlayerData());
      }
      Party.Group group = Party.of(a);
      Party.cancel(Party.promptOf(c.getUUID())); // the summons to the raid above
      Raids.offer(b, info);
      Raids.offer(c, info);
      boolean sent = Raids.request(b);
      this.check("a member's Enter asks the leader, nobody else", sent && Party.promptOf(a.getUUID()) != 0 && Party.promptOf(c.getUUID()) == 0 && group.check == null
         && Raids.state(Sys.data(b)) == Raids.ENTRANCE);
      int first = Party.promptOf(a.getUUID());
      this.check("one request at a time", !Raids.request(c) && Party.promptOf(a.getUUID()) == first && !Party.answer(c, first, true));
      Party.answer(a, first, false);
      this.check("the leader refuses: nothing starts", group.check == null && group.request == 0 && Raids.state(Sys.data(b)) == Raids.ENTRANCE);
      var zombie = EntityType.ZOMBIE.create(level);
      a.setLastHurtByMob(zombie);
      Raids.request(b);
      this.check("a leader in a fight can still answer", Party.promptOf(a.getUUID()) != 0);
      a.setLastHurtByMob(null);
      Party.answer(a, Party.promptOf(a.getUUID()), true);
      this.check("the leader agrees: only the others get the ready check", group.check != null && Party.promptOf(c.getUUID()) != 0 && Party.promptOf(a.getUUID()) == 0
         && Party.readyState(group, a.getUUID()) == Party.YES && Party.readyState(group, b.getUUID()) == Party.YES);
      Party.answer(c, Party.promptOf(c.getUUID()), true);
      this.check("everyone is ready: those at the entrance go in", Raids.state(Sys.data(b)) == Raids.INSIDE && Raids.state(Sys.data(c)) == Raids.INSIDE);
      b.setData(SoloLeveling.DATA, new PlayerData());
      Party.reset();
      Party.create(a);
      group = Party.of(a);
      Party.join(b, group);
      Raids.offer(b, info);
      Raids.request(b);
      for (int i = 0; i <= Party.READY_TICKS; i++) {
         Party.onTick(null);
      }
      this.check("no answer in time is a no", group.request == 0 && group.check == null && Raids.state(Sys.data(b)) == Raids.ENTRANCE);
      Raids.request(b);
      Raids.withdraw(b);
      Party.answer(a, Party.promptOf(a.getUUID()), true);
      this.check("the asker has walked away: a late yes starts nothing", group.check == null && Raids.state(Sys.data(b)) == Raids.NONE);
      all.remove(a.getUUID());
      Raids.offer(b, info);
      Raids.request(b);
      this.check("the leader is out of the game: the stand-in needs nobody's approval", Raids.state(Sys.data(b)) == Raids.INSIDE);
      Party.reset();
      Party.lookup = lookupWas;
      for (String key : new java.util.ArrayList<>(data.extra.getAllKeys())) {
         if (key.startsWith("raid.")) {
            data.extra.remove(key);
         }
      }
   }

   /** System loot in structure chests (owner, 2026-12-20): which tables count, the odds, what a find holds, the vials. */
   private void systemLoot(ServerLevel level, FakePlayer player, PlayerData data) {
      this.check("vanilla and modded chest tables count; mob, block and gameplay tables don't",
         SystemLoot.isChest(net.minecraft.resources.ResourceLocation.withDefaultNamespace("chests/simple_dungeon"))
            && SystemLoot.isChest(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("betterdungeons", "spider_dungeon/chests/egg_room"))
            && !SystemLoot.isChest(net.minecraft.resources.ResourceLocation.withDefaultNamespace("entities/zombie"))
            && !SystemLoot.isChest(net.minecraft.resources.ResourceLocation.withDefaultNamespace("blocks/chest"))
            && !SystemLoot.isChest(net.minecraft.resources.ResourceLocation.withDefaultNamespace("gameplay/fishing")));
      this.check("1 chest in 5 at the coast, 1 in 2 at the Spire",
         Math.abs(SystemLoot.chance(1) - 0.20F) < 1e-4 && Math.abs(SystemLoot.chance(85) - 0.50F) < 1e-4 && SystemLoot.chance(200) == SystemLoot.chance(85));
      net.minecraft.util.RandomSource random = net.minecraft.util.RandomSource.create(7L);
      boolean box = true;
      int runes = 0;
      int scrollsCoast = 0;
      int scrollsDeep = 0;
      java.util.Set<net.minecraft.world.item.Item> coastVials = new java.util.HashSet<>();
      java.util.Set<net.minecraft.world.item.Item> deepVials = new java.util.HashSet<>();
      for (int i = 0; i < 2000; i++) {
         java.util.List<net.minecraft.world.item.ItemStack> coast = SystemLoot.roll(random, 1, player);
         java.util.List<net.minecraft.world.item.ItemStack> deep = SystemLoot.roll(random, 90, player);
         box &= coast.getFirst().is(ModItems.REWARD_BOX.get()) && deep.getFirst().is(ModItems.REWARD_BOX.get());
         for (net.minecraft.world.item.ItemStack s : coast) {
            runes += s.is(ModItems.SKILL_RUNE.get()) ? 1 : 0;
            scrollsCoast += s.is(ModItems.SKILL_SCROLL.get()) ? 1 : 0;
            if (s.getItem() instanceof ModItems.ManaVial) {
               coastVials.add(s.getItem());
            }
         }
         for (net.minecraft.world.item.ItemStack s : deep) {
            scrollsDeep += s.is(ModItems.SKILL_SCROLL.get()) && ModItems.SkillScroll.skill(s) != null ? 1 : 0;
            if (s.getItem() instanceof ModItems.ManaVial) {
               deepVials.add(s.getItem());
            }
         }
      }
      this.check("every find holds a Reward Box", box);
      this.check("Skill Runes are rare at the coast (" + runes + " in 2000)", runes > 40 && runes < 130);
      this.check("Skill Scrolls only near the Spire, very rare (" + scrollsDeep + " in 2000)", scrollsCoast == 0 && scrollsDeep > 25 && scrollsDeep < 100);
      this.check("minor vials at the coast; greater and supreme near the Spire",
         coastVials.equals(java.util.Set.of(ModItems.MANA_VIAL_MINOR.get()))
            && deepVials.equals(java.util.Set.of(ModItems.MANA_VIAL_GREATER.get(), ModItems.MANA_VIAL_SUPREME.get())));
      // the Boss Killing Guide, in the jar since 2.85.0 so that a server gives it too (data/boss_guide)
      var guideId = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("boss_guide", "book");
      var guides = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, guideId))
         .getRandomItems(new net.minecraft.world.level.storage.loot.LootParams.Builder(level).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.EMPTY));
      var guideText = guides.size() == 1 ? guides.get(0).get(net.minecraft.core.component.DataComponents.WRITTEN_BOOK_CONTENT) : null;
      this.check("the Boss Killing Guide is one written book, " + (guideText == null ? 0 : guideText.pages().size()) + " pages", guideText != null && guideText.pages().size() > 400);
      var guideGift = level.getServer().getAdvancements().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("boss_guide", "spawn_loot"));
      this.check("every hunter gets the Boss Killing Guide once on joining, and can craft another",
         guideGift != null && guideGift.value().rewards().loot().stream().anyMatch(k -> k.location().equals(guideId))
            && level.getServer().getRecipeManager().byKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("boss_guide", "boss_killing_guide")).isPresent());
      // the real path: a vanilla dungeon chest's table, rolled through the loot modifiers
      var table = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
         net.minecraft.resources.ResourceLocation.withDefaultNamespace("chests/simple_dungeon")));
      net.minecraft.core.BlockPos at = player.blockPosition();
      int land = Ores.landLevel(level, at);
      int finds = 0;
      int rolls = 600;
      for (int i = 0; i < rolls; i++) {
         var params = new net.minecraft.world.level.storage.loot.LootParams.Builder(level)
            .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, net.minecraft.world.phys.Vec3.atCenterOf(at))
            .withOptionalParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, player)
            .create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
         if (table.getRandomItems(params).stream().anyMatch(s -> s.is(ModItems.REWARD_BOX.get()))) {
            finds++;
         }
      }
      float share = finds / (float)rolls;
      this.check("a dungeon chest's real roll holds System loot at the land's odds (" + finds + " of " + rolls + ", land " + land + ")",
         Math.abs(share - SystemLoot.chance(land)) < 0.07F);
      // a vial: drunk, it gives mana back; at full mana it can't be drunk
      float max = Sys.maxMana(data);
      data.mana = 0.0F;
      net.minecraft.world.item.ItemStack vial = new net.minecraft.world.item.ItemStack(ModItems.MANA_VIAL_MINOR.get(), 2);
      vial.finishUsingItem(level, player);
      this.check("a Minor Mana Vial gives back 30% of mana and is used up", Math.abs(data.mana - max * 0.30F) < 0.01F && vial.getCount() == 1);
      new net.minecraft.world.item.ItemStack(ModItems.MANA_VIAL_SUPREME.get()).finishUsingItem(level, player);
      this.check("a Supreme Mana Vial fills it, never past full", Math.abs(data.mana - max) < 0.01F);
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(ModItems.MANA_VIAL_GREATER.get()));
      this.check("a vial can't be drunk at full mana",
         !player.getMainHandItem().use(level, player, net.minecraft.world.InteractionHand.MAIN_HAND).getResult().consumesAction());
      player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
   }

   /** Every advancement that waits for a recipe is found by that recipe, granted once by it, and forgotten afterwards. */
   private void recipeListeners(ServerLevel level) {
      net.minecraft.server.MinecraftServer server = level.getServer();
      FakePlayer hunter = FakePlayerFactory.getMinecraft(level);
      var who = new net.minecraft.server.PlayerAdvancements(server.getFixerUpper(), server.getPlayerList(), server.getAdvancements(), java.nio.file.Path.of("no-such-advancements.json"), hunter);
      java.util.Map<net.minecraft.resources.ResourceLocation, Integer> wanted = new java.util.HashMap<>();
      java.util.List<net.minecraft.advancements.AdvancementHolder> waiting = new java.util.ArrayList<>();
      for (var advancement : server.getAdvancements().getAllAdvancements()) {
         boolean any = false;
         for (var criterion : advancement.value().criteria().values()) {
            if (criterion.triggerInstance() instanceof net.minecraft.advancements.critereon.RecipeUnlockedTrigger.TriggerInstance one) {
               wanted.merge(one.recipe(), 1, Integer::sum);
               any = true;
            }
         }
         if (any) {
            waiting.add(advancement);
         }
      }
      this.check("advancements wait for recipes (" + waiting.size() + ")", waiting.size() > 100);
      this.check("each is kept under its recipe", wanted.entrySet().stream().allMatch(e -> RecipeListeners.waiting(who, e.getKey()) == e.getValue()));
      var first = wanted.keySet().iterator().next();
      RecipeListeners.trigger(who, hunter, net.minecraft.resources.ResourceLocation.parse("solo_leveling:no_such_recipe"));
      this.check("an unknown recipe grants nothing", waiting.stream().noneMatch(a -> who.getOrStartProgress(a).hasProgress()));
      RecipeListeners.trigger(who, hunter, first);
      this.check("a recipe grants only those that wait for it", RecipeListeners.waiting(who, first) == 0 && waiting.stream().allMatch(a -> who.getOrStartProgress(a).hasProgress()
         == a.value().criteria().values().stream().anyMatch(c -> c.triggerInstance() instanceof net.minecraft.advancements.critereon.RecipeUnlockedTrigger.TriggerInstance one && one.recipe().equals(first))));
      wanted.keySet().forEach(recipe -> RecipeListeners.trigger(who, hunter, recipe));
      this.check("all recipes together grant all of them", waiting.stream().allMatch(a -> who.getOrStartProgress(a).hasProgress()));
      who.stopListening();
      this.check("a hunter who leaves waits for nothing", wanted.keySet().stream().allMatch(recipe -> RecipeListeners.waiting(who, recipe) == 0));
   }
}
