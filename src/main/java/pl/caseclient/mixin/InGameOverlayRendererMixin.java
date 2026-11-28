package pl.caseclient.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.caseclient.module.ModuleManager;

@Mixin(InGameOverlayRenderer.class)
public class InGameOverlayRendererMixin {
    private static boolean cc$pushed;

    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void cc$lowFireStart(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        cc$pushed = ModuleManager.isEnabled("Low Fire");
        if (cc$pushed) {
            matrices.push();
            matrices.translate(0.0, -ModuleManager.num("Low Fire", "Height"), 0.0);
        }
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void cc$lowFireEnd(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        if (cc$pushed) {
            matrices.pop();
            cc$pushed = false;
        }
    }
}
