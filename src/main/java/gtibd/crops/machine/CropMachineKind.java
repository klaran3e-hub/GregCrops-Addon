package gtibd.crops.machine;

import com.gregtechceu.gtceu.api.GTValues;
import java.util.ArrayList;
import java.util.List;

/** Crop Manager tiers registered by GT5-Unofficial's Gregtech4Content. */
enum CropMachineKind {
    LV("lv", 1), MV("mv", 2), HV("hv", 3), EV("ev", 4), IV("iv", 5),
    LUV("luv", 6), ZPM("zpm", 7), UV("uv", 8);

    enum Role { WEED_EX, FERTILIZER, OUTPUT }
    record Position(Role role, int x, int y) {}

    static final int WORK_INTERVAL = 100;
    static final int TICKS_PER_AMP = 50;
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

    private static List<Position> createSlots() {
        List<Position> slots = new ArrayList<>(INVENTORY_SIZE - 1);
        for (int index = 0; index < 2; index++) slots.add(new Position(Role.WEED_EX, 8 + index * 18, 14));
        for (int index = 0; index < 4; index++) slots.add(new Position(Role.FERTILIZER, 8 + index % 2 * 18, 32 + index / 2 * 18));
        for (int index = 0; index < 14; index++) slots.add(new Position(Role.OUTPUT, 62 + index % 6 * 18, 8 + index / 6 * 18));
        return List.copyOf(slots);
    }
}
