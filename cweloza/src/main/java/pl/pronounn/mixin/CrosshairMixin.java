package pl.pronounn.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.pronounn.Opcja;
import pl.pronounn.Visuals;

@Mixin(InGameHud.class)
public class CrosshairMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void celownik(DrawContext ctx, RenderTickCounter tick, CallbackInfo ci) {
        if (!Opcja.CELOWNIK.on() || !MinecraftClient.getInstance().options.getPerspective().isFirstPerson()) return;
        ci.cancel();
        int x = ctx.getScaledWindowWidth() / 2, y = ctx.getScaledWindowHeight() / 2;
        int r = (Opcja.CEL_ROZMIAR.i + 1) * 2, k = Visuals.kolor();
        if (Opcja.CELOWNIK.i == 1) {
            ctx.fill(x - r, y, x + r + 1, y + 1, k);
            ctx.fill(x, y - r, x + 1, y + r + 1, k);
        } else if (Opcja.CELOWNIK.i == 2) {
            ctx.fill(x - r / 4, y - r / 4, x + r / 4 + 1, y + r / 4 + 1, k);
        } else {
            ctx.drawBorder(x - r, y - r, r * 2 + 1, r * 2 + 1, k);
        }
    }
}
