package com.wizardlybump17.wlib.util.test;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.wizardlybump17.wlib.util.json.JsonArrayBuilder;
import com.wizardlybump17.wlib.util.json.JsonObjectBuilder;
import com.wizardlybump17.wlib.util.json.JsonUtil;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class JsonUtilTests {

    @Test
    void testSameContentJsonObjectTrue() {
        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObject(),
                new JsonObject()
        ));

        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .build(),
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .build()
        ));
        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .addProperty("test2", "test2")
                        .build(),
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .addProperty("test2", "test2")
                        .build()
        ));

        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", 1)
                        .build(),
                new JsonObjectBuilder()
                        .addProperty("test", "1")
                        .build()
        ));

        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .addProperty("test2", "test2")
                        .build(),
                new JsonObjectBuilder()
                        .addProperty("test2", "test2")
                        .addProperty("test", "test")
                        .build()
        ));

        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .addProperty("test2", "test2")
                        .add("test3", new JsonObject())
                        .build(),
                new JsonObjectBuilder()
                        .addProperty("test2", "test2")
                        .addProperty("test", "test")
                        .add("test3", new JsonObject())
                        .build()
        ));
        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .addProperty("test2", "test2")
                        .add("test3", new JsonObjectBuilder()
                                .addProperty("test", "test")
                                .build()
                        )
                        .build(),
                new JsonObjectBuilder()
                        .addProperty("test2", "test2")
                        .addProperty("test", "test")
                        .add("test3", new JsonObjectBuilder()
                                .addProperty("test", "test")
                                .build()
                        )
                        .build()
        ));
        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .addProperty("test2", "test2")
                        .add("test3", new JsonObjectBuilder()
                                .addProperty("test", "test")
                                .addProperty("test2", 1)
                                .build()
                        )
                        .build(),
                new JsonObjectBuilder()
                        .addProperty("test2", "test2")
                        .addProperty("test", "test")
                        .add("test3", new JsonObjectBuilder()
                                .addProperty("test", "test")
                                .addProperty("test2", "1")
                                .build()
                        )
                        .build()
        ));

        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .add("test", new JsonArray())
                        .build(),
                new JsonObjectBuilder()
                        .add("test", new JsonArray())
                        .build()
        ));
        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .add("test", new JsonArrayBuilder()
                                .add("test")
                                .build()
                        )
                        .build(),
                new JsonObjectBuilder()
                        .add("test", new JsonArrayBuilder()
                                .add("test")
                                .build()
                        )
                        .build()
        ));
        Assertions.assertTrue(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .add("test", new JsonArrayBuilder()
                                .add("1")
                                .build()
                        )
                        .build(),
                new JsonObjectBuilder()
                        .add("test", new JsonArrayBuilder()
                                .add(1)
                                .build()
                        )
                        .build()
        ));
    }

    @Test
    void testSameContentJsonObjectFalse() {
        Assertions.assertFalse(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .build(),
                new JsonObjectBuilder()
                        .addProperty("test", "test2")
                        .build()
        ));

        Assertions.assertFalse(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", "10")
                        .build(),
                new JsonObjectBuilder()
                        .addProperty("test", 11)
                        .build()
        ));

        Assertions.assertFalse(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .build(),
                new JsonObject()
        ));
        Assertions.assertFalse(JsonUtil.sameContent(
                new JsonObject(),
                new JsonObjectBuilder()
                        .addProperty("test", "test2")
                        .build()
        ));

        Assertions.assertFalse(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .addProperty("test", "test")
                        .build(),
                new JsonObjectBuilder()
                        .add("test", new JsonObject())
                        .build()
        ));
        Assertions.assertFalse(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .add("test", new JsonObjectBuilder()
                                .addProperty("test", "test")
                                .build()
                        )
                        .build(),
                new JsonObjectBuilder()
                        .add("test", new JsonObject())
                        .build()
        ));
        Assertions.assertFalse(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .add("test", new JsonObjectBuilder()
                                .addProperty("test", "test")
                                .build()
                        )
                        .build(),
                new JsonObjectBuilder()
                        .add("test", new JsonObjectBuilder()
                                .addProperty("test", "hi")
                                .build()
                        )
                        .build()
        ));

        Assertions.assertFalse(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .add("test", new JsonArrayBuilder()
                                .add("test")
                                .build()
                        )
                        .build(),
                new JsonObjectBuilder()
                        .add("test", new JsonArray())
                        .build()
        ));
        Assertions.assertFalse(JsonUtil.sameContent(
                new JsonObjectBuilder()
                        .add("test", new JsonArrayBuilder()
                                .add("test")
                                .build()
                        )
                        .build(),
                new JsonObjectBuilder()
                        .add("test", new JsonArrayBuilder()
                                .add("test2")
                                .build()
                        )
                        .build()
        ));
    }

    @Test
    void testFixJson() {
        Assertions.assertEquals(
                "{}",
                JsonUtil.fixJson("{")
        );
        Assertions.assertEquals(
                "{\"\"=\"\"}",
                JsonUtil.fixJson("{\"")
        );
        Assertions.assertEquals(
                "{\"k\"=\"\"}",
                JsonUtil.fixJson("{\"k")
        );
        Assertions.assertEquals(
                "{\"key\"=\"\"}",
                JsonUtil.fixJson("{\"key\"=")
        );
        Assertions.assertEquals(
                "{\"key\"=\"value\"}",
                JsonUtil.fixJson("{\"key\"=\"value")
        );
        Assertions.assertEquals(
                "{\"key0\"=\"value0\",\"key1\"={}}",
                JsonUtil.fixJson("{\"key0\"=\"value0\",\"key1\"={")
        );
        Assertions.assertEquals(
                "{\"hello world\": \"hi there\"}",
                JsonUtil.fixJson("{\"hello world\": \"hi there")
        );
        Assertions.assertEquals(
                "{\"key\"=[]}",
                JsonUtil.fixJson("{\"key\"=[")
        );
        Assertions.assertEquals(
                "[]",
                JsonUtil.fixJson("[")
        );
        Assertions.assertEquals(
                "[\"\"]",
                JsonUtil.fixJson("[\"")
        );
        Assertions.assertEquals(
                "[\"k\"]",
                JsonUtil.fixJson("[\"k")
        );
        Assertions.assertEquals(
                "[\"hello world\"]",
                JsonUtil.fixJson("[\"hello world")
        );
    }

    @Test
    void testFixJsonComplete() {
        Assertions.assertEquals(
                "{\"key\"=\"value\"}",
                JsonUtil.fixJson("{\"key\"=\"value\"}")
        );
        Assertions.assertEquals(
                "{\"key0\"={\"key1\"={\"key2\"=[1,2,3]}}}",
                JsonUtil.fixJson("{\"key0\"={\"key1\"={\"key2\"=[1,2,3]}}}")
        );
        Assertions.assertEquals(
                "{\"key0\"=[\"value0\",\"value1\"],\"key2\"={\"key3\"=\"value2\"}}",
                JsonUtil.fixJson("{\"key0\"=[\"value0\",\"value1\"],\"key2\"={\"key3\"=\"value2\"}}")
        );
        Assertions.assertEquals(
                "[]",
                JsonUtil.fixJson("[]")
        );
        Assertions.assertEquals(
                "[[],[[],[]]]",
                JsonUtil.fixJson("[[],[[],[]]]")
        );
        Assertions.assertEquals(
                "{\"key\"=true,\"amount\"=1000,\"ratio\"=1.5,\"other\"=null}",
                JsonUtil.fixJson("{\"key\"=true,\"amount\"=1000,\"ratio\"=1.5,\"other\"=null}")
        );
        Assertions.assertEquals(
                "1",
                JsonUtil.fixJson("1")
        );
        Assertions.assertEquals(
                "true",
                JsonUtil.fixJson("true")
        );
        Assertions.assertEquals(
                "",
                JsonUtil.fixJson("")
        );
    }

    @Test
    void testFixJsonComplex() {
        Assertions.assertEquals(
                "{\"courts\"=[{\"id\"=\"test:court0\",\"name\"=\"Court 0\"}]}",
                JsonUtil.fixJson("{\"courts\"=[{\"id\"=\"test:court0\",\"name\"=\"Court 0\"")
        );
        Assertions.assertEquals(
                "{\"verdict\"={\"type\"=\"harjobs:prison\",\"prison\"=\"test:prison0\",\"releaseDate\"=\"2026-12-31T23:59:59Z\"}}",
                JsonUtil.fixJson("{\"verdict\"={\"type\"=\"harjobs:prison\",\"prison\"=\"test:prison0\",\"releaseDate\"=\"2026-12-31T23:59:59Z\"")
        );
        Assertions.assertEquals(
                "{\"a\"={\"b\"=[{\"c\"=\"\"}]}}",
                JsonUtil.fixJson("{\"a\"={\"b\"=[{\"c\"=")
        );
        Assertions.assertEquals(
                "[{\"a\"=\"b\",\"c\"=[]}]",
                JsonUtil.fixJson("[{\"a\"=\"b\",\"c\"=[")
        );
        Assertions.assertEquals(
                "[[\"a\"],[[\"b\"]]]",
                JsonUtil.fixJson("[[\"a\"],[[\"b\"")
        );
        Assertions.assertEquals(
                "{\"amount\"=100,\"ok\"=true}",
                JsonUtil.fixJson("{\"amount\"=100,\"ok\"=true")
        );
        Assertions.assertEquals(
                "{\"x\"=null}",
                JsonUtil.fixJson("{\"x\"=null")
        );
        Assertions.assertEquals(
                "{\"key\"=\"a\\\"b\"}",
                JsonUtil.fixJson("{\"key\"=\"a\\\"b\"}")
        );
        Assertions.assertEquals(
                "{\"key\"=\"a\\\\\"}",
                JsonUtil.fixJson("{\"key\"=\"a\\\\")
        );
        Assertions.assertEquals(
                "{\"key\"=\"\"}",
                JsonUtil.fixJson("{\"key\"=\"")
        );
        Assertions.assertEquals(
                "{\"key\"=\"\"}",
                JsonUtil.fixJson("{\"key\"")
        );
        Assertions.assertEquals(
                "{\"key\"=\"\"}",
                JsonUtil.fixJson("{\"key\"=")
        );
    }

    @Test
    void testFixJsonTrailingCommas() {
        Assertions.assertEquals(
                "{\"a\"=\"b\"}",
                JsonUtil.fixJson("{\"a\"=\"b\",")
        );
        Assertions.assertEquals(
                "{\"a\"=\"b\"}",
                JsonUtil.fixJson("{\"a\"=\"b\",}")
        );
        Assertions.assertEquals(
                "[1]",
                JsonUtil.fixJson("[1,")
        );
        Assertions.assertEquals(
                "{\"list\"=[1,2]}",
                JsonUtil.fixJson("{\"list\"=[1,2,")
        );
        Assertions.assertEquals(
                "{\"a\"=\"\"}",
                JsonUtil.fixJson("{\"a\",")
        );
        Assertions.assertEquals(
                "{\"a\"=\"\"}",
                JsonUtil.fixJson("{\"a\"=")
        );
        Assertions.assertEquals(
                "{\"a\"=\"\"}",
                JsonUtil.fixJson("{\"a\"=]")
        );
        Assertions.assertEquals(
                "{\"a\"= \"b\"}",
                JsonUtil.fixJson("{\"a\"= \"b")
        );
        Assertions.assertEquals(
                "{\"key\": \"value\"}",
                JsonUtil.fixJson("{\"key\": \"value")
        );
        Assertions.assertEquals(
                "{\"key\":\"\"}",
                JsonUtil.fixJson("{\"key\":")
        );
    }

    @Test
    void testFixJsonInvalid() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> JsonUtil.fixJson("}")
        );
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> JsonUtil.fixJson("]")
        );

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> JsonUtil.fixJson("{}}")
        );
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> JsonUtil.fixJson("[]]")
        );

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> JsonUtil.fixJson("{\"hello\": \"world\"}}")
        );
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> JsonUtil.fixJson("[\"hello world\"]]")
        );

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> JsonUtil.fixJson("{\"a\": {\"b\": \"c\"}}}")
        );
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> JsonUtil.fixJson("{\"a\": [\"b\",\"c\"]]}")
        );

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> JsonUtil.fixJson(":")
        );
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> JsonUtil.fixJson("{\"a\"::")
        );
    }
}
