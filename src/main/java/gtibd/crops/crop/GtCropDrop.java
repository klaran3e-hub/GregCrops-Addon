package gtibd.crops.crop;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

/** GT5 MetaGeneratedItem02 crop drops, with the original metadata retained in the asset paths. */
enum GtCropDrop {
    Plumbilia("crop_drop_plumbilia", null),
    Argentia("crop_drop_argentia", null),
    Indigo("crop_drop_indigo", null),
    Ferru("crop_drop_ferru", null),
    Aurelia("crop_drop_aurelia", null),
    TeaLeaf("crop_drop_tea_leaf", null),
    OilBerry("crop_drop_oil_berry", null),
    BobsYerUncleRanks("crop_drop_bobs_yer_uncle_ranks", null),
    UUMBerry("crop_drop_uumberry", null),
    UUABerry("crop_drop_uuaberry", null),
    MilkWart("crop_drop_milk_wart", null),
    Bauxite("crop_drop_bauxite", null),
    Ilmenite("crop_drop_ilmenite", null),
    Pitchblende("crop_drop_pitchblende", null),
    Uraninite("crop_drop_uraninite", null),
    Thorium("crop_drop_thorium", null),
    Nickel("crop_drop_nickel", null),
    Zinc("crop_drop_zinc", null),
    Manganese("crop_drop_manganese", null),
    Coppon("crop_drop_coppon", null),
    Scheelite("crop_drop_scheelite", null),
    Platinum("crop_drop_platinum", null),
    Iridium("crop_drop_iridium", null),
    Osmium("crop_drop_osmium", null),
    Naquadah("crop_drop_naquadah", null),
    Mica("crop_drop_mica", null),
    Tine("crop_drop_tine", null),
    Chilly("crop_drop_chilly", new FoodProperties.Builder().nutrition(1).saturationMod(0.3f).effect(() -> new MobEffectInstance(MobEffects.CONFUSION, 200, 1, false, false), 0.4f).build()),
    Lemon("crop_drop_lemon", new FoodProperties.Builder().nutrition(1).saturationMod(0.3f).build()),
    Tomato("crop_drop_tomato", new FoodProperties.Builder().nutrition(1).saturationMod(0.2f).build()),
    MTomato("crop_drop_mtomato", new FoodProperties.Builder().nutrition(9).saturationMod(1f).effect(() -> new MobEffectInstance(MobEffects.REGENERATION, 100, 100, false, false), 1f).build()),
    Grapes("crop_drop_grapes", new FoodProperties.Builder().nutrition(2).saturationMod(0.3f).build()),
    Onion("crop_drop_onion", new FoodProperties.Builder().nutrition(2).saturationMod(0.2f).build()),
    Cucumber("crop_drop_cucumber", new FoodProperties.Builder().nutrition(1).saturationMod(0.2f).build()),
    Rape("crop_drop_rape", null);

    private final String itemId;
    private final FoodProperties food;
    private RegistryObject<Item> item;

    GtCropDrop(String itemId, FoodProperties food) {
        this.itemId = itemId;
        this.food = food;
    }

    static void register() {
        for (GtCropDrop drop : values()) {
            drop.item = CropContent.registerItem(drop.itemId, () ->
                    new Item(drop.food == null ? new Item.Properties() : new Item.Properties().food(drop.food)));
        }
    }

    ItemStack stack() {
        return item.get().getDefaultInstance();
    }
}
