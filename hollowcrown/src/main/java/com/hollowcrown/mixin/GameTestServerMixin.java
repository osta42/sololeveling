package com.hollowcrown.mixin;

import net.minecraft.gametest.framework.GameTestServer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Only for the proof run (-Dhollowcrown.proof=true): the headless test server makes a normal world with a chosen
 * seed instead of its flat one, so real terrain generation can be tested without a client or an EULA file.
 * Does nothing otherwise.
 */
@Mixin(GameTestServer.class)
public abstract class GameTestServerMixin {
   @Redirect(method = "lambda$create$1", require = 0,
         at = @At(value = "FIELD", target = "Lnet/minecraft/world/level/levelgen/presets/WorldPresets;FLAT:Lnet/minecraft/resources/ResourceKey;"))
   private static ResourceKey<WorldPreset> hollowcrown$preset() {
      return Boolean.getBoolean("hollowcrown.proof") ? WorldPresets.NORMAL : WorldPresets.FLAT;
   }

   @Redirect(method = "lambda$create$1", require = 0,
         at = @At(value = "FIELD", target = "Lnet/minecraft/gametest/framework/GameTestServer;WORLD_OPTIONS:Lnet/minecraft/world/level/levelgen/WorldOptions;"))
   private static WorldOptions hollowcrown$options() {
      return Boolean.getBoolean("hollowcrown.proof") ? new WorldOptions(Long.getLong("hollowcrown.seed", 1L), true, false) : new WorldOptions(0L, false, false);
   }
}
