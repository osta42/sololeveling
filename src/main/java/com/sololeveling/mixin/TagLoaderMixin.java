package com.sololeveling.mixin;

import com.sololeveling.Retired;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagEntry;
import net.minecraft.tags.TagLoader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Takes {@link Retired} enchantments out of the tags that hand enchantments out. A "remove" list in a tag file would only
 * reach mods loaded before this one; here it comes after every mod's file.
 */
@Mixin(TagLoader.class)
public abstract class TagLoaderMixin {
   @Shadow
   @Final
   private String directory;

   @Inject(method = "load", at = @At("RETURN"))
   private void sololeveling$retire(ResourceManager resources, CallbackInfoReturnable<Map<ResourceLocation, List<TagLoader.EntryWithSource>>> info) {
      Map<ResourceLocation, List<TagLoader.EntryWithSource>> tags = info.getReturnValue();
      if (!Registries.tagsDirPath(Registries.ENCHANTMENT).equals(this.directory) || !tags.containsKey(Retired.ID)) {
         return;
      }
      for (ResourceLocation tag : Retired.CIRCULATION) {
         List<TagLoader.EntryWithSource> entries = tags.get(tag);
         if (entries != null) {
            entries.add(new TagLoader.EntryWithSource(TagEntry.optionalTag(Retired.ID), "solo_leveling", true));
         }
      }
   }
}
