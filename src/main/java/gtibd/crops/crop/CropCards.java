package gtibd.crops.crop;

import gtibd.crops.math.CropGenetics;
import gtibd.crops.math.Ic2CropMath;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class CropCards {
    public record BaseSeed(CropCard card, int age, int count, CropGenetics genetics) {}

    private static final Map<String, Map<String, CropCard>> CARDS = new HashMap<>();
    private static final Map<Item, List<BaseSeed>> BASE_SEEDS = new HashMap<>();
    private static List<Ic2CropMath.Card> crossCandidates = List.of();

    private CropCards() {}

    public static void register(CropCard card) {
        if (CARDS.computeIfAbsent(card.getOwner(), owner -> new HashMap<>()).putIfAbsent(card.getId(), card) != null) {
            throw new IllegalArgumentException("Duplicate crop " + card.key());
        }
    }

    public static CropCard get(String key) {
        int separator = key.indexOf(':');
        return separator <= 0 ? null : get(key.substring(0, separator), key.substring(separator + 1));
    }

    public static CropCard get(String owner, String id) {
        Map<String, CropCard> ownedCards = CARDS.get(owner);
        return ownedCards == null ? null : ownedCards.get(id);
    }

    public static List<CropCard> all() {
        return CARDS.values().stream().flatMap(cards -> cards.values().stream()).toList();
    }

    public static void finishRegistration() {
        crossCandidates = all().stream().map(CropCard::geneticsCard).toList();
    }

    static List<Ic2CropMath.Card> crossCandidates() {
        return crossCandidates;
    }

    public static void registerBaseSeed(Item item, CropCard card, int age, int growth, int gain, int resistance) {
        registerBaseSeed(new ItemStack(item), card, age, growth, gain, resistance);
    }

    public static void registerBaseSeed(ItemStack stack, CropCard card, int age, int growth, int gain, int resistance) {
        List<BaseSeed> seeds = BASE_SEEDS.computeIfAbsent(stack.getItem(), item -> new ArrayList<>());
        if (seeds.stream().anyMatch(seed -> seed.count() == stack.getCount())) return;
        seeds.add(new BaseSeed(card, age, stack.getCount(), new CropGenetics(growth, gain, resistance)));
        seeds.sort(Comparator.comparingInt(BaseSeed::count).reversed());
    }

    public static BaseSeed getBaseSeed(ItemStack stack) {
        for (BaseSeed seed : BASE_SEEDS.getOrDefault(stack.getItem(), List.of())) {
            if (seed.count() <= stack.getCount()) return seed;
        }
        return null;
    }

    public static List<ItemStack> getBaseSeeds(CropCard card) {
        return BASE_SEEDS.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(BuiltInRegistries.ITEM::getKey)))
                .flatMap(entry -> entry.getValue().stream()
                        .filter(seed -> seed.card() == card)
                        .map(seed -> new ItemStack(entry.getKey(), seed.count())))
                .toList();
    }
}
