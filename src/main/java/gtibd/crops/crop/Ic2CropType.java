package gtibd.crops.crop;

/** Crop identifiers and final stages from IC2 2.9.40. */
public enum Ic2CropType {
    weed("weed", 4),
    wheat("wheat", 7),
    carrots("carrots", 3),
    potato("potato", 3),
    beetroots("beetroots", 3),
    pumpkin("pumpkin", 3),
    melon("melon", 3),
    dandelion("dandelion", 3),
    poppy("poppy", 3),
    blackthorn("blackthorn", 3),
    tulip("tulip", 3),
    cyazint("cyazint", 3),
    venomilia("venomilia", 5),
    reed("reed", 2),
    stickyReed("sticky_reed", 3),
    cocoa("cocoa", 3),
    flax("flax", 3),
    redMushroom("red_mushroom", 2),
    brownMushroom("brown_mushroom", 2),
    netherWart("nether_wart", 2),
    terraWart("terra_wart", 2),
    oakSapling("oak_sapling", 4),
    spruceSapling("spruce_sapling", 4),
    birchSapling("birch_sapling", 4),
    jungleSapling("jungle_sapling", 4),
    acaciaSapling("acacia_sapling", 4),
    darkOakSapling("dark_oak_sapling", 4),
    ferru("ferru", 3),
    cyprium("cyprium", 3),
    stagnium("stagnium", 3),
    plumbiscus("plumbiscus", 3),
    aurelia("aurelia", 4),
    shining("shining", 4),
    redWheat("red_wheat", 6),
    coffee("coffee", 4),
    hops("hops", 6),
    eatingPlant("eating_plant", 5);

    private final String id;
    private final int maxAge;

    Ic2CropType(String id, int maxAge) {
        this.id = id;
        this.maxAge = maxAge;
    }

    public String id() {
        return id;
    }

    public int maxAge() {
        return maxAge;
    }
}
