package com.hp.irons_jewelry_js.kubejs.event;

import dev.latvian.mods.kubejs.event.KubeEvent;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import dev.latvian.mods.rhino.util.HideFromJS;
import io.redspace.ironsjewelry.core.data.JewelryData;
import io.redspace.ironsjewelry.core.data.PatternDefinition;
import io.redspace.ironsjewelry.event.SetupJewelcraftingResultEvent;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

// 桥接本体 SetupJewelcraftingResultEvent：允许脚本检查玩家与图案、改写成品饰品，或调用 event.cancel() 阻止打造。
@Info("珠宝工作台合成产出钩子事件：可读取或替换成品饰品，调用 event.cancel() 可阻止本次打造。")
public class JewelryCraftResultEventJS implements KubeEvent {
    private final SetupJewelcraftingResultEvent backing;

    @HideFromJS
    public JewelryCraftResultEventJS(SetupJewelcraftingResultEvent backing) {
        this.backing = backing;
    }

    @Info("获取本次打造所使用图案的注册表 Holder")
    public Holder<PatternDefinition> getPatternHolder() {
        return this.backing.getPattern();
    }

    @Info("获取本次打造所使用的图案资源 ID")
    @Nullable
    public ResourceLocation getPatternId() {
        return this.backing.getPattern().unwrapKey().map(k -> k.location()).orElse(null);
    }

    @Info("获取正在操作珠宝工作台的玩家")
    public Player getPlayer() {
        return this.backing.getPlayer();
    }

    @Info("获取当前待产出的成品饰品 ItemStack")
    public ItemStack getResult() {
        return this.backing.getResult();
    }

    @Info("获取未被其他监听修改前的原始成品饰品 ItemStack")
    public ItemStack getOriginalResult() {
        return this.backing.getOriginalResult();
    }

    @Info(value = "替换本次珠宝工作台的成品输出物品", params = {
            @Param(name = "stack", value = "新的输出 ItemStack，传 null 或空物品将清空输出")
    })
    public void setResult(ItemStack stack) {
        this.backing.setResult(stack == null ? ItemStack.EMPTY : stack);
    }

    @Info("读取当前成品饰品上挂载的 JewelryData 数据组件")
    public JewelryData getJewelryData() {
        return JewelryData.get(this.backing.getResult());
    }
}
