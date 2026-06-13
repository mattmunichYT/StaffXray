package fr.mattmunich.staffxray.xray;

import fr.mattmunich.staffxray.Main;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.entity.*;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.Transformation;

import java.util.*;
import java.util.logging.Level;

public class XRayManager {

    private final Main main;

    private final Map<UUID, List<Material>> enabled = new HashMap<>();
    private final Map<Player, List<BlockDisplay>> activeMarkers = new HashMap<>();
    private final Map<Player, BukkitTask> xrayTask = new  HashMap<>();

    public XRayManager(Main main) {
        this.main = main;
    }

    public boolean isXRaying(Player player) {
        return enabled.containsKey(player.getUniqueId());
    }

    public void toggle(Player player, List<Material> ores) {

        if (ores == null || ores.isEmpty()) {
            disable(player);
            player.sendMessage(main.prefix + main.getLang().get("messages.xray.disabled"));
            return;
        }

        ores = addDeepslateVariants(ores);

        if (enabled.containsKey(player.getUniqueId()) || activeMarkers.containsKey(player)) {
            disable(player);
            enable(player, ores);
            player.sendMessage(main.prefix + main.getLang().get("messages.xray.updated"));
            return;
        }

        enable(player, ores);
        player.sendMessage(main.prefix + main.getLang().get("messages.xray.enabled"));
    }

    private void enable(Player player, List<Material> ores) {
        if(enabled.containsKey(player.getUniqueId())) return;

        enabled.put(player.getUniqueId(), ores);

        List<BlockDisplay> markers = new ArrayList<>();
        activeMarkers.put(player, markers);

        long delay = 40;
        //Will be set to the config value, but if it doesn't work will just stay set ot 25.
        try {
            delay = main.getConfig().getLong("delay");
        } catch (Exception e) {
            main.getLogger().log(Level.WARNING, "Couldn't get X-Ray task delay in config, using default 40 ticks.", e);
        }
        if(delay <= 0) delay = 40; //Use default 40 if <= 0


        int radius = 25;
        //Will be set to the config value, but if it doesn't work will just stay set ot 25.
        try {
            radius = main.getConfig().getInt("radius");
        } catch (Exception e) {
            main.getLogger().log(Level.WARNING, "Couldn't get X-Ray radius in config, using default 25 blocks.", e);
        }
        if(radius <= 0) radius = 25; //Use default 25 if <= 0

        int finalRadius = radius;
        Bukkit.getScheduler().runTaskTimer(
                main,
                task -> {

                    if(!xrayTask.containsKey(player)) xrayTask.put(player, task);

                    // Clear old markers
                    markers.forEach(Entity::remove);
                    markers.clear();

                    // Stop task if disabled
                    if (!enabled.containsKey(player.getUniqueId())) {
                        task.cancel();
                        return;
                    }

                    //Clear ores on logout
                    if(!player.isOnline()) {
                        disable(player);
                        task.cancel();
                        return;
                    }

                    Location center = player.getLocation();

                    for (int x = -finalRadius; x <= finalRadius; x++) {
                        for (int y = -finalRadius; y <= finalRadius; y++) {
                            for (int z = -finalRadius; z <= finalRadius; z++) {

                                Location loc = center.clone().add(x, y, z);
                                Material type = loc.getBlock().getType();

                                if (!enabled.get(player.getUniqueId()).contains(type)) continue;

                                Block block = loc.getBlock();
                                Location spawnLoc = block.getLocation();

                                spawnLoc.setYaw(0F);
                                spawnLoc.setPitch(0F);

                                BlockDisplay blockDisplay = (BlockDisplay) player.getWorld().spawnEntity(spawnLoc, EntityType.BLOCK_DISPLAY);

                                blockDisplay.setBlock(block.getBlockData());

                                blockDisplay.setGlowing(true);
                                blockDisplay.setGlowColorOverride(getGlowColorFor(type));
                                blockDisplay.setBillboard(Display.Billboard.FIXED);

                                blockDisplay.setGravity(false);
                                blockDisplay.setInvulnerable(true);

                                Transformation t = blockDisplay.getTransformation();
                                t.getScale().set(1.01F, 1.01F, 1.01F);
                                blockDisplay.setTransformation(t);

                                // Only visible to that player
                                player.showEntity(main, blockDisplay);

                                markers.add(blockDisplay);

                                // Hide from others
                                for (Player all : Bukkit.getOnlinePlayers()) {
                                    if (!all.equals(player)) {
                                        all.hideEntity(main, blockDisplay);
                                    }
                                }
                            }
                        }
                    }
                },
                //runs every 2 seconds
                0L, delay
        );
    }

    private void disable(Player player) {
        enabled.remove(player.getUniqueId());

        //Cancel task to prevent multiple xray tasks for one player
        if(xrayTask.containsKey(player) && xrayTask.get(player) != null) {
            xrayTask.get(player).cancel();
            xrayTask.remove(player);
        }

        if (activeMarkers.containsKey(player)) {
            activeMarkers.get(player).forEach(Entity::remove);
            activeMarkers.remove(player);
        }
    }

    private Color getGlowColorFor(Material type) {
        return switch (type) {

            case DIAMOND_ORE, DEEPSLATE_DIAMOND_ORE ->
                    Color.fromRGB(0, 255, 255);

            case EMERALD_ORE, DEEPSLATE_EMERALD_ORE ->
                    Color.fromRGB(0, 255, 0);

            case GOLD_ORE, DEEPSLATE_GOLD_ORE ->
                    Color.fromRGB(255, 215, 0);

            case IRON_ORE, DEEPSLATE_IRON_ORE ->
                    Color.fromRGB(130, 130, 130);

            case ANCIENT_DEBRIS ->
                    Color.fromRGB(255, 60, 60);

            case LAPIS_ORE, DEEPSLATE_LAPIS_ORE ->
                    Color.fromRGB(60, 100, 255);

            case REDSTONE_ORE, DEEPSLATE_REDSTONE_ORE ->
                    Color.fromRGB(255, 0, 0);

            case COAL_ORE, DEEPSLATE_COAL_ORE ->
                    Color.fromRGB(0, 0, 0);

            case COPPER_ORE, DEEPSLATE_COPPER_ORE ->
                    Color.fromRGB(255, 140, 60);

            default -> Color.WHITE;
        };
    }

    private List<Material> addDeepslateVariants(Collection<Material> ores) {

        List<Material> result = new ArrayList<>(ores);

        for (Material m : ores) {
            switch (m) {
                case DIAMOND_ORE -> result.add(Material.DEEPSLATE_DIAMOND_ORE);
                case EMERALD_ORE -> result.add(Material.DEEPSLATE_EMERALD_ORE);
                case GOLD_ORE -> result.add(Material.DEEPSLATE_GOLD_ORE);
                case IRON_ORE -> result.add(Material.DEEPSLATE_IRON_ORE);
                case COPPER_ORE -> {
                    result.add(Material.DEEPSLATE_COPPER_ORE);
                    result.add(Material.COPPER_BLOCK); //For trial chambers
                }
                case LAPIS_ORE -> result.add(Material.DEEPSLATE_LAPIS_ORE);
                case REDSTONE_ORE -> result.add(Material.DEEPSLATE_REDSTONE_ORE);
                case COAL_ORE -> result.add(Material.DEEPSLATE_COAL_ORE);
            }
        }

        return result;
    }
}