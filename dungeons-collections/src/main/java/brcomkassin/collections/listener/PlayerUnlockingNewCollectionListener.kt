package brcomkassin.collections.listener

import brcomkassin.collections.api.event.PlayerUnlockingNewCollectionEvent
import net.kyori.adventure.key.Key
import net.kyori.adventure.sound.Sound
import net.kyori.adventure.text.minimessage.MiniMessage
import net.kyori.adventure.title.Title
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import java.time.Duration

class PlayerUnlockingNewCollectionListener : Listener {

    private val miniMessage = MiniMessage.miniMessage()

    @EventHandler
    fun onUnlock(event: PlayerUnlockingNewCollectionEvent) {
        val player = event.player

        val times = Title.Times.times(
            Duration.ofMillis(500),
            Duration.ofMillis(3500),
            Duration.ofMillis(1000)
        )

        val sound = Sound.sound(
            Key.key("ui.toast.challenge_complete"),
            Sound.Source.MASTER,
            0.5f,
            0.5f
        )

        player.playSound(sound)

        val titleComponent = miniMessage.deserialize("<gold>Coleção Desbloqueada")
        val subtitleComponent = miniMessage.deserialize("<yellow>${event.collectionConfiguration.settings.displayName}")

        val title = Title.title(titleComponent, subtitleComponent, times)

        player.showTitle(title)
    }
}