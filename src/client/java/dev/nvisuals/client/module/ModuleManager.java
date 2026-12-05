package dev.nvisuals.client.module;

import dev.nvisuals.client.module.impl.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModuleManager {
    private static final List<VisualModule> MODULES = new ArrayList<>();

    public static void init() {
        MODULES.clear();
        MODULES.add(new ThemeModule());
        MODULES.add(new HudModule());
        MODULES.add(new TargetHudModule());
        MODULES.add(new HandAnimationsModule());
        MODULES.add(new TargetRingModule());
        MODULES.add(new JumpCirclesModule());
        MODULES.add(new TrailsModule());
        MODULES.add(new WorldParticlesModule());
    }

    public static List<VisualModule> getModules() { return MODULES; }

    public static List<VisualModule> getByCategory(VisualModule.Category category) {
        return MODULES.stream().filter(m -> m.getCategory() == category).collect(Collectors.toList());
    }

    @SuppressWarnings("unchecked")
    public static <T extends VisualModule> T get(Class<T> clazz) {
        return (T) MODULES.stream().filter(m -> m.getClass() == clazz).findFirst().orElse(null);
    }
}
