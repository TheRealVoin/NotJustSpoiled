package net.therealvoin.notjustspoiled.data.foodstatus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public record FoodStatusData(boolean isHarmful, double nutritionMultiplier, List<FoodStatusEffectData> effects) {
    public static final Codec<FoodStatusData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.BOOL
                            .fieldOf("isHarmful")
                            .forGetter(FoodStatusData::isHarmful),
                    Codec.doubleRange(0, 1)
                            .fieldOf("nutritionMultiplier")
                            .forGetter(FoodStatusData::nutritionMultiplier),
                    FoodStatusEffectData.CODEC
                            .listOf()
                            .optionalFieldOf("effects", List.of())
                            .forGetter(FoodStatusData::effects)
            ).apply(instance, FoodStatusData::new)
    );

    public void applyEffects(LivingEntity entity) {
        for (FoodStatusEffectData effectData : this.effects()) {
            effectData.applyEffect(entity);
        }
    }
}