package brcomkassin.dungeonsEventListening.region;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketContainer;
import org.bukkit.entity.Player;

public class WeatherPacketSender {

    public static void sendRain(Player player) {
        PacketContainer rainPacket = new PacketContainer(PacketType.Play.Server.GAME_STATE_CHANGE);
        rainPacket.getGameStateIDs().write(0, 1);
        rainPacket.getFloat().write(0, 0.0F);

        sendPacket(player, rainPacket);

        PacketContainer rainLevel = new PacketContainer(PacketType.Play.Server.GAME_STATE_CHANGE);

        rainLevel.getGameStateIDs().write(0, 7); // 7 = Rain level change
        rainLevel.getFloat().write(0, 1.0F);     // 1.0 = chuva máxima

        sendPacket(player, rainLevel);
    }

    public static void sendThunder(Player player) {
        PacketContainer thunderLevel = new PacketContainer(PacketType.Play.Server.GAME_STATE_CHANGE);
        thunderLevel.getGameStateIDs().write(0, 8);
        thunderLevel.getFloat().write(0, 1.0F);

        sendPacket(player, thunderLevel);
    }

    private static void sendPacket(Player player, PacketContainer packet) {
        ProtocolLibrary.getProtocolManager().sendServerPacket(player, packet);
    }

    public static void stopRain(Player player) {
        PacketContainer stopRain = new PacketContainer(PacketType.Play.Server.GAME_STATE_CHANGE);
        stopRain.getGameStateIDs().write(0, 2); // 2 = End raining
        stopRain.getFloat().write(0, 0.0F);

        sendPacket(player, stopRain);

        PacketContainer rainLevel = new PacketContainer(PacketType.Play.Server.GAME_STATE_CHANGE);
        rainLevel.getGameStateIDs().write(0, 7);
        rainLevel.getFloat().write(0, 0.0F);

        sendPacket(player, rainLevel);
    }

    public static void setTime(Player player, long time) {
        PacketContainer timePacket = new PacketContainer(PacketType.Play.Server.UPDATE_TIME);

        timePacket.getLongs().write(0, player.getWorld().getFullTime());
        timePacket.getLongs().write(1, time);

        sendPacket(player, timePacket);
    }

    public static void setNight(Player player) {
        setTime(player, 14000L);
    }

    public static void setDay(Player player) {
        setTime(player, 0L);
    }

}
