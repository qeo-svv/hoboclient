package com.hoboclient.module;

import com.hoboclient.module.modules.combat.AimAssist;
import com.hoboclient.module.modules.combat.AutoClicker;
import com.hoboclient.module.modules.combat.FastPlace;
import com.hoboclient.module.modules.misc.AutoGG;
import com.hoboclient.module.modules.movement.AutoSprint;
import com.hoboclient.module.modules.movement.LegitScaffold;
import com.hoboclient.module.modules.render.FullBright;
import com.hoboclient.module.modules.render.NoHurtCam;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.input.Keyboard;

import java.util.*;
import java.util.stream.Collectors;

public class ModuleManager {

    private final List<Module> modules = new ArrayList<>();
    private final Set<Integer> heldKeys = new HashSet<>();

    public ModuleManager() {
        register(new AutoSprint());
        register(new LegitScaffold());
        register(new AutoClicker());
        register(new AimAssist());
        register(new FastPlace());
        register(new FullBright());
        register(new NoHurtCam());
        register(new AutoGG());
    }

    private void register(Module m) { modules.add(m); }

    public void onTick() {
        for (Module module : modules) {
            if (module.getKeyBind() != Keyboard.KEY_NONE) {
                if (Keyboard.isKeyDown(module.getKeyBind())) {
                    if (!heldKeys.contains(module.getKeyBind())) {
                        heldKeys.add(module.getKeyBind());
                        module.toggle();
                    }
                } else {
                    heldKeys.remove(module.getKeyBind());
                }
            }
            if (module.isEnabled()) module.onTick();
        }
    }

    public void renderHud() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.gameSettings.showDebugInfo) return;

        ScaledResolution sr = new ScaledResolution(mc);
        FontRenderer fr = mc.fontRendererObj;

        List<Module> active = modules.stream()
                .filter(Module::isEnabled)
                .sorted(Comparator.comparingInt(m -> -fr.getStringWidth(m.getName())))
                .collect(Collectors.toList());

        int x = sr.getScaledWidth() - 2;
        int y = 2;

        GlStateManager.pushMatrix();
        GlStateManager.disableTexture2D();

        for (Module module : active) {
            String text = module.getName();
            int tw = fr.getStringWidth(text);
            int bw = tw + 6;

            drawRect(x - bw, y - 1, x, y + 9, 0xAA000000);
            drawRect(x - bw, y - 1, x - bw + 2, y + 9, 0xFF6EC6FF);

            GlStateManager.enableTexture2D();
            fr.drawStringWithShadow(text, x - tw - 3, y, 0xFFFFFF);
            GlStateManager.disableTexture2D();

            y += 11;
        }

        GlStateManager.enableTexture2D();
        GlStateManager.popMatrix();
    }

    private void drawRect(int x1, int y1, int x2, int y2, int colour) {
        float a = (colour >> 24 & 0xFF) / 255f;
        float r = (colour >> 16 & 0xFF) / 255f;
        float g = (colour >> 8  & 0xFF) / 255f;
        float b = (colour       & 0xFF) / 255f;
        GlStateManager.color(r, g, b, a);
        GlStateManager.enableBlend();

        org.lwjgl.opengl.GL11.glBegin(org.lwjgl.opengl.GL11.GL_QUADS);
        org.lwjgl.opengl.GL11.glVertex2f(x1, y2);
        org.lwjgl.opengl.GL11.glVertex2f(x2, y2);
        org.lwjgl.opengl.GL11.glVertex2f(x2, y1);
        org.lwjgl.opengl.GL11.glVertex2f(x1, y1);
        org.lwjgl.opengl.GL11.glEnd();
    }

    public List<Module> getAll() { return modules; }

    public List<Module> getByCategory(Module.Category cat) {
        return modules.stream().filter(m -> m.getCategory() == cat).collect(Collectors.toList());
    }

    // Returns null if not found (Java 8 compatible, no Optional)
    public Module getByName(String name) {
        for (Module m : modules) {
            if (m.getName().equalsIgnoreCase(name)) return m;
        }
        return null;
    }

    public boolean isEnabled(String name) {
        Module m = getByName(name);
        return m != null && m.isEnabled();
    }
}
