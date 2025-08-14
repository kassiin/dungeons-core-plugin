package brcomkassin.dungeonWeapons.cooldown;

import brcomkassin.commons.utils.KCooldownManagerUtils;

import java.time.Duration;
import java.util.Optional;

public interface CooldownService {
    /**
     * Aplica um cooldown a uma chave específica.
     * @param key A chave única do cooldown (arma+habilidade).
     * @param duration A duração do cooldown.
     */
    void setCooldown(CooldownKey key, Duration duration);

    /**
     * Verifica se uma chave específica está em cooldown.
     * @param key A chave a ser verificada.
     * @return true se estiver em cooldown, false caso contrário.
     */
    boolean isOnCooldown(CooldownKey key);

    /**
     * Obtém o tempo restante do cooldown.
     * @param key A chave a ser verificada.
     * @return Um Optional contendo a duração restante, ou vazio se não estiver em cooldown.
     */
    Optional<Duration> getRemainingCooldown(CooldownKey key);
}