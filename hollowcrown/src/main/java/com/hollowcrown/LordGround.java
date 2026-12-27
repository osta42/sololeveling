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
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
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
    * Who holds a ground, and by which rules. Any creature of any mod: `called` is the name it is remembered by (for ever),
    * `id` the creature, `standIn` who takes its place in vanilla, health and attack exactly these for one hunter. The rest
    * has values for a Lord of the ash, changed one by one: {@code new Lord("gate-sergeant", id, standIn, 12000, 150).at(0, 6, 180).back(72000)}.
    *
    * @param own it brings its numbers, party growth, phases and spoils itself (Solo Leveling's AshLord): the frame leaves them alone
    * @param dx where it waits, from the place's middle, on the highest floor there; `yaw` as the game counts it: 0 south, 90 west, 180 north
    * @param back ticks from its fall until it is back
    * @param party how much more health for each hunter after the first, as a share
    * @param second the share of its health at which its second phase begins, 0 for none: no blow goes past it
    * @param size its size, 1 as it is
    * @param loot a table of {@code hollow_crown:<loot>}, rolled for every hunter who was there; "" for only what the creature drops itself
    */
   record Lord(String called, String id, EntityType<?> standIn, double health, double attack, boolean own, double dx, double dz, float yaw, long back, double party, double second, double size, String loot) {
      Lord(String called, String id, EntityType<?> standIn, double health, double attack) {
         this(called, id, standIn, health, attack, false, 0, 0, 0, RETURN, 0.6, 0, 1, "");
      }

      /** One of Solo Leveling's Lords of the ash. */
      static Lord ash(String called, String code, EntityType<?> standIn, double health, double attack) {
         return new Lord(called, "solo_leveling:" + code + "_lord", standIn, health, attack, true, 0, 0, 0, RETURN, 0.6, 0, 1, "");
      }

      Lord at(double dx, double dz, float yaw) {
         return new Lord(this.called, this.id, this.standIn, this.health, this.attack, this.own, dx, dz, yaw, this.back, this.party, this.second, this.size, this.loot);
      }

      Lord back(long ticks) {
         return new Lord(this.called, this.id, this.standIn, this.health, this.attack, this.own, this.dx, this.dz, this.yaw, ticks, this.party, this.second, this.size, this.loot);
      }

      Lord party(double share) {
         return new Lord(this.called, this.id, this.standIn, this.health, this.attack, this.own, this.dx, this.dz, this.yaw, this.back, share, this.second, this.size, this.loot);
      }

      Lord second(double share) {
         return new Lord(this.called, this.id, this.standIn, this.health, this.attack, this.own, this.dx, this.dz, this.yaw, this.back, this.party, share, this.size, this.loot);
      }

      Lord size(double size) {
         return new Lord(this.called, this.id, this.standIn, this.health, this.attack, this.own, this.dx, this.dz, this.yaw, this.back, this.party, this.second, size, this.loot);
      }

      Lord loot(String table) {
         return new Lord(this.called, this.id, this.standIn, this.health, this.attack, this.own, this.dx, this.dz, this.yaw, this.back, this.party, this.second, this.size, table);
      }
   }

   /** Things to strike have a tag that begins like a Lord's, so a saved one is not let back in either. */
   static final String THING = "hc_lord_thing_";
   private static final ResourceLocation MADE = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "lord"), PARTY = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "lord_party");
   /** Ticks nothing hurts it while it turns. */
   private static final int TURN = 40;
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
      boolean begun, turned;
      /** Ticks since it began, and until when nothing hurts it. */
      int tick;
      long safe;
      /** How many hunters its health counts. */
      int party = 1;
      final java.util.Set<java.util.UUID> struck = new java.util.HashSet<>();
      final java.util.List<Entity> things = new java.util.ArrayList<>();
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

      /** Each region has a list of its own. */
      static State of(ServerLevel level, Places.Area area) {
         return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(State::new, State::read), area.lords);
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
      return Math.max(0, State.of(level, site.area).back(site.name) - level.getGameTime());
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
      if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || Places.ALL.isEmpty() || !WasteHostiles.ours(level)) {
         return;
      }
      for (Map.Entry<String, Fight> each : FIGHTS.entrySet()) {
         Fight f = each.getValue();
         if (f.begun && f.body != null && f.body.isAlive()) {
            WasteSite site = Places.of(each.getKey());
            site.fighting(level, f.body, there(level, site), f.tick++);
         }
      }
      if (level.getGameTime() % 10 != 7) {
         return;
      }
      for (WasteSite site : Places.ALL) {
         if (site.lord() != null) {
            Fight f = fight(site);
            tick(level, site, f);
            if (!f.begun && may(level, site)) {
               FarSigns.show(level, site);
            }
         }
         if (level.getGameTime() % 20 == 7 && !level.getPlayers(p -> !p.isSpectator() && off(site, p) < 340).isEmpty()) {
            site.seen(level);
         }
      }
   }

   private static void tick(ServerLevel level, WasteSite site, Fight f) {
      if (f.body != null && (f.body.isRemoved() || f.body.level() != level)) {
         // gone with its chunk, or taken away by something else: a whole one rises when somebody is near again
         end(level, site, f, false);
      }
      if (f.body == null) {
         rise(level, site, f);
         return;
      }
      if (!f.body.isAlive()) {
         return; // it lies dying
      }
      if (level.getDifficulty() == Difficulty.PEACEFUL) {
         leave(level, site, f);
         return;
      }
      List<ServerPlayer> there = there(level, site);
      boolean before = f.begun;
      if (f.body.getTarget() != null && !wakes(site, f, f.body.getTarget())) {
         f.body.setTarget(null);
      }
      f.begun = roused(f) || f.body.getTarget() != null;
      f.alone = there.isEmpty() ? f.alone + 10 : 0;
      if (f.begun && f.alone >= ALONE || level.getPlayers(p -> !p.isSpectator() && off(site, p) < SEEN + 40).isEmpty()) {
         leave(level, site, f);
         return;
      }
      if (f.begun) {
         if (!before) {
            site.begun(level, f.body);
         }
         clear(level, site);
         if (!site.lord().own && there.size() > f.party) {
            grow(f, site.lord(), Math.min(there.size(), 8));
         }
         if (f.body.getTarget() != null && off(site, f.body.getTarget()) > site.reach + EDGE) {
            f.body.setTarget(null);
         }
      }
      turnBack(level, site, f.body);
   }

   /** Whether its fight has begun by anything but a target: it has been hurt, or it says so itself. */
   private static boolean roused(Fight f) {
      return f.begun || f.body.getHealth() < f.body.getMaxHealth() || f.body.getPersistentData().getBoolean(BEGUN);
   }

   /**
    * Whether this target counts. A captain that waits is woken only by a hunter within its waking distance or one who has struck
    * it. The creature's own goals cannot be trusted with that: they keep the sight it had when it was made, and the pack's
    * creatures have goals of their own. A Lord that brings its own rules (Solo Leveling's AshLord) sees to it itself.
    */
   private static boolean wakes(WasteSite site, Fight f, LivingEntity target) {
      return site.lord().own || roused(f) || target instanceof ServerPlayer p && (f.struck.contains(p.getUUID()) || f.body.distanceTo(p) <= site.wakes(f.body));
   }

   @SubscribeEvent
   static void onTarget(net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent event) {
      LivingEntity body = event.getEntity();
      WasteSite site = event.getNewAboutToBeSetTarget() == null || body.level().isClientSide() ? null : siteOf(body);
      if (site != null && site.lord() != null && fight(site).body == body && !wakes(site, fight(site), event.getNewAboutToBeSetTarget())) {
         event.setCanceled(true);
      }
   }

   /** Those who fight on this ground: nobody beyond it. */
   private static List<ServerPlayer> there(ServerLevel level, WasteSite site) {
      return level.getPlayers(p -> p.isAlive() && !p.isSpectator() && off(site, p) <= site.reach + EDGE);
   }

   private static void end(ServerLevel level, WasteSite site, Fight f, boolean won) {
      boolean fought = f.begun;
      f.body = null;
      f.alone = f.tick = 0;
      f.begun = f.turned = false;
      f.safe = 0;
      f.party = 1;
      f.struck.clear();
      f.things.forEach(Entity::discard);
      f.things.clear();
      if (fought) {
         site.ended(level, won);
      }
   }

   private static void leave(ServerLevel level, WasteSite site, Fight f) {
      Mob body = f.body;
      WasteHostiles.burst(level, body);
      end(level, site, f, false);
      body.discard();
   }

   /** More health for more hunters, never less again; what it has lost stays the same share. */
   private static void grow(Fight f, Lord lord, int hunters) {
      AttributeInstance health = f.body.getAttribute(Attributes.MAX_HEALTH);
      f.party = hunters;
      if (health == null || lord.party <= 0) {
         return;
      }
      float share = f.body.getHealth() / f.body.getMaxHealth();
      health.addOrReplacePermanentModifier(new AttributeModifier(PARTY, lord.party * (hunters - 1), AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      f.body.setHealth(f.body.getMaxHealth() * share);
   }

   /**
    * Something of the place that hunters can strike or use in a fight: an unseen box round whatever is built or shown there.
    * {@link WasteSite#struck} is told. It goes when the fight ends, or by discard().
    */
   static Entity thing(ServerLevel level, WasteSite site, String name, double x, double y, double z, float wide, float high) {
      net.minecraft.world.entity.Interaction box = EntityType.INTERACTION.create(level);
      CompoundTag shape = box.saveWithoutId(new CompoundTag());
      shape.putFloat("width", wide);
      shape.putFloat("height", high);
      shape.putBoolean("response", true);
      box.load(shape);
      box.moveTo(x, y, z);
      box.addTag(THING + site.name + "/" + name);
      level.addFreshEntity(box);
      fight(site).things.add(box);
      return box;
   }

   private static boolean touched(ServerPlayer player, Entity body, boolean used) {
      for (String tag : body.getTags()) {
         if (tag.startsWith(THING)) {
            String[] of = tag.substring(THING.length()).split("/", 2);
            Places.of(of[0]).struck(player.serverLevel(), player, of[1], body, used);
            return true;
         }
      }
      return false;
   }

   @SubscribeEvent
   static void onStrike(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && touched(player, event.getTarget(), false)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   static void onTouch(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract event) {
      if (event.getHand() == net.minecraft.world.InteractionHand.MAIN_HAND && event.getEntity() instanceof ServerPlayer player && !player.isSpectator() && touched(player, event.getTarget(), true)) {
         event.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS);
         event.setCanceled(true);
      }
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
      if (standIn || !lord.own) {
         mob.setCustomName(net.minecraft.network.chat.Component.translatable("lord.hollow_crown." + site.name));
      }
      if (!WasteHostiles.enter(level, mob, who, TAG + site.name, true)) {
         return;
      }
      if (standIn || !lord.own) {
         worn(mob);
         exactly(mob, Attributes.MAX_HEALTH, lord.health);
         exactly(mob, Attributes.ATTACK_DAMAGE, lord.attack);
         set(mob, Attributes.KNOCKBACK_RESISTANCE, 1);
         if (lord.size != 1) {
            set(mob, Attributes.SCALE, lord.size);
         }
         mob.setHealth(mob.getMaxHealth());
      }
      site.risen(level, mob);
      f.body = mob;
      WasteHostiles.burst(level, mob);
   }

   private static void set(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
      AttributeInstance a = mob.getAttribute(attribute);
      if (a != null) {
         a.setBaseValue(value);
      }
   }

   /** What it holds and wears counts from now on and not from its next tick, or the weapon would come on top of the numbers below. */
   private static void worn(Mob mob) {
      for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
         mob.getItemBySlot(slot).forEachModifier(slot, (attribute, modifier) -> {
            AttributeInstance a = mob.getAttribute(attribute);
            if (a != null) {
               a.removeModifier(modifier.id());
               a.addTransientModifier(modifier);
            }
         });
      }
   }

   /** The value it ends with, whatever another mod has made of it by its level a moment before. */
   private static void exactly(Mob mob, net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute> attribute, double value) {
      AttributeInstance a = mob.getAttribute(attribute);
      if (a == null) {
         return;
      }
      a.removeModifier(MADE);
      if (a.getValue() <= 0) {
         a.setBaseValue(value);
      } else {
         a.addOrReplacePermanentModifier(new AttributeModifier(MADE, value / a.getValue() - 1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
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
      if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      ServerLevel level = (ServerLevel) body.level();
      if (beyond(site, event.getSource()) || WasteHostiles.everyday(event.getSource().getEntity()) || level.getGameTime() < fight(site).safe || !site.open(level, (Mob) body, event.getSource())) {
         event.setCanceled(true);
      } else if (event.getSource().getEntity() instanceof ServerPlayer player) {
         fight(site).struck.add(player.getUUID());
      }
   }

   /** The turn to the second phase, for a creature that has none of its own: no blow goes past it. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   static void onWound(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
      LivingEntity body = event.getEntity();
      WasteSite site = body.level().isClientSide() ? null : siteOf(body);
      if (site == null || site.lord() == null || site.lord().own || site.lord().second <= 0 || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         return;
      }
      Fight f = fight(site);
      float at = (float) (body.getMaxHealth() * site.lord().second);
      if (!f.turned && body.getHealth() - event.getNewDamage() <= at) {
         event.setNewDamage(Math.max(0, body.getHealth() - at));
         f.turned = true;
         f.safe = body.level().getGameTime() + TURN;
         site.turned((ServerLevel) body.level(), (Mob) body);
      }
   }

   static boolean beyond(WasteSite site, DamageSource source) {
      return source.getEntity() != null && off(site, source.getEntity()) > site.reach + EDGE;
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   static void onDeath(LivingDeathEvent event) {
      if (event.getEntity().level() instanceof ServerLevel level) {
         WasteSite site = siteOf(event.getEntity());
         if (site != null && site.lord() != null) {
            State.of(level, site.area).back(site.name, level.getGameTime() + site.lord().back);
            fallen(level, site, fight(site), event.getEntity());
         }
      }
   }

   /** The System's one line when a Lord of the ash falls (docs/story/NAMES.md): its short name, or `own` if it has none, in bold. */
   static net.minecraft.network.chat.Component rest(String place, net.minecraft.network.chat.Component own) {
      var name = net.minecraft.network.chat.Component.translatableWithFallback("rest.hollow_crown." + place, own.getString()).withStyle(s -> s.withBold(true).withColor(0xFFFFFF));
      return net.minecraft.network.chat.Component.translatable("waste.hollow_crown.system").withColor(0x4FD8FF).append(" ")
            .append(net.minecraft.network.chat.Component.translatable("waste.hollow_crown.rest" + (place.equals("vigil-field") ? ".cortege" : ""), name).withColor(0xA8C8DC));
   }

   /** Everybody who was there has beaten it, and has spoils of their own: those on its ground, and those who struck it and are still near. */
   private static void fallen(ServerLevel level, WasteSite site, Fight f, LivingEntity body) {
      Lord lord = site.lord();
      for (ServerPlayer player : level.getPlayers(p -> !p.isSpectator() && (off(site, p) <= site.reach + EDGE || f.struck.contains(p.getUUID()) && off(site, p) < SEEN))) {
         boolean first = !Explored.beaten(player, lord.called);
         Explored.beatenBy(player, site, lord.called);
         if (site.area == Places.Area.ASH) {
            player.sendSystemMessage(rest(site.name, body.getName()));
         }
         List<net.minecraft.world.item.ItemStack> spoils = List.of();
         if (site.area == Places.Area.VALLEY && !lord.own && Explored.captain != null) {
            spoils = Explored.captain.apply(player, first); // the System's own for a captain, in place of the table
         } else if (!lord.loot.isEmpty()) {
            var table = level.getServer().reloadableRegistries().getLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, lord.loot)));
            var with = new net.minecraft.world.level.storage.loot.LootParams.Builder(level).withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, body.position())
                  .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.THIS_ENTITY, player).withLuck(player.getLuck()).create(net.minecraft.world.level.storage.loot.parameters.LootContextParamSets.CHEST);
            spoils = table.getRandomItems(with);
         }
         for (net.minecraft.world.item.ItemStack stack : spoils) {
            // lies where it fell, and only this hunter can pick it up
            var item = new net.minecraft.world.entity.item.ItemEntity(level, body.getX(), body.getY() + 0.5, body.getZ(), stack);
            item.setTarget(player.getUUID());
            item.setUnlimitedLifetime();
            item.setInvulnerable(true);
            level.addFreshEntity(item);
         }
      }
      Mob gone = f.body;
      end(level, site, f, true);
      f.body = gone; // it lies dying; the next tick after it is gone clears it away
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
