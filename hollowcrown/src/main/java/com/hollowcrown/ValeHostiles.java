package com.hollowcrown;

import com.hollowcrown.ValeRules.Foe;
import com.hollowcrown.WasteHostiles.Who;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * The everyday life of the Stillvale and the Wakewood (docs/overhaul/VALLEY-JOURNEY.md, 4.1 and 4.5): small companies
 * that come out of cover, a rare one for each road's country, quiet where one looks at the castle, and harmless
 * creatures by day once the king is at rest. All numbers and names are in {@link ValeRules}. The creatures out at any
 * time are kept in a list, so nothing searches the world: a glance once a second, a roll of the dice every ten.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
final class ValeHostiles {
   /** When something last came for a hunter. */
   private static final java.util.Map<java.util.UUID, Long> LAST = new java.util.HashMap<>();
   static final String LIFE = Vale.TAGS + "life", ELITE = Vale.TAGS + "elite_", CALM = Vale.TAGS + "calm";
   private static final ResourceLocation STRENGTH = ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, "vale_strength");
   /** The everyday ones that are out, the harmless ones, and the rare one of each country. */
   static final Set<Mob> OUT = new HashSet<>();
   private static final Set<Mob> CALMED = new HashSet<>();
   static final Mob[] RARE = new Mob[ValeRules.ELITES.size()];
   /** Where each hunter last moved, and when. */
   private static final Map<UUID, Stood> STOOD = new HashMap<>();

   private record Stood(double x, double z, long since) {
   }

   private ValeHostiles() {
   }

   /** What the world remembers. A file of its own: a world from before has none and begins with every fight standing. */
   static final class State extends SavedData {
      final long[] eliteBack = new long[ValeRules.ELITES.size()];
      /** When each fight fell; 0 once it may stand again. */
      final long[] down = new long[ValeRules.FIGHTS.size()];
      /** When each was last won and by whom, and when each road last paid. */
      final long[] won = new long[ValeRules.FIGHTS.size()], paid = new long[ValeRules.ROADS.length];
      final List<Set<UUID>> by = new ArrayList<>();
      /** Roads cleared by a hunter who was not there to be paid, a bit for each road. */
      final Map<UUID, Integer> owed = new HashMap<>();

      State() {
         for (int i = 0; i < ValeRules.FIGHTS.size(); i++) {
            this.by.add(new HashSet<>());
         }
      }

      static State of(ServerLevel level) {
         return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(State::new, State::read), "hollow_crown_vale");
      }

      static State read(CompoundTag tag, HolderLookup.Provider registries) {
         State s = new State();
         copy(tag, "eliteBack", s.eliteBack);
         copy(tag, "down", s.down);
         copy(tag, "won", s.won);
         copy(tag, "paid", s.paid);
         ListTag by = tag.getList("by", Tag.TAG_COMPOUND);
         for (int i = 0; i < Math.min(by.size(), s.by.size()); i++) {
            for (Tag id : by.getCompound(i).getList("who", Tag.TAG_INT_ARRAY)) {
               s.by.get(i).add(net.minecraft.nbt.NbtUtils.loadUUID(id));
            }
         }
         CompoundTag owed = tag.getCompound("owed");
         owed.getAllKeys().forEach(id -> s.owed.put(UUID.fromString(id), owed.getInt(id)));
         return s;
      }

      private static void copy(CompoundTag tag, String name, long[] into) {
         long[] from = tag.getLongArray(name);
         System.arraycopy(from, 0, into, 0, Math.min(from.length, into.length));
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         tag.putLongArray("eliteBack", this.eliteBack);
         tag.putLongArray("down", this.down);
         tag.putLongArray("won", this.won);
         tag.putLongArray("paid", this.paid);
         ListTag by = new ListTag();
         for (Set<UUID> set : this.by) {
            ListTag who = new ListTag();
            set.forEach(id -> who.add(net.minecraft.nbt.NbtUtils.createUUID(id)));
            CompoundTag one = new CompoundTag();
            one.put("who", who);
            by.add(one);
         }
         tag.put("by", by);
         CompoundTag owed = new CompoundTag();
         this.owed.forEach((id, roads) -> owed.putInt(id.toString(), roads));
         tag.put("owed", owed);
         return tag;
      }
   }

   // ---- shared with the road fights

   /** The hunters in or near this land. */
   static List<ServerPlayer> hunters(ServerLevel level) {
      return level.getPlayers(p -> !p.isSpectator() && p.isAlive() && Math.hypot(p.getX(), p.getZ()) < ValeRules.OUTER + ValeRules.GONE);
   }

   /** One a creature may hunt. */
   static boolean fair(Player p) {
      return p.isAlive() && !p.isCreative() && !p.isSpectator() && !p.isInvulnerable();
   }

   static double flat(Entity e, double x, double z) {
      return Math.hypot(e.getX() - x, e.getZ() - z);
   }

   /** Lifts a creature's own health and attack to its rank's, never below what it has. Solo Leveling's level multiplies the whole. */
   static void strengthen(Entity e, ValeRules.Rank rank) {
      if (e instanceof LivingEntity mob) {
         lift(mob, Attributes.MAX_HEALTH, rank.health);
         lift(mob, Attributes.ATTACK_DAMAGE, rank.attack);
      }
   }

   private static void lift(LivingEntity mob, net.minecraft.core.Holder<Attribute> what, double least) {
      var it = mob.getAttribute(what);
      if (it == null) {
         return;
      }
      // what it holds counts in: a sword on top of the rank's blow would be a rank more, and its level makes much of it
      double[] own = {it.getBaseValue()};
      mob.getMainHandItem().forEachModifier(net.minecraft.world.entity.EquipmentSlot.MAINHAND, (which, held) -> {
         if (which.equals(what) && held.operation() == AttributeModifier.Operation.ADD_VALUE) {
            own[0] += held.amount();
         }
      });
      it.removeModifier(STRENGTH);
      if (own[0] > 0 && own[0] < least) {
         it.addPermanentModifier(new AttributeModifier(STRENGTH, least / own[0] - 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
      }
   }

   /** Into the world, with its rank's strength; it already stands where it shall. */
   static boolean enter(ServerLevel level, Entity mob, Foe foe, String tag, boolean stays) {
      if (!WasteHostiles.enter(level, mob, foe.who(), tag, stays)) {
         return false;
      }
      strengthen(mob, foe.rank()); // now that it has its weapon
      if (mob instanceof LivingEntity body) {
         body.setHealth(body.getMaxHealth());
      }
      return true;
   }

   /** Leaves and earth where something breaks out of the undergrowth. */
   static void rustle(ServerLevel level, Entity mob) {
      double w = mob.getBbWidth();
      level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SPRUCE_LEAVES.defaultBlockState()), mob.getX(), mob.getY() + 0.8, mob.getZ(), (int) (12 + 14 * w), w * 0.6, 0.6, w * 0.6, 0.1);
      level.playSound(null, mob.blockPosition(), SoundEvents.AZALEA_LEAVES_BREAK, SoundSource.HOSTILE, 1.2F, 0.7F);
   }

   /** The top of the natural ground at a column as feet stand on it, or a number far off where something else is there or the land sleeps. */
   static int ground(ServerLevel level, int x, int z) {
      if (!level.isPositionEntityTicking(new BlockPos(x, 64, z))) {
         return Integer.MIN_VALUE;
      }
      int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
      return Math.abs(y - 1 - Terrain.height(x, z)) <= 2 ? y : Integer.MIN_VALUE;
   }

   /** Whether no hunter sees this spot: out of their view, or something solid is between. */
   static boolean hidden(ServerLevel level, double x, double y, double z) {
      Vec3 at = new Vec3(x, y + 1.4, z);
      for (ServerPlayer p : hunters(level)) {
         Vec3 to = at.subtract(p.getEyePosition());
         if (to.length() < 80 && to.normalize().dot(p.getViewVector(1)) > Math.cos(Math.toRadians(ValeRules.VIEW_HALF))
               && level.clip(new ClipContext(p.getEyePosition(), at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p)).getType() == HitResult.Type.MISS) {
            return false;
         }
      }
      return true;
   }

   /** How many of ours are within MOST_REACH of a place. */
   static int about(double x, double z) {
      int n = 0;
      for (Mob m : OUT) {
         n += m.isAlive() && flat(m, x, z) < ValeRules.MOST_REACH ? 1 : 0;
      }
      for (Mob m : RARE) {
         n += m != null && m.isAlive() && flat(m, x, z) < ValeRules.MOST_REACH ? 1 : 0;
      }
      return n + ValeRoads.about(x, z);
   }

   // ---- where and when it is quiet

   /** The country a column lies in: a road's number in the valley, 4 in the Wakewood, -1 where none of this happens. */
   static int country(int x, int z) {
      double r = Math.hypot(x, z);
      if (r < ValeRules.INNER || r > ValeRules.OUTER || Land.biome(x, z) == Land.B_GREYWASTE) {
         return -1;
      }
      return r >= ValeRules.WAKEWOOD ? 4 : road(x, z);
   }

   static int road(int x, int z) {
      return Math.abs(x) > Math.abs(z) ? x < 0 ? Terrain.PASS : Terrain.EMBER_TRAIL : z < 0 ? Terrain.FROST_TRAIL : Terrain.VERDANT_TRAIL;
   }

   static double toCamp(double x, double z) {
      double best = 1e9;
      for (Camps.Camp c : Camps.ALL) {
         best = Math.min(best, Math.hypot(x - c.x(), z - c.z()));
      }
      return best;
   }

   static double toFoot(double x, double z) {
      return Math.hypot(x - ValleyPaths.FOOT_X, z - ValleyPaths.FOOT_Z);
   }

   /** Blocks to the edge of the nearest place of the valley, its cleared ground counted in; less than 0 inside. Every place that is built counts by itself. */
   static double toPlace(double x, double z) {
      double best = 1e9;
      for (WasteSite s : Places.INNER) {
         best = Math.min(best, Math.hypot(x - s.x, z - s.z) - s.reach - s.clearing());
      }
      return best;
   }

   private static boolean quiet(ServerLevel level, double x, double z) {
      return toPlace(x, z) < ValeRules.QUIET_PLACE || LordGround.fought(x, z, 90) || toCamp(x, z) < ValeRules.QUIET_CAMP || toFoot(x, z) < ValeRules.QUIET_FOOT || level.getPlayers(p -> looking(p) && flat(p, x, z) < ValeRules.QUIET_LOOK).size() > 0;
   }

   /** A hunter who has stood still at a lookout for a while. */
   static boolean looking(Player p) {
      Stood stood = STOOD.get(p.getUUID());
      return stood != null && p.level().getGameTime() - stood.since >= ValeRules.LOOKING && Arrays.stream(ValleyPaths.LOOKOUTS).anyMatch(l -> flat(p, l[0], l[1]) <= ValeRules.LOOKOUT);
   }

   private static void watch(ServerPlayer p, long now) {
      Stood stood = STOOD.get(p.getUUID());
      if (stood == null || flat(p, stood.x, stood.z) > 1.5) {
         STOOD.put(p.getUUID(), new Stood(p.getX(), p.getZ(), now));
      }
   }

   /** The king is at rest and it is day. */
   static boolean calm(ServerLevel level) {
      return level.isDay() && Clears.of(level).rest;
   }

   // ---- meetings

   /** A place in cover for a company to come from, or null. */
   static BlockPos cover(ServerLevel level, ServerPlayer hunter, RandomSource random) {
      double a = random.nextDouble() * Math.PI * 2, d = ValeRules.FROM + 1 + random.nextInt(ValeRules.TO - ValeRules.FROM);
      int x = (int) Math.floor(hunter.getX() + d * Math.cos(a)), z = (int) Math.floor(hunter.getZ() + d * Math.sin(a));
      if (country(x, z) < 0 || quiet(level, x, z) || hunters(level).stream().anyMatch(p -> flat(p, x, z) < ValeRules.FROM)) {
         return null;
      }
      int y = ground(level, x, z);
      return y != Integer.MIN_VALUE && hidden(level, x + 0.5, y, z + 0.5) ? new BlockPos(x, y, z) : null;
   }

   /** Stands one more of a company near a spot, or false. */
   private static boolean stand(ServerLevel level, Entity mob, BlockPos at, List<Entity> placed) {
      for (int k = 0; k < 6; k++) {
         int x = at.getX() + level.random.nextInt(9) - 4, z = at.getZ() + level.random.nextInt(9) - 4, y = ground(level, x, z);
         if (y != Integer.MIN_VALUE && !quiet(level, x, z) && WasteHostiles.fits(level, mob, x + 0.5, z + 0.5, y, placed) && hunters(level).stream().allMatch(p -> flat(p, x, z) >= ValeRules.FROM - 4)) {
            return true;
         }
      }
      return false;
   }

   /** An everyday company comes out of cover after a hunter; how many. `room`: no more than so many. */
   static int life(ServerLevel level, BlockPos at, ServerPlayer hunter, int room) {
      int country = country(at.getX(), at.getZ());
      if (country == 4 && level.random.nextFloat() < ValeRules.ROADS_OWN) {
         country = road(at.getX(), at.getZ());
      }
      List<ValeRules.Pack> packs = ValeRules.LIFE.get(country);
      int roll = level.random.nextInt(packs.stream().mapToInt(ValeRules.Pack::weight).sum()), i = 0;
      while ((roll -= packs.get(i).weight()) >= 0) {
         i++;
      }
      ValeRules.Pack pack = packs.get(i);
      int count = Math.min(room, pack.min() + level.random.nextInt(pack.max() - pack.min() + 1));
      List<Entity> placed = new ArrayList<>();
      while (placed.size() < count) {
         Entity mob = WasteHostiles.create(level, pack.foe().who());
         if (mob == null || !stand(level, mob, at, placed) || !enter(level, mob, pack.foe(), LIFE, false)) {
            break;
         }
         placed.add(mob);
         if (mob instanceof Mob m) {
            OUT.add(m);
            if (fair(hunter)) {
               m.setTarget(hunter);
            }
         }
      }
      if (!placed.isEmpty()) {
         rustle(level, placed.get(0));
      }
      return placed.size();
   }

   /** The country's rare one, if its rest is over and it is not about already. */
   static Mob rare(ServerLevel level, BlockPos at) {
      int country = country(at.getX(), at.getZ());
      if (country < 0 || RARE[country] != null && !RARE[country].isRemoved() || State.of(level).eliteBack[country] > level.getGameTime()) {
         return null;
      }
      Foe foe = ValeRules.ELITES.get(country);
      if (!(WasteHostiles.create(level, foe.who()) instanceof Mob mob) || !stand(level, mob, at, List.of()) || !enter(level, mob, foe, ELITE + country, true)) {
         return null;
      }
      rustle(level, mob);
      level.playSound(null, mob.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 4, 0.7F);
      return RARE[country] = mob;
   }

   /** After the ending, by day: something that harms nobody; how many. */
   static int harmless(ServerLevel level, BlockPos at, int room) {
      int roll = level.random.nextInt(ValeRules.CALM.stream().mapToInt(ValeRules.Calm::weight).sum()), i = 0;
      while ((roll -= ValeRules.CALM.get(i).weight()) >= 0) {
         i++;
      }
      ValeRules.Calm kind = ValeRules.CALM.get(i);
      Who who = kind.who();
      int count = Math.min(room, kind.min() + level.random.nextInt(kind.max() - kind.min() + 1));
      List<Entity> placed = new ArrayList<>();
      while (placed.size() < count) {
         Entity e = WasteHostiles.create(level, who);
         if (!(e instanceof Mob mob) || !stand(level, mob, at, placed) || !WasteHostiles.enter(level, mob, who, CALM, false)) {
            break;
         }
         placed.add(mob);
         CALMED.add(mob);
      }
      return placed.size();
   }

   private static int near(Set<Mob> of, Entity hunter) {
      return (int) of.stream().filter(m -> m.isAlive() && flat(m, hunter.getX(), hunter.getZ()) < ValeRules.MOST_REACH).count();
   }

   /** For how many seconds nothing has happened to a hunter; a road fight still to be won close by is something. */
   private static double waited(ServerLevel level, ServerPlayer hunter) {
      long now = level.getGameTime(), last = LAST.getOrDefault(hunter.getUUID(), 0L);
      if (last > now || last < now - 6000 || ValeRoads.UP.values().stream().anyMatch(up -> flat(hunter, ValeRoads.at(up.fight).x, ValeRoads.at(up.fight).z) < ValeRules.QUARREL_SEEN)) {
         LAST.put(hunter.getUUID(), last = now);
      }
      return (now - last) / 20.0;
   }

   /** Every ten seconds, for each party or lone hunter: perhaps a meeting. Never a long while without: on average as often as the rules say, and hardly ever a minute with nothing. */
   static void meet(ServerLevel level, ServerPlayer hunter, int party) {
      if (level.getDifficulty() == Difficulty.PEACEFUL && !calm(level) || country(hunter.getBlockX(), hunter.getBlockZ()) < 0 || looking(hunter) || toPlace(hunter.getX(), hunter.getZ()) < 0
            || hunter.getY() < Terrain.height(hunter.getBlockX(), hunter.getBlockZ()) - 12) {
         return;
      }
      RandomSource random = level.random;
      double every = level.isDay() ? ValeRules.MEET_DAY : ValeRules.MEET_NIGHT;
      boolean calm = calm(level), life = random.nextDouble() < (level.isDay() ? 6 : 8) / every || waited(level, hunter) >= every * 1.25, rare = !calm && random.nextDouble() < 10 / ValeRules.ELITE_EVERY;
      int most = party > 1 ? ValeRules.LIFE_PARTY : ValeRules.LIFE_ONE, room = Math.min(most - near(calm ? CALMED : OUT, hunter), ValeRules.MOST - about(hunter.getX(), hunter.getZ()));
      if (!life && !rare || room < 2) {
         return;
      }
      for (int i = 0; i < 16; i++) {
         BlockPos at = cover(level, hunter, random);
         if (at != null && (rare && rare(level, at) != null || life && (calm ? harmless(level, at, room) : life(level, at, hunter, room)) > 0)) {
            LAST.put(hunter.getUUID(), level.getGameTime());
            return;
         }
      }
   }

   /** One hunter speaks for all who keep together: the first of them. */
   static int party(List<ServerPlayer> hunters, ServerPlayer of) {
      int n = 0;
      boolean before = true;
      for (ServerPlayer p : hunters) {
         if (p == of) {
            before = false;
         }
         if (p == of || flat(p, of.getX(), of.getZ()) < ValeRules.TOGETHER) {
            if (before) {
               return 0;
            }
            n++;
         }
      }
      return n;
   }

   /** Lets go of who is far off, keeps out of the quiet places, and leaves once nobody is near. */
   private static void mind(ServerLevel level, Set<Mob> mobs, List<ServerPlayer> hunters) {
      for (var it = mobs.iterator(); it.hasNext();) {
         Mob m = it.next();
         if (m.isRemoved()) {
            it.remove();
         } else if (leaves(m, hunters)) {
            m.discard();
            it.remove();
         } else {
            keepOff(level, m);
         }
      }
   }

   private static boolean leaves(Mob m, List<ServerPlayer> hunters) {
      return m.isAlive() && (hunters.stream().noneMatch(p -> flat(p, m.getX(), m.getZ()) < ValeRules.GONE) || toCamp(m.getX(), m.getZ()) < ValeRules.QUIET_CAMP - 24 || toPlace(m.getX(), m.getZ()) < -ValeRules.QUIET_DEEP);
   }

   private static void keepOff(ServerLevel level, Mob m) {
      LivingEntity target = m.getTarget();
      boolean camp = toCamp(m.getX(), m.getZ()) < ValeRules.QUIET_CAMP - 8, foot = toFoot(m.getX(), m.getZ()) < ValeRules.QUIET_FOOT, place = toPlace(m.getX(), m.getZ()) < 0;
      if (target != null && (camp || foot || place || flat(target, m.getX(), m.getZ()) > ValeRules.LIFE_GIVES_UP)) {
         m.setTarget(null);
         m.getNavigation().stop();
      }
      if (camp || foot || place) {
         Vec3 from = place ? Places.INNER.stream().min(java.util.Comparator.comparingDouble(s -> Math.hypot(m.getX() - s.x, m.getZ() - s.z) - s.reach - s.clearing())).map(s -> new Vec3(s.x, 0, s.z)).get() : foot ? new Vec3(ValleyPaths.FOOT_X, 0, ValleyPaths.FOOT_Z) : Camps.ALL.stream().min(java.util.Comparator.comparingDouble(c -> flat(m, c.x(), c.z()))).map(c -> new Vec3(c.x(), 0, c.z())).get();
         Vec3 away = new Vec3(m.getX() - from.x, 0, m.getZ() - from.z).normalize().scale(16);
         int x = (int) (m.getX() + away.x), z = (int) (m.getZ() + away.z);
         m.getNavigation().moveTo(x + 0.5, Terrain.height(x, z) + 1, z + 0.5, 1.1);
      }
   }

   @SubscribeEvent
   static void onLevelTick(LevelTickEvent.Post event) {
      if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD || level.getGameTime() % 20 != 5 || !WasteHostiles.ours(level)) {
         return;
      }
      List<ServerPlayer> hunters = hunters(level);
      long now = level.getGameTime();
      mind(level, OUT, hunters);
      mind(level, CALMED, hunters);
      if (calm(level)) {
         // the morning after: whoever is left over from the night goes when nobody looks
         OUT.stream().filter(m -> m.isAlive() && m.getTarget() == null && hidden(level, m.getX(), m.getY(), m.getZ())).toList().forEach(Entity::discard);
      }
      for (int i = 0; i < RARE.length; i++) {
         if (RARE[i] != null) {
            if (leaves(RARE[i], hunters)) {
               RARE[i].discard();
            } else {
               keepOff(level, RARE[i]);
            }
            RARE[i] = RARE[i].isRemoved() ? null : RARE[i];
         }
      }
      hunters.forEach(p -> watch(p, now));
      ValeRoads.second(level, hunters);
      if (now % 200 == 5) {
         for (ServerPlayer p : hunters) {
            int party = party(hunters, p);
            if (party > 0) {
               meet(level, p, party);
            }
         }
      }
   }

   // ---- what ours do not do

   private static boolean ours(Entity e) {
      return Vale.proof(e);
   }

   /** An everyday one saved with its chunk goes on; any other comes back whole by its own rule, not from the disk. */
   @SubscribeEvent
   static void onJoin(EntityJoinLevelEvent event) {
      if (event.loadedFromDisk() && !event.getLevel().isClientSide() && ours(event.getEntity())) {
         if (event.getEntity().getTags().contains(LIFE) && event.getEntity() instanceof Mob m) {
            OUT.add(m);
         } else {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   static void onGrief(EntityMobGriefingEvent event) {
      if (event.getEntity() != null && ours(event.getEntity())) {
         event.setCanGrief(false);
      }
   }

   @SubscribeEvent
   static void onDestroy(LivingDestroyBlockEvent event) {
      if (ours(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   static void onDeath(LivingDeathEvent event) {
      if (event.getEntity().level() instanceof ServerLevel level) {
         for (String tag : List.copyOf(event.getEntity().getTags())) {
            if (tag.startsWith(ELITE)) {
               State state = State.of(level);
               state.eliteBack[Integer.parseInt(tag.substring(ELITE.length()))] = level.getGameTime() + ValeRules.ELITE_REST;
               state.setDirty();
            }
         }
      }
   }

   /** After the ending nothing fights in the valley by day, whatever the biomes and other mods list. */
   @SubscribeEvent
   static void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
      if (event.getMobCategory() == MobCategory.MONSTER && event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) {
         BlockPos p = event.getPos();
         if (Math.hypot(p.getX(), p.getZ()) < ValeRules.OUTER && calm(level) && WasteHostiles.ours(level) && country(p.getX(), p.getZ()) >= 0 && p.getY() > Terrain.height(p.getX(), p.getZ()) - 16) {
            List.copyOf(event.getSpawnerDataList()).forEach(event::removeSpawnerData);
         }
      }
   }

   @SubscribeEvent
   static void onStopped(ServerStoppedEvent event) {
      OUT.clear();
      CALMED.clear();
      STOOD.clear();
      Arrays.fill(RARE, null);
      ValeRoads.forget();
   }
}
