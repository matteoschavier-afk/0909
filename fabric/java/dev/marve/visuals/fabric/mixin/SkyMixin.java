package dev.marve.visuals.fabric.mixin;

import dev.marve.visuals.fabric.MarveFabric;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientLevel.class)
public class SkyMixin {
    @Inject(method = "getSkyColor", at = @At("HEAD"), cancellable = true)
    private void marve$sky(Vec3 pos, float partial, CallbackInfoReturnable<Vec3> cir) {
        int c = MarveFabric.marve == null ? 0 : MarveFabric.marve.skyColor();
        if (c != 0) cir.setReturnValue(new Vec3((c >> 16 & 255) / 255.0, (c >> 8 & 255) / 255.0, (c & 255) / 255.0));
    }
}
