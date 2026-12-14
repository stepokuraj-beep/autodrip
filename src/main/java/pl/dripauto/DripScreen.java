package pl.dripauto;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.IntConsumer;

public class DripScreen extends Screen {
    public DripScreen() { super(Text.literal("DripAuto")); }

    @Override
    protected void init() {
        int x = width / 2 - 110, y = height / 2 - 50;
        addDrawableChild(new Opt(x, y, "Po polozeniu dripstone", 1, 20, DripAuto.placeDelay, v -> DripAuto.placeDelay = v));
        addDrawableChild(new Opt(x, y + 26, "Klapa otwarta (spadanie)", 1, 20, DripAuto.openDelay, v -> DripAuto.openDelay = v));
        addDrawableChild(new Opt(x, y + 52, "Po zamknieciu klapy", 1, 20, DripAuto.closeDelay, v -> DripAuto.closeDelay = v));
        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
                .dimensions(x, y + 84, 220, 20).build());
    }

    private static class Opt extends SliderWidget {
        private final String label;
        private final int min, max;
        private final IntConsumer setter;

        Opt(int x, int y, String label, int min, int max, int cur, IntConsumer setter) {
            super(x, y, 220, 20, Text.empty(), (cur - min) / (double) (max - min));
            this.label = label; this.min = min; this.max = max; this.setter = setter;
            updateMessage();
        }

        private int val() { return min + (int) Math.round(value * (max - min)); }

        @Override protected void updateMessage() {
            setMessage(Text.literal(label + ": " + val() + " tick"));
        }

        @Override protected void applyValue() { setter.accept(val()); }
    }
}
