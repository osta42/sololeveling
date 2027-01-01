package com.huntercampaign.chapters;

import com.huntercampaign.Campaign;
import com.huntercampaign.Ruddock;
import com.huntercampaign.Steps;
import com.huntercampaign.Story;
import com.huntercampaign.places.Places;
import com.huntercampaign.places.Spots;
import com.huntercampaign.scenes.Stage;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.Snowball;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Chapter 3, Madder (docs/campaign/CHAPTER-3.md): what is registered, and the rules that hold in its fights. Owned by its builder. */
public final class Chapter3 {
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter3Moth>> VAT_MOTH = Campaign.TYPES.register("vat_moth",
      () -> EntityType.Builder.<Chapter3Moth>of(Chapter3Moth::new, MobCategory.MISC).sized(1.0F, 0.8F).eyeHeight(0.45F).clientTrackingRange(8).updateInterval(2).build("vat_moth"));
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter3Moth>> BOLT_EATER = Campaign.TYPES.register("bolt_eater",
      () -> EntityType.Builder.<Chapter3Moth>of(Chapter3Moth::new, MobCategory.MISC).sized(1.7F, 1.3F).eyeHeight(0.7F).clientTrackingRange(8).updateInterval(2).build("bolt_eater"));
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter3Motley>> MOTLEY = Campaign.TYPES.register("motley",
      () -> EntityType.Builder.<Chapter3Motley>of(Chapter3Motley::new, MobCategory.MISC).sized(2.5F, 1.6F).eyeHeight(0.9F).clientTrackingRange(8).updateInterval(1).fireImmune().build("motley"));
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter3Thing>> THING = Campaign.TYPES.register("madder_thing",
      () -> EntityType.Builder.<Chapter3Thing>of(Chapter3Thing::new, MobCategory.MISC).sized(0.6F, 0.7F).clientTrackingRange(5).updateInterval(20).noSave().build("madder_thing"));
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter3Cloth>> CLOTH = Campaign.TYPES.register("madder_cloth",
      () -> EntityType.Builder.<Chapter3Cloth>of(Chapter3Cloth::new, MobCategory.MISC).sized(0.3F, 0.3F).clientTrackingRange(7).updateInterval(10).fireImmune().build("madder_cloth"));
   public static final DeferredHolder<EntityType<?>, EntityType<Chapter3Hesper>> HESPER = Campaign.TYPES.register("hesper",
      () -> EntityType.Builder.<Chapter3Hesper>of(Chapter3Hesper::new, MobCategory.MISC).sized(0.6F, 1.9F).eyeHeight(1.7F).clientTrackingRange(8).updateInterval(2).fireImmune().build("hesper"));

   /** Where a hunter wakes who falls in a fight of this chapter, and who says what then. */
   private record Guard(String spot, String who, String occasion) {
   }

   private static final Map<UUID, Guard> GUARDS = new HashMap<>();

   private Chapter3() {
   }

   public static void init(IEventBus bus) {
      Chapter3People.init();
      Places.ALL.put("madder", Chapter3Place::build);
      bus.addListener((EntityAttributeCreationEvent event) -> {
         event.put(VAT_MOTH.get(), Chapter3Moth.attributes(16.0).build());
         event.put(BOLT_EATER.get(), Chapter3Moth.attributes(44.0).build());
         event.put(MOTLEY.get(), Chapter3Moth.attributes(95.0).build());
         event.put(HESPER.get(), Chapter3Hesper.attributes().build());
      });
      Chapter3Scenes.init();
      var on = NeoForge.EVENT_BUS;
      on.addListener(EventPriority.LOWEST, Chapter3::onDamage);
      on.addListener(EventPriority.HIGHEST, Chapter3::onDeath);
      on.addListener(EventPriority.HIGHEST, Chapter3::onUse);
      on.addListener(Chapter3::onBurst);
      on.addListener(Chapter3::onTick);
      on.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
         GUARDS.remove(event.getEntity().getUUID());
         Chapter3Hesper.gone(event.getEntity().getUUID());
      });
      on.addListener((ServerStoppedEvent event) -> {
         GUARDS.clear();
         Chapter3Motley.FIGHTS.clear();
         Chapter3Place.forget();
         Chapter3Colour.forget();
      });
   }

   /** Whether Madder has its colours again; for the client of a world of one's own. */
   public static volatile boolean coloured;

   /** From now on the hunter wakes there instead of dying; null: no longer. */
   static void guard(ServerPlayer hunter, String spot, String who, String occasion) {
      if (spot == null) {
         GUARDS.remove(hunter.getUUID());
      } else {
         GUARDS.put(hunter.getUUID(), new Guard(spot, who, occasion));
      }
   }

   private static void onTick(ServerTickEvent.Post event) {
      Chapter3Colour.tick();
      ServerLevel level = event.getServer().overworld();
      coloured = Chapter3Ground.of(level).coloured;
      Chapter3People.tick(level);
      Chapter3Sides.tick(level);
      Chapter3Hesper.keep(level);
   }

   private static void onDamage(LivingDamageEvent.Pre event) {
      if (Chapter3Moth.share > 0.0F && event.getEntity() instanceof ServerPlayer one) {
         event.setNewDamage(one.getMaxHealth() * Chapter3Moth.share * (1.0F - Math.min(20, one.getArmorValue()) * 0.0175F));
         return;
      }
      if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      boolean hunter = event.getSource().getEntity() instanceof ServerPlayer;
      if (event.getEntity() instanceof Chapter3Motley motley) {
         if (motley.fights()) {
            event.setNewDamage(motley.takes(event.getNewDamage(), hunter));
         }
      } else if (event.getEntity() instanceof Chapter3Moth moth && hunter) {
         // as many good blows at level 30 as at level 45: about three, and fifteen for a big one
         float whole = moth.getMaxHealth();
         // and one with its tongue in a lamp is done for at once
         event.setNewDamage(moth.sipping() ? whole : moth.spares(Math.clamp(event.getNewDamage(), whole * (moth.big() ? 0.06F : 0.3F), whole * (moth.big() ? 0.2F : 1.0F))));
      }
   }

   private static void onDeath(LivingDeathEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer one) || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      Guard guard = GUARDS.get(one.getUUID());
      Spots.Spot at = guard == null ? null : Spots.get(one.serverLevel(), guard.spot);
      if (at == null || at.at().distanceToSqr(one.position()) > 90.0 * 90.0) {
         return;
      }
      event.setCanceled(true);
      one.setHealth(one.getMaxHealth());
      one.removeAllEffects();
      one.clearFire();
      one.fallDistance = 0.0F;
      one.setDeltaMovement(Vec3.ZERO);
      one.teleportTo(at.at().x, at.at().y, at.at().z);
      Story story = Story.of(one);
      story.set("falls", String.valueOf(story.number("falls") + 1));
      Steps.fell(one, 30);
      Chapter3Motley motley = Chapter3Motley.FIGHTS.get(one.getUUID());
      if (motley != null) {
         motley.fell();
      }
      Ruddock.say(one, guard.who, "c3_scenes", guard.occasion, 40);
   }

   // ---------------------------------------------------------------- the jars

   private static void onUse(PlayerInteractEvent.EntityInteract event) {
      if (event.getHand() == InteractionHand.MAIN_HAND && event.getEntity() instanceof ServerPlayer hunter && event.getTarget() instanceof Chapter3Thing jar && jar.kind() == Chapter3Thing.JAR && jar.getPersistentData().getString("campaign.who").startsWith("jar.")) {
         toss(hunter, jar);
         event.setCanceled(true);
         event.setCancellationResult(InteractionResult.SUCCESS);
      }
   }

   static void toss(ServerPlayer hunter, Chapter3Thing jar) {
      if (jar.spent()) {
         return;
      }
      jar.spend(260);
      Snowball ball = new Snowball(hunter.level(), hunter);
      ball.setItem(new ItemStack(jar.color() == Chapter3Thing.RED ? Items.RED_DYE : jar.color() == Chapter3Thing.BLUE ? Items.BLUE_DYE : jar.color() == Chapter3Thing.ASH ? Items.GRAY_DYE : Items.YELLOW_DYE));
      ball.getPersistentData().putInt("c3.jar", jar.color());
      ball.shootFromRotation(hunter, hunter.getXRot(), hunter.getYRot(), 0.0F, 1.35F, 0.3F);
      hunter.level().addFreshEntity(ball);
      hunter.level().playSound(null, hunter.blockPosition(), SoundEvents.SPLASH_POTION_THROW, SoundSource.PLAYERS, 1.0F, 0.7F);
   }

   private static void onBurst(ProjectileImpactEvent event) {
      int color = event.getProjectile().getPersistentData().getInt("c3.jar");
      if (color == 0 || !(event.getProjectile().level() instanceof ServerLevel level)) {
         return;
      }
      Vec3 at = event.getRayTraceResult().getLocation();
      Chapter3Colour.burst(level, at, color, 90, 1.6);
      level.playSound(null, at.x, at.y, at.z, SoundEvents.SPLASH_POTION_BREAK, SoundSource.NEUTRAL, 1.2F, 0.8F);
      if (color == Chapter3Thing.ASH) {
         level.getEntitiesOfClass(Chapter3Moth.class, new net.minecraft.world.phys.AABB(at, at).inflate(4.0), one -> one.isAlive()).forEach(Chapter3Moth::ashes);
      }
      for (Chapter3Motley motley : color == Chapter3Thing.ASH ? java.util.List.<Chapter3Motley>of() : level.getEntitiesOfClass(Chapter3Motley.class, new net.minecraft.world.phys.AABB(at, at).inflate(4.0))) {
         motley.splash(color == Chapter3Thing.RED ? Chapter3Motley.RED : color == Chapter3Thing.BLUE ? Chapter3Motley.BLUE : Chapter3Motley.YELLOW);
      }
      event.getProjectile().discard();
      event.setCanceled(true);
   }

   /** Is this hunter at that step now? */
   static boolean at(ServerPlayer hunter, String step) {
      return Steps.now(hunter).equals(step) && Stage.of(hunter) != null;
   }
}
