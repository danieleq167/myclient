package pl.client.gui;

import pl.client.MyClient;
import pl.client.module.impl.Colors;

public final class Theme {
    private Theme() {}

    /** Kolor akcentu (ARGB). offset przesuwa kolor w trybie rainbow. */
    public static int accent(int offset) {
        Colors c = MyClient.MODULES.get(Colors.class);
        float hue;
        if (c.rainbow.value) hue = ((System.currentTimeMillis() + offset * 12L) % 4000L) / 4000f;
        else hue = (float) (c.hue.value / 360.0);
        return 0xFF000000 | (java.awt.Color.HSBtoRGB(hue, 0.65f, 1f) & 0x00FFFFFF);
    }

    public static int withAlpha(int argb, int alpha) {
        return (argb & 0x00FFFFFF) | (alpha << 24);
    }
}
