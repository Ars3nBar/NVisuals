package dev.nvisuals.client.ui;

import dev.nvisuals.client.NVisualsClient;
import dev.nvisuals.client.module.impl.ThemeModule;
import dev.nvisuals.client.render.AnimationUtil;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.ConnectScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.network.ServerAddress;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class CustomTitleScreen extends Screen {
    // Положи свой фон в src/client/resources/assets/nvisuals/textures/gui/background.png
    private static final Identifier BG_TEXTURE = Identifier.of("nvisuals", "textures/gui/background.png");
    // Адрес сервера в Base64 ("mc.mirtime.ru")
    private static final String FEATURED_IP_B64 = "bWMubWlydGltZS5ydQ==";

    private final List<MenuParticle> particles = new ArrayList<>();
    private float openAnim = 0.0f;

    public CustomTitleScreen() {
        super(Text.literal("NVisuals Title Screen"));
        Random rand = new Random();
        for (int i = 0; i < 45; i++) {
            particles.add(new MenuParticle(rand.nextFloat(), rand.nextFloat(), 0.2f + rand.nextFloat() * 0.6f, 1 + rand.nextInt(3)));
        }
    }

    @Override
    protected void init() {
        this.openAnim = 0.0f;
        int btnWidth = 200;
        int btnHeight = 26;
        int centerX = this.width / 2 - btnWidth / 2;
        int startY = this.height / 2 - 30;

        this.addDrawableChild(new AnimatedButton(centerX, startY, btnWidth, btnHeight, Text.literal("⚡ Быстрый вход"), () -> {
            String ip = NVisualsClient.decodeB64(FEATURED_IP_B64);
            ServerAddress address = ServerAddress.parse(ip);
            ServerInfo info = new ServerInfo("Featured Server", ip, ServerInfo.ServerType.OTHER);
            ConnectScreen.connect(this, this.client, address, info, false, null);
        }));

        this.addDrawableChild(new AnimatedButton(centerX, startY + 32, btnWidth, btnHeight, Text.literal("Одиночная игра"), () -> {
            this.client.setScreen(new SelectWorldScreen(this));
        }));

        this.addDrawableChild(new AnimatedButton(centerX, startY + 64, btnWidth, btnHeight, Text.literal("Сетевая игра"), () -> {
            this.client.setScreen(new MultiplayerScreen(this));
        }));

        this.addDrawableChild(new AnimatedButton(centerX, startY + 96, btnWidth, btnHeight, Text.literal("Настройки NVisuals"), () -> {
            this.client.setScreen(new ClickGuiScreen());
        }));

        this.addDrawableChild(new AnimatedButton(centerX, startY + 128, 97, btnHeight, Text.literal("Настройки"), () -> {
            this.client.setScreen(new OptionsScreen(this, this.client.options));
        }));
        this.addDrawableChild(new AnimatedButton(centerX + 103, startY + 128, 97, btnHeight, Text.literal("Выход"), () -> {
            this.client.scheduleStop();
        }));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        AnimationUtil.updateDelta();
        openAnim = AnimationUtil.lerp(openAnim, 1.0f, 6.0f);

        int accent = ThemeModule.INSTANCE.getAccentColor(0);

        if (ThemeModule.INSTANCE.menuBgMode.is("Картинка")) {
            float parallaxX = (mouseX - this.width / 2.0f) * -0.02f;
            float parallaxY = (mouseY - this.height / 2.0f) * -0.02f;

            context.getMatrices().push();
            context.getMatrices().translate(parallaxX - 15, parallaxY - 15, 0);
            /*? if >=1.21.4 {*/
            context.drawTexture(
                    net.minecraft.client.render.RenderLayer::getGuiTextured,
                    BG_TEXTURE,
                    0, 0, 0, 0,
                    this.width + 30, this.height + 30,
                    this.width + 30, this.height + 30
            );
            /*?} else {*/
            /*context.drawTexture(BG_TEXTURE, 0, 0, 0, 0, this.width + 30, this.height + 30, this.width + 30, this.height + 30);
            *//*?}*/
            context.getMatrices().pop();
            context.fillGradient(0, 0, this.width, this.height, new Color(5, 10, 18, 110).getRGB(), new Color(5, 12, 22, 210).getRGB());
        } else {
            context.fillGradient(0, 0, this.width, this.height, new Color(8, 14, 26, 255).getRGB(), new Color(4, 8, 16, 255).getRGB());
        }

        for (MenuParticle p : particles) {
            p.y -= p.speed * AnimationUtil.getDelta() * 0.15f;
            if (p.y < 0) p.y = 1.0f;
            int px = (int) (p.x * this.width);
            int py = (int) (p.y * this.height);
            context.fill(px, py, px + p.size, py + p.size, (accent & 0x00FFFFFF) | 0x88000000);
        }

        float ease = AnimationUtil.easeOutBack(openAnim);
        int titleY = (int) ((this.height / 2 - 85) * ease);

        context.getMatrices().push();
        context.getMatrices().translate(this.width / 2.0f, titleY, 0);
        context.getMatrices().scale(2.4f, 2.4f, 1.0f);
        context.drawCenteredTextWithShadow(this.textRenderer, "§bN§fVISUALS", 0, 0, 0xFFFFFFFF);
        context.getMatrices().pop();

        super.render(context, mouseX, mouseY, delta);
    }

    private static class MenuParticle {
        float x, y, speed;
        int size;
        MenuParticle(float x, float y, float speed, int size) {
            this.x = x; this.y = y; this.speed = speed; this.size = size;
        }
    }
}
