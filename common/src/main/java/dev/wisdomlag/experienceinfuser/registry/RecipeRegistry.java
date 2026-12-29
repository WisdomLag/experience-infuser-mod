package dev.wisdomlag.experienceinfuser.registry;

import dev.architectury.registry.registries.DeferredRegister;
import dev.architectury.registry.registries.RegistrySupplier;
import dev.wisdomlag.experienceinfuser.ExperienceInfuserMod;
import dev.wisdomlag.experienceinfuser.recipe.InfusingRecipe;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public class RecipeRegistry {
    public static final DeferredRegister<RecipeType<?>> RECIPE_TYPES =
            DeferredRegister.create(ExperienceInfuserMod.ID, Registries.RECIPE_TYPE);
    public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS =
            DeferredRegister.create(ExperienceInfuserMod.ID, Registries.RECIPE_SERIALIZER);

    public static final RegistrySupplier<RecipeType<InfusingRecipe>> INFUSING_TYPE = RECIPE_TYPES.register(
            ExperienceInfuserMod.identifier("infusing"),
            () -> new RecipeType<>() {
                @Override
                public String toString() {
                    return ExperienceInfuserMod.identifier("infusing").toString();
                }
            }
    );

    public static final RegistrySupplier<RecipeSerializer<InfusingRecipe>> INFUSING_SERIALIZER = RECIPE_SERIALIZERS.register(
            ExperienceInfuserMod.identifier("infusing"),
            InfusingRecipe.Serializer::new
    );

    public static void init() {
        RECIPE_TYPES.register();
        RECIPE_SERIALIZERS.register();
    }
}
