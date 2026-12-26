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
      this.check.accept("one of 10 seconds 5,000, a beam with 20 in all 10,000 for the whole of it", Math.abs(nova.factor() * 0.2F * MageNumbers.BENCH - 5000.0F) < 1.0F
         && beam.ticks() == 25 && Math.abs(beam.factor() * beam.landed() * MageNumbers.BENCH - 10000.0F) < 1.0F && Math.abs(beam.landed() - 5.0F) < 1.0E-3F);
      this.check.accept("mana: 40 quick, 100 at 10 seconds, 150 at 20, none for an archer's (" + Spells.mana(this.data, nova) + ", " + Spells.mana(this.data, beam) + ")",
         Spells.mana(this.data, fire) == 40 && Spells.mana(this.data, nova) == 100 && Spells.mana(this.data, beam) == 150 && Spells.mana(this.data, read.get("t:arrow")) == 0);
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
      this.data.level = was;
      this.data.mana = 0.0F;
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
