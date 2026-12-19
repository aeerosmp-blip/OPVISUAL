package opvisual.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import opvisual.Cfg;
import opvisual.Ui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {
    @Inject(method = "getSkyColor", at = @At("RETURN"), cancellable = true)
    private void opvisual$sky(Vec3d cameraPos, float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        if (!Cfg.skyOn) return;
        cir.setReturnValue(vec(Ui.col(Cfg.skyColor)));
    }

    @Inject(method = "getCloudsColor", at = @At("RETURN"), cancellable = true)
    private void opvisual$clouds(float tickDelta, CallbackInfoReturnable<Vec3d> cir) {
        if (!Cfg.skyOn || !Cfg.skyClouds) return;
        cir.setReturnValue(vec(Ui.col(Cfg.skyColor)));
    }

    private static Vec3d vec(int c) {
        return new Vec3d(((c >> 16) & 255) / 255.0, ((c >> 8) & 255) / 255.0, (c & 255) / 255.0);
    }
}
