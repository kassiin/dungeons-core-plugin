package brcomkassin.commons.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import org.bukkit.Color;
import net.kyori.adventure.text.format.TextDecoration;
import org.jetbrains.annotations.NotNull;

public final class KGradient {

    private KGradient() {
    }

    public record Palette(@NotNull Color start, @NotNull Color end) {
    }

    public static final class Reds {
        private Reds() {
        }

        public static final Palette FIRE = new Palette(Color.fromRGB(255, 80, 30), Color.fromRGB(255, 180, 50));
        public static final Palette LAVA = new Palette(Color.fromRGB(210, 40, 0), Color.fromRGB(255, 120, 20));
        public static final Palette MAGMA = new Palette(Color.fromRGB(180, 20, 0), Color.fromRGB(255, 90, 40));
        public static final Palette EMBER = new Palette(Color.fromRGB(255, 60, 0), Color.fromRGB(255, 140, 40));
        public static final Palette SCARLET = new Palette(Color.fromRGB(220, 20, 60), Color.fromRGB(255, 100, 100));
        public static final Palette CRIMSON = new Palette(Color.fromRGB(120, 0, 20), Color.fromRGB(220, 20, 60));
    }

    public static final class Pinks {
        private Pinks() {
        }

        public static final Palette BLOOM = new Palette(Color.fromRGB(240, 180, 200), Color.fromRGB(255, 220, 240));
        public static final Palette AETHER = new Palette(Color.fromRGB(180, 70, 255), Color.fromRGB(255, 150, 255)); // Tende mais para o rosa
    }

    public static final class OrangesAndBrowns {
        private OrangesAndBrowns() {
        }

        public static final Palette SUNSET = new Palette(Color.fromRGB(255, 120, 70), Color.fromRGB(255, 200, 120));
        public static final Palette AUTUMN = new Palette(Color.fromRGB(180, 80, 20), Color.fromRGB(240, 150, 40));
        public static final Palette PEACH = new Palette(Color.fromRGB(255, 229, 180), Color.fromRGB(255, 200, 160));
        public static final Palette COPPER = new Palette(Color.fromRGB(184, 115, 51), Color.fromRGB(210, 150, 100));
        public static final Palette BRONZE = new Palette(Color.fromRGB(205, 127, 50), Color.fromRGB(220, 150, 80));
        public static final Palette EARTH = new Palette(Color.fromRGB(100, 80, 50), Color.fromRGB(160, 130, 90));
    }

    public static final class YellowsAndGolds {
        private YellowsAndGolds() {
        }

        public static final Palette GOLD = new Palette(Color.fromRGB(247, 215, 29), Color.fromRGB(222, 189, 0));
        public static final Palette CREAM = new Palette(Color.fromRGB(255, 240, 200), Color.fromRGB(255, 220, 180));
    }

    public static final class Greens {
        private Greens() {
        }

        public static final Palette FOREST = new Palette(Color.fromRGB(30, 100, 40), Color.fromRGB(90, 180, 80));
        public static final Palette JUNGLE = new Palette(Color.fromRGB(20, 150, 100), Color.fromRGB(80, 220, 160));
        public static final Palette SWAMP = new Palette(Color.fromRGB(30, 60, 30), Color.fromRGB(90, 120, 60));
        public static final Palette MINT = new Palette(Color.fromRGB(80, 255, 180), Color.fromRGB(150, 255, 220));
        public static final Palette NEON = new Palette(Color.fromRGB(57, 255, 20), Color.fromRGB(150, 255, 150));
        public static final Palette DIGITAL = new Palette(Color.fromRGB(50, 255, 100), Color.fromRGB(150, 255, 200));
    }

    public static final class BluesAndCyans {
        private BluesAndCyans() {
        }

        public static final Palette OCEAN = new Palette(Color.fromRGB(20, 90, 200), Color.fromRGB(100, 180, 255));
        public static final Palette DEEP_SEA = new Palette(Color.fromRGB(0, 40, 80), Color.fromRGB(0, 100, 160));
        public static final Palette ICE = new Palette(Color.fromRGB(180, 220, 255), Color.fromRGB(230, 245, 255));
        public static final Palette GLACIER = new Palette(Color.fromRGB(160, 220, 255), Color.fromRGB(200, 255, 255));
        public static final Palette ROYAL = new Palette(Color.fromRGB(40, 60, 200), Color.fromRGB(100, 80, 230));
        public static final Palette SKY = new Palette(Color.fromRGB(135, 206, 235), Color.fromRGB(170, 220, 240));
        public static final Palette CRYSTAL = new Palette(Color.fromRGB(200, 240, 255), Color.fromRGB(150, 200, 255));
    }

    public static final class PurplesAndMagenta {
        private PurplesAndMagenta() {
        }

        public static final Palette TWILIGHT = new Palette(Color.fromRGB(60, 40, 180), Color.fromRGB(120, 90, 220));
        public static final Palette VOID = new Palette(Color.fromRGB(10, 0, 20), Color.fromRGB(60, 20, 100));
        public static final Palette ELDRITCH = new Palette(Color.fromRGB(100, 0, 100), Color.fromRGB(30, 0, 50));
        public static final Palette LILAC = new Palette(Color.fromRGB(200, 180, 255), Color.fromRGB(240, 210, 255));
        public static final Palette OBSIDIAN = new Palette(Color.fromRGB(20, 10, 30), Color.fromRGB(60, 30, 90));
    }

    public static final class Custom {
        private Custom() {
        }

        public static final Palette HYPER = new Palette(Color.fromRGB(0, 220, 255), Color.fromRGB(255, 80, 220));
        public static final Palette VOID_DARK = new Palette(Color.fromRGB(30, 0, 80), Color.fromRGB(100, 0, 160));
        public static final Palette CYBER_GREEN = new Palette(Color.fromRGB(0, 255, 140), Color.fromRGB(0, 200, 255));
    }

    public static final class MultiColor {
        private MultiColor() {
        }

        public static final Palette AURORA = new Palette(Color.fromRGB(50, 200, 120), Color.fromRGB(120, 90, 220));
        public static final Palette STELLAR = new Palette(Color.fromRGB(60, 120, 255), Color.fromRGB(255, 200, 255));
        public static final Palette HYPER = new Palette(Color.fromRGB(0, 220, 255), Color.fromRGB(255, 80, 220));
        public static final Palette CYBER = new Palette(Color.fromRGB(0, 255, 255), Color.fromRGB(255, 0, 255));
        public static final Palette CANDY = new Palette(Color.fromRGB(255, 200, 220), Color.fromRGB(200, 220, 255));
    }

    public static final class MonochromeAndMetallic {
        private MonochromeAndMetallic() {
        }

        public static final Palette GRAYSCALE = new Palette(Color.fromRGB(80, 80, 80), Color.fromRGB(180, 180, 180));
        public static final Palette ASH = new Palette(Color.fromRGB(120, 120, 120), Color.fromRGB(200, 200, 200));
        public static final Palette SILVER = new Palette(Color.fromRGB(192, 192, 192), Color.fromRGB(220, 220, 220));
        public static final Palette STEEL = new Palette(Color.fromRGB(100, 100, 110), Color.fromRGB(160, 160, 170));
    }

    public static Component apply(@NotNull Component component, @NotNull Palette palette, boolean bold) {
        String text = componentToPlainText(component);
        return apply(text, palette, bold);
    }

    public static Component apply(@NotNull String text, @NotNull Color start, @NotNull Color end, boolean bold) {
        Palette palette = new Palette(start, end);
        return apply(text, palette, bold);
    }

    public static Component apply(@NotNull String text, @NotNull Palette palette, boolean bold) {
        if (text.isEmpty()) return Component.empty();
        KMessageText messageText = KMessageText.create();
        int length = text.length();

        for (int i = 0; i < length; i++) {
            float ratio = (length == 1) ? 0 : (float) i / (float) (length - 1);
            int r = (int) (palette.start().getRed() * (1 - ratio) + palette.end().getRed() * ratio);
            int g = (int) (palette.start().getGreen() * (1 - ratio) + palette.end().getGreen() * ratio);
            int b = (int) (palette.start().getBlue() * (1 - ratio) + palette.end().getBlue() * ratio);

            messageText.text(String.valueOf(text.charAt(i))).color(r, g, b);
            if (bold) messageText.bold();
        }
        return messageText.build().decoration(TextDecoration.ITALIC, false);
    }

    private static String componentToPlainText(@NotNull Component component) {
        StringBuilder sb = new StringBuilder();
        if (component instanceof TextComponent) {
            sb.append(((TextComponent) component).content());
        }
        for (Component child : component.children()) {
            sb.append(componentToPlainText(child));
        }
        return sb.toString();
    }
}

