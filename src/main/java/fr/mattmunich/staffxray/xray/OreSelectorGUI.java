package fr.mattmunich.staffxray.xray;

import fr.mattmunich.staffxray.Main;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class OreSelectorGUI implements Listener {

    private final Main main;
    private final XRayOutlineManager xrayManager;
    private final Map<Player, Set<Material>> tempSelections = new HashMap<>();

    private static final int DISABLE_SLOT = 17;
    private static final int VALIDATE_SLOT = 13;

    private final Map<Integer, Material> slotToMaterial = new HashMap<>();

    public OreSelectorGUI(Main main, XRayOutlineManager xrayManager) {
        this.main = main;
        this.xrayManager = xrayManager;

        // Row 1: ores
        slotToMaterial.put(0, Material.DIAMOND_ORE);
        slotToMaterial.put(1, Material.EMERALD_ORE);
        slotToMaterial.put(2, Material.GOLD_ORE);
        slotToMaterial.put(3, Material.IRON_ORE);
        slotToMaterial.put(4, Material.COPPER_ORE);
        slotToMaterial.put(5, Material.LAPIS_ORE);
        slotToMaterial.put(6, Material.REDSTONE_ORE);
        slotToMaterial.put(7, Material.COAL_ORE);
        slotToMaterial.put(8, Material.ANCIENT_DEBRIS);
    }

    public void open(Player p) {

        String title = main.getLang().get("gui.ore_selector.title");
        Inventory inv = Bukkit.createInventory(null, 18, title);

        // Ores
        for (int i = 0; i < 9; i++) {
            Material m = slotToMaterial.get(i);
            if (m != null) {
                inv.setItem(i, new ItemStack(m));
            }
        }

        // Validate button
        ItemStack validate = new ItemStack(Material.LIME_CONCRETE);
        ItemMeta vm = validate.getItemMeta();
        Objects.requireNonNull(vm).setDisplayName(main.getLang().get("gui.ore_selector.validate"));
        validate.setItemMeta(vm);
        inv.setItem(VALIDATE_SLOT, validate);

        // Disable all button
        ItemStack barrier = new ItemStack(Material.BARRIER);
        ItemMeta bm = barrier.getItemMeta();
        Objects.requireNonNull(bm).setDisplayName(main.getLang().get("gui.ore_selector.disable_all"));
        barrier.setItemMeta(bm);
        inv.setItem(DISABLE_SLOT, barrier);

        // Fill empty slots
        for (int i = 9; i < 18; i++) {
            if (i == VALIDATE_SLOT || i == DISABLE_SLOT) continue;
            inv.setItem(i, new ItemStack(Material.GRAY_STAINED_GLASS_PANE));
        }

        // Default: all selected
        tempSelections.put(p, new HashSet<>(slotToMaterial.values()));

        p.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent ev) {

        if (!ev.getView().getTitle().equals(
                main.getLang().get("gui.ore_selector.title")))
            return;

        ev.setCancelled(true);

        Player p = (Player) ev.getWhoClicked();
        int slot = ev.getRawSlot();

        // Disable all
        if (slot == DISABLE_SLOT) {
            tempSelections.put(p, new HashSet<>());
            p.sendMessage(main.prefix +
                    main.getLang().get("messages.ore_selector.disabled_all"));
            xrayManager.toggle(p, null);
            return;
        }

        // Validate
        if (slot == VALIDATE_SLOT) {
            p.closeInventory();
            p.sendMessage(main.prefix +
                    main.getLang().get("messages.ore_selector.validated"));
            xrayManager.toggle(p, getSelection(p).stream().toList());
            return;
        }

        // Toggle ore
        Material m = slotToMaterial.get(slot);
        if (m == null) return;

        Set<Material> set = tempSelections.computeIfAbsent(p, k -> new HashSet<>());

        String oreName = main.getLang().get("ores." + m.name());

        if (set.contains(m)) {
            set.remove(m);
            p.sendMessage(main.prefix +
                    main.getLang().get(
                            "messages.ore_selector.ore_disabled",
                            "ore",
                            oreName
                    ));
        } else {
            set.add(m);
            p.sendMessage(main.prefix +
                    main.getLang().get(
                            "messages.ore_selector.ore_enabled",
                            "ore",
                            oreName
                    ));
        }
    }

    public Set<Material> getSelection(Player p) {
        return tempSelections.getOrDefault(p, new HashSet<>());
    }
}