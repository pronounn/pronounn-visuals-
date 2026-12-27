package pl.pronounn;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class Dzwiek {
    // te same kolejności co w Opcja.DZWIEK (bez "brak")
    private static final String[] ID = {"block.glass.break", "entity.item.pickup", "entity.experience_orb.pickup",
            "block.note_block.bell", "block.anvil.land", "block.amethyst_block.hit", "block.bamboo_wood.break"};
    private static final float[] TON = {1.2f, 1.6f, 1.0f, 1.4f, 1.8f, 1.0f, 1.2f};

    public static void graj() {
        if (!Opcja.DZWIEK.on()) return;
        int i = Opcja.DZWIEK.i - 1;
        MinecraftClient.getInstance().getSoundManager()
                .play(PositionedSoundInstance.master(SoundEvent.of(Identifier.of(ID[i])), TON[i]));
    }
}
