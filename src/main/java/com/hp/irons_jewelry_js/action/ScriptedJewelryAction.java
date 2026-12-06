package com.hp.irons_jewelry_js.action;

import com.hp.irons_jewelry_js.IronsJewelryJS;
import com.hp.irons_jewelry_js.kubejs.IronsJewelryEvents;
import com.hp.irons_jewelry_js.kubejs.event.JewelryActionEventJS;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.latvian.mods.kubejs.script.ScriptType;
import io.redspace.ironsjewelry.core.actions.IAction;
import io.redspace.ironsjewelry.core.data.BonusInstance;
import io.redspace.ironsjewelry.core.data.QualityScalar;
import io.redspace.ironsjewelry.utils.Utils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.Map;
import java.util.Optional;

// 可由 KubeJS server_scripts 监听执行的自定义珠宝触发动作（Codec ID: irons_jewelry_js:script），支持热重载。
public record ScriptedJewelryAction(
        ResourceLocation id,
        Optional<QualityScalar> value,
        Optional<String> tooltip,
        Map<String, String> extra
) implements IAction {
    public static final MapCodec<ScriptedJewelryAction> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("id").forGetter(ScriptedJewelryAction::id),
            QualityScalar.CODEC.optionalFieldOf("value").forGetter(ScriptedJewelryAction::value),
            Codec.STRING.optionalFieldOf("tooltip").forGetter(ScriptedJewelryAction::tooltip),
            Codec.unboundedMap(Codec.STRING, Codec.STRING).optionalFieldOf("extra", Map.of()).forGetter(ScriptedJewelryAction::extra)
    ).apply(instance, ScriptedJewelryAction::new));

    @Override
    public void apply(ServerLevel serverLevel, double quality, boolean targetSelf, ServerPlayer wearer, Entity otherEntity) {
        if (!IronsJewelryEvents.ACTION.hasListeners(this.id)) {
            return;
        }
        double sampledValue = this.value.map(scalar -> scalar.sample(quality)).orElse(quality);
        JewelryActionEventJS event = new JewelryActionEventJS(
                this.id,
                serverLevel,
                quality,
                sampledValue,
                targetSelf,
                wearer,
                otherEntity,
                this.extra
        );
        try {
            IronsJewelryEvents.ACTION.post(ScriptType.SERVER, this.id, event);
        } catch (Exception e) {
            IronsJewelryJS.LOGGER.error("[IronsJewelryJS] 执行自定义触发动作 {} 时发生脚本异常", this.id, e);
        }
    }

    @Override
    public Component formatTooltip(BonusInstance bonusInstance, boolean targetSelf) {
        double sampled = this.value.map(scalar -> scalar.sample(bonusInstance.quality())).orElse(bonusInstance.quality());
        String formatted = Utils.stringTruncation(sampled, 2);
        return Component.translatable(resolveTooltipKey(), formatted);
    }

    @Override
    public Component simpleDescription(MutableComponent targetComponent) {
        if (this.value.isPresent()) {
            String formatted = Utils.stringTruncation(this.value.get().sample(1.0D), 2);
            return Component.translatable(resolveTooltipKey(), formatted, targetComponent);
        }
        return Component.translatable(resolveTooltipKey(), targetComponent);
    }

    @Override
    public MapCodec<? extends IAction> codec() {
        return CODEC;
    }

    private String resolveTooltipKey() {
        if (this.tooltip.isPresent() && !this.tooltip.get().isBlank()) {
            return this.tooltip.get();
        }
        return "action." + this.id.getNamespace() + "." + this.id.getPath().replace('/', '.');
    }
}
