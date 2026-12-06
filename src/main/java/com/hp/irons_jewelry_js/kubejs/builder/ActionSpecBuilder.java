package com.hp.irons_jewelry_js.kubejs.builder;

import com.google.gson.JsonObject;
import com.hp.irons_jewelry_js.util.JsonMergeUtil;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.latvian.mods.rhino.util.ReturnsSelf;

import java.util.LinkedHashMap;
import java.util.Map;

// 珠宝触发动作构建器：封装本体 8 种内置动作与 irons_jewelry_js:script 自定义脚本动作的链式声明。
@ReturnsSelf
@Info("珠宝触发动作构建器：配置本体 8 种内置动作或 irons_jewelry_js:script 自定义 KubeJS 脚本动作。")
public class ActionSpecBuilder {
    private boolean targetSelf = false;
    private JsonObject actionJson = new JsonObject();
    private final Map<String, String> scriptExtra = new LinkedHashMap<>();
    private boolean isScriptAction = false;
    private String scriptDefaultLangEn;
    private String scriptDefaultLangZh;
    private String scriptTooltipKey;

    @HideFromJS
    public ActionSpecBuilder() {
    }

    @HideFromJS
    public static JsonObject scalar(double base, double scalar) {
        JsonObject obj = new JsonObject();
        obj.addProperty("base", base);
        obj.addProperty("scalar", scalar);
        return obj;
    }

    @HideFromJS
    public static JsonObject scalar(double base, double scalar, Double min, Double max) {
        JsonObject obj = scalar(base, scalar);
        if (min != null) {
            obj.addProperty("min", min);
        }
        if (max != null) {
            obj.addProperty("max", max);
        }
        return obj;
    }

    @Info("将动作作用目标设为佩戴者自身")
    public ActionSpecBuilder targetSelf() {
        this.targetSelf = true;
        return this;
    }

    @Info(value = "显式指定动作是否作用于佩戴者自身", params = {
            @Param(name = "targetSelf", value = "true 为佩戴者自身，false 为交互对方实体")
    })
    public ActionSpecBuilder targetSelf(boolean targetSelf) {
        this.targetSelf = targetSelf;
        return this;
    }

    @Info("将动作作用目标设为交互对方实体（如被攻击目标或攻击者）")
    public ActionSpecBuilder targetOther() {
        this.targetSelf = false;
        return this;
    }

    @Info(value = "点燃目标动作（irons_jewelry:ignite，固定时长）", params = {
            @Param(name = "baseTicks", value = "点燃持续 ticks")
    })
    public ActionSpecBuilder ignite(double baseTicks) {
        return ignite(baseTicks, 0.0D);
    }

    @Info(value = "点燃目标动作（irons_jewelry:ignite，随品质缩放）", params = {
            @Param(name = "baseTicks", value = "基础点燃 ticks"),
            @Param(name = "scalarTicks", value = "每单位品质增加的 ticks")
    })
    public ActionSpecBuilder ignite(double baseTicks, double scalarTicks) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "irons_jewelry:ignite");
        obj.add("tickDuration", scalar(baseTicks, scalarTicks));
        this.actionJson = obj;
        this.isScriptAction = false;
        return this;
    }

    @Info(value = "击退目标动作（irons_jewelry:knockback，固定强度）", params = {
            @Param(name = "baseStrength", value = "基础击退强度")
    })
    public ActionSpecBuilder knockback(double baseStrength) {
        return knockback(baseStrength, 0.0D);
    }

    @Info(value = "击退目标动作（irons_jewelry:knockback，随品质缩放）", params = {
            @Param(name = "baseStrength", value = "基础击退强度"),
            @Param(name = "scalarStrength", value = "每单位品质增加的击退强度")
    })
    public ActionSpecBuilder knockback(double baseStrength, double scalarStrength) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "irons_jewelry:knockback");
        obj.add("strength", scalar(baseStrength, scalarStrength));
        this.actionJson = obj;
        this.isScriptAction = false;
        return this;
    }

    @Info(value = "治疗动作（irons_jewelry:heal，自动指向佩戴者自身，固定治疗量）", params = {
            @Param(name = "baseAmount", value = "基础生命恢复量")
    })
    public ActionSpecBuilder heal(double baseAmount) {
        return heal(baseAmount, 0.0D);
    }

    @Info(value = "治疗动作（irons_jewelry:heal，自动指向佩戴者自身，随品质缩放）", params = {
            @Param(name = "baseAmount", value = "基础生命恢复量"),
            @Param(name = "scalarAmount", value = "每单位品质增加的恢复量")
    })
    public ActionSpecBuilder heal(double baseAmount, double scalarAmount) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "irons_jewelry:heal");
        obj.add("amount", scalar(baseAmount, scalarAmount));
        this.actionJson = obj;
        this.targetSelf = true;
        this.isScriptAction = false;
        return this;
    }

    @Info(value = "冻结目标动作（irons_jewelry:apply_freeze，固定冰冻 ticks）", params = {
            @Param(name = "baseTicks", value = "基础冰冻 ticks")
    })
    public ActionSpecBuilder applyFreeze(double baseTicks) {
        return applyFreeze(baseTicks, 0.0D);
    }

    @Info(value = "冻结目标动作（irons_jewelry:apply_freeze，随品质缩放）", params = {
            @Param(name = "baseTicks", value = "基础冰冻 ticks"),
            @Param(name = "scalarTicks", value = "每单位品质增加的冰冻 ticks")
    })
    public ActionSpecBuilder applyFreeze(double baseTicks, double scalarTicks) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "irons_jewelry:apply_freeze");
        obj.add("amount", scalar(baseTicks, scalarTicks));
        this.actionJson = obj;
        this.isScriptAction = false;
        return this;
    }

    @Info(value = "造成指定伤害类型伤害（irons_jewelry:apply_damage）", params = {
            @Param(name = "baseAmount", value = "基础伤害值"),
            @Param(name = "scalarAmount", value = "每单位品质增加的伤害"),
            @Param(name = "damageType", value = "伤害类型 ID（传空默认 minecraft:thorns）")
    })
    public ActionSpecBuilder applyDamage(double baseAmount, double scalarAmount, String damageType) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "irons_jewelry:apply_damage");
        obj.add("amount", scalar(baseAmount, scalarAmount));
        obj.addProperty("damageType", damageType == null || damageType.isBlank() ? "minecraft:thorns" : damageType);
        this.actionJson = obj;
        this.isScriptAction = false;
        return this;
    }

    @Info(value = "施加状态效果动作（irons_jewelry:apply_effect）", params = {
            @Param(name = "effectId", value = "药水效果 ID，如 minecraft:weakness"),
            @Param(name = "durationBase", value = "基础持续 ticks"),
            @Param(name = "durationScalar", value = "每单位品质增加的持续 ticks"),
            @Param(name = "ampBase", value = "基础效果等级（0 为 I 级）"),
            @Param(name = "ampScalar", value = "每单位品质增加的效果等级")
    })
    public ActionSpecBuilder applyEffect(String effectId, double durationBase, double durationScalar, double ampBase, double ampScalar) {
        return applyEffect(effectId, durationBase, durationScalar, ampBase, ampScalar, null);
    }

    @Info(value = "施加带等级上限的状态效果动作（irons_jewelry:apply_effect）", params = {
            @Param(name = "effectId", value = "药水效果 ID"),
            @Param(name = "durationBase", value = "基础持续 ticks"),
            @Param(name = "durationScalar", value = "每单位品质增加的持续 ticks"),
            @Param(name = "ampBase", value = "基础效果等级"),
            @Param(name = "ampScalar", value = "每单位品质增加的效果等级"),
            @Param(name = "maxAmp", value = "最大等级上限（可传 null 不限制）")
    })
    public ActionSpecBuilder applyEffect(String effectId, double durationBase, double durationScalar, double ampBase, double ampScalar, Double maxAmp) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "irons_jewelry:apply_effect");
        obj.addProperty("effect", effectId);
        obj.add("duration", scalar(durationBase, durationScalar));
        obj.add("amplifier", scalar(ampBase, ampScalar, null, maxAmp));
        this.actionJson = obj;
        this.isScriptAction = false;
        return this;
    }

    @Info(value = "引发不破坏方块、不伤及自身的爆炸动作（irons_jewelry:explode）", params = {
            @Param(name = "radiusBase", value = "基础爆炸半径"),
            @Param(name = "radiusScalar", value = "每单位品质增加的爆炸半径")
    })
    public ActionSpecBuilder explode(double radiusBase, double radiusScalar) {
        return explode(radiusBase, radiusScalar, false, "none", 1.0D);
    }

    @Info(value = "引发完整自定义爆炸动作（irons_jewelry:explode）", params = {
            @Param(name = "radiusBase", value = "基础爆炸半径"),
            @Param(name = "radiusScalar", value = "每单位品质增加的半径"),
            @Param(name = "affectSelf", value = "是否伤及佩戴者自身"),
            @Param(name = "blockInteraction", value = "方块交互模式：none / block / mob / tnt / trigger"),
            @Param(name = "knockbackMultiplier", value = "爆炸击退倍率")
    })
    public ActionSpecBuilder explode(double radiusBase, double radiusScalar, boolean affectSelf, String blockInteraction, double knockbackMultiplier) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "irons_jewelry:explode");
        obj.add("radius", scalar(radiusBase, radiusScalar));
        obj.addProperty("affect_self", affectSelf);
        obj.addProperty("block_interaction", blockInteraction == null || blockInteraction.isBlank() ? "none" : blockInteraction);
        obj.add("knockback_multiplier", scalar(knockbackMultiplier, 0.0D));
        this.actionJson = obj;
        this.isScriptAction = false;
        return this;
    }

    @Info(value = "概率掉落/生成物品动作（irons_jewelry:create_items）", params = {
            @Param(name = "itemId", value = "掉落物品 ID"),
            @Param(name = "minCount", value = "最小生成数量"),
            @Param(name = "maxCount", value = "最大生成数量"),
            @Param(name = "chanceBase", value = "基础触发概率（0.01 ~ 1.0）"),
            @Param(name = "chanceScalar", value = "每单位品质增加的触发概率"),
            @Param(name = "soundId", value = "触发时播放的音效 ID（可传 null）")
    })
    public ActionSpecBuilder createItems(String itemId, double minCount, double maxCount, double chanceBase, double chanceScalar, String soundId) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "irons_jewelry:create_items");
        obj.addProperty("item", itemId);
        obj.add("minCount", scalar(minCount, 0.0D));
        obj.add("maxCount", scalar(maxCount, 0.0D));
        obj.add("chance", scalar(chanceBase, chanceScalar, 0.01D, 1.0D));
        if (soundId != null && !soundId.isBlank()) {
            obj.addProperty("sound", soundId);
        }
        this.actionJson = obj;
        this.isScriptAction = false;
        return this;
    }

    @Info(value = "绑定自定义 KubeJS 脚本触发动作（irons_jewelry_js:script，配合 server_scripts 的 IronsJewelryEvents.action 监听）", params = {
            @Param(name = "actionId", value = "自定义动作 ID，如 mypack:chain_lightning")
    })
    public ActionSpecBuilder script(String actionId) {
        return script(actionId, 1.0D, 0.0D, null);
    }

    @Info(value = "绑定带品质缩放数值的自定义 KubeJS 脚本触发动作（irons_jewelry_js:script）", params = {
            @Param(name = "actionId", value = "自定义动作 ID"),
            @Param(name = "baseValue", value = "基础数值（event.value = baseValue + scalarValue * quality）"),
            @Param(name = "scalarValue", value = "品质缩放系数")
    })
    public ActionSpecBuilder script(String actionId, double baseValue, double scalarValue) {
        return script(actionId, baseValue, scalarValue, null);
    }

    @Info(value = "绑定完整自定义 KubeJS 脚本触发动作（支持显式指定提示翻译键）", params = {
            @Param(name = "actionId", value = "自定义动作 ID"),
            @Param(name = "baseValue", value = "基础数值"),
            @Param(name = "scalarValue", value = "品质缩放系数"),
            @Param(name = "tooltipKey", value = "饰品提示栏翻译键（支持 %s 占位符，传 null 自动生成）")
    })
    public ActionSpecBuilder script(String actionId, double baseValue, double scalarValue, String tooltipKey) {
        JsonObject obj = new JsonObject();
        obj.addProperty("type", "irons_jewelry_js:script");
        obj.addProperty("id", actionId);
        obj.add("value", scalar(baseValue, scalarValue));
        if (tooltipKey != null && !tooltipKey.isBlank()) {
            obj.addProperty("tooltip", tooltipKey);
            this.scriptTooltipKey = tooltipKey;
        } else {
            this.scriptTooltipKey = deriveDefaultTooltipKey(actionId);
        }
        this.actionJson = obj;
        this.isScriptAction = true;
        return this;
    }

    @Info(value = "为自定义脚本动作附加额外键值参数（在 IronsJewelryEvents.action 中通过 event.getExtra / getExtraDouble / getExtraInt 读取）", params = {
            @Param(name = "key", value = "参数键名"),
            @Param(name = "value", value = "参数值（将转为字符串传递）")
    })
    public ActionSpecBuilder extra(String key, Object value) {
        if (key != null && !key.isBlank() && value != null) {
            this.scriptExtra.put(key, String.valueOf(value));
        }
        return this;
    }

    @Info(value = "为自定义脚本动作内联写入默认英文饰品提示文案（支持 %s 格式化数值）", params = {
            @Param(name = "enUs", value = "英文提示文本")
    })
    public ActionSpecBuilder tooltipText(String enUs) {
        this.scriptDefaultLangEn = enUs;
        return this;
    }

    @Info(value = "为自定义脚本动作内联写入中英文饰品提示文案（支持 %s 格式化数值）", params = {
            @Param(name = "enUs", value = "英文提示文本"),
            @Param(name = "zhCn", value = "简体中文提示文本")
    })
    public ActionSpecBuilder tooltipText(String enUs, String zhCn) {
        this.scriptDefaultLangEn = enUs;
        this.scriptDefaultLangZh = zhCn;
        return this;
    }

    @Info(value = "直接传入原始 IAction JSON 对象（兜底兼容第三方附属新增动作类型）", params = {
            @Param(name = "jsonLike", value = "原始动作 JSON 对象或字符串")
    })
    public ActionSpecBuilder rawAction(Object jsonLike) {
        if (JsonMergeUtil.toJsonElement(jsonLike) instanceof JsonObject obj) {
            this.actionJson = obj;
            this.isScriptAction = false;
        }
        return this;
    }

    @HideFromJS
    public void collectLangEntries(Map<String, Map<String, String>> langTable) {
        if (!this.isScriptAction || this.scriptTooltipKey == null) {
            return;
        }
        if (this.scriptDefaultLangEn != null && !this.scriptDefaultLangEn.isBlank()) {
            langTable.computeIfAbsent("en_us", k -> new LinkedHashMap<>()).put(this.scriptTooltipKey, this.scriptDefaultLangEn);
        }
        if (this.scriptDefaultLangZh != null && !this.scriptDefaultLangZh.isBlank()) {
            langTable.computeIfAbsent("zh_cn", k -> new LinkedHashMap<>()).put(this.scriptTooltipKey, this.scriptDefaultLangZh);
        }
    }

    @HideFromJS
    public JsonObject toParameterJson() {
        JsonObject actionCopy = this.actionJson.deepCopy();
        if (this.isScriptAction && !this.scriptExtra.isEmpty()) {
            JsonObject extraObj = new JsonObject();
            this.scriptExtra.forEach(extraObj::addProperty);
            actionCopy.add("extra", extraObj);
        }
        JsonObject param = new JsonObject();
        param.add("action", actionCopy);
        param.addProperty("targetSelf", this.targetSelf);
        return param;
    }

    private static String deriveDefaultTooltipKey(String actionId) {
        String normalized = actionId == null ? "custom" : actionId.trim();
        int colon = normalized.indexOf(':');
        if (colon > 0) {
            return "action." + normalized.substring(0, colon) + "." + normalized.substring(colon + 1).replace('/', '.');
        }
        return "action.kubejs." + normalized.replace('/', '.');
    }
}
