package pl.pronounn;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;

public class Boost {
    // ustawia opcje gry pod wydajność; można je potem zmienić w Opcje -> Ustawienia grafiki
    public static void wlacz(MinecraftClient mc) {
        GameOptions o = mc.options;
        o.getViewDistance().setValue(Math.min(8, o.getViewDistance().getValue()));
        o.getSimulationDistance().setValue(5);
        o.getEntityShadows().setValue(false);
        o.getBiomeBlendRadius().setValue(0);
        o.getEnableVsync().setValue(false);
        o.getMaxFps().setValue(260); // bez limitu
        var chmury = o.getCloudRenderMode();
        chmury.setValue(chmury.getValue().getDeclaringClass().getEnumConstants()[0]); // wyłączone
        var czastki = o.getParticles();
        var tryby = czastki.getValue().getDeclaringClass().getEnumConstants();
        czastki.setValue(tryby[tryby.length - 1]); // minimalne
        o.write();
    }
}
