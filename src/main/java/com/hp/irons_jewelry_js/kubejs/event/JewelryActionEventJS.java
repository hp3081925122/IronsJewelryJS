package com.hp.irons_jewelry_js.kubejs.event;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import dev.latvian.mods.rhino.util.HideFromJS;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.Map;

// 传递给 IronsJewelryEvents.action 的脚本事件上下文，封装佩戴者、交互目标、品质倍率、采样数值与额外参数。
@Info("自定义脚本动作（irons_jewelry_js:script）触发事件上下文。")
public class JewelryActionEventJS implements KubeEvent {
    private final ResourceLocation actionId;
    private final ServerLevel level;
    private final double quality;
    private final double value;
    private final boolean targetSelf;
    private final ServerPlayer wearer;
    @Nullable
    private final Entity otherEntity;
    private final Map<String, String> extra;

    @HideFromJS
    public JewelryActionEventJS(
            ResourceLocation actionId,
            ServerLevel level,
            double quality,
            double value,
            boolean targetSelf,
            ServerPlayer wearer,
            @Nullable Entity otherEntity,
            Map<String, String> extra
    ) {
        this.actionId = actionId;
        this.level = level;
        this.quality = quality;
        this.value = value;
        this.targetSelf = targetSelf;
        this.wearer = wearer;
        this.otherEntity = otherEntity;
        this.extra = extra == null ? Map.of() : Collections.unmodifiableMap(extra);
    }

    @Info("获取当前触发的脚本动作 ID（如 mypack:chain_lightning）")
    public ResourceLocation getActionId() {
        return this.actionId;
    }

    @Info("获取触发所在的服务端世界")
    public ServerLevel getLevel() {
        return this.level;
    }

    @Info("获取本次饰品词条的综合品质倍率")
    public double getQuality() {
        return this.quality;
    }

    @Info("获取根据品质采样后的动作数值（base + scalar * quality）")
    public double getValue() {
        return this.value;
    }

    @Info("返回动作目标是否指向饰品佩戴者自身")
    public boolean isTargetSelf() {
        return this.targetSelf;
    }

    @Info("获取饰品佩戴者玩家")
    public ServerPlayer getWearer() {
        return this.wearer;
    }

    @Info("获取饰品佩戴者玩家（getWearer 别名）")
    public ServerPlayer getPlayer() {
        return this.wearer;
    }

    @Info("获取本次交互中的另一方实体（如受击目标或攻击来源，可能为 null）")
    @Nullable
    public Entity getOther() {
        return this.otherEntity;
    }

    // 按 targetSelf 自动解析最终生效目标实体
    @Info("按 targetSelf 自动解析最终目标实体（为 true 时返回佩戴者，否则返回对方实体）")
    @Nullable
    public Entity getTarget() {
        return this.targetSelf ? this.wearer : this.otherEntity;
    }

    @Info("获取动作定义时通过 .extra(key, value) 传入的全部只读键值表")
    public Map<String, String> getExtra() {
        return this.extra;
    }

    @Info(value = "读取指定键的额外字符串参数", params = {
            @Param(name = "key", value = "参数键名"),
            @Param(name = "fallback", value = "未配置时的默认值")
    })
    public String getExtra(String key, String fallback) {
        return this.extra.getOrDefault(key, fallback);
    }

    @Info(value = "读取指定键的额外浮点数参数", params = {
            @Param(name = "key", value = "参数键名"),
            @Param(name = "fallback", value = "未配置或解析失败时的默认值")
    })
    public double getExtraDouble(String key, double fallback) {
        String raw = this.extra.get(key);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Double.parseDouble(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    @Info(value = "读取指定键的额外整数参数", params = {
            @Param(name = "key", value = "参数键名"),
            @Param(name = "fallback", value = "未配置或解析失败时的默认值")
    })
    public int getExtraInt(String key, int fallback) {
        String raw = this.extra.get(key);
        if (raw == null || raw.isBlank()) {
            return fallback;
        }
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }
}
