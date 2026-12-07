package com.hp.irons_jewelry_js;

import com.hp.irons_jewelry_js.action.ScriptedJewelryAction;
import com.hp.irons_jewelry_js.kubejs.IronsJewelryEvents;
import com.hp.irons_jewelry_js.kubejs.builder.JewelryItemBuilder;
import com.hp.irons_jewelry_js.kubejs.event.JewelryCraftResultEventJS;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.MapCodec;
import dev.latvian.mods.kubejs.event.EventResult;
import dev.latvian.mods.kubejs.script.ScriptType;
import io.redspace.ironsjewelry.core.actions.IAction;
import io.redspace.ironsjewelry.core.data.JewelryType;
import io.redspace.ironsjewelry.event.SetupJewelcraftingResultEvent;
import io.redspace.ironsjewelry.registry.IronsJewelryRegistries;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;

// Iron's Jewelry JS 主入口：注册可脚本化触发动作 Codec、动态饰品类型并桥接珠宝合成事件至 KubeJS。
@Mod(IronsJewelryJS.MOD_ID)
public final class IronsJewelryJS {
    public static final String MOD_ID = "irons_jewelry_js";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<MapCodec<? extends IAction>> ACTIONS =
            DeferredRegister.create(IronsJewelryRegistries.Keys.ACTION_REGISTRY_KEY, MOD_ID);

    public static final DeferredHolder<MapCodec<? extends IAction>, MapCodec<ScriptedJewelryAction>> SCRIPT_ACTION =
            ACTIONS.register("script", () -> ScriptedJewelryAction.CODEC);

    public IronsJewelryJS(IEventBus modEventBus) {
        ACTIONS.register(modEventBus);
        modEventBus.addListener(IronsJewelryJS::onRegisterJewelryTypes);
        NeoForge.EVENT_BUS.addListener(IronsJewelryJS::onSetupJewelcraftingResult);
    }

    // 为 startup_scripts 中通过 StartupEvents.registry('item', e => e.create(..., 'irons_jewelry:jewelry')) 创建的饰品物品注册对应的 JewelryType
    private static void onRegisterJewelryTypes(RegisterEvent event) {
        if (!event.getRegistryKey().equals(IronsJewelryRegistries.Keys.JEWELRY_TYPE_KEY)) {
            return;
        }
        event.register(IronsJewelryRegistries.Keys.JEWELRY_TYPE_KEY, helper -> {
            for (JewelryItemBuilder builder : JewelryItemBuilder.registeredBuilders()) {
                ResourceLocation itemId = builder.id;
                ResourceLocation typeId = builder.resolveJewelryTypeId();
                var holderOpt = BuiltInRegistries.ITEM.getHolder(itemId);
                if (holderOpt.isEmpty()) {
                    LOGGER.warn("[IronsJewelryJS] 跳过自定义饰品类型 {}：物品 {} 尚未注册到物品注册表", typeId, itemId);
                    continue;
                }
                helper.register(typeId, new JewelryType(holderOpt.get()));
                LOGGER.info("[IronsJewelryJS] 已注册自定义饰品类型 {} -> 物品 {}（Curios 槽位：{}）", typeId, itemId, builder.getCurioSlot());
            }
        });
    }

    // 将本体珠宝工作台合成产出事件桥接给 KubeJS server_scripts（仅服务端有效产出触发，避免客户端渲染线程跨线程刷屏）
    private static void onSetupJewelcraftingResult(SetupJewelcraftingResultEvent event) {
        if (event.getPlayer() == null || event.getPlayer().level().isClientSide() || event.getResult().isEmpty()) {
            return;
        }
        if (!IronsJewelryEvents.CRAFT_RESULT.hasListeners()) {
            return;
        }
        JewelryCraftResultEventJS jsEvent = new JewelryCraftResultEventJS(event);
        EventResult result = IronsJewelryEvents.CRAFT_RESULT.post(ScriptType.SERVER, jsEvent);
        if (result.interruptFalse()) {
            event.setCanceled(true);
        }
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
