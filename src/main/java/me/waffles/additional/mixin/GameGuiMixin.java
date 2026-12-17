package me.waffles.additional.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import me.waffles.additional.render.FireballTracker;
import net.minecraft.client.gui.GameGui;
import net.minecraft.client.render.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameGui.class)
public abstract class GameGuiMixin {
    // After the crosshair and hotbar, before boss bars, chat and the tab list.
    @Inject(method = "render(F)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GameGui;renderBossBars()V"))
    private void additional$renderFireballs(float tickDelta, CallbackInfo ci, @Local Window window) {
        FireballTracker.render(window, tickDelta);
    }
}
