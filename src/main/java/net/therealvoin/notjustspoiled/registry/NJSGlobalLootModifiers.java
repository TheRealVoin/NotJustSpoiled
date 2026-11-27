package net.therealvoin.notjustspoiled.registry;

import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.therealvoin.notjustspoiled.NotJustSpoiled;
import net.therealvoin.notjustspoiled.data.loot.modifier.*;

public class NJSGlobalLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> GLOBAL_LOOT_MODIFIERS  = DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, NotJustSpoiled.MOD_ID);
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> SET_FOOD_STATUS = GLOBAL_LOOT_MODIFIERS.register("set_food_status", () -> SetFoodStatusLootModifier.CODEC);
}