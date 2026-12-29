package dev.wisdomlag.experienceinfuser.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.wisdomlag.experienceinfuser.ExperienceInfuserMod;
import dev.wisdomlag.experienceinfuser.block.entity.ExperienceInfuserBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import static dev.wisdomlag.experienceinfuser.registry.BlockRegistry.EXPERIENCE_INFUSER;

public class BlockEntityTypeRegistry {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPE =
            DeferredRegister.create(ExperienceInfuserMod.ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<ExperienceInfuserBlockEntity>> EXPERIENCE_INFUSER_ENTITY = BLOCK_ENTITY_TYPE.register(
            ExperienceInfuserMod.identifier("experience_infuser"),
            () -> BlockEntityType.Builder.of(ExperienceInfuserBlockEntity::new, EXPERIENCE_INFUSER.get()).build(null)
    );

    public static void init() {
        BLOCK_ENTITY_TYPE.register();
    }
}
