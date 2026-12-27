package com.hollowcrown;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The frame for a boss that has a ground of its own ({@link WasteSite#lord}), anywhere on the map. Here is all that has to
 * do with the place: when it rises, how far its ground goes, that a broken off fight starts whole, that nothing else
 * wanders in, when it comes back. What the creature does, its strength, its phases and its chest are its own mod's
 * (Solo Leveling's AshLord); it is placed by its id, and a vanilla stand-in takes its place where that mod is missing.
 *
 * <p>The two mods only share names: the tag {@link #TAG} with the place's name, and in the creature's own data
 * {@link #GROUND}: x, y, z of the middle and the reach; the creature sets {@link #BEGUN} there once it is awake.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
final class LordGround {
   /**
    * A Lord: its id, who stands in for it in vanilla and how strong that is, where it waits (dx, dz from the place's middle,
    * on the highest floor there) and where it looks, as the game counts it: 0 south, 90 west, 180 north.
    */
   record Lord(String id, EntityType<?> standIn, double health, double attack, double dx, double dz, float yaw) {
   }

   static final String TAG = "hc_lord_", GROUND = "hc_lord_ground", BEGUN = "hc_lord_begun";
   /** Beyond its place's reach and this many blocks more nobody can strike it, and it follows nobody. */
   static final int EDGE = 16;
   /** It is there for hunters this near to the middle. */
   static final double SEEN = 176;
   /** Ticks with nobody on its ground until the fight is over, and after its fall until it is back: six days, two hours of play. */
   static final int ALONE = 400;
   static final long RETURN = 144000;

   /** What goes on at one ground now. Not saved: a world that is opened again finds each Lord whole. */
   static final class Fight {
      Mob body;
      int alone;
      boolean begun;
   }

   private static final Map<String, Fight> FIGHTS = new HashMap<>();

   private LordGround() {
   }

   static void forget() {
      FIGHTS.clear();
   }

   static Fight fight(WasteSite site) {
      return FIGHTS.computeIfAbsent(site.name, n -> new Fight());
   }

   /** When each Lord is back, by its place's name. */
   static final class State extends SavedData {
      private final Map<String, Long> back = new HashMap<>();

      static State of(ServerLevel level) {
         return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(State::new, State::read), "hollow_crown_lords");
      }

      private static State read(CompoundTag tag, HolderLookup.Provider registries) {
         State s = new State();
         CompoundTag back = tag.getCompound("back");
         back.getAllKeys().forEach(k -> s.back.put(k, back.getLong(k)));
         return s;
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         CompoundTag all = new CompoundTag();
         this.back.forEach(all::putLong);
         tag.put("back", all);
         return tag;
      }

      long back(String name) {
         return this.back.getOrDefault(name, 0L);
      }

      void back(String name, long time) {
         this.back.put(name, time);
         this.setDirty();
      }
   }

   /** Ticks until this Lord is back, 0 if it is there. */
   static long away(ServerLevel level, WasteSite site) {
      return Math.max(0, State.of(level).back(site.name) - level.getGameTime());
   }

   private static WasteSite siteOf(Entity entity) {
      for (String tag : entity.getTags()) {
         if (tag.startsWith(TAG)) {
            return Places.of(tag.substring(TAG.length()));
         }
      }
      return null;
   }

   private static double off(WasteSite site, Entity e) {
      return Math.hypot(e.getX() - site.x, e.getZ() - site.z);
   }

   /** Whether a fight goes on within `more` blocks of this place's edge here: the everyday creatures and the elites stay away. */
   static boolean fought(double x, double z, double more) {
      for (WasteSite site : Places.ALL) {
         Fight f = FIGHTS.get(site.name);
         if (f != null && f.begun && f.body != null && Math.hypot(x - site.x, z - site.z) < site.reach + more) {
            return true;
         }
      }
      return false;
   }

   @SubscribeEvent
   static void onLevelTick(LevelTickEvent.Post event) {
      if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || level.getGameTime() % 10 != 7 || Places.ALL.isEmpty() || !WasteHostiles.ours(level)) {
         return;
      }
      for (WasteSite site : Places.ALL) {
         if (site.lord() != null) {
            tick(level, site, fight(site));
         }
         if (level.getGameTime() % 20 == 7 && (site.lord() == null || FIGHTS.get(site.name).body != null) && !level.getPlayers(p -> !p.isSpectator() && off(site, p) < 340).isEmpty()) {
            site.seen(level);
         }
      }
   }

   private static void tick(ServerLevel level, WasteSite site, Fight f) {
      if (f.body != null && (f.body.isRemoved() || f.body.level() != level)) {
         // gone with its chunk, or taken away by something else: a whole one rises when somebody is near again
         end(f);
      }
      if (f.body == null) {
         rise(level, site, f);
         return;
      }
      if (!f.body.isAlive()) {
         return; // it lies dying
      }
      if (level.getDifficulty() == Difficulty.PEACEFUL) {
         leave(level, f);
         return;
      }
      List<ServerPlayer> there = level.getPlayers(p -> p.isAlive() && !p.isSpectator() && off(site, p) <= site.reach + EDGE);
      f.begun |= f.body.getHealth() < f.body.getMaxHealth() || f.body.getPersistentData().getBoolean(BEGUN) || f.body.getTarget() != null;
      f.alone = there.isEmpty() ? f.alone + 10 : 0;
      if (f.begun && f.alone >= ALONE || level.getPlayers(p -> !p.isSpectator() && off(site, p) < SEEN + 40).isEmpty()) {
         leave(level, f);
         return;
      }
      if (f.begun) {
         clear(level, site);
      }
      turnBack(level, site, f.body);
   }

   private static void end(Fight f) {
      f.body = null;
      f.alone = 0;
      f.begun = false;
   }

   private static void leave(ServerLevel level, Fight f) {
      WasteHostiles.burst(level, f.body);
      f.body.discard();
      end(f);
   }

   /** Whether it could rise now but for hunters being near. */
   static boolean may(ServerLevel level, WasteSite site) {
      return level.getDifficulty() != Difficulty.PEACEFUL && away(level, site) == 0 && site.ready(level);
   }

   private static void rise(ServerLevel level, WasteSite site, Fight f) {
      if (!may(level, site) || level.getPlayers(p -> !p.isSpectator() && off(site, p) < SEEN).isEmpty()) {
         return;
      }
      Lord lord = site.lord();
      double x = site.x + lord.dx + 0.5, z = site.z + lord.dz + 0.5;
      // not on top of a hunter who waits where it stands
      if (!level.isPositionEntityTicking(BlockPos.containing(x, 64, z)) || !level.getPlayers(p -> !p.isSpectator() && Math.hypot(p.getX() - x, p.getZ() - z) < 7).isEmpty()) {
         return;
      }
      raise(level, site, f, lord, x, z);
   }

   private static void raise(ServerLevel level, WasteSite site, Fight f, Lord lord, double x, double z) {
      WasteHostiles.Who who = new WasteHostiles.Who(lord.id, lord.standIn, "");
      if (!(WasteHostiles.create(level, who) instanceof Mob mob)) {
         return;
      }
      mob.moveTo(x, floor(level, x, z), z, lord.yaw, 0);
      mob.yBodyRot = mob.yHeadRot = lord.yaw;
      CompoundTag ground = new CompoundTag();
      ground.putInt("x", site.x);
      ground.putInt("y", floor(level, site.x + 0.5, site.z + 0.5));
      ground.putInt("z", site.z);
      ground.putInt("reach", site.reach);
      mob.getPersistentData().put(GROUND, ground);
      boolean standIn = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(lord.id)).isEmpty();
      if (standIn) {
         mob.setCustomName(net.minecraft.network.chat.Component.translatable("lord.hollow_crown." + site.name));
      }
      if (!WasteHostiles.enter(level, mob, who, TAG + site.name, true)) {
         return;
      }
      if (standIn) {
         set(mob, Attributes.MAX_HEALTH, lord.health);
         set(mob, Attributes.ATTACK_DAMAGE, lord.attack);
         set(mob, Attributes.KNOCKBACK_RESISTANCE, 1);
         mob.setHealth(mob.getMaxHealth());
      }
      end(f);
      f.body = mob;
      WasteHostiles.burst(level, mob);
   }

   private static void set(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
      AttributeInstance a = mob.getAttribute(attribute);
      if (a != null) {
         a.setBaseValue(value);
      }
   }

   private static int floor(ServerLevel level, double x, double z) {
      return level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
   }

   /** Lured, thrown or fallen out of its ground, it is set back where it began, as hurt as it was. */
   private static void turnBack(ServerLevel level, WasteSite site, Mob body) {
      double off = off(site, body);
      if (off <= site.reach + EDGE && body.getY() > Terrain.height(site.x, site.z) - 60) {
         return;
      }
      body.setTarget(null);
      if (off <= site.reach + EDGE + 8 && body.getY() > Terrain.height(site.x, site.z) - 60) {
         body.getNavigation().moveTo(site.x + 0.5, floor(level, site.x + 0.5, site.z + 0.5), site.z + 0.5, 1);
         return;
      }
      Lord lord = site.lord();
      double x = site.x + lord.dx + 0.5, z = site.z + lord.dz + 0.5;
      WasteHostiles.burst(level, body);
      body.teleportTo(x, floor(level, x, z), z);
      body.setDeltaMovement(0, 0, 0);
      body.fallDistance = 0;
      body.getNavigation().stop();
      WasteHostiles.burst(level, body);
   }

   /** The ash's everyday creatures and elites that have strayed into a fight sink away. */
   private static void clear(ServerLevel level, WasteSite site) {
      int r = site.reach + EDGE, y = Terrain.height(site.x, site.z);
      for (Entity e : level.getEntities((Entity) null, new net.minecraft.world.phys.AABB(site.x - r, y - 40, site.z - r, site.x + r, y + 60, site.z + r),
            e -> e.isAlive() && e.getTags().stream().anyMatch(t -> t.equals(WasteHostiles.LIFE_TAG) || t.startsWith(WasteHostiles.ELITE_TAG)))) {
         WasteHostiles.burst(level, e);
         e.discard();
      }
   }

   /** What comes from beyond its ground does nothing: nobody shoots it from a hill. */
   @SubscribeEvent(priority = EventPriority.HIGHEST)
   static void onHurt(LivingIncomingDamageEvent event) {
      LivingEntity body = event.getEntity();
      WasteSite site = body.level().isClientSide() ? null : siteOf(body);
      if (site == null) {
         return;
      }
      if (beyond(site, event.getSource())) {
         event.setCanceled(true);
      }
   }

   static boolean beyond(WasteSite site, DamageSource source) {
      return source.getEntity() != null && off(site, source.getEntity()) > site.reach + EDGE;
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   static void onDeath(LivingDeathEvent event) {
      if (event.getEntity().level() instanceof ServerLevel level) {
         WasteSite site = siteOf(event.getEntity());
         if (site != null) {
            State.of(level).back(site.name, level.getGameTime() + RETURN);
         }
      }
   }

   /** Right click on a block inside a place: its own class may answer. */
   @SubscribeEvent
   static void onUse(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock event) {
      if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof ServerPlayer player) || event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND
            || player.isSpectator() || !WasteHostiles.ours(level)) {
         return;
      }
      BlockPos at = event.getPos();
      for (WasteSite site : Places.ALL) {
         if (Math.hypot(at.getX() - site.x, at.getZ() - site.z) <= site.reach && site.used(level, player, at, level.getBlockState(at))) {
            event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
            event.setCanceled(true);
            return;
         }
      }
   }
}
