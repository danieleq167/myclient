package pl.client.module.impl;

import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import pl.client.module.Category;
import pl.client.module.Module;

public class KillAura extends Module {
    private static final double RANGE = 3.5;

    public KillAura() { super("KillAura", Category.COMBAT); }

    @Override
    public void onTick(Minecraft mc) {
        LivingEntity best = null;
        double bestDist = RANGE * RANGE;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity le) || e == mc.player || e instanceof ArmorStand || !le.isAlive()) continue;
            double d = mc.player.distanceToSqr(e);
            if (d < bestDist) { bestDist = d; best = le; }
        }
        if (best != null && mc.player.getAttackStrengthScale(0.5f) >= 1f) {
            mc.gameMode.attack(mc.player, best);
            mc.player.swing(InteractionHand.MAIN_HAND);
        }
    }
}
