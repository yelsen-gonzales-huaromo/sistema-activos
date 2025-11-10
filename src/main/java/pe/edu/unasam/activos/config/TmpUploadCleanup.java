package pe.edu.unasam.activos.config;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.file.*;
import java.io.IOException;
import java.util.List;

@Component
public class TmpUploadCleanup {

    private static final long TTL_MS = 5L * 60L * 1000L;

    private List<Path> tmpDirs() {
        return List.of(
                Paths.get("src", "main", "resources", "static", "uploads", "equipos", "tmp"),
                Paths.get("src", "main", "resources", "static", "uploads", "licencias", "tmp"),
                Paths.get("src", "main", "resources", "static", "uploads", "aplicativos", "tmp"));
    }

    @Scheduled(fixedDelay = 60_000)
    public void cleanup() {
        long now = System.currentTimeMillis();
        for (Path tmp : tmpDirs()) {
            try {
                if (!Files.exists(tmp))
                    continue;
                try (DirectoryStream<Path> stream = Files.newDirectoryStream(tmp)) {
                    for (Path p : stream) {
                        try {
                            if (Files.isDirectory(p)) {
                                long dirMtime = Files.getLastModifiedTime(p).toMillis();
                                if (now - dirMtime > TTL_MS)
                                    deleteRecursive(p);
                            } else if (Files.isRegularFile(p)) {
                                long mtime = Files.getLastModifiedTime(p).toMillis();
                                if (now - mtime > TTL_MS)
                                    Files.deleteIfExists(p);
                            }
                        } catch (IOException ignored) {
                        }
                    }
                }
            } catch (IOException ignored) {
            }
        }
    }

    private void deleteRecursive(Path dir) throws IOException {
        if (!Files.exists(dir))
            return;
        try {
            Files.walk(dir)
                    .sorted((a, b) -> b.getNameCount() - a.getNameCount())
                    .forEach(p -> {
                        try {
                            Files.deleteIfExists(p);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }
    }
}