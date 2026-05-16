package com.hoboclient;

import com.hoboclient.command.CommandManager;
import com.hoboclient.gui.ClickGui;
import com.hoboclient.module.ModuleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.ClientChatEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

@Mod(modid = HoboClient.MOD_ID, name = HoboClient.MOD_NAME, version = HoboClient.VERSION, clientSideOnly = true)
public class HoboClient {

    public static final String MOD_ID   = "hoboclient";
    public static final String MOD_NAME = "Hobo Client";
    public static final String VERSION  = "1.0.0";

    public static final Logger LOGGER = LogManager.getLogger(MOD_NAME);

    public static ModuleManager  moduleManager;
    public static CommandManager commandManager;

    private static final KeyBinding GUI_KEY = new KeyBinding(
            "key.hoboclient.gui", Keyboard.KEY_LSHIFT, "Hobo Client"
    );

    @Mod.Instance
    public static HoboClient INSTANCE;

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        LOGGER.info("{} initialising...", MOD_NAME);

        moduleManager  = new ModuleManager();
        commandManager = new CommandManager();

        ClientRegistry.registerKeyBinding(GUI_KEY);
        MinecraftForge.EVENT_BUS.register(this);

        LOGGER.info("{} ready. Press LSHIFT to open the GUI.", MOD_NAME);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        moduleManager.onTick();
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (GUI_KEY.isPressed() && mc.currentScreen == null) {
            mc.displayGuiScreen(new ClickGui());
        }
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL) return;
        moduleManager.renderHud();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onChat(ClientChatEvent event) {
        String msg = event.message;
        if (msg.startsWith(".")) {
            event.setCanceled(true);
            commandManager.handle(msg.substring(1));
        }
    }

    @SubscribeEvent
    public void onClientTickNoHurtCam(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        if (moduleManager != null && moduleManager.isEnabled("NoHurtCam")) {
            mc.thePlayer.hurtTime = 0;
        }
    }

    @SubscribeEvent
    public void onChatReceived(net.minecraftforge.client.event.ClientChatReceivedEvent event) {
        if (!moduleManager.isEnabled("AutoGG")) return;
        String text = event.message.getUnformattedText();
        if (text.contains("1st Killer") || text.contains("Winner") ||
            text.contains("Game Over")  || text.contains("Winning Team")) {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.thePlayer != null) {
                mc.thePlayer.sendChatMessage("gg");
            }
        }
    }
}
