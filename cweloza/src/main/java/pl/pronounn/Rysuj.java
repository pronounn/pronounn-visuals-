package pl.pronounn;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class Rysuj {
    // zaokrąglony prostokąt z wygładzonymi krawędziami, rysowany w prawdziwych pikselach ekranu
    public static void okragly(DrawContext ctx, int x1, int y1, int x2, int y2, int promien, int kolor) {
        int s = Math.max(1, (int) MinecraftClient.getInstance().getWindow().getScaleFactor());
        int a = x1 * s, b = y1 * s, c = x2 * s, d = y2 * s;
        int r = Math.max(0, Math.min(promien * s * (Opcja.ROGI.i == 0 ? 1 : Opcja.ROGI.i == 1 ? 2 : 4), Math.min((c - a) / 2, (d - b) / 2)));
        var m = ctx.getMatrices();
        m.push();
        m.scale(1f / s, 1f / s, 1);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            double wciecie = r - Math.sqrt(r * r - dy * dy);
            int pelne = (int) Math.ceil(wciecie);
            int brzeg = ((int) ((kolor >>> 24) * (pelne - wciecie)) << 24) | (kolor & 0xFFFFFF);
            for (int y : new int[]{b + i, d - i - 1}) {
                ctx.fill(a + pelne, y, c - pelne, y + 1, kolor);
                if (pelne > 0 && (brzeg >>> 24) > 0) {
                    ctx.fill(a + pelne - 1, y, a + pelne, y + 1, brzeg);
                    ctx.fill(c - pelne, y, c - pelne + 1, y + 1, brzeg);
                }
            }
        }
        ctx.fill(a, b + r, c, d - r, kolor);
        m.pop();
    }
}
