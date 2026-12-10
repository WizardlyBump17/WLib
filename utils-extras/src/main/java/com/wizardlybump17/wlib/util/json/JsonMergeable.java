package com.wizardlybump17.wlib.util.json;

import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;

public interface JsonMergeable<T> {

    @NotNull T merge(@NotNull JsonObject merge);
}
