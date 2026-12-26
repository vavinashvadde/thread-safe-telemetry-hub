import java.io.BufferedReader;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class RepairedParallelCounter {
    static List<Path> files(Path folder) throws Exception {
        try (var stream = Files.list(folder)) {
            return stream.filter(p -> p.getFileName().toString().matches("gw-\\d+\\.csv"))
                    .sorted().toList();
        }
    }

    public static void main(String[] args) throws Exception {
        Path folder = Path.of(args.length == 0 ? "data/2026-11-21" : args[0]);
        AtomicInteger total = new AtomicInteger();
        ConcurrentHashMap<String, AtomicInteger> coolerCounts = new ConcurrentHashMap<>();
        ExecutorService pool = Executors.newFixedThreadPool(6);
        List<Future<?>> jobs = new ArrayList<>();

        for (Path file : files(folder)) {
            jobs.add(pool.submit(() -> {
                try (BufferedReader reader = Files.newBufferedReader(file)) {
                    reader.readLine();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (line.isBlank()) continue;
                        total.incrementAndGet();
                        String[] columns = line.split(",", -1);
                        if (columns.length > 0 && columns[0].trim().matches("BMC-\\d{2}")) {
                            coolerCounts.computeIfAbsent(columns[0].trim(), key -> new AtomicInteger())
                                    .incrementAndGet();
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }
        pool.shutdown();
        for (Future<?> job : jobs) job.get();

        System.out.println("Six-thread repaired total: " + total.get());
        System.out.println("Readings per cooler:");
        coolerCounts.entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(entry -> System.out.println(entry.getKey() + "=" + entry.getValue().get()));
    }
}
