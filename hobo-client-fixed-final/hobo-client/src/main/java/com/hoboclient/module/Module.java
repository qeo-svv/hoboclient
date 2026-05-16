package com.hoboclient.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import org.lwjgl.input.Keyboard;

public abstract class Module {

    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled = false;
    private int keyBind = Keyboard.KEY_NONE;

    protected static final Minecraft mc = Minecraft.getMinecraft();

    public Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    // ── Lifecycle ──────────────────────────────────────────────────────────

    public void toggle() {
        enabled = !enabled;
        if (enabled) onEnable();
        else onDisable();
    }

    public void onEnable()  {}
    public void onDisable() {}

    /** Called every client tick while enabled. */
    public void onTick() {}

    // ── Getters / Setters ─────────────────────────────────────────────────

    public String getName()        { return name; }
    public String getDescription() { return description; }
    public Category getCategory()  { return category; }
    public boolean isEnabled()     { return enabled; }

    public void setEnabled(boolean val) {
        if (this.enabled != val) toggle();
    }

    public int getKeyBind()          { return keyBind; }
    public void setKeyBind(int key)  { this.keyBind = key; }

    public String getKeyName() {
        if (keyBind == Keyboard.KEY_NONE) return "NONE";
        String name = Keyboard.getKeyName(keyBind);
        return name != null ? name.toUpperCase() : "KEY_" + keyBind;
    }

    // ── Category ──────────────────────────────────────────────────────────

    public enum Category {
        MOVEMENT("Movement"),
        COMBAT("Combat"),
        RENDER("Render"),
        MISC("Misc");

        private final String displayName;
        Category(String dn) { this.displayName = dn; }
        public String getDisplayName() { return displayName; }
    }
}
