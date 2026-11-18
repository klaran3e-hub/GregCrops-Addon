package gtibd.crops.math;

/** Stats stored independently for each plant and seed. */
public record CropGenetics(int growth, int gain, int resistance) {
    public static final CropGenetics BASE = new CropGenetics(0, 0, 0);

    public CropGenetics {
        growth = clamp(growth);
        gain = clamp(gain);
        resistance = clamp(resistance);
    }

    private static int clamp(int value) {
        return Math.max(0, Math.min(31, value));
    }
}
