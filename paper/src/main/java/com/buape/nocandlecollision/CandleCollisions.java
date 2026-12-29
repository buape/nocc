package com.buape.nocandlecollision;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

// Bukkit exposes shapes for reading only. Paper uses Mojang names at runtime.
final class CandleCollisions {
    private final List<Object> changed = new ArrayList<>();
    private final Field collision;
    private final Method definition;
    private final Method states;
    private final Method initCache;

    CandleCollisions() throws ReflectiveOperationException {
        String blocks = "net.minecraft.world.level.block.";
        collision = Class.forName(blocks + "state.BlockBehaviour").getDeclaredField("hasCollision");
        collision.setAccessible(true);
        definition = Class.forName(blocks + "Block").getMethod("getStateDefinition");
        states = Class.forName(blocks + "state.StateDefinition").getMethod("getPossibleStates");
        initCache = Class.forName(blocks + "state.BlockBehaviour$BlockStateBase").getMethod("initCache");
    }

    int disable() throws ReflectiveOperationException {
        Class<?> candle = Class.forName("net.minecraft.world.level.block.CandleBlock");
        var registry = Class.forName("net.minecraft.core.registries.BuiltInRegistries").getField("BLOCK");
        for (Object block : (Iterable<?>) registry.get(null)) {
            if (!candle.isInstance(block)) continue;
            if (collision.getBoolean(block)) {
                changed.add(block);
                setCollision(block, false);
            }
        }
        return changed.size();
    }

    void restore() throws ReflectiveOperationException {
        for (Object block : changed) setCollision(block, true);
        changed.clear();
    }

    private void setCollision(Object block, boolean enabled) throws ReflectiveOperationException {
        collision.setBoolean(block, enabled);
        for (Object state : (Iterable<?>) states.invoke(definition.invoke(block))) {
            initCache.invoke(state);
        }
    }
}
