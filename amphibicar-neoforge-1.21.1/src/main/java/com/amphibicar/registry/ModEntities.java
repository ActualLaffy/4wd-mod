package com.amphibicar.registry;

import com.amphibicar.AmphibiCarMod;
import com.amphibicar.entity.AmphibiousCarEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, AmphibiCarMod.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<AmphibiousCarEntity>> AMPHIBIOUS_CAR =
            ENTITY_TYPES.register("amphibious_car", () ->
                    EntityType.Builder.<AmphibiousCarEntity>of(AmphibiousCarEntity::new, MobCategory.MISC)
                            .sized(1.85F, 1.35F)
                            .clientTrackingRange(10)
                            .updateInterval(3)
                            .build("amphibious_car"));

    private ModEntities() {}
}
