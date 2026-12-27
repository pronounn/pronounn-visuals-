package pl.pronounn;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] GRUPY = {"HUD", "Widok", "Ręka", "Styl", "Efekty"};

    public MenuScreen() { super(Text.literal("PRONOUNN VISUALS")); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, Czcionka.t("PRONOUNN VISUALS"), width / 2, 24, Visuals.kolor());
        ctx.drawCenteredTextWithShadow(textRenderer, Czcionka.t("LPM: dalej   PPM: wstecz"), width / 2, 36, 0xFFAAAAAA);
        Rysuj.okragly(ctx, width - 94, height - 26, width - 6, height - 6, 8, naPrzycisku(mx, my) ? Visuals.kolor() : 0xD0111118);
        ctx.drawCenteredTextWithShadow(textRenderer, Czcionka.t("✎ Edytor HUD"), width - 50, height - 20, 0xFFFFFFFF);
        Rysuj.okragly(ctx, 6, height - 26, 94, height - 6, 8, naBoost(mx, my) ? Visuals.kolor() : 0xD0111118);
        ctx.drawCenteredTextWithShadow(textRenderer, Czcionka.t(boost ? "Włączono ✔" : "⚡ FPS Boost"), 50, height - 20, 0xFFFFFFFF);
        for (int g = 0; g < GRUPY.length; g++) {
            int x = kolumna(g), y = 50;
            Rysuj.okragly(ctx, x, y, x + 92, y + 16, 6, Visuals.kolor());
            ctx.drawCenteredTextWithShadow(textRenderer, Czcionka.t(GRUPY[g]), x + 46, y + 4, 0xFFFFFFFF);
            for (Opcja o : Opcja.values()) {
                if (!o.grupa.equals(GRUPY[g])) continue;
                y += 17;
                boolean nad = mx >= x && mx < x + 92 && my >= y && my < y + 16;
                Rysuj.okragly(ctx, x, y, x + 92, y + 16, 6, nad ? 0xE0333344 : 0xD0111118);
                ctx.drawTextWithShadow(textRenderer, Czcionka.t(o.nazwa), x + 4, y + 4, 0xFFFFFFFF);
                String v = o.wartosc();
                ctx.drawTextWithShadow(textRenderer, Czcionka.t(v), x + 89 - textRenderer.getWidth(Czcionka.t(v)), y + 4,
                        v.equals("OFF") ? 0xFF777777 : Visuals.kolor());
            }
        }
    }

    private boolean boost;

    private boolean naBoost(double mx, double my) { return mx >= 6 && mx < 94 && my >= height - 26; }

    private boolean naPrzycisku(double mx, double my) { return mx >= width - 94 && my >= height - 26; }

    private int kolumna(int g) { return width / 2 - 236 + g * 95; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (naBoost(mx, my)) {
            Boost.wlacz(client);
            boost = true;
            return true;
        }
        if (naPrzycisku(mx, my)) {
            Visuals.zapisz();
            client.setScreen(new HudEditor());
            return true;
        }
        for (int g = 0; g < GRUPY.length; g++) {
            int x = kolumna(g), y = 50;
            for (Opcja o : Opcja.values()) {
                if (!o.grupa.equals(GRUPY[g])) continue;
                y += 17;
                if (mx >= x && mx < x + 92 && my >= y && my < y + 16) {
                    o.zmien(button == 1 ? -1 : 1);
                    if (o == Opcja.DZWIEK) Dzwiek.graj(); // podgląd
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void close() {
        Visuals.zapisz();
        super.close();
    }
}
