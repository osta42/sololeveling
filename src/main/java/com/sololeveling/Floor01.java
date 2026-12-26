package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundStopSoundPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChiseledBookShelfBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.WallSide;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * Floor 1, the Admitting Hall (docs/floors/01-admitting-hall.md): rows of benches face one desk; the dead still wait
 * there, and rise. The room as blocks and the order of the fight are here, its shapes in {@link Floor01Shapes}, the
 * three who fight in {@link Floor01Mobs}.
 */
public final class Floor01 extends FloorPlan {
   static DeferredHolder<EntityType<?>, EntityType<Floor01Mobs.Waiting>> waiting;
   static DeferredHolder<EntityType<?>, EntityType<Floor01Mobs.Clerk>> clerk;
   static DeferredHolder<EntityType<?>, EntityType<Floor01Mobs.Porter>> porter;

   /** The bench rows, from the lift to the desk. */
   static final int[] ROWS = {29, 24, 19, 14, 0, -5, -10, -15};
   /** Who waits: group, row's z, x; the last figure is how many hunters it takes for this one to come. */
   static final int[][] SEATS = {{1, 29, -6, 1}, {2, 19, 6, 1}, {2, 19, 11, 1}, {2, 19, -6, 1}, {2, 19, -11, 3}, {3, 14, -18, 1}, {3, 14, -22, 1}, {4, 0, 18, 1},
      {5, -15, -11, 1}, {5, -15, -6, 1}, {5, -15, 6, 1}, {5, -15, 11, 1}, {5, -15, -20, 3}};
   /** The settled dead, who never stand: row's z, x, and how they lie. Never within 2 blocks of a seat above. */
   static final int[][] SETTLED = {{29, 8, 0}, {29, 20, 2}, {29, -10, 1}, {29, -19, 0}, {24, 6, 2}, {24, 11, 1}, {24, -7, 0}, {24, -18, 2}, {24, 20, 3}, {19, 17, 1}, {19, 21, 0}, {19, -17, 2},
      {14, 7, 1}, {14, 18, 2}, {14, -8, 3}, {0, -6, 2}, {0, -11, 0}, {0, 9, 1}, {-5, 8, 0}, {-5, -19, 1}, {-10, -9, 2}, {-10, 19, 0}};
   private static final int[] WINDOWS = {31, 19, 7, -5, -17};
   private static final ResourceLocation TONE = ResourceLocation.withDefaultNamespace("ambient.soul_sand_valley.loop");

   public Floor01() {
      super(1);
   }

   // ---------------------------------------------------------------- the bell, which floor 19 rings again

   /** One clear D6 that fills the hall. No other thing on floors 1 and 19 uses its sample. */
   public static final SoundEvent BELL = SoundEvent.createFixedRangeEvent(ResourceLocation.fromNamespaceAndPath("floor01", "desk_bell"), 160.0F);
   public static final SoundEvent BELL_TAIL = SoundEvent.createFixedRangeEvent(ResourceLocation.fromNamespaceAndPath("floor01", "desk_bell_tail"), 160.0F);

   /**
    * Carves the desk bell where the shape's origin now is ({@code s.at(...)}), in sixteenths of a block: bones
    * {@code bell}, {@code button} and {@code wave}. {@code Floor01Art.bell(pose, since)} moves them after a strike.
    */
   public static void bell(SculptProps s) {
      Floor01Shapes.bell(s);
   }

   /** Strikes it once: its state counts up, so its art plays, and the note sounds. Places are the floor's own. */
   public static void strike(FloorStage stage, FloorProp bell, double x, double y, double z) {
      if (bell != null) {
         bell.state(bell.state() + 1);
      }
      stage.sound(BELL, x, y, z, 1.0F, 1.0F);
      stage.after(3, () -> stage.sound(BELL_TAIL, x, y, z, 1.0F, 1.0F));
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-46, -3, -60, 46, 37, 60);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, 3, 53);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -28);
   }

   /** The y of the vault's lowest block over a place: a wide barrel along the hall, cut by one across each bay. */
   static int vault(int x, int z) {
      double across = 20 + 13 * Math.sqrt(Math.max(0, 1 - x * x / 1764.0));
      int d = Math.floorMod(z - 1, 12);
      double off = Math.abs(d - 6), along = 21 + 11 * Math.sqrt(1 - off * off / 38.5);
      return (int)Math.round(Math.max(across, along));
   }

   private static boolean inside(int x, int z) {
      return z <= 47 && z >= -56 && Math.abs(x) <= (z >= -49 ? 41 : 30);
   }

   private static BlockState stair(Block block, Direction up, boolean hanging) {
      return block.defaultBlockState().setValue(StairBlock.FACING, up).setValue(StairBlock.HALF, hanging ? Half.TOP : Half.BOTTOM);
   }

   private static BlockState light(int level) {
      return Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, level);
   }

   private static BlockState parapet(boolean alongX) {
      BlockState wall = Blocks.POLISHED_BLACKSTONE_BRICK_WALL.defaultBlockState();
      return alongX ? wall.setValue(WallBlock.EAST_WALL, WallSide.LOW).setValue(WallBlock.WEST_WALL, WallSide.LOW)
         : wall.setValue(WallBlock.NORTH_WALL, WallSide.LOW).setValue(WallBlock.SOUTH_WALL, WallSide.LOW);
   }

   @Override
   protected void build(FloorCanvas c) {
      this.ground(c);
      this.shell(c);
      this.pillars(c);
      this.landing(c);
      this.desk(c);
      this.fittings(c);
      this.lights(c);
   }

   private void ground(FloorCanvas c) {
      for (int x = -41; x <= 41; x++) {
         for (int z = -56; z <= 36; z++) {
            if (!inside(x, z)) {
               continue;
            }
            boolean pale = (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0;
            // the false windows' light lies on the floor in long slanted shapes
            boolean day = false;
            for (int w : WINDOWS) {
               int in = 41 - Math.abs(x);
               day |= in >= 1 && in <= 17 && Math.abs(z - w + in / 4) <= 2 && Math.floorMod(z - w + in / 4, 3) != 2;
            }
            if (pale) {
               c.set(x, -1, z, day ? Blocks.POLISHED_DIORITE : Blocks.POLISHED_TUFF);
            } else if (day) {
               c.set(x, -1, z, Blocks.POLISHED_ANDESITE);
            } else {
               c.set(x, -1, z, Sculpt.DTILE);
            }
         }
      }
      for (int row : ROWS) {
         for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 16; i++) {
               int x = side * (i < 8 ? 5 + i : 8 + i);
               c.set(x, -1, row, Sculpt.OAK);
               c.set(x, -1, row - 1, Sculpt.hash(x, 3, row) < 0.35 ? Sculpt.SPRUCE : Sculpt.OAK);
            }
         }
      }
      for (int z = -38; z <= 36; z++) {
         for (int x = -2; x <= 2; x++) {
            if (z < -10 && Math.abs(x) < 2 && Sculpt.hash(x, 9, z) < 0.3) {
               c.set(x, -1, z, Blocks.RED_TERRACOTTA);
            } else {
               c.set(x, -1, z, Sculpt.RED);
            }
         }
         c.set(-3, -1, z, Sculpt.BRASS);
         c.set(3, -1, z, Sculpt.BRASS);
      }
   }

   private void shell(FloorCanvas c) {
      for (int x = -41; x <= 41; x++) {
         for (int z = -56; z <= 47; z++) {
            if (!inside(x, z)) {
               continue;
            }
            int h = vault(x, z), up = h;
            for (Direction d : Direction.Plane.HORIZONTAL) {
               if (inside(x + d.getStepX(), z + d.getStepZ())) {
                  up = Math.max(up, vault(x + d.getStepX(), z + d.getStepZ()));
               }
            }
            int d = Math.floorMod(z - 1, 12);
            double off = Math.abs(d - 6), across = 20 + 13 * Math.sqrt(1 - x * x / 1764.0), along = 21 + 11 * Math.sqrt(1 - off * off / 38.5);
            boolean rib = d == 0, groin = Math.abs(across - along) < 0.55 && !rib;
            for (int y = h; y <= up; y++) {
               if (rib || groin) {
                  c.set(x, y, z, Blocks.POLISHED_DEEPSLATE);
               } else if (y == h && Math.abs(x) == 7 && Math.floorMod(z, 3) != 0) {
                  c.set(x, y, z, Blocks.WAXED_OXIDIZED_COPPER_GRATE);
               } else {
                  c.set(x, y, z, Sculpt.DTILE);
               }
            }
            if (rib && h > 1) {
               c.set(x, h - 1, z, x == 0 ? Blocks.CHISELED_DEEPSLATE : Blocks.POLISHED_DEEPSLATE);
            }
            if (Math.abs(x) == 7 && !rib) {
               c.set(x, h + 1, z, Sculpt.BLACK);
            }
         }
      }
      // the long walls
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -50; z <= 48; z++) {
            for (int y = 0; y <= 34; y++) {
               this.wall(c, side * 42, y, z, z);
            }
            if (z < 36) {
               c.set(side * 41, 6, z, stair(Blocks.DARK_OAK_STAIRS, side < 0 ? Direction.WEST : Direction.EAST, true));
            }
         }
         for (int w : WINDOWS) {
            for (int dz = -3; dz <= 3; dz++) {
               for (int y = 15; y <= 29; y++) {
                  int top = 28 - Math.abs(dz) * Math.abs(dz) / 2;
                  if (Math.abs(dz) <= 2 && y >= 16 && y <= top) {
                     if (y == 20 || y == 24 || dz == 0) {
                        c.set(side * 42, y, w + dz, Blocks.IRON_BARS);
                     } else {
                        c.air(side * 42, y, w + dz);
                     }
                     c.set(side * 44, y, w + dz, Blocks.OCHRE_FROGLIGHT);
                  } else if (Math.abs(dz) == 3 && y >= 15 && y <= 26 || y > top && y <= top + 1 || y == 15) {
                     c.set(side * 42, y, w + dz, y == 15 || y > top ? Blocks.CHISELED_TUFF_BRICKS : Blocks.POLISHED_TUFF);
                  }
                  c.set(side * 43, y, w + dz, Blocks.WHITE_STAINED_GLASS);
               }
            }
         }
      }
      // the lift's end, and its porch
      for (int x = -42; x <= 42; x++) {
         for (int y = 3; y <= 34; y++) {
            int arch = 11 - (Math.abs(x) > 4 ? (Math.abs(x) - 4) * 2 : 0);
            if (Math.abs(x) <= 6 && y <= arch) {
               continue;
            }
            if (Math.abs(x) <= 7 && y <= arch + 2) {
               c.set(x, y, 48, Sculpt.OLDBRASS);
            } else {
               this.wall(c, x, y, 48, x);
            }
         }
      }
      for (int x = -9; x <= 9; x++) {
         for (int z = 48; z <= 59; z++) {
            c.set(x, 2, z, Math.abs(x) <= 2 && z < 50 ? Sculpt.RED : Math.hypot(x, z - 53) < 4.4 ? Sculpt.OLDBRASS : Sculpt.DTILE);
            if (z > 48) {
               c.set(x, 13, z, Sculpt.DEEP);
            }
            for (int y = 3; y <= 12 && z > 48; y++) {
               if (Math.abs(x) == 9 || z == 59) {
                  c.set(x, y, z, y < 6 ? Sculpt.OAK : y == 6 ? Sculpt.OLDBRASS : Sculpt.DEEP);
               }
            }
         }
      }
      // the north: the recess of the records, and the ward doors on either side
      for (int x = -42; x <= 42; x++) {
         if (Math.abs(x) < 31) {
            for (int y = 0; y <= 34; y++) {
               c.set(x, y, -57, Sculpt.DEEP);
            }
            continue;
         }
         for (int y = 0; y <= 34; y++) {
            this.wall(c, x, y, -50, x);
         }
      }
      for (int side = -1; side <= 1; side += 2) {
         for (int z = -56; z <= -51; z++) {
            for (int y = 0; y <= 34; y++) {
               c.set(side * 31, y, z, Sculpt.DEEP);
            }
         }
         for (int x = 31; x <= 37; x++) {
            for (int y = 0; y <= 10; y++) {
               boolean frame = x == 31 || x == 37 || y >= 9;
               c.set(side * x, y, -50, frame ? y == 10 && x == 34 ? Blocks.CHISELED_TUFF_BRICKS.defaultBlockState() : Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState() : (side < 0 ? Blocks.DARK_OAK_PLANKS : Blocks.BARRIER).defaultBlockState());
            }
         }
      }
      // behind the east pair: a stub of the way to the wards
      for (int z = -59; z <= -51; z++) {
         for (int x = 31; x <= 37; x++) {
            c.set(x, -1, z, x > 32 && x < 36 ? Sculpt.RED : Sculpt.DTILE);
            for (int y = 0; y <= 10; y++) {
               if (x == 31 || x == 37 || z == -59 || y == 10) {
                  c.set(x, y, z, y < 4 ? Sculpt.OAK : y == 4 ? Sculpt.OLDBRASS : Sculpt.TUFF);
               }
            }
         }
      }
      for (int x = 32; x <= 36; x++) {
         c.set(x, -1, -50, Sculpt.OLDBRASS);
      }
   }

   /** One block of the hall's wall: panelled below, brick above, with two courses of carved stone. */
   private void wall(FloorCanvas c, int x, int y, int z, int along) {
      if (y < 7) {
         if (Math.floorMod(along, 4) == 1) {
            c.set(x, y, z, Blocks.STRIPPED_DARK_OAK_LOG);
         } else if (y == 3) {
            c.set(x, y, z, Sculpt.SPRUCE);
         } else {
            c.set(x, y, z, Sculpt.OAK);
         }
      } else if (y == 7) {
         c.set(x, y, z, Sculpt.OLDBRASS);
      } else if (y == 8 || y == 14) {
         c.set(x, y, z, Blocks.CHISELED_TUFF_BRICKS);
      } else if (Math.floorMod(along - 1, 12) == 0) {
         c.set(x, y, z, Sculpt.TUFF);
      } else {
         c.set(x, y, z, Sculpt.DEEP);
      }
   }

   private void pillars(FloorCanvas c) {
      for (int side = -1; side <= 1; side += 2) {
         // the galleries, and the arches they rest on
         for (int z = -38; z <= 33; z++) {
            for (int x = 30; x <= 41; x++) {
               c.set(side * x, 13, z, (x + z & 7) == 0 ? Sculpt.SPRUCE : Sculpt.OAK);
            }
            int off = Math.abs(Math.floorMod(z - 1, 12) - 6);
            int spring = 7 + (int)Math.round(5 * Math.sqrt(Math.max(0, 1 - off * off / 24.0)));
            for (int y = spring; y <= 13; y++) {
               c.set(side * 29, y, z, y == spring ? Blocks.POLISHED_TUFF.defaultBlockState() : y == 13 ? Blocks.CHISELED_TUFF_BRICKS.defaultBlockState() : Blocks.TUFF_BRICKS.defaultBlockState());
               c.set(side * 30, y, z, Sculpt.TUFF);
            }
            c.set(side * 30, 14, z, parapet(false));
         }
         for (int x = 31; x <= 41; x++) {
            c.set(side * x, 14, 33, parapet(true));
            c.set(side * x, 14, -38, parapet(true));
            c.set(side * x, 13, 34, stair(Blocks.TUFF_BRICK_STAIRS, Direction.NORTH, true));
            c.set(side * x, 13, -39, stair(Blocks.TUFF_BRICK_STAIRS, Direction.SOUTH, true));
         }
         for (int z = 25; z >= -35; z -= 12) {
            for (int dx = -1; dx <= 1; dx++) {
               for (int dz = -1; dz <= 1; dz++) {
                  int x = side * 28 + dx, h = vault(x, z + dz);
                  boolean corner = dx != 0 && dz != 0;
                  for (int y = 0; y < h; y++) {
                     if (y < 2) {
                        c.set(x, y, z + dz, Sculpt.BLACK);
                     } else if (y == 2 || y == 12) {
                        c.set(x, y, z + dz, Blocks.WAXED_OXIDIZED_CUT_COPPER);
                     } else if (corner) {
                        c.set(x, y, z + dz, Blocks.POLISHED_TUFF);
                     } else {
                        c.set(x, y, z + dz, Sculpt.TUFF);
                     }
                  }
               }
            }
            // the capital opens out under the vault
            for (int dx = -2; dx <= 2; dx++) {
               for (int dz = -2; dz <= 2; dz++) {
                  if (Math.max(Math.abs(dx), Math.abs(dz)) < 2 || Math.abs(dx) + Math.abs(dz) == 4) {
                     continue;
                  }
                  int x = side * 28 + dx;
                  c.set(x, 22, z + dz, Math.abs(dx) == 2 ? stair(Blocks.TUFF_BRICK_STAIRS, dx < 0 ? Direction.EAST : Direction.WEST, true)
                     : stair(Blocks.TUFF_BRICK_STAIRS, dz < 0 ? Direction.SOUTH : Direction.NORTH, true));
                  c.set(x, 23, z + dz, Blocks.WAXED_OXIDIZED_CUT_COPPER);
               }
            }
         }
      }
   }

   /** Three flights lead down from it, each three steps. */
   private static boolean flight(int x) {
      return Math.abs(x) <= 8 || Math.abs(x) >= 32 && Math.abs(x) <= 40;
   }

   private void landing(FloorCanvas c) {
      for (int x = -41; x <= 41; x++) {
         for (int z = 37; z <= 47; z++) {
            boolean pale = (Math.floorDiv(x, 2) + Math.floorDiv(z, 2) & 1) == 0;
            c.set(x, 2, z, Math.abs(x) <= 2 ? Sculpt.RED : Math.abs(x) == 3 ? Sculpt.BRASS : pale ? Sculpt.PALE : Sculpt.DTILE);
         }
         if (flight(x)) {
            for (int step = 0; step < 3; step++) {
               c.set(x, step, 34 + step, stair(Blocks.POLISHED_BLACKSTONE_BRICK_STAIRS, Direction.SOUTH, false));
               for (int y = 0; y < step; y++) {
                  c.set(x, y, 34 + step, Sculpt.BLACK);
               }
            }
         } else {
            c.set(x, 0, 37, Sculpt.BLACK);
            c.set(x, 1, 37, (x & 3) == 0 ? Blocks.CHISELED_POLISHED_BLACKSTONE : Blocks.POLISHED_BLACKSTONE_BRICKS);
            c.set(x, 2, 37, Sculpt.OLDBRASS);
            c.set(x, 3, 37, parapet(true));
         }
      }
      // the flights' cheeks
      for (int x : new int[] {-41, -31, -9, 9, 31, 41}) {
         for (int z = 34; z <= 36; z++) {
            for (int y = 0; y <= z - 34; y++) {
               c.set(x, y, z, Sculpt.BLACK);
            }
         }
      }
   }

   private void desk(FloorCanvas c) {
      for (int side = -1; side <= 1; side += 2) {
         for (int x = 5; x <= 18; x++) {
            for (int z = -45; z <= -41; z++) {
               boolean edge = x == 5 || x == 18 || z == -45 || z == -41;
               for (int y = 0; y <= 6; y++) {
                  if (!edge && y < 6) {
                     continue;
                  }
                  boolean post = (x == 5 || x == 18 || x == 11 || x == 12) && (z == -41 || z == -45);
                  if (y == 0) {
                     c.set(side * x, y, z, Sculpt.BLACK);
                  } else if (y == 6) {
                     c.set(side * x, y, z, Sculpt.OLDBRASS);
                  } else if (post) {
                     c.set(side * x, y, z, Blocks.STRIPPED_DARK_OAK_LOG);
                  } else if (z == -45 && y >= 2 && y <= 4) {
                     c.set(side * x, y, z, shelf(side * x, y, z, Direction.NORTH));
                  } else {
                     c.set(side * x, y, z, y == 1 || y == 5 ? Sculpt.SPRUCE : Sculpt.OAK);
                  }
               }
            }
            c.set(side * x, 7, -41, stair(Blocks.DARK_OAK_STAIRS, Direction.NORTH, false));
            c.set(side * x, 7, -45, stair(Blocks.DARK_OAK_STAIRS, Direction.SOUTH, false));
         }
      }
      for (int x = -4; x <= 4; x++) {
         for (int z = -43; z <= -42; z++) {
            c.set(x, 0, z, Sculpt.WALL);
         }
      }
      // the wall of records, as deep as it can be seen
      for (int x = -30; x <= 30; x++) {
         int top = Math.min(29, vault(x, -51) - 2);
         for (int y = 0; y <= top; y++) {
            boolean post = Math.floorMod(x, 6) == 3 || Math.abs(x) == 30, band = y % 6 == 0 || y == top;
            if (band) {
               c.set(x, y, -52, y == 0 ? Sculpt.BLACK : Sculpt.OLDBRASS);
            } else if (post) {
               c.set(x, y, -51, Blocks.STRIPPED_DARK_OAK_LOG);
            } else if (Sculpt.hash(x, y, 77) < 0.12) {
               c.set(x, y, -52, Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.SOUTH));
            } else {
               c.set(x, y, -52, shelf(x, y, -52, Direction.SOUTH));
            }
            if (post && band) {
               c.set(x, y, -51, Sculpt.OLDBRASS);
            }
         }
         for (int z = -56; z <= -53; z++) {
            c.air(x, -1, z);
         }
         c.set(x, top + 1, -52, Sculpt.OAK);
      }
   }

   /** Pigeonholes: some full, some not. */
   private static BlockState shelf(int x, int y, int z, Direction face) {
      BlockState state = Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, face);
      for (int i = 0; i < 6; i++) {
         state = state.setValue(ChiseledBookShelfBlock.SLOT_OCCUPIED_PROPERTIES.get(i), Sculpt.hash(x * 7 + i, y, z) < 0.45);
      }
      return state;
   }

   private void fittings(FloorCanvas c) {
      // what is drawn and must not be walked through
      for (int row : ROWS) {
         for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < 16; i++) {
               c.set(side * (i < 8 ? 5 + i : 8 + i), 0, row, Sculpt.WALL);
            }
         }
      }
      c.set(6, 3, 44, Sculpt.WALL);
      c.set(6, 4, 44, Sculpt.WALL);
      for (int z : new int[] {30, 27, 24}) {
         for (int x = 34; x <= 37; x++) {
            c.set(x, 0, z, Sculpt.WALL);
         }
      }
      for (int[] at : new int[][] {{-40, 30}, {-39, 30}, {-40, 28}, {-38, 28}, {-40, 26}, {-39, 25}}) {
         c.set(at[0], 0, at[1], Sculpt.WALL);
      }
      for (int z : new int[] {4, 7, 10}) {
         for (int x = 39; x <= 41; x++) {
            c.set(x, 0, z, Sculpt.WALL);
         }
      }
      // the clerk's window
      for (int z = 4; z <= 10; z++) {
         c.set(-40, 0, z, Sculpt.OAK);
         c.set(-40, 5, z, Sculpt.OLDBRASS);
         c.set(-41, 5, z, Sculpt.OAK);
         for (int y = 1; y <= 4; y++) {
            c.set(-40, y, z, z == 4 || z == 10 ? Blocks.STRIPPED_DARK_OAK_LOG : Blocks.BARRIER);
         }
      }
      c.set(-41, 2, 7, Blocks.LANTERN);
      c.set(-41, 1, 7, Sculpt.OAK);
      c.set(33, 0, -57, Sculpt.WALL);
      c.set(33, 0, -56, Sculpt.WALL);
   }

   private void lights(FloorCanvas c) {
      for (int z = -46; z <= 32; z += 6) {
         for (int x : new int[] {0, -15, 15, -26, 26, -35, 35}) {
            this.lamp(c, x, 4, z, x == 0 ? 11 : 9);
         }
      }
      for (int x = -36; x <= 36; x += 9) {
         this.lamp(c, x, 7, 42, 9);
      }
      for (int z : new int[] {27, 15, 7, -3, -15}) {
         this.lamp(c, -14, 10, z, 13);
         this.lamp(c, 14, 10, z, 13);
         this.lamp(c, 0, 24, z, 8);
      }
      for (int x = -8; x <= 8; x += 4) {
         this.lamp(c, x, 22, -49, 14);
         this.lamp(c, x, 14, -49, 11);
      }
      for (int x = -24; x <= 24; x += 8) {
         this.lamp(c, x, 8, -49, 8);
         this.lamp(c, x, 26, -48, 7);
      }
      this.lamp(c, 0, 3, -42, 15);
      this.lamp(c, 40, 3, 7, 12);
      this.lamp(c, 34, 4, -55, 13);
      this.lamp(c, 0, 20, 45, 10);
      this.lamp(c, -7, 9, 50, 13);
      this.lamp(c, 7, 9, 50, 13);
   }

   private void lamp(FloorCanvas c, int x, int y, int z, int level) {
      if (c.empty(x, y, z)) {
         c.set(x, y, z, light(level));
      }
   }

   // ---------------------------------------------------------------- its shapes

   @Override
   public List<String> shapes() {
      return List.of("hall", "bell", "board", "ticket", "doors", "waiting1", "waiting2", "waiting3", "waiting4", "clerk", "porter", "runaway", "lane", "stamp", "ink", "slips", "page");
   }

   @Override
   protected void shape(String name, SculptProps s) {
      Floor01Shapes.make(name, s);
   }

   @Override
   public List<View> views() {
      return List.of(
         new View("lift", 0, 3.2, 50.5, 180, 2), new View("back", 0, 0.2, -30, 0, -8), new View("high", 24, 24, 40, 152, 32), new View("bench", -3, 0.2, 33, 168, 12),
         new View("sitters", 0.5, 0.2, 23.5, 205, 14), new View("desk", 0, 0.2, -33, 180, -14), new View("bell", 1.2, 0, -39.6, 155, 16), new View("board", 0, 6, -30, 180, -26),
         new View("window", -8, 0.2, 7, 90, -22), new View("bay", 27, 0.2, 7, 270, 6), new View("aisle", 35, 0.2, 31, 180, -4), new View("machine", 5, 3, 47.2, 200, 14),
         new View("waiting-rise", 0, 0.2, -24, 180, 2, 16, "waiting", FloorMob.WAKE), new View("waiting-reach", 0, 0.2, -24, 180, 2, 12, "waiting", Floor01Mobs.REACH),
         new View("waiting-fall", 3, 0.2, -24, 180, 2, 17, "waiting", Floor01Mobs.FALL), new View("waiting-down", 3, 0.2, -24, 180, 2, 32, "waiting", Floor01Mobs.FALL),
         new View("clerk-stamp", 0, 0.2, -24, 180, 0, 26, "clerk", Floor01Mobs.STAMP), new View("clerk-slips", 0, 0.2, -24, 180, 0, 19, "clerk", Floor01Mobs.SLIPS),
         new View("clerk-hand", 0, 0.2, -24, 180, 0, 11, "clerk", Floor01Mobs.HAND), new View("porter-run", 10, 0.2, -24, 180, 0, 20, "porter", Floor01Mobs.RUN),
         new View("porter-shoulder", 10, 0.2, -24, 180, 0, 15, "porter", Floor01Mobs.SHOULDER), new View("porter-push", 10, 0.2, -24, 180, 0, 24, "porter", Floor01Mobs.PUSH),
         new View("porter-crash", 10, 0.2, -24, 180, 0, 12, "porter", Floor01Mobs.CRASH), new View("porter-belt", 10, 0.2, -24, 180, 0, 18, "porter", Floor01Mobs.BELT),
         new View("waiting-grasp", 0, 0.2, -24, 180, 2, 15, "waiting", Floor01Mobs.GRASP), new View("waiting-verdict", 0, 0.2, -24, 180, 2, 28, "waiting", Floor01Mobs.VERDICT),
         new View("clerk-page", 0, 0.2, -24, 180, 0, 20, "clerk", Floor01Mobs.PAGE), new View("porter-lift", 10, 0.2, -24, 180, 0, 17, "porter", Floor01Mobs.LIFT),
         new View("porter-heave", 10, 0.2, -24, 180, 0, 4, "porter", Floor01Mobs.HEAVE), new View("porter-veer", 10, 0.2, -24, 180, 0, 8, "porter", Floor01Mobs.VEER));
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      waiting = FloorMob.type(1, "waiting", Floor01Mobs.Waiting::new, 0.7F, 2.1F);
      clerk = FloorMob.type(1, "clerk", Floor01Mobs.Clerk::new, 0.7F, 2.6F);
      porter = FloorMob.type(1, "porter", Floor01Mobs.Porter::new, 1.6F, 3.2F);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(waiting.get(), FloorMob.stats(0.8, 1.0, 0.21).build());
      event.put(clerk.get(), FloorMob.stats(0.7, 1.0, 0.2).build());
      event.put(porter.get(), FloorMob.stats(2.5, 1.0, 0.2).add(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE, 1.0).build());
   }

   @Override
   public int enemies() {
      return 16;
   }

   // ---------------------------------------------------------------- the fight

   /** Wet ink on the floor: it slows whoever stands in it. */
   private record Ink(double x, double z, int until) {
   }

   static final class Fight {
      FloorProp hall, bell, board, machine;
      final boolean[] called = new boolean[7];
      final List<Ink> ink = new ArrayList<>();
      boolean ticket, hush, moment, rung, doors;
      int most, quiet, tone;
   }

   private static final Map<FloorStage, Fight> FIGHTS = new WeakHashMap<>();

   static Fight fight(FloorStage stage) {
      return FIGHTS.computeIfAbsent(stage, s -> new Fight());
   }

   @Override
   protected void begin(FloorStage stage) {
      Fight f = fight(stage);
      int hunters = stage.everyone().size();
      f.most = hunters > 1 ? 8 : 6;
      f.hall = stage.prop("hall", 0, 0, 0, 0, 0);
      f.bell = stage.prop("bell", 0, 1.06, -42, 0, 0);
      f.board = stage.prop("board", 0, 18, -50.1, 0, 0);
      f.machine = stage.prop("ticket", 6, 3, 44, 0, 0);
      stage.prop("doors", 34, 0, -50, 0, 0);
      this.eastDoors(stage, Blocks.BARRIER);
      int kind = 0;
      for (int[] seat : SEATS) {
         if (seat[3] <= hunters || seat[3] == 1) {
            // they sit on the bench behind them: their feet are already where they will stand
            Floor01Mobs.Waiting one = stage.add(seat[0], waiting.get(), seat[2], 0, seat[1] - 1, 180);
            if (one != null) {
               one.form(1 + kind++ % 4);
            }
         }
      }
      stage.add(3, clerk.get(), -37, 0, 7, -90);
      stage.add(4, porter.get(), 35, 0, 7, 90);
      stage.add(5, clerk.get(), 0, 0, -47, 0);
      // a porter and one more come through the east doors
      stage.owe(2);
   }

   private void eastDoors(FloorStage stage, Block block) {
      for (BlockPos pos : BlockPos.betweenClosed(stage.middle.offset(32, 0, -50), stage.middle.offset(36, 8, -50))) {
         stage.level.setBlock(pos, block.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
      }
   }

   @Override
   protected void tick(FloorStage stage) {
      Fight f = fight(stage);
      this.air(stage, f);
      if (!f.ticket && (stage.past(50.5) || stage.age > 160)) {
         f.ticket = true;
         this.clack(stage, f);
      }
      if (stage.won) {
         return;
      }
      this.inks(stage, f);
      int awake = 0;
      for (int g = 0; g <= 6; g++) {
         for (FloorMob mob : stage.group(g)) {
            if (!mob.asleep()) {
               awake++;
               f.called[g] = true;
            }
         }
      }
      // who is next
      if (!f.called[1] && this.close(stage, 1, 7.0)) {
         f.called[1] = true;
      }
      if (!f.called[2] && stage.down(1) && this.close(stage, 2, 9.0)) {
         f.called[2] = true;
      }
      if (!f.called[3] && stage.down(2) && this.close(stage, 3, 11.0)) {
         f.called[3] = true;
      }
      if (!f.called[4] && (f.called[3] && stage.group(3).size() <= 1 || stage.near(37, 7, 10.0))) {
         f.called[4] = true;
      }
      boolean before = stage.down(1) && stage.down(2) && stage.down(3) && stage.down(4);
      if (!f.moment && (f.called[5] || before && stage.past(-20))) {
         this.moment(stage, f);
      }
      if (!f.doors && stage.group(5).size() <= 2) {
         f.doors = true;
         stage.after(20, () -> this.open(stage));
      }
      for (int g = 1; g <= 5; g++) {
         if (!f.called[g] || g == 5 && !f.rung) {
            continue;
         }
         for (FloorMob mob : stage.group(g)) {
            if (mob.asleep() && awake < f.most) {
               mob.rouse();
               awake++;
            }
         }
      }
      // nobody has to be looked for: when nothing has moved for a while, the next ones come
      boolean waits = awake == 0 && (!f.moment || f.rung) && stage.standing() > 0 && stage.past(33.5);
      f.quiet = waits ? f.quiet + 1 : 0;
      if (f.quiet > 500) {
         f.quiet = 0;
         for (int g = 1; g <= 5; g++) {
            if (!stage.down(g)) {
               if (g == 5) {
                  this.moment(stage, f);
               } else {
                  f.called[g] = true;
               }
               break;
            }
         }
      }
   }

   private boolean close(FloorStage stage, int group, double reach) {
      for (FloorMob mob : stage.group(group)) {
         if (stage.near(stage.x(mob.getX()), stage.z(mob.getZ()), reach)) {
            return true;
         }
      }
      return false;
   }

   private void clack(FloorStage stage, Fight f) {
      f.machine.state(f.machine.state() + 1);
      stage.sound(SoundEvents.COPPER_TRAPDOOR_CLOSE, 6, 4, 44, 1.2F, 0.7F);
      stage.after(8, () -> stage.sound(SoundEvents.COPPER_TRAPDOOR_OPEN, 6, 4, 44, 1.0F, 1.1F));
      stage.after(16, () -> stage.sound(SoundEvents.BOOK_PAGE_TURN, 6, 4, 44, 1.4F, 0.8F));
   }

   /** The clock's tick, a low tone, dust in the light, and small sounds from where nobody waits. */
   private void air(FloorStage stage, Fight f) {
      if (f.hush) {
         return;
      }
      if (stage.age % 40 == 0) {
         stage.sound(SoundEvents.NOTE_BLOCK_HAT.value(), 0, 20, 46, 3.0F, stage.age % 80 == 0 ? 0.5F : 0.56F);
      }
      if (f.tone-- <= 0) {
         f.tone = 1040;
         for (ServerPlayer player : stage.everyone()) {
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundEntityPacket(SoundEvents.AMBIENT_SOUL_SAND_VALLEY_LOOP, SoundSource.AMBIENT, player, 0.5F, 0.7F, 1L));
         }
      }
      if (stage.age % 6 == 0) {
         for (int side = -1; side <= 1; side += 2) {
            int w = WINDOWS[stage.level.random.nextInt(WINDOWS.length)];
            if (stage.near(side * 33, w, 40.0)) {
               Vec3 at = stage.world(side * (24 + 14 * stage.level.random.nextDouble()), 6 + 14 * stage.level.random.nextDouble(), w);
               stage.level.sendParticles(ParticleTypes.WHITE_ASH, at.x, at.y, at.z, 4, 2.0, 2.0, 2.0, 0.0);
            }
         }
      }
      if (stage.age % 540 == 300 && !stage.won) {
         int[] one = SETTLED[stage.level.random.nextInt(SETTLED.length)];
         switch (stage.level.random.nextInt(3)) {
            case 0 -> stage.sound(SoundEvents.BOOK_PAGE_TURN, one[1], 1, one[0], 1.0F, 0.6F);
            case 1 -> stage.sound(SoundEvents.WOOD_STEP, one[1], 0.5, one[0], 0.8F, 0.6F);
            default -> stage.sound(SoundEvents.CHAIN_STEP, one[1], 0.5, one[0], 0.3F, 1.5F);
         }
      }
   }

   /** Quiet, then the bell nobody touched, the board, and the front row. */
   private void moment(FloorStage stage, Fight f) {
      if (f.moment) {
         return;
      }
      f.moment = f.called[5] = true;
      f.hush = true;
      f.hall.state(1);
      for (ServerPlayer player : stage.everyone()) {
         player.connection.send(new ClientboundStopSoundPacket(TONE, SoundSource.AMBIENT));
      }
      stage.after(30, () -> {
         strike(stage, f.bell, 0, 1.6, -42);
         f.hall.state(2);
      });
      for (int i = 0; i < ROWS.length; i++) {
         int row = ROWS[ROWS.length - 1 - i];
         float pitch = 1.5F - i * 0.05F;
         stage.after(42 + i * 4, () -> {
            stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, -10, 0.5, row, 0.9F, pitch);
            stage.sound(SoundEvents.AMETHYST_BLOCK_CHIME, 10, 0.5, row, 0.9F, pitch);
         });
      }
      stage.after(72, () -> f.board.state(1));
      for (int i = 0; i < 5; i++) {
         stage.after(72 + i * 7 + 4, () -> stage.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 0, 18, -49, 4.0F, 0.55F));
      }
      stage.after(128, () -> f.rung = true);
      stage.after(180, () -> {
         f.hush = false;
         f.tone = 0;
      });
   }

   private void open(FloorStage stage) {
      this.eastDoors(stage, Blocks.AIR);
      for (FloorProp prop : stage.level.getEntitiesOfClass(FloorProp.class, new net.minecraft.world.phys.AABB(stage.world(34, 1, -50), stage.world(34, 1, -50)).inflate(3.0))) {
         if (prop.shape().equals(this.full("doors"))) {
            prop.state(1);
         }
      }
      stage.sound(SoundEvents.IRON_DOOR_OPEN, 34, 3, -50, 3.0F, 0.5F);
      stage.sound(SoundEvents.ZOMBIE_ATTACK_WOODEN_DOOR, 34, 3, -50, 2.0F, 0.6F);
      stage.after(8, () -> {
         stage.add(0, porter.get(), 34, 0, -54, 0);
         stage.paid();
      });
      stage.after(40, () -> {
         Floor01Mobs.Waiting last = stage.add(0, waiting.get(), 34, 0, -56, 0);
         if (last != null) {
            last.form(3);
            last.act(FloorMob.REST);
         }
         stage.paid();
      });
   }

   // ---------------------------------------------------------------- ink

   static void spill(FloorStage stage, double x, double z) {
      fight(stage).ink.add(new Ink(x, z, stage.age + 80));
      stage.prop("ink", x, 0.02, z, 0, 0).size((float)DeepBoss.WIDER).passing(84);
   }

   private void inks(FloorStage stage, Fight f) {
      f.ink.removeIf(i -> stage.age > i.until);
      if (stage.age % 5 != 0) {
         return;
      }
      for (Ink i : f.ink) {
         for (ServerPlayer player : stage.hunters()) {
            if (Math.abs(stage.x(player.getX()) - i.x) < 1.7 * DeepBoss.WIDER && Math.abs(stage.z(player.getZ()) - i.z) < 1.7 * DeepBoss.WIDER && stage.y(player.getY()) < 3.6) {
               player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 0, false, false, true));
            }
         }
      }
   }

   @Override
   protected void won(FloorStage stage) {
      Fight f = fight(stage);
      f.hush = true;
      stage.after(40, () -> {
         f.board.state(2);
         f.hall.state(3);
         for (int i = 0; i < 5; i++) {
            stage.after(i * 7 + 4, () -> stage.sound(SoundEvents.IRON_TRAPDOOR_CLOSE, 0, 18, -49, 4.0F, 0.5F));
         }
      });
      stage.after(100, () -> {
         f.hush = false;
         f.tone = 0;
         this.clack(stage, f);
      });
   }
}
