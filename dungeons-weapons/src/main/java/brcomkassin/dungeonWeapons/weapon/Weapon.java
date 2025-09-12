package brcomkassin.dungeonWeapons.weapon;

import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KItemBuilder;
import brcomkassin.commons.utils.KPDCUtil;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.ability.utils.AvailableAbilities;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonWeapons.render.WeaponEffectRenderer;
import brcomkassin.dungeonWeapons.weapon.data.WeaponData;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import brcomkassin.dungeonWeapons.weapon.data.WeaponSerializer;
import lombok.Getter;
import lombok.Setter;
import net.kyori.adventure.text.Component;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

@Getter
@Setter
public abstract class Weapon implements WeaponEffectRenderer {

    protected Component displayName;
    protected UUID id;
    protected String genericType;
    protected Set<WeaponAbility> abilities;
    protected ItemStack weaponItem;
    protected WeaponParticleMetadata particleMetadata;
    protected WeaponAbility currentAbility;
    protected AvailableAbilities availableAbilities;
    protected JavaPlugin plugin;
    protected int customModelData;
    protected WeaponRarity rarity;
    protected double damage;
    protected int level;

    public Weapon(WeaponInfo info) {
        this.plugin = DungeonWeaponsModule.getPlugin();
        this.displayName = info.getDisplayName();
        this.genericType = info.getGeneric();
        this.particleMetadata = info.getParticleMetadata();

        this.availableAbilities = info.getAvailableAbilities() != null
                ? info.getAvailableAbilities()
                : AvailableAbilities.empty();

        this.customModelData = info.getCustomModelData();
        this.level = info.getLevel();
        this.damage = info.getDamage();
        this.rarity = info.getRarity();
        this.abilities = info.getAbilities() != null ? new LinkedHashSet<>(info.getAbilities()) : new LinkedHashSet<>();
        this.currentAbility = info.getCurrentAbility();

        this.weaponItem = KItemBuilder.of(info.getMaterial())
                .setName(displayName)
                .setCustomModelData(customModelData)
                .build();

        String uuid = KPDCUtil.getUUID(weaponItem, plugin);

        if (uuid == null) {
            this.id = UUID.randomUUID();
        } else {
            this.id = UUID.fromString(uuid);
        }

        savePDC(null, false);
    }

    public Weapon(Component displayName, String genericType, Material material,
                  WeaponParticleMetadata particleMetadata, AvailableAbilities availableAbilities,
                  WeaponRarity rarity, double damage) {
        this(WeaponInfo.builder()
                .displayName(displayName)
                .generic(genericType)
                .material(material)
                .particleMetadata(particleMetadata)
                .availableAbilities(availableAbilities)
                .abilities(availableAbilities.getAbilities())
                .currentAbility(null)
                .rarity(rarity)
                .damage(damage)
                .level(1)
                .build());
    }

    public void savePDC(Player player, boolean setInMainHand) {
        String serialize = WeaponSerializer.serialize(this);

        // KColoredLogger.info("-------------------------");
        // KColoredLogger.info("savePDC: serialize: " + serialize);
        // KColoredLogger.info("-------------------------");

        this.weaponItem = KPDCUtil.savePDC(weaponItem, DungeonWeaponsModule.getWEAPON_KEY(), serialize);
        this.weaponItem = KPDCUtil.setUUID(weaponItem, plugin, id.toString());

        ItemStack build = KItemBuilder.of(this.weaponItem)
                .setName(displayName)
                .setCustomModelData(customModelData)
                .build();

        if (player == null) return;

        if (setInMainHand) {
            player.getInventory().setItemInMainHand(build);
        } else {
            player.getInventory().addItem(build);
        }
       // player.sendMessage("ID DA WEAPON: " + id);
       // player.sendMessage("ID DA WEAPON: " + KPDCUtil.getUUID(build, plugin));
    }

    public double getBaseDamage() {
        return damage;
    }

    public double getDamageWithLevel() {
        return damage + level;
    }

    public double getDamageWithMultiplier() {
        return getDamageWithLevel() * rarity.getMultiplier();
    }


    public void updateStats(Player player, double damage, int level, WeaponRarity rarity) {
        if (damage < 0) return;
        if (level < 1) level = 1;
        if (rarity == null) rarity = WeaponRarity.COMMON;

        this.damage = damage;
        this.level = level;
        this.rarity = rarity;
        savePDC(player, true);
    }

    public void registerAbility(Player player, WeaponAbility ability) {
        this.availableAbilities.addAbility(ability);
        savePDC(player, true);
    }

    public void addAvailableAbility(WeaponAbility ability) {
        this.availableAbilities.addAbility(ability);
    }

    public boolean unlockAbilities(Player player, WeaponAbility ability) {
        if (!availableAbilities.containsAbility(ability)) return false;
        addAbility(player, ability);
        return true;
    }

    private void addAbility(Player player, WeaponAbility weaponAbility) {
        if (abilities.contains(weaponAbility)) return;
        this.abilities.add(weaponAbility);
        if (currentAbility == null) {
            this.currentAbility = weaponAbility;
        }
        savePDC(player, true);
    }

    public boolean removeAbility(Player player, WeaponAbility ability) {
        if (!abilities.contains(ability)) return false;
        this.abilities.remove(ability);
        if (currentAbility != null && currentAbility.equals(ability)) {
            this.currentAbility = abilities.stream()
                    .findFirst()
                    .orElse(null);
        }
        savePDC(player, true);
        return true;
    }

    public void removeAllAbilities() {
        this.abilities.clear();
        this.currentAbility = null;
    }

    public boolean hasAbility() {
        return !abilities.isEmpty();
    }

    public void performSkill(WeaponAbility weaponAbility, AbilityContext context) {
        if (weaponAbility == null || context == null) return;
        if (!hasAbility()) return;
        weaponAbility.execute(context);
    }

    public void cycleAbility(Player player) {
        if (!hasAbility()) return;

        List<WeaponAbility> ordered = new ArrayList<>(abilities);

        //   ordered.forEach(ability -> KColoredLogger.info("ability: " + ability.getDisplayName()));

        if (currentAbility == null || !abilities.contains(currentAbility)) {
            currentAbility = ordered.get(0);
        } else {
            int index = ordered.indexOf(currentAbility);
            int nextIndex = (index + 1) % ordered.size();
            currentAbility = ordered.get(nextIndex);
        }
        savePDC(player, true);
        //  KColoredLogger.info("currentAbility: " + currentAbility);
    }

    @Override
    public String toString() {
        return "Weapon{" +
                "id='" + id + '\'' +
                ", genericType=" + genericType +
                ", abilities=" + abilities +
                ", currentAbility=" + currentAbility +
                ", availableAbilities=" + availableAbilities +
                ", rarity=" + rarity +
                ", damage=" + damage +
                ", level=" + level +
                '}';
    }

}
