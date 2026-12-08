package com.wizardlybump17.wlib.util.json;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.wizardlybump17.wlib.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.*;

public final class JsonUtil {

    private JsonUtil() {
    }

    /**
     * <p>
     * Finished the current JSON string.
     * </p>
     * <table>
     *     <tr>
     *         <th>Input</th>
     *         <th>Output</th>
     *     </tr>
     *     <tr>
     *         <td>{</th>
     *         <td>{}</td>
     *     </tr>
     *     <tr>
     *         <td>{"</td>
     *         <td>{""=""}</td>
     *     </tr>
     *     <tr>
     *         <td>{"k</td>
     *         <td>{"k"=""}</td>
     *     </tr>
     *     <tr>
     *         <td>{"key"=</td>
     *         <td>{"key"=""}</td>
     *     </tr>
     *     <tr>
     *         <td>{"key"="value</td>
     *         <td>{"key"="value"}</td>
     *     </tr>
     *     <tr>
     *         <td>{"key0"="value0","key1"={</td>
     *         <td>{"key0"="value0","key1"={}}</td>
     *     </tr>
     *     <tr>
     *         <td>{"key"=[</td>
     *         <td>{"key"=[]}</td>
     *     </tr>
     *     <tr>
     *         <td>[</td>
     *         <td>[]</td>
     *     </tr>
     *     <tr>
     *         <td>["</td>
     *         <td>[""]</td>
     *     </tr>
     *     <tr>
     *         <td>["k</td>
     *         <td>["k"]</td>
     *     </tr>
     *     <tr>
     *         <td>{"key"</td>
     *         <td>{"key"=""}</td>
     *     </tr>
     *     <tr>
     *         <td>{"a"="b",</td>
     *         <td>{"a"="b"}</td>
     *     </tr>
     *     <tr>
     *         <td>[1,</td>
     *         <td>[1]</td>
     *     </tr>
     *     <tr>
     *         <td>{"a"={"b"=[</td>
     *         <td>{"a"={"b"=[]}}</td>
     *     </tr>
     * </table>
     *
     * @param input the incomplete JSON string
     * @return the finished JSON string
     * @throws IllegalArgumentException if the input is not a valid JSON (example: "}")
     */
    public static @NotNull String fixJson(@NotNull String input) throws IllegalArgumentException {
        StringBuilder output = new StringBuilder();
        Deque<Frame> stack = new ArrayDeque<>();

        int index = 0;
        while (index < input.length()) {
            char c = input.charAt(index);
            Frame frame = stack.peekLast();

            if (Character.isWhitespace(c)) {
                output.append(c);
                index++;
            } else if (c == '{' || c == '[') {
                if (frame != null && frame.isValuePosition())
                    frame.markValueRead();

                stack.addLast(new Frame(c == '{'));
                output.append(c);
                index++;
            } else if (c == '"') {
                index = appendString(output, input, index);

                if (frame != null) {
                    if (frame.isKeyPosition())
                        frame.state = Frame.KEY_READ;
                    else if (frame.isValuePosition())
                        frame.markValueRead();
                }
            } else if (c == '=' || c == ':') {
                output.append(c);

                if (frame != null && frame.isKeyRead())
                    frame.state = Frame.SEP_READ;
                else
                    throw new IllegalArgumentException("Unexpected separator");
                index++;
            } else if (c == ',') {
                if (frame != null) {
                    if (frame.object) {
                        if (frame.state == Frame.KEY_READ)
                            output.append("=\"\"");
                        else if (frame.state == Frame.SEP_READ)
                            output.append("\"\"");

                        frame.state = Frame.EXPECT_KEY;
                    } else {
                        frame.state = Frame.EXPECT_VALUE;
                    }
                }

                output.append(c);
                index++;
            } else if (c == '}' || c == ']') {
                index++;

                if (frame == null)
                    throw new IllegalArgumentException("Unexpected " + (c == '}' ? "object" : "array") + " end");

                closeFrame(output, frame);
                stack.pollLast();

                Frame parent = stack.peekLast();
                if (parent != null)
                    parent.markValueRead();
            } else {
                int tokenEnd = readToken(input, index);
                if (tokenEnd == index) {
                    output.append(c);
                    index++;
                    continue;
                }

                output.append(input, index, tokenEnd);

                if (frame != null) {
                    if (frame.isKeyPosition())
                        frame.state = Frame.KEY_READ;
                    else if (frame.isValuePosition())
                        frame.markValueRead();
                }

                index = tokenEnd;
            }
        }

        while (!stack.isEmpty())
            closeFrame(output, stack.pollLast());

        return output.toString();
    }

    private static void closeFrame(@NotNull StringBuilder output, @NotNull Frame frame) {
        if (frame.object) {
            if (frame.state == Frame.KEY_READ)
                output.append("=\"\"");
            else if (frame.state == Frame.SEP_READ)
                output.append("\"\"");
            else if (frame.state == Frame.EXPECT_KEY)
                stripTrailingComma(output);

            output.append('}');
        } else {
            if (frame.state == Frame.EXPECT_VALUE)
                stripTrailingComma(output);

            output.append(']');
        }
    }

    private static int appendString(@NotNull StringBuilder output, @NotNull String input, int start) {
        int index = start + 1;
        while (index < input.length()) {
            char c = input.charAt(index);
            if (c == '\\') {
                index += 2;
                continue;
            }

            if (c == '"') {
                output.append(input, start, index + 1);
                return index + 1;
            }

            index++;
        }

        int backslashes = 0;
        for (int i = input.length() - 1; i > start && input.charAt(i) == '\\'; i--)
            backslashes++;

        output.append(input, start, input.length());
        if (backslashes % 2 == 1)
            output.append('\\');
        output.append('"');

        return input.length();
    }

    private static int readToken(@NotNull String input, int start) {
        int index = start;
        while (index < input.length()) {
            char c = input.charAt(index);
            if (c == ',' || c == '}' || c == ']' || Character.isWhitespace(c))
                break;

            index++;
        }
        return index;
    }

    private static void stripTrailingComma(@NotNull StringBuilder output) {
        int end = output.length();
        while (end > 0 && Character.isWhitespace(output.charAt(end - 1)))
            end--;

        if (end > 0 && output.charAt(end - 1) == ',')
            output.setLength(end - 1);
    }

    public static @NotNull JsonObject merge(@NotNull JsonObject left, @NotNull JsonObject right) {
        left = left.deepCopy();
        for (String key : right.keySet())
            left.add(key, right.get(key));
        return left;
    }

    public static @NotNull JsonObject replace(@NotNull JsonObject left, @NotNull JsonObject right) {
        left = left.deepCopy();
        for (String key : right.keySet())
            if (left.has(key))
                left.add(key, right.get(key));
        return left;
    }

    public static @NotNull JsonObject prefixKeys(@NotNull JsonObject object, @NotNull String prefix) {
        JsonObject newObject = new JsonObject();
        for (String key : object.keySet())
            newObject.add(prefix + key, object.get(key));
        return newObject;
    }

    public static @NotNull JsonObject pascalToCamel(@NotNull JsonObject object) {
        JsonObject newObject = new JsonObject();
        for (String key : object.keySet())
            newObject.add(StringUtil.pascalToCamel(key), object.get(key));
        return newObject;
    }

    public static boolean equalsValues(@NotNull JsonObject object1, @NotNull JsonObject object2, @NotNull String @NotNull ... members) {
        for (String member : members) {
            JsonElement value1 = object1.get(member);
            JsonElement value2 = object2.get(member);

            if ((value1 == null && value2 != null) || (value1 != null && value2 == null))
                return false;

            if (!Objects.equals(value1, value2))
                return false;
        }

        return true;
    }

    /**
     * <p>
     * Checks if both objects members has the same content.
     * This checks their string representations, so if a number 1 and string "1" are passed, this method will return true.
     * </p>
     *
     * @param object1 the first element
     * @param object2 the second element
     * @param members the members to check
     * @return if the string representation ({@link JsonElement#getAsString()}) of the members are the same
     * @see #sameContent(JsonElement, JsonElement) {@link #sameContent(JsonObject, JsonObject)}
     */
    public static boolean sameContent(@NotNull JsonObject object1, @NotNull JsonObject object2, @NotNull String @NotNull ... members) {
        for (String member : members) {
            JsonElement value1 = object1.get(member);
            JsonElement value2 = object2.get(member);
            if (!sameContent(value1, value2))
                return false;
        }

        return true;
    }

    /**
     * <p>
     * Checks if both elements has the same content.
     * This checks their string representations, so if a number 1 and string "1" are passed, this method will return true.
     * </p>
     * <p>
     * If both elements are {@link JsonObject} or {@link JsonArray}, their members will be checked.
     * </p>
     *
     * @param value1 the first element
     * @param value2 the second element
     * @return if the string representation ({@link JsonElement#getAsString()}) of the elements are the same
     */
    public static boolean sameContent(@Nullable JsonElement value1, @Nullable JsonElement value2) {
        if (value1 == value2)
            return true;
        if ((value1 == null && value2 != null) || (value1 != null && value2 == null))
            return false;

        if ((value1.isJsonPrimitive() && !value2.isJsonPrimitive()) || (!value1.isJsonPrimitive() && value2.isJsonPrimitive()))
            return false;
        if ((value1.isJsonNull() && !value2.isJsonNull()) || (!value1.isJsonNull() && value2.isJsonNull()))
            return false;
        if ((value1.isJsonObject() && !value2.isJsonObject()) || (!value1.isJsonObject() && value2.isJsonObject()))
            return false;
        if ((value1.isJsonArray() && !value2.isJsonArray()) || (!value1.isJsonArray() && value2.isJsonArray()))
            return false;

        if (value1.isJsonPrimitive()) {
            return value1.getAsString().equals(value2.getAsString());
        } else if (value1.isJsonObject()) {
            return sameContent(value1.getAsJsonObject(), value2.getAsJsonObject());
        } else if (value1.isJsonArray()) {
            JsonArray array1 = value1.getAsJsonArray();
            JsonArray array2 = value2.getAsJsonArray();

            if (array1.size() != array2.size())
                return false;

            for (int i = 0; i < array1.size(); i++) {
                JsonElement element1 = array1.get(i);
                JsonElement element2 = array2.get(i);

                if (!sameContent(element1, element2))
                    return false;
            }
        }

        return true;
    }

    /**
     * <p>
     * Checks if both objects members has the same content.
     * This checks their string representations, so if a number 1 and string "1" are passed, this method will return true.
     * </p>
     *
     * @param object1 the first element
     * @param object2 the second element
     * @return if the string representation ({@link JsonElement#getAsString()}) of the members are the same
     * @see #sameContent(JsonElement, JsonElement) {@link #sameContent(JsonObject, JsonObject, String...)}
     */
    public static boolean sameContent(@NotNull JsonObject object1, @NotNull JsonObject object2) {
        return sameContent(object1, object2, object1.keySet().toArray(String[]::new)) && sameContent(object2, object1, object2.keySet().toArray(String[]::new));
    }

    public static @NotNull Map<String, String> asPlaceholder(@NotNull String prefix, @NotNull JsonObject object) {
        object = pascalToCamel(object);
        if (!prefix.isEmpty())
            object = prefixKeys(object, prefix);

        Map<String, String> placeholders = new HashMap<>();

        for (String key : object.keySet()) {
            JsonElement element = object.get(key);

            if (element.isJsonPrimitive() || element.isJsonNull()) {
                placeholders.put(key, element.isJsonPrimitive() ? element.getAsString() : "null");
                continue;
            }

            if (element.isJsonObject()) {
                JsonObject child = element.getAsJsonObject();
                placeholders.putAll(asPlaceholder(key + "_", child));
                continue;
            }

            placeholders.put(key, element.toString());
        }

        return placeholders;
    }

    public static @NotNull Map<String, String> asPlaceholder(@NotNull JsonObject object) {
        return asPlaceholder("", object);
    }

    public static void write(@NotNull JsonWriter writer, @NotNull String name, @Nullable Object value) throws IOException {
        writer.name(name);

        switch (value) {
            case Float number -> writer.value(number.floatValue());
            case Double number -> writer.value(number.doubleValue());
            case Number number -> writer.value(number.longValue());
            case Boolean b -> writer.value(b);
            case String string -> writer.value(string);
            case null -> writer.nullValue();
            default -> throw new IllegalArgumentException("Unexpected value: " + value);
        }
    }

    private static final class Frame {
        private static final byte EXPECT_KEY = 0;
        private static final byte KEY_READ = 1;
        private static final byte SEP_READ = 2;
        private static final byte KEY_VALUE_READ = 3;

        private static final byte EXPECT_VALUE = 0;
        private static final byte ARRAY_VALUE_READ = 1;

        private final boolean object;
        private byte state;

        private Frame(boolean object) {
            this.object = object;
        }

        private boolean isKeyPosition() {
            return object && state == EXPECT_KEY;
        }

        private boolean isKeyRead() {
            return object && state == KEY_READ;
        }

        private boolean isValuePosition() {
            return object ? state == SEP_READ : state == EXPECT_VALUE;
        }

        private void markValueRead() {
            state = object ? KEY_VALUE_READ : ARRAY_VALUE_READ;
        }
    }
}
