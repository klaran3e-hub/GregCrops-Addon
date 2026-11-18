package gtibd.crops.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public final class GtGuiTextures {
    public static final ResourceLocation PANEL = texture("base/background.png");
    public static final ResourceLocation SLOT = texture("base/slot.png");

    private GtGuiTextures() {}

    public static ResourceLocation texture(String path) {
        return new ResourceLocation("gtceu", "textures/gui/" + path);
    }

    public static void blitNineSlice(GuiGraphics graphics, ResourceLocation texture, int x, int y,
                                     int width, int height, int sourceWidth, int sourceHeight, int border) {
        int[] u = {0, border, sourceWidth - border, sourceWidth};
        int[] v = {0, border, sourceHeight - border, sourceHeight};
        int[] targetX = {x, x + border, x + width - border, x + width};
        int[] targetY = {y, y + border, y + height - border, y + height};
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                graphics.blit(texture, targetX[column], targetY[row], targetX[column + 1] - targetX[column],
                        targetY[row + 1] - targetY[row], u[column], v[row],
                        u[column + 1] - u[column], v[row + 1] - v[row], sourceWidth, sourceHeight);
            }
        }
    }
}
