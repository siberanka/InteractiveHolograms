package com.siberanka.interactiveholograms.display.optimization;

import com.siberanka.interactiveholograms.api.ExperimentalOptimizationSettings;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BoundedWorkExecutorTest {

    @Test
    void roundRobinVisitsEveryItemAcrossBoundedCycles() {
        List<Integer> items = Arrays.asList(0, 1, 2, 3, 4);
        List<Integer> visited = new ArrayList<>();
        int cursor = 0;

        cursor = BoundedWorkExecutor.process(items, cursor, 2,
                ExperimentalOptimizationSettings.WorkDistribution.ROUND_ROBIN, visited::add);
        cursor = BoundedWorkExecutor.process(items, cursor, 2,
                ExperimentalOptimizationSettings.WorkDistribution.ROUND_ROBIN, visited::add);
        cursor = BoundedWorkExecutor.process(items, cursor, 2,
                ExperimentalOptimizationSettings.WorkDistribution.ROUND_ROBIN, visited::add);

        assertEquals(Arrays.asList(0, 1, 2, 3, 4, 0), visited);
        assertEquals(1, cursor);
    }

    @Test
    void sequentialAlwaysStartsAtTheBeginning() {
        List<Integer> visited = new ArrayList<>();
        int cursor = BoundedWorkExecutor.process(Arrays.asList(0, 1, 2), 2, 2,
                ExperimentalOptimizationSettings.WorkDistribution.SEQUENTIAL, visited::add);

        assertEquals(Arrays.asList(0, 1), visited);
        assertEquals(0, cursor);
    }
}
