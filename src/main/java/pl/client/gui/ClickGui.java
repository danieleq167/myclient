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

public class ClickGui extends Screen {
    private static final int PANEL_W = 100, ROW_H = 14, GAP = 10, START_X = 20, START_Y = 20;

    public ClickGui() { super(Component.literal("ClickGUI")); }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);
        int x = START_X;
        for (Category c : Category.values()) {
            g.fill(x, START_Y, x + PANEL_W, START_Y + ROW_H, 0xFF222222);
            g.drawString(font, c.label, x + 4, START_Y + 3, 0xFFFFFFFF, true);
            int y = START_Y + ROW_H;
            for (Module m : MyClient.MODULES.byCategory(c)) {
                boolean hover = mouseX >= x && mouseX < x + PANEL_W && mouseY >= y && mouseY < y + ROW_H;
                int bg = m.isEnabled() ? 0xFF2E7D32 : (hover ? 0xFF444444 : 0xFF333333);
                g.fill(x, y, x + PANEL_W, y + ROW_H, bg);
                g.drawString(font, m.name, x + 4, y + 3, 0xFFFFFFFF, true);
                y += ROW_H;
            }
            x += PANEL_W + GAP;
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (event.button() == 0) {
            int x = START_X;
            for (Category c : Category.values()) {
                int y = START_Y + ROW_H;
                for (Module m : MyClient.MODULES.byCategory(c)) {
                    if (mx >= x && mx < x + PANEL_W && my >= y && my < y + ROW_H) {
                        m.toggle();
                        return true;
                    }
                    y += ROW_H;
                }
                x += PANEL_W + GAP;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_RIGHT_SHIFT) { onClose(); return true; }
        return super.keyPressed(event);
    }
}
