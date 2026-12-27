package pl.pronounn.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pronounn.Opcja;
import pl.pronounn.Visuals;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void fov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (!changingFov) return;
        float base = MinecraftClient.getInstance().options.getFov().getValue();
        float fov = cir.getReturnValueF() * ((30 + Opcja.FOV.i * 10) / base);
        if (Visuals.zoom.isPressed()) fov /= (Opcja.ZOOM.i + 1) * 2;
        cir.setReturnValue(Math.min(fov, 170f));
    }
}
