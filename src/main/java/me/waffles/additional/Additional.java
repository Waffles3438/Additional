package me.waffles.additional;

import me.waffles.additional.config.ModConfig;
import me.waffles.additional.mixin.EntityLivingBaseAccessor;
import me.waffles.additional.render.FireballTracker;
import me.waffles.additional.util.BotUtils;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;

public class Additional implements ClientModInitializer {
    public static final String MODID = "additional";
    public static final String NAME = "Additional";
    public static ModConfig config;
    public static int nametagTextTick;

    @Override
    public void onInitializeClient() {
        config = new ModConfig();
        config.preload();
    }

    public static void tickStart() {
        nametagTextTick++;
        Minecraft minecraft = Minecraft.getInstance();
        if (config != null && minecraft.player != null && ModConfig.ndj) {
            EntityLivingBaseAccessor player = (EntityLivingBaseAccessor) minecraft.player;
            if (player.getJumpTicks() > ModConfig.jumpTicks) player.setJumpTicks(ModConfig.jumpTicks);
        }
        if (config != null) FireballTracker.tick();
    }

    public static void worldChanged() {
        // Includes lobby/game transfers and disconnects.
        BotUtils.clearCache();
        FireballTracker.clear();
        nametagTextTick++;
    }
}
