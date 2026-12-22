package com.hollowcrown;

/**
 * The blocks the land is made of, as plain numbers, so the code that designs the land (Land, Flora, Trees) uses no
 * game classes and can be drawn by the tools without starting the game. Fill turns the numbers into real blocks.
 * A material is `id | variant << 10`; what the variant means depends on the kind.
 */
public final class Mat {
   public static final int PLAIN = 0, PILLAR = 1, LEAVES = 2, SNOW_LAYER = 3, VINE = 4, FENCE = 5, LOWER = 6, UPPER = 7, LIQUID = 8, PLANT = 9, CARPET = 10;
   /** Built pieces (2026-12-22): stairs (variant: facing 0 to 3 for north, east, south, west, the tall side; +4 upside down), slabs (1 = upper), walls (sides as fences, UP for the post), hanging lanterns (1 = hanging), trapdoors (facing, +4 open, +8 upper). */
   public static final int STAIR = 11, SLAB = 12, WALL = 13, HANG = 14, TRAP = 15;
   /** Tool colours: tinted by the biome's grass or leaf colour. */
   public static final int GRASS_TINT = 1, LEAF_TINT = 2;

   private static final int MAX = 220;
   public static final String[] BLOCK = new String[MAX];
   public static final int[] KIND = new int[MAX], RGB = new int[MAX], TINT = new int[MAX];
   private static int count = 1;

   public static final int AIR = 0;
   // ground and rock
   public static final int STONE = def("stone", PLAIN, 0x7D7D7D), ANDESITE = def("andesite", PLAIN, 0x888988), TUFF = def("tuff", PLAIN, 0x6C6D66);
   public static final int COBBLE = def("cobblestone", PLAIN, 0x7F7F7F), MOSSY_COBBLE = def("mossy_cobblestone", PLAIN, 0x6E7660), GRAVEL = def("gravel", PLAIN, 0x837F7E);
   public static final int DEEPSLATE = def("deepslate", PILLAR, 0x505053), COBBLED_DEEPSLATE = def("cobbled_deepslate", PLAIN, 0x4D4D50), BEDROCK = def("bedrock", PLAIN, 0x555555);
   public static final int DIRT = def("dirt", PLAIN, 0x866043), GRASS = def("grass_block", PLAIN, 0x939393, GRASS_TINT), PODZOL = def("podzol", PLAIN, 0x5B3F18);
   public static final int COARSE = def("coarse_dirt", PLAIN, 0x77553B), ROOTED = def("rooted_dirt", PLAIN, 0x90674C), MUD = def("mud", PLAIN, 0x3C393C);
   public static final int MOSS = def("moss_block", PLAIN, 0x596D2D), SAND = def("sand", PLAIN, 0xDBCFA3), CLAY = def("clay", PLAIN, 0xA0A6B3);
   public static final int ASH = def("light_gray_concrete_powder", PLAIN, 0x9A9A94), CINDER = def("gray_concrete_powder", PLAIN, 0x4C5154), SOOT = def("black_concrete_powder", PLAIN, 0x191A1F);
   public static final int SNOW = def("snow_block", PLAIN, 0xF9FEFE), CALCITE = def("calcite", PLAIN, 0xDFE0DC), DIORITE = def("diorite", PLAIN, 0xBCBCBC);
   public static final int PACKED_ICE = def("packed_ice", PLAIN, 0x8DB4FA), BLUE_ICE = def("blue_ice", PLAIN, 0x74A7FD), WHITE_POWDER = def("white_concrete_powder", PLAIN, 0xE1E3E3);
   public static final int BASALT = def("basalt", PILLAR, 0x49484D), SMOOTH_BASALT = def("smooth_basalt", PLAIN, 0x48484E), BLACKSTONE = def("blackstone", PLAIN, 0x2A2328);
   public static final int MAGMA = def("magma_block", PLAIN, 0x8E3F1F), OBSIDIAN = def("obsidian", PLAIN, 0x0F0A18), COAL = def("coal_block", PLAIN, 0x101010);
   public static final int BROWN_TERRACOTTA = def("brown_terracotta", PLAIN, 0x4D3323), RED_TERRACOTTA = def("terracotta", PLAIN, 0x985E43), GRAY_TERRACOTTA = def("light_gray_terracotta", PLAIN, 0x876A61);
   public static final int DEAD_CORAL = def("dead_brain_coral_block", PLAIN, 0x7C7572), BONE = def("bone_block", PILLAR, 0xD1CEB3), PATH = def("dirt_path", PLAIN, 0x94793F);
   public static final int WATER = def("water", LIQUID, 0x3F76E4), LAVA = def("lava", LIQUID, 0xE06A12);
   // wood: "wood" has bark on every side, logs show their rings
   public static final int OAK_WOOD = def("oak_wood", PILLAR, 0x6D5533), DARK_OAK_WOOD = def("dark_oak_wood", PILLAR, 0x3C2E1A), SPRUCE_WOOD = def("spruce_wood", PILLAR, 0x3A2611);
   public static final int BIRCH_WOOD = def("birch_wood", PILLAR, 0xD8D7D2), JUNGLE_WOOD = def("jungle_wood", PILLAR, 0x554419), ACACIA_WOOD = def("acacia_wood", PILLAR, 0x676157);
   public static final int MANGROVE_WOOD = def("mangrove_wood", PILLAR, 0x544329);
   public static final int OAK_LOG = def("oak_log", PILLAR, 0x6D5533), DARK_OAK_LOG = def("dark_oak_log", PILLAR, 0x3C2E1A), SPRUCE_LOG = def("spruce_log", PILLAR, 0x3A2611);
   public static final int BIRCH_LOG = def("birch_log", PILLAR, 0xD8D7D2), ACACIA_LOG = def("acacia_log", PILLAR, 0x676157), JUNGLE_LOG = def("jungle_log", PILLAR, 0x554419);
   public static final int STRIPPED_SPRUCE = def("stripped_spruce_wood", PILLAR, 0x735A35), STRIPPED_OAK = def("stripped_oak_wood", PILLAR, 0xB29157);
   public static final int MANGROVE_ROOTS = def("mangrove_roots", PLAIN, 0x4A3B26);
   public static final int SPRUCE_FENCE = def("spruce_fence", FENCE, 0x72552F), DARK_OAK_FENCE = def("dark_oak_fence", FENCE, 0x432B14), BLACKSTONE_WALL = def("polished_blackstone_wall", PLAIN, 0x35303A);
   public static final int OAK_FENCE = def("oak_fence", FENCE, 0xA2824E), JUNGLE_FENCE = def("jungle_fence", FENCE, 0xA07351), BIRCH_FENCE = def("birch_fence", FENCE, 0xC0AF79);
   // leaves
   public static final int OAK_LEAVES = def("oak_leaves", LEAVES, 0x9A9A9A, LEAF_TINT), DARK_OAK_LEAVES = def("dark_oak_leaves", LEAVES, 0x8A8A8A, LEAF_TINT);
   public static final int JUNGLE_LEAVES = def("jungle_leaves", LEAVES, 0x9C9C9C, LEAF_TINT), ACACIA_LEAVES = def("acacia_leaves", LEAVES, 0x959595, LEAF_TINT);
   public static final int SPRUCE_LEAVES = def("spruce_leaves", LEAVES, 0x3C5C3C), BIRCH_LEAVES = def("birch_leaves", LEAVES, 0x516B37), AZALEA_LEAVES = def("azalea_leaves", LEAVES, 0x5A732C);
   public static final int FLOWERING_AZALEA = def("flowering_azalea_leaves", LEAVES, 0x6F7B48), MANGROVE_LEAVES = def("mangrove_leaves", LEAVES, 0x5C8030);
   // cover and plants
   public static final int SNOW_LAYERS = def("snow", SNOW_LAYER, 0xF9FEFE), MOSS_CARPET = def("moss_carpet", CARPET, 0x596D2D), ASH_CARPET = def("light_gray_carpet", CARPET, 0x8E8E87);
   public static final int VINES = def("vine", VINE, 0x747474, LEAF_TINT);
   public static final int SHORT_GRASS = def("short_grass", PLANT, 0x909090, GRASS_TINT), FERN = def("fern", PLANT, 0x7C7C7C, GRASS_TINT), DEAD_BUSH = def("dead_bush", PLANT, 0x6B4F29);
   public static final int TALL_GRASS = def("tall_grass", LOWER, 0x979797, GRASS_TINT), TALL_GRASS_TOP = def("tall_grass", UPPER, 0x979797, GRASS_TINT);
   public static final int LARGE_FERN = def("large_fern", LOWER, 0x848484, GRASS_TINT), LARGE_FERN_TOP = def("large_fern", UPPER, 0x848484, GRASS_TINT);
   public static final int BROWN_MUSHROOM = def("brown_mushroom", PLANT, 0x967251), RED_MUSHROOM = def("red_mushroom", PLANT, 0xD84B43), SWEET_BERRY = def("sweet_berry_bush", PLANT, 0x2F5F2F);
   public static final int PUMPKIN = def("pumpkin", PLAIN, 0xC57618), LILY_PAD = def("lily_pad", PLANT, 0x208030), AZALEA = def("azalea", PLANT, 0x65802F);
   public static final int FLOWERING_AZALEA_BUSH = def("flowering_azalea", PLANT, 0x8A7FA0), BLUE_ORCHID = def("blue_orchid", PLANT, 0x2FA2DC), ALLIUM = def("allium", PLANT, 0xB878ED);
   public static final int OXEYE = def("oxeye_daisy", PLANT, 0xD6E8E8), DANDELION = def("dandelion", PLANT, 0xFED639), POPPY = def("poppy", PLANT, 0xED302C);
   public static final int CORNFLOWER = def("cornflower", PLANT, 0x466AEB), BIG_DRIPLEAF = def("big_dripleaf", PLANT, 0x6F8A2C), BAMBOO = def("bamboo", PLAIN, 0x5D8A14);
   public static final int COBWEB = def("cobweb", PLANT, 0xE4E9EA), ICE = def("ice", PLAIN, 0x91B7FD), POWDER_SNOW = def("powder_snow", PLAIN, 0xF8FDFD);
   /** A lit campfire with a tall column of smoke, sunk in the ground. */
   public static final int VENT = def("campfire", PLAIN, 0xE0862A);
   public static final int COARSE_GRAVEL = def("dead_fire_coral_block", PLAIN, 0x837B77), STONE_BUTTON = def("stone_button", PLANT, 0x7D7D7D);
   // meadow and mountain flowers (2026-12-21 redesign)
   public static final int AZURE_BLUET = def("azure_bluet", PLANT, 0xE8ECEC), RED_TULIP = def("red_tulip", PLANT, 0xD9352B), ORANGE_TULIP = def("orange_tulip", PLANT, 0xE8842B);
   public static final int LILY_VALLEY = def("lily_of_the_valley", PLANT, 0xF2F5F0);
   public static final int LILAC = def("lilac", LOWER, 0xB48AC8), LILAC_TOP = def("lilac", UPPER, 0xB48AC8);
   public static final int SUNFLOWER = def("sunflower", LOWER, 0xF2C230), SUNFLOWER_TOP = def("sunflower", UPPER, 0xF2C230);
   // stand-ins inside a shape: Flora swaps them for the region's own rock and cover
   public static final int STONE_BRICKS = def("stone_bricks", PLAIN, 0x7A7A7A), CRACKED_BRICKS = def("cracked_stone_bricks", PLAIN, 0x767676), MOSSY_BRICKS = def("mossy_stone_bricks", PLAIN, 0x73796A);
   public static final int SUGAR_CANE = def("sugar_cane", PLANT, 0x82A859), SPRUCE_PLANKS = def("spruce_planks", PLAIN, 0x735431);
   public static final int ROCK_A = def(null, PLAIN, 0x808080), ROCK_B = def(null, PLAIN, 0x707070), ROCK_C = def(null, PLAIN, 0x909090), COVER = def(null, CARPET, 0xC0C0C0);
   /** Inside a shape: clears whatever plant stood here. */
   public static final int CLEAR = def(null, CARPET, 0x000000);

   // dressed stone, timber and lights for the ruins and what stands by the paths (2026-12-22)
   public static final int BRICK_STAIRS = def("stone_brick_stairs", STAIR, 0x7A7A7A), MOSSY_BRICK_STAIRS = def("mossy_stone_brick_stairs", STAIR, 0x73796A), COBBLE_STAIRS = def("cobblestone_stairs", STAIR, 0x7F7F7F);
   public static final int SPRUCE_STAIRS = def("spruce_stairs", STAIR, 0x735431), DARK_OAK_STAIRS = def("dark_oak_stairs", STAIR, 0x432B14), DIORITE_STAIRS = def("polished_diorite_stairs", STAIR, 0xC2C2C4);
   public static final int BRICK_SLAB = def("stone_brick_slab", SLAB, 0x7A7A7A), MOSSY_BRICK_SLAB = def("mossy_stone_brick_slab", SLAB, 0x73796A), COBBLE_SLAB = def("cobblestone_slab", SLAB, 0x7F7F7F);
   public static final int SPRUCE_SLAB = def("spruce_slab", SLAB, 0x735431), DARK_OAK_SLAB = def("dark_oak_slab", SLAB, 0x432B14), DIORITE_SLAB = def("polished_diorite_slab", SLAB, 0xC2C2C4);
   public static final int BRICK_WALL = def("stone_brick_wall", WALL, 0x7A7A7A), MOSSY_BRICK_WALL = def("mossy_stone_brick_wall", WALL, 0x73796A), COBBLE_WALL = def("cobblestone_wall", WALL, 0x7F7F7F);
   public static final int MOSSY_COBBLE_WALL = def("mossy_cobblestone_wall", WALL, 0x6E7660), DARK_WALL = def("polished_blackstone_brick_wall", WALL, 0x302B33), DARK_STAIRS = def("polished_blackstone_brick_stairs", STAIR, 0x302B33), DIORITE_WALL = def("diorite_wall", WALL, 0xBCBCBC);
   public static final int CHISELED = def("chiseled_stone_bricks", PLAIN, 0x777777), POLISHED_ANDESITE = def("polished_andesite", PLAIN, 0x848685), POLISHED_DIORITE = def("polished_diorite", PLAIN, 0xC2C2C4);
   public static final int DARK_BRICKS = def("polished_blackstone_bricks", PLAIN, 0x302B33), DARK_CHISELED = def("chiseled_polished_blackstone", PLAIN, 0x38333B), DARK_OAK_PLANKS = def("dark_oak_planks", PLAIN, 0x432B14);
   public static final int LANTERN = def("lantern", HANG, 0xF2B24A), SOUL_LANTERN = def("soul_lantern", HANG, 0x6FE0E6), CHAIN = def("chain", PILLAR, 0x3E4453);
   public static final int IRON_BARS = def("iron_bars", FENCE, 0x8C8C8C), HAY = def("hay_block", PILLAR, 0xA68C0D), BARREL = def("barrel", PLAIN, 0x6E5330);
   public static final int COPPER = def("oxidized_cut_copper", PLAIN, 0x4F9983), OLD_COPPER = def("weathered_cut_copper", PLAIN, 0x6D916B), SPRUCE_TRAPDOOR = def("spruce_trapdoor", TRAP, 0x67502C);
   public static final int FIRE = def("campfire", PLAIN, 0xE0862A), SOUL_FIRE = def("soul_campfire", PLAIN, 0x50C8D0);

   public static final int COUNT = count;
   /** Pillar variants. */
   public static final int AXIS_Y = 0, AXIS_X = 1, AXIS_Z = 2;
   /** Vine and fence sides. */
   public static final int NORTH = 1, EAST = 2, SOUTH = 4, WEST = 8, UP = 16;

   private Mat() {
   }

   private static int def(String block, int kind, int rgb) {
      return def(block, kind, rgb, 0);
   }

   private static int def(String block, int kind, int rgb, int tint) {
      BLOCK[count] = block;
      KIND[count] = kind;
      RGB[count] = rgb;
      TINT[count] = tint;
      return count++;
   }

   public static int id(int mat) {
      return mat & 0x3FF;
   }

   public static int variant(int mat) {
      return mat >>> 10;
   }

   public static int of(int id, int variant) {
      return id | variant << 10;
   }

   public static int kind(int mat) {
      return KIND[mat & 0x3FF];
   }

   /** Leaves, plants and thin cover go only into empty air; everything else also replaces plants and snow. */
   public static boolean soft(int mat) {
      int k = KIND[mat & 0x3FF];
      return k == LEAVES || k == SNOW_LAYER || k == VINE || k == LOWER || k == UPPER || k == PLANT || k == CARPET;
   }

   public static int stair(int id, int facing, boolean upsideDown) {
      return of(id, facing & 3 | (upsideDown ? 4 : 0));
   }

   /** The material after a quarter turn clockwise seen from above, `turns` times, mirrored in x first if asked. */
   public static int turn(int mat, int turns, boolean mirror) {
      int id = mat & 0x3FF, v = mat >>> 10, k = KIND[id];
      if (k == PILLAR) {
         return (turns & 1) == 1 && v != AXIS_Y ? of(id, v == AXIS_X ? AXIS_Z : AXIS_X) : mat;
      }
      if (k == STAIR || k == TRAP) {
         int f = v & 3;
         if (mirror && (f & 1) == 1) {
            f ^= 2;
         }
         return of(id, v & ~3 | f + turns & 3);
      }
      if (k == VINE || k == FENCE || k == WALL) {
         int sides = v & 15;
         if (mirror) {
            sides = sides & (NORTH | SOUTH) | ((sides & EAST) != 0 ? WEST : 0) | ((sides & WEST) != 0 ? EAST : 0);
         }
         for (int i = 0; i < (turns & 3); i++) {
            sides = (sides << 1 | sides >> 3) & 15;
         }
         return of(id, v & ~15 | sides);
      }
      return mat;
   }
}
