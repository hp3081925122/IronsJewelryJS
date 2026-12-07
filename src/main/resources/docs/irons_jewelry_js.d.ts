// Iron's Jewelry JS（irons_jewelry_js）ProbeJS / VS Code 类型提示声明文件
// 配合 KubeJS 7 的 @Info / @Param / @ReturnsSelf / -parameters 元数据与 probejs.documents.txt 自动生效。

declare namespace com.hp.irons_jewelry_js.kubejs {
    /** 注册表访问上下文：支持 Level、MinecraftServer、Player 或 RegistryAccess */
    type AccessProvider =
        | net.minecraft.world.level.Level
        | net.minecraft.server.MinecraftServer
        | net.minecraft.world.entity.player.Player
        | net.minecraft.core.RegistryAccess

    /** 属性运算方式（兼容原版 1.21.1 写法与简写别名） */
    type AttributeOperation =
        | "add_value"
        | "add_multiplied_base"
        | "add_multiplied_total"
        | "addition"
        | "multiply_base"
        | "multiply_total"
        | (string & {})

    /** 爆炸动作方块交互模式 */
    type BlockInteraction =
        | "none"
        | "block"
        | "mob"
        | "tnt"
        | "trigger"
        | (string & {})

    /** 常见 Curios 饰品槽位标识 */
    type CurioSlotId =
        | "ring"
        | "necklace"
        | "bracelet"
        | "charm"
        | "belt"
        | "head"
        | "back"
        | "hands"
        | "body"
        | "curio"
        | (string & {})

    /** 本体内置饰品部位类型 ID */
    type JewelryTypeId =
        | "irons_jewelry:ring"
        | "irons_jewelry:necklace"
        | (string & {})

    /** 本体内置加成词条类型 ID */
    type BonusTypeId =
        | "irons_jewelry:attribute_bonus"
        | "irons_jewelry:effect_immunity_bonus"
        | "irons_jewelry:effect_on_hit_bonus"
        | "irons_jewelry:on_attack_bonus"
        | "irons_jewelry:on_take_damage_bonus"
        | "irons_jewelry:on_projectile_hit_bonus"
        | "irons_jewelry:on_shield_block_bonus"
        | "irons_jewelry:piglin_neutral_bonus"
        | "irons_jewelry:trade_discount_bonus"
        | (string & {})

    /** 本体内置加成参数类型 ID */
    type ParameterTypeId =
        | "irons_jewelry:attribute"
        | "irons_jewelry:positive_effect"
        | "irons_jewelry:negative_effect"
        | "irons_jewelry:action"
        | (string & {})

    /** 本体内置材料标签 ID */
    type MaterialTagId =
        | "irons_jewelry:metal"
        | "irons_jewelry:gem"
        | "irons_jewelry:metal_or_gem"
        | "irons_jewelry:gold"
        | "irons_jewelry:emerald"
        | "irons_jewelry:jewelry_loot_blacklist"
        | "#irons_jewelry:metal"
        | "#irons_jewelry:gem"
        | "#irons_jewelry:metal_or_gem"
        | "#irons_jewelry:jewelry_loot_blacklist"
        | (string & {})

    /** 本体内置图案标签 ID */
    type PatternTagId =
        | "irons_jewelry:default_patterns"
        | "irons_jewelry:all_lootable"
        | "irons_jewelry:generic_lootable"
        | "irons_jewelry:high_quality_lootable"
        | "irons_jewelry:nether_lootable"
        | "irons_jewelry:trader_sellable"
        | "irons_jewelry:generic_sellable_patterns"
        | "irons_jewelry:high_quality_sellable_patterns"
        | "irons_jewelry:wandering_trader_sellable_patterns"
        | (string & {})

    /** 本体内置材料 ID */
    type MaterialId =
        | "irons_jewelry:iron"
        | "irons_jewelry:copper"
        | "irons_jewelry:gold"
        | "irons_jewelry:netherite"
        | "irons_jewelry:diamond"
        | "irons_jewelry:emerald"
        | "irons_jewelry:lapis"
        | "irons_jewelry:amethyst"
        | "irons_jewelry:ruby"
        | "irons_jewelry:sapphire"
        | "irons_jewelry:topaz"
        | "irons_jewelry:moonstone"
        | "irons_jewelry:peridot"
        | "irons_jewelry:onyx"
        | "irons_jewelry:garnet"
        | "irons_jewelry:silver"
        | "irons_jewelry:platinum"
        | "irons_jewelry:brass"
        | "irons_jewelry:bronze"
        | "irons_jewelry:allthemodium"
        | "irons_jewelry:vibranium"
        | "irons_jewelry:unobtainium"
        | (string & {})

    /** 本体内置部件 ID */
    type PartId =
        | "irons_jewelry:band_simple"
        | "irons_jewelry:band_gem"
        | "irons_jewelry:band_gem_thin"
        | "irons_jewelry:band_gem_superior"
        | "irons_jewelry:band_barbed"
        | "irons_jewelry:band_stalwart"
        | "irons_jewelry:band_tearstone"
        | "irons_jewelry:band_bane_ring"
        | "irons_jewelry:chain_simple"
        | "irons_jewelry:chain_simple_amulet"
        | "irons_jewelry:chain_rhinestone"
        | "irons_jewelry:chain_amulet_of_protection"
        | "irons_jewelry:gem_round"
        | "irons_jewelry:gem_pointy"
        | "irons_jewelry:gems_side"
        | "irons_jewelry:gem_band_barbed"
        | "irons_jewelry:gem_simple_amulet"
        | "irons_jewelry:gem_tearstone"
        | "irons_jewelry:gem_amulet_of_protection"
        | "irons_jewelry:gem_rhinestone_a"
        | "irons_jewelry:gem_rhinestone_b"
        | "irons_jewelry:gem_rhinestone_c"
        | "irons_jewelry:haggler_stone"
        | "irons_jewelry:piglin_signet"
        | "irons_jewelry:skull_bane_ring"
        | (string & {})

    /** 本体内置图案（蓝图）ID */
    type PatternId =
        | "irons_jewelry:simple_band"
        | "irons_jewelry:gemset_ring"
        | "irons_jewelry:improved_gemset_ring"
        | "irons_jewelry:superior_gemset_ring"
        | "irons_jewelry:barbed_band"
        | "irons_jewelry:stalwart_ring"
        | "irons_jewelry:tearstone_ring"
        | "irons_jewelry:bane_ring"
        | "irons_jewelry:haggler_ring"
        | "irons_jewelry:piglin_signet_ring"
        | "irons_jewelry:sharpshooter_loop"
        | "irons_jewelry:simple_chain"
        | "irons_jewelry:simple_amulet"
        | "irons_jewelry:rhinestone_amulet"
        | "irons_jewelry:amulet_of_protection"
        | (string & {})

    /** 本体内置 7×1 调色板路径 */
    type PaletteLocation =
        | "irons_jewelry:palettes/iron"
        | "irons_jewelry:palettes/copper"
        | "irons_jewelry:palettes/gold"
        | "irons_jewelry:palettes/netherite"
        | "irons_jewelry:palettes/diamond"
        | "irons_jewelry:palettes/emerald"
        | "irons_jewelry:palettes/lapis"
        | "irons_jewelry:palettes/amethyst"
        | "irons_jewelry:palettes/ruby"
        | "irons_jewelry:palettes/sapphire"
        | "irons_jewelry:palettes/topaz"
        | "irons_jewelry:palettes/moonstone"
        | "irons_jewelry:palettes/peridot"
        | "irons_jewelry:palettes/onyx"
        | "irons_jewelry:palettes/garnet"
        | "irons_jewelry:palettes/silver"
        | "irons_jewelry:palettes/platinum"
        | "irons_jewelry:palettes/brass"
        | "irons_jewelry:palettes/bronze"
        | "irons_jewelry:palettes/allthemodium"
        | "irons_jewelry:palettes/vibranium"
        | "irons_jewelry:palettes/unobtainium"
        | (string & {})

    /** 本体内置部件基础贴图路径 */
    type BaseTextureLocation =
        | "irons_jewelry:item/base/gold_ring"
        | "irons_jewelry:item/base/gem_band"
        | "irons_jewelry:item/base/band_gem_thin"
        | "irons_jewelry:item/base/band_gem_superior"
        | "irons_jewelry:item/base/band_barbed"
        | "irons_jewelry:item/base/band_stalwart"
        | "irons_jewelry:item/base/band_tearstone"
        | "irons_jewelry:item/base/band_bane_ring"
        | "irons_jewelry:item/base/chain_simple"
        | "irons_jewelry:item/base/chain_simple_amulet"
        | "irons_jewelry:item/base/chain_rhinestone"
        | "irons_jewelry:item/base/chain_amulet_of_protection"
        | "irons_jewelry:item/base/gem_round"
        | "irons_jewelry:item/base/gem_round_large"
        | "irons_jewelry:item/base/gem_pointy"
        | "irons_jewelry:item/base/gems_side"
        | "irons_jewelry:item/base/gem_band_barbed"
        | "irons_jewelry:item/base/gem_simple_amulet"
        | "irons_jewelry:item/base/gem_tearstone"
        | "irons_jewelry:item/base/gem_amulet_of_protection"
        | "irons_jewelry:item/base/gem_rhinestone_a"
        | "irons_jewelry:item/base/gem_rhinestone_b"
        | "irons_jewelry:item/base/gem_rhinestone_c"
        | "irons_jewelry:item/base/piglin_signet"
        | "irons_jewelry:item/base/skull_bane_ring"
        | (string & {})

    /** 颜色输入：支持 #RRGGBB 十六进制字符串、颜色名或整数 RGB */
    type ColorInput = string | number
}

declare namespace com.hp.irons_jewelry_js.kubejs.builder {
    import AttributeOperation = com.hp.irons_jewelry_js.kubejs.AttributeOperation
    import BaseTextureLocation = com.hp.irons_jewelry_js.kubejs.BaseTextureLocation
    import BlockInteraction = com.hp.irons_jewelry_js.kubejs.BlockInteraction
    import BonusTypeId = com.hp.irons_jewelry_js.kubejs.BonusTypeId
    import ColorInput = com.hp.irons_jewelry_js.kubejs.ColorInput
    import CurioSlotId = com.hp.irons_jewelry_js.kubejs.CurioSlotId
    import JewelryTypeId = com.hp.irons_jewelry_js.kubejs.JewelryTypeId
    import MaterialId = com.hp.irons_jewelry_js.kubejs.MaterialId
    import MaterialTagId = com.hp.irons_jewelry_js.kubejs.MaterialTagId
    import PaletteLocation = com.hp.irons_jewelry_js.kubejs.PaletteLocation
    import ParameterTypeId = com.hp.irons_jewelry_js.kubejs.ParameterTypeId
    import PartId = com.hp.irons_jewelry_js.kubejs.PartId
    import PatternTagId = com.hp.irons_jewelry_js.kubejs.PatternTagId

    /** 珠宝触发动作构建器：配置本体 8 种内置动作或 irons_jewelry_js:script 自定义 KubeJS 脚本动作 */
    interface ActionSpecBuilder {
        /** 将动作作用目标设为佩戴者自身 */
        targetSelf(): this
        /** 显式指定动作是否作用于佩戴者自身 */
        targetSelf(targetSelf: boolean): this
        /** 将动作作用目标设为交互对方实体 */
        targetOther(): this
        /** 点燃目标（irons_jewelry:ignite） */
        ignite(baseTicks: number, scalarTicks?: number): this
        /** 击退目标（irons_jewelry:knockback） */
        knockback(baseStrength: number, scalarStrength?: number): this
        /** 治疗佩戴者自身（irons_jewelry:heal，自动切换 targetSelf=true） */
        heal(baseAmount: number, scalarAmount?: number): this
        /** 冻结目标（irons_jewelry:apply_freeze） */
        applyFreeze(baseTicks: number, scalarTicks?: number): this
        /** 造成指定伤害类型伤害（irons_jewelry:apply_damage） */
        applyDamage(baseAmount: number, scalarAmount: number, damageType?: string): this
        /** 施加状态效果（irons_jewelry:apply_effect） */
        applyEffect(effectId: string, durationBase: number, durationScalar: number, ampBase: number, ampScalar: number, maxAmp?: number | null): this
        /** 引发爆炸动作（irons_jewelry:explode） */
        explode(radiusBase: number, radiusScalar: number): this
        explode(radiusBase: number, radiusScalar: number, affectSelf: boolean, blockInteraction: BlockInteraction, knockbackMultiplier: number): this
        /** 概率掉落/生成物品动作（irons_jewelry:create_items） */
        createItems(itemId: string, minCount: number, maxCount: number, chanceBase: number, chanceScalar: number, soundId?: string | null): this
        /** 绑定自定义 KubeJS 脚本触发动作（配合 IronsJewelryEvents.action 监听） */
        script(actionId: string): this
        script(actionId: string, baseValue: number, scalarValue: number): this
        script(actionId: string, baseValue: number, scalarValue: number, tooltipKey: string | null): this
        /** 为自定义脚本动作附加额外键值参数（在事件中通过 event.getExtra / getExtraDouble / getExtraInt 读取） */
        extra(key: string, value: any): this
        /** 内联写入自定义脚本动作的英文或中英文提示文案（支持 %s 数值占位符） */
        tooltipText(enUs: string): this
        tooltipText(enUs: string, zhCn: string): this
        /** 兜底传入原始 IAction JSON 对象（兼容第三方附属动作） */
        rawAction(jsonLike: Record<string, any> | string): this
    }

    /** 珠宝材料构建器 */
    interface MaterialBuilder {
        /** 获取当前材料资源 ID */
        readonly id: net.minecraft.resources.ResourceLocation
        getId(): net.minecraft.resources.ResourceLocation
        /** 自定义材料翻译键（默认 material.<ns>.<path>） */
        descriptionId(descriptionId: string): this
        /** 绑定物品 ID 或 #物品标签（空串将禁用材料） */
        item(itemOrTag: string): this
        /** 绑定物品标签（如 c:ingots/mythril，无需手写 #） */
        tag(itemTag: string): this
        /** 直接传入原版/NeoForge 自定义 Ingredient JSON */
        ingredient(rawIngredientJson: Record<string, any> | any[] | string): this
        /** 禁用该材料（省略 ingredient 字段，可用于覆写禁用本体材料） */
        disable(): this
        /** 设置材料基础品质倍率（默认 1.0） */
        quality(quality: number): this
        /** 复用已有的 7×1 调色板贴图路径 */
        palette(paletteLocation: PaletteLocation): this
        /** 根据单个主色自动生成 7×1 调色板贴图，无需手动绘制 PNG */
        color(colorInput: ColorInput): this
        /** 按自定义色阶数组生成 7×1 调色板贴图（从暗描边到亮高光） */
        paletteColors(colors: ColorInput[]): this
        /** 配置属性加成参数（irons_jewelry:attribute） */
        attribute(attributeId: string, amount: number, operation?: AttributeOperation): this
        /** 配置正面药水效果参数（irons_jewelry:positive_effect） */
        positiveEffect(effectId: string): this
        /** 配置负面药水效果参数（irons_jewelry:negative_effect） */
        negativeEffect(effectId: string): this
        /** 配置触发动作参数（irons_jewelry:action） */
        action(configurator: (action: ActionSpecBuilder) => void): this
        /** 写入任意自定义加成参数类型（兼容第三方附属） */
        parameter(parameterTypeId: ParameterTypeId, jsonLike: Record<string, any> | string): this
        /** 加入金属标签池（#irons_jewelry:metal） */
        metal(): this
        /** 加入宝石标签池（#irons_jewelry:gem） */
        gem(): this
        /** 加入随机战利品黑名单（#irons_jewelry:jewelry_loot_blacklist） */
        blacklistLoot(): this
        /** 加入指定材料标签 */
        materialTag(tagId: MaterialTagId): this
        /** 设置英文或指定语言的材料显示名 */
        displayName(englishName: string): this
        displayName(langCode: string, text: string): this
        /** 写入指定语言的材料翻译条目 */
        lang(langCode: string, text: string): this
        /** 深度合并原始 JSON 补丁 */
        mergeJson(patchObj: Record<string, any> | string): this
    }

    /** 饰品部件构建器 */
    interface PartBuilder {
        /** 获取当前部件资源 ID */
        readonly id: net.minecraft.resources.ResourceLocation
        getId(): net.minecraft.resources.ResourceLocation
        /** 自定义部件翻译键（默认 part.<ns>.<path>） */
        descriptionId(descriptionId: string): this
        /** 限定仅允许金属材料（#irons_jewelry:metal） */
        metalOnly(): this
        /** 限定仅允许宝石材料（#irons_jewelry:gem） */
        gemOnly(): this
        /** 允许金属或宝石材料（#irons_jewelry:metal_or_gem） */
        metalOrGem(): this
        /** 指定允许使用的材料池（支持 #标签、单个材料 ID 或材料 ID 数组） */
        allowedMaterials(spec: MaterialTagId | MaterialId | MaterialId[]): this
        /** 设置基础灰度贴图路径 */
        baseTexture(baseTextureLocation: BaseTextureLocation): this
        /** 设置换色映射基准色板键（默认 irons_jewelry:palettes/gold） */
        paletteKey(paletteKey: PaletteLocation): this
        /** 设置英文或指定语言的部件显示名 */
        displayName(englishName: string): this
        displayName(langCode: string, text: string): this
        /** 写入指定语言的部件翻译条目 */
        lang(langCode: string, text: string): this
        /** 深度合并原始 JSON 补丁 */
        mergeJson(patchObj: Record<string, any> | string): this
    }

    /** 图案单条加成词条构建器 */
    interface BonusSpecBuilder {
        /** 设置词条独立品质倍率 */
        qualityMultiplier(multiplier: number): this
        /** 设置固定或随品质缩放的冷却时间（ticks） */
        cooldown(baseTicks: number, scalarTicks?: number, minTicks?: number | null, maxTicks?: number | null): this
        /** 固定覆写该词条的属性参数（不随材料变化） */
        overrideAttribute(attributeId: string, amount: number, operation: AttributeOperation): this
        /** 固定覆写该词条的正面药水效果 */
        overridePositiveEffect(effectId: string): this
        /** 固定覆写该词条的负面药水效果 */
        overrideNegativeEffect(effectId: string): this
        /** 固定覆写该词条的触发动作 */
        overrideAction(configurator: (action: ActionSpecBuilder) => void): this
        /** 固定覆写任意自定义参数类型 */
        overrideParameter(parameterTypeId: ParameterTypeId, jsonLike: Record<string, any> | string): this
    }

    /** 图案单部件槽位构建器 */
    interface PatternPartBuilder {
        /** 修改该部件消耗的材料数量（至少 1） */
        cost(materialCost: number): this
        /** 设置动态渲染合图时的绘制顺序（越大越靠上） */
        drawOrder(drawOrder: number): this
        /** 挂载属性加成词条（irons_jewelry:attribute_bonus） */
        attributeBonus(qualityMultiplier?: number): this
        /** 挂载药水效果免疫词条（irons_jewelry:effect_immunity_bonus） */
        effectImmunity(): this
        /** 挂载命中施加效果词条（irons_jewelry:effect_on_hit_bonus） */
        effectOnHit(cooldownBase: number, cooldownScalar: number): this
        /** 挂载近战攻击触发动作词条（irons_jewelry:on_attack_bonus） */
        onAttack(cooldownBase: number, cooldownScalar: number): this
        onAttack(configurator: (bonus: BonusSpecBuilder) => void): this
        /** 挂载受击反击触发动作词条（irons_jewelry:on_take_damage_bonus） */
        onTakeDamage(cooldownBase: number, cooldownScalar: number): this
        onTakeDamage(configurator: (bonus: BonusSpecBuilder) => void): this
        /** 挂载投射物命中触发动作词条（irons_jewelry:on_projectile_hit_bonus） */
        onProjectileHit(cooldownBase: number, cooldownScalar: number): this
        onProjectileHit(configurator: (bonus: BonusSpecBuilder) => void): this
        /** 挂载举盾格挡触发动作词条（irons_jewelry:on_shield_block_bonus） */
        onShieldBlock(cooldownBase: number, cooldownScalar: number): this
        onShieldBlock(configurator: (bonus: BonusSpecBuilder) => void): this
        /** 挂载猪灵中立词条（irons_jewelry:piglin_neutral_bonus） */
        piglinNeutral(): this
        /** 挂载村民交易折扣词条（irons_jewelry:trade_discount_bonus） */
        tradeDiscount(): this
        /** 挂载任意 BonusType ID 词条 */
        bonus(bonusTypeId: BonusTypeId, configurator?: (bonus: BonusSpecBuilder) => void): this
    }

    /** 饰品图案（蓝图）构建器 */
    interface PatternBuilder {
        /** 获取当前图案资源 ID */
        readonly id: net.minecraft.resources.ResourceLocation
        getId(): net.minecraft.resources.ResourceLocation
        /** 设置成品饰品的 JewelryType ID */
        type(jewelryTypeId: JewelryTypeId): this
        /** 快捷设为戒指类型（irons_jewelry:ring） */
        ring(): this
        /** 快捷设为项链类型（irons_jewelry:necklace） */
        necklace(): this
        /** 自定义图案翻译键（默认 pattern.<ns>.<path>） */
        descriptionId(descriptionId: string): this
        /** 指定决定整件饰品品质的主导部件 ID */
        partForQuality(partId: PartId): this
        /** 设置图案整体品质倍率（默认 1.0） */
        qualityMultiplier(multiplier: number): this
        /** 设置是否默认解锁 */
        unlockedByDefault(unlocked: boolean): this
        /** 设为默认锁定状态（需卷轴或脚本解锁） */
        lockedByDefault(): this
        /** 添加部件槽位并可选配置词条与绘制顺序 */
        part(partId: PartId, materialCost: number, configurator?: (part: PatternPartBuilder) => void): this
        /** 添加部件槽位并返回其独立 PatternPartBuilder */
        addPart(partId: PartId, materialCost: number): PatternPartBuilder
        /** 加入默认图案池（#irons_jewelry:default_patterns） */
        defaultPattern(): this
        /** 加入常规箱子战利品池（#irons_jewelry:generic_lootable） */
        genericLoot(): this
        /** 加入高阶战利品池（#irons_jewelry:high_quality_lootable） */
        highQualityLoot(): this
        /** 加入下界战利品池（#irons_jewelry:nether_lootable） */
        netherLoot(): this
        /** 加入珠宝匠村民交易蓝图池（#irons_jewelry:trader_sellable） */
        traderSellable(): this
        /** 加入流浪商人交易蓝图池（#irons_jewelry:wandering_trader_sellable_patterns） */
        wanderingTraderSellable(): this
        /** 加入指定图案标签 */
        patternTag(tagId: PatternTagId): this
        /** 设置英文或指定语言的图案显示名（自动同步兜底生成成品名） */
        displayName(englishName: string): this
        displayName(langCode: string, text: string): this
        /** 自定义成品饰品命名格式（写入 <descriptionId>.item，支持 %s 材料名占位符） */
        itemDisplayName(englishFormat: string): this
        itemDisplayName(langCode: string, format: string): this
        /** 写入指定语言的图案翻译条目 */
        lang(langCode: string, text: string): this
        /** 深度合并原始 JSON 补丁 */
        mergeJson(patchObj: Record<string, any> | string): this
    }

    /** 自定义饰品物品与 JewelryType 构建器（用于 StartupEvents.registry('item', e => e.create(id, 'irons_jewelry:jewelry'))） */
    interface JewelryItemBuilder {
        /** 设置对应的 Curios 装备槽位标识（默认 ring） */
        curioSlot(slotIdentifier: CurioSlotId): this
        /** 自定义注册到 irons_jewelry:jewelry_type 的类型 ID（默认与物品 ID 相同） */
        jewelryTypeId(typeId: string): this
        /** 设置是否自动将该物品加入对应的 #curios:<curioSlot> 物品标签（默认 true） */
        autoCurioTag(enabled: boolean): this
        /** 设置动态模型在第三人称右手持握时的缩放倍率 */
        thirdPersonScale(scale: number): this
    }
}

declare namespace com.hp.irons_jewelry_js.kubejs.event {
    import MaterialBuilder = com.hp.irons_jewelry_js.kubejs.builder.MaterialBuilder
    import PartBuilder = com.hp.irons_jewelry_js.kubejs.builder.PartBuilder
    import PatternBuilder = com.hp.irons_jewelry_js.kubejs.builder.PatternBuilder
    import MaterialId = com.hp.irons_jewelry_js.kubejs.MaterialId
    import MaterialTagId = com.hp.irons_jewelry_js.kubejs.MaterialTagId
    import PartId = com.hp.irons_jewelry_js.kubejs.PartId
    import PatternId = com.hp.irons_jewelry_js.kubejs.PatternId
    import PatternTagId = com.hp.irons_jewelry_js.kubejs.PatternTagId

    /** 声明式珠宝数据注册与覆写事件 */
    interface IronsJewelryRegisterEventJS {
        /** 注册或覆写珠宝材料（省略命名空间默认 kubejs） */
        material(id: MaterialId, configurator?: (material: MaterialBuilder) => void): MaterialBuilder
        /** 快捷禁用已有材料（移除 ingredient 字段） */
        disableMaterial(id: MaterialId): MaterialBuilder
        /** 注册或覆写饰品部件（省略命名空间默认 kubejs） */
        part(id: PartId, configurator?: (part: PartBuilder) => void): PartBuilder
        /** 注册或覆写饰品图案蓝图（省略命名空间默认 kubejs） */
        pattern(id: PatternId, configurator?: (pattern: PatternBuilder) => void): PatternBuilder
        /** 向材料标签追加条目（replace=false，与本体合并） */
        addMaterialToTag(tagId: MaterialTagId, ...materialIds: MaterialId[]): this
        /** 向图案标签追加条目（replace=false，与本体合并） */
        addPatternToTag(tagId: PatternTagId, ...patternIds: PatternId[]): this
        /** 快捷将材料加入随机战利品黑名单 */
        blacklistMaterialLoot(...materialIds: MaterialId[]): this
        /** 开启后同步导出生成的 JSON 到 kubejs/exported/irons_jewelry_js/ 便于调试 */
        exportGeneratedJson(enabled: boolean): this
    }

    /** 自定义脚本触发动作事件上下文（IronsJewelryEvents.action） */
    interface JewelryActionEventJS {
        readonly actionId: net.minecraft.resources.ResourceLocation
        readonly level: net.minecraft.server.level.ServerLevel
        readonly quality: number
        readonly value: number
        readonly targetSelf: boolean
        readonly wearer: net.minecraft.server.level.ServerPlayer
        readonly player: net.minecraft.server.level.ServerPlayer
        readonly other: net.minecraft.world.entity.Entity | null
        readonly target: net.minecraft.world.entity.Entity | null
        readonly extra: java.util.Map<string, string>
        getActionId(): net.minecraft.resources.ResourceLocation
        getLevel(): net.minecraft.server.level.ServerLevel
        getQuality(): number
        getValue(): number
        isTargetSelf(): boolean
        getWearer(): net.minecraft.server.level.ServerPlayer
        getPlayer(): net.minecraft.server.level.ServerPlayer
        getOther(): net.minecraft.world.entity.Entity | null
        getTarget(): net.minecraft.world.entity.Entity | null
        getExtra(): java.util.Map<string, string>
        getExtra(key: string, fallback: string): string
        getExtraDouble(key: string, fallback: number): number
        getExtraInt(key: string, fallback: number): number
    }

    /** 珠宝工作台打造产出钩子事件（IronsJewelryEvents.craftResult，可取消） */
    interface JewelryCraftResultEventJS {
        readonly patternHolder: net.minecraft.core.Holder<io.redspace.ironsjewelry.core.data.PatternDefinition>
        readonly patternId: net.minecraft.resources.ResourceLocation | null
        readonly player: net.minecraft.world.entity.player.Player
        result: net.minecraft.world.item.ItemStack
        readonly originalResult: net.minecraft.world.item.ItemStack
        readonly jewelryData: io.redspace.ironsjewelry.core.data.JewelryData
        getPatternHolder(): net.minecraft.core.Holder<io.redspace.ironsjewelry.core.data.PatternDefinition>
        getPatternId(): net.minecraft.resources.ResourceLocation | null
        getPlayer(): net.minecraft.world.entity.player.Player
        getResult(): net.minecraft.world.item.ItemStack
        getOriginalResult(): net.minecraft.world.item.ItemStack
        setResult(stack: net.minecraft.world.item.ItemStack): void
        getJewelryData(): io.redspace.ironsjewelry.core.data.JewelryData
        /** 阻止本次珠宝工作台打造产出 */
        cancel(): void
    }
}

/** Iron's Jewelry JS 事件组（startup_scripts 与 server_scripts） */
declare const IronsJewelryEvents: {
    /** startup_scripts：声明式注册/覆写材料、部件、图案，自动生成客户端 7×1 调色板贴图与多语言翻译 */
    register(handler: (event: com.hp.irons_jewelry_js.kubejs.event.IronsJewelryRegisterEventJS) => void): void
    /** server_scripts：服务端 /reload 热重载数据包覆写与标签追加 */
    serverData(handler: (event: com.hp.irons_jewelry_js.kubejs.event.IronsJewelryRegisterEventJS) => void): void
    /** server_scripts：监听全部自定义脚本动作（irons_jewelry_js:script） */
    action(handler: (event: com.hp.irons_jewelry_js.kubejs.event.JewelryActionEventJS) => void): void
    /** server_scripts：按动作 ID 精确监听自定义脚本动作（支持 /reload 热更新） */
    action(actionId: string, handler: (event: com.hp.irons_jewelry_js.kubejs.event.JewelryActionEventJS) => void): void
    /** server_scripts：珠宝工作台合成产出钩子（可修改输出或 event.cancel() 阻止打造） */
    craftResult(handler: (event: com.hp.irons_jewelry_js.kubejs.event.JewelryCraftResultEventJS) => void): void
}

/** Iron's Jewelry 运行时全局工具绑定 */
declare const IronsJewelry: {
    /** 按指定图案 ID 与部件->材料映射创建成品饰品（未指定部件自动填充首个合法启用材料） */
    create(
        accessProvider: com.hp.irons_jewelry_js.kubejs.AccessProvider,
        patternId: com.hp.irons_jewelry_js.kubejs.PatternId,
        partMaterials?: Record<string, string> | null
    ): net.minecraft.world.item.ItemStack
    /** 生成指定图案的官方默认示例成品饰品 */
    createExample(
        accessProvider: com.hp.irons_jewelry_js.kubejs.AccessProvider,
        patternId: com.hp.irons_jewelry_js.kubejs.PatternId
    ): net.minecraft.world.item.ItemStack
    /** 生成指定图案的蓝图学习卷轴（irons_jewelry:recipe） */
    createPatternScroll(
        accessProvider: com.hp.irons_jewelry_js.kubejs.AccessProvider,
        patternId: com.hp.irons_jewelry_js.kubejs.PatternId
    ): net.minecraft.world.item.ItemStack
    /** 替换已有成品饰品指定部件的材料，返回保留附魔与命名的副本 */
    replacePartMaterial(
        accessProvider: com.hp.irons_jewelry_js.kubejs.AccessProvider,
        jewelryStack: net.minecraft.world.item.ItemStack,
        partId: com.hp.irons_jewelry_js.kubejs.PartId,
        materialId: com.hp.irons_jewelry_js.kubejs.MaterialId
    ): net.minecraft.world.item.ItemStack
    /** 判断给定物品是否为有效 Iron's Jewelry 饰品 */
    isJewelry(stack: net.minecraft.world.item.ItemStack | null): boolean
    /** 读取物品上的 JewelryData 数据组件 */
    getData(stack: net.minecraft.world.item.ItemStack | null): io.redspace.ironsjewelry.core.data.JewelryData
    /** 读取饰品使用的图案 ID（非有效饰品返回 null） */
    getPatternId(stack: net.minecraft.world.item.ItemStack | null): string | null
    /** 读取饰品全部部件及其对应材料 ID 映射 */
    getPartMaterials(stack: net.minecraft.world.item.ItemStack | null): java.util.Map<string, string>
    /** 反查给定原料物品对应的已启用珠宝材料 ID */
    getMaterialForItem(
        accessProvider: com.hp.irons_jewelry_js.kubejs.AccessProvider,
        stack: net.minecraft.world.item.ItemStack
    ): string | null
    /** 为玩家解锁指定蓝图图案并同步客户端 */
    unlockPattern(player: net.minecraft.world.entity.player.Player, patternId: com.hp.irons_jewelry_js.kubejs.PatternId): boolean
    /** 为玩家一键解锁全部已注册图案并同步客户端 */
    unlockAllPatterns(player: net.minecraft.world.entity.player.Player): number
    /** 检查玩家是否已解锁指定图案 */
    hasUnlockedPattern(player: net.minecraft.world.entity.player.Player, patternId: com.hp.irons_jewelry_js.kubejs.PatternId): boolean
    /** 获取玩家已解锁的全部图案 ID 列表 */
    getUnlockedPatterns(player: net.minecraft.world.entity.player.Player): java.util.List<string>
    /** 清空玩家已解锁的全部图案并同步客户端 */
    clearUnlockedPatterns(player: net.minecraft.world.entity.player.Player): void
    /** 获取玩家当前佩戴的全部有效饰品 ItemStack 列表 */
    getEquippedJewelry(player: net.minecraft.world.entity.player.Player): java.util.List<net.minecraft.world.item.ItemStack>
    /** 获取玩家当前佩戴饰品汇总生效的全部词条实例 */
    getEquippedBonuses(player: net.minecraft.world.entity.player.Player): java.util.List<io.redspace.ironsjewelry.core.data.BonusInstance>
    /** 查询全部已注册珠宝材料 ID */
    getMaterialIds(accessProvider: com.hp.irons_jewelry_js.kubejs.AccessProvider): java.util.List<string>
    /** 查询当前已启用的珠宝材料 ID */
    getEnabledMaterialIds(accessProvider: com.hp.irons_jewelry_js.kubejs.AccessProvider): java.util.List<string>
    /** 查询全部已注册饰品部件 ID */
    getPartIds(accessProvider: com.hp.irons_jewelry_js.kubejs.AccessProvider): java.util.List<string>
    /** 查询全部已注册饰品图案 ID */
    getPatternIds(accessProvider: com.hp.irons_jewelry_js.kubejs.AccessProvider): java.util.List<string>
    /** 查询全部已注册饰品部位类型（JewelryType）ID */
    getJewelryTypeIds(): java.util.List<string>
    /** 查询全部已注册触发动作（IAction）类型 ID */
    getActionIds(): java.util.List<string>
    /** 查询全部已注册加成词条（BonusType）类型 ID */
    getBonusTypeIds(): java.util.List<string>
}
