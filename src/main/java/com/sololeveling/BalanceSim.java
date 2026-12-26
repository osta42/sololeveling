package com.sololeveling;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The balance pass's measuring run (owner's quiz, 2026-12-20: "simulate, then a list"). In a test world it fights real
 * level-scaled monsters with a hunter of each level, and casts every skill at real targets, through the game's own damage
 * code; the leveling pace and boss times are worked out from those numbers. Writes a report in Markdown and stops.
 * Run with {@code gradle --offline runBalanceServer}; the report goes to {@code docs/balance/measured.md}.
 */
final class BalanceSim {
   static final int[] LEVELS = {10, 30, 50, 100, 200, 300};
   /** Ticks a skill's damage is counted for after the cast: lingering skills run out by then. */
   static final int WATCH = 200;
   private static final int CHUNK = 40;
   /** A stone floor high in open air: ground skills need ground, and nothing else is near. */
   private static final int FLOOR_Y = 250;
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();

   private final ServerLevel level;
   private final Path out;
   private final Runnable done;
   private final FakePlayer player;
   private final List<Zombie> dummies = new ArrayList<>();
   private final List<Runnable> steps = new ArrayList<>();
   private final Map<String, double[]> melee = new LinkedHashMap<>();
   /** skill -> per player level: total damage, best single target, mana, cooldown ticks, cast (1/0) */
   private final Map<Skills.Skill, double[][]> skills = new LinkedHashMap<>();
   private final Map<Integer, double[]> defence = new LinkedHashMap<>();
   private double counted;
   private double best;
   private final Map<Integer, Double> perTarget = new java.util.HashMap<>();
   private int wait;
   private int step;

   BalanceSim(ServerLevel level, Path out, Runnable done) {
      this.level = level;
      this.out = out;
      this.done = done;
      this.player = FakePlayerFactory.getMinecraft(level);
      this.player.setData(SoloLeveling.DATA, new PlayerData());
   }

   void start() {
      for (int i = -1; i <= 1; i++) {
         for (int k = -1; k <= 1; k++) {
            this.level.setChunkForced(CHUNK + i, CHUNK + k, true);
            this.level.getChunk(CHUNK + i, CHUNK + k);
         }
      }
      for (int lv : LEVELS) {
         this.steps.add(() -> this.meleeAt(lv));
         for (Skills.Skill skill : Skills.Skill.values()) {
            this.steps.add(() -> this.castAt(lv, skill));
            this.steps.add(this.record(lv, skill));
         }
      }
      this.steps.add(this::write);
      NeoForge.EVENT_BUS.addListener(LivingDamageEvent.Post.class, this::onDamage);
      NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, this::onTick);
      int cx = CHUNK * 16 + 8;
      int cz = CHUNK * 16 + 8;
      for (int x = -12; x <= 12; x++) {
         for (int z = -8; z <= 20; z++) {
            this.level.setBlockAndUpdate(new net.minecraft.core.BlockPos(cx + x, FLOOR_Y, cz + z), net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
         }
      }
      this.level.setDayTime(18000L);
      this.level.getServer().tickRateManager().requestGameToSprint(200_000);
   }

   private void onTick(ServerTickEvent.Post event) {
      if (this.step >= this.steps.size()) {
         return;
      }
      for (Zombie z : this.dummies) {
         z.setData(Mobs.POSTURE, 0);
      }
      if (this.wait > 0) {
         this.wait--;
         return;
      }
      try {
         this.steps.get(this.step++).run();
      } catch (Throwable t) {
         LOG.error("[balance] step {} failed", this.step - 1, t);
      }
   }

   private void onDamage(LivingDamageEvent.Post event) {
      if (event.getEntity() instanceof Zombie z && this.dummies.contains(z)) {
         this.counted += event.getNewDamage();
         double sum = this.perTarget.merge(z.getId(), (double)event.getNewDamage(), Double::sum);
         this.best = Math.max(this.best, sum);
         z.setHealth(z.getMaxHealth());
      }
   }

   // ---- the hunter

   /** Stat ranks a pile of points buys at the present prices. */
   static int ranksFor(int points) {
      int rank = 0;
      while (rank < Stat.MAX_RANK && points >= Stat.cost(rank)) {
         points -= Stat.cost(rank);
         rank++;
      }
      return rank;
   }

   /** A hunter of this level as the balance assumes one: half the points in Strength, a quarter each in Vitality and Intelligence. */
   private PlayerData hunter(int lv) {
      PlayerData data = Sys.data(this.player);
      data.extra = new net.minecraft.nbt.CompoundTag();
      Sys.setLevel(this.player, lv);
      int points = Sys.pointsAt(lv);
      java.util.Arrays.fill(data.stats, 0);
      data.stats[Stat.STRENGTH.ordinal()] = ranksFor(points / 2);
      data.stats[Stat.VITALITY.ordinal()] = ranksFor(points / 4);
      data.stats[Stat.INTELLIGENCE.ordinal()] = ranksFor(points / 4);
      data.points = 0;
      // weapon mastery grows with use: about a level of it for every ten hunter levels
      int mastery = Math.min(Mastery.MAX_LEVEL, lv / 10);
      data.num(Mastery.Weapon.SWORD.dataKey(), 100 * mastery * mastery);
      this.player.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(lv >= 50 ? Items.NETHERITE_SWORD : Items.DIAMOND_SWORD));
      this.player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(lv >= 50 ? Items.NETHERITE_HELMET : Items.DIAMOND_HELMET));
      this.player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(lv >= 50 ? Items.NETHERITE_CHESTPLATE : Items.DIAMOND_CHESTPLATE));
      this.player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(lv >= 50 ? Items.NETHERITE_LEGGINGS : Items.DIAMOND_LEGGINGS));
      this.player.setItemSlot(EquipmentSlot.FEET, new ItemStack(lv >= 50 ? Items.NETHERITE_BOOTS : Items.DIAMOND_BOOTS));
      // a fake hunter never ticks, so the gear's own modifiers are put on by hand
      for (EquipmentSlot slot : EquipmentSlot.values()) {
         this.player.getItemBySlot(slot).forEachModifier(slot, (attribute, modifier) -> {
            var instance = this.player.getAttribute(attribute);
            if (instance != null) {
               instance.addOrUpdateTransientModifier(modifier);
            }
         });
      }
      Sys.applyAttributes(this.player);
      this.player.setHealth(this.player.getMaxHealth());
      data.mana = 100_000.0F;
      double y = FLOOR_Y + 1.0;
      this.player.moveTo(CHUNK * 16 + 8.5, y, CHUNK * 16 + 8.5, 0.0F, 0.0F);
      this.player.setYHeadRot(0.0F);
      this.player.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
      return data;
   }

   /** A level-scaled zombie, kept from dying so every point of damage counts; its real health is remembered apart. */
   private Zombie dummy(int lv, double dx, double dz) {
      // husks: zombies that never burn in daylight, so only the hunter's damage counts
      Zombie z = EntityType.HUSK.create(this.level);
      z.setPos(this.player.getX() + dx, this.player.getY(), this.player.getZ() + dz);
      z.setNoAi(true);
      z.setPersistenceRequired();
      this.level.addFreshEntity(z);
      Mobs.setLevel(z, lv);
      z.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(
         net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "balance_tank"), 1000.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      z.setHealth(z.getMaxHealth());
      this.dummies.add(z);
      return z;
   }

   private void clear() {
      this.dummies.forEach(net.minecraft.world.entity.Entity::discard);
      this.dummies.clear();
      this.counted = 0.0;
      this.best = 0.0;
      this.perTarget.clear();
   }

   // ---- melee and defence

   private void meleeAt(int lv) {
      this.clear();
      PlayerData data = this.hunter(lv);
      Zombie z = this.dummy(lv, 0.0, 2.0);
      double health = 20.0 * Mobs.healthFactor(lv, false);
      double weapon = this.player.getAttributeValue(Attributes.ATTACK_DAMAGE);
      // a full swing with Sharpness V, the first of a combo, not staggered
      z.invulnerableTime = 0;
      z.hurt(this.player.damageSources().playerAttack(this.player), (float)(weapon + 3.0));
      double hit = this.counted;
      double speed = this.player.getAttributeValue(Attributes.ATTACK_SPEED);
      this.melee.put("L" + lv, new double[]{lv, health, hit, health / Math.max(0.01, hit), speed, data.rank(Stat.STRENGTH), weapon});
      // the zombie's blow against this hunter's armour
      double blow = z.getAttributeValue(Attributes.ATTACK_DAMAGE);
      double taken = CombatRules.getDamageAfterAbsorb(this.player, (float)blow, this.player.damageSources().mobAttack(z), this.player.getArmorValue(),
         (float)this.player.getAttributeValue(Attributes.ARMOR_TOUGHNESS));
      this.defence.put(lv, new double[]{blow, taken, this.player.getMaxHealth(), this.player.getMaxHealth() / Math.max(0.01, taken),
         this.above(lv, lv + 10), this.above(lv, Math.round(lv * 1.5F + 5.0F))});
      this.clear();
   }

   /** Blows a zombie of {@code mobLevel} needs to kill this hunter, through armour and the level gap. */
   private double above(int lv, int mobLevel) {
      double blow = 3.0 * (1.0 + Mobs.monsterDamage(Math.min(Mobs.MAX_LEVEL, mobLevel)));
      double taken = CombatRules.getDamageAfterAbsorb(this.player, (float)blow, this.level.damageSources().generic(), this.player.getArmorValue(),
         (float)this.player.getAttributeValue(Attributes.ARMOR_TOUGHNESS)) * (float)Mobs.HARDER * Mobs.gapDamage(mobLevel, lv);
      return this.player.getMaxHealth() / Math.max(0.01, taken);
   }

   // ---- skills

   private void castAt(int lv, Skills.Skill skill) {
      this.clear();
      PlayerData data = this.hunter(lv);
      if (skill.source == Skills.Source.JOB) {
         Jobs.grant(this.player, skill.job);
         if (skill.job == Jobs.Job.RANGER) {
            // a ranger's quarter goes to Perception instead of Intelligence
            data.stats[Stat.PERCEPTION.ordinal()] = data.stats[Stat.INTELLIGENCE.ordinal()];
            data.stats[Stat.INTELLIGENCE.ordinal()] = 0;
            Sys.applyAttributes(this.player);
         }
         data.mana = 100_000.0F;
      } else if (skill.source == Skills.Source.BOSS) {
         data.num("learned." + skill.id(), 1);
      } else if (data.level < skill.unlockLevel) {
         // measured anyway, as it would hit once unlocked
         Sys.setLevel(this.player, skill.unlockLevel);
         data.mana = 100_000.0F;
      }
      data.num("skill." + skill.id() + ".lvl", Skills.MAX_LEVEL - 1);
      MoreSkills.reset();
      // a pack in front: one close, two behind it, one far down the line
      this.dummy(lv, 0.0, 2.5);
      this.dummy(lv, -1.5, 4.5);
      this.dummy(lv, 1.5, 4.5);
      this.dummy(lv, 0.0, 9.0);
      int cost = Skills.manaCost(data, skill);
      long cooldown = Skills.cooldownFor(this.player, skill);
      boolean cast = Skills.cast(this.player, skill);
      double[][] rows = this.skills.computeIfAbsent(skill, s -> new double[LEVELS.length][]);
      rows[index(lv)] = new double[]{0.0, 0.0, cost, cooldown, cast ? 1.0 : 0.0};
      this.wait = WATCH;
   }

   private Runnable record(int lv, Skills.Skill skill) {
      return () -> {
         double[] row = this.skills.get(skill)[index(lv)];
         row[0] = this.counted;
         row[1] = this.best;
         if (skill.source == Skills.Source.JOB) {
            Jobs.grant(this.player, Jobs.Job.NONE);
         }
         this.clear();
      };
   }

   private static int index(int lv) {
      for (int i = 0; i < LEVELS.length; i++) {
         if (LEVELS[i] == lv) {
            return i;
         }
      }
      return 0;
   }

   // ---- the report

   private void write() {
      StringBuilder s = new StringBuilder();
      s.append("# Balance measurements\n\nWritten by `runBalanceServer` (BalanceSim). Each hunter has half their stat points in Strength and a quarter each in ")
         .append("Vitality and Intelligence, weapon mastery at a tenth of their level, a diamond sword and armour below level 50 and netherite from 50, ")
         .append("Sharpness V. Monsters are zombies (20 health, 3 damage before levels).\n\n");
      s.append("## Melee against a same-level zombie\n\n| Level | Zombie health | Strength rank | Sword damage | One hit | Hits to kill | Hits to kill a surge (x1.5+5) |\n|---|---|---|---|---|---|---|\n");
      for (double[] m : this.melee.values()) {
         int lv = (int)m[0];
         int surge = Math.min(Mobs.MAX_LEVEL, Math.round(lv * 1.5F + 5.0F));
         double surgeHealth = 20.0 * Mobs.healthFactor(surge, false);
         s.append(String.format(Locale.ROOT, "| %d | %.0f | %.0f | %.1f | %.1f | %.1f | %.1f (level %d) |\n", lv, m[1], m[5], m[6], m[2], m[3], surgeHealth / m[2], surge));
      }
      s.append("\n## A same-level zombie against the hunter\n\n| Level | Zombie blow | After armour | Hunter health | Blows to kill the hunter | A zombie 10 levels above | A surge (x1.5+5) |\n|---|---|---|---|---|---|---|\n");
      this.defence.forEach((lv, d) -> s.append(String.format(Locale.ROOT, "| %d | %.1f | %.1f | %.0f | %.1f | %.1f | %.1f |\n", lv, d[0], d[1], d[2], d[3], d[4], d[5])));
      s.append("\n## Bosses, melee only\n\nSeconds of non-stop full swings (sword speed) to kill a same-level boss, by its health before levels; ")
         .append("bosses gain " + Math.round(Mobs.BOSS_HEALTH_PER_LEVEL * 100) + "% health a level and past 50 what other monsters gain on top. Staggers (x1.75 on one hit) and skills shorten this; dodging and walking lengthen it.\n\n")
         .append("| Level | 300 health (Wither) | 500 (Warden) | 1000 (big boss-mod boss) |\n|---|---|---|---|\n");
      for (double[] m : this.melee.values()) {
         int lv = (int)m[0];
         double dps = m[2] * Math.max(0.5, m[4]);
         double factor = Mobs.healthFactor(lv + 8, true);
         s.append(String.format(Locale.ROOT, "| %d | %.0f s | %.0f s | %.0f s |\n", lv, 300 * factor / dps, 500 * factor / dps, 1000 * factor / dps));
      }
      double[] melee100 = this.melee.get("L100");
      if (melee100 != null) {
         // past 100 Strength, mastery and gear are maxed: only the hunter's level still moves the hit
         double baseHit = melee100[2] / Mobs.hunterDamage(100);
         s.append("\n## The Spire (monster levels ").append(Floors.mobLevel(1)).append(" to ").append(Floors.mobLevel(Floors.FLOORS))
            .append(")\n\nHits for a hunter to kill a floor's zombie, and blows that zombie needs to kill the hunter.\n\n| Hunter | Floor 1 | Floor 20 | Floor 40 |\n|---|---|---|---|\n");
         for (int hunter : new int[]{100, 130, 160, 200}) {
            s.append("| ").append(hunter).append(" | ");
            for (int floor : new int[]{1, 20, 40}) {
               int ml = Floors.mobLevel(floor);
               double health = 20.0 * Mobs.healthFactor(ml, false);
               s.append(String.format(Locale.ROOT, "%.1f hits / %.1f blows | ", health / (baseHit * Mobs.hunterDamage(hunter)), this.above(hunter, ml)));
            }
            s.append("\n");
         }
      }
      s.append("\n## Skills (skill level ").append(Skills.MAX_LEVEL).append(")\n\nTotal damage over ").append(WATCH / 20)
         .append(" s against four same-level zombies (one close, two behind, one 9 blocks out); best = most on one target. ")
         .append("Per mana = total / mana. A dash means the cast failed in the test (it needs a condition: a fall, a hit taken, a target in reach).\n\n");
      s.append("| Skill | Source | Mana | Cooldown | ");
      for (int lv : LEVELS) {
         s.append("L").append(lv).append(" total / best | ");
      }
      s.append("Per mana at 100 |\n|---|---|---|---|");
      for (int i = 0; i < LEVELS.length; i++) {
         s.append("---|");
      }
      s.append("---|\n");
      this.skills.forEach((skill, rows) -> {
         s.append("| ").append(skill.name()).append(" | ").append(skill.source == Skills.Source.JOB ? skill.job.name() : skill.source.name())
            .append(" | ").append(String.format(Locale.ROOT, "%.0f | %.1f s | ", rows[0][2], rows[0][3] / 20.0));
         for (double[] r : rows) {
            s.append(r == null || r[4] == 0.0 ? "- | " : String.format(Locale.ROOT, "%.0f / %.0f | ", r[0], r[1]));
         }
         double[] at100 = rows[index(100)];
         s.append(at100 == null || at100[4] == 0.0 || at100[2] <= 0.0 ? "-" : String.format(Locale.ROOT, "%.1f", at100[0] / at100[2])).append(" |\n");
      });
      s.append("\n## Leveling pace\n\nKills of same-level zombies for one level (a monster pays its health in XP, at most 100), quests (a fifth of a level's ")
         .append("basis), and a same-level boss (15% of the basis, at least 500). Rewards grow with the level (they used to stop at 100); the cost rises 3% a level past 100.\n\n")
         .append("| Level | XP for the next level | Zombie pays | Zombie kills | Quests | Bosses |\n|---|---|---|---|---|---|\n");
      for (int lv : new int[]{10, 30, 50, 100, 150, 200, 300, 500}) {
         long need = Sys.xpForLevel(lv);
         long zombie = Events.killXp(Events.Category.MONSTER, (float)(20.0 * Mobs.healthFactor(lv, false) / Mobs.TOUGHER), lv);
         long quest = Math.max(50L, Sys.rewardBasis(lv) / 5L);
         long boss = Events.killXp(Events.Category.BOSS, 300.0F, lv);
         s.append(String.format(Locale.ROOT, "| %d | %,d | %d | %,.0f | %,.1f | %,.1f |\n", lv, need, zombie, (double)need / zombie, (double)need / quest, (double)need / boss));
      }
      try {
         Files.createDirectories(this.out.getParent());
         Files.writeString(this.out, s.toString());
         LOG.info("[balance] report written to {}", this.out);
      } catch (IOException e) {
         LOG.error("[balance] could not write the report", e);
      }
      this.level.getServer().tickRateManager().stopSprinting();
      this.done.run();
   }
}
