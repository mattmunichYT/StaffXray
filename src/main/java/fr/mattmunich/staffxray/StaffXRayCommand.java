package fr.mattmunich.staffxray;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class StaffXRayCommand implements CommandExecutor {

    private final Main main;

    public StaffXRayCommand(Main main) {
        this.main = main;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender s, @NotNull Command cmd, @NotNull String l, @NotNull String[] args) {

        if(args.length == 0) return false;
        if(args[0].equalsIgnoreCase("info")) {
            String version = Objects.requireNonNull(Bukkit.getPluginManager().getPlugin("StaffXRay")).getDescription().getVersion();
            s.sendMessage(
                    main.prefix  + version + """
                    
                    §bDeveloped by §3mattmunich
                    §bDownload: §3https://modrinth.com/plugin/staffxray
                    """);
        } else if(args[0].equalsIgnoreCase("help")) {
            if(s.hasPermission("xray")) {
                s.sendMessage(main.prefix + "§bUse §3/xray §bto enable xray!");
            } else {
                s.sendMessage(main.prefix + "§cYou don't have the permission to use this plugin.");
            }
        } else if(args[0].equalsIgnoreCase("reload")) {
            if(!s.hasPermission("xray.config")) {
                s.sendMessage(main.prefix + "§cYou don't have the permission to reload this plugin's config.");
                return true;
            }
            s.sendMessage(main.prefix + "§3§oReloading...");
            Bukkit.getScheduler().runTask(main, () -> {
                main.loadConfigs();
                main.loadMessages();
                s.sendMessage(main.prefix + "§bDone reloading!");
            });
        }
        return true;
    }
}
