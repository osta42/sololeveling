package com.sololeveling;

import com.sololeveling.Skills.Skill;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

/** The Guardian's, the Berserker's and the Blade Dancer's part of the self-test (docs/CLASSES.md). A fake hunter neither ticks nor moves, so time is stepped by hand. */
final class SelfTestClasses {
   private static final String[] OLD = {"QUICKSTEP", "GRASP", "REND", "DREAD", "VEIL", "TEMPEST", "RIFTSTEP", "SUNDER", "SECOND_WIND", "GRAVEWELL", "SEVERANCE", "ZENITH", "RIBBON_CUT", "MIRRORSTEP",
      "BLOOD_OATH", "RUIN", "ARCANE_LANCE", "RIMEBIND", "FANFIRE", "QUARRY_MARK", "BULWARK", "AEGIS", "BREAKING_ROAR", "ECHO_EDGE", "UNDYING_EMBER", "CINDERFALL", "OVERCHANNEL", "EMBER_FIELD", "LAST_WORD"};
   private final ServerLevel level;
   private final FakePlayer player;
   private final PlayerData data;
   private final BiConsumer<String, Boolean> check;
   private final List<Entity> spawned = new ArrayList<>();
   private Vec3 home;

   SelfTestClasses(ServerLevel level, FakePlayer player, PlayerData data, BiConsumer<String, Boolean> check) {
      this.level = level;
      this.player = player;
      this.data = data;
      this.check = check;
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

   private static boolean near(double a, double b) {
      return Math.abs(a - b) < 0.01 * Math.max(1.0, Math.abs(b));
   }

   private void clear() {
      this.spawned.forEach(Entity::discard);
      this.spawned.clear();
      this.player.moveTo(this.home.x, this.home.y, this.home.z, 0.0F, 0.0F);
      this.player.setYHeadRot(0.0F);
      this.player.setDeltaMovement(Vec3.ZERO);
      this.player.setHealth(this.player.getMaxHealth());
      Skills.IFRAMES.remove(this.player.getUUID());
      ClassKit.jobChanged(this.player);
   }

   private void job(Jobs.Job job) {
      Jobs.grant(this.player, job);
      this.clear();
   }

   private boolean cast(Skill skill) {
      this.data.time("cd." + skill.id(), 0L);
      this.data.mana = 10000.0F;
      return Skills.cast(this.player, skill);
   }

   private long now() {
      return this.level.getGameTime();
   }

   private float gauge() {
      return ClassKit.gauge(this.data);
   }

   private LivingIncomingDamageEvent blowOn(LivingEntity on, LivingEntity from, float amount) {
      return new LivingIncomingDamageEvent(on, new DamageContainer(from instanceof ServerPlayer p ? this.level.damageSources().playerAttack(p) : this.level.damageSources().mobAttack(from), amount));
   }

   private float swing(LivingEntity on) {
      LivingIncomingDamageEvent event = this.blowOn(on, this.player, 10.0F);
      Jobs.onHit(event);
      return event.getAmount();
   }

   void run() {
      this.home = this.player.position();
      ItemStack held = this.player.getMainHandItem().copy();
      this.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
      try {
         this.shared();
         this.guardian();
         this.party();
         this.berserker();
         this.dancer();
      } finally {
         this.job(Jobs.Job.NONE);
         this.player.setItemInHand(InteractionHand.MAIN_HAND, held);
      }
   }

   private void shared() {
      // skills are saved by their place in the list: a merge that moves one would mix up every hunter's slots
      List<String> order = java.util.Arrays.stream(Skill.values()).map(Enum::name).toList();
      List<String> old = List.of(OLD), mage = List.of("MENDING_LIGHT", "WARDING_SHELL", "BATTLE_HYMN", "CLEAR_WATERS", "AUREOLE", "NONE_SHALL_FALL"),
         close = List.of("GATEBREAKER", "SANCTUM", "OATHWALL", "WARPATH", "RED_HARVEST", "UNBOWED", "SLIPSTREAM", "RAZOR_WALTZ", "LAST_DANCE");
      this.check.accept("every skill of 2.76.0 stands where it stood", order.size() >= old.size() && order.subList(0, old.size()).equals(old));
      List<String> whole = new ArrayList<>(old);
      whole.addAll(mage);
      whole.addAll(close);
      this.check.accept("then the Support Mage's six, then these nine (fails until claude/support-mage is merged in: DO NOT INSTALL before that)", order.size() >= whole.size() && order.subList(0, whole.size()).equals(whole));
      boolean levels = true;
      for (Jobs.Job job : new Jobs.Job[]{Jobs.Job.GUARDIAN, Jobs.Job.BERSERKER, Jobs.Job.BLADE_DANCER}) {
         levels &= java.util.Arrays.stream(Skill.values()).filter(s -> s.job == job).map(s -> s.unlockLevel).filter(l -> l > 40).toList().equals(List.of(55, 70, 100));
      }
      this.check.accept("the three close fighters have new skills at 55, 70 and 100", levels);
      this.job(Jobs.Job.NONE);
      ClassKit.feed(this.player, 50.0F);
      this.check.accept("without one of their jobs there is no gauge", this.gauge() == 0.0F);
      this.job(Jobs.Job.BERSERKER);
      ClassKit.feed(this.player, 250.0F);
      this.check.accept("a gauge fills to 100 and no further", this.gauge() == 100.0F);
      ClassKit.drain(this.player, this.now() + ClassNumbers.REST - 5);
      boolean held = this.gauge() == 100.0F;
      ClassKit.drain(this.player, this.now() + ClassNumbers.REST + 5);
      this.check.accept("it holds for five seconds after the last blow, then drains (" + this.gauge() + ")", held && near(this.gauge(), 100.0F - ClassNumbers.DRAIN));
      Jobs.grant(this.player, Jobs.Job.GUARDIAN);
      this.check.accept("another job starts empty", this.gauge() == 0.0F);
   }

   private void guardian() {
      this.job(Jobs.Job.NONE);
      float plain = this.player.getMaxHealth();
      this.job(Jobs.Job.GUARDIAN);
      this.check.accept("a Guardian has a quarter more health (" + plain + " to " + this.player.getMaxHealth() + ")", near(this.player.getMaxHealth(), plain * 1.25F));
      this.check.accept("a Guardian's health is behind their blows, up to a limit (" + ClassKit.weight(412.0F, 83.3F) + ")", near(ClassKit.weight(412.0F, 83.3F), 1.396) && ClassKit.weight(5000.0F, 1.0F) == 3.0F);
      Zombie front = this.zombie(0.0, 3.0), beside = this.zombie(2.0, 3.0), behind = this.zombie(0.0, -3.0);
      this.check.accept("and the swing shows it", near(this.swing(front), 10.0F * ClassKit.hand(this.player, Jobs.Job.GUARDIAN)) && this.swing(front) > 10.0F);
      boolean cast = this.cast(Skill.GATEBREAKER);
      float once = lost(front);
      this.check.accept("Gatebreaker strikes all in front, none behind (" + once + ")", cast && once > 0.0F && lost(beside) > 0.0F && lost(behind) == 0.0F);
      this.check.accept("and breaks two fifths of their posture", Combat.posture(front) >= Combat.maxPosture(front) * 0.39F || Combat.staggered(front));
      this.clear();
      this.data.time("cd.gatebreaker", 0L);
      this.data.mana = 100.0F;
      this.check.accept("with nothing in front it costs nothing", !Skills.cast(this.player, Skill.GATEBREAKER) && this.data.mana == 100.0F && Skills.cooldownLeft(this.data, Skill.GATEBREAKER, this.now()) == 0L);
      front = this.zombie(0.0, 3.0);
      ClassKit.feed(this.player, 100.0F);
      this.cast(Skill.GATEBREAKER);
      this.check.accept("full Resolve makes it half as strong again and is spent (" + lost(front) + ")", near(lost(front), once * 1.5F) && this.gauge() == 0.0F);

      this.clear();
      ClassKit.feed(this.player, 100.0F);
      this.check.accept("full Resolve takes a fifth off a blow", near(Guardian.taken(this.player, 100.0F), 80.0));
      this.clear();
      ClassKit.parried(this.player);
      this.check.accept("a parry builds Resolve", near(this.gauge(), ClassNumbers.RESOLVE_PARRY));
      Zombie foe = this.zombie(0.0, 2.0);
      this.cast(Skill.BULWARK);
      Guardian.onStruck(this.blowOn(this.player, foe, 5.0F));
      Guardian.onStruck(this.blowOn(this.player, foe, 5.0F));
      Guardian.advance(this.now());
      float answer = lost(foe);
      Guardian.advance(this.now());
      this.check.accept("Bulwark Cry strikes back, once for two blows at once (" + answer + ")", answer > 0.0F && lost(foe) == answer);
      MoreSkills.reset();

      // Sanctum
      this.clear();
      Zombie inside = this.zombie(4.0, 0.0), outside = this.zombie(12.0, 0.0);
      Cow cow = EntityType.COW.create(this.level);
      cow.setPos(this.home.x - 3.0, this.home.y, this.home.z);
      this.level.addFreshEntity(cow);
      this.spawned.add(cow);
      this.player.setHealth(this.player.getMaxHealth() * 0.5F);
      float health = this.player.getHealth();
      boolean ground = this.cast(Skill.SANCTUM);
      Guardian.advance(this.now() + ClassNumbers.SANCTUM_EVERY);
      this.check.accept("a Sanctum heals and burns each second (" + (this.player.getHealth() - health) + ", " + lost(inside) + "), only foes on it", ground && this.player.getHealth() > health && lost(inside) > 0.0F
         && lost(outside) == 0.0F && lost(cow) == 0.0F);
      Guardian.advance(this.now() + ClassNumbers.SANCTUM_TICKS + 1);
      this.check.accept("and is gone after ten seconds", Guardian.SANCTUMS.isEmpty());

      // Oathwall, alone
      this.clear();
      inside = this.zombie(4.0, 0.0);
      boolean up = this.cast(Skill.OATHWALL);
      float half = Guardian.taken(this.player, 100.0F);
      Guardian.Wall wall = Guardian.WALLS.get(this.player.getUUID());
      this.check.accept("behind the Oathwall the Guardian takes half", up && near(half, 50.0) && near(wall.held, 50.0));
      this.check.accept("what it held makes the burst up to three times as strong", ClassNumbers.WALL_MOST == Guardian.burstShare(400.0F, 400.0F) && Guardian.burstShare(0.0F, 400.0F) == 1.0F && near(Guardian.burstShare(200.0F, 400.0F), 2.0));
      Guardian.advance(this.now() + ClassNumbers.wallTicks(1));
      this.check.accept("it comes down in a burst (" + lost(inside) + ")", lost(inside) > 0.0F && Guardian.WALLS.isEmpty());
   }

   /** What a Guardian is worth to the others. */
   private void party() {
      var lookupWas = Party.lookup;
      Map<UUID, ServerPlayer> all = new HashMap<>();
      Party.reset();
      Party.lookup = all::get;
      FakePlayer friend = FakePlayerFactory.get(this.level, new com.mojang.authlib.GameProfile(UUID.nameUUIDFromBytes("ClassFriend".getBytes()), "ClassFriend"));
      friend.setData(SoloLeveling.DATA, new PlayerData());
      all.put(friend.getUUID(), friend);
      all.put(this.player.getUUID(), this.player);
      try {
         this.job(Jobs.Job.GUARDIAN);
         friend.moveTo(this.home.x + 3.0, this.home.y, this.home.z);
         friend.setHealth(friend.getMaxHealth());
         float alone = Guardian.taken(friend, 100.0F);
         Party.create(this.player);
         Party.join(friend, Party.of(this.player));
         float covered = Guardian.taken(friend, 100.0F);
         friend.moveTo(this.home.x + 14.0, this.home.y, this.home.z);
         float far = Guardian.taken(friend, 100.0F);
         this.check.accept("a Guardian close by takes 15% off a friend's wounds (" + alone + ", " + covered + ", " + far + ")", alone == 100.0F && near(covered, 85.0) && far == 100.0F);
         friend.moveTo(this.home.x + 3.0, this.home.y, this.home.z);
         Zombie hunter = this.zombie(0.0, 2.0);
         hunter.setTarget(friend);
         Guardian.turn(this.player, hunter);
         this.check.accept("a creature the Guardian strikes leaves the friend alone", hunter.getTarget() == this.player);
         this.cast(Skill.OATHWALL);
         float before = this.player.getHealth();
         float held = Guardian.taken(friend, 100.0F);
         Guardian.Wall wall = Guardian.WALLS.get(this.player.getUUID());
         float owed = wall.owed;
         this.check.accept("behind the Oathwall a friend takes a fifth of that (" + held + "), a sixth of the rest is the Guardian's (" + owed + ")", near(held, 17.0) && near(owed, 68.0 / 6.0));
         wall.owed = 1.0E6F;
         Guardian.advance(this.now() / 10 * 10 + 10);
         this.check.accept("and it never takes their last", before > 1.0F && this.player.getHealth() == 1.0F);
         this.clear();
         friend.setHealth(1.0F);
         this.cast(Skill.SANCTUM);
         Guardian.advance(this.now() + ClassNumbers.SANCTUM_EVERY);
         this.check.accept("a Sanctum heals the friend", friend.getHealth() > 1.0F);
      } finally {
         Party.reset();
         Party.lookup = lookupWas;
         friend.setData(SoloLeveling.DATA, new PlayerData());
      }
   }

   private void berserker() {
      this.job(Jobs.Job.BERSERKER);
      Zombie foe = this.zombie(0.0, 2.0);
      float sword = this.swing(foe);
      this.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_AXE));
      float axe = this.swing(foe);
      this.player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
      this.check.accept("a Berserker's sword is 1.7 times a sword, an axe 2.1 (" + sword + ", " + axe + ")", near(sword, 17.0) && near(axe, 21.0));
      ClassKit.feed(this.player, 100.0F);
      this.player.setHealth(0.001F);
      this.check.accept("at the brink with full Fury all of it nearly doubles (" + this.swing(foe) + ")", near(this.swing(foe), 17.0 * 1.3 * 1.5));
      this.player.setHealth(10.0F);
      foe.invulnerableTime = 0;
      foe.hurt(this.level.damageSources().playerAttack(this.player), 5.0F);
      this.check.accept("and every blow heals a little (" + this.player.getHealth() + ")", this.player.getHealth() > 10.0F);

      // Warpath
      this.clear();
      Zombie first = this.zombie(0.0, 1.6), off = this.zombie(6.0, 1.5);
      boolean charge = this.cast(Skill.WARPATH);
      long began = this.now();
      for (int t = 1; t <= 40; t++) {
         Berserker.advance(began + t);
      }
      this.check.accept("a Warpath takes along what is in its way and slams it down (" + lost(first) + ")", charge && lost(first) > 0.0F && lost(off) == 0.0F && Berserker.CHARGES.isEmpty());
      this.check.accept("which feeds Fury", this.gauge() >= ClassNumbers.WARPATH_FURY);
      Berserker.CHARGES.put(this.player.getUUID(), new Berserker.Charge(this.player, new Vec3(0.0, 0.0, 1.0), began, 1));
      LivingKnockBackEvent shove = new LivingKnockBackEvent(this.player, 0.5F, 1.0, 0.0);
      Berserker.onKnockback(shove);
      this.check.accept("and nothing turns it aside", shove.isCanceled());

      // Red Harvest
      this.clear();
      Zombie close = this.zombie(0.0, 2.0), middle = this.zombie(4.0, 0.0), wide = this.zombie(-5.6, 0.0);
      this.player.setHealth(this.player.getMaxHealth() * 0.3F);
      float health = this.player.getHealth();
      this.cast(Skill.RED_HARVEST);
      boolean one = lost(close) > 0.0F && lost(middle) == 0.0F;
      Berserker.advance(this.now() + ClassNumbers.HARVEST_EVERY);
      boolean two = lost(middle) > 0.0F && lost(wide) == 0.0F;
      Berserker.advance(this.now() + 2L * ClassNumbers.HARVEST_EVERY);
      this.check.accept("Red Harvest reaches further with each of its three sweeps (" + lost(close) + ", " + lost(middle) + ", " + lost(wide) + ")", one && two && lost(wide) > 0.0F && lost(close) > lost(middle));
      this.check.accept("and heals for each creature cut (" + (this.player.getHealth() - health) + ")", near(this.player.getHealth() - health, this.player.getMaxHealth() * ClassNumbers.HARVEST_HEAL * 6.0F));

      // Unbowed
      this.clear();
      this.player.setHealth(12.0F);
      boolean stands = this.cast(Skill.UNBOWED);
      Zombie killer = this.zombie(0.0, 2.0);
      LivingDamageEvent.Pre wound = new LivingDamageEvent.Pre(this.player, new DamageContainer(this.level.damageSources().mobAttack(killer), 500.0F));
      Berserker.onWound(wound);
      this.check.accept("Unbowed: Fury is full, and a blow of 500 leaves one point of health (" + wound.getNewDamage() + " of 12)", stands && this.gauge() == 100.0F && near(wound.getNewDamage(), 11.0));
      LivingDamageEvent.Pre abyss = new LivingDamageEvent.Pre(this.player, new DamageContainer(this.level.damageSources().fellOutOfWorld(), 500.0F));
      Berserker.onWound(abyss);
      this.check.accept("the void still takes them", abyss.getNewDamage() == 500.0F);
      Berserker.advance(this.now() + ClassNumbers.unbowedTicks(1));
      this.check.accept("at its end a third of the health returns (" + this.player.getHealth() + ")", near(this.player.getHealth(), 12.0F + this.player.getMaxHealth() * ClassNumbers.UNBOWED_HEAL));
      LivingDamageEvent.Pre after = new LivingDamageEvent.Pre(this.player, new DamageContainer(this.level.damageSources().mobAttack(killer), 5000.0F));
      Berserker.onWound(after);
      this.check.accept("and then a blow can kill again", after.getNewDamage() == 5000.0F);
   }

   private void dancer() {
      this.job(Jobs.Job.BLADE_DANCER);
      Zombie foe = this.zombie(0.0, 2.0);
      this.check.accept("a Blade Dancer's blow is half as strong again (" + this.swing(foe) + ")", near(this.swing(foe), 15.0));
      // a slipped blow
      this.data.time("cd.ribbon_cut", this.now() + 100L);
      BladeDancer.slipped(this.player);
      BladeDancer.slipped(this.player);
      this.check.accept("a slipped blow builds Flow and brings the skills back two seconds sooner, once for a crowd", near(this.gauge(), ClassNumbers.FLOW_SLIP)
         && Skills.cooldownLeft(this.data, Skill.RIBBON_CUT, this.now()) == 100L - ClassNumbers.SLIP_TICKS);
      this.clear();
      Skills.IFRAMES.put(this.player.getUUID(), this.now() + 5L);
      foe = this.zombie(0.0, 2.0);
      LivingIncomingDamageEvent through = this.blowOn(this.player, foe, 5.0F);
      Skills.onDamage(through);
      this.check.accept("a dodge that a blow goes through counts as one", through.isCanceled() && this.gauge() > 0.0F);
      this.clear();
      ClassKit.feed(this.player, 100.0F);
      foe = this.zombie(0.0, 2.0);
      int missed = 0;
      for (int i = 0; i < 1000; i++) {
         LivingIncomingDamageEvent blow = this.blowOn(this.player, foe, 5.0F);
         BladeDancer.onIncoming(blow);
         missed += blow.isCanceled() ? 1 : 0;
      }
      this.check.accept("at full Flow about one blow in five misses (" + missed + " of 1000)", missed > 140 && missed < 260);
      this.check.accept("and every blow is a fifth stronger", near(this.swing(foe), 18.0));

      // Slipstream
      this.clear();
      foe = this.zombie(0.0, 3.0);
      Zombie aside = this.zombie(5.0, 0.0);
      boolean before = BladeDancer.dodged(this.player, 0.0) == 0;
      this.cast(Skill.SLIPSTREAM);
      int cut = BladeDancer.dodged(this.player, 0.0);
      this.check.accept("in the Slipstream a dodge cuts what it passes (" + lost(foe) + "), at no other time", before && cut == 1 && lost(foe) > 0.0F && lost(aside) == 0.0F && BladeDancer.streaming(this.player));

      // Razor Waltz
      this.clear();
      foe = this.zombie(0.0, 3.0);
      Zombie far = this.zombie(8.0, 0.0);
      boolean waltz = this.cast(Skill.RAZOR_WALTZ);
      long began = this.now();
      BladeDancer.advance(began + ClassNumbers.WALTZ_EVERY);
      float each = lost(foe);
      for (int t = ClassNumbers.WALTZ_EVERY + 1; t <= 200; t++) {
         foe.setHealth(1000.0F);
         BladeDancer.advance(began + t);
      }
      this.check.accept("a Razor Waltz cuts all round and ends (" + each + ")", waltz && each > 0.0F && lost(far) == 0.0F && BladeDancer.WALTZES.isEmpty());

      // Last Dance
      this.clear();
      this.data.time("cd.last_dance", 0L);
      this.data.mana = 100.0F;
      this.check.accept("no Last Dance without a foe, and nothing paid", !Skills.cast(this.player, Skill.LAST_DANCE) && this.data.mana == 100.0F);
      foe = this.zombie(0.0, 3.0);
      ClassKit.feed(this.player, 100.0F);
      boolean dance = this.cast(Skill.LAST_DANCE);
      BladeDancer.Dance running = BladeDancer.DANCES.get(this.player.getUUID());
      this.check.accept("a Last Dance spends all Flow for its full strength, and nothing touches the dancer", dance && running != null && running.share == 1.0F && this.gauge() == 0.0F
         && Skills.IFRAMES.getOrDefault(this.player.getUUID(), 0L) > this.now() + ClassNumbers.DANCE_CUTS * ClassNumbers.DANCE_EVERY && BladeDancer.danceShare(0.0F) == ClassNumbers.DANCE_LEAST);
      int cuts = 0;
      float last = 0.0F;
      began = this.now();
      for (int t = 1; t <= 60; t++) {
         foe.setHealth(1000.0F);
         BladeDancer.advance(began + t);
         if (lost(foe) > 0.0F) {
            cuts++;
            last = lost(foe);
         }
      }
      this.check.accept("twelve cuts and a last one (" + cuts + ", " + last + ")", cuts == ClassNumbers.DANCE_CUTS + 1 && BladeDancer.DANCES.isEmpty());
      // two foes: when the first falls it goes on to the next
      this.clear();
      foe = this.zombie(0.0, 3.0);
      Zombie next = this.zombie(3.0, 2.0);
      this.player.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, foe.getBoundingBox().getCenter());
      this.player.setYHeadRot(this.player.getYRot());
      this.cast(Skill.LAST_DANCE);
      BladeDancer.advance(began + ClassNumbers.DANCE_EVERY);
      foe.discard();
      BladeDancer.advance(began + 2L * ClassNumbers.DANCE_EVERY);
      this.check.accept("when its foe falls it goes on to the next (" + lost(next) + ")", lost(next) > 0.0F);
      this.clear();
   }
}
