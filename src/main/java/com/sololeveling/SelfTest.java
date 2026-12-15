package com.sololeveling;

import com.mojang.logging.LogUtils;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Zombie;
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
      this.mastery(level, player, data);
      Sys.setLevel(player, 1);
      player.removeData(SoloLeveling.DATA);
   }

   private static net.minecraft.world.entity.animal.cow.Cow target(ServerLevel level, FakePlayer player) {
      var cow = EntityTypes.COW.create(level, EntitySpawnReason.COMMAND);
      cow.setPos(player.getX(), player.getY(), player.getZ());
      level.addFreshEntity(cow);
      return cow;
   }

   /** Phase 2: weapon kinds, mastery levels, the damage bonus, combos and dual wield. */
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
      cow.hurtServer(level, level.damageSources().playerAttack(player), 2.0F);
      this.check("a hit trains the weapon (" + Mastery.xp(data, Mastery.Weapon.SWORD) + ")", Mastery.xp(data, Mastery.Weapon.SWORD) == 2);
      this.check("an untrained first hit does plain damage", Math.abs(cow.getHealth() - (cow.getMaxHealth() - 2.0F)) < 1.0E-4);
      this.check("the combo starts at 1", Mastery.combo(player) == 1);
      data.num("mastery.sword", 400);
      this.check("400 XP is level 2", Mastery.level(data, Mastery.Weapon.SWORD) == 2 && Mastery.comboCap(data, Mastery.Weapon.SWORD) == 4);
      cow.invulnerableTime = 0;
      float before = cow.getHealth();
      cow.hurtServer(level, level.damageSources().playerAttack(player), 2.0F);
      this.check("level 2 and a 2-hit combo: x1.04 x1.03 (" + (before - cow.getHealth()) + ")", Math.abs(before - cow.getHealth() - 2.0F * 1.04F * 1.03F) < 1.0E-4);
      for (int i = 0; i < 6; i++) {
         cow.setHealth(cow.getMaxHealth());
         cow.invulnerableTime = 0;
         cow.hurtServer(level, level.damageSources().playerAttack(player), 1.0F);
      }
      this.check("the combo stops at its cap", Mastery.combo(player) == 4);
      this.check("one sword is not dual wielding", !Mastery.dualWielding(player));
      player.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(Items.IRON_AXE));
      this.check("sword and axe is dual wielding", Mastery.dualWielding(player));
      cow.setHealth(cow.getMaxHealth());
      cow.invulnerableTime = 0;
      cow.hurtServer(level, level.damageSources().playerAttack(player), 4.0F);
      this.check("dual wielding trains Dual Wield at half rate", Mastery.xp(data, Mastery.Weapon.DUAL) == 2);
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
}
