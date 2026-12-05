package dev.nvisuals.client.module.impl;

import dev.nvisuals.client.module.VisualModule;
import dev.nvisuals.client.setting.impl.SettingsImpl.*;

public class HandAnimationsModule extends VisualModule {
    public final ModeSetting swingStyle = new ModeSetting("Стиль взмаха", "Smooth", "Vanilla", "Smooth", "Spin", "Block 1.7", "Bonk", "Slash");
    public final NumberSetting swingSpeed = new NumberSetting("Скорость удара", 1.0, 0.2, 2.5, 0.1);
    public final NumberSetting mainX = new NumberSetting("Правая X", 0.05, -0.8, 0.8, 0.02);
    public final NumberSetting mainY = new NumberSetting("Правая Y", -0.04, -0.8, 0.8, 0.02);
    public final NumberSetting mainZ = new NumberSetting("Правая Z", -0.08, -0.8, 0.8, 0.02);
    public final NumberSetting offX = new NumberSetting("Левая X", -0.05, -0.8, 0.8, 0.02);
    public final NumberSetting offY = new NumberSetting("Левая Y", -0.04, -0.8, 0.8, 0.02);
    public final NumberSetting itemScale = new NumberSetting("Размер предметов", 0.90, 0.4, 1.5, 0.05);

    public HandAnimationsModule() {
        super("HandAnimations", Category.PLAYER, true);
        addSettings(swingStyle, swingSpeed, mainX, mainY, mainZ, offX, offY, itemScale);
    }
}
