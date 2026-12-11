package com.thirdwick.windowedfullscreen;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.Logger;

@Mod(modid = WindowedFullscreenMod.MOD_ID, name = "Windowed Fullscreen", version = "1.0.6", clientSideOnly = true)
public class WindowedFullscreenMod {
    public static final String MOD_ID = "windowedfullscreen";

    private Logger logger;
    private Configuration configuration;
    private Property enabledProperty;
    private boolean enabled;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        logger = event.getModLog();
        configuration = new Configuration(event.getSuggestedConfigurationFile());
        configuration.load();
        enabledProperty = configuration.get(Configuration.CATEGORY_CLIENT, "windowedFullscreen", false,
                "Start Minecraft in a borderless window covering the desktop and taskbar.");
        enabled = enabledProperty.getBoolean();
        configuration.save();

        if (!BorderlessWindow.isSupportedPlatform()) {
            logger.info("Windowed Fullscreen is only available on Windows.");
        }
        MinecraftForge.EVENT_BUS.register(new WindowedFullscreenEvents(this));
    }

    boolean isEnabled() {
        return enabled;
    }

    void setEnabled(boolean value) {
        enabled = value;
        enabledProperty.set(value);
        configuration.save();
    }

    Logger getLogger() {
        return logger;
    }
}
