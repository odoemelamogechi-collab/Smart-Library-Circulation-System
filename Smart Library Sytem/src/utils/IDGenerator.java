package utils;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Generates short, human-readable unique IDs, e.g. ITM-0001, USR-0007.
 */
public class IDGenerator {

    private static final AtomicInteger itemCounter = new AtomicInteger(0);
    private static final AtomicInteger userCounter = new AtomicInteger(0);

    public static String nextItemId() {
        return String.format("ITM-%04d", itemCounter.incrementAndGet());
    }

    public static String nextUserId() {
        return String.format("USR-%04d", userCounter.incrementAndGet());
    }

    /** Called after loading existing data so new IDs never collide with loaded ones. */
    public static void ensureItemCounterAtLeast(int n) {
        itemCounter.updateAndGet(current -> Math.max(current, n));
    }

    public static void ensureUserCounterAtLeast(int n) {
        userCounter.updateAndGet(current -> Math.max(current, n));
    }
}
