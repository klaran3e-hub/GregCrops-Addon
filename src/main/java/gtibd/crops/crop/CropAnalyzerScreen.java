package gtibd.crops.crop;

import gtibd.crops.GregCrops;
import gtibd.crops.client.GtGuiTextures;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = GregCrops.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CropAnalyzerScreen extends AbstractContainerScreen<CropAnalyzerMenu> {
    private static final ResourceLocation DISPLAY = GtGuiTextures.texture("base/display.png");

    public CropAnalyzerScreen(CropAnalyzerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 223;
    }

    @SubscribeEvent
    public static void register(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(CropContent.ANALYZER_MENU.get(), CropAnalyzerScreen::new));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        GtGuiTextures.blitNineSlice(graphics, GtGuiTextures.PANEL, leftPos, topPos, imageWidth, imageHeight, 16, 16, 4);
        for (var slot : menu.slots) {
            graphics.blit(GtGuiTextures.SLOT, leftPos + slot.x - 1, topPos + slot.y - 1, 0, 0, 18, 18, 18, 18);
        }
        graphics.blit(DISPLAY, leftPos + 7, topPos + 32, 162, 104, 0, 0, 182, 117, 182, 117);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        float titleScale = Math.min(1.0f, 88.0f / Math.max(1, font.width(title)));
        graphics.pose().pushPose();
        graphics.pose().translate(61, 11, 0);
        graphics.pose().scale(titleScale, titleScale, 1.0f);
        graphics.drawString(font, title, 0, 0, 0x353535, false);
        graphics.pose().popPose();
        ItemStack seed = menu.getSlot(1).getItem();
        if (seed.isEmpty()) return;
        CropCard crop = CropSeedItem.card(seed);
        int level = CropSeedItem.scanLevel(seed);
        Component name = Component.translatable(crop == null || level <= 0 ? CropSeedItem.UNKNOWN_PLANT : crop.getUnlocalizedName());
        graphics.drawString(font, name, 12, 39, 0xffffff, false);
        if (crop == null || level <= 0) return;
        if (level >= 2) {
            graphics.drawString(font, Component.translatable("gtibdcrops.analyzer.tier", crop.getProperties().tier()), 12, 55, 0xffffff, false);
            graphics.drawString(font, Component.translatable("gtibdcrops.analyzer.author"), 12, 73, 0xffffff, false);
            graphics.drawString(font, crop.getDiscoveredBy(), 12, 85, 0xffffff, false);
        }
        if (level >= 3) {
            String[] traits = crop.getAttributes();
            var overview = Component.empty();
            for (int i = 0; i < Math.min(traits.length, 4); i++) {
                if (i > 0) overview.append(", ");
                String trait = traits[i];
                String key = trait.toLowerCase(Locale.ROOT).replace(' ', '_');
                overview.append(Component.translatableWithFallback("gtibdcrops.trait." + key, trait));
            }
            var lines = font.split(overview, 152);
            for (int i = 0; i < Math.min(lines.size(), 3); i++) {
                graphics.drawString(font, lines.get(i), 12, 104 + i * 10, 0xd6dfd5, false);
            }
        }
        if (level >= 4) {
            var stats = CropSeedItem.genetics(seed);
            drawStat(graphics, Component.translatable("gtibdcrops.analyzer.growth", stats.growth()), 55, 0xaeff2f);
            drawStat(graphics, Component.translatable("gtibdcrops.analyzer.gain", stats.gain()), 73, 0xeec000);
            drawStat(graphics, Component.translatable("gtibdcrops.analyzer.resistance", stats.resistance()), 94, 0x00ced1);
        }
    }

    private void drawStat(GuiGraphics graphics, Component stat, int y, int color) {
        graphics.drawString(font, stat, 163 - font.width(stat), y, color, false);
    }
}
