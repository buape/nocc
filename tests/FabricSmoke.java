package com.buape.nocandlecollision;

import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

// Run with the real client class loader and mixins, but before opening a window.
public class FabricSmoke implements PreLaunchEntrypoint {
    @Override
    public void onPreLaunch() {
        var err = System.err;
        try {
            ShapesTest.bootstrap();
            ShapesTest.check(true, state -> {});
        } catch (Throwable failure) {
            failure.printStackTrace(err);
            System.exit(1);
        }
        System.exit(0);
    }
}
