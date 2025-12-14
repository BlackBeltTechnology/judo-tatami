package hu.blackbelt.judo.tatami.common;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * Utility class for capturing performance metrics during transformations.
 * Provides timing capture, memory tracking, and report generation.
 */
public class PerformanceMetrics {
    
    private final String name;
    private final Map<String, Long> timings = new LinkedHashMap<>();
    private final Map<String, Long> memorySnapshots = new LinkedHashMap<>();
    
    private long startTime;
    private long startMemory;
    private String currentPhase;
    
    /**
     * Creates a new PerformanceMetrics instance.
     *
     * @param name the name of the transformation being measured
     */
    public PerformanceMetrics(String name) {
        this.name = name;
    }
    
    /**
     * Starts timing a phase.
     *
     * @param phase the name of the phase to time
     */
    public void startPhase(String phase) {
        if (currentPhase != null) {
            endPhase();
        }
        currentPhase = phase;
        startTime = System.nanoTime();
        startMemory = getUsedMemory();
    }
    
    /**
     * Ends the current phase and records its timing.
     */
    public void endPhase() {
        if (currentPhase == null) {
            return;
        }
        
        long elapsed = System.nanoTime() - startTime;
        long memoryUsed = getUsedMemory() - startMemory;
        
        timings.put(currentPhase, elapsed);
        memorySnapshots.put(currentPhase, memoryUsed);
        
        currentPhase = null;
    }
    
    /**
     * Times a runnable operation.
     *
     * @param phase the name of the phase
     * @param operation the operation to time
     */
    public void time(String phase, Runnable operation) {
        startPhase(phase);
        try {
            operation.run();
        } finally {
            endPhase();
        }
    }
    
    /**
     * Times a callable operation and returns its result.
     *
     * @param phase the name of the phase
     * @param operation the operation to time
     * @param <T> the return type
     * @return the result of the operation
     * @throws Exception if the operation throws an exception
     */
    public <T> T time(String phase, ThrowingSupplier<T> operation) throws Exception {
        startPhase(phase);
        try {
            return operation.get();
        } finally {
            endPhase();
        }
    }
    
    /**
     * Gets the timing for a specific phase in nanoseconds.
     *
     * @param phase the phase name
     * @return the timing in nanoseconds, or -1 if not found
     */
    public long getTimingNanos(String phase) {
        return timings.getOrDefault(phase, -1L);
    }
    
    /**
     * Gets the timing for a specific phase in milliseconds.
     *
     * @param phase the phase name
     * @return the timing in milliseconds, or -1 if not found
     */
    public long getTimingMillis(String phase) {
        long nanos = getTimingNanos(phase);
        return nanos >= 0 ? TimeUnit.NANOSECONDS.toMillis(nanos) : -1;
    }
    
    /**
     * Gets the total timing across all phases in nanoseconds.
     *
     * @return the total timing in nanoseconds
     */
    public long getTotalTimingNanos() {
        return timings.values().stream().mapToLong(Long::longValue).sum();
    }
    
    /**
     * Gets the total timing across all phases in milliseconds.
     *
     * @return the total timing in milliseconds
     */
    public long getTotalTimingMillis() {
        return TimeUnit.NANOSECONDS.toMillis(getTotalTimingNanos());
    }
    
    /**
     * Gets the memory used during a specific phase in bytes.
     *
     * @param phase the phase name
     * @return the memory used in bytes, or -1 if not found
     */
    public long getMemoryBytes(String phase) {
        return memorySnapshots.getOrDefault(phase, -1L);
    }
    
    /**
     * Gets all recorded timings.
     *
     * @return a map of phase names to timings in nanoseconds
     */
    public Map<String, Long> getAllTimings() {
        return new LinkedHashMap<>(timings);
    }
    
    /**
     * Gets all recorded memory snapshots.
     *
     * @return a map of phase names to memory usage in bytes
     */
    public Map<String, Long> getAllMemorySnapshots() {
        return new LinkedHashMap<>(memorySnapshots);
    }
    
    /**
     * Calculates the speedup factor compared to another metrics instance.
     *
     * @param other the other metrics to compare against
     * @return the speedup factor (other.total / this.total), or NaN if invalid
     */
    public double getSpeedupFactor(PerformanceMetrics other) {
        long thisTotal = getTotalTimingNanos();
        long otherTotal = other.getTotalTimingNanos();
        
        if (thisTotal <= 0) {
            return Double.NaN;
        }
        
        return (double) otherTotal / thisTotal;
    }
    
    /**
     * Generates a formatted report of all metrics.
     *
     * @return a formatted string containing all metrics
     */
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("Performance Report: ").append(name).append("\n");
        sb.append("=".repeat(50)).append("\n");
        
        if (timings.isEmpty()) {
            sb.append("No metrics recorded\n");
            return sb.toString();
        }
        
        sb.append(String.format("%-30s %10s %12s\n", "Phase", "Time (ms)", "Memory (KB)"));
        sb.append("-".repeat(50)).append("\n");
        
        for (String phase : timings.keySet()) {
            long timeMs = TimeUnit.NANOSECONDS.toMillis(timings.get(phase));
            long memoryKb = memorySnapshots.getOrDefault(phase, 0L) / 1024;
            sb.append(String.format("%-30s %10d %12d\n", phase, timeMs, memoryKb));
        }
        
        sb.append("-".repeat(50)).append("\n");
        sb.append(String.format("%-30s %10d\n", "TOTAL", getTotalTimingMillis()));
        
        return sb.toString();
    }
    
    /**
     * Generates a comparison report between this metrics and another.
     *
     * @param other the other metrics to compare against
     * @param otherName the name to use for the other metrics in the report
     * @return a formatted comparison report
     */
    public String generateComparisonReport(PerformanceMetrics other, String otherName) {
        StringBuilder sb = new StringBuilder();
        sb.append("Performance Comparison\n");
        sb.append("=".repeat(70)).append("\n");
        sb.append(String.format("%-20s vs %-20s\n", name, otherName));
        sb.append("-".repeat(70)).append("\n");
        
        sb.append(String.format("%-30s %12s %12s %10s\n", 
            "Phase", name + " (ms)", otherName + " (ms)", "Speedup"));
        sb.append("-".repeat(70)).append("\n");
        
        for (String phase : timings.keySet()) {
            long thisTime = TimeUnit.NANOSECONDS.toMillis(timings.get(phase));
            long otherTime = TimeUnit.NANOSECONDS.toMillis(other.timings.getOrDefault(phase, 0L));
            String speedup = thisTime > 0 ? String.format("%.2fx", (double) otherTime / thisTime) : "N/A";
            sb.append(String.format("%-30s %12d %12d %10s\n", phase, thisTime, otherTime, speedup));
        }
        
        sb.append("-".repeat(70)).append("\n");
        long thisTotal = getTotalTimingMillis();
        long otherTotal = other.getTotalTimingMillis();
        String totalSpeedup = thisTotal > 0 ? String.format("%.2fx", (double) otherTotal / thisTotal) : "N/A";
        sb.append(String.format("%-30s %12d %12d %10s\n", "TOTAL", thisTotal, otherTotal, totalSpeedup));
        
        return sb.toString();
    }
    
    @Override
    public String toString() {
        return generateReport();
    }
    
    /**
     * Gets the currently used heap memory.
     */
    private long getUsedMemory() {
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }
    
    /**
     * A supplier that can throw exceptions.
     *
     * @param <T> the return type
     */
    @FunctionalInterface
    public interface ThrowingSupplier<T> {
        T get() throws Exception;
    }
}
