package pl.client.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import pl.client.setting.BoolSetting;
import pl.client.setting.NumSetting;
import pl.client.setting.Setting;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    private boolean enabled;

    protected Module(String name, Category category) {
        this.name = name;
        this.category = category;
    }

    protected BoolSetting bool(String n, boolean def) {
        BoolSetting s = new BoolSetting(n, def);
        settings.add(s);
        return s;
    }

    protected NumSetting num(String n, double def, double min, double max, double step) {
        NumSetting s = new NumSetting(n, def, min, max, step);
        settings.add(s);
        return s;
    }

    public boolean isEnabled() { return enabled; }
    public void toggle() { setEnabled(!enabled); }

    public void setEnabled(boolean e) {
        if (enabled == e) return;
        enabled = e;
        if (e) onEnable(); else onDisable();
    }

    public void onEnable() {}
    public void onDisable() {}
    public void onTick(Minecraft mc) {}
    public void onRender2D(GuiGraphics g, Minecraft mc) {}
}
