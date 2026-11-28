package net.therealvoin.notjustspoiled.compat.mixin.dragnlivestock;

import com.dragn0007.dragnlivestock.util.ThrownFertilizedEgg;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.therealvoin.notjustspoiled.foodspoilage.FoodSpoilageManager;
import net.therealvoin.notjustspoiled.foodspoilage.FoodStatus;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(ThrownFertilizedEgg.class)
public abstract class ThrownFertilizedEggMixin {
    @WrapOperation(method = "onHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean cancelChickenSpawnIfFoodIsSpoiled(Level level, Entity entity, Operation<Boolean> originalMethod) {
        FoodStatus foodStatus = FoodSpoilageManager.getFoodStatus(((ThrownFertilizedEgg)(Object)this).getItem(), level);

        if (foodStatus == null || foodStatus.canAnimalsHatchFromEggs(level.registryAccess())) {
            return originalMethod.call(level, entity);
        }

        return false;
    }
}