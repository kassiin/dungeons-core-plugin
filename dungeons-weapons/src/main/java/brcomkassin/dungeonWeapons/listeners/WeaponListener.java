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
import java.util.Optional;

public class WeaponListener implements Listener {

    private final WeaponManager weaponManager;
    private final CooldownService cooldownService = CaffeineCooldownService.getInstance();
    private final TranslatorPrefix prefix = DungeonWeaponsModule.getPrefix();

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

      //  if (ModelEngineAnimationCache.get(player.getUniqueId()) != null) return;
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

        Entity target = event.getTarget();
        Location location = event.getLocation();
        WeaponAbility ability = weapon.getCurrentAbility();

        CooldownKey key = new CooldownKey(weapon.getId().toString(), ability.getDisplayName());
        Optional<Duration> remainingCooldown = cooldownService.getRemainingCooldown(key);

        double damage = weapon.getDamageWithMultiplier() + ability.damage();

        remainingCooldown.ifPresentOrElse(duration -> {
                    String rawCooldown = TranslatorAPI.of(prefix).getMessage(player, "weapon-command.cooldown-active");
                    String formatted = rawCooldown.replace("%time%", KDecimalFormatUtil.format(duration.getSeconds()));
                    KMessage.ActionBar.send(player, Component.text(formatted));
                },
                () -> {
                    WeaponAbilityUseEvent useEvent = new WeaponAbilityUseEvent(player, target, weapon, location, ability, damage);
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

        // player.sendMessage("damage ability weapon" + weapon.getDamageWithMultiplier());
        // player.sendMessage("damage ability " + ability.damage());
        // player.sendMessage("damage ability total " + damage);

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

//            Bukkit.getScheduler().runTaskLater(DungeonWeaponsPlugin.getInstance(), () -> {
//                PlayerAbilityInUseCache.remove(currentAbility.getDisplayName(), player.getName());
//            }, 20 * 2);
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

            String heyMessage = TranslatorAPI.of(prefix).getMessage(player, "ability-system.hey");
            String noAbilityMessage = TranslatorAPI.of(prefix).getMessage(player, "ability-system.no-ability-active");

            Component message = KMessageText.create()
                    .text(heyMessage).color(220, 38, 38).bold()
                    .text(noAbilityMessage).color(255, 96, 96)
                    .build();

            KMessage.Chat.send(player, message);
            return;
        }

        String translated = TranslatorAPI.of(prefix).getMessage(player, "ability." + ability.getId().toLowerCase());
        String abilityName = translated == null ? ability.getDisplayName() : translated;

        String abilityActive = TranslatorAPI.of(prefix).getMessage(player, "ability-system.swapped-ability-prefix")
                .replace("%ability%", abilityName);

        Component message = KMessageText.create()
                .text(abilityActive).color(255, 165, 0)
                .build();

        KMessage.ActionBar.send(player, message);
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
