package com.sololeveling.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Queue;
import java.util.function.BooleanSupplier;
import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Quitting must end. Land that was being put away and was wanted again before it was saved goes back into this queue each
 * time it is taken out, until the land round it is finished; and that is finished by this same thread, which while the
 * game closes never leaves the queue ("Saving worlds" for ever). A lift that goes off and comes back does just that.
 * So each pass takes only what was waiting when it began.
 */
@Mixin(ChunkMap.class)
public class ChunkMapMixin {
   @Unique
   private int sololeveling$left;

   @Inject(method = "processUnloads", at = @At("HEAD"), require = 0)
   private void sololeveling$begin(BooleanSupplier more, CallbackInfo info) {
      this.sololeveling$left = -1;
   }

   @WrapOperation(method = "processUnloads", at = @At(value = "INVOKE", target = "Ljava/util/Queue;poll()Ljava/lang/Object;"), require = 0)
   private Object sololeveling$take(Queue<?> queue, Operation<Object> poll) {
      if (this.sololeveling$left < 0) {
         this.sololeveling$left = queue.size();
      }
      return this.sololeveling$left-- > 0 ? poll.call(queue) : null;
   }
}
