package com.genersoft.iot.vmp.conf.redis;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONException;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.filter.Filter;
import com.alibaba.fastjson2.util.TypeUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 安全的 fastjson2 Redis 序列化器。
 * <p>
 * 写入格式与 GenericFastJsonRedisSerializer 保持一致（WriteClassName，写入 @type），
 * 读取时不开启 SupportAutoType，只有白名单类型可以通过 @type 还原，
 * 避免 Redis 中的恶意 @type 被实例化（反序列化 RCE）。
 */
@Slf4j
public class SafeFastJsonRedisSerializer implements RedisSerializer<Object> {

    /**
     * 允许通过 @type 还原的精确类型
     */
    private static final Set<String> ALLOWED_TYPE_NAMES = Set.of(
            "com.alibaba.fastjson2.JSONObject",
            "com.alibaba.fastjson2.JSONArray"
    );

    /**
     * 允许通过 @type 还原的类型前缀
     */
    private static final String[] ALLOWED_TYPE_PREFIXES = {
            // 业务 bean
            "com.genersoft.iot.vmp.",
            // JDK 容器
            "java.util."
    };

    /**
     * JDK 内部集合类型不按 @type 实例化，交给 fastjson2 原生逻辑处理
     */
    private static final String[] NATIVE_COLLECTION_PREFIXES = {
            "java.util.ImmutableCollections$",
            "java.util.Collections$",
            "java.util.Arrays$"
    };

    private static final String PRIMITIVE_TYPE_DESCRIPTORS = "BCDFIJSZ";

    private static final int MAX_TYPE_NAME_LENGTH = 192;

    private static final Filter[] READER_FILTERS = {new AllowListAutoTypeHandler()};

    private static final JSONReader.Feature[] READER_FEATURES = new JSONReader.Feature[0];

    @Override
    public byte[] serialize(Object object) throws SerializationException {
        if (object == null) {
            return new byte[0];
        }
        try {
            // 保持写入 @type，存量数据格式不变
            return JSON.toJSONBytes(object, JSONWriter.Feature.WriteClassName);
        } catch (Exception e) {
            throw new SerializationException("Could not serialize: " + e.getMessage(), e);
        }
    }

    @Override
    public Object deserialize(byte[] bytes) throws SerializationException {
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            // 不开启 SupportAutoType，只有白名单类型能通过 @type 还原
            return JSON.parseObject(bytes, Object.class, null, READER_FILTERS, READER_FEATURES);
        } catch (Exception e) {
            throw new SerializationException("Could not deserialize: " + e.getMessage(), e);
        }
    }

    static final class AllowListAutoTypeHandler implements JSONReader.AutoTypeBeforeHandler {

        private static final ConcurrentMap<String, Class<?>> CLASS_CACHE = new ConcurrentHashMap<>();

        @Override
        public Class<?> apply(String typeName, Class<?> expectClass, long features) {
            if (typeName == null || typeName.isEmpty() || typeName.length() > MAX_TYPE_NAME_LENGTH) {
                throw new JSONException("autoType not allowed: " + typeName);
            }
            if (isNativeCollection(typeName)) {
                // 返回 null 表示不接管，交给 fastjson2 原生逻辑处理
                return null;
            }
            if (!isAllowed(typeName)) {
                log.warn("[redis] 拒绝反序列化未授权的类型: {}", typeName);
                throw new JSONException("autoType not allowed: " + typeName);
            }
            Class<?> clazz = CLASS_CACHE.get(typeName);
            if (clazz != null) {
                return clazz;
            }
            clazz = TypeUtils.loadClass(typeName);
            if (clazz == null) {
                throw new JSONException("autoType class not found: " + typeName);
            }
            CLASS_CACHE.putIfAbsent(typeName, clazz);
            return clazz;
        }

        private boolean isAllowed(String typeName) {
            if (ALLOWED_TYPE_NAMES.contains(typeName)) {
                return true;
            }
            String componentTypeName = typeName;
            if (componentTypeName.charAt(0) == '[') {
                componentTypeName = componentTypeName.substring(1);
                if (componentTypeName.startsWith("L") && componentTypeName.endsWith(";")) {
                    componentTypeName = componentTypeName.substring(1, componentTypeName.length() - 1);
                }
                if (componentTypeName.length() == 1
                        && PRIMITIVE_TYPE_DESCRIPTORS.indexOf(componentTypeName.charAt(0)) >= 0) {
                    return true;
                }
            }
            if (componentTypeName.isEmpty()) {
                return false;
            }
            if (ALLOWED_TYPE_NAMES.contains(componentTypeName)) {
                return true;
            }
            for (String prefix : ALLOWED_TYPE_PREFIXES) {
                if (componentTypeName.startsWith(prefix)) {
                    return true;
                }
            }
            return false;
        }

        private boolean isNativeCollection(String typeName) {
            for (String prefix : NATIVE_COLLECTION_PREFIXES) {
                if (typeName.startsWith(prefix)) {
                    return true;
                }
            }
            return false;
        }
    }
}
