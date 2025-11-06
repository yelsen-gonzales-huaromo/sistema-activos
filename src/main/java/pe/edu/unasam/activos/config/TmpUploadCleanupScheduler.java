package pe.edu.unasam.activos.config;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.file.*;
import java.io.IOException;

/**
 * Limpia archivos temporales de licencias que no fueron finalizados.
 * Borra cualquier archivo en static/uploads/licencias/tmp con antigüedad > TTL.
 */
@Component
public class TmpUploadCleanupScheduler {

    // TTL por defecto: 5 minutos (en milisegundos)
    private static final long TTL_MS = 5L * 60L * 1000L;

    private Path getTmpDir() {
        return Paths.get("src", "main", "resources", "static", "uploads", "licencias", "tmp");
    }

    @Scheduled(fixedDelay = 60_000) // cada minuto
    public void cleanup() {
        Path tmp = getTmpDir();
        try {
            if (!Files.exists(tmp))
                return;
            long now = System.currentTimeMillis();
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(tmp)) {
                for (Path p : stream) {
                    try {
                        if (Files.isDirectory(p)) {
                            long dirMtime = Files.getLastModifiedTime(p).toMillis();
                            if (now - dirMtime > TTL_MS) {
                                deleteRecursive(p);
                            }
                        } else if (Files.isRegularFile(p)) {
                            long mtime = Files.getLastModifiedTime(p).toMillis();
                            if (now - mtime > TTL_MS) {
                                Files.deleteIfExists(p);
                            }
                        }
                    } catch (IOException ignored) {
                    }
                }
            }
        } catch (IOException ignored) {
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
