package example;

import org.bukkit.plugin.java.JavaPlugin;

public final class Welcome extends JavaPlugin {
    @Override
    public void onEnable() {
        getLogger().info("Welcome " + getPluginMeta().getVersion() + " enabled");
    }
}
