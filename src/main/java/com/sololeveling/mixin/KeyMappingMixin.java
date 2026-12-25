package com.sololeveling.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import com.sololeveling.client.PackKeys;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyModifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The pack sets the default of a key (see {@link PackKeys}). */
@Mixin(KeyMapping.class)
public class KeyMappingMixin implements PackKeys.Defaults {
   @Shadow
   @Final
   @Mutable
   private InputConstants.Key defaultKey;
   @Shadow(remap = false)
   private KeyModifier keyModifierDefault;

   @Override
   public void solo_leveling$setDefault(InputConstants.Key key, KeyModifier modifier) {
      this.defaultKey = key;
      this.keyModifierDefault = modifier;
   }

   /** Both constructors that do the work; the others go through these. */
   @Inject(method = {"<init>(Ljava/lang/String;Lcom/mojang/blaze3d/platform/InputConstants$Type;ILjava/lang/String;)V",
      "<init>(Ljava/lang/String;Lnet/neoforged/neoforge/client/settings/IKeyConflictContext;Lnet/neoforged/neoforge/client/settings/KeyModifier;Lcom/mojang/blaze3d/platform/InputConstants$Key;Ljava/lang/String;)V"},
      at = @At("RETURN"), remap = false)
   private void solo_leveling$created(CallbackInfo info) {
      PackKeys.onCreated((KeyMapping)(Object)this);
   }

   @Inject(method = "same", at = @At("HEAD"), cancellable = true)
   private void solo_leveling$apart(KeyMapping other, CallbackInfoReturnable<Boolean> info) {
      if (PackKeys.apart((KeyMapping)(Object)this, other)) {
         info.setReturnValue(false);
      }
   }
}
