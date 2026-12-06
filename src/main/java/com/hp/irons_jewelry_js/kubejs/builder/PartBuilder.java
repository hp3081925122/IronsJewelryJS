package com.hp.irons_jewelry_js.kubejs.builder;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.hp.irons_jewelry_js.util.JsonMergeUtil;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.latvian.mods.rhino.util.ReturnsSelf;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// 饰品部件构建器：声明部件 JSON（允许材料池、基础贴图与参考色板键）及多语言名称。
@ReturnsSelf
@Info("饰品部件构建器：定义部件允许的材料集合、基础灰度贴图、基准色板键与本地化名称。")
public class PartBuilder {
    private final ResourceLocation id;
    private String descriptionId;
    private JsonElement allowedMaterials = new com.google.gson.JsonPrimitive("#irons_jewelry:metal_or_gem");
    private String baseTextureLocation = "irons_jewelry:item/base/gem_round";
    private String paletteKey = "irons_jewelry:palettes/gold";
    private final Map<String, Map<String, String>> langEntries = new LinkedHashMap<>();
    private final List<JsonObject> mergePatches = new ArrayList<>();

    @HideFromJS
    public PartBuilder(ResourceLocation id) {
        this.id = id;
        this.descriptionId = "part." + id.getNamespace() + "." + id.getPath().replace('/', '.');
    }

    @Info("获取当前部件的资源 ID")
    public ResourceLocation getId() {
        return this.id;
    }

    @Info(value = "自定义部件翻译键（默认 part.<namespace>.<path>）", params = {
            @Param(name = "descriptionId", value = "本地化翻译键")
    })
    public PartBuilder descriptionId(String descriptionId) {
        if (descriptionId != null && !descriptionId.isBlank()) {
            this.descriptionId = descriptionId.trim();
        }
        return this;
    }

    @Info("限定该部件仅允许使用金属材料（#irons_jewelry:metal）")
    public PartBuilder metalOnly() {
        return allowedMaterials("#irons_jewelry:metal");
    }

    @Info("限定该部件仅允许使用宝石材料（#irons_jewelry:gem）")
    public PartBuilder gemOnly() {
        return allowedMaterials("#irons_jewelry:gem");
    }

    @Info("允许该部件使用任意金属或宝石材料（#irons_jewelry:metal_or_gem）")
    public PartBuilder metalOrGem() {
        return allowedMaterials("#irons_jewelry:metal_or_gem");
    }

    @Info(value = "指定该部件允许使用的材料池（支持 #标签字符串、单个材料 ID 或材料 ID 数组）", params = {
            @Param(name = "spec", value = "材料标签字符串、单个材料 ID 或字符串数组")
    })
    public PartBuilder allowedMaterials(Object spec) {
        if (spec instanceof String str) {
            this.allowedMaterials = new com.google.gson.JsonPrimitive(str.trim());
        } else if (spec instanceof Iterable<?> iterable) {
            JsonArray arr = new JsonArray();
            for (Object item : iterable) {
                if (item != null) {
                    arr.add(String.valueOf(item).trim());
                }
            }
            this.allowedMaterials = arr;
        } else if (spec instanceof Object[] array) {
            JsonArray arr = new JsonArray();
            for (Object item : array) {
                if (item != null) {
                    arr.add(String.valueOf(item).trim());
                }
            }
            this.allowedMaterials = arr;
        } else {
            this.allowedMaterials = JsonMergeUtil.toJsonElement(spec);
        }
        return this;
    }

    @Info(value = "设置该部件的基础纹理路径（对应 assets/<ns>/textures/<path>.png）", params = {
            @Param(name = "baseTextureLocation", value = "基础纹理路径，如 irons_jewelry:item/base/gem_round")
    })
    public PartBuilder baseTexture(String baseTextureLocation) {
        if (baseTextureLocation != null && !baseTextureLocation.isBlank()) {
            this.baseTextureLocation = baseTextureLocation.trim();
        }
        return this;
    }

    @Info(value = "设置与基础纹理像素色阶对应的基准调色板键（用于换色映射，默认 irons_jewelry:palettes/gold）", params = {
            @Param(name = "paletteKey", value = "基准调色板路径，如 irons_jewelry:palettes/gold")
    })
    public PartBuilder paletteKey(String paletteKey) {
        if (paletteKey != null && !paletteKey.isBlank()) {
            this.paletteKey = paletteKey.trim();
        }
        return this;
    }

    @Info(value = "设置默认英文显示名（en_us）", params = {
            @Param(name = "englishName", value = "英文名称")
    })
    public PartBuilder displayName(String englishName) {
        return lang("en_us", englishName);
    }

    @Info(value = "为指定语言设置部件显示名", params = {
            @Param(name = "langCode", value = "语言代码，如 en_us、zh_cn"),
            @Param(name = "text", value = "本地化文本")
    })
    public PartBuilder displayName(String langCode, String text) {
        return lang(langCode, text);
    }

    @Info(value = "写入指定语言的部件名称翻译条目", params = {
            @Param(name = "langCode", value = "语言代码，如 en_us、zh_cn"),
            @Param(name = "text", value = "本地化文本")
    })
    public PartBuilder lang(String langCode, String text) {
        if (langCode != null && !langCode.isBlank() && text != null) {
            String normalized = langCode.trim().toLowerCase(Locale.ROOT);
            this.langEntries.computeIfAbsent(normalized, k -> new LinkedHashMap<>()).put(this.descriptionId, text);
        }
        return this;
    }

    @Info(value = "深度合并原始 JSON 补丁到最终部件数据包定义中", params = {
            @Param(name = "patchObj", value = "JSON 对象或 JSON 字符串补丁")
    })
    public PartBuilder mergeJson(Object patchObj) {
        JsonElement elem = JsonMergeUtil.toJsonElement(patchObj);
        if (elem.isJsonObject()) {
            this.mergePatches.add(elem.getAsJsonObject());
        }
        return this;
    }

    @HideFromJS
    public JsonObject buildJson() {
        JsonObject root = new JsonObject();
        root.addProperty("descriptionId", this.descriptionId);
        root.add("allowedMaterials", this.allowedMaterials.deepCopy());
        root.addProperty("baseTextureLocation", this.baseTextureLocation);
        root.addProperty("paletteKey", this.paletteKey);

        JsonElement merged = root;
        for (JsonObject patch : this.mergePatches) {
            merged = JsonMergeUtil.merge(merged, patch);
        }
        return merged.getAsJsonObject();
    }

    @HideFromJS
    public Map<String, Map<String, String>> getLangEntries() {
        return this.langEntries;
    }
}
