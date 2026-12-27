package com.sololeveling;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Sealed gates (RAIDS.md, "Gates", locked 2026-12-17; built beside the timed rifts on the owner's word, 2026-12-18).
 *
 * <p><b>In the world.</b> Gate stones generate with the world: now and then a newly made overworld chunk outside the
 * fog holds one, rarer the higher its rank, and the rank is the land's (owner's quiz 2026-12-18). The stone is built
 * when a hunter first comes near: a cracked standing ring of stone over rubble, the rift turning inside it in the
 * rank's colour. Walking within {@link #ANNOUNCE_RANGE} tells the hunter what it is.
 *
 * <p><b>Entering.</b> Stepping into the ring shows the entrance panel: rank, environment, clear, twist, Lord, level.
 * Yes asks the party (a ready prompt with a countdown) while the gate is built in its own space; those who accept are
 * taken in and the gate seals until the Lord is dead or every hunter inside has fallen. One party per gate, solo
 * allowed, no entry cost. Inside: no ender chests, teleport items, backpacks or buckets, no breaking or placing, Jobs+
 * and Puffish gains paused, mounts and pets left outside.
 *
 * <p><b>The fight</b>, by clear: a purge wakes each room as hunters reach it, and when every room is clear the seal on
 * the Lord's hall breaks; a hunt has the Lord loose from the start, ambushing the party and withdrawing at each phase;
 * a hold has the party defend the rift anchor in the first room against waves, then the Lord comes for it. Twists:
 * darkness, double elites, no natural healing, a time limit, monsters that burst on death.
 *
 * <p><b>The end.</b> A clear revives the fallen, splits the XP, sets down the Lord's chest (each hunter opens their own
 * roll, see {@link GateSpoils}) and asks everyone to leave; all go home together. A wipe rewinds everyone to their
 * entry state, bans the tier until two gates below it are cleared ({@link GateRecord}) and adds to the tally. Either
 * way the gate is gone: its stone goes dark.
 */
public final class SealedGates {
   /**
    * One gate in this many new chunks, by rank E to S (rarer the higher), before SPACING drops those too close to another.
    * 15% more gates stand than with the first numbers, 500 to 1,800 (owner, 2026-12-24: "make sealed gates more common too").
    */
   public static final int[] CHUNK_ODDS = {415, 540, 720, 930, 1190, 1555};
   /** No gate stands closer than this to another. */
   public static final int SPACING = 160;
   /** Nor inside the fog (the Hollow Crown is the pack's own), nor within this much outside it. */
   public static final double CROWN_MARGIN = 200.0;
   public static final double BUILD_RANGE = 96.0;
   public static final double ANNOUNCE_RANGE = 40.0;
   /** The ring's opening: how close to its middle a hunter steps to be asked in. */
   public static final double ENTER_RADIUS = 1.8;
   public static final int PROMPT_GATE = 6; // shares the prompt kinds of Party (1 to 3) and Camps (4)
   public static final int ENTRANCE_TICKS = 20 * 20;
   public static final int ASK_AGAIN = 20 * 8;
   public static final int EXIT_TICKS = 20 * 60 * 5;
   /** Minutes a gate with the time-limit twist gives, by rank. */
   public static final int[] TIME_LIMIT = {0, 15, 15, 17, 19, 21};
   public static final int ANCHOR_MAX = 100;
   public static final int ELITE_LEVELS = 3;
   public static final double ELITE_HEALTH = 2.5;
   public static final int LORD_LEVELS = 6;
   /** Seconds the first wave of a hold in one of the 48 places waits for hunters to reach the anchor. */
   public static final int FIRST_WAVE = 60;
   /** Seconds between a hunting Lord's ambushes. */
   public static final int AMBUSH_SECONDS = 35;
   /** XP a clear pays in all, in levels' worth at the gate's level, split between those inside. */
   public static final double REWARD_LEVELS = 2.0;
   static final ResourceLocation ELITE = ResourceLocation.fromNamespaceAndPath(SoloLeveling.MODID, "gate_elite");
   static final String TAG = "sl_sgate";
   private static final String[] KEPT = {"sgate.", "gate.", "party.", "summon."};

   // states shown to the HUD
   public static final int OPENING = 1;
   public static final int ACTIVE = 2;
   public static final int EXITING = 3;
   // site states
   public static final int PENDING = 0;
   public static final int OPEN = 1;
   public static final int CLEARED = 2;
   public static final int LOST = 3;
   public static final int SKIPPED = 4;

   private SealedGates() {
   }

   // ================================================================ sites in the world

   /** A gate in the world: where it stands, what it rolled, and whether it can still be entered. */
   public static final class Site {
      public final int id;
      public final int x;
      public final int z;
      public int y = Integer.MIN_VALUE;
      public final Rank rank;
      public final int land;
      public final GateRoll.Roll roll;
      public int state;
      transient boolean busy;
      final transient Set<UUID> told = new HashSet<>();
      final transient Map<UUID, Long> asked = new HashMap<>();

      Site(int id, int x, int z, Rank rank, int land, GateRoll.Roll roll, int state) {
         this.id = id;
         this.x = x;
         this.z = z;
         this.rank = rank;
         this.land = land;
         this.roll = roll;
         this.state = state;
      }

      /** The middle of the ring's opening. */
      public Vec3 centre() {
         return new Vec3(this.x + 0.5, this.y + 3.0, this.z + 0.5);
      }

      CompoundTag save() {
         CompoundTag tag = new CompoundTag();
         tag.putInt("id", this.id);
         tag.putInt("x", this.x);
         tag.putInt("y", this.y);
         tag.putInt("z", this.z);
         tag.putInt("rank", this.rank.ordinal());
         tag.putInt("land", this.land);
         tag.putInt("roll", this.roll.pack());
         tag.putInt("state", this.state);
         return tag;
      }

      static Site load(CompoundTag tag) {
         Site site = new Site(tag.getInt("id"), tag.getInt("x"), tag.getInt("z"), Rank.values()[Math.clamp(tag.getInt("rank"), 0, Rank.values().length - 1)],
            tag.getInt("land"), GateRoll.Roll.unpack(tag.getInt("roll")), tag.getInt("state"));
         site.y = tag.getInt("y");
         return site;
      }
   }

   static final class Store extends SavedData {
      static final SavedData.Factory<Store> TYPE = new SavedData.Factory<>(Store::new, (tag, registries) -> load(tag));
      final Map<Integer, Site> sites = new LinkedHashMap<>();
      int nextId = 1;
      int nextSlot = 1;

      static Store load(CompoundTag tag) {
         Store store = new Store();
         store.nextId = Math.max(1, tag.getInt("next"));
         store.nextSlot = Math.max(1, tag.getInt("slot"));
         for (Tag t : tag.getList("sites", Tag.TAG_COMPOUND)) {
            Site site = Site.load((CompoundTag)t);
            store.sites.put(site.id, site);
         }
         return store;
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         tag.putInt("next", this.nextId);
         tag.putInt("slot", this.nextSlot);
         ListTag list = new ListTag();
         for (Site site : this.sites.values()) {
            list.add(site.save());
         }
         tag.put("sites", list);
         return tag;
      }
   }

   static Store store(MinecraftServer server) {
      return server.overworld().getDataStorage().computeIfAbsent(Store.TYPE, "solo_leveling_sealed_gates");
   }

   public static Site site(MinecraftServer server, int id) {
      return store(server).sites.get(id);
   }

   public static List<Site> sites(MinecraftServer server) {
      return List.copyOf(store(server).sites.values());
   }

   /** The rank of a gate standing this far from the centre: the land's. */
   public static Rank rankAt(double distance) {
      return Rank.of(Rings.zoneLevel(distance));
   }

   /** True when a new chunk here, by its fixed roll, holds a gate. */
   public static boolean holdsGate(long worldSeed, int chunkX, int chunkZ) {
      double distance = Math.hypot(chunkX * 16 + 8, chunkZ * 16 + 8);
      if (distance < Rings.FOG_RADIUS + CROWN_MARGIN) {
         return false;
      }
      Rank rank = rankAt(distance);
      return GateSpace.hash(worldSeed ^ 0x5E41ED6A7E5L, chunkX, 0, chunkZ) < 1.0 / CHUNK_ODDS[rank.ordinal()];
   }

   private static final ConcurrentLinkedQueue<long[]> NEW_CHUNKS = new ConcurrentLinkedQueue<>();

   @SubscribeEvent
   public static void onChunk(ChunkEvent.Load event) {
      if (event.isNewChunk() && event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD) {
         NEW_CHUNKS.add(new long[]{event.getChunk().getPos().x, event.getChunk().getPos().z});
      }
   }

   /** Records a gate in a new chunk if it holds one and none stands near. */
   private static void consider(ServerLevel level, int chunkX, int chunkZ) {
      if (!holdsGate(level.getSeed(), chunkX, chunkZ)) {
         return;
      }
      int x = chunkX * 16 + 8;
      int z = chunkZ * 16 + 8;
      Store store = store(level.getServer());
      for (Site other : store.sites.values()) {
         if (Math.abs(other.x - x) < SPACING && Math.abs(other.z - z) < SPACING) {
            return;
         }
      }
      double distance = Math.hypot(x, z);
      int land = Rings.zoneLevel(distance);
      Rank rank = rankAt(distance);
      RandomSource random = RandomSource.create(level.getSeed() ^ chunkX * 341873128712L ^ chunkZ * 132897987541L);
      add(store, x, z, rank, land, GateRoll.roll(rank, random).in(GateRoll.world(rank, near(store, x, z, rank), random), random.nextInt(2)));
   }

   /** The places of the gates of this rank, the nearest first. */
   private static List<Integer> near(Store store, int x, int z, Rank rank) {
      return store.sites.values().stream().filter(s -> s.rank == rank && s.roll.world() > 0).sorted(java.util.Comparator.comparingDouble(s -> Math.hypot(s.x - x, s.z - z)))
         .map(s -> s.roll.world()).toList();
   }

   static Site add(Store store, int x, int z, Rank rank, int land, GateRoll.Roll roll) {
      Site site = new Site(store.nextId++, x, z, rank, land, roll, PENDING);
      store.sites.put(site.id, site);
      store.setDirty();
      return site;
   }

   /** Puts a gate here now, built and open (the command and the tests). */
   public static Site placeAt(ServerLevel level, BlockPos at, Rank rank, GateRoll.Roll roll) {
      if (at.getY() <= level.getMinBuildHeight() + 1) {
         // the height was read from a chunk not loaded yet: load it and read the ground again
         level.getChunk(at.getX() >> 4, at.getZ() >> 4);
         at = at.atY(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()));
      }
      Store store = store(level.getServer());
      // the land's level, kept inside the rank asked for
      int top = rank.ordinal() + 1 < Rank.values().length ? Rank.values()[rank.ordinal() + 1].level - 1 : Mobs.MAX_LEVEL;
      int land = Math.clamp(Rings.zoneLevel(Math.hypot(at.getX(), at.getZ())), rank.level, top);
      Site site = add(store, at.getX(), at.getZ(), rank, land, roll);
      site.y = at.getY();
      raise(level, site);
      return site;
   }

   // ---------------------------------------------------------------- the stone

   private static Block accent(GateRoll.Environment env, double pick) {
      return switch (env) {
         case BARROW -> pick < 0.5 ? Blocks.MOSSY_STONE_BRICKS : Blocks.CRACKED_STONE_BRICKS;
         case FORGE_DEEP -> pick < 0.6 ? Blocks.BLACKSTONE : pick < 0.85 ? Blocks.GILDED_BLACKSTONE : Blocks.MAGMA_BLOCK;
         case FROZEN_REACH -> pick < 0.6 ? Blocks.PACKED_ICE : Blocks.BLUE_ICE;
         case HIVE -> pick < 0.5 ? Blocks.HONEYCOMB_BLOCK : Blocks.MUD_BRICKS;
      };
   }

   /** Finds the ground for a pending gate and builds its stone. False if it could not stand there. */
   static boolean build(ServerLevel level, Site site) {
      for (int[] step : new int[][]{{0, 0}, {8, 0}, {-8, 0}, {0, 8}, {0, -8}, {12, 12}, {-12, -12}}) {
         int x = site.x + step[0];
         int z = site.z + step[1];
         int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
         BlockState ground = level.getBlockState(new BlockPos(x, y - 1, z));
         if (ground.getFluidState().isEmpty() && y > level.getMinBuildHeight() + 8) {
            if (step[0] != 0 || step[1] != 0) {
               // the stone moved off the water: keep the site where it now stands
               Store store = store(level.getServer());
               store.sites.remove(site.id);
               Site moved = new Site(site.id, x, z, site.rank, site.land, site.roll, site.state);
               store.sites.put(moved.id, moved);
               site = moved;
            }
            site.y = y;
            raise(level, site);
            store(level.getServer()).setDirty();
            return true;
         }
      }
      site.state = SKIPPED;
      store(level.getServer()).setDirty();
      return false;
   }

   /** The gate stone: rubble, a cracked standing ring facing east and west, two broken obelisks, shards of crystal. */
   static void raise(ServerLevel level, Site site) {
      if (site.roll.plan() != null) {
         GateStone.raise(level, site, site.roll.plan());
         site.state = OPEN;
         return;
      }
      int x = site.x;
      int y = site.y;
      int z = site.z;
      long seed = site.id * 7919L;
      GateRoll.Environment env = site.roll.environment();
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int dx = -6; dx <= 6; dx++) {
         for (int dz = -6; dz <= 6; dz++) {
            double d = Math.hypot(dx, dz);
            double h = GateSpace.hash(seed, dx, 0, dz);
            if (d > 6.2 || d > 4.5 && h < 0.45) {
               continue;
            }
            Block block = d < 1.8 ? Blocks.CRYING_OBSIDIAN : h < 0.3 ? accent(env, GateSpace.hash(seed, dx, 1, dz)) : h < 0.55 ? Blocks.COBBLED_DEEPSLATE
               : h < 0.75 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS : h < 0.88 ? Blocks.GRAVEL : Blocks.POLISHED_BLACKSTONE_BRICKS;
            level.setBlock(pos.set(x + dx, y - 1, z + dz), block.defaultBlockState(), 2);
            for (int up = 0; up <= 6; up++) {
               if (!level.getBlockState(pos.set(x + dx, y + up, z + dz)).isAir()) {
                  level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
               }
            }
            if (d > 2.5 && h > 0.93) {
               level.setBlock(pos.set(x + dx, y, z + dz), Blocks.AMETHYST_CLUSTER.defaultBlockState(), 2);
            } else if (d > 3.0 && h > 0.86) {
               level.setBlock(pos.set(x + dx, y, z + dz), accent(env, h).defaultBlockState(), 2);
            }
         }
      }
      // the ring: two blocks deep, upright in the x plane, its opening 5 across
      for (int k = 0; k < 28; k++) {
         double a = Math.PI * 2.0 * k / 28.0;
         int ry = y + 3 + (int)Math.round(Math.sin(a) * 3.4);
         int rz = z + (int)Math.round(Math.cos(a) * 3.4);
         if (ry < y) {
            continue;
         }
         for (int depth = 0; depth <= 1; depth++) {
            double h = GateSpace.hash(seed, k, depth, 9);
            Block block = k % 7 == 0 ? Blocks.CRYING_OBSIDIAN : h < 0.4 ? Blocks.POLISHED_BLACKSTONE_BRICKS : h < 0.65 ? Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS
               : h < 0.85 ? accent(env, h) : Blocks.CHISELED_POLISHED_BLACKSTONE;
            level.setBlock(pos.set(x + depth, ry, rz), block.defaultBlockState(), 2);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         int ox = x + 1;
         int oz = z + side * 6;
         int height = 3 + (int)(GateSpace.hash(seed, side, 3, 3) * 3);
         for (int dy = 0; dy < height; dy++) {
            level.setBlock(pos.set(ox, y + dy, oz), (dy == height - 1 ? Blocks.CHISELED_POLISHED_BLACKSTONE : accent(env, GateSpace.hash(seed, side, dy, 4))).defaultBlockState(), 2);
         }
      }
      site.state = OPEN;
   }

   /** A gate cleared or lost: the crying obsidian goes dull, the ring breaks, and the rift is gone. */
   static void darken(ServerLevel level, Site site) {
      if (site.y == Integer.MIN_VALUE || !level.isLoaded(new BlockPos(site.x, site.y, site.z))) {
         return;
      }
      if (site.roll.plan() != null) {
         GateStone.darken(level, site);
         return;
      }
      BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
      for (int dx = -6; dx <= 6; dx++) {
         for (int dz = -6; dz <= 6; dz++) {
            for (int dy = -1; dy <= 7; dy++) {
               BlockState state = level.getBlockState(pos.set(site.x + dx, site.y + dy, site.z + dz));
               if (state.is(Blocks.CRYING_OBSIDIAN)) {
                  level.setBlock(pos, Blocks.OBSIDIAN.defaultBlockState(), 3);
               } else if (state.is(Blocks.AMETHYST_CLUSTER)) {
                  level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
               } else if (dy >= 5 && Math.abs(dx) <= 1 && GateSpace.hash(site.id, dx, dy, dz) < 0.6 && !state.isAir()) {
                  level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
               }
            }
         }
      }
      level.sendParticles(ParticleTypes.LARGE_SMOKE, site.x + 0.5, site.y + 3.0, site.z + 0.5, 40, 1.0, 1.5, 1.0, 0.02);
   }

   /** The rift in the ring, turning in the rank's colour (red for a red gate). */
   private static void draw(ServerLevel level, Site site, long now) {
      if (site.roll.plan() != null) {
         GateStone.draw(level, site, site.roll.plan(), now);
         return;
      }
      Vec3 c = site.centre();
      int color = (site.roll.red() ? 0xFFFF3030 : site.rank.color) & 0xFFFFFF;
      DustParticleOptions dust = new DustParticleOptions(Vec3.fromRGB24(color).toVector3f(), 1.3F);
      DustParticleOptions tint = new DustParticleOptions(Vec3.fromRGB24(site.roll.environment().color & 0xFFFFFF).toVector3f(), 1.0F);
      double spin = now * 0.09;
      for (int i = 0; i < 16; i++) {
         double a = spin + Math.PI * 2.0 * i / 16.0;
         double r = 1.2 + 1.0 * ((i & 1) == 0 ? 1.0 : 0.6);
         level.sendParticles(i % 4 == 0 ? tint : dust, c.x + 0.5, c.y + Math.sin(a) * r, c.z + Math.cos(a) * r, 1, 0, 0, 0, 0);
      }
      level.sendParticles(ParticleTypes.REVERSE_PORTAL, c.x + 0.5, c.y, c.z, 8, 0.1, 1.0, 1.0, 0.01);
      if (now % 100L == 0L) {
         level.playSound(null, c.x, c.y, c.z, SoundEvents.PORTAL_AMBIENT, SoundSource.HOSTILE, 0.4F, site.roll.red() ? 0.5F : 0.75F);
      }
   }

   // ================================================================ runs

   private static final class Hunter {
      final UUID id;
      final CompoundTag snap;
      final GameType prior;
      boolean fallen;
      boolean agreed;
      /** The exit question on the hunter's screen, taken back when the gate ends. */
      int prompt;
      boolean wiped;
      long share;
      ListTag deathInv;
      int deathXpLevel;
      float deathXpProgress;
      int deathXpTotal;

      Hunter(UUID id, CompoundTag snap, GameType prior) {
         this.id = id;
         this.snap = snap;
         this.prior = prior;
      }
   }

   private static final class RoomState {
      final GateSpace.Room room;
      final List<Mob> mobs = new ArrayList<>();
      boolean woken;
      boolean cleared;

      RoomState(GateSpace.Room room) {
         this.room = room;
      }
   }

   private record Burst(Vec3 at, int tick) {
   }

   /** One party's time in one gate. */
   static final class Run {
      final Site site;
      final int slot;
      final ServerLevel level;
      final GateSpace.Work work;
      final UUID finder;
      final Map<UUID, Hunter> hunters = new LinkedHashMap<>();
      final List<UUID> asked = new ArrayList<>();
      final Map<UUID, Boolean> answers = new HashMap<>();
      final List<RoomState> rooms = new ArrayList<>();
      final List<Mob> mobs = new ArrayList<>();
      final List<Burst> bursts = new ArrayList<>();
      final Map<UUID, SimpleContainer> chests = new HashMap<>();
      Party.Group group;
      int state = OPENING;
      long promptUntil;
      long until;
      long exitUntil;
      int tick;
      boolean sealOpen;
      GateLords.Brain lord;
      boolean lordDead;
      ServerBossEvent bar;
      int anchor = ANCHOR_MAX;
      int wave;
      int waves;
      int wavePause;
      int nextAmbush;
      int published = -1;
      /** One of the 48 places: its fight. Null in the four environments. */
      GateStage stage;
      /** Its groups that are down, a bit for each. */
      int down;
      /** Ticks since its Lord fell: the place is ending. -1 before. */
      int ending = -1;

      /** What stands before the Lord, and how much of that is clear. */
      int parts() {
         return this.stage != null ? this.stage.gate.areas() : this.layout().rooms.size();
      }

      int partsDone() {
         return this.stage != null ? Integer.bitCount(this.down) : (int)this.rooms.stream().filter(r -> r.cleared).count();
      }

      Run(Site site, int slot, ServerLevel level, GateSpace.Work work, UUID finder) {
         this.site = site;
         this.slot = slot;
         this.level = level;
         this.work = work;
         this.finder = finder;
      }

      GateSpace.Layout layout() {
         return this.work.layout();
      }

      Rank rank() {
         return this.site.rank;
      }

      GateRoll.Roll roll() {
         return this.site.roll;
      }

      int mobLevel() {
         return Math.max(this.site.land, this.site.rank.level);
      }
   }

   private static final List<Run> RUNS = new ArrayList<>();
   /** Hunters whose gate ended while they were offline; settled when they log back in. */
   private static final Map<UUID, Hunter> SETTLE = new HashMap<>();
   private static final Map<UUID, ServerPlayer> REFS = new HashMap<>();
   private static boolean windup;

   /** Set while a Lord's warned attack lands: those hits are not held to the cap. */
   static void windup(boolean on) {
      windup = on;
   }

   private static Run inRun(UUID id) {
      for (Run run : RUNS) {
         if (run.hunters.containsKey(id)) {
            return run;
         }
      }
      return null;
   }

   private static Run runOf(Site site) {
      for (Run run : RUNS) {
         if (run.site == site) {
            return run;
         }
      }
      return null;
   }

   /** True while the hunter is inside a sealed gate. */
   public static boolean inside(ServerPlayer player) {
      return inRun(player.getUUID()) != null;
   }

   private static ServerPlayer online(MinecraftServer server, UUID id) {
      ServerPlayer known = REFS.get(id);
      if (known != null && !known.hasDisconnected() && !known.isRemoved()) {
         return known;
      }
      ServerPlayer found = server.getPlayerList().getPlayer(id);
      return found;
   }

   private static void track(ServerPlayer player) {
      REFS.put(player.getUUID(), player);
   }

   private static List<ServerPlayer> living(Run run) {
      List<ServerPlayer> out = new ArrayList<>();
      for (Hunter hunter : run.hunters.values()) {
         ServerPlayer p = online(run.level.getServer(), hunter.id);
         if (p != null && p.isAlive() && !hunter.fallen && !p.isSpectator() && p.level() == run.level) {
            out.add(p);
         }
      }
      return out;
   }

   /** Everyone of the party in the gate, the fallen too. */
   private static List<ServerPlayer> within(Run run) {
      List<ServerPlayer> out = new ArrayList<>();
      for (Hunter hunter : run.hunters.values()) {
         ServerPlayer p = online(run.level.getServer(), hunter.id);
         if (p != null && p.level() == run.level) {
            out.add(p);
         }
      }
      return out;
   }

   // ---------------------------------------------------------------- the entrance

   /** The entrance panel's second number: rank, roll and land level packed. */
   public static int packInfo(Site site) {
      return site.rank.ordinal() | site.roll.pack() << 3 | Math.clamp(site.land, 0, 1023) << 3 + GateRoll.Roll.BITS;
   }

   public static Rank packedRank(int b) {
      return Rank.values()[Math.clamp(b & 7, 0, Rank.values().length - 1)];
   }

   public static GateRoll.Roll packedRoll(int b) {
      return GateRoll.Roll.unpack(b >> 3 & (1 << GateRoll.Roll.BITS) - 1);
   }

   public static int packedLand(int b) {
      return b >> 3 + GateRoll.Roll.BITS & 1023;
   }

   /** The hunter stands in the ring: the System shows the gate and asks. */
   public static void ask(ServerPlayer player, Site site) {
      long now = player.serverLevel().getGameTime();
      if (site.state != OPEN || site.busy) {
         return;
      }
      Long last = site.asked.get(player.getUUID());
      if (last != null && now - last < ENTRANCE_TICKS + ASK_AGAIN) {
         return;
      }
      site.asked.put(player.getUUID(), now);
      if (GateRecord.banned(Sys.data(player), site.rank)) {
         player.sendSystemMessage(Component.translatable("sgate.solo_leveling.banned", site.rank.name(), GateRecord.CLEARS_TO_LIFT,
            Rank.values()[Math.max(0, site.rank.ordinal() - 1)].name()).withColor(0xFF5555));
         return;
      }
      Party.prompt(player, PROMPT_GATE, Party.GATE, site.id, packInfo(site), ENTRANCE_TICKS, site.roll.environment().key, (who, yes) -> {
         if (Boolean.TRUE.equals(yes) && who != null && !site.busy) {
            // a member asks the party's leader first; a refused request leaves the gate as it was
            Party.approve(who, Party.GATE, site.rank.ordinal(), "", () -> site.state == OPEN && !site.busy && inRun(who.getUUID()) == null && who.isAlive(),
               by -> open(who, site, by == null ? null : by.getUUID()));
         }
      });
   }

   /** The finder said yes: the gate is built while the party is asked; then those who accept go in. */
   public static boolean open(ServerPlayer finder, Site site) {
      return open(finder, site, null);
   }

   /** As above; {@code agreed} is the leader who approved it: they count as ready. */
   private static boolean open(ServerPlayer finder, Site site, UUID agreed) {
      MinecraftServer server = finder.getServer();
      ServerLevel space = GateSpace.level(server);
      if (site.state != OPEN || site.busy || inRun(finder.getUUID()) != null || space == null || GateRecord.banned(Sys.data(finder), site.rank)) {
         if (space == null) {
            finder.sendSystemMessage(Component.translatable("sgate.solo_leveling.closed").withColor(0xFF5555));
         }
         return false;
      }
      Store store = store(server);
      int slot = store.nextSlot++;
      store.setDirty();
      long seed = site.id * 0x9E3779B97F4A7C15L ^ slot * 0xC2B2AE3D27D4EB4FL;
      GateSpace.Work work = GateSpace.plan(space, slot, site.roll, site.rank, seed);
      Run run = new Run(site, slot, space, work, finder.getUUID());
      site.busy = true;
      RUNS.add(run);
      track(finder);
      run.group = Party.of(finder);
      if (run.group != null) {
         for (ServerPlayer member : Party.online(run.group)) {
            if (member == finder || Party.spectating(member) || inRun(member.getUUID()) != null || GateRecord.banned(Sys.data(member), site.rank)) {
               continue;
            }
            if (Party.inCrown(member.level(), member.getX(), member.getZ()) != Party.inCrown(finder.level(), finder.getX(), finder.getZ())) {
               continue;
            }
            track(member);
            run.asked.add(member.getUUID());
         }
      }
      long now = finder.serverLevel().getGameTime();
      run.promptUntil = now + (run.asked.isEmpty() ? 0 : Party.READY_TICKS);
      String who = finder.getGameProfile().getName();
      for (UUID id : run.asked) {
         ServerPlayer member = online(server, id);
         if (member != null && id.equals(agreed)) {
            track(member);
            run.answers.put(id, true);
         } else if (member != null) {
            track(member);
            Party.prompt(member, Party.PROMPT_READY, Party.GATE, 0, site.rank.ordinal(), Party.READY_TICKS, who, (p, yes) -> {
               if (RUNS.contains(run) && run.state == OPENING) {
                  run.answers.put(id, Boolean.TRUE.equals(yes));
               }
            });
         }
      }
      if (!run.asked.isEmpty()) {
         finder.sendSystemMessage(Component.translatable("sgate.solo_leveling.asked", run.asked.size()).withColor(site.rank.color & 0xFFFFFF));
      }
      publish(run, finder, OPENING);
      finder.serverLevel().playSound(null, site.x, site.y, site.z, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 0.7F, 0.7F);
      return true;
   }

   /** The gate stands and the answers are in: the finder and whoever accepted are taken in, and it seals. */
   private static void enter(Run run) {
      MinecraftServer server = run.level.getServer();
      List<UUID> accepted = new ArrayList<>();
      accepted.add(run.finder);
      for (UUID id : run.asked) {
         if (Boolean.TRUE.equals(run.answers.get(id))) {
            accepted.add(id);
         }
      }
      run.state = ACTIVE;
      if (run.group != null) {
         Party.engage(run.group);
      }
      GateSpace.Layout layout = run.layout();
      int index = 0;
      for (UUID id : accepted) {
         ServerPlayer player = online(server, id);
         if (player == null || !player.isAlive()) {
            continue;
         }
         Hunter hunter = new Hunter(id, snapshot(player), player.gameMode.getGameModeForPlayer());
         run.hunters.put(id, hunter);
         track(player);
         PlayerData data = Sys.data(player);
         data.extra.put("sgate.snap", hunter.snap);
         data.num("sgate.in", 1);
         player.stopRiding();
         int side = index % 2 == 0 ? index : -index;
         boolean north = run.roll().plan() != null;
         // the 48 places are entered from the south, the four environments from the west
         side = north ? Math.clamp(side, -3, 3) : side;
         Party.accept(player, run.level, layout.entry.getX() + 0.5 + (north ? side : 0), layout.entry.getY(), layout.entry.getZ() + 0.5 + (north ? 0 : side));
         player.setYRot(north ? 180.0F : -90.0F);
         if (player.connection != null && player.level() == run.level) {
            // told to the hunter's own game too, or they arrive with their face to the wall behind them
            player.connection.teleport(player.getX(), player.getY(), player.getZ(), player.getYRot(), 0.0F);
         }
         player.sendSystemMessage(Component.translatable("sgate.solo_leveling.entered", run.rank().name(),
            run.roll().place(),
            Component.translatable("sgate.solo_leveling.clear." + run.roll().clear().name().toLowerCase(java.util.Locale.ROOT)))
            .withColor(run.rank().color & 0xFFFFFF));
         index++;
      }
      if (run.hunters.isEmpty()) {
         end(run, false);
         return;
      }
      for (GateSpace.Room room : layout.rooms) {
         run.rooms.add(new RoomState(room));
      }
      if (run.work instanceof GateLaying laid) {
         run.stage = new GateStage(run.level, laid.plan, laid.middle, run.mobs, () -> living(run), () -> within(run), run.roll(), run.hunters.size(), mob -> settle(run, mob));
         within(run).forEach(run.stage::tell);
         laid.plan.begin(run.stage);
      }
      if (run.roll().twist() == GateRoll.Twist.TIME_LIMIT) {
         run.until = run.level.getGameTime() + 20L * 60L * TIME_LIMIT[run.rank().ordinal()];
      }
      GateRoll.Clear clear = run.roll().clear();
      if (clear == GateRoll.Clear.HUNT) {
         raiseLord(run, layout.lordSpot);
         run.nextAmbush = run.tick + 20 * 20;
      } else if (clear == GateRoll.Clear.HOLD) {
         run.waves = 3 + (run.rank().ordinal() + 1) / 2 + (run.roll().red() ? 1 : 0);
         run.wavePause = 20 * 8;
         for (ServerPlayer p : living(run)) {
            Sys.overlay(p, Component.translatable("sgate.solo_leveling.hold.start").withColor(0xFFFFD866));
         }
      }
      run.level.playSound(null, layout.entry, SoundEvents.END_PORTAL_SPAWN, SoundSource.HOSTILE, 1.0F, 0.6F);
      publishAll(run);
   }

   // ---------------------------------------------------------------- snapshot and rewind

   private static boolean kept(String key) {
      for (String prefix : KEPT) {
         if (key.startsWith(prefix)) {
            return true;
         }
      }
      return false;
   }

   /** Everything a wipe puts back: inventory, vanilla XP, System level, XP, points, stats, mana and the rest of the data. */
   static CompoundTag snapshot(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      CompoundTag tag = new CompoundTag();
      ListTag inventory = new ListTag();
      player.getInventory().save(inventory);
      tag.put("inv", inventory);
      tag.putInt("xpl", player.experienceLevel);
      tag.putFloat("xpp", player.experienceProgress);
      tag.putInt("xpt", player.totalExperience);
      tag.putInt("lvl", data.level);
      tag.putLong("xp", data.xp);
      tag.putInt("points", data.points);
      tag.putFloat("mana", data.mana);
      tag.putIntArray("stats", data.stats.clone());
      CompoundTag extra = new CompoundTag();
      for (String key : data.extra.getAllKeys()) {
         if (!kept(key)) {
            extra.put(key, data.extra.get(key).copy());
         }
      }
      tag.put("extra", extra);
      return tag;
   }

   /** Puts a snapshot back. Gate, party and summon records are kept as they are now. */
   static void restore(ServerPlayer player, CompoundTag tag) {
      PlayerData data = Sys.data(player);
      player.getInventory().clearContent();
      player.getInventory().load(tag.getList("inv", Tag.TAG_COMPOUND));
      player.experienceLevel = tag.getInt("xpl");
      player.experienceProgress = tag.getFloat("xpp");
      player.totalExperience = tag.getInt("xpt");
      data.level = tag.getInt("lvl");
      data.xp = tag.getLong("xp");
      data.points = tag.getInt("points");
      data.mana = tag.getFloat("mana");
      int[] stats = tag.getIntArray("stats");
      if (stats.length == data.stats.length) {
         System.arraycopy(stats, 0, data.stats, 0, stats.length);
      }
      for (String key : new ArrayList<>(data.extra.getAllKeys())) {
         if (!kept(key)) {
            data.extra.remove(key);
         }
      }
      CompoundTag extra = tag.getCompound("extra");
      for (String key : extra.getAllKeys()) {
         data.extra.put(key, extra.get(key).copy());
      }
      player.syncData(SoloLeveling.DATA);
   }

   private static void revive(ServerPlayer player, Hunter hunter) {
      if (player.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
         player.setGameMode(hunter.prior == GameType.SPECTATOR ? GameType.SURVIVAL : hunter.prior);
      }
      player.setHealth(player.getMaxHealth());
      hunter.fallen = false;
   }

   /** Out of the gate after a clear: home to where they accepted, with their share. */
   private static void returnHome(ServerPlayer player, Hunter hunter) {
      player.setGameMode(hunter.prior == GameType.SPECTATOR ? GameType.SURVIVAL : hunter.prior);
      Party.sendBack(player);
      PlayerData data = Sys.data(player);
      data.extra.remove("sgate.snap");
      data.num("sgate.in", 0);
      if (hunter.share > 0L) {
         Sys.addXp(player, hunter.share);
         hunter.share = 0L;
      }
      unpublish(player);
      PuffishLink.sync(player);
   }

   /** A wipe, applied to one hunter: rewound, banned from the tier, one more on the tally, home. */
   private static void applyWipe(ServerPlayer player, Hunter hunter, Rank rank) {
      restore(player, hunter.snap);
      PlayerData data = Sys.data(player);
      GateRecord.tally(data);
      GateRecord.ban(data, rank);
      player.setGameMode(hunter.prior == GameType.SPECTATOR ? GameType.SURVIVAL : hunter.prior);
      player.setHealth(player.getMaxHealth());
      player.clearFire();
      player.setTicksFrozen(0);
      Party.sendBack(player);
      data.extra.remove("sgate.snap");
      data.num("sgate.in", 0);
      unpublish(player);
      PuffishLink.sync(player);
      player.sendSystemMessage(Component.translatable(rank == Rank.E ? "sgate.solo_leveling.wiped.e" : "sgate.solo_leveling.wiped", rank.name(), GateRecord.fails(data),
         Rank.values()[Math.max(0, rank.ordinal() - 1)].name()).withColor(0xFF5555));
   }

   // ---------------------------------------------------------------- creatures

   private static Mob spawn(Run run, EntityType<?> type, BlockPos at, int level) {
      ServerLevel world = run.level;
      if (!(type.create(world) instanceof Mob mob)) {
         return null;
      }
      mob.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, world.getRandom().nextFloat() * 360.0F, 0.0F);
      mob.finalizeSpawn(world, world.getCurrentDifficultyAt(at), MobSpawnType.EVENT, null);
      prepare(run, mob, level);
      world.addFreshEntity(mob);
      Mobs.setLevel(mob, level);
      world.sendParticles(ParticleTypes.REVERSE_PORTAL, mob.getX(), mob.getY() + 1.0, mob.getZ(), 20, 0.3, 0.6, 0.3, 0.05);
      return mob;
   }

   /** A creature whose spot is taken by a stall or a branch begins in the nearest free air, three blocks away at most; one that flies, six. */
   private static void clear(ServerLevel level, Mob mob) {
      if (mob.noPhysics || level.noBlockCollision(mob, mob.getBoundingBox().deflate(0.05))) {
         return;
      }
      for (int r = 1; r <= (mob.isNoGravity() ? 6 : 3); r++) {
         for (int up = 0; up <= (mob.isNoGravity() ? 5 : 1); up++) {
            for (int k = 0; k < 8; k++) {
               double x = Math.round(Math.cos(k * Math.PI / 4.0) * r), z = Math.round(Math.sin(k * Math.PI / 4.0) * r);
               var box = mob.getBoundingBox().move(x, up, z);
               if (level.noBlockCollision(mob, box.deflate(0.05)) && (mob.isNoGravity() || !level.noBlockCollision(mob, box.move(0.0, -1.0, 0.0)))) {
                  mob.setPos(mob.getX() + x, mob.getY() + up, mob.getZ() + z);
                  return;
               }
            }
         }
      }
   }

   /** A creature one of the 48 places puts down: the gate's level, the Lord a little over it. */
   private static void settle(Run run, Mob mob) {
      int level = run.mobLevel() + (mob == run.stage.lord ? LORD_LEVELS : 0);
      mob.finalizeSpawn(run.level, run.level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
      prepare(run, mob, level);
      if (mob != run.stage.lord) {
         clear(run.level, mob);
      }
      run.level.addFreshEntity(mob);
      Mobs.setLevel(mob, level);
      GateLords.limit(mob, run.rank());
   }

   /** What every gate creature has: the gate's tag, no drops of gear, a long reach for hunters, fire resistance in the forge. */
   private static void prepare(Run run, Mob mob, int level) {
      mob.getPersistentData().putBoolean(TAG, true);
      mob.getPersistentData().putInt(TAG + ".run", run.slot);
      mob.setPersistenceRequired();
      for (EquipmentSlot slot : EquipmentSlot.values()) {
         mob.setDropChance(slot, 0.0F);
      }
      AttributeInstance follow = mob.getAttribute(Attributes.FOLLOW_RANGE);
      if (follow != null) {
         follow.setBaseValue(Math.max(follow.getBaseValue(), 48.0));
      }
      if (run.roll().environment() == GateRoll.Environment.FORGE_DEEP) {
         mob.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, MobEffectInstance.INFINITE_DURATION, 0, false, false));
      }
      if (mob instanceof net.minecraft.world.entity.monster.piglin.AbstractPiglin piglin) {
         piglin.setImmuneToZombification(true);
      }
   }

   private static void elite(Run run, Mob mob) {
      AttributeInstance health = mob.getAttribute(Attributes.MAX_HEALTH);
      if (health != null) {
         health.removeModifier(ELITE);
         health.addPermanentModifier(new AttributeModifier(ELITE, ELITE_HEALTH - 1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
      }
      mob.setHealth(mob.getMaxHealth());
      Affixes.apply(mob, Affixes.pick(1, run.level.getRandom()));
      mob.setCustomName(Component.translatable("sgate.solo_leveling.elite", mob.getType().getDescription()).withColor(0xFFFFD866));
      mob.setCustomNameVisible(true);
   }

   /** Creatures in a room: by rank, fewer in a hunt; elites from C (doubled by the twist, two at least). */
   public static int roomSize(Rank rank, GateRoll.Clear clear) {
      int size = 3 + rank.ordinal();
      return clear == GateRoll.Clear.HUNT ? Math.max(2, size / 2 + 1) : size;
   }

   public static int elites(Rank rank, GateRoll.Twist twist) {
      int base = rank.ordinal() >= Rank.C.ordinal() ? 1 : 0;
      return twist == GateRoll.Twist.DOUBLE_ELITES ? Math.max(2, base * 2) : base;
   }

   /** A hunter has reached the room: its creatures rise. */
   private static void wake(Run run, RoomState room, int index) {
      room.woken = true;
      GateRoll.Environment env = run.roll().environment();
      RandomSource random = run.level.getRandom();
      int size = roomSize(run.rank(), run.roll().clear());
      int elites = elites(run.rank(), run.roll().twist());
      List<BlockPos> spawns = room.room.spawns();
      for (int i = 0; i < size + elites; i++) {
         boolean elite = i >= size;
         EntityType<? extends Mob> type = elite ? env.elites.get(random.nextInt(env.elites.size())) : env.pool.get(random.nextInt(env.pool.size()));
         Mob mob = spawn(run, type, spawns.get(i % spawns.size()), run.mobLevel() + index + (elite ? ELITE_LEVELS : 0));
         if (mob != null) {
            if (elite) {
               elite(run, mob);
            }
            room.mobs.add(mob);
            run.mobs.add(mob);
         }
      }
      run.level.playSound(null, room.room.centre(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 6.0F, 0.9F + 0.1F * index);
      publishAll(run);
   }

   /** The Lord of one of the 48 places. */
   private static void raiseLord(Run run) {
      GatePlan plan = run.stage.gate;
      plan.lord(run.stage);
      Mob mob = run.stage.lord;
      if (mob == null) {
         GateSpace.log("The gate {} has no Lord in this game: it is cleared without one", plan.id);
         run.lordDead = true;
         return;
      }
      mob.getPersistentData().putBoolean(GateLords.TAG, true);
      run.lord = new GateLords.Brain(mob, GateLords.Lord.of(run.roll().environment()), plan.phases(run.roll().red()), run.mobLevel() + LORD_LEVELS);
      if (!(mob instanceof GateLord)) {
         // a boss of the pack: the System's bar stands for its own
         run.bar = new ServerBossEvent(plan.lordTitle().copy().withColor(plan.color & 0xFFFFFF), BossEvent.BossBarColor.WHITE, barOverlay(run.lord.phases));
      }
      for (Hunter hunter : run.hunters.values()) {
         ServerPlayer p = online(run.level.getServer(), hunter.id);
         if (p != null) {
            if (run.bar != null) {
               run.bar.addPlayer(p);
            }
            Sys.overlay(p, Component.translatable("sgate.solo_leveling.lord.rises", plan.lordTitle()).withColor(plan.color & 0xFFFFFF));
         }
      }
      publishAll(run);
   }

   private static void raiseLord(Run run, BlockPos at) {
      if (run.stage != null) {
         raiseLord(run);
         return;
      }
      GateLords.Lord kind = GateLords.Lord.of(run.roll().environment());
      GateLords.Brain brain = GateLords.spawn(run.level, kind, at, run.mobLevel() + LORD_LEVELS, run.rank(), run.roll().red(), TAG);
      if (brain == null) {
         run.lordDead = true;
         return;
      }
      prepare(run, brain.mob, brain.level);
      run.lord = brain;
      run.mobs.add(brain.mob);
      run.bar = new ServerBossEvent(kind.title().copy().withColor(kind.color & 0xFFFFFF), barColor(run.roll().environment()), barOverlay(brain.phases));
      run.bar.setDarkenScreen(true);
      for (Hunter hunter : run.hunters.values()) {
         ServerPlayer p = online(run.level.getServer(), hunter.id);
         if (p != null) {
            run.bar.addPlayer(p);
            Sys.overlay(p, Component.translatable("sgate.solo_leveling.lord.rises", kind.title()).withColor(kind.color & 0xFFFFFF));
         }
      }
      publishAll(run);
   }

   private static BossEvent.BossBarColor barColor(GateRoll.Environment env) {
      return switch (env) {
         case BARROW -> BossEvent.BossBarColor.GREEN;
         case FORGE_DEEP -> BossEvent.BossBarColor.RED;
         case FROZEN_REACH -> BossEvent.BossBarColor.BLUE;
         case HIVE -> BossEvent.BossBarColor.YELLOW;
      };
   }

   private static BossEvent.BossBarOverlay barOverlay(int phases) {
      return phases <= 1 ? BossEvent.BossBarOverlay.PROGRESS : phases == 2 ? BossEvent.BossBarOverlay.NOTCHED_6 : BossEvent.BossBarOverlay.NOTCHED_12;
   }

   /** Creatures a Lord calls up join the gate at its level. */
   private static void minion(Run run, Mob mob) {
      prepare(run, mob, run.mobLevel());
      run.level.addFreshEntity(mob);
      Mobs.setLevel(mob, run.mobLevel());
      run.mobs.add(mob);
   }

   // ---------------------------------------------------------------- the fight

   private static void fight(Run run) {
      MinecraftServer server = run.level.getServer();
      GateSpace.Layout layout = run.layout();
      run.tick++;
      List<ServerPlayer> alive = living(run);
      if (run.stage != null) {
         run.stage.anchor = run.anchor;
         run.stage.timeLeft = run.until > 0L ? (int)Math.max(0L, run.until - run.level.getGameTime()) : -1;
         run.stage.tick();
         if (run.ending >= 0) {
            // the place ends; nobody can be hurt or lost in it any more
            run.stage.gate.ending(run.stage, run.ending++);
            if (run.ending >= run.stage.gate.endingTicks(run.stage)) {
               clear(run);
            }
            return;
         }
         stageLord(run);
         if (run.lordDead) {
            fallen(run);
            return;
         }
      } else if (run.lord != null && !run.lordDead) {
         if (run.lord.mob.isAlive()) {
            boolean turned = GateLords.tick(run.lord, alive, mob -> minion(run, mob));
            if (turned && run.roll().clear() == GateRoll.Clear.HUNT) {
               withdraw(run, alive);
            }
         } else {
            GateLords.clearTemps(run.lord, run.level, true);
            run.lordDead = true;
         }
      }
      tickBursts(run);
      if (run.tick % 10 != 0) {
         return;
      }
      for (Hunter hunter : run.hunters.values()) {
         ServerPlayer player = online(server, hunter.id);
         if (player == null) {
            hunter.fallen = true;
         }
      }
      if (alive.isEmpty()) {
         wipe(run, "sgate.solo_leveling.fail.fallen");
         return;
      }
      long now = run.level.getGameTime();
      if (run.until > 0L && now >= run.until) {
         wipe(run, "sgate.solo_leveling.fail.time");
         return;
      }
      for (ServerPlayer p : alive) {
         if (!layout.box.inflatedBy(2).isInside(p.blockPosition())) {
            // the gate is sealed: nobody walks, falls or drifts out of it
            Vec3 back = Vec3.atBottomCenterOf(layout.entry);
            if (run.stage != null) {
               BlockPos at = run.stage.back();
               back = run.stage.world(at.getX(), at.getY(), at.getZ());
            }
            p.teleportTo(run.level, back.x, back.y, back.z, p.getYRot(), p.getXRot());
         }
      }
      twists(run, alive);
      run.mobs.removeIf(mob -> !mob.isAlive());
      for (Mob mob : run.mobs) {
         if (mob.getTarget() == null || !mob.getTarget().isAlive() || mob.getTarget() instanceof Player p && (p.isSpectator() || p.isCreative())) {
            ServerPlayer near = null;
            for (ServerPlayer p : alive) {
               if (!p.isCreative() && (near == null || p.distanceToSqr(mob) < near.distanceToSqr(mob))) {
                  near = p;
               }
            }
            mob.setTarget(near);
         }
      }
      switch (run.roll().clear()) {
         case PURGE -> purge(run, alive);
         case HUNT -> hunt(run, alive);
         case HOLD -> hold(run, alive);
      }
      if (run.state != ACTIVE) {
         return;
      }
      if (run.bar != null && run.lord != null) {
         run.bar.setProgress(run.lord.progress());
      }
      if (run.lordDead && run.lord != null) {
         clear(run);
         return;
      }
      int done = run.partsDone();
      int code = java.util.Objects.hash(run.mobs.size(), done, run.sealOpen, run.anchor, run.wave, run.lord == null ? 0 : run.lord.phase, run.lord != null);
      if (code != run.published) {
         run.published = code;
         publishAll(run);
      }
   }

   /** The phases of a Lord of the 48 places. Ours count their own; a boss of the pack turns as its health goes. */
   private static void stageLord(Run run) {
      if (run.lord == null || run.lordDead) {
         return;
      }
      if (!run.lord.mob.isAlive()) {
         run.lordDead = true;
      } else if (run.lord.mob instanceof GateLord lord) {
         run.lord.phase = lord.phase();
      } else if (run.lord.phase < run.lord.phases && run.lord.progress() < GateLords.threshold(run.lord.phase + 1, run.lord.phases)) {
         run.lord.phase++;
         run.stage.gate.turned(run.stage, run.lord.phase);
      }
   }

   /** The Lord of one of the 48 places is down: its creatures crumble and the place begins to end. */
   private static void fallen(Run run) {
      run.ending = 0;
      run.until = 0L;
      run.stage.won = true;
      run.bursts.clear();
      if (run.bar != null) {
         run.bar.removeAllPlayers();
         run.bar = null;
      }
      for (Mob mob : run.mobs) {
         if (mob.isAlive()) {
            run.level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 0.8, mob.getZ(), 8, 0.3, 0.5, 0.3, 0.02);
            mob.discard();
         }
      }
      run.mobs.clear();
      publishAll(run);
   }

   /** The groups of one of the 48 places: which are down, and once all are, the way to the Lord. */
   private static void groups(Run run, List<ServerPlayer> alive) {
      GatePlan plan = run.stage.gate;
      for (int group = 1; group <= plan.areas(); group++) {
         if ((run.down & 1 << group) == 0 && run.stage.over(group)) {
            run.down |= 1 << group;
            for (ServerPlayer p : alive) {
               Sys.overlay(p, Component.translatable("sgate.solo_leveling.room.cleared", run.partsDone(), run.parts()));
               p.playNotifySound(SoundEvents.UI_TOAST_IN, SoundSource.PLAYERS, 1.0F, 0.8F);
            }
            plan.cleared(run.stage, group);
         }
      }
      if (run.roll().clear() != GateRoll.Clear.PURGE) {
         return;
      }
      if (!run.sealOpen && run.partsDone() >= run.parts()) {
         openSeal(run, alive);
         plan.opened(run.stage);
      }
      if (run.sealOpen && run.lord == null && !run.lordDead && run.stage.near(plan.heart().getX(), plan.heart().getZ(), plan.lordReach())) {
         raiseLord(run);
      }
   }

   private static void wakeNear(Run run, List<ServerPlayer> alive) {
      if (run.stage != null) {
         groups(run, alive);
         return;
      }
      for (int i = 0; i < run.rooms.size(); i++) {
         RoomState room = run.rooms.get(i);
         room.mobs.removeIf(mob -> !mob.isAlive());
         if (!room.woken) {
            double reach = room.room.radius() + 4.0;
            for (ServerPlayer p : alive) {
               if (p.distanceToSqr(Vec3.atBottomCenterOf(room.room.centre())) < reach * reach) {
                  wake(run, room, i);
                  break;
               }
            }
         } else if (!room.cleared && room.mobs.isEmpty()) {
            room.cleared = true;
            for (ServerPlayer p : alive) {
               Sys.overlay(p, Component.translatable("sgate.solo_leveling.room.cleared", run.rooms.stream().filter(r -> r.cleared).count(), run.rooms.size()));
            }
            run.level.playSound(null, room.room.centre(), SoundEvents.UI_TOAST_IN, SoundSource.PLAYERS, 1.5F, 0.8F);
         }
      }
   }

   private static void purge(Run run, List<ServerPlayer> alive) {
      wakeNear(run, alive);
      GateSpace.Layout layout = run.layout();
      if (run.stage != null) {
         return;
      }
      if (!run.sealOpen && run.rooms.stream().allMatch(r -> r.cleared)) {
         openSeal(run, alive);
      }
      if (run.sealOpen && run.lord == null) {
         double reach = layout.hall.radius() + 2.0;
         for (ServerPlayer p : alive) {
            if (p.distanceToSqr(Vec3.atBottomCenterOf(layout.hall.centre())) < reach * reach) {
               raiseLord(run, layout.lordSpot);
               break;
            }
         }
      }
   }

   /** Every room is clear: the seal on the hall breaks. */
   private static void openSeal(Run run, List<ServerPlayer> alive) {
      run.sealOpen = true;
      GateSpace.Layout layout = run.layout();
      for (BlockPos pos : layout.seal) {
         BlockState state = run.level.getBlockState(pos);
         if (!state.isAir()) {
            run.level.destroyBlock(pos, false);
         }
      }
      if (!layout.seal.isEmpty()) {
         BlockPos mid = layout.seal.get(layout.seal.size() / 2);
         run.level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, mid.getX() + 0.5, mid.getY() + 1.0, mid.getZ() + 0.5, 60, 0.4, 1.5, 2.0, 0.05);
         run.level.playSound(null, mid, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 1.5F, 0.7F);
      }
      for (ServerPlayer p : alive) {
         Sys.overlay(p, Component.translatable("sgate.solo_leveling.seal.open").withColor(0xFFFFD866));
      }
   }

   private static void hunt(Run run, List<ServerPlayer> alive) {
      wakeNear(run, alive);
      if (run.lord == null || run.lordDead || !run.lord.mob.isAlive() || run.tick < run.nextAmbush || run.stage != null && !run.stage.gate.ambushes()) {
         return;
      }
      Mob lord = run.lord.mob;
      for (ServerPlayer p : alive) {
         if (p.distanceToSqr(lord) < 20.0 * 20.0) {
            return;
         }
      }
      ServerPlayer prey = alive.get(run.level.getRandom().nextInt(alive.size()));
      BlockPos spot = nearSpot(run, prey.blockPosition(), 6, 10);
      if (spot != null) {
         run.level.sendParticles(ParticleTypes.LARGE_SMOKE, lord.getX(), lord.getY() + 1.0, lord.getZ(), 30, 0.6, 1.0, 0.6, 0.02);
         lord.teleportTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5);
         lord.setTarget(prey);
         run.level.sendParticles(ParticleTypes.SQUID_INK, spot.getX() + 0.5, spot.getY() + 1.0, spot.getZ() + 0.5, 40, 0.6, 1.0, 0.6, 0.05);
         run.level.playSound(null, spot, SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, 1.5F, 1.2F);
         for (ServerPlayer p : alive) {
            Sys.overlay(p, Component.translatable("sgate.solo_leveling.hunt.ambush", run.roll().lord()).withColor(0xFFFF5555));
         }
      }
      run.nextAmbush = run.tick + 20 * AMBUSH_SECONDS;
   }

   /** A hunting Lord at a new phase draws back into the gate's rooms, to come again. */
   private static void withdraw(Run run, List<ServerPlayer> alive) {
      Mob lord = run.lord.mob;
      BlockPos far = null;
      double best = -1.0;
      List<GateSpace.Room> places = new ArrayList<>(run.layout().rooms);
      places.add(run.layout().hall);
      for (GateSpace.Room room : places) {
         for (BlockPos spawn : room.spawns()) {
            double near = Double.MAX_VALUE;
            for (ServerPlayer p : alive) {
               near = Math.min(near, p.distanceToSqr(Vec3.atBottomCenterOf(spawn)));
            }
            if (near > best) {
               best = near;
               far = spawn;
            }
         }
      }
      if (far != null) {
         run.level.sendParticles(ParticleTypes.LARGE_SMOKE, lord.getX(), lord.getY() + 1.0, lord.getZ(), 40, 0.8, 1.2, 0.8, 0.03);
         lord.teleportTo(far.getX() + 0.5, far.getY(), far.getZ() + 0.5);
         lord.setTarget(null);
         for (ServerPlayer p : alive) {
            Sys.overlay(p, Component.translatable("sgate.solo_leveling.hunt.withdraw", run.lord.lord.title()));
         }
      }
      run.nextAmbush = run.tick + 20 * 15;
   }

   /** A place a creature can stand, between these distances from a point, inside the gate. Null if none. */
   private static BlockPos nearSpot(Run run, BlockPos from, int min, int max) {
      RandomSource random = run.level.getRandom();
      for (int i = 0; i < 24; i++) {
         double a = random.nextDouble() * Math.PI * 2.0;
         double d = min + random.nextDouble() * (max - min);
         int x = from.getX() + (int)Math.round(Math.cos(a) * d);
         int z = from.getZ() + (int)Math.round(Math.sin(a) * d);
         int y = Pocket.stand(run.level, x, z, from.getY() + 3, from.getY() - 3, false);
         if (y != Integer.MIN_VALUE && run.layout().inside(new BlockPos(x, y, z))) {
            return new BlockPos(x, y, z);
         }
      }
      return null;
   }

   /** Monsters at the anchor drain it; waves come from the far rooms until the last, then the Lord. */
   private static void hold(Run run, List<ServerPlayer> alive) {
      GateSpace.Layout layout = run.layout();
      BlockPos anchor = layout.anchor;
      Vec3 at = Vec3.atBottomCenterOf(anchor);
      int drained = 0;
      for (Mob mob : run.mobs) {
         if (mob.distanceToSqr(at) < 9.0) {
            // the Lord of a place of ours fights round the anchor for minutes: it wears it down, it does not break it in seconds
            drained += run.lord != null && mob == run.lord.mob ? run.stage != null ? 1 : 5 : (run.stage != null ? run.stage.wear() : 2) + (mob.hasCustomName() ? 1 : 0);
         } else if (run.stage == null && (mob.getTarget() == null || mob.distanceToSqr(mob.getTarget()) > 12.0 * 12.0)) {
            mob.getNavigation().moveTo(at.x, at.y, at.z, 1.1);
         }
      }
      if (run.stage != null) {
         drained = Math.min(drained, run.stage.mostWear());
      }
      if (drained > 0) {
         run.anchor = Math.max(0, run.anchor - drained);
         run.level.sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y + 2.0, at.z, 10, 0.3, 0.5, 0.3, 0.1);
         if (run.anchor == 0) {
            run.level.playSound(null, anchor, SoundEvents.RESPAWN_ANCHOR_DEPLETE.value(), SoundSource.HOSTILE, 2.0F, 0.6F);
            wipe(run, "sgate.solo_leveling.fail.anchor");
            return;
         }
      }
      if (run.tick % 40 == 0) {
         run.level.sendParticles(ParticleTypes.END_ROD, at.x, at.y + 2.5, at.z, 4, 0.1, 0.6, 0.1, 0.02);
      }
      if (run.lord != null) {
         return;
      }
      boolean waveDone = run.stage != null ? run.stage.waveOver() : run.mobs.isEmpty();
      if (!waveDone) {
         return;
      }
      if (run.stage != null && run.wave == 0 && run.tick < 20 * FIRST_WAVE) {
         BlockPos place = run.stage.gate.anchor(run.stage.arrangement);
         if (!run.stage.near(place.getX(), place.getZ(), 24.0)) {
            // it may stand far from the way in: the first wave waits for the hunters, though not for ever
            return;
         }
      }
      if (run.wavePause > 0) {
         run.wavePause -= 10;
         return;
      }
      if (run.stage != null) {
         if (run.wave > 0) {
            run.anchor = Math.min(ANCHOR_MAX, run.anchor + run.stage.mends());
         }
         if (run.wave >= run.waves) {
            raiseLord(run);
            return;
         }
         run.stage.wave(++run.wave);
         run.stage.gate.wave(run.stage, run.wave, run.waves);
         waveCalled(run, alive, anchor);
         return;
      }
      if (run.wave >= run.waves) {
         List<BlockPos> from = layout.rooms.size() > 1 ? layout.rooms.get(1).spawns() : layout.hall.spawns();
         raiseLord(run, from.getFirst());
         return;
      }
      run.wave++;
      RandomSource random = run.level.getRandom();
      GateRoll.Environment env = run.roll().environment();
      int size = 3 + run.rank().ordinal() + run.wave;
      int elites = elites(run.rank(), run.roll().twist()) + (run.wave == run.waves ? 1 : 0);
      List<BlockPos> spawns = new ArrayList<>();
      for (int i = 1; i < layout.rooms.size(); i++) {
         spawns.addAll(layout.rooms.get(i).spawns());
      }
      if (spawns.isEmpty()) {
         spawns.addAll(layout.hall.spawns());
      }
      for (int i = 0; i < size + elites; i++) {
         boolean elite = i >= size;
         EntityType<? extends Mob> type = elite ? env.elites.get(random.nextInt(env.elites.size())) : env.pool.get(random.nextInt(env.pool.size()));
         Mob mob = spawn(run, type, spawns.get(random.nextInt(spawns.size())), run.mobLevel() + run.wave - 1 + (elite ? ELITE_LEVELS : 0));
         if (mob != null) {
            if (elite) {
               elite(run, mob);
            }
            mob.getNavigation().moveTo(at.x, at.y, at.z, 1.1);
            run.mobs.add(mob);
         }
      }
      waveCalled(run, alive, anchor);
   }

   private static void waveCalled(Run run, List<ServerPlayer> alive, BlockPos anchor) {
      run.wavePause = 20 * 6;
      run.level.playSound(null, anchor, SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 12.0F, 0.8F + 0.06F * run.wave);
      for (ServerPlayer p : alive) {
         Sys.overlay(p, Component.translatable(run.wave == run.waves ? "sgate.solo_leveling.hold.last" : "sgate.solo_leveling.hold.wave", run.wave, run.waves));
      }
   }

   private static void twists(Run run, List<ServerPlayer> alive) {
      GateRoll.Twist twist = run.roll().twist();
      if (twist == GateRoll.Twist.DARKNESS && run.tick % 40 == 0) {
         for (ServerPlayer p : alive) {
            p.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 100, 0, false, false));
         }
      }
   }

   private static void tickBursts(Run run) {
      if (run.bursts.isEmpty()) {
         return;
      }
      for (java.util.Iterator<Burst> it = run.bursts.iterator(); it.hasNext();) {
         Burst burst = it.next();
         if (run.tick >= burst.tick()) {
            it.remove();
            run.level.explode(null, burst.at().x, burst.at().y + 0.5, burst.at().z, 1.8F, Level.ExplosionInteraction.NONE);
         } else if (run.tick % 4 == 0) {
            run.level.sendParticles(ParticleTypes.SMOKE, burst.at().x, burst.at().y + 0.6, burst.at().z, 6, 0.3, 0.3, 0.3, 0.02);
            run.level.sendParticles(ParticleTypes.FLAME, burst.at().x, burst.at().y + 0.6, burst.at().z, 2, 0.2, 0.2, 0.2, 0.01);
         }
      }
   }

   // ---------------------------------------------------------------- endings

   /** Everyone inside has fallen (or the anchor broke, or time ran out): all are rewound and the gate is lost. */
   private static void wipe(Run run, String why) {
      MinecraftServer server = run.level.getServer();
      for (Hunter hunter : run.hunters.values()) {
         ServerPlayer player = online(server, hunter.id);
         hunter.wiped = true;
         if (player == null) {
            SETTLE.put(hunter.id, hunter);
            SETTLE_RANK.put(hunter.id, run.rank());
         } else {
            player.sendSystemMessage(Component.translatable(why).withColor(0xFF5555));
            applyWipe(player, hunter, run.rank());
         }
      }
      run.site.state = LOST;
      store(server).setDirty();
      darken(server.overworld(), run.site);
      end(run, true);
   }

   private static final Map<UUID, Rank> SETTLE_RANK = new HashMap<>();

   /** The Lord is dead: the fallen rise, the XP is split, the chest is set down and everyone is asked to leave. */
   private static void clear(Run run) {
      MinecraftServer server = run.level.getServer();
      run.state = EXITING;
      run.exitUntil = run.level.getGameTime() + EXIT_TICKS;
      if (run.bar != null) {
         run.bar.removeAllPlayers();
         run.bar = null;
      }
      // the gate's creatures crumble with their Lord
      for (Mob mob : run.mobs) {
         if (mob.isAlive()) {
            run.level.sendParticles(ParticleTypes.POOF, mob.getX(), mob.getY() + 0.8, mob.getZ(), 8, 0.3, 0.5, 0.3, 0.02);
            mob.discard();
         }
      }
      run.mobs.clear();
      long total = reward(run.mobLevel(), run.roll().red());
      long share = run.hunters.isEmpty() ? 0L : total / run.hunters.size();
      GateSpace.Layout layout = run.layout();
      run.level.setBlock(layout.chest, Blocks.CHEST.defaultBlockState().setValue(ChestBlock.FACING, Direction.WEST), 3);
      run.level.sendParticles(ParticleTypes.END_ROD, layout.chest.getX() + 0.5, layout.chest.getY() + 1.0, layout.chest.getZ() + 0.5, 40, 0.5, 0.8, 0.5, 0.05);
      for (Hunter hunter : run.hunters.values()) {
         run.chests.put(hunter.id, GateSpoils.roll(run.rank(), run.roll().plan(), run.roll().clear(), run.roll().red(), run.level.getRandom()));
         ServerPlayer player = online(server, hunter.id);
         hunter.agreed = false;
         hunter.share = share;
         if (player == null) {
            continue;
         }
         if (hunter.fallen || player.isSpectator()) {
            revive(player, hunter);
            if (player.level() == run.level) {
               player.teleportTo(run.level, layout.chest.getX() - 1.5, layout.chest.getY(), layout.chest.getZ() + 0.5, player.getYRot(), player.getXRot());
            }
         }
         hunter.share = 0L;
         Sys.addXp(player, share);
         PlayerData data = Sys.data(player);
         GateRecord.cleared(data, run.rank(), run.roll().plan());
         GearGrades.bossDrop(player, run.rank());
         player.sendSystemMessage(Component.translatable("sgate.solo_leveling.cleared", run.rank().name(), share).withColor(run.rank().color & 0xFFFFFF));
         Sys.overlay(player, Component.translatable("sgate.solo_leveling.cleared.chest").withColor(0xFFFFD866));
         askExit(run, hunter, player);
      }
      run.site.state = CLEARED;
      store(server).setDirty();
      darken(server.overworld(), run.site);
      run.level.playSound(null, layout.chest, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.0F, 0.9F);
      publishAll(run);
   }

   /** XP for a clear, in all: two levels' worth at the gate's level, half again for a red gate. */
   public static long reward(int gateLevel, boolean red) {
      return Math.round(Sys.rewardBasis(gateLevel) * REWARD_LEVELS * (red ? 1.5 : 1.0));
   }

   private static void askExit(Run run, Hunter hunter, ServerPlayer player) {
      // the gate kind with no site: the exit question
      hunter.prompt = Party.prompt(player, PROMPT_GATE, Party.GATE, 0, packInfo(run.site), EXIT_TICKS, run.roll().environment().key, (p, yes) -> {
         if (RUNS.contains(run) && run.state == EXITING) {
            hunter.prompt = 0;
            hunter.agreed = Boolean.TRUE.equals(yes);
            if (!hunter.agreed && p != null && !p.hasDisconnected()) {
               // no is not an answer the gate keeps: the question comes again
               askExit(run, hunter, p);
            }
         }
      });
   }

   private static boolean exit(Run run) {
      MinecraftServer server = run.level.getServer();
      boolean all = true;
      for (Hunter hunter : run.hunters.values()) {
         if (online(server, hunter.id) != null && !hunter.agreed) {
            all = false;
         }
      }
      if (!all && run.level.getGameTime() < run.exitUntil) {
         return false;
      }
      for (Hunter hunter : run.hunters.values()) {
         ServerPlayer player = online(server, hunter.id);
         if (player == null) {
            SETTLE.put(hunter.id, hunter);
         } else {
            returnHome(player, hunter);
         }
      }
      end(run, true);
      return true;
   }

   /** Common end: the party is released, the creatures go, the space is wiped and the site freed. */
   private static void end(Run run, boolean built) {
      if (run.group != null && run.state != OPENING) {
         Party.release(run.group);
      }
      if (run.bar != null) {
         run.bar.removeAllPlayers();
      }
      if (run.lord != null) {
         GateLords.clearTemps(run.lord, run.level, true);
      }
      if (run.stage != null) {
         run.stage.gate.ended(run.stage);
         run.stage.end();
      }
      for (Mob mob : run.mobs) {
         mob.discard();
      }
      run.mobs.clear();
      run.site.busy = false;
      RUNS.remove(run);
      GateSpace.wipe(run.level, run.layout().box);
      // take back any exit question still showing; Puffish points were held back inside, so set them now
      for (Hunter hunter : run.hunters.values()) {
         if (hunter.prompt != 0) {
            Party.cancel(hunter.prompt);
            hunter.prompt = 0;
         }
         ServerPlayer player = online(run.level.getServer(), hunter.id);
         if (player != null) {
            PuffishLink.sync(player);
         }
      }
   }

   // ---------------------------------------------------------------- HUD

   private static void publish(Run run, ServerPlayer player, int state) {
      PlayerData data = Sys.data(player);
      data.num("sgate.state", state);
      data.num("sgate.rank", run.rank().ordinal());
      data.num("sgate.roll", run.roll().pack());
      data.num("sgate.rooms", run.parts());
      data.num("sgate.done", run.partsDone());
      data.num("sgate.left", run.mobs.size());
      data.num("sgate.seal", run.sealOpen ? 1 : 0);
      data.num("sgate.lord", run.lord == null ? 0 : run.lordDead || !run.lord.mob.isAlive() ? 2 : 1);
      data.num("sgate.phase", run.lord == null ? 0 : run.lord.phase);
      data.num("sgate.phases", run.roll().phases(run.rank()));
      data.num("sgate.wave", run.wave);
      data.num("sgate.waves", run.waves);
      data.num("sgate.anchor", run.anchor);
      data.num("sgate.hunters", run.hunters.size());
      int fallen = 0;
      for (Hunter h : run.hunters.values()) {
         fallen += h.fallen ? 1 : 0;
      }
      data.num("sgate.fallen", fallen);
      data.time("sgate.until", run.until);
      player.syncData(SoloLeveling.DATA);
   }

   private static void publishAll(Run run) {
      for (Hunter hunter : run.hunters.values()) {
         ServerPlayer player = online(run.level.getServer(), hunter.id);
         if (player != null) {
            publish(run, player, run.state);
         }
      }
   }

   private static void unpublish(ServerPlayer player) {
      PlayerData data = Sys.data(player);
      if (data.num("sgate.state") != 0) {
         data.num("sgate.state", 0);
      }
      player.syncData(SoloLeveling.DATA);
   }

   // ---------------------------------------------------------------- the clock

   @SubscribeEvent
   public static void onServerTick(ServerTickEvent.Post event) {
      MinecraftServer server = event.getServer();
      ServerLevel overworld = server.overworld();
      for (int i = 0; i < 64 && !NEW_CHUNKS.isEmpty(); i++) {
         long[] chunk = NEW_CHUNKS.poll();
         consider(overworld, (int)chunk[0], (int)chunk[1]);
      }
      GateSpace.tick();
      int tick = server.getTickCount();
      if (tick % 4 == 0) {
         sites(server, overworld, tick);
      }
      for (Run run : List.copyOf(RUNS)) {
         step(run);
      }
   }

   /** Builds stones hunters come near, tells them what they found, draws the rifts and asks those who step in. */
   private static void sites(MinecraftServer server, ServerLevel level, int tick) {
      List<ServerPlayer> players = level.players();
      if (players.isEmpty()) {
         return;
      }
      Store store = store(server);
      for (Site site : List.copyOf(store.sites.values())) {
         if (site.state != PENDING && site.state != OPEN) {
            continue;
         }
         ServerPlayer near = null;
         double best = Double.MAX_VALUE;
         for (ServerPlayer p : players) {
            double d = (p.getX() - site.x) * (p.getX() - site.x) + (p.getZ() - site.z) * (p.getZ() - site.z);
            if (d < best) {
               best = d;
               near = p;
            }
         }
         if (near == null || best > BUILD_RANGE * BUILD_RANGE) {
            continue;
         }
         if (site.state == PENDING) {
            if (tick % 20 == 0 && level.isLoaded(new BlockPos(site.x, 64, site.z)) && level.isLoaded(new BlockPos(site.x + 12, 64, site.z + 12))
               && level.isLoaded(new BlockPos(site.x - 12, 64, site.z - 12))) {
               build(level, site);
            }
            continue;
         }
         if (!site.busy) {
            draw(level, site, level.getGameTime());
         }
         for (ServerPlayer p : players) {
            if (p.isSpectator() || p instanceof net.neoforged.neoforge.common.util.FakePlayer) {
               continue;
            }
            double dx = p.getX() - (site.x + 1.0);
            double dz = p.getZ() - (site.z + 0.5);
            double flat = dx * dx + dz * dz;
            if (flat < ANNOUNCE_RANGE * ANNOUNCE_RANGE && site.told.add(p.getUUID())) {
               announce(p, site);
            }
            if (!site.busy && flat < ENTER_RADIUS * ENTER_RADIUS && p.getY() >= site.y - 0.5 && p.getY() <= site.y + 3.0 && p.isAlive()) {
               ask(p, site);
            }
         }
      }
   }

   /** The System tells a hunter what stands before them. */
   static void announce(ServerPlayer player, Site site) {
      GateRoll.Roll roll = site.roll;
      Component twist = roll.twist() == GateRoll.Twist.NONE ? Component.translatable("sgate.solo_leveling.twist.none")
         : Component.translatable("sgate.solo_leveling.twist." + roll.twist().name().toLowerCase(java.util.Locale.ROOT));
      player.sendSystemMessage(Component.translatable(roll.red() ? "sgate.solo_leveling.found.red" : "sgate.solo_leveling.found", site.rank.name(),
         roll.place(),
         Component.translatable("sgate.solo_leveling.clear." + roll.clear().name().toLowerCase(java.util.Locale.ROOT)), twist, site.x, site.y, site.z)
         .withColor((roll.red() ? 0xFFFF4040 : site.rank.color) & 0xFFFFFF));
      if (site.rank.ordinal() > Rank.of(Sys.data(player).level).ordinal()) {
         player.sendSystemMessage(Component.translatable("sgate.solo_leveling.found.above").withColor(0xFFFF5555));
      }
      player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 0.6F);
   }

   private static void step(Run run) {
      if (run.state == OPENING) {
         run.work.step(GateSpace.PER_TICK);
         boolean answered = true;
         for (UUID id : run.asked) {
            if (!run.answers.containsKey(id)) {
               answered = false;
               break;
            }
         }
         ServerPlayer finder = online(run.level.getServer(), run.finder);
         if (finder == null) {
            end(run, false);
            return;
         }
         if (run.work.done() && (answered || run.level.getGameTime() >= run.promptUntil)) {
            enter(run);
         }
         return;
      }
      if (run.state == ACTIVE) {
         fight(run);
         return;
      }
      if (run.stage != null) {
         run.stage.tick();
      }
      if (run.tick++ % 10 == 0) {
         exit(run);
      }
   }

   // ---------------------------------------------------------------- tests and the command

   /** Runs one gate's next steps now (tests): finishes the build, then this many ticks. */
   /** Closes the player's run without a result and leaves the gate open (tests). */
   static void endNow(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      if (run != null) {
         end(run, false);
      }
   }

   static void stepNow(ServerPlayer player, int ticks) {
      for (Run run : List.copyOf(RUNS)) {
         if (run.finder.equals(player.getUUID()) || run.hunters.containsKey(player.getUUID())) {
            if (run.state == OPENING) {
               run.work.step(Integer.MAX_VALUE);
            }
            for (int i = 0; i < ticks && RUNS.contains(run); i++) {
               step(run);
            }
         }
      }
   }

   static int runState(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      if (run == null) {
         for (Run r : RUNS) {
            if (r.finder.equals(player.getUUID())) {
               return r.state;
            }
         }
         return 0;
      }
      return run.state;
   }

   public static GateSpace.Layout layoutOf(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      return run == null ? null : run.layout();
   }

   static GateStage stageOf(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      return run == null ? null : run.stage;
   }

   static List<Mob> mobsOf(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      return run == null ? List.of() : List.copyOf(run.mobs);
   }

   static Mob lordOf(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      return run == null || run.lord == null ? null : run.lord.mob;
   }

   static int lordPhase(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      return run == null || run.lord == null ? 0 : run.lord.phase;
   }

   static boolean sealOpen(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      return run != null && run.sealOpen;
   }

   static int anchorOf(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      return run == null ? -1 : run.anchor;
   }

   /** Where the chest of the gate they are in stands, or null. */
   static BlockPos chestSpot(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      return run == null ? null : run.layout().chest;
   }

   static SimpleContainer chestOf(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      return run == null ? null : run.chests.get(player.getUUID());
   }

   static void fallNow(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      if (run != null) {
         run.hunters.get(player.getUUID()).fallen = true;
      }
   }

   static void agreeNow(ServerPlayer player) {
      Run run = inRun(player.getUUID());
      if (run != null) {
         run.hunters.get(player.getUUID()).agreed = true;
      }
   }

   /** Ends every run at once, as a server stop would (tests). */
   static void dropAll() {
      for (Run run : List.copyOf(RUNS)) {
         end(run, true);
      }
   }

   /**
    * Builds an environment whole in the gate space with no fight in it, and returns its layout (the screenshot run).
    * The player is not moved.
    */
   public static GateSpace.Layout preview(MinecraftServer server, GateRoll.Environment env, GateRoll.Clear clear, Rank rank, int slot) {
      ServerLevel space = GateSpace.level(server);
      if (space == null) {
         return null;
      }
      GateSpace.Work work = GateSpace.plan(space, slot, new GateRoll.Roll(env, clear, GateRoll.Twist.NONE, false), rank, 0x51A7E5L + slot);
      work.step(Integer.MAX_VALUE);
      return work.layout();
   }

   /** Raises a Lord for show in a previewed layout (the screenshot run). */
   public static Mob previewLord(MinecraftServer server, GateSpace.Layout layout, Rank rank) {
      ServerLevel space = GateSpace.level(server);
      GateLords.Brain brain = GateLords.spawn(space, GateLords.Lord.of(layout.env), layout.lordSpot, rank.level + LORD_LEVELS, rank, false, TAG);
      if (brain != null) {
         brain.mob.setNoAi(true);
      }
      return brain == null ? null : brain.mob;
   }

   /** /system gateplace target id [clear twist arrangement red]: one of the 48 places, its stone five blocks ahead, open now. */
   private static int placeWorld(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c, int clear, int twist, int arrangement, int red)
      throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = EntityArgument.getPlayer(c, "target");
      GatePlan plan = GatePlan.of(com.mojang.brigadier.arguments.StringArgumentType.getString(c, "id"));
      if (plan == null) {
         c.getSource().sendFailure(Component.literal("Built: " + String.join(" ", GatePlan.gates().stream().map(p -> p.id).toList())));
         return 0;
      }
      GateRoll.Roll rolled = GateRoll.roll(plan.rank, player.getRandom());
      GateRoll.Roll roll = new GateRoll.Roll(rolled.environment(), clear < 0 ? rolled.clear() : GateRoll.Clear.at(clear), twist < 0 ? rolled.twist() : GateRoll.Twist.at(twist), red == 1,
         plan.index, arrangement < 0 ? player.getRandom().nextInt(2) : arrangement);
      BlockPos at = player.blockPosition().relative(player.getDirection(), 14);
      at = new BlockPos(at.getX(), player.serverLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()), at.getZ());
      Site site = placeAt(player.serverLevel(), at, plan.rank, roll);
      c.getSource().sendSuccess(() -> Component.translatable("sgate.solo_leveling.command", plan.rank.name(), site.x, site.y, site.z), true);
      return 1;
   }

   public static void commands(RegisterCommandsEvent event) {
      var number = com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 9);
      event.getDispatcher().register(Commands.literal("system").requires(s -> s.hasPermission(2))
         .then(Commands.literal("gateplace").then(Commands.argument("target", EntityArgument.player())
            .then(Commands.argument("id", com.mojang.brigadier.arguments.StringArgumentType.word())
               .suggests((c, b) -> net.minecraft.commands.SharedSuggestionProvider.suggest(GatePlan.gates().stream().map(p -> p.id), b))
               .executes(c -> placeWorld(c, -1, -1, -1, 0))
               .then(Commands.argument("clear", number).then(Commands.argument("twist", number).then(Commands.argument("arrangement", number).then(Commands.argument("red", number)
                  .executes(c -> placeWorld(c, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "clear"),
                     com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "twist"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "arrangement") & 1,
                     com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "red")))))))))));
      event.getDispatcher().register(Commands.literal("system").requires(s -> s.hasPermission(2))
         .then(Commands.literal("sealedgate").then(Commands.argument("target", EntityArgument.player())
            .then(Commands.argument("rank", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, Rank.values().length - 1))
               .executes(c -> place(c, -1, -1, 0))
               .then(Commands.argument("env", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, GateRoll.Environment.values().length - 1))
                  .executes(c -> place(c, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "env"), -1, 0))
                  .then(Commands.argument("clear", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, GateRoll.Clear.values().length - 1))
                     .executes(c -> place(c, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "env"),
                        com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "clear"), 0))
                     .then(Commands.argument("twist", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, GateRoll.Twist.values().length - 1))
                        .executes(c -> place(c, com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "env"),
                           com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "clear"),
                           com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "twist"))))))))));
   }

   /** /system sealedgate target rank [env clear twist]: a gate stone five blocks ahead of the hunter, open now. */
   private static int place(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> c, int env, int clear, int twist)
      throws com.mojang.brigadier.exceptions.CommandSyntaxException {
      ServerPlayer player = EntityArgument.getPlayer(c, "target");
      Rank rank = Rank.values()[com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "rank")];
      GateRoll.Roll rolled = GateRoll.roll(rank, player.getRandom());
      GateRoll.Roll roll = new GateRoll.Roll(env < 0 ? rolled.environment() : GateRoll.Environment.at(env), clear < 0 ? rolled.clear() : GateRoll.Clear.at(clear),
         clear < 0 ? rolled.twist() : GateRoll.Twist.at(twist), false);
      Direction facing = player.getDirection();
      BlockPos at = player.blockPosition().relative(facing, 6);
      at = new BlockPos(at.getX(), player.serverLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ()), at.getZ());
      Site site = placeAt(player.serverLevel(), at, rank, roll);
      c.getSource().sendSuccess(() -> Component.translatable("sgate.solo_leveling.command", rank.name(), site.x, site.y, site.z), true);
      return 1;
   }

   // ---------------------------------------------------------------- events

   @SubscribeEvent
   public static void onDeath(LivingDeathEvent event) {
      LivingEntity dead = event.getEntity();
      if (dead instanceof ServerPlayer player) {
         Run run = inRun(player.getUUID());
         Hunter hunter = run == null ? null : run.hunters.get(player.getUUID());
         if (hunter != null && run.state == ACTIVE) {
            hunter.fallen = true;
            hunter.deathInv = new ListTag();
            player.getInventory().save(hunter.deathInv);
            hunter.deathXpLevel = player.experienceLevel;
            hunter.deathXpProgress = player.experienceProgress;
            hunter.deathXpTotal = player.totalExperience;
            publishAll(run);
         }
         return;
      }
      if (!dead.getPersistentData().getBoolean(TAG) || dead.getPersistentData().getBoolean(GateLords.TAG)) {
         return;
      }
      int slot = dead.getPersistentData().getInt(TAG + ".run");
      for (Run run : RUNS) {
         if (run.slot == slot && run.roll().twist() == GateRoll.Twist.BURST_ON_DEATH && run.state == ACTIVE) {
            run.bursts.add(new Burst(dead.position(), run.tick + 20));
         }
      }
   }

   /** Gear does not fall on the ground inside a gate: a fallen hunter keeps it for the rewind or the revival. */
   @SubscribeEvent
   public static void onDrops(LivingDropsEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Run run = inRun(player.getUUID());
         if (run != null && run.state == ACTIVE) {
            event.getDrops().clear();
         }
      } else if (event.getEntity().getPersistentData().getBoolean(TAG)) {
         // the gate's creatures leave nothing: the spoils are in the Lord's chest
         event.getDrops().removeIf(item -> !item.getItem().is(ModItems.SKILL_SCROLL.get()));
      }
   }

   @SubscribeEvent
   public static void onXpDrop(net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && inside(player)) {
         event.setCanceled(true);
      }
   }

   /** A fallen hunter comes back as a spectator at the gate with their gear. */
   @SubscribeEvent
   public static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      Run run = inRun(player.getUUID());
      track(player);
      Hunter hunter = run == null ? null : run.hunters.get(player.getUUID());
      if (hunter == null || !hunter.fallen || run.state != ACTIVE) {
         return;
      }
      if (hunter.deathInv != null) {
         player.getInventory().clearContent();
         player.getInventory().load(hunter.deathInv);
         player.experienceLevel = hunter.deathXpLevel;
         player.experienceProgress = hunter.deathXpProgress;
         player.totalExperience = hunter.deathXpTotal;
         hunter.deathInv = null;
      }
      player.setGameMode(GameType.SPECTATOR);
      BlockPos entry = run.layout().entry;
      player.teleportTo(run.level, entry.getX() + 0.5, entry.getY() + 1.0, entry.getZ() + 0.5, player.getYRot(), player.getXRot());
      if (run.bar != null) {
         run.bar.addPlayer(player);
      }
   }

   @SubscribeEvent
   public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      track(player);
      Hunter settle = SETTLE.remove(player.getUUID());
      Rank settleRank = SETTLE_RANK.remove(player.getUUID());
      if (settle != null) {
         if (settle.wiped) {
            applyWipe(player, settle, settleRank == null ? Rank.E : settleRank);
         } else {
            returnHome(player, settle);
         }
         return;
      }
      Run run = inRun(player.getUUID());
      if (run != null) {
         Hunter hunter = run.hunters.get(player.getUUID());
         if (run.state == EXITING) {
            revive(player, hunter);
            if (hunter.share > 0L) {
               Sys.addXp(player, hunter.share);
               hunter.share = 0L;
            }
            askExit(run, hunter, player);
         } else {
            // back after a disconnect: a fallen hunter watches the rest of the fight
            player.setGameMode(GameType.SPECTATOR);
            BlockPos entry = run.layout().entry;
            player.teleportTo(run.level, entry.getX() + 0.5, entry.getY() + 1.0, entry.getZ() + 0.5, player.getYRot(), player.getXRot());
            if (run.bar != null) {
               run.bar.addPlayer(player);
            }
         }
         publish(run, player, run.state);
         return;
      }
      // a crash inside a gate: the server lost the gate, so the hunter goes back to their entry state with nothing lost
      PlayerData data = Sys.data(player);
      if (data.num("sgate.in") == 1 && data.extra.contains("sgate.snap")) {
         restore(player, data.extra.getCompound("sgate.snap"));
         if (player.isSpectator()) {
            player.setGameMode(GameType.SURVIVAL);
         }
         Party.sendBack(player);
         data.extra.remove("sgate.snap");
         data.num("sgate.in", 0);
         unpublish(player);
      } else if (GateSpace.is(player.level()) && !player.isCreative()) {
         Party.sendBack(player);
      }
      if (data.num("sgate.state") != 0) {
         unpublish(player);
      }
   }

   @SubscribeEvent
   public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         REFS.remove(player.getUUID());
         Run run = inRun(player.getUUID());
         if (run != null && run.bar != null) {
            run.bar.removePlayer(player);
         }
      }
   }

   @SubscribeEvent
   public static void onStopped(ServerStoppedEvent event) {
      RUNS.clear();
      SETTLE.clear();
      SETTLE_RANK.clear();
      REFS.clear();
      NEW_CHUNKS.clear();
      GateSpace.reset();
      GateLaying.reset();
   }

   /** Ordinary hits from the gate's creatures and Lord are held to 60% of a hunter's health; a Lord's warned attacks are not. */
   @SubscribeEvent
   public static void onDamage(LivingDamageEvent.Pre event) {
      if (event.getEntity() instanceof ServerPlayer hunter) {
         Run ends = inRun(hunter.getUUID());
         if (ends != null && ends.ending >= 0) {
            event.setNewDamage(0.0F);
            return;
         }
      }
      if (windup || !(event.getEntity() instanceof ServerPlayer player) || !(event.getSource().getEntity() instanceof LivingEntity attacker) || attacker instanceof Player) {
         return;
      }
      if (inRun(player.getUUID()) != null) {
         event.setNewDamage(RaidRegistry.cap(event.getNewDamage(), player.getMaxHealth()));
      }
   }

   /** The no-natural-healing twist: the slow heal of a full stomach does nothing; potions, regeneration and skills still do. */
   @SubscribeEvent
   public static void onHeal(LivingHealEvent event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() > 1.0F || player.hasEffect(MobEffects.REGENERATION)) {
         return;
      }
      Run run = inRun(player.getUUID());
      if (run != null && run.state == ACTIVE && run.roll().twist() == GateRoll.Twist.NO_NATURAL_HEALING) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onBreak(BlockEvent.BreakEvent event) {
      if (event.getPlayer() instanceof ServerPlayer player && !player.isCreative()) {
         Run run = inRun(player.getUUID());
         if (run == null ? GateSpace.is(player.level()) : !mayBreak(run.layout(), event.getPos())
            || run.stage != null && !run.stage.gate.digs(run.stage, event.getPos().subtract(run.stage.middle))) {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public static void onPlace(BlockEvent.EntityPlaceEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.isCreative()) {
         Run run = inRun(player.getUUID());
         // outside the gate's own box a block would never be wiped again
         if (run == null ? GateSpace.is(player.level()) : !run.layout().inside(event.getPos())) {
            event.setCanceled(true);
         }
      }
   }

   /** Hunters may build and dig in a gate (owner, 2026-12-25), but not take what its fight hangs on: the seal, the anchor, the Lord's chest. */
   static boolean mayBreak(GateSpace.Layout layout, BlockPos pos) {
      return layout.inside(pos) && !pos.equals(layout.chest) && !layout.seal.contains(pos) && (layout.anchor == null || pos.distManhattan(layout.anchor) > 3);
   }

   @SubscribeEvent
   public static void onExplosion(ExplosionEvent.Detonate event) {
      Level level = event.getLevel();
      if (GateSpace.is(level)) {
         event.getAffectedBlocks().clear();
         return;
      }
      for (Run run : RUNS) {
         if (run.level == level) {
            event.getAffectedBlocks().removeIf(pos -> run.layout().inside(pos));
         }
      }
   }

   /** Ender chests are shut inside; the Lord's chest opens to each hunter's own roll. */
   @SubscribeEvent
   public static void onUseBlock(PlayerInteractEvent.RightClickBlock event) {
      if (!(event.getEntity() instanceof ServerPlayer player)) {
         return;
      }
      Run run = inRun(player.getUUID());
      if (run == null) {
         return;
      }
      BlockState state = event.getLevel().getBlockState(event.getPos());
      if (state.is(Blocks.ENDER_CHEST)) {
         event.setCanceled(true);
         return;
      }
      if (run.state == EXITING && event.getPos().equals(run.layout().chest)) {
         event.setCanceled(true);
         SimpleContainer mine = run.chests.get(player.getUUID());
         if (mine != null) {
            player.openMenu(new SimpleMenuProvider((id, inventory, p) -> ChestMenu.threeRows(id, inventory, mine),
               Component.translatable("sgate.solo_leveling.chest", run.roll().lord())));
         }
      }
   }

   @SubscribeEvent
   public static void onUseItem(PlayerInteractEvent.RightClickItem event) {
      if (event.getEntity() instanceof ServerPlayer player && inRun(player.getUUID()) != null && blockedInside(event.getItemStack())) {
         event.setCanceled(true);
         Sys.overlay(player, Component.translatable("sgate.solo_leveling.blocked").withColor(0xFF5555));
      }
   }

   /** Teleport items and linked storage: anything that moves the hunter or their chests. */
   static boolean blockedInside(ItemStack stack) {
      String path = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
      return path.equals("ender_pearl") || path.equals("chorus_fruit") || path.equals("ender_chest")
         || path.contains("backpack") || path.contains("teleport") || path.contains("waystone") || path.contains("recall") || path.contains("warp");
   }

   /** Gate creatures left in the world by a crash don't come back. */
   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      Entity entity = event.getEntity();
      if (event.loadedFromDisk() && entity instanceof Mob && entity.getPersistentData().getBoolean(TAG)) {
         event.setCanceled(true);
      }
   }

   /** Tests: the area around a run, for searches. */
   static AABB box(ServerPlayer player) {
      GateSpace.Layout layout = layoutOf(player);
      return layout == null ? null : AABB.of(layout.box);
   }
}
