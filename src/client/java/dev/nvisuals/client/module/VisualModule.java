package dev.nvisuals.client.module;

import dev.nvisuals.client.render.AnimationUtil;
import dev.nvisuals.client.setting.Setting;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public abstract class VisualModule {
    public enum Category {
        COMBAT("Combat"),
        PLAYER("Player"),
        WORLD("World"),
        INTERFACE("Interface"),
        THEME("Theme");

        public final String title;
        Category(String title) { this.title = title; }
    }

    private final String name;
    private final Category category;
    private boolean enabled;
    private int keyBind = GLFW.GLFW_KEY_UNKNOWN;
    private float toggleAnim = 0.0f;
    private final List<Setting<?>> settings = new ArrayList<>();

    public VisualModule(String name, Category category, boolean defaultEnabled) {
        this.name = name;
        this.category = category;
        this.enabled = defaultEnabled;
        this.toggleAnim = defaultEnabled ? 1.0f : 0.0f;
    }

    protected void addSettings(Setting<?>... list) { settings.addAll(Arrays.asList(list)); }
    public void updateAnimation() { toggleAnim = AnimationUtil.lerp(toggleAnim, enabled ? 1.0f : 0.0f, 10.0f); }
    public float getToggleAnim() { return toggleAnim; }
    public String getName() { return name; }
    public Category getCategory() { return category; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public void toggle() { this.enabled = !this.enabled; }
    public int getKeyBind() { return keyBind; }
    public void setKeyBind(int keyBind) { this.keyBind = keyBind; }
    public List<Setting<?>> getSettings() { return settings; }
}
