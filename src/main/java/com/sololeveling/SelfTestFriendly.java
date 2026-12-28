package com.sololeveling;

import com.mojang.authlib.GameProfile;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.EventHooks;

/**
 * {@link FriendlyFire}: real attacks between two hunters who can be hurt (NeoForge's fake player never can). Every route is tried
 * without a party, in one party, in two parties and after leaving, so a route that harms nobody at all fails too.
 */
final class SelfTestFriendly {
   /** One way to harm: strikes, and leaves the rest to {@link #harmed}. */
   private interface Route {
      void strike();
   }

   private final ServerLevel level;
   private final FakePlayer beside;
   private final BiConsumer<String, Boolean> check;
   private final Map<UUID, ServerPlayer> all = new HashMap<>();
   private ServerPlayer a, b;
   private Vec3 spot;

   SelfTestFriendly(ServerLevel level, FakePlayer beside, BiConsumer<String, Boolean> check) {
      this.level = level;
      this.beside = beside;
      this.check = check;
   }

   private ServerPlayer hunter(String name) throws ReflectiveOperationException {
      ServerPlayer hunter = new ServerPlayer(this.level.getServer(), this.level, new GameProfile(UUID.nameUUIDFromBytes(("sl-friendly-" + name).getBytes()), name),
         ClientInformation.createDefault());
      hunter.connection = this.beside.connection;
      var safe = ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");
      safe.setAccessible(true);
      safe.setInt(hunter, 0);
      hunter.setGameMode(GameType.SURVIVAL);
      hunter.setData(SoloLeveling.DATA, new PlayerData());
      this.all.put(hunter.getUUID(), hunter);
      return hunter;
   }

   /** Both as new, side by side. */
   private void fresh() {
      for (ServerPlayer one : List.of(this.a, this.b)) {
         one.getAttribute(Attributes.MAX_HEALTH).setBaseValue(1000.0);
         one.setHealth(one.getMaxHealth());
         one.removeAllEffects();
         one.clearFire();
         one.invulnerableTime = 0;
         one.setOnGround(true);
         one.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
      }
      this.a.moveTo(this.spot.x, this.spot.y, this.spot.z, 0.0F, 0.0F);
      this.b.moveTo(this.spot.x, this.spot.y, this.spot.z + 1.5, 180.0F, 0.0F);
      this.a.setDeltaMovement(Vec3.ZERO);
      this.b.setDeltaMovement(Vec3.ZERO);
   }

   /** What came of it for this hunter: empty if nothing. */
   private static String harmed(LivingEntity one) {
      return (one.getHealth() < one.getMaxHealth() ? "hurt " : "") + (one.getRemainingFireTicks() > 0 ? "burning " : "")
         + (one.getActiveEffects().stream().anyMatch(e -> !e.getEffect().value().isBeneficial()) ? "effect " : "")
         + (one.getDeltaMovement().lengthSqr() > 1.0E-6 ? "pushed " : "");
   }

   private String result(Route route) {
      this.fresh();
      route.strike();
      return harmed(this.b);
   }

   private ItemStack sword() {
      ItemStack sword = new ItemStack(Items.IRON_SWORD);
      sword.enchant(this.level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(Enchantments.FIRE_ASPECT), 2);
      return sword;
   }

   private void rested(ServerPlayer one) {
      try {
         var ticker = LivingEntity.class.getDeclaredField("attackStrengthTicker");
         ticker.setAccessible(true);
         ticker.setInt(one, 100);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException(e);
      }
   }

   private Map<String, Route> routes() {
      Map<String, Route> routes = new LinkedHashMap<>();
      routes.put("a burning sword", () -> {
         this.a.setItemInHand(InteractionHand.MAIN_HAND, this.sword());
         this.rested(this.a);
         this.a.attack(this.b);
      });
      routes.put("the sweep of a blow at a monster", () -> {
         var zombie = EntityType.ZOMBIE.create(this.level);
         zombie.moveTo(this.spot.x + 0.8, this.spot.y, this.spot.z + 1.5, 0.0F, 0.0F);
         this.level.addFreshEntity(zombie);
         this.a.setItemInHand(InteractionHand.MAIN_HAND, this.sword());
         this.rested(this.a);
         this.a.attack(zombie);
         zombie.discard();
      });
      routes.put("a burning arrow", () -> {
         Arrow arrow = new Arrow(this.level, this.a, new ItemStack(Items.ARROW), null);
         arrow.moveTo(this.spot.x, this.b.getY() + 1.0, this.spot.z + 0.6);
         arrow.igniteForSeconds(100.0F);
         arrow.shoot(0.0, 0.0, 1.0, 2.0F, 0.0F);
         this.level.addFreshEntity(arrow);
         arrow.tick();
         arrow.discard();
      });
      routes.put("a skill's blow", () -> Skills.hurt(this.a, this.b, 20.0F, Skills.Skill.values()[0]));
      routes.put("a thrown potion's magic", () -> this.b.hurt(this.level.damageSources().indirectMagic(new ThrownPotion(this.level, this.a), this.a), 6.0F));
      routes.put("poison from the hunter", () -> this.b.addEffect(new MobEffectInstance(MobEffects.POISON, 100), this.a));
      routes.put("wither from the hunter's cloud", () -> {
         AreaEffectCloud cloud = new AreaEffectCloud(this.level, this.b.getX(), this.b.getY(), this.b.getZ());
         cloud.setOwner(this.a);
         this.b.addEffect(new MobEffectInstance(MobEffects.WITHER, 100), cloud);
      });
      routes.put("an explosion", () -> this.level.explode(this.a, this.spot.x, this.spot.y + 0.2, this.spot.z + 0.5, 2.0F, Level.ExplosionInteraction.NONE));
      routes.put("a tame wolf", () -> this.wolf(this.a.getUUID()).doHurtTarget(this.b));
      routes.put("called lightning", () -> {
         var bolt = EntityType.LIGHTNING_BOLT.create(this.level);
         bolt.setCause(this.a);
         if (!EventHooks.onEntityStruckByLightning(this.b, bolt)) {
            this.b.thunderHit(this.level, bolt);
         }
      });
      return routes;
   }

   private Wolf wolf(UUID owner) {
      Wolf wolf = EntityType.WOLF.create(this.level);
      wolf.setTame(true, false);
      wolf.setOwnerUUID(owner);
      wolf.moveTo(this.spot.x, this.spot.y, this.spot.z + 0.5, 0.0F, 0.0F);
      return wolf;
   }

   private void every(String when, boolean harm) {
      this.routes().forEach((name, route) -> {
         if (harm && name.startsWith("the sweep") && ModList.get().isLoaded("bettercombat")) {
            return; // Better Combat puts its own swings in the place of the game's sweep (allow_vanilla_sweeping)
         }
         String did = this.result(route);
         this.check.accept("friendly fire, " + when + ": " + name + (harm ? " harms" : " does nothing") + " (" + (did.isEmpty() ? "nothing" : did.trim()) + ")",
            harm != did.isEmpty());
      });
   }

   void run() throws ReflectiveOperationException {
      Party.reset();
      var lookupWas = Party.lookup;
      Party.lookup = this.all::get;
      var server = this.level.getServer();
      boolean pvpWas = server.isPvpAllowed();
      Difficulty was = this.level.getDifficulty();
      server.setPvpAllowed(true);
      server.setDifficulty(Difficulty.NORMAL, true);
      this.spot = this.beside.position().add(0.0, 60.0, 0.0);
      this.a = this.hunter("Asa");
      this.b = this.hunter("Bo");
      this.fresh();
      this.level.addNewPlayer(this.a);
      this.level.addNewPlayer(this.b);
      try {
         this.every("no party", true);

         Party.create(this.a);
         this.every("one hunter in a party, the other in none", true);
         this.check.accept("friendly fire: the other joins", Party.join(this.b, Party.of(this.a)) == Party.Result.OK && Party.sameParty(this.a, this.b));
         this.every("one party", false);
         this.within();

         this.check.accept("friendly fire: the other leaves", Party.leave(this.b) == Party.Result.OK && !Party.sameParty(this.a, this.b));
         this.every("after leaving", true);
         Party.create(this.b);
         this.every("two parties", true);
      } finally {
         this.level.removePlayerImmediately(this.a, Entity.RemovalReason.DISCARDED);
         this.level.removePlayerImmediately(this.b, Entity.RemovalReason.DISCARDED);
         Party.reset();
         Party.lookup = lookupWas;
         server.setPvpAllowed(pvpWas);
         server.setDifficulty(was, true);
      }
   }

   /** What must still work in a party, and the pieces that need their own check. */
   private void within() throws ReflectiveOperationException {
      String zombie = this.result(() -> {
         var foe = EntityType.ZOMBIE.create(this.level);
         foe.moveTo(this.spot.x, this.spot.y, this.spot.z + 0.5, 0.0F, 0.0F);
         foe.doHurtTarget(this.b);
      });
      this.check.accept("friendly fire: a monster still hurts a hunter in a party (" + zombie + ")", zombie.contains("hurt"));

      this.fresh();
      var prey = EntityType.ZOMBIE.create(this.level);
      prey.moveTo(this.spot.x, this.spot.y, this.spot.z + 1.0, 0.0F, 0.0F);
      this.a.setItemInHand(InteractionHand.MAIN_HAND, this.sword());
      this.rested(this.a);
      this.a.attack(prey);
      this.check.accept("friendly fire: a hunter in a party still hurts monsters", prey.getHealth() < prey.getMaxHealth());

      this.fresh();
      this.level.explode(this.b, this.level.damageSources().explosion(this.b, this.b), null, this.spot.x, this.spot.y + 0.2, this.spot.z + 0.5, 2.0F, false,
         Level.ExplosionInteraction.NONE);
      this.b.hurt(this.level.damageSources().indirectMagic(this.b, this.b), 5.0F);
      this.b.addEffect(new MobEffectInstance(MobEffects.POISON, 100), this.b);
      this.check.accept("friendly fire: a hunter can still hurt themselves, and not the friend beside them", harmed(this.b).contains("hurt") && harmed(this.b).contains("effect")
         && harmed(this.a).isEmpty());

      this.fresh();
      this.b.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100), this.a);
      this.check.accept("friendly fire: a friend's helpful effect still comes", this.b.hasEffect(MobEffects.REGENERATION));

      this.fresh();
      this.b.hurt(this.level.damageSources().playerAttack(this.a), 5.0F);
      this.b.knockback(1.0, 0.0, 1.0);
      boolean still = harmed(this.b).isEmpty();
      this.b.hurt(this.level.damageSources().mobAttack(prey), 5.0F);
      this.b.setDeltaMovement(Vec3.ZERO);
      this.b.knockback(1.0, 0.0, 1.0);
      this.check.accept("friendly fire: a push after a friend's refused blow does nothing, one after a monster's does", still && harmed(this.b).contains("pushed"));

      Wolf wolf = this.wolf(this.a.getUUID());
      wolf.setTarget(this.b);
      boolean none = wolf.getTarget() == null;
      wolf.setTarget(prey);
      this.check.accept("friendly fire: a friend's wolf does not hunt the party, but hunts monsters", none && wolf.getTarget() == prey);

      // a member who is out of the game: still of the party, and so is their wolf
      UUID gone = UUID.nameUUIDFromBytes("sl-friendly-gone".getBytes());
      Party.OF.put(gone, Party.of(this.b));
      this.fresh();
      this.wolf(gone).doHurtTarget(this.b);
      boolean safe = harmed(this.b).isEmpty();
      Party.OF.remove(gone);
      this.fresh();
      this.wolf(gone).doHurtTarget(this.b);
      this.check.accept("friendly fire: the wolf of a member who is away does nothing, a stranger's bites", safe && !harmed(this.b).isEmpty());

      if (ModList.get().isLoaded("spell_engine")) {
         // Spell Engine's own question, for real: may this caster's spell do this to that target?
         Class<?> focus = Class.forName("net.spell_engine.internals.target.SpellTarget$FocusMode"), intent = Class.forName("net.spell_engine.internals.target.SpellTarget$Intent");
         var ask = Class.forName("net.spell_engine.internals.target.EntityRelations").getMethod("actionAllowed", focus, intent, LivingEntity.class, Entity.class);
         Object direct = focus.getEnumConstants()[0], help = intent.getField("HELPFUL").get(null), harm = intent.getField("HARMFUL").get(null);
         boolean friend = !(boolean)ask.invoke(null, direct, harm, this.a, this.b) && (boolean)ask.invoke(null, direct, help, this.a, this.b);
         boolean foe = (boolean)ask.invoke(null, direct, harm, this.a, prey);
         Party.Group group = Party.OF.remove(this.b.getUUID());
         boolean stranger = (boolean)ask.invoke(null, direct, harm, this.a, this.b);
         Party.OF.put(this.b.getUUID(), group);
         this.check.accept("friendly fire: a staff's spell passes over a friend, heals them, and strikes monsters and strangers", friend && foe && stranger);
      }
   }
}
