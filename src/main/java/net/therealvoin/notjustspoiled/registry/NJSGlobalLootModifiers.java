package net.therealvoin.notjustspoiled.registry;

import com.mojang.serialization.Codec;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import net.therealvoin.notjustspoiled.NotJustSpoiled;
import net.therealvoin.notjustspoiled.data.loot.modifier.SetFreshOrStaleStatus;
import net.therealvoin.notjustspoiled.data.loot.modifier.SetFreshStatus;
import net.therealvoin.notjustspoiled.data.loot.modifier.SetRandomStatus;
import net.therealvoin.notjustspoiled.data.loot.modifier.SetSpoiledStatus;

public class NJSGlobalLootModifiers {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> GLOBAL_LOOT_MODIFIERS  = DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, NotJustSpoiled.MOD_ID);
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> SET_FRESH_STATUS = GLOBAL_LOOT_MODIFIERS.register("set_fresh_status", () -> SetFreshStatus.CODEC);
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> SET_FRESH_OR_STALE_STATUS = GLOBAL_LOOT_MODIFIERS.register("set_fresh_or_stale_status", () -> SetFreshOrStaleStatus.CODEC);
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> SET_SPOILED_STATUS = GLOBAL_LOOT_MODIFIERS.register("set_spoiled_status", () -> SetSpoiledStatus.CODEC);
    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> SET_RANDOM_STATUS = GLOBAL_LOOT_MODIFIERS.register("set_random_status", () -> SetRandomStatus.CODEC);
}