package com.sololeveling;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import net.neoforged.neoforge.registries.DeferredBlock;


/**
 * The wheat of the Unreaped Field, three or four blocks high (docs/gates/e2-unreaped-field.md, section 4). One walks through it, no
 * blow or aim stops at it, and two blocks of it hide what is behind. A blade cuts it; until the Lord falls it stands up again.
 */
final class GateE2Wheat extends Block {
   enum Part implements StringRepresentable {
      FOOT, STEM, EAR, BENT, YOUNG, STUBBLE;

      @Override
      public String getSerializedName() {
         return this.name().toLowerCase(java.util.Locale.ROOT);
      }
   }

   static final EnumProperty<Part> PART = EnumProperty.create("part", Part.class);
   private static final DeferredBlock<GateE2Wheat> WHEAT = Refinery.BLOCKS.register("e2_wheat", GateE2Wheat::new);

   GateE2Wheat() {
      super(BlockBehaviour.Properties.of().mapColor(MapColor.GOLD).noCollission().noOcclusion().instabreak().sound(SoundType.CROP).noLootTable().pushReaction(PushReaction.DESTROY)
         .offsetType(BlockBehaviour.OffsetType.XZ).isValidSpawn((s, l, p, t) -> false).isRedstoneConductor((s, l, p) -> false).isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false));
      this.registerDefaultState(this.stateDefinition.any().setValue(PART, Part.FOOT));
   }

   /** Loads this class before the mod's blocks are registered. */
   static void register() {
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(PART);
   }

   @Override
   protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   @Override
   protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
      return true;
   }

   /** One piece of a plant. Where the game has not loaded blocks (a drawing tool), the game's own wheat. */
   static BlockState state(Part part) {
      return WHEAT.isBound() ? WHEAT.get().defaultBlockState().setValue(PART, part) : Blocks.WHEAT.defaultBlockState().setValue(net.minecraft.world.level.block.CropBlock.AGE, part == Part.STUBBLE || part == Part.YOUNG ? 2 : 7);
   }

   static boolean is(BlockState state) {
      return state.getBlock() instanceof GateE2Wheat;
   }

   /** Tall enough to hide something: not stubble, not a young blade. */
   static boolean hides(BlockState state) {
      return is(state) && state.getValue(PART) != Part.STUBBLE && state.getValue(PART) != Part.YOUNG;
   }

   /** What a plant this high shows at this height over its ground. */
   static BlockState at(int y, int tall) {
      return state(y == tall - 1 ? Part.EAR : y == 0 ? Part.FOOT : Part.STEM);
   }

   // ---------------------------------------------------------------- the wheat of one fight

   /** What becomes of the wheat in one fight: cut, bent aside, stood up again. Columns by their x and z in the gate. */
   static final class Field {
      /** Ticks until what was cut stands again, and until Old Straw's own rows wither. */
      static final int AGAIN = 300, ROWS = 280;
      private final GateStage stage;
      private final GateE2Place place;
      private final Map<Long, Integer> cut = new HashMap<>(), bent = new HashMap<>(), rows = new HashMap<>();
      private boolean over;

      Field(GateStage stage, GateE2Place place) {
         this.stage = stage;
         this.place = place;
      }

      private void set(int x, int y, int z, BlockState state) {
         this.stage.level.setBlock(this.stage.middle.offset(x, y, z), state, 2 | 16);
      }

      private BlockState get(int x, int y, int z) {
         return this.stage.level.getBlockState(this.stage.middle.offset(x, y, z));
      }

      private static long key(int x, int z) {
         return (long)x << 32 | z & 0xFFFFFFFFL;
      }

      private static int x(long key) {
         return (int)(key >> 32);
      }

      /** Cuts what stands in one column. True if there was something to cut. */
      boolean cut(int x, int z) {
         if (!hides(this.get(x, 0, z))) {
            return false;
         }
         long key = key(x, z);
         boolean row = this.rows.remove(key) != null;
         this.bent.remove(key);
         for (int y = 4; y >= 0; y--) {
            if (is(this.get(x, y, z))) {
               this.set(x, y, z, y == 0 && !row ? state(Part.STUBBLE) : Blocks.AIR.defaultBlockState());
            }
         }
         if (!row) {
            this.cut.put(key, this.stage.age);
         }
         Vec3 at = this.stage.world(x, 1.4, z);
         this.stage.level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, state(Part.EAR)), at.x, at.y, at.z, 5, 0.3, 0.7, 0.3, 0.05);
         return true;
      }

      /** Cuts all that stands between these two distances from a point and within this many degrees of a yaw. */
      int mow(double x, double z, double from, double to, float yaw, float arc) {
         int n = 0, r = (int)Math.ceil(to);
         for (int i = (int)Math.floor(x) - r; i <= Math.floor(x) + r; i++) {
            for (int k = (int)Math.floor(z) - r; k <= Math.floor(z) + r; k++) {
               double dx = i - x, dz = k - z, d = Math.hypot(dx, dz);
               if (d >= from && d <= to && Math.abs(net.minecraft.util.Mth.wrapDegrees((float)Math.toDegrees(Math.atan2(-dx, dz)) - yaw)) <= arc / 2) {
                  n += this.cut(i, k) ? 1 : 0;
               }
            }
         }
         if (n > 0) {
            this.stage.sound(net.minecraft.sounds.SoundEvents.CROP_BREAK, x, 1, z, 0.9F, 0.7F);
         }
         return n;
      }

      /** Something goes through here: the ears nod for a moment. */
      void bend(double x, double z) {
         for (int i = -1; i <= 1; i++) {
            for (int k = -1; k <= 1; k++) {
               int a = (int)Math.round(x) + i, b = (int)Math.round(z) + k;
               if (Math.hypot(a - x, b - z) > 0.95 || this.bent.containsKey(key(a, b))) {
                  continue;
               }
               for (int y = 3; y >= 1; y--) {
                  BlockState state = this.get(a, y, b);
                  if (is(state) && state.getValue(PART) == Part.EAR) {
                     this.set(a, y, b, state(Part.BENT));
                     this.bent.put(key(a, b), this.stage.age);
                     break;
                  }
               }
            }
         }
      }

      /** Wheat shoots up where none belongs: Old Straw's rows on the threshing floor. */
      void raise(int x, int z) {
         if (this.over || !this.get(x, 0, z).isAir() || !this.get(x, 1, z).isAir() || this.place.tall(x, z) > 0) {
            return;
         }
         int tall = 3;
         for (int y = 0; y < tall; y++) {
            this.set(x, y, z, at(y, tall));
         }
         this.rows.put(key(x, z), this.stage.age);
      }

      void tick() {
         int now = this.stage.age;
         for (Iterator<Map.Entry<Long, Integer>> it = this.bent.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Long, Integer> e = it.next();
            if (now - e.getValue() < 14) {
               continue;
            }
            it.remove();
            int x = x(e.getKey()), z = (int)(long)e.getKey();
            for (int y = 1; y < 4; y++) {
               BlockState state = this.get(x, y, z);
               if (is(state) && state.getValue(PART) == Part.BENT) {
                  this.set(x, y, z, state(Part.EAR));
               }
            }
         }
         for (Iterator<Map.Entry<Long, Integer>> it = this.cut.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Long, Integer> e = it.next();
            int since = now - e.getValue() - AGAIN, x = x(e.getKey()), z = (int)(long)e.getKey(), tall = this.place.tall(x, z);
            if (since == 0) {
               this.set(x, 0, z, state(Part.YOUNG));
            } else if (since == 10) {
               this.set(x, 0, z, state(Part.FOOT));
               this.set(x, 1, z, state(Part.EAR));
            } else if (since >= 20) {
               for (int y = 0; y < tall; y++) {
                  this.set(x, y, z, at(y, tall));
               }
               it.remove();
            }
         }
         for (Iterator<Map.Entry<Long, Integer>> it = this.rows.entrySet().iterator(); it.hasNext();) {
            Map.Entry<Long, Integer> e = it.next();
            if (now - e.getValue() >= ROWS) {
               it.remove();
               for (int y = 0; y < 3; y++) {
                  if (is(this.get(x(e.getKey()), y, (int)(long)e.getKey()))) {
                     this.set(x(e.getKey()), y, (int)(long)e.getKey(), Blocks.AIR.defaultBlockState());
                  }
               }
            }
         }
      }

      /** The harvest: every plant of the field goes at once. What is seen falling is the shape {@code fall}. */
      void fall() {
         this.over = true;
         for (long key : this.rows.keySet()) {
            for (int y = 0; y < 3; y++) {
               this.set(x(key), y, (int)key, Blocks.AIR.defaultBlockState());
            }
         }
         for (int x = -GateE2Place.ROOM; x <= GateE2Place.ROOM; x++) {
            for (int z = GateE2Place.NORTH; z <= GateE2Place.SOUTH; z++) {
               int tall = this.place.tall(x, z), foot = this.place.ground(x, z);
               for (int y = tall - 1; y >= 0; y--) {
                  if (is(this.get(x, foot + y, z))) {
                     this.set(x, foot + y, z, y == 0 ? state(Part.STUBBLE) : Blocks.AIR.defaultBlockState());
                  }
               }
            }
         }
         this.cut.clear();
         this.bent.clear();
         this.rows.clear();
      }
   }
}
