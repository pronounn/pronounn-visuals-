package pl.pronounn;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public class StartScreen extends Screen {
    private static final String[] PRZYCISKI = {"Multiplayer", "Singleplayer", "Opcje", "Visuale", "Wyjdź"};
    private final float[] najazd = new float[PRZYCISKI.length]; // płynne podświetlenie

    public StartScreen() { super(Text.literal("PRONOUNN VISUALS")); }

    private int gora() { return height / 2 - PRZYCISKI.length * 14; }

    private int pod(double mx, double my) {
        for (int i = 0; i < PRZYCISKI.length; i++) {
            int y = gora() + i * 28;
            if (mx >= 22 && mx < 152 && my >= y && my < y + 24) return i;
        }
        return -1;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fillGradient(0, 0, width, height, 0xFF1A0B2E, 0xFF07070F);
        double czas = System.nanoTime() / 1e9;
        for (int i = 0; i < 45; i++) { // unoszące się kropki
            int x = (int) ((i * 97.3 + Math.sin(czas * 0.5 + i) * 12) % width);
            int y = height - (int) ((i * 53.7 + czas * (8 + i % 7)) % height);
            int r = 1 + i % 3;
            Rysuj.okragly(ctx, x, y, x + r * 2, y + r * 2, r, 0x50000000 | (Visuals.kolor() & 0xFFFFFF));
        }
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        Rysuj.okragly(ctx, 12, gora() - 14, 162, gora() + PRZYCISKI.length * 28 + 10, 12, 0x90000000);
        int nad = pod(mx, my);
        for (int i = 0; i < PRZYCISKI.length; i++) {
            najazd[i] += ((i == nad ? 1 : 0) - najazd[i]) * 0.2f;
            int y = gora() + i * 28, x = 22 + (int) (najazd[i] * 5);
            int akcent = Visuals.kolor() & 0xFFFFFF;
            int poswiata = (int) (najazd[i] * 0x60);
            Rysuj.okragly(ctx, x - 2, y - 2, x + 132, y + 26, 11, poswiata << 24 | akcent);
            Rysuj.okragly(ctx, x, y, x + 130, y + 24, 9, 0xD0201830);
            Rysuj.okragly(ctx, x + 6, y + 6, x + 10, y + 18, 2, 0xFF000000 | akcent);
            ctx.drawTextWithShadow(textRenderer, Czcionka.t(PRZYCISKI[i]), x + 18, y + 8, 0xFFFFFFFF);
            ctx.drawTextWithShadow(textRenderer, Czcionka.t(">"), x + 116, y + 8, i == nad ? 0xFF000000 | akcent : 0xFF666677);
        }

        int srodek = 162 + (width - 162) / 2;
        float skala = Math.min(3f, (width - 182) / (float) Math.max(1, textRenderer.getWidth(Czcionka.t("PRONOUNN"))));
        var m = ctx.getMatrices();
        m.push();
        m.translate(srodek, height / 2f - 12 * skala, 0);
        m.scale(skala, skala, 1);
        ctx.drawCenteredTextWithShadow(textRenderer, Czcionka.t("PRONOUNN"), 0, 0, Visuals.kolor());
        ctx.drawCenteredTextWithShadow(textRenderer, Czcionka.t("VISUALS"), 0, 12, 0xFFFFFFFF);
        m.pop();

        // gwiazda Dawida pod napisem
        int promien = (int) Math.min(34, height / 8f);
        int sy = (int) (height / 2f + 12 * skala) + promien + 6;
        gwiazda(ctx, srodek, sy, promien, Visuals.kolor());
        ctx.drawTextWithShadow(textRenderer, Czcionka.t("PRONOUNN VISUALS 3.1"), 8, height - 12, 0x80FFFFFF);
    }

    // dwa nałożone trójkąty rysowane w pikselach ekranu, żeby linie były gładkie
    private void gwiazda(DrawContext ctx, int x, int y, int r, int kolor) {
        int s = Math.max(1, (int) client.getWindow().getScaleFactor());
        var m = ctx.getMatrices();
        m.push();
        m.scale(1f / s, 1f / s, 1);
        for (int t = 0; t < 2; t++) {
            for (int bok = 0; bok < 3; bok++) {
                double a = Math.toRadians(-90 + t * 180 + bok * 120), b = Math.toRadians(-90 + t * 180 + (bok + 1) * 120);
                double x1 = (x + Math.cos(a) * r) * s, y1 = (y + Math.sin(a) * r) * s;
                double x2 = (x + Math.cos(b) * r) * s, y2 = (y + Math.sin(b) * r) * s;
                int kroki = (int) Math.max(Math.abs(x2 - x1), Math.abs(y2 - y1));
                for (int i = 0; i <= kroki; i += 2) {
                    int px = (int) (x1 + (x2 - x1) * i / Math.max(1, kroki));
                    int py = (int) (y1 + (y2 - y1) * i / Math.max(1, kroki));
                    ctx.fill(px - s, py - s, px + s, py + s, kolor);
                }
            }
        }
        m.pop();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0) return false;
        switch (pod(mx, my)) {
            case 0 -> client.setScreen(new MultiplayerScreen(this));
            case 1 -> client.setScreen(new SelectWorldScreen(this));
            case 2 -> client.setScreen(new OptionsScreen(this, client.options));
            case 3 -> client.setScreen(new MenuScreen());
            case 4 -> client.scheduleStop();
            default -> { return false; }
        }
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
