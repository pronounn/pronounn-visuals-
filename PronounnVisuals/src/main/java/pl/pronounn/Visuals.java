package pl.pronounn;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;

public class Visuals implements ClientModInitializer {
    public static KeyBinding zoom, menu;
    private static final Path PLIK = FabricLoader.getInstance().getConfigDir().resolve("pronounn2.txt");
    private static final int[] KOLORY = {0xFFFF55CC, 0xFFAA55FF, 0xFF5577FF, 0xFF55FFFF, 0xFF55FF77, 0xFFFFDD44, 0xFFFF5555, 0xFFFFFFFF};
    private static final int[] FILTRY = {0, 0xFF8800, 0x0066FF, 0x9900FF, 0xFF44AA, 0x00FF66, 0xFF0000, 0x000022};

    public static int kolor() {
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
        });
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

        int y = 4;
        if (Opcja.ZNAK.on()) y = linia(ctx, "PRONOUNN VISUALS", y);
        if (Opcja.FPS.on()) y = linia(ctx, "FPS: " + mc.getCurrentFps(), y);
        if (Opcja.PING.on() && mc.getNetworkHandler() != null) {
            var wpis = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (wpis != null) y = linia(ctx, "Ping: " + wpis.getLatency() + " ms", y);
        }
        if (Opcja.XYZ.on()) y = linia(ctx, "XYZ: " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ(), y);
        if (Opcja.KIERUNEK.on()) y = linia(ctx, "Kierunek: " + mc.player.getHorizontalFacing().asString(), y);
        if (Opcja.ZEGAR.on()) linia(ctx, String.format("%02d:%02d", LocalTime.now().getHour(), LocalTime.now().getMinute()), y);

        if (Opcja.KLAWISZE.on()) {
            int ky = h - 90;
            klawiszHud(ctx, "W", mc.options.forwardKey, 26, ky, 20);
            klawiszHud(ctx, "A", mc.options.leftKey, 4, ky + 22, 20);
            klawiszHud(ctx, "S", mc.options.backKey, 26, ky + 22, 20);
            klawiszHud(ctx, "D", mc.options.rightKey, 48, ky + 22, 20);
            klawiszHud(ctx, "LPM", mc.options.attackKey, 4, ky + 44, 31);
            klawiszHud(ctx, "PPM", mc.options.useKey, 37, ky + 44, 31);
            klawiszHud(ctx, "SPACJA", mc.options.jumpKey, 4, ky + 66, 64);
        }

        if (Opcja.ZBROJA.on()) {
            EquipmentSlot[] sloty = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
            int x = w / 2 + 96;
            for (EquipmentSlot slot : sloty) {
                ItemStack item = mc.player.getEquippedStack(slot);
                if (item.isEmpty()) continue;
                ctx.drawItem(item, x, h - 20);
                if (item.isDamageable()) {
                    int procent = 100 * (item.getMaxDamage() - item.getDamage()) / item.getMaxDamage();
                    ctx.drawCenteredTextWithShadow(mc.textRenderer, procent + "%", x + 8, h - 30, kolor());
                }
                x += 26;
            }
        }
    }

    private static int linia(DrawContext ctx, String tekst, int y) {
        var font = MinecraftClient.getInstance().textRenderer;
        if (Opcja.TLO.on()) {
            ctx.fill(4, y, 12 + font.getWidth(tekst), y + 13, 0x90000000);
            ctx.fill(4, y, 6, y + 13, kolor());
        }
        ctx.drawTextWithShadow(font, tekst, 9, y + 3, kolor());
        return y + 15;
    }

    private static void klawiszHud(DrawContext ctx, String nazwa, KeyBinding k, int x, int y, int szer) {
        boolean wcisniety = k.isPressed();
        ctx.fill(x, y, x + szer, y + 20, wcisniety ? kolor() : 0x90000000);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, nazwa, x + szer / 2, y + 6,
                wcisniety ? 0xFF000000 : 0xFFFFFFFF);
    }

    private static KeyBinding klawisz(String nazwa, int kod) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding(nazwa, InputUtil.Type.KEYSYM, kod, "PRONOUNN VISUALS"));
    }

    static void zapisz() {
        StringBuilder s = new StringBuilder();
        for (Opcja o : Opcja.values()) s.append(o.name()).append('=').append(o.i).append('\n');
        try { Files.writeString(PLIK, s); } catch (Exception ignored) {}
    }

    private static void wczytaj() {
        try {
            for (String linia : Files.readAllLines(PLIK)) {
                String[] d = linia.split("=");
                Opcja o = Opcja.valueOf(d[0]);
                o.i = Math.floorMod(Integer.parseInt(d[1]), o.wartosci.length);
            }
        } catch (Exception ignored) {} // brak pliku: domyślne ustawienia
    }
}
