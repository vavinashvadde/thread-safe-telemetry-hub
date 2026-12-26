import java.io.BufferedReader;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public class UnsafeParallelCounter {
    private static int count = 0;

    static List<Path> files(Path folder) throws Exception {
        try (var stream = Files.list(folder)) {
            return stream.filter(p -> p.getFileName().toString().matches("gw-\\d+\\.csv"))
                    .sorted().toList();
        }
    }

    public static void main(String[] args) throws Exception {
        Path folder = Path.of(args.length == 0 ? "data/2026-11-21" : args[0]);
        count = 0;
        ExecutorService pool = Executors.newFixedThreadPool(6);
        List<Future<?>> jobs = new ArrayList<>();
        for (Path file : files(folder)) {
            jobs.add(pool.submit(() -> {
                try (BufferedReader reader = Files.newBufferedReader(file)) {
                    reader.readLine();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        if (!line.isBlank()) {
                            count++; // Deliberately unsafe: several threads update this plain int.
                        }
                    }
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }));
        }
        pool.shutdown();
        for (Future<?> job : jobs) job.get();
        System.out.println("Six-thread unsafe total: " + count);
    }
}
