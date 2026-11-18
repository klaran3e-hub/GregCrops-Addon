package gtibd.crops.crop;

import com.google.gson.JsonObject;
import com.gregtechceu.gtceu.api.recipe.ingredient.FluidContainerIngredient;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/** IC2's shapeless crafting with a drainable fluid container. */
final class FluidShapelessRecipe extends ShapelessRecipe {
    FluidShapelessRecipe(ShapelessRecipe recipe) {
        super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getResultItem(RegistryAccess.EMPTY), recipe.getIngredients());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer inventory) {
        NonNullList<ItemStack> remainder = super.getRemainingItems(inventory);
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack input = inventory.getItem(slot);
            for (var ingredient : getIngredients()) {
                if (ingredient instanceof FluidContainerIngredient fluid && fluid.test(input)) {
                    remainder.set(slot, fluid.getExtractedStack(input.copyWithCount(1)));
                    break;
                }
            }
        }
        return remainder;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CropContent.FLUID_SHAPELESS.get();
    }

    static final class Serializer implements RecipeSerializer<FluidShapelessRecipe> {
        private final ShapelessRecipe.Serializer vanilla = new ShapelessRecipe.Serializer();

        @Override
        public FluidShapelessRecipe fromJson(ResourceLocation id, JsonObject recipe) {
            return new FluidShapelessRecipe(vanilla.fromJson(id, recipe));
        }

        @Override
        public FluidShapelessRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf data) {
            return new FluidShapelessRecipe(vanilla.fromNetwork(id, data));
        }

        @Override
        public void toNetwork(FriendlyByteBuf data, FluidShapelessRecipe recipe) {
            vanilla.toNetwork(data, recipe);
        }
    }
}
