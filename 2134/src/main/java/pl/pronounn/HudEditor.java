package pl.pronounn;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditor extends Screen {
    private Hud ciagniety;
    private double dx, dy;

    public HudEditor() { super(Text.literal("Edytor HUD")); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x50000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        Hud.rysuj(ctx, true);
        for (Hud e : Hud.values()) {
            int x = (int) (e.x * width), y = (int) (e.y * height);
            int w = (int) (e.szer * e.skala), h = (int) (e.wys * e.skala);
            Rysuj.okragly(ctx, x - 2, y - 2, x + w + 2, y + h + 2, 7, najechany(e, mx, my) ? 0x50FFFFFF : 0x25FFFFFF);
            if (!e.opcja.on()) {
                Rysuj.okragly(ctx, x, y, x + w, y + h, 6, 0xA0550000);
                ctx.drawCenteredTextWithShadow(textRenderer, Czcionka.t("UKRYTE"), x + w / 2, y + h / 2 - 4, 0xFFFF8888);
            }
        }
        ctx.drawCenteredTextWithShadow(textRenderer, Czcionka.t("Przeciągnij: przesuń   Kółko: rozmiar"), width / 2, height / 2 - 30, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, Czcionka.t("PPM: ukryj/pokaż   R: reset   ESC: zapisz"), width / 2, height / 2 - 18, 0xFFFFFFFF);
    }

    private boolean najechany(Hud e, double mx, double my) {
        double x = e.x * width, y = e.y * height;
        return mx >= x && mx < x + e.szer * e.skala && my >= y && my < y + e.wys * e.skala;
    }

    private Hud pod(double mx, double my) {
        for (Hud e : Hud.values()) if (najechany(e, mx, my)) return e;
        return null;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        Hud e = pod(mx, my);
        if (e == null) return false;
        if (button == 1) {
            e.opcja.zmien(1);
        } else {
            ciagniety = e;
            dx = mx - e.x * width;
            dy = my - e.y * height;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double ox, double oy) {
        if (ciagniety == null) return false;
        ciagniety.x = (float) Math.max(0, Math.min(0.97, (mx - dx) / width));
        ciagniety.y = (float) Math.max(0, Math.min(0.97, (my - dy) / height));
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        ciagniety = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double poziomo, double pionowo) {
        Hud e = pod(mx, my);
        if (e == null) return false;
        e.skala = (float) Math.max(0.5, Math.min(2.5, e.skala + Math.signum(pionowo) * 0.1));
        return true;
    }

    @Override
    public boolean keyPressed(int klawisz, int scan, int mod) {
        if (klawisz == 82) { // R
            for (Hud e : Hud.values()) {
                e.x = e.domX;
                e.y = e.domY;
                e.skala = 1;
            }
            return true;
        }
        return super.keyPressed(klawisz, scan, mod);
    }

    @Override
    public boolean shouldPause() { return false; }

    @Override
    public void close() {
        Visuals.zapisz();
        client.setScreen(new MenuScreen());
    }
}
