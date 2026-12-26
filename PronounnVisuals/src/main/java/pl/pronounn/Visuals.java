package pl.pronounn;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;

public class Visuals implements ClientModInitializer {
    public static int fov = 90;
    public static boolean hud = true;
    public static KeyBinding zoom, menu;
    private static final Path PLIK = FabricLoader.getInstance().getConfigDir().resolve("pronounn.txt");

    @Override
    public void onInitializeClient() {
        wczytaj();
        zoom = klawisz("Zoom", GLFW.GLFW_KEY_C);
        menu = klawisz("Menu", GLFW.GLFW_KEY_RIGHT_SHIFT);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.wasPressed()) mc.setScreen(new MenuScreen());
        });
        HudRenderCallback.EVENT.register((ctx, tick) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (!hud || mc.player == null || mc.options.hudHidden) return;
            String xyz = "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ();
            ctx.drawTextWithShadow(mc.textRenderer, "FPS: " + mc.getCurrentFps(), 5, 5, 0xFFFF55FF);
            ctx.drawTextWithShadow(mc.textRenderer, xyz, 5, 17, 0xFFFFFFFF);
        });
    }

    private static KeyBinding klawisz(String nazwa, int kod) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(nazwa, InputUtil.Type.KEYSYM, kod, "PRONOUNN VISUALS"));
    }

    static void zapisz() {
        try { Files.writeString(PLIK, fov + " " + hud); } catch (Exception ignored) {}
    }

    private static void wczytaj() {
        try {
            String[] d = Files.readString(PLIK).trim().split(" ");
            fov = Integer.parseInt(d[0]);
            hud = Boolean.parseBoolean(d[1]);
        } catch (Exception ignored) {} // brak pliku: domyślne ustawienia
    }
}
