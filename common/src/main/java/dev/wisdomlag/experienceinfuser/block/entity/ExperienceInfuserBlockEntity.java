package dev.wisdomlag.experienceinfuser.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import static dev.wisdomlag.experienceinfuser.registry.BlockEntityTypeRegistry.EXPERIENCE_INFUSER_ENTITY;

public class ExperienceInfuserBlockEntity extends BlockEntity implements MenuProvider, Nameable {
    private static final String CUSTOM_NAME_TAG = "CustomName";

    private @Nullable Component customName;

    public ExperienceInfuserBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(EXPERIENCE_INFUSER_ENTITY.get(), blockPos, blockState);
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (customName != null) {
            tag.putString(CUSTOM_NAME_TAG, Component.Serializer.toJson(customName));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        customName = tag.contains(CUSTOM_NAME_TAG, Tag.TAG_STRING)
                ? Component.Serializer.fromJson(tag.getString(CUSTOM_NAME_TAG))
                : null;
    }

    public void setCustomName(@Nullable Component customName) {
        this.customName = customName;
        setChanged();
    }

    @Override
    public @Nullable Component getCustomName() {
        return customName;
    }

    @Override
    public Component getName() {
        return customName != null ? customName : getBlockState().getBlock().getName();
    }

    @Override
    public Component getDisplayName() {
        return getName();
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
