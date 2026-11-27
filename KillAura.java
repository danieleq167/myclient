package pl.client.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import pl.client.module.Category;
import pl.client.module.Module;
import pl.client.setting.BoolSetting;
import pl.client.setting.NumSetting;

public class KillAura extends Module {
    private final NumSetting range = num("Range", 3.0, 2.0, 6.0, 0.1);
    private final BoolSetting players = bool("Players", true);
    private final BoolSetting mobs = bool("Mobs", true);

    public KillAura() { super("KillAura", Category.COMBAT); }

    @Override
    public void onTick(Minecraft mc) {
        LivingEntity best = null;
        double bestDist = range.value * range.value;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || !(e instanceof LivingEntity le) || !le.isAlive()) continue;
            boolean ok = (e instanceof Player && players.value) || (e instanceof Mob && mobs.value);
            if (!ok) continue;
            double d = mc.player.distanceToSqr(e);
            if (d < bestDist) { bestDist = d; best = le; }
        }
        if (best != null && mc.player.getAttackStrengthScale(0.5f) >= 1f) {
            mc.gameMode.attack(mc.player, best);
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
    }
}
