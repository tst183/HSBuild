package example;

import net.md_5.bungee.api.plugin.Plugin;

public final class WelcomeProxy extends Plugin {
    @Override
    public void onEnable() {
        getLogger().info("WelcomeProxy " + getDescription().getVersion() + " enabled");
    }
}
