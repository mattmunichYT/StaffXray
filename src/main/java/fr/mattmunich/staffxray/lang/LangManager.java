package fr.mattmunich.staffxray.lang;

import fr.mattmunich.staffxray.Main;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;

public class LangManager {

    private final Main main;
    private YamlConfiguration langConfig;

    public LangManager(Main main) {
        this.main = main;
        load();
    }

    public void load() {

        String currentLang = main.getConfig().getString("language", "en_US");

        File langFolder = new File(main.getDataFolder(), "lang");
        if (!langFolder.exists()) langFolder.mkdirs();

        File langFile = new File(langFolder, currentLang + ".yml");

        if (!langFile.exists()) {
            main.saveResource("lang/" + currentLang + ".yml", false);
        }

        langConfig = YamlConfiguration.loadConfiguration(langFile);
        main.getLogger().info("Loaded language: " + currentLang);
    }

    public String get(String path) {
        String msg = langConfig.getString(path);
        if (msg == null) {
            return "§cMissing lang key: " + path;
        }
        return msg.replace("&", "§");
    }

    public String get(String path, String key, String value) {
        return get(path).replace("%" + key + "%", value);
    }

    public YamlConfiguration getConfig() {
        return langConfig;
    }
}