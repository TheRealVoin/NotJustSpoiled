package net.therealvoin.notjustspoiled.compat.appleskin;

import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.therealvoin.notjustspoiled.foodspoilage.FoodSpoilageManager;
import net.therealvoin.notjustspoiled.foodspoilage.FoodStatus;
import squeek.appleskin.api.event.FoodValuesEvent;
import squeek.appleskin.api.food.FoodValues;

public class AppleSkinIntegration {
    public static void init() {
        if (ModList.get().isLoaded("appleskin")) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> MinecraftForge.EVENT_BUS.register(AppleSkinIntegration.class));
        }
    }

    @SubscribeEvent
    public static void modifyFoodValues(FoodValuesEvent event) {
        Level level = event.player.level();
        FoodStatus foodStatus = FoodSpoilageManager.getFoodStatus(event.itemStack, level);

        if (foodStatus == null) {
            return;
        }

        int defaultNutrition = event.defaultFoodValues.hunger;
        float defaultSaturationModifier = event.defaultFoodValues.saturationModifier;
        event.modifiedFoodValues = new FoodValues(
                foodStatus.getModifiedNutrition(defaultNutrition, level.registryAccess()),
                defaultSaturationModifier
        );
    }
}