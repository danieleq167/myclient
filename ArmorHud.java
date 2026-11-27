package pl.client.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import pl.client.module.Category;
import pl.client.module.Module;

public class ArmorHud extends Module {
    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };

    public ArmorHud() { super("ArmorHUD", Category.VISUAL); }

    @Override
    public void onRender2D(GuiGraphics g, Minecraft mc) {
        if (mc.player == null) return;
        int h = mc.getWindow().getGuiScaledHeight();
        int x = 4;
        int y = h - 22;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack s = mc.player.getItemBySlot(slot);
            if (!s.isEmpty()) {
                g.renderItem(s, x, y);
                g.renderItemDecorations(mc.font, s, x, y);
            }
            x += 18;
        }
    }
}
