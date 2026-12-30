package com.buape.nocandlecollision;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

// Load production mixins before opening a client window or starting a world.
public class FabricSmoke implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        var err = System.err;
        try {
            var side = FabricLoader.getInstance().getEnvironmentType();
            if (!side.name().equalsIgnoreCase(System.getProperty("nocc.side")))
                throw new AssertionError("Unexpected Fabric environment: " + side);
            ShapesTest.bootstrap();
            ShapesTest.check(true, state -> {});
        } catch (Throwable failure) {
            failure.printStackTrace(err);
            System.exit(1);
        }
        System.exit(0);
    }
}
