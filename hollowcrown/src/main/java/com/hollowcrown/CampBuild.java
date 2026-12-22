package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.CrossCollisionBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The 28 camps (docs/CAMP_DESIGN.md, look locked 2026-12-17, all camps 2026-12-20): the hunters' old expedition
 * camps, overrun. Four sizes grow inward with the garrison (Camps.Size): a ring of stakes at the edge, a palisade in
 * the Greywaste and at the mountains' foot, bank, ditch, palisade and gate towers part-way and at the valleys' mouths,
 * and pale stone against the palace wall at its four gates. Each is built in its region's blocks (Style). Every camp
 * keeps the same parts for its size, but no two read alike (owner's form, 2026-12-21; overhaul 2026-12-22): the
 * camp's site (Camps.Site) opens the wall to a riverbank or a cliff, swaps it for stakes and a lookout on a hilltop,
 * or stands old masonry in for part of it; the tents come in three arrangements; the plan may be mirrored, the breach
 * and the torn and long tents move. In the middle of each stands the waygate, an arch of old tuff, older than the camp.
 *
 * <p>Generation lays a camp as it stands abandoned: hearth cold, waygate dark, no banners. Two calls change it in a
 * running world (Solo Leveling makes them by reflection): {@link #dress} hangs the garrison's banners and trophies
 * in its family's colour and lights its fire; {@link #secure} takes them down, lights the waygate (keystone, cyan
 * braziers, a glow in the opening) and the camp's own fire. Banners and skulls are only ever placed at run time,
 * because they need block entities. Everything is a pure function of the camp, the same in every world.
 */
public final class CampBuild {

   private static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final BlockState BARREL = Blocks.BARREL.defaultBlockState(), HAY = Blocks.HAY_BLOCK.defaultBlockState();
   private static final BlockState COBWEB = Blocks.COBWEB.defaultBlockState(), LANTERN = Blocks.LANTERN.defaultBlockState();
   private static final BlockState LECTERN = Blocks.LECTERN.defaultBlockState(), STONE = Blocks.STONE.defaultBlockState();
   private static final BlockState BROWN_C = Blocks.BROWN_CARPET.defaultBlockState();
   // the inner camps' own pieces
   private static final BlockState BONE = Blocks.BONE_BLOCK.defaultBlockState(), CARVED = Blocks.CARVED_PUMPKIN.defaultBlockState();
   private static final BlockState MAGMA = Blocks.MAGMA_BLOCK.defaultBlockState(), ANVIL = Blocks.DAMAGED_ANVIL.defaultBlockState();
   private static final BlockState CAULDRON = Blocks.CAULDRON.defaultBlockState(), COAL = Blocks.COAL_BLOCK.defaultBlockState();
   private static final BlockState RAW_IRON = Blocks.RAW_IRON_BLOCK.defaultBlockState(), IRON_BARS = Blocks.IRON_BARS.defaultBlockState();
   private static final BlockState IRON = Blocks.IRON_BLOCK.defaultBlockState(), BOLT = Blocks.LIGHTNING_ROD.defaultBlockState();
   private static final BlockState BLACKSTONE = Blocks.BLACKSTONE.defaultBlockState(), BASALT = Blocks.POLISHED_BASALT.defaultBlockState();
   private static final BlockState POLISHED_BLACK = Blocks.POLISHED_BLACKSTONE.defaultBlockState(), CHISELED_BLACK = Blocks.CHISELED_POLISHED_BLACKSTONE.defaultBlockState();
   private static final BlockState SAND = Blocks.SAND.defaultBlockState(), GRAVEL = Blocks.GRAVEL.defaultBlockState();
   private static final BlockState BROWN_WOOL = Blocks.BROWN_WOOL.defaultBlockState();
   private static final BlockState IRON_ORE = Blocks.IRON_ORE.defaultBlockState(), COAL_ORE = Blocks.COAL_ORE.defaultBlockState();
   /** How far past its own reach a camp's landing or mine may run: Marks places a camp's blocks this far out. */
   static final int OUTWORKS = 16;
   // old masonry of the kingdom, for the camps pitched in ruins
   private static final BlockState OLD_BRICKS = Blocks.STONE_BRICKS.defaultBlockState(), OLD_MOSSY = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
   private static final BlockState OLD_CRACKED = Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), OLD_COBBLE = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
   private static final BlockState LADDER = Blocks.LADDER.defaultBlockState();
   // the waygate: old tuff, the same everywhere
   private static final BlockState TUFF_BRICKS = Blocks.TUFF_BRICKS.defaultBlockState(), RUNE = Blocks.CHISELED_TUFF_BRICKS.defaultBlockState();
   private static final BlockState POLISHED_TUFF = Blocks.POLISHED_TUFF.defaultBlockState(), CHISELED_TUFF = Blocks.CHISELED_TUFF.defaultBlockState();
   private static final BlockState TUFF_STAIRS = Blocks.TUFF_BRICK_STAIRS.defaultBlockState(), TUFF_SLAB = Blocks.TUFF_BRICK_SLAB.defaultBlockState();
   private static final BlockState MOSSY_TUFF = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
   private static final BlockState COLD_BRAZIER = Blocks.SOUL_CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false);
   private static final BlockState COLD_HEARTH = Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false);

   // ---------------------------------------------------------------- the regions' blocks

   /** A camp's blocks: the ground, the wood, the canvas and the elite's pavilion, in its region's materials. */
   static final class Style implements Cloneable {
      BlockState top, trodA, trodB, patch, path, pathAlt, under;
      /** Plants (or snow) on the open ground, and on the bank's outer steps; null for none. */
      BlockState floraA, floraB, tuftA, tuftB;
      BlockState bankTop, bed, bog;
      /** The ditch's water (or ice); null for a dry ditch. */
      BlockState ditch, ditchFlora;
      BlockState log, logAlt, logOld, fence, planks, slab, stairs, roofUpper, beam, trapdoor;
      BlockState cloth, clothWorn, clothStairs, clothWornStairs, clothSlab, clothWornSlab;
      BlockState pav, pavStairs, pavSlab, pavAltStairs, pavAltSlab, crest, carpet;
      BlockState hearthA, hearthB, hearthSlab;
      /** The palace-gate camps' pale stone wall. */
      BlockState wallA, wallB, wallCap;

      Style with(Consumer<Style> change) {
         try {
            Style copy = (Style) this.clone();
            change.accept(copy);
            return copy;
         } catch (CloneNotSupportedException e) {
            throw new IllegalStateException(e);
         }
      }
   }

   private static BlockState b(Block block) {
      return block.defaultBlockState();
   }

   /** The valleys' mouths, in autumn: spruce, aged canvas, a red pavilion, a wet ditch. Verdant Mouth was the first. */
   static final Style VALLEY = new Style();

   static {
      Style s = VALLEY;
      s.top = b(Blocks.GRASS_BLOCK);
      s.trodA = b(Blocks.COARSE_DIRT);
      s.trodB = b(Blocks.ROOTED_DIRT);
      s.patch = b(Blocks.PODZOL);
      s.path = b(Blocks.DIRT_PATH);
      s.pathAlt = b(Blocks.DIRT_PATH);
      s.under = b(Blocks.DIRT);
      s.floraA = b(Blocks.MOSS_CARPET);
      s.floraB = b(Blocks.FERN);
      s.tuftA = b(Blocks.SHORT_GRASS);
      s.tuftB = b(Blocks.FERN);
      s.bankTop = b(Blocks.GRASS_BLOCK);
      s.bed = b(Blocks.MUD);
      s.bog = b(Blocks.MUD);
      s.ditch = b(Blocks.WATER);
      s.ditchFlora = b(Blocks.LILY_PAD);
      s.log = b(Blocks.SPRUCE_LOG);
      s.logAlt = b(Blocks.STRIPPED_SPRUCE_LOG);
      s.logOld = b(Blocks.DARK_OAK_LOG);
      s.fence = b(Blocks.SPRUCE_FENCE);
      s.planks = b(Blocks.SPRUCE_PLANKS);
      s.slab = b(Blocks.SPRUCE_SLAB);
      s.stairs = b(Blocks.SPRUCE_STAIRS);
      s.roofUpper = b(Blocks.DARK_OAK_STAIRS);
      s.beam = b(Blocks.STRIPPED_DARK_OAK_LOG);
      s.trapdoor = b(Blocks.SPRUCE_TRAPDOOR);
      s.cloth = b(Blocks.SMOOTH_SANDSTONE);
      s.clothWorn = b(Blocks.SANDSTONE);
      s.clothStairs = b(Blocks.SMOOTH_SANDSTONE_STAIRS);
      s.clothWornStairs = b(Blocks.SANDSTONE_STAIRS);
      s.clothSlab = b(Blocks.SMOOTH_SANDSTONE_SLAB);
      s.clothWornSlab = b(Blocks.SANDSTONE_SLAB);
      s.pav = b(Blocks.SMOOTH_RED_SANDSTONE);
      s.pavStairs = b(Blocks.SMOOTH_RED_SANDSTONE_STAIRS);
      s.pavSlab = b(Blocks.SMOOTH_RED_SANDSTONE_SLAB);
      s.pavAltStairs = b(Blocks.RED_SANDSTONE_STAIRS);
      s.pavAltSlab = b(Blocks.RED_SANDSTONE_SLAB);
      s.crest = b(Blocks.CHISELED_RED_SANDSTONE);
      s.carpet = b(Blocks.RED_CARPET);
      s.hearthA = b(Blocks.COBBLESTONE);
      s.hearthB = b(Blocks.MOSSY_COBBLESTONE);
      s.hearthSlab = b(Blocks.COBBLESTONE_SLAB);
      s.wallA = b(Blocks.STONE_BRICKS);
      s.wallB = b(Blocks.CRACKED_STONE_BRICKS);
      s.wallCap = b(Blocks.STONE_BRICK_SLAB);
   }

   /** The Greywaste: charred dark wood on ash, grey canvas, a slate-dark pavilion. */
   static final Style GREY = VALLEY.with(s -> {
      s.top = b(Blocks.LIGHT_GRAY_CONCRETE_POWDER);
      s.trodA = b(Blocks.GRAVEL);
      s.trodB = b(Blocks.COARSE_DIRT);
      s.patch = b(Blocks.GRAY_CONCRETE_POWDER);
      s.path = b(Blocks.GRAVEL);
      s.pathAlt = b(Blocks.COARSE_DIRT);
      s.under = b(Blocks.TUFF);
      s.floraA = null;
      s.floraB = b(Blocks.DEAD_BUSH);
      s.tuftA = b(Blocks.DEAD_BUSH);
      s.tuftB = null;
      s.bankTop = b(Blocks.COARSE_DIRT);
      s.ditch = null;
      s.ditchFlora = null;
      s.bed = b(Blocks.GRAVEL);
      s.bog = b(Blocks.COARSE_DIRT);
      s.log = b(Blocks.DARK_OAK_LOG);
      s.logAlt = b(Blocks.SPRUCE_LOG);
      s.logOld = b(Blocks.STRIPPED_DARK_OAK_LOG);
      s.fence = b(Blocks.DARK_OAK_FENCE);
      s.planks = b(Blocks.DARK_OAK_PLANKS);
      s.slab = b(Blocks.DARK_OAK_SLAB);
      s.stairs = b(Blocks.DARK_OAK_STAIRS);
      s.roofUpper = b(Blocks.DEEPSLATE_TILE_STAIRS);
      s.trapdoor = b(Blocks.DARK_OAK_TRAPDOOR);
      s.cloth = b(Blocks.POLISHED_ANDESITE);
      s.clothWorn = b(Blocks.ANDESITE);
      s.clothStairs = b(Blocks.POLISHED_ANDESITE_STAIRS);
      s.clothWornStairs = b(Blocks.ANDESITE_STAIRS);
      s.clothSlab = b(Blocks.POLISHED_ANDESITE_SLAB);
      s.clothWornSlab = b(Blocks.ANDESITE_SLAB);
      s.pav = b(Blocks.DEEPSLATE_TILES);
      s.pavStairs = b(Blocks.DEEPSLATE_TILE_STAIRS);
      s.pavSlab = b(Blocks.DEEPSLATE_TILE_SLAB);
      s.pavAltStairs = b(Blocks.POLISHED_DEEPSLATE_STAIRS);
      s.pavAltSlab = b(Blocks.POLISHED_DEEPSLATE_SLAB);
      s.crest = b(Blocks.CHISELED_DEEPSLATE);
      s.carpet = b(Blocks.GRAY_CARPET);
      s.hearthA = b(Blocks.COBBLED_DEEPSLATE);
      s.hearthB = b(Blocks.BLACKSTONE);
      s.hearthSlab = b(Blocks.COBBLED_DEEPSLATE_SLAB);
   });

   /** The Greywaste at Frost's foot: snow over the ash. */
   static final Style GREY_FROST = GREY.with(s -> {
      s.top = b(Blocks.SNOW_BLOCK);
      s.patch = b(Blocks.LIGHT_GRAY_CONCRETE_POWDER);
      s.floraA = b(Blocks.SNOW);
      s.floraB = null;
      s.tuftA = b(Blocks.SNOW);
   });

   /** The Greywaste at Ember's foot: cinder and soot. */
   static final Style GREY_EMBER = GREY.with(s -> {
      s.top = b(Blocks.GRAY_CONCRETE_POWDER);
      s.trodA = b(Blocks.BLACK_CONCRETE_POWDER);
      s.patch = b(Blocks.SMOOTH_BASALT);
   });

   /** The Greywaste at Verdant's foot: grass and moss creeping over the ash. */
   static final Style GREY_VERDANT = GREY.with(s -> {
      s.top = b(Blocks.GRASS_BLOCK);
      s.trodB = b(Blocks.GRAVEL);
      s.trodA = b(Blocks.COARSE_DIRT);
      s.patch = b(Blocks.MOSS_BLOCK);
      s.under = b(Blocks.DIRT);
      s.floraA = b(Blocks.SHORT_GRASS);
      s.floraB = b(Blocks.FERN);
      s.tuftA = b(Blocks.SHORT_GRASS);
   });

   /** The grey Range on the Pass: stony turf, otherwise the valley's camp. */
   static final Style RANGE = VALLEY.with(s -> {
      s.trodA = b(Blocks.GRAVEL);
      s.trodB = b(Blocks.COARSE_DIRT);
      s.patch = b(Blocks.ANDESITE);
      s.path = b(Blocks.GRAVEL);
      s.pathAlt = b(Blocks.COARSE_DIRT);
      s.floraA = b(Blocks.SHORT_GRASS);
   });

   /** Frost: snow, spruce, tents of hide, a timber pavilion hung with furs, a frozen ditch. */
   static final Style FROST = VALLEY.with(s -> {
      s.top = b(Blocks.SNOW_BLOCK);
      s.trodA = b(Blocks.GRAVEL);
      s.trodB = b(Blocks.COARSE_DIRT);
      s.patch = b(Blocks.STONE);
      s.path = b(Blocks.GRAVEL);
      s.pathAlt = b(Blocks.COARSE_DIRT);
      s.under = b(Blocks.STONE);
      s.floraA = b(Blocks.SNOW);
      s.floraB = null;
      s.tuftA = b(Blocks.SNOW);
      s.tuftB = null;
      s.bankTop = b(Blocks.SNOW_BLOCK);
      s.ditch = b(Blocks.ICE);
      s.ditchFlora = null;
      s.bed = b(Blocks.GRAVEL);
      s.bog = b(Blocks.PACKED_ICE);
      s.cloth = b(Blocks.MUD_BRICKS);
      s.clothWorn = b(Blocks.SMOOTH_SANDSTONE);
      s.clothStairs = b(Blocks.MUD_BRICK_STAIRS);
      s.clothWornStairs = b(Blocks.SMOOTH_SANDSTONE_STAIRS);
      s.clothSlab = b(Blocks.MUD_BRICK_SLAB);
      s.clothWornSlab = b(Blocks.SMOOTH_SANDSTONE_SLAB);
      s.pav = b(Blocks.SPRUCE_PLANKS);
      s.pavStairs = b(Blocks.SPRUCE_STAIRS);
      s.pavSlab = b(Blocks.SPRUCE_SLAB);
      s.pavAltStairs = b(Blocks.DARK_OAK_STAIRS);
      s.pavAltSlab = b(Blocks.DARK_OAK_SLAB);
      s.crest = b(Blocks.BONE_BLOCK);
      s.carpet = b(Blocks.WHITE_CARPET);
      s.hearthB = b(Blocks.STONE);
   });

   /** Ember: blackstone and basalt, red canvas, a black pavilion, a dry ditch glowing with magma. */
   static final Style EMBER = VALLEY.with(s -> {
      s.top = b(Blocks.SMOOTH_BASALT);
      s.trodA = b(Blocks.GRAY_CONCRETE_POWDER);
      s.trodB = b(Blocks.BLACK_CONCRETE_POWDER);
      s.patch = b(Blocks.BLACKSTONE);
      s.path = b(Blocks.COARSE_DIRT);
      s.pathAlt = b(Blocks.GRAVEL);
      s.under = b(Blocks.SMOOTH_BASALT);
      s.floraA = null;
      s.floraB = b(Blocks.DEAD_BUSH);
      s.tuftA = null;
      s.tuftB = null;
      s.bankTop = b(Blocks.SMOOTH_BASALT);
      s.ditch = null;
      s.ditchFlora = null;
      s.bed = b(Blocks.BLACKSTONE);
      s.bog = b(Blocks.MAGMA_BLOCK);
      s.log = b(Blocks.DARK_OAK_LOG);
      s.logAlt = b(Blocks.POLISHED_BASALT);
      s.logOld = b(Blocks.STRIPPED_DARK_OAK_LOG);
      s.fence = b(Blocks.DARK_OAK_FENCE);
      s.planks = b(Blocks.DARK_OAK_PLANKS);
      s.slab = b(Blocks.DARK_OAK_SLAB);
      s.stairs = b(Blocks.DARK_OAK_STAIRS);
      s.roofUpper = b(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS);
      s.trapdoor = b(Blocks.DARK_OAK_TRAPDOOR);
      s.cloth = b(Blocks.SMOOTH_RED_SANDSTONE);
      s.clothWorn = b(Blocks.RED_SANDSTONE);
      s.clothStairs = b(Blocks.SMOOTH_RED_SANDSTONE_STAIRS);
      s.clothWornStairs = b(Blocks.RED_SANDSTONE_STAIRS);
      s.clothSlab = b(Blocks.SMOOTH_RED_SANDSTONE_SLAB);
      s.clothWornSlab = b(Blocks.RED_SANDSTONE_SLAB);
      s.pav = b(Blocks.POLISHED_BLACKSTONE_BRICKS);
      s.pavStairs = b(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS);
      s.pavSlab = b(Blocks.POLISHED_BLACKSTONE_BRICK_SLAB);
      s.pavAltStairs = b(Blocks.POLISHED_BLACKSTONE_STAIRS);
      s.pavAltSlab = b(Blocks.POLISHED_BLACKSTONE_SLAB);
      s.crest = b(Blocks.CHISELED_POLISHED_BLACKSTONE);
      s.carpet = b(Blocks.BLACK_CARPET);
      s.hearthA = b(Blocks.BLACKSTONE);
      s.hearthB = b(Blocks.POLISHED_BLACKSTONE);
      s.hearthSlab = b(Blocks.BLACKSTONE_SLAB);
   });

   /** Verdant's lush mountainside: oak, moss and ferns, otherwise the valley's camp. */
   static final Style VERDANT = VALLEY.with(s -> {
      s.patch = b(Blocks.MOSS_BLOCK);
      s.log = b(Blocks.OAK_LOG);
      s.logAlt = b(Blocks.STRIPPED_OAK_LOG);
      s.fence = b(Blocks.OAK_FENCE);
      s.planks = b(Blocks.OAK_PLANKS);
      s.slab = b(Blocks.OAK_SLAB);
      s.stairs = b(Blocks.OAK_STAIRS);
      s.trapdoor = b(Blocks.OAK_TRAPDOOR);
   });

   /** Against the palace wall: pale stone and dark timber, slate roofs, a slate pavilion with a gilded crest. */
   static final Style PALACE = VALLEY.with(s -> {
      s.trodA = b(Blocks.GRAVEL);
      s.trodB = b(Blocks.COARSE_DIRT);
      s.path = b(Blocks.STONE_BRICKS);
      s.pathAlt = b(Blocks.CRACKED_STONE_BRICKS);
      s.floraA = b(Blocks.SHORT_GRASS);
      s.log = b(Blocks.DARK_OAK_LOG);
      s.logAlt = b(Blocks.STRIPPED_DARK_OAK_LOG);
      s.logOld = b(Blocks.SPRUCE_LOG);
      s.fence = b(Blocks.DARK_OAK_FENCE);
      s.planks = b(Blocks.DARK_OAK_PLANKS);
      s.slab = b(Blocks.DARK_OAK_SLAB);
      s.stairs = b(Blocks.DARK_OAK_STAIRS);
      s.roofUpper = b(Blocks.DEEPSLATE_TILE_STAIRS);
      s.trapdoor = b(Blocks.DARK_OAK_TRAPDOOR);
      s.pav = b(Blocks.DEEPSLATE_TILES);
      s.pavStairs = b(Blocks.DEEPSLATE_TILE_STAIRS);
      s.pavSlab = b(Blocks.DEEPSLATE_TILE_SLAB);
      s.pavAltStairs = b(Blocks.POLISHED_DEEPSLATE_STAIRS);
      s.pavAltSlab = b(Blocks.POLISHED_DEEPSLATE_SLAB);
      s.crest = b(Blocks.GOLD_BLOCK);
      s.hearthA = b(Blocks.STONE_BRICKS);
      s.hearthB = b(Blocks.CRACKED_STONE_BRICKS);
      s.hearthSlab = b(Blocks.STONE_BRICK_SLAB);
      s.wallA = b(Blocks.POLISHED_DIORITE);
      s.wallB = b(Blocks.DIORITE);
      s.wallCap = b(Blocks.POLISHED_DIORITE_SLAB);
   });

   /** The style for a camp: by its size and the land it stands on. */
   static Style style(Camps.Camp camp) {
      if (camp.size() == Camps.Size.GATE) {
         return PALACE;
      }
      return switch (Land.biome(camp.x(), camp.z())) {
         case Land.B_GREYWASTE -> camp.name().endsWith("-foot") ? switch (Terrain.theme(camp.x(), camp.z())) {
            case Terrain.T_FROST -> GREY_FROST;
            case Terrain.T_EMBER -> GREY_EMBER;
            case Terrain.T_VERDANT -> GREY_VERDANT;
            default -> GREY;
         } : GREY;
         case Land.B_RANGE -> RANGE;
         case Land.B_FROST -> FROST;
         case Land.B_EMBER -> EMBER;
         case Land.B_VERDANT -> VERDANT;
         default -> VALLEY;
      };
   }

   // ---------------------------------------------------------------- plans

   /** Placed blocks and the places the run-time changes use, in world coordinates. */
   record Plan(Rotation rotation, Map<Long, BlockState> blocks, BlockPos keystone, List<BlockPos> braziers, BlockPos hearth,
               List<BlockPos> glow, List<BlockPos> wallBanners, List<BlockPos> poleBanners, List<BlockPos> stakes) {
   }

   private static final Map<String, Plan> PLANS = new ConcurrentHashMap<>();

   private CampBuild() {
   }

   static boolean built(Camps.Camp camp) {
      return Camps.built(camp);
   }

   static Plan plan(Camps.Camp camp) {
      return PLANS.computeIfAbsent(camp.name(), name -> new Builder(camp).build());
   }

   /** Writes the part of the camp that lies in this chunk. Called from Marks while the chunk is made. */
   static void place(ChunkAccess chunk, Camps.Camp camp) {
      int cx = chunk.getPos().x, cz = chunk.getPos().z;
      for (Map.Entry<Long, BlockState> entry : plan(camp).blocks().entrySet()) {
         long key = entry.getKey();
         int x = BlockPos.getX(key), z = BlockPos.getZ(key);
         if (x >> 4 == cx && z >> 4 == cz) {
            Marks.put(chunk, x, BlockPos.getY(key), z, entry.getValue());
         }
      }
   }

   /** The way a camp faces, out along its route: {dx, dz} of one step towards its entrance. */
   public static int[] front(int index) {
      Camps.Camp camp = Camps.ALL.get(index);
      Direction d = facing(camp).rotate(Direction.SOUTH);
      return new int[] {d.getStepX(), d.getStepZ()};
   }

   /** The camp's entrance faces back down its route (where hunters come from), or straight out for the edge camps between routes. */
   private static Rotation facing(Camps.Camp camp) {
      double dx = camp.x(), dz = camp.z();
      if (camp.route() >= 0) {
         double r = Math.sqrt(dx * dx + dz * dz) + 30, a = Terrain.routeAngle(camp.route(), r);
         dx = r * Math.cos(a) - camp.x();
         dz = r * Math.sin(a) - camp.z();
      }
      if (Math.abs(dz) >= Math.abs(dx)) {
         return dz >= 0 ? Rotation.NONE : Rotation.CLOCKWISE_180;
      }
      return dx >= 0 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
   }

   // ---------------------------------------------------------------- run time (called by Solo Leveling by reflection)

   /**
    * The garrison has the camp: its banners on the gate and the command tent, trophies on the stakes by the entrance,
    * its fire in the hearth (soul fire for the undead, frost and void). Family ids are Solo Leveling's
    * {@code Families.Family.id()}. Returns false for a camp that is not built.
    */
   public static boolean dress(ServerLevel level, int index, String family) {
      Plan plan = planAt(index);
      if (plan == null) {
         return false;
      }
      DyeColor colour = colour(family);
      for (BlockPos pos : plan.wallBanners()) {
         Direction facing = plan.rotation().rotate(Direction.SOUTH);
         level.setBlock(pos, wallBanner(colour).defaultBlockState().setValue(WallBannerBlock.FACING, facing), 2);
      }
      for (BlockPos pos : plan.poleBanners()) {
         level.setBlock(pos, BannerBlock.byColor(colour).defaultBlockState().setValue(BannerBlock.ROTATION, rotationOf(plan.rotation())), 2);
      }
      for (BlockPos pos : plan.stakes()) {
         level.setBlock(pos, Blocks.SKELETON_SKULL.defaultBlockState().setValue(SkullBlock.ROTATION, rotationOf(plan.rotation())), 2);
      }
      boolean cold = "undead".equals(family) || "frost".equals(family) || "void".equals(family);
      level.setBlock(plan.hearth(), (cold ? Blocks.SOUL_CAMPFIRE : Blocks.CAMPFIRE).defaultBlockState().setValue(CampfireBlock.LIT, true), 3);
      return true;
   }

   /** Everything is dead: the garrison's marks come down and the waygate and the camp's own fire light. */
   public static boolean secure(ServerLevel level, int index) {
      Plan plan = planAt(index);
      if (plan == null) {
         return false;
      }
      for (BlockPos pos : plan.wallBanners()) {
         level.setBlock(pos, AIR, 3);
      }
      for (BlockPos pos : plan.poleBanners()) {
         level.setBlock(pos, AIR, 3);
      }
      for (BlockPos pos : plan.stakes()) {
         level.setBlock(pos, AIR, 3);
      }
      level.setBlock(plan.hearth(), Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true), 3);
      level.setBlock(plan.keystone(), Blocks.SEA_LANTERN.defaultBlockState(), 3);
      for (BlockPos pos : plan.braziers()) {
         level.setBlock(pos, COLD_BRAZIER.setValue(CampfireBlock.LIT, true), 3);
      }
      for (BlockPos pos : plan.glow()) {
         if (level.getBlockState(pos).isAir()) {
            level.setBlock(pos, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 12), 3);
         }
      }
      return true;
   }

   private static Plan planAt(int index) {
      if (index < 0 || index >= Camps.ALL.size()) {
         return null;
      }
      Camps.Camp camp = Camps.ALL.get(index);
      return built(camp) ? plan(camp) : null;
   }

   private static DyeColor colour(String family) {
      return switch (family == null ? "" : family) {
         case "undead" -> DyeColor.GRAY;
         case "beasts" -> DyeColor.BROWN;
         case "constructs" -> DyeColor.BLUE;
         case "drakes" -> DyeColor.RED;
         case "frost" -> DyeColor.LIGHT_BLUE;
         case "flame" -> DyeColor.ORANGE;
         case "forest" -> DyeColor.GREEN;
         case "void" -> DyeColor.PURPLE;
         default -> DyeColor.BLACK;
      };
   }

   private static Block wallBanner(DyeColor colour) {
      return switch (colour) {
         case GRAY -> Blocks.GRAY_WALL_BANNER;
         case BROWN -> Blocks.BROWN_WALL_BANNER;
         case BLUE -> Blocks.BLUE_WALL_BANNER;
         case RED -> Blocks.RED_WALL_BANNER;
         case LIGHT_BLUE -> Blocks.LIGHT_BLUE_WALL_BANNER;
         case ORANGE -> Blocks.ORANGE_WALL_BANNER;
         case GREEN -> Blocks.GREEN_WALL_BANNER;
         case PURPLE -> Blocks.PURPLE_WALL_BANNER;
         default -> Blocks.BLACK_WALL_BANNER;
      };
   }

   /** A standing block's 16-step rotation that faces the camp's front. */
   private static int rotationOf(Rotation rotation) {
      return switch (rotation) {
         case NONE -> 0; // south
         case CLOCKWISE_90 -> 4; // west
         case CLOCKWISE_180 -> 8; // north
         case COUNTERCLOCKWISE_90 -> 12; // east
      };
   }

   /** A stable number from a camp's name, for its details. */
   private static int seedOf(String name) {
      int h = name.hashCode() * 0x9E3779B1;
      h ^= h >>> 15;
      h *= 0x85EBCA6B;
      return (h ^ h >>> 13) & 0x7FFFFFFF;
   }

   // ---------------------------------------------------------------- the build

   /**
    * Draws the camp in its own frame: u to the right, v towards the entrance (the camp's front, out along the route),
    * dy above the camp's ground. Mirrored across v for some camps, then turned to face the route, as it is written.
    */
   private static final class Builder {
      private final Camps.Camp camp;
      private final Camps.Size size;
      private final Style s;
      private final Rotation rotation;
      private final boolean mirror;
      /** The breach: the middle of the broken stretch, in degrees of atan2(v, u) (the back half is negative). */
      private final double breachAt;
      /** Which tent is torn, and which is the long one. */
      private final int torn, longTent;
      private final Camps.Site site;
      /** Which of the three arrangements of tents and stores the camp has. */
      private final int layout;
      /** The stretch of wall left open, to the water or to the cliff: its middle in degrees of atan2(v, u) and half its width (0 for none). */
      private final double openAt, openHalf;
      /** Old masonry standing in for the wall (Camps.Site.RUIN): its middle in degrees; NaN for none. */
      private final double wallsAt;
      private final int reach;
      /** The inside of the camp's wall or ring: trampled ground and tents stay within it. */
      private final double inner;
      private final Map<Long, BlockState> blocks = new HashMap<>();
      private final List<BlockPos> braziers = new ArrayList<>(), glow = new ArrayList<>();
      private final List<BlockPos> wallBanners = new ArrayList<>(), poleBanners = new ArrayList<>(), stakes = new ArrayList<>();
      private BlockPos keystone, hearth;

      Builder(Camps.Camp camp) {
         this.camp = camp;
         this.size = camp.size();
         this.s = style(camp);
         this.rotation = facing(camp);
         this.reach = this.size.reach;
         this.inner = switch (this.size) {
            case SMALL -> 9.0;
            case MEDIUM -> 12.0;
            default -> 14.5;
         };
         int seed = seedOf(camp.name());
         if (camp.name().equals("verdant-mouth")) {
            // the first camp, as the owner approved it
            this.mirror = false;
            this.breachAt = -139;
            this.torn = 3;
            this.longTent = 2;
         } else {
            this.mirror = (seed & 1) == 1;
            this.breachAt = -160 + (seed >>> 1) % 120; // somewhere in the back half
            this.torn = (seed >>> 8) % 4;
            this.longTent = (seed >>> 12) % 4;
         }
         this.site = camp.site();
         this.layout = (seed >>> 16) % 3;
         double open = this.site == Camps.Site.RIVERBANK || this.site == Camps.Site.CLIFF ? this.toward(this.site == Camps.Site.RIVERBANK) : Double.NaN;
         // never across the entrance (90 degrees)
         boolean opens = !Double.isNaN(open) && Math.abs(wrap(open - 90)) > 58;
         this.openAt = opens ? open : 0;
         this.openHalf = opens ? (this.site == Camps.Site.RIVERBANK ? 40 : 48) : 0;
         this.wallsAt = this.site == Camps.Site.RUIN ? ((seed >>> 20 & 1) == 0 ? 180 : 0) + (seed >>> 21) % 50 - 25 : Double.NaN;
      }

      private static double wrap(double degrees) {
         return degrees - 360 * Math.floor((degrees + 180) / 360);
      }

      /** The side of the camp (degrees of atan2(v, u)) the water lies on, or the highest ground; NaN if there is no water near. */
      private double toward(boolean water) {
         double best = water ? 0.5 : -1e9, at = Double.NaN;
         for (int deg = 0; deg < 360; deg += 10) {
            double score = 0, a = Math.toRadians(deg);
            for (int out = 2; out <= 14; out += 3) {
               BlockPos p = this.at((int) Math.round((this.size.reach + out) * Math.cos(a)), 0, (int) Math.round((this.size.reach + out) * Math.sin(a)));
               if (water) {
                  score += Terrain.water(p.getX(), p.getZ()) != Terrain.NO_WATER || Terrain.streamWater(p.getX(), p.getZ()) != Terrain.NO_WATER ? 1 : 0;
               } else {
                  score += Terrain.natural(p.getX(), p.getZ()) / 5;
               }
            }
            if (score > best) {
               best = score;
               at = deg;
            }
         }
         return wrap(at);
      }

      private boolean open(int u, int v) {
         return this.openHalf > 0 && Math.abs(wrap(Math.toDegrees(Math.atan2(v, u)) - this.openAt)) < this.openHalf;
      }

      private boolean walls(int u, int v) {
         return !Double.isNaN(this.wallsAt) && Math.abs(wrap(Math.toDegrees(Math.atan2(v, u)) - this.wallsAt)) < 38;
      }

      /** A column of the old wall, standing to an uneven height. */
      private void masonry(int u, int v, int base, int tallest) {
         int height = 1 + (int) (tallest * (0.5 + 0.5 * this.patch(u, v, 3.5, 331)));
         for (int dy = base; dy < base + height; dy++) {
            int h = this.hash(u, dy, v) % 10;
            this.set(u, dy, v, h < 4 ? OLD_BRICKS : h < 7 ? OLD_MOSSY : h < 9 ? OLD_CRACKED : OLD_COBBLE);
         }
      }

      /** What is left inside a camp pitched in ruins: two pillar stumps and fallen stone by the old wall. */
      private void ruinProps() {
         for (int k = -1; k <= 1; k += 2) {
            double a = Math.toRadians(this.wallsAt + 24 * k);
            int u = (int) Math.round(Math.cos(a) * (this.inner - 3)), v = (int) Math.round(Math.sin(a) * (this.inner - 3));
            if (this.free(u, 1, v) && this.free(u, 2, v) && this.free(u, 3, v)) {
               int h = 2 + this.hash(u, 4, v) % 2;
               for (int dy = 1; dy <= h; dy++) {
                  this.set(u, dy, v, dy == h ? OLD_CRACKED : OLD_BRICKS);
               }
            }
         }
         for (int i = 0; i < 7; i++) {
            double a = Math.toRadians(this.wallsAt - 30 + i * 10), d = this.inner - 1.5 - i % 3;
            int u = (int) Math.round(Math.cos(a) * d), v = (int) Math.round(Math.sin(a) * d);
            if (this.free(u, 1, v) && this.hash(u, 5, v) % 3 != 0) {
               this.set(u, 1, v, this.hash(u, 6, v) % 2 == 0 ? OLD_COBBLE : OLD_MOSSY);
            }
         }
      }

      /** A lookout on four legs with a ladder up its middle post, a railed platform and a plank roof. */
      private void lookout(int cu, int cv) {
         if (this.camp.name().equals("frost-mouth")) {
            // the Beacon
            this.greatTower(cu, cv);
            return;
         }
         for (int du = -1; du <= 1; du += 2) {
            for (int dv = -1; dv <= 1; dv += 2) {
               for (int dy = 1; dy <= 9; dy++) {
                  this.set(cu + du * 2, dy, cv + dv * 2, dy <= 6 ? this.s.logOld : this.s.fence);
               }
            }
         }
         for (int dy = 1; dy <= 6; dy++) {
            this.set(cu, dy, cv, this.s.logOld);
            this.set(cu, dy, cv + 1, LADDER.setValue(LadderBlock.FACING, facingTowards(0, 1)));
         }
         for (int du = -2; du <= 2; du++) {
            for (int dv = -2; dv <= 2; dv++) {
               if (du != 0 || dv != 1) {
                  this.set(cu + du, 6, cv + dv, this.s.planks);
               }
               boolean rim = Math.abs(du) == 2 || Math.abs(dv) == 2, corner = Math.abs(du) == 2 && Math.abs(dv) == 2;
               if (rim && !corner) {
                  this.set(cu + du, 7, cv + dv, this.s.fence);
               }
               this.set(cu + du, 10, cv + dv, this.s.slab);
            }
         }
      }

      Plan build() {
         this.ground();
         switch (this.size) {
            case SMALL -> {
               this.stakeRing(9.5, 10.5, 10, 2);
               this.waygate();
               this.hearth(this.layout == 1 ? 6 : 5);
               if (this.layout == 0) {
                  this.tent(-6, 3, false, true, 5, 5, this.torn % 2 == 0, 1);
                  this.tent(6, 3, false, true, 5, 5, false, 2);
               } else if (this.layout == 1) {
                  // one tent forward, one back by the waygate
                  this.tent(-6, 4, false, true, 5, 5, this.torn % 2 == 0, 1);
                  this.tent(6, -3, false, true, 5, 5, false, 2);
               } else {
                  this.tent(-6, -3, false, true, 5, 5, this.torn % 2 == 0, 1);
                  this.tent(6, 4, false, true, 5, 5, false, 2);
               }
               if (this.layout == 0) {
                  this.smallProps();
               } else {
                  this.crates(new int[][] {{0, -6, 1}, {1, -6, 2}, {-1, -7, 1}});
                  this.set(2, 1, -7, HAY);
               }
            }
            case MEDIUM -> {
               boolean hill = this.site == Camps.Site.HILLTOP;
               if (hill) {
                  // on a rise the land does the wall's work: stakes, and a lookout over them
                  this.stakeRing(12.5, 13.5, 13, 3);
               } else {
                  this.palisade(12.5, 13.5);
                  this.plainGate();
               }
               this.waygate();
               this.hearth(6);
               if (this.layout == 0) {
                  this.tent(-8, 2, true, true, 5, 5, this.torn == 0, 1);
                  this.tent(8, 2, true, false, 5, 5, this.torn == 1, 2);
                  this.tent(-7, -6, true, true, 5, 5, this.torn >= 2, 3);
                  this.commandTent(0, -8, 3, 3, false);
                  this.mediumProps();
                  if (hill) {
                     this.lookout(8, -6);
                  }
               } else if (this.layout == 1) {
                  // the tents in a row down one side, the elite's tent across from them
                  this.tent(-8, 4, true, true, 5, 5, this.torn == 0, 1);
                  this.tent(-8, -4, true, true, 5, 5, this.torn == 1, 2);
                  this.tent(8, 4, true, false, 5, 5, this.torn >= 2, 3);
                  this.commandTent(6, -5, 3, 3, false);
                  this.crates(new int[][] {{-4, 9, 1}, {-5, 9, 2}, {-5, 10, 1}, {-4, 10, 0}});
                  this.set(4, 1, 9, HAY);
                  if (hill) {
                     this.lookout(-2, -9);
                  }
               } else {
                  this.tent(-8, 2, true, true, 5, 5, this.torn == 0, 1);
                  this.tent(8, 2, true, false, 5, 5, this.torn == 1, 2);
                  this.tent(7, -6, true, false, 5, 5, this.torn >= 2, 3);
                  this.commandTent(-6, -5, 3, 3, false);
                  this.crates(new int[][] {{-4, 9, 1}, {-5, 9, 2}, {-5, 10, 1}});
                  this.set(4, 1, 9, HAY);
                  this.set(5, 1, 9, HAY);
                  this.set(5, 2, 9, HAY);
                  if (hill) {
                     this.lookout(1, -9);
                  }
               }
            }
            case LARGE, GATE -> {
               boolean gate = this.size == Camps.Size.GATE;
               if (gate) {
                  this.stoneWall();
               } else {
                  this.bank();
                  this.palisade(15.0, 16.0);
               }
               this.towers(gate);
               this.waygate();
               this.hearth(6);
               int[][] tents = {{-9, 3}, {9, 3}, {-8, -6}, {8, -6}};
                              // at the palace the road runs from the back opening to the palace gate: the right-hand back tent gives
                              // way to the elite's tent, set to one side of it
                              for (int i = 0; i < (gate ? 3 : 4); i++) {
                  // the second arrangement turns the two front tents to face the avenue; the third loses a back tent to stores
                  if (!gate && this.layout == 2 && i == 3) {
                     this.crates(new int[][] {{8, -6, 2}, {9, -6, 1}, {8, -7, 1}, {7, -5, 1}, {9, -8, 2}});
                     this.set(7, 1, -8, HAY);
                     this.set(6, 1, -7, HAY);
                     continue;
                  }
                  boolean turned = !gate && this.layout == 1 && i < 2;
                  this.tent(tents[i][0], tents[i][1], !turned, tents[i][0] < 0, !turned && i == this.longTent ? 7 : 5, 5, i == this.torn, i + 1);
               }
                              if (gate) {
                                 this.commandTent(8, -7, 3, 3, false);
                              } else {
                                 this.commandTent(0, -10, 4, 3, true);
                              }
               this.props();
            }
         }
         if (this.site == Camps.Site.RUIN && this.size != Camps.Size.GATE) {
            this.ruinProps();
         }
         this.signature();
         return new Plan(this.rotation, Map.copyOf(this.blocks), this.keystone, List.copyOf(this.braziers), this.hearth, List.copyOf(this.glow),
               List.copyOf(this.wallBanners), List.copyOf(this.poleBanners), List.copyOf(this.stakes));
      }

      // -- frame

      private BlockPos at(int u, int dy, int v) {
         if (this.mirror) {
            u = -u;
         }
         int x, z;
         switch (this.rotation) {
            case CLOCKWISE_90 -> { x = -v; z = u; }
            case CLOCKWISE_180 -> { x = -u; z = -v; }
            case COUNTERCLOCKWISE_90 -> { x = v; z = -u; }
            default -> { x = u; z = v; }
         }
         return new BlockPos(this.camp.x() + x, this.camp.y() + dy, this.camp.z() + z);
      }

      private void set(int u, int dy, int v, BlockState state) {
         if (state == null) {
            return;
         }
         BlockPos pos = this.at(u, dy, v);
         // the palace-gate camps leave the palace's own walls, gatehouse and towers alone
         if (this.size == Camps.Size.GATE && Palace.claims(pos.getX(), pos.getZ())) {
            return;
         }
         this.blocks.put(pos.asLong(), (this.mirror ? state.mirror(Mirror.FRONT_BACK) : state).rotate(this.rotation));
      }

      private BlockState get(int u, int dy, int v) {
         return this.blocks.get(this.at(u, dy, v).asLong());
      }

      private boolean free(int u, int dy, int v) {
         BlockState state = this.get(u, dy, v);
         return state == null || state.isAir();
      }

      private int hash(int u, int dy, int v) {
         BlockPos p = this.at(u, dy, v);
         int h = p.getX() * 0x27D4EB2D ^ p.getY() * 0x9E3779B1 ^ p.getZ() * 0x165667B1;
         h ^= h >>> 15;
         h *= 0x85EBCA6B;
         return (h ^ h >>> 13) & 0x7FFFFFFF;
      }

      /** Smooth noise in patches about `size` blocks across, from -1 to 1. */
      private double patch(int u, int v, double size, int seed) {
         BlockPos p = this.at(u, 0, v);
         return Terrain.noise(p.getX() / size, p.getZ() / size, seed);
      }

      private static double dist(int u, int v) {
         return Math.sqrt(u * u + v * v);
      }

      private boolean entrance(int u, int v) {
         return v > 0 && Math.abs(u) <= (this.size == Camps.Size.SMALL ? 1 : 2);
      }

      private static BlockState axis(BlockState log, Direction.Axis axis) {
         return log.hasProperty(RotatedPillarBlock.AXIS) ? log.setValue(RotatedPillarBlock.AXIS, axis) : log;
      }

      /** True for ground a plant can stand on. Snow can lie on anything. */
      private static boolean holds(BlockState plant, BlockState ground) {
         if (plant.getBlock() instanceof SnowLayerBlock) {
            return !ground.is(Blocks.ICE) && !ground.is(Blocks.PACKED_ICE);
         }
         return ground.is(Blocks.GRASS_BLOCK) || ground.is(Blocks.DIRT) || ground.is(Blocks.COARSE_DIRT) || ground.is(Blocks.PODZOL)
               || ground.is(Blocks.ROOTED_DIRT) || ground.is(Blocks.MOSS_BLOCK) || ground.is(Blocks.MUD);
      }

      /** A plant (or snow) on top of (u, dy, v) if it can stand there. */
      private void plant(int u, int dy, int v, BlockState plant) {
         BlockState ground = this.get(u, dy, v);
         if (plant != null && ground != null && holds(plant, ground) && this.free(u, dy + 1, v)) {
            this.set(u, dy + 1, v, plant);
         }
      }

      // -- ground: trampled where feet go, clean where they do not

      private void ground() {
         int r = this.reach;
         for (int u = -r; u <= r; u++) {
            for (int v = -r; v <= r; v++) {
               double d = dist(u, v);
               if (d > r + 0.5) {
                  continue;
               }
               for (int dy = 1; dy <= 14; dy++) {
                  this.set(u, dy, v, AIR);
               }
               this.set(u, -1, v, this.s.under);
               double worn = this.patch(u, v, 4.5, 301);
               BlockState top;
               boolean gateRoad = this.size == Camps.Size.GATE && Math.abs(u) <= 1 && v <= -2;
               if (Math.abs(u) <= 1 && v >= 2 && d <= r - 0.5 || Math.abs(u) == 2 && v >= 3 && d <= r - 0.5 && worn < 0.2 || gateRoad) {
                  top = (this.hash(u, 3, v) % 4 == 0) ? this.s.pathAlt : this.s.path; // the avenue from the entrance to the waygate
               } else if (d <= this.inner && (worn < -0.25 || dist(u, v - 6) < 4.0)) {
                  top = (this.hash(u, 0, v) & 3) == 0 ? this.s.trodB : this.s.trodA;
               } else if (d <= this.inner && worn > 0.45) {
                  top = this.s.patch;
               } else {
                  top = this.s.top;
               }
               this.set(u, 0, v, top);
               // plants where nobody walks: under the wall and between the tents, and all round outside
                              boolean walled = this.size == Camps.Size.LARGE || this.size == Camps.Size.GATE;
                              if (d > this.inner - 3 && (!walled || d <= this.inner) && (this.hash(u, 1, v) % 7) == 0) {
                  this.plant(u, 0, v, (this.hash(u, 2, v) & 1) == 0 ? this.s.floraA : this.s.floraB);
               }
            }
         }
      }

      // -- the earth bank (large camps): two blocks high under the palisade, a berm below it, then the ditch with a
      //    causeway at the entrance. No bare dirt faces: every step is one block, and the berm is grown over.

      /** True in the stretch where the wall has been broken down. */
      private boolean breach(int u, int v) {
         double angle = Math.toDegrees(Math.atan2(v, u));
         return Math.abs(angle - this.breachAt) < 11;
      }

      /** The height of the ground the bank and ditch make at (u, v): 2 on the bank, 1 on the step and berm, -1 in the ditch. */
      private int bankTop(int u, int v) {
         if (this.size != Camps.Size.LARGE) {
            return 0;
         }
         double d = dist(u, v);
         if (this.entrance(u, v) || d <= 13.5 || this.open(u, v)) {
            return 0;
         }
         if (d <= 14.5) {
            return 1; // a step inside, so the bank shows no two-block face to the camp
         }
         if (d <= 16.5) {
            return this.breach(u, v) ? 1 : 2;
         }
         if (d <= 17.5) {
            return 1;
         }
         return d <= 20.0 ? -1 : 0;
      }

      private void bank() {
         for (int u = -this.reach; u <= this.reach; u++) {
            for (int v = -this.reach; v <= this.reach; v++) {
               double d = dist(u, v);
               if (this.entrance(u, v) || d <= 13.5 || d > 20.0 || this.open(u, v)) {
                  continue;
               }
               int top = this.bankTop(u, v);
               if (top > 0) {
                  for (int dy = 0; dy < top; dy++) {
                     this.set(u, dy, v, this.s.under);
                  }
                  boolean worn = this.patch(u, v, 3, 302) > 0.35;
                  this.set(u, top, v, d <= 15.0 && worn ? this.s.trodA : this.s.bankTop);
                  if (d > 16.0 && (this.hash(u, 7, v) % 3) != 0) {
                     this.plant(u, top, v, (this.hash(u, 8, v) % 3) == 0 ? this.s.tuftB : this.s.tuftA);
                  }
               } else {
                  // the ditch: standing water (or ice) and bog, or dry where the land is dry
                                    this.set(u, 0, v, AIR);
                                    this.set(u, 1, v, AIR);
                  boolean bog = this.patch(u, v, 3.5, 303) > 0.25;
                  this.set(u, -1, v, bog || this.s.ditch == null ? (bog ? this.s.bog : this.s.bed) : this.s.ditch);
                  this.set(u, -2, v, this.s.bed);
                  if (!bog && this.s.ditch != null && this.s.ditchFlora != null && this.hash(u, 9, v) % 11 == 0) {
                     this.set(u, 0, v, this.s.ditchFlora);
                  } else if (bog && this.hash(u, 9, v) % 4 == 0) {
                     this.plant(u, -1, v, this.s.floraB);
                  }
               }
            }
         }
      }

      // -- the palisade: logs in runs of one kind (fresh, stripped, old wood), uneven tops cut to a point or a slant,
      //    taller posts standing proud of the wall on its outer face, and one stretch broken down

      private void palisade(double from, double to) {
         boolean large = this.size == Camps.Size.LARGE;
         for (int u = -this.reach; u <= this.reach; u++) {
            for (int v = -this.reach; v <= this.reach; v++) {
               double d = dist(u, v);
               if (d <= from || d > to || this.entrance(u, v) || large && Math.abs(Math.abs(u) - 4) <= 1 && v >= 13
                     || !large && Math.abs(u) == 3 && v > 0) {
                  continue;
               }
               if (this.open(u, v)) {
                  continue; // open to the water, or the rock is the wall here
               }
               int h = this.hash(u, 0, v);
               int base = this.bankTop(u, v) + 1;
               if (this.walls(u, v)) {
                  this.masonry(u, v, base, large ? 5 : 4);
                  continue;
               }
               if (this.breach(u, v)) {
                  // broken: stumps, and the rest lying outward
                  if (h % 3 == 0) {
                     this.set(u, base, v, this.s.logAlt);
                  }
                  continue;
               }
               // runs of one wood, about four logs long, so the wall reads as built in stages and mended
               double run = this.patch(u, v, 5.0, 304);
               BlockState log = run > 0.35 ? this.s.logOld : run < -0.3 ? this.s.logAlt : this.s.log;
               int height = (large ? 3 : 2) + (h % 3 == 0 ? 1 : 0) + (h % 7 == 0 ? 1 : 0) - (h % 13 == 0 ? 1 : 0);
               for (int dy = base; dy < base + height; dy++) {
                  this.set(u, dy, v, log);
               }
               int cap = h % 5;
               if (cap <= 2) {
                  this.set(u, base + height, v, this.s.fence);
               } else if (cap == 3) {
                  this.set(u, base + height, v, this.s.stairs.setValue(StairBlock.FACING, facingTowards(-u, -v)));
               }
            }
         }
         // posts standing proud of the wall on its outer face, every 20 degrees: a rhythm and some depth
         double out = to + 0.6;
         for (int i = 10; i < 360; i += 20) {
            double a = Math.toRadians(i);
            int u = (int) Math.round(Math.cos(a) * out), v = (int) Math.round(Math.sin(a) * out);
            if (this.entrance(u, v) || this.breach(u, v) || this.open(u, v) || this.walls(u, v) || Math.abs(Math.abs(u) - 4) <= 2 && v >= to - 4) {
               continue;
            }
            int base = this.bankTop(u, v) + 1, top = large ? 6 : 4;
            for (int dy = base; dy <= top; dy++) {
               this.set(u, dy, v, this.s.logOld);
            }
            this.set(u, top + 1, v, this.s.fence);
            this.set(u, top + 2, v, this.s.fence);
         }
         // the fallen logs at the breach, lying outward across whatever is below the wall
         this.fallen(this.turn(-11, -11), this.turn(-13, -15), large ? 4 : 3);
         this.fallen(this.turn(-9, -12), this.turn(-10, -16), large ? 5 : 3);
         // a brace on the inside every few logs
         double brace = from - 0.8;
         for (int i = 0; i < 360; i += 20) {
            double a = Math.toRadians(i);
            int u = (int) Math.round(Math.cos(a) * brace), v = (int) Math.round(Math.sin(a) * brace);
            int b = this.bankTop(u, v) + 1;
            if (!this.entrance(u, v) && v < brace - 2 && !this.breach(u, v) && !this.open(u, v) && !this.walls(u, v) && this.free(u, b, v)) {
               this.set(u, b, v, this.s.stairs.setValue(StairBlock.FACING, facingTowards(-u, -v).getOpposite()));
               this.set(u, b + 1, v, this.s.fence);
            }
         }
      }

      /**
       * A point drawn for Verdant Mouth's breach (at -139 degrees), turned to this camp's breach and scaled to its wall.
       */
      private int[] turn(int u, int v) {
         double a = Math.toRadians(this.breachAt + 139), scale = this.size == Camps.Size.MEDIUM ? 13.0 / 15.5 : 1.0;
         double ru = (u * Math.cos(a) - v * Math.sin(a)) * scale, rv = (u * Math.sin(a) + v * Math.cos(a)) * scale;
         return new int[] {(int) Math.round(ru), (int) Math.round(rv)};
      }

      private void fallen(int[] from, int[] to, int dy) {
         int u0 = from[0], v0 = from[1], u1 = to[0], v1 = to[1];
         int steps = Math.max(1, Math.max(Math.abs(u1 - u0), Math.abs(v1 - v0)));
         boolean alongU = Math.abs(u1 - u0) >= Math.abs(v1 - v0);
         BlockState log = axis(this.s.logAlt, alongU ? Direction.Axis.X : Direction.Axis.Z);
         for (int i = 0; i <= steps; i++) {
            int u = u0 + (u1 - u0) * i / steps, v = v0 + (v1 - v0) * i / steps;
            if (dist(u, v) > this.reach) {
               continue;
            }
            int ground = this.bankTop(u, v) + 1;
            this.set(u, Math.max(ground, dy - i), v, log);
         }
      }

      // -- the edge camps' ring of sharpened stakes, low, with gaps, one stretch knocked flat

      private void stakeRing(double from, double to, int gateV, int postU) {
         for (int u = -this.reach; u <= this.reach; u++) {
            for (int v = -this.reach; v <= this.reach; v++) {
               double d = dist(u, v);
               if (d <= from || d > to || this.entrance(u, v) || this.open(u, v)) {
                  continue;
               }
               if (this.walls(u, v)) {
                  this.masonry(u, v, 1, 3);
                  continue;
               }
               int h = this.hash(u, 0, v);
               if (this.breach(u, v)) {
                  if (h % 4 == 0) {
                     this.set(u, 1, v, axis(this.s.logAlt, Math.abs(u) > Math.abs(v) ? Direction.Axis.Z : Direction.Axis.X));
                  }
                  continue;
               }
               if (h % 4 == 0) {
                  continue; // a gap
               }
               double run = this.patch(u, v, 4.0, 305);
               BlockState log = run > 0.3 ? this.s.logOld : this.s.log;
               int height = 1 + (h % 3 == 0 ? 1 : 0);
               for (int dy = 1; dy <= height; dy++) {
                  this.set(u, dy, v, log);
               }
               this.set(u, height + 1, v, this.s.fence);
            }
         }
         // two tall posts flank the way in, with the garrison's banners on top
         for (int side = -1; side <= 1; side += 2) {
            for (int dy = 1; dy <= 3; dy++) {
               this.set(postU * side, dy, gateV, this.s.logOld);
            }
            this.poleBanners.add(this.at(postU * side, 4, gateV));
            // and stakes for trophies a little way out
            this.set((postU + 1) * side, 1, gateV + 2, this.s.fence);
            this.set((postU + 1) * side, 2, gateV + 2, this.s.fence);
            this.stakes.add(this.at((postU + 1) * side, 3, gateV + 2));
         }
      }

      // -- the middle camps' gate: two tall posts and a lintel in the palisade, the banners hanging from it

      private void plainGate() {
         for (int side = -1; side <= 1; side += 2) {
            for (int dy = 1; dy <= 6; dy++) {
               this.set(3 * side, dy, 13, this.s.logOld);
            }
            this.set(3 * side, 7, 13, this.s.fence);
            this.set(3 * side, 8, 13, this.s.fence);
            // stakes for trophies outside
            this.set(3 * side, 1, 15, this.s.fence);
            this.set(3 * side, 2, 15, this.s.fence);
            this.stakes.add(this.at(3 * side, 3, 15));
         }
         for (int u = -2; u <= 2; u++) {
            this.set(u, 6, 13, axis(this.s.beam, Direction.Axis.X));
         }
         for (int u = -1; u <= 1; u += 2) {
            this.wallBanners.add(this.at(u, 5, 14));
         }
         // the gate's one leaf, fallen inward across the path
         for (int v = 10; v <= 11; v++) {
            for (int u = 0; u <= 1; u++) {
               this.set(u, 1, v, this.s.trapdoor);
            }
         }
      }

      // -- the palace-gate camps' wall: pale stone, four high, merlons along the top, timber posts proud of it,
      //    one stretch fallen in a spill of rubble, and an opening at the back onto the palace's own road

      private void stoneWall() {
         for (int u = -this.reach; u <= this.reach; u++) {
            for (int v = -this.reach; v <= this.reach; v++) {
               double d = dist(u, v);
               if (d <= 15.0 || d > 16.0 || this.entrance(u, v) || Math.abs(Math.abs(u) - 4) <= 1 && v >= 13 || v < 0 && Math.abs(u) <= 3) {
                  continue;
               }
               int h = this.hash(u, 0, v);
               boolean pale = this.patch(u, v, 4.0, 306) > -0.2;
               if (this.breach(u, v)) {
                  // fallen: a course or two left, the rest lying as rubble in front
                  if (h % 2 == 0) {
                     this.set(u, 1, v, this.s.wallB);
                  }
                  continue;
               }
               for (int dy = 1; dy <= 4; dy++) {
                  this.set(u, dy, v, (dy == 1 || !pale) ? this.s.wallB : this.s.wallA);
               }
               this.set(u, 5, v, h % 2 == 0 ? this.s.wallA : this.s.wallCap);
            }
         }
         // rubble spilt outward from the fallen stretch
         for (int k = 0; k < 9; k++) {
            double a = Math.toRadians(this.breachAt + (k - 4) * 2.4);
            double r = 16.5 + (k * 7 % 3);
            int u = (int) Math.round(Math.cos(a) * r), v = (int) Math.round(Math.sin(a) * r);
            this.set(u, 1, v, k % 3 == 0 ? this.s.wallB : this.s.wallCap);
         }
         // timber posts proud of the stone every 20 degrees, as if a hoarding once ran along the top
         for (int i = 10; i < 360; i += 20) {
            double a = Math.toRadians(i);
            int u = (int) Math.round(Math.cos(a) * 16.6), v = (int) Math.round(Math.sin(a) * 16.6);
            if (this.entrance(u, v) || this.breach(u, v) || Math.abs(Math.abs(u) - 4) <= 2 && v >= 12 || v < 0 && Math.abs(u) <= 4) {
               continue;
            }
            for (int dy = 1; dy <= 6; dy++) {
               this.set(u, dy, v, this.s.log);
            }
            this.set(u, 7, v, this.s.fence);
         }
      }

      // -- two gate towers: a closed base (timber, or pale stone at the palace), a platform jutting a block all round
      //    on corbels, a railing, a steep roof with wide eaves and a pole; a walkway between them over the entrance

      /** The stair for a pyramid roof's ring cell at (du, dv) round its centre: high side inward, corners as outer corners. */
      private static BlockState roofStair(BlockState stairs, int du, int dv) {
         if (du != 0 && dv != 0 && Math.abs(du) == Math.abs(dv)) {
            int su = Integer.signum(du), sv = Integer.signum(dv);
            return stairs.setValue(StairBlock.FACING, facingTowards(0, -sv)).setValue(StairBlock.SHAPE, su == sv ? StairsShape.OUTER_LEFT : StairsShape.OUTER_RIGHT);
         }
         return stairs.setValue(StairBlock.FACING, Math.abs(du) > Math.abs(dv) ? facingTowards(-du, 0) : facingTowards(0, -dv));
      }

      private void towers(boolean stone) {
         final int P = 6;
         for (int side = -1; side <= 1; side += 2) {
            int cu = 4 * side, cv = 15;
            for (int du = -1; du <= 1; du++) {
               for (int dv = -1; dv <= 1; dv++) {
                  int u = cu + du, v = cv + dv;
                  boolean corner = du != 0 && dv != 0;
                  for (int dy = 0; dy <= 2; dy++) {
                     this.set(u, dy, v, dy == 0 ? this.s.trodA : this.s.under);
                  }
                  for (int dy = 1; dy < P; dy++) {
                     BlockState wall;
                     if (du == 0 && dv == 0) {
                        wall = AIR;
                     } else if (stone) {
                        wall = corner ? this.s.wallB : dy == P - 2 ? axis(this.s.beam, du == 0 ? Direction.Axis.X : Direction.Axis.Z) : this.s.wallA;
                     } else {
                        wall = corner ? this.s.logOld : dy == P - 2 ? axis(this.s.beam, du == 0 ? Direction.Axis.X : Direction.Axis.Z) : this.s.logAlt;
                     }
                     this.set(u, dy, v, wall);
                  }
               }
            }
            if (!stone) {
               // a timber footing down to the ditch in front of the tower and along the gateway
               for (int du = -1; du <= 1; du++) {
                  for (int dy = -1; dy <= 2; dy++) {
                     this.set(cu + du, dy, 17, du == 0 ? this.s.logAlt : this.s.logOld);
                  }
               }
               for (int dy = -1; dy <= 1; dy++) {
                  this.set(3 * side, dy, 18, this.s.beam);
               }
            }
            for (int du = -2; du <= 2; du++) {
               for (int dv = -2; dv <= 2; dv++) {
                  int ring = Math.max(Math.abs(du), Math.abs(dv));
                  boolean corner = Math.abs(du) == 2 && Math.abs(dv) == 2;
                  if (ring == 2 && !corner) {
                     this.set(cu + du, P - 1, cv + dv, roofStair(this.s.stairs, du, dv).setValue(StairBlock.HALF, Half.TOP));
                  }
                  if (ring <= 2) {
                     this.set(cu + du, P, cv + dv, this.s.planks);
                  }
                  if (ring == 2) {
                     this.set(cu + du, P + 1, cv + dv, Math.abs(cu + du) <= 2 && dv == 0 ? AIR : this.s.fence);
                     this.set(cu + du, P + 2, cv + dv, corner ? this.s.fence : AIR);
                  }
               }
            }
            for (int du = -3; du <= 3; du++) {
               for (int dv = -3; dv <= 3; dv++) {
                  int ring = Math.max(Math.abs(du), Math.abs(dv));
                  if (ring >= 1) {
                     this.set(cu + du, P + 3 + (3 - ring), cv + dv, roofStair(ring == 3 ? this.s.stairs : this.s.roofUpper, du, dv));
                  }
               }
            }
            this.set(cu, P + 6, cv, this.s.planks);
            this.set(cu, P + 7, cv, this.s.fence);
            this.set(cu, P + 8, cv, this.s.fence);
            for (int k = -1; k <= 1; k += 2) {
               this.set(cu + 2 * k, P - 1, cv + 2, LANTERN.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
            }
            for (int dy = 1; dy < P; dy++) {
               this.set(cu, dy, cv - 2, Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.NORTH));
            }
            this.set(cu, P, cv - 2, this.s.trapdoor.setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, Direction.NORTH).setValue(TrapDoorBlock.HALF, Half.TOP));
         }
         for (int u = -2; u <= 2; u++) {
            this.set(u, P - 1, 15, axis(this.s.beam, Direction.Axis.X));
            this.set(u, P, 15, this.s.planks);
            for (int dv = -1; dv <= 1; dv += 2) {
               this.set(u, P, 15 + dv, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
               this.set(u, P + 1, 15 + dv, this.s.fence);
            }
         }
         for (int u = -1; u <= 1; u += 2) {
            this.wallBanners.add(this.at(u, P - 1, 16));
         }
         // the gate itself is gone: one leaf lies on the causeway where it fell
         for (int u = -2; u <= -1; u++) {
            for (int v = 17; v <= 19; v++) {
               this.set(u, 1, v, this.s.trapdoor);
            }
         }
         // stakes for the garrison's trophies beside the causeway (rising out of the ditch where there is one)
         for (int side = -1; side <= 1; side += 2) {
            int u = 3 * side, v = 19;
            if (!stone) {
               this.set(u, -2, v, this.s.bed);
               this.set(u, -1, v, this.s.ditch != null && this.s.ditch.is(Blocks.WATER) ? this.s.fence.setValue(BlockStateProperties.WATERLOGGED, true) : this.s.fence);
               this.set(u, 0, v, this.s.fence);
            }
            this.set(u, 1, v, this.s.fence);
            this.set(u, 2, v, this.s.fence);
            this.stakes.add(this.at(u, 3, v));
         }
      }

      // -- the waygate: an old tuff arch in the middle of the camp, facing the entrance

      private void waygate() {
         // the worn plinth; the slab floor of the opening is where a hunter steps in (and what opens the camp map)
         for (int u = -3; u <= 3; u++) {
            for (int v = -1; v <= 1; v++) {
               this.set(u, 0, v, Math.abs(u) == 3 && Math.abs(v) == 1 ? CHISELED_TUFF : (this.hash(u, 0, v) % 4 == 0 ? MOSSY_TUFF : POLISHED_TUFF));
               if (Math.abs(u) != 2 || v != 0) {
                  this.set(u, 1, v, TUFF_SLAB.setValue(SlabBlock.TYPE, SlabType.BOTTOM));
               }
            }
         }
         for (int side = -1; side <= 1; side += 2) {
            int u = 2 * side;
            this.set(u, 1, 0, POLISHED_TUFF);
            for (int dy = 2; dy <= 5; dy++) {
               this.set(u, dy, 0, dy == 3 ? RUNE : TUFF_BRICKS);
            }
            this.set(u, 1, -1, TUFF_STAIRS.setValue(StairBlock.FACING, Direction.SOUTH));
            this.set(u, 1, 1, TUFF_STAIRS.setValue(StairBlock.FACING, Direction.NORTH));
            this.set(u + side, 1, 0, TUFF_STAIRS.setValue(StairBlock.FACING, facingTowards(-side, 0)));
            this.set(side, 5, 0, TUFF_STAIRS.setValue(StairBlock.FACING, facingTowards(side, 0)).setValue(StairBlock.HALF, Half.TOP));
            this.set(3 * side, 6, 0, TUFF_STAIRS.setValue(StairBlock.FACING, facingTowards(-side, 0)).setValue(StairBlock.HALF, Half.TOP));
            this.set(2 * side, 7, 0, COLD_BRAZIER);
            this.braziers.add(this.at(2 * side, 7, 0));
            this.set(side, 7, 0, TUFF_SLAB);
         }
         for (int u = -2; u <= 2; u++) {
            this.set(u, 6, 0, u == 0 ? RUNE : TUFF_BRICKS);
         }
         this.set(0, 7, 0, CHISELED_TUFF);
         this.keystone = this.at(0, 7, 0);
         for (int dy = 2; dy <= 4; dy++) {
            this.glow.add(this.at(0, dy, 0));
         }
      }

      // -- a sunken hearth in front of the waygate, logs to sit on either side

      private void hearth(int hv) {
         for (int du = -1; du <= 1; du++) {
            for (int dv = -1; dv <= 1; dv++) {
               if (du == 0 && dv == 0) {
                  this.set(0, 0, hv, COLD_HEARTH);
                  this.set(0, -1, hv, STONE);
               } else {
                  int h = this.hash(du, 0, hv + dv);
                  this.set(du, 0, hv + dv, h % 3 == 0 ? this.s.hearthB : this.s.hearthA);
                  if (du == 0 || dv == 0) {
                     this.set(du, 1, hv + dv, this.s.hearthSlab);
                  }
               }
            }
         }
         this.hearth = this.at(0, 0, hv);
         for (int side = -1; side <= 1; side += 2) {
            for (int v = hv - 1; v <= hv + 1; v++) {
               this.set(3 * side, 1, v, axis(this.s.logAlt, Direction.Axis.Z));
            }
         }
      }

      // -- a canvas tent: a true slope of stairs, a ridge that sags between its poles, the ends framed in timber

      /** The stair facing that puts a roof stair's high side towards the ridge, for a strip w off the ridge line. */
      private static Direction inward(boolean along, int w) {
         if (along) {
            return w > 0 ? Direction.NORTH : Direction.SOUTH;
         }
         return w > 0 ? Direction.WEST : Direction.EAST;
      }

      /**
       * {@code along}: the ridge runs along u (else along v). {@code openHigh}: the open end is at the high end of the
       * ridge. Centred on cu, cv; {@code len} along the ridge, {@code wid} across (5). {@code torn}: a hole in one side.
       */
      private void tent(int cu, int cv, boolean along, boolean openHigh, int len, int wid, boolean torn, int seed) {
         if (this.special(seed, cu, cv)) {
            return;
         }
         int half = len / 2, w2 = wid / 2;
         for (int l = -half; l <= half; l++) {
            boolean back = openHigh ? l == -half : l == half;
            boolean front = openHigh ? l == half : l == -half;
            for (int w = -w2; w <= w2; w++) {
               int u = along ? cu + l : cu + w, v = along ? cv + w : cv + l;
               int aw = Math.abs(w);
               int roof = w2 - aw + 1;
               boolean worn = aw == w2 || this.patch(u, v, 2.5, 310 + seed) > 0.3;
               boolean frame = l == -half || l == half;
               this.set(u, 0, v, this.s.trodA);
               if (aw > 0) {
                  this.set(u, roof, v, (frame ? this.s.stairs : worn ? this.s.clothWornStairs : this.s.clothStairs).setValue(StairBlock.FACING, inward(along, w)));
               } else {
                  this.set(u, roof - 1, v, frame ? axis(this.s.logAlt, along ? Direction.Axis.X : Direction.Axis.Z) : worn ? this.s.clothWorn : this.s.cloth);
                  boolean sag = len >= 5 && Math.abs(l) < half - 1;
                  this.set(u, roof, v, sag ? AIR : frame ? this.s.slab : worn ? this.s.clothWornSlab : this.s.clothSlab);
               }
               if (back) {
                  for (int dy = 1; dy < (aw == 0 ? roof - 1 : roof); dy++) {
                     this.set(u, dy, v, worn ? this.s.clothWorn : this.s.cloth);
                  }
               }
               if (torn && (l == 0 || l == 1) && w == -1) {
                  this.set(u, roof, v, AIR);
               }
               if (torn && l == 0 && w == -2) {
                  this.set(u, roof, v, this.s.clothWornSlab);
               }
               if (front && w == 0) {
                  for (int dy = 1; dy < roof - 1; dy++) {
                     this.set(u, dy, v, this.s.fence);
                  }
               }
               if ((front || back) && w == 0) {
                  this.set(u, roof, v, this.s.fence);
                  this.set(u, roof + 1, v, this.s.fence);
               }
            }
         }
         int bu = along ? cu : cu - 1, bv = along ? cv - 1 : cv;
         this.set(bu, 1, bv, BROWN_C);
         int ru = along ? cu + (openHigh ? -1 : 1) : cu + 1, rv = along ? cv + 1 : cv + (openHigh ? -1 : 1);
         this.set(ru, 1, rv, BARREL.setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP));
         if (seed % 2 == 1) {
            int wu = along ? cu + (openHigh ? -1 : 1) : cu - 1, wv = along ? cv - 1 : cv + (openHigh ? -1 : 1);
            this.set(wu, 1, wv, COBWEB);
         }
         for (int a = -1; a <= 1; a += 2) {
            for (int c = -1; c <= 1; c += 2) {
               int u = along ? cu + a * half : cu + a * (w2 + 1), v = along ? cv + c * (w2 + 1) : cv + c * half;
               if (this.free(u, 1, v) && dist(u, v) < this.inner) {
                  this.set(u, 1, v, this.s.fence);
               }
            }
         }
      }

      // -- the elite's command tent at the back: a pavilion over canvas walls, its banner poles in front

      private void commandTent(int cu, int cv, int half, int w2, boolean awning) {
         for (int u = -half; u <= half; u++) {
            boolean end = Math.abs(u) == half;
            for (int w = -w2; w <= w2; w++) {
               int v = cv + w, aw = Math.abs(w);
               this.set(cu + u, 0, v, aw <= 2 && !end ? this.s.patch : this.s.trodA);
               Direction in = w > 0 ? Direction.NORTH : Direction.SOUTH;
               if (aw == w2) {
                  // canvas walls two high, a doorway in the middle of the front, the eave over them; dark posts at the
                  // corners and two along each side, and a valance of stripes along the top
                  boolean door = w > 0 && Math.abs(u) <= 1;
                  boolean post = !door && Math.abs(u) == 2;
                  for (int dy = 1; dy <= 2; dy++) {
                     BlockState wall = dy == 2 ? (Math.floorMod(u, 2) == 0 ? this.s.pav : this.s.cloth) : this.s.cloth;
                     this.set(cu + u, dy, v, door ? AIR : post ? this.s.beam : wall);
                  }
                  if (end) {
                     for (int dy = 1; dy <= 3; dy++) {
                        this.set(cu + u, dy, v, this.s.logOld);
                     }
                     this.set(cu + u, 4, v, this.s.fence);
                     continue;
                  }
                  this.set(cu + u, 3, v, stripe(u, this.s.pavStairs, this.s.pavAltStairs).setValue(StairBlock.FACING, in));
               } else if (aw > 0) {
                  int roof = w2 - aw + 3;
                  this.set(cu + u, roof, v, stripe(u, this.s.pavStairs, this.s.pavAltStairs).setValue(StairBlock.FACING, in));
                  if (end) {
                     for (int dy = 1; dy < roof; dy++) {
                        this.set(cu + u, dy, v, this.s.cloth);
                     }
                  }
               } else {
                  this.set(cu + u, 5, v, this.s.pav);
                  this.set(cu + u, 6, v, stripe(u, this.s.pavSlab, this.s.pavAltSlab));
                  if (end) {
                     for (int dy = 1; dy < 5; dy++) {
                        this.set(cu + u, dy, v, dy == 3 ? this.s.crest : this.s.cloth);
                     }
                     this.set(cu + u, 6, v, this.s.fence);
                     this.set(cu + u, 7, v, this.s.fence);
                  }
               }
            }
         }
         for (int u = -(half - 2); u <= half - 2; u++) {
            for (int w = -1; w <= 1; w++) {
               this.set(cu + u, 1, cv + w, this.s.carpet);
            }
         }
         this.set(cu, 1, cv - 1, LECTERN.setValue(net.minecraft.world.level.block.LecternBlock.FACING, Direction.SOUTH));
         this.set(cu - (half - 1), 1, cv - 2, BARREL);
         this.set(cu + half - 1, 1, cv - 2, BARREL);
         this.set(cu + half - 1, 2, cv - 2, BARREL.setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP));
         this.set(cu - (half - 1), 2, cv - 2, Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 3));
         this.set(cu + half - 1, 3, cv - 2, Blocks.WHITE_CANDLE.defaultBlockState().setValue(CandleBlock.CANDLES, 2));
         if (awning) {
            for (int u = -2; u <= 2; u++) {
               for (int w = w2 + 1; w <= w2 + 2; w++) {
                  boolean hem = w == w2 + 2;
                  this.set(cu + u, 3, cv + w, (hem ? this.s.pavAltSlab : this.s.pavSlab).setValue(SlabBlock.TYPE, SlabType.TOP));
               }
            }
            for (int side = -1; side <= 1; side += 2) {
               for (int dy = 1; dy <= 2; dy++) {
                  this.set(cu + 2 * side, dy, cv + w2 + 2, this.s.fence);
               }
            }
         }
         // the banner poles before the door
         for (int side = -1; side <= 1; side += 2) {
            int u = 3 * side, v = cv + w2 + (awning ? 2 : 1);
            for (int dy = 1; dy <= 3; dy++) {
               this.set(cu + u, dy, v, this.s.fence);
            }
            this.poleBanners.add(this.at(cu + u, 4, v));
         }
      }

      /** Alternating stripes along u, as a pavilion's sewn panels. */
      private static BlockState stripe(int u, BlockState a, BlockState b) {
         return Math.floorMod(u, 2) == 0 ? a : b;
      }

      // -- what an expedition leaves: supplies by the entrance, a cart's load, a weapon rack

      private void crates(int[][] crates) {
         for (int[] c : crates) {
            for (int dy = 1; dy <= c[2]; dy++) {
               this.set(c[0], dy, c[1], (this.hash(c[0], dy, c[1]) & 1) == 0 ? BARREL : this.s.planks);
            }
            this.set(c[0], c[2] + 1, c[1], c[2] > 0 ? this.s.trapdoor : AIR);
         }
      }

      private void props() {
         this.crates(new int[][] {{-5, 11, 1}, {-6, 11, 2}, {-6, 12, 1}, {-5, 12, 0}, {-7, 10, 1}});
         this.set(5, 1, 11, HAY);
         this.set(6, 1, 11, HAY);
         this.set(6, 2, 11, HAY);
         this.set(6, 1, 12, HAY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
         this.set(4, 1, 9, this.s.trapdoor);
         for (int v = 7; v <= 10; v++) {
            this.set(7, 1, v, this.s.fence);
         }
         for (int u = -8; u <= -6; u++) {
            this.set(u, 1, -11, u == -7 ? AIR : this.s.fence);
            this.set(u, 2, -11, axis(this.s.logAlt, Direction.Axis.X));
         }
      }

      private void mediumProps() {
         this.crates(new int[][] {{-4, 9, 1}, {-5, 9, 2}, {-5, 10, 1}, {-4, 10, 0}});
         this.set(4, 1, 9, HAY);
         this.set(5, 1, 9, HAY);
         this.set(5, 2, 9, HAY);
         for (int u = 8; u <= 10; u++) {
            this.set(u, 1, -5, u == 9 ? AIR : this.s.fence);
            this.set(u, 2, -5, axis(this.s.logAlt, Direction.Axis.X));
         }
      }

      private void smallProps() {
         this.crates(new int[][] {{-5, -5, 1}, {-6, -4, 2}, {-6, -5, 1}, {5, -5, 1}});
         this.set(4, 1, -6, HAY);
      }

      // ================================================================ the twelve inner camps' own pieces (2026-12-22)
      // Owner, 2026-12-22: "Keep twelve inner camps but make them more grand and detailed. Unique designs per camp".
      // Each inner camp has one piece no other camp has, and a set of lesser pieces in a combination of its own.

      /** The piece that stands where this camp's tent number `slot` would; null for the tent. */
      private String piece(int slot) {
         return switch (this.camp.name()) {
            case "pass-mouth" -> slot == 3 ? "pens" : null;
            case "frost-mouth" -> slot == 2 ? "cookhouse" : null;
            case "ember-mouth" -> slot == 2 ? "forge" : slot == 3 ? "cages" : null;
            case "pass-foot" -> slot == 1 ? "wagons" : null;
            case "ember-foot" -> slot == 2 ? "shrine" : null;
            case "frost-foot" -> slot == 3 ? "stores" : null;
            case "verdant-foot" -> slot == 3 ? "pit" : slot == 2 ? "pens" : null;
            case "pass-gate" -> slot == 1 ? "ram" : null;
            case "frost-gate" -> slot == 1 ? "trebuchet" : null;
            case "ember-gate" -> slot == 1 ? "siege tower" : null;
            case "verdant-gate" -> slot == 1 ? "ballistae" : null;
            default -> null;
         };
      }

      /** Builds the piece for a tent's place, if this camp has one there. */
      private boolean special(int slot, int cu, int cv) {
         String piece = this.camp.edge() ? null : this.piece(slot);
         if (piece == null) {
            return false;
         }
         switch (piece) {
            case "pens" -> this.pens(cu, cv);
            case "cookhouse" -> this.cookhouse(cu, cv);
            case "forge" -> this.forge(cu, cv);
            case "cages" -> this.cages(cu, cv);
            case "wagons" -> this.wagons(cu, cv);
            case "shrine" -> this.darkShrine(cu, cv);
            case "stores" -> this.oreYard(cu, cv);
            case "pit" -> this.pit(cu, cv);
            case "ram" -> this.ram(cu, cv);
            case "trebuchet" -> this.trebuchet(cu, cv);
            case "siege tower" -> this.siegeTower(cu, cv);
            default -> this.ballistae(cu, cv);
         }
         return true;
      }

      /** What each inner camp has besides: called last, over the finished camp. */
      private void signature() {
         if (this.camp.edge() || this.size == Camps.Size.SMALL) {
            return;
         }
         this.gateFires();
         switch (this.camp.name()) {
            case "pass-mouth" -> {
               this.jetty(true);
               this.mast(6, -2, 15);
            }
            case "ember-mouth" -> this.jetty(false);
            case "verdant-mouth" -> {
               this.jetty(false);
               this.totem(-6, -1);
               this.totem(6, -1);
            }
            case "pass-foot" -> this.mast(this.layout == 1 ? -3 : 4, -3, 14);
            case "frost-foot" -> {
               this.adit();
               this.mast(-6, -1, 13);
            }
            case "verdant-foot" -> this.totem(-6, -1);
            case "ember-foot" -> this.totem(this.layout == 2 ? 4 : -4, -3);
            default -> {
            }
         }
         this.join();
      }

      private final java.util.Set<Long> rails = new java.util.HashSet<>();

      /** A fence, wall or bar that joins what stands beside it (the old camp's fences are posts and stay so). */
      private void rail(int u, int dy, int v, BlockState state) {
         this.set(u, dy, v, state);
         this.rails.add(this.at(u, dy, v).asLong());
      }

      private void join() {
         for (long key : this.rails) {
            BlockState state = this.blocks.get(key);
            if (state == null || !(state.getBlock() instanceof CrossCollisionBlock)) {
               continue;
            }
            BlockPos pos = BlockPos.of(key);
            for (Direction d : Direction.Plane.HORIZONTAL) {
               BlockState other = this.blocks.get(pos.relative(d).asLong());
               boolean link = other != null && !other.isAir()
                     && (other.getBlock() instanceof CrossCollisionBlock || other.isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
               state = state.setValue(PipeBlock.PROPERTY_BY_DIRECTION.get(d), link);
            }
            this.blocks.put(key, state);
         }
      }

      private BlockState stair(BlockState stairs, int du, int dv) {
         return stairs.setValue(StairBlock.FACING, facingTowards(du, dv));
      }

      private void clear(int u, int v, int from, int to) {
         for (int dy = from; dy <= to; dy++) {
            this.set(u, dy, v, AIR);
         }
      }

      /** Two fire bowls on posts either side of the avenue: they light with the waygate. */
      private void gateFires() {
         for (int side = -1; side <= 1; side += 2) {
            if (!this.free(3 * side, 1, 9)) {
               continue;
            }
            this.set(3 * side, 1, 9, this.s.logOld);
            this.set(3 * side, 2, 9, this.s.fence);
            this.set(3 * side, 3, 9, COLD_BRAZIER);
            this.braziers.add(this.at(3 * side, 3, 9));
         }
      }

      /** A mast with a crow's nest, a yard for the garrison's banners and a lamp at each end of it. */
      private void mast(int cu, int cv, int h) {
         this.clear(cu, cv, 1, h + 2);
         for (int dy = 1; dy <= h; dy++) {
            this.set(cu, dy, cv, dy <= 3 ? this.s.logOld : this.s.log);
         }
         this.set(cu, h + 1, cv, this.s.fence);
         this.set(cu, h + 2, cv, this.s.fence);
         for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            this.set(cu + d[0], 1, cv + d[1], this.stair(this.s.stairs, -d[0], -d[1]));
         }
         for (int du = -1; du <= 1; du++) {
            for (int dv = -1; dv <= 1; dv++) {
               if (du != 0 || dv != 0) {
                  this.set(cu + du, h - 6, cv + dv, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
                  this.rail(cu + du, h - 5, cv + dv, this.s.fence);
               }
            }
         }
         for (int side = -1; side <= 1; side += 2) {
            this.set(cu + side, h - 2, cv, axis(this.s.beam, Direction.Axis.X));
            this.set(cu + 2 * side, h - 2, cv, axis(this.s.beam, Direction.Axis.X));
            this.set(cu + 2 * side, h - 3, cv, LANTERN.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
            this.poleBanners.add(this.at(cu + 2 * side, h - 1, cv));
         }
      }

      /** A carved post: bone and timber, a face, arms, and a place for a skull on top. */
      private void totem(int cu, int cv) {
         if (!this.free(cu, 1, cv)) {
            return;
         }
         this.set(cu, 1, cv, this.s.logOld);
         this.set(cu, 2, cv, this.s.logOld);
         this.set(cu, 3, cv, BONE);
         this.set(cu, 4, cv, CARVED.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH));
         this.set(cu, 5, cv, this.s.beam);
         this.set(cu, 6, cv, BONE);
         this.set(cu - 1, 5, cv, axis(BONE, Direction.Axis.X));
         this.set(cu + 1, 5, cv, axis(BONE, Direction.Axis.X));
         this.set(cu - 1, 6, cv, this.s.fence);
         this.set(cu + 1, 6, cv, this.s.fence);
         this.stakes.add(this.at(cu, 7, cv));
      }

      /** A watchtower on four legs: two floors, a roof, the ladder up its middle post, and a beacon that lights with the waygate. */
      private void greatTower(int cu, int cv) {
         for (int du = -3; du <= 3; du++) {
            for (int dv = -3; dv <= 3; dv++) {
               this.clear(cu + du, cv + dv, Math.max(Math.abs(du), Math.abs(dv)) == 3 ? 6 : 1, 20);
            }
         }
         for (int du = -2; du <= 2; du += 4) {
            for (int dv = -2; dv <= 2; dv += 4) {
               for (int dy = 1; dy <= 14; dy++) {
                  this.set(cu + du, dy, cv + dv, dy <= 11 ? this.s.logOld : this.s.fence);
               }
            }
         }
         for (int k = -1; k <= 1; k++) {
            for (int dy : new int[] {3, 8}) {
               this.rail(cu + k, dy, cv - 2, this.s.fence);
               this.rail(cu + k, dy, cv + 2, this.s.fence);
               this.rail(cu - 2, dy, cv + k, this.s.fence);
               this.rail(cu + 2, dy, cv + k, this.s.fence);
            }
         }
         for (int dy = 1; dy <= 11; dy++) {
            this.set(cu, dy, cv, this.s.logAlt);
            this.set(cu, dy, cv + 1, LADDER.setValue(LadderBlock.FACING, facingTowards(0, 1)));
         }
         for (int du = -3; du <= 3; du++) {
            for (int dv = -3; dv <= 3; dv++) {
               int ring = Math.max(Math.abs(du), Math.abs(dv));
               boolean corner = Math.abs(du) == 3 && Math.abs(dv) == 3, hole = du == 0 && dv == 1;
               if (ring <= 2 && !hole) {
                  this.set(cu + du, 6, cv + dv, this.s.planks);
                  this.set(cu + du, 11, cv + dv, this.s.planks);
               }
               if (ring == 3) {
                  this.set(cu + du, 11, cv + dv, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
                  if (!corner) {
                     this.rail(cu + du, 12, cv + dv, this.s.fence);
                  }
               }
               if (ring >= 1) {
                  this.set(cu + du, 15 + (3 - ring), cv + dv, roofStair(ring == 3 ? this.s.stairs : this.s.roofUpper, du, dv));
               }
            }
         }
         this.set(cu, 18, cv, this.s.planks);
         this.set(cu, 19, cv, this.s.fence);
         this.set(cu, 20, cv, this.s.fence);
         this.set(cu, 12, cv, COLD_BRAZIER);
         this.braziers.add(this.at(cu, 12, cv));
         for (int k = -1; k <= 1; k += 2) {
            this.set(cu + 2 * k, 5, cv + 1, LANTERN.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
            this.poleBanners.add(this.at(cu + 3 * k, 12, cv + 3));
         }
      }

      /** A smithy under a lean-to: the firebox still warm, its chimney, the anvil, a quench trough, coal and ore. */
      private void forge(int cu, int cv) {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -2; dv <= 2; dv++) {
               this.clear(cu + du, cv + dv, 1, 9);
               this.set(cu + du, 0, cv + dv, (this.hash(cu + du, 7, cv + dv) & 1) == 0 ? this.s.hearthA : this.s.trodA);
               if (dv >= -1) {
                  this.set(cu + du, 4, cv + dv, dv == 2 ? this.stair(this.s.stairs, 0, -1) : this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
               }
            }
         }
         for (int du = -1; du <= 1; du++) {
            this.set(cu + du, 1, cv - 2, du == 0 ? MAGMA : this.s.hearthA);
            this.set(cu + du, 2, cv - 2, du == 0 ? this.s.hearthB : this.s.hearthA);
            this.set(cu + du, 3, cv - 2, this.s.hearthSlab);
         }
         for (int dy = 3; dy <= 8; dy++) {
            this.set(cu, dy, cv - 2, dy % 3 == 0 ? this.s.hearthB : this.s.hearthA);
         }
         for (int dy = 1; dy <= 3; dy++) {
            this.set(cu - 2, dy, cv + 2, this.s.logOld);
            this.set(cu + 2, dy, cv + 2, this.s.logOld);
            this.set(cu - 2, dy, cv - 2, this.s.logOld);
            this.set(cu + 2, dy, cv - 2, this.s.logOld);
         }
         this.set(cu + 1, 1, cv, ANVIL);
         this.set(cu - 1, 1, cv + 1, CAULDRON);
         this.set(cu - 2, 1, cv - 1, COAL);
         this.set(cu - 2, 1, cv, COAL);
         this.set(cu - 2, 2, cv - 1, COAL);
         this.set(cu + 2, 1, cv - 1, RAW_IRON);
         this.rail(cu + 2, 1, cv, IRON_BARS);
         this.rail(cu + 2, 1, cv + 1, IRON_BARS);
         this.set(cu, 3, cv + 2, LANTERN.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
      }

      /** A roofed mess: a table and benches, a cold fire under a spit, a pot and barrels. */
      private void cookhouse(int cu, int cv) {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -2; dv <= 2; dv++) {
               this.clear(cu + du, cv + dv, 1, 8);
               this.set(cu + du, 0, cv + dv, (this.hash(cu + du, 8, cv + dv) % 3) == 0 ? this.s.trodB : this.s.trodA);
               int dy = 4 + 2 - Math.abs(dv);
               this.set(cu + du, dy, cv + dv, dv == 0 ? this.s.slab : this.s.roofUpper.setValue(StairBlock.FACING, inward(true, dv)));
            }
         }
         for (int du = -2; du <= 2; du += 4) {
            for (int dv = -2; dv <= 2; dv += 4) {
               for (int dy = 1; dy <= 3; dy++) {
                  this.set(cu + du, dy, cv + dv, this.s.logOld);
               }
            }
            this.set(cu + du, 4, cv, axis(this.s.beam, Direction.Axis.Z));
            this.set(cu + du, 5, cv, this.s.fence);
         }
         for (int du = -1; du <= 0; du++) {
            this.set(cu + du, 1, cv, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
            this.set(cu + du, 1, cv - 1, this.stair(this.s.stairs, 0, -1));
            this.set(cu + du, 1, cv + 1, this.stair(this.s.stairs, 0, 1));
         }
         this.set(cu + 1, 1, cv, COLD_HEARTH);
         this.set(cu + 1, 0, cv, this.s.hearthA);
         this.rail(cu + 1, 1, cv - 1, this.s.fence);
         this.rail(cu + 1, 1, cv + 1, this.s.fence);
         this.set(cu + 2, 1, cv, CAULDRON);
         this.set(cu - 2, 1, cv - 1, BARREL);
         this.set(cu - 2, 1, cv, BARREL);
         this.set(cu - 2, 2, cv, BARREL);
         this.set(cu, 3, cv, LANTERN.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
         this.set(cu, 4, cv, Blocks.CHAIN.defaultBlockState());
      }

      /** A beast pen: rails, a roofed stall with hay, a trough, the ground churned to mud. */
      private void pens(int cu, int cv) {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -2; dv <= 2; dv++) {
               this.clear(cu + du, cv + dv, 1, 6);
               boolean rim = Math.abs(du) == 2 || Math.abs(dv) == 2;
               this.set(cu + du, 0, cv + dv, rim ? this.s.trodA : (this.hash(cu + du, 9, cv + dv) & 1) == 0 ? this.s.bog : this.s.trodB);
               if (rim && !(du == 0 && dv == 2)) {
                  this.rail(cu + du, 1, cv + dv, this.s.fence);
               }
               if (dv <= -1) {
                  this.set(cu + du, 4, cv + dv, dv == -1 ? this.stair(this.s.stairs, 0, -1) : this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
               }
            }
         }
         for (int du = -2; du <= 2; du += 4) {
            for (int dy = 1; dy <= 3; dy++) {
               this.set(cu + du, dy, cv - 2, this.s.logOld);
               this.set(cu + du, dy, cv, dy == 3 ? this.s.fence : this.s.logOld);
            }
         }
         this.set(cu - 1, 1, cv - 1, HAY);
         this.set(cu - 1, 2, cv - 1, HAY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
         this.set(cu, 1, cv - 1, HAY);
         this.set(cu + 1, 1, cv - 1, CAULDRON);
         this.set(cu + 1, 1, cv + 1, BONE);
      }

      /** An iron cage on a timber floor, and a gibbet with its cage swinging. */
      private void cages(int cu, int cv) {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -2; dv <= 2; dv++) {
               this.clear(cu + du, cv + dv, 1, 7);
            }
         }
         for (int du = -1; du <= 1; du++) {
            for (int dv = -1; dv <= 1; dv++) {
               this.set(cu - 1 + du, 0, cv + dv, this.s.planks);
               this.set(cu - 1 + du, 4, cv + dv, this.s.slab);
               if (du != 0 || dv != 0) {
                  for (int dy = 1; dy <= 3; dy++) {
                     this.rail(cu - 1 + du, dy, cv + dv, IRON_BARS);
                  }
               }
            }
         }
         this.set(cu - 1, 1, cv, BONE);
         for (int dy = 1; dy <= 6; dy++) {
            this.set(cu + 2, dy, cv - 1, this.s.logOld);
         }
         this.set(cu + 2, 6, cv, axis(this.s.beam, Direction.Axis.Z));
         this.set(cu + 2, 6, cv + 1, axis(this.s.beam, Direction.Axis.Z));
         this.set(cu + 2, 5, cv + 1, Blocks.CHAIN.defaultBlockState());
         this.set(cu + 2, 4, cv + 1, IRON_BARS);
         this.set(cu + 2, 3, cv + 1, IRON_BARS);
         this.set(cu + 2, 5, cv, this.s.fence);
      }

      /** A covered wagon and its load: the caravan that never left. */
      private void wagons(int cu, int cv) {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -2; dv <= 2; dv++) {
               this.clear(cu + du, cv + dv, 1, 6);
            }
         }
         for (int du = -2; du <= 1; du++) {
            for (int dv = -1; dv <= 0; dv++) {
               boolean wheel = du == -2 || du == 1;
               this.set(cu + du, 1, cv + dv, wheel ? axis(this.s.logAlt, Direction.Axis.Z) : AIR);
               this.set(cu + du, 2, cv + dv, this.s.planks);
               if (du <= 0) {
                  this.set(cu + du, 3, cv + dv, this.s.cloth);
                  this.set(cu + du, 4, cv + dv, this.s.clothStairs.setValue(StairBlock.FACING, inward(true, dv == -1 ? -1 : 1)));
               }
            }
         }
         this.set(cu + 1, 3, cv - 1, BARREL);
         this.rail(cu + 2, 2, cv, this.s.fence);
         this.rail(cu + 2, 2, cv - 1, this.s.fence);
         this.crates(new int[][] {{cu - 2, cv + 2, 2}, {cu - 1, cv + 2, 1}, {cu, cv + 2, 2}, {cu + 2, cv + 2, 1}, {cu - 2, cv - 2, 1}});
         this.set(cu + 1, 1, cv + 2, HAY);
         this.set(cu + 1, 1, cv - 2, axis(this.s.logAlt, Direction.Axis.X));
         this.set(cu + 2, 1, cv - 2, axis(this.s.logAlt, Direction.Axis.X));
      }

      /** The garrison's altar: black stone underfoot, three standing stones, a fire bowl that lights with the waygate, bones. */
      private void darkShrine(int cu, int cv) {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -2; dv <= 2; dv++) {
               this.clear(cu + du, cv + dv, 1, 8);
               boolean rim = Math.abs(du) == 2 || Math.abs(dv) == 2;
               this.set(cu + du, 0, cv + dv, rim ? BLACKSTONE : (this.hash(cu + du, 6, cv + dv) & 3) == 0 ? CHISELED_BLACK : POLISHED_BLACK);
            }
         }
         int[][] stones = {{-2, -2, 5}, {2, -2, 4}, {0, -2, 7}, {-2, 1, 3}, {2, 1, 2}};
         for (int[] st : stones) {
            for (int dy = 1; dy <= st[2]; dy++) {
               this.set(cu + st[0], dy, cv + st[1], dy == st[2] ? BLACKSTONE : BASALT);
            }
         }
         this.set(cu, 1, cv, CHISELED_BLACK);
         this.set(cu, 2, cv, COLD_BRAZIER);
         this.braziers.add(this.at(cu, 2, cv));
         this.set(cu - 1, 1, cv + 1, BONE);
         this.set(cu + 1, 1, cv - 1, axis(BONE, Direction.Axis.X));
         this.set(cu, 6, cv - 1, Blocks.CHAIN.defaultBlockState());
         this.set(cu, 7, cv - 1, BLACKSTONE);
         this.set(cu, 5, cv - 1, LANTERN.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
      }

      /** What the mine has brought out: ore and coal in heaps, a sorting table, sledges of rock. */
      private void oreYard(int cu, int cv) {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -2; dv <= 2; dv++) {
               this.clear(cu + du, cv + dv, 1, 5);
               this.set(cu + du, 0, cv + dv, (this.hash(cu + du, 5, cv + dv) & 1) == 0 ? this.s.trodA : this.s.hearthA);
            }
         }
         int[][] heap = {{-2, -2, 2, 0}, {-1, -2, 1, 0}, {-2, -1, 1, 0}, {2, -2, 2, 1}, {1, -2, 1, 1}, {2, -1, 1, 1}, {2, 2, 1, 2}, {1, 2, 1, 2}};
         for (int[] h : heap) {
            for (int dy = 1; dy <= h[2]; dy++) {
               this.set(cu + h[0], dy, cv + h[1], h[3] == 0 ? COAL : h[3] == 1 ? RAW_IRON : STONE);
            }
         }
         this.set(cu - 1, 1, cv + 1, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
         this.set(cu - 2, 1, cv + 1, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
         this.set(cu - 2, 1, cv + 2, BARREL);
         this.set(cu, 1, cv, this.s.fence);
         this.set(cu, 2, cv, LANTERN);
      }

      /** A fighting pit two deep, lined with timber, stakes round its lip, steps down, benches to watch from. */
      private void pit(int cu, int cv) {
         for (int du = -3; du <= 3; du++) {
            for (int dv = -3; dv <= 3; dv++) {
               double d = dist(du, dv);
               if (d > 3.6) {
                  continue;
               }
               this.clear(cu + du, cv + dv, 1, 6);
               if (d <= 2.4) {
                  this.set(cu + du, 0, cv + dv, AIR);
                  this.set(cu + du, -1, cv + dv, AIR);
                  this.set(cu + du, -2, cv + dv, (this.hash(cu + du, 4, cv + dv) & 3) == 0 ? this.s.trodB : SAND);
                  this.set(cu + du, -3, cv + dv, this.s.under);
               } else {
                  this.set(cu + du, 0, cv + dv, this.s.logAlt);
                  this.set(cu + du, -1, cv + dv, this.s.logOld);
                  this.set(cu + du, -2, cv + dv, this.s.logOld);
                  if ((du + dv & 1) == 0 && !(du == 0 && dv > 0)) {
                     this.set(cu + du, 1, cv + dv, this.s.fence);
                  }
               }
            }
         }
         this.set(cu, 0, cv + 3, AIR);
         this.set(cu, -1, cv + 3, this.stair(this.s.stairs, 0, 1));
         this.set(cu, 0, cv + 2, AIR);
         this.set(cu, -1, cv + 2, AIR);
         this.set(cu, -2, cv + 2, this.stair(this.s.stairs, 0, 1));
         this.set(cu - 1, -1, cv - 1, BONE);
         this.set(cu + 1, -1, cv, axis(BONE, Direction.Axis.X));
         this.set(cu, -1, cv - 2, IRON_BARS);
         this.set(cu, 0, cv - 2, IRON_BARS);
      }

      /** A battering ram slung in its roofed frame, on wheels, its iron head towards the palace. */
      private void ram(int cu, int cv) {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -4; dv <= 4; dv++) {
               this.clear(cu + du, cv + dv, 1, 7);
               if (Math.abs(dv) <= 3) {
                  int dy = 3 + 2 - Math.abs(du);
                  this.set(cu + du, dy, cv + dv, du == 0 ? this.s.slab : this.s.roofUpper.setValue(StairBlock.FACING, inward(false, du)));
               }
            }
         }
         for (int du = -2; du <= 2; du += 4) {
            for (int dv = -3; dv <= 3; dv += 3) {
               this.set(cu + du, 1, cv + dv, axis(this.s.logAlt, Direction.Axis.X));
               this.set(cu + du, 2, cv + dv, this.s.logOld);
            }
         }
         for (int dv = -4; dv <= 3; dv++) {
            this.set(cu, 2, cv + dv, axis(this.s.beam, Direction.Axis.Z));
         }
         this.set(cu, 2, cv - 5, IRON);
         for (int dv = -2; dv <= 2; dv += 4) {
            this.set(cu, 3, cv + dv, Blocks.CHAIN.defaultBlockState());
            this.set(cu, 4, cv + dv, Blocks.CHAIN.defaultBlockState());
         }
      }

      /** A trebuchet: runners, two A-frames, the long arm cocked back, a box of stone for its weight, shot beside it. */
      private void trebuchet(int cu, int cv) {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -5; dv <= 4; dv++) {
               this.clear(cu + du, cv + dv, 1, 12);
            }
         }
         for (int side = -1; side <= 1; side += 2) {
            for (int dv = -3; dv <= 3; dv++) {
               this.set(cu + side, 1, cv + dv, axis(this.s.beam, Direction.Axis.Z));
            }
            for (int dy = 2; dy <= 6; dy++) {
               this.set(cu + side, dy, cv, this.s.logOld);
            }
            for (int k = 1; k <= 2; k++) {
               this.rail(cu + side, 1 + k, cv - 3 + k, this.s.fence);
               this.rail(cu + side, 1 + k, cv + 3 - k, this.s.fence);
            }
         }
         this.set(cu, 6, cv, axis(this.s.beam, Direction.Axis.X));
         for (int k = 1; k <= 5; k++) {
            this.set(cu, 6 + k, cv + k, this.s.logAlt);
         }
         this.set(cu, 5, cv - 1, this.s.logAlt);
         this.set(cu, 4, cv - 2, this.s.logAlt);
         this.set(cu, 3, cv - 2, Blocks.CHAIN.defaultBlockState());
         for (int du = -1; du <= 1; du++) {
            this.set(cu + du, 2, cv - 2, du == 0 ? STONE : this.s.planks);
         }
         this.set(cu, 10, cv + 5, Blocks.CHAIN.defaultBlockState());
         this.set(cu, 9, cv + 5, COBWEB);
         this.set(cu - 2, 1, cv + 4, STONE);
         this.set(cu + 2, 1, cv + 4, STONE);
         this.set(cu + 2, 2, cv + 4, STONE);
         this.set(cu + 2, 1, cv + 3, STONE);
      }

      /** A siege tower on wheels: three floors, hides on its front, the drawbridge down towards the wall. */
      private void siegeTower(int cu, int cv) {
         for (int du = -2; du <= 2; du++) {
            for (int dv = -4; dv <= 2; dv++) {
               this.clear(cu + du, cv + dv, 1, 14);
            }
         }
         for (int du = -1; du <= 1; du++) {
            for (int dv = -1; dv <= 1; dv++) {
               boolean corner = du != 0 && dv != 0, mid = du == 0 && dv == 0;
               for (int dy = 2; dy <= 12; dy++) {
                  if (mid) {
                     continue;
                  }
                  boolean floor = dy == 2 || dy == 7;
                  BlockState wall = corner ? this.s.logOld : dv == -1 ? (dy >= 8 && dy <= 10 ? AIR : BROWN_WOOL) : dv == 1 ? (dy % 5 == 0 ? this.s.planks : AIR) : this.s.planks;
                  this.set(cu + du, dy, cv + dv, floor && !corner ? this.s.planks : wall);
               }
               this.set(cu + du, 12, cv + dv, corner ? this.s.logOld : this.s.planks);
               if (!mid) {
                  this.set(cu + du, 13, cv + dv, this.s.fence);
               }
            }
         }
         this.set(cu, 2, cv, this.s.planks);
         this.set(cu, 7, cv, this.s.planks);
         this.set(cu, 12, cv, this.s.planks);
         for (int du = -2; du <= 2; du += 4) {
            for (int dv = -1; dv <= 1; dv += 2) {
               this.set(cu + du, 1, cv + dv, axis(this.s.logAlt, Direction.Axis.X));
               this.set(cu - du / 2, 1, cv + dv, axis(this.s.logAlt, Direction.Axis.X));
            }
         }
         for (int du = -1; du <= 1; du++) {
            this.set(cu + du, 7, cv - 2, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
            this.set(cu + du, 7, cv - 3, this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP));
         }
         this.set(cu - 1, 8, cv - 2, Blocks.CHAIN.defaultBlockState());
         this.set(cu + 1, 8, cv - 2, Blocks.CHAIN.defaultBlockState());
         for (int dy = 3; dy <= 6; dy++) {
            this.set(cu, dy, cv + 1, LADDER.setValue(LadderBlock.FACING, facingTowards(0, 1)));
            this.set(cu, dy, cv, this.s.logAlt);
         }
      }

      /** Two ballistae behind a row of mantlets, bolts loaded, and a stack of bolts. */
      private void ballistae(int cu, int cv) {
         for (int du = -3; du <= 3; du++) {
            for (int dv = -4; dv <= 2; dv++) {
               this.clear(cu + du, cv + dv, 1, 5);
            }
         }
         for (int side = -1; side <= 1; side += 2) {
            int u = cu + 2 * side;
            this.set(u, 1, cv, this.s.logOld);
            this.set(u, 1, cv + 1, this.stair(this.s.stairs, 0, -1));
            for (int dv = -1; dv <= 1; dv++) {
               this.set(u, 2, cv + dv, axis(this.s.beam, Direction.Axis.Z));
            }
            this.rail(u - 1, 2, cv - 1, this.s.fence);
            this.rail(u + 1, 2, cv - 1, this.s.fence);
            this.set(u, 3, cv - 1, BOLT.setValue(BlockStateProperties.FACING, Direction.NORTH));
            this.set(u, 3, cv, BOLT.setValue(BlockStateProperties.FACING, Direction.NORTH));
            // its mantlet: a wall of planks on a leaning frame
            for (int du = -1; du <= 1; du++) {
               this.set(u + du, 1, cv - 3, this.s.planks);
               this.set(u + du, 2, cv - 3, du == 0 ? this.s.trapdoor.setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, Direction.SOUTH) : this.s.planks);
               this.set(u + du, 3, cv - 3, this.s.slab);
            }
            this.set(u, 1, cv - 2, this.stair(this.s.stairs, 0, -1));
         }
         this.set(cu, 1, cv + 2, BARREL);
         this.set(cu, 2, cv + 2, BOLT);
         this.set(cu - 1, 1, cv + 2, BOLT);
      }

      /** The side the camp stands open on, snapped to the camp's own lines: {du, dv}; never the entrance. */
      private int[] openSide() {
         double a = this.openHalf > 0 ? this.openAt : this.toward(this.site == Camps.Site.RIVERBANK);
         if (Double.isNaN(a)) {
            return null;
         }
         return Math.abs(wrap(a - 0)) <= 55 ? new int[] {1, 0} : Math.abs(wrap(a - 180)) <= 55 ? new int[] {-1, 0} : a < 0 ? new int[] {0, -1} : null;
      }

      private boolean wet(int u, int v) {
         BlockPos p = this.at(u, 0, v);
         return Terrain.water(p.getX(), p.getZ()) != Terrain.NO_WATER || Terrain.streamWater(p.getX(), p.getZ()) != Terrain.NO_WATER;
      }

      /**
       * A timber landing out through the open side of the wall to the water: a deck on piles, mooring posts, a lamp,
       * racks of drying fish; and (`boat`) a barge tied up beside it, its sail furled.
       */
      private void jetty(boolean boat) {
         int[] dir = this.openSide();
         if (dir == null) {
            return;
         }
         int pu = -dir[1], pv = dir[0], first = -1;
         for (int t = 14; t <= 34 && first < 0; t++) {
            if (this.wet(dir[0] * t, dir[1] * t)) {
               first = t;
            }
         }
         int end = first < 0 ? this.reach + 1 : Math.min(first + 6, this.reach + 14);
         for (int t = 11; t <= end; t++) {
            for (int k = -1; k <= 1; k++) {
               int u = dir[0] * t + pu * k, v = dir[1] * t + pv * k;
               this.clear(u, v, 1, 5);
               this.set(u, 0, v, (this.hash(u, 11, v) % 5) == 0 ? this.s.slab.setValue(SlabBlock.TYPE, SlabType.TOP) : this.s.planks);
               if (k != 0 && t % 3 == 0) {
                  for (int dy = -1; dy >= -7; dy--) {
                     this.set(u, dy, v, this.s.logOld);
                  }
                  if (t > this.reach - 2) {
                     this.set(u, 1, v, this.s.logOld);
                     if (t % 6 == 0) {
                        this.set(u, 2, v, this.s.fence);
                        this.set(u, 3, v, LANTERN);
                     }
                  }
               }
            }
         }
         // racks by the head of the landing
         for (int k = 3; k <= 5; k++) {
            int u = dir[0] * 12 + pu * k, v = dir[1] * 12 + pv * k;
            if (this.free(u, 1, v)) {
               this.rail(u, 1, v, this.s.fence);
               this.rail(u, 2, v, this.s.fence);
               this.set(u, 3, v, k == 4 ? COBWEB : this.s.fence);
            }
         }
         this.set(dir[0] * 13 - pu * 3, 1, dir[1] * 13 - pv * 3, BARREL);
         this.set(dir[0] * 13 - pu * 4, 1, dir[1] * 13 - pv * 4, BARREL);
         if (!boat || first < 0) {
            return;
         }
         // the barge: five long, three wide, lying along the landing's end
         BlockPos p = this.at(dir[0] * (first + 3), 0, dir[1] * (first + 3));
         int level = Math.max(Terrain.water(p.getX(), p.getZ()), Terrain.streamWater(p.getX(), p.getZ())) - this.camp.y();
         if (level > 0 || level < -6) {
            return;
         }
         for (int t = first + 1; t <= first + 5; t++) {
            for (int k = 3; k <= 5; k++) {
               int u = dir[0] * t + pu * k, v = dir[1] * t + pv * k;
               boolean endOf = t == first + 1 || t == first + 5, side = k != 4;
               this.clear(u, v, level + 1, level + 6);
               this.set(u, level, v, this.s.planks);
               if (endOf) {
                  this.set(u, level + 1, v, k == 4 ? this.s.planks : this.s.slab);
               } else if (side) {
                  this.set(u, level + 1, v, this.s.trapdoor.setValue(TrapDoorBlock.OPEN, true).setValue(TrapDoorBlock.FACING, facingTowards(pu * (k == 3 ? -1 : 1), pv * (k == 3 ? -1 : 1))));
               }
            }
         }
         int mu = dir[0] * (first + 3) + pu * 4, mv = dir[1] * (first + 3) + pv * 4;
         for (int dy = 1; dy <= 6; dy++) {
            this.set(mu, level + dy, mv, dy <= 5 ? this.s.fence : this.s.slab);
         }
         for (int dy = 4; dy <= 5; dy++) {
            this.set(mu + dir[0], level + dy, mv + dir[1], this.s.cloth);
            this.set(mu - dir[0], level + dy, mv - dir[1], this.s.cloth);
         }
         this.set(mu + dir[0], level + 1, mv + dir[1], BARREL);
      }

      /**
       * The mine: a cutting from the camp's open side to the first rock, a timbered mouth with lamps, the drift
       * running in to its face of ore, heaps by the door and a hoist with its bucket.
       */
      private void adit() {
         int[] dir = this.openSide();
         if (dir == null) {
            dir = new int[] {0, -1};
         }
         int pu = -dir[1], pv = dir[0], mouth = -1;
         for (int t = 15; t <= this.reach + 14 && mouth < 0; t++) {
            BlockPos p = this.at(dir[0] * t, 0, dir[1] * t);
            if (Terrain.height(p.getX(), p.getZ()) >= this.camp.y() + 5) {
               mouth = t;
            }
         }
         if (mouth < 0) {
            return;
         }
         for (int t = 14; t <= mouth + 8; t++) {
            boolean inside = t > mouth, frame = t == mouth || inside && (t - mouth) % 3 == 0;
            for (int k = -2; k <= 2; k++) {
               int u = dir[0] * t + pu * k, v = dir[1] * t + pv * k;
               if (Math.abs(k) <= 1) {
                  this.clear(u, v, 1, inside ? 3 : 6);
                  this.set(u, 0, v, (this.hash(u, 12, v) & 1) == 0 ? this.s.trodA : GRAVEL);
               } else if (frame) {
                  for (int dy = 1; dy <= 3; dy++) {
                     this.set(u, dy, v, this.s.logOld);
                  }
               }
               if (frame) {
                  this.set(u, 4, v, axis(this.s.beam, pu != 0 ? Direction.Axis.X : Direction.Axis.Z));
               }
            }
            if (t == mouth) {
               for (int k = -1; k <= 1; k += 2) {
                  this.set(dir[0] * t + pu * k, 3, dir[1] * t + pv * k, LANTERN.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
               }
            }
         }
         // the face
         for (int k = -1; k <= 1; k++) {
            for (int dy = 1; dy <= 3; dy++) {
               int u = dir[0] * (mouth + 9) + pu * k, v = dir[1] * (mouth + 9) + pv * k;
               int h = this.hash(u, dy, v) % 5;
               this.set(u, dy, v, h == 0 ? IRON_ORE : h == 1 ? COAL_ORE : STONE);
            }
         }
         this.set(dir[0] * (mouth + 7) + pu, 1, dir[1] * (mouth + 7) + pv, RAW_IRON);
         this.set(dir[0] * (mouth + 4) - pu, 1, dir[1] * (mouth + 4) - pv, LANTERN);
         // heaps by the door, and the hoist
         for (int k = -3; k <= 3; k += 6) {
            int u = dir[0] * 13 + pu * k, v = dir[1] * 13 + pv * k;
            if (this.free(u, 1, v)) {
               this.set(u, 1, v, k < 0 ? COAL : RAW_IRON);
               this.set(u - dir[0], 1, v - dir[1], k < 0 ? COAL : STONE);
            }
         }
         int hu = dir[0] * 12 + pu * 4, hv = dir[1] * 12 + pv * 4;
         for (int dy = 1; dy <= 6; dy++) {
            this.set(hu, dy, hv, this.s.logOld);
         }
         for (int k = 1; k <= 3; k++) {
            this.set(hu - pu * k, 6, hv - pv * k, axis(this.s.beam, pu != 0 ? Direction.Axis.X : Direction.Axis.Z));
         }
         this.set(hu - pu, 5, hv - pv, this.s.fence);
         this.set(hu - pu * 3, 5, hv - pv * 3, Blocks.CHAIN.defaultBlockState());
         this.set(hu - pu * 3, 4, hv - pv * 3, Blocks.CHAIN.defaultBlockState());
         this.set(hu - pu * 3, 3, hv - pv * 3, BARREL);
      }

      /** The horizontal direction pointing along (du, dv) in the camp's own frame. */
      private static Direction facingTowards(int du, int dv) {
         if (Math.abs(du) >= Math.abs(dv)) {
            return du >= 0 ? Direction.EAST : Direction.WEST;
         }
         return dv >= 0 ? Direction.SOUTH : Direction.NORTH;
      }
   }
}
