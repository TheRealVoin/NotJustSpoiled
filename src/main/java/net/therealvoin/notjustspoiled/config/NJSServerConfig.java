package net.therealvoin.notjustspoiled.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class NJSServerConfig {
    public static final ForgeConfigSpec CONFIG;
    public static final ForgeConfigSpec.DoubleValue FOOD_SPOILAGE_IN_INVENTORY_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue FOOD_SPOILAGE_IN_STORAGE_MULTIPLIER;
    public static final ForgeConfigSpec.DoubleValue FOOD_SPOILAGE_ON_OPEN_AIR_MULTIPLIER;
    public static final ForgeConfigSpec.EnumValue<FoodCraftingMode> FOOD_CRAFTING_MODE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.translation("config.notjustspoiled.food_spoilage_multiplier").push("Food Spoilage Multiplier");
        FOOD_SPOILAGE_IN_INVENTORY_MULTIPLIER = builder
                .comment("A modifier that affects the speed of food spoiling in inventory.")
                .translation("config.notjustspoiled.food_spoilage_multiplier.inventory")
                .worldRestart()
                .defineInRange("foodSpoilageInInventoryMultiplier", 1, 0.01, 100);

        FOOD_SPOILAGE_IN_STORAGE_MULTIPLIER = builder
                .comment("A modifier that affects the speed of food spoiling in storage.")
                .translation("config.notjustspoiled.food_spoilage_multiplier.storage")
                .worldRestart()
                .defineInRange("foodSpoilageInStorageMultiplier", 0.7, 0.01, 100);

        FOOD_SPOILAGE_ON_OPEN_AIR_MULTIPLIER = builder
                .comment("A modifier that affects the speed of food spoiling on open air.")
                .translation("config.notjustspoiled.food_spoilage_multiplier.open_air")
                .worldRestart()
                .defineInRange("foodSpoilageOnOpenAirMultiplier", 2, 0.01, 100);
        builder.pop();

        FOOD_CRAFTING_MODE = builder
                .comment(
                        "Correctly calculates the spoilage time of a crafted food.",
                        "AVERAGE: the spoilage time is defined as an arithmetic mean of the spoilage time of all ingredients.",
                        "SAME_STATUS: the food can be crafted only when all ingredients have the same status.",
                        "WORST_STATUS: the spoilage time is determined by the worst ingredient, ignoring others.",
                        "FRESH_ONLY: the food can be crafted only when all ingredients have fresh status.",
                        "FRESH_OR_STALE_STATUS: the food can be crafted only when all ingredients are fresh or stale. If all food is fresh or stale, then AVERAGE logic will be applied, and when there are both, then WORST_STATUS will be applied."
                )
                .translation("config.notjustspoiled.food_crafting_mode")
                .worldRestart()
                .defineEnum("foodCraftingMode", FoodCraftingMode.FRESH_OR_STALE_STATUS);

        CONFIG = builder.build();
    }
}