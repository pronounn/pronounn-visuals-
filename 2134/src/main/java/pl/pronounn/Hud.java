package pl.pronounn;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;

import java.time.LocalTime;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

// elementy HUD: pozycja to ułamek ekranu, więc działa przy każdej rozdzielczości
public enum Hud {
    LOGO(Opcja.ZNAK, 0.01f, 0.02f), FPS(Opcja.FPS, 0.01f, 0.08f), PING(Opcja.PING, 0.01f, 0.14f),
    XYZ(Opcja.XYZ, 0.01f, 0.20f), KIERUNEK(Opcja.KIERUNEK, 0.01f, 0.26f), ZEGAR(Opcja.ZEGAR, 0.01f, 0.32f),
    KLAWISZE(Opcja.KLAWISZE, 0.01f, 0.60f), ZBROJA(Opcja.ZBROJA, 0.70f, 0.90f), CEL(Opcja.CEL_INFO, 0.60f, 0.55f);

    public final Opcja opcja;
    public final float domX, domY;
    public float x, y, skala = 1;
    public int szer = 60, wys = 16;

    private static final Map<PlayerEntity, Long> WALKA = new LinkedHashMap<>();

    Hud(Opcja opcja, float x, float y) {
        this.opcja = opcja;
        this.domX = this.x = x;
        this.domY = this.y = y;
    }

    public static void rysuj(DrawContext ctx, boolean edytor) {
        for (Hud e : values()) {
            if (!edytor && !e.opcja.on()) continue;
            var m = ctx.getMatrices();
            m.push();
            m.translate(e.x * ctx.getScaledWindowWidth(), e.y * ctx.getScaledWindowHeight(), 0);
            m.scale(e.skala, e.skala, 1);
            e.zawartosc(ctx, edytor);
            m.pop();
        }
    }

    private void zawartosc(DrawContext ctx, boolean edytor) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        switch (this) {
            case LOGO -> napis(ctx, "PRONOUNN VISUALS");
            case FPS -> napis(ctx, "FPS  " + mc.getCurrentFps());
            case PING -> {
                var wpis = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
                napis(ctx, "PING  " + (wpis == null ? 0 : wpis.getLatency()) + " ms");
            }
            case XYZ -> napis(ctx, "XYZ  " + mc.player.getBlockX() + " " + mc.player.getBlockY() + " " + mc.player.getBlockZ());
            case KIERUNEK -> napis(ctx, "KIERUNEK  " + mc.player.getHorizontalFacing().asString());
            case ZEGAR -> napis(ctx, String.format("%02d:%02d", LocalTime.now().getHour(), LocalTime.now().getMinute()));
            case KLAWISZE -> {
                GameOptions o = mc.options;
                klawisz(ctx, "W", o.forwardKey, 22, 0, 20);
                klawisz(ctx, "A", o.leftKey, 0, 22, 20);
                klawisz(ctx, "S", o.backKey, 22, 22, 20);
                klawisz(ctx, "D", o.rightKey, 44, 22, 20);
                klawisz(ctx, "LPM", o.attackKey, 0, 44, 31);
                klawisz(ctx, "PPM", o.useKey, 33, 44, 31);
                klawisz(ctx, "SPACJA", o.jumpKey, 0, 66, 64);
                szer = 64;
                wys = 86;
            }
            case ZBROJA -> {
                szer = 104;
                wys = 30;
                int px = 4;
                for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                    ItemStack item = mc.player.getEquippedStack(slot);
                    if (!item.isEmpty()) {
                        ctx.drawItem(item, px, 12);
                        if (item.isDamageable()) {
                            int procent = 100 * (item.getMaxDamage() - item.getDamage()) / item.getMaxDamage();
                            ctx.drawCenteredTextWithShadow(mc.textRenderer, Czcionka.t(procent + "%"), px + 8, 2, Visuals.kolor());
                        }
                    }
                    px += 26;
                }
            }
            case CEL -> cel(ctx, mc, edytor);
        }
    }

    // zapisuje, z którym graczem toczy się walka (najwyżej dwóch naraz)
    public static void walka(Entity wrog) {
        if (!(wrog instanceof PlayerEntity gracz) || gracz == MinecraftClient.getInstance().player) return;
        WALKA.put(gracz, System.currentTimeMillis());
        while (WALKA.size() > 2) {
            WALKA.remove(Collections.min(WALKA.entrySet(), Map.Entry.comparingByValue()).getKey());
        }
    }

    public static java.util.Set<PlayerEntity> walczacy() { return WALKA.keySet(); }

    private static final Map<String, Float> PASKI = new java.util.HashMap<>();

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || !mc.player.isAlive()) {
            WALKA.clear();
            return;
        }
        if (mc.player.hurtTime > 0 && mc.player.getRecentDamageSource() != null) {
            walka(mc.player.getRecentDamageSource().getAttacker());
        }
        long teraz = System.currentTimeMillis();
        for (PlayerEntity p : WALKA.keySet()) if (!p.isAlive()) Efekty.zabity(p.getPos());
        WALKA.entrySet().removeIf(e -> !e.getKey().isAlive() || e.getKey().isRemoved()
                || e.getKey().getWorld() != mc.world || teraz - e.getValue() > 5000);
    }

    private void cel(DrawContext ctx, MinecraftClient mc, boolean edytor) {
        szer = 130;
        wys = Math.max(1, WALKA.size()) * 34 - 2;
        int y = 0;
        for (PlayerEntity p : WALKA.keySet()) {
            float hp = p.getHealth() + p.getAbsorptionAmount();
            panel(ctx, mc, y, p.getName().getString(), hp, Math.max(p.getMaxHealth(), hp));
            y += 34;
        }
        if (WALKA.isEmpty() && edytor) panel(ctx, mc, 0, "Przeciwnik", 14, 20);
    }

    private void panel(DrawContext ctx, MinecraftClient mc, int y, String nazwa, float hp, float max) {
        float cel = Math.max(0, Math.min(1, hp / max));
        float ile = PASKI.getOrDefault(nazwa, cel);
        ile += (cel - ile) * 0.12f; // płynna animacja paska
        PASKI.put(nazwa, ile);
        String serca = String.format("%.1f ❤", hp / 2);
        Rysuj.okragly(ctx, 0, y, szer, y + 32, 7, 0xC0101018);
        ctx.drawTextWithShadow(mc.textRenderer, Czcionka.t(nazwa), 8, y + 7, 0xFFFFFFFF);
        ctx.drawTextWithShadow(mc.textRenderer, Czcionka.t(serca), szer - 8 - mc.textRenderer.getWidth(Czcionka.t(serca)), y + 7, 0xFFFF5555);
        int barwa = ile > 0.5f ? 0xFF55DD55 : ile > 0.25f ? 0xFFFFCC33 : 0xFFFF4444;
        Rysuj.okragly(ctx, 8, y + 21, szer - 8, y + 27, 3, 0xFF333333);
        if (ile > 0) Rysuj.okragly(ctx, 8, y + 21, 8 + Math.max(3, (int) ((szer - 16) * ile)), y + 27, 3, barwa);
    }

    private static void tlo(DrawContext ctx, int w, int h) {
        if (!Opcja.TLO.on()) return;
        Rysuj.okragly(ctx, 0, 0, w, h, 6, 0xB0101018);
        Rysuj.okragly(ctx, 3, h / 3, 5, h - h / 3, 1, Visuals.kolor()); // pasek akcentu
    }

    private void napis(DrawContext ctx, String tekst) {
        var font = MinecraftClient.getInstance().textRenderer;
        szer = font.getWidth(Czcionka.t(tekst)) + 14;
        wys = 15;
        tlo(ctx, szer, wys);
        ctx.drawTextWithShadow(font, Czcionka.t(tekst), 8, 4, Visuals.kolor());
    }

    private static void klawisz(DrawContext ctx, String nazwa, KeyBinding k, int x, int y, int w) {
        boolean wcisniety = k.isPressed();
        Rysuj.okragly(ctx, x, y, x + w, y + 20, 5, wcisniety ? Visuals.kolor() : 0xB0101018);
        ctx.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, Czcionka.t(nazwa), x + w / 2, y + 6,
                wcisniety ? 0xFF000000 : 0xFFFFFFFF);
    }
}
