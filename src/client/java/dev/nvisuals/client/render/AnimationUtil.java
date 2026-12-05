package dev.nvisuals.client.render;

public class AnimationUtil {
    private static long lastFrameTime = System.nanoTime();
    private static float deltaTime = 0.016f;

    public static void updateDelta() {
        long now = System.nanoTime();
        deltaTime = Math.min((now - lastFrameTime) / 1_000_000_000.0f, 0.1f);
        lastFrameTime = now;
    }

    public static float getDelta() {
        return deltaTime;
    }

    public static float lerp(float current, float target, float speed) {
        return current + (target - current) * Math.min(1.0f, deltaTime * speed);
    }

    public static float easeOutBack(float x) {
        float c1 = 1.70158f;
        float c3 = c1 + 1.0f;
        return 1.0f + c3 * (float) Math.pow(x - 1.0f, 3) + c1 * (float) Math.pow(x - 1.0f, 2);
    }
}
