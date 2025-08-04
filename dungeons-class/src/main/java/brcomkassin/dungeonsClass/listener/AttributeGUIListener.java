package brcomkassin.dungeonsClass.listener;

import brcomkassin.dungeonsClass.internal.DungeonClassProvider;
import org.bukkit.event.Listener;

public class AttributeGUIListener implements Listener {

    int[] multipliers = {1, 5, 10};

    public AttributeGUIListener(DungeonClassProvider provider) {

    }
//
//    @EventHandler
//    public void onClick(InventoryClickEvent event) {
//        Player player = (Player) event.getWhoClicked();
//        ItemStack clicked = event.getCurrentItem();
//
//        if (clicked == null || clicked.getType() == Material.AIR) return;
//
//        String title = event.getView().getTitle();
//
//        if (title.equals(AttributeGUI.Names.INITIAL_INVENTORY)) {
//            event.setCancelled(true);
//            if (gui.isMultiplierButton(clicked)) {
//                gui.addMultiplier(player.getUniqueId(), getCurrentMultiplier(gui.getMultiplier(player.getUniqueId())));
//                gui.recreateInventory(player);
//                return;
//            }
//
//            if (!gui.isAttributeItem(clicked)) return;
//            boolean upgradeAttribute = gui.upgradeAttribute(player, clicked, gui.getMultiplier(player.getUniqueId()));
//            if (upgradeAttribute) {
//                Message.Chat.send(player, "&aAtributo atualizado com sucesso!");
//            } else {
//                Message.Chat.send(player, "&cVocê Não possui pontos suficientes!");
//                player.closeInventory();
//            }
//        }
//    }

    private int getCurrentMultiplier(int i) {
        return switch (i) {
            case 1 -> 5;
            case 5 -> 10;
            default -> 1;
        };
    }

}