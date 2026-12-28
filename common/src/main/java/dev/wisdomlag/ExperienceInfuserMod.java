package dev.wisdomlag;

import dev.wisdomlag.registry.BlockRegistry;
import dev.wisdomlag.registry.EntityTypeRegistry;
import dev.wisdomlag.registry.ItemRegistry;
import net.minecraft.resources.ResourceLocation;

public final class ExperienceInfuserMod {
    public static final String ID = "experience_infuser";

    public static void init() {
        BlockRegistry.init();
        ItemRegistry.init();
        EntityTypeRegistry.init();
    }

    public static ResourceLocation identifier(String path) {
        return new ResourceLocation(ID, path);
    }
}
