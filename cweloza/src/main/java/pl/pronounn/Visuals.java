package pl.pronounn;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.util.ActionResult;
import net.minecraft.entity.LivingEntity;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;

public class Visuals implements ClientModInitializer {
    public static KeyBinding zoom, menu;
    private static final Path PLIK = FabricLoader.getInstance().getConfigDir().resolve("pronounn2.txt");
    private static final int[] KOLORY = {0xFFFF55CC, 0xFFAA55FF, 0xFF5577FF, 0xFF55FFFF, 0xFF55FF77, 0xFFFFDD44, 0xFFFF5555, 0xFFFFFFFF};
    private static final int[] FILTRY = {0, 0xFF8800, 0x0066FF, 0x9900FF, 0xFF44AA, 0x00FF66, 0xFF0000, 0x000022};

    public static int kolor() {
        if (Opcja.KOLOR.i > 8) { // płynny gradient między dwoma kolorami
            int a = Opcja.KOLOR.i == 9 ? 0xFF55BB : 0x2255FF, b = Opcja.KOLOR.i == 9 ? 0x8844FF : 0x33FFDD;
            float t = 0.5f + 0.5f * (float) Math.sin(System.currentTimeMillis() / 600.0);
            int w = 0xFF000000;
            for (int p = 0; p <= 16; p += 8) w |= (int) (((a >> p) & 255) * (1 - t) + ((b >> p) & 255) * t) << p;
            return w;
        }
        if (Opcja.KOLOR.i < KOLORY.length) return KOLORY[Opcja.KOLOR.i];
        return 0xFF000000 | MathHelper.hsvToRgb((System.currentTimeMillis() % 4000) / 4000f, 0.7f, 1f);
    }

    @Override
    public void onInitializeClient() {
        wczytaj();
        zoom = klawisz("Zoom", GLFW.GLFW_KEY_C);
        menu = klawisz("Menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
            Hud.tick(mc);
            if (Opcja.EKRAN.on() && mc.currentScreen instanceof TitleScreen) mc.setScreen(new StartScreen());
            Efekty.tick(mc);
        });
        AttackEntityCallback.EVENT.register((gracz, swiat, reka, cel, trafienie) -> {
            if (swiat.isClient) {
                Hud.walka(cel);
                if (cel instanceof LivingEntity) {
                    Dzwiek.graj();
                    Efekty.trafienie(cel);
                }
            }
            return ActionResult.PASS;
        });
        WorldRenderEvents.AFTER_TRANSLUCENT.register(Efekty::rysuj);
        HudRenderCallback.EVENT.register((ctx, tick) -> hud(ctx));
    }

    private static void hud(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden) return;
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (Opcja.FILTR.on()) {
            int alfa = 0x18 * (Opcja.MOC.i + 1);
            ctx.fill(0, 0, w, h, (alfa << 24) | FILTRY[Opcja.FILTR.i]);
        }

        if (!(mc.currentScreen instanceof HudEditor)) Hud.rysuj(ctx, false);
    }

    private static KeyBinding klawisz(String nazwa, int kod) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(nazwa, InputUtil.Type.KEYSYM, kod, "PRONOUNN VISUALS"));
    }

    static void zapisz() {
        StringBuilder s = new StringBuilder();
        for (Opcja o : Opcja.values()) s.append(o.name()).append('=').append(o.i).append('\n');
        for (Hud e : Hud.values()) s.append('@').append(e.name()).append('=').append(e.x).append(',').append(e.y).append(',').append(e.skala).append('\n');
        try { Files.writeString(PLIK, s); } catch (Exception ignored) {}
    }

    private static void wczytaj() {
        java.util.List<String> linie;
        try { linie = Files.readAllLines(PLIK); } catch (Exception brak) { return; }
        for (String linia : linie) {
            try {
                String[] d = linia.split("=");
                if (d[0].startsWith("@")) {
                    Hud e = Hud.valueOf(d[0].substring(1));
                    String[] v = d[1].split(",");
                    e.x = Float.parseFloat(v[0]);
                    e.y = Float.parseFloat(v[1]);
                    e.skala = Float.parseFloat(v[2]);
                } else {
                    Opcja o = Opcja.valueOf(d[0]);
                    o.i = Math.floorMod(Integer.parseInt(d[1]), o.wartosci.length);
                }
            } catch (Exception ignored) {} // stara lub zła linia
        }
    }
}
