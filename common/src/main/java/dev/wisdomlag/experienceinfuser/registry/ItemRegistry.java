package dev.wisdomlag.experienceinfuser.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.wisdomlag.experienceinfuser.ExperienceInfuserMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

import static dev.wisdomlag.experienceinfuser.registry.BlockRegistry.EXPERIENCE_INFUSER;

public class ItemRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ExperienceInfuserMod.ID, Registries.ITEM);

    public static final RegistrySupplier<Item> EXPERIENCE_INFUSER_BLOCK_ITEM = ITEMS.register(
            ExperienceInfuserMod.identifier("experience_infuser"),
            () -> {
                return new BlockItem(EXPERIENCE_INFUSER.get(),
                        new Item.Properties().arch$tab(CreativeModeTabs.FUNCTIONAL_BLOCKS));
            }
    );

    public static void init() {
        ITEMS.register();
    }
}
