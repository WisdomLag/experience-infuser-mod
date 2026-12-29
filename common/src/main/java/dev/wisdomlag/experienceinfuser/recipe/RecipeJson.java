package dev.wisdomlag.experienceinfuser.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

/**
 * JSON helpers shared by the parts of an infusing recipe.
 */
final class RecipeJson {
    private RecipeJson() {
    }

    /**
     * Turns typos into errors instead of silently ignoring them.
     */
    static void rejectUnknownKeys(JsonObject json, String where, Set<String> allowed) {
        for (String key : json.keySet()) {
            if (!allowed.contains(key)) {
                throw new JsonSyntaxException("Unknown field '" + key + "' in " + where);
            }
        }
    }

    /**
     * Reads the optional "nbt" field, written as text in the same syntax as /give.
     */
    static @Nullable CompoundTag readNbt(JsonObject json) {
        if (!json.has("nbt")) {
            return null;
        }
        String nbt = GsonHelper.getAsString(json, "nbt");
        try {
            return TagParser.parseTag(nbt);
        } catch (CommandSyntaxException e) {
            throw new JsonSyntaxException("Invalid nbt '" + nbt + "': " + e.getMessage());
        }
    }

    /**
     * Reads { "item", "count", "nbt" }.
     */
    static ItemStack readStack(JsonObject json, String where) {
        rejectUnknownKeys(json, where, Set.of("item", "count", "nbt"));
        ItemStack stack = new ItemStack(ShapedRecipe.itemFromJson(json));
        int count = GsonHelper.getAsInt(json, "count", 1);
        if (count < 1 || count > stack.getMaxStackSize()) {
            throw new JsonSyntaxException("count in " + where + " must be from 1 to " + stack.getMaxStackSize());
        }
        stack.setCount(count);
        CompoundTag nbt = readNbt(json);
        if (nbt != null) {
            stack.setTag(nbt);
        }
        return stack;
    }
}
