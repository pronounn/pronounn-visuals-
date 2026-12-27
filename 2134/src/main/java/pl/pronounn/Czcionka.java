package pl.pronounn;

import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class Czcionka {
    private static final Style OKRAGLA = Style.EMPTY.withFont(Identifier.of("pronounnvisuals", "okragla"));

    public static Text t(String napis) {
        return Opcja.CZCIONKA.on() ? Text.literal(napis).setStyle(OKRAGLA) : Text.literal(napis);
    }
}
