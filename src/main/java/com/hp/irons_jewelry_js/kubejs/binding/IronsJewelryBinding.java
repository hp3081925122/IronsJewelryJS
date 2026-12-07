package com.hp.irons_jewelry_js.kubejs.binding;

import dev.latvian.mods.kubejs.typings.Info;
import dev.latvian.mods.kubejs.typings.Param;
import io.redspace.ironsjewelry.core.data.BonusInstance;
import io.redspace.ironsjewelry.core.data.JewelryData;
import io.redspace.ironsjewelry.core.data.MaterialDefinition;
import io.redspace.ironsjewelry.core.data.PartDefinition;
import io.redspace.ironsjewelry.core.data.PartIngredient;
import io.redspace.ironsjewelry.core.data.PatternDefinition;
import io.redspace.ironsjewelry.core.data.PlayerData;
import io.redspace.ironsjewelry.item.PatternRecipeItem;
import io.redspace.ironsjewelry.registry.IronsJewelryRegistries;
import io.redspace.ironsjewelry.utils.Utils;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// KubeJS 全局运行时绑定工具（脚本中通过 IronsJewelry.* 调用）：支持构造饰品、读写部件、发放蓝图卷轴、解锁玩家图鉴及查询注册表。
@Info("Iron's Jewelry 运行时全局工具（IronsJewelry.*）：支持构造饰品、替换部件材料、生成蓝图卷轴、读写玩家已解锁图鉴及查询注册表。")
public final class IronsJewelryBinding {
    private IronsJewelryBinding() {
    }

    @Info(value = "按指定图案 ID 与部件->材料映射创建成品饰品（未显式指定的部件自动挑选首个合法启用材料）", params = {
            @Param(name = "accessProvider", value = "注册表访问上下文：支持 Level、MinecraftServer、Player 或 RegistryAccess"),
            @Param(name = "patternId", value = "图案 ID（省略命名空间默认 irons_jewelry）"),
            @Param(name = "partMaterials", value = "部件 ID -> 材料 ID 映射表（可传 null 全部自动填充）")
    })
    public static ItemStack create(Object accessProvider, String patternId, @Nullable Map<String, String> partMaterials) {
        RegistryAccess access = resolveAccess(accessProvider);
        if (access == null) {
            return ItemStack.EMPTY;
        }
        ResourceLocation patRl = parseDefaultNs(patternId, "irons_jewelry");
        if (patRl == null) {
            return ItemStack.EMPTY;
        }
        Registry<PatternDefinition> patReg = IronsJewelryRegistries.patternRegistry(access);
        Registry<MaterialDefinition> matReg = IronsJewelryRegistries.materialRegistry(access);
        Optional<Holder.Reference<PatternDefinition>> patOpt = patReg.getHolder(patRl);
        if (patOpt.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Holder<PatternDefinition> patHolder = patOpt.get();

        // 整理脚本传入的部件 ID 映射（同时兼容省略 irons_jewelry: 前缀的简写）
        Map<ResourceLocation, ResourceLocation> requested = new HashMap<>();
        if (partMaterials != null) {
            for (Map.Entry<String, String> entry : partMaterials.entrySet()) {
                ResourceLocation pId = parseDefaultNs(entry.getKey(), "irons_jewelry");
                ResourceLocation mId = parseDefaultNs(entry.getValue(), "irons_jewelry");
                if (pId != null && mId != null) {
                    requested.put(pId, mId);
                }
            }
        }

        List<Holder<MaterialDefinition>> enabledMaterials = Utils.getEnabledMaterials(access);
        Map<Holder<PartDefinition>, Holder<MaterialDefinition>> partsMap = new HashMap<>();
        for (PartIngredient ingredient : patHolder.value().partTemplate()) {
            Holder<PartDefinition> partHolder = ingredient.part();
            ResourceLocation partKey = partHolder.unwrapKey().map(k -> k.location()).orElse(null);
            Holder<MaterialDefinition> chosen = null;

            if (partKey != null && requested.containsKey(partKey)) {
                chosen = matReg.getHolder(requested.get(partKey)).orElse(null);
            }
            if (chosen == null) {
                // 未显式指定时自动挑选首个对该部件合法的启用材料
                for (Holder<MaterialDefinition> candidate : enabledMaterials) {
                    if (partHolder.value().canUseMaterial(candidate)) {
                        chosen = candidate;
                        break;
                    }
                }
            }
            if (chosen == null) {
                return ItemStack.EMPTY;
            }
            partsMap.put(partHolder, chosen);
        }

        ItemStack stack = new ItemStack(patHolder.value().jewelryType().item().value());
        JewelryData.set(stack, new JewelryData(patHolder, partsMap));
        return stack;
    }

    @Info(value = "生成指定图案的官方默认示例成品饰品（服务端安全实现，完整保留图案注册表 Key）", params = {
            @Param(name = "accessProvider", value = "Level、MinecraftServer、Player 或 RegistryAccess"),
            @Param(name = "patternId", value = "图案 ID")
    })
    public static ItemStack createExample(Object accessProvider, String patternId) {
        RegistryAccess access = resolveAccess(accessProvider);
        if (access == null) {
            return ItemStack.EMPTY;
        }
        ResourceLocation patRl = parseDefaultNs(patternId, "irons_jewelry");
        if (patRl == null) {
            return ItemStack.EMPTY;
        }
        Optional<Holder.Reference<PatternDefinition>> patOpt = IronsJewelryRegistries.patternRegistry(access).getHolder(patRl);
        if (patOpt.isEmpty()) {
            return ItemStack.EMPTY;
        }
        Holder.Reference<PatternDefinition> patHolder = patOpt.get();
        Optional<Holder.Reference<MaterialDefinition>> exampleMatOpt = IronsJewelryRegistries.materialRegistry(access)
                .getHolder(ResourceLocation.fromNamespaceAndPath("irons_jewelry", "example"));
        List<Holder<MaterialDefinition>> enabledMaterials = exampleMatOpt.isPresent() ? List.of() : Utils.getEnabledMaterials(access);

        Map<Holder<PartDefinition>, Holder<MaterialDefinition>> partsMap = new HashMap<>();
        for (PartIngredient ingredient : patHolder.value().partTemplate()) {
            Holder<PartDefinition> partHolder = ingredient.part();
            Holder<MaterialDefinition> chosen = exampleMatOpt.orElse(null);
            if (chosen == null) {
                for (Holder<MaterialDefinition> candidate : enabledMaterials) {
                    if (partHolder.value().canUseMaterial(candidate)) {
                        chosen = candidate;
                        break;
                    }
                }
            }
            if (chosen == null) {
                return ItemStack.EMPTY;
            }
            partsMap.put(partHolder, chosen);
        }

        ItemStack stack = new ItemStack(patHolder.value().jewelryType().item().value());
        JewelryData.set(stack, JewelryData.renderable(patHolder, partsMap));
        return stack;
    }

    @Info(value = "生成指定图案的蓝图学习卷轴物品（irons_jewelry:recipe）", params = {
            @Param(name = "accessProvider", value = "Level、MinecraftServer、Player 或 RegistryAccess"),
            @Param(name = "patternId", value = "图案 ID")
    })
    public static ItemStack createPatternScroll(Object accessProvider, String patternId) {
        RegistryAccess access = resolveAccess(accessProvider);
        if (access == null) {
            return ItemStack.EMPTY;
        }
        ResourceLocation patRl = parseDefaultNs(patternId, "irons_jewelry");
        if (patRl == null) {
            return ItemStack.EMPTY;
        }
        Optional<Holder.Reference<PatternDefinition>> patOpt = IronsJewelryRegistries.patternRegistry(access).getHolder(patRl);
        return patOpt.map(PatternRecipeItem::of).orElse(ItemStack.EMPTY);
    }

    @Info(value = "替换已有成品饰品中指定部件的材料，返回副本并保留原附魔、命名等组件（若部件或材料不合法则返回空 ItemStack）", params = {
            @Param(name = "accessProvider", value = "Level、MinecraftServer、Player 或 RegistryAccess"),
            @Param(name = "jewelryStack", value = "原始成品饰品 ItemStack"),
            @Param(name = "partId", value = "目标部件 ID"),
            @Param(name = "materialId", value = "替换后的新材料 ID")
    })
    public static ItemStack replacePartMaterial(Object accessProvider, ItemStack jewelryStack, String partId, String materialId) {
        if (jewelryStack == null || jewelryStack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        JewelryData data = JewelryData.get(jewelryStack);
        if (!data.isValid() || data.pattern() == null) {
            return ItemStack.EMPTY;
        }
        RegistryAccess access = resolveAccess(accessProvider);
        if (access == null) {
            return ItemStack.EMPTY;
        }
        ResourceLocation partRl = parseDefaultNs(partId, "irons_jewelry");
        ResourceLocation matRl = parseDefaultNs(materialId, "irons_jewelry");
        if (partRl == null || matRl == null) {
            return ItemStack.EMPTY;
        }
        Optional<Holder.Reference<PartDefinition>> partOpt = IronsJewelryRegistries.partRegistry(access).getHolder(partRl);
        Optional<Holder.Reference<MaterialDefinition>> matOpt = IronsJewelryRegistries.materialRegistry(access).getHolder(matRl);
        if (partOpt.isEmpty() || matOpt.isEmpty()) {
            return ItemStack.EMPTY;
        }
        if (!data.parts().containsKey(partOpt.get()) || !partOpt.get().value().canUseMaterial(matOpt.get())) {
            return ItemStack.EMPTY;
        }
        Map<Holder<PartDefinition>, Holder<MaterialDefinition>> updated = new HashMap<>(data.parts());
        updated.put(partOpt.get(), matOpt.get());
        ItemStack copy = jewelryStack.copyWithCount(1);
        JewelryData.set(copy, new JewelryData(data.pattern(), updated));
        return copy;
    }

    @Info(value = "判断给定 ItemStack 是否带有有效的 Iron's Jewelry 饰品数据", params = {
            @Param(name = "stack", value = "待检测物品")
    })
    public static boolean isJewelry(@Nullable ItemStack stack) {
        return stack != null && !stack.isEmpty() && JewelryData.get(stack).isValid();
    }

    @Info(value = "读取物品上的 JewelryData 组件（非饰品返回 JewelryData.NONE）", params = {
            @Param(name = "stack", value = "饰品物品")
    })
    public static JewelryData getData(@Nullable ItemStack stack) {
        return stack == null || stack.isEmpty() ? JewelryData.NONE : JewelryData.get(stack);
    }

    @Info(value = "获取饰品物品所使用的图案 ID 字符串（非有效饰品返回 null）", params = {
            @Param(name = "stack", value = "饰品物品")
    })
    @Nullable
    public static String getPatternId(@Nullable ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        JewelryData data = JewelryData.get(stack);
        if (!data.isValid() || data.pattern() == null) {
            return null;
        }
        return data.pattern().unwrapKey().map(k -> k.location().toString()).orElse(null);
    }

    @Info(value = "读取饰品全部部件及其对应材料 ID 映射（Map<部件ID, 材料ID>）", params = {
            @Param(name = "stack", value = "饰品物品")
    })
    public static Map<String, String> getPartMaterials(@Nullable ItemStack stack) {
        Map<String, String> result = new LinkedHashMap<>();
        if (stack == null || stack.isEmpty()) {
            return result;
        }
        JewelryData data = JewelryData.get(stack);
        if (!data.isValid()) {
            return result;
        }
        for (Map.Entry<Holder<PartDefinition>, Holder<MaterialDefinition>> entry : data.parts().entrySet()) {
            String partKey = entry.getKey().unwrapKey().map(k -> k.location().toString()).orElse(null);
            String matKey = entry.getValue().unwrapKey().map(k -> k.location().toString()).orElse(null);
            if (partKey != null && matKey != null) {
                result.put(partKey, matKey);
            }
        }
        return result;
    }

    @Info(value = "反查给定原料物品对应的已启用珠宝材料 ID（无匹配返回 null）", params = {
            @Param(name = "accessProvider", value = "Level、MinecraftServer、Player 或 RegistryAccess"),
            @Param(name = "stack", value = "待查询的原料 ItemStack")
    })
    @Nullable
    public static String getMaterialForItem(Object accessProvider, ItemStack stack) {
        RegistryAccess access = resolveAccess(accessProvider);
        if (access == null || stack == null || stack.isEmpty()) {
            return null;
        }
        return Utils.getMaterialForIngredient(access, stack)
                .flatMap(holder -> holder.unwrapKey().map(k -> k.location().toString()))
                .orElse(null);
    }

    @Info(value = "为玩家解锁指定蓝图图案并自动同步给客户端（返回是否本次新解锁）", params = {
            @Param(name = "player", value = "目标玩家"),
            @Param(name = "patternId", value = "图案 ID")
    })
    public static boolean unlockPattern(Player player, String patternId) {
        if (player == null) {
            return false;
        }
        ResourceLocation patRl = parseDefaultNs(patternId, "irons_jewelry");
        if (patRl == null) {
            return false;
        }
        Optional<Holder.Reference<PatternDefinition>> patOpt =
                IronsJewelryRegistries.patternRegistry(player.level().registryAccess()).getHolder(patRl);
        if (patOpt.isEmpty()) {
            return false;
        }
        PlayerData data = PlayerData.get(player);
        if (player instanceof ServerPlayer serverPlayer) {
            return data.learnAndSync(serverPlayer, patOpt.get());
        }
        return data.learn(patOpt.get());
    }

    @Info(value = "为玩家一键解锁全部已注册图案并同步客户端（返回本次新解锁数量）", params = {
            @Param(name = "player", value = "目标玩家")
    })
    public static int unlockAllPatterns(Player player) {
        if (player == null) {
            return 0;
        }
        PlayerData data = PlayerData.get(player);
        int newlyUnlocked = 0;
        for (Holder.Reference<PatternDefinition> holder : IronsJewelryRegistries.patternRegistry(player.level().registryAccess()).holders().toList()) {
            if (data.learn(holder)) {
                newlyUnlocked++;
            }
        }
        if (newlyUnlocked > 0 && player instanceof ServerPlayer serverPlayer) {
            data.sync(serverPlayer);
        }
        return newlyUnlocked;
    }

    @Info(value = "检查玩家是否已经学习指定蓝图图案", params = {
            @Param(name = "player", value = "目标玩家"),
            @Param(name = "patternId", value = "图案 ID")
    })
    public static boolean hasUnlockedPattern(Player player, String patternId) {
        if (player == null) {
            return false;
        }
        ResourceLocation patRl = parseDefaultNs(patternId, "irons_jewelry");
        if (patRl == null) {
            return false;
        }
        Optional<Holder.Reference<PatternDefinition>> patOpt =
                IronsJewelryRegistries.patternRegistry(player.level().registryAccess()).getHolder(patRl);
        return patOpt.isPresent() && PlayerData.get(player).isLearned(patOpt.get());
    }

    @Info(value = "获取玩家当前已解锁的全部蓝图图案 ID 列表", params = {
            @Param(name = "player", value = "目标玩家")
    })
    public static List<String> getUnlockedPatterns(Player player) {
        List<String> list = new ArrayList<>();
        if (player == null) {
            return list;
        }
        for (Holder<PatternDefinition> holder : PlayerData.get(player).getLearnedPatterns()) {
            holder.unwrapKey().ifPresent(k -> list.add(k.location().toString()));
        }
        return list;
    }

    @Info(value = "清空玩家已解锁的全部蓝图图案并同步客户端", params = {
            @Param(name = "player", value = "目标玩家")
    })
    public static void clearUnlockedPatterns(Player player) {
        if (player == null) {
            return;
        }
        PlayerData data = PlayerData.get(player);
        data.clear();
        if (player instanceof ServerPlayer serverPlayer) {
            data.sync(serverPlayer);
        }
    }

    @Info(value = "获取玩家当前在 Curios 栏位佩戴的全部有效饰品 ItemStack 列表", params = {
            @Param(name = "player", value = "目标玩家")
    })
    public static List<ItemStack> getEquippedJewelry(Player player) {
        return player == null ? List.of() : Utils.getEquippedJewelry(player);
    }

    @Info(value = "获取玩家当前佩戴饰品汇总生效的全部 BonusInstance 列表", params = {
            @Param(name = "player", value = "目标玩家")
    })
    public static List<BonusInstance> getEquippedBonuses(Player player) {
        return player == null ? List.of() : Utils.getEquippedBonuses(player);
    }

    @Info(value = "查询全部已注册的珠宝材料 ID（按字典序排列）", params = {
            @Param(name = "accessProvider", value = "Level、MinecraftServer、Player 或 RegistryAccess")
    })
    public static List<String> getMaterialIds(Object accessProvider) {
        RegistryAccess access = resolveAccess(accessProvider);
        if (access == null) {
            return List.of();
        }
        return IronsJewelryRegistries.materialRegistry(access).keySet().stream()
                .map(ResourceLocation::toString).sorted().toList();
    }

    @Info(value = "查询当前启用的珠宝材料 ID 列表（仅含存在有效原料物品的材料）", params = {
            @Param(name = "accessProvider", value = "Level、MinecraftServer、Player 或 RegistryAccess")
    })
    public static List<String> getEnabledMaterialIds(Object accessProvider) {
        RegistryAccess access = resolveAccess(accessProvider);
        if (access == null) {
            return List.of();
        }
        return Utils.getEnabledMaterials(access).stream()
                .flatMap(h -> h.unwrapKey().stream())
                .map(k -> k.location().toString()).sorted().toList();
    }

    @Info(value = "查询全部已注册的饰品部件 ID（按字典序排列）", params = {
            @Param(name = "accessProvider", value = "Level、MinecraftServer、Player 或 RegistryAccess")
    })
    public static List<String> getPartIds(Object accessProvider) {
        RegistryAccess access = resolveAccess(accessProvider);
        if (access == null) {
            return List.of();
        }
        return IronsJewelryRegistries.partRegistry(access).keySet().stream()
                .map(ResourceLocation::toString).sorted().toList();
    }

    @Info(value = "查询全部已注册的饰品图案 ID（按字典序排列）", params = {
            @Param(name = "accessProvider", value = "Level、MinecraftServer、Player 或 RegistryAccess")
    })
    public static List<String> getPatternIds(Object accessProvider) {
        RegistryAccess access = resolveAccess(accessProvider);
        if (access == null) {
            return List.of();
        }
        return IronsJewelryRegistries.patternRegistry(access).keySet().stream()
                .map(ResourceLocation::toString).sorted().toList();
    }

    @Info("查询全部已注册的饰品部位类型（JewelryType）ID 列表")
    public static List<String> getJewelryTypeIds() {
        return IronsJewelryRegistries.JEWELRY_TYPE_REGISTRY.keySet().stream()
                .map(ResourceLocation::toString).sorted().toList();
    }

    @Info("查询全部已注册的触发动作（IAction）类型 ID 列表")
    public static List<String> getActionIds() {
        return IronsJewelryRegistries.ACTION_REGISTRY.keySet().stream()
                .map(ResourceLocation::toString).sorted().toList();
    }

    @Info("查询全部已注册的加成词条（BonusType）类型 ID 列表")
    public static List<String> getBonusTypeIds() {
        return IronsJewelryRegistries.BONUS_TYPE_REGISTRY.keySet().stream()
                .map(ResourceLocation::toString).sorted().toList();
    }

    @Nullable
    private static RegistryAccess resolveAccess(@Nullable Object provider) {
        if (provider instanceof RegistryAccess access) {
            return access;
        }
        if (provider instanceof Level level) {
            return level.registryAccess();
        }
        if (provider instanceof MinecraftServer server) {
            return server.registryAccess();
        }
        if (provider instanceof Player player) {
            return player.level().registryAccess();
        }
        return null;
    }

    @Nullable
    private static ResourceLocation parseDefaultNs(@Nullable String raw, String defaultNamespace) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String clean = raw.trim();
        if (!clean.contains(":")) {
            clean = defaultNamespace + ":" + clean;
        }
        return ResourceLocation.tryParse(clean);
    }
}
