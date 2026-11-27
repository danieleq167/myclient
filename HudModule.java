package pl.client.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import pl.client.MyClient;
import pl.client.gui.Theme;
import pl.client.module.Category;
import pl.client.module.Module;
import pl.client.setting.BoolSetting;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class HudModule extends Module {
    private final BoolSetting watermark = bool("Watermark", true);
    private final BoolSetting fps = bool("FPS", true);
    private final BoolSetting coords = bool("Coords", true);
    private final BoolSetting arrayList = bool("ArrayList", true);

    private int frames, fpsValue;
    private long lastFpsTime = System.currentTimeMillis();

    public HudModule() { super("HUD", Category.VISUAL); }

    @Override
    public void onRender2D(GuiGraphics g, Minecraft mc) {
        frames++;
        long now = System.currentTimeMillis();
        if (now - lastFpsTime >= 1000) { fpsValue = frames; frames = 0; lastFpsTime = now; }

        int y = 3;
        if (watermark.value) {
            String t = "MyClient";
            int w = mc.font.width(t);
            g.fill(2, y - 1, w + 9, y + 10, 0x90000000);
            g.fill(2, y - 1, 4, y + 10, Theme.accent(0));
            g.drawString(mc.font, t, 7, y + 1, Theme.accent(0), true);
            y += 14;
        }
        List<String> lines = new ArrayList<>();
        if (fps.value) lines.add("FPS: " + fpsValue);
        if (coords.value && mc.player != null)
            lines.add(String.format("XYZ: %.1f %.1f %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ()));
        for (String s : lines) {
            g.fill(2, y - 1, mc.font.width(s) + 8, y + 10, 0x70000000);
            g.drawString(mc.font, s, 5, y + 1, 0xFFFFFFFF, true);
            y += 12;
        }

        if (arrayList.value) {
            int sw = mc.getWindow().getGuiScaledWidth();
            List<Module> on = new ArrayList<>();
            for (Module m : MyClient.MODULES.all()) if (m.isEnabled()) on.add(m);
            on.sort(Comparator.comparingInt((Module m) -> -mc.font.width(m.name)));
            int ry = 3;
            int i = 0;
            for (Module m : on) {
                int w = mc.font.width(m.name);
                int x = sw - w - 7;
                int c = Theme.accent(i * 10);
                g.fill(x - 2, ry - 1, sw, ry + 10, 0x90000000);
                g.fill(sw - 2, ry - 1, sw, ry + 10, c);
                g.drawString(mc.font, m.name, x, ry + 1, c, true);
                ry += 11;
                i++;
            }
        }
    }
}
