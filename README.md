# Iron's Jewelry JS (`irons_jewelry_js`)

> - 完整文档（English / 简体中文）：https://github.com/hp3081925122/IronsJewelryJS/wiki
> - CurseForge：https://www.curseforge.com/minecraft/mc-mods/irons-jewelry-js

面向 **Minecraft 1.21.1 NeoForge** 的 **Iron's Gems 'n Jewelry** KubeJS 7 附属模组，既支持纯脚本声明式生成数据包、自动推导 7×1 调色板贴图与多语言翻译，也突破了纯数据包限制，支持注册新饰品部位类型、编写可 `/reload` 热重载的自定义 JS 触发动作、拦截/改写珠宝打造产出以及运行时操作饰品与玩家图鉴。

## 1. 启动期声明材料、部件、图案与新饰品类型（`kubejs/startup_scripts/irons_jewelry.js`）

> `startup_scripts` 在服务端和客户端均会执行，自动同步生成数据包 JSON、客户端 7×1 调色板贴图、模型与中英文翻译。

```js
// 1) 注册全新的饰品部位类型（突破纯数据包只能做戒指/项链的限制）
StartupEvents.registry('item', event => {
  event.create('mypack:bracelet', 'irons_jewelry:jewelry')
    .curioSlot('bracelet')      // 自动加入 #curios:bracelet 标签
    .thirdPersonScale(0.45)     // 自动生成 atlas_api 动态珠宝模型
    .displayName('Jewelry Bracelet')
})

// 2) 声明式注册/覆写材料、部件与图案
IronsJewelryEvents.register(event => {
  // 可选：把生成的 JSON 导出到 kubejs/exported/irons_jewelry_js/ 方便核对
  // event.exportGeneratedJson(true)

  // 新增自定义材料：单主色自动生成 7×1 色阶调色板，无需手动做图
  event.material('mypack:mythril', m => {
    m.tag('c:ingots/mythril')       // 或 m.item('minecraft:echo_shard')
      .quality(2.4)
      .color('#4fd1e8')             // 亦可用 .paletteColors([...]) 或 .palette('irons_jewelry:palettes/diamond')
      .metal()                      // 自动加入 #irons_jewelry:metal
      .attribute('minecraft:generic.movement_speed', 0.06, 'add_multiplied_base')
      .positiveEffect('minecraft:haste')
      .negativeEffect('minecraft:slowness')
      .action(a => a
        .script('mypack:chain_lightning', 4.0, 2.0) // 绑定自定义 JS 动作（基础 4 + 2×品质）
        .extra('radius', 4)
        .tooltipText('Deals %s Chain Lightning damage', '释放连锁闪电造成 %s 点伤害')
      )
      .displayName('en_us', 'Mythril')
      .displayName('zh_cn', '秘银')
  })

  // 禁用某个本体材料（仅需一行）
  // event.disableMaterial('irons_jewelry:copper')

  // 新增自定义部件
  event.part('mypack:royal_gem', p => {
    p.gemOnly()
      .baseTexture('irons_jewelry:item/base/gem_round')
      .paletteKey('irons_jewelry:palettes/gold')
      .displayName('en_us', 'Royal Gem')
      .displayName('zh_cn', '皇家主石')
  })

  // 新增自定义图案（蓝图）
  event.pattern('mypack:thunder_signet', p => {
    p.ring() // 或 p.necklace() 或 p.type('mypack:bracelet')
      .partForQuality('irons_jewelry:band_gem')
      .qualityMultiplier(1.75)
      .lockedByDefault()
      .highQualityLoot()            // 自动加入高阶战利品池
      .traderSellable()             // 自动加入珠宝匠售卖池
      .part('irons_jewelry:band_gem', 6)
      .part('mypack:royal_gem', 2, b => {
        b.attributeBonus(1.2)
        b.onAttack(100, -10)        // 攻击触发（冷却 100 - 10×品质 ticks）
      })
      .displayName('en_us', 'Thunder Signet')
      .displayName('zh_cn', '雷霆印戒')
  })
})
```

## 2. 服务端热重载脚本（`kubejs/server_scripts/irons_jewelry.js`）

```js
// 1) 监听自定义 JS 触发动作（支持 /reload 热更新逻辑）
IronsJewelryEvents.action('mypack:chain_lightning', event => {
  const target = event.target
  if (!target) return
  const damage = event.value
  const radius = event.getExtraDouble('radius', 3.0)
  target.hurt(event.level.damageSources().lightningBolt(), damage)
  event.player.tell(`触发连锁闪电：伤害 ${damage.toFixed(1)}，范围 ${radius}`)
})

// 2) 拦截或改写珠宝工作台合成产出
IronsJewelryEvents.craftResult(event => {
  if (event.patternId == 'mypack:thunder_signet') {
    // 可以给成品附魔、改名，或按阶段调用 event.cancel() 阻止打造
  }
})

// 3) 服务端热重载覆写数值或标签（改完直接 /reload 生效）
IronsJewelryEvents.serverData(event => {
  event.blacklistMaterialLoot('irons_jewelry:allthemodium', 'irons_jewelry:unobtainium')
})

// 4) 运行时全局工具 IronsJewelry.*
PlayerEvents.loggedIn(event => {
  // 给玩家解锁图案并同步客户端
  IronsJewelry.unlockPattern(event.player, 'mypack:thunder_signet')

  // 构造指定部件材料的成品饰品或蓝图卷轴
  const ring = IronsJewelry.create(event.level, 'irons_jewelry:gemset_ring', {
    'irons_jewelry:band_gem': 'irons_jewelry:gold',
    'irons_jewelry:gem_round': 'irons_jewelry:ruby'
  })
  const scroll = IronsJewelry.createPatternScroll(event.level, 'mypack:thunder_signet')
})
```

## 3. ProbeJS 与 VS Code 智能提示

本模组内置完整的双层类型提示支持，无需额外配置或硬依赖 ProbeJS：

- **KubeJS 7 / ProbeJS 7 & 8 动态扫描**：所有脚本事件、构建器与全局工具类均标注了 `@Info`、`@Param`、`@ReturnsSelf`、`@HideFromJS`，并启用了编译参数 `-parameters` 保留真实参数名；在游戏内执行 `/probejs dump` 即可生成带中文文档、精确参数名与链式返回类型的补全定义。
- **静态声明文档**：JAR 内置 `probejs.documents.txt` 与 [`src/main/resources/docs/irons_jewelry_js.d.ts`](src/main/resources/docs/irons_jewelry_js.d.ts)，提供本体全部内置材料、部件、图案、调色板、基础贴图、加成类型与属性运算枚举的字面量补全。

