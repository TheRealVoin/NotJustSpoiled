package net.therealvoin.notjustspoiled.data.loot.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.therealvoin.notjustspoiled.foodspoilage.FoodCategory;
import net.therealvoin.notjustspoiled.foodspoilage.FoodEnvironment;
import net.therealvoin.notjustspoiled.foodspoilage.FoodSpoilage;
import net.therealvoin.notjustspoiled.foodspoilage.FoodStatus;
import org.jetbrains.annotations.NotNull;

import java.util.EnumMap;
import java.util.Map;

public class SetFoodStatusLootModifier extends LootModifier {
    public static final Codec<SetFoodStatusLootModifier> CODEC = RecordCodecBuilder.create(
            instance -> codecStart(instance).and(
                    Codec.unboundedMap(FoodStatus.CODEC, Codec.intRange(1, Integer.MAX_VALUE))
                            .comapFlatMap(
                                    map -> map.isEmpty() ? DataResult.error(() -> "Weights cannot be empty") : DataResult.success(map),
                                    map -> map
                                    )
                            .fieldOf("weights")
                            .forGetter(modifier -> modifier.weights)
            ).apply(instance, SetFoodStatusLootModifier::new)
    );

    private final EnumMap<FoodStatus, Integer> weights;
    private final int totalWeights;

    protected SetFoodStatusLootModifier(LootItemCondition[] conditionsIn, Map<FoodStatus, Integer> weights) {
        super(conditionsIn);
        this.weights = new EnumMap<>(weights);
        this.totalWeights = this.weights.values().stream().mapToInt(Integer::intValue).sum();
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        for (ItemStack itemStack : generatedLoot) {
            FoodSpoilage foodSpoilage = FoodSpoilage.of(itemStack);

            if (foodSpoilage != null) {
                foodSpoilage.setEnvironment(FoodEnvironment.STORAGE);
                foodSpoilage.setFoodLifetime(this.getRandomFoodLifetime(FoodCategory.of(itemStack), context.getRandom(), context.getLevel().registryAccess()));
                foodSpoilage.setLastUpdateTime(context.getLevel().getGameTime());
            }
        }

        return generatedLoot;
    }

    private double getRandomFoodLifetime(FoodCategory foodCategory, RandomSource random, RegistryAccess registryAccess) {
        FoodStatus foodStatus = this.getRandomFoodStatus(random);
        int spoilageTime = foodCategory.getSpoilageTime(registryAccess);

        if (foodStatus == FoodStatus.SPOILED) {
            return spoilageTime;
        }

        return random.nextInt(
                (int) foodStatus.getStart(spoilageTime),
                (int) foodStatus.getEnd(spoilageTime)
        );
    }

    private FoodStatus getRandomFoodStatus(RandomSource random) {
        int randomInt = random.nextInt(this.totalWeights);
        int accumulated = 0;

        for (Map.Entry<FoodStatus, Integer> entry : this.weights.entrySet()) {
            accumulated += entry.getValue();
            if (randomInt < accumulated) {
                return entry.getKey();
            }
        }

        return null;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }
}