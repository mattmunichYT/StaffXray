package fr.mattmunich.staffxray.xray;

import fr.mattmunich.staffxray.Main;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerGameModeChangeEvent;

import java.util.ArrayList;
import java.util.List;

public class GameModeListener implements Listener {

    private final Main main;
    private final XRayManager xRayManager;
    private final OreSelectorGUI oreSelectorGUI;

    public GameModeListener(Main main, XRayManager xRayManager, OreSelectorGUI oreSelectorGUI) {
        this.main = main;
        this.xRayManager = xRayManager;
        this.oreSelectorGUI = oreSelectorGUI;
    }

    @EventHandler
    public void onChangeGameMode(PlayerGameModeChangeEvent e) {
        //Check if is enabled in config
        if(!main.getConfig().getBoolean("enableWhenSpectator")) return;

        Player p = e.getPlayer();

        //Requires 'xray' permission
        if(!p.hasPermission("xray")) return;


        if (e.getNewGameMode().equals(GameMode.SPECTATOR)) {
            if(xRayManager.isXRaying(p)) return;

            //Enable (toggle will always enable since we return beforehand if the player is already xraying)
            List<Material> selection = oreSelectorGUI.getSelection(p).stream().toList();

            //If no selections, put all the ores
            if(selection.isEmpty()) {
                oreSelectorGUI.putAllInSelection(p);
                selection = oreSelectorGUI.getSelection(p).stream().toList();
            }

            xRayManager.toggle(p, selection);
        } else if (p.getGameMode() == GameMode.SPECTATOR) { //p.getGameMode() returns the GameMode before the change
            if(!xRayManager.isXRaying(p)) return;

            //Disable (toggle will always disable: same as above but inverted)
            xRayManager.toggle(p, new ArrayList<>());
        }

    }
}
