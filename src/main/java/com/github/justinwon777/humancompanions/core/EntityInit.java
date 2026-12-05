package com.github.justinwon777.humancompanions.core;

import com.github.justinwon777.humancompanions.HumanCompanions;
import com.github.justinwon777.humancompanions.entity.Arbalist;
import com.github.justinwon777.humancompanions.entity.Archer;
import com.github.justinwon777.humancompanions.entity.Axeguard;
import com.github.justinwon777.humancompanions.entity.Knight;
import com.github.justinwon777.humancompanions.entity.Spikeman;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class EntityInit {
    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, HumanCompanions.MOD_ID);

    public static final RegistryObject<EntityType<Knight>> Knight = ENTITIES.register("knight",
            () -> build("knight", Knight::new));
    public static final RegistryObject<EntityType<Archer>> Archer = ENTITIES.register("archer",
            () -> build("archer", Archer::new));
    public static final RegistryObject<EntityType<Arbalist>> Arbalist = ENTITIES.register("arbalist",
            () -> build("arbalist", Arbalist::new));
    public static final RegistryObject<EntityType<Axeguard>> Axeguard = ENTITIES.register("axeguard",
            () -> build("axeguard", Axeguard::new));
    public static final RegistryObject<EntityType<Spikeman>> Spikeman = ENTITIES.register("spikeman",
            () -> build("spikeman", Spikeman::new));

    private EntityInit() {
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> build(String name, EntityType.EntityFactory<T> factory) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, HumanCompanions.id(name));
        return EntityType.Builder.of(factory, MobCategory.CREATURE)
                .sized(0.6F, 1.8F)
                .eyeHeight(1.62F)
                .clientTrackingRange(10)
                .build(key);
    }
}
