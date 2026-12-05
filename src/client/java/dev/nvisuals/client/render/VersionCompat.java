package dev.nvisuals.client.render;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import java.lang.reflect.Method;
import java.util.function.Function;

public class VersionCompat {
    private static Method drawTextureNew = null;
    private static Method drawTextureOld = null;
    private static boolean initialized = false;

    public static void drawFullTexture(DrawContext context, Identifier texture, int x, int y, int width, int height) {
        if (!initialized) {
            initialized = true;
            for (Method m : DrawContext.class.getMethods()) {
                if (m.getName().equals("drawTexture") || m.getName().equals("method_25290")) {
                    Class<?>[] params = m.getParameterTypes();
                    if (params.length == 10 && params[0] == Function.class) {
                        drawTextureNew = m;
                    } else if (params.length == 9 && params[0] == Identifier.class) {
                        drawTextureOld = m;
                    }
                }
            }
        }

        try {
            if (drawTextureNew != null) {
                Function<Identifier, ?> layerFunc = net.minecraft.client.render.RenderLayer::getGuiTextured;
                drawTextureNew.invoke(context, layerFunc, texture, x, y, 0.0f, 0.0f, width, height, width, height);
            } else if (drawTextureOld != null) {
                drawTextureOld.invoke(context, texture, x, y, 0.0f, 0.0f, width, height, width, height);
            }
        } catch (Exception ignored) {}
    }
}
