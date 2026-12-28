package dev.wisdomlag.registry;

import dev.architectury.platform.Platform;
import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.architectury.utils.Env;
import dev.wisdomlag.ExperienceInfuserMod;
import dev.wisdomlag.block.entity.ExperienceInfuserBlockEntity;
import dev.wisdomlag.block.entity.ExperienceInfuserBlockEntityRenderer;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import static dev.wisdomlag.registry.BlockRegistry.EXPERIENCE_INFUSER;

public class EntityTypeRegistry {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPE =
            DeferredRegister.create(ExperienceInfuserMod.ID, Registries.BLOCK_ENTITY_TYPE);

    public static final RegistrySupplier<BlockEntityType<ExperienceInfuserBlockEntity>> EXPERIENCE_INFUSER_ENTITY = BLOCK_ENTITY_TYPE.register(
            ExperienceInfuserMod.identifier("experience_infuser"),
            () -> BlockEntityType.Builder.of(ExperienceInfuserBlockEntity::new, EXPERIENCE_INFUSER.get()).build(null)
    );

    public static void init() {
        BLOCK_ENTITY_TYPE.register();

        if (Platform.getEnvironment() == Env.CLIENT) {
            EXPERIENCE_INFUSER_ENTITY.listen(entity -> {
                BlockEntityRendererRegistry.register(entity, ExperienceInfuserBlockEntityRenderer::new);
            });
        }
    }
}
