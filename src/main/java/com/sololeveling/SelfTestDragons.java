package com.sololeveling;

import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** {@link Dragons}: the numbers always, and with -PwithDragons the real dragons: bitten with, fed, tamed in high-level land. */
final class SelfTestDragons {
   private static final String MOD = "saintsdragons", CODE = "com.leon.saintsdragons.server.entity.";
   private final ServerLevel level;
   private final FakePlayer beside;
   private final BiConsumer<String, Boolean> check;
   private final Vec3 spot;
   private ServerPlayer owner;

   SelfTestDragons(ServerLevel level, FakePlayer beside, BiConsumer<String, Boolean> check) {
      this.level = level;
      this.beside = beside;
      this.check = check;
      this.spot = beside.position().add(0.0, 80.0, 0.0);
   }

   private static boolean near(double a, double b) {
      return Math.abs(a - b) <= 0.005 * Math.max(1.0, Math.abs(b));
   }

   void run() throws ReflectiveOperationException {
      StringBuilder bites = new StringBuilder();
      boolean even = true;
      for (int at : new int[] {25, 50, 100, 200}) {
         double taken = 15.0 * Dragons.damage(at) * (1.0 - Mobs.defence(at)), count = 20.0 * Mobs.healthFactor(at, false) / taken;
         even &= count > 5.0 && count < 5.7;
         bites.append(at).append(": ").append(String.format("%.1f", count)).append(' ');
      }
      this.check.accept("a tamed Raevyx's bite takes the same share of a same-level zombie at every level (bites " + bites.toString().trim() + ")", even);
      this.check.accept("a dragon is never weaker for its owner's level, and bosses take half of what is added", Dragons.damage(0) == 1.0 && Dragons.damage(1) == 1.0
         && Dragons.health(1) == 1.0 && near(Dragons.bossDamage(100) - 1.0, (Dragons.damage(100) - 1.0) / 2.0));
      if (!ModList.get().isLoaded(MOD)) {
         return;
      }
      this.owner = new ServerPlayer(this.level.getServer(), this.level, new GameProfile(UUID.nameUUIDFromBytes("sl-tamer".getBytes()), "Tamer"), ClientInformation.createDefault());
      this.owner.connection = this.beside.connection;
      this.owner.setGameMode(GameType.SURVIVAL);
      this.owner.setData(SoloLeveling.DATA, new PlayerData());
      this.owner.moveTo(this.spot.x, this.spot.y, this.spot.z, 0.0F, 0.0F);
      this.level.addNewPlayer(this.owner);
      try {
         for (String name : List.of("raevyx", "ignivorus", "atroxiia", "cindervane", "stegonaut", "varasuchus", "volitans", "nulljaw")) {
            this.dragon(name);
         }
         this.nameless();
         this.ultimate();
      } finally {
         this.level.removePlayerImmediately(this.owner, Entity.RemovalReason.DISCARDED);
      }
   }

   private TamableAnimal make(String name, int land) {
      TamableAnimal dragon = (TamableAnimal)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath(MOD, name)).create(this.level);
      dragon.moveTo(this.spot.x, this.spot.y, this.spot.z + 2.0, 0.0F, 0.0F);
      dragon.setNoAi(true);
      if (land > 0) {
         Mobs.setLevel(dragon, land);
      }
      return dragon;
   }

   private TamableAnimal tame(TamableAnimal dragon, int ownerLevel) {
      dragon.setTame(true, true);
      dragon.setOwnerUUID(this.owner.getUUID());
      Sys.data(this.owner).level = ownerLevel;
      this.look(dragon);
      return dragon;
   }

   /** The dragon's own look at its owner, through the real event. */
   private void look(TamableAnimal dragon) {
      int was = dragon.tickCount;
      dragon.tickCount = 40 - dragon.getId() % 40;
      NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(dragon));
      dragon.tickCount = was;
   }

   private Mob prey() {
      Mob zombie = EntityType.HUSK.create(this.level);
      zombie.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
      zombie.getAttribute(Attributes.ARMOR).setBaseValue(0.0);
      zombie.setHealth(zombie.getMaxHealth());
      zombie.moveTo(this.spot.x, this.spot.y, this.spot.z + 3.0, 0.0F, 0.0F);
      return zombie;
   }

   private double takes(LivingEntity victim, DamageSource source, float amount) {
      victim.invulnerableTime = 0;
      float before = victim.getHealth();
      victim.hurt(source, amount);
      return before - victim.getHealth();
   }

   private void dragon(String name) {
      TamableAnimal wild = this.make(name, 0);
      double plain = wild.getMaxHealth();
      this.look(wild);
      double wildBite = this.takes(this.prey(), this.level.damageSources().mobAttack(wild), 10.0F);
      this.check.accept(name + ": a wild one stays as it was (" + plain + " health, bite of 10 takes " + wildBite + ")", wild.getMaxHealth() == plain && near(wildBite, 10.0));

      TamableAnimal mine = this.make(name, 0);
      mine.setHealth(mine.getMaxHealth() / 2.0F);
      this.tame(mine, 100);
      double bite = this.takes(this.prey(), this.level.damageSources().mobAttack(mine), 10.0F);
      this.check.accept(name + ": tamed by a level 100 hunter it has " + mine.getMaxHealth() + " health, still half of it, and a bite of 10 takes " + bite,
         near(mine.getMaxHealth(), plain * Dragons.health(100)) && near(mine.getHealth(), mine.getMaxHealth() / 2.0) && near(bite, 10.0 * Dragons.damage(100)));

      Item food = name.equals("nulljaw") ? Items.CHORUS_FRUIT : Items.COD;
      TamableAnimal young = this.tame(this.make(name, 0), 1);
      if (name.equals("atroxiia")) {
         // its owner's hand gets "needs a saddle" for everything, food too, until it wears one (DragonSaddleInteractionHelper)
         this.give(young, Items.SADDLE);
         this.give(mine, Items.SADDLE);
      }
      double flat = this.fed(young, food);
      // the owner is level 1 for the young one: without this the grown one shrinks mid-meal whenever its look at its owner falls on that tick (1 run in 40)
      this.tame(mine, 100);
      double grown = this.fed(mine, food);
      this.check.accept(name + ": food heals as many times more as its health has grown (" + flat + " at level 1, " + grown + " at 100)", flat > 0.0 && near(grown, flat * Dragons.health(100)));

      this.tame(mine, 50);
      this.check.accept(name + ": it follows its owner's level down too (" + mine.getMaxHealth() + ")", near(mine.getMaxHealth(), plain * Dragons.health(50)));

      TamableAnimal strong = this.make(name, 100);
      double came = strong.getMaxHealth();
      this.tame(strong, 60);
      this.check.accept(name + ": one from level 100 land keeps the health it came with (" + came + ")", came > plain && near(strong.getMaxHealth(), came));
      this.check.accept(name + ": its land's level no longer raises its attack beside the owner's", strong.getAttribute(Attributes.ATTACK_DAMAGE) == null
         || strong.getAttribute(Attributes.ATTACK_DAMAGE).getModifier(Mobs.MODIFIER) == null);
      double own = this.takes(mine, this.level.damageSources().explosion(mine, mine), 5.0F);
      this.check.accept(name + ": its own blast does it no added harm (" + own + ")", own <= 5.01);
   }

   private void give(TamableAnimal dragon, Item item) {
      this.owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item, 4));
      this.owner.setShiftKeyDown(false);
      this.owner.interactOn(dragon, InteractionHand.MAIN_HAND);
   }

   private double fed(TamableAnimal dragon, Item food) {
      dragon.setHealth(dragon.getMaxHealth() * 0.3F);
      float before = dragon.getHealth();
      this.give(dragon, food);
      NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(dragon));
      return dragon.getHealth() - before;
   }

   /** The three attacks whose damage names no attacker, by the mod's own code. */
   private void nameless() throws ReflectiveOperationException {
      TamableAnimal cindervane = this.tame(this.make("cindervane", 0), 100);
      Mob victim = this.prey();
      this.level.addFreshEntity(victim);
      victim.setHealth(victim.getMaxHealth());
      try {
         for (var method : Class.forName(CODE + "dragons.util.DragonDestructionManager").getDeclaredMethods()) {
            if (method.getName().equals("damageEntities")) {
               method.setAccessible(true);
               float before = victim.getHealth();
               victim.invulnerableTime = 0;
               method.invoke(null, this.level, cindervane, victim.position(), 2.0, 4.0F, 0);
               double took = before - victim.getHealth(), due = 4.0 * Dragons.damage(100) * (1.0 - Mobs.defence(Mobs.level(victim)));
               this.check.accept("a tamed dragon's fire burst grows too, though it names nobody (" + took + " of " + due + ")", near(took, due));
            }
         }
         this.check.accept("and other magic does not (" + this.takes(victim, this.level.damageSources().magic(), 4.0F) + ")",
            near(this.takes(victim, this.level.damageSources().magic(), 4.0F), 4.0 * 1.0));
      } finally {
         victim.discard();
      }
      for (String[] one : new String[][] {{"ability.abilities.atroxiia.AtroxiiaGungnirStabAbility", "damageTargets"}, {"ability.abilities.cindervane.CindervaneFireBodyAbility", "applyFireAura"},
         {"ability.abilities.ignivorus.IgnivorusUltimateAbility", "applyPenaltyHealth"}}) {
         boolean ours = java.util.Arrays.stream(Class.forName(CODE + one[0]).getDeclaredMethods()).anyMatch(m -> m.getName().contains("sololeveling$"));
         this.check.accept("the System is in " + one[0].substring(one[0].lastIndexOf('.') + 1), ours);
      }
   }

   private void ultimate() throws ReflectiveOperationException {
      TamableAnimal ignivorus = this.tame(this.make("ignivorus", 0), 100);
      ignivorus.setHealth(ignivorus.getMaxHealth());
      Object type = Class.forName("com.leon.saintsdragons.common.registry.ModAbilities").getField("IGNIVORUS_ULTIMATE").get(null);
      Class<?> kind = Class.forName(CODE + "ability.abilities.ignivorus.IgnivorusUltimateAbility");
      Object ability = kind.getConstructors()[0].newInstance(type, ignivorus);
      this.owner.startRiding(ignivorus, true);
      var penalty = java.util.Arrays.stream(kind.getDeclaredMethods()).filter(m -> m.getName().equals("applyPenaltyHealth")).findFirst().orElseThrow();
      penalty.setAccessible(true);
      penalty.invoke(ability, ignivorus);
      this.owner.stopRiding();
      this.check.accept("the ridden ultimate leaves Ignivorus the same share of its health as before (" + ignivorus.getHealth() + " of " + ignivorus.getMaxHealth() + ")",
         near(ignivorus.getHealth() / ignivorus.getMaxHealth(), 50.0 / 450.0));
   }
}
