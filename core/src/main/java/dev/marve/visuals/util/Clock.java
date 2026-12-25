package dev.marve.visuals.util;

import java.util.function.LongSupplier;

public final class Clock {
    private Clock() {}
    public static LongSupplier source = System::nanoTime;
    public static long nanos() { return source.getAsLong(); }
}
