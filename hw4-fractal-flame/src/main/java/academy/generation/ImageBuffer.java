package academy.generation;

import academy.math.MathUtils;
import academy.math.Point;
import java.awt.Color;
import java.awt.image.BufferedImage;

public class ImageBuffer {
    private static final double MIN_COLOR = 0;
    private static final double MAX_COLOR = 255;
    private final int width;
    private final int height;
    private final int[][] hitCount;
    private final int[][][] colorSums;

    public ImageBuffer(int width, int height) {
        this.width = width;
        this.height = height;
        this.hitCount = new int[height][width];
        this.colorSums = new int[3][height][width];
    }

    public void addPoint(Point<Integer> point, Color color) {
        int x = point.x();
        int y = point.y();
        if (x >= 0 && x < width && y >= 0 && y < height) {
            hitCount[y][x]++;
            int[] rgb = {color.getRed(), color.getGreen(), color.getBlue()};
            for (int c = 0; c < 3; c++) {
                colorSums[c][y][x] += rgb[c];
            }
        }
    }

    public BufferedImage createImage() {
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
        int maxHits = findMaxHits();

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                image.setRGB(x, y, getPixelColor(x, y, maxHits).getRGB());
            }
        }
        return image;
    }

    private Color getPixelColor(int x, int y, long maxHits) {
        long hits = hitCount[y][x];
        if (hits == 0) return Color.BLACK;

        double logScale = Math.log(hits + 1) / Math.log(maxHits + 1);
        logScale = Math.min(1.0, logScale);

        int r = (int) MathUtils.clamp(MIN_COLOR, MAX_COLOR, colorSums[0][y][x] / (double) hits * logScale);
        int g = (int) MathUtils.clamp(MIN_COLOR, MAX_COLOR, colorSums[1][y][x] / (double) hits * logScale);
        int b = (int) MathUtils.clamp(MIN_COLOR, MAX_COLOR, colorSums[2][y][x] / (double) hits * logScale);

        return new Color(r, g, b);
    }

    private int findMaxHits() {
        int max = 0;
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (hitCount[y][x] > max) {
                    max = hitCount[y][x];
                }
            }
        }
        return max;
    }

    public void merge(ImageBuffer other) {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                hitCount[y][x] += other.hitCount[y][x];
                for (int c = 0; c < 3; c++) {
                    colorSums[c][y][x] += other.colorSums[c][y][x];
                }
            }
        }
    }
}
