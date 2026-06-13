package fr.mattmunich.staffxray;

import fr.mattmunich.staffxray.lang.LangManager;
import fr.mattmunich.staffxray.xray.GameModeListener;
import fr.mattmunich.staffxray.xray.OreSelectorGUI;
import fr.mattmunich.staffxray.xray.XRayCommand;
import fr.mattmunich.staffxray.xray.XRayManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class Main extends JavaPlugin {

    public String prefix;
    private LangManager lang;

    @Override
    public void onEnable() {

        loadConfigs();

        loadMessages();

        prefix = lang.get("prefix");

        XRayManager xRayManager = new XRayManager(this);
        OreSelectorGUI oreSelectorGUI = new OreSelectorGUI(this, xRayManager);

        Objects.requireNonNull(getCommand("xray")).setExecutor(new XRayCommand(oreSelectorGUI));
        getServer().getPluginManager().registerEvents(oreSelectorGUI, this);

        getServer().getPluginManager().registerEvents(new GameModeListener(this, xRayManager,oreSelectorGUI), this);

        Objects.requireNonNull(getCommand("staffxray")).setExecutor(new StaffXRayCommand(this));
    }

    public void loadConfigs() {
        log("Loading config files...");
        saveDefaultConfig();
        reloadConfig();
        saveResource("lang/en_US.yml", true);
        saveResource("lang/fr_FR.yml", true);
        log("Done loading config files!");
    }

    void loadMessages() {
        log("Loading messages...");
        lang = new LangManager(this);
        log("Done loading messages!");
    }

    public void log(String message) {
        getLogger().info(message);
    }

    public LangManager getLang() {
        return lang;
    }
}