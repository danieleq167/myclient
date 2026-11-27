package pl.client.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import pl.client.module.Category;
import pl.client.module.Module;

public class PlayerESP extends Module {
    public PlayerESP() { super("PlayerESP", Category.VISUAL); }

    @Override
    public void onTick(Minecraft mc) {
        for (Player p : mc.level.players())
            if (p != mc.player) p.setGlowingTag(true);
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        for (Player p : mc.level.players())
            if (p != mc.player) p.setGlowingTag(false);
    }
}
