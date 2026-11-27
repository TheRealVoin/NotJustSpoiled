package net.therealvoin.notjustspoiled.event;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.brewing.BrewingRecipeRegistry;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DataPackRegistryEvent;
import net.therealvoin.notjustspoiled.NotJustSpoiled;
import net.therealvoin.notjustspoiled.data.dimensionspoilage.DimensionSpoilageData;
import net.therealvoin.notjustspoiled.data.foodcategory.FoodCategoryData;
import net.therealvoin.notjustspoiled.data.foodstatus.FoodStatusData;
import net.therealvoin.notjustspoiled.data.recipe.SpoiledFoodBrewingRecipe;
import net.therealvoin.notjustspoiled.foodspoilage.*;
import net.therealvoin.notjustspoiled.config.NJSServerConfig;
import net.therealvoin.notjustspoiled.registry.NJSDatapackRegistries;

import java.nio.file.Path;

public class NJSCommonEvents {
    @Mod.EventBusSubscriber(modid = NotJustSpoiled.MOD_ID)
    public static class ForgeBus {
        @SubscribeEvent
        public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
            if (!(event.getLevel() instanceof ServerLevel serverLevel)) {
                return;
            }

            if (!(event.getEntity() instanceof ItemEntity itemEntity)) {
                return;
            }

            ItemStack itemEntityStack = itemEntity.getItem();
            BlockFoodSpoilage data = BlockFoodSpoilage.get(serverLevel);
            BlockPos blockPos = itemEntity.blockPosition();
            ItemStack itemStack = data.getLastItemStackAt(blockPos);

            if (!itemStack.isEmpty()) {
                FoodSpoilageManager.copySpoilage(itemStack, itemEntityStack, serverLevel);

                if (serverLevel.getBlockState(blockPos).getBlock() == Blocks.AIR) {
                    data.removeItemStackAt(blockPos, itemStack);
                }
            }

            FoodSpoilageManager.changeEnvironmentAndUpdate(itemEntityStack, FoodEnvironment.OPEN_AIR, serverLevel);
        }

        @SubscribeEvent
        public static void onEntityChangedDimension(EntityTravelToDimensionEvent event) {
            Entity entity = event.getEntity();
            Level oldLevel = entity.level();

            if (entity instanceof ItemEntity itemEntity) {
                FoodSpoilageManager.updateFoodLifetime(itemEntity.getItem(), oldLevel);
            }

            if (entity instanceof Player player) {
                Inventory inventory = player.getInventory();
                for (int i = 0; i < inventory.getContainerSize(); i++) {
                    FoodSpoilageManager.updateFoodLifetime(inventory.getItem(i), oldLevel);
                }
            }
        }
    }

    @Mod.EventBusSubscriber(modid = NotJustSpoiled.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void registerDatapacks(DataPackRegistryEvent.NewRegistry event) {
            event.dataPackRegistry(
                    NJSDatapackRegistries.FOOD_STATUS_DATA_KEY,
                    FoodStatusData.CODEC,
                    FoodStatusData.CODEC
            );

            event.dataPackRegistry(
                    NJSDatapackRegistries.FOOD_CATEGORY_DATA_KEY,
                    FoodCategoryData.CODEC,
                    FoodCategoryData.CODEC
            );

            event.dataPackRegistry(
                    NJSDatapackRegistries.DIMENSION_SPOILAGE_DATA_KEY,
                    DimensionSpoilageData.CODEC,
                    DimensionSpoilageData.CODEC
            );
        }

        @SubscribeEvent
        public static void registerBrewingRecipe(FMLCommonSetupEvent event) {
            event.enqueueWork(() -> BrewingRecipeRegistry.addRecipe(new SpoiledFoodBrewingRecipe()));
        }

        // Config events
        @SubscribeEvent
        public static void onConfigLoad(ModConfigEvent.Loading event) {
            validateChances(event);
        }

        @SubscribeEvent
        public static void onConfigReload(ModConfigEvent.Reloading event) {
            validateChances(event);
        }

        // Datapack event
        @SubscribeEvent
        public static void addCustomDatapack(AddPackFindersEvent event) {
            if (event.getPackType() != PackType.SERVER_DATA) {
                return;
            }

            Path path = ModList.get().getModFileById(NotJustSpoiled.MOD_ID).getFile().findResource("datapack");
            Pack.ResourcesSupplier supplier = id -> new PathPackResources(NotJustSpoiled.MOD_ID, path, true);
            Pack.Info info = new Pack.Info(Component.translatable("datapack.notjustspoiled.description", NotJustSpoiled.MOD_NAME), 15, 15, FeatureFlagSet.of(), true);

            Pack pack =  Pack.create(
                    NotJustSpoiled.MOD_ID,
                    Component.literal(NotJustSpoiled.MOD_NAME),
                    true,
                    supplier,
                    info,
                    PackType.SERVER_DATA,
                    Pack.Position.TOP,
                    true,
                    PackSource.BUILT_IN
            );

            event.addRepositorySource(source -> source.accept(pack));
        }

        private static void validateChances(ModConfigEvent event) {
            if (event.getConfig().getSpec() != NJSServerConfig.CONFIG) {
                return;
            }

            NJSServerConfig.bakeConfig();

            double fresh = NJSServerConfig.RANDOM$CHANCE_TO_APPEAR_FRESH_FOOD_IN_STORAGE.get();
            double stale = NJSServerConfig.RANDOM$CHANCE_TO_APPEAR_STALE_FOOD_IN_STORAGE.get();
            double halfSpoiled = NJSServerConfig.RANDOM$CHANCE_TO_APPEAR_HALF_SPOILED_FOOD_IN_STORAGE.get();
            double spoiled = NJSServerConfig.RANDOM$CHANCE_TO_APPEAR_SPOILED_FOOD_IN_STORAGE.get();
            double remaining = 1.0;

            fresh = Math.min(fresh, remaining);
            remaining -= fresh;
            stale = Math.min(stale, remaining);
            remaining -= stale;
            halfSpoiled = Math.min(halfSpoiled, remaining);
            remaining -= halfSpoiled;
            spoiled = Math.min(spoiled, remaining);
            remaining -= spoiled;

            if (remaining > 0) {
                fresh += remaining;
            }

            NJSServerConfig.RANDOM$CHANCE_TO_APPEAR_FRESH_FOOD_IN_STORAGE.set(fresh);
            NJSServerConfig.RANDOM$CHANCE_TO_APPEAR_STALE_FOOD_IN_STORAGE.set(stale);
            NJSServerConfig.RANDOM$CHANCE_TO_APPEAR_HALF_SPOILED_FOOD_IN_STORAGE.set(halfSpoiled);
            NJSServerConfig.RANDOM$CHANCE_TO_APPEAR_SPOILED_FOOD_IN_STORAGE.set(spoiled);


            fresh = NJSServerConfig.FRESH_OR_STALE$CHANCE_TO_APPEAR_FRESH_FOOD_IN_STORAGE.get();
            stale = NJSServerConfig.FRESH_OR_STALE$CHANCE_TO_APPEAR_STALE_FOOD_IN_STORAGE.get();
            remaining = 1.0;

            fresh = Math.min(fresh, remaining);
            remaining -= fresh;
            stale = Math.min(stale, remaining);
            remaining -= stale;

            if (remaining > 0) {
                fresh += remaining;
            }

            NJSServerConfig.FRESH_OR_STALE$CHANCE_TO_APPEAR_FRESH_FOOD_IN_STORAGE.set(fresh);
            NJSServerConfig.FRESH_OR_STALE$CHANCE_TO_APPEAR_STALE_FOOD_IN_STORAGE.set(stale);
        }
    }
}