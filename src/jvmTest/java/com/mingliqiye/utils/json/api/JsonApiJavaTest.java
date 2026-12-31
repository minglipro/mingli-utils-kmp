package com.mingliqiye.utils.json.api;

import com.mingliqiye.utils.json.api.tree.JsonItem;
import com.mingliqiye.utils.json.api.type.JsonTypeReference;
import com.mingliqiye.utils.json.api.type.JsonTypeReferenceJvmFactories;
import com.mingliqiye.utils.json.api.type.ListJsonTypeReference;
import com.mingliqiye.utils.json.api.type.MapJsonTypeReference;
import kotlin.reflect.KClass;
import kotlinx.io.RawSink;
import kotlinx.io.RawSource;
import kotlinx.io.files.Path;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 从 Java 代码验证 JsonApi 与 JsonTypeReference 的 JVM 便捷能力。
 */
class JsonApiJavaTest {

    static class User {
        String name;
    }

    private final AtomicReference<JsonTypeReference<?>> captured = new AtomicReference<>();
    private final AtomicReference<ListJsonTypeReference<?>> capturedList = new AtomicReference<>();
    private final AtomicReference<MapJsonTypeReference<?, ?>> capturedMap = new AtomicReference<>();

    private final JsonApi api = new JsonApi() {
        @Override
        public <T> T parse(byte[] json, JsonTypeReference<T> type) {
            return null;
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T parse(String json, JsonTypeReference<T> type) {
            captured.set(type);
            return (T) new User();
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T parse(String json, KClass<T> kClass) {
            return (T) new User();
        }

        @SuppressWarnings("unchecked")
        @Override
        public <T> T parse(byte[] json, KClass<T> kClass) {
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
        public <T> List<T> parseList(String json, ListJsonTypeReference<T> elementType) {
            capturedList.set(elementType);
            return null;
        }

        @Override
        public <K, V> Map<K, V> parseMap(String json, MapJsonTypeReference<K, V> typeReference) {
            capturedMap.set(typeReference);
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

        @Override
        public <T> T parse(RawSource rawSource, JsonTypeReference<T> typeReference) {
            return null;
        }

        @Override
        public <T> T parse(Path path, JsonTypeReference<T> typeReference) {
            return null;
        }

        @Override
        public void formatWrite(Object obj, RawSink rawSink) {
        }

        @Override
        public void formatWrite(Object obj, Path file) {
        }
    };

    @Test
    void javaCanParseWithClass() {
        // JsonApiTarget 的 JVM 默认方法：Java 直接以 Class 解析
        User result = api.parse("{}", User.class);

        assertNotNull(result);
        assertNotNull(captured.get());
        assertTrue(captured.get().getType().getClassifier().toString().contains("User"));
    }

    @Test
    void javaCanCreateTypeReferenceFromClass() {
        // companion 实现 JsonTypeReferenceCompanionTarget 后，Java 可直接以 Class 创建类型引用
        JsonTypeReference<User> ref = JsonTypeReference.Companion.of(User.class);

        assertNotNull(ref);
        assertTrue(ref.getType().getClassifier().toString().contains("User"));
        // JVM 桥接：直接拿到 java.lang.reflect.Type
        assertEquals("com.mingliqiye.utils.json.api.JsonApiJavaTest$User", ref.javaType().getTypeName());
    }

    @Test
    void javaCanCreateNamedTypeReferencesFromClass() {
        ListJsonTypeReference<User> listRef = JsonTypeReferenceJvmFactories.from(ListJsonTypeReference.Companion, User.class);
        MapJsonTypeReference<String, User> mapRef = JsonTypeReferenceJvmFactories.from(MapJsonTypeReference.Companion, String.class, User.class);

        assertNotNull(listRef);
        assertNotNull(mapRef);
        assertTrue(listRef.getType().getClassifier().toString().contains("List"));
        assertTrue(mapRef.getType().getClassifier().toString().contains("Map"));
    }

    @Test
    void javaClassParseListDelegatesThroughNamedReference() {
        api.parseList("[]", User.class);

        ListJsonTypeReference<?> elementType = capturedList.get();
        assertNotNull(elementType);
        assertTrue(elementType.getType().toString().contains("User"));
    }

    @Test
    void javaClassParseMapDelegatesThroughNamedReference() {
        api.parseMap("{}", String.class, User.class);

        MapJsonTypeReference<?, ?> typeReference = capturedMap.get();
        assertNotNull(typeReference);
        assertTrue(typeReference.getType().toString().contains("User"));
    }
}
