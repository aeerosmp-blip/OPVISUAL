package opvisual.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import opvisual.Cfg;
import opvisual.OvTitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MinecraftClient.class)
public class MinecraftClientMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen opvisual$title(Screen screen) {
        if (Cfg.customMenu && screen != null && screen.getClass() == TitleScreen.class) return new OvTitleScreen();
        return screen;
    }
}
