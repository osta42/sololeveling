package com.sololeveling;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;

/** An old piece into the matching rune ({@link OldGear}): a shapeless recipe, so recipe viewers show it, that leaves the enchantments as a book. */
public final class OldGearRecipe extends ShapelessRecipe {
   public OldGearRecipe(String group, CraftingBookCategory category, ItemStack result, NonNullList<Ingredient> ingredients) {
      super(group, category, result, ingredients);
   }

   private static OldGearRecipe of(ShapelessRecipe recipe) {
      return new OldGearRecipe(recipe.getGroup(), recipe.category(), recipe.getResultItem(null), recipe.getIngredients());
   }

   @Override
   public boolean matches(CraftingInput input, Level level) {
      return super.matches(input, level) && input.items().stream().anyMatch(OldGear::hooked) == this.isSpecial();
   }

   /** The one that takes an Auto-Fire Hook off, so that it is not lost with the piece; not for recipe viewers. */
   @Override
   public boolean isSpecial() {
      return OldGear.isHook(this.getResultItem(null));
   }

   @Override
   public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
      NonNullList<ItemStack> left = super.getRemainingItems(input);
      for (int i = 0; i < left.size(); i++) {
         ItemStack back = this.isSpecial() ? OldGear.unhooked(input.getItem(i)) : OldGear.remains(input.getItem(i));
         if (!back.isEmpty()) {
            left.set(i, back);
         }
      }
      return left;
   }

   /** 280 pop-ups when a mod unlocks every recipe would be too many. */
   @Override
   public boolean showNotification() {
      return false;
   }

   @Override
   public RecipeSerializer<?> getSerializer() {
      return OldGear.RECIPE.get();
   }

   public static final class Serializer implements RecipeSerializer<OldGearRecipe> {
      private static final MapCodec<OldGearRecipe> CODEC = RecipeSerializer.SHAPELESS_RECIPE.codec().xmap(OldGearRecipe::of, r -> r);
      private static final StreamCodec<RegistryFriendlyByteBuf, OldGearRecipe> STREAM = RecipeSerializer.SHAPELESS_RECIPE.streamCodec().map(OldGearRecipe::of, r -> r);

      @Override
      public MapCodec<OldGearRecipe> codec() {
         return CODEC;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, OldGearRecipe> streamCodec() {
         return STREAM;
      }
   }
}
