package academy.model;

import java.nio.file.Path;

public final class FilePath extends PathOrUrl {
    private final String path;

    public FilePath(String path) {
        this.path = path;
    }

    public Path getPath() {
        return Path.of(path);
    }

    @Override
    public String toString() {
        Path fileName = Path.of(path).getFileName();
        return fileName != null ? fileName.toString() : path;
    }
}
