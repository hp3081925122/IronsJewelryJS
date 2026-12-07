package com.hp.irons_jewelry_js.kubejs.event;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.hp.irons_jewelry_js.IronsJewelryJS;
import com.hp.irons_jewelry_js.kubejs.builder.JewelryItemBuilder;
import com.hp.irons_jewelry_js.kubejs.builder.MaterialBuilder;
import com.hp.irons_jewelry_js.kubejs.builder.PartBuilder;
import com.hp.irons_jewelry_js.kubejs.builder.PatternBuilder;
import com.hp.irons_jewelry_js.util.JsonMergeUtil;
import dev.latvian.mods.kubejs.KubeJSPaths;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.client.LoadedTexture;
import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.latvian.mods.rhino.util.ReturnsSelf;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

// 声明式珠宝数据注册事件：收集脚本定义的材料、部件、图案、标签与翻译，并统一输出至 KubeJS 虚拟数据包、动态贴图与语言事件。
@Info("Iron's Jewelry 声明式数据注册事件：用于定义或覆写材料、部件、图案及对应标签池。")
public class IronsJewelryRegisterEventJS implements KubeEvent {
    private static final Gson PRETTY_GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Map<ResourceLocation, MaterialBuilder> materials = new LinkedHashMap<>();
    private final Map<ResourceLocation, PartBuilder> parts = new LinkedHashMap<>();
    private final Map<ResourceLocation, PatternBuilder> patterns = new LinkedHashMap<>();
    private final Map<ResourceLocation, Set<String>> extraMaterialTags = new LinkedHashMap<>();
    private final Map<ResourceLocation, Set<String>> extraPatternTags = new LinkedHashMap<>();
    private boolean exportGeneratedJson = false;

    @Info(value = "注册或覆写一个珠宝材料（省略命名空间时默认归属 kubejs）", params = {
            @Param(name = "id", value = "材料资源 ID，如 mypack:mythril 或 irons_jewelry:copper"),
            @Param(name = "configurator", value = "材料构建器配置回调")
    })
    public MaterialBuilder material(String id, Consumer<MaterialBuilder> configurator) {
        ResourceLocation rl = parseId(id);
        MaterialBuilder builder = this.materials.computeIfAbsent(rl, MaterialBuilder::new);
        if (configurator != null) {
            configurator.accept(builder);
        }
        return builder;
    }

    @Info(value = "获取或创建指定 ID 的珠宝材料构建器（链式写法入口）", params = {
            @Param(name = "id", value = "材料资源 ID")
    })
    public MaterialBuilder material(String id) {
        return material(id, null);
    }

    @Info(value = "快捷禁用某个已有材料（覆写其 JSON 并移除 ingredient，使其在游戏中停用）", params = {
            @Param(name = "id", value = "要禁用的材料 ID，如 irons_jewelry:copper")
    })
    public MaterialBuilder disableMaterial(String id) {
        return material(id, MaterialBuilder::disable);
    }

    @Info(value = "注册或覆写一个饰品部件（省略命名空间时默认归属 kubejs）", params = {
            @Param(name = "id", value = "部件资源 ID，如 mypack:royal_gem"),
            @Param(name = "configurator", value = "部件构建器配置回调")
    })
    public PartBuilder part(String id, Consumer<PartBuilder> configurator) {
        ResourceLocation rl = parseId(id);
        PartBuilder builder = this.parts.computeIfAbsent(rl, PartBuilder::new);
        if (configurator != null) {
            configurator.accept(builder);
        }
        return builder;
    }

    @Info(value = "获取或创建指定 ID 的饰品部件构建器（链式写法入口）", params = {
            @Param(name = "id", value = "部件资源 ID")
    })
    public PartBuilder part(String id) {
        return part(id, null);
    }

    @Info(value = "注册或覆写一个饰品图案蓝图（省略命名空间时默认归属 kubejs）", params = {
            @Param(name = "id", value = "图案资源 ID，如 mypack:thunder_signet"),
            @Param(name = "configurator", value = "图案构建器配置回调")
    })
    public PatternBuilder pattern(String id, Consumer<PatternBuilder> configurator) {
        ResourceLocation rl = parseId(id);
        PatternBuilder builder = this.patterns.computeIfAbsent(rl, PatternBuilder::new);
        if (configurator != null) {
            configurator.accept(builder);
        }
        return builder;
    }

    @Info(value = "获取或创建指定 ID 的饰品图案构建器（链式写法入口）", params = {
            @Param(name = "id", value = "图案资源 ID")
    })
    public PatternBuilder pattern(String id) {
        return pattern(id, null);
    }

    @ReturnsSelf
    @Info(value = "向指定珠宝材料标签追加材料条目（replace=false，与本体合并）", params = {
            @Param(name = "tagId", value = "材料标签 ID，如 irons_jewelry:metal、irons_jewelry:gem、irons_jewelry:jewelry_loot_blacklist"),
            @Param(name = "materialIds", value = "要加入该标签的材料 ID 或 #子标签列表")
    })
    public IronsJewelryRegisterEventJS addMaterialToTag(String tagId, String... materialIds) {
        ResourceLocation tag = parseTagId(tagId);
        Set<String> set = this.extraMaterialTags.computeIfAbsent(tag, k -> new LinkedHashSet<>());
        for (String mid : materialIds) {
            if (mid != null && !mid.isBlank()) {
                set.add(normalizeEntryOrTag(mid));
            }
        }
        return this;
    }

    @ReturnsSelf
    @Info(value = "向指定饰品图案标签追加图案条目（replace=false，与本体合并）", params = {
            @Param(name = "tagId", value = "图案标签 ID，如 irons_jewelry:generic_lootable、high_quality_lootable、trader_sellable"),
            @Param(name = "patternIds", value = "要加入该标签的图案 ID 或 #子标签列表")
    })
    public IronsJewelryRegisterEventJS addPatternToTag(String tagId, String... patternIds) {
        ResourceLocation tag = parseTagId(tagId);
        Set<String> set = this.extraPatternTags.computeIfAbsent(tag, k -> new LinkedHashSet<>());
        for (String pid : patternIds) {
            if (pid != null && !pid.isBlank()) {
                set.add(normalizeEntryOrTag(pid));
            }
        }
        return this;
    }

    @ReturnsSelf
    @Info(value = "快捷将指定材料加入随机战利品黑名单（#irons_jewelry:jewelry_loot_blacklist）", params = {
            @Param(name = "materialIds", value = "要屏蔽随机战利品生成的材料 ID 列表")
    })
    public IronsJewelryRegisterEventJS blacklistMaterialLoot(String... materialIds) {
        return addMaterialToTag("irons_jewelry:jewelry_loot_blacklist", materialIds);
    }

    @ReturnsSelf
    @Info(value = "开启后将最终生成的数据包 JSON 同步导出至 kubejs/exported/irons_jewelry_js/ 便于调试核对", params = {
            @Param(name = "enabled", value = "是否开启导出")
    })
    public IronsJewelryRegisterEventJS exportGeneratedJson(boolean enabled) {
        this.exportGeneratedJson = enabled;
        return this;
    }

    @HideFromJS
    public boolean isExportGeneratedJson() {
        return this.exportGeneratedJson;
    }

    @HideFromJS
    public boolean isEmpty() {
        return this.materials.isEmpty()
                && this.parts.isEmpty()
                && this.patterns.isEmpty()
                && this.extraMaterialTags.isEmpty()
                && this.extraPatternTags.isEmpty();
    }

    // 将本事件收集的所有数据包 JSON 与标签写入 KubeJS 虚拟数据包（AFTER_MODS 高优先级，支持覆盖本体配置）
    @HideFromJS
    public void emitData(KubeDataGenerator generator, boolean emitCustomCurioTags) {
        Map<ResourceLocation, JsonObject> emittedJsons = new LinkedHashMap<>();

        for (MaterialBuilder mb : this.materials.values()) {
            ResourceLocation dataPath = ResourceLocation.fromNamespaceAndPath(
                    mb.getId().getNamespace(),
                    "irons_jewelry/material/" + mb.getId().getPath()
            );
            JsonObject json = mb.buildJson();
            generator.json(dataPath, json);
            emittedJsons.put(dataPath, json);
        }

        for (PartBuilder pb : this.parts.values()) {
            ResourceLocation dataPath = ResourceLocation.fromNamespaceAndPath(
                    pb.getId().getNamespace(),
                    "irons_jewelry/part/" + pb.getId().getPath()
            );
            JsonObject json = pb.buildJson();
            generator.json(dataPath, json);
            emittedJsons.put(dataPath, json);
        }

        for (PatternBuilder ptb : this.patterns.values()) {
            ResourceLocation dataPath = ResourceLocation.fromNamespaceAndPath(
                    ptb.getId().getNamespace(),
                    "irons_jewelry/pattern/" + ptb.getId().getPath()
            );
            JsonObject json = ptb.buildJson();
            generator.json(dataPath, json);
            emittedJsons.put(dataPath, json);
        }

        // 汇总材料标签并输出（replace=false，自动与本体及其他数据包合并）
        Map<ResourceLocation, Set<String>> mergedMaterialTags = new LinkedHashMap<>();
        for (MaterialBuilder mb : this.materials.values()) {
            for (ResourceLocation tagId : mb.getMaterialTags()) {
                mergedMaterialTags.computeIfAbsent(tagId, k -> new LinkedHashSet<>()).add(mb.getId().toString());
            }
        }
        this.extraMaterialTags.forEach((tagId, values) ->
                mergedMaterialTags.computeIfAbsent(tagId, k -> new LinkedHashSet<>()).addAll(values)
        );
        for (Map.Entry<ResourceLocation, Set<String>> entry : mergedMaterialTags.entrySet()) {
            ResourceLocation tagPath = ResourceLocation.fromNamespaceAndPath(
                    entry.getKey().getNamespace(),
                    "tags/irons_jewelry/material/" + entry.getKey().getPath()
            );
            JsonObject tagJson = JsonMergeUtil.buildTagJson(new ArrayList<>(entry.getValue()), false);
            generator.json(tagPath, tagJson);
            emittedJsons.put(tagPath, tagJson);
        }

        // 汇总图案标签并输出
        Map<ResourceLocation, Set<String>> mergedPatternTags = new LinkedHashMap<>();
        for (PatternBuilder ptb : this.patterns.values()) {
            for (ResourceLocation tagId : ptb.getPatternTags()) {
                mergedPatternTags.computeIfAbsent(tagId, k -> new LinkedHashSet<>()).add(ptb.getId().toString());
            }
        }
        this.extraPatternTags.forEach((tagId, values) ->
                mergedPatternTags.computeIfAbsent(tagId, k -> new LinkedHashSet<>()).addAll(values)
        );
        for (Map.Entry<ResourceLocation, Set<String>> entry : mergedPatternTags.entrySet()) {
            ResourceLocation tagPath = ResourceLocation.fromNamespaceAndPath(
                    entry.getKey().getNamespace(),
                    "tags/irons_jewelry/pattern/" + entry.getKey().getPath()
            );
            JsonObject tagJson = JsonMergeUtil.buildTagJson(new ArrayList<>(entry.getValue()), false);
            generator.json(tagPath, tagJson);
            emittedJsons.put(tagPath, tagJson);
        }

        // 为自定义饰品物品自动生成 Curios 栏位标签（data/curios/tags/item/<slot>.json）
        if (emitCustomCurioTags) {
            Map<String, List<String>> curioSlotItems = new LinkedHashMap<>();
            for (JewelryItemBuilder builder : JewelryItemBuilder.registeredBuilders()) {
                if (builder.isAutoCurioTag()) {
                    curioSlotItems.computeIfAbsent(builder.getCurioSlot(), k -> new ArrayList<>())
                            .add(builder.id.toString());
                }
            }
            for (Map.Entry<String, List<String>> entry : curioSlotItems.entrySet()) {
                ResourceLocation curioTagPath = ResourceLocation.fromNamespaceAndPath(
                        "curios",
                        "tags/item/" + entry.getKey()
                );
                JsonObject tagJson = JsonMergeUtil.buildTagJson(entry.getValue(), false);
                generator.json(curioTagPath, tagJson);
                emittedJsons.put(curioTagPath, tagJson);
            }
        }

        if (this.exportGeneratedJson && !emittedJsons.isEmpty()) {
            exportJsonsToDisk(emittedJsons);
        }

        if (!emittedJsons.isEmpty()) {
            IronsJewelryJS.LOGGER.info(
                    "[IronsJewelryJS] 已向数据包写入 {} 个材料、{} 个部件、{} 个图案及 {} 个标签文件",
                    this.materials.size(),
                    this.parts.size(),
                    this.patterns.size(),
                    mergedMaterialTags.size() + mergedPatternTags.size()
            );
        }
    }

    // 输出由 .color(...) / .paletteColors(...) 自动生成的 7×1 动态调色板 PNG
    @HideFromJS
    public void emitAssets(KubeAssetGenerator generator) {
        int paletteCount = 0;
        for (MaterialBuilder mb : this.materials.values()) {
            LoadedTexture palette = mb.getGeneratedPalette();
            if (palette != null) {
                generator.texture(mb.getPaletteLocation(), palette);
                paletteCount++;
            }
        }
        if (paletteCount > 0) {
            IronsJewelryJS.LOGGER.info("[IronsJewelryJS] 已动态生成 {} 张 7×1 珠宝材质调色板贴图", paletteCount);
        }
    }

    // 输出脚本内联声明的全部语言翻译条目（直接写入 LangKubeEvent.Key，避免 KubeJS 仅以 en_us 触发一次时丢失 zh_cn 等非英文语言）
    @HideFromJS
    public void emitLang(LangKubeEvent event) {
        applyLangMap(event, this.materials.values().stream().map(MaterialBuilder::getLangEntries).toList());
        applyLangMap(event, this.parts.values().stream().map(PartBuilder::getLangEntries).toList());
        applyLangMap(event, this.patterns.values().stream().map(PatternBuilder::getLangEntries).toList());
    }

    private static void applyLangMap(LangKubeEvent event, List<Map<String, Map<String, String>>> sources) {
        for (Map<String, Map<String, String>> table : sources) {
            for (Map.Entry<String, Map<String, String>> langEntry : table.entrySet()) {
                String langCode = langEntry.getKey();
                Map<String, String> entries = langEntry.getValue();
                if (langCode == null || langCode.isBlank() || entries == null || entries.isEmpty()) {
                    continue;
                }
                entries.forEach((key, value) ->
                        event.map().put(new LangKubeEvent.Key(IronsJewelryJS.MOD_ID, langCode, key), value)
                );
            }
        }
    }

    private static void exportJsonsToDisk(Map<ResourceLocation, JsonObject> jsons) {
        Path root = KubeJSPaths.DIRECTORY.resolve("exported").resolve(IronsJewelryJS.MOD_ID);
        for (Map.Entry<ResourceLocation, JsonObject> entry : jsons.entrySet()) {
            ResourceLocation id = entry.getKey();
            Path target = root.resolve("data").resolve(id.getNamespace()).resolve(id.getPath() + ".json");
            try {
                Files.createDirectories(target.getParent());
                Files.writeString(target, PRETTY_GSON.toJson(entry.getValue()) + System.lineSeparator(), StandardCharsets.UTF_8);
            } catch (IOException e) {
                IronsJewelryJS.LOGGER.warn("[IronsJewelryJS] 导出调试 JSON 失败：{}", target, e);
            }
        }
    }

    private static ResourceLocation parseId(String raw) {
        String clean = raw == null ? "kubejs:unnamed" : raw.trim();
        if (!clean.contains(":")) {
            clean = "kubejs:" + clean;
        }
        ResourceLocation parsed = ResourceLocation.tryParse(clean);
        if (parsed == null) {
            throw new IllegalArgumentException("无效的资源 ID：" + raw);
        }
        return parsed;
    }

    private static ResourceLocation parseTagId(String raw) {
        String clean = raw == null ? "" : raw.trim();
        if (clean.startsWith("#")) {
            clean = clean.substring(1);
        }
        if (!clean.contains(":")) {
            clean = "irons_jewelry:" + clean;
        }
        ResourceLocation parsed = ResourceLocation.tryParse(clean);
        if (parsed == null) {
            throw new IllegalArgumentException("无效的标签 ID：" + raw);
        }
        return parsed;
    }

    private static String normalizeEntryOrTag(String raw) {
        String clean = raw.trim();
        if (clean.startsWith("#")) {
            String inner = clean.substring(1);
            return inner.contains(":") ? clean : "#irons_jewelry:" + inner;
        }
        return clean.contains(":") ? clean : "irons_jewelry:" + clean;
    }
}
