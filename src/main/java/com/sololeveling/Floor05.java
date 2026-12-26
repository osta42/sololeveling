package com.sololeveling;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.server.level.ServerPlayer;

/**
 * Floor 5, The Mortuary (docs/floors/05-mortuary.md): a round tower whose wall is nothing but drawers. Hunters arrive
 * part of the way down, walk round the wall past the dead who are not quite put away, and meet the Mortician at the
 * bottom. The measures are in {@link Floor05Tower}, the shapes in {@link Floor05Shapes}, what the room does in
 * {@link Floor05Room}.
 */
public final class Floor05 extends FloorPlan {
   /** Where a body went, as punched on its toe tag: still here, to the forest (floor 8), to the ice (11), to the ovens (14). */
   public static final int KEPT = 0, PLANTED = 1, FROZEN = 2, BURNED = 3;
   /** The colour of every warning on this floor, and of all that is not one. */
   static final int WARNING = 0xFF9238, TURQUOISE = 0x58D8C8;
   static DeferredHolder<EntityType<?>, EntityType<Floor05Dead.Traybearer>> traybearer;
   static DeferredHolder<EntityType<?>, EntityType<Floor05Dead.Drawn>> drawn;
   static DeferredHolder<EntityType<?>, EntityType<Floor05Dead.Vigil>> vigil;
   static DeferredHolder<EntityType<?>, EntityType<Floor05Mortician>> mortician;

   public Floor05() {
      super(5);
   }

   /**
    * Draws the hospital's brass toe tag, for any floor: five stamped digits and one punched mark. It hangs from
    * {@code (x, y, z)}, faces +z and is {@code size} high, all in the shape's units. Which numbers belong to which floor
    * is in the plan, under "The brass toe tag".
    */
   public static void toeTag(SculptProps s, double x, double y, double z, double size, int number, int mark) {
      Floor05Shapes.toeTag(s, Sculpt.v(x, y, z), size, number, mark);
   }

   // ---------------------------------------------------------------- the place

   @Override
   public BoundingBox room() {
      return new BoundingBox(-50, -8, -50, 50, 64, 51);
   }

   @Override
   public BlockPos entry() {
      return new BlockPos(0, Floor05Tower.LAND, 45);
   }

   @Override
   public BlockPos heart() {
      return new BlockPos(0, 0, -2);
   }

   @Override
   public int fallBelow() {
      return -6;
   }

   @Override
   public float fallCost() {
      return 0.15F;
   }

   /** Not the bed of a drawer: whoever falls later must not be set back into one. */
   @Override
   protected boolean safe(double x, double y, double z) {
      return !Floor05Tower.inCell(x, y, z);
   }

   @Override
   protected void fell(FloorStage stage, ServerPlayer player) {
      Floor05Room room = Floor05Room.of(stage);
      if (room != null) {
         room.setBack(player);
      }
   }

   /** Grave Hush, but with a cause that can be put out: {@link #onHeal}. */
   @Override
   public boolean ownTwist() {
      return true;
   }

   /** Bodies fall from the wall to a place far from it, long drawers cross the floor and tags fly by themselves. */
   @Override
   public double reach(String shape) {
      return shape.equals("drop") ? 48.0 : shape.startsWith("tag_") ? 34.0 : shape.equals("long") ? 28.0 : shape.equals("disc") ? 22.0 : super.reach(shape);
   }

   @Override
   protected void build(FloorCanvas c) {
      Floor05Tower.build().forEach((key, kind) -> {
         int x = (int)(key >> 40 & 0xFFFFF) - 512, y = (int)(key >> 20 & 0xFFFFF) - 512, z = (int)(key & 0xFFFFF) - 512;
         c.set(x, y, z, block(kind, Sculpt.hash(x, y, z)));
      });
   }

   private static BlockState slab(net.minecraft.world.level.block.Block block) {
      return block.defaultBlockState().setValue(SlabBlock.TYPE, SlabType.BOTTOM);
   }

   private static BlockState block(Floor05Tower.Kind kind, double chance) {
      return switch (kind) {
         case TILE -> (chance < 0.3 ? Blocks.CALCITE : Blocks.POLISHED_DIORITE).defaultBlockState();
         case TILE_DARK -> Blocks.POLISHED_TUFF.defaultBlockState();
         case JOINT, DOME -> (chance < 0.12 && kind == Floor05Tower.Kind.DOME ? Blocks.CRACKED_DEEPSLATE_TILES : Blocks.DEEPSLATE_TILES).defaultBlockState();
         case GRATE -> Blocks.WAXED_WEATHERED_COPPER_GRATE.defaultBlockState();
         case WATER -> Blocks.WATER.defaultBlockState();
         case SEA -> Blocks.SEA_LANTERN.defaultBlockState();
         case BED, SHAFT, PASS_WALL -> (chance < 0.15 ? Blocks.CRACKED_DEEPSLATE_BRICKS : Blocks.DEEPSLATE_BRICKS).defaultBlockState();
         case HATCH, BRASS -> Blocks.WAXED_EXPOSED_CUT_COPPER.defaultBlockState();
         case HATCH_RIM, LANDING_RIM -> Blocks.WAXED_CUT_COPPER.defaultBlockState();
         case QUARTZ, QUARTZ_BACK -> Blocks.SMOOTH_QUARTZ.defaultBlockState();
         case SLAB_FOOT -> Blocks.CHISELED_TUFF.defaultBlockState();
         case BACK -> Blocks.POLISHED_DEEPSLATE.defaultBlockState();
         case BACK_BRICK, WALK -> Blocks.TUFF_BRICKS.defaultBlockState();
         case WALK_HALF, BENCH -> slab(kind == Floor05Tower.Kind.BENCH ? Blocks.SPRUCE_SLAB : Blocks.TUFF_BRICK_SLAB);
         case RUNNER -> Blocks.RED_NETHER_BRICKS.defaultBlockState();
         case RUNNER_HALF -> slab(Blocks.RED_NETHER_BRICK_SLAB);
         case UNDER -> Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
         case BAR -> Blocks.IRON_BARS.defaultBlockState();
         case POST -> Blocks.POLISHED_BLACKSTONE_WALL.defaultBlockState();
         case LANTERN -> Blocks.SOUL_LANTERN.defaultBlockState();
         case HANGING -> Blocks.SOUL_LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true);
         case LANDING -> Blocks.POLISHED_ANDESITE.defaultBlockState();
         case PASS_FLOOR -> Blocks.DARK_OAK_PLANKS.defaultBlockState();
         case PASS_HALF -> slab(Blocks.DARK_OAK_SLAB);
         case PASS_BACK -> Blocks.SPRUCE_PLANKS.defaultBlockState();
         case PASS_POST -> Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState();
         case RIB -> Blocks.WAXED_OXIDIZED_CUT_COPPER.defaultBlockState();
         case CHUTE -> Blocks.BLACKSTONE.defaultBlockState();
         case GOLD -> Blocks.GOLD_BLOCK.defaultBlockState();
         case LINING -> Blocks.RED_WOOL.defaultBlockState();
         case WARM -> Blocks.OCHRE_FROGLIGHT.defaultBlockState();
         case UNSEEN_WALL -> Blocks.BARRIER.defaultBlockState();
         case LIGHT_HIGH -> Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 14);
         case LIGHT_LOW -> Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, 10);
      };
   }

   // ---------------------------------------------------------------- its shapes

   @Override
   protected void shape(String name, SculptProps s) {
      Floor05Shapes.draw(name, s);
   }

   @Override
   public List<String> shapes() {
      return List.of("hall", "tray", "drawn", "vigil", "loaded", "unloaded", "cabinet", "long", "shove", "drop", "disc", "fallen", "ladder", "lid", "tag_2_0", "tag_48113_0", "tag_48114_0", "tag_48115_0");
   }

   @Override
   public List<View> views() {
      List<View> all = new ArrayList<>();
      all.add(new View("lift", 0, 24.5, 45, 180, 2));
      all.add(new View("rail", 0, 24.5, 32, 180, 28));
      all.add(new View("high", 26, 46, 24, 135, 38));
      all.add(new View("floor", 14, 0.5, 26, 155, -16));
      all.add(new View("walk", Floor05Tower.x(44, 37.5), Floor05Tower.walk(44) + 0.5, Floor05Tower.z(44, 37.5), 100, 4));
      all.add(new View("king", 2, 46.5, -35.4, 180, -2));
      all.add(new View("passage", Floor05Tower.x(300, 44.8), Floor05Tower.passage(300) + 0.5, Floor05Tower.z(300, 44.8), 205, 8));
      all.add(new View("slab", 6, 0.5, 3, 145, 6));
      String[] acts = {"sweep", "long", "setdown", "tag", "strokes", "slip", "empty", "filed"};
      int[] at = {17, 40, 27, 17, 15, 62, 24, 23};
      for (int i = 0; i < acts.length; i++) {
         all.add(new View("mortician-" + acts[i], 0, 0.5, 16, 180, -8, at[i], "mortician", Floor05Mortician.SWEEP + i));
      }
      all.add(new View("moment-set-down", 0, 0.5, 16, 180, -8, 20, "mortician", Floor05Mortician.MOMENT));
      all.add(new View("moment-rises", 0, 0.5, 16, 180, -8, 44, "mortician", Floor05Mortician.MOMENT));
      all.add(new View("moment-drawers", 0, 0.5, 26, 180, -26, 92, "mortician", Floor05Mortician.MOMENT));
      all.add(new View("tray-shove", 0, 0.5, 20, 180, 0, 15, "traybearer", Floor05Dead.Traybearer.SHOVE));
      all.add(new View("tray-fall", 0, 0.5, 20, 180, 0, 18, "traybearer", Floor05Dead.Traybearer.FALL));
      all.add(new View("tray-disc", 0, 0.5, 20, 180, 0, 17, "traybearer", Floor05Dead.Traybearer.DISC));
      all.add(new View("tray-brace", 0, 0.5, 20, 180, 0, 20, "traybearer", Floor05Dead.Traybearer.BRACE));
      all.add(new View("drawn-spring", 0, 0.5, 20, 180, 4, 11, "drawn", Floor05Dead.Drawn.SPRING));
      all.add(new View("drawn-pounce", 0, 0.5, 20, 180, 4, 15, "drawn", Floor05Dead.Drawn.POUNCE));
      all.add(new View("vigil-spill", 0, 0.5, 20, 180, 0, 12, "vigil", Floor05Dead.Vigil.SPILL));
      all.add(new View("mortician-lift", 0, 0.5, 16, 180, -8, 18, "mortician", Floor05Mortician.LIFT));
      all.add(new View("mortician-cross", 0, 0.5, 16, 180, -8, 66, "mortician", Floor05Mortician.CROSS));
      all.add(new View("drawn-rake", 0, 0.5, 20, 180, 4, 12, "drawn", Floor05Dead.Drawn.RAKE));
      all.add(new View("drawn-drop", 0, 0.5, 20, 180, 4, 17, "drawn", Floor05Dead.Drawn.DROP));
      all.add(new View("vigil-wax", 0, 0.5, 20, 180, 0, 16, "vigil", Floor05Dead.Vigil.WAX));
      all.add(new View("vigil-hush", 0, 0.5, 20, 180, 0, 20, "vigil", Floor05Dead.Vigil.HUSH));
      return all;
   }

   // ---------------------------------------------------------------- its creatures

   @Override
   protected void register() {
      traybearer = FloorMob.type(5, "traybearer", Floor05Dead.Traybearer::new, 0.9F, 2.4F);
      drawn = FloorMob.type(5, "drawn", Floor05Dead.Drawn::new, 1.2F, 1.1F);
      vigil = FloorMob.type(5, "vigil", Floor05Dead.Vigil::new, 0.9F, 3.3F);
      mortician = FloorMob.type(5, "mortician", Floor05Mortician::new, 2.2F, 5.0F);
      NeoForge.EVENT_BUS.register(Floor05.class);
   }

   @Override
   protected void attributes(EntityAttributeCreationEvent event) {
      event.put(traybearer.get(), FloorMob.stats(1.0, 1.67, 0.22).build());
      event.put(drawn.get(), FloorMob.stats(0.5, 1.67, 0.31).build());
      event.put(vigil.get(), FloorMob.stats(0.8, 1.67, 0.2).build());
      event.put(mortician.get(), FloorMob.stats(19.4, 6.0, 0.2).build());
   }

   @Override
   public int enemies() {
      return 9;
   }

   // ---------------------------------------------------------------- the fight

   @Override
   protected void begin(FloorStage stage) {
      Floor05Room.open(stage).furnish();
   }

   @Override
   protected void tick(FloorStage stage) {
      Floor05Room room = Floor05Room.of(stage);
      if (room != null) {
         room.tick();
      }
   }

   @Override
   protected void won(FloorStage stage) {
      Floor05Room room = Floor05Room.of(stage);
      if (room != null) {
         room.won();
      }
   }

   // ---------------------------------------------------------------- what the game tells

   private static boolean here(ServerPlayer player) {
      return Floors.floor(player) == 5;
   }

   /** A fall costs a share of health, counted by {@link Floor05Room}; the game's own reckoning would kill. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onFall(LivingFallEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && here(player)) {
         event.setDamageMultiplier(0.0F);
      }
   }

   /** Grave Hush has a cause here: once the Vigils are gone and the cabinet is broken, healing is whole again. */
   @SubscribeEvent(priority = EventPriority.LOWEST)
   public static void onHeal(LivingHealEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && here(player)) {
         Floor05Room room = Floor05Room.with(player);
         if (room != null && room.hushed()) {
            event.setAmount(event.getAmount() * SpireTwists.HEAL_FACTOR);
         }
      }
   }

   @SubscribeEvent
   public static void onLeave(PlayerEvent.PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Floor05Room room = Floor05Room.with(player);
         if (room != null) {
            room.leaves(player);
         }
      }
   }

   /** Whatever else goes wrong, nobody stays in a drawer that no fight is keeping shut. */
   @SubscribeEvent
   public static void onPlayer(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player && player.tickCount % 20 == 0 && here(player)) {
         Floor05Room.letOut(player);
      }
   }
}
