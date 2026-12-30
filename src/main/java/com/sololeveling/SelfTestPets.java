package com.sololeveling;

import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Pets and mounts (docs/PETS.md): every kind of blow on a hunter's own, on a stranger's and on a party member's, so a route that harms
 * nothing at all fails too; then what the party list shows, and that a pet counts for nothing in a party. With -PwithDragons also
 * the eight dragons, with -PwithSpells Spell Engine's own question.
 */
final class SelfTestPets {
   private interface Route {
      void strike(LivingEntity pet);
   }

   private final ServerLevel level;
   private final FakePlayer beside;
   private final BiConsumer<String, Boolean> check;
   private final Map<UUID, ServerPlayer> all = new HashMap<>();
   private final List<Entity> made = new ArrayList<>();
   private ServerPlayer a, b;
   private Vec3 spot;

   SelfTestPets(ServerLevel level, FakePlayer beside, BiConsumer<String, Boolean> check) {
      this.level = level;
      this.beside = beside;
      this.check = (what, ok) -> check.accept("pets: " + what, ok);
   }

   private ServerPlayer hunter(String name) {
      ServerPlayer hunter = new ServerPlayer(this.level.getServer(), this.level, new GameProfile(UUID.nameUUIDFromBytes(("sl-pets-" + name).getBytes()), name),
         ClientInformation.createDefault());
      hunter.connection = this.beside.connection;
      hunter.setGameMode(GameType.SURVIVAL);
      hunter.setData(SoloLeveling.DATA, new PlayerData());
      hunter.moveTo(this.spot.x, this.spot.y, this.spot.z, 0.0F, 0.0F);
      this.all.put(hunter.getUUID(), hunter);
      this.level.addNewPlayer(hunter);
      return hunter;
   }

   private <T extends LivingEntity> T stand(T pet) {
      pet.moveTo(this.spot.x, this.spot.y, this.spot.z + 1.5, 180.0F, 0.0F);
      ((Mob)pet).setNoAi(true);
      return pet;
   }

   private Wolf wolf(ServerPlayer owner) {
      Wolf wolf = this.stand(EntityType.WOLF.create(this.level));
      wolf.setTame(true, false);
      wolf.setOwnerUUID(owner.getUUID());
      return wolf;
   }

   private AbstractHorse horse(ServerPlayer owner) {
      AbstractHorse horse = this.stand(EntityType.HORSE.create(this.level));
      horse.setTamed(true);
      horse.setOwnerUUID(owner.getUUID());
      return horse;
   }

   private TamableAnimal dragon(String name, ServerPlayer owner) {
      TamableAnimal dragon = this.stand((TamableAnimal)BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.fromNamespaceAndPath("saintsdragons", name)).create(this.level));
      dragon.setTame(true, true);
      dragon.setOwnerUUID(owner.getUUID());
      return dragon;
   }

   private void fresh(LivingEntity pet) {
      if (pet.getMaxHealth() < 1000.0F) {
         pet.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
      }
      pet.setHealth(pet.getMaxHealth());
      pet.removeAllEffects();
      pet.clearFire();
      pet.invulnerableTime = 0;
      pet.setOnGround(true);
      pet.setDeltaMovement(Vec3.ZERO);
      this.a.setOnGround(true);
      this.a.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      this.level.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, pet.getBoundingBox().inflate(8.0)).forEach(Entity::discard);
   }

   /** What came of it for this creature: empty if nothing. */
   private static String harmed(LivingEntity one) {
      return (one.isRemoved() ? "changed " : "") + (one.getHealth() < one.getMaxHealth() ? "hurt " : "") + (one.getRemainingFireTicks() > 0 ? "burning " : "")
         + (one.getActiveEffects().stream().anyMatch(e -> !e.getEffect().value().isBeneficial()) ? "effect " : "")
         + (one.getDeltaMovement().lengthSqr() > 1.0E-6 ? "pushed " : "");
   }

   private String result(Route route, LivingEntity pet) {
      this.fresh(pet);
      route.strike(pet);
      return harmed(pet).trim();
   }

   private void armed() {
      ItemStack sword = new ItemStack(Items.IRON_SWORD);
      sword.enchant(this.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.FIRE_ASPECT), 2);
      this.a.setItemInHand(InteractionHand.MAIN_HAND, sword);
      try {
         var ticker = LivingEntity.class.getDeclaredField("attackStrengthTicker");
         ticker.setAccessible(true);
         ticker.setInt(this.a, 100);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private Map<String, Route> routes() {
      Map<String, Route> routes = new LinkedHashMap<>();
      routes.put("a burning sword", pet -> {
         this.armed();
         this.a.attack(pet);
      });
      routes.put("the sweep of a blow at a monster", pet -> {
         var zombie = EntityType.ZOMBIE.create(this.level);
         zombie.moveTo(pet.getX() + 0.6, pet.getY(), pet.getZ(), 0.0F, 0.0F);
         this.level.addFreshEntity(zombie);
         this.armed();
         this.a.attack(zombie);
         zombie.discard();
      });
      routes.put("a burning arrow", pet -> {
         Arrow arrow = new Arrow(this.level, this.a, new ItemStack(Items.ARROW), null);
         arrow.moveTo(pet.getX(), pet.getY() + pet.getBbHeight() * 0.6, pet.getZ() - pet.getBbWidth() / 2.0 - 0.5);
         arrow.igniteForSeconds(100.0F);
         arrow.shoot(0.0, 0.0, 1.0, 2.0F, 0.0F);
         this.level.addFreshEntity(arrow);
         // one that has not yet left whoever shot it passes over what they ride
         arrow.tick();
         arrow.discard();
      });
      routes.put("a skill's blow", pet -> Skills.hurt(this.a, pet, 20.0F, Skills.Skill.values()[0]));
      routes.put("a skill's area", pet -> MoreSkills.foes(this.a, pet.getBoundingBox().inflate(0.5)).stream().filter(e -> e == pet).forEach(e -> e.setRemainingFireTicks(40)));
      routes.put("a thrown potion's magic", pet -> pet.hurt(this.level.damageSources().indirectMagic(new ThrownPotion(this.level, this.a), this.a), 6.0F));
      routes.put("a spell's blow", pet -> pet.hurt(this.level.damageSources().source(net.minecraft.world.damagesource.DamageTypes.MAGIC, this.a), 6.0F));
      routes.put("poison from the hunter", pet -> pet.addEffect(new MobEffectInstance(MobEffects.POISON, 100), this.a));
      routes.put("wither from the hunter's cloud", pet -> {
         AreaEffectCloud cloud = new AreaEffectCloud(this.level, pet.getX(), pet.getY(), pet.getZ());
         cloud.setOwner(this.a);
         pet.addEffect(new MobEffectInstance(MobEffects.WITHER, 100), cloud);
      });
      routes.put("fire set after a blow", pet -> {
         pet.hurt(this.level.damageSources().playerAttack(this.a), 4.0F);
         pet.igniteForSeconds(4.0F);
         pet.setHealth(pet.getMaxHealth());
         pet.setDeltaMovement(Vec3.ZERO);
         NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(pet));
      });
      routes.put("an explosion", pet -> this.level.explode(this.a, pet.getX(), pet.getY() + 0.2, pet.getZ() - pet.getBbWidth() / 2.0 - 0.4, 2.0F, Level.ExplosionInteraction.NONE));
      routes.put("the hunter's other wolf", pet -> this.wolf(this.a).doHurtTarget(pet));
      routes.put("called lightning", pet -> {
         var bolt = EntityType.LIGHTNING_BOLT.create(this.level);
         bolt.setCause(this.a);
         if (!EventHooks.onEntityStruckByLightning(pet, bolt)) {
            pet.thunderHit(this.level, bolt);
         }
      });
      return routes;
   }

   /** Blows at everything in an area only find what stands in the world. */
   private void inWorld(LivingEntity pet, Runnable what) {
      boolean added = pet.isAddedToLevel();
      if (!added) {
         this.level.addFreshEntity(pet);
      }
      what.run();
      this.level.getEntitiesOfClass(net.minecraft.world.entity.monster.ZombifiedPiglin.class, pet.getBoundingBox().inflate(8.0)).forEach(Entity::discard);
      if (!added) {
         pet.discard();
      }
   }

   private void every(String whose, LivingEntity pet, boolean harm) {
      this.inWorld(pet, () -> this.each(whose, pet, harm));
   }

   private void each(String whose, LivingEntity pet, boolean harm) {
      this.routes().forEach((name, route) -> {
         if (name.startsWith("the sweep") && harm && ModList.get().isLoaded("bettercombat")) {
            return; // Better Combat puts its own swings in the place of the game's sweep
         }
         String did = this.result(route, pet);
         this.check.accept(whose + ": " + name + (harm ? " harms" : " does nothing") + " (" + (did.isEmpty() ? "nothing" : did) + ")", harm != did.isEmpty());
      });
   }

   void run() throws ReflectiveOperationException {
      Party.reset();
      var lookupWas = Party.lookup;
      Party.lookup = this.all::get;
      var server = this.level.getServer();
      Difficulty was = this.level.getDifficulty();
      server.setDifficulty(Difficulty.NORMAL, true);
      this.spot = this.beside.position().add(0.0, 100.0, 0.0);
      this.a = this.hunter("Asa");
      this.b = this.hunter("Bo");
      try {
         this.blows();
         this.dragons();
         this.spells();
         this.list();
      } finally {
         this.made.forEach(Entity::discard);
         this.all.values().forEach(one -> {
            one.stopRiding();
            this.level.removePlayerImmediately(one, Entity.RemovalReason.DISCARDED);
         });
         Party.reset();
         Party.lookup = lookupWas;
         server.setDifficulty(was, true);
      }
   }

   private void blows() {
      this.every("one's own wolf", this.wolf(this.a), false);
      this.every("one's own horse", this.horse(this.a), false);
      this.every("a stranger's wolf", this.wolf(this.b), true);
      this.every("a stranger's horse", this.horse(this.b), true);
      Party.create(this.a);
      this.every("a stranger's wolf, from a party", this.wolf(this.b), true);
      Party.join(this.b, Party.of(this.a));
      this.every("a party member's wolf", this.wolf(this.b), false);
      this.every("a party member's horse", this.horse(this.b), false);
      this.every("one's own wolf in a party", this.wolf(this.a), false);
      Party.leave(this.b);
      this.every("the wolf of one who has left", this.wolf(this.b), true);
      Party.reset();

      // a mount nobody owns: safe while it is steered
      this.every("a pig nobody rides", this.stand(EntityType.PIG.create(this.level)), true);
      Pig pig = this.stand(EntityType.PIG.create(this.level));
      pig.equipSaddle(new ItemStack(Items.SADDLE), SoundSource.NEUTRAL);
      this.a.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.CARROT_ON_A_STICK));
      this.a.startRiding(pig, true);
      this.check.accept("the hunter steers the pig", pig.getControllingPassenger() == this.a);
      this.every("the pig one rides", pig, false);
      this.a.stopRiding();
      this.a.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
      this.a.moveTo(this.spot.x, this.spot.y, this.spot.z, 0.0F, 0.0F);
      var captor = this.stand(EntityType.RAVAGER.create(this.level));
      this.a.startRiding(captor, true);
      String freed = this.result(one -> one.hurt(this.level.damageSources().playerAttack(this.a), 9.0F), captor);
      this.check.accept("a monster that carries the hunter off can still be hurt by them, and is no mount (" + freed + ")", freed.contains("hurt") && PartyPets.mount(this.a) == null);
      this.a.stopRiding();
      this.a.moveTo(this.spot.x, this.spot.y, this.spot.z, 0.0F, 0.0F);

      // everything else still reaches it
      Wolf wolf = this.wolf(this.a);
      var zombie = EntityType.ZOMBIE.create(this.level);
      zombie.moveTo(this.spot.x, this.spot.y, this.spot.z + 1.0, 0.0F, 0.0F);
      String bitten = this.result(zombie::doHurtTarget, wolf);
      String fell = this.result(one -> one.hurt(this.level.damageSources().fall(), 5.0F), wolf);
      String burnt = this.result(one -> {
         one.hurt(this.level.damageSources().playerAttack(this.a), 4.0F);
         one.hurt(this.level.damageSources().lava(), 4.0F);
      }, wolf);
      NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(wolf)); // the tick of the refused blow is over
      String lit = this.result(one -> {
         one.igniteForSeconds(4.0F);
         NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(one));
      }, wolf);
      this.check.accept("a monster, a fall, lava and fire of their own still hurt one's own wolf (" + bitten + ", " + fell + ", " + burnt + ", " + lit + ")",
         bitten.contains("hurt") && fell.contains("hurt") && burnt.contains("hurt") && lit.contains("burning"));
      this.fresh(wolf);
      wolf.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100), this.a);
      this.check.accept("one's helpful effects still reach it", wolf.hasEffect(MobEffects.REGENERATION));
      this.fresh(wolf);
      wolf.hurt(this.level.damageSources().genericKill(), Float.MAX_VALUE);
      this.check.accept("and so does /kill", !wolf.isAlive());
      this.check.accept("a fallen pet is remembered", PartyPets.of(this.a, 3).stream().anyMatch(p -> p.is(Net.PetList.DOWN)));
      PartyPets.pass(PartyPets.FALLEN + 1);

      // the owner is out of the game: still theirs, and still of the party
      Party.create(this.a);
      Party.join(this.b, Party.of(this.a));
      Wolf left = this.wolf(this.b);
      this.level.removePlayerImmediately(this.b, Entity.RemovalReason.DISCARDED);
      String away = this.result(one -> one.hurt(this.level.damageSources().playerAttack(this.a), 5.0F), left);
      this.level.addNewPlayer(this.b = this.again(this.b));
      this.check.accept("the wolf of a member who is away is safe too", away.isEmpty());
      Party.reset();
   }

   /** A hunter who comes back is a new entity. */
   private ServerPlayer again(ServerPlayer gone) {
      ServerPlayer back = new ServerPlayer(this.level.getServer(), this.level, gone.getGameProfile(), ClientInformation.createDefault());
      back.connection = this.beside.connection;
      back.setGameMode(GameType.SURVIVAL);
      back.setData(SoloLeveling.DATA, new PlayerData());
      back.moveTo(this.spot.x, this.spot.y, this.spot.z, 0.0F, 0.0F);
      this.all.put(back.getUUID(), back);
      return back;
   }

   private void dragons() throws ReflectiveOperationException {
      if (!ModList.get().isLoaded("saintsdragons")) {
         return;
      }
      for (String name : List.of("raevyx", "ignivorus", "atroxiia", "cindervane", "stegonaut", "varasuchus", "volitans", "nulljaw")) {
         TamableAnimal mine = this.dragon(name, this.a);
         StringBuilder harm = new StringBuilder();
         PartEntity<?>[] parts = mine.getParts();
         this.inWorld(mine, () -> {
            this.routes().forEach((route, strike) -> {
               String did = this.result(strike, mine);
               harm.append(did.isEmpty() ? "" : route + ": " + did + "; ");
            });
            for (PartEntity<?> part : parts == null ? new PartEntity<?>[0] : parts) {
               String did = this.result(one -> {
                  this.armed();
                  this.a.attack(part);
               }, mine);
               harm.append(did.isEmpty() ? "" : part.getName().getString() + ": " + did + "; ");
            }
            // some dragons dodge a blow now and then, and then burned all the same
            for (int i = 0; i < 40; i++) {
               String did = this.result(this.routes().get("fire set after a blow"), mine);
               harm.append(did.isEmpty() ? "" : "burning blow " + i + ": " + did + "; ");
            }
         });
         String other = "";
         for (int i = 0; i < 20 && !other.contains("hurt"); i++) { // a raevyx dodges some
            TamableAnimal stranger = this.dragon(name, this.b);
            other = this.result(one -> one.hurt(this.level.damageSources().playerAttack(this.a), 9.0F), stranger);
         }
         this.check.accept("one's own " + name + " takes nothing by any route, also on its " + (parts == null ? 0 : parts.length) + " parts, a stranger's does (" + harm + other + ")", harm.isEmpty() && other.contains("hurt"));
      }
      // a breath's burst names nobody
      TamableAnimal breath = this.dragon("cindervane", this.a);
      for (var method : Class.forName("com.leon.saintsdragons.server.entity.dragons.util.DragonDestructionManager").getDeclaredMethods()) {
         if (method.getName().equals("damageEntities")) {
            method.setAccessible(true);
            String[] did = new String[2];
            for (int i = 0; i < 2; i++) {
               Wolf wolf = this.wolf(i == 0 ? this.a : this.b);
               this.level.addFreshEntity(wolf);
               this.made.add(wolf);
               did[i] = this.result(one -> {
                  try {
                     method.invoke(null, this.level, breath, one.position(), 2.0, 4.0F, 3);
                     NeoForge.EVENT_BUS.post(new EntityTickEvent.Pre(one));
                  } catch (ReflectiveOperationException e) {
                     throw new IllegalStateException(e);
                  }
               }, wolf);
               wolf.discard();
            }
            this.check.accept("one's own dragon's fire spares one's wolf (" + did[0] + ") and burns a stranger's (" + did[1] + ")", did[0].isEmpty() && did[1].contains("hurt"));
         }
      }
   }

   private void spells() throws ReflectiveOperationException {
      if (!ModList.get().isLoaded("spell_engine")) {
         return;
      }
      Class<?> focus = Class.forName("net.spell_engine.internals.target.SpellTarget$FocusMode"), intent = Class.forName("net.spell_engine.internals.target.SpellTarget$Intent");
      var ask = Class.forName("net.spell_engine.internals.target.EntityRelations").getMethod("actionAllowed", focus, intent, LivingEntity.class, Entity.class);
      Object harm = intent.getField("HARMFUL").get(null), help = intent.getField("HELPFUL").get(null);
      boolean safe = true;
      for (Object mode : focus.getEnumConstants()) {
         safe &= !(boolean)ask.invoke(null, mode, harm, this.a, this.wolf(this.a)) && !(boolean)ask.invoke(null, mode, harm, this.a, this.horse(this.a));
      }
      this.check.accept("no staff's spell means one's own wolf or horse", safe);
      this.check.accept("a healing one still does", (boolean)ask.invoke(null, focus.getEnumConstants()[0], help, this.a, this.wolf(this.a)));
      this.check.accept("a stranger's horse is still meant", (boolean)ask.invoke(null, focus.getEnumConstants()[0], harm, this.a, this.horse(this.b)));
   }

   // ---------------------------------------------------------------- the party list

   private <T extends LivingEntity> T live(T pet, String name, double health) {
      pet.getAttribute(Attributes.MAX_HEALTH).setBaseValue(health);
      pet.setHealth(pet.getMaxHealth());
      pet.setCustomName(Component.literal(name));
      this.level.addFreshEntity(pet);
      this.made.add(pet);
      return pet;
   }

   private static String names(List<Net.PetList.Pet> list) {
      return String.join(",", list.stream().map(p -> p.name().getString()).toList());
   }

   private void list() {
      this.check.accept("a hunter without pets sees none", PartyPets.state(this.a).isEmpty());
      Wolf wolf = this.live(this.wolf(this.a), "Ash", 40);
      wolf.setHealth(10.0F);
      Wolf sitting = this.live(this.wolf(this.a), "Lazy", 900);
      sitting.setOrderedToSit(true);
      var solo = PartyPets.state(this.a);
      this.check.accept("a hunter alone sees their own, health too, those told to sit last (" + names(solo) + ")", names(solo).equals("Ash,Lazy") && Math.abs(solo.getFirst().health() - 0.25F) < 0.01F
         && Party.of(this.a) == null);
      this.check.accept("a stranger sees nothing of it", PartyPets.state(this.b).isEmpty());

      AbstractHorse horse = this.live(this.horse(this.b), "Bay", 60);
      Party.create(this.a);
      this.check.accept("a pet does not come before its hunter joins", names(PartyPets.state(this.a)).equals("Ash,Lazy"));
      Party.join(this.b, Party.of(this.a));
      var mine = PartyPets.state(this.a);
      var theirs = PartyPets.state(this.b);
      this.check.accept("who joins brings their pets, for everyone (" + names(mine) + " / " + names(theirs) + ")", names(mine).equals("Ash,Lazy,Bay") && names(theirs).equals("Bay,Ash,Lazy")
         && mine.getLast().owner().equals(this.b.getUUID()));

      // it is no member
      Party.Group group = Party.of(this.a);
      this.check.accept("pets are no members", group.size() == 2 && Party.state(this.a, false).members().size() == 2 && Party.online(group).size() == 2);
      var prey = EntityType.ZOMBIE.create(this.level);
      prey.moveTo(this.spot.x, this.spot.y, this.spot.z, 0.0F, 0.0F);
      Party.credit(prey, this.a, 10.0F);
      var paid = Party.shareKill(this.a, prey, 100L);
      this.check.accept("a kill is split between the two hunters as ever (" + paid.values() + ")", paid.size() == 2 && paid.values().stream().allMatch(xp -> xp == 50L));
      ServerPlayer c = this.hunter("Cy"), d = this.hunter("Dee"), e = this.hunter("Eli");
      this.check.accept("four hunters still find a place beside the pets, a fifth does not", Party.join(c, group) == Party.Result.OK && Party.join(d, group) == Party.Result.OK
         && Party.join(e, group) == Party.Result.FULL && group.size() == Party.MAX_SIZE);

      // the ridden one first, and no more than there is room for
      this.live(this.wolf(this.b), "One", 50);
      this.live(this.wolf(this.b), "Two", 70);
      this.live(this.wolf(this.b), "Three", 80);
      this.b.startRiding(horse, true);
      theirs = PartyPets.state(this.b);
      mine = PartyPets.state(this.a);
      this.check.accept("the mount comes first, three of one's own and two of another's (" + names(theirs) + " / " + names(mine) + ")", names(theirs).equals("Bay,Three,Two,Ash,Lazy")
         && theirs.getFirst().is(Net.PetList.RIDDEN) && names(mine).equals("Ash,Lazy,Bay,Three"));
      this.b.stopRiding();
      this.a.startRiding(horse, true);
      this.check.accept("a friend's horse one rides stands with the friend, once", names(PartyPets.state(this.a)).equals("Ash,Lazy,Bay,Three"));
      this.a.stopRiding();
      this.a.moveTo(this.spot.x, this.spot.y, this.spot.z, 0.0F, 0.0F);
      Pig pig = this.live(this.stand(EntityType.PIG.create(this.level)), "Ham", 10);
      pig.equipSaddle(new ItemStack(Items.SADDLE), SoundSource.NEUTRAL);
      this.a.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(Items.CARROT_ON_A_STICK));
      this.a.startRiding(pig, true);
      String ridden = names(PartyPets.of(this.a, 3));
      this.a.stopRiding();
      this.a.setItemInHand(InteractionHand.OFF_HAND, ItemStack.EMPTY);
      this.a.moveTo(this.spot.x, this.spot.y, this.spot.z, 0.0F, 0.0F);
      this.check.accept("a mount nobody owns is listed while one rides it (" + ridden + ")", ridden.equals("Ham,Ash,Lazy") && names(PartyPets.of(this.a, 3)).equals("Ash,Lazy"));

      // far away, gone, fallen, left
      wolf.moveTo(this.spot.x + 140.0, this.spot.y, this.spot.z, 0.0F, 0.0F);
      this.check.accept("one left far behind leaves the list", names(PartyPets.of(this.a, 3)).equals("Lazy"));
      wolf.moveTo(this.spot.x, this.spot.y, this.spot.z, 0.0F, 0.0F);
      sitting.discard();
      this.check.accept("one that is unloaded leaves it too, one that came back is there again", names(PartyPets.of(this.a, 3)).equals("Ash"));
      wolf.hurt(this.level.damageSources().genericKill(), Float.MAX_VALUE);
      var fallen = PartyPets.state(this.b).stream().filter(p -> p.name().getString().equals("Ash")).toList();
      PartyPets.pass(PartyPets.FALLEN + 1);
      this.check.accept("a fallen one is shown as fallen for ten seconds, once, then goes", fallen.size() == 1 && fallen.getFirst().is(Net.PetList.DOWN) && PartyPets.of(this.a, 3).isEmpty());
      Party.leave(this.b);
      this.check.accept("who leaves takes their pets along", PartyPets.state(this.a).isEmpty() && names(PartyPets.state(this.b)).equals("Three,Two,Bay"));
   }
}
