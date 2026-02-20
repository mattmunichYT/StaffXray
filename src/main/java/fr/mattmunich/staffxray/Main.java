package fr.mattmunich.staffxray;

import fr.mattmunich.staffxray.lang.LangManager;
import fr.mattmunich.staffxray.xray.OreSelectorGUI;
import fr.mattmunich.staffxray.xray.XRayCommand;
import fr.mattmunich.staffxray.xray.XRayOutlineManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class Main extends JavaPlugin {

    public String prefix;
    private LangManager lang;

    @Override
    public void onEnable() {

        saveDefaultConfig();

        lang = new LangManager(this);

        prefix = lang.get("prefix");

        XRayOutlineManager xRayOutlineManager = new XRayOutlineManager(this);
        OreSelectorGUI oreSelectorGUI = new OreSelectorGUI(this, xRayOutlineManager);

        Objects.requireNonNull(getCommand("xray")).setExecutor(new XRayCommand(oreSelectorGUI));
        getServer().getPluginManager().registerEvents(oreSelectorGUI, this);
    }

    public LangManager getLang() {
        return lang;
    }
}