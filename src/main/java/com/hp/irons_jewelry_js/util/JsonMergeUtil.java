package com.hp.irons_jewelry_js.util;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.List;
import java.util.Map;

// 通用 Gson 深合并与 JS 对象转换工具：用于支持脚本中的 .mergeJson(...) 覆写能力。
public final class JsonMergeUtil {
    private JsonMergeUtil() {
    }

    // 将任意 JS Map/List/JsonElement/JSON 字符串转为 JsonElement
    public static JsonElement toJsonElement(Object value) {
        if (value == null) {
            return JsonNull.INSTANCE;
        }
        if (value instanceof JsonElement element) {
            return element.deepCopy();
        }
        if (value instanceof String str) {
            String trimmed = str.trim();
            if ((trimmed.startsWith("{") && trimmed.endsWith("}")) || (trimmed.startsWith("[") && trimmed.endsWith("]"))) {
                try {
                    return JsonParser.parseString(trimmed);
                } catch (Exception ignored) {
                }
            }
            return new com.google.gson.JsonPrimitive(str);
        }
        if (value instanceof Number number) {
            return new com.google.gson.JsonPrimitive(number);
        }
        if (value instanceof Boolean bool) {
            return new com.google.gson.JsonPrimitive(bool);
        }
        if (value instanceof Map<?, ?> map) {
            JsonObject obj = new JsonObject();
            for (Map.Entry<?, ?> entry : map.entrySet()) {
                if (entry.getKey() != null) {
                    obj.add(String.valueOf(entry.getKey()), toJsonElement(entry.getValue()));
                }
            }
            return obj;
        }
        if (value instanceof Iterable<?> iterable) {
            JsonArray arr = new JsonArray();
            for (Object item : iterable) {
                arr.add(toJsonElement(item));
            }
            return arr;
        }
        if (value instanceof Object[] array) {
            JsonArray arr = new JsonArray();
            for (Object item : array) {
                arr.add(toJsonElement(item));
            }
            return arr;
        }
        return new com.google.gson.JsonPrimitive(String.valueOf(value));
    }

    // 递归合并 JSON：对象按键深度覆盖，数组去重追加，标量直接覆盖
    public static JsonElement merge(JsonElement base, JsonElement addition) {
        if (addition == null || addition.isJsonNull()) {
            return base == null ? JsonNull.INSTANCE : base.deepCopy();
        }
        if (base == null || base.isJsonNull()) {
            return addition.deepCopy();
        }
        if (base.isJsonObject() && addition.isJsonObject()) {
            JsonObject result = base.deepCopy().getAsJsonObject();
            JsonObject addObj = addition.getAsJsonObject();
            for (String key : addObj.keySet()) {
                result.add(key, merge(result.get(key), addObj.get(key)));
            }
            return result;
        }
        if (base.isJsonArray() && addition.isJsonArray()) {
            JsonArray result = base.deepCopy().getAsJsonArray();
            for (JsonElement element : addition.getAsJsonArray()) {
                JsonElement copy = element.deepCopy();
                if (!contains(result, copy)) {
                    result.add(copy);
                }
            }
            return result;
        }
        return addition.deepCopy();
    }

    // 安全写入字符串列表到去重标签数组
    public static JsonObject buildTagJson(List<String> values, boolean replace) {
        JsonObject root = new JsonObject();
        root.addProperty("replace", replace);
        JsonArray arr = new JsonArray();
        for (String v : values) {
            if (v != null && !v.isBlank()) {
                com.google.gson.JsonPrimitive prim = new com.google.gson.JsonPrimitive(v.trim());
                if (!contains(arr, prim)) {
                    arr.add(prim);
                }
            }
        }
        root.add("values", arr);
        return root;
    }

    private static boolean contains(JsonArray array, JsonElement candidate) {
        for (JsonElement element : array) {
            if (element.equals(candidate)) {
                return true;
            }
        }
        return false;
    }
}
