package academy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import academy.config.AppConfig;
import academy.generation.FractalGenerator;
import academy.generation.ImageBuffer;
import academy.generation.StepResult;
import academy.math.Point;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Random;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

public class LogicTest {

    private FractalGenerator generator;

    @BeforeEach
    void setUp() {
        AppConfig config = new AppConfig(
                100,
                100,
                42L,
                10,
                "out.png",
                1,
                List.of(
                        new AppConfig.AffineParam(1, 0, 0, 0, 1, 0),
                        new AppConfig.AffineParam(1, 0, 0, 0, 1, 0),
                        new AppConfig.AffineParam(1, 0, 0, 0, 1, 0),
                        new AppConfig.AffineParam(1, 0, 0, 0, 1, 0),
                        new AppConfig.AffineParam(1, 0, 0, 0, 1, 0)),
                List.of(
                        new AppConfig.FunctionConfig("sinusoidal", 1.0),
                        new AppConfig.FunctionConfig("spherical", 1.0),
                        new AppConfig.FunctionConfig("polar", 1.0),
                        new AppConfig.FunctionConfig("heart", 1.0),
                        new AppConfig.FunctionConfig("disk", 1.0)));

        generator = new FractalGenerator(config);
    }

    @RepeatedTest(10)
    void testCoordinateClamping() {
        Random random = new Random();

        Point<Double> point = new Point<>(random.nextDouble() * 10 - 5, random.nextDouble() * 10 - 5);

        for (int i = 0; i < 10; i++) {
            StepResult result = generator.nextStep(point, random);
            point = result.point();

            assertThat(point.x()).isBetween(-2.0, 2.0);
            assertThat(point.y()).isBetween(-2.0, 2.0);
        }
    }

    @Test
    void testBufferMerging() {
        ImageBuffer buffer1 = new ImageBuffer(10, 10);
        ImageBuffer buffer2 = new ImageBuffer(10, 10);

        buffer1.addPoint(new Point<>(5, 5), Color.RED);
        buffer2.addPoint(new Point<>(5, 5), Color.BLUE);

        ImageBuffer finalBuffer = new ImageBuffer(10, 10);
        finalBuffer.merge(buffer1);
        finalBuffer.merge(buffer2);

        BufferedImage image = finalBuffer.createImage();
        assertEquals(10, image.getWidth());
        assertEquals(10, image.getHeight());

        Color pixelColor = new Color(image.getRGB(5, 5));
        assertNotEquals(Color.BLACK, pixelColor);
        assertNotEquals(Color.RED, pixelColor);
        assertNotEquals(Color.BLUE, pixelColor);
    }
}
