package com.klugon.builder.mixin;

import com.klugon.builder.ThemeManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
    @Inject(method = "render", at = @At("HEAD"))
    private void klugon$softWhiteBackdrop(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if (!ThemeManager.useSoftWhiteUi()) return;
        TitleScreen self = (TitleScreen) (Object) this;
        context.fill(0, 0, self.width, self.height, ThemeManager.SCREEN_WASH);
    }
}
