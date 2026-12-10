package com.wizardlybump17.wlib.util.json;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.LinkedHashMap;
import java.util.Map;

public final class JsonObjectBuilder {

    private final @NotNull Map<String, JsonElement> elements = new LinkedHashMap<>();

    public @NotNull JsonObjectBuilder add(@NotNull String key, @Nullable JsonElement value) {
        elements.put(key, value == null ? JsonNull.INSTANCE : value);
        return this;
    }

    public @NotNull JsonObjectBuilder addProperty(@NotNull String key, @Nullable Number number) {
        elements.put(key, number == null ? JsonNull.INSTANCE : new JsonPrimitive(number));
        return this;
    }

    public @NotNull JsonObjectBuilder addProperty(@NotNull String key, @Nullable String string) {
        elements.put(key, string == null ? JsonNull.INSTANCE : new JsonPrimitive(string));
        return this;
    }

    public @NotNull JsonObjectBuilder addProperty(@NotNull String key, @Nullable Boolean value) {
        elements.put(key, value == null ? JsonNull.INSTANCE : new JsonPrimitive(value));
        return this;
    }

    public @NotNull JsonObjectBuilder addProperty(@NotNull String key, @Nullable Character value) {
        elements.put(key, value == null ? JsonNull.INSTANCE : new JsonPrimitive(value));
        return this;
    }

    public @NotNull JsonObjectBuilder remove(@NotNull String key) {
        elements.remove(key);
        return this;
    }

    public @NotNull JsonObject build() {
        JsonObject object = new JsonObject();
        elements.forEach(object::add);
        return object;
    }
}
