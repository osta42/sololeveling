package com.sololeveling;

import com.mojang.logging.LogUtils;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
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

   @SubscribeEvent
   public void onServerStarted(ServerStartedEvent event) {
      try {
         this.run(event.getServer().overworld());
      } catch (Throwable t) {
         this.failed++;
         LOG.error("[sololeveling selftest] crashed", t);
      }
      LOG.info("[sololeveling selftest] {}: {} passed, {} failed", this.failed == 0 ? "PASSED" : "FAILED", this.passed, this.failed);
   }

   private void run(ServerLevel level) {
      // the curve
      this.check("level 1 needs 120 XP", Sys.xpForLevel(1) == 120L);
      this.check("level 50 needs 7171 XP", Sys.xpForLevel(50) == 7171L);
      this.check("level 99 needs 10111 XP", Sys.xpForLevel(99) == 7171L + 60L * 49L);
      long total = 0L;
      for (int l = 1; l < Sys.MAX_LEVEL; l++) {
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
      this.check("maxing a stat costs 150", max == 150);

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
      Sys.addXp(player, 10_000_000L);
      this.check("level caps at 100 with 500 points", data.level == 100 && data.xp == 0L && data.points == 500);
      this.check("XP at the cap is ignored", Sys.addXp(player, 50L) == 0L);

      // stats
      double baseHealth = player.getAttributeValue(Attributes.MAX_HEALTH);
      double baseDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      this.check("buys 5 Vitality", Sys.allocate(player, Stat.VITALITY, 5) == 5 && data.points == 495);
      this.check("5 Vitality = +2.5 health", Math.abs(player.getAttributeValue(Attributes.MAX_HEALTH) - baseHealth - 2.5) < 1.0E-6);
      for (int i = 0; i < 12; i++) {
         Sys.allocate(player, Stat.STRENGTH, 5);
      }
      this.check("Strength maxes at 60 for 150 points", data.rank(Stat.STRENGTH) == 60 && data.points == 345);
      this.check("60 Strength = +48% damage", Math.abs(player.getAttributeValue(Attributes.ATTACK_DAMAGE) - baseDamage * 1.48) < 1.0E-6);
      this.check("a maxed stat takes no more", Sys.allocate(player, Stat.STRENGTH, 1) == 0);
      Sys.allocate(player, Stat.INTELLIGENCE, 5);
      this.check("max mana counts level and Intelligence", Sys.maxMana(data) == 100.0F + 200.0F + 25.0F);
      this.check("spent points add up", Sys.spent(data) == 500 - data.points);
      Sys.respec(player);
      this.check("respec refunds everything", data.points == 500 && data.rank(Stat.STRENGTH) == 0);
      this.check("respec removes the bonuses", Math.abs(player.getAttributeValue(Attributes.MAX_HEALTH) - baseHealth) < 1.0E-6
         && Math.abs(player.getAttributeValue(Attributes.ATTACK_DAMAGE) - baseDamage) < 1.0E-6);
      Sys.setLevel(player, 1);
      this.check("set level 1: 5 points", data.level == 1 && data.points == 5);
      this.check("can't overspend", Sys.allocate(player, Stat.AGILITY, 5) == 5 && Sys.allocate(player, Stat.AGILITY, 1) == 0);
      Sys.respec(player);

      // saving
      var saved = PlayerData.CODEC.codec().encodeStart(net.minecraft.nbt.NbtOps.INSTANCE, data).getOrThrow();
      PlayerData loaded = PlayerData.CODEC.codec().parse(net.minecraft.nbt.NbtOps.INSTANCE, saved).getOrThrow();
      this.check("data survives a save", loaded.level == data.level && loaded.points == data.points && loaded.xp == data.xp);

      // a real kill, and the tags
      Zombie zombie = EntityTypes.ZOMBIE.create(level, EntitySpawnReason.COMMAND);
      zombie.setPos(player.getX(), player.getY(), player.getZ());
      level.addFreshEntity(zombie);
      this.check("zombie is a monster", Events.category(zombie) == Events.Category.MONSTER);
      float health = zombie.getMaxHealth();
      zombie.hurtServer(level, level.damageSources().playerAttack(player), 10000.0F);
      this.check("killing a zombie pays its health (" + data.xp + ")", data.xp == Math.round(health));
      this.check("warden is a boss", EntityTypes.WARDEN.builtInRegistryHolder().is(Events.BOSSES));
      this.check("ender dragon is a boss", EntityTypes.ENDER_DRAGON.builtInRegistryHolder().is(Events.BOSSES));
      this.check("wither is a boss", EntityTypes.WITHER.builtInRegistryHolder().is(Events.BOSSES));
      this.check("evoker is an elite", EntityTypes.EVOKER.builtInRegistryHolder().is(Events.ELITES));
      var cow = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
      this.check("a cow pays nothing", Events.category(cow) == Events.Category.NONE);
      Sys.setLevel(player, 1);
      player.removeData(SoloLeveling.DATA);
   }
}
