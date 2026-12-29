package com.sololeveling;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sololeveling.Spells.Cast;
import com.sololeveling.Spells.Element;
import com.sololeveling.Spells.Spell;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

/** The Mage's part of the self-test: spell numbers, mana, marks, Mana Shell, Overchannel, Ember Field, Last Word. Runs without Spell Engine. */
final class SelfTestMage {
   private final ServerLevel level;
   private final FakePlayer player;
   private final PlayerData data;
   private final BiConsumer<String, Boolean> check;
   private final List<Entity> spawned = new ArrayList<>();
   private Vec3 home;

   SelfTestMage(ServerLevel level, FakePlayer player, PlayerData data, BiConsumer<String, Boolean> check) {
      this.level = level;
      this.player = player;
      this.data = data;
      this.check = check;
   }

   private static JsonObject file(String school, float coefficient, String cast, float cooldown, String item) {
      return JsonParser.parseString("{\"type\":\"ACTIVE\",\"school\":\"" + school + "\",\"active\":{\"cast\":" + cast + "},\"impacts\":[{\"action\":{\"type\":\"DAMAGE\",\"damage\":{"
         + "\"spell_power_coefficient\":" + coefficient + "}}}],\"cost\":{\"item\":{\"id\":\"" + item + "\"},\"cooldown\":{\"duration\":" + cooldown + "}}}").getAsJsonObject();
   }

   private Zombie zombie(double dx, double dz) {
      Zombie z = EntityType.ZOMBIE.create(this.level);
      z.setPos(this.home.x + dx, this.home.y, this.home.z + dz);
      z.setNoAi(true);
      z.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
      z.getAttribute(Attributes.ARMOR).setBaseValue(0.0);
      z.setHealth(1000.0F);
      this.level.addFreshEntity(z);
      this.spawned.add(z);
      return z;
   }

   private static float lost(LivingEntity z) {
      return z.getMaxHealth() - z.getHealth();
   }

   private void clear() {
      this.spawned.forEach(Entity::discard);
      this.spawned.clear();
      Mage.reset();
   }

   /** The first element's mark, then the second's spell, landing for 40. Returns the creature, one 2 blocks beside it and one 5 blocks away. */
   private Zombie[] pair(Spell first, Spell second) {
      this.clear();
      Zombie[] z = {this.zombie(0.0, 4.0), this.zombie(2.0, 4.0), this.zombie(-5.0, 4.0)};
      Mage.landed(this.player, z[0], first, new Cast(0L), 40.0F);
      Mage.landed(this.player, z[0], second, new Cast(0L), 40.0F);
      Mage.advance(this.level.getGameTime());
      return z;
   }

   void run() {
      this.home = this.player.position();
      Map<String, JsonObject> files = new HashMap<>();
      files.put("t:scorch", file("spell_power:fire", 0.6F, "{\"duration\":1.0}", 0.0F, "runes:fire_stone_rune"));
      files.put("t:shard", file("spell_power:frost", 0.6F, "{\"duration\":1.0}", 0.0F, ""));
      files.put("t:bolt", file("spell_power:arcane", 0.7F, "{\"duration\":1.0}", 0.0F, ""));
      files.put("t:dart", file("spell_power:lightning", 0.75F, "{\"duration\":1.0}", 0.0F, ""));
      files.put("t:nova", file("spell_power:frost", 0.2F, "{\"duration\":0.0}", 10.0F, ""));
      files.put("t:beam", file("spell_power:arcane", 1.0F, "{\"duration\":5.0,\"type\":\"CHANNEL\",\"channel\":{\"ticks\":25}}", 15.0F, ""));
      files.put("t:arrow", file("spell_engine:physical_ranged", 1.0F, "{\"duration\":1.0}", 8.0F, "minecraft:arrow"));
      Map<String, Spell> read = new HashMap<>();
      files.forEach((id, f) -> read.put(id, Spells.read(id, f)));
      Spell fire = read.get("t:scorch"), frost = read.get("t:shard"), arcane = read.get("t:bolt"), lightning = read.get("t:dart");
      Spell nova = read.get("t:nova"), beam = read.get("t:beam");

      Jobs.grant(this.player, Jobs.Job.MAGE);
      this.data.extra.remove("overchannel");
      // numbers
      this.check.accept("a quick spell is made to do 2,000 on the bench (" + arcane.factor() + ")", Math.abs(arcane.factor() * 0.7F * MageNumbers.BENCH - 2000.0F) < 1.0F && arcane.quick());
      this.check.accept("one of 10 seconds 10,000, a beam with 20 in all 20,000 for the whole of it", Math.abs(nova.factor() * 0.2F * MageNumbers.BENCH - 10000.0F) < 1.0F
         && beam.ticks() == 25 && Math.abs(beam.factor() * beam.landed() * MageNumbers.BENCH - 20000.0F) < 1.0F && Math.abs(beam.landed() - 5.0F) < 1.0E-3F);
      this.check.accept("mana: 40 quick, more at 10 seconds and at 20 the deeper the pool, none for an archer's (" + Spells.mana(this.data, nova) + ", " + Spells.mana(this.data, beam) + ")",
         Spells.mana(this.data, fire) == 40 && Spells.mana(this.data, nova) == Math.round((50.0F + 75.0F * Math.max(1.0F, Sys.maxMana(this.data) / MageNumbers.MANA_POOL)) * 0.8F)
            && Spells.mana(this.data, beam) == Math.round((50.0F + 138.0F * Math.max(1.0F, Sys.maxMana(this.data) / MageNumbers.MANA_POOL)) * 0.8F) && Spells.mana(this.data, read.get("t:arrow")) == 0);
      if (Spells.get(net.minecraft.resources.ResourceLocation.parse("wizards:fire_hydra")) != null) {
         Map<String, Cast> hydra = Map.of("wizards:fire_hydra", new Cast(1L));
         this.check.accept("a bolt cast in the hunter's name by a summon that cannot be hurt is the summoning spell's; the Elemental's stays its own",
            Spells.summoned("wizards:fireball", hydra).equals("wizards:fire_hydra") && Spells.summoned("wizards:arcane_bolt", hydra).equals("wizards:arcane_barrage")
               && Spells.summoned("wizards:frost_shard", hydra).equals("wizards:frost_shard"));
      }
      this.check.accept("a rune stone is a rune, an arrow is not", Spells.rune("runes:fire_stone_rune") && !Spells.rune("minecraft:arrow"));
      this.check.accept("wands and staves train their own mastery, a sword does not", Mastery.STAVES.matcher("wand_novice").find() && Mastery.STAVES.matcher("staff").find()
         && Mastery.STAVES.matcher("staff_arcane").find() && !Mastery.STAVES.matcher("iron_sword").find() && !Mastery.STAVES.matcher("quarterstaffer").find() && !Mastery.Weapon.STAFF.melee());

      // posture: a cast of many blows is one cast
      this.clear();
      Zombie sturdy = this.zombie(0.0, 4.0);
      Cast one = new Cast(0L);
      float[] took = new float[1];
      Spells.during(beam, one, () -> {
         for (int i = 0; i < 25; i++) {
            took[0] += Spells.posture(sturdy, 1.0E6F);
         }
      });
      this.check.accept("a whole cast takes a fifth of a creature's posture at most (" + took[0] + " of " + Combat.maxPosture(sturdy) + ")",
         Math.abs(took[0] - 0.2F * Combat.maxPosture(sturdy)) < 0.01F && Spells.now() == null);
      took[0] = 0.0F;
      Spells.during(fire, new Cast(0L), () -> took[0] = Spells.posture(sturdy, 1.0E6F));
      this.check.accept("a quick one a tenth", Math.abs(took[0] - 0.1F * Combat.maxPosture(sturdy)) < 0.01F);

      // marks
      this.clear();
      Zombie alone = this.zombie(0.0, 4.0);
      Cast cast = new Cast(0L);
      Mage.landed(this.player, alone, fire, cast, 40.0F);
      this.check.accept("a spell leaves its element's mark", Mage.marked(alone) == Element.FIRE);
      Mage.landed(this.player, alone, fire, new Cast(0L), 40.0F);
      Mage.advance(this.level.getGameTime());
      this.check.accept("the same element sets nothing off", Mage.marked(alone) == Element.FIRE && lost(alone) == 0.0F);
      Zombie[] z = this.pair(fire, frost);
      this.check.accept("fire and frost burst over what is near (" + lost(z[0]) + ", " + lost(z[1]) + ", " + lost(z[2]) + ")",
         Math.abs(lost(z[0]) - 20.0F) < 0.1F && Math.abs(lost(z[1]) - 20.0F) < 0.1F && lost(z[2]) == 0.0F && Mage.marked(z[0]) == null && Mage.marked(z[1]) == null);
      Mage.advance(this.level.getGameTime());
      this.check.accept("and set nothing else off", Math.abs(lost(z[0]) - 20.0F) < 0.1F);
      z = this.pair(frost, arcane);
      this.check.accept("frost and arcane shatter, heavy on the one (" + lost(z[0]) + ")", Math.abs(lost(z[0]) - 30.0F) < 0.1F && lost(z[1]) == 0.0F);
      z = this.pair(arcane, fire);
      this.check.accept("arcane and fire: the mark goes over to those near", Math.abs(lost(z[0]) - 10.0F) < 0.1F && Mage.marked(z[1]) == Element.ARCANE && Mage.marked(z[2]) == Element.ARCANE
         && lost(z[1]) == 0.0F);
      z = this.pair(frost, lightning);
      this.check.accept("lightning and frost: the charge runs on (" + lost(z[0]) + ", " + lost(z[1]) + ")", Math.abs(lost(z[0]) - 16.0F) < 0.1F && Math.abs(lost(z[1]) - 16.0F) < 0.1F);
      z = this.pair(lightning, fire);
      this.check.accept("lightning and fire throw the target (" + lost(z[0]) + ")", Math.abs(lost(z[0]) - 24.0F) < 0.1F && z[0].getDeltaMovement().y > 0.3 && lost(z[1]) == 0.0F);
      this.data.mana = 0.0F;
      z = this.pair(lightning, arcane);
      this.check.accept("lightning and arcane give half the spell's mana back (" + this.data.mana + ")", Math.abs(this.data.mana - 20.0F) < 0.01F && Math.abs(lost(z[0]) - 10.0F) < 0.1F);
      this.clear();
      Zombie held = this.zombie(0.0, 4.0);
      Mage.landed(this.player, held, fire, new Cast(0L), 40.0F);
      JsonObject strikes = JsonParser.parseString("{\"school\":\"spell_power:physical_melee\",\"active\":{},\"cost\":{\"cooldown\":{\"duration\":8.0}}}").getAsJsonObject();
      JsonObject whirl = JsonParser.parseString("{\"school\":\"spell_power:physical_melee\",\"active\":{\"cast\":{\"type\":\"CHANNEL\",\"duration\":8.0}},\"cost\":{\"cooldown\":{\"duration\":30.0}}}").getAsJsonObject();
      JsonObject perk = JsonParser.parseString("{\"school\":\"spell_power:physical_melee\",\"type\":\"MODIFIER\"}").getAsJsonObject();
      this.check.accept("a sword's move costs 25 mana, the longest 45, a perk of the skill tree none", Spells.read("rpg_series:swift_strikes", strikes).mana() == 25
         && Spells.read("rpg_series:whirlwind", whirl).mana() == 45 && Spells.read("skill_tree_rpgs:perk", perk).mana() == 0);
      Spell hail = Spells.read("t:hail", file("spell_power:frost", 1.0F, "{\"duration\":5.0,\"type\":\"CHANNEL\",\"channel\":{\"ticks\":25}}", 10.0F, ""));
      Cast hold = new Cast(0L);
      for (int i = 0; i < 25; i++) {
         Mage.landed(this.player, held, hail, hold, 4.0F);
      }
      Mage.advance(this.level.getGameTime());
      this.check.accept("a held spell sets one mark off a cast, for five of its hits (" + lost(held) + ")", Math.abs(lost(held) - 10.0F) < 0.1F && Mage.marked(held) == null);

      // Mana Shell
      this.data.mana = 100.0F;
      var blow = new LivingDamageEvent.Pre(this.player, new DamageContainer(this.level.damageSources().mobAttack(sturdy), 40.0F));
      Mage.onBlow(blow);
      this.check.accept("Mana Shell: a quarter of a blow costs mana, not health (" + blow.getNewDamage() + ", " + this.data.mana + ")",
         Math.abs(blow.getNewDamage() - 30.0F) < 0.01F && Math.abs(this.data.mana - 90.0F) < 0.01F);
      this.data.mana = 4.0F;
      blow = new LivingDamageEvent.Pre(this.player, new DamageContainer(this.level.damageSources().mobAttack(sturdy), 40.0F));
      Mage.onBlow(blow);
      this.check.accept("with little mana it takes what there is", Math.abs(blow.getNewDamage() - 36.0F) < 0.01F && this.data.mana == 0.0F);
      int was = this.data.level;
      this.data.level = 39;
      this.check.accept("it comes at level 40", !Mage.shell(this.data));
      this.data.level = 54;
      this.check.accept("Overchannel at 55, Ember Field at 70, Last Word at 100", !Skills.unlocked(this.data, Skills.Skill.OVERCHANNEL) && Skills.unlocked(this.data, Skills.Skill.ARCANE_LANCE));
      this.data.level = 70;
      boolean seventy = Skills.unlocked(this.data, Skills.Skill.OVERCHANNEL) && Skills.unlocked(this.data, Skills.Skill.EMBER_FIELD) && !Skills.unlocked(this.data, Skills.Skill.LAST_WORD);
      this.data.level = Math.max(100, was);
      this.check.accept("each when its level is reached", seventy && Skills.unlocked(this.data, Skills.Skill.LAST_WORD));

      // Overchannel
      int plain = Spells.mana(this.data, fire), lance = Skills.manaCost(this.data, Skills.Skill.ARCANE_LANCE);
      this.ready(Skills.Skill.OVERCHANNEL);
      this.check.accept("Overchannel: spells come at once, at twice the mana", Skills.cast(this.player, Skills.Skill.OVERCHANNEL) && Mage.overchannelled(this.player)
         && Spells.mana(this.data, fire) == plain * 2 && Skills.manaCost(this.data, Skills.Skill.ARCANE_LANCE) == lance * 2);
      Mage.endOverchannel(this.player);
      this.check.accept("and it ends", !Mage.overchannelled(this.player) && Spells.mana(this.data, fire) == plain && MageNumbers.overchannelTicks(10) == 200);

      // Ember Field
      this.clear();
      Zombie near = this.zombie(0.0, 4.0), out = this.zombie(0.0, 12.0);
      this.aim(near);
      Mage.mark(near, Element.FROST);
      this.ready(Skills.Skill.EMBER_FIELD);
      boolean burning = Skills.cast(this.player, Skills.Skill.EMBER_FIELD) && Mage.EMBERS.size() == 1;
      long now = this.level.getGameTime();
      for (int t = 1; t <= MageNumbers.EMBER_TICKS + 1; t++) {
         Mage.advance(now + t);
      }
      this.check.accept("Ember Field burns what stands in it for 8 seconds and sets its frost off (" + lost(near) + ")", burning && lost(near) > 0.0F && lost(out) == 0.0F
         && Mage.marked(near) == null && Mage.EMBERS.isEmpty());

      // Last Word
      float[] full = new float[2];
      for (int i = 0; i < 2; i++) {
         this.clear();
         Zombie last = this.zombie(0.0, 4.0);
         this.aim(last);
         last.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100000.0);
         last.setHealth(last.getMaxHealth());
         this.ready(Skills.Skill.LAST_WORD);
         this.data.mana = Sys.maxMana(this.data) * (i == 0 ? 1.0F : 0.5F);
         boolean spoken = Skills.cast(this.player, Skills.Skill.LAST_WORD);
         this.check.accept("Last Word takes all the mana (" + this.data.mana + ")", spoken && this.data.mana == 0.0F);
         Mage.advance(this.level.getGameTime() + MageNumbers.WORD_DELAY);
         full[i] = lost(last);
      }
      this.check.accept("from half the mana it is half as strong (" + full[0] + ", " + full[1] + ")", full[0] > 0.0F && Math.abs(full[1] / full[0] - 0.5F) < 0.02F);
      this.ready(Skills.Skill.LAST_WORD);
      this.data.mana = 1.0F;
      this.check.accept("without mana it is not spoken", !Skills.cast(this.player, Skills.Skill.LAST_WORD));

      // scrolls
      this.check.accept("spell scrolls: sure and the strongest from the last of the Citadel and the descent's bosses, fewer and weaker from a stash",
         SpellLoot.odds(CitadelSpoils.LAST).equals(new SpellLoot.Odds(1.0F, 4, 4)) && SpellLoot.odds(CitadelSpoils.PATIENT).least() == 4
            && SpellLoot.odds(CitadelSpoils.STASH).chance() < SpellLoot.odds(CitadelSpoils.ROOM).chance() && SpellLoot.odds(CitadelSpoils.floor(3, false)) == SpellLoot.REPLAY);
      this.clear();
      this.support();
      this.data.level = was;
      this.data.mana = 0.0F;
   }

   private static boolean near(float a, float b) {
      return Math.abs(a - b) < 0.02F;
   }

   private net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent blow(net.minecraft.world.damagesource.DamageSource source, LivingEntity victim) {
      return new net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent(victim, new DamageContainer(source, 100.0F));
   }

   /** What lands of twelve blows of 5,000 in one second on a boss with a limit. */
   private float burst(boolean skill) {
      var boss = Deep.SURGEON.get().create(this.level);
      float landed = 0.0F;
      Mastery.skillDamage = skill;
      for (int i = 0; i < 12; i++) {
         var blow = new LivingDamageEvent.Pre(boss, new DamageContainer(this.level.damageSources().playerAttack(this.player), 5000.0F));
         CitadelSpoils.onBossHurt(blow);
         landed += blow.getNewDamage();
      }
      Mastery.skillDamage = false;
      boss.discard();
      return landed;
   }

   /** The Support Mage: the path, heals, shields, hymns, cleansing, and the skill under which nobody falls. */
   private void support() {
      this.clear();
      Support.reset();
      Party.reset();
      Map<java.util.UUID, net.minecraft.server.level.ServerPlayer> all = new HashMap<>();
      all.put(this.player.getUUID(), this.player);
      var lookupWas = Party.lookup;
      Party.lookup = all::get;
      int[] slotsWere = new int[Skills.SLOTS];
      for (int i = 0; i < slotsWere.length; i++) {
         slotsWere[i] = this.data.num("slot." + i);
      }
      int levelWas = this.data.level;
      FakePlayer friend = SelfTest.hunter(this.level, "SupportBryn", this.player, all), other = SelfTest.hunter(this.level, "SupportCole", this.player, all);
      try {
         this.data.level = 100;
         Party.create(this.player);
         Party.join(friend, Party.of(this.player));
         Party.join(other, Party.of(this.player));
         friend.setPos(this.home.x + 3.0, this.home.y, this.home.z);
         other.setPos(this.home.x - 3.0, this.home.y, this.home.z);
         // looks ahead at nobody
         this.player.setYRot(180.0F);
         this.player.setYHeadRot(180.0F);
         this.player.setXRot(0.0F);

         // the path
         this.check.accept("a new Mage walks the attacker's path", !Support.is(this.data) && Skills.unlocked(this.data, Skills.Skill.LAST_WORD) && !Skills.unlocked(this.data, Skills.Skill.MENDING_LIGHT));
         for (int i = 0; i < Skills.SLOTS; i++) {
            this.data.num("slot." + i, 0);
         }
         Skills.assign(this.player, 2, Skills.Skill.LAST_WORD.ordinal());
         Skills.assign(this.player, 0, Skills.Skill.ARCANE_LANCE.ordinal());
         Support.fought(this.player);
         this.check.accept("the path cannot be changed in a fight", !Support.choose(this.player, 1) && !Support.is(this.data) && Support.refused(this.data, this.level.getGameTime()));
         Support.reset();
         boolean taken = Support.choose(this.player, 1);
         this.check.accept("outside one it can: the support's skills open and the attacker's close", taken && Support.is(this.data) && Skills.unlocked(this.data, Skills.Skill.NONE_SHALL_FALL)
            && !Skills.unlocked(this.data, Skills.Skill.LAST_WORD) && !Skills.cast(this.player, Skills.Skill.OVERCHANNEL));
         boolean gone = true;
         for (int i = 0; i < Skills.SLOTS; i++) {
            gone &= Skills.slot(this.data, i) != Skills.Skill.LAST_WORD;
         }
         Support.choose(this.player, 0);
         this.check.accept("each path keeps its own slots", gone && Skills.slot(this.data, 2) == Skills.Skill.LAST_WORD && Skills.slot(this.data, 0) == Skills.Skill.ARCANE_LANCE);
         Support.choose(this.player, 1);

         // damage
         Zombie z = this.zombie(0.0, 4.0);
         Support.choose(this.player, 0);
         var attack = this.blow(this.level.damageSources().playerAttack(this.player), z);
         Mastery.skillDamage = true;
         Jobs.onHit(attack);
         Mastery.skillDamage = false;
         Support.choose(this.player, 1);
         this.check.accept("a Mage's damage is lowered at the end (" + attack.getAmount() + ")", near(attack.getAmount(), 90.0F));
         var struck = this.blow(this.level.damageSources().playerAttack(this.player), z);
         Mastery.skillDamage = true;
         Jobs.onHit(struck);
         Mastery.skillDamage = false;
         this.check.accept("a support does half of that (" + struck.getAmount() + ")", near(struck.getAmount(), 45.0F));

         // a boss's limit a second holds everybody but a Mage's magic
         float magic = this.burst(true), sword = this.burst(false);
         this.check.accept("a boss's limit a second does not hold a Mage's magic (" + magic + " of 60000 landed), but a blow of theirs with a sword (" + sword + ")",
            near(magic, 60000.0F) && sword < 15000.0F);
         Mastery.skillDamage = true;
         boolean mage = Jobs.mageDamage(this.level.damageSources().playerAttack(this.player)) && !Jobs.mageDamage(this.level.damageSources().playerAttack(friend));
         Mastery.skillDamage = false;
         this.check.accept("a Mage's skills are their magic, another job's are not", mage);

         // the healing spells
         float bench = MageNumbers.HEAL_POWER * 0.5F;
         friend.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
         float full = friend.getMaxHealth();
         this.check.accept("a support's Heal is a share of the friend's health (" + Support.spellHeal(this.player, friend, "paladins:heal", bench, 0.5F) + " of " + full + ")",
            near(Support.spellHeal(this.player, friend, "paladins:heal", bench, 0.5F), full * 0.15F));
         this.check.accept("never less than the spell itself, and half on oneself", near(Support.spellHeal(this.player, other, "paladins:heal", bench, 0.5F), bench)
            && near(Support.spellHeal(this.player, this.player, "paladins:heal", 500.0F, 0.5F), 250.0F));
         this.data.num("mage.path", 0);
         this.check.accept("an attacker's heals do half", near(Support.spellHeal(this.player, friend, "paladins:heal", 60.0F, 0.5F), 30.0F));
         this.data.num("mage.path", 1);

         // mending, and what is too much
         friend.setHealth(100.0F);
         other.setHealth(other.getMaxHealth());
         this.ready(Skills.Skill.MENDING_LIGHT);
         boolean mended = Skills.cast(this.player, Skills.Skill.MENDING_LIGHT);
         this.check.accept("Mending Light finds the most hurt friend (" + friend.getHealth() + ")", mended && friend.getHealth() > 180.0F && Support.shielded(friend) == 0.0F);
         friend.setHealth(full - 10.0F);
         Support.mend(this.player, friend, 110.0F, friend::heal);
         this.check.accept("half of what is healed too much is a shield (" + Support.shielded(friend) + ")", friend.getHealth() == full && near(Support.shielded(friend), 50.0F)
            && near(friend.getAbsorptionAmount(), 50.0F));
         Support.mend(this.player, friend, 5000.0F, friend::heal);
         this.check.accept("a tenth of full health at most", near(Support.shielded(friend), full * 0.1F));

         // shields
         friend.setAbsorptionAmount(friend.getAbsorptionAmount() - 30.0F);
         this.check.accept("a blow eats the shield, and a smaller one does not take its place", near(Support.shielded(friend), 70.0F) && !Support.shield(friend, 60.0F, 100)
            && Support.shield(friend, 80.0F, 100) && near(friend.getAbsorptionAmount(), 80.0F));
         Support.advance(this.level.getGameTime() + 101L, List.of());
         this.check.accept("its time over, it is gone", friend.getAbsorptionAmount() == 0.0F && Support.shielded(friend) == 0.0F);
         this.ready(Skills.Skill.AUREOLE);
         this.check.accept("Aureole shields the whole party, oneself by half", Skills.cast(this.player, Skills.Skill.AUREOLE) && Support.shielded(friend) > 0.0F && Support.shielded(other) > 0.0F
            && Math.abs(Support.shielded(this.player) / this.player.getMaxHealth() * 2.0F - Support.shielded(other) / other.getMaxHealth()) < 0.01F);
         Support.reset();

         // hymns
         List<net.minecraft.server.level.ServerPlayer> hunters = List.of(this.player, friend, other);
         this.data.extra.remove("mage.hymn");
         this.ready(Skills.Skill.BATTLE_HYMN);
         Skills.cast(this.player, Skills.Skill.BATTLE_HYMN);
         Support.sing(hunters);
         float bonus = Support.hymnBonus(Skills.level(this.data, Skills.Skill.BATTLE_HYMN));
         var hit = this.blow(this.level.damageSources().playerAttack(friend), z);
         Support.onIncoming(hit);
         this.check.accept("the first hymn: the party hits harder (" + hit.getAmount() + ")", near(hit.getAmount(), 100.0F * (1.0F + bonus)) && Support.hears(Sys.data(other), Support.Hymn.MIGHT));
         this.ready(Skills.Skill.BATTLE_HYMN);
         Skills.cast(this.player, Skills.Skill.BATTLE_HYMN);
         // a second support singing the same adds nothing
         PlayerData twin = Sys.data(other);
         twin.level = 100;
         twin.num("job", Jobs.Job.MAGE.ordinal());
         twin.num("mage.path", 1);
         twin.num("mage.hymn", 2);
         Support.sing(hunters);
         var taken2 = this.blow(this.level.damageSources().mobAttack(z), friend);
         Support.onIncoming(taken2);
         this.check.accept("the second: it is hurt less, and two of a kind do not add up (" + taken2.getAmount() + ")", near(taken2.getAmount(), 100.0F * (1.0F - bonus))
            && Support.blessed(friend, Support.Hymn.MIGHT) == 0.0F);
         twin.num("mage.path", 0);
         double slow = friend.getAttributeValue(Attributes.ATTACK_SPEED);
         this.ready(Skills.Skill.BATTLE_HYMN);
         Skills.cast(this.player, Skills.Skill.BATTLE_HYMN);
         Support.sing(hunters);
         double quick = friend.getAttributeValue(Attributes.ATTACK_SPEED);
         friend.setPos(this.home.x + 60.0, this.home.y, this.home.z);
         Support.sing(hunters);
         this.check.accept("the third: quicker hands, and out of hearing it stops (" + slow + ", " + quick + ")", quick > slow && friend.getAttributeValue(Attributes.ATTACK_SPEED) == slow
            && !Support.hears(Sys.data(friend), Support.Hymn.HASTE));
         friend.setPos(this.home.x + 3.0, this.home.y, this.home.z);

         // cleansing
         friend.forceAddEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WEAKNESS, 200), null);
         friend.forceAddEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 200), null);
         friend.setRemainingFireTicks(100);
         this.ready(Skills.Skill.CLEAR_WATERS);
         this.check.accept("Clear Waters takes the bad off and leaves the good", Skills.cast(this.player, Skills.Skill.CLEAR_WATERS) && !friend.hasEffect(net.minecraft.world.effect.MobEffects.WEAKNESS)
            && friend.hasEffect(net.minecraft.world.effect.MobEffects.DAMAGE_BOOST) && !friend.isOnFire());
         friend.removeAllEffects();

         // none shall fall
         this.ready(Skills.Skill.NONE_SHALL_FALL);
         boolean sworn = Skills.cast(this.player, Skills.Skill.NONE_SHALL_FALL) && Support.unbroken(friend) && Support.unbroken(this.player);
         friend.setHealth(40.0F);
         friend.setAbsorptionAmount(0.0F);
         DamageContainer heavy = new DamageContainer(this.level.damageSources().mobAttack(z), 9000.0F);
         Support.onBlow(new LivingDamageEvent.Pre(friend, heavy));
         var death = new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(friend, this.level.damageSources().mobAttack(z));
         friend.setHealth(0.0F);
         MoreSkills.onDeath(death);
         var kill = new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(friend, this.level.damageSources().genericKill());
         MoreSkills.onDeath(kill);
         this.check.accept("None Shall Fall: no blow goes below one health (" + heavy.getNewDamage() + "), only /kill does", sworn && near(heavy.getNewDamage(), 39.0F) && death.isCanceled()
            && friend.getHealth() == 1.0F && !kill.isCanceled());
         Support.advance(this.level.getGameTime() + MageNumbers.unbrokenTicks(Skills.MAX_LEVEL) + 1L, List.of());
         this.check.accept("and it passes", !Support.unbroken(friend));
      } finally {
         Mastery.skillDamage = false;
         Support.reset();
         for (FakePlayer hunter : new FakePlayer[] {friend, other}) {
            Support.sing(List.of(hunter));
            hunter.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20.0);
            hunter.removeAllEffects();
            hunter.clearFire();
            hunter.setHealth(hunter.getMaxHealth());
            hunter.setData(SoloLeveling.DATA, new PlayerData());
         }
         Party.reset();
         Party.lookup = lookupWas;
         for (String key : List.copyOf(this.data.extra.getAllKeys())) {
            if (key.startsWith("mage.") || key.equals("hymn.on") || key.equals("unbroken.until")) {
               this.data.extra.remove(key);
            }
         }
         Support.sing(List.of(this.player));
         for (int i = 0; i < slotsWere.length; i++) {
            this.data.num("slot." + i, slotsWere[i]);
         }
         this.data.level = levelWas;
         this.clear();
      }
   }

   private void ready(Skills.Skill skill) {
      this.data.time("cd." + skill.id(), 0L);
      this.data.mana = Sys.maxMana(this.data);
   }

   private void aim(LivingEntity target) {
      this.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, target.getBoundingBox().getCenter());
      this.player.setYHeadRot(this.player.getYRot());
   }
}
