package dev.nvisuals.client.module.impl;

import dev.nvisuals.client.module.VisualModule;
import dev.nvisuals.client.render.Render2DUtil;
import dev.nvisuals.client.setting.impl.SettingsImpl.*;
import java.awt.Color;

public class ThemeModule extends VisualModule {
    public static ThemeModule INSTANCE;

    public final ModeSetting preset = new ModeSetting("Пресет", "NVisuals Cyan", "NVisuals Cyan", "Winter Ice", "Cyber Purple", "Sunset", "Custom");
    public final ColorSetting primary = new ColorSetting("Основной цвет", new Color(0, 225, 210));
    public final ColorSetting secondary = new ColorSetting("Второй цвет", new Color(0, 130, 255));
    public final BoolSetting gradientFlow = new BoolSetting("Перелив градиента", true);
    public final NumberSetting gradientSpeed = new NumberSetting("Скорость перелива", 2.0, 0.2, 6.0, 0.2);
    public final NumberSetting hudOpacity = new NumberSetting("Прозрачность фона", 0.78, 0.1, 1.0, 0.05);
    public final ModeSetting menuBgMode = new ModeSetting("Фон меню", "Картинка", "Картинка", "Градиент");

    public ThemeModule() {
        super("GlobalTheme", Category.THEME, true);
        INSTANCE = this;
        addSettings(preset, primary, secondary, gradientFlow, gradientSpeed, hudOpacity, menuBgMode);
    }

    public int getAccentColor(int indexOffset) {
        int c1 = primary.getColor();
        int c2 = secondary.getColor();

        if (preset.is("Winter Ice")) {
            c1 = new Color(110, 235, 255).getRGB();
            c2 = new Color(40, 120, 255).getRGB();
        } else if (preset.is("Cyber Purple")) {
            c1 = new Color(210, 70, 255).getRGB();
            c2 = new Color(80, 110, 255).getRGB();
        } else if (preset.is("Sunset")) {
            c1 = new Color(255, 110, 60).getRGB();
            c2 = new Color(255, 40, 130).getRGB();
        }

        if (!gradientFlow.getValue()) return c1;
        double time = (System.currentTimeMillis() / 1000.0) * gradientSpeed.getFloat() + indexOffset * 0.25;
        float wave = (float) ((Math.sin(time) + 1.0) * 0.5);
        return Render2DUtil.interpolateColor(c1, c2, wave);
    }
}
