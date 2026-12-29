package com.buape.nocandlecollision;

public class PaperSmoke {
    public static void main(String[] args) throws Exception {
        var err = System.err;
        ShapesTest.bootstrap();
        System.setErr(err);
        try (var stream = CandleCollisions.class.getResourceAsStream("/plugin.yml")) {
            var meta = new org.bukkit.plugin.PluginDescriptionFile(stream);
            if (!args[0].equals(meta.getAPIVersion())) throw new AssertionError("Incorrect target: " + meta.getAPIVersion());
            Class.forName(meta.getMain(), false, PaperSmoke.class.getClassLoader()).asSubclass(org.bukkit.plugin.java.JavaPlugin.class);
        }
        if (!NoCandleCollision.supports(args[0], args[1])) throw new AssertionError("Target rejected " + args[1]);
        if (args[0].equals("1.21.1") && (!NoCandleCollision.supports(args[0], "1.21.2")
                || NoCandleCollision.supports(args[0], "1.21.3"))) throw new AssertionError("Invalid 1.21.1 family");
        if (NoCandleCollision.supports(args[0], args[0].equals("26.2") ? "26.1.2" : "26.2"))
            throw new AssertionError("Accepted unrelated release");
        var patch = new CandleCollisions();
        check(false);
        if (patch.disable() != 17) throw new AssertionError("Expected 17 candle types");
        check(true);
        patch.restore();
        check(false);
    }

    private static void check(boolean empty) throws Exception {
        ShapesTest.check(empty, state -> {
            if (state.moonrise$emptyCollisionShape() != empty) throw new AssertionError("Paper cache: " + state);
        });
    }
}
