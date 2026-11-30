package net.therealvoin.notjustspoiled.data.foodstatus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public record FoodStatusData(boolean canCurativeItemsRemoveEffects, boolean canAnimalsHatchFromEggs, double nutritionMultiplier, List<FoodStatusEffectData> effects) {
    public static final Codec<FoodStatusData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.BOOL
                            .fieldOf("can_curative_items_remove_effects")
                            .forGetter(FoodStatusData::canCurativeItemsRemoveEffects),
                    Codec.BOOL
                            .fieldOf("can_animals_hatch_from_eggs")
                            .forGetter(FoodStatusData::canAnimalsHatchFromEggs),
                    Codec.doubleRange(0, 1)
                            .fieldOf("nutrition_multiplier")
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