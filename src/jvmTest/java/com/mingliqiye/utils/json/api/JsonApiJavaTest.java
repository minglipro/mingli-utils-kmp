package com.mingliqiye.utils.json.api;

import com.mingliqiye.utils.json.api.tree.JsonItem;
import com.mingliqiye.utils.json.api.type.JsonTypeReference;
import kotlin.reflect.KClass;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 从 Java 代码验证 JsonApiJvm 便捷方法可用性。
 */
class JsonApiJavaTest {

    static class User {
        String name;
    }

    @Test
    void javaCanParseWithClass() {
        AtomicReference<JsonTypeReference<?>> captured = new AtomicReference<>();
        JsonApi api = new JsonApi() {
            @Override
            public <T> T parse(String json, KClass<T> kClass) {
                return null;
            }

            @SuppressWarnings("unchecked")
            @Override
            public <T> T parse(String json, JsonTypeReference<T> type) {
                captured.set(type);
                return (T) new User();
            }

            @Override
            public String format(Object obj) {
                return null;
            }

            @Override
            public String formatPretty(Object obj) {
                return null;
            }

            @Override
            public <T> List<T> parseList(String json, KClass<T> elementType) {
                return null;
            }

            @Override
            public <K, V> Map<K, V> parseMap(String json, KClass<K> keyType, KClass<V> valueType) {
                return null;
            }

            @Override
            public boolean isValidJson(String json) {
                return false;
            }

            @Override
            public String merge(String... jsons) {
                return null;
            }

            @Override
            public String getNodeValue(String json, String path) {
                return null;
            }

            @Override
            public String updateNodeValue(String json, String path, Object newValue) {
                return null;
            }

            @Override
            public <D> D convert(Object source, KClass<D> destinationClass) {
                return null;
            }

            @Override
            public <D> D convert(Object source, JsonTypeReference<D> destinationType) {
                return null;
            }

            @Override
            public JsonItem parseJsonItem(String json) {
                return null;
            }
        };

        User result = JsonApiJvm.parse(api, "{}", User.class);

        assertNotNull(result);
        assertNotNull(captured.get());
        assertTrue(captured.get().getType().getClassifier().toString().contains("User"));
    }
}
