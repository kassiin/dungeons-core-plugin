package brcomkassin.dungeonWeapons.listeners;

import brcomkassin.commons.utils.KDecimalFormatUtil;
import brcomkassin.commons.utils.KMessage;
import brcomkassin.commons.utils.KMessageText;
import brcomkassin.commons.utils.KTrigUtils;
import brcomkassin.dungeonWeapons.DungeonWeaponsModule;
import brcomkassin.dungeonWeapons.ability.WeaponAbility;
import brcomkassin.dungeonWeapons.cache.PlayerAbilityInUseCache;
import brcomkassin.dungeonWeapons.context.AbilityContext;
import brcomkassin.dungeonWeapons.cooldown.CaffeineCooldownService;
import brcomkassin.dungeonWeapons.cooldown.CooldownKey;
import brcomkassin.dungeonWeapons.cooldown.CooldownService;
import brcomkassin.dungeonWeapons.event.WeaponAbilityUseEvent;
import brcomkassin.dungeonWeapons.event.WeaponUseEvent;
import brcomkassin.dungeonWeapons.manager.WeaponManager;
import brcomkassin.dungeonWeapons.weapon.Weapon;
import brcomkassin.dungeonstranslator.API.TranslatorAPI;
import brcomkassin.dungeonstranslator.prefix.TranslatorPrefix;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Tag;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

import java.time.Duration;
import java.util.Map;
import java.util.Optional;

public class WeaponListener implements Listener {

    private final WeaponManager weaponManager;
    private final CooldownService cooldownService = CaffeineCooldownService.getInstance();

    private final TranslatorAPI translator = DungeonWeaponsModule.getTranslator();
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public WeaponListener(WeaponManager weaponManager) {
        this.weaponManager = weaponManager;
    }

    @EventHandler
    public void onHit(EntityDamageByEntityEvent event) {
        Entity damager = event.getDamager();

        if (!(damager instanceof Player player)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.isEmpty()) return;

        if (!(event.getEntity() instanceof LivingEntity target)) return;

        Weapon weapon = weaponManager.getWeapon(item);
        if (weapon == null) return;

        double damage = weapon.getDamageWithMultiplier();
        weapon.onHit(player, target);
        event.setDamage(damage);
    }

    @EventHandler
    public void onItemDamage(PlayerItemDamageEvent event) {
        ItemStack item = event.getItem();
        if (!Tag.ITEMS_SWORDS.isTagged(item.getType())) return;

        Weapon weapon = weaponManager.getWeapon(item);
        if (weapon != null) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void weaponUse(WeaponUseEvent event) {
        Weapon weapon = event.getWeapon();
        Player player = event.getPlayer();
        WeaponAbility ability = weapon.getCurrentAbility();

        CooldownKey key = new CooldownKey(weapon.getId().toString(), ability.getDisplayName());
        Optional<Duration> remainingCooldown = cooldownService.getRemainingCooldown(key);

        double damage = weapon.getDamageWithMultiplier() + ability.damage();

        remainingCooldown.ifPresentOrElse(duration -> {
                    String rawCooldown = translator.getMessage(player, "ability-system.cooldown-active", Map.of(
                            "{time}", KDecimalFormatUtil.format(duration.getSeconds())
                    ));

                    KMessage.ActionBar.send(player, miniMessage.deserialize(rawCooldown));
                },
                () -> {
                    WeaponAbilityUseEvent useEvent = new WeaponAbilityUseEvent(player, event.getTarget(), weapon, event.getLocation(), ability, damage);
                    Bukkit.getPluginManager().callEvent(useEvent);
                    cooldownService.setCooldown(key, Duration.ofSeconds(ability.cooldown()));
                });
    }

    @EventHandler
    public void activeAbility(WeaponAbilityUseEvent event) {
        Player player = event.getPlayer();
        Entity target = event.getTarget();
        Weapon weapon = event.getWeapon();
        WeaponAbility ability = event.getAbility();

        double damage = weapon.getDamageWithMultiplier() + ability.damage();

        AbilityContext context = new AbilityContext(player, target, weapon, event.getLocation(), damage);
        weapon.performSkill(ability, context);
        PlayerAbilityInUseCache.add(ability.getDisplayName(), player.getName());
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (!event.getAction().isRightClick()) return;

        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.isEmpty()) return;
        Weapon weapon = weaponManager.getWeapon(item);
        if (weapon == null) return;

        WeaponAbility currentAbility = weapon.getCurrentAbility();
        if (currentAbility == null || !currentAbility.requiresRightClick()) return;

        if (event.getHand() == EquipmentSlot.OFF_HAND) return;

        // Assumo que KTrigUtils.getTargetLocation existe
        Location location = KTrigUtils.getTargetLocation(player, 200);
        WeaponUseEvent useEvent = new WeaponUseEvent(player, location, weapon);
        Bukkit.getPluginManager().callEvent(useEvent);
    }

    @EventHandler
    public void onInteractAtEntity(PlayerInteractAtEntityEvent event) {
        Player player = event.getPlayer();
        Entity target = event.getRightClicked();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (event.getHand() != EquipmentSlot.HAND) return;
        if (item.isEmpty()) return;

        Weapon weapon = weaponManager.getWeapon(item);
        if (weapon == null) return;

        WeaponAbility currentAbility = weapon.getCurrentAbility();
        if (currentAbility == null || !currentAbility.requiresRightClick() || !currentAbility.requiresTarget()) return;

        WeaponUseEvent useEvent = new WeaponUseEvent(player, target, weapon);
        Bukkit.getPluginManager().callEvent(useEvent);
    }

    @EventHandler
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) return;
        ItemStack item = player.getInventory().getItemInMainHand();
        if (item.isEmpty()) return;

        Weapon weapon = weaponManager.getWeapon(item);
        if (weapon == null) return;

        WeaponAbility currentAbility = weapon.getCurrentAbility();
        if (currentAbility == null || currentAbility.requiresRightClick()) return;

        if (PlayerAbilityInUseCache.contains(currentAbility.getDisplayName(), player.getName())) {
            impulse(player, event.getEntity());
            return;
        }

        event.setCancelled(true);
        Entity target = event.getEntity();
        WeaponUseEvent weaponUseEvent = new WeaponUseEvent(player, target, weapon);
        Bukkit.getPluginManager().callEvent(weaponUseEvent);
    }

    @EventHandler
    public void onChange(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();

        if (item.isEmpty() || !weaponManager.isWeapon(item)) return;

        event.setCancelled(true);

        Weapon weapon = weaponManager.getWeapon(item);
        if (weapon == null) return;

        weapon.cycleAbility(player);
        WeaponAbility ability = weapon.getCurrentAbility();

        if (ability == null) {
            String messageKey = "ability-system.swapped-no-ability";
            String rawMessage = translator.getMessage(player, messageKey);
            KMessage.Chat.send(player, miniMessage.deserialize(rawMessage));
            return;
        }

        String abilityKey = "ability." + ability.getId().toLowerCase();
        String abilityName = translator.getMessage(player, abilityKey);

        String abilityActiveRaw = translator.getMessage(player, "ability-system.swapped-ability-prefix", Map.of(
                "{ability}", abilityName
        ));

        KMessage.ActionBar.send(player, miniMessage.deserialize(abilityActiveRaw));
    }

    private void impulse(Player player, Entity entity) {
        Vector direction = entity.getLocation().toVector()
                .subtract(player.getLocation().toVector())
                .normalize()
                .multiply(1.5);
        direction.setY(0.2);
        entity.setVelocity(direction);
    }


}
