package com.hp.irons_jewelry_js.kubejs;

import com.hp.irons_jewelry_js.IronsJewelryJS;
import com.hp.irons_jewelry_js.kubejs.binding.IronsJewelryBinding;
import com.hp.irons_jewelry_js.kubejs.builder.JewelryItemBuilder;
import com.hp.irons_jewelry_js.kubejs.event.IronsJewelryRegisterEventJS;
import dev.latvian.mods.kubejs.client.LangKubeEvent;
import dev.latvian.mods.kubejs.event.EventGroupRegistry;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.generator.KubeDataGenerator;
import dev.latvian.mods.kubejs.plugin.ClassFilter;
import dev.latvian.mods.kubejs.plugin.KubeJSPlugin;
import dev.latvian.mods.kubejs.plugin.builtin.event.ServerEvents;
import dev.latvian.mods.kubejs.registry.BuilderTypeRegistry;
import dev.latvian.mods.kubejs.script.BindingRegistry;
import dev.latvian.mods.kubejs.script.ScriptManager;
import dev.latvian.mods.kubejs.script.ScriptType;
import dev.latvian.mods.kubejs.script.data.GeneratedDataStage;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;

// Iron's Jewelry JS 的 KubeJS 7 插件入口：接入事件、全局绑定、自定义饰品物品类型及高优先级虚拟数据包/贴图/翻译生成管线。
public class IronsJewelryJSPlugin implements KubeJSPlugin {
    private static volatile IronsJewelryRegisterEventJS startupRegistry = new IronsJewelryRegisterEventJS();

    @Override
    public void registerEvents(EventGroupRegistry registry) {
        registry.register(IronsJewelryEvents.GROUP);
    }

    @Override
    public void registerBindings(BindingRegistry bindings) {
        bindings.add("IronsJewelry", IronsJewelryBinding.class);
    }

    @Override
    public void registerBuilderTypes(BuilderTypeRegistry registry) {
        // 允许在 StartupEvents.registry('item', e => e.create('mypack:bracelet', 'irons_jewelry:jewelry')) 中注册新饰品类型
        registry.of(Registries.ITEM, callback -> callback.add(
                ResourceLocation.fromNamespaceAndPath("irons_jewelry", "jewelry"),
                JewelryItemBuilder.class,
                JewelryItemBuilder::new
        ));
    }

    @Override
    public void registerClasses(ClassFilter filter) {
        filter.allow("com.hp.irons_jewelry_js.kubejs");
        filter.allow("com.hp.irons_jewelry_js.action");
        filter.allow("io.redspace.ironsjewelry.core.data");
        filter.allow("io.redspace.ironsjewelry.core.bonuses");
        filter.allow("io.redspace.ironsjewelry.core.actions");
    }

    @Override
    public void afterScriptsLoaded(ScriptManager manager) {
        if (manager.scriptType == ScriptType.STARTUP) {
            IronsJewelryRegisterEventJS collected = new IronsJewelryRegisterEventJS();
            if (IronsJewelryEvents.REGISTER.hasListeners()) {
                try {
                    IronsJewelryEvents.REGISTER.post(ScriptType.STARTUP, collected);
                } catch (Exception e) {
                    IronsJewelryJS.LOGGER.error("[IronsJewelryJS] 执行 IronsJewelryEvents.register 启动脚本时出错", e);
                }
            }
            startupRegistry = collected;
        } else if (manager.scriptType == ScriptType.SERVER) {
            // 挂载到 LAST 最高优先级虚拟数据包阶段，确保位于所有独立 mod/* 数据包之后，稳定覆盖本体 irons_jewelry.jar 的材料/部件/图案并支持 /reload
            ServerEvents.GENERATE_DATA.listenJava(ScriptType.SERVER, GeneratedDataStage.LAST, event -> {
                if (event instanceof KubeDataGenerator generator) {
                    emitAllServerData(generator);
                }
                return null;
            });
        }
    }

    @Override
    public void generateAssets(KubeAssetGenerator generator) {
        IronsJewelryRegisterEventJS current = startupRegistry;
        if (current != null) {
            current.emitAssets(generator);
        }
    }

    @Override
    public void generateLang(LangKubeEvent event) {
        IronsJewelryRegisterEventJS current = startupRegistry;
        if (current != null) {
            current.emitLang(event);
        }
    }

    private static void emitAllServerData(KubeDataGenerator generator) {
        // 1. 先写入 startup_scripts 声明的全部定义及自定义饰品 Curios 标签
        IronsJewelryRegisterEventJS startup = startupRegistry;
        if (startup != null) {
            startup.emitData(generator, true);
        }

        // 2. 再执行 server_scripts 的热重载覆写事件（后写入优先级更高，便于 /reload 调整数值与标签池）
        if (IronsJewelryEvents.SERVER_DATA.hasListeners()) {
            IronsJewelryRegisterEventJS serverOverrides = new IronsJewelryRegisterEventJS();
            try {
                IronsJewelryEvents.SERVER_DATA.post(ScriptType.SERVER, serverOverrides);
                serverOverrides.emitData(generator, false);
            } catch (Exception e) {
                IronsJewelryJS.LOGGER.error("[IronsJewelryJS] 执行 IronsJewelryEvents.serverData 服务端脚本时出错", e);
            }
        }
    }
}
