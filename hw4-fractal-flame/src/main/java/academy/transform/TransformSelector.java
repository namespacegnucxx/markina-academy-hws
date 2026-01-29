package academy.transform;

import java.util.Random;

public class TransformSelector {
    public static Transform selectByWeight(Transform[] transforms, Random random) {
        double totalWeight = 0;
        for (Transform t : transforms) {
            totalWeight += t.weight();
        }

        double randomValue = random.nextDouble() * totalWeight;
        double cumulative = 0;

        for (Transform t : transforms) {
            cumulative += t.weight();
            if (randomValue <= cumulative) {
                return t;
            }
        }

        return transforms[transforms.length - 1];
    }
}
