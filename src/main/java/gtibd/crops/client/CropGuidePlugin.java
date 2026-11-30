package gtibd.crops.client;

import gtibd.crops.GregCrops;
import gtibd.crops.crop.CropCard;
import gtibd.crops.crop.CropCards;
import gtibd.crops.crop.CropContent;
import gtibd.crops.crop.CropSeedItem;
import gtibd.crops.crop.CropSubstrate;
import gtibd.crops.crop.Ic2Crops;
import gtibd.crops.math.CropGenetics;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

@JeiPlugin
public final class CropGuidePlugin implements IModPlugin {
    private static final ResourceLocation ID = GregCrops.id("crop_guide");
    private static final RecipeType<CropGuideEntry> GUIDE = RecipeType.create(
            GregCrops.ID, "crop_guide", CropGuideEntry.class);
    private static final CropGenetics GUIDE_GENES = new CropGenetics(1, 1, 1);

    @Override
    public ResourceLocation getPluginUid() { return ID; }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(CropContent.SEED_BAG.get(), (stack, context) -> {
            CropCard crop = CropSeedItem.card(stack);
            return crop == null || CropSeedItem.scanLevel(stack) <= 0
                    ? IIngredientSubtypeInterpreter.NONE : crop.key();
        });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new CropGuideCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        List<CropGuideEntry> entries = CropCards.all().stream()
                .sorted(Comparator.comparingInt((CropCard crop) -> crop.getProperties().tier()).thenComparing(CropCard::key))
                .map(CropGuideEntry::of)
                .toList();
        registration.addRecipes(GUIDE, entries);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(new ItemStack(CropContent.STICK_ITEM.get()), GUIDE);
    }

    private record CropGuideEntry(CropCard crop, ItemStack seedBag, List<ItemStack> starterItems,
                                  List<ItemStack> harvest, Optional<CropSubstrate> substrate) {
        static CropGuideEntry of(CropCard crop) {
            if (crop == Ic2Crops.WEED) {
                return new CropGuideEntry(crop, ItemStack.EMPTY, List.of(),
                        List.of(new ItemStack(CropContent.WEED.get())), Optional.empty());
            }
            List<ItemStack> harvest = new ArrayList<>();
            for (ItemStack stack : crop.harvestExamples()) {
                if (!stack.isEmpty() && harvest.stream().noneMatch(existing -> ItemStack.isSameItemSameTags(existing, stack))) {
                    harvest.add(stack.copyWithCount(1));
                }
            }
            return new CropGuideEntry(crop, CropSeedItem.create(crop, GUIDE_GENES, 4),
                    CropCards.getBaseSeeds(crop), harvest, crop.growthSubstrate());
        }

        boolean isWeed() { return crop == Ic2Crops.WEED; }
    }

    private static final class CropGuideCategory implements IRecipeCategory<CropGuideEntry> {
        private static final int WIDTH = 170;
        private static final int HEIGHT = 90;
        private static final int OUTPUT_X = 82;
        private static final int SLOT_Y = 27;
        private static final int PRIMARY_TEXT = 0x303030;
        private static final int SECONDARY_TEXT = 0x505050;
        private final IDrawable icon;

        CropGuideCategory(IGuiHelper gui) {
            icon = gui.createDrawableItemStack(new ItemStack(CropContent.STICK_ITEM.get()));
        }

        @Override
        public RecipeType<CropGuideEntry> getRecipeType() { return GUIDE; }
        @Override
        public Component getTitle() { return Component.translatable("gtibdcrops.jei.crop_guide"); }
        @Override
        public IDrawable getIcon() { return icon; }
        @Override
        public int getWidth() { return WIDTH; }
        @Override
        public int getHeight() { return HEIGHT; }

        @Override
        public void setRecipe(IRecipeLayoutBuilder layout, CropGuideEntry entry, IFocusGroup focuses) {
            if (!entry.starterItems().isEmpty()) {
                layout.addInputSlot(4, SLOT_Y).setStandardSlotBackground()
                        .addItemStacks(entry.starterItems());
            }
            if (!entry.seedBag().isEmpty()) {
                int x = entry.starterItems().isEmpty() ? 4 : 24;
                layout.addInputSlot(x, SLOT_Y).setStandardSlotBackground().addItemStack(entry.seedBag());
                layout.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStack(entry.seedBag());
            }
            for (int index = 0; index < Math.min(entry.harvest().size(), 5); index++) {
                layout.addOutputSlot(OUTPUT_X + index * 17, SLOT_Y).setStandardSlotBackground()
                        .addItemStacks(entry.harvest().subList(index, index == 4 ? entry.harvest().size() : index + 1));
            }
            entry.substrate().filter(root -> !root.examples().isEmpty()).ifPresent(root ->
                    layout.addSlot(RecipeIngredientRole.CATALYST, 4, 51).setStandardSlotBackground()
                            .addItemStacks(root.examples())
                            .addRichTooltipCallback((slot, tooltip) -> {
                                if (slot.getDisplayedItemStack().filter(item -> item.is(Items.LAVA_BUCKET)).isPresent()) {
                                    tooltip.add(Component.translatable("gtibdcrops.jei.crop_guide.lava"));
                                }
                            }));
        }

        @Override
        public void draw(CropGuideEntry entry, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
            Font font = Minecraft.getInstance().font;
            Component name = Component.translatable(entry.crop().getUnlocalizedName());
            graphics.drawString(font, name, 4, 2, PRIMARY_TEXT, false);
            String source = entry.isWeed() ? "weed" : entry.starterItems().isEmpty() ? "breeding" : "planting";
            drawHint(font, graphics, source, 4, 16);
            String harvest = entry.crop().key().equals("ic2:reed") ? "harvest_reed" : "harvest";
            drawHint(font, graphics, harvest, OUTPUT_X, 16);
            if (entry.isWeed()) {
                drawHint(font, graphics, "weeding", 4, 52);
            } else if (entry.substrate().isPresent()) {
                CropSubstrate root = entry.substrate().get();
                int x = root.examples().isEmpty() ? 4 : 25;
                graphics.drawString(font, Component.translatable("gtibdcrops.jei.crop_guide.substrate",
                        root.maxDepth()), x, 52, PRIMARY_TEXT, false);
                if (root.solidColumn()) drawHint(font, graphics, "solid_column", x, 63);
            }
            drawHint(font, graphics, "uses", 4, 79);
        }

        private void drawHint(Font font, GuiGraphics graphics, String key, int x, int y) {
            graphics.drawString(font, Component.translatable("gtibdcrops.jei.crop_guide." + key),
                    x, y, SECONDARY_TEXT, false);
        }
    }
}
