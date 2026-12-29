package dev.wisdomlag.experienceinfuser.recipe;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import dev.architectury.hooks.item.ItemStackHooks;
import net.minecraft.ResourceLocationException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.Set;

/**
 * One input of an infusing recipe.
 *
 * @param damage    durability lost per craft, only used by {@link Action#DAMAGE}
 * @param nbt       data the item must contain (it may contain more), or null
 * @param remainder what is returned after consuming: null for the item's own remainder, empty for nothing
 * @param copyNbt   whether the result receives this item's data
 */
public record InfusingInput(
        Ingredient ingredient,
        int count,
        Action action,
        int damage,
        @Nullable CompoundTag nbt,
        @Nullable ItemStack remainder,
        boolean copyNbt) {

    private static final Set<String> FIELDS =
            Set.of("ingredient", "count", "action", "damage", "nbt", "remainder", "copy_nbt");

    public enum Action {
        CONSUME,
        DAMAGE,
        KEEP;

        static Action byName(String name) {
            for (Action action : values()) {
                if (action.name().toLowerCase(Locale.ROOT).equals(name)) {
                    return action;
                }
            }
            throw new JsonSyntaxException("Unknown action '" + name + "', expected 'consume', 'damage' or 'keep'");
        }
    }

    public boolean matches(ItemStack stack) {
        return stack.getCount() >= count
                && ingredient.test(stack)
                && (nbt == null || NbtUtils.compareNbt(nbt, stack.getTag(), true))
                && (action != Action.DAMAGE || canTakeDamage(stack));
    }

    /**
     * The tool must survive the craft. Unbreakable tools are accepted and lose nothing.
     */
    private boolean canTakeDamage(ItemStack stack) {
        if (!stack.getItem().canBeDepleted()) {
            return false;
        }
        return !stack.isDamageableItem() || stack.getMaxDamage() - stack.getDamageValue() > damage;
    }

    /**
     * Applies the action to a matching stack, modifying it.
     *
     * @return what the player gets back; the count may exceed the stack size
     */
    ItemStack use(ItemStack stack) {
        switch (action) {
            case CONSUME -> {
                ItemStack returned = getRemainder(stack);
                stack.shrink(count);
                return returned;
            }
            case DAMAGE -> {
                // Exact amount on purpose: Unbreaking is ignored
                if (stack.isDamageableItem()) {
                    stack.setDamageValue(stack.getDamageValue() + damage);
                }
            }
            case KEEP -> {
            }
        }
        return ItemStack.EMPTY;
    }

    private ItemStack getRemainder(ItemStack stack) {
        if (remainder != null) {
            return remainder.copy();
        }
        if (!ItemStackHooks.hasCraftingRemainingItem(stack)) {
            return ItemStack.EMPTY;
        }
        ItemStack returned = ItemStackHooks.getCraftingRemainingItem(stack).copy();
        returned.setCount(returned.getCount() * count);
        return returned;
    }

    static InfusingInput fromJson(JsonObject json) {
        RecipeJson.rejectUnknownKeys(json, "input", FIELDS);

        JsonElement ingredientJson = json.get("ingredient");
        if (ingredientJson == null) {
            throw new JsonSyntaxException("Input is missing 'ingredient'");
        }
        Ingredient ingredient;
        try {
            ingredient = Ingredient.fromJson(ingredientJson, false);
        } catch (ResourceLocationException e) {
            // Not handled by the recipe manager, it would abort the whole datapack reload
            throw new JsonSyntaxException("Invalid ingredient: " + e.getMessage());
        }

        Action action = Action.byName(GsonHelper.getAsString(json, "action", "consume"));
        int count = GsonHelper.getAsInt(json, "count", 1);
        if (count < 1 || count > 64) {
            throw new JsonSyntaxException("Input count must be from 1 to the item's stack size");
        }
        if (action == Action.DAMAGE && count != 1) {
            throw new JsonSyntaxException("Input count must be 1 with action 'damage'");
        }
        if (json.has("damage") && action != Action.DAMAGE) {
            throw new JsonSyntaxException("'damage' is only allowed with action 'damage'");
        }
        int damage = GsonHelper.getAsInt(json, "damage", 1);
        if (damage < 1) {
            throw new JsonSyntaxException("'damage' must be at least 1");
        }
        validateItems(ingredientJson, count, action, damage);

        if (json.has("remainder") && action != Action.CONSUME) {
            throw new JsonSyntaxException("'remainder' is only allowed with action 'consume'");
        }
        return new InfusingInput(ingredient, count, action, action == Action.DAMAGE ? damage : 0,
                RecipeJson.readNbt(json), readRemainder(json), GsonHelper.getAsBoolean(json, "copy_nbt", false));
    }

    /**
     * Checks items named directly. Tags aren't loaded yet at this point, so they're only checked when matching.
     */
    private static void validateItems(JsonElement ingredient, int count, Action action, int damage) {
        if (ingredient instanceof JsonArray array) {
            array.forEach(element -> validateItems(element, count, action, damage));
            return;
        }
        if (!(ingredient instanceof JsonObject json)
                || !json.has("item") || json.has("type") || json.has("fabric:type")) {
            return;
        }
        Item item = ShapedRecipe.itemFromJson(json);
        if (count > item.getMaxStackSize()) {
            throw new JsonSyntaxException("Input count " + count + " is more than the stack size of " + item);
        }
        if (action == Action.DAMAGE && item.getMaxDamage() <= damage) {
            throw new JsonSyntaxException(item.canBeDepleted()
                    ? "'damage' must be less than the durability of " + item
                    : "Action 'damage' needs an item with durability, but " + item + " has none");
        }
    }

    private static @Nullable ItemStack readRemainder(JsonObject json) {
        if (!json.has("remainder")) {
            return null;
        }
        if (json.get("remainder").isJsonObject()) {
            return RecipeJson.readStack(json.getAsJsonObject("remainder"), "remainder");
        }
        if ("none".equals(GsonHelper.getAsString(json, "remainder"))) {
            return ItemStack.EMPTY;
        }
        throw new JsonSyntaxException("'remainder' must be \"none\" or an object with 'item'");
    }

    static InfusingInput fromNetwork(FriendlyByteBuf buf) {
        return new InfusingInput(
                Ingredient.fromNetwork(buf),
                buf.readVarInt(),
                buf.readEnum(Action.class),
                buf.readVarInt(),
                buf.readNbt(),
                buf.readBoolean() ? buf.readItem() : null,
                buf.readBoolean());
    }

    void toNetwork(FriendlyByteBuf buf) {
        ingredient.toNetwork(buf);
        buf.writeVarInt(count);
        buf.writeEnum(action);
        buf.writeVarInt(damage);
        buf.writeNbt(nbt);
        buf.writeBoolean(remainder != null);
        if (remainder != null) {
            buf.writeItem(remainder);
        }
        buf.writeBoolean(copyNbt);
    }
}
