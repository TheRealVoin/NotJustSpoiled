package net.therealvoin.notjustspoiled.compat.mixin.toughasnails.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.therealvoin.notjustspoiled.foodspoilage.FoodSpoilageManager;
import net.therealvoin.notjustspoiled.foodspoilage.FoodStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import toughasnails.client.handler.TooltipHandler;

@Mixin(TooltipHandler.class)
public abstract class TooltipHandlerMixin {
    @ModifyArg(method = "onRenderTooltip", at = @At(value = "INVOKE", target = "Ltoughasnails/client/handler/TooltipHandler$ThirstClientTooltipComponent;<init>(I)V"))
    private static int modifyThirstValues(int defaultThirst, @Local(name = "stack") ItemStack stack) {
        Level level = Minecraft.getInstance().level;
        FoodStatus currentFoodStatus = FoodSpoilageManager.getFoodStatus(stack, level);
        if (currentFoodStatus == null) {
            return defaultThirst;
        }

        return currentFoodStatus.getModifiedNutrition(defaultThirst, level.registryAccess());
    }
}