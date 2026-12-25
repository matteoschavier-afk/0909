package dev.marve.visuals.fabric.mixin;

import dev.marve.visuals.fabric.MarveFabric;
import dev.marve.visuals.modules.CrosshairModule;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void marve$crosshair(GuiGraphics g, DeltaTracker d, CallbackInfo ci) {
        if (MarveFabric.marve != null && MarveFabric.marve.modules.get(CrosshairModule.class).isEnabled()) ci.cancel();
    }
}
