package com.hp.irons_jewelry_js.kubejs.builder;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import dev.latvian.mods.kubejs.generator.KubeAssetGenerator;
import dev.latvian.mods.kubejs.item.ItemBuilder;
import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import dev.latvian.mods.rhino.util.HideFromJS;
import dev.latvian.mods.rhino.util.ReturnsSelf;
import io.redspace.ironsjewelry.item.CurioBaseItem;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

// 自定义饰品物品与 JewelryType 构建器：在 StartupEvents.registry('item', e => e.create('...', 'irons_jewelry:jewelry')) 中使用。
// 自动注册 CurioBaseItem、对应的 irons_jewelry:jewelry_type、26.1.2 客户端物品定义（items/<id>.json）+ 动态模型以及 Curios 栏位标签。
@ReturnsSelf
@Info("自定义 Iron's Jewelry 饰品物品构建器：自动注册 CurioBaseItem、JewelryType、26.1.2 Atlas 动态珠宝物品定义与模型及 Curios 槽位标签。")
public class JewelryItemBuilder extends ItemBuilder {
    private static final Map<Identifier, JewelryItemBuilder> REGISTERED = new LinkedHashMap<>();

    private String curioSlot = "ring";
    @Nullable
    private Identifier customJewelryTypeId;
    private boolean autoCurioTag = true;
    @Nullable
    private Double thirdPersonScale;

    @HideFromJS
    public JewelryItemBuilder(Identifier id) {
        super(id);
        this.maxStackSize(1);
        REGISTERED.put(id, this);
    }

    @HideFromJS
    public static Collection<JewelryItemBuilder> registeredBuilders() {
        return Collections.unmodifiableCollection(REGISTERED.values());
    }

    @Info(value = "设置该饰品对应的 Curios 装备槽位标识（默认 ring）", params = {
            @Param(name = "slotIdentifier", value = "Curios 槽位 ID，如 ring、necklace、bracelet、charm、belt")
    })
    public JewelryItemBuilder curioSlot(String slotIdentifier) {
        if (slotIdentifier != null && !slotIdentifier.isBlank()) {
            this.curioSlot = slotIdentifier.trim();
        }
        return this;
    }

    @Info(value = "自定义注册到 irons_jewelry:jewelry_type 的类型 ID（默认与物品 ID 相同）", params = {
            @Param(name = "typeId", value = "JewelryType 资源 ID")
    })
    public JewelryItemBuilder jewelryTypeId(String typeId) {
        Identifier parsed = Identifier.tryParse(typeId);
        if (parsed != null) {
            this.customJewelryTypeId = parsed;
        }
        return this;
    }

    @Info(value = "设置是否自动将该物品加入对应的 #curios:<curioSlot> 物品标签（默认开启）", params = {
            @Param(name = "enabled", value = "是否自动写入 Curios 物品标签")
    })
    public JewelryItemBuilder autoCurioTag(boolean enabled) {
        this.autoCurioTag = enabled;
        return this;
    }

    @Info(value = "设置自动生成的动态物品模型在第三人称右手持握时的缩放倍率", params = {
            @Param(name = "scale", value = "缩放系数，如 0.45")
    })
    public JewelryItemBuilder thirdPersonScale(double scale) {
        this.thirdPersonScale = scale;
        return this;
    }

    @HideFromJS
    public String getCurioSlot() {
        return this.curioSlot;
    }

    @HideFromJS
    public boolean isAutoCurioTag() {
        return this.autoCurioTag;
    }

    @HideFromJS
    public Identifier resolveJewelryTypeId() {
        return this.customJewelryTypeId != null ? this.customJewelryTypeId : this.id;
    }

    @HideFromJS
    @Override
    public Item createObject() {
        return new CurioBaseItem(createItemProperties(), this.curioSlot);
    }

    @HideFromJS
    @Override
    public void generateAssets(KubeAssetGenerator generator) {
        // 1. 生成 26.1.2 必需的客户端物品定义（assets/<ns>/items/<path>.json），挂载 Atlas API 动态珠宝渲染器
        JsonObject dynamicModel = new JsonObject();
        dynamicModel.addProperty("type", "atlas_api:dynamic_model");
        dynamicModel.addProperty("handler", "irons_jewelry:jewelry");
        dynamicModel.addProperty("model", this.id.getNamespace() + ":item/" + this.id.getPath());

        JsonObject itemDefinition = new JsonObject();
        itemDefinition.add("model", dynamicModel);

        Identifier itemDefPath = Identifier.fromNamespaceAndPath(
                this.id.getNamespace(),
                "items/" + this.id.getPath()
        );
        generator.json(itemDefPath, itemDefinition);

        // 2. 生成对应的基础物品模型（assets/<ns>/models/item/<path>.json），对齐本体 ring/necklace 继承 irons_jewelry:item/builtin
        JsonObject model = new JsonObject();
        model.addProperty("parent", "irons_jewelry:item/builtin");

        if (this.thirdPersonScale != null) {
            JsonObject display = new JsonObject();
            JsonObject thirdPerson = new JsonObject();
            JsonArray rot = new JsonArray();
            rot.add(0);
            rot.add(0);
            rot.add(0);
            JsonArray trans = new JsonArray();
            trans.add(0);
            trans.add(3);
            trans.add(1);
            JsonArray scale = new JsonArray();
            scale.add(this.thirdPersonScale);
            scale.add(this.thirdPersonScale);
            scale.add(this.thirdPersonScale);
            thirdPerson.add("rotation", rot);
            thirdPerson.add("translation", trans);
            thirdPerson.add("scale", scale);
            display.add("thirdperson_righthand", thirdPerson);
            model.add("display", display);
        }

        Identifier modelPath = Identifier.fromNamespaceAndPath(
                this.id.getNamespace(),
                "models/item/" + this.id.getPath()
        );
        generator.json(modelPath, model);
    }
}
