package com.hollowcrown;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBannerBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * The built camps (docs/CAMP_DESIGN.md, locked 2026-12-17): the hunters' old expedition camp, overrun. An earth bank
 * and a palisade of logs inside a shallow ditch, one entrance between two towers facing out along the route, canvas
 * tents round a sunken hearth, the elite's red command tent at the back, and in the middle the waygate: an arch of
 * old tuff, older than the camp.
 *
 * <p>Generation lays the camp as it stands abandoned: hearth cold, waygate dark, no banners. Two calls change it
 * in a running world (Solo Leveling makes them by reflection): {@link #dress} hangs the garrison's banners and
 * trophies in its family's colour and lights its fire; {@link #secure} takes them down, lights the waygate (keystone,
 * cyan braziers, a glow in the opening) and the camp's own fire. Banners and skulls are only ever placed at run time,
 * because they need block entities.
 *
 * <p>Built so far: one middle camp, {@code verdant-mouth}, as the first to be shown to the owner. The others keep
 * their placeholder until it is approved. Everything is a pure function of the camp, the same in every world.
 */
public final class CampBuild {


   /** How far the build reaches from the centre, ditch included; the land is flat to here. */
   static final int REACH = Camps.BUILT_REACH;

   // the camp's blocks
   private static final BlockState AIR = Blocks.AIR.defaultBlockState();
   private static final BlockState GRASS = Blocks.GRASS_BLOCK.defaultBlockState(), DIRT = Blocks.DIRT.defaultBlockState();
   private static final BlockState COARSE = Blocks.COARSE_DIRT.defaultBlockState(), PODZOL = Blocks.PODZOL.defaultBlockState();
   private static final BlockState PATH = Blocks.DIRT_PATH.defaultBlockState(), ROOTED = Blocks.ROOTED_DIRT.defaultBlockState();
   private static final BlockState MUD = Blocks.MUD.defaultBlockState(), MOSS_CARPET = Blocks.MOSS_CARPET.defaultBlockState();
   private static final BlockState FERN = Blocks.FERN.defaultBlockState();
   private static final BlockState LOG = Blocks.SPRUCE_LOG.defaultBlockState(), STRIPPED = Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState();
   private static final BlockState DARK_LOG = Blocks.DARK_OAK_LOG.defaultBlockState(), STRIPPED_DARK = Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
   private static final BlockState FENCE = Blocks.SPRUCE_FENCE.defaultBlockState(), PLANKS = Blocks.SPRUCE_PLANKS.defaultBlockState();
   private static final BlockState SLAB = Blocks.SPRUCE_SLAB.defaultBlockState(), STAIRS = Blocks.SPRUCE_STAIRS.defaultBlockState();
   private static final BlockState TRAPDOOR = Blocks.SPRUCE_TRAPDOOR.defaultBlockState();
   private static final BlockState BARREL = Blocks.BARREL.defaultBlockState(), HAY = Blocks.HAY_BLOCK.defaultBlockState();
   private static final BlockState COBWEB = Blocks.COBWEB.defaultBlockState(), LANTERN = Blocks.LANTERN.defaultBlockState();
   private static final BlockState LECTERN = Blocks.LECTERN.defaultBlockState();
   private static final BlockState COBBLE = Blocks.COBBLESTONE.defaultBlockState(), MOSSY_COBBLE = Blocks.MOSSY_COBBLESTONE.defaultBlockState();
   private static final BlockState STONE = Blocks.STONE.defaultBlockState(), COBBLE_SLAB = Blocks.COBBLESTONE_SLAB.defaultBlockState();
   // canvas: smooth sandstone reads as aged canvas, with true slopes; the pavilion in smooth red sandstone
   private static final BlockState CLOTH = Blocks.SMOOTH_SANDSTONE.defaultBlockState(), CLOTH_WORN = Blocks.SANDSTONE.defaultBlockState();
   private static final BlockState CLOTH_STAIRS = Blocks.SMOOTH_SANDSTONE_STAIRS.defaultBlockState(), CLOTH_WORN_STAIRS = Blocks.SANDSTONE_STAIRS.defaultBlockState();
   private static final BlockState CLOTH_SLAB = Blocks.SMOOTH_SANDSTONE_SLAB.defaultBlockState(), CLOTH_WORN_SLAB = Blocks.SANDSTONE_SLAB.defaultBlockState();
   private static final BlockState PAVILION = Blocks.SMOOTH_RED_SANDSTONE.defaultBlockState(), PAVILION_STAIRS = Blocks.SMOOTH_RED_SANDSTONE_STAIRS.defaultBlockState();
   private static final BlockState PAVILION_SLAB = Blocks.SMOOTH_RED_SANDSTONE_SLAB.defaultBlockState();
   private static final BlockState RED_C = Blocks.RED_CARPET.defaultBlockState();
   private static final BlockState BROWN_C = Blocks.BROWN_CARPET.defaultBlockState();
   // the waygate: old tuff
   private static final BlockState TUFF_BRICKS = Blocks.TUFF_BRICKS.defaultBlockState(), RUNE = Blocks.CHISELED_TUFF_BRICKS.defaultBlockState();
   private static final BlockState POLISHED_TUFF = Blocks.POLISHED_TUFF.defaultBlockState(), CHISELED_TUFF = Blocks.CHISELED_TUFF.defaultBlockState();
   private static final BlockState TUFF_STAIRS = Blocks.TUFF_BRICK_STAIRS.defaultBlockState(), TUFF_SLAB = Blocks.TUFF_BRICK_SLAB.defaultBlockState();
   private static final BlockState MOSSY_TUFF = Blocks.MOSSY_STONE_BRICKS.defaultBlockState();
   private static final BlockState COLD_BRAZIER = Blocks.SOUL_CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false);
   private static final BlockState COLD_HEARTH = Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, false);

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

   // ---------------------------------------------------------------- the build

   /**
    * Draws the camp in its own frame: u to the right, v towards the entrance (the camp's front, out along the route),
    * dy above the camp's ground. Turned to face the route as it is written.
    */
   private static final class Builder {
      private final Camps.Camp camp;
      private final Rotation rotation;
      private final Map<Long, BlockState> blocks = new HashMap<>();
      private final List<BlockPos> braziers = new ArrayList<>(), glow = new ArrayList<>();
      private final List<BlockPos> wallBanners = new ArrayList<>(), poleBanners = new ArrayList<>(), stakes = new ArrayList<>();
      private BlockPos keystone, hearth;

      Builder(Camps.Camp camp) {
         this.camp = camp;
         // the front faces away from the centre, along whichever axis the camp lies further out on
         if (Math.abs(camp.z()) >= Math.abs(camp.x())) {
            this.rotation = camp.z() >= 0 ? Rotation.NONE : Rotation.CLOCKWISE_180;
         } else {
            this.rotation = camp.x() >= 0 ? Rotation.COUNTERCLOCKWISE_90 : Rotation.CLOCKWISE_90;
         }
      }

      Plan build() {
         this.ground();
         this.bank();
         this.palisade();
         this.towers();
         this.waygate();
         this.hearth();
         this.tent(-9, 3, true, true, 5, 5, false, 1);
         this.tent(9, 3, true, false, 5, 5, false, 2);
         this.tent(-8, -6, true, true, 5, 5, false, 3);
         this.tent(8, -6, true, false, 5, 5, true, 4);
         this.commandTent();
         this.props();
         return new Plan(this.rotation, Map.copyOf(this.blocks), this.keystone, List.copyOf(this.braziers), this.hearth, List.copyOf(this.glow),
               List.copyOf(this.wallBanners), List.copyOf(this.poleBanners), List.copyOf(this.stakes));
      }

      // -- frame

      private BlockPos at(int u, int dy, int v) {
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
         this.blocks.put(this.at(u, dy, v).asLong(), state.rotate(this.rotation));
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

      private static boolean entrance(int u, int v) {
         return v > 0 && Math.abs(u) <= 2;
      }

      // -- ground: trampled where feet go, clean grass where they do not

      private void ground() {
         for (int u = -REACH; u <= REACH; u++) {
            for (int v = -REACH; v <= REACH; v++) {
               double d = dist(u, v);
               if (d > REACH + 0.5) {
                  continue;
               }
               for (int dy = 1; dy <= 14; dy++) {
                  this.set(u, dy, v, AIR);
               }
               this.set(u, -1, v, DIRT);
               double worn = this.patch(u, v, 4.5, 301);
               BlockState top;
               if (Math.abs(u) <= 1 && v >= 2 && d <= 19.5 || Math.abs(u) == 2 && v >= 3 && d <= 19.5 && worn < 0.2) {
                  top = PATH; // the avenue from the entrance to the waygate
               } else if (d <= 14.5 && (worn < -0.25 || dist(u, v - 6) < 4.0)) {
                  top = (this.hash(u, 0, v) & 3) == 0 ? ROOTED : COARSE;
               } else if (d <= 14.5 && worn > 0.45) {
                  top = PODZOL;
               } else {
                  top = GRASS;
               }
               this.set(u, 0, v, top);
               // Verdant: moss and ferns where nobody walks, under the palisade and between the tents
               if (top == GRASS && d > 11.5 && d <= 14.5 && (this.hash(u, 1, v) % 7) == 0) {
                  this.set(u, 1, v, (this.hash(u, 2, v) & 1) == 0 ? MOSS_CARPET : FERN);
               }
            }
         }
      }

      // -- the earth bank, and a shallow ditch outside it with a causeway at the entrance

      private void bank() {
         for (int u = -REACH; u <= REACH; u++) {
            for (int v = -REACH; v <= REACH; v++) {
               double d = dist(u, v);
               if (entrance(u, v)) {
                  continue;
               }
               if (d > 14.5 && d <= 16.5) {
                  this.set(u, 0, v, DIRT);
                  this.set(u, 1, v, d > 16.0 || this.patch(u, v, 3, 302) > 0.3 ? GRASS : COARSE);
               } else if (d > 17.5 && d <= 19.5) {
                  this.set(u, 0, v, AIR);
                  this.set(u, -1, v, this.patch(u, v, 3, 303) > 0.1 ? MUD : COARSE);
               }
            }
         }
      }

      // -- the palisade on the bank: logs of uneven height, pointed tops, one stretch broken down

      private void palisade() {
         for (int u = -REACH; u <= REACH; u++) {
            for (int v = -REACH; v <= REACH; v++) {
               double d = dist(u, v);
               if (d <= 15.0 || d > 16.0 || entrance(u, v) || Math.abs(Math.abs(u) - 4) <= 1 && v >= 13) {
                  continue;
               }
               double angle = Math.toDegrees(Math.atan2(v, u));
               int h = this.hash(u, 0, v);
               if (angle > -150 && angle < -128) {
                  // broken: stumps, and the rest lying outward over the bank
                  if (h % 3 == 0) {
                     this.set(u, 2, v, STRIPPED);
                  }
                  continue;
               }
               int height = 3 + (h % 4 == 0 ? 1 : 0) + (h % 11 == 0 ? 1 : 0);
               BlockState log = h % 5 == 0 ? STRIPPED : LOG;
               for (int dy = 2; dy < 2 + height; dy++) {
                  this.set(u, dy, v, log);
               }
               this.set(u, 2 + height, v, FENCE);
            }
         }
         // the fallen logs at the breach, lying out across the bank and the ditch
         this.fallen(-11, -11, -13, -14, 3);
         this.fallen(-9, -12, -10, -15, 4);
         // a brace on the inside every few logs
         for (int i = 0; i < 360; i += 20) {
            double a = Math.toRadians(i);
            int u = (int) Math.round(Math.cos(a) * 14.2), v = (int) Math.round(Math.sin(a) * 14.2);
            if (!entrance(u, v) && v < 12 && !(i > 210 && i < 232) && this.free(u, 1, v)) {
               this.set(u, 1, v, STAIRS.setValue(StairBlock.FACING, facingTowards(-u, -v).getOpposite()));
            }
         }
      }

      private void fallen(int u0, int v0, int u1, int v1, int dy) {
         int steps = Math.max(Math.abs(u1 - u0), Math.abs(v1 - v0));
         boolean alongU = Math.abs(u1 - u0) >= Math.abs(v1 - v0);
         BlockState log = STRIPPED.setValue(RotatedPillarBlock.AXIS, alongU ? Direction.Axis.X : Direction.Axis.Z);
         for (int i = 0; i <= steps; i++) {
            int u = u0 + (u1 - u0) * i / steps, v = v0 + (v1 - v0) * i / steps;
            double d = dist(u, v);
            int ground = d > 14.5 && d <= 16.5 ? 2 : d > 17.5 ? 0 : 1;
            this.set(u, Math.max(ground, dy - i), v, log);
         }
      }

      // -- two gate towers and the lintel between them, where the garrison's banners hang

      private void towers() {
         for (int side = -1; side <= 1; side += 2) {
            int cu = 4 * side, cv = 15;
            for (int du = -1; du <= 1; du++) {
               for (int dv = -1; dv <= 1; dv++) {
                  int u = cu + du, v = cv + dv;
                  boolean corner = du != 0 && dv != 0;
                  this.set(u, 0, v, COARSE);
                  if (corner) {
                     for (int dy = 1; dy <= 7; dy++) {
                        this.set(u, dy, v, DARK_LOG);
                     }
                  } else {
                     this.set(u, 1, v, AIR);
                     this.set(u, 5, v, PLANKS);
                     this.set(u, 6, v, du == 0 && dv == 0 ? AIR : FENCE);
                  }
                  // a small pyramid roof
                  if (du == 0 && dv == 0) {
                     this.set(u, 8, v, PLANKS);
                     this.set(u, 9, v, SLAB);
                  } else if (!corner) {
                     this.set(u, 8, v, STAIRS.setValue(StairBlock.FACING, facingTowards(-du, -dv)));
                  } else {
                     this.set(u, 8, v, SLAB);
                  }
               }
            }
            // a lantern hung under the platform
            this.set(cu, 4, cv, LANTERN.setValue(net.minecraft.world.level.block.LanternBlock.HANGING, true));
            // the back of the tower boarded, with a ladder up it from inside the camp
            for (int dy = 1; dy <= 4; dy++) {
               this.set(cu, dy, cv - 1, PLANKS);
               this.set(cu, dy, cv - 2, Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, Direction.NORTH));
            }
         }
         // the lintel over the entrance, and the banners' places hanging from its front
         for (int u = -3; u <= 3; u++) {
            this.set(u, 7, 15, STRIPPED_DARK.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
         }
         for (int u = -1; u <= 1; u += 2) {
            this.wallBanners.add(this.at(u, 7, 16));
         }
         // stakes outside the entrance for the garrison's trophies
         for (int side = -1; side <= 1; side += 2) {
            int u = 3 * side, v = 18;
            this.set(u, 0, v, COARSE);
            this.set(u, 1, v, FENCE);
            this.set(u, 2, v, FENCE);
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
            // feet of the pillars
            this.set(u, 1, -1, TUFF_STAIRS.setValue(StairBlock.FACING, Direction.SOUTH));
            this.set(u, 1, 1, TUFF_STAIRS.setValue(StairBlock.FACING, Direction.NORTH));
            this.set(u + side, 1, 0, TUFF_STAIRS.setValue(StairBlock.FACING, facingTowards(-side, 0)));
            // the opening's upper corners rounded off
            this.set(side, 5, 0, TUFF_STAIRS.setValue(StairBlock.FACING, facingTowards(side, 0)).setValue(StairBlock.HALF, Half.TOP));
            // the lintel's flared ends, and a cold brazier on each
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

      private void hearth() {
         int hv = 6;
         for (int du = -1; du <= 1; du++) {
            for (int dv = -1; dv <= 1; dv++) {
               if (du == 0 && dv == 0) {
                  this.set(0, 0, hv, COLD_HEARTH);
                  this.set(0, -1, hv, STONE);
               } else {
                  int h = this.hash(du, 0, hv + dv);
                  this.set(du, 0, hv + dv, h % 3 == 0 ? MOSSY_COBBLE : COBBLE);
                  if (du == 0 || dv == 0) {
                     this.set(du, 1, hv + dv, COBBLE_SLAB);
                  }
               }
            }
         }
         this.hearth = this.at(0, 0, hv);
         for (int side = -1; side <= 1; side += 2) {
            for (int v = hv - 1; v <= hv + 1; v++) {
               this.set(3 * side, 1, v, STRIPPED.setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z));
            }
         }
      }

      // -- a canvas tent: a true slope of stairs (aged canvas), a slab ridge, poles at both ends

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
         int half = len / 2, w2 = wid / 2;
         for (int l = -half; l <= half; l++) {
            boolean back = openHigh ? l == -half : l == half;
            boolean front = openHigh ? l == half : l == -half;
            for (int w = -w2; w <= w2; w++) {
               int u = along ? cu + l : cu + w, v = along ? cv + w : cv + l;
               int aw = Math.abs(w);
               int roof = w2 - aw + 1; // dy of the canvas over this strip
               // weathered patches of whole blocks, not speckle
               boolean worn = this.patch(u, v, 2.5, 310 + seed) > 0.3;
               this.set(u, 0, v, COARSE);
               if (aw > 0) {
                  this.set(u, roof, v, (worn ? CLOTH_WORN_STAIRS : CLOTH_STAIRS).setValue(StairBlock.FACING, inward(along, w)));
               } else {
                  this.set(u, roof - 1, v, worn ? CLOTH_WORN : CLOTH);
                  this.set(u, roof, v, worn ? CLOTH_WORN_SLAB : CLOTH_SLAB);
               }
               if (back) {
                  for (int dy = 1; dy < (aw == 0 ? roof - 1 : roof); dy++) {
                     this.set(u, dy, v, worn ? CLOTH_WORN : CLOTH);
                  }
               }
               if (torn && l == 0 && w == -1) {
                  this.set(u, roof, v, AIR);
               }
               if (front && w == 0) {
                  for (int dy = 1; dy < roof - 1; dy++) {
                     this.set(u, dy, v, FENCE);
                  }
               }
               if ((front || back) && w == 0) {
                  // the pole runs up through the ridge, so it stands on something
                  this.set(u, roof, v, FENCE);
                  this.set(u, roof + 1, v, FENCE);
               }
            }
         }
         // a bedroll and a barrel inside, cobwebs in one
         int bu = along ? cu : cu - 1, bv = along ? cv - 1 : cv;
         this.set(bu, 1, bv, BROWN_C);
         int ru = along ? cu + (openHigh ? -1 : 1) : cu + 1, rv = along ? cv + 1 : cv + (openHigh ? -1 : 1);
         this.set(ru, 1, rv, BARREL.setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP));
         if (seed % 2 == 1) {
            int wu = along ? cu + (openHigh ? -1 : 1) : cu - 1, wv = along ? cv - 1 : cv + (openHigh ? -1 : 1);
            this.set(wu, 1, wv, COBWEB);
         }
         // stakes at the four corners, a step out
         for (int a = -1; a <= 1; a += 2) {
            for (int b = -1; b <= 1; b += 2) {
               int u = along ? cu + a * half : cu + a * (w2 + 1), v = along ? cv + b * (w2 + 1) : cv + b * half;
               if (this.free(u, 1, v)) {
                  this.set(u, 1, v, FENCE);
               }
            }
         }
      }

      // -- the elite's command tent at the back: a red pavilion over canvas walls, its banner poles in front

      private void commandTent() {
         int cv = -10, half = 4, w2 = 3;
         for (int u = -half; u <= half; u++) {
            boolean end = Math.abs(u) == half;
            for (int w = -w2; w <= w2; w++) {
               int v = cv + w, aw = Math.abs(w);
               this.set(u, 0, v, aw <= 2 && !end ? PODZOL : COARSE);
               Direction in = w > 0 ? Direction.NORTH : Direction.SOUTH;
               if (aw == w2) {
                  // canvas walls two high, a doorway in the middle of the front, the red eave over them
                  boolean door = w > 0 && Math.abs(u) <= 1;
                  for (int dy = 1; dy <= 2; dy++) {
                     this.set(u, dy, v, door ? AIR : CLOTH);
                  }
                  this.set(u, 3, v, PAVILION_STAIRS.setValue(StairBlock.FACING, in));
               } else if (aw > 0) {
                  int roof = w2 - aw + 3; // 4, 5
                  this.set(u, roof, v, PAVILION_STAIRS.setValue(StairBlock.FACING, in));
                  if (end) {
                     for (int dy = 1; dy < roof; dy++) {
                        this.set(u, dy, v, CLOTH);
                     }
                  }
               } else {
                  this.set(u, 5, v, PAVILION);
                  this.set(u, 6, v, PAVILION_SLAB);
                  if (end) {
                     for (int dy = 1; dy < 5; dy++) {
                        this.set(u, dy, v, CLOTH);
                     }
                     this.set(u, 6, v, FENCE);
                     this.set(u, 7, v, FENCE);
                  }
               }
            }
         }
         // inside: a red floor, the map table, barrels
         for (int u = -2; u <= 2; u++) {
            for (int w = -1; w <= 1; w++) {
               this.set(u, 1, cv + w, RED_C);
            }
         }
         this.set(0, 1, cv - 1, LECTERN.setValue(net.minecraft.world.level.block.LecternBlock.FACING, Direction.SOUTH));
         this.set(-3, 1, cv - 2, BARREL);
         this.set(3, 1, cv - 2, BARREL);
         this.set(3, 2, cv - 2, BARREL.setValue(net.minecraft.world.level.block.BarrelBlock.FACING, Direction.UP));
         // the banner poles before the door
         for (int side = -1; side <= 1; side += 2) {
            int u = 3 * side, v = cv + w2 + 2;
            for (int dy = 1; dy <= 3; dy++) {
               this.set(u, dy, v, FENCE);
            }
            this.poleBanners.add(this.at(u, 4, v));
         }
      }

      // -- what an expedition leaves: supplies by the entrance, a cart's load, a weapon rack

      private void props() {
         // crates and barrels in a stack left of the avenue
         int[][] crates = {{-5, 11, 1}, {-6, 11, 2}, {-6, 12, 1}, {-5, 12, 0}, {-7, 10, 1}};
         for (int[] c : crates) {
            for (int dy = 1; dy <= c[2]; dy++) {
               this.set(c[0], dy, c[1], (this.hash(c[0], dy, c[1]) & 1) == 0 ? BARREL : PLANKS);
            }
            this.set(c[0], c[2] + 1, c[1], c[2] > 0 ? TRAPDOOR : AIR);
         }
         // hay for the horses, right of the avenue, and a toppled crate
         this.set(5, 1, 11, HAY);
         this.set(6, 1, 11, HAY);
         this.set(6, 2, 11, HAY);
         this.set(6, 1, 12, HAY.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
         this.set(4, 1, 9, TRAPDOOR);
         // a hitching rail
         for (int v = 7; v <= 10; v++) {
            this.set(7, 1, v, FENCE);
         }
         // a weapon rack beside the command tent: fence posts and a stripped log across
         for (int u = -8; u <= -6; u++) {
            this.set(u, 1, -11, u == -7 ? AIR : FENCE);
            this.set(u, 2, -11, STRIPPED.setValue(RotatedPillarBlock.AXIS, Direction.Axis.X));
         }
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
