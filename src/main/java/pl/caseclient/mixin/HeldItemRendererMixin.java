package pl.caseclient.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ShieldItem;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.caseclient.module.ModuleManager;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    private boolean cc$shieldPushed;

    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), require = 0)
    private void cc$lowShieldStart(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                   float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                   VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        cc$shieldPushed = ModuleManager.isEnabled("Low Shield") && item.getItem() instanceof ShieldItem;
        if (cc$shieldPushed) {
            matrices.push();
            matrices.translate(0.0, -ModuleManager.num("Low Shield", "Height"), 0.0);
        }
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"), require = 0)
    private void cc$lowShieldEnd(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand,
                                 float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                 VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        if (cc$shieldPushed) {
            matrices.pop();
            cc$shieldPushed = false;
        }
    }
}
