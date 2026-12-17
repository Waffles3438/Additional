package me.waffles.additional.config;

import org.polyfrost.oneconfig.api.config.v1.Config;
import org.polyfrost.oneconfig.api.config.v1.annotations.*;
import org.polyfrost.oneconfig.api.notifications.v1.Notifications;
import org.polyfrost.oneconfig.api.platform.v1.Platform;
import org.polyfrost.oneconfig.api.ui.v1.keybind.KeybindHelper;
import org.polyfrost.oneconfig.api.ui.v1.keybind.OneConfigKeybind;

import me.waffles.additional.Additional;

public class ModConfig extends Config {
    @Switch(title = "Enable nametag features", category = "Nametags")
    public static boolean masterSwitch = false;

    @Switch(
            title = "No jump delay",
            category = "No Jump Delay"
    )
    public static boolean ndj = false;

    @Slider(
            title = "Jump ticks",
            min = 0, max = 10,
            step = 1,
            category = "No Jump Delay"
    )
    public static int jumpTicks = 3;

    @Keybind(
            title = "Toggle Nametag Features",
            category = "Nametags"
    )
    public static OneConfigKeybind nametagsKeybind = KeybindHelper.builder()
            .key(Platform.compatibility().keys().getKeyC())
            .name("Toggle Nametag Features").category("Additional")
            .action((Runnable) ModConfig::toggleNametags).build();

    @Checkbox(
            title = "Show nametags on shift",
            category = "Nametags"
    )
    public static boolean nametagsOnShift = false;

    @Checkbox(
            title = "Show invisible player nametags",
            category = "Nametags"
    )
    public static boolean invisNametags = false;

    @Checkbox(
            title = "Extend nametag range",
            category = "Nametags"
    )
    public static boolean extendNametagRange = false;

    @Checkbox(
            title = "Show nametags behind walls",
            category = "Nametags"
    )
    public static boolean nametagsThroughWalls = false;

    @Switch(
            title = "Legit Mode",
            description = "Preserve vanilla nametag positioning while nametag features are disabled.",
            category = "Nametags"
    )
    public static boolean legitMode = false;

    @Switch(
            title = "Fireball tracker",
            description = "Show an icon and distance on fireballs in flight.",
            category = "Fireball Tracker"
    )
    public static boolean fireballTracker = false;

    @Checkbox(
            title = "Arrows for off-screen fireballs",
            category = "Fireball Tracker"
    )
    public static boolean fireballArrows = true;

    @Checkbox(
            title = "Show fireballs behind blocks",
            category = "Fireball Tracker"
    )
    public static boolean fireballsThroughWalls = false;

    @Slider(
            title = "Tracker range",
            min = 8, max = 128,
            step = 8,
            category = "Fireball Tracker"
    )
    public static int fireballRange = 64;

    /**
     * Legit Mode is intentionally independent from the checkbox dependency state:
     * the master switch always takes priority over it.
     */
    public static boolean isLegitModeActive() {
        return legitMode && !masterSwitch;
    }

    private static void toggleNametags() {
        Additional.config.getProperty("masterSwitch").setAs(!masterSwitch);
        // OneConfig only writes configs when its settings screen closes or the JVM shuts down
        // cleanly. A keybind toggle does neither, so write it now or a kill/crash loses the state.
        Additional.config.save();
        Notifications.info("Additional", (masterSwitch ? "Enabled" : "Disabled") + " nametag additions", 3000f);
    }

    public ModConfig() {
        super(Additional.MODID + ".json", Additional.NAME, Category.QOL);
        addDependency("jumpTicks", "ndj");
        addDependency("nametagsOnShift", "masterSwitch");
        addDependency("invisNametags", "masterSwitch");
        addDependency("extendNametagRange", "masterSwitch");
        addDependency("nametagsThroughWalls", "masterSwitch");
        addDependency("fireballArrows", "fireballTracker");
        addDependency("fireballsThroughWalls", "fireballTracker");
        addDependency("fireballRange", "fireballTracker");

    }
}

