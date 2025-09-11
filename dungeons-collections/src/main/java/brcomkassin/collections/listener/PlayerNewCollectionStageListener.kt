package brcomkassin.collections.listener

import brcomkassin.collections.api.event.PlayerNewCollectionStageEvent
import brcomkassin.collections.util.RomanNumberUtil
import net.kyori.adventure.key.Key
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.title.Title
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import java.time.Duration

class PlayerNewCollectionStageListener : Listener {
    private val miniMessage = MiniMessage.miniMessage()

    @EventHandler
    fun onNewStage(event: PlayerNewCollectionStageEvent) {
        val player = event.player
        player.sendMessage("a")

        val sound = Sound.sound(
            Key.key("entity.player.levelup"),
            Sound.Source.PLAYER,
            1.0f,
            1.0f
        )
        player.playSound(sound)

        val romanStage: String? = RomanNumberUtil.toRoman(event.collection.stage)

        val title = miniMessage.deserialize("<green>Nível de Coleção Aumentou!")
        val subtitle = miniMessage.deserialize("<gray>A sua coleção de <yellow>${event.collection.collectionConfiguration.settings.displayName}</yellow> alcançou o nível <yellow>${romanStage}</yellow>")

        val times = Title.Times.times(
            Duration.ofMillis(500),
            Duration.ofMillis(4000),
            Duration.ofMillis(1000)
        )

        player.showTitle(
            Title.title(title, subtitle, times))
    }
}