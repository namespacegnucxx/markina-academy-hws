package academy.validation;

import academy.model.FilePath;
import academy.model.PathOrUrl;
import academy.model.UrlPath;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PathValidator {

    private static final Logger log = LoggerFactory.getLogger(PathValidator.class);
    private static final List<String> PREFIXES = List.of("http://", "https://");

    public static List<Path> resolveGlob(String pattern) {
        pattern = pattern.replace("\\", "/");
        int lastSlash = pattern.lastIndexOf('/');
        String dirPart;
        String filePart;
        if (lastSlash >= 0) {
            dirPart = pattern.substring(0, lastSlash);
            filePart = pattern.substring(lastSlash + 1);
        } else {
            dirPart = ".";
            filePart = pattern;
        }

        Path dir = Path.of(dirPart).toAbsolutePath();
        PathMatcher matcher = FileSystems.getDefault().getPathMatcher("glob:" + filePart);

        try (Stream<Path> stream = Files.walk(dir)) {
            return stream.filter(Files::isRegularFile)
                    .filter(p -> matcher.matches(p.getFileName()))
                    .toList();
        } catch (IOException e) {
            log.error("Error resolving glob pattern: {}", pattern, e);
            throw new RuntimeException("Error resolving glob pattern: " + pattern, e);
        }
    }

    public List<PathOrUrl> validateAndResolve(List<String> paths) {
        if (paths == null || paths.isEmpty()) {
            log.error("Paths required but none provided");
            throw new IllegalArgumentException("Paths required");
        }

        List<PathOrUrl> resolved = new ArrayList<>();

        for (String path : paths) {
            if (path == null || path.isBlank()) continue;
            String trimmed = path.trim();

            if (isUrl(trimmed)) {
                validateUrl(trimmed);
                resolved.add(new UrlPath(trimmed));
            } else if (isGlob(trimmed)) {
                List<Path> globFiles = resolveGlob(trimmed);
                if (globFiles.isEmpty()) {
                    log.error("No files matching glob pattern: {}", trimmed);
                    throw new IllegalArgumentException("No files matching glob: " + trimmed);
                }
                for (Path p : globFiles) {
                    checkExtension(p.getFileName().toString());
                    resolved.add(new FilePath(p.toString()));
                }
            } else {
                Path p = Path.of(trimmed);
                validateLocalFile(p);
                resolved.add(new FilePath(p.toString()));
            }
        }

        return resolved;
    }

    private boolean isUrl(String s) {
        return PREFIXES.stream().anyMatch(s::startsWith);
    }

    private void validateUrl(String url) {
        try {
            URI uri = new URI(url);

            HttpRequest request = HttpRequest.newBuilder(uri)
                    .method("HEAD", HttpRequest.BodyPublishers.noBody())
                    .build();

            HttpResponse<Void> response =
                    HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.discarding());

            if (response.statusCode() != 200) {
                log.error("Remote file not found: {}", url);
                throw new IllegalArgumentException("Remote file not found: " + url);
            }

        } catch (URISyntaxException e) {
            log.error("Invalid URL: {}", url, e);
            throw new IllegalArgumentException("Invalid URL: " + url, e);
        } catch (IOException | InterruptedException e) {
            log.error("Cannot access URL: {}", url, e);
            throw new IllegalArgumentException("Cannot access URL: " + url, e);
        }
    }

    private boolean isGlob(String s) {
        return s.contains("*") || s.contains("?");
    }

    private void validateLocalFile(Path path) {
        if (!Files.exists(path)) {
            log.error("File not found: {}", path);
            throw new IllegalArgumentException("File not found: " + path);
        }

        if (!Files.isRegularFile(path)) {
            log.error("Not a regular file: {}", path);
            throw new IllegalArgumentException("Not a regular file: " + path);
        }

        checkExtension(path.getFileName().toString());
    }

    private void checkExtension(String name) {
        String n = name.toLowerCase();
        if (!(n.endsWith(".log") || n.endsWith(".txt"))) {
            log.error("Unsupported file extension: {}", name);
            throw new IllegalArgumentException("Unsupported file extension: " + name);
        }
    }
}
