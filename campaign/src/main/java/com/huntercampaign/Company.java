package com.huntercampaign;

import com.sololeveling.DeepBoss;
import com.sololeveling.FloorMob;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Keeps Tess with her hunter, in every world and after every loading, and keeps her blows a help instead of a theft. */
@EventBusSubscriber(modid = Campaign.MODID)
public final class Company {
   /** Her blow as a share of the foe's whole health, so she helps as much at level 80 as at level 2. */
   static final float SHARE = 0.06F, BOSS_SHARE = 0.005F;
   /** Her hunter's live Tess. Only a hint: {@link #tess} looks again. */
   private static final Map<UUID, Tess> HERE = new HashMap<>();
   private static final Map<UUID, Integer> MISSED = new HashMap<>();
   private static int struck = -1;
   private static long struckAt;

   private Company() {
   }

   public static Tess tess(ServerPlayer hunter) {
      Tess tess = HERE.get(hunter.getUUID());
      return tess != null && tess.isAlive() && !tess.isRemoved() && hunter.server.getLevel(tess.level().dimension()) == tess.level() ? tess : null;
   }

   /** From now on she is in the story and comes along. */
   public static Tess join(ServerPlayer hunter) {
      Story.of(hunter).set("tess", "along");
      Tess tess = tess(hunter);
      return tess != null ? tess : make(hunter);
   }

   /** A new one takes the place of whatever older one is somewhere in a chunk that is not loaded. */
   private static Tess make(ServerPlayer hunter) {
      Story story = Story.of(hunter);
      int serial = story.number("tess.serial") + 1;
      story.set("tess.serial", String.valueOf(serial));
      Tess old = HERE.remove(hunter.getUUID());
      if (old != null) {
         old.discard();
      }
      Tess tess = new Tess(Campaign.TESS.get(), hunter.serverLevel());
      tess.belongTo(hunter);
      tess.serial = serial;
      Vec3 spot = spot(hunter);
      tess.moveTo(spot.x, spot.y, spot.z, hunter.getYRot(), 0.0F);
      tess.setYHeadRot(hunter.getYRot());
      hunter.serverLevel().addFreshEntity(tess);
      HERE.put(hunter.getUUID(), tess);
      return tess;
   }

   /** Brings her near, where her hunter does not see it happen. */
   public static void fetch(ServerPlayer hunter, Tess tess) {
      if (tess.level() != hunter.level()) {
         make(hunter);
         return;
      }
      Vec3 spot = spot(hunter);
      tess.getNavigation().stop();
      tess.fallDistance = 0.0F;
      tess.setDeltaMovement(Vec3.ZERO);
      tess.teleportTo(spot.x, spot.y, spot.z);
   }

   /** Firm ground four to ten blocks off: behind the hunter's back or out of sight if there is any, else whatever is nearest. */
   public static Vec3 spot(ServerPlayer hunter) {
      ServerLevel level = hunter.serverLevel();
      Vec3 look = Vec3.directionFromRotation(0.0F, hunter.getYHeadRot());
      Vec3 second = null, shut = null;
      for (int i = 0; i < 48; i++) {
         // from straight behind, swinging wider and wider to both sides
         double turn = Math.toRadians(hunter.getYHeadRot() + 180.0F + (i % 2 == 0 ? 1 : -1) * (i / 2) * 7.5F);
         double far = 5.0 + i % 3 * 2.0;
         int x = Mth.floor(hunter.getX() - Math.sin(turn) * far), z = Mth.floor(hunter.getZ() + Math.cos(turn) * far);
         for (int dy : new int[] {0, 1, -1, 2, -2, 3, -3}) {
            BlockPos p = new BlockPos(x, hunter.getBlockY() + dy, z);
            if (!level.isLoaded(p) || !level.getBlockState(p.below()).isFaceSturdy(level, p.below(), net.minecraft.core.Direction.UP) || !level.getFluidState(p).isEmpty()) {
               continue;
            }
            Vec3 at = Vec3.atBottomCenterOf(p);
            if (!level.noCollision(Campaign.TESS.get().getDimensions().makeBoundingBox(at))) {
               continue;
            }
            Vec3 to = at.subtract(hunter.position()).multiply(1.0, 0.0, 1.0).normalize();
            // not behind a wall: there may be no way out of there (the hollow under a great stair)
            boolean open = level.clip(new net.minecraft.world.level.ClipContext(hunter.getEyePosition(), at.add(0.0, 1.5, 0.0), net.minecraft.world.level.ClipContext.Block.COLLIDER,
               net.minecraft.world.level.ClipContext.Fluid.NONE, hunter)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
            if (open && to.dot(look) < 0.2) {
               return at;
            }
            if (open) {
               second = second == null ? at : second;
            } else {
               shut = shut == null ? at : shut;
            }
         }
      }
      return second != null ? second : shut != null ? shut : hunter.position();
   }

   /** Whether the hunter stands in the way of a bolt. */
   static boolean inTheLine(Player hunter, Vec3 from, Vec3 to) {
      AABB body = hunter.getBoundingBox().inflate(0.45);
      return body.contains(from) ? false : body.clip(from, to).isPresent();
   }

   /** Which talk she has now. */
   static String talk(ServerPlayer hunter) {
      return "tess";
   }

   /** A line in passing, no window: one of a few for the occasion, never the same twice running. */
   public static void says(ServerPlayer hunter, String occasion) {
      if (hunter == null) {
         return;
      }
      Talk.passing(hunter, "Tess", "tess", occasion);
   }

   @SubscribeEvent
   public static void onTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer hunter && hunter.tickCount % 20 == 0) {
         look(hunter);
      }
   }

   /** Once a second: is she still with us? */
   static void look(ServerPlayer hunter) {
      if (!Story.of(hunter).get("tess").equals("along") || !hunter.isAlive() || hunter.isSpectator()) {
         return;
      }
      Tess tess = tess(hunter);
      if (tess != null && tess.level() == hunter.level()) {
         MISSED.remove(hunter.getUUID());
         return;
      }
      if (tess != null && tess.waits()) {
         return; // left in another world on purpose
      }
      if (Story.of(hunter).get("tess.waits").equals("yes")) {
         return; // she waits in a place that is not loaded
      }
      // a moment's patience: after a loading she may still be on her way in with her chunk
      if (MISSED.merge(hunter.getUUID(), 1, Integer::sum) >= 3 && hunter.onGround()) {
         MISSED.remove(hunter.getUUID());
         make(hunter);
      }
   }

   public static void waits(ServerPlayer hunter, Tess tess, boolean waits) {
      tess.waits(waits);
      Story.of(hunter).set("tess.waits", waits ? "yes" : "");
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (event.getLevel() instanceof ServerLevel level && event.getEntity() instanceof Tess tess && tess.getOwnerUUID() != null) {
         ServerPlayer hunter = level.getServer().getPlayerList().getPlayer(tess.getOwnerUUID());
         if (hunter != null) {
            if (tess.serial < Story.of(hunter).number("tess.serial")) {
               event.setCanceled(true); // an older one: her place is taken
               return;
            }
            HERE.put(hunter.getUUID(), tess);
         }
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         // her chunk may have been loaded before her hunter was there
         for (ServerLevel level : hunter.server.getAllLevels()) {
            for (Tess tess : level.getEntities(Campaign.TESS.get(), t -> hunter.getUUID().equals(t.getOwnerUUID()))) {
               if (tess.serial < Story.of(hunter).number("tess.serial")) {
                  tess.discard();
               } else {
                  HERE.put(hunter.getUUID(), tess);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      HERE.remove(event.getEntity().getUUID());
      MISSED.remove(event.getEntity().getUUID());
      Talk.forget(event.getEntity().getUUID());
   }

   // ---------------------------------------------------------------- her blows

   public static boolean boss(LivingEntity one) {
      return one.getType().is(Tags.EntityTypes.BOSSES) || one instanceof DeepBoss && !(one instanceof FloorMob);
   }

   @SubscribeEvent
   public static void onBlow(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof Tess) {
         event.setInvulnerabilityTicks(0); // her hunter's next blow counts in full
         struck = event.getEntity().getId();
         struckAt = event.getEntity().level().getGameTime();
      }
   }

   /** The last word on her damage, after armour: a share of the foe's health, and never the last of it. XP is paid to who kills. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onDamage(LivingDamageEvent.Pre event) {
      if (event.getSource().getEntity() instanceof Tess) {
         LivingEntity foe = event.getEntity();
         event.setNewDamage(Math.clamp(foe.getMaxHealth() * (boss(foe) ? BOSS_SHARE : SHARE), 0.0F, Math.max(0.0F, foe.getHealth() - 1.0F)));
      }
   }

   /** No blow takes more than a fifth of Tess, whatever the land's level; the one that would kill puts her down. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onTessStruck(LivingDamageEvent.Pre event) {
      if (event.getEntity() instanceof Tess tess && !event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         float most = Math.min(event.getNewDamage(), tess.getMaxHealth() * 0.2F);
         if (tess.getHealth() - most <= 0.5F) {
            event.setNewDamage(0.0F);
            tess.goDown();
         } else {
            event.setNewDamage(most);
         }
      }
   }

   /** She does not knock a foe out of her hunter's reach. */
   @SubscribeEvent
   public static void onKnock(LivingKnockBackEvent event) {
      if (event.getEntity().getId() == struck && event.getEntity().level().getGameTime() == struckAt) {
         event.setStrength(event.getStrength() * 0.2F);
         struck = -1;
      }
   }

   @SubscribeEvent
   public static void onBolt(ProjectileImpactEvent event) {
      if (event.getProjectile().getOwner() instanceof Tess && event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof Player) {
         event.setCanceled(true); // flies on
      }
   }

   @SubscribeEvent
   public static void onTarget(LivingChangeTargetEvent event) {
      if (event.getNewAboutToBeSetTarget() instanceof Tess tess && tess.down()) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onHurt(LivingDamageEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer hunter && event.getNewDamage() > 0.0F) {
         Talk.close(hunter); // no talk goes on over a fight
      }
   }

   /** For building and testing: /campaign tess, /campaign talk <id>, /campaign set <name> <word>. */
   @SubscribeEvent
   public static void onCommands(RegisterCommandsEvent event) {
      var string = com.mojang.brigadier.arguments.StringArgumentType.word();
      event.getDispatcher().register(net.minecraft.commands.Commands.literal("campaign").requires(source -> source.hasPermission(2))
         .then(net.minecraft.commands.Commands.literal("tess").executes(context -> {
            ServerPlayer hunter = context.getSource().getPlayerOrException();
            fetch(hunter, join(hunter));
            return 1;
         }))
         .then(net.minecraft.commands.Commands.literal("talk").then(net.minecraft.commands.Commands.argument("id", string).executes(context -> {
            ServerPlayer hunter = context.getSource().getPlayerOrException();
            return Talk.open(hunter, tess(hunter), com.mojang.brigadier.arguments.StringArgumentType.getString(context, "id")) ? 1 : 0;
         })))
         .then(net.minecraft.commands.Commands.literal("toll").executes(context -> {
            ServerPlayer hunter = context.getSource().getPlayerOrException();
            Ruddock.toll(hunter, hunter.position().add(Vec3.directionFromRotation(0.0F, hunter.getYRot()).scale(10.0)));
            return 1;
         }))
         .then(net.minecraft.commands.Commands.literal("ruddock").executes(context -> {
            ServerPlayer hunter = context.getSource().getPlayerOrException();
            Ruddock.pit(hunter, hunter.position().add(Vec3.directionFromRotation(0.0F, hunter.getYRot()).scale(12.0)));
            return 1;
         }))
         .then(net.minecraft.commands.Commands.literal("build").then(net.minecraft.commands.Commands.argument("place", string).executes(context -> {
            var place = com.huntercampaign.places.Places.ALL.get(com.mojang.brigadier.arguments.StringArgumentType.getString(context, "place"));
            if (place != null) {
               place.build(context.getSource().getServer().overworld());
            }
            return place == null ? 0 : 1;
         })))
         .then(net.minecraft.commands.Commands.literal("step").then(net.minecraft.commands.Commands.argument("id", string).executes(context ->
            Steps.jump(context.getSource().getPlayerOrException(), com.mojang.brigadier.arguments.StringArgumentType.getString(context, "id")) ? 1 : 0)))
         .then(net.minecraft.commands.Commands.literal("set").then(net.minecraft.commands.Commands.argument("name", string).then(net.minecraft.commands.Commands.argument("word", string).executes(context -> {
            Story.of(context.getSource().getPlayerOrException()).set(com.mojang.brigadier.arguments.StringArgumentType.getString(context, "name"),
               com.mojang.brigadier.arguments.StringArgumentType.getString(context, "word"));
            return 1;
         })))));
   }
}
