package brcomkassin.dungeonWeapons.weapon.item;

import brcomkassin.commons.utils.Config;
import brcomkassin.commons.utils.KColoredLogger;
import brcomkassin.commons.utils.KGradient;
import brcomkassin.dungeonWeapons.registry.WeaponRegistry;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonWeapons.weapon.WeaponInfo;
import brcomkassin.dungeonWeapons.weapon.WeaponRarity;
import brcomkassin.dungeonWeapons.weapon.data.WeaponParticleMetadata;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;

import java.util.Set;

public class WeaponLoader {

    private final Config fileConfiguration;

    public WeaponLoader(Config fileConfiguration) {
        this.fileConfiguration = fileConfiguration;
    }

    public void loadWeapons() {
        fileConfiguration.reloadDefaultConfig();
        WeaponRegistry.clear();
        Set<String> weaponKeys = fileConfiguration.getKeys(false);

        if (weaponKeys.isEmpty()) {
            KColoredLogger.info("Nenhuma arma encontrada no arquivo de configuração.");
            return;
        }

        for (String genericId : weaponKeys) {
            ConfigurationSection weaponSection = fileConfiguration.getConfigurationSection(genericId);

            if (weaponSection == null) {
                KColoredLogger.error("A seção '" + genericId + "' não é um mapa válido.");
                continue;
            }

            try {
                WeaponInfo weaponInfo = createWeaponInfoFromSection(weaponSection);

                Weapon weapon = new GenericWeapon(weaponInfo);

                WeaponRegistry.register(weaponInfo.getGeneric(), weapon);
                KColoredLogger.info("Arma carregada com sucesso: " + weaponInfo.getGeneric());

            } catch (Exception e) {
                KColoredLogger.error("Falha ao carregar a arma '" + genericId + "': " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private WeaponInfo createWeaponInfoFromSection(ConfigurationSection section) {
        String displayNameStr = section.getString("displayName", "UNKNOWN");
        boolean bold = section.getBoolean("bold", false);
        String generic = section.getString("generic", "UNKNOWN");
        Material material = Material.valueOf(section.getString("material"));
        int customModelData = section.getInt("customModelData", 0);
        double damage = section.getDouble("damage", 0.0);
        WeaponRarity rarity = WeaponRarity.valueOf(section.getString("rarity"));

        Component displayNameComponent = Component.text(displayNameStr);

        ConfigurationSection gradientSection = section.getConfigurationSection("displayNameGradient");

        if (gradientSection != null && gradientSection.getBoolean("enabled", false)) {

            Color startColor = null;
            Color endColor = null;

            String startHex = gradientSection.getString("startHex");
            String endHex = gradientSection.getString("endHex");

            if (startHex != null && endHex != null) {
                startColor = hexToColor(startHex);
                endColor = hexToColor(endHex);
            }

            if (startColor == null || endColor == null) {
                ConfigurationSection startSection = gradientSection.getConfigurationSection("start");
                ConfigurationSection endSection = gradientSection.getConfigurationSection("end");

                if (startSection != null && endSection != null
                        && startSection.contains("r") && endSection.contains("r")) { // Verifica a existência da chave 'r'
                    startColor = Color.fromRGB(startSection.getInt("r"), startSection.getInt("g"), startSection.getInt("b"));
                    endColor = Color.fromRGB(endSection.getInt("r"), endSection.getInt("g"), endSection.getInt("b"));
                }
            }

            if (startColor != null && endColor != null) {
                displayNameComponent = KGradient.apply(displayNameStr, startColor, endColor, bold);
            }

        } else if (bold) {
            displayNameComponent = displayNameComponent.decorate(TextDecoration.BOLD);
        }

        brcomkassin.dungeonWeapons.weapon.item.HitEffectInfo hitEffect = null;
        ConfigurationSection hitEffectSection = section.getConfigurationSection("hitEffect");
        if (hitEffectSection != null) {
            hitEffect = HitEffectInfo.builder()
                    .modelId(hitEffectSection.getString("modelId"))
                    .animationId(hitEffectSection.getString("animationId"))
                    .removeAfterTicks(hitEffectSection.getInt("removeAfterTicks", 0))
                    .speed(hitEffectSection.getDouble("speed", 0.0))
                    .scale(hitEffectSection.getDouble("scale", 0.0))
                    .build();
        }

        WeaponParticleMetadata particleMetadata = null;
        ConfigurationSection particleSection = section.getConfigurationSection("particleMetadata");
        if (particleSection != null) {
            ConfigurationSection colorSection = particleSection.getConfigurationSection("color");
            WeaponParticleMetadata.Builder builder = WeaponParticleMetadata.Builder.of();
            if (colorSection != null) {
                builder.color(colorSection.getInt("r"), colorSection.getInt("g"), colorSection.getInt("b"));
            }
            if (particleSection.contains("size")) {
                builder.size(particleSection.getInt("size"));
            }
            particleMetadata = builder.build();
        }

        return WeaponInfo.builder()
                .displayName(displayNameComponent)
                .generic(generic)
                .material(material)
                .customModelData(customModelData)
                .damage(damage)
                .rarity(rarity)
                .hitEffect(hitEffect)
                .particleMetadata(particleMetadata)
                .build();
    }

    private Color hexToColor(String hex) {
        if (hex != null && hex.startsWith("#") && hex.length() == 7) {
            try {
                TextColor textColor = TextColor.fromHexString(hex);
                return Color.fromRGB(textColor.value());
            } catch (IllegalArgumentException e) {
                System.err.println("Cor Hexadecimal inválida: " + hex);
            }
        }
        return null;
    }


}