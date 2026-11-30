package me.waffles.additional.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.TextRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Locale;

@Mixin(TextRenderer.class)
public abstract class TextRendererFormattingMixin {
    @Unique private String additional$lowerSource;
    @Unique private Locale additional$lowerLocale;
    @Unique private String additional$lowerResult;

    /**
     * Vanilla lowercases the whole string for every formatting code it reads, so a
     * ranked nametag allocates several full copies per draw. Strings are immutable,
     * so reuse the result while the same instance is drawn: every code in one draw,
     * shadow copies, and cached nametag text. WrapOperation composes with other
     * mods' wrappers; require = 0 tolerates a renderer that replaces this method.
     */
    @WrapOperation(method = "drawLayer(Ljava/lang/String;Z)V", require = 0,
            at = @At(value = "INVOKE", target = "Ljava/lang/String;toLowerCase(Ljava/util/Locale;)Ljava/lang/String;"))
    private String additional$reuseLowercase(String text, Locale locale, Operation<String> original) {
        if (text != additional$lowerSource || locale != additional$lowerLocale) {
            additional$lowerResult = original.call(text, locale);
            additional$lowerSource = text;
            additional$lowerLocale = locale;
        }
        return additional$lowerResult;
    }
}
