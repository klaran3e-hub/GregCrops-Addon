package gtibd.crops.math;

import java.util.List;

/** Crop tier and the five traits used by IC2's crossbreeding ratio. */
public record CropProperties(int tier, int chemistry, int consumable, int defensive, int colorful, int weed) {
    public List<Integer> ordered() {
        return List.of(chemistry, consumable, defensive, colorful, weed);
    }
}
