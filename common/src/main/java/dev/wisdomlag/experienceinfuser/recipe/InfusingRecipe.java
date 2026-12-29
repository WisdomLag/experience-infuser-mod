package dev.wisdomlag.experienceinfuser.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.logging.LogUtils;
import dev.wisdomlag.experienceinfuser.registry.ItemRegistry;
import dev.wisdomlag.experienceinfuser.registry.RecipeRegistry;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Turns one or two inputs and experience into an item and/or experience.
 * The container must have the two input slots at indexes 0 and 1; their order doesn't matter.
 */
public class InfusingRecipe implements Recipe<Container> {
    public static final int INPUT_SLOTS = 2;

    // Most items first, then recipe id, so the choice is always the same
    private static final Comparator<InfusingRecipe> PRIORITY = Comparator
            .comparingInt(InfusingRecipe::getTotalCount).reversed()
            .thenComparing(InfusingRecipe::getId);

    private final ResourceLocation id;
    private final List<InfusingInput> inputs;
    private final ExperienceAmount experienceCost;
    private final ItemStack result;
    // Kept separately because new tool stacks always get "Damage: 0", which isn't set by the recipe
    private final @Nullable CompoundTag resultNbt;
    private final ExperienceAmount experienceReward;

    public InfusingRecipe(ResourceLocation id, List<InfusingInput> inputs, ExperienceAmount experienceCost,
                          ItemStack result, @Nullable CompoundTag resultNbt, ExperienceAmount experienceReward) {
        this.id = id;
        this.inputs = List.copyOf(inputs);
        this.experienceCost = experienceCost;
        this.result = result;
        this.resultNbt = resultNbt;
        this.experienceReward = experienceReward;
    }

    /**
     * Finds the recipe to use for the given inputs. Experience isn't checked here.
     */
    public static Optional<InfusingRecipe> find(Container container, Level level) {
        return level.getRecipeManager().getAllRecipesFor(RecipeRegistry.INFUSING_TYPE.get()).stream()
                .filter(recipe -> recipe.matches(container, level))
                .min(PRIORITY);
    }

    @Override
    public boolean matches(Container container, Level level) {
        return assignSlots(container) != null;
    }

    /**
     * @return the slot used by each input, or null if the container doesn't match
     */
    private int @Nullable [] assignSlots(Container container) {
        for (int first = 0; first < INPUT_SLOTS; first++) {
            int second = 1 - first;
            if (!inputs.get(0).matches(container.getItem(first))) {
                continue;
            }
            if (inputs.size() == 1) {
                if (container.getItem(second).isEmpty()) {
                    return new int[]{first};
                }
            } else if (inputs.get(1).matches(container.getItem(second))) {
                return new int[]{first, second};
            }
        }
        return null;
    }

    /**
     * @return the result item, or an empty stack for experience-only recipes
     */
    @Override
    public ItemStack assemble(Container container, RegistryAccess registryAccess) {
        ItemStack assembled = result.copy();
        int[] slots = assignSlots(container);
        if (slots == null || assembled.isEmpty()) {
            return assembled;
        }
        for (int i = 0; i < slots.length; i++) {
            CompoundTag source = container.getItem(slots[i]).getTag();
            if (inputs.get(i).copyNbt() && source != null) {
                copyNbt(source, assembled, resultNbt);
            }
        }
        return assembled;
    }

    /**
     * Data set by the recipe's result wins over the copied data.
     */
    private static void copyNbt(CompoundTag source, ItemStack target, @Nullable CompoundTag resultNbt) {
        CompoundTag merged = source.copy();
        if (!target.getItem().canBeDepleted()) {
            merged.remove(ItemStack.TAG_DAMAGE);
        }
        if (resultNbt != null) {
            merged.merge(resultNbt);
        }
        target.setTag(merged.isEmpty() ? null : merged);
        // The result may have less durability than the input
        if (target.isDamageableItem() && target.getDamageValue() >= target.getMaxDamage()) {
            target.setDamageValue(target.getMaxDamage() - 1);
        }
    }

    /**
     * Consumes or damages the inputs for one craft. Does nothing if the container doesn't match.
     * Returned items (e.g. empty buckets) go to the input's slot when there's room, like in vanilla crafting.
     *
     * @return returned items that didn't fit and must be given to the player
     */
    public List<ItemStack> useInputs(Container container) {
        List<ItemStack> leftovers = new ArrayList<>();
        int[] slots = assignSlots(container);
        if (slots == null) {
            return leftovers;
        }
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = container.getItem(slots[i]);
            ItemStack returned = inputs.get(i).use(stack);
            if (!returned.isEmpty()) {
                if (stack.isEmpty()) {
                    stack = returned.split(returned.getMaxStackSize());
                } else if (ItemStack.isSameItemSameTags(stack, returned)) {
                    int moved = Math.min(returned.getCount(), stack.getMaxStackSize() - stack.getCount());
                    stack.grow(moved);
                    returned.shrink(moved);
                }
                while (!returned.isEmpty()) {
                    leftovers.add(returned.split(returned.getMaxStackSize()));
                }
            }
            container.setItem(slots[i], stack.isEmpty() ? ItemStack.EMPTY : stack);
        }
        container.setChanged();
        return leftovers;
    }

    public List<InfusingInput> getInputs() {
        return inputs;
    }

    public ExperienceAmount getExperienceCost() {
        return experienceCost;
    }

    public ExperienceAmount getExperienceReward() {
        return experienceReward;
    }

    private int getTotalCount() {
        return inputs.stream().mapToInt(InfusingInput::count).sum();
    }

    @Override
    public ItemStack getResultItem(RegistryAccess registryAccess) {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> ingredients = NonNullList.create();
        inputs.forEach(input -> ingredients.add(input.ingredient()));
        return ingredients;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= inputs.size();
    }

    /**
     * Keeps these recipes out of the vanilla recipe book, which has no category for them.
     */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getToastSymbol() {
        return new ItemStack(ItemRegistry.EXPERIENCE_INFUSER_BLOCK_ITEM.get());
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeRegistry.INFUSING_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return RecipeRegistry.INFUSING_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<InfusingRecipe> {
        private static final Logger LOGGER = LogUtils.getLogger();
        private static final Set<String> FIELDS = Set.of(
                "type", "inputs", "experience_cost", "result", "experience_reward",
                "group", "category", "show_notification", "conditions");

        /**
         * Only a warning, because loaders and other mods may add their own top-level fields.
         */
        private static void warnUnknownFields(ResourceLocation id, JsonObject json) {
            for (String key : json.keySet()) {
                if (!FIELDS.contains(key) && !key.contains(":") && !key.startsWith("_")) {
                    LOGGER.warn("Unknown field '{}' in infusing recipe {}", key, id);
                }
            }
        }

        @Override
        public InfusingRecipe fromJson(ResourceLocation id, JsonObject json) {
            warnUnknownFields(id, json);
            JsonArray inputsJson = GsonHelper.getAsJsonArray(json, "inputs");
            if (inputsJson.isEmpty() || inputsJson.size() > INPUT_SLOTS) {
                throw new JsonSyntaxException("'inputs' must have 1 or 2 entries");
            }
            List<InfusingInput> inputs = new ArrayList<>();
            for (JsonElement element : inputsJson) {
                inputs.add(InfusingInput.fromJson(GsonHelper.convertToJsonObject(element, "input")));
            }

            ItemStack result = ItemStack.EMPTY;
            CompoundTag resultNbt = null;
            if (json.has("result")) {
                JsonObject resultJson = GsonHelper.getAsJsonObject(json, "result");
                result = RecipeJson.readStack(resultJson, "result");
                resultNbt = RecipeJson.readNbt(resultJson);
            }
            ExperienceAmount reward = ExperienceAmount.fromJson(json, "experience_reward");
            if (result.isEmpty() && reward.isZero()) {
                throw new JsonSyntaxException("Recipe needs a 'result' or an 'experience_reward'");
            }

            long copyNbtInputs = inputs.stream().filter(InfusingInput::copyNbt).count();
            if (copyNbtInputs > 1) {
                throw new JsonSyntaxException("'copy_nbt' is only allowed on one input");
            }
            if (copyNbtInputs > 0 && result.isEmpty()) {
                throw new JsonSyntaxException("'copy_nbt' needs a 'result'");
            }
            return new InfusingRecipe(id, inputs, ExperienceAmount.fromJson(json, "experience_cost"),
                    result, resultNbt, reward);
        }

        @Override
        public InfusingRecipe fromNetwork(ResourceLocation id, FriendlyByteBuf buf) {
            return new InfusingRecipe(id,
                    buf.readList(InfusingInput::fromNetwork),
                    ExperienceAmount.fromNetwork(buf),
                    buf.readItem(),
                    buf.readNbt(),
                    ExperienceAmount.fromNetwork(buf));
        }

        @Override
        public void toNetwork(FriendlyByteBuf buf, InfusingRecipe recipe) {
            buf.writeCollection(recipe.inputs, (buffer, input) -> input.toNetwork(buffer));
            recipe.experienceCost.toNetwork(buf);
            buf.writeItem(recipe.result);
            buf.writeNbt(recipe.resultNbt);
            recipe.experienceReward.toNetwork(buf);
        }
    }
}
