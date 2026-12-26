import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class SequentialCounter {
    static List<Path> files(Path folder) throws IOException {
        try (var stream = Files.list(folder)) {
            return stream.filter(p -> p.getFileName().toString().matches("gw-\\d+\\.csv"))
                    .sorted().toList();
        }
    }

    public static void main(String[] args) throws Exception {
        Path folder = Path.of(args.length == 0 ? "data/2026-11-21" : args[0]);
        int count = 0;
        for (Path file : files(folder)) {
            try (BufferedReader reader = Files.newBufferedReader(file)) {
                reader.readLine();
                String line;
                while ((line = reader.readLine()) != null) {
                    if (!line.isBlank()) count++;
                }
            }
        }
        System.out.println("One-thread total: " + count);
    }
}
