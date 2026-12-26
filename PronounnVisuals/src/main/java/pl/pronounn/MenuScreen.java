package pl.pronounn;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class MenuScreen extends Screen {
    public MenuScreen() { super(Text.literal("PRONOUNN VISUALS")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 24;
        addDrawableChild(new SliderWidget(x, y, 200, 20, Text.literal("FOV: " + Visuals.fov), (Visuals.fov - 30) / 140.0) {
            @Override protected void updateMessage() { setMessage(Text.literal("FOV: " + Visuals.fov)); }
            @Override protected void applyValue() { Visuals.fov = 30 + (int) Math.round(value * 140); }
        });
        addDrawableChild(ButtonWidget.builder(Text.literal("Włącz/wyłącz HUD"), b -> Visuals.hud = !Visuals.hud)
                .dimensions(x, y + 28, 200, 20).build());
    }

    @Override
    public void close() {
        Visuals.zapisz();
        super.close();
    }
}
