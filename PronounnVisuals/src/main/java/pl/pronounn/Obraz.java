package pl.pronounn;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

// jasność, kontrast i nasycenie: kopiuje obraz świata i rysuje go ponownie przez własny shader
public class Obraz {
    private static int program, vao, tekstura, uJ, uK, uN;

    private static float procent(Opcja o) { return Integer.parseInt(o.wartosc().replace("%", "")) / 100f; }

    public static void naloz() {
        float j = procent(Opcja.JASNOSC), k = procent(Opcja.KONTRAST), n = procent(Opcja.NASYCENIE);
        if (j == 1 && k == 1 && n == 1) return;

        // zapamiętujemy stan OpenGL, żeby nie popsuć renderowania gry
        int staryProgram = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
        int staryVao = GL11.glGetInteger(GL30.GL_VERTEX_ARRAY_BINDING);
        int staraJednostka = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
        GL13.glActiveTexture(GL13.GL_TEXTURE0);
        int staraTekstura = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int staryOdczyt = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
        boolean glebia = GL11.glIsEnabled(GL11.GL_DEPTH_TEST), mieszanie = GL11.glIsEnabled(GL11.GL_BLEND);
        boolean culling = GL11.glIsEnabled(GL11.GL_CULL_FACE), nozyczki = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);

        if (program == 0) przygotuj();
        int[] v = new int[4];
        GL11.glGetIntegerv(GL11.GL_VIEWPORT, v);

        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING));
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tekstura);
        GL11.glCopyTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGB, v[0], v[1], v[2], v[3], 0);

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
        GL20.glUseProgram(program);
        GL20.glUniform1f(uJ, j);
        GL20.glUniform1f(uK, k);
        GL20.glUniform1f(uN, n);
        GL30.glBindVertexArray(vao);
        GL11.glDrawArrays(GL11.GL_TRIANGLES, 0, 3);

        GL30.glBindVertexArray(staryVao);
        GL20.glUseProgram(staryProgram);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, staraTekstura);
        GL13.glActiveTexture(staraJednostka);
        GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, staryOdczyt);
        if (glebia) GL11.glEnable(GL11.GL_DEPTH_TEST);
        if (mieszanie) GL11.glEnable(GL11.GL_BLEND);
        if (culling) GL11.glEnable(GL11.GL_CULL_FACE);
        if (nozyczki) GL11.glEnable(GL11.GL_SCISSOR_TEST);
    }

    private static void przygotuj() {
        program = GL20.glCreateProgram();
        dodaj(GL20.GL_VERTEX_SHADER, """
                #version 150
                out vec2 uv;
                void main() {
                    uv = vec2((gl_VertexID << 1) & 2, gl_VertexID & 2);
                    gl_Position = vec4(uv * 2.0 - 1.0, 0.0, 1.0);
                }
                """);
        dodaj(GL20.GL_FRAGMENT_SHADER, """
                #version 150
                uniform sampler2D obraz;
                uniform float jasnosc, kontrast, nasycenie;
                in vec2 uv;
                out vec4 kolor;
                void main() {
                    vec3 c = texture(obraz, uv).rgb * jasnosc;
                    c = (c - 0.5) * kontrast + 0.5;
                    float szary = dot(c, vec3(0.2126, 0.7152, 0.0722));
                    kolor = vec4(clamp(mix(vec3(szary), c, nasycenie), 0.0, 1.0), 1.0);
                }
                """);
        GL20.glLinkProgram(program);
        if (GL20.glGetProgrami(program, GL20.GL_LINK_STATUS) == GL11.GL_FALSE) {
            throw new IllegalStateException(GL20.glGetProgramInfoLog(program));
        }
        uJ = GL20.glGetUniformLocation(program, "jasnosc");
        uK = GL20.glGetUniformLocation(program, "kontrast");
        uN = GL20.glGetUniformLocation(program, "nasycenie");
        vao = GL30.glGenVertexArrays();
        tekstura = GL11.glGenTextures();
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, tekstura);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
    }

    private static void dodaj(int typ, String kod) {
        int s = GL20.glCreateShader(typ);
        GL20.glShaderSource(s, kod);
        GL20.glCompileShader(s);
        GL20.glAttachShader(program, s);
    }
}
