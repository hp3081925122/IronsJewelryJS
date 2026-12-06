package com.hp.irons_jewelry_js.util;

import dev.latvian.mods.kubejs.client.LoadedTexture;

import java.awt.Color;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// 珠宝材质 7×1 调色板贴图生成器：支持单主色自动色相偏移生成 7 级明暗色阶，或按自定义颜色列表生成 ARGB 贴图。
public final class ColorPaletteGenerator {
    public static final int PALETTE_WIDTH = 7;

    private static final Map<String, Integer> PRESET_COLORS = createPresets();

    private ColorPaletteGenerator() {
    }

    // 解析十六进制字符串（支持 #RRGGBB / 0xRRGGBB / RRGGBB）、预设色名或整数 RGB
    public static int parseRgb(Object colorInput) {
        if (colorInput instanceof Number number) {
            return number.intValue() & 0xFFFFFF;
        }
        if (colorInput == null) {
            return 0xFFFFFF;
        }
        String raw = String.valueOf(colorInput).trim().toLowerCase(Locale.ROOT);
        if (raw.isEmpty()) {
            return 0xFFFFFF;
        }
        String normalizedKey = raw.replace('-', '_').replace(' ', '_');
        if (PRESET_COLORS.containsKey(normalizedKey)) {
            return PRESET_COLORS.get(normalizedKey);
        }
        if (raw.startsWith("#")) {
            raw = raw.substring(1);
        } else if (raw.startsWith("0x")) {
            raw = raw.substring(2);
        }
        if (raw.length() == 8) {
            raw = raw.substring(2);
        }
        if (raw.length() == 3) {
            raw = "" + raw.charAt(0) + raw.charAt(0)
                    + raw.charAt(1) + raw.charAt(1)
                    + raw.charAt(2) + raw.charAt(2);
        }
        try {
            return Integer.parseInt(raw, 16) & 0xFFFFFF;
        } catch (NumberFormatException ignored) {
            return 0xFFFFFF;
        }
    }

    // 根据单个主色自动推导对齐本体 7×1 调色板规律（深描边 -> 深暗 -> 暗调 -> 主色 -> 亮调 -> 镜面高光 -> 纯亮白）的色阶
    public static LoadedTexture buildFromBaseColor(int rgb) {
        int r = (rgb >> 16) & 0xFF;
        int g = (rgb >> 8) & 0xFF;
        int b = rgb & 0xFF;
        float[] hsb = Color.RGBtoHSB(r, g, b, null);
        float h = hsb[0];
        float s = hsb[1];
        float v = hsb[2];

        // 暗部轻微冷移、亮部轻微暖移，让宝石与金属呈现更自然的立体色阶
        int[] pixels = new int[PALETTE_WIDTH];
        pixels[0] = toArgb(shiftHue(h, -0.045F), clamp01(s * 1.15F), clamp01(Math.max(0.14F, v * 0.28F)));
        pixels[1] = toArgb(shiftHue(h, -0.025F), clamp01(s * 1.10F), clamp01(Math.max(0.24F, v * 0.52F)));
        pixels[2] = toArgb(shiftHue(h, -0.010F), clamp01(s * 1.04F), clamp01(Math.max(0.36F, v * 0.78F)));
        pixels[3] = 0xFF000000 | (rgb & 0xFFFFFF);
        pixels[4] = toArgb(shiftHue(h, 0.012F), clamp01(s * 0.72F), clamp01(Math.min(1.0F, v + (1.0F - v) * 0.45F)));
        pixels[5] = toArgb(shiftHue(h, 0.020F), clamp01(s * 0.34F), clamp01(Math.min(1.0F, v + (1.0F - v) * 0.78F)));
        pixels[6] = toArgb(shiftHue(h, 0.025F), clamp01(s * 0.08F), clamp01(Math.max(0.95F, v + (1.0F - v) * 0.94F)));

        return new LoadedTexture(PALETTE_WIDTH, 1, pixels, null);
    }

    // 根据自定义色阶列表生成 7×1 调色板贴图（列表长度不足或超过 7 时自动线性重采样至 7 级）
    public static LoadedTexture buildFromColorList(List<?> colors) {
        if (colors == null || colors.isEmpty()) {
            return buildFromBaseColor(0xFFFFFF);
        }
        if (colors.size() == 1) {
            return buildFromBaseColor(parseRgb(colors.get(0)));
        }
        int[] src = new int[colors.size()];
        for (int i = 0; i < colors.size(); i++) {
            src[i] = parseRgb(colors.get(i));
        }
        int[] pixels = new int[PALETTE_WIDTH];
        for (int i = 0; i < PALETTE_WIDTH; i++) {
            float pos = (float) i * (src.length - 1) / (float) (PALETTE_WIDTH - 1);
            int idx0 = Math.min(src.length - 1, (int) Math.floor(pos));
            int idx1 = Math.min(src.length - 1, idx0 + 1);
            float t = pos - idx0;
            pixels[i] = 0xFF000000 | lerpRgb(src[idx0], src[idx1], t);
        }
        return new LoadedTexture(PALETTE_WIDTH, 1, pixels, null);
    }

    private static int toArgb(float h, float s, float v) {
        return 0xFF000000 | (Color.HSBtoRGB(h, s, v) & 0xFFFFFF);
    }

    private static float shiftHue(float h, float delta) {
        float shifted = (h + delta) % 1.0F;
        return shifted < 0.0F ? shifted + 1.0F : shifted;
    }

    private static float clamp01(float val) {
        return Math.max(0.0F, Math.min(1.0F, val));
    }

    private static int lerpRgb(int c0, int c1, float t) {
        int r = Math.round(((c0 >> 16) & 0xFF) * (1.0F - t) + ((c1 >> 16) & 0xFF) * t);
        int g = Math.round(((c0 >> 8) & 0xFF) * (1.0F - t) + ((c1 >> 8) & 0xFF) * t);
        int b = Math.round((c0 & 0xFF) * (1.0F - t) + (c1 & 0xFF) * t);
        return ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
    }

    private static Map<String, Integer> createPresets() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("white", 0xF9FFFE);
        map.put("light_gray", 0x9D9D97);
        map.put("gray", 0x474F52);
        map.put("black", 0x1D1D21);
        map.put("brown", 0x835432);
        map.put("red", 0xD92B3A);
        map.put("orange", 0xF9801D);
        map.put("yellow", 0xFED83D);
        map.put("lime", 0x80C71F);
        map.put("green", 0x2AB859);
        map.put("cyan", 0x24C4C4);
        map.put("light_blue", 0x4FC3F7);
        map.put("blue", 0x3C68D9);
        map.put("purple", 0x9B4DCA);
        map.put("magenta", 0xD94EC8);
        map.put("pink", 0xF38BAA);
        map.put("iron", 0xC4C4C4);
        map.put("steel", 0x6F7B84);
        map.put("silver", 0xCFD6E3);
        map.put("gold", 0xE9B115);
        map.put("copper", 0xC46C44);
        map.put("bronze", 0xB27A3F);
        map.put("netherite", 0x5C525C);
        map.put("diamond", 0x33EBCB);
        map.put("emerald", 0x17DD62);
        map.put("ruby", 0xE52538);
        map.put("sapphire", 0x2F7BE5);
        map.put("amethyst", 0xA96BE0);
        map.put("topaz", 0xF5B627);
        map.put("peridot", 0x7ED93B);
        map.put("onyx", 0x3A3542);
        map.put("garnet", 0xA81D3A);
        map.put("moonstone", 0x9AD9E6);
        map.put("mythril", 0x4FD1E8);
        return map;
    }
}
