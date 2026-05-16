package com.hoboclient.module.modules.combat;

import com.hoboclient.module.Module;

import java.lang.reflect.Field;

public class FastPlace extends Module {

    private static Field rightClickDelayField;

    static {
        try {
            // find the field by name (MCP stable_22 mapping)
            for (Field f : net.minecraft.client.Minecraft.class.getDeclaredFields()) {
                if (f.getName().equals("rightClickDelayTimer")) {
                    rightClickDelayField = f;
                    rightClickDelayField.setAccessible(true);
                    break;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public FastPlace() {
        super("FastPlace", "Removes delay between block placements.", Category.COMBAT);
    }

    @Override
    public void onTick() {
        if (mc.thePlayer == null) return;
        setDelay(0);
    }

    @Override
    public void onDisable() {
        setDelay(4);
    }

    private void setDelay(int value) {
        if (rightClickDelayField == null) return;
        try {
            rightClickDelayField.setInt(mc, value);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
