package com.jeancarlo.dualcoords.client;

import net.minecraft.client.gui.Font;

public final class TextUtil {
    private static final String DOTS = "…";

    private TextUtil() {}

    /** Recorta s para que quepa en maxWidth píxeles, agregando "…". */
    public static String ellipsize(Font font, String s, int maxWidth) {
        if (font.width(s) <= maxWidth) return s;
        int end = s.length();
        while (end > 0 && font.width(s.substring(0, end) + DOTS) > maxWidth) end--;
        return s.substring(0, end) + DOTS;
    }

    /** Recorta por número de caracteres (para textos cortos como el estado del portal). */
    public static String shortName(String s, int maxChars) {
        return s.length() <= maxChars ? s : s.substring(0, maxChars - 1) + DOTS;
    }
}
