package net.therealvoin.notjustspoiled.foodspoilage;

import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.therealvoin.notjustspoiled.NotJustSpoiled;
import net.therealvoin.notjustspoiled.data.foodstatus.FoodStatusData;
import net.therealvoin.notjustspoiled.data.foodstatus.FoodStatusEffectData;
import net.therealvoin.notjustspoiled.registry.NJSDatapackRegistries;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public enum FoodStatus implements StringRepresentable {
    FRESH("fresh", ChatFormatting.GREEN, 0),
    STALE("stale", ChatFormatting.YELLOW, 1.0 / 3.0),
    HALF_SPOILED("half-spoiled", ChatFormatting.GOLD, 2.0 / 3.0),
    SPOILED("spoiled", ChatFormatting.RED, 1);

    public static final Codec<FoodStatus> CODEC = StringRepresentable.fromEnum(FoodStatus::values);
    private final String key;
    private final ChatFormatting color;
    private final double start;
    private final ResourceLocation registryId;

    FoodStatus(String key, ChatFormatting color, double start) {
        this.key = key;
        this.color = color;
        this.start = start;
        this.registryId = ResourceLocation.fromNamespaceAndPath(NotJustSpoiled.MOD_ID, this.key);
    }

    public Component getDisplayName() {
        return Component.translatable("tooltip.notjustspoiled.food_status." + this.key).withStyle(this.color);
    }

    public ChatFormatting getColor() {
        return this.color;
    }

    public FoodStatus getNext() {
        return this.ordinal() < values().length - 1 ? values()[this.ordinal() + 1] : null;
    }

    public double getStart(int spoilageTime) {
        return spoilageTime * this.start;
    }

    public double getEnd(int spoilageTime) {
        FoodStatus nextFoodStatus = this.getNext();
        return nextFoodStatus == null ? spoilageTime : nextFoodStatus.getStart(spoilageTime) - 1;
    }

    public boolean canCurativeItemsRemoveEffects(RegistryAccess registryAccess) {
        return this.getData(registryAccess).canCurativeItemsRemoveEffects();
    }

    public boolean canAnimalsHatchFromEggs(RegistryAccess registryAccess) {
        return this.getData(registryAccess).canAnimalsHatchFromEggs();
    }

    public int getModifiedNutrition(int defaultNutrition, RegistryAccess registryAccess) {
        return defaultNutrition == 0 ? defaultNutrition : Math.max(1, (int) Math.round(defaultNutrition * this.getData(registryAccess).nutritionMultiplier()));
    }

    private FoodStatusData getData(RegistryAccess registryAccess) {
        return registryAccess.registryOrThrow(NJSDatapackRegistries.FOOD_STATUS_DATA_KEY).get(this.registryId);
    }

    public List<FoodStatusEffectData> getEffects(RegistryAccess registryAccess) {
        return this.getData(registryAccess).effects();
    }

    public void applyEffects(LivingEntity entity) {
        Level level = entity.level();

        if (!level.isClientSide()) {
            this.getData(level.registryAccess()).applyEffects(entity);
        }
    }

    @Override
    public @NotNull String getSerializedName() {
        return this.key;
    }
}