package pl.client.module;

import pl.client.module.impl.*;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Module> modules = new ArrayList<>();

    public ModuleManager() {
        modules.add(new KillAura());

        modules.add(new Fullbright());
        modules.add(new ESP());
        modules.add(new HudModule());
        modules.add(new ArmorHud());
        modules.add(new TargetHud());
        modules.add(new Colors());

        get(HudModule.class).setEnabled(true);
    }

    public List<Module> all() { return modules; }

    public List<Module> byCategory(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : modules) if (m.category == c) out.add(m);
        return out;
    }

    @SuppressWarnings("unchecked")
    public <T extends Module> T get(Class<T> cls) {
        for (Module m : modules) if (cls.isInstance(m)) return (T) m;
        throw new IllegalStateException("No module " + cls);
    }
}
