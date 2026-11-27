package pl.client.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import pl.client.module.Category;
import pl.client.module.Module;
import pl.client.setting.BoolSetting;

import java.util.HashSet;
import java.util.Set;

/** Podświetla (glow) graczy, moby i przedmioty przez ściany. */
public class ESP extends Module {
    private final BoolSetting players = bool("Players", true);
    private final BoolSetting mobs = bool("Mobs", false);
    private final BoolSetting items = bool("Items", false);
    private final Set<Integer> glowed = new HashSet<>();

    public ESP() { super("ESP", Category.VISUAL); }

    @Override
    public void onTick(Minecraft mc) {
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player) continue;
            boolean want = (players.value && e instanceof Player)
                    || (mobs.value && e instanceof Mob)
                    || (items.value && e instanceof ItemEntity);
            if (want) {
                e.setGlowingTag(true);
                glowed.add(e.getId());
            } else if (glowed.remove(e.getId())) {
                e.setGlowingTag(false);
            }
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null) {
            for (Entity e : mc.level.entitiesForRendering())
                if (glowed.contains(e.getId())) e.setGlowingTag(false);
        }
        glowed.clear();
    }
}
