package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.component.Unbreakable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDestroyBlockEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * Who a hunter meets in the Greywaste (docs/overhaul/outer/ash-hostiles.md has the list with the reasons): the few
 * creatures of each kind of land, a small company at each place of {@link Waste#SITES} that falls once per hunter as in
 * the Citadel, and one rare elite for each land. The roaming boss is {@link WasteWanderer}. Monsters come from the pack's
 * mods, with a vanilla stand-in where a mod is missing. Solo Leveling gives each its level by the land as it appears.
 *
 * What a hunter has cleared is one 64-bit number, a bit for each company's id. AN ID IS FOR EVER once a version with it
 * is installed: never change or reuse one, only add.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
final class WasteHostiles {
   /** A monster: its id, who stands in for it in vanilla, and saved data it needs to be awake and ready ("" for none). */
   record Who(String id, EntityType<?> standIn, String key) {
   }

   static Who who(String id, EntityType<?> standIn) {
      return new Who(id, standIn, "");
   }

   /** The Graveyard's undead burn by day unless told not to; two of Cataclysm's sleep until woken. */
   static Who who(String id, EntityType<?> standIn, String key) {
      return new Who(id, standIn, key);
   }

   static final String BIC = "born_in_chaos_v1:", CA = "cataclysm:", LM = "legendary_monsters:", GY = "graveyard:", AM = "alexsmobs:", RC = "rottencreatures:", MM = "mutantmonsters:";
   static final Who DECREPIT = who(BIC + "decrepit_skeleton", EntityType.STRAY), THRASHER = who(BIC + "skeleton_thrasher", EntityType.WITHER_SKELETON), IMP = who(BIC + "bone_imp", EntityType.CAVE_SPIDER);
   static final Who HOUND = who(BIC + "dread_hound", EntityType.SPIDER), SEARED = who(BIC + "seared_spirit", EntityType.BLAZE), MUMMY = who(RC + "mummy", EntityType.HUSK), BURNED = who(RC + "burned", EntityType.HUSK);
   static final Who MINER = who(RC + "undead_miner", EntityType.HUSK), GUSTER = who(AM + "guster", EntityType.HUSK), ROLLER = who(AM + "rocky_roller", EntityType.SPIDER), VULTURE = who(AM + "soul_vulture", EntityType.SPIDER);
   static final Who GHOUL = who(GY + "ghoul", EntityType.HUSK, "canBurn=0"), REVENANT = who(GY + "revenant", EntityType.HUSK, "canBurn=0"), WRAITH = who(GY + "wraith", EntityType.STRAY, "canBurn=0");
   static final Who BLIND = who("species:ghoul", EntityType.HUSK), WOLF = who("enderzoology:dire_wolf", EntityType.SPIDER);

   // ---- everyday life

   /** One kind of meeting in a land: how often against the others, how many, who. */
   record Pack(int weight, int min, int max, Who who) {
   }

   static final Map<Integer, List<Pack>> LIFE = Map.of(
         Waste.DUNES, List.of(new Pack(5, 1, 2, MUMMY), new Pack(3, 1, 1, GUSTER)),
         Waste.RIDGES, List.of(new Pack(5, 2, 3, HOUND), new Pack(3, 1, 2, IMP)),
         Waste.CHANNELS, List.of(new Pack(4, 1, 2, BLIND), new Pack(3, 1, 1, ROLLER)),
         Waste.CRATERS, List.of(new Pack(5, 1, 2, BURNED), new Pack(2, 1, 1, SEARED)),
         Waste.FLATS, List.of(new Pack(4, 2, 3, WOLF), new Pack(3, 1, 2, VULTURE)),
         Waste.BURIED, List.of(new Pack(6, 1, 3, DECREPIT), new Pack(2, 1, 1, REVENANT)));

   /** No more than this many of the everyday creatures round one hunter. */
   private static final int LIFE_MOST = 4;
   /** Every ten seconds the chance of a new meeting: about one in a minute and a half by day, twice as many at night. */
   private static final float LIFE_DAY = 0.11F, LIFE_NIGHT = 0.22F;

   /** The rare one of each land, by Waste's numbers. */
   static final Who[] ELITES = {
         who(CA + "kobolediator", EntityType.RAVAGER, "Awaken=1"), // dunes: a desert giant with a great blade
         who(BIC + "dire_hound_leader", EntityType.RAVAGER), // ridges: the hounds' own lord
         who(MM + "mutant_skeleton", EntityType.WITHER_SKELETON), // channels: bones the water laid bare
         who(CA + "ignited_revenant", EntityType.BLAZE), // craters: the one light in the soot
         who(BIC + "nightmare_stalker", EntityType.WITHER_SKELETON), // flats: tall and black on the pale crust
         who(BIC + "supreme_bonescaller", EntityType.EVOKER)}; // buried: it calls up the lost settlement's dead
   /** Every ten seconds the chance of a land's elite, once its rest is over: about one in ten minutes there. */
   private static final float ELITE_CHANCE = 1 / 60F;
   /** Ticks a land's elite stays away after it falls: three days. */
   static final long ELITE_REST = 72000;

   // ---- the companies

   /** A guarded place: its id (0 to 63), its name in {@link Waste#SITES}, whether it stands in the chamber below, and who. */
   record Company(int id, String site, boolean below, Who... mobs) {
      Waste.Site at() {
         return Places.site(this.site);
      }

      Places.Area area() {
         return Places.Area.values()[this.id >> 6];
      }

      Component called() {
         return Component.translatable("place.hollow_crown." + this.site);
      }
   }

   /** For a named place's height: on the land there. */
   private static final int LAND = 999;
   /**
    * The standing places the builders have named (docs/overhaul/outer/ash-*.md): dx, height of the feet over the ground
    * at the site's middle or {@link #LAND}, dz. They come before the search, in this order; one that does not fit the
    * body, or where nothing is built yet, is passed over.
    */
   static final Map<String, int[][]> PLACES = Map.ofEntries(
         Map.entry("broken-arch", new int[][] {{9, LAND, 0}, {9, LAND, 33}, {30, LAND, -33}}),
         // the reaper by the bell, its wraiths beside it and behind whoever comes down the stair, then the tomb
         Map.entry("sunken-tower", new int[][] {{-6, -30, 6}, {-2, -31, 10}, {-6, -30, -11}, {-11, -29, 10}, {-4, -19, -5}}),
         Map.entry("petrified-giants", new int[][] {{8, LAND, 1}, {-36, LAND, 30}, {34, LAND, 35}, {24, LAND, 12}}),
         Map.entry("fallen-bastion", new int[][] {{14, 1, 2}, {21, 1, 0}, {-2, 1, 2}}),
         Map.entry("west-watchtower", new int[][] {{0, LAND, -12}, {10, LAND, -3}}),
         Map.entry("east-watchtower", new int[][] {{0, LAND, -10}, {4, LAND, 11}}),
         Map.entry("ash-shrine", new int[][] {{12, LAND, 0}, {0, LAND, 9}, {0, LAND, -9}}),
         Map.entry("old-crossroads", new int[][] {{-9, LAND, 6}, {8, LAND, -5}, {-7, LAND, -2}}),
         Map.entry("channel-bridge", new int[][] {{-6, LAND, 24}, {-2, LAND, 0}}),
         Map.entry("drowned-stair", new int[][] {{0, -13, 11}, {-3, -13, -5}, {-13, -13, -5}, {11, -13, -5}}),
         Map.entry("under-ruin", new int[][] {{0, -20, 9}, {9, -20, 3}, {9, -20, -8}}),
         Map.entry("stone-lift", new int[][] {{-5, -23, 0}, {-9, -23, 4}, {-11, -23, -6}, {-8, -23, 13}}),
         Map.entry("buried-arch", new int[][] {{-2, -12, -8}, {2, -12, -9}, {-9, -12, -3}, {0, -12, -1}}),
         Map.entry("rock-crack", new int[][] {{6, -24, 4}, {-8, -24, 0}, {0, -24, 9}}));

   /** A place's named spots, in the world. */
   private static List<BlockPos> named(Company c) {
      Waste.Site s = c.at();
      WasteSite own = Places.of(s.name());
      if (own != null) {
         int number = c.id - own.area.id(Places.row(own.name).firstId());
         return WastePiece.of(s).guards.stream().filter(g -> g[3] == number).map(g -> new BlockPos(g[0], g[1], g[2])).toList();
      }
      if (WasteMediumB.GUARDED.contains(s.name())) {
         return WasteMediumB.guards(s.name()).stream().map(g -> new BlockPos(g[0], g[1], g[2])).toList();
      }
      int y0 = Terrain.height(s.x(), s.z());
      return java.util.Arrays.stream(PLACES.getOrDefault(s.name(), new int[0][]))
            .map(p -> new BlockPos(s.x() + p[0], p[1] == LAND ? Terrain.height(s.x() + p[0], s.z() + p[2]) + 1 : y0 + p[1], s.z() + p[2])).toList();
   }

   static final List<Company> COMPANIES = new ArrayList<>();

   private static void company(int id, String site, boolean below, Who... mobs) {
      if (id < 0 || id >= 64 * Places.Area.values().length || COMPANIES.stream().anyMatch(c -> c.id == id)) {
         throw new IllegalArgumentException("Greywaste company id " + id);
      }
      COMPANIES.add(new Company(id, site, below, mobs));
   }

   static {
      Who sentinel = who(LM + "dune_sentinel", EntityType.VINDICATOR);
      // the great landmarks
      company(0, "broken-arch", false, who(LM + "ancient_guardian", EntityType.RAVAGER));
      company(1, "sunken-tower", false, who(GY + "reaper", EntityType.WITHER_SKELETON, "canBurn=0"), WRAITH, WRAITH);
      company(2, "petrified-giants", false, who(LM + "skeletosaurus", EntityType.RAVAGER));
      company(3, "fallen-bastion", false, who(BIC + "fallen_chaos_knight", EntityType.WITHER_SKELETON), THRASHER, THRASHER);
      // the smaller ones
      company(4, "west-watchtower", false, IMP, IMP, THRASHER);
      company(5, "east-watchtower", false, THRASHER, THRASHER);
      company(6, "ash-shrine", false, WRAITH);
      company(7, "old-crossroads", false, who(LM + "haunted_knight", EntityType.WITHER_SKELETON));
      company(8, "channel-bridge", false, who(MM + "mutant_zombie", EntityType.RAVAGER));
      company(9, "mining-works", false, MINER, MINER, MINER);
      company(10, "crater-hold", false, who(CA + "ignited_berserker", EntityType.WITHER_SKELETON), BURNED, BURNED);
      company(11, "singing-stones", false, who(LM + "wandering_eye", EntityType.WITCH), who(LM + "wandering_eye", EntityType.WITCH));
      company(12, "roofless-hall", false, sentinel, sentinel);
      // the ways down
      company(16, "drowned-stair", true, who(CA + "drowned_host", EntityType.DROWNED), who(CA + "drowned_host", EntityType.DROWNED));
      company(17, "under-ruin", true, GHOUL, GHOUL);
      company(18, "stone-lift", true, MINER, who("mowziesmobs:bluff", EntityType.VINDICATOR));
      company(19, "buried-arch", true, MUMMY, MUMMY);
      company(20, "rock-crack", true, who("undergroundworlds:black_recluse", EntityType.SPIDER), who("undergroundworlds:black_recluse", EntityType.SPIDER));
      // the rifts
      company(24, "rift-west", false, who(MM + "mutant_enderman", EntityType.ENDERMAN));
      company(25, "rift-east", false, who(LM + "endersent", EntityType.ENDERMAN), who(LM + "chorusling", EntityType.SILVERFISH), who(LM + "chorusling", EntityType.SILVERFISH));
      company(26, "rift-south", false, who(CA + "ender_golem", EntityType.ENDERMAN));
      // the places with files of their own, from 32
      for (WasteSite own : Places.ALL) {
         Places.Row row = Places.row(own.name);
         List<WasteSite.Guards> all = own.companies();
         if (all.size() > row.ids() || row.firstId() + row.ids() > 64) {
            throw new IllegalArgumentException(own.name + " has more companies than ids");
         }
         for (int i = 0; i < all.size(); i++) {
            company(own.area.id(row.firstId() + i), own.name, all.get(i).below(), all.get(i).mobs());
         }
      }
   }

   static final String CLEARED = "hc_waste_places", TAG = "hc_waste_place_", LIFE_TAG = "hc_waste_life", ELITE_TAG = "hc_waste_elite_", FALLEN = "hc_waste_fallen";
   private static final org.slf4j.Logger LOG = com.mojang.logging.LogUtils.getLogger();
   /** Companies one of whom has fallen: each is cleared once nothing of it is left. */
   private static final Set<Integer> FOUGHT = new HashSet<>();
   private static final Set<Integer> TOLD = new HashSet<>();
   /** Who was raised at each place: where the land has only just been loaded the world does not list them yet. */
   private static final Map<Integer, List<Entity>> RAISED = new HashMap<>();
   /** How many found room at each place when it was last raised. */
   private static final Map<Integer, Integer> ROOM = new HashMap<>();
   /** The floors of the chambers below, found once a hunter first comes near; empty where there is none. */
   private static final Map<Integer, List<BlockPos>> CHAMBERS = new HashMap<>();
   private static final Entity[] ELITE = new Entity[Waste.KINDS];

   private WasteHostiles() {
   }

   /** What the world remembers: how long each elite rests, and the roaming boss. */
   static final class State extends SavedData {
      final long[] eliteBack = new long[Waste.KINDS];
      /** The boss: blocks along its path, when it moves on from its rest, when it is back after its death. */
      double along;
      long restUntil, deadUntil;

      static State of(ServerLevel level) {
         return level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(State::new, State::read), "hollow_crown_waste");
      }

      private static State read(CompoundTag tag, HolderLookup.Provider registries) {
         State s = new State();
         long[] back = tag.getLongArray("eliteBack");
         System.arraycopy(back, 0, s.eliteBack, 0, Math.min(back.length, s.eliteBack.length));
         s.along = tag.getDouble("along");
         s.restUntil = tag.getLong("restUntil");
         s.deadUntil = tag.getLong("deadUntil");
         return s;
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         tag.putLongArray("eliteBack", this.eliteBack);
         tag.putDouble("along", this.along);
         tag.putLong("restUntil", this.restUntil);
         tag.putLong("deadUntil", this.deadUntil);
         return tag;
      }
   }

   // ---- shared with the boss and the check

   static boolean ours(ServerLevel level) {
      return level.dimension() == Level.OVERWORLD && HollowCrown.owns(level.getChunkSource().getGenerator());
   }

   static boolean ash(int x, int z) {
      long d = (long) x * x + (long) z * z;
      return d < 2960L * 2960 && d > 1500L * 1500 && Land.biome(x, z) == Land.B_GREYWASTE;
   }

   /** Within `more` blocks of the edge of a camp's build. */
   static boolean byCamp(double x, double z, double more) {
      for (Camps.Camp c : Camps.ALL) {
         if (Math.hypot(x - c.x(), z - c.z()) < c.size().reach + more) {
            return true;
         }
      }
      return false;
   }

   static Entity create(ServerLevel level, Who who) {
      EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(who.id)).orElse(who.standIn);
      return type.create(level);
   }

   /** Puts a creature that has its place into the world, awake and fit for the daylight. */
   static boolean enter(ServerLevel level, Entity mob, Who who, String tag, boolean stays) {
      if (mob instanceof Mob m) {
         m.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.EVENT, null);
         if (stays) {
            m.setPersistenceRequired();
         }
         boolean vanilla = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()).getNamespace().equals("minecraft");
         if (!vanilla && !who.key.isEmpty()) {
            CompoundTag saved = m.saveWithoutId(new CompoundTag());
            String[] set = who.key.split("=");
            saved.putBoolean(set[0], set[1].equals("1"));
            m.load(saved);
         }
         if (vanilla && !(m instanceof Husk) && (m instanceof Zombie || m instanceof AbstractSkeleton) && m.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            // an ash-grey hood, so the sun does not burn it
            ItemStack hood = new ItemStack(Items.LEATHER_HELMET);
            hood.set(DataComponents.DYED_COLOR, new DyedItemColor(0xB4B0A8, false));
            hood.set(DataComponents.UNBREAKABLE, new Unbreakable(false));
            m.setItemSlot(EquipmentSlot.HEAD, hood);
            m.setDropChance(EquipmentSlot.HEAD, 0);
         }
      }
      mob.addTag(tag);
      return level.addFreshEntity(mob);
   }

   /** Ash thrown up where something rises or sinks. */
   static void burst(ServerLevel level, Entity mob) {
      double w = mob.getBbWidth();
      var ash = new BlockParticleOption(ParticleTypes.BLOCK, AshLayers.ASH.get().defaultBlockState());
      level.sendParticles(ash, mob.getX(), mob.getY() + 0.3, mob.getZ(), (int) (14 + 16 * w), w * 0.6, 0.3, w * 0.6, 0.1);
      level.sendParticles(ParticleTypes.WHITE_ASH, mob.getX(), mob.getY() + 1, mob.getZ(), 30, w, 0.8, w, 0);
      level.playSound(null, mob.blockPosition(), SoundEvents.SAND_BREAK, SoundSource.HOSTILE, 1.2F, 0.6F);
   }

   /** The height of the top of what lies in a column between two heights, or NaN: something solid to stand on with air over it, and nothing that burns. */
   static double floor(ServerLevel level, int x, int z, int from, int to) {
      BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
      for (int y = from; y >= to; y--) {
         p.set(x, y, z);
         var shape = level.getBlockState(p).getCollisionShape(level, p);
         if (!shape.isEmpty()) {
            if (level.getBlockState(p).is(net.minecraft.tags.BlockTags.CAMPFIRES) || level.getBlockState(p).is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK)) {
               return Double.NaN;
            }
            double top = y + shape.max(net.minecraft.core.Direction.Axis.Y);
            p.set(x, y + 1, z);
            return level.getBlockState(p).getCollisionShape(level, p).isEmpty() && level.getFluidState(p).isEmpty() && !level.getBlockState(p).is(net.minecraft.tags.BlockTags.FIRE) ? top : Double.NaN;
         }
      }
      return Double.NaN;
   }

   /**
    * Stands a creature at a column whose floor is about `y`: on the highest ground under its feet, carried on every side
    * of them, dry, with nothing in its body and clear of `others`. The creature is left there if it fits.
    */
   static boolean fits(ServerLevel level, Entity mob, double x, double z, double y, List<Entity> others) {
      double half = mob.getBbWidth() / 2, high = -1e9, low = 1e9;
      int near = (int) Math.floor(y);
      for (int cx = (int) Math.floor(x - half); cx <= (int) Math.floor(x + half); cx++) {
         for (int cz = (int) Math.floor(z - half); cz <= (int) Math.floor(z + half); cz++) {
            double f = floor(level, cx, cz, near + 1, near - 3);
            if (Double.isNaN(f)) {
               return false;
            }
            high = Math.max(high, f);
            low = Math.min(low, f);
         }
      }
      if (high - low > 1.3 || Math.abs(high - y) > 1.6) {
         return false;
      }
      mob.moveTo(x, high + 0.01, z, level.random.nextFloat() * 360, 0);
      AABB body = mob.getBoundingBox();
      return level.noCollision(mob, body) && !level.containsAnyLiquid(body) && others.stream().noneMatch(e -> e.getBoundingBox().inflate(0.3).intersects(body));
   }

   /** How many of the 24 columns round a floor can be walked to from it: a corner behind a wall has few. */
   private static int open(ServerLevel level, int x, int z, double y) {
      int n = 0;
      for (int dx = -2; dx <= 2; dx++) {
         for (int dz = -2; dz <= 2; dz++) {
            double f = floor(level, x + dx, z + dz, (int) Math.floor(y) + 1, (int) Math.floor(y) - 2);
            n += (dx != 0 || dz != 0) && Math.abs(f - y) <= 1.05 ? 1 : 0;
         }
      }
      return n;
   }

   // ---- the companies

   /** Whether this hunter has seen this company fall. Each region has a number of its own with a bit for each. */
   static boolean cleared(Player player, Company c) {
      return (CitadelHostiles.saved(player).getLong(c.area().cleared) >> (c.id & 63) & 1) != 0;
   }

   static List<Entity> standing(ServerLevel level, Company c) {
      Waste.Site s = c.at();
      int r = s.reach() + 48, y = Terrain.height(s.x(), s.z());
      Set<Entity> all = new java.util.LinkedHashSet<>(level.getEntities((Entity) null, new AABB(s.x() - r, y - 100, s.z() - r, s.x() + r, y + 80, s.z() + r), e -> !e.isRemoved() && e.getTags().contains(TAG + c.id)));
      List<Entity> raised = RAISED.get(c.id);
      if (raised != null) {
         raised.removeIf(e -> e.isRemoved() || e.level() != level);
         all.addAll(raised);
      }
      return new ArrayList<>(all);
   }

   private static boolean near(Player p, Waste.Site s, double more) {
      return Math.hypot(p.getX() - s.x(), p.getZ() - s.z()) <= s.reach() + more;
   }

   /** Raises the company of the place a hunter has come to. */
   static void visit(ServerLevel level, ServerPlayer player) {
      for (Company c : COMPANIES) {
         Waste.Site s = c.at();
         // one being fought waits for settle(), or a fresh company would stand up between the last death and the clearing
         if (FOUGHT.contains(c.id) || !near(player, s, 4) || Math.abs(player.getY() - Terrain.height(s.x(), s.z())) > 90) {
            continue;
         }
         WasteSite own = Places.of(c.site);
         if (cleared(player, c) || own != null && !own.guarded(level)) {
            continue;
         }
         if (c.below) {
            List<BlockPos> room = chamber(level, c);
            // the hunter must be on the way down, not walking over the roof
            if (!room.isEmpty() && room.stream().noneMatch(p -> Math.abs(p.getY() - player.getY()) < 9 && Math.hypot(p.getX() - player.getX(), p.getZ() - player.getZ()) < 16)) {
               continue;
            }
         }
         List<Entity> up = standing(level, c);
         if (!up.isEmpty() && up.size() < ROOM.getOrDefault(c.id, 0) && up.stream().allMatch(Entity::isAlive)) {
            // none has fallen, yet some are missing: their chunk was put away for a moment, as when a hunter arrives by a waystone
            up.forEach(Entity::discard);
            up = List.of();
         }
         if (up.isEmpty()) {
            rouse(level, c, player);
         }
      }
   }

   /** Puts a company in its place; how many found one. */
   static int rouse(ServerLevel level, Company c, Player player) {
      List<Entity> placed = new ArrayList<>();
      List<BlockPos> named = named(c), spots = spots(level, c);
      for (Who who : c.mobs) {
         Entity mob = create(level, who);
         if (mob != null && stand(level, mob, named, spots, player, placed, c.below) && enter(level, mob, who, TAG + c.id, true)) {
            placed.add(mob);
            burst(level, mob);
         }
      }
      RAISED.put(c.id, new ArrayList<>(placed));
      ROOM.put(c.id, placed.size());
      if (placed.size() == c.mobs.length || TOLD.add(c.id)) {
         LOG.info("Greywaste company {} ({}): {} of {} placed{}", c.id, c.site, placed.size(), c.mobs.length, placed.isEmpty() ? "" : " at " + placed.get(0).blockPosition().toShortString());
      }
      if (!placed.isEmpty()) {
         for (ServerPlayer p : level.getPlayers(p -> near(p, c.at(), 12))) {
            p.displayClientMessage(Component.translatable("waste.hollow_crown.stirs", c.called()), true);
         }
      }
      return placed.size();
   }

   private static boolean stand(ServerLevel level, Entity mob, List<BlockPos> named, List<BlockPos> spots, Player player, List<Entity> placed, boolean below) {
      for (BlockPos p : named) {
         double x = p.getX() + 0.5, z = p.getZ() + 0.5, y = floor(level, p.getX(), p.getZ(), p.getY() + 1, p.getY() - 3);
         if (!Double.isNaN(y) && Math.hypot(player.getX() - x, player.getZ() - z) >= 5 && fits(level, mob, x, z, y, placed)) {
            return true;
         }
      }
      // away from the hunter, open all round and near the rest; then with less room; then anywhere it fits
      int[] away = below ? new int[] {6, 4, 3} : new int[] {12, 8, 5}, room = {20, 14, 6};
      for (int pass = 0; pass < away.length; pass++) {
         for (BlockPos p : spots) {
            double x = p.getX() + 0.5, z = p.getZ() + 0.5;
            if (Math.hypot(player.getX() - x, player.getZ() - z) < away[pass] || pass < 2 && !placed.isEmpty() && placed.get(0).distanceToSqr(x, placed.get(0).getY(), z) > 144) {
               continue;
            }
            double y = floor(level, p.getX(), p.getZ(), p.getY() + 1, p.getY() - 3);
            if (!Double.isNaN(y) && fits(level, mob, x, z, y, placed) && open(level, p.getX(), p.getZ(), y) >= room[pass]) {
               return true;
            }
         }
      }
      return false;
   }

   /** Where a company may stand, where no named place fits, best first: the chamber's floor, else the ground round the site's middle. */
   private static List<BlockPos> spots(ServerLevel level, Company c) {
      Waste.Site s = c.at();
      List<BlockPos> spots = new ArrayList<>();
      if (c.below && !chamber(level, c).isEmpty()) {
         spots.addAll(chamber(level, c));
         return spots;
      }
      int r = (int) (s.reach() * 0.7);
      Map<BlockPos, Double> order = new HashMap<>();
      for (int dx = -r; dx <= r; dx++) {
         for (int dz = -r; dz <= r; dz++) {
            double d = Math.hypot(dx, dz);
            if (d <= r) {
               // up to four over the bare land: a paved floor, a low plinth, not a roof
               order.put(new BlockPos(s.x() + dx, Terrain.height(s.x() + dx, s.z() + dz) + 4, s.z() + dz), d + 9 * level.random.nextDouble());
            }
         }
      }
      order.entrySet().stream().sorted(Map.Entry.comparingByValue()).forEach(e -> spots.add(e.getKey()));
      // look down from a little above: the land may be dug into there
      return spots.stream().map(p -> {
         double y = floor(level, p.getX(), p.getZ(), p.getY(), p.getY() - 12);
         return Double.isNaN(y) ? p : new BlockPos(p.getX(), (int) Math.ceil(y), p.getZ());
      }).toList();
   }

   /**
    * The floor of the chamber beneath a way down: round its named places, else its chests, else wherever there is roofed floor
    * well under the land. Looked for once.
    */
   static List<BlockPos> chamber(ServerLevel level, Company c) {
      List<BlockPos> known = CHAMBERS.get(c.id);
      if (known != null) {
         return known;
      }
      Waste.Site s = c.at();
      int r = s.reach();
      if (!level.hasChunksAt(s.x() - r, s.z() - r, s.x() + r, s.z() + r)) {
         return Places.of(c.site) != null ? named(c) : List.of(); // a large place is seldom loaded whole; its own file names the spots
      }
      List<BlockPos> chests = new ArrayList<>(), found = new ArrayList<>();
      for (BlockPos p : named(c)) {
         if (!Double.isNaN(floor(level, p.getX(), p.getZ(), p.getY(), p.getY() - 2)) && level.getBlockState(p.above()).getCollisionShape(level, p.above()).isEmpty() && !level.canSeeSky(p)) {
            chests.add(p);
         }
      }
      boolean told = !chests.isEmpty();
      for (int cx = s.x() - r >> 4; cx <= s.x() + r >> 4; cx++) {
         for (int cz = s.z() - r >> 4; cz <= s.z() + r >> 4; cz++) {
            for (BlockPos p : level.getChunk(cx, cz).getBlockEntities().keySet()) {
               if (!told && Math.abs(p.getX() - s.x()) <= r && Math.abs(p.getZ() - s.z()) <= r && p.getY() < Terrain.height(p.getX(), p.getZ()) - 4
                     && BuiltInRegistries.BLOCK.getKey(level.getBlockState(p).getBlock()).getPath().contains("chest")) {
                  chests.add(p.immutable());
               }
            }
         }
      }
      for (int x = s.x() - r; x <= s.x() + r; x++) {
         for (int z = s.z() - r; z <= s.z() + r; z++) {
            int px = x, pz = z;
            if (!chests.isEmpty() && chests.stream().noneMatch(p -> Math.max(Math.abs(p.getX() - px), Math.abs(p.getZ() - pz)) <= 8)) {
               continue;
            }
            BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
            boolean air = false;
            for (int y = Terrain.height(x, z) - 4; y > 20; y--) {
               p.set(x, y, z);
               boolean clear = level.getBlockState(p).getCollisionShape(level, p).isEmpty();
               if (!clear && air && !level.canSeeSky(p.above()) && level.getFluidState(p.above()).isEmpty()) {
                  int floor = y + 1;
                  if (chests.isEmpty() || chests.stream().anyMatch(q -> Math.abs(q.getY() - floor) <= 3 && Math.max(Math.abs(q.getX() - px), Math.abs(q.getZ() - pz)) <= 8)) {
                     found.add(new BlockPos(x, floor, z));
                  }
               }
               air = clear;
            }
         }
      }
      java.util.Collections.shuffle(found, new java.util.Random(level.random.nextLong()));
      List<BlockPos> room = found.size() < 9 ? List.of() : List.copyOf(found); // a crack is not a chamber
      CHAMBERS.put(c.id, room);
      return room;
   }

   /** Clears a fought place for the hunters near it once its whole company is gone; true when there is nothing more to wait for. */
   private static boolean settle(ServerLevel level, Company c) {
      List<ServerPlayer> near = level.getPlayers(p -> !p.isSpectator() && near(p, c.at(), 48));
      if (near.isEmpty()) {
         return true;
      }
      // the great ones lie dying for up to a quarter of a minute: a hunter who walks off meanwhile has cleared the place all the same
      if (standing(level, c).stream().anyMatch(e -> e.isAlive() || !e.getTags().contains(FALLEN))) {
         return false;
      }
      for (ServerPlayer player : near) {
         CompoundTag saved = CitadelHostiles.saved(player);
         saved.putLong(c.area().cleared, saved.getLong(c.area().cleared) | 1L << (c.id & 63));
         player.displayClientMessage(Component.translatable("waste.hollow_crown.cleared", c.called()), false);
      }
      return true;
   }

   private static Company byId(int id) {
      return COMPANIES.stream().filter(c -> c.id == id).findFirst().orElse(null);
   }

   // ---- everyday life and the elites

   /** A place out of the hunters' reach for something of this land to rise from the ash, or null. */
   static BlockPos wild(ServerLevel level, Player player, RandomSource random) {
      double a = random.nextDouble() * Math.PI * 2, d = 46 + random.nextInt(34);
      int x = (int) Math.floor(player.getX() + d * Math.cos(a)), z = (int) Math.floor(player.getZ() + d * Math.sin(a));
      return wild(level, x, z) ? new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z) : null;
   }

   /** Open ash that is nobody's: not by a camp, a place, a hunter, a light, or anything built. */
   static boolean wild(ServerLevel level, int x, int z) {
      if (!ash(x, z) || byCamp(x, z, 50) || Waste.near(x, z, 14) || LordGround.fought(x, z, 90) || !level.isPositionEntityTicking(new BlockPos(x, 64, z))) {
         return false;
      }
      BlockPos p = new BlockPos(x, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z);
      return Math.abs(p.getY() - 1 - Terrain.height(x, z)) <= 2 && level.getBrightness(LightLayer.BLOCK, p) == 0
            && level.getPlayers(q -> !q.isSpectator() && Math.hypot(q.getX() - x, q.getZ() - z) < 32).isEmpty();
   }

   /** A stray so many blocks inside a place is gone; nearer its edge it turns back. */
   static final int QUIET_DEEP = 10;
   /** The everyday creatures and elites that are about, to be kept out of the places. */
   private static final Set<Mob> STRAYS = new HashSet<>();

   /** The place of the ash whose edge is nearest, or null while none is built. Places with a file of their own only: the old ones have no more than a wall or two. */
   private static WasteSite nearest(double x, double z) {
      WasteSite best = null;
      double least = 1e9;
      for (WasteSite s : Places.ALL) {
         double d = Math.hypot(x - s.x, z - s.z) - s.reach;
         if (s.area == Places.Area.ASH && d < least) {
            least = d;
            best = s;
         }
      }
      return best;
   }

   /** Blocks to the edge of the nearest place of the ash, less than 0 inside. */
   static double toPlace(double x, double z) {
      WasteSite s = nearest(x, z);
      return s == null ? 1e9 : Math.hypot(x - s.x, z - s.z) - s.reach;
   }

   /** The everyday creatures and elites, of the ash and of the valley: they are nobody to those who keep a place. */
   static boolean everyday(Entity e) {
      return e != null && e.getTags().stream().anyMatch(t -> t.equals(LIFE_TAG) || t.startsWith(ELITE_TAG) || t.equals(ValeHostiles.LIFE) || t.startsWith(ValeHostiles.ELITE));
   }

   /** Once a second: the places have guards of their own. Who strays over an edge lets go of its hunter and turns back; deep inside it sinks away. */
   private static void keepOff(ServerLevel level) {
      STRAYS.removeIf(m -> m.isRemoved() || m.level() != level);
      for (Mob m : List.copyOf(STRAYS)) {
         double in = m.isAlive() ? toPlace(m.getX(), m.getZ()) : 1;
         if (in < -QUIET_DEEP) {
            burst(level, m);
            m.discard();
         } else if (in < 0) {
            WasteSite s = nearest(m.getX(), m.getZ());
            double dx = m.getX() - s.x, dz = m.getZ() - s.z, d = Math.max(0.1, Math.hypot(dx, dz));
            int x = (int) Math.floor(m.getX() + 16 * dx / d), z = (int) Math.floor(m.getZ() + 16 * dz / d);
            m.setTarget(null);
            m.getNavigation().moveTo(x + 0.5, Terrain.height(x, z) + 1, z + 0.5, 1.1);
         }
      }
   }

   static int alive(ServerLevel level, Player player) {
      return level.getEntities((Entity) null, player.getBoundingBox().inflate(100, 80, 100), e -> e.isAlive() && e.getTags().contains(LIFE_TAG)).size();
   }

   /** A few creatures of the land rise from the ash at a spot; how many. */
   static int life(ServerLevel level, BlockPos at, RandomSource random) {
      List<Pack> packs = LIFE.get(Waste.land(at.getX(), at.getZ()));
      int roll = random.nextInt(packs.stream().mapToInt(Pack::weight).sum()), i = 0;
      while ((roll -= packs.get(i).weight) >= 0) {
         i++;
      }
      Pack pack = packs.get(i);
      List<Entity> placed = new ArrayList<>();
      int count = pack.min + random.nextInt(pack.max - pack.min + 1);
      for (int k = 0; k < count * 4 && placed.size() < count; k++) {
         Entity mob = create(level, pack.who);
         int x = at.getX() + random.nextInt(9) - 4, z = at.getZ() + random.nextInt(9) - 4;
         if (mob != null && wild(level, x, z) && fits(level, mob, x + 0.5, z + 0.5, level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), placed) && enter(level, mob, pack.who, LIFE_TAG, false)) {
            placed.add(mob);
            burst(level, mob);
         }
      }
      return placed.size();
   }

   /** The land's elite, if its rest is over and it is not about already. */
   static Entity elite(ServerLevel level, BlockPos at) {
      int land = Waste.land(at.getX(), at.getZ());
      if (ELITE[land] != null && !ELITE[land].isRemoved() || State.of(level).eliteBack[land] > level.getGameTime()) {
         return null;
      }
      Entity mob = create(level, ELITES[land]);
      if (mob == null || !fits(level, mob, at.getX() + 0.5, at.getZ() + 0.5, at.getY(), List.of()) || !enter(level, mob, ELITES[land], ELITE_TAG + land, true)) {
         return null;
      }
      burst(level, mob);
      level.playSound(null, mob.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.HOSTILE, 5, 0.6F);
      return ELITE[land] = mob;
   }

   @SubscribeEvent
   static void onPlayerTick(PlayerTickEvent.Post event) {
      if (!(event.getEntity() instanceof ServerPlayer player) || player.tickCount % 20 != 11 || player.isSpectator()) {
         return;
      }
      ServerLevel level = player.serverLevel();
      double r = Math.hypot(player.getX(), player.getZ());
      if (r > 3000 || level.getDifficulty() == Difficulty.PEACEFUL || !ours(level)) {
         return;
      }
      visit(level, player);
      if (r < 1450 || player.tickCount % 200 != 11 || toPlace(player.getX(), player.getZ()) < 0) {
         return;
      }
      RandomSource random = level.random;
      boolean life = random.nextFloat() < (level.isDay() ? LIFE_DAY : LIFE_NIGHT), elite = random.nextFloat() < ELITE_CHANCE;
      if (!life && !elite || player.getY() < level.getHeight(Heightmap.Types.MOTION_BLOCKING, player.getBlockX(), player.getBlockZ()) - 12) {
         return;
      }
      for (int i = 0; i < 6; i++) {
         BlockPos at = wild(level, player, random);
         if (at != null && (elite && elite(level, at) != null || life && alive(level, player) < LIFE_MOST && life(level, at, random) > 0)) {
            return;
         }
      }
   }

   private static final net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> GREYWASTE = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME,
         ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, Land.BIOMES[Land.B_GREYWASTE])),
         SPRING = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.BIOME, ResourceLocation.fromNamespaceAndPath(HollowCrown.MODID, Land.BIOMES[Land.B_SPRING]));
   /** The land's height at the middle of each chunk asked for: this is asked many times a tick. */
   private static final it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap GROUND = new it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap();

   private static int ground(BlockPos p) {
      if (GROUND.size() > 4096) {
         GROUND.clear();
      }
      return GROUND.computeIfAbsent(net.minecraft.world.level.ChunkPos.asLong(p), c -> Terrain.height((p.getX() & -16) + 8, (p.getZ() & -16) + 8));
   }

   /**
    * The game's own spawning keeps out of the open ash, whatever other mods add: what walks there is chosen above. Under
    * the ground the lost miners and old bones join the biome's short list.
    */
   @SubscribeEvent
   static void onPotentialSpawns(LevelEvent.PotentialSpawns event) {
      BlockPos p = event.getPos();
      long far = (long) p.getX() * p.getX() + (long) p.getZ() * p.getZ();
      if (event.getMobCategory() != MobCategory.MONSTER || far > 3000L * 3000 || far < 1450L * 1450 || !(event.getLevel() instanceof ServerLevel level) || !ours(level)) {
         return;
      }
      if (level.getBiome(p).is(SPRING)) {
         List.copyOf(event.getSpawnerDataList()).forEach(event::removeSpawnerData); // the terraces mean nobody harm, above or below
         return;
      }
      if (!level.getBiome(p).is(GREYWASTE)) {
         return;
      }
      if (p.getY() > ground(p) - 16 || toPlace(p.getX(), p.getZ()) < 0) { // nor in the cellars of a place, which has its own guards
         List.copyOf(event.getSpawnerDataList()).forEach(event::removeSpawnerData);
         return;
      }
      for (Who who : List.of(MINER, DECREPIT)) {
         BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.parse(who.id)).ifPresent(type -> event.addSpawnerData(new MobSpawnSettings.SpawnerData(type, 40, 1, 2)));
      }
   }

   @SubscribeEvent
   static void onLevelTick(LevelTickEvent.Post event) {
      if (!(event.getLevel() instanceof ServerLevel level) || level.dimension() != Level.OVERWORLD) {
         return;
      }
      long time = level.getGameTime();
      if (time % 20 == 13 && !FOUGHT.isEmpty()) {
         FOUGHT.removeIf(id -> settle(level, byId(id)));
      }
      if (time % 20 == 3 && !STRAYS.isEmpty()) {
         keepOff(level);
      }
      if (time % 100 != 57 || !ours(level)) {
         return;
      }
      // nobody near any more: what stands there goes, and comes back whole when a hunter returns
      for (Company c : COMPANIES) {
         Waste.Site s = c.at();
         if (level.hasChunk(s.x() >> 4, s.z() >> 4) && level.getPlayers(p -> !p.isSpectator() && near(p, s, 72)).isEmpty()) {
            standing(level, c).stream().filter(e -> e.isAlive()).forEach(Entity::discard);
         }
      }
      for (int i = 0; i < ELITE.length; i++) {
         Entity e = ELITE[i];
         if (e != null && (e.isRemoved() || level.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(e) < 160 * 160).isEmpty() || byCamp(e.getX(), e.getZ(), 30))) {
            if (e.isAlive()) {
               e.discard();
            }
            ELITE[i] = null;
         }
      }
   }

   private static boolean kept(Entity e) {
      return e.getTags().stream().anyMatch(t -> t.startsWith(TAG) || t.startsWith(ELITE_TAG) || t.equals(WasteWanderer.TAG) || t.startsWith(LordGround.TAG));
   }

   /** One saved with its chunk does not come back wounded or twice: a whole one appears instead. */
   @SubscribeEvent
   static void onJoin(EntityJoinLevelEvent event) {
      if (event.loadedFromDisk() && !event.getLevel().isClientSide() && kept(event.getEntity())) {
         event.setCanceled(true);
      } else if (event.getEntity() instanceof Mob m && event.getLevel() instanceof ServerLevel level && level.dimension() == Level.OVERWORLD
            && m.getTags().stream().anyMatch(t -> t.equals(LIFE_TAG) || t.startsWith(ELITE_TAG))) {
         STRAYS.add(m);
      }
   }

   /** Hunters build and mine in the Greywaste, and its ruins must last: none of these creatures breaks a block. */
   @SubscribeEvent
   static void onGrief(EntityMobGriefingEvent event) {
      if (event.getEntity() != null && (kept(event.getEntity()) || event.getEntity().getTags().contains(LIFE_TAG))) {
         event.setCanGrief(false);
      }
   }

   @SubscribeEvent
   static void onDestroy(LivingDestroyBlockEvent event) {
      if (kept(event.getEntity()) || event.getEntity().getTags().contains(LIFE_TAG)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   static void onDeath(LivingDeathEvent event) {
      Entity dead = event.getEntity();
      if (!(dead.level() instanceof ServerLevel level)) {
         return;
      }
      for (String tag : List.copyOf(dead.getTags())) {
         if (tag.equals(WasteWanderer.TAG)) {
            WasteWanderer.fallen(level, dead);
         } else if (tag.startsWith(ELITE_TAG)) {
            State state = State.of(level);
            state.eliteBack[Integer.parseInt(tag.substring(ELITE_TAG.length()))] = level.getGameTime() + ELITE_REST;
            state.setDirty();
         } else if (tag.startsWith(TAG) && byId(Integer.parseInt(tag.substring(TAG.length()))) != null) {
            FOUGHT.add(Integer.parseInt(tag.substring(TAG.length())));
            dead.addTag(FALLEN);
         }
      }
   }

   @SubscribeEvent
   static void onStopped(ServerStoppedEvent event) {
      FOUGHT.clear();
      RAISED.clear();
      ROOM.clear();
      CHAMBERS.clear();
      java.util.Arrays.fill(ELITE, null);
      WasteWanderer.forget();
      LordGround.forget();
   }
}
