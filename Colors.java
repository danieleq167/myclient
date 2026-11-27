package pl.client.module.impl;

import pl.client.module.Category;
import pl.client.module.Module;
import pl.client.setting.BoolSetting;
import pl.client.setting.NumSetting;

/** Ustawienia kolorów GUI i HUD (działa niezależnie od włączenia). */
public class Colors extends Module {
    public final BoolSetting rainbow = bool("Rainbow", true);
    public final NumSetting hue = num("Hue", 140, 0, 360, 1);

    public Colors() { super("Colors", Category.VISUAL); }
}
