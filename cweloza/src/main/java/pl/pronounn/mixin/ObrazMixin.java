package pl.pronounn.mixin;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pronounn.Obraz;

@Mixin(GameRenderer.class)
public class ObrazMixin {
    @Inject(method = "renderWorld", at = @At("RETURN"))
    private void obraz(RenderTickCounter tick, CallbackInfo ci) {
        Obraz.naloz();
    }
}
