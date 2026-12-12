package com.mrsneack.client.modules;

import net.minecraft.text.MutableText;
import net.minecraft.text.Text;

public final class ColorManager {
    private ColorManager() {
    }

    public static Text color(Text text, String hex) {
        if (text instanceof MutableText mutable) {
            return mutable.withColor(parse(hex));
        }
        return text;
    }

    public static Text gradient(Text text, String hexFrom, String hexTo) {
        String value = text.getString();
        int from = parse(hexFrom);
        int to = parse(hexTo);
        int length = value.length();
        MutableText result = Text.empty();
        for (int i = 0; i < length; i++) {
            float t = length <= 1 ? 0.0f : (float) i / (float) (length - 1);
            int r = mix((from >> 16) & 0xFF, (to >> 16) & 0xFF, t);
            int g = mix((from >> 8) & 0xFF, (to >> 8) & 0xFF, t);
            int b = mix(from & 0xFF, to & 0xFF, t);
            result.append(Text.literal(String.valueOf(value.charAt(i))).withColor((r << 16) | (g << 8) | b));
        }
        return result;
    }

    private static int mix(int from, int to, float t) {
        return (int) (from + (to - from) * t);
    }

    private static int parse(String hex) {
        if (hex == null) {
            return 0xFFFFFF;
        }
        String value = hex.startsWith("#") ? hex.substring(1) : hex;
        try {
            return Integer.parseInt(value, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return 0xFFFFFF;
        }
    }
}
