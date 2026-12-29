package com.buape.nocandlecollision;

import org.bukkit.plugin.java.JavaPlugin;
import java.util.logging.Level;

public final class NoCandleCollision extends JavaPlugin {
    private CandleCollisions collisions;

    static boolean supports(String target, String actual) {
        return actual.equals(target)
                || ("1.21.1".equals(target) && "1.21.2".equals(actual))
                || ("26.1".equals(target) && actual.matches("26[.]1[.][0-9]+"));
    }

    @Override
    public void onEnable() {
        String target = getPluginMeta().getAPIVersion();
        String actual = getServer().getMinecraftVersion();
        if (!supports(target, actual)) {
            throw new IllegalStateException("This plugin targets Minecraft " + target + ", not " + actual);
        }
        try {
            collisions = new CandleCollisions();
            getLogger().info("Disabled collision for " + collisions.disable() + " candle types.");
        } catch (ReflectiveOperationException | RuntimeException failure) {
            onDisable();
            throw new IllegalStateException("Cannot apply candle collision changes on this Paper build", failure);
        }
    }

    @Override
    public void onDisable() {
        if (collisions == null) return;
        try {
            collisions.restore();
        } catch (ReflectiveOperationException | RuntimeException failure) {
            getLogger().log(Level.SEVERE, "Could not restore candle collisions; restart the server", failure);
        }
    }
}
