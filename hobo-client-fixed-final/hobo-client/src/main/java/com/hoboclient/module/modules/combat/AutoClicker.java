package com.hoboclient.module.modules.combat;

import com.hoboclient.module.Module;
import org.lwjgl.input.Mouse;

import java.lang.reflect.Method;
import java.util.Random;

public class AutoClicker extends Module {

    private static final int CPS_MIN = 10;
    private static final int CPS_MAX = 14;

    private long nextClick = 0;
    private final Random rng = new Random();

    public AutoClicker() {
        super("AutoClicker", "Auto-clicks while holding left mouse button.", Category.COMBAT);
    }

    @Override
    public void onDisable() { nextClick = 0; }

    @Override
    public void onTick() {
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (!Mouse.isButtonDown(0)) return;
        if (mc.currentScreen != null) return;

        long now = System.currentTimeMillis();
        if (now < nextClick) return;

        // clickMouse() is private — use reflection
        try {
            Method clickMouse = mc.getClass().getDeclaredMethod("clickMouse");
            clickMouse.setAccessible(true);
            clickMouse.invoke(mc);
        } catch (Exception e) {
            // fallback: do nothing
        }

        int cps = CPS_MIN + rng.nextInt(CPS_MAX - CPS_MIN + 1);
        long jitter = (long)(rng.nextGaussian() * 15);
        nextClick = now + (1000L / cps) + jitter;
    }
}
