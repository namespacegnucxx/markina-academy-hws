package academy.generation;

import static academy.math.CoordinateConverter.clamp;

import academy.config.AppConfig;
import academy.math.CoordinateConverter;
import academy.math.Point;
import academy.transform.Transform;
import academy.transform.TransformBuilder;
import academy.transform.TransformSelector;
import java.awt.image.BufferedImage;
import java.util.Random;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class FractalGenerator {
    private static final Logger LOGGER = LoggerFactory.getLogger(FractalGenerator.class);

    private final AppConfig config;
    private final Transform[] transforms;

    private final Random random;

    public FractalGenerator(AppConfig config) {
        this.config = config;
        this.transforms = TransformBuilder.buildTransforms(config);
        this.random = new Random(config.seed());
    }

    private static void waitForWorkers(Thread[] workers) {
        for (Thread worker : workers) {
            try {
                worker.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Fractal generation interrupted", e);
            }
        }
    }

    public BufferedImage generate() {
        LOGGER.info("Multi-threaded generation started");

        int threads = config.threads();
        ImageBuffer[] buffers = new ImageBuffer[threads];
        Thread[] workers = new Thread[threads];

        int baseIterations = config.iterationCount() / threads;
        int remainder = config.iterationCount() % threads;

        for (int i = 0; i < threads; i++) {
            buffers[i] = new ImageBuffer(config.width(), config.height());
        }

        for (int i = 0; i < threads; i++) {
            final int index = i;
            final int iterations = baseIterations + (i < remainder ? 1 : 0);
            long workerSeed = random.nextLong();
            workers[i] = new Thread(() -> generateWorker(buffers[index], iterations, workerSeed));
            workers[i].start();
        }

        waitForWorkers(workers);

        ImageBuffer finalBuffer = new ImageBuffer(config.width(), config.height());

        for (ImageBuffer buffer : buffers) {
            finalBuffer.merge(buffer);
        }

        LOGGER.info("Generation completed");
        return finalBuffer.createImage();
    }

    private void generateWorker(ImageBuffer buffer, int iterations, long seed) {
        Random random = new Random(seed);
        generateIterations(buffer, random, iterations);
    }

    private void generateIterations(ImageBuffer buffer, Random random, int iterations) {
        Point<Double> doublePoint = new Point<>(random.nextDouble() * 2, random.nextDouble() * 2);

        for (int i = 0; i < iterations; i++) {
            StepResult step = nextStep(doublePoint, random);
            doublePoint = step.point();
            Point<Integer> integerPoint =
                    CoordinateConverter.getWorldPoint(doublePoint, config.width(), config.height());
            buffer.addPoint(integerPoint, step.color());
        }
    }

    public StepResult nextStep(Point<Double> point, Random random) {
        Transform transform = TransformSelector.selectByWeight(transforms, random);

        Point<Double> newPoint = transform.apply(point);

        return new StepResult(new Point<>(clamp(newPoint.x()), clamp(newPoint.y())), transform.color());
    }
}
