package brcomkassin.dungeonsForge.forge.events;

import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonsForge.forge.Forge;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class WeaponRemovalEvent extends ForgeEvent {

    private final Player player;
    private final Forge forge;
    private final Location pointLocation;
    private final Weapon weapon;

    public WeaponRemovalEvent(Player player, Forge forge, Location pointLocation, Weapon weapon) {
        this.player = player;
        this.forge = forge;
        this.pointLocation = pointLocation;
        this.weapon = weapon;
    }

    public Player getPlayer() {
        return player;
    }

    public Forge getForge() {
        return forge;
    }

    public Location getPointLocation() {
        return pointLocation;
    }

    public Weapon getWeapon() {
        return weapon;
    }
}