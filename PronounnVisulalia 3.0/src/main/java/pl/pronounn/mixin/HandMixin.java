package pl.pronounn.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pronounn.Opcja;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void przed(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                       ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider vc, int light, CallbackInfo ci) {
        float strona = hand == Hand.MAIN_HAND ? 1 : -1;
        matrices.push();
        matrices.translate(strona * (Opcja.REKA_X.i - 5) * 0.1f, (Opcja.REKA_Y.i - 5) * 0.1f, -(Opcja.REKA_Z.i - 3) * 0.1f);
        float s = Integer.parseInt(Opcja.ITEM.wartosc().replace("%", "")) / 100f;
        // skalowanie wokół miejsca, w którym trzymana jest ręka
        matrices.translate(strona * 0.56f, -0.52f, -0.72f);
        matrices.scale(s, s, s);
        matrices.translate(strona * -0.56f, 0.52f, 0.72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void po(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                    ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider vc, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
