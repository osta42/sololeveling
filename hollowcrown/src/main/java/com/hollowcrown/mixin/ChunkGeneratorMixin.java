package com.hollowcrown.mixin;

import com.hollowcrown.HollowCrown;
import com.hollowcrown.Region;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
   /** No other mod's structure starts in the region or close enough to reach into it. */
   @Inject(method = "tryGenerateStructure", at = @At("HEAD"), cancellable = true)
   private void hollowcrown$noStructures(StructureSet.StructureSelectionEntry entry, StructureManager structures, RegistryAccess registries,
         RandomState random, StructureTemplateManager templates, long seed, ChunkAccess chunk, ChunkPos pos, SectionPos section,
         CallbackInfoReturnable<Boolean> cir) {
      if (HollowCrown.owns(this) && Region.noStructures(pos)) {
         cir.setReturnValue(false);
         return;
      }
      // raids only where the land is strong enough for their grade (Solo Leveling's distance banding)
      var band = HollowCrown.structureBand;
      if (band != null && HollowCrown.owns(this) && entry.structure().unwrapKey().map(key -> band.test(key.location(), pos)).orElse(false)) {
         cir.setReturnValue(false);
      }
   }

   /** No trees, ores, lakes or any other feature of the seed's biomes inside the fog wall. */
   @Inject(method = "applyBiomeDecoration", at = @At("HEAD"), cancellable = true)
   private void hollowcrown$noFeatures(WorldGenLevel level, ChunkAccess chunk, StructureManager structures, CallbackInfo ci) {
      if (HollowCrown.owns(this) && Region.kind(chunk.getPos()) == Region.INSIDE) {
         ci.cancel();
      }
   }
}
