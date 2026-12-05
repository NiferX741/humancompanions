package com.github.justinwon777.humancompanions.core;

import com.github.justinwon777.humancompanions.HumanCompanions;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ItemInit {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, HumanCompanions.MOD_ID);

    public static final RegistryObject<Item> ARBALIST_SPAWN_EGG = spawnEgg("arbalist_spawn_egg", EntityInit.Arbalist);
    public static final RegistryObject<Item> ARCHER_SPAWN_EGG = spawnEgg("archer_spawn_egg", EntityInit.Archer);
    public static final RegistryObject<Item> AXEGUARD_SPAWN_EGG = spawnEgg("axeguard_spawn_egg", EntityInit.Axeguard);
    public static final RegistryObject<Item> KNIGHT_SPAWN_EGG = spawnEgg("knight_spawn_egg", EntityInit.Knight);
    public static final RegistryObject<Item> SPIKEMAN_SPAWN_EGG = spawnEgg("spikeman_spawn_egg", EntityInit.Spikeman);

    private ItemInit() {
    }

    private static RegistryObject<Item> spawnEgg(String name, RegistryObject<? extends net.minecraft.world.entity.EntityType<?>> type) {
        return ITEMS.register(name, () -> new SpawnEggItem(new Item.Properties()
                .setId(ITEMS.key(name))
                .spawnEgg(type.get())));
    }
}
