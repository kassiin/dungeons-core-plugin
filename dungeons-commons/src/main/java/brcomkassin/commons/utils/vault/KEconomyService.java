package brcomkassin.commons.utils.vault;

import net.milkbowl.vault.economy.Economy;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import java.util.UUID;

public class KEconomyService {

    private final Economy economy;

    public KEconomyService(Economy economy) {
        this.economy = economy;
    }

    public boolean deposit(UUID playerId, double amount) {
        OfflinePlayer offline = Bukkit.getOfflinePlayer(playerId);
        return economy.depositPlayer(offline, amount).transactionSuccess();
    }

    public boolean take(UUID playerId, double amount) {
        OfflinePlayer offline = Bukkit.getOfflinePlayer(playerId);
        return economy.withdrawPlayer(offline, amount).transactionSuccess();
    }

    public double getBalance(UUID playerId) {
        return economy.getBalance(Bukkit.getOfflinePlayer(playerId));
    }
}


