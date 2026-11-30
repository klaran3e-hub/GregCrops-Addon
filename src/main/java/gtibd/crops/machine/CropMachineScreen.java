package gtibd.crops.machine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import gtibd.crops.GregCrops;
import gtibd.crops.client.GtGuiTextures;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = GregCrops.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class CropMachineScreen extends AbstractContainerScreen<CropMachineMenu> {
    private static final ResourceLocation TANK = GtGuiTextures.texture("base/fluid_tank_background.png");
    private static final ResourceLocation TANK_GLASS = GtGuiTextures.texture("base/fluid_tank_overlay.png");
    private static final ResourceLocation TOGGLE = GtGuiTextures.texture("widget/toggle_button_background.png");
    private static final ResourceLocation POWER = GtGuiTextures.texture("widget/button_power.png");
    private static final ResourceLocation WATER = GtGuiTextures.texture("icon/bucket_mode/water_drop.png");
    private static final ResourceLocation MATURE = GtGuiTextures.texture("widget/button_check.png");
    private static final int ENERGY_LEFT = 111;
    private static final int ENERGY_TOP = 75;
    private static final int ENERGY_WIDTH = 58;
    private static final int ENERGY_HEIGHT = 6;
    private static final int STATUS_TOP = 65;
    private static final String[] OPTIONS = {"care", "harvest", "maturity"};

    public CropMachineScreen(CropMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(CropMachines.MENU.get(), CropMachineScreen::new));
    }

    @Override
    protected void init() {
        super.init();
        for (int i = 0; i < OPTIONS.length; i++) addRenderableWidget(new CropToggle(i));
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        // The original machine window has no title; only the status sits above the energy bar.
        Component status = menu.status().text();
        float scale = Math.min(1.0f, (float) ENERGY_WIDTH / font.width(status));
        graphics.pose().pushPose();
        graphics.pose().translate(ENERGY_LEFT, STATUS_TOP + (1 - scale) * font.lineHeight / 2, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.drawString(font, status, 0, 0, 0xffffffff, false);
        graphics.pose().popPose();
    }

    private List<Component> energyTooltip() {
        CropMachineKind kind = menu.kind();
        return List.of(
                Component.translatable("gtceu.jade.energy_stored",
                        FormattingUtil.formatNumbers(menu.energyStored()), FormattingUtil.formatNumbers(kind.energyCapacity)),
                Component.translatable("gtceu.universal.tooltip.voltage_in", FormattingUtil.formatNumbers(kind.voltage), GTValues.VNF[kind.tier]),
                menu.status() == CropMachine.Status.WORKING
                        ? Component.translatable("gtibdcrops.crop_manager.energy.draw", kind.draw())
                        : Component.translatable("gtibdcrops.crop_manager.energy.idle"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
        if (mouseX >= leftPos + 47 && mouseX < leftPos + 57 && mouseY >= topPos + 7 && mouseY < topPos + 61) {
            graphics.renderTooltip(font, Component.translatable("gtibdcrops.crop_manager.water", menu.water(), menu.waterCapacity()), mouseX, mouseY);
        } else if (isHovering(ENERGY_LEFT, STATUS_TOP, ENERGY_WIDTH, ENERGY_TOP + ENERGY_HEIGHT - STATUS_TOP, mouseX, mouseY)) {
            graphics.renderComponentTooltip(font, energyTooltip(), mouseX, mouseY);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        GtGuiTextures.blitNineSlice(graphics, GtGuiTextures.PANEL, leftPos, topPos, imageWidth, imageHeight, 16, 16, 4);
        for (var slot : menu.slots) {
            graphics.blit(GtGuiTextures.SLOT, leftPos + slot.x - 1, topPos + slot.y - 1, 0, 0, 18, 18, 18, 18);
        }
        GtGuiTextures.blitNineSlice(graphics, TANK, leftPos + 47, topPos + 7, 10, 54, 20, 58, 2);
        if (menu.water() > 0) drawWater(graphics);
        int x = leftPos + ENERGY_LEFT;
        int y = topPos + ENERGY_TOP;
        int filled = (int) ((ENERGY_WIDTH - 2) * menu.energyStored() / menu.kind().energyCapacity);
        graphics.fill(x, y, x + ENERGY_WIDTH, y + ENERGY_HEIGHT, 0xff272d35);
        graphics.fill(x + 1, y + 1, x + 1 + Mth.clamp(filled, 0, ENERGY_WIDTH - 2), y + ENERGY_HEIGHT - 1, 0xffeee600);
        GtGuiTextures.blitNineSlice(graphics, TANK_GLASS, leftPos + 47, topPos + 7, 10, 54, 20, 58, 2);
    }

    private void drawWater(GuiGraphics graphics) {
        int filled = Mth.clamp(Mth.ceil(50.0 * menu.water() / menu.waterCapacity()), 0, 50);
        FluidStack stack = new FluidStack(Fluids.WATER, menu.water());
        IClientFluidTypeExtensions water = IClientFluidTypeExtensions.of(Fluids.WATER);
        TextureAtlasSprite texture = Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(water.getStillTexture(stack));
        int tint = water.getTintColor(stack);
        graphics.blit(leftPos + 49, topPos + 59 - filled, 0, 6, filled, texture,
                ((tint >>> 16) & 255) / 255.0f, ((tint >>> 8) & 255) / 255.0f, (tint & 255) / 255.0f, 1.0f);
    }

    private final class CropToggle extends AbstractButton {
        private final int option;

        CropToggle(int option) {
            super(leftPos + 47 + option * 20, topPos + 63, 18, 18,
                    Component.translatable("gtibdcrops.crop_manager." + OPTIONS[option]));
            this.option = option;
        }

        @Override
        public void onPress() {
            if (minecraft != null && minecraft.gameMode != null) minecraft.gameMode.handleInventoryButtonClick(menu.containerId, option);
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            boolean enabled = menu.enabled(option);
            setTooltip(Tooltip.create(Component.translatable("gtibdcrops.crop_manager." + OPTIONS[option] + (enabled ? ".disable" : ".enable"))));
            graphics.blit(TOGGLE, getX(), getY(), 0, enabled ? 18 : 0, 18, 18, 18, 36);
            if (option == 1) {
                graphics.blit(POWER, getX(), getY(), 0, enabled ? 18 : 0, 18, 18, 18, 36);
            } else if (option == 0) {
                graphics.blit(WATER, getX() + 1, getY() + 1, 16, 16, 0, 0, 16, 16, 16, 16);
            } else {
                graphics.blit(MATURE, getX() + 1, getY() + 1, 0, 0, 16, 16, 16, 16);
            }
        }

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {
            defaultButtonNarrationText(output);
        }
    }
}
