package brcomkassin.dungeonsCore;

import brcomkassin.commons.utils.KGradient;
import brcomkassin.commons.utils.KMessageText;
import net.kyori.adventure.text.Component;

public final class PluginLogMessages {

    private static final KGradient.Palette CORE_PALETTE = KGradient.MultiColor.STELLAR;
    private static final KGradient.Palette WEAPON_PALETTE = KGradient.Custom.CYBER_GREEN;
    private static final KGradient.Palette ATTRIBUTES_PALETTE = KGradient.Custom.HYPER;
    private static final KGradient.Palette VISUAL_EFFECTS_PALETTE = KGradient.Custom.VOID_DARK;
    private static final KGradient.Palette TRANSLATOR_PALETTE = KGradient.PurplesAndMagenta.OBSIDIAN;
    private static final KGradient.Palette CLASS_PALETTE = KGradient.BluesAndCyans.ROYAL;

    /**
     * Construtor privado para impedir a instanciação da classe utilitária.
     */
    private PluginLogMessages() {
        throw new UnsupportedOperationException("Esta é uma classe utilitária e não pode ser instanciada.");
    }

    public static Component coreInitialized() {
        return KMessageText.create()
                .text("✅ [Dungeons-Core] ").color(CORE_PALETTE.start()).bold()
                .text("Inicializado com sucesso.").color(CORE_PALETTE.end())
                .build();
    }

    public static Component weaponsLoaded() {
        return KMessageText.create()
                .text("⚔️ [Dungeons-Weapon] ").color(WEAPON_PALETTE.start()).bold()
                .text("Módulo de armas carregado.").color(WEAPON_PALETTE.end())
                .build();
    }

    public static Component attributesReady() {
        return KMessageText.create()
                .text("📈 [Dungeons-Attributes] ").color(ATTRIBUTES_PALETTE.start()).bold()
                .text("Módulo de atributos pronto.").color(ATTRIBUTES_PALETTE.end())
                .build();
    }

    public static Component classesReady() {
        return KMessageText.create()
                .text("🛡️ [Dungeons-Class] ").color(CLASS_PALETTE.start()).bold()
                .text("Módulo de classes operante.").color(CLASS_PALETTE.end())
                .build();
    }

    public static Component visualEffectsOnline() {
        return KMessageText.create()
                .text("✨ [VisualEffectLib] ").color(VISUAL_EFFECTS_PALETTE.start()).bold()
                .text("Efeitos visuais online.").color(VISUAL_EFFECTS_PALETTE.end())
                .build();
    }

    public static Component translatorActive() {
        return KMessageText.create()
                .text("📘 [Translator] ").color(TRANSLATOR_PALETTE.start()).bold()
                .text("Traduções ativas.").color(TRANSLATOR_PALETTE.end())
                .build();
    }

}