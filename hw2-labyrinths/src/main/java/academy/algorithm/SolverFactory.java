package academy.algorithm;

import academy.algorithm.solver.AStarSolver;
import academy.algorithm.solver.BFSSolver;
import academy.algorithm.solver.DFSSolver;
import academy.algorithm.solver.Solver;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class SolverFactory {
    private final Random random = new Random();

    private final Map<String, Solver> solvers = Map.of(
            "astar", new AStarSolver(),
            "dijkstra", new BFSSolver(),
            "dfs", new DFSSolver());

    public Solver getRandomSolver() {
        List<Solver> solverList = new ArrayList<>(solvers.values());
        return solverList.get(random.nextInt(solverList.size()));
    }

    public Solver getSolver(String name) {
        Solver solver = solvers.get(name);
        if (solver == null) {
            throw new IllegalArgumentException("Unknown solver: " + name + ". Available: " + solvers.keySet());
        }
        return solver;
    }
}
