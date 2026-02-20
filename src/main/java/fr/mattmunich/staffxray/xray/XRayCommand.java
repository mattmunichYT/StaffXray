package fr.mattmunich.staffxray.xray;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class XRayCommand implements CommandExecutor {

    private final OreSelectorGUI xrayGui;

    public XRayCommand(OreSelectorGUI xrayGui) {
        this.xrayGui = xrayGui;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {
        if (!(sender instanceof Player p)) return false;

        xrayGui.open(p);
        return true;
    }
}