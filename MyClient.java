package pl.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;
import pl.client.gui.ClickGui;
import pl.client.module.Module;
import pl.client.module.ModuleManager;

public class MyClient implements ClientModInitializer {
    public static final String ID = "myclient";
    public static final ModuleManager MODULES = new ModuleManager();

    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
    private static KeyMapping guiKey;

    @Override
    public void onInitializeClient() {
        guiKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.myclient.gui", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, CATEGORY));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (guiKey.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new ClickGui());
            }
            if (mc.player == null || mc.level == null) return;
            for (Module m : MODULES.all()) if (m.isEnabled()) m.onTick(mc);
        });

        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(ID, "client_hud"),
                (graphics, delta) -> {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.options.hideGui || mc.player == null) return;
                    for (Module m : MODULES.all()) if (m.isEnabled()) m.onRender2D(graphics, mc);
                });
    }
}
