package brcomkassin.dungeonsClass;

import brcomkassin.dungeonsClass.data.model.MemberClass;
import brcomkassin.dungeonsClass.data.service.DungeonClassService;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.Optional;

public class DungeonClassExpansion extends PlaceholderExpansion {

    private final DungeonClassService dungeonClassService;

    /**
     * Construtor que recebe o serviço para aceder aos dados das classes dos jogadores.
     *
     * @param dungeonClassService A instância do seu MemberClassService.
     */
    public DungeonClassExpansion(DungeonClassService dungeonClassService) {
        this.dungeonClassService = dungeonClassService;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "dungeonsclass";
    }

    @Override
    public @NotNull String getAuthor() {
        return "Kassin";
    }

    @Override
    public @NotNull String getVersion() {
        return "1.0.0";
    }

    /**
     * Define que os placeholders devem ser persistidos, se aplicável.
     * Útil para quando os jogadores estão offline.
     */
    @Override
    public boolean persist() {
        return true;
    }

    /**
     * O coração da expansão. É aqui que a magia acontece.
     * O PlaceholderAPI chama este método quando encontra um dos seus placeholders.
     */
    @Override
    public @Nullable String onPlaceholderRequest(Player player, @NotNull String identifier) {
        if (player == null) {
            return "";
        }

        Optional<MemberClass> memberClassOptional = dungeonClassService.getMemberClass(player.getUniqueId());

        if (memberClassOptional.isEmpty()) {
            return "Nenhuma";
        }

        MemberClass memberClass = memberClassOptional.get();

        return switch (identifier.toLowerCase()) {
            case "name" -> memberClass.getDungeonClass().getName();
            case "points" -> String.valueOf(memberClass.getAttributePoints());
            default -> null;
        };
    }
}
