package com.siberanka.interactiveholograms.display.optimization;

import com.siberanka.interactiveholograms.api.ExperimentalOptimizationSettings;

import java.util.List;
import java.util.function.Consumer;

/** Executes a bounded slice of a snapshot and returns the next fair cursor. */
public final class BoundedWorkExecutor {

    private BoundedWorkExecutor() {
    }

    public static <T> int process(List<T> items,
                                  int cursor,
                                  int budget,
                                  ExperimentalOptimizationSettings.WorkDistribution distribution,
                                  Consumer<T> operation) {
        int size = items.size();
        if (size == 0 || budget <= 0) {
            return 0;
        }
        int start = distribution == ExperimentalOptimizationSettings.WorkDistribution.ROUND_ROBIN
                ? Math.floorMod(cursor, size) : 0;
        int amount = Math.min(size, budget);
        for (int offset = 0; offset < amount; offset++) {
            operation.accept(items.get((start + offset) % size));
        }
        return distribution == ExperimentalOptimizationSettings.WorkDistribution.ROUND_ROBIN
                ? (start + amount) % size : 0;
    }
}
