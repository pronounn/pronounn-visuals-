package pl.pronounn;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

// aureola i cząsteczki wokół przeciwnika; test głębi zostaje, więc nic nie widać przez ściany
public class Efekty {
    private static final int SEGMENTY = 96;

    private record Krag(Vec3d poz, double start) {}

    private static final List<Krag> KREGI = new ArrayList<>();
    private static final Deque<Vec3d> SLAD = new ArrayDeque<>();
    private static boolean naZiemi = true;

    private record Iskra(Vec3d poz, Vec3d ped, double start) {}

    private static final List<Iskra> ISKRY = new ArrayList<>();
    private static final List<Krag> ZGONY = new ArrayList<>();

    public static void trafienie(Entity e) {
        if (!Opcja.WYBUCH.on() || e.isInvisible()) return;
        double teraz = System.nanoTime() / 1e9;
        Vec3d srodek = e.getPos().add(0, e.getHeight() * 0.6, 0);
        for (int i = 0; i < 16; i++) {
            Vec3d ped = new Vec3d(Math.random() - 0.5, Math.random() - 0.2, Math.random() - 0.5).multiply(2.6);
            ISKRY.add(new Iskra(srodek, ped, teraz));
        }
    }

    public static void zabity(Vec3d poz) {
        if (Opcja.ZABICIE.on()) ZGONY.add(new Krag(poz, System.nanoTime() / 1e9));
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            KREGI.clear();
            ISKRY.clear();
            ZGONY.clear();
            SLAD.clear();
            return;
        }
        double teraz = System.nanoTime() / 1e9;
        if (naZiemi && !mc.player.isOnGround() && mc.player.getVelocity().y > 0) {
            KREGI.add(new Krag(mc.player.getPos(), teraz));
        }
        naZiemi = mc.player.isOnGround();
        KREGI.removeIf(k -> teraz - k.start() > 1);
        ISKRY.removeIf(i -> teraz - i.start() > 0.7);
        ZGONY.removeIf(k -> teraz - k.start() > 1.5);
        SLAD.addFirst(mc.player.getPos());
        while (SLAD.size() > 14) SLAD.removeLast();
    }

    // własne efekty: kręgi przy skoku oraz (tylko w widoku z trzeciej osoby) smuga i kapelusz
    private static void wlasne(VertexConsumer vc, Matrix4f m, Vec3d kamera, float delta, double czas, int rgb) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;

        if (Opcja.SKOK.on()) {
            for (Krag k : KREGI) {
                float t = (float) Math.min(1, czas - k.start());
                Vec3d p = k.poz().subtract(kamera);
                stozek(vc, m, (float) p.x, (float) p.y + 0.03f, (float) p.z, 0.3f + t * 1.1f, 0.18f + t * 1.1f, 0,
                        (int) (220 * (1 - t)) << 24 | rgb, rgb);
            }
        }
        if (mc.options.getPerspective().isFirstPerson() || mc.player.isInvisible()) return;

        Vec3d gracz = mc.player.getLerpedPos(delta);
        if (Opcja.SMUGA.on()) {
            Vec3d poprzedni = gracz.subtract(kamera);
            int i = 0;
            for (Vec3d punkt : SLAD) {
                if (i++ == 0) continue; // najnowszy punkt wyprzedza płynną pozycję
                Vec3d p = punkt.subtract(kamera);
                int alfa = 150 * (SLAD.size() - i + 1) / SLAD.size();
                pas(vc, m, (float) poprzedni.x, (float) poprzedni.z, (float) p.x, (float) p.z,
                        (float) p.y + 0.3f, (float) p.y + 1.1f, alfa << 24 | rgb, rgb);
                poprzedni = p;
            }
        }
        if (Opcja.KAPELUSZ.on()) {
            Vec3d p = gracz.subtract(kamera);
            stozek(vc, m, (float) p.x, (float) p.y + mc.player.getHeight() + 0.02f, (float) p.z, 0.6f, 0, 0.3f,
                    0x90000000 | rgb, 0xE0000000 | rgb);
        }
    }

    // pierścień między dwoma promieniami; z wysokością i promieniem 0 w środku daje stożek
    private static void stozek(VertexConsumer vc, Matrix4f m, float x, float y, float z, float r1, float r2,
                               float wys, int k1, int k2) {
        for (int i = 0; i < SEGMENTY; i++) {
            double a = Math.PI * 2 * i / SEGMENTY, b = Math.PI * 2 * (i + 1) / SEGMENTY;
            float ac = (float) Math.cos(a), as = (float) Math.sin(a), bc = (float) Math.cos(b), bs = (float) Math.sin(b);
            vc.vertex(m, x + ac * r1, y, z + as * r1).color(k1);
            vc.vertex(m, x + bc * r1, y, z + bs * r1).color(k1);
            vc.vertex(m, x + bc * r2, y + wys, z + bs * r2).color(k2);
            vc.vertex(m, x + ac * r2, y + wys, z + as * r2).color(k2);
        }
    }

    private static void swiat(VertexConsumer vc, Matrix4f m, WorldRenderContext ctx, Vec3d kamera, float delta,
                              double czas, int rgb) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        Vector3f p = new Vector3f(1, 0, 0).rotate(ctx.camera().getRotation());
        Vector3f g = new Vector3f(0, 1, 0).rotate(ctx.camera().getRotation());

        for (Iskra i : ISKRY) {
            float t = (float) (czas - i.start());
            Vec3d q = i.poz().add(i.ped().multiply(t)).add(0, -2.5 * t * t, 0).subtract(kamera);
            int k = (int) (255 * Math.max(0, 1 - t / 0.7f)) << 24 | rgb;
            ksztalt(vc, m, q, p, g, Opcja.WYBUCH.i, Opcja.WYBUCH.i == 1 ? 0.05f : 0.11f, k);
        }
        for (Krag z : ZGONY) {
            float t = (float) Math.min(1, (czas - z.start()) / 1.5);
            Vec3d q = z.poz().subtract(kamera);
            int k = (int) (200 * (1 - t)) << 24 | rgb;
            stozek(vc, m, (float) q.x, (float) q.y, (float) q.z, 0.45f, 0.1f, 6, k, rgb); // słup światła
            for (int n = 0; n < 3; n++) {
                float r = t * (1.2f + n * 0.7f);
                stozek(vc, m, (float) q.x, (float) q.y + 0.05f + n * 0.6f * t, (float) q.z, r + 0.15f, r, 0, k, k);
            }
        }
        if (Opcja.SWIETLIKI.on()) {
            Vec3d gracz = mc.player.getLerpedPos(delta).subtract(kamera);
            for (int i = 0; i < 20; i++) {
                double a = i * 2.399 + czas * 0.15, r = 2.5 + (i % 5) * 0.7;
                Vec3d q = gracz.add(Math.cos(a) * r, 0.4 + (i % 7) * 0.35 + Math.sin(czas + i) * 0.3, Math.sin(a) * r);
                int alfa = (int) (130 + 110 * Math.sin(czas * 2 + i));
                ksztalt(vc, m, q, p, g, 1, 0.07f, (alfa / 4) << 24 | rgb);
                ksztalt(vc, m, q, p, g, 1, 0.025f, alfa << 24 | rgb);
            }
        }
        if (Opcja.SKRZYDLA.on() && !mc.options.getPerspective().isFirstPerson() && !mc.player.isInvisible()) {
            double yaw = Math.toRadians(mc.player.bodyYaw);
            Vec3d tyl = new Vec3d(Math.sin(yaw), 0, -Math.cos(yaw));
            Vec3d bok = new Vec3d(Math.cos(yaw), 0, Math.sin(yaw));
            Vec3d plecy = mc.player.getLerpedPos(delta).subtract(kamera)
                    .add(0, mc.player.getHeight() * 0.68, 0).add(tyl.multiply(0.18));
            double mach = 0.45 + 0.3 * Math.sin(czas * 3);
            float[][] obrys = {{0.3f, 0.45f}, {0.85f, 0.75f}, {1.35f, 0.65f}, {1.1f, 0.25f}, {0.95f, -0.15f},
                    {0.6f, -0.2f}, {0.45f, -0.55f}, {0.15f, -0.25f}};
            for (int strona = -1; strona <= 1; strona += 2) {
                Vec3d os = bok.multiply(strona * Math.cos(mach)).add(tyl.multiply(Math.sin(mach)));
                for (int i = 0; i < obrys.length - 1; i++) {
                    Vec3d a = plecy.add(os.multiply(obrys[i][0])).add(0, obrys[i][1], 0);
                    Vec3d b = plecy.add(os.multiply(obrys[i + 1][0])).add(0, obrys[i + 1][1], 0);
                    punkt(vc, m, plecy, 0xC0000000 | rgb);
                    punkt(vc, m, a, 0x50000000 | rgb);
                    punkt(vc, m, b, 0x50000000 | rgb);
                    punkt(vc, m, b, 0x50000000 | rgb);
                }
            }
        }
    }

    private static void punkt(VertexConsumer vc, Matrix4f m, Vec3d v, int kolor) {
        vc.vertex(m, (float) v.x, (float) v.y, (float) v.z).color(kolor);
    }

    // płaski kształt zwrócony do kamery: 1 kółko, 2 gwiazdka, 3 serce
    private static void ksztalt(VertexConsumer vc, Matrix4f m, Vec3d s, Vector3f p, Vector3f g,
                                int rodzaj, float r, int kolor) {
        int n = 20;
        for (int i = 0; i < n; i++) {
            Vec3d a = obrys(s, p, g, rodzaj, r, i, n), b = obrys(s, p, g, rodzaj, r, i + 1, n);
            punkt(vc, m, s, kolor);
            punkt(vc, m, a, kolor);
            punkt(vc, m, b, kolor);
            punkt(vc, m, b, kolor);
        }
    }

    private static Vec3d obrys(Vec3d s, Vector3f p, Vector3f g, int rodzaj, float r, int i, int n) {
        double t = Math.PI * 2 * i / n;
        double x = Math.cos(t), y = Math.sin(t);
        if (rodzaj == 2) {
            double d = i % 4 == 0 ? 1.3 : i % 4 == 2 ? 0.35 : 0.6; // 5 ramion
            x *= d;
            y *= d;
        } else if (rodzaj == 3) {
            x = Math.pow(Math.sin(t), 3);
            y = (13 * Math.cos(t) - 5 * Math.cos(2 * t) - 2 * Math.cos(3 * t) - Math.cos(4 * t)) / 16;
        }
        double u = x * r, w = y * r;
        return s.add(p.x * u + g.x * w, p.y * u + g.y * w, p.z * u + g.z * w);
    }

    public static void rysuj(WorldRenderContext ctx) {
        if (ctx.consumers() == null || ctx.matrixStack() == null) return;

        VertexConsumer vc = ctx.consumers().getBuffer(RenderLayer.getDebugQuads());
        Matrix4f m = ctx.matrixStack().peek().getPositionMatrix();
        Vec3d kamera = ctx.camera().getPos();
        float delta = ctx.tickCounter().getTickDelta(false);
        double czas = System.nanoTime() / 1e9;
        int rgb = Visuals.kolor() & 0xFFFFFF;

        wlasne(vc, m, kamera, delta, czas, rgb);
        swiat(vc, m, ctx, kamera, delta, czas, rgb);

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
