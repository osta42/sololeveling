package com.hollowcrown;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustColorTransitionOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.joml.Vector3f;

/**
 * The great baskets of the four beacons (docs/overhaul/WASTELAND.md, section 2a). They lie laid and unlit until {@link Clears#rest}. From then
 * on each takes fire once, by itself, when a hunter comes near and its chunk is there anyway, and is noted for the world: whoever puts one out,
 * or builds on that roof, finds it later as they left it. Nobody is told.
 */
@EventBusSubscriber(modid = HollowCrown.MODID)
public final class GreatFires {
   /** From how far a hunter wakes one and sees one: the game sends no particle beyond 512. */
   private static final double FAR = 500;
   /** For pictures only: as if the time had come. */
   private static final boolean SHOW = Boolean.getBoolean("hollowcrown.greatfires");
   private static final Vector3f GOLD = new Vector3f(1, 0.78F, 0.25F), RED = new Vector3f(0.9F, 0.22F, 0.04F);
   private static final DustColorTransitionOptions TALL = new DustColorTransitionOptions(GOLD, RED, 4), LOW = new DustColorTransitionOptions(GOLD, RED, 1.6F);
   private static final String FILE = "hollow_crown_great_fires";
   private static final SavedData.Factory<Lit> TYPE = new SavedData.Factory<>(Lit::new, (tag, registries) -> Lit.read(tag));

   private GreatFires() {
   }

   /** The beacons whose basket has had its fire, by name. */
   static final class Lit extends SavedData {
      final Set<String> done = new HashSet<>();

      static Lit of(ServerLevel level) {
         return level.getServer().overworld().getDataStorage().computeIfAbsent(TYPE, FILE);
      }

      static Lit read(CompoundTag tag) {
         Lit lit = new Lit();
         tag.getList("done", Tag.TAG_STRING).forEach(name -> lit.done.add(name.getAsString()));
         return lit;
      }

      @Override
      public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
         ListTag names = new ListTag();
         this.done.stream().sorted().forEach(name -> names.add(StringTag.valueOf(name)));
         tag.put("done", names);
         return tag;
      }

      /** What a restart of the server does: written, and read back. For the check. */
      static void again(ServerLevel level) {
         level.getServer().overworld().getDataStorage().set(FILE, read(of(level).save(new CompoundTag(), level.registryAccess())));
      }
   }

   static List<WasteSite> beacons() {
      return Places.ALL.stream().filter(s -> s.kind().equals("beacon")).toList();
   }

   /** The campfire on top of the laid wood. */
   static BlockPos top(WasteSite beacon) {
      int roof = beacon instanceof WasteBeacon b ? b.roof : WasteSiteBeaconNorthWest.ROOF;
      return new BlockPos(beacon.x, Terrain.height(beacon.x, beacon.z) + roof + 5, beacon.z);
   }

   private static boolean there(ServerLevel level, BlockPos at) {
      return level.getChunkSource().getChunkNow(at.getX() >> 4, at.getZ() >> 4) != null;
   }

   /** Whether this basket burns now; false too where its chunk is not loaded. */
   static boolean burns(ServerLevel level, WasteSite beacon) {
      BlockPos at = top(beacon);
      BlockState state = there(level, at) ? level.getBlockState(at) : Blocks.AIR.defaultBlockState();
      return state.is(Blocks.CAMPFIRE) && state.getValue(CampfireBlock.LIT);
   }

   /** Whether its time has come and gone: from then on it is a fire like any other, and hunters may do with it what they like. */
   static boolean free(ServerLevel level, WasteSite beacon) {
      return Lit.of(level).done.contains(beacon.name);
   }

   /**
    * For the quest page {@code beacons_after}: is the king at rest, and does a great basket burn within 60 blocks of this hunter?
    * Asked for each hunter by themself, so everybody near one has it.
    */
   public static boolean near(ServerPlayer player) {
      ServerLevel level = player.serverLevel();
      return WasteHostiles.ours(level) && Clears.of(level).rest
            && beacons().stream().anyMatch(b -> off(player, b) <= 60 && burns(level, b));
   }

   private static double off(ServerPlayer p, WasteSite s) {
      return Math.hypot(p.getX() - s.x - 0.5, p.getZ() - s.z - 0.5);
   }

   @SubscribeEvent
   static void onLevelTick(LevelTickEvent.Post event) {
      if (event.getLevel() instanceof ServerLevel level && level.getGameTime() % 10 == 3 && WasteHostiles.ours(level) && (SHOW || Clears.of(level).rest)) {
         look(level);
      }
   }

   static void look(ServerLevel level) {
      for (WasteSite beacon : beacons()) {
         List<ServerPlayer> near = level.getPlayers(p -> !p.isSpectator() && off(p, beacon) < FAR);
         BlockPos at = top(beacon);
         if (near.isEmpty() || !there(level, at)) {
            continue;
         }
         Lit lit = Lit.of(level);
         if ((SHOW || Clears.of(level).rest) && lit.done.add(beacon.name)) {
            lit.setDirty();
            BlockState state = level.getBlockState(at);
            if (state.is(Blocks.CAMPFIRE) && !state.getValue(CampfireBlock.LIT) && !state.getValue(CampfireBlock.WATERLOGGED)) {
               level.setBlock(at, state.setValue(CampfireBlock.LIT, true).setValue(CampfireBlock.SIGNAL_FIRE, level.getBlockState(at.below()).is(Blocks.HAY_BLOCK)), Block.UPDATE_ALL);
               level.playSound(null, at, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 3, 0.6F);
            }
         }
         if (burns(level, beacon)) {
            near.forEach(p -> sign(level, p, at, off(p, beacon)));
         }
      }
   }

   /** The fire over the basket's rim and a column of smoke above it; by night a tall steady flame for whoever is far. */
   private static void sign(ServerLevel level, ServerPlayer to, BlockPos at, double far) {
      boolean night = level.isNight();
      double x = at.getX() + 0.5, y = at.getY() + 0.4, z = at.getZ() + 0.5;
      level.sendParticles(to, ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, true, x + level.random.nextGaussian() * 0.5, y + 1.5, z + level.random.nextGaussian() * 0.5, 0, 0, 1, 0, 0.09);
      level.sendParticles(to, ParticleTypes.FLAME, true, x, y + 0.4, z, night ? 26 : 13, 0.75, 0.6, 0.75, 0.02);
      if (far < 120) {
         level.sendParticles(to, ParticleTypes.LAVA, false, x, y + 0.3, z, 1, 0.5, 0.2, 0.5, 0);
      }
      // the body of the fire, big enough to be made out from far off: gold that burns down to red, taller by night
      level.sendParticles(to, night ? TALL : LOW, true, x, y + (night ? 2.2 : 1), z, night ? 16 : 5, night ? 0.8 : 0.6, night ? 1.5 : 0.6, night ? 0.8 : 0.6, 0.02);
   }
}
