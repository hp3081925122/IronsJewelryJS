package com.hp.irons_jewelry_js.kubejs.builder;

import com.google.gson.JsonObject;
import com.hp.irons_jewelry_js.util.JsonMergeUtil;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.latvian.mods.rhino.util.ReturnsSelf;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Consumer;

// 图案单条加成构建器：配置 BonusType、品质倍率、冷却以及可选固定覆盖参数（parameterValue）。
@ReturnsSelf
@Info("图案单条词条构建器：配置品质倍率、冷却时间（支持随品质缩放）与固定覆盖参数。")
public class BonusSpecBuilder {
    private final String bonusType;
    @Nullable
    private Double qualityMultiplier;
    @Nullable
    private JsonObject cooldown;
    private final JsonObject parameterValue = new JsonObject();
    private final Map<String, Map<String, String>> langTable;

    @HideFromJS
    public BonusSpecBuilder(String bonusType, Map<String, Map<String, String>> langTable) {
        this.bonusType = bonusType.contains(":") ? bonusType : "irons_jewelry:" + bonusType;
        this.langTable = langTable;
    }

    @Info(value = "设置该词条的独立品质倍率", params = {
            @Param(name = "multiplier", value = "品质倍率系数")
    })
    public BonusSpecBuilder qualityMultiplier(double multiplier) {
        this.qualityMultiplier = multiplier;
        return this;
    }

    @Info(value = "设置固定冷却时间（ticks）", params = {
            @Param(name = "baseTicks", value = "基础冷却 ticks")
    })
    public BonusSpecBuilder cooldown(double baseTicks) {
        return cooldown(baseTicks, 0.0D);
    }

    @Info(value = "设置随品质线性缩放的冷却时间（baseTicks + scalarTicks * quality）", params = {
            @Param(name = "baseTicks", value = "基础冷却 ticks"),
            @Param(name = "scalarTicks", value = "品质缩放系数（负数表示高品质冷却更短）")
    })
    public BonusSpecBuilder cooldown(double baseTicks, double scalarTicks) {
        this.cooldown = ActionSpecBuilder.scalar(baseTicks, scalarTicks);
        return this;
    }

    @Info(value = "设置带上下限夹逼的品质缩放冷却时间", params = {
            @Param(name = "baseTicks", value = "基础冷却 ticks"),
            @Param(name = "scalarTicks", value = "品质缩放系数"),
            @Param(name = "minTicks", value = "最小冷却下限（可传 null）"),
            @Param(name = "maxTicks", value = "最大冷却上限（可传 null）")
    })
    public BonusSpecBuilder cooldown(double baseTicks, double scalarTicks, Double minTicks, Double maxTicks) {
        this.cooldown = ActionSpecBuilder.scalar(baseTicks, scalarTicks, minTicks, maxTicks);
        return this;
    }

    @Info(value = "固定覆写该词条的属性参数（不随材料变化）", params = {
            @Param(name = "attributeId", value = "实体属性 ID"),
            @Param(name = "amount", value = "加成数值"),
            @Param(name = "operation", value = "运算方式：add_value / add_multiplied_base / add_multiplied_total")
    })
    public BonusSpecBuilder overrideAttribute(String attributeId, double amount, String operation) {
        JsonObject obj = new JsonObject();
        obj.addProperty("attribute", attributeId);
        obj.addProperty("amount", amount);
        obj.addProperty("operation", MaterialBuilder.normalizeOperation(operation));
        this.parameterValue.add("irons_jewelry:attribute", obj);
        return this;
    }

    @Info(value = "固定覆写该词条的正面药水效果参数", params = {
            @Param(name = "effectId", value = "状态效果 ID")
    })
    public BonusSpecBuilder overridePositiveEffect(String effectId) {
        JsonObject obj = new JsonObject();
        obj.addProperty("effect", effectId);
        this.parameterValue.add("irons_jewelry:positive_effect", obj);
        return this;
    }

    @Info(value = "固定覆写该词条的负面药水效果参数", params = {
            @Param(name = "effectId", value = "状态效果 ID")
    })
    public BonusSpecBuilder overrideNegativeEffect(String effectId) {
        JsonObject obj = new JsonObject();
        obj.addProperty("effect", effectId);
        this.parameterValue.add("irons_jewelry:negative_effect", obj);
        return this;
    }

    @Info(value = "固定覆写该词条的触发动作（支持内置动作与自定义 JS 脚本动作）", params = {
            @Param(name = "configurator", value = "动作构建器配置回调")
    })
    public BonusSpecBuilder overrideAction(Consumer<ActionSpecBuilder> configurator) {
        ActionSpecBuilder builder = new ActionSpecBuilder();
        if (configurator != null) {
            configurator.accept(builder);
        }
        this.parameterValue.add("irons_jewelry:action", builder.toParameterJson());
        builder.collectLangEntries(this.langTable);
        return this;
    }

    @Info(value = "固定覆写任意自定义参数类型（兼容第三方附属）", params = {
            @Param(name = "parameterTypeId", value = "参数类型 ID"),
            @Param(name = "jsonLike", value = "参数 JSON 对象或字符串")
    })
    public BonusSpecBuilder overrideParameter(String parameterTypeId, Object jsonLike) {
        if (parameterTypeId != null && !parameterTypeId.isBlank()) {
            this.parameterValue.add(parameterTypeId.trim(), JsonMergeUtil.toJsonElement(jsonLike));
        }
        return this;
    }

    @HideFromJS
    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        obj.addProperty("bonusType", this.bonusType);
        if (this.qualityMultiplier != null) {
            obj.addProperty("qualityMultiplier", this.qualityMultiplier);
        }
        if (this.cooldown != null) {
            obj.add("cooldown", this.cooldown.deepCopy());
        }
        if (!this.parameterValue.isEmpty()) {
            obj.add("parameterValue", this.parameterValue.deepCopy());
        }
        return obj;
    }
}
