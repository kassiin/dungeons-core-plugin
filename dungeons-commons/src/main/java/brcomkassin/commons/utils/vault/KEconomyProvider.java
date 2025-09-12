package brcomkassin.commons.utils.vault;


import lombok.Getter;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class KEconomyProvider {

    private final KEconomyService economyService;

    public KEconomyProvider(JavaPlugin plugin) {
        Economy economy = setupEconomy(plugin);
        this.economyService = new KEconomyService(economy);
    }

    private Economy setupEconomy(JavaPlugin plugin) {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null)
            throw new IllegalStateException("Vault não encontrado!");

        RegisteredServiceProvider<Economy> rsp =
                plugin.getServer().getServicesManager().getRegistration(Economy.class);

        if (rsp == null)
            throw new IllegalStateException("Nenhum plugin de economia compatível encontrado!");

        return rsp.getProvider();
    }

}

