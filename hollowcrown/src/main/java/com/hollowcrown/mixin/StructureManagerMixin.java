package com.hollowcrown.mixin;

import com.hollowcrown.HollowCrown;
import com.hollowcrown.Region;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * /locate and explorer maps (and anything else that searches for a structure without generating it) ask this whether a
 * structure would start in a chunk. They now get the same answer world generation does (ChunkGeneratorMixin): nothing
 * inside the region, and no raid where Solo Leveling's distance banding refuses it. Before, they pointed at places where
 * the structure never generated (owner's loose ends list, 2026-12-20).
 */
@Mixin(StructureManager.class)
public abstract class StructureManagerMixin {
   @Shadow
   @Final
   private LevelAccessor level;

   @Inject(method = "checkStructurePresence", at = @At("HEAD"), cancellable = true)
   private void hollowcrown$sameAsGeneration(ChunkPos pos, Structure structure, StructurePlacement placement, boolean skipKnown,
         CallbackInfoReturnable<StructureCheckResult> cir) {
      if (!(this.level instanceof ServerLevel server) || !HollowCrown.owns(server.getChunkSource().getGenerator())) {
         return;
      }
      if (Region.noStructures(pos)) {
         cir.setReturnValue(StructureCheckResult.START_NOT_PRESENT);
         return;
      }
      var band = HollowCrown.structureBand;
      if (band != null) {
         var key = server.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(structure);
         if (key != null && band.test(key, pos)) {
            cir.setReturnValue(StructureCheckResult.START_NOT_PRESENT);
         }
      }
   }
}
