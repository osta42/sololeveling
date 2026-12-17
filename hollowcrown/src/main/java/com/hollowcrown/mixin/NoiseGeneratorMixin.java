package com.hollowcrown.mixin;

import com.hollowcrown.Fill;
import com.hollowcrown.HollowCrown;
import com.hollowcrown.Region;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.biome.Climate;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.blending.Blender;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Takes the centre of the overworld away from the terrain generator. These methods run after the terrain mods
 * have set the generator up, so it does not matter which of them are installed.
 */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class NoiseGeneratorMixin {
   /** Inside the fog wall the seed's terrain is never made: cheaper than making it and throwing it away. */
   @Inject(method = "fillFromNoise", at = @At("HEAD"), cancellable = true)
   private void hollowcrown$fill(Blender blender, RandomState random, StructureManager structures, ChunkAccess chunk,
         CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir) {
      if (HollowCrown.owns(this) && Region.kind(chunk.getPos()) == Region.INSIDE) {
         cir.setReturnValue(CompletableFuture.supplyAsync(Util.wrapThreadWithTaskName("hollow_crown_fill", () -> {
            Fill.inside(chunk);
            return chunk;
         }), Util.backgroundExecutor()));
      }
   }

   /** On the fog wall and just outside it the seed's terrain is made first, then bent towards ours. */
   @Inject(method = "fillFromNoise", at = @At("RETURN"), cancellable = true)
   private void hollowcrown$blend(Blender blender, RandomState random, StructureManager structures, ChunkAccess chunk,
         CallbackInfoReturnable<CompletableFuture<ChunkAccess>> cir) {
      if (HollowCrown.owns(this) && Region.kind(chunk.getPos()) == Region.BAND) {
         cir.setReturnValue(cir.getReturnValue().thenApply(done -> {
            Fill.blend(done);
            return done;
         }));
      }
   }

   @Inject(method = "doCreateBiomes", at = @At("HEAD"), cancellable = true)
   private void hollowcrown$biomes(Blender blender, RandomState random, StructureManager structures, ChunkAccess chunk, CallbackInfo ci) {
      if (HollowCrown.owns(this) && Region.kind(chunk.getPos()) == Region.INSIDE) {
         chunk.fillBiomesFromNoise((qx, qy, qz, sampler) -> HollowCrown.biome(qx << 2, qz << 2), Climate.empty());
         ci.cancel();
      }
   }

   /** Our blocks are final: no surface rules of the seed's biomes over them. */
   @Inject(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V",
         at = @At("HEAD"), cancellable = true)
   private void hollowcrown$surface(WorldGenRegion region, StructureManager structures, RandomState random, ChunkAccess chunk, CallbackInfo ci) {
      if (HollowCrown.owns(this) && Region.kind(chunk.getPos()) == Region.INSIDE) {
         ci.cancel();
      }
   }

   /** After the seed's surface is laid on the chunks that straddle the fog wall, our ash goes over it. */
   @Inject(method = "buildSurface(Lnet/minecraft/server/level/WorldGenRegion;Lnet/minecraft/world/level/StructureManager;Lnet/minecraft/world/level/levelgen/RandomState;Lnet/minecraft/world/level/chunk/ChunkAccess;)V",
         at = @At("RETURN"))
   private void hollowcrown$ashEdge(WorldGenRegion region, StructureManager structures, RandomState random, ChunkAccess chunk, CallbackInfo ci) {
      if (HollowCrown.owns(this) && Region.kind(chunk.getPos()) == Region.BAND) {
         Fill.ashEdge(chunk);
      }
   }

   /** Solid rock underground until the cavern is built: no caves or ravines. */
   @Inject(method = "applyCarvers", at = @At("HEAD"), cancellable = true)
   private void hollowcrown$carvers(WorldGenRegion region, long seed, RandomState random, BiomeManager biomes, StructureManager structures,
         ChunkAccess chunk, GenerationStep.Carving step, CallbackInfo ci) {
      if (HollowCrown.owns(this) && Region.kind(chunk.getPos()) == Region.INSIDE) {
         ci.cancel();
      }
   }
}
