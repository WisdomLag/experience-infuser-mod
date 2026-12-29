package dev.wisdomlag.experienceinfuser;

import dev.wisdomlag.experienceinfuser.registry.BlockRegistry;
import dev.wisdomlag.experienceinfuser.registry.BlockEntityTypeRegistry;
import dev.wisdomlag.experienceinfuser.registry.ItemRegistry;
import dev.wisdomlag.experienceinfuser.registry.RecipeRegistry;
import net.minecraft.resources.ResourceLocation;

public final class ExperienceInfuserMod {
    public static final String ID = "experience_infuser";

    public static void init() {
        BlockRegistry.init();
        ItemRegistry.init();
        BlockEntityTypeRegistry.init();
        RecipeRegistry.init();
    }

    public static ResourceLocation identifier(String path) {
        return new ResourceLocation(ID, path);
    }
}
