package com.sololeveling;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * The close fighters' measuring run: a level 100 Blade Dancer, Berserker and Guardian on the bench of docs/CLASSES.md, each
 * fighting for a minute with every blow and every job skill as soon as it is ready, against one creature and against five.
 * Damage is counted by skill. Run with {@code gradle --offline runClassServer}.
 */
final class ClassSim {
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   private static final int CHUNK = 40, FLOOR_Y = 250, MINUTE = 1200;
   /** The bench's plain Skyforged sword: this much attack damage before Strength (a bare hand has 1). */
   private static final double SWORD = 12.9, SPEED = -2.4;

   /** One minute of one class. {@code health} is the share of health the hunter is held at. */
   private record Fight(String name, Jobs.Job job, float health, int foes) {
   }

   private final ServerLevel level;
   private final Path out;
   private final Runnable done;
   private final FakePlayer player;
   private final List<Fight> fights = new ArrayList<>();
   private final List<Vindicator> dummies = new ArrayList<>();
   private final Map<String, double[]> sums = new TreeMap<>();
   private final StringBuilder rows = new StringBuilder(), parts = new StringBuilder();
   private int fight = -1;
   private long began;
   private double nextSwing, mana;

   ClassSim(ServerLevel level, Path out, Runnable done) {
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
      for (int x = -14; x <= 14; x++) {
         for (int z = -14; z <= 14; z++) {
            this.level.setBlockAndUpdate(new BlockPos(CHUNK * 16 + 8 + x, FLOOR_Y, CHUNK * 16 + 8 + z), Blocks.STONE.defaultBlockState());
         }
      }
      this.level.setDayTime(18000L);
      this.level.getGameRules().getRule(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING).set(false, this.level.getServer());
      for (int foes : new int[]{1, 5}) {
         this.fights.add(new Fight("Blade Dancer", Jobs.Job.BLADE_DANCER, 1.0F, foes));
         this.fights.add(new Fight("Berserker, unhurt", Jobs.Job.BERSERKER, 1.0F, foes));
         this.fights.add(new Fight("Berserker at a tenth of their health", Jobs.Job.BERSERKER, 0.1F, foes));
         this.fights.add(new Fight("Guardian", Jobs.Job.GUARDIAN, 0.8F, foes));
      }
      NeoForge.EVENT_BUS.addListener(LivingDamageEvent.Post.class, this::onDamage);
      NeoForge.EVENT_BUS.addListener(ServerTickEvent.Post.class, this::onTick);
      this.level.getServer().tickRateManager().requestGameToSprint(200_000);
   }

   private void onDamage(LivingDamageEvent.Post event) {
      if (event.getEntity() instanceof Vindicator z && this.dummies.contains(z)) {
         double[] sum = this.sums.computeIfAbsent(Skills.striking == null ? "a swing" : Skills.striking.id(), k -> new double[3]);
         sum[0] += event.getNewDamage();
         sum[1]++;
         sum[2] = Math.max(sum[2], event.getNewDamage());
         z.setHealth(z.getMaxHealth());
      }
   }

   private void onTick(ServerTickEvent.Post event) {
      try {
         long now = this.level.getGameTime();
         if (this.fight < 0) {
            this.next();
         } else if (this.fight < this.fights.size()) {
            if (now - this.began >= MINUTE) {
               this.record(this.fights.get(this.fight));
               this.next();
            } else {
               this.step(this.fights.get(this.fight), now);
            }
         }
      } catch (Throwable t) {
         LOG.error("[classsim] fight {} failed", this.fight, t);
         this.next();
      }
   }

   private void next() {
      this.dummies.forEach(Entity::discard);
      this.dummies.clear();
      this.sums.clear();
      if (++this.fight >= this.fights.size()) {
         this.write();
         return;
      }
      Fight fight = this.fights.get(this.fight);
      PlayerData data = Sys.data(this.player);
      data.extra = new CompoundTag();
      Sys.setLevel(this.player, 100);
      for (Stat stat : new Stat[]{Stat.STRENGTH, Stat.VITALITY, Stat.AGILITY}) {
         data.stats[stat.ordinal()] = 100;
      }
      data.points = 0;
      this.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.WOODEN_SWORD));
      this.modifier(Attributes.ATTACK_DAMAGE, SWORD);
      this.modifier(Attributes.ATTACK_SPEED, SPEED);
      data.num(Mastery.Weapon.SWORD.dataKey(), 100 * Mastery.MAX_LEVEL * Mastery.MAX_LEVEL);
      Jobs.grant(this.player, fight.job());
      for (Skills.Skill skill : Skills.Skill.values()) {
         if (skill.job == fight.job()) {
            data.num("skill." + skill.id() + ".lvl", Skills.MAX_LEVEL - 1);
         }
      }
      Sys.applyAttributes(this.player);
      this.player.removeAllEffects();
      MoreSkills.reset();
      this.player.moveTo(CHUNK * 16 + 8.5, FLOOR_Y + 1.0, CHUNK * 16 + 8.5, 0.0F, 0.0F);
      this.player.setYHeadRot(0.0F);
      this.player.setDeltaMovement(Vec3.ZERO);
      double[][] places = {{0.0, 2.0}, {-1.6, 1.6}, {1.6, 1.6}, {-0.8, 2.9}, {0.8, 2.9}};
      for (int i = 0; i < fight.foes(); i++) {
         Vindicator z = EntityType.VINDICATOR.create(this.level);
         z.setPos(this.player.getX() + places[i][0], this.player.getY(), this.player.getZ() + places[i][1]);
         z.setNoAi(true);
         z.setPersistenceRequired();
         this.level.addFreshEntity(z);
         Mobs.setLevel(z, 100);
         z.getAttribute(Attributes.MAX_HEALTH).addPermanentModifier(new AttributeModifier(
            ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "balance_tank"), 1000.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
         z.setHealth(z.getMaxHealth());
         this.dummies.add(z);
      }
      this.began = this.level.getGameTime();
      this.nextSwing = this.began;
      this.mana = 0.0;
   }

   /** The bench's sword, in place of the wooden one's own modifiers: a fake hunter never ticks, so nothing puts those on. */
   private void modifier(net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
      this.player.getAttribute(attribute).addOrUpdateTransientModifier(new AttributeModifier(ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "bench_sword"), value, AttributeModifier.Operation.ADD_VALUE));
   }

   private void step(Fight fight, long now) {
      PlayerData data = Sys.data(this.player);
      long age = now - this.began;
      this.player.setHealth(Math.max(1.0F, this.player.getMaxHealth() * fight.health()));
      Vindicator main = this.dummies.get(0);
      this.dummies.forEach(z -> {
         z.setData(Mobs.POSTURE, 0);
         z.setDeltaMovement(Vec3.ZERO);
      });
      // what a fight brings besides: a blow taken every second, one slipped every four
      if (age % 20 == 10 && fight.job() == Jobs.Job.GUARDIAN) {
         Guardian.onStruck(new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(this.player,
            new net.neoforged.neoforge.common.damagesource.DamageContainer(this.level.damageSources().mobAttack(main), 20.0F)));
         float wound = Guardian.taken(this.player, this.player.getMaxHealth() * 0.05F);
         ClassKit.feed(this.player, wound / this.player.getMaxHealth() * ClassNumbers.RESOLVE_HURT);
      }
      if (fight.job() == Jobs.Job.BLADE_DANCER) {
         if (age % 80 == 40) {
            BladeDancer.slipped(this.player);
            if (MoreSkills.mirror(this.player)) {
               MoreSkills.answer(this.player, main, Skills.MAX_LEVEL);
               this.player.moveTo(CHUNK * 16 + 8.5, FLOOR_Y + 1.0, CHUNK * 16 + 8.5, 0.0F, 0.0F);
               this.player.setYHeadRot(0.0F);
            }
         }
         if (age % 20 == 5) {
            BladeDancer.dodged(this.player, 0.0);
         }
      }
      // one skill at a time, the rarest first; none during the Last Dance
      if (age % 10 == 0 && !BladeDancer.DANCES.containsKey(this.player.getUUID())) {
         Skills.Skill[] all = Skills.Skill.values();
         for (int i = all.length - 1; i >= 0; i--) {
            if (all[i].job == fight.job() && Skills.cooldownLeft(data, all[i], now) == 0L) {
               if (all[i] == Skills.Skill.LAST_DANCE && ClassKit.gauge(data) < 100.0F || all[i] == Skills.Skill.BLOOD_OATH && fight.health() < 0.5F) {
                  continue;
               }
               data.mana = 10_000.0F;
               if (Skills.cast(this.player, all[i])) {
                  this.mana += 10_000.0 - data.mana;
                  this.player.moveTo(CHUNK * 16 + 8.5, FLOOR_Y + 1.0, CHUNK * 16 + 8.5, 0.0F, 0.0F);
                  this.player.setYHeadRot(0.0F);
                  break;
               }
            }
         }
      }
      if (now >= this.nextSwing && !BladeDancer.DANCES.containsKey(this.player.getUUID()) && !Berserker.CHARGES.containsKey(this.player.getUUID())) {
         this.nextSwing = Math.max(this.nextSwing, now - 1.0) + 20.0 / this.player.getAttributeValue(Attributes.ATTACK_SPEED);
         main.invulnerableTime = 0;
         main.hurt(this.player.damageSources().playerAttack(this.player), (float)this.player.getAttributeValue(Attributes.ATTACK_DAMAGE));
      }
   }

   private void record(Fight fight) {
      double total = this.sums.values().stream().mapToDouble(s -> s[0]).sum();
      double[] swing = this.sums.getOrDefault("a swing", new double[]{0.0, 1.0, 0.0});
      this.rows.append(String.format(Locale.ROOT, "| %s | %d | %.1f | %.2f | %.0f | **%.0f** | %.0f | **%,.0f** | %.0f |\n", fight.name(), fight.foes(), this.player.getAttributeValue(Attributes.ATTACK_DAMAGE),
         this.player.getAttributeValue(Attributes.ATTACK_SPEED), this.player.getMaxHealth(), swing[0] / Math.max(1.0, swing[1]), swing[2], total, this.mana));
      this.sums.forEach((name, sum) -> this.parts.append(String.format(Locale.ROOT, "| %s, %d | %s | %.0f | %.0f | %.0f | %,.0f | %.0f%% |\n", fight.name(), fight.foes(), name, sum[1], sum[0] / sum[1], sum[2],
         sum[0], 100.0 * sum[0] / total)));
      LOG.info("[classsim] {} on {}: {}", fight.name(), fight.foes(), Math.round(total));
   }

   private void write() {
      String s = "# The Blade Dancer, the Berserker and the Guardian, measured\n\nWritten by `gradle --offline runClassServer` (ClassSim). The bench of `docs/CLASSES.md`: level 100, the stats that matter at 100, "
         + "a plain Skyforged sword, mastery 10, skill level 10, on level 100 vindicators that cannot die. A minute of swings at full speed, each on one creature (the pack's own swings strike several), and of every job "
         + "skill the moment it is ready. Assumed: the Blade Dancer slips a blow every four seconds and dodges once a second in the Slipstream; the Guardian is struck once a second for 5% of their health. "
         + "Mana is given freely and only counted. No staggers, no critical strikes, no enchantments.\n\n"
         + "| Class | Creatures | Attack damage | Swings a second | Health | A swing | The hardest | In the minute, all creatures | Mana |\n|---|---|---|---|---|---|---|---|---|\n" + this.rows
         + "\n## Where it comes from\n\n| Class, creatures | From | Blows | Each | The hardest | In the minute | Share |\n|---|---|---|---|---|---|---|\n" + this.parts;
      try {
         Files.createDirectories(this.out.getParent());
         Files.writeString(this.out, s);
         LOG.info("[classsim] written to {}", this.out);
      } catch (java.io.IOException e) {
         LOG.error("[classsim] could not write", e);
      }
      this.level.getServer().tickRateManager().stopSprinting();
      this.done.run();
   }
}
