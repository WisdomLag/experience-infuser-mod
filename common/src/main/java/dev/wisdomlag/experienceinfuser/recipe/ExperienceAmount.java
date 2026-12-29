package dev.wisdomlag.experienceinfuser.recipe;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.GsonHelper;

import java.util.Set;

/**
 * Experience in either points or levels, written as { "points": n } or { "levels": n }.
 */
public record ExperienceAmount(Unit unit, int amount) {
    public static final ExperienceAmount NONE = new ExperienceAmount(Unit.POINTS, 0);

    public enum Unit {
        POINTS,
        LEVELS
    }

    public boolean isZero() {
        return amount == 0;
    }

    static ExperienceAmount fromJson(JsonObject recipe, String key) {
        if (!recipe.has(key)) {
            return NONE;
        }
        JsonObject json = GsonHelper.getAsJsonObject(recipe, key);
        RecipeJson.rejectUnknownKeys(json, key, Set.of("points", "levels"));
        if (json.has("points") == json.has("levels")) {
            throw new JsonSyntaxException(key + " must have either 'points' or 'levels'");
        }
        Unit unit = json.has("levels") ? Unit.LEVELS : Unit.POINTS;
        int amount = GsonHelper.getAsInt(json, unit == Unit.LEVELS ? "levels" : "points");
        if (amount < 0) {
            throw new JsonSyntaxException(key + " can't be negative");
        }
        return new ExperienceAmount(unit, amount);
    }

    static ExperienceAmount fromNetwork(FriendlyByteBuf buf) {
        return new ExperienceAmount(buf.readEnum(Unit.class), buf.readVarInt());
    }

    void toNetwork(FriendlyByteBuf buf) {
        buf.writeEnum(unit);
        buf.writeVarInt(amount);
    }
}
