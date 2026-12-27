package pl.pronounn;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

// aureola i cząsteczki wokół przeciwnika; test głębi zostaje, więc nic nie widać przez ściany
public class Efekty {
    private static final int SEGMENTY = 96;

    public static void rysuj(WorldRenderContext ctx) {
        if (!Opcja.AUREOLA.on() && !Opcja.CZASTKI.on()) return;
        if (ctx.consumers() == null || ctx.matrixStack() == null || Hud.walczacy().isEmpty()) return;

        VertexConsumer vc = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        Matrix4f m = ctx.matrixStack().peek().getPositionMatrix();
        Vec3d kamera = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickDelta(false);
        double czas = System.nanoTime() / 1e9;
        int rgb = Visuals.kolor() & 0xFFFFFF;

        for (PlayerEntity p : Hud.walczacy()) {
            if (p.isInvisible()) continue;
            Vec3d poz = p.getLerpedPos(delta).subtract(kamera);
            float x = (float) poz.x, y = (float) poz.y, z = (float) poz.z;
            float promien = p.getWidth() * 1.05f, wys = p.getHeight();

            if (Opcja.AUREOLA.on()) {
                float faza = (float) (czas * 2.6);
                float h = y + wys * (0.5f + 0.5f * (float) Math.sin(faza));
                float ogon = -(float) Math.cos(faza) * 0.45f; // smuga za kierunkiem ruchu
                for (int i = 0; i < SEGMENTY; i++) {
                    double a = Math.PI * 2 * i / SEGMENTY, b = Math.PI * 2 * (i + 1) / SEGMENTY;
                    float ax = x + (float) Math.cos(a) * promien, az = z + (float) Math.sin(a) * promien;
                    float bx = x + (float) Math.cos(b) * promien, bz = z + (float) Math.sin(b) * promien;
                    pas(vc, m, ax, az, bx, bz, h, h + ogon, 0x90000000 | rgb, rgb);
                    pas(vc, m, ax, az, bx, bz, h - 0.02f, h + 0.02f, 0xFF000000 | rgb, 0xFF000000 | rgb);
                }
            }

            if (Opcja.CZASTKI.on()) {
                Vector3f prawo = new Vector3f(1, 0, 0).rotate(ctx.camera().getRotation());
                Vector3f gora = new Vector3f(0, 1, 0).rotate(ctx.camera().getRotation());
                for (int i = 0; i < 24; i++) {
                    double kat = czas * 1.4 + i * 2.399;
                    float postep = (float) ((czas * 0.35 + i / 24.0) % 1.0);
                    float r = promien * (1.15f + 0.25f * (float) Math.sin(i * 1.7));
                    float cx = x + (float) Math.cos(kat) * r, cy = y + postep * (wys + 0.3f), cz = z + (float) Math.sin(kat) * r;
                    int alfa = (int) (255 * Math.sin(Math.PI * postep)); // płynne pojawianie i znikanie
                    kropka(vc, m, cx, cy, cz, prawo, gora, 0.075f, (alfa / 4) << 24 | rgb);
                    kropka(vc, m, cx, cy, cz, prawo, gora, 0.028f, alfa << 24 | 0xFFFFFF);
                }
            }
        }
        if (ctx.consumers() instanceof VertexConsumerProvider.Immediate natychmiast) {
            natychmiast.draw(RenderLayer.getDebugQuads());
        }
    }

    private static void pas(VertexConsumer vc, Matrix4f m, float ax, float az, float bx, float bz,
                            float y1, float y2, int k1, int k2) {
        vc.vertex(m, ax, y1, az).color(k1);
        vc.vertex(m, bx, y1, bz).color(k1);
        vc.vertex(m, bx, y2, bz).color(k2);
        vc.vertex(m, ax, y2, az).color(k2);
    }

    // okrągła cząsteczka zwrócona do kamery
    private static void kropka(VertexConsumer vc, Matrix4f m, float x, float y, float z,
                               Vector3f p, Vector3f g, float r, int kolor) {
        for (int i = 0; i < 8; i += 2) {
            vc.vertex(m, x, y, z).color(kolor);
            for (int j = 0; j < 3; j++) {
                double a = Math.PI * (i + j) / 4;
                float c = (float) Math.cos(a) * r, s = (float) Math.sin(a) * r;
                vc.vertex(m, x + p.x * c + g.x * s, y + p.y * c + g.y * s, z + p.z * c + g.z * s).color(kolor);
            }
        }
    }
}
