package com.hoboclient.module.modules.misc;

import com.hoboclient.module.Module;

/**
 * AutoGG – sends "gg" when a Hypixel game ends.
 * The chat-receive hook is wired in HoboClient (ForgeEventHandler).
 */
public class AutoGG extends Module {

    public AutoGG() {
        super("AutoGG", "Sends 'gg' at the end of a Hypixel game.", Category.MISC);
    }
}
