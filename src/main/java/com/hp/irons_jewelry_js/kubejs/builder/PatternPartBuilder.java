package com.hp.irons_jewelry_js.kubejs.builder;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.latvian.mods.rhino.util.ReturnsSelf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

// 图案中的单个部件槽配置：设置部件 ID、消耗数量、绘制顺序以及挂载的各类加成词条。
@ReturnsSelf
@Info("图案单部件槽位构建器：设置材料消耗、图层绘制顺序并挂载加成词条。")
public class PatternPartBuilder {
    private final String partId;
    private int materialCost;
    private int drawOrder;
    private final List<BonusSpecBuilder> bonuses = new ArrayList<>();
    private final Map<String, Map<String, String>> langTable;

    @HideFromJS
    public PatternPartBuilder(String partId, int materialCost, int drawOrder, Map<String, Map<String, String>> langTable) {
        this.partId = partId.contains(":") ? partId : "irons_jewelry:" + partId;
        this.materialCost = Math.max(1, materialCost);
        this.drawOrder = drawOrder;
        this.langTable = langTable;
    }

    @Info(value = "修改该部件打造时消耗的材料数量（至少为 1）", params = {
            @Param(name = "materialCost", value = "材料消耗数量")
    })
    public PatternPartBuilder cost(int materialCost) {
        this.materialCost = Math.max(1, materialCost);
        return this;
    }

    @Info(value = "设置动态渲染合图时的绘制顺序（数值越大越靠上层）", params = {
            @Param(name = "drawOrder", value = "绘制顺序整数")
    })
    public PatternPartBuilder drawOrder(int drawOrder) {
        this.drawOrder = drawOrder;
        return this;
    }

    @Info("挂载属性加成词条（irons_jewelry:attribute_bonus）")
    public PatternPartBuilder attributeBonus() {
        return bonus("irons_jewelry:attribute_bonus", null);
    }

    @Info(value = "挂载带独立品质倍率的属性加成词条（irons_jewelry:attribute_bonus）", params = {
            @Param(name = "qualityMultiplier", value = "词条独立品质倍率")
    })
    public PatternPartBuilder attributeBonus(double qualityMultiplier) {
        return bonus("irons_jewelry:attribute_bonus", b -> b.qualityMultiplier(qualityMultiplier));
    }

    @Info("挂载药水效果免疫词条（irons_jewelry:effect_immunity_bonus）")
    public PatternPartBuilder effectImmunity() {
        return bonus("irons_jewelry:effect_immunity_bonus", null);
    }

    @Info(value = "挂载命中附加药水效果词条（irons_jewelry:effect_on_hit_bonus）", params = {
            @Param(name = "cooldownBase", value = "基础冷却时间（ticks）"),
            @Param(name = "cooldownScalar", value = "每单位品质的冷却变化量（通常为负数）")
    })
    public PatternPartBuilder effectOnHit(double cooldownBase, double cooldownScalar) {
        return bonus("irons_jewelry:effect_on_hit_bonus", b -> b.cooldown(cooldownBase, cooldownScalar));
    }

    @Info(value = "挂载近战攻击触发动作词条（irons_jewelry:on_attack_bonus）", params = {
            @Param(name = "cooldownBase", value = "基础冷却时间（ticks）"),
            @Param(name = "cooldownScalar", value = "每单位品质的冷却变化量")
    })
    public PatternPartBuilder onAttack(double cooldownBase, double cooldownScalar) {
        return bonus("irons_jewelry:on_attack_bonus", b -> b.cooldown(cooldownBase, cooldownScalar));
    }

    @Info(value = "挂载近战攻击触发动作词条并精细配置冷却/品质/覆盖动作", params = {
            @Param(name = "configurator", value = "词条构建器配置回调")
    })
    public PatternPartBuilder onAttack(Consumer<BonusSpecBuilder> configurator) {
        return bonus("irons_jewelry:on_attack_bonus", configurator);
    }

    @Info(value = "挂载受击反击触发动作词条（irons_jewelry:on_take_damage_bonus）", params = {
            @Param(name = "cooldownBase", value = "基础冷却时间（ticks）"),
            @Param(name = "cooldownScalar", value = "每单位品质的冷却变化量")
    })
    public PatternPartBuilder onTakeDamage(double cooldownBase, double cooldownScalar) {
        return bonus("irons_jewelry:on_take_damage_bonus", b -> b.cooldown(cooldownBase, cooldownScalar));
    }

    @Info(value = "挂载受击触发动作词条并精细配置冷却/品质/覆盖动作", params = {
            @Param(name = "configurator", value = "词条构建器配置回调")
    })
    public PatternPartBuilder onTakeDamage(Consumer<BonusSpecBuilder> configurator) {
        return bonus("irons_jewelry:on_take_damage_bonus", configurator);
    }

    @Info(value = "挂载投射物命中触发动作词条（irons_jewelry:on_projectile_hit_bonus）", params = {
            @Param(name = "cooldownBase", value = "基础冷却时间（ticks）"),
            @Param(name = "cooldownScalar", value = "每单位品质的冷却变化量")
    })
    public PatternPartBuilder onProjectileHit(double cooldownBase, double cooldownScalar) {
        return bonus("irons_jewelry:on_projectile_hit_bonus", b -> b.cooldown(cooldownBase, cooldownScalar));
    }

    @Info(value = "挂载投射物命中触发动作词条并精细配置冷却/品质/覆盖动作", params = {
            @Param(name = "configurator", value = "词条构建器配置回调")
    })
    public PatternPartBuilder onProjectileHit(Consumer<BonusSpecBuilder> configurator) {
        return bonus("irons_jewelry:on_projectile_hit_bonus", configurator);
    }

    @Info(value = "挂载举盾格挡触发动作词条（irons_jewelry:on_shield_block_bonus）", params = {
            @Param(name = "cooldownBase", value = "基础冷却时间（ticks）"),
            @Param(name = "cooldownScalar", value = "每单位品质的冷却变化量")
    })
    public PatternPartBuilder onShieldBlock(double cooldownBase, double cooldownScalar) {
        return bonus("irons_jewelry:on_shield_block_bonus", b -> b.cooldown(cooldownBase, cooldownScalar));
    }

    @Info(value = "挂载举盾格挡触发动作词条并精细配置冷却/品质/覆盖动作", params = {
            @Param(name = "configurator", value = "词条构建器配置回调")
    })
    public PatternPartBuilder onShieldBlock(Consumer<BonusSpecBuilder> configurator) {
        return bonus("irons_jewelry:on_shield_block_bonus", configurator);
    }

    @Info("挂载猪灵中立词条（irons_jewelry:piglin_neutral_bonus）")
    public PatternPartBuilder piglinNeutral() {
        return bonus("irons_jewelry:piglin_neutral_bonus", null);
    }

    @Info("挂载村民交易折扣词条（irons_jewelry:trade_discount_bonus）")
    public PatternPartBuilder tradeDiscount() {
        return bonus("irons_jewelry:trade_discount_bonus", null);
    }

    @Info(value = "挂载指定 BonusType ID 的加成词条（无附加配置）", params = {
            @Param(name = "bonusTypeId", value = "BonusType ID（省略命名空间默认 irons_jewelry）")
    })
    public PatternPartBuilder bonus(String bonusTypeId) {
        return bonus(bonusTypeId, null);
    }

    @Info(value = "挂载指定 BonusType ID 的加成词条并通过回调配置细节", params = {
            @Param(name = "bonusTypeId", value = "BonusType ID（省略命名空间默认 irons_jewelry）"),
            @Param(name = "configurator", value = "词条配置回调")
    })
    public PatternPartBuilder bonus(String bonusTypeId, Consumer<BonusSpecBuilder> configurator) {
        BonusSpecBuilder builder = new BonusSpecBuilder(bonusTypeId, this.langTable);
        if (configurator != null) {
            configurator.accept(builder);
        }
        this.bonuses.add(builder);
        return this;
    }

    @HideFromJS
    public JsonObject toJson() {
        JsonObject obj = new JsonObject();
        obj.addProperty("id", this.partId);
        obj.addProperty("materialCost", this.materialCost);
        obj.addProperty("drawOrder", this.drawOrder);
        if (!this.bonuses.isEmpty()) {
            JsonArray arr = new JsonArray();
            for (BonusSpecBuilder bonus : this.bonuses) {
                arr.add(bonus.toJson());
            }
            obj.add("bonuses", arr);
        }
        return obj;
    }
}
