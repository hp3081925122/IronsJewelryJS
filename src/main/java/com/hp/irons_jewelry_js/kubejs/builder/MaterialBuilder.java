package com.hp.irons_jewelry_js.kubejs.builder;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.hp.irons_jewelry_js.util.ColorPaletteGenerator;
import com.hp.irons_jewelry_js.util.JsonMergeUtil;
import dev.latvian.mods.kubejs.client.LoadedTexture;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.latvian.mods.rhino.util.ReturnsSelf;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

// 珠宝材料构建器：声明材料 JSON（适配 26.1.2 字符串原料格式）、自动生成 7×1 调色板贴图、自动挂接金属/宝石/黑名单标签并生成多语言翻译。
@ReturnsSelf
@Info("珠宝材料构建器：配置消耗材料、品质、调色板、各类词条加成参数、标签池与多语言名称。")
public class MaterialBuilder {
    private final Identifier id;
    private String descriptionId;
    @Nullable
    private JsonElement ingredientJson;
    private boolean disabled = false;
    private Identifier paletteLocation;
    @Nullable
    private LoadedTexture generatedPalette;
    private double quality = 1.0D;
    private final JsonObject bonusParameters = new JsonObject();
    private final Set<Identifier> materialTags = new LinkedHashSet<>();
    private final Map<String, Map<String, String>> langEntries = new LinkedHashMap<>();
    private final List<JsonObject> mergePatches = new ArrayList<>();

    @HideFromJS
    public MaterialBuilder(Identifier id) {
        this.id = id;
        this.descriptionId = "material." + id.getNamespace() + "." + id.getPath().replace('/', '.');
        this.paletteLocation = Identifier.fromNamespaceAndPath("irons_jewelry", "palettes/iron");
    }

    @Info("获取当前材料的资源 ID")
    public Identifier getId() {
        return this.id;
    }

    @Info(value = "自定义材料翻译键（默认 material.<namespace>.<path>）", params = {
            @Param(name = "descriptionId", value = "本地化翻译键")
    })
    public MaterialBuilder descriptionId(String descriptionId) {
        if (descriptionId != null && !descriptionId.isBlank()) {
            this.descriptionId = descriptionId.trim();
        }
        return this;
    }

    @Info(value = "绑定打造该材料对应的物品 ID 或 #物品标签（26.1.2 原生字符串 Ingredient 格式，传空字符串则禁用材料）", params = {
            @Param(name = "itemOrTag", value = "物品 ID（如 minecraft:echo_shard）或 #物品标签（如 #c:ingots/mythril）")
    })
    public MaterialBuilder item(String itemOrTag) {
        if (itemOrTag == null || itemOrTag.isBlank()) {
            return disable();
        }
        this.ingredientJson = new JsonPrimitive(itemOrTag.trim());
        this.disabled = false;
        return this;
    }

    @Info(value = "绑定打造该材料对应的物品标签（无需手写 # 前缀）", params = {
            @Param(name = "itemTag", value = "物品标签 ID，如 c:ingots/mythril")
    })
    public MaterialBuilder tag(String itemTag) {
        if (itemTag == null || itemTag.isBlank()) {
            return this;
        }
        String clean = itemTag.trim();
        if (!clean.startsWith("#")) {
            clean = "#" + clean;
        }
        this.ingredientJson = new JsonPrimitive(clean);
        this.disabled = false;
        return this;
    }

    @Info(value = "直接传入原版/NeoForge 自定义 Ingredient JSON（支持 26.1.2 字符串/数组/自定义对象，并自动兼容旧版单键 {item}/{tag} 写法）", params = {
            @Param(name = "rawIngredientJson", value = "原始 Ingredient JSON 结构（字符串、数组、JS 对象或 JSON 字符串）")
    })
    public MaterialBuilder ingredient(Object rawIngredientJson) {
        JsonElement converted = normalizeIngredient2612(JsonMergeUtil.toJsonElement(rawIngredientJson));
        this.ingredientJson = converted;
        this.disabled = false;
        return this;
    }

    @Info("禁用该材料（输出 JSON 时省略 ingredient 字段，可用于覆写并禁用本体已有材料）")
    public MaterialBuilder disable() {
        this.disabled = true;
        this.ingredientJson = null;
        return this;
    }

    @Info(value = "设置该材料的基础品质系数（默认 1.0，决定加成倍率与冷却缩减）", params = {
            @Param(name = "quality", value = "品质倍率，如 2.4")
    })
    public MaterialBuilder quality(double quality) {
        this.quality = quality;
        return this;
    }

    @Info(value = "复用已有的 7×1 调色板贴图路径（无需 textures/ 前缀与 .png 后缀）", params = {
            @Param(name = "paletteLocation", value = "调色板资源路径，如 irons_jewelry:palettes/diamond")
    })
    public MaterialBuilder palette(String paletteLocation) {
        Identifier parsed = Identifier.tryParse(paletteLocation);
        if (parsed != null) {
            this.paletteLocation = parsed;
            this.generatedPalette = null;
        }
        return this;
    }

    @Info(value = "根据单个主色自动生成 7×1 色相偏移调色板贴图，免去手动绘制 PNG", params = {
            @Param(name = "colorInput", value = "主色值，支持 #RRGGBB 十六进制字符串、颜色名或整数 RGB")
    })
    public MaterialBuilder color(Object colorInput) {
        int rgb = ColorPaletteGenerator.parseRgb(colorInput);
        this.generatedPalette = ColorPaletteGenerator.buildFromBaseColor(rgb);
        this.paletteLocation = Identifier.fromNamespaceAndPath(this.id.getNamespace(), "palettes/" + this.id.getPath());
        return this;
    }

    @Info(value = "按自定义色阶列表生成 7×1 调色板贴图（由暗描边到亮高光自动插值）", params = {
            @Param(name = "colors", value = "颜色数组，每项支持 #RRGGBB 字符串或整数 RGB")
    })
    public MaterialBuilder paletteColors(List<?> colors) {
        this.generatedPalette = ColorPaletteGenerator.buildFromColorList(colors);
        this.paletteLocation = Identifier.fromNamespaceAndPath(this.id.getNamespace(), "palettes/" + this.id.getPath());
        return this;
    }

    @Info(value = "配置属性加成参数（irons_jewelry:attribute），默认加算 add_value", params = {
            @Param(name = "attributeId", value = "实体属性 ID，如 minecraft:max_health"),
            @Param(name = "amount", value = "基础属性加成数值")
    })
    public MaterialBuilder attribute(String attributeId, double amount) {
        return attribute(attributeId, amount, "add_value");
    }

    @Info(value = "配置属性加成参数（irons_jewelry:attribute）", params = {
            @Param(name = "attributeId", value = "实体属性 ID，如 minecraft:movement_speed"),
            @Param(name = "amount", value = "基础属性加成数值"),
            @Param(name = "operation", value = "运算方式：add_value / add_multiplied_base / add_multiplied_total（兼容 addition / multiply_base / multiply_total）")
    })
    public MaterialBuilder attribute(String attributeId, double amount, String operation) {
        JsonObject obj = new JsonObject();
        obj.addProperty("attribute", attributeId);
        obj.addProperty("amount", amount);
        obj.addProperty("operation", normalizeOperation(operation));
        this.bonusParameters.add("irons_jewelry:attribute", obj);
        return this;
    }

    @Info(value = "配置正面药水效果参数（irons_jewelry:positive_effect）", params = {
            @Param(name = "effectId", value = "状态效果 ID，如 minecraft:haste")
    })
    public MaterialBuilder positiveEffect(String effectId) {
        JsonObject obj = new JsonObject();
        obj.addProperty("effect", effectId);
        this.bonusParameters.add("irons_jewelry:positive_effect", obj);
        return this;
    }

    @Info(value = "配置负面药水效果参数（irons_jewelry:negative_effect，供免疫或命中施加词条读取）", params = {
            @Param(name = "effectId", value = "状态效果 ID，如 minecraft:slowness")
    })
    public MaterialBuilder negativeEffect(String effectId) {
        JsonObject obj = new JsonObject();
        obj.addProperty("effect", effectId);
        this.bonusParameters.add("irons_jewelry:negative_effect", obj);
        return this;
    }

    @Info(value = "配置触发动作参数（irons_jewelry:action），支持本体 8 种内置动作与自定义 JS 脚本动作", params = {
            @Param(name = "configurator", value = "动作构建器配置回调")
    })
    public MaterialBuilder action(Consumer<ActionSpecBuilder> configurator) {
        ActionSpecBuilder builder = new ActionSpecBuilder();
        if (configurator != null) {
            configurator.accept(builder);
        }
        this.bonusParameters.add("irons_jewelry:action", builder.toParameterJson());
        builder.collectLangEntries(this.langEntries);
        return this;
    }

    @Info(value = "写入任意自定义加成参数类型（兼容第三方附属扩展的 IBonusParameterType）", params = {
            @Param(name = "parameterTypeId", value = "参数类型注册 ID"),
            @Param(name = "jsonLike", value = "参数 JSON 对象或字符串")
    })
    public MaterialBuilder parameter(String parameterTypeId, Object jsonLike) {
        if (parameterTypeId != null && !parameterTypeId.isBlank()) {
            this.bonusParameters.add(parameterTypeId.trim(), JsonMergeUtil.toJsonElement(jsonLike));
        }
        return this;
    }

    @Info("将材料加入金属标签池（#irons_jewelry:metal）")
    public MaterialBuilder metal() {
        return materialTag("irons_jewelry:metal");
    }

    @Info("将材料加入宝石标签池（#irons_jewelry:gem）")
    public MaterialBuilder gem() {
        return materialTag("irons_jewelry:gem");
    }

    @Info("将材料加入随机战利品黑名单（#irons_jewelry:jewelry_loot_blacklist）")
    public MaterialBuilder blacklistLoot() {
        return materialTag("irons_jewelry:jewelry_loot_blacklist");
    }

    @Info(value = "将材料加入指定的珠宝材料标签", params = {
            @Param(name = "tagId", value = "材料标签 ID（省略命名空间默认 irons_jewelry）")
    })
    public MaterialBuilder materialTag(String tagId) {
        Identifier parsed = parseTagId(tagId);
        if (parsed != null) {
            this.materialTags.add(parsed);
        }
        return this;
    }

    @Info(value = "设置默认英文显示名（en_us）", params = {
            @Param(name = "englishName", value = "英文名称")
    })
    public MaterialBuilder displayName(String englishName) {
        return lang("en_us", englishName);
    }

    @Info(value = "为指定语言设置材料显示名", params = {
            @Param(name = "langCode", value = "语言代码，如 en_us、zh_cn"),
            @Param(name = "text", value = "本地化文本")
    })
    public MaterialBuilder displayName(String langCode, String text) {
        return lang(langCode, text);
    }

    @Info(value = "写入指定语言的材料名称翻译条目", params = {
            @Param(name = "langCode", value = "语言代码，如 en_us、zh_cn"),
            @Param(name = "text", value = "本地化文本")
    })
    public MaterialBuilder lang(String langCode, String text) {
        if (langCode != null && !langCode.isBlank() && text != null) {
            String normalized = langCode.trim().toLowerCase(Locale.ROOT);
            this.langEntries.computeIfAbsent(normalized, k -> new LinkedHashMap<>()).put(this.descriptionId, text);
        }
        return this;
    }

    @Info(value = "深度合并原始 JSON 补丁到最终材料数据包定义中", params = {
            @Param(name = "patchObj", value = "JSON 对象或 JSON 字符串补丁")
    })
    public MaterialBuilder mergeJson(Object patchObj) {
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
        if (!this.disabled && this.ingredientJson != null && !this.ingredientJson.isJsonNull()) {
            root.add("ingredient", this.ingredientJson.deepCopy());
        }
        root.addProperty("paletteLocation", this.paletteLocation.toString());
        root.addProperty("quality", this.quality);
        root.add("bonusParameters", this.bonusParameters.deepCopy());

        JsonElement merged = root;
        for (JsonObject patch : this.mergePatches) {
            merged = JsonMergeUtil.merge(merged, patch);
        }
        return merged.getAsJsonObject();
    }

    @HideFromJS
    @Nullable
    public LoadedTexture getGeneratedPalette() {
        return this.generatedPalette;
    }

    @HideFromJS
    public Identifier getPaletteLocation() {
        return this.paletteLocation;
    }

    @HideFromJS
    public Set<Identifier> getMaterialTags() {
        return this.materialTags;
    }

    @HideFromJS
    public Map<String, Map<String, String>> getLangEntries() {
        return this.langEntries;
    }

    // 兼容旧版脚本传入的 {"item":"..."} / {"tag":"..."} 单键对象，自动转换为 26.1.2 原生字符串格式
    private static JsonElement normalizeIngredient2612(JsonElement element) {
        if (element instanceof JsonObject obj && obj.size() == 1) {
            if (obj.has("item") && obj.get("item").isJsonPrimitive()) {
                return new JsonPrimitive(obj.get("item").getAsString().trim());
            }
            if (obj.has("tag") && obj.get("tag").isJsonPrimitive()) {
                String tag = obj.get("tag").getAsString().trim();
                return new JsonPrimitive(tag.startsWith("#") ? tag : "#" + tag);
            }
        }
        return element;
    }

    static String normalizeOperation(String operation) {
        if (operation == null || operation.isBlank()) {
            return "add_value";
        }
        return switch (operation.trim().toLowerCase(Locale.ROOT)) {
            case "addition", "add", "add_value" -> "add_value";
            case "multiply_base", "add_multiplied_base" -> "add_multiplied_base";
            case "multiply_total", "add_multiplied_total" -> "add_multiplied_total";
            default -> operation.trim();
        };
    }

    @Nullable
    static Identifier parseTagId(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String clean = raw.trim();
        if (clean.startsWith("#")) {
            clean = clean.substring(1);
        }
        return clean.contains(":")
                ? Identifier.tryParse(clean)
                : Identifier.fromNamespaceAndPath("irons_jewelry", clean);
    }
}
