package com.wizardlybump17.wlib.util.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonPrimitive;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class JsonArrayBuilder {

    private final @NotNull List<JsonElement> elements = new ArrayList<>();

    public @NotNull JsonArrayBuilder add(@Nullable Boolean value) {
        elements.add(value == null ? JsonNull.INSTANCE : new JsonPrimitive(value));
        return this;
    }

    public @NotNull JsonArrayBuilder add(@Nullable Number value) {
        elements.add(value == null ? JsonNull.INSTANCE : new JsonPrimitive(value));
        return this;
    }

    public @NotNull JsonArrayBuilder add(@Nullable Character value) {
        elements.add(value == null ? JsonNull.INSTANCE : new JsonPrimitive(value));
        return this;
    }

    public @NotNull JsonArrayBuilder add(@Nullable String value) {
        elements.add(value == null ? JsonNull.INSTANCE : new JsonPrimitive(value));
        return this;
    }

    public @NotNull JsonArrayBuilder add(@Nullable JsonElement value) {
        elements.add(value);
        return this;
    }

    public @NotNull JsonArray build() {
        JsonArray array = new JsonArray();
        elements.forEach(array::add);
        return array;
    }
}
