package academy.algorithm;

import academy.algorithm.generator.DFSGenerator;
import academy.algorithm.generator.Generator;
import academy.algorithm.generator.KruskalGenerator;
import academy.algorithm.generator.PrimGenerator;
import academy.algorithm.generator.SidewinderGenerator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class GeneratorFactory {
    private final Random random = new Random();

    private final Map<String, Generator> generators = Map.of(
            "dfs", new DFSGenerator(),
            "prim", new PrimGenerator(random),
            "sidewinder", new SidewinderGenerator(random),
            "kruskal", new KruskalGenerator(random));

    public Generator getRandomGenerator() {
        List<Generator> generatorList = new ArrayList<>(generators.values());
        return generatorList.get(random.nextInt(generatorList.size()));
    }

    public Generator getGenerator(String name) {
        Generator generator = generators.get(name);
        if (generator == null) {
            throw new IllegalArgumentException("Unknown generator: " + name + ". Available: " + generators.keySet());
        }
        return generator;
    }
}
