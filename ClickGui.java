package pl.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import pl.client.MyClient;
import pl.client.module.Category;
import pl.client.module.Module;
import pl.client.setting.BoolSetting;
import pl.client.setting.NumSetting;
import pl.client.setting.Setting;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ClickGui extends Screen {
    private static final int W = 112, HEAD_H = 18, ROW_H = 15, SET_H = 14;

    private static class Panel { int x, y; boolean open = true; }

    // Stan trzymany statycznie, żeby pozycje paneli przetrwały zamknięcie GUI.
    private static final Map<Category, Panel> PANELS = new EnumMap<>(Category.class);
    private static final Set<Module> EXPANDED = new HashSet<>();
    private static final Map<Module, Float> ANIM = new HashMap<>();

    static {
        int x = 30;
        for (Category c : Category.values()) {
            Panel p = new Panel();
            p.x = x; p.y = 30;
            PANELS.put(c, p);
            x += W + 12;
        }
    }

    private Category dragging;
    private int dragOffX, dragOffY;
    private NumSetting sliding;
    private int slideX;

    public ClickGui() { super(Component.literal("ClickGUI")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float delta) {
        g.fill(0, 0, width, height, 0x70000000);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        super.render(g, mx, my, delta);
        int idx = 0;
        for (Category c : Category.values()) {
            Panel p = PANELS.get(c);
            int accent = Theme.accent(idx * 40);

            // nagłówek
            g.fill(p.x, p.y, p.x + W, p.y + HEAD_H, 0xF0141414);
            g.fill(p.x, p.y + HEAD_H - 2, p.x + W, p.y + HEAD_H, accent);
            g.drawString(font, c.label, p.x + 6, p.y + 5, 0xFFFFFFFF, true);
            g.drawString(font, p.open ? "-" : "+", p.x + W - 10, p.y + 5, accent, true);

            if (p.open) {
                int y = p.y + HEAD_H;
                for (Module m : MyClient.MODULES.byCategory(c)) {
                    boolean hover = mx >= p.x && mx < p.x + W && my >= y && my < y + ROW_H;
                    float a = ANIM.getOrDefault(m, 0f);
                    a += ((m.isEnabled() ? 1f : 0f) - a) * 0.25f;
                    ANIM.put(m, a);

                    g.fill(p.x, y, p.x + W, y + ROW_H, hover ? 0xF0303030 : 0xF01E1E1E);
                    if (a > 0.02f) g.fill(p.x, y, p.x + (int) (W * a), y + ROW_H, Theme.withAlpha(accent, 0x90));
                    g.drawString(font, m.name, p.x + 6, y + 4, m.isEnabled() ? 0xFFFFFFFF : 0xFFBBBBBB, true);
                    if (!m.settings.isEmpty())
                        g.drawString(font, EXPANDED.contains(m) ? "v" : ">", p.x + W - 10, y + 4, 0xFF888888, true);
                    y += ROW_H;

                    if (EXPANDED.contains(m)) {
                        for (Setting s : m.settings) {
                            g.fill(p.x, y, p.x + W, y + SET_H, 0xF0121212);
                            g.fill(p.x, y, p.x + 2, y + SET_H, accent);
                            if (s instanceof BoolSetting b) {
                                g.drawString(font, b.name, p.x + 8, y + 3, 0xFFDDDDDD, true);
                                g.fill(p.x + W - 16, y + 3, p.x + W - 6, y + SET_H - 3, 0xFF333333);
                                if (b.value) g.fill(p.x + W - 15, y + 4, p.x + W - 7, y + SET_H - 4, accent);
                            } else if (s instanceof NumSetting n) {
                                int fillW = (int) ((W - 2) * n.ratio());
                                g.fill(p.x + 2, y, p.x + 2 + fillW, y + SET_H, Theme.withAlpha(accent, 0x70));
                                String t = n.name + ": " + (n.step >= 1 ? String.valueOf((int) n.value) : String.format("%.1f", n.value));
                                g.drawString(font, t, p.x + 8, y + 3, 0xFFDDDDDD, true);
                            }
                            y += SET_H;
                        }
                    }
                }
                g.fill(p.x, y, p.x + W, y + 2, accent);
            }
            idx++;
        }
        g.drawString(font, "RShift - zamknij | LPM - wlacz | PPM - ustawienia | przeciagnij naglowek", 6, height - 12, 0xFF888888, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int button = event.button();
        for (Category c : Category.values()) {
            Panel p = PANELS.get(c);
            if (mx >= p.x && mx < p.x + W && my >= p.y && my < p.y + HEAD_H) {
                if (button == 0) { dragging = c; dragOffX = (int) (mx - p.x); dragOffY = (int) (my - p.y); }
                else if (button == 1) p.open = !p.open;
                return true;
            }
            if (!p.open) continue;
            int y = p.y + HEAD_H;
            for (Module m : MyClient.MODULES.byCategory(c)) {
                if (mx >= p.x && mx < p.x + W && my >= y && my < y + ROW_H) {
                    if (button == 0) m.toggle();
                    else if (button == 1 && !m.settings.isEmpty()) {
                        if (!EXPANDED.remove(m)) EXPANDED.add(m);
                    }
                    return true;
                }
                y += ROW_H;
                if (EXPANDED.contains(m)) {
                    for (Setting s : m.settings) {
                        if (mx >= p.x && mx < p.x + W && my >= y && my < y + SET_H && button == 0) {
                            if (s instanceof BoolSetting b) b.toggle();
                            else if (s instanceof NumSetting n) {
                                sliding = n;
                                slideX = p.x;
                                n.setFromRatio((mx - slideX) / (double) W);
                            }
                            return true;
                        }
                        y += SET_H;
                    }
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging != null) {
            Panel p = PANELS.get(dragging);
            p.x = (int) event.x() - dragOffX;
            p.y = (int) event.y() - dragOffY;
            return true;
        }
        if (sliding != null) {
            sliding.setFromRatio((event.x() - slideX) / (double) W);
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = null;
        sliding = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { onClose(); return true; }
        return super.keyPressed(event);
    }
}
