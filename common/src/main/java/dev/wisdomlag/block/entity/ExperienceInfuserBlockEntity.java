package dev.wisdomlag.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import static dev.wisdomlag.registry.EntityTypeRegistry.EXPERIENCE_INFUSER_ENTITY;

public class ExperienceInfuserBlockEntity extends BlockEntity implements MenuProvider {
    public ExperienceInfuserBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(EXPERIENCE_INFUSER_ENTITY.get(), blockPos, blockState);
    }

    @Override
    public Component getDisplayName() {
        return null;
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int i, Inventory inventory, Player player) {
        return null;
    }

    public AABB getRenderBoundingBox() {
        // Forge/NeoForge only (overrides IForgeBlockEntity#getRenderBoundingBox). Unused on Fabric.
        // No @Override: common module can't see that interface
        // Box covers the block and the orb above it; without it the orb is culled, when the block itself is off-screen.
        return new AABB(getBlockPos()).expandTowards(0.0, 1.0, 0.0);
    }
}
