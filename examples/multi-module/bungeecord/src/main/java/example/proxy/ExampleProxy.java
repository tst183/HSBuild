package example.proxy;

import example.common.Greeting;
import net.md_5.bungee.api.plugin.Plugin;

public final class ExampleProxy extends Plugin {
    @Override
    public void onEnable() {
        getLogger().info(new Greeting(getDescription().getName()).message());
    }
}
