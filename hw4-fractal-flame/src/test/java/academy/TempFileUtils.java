package academy;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

public final class TempFileUtils {
    public static File tempConfig(String json) throws IOException {
        File file = File.createTempFile("fractal-config", ".json");
        Files.writeString(file.toPath(), json);
        file.deleteOnExit();
        return file;
    }

    public static File tempOutput() throws IOException {
        File file = File.createTempFile("fractal-out", ".png");
        file.deleteOnExit();
        return file;
    }
}
