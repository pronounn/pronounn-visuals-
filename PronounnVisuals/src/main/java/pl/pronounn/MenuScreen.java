package pl.pronounn;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    private static final String[] GRUPY = {"HUD", "Widok", "Ręka", "Styl"};

    public MenuScreen() { super(Text.literal("PRONOUNN VISUALS")); }

    @Override
    public void renderBackground(DrawContext ctx, int mx, int my, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, "PRONOUNN VISUALS", width / 2, 24, Visuals.kolor());
        ctx.drawCenteredTextWithShadow(textRenderer, "LPM: dalej   PPM: wstecz", width / 2, 36, 0xFFAAAAAA);
        for (int g = 0; g < GRUPY.length; g++) {
            int x = kolumna(g), y = 50;
            ctx.fill(x, y, x + 104, y + 16, Visuals.kolor());
            ctx.drawCenteredTextWithShadow(textRenderer, GRUPY[g], x + 52, y + 4, 0xFFFFFFFF);
            for (Opcja o : Opcja.values()) {
                if (!o.grupa.equals(GRUPY[g])) continue;
                y += 17;
                boolean nad = mx >= x && mx < x + 104 && my >= y && my < y + 16;
                ctx.fill(x, y, x + 104, y + 16, nad ? 0xE0333344 : 0xD0111118);
                ctx.drawTextWithShadow(textRenderer, o.nazwa, x + 4, y + 4, 0xFFFFFFFF);
                String v = o.wartosc();
                ctx.drawTextWithShadow(textRenderer, v, x + 100 - textRenderer.getWidth(v), y + 4,
                        v.equals("OFF") ? 0xFF777777 : Visuals.kolor());
            }
        }
    }

    private int kolumna(int g) { return width / 2 - 214 + g * 108; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int g = 0; g < GRUPY.length; g++) {
            int x = kolumna(g), y = 50;
            for (Opcja o : Opcja.values()) {
                if (!o.grupa.equals(GRUPY[g])) continue;
                y += 17;
                if (mx >= x && mx < x + 104 && my >= y && my < y + 16) {
                    o.zmien(button == 1 ? -1 : 1);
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
