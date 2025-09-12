package brcomkassin.dungeonsVisualEffectsLib.info;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public final class AnimationInfo {

    /**
     * O identificador único do modelo a ser utilizado, conforme definido nos arquivos do ModelEngine.
     * Exemplo: "my_awesome_dragon"
     */
    private final String modelId;

    /**
     * O nome da animação específica a ser tocada para o modelo selecionado.
     * Exemplo: "fly_loop"
     */
    private final String animationId;

    /**
     * O tempo, em segundos, para a transição de entrada (fade-in) da animação.
     * Controla a suavidade com que a animação começa.
     */
    @Builder.Default
    private final double lerpIn = 0;

    /**
     * O tempo, em segundos, para a transição de saída (fade-out) da animação.
     * Controla a suavidade com que a animação termina.
     */
    @Builder.Default
    private final double lerpOut = 0;

    /**
     * O multiplicador de velocidade da animação.
     * 1.0 é a velocidade normal.
     * 0.5 é metade da velocidade.
     * 2.0 é o dobro da velocidade.
     */
    @Builder.Default
    private final double speed = 1.0;

    /**
     * Define se a animação deve ser repetida continuamente (looping).
     * 'true' para animações em loop (ex: andar, voar).
     * 'false' para animações de uma só vez (ex: ataque, morte).
     */
    @Builder.Default
    private final boolean looping = false;

    @Builder.Default
    private final long removeAfterTicks = 0;

    @Builder.Default
    private final double scale = 1;

    @Builder.Default
    private float yawOffset = 0f;

    @Override
    public String toString() {
        return "AnimationInfo{" + "modelId='" + modelId +
                '\'' + ", animationId='" + animationId +
                '\'' + ", lerpIn=" + lerpIn +
                ", lerpOut=" + lerpOut +
                ", speed=" + speed +
                ", looping=" + looping +
                ", removeAfterTicks=" + removeAfterTicks +
                ", scale=" + scale +
                ", yawOffset=" + yawOffset + '}';
    }

}
