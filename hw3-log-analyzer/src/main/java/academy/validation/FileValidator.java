package academy.validation;

import academy.model.Format;
import java.nio.file.Files;
import java.nio.file.Path;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FileValidator {

    private static final Logger log = LoggerFactory.getLogger(FileValidator.class);

    public Path validateAndResolve(String output, Format format) {
        if (output == null || output.isBlank()) {
            log.error("Output path is required");
            throw new IllegalArgumentException("Output path is required");
        }

        Path path = Path.of(output.trim());
        Path dir = path.getParent();

        if (dir != null && !Files.exists(dir)) {
            log.error("Directory does not exist: {}", dir);
            throw new IllegalArgumentException("Directory does not exist: " + dir);
        }

        if (Files.exists(path)) {
            log.error("File already exists: {}", path);
            throw new IllegalArgumentException("File already exists: " + path);
        }

        if (dir != null && !Files.isWritable(dir)) {
            log.error("Directory not writable: {}", dir);
            throw new IllegalArgumentException("Directory not writable: " + dir);
        }

        checkExtension(path, format);

        return path;
    }

    private void checkExtension(Path path, Format format) {
        Path fileNamePath = path.getFileName();
        if (fileNamePath == null) {
            log.error("Path has no file name: {}", path);
            throw new IllegalArgumentException("Path has no file name: " + path);
        }

        String name = fileNamePath.toString().toLowerCase();
        if (!(name.endsWith(".md") || name.endsWith(".json") || name.endsWith(".adoc"))) {
            log.error("Unsupported output extension: {}", name);
            throw new IllegalArgumentException("Unsupported output extension: " + name);
        }
        if (!name.endsWith(format.toString())) {
            log.error("Format differs from argument: {}", name);
            throw new IllegalArgumentException("Format differs from argument: " + name);
        }
    }
}
