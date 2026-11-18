package gtibd.crops.client;

import gtibd.crops.GregCrops;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = GregCrops.ID, value = Dist.CLIENT)
public final class RecipeSourceTooltip {
    private RecipeSourceTooltip() {}

    @SubscribeEvent
    public static void hideOwnRecipeSource(RenderTooltipEvent.GatherComponents event) {
        event.getTooltipElements().removeIf(line -> line.left().filter(RecipeSourceTooltip::isOwnRecipeSource).isPresent());
    }

    private static boolean isOwnRecipeSource(FormattedText line) {
        if (!(line instanceof Component component)
                || !(component.getContents() instanceof TranslatableContents contents)
                || !contents.getKey().equals("jei.tooltip.recipe.by")) {
            return false;
        }
        Object[] arguments = contents.getArgs();
        if (arguments.length != 1 || !(arguments[0] instanceof String source)) return false;
        String name = ChatFormatting.stripFormatting(source);
        return GregCrops.ID.equalsIgnoreCase(name) || ModList.get().getModContainerById(GregCrops.ID)
                .map(mod -> mod.getModInfo().getDisplayName().equalsIgnoreCase(name)).orElse(false);
    }
}
