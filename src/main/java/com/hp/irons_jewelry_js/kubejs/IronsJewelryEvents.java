package com.hp.irons_jewelry_js.kubejs;

import com.hp.irons_jewelry_js.kubejs.event.IronsJewelryRegisterEventJS;
import com.hp.irons_jewelry_js.kubejs.event.JewelryActionEventJS;
import com.hp.irons_jewelry_js.kubejs.event.JewelryCraftResultEventJS;
import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.event.EventTargetType;
import dev.latvian.mods.kubejs.event.TargetedEventHandler;
import dev.latvian.mods.kubejs.typings.Info;
import net.minecraft.resources.ResourceLocation;

// KubeJS 事件组定义：包含启动期声明式注册、服务端热重载数据包覆盖、自定义动作回调与珠宝合成结果钩子。
@Info("Iron's Jewelry JS 事件组：提供启动期声明式注册、服务端热重载覆写、自定义动作回调与打造结果钩子。")
public interface IronsJewelryEvents {
    EventGroup GROUP = EventGroup.of("IronsJewelryEvents");

    @Info("startup_scripts：声明式注册/覆写材料、部件、图案，并自动生成客户端 7×1 调色板贴图与多语言翻译（双端一致）")
    EventHandler REGISTER = GROUP.startup("register", () -> IronsJewelryRegisterEventJS.class);

    @Info("server_scripts：服务端 /reload 时触发的数据包覆写与标签追加事件，适合无需新增贴图时的数值平衡热调")
    EventHandler SERVER_DATA = GROUP.server("serverData", () -> IronsJewelryRegisterEventJS.class);

    @Info("server_scripts：监听 irons_jewelry_js:script 自定义脚本触发动作（支持按动作 ID 精确过滤并支持 /reload 热重载）")
    TargetedEventHandler<ResourceLocation> ACTION = GROUP.server("action", () -> JewelryActionEventJS.class)
            .supportsTarget(EventTargetType.ID);

    @Info("server_scripts：珠宝工作台合成产出钩子（可读取/替换成品饰品 ItemStack，或调用 event.cancel() 阻止打造）")
    EventHandler CRAFT_RESULT = GROUP.server("craftResult", () -> JewelryCraftResultEventJS.class)
            .hasResult();
}
