package com.thirdwick.windowedfullscreen;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiVideoSettings;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.opengl.Display;
import org.lwjgl.LWJGLException;

public class WindowedFullscreenEvents {
    private static final int BUTTON_ID = 0x5746;

    private final WindowedFullscreenMod mod;
    private boolean startupApplied;

    public WindowedFullscreenEvents(WindowedFullscreenMod mod) {
        this.mod = mod;
    }

    @SubscribeEvent
    public void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
        if (!(event.gui instanceof GuiVideoSettings) || !BorderlessWindow.isSupportedPlatform()) {
            return;
        }

        int buttonY = event.gui.height / 6 + 168;
        for (GuiButton button : event.buttonList) {
            if (button.id == 200) {
                button.xPosition = event.gui.width / 2 + 5;
                button.width = 150;
                button.yPosition = buttonY;
                break;
            }
        }

        event.buttonList.add(new GuiButton(BUTTON_ID, event.gui.width / 2 - 155, buttonY, 150, 20, getButtonLabel()));
    }

    @SubscribeEvent
    public void onGuiAction(GuiScreenEvent.ActionPerformedEvent.Pre event) {
        if (!(event.gui instanceof GuiVideoSettings) || event.button.id != BUTTON_ID) {
            return;
        }

        event.setCanceled(true);
        setWindowedFullscreen(!mod.isEnabled());
        event.button.displayString = getButtonLabel();
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || startupApplied || !Display.isCreated()) {
            return;
        }

        startupApplied = true;
        if (mod.isEnabled() && BorderlessWindow.isSupportedPlatform()) {
            setWindowedFullscreen(true);
        }
    }

    private void setWindowedFullscreen(boolean enabled) {
        try {
            if (BorderlessWindow.setEnabled(enabled)) {
                mod.setEnabled(enabled);
            } else {
                mod.getLogger().error("Could not change windowed fullscreen mode.");
            }
        } catch (LWJGLException | IllegalStateException exception) {
            mod.getLogger().error("Could not change windowed fullscreen mode.", exception);
        }
    }

    private String getButtonLabel() {
        return I18n.format(mod.isEnabled() ? "windowedfullscreen.enabled" : "windowedfullscreen.disabled");
    }
}
