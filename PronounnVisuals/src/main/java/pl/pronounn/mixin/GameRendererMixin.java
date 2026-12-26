package pl.pronounn.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.pronounn.Visuals;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void fov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (!changingFov) return; // ręka zostaje bez zmian
        float base = MinecraftClient.getInstance().options.getFov().getValue();
        float fov = cir.getReturnValueF() * (Visuals.fov / base);
        if (Visuals.zoom.isPressed()) fov /= 4;
        cir.setReturnValue(Math.min(fov, 170f));
    }
}
