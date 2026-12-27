package com.hollowcrown;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * The Old Kings' Barrow by the Bearers' Road (docs/overhaul/VALLEY-JOURNEY.md, sections 5 and 9.4): a long green mound with a
 * stone door and three chambers, one below the other. {@link BarrowBuild} draws it; here is what happens in it.
 *
 * <p>Four guards lie under the floor of the third chamber. They rise only when that chamber's chest is opened or broken, and only
 * against a hunter who has not beaten them yet. Walking, looking and reading never wakes them.
 */
final class ValeSiteKingsBarrow extends WasteSite {
   ValeSiteKingsBarrow() {
      super("kings-barrow");
   }

   @Override
   int clearing() {
      return 8;
   }

   @Override
   void build(WasteKit k) {
      new BarrowBuild(k).all();
   }

   @Override
   List<Guards> companies() {
      WasteHostiles.Who draugr = WasteHostiles.who(WasteHostiles.CA + "draugr", EntityType.HUSK), elite = WasteHostiles.who(WasteHostiles.CA + "elite_draugr", EntityType.WITHER_SKELETON);
      return List.of(new Guards(true, WasteHostiles.who(WasteHostiles.CA + "royal_draugr", EntityType.WITHER_SKELETON), elite, draugr, draugr));
   }

   /** Never by themselves: {@link #taken} raises them. */
   @Override
   boolean guarded(ServerLevel level) {
      return false;
   }

   private BlockPos at(int[] spot) {
      return new BlockPos(this.x + spot[0], Terrain.height(this.x, this.z) + spot[1], this.z + spot[2]);
   }

   BlockPos chest() {
      return this.at(BarrowBuild.CHEST);
   }

   /** Whether somebody stands in the third chamber itself, not on its stair and not on the mound above it. */
   boolean inThird(ServerPlayer p) {
      double dx = p.getX() - this.x - 0.5, dz = p.getZ() - this.z - 0.5, up = p.getY() - Terrain.height(this.x, this.z);
      return BarrowBuild.out(dx, dz) < BarrowBuild.WIDE + 0.5 && up > BarrowBuild.FLOOR3 - 1.5 && up < BarrowBuild.FLOOR3 + 10;
   }

   /** Once a second: whoever stands in the third chamber has reached it, each for themself, whenever they come. */
   @Override
   void seen(ServerLevel level) {
      for (ServerPlayer p : level.players()) {
         if (!p.isSpectator() && this.inThird(p)) {
            Explored.reachedBy(p, this);
         }
      }
   }

   /** The chest is opened as always; the guards rise for it. */
   @Override
   boolean used(ServerLevel level, ServerPlayer player, BlockPos at, BlockState state) {
      if (at.equals(this.chest())) {
         this.taken(level, player);
      }
      return false;
   }

   /** How many rose. None while they are up already, or for a hunter who has seen them fall. */
   int taken(ServerLevel level, ServerPlayer player) {
      WasteHostiles.Company c = WasteHostiles.COMPANIES.stream().filter(k -> k.site().equals(this.name)).findFirst().orElseThrow();
      if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL || player.isCreative() || WasteHostiles.cleared(player, c) || !WasteHostiles.standing(level, c).isEmpty()) {
         return 0;
      }
      return WasteHostiles.rouse(level, c, player);
   }

   /** Breaking the chest is taking as well. */
   @EventBusSubscriber(modid = HollowCrown.MODID)
   static final class Broken {
      private Broken() {
      }

      @SubscribeEvent
      static void onBreak(BlockEvent.BreakEvent event) {
         if (event.getPlayer() instanceof ServerPlayer player && WasteHostiles.ours(player.serverLevel()) && Places.of("kings-barrow") instanceof ValeSiteKingsBarrow site && event.getPos().equals(site.chest())
               && !event.getLevel().getBlockState(event.getPos()).isAir()) {
            site.taken(player.serverLevel(), player);
         }
      }
   }
}
