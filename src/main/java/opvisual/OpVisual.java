package opvisual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.util.ActionResult;
import org.lwjgl.glfw.GLFW;

public class OpVisual implements ClientModInitializer {
    public static KeyBinding menuKey, zoomKey;

    @Override
    public void onInitializeClient() {
        Cfg.load(0);
        Theme.rebuild();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.opvisual.menu", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, "category.opvisual"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.opvisual.zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "category.opvisual"));

        ClientTickEvents.END_CLIENT_TICK.register(OpVisual::tick);
        HudRenderCallback.EVENT.register(Hud::render);
        WorldRenderEvents.START.register(ctx -> WorldFx.tweaks());
        WorldRenderEvents.AFTER_TRANSLUCENT.register(WorldFx::render);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            if (world.isClient && entity instanceof LivingEntity) Fx.onAttack(entity);
            return ActionResult.PASS;
        });
    }

    private static void tick(MinecraftClient mc) {
        Music.tick(mc);
        while (menuKey.wasPressed()) {
            if (mc.currentScreen == null) mc.setScreen(new MenuScreen());
        }
        if (mc.player == null) return;
        Fx.tick(mc);
        if (Cfg.autoSprint && mc.currentScreen == null) {
            ClientPlayerEntity p = mc.player;
            if (mc.options.forwardKey.isPressed() && !p.isSprinting() && !p.isSneaking() && !p.isUsingItem()
                    && !p.horizontalCollision && p.getHungerManager().getFoodLevel() > 6
                    && !p.hasStatusEffect(StatusEffects.BLINDNESS)) {
                p.setSprinting(true);
            }
        }
    }
}
