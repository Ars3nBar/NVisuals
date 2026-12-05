package dev.nvisuals.client.ui;

import dev.nvisuals.client.config.ConfigManager;
import dev.nvisuals.client.module.ModuleManager;
import dev.nvisuals.client.module.VisualModule;
import dev.nvisuals.client.module.impl.TargetHudModule;
import dev.nvisuals.client.module.impl.ThemeModule;
import dev.nvisuals.client.render.AnimationUtil;
import dev.nvisuals.client.render.Render2DUtil;
import dev.nvisuals.client.setting.Setting;
import dev.nvisuals.client.setting.impl.SettingsImpl.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.awt.Color;
import java.util.HashSet;
import java.util.Set;

public class ClickGuiScreen extends Screen {
    private VisualModule.Category selectedCategory = VisualModule.Category.COMBAT;
    private final Set<VisualModule> expandedModules = new HashSet<>();
    private NumberSetting draggingSlider = null;
    private float openAnim = 0.0f;

    public ClickGuiScreen() {
        super(Text.literal("NVisuals ClickGUI"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        AnimationUtil.updateDelta();
        openAnim = AnimationUtil.lerp(openAnim, 1.0f, 10.0f);

        context.fill(0, 0, this.width, this.height, new Color(4, 7, 14, (int) (140 * openAnim)).getRGB());

        if (selectedCategory == VisualModule.Category.INTERFACE) {
            TargetHudModule thud = ModuleManager.get(TargetHudModule.class);
            if (thud != null) thud.render(context, true);
        }

        int panelW = 420;
        int panelH = 260;
        int px = this.width / 2 - panelW / 2;
        int py = this.height / 2 - panelH / 2;
        int accent = ThemeModule.INSTANCE.getAccentColor(0);

        Render2DUtil.drawStyledRect(context, px, py, panelW, panelH, new Color(11, 15, 24, 240).getRGB(), accent);
        context.drawTextWithShadow(this.textRenderer, "§bN§fVISUALS §8| §7Custom Visual Client", px + 12, py + 10, 0xFFFFFFFF);

        int tabY = py + 32;
        for (VisualModule.Category cat : VisualModule.Category.values()) {
            boolean active = (cat == selectedCategory);
            int tabBg = active ? new Color(22, 42, 62, 230).getRGB() : new Color(15, 20, 32, 180).getRGB();
            int tabBorder = active ? accent : new Color(40, 50, 70, 120).getRGB();

            Render2DUtil.drawStyledRect(context, px + 10, tabY, 95, 22, tabBg, tabBorder);
            context.drawTextWithShadow(this.textRenderer, cat.title, px + 18, tabY + 7, active ? 0xFFFFFFFF : 0xFFAAAAAA);
            tabY += 27;
        }

        int modX = px + 118;
        int modY = py + 32;
        int modW = panelW - 130;

        for (VisualModule mod : ModuleManager.getByCategory(selectedCategory)) {
            mod.updateAnimation();
            int modBg = mod.isEnabled() ? new Color(18, 36, 52, 220).getRGB() : new Color(15, 20, 30, 200).getRGB();
            int border = mod.isEnabled() ? accent : new Color(45, 55, 75, 140).getRGB();

            Render2DUtil.drawStyledRect(context, modX, modY, modW, 22, modBg, border);
            context.drawTextWithShadow(this.textRenderer, mod.getName(), modX + 8, modY + 7, mod.isEnabled() ? 0xFFFFFFFF : 0xFF999999);

            String status = mod.isEnabled() ? "§bON" : "§8OFF";
            context.drawTextWithShadow(this.textRenderer, status, modX + modW - 26, modY + 7, 0xFFFFFFFF);
            modY += 25;

            if (expandedModules.contains(mod)) {
                for (Setting<?> s : mod.getSettings()) {
                    context.fill(modX + 6, modY, modX + modW - 6, modY + 18, new Color(14, 19, 29, 210).getRGB());
                    context.drawTextWithShadow(this.textRenderer, s.getName(), modX + 12, modY + 5, 0xFFCCCCCC);

                    if (s instanceof BoolSetting b) {
                        String val = b.getValue() ? "§a[Да]" : "§c[Нет]";
                        context.drawTextWithShadow(this.textRenderer, val, modX + modW - 40, modY + 5, 0xFFFFFFFF);
                    } else if (s instanceof ModeSetting m) {
                        String val = "§b" + m.getValue();
                        context.drawTextWithShadow(this.textRenderer, val, modX + modW - this.textRenderer.getWidth(val) - 12, modY + 5, 0xFFFFFFFF);
                    } else if (s instanceof ColorSetting c) {
                        int boxX = modX + modW - 26;
                        context.fill(boxX, modY + 3, boxX + 14, modY + 15, c.getColor());
                        if (c.isRainbow()) {
                            context.drawTextWithShadow(this.textRenderer, "§dRGB", boxX - 24, modY + 5, 0xFFFFFFFF);
                        }
                    } else if (s instanceof NumberSetting n) {
                        int sliderX = modX + 130;
                        int sliderW = modW - 145;
                        if (draggingSlider == n) {
                            double percent = Math.max(0.0, Math.min(1.0, (mouseX - sliderX) / (double) sliderW));
                            n.setValue(n.getMin() + percent * (n.getMax() - n.getMin()));
                        }
                        double fillRatio = (n.getValue() - n.getMin()) / (n.getMax() - n.getMin());
                        context.fill(sliderX, modY + 7, sliderX + sliderW, modY + 11, new Color(35, 45, 65, 255).getRGB());
                        context.fill(sliderX, modY + 7, sliderX + (int) (sliderW * fillRatio), modY + 11, accent);

                        String numText = String.format("%.2f", n.getValue());
                        context.drawTextWithShadow(this.textRenderer, numText, sliderX - 32, modY + 5, 0xFFFFFFFF);
                    }
                    modY += 20;
                }
                modY += 4;
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelW = 420, panelH = 260;
        int px = this.width / 2 - panelW / 2;
        int py = this.height / 2 - panelH / 2;

        int tabY = py + 32;
        for (VisualModule.Category cat : VisualModule.Category.values()) {
            if (isHovered(mouseX, mouseY, px + 10, tabY, 95, 22)) {
                selectedCategory = cat;
                return true;
            }
            tabY += 27;
        }

        int modX = px + 118, modY = py + 32, modW = panelW - 130;
        for (VisualModule mod : ModuleManager.getByCategory(selectedCategory)) {
            if (isHovered(mouseX, mouseY, modX, modY, modW, 22)) {
                if (button == 0) mod.toggle();
                else if (button == 1) {
                    if (expandedModules.contains(mod)) expandedModules.remove(mod);
                    else expandedModules.add(mod);
                }
                return true;
            }
            modY += 25;

            if (expandedModules.contains(mod)) {
                for (Setting<?> s : mod.getSettings()) {
                    if (isHovered(mouseX, mouseY, modX + 6, modY, modW - 12, 18)) {
                        if (s instanceof BoolSetting b) b.toggle();
                        else if (s instanceof ModeSetting m) m.cycle();
                        else if (s instanceof ColorSetting c) c.setRainbow(!c.isRainbow());
                        else if (s instanceof NumberSetting n) draggingSlider = n;
                        return true;
                    }
                    modY += 20;
                }
                modY += 4;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        draggingSlider = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public void close() {
        ConfigManager.save();
        super.close();
    }

    private boolean isHovered(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
