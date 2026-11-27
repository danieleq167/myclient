package pl.client.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import pl.client.gui.Theme;
import pl.client.module.Category;
import pl.client.module.Module;

/** Pokazuje zdrowie istoty, na którą patrzysz. */
public class TargetHud extends Module {
    public TargetHud() { super("TargetHUD", Category.VISUAL); }

    @Override
    public void onRender2D(GuiGraphics g, Minecraft mc) {
        if (!(mc.hitResult instanceof EntityHitResult hit) || !(hit.getEntity() instanceof LivingEntity le)) return;
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        int x = w / 2 + 14, y = h / 2 + 14;
        int bw = 110;

        float hp = le.getHealth(), max = Math.max(1f, le.getMaxHealth());
        float ratio = Math.max(0f, Math.min(1f, hp / max));

        g.fill(x, y, x + bw, y + 30, 0xA0000000);
        g.fill(x, y, x + 2, y + 30, Theme.accent(0));
        g.drawString(mc.font, le.getName().getString(), x + 6, y + 4, 0xFFFFFFFF, true);
        g.fill(x + 6, y + 18, x + bw - 6, y + 24, 0xFF333333);
        int barColor = ratio > 0.5f ? 0xFF55FF55 : (ratio > 0.25f ? 0xFFFFAA00 : 0xFFFF5555);
        g.fill(x + 6, y + 18, x + 6 + (int) ((bw - 12) * ratio), y + 24, barColor);
        String t = String.format("%.1f / %.1f", hp, max);
        g.drawString(mc.font, t, x + bw - 6 - mc.font.width(t), y + 4, 0xFFAAAAAA, true);
    }
}
