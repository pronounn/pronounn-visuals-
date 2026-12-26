package pl.pronounn;

import net.minecraft.client.gui.DrawContext;

public class Rysuj {
    // prostokąt z zaokrąglonymi rogami, współrzędne jak w DrawContext.fill
    public static void okragly(DrawContext ctx, int x1, int y1, int x2, int y2, int promien, int kolor) {
        int r = Math.max(0, Math.min(promien, Math.min((x2 - x1) / 2, (y2 - y1) / 2)));
        for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int w = r - (int) Math.round(Math.sqrt(r * r - d * d));
            ctx.fill(x1 + w, y1 + i, x2 - w, y1 + i + 1, kolor);
            ctx.fill(x1 + w, y2 - i - 1, x2 - w, y2 - i, kolor);
        }
        ctx.fill(x1, y1 + r, x2, y2 - r, kolor);
    }
}
