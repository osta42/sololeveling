package com.sololeveling;

import java.util.Optional;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Keeps a hunter who changes dimension from freezing the game (QC C7, 2026-12-21).
 *
 * <p>A hunter keeps the block they last stood on ({@code mainSupportingBlockPos}). After a change of dimension the
 * first tick in the new one looks that block up there, at the old coordinates. A Spire floor is 10,000 blocks and more
 * from the middle of its dimension, so a hunter sent back to the hall made the server generate overworld land that far
 * out on the spot, with everything waiting: 40 seconds and more in the whole pack, and for good when the world
 * generator needed the server in turn. The hall itself was loaded all along.
 *
 * <p>Forgetting the old block makes the game use the hunter's own position, as it does for anyone in the air. This runs
 * for every change of dimension in the pack, whichever mod makes it.
 */
public final class Arrivals {
   private Arrivals() {
   }

   @SubscribeEvent
   public static void onChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
      event.getEntity().mainSupportingBlockPos = Optional.empty();
   }
}
