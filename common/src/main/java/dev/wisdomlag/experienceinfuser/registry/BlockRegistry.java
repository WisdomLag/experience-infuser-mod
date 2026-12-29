package dev.wisdomlag.experienceinfuser.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.wisdomlag.experienceinfuser.ExperienceInfuserMod;
import dev.wisdomlag.experienceinfuser.block.ExperienceInfuserBlock;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockRegistry {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ExperienceInfuserMod.ID, Registries.BLOCK);

    public static final RegistrySupplier<Block> EXPERIENCE_INFUSER = BLOCKS.register(
            ExperienceInfuserMod.identifier("experience_infuser"),
            () -> new ExperienceInfuserBlock(BlockBehaviour.Properties.copy(Blocks.ENCHANTING_TABLE)
                    .lightLevel(state -> 10)));

    public static void init() {
        BLOCKS.register();
    }
}