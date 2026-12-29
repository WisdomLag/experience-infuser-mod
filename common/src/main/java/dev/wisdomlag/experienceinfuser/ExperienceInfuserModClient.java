package dev.wisdomlag.experienceinfuser;

import dev.architectury.registry.client.rendering.BlockEntityRendererRegistry;
import dev.wisdomlag.experienceinfuser.block.entity.ExperienceInfuserBlockEntityRenderer;
import dev.wisdomlag.experienceinfuser.registry.BlockEntityTypeRegistry;

/**
 * Client-only setup. Must never be called on a dedicated server.
 */
public final class ExperienceInfuserModClient {
    public static void init() {
        BlockEntityTypeRegistry.EXPERIENCE_INFUSER_ENTITY.listen(type ->
                BlockEntityRendererRegistry.register(type, ExperienceInfuserBlockEntityRenderer::new));
    }
}
