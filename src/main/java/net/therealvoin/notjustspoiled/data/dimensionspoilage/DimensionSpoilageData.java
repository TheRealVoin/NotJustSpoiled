package net.therealvoin.notjustspoiled.data.dimensionspoilage;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;

public record DimensionSpoilageData(ResourceLocation dimension, double spoilageSpeedMultiplier) {
    public static final Codec<DimensionSpoilageData> CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    ResourceLocation.CODEC
                            .fieldOf("dimension")
                            .forGetter(DimensionSpoilageData::dimension),
                    Codec.doubleRange(0, Double.MAX_VALUE)
                            .fieldOf("spoilageSpeedMultiplier")
                            .forGetter(DimensionSpoilageData::spoilageSpeedMultiplier)
            ).apply(instance, DimensionSpoilageData::new)
    );
}