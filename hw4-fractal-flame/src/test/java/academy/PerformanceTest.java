package academy;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.File;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

public class PerformanceTest {

    @Test
    void cliManyThreadsNoCrash() throws Exception {
        Application app = new Application();
        File out = TempFileUtils.tempOutput();

        assertDoesNotThrow(
                () -> {
                    int code = new CommandLine(app)
                            .execute(
                                    "--threads", "10000",
                                    "--width", "100",
                                    "--height", "100",
                                    "--iteration-count", "1000",
                                    "--output-path", out.getAbsolutePath());
                    assertEquals(0, code);
                },
                "Should not throw with many threads");
    }
}
