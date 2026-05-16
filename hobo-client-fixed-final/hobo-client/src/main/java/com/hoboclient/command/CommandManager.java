package com.hoboclient.command;

import com.hoboclient.HoboClient;
import com.hoboclient.module.Module;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import org.lwjgl.input.Keyboard;

import java.util.List;

public class CommandManager {

    private static final String PREFIX =
            EnumChatFormatting.DARK_GRAY + "[" +
            EnumChatFormatting.LIGHT_PURPLE + "Hobo" +
            EnumChatFormatting.DARK_GRAY + "] " +
            EnumChatFormatting.RESET;

    public void handle(String input) {
        String[] parts = input.trim().split("\\s+");
        if (parts.length == 0) return;

        String cmd = parts[0].toLowerCase();

        if (cmd.equals("bind")) {
            handleBind(parts);
        } else if (cmd.equals("toggle")) {
            handleToggle(parts);
        } else if (cmd.equals("mods")) {
            handleMods();
        } else {
            send(EnumChatFormatting.RED + "Unknown command. Try .bind, .toggle, .mods");
        }
    }

    private void handleBind(String[] parts) {
        if (parts.length < 3) {
            send(EnumChatFormatting.RED + "Usage: .bind <module> <key|NONE>");
            return;
        }

        Module module = HoboClient.moduleManager.getByName(parts[1]);
        if (module == null) {
            send(EnumChatFormatting.RED + "Module not found: " + parts[1]);
            return;
        }

        String keyName = parts[2].toUpperCase();

        if (keyName.equals("NONE")) {
            module.setKeyBind(Keyboard.KEY_NONE);
            send(EnumChatFormatting.GREEN + "Unbound " + module.getName());
            return;
        }

        int keyCode = Keyboard.getKeyIndex(keyName);
        if (keyCode == Keyboard.KEY_NONE) {
            send(EnumChatFormatting.RED + "Unknown key: " + keyName +
                 EnumChatFormatting.GRAY + "  (e.g. L, R, F5, LSHIFT)");
            return;
        }

        module.setKeyBind(keyCode);
        send(EnumChatFormatting.GREEN + "Bound " + module.getName() +
             " to [" + keyName + "]");
    }

    private void handleToggle(String[] parts) {
        if (parts.length < 2) {
            send(EnumChatFormatting.RED + "Usage: .toggle <module>");
            return;
        }
        Module m = HoboClient.moduleManager.getByName(parts[1]);
        if (m == null) {
            send(EnumChatFormatting.RED + "Module not found: " + parts[1]);
            return;
        }
        m.toggle();
        send((m.isEnabled()
                ? EnumChatFormatting.GREEN + "Enabled "
                : EnumChatFormatting.RED   + "Disabled ")
             + EnumChatFormatting.WHITE + m.getName());
    }

    private void handleMods() {
        send(EnumChatFormatting.GRAY + "--- " +
             EnumChatFormatting.LIGHT_PURPLE + "Hobo Client Modules" +
             EnumChatFormatting.GRAY + " ---");

        for (Module.Category cat : Module.Category.values()) {
            List<Module> list = HoboClient.moduleManager.getByCategory(cat);
            if (list.isEmpty()) continue;
            send(EnumChatFormatting.LIGHT_PURPLE + cat.getDisplayName() + ":");
            for (Module m : list) {
                String status = m.isEnabled()
                        ? EnumChatFormatting.GREEN + "ON"
                        : EnumChatFormatting.RED + "OFF";
                String bind = m.getKeyBind() != Keyboard.KEY_NONE
                        ? EnumChatFormatting.DARK_GRAY + " [" + m.getKeyName() + "]"
                        : "";
                send("  " + EnumChatFormatting.WHITE + m.getName() + " " + status + bind);
            }
        }
    }

    private void send(String msg) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(PREFIX + msg));
        }
    }
}
