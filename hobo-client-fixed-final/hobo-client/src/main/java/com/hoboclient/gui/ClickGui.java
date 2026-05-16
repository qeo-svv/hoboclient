package com.hoboclient.gui;

import com.hoboclient.HoboClient;
import com.hoboclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ClickGui extends GuiScreen {

    private final List<Panel> panels = new ArrayList<>();
    private GuiTextField searchField;

    private static final int C_OVERLAY   = 0x99050505;
    private static final int C_PANEL     = 0xE5101010;
    private static final int C_HEADER    = 0xF0161616;
    private static final int C_HOVER     = 0x1AFFFFFF;
    private static final int C_TEXT      = 0xFFFFFFFF;
    private static final int C_TEXT_OFF  = 0xFF777777;
    private static final int C_TEXT_KEY  = 0xFF444444;
    private static final int C_DOT_ON    = 0xFF6EC6FF;
    private static final int C_BTN       = 0xF01A1A1A;
    private static final int C_BTN_HOVER = 0xF0282828;

    private static final int PANEL_W  = 130;
    private static final int HEADER_H = 20;
    private static final int MODULE_H = 16;
    private static final int GAP      = 6;
    private static final int PAD      = 7;

    @Override
    public void initGui() {
        panels.clear();
        int x = 20, y = 30;
        for (Module.Category cat : Module.Category.values()) {
            if (!HoboClient.moduleManager.getByCategory(cat).isEmpty()) {
                panels.add(new Panel(cat, x, y));
                x += PANEL_W + GAP;
            }
        }

        int maxRows = 0;
        for (Panel p : panels) {
            int size = HoboClient.moduleManager.getByCategory(p.category).size();
            if (size > maxRows) maxRows = size;
        }
        int sfY = 30 + HEADER_H + maxRows * MODULE_H + 14;

        searchField = new GuiTextField(fontRendererObj, 20, sfY, PANEL_W, 14);
        searchField.setMaxStringLength(32);
        searchField.setText("");
        searchField.setFocused(false);
    }

    @Override
    public void drawScreen(int mx, int my, float delta) {
        drawRect(0, 0, width, height, C_OVERLAY);

        fontRendererObj.drawStringWithShadow(
                EnumChatFormatting.AQUA + "Hobo" + EnumChatFormatting.WHITE + " Client",
                5, 5, C_TEXT);

        String query = searchField.getText().toLowerCase().trim();

        for (Panel panel : panels) panel.render(mx, my, query);

        drawRect(searchField.xPosition - 4, searchField.yPosition - 4,
                 searchField.xPosition + searchField.width + 4,
                 searchField.yPosition + searchField.height + 4, 0xF00D0D0D);
        searchField.drawTextBox();

        int btnW = 66, btnH = 14;
        int btnX = width - btnW - 8, btnY = height - btnH - 8;
        boolean bHov = mx >= btnX && mx <= btnX + btnW && my >= btnY && my <= btnY + btnH;
        drawRect(btnX, btnY, btnX + btnW, btnY + btnH, bHov ? C_BTN_HOVER : C_BTN);
        int label = fontRendererObj.getStringWidth("Edit HUD");
        fontRendererObj.drawString("Edit HUD", btnX + (btnW - label) / 2, btnY + 3, C_TEXT);

        super.drawScreen(mx, my, delta);
    }

    @Override
    protected void mouseClicked(int mx, int my, int btn) throws IOException {
        // In 1.8.9, GuiTextField.mouseClicked returns void
        searchField.mouseClicked(mx, my, btn);
        if (searchField.isFocused()) return;

        for (Panel p : panels) {
            if (p.mouseClicked(mx, my, btn)) return;
        }
        super.mouseClicked(mx, my, btn);
    }

    @Override
    protected void mouseReleased(int mx, int my, int btn) {
        for (Panel p : panels) p.dragging = false;
        super.mouseReleased(mx, my, btn);
    }

    @Override
    protected void mouseClickMove(int mx, int my, int btn, long held) {
        for (Panel p : panels) {
            if (p.dragging) {
                p.x = mx - p.dragOffX;
                p.y = my - p.dragOffY;
                return;
            }
        }
        super.mouseClickMove(mx, my, btn, held);
    }

    @Override
    protected void keyTyped(char typed, int keyCode) throws IOException {
        if (searchField.isFocused()) {
            searchField.textboxKeyTyped(typed, keyCode);
            return;
        }
        if (keyCode == Keyboard.KEY_ESCAPE || keyCode == Keyboard.KEY_LSHIFT) {
            mc.displayGuiScreen(null);
            return;
        }
        super.keyTyped(typed, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() { return false; }

    private class Panel {
        final Module.Category category;
        int x, y;
        boolean minimised = false;
        boolean dragging  = false;
        int dragOffX, dragOffY;

        Panel(Module.Category cat, int x, int y) {
            this.category = cat;
            this.x = x;
            this.y = y;
        }

        void render(int mx, int my, String query) {
            List<Module> allMods = HoboClient.moduleManager.getByCategory(category);
            List<Module> mods;
            if (query.isEmpty()) {
                mods = allMods;
            } else {
                mods = new ArrayList<>();
                for (Module m : allMods) {
                    if (m.getName().toLowerCase().contains(query)) mods.add(m);
                }
            }

            int bodyH  = minimised ? 0 : mods.size() * MODULE_H + 4;
            int panelH = HEADER_H + bodyH;

            drawRect(x + 3, y + 3, x + PANEL_W + 3, y + panelH + 3, 0x44000000);
            drawRect(x, y, x + PANEL_W, y + panelH, C_PANEL);
            drawRect(x, y, x + PANEL_W, y + HEADER_H, C_HEADER);

            fontRendererObj.drawStringWithShadow(category.getDisplayName(), x + PAD, y + 6, C_TEXT);

            String minLbl = minimised ? "+" : "-";
            int minX = x + PANEL_W - 17, minY2 = y + 3;
            boolean minHov = mx >= minX && mx <= minX + 13 && my >= minY2 && my <= minY2 + 13;
            drawRect(minX, minY2, minX + 13, minY2 + 13, minHov ? C_BTN_HOVER : C_BTN);
            fontRendererObj.drawString(minLbl, minX + 4, minY2 + 3, C_TEXT);

            if (minimised) return;

            int ry = y + HEADER_H + 2;
            for (Module mod : mods) {
                boolean rowHov = mx >= x && mx <= x + PANEL_W && my >= ry && my < ry + MODULE_H;
                if (rowHov) drawRect(x, ry, x + PANEL_W, ry + MODULE_H, C_HOVER);

                if (mod.isEnabled()) drawRect(x + 4, ry + 7, x + 6, ry + 9, C_DOT_ON);

                int col = mod.isEnabled() ? C_TEXT : C_TEXT_OFF;
                fontRendererObj.drawString(mod.getName(), x + PAD + 3, ry + 4, col);

                if (!mod.getKeyName().equals("NONE")) {
                    String hint = "[" + mod.getKeyName() + "]";
                    int hw = fontRendererObj.getStringWidth(hint);
                    fontRendererObj.drawString(hint, x + PANEL_W - hw - 4, ry + 4, C_TEXT_KEY);
                }

                ry += MODULE_H;
            }

            drawRect(x, ry + 2, x + PANEL_W, ry + 3, 0xFF1C1C1C);
        }

        boolean mouseClicked(int mx, int my, int btn) {
            int minX = x + PANEL_W - 17, minY = y + 3;
            if (mx >= minX && mx <= minX + 13 && my >= minY && my <= minY + 13) {
                minimised = !minimised;
                return true;
            }
            if (mx >= x && mx <= x + PANEL_W && my >= y && my <= y + HEADER_H) {
                dragging = true;
                dragOffX = mx - x;
                dragOffY = my - y;
                return true;
            }
            if (minimised) return false;

            List<Module> mods = HoboClient.moduleManager.getByCategory(category);
            int ry = y + HEADER_H + 2;
            for (Module mod : mods) {
                if (mx >= x && mx <= x + PANEL_W && my >= ry && my < ry + MODULE_H) {
                    if (btn == 0) mod.toggle();
                    return true;
                }
                ry += MODULE_H;
            }
            return false;
        }
    }
}
