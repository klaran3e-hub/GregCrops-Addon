package gtibd.crops.math;

import java.util.List;
import java.util.function.DoubleSupplier;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;

/** Numerical rules of IC2 2.9.40 TileEntityCrop, independent of Minecraft mappings. */
public final class Ic2CropMath {
    public static final int TICK_RATE = 256;

    public record Card(String id, CropProperties properties, List<String> attributes) {
        public Card {
            attributes = List.copyOf(attributes);
        }
    }

    public record Growth(int points, boolean dies) {}

    private Ic2CropMath() {}

    public static Growth growthTick(int tier, CropGenetics genetics, int terrainWeight, IntUnaryOperator random) {
        int baseGrowth = 3 + random.applyAsInt(7) + genetics.growth();
        int minimumQuality = Math.max((tier - 1) * 4 + genetics.growth() + genetics.gain() + genetics.resistance(), 0);
        int providedQuality = terrainWeight * 5;
        if (providedQuality >= minimumQuality) {
            return new Growth(baseGrowth * (100 + providedQuality - minimumQuality) / 100, false);
        }
        int penalty = (minimumQuality - providedQuality) * 4;
        if (penalty > 100 && random.applyAsInt(32) > genetics.resistance()) return new Growth(0, true);
        return new Growth(Math.max(0, baseGrowth * (100 - penalty) / 100), false);
    }

    public static boolean attemptsCross(IntUnaryOperator random) {
        return random.applyAsInt(3) == 0;
    }

    public static boolean acceptsParent(CropGenetics genetics, IntUnaryOperator random) {
        int base = 4;
        if (genetics.growth() >= 16) base++;
        if (genetics.growth() >= 30) base++;
        if (genetics.resistance() >= 28) base += 27 - genetics.resistance();
        return base >= random.applyAsInt(16);
    }

    public static int crossingRatio(Card newCrop, Card oldCrop) {
        if (newCrop.id().equals(oldCrop.id())) return 500;
        var oldProperties = oldCrop.properties().ordered();
        var newProperties = newCrop.properties().ordered();
        int value = 0;
        for (int property = 0; property < 5; property++) {
            value += 2 - Math.abs(oldProperties.get(property) - newProperties.get(property));
        }
        for (String newAttribute : newCrop.attributes()) {
            for (String oldAttribute : oldCrop.attributes()) {
                if (newAttribute.equalsIgnoreCase(oldAttribute)) value += 5;
            }
        }
        int tierDelta = newCrop.properties().tier() - oldCrop.properties().tier();
        if (tierDelta > 1) value -= 2 * tierDelta;
        if (tierDelta < -3) value += tierDelta;
        return Math.max(0, value);
    }

    public static Card selectCross(List<Card> registry, List<Card> parents, Predicate<Card> canGrow,
                                   IntUnaryOperator random) {
        if (parents.size() < 2 || registry.isEmpty()) return null;
        int[] ratios = new int[registry.size()];
        int total = 0;
        for (int i = 0; i < registry.size(); i++) {
            Card crop = registry.get(i);
            if (canGrow.test(crop)) {
                for (Card parent : parents) total += crossingRatio(crop, parent);
            }
            ratios[i] = total;
        }
        if (total == 0) return null;
        int search = random.applyAsInt(total);
        int lower = 0;
        int upper = ratios.length - 1;
        while (lower < upper) {
            int middle = (lower + upper) / 2;
            if (search < ratios[middle]) upper = middle;
            else lower = middle + 1;
        }
        return registry.get(lower);
    }

    public static CropGenetics inherit(List<CropGenetics> parents, IntUnaryOperator random) {
        if (parents.size() < 2) throw new IllegalArgumentException("A cross requires at least two parents");
        int growth = 0;
        int gain = 0;
        int resistance = 0;
        for (CropGenetics parent : parents) {
            growth += parent.growth();
            gain += parent.gain();
            resistance += parent.resistance();
        }
        int count = parents.size();
        int bound = 1 + 2 * count;
        return new CropGenetics(
                growth / count + random.applyAsInt(bound) - count,
                gain / count + random.applyAsInt(bound) - count,
                resistance / count + random.applyAsInt(bound) - count);
    }

    public static float seedChance(int age, int tier) {
        if (age == 0) return 0.0f;
        float chance = age == 1 ? 0.25f : 0.5f;
        for (int i = 0; i < tier; i++) {
            chance = (float) (chance * 0.8);
        }
        return chance;
    }

    public static int seedCount(float baseChance, boolean harvestable, CropGenetics genetics, DoubleSupplier random) {
        float firstChance = (float) (baseChance * Math.pow(1.1, genetics.resistance()));
        if (!harvestable) return random.getAsDouble() <= firstChance * 1.5f ? 1 : 0;
        int count = random.getAsDouble() <= (firstChance + 1.0f) * 0.8f ? 1 : 0;
        float secondChance = baseChance + genetics.growth() / 100.0f;
        for (int i = 23; i < genetics.gain(); i++) {
            secondChance *= 0.95f;
        }
        return count + (random.getAsDouble() <= secondChance ? 1 : 0);
    }

    public static int harvestRolls(double gainChance, int gain, double gaussian) {
        double chance = gainChance * Math.pow(1.03, gain);
        return (int) Math.max(0L, Math.round(gaussian * chance * 0.6827 + chance));
    }
}
