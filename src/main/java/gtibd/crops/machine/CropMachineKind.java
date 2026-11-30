package gtibd.crops.machine;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import java.math.BigDecimal;
import java.math.MathContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/** Crop Manager tiers registered by GT5-Unofficial's Gregtech4Content. */
enum CropMachineKind {
    LV("lv", 1), MV("mv", 2), HV("hv", 3), EV("ev", 4), IV("iv", 5),
    LUV("luv", 6), ZPM("zpm", 7), UV("uv", 8);

    enum Role { WEED_EX, FERTILIZER, OUTPUT }
    record Position(Role role, int x, int y) {}

    static final int WORK_INTERVAL = 100;
    /** Every tier draws 8 EU/t, charged only for cycles that harvested or tended a crop. */
    static final long EU_PER_TICK = 8;
    static final long CYCLE_COST = EU_PER_TICK * WORK_INTERVAL;
    static final int INVENTORY_SIZE = 21;
    static final int FIRST_WEED_EX = 1;
    static final int FIRST_FERTILIZER = 3;
    static final int FIRST_OUTPUT = 7;
    static final List<Position> SLOTS = createSlots();

    final String id;
    final int tier;
    final int radius;
    final int waterCapacity;
    final long voltage;
    final long energyCapacity;

    CropMachineKind(String tierName, int tier) {
        id = tierName + "_crop_manager";
        this.tier = tier;
        radius = 5 + (tier - 1) * 2;
        waterCapacity = 32000 * tier;
        voltage = GTValues.V[tier];
        energyCapacity = voltage * tier * voltage;
    }

    /** The 8 EU/t draw as a share of one amp at this tier, two significant figures (LV 0.25, MV 0.063). */
    String amperage() {
        return new BigDecimal((double) EU_PER_TICK / voltage).round(new MathContext(2)).toPlainString();
    }

    int area() { return radius * 2 + 1; }

    /** "8 EU/t (0.25 A LV)", the draw while harvesting. */
    Component draw() {
        return Component.translatable("gtibdcrops.crop_manager.draw", EU_PER_TICK, amperage(), GTValues.VNF[tier]);
    }

    List<Component> tooltip() {
        return List.of(
                Component.translatable("gtibdcrops.crop_manager.tooltip").withStyle(ChatFormatting.GRAY),
                Component.translatable("gtceu.universal.tooltip.voltage_in", FormattingUtil.formatNumbers(voltage), GTValues.VNF[tier]),
                Component.translatable("gtceu.universal.tooltip.amperage_in", 1),
                Component.translatable("gtceu.universal.tooltip.energy_storage_capacity", FormattingUtil.formatNumbers(energyCapacity)),
                Component.translatable("gtibdcrops.crop_manager.tooltip.usage", draw()),
                Component.translatable("gtceu.universal.tooltip.working_area", area(), area()),
                Component.translatable("gtceu.universal.tooltip.fluid_storage_capacity", FormattingUtil.formatNumbers(waterCapacity)),
                Component.translatable("gtibdcrops.crop_manager.tooltip.water"));
    }

    private static List<Position> createSlots() {
        List<Position> slots = new ArrayList<>(INVENTORY_SIZE - 1);
        for (int index = 0; index < 2; index++) slots.add(new Position(Role.WEED_EX, 8 + index * 18, 14));
        for (int index = 0; index < 4; index++) slots.add(new Position(Role.FERTILIZER, 8 + index % 2 * 18, 32 + index / 2 * 18));
        for (int index = 0; index < 14; index++) slots.add(new Position(Role.OUTPUT, 62 + index % 6 * 18, 8 + index / 6 * 18));
        return List.copyOf(slots);
    }
}
