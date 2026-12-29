package com.buape.nocandlecollision;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CandleBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import java.util.function.Consumer;

final class ShapesTest {
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    static void check(boolean empty, Consumer<BlockState> extra) throws Exception {
        int count = 0;
        for (var block : BuiltInRegistries.BLOCK) {
            if (!(block instanceof CandleBlock candle)) continue;
            for (var state : candle.getStateDefinition().getPossibleStates()) {
                checkShape(state, empty);
                extra.accept(state);
                count++;
            }
        }
        if (count != 17 * 16) throw new AssertionError("Unexpected state count: " + count);
        checkShape(Blocks.STONE.defaultBlockState(), false);
        checkShape(Blocks.CANDLE_CAKE.defaultBlockState(), false);
        Bootstrap.STDOUT.println("PASS: " + count + " candle states (empty=" + empty + "), outlines, cake and stone");
    }

    private static void checkShape(BlockState state, boolean empty) {
        var level = EmptyBlockGetter.INSTANCE;
        var pos = BlockPos.ZERO;
        if (state.getShape(level, pos).isEmpty()) throw new AssertionError("Missing outline: " + state);
        if (state.getCollisionShape(level, pos).isEmpty() != empty) throw new AssertionError("Cached collision: " + state);
        var shape = state.getCollisionShape(level, pos, CollisionContext.empty());
        if (shape.isEmpty() != empty) throw new AssertionError("Context collision: " + state);
        // Sweep a player-sized box horizontally through the center of the block.
        var player = new AABB(-0.7, 0, 0.2, -0.1, 1.8, 0.8);
        double travel = shape.collide(Direction.Axis.X, player, 2.0);
        if ((travel == 2.0) != empty) throw new AssertionError("Unexpected travel " + travel + ": " + state);
    }
}
