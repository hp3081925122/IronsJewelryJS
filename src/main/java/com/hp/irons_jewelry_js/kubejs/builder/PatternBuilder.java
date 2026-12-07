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
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

// 饰品图案（蓝图）构建器：链式组装多部件、加成词条、品质主导部件、战利品/交易标签池及多语言名称。
@ReturnsSelf
@Info("饰品图案（蓝图）构建器：配置饰品类型、品质主导部件、解锁方式、部件列表、战利品/交易池与本地化名称。")
public class PatternBuilder {
    private final ResourceLocation id;
    private String jewelryType = "irons_jewelry:ring";
    private String descriptionId;
    @Nullable
    private String partForQuality;
    private double qualityMultiplier = 1.0D;
    private boolean unlockedByDefault = true;
    private final List<PatternPartBuilder> parts = new ArrayList<>();
    private final Set<ResourceLocation> patternTags = new LinkedHashSet<>();
    private final Map<String, Map<String, String>> langEntries = new LinkedHashMap<>();
    private final List<JsonObject> mergePatches = new ArrayList<>();

    @HideFromJS
    public PatternBuilder(ResourceLocation id) {
        this.id = id;
        this.descriptionId = "pattern." + id.getNamespace() + "." + id.getPath().replace('/', '.');
    }

    @Info("获取当前图案的资源 ID")
    public ResourceLocation getId() {
        return this.id;
    }

    @Info(value = "设置成品饰品的 JewelryType ID（支持本体 ring/necklace 或自定义饰品类型 ID）", params = {
            @Param(name = "jewelryTypeId", value = "饰品类型 ID，如 irons_jewelry:ring、irons_jewelry:necklace 或 mypack:bracelet")
    })
    public PatternBuilder type(String jewelryTypeId) {
        if (jewelryTypeId != null && !jewelryTypeId.isBlank()) {
            this.jewelryType = jewelryTypeId.contains(":") ? jewelryTypeId.trim() : "irons_jewelry:" + jewelryTypeId.trim();
        }
        return this;
    }

    @Info("快捷指定为戒指类型（irons_jewelry:ring）")
    public PatternBuilder ring() {
        return type("irons_jewelry:ring");
    }

    @Info("快捷指定为项链类型（irons_jewelry:necklace）")
    public PatternBuilder necklace() {
        return type("irons_jewelry:necklace");
    }

    @Info(value = "自定义图案翻译键（默认 pattern.<namespace>.<path>）", params = {
            @Param(name = "descriptionId", value = "本地化翻译键")
    })
    public PatternBuilder descriptionId(String descriptionId) {
        if (descriptionId != null && !descriptionId.isBlank()) {
            this.descriptionId = descriptionId.trim();
        }
        return this;
    }

    @Info(value = "指定决定整件饰品品质的主导部件 ID（如戒环 irons_jewelry:band_gem）", params = {
            @Param(name = "partId", value = "主导品质计算的部件 ID")
    })
    public PatternBuilder partForQuality(String partId) {
        if (partId != null && !partId.isBlank()) {
            this.partForQuality = partId.contains(":") ? partId.trim() : "irons_jewelry:" + partId.trim();
        }
        return this;
    }

    @Info(value = "设置图案整体品质倍率系数（默认 1.0）", params = {
            @Param(name = "multiplier", value = "整体品质倍率")
    })
    public PatternBuilder qualityMultiplier(double multiplier) {
        this.qualityMultiplier = multiplier;
        return this;
    }

    @Info(value = "设置玩家创建世界时是否默认解锁该图案", params = {
            @Param(name = "unlocked", value = "true 为默认解锁，false 为需通过蓝图卷轴或脚本解锁")
    })
    public PatternBuilder unlockedByDefault(boolean unlocked) {
        this.unlockedByDefault = unlocked;
        return this;
    }

    @Info("设为默认锁定状态（需通过蓝图卷轴或 IronsJewelry.unlockPattern 解锁）")
    public PatternBuilder lockedByDefault() {
        this.unlockedByDefault = false;
        return this;
    }

    @Info(value = "添加一个纯外观或无额外词条配置的部件槽位", params = {
            @Param(name = "partId", value = "部件 ID（省略命名空间默认 irons_jewelry）"),
            @Param(name = "materialCost", value = "该部件消耗的材料数量（至少为 1）")
    })
    public PatternBuilder part(String partId, int materialCost) {
        return part(partId, materialCost, null);
    }

    @Info(value = "添加一个部件槽位并返回其 PatternPartBuilder 实例", params = {
            @Param(name = "partId", value = "部件 ID"),
            @Param(name = "materialCost", value = "材料消耗数量")
    })
    public PatternPartBuilder addPart(String partId, int materialCost) {
        PatternPartBuilder builder = new PatternPartBuilder(partId, materialCost, this.parts.size(), this.langEntries);
        this.parts.add(builder);
        return builder;
    }

    @Info(value = "添加一个部件槽位并通过回调配置其绘制层级与词条加成", params = {
            @Param(name = "partId", value = "部件 ID（省略命名空间默认 irons_jewelry）"),
            @Param(name = "materialCost", value = "该部件消耗的材料数量"),
            @Param(name = "configurator", value = "部件槽位配置回调")
    })
    public PatternBuilder part(String partId, int materialCost, Consumer<PatternPartBuilder> configurator) {
        PatternPartBuilder builder = new PatternPartBuilder(partId, materialCost, this.parts.size(), this.langEntries);
        if (configurator != null) {
            configurator.accept(builder);
        }
        this.parts.add(builder);
        return this;
    }

    @Info("加入默认图案标签池（#irons_jewelry:default_patterns）")
    public PatternBuilder defaultPattern() {
        return patternTag("irons_jewelry:default_patterns");
    }

    @Info("加入常规箱子战利品池（#irons_jewelry:generic_lootable）")
    public PatternBuilder genericLoot() {
        return patternTag("irons_jewelry:generic_lootable");
    }

    @Info("加入高阶战利品池（#irons_jewelry:high_quality_lootable）")
    public PatternBuilder highQualityLoot() {
        return patternTag("irons_jewelry:high_quality_lootable");
    }

    @Info("加入下界战利品池（#irons_jewelry:nether_lootable）")
    public PatternBuilder netherLoot() {
        return patternTag("irons_jewelry:nether_lootable");
    }

    @Info("加入珠宝匠村民交易蓝图池（#irons_jewelry:trader_sellable）")
    public PatternBuilder traderSellable() {
        return patternTag("irons_jewelry:trader_sellable");
    }

    @Info("加入流浪商人交易蓝图池（#irons_jewelry:wandering_trader_sellable_patterns）")
    public PatternBuilder wanderingTraderSellable() {
        return patternTag("irons_jewelry:wandering_trader_sellable_patterns");
    }

    @Info(value = "将图案加入指定的饰品图案标签", params = {
            @Param(name = "tagId", value = "图案标签 ID（省略命名空间默认 irons_jewelry）")
    })
    public PatternBuilder patternTag(String tagId) {
        ResourceLocation parsed = MaterialBuilder.parseTagId(tagId);
        if (parsed != null) {
            this.patternTags.add(parsed);
        }
        return this;
    }

    @Info(value = "设置默认英文显示名（en_us）", params = {
            @Param(name = "englishName", value = "英文名称")
    })
    public PatternBuilder displayName(String englishName) {
        return lang("en_us", englishName);
    }

    @Info(value = "为指定语言设置图案显示名", params = {
            @Param(name = "langCode", value = "语言代码，如 en_us、zh_cn"),
            @Param(name = "text", value = "本地化文本")
    })
    public PatternBuilder displayName(String langCode, String text) {
        return lang(langCode, text);
    }

    @Info(value = "写入指定语言的图案名称翻译条目（同时自动兜底生成 <descriptionId>.item 成品名称键）", params = {
            @Param(name = "langCode", value = "语言代码，如 en_us、zh_cn"),
            @Param(name = "text", value = "本地化文本")
    })
    public PatternBuilder lang(String langCode, String text) {
        if (langCode != null && !langCode.isBlank() && text != null) {
            String normalized = langCode.trim().toLowerCase(Locale.ROOT);
            Map<String, String> map = this.langEntries.computeIfAbsent(normalized, k -> new LinkedHashMap<>());
            map.put(this.descriptionId, text);
            // 本体 CurioBaseItem.getName() 读取 <descriptionId>.item，未显式覆盖时自动兜底写入
            map.putIfAbsent(this.descriptionId + ".item", text);
        }
        return this;
    }

    @Info(value = "自定义成品饰品的默认英文命名格式（写入 <descriptionId>.item，支持 %s 占位符拼接材料名）", params = {
            @Param(name = "englishFormat", value = "英文成品名称或格式串，如 %s Thunder Signet")
    })
    public PatternBuilder itemDisplayName(String englishFormat) {
        return itemDisplayName("en_us", englishFormat);
    }

    @Info(value = "为指定语言自定义成品饰品的命名格式（写入 <descriptionId>.item，支持 %s 占位符拼接材料名）", params = {
            @Param(name = "langCode", value = "语言代码，如 en_us、zh_cn"),
            @Param(name = "format", value = "成品名称或格式串，如 %s雷霆印戒")
    })
    public PatternBuilder itemDisplayName(String langCode, String format) {
        if (langCode != null && !langCode.isBlank() && format != null) {
            String normalized = langCode.trim().toLowerCase(Locale.ROOT);
            this.langEntries.computeIfAbsent(normalized, k -> new LinkedHashMap<>())
                    .put(this.descriptionId + ".item", format);
        }
        return this;
    }

    @Info(value = "深度合并原始 JSON 补丁到最终图案数据包定义中", params = {
            @Param(name = "patchObj", value = "JSON 对象或 JSON 字符串补丁")
    })
    public PatternBuilder mergeJson(Object patchObj) {
        JsonElement elem = JsonMergeUtil.toJsonElement(patchObj);
        if (elem.isJsonObject()) {
            this.mergePatches.add(elem.getAsJsonObject());
        }
        return this;
    }

    @HideFromJS
    public JsonObject buildJson() {
        JsonObject root = new JsonObject();
        root.addProperty("type", this.jewelryType);
        root.addProperty("descriptionId", this.descriptionId);
        if (this.partForQuality != null && !this.partForQuality.isBlank()) {
            root.addProperty("partForQuality", this.partForQuality);
        }
        root.addProperty("qualityMultiplier", this.qualityMultiplier);
        root.addProperty("unlockedByDefault", this.unlockedByDefault);

        JsonArray partsArr = new JsonArray();
        for (PatternPartBuilder part : this.parts) {
            partsArr.add(part.toJson());
        }
        root.add("parts", partsArr);

        JsonElement merged = root;
        for (JsonObject patch : this.mergePatches) {
            merged = JsonMergeUtil.merge(merged, patch);
        }
        return merged.getAsJsonObject();
    }

    @HideFromJS
    public Set<ResourceLocation> getPatternTags() {
        return this.patternTags;
    }

    @HideFromJS
    public Map<String, Map<String, String>> getLangEntries() {
        return this.langEntries;
    }
}
