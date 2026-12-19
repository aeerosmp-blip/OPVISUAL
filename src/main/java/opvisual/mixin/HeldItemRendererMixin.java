package opvisual.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import opvisual.Cfg;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void opvisual$viewModel(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                    float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                    VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (!Cfg.viewModel) return;
        float side = hand == Hand.MAIN_HAND ? 1f : -1f;
        matrices.translate(Cfg.vmX / 100f * side, Cfg.vmY / 100f, Cfg.vmZ / 100f);
        float s = Cfg.vmScale / 100f;
        matrices.scale(s, s, s);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Cfg.vmRX));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(Cfg.vmRY * side));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(Cfg.vmRZ * side));
    }
}
