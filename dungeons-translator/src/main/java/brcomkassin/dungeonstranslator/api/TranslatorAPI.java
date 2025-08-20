package brcomkassin.dungeonstranslator.api;

import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import brcomkassin.dungeonstranslator.initializer.LangInitializer;
import brcomkassin.dungeonstranslator.lang.Lang;
import brcomkassin.dungeonstranslator.lang.LangDetector;
import brcomkassin.dungeonstranslator.lang.LangFileGenerator;
import brcomkassin.dungeonstranslator.manager.LangManager;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * API principal de tradução utilizada no plugin.
 * Permite buscar mensagens de linguagem para jogadores ou por idioma direto.
 */
@Getter
public class TranslatorAPI {

    private static final Map<String, TranslatorAPI> INSTANCES = new ConcurrentHashMap<>();

    private final TranslatorPrefix prefix;

    private TranslatorAPI(TranslatorPrefix prefix) {
        this.prefix = prefix;
    }

    /**
     * Inicializa a API de tradução para um prefixo específico.
     *
     * @param plugin           Instância principal do plugin.
     * @param translatorPrefix Prefixo identificador.
     * @return Instância da TranslatorAPI.
     */
    public static TranslatorAPI init(JavaPlugin plugin, TranslatorPrefix translatorPrefix) {
        String key = translatorPrefix.getPrefix();

        if (INSTANCES.containsKey(key)) {
            throw new IllegalStateException("TranslatorAPI já inicializada para o prefixo: " + key);
        }

        LangFileGenerator fileGenerator = new LangFileGenerator(plugin, translatorPrefix);
        LangInitializer.of(plugin).init(translatorPrefix, fileGenerator);

        TranslatorAPI api = new TranslatorAPI(translatorPrefix);
        INSTANCES.put(key, api);
        return api;
    }

    public static void reloadAll(JavaPlugin plugin) {
        if (plugin == null) {
            return;
        }
        LangManager.clearAll();
        for (TranslatorAPI api : INSTANCES.values()) {
            loadTranslations(plugin, api.getPrefix());
        }
    }

    /**
     * NOVO: Método privado que contém a lógica de carregar os ficheiros.
     * Agora pode ser chamado tanto pelo init() quanto pelo reloadAll().
     */
    private static void loadTranslations(JavaPlugin plugin, TranslatorPrefix translatorPrefix) {
        LangFileGenerator fileGenerator = new LangFileGenerator(plugin, translatorPrefix);
        LangInitializer.of(plugin).init(translatorPrefix, fileGenerator);
    }

    public static Lang getLang(Player player) {
        return LangDetector.detectLanguage(player);
    }

    /**
     * Obtém a instância da API para um determinado prefixo.
     *
     * @param translatorPrefix O prefixo do módulo.
     * @return Instância da TranslatorAPI.
     */
    public static TranslatorAPI of(TranslatorPrefix translatorPrefix) {
        TranslatorAPI api = INSTANCES.get(translatorPrefix.getPrefix());
        if (api == null) {
            throw new IllegalStateException("TranslatorAPI ainda não foi inicializada para: " + translatorPrefix.getPrefix());
        }
        return api;
    }

    /**
     * Obtém uma instância opcional da API, se já tiver sido inicializada.
     */
    public static Optional<TranslatorAPI> getIfPresent(TranslatorPrefix translatorPrefix) {
        return Optional.ofNullable(INSTANCES.get(translatorPrefix.getPrefix()));
    }

    public String getMessage(Player player, String path) {
        Lang lang = LangDetector.detectLanguage(player);
        return LangManager.getMessage(prefix.getPrefix(), lang, path);
    }

    public String getMessage(Player player, String path, Map<String, ?> placeholders) {
        Lang lang = LangDetector.detectLanguage(player);
        String rawMessage = LangManager.getMessage(prefix.getPrefix(), lang, path, placeholders);
        return replacePlaceholders(rawMessage, placeholders);
    }

    public String getMessage(Lang lang, String path, Map<String, ?> placeholders) {
        String rawMessage = LangManager.getMessage(prefix.getPrefix(), lang, path, placeholders);
        return replacePlaceholders(rawMessage, placeholders);
    }

    public String replacePlaceholders(String text, Map<String, ?> placeholders) {
        if (text == null || placeholders == null || placeholders.isEmpty()) {
            return text;
        }
        for (Map.Entry<String, ?> entry : placeholders.entrySet()) {
            String placeholder = entry.getKey();
            String value = String.valueOf(entry.getValue());
            text = text.replace(placeholder, value);
        }
        return text;
    }

    public String getMessage(Lang lang, String path) {
        return LangManager.getMessage(prefix.getPrefix(), lang, path);
    }

}
