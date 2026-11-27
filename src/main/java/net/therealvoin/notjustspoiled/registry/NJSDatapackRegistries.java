package net.therealvoin.notjustspoiled.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.therealvoin.notjustspoiled.NotJustSpoiled;
import net.therealvoin.notjustspoiled.data.dimensionspoilage.DimensionSpoilageData;
import net.therealvoin.notjustspoiled.data.foodcategory.FoodCategoryData;
import net.therealvoin.notjustspoiled.data.foodstatus.FoodStatusData;

public class NJSDatapackRegistries {
    public static final ResourceKey<Registry<FoodStatusData>> FOOD_STATUS_DATA_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(NotJustSpoiled.MOD_ID, "food_status"));
    public static final ResourceKey<Registry<FoodCategoryData>> FOOD_CATEGORY_DATA_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(NotJustSpoiled.MOD_ID, "food_category"));
    public static final ResourceKey<Registry<DimensionSpoilageData>> DIMENSION_SPOILAGE_DATA_KEY = ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(NotJustSpoiled.MOD_ID, "dimension_spoilage"));
}