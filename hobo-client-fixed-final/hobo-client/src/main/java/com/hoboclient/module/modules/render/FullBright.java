package com.hoboclient.module.modules.render;

import com.hoboclient.module.Module;

public class FullBright extends Module {

    private float originalGamma;

    public FullBright() {
        super("FullBright", "Maximises brightness so you can see in the dark.", Category.RENDER);
    }

    @Override
    public void onEnable() {
        originalGamma = mc.gameSettings.gammaSetting;
        mc.gameSettings.gammaSetting = 10.0f;
    }

    @Override
    public void onDisable() {
        mc.gameSettings.gammaSetting = originalGamma;
    }
}
