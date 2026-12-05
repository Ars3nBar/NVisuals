package dev.nvisuals.client.config;

import com.google.gson.*;
import dev.nvisuals.client.module.ModuleManager;
import dev.nvisuals.client.module.VisualModule;
import dev.nvisuals.client.setting.Setting;
import dev.nvisuals.client.setting.impl.SettingsImpl.*;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

public class ConfigManager {
    private static final File CONFIG_FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "nvisuals.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void save() {
        JsonObject root = new JsonObject();
        for (VisualModule mod : ModuleManager.getModules()) {
            JsonObject modObj = new JsonObject();
            modObj.addProperty("enabled", mod.isEnabled());
            modObj.addProperty("bind", mod.getKeyBind());

            JsonObject settingsObj = new JsonObject();
            for (Setting<?> s : mod.getSettings()) {
                if (s instanceof BoolSetting b) settingsObj.addProperty(s.getName(), b.getValue());
                else if (s instanceof NumberSetting n) settingsObj.addProperty(s.getName(), n.getValue());
                else if (s instanceof ModeSetting m) settingsObj.addProperty(s.getName(), m.getValue());
                else if (s instanceof ColorSetting c) {
                    settingsObj.addProperty(s.getName(), c.getValue());
                    settingsObj.addProperty(s.getName() + "_rgb", c.isRainbow());
                }
            }
            modObj.add("settings", settingsObj);
            root.add(mod.getName(), modObj);
        }

        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(root, writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        if (!CONFIG_FILE.exists()) return;
        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            for (VisualModule mod : ModuleManager.getModules()) {
                if (!root.has(mod.getName())) continue;
                JsonObject modObj = root.getAsJsonObject(mod.getName());
                if (modObj.has("enabled")) mod.setEnabled(modObj.get("enabled").getAsBoolean());
                if (modObj.has("bind")) mod.setKeyBind(modObj.get("bind").getAsInt());

                if (modObj.has("settings")) {
                    JsonObject settingsObj = modObj.getAsJsonObject("settings");
                    for (Setting<?> s : mod.getSettings()) {
                        if (!settingsObj.has(s.getName())) continue;
                        if (s instanceof BoolSetting b) b.setValue(settingsObj.get(s.getName()).getAsBoolean());
                        else if (s instanceof NumberSetting n) n.setValue(settingsObj.get(s.getName()).getAsDouble());
                        else if (s instanceof ModeSetting m) m.setValue(settingsObj.get(s.getName()).getAsString());
                        else if (s instanceof ColorSetting c) {
                            c.setValue(settingsObj.get(s.getName()).getAsInt());
                            if (settingsObj.has(s.getName() + "_rgb")) {
                                c.setRainbow(settingsObj.get(s.getName() + "_rgb").getAsBoolean());
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
