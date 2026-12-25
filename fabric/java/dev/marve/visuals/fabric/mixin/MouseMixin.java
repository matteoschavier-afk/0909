package dev.marve.visuals.fabric.mixin;

import dev.marve.visuals.fabric.MarveFabric;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {
    @Inject(method = "onPress", at = @At("HEAD"))
    private void marve$press(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action == 1 && MarveFabric.marve != null && Minecraft.getInstance().screen == null) MarveFabric.marve.mouseButton(button);
    }
}
