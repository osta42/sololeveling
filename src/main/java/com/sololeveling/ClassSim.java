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
      /** Whether the hunter can fall: then it is the time they stand that counts. */
      boolean mortal() {
         return this.health < 0.0F;
      }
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
   /** Falls in this minute, the blow before armour and what of it was left at the first one. */
   private int falls;
   private float blow, wound;
   private final StringBuilder stands = new StringBuilder();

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
      for (int foes : new int[]{1, 3}) {
         this.fights.add(new Fight("Blade Dancer", Jobs.Job.BLADE_DANCER, -1.0F, foes));
         this.fights.add(new Fight("Berserker", Jobs.Job.BERSERKER, -1.0F, foes));
         this.fights.add(new Fight("Guardian", Jobs.Job.GUARDIAN, -1.0F, foes));
      }
      if (Boolean.getBoolean("sololeveling.classsim.plain")) {
         ClassNumbers.plainBlows(); // new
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
      net.minecraft.world.item.Item[] armour = {net.minecraft.world.item.Items.NETHERITE_HELMET, net.minecraft.world.item.Items.NETHERITE_CHESTPLATE, net.minecraft.world.item.Items.NETHERITE_LEGGINGS,
         net.minecraft.world.item.Items.NETHERITE_BOOTS};
      net.minecraft.world.entity.EquipmentSlot[] slots = {net.minecraft.world.entity.EquipmentSlot.HEAD, net.minecraft.world.entity.EquipmentSlot.CHEST, net.minecraft.world.entity.EquipmentSlot.LEGS,
         net.minecraft.world.entity.EquipmentSlot.FEET};
      for (int i = 0; i < 4; i++) {
         this.player.setItemSlot(slots[i], new net.minecraft.world.item.ItemStack(armour[i]));
         this.player.getItemBySlot(slots[i]).forEachModifier(slots[i], (attribute, modifier) -> {
            var instance = this.player.getAttribute(attribute);
            if (instance != null) {
               instance.addOrUpdateTransientModifier(modifier);
            }
         });
      }
      Jobs.grant(this.player, fight.job());
      for (Skills.Skill skill : Skills.Skill.values()) {
         if (skill.job == fight.job()) {
            data.num("skill." + skill.id() + ".lvl", Skills.MAX_LEVEL - 1);
         }
      }
      Sys.applyAttributes(this.player);
      this.player.removeAllEffects();
      this.player.setHealth(this.player.getMaxHealth());
      this.player.setAbsorptionAmount(0.0F);
      this.falls = 0;
      this.wound = 0.0F;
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
      if (!fight.mortal()) {
         this.player.setHealth(Math.max(1.0F, this.player.getMaxHealth() * fight.health()));
      }
      Vindicator main = this.dummies.get(0);
      this.dummies.forEach(z -> {
         z.setData(Mobs.POSTURE, 0);
         z.setDeltaMovement(Vec3.ZERO);
      });
      // every creature strikes once a second; every fourth blow finds a dodge in its way, whoever is dodging
      for (int i = 0; i < this.dummies.size(); i++) {
         if (age % 20 == 10 + 3 * i) {
            if (age / 20 % 4 == 3) {
               Skills.IFRAMES.merge(this.player.getUUID(), now + 1L, Math::max);
            }
            this.struck(this.dummies.get(i));
         }
      }
      if (age % 20 == 5) {
         BladeDancer.dodged(this.player, 0.0); // new
      }
      // one skill at a time, the rarest first; none during the Last Dance
      if (age % 10 == 0 && !this.dancing()) {
         Skills.Skill[] all = Skills.Skill.values();
         for (int i = all.length - 1; i >= 0; i--) {
            if (all[i].job == fight.job() && Skills.cooldownLeft(data, all[i], now) == 0L) {
               if (all[i] == Skills.Skill.LAST_DANCE && ClassKit.gauge(data) < 100.0F) continue; // new
               if (all[i].id().equals("unbowed") && fight.mortal() && this.player.getHealth() > this.player.getMaxHealth() * 0.35F) {
                  continue; // kept for when it is needed
               }
               if (all[i] == Skills.Skill.BLOOD_OATH && !fight.mortal() && fight.health() < 0.5F) {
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
      if (now >= this.nextSwing && !this.dancing()) {
         this.nextSwing = Math.max(this.nextSwing, now - 1.0) + 20.0 / this.player.getAttributeValue(Attributes.ATTACK_SPEED);
         main.invulnerableTime = 0;
         main.hurt(this.player.damageSources().playerAttack(this.player), (float)this.player.getAttributeValue(Attributes.ATTACK_DAMAGE));
      }
   }

   /** Busy with a skill that leaves no hand free. */
   private boolean dancing() {
      if (BladeDancer.DANCES.containsKey(this.player.getUUID()) || Berserker.CHARGES.containsKey(this.player.getUUID())) return true; // new
      return false;
   }

   /** One blow of a creature through all the rules but the game's own refusal to hurt a fake hunter. */
   private void struck(Vindicator from) {
      var source = this.level.damageSources().mobAttack(from);
      this.blow = (float)from.getAttributeValue(Attributes.ATTACK_DAMAGE);
      var container = new net.neoforged.neoforge.common.damagesource.DamageContainer(source, this.blow);
      if (NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(this.player, container)).isCanceled()) {
         // Mirrorstep went behind the creature: back to the mark
         this.player.moveTo(CHUNK * 16 + 8.5, FLOOR_Y + 1.0, CHUNK * 16 + 8.5, 0.0F, 0.0F);
         this.player.setYHeadRot(0.0F);
         return;
      }
      container.setNewDamage(net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(this.player, container.getNewDamage(), source, this.player.getArmorValue(),
         (float)this.player.getAttributeValue(Attributes.ARMOR_TOUGHNESS)));
      float shield = Math.min(this.player.getAbsorptionAmount(), container.getNewDamage());
      container.setNewDamage(container.getNewDamage() - shield);
      NeoForge.EVENT_BUS.post(new LivingDamageEvent.Pre(this.player, container));
      this.player.setAbsorptionAmount(this.player.getAbsorptionAmount() - shield);
      float left = container.getNewDamage();
      if (this.wound == 0.0F) {
         this.wound = left;
      }
      float health = this.player.getHealth() - left;
      this.player.setHealth(Math.max(0.5F, health));
      NeoForge.EVENT_BUS.post(new LivingDamageEvent.Post(this.player, container));
      if (health <= 0.0F) {
         this.falls++;
         this.player.setHealth(this.player.getMaxHealth());
      }
   }

   private void record(Fight fight) {
      double total = this.sums.values().stream().mapToDouble(s -> s[0]).sum();
      if (fight.mortal()) {
         this.stands.append(String.format(Locale.ROOT, "| %s | %d | %.0f | %.1f | %.1f | %s | %,.0f |\n", fight.name(), fight.foes(), this.player.getMaxHealth(), this.blow, this.wound,
            this.falls == 0 ? "the whole minute" : String.format(Locale.ROOT, "%.0f s (%d falls)", 60.0 / this.falls, this.falls), total / 60.0));
         LOG.info("[classsim] {} against {}: {} falls", fight.name(), fight.foes(), this.falls);
         return;
      }
      double[] swing = this.sums.getOrDefault("a swing", new double[]{0.0, 1.0, 0.0});
      double biggest = this.sums.values().stream().mapToDouble(s -> s[2]).max().orElse(0.0);
      this.rows.append(String.format(Locale.ROOT, "| %s | %d | %.1f | %.2f | **%.0f** | %.0f | **%,.0f** | %,.0f | %.0f |\n", fight.name(), fight.foes(), this.player.getAttributeValue(Attributes.ATTACK_DAMAGE),
         this.player.getAttributeValue(Attributes.ATTACK_SPEED), swing[0] / Math.max(1.0, swing[1]), biggest, total / 60.0, total, this.mana));
      this.sums.forEach((name, sum) -> this.parts.append(String.format(Locale.ROOT, "| %s, %d | %s | %.0f | %.0f | %.0f | %,.0f | %.0f%% |\n", fight.name(), fight.foes(), name, sum[1], sum[0] / sum[1], sum[2],
         sum[0], 100.0 * sum[0] / total)));
      LOG.info("[classsim] {} on {}: {}", fight.name(), fight.foes(), Math.round(total));
   }

   private void write() {
      String s = "# The Blade Dancer, the Berserker and the Guardian, measured\n\nWritten by `gradle --offline runClassServer` (ClassSim). The bench of `docs/CLASSES.md`: level 100, the stats that matter at 100, "
         + "a plain Skyforged sword, mastery 10, skill level 10, on level 100 vindicators that cannot die. A minute of swings at full speed, each on one creature (the pack's own swings strike several), and of every job "
         + "skill the moment it is ready. Every creature strikes once a second and every fourth blow is dodged; the Blade Dancer dodges once a second in the Slipstream. "
         + "Mana is given freely and only counted. Netherite armour. No staggers, no critical strikes, no enchantments, no second weapon.\n\n"
         + "| Class | Creatures | Attack damage | Swings a second | A swing | The biggest hit | A second, all creatures | In the minute | Mana |\n|---|---|---|---|---|---|---|---|---|\n" + this.rows
         + "\n## How long they stand\n\nThe same, but the hunter's health is their own, with no food, potions or natural healing. \"Lands\" is the first blow after armour and the class's own guard. A hunter who falls starts again at full health.\n\n"
         + "| Class | Creatures | Health | A blow | Lands | Stands | Damage a second meanwhile |\n|---|---|---|---|---|---|---|\n" + this.stands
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
